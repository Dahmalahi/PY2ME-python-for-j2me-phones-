import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;

/**
 * SplashScreen – Dash Animation V2
 *
 * Animation sequence (runs on a background thread):
 *   Phase 0  – Black screen, horizontal "dash" lines sweep in from left/right
 *   Phase 1  – Dashes converge to center, form the "[ ]" brackets
 *   Phase 2  – Title text "Python IDE" types in character-by-character
 *   Phase 3  – Subtitle "v2.0  J2ME Edition" fades in via stipple flicker
 *   Phase 4  – Dev name flashes in with a scan-line wipe
 *   Phase 5  – Hold, then notify MIDlet to continue
 */
public class SplashScreen extends Canvas implements Runnable {

    private PythonIDE midlet;
    private String    devName;

    // Animation state
    private int  phase     = 0;
    private int  tick      = 0;
    private boolean running = true;

    // Phase durations in ticks (each tick ~40 ms → 25 fps)
    private static final int PH0_TICKS = 18;   // dash sweep
    private static final int PH1_TICKS = 15;   // dash converge
    private static final int PH2_TICKS = 22;   // type title
    private static final int PH3_TICKS = 20;   // subtitle flicker
    private static final int PH4_TICKS = 18;   // dev name scan
    private static final int PH5_TICKS = 30;   // hold

    // Dash data
    private int   numDashes  = 6;
    private int[] dashX;        // current x positions
    private int[] dashLen;      // lengths
    private int[] dashY;        // y positions
    private boolean[] dashRight; // direction

    // Title type-in
    private static final String TITLE_STR = "Python IDE";
    private int typePos = 0;

    // Subtitle flicker
    private static final String SUBTITLE = "v2.0  J2ME Edition";
    private boolean[] subFlicker;

    // Bracket animation
    private int bracketWidth = 0;

    // Screen dims
    private int W, H, cx, cy;

    // Colors  (monochrome-green terminal aesthetic)
    private static final int BG      = 0xFF000000;
    private static final int GREEN   = 0xFF00FF41;
    private static final int DKGREEN = 0xFF003B00;
    private static final int WHITE   = 0xFFFFFFFF;
    private static final int GREY    = 0xFF444444;

    public SplashScreen(PythonIDE midlet, String devName) {
        this.midlet  = midlet;
        this.devName = (devName != null && devName.length() > 0)
                       ? devName : null;
        W  = getWidth();
        H  = getHeight();
        cx = W / 2;
        cy = H / 2;

        setFullScreenMode(true);
        initDashes();
        initSubFlicker();
    }

    private void initDashes() {
        numDashes = 7;
        dashX     = new int[numDashes];
        dashLen   = new int[numDashes];
        dashY     = new int[numDashes];
        dashRight = new boolean[numDashes];

        int spacing = H / (numDashes + 1);
        for (int i = 0; i < numDashes; i++) {
            dashY[i]     = spacing * (i + 1);
            dashLen[i]   = 8 + (i % 3) * 6;
            dashRight[i] = (i % 2 == 0);
            dashX[i]     = dashRight[i] ? -dashLen[i] : W;
        }
    }

    private void initSubFlicker() {
        subFlicker = new boolean[SUBTITLE.length()];
        for (int i = 0; i < subFlicker.length; i++) {
            subFlicker[i] = false;
        }
    }

    public void startAnimation() {
        Thread t = new Thread(this);
        t.start();
    }

    // ── Animation loop ─────────────────────────────────────────────────────
    public void run() {
        while (running) {
            tick++;
            updatePhase();
            repaint();
            serviceRepaints();
            try { Thread.sleep(40); } catch (InterruptedException e) {}
        }
        midlet.onSplashDone();
    }

    private void updatePhase() {
        switch (phase) {
            case 0: updatePhase0(); break;
            case 1: updatePhase1(); break;
            case 2: updatePhase2(); break;
            case 3: updatePhase3(); break;
            case 4: updatePhase4(); break;
            case 5: updatePhase5(); break;
        }
    }

