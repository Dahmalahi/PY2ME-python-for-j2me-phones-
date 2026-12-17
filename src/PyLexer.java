import java.util.Vector;

/** One lexical token. */
final class PyTok {
    static final int NAME = 1, INT = 2, FLOAT = 3, STR = 4, FSTR = 5, OP = 6,
                     NEWLINE = 7, INDENT = 8, DEDENT = 9, EOF = 10;
    final int type;
    final String s;
    final int line;
    long iv;      // INT value; for STR/FSTR: 1 if raw
    BigInt bv;    // [3.1.2] INT value when it does not fit in 64 bits
    double dv;    // FLOAT value

    PyTok(int type, String s, int line) {
        this.type = type;
        this.s = s;
        this.line = line;
    }

    boolean isOp(String o)   { return type == OP && s.equals(o); }
    boolean isName(String n) { return type == NAME && s.equals(n); }
}

/** Thrown for lexing / parsing errors. */
final class PySyntaxError extends RuntimeException {
    final int line;
    PySyntaxError(String msg, int line) {
        super(msg);
        this.line = line;
    }
}

/**
 * Turns Python source into tokens, including INDENT / DEDENT / NEWLINE
 * tokens so the parser never has to look at raw text again.
 */
final class PyLexer {

    private final String src;
    private final int len;
    private int pos = 0;
    private int line = 1;
    private int depth = 0;                       // bracket nesting
    private final Vector toks = new Vector();
    private final int[] indents = new int[100];
    private int nInd = 1;                        // indents[0] == 0

    private static final String[] OPS3 = { "**=", "//=", ">>=", "<<=", "..." };
    private static final String[] OPS2 = {
        "**", "//", ">>", "<<", "<=", ">=", "==", "!=", "+=", "-=", "*=", "/=",
        "%=", "&=", "|=", "^=", "->", ":=", "<>", "@="
    };
    private static final String OPS1 = "+-*/%<>=&|^~@:;,.()[]{}";

    private PyLexer(String s) {
        src = normalize(s);
        len = src.length();
    }

    static PyTok[] tokenize(String s) {
        PyLexer lx = new PyLexer(s);
        lx.run();
        PyTok[] arr = new PyTok[lx.toks.size()];
        lx.toks.copyInto(arr);
        return arr;
    }

    private static String normalize(String s) {
        StringBuffer sb = new StringBuffer(s.length());
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c == '\r') {
                if (i + 1 < n && s.charAt(i + 1) == '\n') continue;
                sb.append('\n');
            } else if (c == '\u2028' || c == '\u2029' || c == '\u0085') {
                sb.append('\n');            // [3.1.1] Symbian/S40 text boxes use these as line breaks
            } else if (c == '\u00A0' || c == '\u2007' || c == '\u202F' || c == '\u3000'
                       || (c >= '\u2000' && c <= '\u200A')) {
                sb.append(' ');              // [3.1.1] non-breaking / typographic spaces from web copy-paste
            } else if (c == '\u200B' || c == '\u200C' || c == '\u200D' || c == '\u2060') {
                // [3.1.1] zero-width characters: dropped
            } else if (c != '\uFEFF') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private PyTok add(int type, String s) {
        PyTok t = new PyTok(type, s, line);
        toks.addElement(t);
        return t;
    }

    private static boolean isDigit(char c) { return c >= '0' && c <= '9'; }

    private static boolean isNameStart(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || (c > 127 && !isSmartQuote(c));
    }

    /** [3.1.1] Curly quotes typed by phone keyboards / copied from the web. */
    static boolean isSmartQuote(char c) {
        return c == '\u201C' || c == '\u201D' || c == '\u2018' || c == '\u2019' || c == '\u00AB' || c == '\u00BB';
    }

    private static boolean isNameChar(char c) { return isNameStart(c) || isDigit(c); }

