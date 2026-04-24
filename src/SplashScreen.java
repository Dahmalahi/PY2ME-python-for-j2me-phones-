import javax.microedition.lcdui.*;
import javax.microedition.midlet.*;

/**
 * SplashScreen v2.2 – animated startup screen
 *
 * Vendor  : DASH ANIMATION V2
 * YouTube : https://youtube.com/@dash______animationv2
 * GitHub  : https://github.com/Dahmalahi/PY2ME-python-for-j2me-phones-
 *
 * Draws a full-screen Canvas with animated title, version, and
 * vendor text. Calls PythonIDE.onSplashDone() when complete.
 *
 * MIDP 2.0 / CLDC 1.1 compatible.
 */
public class SplashScreen extends Canvas implements Runnable {

    private PythonIDE midlet;
    private String    vendorName;
    private int       theme;
    private int       frame    = 0;
    private boolean   running  = true;

    // Animation: 30 frames at ~80ms each = ~2.4 s total
    private static final int TOTAL_FRAMES = 30;
    private static final int FRAME_MS     = 80;

    // Theme palettes  [bg, fg, accent, dim]
    private static final int[][] PALETTES = {
        {0xFF121212, 0xFFE0E0E0, 0xFF4FC3F7, 0xFF888888},  // 0 Dark
        {0xFFF5F5F5, 0xFF212121, 0xFF1565C0, 0xFF757575},  // 1 Light
        {0xFF001100, 0xFF00FF00, 0xFF00CC00, 0xFF005500},  // 2 Hacker
        {0xFF1A0533, 0xFFFFD54F, 0xFFFF8A65, 0xFF9C4A00},  // 3 Sunset
    };

    public SplashScreen(PythonIDE midlet, String vendorName, int theme) {
        this.midlet     = midlet;
        this.vendorName = vendorName;
        this.theme      = (theme >= 0 && theme < PALETTES.length) ? theme : 0;
    }

    public void startAnimation() {
        Thread t = new Thread(this);
        t.start();
    }

    public void run() {
        while (running && frame <= TOTAL_FRAMES) {
            repaint();
            serviceRepaints();
            try { Thread.sleep(FRAME_MS); } catch (InterruptedException e) {}
            frame++;
        }
        running = false;
        midlet.onSplashDone();
    }

    protected void paint(Graphics g) {
        int w = getWidth(), h = getHeight();
        int[] pal = PALETTES[theme];
        int bg     = pal[0];
        int fg     = pal[1];
        int accent = pal[2];
        int dim    = pal[3];

        // Background
        g.setColor(bg);
        g.fillRect(0, 0, w, h);

        // Progress bar
        int barW  = w - 40;
        int barH  = 6;
        int barX  = 20;
        int barY  = h * 3 / 4;
        int filled = (barW * frame) / TOTAL_FRAMES;
        g.setColor(dim);
        g.drawRect(barX, barY, barW, barH);
        g.setColor(accent);
        g.fillRect(barX + 1, barY + 1, Math.max(0, filled - 2), barH - 2);

        // Pulse: scale title opacity by frame
        float alpha = Math.min(1.0f, frame / 8.0f);

        // Title  "PY2ME"
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
        int titleY = h / 3;
        g.setColor(accent);
        String title = "PY2ME";
        int tw = g.getFont().stringWidth(title);
        g.drawString(title, (w - tw) / 2, titleY, Graphics.LEFT | Graphics.TOP);

        // Subtitle "Python for J2ME Phones"
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        String sub = "Python for J2ME Phones";
        int sw = g.getFont().stringWidth(sub);
        g.setColor(fg);
        g.drawString(sub, (w - sw) / 2, titleY + 22, Graphics.LEFT | Graphics.TOP);

        // Version
        String ver = "v" + PythonIDE.VERSION;
        int vw = g.getFont().stringWidth(ver);
        g.setColor(dim);
        g.drawString(ver, (w - vw) / 2, titleY + 38, Graphics.LEFT | Graphics.TOP);

        // Vendor name (bottom)
        String vendor = vendorName;
        int vnw = g.getFont().stringWidth(vendor);
        g.setColor(accent);
        g.drawString(vendor, (w - vnw) / 2, barY + 18, Graphics.LEFT | Graphics.TOP);

        // Animated dots
        if (frame > 5) {
            StringBuffer dots = new StringBuffer("Loading");
            int d = (frame / 5) % 4;
            for (int i = 0; i < d; i++) dots.append('.');
            int dw = g.getFont().stringWidth(dots.toString());
            g.setColor(dim);
            g.drawString(dots.toString(), (w - dw) / 2, barY - 14, Graphics.LEFT | Graphics.TOP);
        }
    }

    protected void keyPressed(int key) {
        // tap to skip
        running = false;
        frame   = TOTAL_FRAMES + 1;
    }

    protected void pointerPressed(int x, int y) {
        running = false;
        frame   = TOTAL_FRAMES + 1;
    }
}
