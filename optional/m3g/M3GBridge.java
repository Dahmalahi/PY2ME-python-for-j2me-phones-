import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.m3g.Camera;
import javax.microedition.m3g.Graphics3D;
import javax.microedition.m3g.Loader;
import javax.microedition.m3g.Node;
import javax.microedition.m3g.Object3D;
import javax.microedition.m3g.World;

/**
 * OPTIONAL M3G (JSR-184) support for PY2ME. Add this file to src/ ONLY if your build has the M3G
 * classes (javax.microedition.m3g: Sun/Oracle WTK, Nokia/Sony Ericsson SDK, MicroEmulator with m3g.jar).
 * Python scripts then get m3g_available(), m3g_load(path), m3g_animate, m3g_rotate, m3g_camera, m3g_render.
 * On a phone without M3G the class fails to load and m3g_available() simply returns False.
 */
public class M3GBridge implements M3GHost {
    private final Vector worlds = new Vector();

    public boolean available() {
        return System.getProperty("microedition.m3g.version") != null;
    }

    public int load(byte[] data) throws Exception {
        Object3D[] objs = Loader.load(data, 0);
        World w = null;
        for (int i = 0; objs != null && i < objs.length; i++) {
            if (objs[i] instanceof World) { w = (World) objs[i]; break; }
        }
        if (w == null) throw new Exception("the .m3g file has no World");
        if (w.getActiveCamera() == null) {
            Camera c = new Camera();
            c.setPerspective(60f, 1f, 0.1f, 1000f);
            c.translate(0f, 0f, 5f);
            w.addChild(c);
            w.setActiveCamera(c);
        }
        worlds.addElement(w);
        return worlds.size() - 1;
    }

    private World world(int id) {
        return (World) worlds.elementAt(id);
    }

    public void animate(int id, int timeMs) {
        world(id).animate(timeMs);
    }

    public void rotate(int id, float angle, float ax, float ay, float az) {
        world(id).postRotate(angle, ax, ay, az);
    }

    public void camera(int id, float x, float y, float z) {
        Camera c = world(id).getActiveCamera();
        if (c != null) c.setTranslation(x, y, z);
    }

    public void render(int id, Graphics g) {
        World w = world(id);
        Camera c = w.getActiveCamera();
        if (c != null && g.getClipHeight() > 0) c.setPerspective(60f, (float) g.getClipWidth() / g.getClipHeight(), 0.1f, 1000f);
        Graphics3D g3 = Graphics3D.getInstance();
        try {
            g3.bindTarget(g, true, Graphics3D.ANTIALIAS | Graphics3D.TRUE_COLOR | Graphics3D.DITHER);
            g3.render(w);
        } finally {
            g3.releaseTarget();
        }
    }
}
