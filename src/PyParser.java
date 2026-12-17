import java.util.Vector;

/** Recursive-descent parser: tokens -> PyNode tree. */
final class PyParser {

    private final PyTok[] t;
    private int p = 0;
    private int yields = 0;          // [3.1.1] yield count inside the def being parsed

    private static final String[] KEYWORDS = {
        "and", "as", "assert", "break", "class", "continue", "def", "del", "elif", "else",
        "except", "finally", "for", "from", "global", "if", "import", "in", "is", "lambda",
        "nonlocal", "not", "or", "pass", "raise", "return", "try", "while", "with", "yield"
    };

    private PyParser(PyTok[] toks) {
        t = toks;
    }

    /** Parse a whole module. */
    static PyNode[] parse(String src) {
        PyParser ps = new PyParser(PyLexer.tokenize(src));
        Vector out = new Vector();
        while (ps.cur().type != PyTok.EOF) {
            if (ps.cur().type == PyTok.NEWLINE) { ps.p++; continue; }
            ps.statement(out);
        }
        return toArray(out);
    }

    /** Parse a single expression (used for f-string fields). */
    private static PyNode parseExpr(String text, int line) {
        PyTok[] toks;
        try {
            toks = PyLexer.tokenize(text);
        } catch (PySyntaxError e) {
            throw new PySyntaxError("f-string: " + e.getMessage(), line);
        }
        PyParser ps = new PyParser(toks);
        PyNode e = ps.testList();
        if (ps.cur().type != PyTok.NEWLINE && ps.cur().type != PyTok.EOF) {
            throw new PySyntaxError("f-string: invalid expression '" + text + "'", line);
        }
        return e;
    }

    // ---- token helpers -------------------------------------------------

    private PyTok cur() { return t[p]; }

    private PyTok peek(int n) {
        int i = p + n;
        return i < t.length ? t[i] : t[t.length - 1];
    }

    private boolean isOp(String o) { return t[p].isOp(o); }

    private PyNode node(int kind, int line) { return new PyNode(kind, line); }

    private PyNode node(int kind) { return new PyNode(kind, t[p].line); }

    private void error(String msg) {
        throw new PySyntaxError(msg, cur().line);
    }

    private void expectOp(String o) {
        if (!isOp(o)) error("expected '" + o + "'");
        p++;
    }

    private void expectKw(String k) {
        if (!cur().isName(k)) error("expected '" + k + "'");
        p++;
    }

    private static boolean isKeyword(String s) {
        for (int i = 0; i < KEYWORDS.length; i++) if (KEYWORDS[i].equals(s)) return true;
        return false;
    }

    private String name() {
        PyTok k = cur();
        if (k.type != PyTok.NAME || isKeyword(k.s)) error("invalid syntax");
        p++;
        return k.s;
    }

    private static PyNode[] toArray(Vector v) {
        PyNode[] a = new PyNode[v.size()];
        v.copyInto(a);
        return a;
    }

    private static String[] toStrArray(Vector v) {
        String[] a = new String[v.size()];
        v.copyInto(a);
        return a;
    }

    // ---- statements ----------------------------------------------------

    private void statement(Vector out) {
        PyTok k = cur();
        if (k.type == PyTok.NAME) {
            String s = k.s;
            if (s.equals("if"))    { out.addElement(ifStmt()); return; }
            if (s.equals("while")) { out.addElement(whileStmt()); return; }
            if (s.equals("for"))   { out.addElement(forStmt()); return; }
            if (s.equals("def"))   { out.addElement(defStmt(null)); return; }
            if (s.equals("class")) { out.addElement(classStmt(null)); return; }
            if (s.equals("try"))   { out.addElement(tryStmt()); return; }
            if (s.equals("with"))  { out.addElement(withStmt()); return; }
            if (s.equals("async") && (peek(1).isName("def") || peek(1).isName("for") || peek(1).isName("with"))) {
                p++;                                   // [3.1.1] async treated as plain (no event loop)
                statement(out);
                return;
            }
        } else if (k.isOp("@")) {
            out.addElement(decorated());
            return;
        } else if (k.type == PyTok.INDENT) {
            error("unexpected indent");
        }
        simpleLine(out);
    }

    private void simpleLine(Vector out) {
        while (true) {
            out.addElement(simple());
            if (isOp(";")) {
                p++;
                if (cur().type == PyTok.NEWLINE || cur().type == PyTok.EOF) break;
                continue;
            }
            break;
        }
        if (cur().type == PyTok.NEWLINE) p++;
        else if (cur().type != PyTok.EOF) error("invalid syntax");
    }

    private PyNode[] block() {
        expectOp(":");
        Vector out = new Vector();
        if (cur().type == PyTok.NEWLINE) {
            p++;
            if (cur().type != PyTok.INDENT) error("expected an indented block");
            p++;
            while (cur().type != PyTok.DEDENT && cur().type != PyTok.EOF) {
                if (cur().type == PyTok.NEWLINE) { p++; continue; }
                statement(out);
            }
            if (cur().type == PyTok.DEDENT) p++;
        } else {
            simpleLine(out);
        }
        return toArray(out);
    }

