import javax.microedition.lcdui.Graphics;

/**
 * [3.1.2] What PY2ME needs from an M3G (JSR-184) renderer. Implemented by the OPTIONAL class
 * M3GBridge (optional/m3g/M3GBridge.java), which is the only code that touches javax.microedition.m3g.
 * PY2ME looks for M3GBridge when a script calls m3g_*; if the class is not in the JAR, or the phone
 * has no M3G, m3g_available() is False and nothing else breaks.
 */
public interface M3GHost {
    /** True when the phone has M3G. */
    boolean available();

    /** Loads a .m3g file given as bytes; @return a world number. */
    int load(byte[] data) throws Exception;

    /** Advances the animations of a world to time ms. */
    void animate(int world, int timeMs);

    /** Rotates the whole world: angle degrees around the axis (ax, ay, az). */
    void rotate(int world, float angle, float ax, float ay, float az);

    /** Moves the active camera. */
    void camera(int world, float x, float y, float z);

    /** Draws the world on g (the screen graphics). */
    void render(int world, Graphics g);
}
