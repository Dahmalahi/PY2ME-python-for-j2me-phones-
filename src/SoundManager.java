import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Vector;
import javax.microedition.io.Connector;
import javax.microedition.io.file.FileConnection;
import javax.microedition.media.Manager;
import javax.microedition.media.Player;
import javax.microedition.media.PlayerListener;
import javax.microedition.media.control.VolumeControl;

/**
 * Audio mixer backend (JSR-135 / MMAPI) behind the pygame "mixer" and the
 * snd_* functions. Sounds are loaded from:
 *   - the storage folder or any absolute path (SD card, phone memory) through
 *     JSR-75 - the media engine streams straight from the file when it can;
 *   - the JAR ("/click.wav", or a plain name that is not found on storage).
 *
 * Each loaded sound is its own Player (so several can play at once). At most
 * MAX_SOUNDS stay open; free what you no longer need.
 */
public class SoundManager implements PythonInterpreter.SoundHost, PlayerListener {

    private static final int MAX_SOUNDS = 12;

    private FileManager files;
    private final Vector slots = new Vector();         // Slot or null (free)
    private String lastError = "";

    private static final class Slot {
        Player player;
        FileConnection fc;                              // kept open while streaming from storage
        InputStream stream;
        int level = 100;
    }

    /** [3.1.1] Packages read their sounds from their sandbox folder. */
    public synchronized void setFiles(FileManager f) {
        if (f != null) files = f;
    }

    public SoundManager(FileManager files) {
        this.files = files;
    }

    public synchronized String lastError() { return lastError; }

    /** MIME types the phone's media engine can play (may be empty on odd phones). */
    public String[] formats() {
        try {
            String[] t = Manager.getSupportedContentTypes(null);
            return t == null ? new String[0] : t;
        } catch (Throwable e) {
            return new String[0];
        }
    }

    // ---- loading ----------------------------------------------------------------

    public synchronized int load(String path) {
        lastError = "";
        if (path == null || path.length() == 0) {
            lastError = "empty file name";
            return -1;
        }
        int free = -1;
        int open = 0;
        for (int i = 0; i < slots.size(); i++) {
            if (slots.elementAt(i) == null) {
                if (free < 0) free = i;
            } else {
                open++;
            }
        }
        if (open >= MAX_SOUNDS) {
            lastError = "too many open sounds (max " + MAX_SOUNDS + "), free some";
            return -1;
        }
        Slot s = null;
        try {
            boolean jarFirst = path.startsWith("/");
            if (jarFirst) s = fromJar(path);
            if (s == null) s = fromStorage(path);
            if (s == null && !jarFirst) s = fromJar("/" + path);
        } catch (Throwable e) {                          // includes OutOfMemoryError
            lastError = String.valueOf(e);
            s = null;
        }
        if (s == null) {
            if (lastError.length() == 0) lastError = "cannot open " + path;
            return -1;
        }
        s.player.addPlayerListener(this);
        if (free < 0) {
            slots.addElement(s);
            return slots.size() - 1;
        }
        slots.setElementAt(s, free);
        return free;
    }

    /** Storage (JSR-75): stream from the file URL, else from an InputStream, else from memory. */
    private Slot fromStorage(String path) {
        String url = files.resolveUrl(path);
        if (url == null || files.fileSize(url) < 0) return null;
        String[] types = withSniffed(files.readRange(url, 0, 16), typesFor(path));

        Slot s = new Slot();
        try {                                           // 1) the engine reads the file itself
            s.player = Manager.createPlayer(url);
            s.player.realize();
            return s;
        } catch (Throwable e) {
            lastError = "url: " + e;
            drop(s);
        }
        for (int i = 0; i < types.length; i++) {        // 2) stream from the card
            s = new Slot();
            try {
                s.fc = (FileConnection) Connector.open(url, Connector.READ);
                s.stream = s.fc.openInputStream();
                s.player = Manager.createPlayer(s.stream, types[i]);
                s.player.realize();
                return s;
            } catch (Throwable e) {
                lastError = types[i] + ": " + e;
                drop(s);
            }
        }
        byte[] data = files.readBytes(url);             // 3) whole file in memory
        if (data == null) return null;
        for (int i = 0; i < types.length; i++) {
            s = new Slot();
            try {
                s.stream = new ByteArrayInputStream(data);
                s.player = Manager.createPlayer(s.stream, types[i]);
                s.player.realize();
                return s;
            } catch (Throwable e) {
                lastError = types[i] + ": " + e;
                drop(s);
            }
        }
        return null;
    }

