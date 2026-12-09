import java.util.Vector;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Graphics;

/**
 * Scrollable wrapped text in the page shape: help, about, messages, confirmations
 * and the script console (append() is safe from any thread).
 */
class PyText extends PyScreen {

    private final StringBuffer raw = new StringBuffer();
    private Vector lines = new Vector();
    private int wrapW = -1;
    private boolean dirty = true;
    private int top = 0;                           // first visible line
    private int startTop;
    private boolean follow = false;                // stick to the end (console)
    private final Runnable left;
    private final Runnable right;

    boolean isMessage = false;                     // alert / confirm pages
    Displayable backTo;

    PyText(PythonIDE ide, String title, String text, String softL, Runnable left, String softR, Runnable right) {
        super(ide, title);
        raw.append(text);
        this.softL = softL;
        this.softR = softR;
        this.left = left;
        this.right = right;
    }

    void setFollow(boolean f) { follow = f; }

    synchronized void setText(String s) {
        raw.setLength(0);
        raw.append(s);
        dirty = true;
        repaint();
    }

    /** Appends text (console output); keeps the last ~6000 characters. */
    synchronized void append(String s) {
        raw.append(s);
        if (raw.length() > 6000) {
            String t = raw.toString();
            int from = t.length() - 5000;
            int cut = t.indexOf('\n', from);
            raw.setLength(0);
            raw.append(t.substring(cut < 0 ? from : cut + 1));
        }
        dirty = true;
        repaint();
    }

    private int lineH() { return Theme.SMALL.getHeight() + 2; }

    private synchronized void rewrap() {
        if (!dirty && wrapW == W) return;
        wrapW = W;
        dirty = false;
        lines = new Vector();
        int maxW = W - 16;
        String t = raw.toString();
        int start = 0;
        while (start <= t.length()) {
            int nl = t.indexOf('\n', start);
            String para = nl < 0 ? t.substring(start) : t.substring(start, nl);
            wrapPara(para, maxW);
            if (nl < 0) break;
            start = nl + 1;
        }
    }

    private void wrapPara(String para, int maxW) {
        if (para.length() == 0) {
            lines.addElement("");
            return;
        }
        int pos = 0;
        while (pos < para.length()) {
            int end = pos;
            int lastSpace = -1;
            while (end < para.length() && Theme.SMALL.substringWidth(para, pos, end - pos + 1) <= maxW) {
                if (para.charAt(end) == ' ') lastSpace = end;
                end++;
            }
            if (end >= para.length()) {
                lines.addElement(para.substring(pos));
                return;
            }
            if (end == pos) end = pos + 1;                       // a single very wide char
            else if (lastSpace > pos) end = lastSpace + 1;
            lines.addElement(para.substring(pos, end));
            pos = end;
        }
    }

    private int maxTop() {
        int vis = Math.max(1, bodyH / lineH());
        return Math.max(0, lines.size() - vis);
    }

    protected void paintBody(Graphics g) {
        rewrap();
        if (follow && !dragged) top = maxTop();
        if (top > maxTop()) top = maxTop();
        g.setColor(Theme.WHITE);
        g.fillRect(0, bodyY, W, bodyH);
        g.setFont(Theme.SMALL);
        int lh = lineH();
        int y = bodyY + 4;
        for (int i = top; i < lines.size() && y < bodyY + bodyH; i++) {
            String s = (String) lines.elementAt(i);
            boolean head = s.length() > 2 && s.equals(s.toUpperCase()) && s.charAt(0) != ' ' && s.indexOf(':') < 0
                           && s.charAt(0) >= 'A' && s.charAt(0) <= 'Z';
            g.setColor(head ? Theme.BLUE : Theme.INK);
            g.setFont(head ? Theme.BOLD : Theme.SMALL);
            g.drawString(s, 8, y, Graphics.TOP | Graphics.LEFT);
            y += lh;
        }
        int total = lines.size() * lh;
        if (total > bodyH) {
            int bh = Math.max(12, bodyH * bodyH / total);
            int by = bodyY + (bodyH - bh) * top / Math.max(1, maxTop());
            g.setColor(Theme.BLUE_LIGHT);
            g.fillRect(W - 3, by, 3, bh);
        }
    }

    protected void onUp() { top = Math.max(0, top - 1); dragged = true; }
    protected void onDown() {
        top = Math.min(maxTop(), top + 1);
        if (top >= maxTop()) dragged = false;
    }
    protected void onLeftKey() { top = Math.max(0, top - Math.max(1, bodyH / lineH() - 1)); dragged = true; }
    protected void onRightKey() { top = Math.min(maxTop(), top + Math.max(1, bodyH / lineH() - 1)); }

    protected void onSoftL() { if (left != null) left.run(); }
    protected void onSoftR() { if (right != null) right.run(); }
    protected void onSelect() {
        if (isMessage) onSoftR();
    }

    protected void onPointer(int phase, int x, int y) {
        if (phase == 0) {
            startTop = top;
        } else if (phase == 1) {
            top = Math.max(0, Math.min(maxTop(), startTop - (y - downY) / lineH()));
        }
    }
}
