import java.util.Vector;
import javax.microedition.lcdui.TextField;

/**
 * [3.1.1] "Code with blocks" editor (no typing of code needed).
 * Rows: the program's blocks, indented, then actions. Open a block = edit / move / delete;
 * * deletes the selected block; # runs the program.
 */
final class BlockEditor extends UiList {

    private static final String[] ACTIONS = { "+ Add block", "Run", "See the Python code", "Save blocks (.p2b)",
        "Open blocks (.p2b)", "Pack as app (.p2c)", "New (empty)" };

    private final Vector prog = new Vector();
    private String fileName = "blocks.p2b";

    BlockEditor(PythonIDE ide) {
        super(ide, "Code with blocks", new String[0], null, null);
        softC = "# Run";
        prog.addElement("say|Hello! What is your name?");
        prog.addElement("ask|Your name?|name");
        prog.addElement("repeat|3");
        prog.addElement("say|Hi {name}!");
        prog.addElement("end");
        refresh();
    }

    private void refresh() {
        int[] lv = Blocks.levels(prog);
        int n = prog.size();
        String[] t = new String[n + ACTIONS.length];
        int[] ic = new int[t.length];
        for (int i = 0; i < n; i++) {
            StringBuffer sb = new StringBuffer();
            for (int k = 0; k < lv[i]; k++) sb.append(". ");
            sb.append(Blocks.label((String) prog.elementAt(i)));
            t[i] = sb.toString();
            ic[i] = Theme.I_BLOCKS;
        }
        int[] aic = { Theme.I_ADD, Theme.I_PLAY, Theme.I_CODE, Theme.I_SAVE, Theme.I_OPEN, Theme.I_PACKAGE, Theme.I_NEW };
        for (int i = 0; i < ACTIONS.length; i++) {
            t[n + i] = ACTIONS[i];
            ic[n + i] = aic[i];
        }
        int keep = sel;
        setItems(t, null, ic);
        sel = Math.min(keep, t.length - 1);
        repaint();
    }

    protected void onKey(int k) {
        if (k == KEY_POUND) run();
        else if (k == KEY_STAR && sel < prog.size()) {
            prog.removeElementAt(sel);
            refresh();
        }
    }

    protected void onPick(int i) {
        int n = prog.size();
        if (i < n) { blockMenu(i); return; }
        switch (i - n) {
            case 0: addMenu(n); break;
            case 1: run(); break;
            case 2: preview(); break;
            case 3: save(); break;
            case 4: open(); break;
            case 5: packBlocks(); break;
            default: prog.removeAllElements(); refresh(); break;
        }
    }

    /** Shows the generated Python (read-only); "Edit" copies it into the editor. */
    private void preview() {
        final String code = Blocks.toPython(prog);
        final String name = fileName.endsWith(".p2b") ? fileName.substring(0, fileName.length() - 4) + ".py" : "blocks.py";
        final BlockEditor self = this;
        ide.show(new PyText(ide, "Python code", code, "Edit", new Runnable() {
            public void run() { ide.openGeneratedCode(name, code); }
        }, "Back", new Runnable() {
            public void run() { ide.show(self); }
        }));
    }

    private void run() {
        ide.runCode(Blocks.toPython(prog));
    }

    private void blockMenu(final int idx) {
        final String[] items = { "Edit", "Insert block after", "Insert block before", "Move up", "Move down", "Delete" };
        final BlockEditor self = this;
        ide.show(new UiList(ide, Blocks.label((String) prog.elementAt(idx)), items, null, null) {
            protected void onBack() { ide.show(self); }

            protected void onPick(int i) {
                if (i == 0) editArgs(idx, Blocks.split((String) prog.elementAt(idx))[0], false);
                else if (i == 1) addMenu(idx + 1);
                else if (i == 2) addMenu(idx);
                else if (i == 3 && idx > 0) { swap(idx, idx - 1); self.sel = idx - 1; back(); }
                else if (i == 4 && idx < prog.size() - 1) { swap(idx, idx + 1); self.sel = idx + 1; back(); }
                else if (i == 5) { prog.removeElementAt(idx); back(); }
                else back();
            }
        });
    }

    private void back() {
        refresh();
        ide.show(this);
    }

