import java.util.Hashtable;

/** Number / string formatting: repr(), %-formatting, str.format(), format specs. */
final class PyFmt {

    private PyFmt() { }

    private static String zeros(int n) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < n; i++) sb.append('0');
        return sb.toString();
    }

    private static String fill(char c, int n) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    // ---- float -> text ---------------------------------------------------

    /** repr(float): shortest form, Python-style exponent rules. */
    static String fmtFloat(double d) {
        if (d != d) return "nan";
        if (d == Double.POSITIVE_INFINITY) return "inf";
        if (d == Double.NEGATIVE_INFINITY) return "-inf";
        if (d == 0.0) return (1.0 / d < 0) ? "-0.0" : "0.0";
        String s = Double.toString(d);
        boolean neg = false;
        if (s.charAt(0) == '-') { neg = true; s = s.substring(1); }
        int e = 0;
        int ei = s.indexOf('E');
        if (ei >= 0) {
            e = Integer.parseInt(s.substring(ei + 1));
            s = s.substring(0, ei);
        }
        int dot = s.indexOf('.');
        String ip = dot >= 0 ? s.substring(0, dot) : s;
        String fp = dot >= 0 ? s.substring(dot + 1) : "";
        String digits = ip + fp;
        int pointPos = ip.length() + e;
        int lead = 0;
        while (lead < digits.length() - 1 && digits.charAt(lead) == '0') lead++;
        digits = digits.substring(lead);
        pointPos -= lead;
        int end = digits.length();
        while (end > 1 && digits.charAt(end - 1) == '0') end--;
        digits = digits.substring(0, end);
        int exp10 = pointPos - 1;
        String res;
        if (exp10 < -4 || exp10 >= 16) {
            String m = digits.substring(0, 1) + (digits.length() > 1 ? "." + digits.substring(1) : "");
            int ae = Math.abs(exp10);
            res = m + "e" + (exp10 < 0 ? "-" : "+") + (ae < 10 ? "0" : "") + ae;
        } else if (pointPos <= 0) {
            res = "0." + zeros(-pointPos) + digits;
        } else if (pointPos >= digits.length()) {
            res = digits + zeros(pointPos - digits.length()) + ".0";
        } else {
            res = digits.substring(0, pointPos) + "." + digits.substring(pointPos);
        }
        return neg ? "-" + res : res;
    }

    /** Fixed-point text with prec decimals (round half to even on exact ties). */
    static String fixed(double d, int prec) {
        if (d != d) return "nan";
        if (d == Double.POSITIVE_INFINITY) return "inf";
        if (d == Double.NEGATIVE_INFINITY) return "-inf";
        boolean neg = d < 0 || (d == 0 && 1.0 / d < 0);
        if (neg) d = -d;
        if (prec > 15) prec = 15;
        double scale = 1.0;
        for (int i = 0; i < prec; i++) scale *= 10.0;
        double scaled = d * scale;
        String body;
        if (scaled < 9.0e15) {
            double fl = Math.floor(scaled);
            double diff = scaled - fl;
            long r;
            if (diff > 0.5) r = (long) fl + 1;
            else if (diff < 0.5) r = (long) fl;
            else r = ((long) fl % 2 == 0) ? (long) fl : (long) fl + 1;
            String digits = Long.toString(r);
            while (digits.length() <= prec) digits = "0" + digits;
            if (prec == 0) body = digits;
            else body = digits.substring(0, digits.length() - prec) + "." + digits.substring(digits.length() - prec);
        } else if (d < 9.0e18) {
            body = Long.toString((long) d) + (prec > 0 ? "." + zeros(prec) : "");
        } else {
            body = fmtFloat(d);
        }
        return neg ? "-" + body : body;
    }

    private static String sci(double d, int prec, boolean upper) {
        if (d != d) return "nan";
        if (d == Double.POSITIVE_INFINITY) return "inf";
        if (d == Double.NEGATIVE_INFINITY) return "-inf";
        boolean neg = d < 0;
        if (neg) d = -d;
        int e = 0;
        double m = d;
        if (m != 0) {
            while (m >= 10.0) { m /= 10.0; e++; }
            while (m < 1.0) { m *= 10.0; e--; }
        }
        String ms = fixed(m, prec);
        if (ms.startsWith("10")) {
            e++;
            ms = fixed(m / 10.0, prec);
        }
        int ae = Math.abs(e);
        String r = ms + (upper ? "E" : "e") + (e < 0 ? "-" : "+") + (ae < 10 ? "0" : "") + ae;
        return neg ? "-" + r : r;
    }

    private static String stripFrac(String s) {
        if (s.indexOf('.') < 0) return s;
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '0') end--;
        if (end > 0 && s.charAt(end - 1) == '.') end--;
        return s.substring(0, end);
    }

    private static String general(double d, int prec, boolean upper, boolean alt) {
        if (d != d) return "nan";
        if (d == Double.POSITIVE_INFINITY) return "inf";
        if (d == Double.NEGATIVE_INFINITY) return "-inf";
        if (prec < 0) prec = 6;
        if (prec == 0) prec = 1;
        double a = Math.abs(d);
        int x = 0;
        if (a != 0) {
            double m = a;
            while (m >= 10.0) { m /= 10.0; x++; }
            while (m < 1.0) { m *= 10.0; x--; }
        }
        String r;
        if (x >= -4 && x < prec) {
            r = fixed(d, prec - 1 - x);
            if (!alt) r = stripFrac(r);
        } else {
            String s = sci(d, prec - 1, upper);
            int ei = s.indexOf(upper ? 'E' : 'e');
            String mant = s.substring(0, ei);
            if (!alt) mant = stripFrac(mant);
            r = mant + s.substring(ei);
        }
        return r;
    }

    // ---- quoting -----------------------------------------------------------

    static String quote(String s) {
        char q = '\'';
        if (s.indexOf('\'') >= 0 && s.indexOf('"') < 0) q = '"';
        StringBuffer sb = new StringBuffer(s.length() + 2);
        sb.append(q);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == q || c == '\\') sb.append('\\').append(c);
            else if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else if (c == '\t') sb.append("\\t");
            else if (c < 32) {
                String h = Integer.toString(c, 16);
                sb.append("\\x").append(h.length() < 2 ? "0" : "").append(h);
            } else sb.append(c);
        }
        sb.append(q);
        return sb.toString();
    }

    // ---- format spec mini-language ------------------------------------------

    private static boolean isAlign(char c) { return c == '<' || c == '>' || c == '^' || c == '='; }

    private static String group(String digits, char sep) {
        int n = digits.length();
        if (n <= 3) return digits;
        StringBuffer sb = new StringBuffer();
        int first = n % 3;
        if (first > 0) sb.append(digits.substring(0, first));
        for (int i = first; i < n; i += 3) {
            if (sb.length() > 0) sb.append(sep);
            sb.append(digits.substring(i, i + 3));
        }
        return sb.toString();
    }

    private static String pad(String prefix, String body, char fillc, char align, int width) {
        int len = prefix.length() + body.length();
        if (width <= len) return prefix + body;
        int k = width - len;
        switch (align) {
            case '<': return prefix + body + fill(fillc, k);
            case '^': return fill(fillc, k / 2) + prefix + body + fill(fillc, k - k / 2);
            case '=': return prefix + fill(fillc, k) + body;
            default:  return fill(fillc, k) + prefix + body;
        }
    }

    /** Implements format(value, spec) / f"{value:spec}" / "{:spec}".format(value). */
    static String format(PythonInterpreter in, Object v, String spec) {
        if (spec.length() == 0) return in.str(v);
        int n = spec.length();
        int i = 0;
        char fillc = ' ';
        char align = 0;
        char sign = '-';
        char type = 0;
        boolean zero = false;
        boolean alt = false;
        char sep = 0;
        int width = -1;
        int prec = -1;
        if (n >= 2 && isAlign(spec.charAt(1))) {
            fillc = spec.charAt(0);
            align = spec.charAt(1);
            i = 2;
        } else if (isAlign(spec.charAt(0))) {
            align = spec.charAt(0);
            i = 1;
        }
        if (i < n && (spec.charAt(i) == '+' || spec.charAt(i) == '-' || spec.charAt(i) == ' ')) sign = spec.charAt(i++);
        if (i < n && spec.charAt(i) == '#') { alt = true; i++; }
        if (i < n && spec.charAt(i) == '0') { zero = true; i++; }
        int st = i;
        while (i < n && spec.charAt(i) >= '0' && spec.charAt(i) <= '9') i++;
        if (i > st) width = Integer.parseInt(spec.substring(st, i));
        if (i < n && (spec.charAt(i) == ',' || spec.charAt(i) == '_')) sep = spec.charAt(i++);
        if (i < n && spec.charAt(i) == '.') {
            i++;
            st = i;
            while (i < n && spec.charAt(i) >= '0' && spec.charAt(i) <= '9') i++;
            if (i == st) throw in.err("ValueError", "Format specifier missing precision");
            prec = Integer.parseInt(spec.substring(st, i));
        }
        if (i < n) type = spec.charAt(i++);
        if (i < n) throw in.err("ValueError", "Invalid format specifier '" + spec + "'");

        boolean isInt = (v instanceof Long) || (v instanceof Boolean) || (v instanceof BigInt);
        boolean isNum = isInt || (v instanceof Double);

        if (!isNum || type == 's') {
            if (type != 0 && type != 's') {
                throw in.err("ValueError", "Unknown format code '" + type + "' for object of type '"
                    + PythonInterpreter.typeName(v) + "'");
            }
            if (!(v instanceof String) && type == 's' ) {
                throw in.err("ValueError", "Unknown format code 's' for object of type '" + PythonInterpreter.typeName(v) + "'");
            }
            String s = in.str(v);
            if (prec >= 0 && prec < s.length()) s = s.substring(0, prec);
            return pad("", s, fillc, align == 0 ? '<' : align, width);
        }

        String prefix = "";
        String body;
        boolean neg;
        if (type == 'c') {
            if (!isInt) throw in.err("ValueError", "Unknown format code 'c' for object of type 'float'");
            return pad("", String.valueOf((char) PythonInterpreter.asLong(v)), fillc, align == 0 ? '<' : align, width);
        }
        if (isInt && (type == 0 || type == 'd' || type == 'n' || type == 'x' || type == 'X' || type == 'o' || type == 'b')) {
            BigInt bx = PythonInterpreter.big(v);
            neg = bx.sign < 0;
            int radix = (type == 'x' || type == 'X') ? 16 : (type == 'o') ? 8 : (type == 'b') ? 2 : 10;
            body = bx.abs().toString(radix);
            if (type == 'X') body = body.toUpperCase();
            if (alt && radix != 10) prefix = (radix == 16) ? (type == 'X' ? "0X" : "0x") : (radix == 8 ? "0o" : "0b");
            if (sep != 0 && radix == 10) body = group(body, sep);
        } else {
            double d = PyOps.num(v);
            if (type == 0) {
                if (prec < 0) { type = 'r'; } else { type = 'g'; }
            }
            neg = d < 0 || (d == 0 && 1.0 / d < 0);
            double ad = neg ? -d : d;
            if (type == 'r') {
                body = fmtFloat(ad);
            } else if (type == 'f' || type == 'F') {
                body = fixed(ad, prec < 0 ? 6 : prec);
            } else if (type == 'e' || type == 'E') {
                body = sci(ad, prec < 0 ? 6 : prec, type == 'E');
            } else if (type == 'g' || type == 'G') {
                body = general(ad, prec, type == 'G', alt);
            } else if (type == '%') {
                body = fixed(ad * 100.0, prec < 0 ? 6 : prec) + "%";
            } else if (type == 'd' || type == 'x' || type == 'X' || type == 'o' || type == 'b' || type == 'n') {
                throw in.err("ValueError", "Unknown format code '" + type + "' for object of type 'float'");
            } else {
                throw in.err("ValueError", "Unknown format code '" + type + "' for object of type 'float'");
            }
            if (sep != 0) {
                int dot = body.indexOf('.');
                int ex = body.indexOf('e');
                if (ex < 0) ex = body.indexOf('E');
                int cut = dot >= 0 ? dot : (ex >= 0 ? ex : body.length());
                if (body.length() > 0 && Character.isDigit(body.charAt(0))) {
                    body = group(body.substring(0, cut), sep) + body.substring(cut);
                }
            }
        }
        String sg = neg ? "-" : (sign == '+' ? "+" : (sign == ' ' ? " " : ""));
        prefix = sg + prefix;
        if (zero && align == 0) {
            fillc = '0';
            align = '=';
        }
        return pad(prefix, body, fillc, align == 0 ? '>' : align, width);
    }

    // ---- "fmt" % args ---------------------------------------------------------

    static String percent(PythonInterpreter in, String f, Object arg) {
        Object[] args;
        PyDict dict = null;
        if (arg instanceof PyTuple) {
            args = ((PyTuple) arg).a;
        } else {
            args = new Object[] { arg };
            if (arg instanceof PyDict) dict = (PyDict) arg;
        }
        StringBuffer sb = new StringBuffer();
        int ai = 0;
        int n = f.length();
        int i = 0;
        while (i < n) {
            char c = f.charAt(i);
            if (c != '%') { sb.append(c); i++; continue; }
            i++;
            if (i >= n) throw in.err("ValueError", "incomplete format");
            Object keyed = null;
            if (f.charAt(i) == '(') {
                int close = f.indexOf(')', i);
                if (close < 0) throw in.err("ValueError", "incomplete format key");
                String key = f.substring(i + 1, close);
                if (dict == null) throw in.err("TypeError", "format requires a mapping");
                keyed = dict.get(key);
                if (keyed == null) throw in.err("KeyError", PyFmt.quote(key));
                i = close + 1;
            }
            boolean left = false, plus = false, space = false, zero = false, hash = false;
            while (i < n) {
                char fl = f.charAt(i);
                if (fl == '-') left = true;
                else if (fl == '+') plus = true;
                else if (fl == ' ') space = true;
                else if (fl == '0') zero = true;
                else if (fl == '#') hash = true;
                else break;
                i++;
            }
            int width = -1;
            if (i < n && f.charAt(i) == '*') {
                if (ai >= args.length) throw in.err("TypeError", "not enough arguments for format string");
                width = (int) PythonInterpreter.asLong(args[ai++]);
                if (width < 0) { left = true; width = -width; }
                i++;
            } else {
                int st = i;
                while (i < n && f.charAt(i) >= '0' && f.charAt(i) <= '9') i++;
                if (i > st) width = Integer.parseInt(f.substring(st, i));
            }
            int prec = -1;
            if (i < n && f.charAt(i) == '.') {
                i++;
                if (i < n && f.charAt(i) == '*') {
                    if (ai >= args.length) throw in.err("TypeError", "not enough arguments for format string");
                    prec = (int) PythonInterpreter.asLong(args[ai++]);
                    i++;
                } else {
                    int st = i;
                    while (i < n && f.charAt(i) >= '0' && f.charAt(i) <= '9') i++;
                    prec = (i > st) ? Integer.parseInt(f.substring(st, i)) : 0;
                }
            }
            while (i < n && (f.charAt(i) == 'h' || f.charAt(i) == 'l' || f.charAt(i) == 'L')) i++;
            if (i >= n) throw in.err("ValueError", "incomplete format");
            char t = f.charAt(i++);
            if (t == '%') { sb.append('%'); continue; }
            Object val;
            if (keyed != null) {
                val = keyed;
            } else {
                if (ai >= args.length) throw in.err("TypeError", "not enough arguments for format string");
                val = args[ai++];
            }
            StringBuffer spec = new StringBuffer();
            boolean textual = (t == 's' || t == 'r' || t == 'a');
            if (left) spec.append('<');
            else if (textual) spec.append('>');
            if (plus) spec.append('+');
            else if (space) spec.append(' ');
            if (hash) spec.append('#');
            if (zero && !left && !textual) spec.append('0');
            if (width >= 0) spec.append(width);
            if (prec >= 0) spec.append('.').append(prec);
            if (t == 's') {
                sb.append(format(in, in.str(val), spec.toString() + "s"));
            } else if (t == 'r' || t == 'a') {
                sb.append(format(in, in.repr(val), spec.toString() + "s"));
            } else if (t == 'c') {
                String ch = (val instanceof String) ? (String) val : String.valueOf((char) PythonInterpreter.asLong(val));
                sb.append(format(in, ch, (left ? "<" : ">") + (width >= 0 ? String.valueOf(width) : "") + "s"));
            } else if (t == 'd' || t == 'i' || t == 'u') {
                if (!PyOps.isNum(val)) throw in.err("TypeError", "%" + t + " format: a number is required, not " + PythonInterpreter.typeName(val));
                Object iv = (val instanceof Double) ? PythonInterpreter.norm(BigInt.fromDouble(((Double) val).doubleValue() < 0 ? Math.ceil(((Double) val).doubleValue()) : Math.floor(((Double) val).doubleValue()))) : val;
                sb.append(format(in, iv, spec.toString() + "d"));
            } else if (t == 'x' || t == 'X' || t == 'o') {
                if (!(val instanceof Long) && !(val instanceof Boolean) && !(val instanceof BigInt)) {
                    throw in.err("TypeError", "%" + t + " format: an integer is required, not " + PythonInterpreter.typeName(val));
                }
                sb.append(format(in, val, spec.toString() + t));
            } else if (t == 'e' || t == 'E' || t == 'f' || t == 'F' || t == 'g' || t == 'G') {
                if (!PyOps.isNum(val)) throw in.err("TypeError", "must be real number, not " + PythonInterpreter.typeName(val));
                sb.append(format(in, new Double(PyOps.num(val)), spec.toString() + t));
            } else {
                throw in.err("ValueError", "unsupported format character '" + t + "'");
            }
        }
        if (dict == null && ai < args.length) {
            throw in.err("TypeError", "not all arguments converted during string formatting");
        }
        return sb.toString();
    }

    // ---- "...{}...".format(...) ---------------------------------------------------

    static String strFormat(PythonInterpreter in, String f, Object[] args, Hashtable kw) {
        StringBuffer sb = new StringBuffer();
        int n = f.length();
        int auto = 0;
        int i = 0;
        while (i < n) {
            char c = f.charAt(i);
            if (c == '{') {
                if (i + 1 < n && f.charAt(i + 1) == '{') { sb.append('{'); i += 2; continue; }
                int j = i + 1;
                int d = 0;
                while (j < n) {
                    char x = f.charAt(j);
                    if (x == '{') d++;
                    else if (x == '}') { if (d == 0) break; d--; }
                    j++;
                }
                if (j >= n) throw in.err("ValueError", "Single '{' encountered in format string");
                String field = f.substring(i + 1, j);
                i = j + 1;
                String spec = "";
                String conv = null;
                int colon = -1;
                int bracket = 0;
                for (int k = 0; k < field.length(); k++) {
                    char x = field.charAt(k);
                    if (x == '[') bracket++;
                    else if (x == ']') bracket--;
                    else if (x == ':' && bracket == 0) { colon = k; break; }
                }
                if (colon >= 0) {
                    spec = field.substring(colon + 1);
                    field = field.substring(0, colon);
                }
                int bang = field.indexOf('!');
                if (bang >= 0) {
                    conv = field.substring(bang + 1);
                    field = field.substring(0, bang);
                }
                if (spec.indexOf('{') >= 0) spec = strFormat(in, spec, args, kw);
                // field name: first part, then .attr / [key] accessors
                int p = 0;
                while (p < field.length() && field.charAt(p) != '.' && field.charAt(p) != '[') p++;
                String first = field.substring(0, p);
                Object val;
                if (first.length() == 0) {
                    if (auto >= args.length) throw in.err("IndexError", "Replacement index " + auto + " out of range for positional args tuple");
                    val = args[auto++];
                } else if (first.charAt(0) >= '0' && first.charAt(0) <= '9') {
                    int idx = Integer.parseInt(first);
                    if (idx >= args.length) throw in.err("IndexError", "Replacement index " + idx + " out of range for positional args tuple");
                    val = args[idx];
                } else {
                    val = (kw == null) ? null : kw.get(first);
                    if (val == null) throw in.err("KeyError", PyFmt.quote(first));
                }
                while (p < field.length()) {
                    char x = field.charAt(p);
                    if (x == '.') {
                        int q = p + 1;
                        while (q < field.length() && field.charAt(q) != '.' && field.charAt(q) != '[') q++;
                        val = in.getAttr(val, field.substring(p + 1, q));
                        p = q;
                    } else if (x == '[') {
                        int q = field.indexOf(']', p);
                        if (q < 0) throw in.err("ValueError", "Missing ']' in format string");
                        String key = field.substring(p + 1, q);
                        boolean digits = key.length() > 0;
                        for (int k = 0; k < key.length(); k++) if (key.charAt(k) < '0' || key.charAt(k) > '9') digits = false;
                        val = in.getIndex(val, digits ? (Object) PythonInterpreter.mkInt(Long.parseLong(key)) : (Object) key);
                        p = q + 1;
                    } else {
                        throw in.err("ValueError", "Invalid format field name");
                    }
                }
                if (conv != null) {
                    if (conv.equals("r") || conv.equals("a")) val = in.repr(val);
                    else if (conv.equals("s")) val = in.str(val);
                    else throw in.err("ValueError", "Unknown conversion specifier " + conv);
                }
                sb.append(format(in, val, spec));
                continue;
            }
            if (c == '}') {
                if (i + 1 < n && f.charAt(i + 1) == '}') { sb.append('}'); i += 2; continue; }
                throw in.err("ValueError", "Single '}' encountered in format string");
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }
}