    private void updatePhase0() {
        // Dashes sweep in from edges
        for (int i = 0; i < numDashes; i++) {
            int speed = 3 + (i % 3) * 2;
            if (dashRight[i]) {
                dashX[i] += speed;
            } else {
                dashX[i] -= speed;
            }
        }
        if (tick >= PH0_TICKS) {
            phase = 1; tick = 0;
        }
    }

    private void updatePhase1() {
        // Dashes converge to center
        for (int i = 0; i < numDashes; i++) {
            int targetX = dashRight[i] ? cx - 20 : cx + 20;
            dashX[i] += (targetX - dashX[i]) / 3;
        }
        bracketWidth = (int)(cx * 0.4f * tick / PH1_TICKS);
        if (tick >= PH1_TICKS) {
            phase = 2; tick = 0; typePos = 0;
        }
    }

    private void updatePhase2() {
        // Type in title, 1 char every ~2 ticks
        typePos = (tick * TITLE_STR.length()) / PH2_TICKS;
        if (typePos > TITLE_STR.length()) typePos = TITLE_STR.length();
        if (tick >= PH2_TICKS) {
            typePos = TITLE_STR.length();
            phase = 3; tick = 0;
        }
    }

    private void updatePhase3() {
        // Flicker subtitle chars on randomly
        int numOn = (tick * SUBTITLE.length()) / PH3_TICKS;
        // probabilistic flicker: each off char has 30% chance per tick
        for (int i = 0; i < subFlicker.length; i++) {
            if (!subFlicker[i] && (i <= numOn || (tick % 3 == i % 3))) {
                subFlicker[i] = true;
            }
        }
        if (tick >= PH3_TICKS) {
            for (int i = 0; i < subFlicker.length; i++) subFlicker[i] = true;
            phase = 4; tick = 0;
        }
    }

    private void updatePhase4() {
        // Dev-name scan line wipe (no-op if no name)
        if (tick >= PH4_TICKS) {
            phase = 5; tick = 0;
        }
    }

    private void updatePhase5() {
        if (tick >= PH5_TICKS) {
            running = false;
        }
    }

    // ── Paint ──────────────────────────────────────────────────────────────
    protected void paint(Graphics g) {
        // Background
        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        // Scan-line overlay (every other row slightly brighter)
        g.setColor(0xFF001800);
        for (int y = 0; y < H; y += 2) {
            g.drawLine(0, y, W, y);
        }

        drawBorder(g);

        if (phase >= 0) drawDashes(g);
        if (phase >= 1) drawBrackets(g);
        if (phase >= 2) drawTitle(g);
        if (phase >= 3) drawSubtitle(g);
        if (phase >= 4) drawDevName(g);

        drawCursor(g);
        drawVersion(g);
    }

    private void drawBorder(Graphics g) {
        // Corner brackets around screen
        g.setColor(DKGREEN);
        int m = 4;
        int arm = 10;
        // TL
        g.drawLine(m, m, m + arm, m);
        g.drawLine(m, m, m, m + arm);
        // TR
        g.drawLine(W - m, m, W - m - arm, m);
        g.drawLine(W - m, m, W - m, m + arm);
        // BL
        g.drawLine(m, H - m, m + arm, H - m);
        g.drawLine(m, H - m, m, H - m - arm);
        // BR
        g.drawLine(W - m, H - m, W - m - arm, H - m);
        g.drawLine(W - m, H - m, W - m, H - m - arm);
    }

    private void drawDashes(Graphics g) {
        for (int i = 0; i < numDashes; i++) {
            int alpha = (i % 2 == 0) ? 0xFF00FF41 : 0xFF006620;
            g.setColor(alpha);
            int x1 = dashX[i];
            int x2 = dashX[i] + (dashRight[i] ? dashLen[i] : -dashLen[i]);
            int y  = dashY[i];
            // Draw thick dash (3px)
            g.drawLine(x1, y - 1, x2, y - 1);
            g.drawLine(x1, y,     x2, y);
            g.drawLine(x1, y + 1, x2, y + 1);
        }
    }

