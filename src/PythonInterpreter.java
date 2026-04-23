import java.util.Hashtable;
import java.util.Vector;
import java.util.Stack;

/**
 * PythonInterpreter – lightweight Python 1.4.5 / 2.x subset interpreter.
 *
 * Added in v2.0:
 *   file_write(name, content)   – write string to file via JSR-75
 *   file_read(name)             – read file contents via JSR-75
 *   file_list()                 – list .py files, returns list
 *   file_exists(name)           – boolean check
 *   file_delete(name)           – delete file
 *   file_append(name, line)     – append line to file
 *   storage_info()              – print storage details
 *
 * MIDP 2.0 / CLDC 1.1 – no generics, no enhanced-for.
 */
public class PythonInterpreter {

    // ── Scopes ─────────────────────────────────────────────────────────────
    private Hashtable globalScope;
    private Hashtable localScope;
    private boolean   inFunction;

    // ── Output ─────────────────────────────────────────────────────────────
    private StringBuffer output;

    // ── Module flags ───────────────────────────────────────────────────────
    private boolean mathImported;
    private boolean osImported;

    // ── Function table ─────────────────────────────────────────────────────
    private Hashtable functions;  // name -> Vector {paramStr, line...}

    // ── Control flow flags ─────────────────────────────────────────────────
    private boolean breakFlag;
    private boolean continueFlag;
    private boolean returnFlag;
    private Object  returnValue;

    // ── JSR-75 file manager ────────────────────────────────────────────────
    private FileManager fileManager;

    // ── Guards ─────────────────────────────────────────────────────────────
    private static final int MAX_ITER  = 500;
    private static final int MAX_LINES = 1000;

    // ── Constructor ────────────────────────────────────────────────────────
    public PythonInterpreter() { reset(); }

    public void setFileManager(FileManager fm) { this.fileManager = fm; }

    private void reset() {
        globalScope  = new Hashtable();
        localScope   = new Hashtable();
        inFunction   = false;
        output       = new StringBuffer();
        mathImported = false;
        osImported   = false;
        functions    = new Hashtable();
        breakFlag    = false;
        continueFlag = false;
        returnFlag   = false;
        returnValue  = null;
    }

    // ── Public entry point ─────────────────────────────────────────────────
    public String execute(String code) {
        reset();
        if (code == null || code.trim().length() == 0)
            return "(empty script)";
        try {
            String[] lines = splitLines(code);
            executeBlock(lines, 0, lines.length, globalScope);
        } catch (PythonException pe) {
            output.append("\nPythonError: ").append(pe.getMessage());
        } catch (Exception e) {
            output.append("\nInternalError: ").append(e.getMessage());
        }
        String result = output.toString().trim();
        return result.length() > 0 ? result : "(no output)";
    }

    // ── Block execution ────────────────────────────────────────────────────
    private int executeBlock(String[] lines, int start, int end,
                             Hashtable scope) throws PythonException {
        int i = start, lineCount = 0;
        while (i < end) {
            if (++lineCount > MAX_LINES)
                throw new PythonException("Max line limit reached");
            if (breakFlag || continueFlag || returnFlag) break;

            String line    = lines[i];
            String trimmed = line.trim();

            if (trimmed.length() == 0 || trimmed.startsWith("#")) {
                i++; continue;
            }

            int indent = getIndent(line);
            if (indent > 0 && !inFunction) {
                i++; continue;
            }

            if      (trimmed.startsWith("if ") || trimmed.equals("if:"))
                         i = handleIf(lines, i, end, scope);
            else if (trimmed.startsWith("for "))
                         i = handleFor(lines, i, end, scope);
            else if (trimmed.startsWith("while "))
                         i = handleWhile(lines, i, end, scope);
            else if (trimmed.startsWith("def "))
                         i = handleDef(lines, i, end);
            else if (trimmed.startsWith("class "))
                         i = skipBlock(lines, i, end);
            else if (trimmed.startsWith("try:"))
                         i = handleTry(lines, i, end, scope);
            else       { executeStatement(trimmed, scope); i++; }
        }
        return i;
    }

    // ── Statement execution ────────────────────────────────────────────────
    private void executeStatement(String stmt, Hashtable scope)
            throws PythonException {
        stmt = stmt.trim();

        if (stmt.startsWith("import ")) {
            String mod = stmt.substring(7).trim();
            if (mod.equals("math"))   mathImported = true;
            if (mod.equals("os"))     osImported   = true;
            return;
        }
        if (stmt.startsWith("from ")) { mathImported = true; return; }

        if (stmt.startsWith("print ") || stmt.equals("print")) {
            handlePrint(stmt, scope); return;
        }
        if (stmt.startsWith("print(") && stmt.endsWith(")")) {
            String inner = stmt.substring(6, stmt.length() - 1);
            output.append(objToString(evalExpr(inner, scope))).append("\n");
            return;
        }

        if (stmt.startsWith("del "))    { scope.remove(stmt.substring(4).trim());
                                          globalScope.remove(stmt.substring(4).trim()); return; }
        if (stmt.startsWith("global ")) return;
        if (stmt.equals("pass"))        return;
        if (stmt.equals("break"))       { breakFlag    = true; return; }
        if (stmt.equals("continue"))    { continueFlag = true; return; }
        if (stmt.startsWith("return")) {
            String rExpr = stmt.substring(6).trim();
            returnValue  = rExpr.length() > 0 ? evalExpr(rExpr, scope) : null;
            returnFlag   = true; return;
        }
        if (stmt.startsWith("raise "))
            throw new PythonException(stmt.substring(6).trim());
        if (stmt.startsWith("assert ")) {
            String aExpr = stmt.substring(7).trim();
            if (!evalBool(aExpr, scope))
                throw new PythonException("AssertionError: " + aExpr);
            return;
        }

        if (stmt.indexOf("+=") >= 0 || stmt.indexOf("-=") >= 0 ||
            stmt.indexOf("*=") >= 0 || stmt.indexOf("/=") >= 0) {
            handleAugAssign(stmt, scope); return;
        }
        if (isAssignment(stmt)) { handleAssignment(stmt, scope); return; }

        evalExpr(stmt, scope);
    }

    // ── Print ──────────────────────────────────────────────────────────────
    private void handlePrint(String stmt, Hashtable scope)
            throws PythonException {
        String rest = stmt.length() > 5 ? stmt.substring(5).trim() : "";
        if (rest.length() == 0) { output.append("\n"); return; }

        String[] parts = splitComma(rest);
        StringBuffer line = new StringBuffer();
        for (int i = 0; i < parts.length; i++) {
            Object val = evalExpr(parts[i].trim(), scope);
            if (i > 0) line.append(" ");
            line.append(objToString(val));
        }
        output.append(line.toString()).append("\n");
    }

