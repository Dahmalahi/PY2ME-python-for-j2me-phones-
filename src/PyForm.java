import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.TextField;

/**
 * Settings-style page: rows of text fields (open the phone's native text box),
 * choices (left / right or 5 to change), read-only notes and buttons.
 */
abstract class PyForm extends PyScreen {

    static final int TEXT = 0, CHOICE = 1, INFO = 2, BUTTON = 3;

    private final Vector rows = new Vector();          // Object[] { kind, label, value, options, index, max, constraints }
    private int sel = 0;
    private int top = 0;
    private int startTop;

    PyForm(PythonIDE ide, String title, String okLabel) {
        super(ide, title);
        softL = okLabel;
        softR = "Back";
    }

    protected abstract void onOk();

    protected void onBack() { ide.showMenu(); }

    protected void onButton(int index) { }

    int addText(String label, String value, int max, int constraints) {
        rows.addElement(new Object[] { new Integer(TEXT), label, value, null, new Integer(0), new Integer(max), new Integer(constraints) });
        return rows.size() - 1;
    }

    int addChoice(String label, String[] options, int index) {
        rows.addElement(new Object[] { new Integer(CHOICE), label, null, options, new Integer(index), new Integer(0), new Integer(0) });
        return rows.size() - 1;
    }

    int addInfo(String label, String text) {
        rows.addElement(new Object[] { new Integer(INFO), label, text, null, new Integer(0), new Integer(0), new Integer(0) });
        return rows.size() - 1;
    }

    int addButton(String label) {
        rows.addElement(new Object[] { new Integer(BUTTON), label, "", null, new Integer(0), new Integer(0), new Integer(0) });
        return rows.size() - 1;
    }

    String getText(int i) { return (String) ((Object[]) rows.elementAt(i))[2]; }

    void setText(int i, String v) {
        ((Object[]) rows.elementAt(i))[2] = v;
        repaint();
    }

    int getChoice(int i) { return ((Integer) ((Object[]) rows.elementAt(i))[4]).intValue(); }

    private int kind(int i) { return ((Integer) ((Object[]) rows.elementAt(i))[0]).intValue(); }

    private int rowHeight(int i) {
        Object[] r = (Object[]) rows.elementAt(i);
        int k = kind(i);
        if (k == BUTTON) return Theme.BOLD.getHeight() + 16;
        if (k == INFO) return infoLines((String) r[2]).size() * (Theme.SMALL.getHeight() + 1) + Theme.SMALL.getHeight() + 12;
        return Theme.SMALL.getHeight() + Theme.BOLD.getHeight() + 14;
    }

    private Vector infoLines(String text) {
        Vector out = new Vector();
        int maxW = W - 24;
        String[] paras = split(text);
        for (int p = 0; p < paras.length; p++) {
            String para = paras[p];
            int pos = 0;
            if (para.length() == 0) out.addElement("");
            while (pos < para.length()) {
                int end = pos;
                int sp = -1;
                while (end < para.length() && Theme.SMALL.substringWidth(para, pos, end - pos + 1) <= maxW) {
                    if (para.charAt(end) == ' ') sp = end;
                    end++;
                }
                if (end >= para.length()) {
                    out.addElement(para.substring(pos));
                    break;
                }
                if (end == pos) end = pos + 1;
                else if (sp > pos) end = sp + 1;
                out.addElement(para.substring(pos, end));
                pos = end;
            }
        }
        return out;
    }

    private static String[] split(String s) {
        Vector v = new Vector();
        int st = 0;
        for (int i = 0; i <= s.length(); i++) {
            if (i == s.length() || s.charAt(i) == '\n') {
                v.addElement(s.substring(st, i));
                st = i + 1;
            }
        }
        String[] a = new String[v.size()];
        v.copyInto(a);
        return a;
    }

    private boolean focusable(int i) { return kind(i) != INFO; }

    protected void onUp() { move(-1); }
    protected void onDown() { move(1); }

    private void move(int d) {
        int n = rows.size();
        for (int k = 0; k < n; k++) {
            sel = (sel + d + n) % n;
            if (focusable(sel)) return;
        }
    }

    protected void onLeftKey() { change(-1); }
    protected void onRightKey() { change(1); }

    private void change(int d) {
        if (rows.size() == 0 || kind(sel) != CHOICE) return;
        Object[] r = (Object[]) rows.elementAt(sel);
        String[] opts = (String[]) r[3];
        int i = (((Integer) r[4]).intValue() + d + opts.length) % opts.length;
        r[4] = new Integer(i);
    }