    private PyNode ifStmt() {
        PyTok kw = cur();
        p++;                                   // 'if' or 'elif'
        PyNode n = node(PyNode.IF, kw.line);
        n.a = test();
        n.list = block();
        if (cur().isName("elif")) {
            n.list2 = new PyNode[] { ifStmt() };
        } else if (cur().isName("else")) {
            p++;
            n.list2 = block();
        }
        return n;
    }

    private PyNode whileStmt() {
        PyNode n = node(PyNode.WHILE);
        p++;
        n.a = test();
        n.list = block();
        if (cur().isName("else")) { p++; n.list2 = block(); }
        return n;
    }

    private PyNode forStmt() {
        PyNode n = node(PyNode.FOR);
        p++;
        n.a = targetList();
        expectKw("in");
        n.b = testList();
        n.list = block();
        if (cur().isName("else")) { p++; n.list2 = block(); }
        return n;
    }

    private PyNode defStmt(PyNode[] decorators) {
        PyNode n = node(PyNode.DEF);
        p++;
        n.name = name();
        expectOp("(");
        n.val = params(")");
        expectOp(")");
        if (isOp("->")) { p++; test(); }
        int savedYields = yields;
        yields = 0;
        n.list = block();
        n.op = yields > 0 ? 1 : 0;                     // [3.1.1] 1 = generator function
        yields = savedYields;
        n.list3 = decorators;
        return n;
    }

    private PyParams params(String end) {
        Vector names = new Vector();
        Vector defs = new Vector();
        String va = null;
        String kw = null;
        int nPos = -1;
        while (!isOp(end)) {
            if (isOp("*")) {
                p++;
                if (nPos < 0) nPos = names.size();
                if (cur().type == PyTok.NAME) {
                    va = name();
                    if (!end.equals(":") && isOp(":")) { p++; test(); }
                }                                      // [3.1.1] bare '*': keyword-only marker
            } else if (isOp("**")) {
                p++;
                kw = name();
                if (!end.equals(":") && isOp(":")) { p++; test(); }
            } else if (isOp("/")) {
                p++;                                   // [3.1.1] positional-only marker: ignored
            } else {
                String nm = name();
                if (!end.equals(":") && isOp(":")) { p++; test(); }   // annotation, ignored
                PyNode d = null;
                if (isOp("=")) { p++; d = test(); }
                names.addElement(nm);
                defs.addElement(d);
            }
            if (isOp(",")) p++;
            else break;
        }
        PyParams pr = new PyParams();
        pr.names = toStrArray(names);
        pr.defaults = new PyNode[defs.size()];
        defs.copyInto(pr.defaults);
        pr.varArg = va;
        pr.kwArg = kw;
        pr.nPos = nPos;
        return pr;
    }

    private PyNode classStmt(PyNode[] decorators) {
        PyNode n = node(PyNode.CLASS);
        p++;
        n.name = name();
        Vector bases = new Vector();
        if (isOp("(")) {
            p++;
            while (!isOp(")")) {
                if (cur().type == PyTok.NAME && peek(1).isOp("=")) { p += 2; test(); }   // [3.1.1] metaclass=...
                else if (isOp("**")) { p++; test(); }
                else bases.addElement(test());
                if (isOp(",")) p++;
                else break;
            }
            expectOp(")");
        }
        n.list2 = toArray(bases);
        n.list = block();
        n.list3 = decorators;
        return n;
    }

    private PyNode decorated() {
        Vector decs = new Vector();
        while (isOp("@")) {
            p++;
            decs.addElement(test());
            if (cur().type == PyTok.NEWLINE) p++;
            else error("invalid syntax");
        }
        PyNode[] d = toArray(decs);
        if (cur().isName("def")) return defStmt(d);
        if (cur().isName("class")) return classStmt(d);
        error("decorator must be followed by def or class");
        return null;
    }

    private PyNode tryStmt() {
        PyNode n = node(PyNode.TRY);
        p++;
        n.list = block();
        Vector hs = new Vector();
        while (cur().isName("except")) {
            PyNode h = node(PyNode.HANDLER);
            p++;
            if (!isOp(":")) {
                h.a = test();
                if (cur().isName("as")) { p++; h.name = name(); }
                else if (isOp(",")) { p++; h.name = name(); }          // [3.1.1] Python 2 "except E, e"
            }
            h.list = block();
            hs.addElement(h);
        }
        n.list2 = toArray(hs);
        if (cur().isName("else")) {
            PyNode b = node(PyNode.BLOCK);
            p++;
            b.list = block();
            n.b = b;
        }
        if (cur().isName("finally")) {
            PyNode c = node(PyNode.BLOCK);
            p++;
            c.list = block();
            n.c = c;
        }
        if (n.list2.length == 0 && n.c == null) error("expected 'except' or 'finally' block");
        return n;
    }