    // ── If / elif / else ───────────────────────────────────────────────────
    private int handleIf(String[] lines, int start, int end,
                         Hashtable scope) throws PythonException {
        String cond = lines[start].trim().substring(2).trim();
        if (cond.endsWith(":")) cond = cond.substring(0, cond.length() - 1);

        boolean condResult = evalBool(cond, scope);
        int  bodyStart     = start + 1;
        int  bodyEnd       = findBlockEnd(lines, start, end);
        int  ifIndent      = getIndent(lines[start]);
        int  cursor        = bodyEnd;
        int  bodyEndFinal  = bodyEnd;

        Vector conditions = new Vector();
        Vector bodies     = new Vector();
        conditions.addElement(cond);
        bodies.addElement(new int[]{bodyStart, bodyEnd});

        while (cursor < end) {
            String t  = lines[cursor].trim();
            int    ci = getIndent(lines[cursor]);
            if (ci != ifIndent) break;
            if (t.startsWith("elif ")) {
                String ec = t.substring(4).trim();
                if (ec.endsWith(":")) ec = ec.substring(0, ec.length() - 1);
                int ebs = cursor + 1;
                int ebe = findBlockEnd(lines, cursor, end);
                bodies.addElement(new int[]{ebs, ebe});
                conditions.addElement(ec);
                cursor = ebe; bodyEndFinal = ebe;
            } else if (t.equals("else:") || t.startsWith("else:")) {
                int ebs = cursor + 1;
                int ebe = findBlockEnd(lines, cursor, end);
                bodies.addElement(new int[]{ebs, ebe});
                conditions.addElement("__else__");
                cursor = ebe; bodyEndFinal = ebe; break;
            } else break;
        }

        boolean executed = false;
        for (int i = 0; i < conditions.size(); i++) {
            String co = (String)  conditions.elementAt(i);
            int[]  bo = (int[])   bodies.elementAt(i);
            if (!executed) {
                boolean run;
                if (co.equals("__else__"))  run = true;
                else if (i == 0)            run = condResult;
                else                        run = evalBool(co, scope);
                if (run) { executeBlock(lines, bo[0], bo[1], scope); executed = true; }
            }
        }
        return bodyEndFinal;
    }

    // ── For loop ───────────────────────────────────────────────────────────
    private int handleFor(String[] lines, int start, int end,
                          Hashtable scope) throws PythonException {
        String stmt = lines[start].trim().substring(3).trim();
        if (stmt.endsWith(":")) stmt = stmt.substring(0, stmt.length() - 1);

        int inIdx = stmt.indexOf(" in ");
        if (inIdx < 0) throw new PythonException("Invalid for: " + stmt);

        String varName  = stmt.substring(0, inIdx).trim();
        String iterExpr = stmt.substring(inIdx + 4).trim();
        Object iterObj  = evalExpr(iterExpr, scope);
        Vector items    = toIterable(iterObj, scope);

        int bodyStart = start + 1;
        int bodyEnd   = findBlockEnd(lines, start, end);

        int iterations = 0;
        for (int i = 0; i < items.size(); i++) {
            if (++iterations > MAX_ITER)
                throw new PythonException("For loop: max iterations");
            scope.put(varName, items.elementAt(i));
            globalScope.put(varName, items.elementAt(i));
            continueFlag = false;
            executeBlock(lines, bodyStart, bodyEnd, scope);
            continueFlag = false;
            if (breakFlag) { breakFlag = false; break; }
            if (returnFlag) break;
        }
        return bodyEnd;
    }

    // ── While loop ─────────────────────────────────────────────────────────
    private int handleWhile(String[] lines, int start, int end,
                             Hashtable scope) throws PythonException {
        String stmt = lines[start].trim().substring(5).trim();
        if (stmt.endsWith(":")) stmt = stmt.substring(0, stmt.length() - 1);

        int bodyStart = start + 1;
        int bodyEnd   = findBlockEnd(lines, start, end);

        int iterations = 0;
        while (true) {
            if (++iterations > MAX_ITER)
                throw new PythonException("While loop: max iterations");
            if (!evalBool(stmt, scope)) break;
            continueFlag = false;
            executeBlock(lines, bodyStart, bodyEnd, scope);
            continueFlag = false;
            if (breakFlag)  { breakFlag = false; break; }
            if (returnFlag) break;
        }
        return bodyEnd;
    }

    // ── Def ────────────────────────────────────────────────────────────────
    private int handleDef(String[] lines, int start, int end) {
        String sig = lines[start].trim().substring(3).trim();
        if (sig.endsWith(":")) sig = sig.substring(0, sig.length() - 1);

        int    paren    = sig.indexOf('(');
        String funcName = paren >= 0 ? sig.substring(0, paren).trim() : sig;
        String params   = paren >= 0
            ? sig.substring(paren + 1, sig.lastIndexOf(')')).trim() : "";

        int bodyStart = start + 1;
        int bodyEnd   = findBlockEnd(lines, start, end);

        Vector funcData = new Vector();
        funcData.addElement(params);
        for (int i = bodyStart; i < bodyEnd; i++) funcData.addElement(lines[i]);
        functions.put(funcName, funcData);
        return bodyEnd;
    }

    // ── Try / except ───────────────────────────────────────────────────────
    private int handleTry(String[] lines, int start, int end,
                          Hashtable scope) throws PythonException {
        int tryBodyStart = start + 1;
        int tryBodyEnd   = findBlockEnd(lines, start, end);
        int ifIndent     = getIndent(lines[start]);
        int exceptStart  = -1, exceptEnd = tryBodyEnd;
        int cursor       = tryBodyEnd;

        while (cursor < end) {
            String t  = lines[cursor].trim();
            int    ci = getIndent(lines[cursor]);
            if (ci == ifIndent &&
                (t.startsWith("except") || t.startsWith("finally"))) {
                exceptStart = cursor;
                exceptEnd   = findBlockEnd(lines, cursor, end);
                break;
            } else break;
        }
        try {
            executeBlock(lines, tryBodyStart, tryBodyEnd, scope);
        } catch (PythonException pe) {
            if (exceptStart >= 0) {
                // Bind exception variable if "except X as e:"
                String exLine = lines[exceptStart].trim();
                if (exLine.indexOf(" as ") >= 0) {
                    int asIdx   = exLine.indexOf(" as ");
                    String eVar = exLine.substring(asIdx + 4).trim();
                    if (eVar.endsWith(":")) eVar = eVar.substring(0, eVar.length() - 1);
                    scope.put(eVar, pe.getMessage());
                    globalScope.put(eVar, pe.getMessage());
                }
                executeBlock(lines, exceptStart + 1, exceptEnd, scope);
            }
        }
        return exceptEnd;
    }

    // ── Assignment ─────────────────────────────────────────────────────────
    private boolean isAssignment(String stmt) {
        int idx = stmt.indexOf('=');
        if (idx < 0) return false;
        if (idx > 0) {
            char prev = stmt.charAt(idx - 1);
            if (prev == '!' || prev == '<' || prev == '>') return false;
        }
        if (idx < stmt.length() - 1 && stmt.charAt(idx + 1) == '=') return false;
        return true;
    }

    private void handleAssignment(String stmt, Hashtable scope)
            throws PythonException {
        int    idx   = stmt.indexOf('=');
        String lhs   = stmt.substring(0, idx).trim();
        String rhs   = stmt.substring(idx + 1).trim();
        Object value = evalExpr(rhs, scope);

        if (lhs.indexOf("[") >= 0 && lhs.endsWith("]")) {
            int    b        = lhs.indexOf('[');
            String listName = lhs.substring(0, b).trim();
            String idxStr   = lhs.substring(b + 1, lhs.length() - 1).trim();
            Object listObj  = lookupVar(listName, scope);
            if (listObj instanceof Vector) {
                Vector v = (Vector) listObj;
                int    i = ((Integer) evalExpr(idxStr, scope)).intValue();
                if (i < 0) i = v.size() + i;
                v.setElementAt(value, i);
            }
            return;
        }
        if (lhs.indexOf(",") >= 0) {
            String[] vars = splitComma(lhs);
            Vector   vals = (value instanceof Vector) ? (Vector) value : new Vector();
            if (!(value instanceof Vector)) vals.addElement(value);
            for (int i = 0; i < vars.length; i++) {
                Object v = i < vals.size() ? vals.elementAt(i) : "None";
                scope.put(vars[i].trim(), v);
                globalScope.put(vars[i].trim(), v);
            }
            return;
        }
        scope.put(lhs, value);
        globalScope.put(lhs, value);
    }

