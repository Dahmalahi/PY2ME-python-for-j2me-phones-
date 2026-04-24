import javax.microedition.lcdui.*;
import javax.microedition.midlet.*;

/**
 * GraphicsDemo v2.2 – low-level MIDP canvas demo
 *
 * Demonstrates the J2ME Graphics API that can be called
 * from the PY2ME sub-runtime bridge.
 *
 * MIDP 2.0 / CLDC 1.1 compatible.
 */
public class GraphicsDemo extends Canvas {

    private int frame = 0;
    private int theme = 0;

    // Theme palettes
    private static final int[][] PALETTES = {
        {0xFF121212, 0xFF4FC3F7, 0xFFE0E0E0},
        {0xFFF5F5F5, 0xFF1565C0, 0xFF212121},
        {0xFF001100, 0xFF00FF00, 0xFF00CC00},
        {0xFF1A0533, 0xFFFF8A65, 0xFFFFD54F},
    };

    public GraphicsDemo(int theme) {
        this.theme = (theme >= 0 && theme < PALETTES.length) ? theme : 0;
    }

    public void nextFrame() {
        frame++;
        repaint();
    }

    protected void paint(Graphics g) {
        int w = getWidth(), h = getHeight();
        int[] pal = PALETTES[theme];

        g.setColor(pal[0]);
        g.fillRect(0, 0, w, h);

        // Animated circle
        int cx = w / 2, cy = h / 2;
        int r  = 20 + (frame % 30);
        g.setColor(pal[1]);
        g.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 360);

        // Label
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.setColor(pal[2]);
        String label = "PY2ME Graphics  f=" + frame;
        int lw = g.getFont().stringWidth(label);
        g.drawString(label, (w - lw) / 2, h - 16, Graphics.LEFT | Graphics.TOP);

        // Grid lines
        g.setColor(pal[1] & 0x33FFFFFF | 0x22000000);
        for (int x = 0; x < w; x += 16) g.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 16) g.drawLine(0, y, w, y);
    }

    protected void keyPressed(int key) { nextFrame(); }
    protected void pointerPressed(int x, int y) { nextFrame(); }
}