    private PyNode withStmt() {
        PyNode first = node(PyNode.WITH);
        p++;
        Vector items = new Vector();      // pairs: expr, target
        while (true) {
            PyNode e = test();
            PyNode target = null;
            if (cur().isName("as")) { p++; target = targetItem(); }
            items.addElement(e);
            items.addElement(target);
            if (isOp(",")) p++;
            else break;
        }
        PyNode[] body = block();
        // nest from the inside out
        PyNode inner = null;
        for (int i = items.size() - 2; i >= 0; i -= 2) {
            PyNode w = (i == 0) ? first : node(PyNode.WITH, first.line);
            w.a = (PyNode) items.elementAt(i);
            w.b = (PyNode) items.elementAt(i + 1);
            w.list = (inner == null) ? body : new PyNode[] { inner };
            inner = w;
        }
        return inner;
    }

    private boolean endOfSimple() {
        PyTok k = cur();
        return k.type == PyTok.NEWLINE || k.type == PyTok.EOF || k.isOp(";");
    }

    private PyNode simple() {
        PyTok k = cur();
        if (k.type == PyTok.NAME) {
            String s = k.s;
            if (s.equals("pass"))     { p++; return node(PyNode.PASS, k.line); }
            if (s.equals("break"))    { p++; return node(PyNode.BREAK, k.line); }
            if (s.equals("continue")) { p++; return node(PyNode.CONTINUE, k.line); }
            if (s.equals("return")) {
                PyNode n = node(PyNode.RETURN, k.line);
                p++;
                if (!endOfSimple()) n.a = testList();
                return n;
            }
            if (s.equals("import")) return importStmt();
            if (s.equals("from"))   return fromStmt();
            if (s.equals("global") || s.equals("nonlocal")) {
                PyNode n = node(s.equals("global") ? PyNode.GLOBAL : PyNode.NONLOCAL, k.line);
                p++;
                Vector names = new Vector();
                names.addElement(name());
                while (isOp(",")) { p++; names.addElement(name()); }
                n.names = toStrArray(names);
                return n;
            }
            if (s.equals("del")) {
                PyNode n = node(PyNode.DEL, k.line);
                p++;
                Vector items = new Vector();
                items.addElement(bitOr());
                while (isOp(",")) { p++; items.addElement(bitOr()); }
                n.list = toArray(items);
                return n;
            }
            if (s.equals("assert")) {
                PyNode n = node(PyNode.ASSERT, k.line);
                p++;
                n.a = test();
                if (isOp(",")) { p++; n.b = test(); }
                return n;
            }
            if (s.equals("raise")) {
                PyNode n = node(PyNode.RAISE, k.line);
                p++;
                if (!endOfSimple()) {
                    n.a = test();
                    if (cur().isName("from")) { p++; test(); }
                }
                return n;
            }
            if (s.equals("yield")) {
                PyNode n = node(PyNode.EXPR, k.line);
                n.a = yieldExpr();
                return n;
            }
            if (s.equals("print") && isPy2Print()) return py2Print();
        }
        return exprStmt();
    }

    /** [3.1.1] yield / yield from (generators run eagerly, see PythonInterpreter). */
    private PyNode yieldExpr() {
        PyNode n = node(PyNode.YIELD);
        p++;
        yields++;
        if (cur().isName("from")) { p++; n.op = 1; n.a = test(); return n; }
        if (!endOfSimple() && !isOp(")")) n.a = testList();
        return n;
    }

    /** [3.1.1] "print x" (Python 2) when print is not followed by ( = . [ etc. */
    private boolean isPy2Print() {
        PyTok nx = peek(1);
        if (nx.type == PyTok.NEWLINE || nx.type == PyTok.EOF) return false;
        if (nx.type == PyTok.OP) {
            String o = nx.s;
            return o.equals(">>") || o.equals("-") || o.equals("{") || o.equals("~");
        }
        return nx.type == PyTok.STR || nx.type == PyTok.FSTR || nx.type == PyTok.INT || nx.type == PyTok.FLOAT
            || (nx.type == PyTok.NAME && !nx.isName("if") && !nx.isName("in") && !nx.isName("is")
                && !nx.isName("and") && !nx.isName("or") && !nx.isName("for"));
    }

    private PyNode py2Print() {
        PyTok k = cur();
        p++;
        if (isOp(">>")) { p++; test(); if (isOp(",")) p++; }      // print >>f, x : printed to the console
        Vector args = new Vector();
        boolean trailing = false;
        while (!endOfSimple()) {
            args.addElement(test());
            trailing = false;
            if (isOp(",")) { p++; trailing = true; } else break;
        }
        PyNode call = node(PyNode.CALL, k.line);
        PyNode fn = node(PyNode.NAME, k.line);
        fn.name = "print";
        call.a = fn;
        call.list = toArray(args);
        if (trailing) {
            call.names = new String[] { "end" };
            call.list2 = new PyNode[] { constant(" ", k.line) };
        } else {
            call.names = new String[0];
            call.list2 = new PyNode[0];
        }
        PyNode n = node(PyNode.EXPR, k.line);
        n.a = call;
        return n;
    }

