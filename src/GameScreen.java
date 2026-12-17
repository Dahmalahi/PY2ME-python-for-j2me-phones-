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

    private final Graphics g;               // the screen
    private Graphics dg;                    // [3.1.1] where gfx_* draws: screen or an off-screen image
    private int dw, dh;                     // size of that target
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
        this.dg = g;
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
        interpreter = new PythonInterpreter(this, this, midlet.runFiles());     // [3.1.1] sandbox aware
        interpreter.setSoundHost(midlet.getSoundManager());
        interpreter.setBundle(midlet.runBundle());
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
        dg.setColor(c);
        dg.fillRect(0, 0, tw(), th());
        dg.setColor(color);
    }

    public void setColor(int c) {
        color = c;
        dg.setColor(c);
    }

    public void fillRect(int x, int y, int w, int h) { dg.fillRect(x, y, w, h); }

    public void drawRect(int x, int y, int w, int h) { dg.drawRect(x, y, w, h); }

    public void fillArc(int x, int y, int w, int h, int start, int arc) { dg.fillArc(x, y, w, h, start, arc); }

    public void drawArc(int x, int y, int w, int h, int start, int arc) { dg.drawArc(x, y, w, h, start, arc); }

    public void drawLine(int x1, int y1, int x2, int y2) { dg.drawLine(x1, y1, x2, y2); }

    public void drawString(String s, int x, int y) {
        dg.setFont(textFont);
        dg.drawString(s, x, y, Graphics.TOP | Graphics.LEFT);
    }

    public int stringWidth(String s) { return textFont.stringWidth(s); }

    public int fontHeight() { return textFont.getHeight(); }

    public void drawPixel(int x, int y, int c) {
        dg.setColor(c);
        dg.drawLine(x, y, x, y);
        dg.setColor(color);
    }

    public void setClip(int x, int y, int w, int h) { dg.setClip(x, y, w, h); }

    public void resetClip() { dg.setClip(0, 0, tw(), th()); }

    public int width() { return tw(); }

    public int height() { return th(); }

    // ---- [3.1.1] triangles, off-screen images, drawing target ----

    private int tw() { return dg == g ? getWidth() : dw; }

    private int th() { return dg == g ? getHeight() : dh; }

    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        dg.fillTriangle(x1, y1, x2, y2, x3, y3);
    }

    public int newImage(int w, int h) {
        if (w < 1 || h < 1 || w > 1024 || h > 1024) return -1;
        try {
            Image img = Image.createImage(w, h);
            Graphics ig = img.getGraphics();
            ig.setColor(0);
            ig.fillRect(0, 0, w, h);
            images.addElement(img);
            return images.size() - 1;
        } catch (OutOfMemoryError e) {
            return -1;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    public int copyImage(int id) {
        if (id < 0 || id >= images.size() || images.elementAt(id) == null) return -1;
        Image src = (Image) images.elementAt(id);
        int n = newImage(src.getWidth(), src.getHeight());
        if (n < 0) return -1;
        ((Image) images.elementAt(n)).getGraphics().drawImage(src, 0, 0, Graphics.TOP | Graphics.LEFT);
        return n;
    }

    public void freeImage(int id) {
        if (id < 0 || id >= images.size()) return;
        if (images.elementAt(id) == null) return;
        if (dg != g && images.elementAt(id) != null && dw > 0) {
            // freeing the current target: go back to the screen first
            setTarget(-1);
        }
        images.setElementAt(null, id);
    }

    public javax.microedition.lcdui.Graphics graphics() { return dg; }

    public int[] imageRGB(int id) {
        if (id < 0 || id >= images.size() || images.elementAt(id) == null) return null;
        Image im = (Image) images.elementAt(id);
        int w = im.getWidth(), h = im.getHeight();
        try {
            int[] p = new int[w * h];
            im.getRGB(p, 0, w, 0, 0, w, h);
            return p;
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    public void drawRGB(int[] argb, int x, int y, int w, int h) {
        dg.drawRGB(argb, 0, w, x, y, w, h, true);
    }

    private final Hashtable iconIds = new Hashtable();          // "icon:size:color" -> image id

    public int iconImage(int icon, int size, int color) {
        if (icon < 0 || icon >= Theme.iconCount()) return -1;
        if (size < 8) size = 8;
        if (size > 128) size = 128;
        String k = icon + ":" + size + ":" + color;
        Integer have = (Integer) iconIds.get(k);
        if (have != null && have.intValue() < images.size() && images.elementAt(have.intValue()) != null) return have.intValue();
        try {
            images.addElement(Theme.icon(icon, size, color));
            iconIds.put(k, new Integer(images.size() - 1));
            return images.size() - 1;
        } catch (RuntimeException e) {
            return -1;
        } catch (OutOfMemoryError e) {
            return -1;
        }
    }

    public void setTarget(int id) {
        if (id < 0 || id >= images.size() || images.elementAt(id) == null) {
            dg = g;
            dg.setColor(color);
            return;
        }
        Image img = (Image) images.elementAt(id);
        if (!img.isMutable()) return;                 // loaded images cannot be drawn on: use copyImage
        dg = img.getGraphics();
        dw = img.getWidth();
        dh = img.getHeight();
        dg.setColor(color);
    }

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
            FileManager fm = midlet.runFiles();              // [3.1.1] package assets live in the sandbox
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
        return (id < 0 || id >= images.size() || images.elementAt(id) == null) ? 0 : ((Image) images.elementAt(id)).getWidth();
    }

    public int imageHeight(int id) {
        return (id < 0 || id >= images.size() || images.elementAt(id) == null) ? 0 : ((Image) images.elementAt(id)).getHeight();
    }

    public void drawImage(int id, int x, int y) {
        if (id < 0 || id >= images.size() || images.elementAt(id) == null) return;
        dg.drawImage((Image) images.elementAt(id), x, y, Graphics.TOP | Graphics.LEFT);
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
        dg = g;                                        // [3.1.1] a frame is always presented from the screen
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