    private void handleAugAssign(String stmt, Hashtable scope)
            throws PythonException {
        String op;
        int    idx;
        if      ((idx = stmt.indexOf("+=")) >= 0) op = "+";
        else if ((idx = stmt.indexOf("-=")) >= 0) op = "-";
        else if ((idx = stmt.indexOf("*=")) >= 0) op = "*";
        else                                    { idx = stmt.indexOf("/="); op = "/"; }

        String lhs = stmt.substring(0, idx).trim();
        String rhs = stmt.substring(idx + 2).trim();
        Object lv  = lookupVar(lhs, scope);
        Object rv  = evalExpr(rhs, scope);
        Object res = applyArith(lv, op, rv);
        scope.put(lhs, res);
        globalScope.put(lhs, res);
    }

    // ── Expression evaluator ───────────────────────────────────────────────
    private Object evalExpr(String expr, Hashtable scope)
            throws PythonException {
        expr = expr.trim();
        if (expr.length() == 0) return "";

        if (expr.equals("None"))  return "None";
        if (expr.equals("True"))  return Boolean.TRUE;
        if (expr.equals("False")) return Boolean.FALSE;

        if ((expr.startsWith("'") && expr.endsWith("'")) ||
            (expr.startsWith("\"") && expr.endsWith("\""))) {
            return replaceAll(replaceAll(expr.substring(1, expr.length() - 1),
                       "\\n", "\n"), "\\t", "\t");
        }
        if (expr.startsWith("'''") || expr.startsWith("\"\"\"")) {
            return expr.substring(3, expr.length() - 3);
        }
        if (expr.startsWith("[") && expr.endsWith("]")) return evalList(expr, scope);
        if (expr.startsWith("(") && expr.endsWith(")")) {
            String inner = expr.substring(1, expr.length() - 1);
            if (inner.indexOf(",") >= 0) return evalTuple(inner, scope);
            return evalExpr(inner, scope);
        }
        if (isInteger(expr)) return new Integer(parseInt(expr));
        if (isFloat(expr))   return new Double(parseDouble(expr));
        if (expr.startsWith("-") && isNumber(expr.substring(1)))
            return negate(evalExpr(expr.substring(1), scope));

        if (expr.startsWith("not "))
            return isTruthy(evalExpr(expr.substring(4).trim(), scope))
                   ? Boolean.FALSE : Boolean.TRUE;

        if (expr.indexOf(".") >= 0 && expr.indexOf("(") >= 0) {
            Object r = tryMethodCall(expr, scope);
            if (r != null) return r;
        }
        if (expr.endsWith(")") && expr.indexOf("(") >= 0) {
            Object r = tryFunctionCall(expr, scope);
            if (r != null) return r;
        }
        if (expr.indexOf("[") >= 0 && expr.endsWith("]"))
            return evalSubscript(expr, scope);

        Object bin = tryBinaryOp(expr, scope);
        if (bin != null) return bin;

        return lookupVar(expr, scope);
    }

    // ── Binary operators ───────────────────────────────────────────────────
    private Object tryBinaryOp(String expr, Hashtable scope)
            throws PythonException {
        String[] ops = {" or "," and "," not in "," in "," is not ",
                        " is "," == "," != "," <= "," >= "," < "," > ",
                        " + "," - "," * "," // "," / "," % "," ** "};

        for (int o = 0; o < ops.length; o++) {
            String op  = ops[o];
            int    idx = findOpOutsideParens(expr, op);
            if (idx < 0) continue;

            String lhs = expr.substring(0, idx).trim();
            String rhs = expr.substring(idx + op.length()).trim();
            Object lv  = evalExpr(lhs, scope);
            Object rv  = evalExpr(rhs, scope);
            String opT = op.trim();

            if (opT.equals("or"))     return isTruthy(lv) ? lv : rv;
            if (opT.equals("and"))    return isTruthy(lv) ? rv : lv;
            if (opT.equals("in"))     return isIn(lv, rv) ? Boolean.TRUE : Boolean.FALSE;
            if (opT.equals("not in")) return isIn(lv, rv) ? Boolean.FALSE : Boolean.TRUE;
            if (opT.equals("is"))     return lv == rv    ? Boolean.TRUE : Boolean.FALSE;
            if (opT.equals("is not")) return lv != rv    ? Boolean.TRUE : Boolean.FALSE;
            if (opT.equals("==")) return equals(lv,rv)?Boolean.TRUE:Boolean.FALSE;
            if (opT.equals("!=")) return equals(lv,rv)?Boolean.FALSE:Boolean.TRUE;
            if (opT.equals("<"))  return compare(lv,rv)<0?Boolean.TRUE:Boolean.FALSE;
            if (opT.equals(">"))  return compare(lv,rv)>0?Boolean.TRUE:Boolean.FALSE;
            if (opT.equals("<=")) return compare(lv,rv)<=0?Boolean.TRUE:Boolean.FALSE;
            if (opT.equals(">=")) return compare(lv,rv)>=0?Boolean.TRUE:Boolean.FALSE;
            if (opT.equals("+"))  return applyAdd(lv, rv);
            if (opT.equals("-"))  return applyArith(lv, "-", rv);
            if (opT.equals("*"))  return applyMul(lv, rv);
            if (opT.equals("/"))  return applyArith(lv, "/",  rv);
            if (opT.equals("//")) return applyArith(lv, "//", rv);
            if (opT.equals("%"))  return applyArith(lv, "%",  rv);
            if (opT.equals("**")) return applyPow(lv, rv);
        }
        return null;
    }

    private int findOpOutsideParens(String expr, String op) {
        int  depth = 0; boolean inStr = false; char strChar = 0;
        for (int i = 0; i <= expr.length() - op.length(); i++) {
            char c = expr.charAt(i);
            if (!inStr && (c == '\'' || c == '"')) { inStr = true; strChar = c; }
            else if (inStr && c == strChar)         { inStr = false; }
            if (!inStr) {
                if (c == '(' || c == '[' || c == '{') depth++;
                else if (c == ')' || c == ']' || c == '}') depth--;
                else if (depth == 0 && expr.substring(i).startsWith(op)) return i;
            }
        }
        return -1;
    }