    private PyNode importStmt() {
        PyNode n = node(PyNode.IMPORT);
        p++;
        Vector mods = new Vector();
        Vector als = new Vector();
        while (true) {
            String m = name();
            while (isOp(".")) { p++; m = m + "." + name(); }
            String a = null;
            if (cur().isName("as")) { p++; a = name(); }
            mods.addElement(m);
            als.addElement(a);
            if (isOp(",")) p++;
            else break;
        }
        n.names = toStrArray(mods);
        n.names2 = toStrArray(als);
        return n;
    }

    private PyNode fromStmt() {
        PyNode n = node(PyNode.FROM);
        p++;
        StringBuffer dots = new StringBuffer();          // relative import: from . import x, from ..a import b
        while (isOp(".")) { p++; dots.append('.'); }
        String m = "";
        if (dots.length() == 0 || !cur().isName("import")) {
            m = name();
            while (isOp(".")) { p++; m = m + "." + name(); }
        }
        n.name = dots.toString() + m;
        expectKw("import");
        if (isOp("*")) {
            p++;
            return n;                          // names == null means "import *"
        }
        boolean paren = false;
        if (isOp("(")) { paren = true; p++; }
        Vector items = new Vector();
        Vector als = new Vector();
        while (true) {
            items.addElement(name());
            String a = null;
            if (cur().isName("as")) { p++; a = name(); }
            als.addElement(a);
            if (isOp(",")) {
                p++;
                if (paren && isOp(")")) break;
            } else break;
        }
        if (paren) expectOp(")");
        n.names = toStrArray(items);
        n.names2 = toStrArray(als);
        return n;
    }

    private static int augOp(String s) {
        if (s.equals("+=")) return PyNode.ADD;
        if (s.equals("-=")) return PyNode.SUB;
        if (s.equals("*=")) return PyNode.MUL;
        if (s.equals("/=")) return PyNode.DIV;
        if (s.equals("//=")) return PyNode.FDIV;
        if (s.equals("%=")) return PyNode.MOD;
        if (s.equals("**=")) return PyNode.POW;
        if (s.equals("<<=")) return PyNode.LSH;
        if (s.equals(">>=")) return PyNode.RSH;
        if (s.equals("&=")) return PyNode.BAND;
        if (s.equals("|=")) return PyNode.BOR;
        if (s.equals("^=")) return PyNode.BXOR;
        return 0;
    }

    private PyNode exprStmt() {
        PyTok first = cur();
        PyNode e = testList();
        if (isOp("=")) {
            PyNode n = node(PyNode.ASSIGN, first.line);
            Vector targets = new Vector();
            targets.addElement(e);
            PyNode value = null;
            while (isOp("=")) {
                p++;
                PyNode nx = cur().isName("yield") ? yieldExpr() : testList();
                if (isOp("=")) targets.addElement(nx);
                else value = nx;
            }
            n.list = toArray(targets);
            n.a = value;
            return n;
        }
        if (cur().type == PyTok.OP && augOp(cur().s) != 0) {
            PyNode n = node(PyNode.AUG, first.line);
            n.op = augOp(cur().s);
            p++;
            n.a = e;
            n.b = testList();
            return n;
        }
        if (isOp(":")) {                       // annotated assignment: x: int = 5
            p++;
            test();
            if (isOp("=")) {
                p++;
                PyNode n = node(PyNode.ASSIGN, first.line);
                n.list = new PyNode[] { e };
                n.a = testList();
                return n;
            }
            return node(PyNode.PASS, first.line);
        }
        PyNode n = node(PyNode.EXPR, first.line);
        n.a = e;
        return n;
    }

    // ---- expressions ---------------------------------------------------

    private boolean endOfExprList() {
        PyTok k = cur();
        if (k.type == PyTok.NEWLINE || k.type == PyTok.EOF) return true;
        if (k.type == PyTok.OP) {
            String s = k.s;
            return s.equals("=") || s.equals(")") || s.equals("]") || s.equals("}")
                || s.equals(";") || s.equals(":") || augOp(s) != 0;
        }
        return false;
    }

    private PyNode starOrTest() {
        if (isOp("*")) {
            PyNode s = node(PyNode.STAR);
            p++;
            s.a = bitOr();
            return s;
        }
        return test();
    }

    /** expr [, expr]* -- makes a tuple when a comma is present. */
    private PyNode testList() {
        PyTok first = cur();
        PyNode e = starOrTest();
        if (!isOp(",")) return e;
        Vector items = new Vector();
        items.addElement(e);
        while (isOp(",")) {
            p++;
            if (endOfExprList()) break;
            items.addElement(starOrTest());
        }
        PyNode n = node(PyNode.TUPLE, first.line);
        n.list = toArray(items);
        return n;
    }

    private PyNode targetItem() {
        if (isOp("*")) {
            PyNode s = node(PyNode.STAR);
            p++;
            s.a = bitOr();
            return s;
        }
        return bitOr();
    }

