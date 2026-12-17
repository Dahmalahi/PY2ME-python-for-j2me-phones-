import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;

/**
 * Base of every screen: one Canvas with the same "page shape" everywhere -
 * a blue header (Python icon, title, info text), a body, and a footer with two
 * soft-key labels (keys or taps) and an optional centre hint.
 *
 * Subclasses draw the body and react to navigation keys / taps. A busy overlay
 * (spinner + message) can be shown while a background job runs.
 */
abstract class PyScreen extends Canvas {
    /** Last error swallowed by a background job (diagnostics only). */
    static RuntimeException lastJobError = null;


    protected final PythonIDE ide;
    protected String title;
    protected String softL = "";
    protected String softR = "";
    protected String softC = "";
    protected String info = "";                    // small text at the right of the header

    protected int W, H, headH, footH, bodyY, bodyH;

    private volatile boolean busy = false;
    private String busyMsg = "";
    private volatile int tick = 0;

    // ---- animation clock: runs only for a short time after something happens -------------
    private volatile long animEnd = 0;
    private long enterStart = 0;
    private Thread animThread;

    // touch gesture tracking (used by list-like screens)
    protected int downX, downY, lastY;
    protected boolean dragged;

    PyScreen(PythonIDE ide, String title) {
        this.ide = ide;
        this.title = title;
        setFullScreenMode(true);
        layout();
    }

    protected void sizeChanged(int w, int h) { layout(); }

    /** Time since this screen appeared, in ms (drives the enter animation). */
    protected long enterAge() { return System.currentTimeMillis() - enterStart; }

    /** How long the enter animation lasts. */
    protected int enterMillis() { return 700; }

    protected void showNotify() {
        enterStart = System.currentTimeMillis();
        startAnim(enterMillis());
    }

    /** Repaints about 30 times a second for `ms` milliseconds, then stops (no idle work). */
    protected synchronized void startAnim(int ms) {
        long end = System.currentTimeMillis() + ms;
        if (end > animEnd) animEnd = end;
        if (animThread != null && animThread.isAlive()) return;
        animThread = new Thread(new Runnable() {
            public void run() {
                while (System.currentTimeMillis() < animEnd) {
                    repaint();
                    try { Thread.sleep(33); } catch (InterruptedException e) { return; }
                }
                repaint();
            }
        });
        animThread.start();
    }

    protected boolean animating() { return System.currentTimeMillis() < animEnd; }

    protected void layout() {
        W = getWidth();
        H = getHeight();
        headH = Theme.TITLE.getHeight() + 8;
        footH = Theme.BOLD.getHeight() + 8;
        bodyY = headH;
        bodyH = H - headH - footH;
    }

    // ---- painting ------------------------------------------------------------------

    protected void paint(Graphics g) {
        layout();
        g.setClip(0, 0, W, H);
        g.setColor(Theme.WHITE);
        g.fillRect(0, 0, W, H);
        g.setClip(0, bodyY, W, bodyH);
        paintBody(g);
        g.setClip(0, 0, W, H);
        paintHeader(g);
        paintFooter(g);
        if (busy) paintBusy(g);
    }

    /** Draw inside (0, bodyY, W, bodyH); the clip is already set. */
    protected abstract void paintBody(Graphics g);

    private void paintHeader(Graphics g) {
        g.setColor(Theme.BLUE);
        g.fillRect(0, 0, W, headH);
        g.setColor(Theme.YELLOW);
        g.fillRect(0, headH - 3, W, 3);
        int ic = Math.min(headH - 8, 20);
        float pop = Theme.backOut(enterAge() / 650f);            // the logo pops in with a spring
        Theme.drawIcon(g, Theme.I_PYTHON, ic, Theme.BLUE, 4 + ic / 2, (headH - 3) / 2, pop);
        int x = ic + 9;
        int right = info == null ? 0 : Theme.SMALL.stringWidth(info);
        g.setFont(Theme.TITLE);
        g.setColor(Theme.WHITE);
        g.drawString(Theme.fit(Theme.TITLE, title, W - x - right - 10), x, (headH - 3 - Theme.TITLE.getHeight()) / 2,
                     Graphics.TOP | Graphics.LEFT);
        if (right > 0) {
            g.setFont(Theme.SMALL);
            g.setColor(Theme.YELLOW);
            g.drawString(info, W - 5, (headH - 3 - Theme.SMALL.getHeight()) / 2, Graphics.TOP | Graphics.RIGHT);
        }
    }

