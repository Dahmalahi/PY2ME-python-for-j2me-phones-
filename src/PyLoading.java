import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Start-up page: Python logo, a real progress bar driven by the boot steps (the bar
 * glides to each reported value), the current step text and a spinner.
 */
final class PyLoading extends PyScreen {

    private volatile int target = 0;
    private volatile int shown = 0;
    private volatile String message = "Starting";
    private volatile boolean alive = true;
    private int tick = 0;

    PyLoading(PythonIDE ide, String title) {
        super(ide, title);
        softL = "";
        softR = "";
        info = "";
        new Thread(new Runnable() {
            public void run() {
                while (alive) {
                    tick++;
                    int d = target - shown;
                    if (d > 0) shown += Math.max(2, d / 3);
                    repaint();
                    try { Thread.sleep(40); } catch (InterruptedException e) { return; }
                }
            }
        }).start();
    }

    /** Reports a step: the bar moves to `pct`; waits (briefly) until it got there. */
    void step(int pct, String msg) {
        message = msg;
        target = Math.min(100, pct);
        int waited = 0;
        while (shown < target - 1 && waited < 300) {
            try { Thread.sleep(20); } catch (InterruptedException e) { return; }
            waited += 20;
        }
    }

    void finish() {
        alive = false;
    }

    protected void paintBody(Graphics g) {
        g.setColor(Theme.WHITE);
        g.fillRect(0, bodyY, W, bodyH);
        int cx = W / 2;
        int logo = Math.min(64, Math.min(W, bodyH) / 3);
        int y = bodyY + Math.max(8, (bodyH - logo - 100) / 2);
        Image im = Theme.icon(Theme.I_PYTHON, logo, Theme.BLUE);
        g.drawImage(im, cx - logo / 2, y, Graphics.TOP | Graphics.LEFT);
        y += logo + 10;
        g.setFont(Theme.TITLE);
        g.setColor(Theme.BLUE);
        g.drawString("PY2ME " + PythonIDE.VERSION, cx, y, Graphics.TOP | Graphics.HCENTER);
        y += Theme.TITLE.getHeight() + 2;
        g.setFont(Theme.SMALL);
        g.setColor(Theme.GREY);
        g.drawString("Python for your phone", cx, y, Graphics.TOP | Graphics.HCENTER);
        y += Theme.SMALL.getHeight() + 14;
        int bw = Math.min(W - 40, 200);
        Theme.bar(g, cx - bw / 2, y, bw, 12, Math.min(100, shown));
        y += 18;
        g.setColor(Theme.INK);
        g.drawString(Theme.fit(Theme.SMALL, message + "  " + Math.min(100, shown) + "%", W - 20), cx, y,
                     Graphics.TOP | Graphics.HCENTER);
        Theme.spinner(g, cx, y + Theme.SMALL.getHeight() + 22, 12, tick, Theme.WHITE);
    }
}