    private Slot fromJar(String resource) {
        String[] types = typesFor(resource);
        for (int i = 0; i < types.length; i++) {
            InputStream is = getClass().getResourceAsStream(resource);
            if (is == null) return null;
            Slot s = new Slot();
            try {
                s.stream = is;
                s.player = Manager.createPlayer(is, types[i]);
                s.player.realize();
                return s;
            } catch (Throwable e) {
                lastError = types[i] + ": " + e;
                drop(s);
            }
        }
        return null;
    }

    /** Puts the type found from the file's first bytes (not its extension) at the front. */
    private static String[] withSniffed(byte[] h, String[] byName) {
        String t = sniff(h);
        if (t == null) return byName;
        Vector v = new Vector();
        v.addElement(t);
        for (int i = 0; i < byName.length; i++) {
            if (!byName[i].equals(t)) v.addElement(byName[i]);
        }
        String[] out = new String[v.size()];
        v.copyInto(out);
        return out;
    }

    private static boolean at(byte[] h, int off, String s) {
        if (h.length < off + s.length()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (h[off + i] != (byte) s.charAt(i)) return false;
        }
        return true;
    }

    /** Recognises common audio files by content, so a wrong or missing extension still plays. */
    private static String sniff(byte[] h) {
        if (h == null || h.length < 4) return null;
        if (at(h, 0, "MThd")) return "audio/midi";
        if (at(h, 0, "RIFF") && at(h, 8, "WAVE")) return "audio/x-wav";
        if (at(h, 0, "OggS")) return "audio/ogg";
        if (at(h, 0, "#!AMR-WB")) return "audio/amr-wb";
        if (at(h, 0, "#!AMR")) return "audio/amr";
        if (at(h, 4, "ftyp")) return "audio/mp4";
        if (at(h, 0, ".snd")) return "audio/basic";
        if (at(h, 0, "ID3")) return "audio/mpeg";
        int b0 = h[0] & 255;
        int b1 = h[1] & 255;
        if (b0 == 255 && (b1 & 0xE0) == 0xE0) return ((b1 & 0x06) == 0) ? "audio/aac" : "audio/mpeg";
        return null;
    }