    private void run() {
        boolean lineStart = true;
        while (pos < len) {
            if (lineStart && depth == 0) {
                int col = 0;
                int p = pos;
                while (p < len) {
                    char ch = src.charAt(p);
                    if (ch == ' ') col++;
                    else if (ch == '\t') col = (col / 8 + 1) * 8;
                    else break;
                    p++;
                }
                if (p >= len) { pos = p; break; }
                char first = src.charAt(p);
                if (first == '\n') { pos = p + 1; line++; continue; }
                if (first == '#') {
                    while (p < len && src.charAt(p) != '\n') p++;
                    pos = p;
                    continue;
                }
                pos = p;
                if (col > indents[nInd - 1]) {
                    if (nInd >= indents.length) throw new PySyntaxError("too many nested blocks", line);
                    indents[nInd++] = col;
                    add(PyTok.INDENT, "");
                } else {
                    while (col < indents[nInd - 1]) {
                        nInd--;
                        add(PyTok.DEDENT, "");
                    }
                    if (col != indents[nInd - 1]) {
                        throw new PySyntaxError("unindent does not match any outer indentation level", line);
                    }
                }
                lineStart = false;
            }

            char c = src.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\f') { pos++; continue; }
            if (c == '\n') {
                if (depth == 0) {
                    add(PyTok.NEWLINE, "");
                    lineStart = true;
                }
                pos++;
                line++;
                continue;
            }
            if (c == '\\' && pos + 1 < len && src.charAt(pos + 1) == '\n') {
                pos += 2;
                line++;
                continue;
            }
            if (c == '#') {
                while (pos < len && src.charAt(pos) != '\n') pos++;
                continue;
            }
            if (isDigit(c) || (c == '.' && pos + 1 < len && isDigit(src.charAt(pos + 1)))) {
                number();
                continue;
            }
            if (isNameStart(c)) {
                int st = pos;
                while (pos < len && isNameChar(src.charAt(pos))) pos++;
                String w = src.substring(st, pos);
                if (pos < len && (src.charAt(pos) == '"' || src.charAt(pos) == '\'')
                        && w.length() <= 2 && isStrPrefix(w)) {
                    stringTok(w.toLowerCase());
                } else {
                    add(PyTok.NAME, w);
                }
                continue;
            }
            if (c == '"' || c == '\'') { stringTok(""); continue; }
            if (isSmartQuote(c)) { smartString(); continue; }
            operator();
        }

        if (toks.size() > 0) {
            PyTok last = (PyTok) toks.lastElement();
            if (last.type != PyTok.NEWLINE && last.type != PyTok.DEDENT) add(PyTok.NEWLINE, "");
        }
        while (nInd > 1) {
            nInd--;
            add(PyTok.DEDENT, "");
        }
        add(PyTok.EOF, "");
    }

    private static boolean isStrPrefix(String w) {
        String l = w.toLowerCase();
        return l.equals("r") || l.equals("b") || l.equals("u") || l.equals("f")
            || l.equals("rb") || l.equals("br") || l.equals("fr") || l.equals("rf");
    }

