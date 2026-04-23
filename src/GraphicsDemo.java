import javax.microedition.lcdui.*;

/**
 * GraphicsDemo – J2ME low-level Canvas graphics showcase.
 *
 * Scenes cycle automatically every ~3 seconds (key/tap skips):
 *   0  Primitives  – lines, rects, arcs, triangles
 *   1  Bouncing    – filled ball bouncing with trail
 *   2  Starfield   – 3-D perspective star warp
 *   3  Plasma      – colour-cycling sine plasma
 *   4  Bars        – animated spectrum bars
 *   5  Tunnel      – shrinking concentric rings
 *
 * MIDP 2.0 / CLDC 1.1 – no generics, no enhanced-for, no Math.pow/log.
 */
public class GraphicsDemo extends Canvas implements Runnable {

    private PythonIDE midlet;
    private boolean   running = false;
    private int       scene   = 0;
    private int       tick    = 0;

    private static final int SCENE_COUNT    = 6;
    private static final int TICKS_PER_SCENE = 75;   // ~3 s at 40 ms/tick

    private int W, H, cx, cy;

    // ── Palette ────────────────────────────────────────────────────────────
    private static final int BLACK   = 0xFF000000;
    private static final int WHITE   = 0xFFFFFFFF;
    private static final int GREEN   = 0xFF00FF41;
    private static final int RED     = 0xFFFF3030;
    private static final int BLUE    = 0xFF3080FF;
    private static final int YELLOW  = 0xFFFFEE00;
    private static final int CYAN    = 0xFF00EEFF;
    private static final int MAGENTA = 0xFFFF00CC;
    private static final int ORANGE  = 0xFFFF8800;

    // ── Starfield ─────────────────────────────────────────────────────────
    private static final int STAR_COUNT = 60;
    private int[] starX, starY, starZ;

    // ── Bouncing ball ─────────────────────────────────────────────────────
    private int   ballX, ballY, ballDX = 3, ballDY = 2;
    private static final int BALL_R = 8;

    // ── Spectrum bars ─────────────────────────────────────────────────────
    private static final int BAR_COUNT = 10;
    private int[] barH, barTarget, barVel;

    // ── Scene name labels ─────────────────────────────────────────────────
    private static final String[] SCENE_NAMES = {
        "Primitives", "Bouncing Ball", "Starfield",
        "Plasma",     "Spectrum Bars", "Tunnel"
    };

    public GraphicsDemo(PythonIDE midlet) {
        this.midlet = midlet;
        W  = getWidth();
        H  = getHeight();
        cx = W / 2;
        cy = H / 2;
        setFullScreenMode(true);
        initStars();
        initBall();
        initBars();
    }

    // ── Init helpers ───────────────────────────────────────────────────────
    private void initStars() {
        starX = new int[STAR_COUNT];
        starY = new int[STAR_COUNT];
        starZ = new int[STAR_COUNT];
        for (int i = 0; i < STAR_COUNT; i++) resetStar(i);
    }

    private void resetStar(int i) {
        starX[i] = (lcg(i * 7 + tick) % W) - cx;
        starY[i] = (lcg(i * 13 + tick) % H) - cy;
        starZ[i] = 1 + (lcg(i * 3 + tick) % 255);
    }

    /** Cheap deterministic pseudo-random — no java.util.Random in CLDC 1.0 */
    private int lcgSeed = 12345;
    private int lcg(int extra) {
        lcgSeed = (lcgSeed * 1664525 + 1013904223 + extra) & 0x7FFFFFFF;
        return Math.abs(lcgSeed);
    }

    private void initBall() {
        ballX  = cx;
        ballY  = cy;
        ballDX = 3;
        ballDY = 2;
    }