    protected void onSelect() { activate(sel); }

    private void activate(final int i) {
        if (i < 0 || i >= rows.size()) return;
        final Object[] r = (Object[]) rows.elementAt(i);
        int k = kind(i);
        if (k == CHOICE) {
            change(1);
        } else if (k == BUTTON) {
            onButton(i);
        } else if (k == TEXT) {
            final PyForm self = this;
            ide.prompt((String) r[1], (String) r[2], ((Integer) r[5]).intValue(), ((Integer) r[6]).intValue(), this,
                       new PythonIDE.TextHandler() {
                           public void textEntered(String s) {
                               r[2] = s;
                               self.repaint();
                           }
                       });
        }
    }

    protected void onSoftL() { onOk(); }
    protected void onSoftR() { onBack(); }

    protected void paintBody(Graphics g) {
        g.setColor(Theme.WHITE);
        g.fillRect(0, bodyY, W, bodyH);
        int total = 0;
        int selTop = 0;
        for (int i = 0; i < rows.size(); i++) {
            if (i == sel) selTop = total;
            total += rowHeight(i);
        }
        if (!dragged) {
            int sh = rowHeight(sel);
            if (selTop < top) top = selTop;
            if (selTop + sh > top + bodyH) top = selTop + sh - bodyH;
        }
        top = Math.max(0, Math.min(Math.max(0, total - bodyH), top));
        int y = bodyY - top;
        for (int i = 0; i < rows.size(); i++) {
            int rh = rowHeight(i);
            if (y + rh > bodyY && y < bodyY + bodyH) paintRow(g, i, y, rh);
            y += rh;
        }
    }

    private void paintRow(Graphics g, int i, int y, int rh) {
        Object[] r = (Object[]) rows.elementAt(i);
        int k = kind(i);
        boolean on = (i == sel) && focusable(i);
        if (k == BUTTON) {
            g.setColor(on ? Theme.YELLOW : Theme.BLUE);
            g.fillRoundRect(10, y + 4, W - 20, rh - 8, 10, 10);
            g.setColor(on ? Theme.BLUE_DARK : Theme.WHITE);
            g.setFont(Theme.BOLD);
            g.drawString((String) r[1], W / 2, y + (rh - Theme.BOLD.getHeight()) / 2, Graphics.TOP | Graphics.HCENTER);
            return;
        }
        if (on) {
            g.setColor(Theme.YELLOW_SOFT);
            g.fillRect(0, y, W, rh);
            g.setColor(Theme.YELLOW);
            g.fillRect(0, y, 4, rh);
        }
        g.setFont(Theme.SMALL);
        g.setColor(Theme.BLUE);
        g.drawString((String) r[1], 10, y + 4, Graphics.TOP | Graphics.LEFT);
        int vy = y + 4 + Theme.SMALL.getHeight() + 2;
        if (k == INFO) {
            Vector ls = infoLines((String) r[2]);
            g.setColor(Theme.INK);
            for (int n = 0; n < ls.size(); n++) {
                g.drawString((String) ls.elementAt(n), 10, vy + n * (Theme.SMALL.getHeight() + 1), Graphics.TOP | Graphics.LEFT);
            }
        } else if (k == CHOICE) {
            String[] opts = (String[]) r[3];
            String v = opts[((Integer) r[4]).intValue()];
            g.setFont(Theme.BOLD);
            g.setColor(Theme.INK);
            g.drawString("<  " + v + "  >", 10, vy, Graphics.TOP | Graphics.LEFT);
        } else {
            String v = (String) r[2];
            g.setFont(Theme.BOLD);
            g.setColor(Theme.INK);
            g.drawString(Theme.fit(Theme.BOLD, v.length() == 0 ? "(tap to type)" : v, W - 24), 10, vy, Graphics.TOP | Graphics.LEFT);
        }
        g.setColor(Theme.LINE);
        g.fillRect(0, y + rh - 1, W, 1);
    }

    protected void onPointer(int phase, int x, int y) {
        if (phase == 0) {
            startTop = top;
        } else if (phase == 1) {
            top = startTop - (y - downY);
        } else if (!dragged) {
            int pos = bodyY - top;
            for (int i = 0; i < rows.size(); i++) {
                int rh = rowHeight(i);
                if (y >= pos && y < pos + rh) {
                    if (focusable(i)) {
                        sel = i;
                        activate(i);
                    }
                    return;
                }
                pos += rh;
            }
        }
    }
}
