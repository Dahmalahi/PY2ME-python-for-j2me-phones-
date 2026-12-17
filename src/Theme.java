import java.util.Hashtable;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Look of the whole app: the Python palette (blue, yellow, white), fonts, small
 * drawing helpers, and the icon cache.
 *
 * Icons are real PNG files in the JAR (res/icons/NAME.png): Material Design icons as
 * white masks on transparency, and the Python logo in colour. A mask is loaded once,
 * then tinted and scaled to the size asked for; every (icon, size, colour) result is
 * kept in a cache, so painting a list never decodes or scales anything twice.
 */
final class Theme {
    private Theme() { }

    // ---- palette ------------------------------------------------------------
    static final int BLUE = 0x306998;
    static final int BLUE_DARK = 0x1E4569;
    static final int BLUE_LIGHT = 0x8CC3F0;
    static final int BLUE_PALE = 0xE8F1FA;
    static final int YELLOW = 0xFFD43B;
    static final int YELLOW_SOFT = 0xFFF1B3;
    static final int WHITE = 0xFFFFFF;
    static final int INK = 0x17283A;
    static final int GREY = 0x6F8196;
    static final int LINE = 0xD5DEE8;
    // code editor
    static final int CODE_BG = 0x14202D;
    static final int CODE_LINE = 0x1D2E41;
    static final int CODE_GUTTER = 0x0F1823;
    static final int C_TEXT = 0xFFFFFF;
    static final int C_KEYWORD = 0xFFD43B;
    static final int C_BUILTIN = 0x8CC3F0;
    static final int C_STRING = 0xFFF1B3;
    static final int C_NUMBER = 0x6CB6FF;
    static final int C_COMMENT = 0x6F8196;
    static final int C_OP = 0xB8D4EE;