    private void initBars() {
        barH      = new int[BAR_COUNT];
        barTarget = new int[BAR_COUNT];
        barVel    = new int[BAR_COUNT];
        for (int i = 0; i < BAR_COUNT; i++) {
            barH[i]      = H / 4;
            barTarget[i] = H / 4;
            barVel[i]    = 0;
        }
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────
    public void startAnimation() {
        running = true;
        Thread t = new Thread(this);
        t.start();
    }

    public void stopAnimation() {
        running = false;
    }

    public void run() {
        while (running) {
            tick++;
            update();
            repaint();
            serviceRepaints();
            try { Thread.sleep(40); } catch (InterruptedException e) {}
        }
    }

    // ── Per-tick update ────────────────────────────────────────────────────
    private void update() {
        // Auto-advance scene
        if (tick % TICKS_PER_SCENE == 0 && tick > 0) {
            scene = (scene + 1) % SCENE_COUNT;
        }

        // Per-scene physics
        switch (scene) {
            case 1: updateBall();   break;
            case 2: updateStars();  break;
            case 4: updateBars();   break;
        }
    }

    private void updateBall() {
        ballX += ballDX; ballY += ballDY;
        if (ballX - BALL_R < 0)    { ballX = BALL_R;      ballDX = -ballDX; }
        if (ballX + BALL_R > W)    { ballX = W - BALL_R;  ballDX = -ballDX; }
        if (ballY - BALL_R < 0)    { ballY = BALL_R;      ballDY = -ballDY; }
        if (ballY + BALL_R > H)    { ballY = H - BALL_R;  ballDY = -ballDY; }
    }

    private void updateStars() {
        for (int i = 0; i < STAR_COUNT; i++) {
            starZ[i] -= 4;
            if (starZ[i] <= 0) resetStar(i);
        }
    }

    private void updateBars() {
        for (int i = 0; i < BAR_COUNT; i++) {
            // New random target every ~20 ticks
            if (tick % 20 == i % 20) {
                barTarget[i] = 8 + (lcg(i + tick) % (H - 24));
            }
            int diff = barTarget[i] - barH[i];
            barVel[i] = barVel[i] + diff / 6;
            barVel[i] = Math.max(-12, Math.min(12, barVel[i]));
            barH[i]  += barVel[i];
            barH[i]   = Math.max(4, Math.min(H - 8, barH[i]));
        }
    }

    // ── Paint ──────────────────────────────────────────────────────────────
    protected void paint(Graphics g) {
        g.setColor(BLACK);
        g.fillRect(0, 0, W, H);

        switch (scene) {
            case 0: drawPrimitives(g); break;
            case 1: drawBouncingBall(g); break;
            case 2: drawStarfield(g);    break;
            case 3: drawPlasma(g);       break;
            case 4: drawBars(g);         break;
            case 5: drawTunnel(g);       break;
        }

        drawHUD(g);
    }

    // ── Scene 0: Primitives ────────────────────────────────────────────────
    private void drawPrimitives(Graphics g) {
        // Grid of thin lines
        g.setColor(0xFF112211);
        for (int x = 0; x < W; x += 16) g.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 16) g.drawLine(0, y, W, y);

        // Animated rotating "clock" lines
        int r = Math.min(W, H) / 3;
        int[] cols = { RED, GREEN, BLUE, YELLOW, CYAN, MAGENTA };
        for (int i = 0; i < 6; i++) {
            int angle = (tick * (i + 1) * 7) % 360;
            int ex = cx + sinLut(angle) * r / 256;
            int ey = cy - cosLut(angle) * r / 256;
            g.setColor(cols[i]);
            g.drawLine(cx, cy, ex, ey);
        }

        // Rectangles
        g.setColor(BLUE);
        g.drawRect(4, 4, W - 8, H - 8);
        g.setColor(0xFF224422);
        g.fillRect(cx - 30, cy - 12, 60, 24);
        g.setColor(GREEN);
        g.drawRect(cx - 30, cy - 12, 60, 24);

        // Arc sweeping
        int sweep = (tick * 4) % 360;
        g.setColor(YELLOW);
        g.drawArc(cx - 20, cy - 20, 40, 40, 0, sweep);
        g.setColor(ORANGE);
        g.fillArc(W - 44, H - 44, 36, 36, 90, -(tick * 3) % 360);

        // Triangle (3 lines)
        g.setColor(MAGENTA);
        int tx = cx, ty = cy - r / 2 - 10;
        int tx1 = cx - 30, ty1 = cy + 20;
        int tx2 = cx + 30, ty2 = cy + 20;
        g.drawLine(tx, ty, tx1, ty1);
        g.drawLine(tx1, ty1, tx2, ty2);
        g.drawLine(tx2, ty2, tx, ty);
    }

