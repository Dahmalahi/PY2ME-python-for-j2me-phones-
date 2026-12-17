import java.util.Vector;

/**
 * [3.1.1] PY2ME Blocks: "Code with blocks", a block language for people who do not type code.
 *
 * A program is a list of lines "op|arg1|arg2..." (one block per line). Container blocks
 * (repeat, forever, if, while, define...) open a body that is closed by an "end" block;
 * "else" switches an "if" to its other branch. The same format and the same blocks are
 * used by the website's block builder (blocks.php), so programs move between phone and web.
 *
 * Text arguments: in "say" and "ask", {name} inserts a variable (becomes an f-string).
 * Number / condition arguments are Python expressions: 10, score + 1, x > 5, key("left").
 */
final class Blocks {
    private Blocks() { }

    static final String HEADER = "#P2B 1";

    // op, menu label, argument prompts ('$' prefix = text argument, else expression), container?
    static final String[][] DEFS = {
        { "say",      "say TEXT",                 "$Text (use {var} for variables)" },
        { "ask",      "ask TEXT and store in VAR", "$Question", "Variable name" },
        { "set",      "set VAR to VALUE",         "Variable name", "Value (number, \"text\", x + 1)" },
        { "change",   "change VAR by N",          "Variable name", "By how much" },
        { "random",   "set VAR to random A..B",   "Variable name", "From", "To" },
        { "wait",     "wait N seconds",           "Seconds" },
        { "repeat",   "repeat N times  [",        "How many times" },
        { "forever",  "forever  [" },
        { "if",       "if CONDITION  [",          "Condition (x > 5, answer == \"yes\")" },
        { "else",     "] else [" },
        { "while",    "repeat while CONDITION  [", "Condition" },
        { "until",    "repeat until CONDITION  [", "Condition" },
        { "foreach",  "for each ITEM in LIST  [", "Item variable", "List (e.g. [1, 2, 3] or range(10))" },
        { "end",      "]  end of block" },
        { "stop",     "stop this loop" },
        { "define",   "define FUNCTION  [",       "Function name" },
        { "call",     "run FUNCTION",             "Function name" },
        { "list",     "make list VAR empty",      "List name" },
        { "add",      "add VALUE to list VAR",    "Value", "List name" },
        { "clear",    "game: clear screen COLOR", "Colour (0x000000 black, 0xFFFFFF white)" },
        { "color",    "game: pen colour COLOR",   "Colour (0xFF0000 = red)" },
        { "rect",     "game: draw box X Y W H",   "x", "y", "width", "height" },
        { "circle",   "game: draw circle X Y R",  "x", "y", "radius" },
        { "text",     "game: write TEXT at X Y",  "$Text (use {var})", "x", "y" },
        { "show",     "game: show frame" },
        { "python",   "python: any line",         "Python code" },
        { "comment",  "note (comment)",           "$Note" },
    };

    /** Palette categories for the block menu: name, then the block ops in it. */
    static final String[][] CATS = {
        { "Talk & ask", "say", "ask" },
        { "Variables & lists", "set", "change", "random", "list", "add" },
        { "Control", "repeat", "forever", "if", "else", "while", "until", "foreach", "stop", "wait", "end" },
        { "Functions", "define", "call" },
        { "Game screen (2D)", "clear", "color", "rect", "circle", "text", "show" },
        { "Advanced", "python", "comment" },
    };

    static boolean isContainer(String op) {
        return op.equals("repeat") || op.equals("forever") || op.equals("if") || op.equals("while")
            || op.equals("until") || op.equals("foreach") || op.equals("define");
    }

    static String[] def(String op) {
        for (int i = 0; i < DEFS.length; i++) if (DEFS[i][0].equals(op)) return DEFS[i];
        return null;
    }

    static String[] menuLabels() {
        String[] a = new String[DEFS.length];
        for (int i = 0; i < a.length; i++) a[i] = DEFS[i][1];
        return a;
    }

    // ------------------------------------------------------------------ line form

    static String[] split(String line) {
        Vector v = new Vector();
        int st = 0;
        for (int i = 0; i <= line.length(); i++) {
            if (i == line.length() || line.charAt(i) == '|') {
                v.addElement(line.substring(st, i).replace('\u00A6', '|'));
                st = i + 1;
            }
        }
        String[] a = new String[v.size()];
        v.copyInto(a);
        return a;
    }