    /** Targets of a for loop / comprehension: stops before 'in'. */
    private PyNode targetList() {
        PyTok first = cur();
        PyNode e = targetItem();
        if (!isOp(",")) return e;
        Vector items = new Vector();
        items.addElement(e);
        while (isOp(",")) {
            p++;
            if (cur().isName("in")) break;
            items.addElement(targetItem());
        }
        PyNode n = node(PyNode.TUPLE, first.line);
        n.list = toArray(items);
        return n;
    }

    private PyNode test() {
        if (cur().isName("lambda")) return lambda();
        if (cur().type == PyTok.NAME && peek(1).isOp(":=")) {      // [3.1.1] walrus
            PyNode n = node(PyNode.NAMED);
            n.name = name();
            p++;
            n.a = test();
            return n;
        }
        PyNode e = orTest();
        if (cur().isName("if")) {
            PyTok k = cur();
            p++;
            PyNode cond = orTest();
            if (!cur().isName("else")) error("expected 'else' in conditional expression");
            p++;
            PyNode n = node(PyNode.IFEXP, k.line);
            n.a = cond;
            n.b = e;
            n.c = test();
            return n;
        }
        return e;
    }

    private PyNode lambda() {
        PyNode n = node(PyNode.LAMBDA);
        p++;
        n.val = params(":");
        expectOp(":");
        n.a = test();
        return n;
    }

    private PyNode orTest() {
        PyNode l = andTest();
        while (cur().isName("or")) {
            PyNode n = node(PyNode.OR);
            p++;
            n.a = l;
            n.b = andTest();
            l = n;
        }
        return l;
    }

    private PyNode andTest() {
        PyNode l = notTest();
        while (cur().isName("and")) {
            PyNode n = node(PyNode.AND);
            p++;
            n.a = l;
            n.b = notTest();
            l = n;
        }
        return l;
    }

    private PyNode notTest() {
        if (cur().isName("not")) {
            PyNode n = node(PyNode.NOT);
            p++;
            n.a = notTest();
            return n;
        }
        return comparison();
    }

    private int cmpOp() {
        PyTok k = cur();
        if (k.type == PyTok.OP) {
            String s = k.s;
            if (s.equals("==")) return PyNode.EQ;
            if (s.equals("!=")) return PyNode.NE;
            if (s.equals("<"))  return PyNode.LT;
            if (s.equals("<=")) return PyNode.LE;
            if (s.equals(">"))  return PyNode.GT;
            if (s.equals(">=")) return PyNode.GE;
            return 0;
        }
        if (k.type == PyTok.NAME) {
            if (k.s.equals("in")) return PyNode.IN;
            if (k.s.equals("not") && peek(1).isName("in")) return PyNode.NOTIN;
            if (k.s.equals("is")) return peek(1).isName("not") ? PyNode.ISNOT : PyNode.IS;
        }
        return 0;
    }

    private PyNode comparison() {
        PyNode l = bitOr();
        int op = cmpOp();
        if (op == 0) return l;
        PyNode n = node(PyNode.CMP, l.line);
        n.a = l;
        Vector rights = new Vector();
        int[] ops = new int[8];
        int cnt = 0;
        while (op != 0) {
            if (op == PyNode.NOTIN || op == PyNode.ISNOT) p += 2;
            else p++;
            if (cnt >= ops.length) error("comparison chain too long");
            ops[cnt++] = op;
            rights.addElement(bitOr());
            op = cmpOp();
        }
        n.list = toArray(rights);
        n.ops = new int[cnt];
        System.arraycopy(ops, 0, n.ops, 0, cnt);
        return n;
    }

    private PyNode bin(int op, PyNode l, PyNode r, int line) {
        PyNode n = node(PyNode.BIN, line);
        n.op = op;
        n.a = l;
        n.b = r;
        return n;
    }

    private PyNode bitOr() {
        PyNode l = bitXor();
        while (isOp("|")) { int ln = cur().line; p++; l = bin(PyNode.BOR, l, bitXor(), ln); }
        return l;
    }

    private PyNode bitXor() {
        PyNode l = bitAnd();
        while (isOp("^")) { int ln = cur().line; p++; l = bin(PyNode.BXOR, l, bitAnd(), ln); }
        return l;
    }

    private PyNode bitAnd() {
        PyNode l = shift();
        while (isOp("&")) { int ln = cur().line; p++; l = bin(PyNode.BAND, l, shift(), ln); }
        return l;
    }

    private PyNode shift() {
        PyNode l = arith();
        while (isOp("<<") || isOp(">>")) {
            int op = isOp("<<") ? PyNode.LSH : PyNode.RSH;
            int ln = cur().line;
            p++;
            l = bin(op, l, arith(), ln);
        }
        return l;
    }

    private PyNode arith() {
        PyNode l = term();
        while (isOp("+") || isOp("-")) {
            int op = isOp("+") ? PyNode.ADD : PyNode.SUB;
            int ln = cur().line;
            p++;
            l = bin(op, l, term(), ln);
        }
        return l;
    }

