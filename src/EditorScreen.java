import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;

/**
 * Code editor drawn on a Canvas: line numbers, a cursor line, and syntax
 * highlighting (keywords yellow, built-ins light blue, strings pale yellow,
 * numbers blue, comments grey).
 *
 * Press 5 (or tap the code) to open the phone's native text box with the whole
 * program; OK brings the edited text back. Everything else (move, scroll,
 * indent, comment, find, snippets ...) works on the cursor line.
 */
public class EditorScreen extends PyScreen {

    private static final int MAX_CHARS = 60000;
    private static final int MAX_UNDO = 10;
    private static final int T_TEXT = 0, T_KW = 1, T_BUILTIN = 2, T_STR = 3, T_NUM = 4, T_COMMENT = 5, T_OP = 6;
    private static final int[] COLORS = {
        Theme.C_TEXT, Theme.C_KEYWORD, Theme.C_BUILTIN, Theme.C_STRING, Theme.C_NUMBER, Theme.C_COMMENT, Theme.C_OP
    };
    private static final Hashtable KEYWORDS = new Hashtable();
    private static final Hashtable BUILTINS = new Hashtable();
    static {
        String[] kw = { "and", "as", "assert", "break", "class", "continue", "def", "del", "elif", "else", "except",
            "finally", "for", "from", "global", "if", "import", "in", "is", "lambda", "nonlocal", "not", "or",
            "pass", "raise", "return", "try", "while", "with", "yield", "True", "False", "None" };
        for (int i = 0; i < kw.length; i++) KEYWORDS.put(kw[i], kw[i]);
        String[] bi = { "print", "input", "len", "range", "abs", "min", "max", "sum", "round", "pow", "divmod",
            "sorted", "reversed", "enumerate", "zip", "map", "filter", "all", "any", "chr", "ord", "hex", "bin",
            "oct", "repr", "isinstance", "issubclass", "hasattr", "getattr", "setattr", "callable", "id", "hash",
            "iter", "next", "vars", "dir", "format", "int", "float", "str", "bool", "list", "tuple", "dict", "set",
            "frozenset", "type", "self", "super", "open", "Canvas", "GameCanvas", "Exception", "ValueError",
            "TypeError", "IOError", "KeyError", "IndexError" };
        for (int i = 0; i < bi.length; i++) BUILTINS.put(bi[i], bi[i]);
    }

    private final Vector lines = new Vector();
    private int cy = 0, cx = 0;                    // cursor line / column
    private int oy = 0, ox = 0;                    // first visible line / column
    private int startOy, startOx;
    private String fileName;                       // null until saved
    private final String suggestedName;
    private String savedCode;
    private final Vector undo = new Vector();
    private byte[] startState = new byte[2];       // per line: 0 normal, 1 inside ''', 2 inside """
    private boolean statesDirty = true;
    private int cw = 6, lh = 12;

    // scanner output (one line)
    private int[] segS = new int[64], segE = new int[64], segT = new int[64];
    private int segN = 0;

    public EditorScreen(PythonIDE ide, String fileName, String suggestedName, String code) {
        super(ide, "script");
        this.fileName = fileName;
        this.suggestedName = suggestedName;
        setLines(code);
        savedCode = getCode();
        softL = "Run";
        softR = "Menu";
        softC = "5 Edit";
    }

    // ---- accessors used by the IDE ---------------------------------------------------

    public Displayable getScreen() { return this; }