    // ── Scene 1: Bouncing ball ─────────────────────────────────────────────
    private void drawBouncingBall(Graphics g) {
        // Trail: semi-transparent circles shrinking into the past
        for (int i = 8; i >= 1; i--) {
            int tx = ballX - ballDX * i * 2;
            int ty = ballY - ballDY * i * 2;
            int tr = BALL_R - i;
            if (tr < 1) continue;
            int alpha = 0x30 + i * 0x18;
            // Encode brightness into green channel only
            g.setColor(0 | (alpha << 8));
            g.fillArc(tx - tr, ty - tr, tr * 2, tr * 2, 0, 360);
        }

        // Main ball — bright green with highlight
        g.setColor(GREEN);
        g.fillArc(ballX - BALL_R, ballY - BALL_R,
                  BALL_R * 2, BALL_R * 2, 0, 360);
        g.setColor(WHITE);
        g.fillArc(ballX - BALL_R / 3, ballY - BALL_R / 3,
                  BALL_R / 2, BALL_R / 2, 0, 360);

        // Wall outlines
        g.setColor(0xFF224422);
        g.drawRect(0, 0, W - 1, H - 1);

        // Speed readout
        Font f = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        g.setFont(f);
        g.setColor(0xFF006612);
        g.drawString("dx=" + ballDX + " dy=" + ballDY, 6, H - f.getHeight() - 18,
                     Graphics.TOP | Graphics.LEFT);
    }

    // ── Scene 2: Starfield warp ────────────────────────────────────────────
    private void drawStarfield(Graphics g) {
        for (int i = 0; i < STAR_COUNT; i++) {
            int z  = starZ[i];
            if (z <= 0) continue;
            int sx = cx + starX[i] * 256 / z;
            int sy = cy + starY[i] * 256 / z;
            if (sx < 0 || sx >= W || sy < 0 || sy >= H) {
                resetStar(i); continue;
            }
            // Bigger / brighter as z gets small
            int brightness = Math.min(255, (256 - z));
            int col = (brightness << 16) | (brightness << 8) | brightness;
            g.setColor(0xFF000000 | col);
            int size = Math.max(1, (256 - z) / 60);
            if (size <= 1) {
                g.drawLine(sx, sy, sx, sy);
            } else {
                g.fillArc(sx - size, sy - size, size * 2, size * 2, 0, 360);
            }
        }
    }

    // ── Scene 3: Plasma ────────────────────────────────────────────────────
    private void drawPlasma(Graphics g) {
        // Draw every 4th pixel (coarse grid) for speed on slow devices
        int step = 4;
        for (int y = 0; y < H; y += step) {
            for (int x = 0; x < W; x += step) {
                int v = sinLut((x * 2 + tick * 3) % 360)
                      + sinLut((y * 2 + tick * 2) % 360)
                      + sinLut(((x + y) + tick * 4) % 360);
                // v in range [-768..768]; normalise to [0..255]
                int n = (v + 768) * 255 / 1536;
                int r = sinLut((n * 2 + 90)  % 360) * 255 / 256 + 128;
                int gg= sinLut((n * 2 + 210) % 360) * 255 / 256 + 128;
                int b = sinLut((n * 2 + 330) % 360) * 255 / 256 + 128;
                r  = Math.max(0, Math.min(255, r));
                gg = Math.max(0, Math.min(255, gg));
                b  = Math.max(0, Math.min(255, b));
                g.setColor((r << 16) | (gg << 8) | b);
                g.fillRect(x, y, step, step);
            }
        }
    }

    // ── Scene 4: Spectrum bars ─────────────────────────────────────────────
    private void drawBars(Graphics g) {
        // Dark grid
        g.setColor(0xFF111111);
        for (int y = 0; y < H; y += 8) g.drawLine(0, y, W, y);

        int barW = (W - 4) / BAR_COUNT - 2;
        int[] barCols = { RED, ORANGE, YELLOW, GREEN, CYAN,
                          BLUE, MAGENTA, RED, ORANGE, YELLOW };

        for (int i = 0; i < BAR_COUNT; i++) {
            int bx = 2 + i * (barW + 2);
            int bh = barH[i];
            int by = H - 4 - bh;

            // Shadow
            g.setColor(0xFF222222);
            g.fillRect(bx + 2, by + 2, barW, bh);

            // Bar gradient: bright at top, dark at bottom
            g.setColor(barCols[i]);
            g.fillRect(bx, by, barW, bh);

            // Bright cap
            g.setColor(WHITE);
            g.fillRect(bx, by, barW, 3);

            // Dim lower half
            g.setColor(0x88000000 | (barCols[i] & 0x00FFFFFF));
            g.fillRect(bx, by + bh / 2, barW, bh / 2);
        }

        // Floor line
        g.setColor(GREEN);
        g.drawLine(0, H - 4, W, H - 4);
    }