    private PyNode term() {
        PyNode l = factor();
        while (isOp("*") || isOp("/") || isOp("//") || isOp("%")) {
            String s = cur().s;
            int op = s.equals("*") ? PyNode.MUL : s.equals("/") ? PyNode.DIV
                   : s.equals("//") ? PyNode.FDIV : PyNode.MOD;
            int ln = cur().line;
            p++;
            l = bin(op, l, factor(), ln);
        }
        return l;
    }

    private PyNode factor() {
        if (isOp("-") || isOp("+") || isOp("~")) {
            String s = cur().s;
            int ln = cur().line;
            p++;
            PyNode operand = factor();
            if (s.equals("-") && operand.kind == PyNode.CONST) {
                if (operand.val instanceof Long) {
                    PyNode c = node(PyNode.CONST, ln);
                    c.val = new Long(-((Long) operand.val).longValue());
                    return c;
                }
                if (operand.val instanceof Double) {
                    PyNode c = node(PyNode.CONST, ln);
                    c.val = new Double(-((Double) operand.val).doubleValue());
                    return c;
                }
            }
            PyNode n = node(PyNode.UNARY, ln);
            n.op = s.equals("-") ? PyNode.NEG : s.equals("+") ? PyNode.POS : PyNode.INV;
            n.a = operand;
            return n;
        }
        return power();
    }

    private PyNode power() {
        PyNode b = atomExpr();
        if (isOp("**")) {
            int ln = cur().line;
            p++;
            return bin(PyNode.POW, b, factor(), ln);
        }
        return b;
    }

    private PyNode atomExpr() {
        PyNode e = atom();
        while (true) {
            PyTok k = cur();
            if (k.isOp("(")) {
                e = callRest(e);
            } else if (k.isOp("[")) {
                p++;
                PyNode n = node(PyNode.INDEX, k.line);
                n.a = e;
                n.b = subscript();
                expectOp("]");
                e = n;
            } else if (k.isOp(".")) {
                p++;
                PyNode n = node(PyNode.ATTR, k.line);
                n.a = e;
                n.name = name();
                e = n;
            } else {
                break;
            }
        }
        return e;
    }

    private PyNode callRest(PyNode fn) {
        PyTok open = cur();
        p++;
        PyNode n = node(PyNode.CALL, open.line);
        n.a = fn;
        Vector args = new Vector();
        Vector kwn = new Vector();
        Vector kwv = new Vector();
        while (!isOp(")")) {
            if (isOp("*")) {
                PyNode s = node(PyNode.STAR);
                p++;
                s.a = test();
                args.addElement(s);
            } else if (isOp("**")) {
                PyNode s = node(PyNode.DSTAR);
                p++;
                s.a = test();
                kwn.addElement(null);
                kwv.addElement(s);
            } else if (cur().type == PyTok.NAME && peek(1).isOp("=")) {
                String nm = cur().s;
                p += 2;
                kwn.addElement(nm);
                kwv.addElement(test());
            } else {
                PyNode e = test();
                if (cur().isName("for")) e = comprehension(PyNode.COMP_GEN, e, null);
                args.addElement(e);
            }
            if (isOp(",")) p++;
            else break;
        }
        expectOp(")");
        n.list = toArray(args);
        n.names = new String[kwn.size()];
        kwn.copyInto(n.names);
        n.list2 = toArray(kwv);
        return n;
    }

    private PyNode subscript() {
        PyTok first = cur();
        PyNode lo = null;
        if (!isOp(":")) {
            lo = test();
            if (isOp(",")) {                      // a[1, 2] -> tuple key
                Vector items = new Vector();
                items.addElement(lo);
                while (isOp(",")) {
                    p++;
                    if (isOp("]")) break;
                    items.addElement(test());
                }
                PyNode tup = node(PyNode.TUPLE, first.line);
                tup.list = toArray(items);
                return tup;
            }
            if (!isOp(":")) return lo;
        }
        PyNode s = node(PyNode.SLICE, first.line);
        s.a = lo;
        expectOp(":");
        if (!isOp(":") && !isOp("]")) s.b = test();
        if (isOp(":")) {
            p++;
            if (!isOp("]")) s.c = test();
        }
        return s;
    }

    private PyNode comprehension(int flavour, PyNode elem, PyNode key) {
        PyNode n = node(PyNode.COMP, elem.line);
        n.op = flavour;
        n.a = elem;
        n.b = key;
        Vector gens = new Vector();
        while (cur().isName("for")) {
            PyNode g = node(PyNode.COMPFOR);
            p++;
            g.a = targetList();
            expectKw("in");
            g.b = orTest();
            Vector conds = new Vector();
            while (cur().isName("if")) {
                p++;
                conds.addElement(orTest());
            }
            g.list = toArray(conds);
            gens.addElement(g);
        }
        n.list = toArray(gens);
        return n;
    }