    public String getCode() {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append((String) lines.elementAt(i));
        }
        return sb.toString();
    }

    public boolean isModified() { return !getCode().equals(savedCode); }

    public void markSaved() { savedCode = getCode(); }

    public String getFileName() { return fileName; }

    public String getSuggestedName() {
        return fileName != null ? fileName : (suggestedName != null ? suggestedName : "script.py");
    }

    public void setFileName(String name) { fileName = name; }

    private void setLines(String code) {
        lines.removeAllElements();
        int st = 0;
        for (int i = 0; i <= code.length(); i++) {
            if (i == code.length() || code.charAt(i) == '\n') {
                String l = code.substring(st, i);
                if (l.endsWith("\r")) l = l.substring(0, l.length() - 1);
                lines.addElement(l);
                st = i + 1;
            }
        }
        if (lines.size() == 0) lines.addElement("");
        statesDirty = true;
        clamp();
    }

    private String line(int i) { return (String) lines.elementAt(i); }

    private void clamp() {
        if (cy >= lines.size()) cy = lines.size() - 1;
        if (cy < 0) cy = 0;
        if (cx > line(cy).length()) cx = line(cy).length();
        if (cx < 0) cx = 0;
    }

    // ---- geometry ------------------------------------------------------------------------

    private void metrics() {
        cw = Theme.MONO.charWidth('M');
        lh = Theme.MONO.getHeight() + 1;
    }

    private int gutterW() {
        int digits = String.valueOf(lines.size()).length();
        return Math.max(2, digits) * cw + 8;
    }

    private int visRows() { return Math.max(1, bodyH / lh); }

    private int visCols() { return Math.max(1, (W - gutterW() - 4) / cw); }

    private void scrollToCursor() {
        metrics();
        if (cy < oy) oy = cy;
        if (cy >= oy + visRows()) oy = cy - visRows() + 1;
        if (cx < ox) ox = cx;
        if (cx >= ox + visCols()) ox = cx - visCols() + 1;
        if (oy < 0) oy = 0;
        if (ox < 0) ox = 0;
    }

    // ---- highlighting ----------------------------------------------------------------------

    private void seg(int a, int b, int t) {
        if (b <= a) return;
        if (segN > 0 && segT[segN - 1] == t && segE[segN - 1] == a) {
            segE[segN - 1] = b;
            return;
        }
        if (segN == segS.length) {
            int n = segN * 2;
            int[] s2 = new int[n];
            int[] e2 = new int[n];
            int[] t2 = new int[n];
            System.arraycopy(segS, 0, s2, 0, segN);
            System.arraycopy(segE, 0, e2, 0, segN);
            System.arraycopy(segT, 0, t2, 0, segN);
            segS = s2;
            segE = e2;
            segT = t2;
        }
        segS[segN] = a;
        segE[segN] = b;
        segT[segN] = t;
        segN++;
    }

    private static boolean alpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c > 127;
    }

    private static boolean digit(char c) { return c >= '0' && c <= '9'; }

    /** Splits one line into coloured segments (segS/segE/segT). Returns the state at its end. */
    private int scan(String s, int state, boolean record) {
        segN = 0;
        int n = s.length();
        int i = 0;
        boolean afterDef = false;
        while (i < n) {
            char c = s.charAt(i);
            if (state != 0) {
                String d = state == 1 ? "'''" : "\"\"\"";
                int e = s.indexOf(d, i);
                if (e < 0) {
                    if (record) seg(i, n, T_STR);
                    return state;
                }
                if (record) seg(i, e + 3, T_STR);
                i = e + 3;
                state = 0;
                continue;
            }
            if (c == '#') {
                if (record) seg(i, n, T_COMMENT);
                return 0;
            }
            if (c == '"' || c == '\'') {
                int st = i;
                if (i + 2 < n && s.charAt(i + 1) == c && s.charAt(i + 2) == c) {
                    String d = c == '"' ? "\"\"\"" : "'''";
                    int e = s.indexOf(d, i + 3);
                    if (e < 0) {
                        if (record) seg(st, n, T_STR);
                        return c == '"' ? 2 : 1;
                    }
                    if (record) seg(st, e + 3, T_STR);
                    i = e + 3;
                    continue;
                }
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    if (d == '\\') {
                        i += 2;
                        continue;
                    }
                    i++;
                    if (d == c) break;
                }
                if (i > n) i = n;
                if (record) seg(st, i, T_STR);
                continue;
            }
            if (digit(c) || (c == '.' && i + 1 < n && digit(s.charAt(i + 1)))) {
                int st = i;
                i++;
                while (i < n && (alpha(s.charAt(i)) || digit(s.charAt(i)) || s.charAt(i) == '.')) i++;
                if (record) seg(st, i, T_NUM);
                continue;
            }
            if (alpha(c)) {
                int st = i;
                while (i < n && (alpha(s.charAt(i)) || digit(s.charAt(i)))) i++;
                if (record) {
                    String w = s.substring(st, i);
                    int t = T_TEXT;
                    if (KEYWORDS.containsKey(w)) {
                        t = T_KW;
                        afterDef = w.equals("def") || w.equals("class");
                    } else if (afterDef) {
                        afterDef = false;
                    } else if (BUILTINS.containsKey(w) || w.startsWith("gfx_") || w.startsWith("file_")
                               || w.startsWith("snd_") || w.startsWith("fs_")) {
                        t = T_BUILTIN;
                    }
                    seg(st, i, t);
                }
                continue;
            }
            if (record) seg(i, i + 1, "()[]{}+-*/%=<>!&|^~:,.;@".indexOf(c) >= 0 ? T_OP : T_TEXT);
            i++;
        }
        return state;
    }

    private void ensureStates() {
        if (!statesDirty && startState.length > lines.size()) return;
        startState = new byte[lines.size() + 1];
        int st = 0;
        for (int i = 0; i < lines.size(); i++) {
            startState[i] = (byte) st;
            st = scan(line(i), st, false);
        }
        startState[lines.size()] = (byte) st;
        statesDirty = false;
    }

    // ---- painting -----------------------------------------------------------------------------

    protected void paintBody(Graphics g) {
        metrics();
        ensureStates();
        title = (fileName != null ? fileName : getSuggestedName() + " (unsaved)");
        info = "Ln " + (cy + 1) + "/" + lines.size();
        int gw = gutterW();
        g.setColor(Theme.CODE_BG);
        g.fillRect(0, bodyY, W, bodyH);
        g.setColor(Theme.CODE_GUTTER);
        g.fillRect(0, bodyY, gw, bodyH);
        g.setFont(Theme.MONO);
        int rows = visRows() + 1;
        for (int r = 0; r < rows; r++) {
            int i = oy + r;
            if (i >= lines.size()) break;
            int y = bodyY + r * lh;
            if (i == cy) {
                g.setColor(Theme.CODE_LINE);
                g.fillRect(gw, y, W - gw, lh);
            }
            g.setColor(i == cy ? Theme.YELLOW : Theme.C_COMMENT);
            g.drawString(String.valueOf(i + 1), gw - 4, y, Graphics.TOP | Graphics.RIGHT);
        }
        g.setClip(gw, bodyY, W - gw, bodyH);
        for (int r = 0; r < rows; r++) {
            int i = oy + r;
            if (i >= lines.size()) break;
            int y = bodyY + r * lh;
            String s = line(i);
            scan(s, startState[i], true);
            for (int k = 0; k < segN; k++) {
                int a = segS[k];
                int b = segE[k];
                if (b <= ox || a >= ox + visCols() + 1) continue;
                int from = Math.max(a, ox);
                int to = Math.min(b, ox + visCols() + 1);
                g.setColor(COLORS[segT[k]]);
                g.drawString(s.substring(from, to), gw + 2 + (from - ox) * cw, y, Graphics.TOP | Graphics.LEFT);
            }
            if (i == cy) {
                int x = gw + 2 + (cx - ox) * cw;
                g.setColor(Theme.YELLOW);
                g.fillRect(x, y, 2, lh);
            }
        }
        g.setClip(0, bodyY, W, bodyH);
    }

    // ---- keys and touch ----------------------------------------------------------------------------

    protected void onUp() {
        if (cy > 0) cy--;
        clamp();
        scrollToCursor();
    }

    protected void onDown() {
        if (cy < lines.size() - 1) cy++;
        clamp();
        scrollToCursor();
    }

    protected void onLeftKey() {
        if (cx > 0) {
            cx--;
        } else if (cy > 0) {
            cy--;
            cx = line(cy).length();
        }
        scrollToCursor();
    }

    protected void onRightKey() {
        if (cx < line(cy).length()) {
            cx++;
        } else if (cy < lines.size() - 1) {
            cy++;
            cx = 0;
        }
        scrollToCursor();
    }

    protected void onSelect() { openNative(); }

    protected void onSoftL() { ide.run(this); }

    protected void onSoftR() { showOptions(); }

    protected void onKey(int k) {
        if (k == KEY_POUND) {
            ide.run(this);
        } else if (k == KEY_STAR) {
            showOptions();
        } else if (k == KEY_NUM1) {
            cy = Math.max(0, cy - visRows());
            clamp();
            scrollToCursor();
        } else if (k == KEY_NUM7) {
            cy = Math.min(lines.size() - 1, cy + visRows());
            clamp();
            scrollToCursor();
        } else if (k == KEY_NUM3) {
            cx = line(cy).length();
            scrollToCursor();
        } else if (k == KEY_NUM9) {
            cx = 0;
            scrollToCursor();
        }
    }

    protected void onPointer(int phase, int x, int y) {
        metrics();
        if (phase == 0) {
            startOy = oy;
            startOx = ox;
        } else if (phase == 1) {
            oy = Math.max(0, Math.min(Math.max(0, lines.size() - 1), startOy - (y - downY) / lh));
            ox = Math.max(0, startOx - (x - downX) / cw);
        } else if (!dragged) {
            int i = oy + (y - bodyY) / lh;
            if (i >= 0 && i < lines.size()) {
                cy = i;
                cx = Math.max(0, Math.min(line(i).length(), ox + (x - gutterW() - 2) / cw));
            }
            openNative();
        }
    }

    // ---- native text box ---------------------------------------------------------------------------------

    private void openNative() {
        String code = getCode();
        TextBox tb;
        try {
            tb = new TextBox("Edit code", "", MAX_CHARS, TextField.ANY | TextField.NON_PREDICTIVE);
        } catch (IllegalArgumentException e) {
            tb = new TextBox("Edit code", "", 5000, TextField.ANY | TextField.NON_PREDICTIVE);
        }
        if (code.length() > tb.getMaxSize()) {
            ide.alert("Too long", "This phone's text box holds " + tb.getMaxSize()
                + " characters. Use Menu > Edit this line, or split the script into modules.");
            return;
        }
        int cut = 0;                                    // caret ends near the cursor line
        for (int i = 0; i <= cy && i < lines.size(); i++) cut += line(i).length() + 1;
        cut = Math.min(cut - 1, code.length());
        if (cut < 0) cut = 0;
        tb.setString(code.substring(0, cut));
        if (cut < code.length()) tb.insert(code.substring(cut), cut);
        final TextBox box = tb;
        final Command ok = new Command("Done", Command.OK, 1);
        final Command cancel = new Command("Cancel", Command.BACK, 2);
        box.addCommand(ok);
        box.addCommand(cancel);
        box.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                ide.show(EditorScreen.this);
                if (c == ok) applyCode(box.getString());
            }
        });
        ide.show(box);
    }

    private void editLine() {
        final int target = cy;
        ide.prompt("Line " + (target + 1), line(target), 800, TextField.ANY | TextField.NON_PREDICTIVE, this,
                   new PythonIDE.TextHandler() {
                       public void textEntered(String s) {
                           remember();
                           lines.setElementAt(s.replace('\n', ' '), target);
                           statesDirty = true;
                           clamp();
                           scrollToCursor();
                       }
                   });
    }

    private void applyCode(String s) {
        if (s.equals(getCode())) return;
        remember();
        setLines(s);
        scrollToCursor();
        repaint();
    }

    // ---- editing tools -------------------------------------------------------------------------------------

    private void remember() {
        undo.addElement(getCode());
        if (undo.size() > MAX_UNDO) undo.removeElementAt(0);
    }

    private void undoLast() {
        if (undo.size() == 0) {
            ide.alert("Undo", "Nothing to undo. This reverts the last edits made with the tools and the text box.");
            return;
        }
        String prev = (String) undo.lastElement();
        undo.removeElementAt(undo.size() - 1);
        setLines(prev);
        scrollToCursor();
    }

    private static String spaces(int n) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < n; i++) sb.append(' ');
        return sb.toString();
    }

    private void indentLine() {
        remember();
        int n = ide.getIndent();
        lines.setElementAt(spaces(n) + line(cy), cy);
        cx += n;
        statesDirty = true;
        scrollToCursor();
    }

    private void dedentLine() {
        String s = line(cy);
        int k = 0;
        while (k < ide.getIndent() && k < s.length() && s.charAt(k) == ' ') k++;
        if (k == 0) return;
        remember();
        lines.setElementAt(s.substring(k), cy);
        cx = Math.max(0, cx - k);
        statesDirty = true;
    }

    private void toggleComment() {
        String s = line(cy);
        int i = 0;
        while (i < s.length() && s.charAt(i) == ' ') i++;
        remember();
        if (i < s.length() && s.charAt(i) == '#') {
            int len = (i + 1 < s.length() && s.charAt(i + 1) == ' ') ? 2 : 1;
            lines.setElementAt(s.substring(0, i) + s.substring(i + len), cy);
        } else {
            lines.setElementAt(s.substring(0, i) + "# " + s.substring(i), cy);
        }
        clamp();
        statesDirty = true;
    }

    private void duplicateLine() {
        remember();
        lines.insertElementAt(line(cy), cy + 1);
        cy++;
        statesDirty = true;
        scrollToCursor();
    }

    private void deleteLine() {
        remember();
        if (lines.size() == 1) lines.setElementAt("", 0);
        else lines.removeElementAt(cy);
        clamp();
        statesDirty = true;
        scrollToCursor();
    }

    private void gotoLine() {
        ide.prompt("Go to line (1-" + lines.size() + ")", String.valueOf(cy + 1), 6, TextField.NUMERIC, this,
                   new PythonIDE.TextHandler() {
                       public void textEntered(String s) {
                           try {
                               cy = Integer.parseInt(s.trim()) - 1;
                           } catch (NumberFormatException e) {
                               return;
                           }
                           clamp();
                           scrollToCursor();
                       }
                   });
    }

    private void insertSnippet(int i) {
        String code = Library.SNIPPET_CODE[i];
        remember();
        if (i == 0) {                                   // the "Tab" entry
            String s = line(cy);
            int n = ide.getIndent();
            lines.setElementAt(s.substring(0, cx) + spaces(n) + s.substring(cx), cy);
            cx += n;
        } else if (code.indexOf('\n') < 0 || code.indexOf('\n') == code.length() - 1) {
            String one = code.endsWith("\n") ? code.substring(0, code.length() - 1) : code;
            String s = line(cy);
            lines.setElementAt(s.substring(0, cx) + one + s.substring(cx), cy);
            cx += one.length();
        } else {
            Vector add = new Vector();
            int st = 0;
            for (int k = 0; k < code.length(); k++) {
                if (code.charAt(k) == '\n') {
                    add.addElement(code.substring(st, k));
                    st = k + 1;
                }
            }
            if (st < code.length()) add.addElement(code.substring(st));
            int at = cy + 1;
            if (line(cy).trim().length() == 0) {
                lines.removeElementAt(cy);
                at = cy;
            }
            for (int k = 0; k < add.size(); k++) lines.insertElementAt(add.elementAt(k), at + k);
            cy = at;
            cx = 0;
        }
        statesDirty = true;
        clamp();
        scrollToCursor();
    }

    private void checkSyntax() {
        String code = getCode();
        try {
            PyParser.parse(code);
            ide.alert("Syntax", "No syntax errors found.");
        } catch (PySyntaxError e) {
            if (e.line >= 1 && e.line <= lines.size()) {
                cy = e.line - 1;
                cx = 0;
                scrollToCursor();
            }
            String text = "SyntaxError: " + e.getMessage() + "\nLine " + e.line;
            if (e.line >= 1 && e.line <= lines.size()) text += ":\n" + line(e.line - 1).trim();
            ide.alert("Syntax", text);
        }
    }

    // ---- find / replace ------------------------------------------------------------------------------------------

    private final class FindForm extends PyForm {
        private final int findRow, replRow;

        FindForm() {
            super(EditorScreen.this.ide, "Find / Replace", "Replace all");
            findRow = addText("Find", "", 100, TextField.ANY);
            replRow = addText("Replace with", "", 100, TextField.ANY);
            addButton("Count matches");
        }

        protected void onOk() {
            String what = getText(findRow);
            if (what.length() == 0) {
                ide.alert("Find", "Type the text to find.");
                return;
            }
            String text = getCode();
            StringBuffer out = new StringBuffer();
            int n = 0;
            int i = 0;
            while (true) {
                int j = text.indexOf(what, i);
                if (j < 0) break;
                out.append(text.substring(i, j)).append(getText(replRow));
                i = j + what.length();
                n++;
            }
            out.append(text.substring(i));
            if (n == 0) {
                ide.alert("Replace", "No matches.");
            } else {
                applyCode(out.toString());
                ide.show(EditorScreen.this);
                ide.alert("Replace", n + " replaced.");
            }
        }

        protected void onBack() { ide.show(EditorScreen.this); }

        protected void onButton(int index) {
            String what = getText(findRow);
            if (what.length() == 0) {
                ide.alert("Find", "Type the text to find.");
                return;
            }
            String text = getCode();
            int n = 0;
            int i = 0;
            while ((i = text.indexOf(what, i)) >= 0) {
                n++;
                i += what.length();
            }
            ide.alert("Find", n + " match" + (n == 1 ? "" : "es") + ".");
        }
    }

    private void showFind() {
        ide.show(new FindForm());
    }

    // ---- options menu ------------------------------------------------------------------------------------------------

    private static final String[] OPT_NAMES = {
        "Edit code (5)", "Edit this line", "Run (#)", "Save", "Save As...", "Insert snippet...", "Find / Replace",
        "Check syntax", "Indent line", "Unindent line", "Comment line", "Duplicate line", "Delete line",
        "Go to line", "Undo last edit", "Home menu"
    };
    private static final int[] OPT_ICONS = {
        Theme.I_EDIT, Theme.I_EDIT, Theme.I_PLAY, Theme.I_SAVE, Theme.I_SAVE, Theme.I_CODE, Theme.I_FIND,
        Theme.I_CHECK, Theme.I_ADD, Theme.I_UP, Theme.I_CODE, Theme.I_NEW, Theme.I_TRASH, Theme.I_FILE,
        Theme.I_UNDO, Theme.I_HOME
    };

    private void showOptions() {
        final EditorScreen self = this;
        ide.show(new UiList(ide, "Editor menu", OPT_NAMES, null, OPT_ICONS) {
            protected void onBack() { ide.show(self); }

            protected void onPick(int i) {
                ide.show(self);
                switch (i) {
                    case 0: openNative(); break;
                    case 1: editLine(); break;
                    case 2: ide.run(self); break;
                    case 3: ide.save(self); break;
                    case 4: ide.saveAs(self); break;
                    case 5: showInsertList(); break;
                    case 6: showFind(); break;
                    case 7: checkSyntax(); break;
                    case 8: indentLine(); break;
                    case 9: dedentLine(); break;
                    case 10: toggleComment(); break;
                    case 11: duplicateLine(); break;
                    case 12: deleteLine(); break;
                    case 13: gotoLine(); break;
                    case 14: undoLast(); break;
                    default: ide.showMenu(); break;
                }
            }
        });
    }

    private void showInsertList() {
        final EditorScreen self = this;
        int[] icons = new int[Library.SNIPPET_NAMES.length];
        for (int i = 0; i < icons.length; i++) icons[i] = Theme.I_CODE;
        ide.show(new UiList(ide, "Insert snippet", Library.SNIPPET_NAMES, null, icons) {
            protected void onBack() { ide.show(self); }

            protected void onPick(int i) {
                ide.show(self);
                insertSnippet(i);
            }
        });
    }
}
