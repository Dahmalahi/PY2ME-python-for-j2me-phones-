import java.util.Hashtable;
import java.util.Vector;
import java.util.Stack;

/**
 * PythonInterpreter v2.2 - Full Runtime Engine
 *
 * Supports:
 *   - Variables: int, float, string, boolean, None, lists, dicts
 *   - Arithmetic & comparison operators with full precedence
 *   - if / elif / else  (nested)
 *   - for i in range() / for x in list
 *   - while loops with break / continue
 *   - def / return  (functions with args, default values, recursion)
 *   - class / self / __init__ / inheritance stub
 *   - import math  (sqrt, pi, floor, ceil, pow, sin, cos, tan, abs, log)
 *   - print() - Python 3 style + print stmt Python 2
 *   - input() / raw_input()
 *   - len(), range(), int(), float(), str(), bool(), type()
 *   - list operations: append, remove, pop, insert, sort, reverse, index
 *   - dict: keys(), values(), items(), get(), pop
 *   - string methods: upper, lower, strip, split, join, replace, startswith, endswith,
 *                     find, count, format (basic {}), lstrip, rstrip
 *   - try / except / finally
 *   - lambda expressions
 *   - list comprehensions  [x for x in range(n)]
 *   - Augmented assignment: += -= *= /= //= %= **=
 *   - Multi-line strings (triple quotes)
 *   - Comments (#)
 *   - File I/O bridge: file_read / file_write / file_list etc. (via FileManager)
 *   - JSR-75 storage_info()
 *
 * MIDP 2.0 / CLDC 1.1 compatible.
 */
public class PythonInterpreter {

    // -- Output callback (v2.2: added onDebug) --------------------------------
    public interface OutputListener {
        void onOutput(String line);
        void onError(String line);
        String onInput(String prompt);   // blocking; return user input
        void   onDebug(String dump);     // v2.2: variable-watch / step-trace
    }

    // -- Internal Value type ------------------------------------------------
    private static final int T_INT    = 0;
    private static final int T_FLOAT  = 1;
    private static final int T_STR    = 2;
    private static final int T_BOOL   = 3;
    private static final int T_NONE   = 4;
    private static final int T_LIST   = 5;
    private static final int T_DICT   = 6;
    private static final int T_FUNC   = 7;
    private static final int T_CLASS  = 8;
    private static final int T_OBJ    = 9;

    static class PyValue {
        int    type;
        long   iVal;
        double dVal;
        String sVal;
        boolean bVal;
        Vector  listVal;   // Vector of PyValue
        Hashtable dictVal; // String - PyValue
        // For functions
        String[] funcParams;
        String[] funcLines;
        Hashtable funcDefaults;
        Scope    funcClosure;
        // For classes
        String   className;
        String   parentClass;
        String[] classLines;
        // For objects
        String   objClassName;
        Hashtable objAttrs;

        static PyValue ofInt(long v)    { PyValue p = new PyValue(); p.type = T_INT;   p.iVal = v; return p; }
        static PyValue ofFloat(double v){ PyValue p = new PyValue(); p.type = T_FLOAT; p.dVal = v; return p; }
        static PyValue ofStr(String v)  { PyValue p = new PyValue(); p.type = T_STR;   p.sVal = v; return p; }
        static PyValue ofBool(boolean v){ PyValue p = new PyValue(); p.type = T_BOOL;  p.bVal = v; return p; }
        static PyValue none()           { PyValue p = new PyValue(); p.type = T_NONE;  return p; }
        static PyValue ofList(Vector v) { PyValue p = new PyValue(); p.type = T_LIST;  p.listVal = v; return p; }
        static PyValue ofDict(Hashtable h){ PyValue p = new PyValue(); p.type = T_DICT; p.dictVal = h; return p; }

        boolean isTruthy() {
            switch (type) {
                case T_BOOL:  return bVal;
                case T_INT:   return iVal != 0;
                case T_FLOAT: return dVal != 0.0;
                case T_STR:   return sVal != null && sVal.length() > 0;
                case T_NONE:  return false;
                case T_LIST:  return listVal != null && !listVal.isEmpty();
                case T_DICT:  return dictVal != null && !dictVal.isEmpty();
                default: return true;
            }
        }

        String repr() {
            switch (type) {
                case T_INT:   return String.valueOf(iVal);
                case T_FLOAT: {
                    String s = String.valueOf(dVal);
                    // Clean trailing zeros on whole floats
                    if (s.endsWith(".0")) return s;
                    return s;
                }
                case T_STR:   return sVal;
                case T_BOOL:  return bVal ? "True" : "False";
                case T_NONE:  return "None";
                case T_LIST:  {
                    StringBuffer sb = new StringBuffer("[");
                    for (int i = 0; i < listVal.size(); i++) {
                        if (i > 0) sb.append(", ");
                        PyValue v = (PyValue)listVal.elementAt(i);
                        if (v.type == T_STR) sb.append("'").append(v.sVal).append("'");
                        else sb.append(v.repr());
                    }
                    sb.append("]");
                    return sb.toString();
                }
                case T_DICT:  {
                    StringBuffer sb = new StringBuffer("{");
                    java.util.Enumeration keys = dictVal.keys();
                    boolean first = true;
                    while (keys.hasMoreElements()) {
                        if (!first) sb.append(", ");
                        String k = (String) keys.nextElement();
                        PyValue v = (PyValue) dictVal.get(k);
                        sb.append("'").append(k).append("': ");
                        if (v.type == T_STR) sb.append("'").append(v.sVal).append("'");
                        else sb.append(v.repr());
                        first = false;
                    }
                    sb.append("}");
                    return sb.toString();
                }
                case T_FUNC:  return "<function>";
                case T_CLASS: return "<class '" + className + "'>";
                case T_OBJ:   return "<" + objClassName + " object>";
                default: return "<?>";
            }
        }
    }

    // -- Scope --------------------------------------------------------------
    static class Scope {
        Hashtable vars;
        Scope parent;
        Scope(Scope parent) { this.parent = parent; vars = new Hashtable(); }

        PyValue get(String name) {
            if (vars.containsKey(name)) return (PyValue) vars.get(name);
            if (parent != null) return parent.get(name);
            return null;
        }
        void set(String name, PyValue v) { vars.put(name, v); }
        void setGlobal(String name, PyValue v) {
            if (parent == null) { vars.put(name, v); return; }
            parent.setGlobal(name, v);
        }
        boolean has(String name) { return vars.containsKey(name); }
    }

    // -- Control-flow signals -----------------------------------------------
    static class ReturnSignal extends RuntimeException {
        PyValue value;
        ReturnSignal(PyValue v) { value = v; }
    }
    static class BreakSignal    extends RuntimeException {}
    static class ContinueSignal extends RuntimeException {}

    // -- Fields (v2.2) -------------------------------------------------------
    private OutputListener listener;
    private FileManager    fileManager;
    private Scope          globalScope;
    private boolean        mathImported = false;
    private boolean        running      = false;
    private int            stepLimit    = 50000;
    private boolean        debugMode    = false;
    private int            debugStep    = 0;
    private String         lastLine     = "";

    public PythonInterpreter(OutputListener l, FileManager fm) {
        this.listener    = l;
        this.fileManager = fm;
        globalScope      = new Scope(null);
    }

    public void stop() { running = false; }

    public void setDebugMode(boolean on) { debugMode = on; }

    public void clearScope() { globalScope = new Scope(null); mathImported = false; }

    public String getDebugDump() {
        if (globalScope == null) return "(no scope)";
        StringBuffer sb = new StringBuffer();
        sb.append("=== Global Scope ===\n");
        sb.append("Steps: ").append(debugStep).append("\n");
        sb.append("Last : ").append(lastLine).append("\n\n");
        java.util.Enumeration keys = globalScope.vars.keys();
        int count = 0;
        while (keys.hasMoreElements()) {
            String key = (String) keys.nextElement();
            Object val = globalScope.vars.get(key);
            if (val instanceof PyValue) {
                PyValue pv = (PyValue) val;
                String repr = pv.repr();
                if (repr.length() > 40) repr = repr.substring(0, 37) + "...";
                sb.append(key).append(" = ").append(repr).append("\n");
            }
            count++;
        }
        if (count == 0) sb.append("(empty)\n");
        sb.append("\nHeap: ").append(Runtime.getRuntime().freeMemory()/1024).append(" KB free");
        return sb.toString();
    }

