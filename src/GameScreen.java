import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.GameCanvas;

/**
 * Full-screen canvas for Game Mode. The script runs on its own thread; every
 * gfx_repaint() flushes the off-screen buffer and sleeps just long enough to
 * hold the configured frame rate.
 *
 * Keys: Canvas game actions are tracked in a bit mask (bit n = game action n),
 * so gfx_key_pressed(Canvas.LEFT) and gfx_key_held(GameCanvas.LEFT_PRESSED)
 * both work, and raw key codes (e.g. 48 for '0') are tracked as well.
 */
public class GameScreen extends GameCanvas
        implements PythonInterpreter.OutputListener, PythonInterpreter.GfxHost, Runnable {

    private static final long OVERLAY_MS = 2000L;

    private final PythonIDE midlet;
    private final String code;
    private final long frameMs;

    private PythonInterpreter interpreter;
    private volatile boolean running = false;
    private volatile boolean finished = false;

    private final Graphics g;
    private int color = 0xFFFFFF;
    private final Font textFont = Font.getDefaultFont();   // font used by gfx_text

    // input
    private volatile int actionBits = 0;
    private final Hashtable keysDown = new Hashtable();
    private volatile int ptrX = 0;
    private volatile int ptrY = 0;
    private volatile boolean ptrDown = false;

    private final Vector images = new Vector();

    // overlay (print output while running, final status when finished)
    private volatile String overlay = null;
    private volatile long overlayUntil = 0;
    private volatile boolean failed = false;

    // fps / pause
    private int frames = 0;
    private int fps = 0;
    private long fpsWindow = System.currentTimeMillis();
    private volatile boolean showFps = false;
    private final Object pauseLock = new Object();
    private volatile boolean paused = false;

    private final Command backCmd = new Command("Back", Command.BACK, 1);
    private final Command stopCmd = new Command("Stop", Command.STOP, 2);
    private Command pauseCmd = new Command("Pause", Command.SCREEN, 3);
    private Command fpsCmd = new Command("Show FPS", Command.SCREEN, 4);

    public GameScreen(PythonIDE midlet, String code, int targetFps) {
        super(false);
        this.midlet = midlet;
        this.code = code;
        this.frameMs = 1000L / Math.max(5, targetFps);
        this.g = getGraphics();
        setFullScreenMode(true);
        addCommand(stopCmd);
        addCommand(backCmd);
        addCommand(pauseCmd);
        addCommand(fpsCmd);
        setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == stopCmd || c == backCmd) {
                    stop();
                    GameScreen.this.midlet.showEditor();
                } else if (c == pauseCmd) {
                    togglePause();
                } else if (c == fpsCmd) {
                    showFps = !showFps;
                }
            }
        });
    }

    // ---- lifecycle ------------------------------------------------------------

    public void start() {
        if (running) return;
        running = true;
        interpreter = new PythonInterpreter(this, this, midlet.getFileManager());
        interpreter.setSoundHost(midlet.getSoundManager());
        Thread t = new Thread(this);
        t.setPriority(Thread.NORM_PRIORITY);
        t.start();
    }

    public void stop() {
        running = false;
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
        if (interpreter != null) interpreter.stop();
    }

    public void run() {
        try {
            interpreter.execute(code);
        } catch (RuntimeException e) {
            failed = true;
            overlay = "[ERR] " + e;
        }
        boolean wasStopped = !running;
        running = false;
        finished = true;
        if (wasStopped) return;
        if (!failed) overlay = "[Done] press Back";
        paintFinal();
    }

    // ---- keys / pointer ------------------------------------------------------

    private void keyDownEvent(int keyCode) {
        keysDown.put(new Integer(keyCode), Boolean.TRUE);
        int ga = 0;
        try {
            ga = getGameAction(keyCode);
        } catch (IllegalArgumentException e) {
            ga = 0;
        }
        if (ga != 0) actionBits |= (1 << ga);
    }

    protected void keyPressed(int keyCode) { keyDownEvent(keyCode); }

    protected void keyRepeated(int keyCode) { keyDownEvent(keyCode); }

    protected void keyReleased(int keyCode) {
        keysDown.remove(new Integer(keyCode));
        int ga = 0;
        try {
            ga = getGameAction(keyCode);
        } catch (IllegalArgumentException e) {
            ga = 0;
        }
        if (ga != 0) actionBits &= ~(1 << ga);
    }

    protected void pointerPressed(int x, int y) { ptrX = x; ptrY = y; ptrDown = true; }

    protected void pointerDragged(int x, int y) { ptrX = x; ptrY = y; }

    protected void pointerReleased(int x, int y) { ptrX = x; ptrY = y; ptrDown = false; }

    // ---- OutputListener --------------------------------------------------------

    public void onOutput(String line) {
        overlay = line;
        overlayUntil = System.currentTimeMillis() + OVERLAY_MS;
    }

    public void onError(String line) {
        failed = true;
        overlay = line;
        overlayUntil = Long.MAX_VALUE;
    }

    public String onInput(String prompt) {
        return "";                                  // no text input while drawing
    }

    // ---- GfxHost ------------------------------------------------------------------

    public void clear(int c) {
        g.setColor(c);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(color);
    }

    public void setColor(int c) {
        color = c;
        g.setColor(c);
    }

    public void fillRect(int x, int y, int w, int h) { g.fillRect(x, y, w, h); }

    public void drawRect(int x, int y, int w, int h) { g.drawRect(x, y, w, h); }

    public void fillArc(int x, int y, int w, int h, int start, int arc) { g.fillArc(x, y, w, h, start, arc); }

    public void drawArc(int x, int y, int w, int h, int start, int arc) { g.drawArc(x, y, w, h, start, arc); }

    public void drawLine(int x1, int y1, int x2, int y2) { g.drawLine(x1, y1, x2, y2); }

    public void drawString(String s, int x, int y) {
        g.setFont(textFont);
        g.drawString(s, x, y, Graphics.TOP | Graphics.LEFT);
    }

    public int stringWidth(String s) { return textFont.stringWidth(s); }

    public int fontHeight() { return textFont.getHeight(); }

    public void drawPixel(int x, int y, int c) {
        g.setColor(c);
        g.drawLine(x, y, x, y);
        g.setColor(color);
    }

    public void setClip(int x, int y, int w, int h) { g.setClip(x, y, w, h); }

    public void resetClip() { g.setClip(0, 0, getWidth(), getHeight()); }

    public int width() { return getWidth(); }

    public int height() { return getHeight(); }

    public int keyStates() { return actionBits; }

    /** 1..12 = Canvas game action, anything else = raw key code. */
    public boolean keyDown(int code) {
        if (code >= 1 && code <= 12) return (actionBits & (1 << code)) != 0;
        return keysDown.containsKey(new Integer(code));
    }

    public int pointerX() { return ptrX; }

    public int pointerY() { return ptrY; }

    public boolean pointerDown() { return ptrDown; }

    /**
     * gfx_load_image / pygame.image.load. "/name.png" is looked up in the JAR first;
     * any other name is looked up on storage first (relative to the storage folder, or
     * an absolute path such as "e:/pics/hero.png"), then in the JAR.
     */
    public int loadImage(String path) {
        Image img = readImage(path);
        if (img == null) return -1;
        images.addElement(img);
        return images.size() - 1;
    }

    private Image readImage(String path) {
        if (path == null || path.length() == 0) return null;
        boolean jarFirst = path.startsWith("/");
        Image img = null;
        if (jarFirst) img = jarImage(path);
        if (img == null) {
            FileManager fm = midlet.getFileManager();
            byte[] data = (fm != null) ? fm.readBytes(path) : null;
            if (data != null) {
                try {
                    img = Image.createImage(data, 0, data.length);
                } catch (Exception e) {
                    ignore(e);                       // not an image the phone can decode
                } catch (OutOfMemoryError e) {
                    img = null;
                }
            }
        }
        if (img == null && !jarFirst) img = jarImage("/" + path);
        return img;
    }

    private static Image jarImage(String resource) {
        try {
            return Image.createImage(resource);
        } catch (Exception e) {
            return null;
        }
    }

    public int imageWidth(int id) {
        return (id < 0 || id >= images.size()) ? 0 : ((Image) images.elementAt(id)).getWidth();
    }

    public int imageHeight(int id) {
        return (id < 0 || id >= images.size()) ? 0 : ((Image) images.elementAt(id)).getHeight();
    }

    public void drawImage(int id, int x, int y) {
        if (id < 0 || id >= images.size()) return;
        g.drawImage((Image) images.elementAt(id), x, y, Graphics.TOP | Graphics.LEFT);
    }

    /** gfx_repaint(): show the frame, then wait for the rest of the frame budget. */
    public void present() {
        synchronized (pauseLock) {
            while (paused && running) {
                paintPaused();
                try { pauseLock.wait(200); } catch (InterruptedException e) { ignore(e); }
            }
        }
        if (!running) return;
        long start = System.currentTimeMillis();

        frames++;
        long win = start - fpsWindow;
        if (win >= 500) {
            fps = (int) (frames * 1000L / win);
            frames = 0;
            fpsWindow = start;
        }
        if (overlay != null) {
            if (start < overlayUntil) paintBar(overlay);
            else overlay = null;
        }
        if (showFps) paintFps();
        g.setClip(0, 0, getWidth(), getHeight());
        flushGraphics();

        long left = frameMs - (System.currentTimeMillis() - start);
        if (left > 0) {
            try { Thread.sleep(left); } catch (InterruptedException e) { ignore(e); }
        }
    }

    // ---- drawing helpers ---------------------------------------------------------------

    /** Dark box with the message word-wrapped over up to 6 lines at the bottom. */
    private void paintBar(String msg) {
        int w = getWidth();
        int h = getHeight();
        Font f = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        g.setFont(f);
        Vector lines = wrap(msg, f, w - 6);
        int maxLines = 6;
        int first = Math.max(0, lines.size() - maxLines);
        int n = lines.size() - first;
        int lh = f.getHeight();
        int boxH = n * lh + 4;
        g.setClip(0, 0, w, h);
        g.setColor(0x000000);
        g.fillRect(0, h - boxH, w, boxH);
        g.setColor(failed ? 0xFF6060 : 0xFFFFFF);
        for (int i = 0; i < n; i++) {
            g.drawString((String) lines.elementAt(first + i), 3, h - boxH + 2 + i * lh, Graphics.TOP | Graphics.LEFT);
        }
        g.setColor(color);
    }

    private static Vector wrap(String s, Font f, int width) {
        Vector out = new Vector();
        int start = 0;
        int n = s.length();
        while (start < n) {
            int end = start;
            int lastSpace = -1;
            while (end < n && s.charAt(end) != '\n' && f.substringWidth(s, start, end - start + 1) <= width) {
                if (s.charAt(end) == ' ') lastSpace = end;
                end++;
            }
            if (end < n && s.charAt(end) != '\n' && lastSpace > start) end = lastSpace;
            if (end == start) end = start + 1;
            out.addElement(s.substring(start, end));
            start = end;
            if (start < n && (s.charAt(start) == ' ' || s.charAt(start) == '\n')) start++;
        }
        if (out.size() == 0) out.addElement("");
        return out;
    }

    private void paintFps() {
        Font f = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL);
        g.setFont(f);
        String t = "FPS " + fps;
        int tw = f.stringWidth(t);
        int w = getWidth();
        g.setColor(0x000000);
        g.fillRect(w - tw - 6, 0, tw + 6, f.getHeight() + 2);
        g.setColor(0x00FF00);
        g.drawString(t, w - tw - 3, 1, Graphics.TOP | Graphics.LEFT);
        g.setColor(color);
    }

    private void paintPaused() {
        int w = getWidth();
        int h = getHeight();
        Font f = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE);
        g.setClip(0, 0, w, h);
        g.setColor(0x000000);
        g.fillRect(0, 0, w, h);
        g.setColor(0xFFFFFF);
        g.setFont(f);
        g.drawString("PAUSED", (w - f.stringWidth("PAUSED")) / 2, h / 2 - f.getHeight() / 2, Graphics.TOP | Graphics.LEFT);
        flushGraphics();
    }

    /** Called once the script ended: leave the last frame plus the status box on screen. */
    private void paintFinal() {
        if (overlay != null) paintBar(overlay);
        flushGraphics();
    }

    private void togglePause() {
        synchronized (pauseLock) {
            paused = !paused;
            removeCommand(pauseCmd);
            pauseCmd = new Command(paused ? "Resume" : "Pause", Command.SCREEN, 3);
            addCommand(pauseCmd);
            if (!paused) pauseLock.notifyAll();
        }
    }

    /** Failure here is harmless by design (best-effort operation). */
    private static void ignore(Exception e) {
        // nothing to do
    }
}