    // ---- fonts ----------------------------------------------------------------
    static final Font SMALL = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);
    static final Font BOLD = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_SMALL);
    static final Font TITLE = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
    static final Font MONO = Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL);

    // ---- icon ids -----------------------------------------------------------
    static final int I_PYTHON = 0, I_EDIT = 1, I_NEW = 2, I_OPEN = 3, I_EXAMPLES = 4, I_FILES = 5;
    static final int I_STORAGE = 6, I_SETTINGS = 7, I_HELP = 8, I_INFO = 9, I_EXIT = 10, I_FILE = 11;
    static final int I_FOLDER = 12, I_UP = 13, I_PLAY = 14, I_SAVE = 15, I_SOUND = 16, I_CHECK = 17;
    static final int I_TRASH = 18, I_ADD = 19, I_FIND = 20, I_UNDO = 21, I_CODE = 22, I_HOME = 23;
    // [3.1.1] new icons
    static final int I_BLOCKS = 24, I_PACKAGE = 25, I_RUNNER = 26, I_CLOUD = 27, I_GLOBE = 28, I_GAME = 29;
    static final int I_APP = 30, I_USER = 31, I_SDCARD = 32;
    static final int I_COUNT = 33;

    /** File names in /icons/, indexed by icon id. */
    private static final String[] NAMES = {
        "python", "edit", "new", "open", "examples", "files", "storage", "settings", "help", "info", "exit",
        "file", "folder", "up", "play", "save", "sound", "check", "trash", "add", "find", "undo", "code", "home",
        "blocks", "package", "runner", "cloud", "globe", "game", "app", "user", "sdcard"
    };

    private static final Hashtable CACHE = new Hashtable();       // "id:size:colour" -> scaled icon
    private static final Image[] BASE = new Image[I_COUNT];       // decoded PNGs, loaded on first use
    private static final boolean[] TRIED = new boolean[I_COUNT];

    // ---- [3.1.1] icon API (used by icon_* in Python scripts) ----

    static int iconCount() { return I_COUNT; }

    /** Icon file name by index, or null. */
    static String iconName(int id) { return (id < 0 || id >= I_COUNT) ? null : NAMES[id]; }

    /** Index of an icon name ("play", "sdcard"...), -1 when unknown. */
    static int iconId(String name) {
        if (name == null) return -1;
        String n = name.trim().toLowerCase();
        for (int i = 0; i < I_COUNT; i++) if (NAMES[i].equals(n)) return i;
        return -1;
    }

    /** Icon size that suits the screen width (list rows). */
    static int iconSize(int screenWidth) {
        int s = screenWidth / 9;
        if (s < 16) s = 16;
        if (s > 40) s = 40;
        return s;
    }

    /**
     * Cached icon. `color` tints the white Material masks; the Python logo keeps its own colours.
     * Missing PNG files give a small placeholder square instead of crashing.
     */
    static synchronized Image icon(int id, int size, int color) {
        if (id == I_PYTHON) color = -1;
        String k = id + ":" + size + ":" + color;
        Image im = (Image) CACHE.get(k);
        if (im == null) {
            if (CACHE.size() > 140) CACHE.clear();          // [3.1.1] more icons: bigger cache
            im = make(id, size, color);
            CACHE.put(k, im);
        }
        return im;
    }

    private static Image base(int id) {
        if (!TRIED[id]) {
            TRIED[id] = true;
            try {
                BASE[id] = Image.createImage("/icons/" + NAMES[id] + ".png");
            } catch (Exception e) {
                BASE[id] = null;
            }
        }
        return BASE[id];
    }

    private static Image make(int id, int size, int tint) {
        Image src = base(id);
        int[] out = new int[size * size];
        if (src == null) {                                        // no file: plain square
            int c = (tint < 0 ? BLUE : tint) | 0xFF000000;
            for (int i = 0; i < out.length; i++) out[i] = c;
        } else {
            int sw = src.getWidth();
            int sh = src.getHeight();
            int[] px = new int[sw * sh];
            src.getRGB(px, 0, sw, 0, 0, sw, sh);
            for (int y = 0; y < size; y++) {
                int y0 = y * sh / size;
                int y1 = Math.max(y0 + 1, (y + 1) * sh / size);
                for (int x = 0; x < size; x++) {
                    int x0 = x * sw / size;
                    int x1 = Math.max(x0 + 1, (x + 1) * sw / size);
                    long a = 0, r = 0, g = 0, b = 0;
                    int n = 0;
                    for (int yy = y0; yy < y1 && yy < sh; yy++) {
                        for (int xx = x0; xx < x1 && xx < sw; xx++) {
                            int p = px[yy * sw + xx];
                            int pa = (p >>> 24) & 255;
                            a += pa;
                            r += ((p >> 16) & 255) * pa;
                            g += ((p >> 8) & 255) * pa;
                            b += (p & 255) * pa;
                            n++;
                        }
                    }
                    int alpha = n == 0 ? 0 : (int) (a / n);
                    int rgb;
                    if (tint >= 0) rgb = tint & 0xFFFFFF;
                    else if (a > 0) rgb = ((int) (r / a) << 16) | ((int) (g / a) << 8) | (int) (b / a);
                    else rgb = 0;
                    out[y * size + x] = (alpha << 24) | rgb;
                }
            }
        }
        try {
            return Image.createRGBImage(out, size, size, true);
        } catch (Throwable e) {
            return Image.createImage(size, size);                 // no alpha support at all
        }
    }

    // ---- animation helpers (Pixel-style: drop, bounce, pop) -----------------------------

    /** 0..1 clamp. */
    static float clamp01(float t) { return t < 0 ? 0 : (t > 1 ? 1 : t); }

    /** Ball-drop easing: falls to 1 and bounces back a few times. */
    static float bounceOut(float t) {
        t = clamp01(t);
        if (t < 1 / 2.75f) return 7.5625f * t * t;
        if (t < 2 / 2.75f) {
            t -= 1.5f / 2.75f;
            return 7.5625f * t * t + 0.75f;
        }
        if (t < 2.5f / 2.75f) {
            t -= 2.25f / 2.75f;
            return 7.5625f * t * t + 0.9375f;
        }
        t -= 2.625f / 2.75f;
        return 7.5625f * t * t + 0.984375f;
    }

    /** Springy overshoot: runs past 1 (about 1.25) and settles on 1. */
    static float backOut(float t) {
        t = clamp01(t) - 1;
        return 1 + 3.9f * t * t * t + 2.9f * t * t;
    }

    /** Smooth deceleration. */
    static float easeOut(float t) {
        t = 1 - clamp01(t);
        return 1 - t * t * t;
    }

    /** Colour blended from a (t = 0) to b (t = 1). */
    static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return (r << 16) | (g << 8) | bl;
    }

    private static int[] srcBuf = new int[0];
    private static int[] dstBuf = new int[0];

    /**
     * Draws a cached icon centred on (cx, cy) at `scale` x its size. Scaling is a bilinear
     * resample of the cached image, so animation frames never fill the icon cache.
     */
    static synchronized void drawIcon(Graphics g, int id, int size, int color, int cx, int cy, float scale) {
        Image im = icon(id, size, color);
        if (scale > 0.97f && scale < 1.03f) {
            g.drawImage(im, cx - size / 2, cy - size / 2, Graphics.TOP | Graphics.LEFT);
            return;
        }
        int ds = (int) (size * scale + 0.5f);
        if (ds < 2) return;
        if (srcBuf.length < size * size) srcBuf = new int[size * size];
        if (dstBuf.length < ds * ds) dstBuf = new int[ds * ds];
        im.getRGB(srcBuf, 0, size, 0, 0, size, size);
        int max = size - 1;
        for (int y = 0; y < ds; y++) {
            int sy = ((2 * y + 1) * size * 128) / ds - 128;
            int y0 = sy >> 8;
            int wy = sy & 255;
            int y1 = y0 + 1;
            if (y0 < 0) y0 = 0;
            if (y1 < 0) y1 = 0;
            if (y0 > max) y0 = max;
            if (y1 > max) y1 = max;
            for (int x = 0; x < ds; x++) {
                int sx = ((2 * x + 1) * size * 128) / ds - 128;
                int x0 = sx >> 8;
                int wx = sx & 255;
                int x1 = x0 + 1;
                if (x0 < 0) x0 = 0;
                if (x1 < 0) x1 = 0;
                if (x0 > max) x0 = max;
                if (x1 > max) x1 = max;
                int p00 = srcBuf[y0 * size + x0];
                int p10 = srcBuf[y0 * size + x1];
                int p01 = srcBuf[y1 * size + x0];
                int p11 = srcBuf[y1 * size + x1];
                int out = 0;
                for (int sh = 24; sh >= 0; sh -= 8) {
                    int top = ((p00 >>> sh) & 255) * (256 - wx) + ((p10 >>> sh) & 255) * wx;
                    int bot = ((p01 >>> sh) & 255) * (256 - wx) + ((p11 >>> sh) & 255) * wx;
                    int v = (top * (256 - wy) + bot * wy) >> 16;
                    out |= (v & 255) << sh;
                }
                dstBuf[y * ds + x] = out;
            }
        }
        g.drawRGB(dstBuf, 0, ds, cx - ds / 2, cy - ds / 2, ds, ds, true);
    }

    // ---- drawing helpers ------------------------------------------------------

    /** Text shortened with "..." to fit `maxW` pixels. */
    static String fit(Font f, String s, int maxW) {
        if (s == null) return "";
        if (f.stringWidth(s) <= maxW) return s;
        int n = s.length();
        while (n > 0 && f.stringWidth(s.substring(0, n) + "...") > maxW) n--;
        return s.substring(0, n) + "...";
    }

    /** Rotating ring: a yellow arc on a pale ring; `bg` is the colour inside the ring. */
    static void spinner(Graphics g, int cx, int cy, int r, int tick, int bg) {
        int d = r * 2;
        g.setColor(BLUE_PALE);
        g.fillArc(cx - r, cy - r, d, d, 0, 360);
        g.setColor(YELLOW);
        g.fillArc(cx - r, cy - r, d, d, 360 - (tick * 30) % 360, 100);
        g.setColor(BLUE);
        g.fillArc(cx - r, cy - r, d, d, 360 - (tick * 30 + 150) % 360, 70);
        int in = r * 2 / 3;
        g.setColor(bg);
        g.fillArc(cx - in, cy - in, in * 2, in * 2, 0, 360);
    }

    /** Progress bar, 0..100. */
    static void bar(Graphics g, int x, int y, int w, int h, int pct) {
        g.setColor(BLUE_PALE);
        g.fillRoundRect(x, y, w, h, h, h);
        int fill = w * pct / 100;
        if (fill > h) {
            g.setColor(YELLOW);
            g.fillRoundRect(x, y, fill, h, h, h);
            g.setColor(BLUE);
            g.fillRect(x + fill - h / 2 - 1, y + h / 4, 2, h / 2);
        } else if (fill > 0) {
            g.setColor(YELLOW);
            g.fillRoundRect(x, y, h, h, h, h);
        }
        g.setColor(BLUE);
        g.drawRoundRect(x, y, w, h, h, h);
    }
}