    private PyNode constant(Object v, int line) {
        PyNode n = node(PyNode.CONST, line);
        n.val = v;
        return n;
    }

    private PyNode atom() {
        PyTok k = cur();
        switch (k.type) {
            case PyTok.INT:
                p++;
                return constant(k.bv != null ? (Object) k.bv : (Object) new Long(k.iv), k.line);
            case PyTok.FLOAT:
                p++;
                return constant(new Double(k.dv), k.line);
            case PyTok.STR:
            case PyTok.FSTR:
                return stringAtom();
            case PyTok.NAME: {
                String s = k.s;
                if (s.equals("True"))  { p++; return constant(Boolean.TRUE, k.line); }
                if (s.equals("False")) { p++; return constant(Boolean.FALSE, k.line); }
                if (s.equals("None"))  { p++; return constant(PyNone.NONE, k.line); }
                PyNode n = node(PyNode.NAME, k.line);
                n.name = name();
                return n;
            }
            case PyTok.OP:
                break;
            default:
                error("invalid syntax");
        }
        if (k.isOp("...")) { p++; return constant(PyNone.NONE, k.line); }   // [3.1.1] Ellipsis
        if (k.isOp("(") && peek(1).isName("yield")) {
            p++;
            PyNode y = yieldExpr();
            expectOp(")");
            return y;
        }
        if (k.isOp("(")) {
            p++;
            if (isOp(")")) {
                p++;
                PyNode n = node(PyNode.TUPLE, k.line);
                n.list = new PyNode[0];
                return n;
            }
            PyNode e = starOrTest();
            if (cur().isName("for")) {
                e = comprehension(PyNode.COMP_GEN, e, null);
                expectOp(")");
                return e;
            }
            if (isOp(",")) {
                Vector items = new Vector();
                items.addElement(e);
                while (isOp(",")) {
                    p++;
                    if (isOp(")")) break;
                    items.addElement(starOrTest());
                }
                expectOp(")");
                PyNode n = node(PyNode.TUPLE, k.line);
                n.list = toArray(items);
                return n;
            }
            expectOp(")");
            return e;
        }
        if (k.isOp("[")) {
            p++;
            if (isOp("]")) {
                p++;
                PyNode n = node(PyNode.LIST, k.line);
                n.list = new PyNode[0];
                return n;
            }
            PyNode e = starOrTest();
            if (cur().isName("for")) {
                e = comprehension(PyNode.COMP_LIST, e, null);
                expectOp("]");
                return e;
            }
            Vector items = new Vector();
            items.addElement(e);
            while (isOp(",")) {
                p++;
                if (isOp("]")) break;
                items.addElement(starOrTest());
            }
            expectOp("]");
            PyNode n = node(PyNode.LIST, k.line);
            n.list = toArray(items);
            return n;
        }
        if (k.isOp("{")) return braceAtom();
        error("invalid syntax");
        return null;
    }

    private PyNode braceAtom() {
        PyTok k = cur();
        p++;
        if (isOp("}")) {
            p++;
            PyNode n = node(PyNode.DICT, k.line);
            n.list = new PyNode[0];
            n.list2 = new PyNode[0];
            return n;
        }
        if (isOp("**")) return dictWithUnpack(k);           // [3.1.1] {**a, 'k': v}
        PyNode first = test();
        if (isOp(":")) {                                  // dict
            p++;
            PyNode firstVal = test();
            if (cur().isName("for")) {
                PyNode c = comprehension(PyNode.COMP_DICT, firstVal, first);
                expectOp("}");
                return c;
            }
            Vector ks = new Vector();
            Vector vs = new Vector();
            ks.addElement(first);
            vs.addElement(firstVal);
            while (isOp(",")) {
                p++;
                if (isOp("}")) break;
                if (isOp("**")) {
                    PyNode s = node(PyNode.DSTAR);
                    p++;
                    s.a = bitOr();
                    ks.addElement(null);
                    vs.addElement(s);
                    continue;
                }
                ks.addElement(test());
                expectOp(":");
                vs.addElement(test());
            }
            expectOp("}");
            PyNode n = node(PyNode.DICT, k.line);
            n.list = toArray(ks);
            n.list2 = toArray(vs);
            return n;
        }
        if (cur().isName("for")) {                        // set comprehension
            PyNode c = comprehension(PyNode.COMP_SET, first, null);
            expectOp("}");
            return c;
        }
        Vector items = new Vector();
        items.addElement(first);
        while (isOp(",")) {
            p++;
            if (isOp("}")) break;
            items.addElement(test());
        }
        expectOp("}");
        PyNode n = node(PyNode.SET, k.line);
        n.list = toArray(items);
        return n;
    }

