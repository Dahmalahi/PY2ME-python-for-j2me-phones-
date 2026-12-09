import javax.microedition.lcdui.Graphics;

/**
 * Icon list in the page shape: rows with an icon, a title and an optional grey
 * sub-line; the selected row is highlighted in yellow. Keys: up / down, 5 or
 * left soft key = open; taps open a row, dragging scrolls.
 *
 * Animated like Pixel UI: when the page opens the icons drop in one after another and
 * bounce; the selected icon pops with a spring inside a round yellow container; a tap
 * or open sends a ripple across the row. Animation runs for under a second per event,
 * then the screen is idle again.
 */
abstract class UiList extends PyScreen {

    protected String[] titles;
    protected String[] subs;                       // may be null
    protected int[] icons;                         // Theme.I_* ids, may be null
    protected int sel = 0;
    private int top = 0;                           // scroll offset in pixels
    private int startTop;

    private long popStart = 0;                     // selection spring
    private long rippleStart = 0;                  // tap ripple
    private int rippleX, rippleY, rippleRow = -1;

    private static final int DROP_MS = 520;        // one icon's drop
    private static final int STAGGER_MS = 55;      // delay between rows
    private static final int POP_MS = 520;
    private static final int RIPPLE_MS = 380;

    UiList(PythonIDE ide, String title, String[] titles, String[] subs, int[] icons) {
        super(ide, title);
        this.titles = titles;
        this.subs = subs;
        this.icons = icons;
        softL = "Open";
        softR = "Back";
    }

    /** Called when a row is opened (5, left soft key, tap). */
    protected abstract void onPick(int index);

    /** Right soft key; the default goes back to the home screen. */
    protected void onBack() { ide.showMenu(); }

    void setItems(String[] t, String[] s, int[] ic) {
        titles = t;
        subs = s;
        icons = ic;
        if (sel >= t.length) sel = Math.max(0, t.length - 1);
        top = 0;
        startAnim(enterMillis());
        repaint();
    }

    protected int enterMillis() { return DROP_MS + Math.min(titles.length, 10) * STAGGER_MS + 80; }

    protected int iconSize() { return Theme.iconSize(W); }

    protected int rowH() {
        int h = Theme.BOLD.getHeight() + 12;
        if (subs != null) h = Theme.BOLD.getHeight() + Theme.SMALL.getHeight() + 10;
        return Math.max(h, iconSize() + 14);
    }

    // ---- selection + feedback ----------------------------------------------------------

    protected void select(int i) {
        if (i == sel) return;
        sel = i;
        popStart = System.currentTimeMillis();
        startAnim(POP_MS);
    }

    private void ripple(int row, int x, int y) {
        rippleRow = row;
        rippleX = x;
        rippleY = y;
        rippleStart = System.currentTimeMillis();
        startAnim(RIPPLE_MS);
    }

    protected void onSoftL() { open(); }
    protected void onSoftR() { onBack(); }
    protected void onSelect() { open(); }

    private void open() {
        if (titles.length == 0) return;
        ripple(sel, W / 2, 0);
        onPick(sel);
    }

    protected void onUp() { if (titles.length > 0) select((sel + titles.length - 1) % titles.length); }
    protected void onDown() { if (titles.length > 0) select((sel + 1) % titles.length); }

    private void keepVisible(int rh) {
        int y0 = sel * rh;
        if (y0 < top) top = y0;
        if (y0 + rh > top + bodyH) top = y0 + rh - bodyH;
        int max = Math.max(0, titles.length * rh - bodyH);
        if (top > max) top = max;
        if (top < 0) top = 0;
    }

    // ---- painting -----------------------------------------------------------------------------