    // -- Execute ------------------------------------------------------------
    public void execute(String source) {
        running = true;
        globalScope = new Scope(null);
        mathImported = false;
        try {
            String[] raw = splitLines(source);
            String[] lines = joinContinuations(raw);
            int[] ptr = {0};
            executeBlock(lines, ptr, globalScope, 0);
        } catch (ReturnSignal rs) {
            // top-level return - fine
        } catch (BreakSignal e) {
            listener.onError("SyntaxError: 'break'/'continue' outside loop");
        } catch (ContinueSignal e) {
            listener.onError("SyntaxError: 'break'/'continue' outside loop");
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg == null) msg = e.getClass().getName();
            listener.onError(msg);
        } finally {
            running = false;
        }
    }

    // -- Line helpers -------------------------------------------------------
    private String[] splitLines(String src) {
        Vector v = new Vector();
        int start = 0;
        // handle triple-quoted strings by tracking state
        for (int i = 0; i <= src.length(); i++) {
            if (i == src.length() || src.charAt(i) == '\n') {
                v.addElement(src.substring(start, i));
                start = i + 1;
            }
        }
        String[] arr = new String[v.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (String) v.elementAt(i);
        return arr;
    }

    private String[] joinContinuations(String[] lines) {
        Vector v = new Vector();
        StringBuffer buf = new StringBuffer();
        for (int i = 0; i < lines.length; i++) {
            String l = lines[i];
            if (l.endsWith("\\")) {
                buf.append(l.substring(0, l.length()-1));
            } else {
                buf.append(l);
                v.addElement(buf.toString());
                buf = new StringBuffer();
            }
        }
        if (buf.length() > 0) v.addElement(buf.toString());
        String[] arr = new String[v.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (String) v.elementAt(i);
        return arr;
    }

    private int getIndent(String line) {
        int n = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ' ')  n++;
            else if (c == '\t') n += 4;
            else break;
        }
        return n;
    }

    private String stripComment(String line) {
        boolean inStr = false;
        char strChar = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inStr) {
                if (c == '\\') { i++; continue; }
                if (c == strChar) inStr = false;
            } else {
                if (c == '\'' || c == '"') { inStr = true; strChar = c; }
                else if (c == '#') return line.substring(0, i);
            }
        }
        return line;
    }

    // -- Block executor -----------------------------------------------------
    private void executeBlock(String[] lines, int[] ptr, Scope scope, int baseIndent) {
        while (ptr[0] < lines.length && running) {
            String raw = lines[ptr[0]];
            String stripped = stripComment(raw).trim();
            if (stripped.length() == 0) { ptr[0]++; continue; }
            int indent = getIndent(raw);
            if (indent < baseIndent) return; // back to parent
            if (indent > baseIndent) { ptr[0]++; continue; } // skip orphan indent

            executeLine(lines, ptr, scope, baseIndent, stripped);
        }
    }

    // -- Collect sub-block lines --------------------------------------------
    private String[] collectBlock(String[] lines, int headerIdx, int headerIndent) {
        Vector v = new Vector();
        int i = headerIdx + 1;
        while (i < lines.length) {
            String raw = lines[i];
            String stripped = stripComment(raw).trim();
            if (stripped.length() == 0) { v.addElement(raw); i++; continue; }
            int ind = getIndent(raw);
            if (ind <= headerIndent) break;
            v.addElement(raw);
            i++;
        }
        String[] arr = new String[v.size()];
        for (int j = 0; j < arr.length; j++) arr[j] = (String) v.elementAt(j);
        return arr;
    }

    // -- Execute single statement -------------------------------------------
    private void executeLine(String[] lines, int[] ptr, Scope scope,
                              int baseIndent, String stmt) {
        // v2.2 debug tracking
        debugStep++;
        lastLine = stmt;
        if (debugMode && listener != null && debugStep % 50 == 0) {
            listener.onDebug(getDebugDump());
        }
        int lineIdx = ptr[0];
        ptr[0]++;

        // import
        if (stmt.startsWith("import ")) {
            handleImport(stmt); return;
        }
        if (stmt.startsWith("from ") && stmt.indexOf(" import ") >= 0) {
            handleFromImport(stmt); return;
        }

        // pass
        if (stmt.equals("pass")) return;

        // global declaration
        if (stmt.startsWith("global ")) return; // handled at assignment

        // del
        if (stmt.startsWith("del ")) {
            String name = stmt.substring(4).trim();
            scope.vars.remove(name); return;
        }

        // assert
        if (stmt.startsWith("assert ")) {
            String expr = stmt.substring(7).trim();
            int comma = expr.indexOf(',');
            String cond = (comma >= 0) ? expr.substring(0, comma).trim() : expr;
            String msg  = (comma >= 0) ? expr.substring(comma+1).trim() : "AssertionError";
            PyValue v = evalExpr(cond, scope);
            if (!v.isTruthy()) throw new RuntimeException("AssertionError: " + msg);
            return;
        }

        // raise
        if (stmt.startsWith("raise ")) {
            String msg = stmt.substring(6).trim();
            if (msg.length() == 0) throw new RuntimeException("Exception");
            // strip Exception("...") -> just get message
            int lp = msg.indexOf('(');
            if (lp >= 0) {
                String inner = msg.substring(lp+1, msg.length()-1).trim();
                msg = evalExpr(inner, scope).repr();
            }
            throw new RuntimeException(msg);
        }

        // print statement (Py2) or print() (Py3)
        if (stmt.startsWith("print ") && !stmt.startsWith("print(")) {
            String arg = stmt.substring(6).trim();
            listener.onOutput(evalExpr(arg, scope).repr());
            return;
        }

        // return
        if (stmt.startsWith("return")) {
            String rest = stmt.substring(6).trim();
            PyValue rv = (rest.length() == 0) ? PyValue.none() : evalExpr(rest, scope);
            throw new ReturnSignal(rv);
        }

        // break / continue
        if (stmt.equals("break"))    throw new BreakSignal();
        if (stmt.equals("continue")) throw new ContinueSignal();

        // if / elif / else
        if (stmt.startsWith("if ") || stmt.startsWith("if(")) {
            handleIf(lines, ptr, scope, baseIndent, stmt, lineIdx); return;
        }

        // for
        if (stmt.startsWith("for ")) {
            handleFor(lines, ptr, scope, baseIndent, stmt, lineIdx); return;
        }

        // while
        if (stmt.startsWith("while ")) {
            handleWhile(lines, ptr, scope, baseIndent, stmt, lineIdx); return;
        }

        // def
        if (stmt.startsWith("def ")) {
            handleDef(lines, scope, baseIndent, stmt, lineIdx); ptr[0] = skipBlock(lines, lineIdx, baseIndent); return;
        }

        // class
        if (stmt.startsWith("class ")) {
            handleClass(lines, scope, baseIndent, stmt, lineIdx); ptr[0] = skipBlock(lines, lineIdx, baseIndent); return;
        }

        // try / except / finally
        if (stmt.equals("try:")) {
            handleTry(lines, ptr, scope, baseIndent, lineIdx); return;
        }

        // with statement (basic - just execute body)
        if (stmt.startsWith("with ")) {
            handleWith(lines, ptr, scope, baseIndent, stmt, lineIdx); return;
        }

        // inline if: expr if cond else expr2  - handled in evalExpr
        // Augmented assignment or assignment
        if (handleAssignment(stmt, scope)) return;

        // Expression statement (print(), function calls, etc.)
        evalExpr(stmt, scope);
    }

    // -- Import -------------------------------------------------------------
    private void handleImport(String stmt) {
        String module = stmt.substring(7).trim();
        if (module.equals("math")) { mathImported = true; return; }
        if (module.equals("random")) return;  // stub
        // ignore others silently
    }

    private void handleFromImport(String stmt) {
        // from math import sqrt etc.
        if (stmt.indexOf("math") >= 0) mathImported = true;
    }

    // -- If/elif/else ------------------------------------------------------
    private void handleIf(String[] lines, int[] ptr, Scope scope,
                           int baseIndent, String stmt, int lineIdx) {
        // collect full if/elif/else chain
        // stmt ends with ':'
        String cond = extractCond(stmt, "if");
        String[] body = collectBlock(lines, lineIdx, baseIndent);

        boolean executed = false;
        if (evalExpr(cond, scope).isTruthy()) {
            int[] bp = {0};
            int bodyIndent = baseIndent + 4;
            // find actual body indent
            for (int i = 0; i < body.length; i++) {
                String t = body[i].trim();
                if (t.length() > 0) { bodyIndent = getIndent(body[i]); break; }
            }
            executeBlock(body, bp, scope, bodyIndent);
            executed = true;
        }

        // skip ptr past body
        ptr[0] = skipBlock(lines, lineIdx, baseIndent);

        // check for elif / else at same indent
        while (ptr[0] < lines.length) {
            String raw = lines[ptr[0]];
            String s = stripComment(raw).trim();
            if (s.length() == 0) { ptr[0]++; continue; }
            int ind = getIndent(raw);
            if (ind != baseIndent) break;
            if (s.startsWith("elif ")) {
                int elseIdx = ptr[0];
                ptr[0]++;
                String elcond = extractCond(s, "elif");
                String[] elbody = collectBlock(lines, elseIdx, baseIndent);
                if (!executed && evalExpr(elcond, scope).isTruthy()) {
                    int[] bp = {0};
                    int bodyIndent = baseIndent + 4;
                    for (int i = 0; i < elbody.length; i++) {
                        String t = elbody[i].trim();
                        if (t.length() > 0) { bodyIndent = getIndent(elbody[i]); break; }
                    }
                    executeBlock(elbody, bp, scope, bodyIndent);
                    executed = true;
                }
                ptr[0] = skipBlock(lines, elseIdx, baseIndent);
            } else if (s.equals("else:")) {
                int elseIdx = ptr[0];
                ptr[0]++;
                if (!executed) {
                    String[] elbody = collectBlock(lines, elseIdx, baseIndent);
                    int[] bp = {0};
                    int bodyIndent = baseIndent + 4;
                    for (int i = 0; i < elbody.length; i++) {
                        String t = elbody[i].trim();
                        if (t.length() > 0) { bodyIndent = getIndent(elbody[i]); break; }
                    }
                    executeBlock(elbody, bp, scope, bodyIndent);
                }
                ptr[0] = skipBlock(lines, elseIdx, baseIndent);
                break;
            } else {
                break;
            }
        }
    }

    private String extractCond(String stmt, String kw) {
        String s = stmt.substring(kw.length()).trim();
        if (s.endsWith(":")) s = s.substring(0, s.length()-1).trim();
        return s;
    }

    // -- For loop ----------------------------------------------------------
    private void handleFor(String[] lines, int[] ptr, Scope scope,
                            int baseIndent, String stmt, int lineIdx) {
        // for VAR in EXPR:
        // or  for VAR1, VAR2 in EXPR:
        String inner = stmt.substring(4).trim();
        if (inner.endsWith(":")) inner = inner.substring(0, inner.length()-1).trim();
        int inIdx = inner.indexOf(" in ");
        if (inIdx < 0) { listener.onError("SyntaxError: invalid for"); ptr[0] = skipBlock(lines, lineIdx, baseIndent); return; }
        String varPart = inner.substring(0, inIdx).trim();
        String iterExpr = inner.substring(inIdx + 4).trim();

        String[] body = collectBlock(lines, lineIdx, baseIndent);
        ptr[0] = skipBlock(lines, lineIdx, baseIndent);

        PyValue iterable = evalExpr(iterExpr, scope);
        Vector items = toIterable(iterable);
        if (items == null) { listener.onError("TypeError: not iterable"); return; }

        // detect tuple unpacking
        String[] vars = null;
        if (varPart.indexOf(',') >= 0) {
            vars = splitStr(varPart, ",");
            for (int i = 0; i < vars.length; i++) vars[i] = vars[i].trim();
        }

        int steps = 0;
        outer:
        for (int i = 0; i < items.size() && running; i++) {
            if (++steps > stepLimit) { listener.onError("RuntimeError: loop limit exceeded"); break; }
            PyValue item = (PyValue) items.elementAt(i);
            if (vars != null) {
                // unpack tuple/list
                Vector sub = (item.type == T_LIST) ? item.listVal : null;
                for (int j = 0; j < vars.length; j++) {
                    PyValue val = (sub != null && j < sub.size()) ? (PyValue)sub.elementAt(j) : PyValue.none();
                    scope.set(vars[j], val);
                }
            } else {
                scope.set(varPart, item);
            }
            int[] bp = {0};
            int bodyIndent = baseIndent + 4;
            for (int k = 0; k < body.length; k++) {
                String t = body[k].trim();
                if (t.length() > 0) { bodyIndent = getIndent(body[k]); break; }
            }
            try {
                executeBlock(body, bp, new Scope(scope), bodyIndent);
            } catch (BreakSignal e) {
                break outer;
            } catch (ContinueSignal e) {
                continue;
            }
        }
    }

    private Vector toIterable(PyValue v) {
        if (v.type == T_LIST) return v.listVal;
        if (v.type == T_STR) {
            Vector vec = new Vector();
            for (int i = 0; i < v.sVal.length(); i++)
                vec.addElement(PyValue.ofStr(String.valueOf(v.sVal.charAt(i))));
            return vec;
        }
        if (v.type == T_DICT) {
            Vector vec = new Vector();
            java.util.Enumeration keys = v.dictVal.keys();
            while (keys.hasMoreElements()) vec.addElement(PyValue.ofStr((String)keys.nextElement()));
            return vec;
        }
        return null;
    }

    // -- While loop --------------------------------------------------------
    private void handleWhile(String[] lines, int[] ptr, Scope scope,
                              int baseIndent, String stmt, int lineIdx) {
        String cond = extractCond(stmt, "while");
        String[] body = collectBlock(lines, lineIdx, baseIndent);
        ptr[0] = skipBlock(lines, lineIdx, baseIndent);

        int bodyIndent = baseIndent + 4;
        for (int k = 0; k < body.length; k++) {
            String t = body[k].trim();
            if (t.length() > 0) { bodyIndent = getIndent(body[k]); break; }
        }

        int steps = 0;
        while (running) {
            if (++steps > stepLimit) { listener.onError("RuntimeError: infinite loop guard"); break; }
            if (!evalExpr(cond, scope).isTruthy()) break;
            int[] bp = {0};
            try {
                executeBlock(body, bp, new Scope(scope), bodyIndent);
            } catch (BreakSignal e) {
                break;
            } catch (ContinueSignal e) {
                continue;
            }
        }
    }

    // -- def ---------------------------------------------------------------
    private void handleDef(String[] lines, Scope scope,
                            int baseIndent, String stmt, int lineIdx) {
        // def name(params):
        int lp = stmt.indexOf('(');
        int rp = stmt.lastIndexOf(')');
        if (lp < 0 || rp < 0) { listener.onError("SyntaxError: invalid def"); return; }
        String name = stmt.substring(4, lp).trim();
        String paramStr = stmt.substring(lp+1, rp).trim();
        String[] body = collectBlock(lines, lineIdx, baseIndent);

        PyValue func = new PyValue();
        func.type = T_FUNC;
        func.funcClosure = scope;
        func.funcLines = body;
        func.funcDefaults = new Hashtable();

        // parse params
        Vector params = new Vector();
        if (paramStr.length() > 0) {
            String[] parts = splitByComma(paramStr);
            for (int i = 0; i < parts.length; i++) {
                String p = parts[i].trim();
                if (p.startsWith("*") || p.startsWith("**")) continue; // skip *args
                int eq = p.indexOf('=');
                if (eq >= 0) {
                    String pname = p.substring(0, eq).trim();
                    String pdef  = p.substring(eq+1).trim();
                    params.addElement(pname);
                    func.funcDefaults.put(pname, pdef);
                } else {
                    params.addElement(p);
                }
            }
        }
        func.funcParams = new String[params.size()];
        for (int i = 0; i < func.funcParams.length; i++) func.funcParams[i] = (String)params.elementAt(i);

        scope.set(name, func);
    }

    // -- class -------------------------------------------------------------
    private void handleClass(String[] lines, Scope scope,
                              int baseIndent, String stmt, int lineIdx) {
        // class Name: or class Name(Parent):
        String nameAndParent = stmt.substring(6).trim();
        if (nameAndParent.endsWith(":")) nameAndParent = nameAndParent.substring(0, nameAndParent.length()-1).trim();
        String cname = nameAndParent, parent = null;
        int lp = nameAndParent.indexOf('(');
        if (lp >= 0) {
            cname  = nameAndParent.substring(0, lp).trim();
            parent = nameAndParent.substring(lp+1, nameAndParent.length()-1).trim();
        }

        String[] body = collectBlock(lines, lineIdx, baseIndent);
        PyValue cls = new PyValue();
        cls.type       = T_CLASS;
        cls.className  = cname;
        cls.parentClass = parent;
        cls.classLines = body;
        scope.set(cname, cls);
    }

    // -- try/except/finally ------------------------------------------------
    private void handleTry(String[] lines, int[] ptr, Scope scope,
                            int baseIndent, int tryIdx) {
        String[] tryBody = collectBlock(lines, tryIdx, baseIndent);
        ptr[0] = skipBlock(lines, tryIdx, baseIndent);

        // look for except / else / finally at same indent
        String excVar = null;
        String[] excBody = null;
        String[] finallyBody = null;

        while (ptr[0] < lines.length) {
            String raw = lines[ptr[0]];
            String s = stripComment(raw).trim();
            if (s.length() == 0) { ptr[0]++; continue; }
            int ind = getIndent(raw);
            if (ind != baseIndent) break;
            if (s.startsWith("except")) {
                int ei = ptr[0];
                ptr[0]++;
                // parse "except Exception as e:" or "except:"
                if (s.indexOf(" as ") >= 0) {
                    int asIdx = s.indexOf(" as ");
                    excVar = s.substring(asIdx + 4).trim();
                    if (excVar.endsWith(":")) excVar = excVar.substring(0, excVar.length()-1).trim();
                }
                excBody = collectBlock(lines, ei, baseIndent);
                ptr[0] = skipBlock(lines, ei, baseIndent);
            } else if (s.startsWith("else:")) {
                int ei = ptr[0]; ptr[0]++;
                ptr[0] = skipBlock(lines, ei, baseIndent);
            } else if (s.startsWith("finally:")) {
                int fi = ptr[0]; ptr[0]++;
                finallyBody = collectBlock(lines, fi, baseIndent);
                ptr[0] = skipBlock(lines, fi, baseIndent);
                break;
            } else {
                break;
            }
        }

        int bodyIndent = baseIndent + 4;
        for (int k = 0; k < tryBody.length; k++) {
            String t = tryBody[k].trim();
            if (t.length() > 0) { bodyIndent = getIndent(tryBody[k]); break; }
        }

        boolean caught = false;
        try {
            int[] bp = {0};
            executeBlock(tryBody, bp, new Scope(scope), bodyIndent);
        } catch (ReturnSignal e) {
            throw e;
        } catch (BreakSignal e) {
            throw e;
        } catch (ContinueSignal e) {
            throw e;
        } catch (RuntimeException e) {
            caught = true;
            if (excBody != null) {
                Scope excScope = new Scope(scope);
                if (excVar != null) excScope.set(excVar, PyValue.ofStr(e.getMessage() != null ? e.getMessage() : "Exception"));
                int[] bp = {0};
                int ei = baseIndent + 4;
                for (int k = 0; k < excBody.length; k++) {
                    String t = excBody[k].trim();
                    if (t.length() > 0) { ei = getIndent(excBody[k]); break; }
                }
                executeBlock(excBody, bp, excScope, ei);
            }
        } finally {
            if (finallyBody != null) {
                int[] bp = {0};
                int fi = baseIndent + 4;
                for (int k = 0; k < finallyBody.length; k++) {
                    String t = finallyBody[k].trim();
                    if (t.length() > 0) { fi = getIndent(finallyBody[k]); break; }
                }
                executeBlock(finallyBody, bp, new Scope(scope), fi);
            }
        }
    }

    // -- with --------------------------------------------------------------
    private void handleWith(String[] lines, int[] ptr, Scope scope,
                             int baseIndent, String stmt, int lineIdx) {
        // basic: just execute the body
        String[] body = collectBlock(lines, lineIdx, baseIndent);
        ptr[0] = skipBlock(lines, lineIdx, baseIndent);
        int bi = baseIndent + 4;
        for (int k = 0; k < body.length; k++) {
            String t = body[k].trim();
            if (t.length() > 0) { bi = getIndent(body[k]); break; }
        }
        int[] bp = {0};
        executeBlock(body, bp, new Scope(scope), bi);
    }

    // -- Assignment --------------------------------------------------------
    private boolean handleAssignment(String stmt, Scope scope) {
        // detect augmented: +=, -=, *=, /=, //=, %=, **=
        String[] augOps = {"**=", "//=", "+=", "-=", "*=", "/=", "%="};
        for (int oi = 0; oi < augOps.length; oi++) {
            String op = augOps[oi];
            int idx = stmt.indexOf(op);
            if (idx > 0) {
                String lhs = stmt.substring(0, idx).trim();
                String rhs = stmt.substring(idx + op.length()).trim();
                PyValue cur = evalExpr(lhs, scope);
                PyValue rv  = evalExpr(rhs, scope);
                PyValue res = augOp(cur, op, rv);
                assignTo(lhs, res, scope);
                return true;
            }
        }

        // plain assignment - find = not inside brackets/strings
        int eqIdx = findAssignEq(stmt);
        if (eqIdx < 0) return false;

        String lhs = stmt.substring(0, eqIdx).trim();
        String rhs = stmt.substring(eqIdx+1).trim();

        // tuple unpacking: a, b = expr  or  a, b = x, y
        if (lhs.indexOf(',') >= 0) {
            PyValue rv = evalExpr(rhs, scope);
            String[] names = splitStr(lhs, ",");
            Vector items;
            if (rv.type == T_LIST) {
                items = rv.listVal;
            } else {
                items = new Vector();
                items.addElement(rv);
            }
            for (int i = 0; i < names.length; i++) {
                String n = names[i].trim();
                if (n.length() == 0) continue;
                PyValue val = (i < items.size()) ? (PyValue)items.elementAt(i) : PyValue.none();
                scope.set(n, val);
            }
            return true;
        }

        PyValue rv = evalExpr(rhs, scope);
        assignTo(lhs, rv, scope);
        return true;
    }

    private int findAssignEq(String stmt) {
        int depth = 0;
        boolean inStr = false; char strChar = 0;
        for (int i = 0; i < stmt.length(); i++) {
            char c = stmt.charAt(i);
            if (inStr) {
                if (c == '\\') { i++; continue; }
                if (c == strChar) inStr = false;
                continue;
            }
            if (c == '\'' || c == '"') { inStr = true; strChar = c; continue; }
            if (c == '(' || c == '[' || c == '{') { depth++; continue; }
            if (c == ')' || c == ']' || c == '}') { depth--; continue; }
            if (depth == 0 && c == '=' && i+1 < stmt.length() && stmt.charAt(i+1) != '=') {
                // make sure not !=, <=, >=
                if (i > 0) {
                    char prev = stmt.charAt(i-1);
                    if (prev == '!' || prev == '<' || prev == '>' || prev == '=' || prev == '+' ||
                        prev == '-' || prev == '*' || prev == '/' || prev == '%') continue;
                }
                return i;
            }
        }
        return -1;
    }

    private void assignTo(String lhs, PyValue val, Scope scope) {
        // subscript: obj[key] = val
        int lb = lhs.lastIndexOf('[');
        if (lb >= 0 && lhs.endsWith("]")) {
            String objExpr = lhs.substring(0, lb).trim();
            String keyExpr = lhs.substring(lb+1, lhs.length()-1).trim();
            PyValue obj = evalExpr(objExpr, scope);
            PyValue key = evalExpr(keyExpr, scope);
            if (obj.type == T_LIST) {
                int idx = (int) toInt(key);
                if (idx < 0) idx += obj.listVal.size();
                if (idx >= 0 && idx < obj.listVal.size()) obj.listVal.setElementAt(val, idx);
            } else if (obj.type == T_DICT) {
                obj.dictVal.put(key.repr(), val);
            }
            return;
        }
        // attribute: obj.attr = val
        int dot = lhs.lastIndexOf('.');
        if (dot > 0) {
            String objExpr = lhs.substring(0, dot).trim();
            String attr    = lhs.substring(dot+1).trim();
            PyValue obj = evalExpr(objExpr, scope);
            if (obj.type == T_OBJ) {
                if (obj.objAttrs == null) obj.objAttrs = new Hashtable();
                obj.objAttrs.put(attr, val);
            }
            return;
        }
        scope.set(lhs, val);
    }

    private PyValue augOp(PyValue cur, String op, PyValue rv) {
        if (op.equals("+=")) {
            if (cur.type == T_STR)  return PyValue.ofStr(cur.sVal + rv.repr());
            if (cur.type == T_LIST) { cur.listVal.addElement(rv); return cur; }
            return arith(cur, rv, "+");
        }
        if (op.equals("-="))  return arith(cur, rv, "-");
        if (op.equals("*="))  return arith(cur, rv, "*");
        if (op.equals("/="))  return arith(cur, rv, "/");
        if (op.equals("//=")) return arith(cur, rv, "//");
        if (op.equals("%="))  return arith(cur, rv, "%");
        if (op.equals("**=")) return arith(cur, rv, "**");
        return cur;
    }

    // -- Skip block --------------------------------------------------------
    private int skipBlock(String[] lines, int headerIdx, int headerIndent) {
        int i = headerIdx + 1;
        while (i < lines.length) {
            String raw = lines[i];
            String s = stripComment(raw).trim();
            if (s.length() == 0) { i++; continue; }
            int ind = getIndent(raw);
            if (ind <= headerIndent) return i;
            i++;
        }
        return i;
    }

    // ----------------------------------------------------------------------
    // -- Expression Evaluator ----------------------------------------------
    // ----------------------------------------------------------------------

    PyValue evalExpr(String expr, Scope scope) {
        expr = expr.trim();
        if (expr.length() == 0) return PyValue.none();

        // ternary: X if COND else Y
        int ifIdx = findKeywordOutside(expr, " if ");
        int elseIdx = (ifIdx >= 0) ? findKeywordOutside(expr.substring(ifIdx+4), " else ") : -1;
        if (ifIdx > 0 && elseIdx >= 0) {
            String trueExpr  = expr.substring(0, ifIdx).trim();
            String rest      = expr.substring(ifIdx + 4);
            int ei = findKeywordOutside(rest, " else ");
            String condExpr  = rest.substring(0, ei).trim();
            String falseExpr = rest.substring(ei + 6).trim();
            return evalExpr(evalExpr(condExpr, scope).isTruthy() ? trueExpr : falseExpr, scope);
        }

        // or
        int orIdx = findBinaryOp(expr, " or ");
        if (orIdx >= 0) {
            PyValue l = evalExpr(expr.substring(0, orIdx), scope);
            if (l.isTruthy()) return l;
            return evalExpr(expr.substring(orIdx + 4), scope);
        }

        // and
        int andIdx = findBinaryOp(expr, " and ");
        if (andIdx >= 0) {
            PyValue l = evalExpr(expr.substring(0, andIdx), scope);
            if (!l.isTruthy()) return l;
            return evalExpr(expr.substring(andIdx + 5), scope);
        }

        // not
        if (expr.startsWith("not ")) {
            return PyValue.ofBool(!evalExpr(expr.substring(4), scope).isTruthy());
        }

        // comparison: ==, !=, <=, >=, <, >, in, not in, is, is not
        PyValue cmp = tryComparison(expr, scope);
        if (cmp != null) return cmp;

        // bitwise | & ^ ~ << >>
        // (kept simple - handled via arithmetic precedence below)

        // list comprehension [expr for var in iter (if cond)]
        if (expr.startsWith("[") && expr.indexOf(" for ") >= 0 && expr.indexOf(" in ") >= 0) {
            return evalListComp(expr, scope);
        }

        // + - (lowest arithmetic)
        PyValue add = tryAddSub(expr, scope);
        if (add != null) return add;

        // * / // % ** (higher arithmetic)
        PyValue mul = tryMulDiv(expr, scope);
        if (mul != null) return mul;

        // unary minus
        if (expr.startsWith("-") && expr.length() > 1) {
            PyValue v = evalExpr(expr.substring(1), scope);
            if (v.type == T_INT)   return PyValue.ofInt(-v.iVal);
            if (v.type == T_FLOAT) return PyValue.ofFloat(-v.dVal);
        }

        // unary plus
        if (expr.startsWith("+") && expr.length() > 1) {
            return evalExpr(expr.substring(1), scope);
        }

        // atom
        return evalAtom(expr, scope);
    }

    // Find operator not inside parens/brackets/strings
    private int findBinaryOp(String expr, String op) {
        int depth = 0; boolean inStr = false; char sc = 0;
        for (int i = 0; i <= expr.length() - op.length(); i++) {
            char c = expr.charAt(i);
            if (inStr) {
                if (c == '\\') { i++; continue; }
                if (c == sc) inStr = false;
                continue;
            }
            if (c == '\'' || c == '"') { inStr = true; sc = c; continue; }
            if (c == '(' || c == '[' || c == '{') { depth++; continue; }
            if (c == ')' || c == ']' || c == '}') { depth--; continue; }
            if (depth == 0 && expr.substring(i).startsWith(op)) return i;
        }
        return -1;
    }

    private int findKeywordOutside(String expr, String kw) {
        return findBinaryOp(expr, kw);
    }

    private PyValue tryComparison(String expr, Scope scope) {
        String[] ops = {" not in ", " is not ", "==", "!=", "<=", ">=", " in ", " is ", "<", ">"};
        for (int oi = 0; oi < ops.length; oi++) {
            String op = ops[oi];
            int idx = findBinaryOp(expr, op);
            if (idx < 0) continue;
            String lhs = expr.substring(0, idx).trim();
            String rhs = expr.substring(idx + op.length()).trim();
            PyValue l = evalExpr(lhs, scope);
            PyValue r = evalExpr(rhs, scope);
            return PyValue.ofBool(compare(l, r, op.trim()));
        }
        return null;
    }

    private boolean compare(PyValue l, PyValue r, String op) {
        if (op.equals("==")) return pyEquals(l, r);
        if (op.equals("!=")) return !pyEquals(l, r);
        if (op.equals("is")) return l == r || pyEquals(l, r);
        if (op.equals("is not")) return !(l == r || pyEquals(l, r));
        if (op.equals("in")) {
            if (r.type == T_STR && l.type == T_STR) return r.sVal.indexOf(l.sVal) >= 0;
            if (r.type == T_LIST) { for (int i = 0; i < r.listVal.size(); i++) if (pyEquals(l,(PyValue)r.listVal.elementAt(i))) return true; return false; }
            if (r.type == T_DICT) return r.dictVal.containsKey(l.repr());
            return false;
        }
        if (op.equals("not in")) return !compare(l, r, "in");
        // numeric comparisons
        double lv = toDouble(l), rv = toDouble(r);
        if (l.type == T_STR && r.type == T_STR) {
            int c = l.sVal.compareTo(r.sVal);
            if (op.equals("<")) return c < 0;
            if (op.equals(">")) return c > 0;
            if (op.equals("<=")) return c <= 0;
            if (op.equals(">=")) return c >= 0;
        }
        if (op.equals("<"))  return lv < rv;
        if (op.equals(">"))  return lv > rv;
        if (op.equals("<=")) return lv <= rv;
        if (op.equals(">=")) return lv >= rv;
        return false;
    }

    private boolean pyEquals(PyValue a, PyValue b) {
        if (a.type != b.type) {
            // int/float comparison
            if ((a.type == T_INT || a.type == T_FLOAT) && (b.type == T_INT || b.type == T_FLOAT))
                return toDouble(a) == toDouble(b);
            if (a.type == T_BOOL) return (a.bVal ? 1 : 0) == toDouble(b);
            if (b.type == T_BOOL) return toDouble(a) == (b.bVal ? 1 : 0);
            return false;
        }
        switch (a.type) {
            case T_INT:  return a.iVal == b.iVal;
            case T_FLOAT:return a.dVal == b.dVal;
            case T_STR:  return a.sVal.equals(b.sVal);
            case T_BOOL: return a.bVal == b.bVal;
            case T_NONE: return true;
            default: return a == b;
        }
    }

    private PyValue tryAddSub(String expr, Scope scope) {
        // scan right-to-left for + or - at depth 0
        int depth = 0; boolean inStr = false; char sc = 0;
        for (int i = expr.length()-1; i >= 1; i--) {
            char c = expr.charAt(i);
            if (c == ')' || c == ']' || c == '}') depth++;
            else if (c == '(' || c == '[' || c == '{') depth--;
            else if (c == '\'' || c == '"') { inStr = !inStr; sc = c; }
            if (depth == 0 && !inStr) {
                if ((c == '+' || c == '-') && i > 0) {
                    char prev = expr.charAt(i-1);
                    // not after operator chars
                    if (prev == '*' || prev == '/' || prev == '%' || prev == '^' ||
                        prev == '(' || prev == ',' || prev == '=' || prev == '+' || prev == '-')
                        continue;
                    if (c == '-' && (i == 0)) continue;
                    String lhs = expr.substring(0, i).trim();
                    String rhs = expr.substring(i+1).trim();
                    if (lhs.length() == 0) continue;
                    PyValue l = evalExpr(lhs, scope);
                    PyValue r = evalExpr(rhs, scope);
                    return arith(l, r, String.valueOf(c));
                }
            }
        }
        return null;
    }

    private PyValue tryMulDiv(String expr, Scope scope) {
        int depth = 0; boolean inStr = false;
        for (int i = expr.length()-1; i >= 1; i--) {
            char c = expr.charAt(i);
            if (c == ')' || c == ']' || c == '}') depth++;
            else if (c == '(' || c == '[' || c == '{') depth--;
            else if (c == '\'' || c == '"') inStr = !inStr;
            if (depth == 0 && !inStr) {
                if (c == '*' && i+1 < expr.length() && expr.charAt(i+1) == '*') {
                    String lhs = expr.substring(0, i).trim();
                    String rhs = expr.substring(i+2).trim();
                    if (lhs.length() > 0) return arith(evalExpr(lhs, scope), evalExpr(rhs, scope), "**");
                }
                if (c == '/' && i+1 < expr.length() && expr.charAt(i+1) == '/') {
                    String lhs = expr.substring(0, i).trim();
                    String rhs = expr.substring(i+2).trim();
                    if (lhs.length() > 0) return arith(evalExpr(lhs, scope), evalExpr(rhs, scope), "//");
                }
                if ((c == '*' || c == '/' || c == '%') &&
                    (i == 0 || expr.charAt(i-1) != '*') &&
                    (i+1 >= expr.length() || expr.charAt(i+1) != '/')) {
                    String lhs = expr.substring(0, i).trim();
                    String rhs = expr.substring(i+1).trim();
                    if (lhs.length() > 0) return arith(evalExpr(lhs, scope), evalExpr(rhs, scope), String.valueOf(c));
                }
            }
        }
        return null;
    }

    private PyValue arith(PyValue l, PyValue r, String op) {
        // String repetition: "x" * 3
        if (op.equals("*") && l.type == T_STR && (r.type == T_INT || r.type == T_BOOL)) {
            StringBuffer sb = new StringBuffer();
            int n = (int) toInt(r);
            for (int i = 0; i < n; i++) sb.append(l.sVal);
            return PyValue.ofStr(sb.toString());
        }
        // String concat
        if (op.equals("+") && l.type == T_STR)  return PyValue.ofStr(l.sVal + r.repr());
        if (op.equals("+") && r.type == T_STR)  return PyValue.ofStr(l.repr() + r.sVal);
        // List concat
        if (op.equals("+") && l.type == T_LIST && r.type == T_LIST) {
            Vector v = new Vector(); for (int i=0;i<l.listVal.size();i++) v.addElement(l.listVal.elementAt(i));
            for (int i=0;i<r.listVal.size();i++) v.addElement(r.listVal.elementAt(i));
            return PyValue.ofList(v);
        }

        double lv = toDouble(l), rv = toDouble(r);
        boolean bothInt = (l.type == T_INT || l.type == T_BOOL) && (r.type == T_INT || r.type == T_BOOL);

        if (op.equals("+"))  return bothInt ? PyValue.ofInt((long)(lv+rv)) : PyValue.ofFloat(lv+rv);
        if (op.equals("-"))  return bothInt ? PyValue.ofInt((long)(lv-rv)) : PyValue.ofFloat(lv-rv);
        if (op.equals("*"))  return bothInt ? PyValue.ofInt((long)(lv*rv)) : PyValue.ofFloat(lv*rv);
        if (op.equals("/"))  return PyValue.ofFloat(rv == 0 ? 0 : lv/rv);
        if (op.equals("//")) return PyValue.ofInt(rv == 0 ? 0 : (long)Math.floor(lv/rv));
        if (op.equals("%"))  return bothInt ? PyValue.ofInt(rv == 0 ? 0 : (long)lv % (long)rv) : PyValue.ofFloat(lv % rv);
        if (op.equals("**")) return bothInt && rv >= 0 ? PyValue.ofInt((long)powD(lv,rv)) : PyValue.ofFloat(powD(lv,rv));
        return PyValue.none();
    }

    // -- List comprehension ------------------------------------------------
    private PyValue evalListComp(String expr, Scope scope) {
        // [expr for var in iter] or [expr for var in iter if cond]
        String inner = expr.substring(1, expr.length()-1).trim();
        int forIdx = inner.indexOf(" for ");
        if (forIdx < 0) return evalList(expr, scope);
        String valExpr = inner.substring(0, forIdx).trim();
        String rest    = inner.substring(forIdx + 5).trim();
        int inIdx = rest.indexOf(" in ");
        if (inIdx < 0) return PyValue.ofList(new Vector());
        String var    = rest.substring(0, inIdx).trim();
        String iterAndCond = rest.substring(inIdx+4).trim();
        String iterExpr, condExpr = null;
        int ifIdx = iterAndCond.indexOf(" if ");
        if (ifIdx >= 0) {
            iterExpr = iterAndCond.substring(0, ifIdx).trim();
            condExpr = iterAndCond.substring(ifIdx+4).trim();
        } else {
            iterExpr = iterAndCond;
        }
        PyValue iterable = evalExpr(iterExpr, scope);
        Vector items = toIterable(iterable);
        if (items == null) return PyValue.ofList(new Vector());
        Vector result = new Vector();
        for (int i = 0; i < items.size(); i++) {
            Scope ls = new Scope(scope);
            ls.set(var, (PyValue)items.elementAt(i));
            if (condExpr != null && !evalExpr(condExpr, ls).isTruthy()) continue;
            result.addElement(evalExpr(valExpr, ls));
        }
        return PyValue.ofList(result);
    }

    // -- Atom evaluation ---------------------------------------------------
    private PyValue evalAtom(String expr, Scope scope) {
        if (expr.length() == 0) return PyValue.none();

        // Parenthesised expression
        if (expr.startsWith("(") && expr.endsWith(")") && matchingClose(expr, 0) == expr.length()-1) {
            String inner = expr.substring(1, expr.length()-1).trim();
            // tuple?
            if (inner.indexOf(',') >= 0) {
                String[] parts = splitByComma(inner);
                Vector v = new Vector();
                for (int i = 0; i < parts.length; i++) v.addElement(evalExpr(parts[i].trim(), scope));
                return PyValue.ofList(v);
            }
            return evalExpr(inner, scope);
        }

        // List literal
        if (expr.startsWith("[")) return evalList(expr, scope);

        // Dict literal
        if (expr.startsWith("{")) return evalDict(expr, scope);

        // String literals
        if ((expr.startsWith("\"\"\"") && expr.endsWith("\"\"\"")) ||
            (expr.startsWith("'''") && expr.endsWith("'''"))) {
            return PyValue.ofStr(expr.substring(3, expr.length()-3));
        }
        if ((expr.startsWith("\"") && expr.endsWith("\"")) ||
            (expr.startsWith("'") && expr.endsWith("'"))) {
            return PyValue.ofStr(unescapeStr(expr.substring(1, expr.length()-1)));
        }

        // Numeric literals
        if (isInteger(expr)) return PyValue.ofInt(Long.parseLong(expr));
        if (isFloat(expr))   return PyValue.ofFloat(Double.parseDouble(expr));

        // Boolean / None
        if (expr.equals("True"))  return PyValue.ofBool(true);
        if (expr.equals("False")) return PyValue.ofBool(false);
        if (expr.equals("None"))  return PyValue.none();

        // lambda
        if (expr.startsWith("lambda ")) return evalLambda(expr, scope);

        // Subscript / attribute access / call - check rightmost bracket
        // a[b], a.b, a(b)
        PyValue chained = evalChained(expr, scope);
        if (chained != null) return chained;

        // Variable lookup
        PyValue v = scope.get(expr);
        if (v != null) return v;

        // Try as function call without parens (shouldn't happen)
        throw new RuntimeException("NameError: name '" + expr + "' is not defined");
    }

    private PyValue evalLambda(String expr, Scope scope) {
        // lambda x, y: expr
        String body = expr.substring(7).trim();
        int colonIdx = body.indexOf(':');
        if (colonIdx < 0) return PyValue.none();
        String paramStr = body.substring(0, colonIdx).trim();
        String bodyExpr = body.substring(colonIdx+1).trim();

        PyValue func = new PyValue();
        func.type = T_FUNC;
        func.funcClosure = scope;
        func.funcLines = new String[]{"    return " + bodyExpr};
        func.funcDefaults = new Hashtable();
        if (paramStr.length() > 0) {
            String[] parts = splitStr(paramStr, ",");
            func.funcParams = new String[parts.length];
            for (int i = 0; i < parts.length; i++) func.funcParams[i] = parts[i].trim();
        } else {
            func.funcParams = new String[0];
        }
        return func;
    }

    // -- Chained: attr access, subscript, call -----------------------------
    private PyValue evalChained(String expr, Scope scope) {
        // Find a call, subscript, or attribute at top level
        // Walk from right to find outermost operation
        int depth = 0;
        boolean inStr = false; char sc = 0;
        for (int i = expr.length()-1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')' || c == ']' || c == '}') { depth++; continue; }
            if (c == '(' || c == '[' || c == '{') {
                depth--;
                if (depth < 0) return null; // unbalanced
                if (depth == 0) {
                    if (c == '(') {
                        // function call
                        String funcExpr = expr.substring(0, i).trim();
                        String argStr   = expr.substring(i+1, expr.length()-1).trim();
                        if (funcExpr.length() == 0) return null;
                        return evalCall(funcExpr, argStr, scope);
                    }
                    if (c == '[') {
                        String objExpr = expr.substring(0, i).trim();
                        String keyExpr = expr.substring(i+1, expr.length()-1).trim();
                        if (objExpr.length() == 0) return null;
                        PyValue obj = evalExpr(objExpr, scope);
                        return evalSubscript(obj, keyExpr, scope);
                    }
                }
            }
        }
        // Attribute access: last dot at depth 0
        depth = 0; inStr = false;
        for (int i = expr.length()-1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')' || c == ']') depth++;
            else if (c == '(' || c == '[') depth--;
            if (depth == 0 && c == '.') {
                String objExpr  = expr.substring(0, i).trim();
                String attrPart = expr.substring(i+1).trim();
                if (objExpr.length() == 0 || attrPart.length() == 0) return null;
                // Check it's not a float literal
                if (isInteger(objExpr)) return null;
                PyValue obj = evalExpr(objExpr, scope);
                return getAttr(obj, attrPart, scope);
            }
        }
        return null;
    }

    // -- Subscript ---------------------------------------------------------
    private PyValue evalSubscript(PyValue obj, String keyExpr, Scope scope) {
        // slice: a:b or a:b:c
        if (keyExpr.indexOf(":") >= 0) {
            String[] parts = splitStr(keyExpr, ":", -1);
            int start = 0, end = -1;
            if (parts[0].trim().length() > 0) start = (int) toInt(evalExpr(parts[0].trim(), scope));
            if (parts[1].trim().length() > 0) end   = (int) toInt(evalExpr(parts[1].trim(), scope));
            if (obj.type == T_STR) {
                int len = obj.sVal.length();
                if (start < 0) start = Math.max(0, len + start);
                if (end < 0 && parts[1].trim().length() > 0) end = Math.max(0, len + end);
                if (end < 0 || end > len) end = len;
                if (start > len) start = len;
                return PyValue.ofStr(start <= end ? obj.sVal.substring(start, end) : "");
            }
            if (obj.type == T_LIST) {
                int len = obj.listVal.size();
                if (start < 0) start = Math.max(0, len + start);
                if (end < 0 && parts[1].trim().length() > 0) end = Math.max(0, len + end);
                if (end < 0 || end > len) end = len;
                Vector v = new Vector();
                for (int i = start; i < end; i++) v.addElement(obj.listVal.elementAt(i));
                return PyValue.ofList(v);
            }
        }

        PyValue key = evalExpr(keyExpr, scope);
        if (obj.type == T_STR) {
            int idx = (int) toInt(key);
            if (idx < 0) idx += obj.sVal.length();
            if (idx < 0 || idx >= obj.sVal.length()) throw new RuntimeException("IndexError: string index out of range");
            return PyValue.ofStr(String.valueOf(obj.sVal.charAt(idx)));
        }
        if (obj.type == T_LIST) {
            int idx = (int) toInt(key);
            if (idx < 0) idx += obj.listVal.size();
            if (idx < 0 || idx >= obj.listVal.size()) throw new RuntimeException("IndexError: list index out of range");
            return (PyValue) obj.listVal.elementAt(idx);
        }
        if (obj.type == T_DICT) {
            PyValue v = (PyValue) obj.dictVal.get(key.repr());
            if (v == null) throw new RuntimeException("KeyError: " + key.repr());
            return v;
        }
        throw new RuntimeException("TypeError: not subscriptable");
    }

    // -- Attribute access --------------------------------------------------
    private PyValue getAttr(PyValue obj, String attrCall, Scope scope) {
        // attrCall may be "method(args)" or just "attr"
        boolean isCall = attrCall.endsWith(")") && attrCall.indexOf('(') >= 0;
        String methodName;
        String argStr = "";
        if (isCall) {
            int lp = attrCall.indexOf('(');
            methodName = attrCall.substring(0, lp).trim();
            argStr     = attrCall.substring(lp+1, attrCall.length()-1).trim();
        } else {
            methodName = attrCall;
        }

        // String methods
        if (obj.type == T_STR) return strMethod(obj, methodName, argStr, scope, isCall);
        // List methods
        if (obj.type == T_LIST) return listMethod(obj, methodName, argStr, scope, isCall);
        // Dict methods
        if (obj.type == T_DICT) return dictMethod(obj, methodName, argStr, scope, isCall);
        // Object attribute
        if (obj.type == T_OBJ) {
            if (obj.objAttrs != null && obj.objAttrs.containsKey(methodName)) {
                PyValue attr = (PyValue) obj.objAttrs.get(methodName);
                if (isCall && attr.type == T_FUNC) {
                    return callFunction(attr, argStr, scope, obj);
                }
                return attr;
            }
            // look up in class
            PyValue cls = globalScope.get(obj.objClassName);
            if (cls != null) {
                PyValue method = findClassMethod(cls, methodName, scope);
                if (method != null && isCall) return callFunction(method, argStr, scope, obj);
                if (method != null) return method;
            }
        }
        // Math module attrs (when accessed as module)
        if (obj.type == T_NONE && methodName.equals("pi")) return PyValue.ofFloat(Math.PI);

        throw new RuntimeException("AttributeError: no attribute '" + methodName + "'");
    }

    private PyValue findClassMethod(PyValue cls, String name, Scope scope) {
        if (cls.classLines == null) return null;
        // scan class body for "def name"
        for (int i = 0; i < cls.classLines.length; i++) {
            String line = cls.classLines[i].trim();
            if (line.startsWith("def " + name + "(")) {
                // build a temp function
                PyValue func = new PyValue();
                func.type = T_FUNC;
                func.funcClosure = scope;
                String[] body = new String[cls.classLines.length - i - 1];
                System.arraycopy(cls.classLines, i+1, body, 0, body.length);
                func.funcLines = body;
                // parse params
                int lp = line.indexOf('('), rp = line.lastIndexOf(')');
                String paramStr = (lp >= 0 && rp > lp) ? line.substring(lp+1, rp) : "";
                Vector params = new Vector();
                if (paramStr.length() > 0) {
                    String[] parts = splitStr(paramStr, ",");
                    for (int p = 0; p < parts.length; p++) {
                        String pn = parts[p].trim();
                        if (!pn.equals("self")) params.addElement(pn);
                    }
                }
                func.funcParams = new String[params.size()];
                for (int p = 0; p < func.funcParams.length; p++) func.funcParams[p] = (String)params.elementAt(p);
                func.funcDefaults = new Hashtable();
                return func;
            }
        }
        return null;
    }

    // -- String methods ----------------------------------------------------
    private PyValue strMethod(PyValue obj, String method, String argStr, Scope scope, boolean isCall) {
        String s = obj.sVal;
        if (!isCall) {
            if (method.equals("__len__")) return PyValue.ofInt(s.length());
            return PyValue.ofStr(s); // fallback
        }
        String[] args = argStr.length() > 0 ? evalArgs(argStr, scope) : new String[0];
        PyValue[] avals = evalArgVals(argStr, scope);

        if (method.equals("upper"))       return PyValue.ofStr(s.toUpperCase());
        if (method.equals("lower"))       return PyValue.ofStr(s.toLowerCase());
        if (method.equals("strip"))       return PyValue.ofStr(s.trim());
        if (method.equals("lstrip"))      return PyValue.ofStr(lstrip(s));
        if (method.equals("rstrip"))      return PyValue.ofStr(rstrip(s));
        if (method.equals("len"))         return PyValue.ofInt(s.length());
        if (method.equals("startswith"))  return PyValue.ofBool(avals.length > 0 && s.startsWith(avals[0].repr()));
        if (method.equals("endswith"))    return PyValue.ofBool(avals.length > 0 && s.endsWith(avals[0].repr()));
        if (method.equals("find"))        return PyValue.ofInt(avals.length > 0 ? s.indexOf(avals[0].repr()) : -1);
        if (method.equals("rfind"))       { if (avals.length == 0) return PyValue.ofInt(-1); String sub = avals[0].repr(); int rfi = -1; for (int _i = s.length() - sub.length(); _i >= 0; _i--) { if (s.substring(_i, _i + sub.length()).equals(sub)) { rfi = _i; break; } } return PyValue.ofInt(rfi); }
        if (method.equals("index"))       { int idx = avals.length > 0 ? s.indexOf(avals[0].repr()) : -1; if (idx<0) throw new RuntimeException("ValueError: substring not found"); return PyValue.ofInt(idx); }
        if (method.equals("count"))       return PyValue.ofInt(avals.length > 0 ? countOccurrences(s, avals[0].repr()) : 0);
        if (method.equals("replace"))     { if (avals.length >= 2) { String res = replaceAll(s, avals[0].repr(), avals[1].repr()); return PyValue.ofStr(res); } return obj; }
        if (method.equals("split")) {
            String sep = avals.length > 0 ? avals[0].repr() : null;
            Vector v = new Vector();
            if (sep == null || sep.equals(" ")) {
                String[] parts = splitWS(s);
                for (int i = 0; i < parts.length; i++) if (parts[i].length() > 0) v.addElement(PyValue.ofStr(parts[i]));
            } else {
                int start = 0, idx;
                while ((idx = s.indexOf(sep, start)) >= 0) {
                    v.addElement(PyValue.ofStr(s.substring(start, idx)));
                    start = idx + sep.length();
                }
                v.addElement(PyValue.ofStr(s.substring(start)));
            }
            return PyValue.ofList(v);
        }
        if (method.equals("join")) {
            if (avals.length == 0) return obj;
            PyValue iterable = avals[0];
            Vector items = toIterable(iterable);
            if (items == null) return obj;
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < items.size(); i++) {
                if (i > 0) sb.append(s);
                sb.append(((PyValue)items.elementAt(i)).repr());
            }
            return PyValue.ofStr(sb.toString());
        }
        if (method.equals("format")) {
            return PyValue.ofStr(formatStr(s, avals));
        }
        if (method.equals("zfill")) {
            int width = avals.length > 0 ? (int)toInt(avals[0]) : 0;
            while (s.length() < width) s = "0" + s;
            return PyValue.ofStr(s);
        }
        if (method.equals("isdigit")) { for (int i=0;i<s.length();i++) if (!Character.isDigit(s.charAt(i))) return PyValue.ofBool(false); return PyValue.ofBool(s.length() > 0); }
        if (method.equals("isalpha")) { for (int i=0;i<s.length();i++) if (!isLetter(s.charAt(i))) return PyValue.ofBool(false); return PyValue.ofBool(s.length() > 0); }
        if (method.equals("isalnum")) { for (int i=0;i<s.length();i++) { char c = s.charAt(i); if (!Character.isDigit(c) && !isLetter(c)) return PyValue.ofBool(false); } return PyValue.ofBool(s.length() > 0); }
        if (method.equals("center")) {
            int width = avals.length > 0 ? (int)toInt(avals[0]) : s.length();
            String fill = avals.length > 1 ? avals[1].repr() : " ";
            int pad = width - s.length();
            if (pad <= 0) return PyValue.ofStr(s);
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < pad/2; i++) sb.append(fill);
            sb.append(s);
            for (int i = 0; i < (pad+1)/2; i++) sb.append(fill);
            return PyValue.ofStr(sb.toString());
        }
        if (method.equals("ljust")) {
            int width = avals.length > 0 ? (int)toInt(avals[0]) : s.length();
            StringBuffer sb = new StringBuffer(s);
            while (sb.length() < width) sb.append(' ');
            return PyValue.ofStr(sb.toString());
        }
        if (method.equals("rjust")) {
            int width = avals.length > 0 ? (int)toInt(avals[0]) : s.length();
            StringBuffer sb = new StringBuffer();
            while (sb.length() + s.length() < width) sb.append(' ');
            sb.append(s);
            return PyValue.ofStr(sb.toString());
        }
        return PyValue.ofStr(s);
    }

    private String formatStr(String template, PyValue[] args) {
        StringBuffer sb = new StringBuffer();
        int argIdx = 0;
        int i = 0;
        while (i < template.length()) {
            char c = template.charAt(i);
            if (c == '{') {
                int close = template.indexOf('}', i);
                if (close < 0) { sb.append(c); i++; continue; }
                String spec = template.substring(i+1, close).trim();
                PyValue val;
                if (spec.length() == 0 || spec.equals("0")) {
                    val = argIdx < args.length ? args[argIdx++] : PyValue.none();
                } else {
                    try { val = argIdx < args.length ? args[Integer.parseInt(spec)] : PyValue.none(); }
                    catch (NumberFormatException e) { val = PyValue.none(); }
                }
                sb.append(val.repr());
                i = close + 1;
            } else {
                sb.append(c); i++;
            }
        }
        return sb.toString();
    }

    // -- List methods ------------------------------------------------------
    private PyValue listMethod(PyValue obj, String method, String argStr, Scope scope, boolean isCall) {
        Vector list = obj.listVal;
        PyValue[] avals = isCall ? evalArgVals(argStr, scope) : new PyValue[0];

        if (method.equals("append"))  { if (avals.length > 0) list.addElement(avals[0]); return PyValue.none(); }
        if (method.equals("extend"))  { if (avals.length > 0 && avals[0].type == T_LIST) for (int i=0;i<avals[0].listVal.size();i++) list.addElement(avals[0].listVal.elementAt(i)); return PyValue.none(); }
        if (method.equals("pop"))     {
            int idx = (avals.length > 0) ? (int)toInt(avals[0]) : list.size()-1;
            if (idx < 0) idx += list.size();
            if (idx < 0 || idx >= list.size()) throw new RuntimeException("IndexError: pop index out of range");
            PyValue v = (PyValue)list.elementAt(idx); list.removeElementAt(idx); return v;
        }
        if (method.equals("remove"))  {
            if (avals.length > 0) for (int i=0;i<list.size();i++) if (pyEquals((PyValue)list.elementAt(i),avals[0])) { list.removeElementAt(i); return PyValue.none(); }
            return PyValue.none();
        }
        if (method.equals("insert"))  { if (avals.length >= 2) { int idx=(int)toInt(avals[0]); if(idx<0)idx=0; if(idx>list.size())idx=list.size(); list.insertElementAt(avals[1],idx); } return PyValue.none(); }
        if (method.equals("index"))   { if (avals.length > 0) for (int i=0;i<list.size();i++) if (pyEquals((PyValue)list.elementAt(i),avals[0])) return PyValue.ofInt(i); throw new RuntimeException("ValueError: not in list"); }
        if (method.equals("count"))   { if (avals.length > 0) { int c=0; for(int i=0;i<list.size();i++) if(pyEquals((PyValue)list.elementAt(i),avals[0])) c++; return PyValue.ofInt(c); } return PyValue.ofInt(0); }
        if (method.equals("reverse")) { Vector v2=new Vector(); for(int i=list.size()-1;i>=0;i--) v2.addElement(list.elementAt(i)); obj.listVal=v2; return PyValue.none(); }
        if (method.equals("sort"))    { sortList(list); return PyValue.none(); }
        if (method.equals("copy"))    { Vector v2=new Vector(); for(int i=0;i<list.size();i++) v2.addElement(list.elementAt(i)); return PyValue.ofList(v2); }
        if (method.equals("clear"))   { list.removeAllElements(); return PyValue.none(); }
        if (method.equals("len") || !isCall)    return PyValue.ofInt(list.size());
        return PyValue.none();
    }

    private void sortList(Vector list) {
        // bubble sort
        for (int i = 0; i < list.size()-1; i++) {
            for (int j = 0; j < list.size()-i-1; j++) {
                PyValue a = (PyValue)list.elementAt(j);
                PyValue b = (PyValue)list.elementAt(j+1);
                if (toDouble(a) > toDouble(b)) {
                    list.setElementAt(b, j);
                    list.setElementAt(a, j+1);
                }
            }
        }
    }

    // -- Dict methods ------------------------------------------------------
    private PyValue dictMethod(PyValue obj, String method, String argStr, Scope scope, boolean isCall) {
        Hashtable dict = obj.dictVal;
        PyValue[] avals = isCall ? evalArgVals(argStr, scope) : new PyValue[0];

        if (method.equals("keys"))   {
            Vector v = new Vector();
            java.util.Enumeration ks = dict.keys();
            while (ks.hasMoreElements()) v.addElement(PyValue.ofStr((String)ks.nextElement()));
            return PyValue.ofList(v);
        }
        if (method.equals("values")) {
            Vector v = new Vector();
            java.util.Enumeration vs = dict.elements();
            while (vs.hasMoreElements()) v.addElement((PyValue)vs.nextElement());
            return PyValue.ofList(v);
        }
        if (method.equals("items"))  {
            Vector v = new Vector();
            java.util.Enumeration ks = dict.keys();
            while (ks.hasMoreElements()) {
                String k = (String)ks.nextElement();
                Vector pair = new Vector(); pair.addElement(PyValue.ofStr(k)); pair.addElement((PyValue)dict.get(k));
                v.addElement(PyValue.ofList(pair));
            }
            return PyValue.ofList(v);
        }
        if (method.equals("get"))    {
            if (avals.length == 0) return PyValue.none();
            PyValue v = (PyValue)dict.get(avals[0].repr());
            return v != null ? v : (avals.length > 1 ? avals[1] : PyValue.none());
        }
        if (method.equals("pop"))    {
            if (avals.length > 0) {
                PyValue v = (PyValue)dict.remove(avals[0].repr());
                return v != null ? v : (avals.length > 1 ? avals[1] : PyValue.none());
            }
            return PyValue.none();
        }
        if (method.equals("update")) {
            if (avals.length > 0 && avals[0].type == T_DICT) {
                java.util.Enumeration ks = avals[0].dictVal.keys();
                while (ks.hasMoreElements()) { String k=(String)ks.nextElement(); dict.put(k, avals[0].dictVal.get(k)); }
            }
            return PyValue.none();
        }
        if (method.equals("clear"))  { dict.clear(); return PyValue.none(); }
        if (method.equals("copy"))   { Hashtable h2 = new Hashtable(); java.util.Enumeration ks = dict.keys(); while(ks.hasMoreElements()) { String k=(String)ks.nextElement(); h2.put(k, dict.get(k)); } return PyValue.ofDict(h2); }
        if (method.equals("len") || !isCall) return PyValue.ofInt(dict.size());
        return PyValue.none();
    }

    // -- Function call -----------------------------------------------------
    private PyValue evalCall(String funcExpr, String argStr, Scope scope) {
        // Built-in functions
        PyValue builtin = evalBuiltin(funcExpr, argStr, scope);
        if (builtin != null) return builtin;

        // Look up function
        PyValue func = evalExpr(funcExpr, scope);

        // Class instantiation
        if (func.type == T_CLASS) {
            return instantiateClass(func, argStr, scope);
        }

        if (func.type != T_FUNC) {
            throw new RuntimeException("TypeError: '" + funcExpr + "' is not callable");
        }

        return callFunction(func, argStr, scope, null);
    }

    private PyValue callFunction(PyValue func, String argStr, Scope scope, PyValue selfObj) {
        Scope callScope = new Scope(func.funcClosure);

        // bind args
        PyValue[] argVals = evalArgVals(argStr, scope);
        int offset = (selfObj != null) ? 0 : 0;
        for (int i = 0; i < func.funcParams.length; i++) {
            if (i < argVals.length) {
                callScope.set(func.funcParams[i], argVals[i]);
            } else if (func.funcDefaults.containsKey(func.funcParams[i])) {
                String defExpr = (String) func.funcDefaults.get(func.funcParams[i]);
                callScope.set(func.funcParams[i], evalExpr(defExpr, scope));
            }
        }
        if (selfObj != null) callScope.set("self", selfObj);

        // execute
        int bodyIndent = -1;
        for (int i = 0; i < func.funcLines.length; i++) {
            String t = func.funcLines[i].trim();
            if (t.length() > 0) { bodyIndent = getIndent(func.funcLines[i]); break; }
        }
        if (bodyIndent < 0) return PyValue.none();

        int[] ptr = {0};
        try {
            executeBlock(func.funcLines, ptr, callScope, bodyIndent);
        } catch (ReturnSignal rs) {
            return rs.value;
        }
        return PyValue.none();
    }

    private PyValue instantiateClass(PyValue cls, String argStr, Scope scope) {
        PyValue obj = new PyValue();
        obj.type = T_OBJ;
        obj.objClassName = cls.className;
        obj.objAttrs = new Hashtable();

        // call __init__ if present
        PyValue initMethod = findClassMethod(cls, "__init__", scope);
        if (initMethod != null) {
            callFunction(initMethod, argStr, scope, obj);
        }
        return obj;
    }

    // -- Built-in functions ------------------------------------------------
    private PyValue evalBuiltin(String name, String argStr, Scope scope) {
        // print()
        if (name.equals("print")) {
            String[] parts = splitStr(argStr, ","); // naive split
            // better: use evalArgVals
            PyValue[] avals = evalArgVals(argStr, scope);
            StringBuffer sb = new StringBuffer();
            String sep = " ", end = "\n";
            Vector positional = new Vector();
            for (int i = 0; i < avals.length; i++) {
                // we'll reconstruct: detect sep= and end= from raw argStr
                positional.addElement(avals[i]);
            }
            // check for sep= end= in argStr
            if (argStr.indexOf("sep=") >= 0) {
                int si = argStr.indexOf("sep=");
                String sv = argStr.substring(si+4).trim();
                if (sv.startsWith("\"") || sv.startsWith("'")) {
                    int end2 = sv.indexOf(sv.charAt(0), 1);
                    if (end2 > 0) sep = sv.substring(1, end2);
                }
            }
            if (argStr.indexOf("end=") >= 0) {
                int ei = argStr.indexOf("end=");
                String ev = argStr.substring(ei+4).trim();
                if (ev.startsWith("\"") || ev.startsWith("'")) {
                    int end2 = ev.indexOf(ev.charAt(0), 1);
                    if (end2 > 0) end = unescapeStr(ev.substring(1, end2));
                }
            }
            for (int i = 0; i < positional.size(); i++) {
                if (i > 0) sb.append(sep);
                sb.append(((PyValue)positional.elementAt(i)).repr());
            }
            String out = sb.toString();
            if (!end.equals("\n")) out = out + end;
            listener.onOutput(out);
            return PyValue.none();
        }

        // input / raw_input
        if (name.equals("input") || name.equals("raw_input")) {
            PyValue[] avals = evalArgVals(argStr, scope);
            String prompt = avals.length > 0 ? avals[0].repr() : "";
            String inp = listener.onInput(prompt);
            return PyValue.ofStr(inp != null ? inp : "");
        }

        // len()
        if (name.equals("len")) {
            PyValue v = evalArgVals(argStr, scope)[0];
            if (v.type == T_STR)  return PyValue.ofInt(v.sVal.length());
            if (v.type == T_LIST) return PyValue.ofInt(v.listVal.size());
            if (v.type == T_DICT) return PyValue.ofInt(v.dictVal.size());
            throw new RuntimeException("TypeError: object has no len()");
        }

        // type()
        if (name.equals("type")) {
            PyValue v = evalArgVals(argStr, scope)[0];
            switch (v.type) {
                case T_INT:   return PyValue.ofStr("<class 'int'>");
                case T_FLOAT: return PyValue.ofStr("<class 'float'>");
                case T_STR:   return PyValue.ofStr("<class 'str'>");
                case T_BOOL:  return PyValue.ofStr("<class 'bool'>");
                case T_NONE:  return PyValue.ofStr("<class 'NoneType'>");
                case T_LIST:  return PyValue.ofStr("<class 'list'>");
                case T_DICT:  return PyValue.ofStr("<class 'dict'>");
                case T_FUNC:  return PyValue.ofStr("<class 'function'>");
                default: return PyValue.ofStr("<class 'object'>");
            }
        }

        // int() float() str() bool()
        if (name.equals("int"))   { PyValue[] a = evalArgVals(argStr, scope); if (a.length == 0) return PyValue.ofInt(0); if (a[0].type==T_STR) { try { return PyValue.ofInt(Long.parseLong(a[0].sVal.trim())); } catch(Exception e) { throw new RuntimeException("ValueError: invalid literal for int(): '" + a[0].sVal + "'"); } } return PyValue.ofInt(toInt(a[0])); }
        if (name.equals("float")) { PyValue[] a = evalArgVals(argStr, scope); if (a.length == 0) return PyValue.ofFloat(0); if (a[0].type==T_STR) { try { return PyValue.ofFloat(Double.parseDouble(a[0].sVal.trim())); } catch(Exception e) { throw new RuntimeException("ValueError: could not convert string to float"); } } return PyValue.ofFloat(toDouble(a[0])); }
        if (name.equals("str"))   { PyValue[] a = evalArgVals(argStr, scope); if (a.length == 0) return PyValue.ofStr(""); return PyValue.ofStr(a[0].repr()); }
        if (name.equals("bool"))  { PyValue[] a = evalArgVals(argStr, scope); if (a.length == 0) return PyValue.ofBool(false); return PyValue.ofBool(a[0].isTruthy()); }
        if (name.equals("repr"))  { PyValue[] a = evalArgVals(argStr, scope); if (a.length == 0) return PyValue.ofStr("None"); PyValue v=a[0]; if(v.type==T_STR) return PyValue.ofStr("'"+v.sVal+"'"); return PyValue.ofStr(v.repr()); }

        // range()
        if (name.equals("range")) {
            PyValue[] a = evalArgVals(argStr, scope);
            long start = 0, stop, step = 1;
            if (a.length == 1) stop = toInt(a[0]);
            else if (a.length >= 2) { start = toInt(a[0]); stop = toInt(a[1]); if (a.length >= 3) step = toInt(a[2]); }
            else return PyValue.ofList(new Vector());
            Vector v = new Vector();
            if (step > 0) for (long i = start; i < stop; i += step) v.addElement(PyValue.ofInt(i));
            else if (step < 0) for (long i = start; i > stop; i += step) v.addElement(PyValue.ofInt(i));
            return PyValue.ofList(v);
        }

        // abs, min, max, sum, round, pow (builtins)
        if (name.equals("abs"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofInt(0); PyValue v=a[0]; if(v.type==T_INT) return PyValue.ofInt(Math.abs(v.iVal)); return PyValue.ofFloat(Math.abs(v.dVal)); }
        if (name.equals("pow"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length<2) return PyValue.ofInt(0); double r=powD(toDouble(a[0]),toDouble(a[1])); return (a[0].type==T_INT&&a[1].type==T_INT&&toInt(a[1])>=0)?PyValue.ofInt((long)r):PyValue.ofFloat(r); }
        if (name.equals("round")) { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofInt(0); double v=toDouble(a[0]); int dp=a.length>1?(int)toInt(a[1]):0; double mult=powD(10,dp); return dp==0?PyValue.ofInt((long)(v + (v < 0 ? -0.5 : 0.5))):PyValue.ofFloat(((long)(v*mult + (v*mult < 0 ? -0.5 : 0.5)))/mult); }
        if (name.equals("min"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) throw new RuntimeException("TypeError: min() takes at least 1 arg"); if(a.length==1&&a[0].type==T_LIST) { a=listToArray(a[0].listVal); } PyValue m=a[0]; for(int i=1;i<a.length;i++) if(toDouble(a[i])<toDouble(m)) m=a[i]; return m; }
        if (name.equals("max"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) throw new RuntimeException("TypeError: max() takes at least 1 arg"); if(a.length==1&&a[0].type==T_LIST) { a=listToArray(a[0].listVal); } PyValue m=a[0]; for(int i=1;i<a.length;i++) if(toDouble(a[i])>toDouble(m)) m=a[i]; return m; }
        if (name.equals("sum"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofInt(0); Vector items=(a[0].type==T_LIST)?a[0].listVal:null; if(items==null) return PyValue.ofInt(0); long isum=0; double dsum=0; boolean isF=false; for(int i=0;i<items.size();i++){PyValue v=(PyValue)items.elementAt(i);if(v.type==T_FLOAT)isF=true;if(isF)dsum+=toDouble(v);else isum+=toInt(v);} return isF?PyValue.ofFloat(dsum+(double)isum):PyValue.ofInt(isum); }

        // sorted(), reversed()
        if (name.equals("sorted")) {
            PyValue[] a = evalArgVals(argStr, scope);
            if (a.length == 0) return PyValue.ofList(new Vector());
            Vector orig = toIterable(a[0]);
            if (orig == null) return PyValue.ofList(new Vector());
            Vector copy = new Vector();
            for (int i=0;i<orig.size();i++) copy.addElement(orig.elementAt(i));
            sortList(copy);
            return PyValue.ofList(copy);
        }
        if (name.equals("reversed")) {
            PyValue[] a = evalArgVals(argStr, scope);
            if (a.length == 0) return PyValue.ofList(new Vector());
            Vector orig = toIterable(a[0]);
            if (orig == null) return PyValue.ofList(new Vector());
            Vector rev = new Vector();
            for (int i=orig.size()-1;i>=0;i--) rev.addElement(orig.elementAt(i));
            return PyValue.ofList(rev);
        }

        // enumerate(), zip()
        if (name.equals("enumerate")) {
            PyValue[] a = evalArgVals(argStr, scope);
            if (a.length == 0) return PyValue.ofList(new Vector());
            Vector orig = toIterable(a[0]);
            if (orig == null) return PyValue.ofList(new Vector());
            Vector result = new Vector();
            for (int i=0;i<orig.size();i++) {
                Vector pair = new Vector(); pair.addElement(PyValue.ofInt(i)); pair.addElement(orig.elementAt(i));
                result.addElement(PyValue.ofList(pair));
            }
            return PyValue.ofList(result);
        }
        if (name.equals("zip")) {
            PyValue[] a = evalArgVals(argStr, scope);
            if (a.length == 0) return PyValue.ofList(new Vector());
            int minLen = Integer.MAX_VALUE;
            Vector[] iters = new Vector[a.length];
            for (int i=0;i<a.length;i++) { iters[i]=toIterable(a[i]); if(iters[i]==null)return PyValue.ofList(new Vector()); if(iters[i].size()<minLen)minLen=iters[i].size(); }
            Vector result = new Vector();
            for (int i=0;i<minLen;i++) { Vector tuple=new Vector(); for(int j=0;j<iters.length;j++) tuple.addElement(iters[j].elementAt(i)); result.addElement(PyValue.ofList(tuple)); }
            return PyValue.ofList(result);
        }

        // list() dict() tuple() set()
        if (name.equals("list"))  { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofList(new Vector()); Vector v=toIterable(a[0]); return PyValue.ofList(v != null ? v : new Vector()); }
        if (name.equals("dict"))  { return PyValue.ofDict(new Hashtable()); }
        if (name.equals("tuple")) { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofList(new Vector()); Vector v=toIterable(a[0]); return PyValue.ofList(v != null ? v : new Vector()); }
        if (name.equals("set"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofList(new Vector()); Vector v=toIterable(a[0]); if(v==null)return PyValue.ofList(new Vector()); Hashtable seen=new Hashtable(); Vector r=new Vector(); for(int i=0;i<v.size();i++){PyValue x=(PyValue)v.elementAt(i);if(!seen.containsKey(x.repr())){seen.put(x.repr(),"1");r.addElement(x);}} return PyValue.ofList(r); }

        // isinstance(), hasattr(), getattr()
        if (name.equals("isinstance")) {
            PyValue[] a = evalArgVals(argStr, scope);
            if (a.length < 2) return PyValue.ofBool(false);
            String tn = a[1].type == T_STR ? a[1].sVal : a[1].repr();
            switch (a[0].type) {
                case T_INT:   return PyValue.ofBool(tn.equals("int") || tn.equals("<class 'int'>"));
                case T_FLOAT: return PyValue.ofBool(tn.equals("float") || tn.equals("<class 'float'>"));
                case T_STR:   return PyValue.ofBool(tn.equals("str") || tn.equals("<class 'str'>"));
                case T_BOOL:  return PyValue.ofBool(tn.equals("bool") || tn.equals("<class 'bool'>"));
                case T_LIST:  return PyValue.ofBool(tn.equals("list") || tn.equals("<class 'list'>"));
                case T_DICT:  return PyValue.ofBool(tn.equals("dict") || tn.equals("<class 'dict'>"));
                default: return PyValue.ofBool(false);
            }
        }
        if (name.equals("hasattr")) {
            PyValue[] a = evalArgVals(argStr, scope);
            if (a.length < 2) return PyValue.ofBool(false);
            if (a[0].type == T_OBJ) return PyValue.ofBool(a[0].objAttrs != null && a[0].objAttrs.containsKey(a[1].repr()));
            return PyValue.ofBool(false);
        }
        if (name.equals("getattr")) {
            PyValue[] a = evalArgVals(argStr, scope);
            if (a.length < 2) return PyValue.none();
            if (a[0].type == T_OBJ && a[0].objAttrs != null) {
                PyValue v = (PyValue)a[0].objAttrs.get(a[1].repr());
                if (v != null) return v;
            }
            return a.length > 2 ? a[2] : PyValue.none();
        }

        // chr(), ord()
        if (name.equals("chr"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofStr(""); return PyValue.ofStr(String.valueOf((char)toInt(a[0]))); }
        if (name.equals("ord"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofInt(0); String s=a[0].type==T_STR?a[0].sVal:""; return PyValue.ofInt(s.length()>0?s.charAt(0):0); }

        // hex(), bin(), oct()
        if (name.equals("hex"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofStr("0x0"); return PyValue.ofStr("0x"+longToHex(toInt(a[0]))); }
        if (name.equals("bin"))   { PyValue[] a = evalArgVals(argStr, scope); if(a.length==0) return PyValue.ofStr("0b0"); long v=toInt(a[0]); return PyValue.ofStr("0b"+longToBin(v)); }

        // math functions (either as math.X or just X after import math)
        String mname = name;
        if (name.startsWith("math.")) mname = name.substring(5);
        if (mathImported || name.startsWith("math.")) {
            PyValue[] a = argStr.length() > 0 ? evalArgVals(argStr, scope) : new PyValue[0];
            double d = a.length > 0 ? toDouble(a[0]) : 0;
            if (mname.equals("sqrt"))   return PyValue.ofFloat(Math.sqrt(d));
            if (mname.equals("floor"))  return PyValue.ofInt((long)Math.floor(d));
            if (mname.equals("ceil"))   return PyValue.ofInt((long)Math.ceil(d));
            if (mname.equals("abs"))    return d < 0 ? PyValue.ofFloat(-d) : PyValue.ofFloat(d);
            if (mname.equals("sin"))    return PyValue.ofFloat(Math.sin(d));
            if (mname.equals("cos"))    return PyValue.ofFloat(Math.cos(d));
            if (mname.equals("tan"))    return PyValue.ofFloat(Math.tan(d));
            if (mname.equals("log"))    { double base = a.length>1?toDouble(a[1]):2.718281828459045; return PyValue.ofFloat(logD(d)/logD(base)); }
            if (mname.equals("log10"))  return PyValue.ofFloat(logD(d)/logD(10));
            if (mname.equals("log2"))   return PyValue.ofFloat(logD(d)/logD(2));
            if (mname.equals("exp"))    return PyValue.ofFloat(expD(d));
            if (mname.equals("pow"))    { double exp=a.length>1?toDouble(a[1]):1; return PyValue.ofFloat(powD(d,exp)); }
            if (mname.equals("pi"))     return PyValue.ofFloat(Math.PI);
            if (mname.equals("e"))      return PyValue.ofFloat(Math.E);
            if (mname.equals("radians"))return PyValue.ofFloat(d * Math.PI / 180.0);
            if (mname.equals("degrees"))return PyValue.ofFloat(d * 180.0 / Math.PI);
            if (mname.equals("fabs"))   return PyValue.ofFloat(Math.abs(d));
            if (mname.equals("gcd"))    { if(a.length<2)return PyValue.ofInt(0); long x=(long)Math.abs(toInt(a[0])),y=(long)Math.abs(toInt(a[1])); while(y!=0){long t=y;y=x%y;x=t;} return PyValue.ofInt(x); }
            if (mname.equals("factorial")) { long n=(long)toInt(a[0]); if(n<0)throw new RuntimeException("ValueError: factorial of negative"); long r=1; for(long i=2;i<=n;i++) r*=i; return PyValue.ofInt(r); }
            if (mname.equals("isnan"))  return PyValue.ofBool(Double.isNaN(d));
            if (mname.equals("isinf"))  return PyValue.ofBool(Double.isInfinite(d));
        }

        // JSR-75 file bridge
        if (fileManager != null) {
            if (name.equals("file_write")) {
                PyValue[] a = evalArgVals(argStr, scope);
                String fn = a.length > 0 ? a[0].repr() : "script.py";
                String content = a.length > 1 ? a[1].repr() : "";
                return PyValue.ofStr(fileManager.writeFile(fn, content));
            }
            if (name.equals("file_read")) {
                PyValue[] a = evalArgVals(argStr, scope);
                String fn = a.length > 0 ? a[0].repr() : "";
                return PyValue.ofStr(fileManager.readFile(fn));
            }
            if (name.equals("file_list")) {
                String[] files = fileManager.listPyFiles();
                Vector v = new Vector();
                for (int i=0;i<files.length;i++) v.addElement(PyValue.ofStr(files[i]));
                return PyValue.ofList(v);
            }
            if (name.equals("file_exists")) {
                PyValue[] a = evalArgVals(argStr, scope);
                String fn = a.length > 0 ? a[0].repr() : "";
                return PyValue.ofBool(fileManager.fileExists(fn));
            }
            if (name.equals("file_delete")) {
                PyValue[] a = evalArgVals(argStr, scope);
                String fn = a.length > 0 ? a[0].repr() : "";
                return PyValue.ofStr(fileManager.deleteFile(fn));
            }
            if (name.equals("file_append")) {
                PyValue[] a = evalArgVals(argStr, scope);
                String fn = a.length > 0 ? a[0].repr() : "";
                String ln = a.length > 1 ? a[1].repr() : "";
                return PyValue.ofStr(fileManager.appendToFile(fn, ln));
            }
            if (name.equals("storage_info")) {
                return PyValue.ofStr(fileManager.getStorageInfo());
            }
        }

        return null; // not a builtin
    }

    // -- List/Dict literals ------------------------------------------------
    private PyValue evalList(String expr, Scope scope) {
        String inner = expr.substring(1, expr.length()-1).trim();
        Vector v = new Vector();
        if (inner.length() == 0) return PyValue.ofList(v);
        String[] parts = splitByComma(inner);
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.length() > 0) v.addElement(evalExpr(p, scope));
        }
        return PyValue.ofList(v);
    }

    private PyValue evalDict(String expr, Scope scope) {
        String inner = expr.substring(1, expr.length()-1).trim();
        Hashtable h = new Hashtable();
        if (inner.length() == 0) return PyValue.ofDict(h);
        String[] parts = splitByComma(inner);
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            int colon = findColonOutside(p);
            if (colon < 0) continue;
            String k = evalExpr(p.substring(0, colon).trim(), scope).repr();
            PyValue val = evalExpr(p.substring(colon+1).trim(), scope);
            h.put(k, val);
        }
        return PyValue.ofDict(h);
    }

    private int findColonOutside(String s) {
        int depth = 0; boolean inStr = false; char sc = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inStr) { if (c == '\\') { i++; continue; } if (c == sc) inStr = false; continue; }
            if (c == '\'' || c == '"') { inStr = true; sc = c; continue; }
            if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') depth--;
            else if (depth == 0 && c == ':') return i;
        }
        return -1;
    }

    // -- Utility: arg parsing ----------------------------------------------
    private PyValue[] evalArgVals(String argStr, Scope scope) {
        argStr = argStr.trim();
        if (argStr.length() == 0) return new PyValue[0];
        String[] parts = splitByComma(argStr);
        Vector v = new Vector();
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.length() == 0) continue;
            // skip keyword args like sep=, end= for positional list
            if (p.indexOf('=') > 0 && !p.startsWith("'") && !p.startsWith("\"") && !p.startsWith("-")) {
                int eq = p.indexOf('=');
                String key = p.substring(0, eq).trim();
                // if key is an identifier (no spaces, no operators), skip as keyword
                boolean isKW = true;
                for (int j = 0; j < key.length(); j++) {
                    char c = key.charAt(j);
                    if (!Character.isDigit(c) && !isLetter(c) && c != '_') { isKW = false; break; }
                }
                if (isKW) continue;
            }
            v.addElement(evalExpr(p, scope));
        }
        PyValue[] arr = new PyValue[v.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (PyValue) v.elementAt(i);
        return arr;
    }

    private String[] evalArgs(String argStr, Scope scope) {
        PyValue[] vals = evalArgVals(argStr, scope);
        String[] result = new String[vals.length];
        for (int i = 0; i < vals.length; i++) result[i] = vals[i].repr();
        return result;
    }

    private String[] splitByComma(String s) {
        Vector v = new Vector();
        int depth = 0, start = 0;
        boolean inStr = false; char sc = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inStr) { if (c == '\\') { i++; continue; } if (c == sc) inStr = false; continue; }
            if (c == '\'' || c == '"') { inStr = true; sc = c; continue; }
            if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') depth--;
            else if (depth == 0 && c == ',') { v.addElement(s.substring(start, i)); start = i+1; }
        }
        v.addElement(s.substring(start));
        String[] arr = new String[v.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (String) v.elementAt(i);
        return arr;
    }

    private int matchingClose(String s, int open) {
        char openC = s.charAt(open);
        char closeC = openC == '(' ? ')' : openC == '[' ? ']' : '}';
        int depth = 1;
        boolean inStr = false; char sc = 0;
        for (int i = open+1; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inStr) { if (c == '\\') { i++; continue; } if (c == sc) inStr = false; continue; }
            if (c == '\'' || c == '"') { inStr = true; sc = c; continue; }
            if (c == openC) depth++;
            else if (c == closeC) { if (--depth == 0) return i; }
        }
        return -1;
    }

    // -- Numeric helpers ---------------------------------------------------
    private long toInt(PyValue v) {
        switch (v.type) {
            case T_INT:   return v.iVal;
            case T_FLOAT: return (long) v.dVal;
            case T_BOOL:  return v.bVal ? 1 : 0;
            case T_STR:   try { return Long.parseLong(v.sVal.trim()); } catch (Exception e) { return 0; }
            default: return 0;
        }
    }

    private double toDouble(PyValue v) {
        switch (v.type) {
            case T_INT:   return (double) v.iVal;
            case T_FLOAT: return v.dVal;
            case T_BOOL:  return v.bVal ? 1.0 : 0.0;
            case T_STR:   try { return Double.parseDouble(v.sVal.trim()); } catch (Exception e) { return 0; }
            default: return 0;
        }
    }

    private boolean isInteger(String s) {
        if (s.length() == 0) return false;
        int i = (s.charAt(0) == '-') ? 1 : 0;
        if (i == s.length()) return false;
        for (; i < s.length(); i++) if (!Character.isDigit(s.charAt(i))) return false;
        return true;
    }

    private boolean isFloat(String s) {
        try { Double.parseDouble(s); return true; } catch (Exception e) { return false; }
    }

    // -- String helpers ----------------------------------------------------
    private String unescapeStr(String s) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i+1 < s.length()) {
                char n = s.charAt(i+1);
                switch (n) {
                    case 'n': sb.append('\n'); i++; break;
                    case 't': sb.append('\t'); i++; break;
                    case 'r': sb.append('\r'); i++; break;
                    case '\\': sb.append('\\'); i++; break;
                    case '\'': sb.append('\''); i++; break;
                    case '"':  sb.append('"');  i++; break;
                    default:   sb.append(c); break;
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private String replaceAll(String src, String find, String replace) {
        if (find.length() == 0) return src;
        StringBuffer sb = new StringBuffer();
        int idx, start = 0;
        while ((idx = src.indexOf(find, start)) >= 0) {
            sb.append(src.substring(start, idx)).append(replace);
            start = idx + find.length();
        }
        sb.append(src.substring(start));
        return sb.toString();
    }

    private int countOccurrences(String src, String sub) {
        if (sub.length() == 0) return 0;
        int count = 0, idx = 0;
        while ((idx = src.indexOf(sub, idx)) >= 0) { count++; idx += sub.length(); }
        return count;
    }

    private String[] splitWS(String s) {
        return splitWS(s);
    }

    private String lstrip(String s) {
        int i = 0;
        while (i < s.length() && (s.charAt(i) == ' ' || s.charAt(i) == '\t' || s.charAt(i) == '\n' || s.charAt(i) == '\r')) i++;
        return s.substring(i);
    }

    private String rstrip(String s) {
        int i = s.length();
        while (i > 0 && (s.charAt(i-1) == ' ' || s.charAt(i-1) == '\t' || s.charAt(i-1) == '\n' || s.charAt(i-1) == '\r')) i--;
        return s.substring(0, i);
    }

    private PyValue[] listToArray(Vector v) {
        PyValue[] arr = new PyValue[v.size()];
        for (int i=0;i<arr.length;i++) arr[i]=(PyValue)v.elementAt(i);
        return arr;
    }

    // ── CLDC 1.1 math/string helpers ──────────────────────────────────────

    /** Math.pow replacement for CLDC 1.1 */
    private double powD(double base, double exp) {
        if (exp == 0) return 1;
        if (exp < 0)  return 1.0 / powD(base, -exp);
        long e = (long) exp;
        if (e == exp) {
            double r = 1;
            for (long i = 0; i < e; i++) r *= base;
            return r;
        }
        // fractional exponent via exp(exp * ln(base))
        return expD(exp * logD(base));
    }

    /** Math.exp replacement (Taylor series, good for |x| < 100) */
    private double expD(double x) {
        if (x == 0) return 1.0;
        if (x < 0)  return 1.0 / expD(-x);
        // range reduction: e^x = (e^(x/2))^2
        if (x > 1) { double h = expD(x / 2); return h * h; }
        // Taylor: 1 + x + x^2/2! + ...
        double sum = 1, term = 1;
        for (int i = 1; i <= 30; i++) {
            term *= x / i;
            sum  += term;
            if (term < 1e-15) break;
        }
        return sum;
    }

    /** Math.log (natural) replacement */
    private double logD(double x) {
        if (x <= 0) return Double.NaN;
        if (x == 1) return 0;
        // ln(x) = 2*arctanh((x-1)/(x+1))
        double y = (x - 1.0) / (x + 1.0);
        double y2 = y * y, sum = 0, term = y;
        for (int n = 0; n < 50; n++) {
            sum  += term / (2*n + 1);
            term *= y2;
            if (term < 1e-15) break;
        }
        return 2 * sum;
    }

    /** Long.toHexString replacement */
    private String longToHex(long v) {
        if (v == 0) return "0";
        boolean neg = v < 0;
        if (neg) v = -v;
        StringBuffer sb = new StringBuffer();
        while (v > 0) {
            int d = (int)(v & 0xF);
            sb.insert(0, d < 10 ? (char)('0'+d) : (char)('a'+(d-10)));
            v >>>= 4;
        }
        if (neg) sb.insert(0, '-');
        return sb.toString();
    }

    /** Long.toBinaryString replacement */
    private String longToBin(long v) {
        if (v == 0) return "0";
        boolean neg = v < 0;
        if (neg) v = -v;
        StringBuffer sb = new StringBuffer();
        while (v > 0) { sb.insert(0, (char)('0' + (int)(v & 1))); v >>= 1; }
        if (neg) sb.insert(0, '-');
        return sb.toString();
    }

    /** Character.isLetter replacement (CLDC 1.1 has isUpperCase/isLowerCase) */
    private boolean isLetter(char c) {
        return Character.isUpperCase(c) || Character.isLowerCase(c);
    }


    // CLDC 1.1 compatible split helper
    private String[] splitStr(String s, String delim) {
        java.util.Vector v = new java.util.Vector();
        int start = 0, dlen = delim.length();
        int idx;
        while ((idx = s.indexOf(delim, start)) >= 0) {
            v.addElement(s.substring(start, idx));
            start = idx + dlen;
        }
        v.addElement(s.substring(start));
        String[] arr = new String[v.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (String) v.elementAt(i);
        return arr;
    }

    private String[] splitStr(String s, String delim, int limit) {
        if (limit < 0) return splitStr(s, delim);
        java.util.Vector v = new java.util.Vector();
        int start = 0, dlen = delim.length();
        int idx;
        while (v.size() < limit - 1 && (idx = s.indexOf(delim, start)) >= 0) {
            v.addElement(s.substring(start, idx));
            start = idx + dlen;
        }
        v.addElement(s.substring(start));
        String[] arr = new String[v.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (String) v.elementAt(i);
        return arr;
    }
}