    private void drawBrackets(Graphics g) {
        if (phase < 1) return;
        g.setColor(GREEN);
        int bw = (phase == 1) ? bracketWidth : (int)(cx * 0.38f);
        int bh = 28;
        int by = cy - 26;
        int bx = cx - bw;
        int ex = cx + bw;

        // Left bracket  [
        int thick = 2;
        for (int t = 0; t < thick; t++) {
            g.drawLine(bx + t,      by,      bx + t,      by + bh); // vert
            g.drawLine(bx + t,      by,      bx + t + 6,  by);      // top arm
            g.drawLine(bx + t,      by + bh, bx + t + 6,  by + bh); // bot arm
        }
        // Right bracket  ]
        for (int t = 0; t < thick; t++) {
            g.drawLine(ex - t,      by,      ex - t,      by + bh);
            g.drawLine(ex - t,      by,      ex - t - 6,  by);
            g.drawLine(ex - t,      by + bh, ex - t - 6,  by + bh);
        }
    }

    private void drawTitle(Graphics g) {
        if (typePos <= 0) return;
        Font f = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_LARGE);
        g.setFont(f);
        g.setColor(GREEN);

        String shown = TITLE_STR.substring(0, typePos);
        int tw = f.stringWidth(shown);
        int tx = cx - f.stringWidth(TITLE_STR) / 2;
        int ty = cy - f.getHeight() / 2 - 4;
        g.drawString(shown, tx, ty, Graphics.TOP | Graphics.LEFT);

        // Blinking cursor after typed text
        if (phase == 2 && (tick % 4 < 2)) {
            g.setColor(WHITE);
            g.fillRect(tx + tw + 1, ty, 2, f.getHeight());
        }
    }

    private void drawSubtitle(Graphics g) {
        Font f = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        g.setFont(f);
        int ty = cy + 14;
        int totalW = f.stringWidth(SUBTITLE);
        int tx = cx - totalW / 2;

        for (int i = 0; i < SUBTITLE.length(); i++) {
            if (subFlicker[i]) {
                g.setColor(DKGREEN);
                // flicker: briefly brighter
                int color = ((phase == 3) && (tick % 5 == i % 5))
                    ? WHITE : 0xFF00CC33;
                g.setColor(color);
            } else {
                continue;
            }
            char c  = SUBTITLE.charAt(i);
            int  cw = f.charWidth(c);
            g.drawChar(c, tx, ty, Graphics.TOP | Graphics.LEFT);
            tx += cw;
        }
    }

    private void drawDevName(Graphics g) {
        if (devName == null) return;
        Font f = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_ITALIC, Font.SIZE_SMALL);
        g.setFont(f);

        String label = ">> " + devName + " <<";
        int    tw    = f.stringWidth(label);

        // Scan-line wipe: reveal chars from left based on tick
        int revealX;
        if (phase == 4) {
            revealX = (W * tick) / PH4_TICKS;
        } else {
            revealX = W;
        }

        int tx = cx - tw / 2;
        int ty = cy + 30;

        // Dim background strip
        g.setColor(DKGREEN);
        g.fillRect(tx - 4, ty - 1, tw + 8, f.getHeight() + 2);

        // Clip-draw left portion
        g.setColor(GREEN);
        int x = tx;
        for (int i = 0; i < label.length(); i++) {
            if (x > tx + revealX - tx) break;
            char c = label.charAt(i);
            g.drawChar(c, x, ty, Graphics.TOP | Graphics.LEFT);
            x += f.charWidth(c);
        }
    }

    private void drawCursor(Graphics g) {
        // Bottom-right blinking terminal cursor
        if (tick % 6 < 3) {
            g.setColor(GREEN);
            g.fillRect(W - 14, H - 12, 8, 2);
        }
    }

    private void drawVersion(Graphics g) {
        Font f = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        g.setFont(f);
        g.setColor(GREY);
        String v = "MIDP2.0/CLDC1.1";
        g.drawString(v, W - f.stringWidth(v) - 4, H - f.getHeight() - 2,
                     Graphics.TOP | Graphics.LEFT);
    }

    // ── Key input – skip splash ────────────────────────────────────────────
    protected void keyPressed(int keyCode) {
        running = false;
    }

    protected void pointerPressed(int x, int y) {
        running = false;
    }
}