    /** MIME types to try for a file name, most likely first. */
    private static String[] typesFor(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".mid") || n.endsWith(".midi") || n.endsWith(".kar")) {
            return new String[] { "audio/midi", "audio/sp-midi" };
        }
        if (n.endsWith(".wav")) return new String[] { "audio/x-wav", "audio/wav" };
        if (n.endsWith(".mp3")) return new String[] { "audio/mpeg", "audio/mp3" };
        if (n.endsWith(".amr")) return new String[] { "audio/amr" };
        if (n.endsWith(".awb")) return new String[] { "audio/amr-wb" };
        if (n.endsWith(".aac")) return new String[] { "audio/aac", "audio/aacp" };
        if (n.endsWith(".m4a") || n.endsWith(".mp4") || n.endsWith(".3gp")) {
            return new String[] { "audio/mp4", "audio/3gpp", "audio/mp4a-latm" };
        }
        if (n.endsWith(".ogg")) return new String[] { "audio/ogg", "application/ogg" };
        if (n.endsWith(".au")) return new String[] { "audio/basic" };
        if (n.endsWith(".imy")) return new String[] { "audio/imelody" };
        if (n.endsWith(".mmf")) return new String[] { "application/vnd.smaf" };
        return new String[] { "audio/x-wav", "audio/midi", "audio/mpeg" };
    }

    // ---- playback -----------------------------------------------------------------

    /** loops: 0 = once, n = n extra times, -1 = forever (pygame convention). */
    public synchronized boolean play(int id, int loops) {
        Slot s = slot(id);
        if (s == null) return false;
        try {
            if (s.player.getState() == Player.STARTED) s.player.stop();
            try {
                s.player.setMediaTime(0);
            } catch (Exception e) {
                ignore(e);                               // some engines cannot seek; replay anyway
            }
            s.player.setLoopCount(loops < 0 ? -1 : loops + 1);
            applyVolume(s);
            s.player.start();
            return true;
        } catch (Throwable e) {
            lastError = String.valueOf(e);
            return false;
        }
    }

    public synchronized void stop(int id) {
        Slot s = slot(id);
        if (s == null) return;
        try {
            if (s.player.getState() == Player.STARTED) s.player.stop();
        } catch (Throwable e) {
            lastError = String.valueOf(e);
        }
    }

    /** Pause = stop that keeps the position; resume() continues from there. */
    public synchronized void pause(int id) { stop(id); }

    public synchronized void resume(int id) {
        Slot s = slot(id);
        if (s == null) return;
        try {
            if (s.player.getState() != Player.STARTED) s.player.start();
        } catch (Throwable e) {
            lastError = String.valueOf(e);
        }
    }

    /** level 0..100. */
    public synchronized void setVolume(int id, int level) {
        Slot s = slot(id);
        if (s == null) return;
        s.level = level < 0 ? 0 : (level > 100 ? 100 : level);
        applyVolume(s);
    }

    public synchronized boolean isPlaying(int id) {
        Slot s = slot(id);
        if (s == null) return false;
        try {
            return s.player.getState() == Player.STARTED;
        } catch (Throwable e) {
            return false;
        }
    }

    public synchronized void free(int id) {
        Slot s = slot(id);
        if (s == null) return;
        slots.setElementAt(null, id);
        drop(s);
    }

    public synchronized void stopAll() {
        for (int i = 0; i < slots.size(); i++) stop(i);
    }

    /** Frees every sound (called when a script ends or the app closes). */
    public synchronized void closeAll() {
        for (int i = 0; i < slots.size(); i++) {
            Slot s = (Slot) slots.elementAt(i);
            if (s != null) drop(s);
        }
        slots.removeAllElements();
    }

    // ---- PlayerListener ------------------------------------------------------------

    public void playerUpdate(Player player, String event, Object data) {
        // Looping is handled by setLoopCount; at END_OF_MEDIA the player returns to
        // PREFETCHED by itself, which is what isPlaying() reports. Nothing to do.
    }

    // ---- helpers -------------------------------------------------------------------

    private Slot slot(int id) {
        if (id < 0 || id >= slots.size()) return null;
        return (Slot) slots.elementAt(id);
    }

    private void applyVolume(Slot s) {
        try {
            VolumeControl vc = (VolumeControl) s.player.getControl("VolumeControl");
            if (vc != null) vc.setLevel(s.level);
        } catch (Throwable e) {
            ignore(e);                                   // no volume control on this engine
        }
    }

    private static void drop(Slot s) {
        if (s.player != null) {
            try { s.player.stop(); } catch (Throwable e) { ignore(e); }
            try { s.player.close(); } catch (Throwable e) { ignore(e); }
        }
        if (s.stream != null) try { s.stream.close(); } catch (Throwable e) { ignore(e); }
        if (s.fc != null) try { s.fc.close(); } catch (Throwable e) { ignore(e); }
    }

    /** Failure here is harmless by design (best-effort operation). */
    private static void ignore(Throwable e) {
        // nothing to do
    }
}