    private void swap(int a, int b) {
        Object t = prog.elementAt(a);
        prog.setElementAt(prog.elementAt(b), a);
        prog.setElementAt(t, b);
    }

    /** Step 1: pick a category (Talk, Variables, Control...), step 2: pick the block. */
    private void addMenu(final int at) {
        final BlockEditor self = this;
        final String[] cats = new String[Blocks.CATS.length];
        for (int i = 0; i < cats.length; i++) cats[i] = Blocks.CATS[i][0];
        ide.show(new UiList(ide, "Add block: choose a kind", cats, null, null) {
            protected void onBack() { ide.show(self); }

            protected void onPick(int c) { blockMenuFor(at, c); }
        });
    }

    private void blockMenuFor(final int at, int cat) {
        final BlockEditor self = this;
        final String[] ops = new String[Blocks.CATS[cat].length - 1];
        final String[] labels = new String[ops.length];
        for (int i = 0; i < ops.length; i++) {
            ops[i] = Blocks.CATS[cat][i + 1];
            labels[i] = Blocks.def(ops[i])[1];
        }
        final BlockEditor ed = this;
        ide.show(new UiList(ide, Blocks.CATS[cat][0], labels, null, null) {
            protected void onBack() { ed.addMenu(at); }

            protected void onPick(int i) {
                String op = ops[i];
                if (Blocks.def(op).length <= 2) {
                    prog.insertElementAt(op, at);
                    if (Blocks.isContainer(op)) prog.insertElementAt("end", at + 1);
                    self.sel = at;
                    back();
                } else {
                    editArgs(at, op, true);
                }
            }
        });
    }

    /** Form with one text row per argument of the block. */
    private void editArgs(final int at, final String op, final boolean insert) {
        final String[] d = Blocks.def(op);
        final String[] cur = insert ? new String[] { op } : Blocks.split((String) prog.elementAt(at));
        final BlockEditor self = this;
        ide.show(new PyForm(ide, Blocks.label(insert ? op : (String) prog.elementAt(at)), "OK") {
            private final int[] rows = new int[d.length - 2];
            {
                for (int k = 2; k < d.length; k++) {
                    String lab = d[k].startsWith("$") ? d[k].substring(1) : d[k];
                    rows[k - 2] = addText(lab, Blocks.arg(cur, k - 1), 200, TextField.ANY);
                }
            }

            protected void onOk() {
                String[] parts = new String[d.length - 1];
                parts[0] = op;
                for (int k = 0; k < rows.length; k++) parts[k + 1] = getText(rows[k]);
                String line = Blocks.join(parts);
                if (insert) {
                    prog.insertElementAt(line, at);
                    if (Blocks.isContainer(op)) prog.insertElementAt("end", at + 1);
                } else {
                    prog.setElementAt(line, at);
                }
                self.sel = at;
                back();
            }

            protected void onBack() { ide.show(self); }
        });
    }

    /** [3.1.1] Saves the blocks (.p2b) and opens the packager on that file: blocks -> Python -> .p2c. */
    private void packBlocks() {
        String r = ide.getFileManager().writeFile(fileName, Blocks.toText(prog));
        if (r != null && r.startsWith("Error")) {
            ide.alert("Code with blocks", r);
            return;
        }
        ide.packFile(fileName);
    }

    private void save() {
        final BlockEditor self = this;
        ide.prompt("Save blocks as", fileName, 120, TextField.ANY, this, new PythonIDE.TextHandler() {
            public void textEntered(String s) {
                String n = s.trim();
                if (n.length() == 0) return;
                if (n.indexOf('.') < 0) n = n + ".p2b";
                fileName = n;
                String r = ide.getFileManager().writeFile(n, Blocks.toText(prog));
                ide.alert("Code with blocks", r);
            }
        });
    }

    private void open() {
        ide.prompt("Open blocks file", fileName, 120, TextField.ANY, this, new PythonIDE.TextHandler() {
            public void textEntered(String s) {
                String t = ide.getFileManager().readFile(s.trim());
                if (t == null) { ide.alert("Code with blocks", "Could not read " + s); return; }
                Vector v = Blocks.fromText(t);
                prog.removeAllElements();
                for (int i = 0; i < v.size(); i++) prog.addElement(v.elementAt(i));
                fileName = s.trim();
                refresh();
            }
        });
    }
}