    // ── Function calls ─────────────────────────────────────────────────────
    private Object tryFunctionCall(String expr, Hashtable scope)
            throws PythonException {
        int    paren    = expr.indexOf('(');
        if (paren < 0) return null;
        String funcName = expr.substring(0, paren).trim();
        String argsStr  = expr.substring(paren + 1, expr.length() - 1).trim();

        String[] argParts = argsStr.length() > 0
            ? splitComma(argsStr) : new String[0];
        Object[] args = new Object[argParts.length];
        for (int i = 0; i < argParts.length; i++)
            args[i] = evalExpr(argParts[i].trim(), scope);

        // ── Built-ins ──────────────────────────────────────────────────────
        if (funcName.equals("print")) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < args.length; i++) {
                if (i > 0) sb.append(" ");
                sb.append(objToString(args[i]));
            }
            output.append(sb.toString()).append("\n");
            return "None";
        }
        if (funcName.equals("range"))   return builtinRange(args);
        if (funcName.equals("len"))     return new Integer(builtinLen(args));
        if (funcName.equals("int"))     return builtinInt(args);
        if (funcName.equals("float"))   return builtinFloat(args);
        if (funcName.equals("str"))     return objToString(args.length > 0 ? args[0] : "");
        if (funcName.equals("abs"))     return builtinAbs(args);
        if (funcName.equals("max"))     return builtinMaxMin(args, true);
        if (funcName.equals("min"))     return builtinMaxMin(args, false);
        if (funcName.equals("sum"))     return builtinSum(args);
        if (funcName.equals("type"))    return builtinType(args);
        if (funcName.equals("list"))    return builtinList(args);
        if (funcName.equals("tuple"))   return builtinList(args);
        if (funcName.equals("bool"))    return isTruthy(args.length > 0 ? args[0] : null) ? Boolean.TRUE : Boolean.FALSE;
        if (funcName.equals("repr"))    return "'" + objToString(args.length > 0 ? args[0] : "") + "'";
        if (funcName.equals("sorted"))  return builtinSorted(args);
        if (funcName.equals("reversed"))return builtinReversed(args);
        if (funcName.equals("enumerate")) return builtinEnumerate(args);
        if (funcName.equals("zip"))     return builtinZip(args);
        if (funcName.equals("input") || funcName.equals("raw_input")) return "";
        if (funcName.equals("map") || funcName.equals("filter")) return "None";
        if (funcName.equals("hasattr")) return Boolean.FALSE;
        if (funcName.equals("isinstance")) return Boolean.FALSE;

        // ── JSR-75 file builtins ───────────────────────────────────────────
        if (funcName.equals("file_write")) {
            if (fileManager == null) { output.append("Error: no FileManager\n"); return "None"; }
            String name    = args.length > 0 ? objToString(args[0]) : "script.py";
            String content = args.length > 1 ? objToString(args[1]) : "";
            String result  = fileManager.writeFile(name, content);
            output.append(result).append("\n");
            return "None";
        }
        if (funcName.equals("file_read")) {
            if (fileManager == null) return "// no FileManager";
            String name = args.length > 0 ? objToString(args[0]) : "";
            return fileManager.readFile(name);
        }
        if (funcName.equals("file_list")) {
            if (fileManager == null) return new Vector();
            String[] files = fileManager.listPyFiles();
            Vector v = new Vector();
            for (int i = 0; i < files.length; i++) v.addElement(files[i]);
            return v;
        }
        if (funcName.equals("file_exists")) {
            if (fileManager == null) return Boolean.FALSE;
            String name = args.length > 0 ? objToString(args[0]) : "";
            return fileManager.fileExists(name) ? Boolean.TRUE : Boolean.FALSE;
        }
        if (funcName.equals("file_delete")) {
            if (fileManager == null) { output.append("Error: no FileManager\n"); return "None"; }
            String name   = args.length > 0 ? objToString(args[0]) : "";
            String result = fileManager.deleteFile(name);
            output.append(result).append("\n");
            return "None";
        }
        if (funcName.equals("file_append")) {
            if (fileManager == null) { output.append("Error: no FileManager\n"); return "None"; }
            String name   = args.length > 0 ? objToString(args[0]) : "log.txt";
            String line   = args.length > 1 ? objToString(args[1]) : "";
            String result = fileManager.appendToFile(name, line);
            output.append(result).append("\n");
            return "None";
        }
        if (funcName.equals("storage_info")) {
            if (fileManager == null) { output.append("JSR-75 not available\n"); return "None"; }
            output.append(fileManager.getStorageInfo()).append("\n");
            return "None";
        }

        // ── Math module ────────────────────────────────────────────────────
        if (mathImported) {
            if (funcName.equals("math.sqrt") || funcName.equals("sqrt"))
                return new Double(Math.sqrt(toDouble(args[0])));
            if (funcName.equals("math.pow") || funcName.equals("pow"))
                return new Double(mathPow(toDouble(args[0]), toDouble(args[1])));
            if (funcName.equals("math.floor") || funcName.equals("floor"))
                return new Integer((int) Math.floor(toDouble(args[0])));
            if (funcName.equals("math.ceil") || funcName.equals("ceil"))
                return new Integer((int) Math.ceil(toDouble(args[0])));
            if (funcName.equals("math.fabs") || funcName.equals("fabs"))
                return new Double(Math.abs(toDouble(args[0])));
            if (funcName.equals("math.log") || funcName.equals("log"))
                return new Double(mathLog(toDouble(args[0])));
            if (funcName.equals("math.sin") || funcName.equals("sin"))
                return new Double(Math.sin(toDouble(args[0])));
            if (funcName.equals("math.cos") || funcName.equals("cos"))
                return new Double(Math.cos(toDouble(args[0])));
        }

        // ── User functions ─────────────────────────────────────────────────
        if (functions.containsKey(funcName))
            return callUserFunction(funcName, args, scope);

        return null;
    }

    private Object callUserFunction(String name, Object[] args,
                                    Hashtable parentScope)
            throws PythonException {
        Vector    funcData = (Vector) functions.get(name);
        String    params   = (String) funcData.elementAt(0);
        Hashtable local    = new Hashtable();

        java.util.Enumeration keys = globalScope.keys();
        while (keys.hasMoreElements()) {
            Object k = keys.nextElement();
            local.put(k, globalScope.get(k));
        }

        String[] paramNames = params.length() > 0
            ? splitComma(params) : new String[0];
        for (int i = 0; i < paramNames.length && i < args.length; i++) {
            String pn = paramNames[i].trim();
            if (pn.indexOf("=") >= 0) pn = pn.substring(0, pn.indexOf('=')).trim();
            local.put(pn, args[i]);
        }

        String[] bodyLines = new String[funcData.size() - 1];
        for (int i = 0; i < bodyLines.length; i++) {
            String ln = (String) funcData.elementAt(i + 1);
            bodyLines[i] = ln.startsWith("    ") ? ln.substring(4)
                         : ln.startsWith("\t")   ? ln.substring(1)
                         : ln;
        }

        boolean sr = returnFlag; Object sv = returnValue; boolean si = inFunction;
        returnFlag = false; returnValue = null; inFunction = true;
        executeBlock(bodyLines, 0, bodyLines.length, local);
        Object result = returnValue;
        returnFlag = sr; returnValue = sv; inFunction = si;
        return result != null ? result : "None";
    }

    // ── Method calls ───────────────────────────────────────────────────────
    private Object tryMethodCall(String expr, Hashtable scope)
            throws PythonException {
        int parenIdx = expr.indexOf('(');
        if (parenIdx < 0) {
            int dot = expr.lastIndexOf('.');
            if (dot < 0) return null;
            String objStr = expr.substring(0, dot).trim();
            String attr   = expr.substring(dot + 1).trim();
            if (mathImported && objStr.equals("math")) {
                if (attr.equals("pi")) return new Double(Math.PI);
                if (attr.equals("e"))  return new Double(Math.E);
            }
            return null;
        }
        String beforeParen = expr.substring(0, parenIdx);
        int    dotIdx      = beforeParen.lastIndexOf('.');
        if (dotIdx < 0) return null;

        String objStr  = beforeParen.substring(0, dotIdx).trim();
        String method  = beforeParen.substring(dotIdx + 1).trim();
        String argsStr = expr.substring(parenIdx + 1, expr.length() - 1).trim();
        Object obj     = evalExpr(objStr, scope);

        String[] ap = argsStr.length() > 0 ? splitComma(argsStr) : new String[0];
        Object[] args = new Object[ap.length];
        for (int i = 0; i < ap.length; i++) args[i] = evalExpr(ap[i].trim(), scope);

        if (obj instanceof String)  return stringMethod((String) obj, method, args, scope);
        if (obj instanceof Vector)  return listMethod((Vector) obj, method, args, objStr, scope);
        if (objStr.equals("math") && mathImported) return mathMethod(method, args);
        return null;
    }

    private Object stringMethod(String s, String m, Object[] args,
                                Hashtable scope) throws PythonException {
        if (m.equals("upper"))   return s.toUpperCase();
        if (m.equals("lower"))   return s.toLowerCase();
        if (m.equals("strip"))   return s.trim();
        if (m.equals("lstrip"))  return lstrip(s);
        if (m.equals("rstrip"))  return rstrip(s);
        if (m.equals("split")) {
            String sep = args.length > 0 ? objToString(args[0]) : " ";
            return splitString(s, sep);
        }
        if (m.equals("join") && args.length > 0 && args[0] instanceof Vector)
            return joinVector((Vector) args[0], s);
        if (m.equals("replace") && args.length >= 2)
            return replaceAll(s, objToString(args[0]), objToString(args[1]));
        if (m.equals("find") && args.length >= 1)
            return new Integer(s.indexOf(objToString(args[0])));
        if (m.equals("startswith") && args.length >= 1)
            return s.startsWith(objToString(args[0])) ? Boolean.TRUE : Boolean.FALSE;
        if (m.equals("endswith") && args.length >= 1)
            return s.endsWith(objToString(args[0])) ? Boolean.TRUE : Boolean.FALSE;
        if (m.equals("count") && args.length >= 1)
            return new Integer(countOccurrences(s, objToString(args[0])));
        if (m.equals("index") && args.length >= 1) {
            int idx = s.indexOf(objToString(args[0]));
            if (idx < 0) throw new PythonException("ValueError: substring not found");
            return new Integer(idx);
        }
        if (m.equals("isdigit")) return isDigits(s) ? Boolean.TRUE : Boolean.FALSE;
        if (m.equals("isalpha")) return isAlpha(s)  ? Boolean.TRUE : Boolean.FALSE;
        if (m.equals("isspace")) return s.trim().length() == 0 ? Boolean.TRUE : Boolean.FALSE;
        if (m.equals("format"))  return s;
        if (m.equals("encode"))  return s;
        return s;
    }

    private Object listMethod(Vector v, String m, Object[] args,
                              String varName, Hashtable scope)
            throws PythonException {
        if (m.equals("append") && args.length >= 1) {
            v.addElement(args[0]);
            scope.put(varName, v); globalScope.put(varName, v); return "None";
        }
        if (m.equals("pop")) {
            if (v.size() == 0) throw new PythonException("IndexError: pop from empty list");
            int idx = args.length > 0 ? ((Integer)builtinInt(args)).intValue() : v.size()-1;
            Object removed = v.elementAt(idx); v.removeElementAt(idx); return removed;
        }
        if (m.equals("remove") && args.length >= 1) {
            for (int i = 0; i < v.size(); i++) {
                if (equals(v.elementAt(i), args[0])) { v.removeElementAt(i); break; }
            }
            return "None";
        }
        if (m.equals("insert") && args.length >= 2) {
            int idx = ((Integer)builtinInt(new Object[]{args[0]})).intValue();
            v.insertElementAt(args[1], Math.min(idx, v.size())); return "None";
        }
        if (m.equals("extend") && args.length >= 1) {
            if (args[0] instanceof Vector) {
                Vector src = (Vector) args[0];
                for (int i = 0; i < src.size(); i++) v.addElement(src.elementAt(i));
            }
            return "None";
        }
        if (m.equals("sort"))    { sortVector(v);    return "None"; }
        if (m.equals("reverse")) { reverseVector(v); return "None"; }
        if (m.equals("copy")) {
            Vector copy = new Vector();
            for (int i = 0; i < v.size(); i++) copy.addElement(v.elementAt(i));
            return copy;
        }
        if (m.equals("index") && args.length >= 1) {
            for (int i = 0; i < v.size(); i++) {
                if (equals(v.elementAt(i), args[0])) return new Integer(i);
            }
            throw new PythonException("ValueError: not in list");
        }
        if (m.equals("count") && args.length >= 1) {
            int c = 0;
            for (int i = 0; i < v.size(); i++) if (equals(v.elementAt(i), args[0])) c++;
            return new Integer(c);
        }
        if (m.equals("len")) return new Integer(v.size());
        return "None";
    }

    private Object mathMethod(String m, Object[] args) throws PythonException {
        double a = args.length > 0 ? toDouble(args[0]) : 0;
        if (m.equals("sqrt"))  return new Double(Math.sqrt(a));
        if (m.equals("floor")) return new Integer((int) Math.floor(a));
        if (m.equals("ceil"))  return new Integer((int) Math.ceil(a));
        if (m.equals("fabs") || m.equals("abs")) return new Double(Math.abs(a));
        if (m.equals("pow"))   return new Double(mathPow(a, toDouble(args[1])));
        if (m.equals("log"))   return new Double(mathLog(a));
        if (m.equals("sin"))   return new Double(Math.sin(a));
        if (m.equals("cos"))   return new Double(Math.cos(a));
        if (m.equals("tan"))   return new Double(Math.tan(a));
        return "None";
    }

    // ── Subscript / slice ──────────────────────────────────────────────────
    private Object evalSubscript(String expr, Hashtable scope)
            throws PythonException {
        int    b      = expr.indexOf('[');
        String objStr = expr.substring(0, b).trim();
        String idxStr = expr.substring(b + 1, expr.length() - 1).trim();
        Object obj    = evalExpr(objStr, scope);

        if (idxStr.indexOf(":") >= 0) return evalSlice(obj, idxStr, scope);

        Object idxObj = evalExpr(idxStr, scope);
        int    idx    = toInt(idxObj);

        if (obj instanceof String) {
            String s = (String) obj;
            if (idx < 0) idx = s.length() + idx;
            if (idx < 0 || idx >= s.length())
                throw new PythonException("IndexError: string index out of range");
            return String.valueOf(s.charAt(idx));
        }
        if (obj instanceof Vector) {
            Vector v = (Vector) obj;
            if (idx < 0) idx = v.size() + idx;
            if (idx < 0 || idx >= v.size())
                throw new PythonException("IndexError: list index out of range");
            return v.elementAt(idx);
        }
        if (obj instanceof Hashtable)
            return ((Hashtable) obj).get(objToString(idxObj));
        throw new PythonException("TypeError: not subscriptable");
    }

    private Object evalSlice(Object obj, String sliceStr, Hashtable scope)
            throws PythonException {
        int colon = sliceStr.indexOf(':');
        String p0 = sliceStr.substring(0, colon).trim();
        String p1 = sliceStr.substring(colon + 1).trim();

        if (obj instanceof String) {
            String s = (String) obj; int len = s.length();
            int a = p0.length() == 0 ? 0   : toInt(evalExpr(p0, scope));
            int b = p1.length() == 0 ? len : toInt(evalExpr(p1, scope));
            if (a < 0) a = len + a; if (b < 0) b = len + b;
            a = Math.max(0, Math.min(a, len));
            b = Math.max(0, Math.min(b, len));
            return a <= b ? s.substring(a, b) : "";
        }
        if (obj instanceof Vector) {
            Vector v = (Vector) obj; int len = v.size();
            int a = p0.length() == 0 ? 0   : toInt(evalExpr(p0, scope));
            int b = p1.length() == 0 ? len : toInt(evalExpr(p1, scope));
            if (a < 0) a = len + a; if (b < 0) b = len + b;
            a = Math.max(0, Math.min(a, len));
            b = Math.max(0, Math.min(b, len));
            Vector res = new Vector();
            for (int i = a; i < b; i++) res.addElement(v.elementAt(i));
            return res;
        }
        return "None";
    }

    // ── Bool evaluation ────────────────────────────────────────────────────
    private boolean evalBool(String expr, Hashtable scope) throws PythonException {
        return isTruthy(evalExpr(expr, scope));
    }

    private boolean isTruthy(Object val) {
        if (val == null)            return false;
        if (val instanceof Boolean) return ((Boolean) val).booleanValue();
        if (val.equals("None"))     return false;
        if (val.equals("False"))    return false;
        if (val instanceof Integer) return ((Integer) val).intValue() != 0;
        if (val instanceof Double)  return ((Double) val).doubleValue() != 0;
        if (val instanceof String)  return ((String) val).length() > 0;
        if (val instanceof Vector)  return ((Vector) val).size() > 0;
        return true;
    }

    // ── Built-in functions ─────────────────────────────────────────────────
    private Vector builtinRange(Object[] args) throws PythonException {
        int start = 0, stop = 0, step = 1;
        if (args.length == 1)      stop  = toInt(args[0]);
        else if (args.length >= 2) { start = toInt(args[0]); stop = toInt(args[1]); }
        if (args.length == 3) step = toInt(args[2]);
        if (step == 0) throw new PythonException("range() step = 0");
        Vector v = new Vector();
        if (step > 0) for (int i = start; i < stop; i += step) v.addElement(new Integer(i));
        else          for (int i = start; i > stop; i += step) v.addElement(new Integer(i));
        return v;
    }

    private int builtinLen(Object[] args) {
        if (args.length == 0) return 0;
        Object o = args[0];
        if (o instanceof String) return ((String) o).length();
        if (o instanceof Vector) return ((Vector) o).size();
        return 0;
    }

    private Object builtinInt(Object[] args) throws PythonException {
        if (args.length == 0) return new Integer(0);
        Object o = args[0];
        if (o instanceof Integer) return o;
        if (o instanceof Double)  return new Integer((int)((Double)o).doubleValue());
        if (o instanceof Boolean) return new Integer(((Boolean)o).booleanValue()?1:0);
        try { return new Integer(Integer.parseInt(objToString(o).trim())); }
        catch (NumberFormatException e) {
            throw new PythonException("ValueError: invalid int: " + o);
        }
    }

    private Object builtinFloat(Object[] args) throws PythonException {
        if (args.length == 0) return new Double(0.0);
        Object o = args[0];
        if (o instanceof Double)  return o;
        if (o instanceof Integer) return new Double(((Integer)o).doubleValue());
        try { return new Double(Double.parseDouble(objToString(o).trim())); }
        catch (NumberFormatException e) {
            throw new PythonException("ValueError: invalid float: " + o);
        }
    }

    private Object builtinAbs(Object[] args) {
        if (args.length == 0) return new Integer(0);
        Object o = args[0];
        if (o instanceof Integer) return new Integer(Math.abs(((Integer)o).intValue()));
        if (o instanceof Double)  return new Double(Math.abs(((Double)o).doubleValue()));
        return o;
    }

    private Object builtinMaxMin(Object[] args, boolean isMax) throws PythonException {
        if (args.length == 0) return new Integer(0);
        Vector items;
        if (args.length == 1 && args[0] instanceof Vector) items = (Vector) args[0];
        else { items = new Vector(); for (int i=0;i<args.length;i++) items.addElement(args[i]); }
        if (items.size() == 0) throw new PythonException("max/min of empty sequence");
        Object best = items.elementAt(0);
        for (int i=1;i<items.size();i++) {
            int cmp = compare(items.elementAt(i), best);
            if (isMax ? cmp > 0 : cmp < 0) best = items.elementAt(i);
        }
        return best;
    }

    private Object builtinSum(Object[] args) throws PythonException {
        if (args.length == 0) return new Integer(0);
        Object o = args[0];
        if (!(o instanceof Vector)) return new Integer(0);
        Vector v = (Vector) o; double sum = 0; boolean allInt = true;
        for (int i=0;i<v.size();i++) {
            Object item = v.elementAt(i);
            if (item instanceof Double) allInt = false;
            sum += toDouble(item);
        }
        return allInt ? (Object)new Integer((int)sum) : new Double(sum);
    }

    private String builtinType(Object[] args) {
        if (args.length == 0) return "<type 'NoneType'>";
        Object o = args[0];
        if (o instanceof Integer) return "<type 'int'>";
        if (o instanceof Double)  return "<type 'float'>";
        if (o instanceof Boolean) return "<type 'bool'>";
        if (o instanceof Vector)  return "<type 'list'>";
        if (o instanceof String)  return o.equals("None") ? "<type 'NoneType'>" : "<type 'str'>";
        return "<type 'object'>";
    }

    private Object builtinList(Object[] args) {
        if (args.length == 0) return new Vector();
        Object o = args[0];
        if (o instanceof Vector) return o;
        if (o instanceof String) {
            Vector v = new Vector();
            String s = (String)o;
            for (int i=0;i<s.length();i++) v.addElement(String.valueOf(s.charAt(i)));
            return v;
        }
        Vector v = new Vector(); v.addElement(o); return v;
    }

    private Object builtinSorted(Object[] args) {
        if (args.length == 0) return new Vector();
        Object o = args[0];
        Vector v = new Vector();
        if (o instanceof Vector) {
            Vector src = (Vector)o;
            for (int i=0;i<src.size();i++) v.addElement(src.elementAt(i));
        }
        sortVector(v); return v;
    }

    private Object builtinReversed(Object[] args) {
        if (args.length == 0) return new Vector();
        Object o = args[0];
        if (o instanceof Vector) {
            Vector src = (Vector)o; Vector v = new Vector();
            for (int i=src.size()-1;i>=0;i--) v.addElement(src.elementAt(i));
            return v;
        }
        return new Vector();
    }

    private Object builtinEnumerate(Object[] args) {
        if (args.length == 0) return new Vector();
        Object o = args[0];
        if (o instanceof Vector) {
            Vector src = (Vector)o; Vector v = new Vector();
            for (int i=0;i<src.size();i++) {
                Vector pair = new Vector();
                pair.addElement(new Integer(i)); pair.addElement(src.elementAt(i));
                v.addElement(pair);
            }
            return v;
        }
        return new Vector();
    }

    private Object builtinZip(Object[] args) {
        if (args.length < 2) return new Vector();
        Vector a = args[0] instanceof Vector ? (Vector)args[0] : new Vector();
        Vector b = args[1] instanceof Vector ? (Vector)args[1] : new Vector();
        Vector v = new Vector(); int len = Math.min(a.size(), b.size());
        for (int i=0;i<len;i++) {
            Vector pair = new Vector(); pair.addElement(a.elementAt(i)); pair.addElement(b.elementAt(i));
            v.addElement(pair);
        }
        return v;
    }

    // ── Arithmetic ─────────────────────────────────────────────────────────
    private Object applyAdd(Object lv, Object rv) throws PythonException {
        if (lv instanceof String || rv instanceof String)
            return objToString(lv) + objToString(rv);
        if (lv instanceof Vector && rv instanceof Vector) {
            Vector res = new Vector(); Vector la=(Vector)lv; Vector ra=(Vector)rv;
            for (int i=0;i<la.size();i++) res.addElement(la.elementAt(i));
            for (int i=0;i<ra.size();i++) res.addElement(ra.elementAt(i));
            return res;
        }
        return applyArith(lv, "+", rv);
    }

    private Object applyMul(Object lv, Object rv) throws PythonException {
        if (lv instanceof String && rv instanceof Integer) {
            String s=(String)lv; int n=((Integer)rv).intValue();
            StringBuffer sb=new StringBuffer(); for(int i=0;i<n;i++) sb.append(s); return sb.toString();
        }
        if (rv instanceof String && lv instanceof Integer) return applyMul(rv, lv);
        return applyArith(lv, "*", rv);
    }

    private Object applyArith(Object lv, String op, Object rv)
            throws PythonException {
        double l = toDouble(lv), r = toDouble(rv);
        boolean ai = isIntLike(lv) && isIntLike(rv);
        double result;
        if      (op.equals("+"))  result = l + r;
        else if (op.equals("-"))  result = l - r;
        else if (op.equals("*"))  result = l * r;
        else if (op.equals("/"))  { if (r==0) throw new PythonException("ZeroDivisionError"); result = ai?(long)l/(long)r:l/r; }
        else if (op.equals("//")) { if (r==0) throw new PythonException("ZeroDivisionError"); result = Math.floor(l/r); }
        else if (op.equals("%"))  { if (r==0) throw new PythonException("ZeroDivisionError"); result = l%r; }
        else result = l + r;
        return (ai && result == (long)result) ? (Object)new Integer((int)result) : new Double(result);
    }

    private Object applyPow(Object lv, Object rv) throws PythonException {
        double result = mathPow(toDouble(lv), toDouble(rv));
        return isIntLike(lv) && isIntLike(rv) && result == (long)result
               ? (Object)new Integer((int)result) : new Double(result);
    }

    private Object negate(Object v) throws PythonException {
        if (v instanceof Integer) return new Integer(-((Integer)v).intValue());
        if (v instanceof Double)  return new Double(-((Double)v).doubleValue());
        throw new PythonException("TypeError: bad operand for unary -");
    }

    // ── Comparisons ────────────────────────────────────────────────────────
    private boolean equals(Object a, Object b) {
        if (a == null || b == null) return a == b;
        if (isNumeric(a) && isNumeric(b))
            return toDoubleSafe(a) == toDoubleSafe(b);
        if (a instanceof Boolean && b instanceof Boolean) return a.equals(b);
        return objToString(a).equals(objToString(b));
    }

    private int compare(Object a, Object b) {
        if (isNumeric(a) && isNumeric(b)) {
            double da = toDoubleSafe(a), db = toDoubleSafe(b);
            return da < db ? -1 : da > db ? 1 : 0;
        }
        return objToString(a).compareTo(objToString(b));
    }

    /** CLDC 1.1 has no java.lang.Number — check numeric types explicitly */
    private boolean isNumeric(Object o) {
        return o instanceof Integer || o instanceof Double;
    }

    private boolean isIn(Object item, Object container) {
        if (container instanceof Vector) {
            Vector v = (Vector) container;
            for (int i=0;i<v.size();i++) if (equals(item, v.elementAt(i))) return true;
        }
        if (container instanceof String)
            return ((String)container).indexOf(objToString(item)) >= 0;
        return false;
    }

    // ── String / line helpers ──────────────────────────────────────────────
    private String[] splitLines(String code) {
        Vector lines = new Vector(); int start = 0;
        for (int i=0;i<=code.length();i++) {
            if (i==code.length() || code.charAt(i)=='\n') {
                lines.addElement(code.substring(start, i)); start = i+1;
            }
        }
        String[] arr = new String[lines.size()];
        for (int i=0;i<arr.length;i++) arr[i]=(String)lines.elementAt(i);
        return arr;
    }

    private int getIndent(String line) {
        int count = 0;
        for (int i=0;i<line.length();i++) {
            if (line.charAt(i)==' ') count++;
            else if (line.charAt(i)=='\t') count+=4;
            else break;
        }
        return count;
    }

    private int findBlockEnd(String[] lines, int start, int end) {
        int base = getIndent(lines[start]);
        for (int i=start+1;i<end;i++) {
            String t = lines[i].trim();
            if (t.length()==0 || t.startsWith("#")) continue;
            if (getIndent(lines[i]) <= base) return i;
        }
        return end;
    }

    private int skipBlock(String[] lines, int start, int end) {
        return findBlockEnd(lines, start, end);
    }

    private Object lookupVar(String name, Hashtable scope) {
        if (scope.containsKey(name))        return scope.get(name);
        if (globalScope.containsKey(name))  return globalScope.get(name);
        if (name.equals("True"))   return Boolean.TRUE;
        if (name.equals("False"))  return Boolean.FALSE;
        if (name.equals("None"))   return "None";
        if (name.equals("math") && mathImported) return "math";
        if (name.equals("math.pi") && mathImported) return new Double(Math.PI);
        if (name.equals("math.e")  && mathImported) return new Double(Math.E);
        return "NameError:" + name;
    }

    private Vector evalList(String expr, Hashtable scope) throws PythonException {
        String inner = expr.substring(1, expr.length()-1).trim();
        Vector v = new Vector();
        if (inner.length()==0) return v;
        if (inner.indexOf(" for ") >= 0 && inner.indexOf(" in ") >= 0) return evalListComp(inner, scope);
        String[] items = splitComma(inner);
        for (int i=0;i<items.length;i++) v.addElement(evalExpr(items[i].trim(), scope));
        return v;
    }

    private Vector evalListComp(String expr, Hashtable scope) throws PythonException {
        int    forIdx  = expr.indexOf(" for ");
        String mapExpr = expr.substring(0, forIdx).trim();
        String rest    = expr.substring(forIdx+5).trim();
        int    inIdx   = rest.indexOf(" in ");
        if (inIdx < 0) return new Vector();
        String varName = rest.substring(0, inIdx).trim();
        String iterStr = rest.substring(inIdx+4).trim();
        String cond    = null;
        int    ifIdx   = iterStr.indexOf(" if ");
        if (ifIdx >= 0) { cond = iterStr.substring(ifIdx+4).trim(); iterStr = iterStr.substring(0, ifIdx).trim(); }
        Object iterObj = evalExpr(iterStr, scope);
        Vector items   = toIterable(iterObj, scope);
        Vector result  = new Vector();
        Hashtable compScope = copyScope(scope);
        for (int i=0;i<items.size();i++) {
            compScope.put(varName, items.elementAt(i));
            if (cond != null && !evalBool(cond, compScope)) continue;
            result.addElement(evalExpr(mapExpr, compScope));
        }
        return result;
    }

    private Vector evalTuple(String inner, Hashtable scope) throws PythonException {
        Vector v = new Vector(); String[] parts = splitComma(inner);
        for (int i=0;i<parts.length;i++) { String p=parts[i].trim(); if(p.length()>0) v.addElement(evalExpr(p,scope)); }
        return v;
    }

    private Vector toIterable(Object obj, Hashtable scope) {
        if (obj instanceof Vector) return (Vector) obj;
        if (obj instanceof String) {
            Vector v = new Vector(); String s=(String)obj;
            for (int i=0;i<s.length();i++) v.addElement(String.valueOf(s.charAt(i)));
            return v;
        }
        return new Vector();
    }

    private String[] splitComma(String s) {
        Vector parts = new Vector(); int start=0,depth=0;
        boolean inStr=false; char strChar=0;
        for (int i=0;i<=s.length();i++) {
            if (i==s.length()) { parts.addElement(s.substring(start).trim()); break; }
            char c=s.charAt(i);
            if (!inStr&&(c=='\''||c=='"')) { inStr=true; strChar=c; }
            else if (inStr&&c==strChar) { inStr=false; }
            if (!inStr) {
                if (c=='('||c=='['||c=='{') depth++;
                else if (c==')'||c==']'||c=='}') depth--;
                else if (c==','&&depth==0) { parts.addElement(s.substring(start,i).trim()); start=i+1; }
            }
        }
        String[] arr=new String[parts.size()];
        for (int i=0;i<arr.length;i++) arr[i]=(String)parts.elementAt(i);
        return arr;
    }

    private Hashtable copyScope(Hashtable src) {
        Hashtable copy = new Hashtable();
        java.util.Enumeration keys = src.keys();
        while (keys.hasMoreElements()) { Object k=keys.nextElement(); copy.put(k,src.get(k)); }
        return copy;
    }

    private String objToString(Object o) {
        if (o==null)            return "None";
        if (o instanceof Boolean) return ((Boolean)o).booleanValue()?"True":"False";
        if (o instanceof Vector)  return vectorToString((Vector)o);
        if (o instanceof Double) {
            double d=((Double)o).doubleValue();
            if (d==(long)d && !Double.isInfinite(d)) return String.valueOf((long)d)+".0";
            return String.valueOf(d);
        }
        return String.valueOf(o);
    }

    private String vectorToString(Vector v) {
        StringBuffer sb=new StringBuffer("[");
        for (int i=0;i<v.size();i++) {
            if (i>0) sb.append(", ");
            Object item=v.elementAt(i);
            if (item instanceof String&&!item.equals("None")&&!item.equals("True")&&!item.equals("False"))
                sb.append("'").append(item).append("'");
            else sb.append(objToString(item));
        }
        sb.append("]"); return sb.toString();
    }

    private double toDouble(Object o) {
        if (o instanceof Integer) return ((Integer)o).doubleValue();
        if (o instanceof Double)  return ((Double)o).doubleValue();
        if (o instanceof Boolean) return ((Boolean)o).booleanValue()?1:0;
        try { return Double.parseDouble(objToString(o)); } catch (Exception e) { return 0; }
    }
    private double toDoubleSafe(Object o) { return toDouble(o); }
    private int    toInt(Object o) {
        if (o instanceof Integer) return ((Integer)o).intValue();
        if (o instanceof Double)  return (int)((Double)o).doubleValue();
        if (o instanceof Boolean) return ((Boolean)o).booleanValue()?1:0;
        try { return Integer.parseInt(objToString(o).trim()); } catch (Exception e) { return 0; }
    }
    private boolean isIntLike(Object o) { return o instanceof Integer || o instanceof Boolean; }
    private boolean isInteger(String s) {
        if (s==null||s.length()==0) return false;
        int st=s.charAt(0)=='-'?1:0; if(st>=s.length()) return false;
        for (int i=st;i<s.length();i++) if(!Character.isDigit(s.charAt(i))) return false;
        return true;
    }
    private boolean isFloat(String s) {
        try { Double.parseDouble(s); return s.indexOf(".") >= 0; } catch (Exception e) { return false; }
    }
    private boolean isNumber(String s) { return isInteger(s)||isFloat(s); }
    private int    parseInt(String s) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; } }
    private double parseDouble(String s) { try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0; } }

    private Vector splitString(String s, String sep) {
        Vector v=new Vector();
        if (sep.equals(" ")) {
            String[] parts=splitWhitespace(s); for(int i=0;i<parts.length;i++) v.addElement(parts[i]);
        } else {
            int start=0,idx; while((idx=s.indexOf(sep,start))>=0) { v.addElement(s.substring(start,idx)); start=idx+sep.length(); }
            v.addElement(s.substring(start));
        }
        return v;
    }
    private String[] splitWhitespace(String s) {
        s=s.trim(); if(s.length()==0) return new String[0];
        Vector v=new Vector(); int start=0;
        for (int i=0;i<=s.length();i++) {
            if (i==s.length()||s.charAt(i)==' '||s.charAt(i)=='\t') {
                if(i>start) v.addElement(s.substring(start,i)); start=i+1;
            }
        }
        String[] arr=new String[v.size()]; for(int i=0;i<arr.length;i++) arr[i]=(String)v.elementAt(i); return arr;
    }
    private String joinVector(Vector v, String sep) {
        StringBuffer sb=new StringBuffer();
        for (int i=0;i<v.size();i++) { if(i>0) sb.append(sep); sb.append(objToString(v.elementAt(i))); }
        return sb.toString();
    }
    private String replaceAll(String s, String from, String to) {
        if(from.length()==0) return s;
        StringBuffer sb=new StringBuffer(); int start=0,idx;
        while((idx=s.indexOf(from,start))>=0) { sb.append(s.substring(start,idx)).append(to); start=idx+from.length(); }
        sb.append(s.substring(start)); return sb.toString();
    }
    private int countOccurrences(String s, String sub) {
        if(sub.length()==0) return s.length()+1;
        int count=0,idx=0; while((idx=s.indexOf(sub,idx))>=0) { count++; idx+=sub.length(); } return count;
    }
    private String lstrip(String s) { int i=0; while(i<s.length()&&s.charAt(i)==' ') i++; return s.substring(i); }
    private String rstrip(String s) { int i=s.length()-1; while(i>=0&&s.charAt(i)==' ') i--; return s.substring(0,i+1); }
    private boolean isDigits(String s) {
        for(int i=0;i<s.length();i++) if(!Character.isDigit(s.charAt(i))) return false; return s.length()>0;
    }
    private boolean isAlpha(String s) {
        for(int i=0;i<s.length();i++) { char c=s.charAt(i); if(!Character.isLowerCase(c)&&!Character.isUpperCase(c)) return false; }
        return s.length()>0;
    }
    private void sortVector(Vector v) {
        for(int i=0;i<v.size()-1;i++) for(int j=0;j<v.size()-i-1;j++) {
            if(compare(v.elementAt(j),v.elementAt(j+1))>0) {
                Object tmp=v.elementAt(j); v.setElementAt(v.elementAt(j+1),j); v.setElementAt(tmp,j+1);
            }
        }
    }
    private void reverseVector(Vector v) {
        for(int i=0,j=v.size()-1;i<j;i++,j--) {
            Object tmp=v.elementAt(i); v.setElementAt(v.elementAt(j),i); v.setElementAt(tmp,j);
        }
    }

    // ── CLDC 1.1 math helpers (Math.pow / Math.log absent in CLDC 1.1) ──────
    /**
     * Math.pow substitute for CLDC 1.1.
     * Uses exp(b * ln(a)) identity; handles integer exponents fast via loop.
     */
    private double mathPow(double base, double exp) {
        if (exp == 0) return 1;
        if (base == 0) return 0;
        // Integer exponent: fast path via repeated multiplication
        if (exp == (long) exp && exp >= 0 && exp <= 100) {
            double result = 1;
            int n = (int) exp;
            double b = base;
            for (int i = 0; i < n; i++) result *= b;
            return result;
        }
        if (exp == (long) exp && exp < 0 && exp >= -100) {
            return 1.0 / mathPow(base, -exp);
        }
        // General case: exp(b * ln(a))
        if (base < 0) return Double.NaN;
        return mathExp(exp * mathLog(base));
    }

    /**
     * Math.log (natural log) substitute for CLDC 1.1.
     * Uses the identity: ln(x) = 2 * atanh((x-1)/(x+1)) via Taylor series.
     */
    private double mathLog(double x) {
        if (x <= 0) return Double.NaN;
        if (x == 1) return 0;
        // Range reduction: ln(x) = ln(m * 2^k) = ln(m) + k*ln(2)
        // Bring x into [0.5, 1.5] for fast convergence
        double ln2 = 0.6931471805599453;
        int k = 0;
        while (x > 1.5) { x /= 2; k++; }
        while (x < 0.5) { x *= 2; k--; }
        // ln(x) around 1: use series ln(x) = (x-1) - (x-1)^2/2 + ...
        double t = x - 1;
        double result = 0, term = t;
        for (int i = 1; i <= 40; i++) {
            result += term / i;
            term *= -t;
        }
        return result + k * ln2;
    }

    /** Math.exp substitute (e^x) used internally by mathPow. */
    private double mathExp(double x) {
        if (x == 0) return 1;
        // Taylor series: e^x = sum x^n/n!
        double result = 1, term = 1;
        for (int i = 1; i <= 50; i++) {
            term *= x / i;
            result += term;
            if (term < 1e-15 && term > -1e-15) break;
        }
        return result;
    }

    // ── Inner exception class ──────────────────────────────────────────────
    private static class PythonException extends Exception {
        public PythonException(String msg) { super(msg); }
    }
}