    /** [3.1.1] dict display that contains **mapping entries (key node null, value DSTAR). */
    private PyNode dictWithUnpack(PyTok k) {
        Vector ks = new Vector();
        Vector vs = new Vector();
        while (!isOp("}")) {
            if (isOp("**")) {
                PyNode s = node(PyNode.DSTAR);
                p++;
                s.a = bitOr();
                ks.addElement(null);
                vs.addElement(s);
            } else {
                ks.addElement(test());
                expectOp(":");
                vs.addElement(test());
            }
            if (isOp(",")) p++;
            else break;
        }
        expectOp("}");
        PyNode n = node(PyNode.DICT, k.line);
        n.list = new PyNode[ks.size()];
        ks.copyInto(n.list);
        n.list2 = toArray(vs);
        return n;
    }

    // ---- strings -------------------------------------------------------

    private PyNode stringAtom() {
        int line = cur().line;
        Vector parts = new Vector();
        boolean anyF = false;
        while (cur().type == PyTok.STR || cur().type == PyTok.FSTR) {
            PyTok s = cur();
            p++;
            if (s.type == PyTok.STR) {
                parts.addElement(constant(s.s, s.line));
            } else {
                anyF = true;
                PyNode[] sub = fstringParts(s.s, s.iv == 1, s.line);
                for (int i = 0; i < sub.length; i++) parts.addElement(sub[i]);
            }
        }
        if (!anyF) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < parts.size(); i++) sb.append((String) ((PyNode) parts.elementAt(i)).val);
            return constant(sb.toString(), line);
        }
        PyNode n = node(PyNode.FSTR, line);
        n.list = toArray(parts);
        return n;
    }

    private PyNode[] fstringParts(String raw, boolean isRaw, int line) {
        Vector parts = new Vector();
        StringBuffer lit = new StringBuffer();
        int n = raw.length();
        int i = 0;
        while (i < n) {
            char c = raw.charAt(i);
            if (c == '{') {
                if (i + 1 < n && raw.charAt(i + 1) == '{') { lit.append('{'); i += 2; continue; }
                if (lit.length() > 0) {
                    String l = lit.toString();
                    parts.addElement(constant(isRaw ? l : PyLexer.unescape(l), line));
                    lit.setLength(0);
                }
                int j = i + 1;
                int depth = 0;
                char q = 0;
                int convAt = -1;
                int specStart = -1;
                int close = -1;
                while (j < n) {
                    char d = raw.charAt(j);
                    if (q != 0) { if (d == q) q = 0; j++; continue; }
                    if (d == '\'' || d == '"') { q = d; j++; continue; }
                    if (d == '(' || d == '[' || d == '{') {
                        depth++;
                    } else if (d == ')' || d == ']') {
                        depth--;
                    } else if (d == '}') {
                        if (depth == 0) { close = j; break; }
                        depth--;
                    } else if (depth == 0 && d == '!' && j + 1 < n && raw.charAt(j + 1) != '='
                               && convAt < 0 && specStart < 0) {
                        convAt = j;
                    } else if (depth == 0 && d == ':' && specStart < 0) {
                        specStart = j;
                        int k = j + 1;
                        int sd = 0;
                        while (k < n) {
                            char e = raw.charAt(k);
                            if (e == '{') sd++;
                            else if (e == '}') { if (sd == 0) break; sd--; }
                            k++;
                        }
                        close = k;
                        break;
                    }
                    j++;
                }
                if (close < 0 || close >= n) throw new PySyntaxError("f-string: expecting '}'", line);
                int exprEnd = convAt >= 0 ? convAt : (specStart >= 0 ? specStart : close);
                String exprText = raw.substring(i + 1, exprEnd).trim();
                boolean debug = false;                       // [3.1.1] f"{x=}"
                if (exprText.endsWith("=") && !exprText.endsWith("==") && !exprText.endsWith("!=")
                        && !exprText.endsWith("<=") && !exprText.endsWith(">=")) {
                    debug = true;
                    parts.addElement(constant(raw.substring(i + 1, exprEnd), line));
                    exprText = exprText.substring(0, exprText.length() - 1).trim();
                }
                if (exprText.length() == 0) throw new PySyntaxError("f-string: empty expression", line);
                PyNode fmt = node(PyNode.FMT, line);
                fmt.a = parseExpr(exprText, line);
                if (convAt >= 0) {
                    fmt.name = raw.substring(convAt + 1, specStart >= 0 ? specStart : close).trim();
                } else if (debug && specStart < 0) {
                    fmt.name = "r";
                }
                if (specStart >= 0) {
                    PyNode spec = node(PyNode.FSTR, line);
                    spec.list = fstringParts(raw.substring(specStart + 1, close), isRaw, line);
                    fmt.b = spec;
                }
                parts.addElement(fmt);
                i = close + 1;
                continue;
            }
            if (c == '}') {
                if (i + 1 < n && raw.charAt(i + 1) == '}') { lit.append('}'); i += 2; continue; }
                throw new PySyntaxError("f-string: single '}' is not allowed", line);
            }
            lit.append(c);
            i++;
        }
        if (lit.length() > 0) {
            String l = lit.toString();
            parts.addElement(constant(isRaw ? l : PyLexer.unescape(l), line));
        }
        return toArray(parts);
    }
}
