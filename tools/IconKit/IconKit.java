import java.util.Hashtable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * PY2ME IconKit: the PY2ME icons for ANY MIDP 2.0 / CLDC 1.1 application.
 *
 * Setup: copy IconKit.java into your source folder and the icons/ folder into your JAR resources
 * (so that "/icons/play.png" exists). Then:
 *
 *     Image ic = IconKit.get("play", 24, 0xFFFFFF);          // tinted, cached
 *     IconKit.draw(g, "sdcard", x, y, 32, 0x4FC3F7);          // draw on a Graphics
 *     String[] all = IconKit.names();
 *
 * The icons are white masks: the colour you pass tints them (alpha is kept, smooth scaling).
 * "python" keeps its own colours when color = -1. Unknown names give a plain square, never an exception.
 */
public final class IconKit {
    private IconKit() { }

    private static final String[] NAMES = {
        "python", "edit", "new", "open", "examples", "files", "storage", "settings", "help", "info", "exit",
        "file", "folder", "up", "play", "save", "sound", "check", "trash", "add", "find", "undo", "code", "home",
        "blocks", "package", "runner", "cloud", "globe", "game", "app", "user", "sdcard"
    };

    private static final Hashtable CACHE = new Hashtable();
    private static final Hashtable BASE = new Hashtable();
    private static int maxCache = 140;

    /** Names of all icons. */
    public static String[] names() {
        String[] a = new String[NAMES.length];
        System.arraycopy(NAMES, 0, a, 0, a.length);
        return a;
    }

    public static int count() { return NAMES.length; }

    /** Number of cached images kept before the cache is emptied (default 140). */
    public static void setMaxCache(int n) { maxCache = n < 8 ? 8 : n; }

    /** Tinted icon of size x size pixels. Cached: calling it every frame is fine. */
    public static synchronized Image get(String name, int size, int color) {
        String n = name == null ? "" : name.trim().toLowerCase();
        if (size < 4) size = 4;
        if (size > 256) size = 256;
        if (n.equals("python")) color = -1;
        String k = n + ":" + size + ":" + color;
        Image im = (Image) CACHE.get(k);
        if (im == null) {
            if (CACHE.size() >= maxCache) CACHE.clear();
            im = make(n, size, color);
            CACHE.put(k, im);
        }
        return im;
    }

    /** Draws an icon with its top-left corner at (x, y). */
    public static void draw(Graphics g, String name, int x, int y, int size, int color) {
        g.drawImage(get(name, size, color), x, y, Graphics.TOP | Graphics.LEFT);
    }

    /** Frees the cached images (call when memory is tight). */
    public static synchronized void clearCache() {
        CACHE.clear();
        BASE.clear();
    }

    private static Image base(String n) {
        Object o = BASE.get(n);
        if (o == null) {
            try {
                o = Image.createImage("/icons/" + n + ".png");
            } catch (Exception e) {
                o = "missing";
            }
            BASE.put(n, o);
        }
        return o instanceof Image ? (Image) o : null;
    }

    private static Image make(String n, int size, int tint) {
        Image src = base(n);
        int[] out = new int[size * size];
        if (src == null) {
            int c = (tint < 0 ? 0x3776AB : tint) | 0xFF000000;
            for (int i = 0; i < out.length; i++) out[i] = c;
        } else {
            int sw = src.getWidth(), sh = src.getHeight();
            int[] px = new int[sw * sh];
            src.getRGB(px, 0, sw, 0, 0, sw, sh);
            for (int y = 0; y < size; y++) {
                int y0 = y * sh / size;
                int y1 = Math.max(y0 + 1, (y + 1) * sh / size);
                for (int x = 0; x < size; x++) {
                    int x0 = x * sw / size;
                    int x1 = Math.max(x0 + 1, (x + 1) * sw / size);
                    long a = 0, r = 0, gg = 0, b = 0;
                    int cnt = 0;
                    for (int yy = y0; yy < y1 && yy < sh; yy++) {
                        for (int xx = x0; xx < x1 && xx < sw; xx++) {
                            int p = px[yy * sw + xx];
                            int pa = (p >>> 24) & 255;
                            a += pa;
                            r += ((p >> 16) & 255) * pa;
                            gg += ((p >> 8) & 255) * pa;
                            b += (p & 255) * pa;
                            cnt++;
                        }
                    }
                    int alpha = cnt == 0 ? 0 : (int) (a / cnt);
                    int rgb;
                    if (tint >= 0) rgb = tint & 0xFFFFFF;
                    else if (a > 0) rgb = ((int) (r / a) << 16) | ((int) (gg / a) << 8) | (int) (b / a);
                    else rgb = 0;
                    out[y * size + x] = (alpha << 24) | rgb;
                }
            }
        }
        try {
            return Image.createRGBImage(out, size, size, true);
        } catch (Throwable e) {
            return Image.createImage(size, size);
        }
    }
}