    protected void paintBody(Graphics g) {
        int rh = rowH();
        if (!dragged) keepVisible(rh);
        int n = titles.length;
        int isz = iconSize();
        long now = System.currentTimeMillis();
        long age = enterAge();
        float popT = (now - popStart) / (float) POP_MS;
        g.setColor(Theme.WHITE);
        g.fillRect(0, bodyY, W, bodyH);
        int first = top / rh;
        for (int i = first; i < n; i++) {
            int y = bodyY + i * rh - top;
            if (y >= bodyY + bodyH) break;
            boolean on = (i == sel);
            int bg = on ? Theme.YELLOW_SOFT : Theme.WHITE;

            // row enter: icon drops in (staggered), text slides in behind it
            float t = (age - (long) i * STAGGER_MS) / (float) DROP_MS;
            if (age > enterMillis()) t = 1;
            if (t <= 0) continue;                              // this row has not started yet
            float drop = Theme.bounceOut(t);
            int slide = (int) ((1 - Theme.easeOut(t * 1.6f)) * 24);

            if (on) {
                g.setColor(bg);
                g.fillRect(0, y, W, rh);
                g.setColor(Theme.YELLOW);
                g.fillRect(0, y, 4, rh);
            }
            if (rippleRow == i) paintRipple(g, y, rh, now, bg);

            int x = 10;
            if (icons != null && i < icons.length && icons[i] >= 0) {
                int cx = x + isz / 2 + 4;
                int cy = y + rh / 2 + (int) ((drop - 1) * rh * 1.3f);
                float sc = 1;
                if (on && popT < 1) sc = 0.55f + 0.45f * Theme.backOut(popT);
                if (on) {                                         // round container, springs with the icon
                    int d = (int) ((isz + 10) * sc);
                    g.setColor(Theme.YELLOW);
                    g.fillArc(cx - d / 2, cy - d / 2, d, d, 0, 360);
                }
                Theme.drawIcon(g, icons[i], isz, on ? Theme.BLUE_DARK : Theme.BLUE, cx, cy, sc);
                x += isz + 18;
            }
            x += slide;
            int tw = W - x - 12;
            g.setColor(Theme.INK);
            g.setFont(Theme.BOLD);
            String sub = (subs != null && i < subs.length) ? subs[i] : null;
            if (sub != null && sub.length() > 0) {
                int ty = y + (rh - Theme.BOLD.getHeight() - Theme.SMALL.getHeight()) / 2;
                g.drawString(Theme.fit(Theme.BOLD, titles[i], tw), x, ty, Graphics.TOP | Graphics.LEFT);
                g.setFont(Theme.SMALL);
                g.setColor(Theme.GREY);
                g.drawString(Theme.fit(Theme.SMALL, sub, tw), x, ty + Theme.BOLD.getHeight(), Graphics.TOP | Graphics.LEFT);
            } else {
                g.drawString(Theme.fit(Theme.BOLD, titles[i], tw), x, y + (rh - Theme.BOLD.getHeight()) / 2,
                             Graphics.TOP | Graphics.LEFT);
            }
            g.setColor(Theme.LINE);
            g.fillRect(x - 2, y + rh - 1, W - x + 2, 1);
        }
        if (n == 0) {
            g.setFont(Theme.SMALL);
            g.setColor(Theme.GREY);
            g.drawString("(empty)", W / 2, bodyY + 20, Graphics.TOP | Graphics.HCENTER);
        }
        int total = n * rh;
        if (total > bodyH) {                                   // scroll bar
            int bh = Math.max(12, bodyH * bodyH / total);
            int by = bodyY + (bodyH - bh) * top / Math.max(1, total - bodyH);
            g.setColor(Theme.BLUE_LIGHT);
            g.fillRect(W - 3, by, 3, bh);
        }
    }

    /** Circle growing from the touch point, fading into the row colour. */
    private void paintRipple(Graphics g, int y, int rh, long now, int bg) {
        float t = (now - rippleStart) / (float) RIPPLE_MS;
        if (t >= 1) return;
        int r = (int) (Theme.easeOut(t) * W);
        int cy = rippleY == 0 ? y + rh / 2 : rippleY;
        int cx = rippleX;
        int cl = Math.max(y, bodyY);
        int ch = Math.min(y + rh, bodyY + bodyH) - cl;
        if (ch <= 0) return;
        g.setClip(0, cl, W, ch);
        g.setColor(Theme.lerp(Theme.YELLOW, bg, t));
        g.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 360);
        g.setClip(0, bodyY, W, bodyH);
    }

    protected void onPointer(int phase, int x, int y) {
        int rh = rowH();
        if (phase == 0) {
            startTop = top;
            int row = (y - bodyY + top) / rh;
            if (row >= 0 && row < titles.length) {
                select(row);
                ripple(row, x, y);
            }
        } else if (phase == 1) {
            int max = Math.max(0, titles.length * rh - bodyH);
            top = Math.max(0, Math.min(max, startTop - (y - downY)));
        } else if (!dragged) {
            int row = (y - bodyY + top) / rh;
            if (row >= 0 && row < titles.length) {
                sel = row;
                onPick(row);
            }
        }
    }
}