    // ── Scene 5: Tunnel ────────────────────────────────────────────────────
    private void drawTunnel(Graphics g) {
        int rings = 12;
        for (int i = rings; i >= 1; i--) {
            int phase  = (tick * 3 + i * 20) % 360;
            int rw     = (W / 2) * i / rings;
            int rh     = (H / 2) * i / rings;
            int bright = 40 + (i * 18);
            int r      = (sinLut(phase)           + 256) * bright / 512;
            int gg     = (sinLut((phase + 120) % 360) + 256) * bright / 512;
            int b      = (sinLut((phase + 240) % 360) + 256) * bright / 512;
            r  = Math.min(255, r);
            gg = Math.min(255, gg);
            b  = Math.min(255, b);
            g.setColor((r << 16) | (gg << 8) | b);
            g.drawArc(cx - rw, cy - rh, rw * 2, rh * 2, 0, 360);
            // Cross-hairs at each ring
            if (i % 3 == 0) {
                g.drawLine(cx - rw, cy, cx + rw, cy);
                g.drawLine(cx, cy - rh, cx, cy + rh);
            }
        }
        // Centre dot
        g.setColor(WHITE);
        g.fillArc(cx - 3, cy - 3, 6, 6, 0, 360);
    }

    // ── HUD overlay ────────────────────────────────────────────────────────
    private void drawHUD(Graphics g) {
        Font f = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_SMALL);
        g.setFont(f);

        // Scene label top-left
        g.setColor(BLACK);
        g.fillRect(2, 2, f.stringWidth(SCENE_NAMES[scene]) + 8, f.getHeight() + 4);
        g.setColor(GREEN);
        g.drawString(SCENE_NAMES[scene], 6, 4, Graphics.TOP | Graphics.LEFT);

        // Scene counter top-right
        String counter = (scene + 1) + "/" + SCENE_COUNT;
        int cw = f.stringWidth(counter) + 8;
        g.setColor(BLACK);
        g.fillRect(W - cw - 2, 2, cw + 2, f.getHeight() + 4);
        g.setColor(YELLOW);
        g.drawString(counter, W - 6, 4, Graphics.TOP | Graphics.RIGHT);

        // Progress bar for current scene
        int barTotal = W - 4;
        int prog     = ((tick % TICKS_PER_SCENE) * barTotal) / TICKS_PER_SCENE;
        g.setColor(0xFF002200);
        g.fillRect(2, H - 5, barTotal, 3);
        g.setColor(GREEN);
        g.fillRect(2, H - 5, prog, 3);

        // "tap to skip" hint fades in/out
        if (tick % 40 < 20) {
            Font sf = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL);
            g.setFont(sf);
            g.setColor(0xFF004400);
            g.drawString("tap/key=skip  Back=exit", cx, H - 14,
                         Graphics.TOP | Graphics.HCENTER);
        }
    }

    // ── Input ──────────────────────────────────────────────────────────────
    protected void keyPressed(int keyCode) {
        // Commands (Back) are handled by MIDlet via CommandListener.
        // Any other key skips to the next scene.
        scene = (scene + 1) % SCENE_COUNT;
        tick  = 0;
    }

    protected void pointerPressed(int x, int y) {
        scene = (scene + 1) % SCENE_COUNT;
        tick  = 0;
    }

    // ── Trig look-up tables (avoids floating point in inner loops) ─────────
    // Returns sin(degrees) * 256  (integer, range -256..256)
    private static int sinLut(int deg) {
        // Use Math.sin — available in CLDC 1.1 (only pow/log were missing)
        double rad = deg * 3.14159265 / 180.0;
        return (int)(Math.sin(rad) * 256);
    }

    private static int cosLut(int deg) {
        return sinLut((deg + 90) % 360);
    }
}