    static String join(String[] parts) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append('|');
            sb.append(parts[i].replace('|', '\u00A6').replace('\n', ' '));
        }
        return sb.toString();
    }

    static String arg(String[] p, int i) { return i < p.length ? p[i].trim() : ""; }

    /** Readable label of one block line, e.g. "repeat 10 times [". */
    static String label(String line) {
        String[] p = split(line);
        String op = p[0];
        if (op.equals("say")) return "say \"" + arg(p, 1) + "\"";
        if (op.equals("ask")) return "ask \"" + arg(p, 1) + "\" -> " + arg(p, 2);
        if (op.equals("set")) return "set " + arg(p, 1) + " = " + arg(p, 2);
        if (op.equals("change")) return "change " + arg(p, 1) + " by " + arg(p, 2);
        if (op.equals("random")) return arg(p, 1) + " = random " + arg(p, 2) + ".." + arg(p, 3);
        if (op.equals("wait")) return "wait " + arg(p, 1) + " s";
        if (op.equals("repeat")) return "repeat " + arg(p, 1) + " times [";
        if (op.equals("forever")) return "forever [";
        if (op.equals("if")) return "if " + arg(p, 1) + " [";
        if (op.equals("else")) return "] else [";
        if (op.equals("while")) return "while " + arg(p, 1) + " [";
        if (op.equals("until")) return "until " + arg(p, 1) + " [";
        if (op.equals("foreach")) return "for " + arg(p, 1) + " in " + arg(p, 2) + " [";
        if (op.equals("end")) return "]";
        if (op.equals("stop")) return "stop loop";
        if (op.equals("define")) return "define " + arg(p, 1) + " [";
        if (op.equals("call")) return "run " + arg(p, 1);
        if (op.equals("list")) return "list " + arg(p, 1) + " = []";
        if (op.equals("add")) return "add " + arg(p, 1) + " to " + arg(p, 2);
        if (op.equals("clear")) return "clear screen " + arg(p, 1);
        if (op.equals("color")) return "pen colour " + arg(p, 1);
        if (op.equals("rect")) return "box " + arg(p, 1) + "," + arg(p, 2) + " " + arg(p, 3) + "x" + arg(p, 4);
        if (op.equals("circle")) return "circle " + arg(p, 1) + "," + arg(p, 2) + " r" + arg(p, 3);
        if (op.equals("text")) return "write \"" + arg(p, 1) + "\" at " + arg(p, 2) + "," + arg(p, 3);
        if (op.equals("show")) return "show frame";
        if (op.equals("python")) return "py: " + arg(p, 1);
        if (op.equals("comment")) return "# " + arg(p, 1);
        return line;
    }

    /** Indent level of every line (for display), same rules as toPython. */
    static int[] levels(Vector lines) {
        int[] lv = new int[lines.size()];
        int d = 0;
        for (int i = 0; i < lines.size(); i++) {
            String op = split((String) lines.elementAt(i))[0];
            if (op.equals("end") || op.equals("else")) d = Math.max(0, d - 1);
            lv[i] = d;
            if (isContainer(op) || op.equals("else")) d++;
        }
        return lv;
    }

    // ------------------------------------------------------------------ Python

    private static String pyText(String s) {
        boolean fmt = s.indexOf('{') >= 0 && s.indexOf('}') > s.indexOf('{');
        StringBuffer sb = new StringBuffer(fmt ? "f\"" : "\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') sb.append('\\');
            sb.append(c);
        }
        return sb.append('"').toString();
    }

    private static String expr(String s, String dflt) {
        s = s.trim();
        return s.length() == 0 ? dflt : s;
    }

    private static String ident(String s) {
        StringBuffer sb = new StringBuffer();
        s = s.trim();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || (i > 0 && c >= '0' && c <= '9') || c > 127) sb.append(c);
            else if (c == ' ') sb.append('_');
        }
        return sb.length() == 0 ? "x" : sb.toString();
    }

    /** Python 3 source for the block program (runs in PY2ME and, without game blocks, on a PC). */
    static String toPython(Vector lines) {
        StringBuffer body = new StringBuffer();
        boolean needTime = false, needRandom = false, game = false;
        int d = 0;
        boolean[] empty = new boolean[64];                 // body still empty at each depth?
        for (int i = 0; i < lines.size(); i++) {
            String[] p = split((String) lines.elementAt(i));
            String op = p[0];
            if (op.equals("end") || op.equals("else")) {
                if (d > 0) {
                    if (empty[d]) pad(body, d).append("pass\n");
                    d--;
                }
                if (op.equals("end")) continue;
                pad(body, d).append("else:\n");
                d++;
                empty[d] = true;
                continue;
            }
            if (d < empty.length) empty[d] = false;
            String code;
            if (op.equals("say")) code = "print(" + pyText(arg(p, 1)) + ")";
            else if (op.equals("ask")) code = ident(arg(p, 2)) + " = input(" + pyText(arg(p, 1) + " ") + ")";
            else if (op.equals("set")) code = ident(arg(p, 1)) + " = " + expr(arg(p, 2), "0");
            else if (op.equals("change")) code = ident(arg(p, 1)) + " += " + expr(arg(p, 2), "1");
            else if (op.equals("random")) { needRandom = true; code = ident(arg(p, 1)) + " = random.randint(" + expr(arg(p, 2), "1") + ", " + expr(arg(p, 3), "10") + ")"; }
            else if (op.equals("wait")) { needTime = true; code = "time.sleep(" + expr(arg(p, 1), "1") + ")"; }
            else if (op.equals("repeat")) code = "for _ in range(int(" + expr(arg(p, 1), "10") + ")):";
            else if (op.equals("forever")) code = "while True:";
            else if (op.equals("if")) code = "if " + expr(arg(p, 1), "True") + ":";
            else if (op.equals("while")) code = "while " + expr(arg(p, 1), "True") + ":";
            else if (op.equals("until")) code = "while not (" + expr(arg(p, 1), "False") + "):";
            else if (op.equals("foreach")) code = "for " + ident(arg(p, 1)) + " in " + expr(arg(p, 2), "[]") + ":";
            else if (op.equals("stop")) code = "break";
            else if (op.equals("define")) code = "def " + ident(arg(p, 1)) + "():";
            else if (op.equals("call")) code = ident(arg(p, 1)) + "()";
            else if (op.equals("list")) code = ident(arg(p, 1)) + " = []";
            else if (op.equals("add")) code = ident(arg(p, 2)) + ".append(" + expr(arg(p, 1), "0") + ")";
            else if (op.equals("clear")) { game = true; code = "gfx_clear(" + expr(arg(p, 1), "0") + ")"; }
            else if (op.equals("color")) { game = true; code = "gfx_color(" + expr(arg(p, 1), "0xFFFFFF") + ")"; }
            else if (op.equals("rect")) { game = true; code = "gfx_rect(" + expr(arg(p, 1), "0") + ", " + expr(arg(p, 2), "0") + ", " + expr(arg(p, 3), "10") + ", " + expr(arg(p, 4), "10") + ")"; }
            else if (op.equals("circle")) { game = true; code = "gfx_circle(" + expr(arg(p, 1), "0") + ", " + expr(arg(p, 2), "0") + ", " + expr(arg(p, 3), "10") + ")"; }
            else if (op.equals("text")) { game = true; code = "gfx_text(" + pyText(arg(p, 1)) + ", " + expr(arg(p, 2), "0") + ", " + expr(arg(p, 3), "0") + ")"; }
            else if (op.equals("show")) { game = true; code = "gfx_repaint()"; }
            else if (op.equals("python")) code = arg(p, 1);
            else if (op.equals("comment")) code = "# " + arg(p, 1);
            else code = "# unknown block: " + op;
            pad(body, d).append(code).append('\n');
            if (isContainer(op) && d + 1 < empty.length) {
                d++;
                empty[d] = true;
            }
        }
        while (d > 0) {                                   // missing "end" blocks are closed here
            if (empty[d]) pad(body, d).append("pass\n");
            d--;
        }
        StringBuffer sb = new StringBuffer("# Made with PY2ME Blocks\n");
        if (needTime) sb.append("import time\n");
        if (needRandom) sb.append("import random\n");
        if (game) sb.append("# uses the PY2ME game screen (gfx_*)\n");
        sb.append('\n').append(body);
        return sb.toString();
    }

    private static StringBuffer pad(StringBuffer sb, int d) {
        for (int i = 0; i < d; i++) sb.append("    ");
        return sb;
    }

    static String toText(Vector lines) {
        StringBuffer sb = new StringBuffer(HEADER).append('\n');
        for (int i = 0; i < lines.size(); i++) sb.append((String) lines.elementAt(i)).append('\n');
        return sb.toString();
    }

    static Vector fromText(String t) {
        Vector v = new Vector();
        int st = 0;
        for (int i = 0; i <= t.length(); i++) {
            if (i == t.length() || t.charAt(i) == '\n') {
                String l = t.substring(st, i).trim();
                st = i + 1;
                if (l.length() == 0 || l.startsWith("#P2B")) continue;
                if (def(split(l)[0]) != null) v.addElement(l);
            }
        }
        return v;
    }
}