    private static String stripUnderscores(String s) {
        if (s.indexOf('_') < 0) return s;
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '_') sb.append(c);
        }
        return sb.toString();
    }

    private void number() {
        int st = pos;
        char c = src.charAt(pos);
        if (c == '0' && pos + 1 < len) {
            char x = src.charAt(pos + 1);
            int radix = (x == 'x' || x == 'X') ? 16 : (x == 'o' || x == 'O') ? 8
                      : (x == 'b' || x == 'B') ? 2 : 0;
            if (radix != 0) {
                pos += 2;
                int ds = pos;
                while (pos < len && (Character.digit(src.charAt(pos), radix) >= 0 || src.charAt(pos) == '_')) pos++;
                String digits = stripUnderscores(src.substring(ds, pos));
                if (digits.length() == 0) throw new PySyntaxError("invalid number literal", line);
                PyTok t = add(PyTok.INT, src.substring(st, pos));
                try {
                    t.iv = Long.parseLong(digits, radix);
                } catch (NumberFormatException e) {
                    t.bv = BigInt.parse(digits, radix);                 // [3.1.2] big integer literal
                }
                return;
            }
        }
        boolean isFloat = false;
        while (pos < len && (isDigit(src.charAt(pos)) || src.charAt(pos) == '_')) pos++;
        if (pos < len && src.charAt(pos) == '.') {
            isFloat = true;
            pos++;
            while (pos < len && (isDigit(src.charAt(pos)) || src.charAt(pos) == '_')) pos++;
        }
        if (pos < len && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
            int save = pos;
            pos++;
            if (pos < len && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) pos++;
            if (pos < len && isDigit(src.charAt(pos))) {
                isFloat = true;
                while (pos < len && isDigit(src.charAt(pos))) pos++;
            } else {
                pos = save;
            }
        }
        String text = stripUnderscores(src.substring(st, pos));
        if (isFloat) {
            PyTok t = add(PyTok.FLOAT, text);
            try {
                t.dv = Double.parseDouble(text);
            } catch (NumberFormatException e) {
                throw new PySyntaxError("invalid number literal", line);
            }
        } else {
            PyTok t = add(PyTok.INT, text);
            try {
                t.iv = Long.parseLong(text);
            } catch (NumberFormatException e) {
                t.bv = BigInt.parse(text, 10);                          // [3.1.2] big integer literal
            }
        }
    }

    private void stringTok(String prefix) {
        boolean raw = prefix.indexOf('r') >= 0;
        boolean fmt = prefix.indexOf('f') >= 0;
        int startLine = line;
        char q = src.charAt(pos);
        boolean triple = pos + 2 < len && src.charAt(pos + 1) == q && src.charAt(pos + 2) == q;
        pos += triple ? 3 : 1;
        StringBuffer sb = new StringBuffer();
        boolean closed = false;
        while (pos < len) {
            char c = src.charAt(pos);
            if (c == q) {
                if (!triple) { pos++; closed = true; break; }
                if (pos + 2 < len && src.charAt(pos + 1) == q && src.charAt(pos + 2) == q) {
                    pos += 3;
                    closed = true;
                    break;
                }
                sb.append(c);
                pos++;
                continue;
            }
            if (c == '\n') {
                if (!triple) throw new PySyntaxError("EOL while scanning string literal", line);
                line++;
                sb.append(c);
                pos++;
                continue;
            }
            if (c == '\\' && pos + 1 < len) {
                char d = src.charAt(pos + 1);
                sb.append(c).append(d);
                if (d == '\n') line++;
                pos += 2;
                continue;
            }
            sb.append(c);
            pos++;
        }
        if (!closed) throw new PySyntaxError("unterminated string literal", startLine);
        String text = sb.toString();
        if (!raw && !fmt) text = unescape(text);
        PyTok t = new PyTok(fmt ? PyTok.FSTR : PyTok.STR, text, startLine);
        t.iv = raw ? 1 : 0;
        toks.addElement(t);
    }

    /** [3.1.1] A string delimited by curly quotes: closes on any curly or straight double/single quote. */
    private void smartString() {
        int startLine = line;
        pos++;
        StringBuffer sb = new StringBuffer();
        while (pos < len) {
            char c = src.charAt(pos);
            if (isSmartQuote(c) || c == '"') { pos++; PyTok t = new PyTok(PyTok.STR, unescape(sb.toString()), startLine); toks.addElement(t); return; }
            if (c == '\n') throw new PySyntaxError("EOL while scanning string literal (curly quotes)", line);
            if (c == '\\' && pos + 1 < len) { sb.append(c).append(src.charAt(pos + 1)); pos += 2; continue; }
            sb.append(c);
            pos++;
        }
        throw new PySyntaxError("unterminated string literal", startLine);
    }

    /**
     * [3.1.1] Copy of the source without comments (string aware); line numbers are kept.
     * Used by the .p2c packager.
     */
    static String stripComments(String s) {
        String src = normalize(s);
        StringBuffer out = new StringBuffer(src.length());
        int n = src.length();
        int i = 0;
        while (i < n) {
            char c = src.charAt(i);
            if (c == '#') {
                while (i < n && src.charAt(i) != '\n') i++;
                while (out.length() > 0 && out.charAt(out.length() - 1) == ' ') out.setLength(out.length() - 1);
                continue;
            }
            if (c == '"' || c == '\'') {
                boolean triple = i + 2 < n && src.charAt(i + 1) == c && src.charAt(i + 2) == c;
                int qlen = triple ? 3 : 1;
                out.append(src.substring(i, i + qlen));
                i += qlen;
                while (i < n) {
                    char d = src.charAt(i);
                    if (d == '\\' && i + 1 < n) { out.append(d).append(src.charAt(i + 1)); i += 2; continue; }
                    if (d == c && (!triple || (i + 2 < n && src.charAt(i + 1) == c && src.charAt(i + 2) == c))) {
                        out.append(src.substring(i, i + qlen));
                        i += qlen;
                        break;
                    }
                    if (d == '\n' && !triple) break;
                    out.append(d);
                    i++;
                }
                continue;
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    /** Process backslash escapes of a (non-raw) string body. */
    static String unescape(String s) {
        if (s.indexOf('\\') < 0) return s;
        StringBuffer sb = new StringBuffer(s.length());
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= n) { sb.append(c); i++; continue; }
            char d = s.charAt(i + 1);
            i += 2;
            switch (d) {
                case 'n':  sb.append('\n'); break;
                case 't':  sb.append('\t'); break;
                case 'r':  sb.append('\r'); break;
                case '0':  sb.append('\0'); break;
                case 'a':  sb.append((char) 7); break;
                case 'b':  sb.append('\b'); break;
                case 'f':  sb.append('\f'); break;
                case 'v':  sb.append((char) 11); break;
                case '\\': sb.append('\\'); break;
                case '\'': sb.append('\''); break;
                case '"':  sb.append('"'); break;
                case '\n': break;                       // line continuation
                case 'x':
                case 'u': {
                    int cnt = (d == 'x') ? 2 : 4;
                    int v = 0;
                    int k = 0;
                    while (k < cnt && i < n && Character.digit(s.charAt(i), 16) >= 0) {
                        v = v * 16 + Character.digit(s.charAt(i), 16);
                        i++;
                        k++;
                    }
                    sb.append((char) v);
                    break;
                }
                default:
                    sb.append('\\').append(d);
            }
        }
        return sb.toString();
    }

    private void operator() {
        char c = src.charAt(pos);
        if (pos + 3 <= len) {
            String three = src.substring(pos, pos + 3);
            for (int i = 0; i < OPS3.length; i++) {
                if (three.equals(OPS3[i])) {
                    add(PyTok.OP, three);
                    pos += 3;
                    return;
                }
            }
        }
        if (pos + 2 <= len) {
            String two = src.substring(pos, pos + 2);
            for (int i = 0; i < OPS2.length; i++) {
                if (two.equals(OPS2[i])) {
                    add(PyTok.OP, two.equals("<>") ? "!=" : two);      // [3.1.1] Python 2 '<>' 
                    pos += 2;
                    return;
                }
            }
        }
        if (OPS1.indexOf(c) >= 0) {
            if (c == '(' || c == '[' || c == '{') depth++;
            else if ((c == ')' || c == ']' || c == '}') && depth > 0) depth--;
            add(PyTok.OP, String.valueOf(c));
            pos++;
            return;
        }
        throw new PySyntaxError("invalid character '" + c + "'", line);
    }
}