    private void paintFooter(Graphics g) {
        int y = H - footH;
        g.setColor(Theme.BLUE_DARK);
        g.fillRect(0, y, W, footH);
        g.setColor(Theme.YELLOW);
        g.fillRect(0, y, W, 1);
        g.setFont(Theme.BOLD);
        int ty = y + (footH - Theme.BOLD.getHeight()) / 2;
        int third = W / 3;
        g.setColor(Theme.WHITE);
        g.drawString(Theme.fit(Theme.BOLD, softL, W / 3), 6, ty, Graphics.TOP | Graphics.LEFT);
        g.drawString(Theme.fit(Theme.BOLD, softR, W / 3), W - 6, ty, Graphics.TOP | Graphics.RIGHT);
        if (softC != null && softC.length() > 0) {
            g.setColor(Theme.YELLOW);
            g.drawString(Theme.fit(Theme.BOLD, softC, third), W / 2, ty, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private void paintBusy(Graphics g) {
        int w = Math.min(W - 20, 190);
        int h = 64;
        int x = (W - w) / 2;
        int y = bodyY + (bodyH - h) / 2;
        g.setColor(Theme.BLUE_DARK);
        g.fillRoundRect(x + 2, y + 3, w, h, 14, 14);          // soft shadow
        g.setColor(Theme.WHITE);
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(Theme.BLUE);
        g.drawRoundRect(x, y, w, h, 14, 14);
        Theme.spinner(g, x + 30, y + h / 2, 16, tick, Theme.WHITE);
        g.setFont(Theme.BOLD);
        g.setColor(Theme.INK);
        g.drawString(Theme.fit(Theme.BOLD, busyMsg, w - 62), x + 54, y + (h - Theme.BOLD.getHeight()) / 2,
                     Graphics.TOP | Graphics.LEFT);
    }

    // ---- busy overlay + background jobs ----------------------------------------------

    void setBusy(String msg) {
        busyMsg = msg;
        if (busy) return;
        busy = true;
        tick = 0;
        new Thread(new Runnable() {
            public void run() {
                while (busy) {
                    tick++;
                    repaint();
                    try { Thread.sleep(90); } catch (InterruptedException e) { return; }
                }
            }
        }).start();
        repaint();
    }

    void clearBusy() {
        busy = false;
        repaint();
    }

    boolean isBusy() { return busy; }

    /** Runs `job` on a worker thread with the spinner showing, then `done` on the UI thread. */
    void work(String msg, final Runnable job, final Runnable done) {
        setBusy(msg);
        new Thread(new Runnable() {
            public void run() {
                try {
                    job.run();
                } catch (RuntimeException e) {
                    lastJobError = e;   // the job reports its own errors through its result; keep the UI alive
                }
                ide.later(new Runnable() {
                    public void run() {
                        clearBusy();
                        done.run();
                    }
                });
            }
        }).start();
    }

    // ---- input mapping ------------------------------------------------------------------

    protected void onUp() { }
    protected void onDown() { }
    protected void onLeftKey() { }
    protected void onRightKey() { }
    protected void onSelect() { }
    protected void onSoftL() { }
    protected void onSoftR() { }
    protected void onKey(int code) { }              // any other key (digits, * #)
    protected void onPointer(int phase, int x, int y) { }   // 0 press, 1 drag, 2 release (body only)
    protected void onHeaderTap() { }

    private static boolean leftSoft(int k) { return k == -6 || k == -21; }

    private static boolean rightSoft(int k) { return k == -7 || k == -22; }

    protected void keyPressed(int k) {
        if (busy) return;
        if (leftSoft(k)) { onSoftL(); return; }
        if (rightSoft(k)) { onSoftR(); return; }
        int ga = 0;
        try {
            ga = getGameAction(k);
        } catch (IllegalArgumentException e) {
            ga = 0;
        }
        if (k == KEY_NUM5 || ga == FIRE) onSelect();
        else if (ga == UP || k == KEY_NUM2) onUp();
        else if (ga == DOWN || k == KEY_NUM8) onDown();
        else if (ga == LEFT || k == KEY_NUM4) onLeftKey();
        else if (ga == RIGHT || k == KEY_NUM6) onRightKey();
        else onKey(k);
        repaint();
    }

    protected void keyRepeated(int k) {
        if (busy) return;
        int ga = 0;
        try {
            ga = getGameAction(k);
        } catch (IllegalArgumentException e) {
            ga = 0;
        }
        if (ga == UP || k == KEY_NUM2) onUp();
        else if (ga == DOWN || k == KEY_NUM8) onDown();
        else if (ga == LEFT || k == KEY_NUM4) onLeftKey();
        else if (ga == RIGHT || k == KEY_NUM6) onRightKey();
        else return;
        repaint();
    }

    protected void pointerPressed(int x, int y) {
        if (busy) return;
        downX = x;
        downY = y;
        lastY = y;
        dragged = false;
        if (y >= H - footH) {
            if (x < W / 3) onSoftL();
            else if (x > W - W / 3) onSoftR();
            else onSelect();
            return;
        }
        if (y < headH) {
            onHeaderTap();
            return;
        }
        onPointer(0, x, y);
        repaint();
    }

    protected void pointerDragged(int x, int y) {
        if (busy || downY >= H - footH || downY < headH) return;
        if (Math.abs(y - downY) > 6 || Math.abs(x - downX) > 6) dragged = true;
        onPointer(1, x, y);
        lastY = y;
        repaint();
    }

    protected void pointerReleased(int x, int y) {
        if (busy || downY >= H - footH || downY < headH) return;
        onPointer(2, x, y);
        repaint();
    }
}
