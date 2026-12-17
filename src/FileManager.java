import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.Vector;
import javax.microedition.io.Connector;
import javax.microedition.io.file.FileConnection;
import javax.microedition.io.file.FileSystemRegistry;
import javax.microedition.rms.RecordStore;

/**
 * JSR-75 file system layer of the runtime.
 *
 * Storage folder: no longer hard-coded. It is auto-detected on first run
 * (memory card preferred), but the user can set ANY folder, e.g.
 * "file:///e:/py2me/" or just "e:/py2me", from the Storage folder screen or
 * from a script (fs_set_root). The choice is remembered in the RMS.
 *
 * Names given to the API:
 *   - relative ("game/save.txt")      -> inside the storage folder
 *   - absolute ("file:///e:/music/a.mid", "e:/music/a.mid", "/e:/x")
 *                                      -> anywhere on any memory (SD card, phone)
 * Relative names may not contain "..". Text functions (readFile, writeFile ...)
 * add ".py" when writing a relative name that has no extension (reading,
 * deleting and testing take the exact name first); the byte / directory
 * functions use the name exactly as given.
 */
public class FileManager implements PythonInterpreter.FileManager {

    private static final String RMS_STORE = "py2me_fs";
    private static final String DEFAULT_SUB = "Python/";
    private static final String ENCODING = "UTF-8";
    private static final String ROOTS_URL = "file:///";
    private static final int MAX_READ = 6 * 1024 * 1024;

    private String baseDir;          // always ends with '/', null = no usable storage
    private boolean jailed = false;  // [3.1.1] sandbox: only paths inside baseDir

    /**
     * [3.1.1] Sandbox copy for the test runner: storage folder = &lt;storage&gt;/sandbox/&lt;name&gt;/,
     * absolute paths and changing the root are refused, so a tested app cannot touch other files.
     */
    public FileManager(FileManager base, String name) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < name.length() && sb.length() < 40; i++) {
            char c = name.charAt(i);
            sb.append(((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '-') ? c : '_');
        }
        if (sb.length() == 0) sb.append("app");
        jailed = true;
        if (base.baseDir != null) {
            baseDir = base.baseDir + "sandbox/" + sb.toString() + "/";
            mkdirs(baseDir);
        }
    }

    public boolean isJailed() { return jailed; }

    /** [3.1.1] Same storage, rooted at a sub-folder (used to pack a project folder). */
    public FileManager sub(String dir) {
        return new FileManager(baseDir == null ? null : baseDir + (dir.endsWith("/") ? dir : dir + "/"), jailed);
    }

    private FileManager(String dir, boolean jail) {
        baseDir = dir;
        jailed = jail;
    }

    public FileManager() {
        String saved = loadSavedRoot();
        if (saved != null) {
            baseDir = saved;
            mkdirs(saved);                       // best effort (card may be absent right now)
        } else {
            baseDir = detectBaseDir();
        }
    }

    public boolean isAvailable() { return baseDir != null; }

    public String getBaseDir() { return baseDir; }

    // ======================================================================
    // Storage folder (configurable)
    // ======================================================================

    /** Makes `raw` the storage folder ("e:/py2me", "file:///e:/py2me/" ...). Returns a message. */
    public String setBaseDir(String raw) {
        if (jailed) return "Error: the sandbox cannot change the storage folder.";
        String url = normalizeDir(raw);
        if (url == null || url.equals(ROOTS_URL)) return "Error: invalid folder. Example: file:///e:/py2me/";
        String err = mkdirs(url);
        if (err != null) return err;
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(url, Connector.READ);
            if (!fc.exists() || !fc.isDirectory()) return "Error: not a folder: " + url;
        } catch (Throwable e) {
            return "Error: cannot open " + url + " (" + e.getMessage() + ")";
        } finally {
            close(fc);
        }
        baseDir = url;
        saveRoot(url);
        return "Storage folder: " + url;
    }

    /** Forgets the saved folder and picks the default again (memory card preferred). */
    public String autoDetect() {
        saveRoot("");
        baseDir = detectBaseDir();
        return baseDir != null ? "Storage folder: " + baseDir : "Error: no file system found.";
    }

    /** All file system roots of the phone as URLs ("file:///e:/"). */
    public String[] listRoots() {
        Vector v = new Vector();
        if (jailed) return new String[0];
        try {
            Enumeration roots = FileSystemRegistry.listRoots();
            while (roots.hasMoreElements()) v.addElement(ROOTS_URL + roots.nextElement());
        } catch (Throwable e) {
            ignore(e);                           // JSR-75 missing
        }
        return toArray(v);
    }

    private String detectBaseDir() {
        try {
            Enumeration roots = FileSystemRegistry.listRoots();
            String phoneRoot = null;
            String cardRoot = null;
            while (roots.hasMoreElements()) {
                String root = (String) roots.nextElement();
                String low = root.toLowerCase();
                if (low.indexOf("card") >= 0 || low.indexOf("mmc") >= 0 || low.indexOf("sd") >= 0
                        || low.indexOf("external") >= 0 || low.startsWith("e:")) {
                    cardRoot = root;
                } else if (phoneRoot == null) {
                    phoneRoot = root;
                }
            }
            String chosen = (cardRoot != null) ? cardRoot : phoneRoot;
            if (chosen == null) return null;
            if (!chosen.endsWith("/")) chosen = chosen + "/";
            String dir = ROOTS_URL + chosen + DEFAULT_SUB;
            mkdirs(dir);
            return dir;
        } catch (Throwable e) {
            return null;                         // JSR-75 missing or permission denied
        }
    }

    private String loadSavedRoot() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS_STORE, false);
            if (rs.getNumRecords() == 0) return null;
            String s = new String(rs.getRecord(1), ENCODING);
            return normalizeDir(s);              // null when empty / invalid
        } catch (Throwable e) {
            return null;
        } finally {
            if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) { ignore(e); }
        }
    }

    private void saveRoot(String url) {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS_STORE, true);
            byte[] data = url.getBytes(ENCODING);
            if (rs.getNumRecords() == 0) rs.addRecord(data, 0, data.length);
            else rs.setRecord(1, data, 0, data.length);
        } catch (Throwable e) {
            ignore(e);                           // will not persist, still works this session
        } finally {
            if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) { ignore(e); }
        }
    }

    // ======================================================================
    // Names -> URLs
    // ======================================================================

    /** "e:/py2me" -> "file:///e:/py2me/". Null for empty or unsafe input. */
    public static String normalizeDir(String raw) {
        String u = normalizeAbs(raw);
        if (u == null) return null;
        return u.endsWith("/") ? u : u + "/";
    }

    /** Absolute form "file:///..." of anything that looks absolute; collapses "//". Null if unsafe. */
    private static String normalizeAbs(String raw) {
        if (raw == null) return null;
        String s = raw.trim().replace('\\', '/');
        if (s.length() == 0) return null;
        if (s.length() >= 5 && s.substring(0, 5).toLowerCase().equals("file:")) s = s.substring(5);
        StringBuffer sb = new StringBuffer();
        boolean slash = true;                    // drops leading and doubled slashes
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '/') {
                if (!slash) sb.append(c);
                slash = true;
            } else {
                sb.append(c);
                slash = false;
            }
        }
        String rest = sb.toString();
        if (hasDotDot(rest)) return null;
        return ROOTS_URL + rest;
    }

    private static boolean hasDotDot(String path) {
        int start = 0;
        while (start <= path.length()) {
            int slash = path.indexOf('/', start);
            String seg = slash < 0 ? path.substring(start) : path.substring(start, slash);
            if (seg.equals("..")) return true;
            if (slash < 0) break;
            start = slash + 1;
        }
        return false;
    }

    private static boolean looksAbsolute(String n) {
        if (n.startsWith("/")) return true;
        if (n.length() >= 5 && n.substring(0, 5).toLowerCase().equals("file:")) return true;
        return n.length() >= 3 && n.charAt(1) == ':' && n.charAt(2) == '/';      // "e:/x"
    }

    /** Full URL for a script-visible name, or null when invalid / no storage. */
    public String resolveUrl(String name) { return url(name, false); }

    private String url(String name, boolean addPy) {
        if (name == null) return null;
        String n = name.trim().replace('\\', '/');
        if (n.length() == 0) return null;
        if (looksAbsolute(n)) return jailed ? null : normalizeAbs(n);   // external file (refused in the sandbox)
        if (baseDir == null || hasDotDot(n)) return null;
        while (n.startsWith("./")) n = n.substring(2);
        while (n.startsWith("/")) n = n.substring(1);
        if (n.length() == 0) return null;
        if (addPy && !n.endsWith("/")) {
            int slash = n.lastIndexOf('/');
            if (n.indexOf('.', slash + 1) < 0) n = n + ".py";
        }
        return baseDir + n;
    }

    /**
     * Name for reading / deleting / testing: a relative name without extension is taken
     * exactly if such a file exists, otherwise as NAME.py (the writing rule).
     */
    private String urlExisting(String name) {
        String exact = url(name, false);
        if (exact == null) return null;
        String withPy = url(name, true);
        if (withPy == null || withPy.equals(exact)) return exact;
        return exists(exact) ? exact : withPy;
    }

    /** Directory URL (with trailing '/'): "" = storage folder, "file:///" = list of roots. */
    private String dirUrl(String path) {
        if (path == null || path.trim().length() == 0 || path.trim().equals(".")) return baseDir;
        String u = url(path, false);
        if (u == null) return null;
        return u.endsWith("/") ? u : u + "/";
    }

    /** Parent folder URL ("file:///e:/a/b.txt" -> "file:///e:/a/"); roots stay as they are. */
    public static String parentOf(String u) {
        String s = u.endsWith("/") ? u.substring(0, u.length() - 1) : u;
        int slash = s.lastIndexOf('/');
        if (slash < ROOTS_URL.length()) return ROOTS_URL;
        return s.substring(0, slash + 1);
    }

    /** URL as shown to the user: relative to the storage folder when inside it. */
    private String shown(String u) {
        if (baseDir != null && u.startsWith(baseDir) && u.length() > baseDir.length()) return u.substring(baseDir.length());
        return u;
    }

    // ======================================================================
    // Text API (file_read / file_write ... and the editor)
    // ======================================================================

    public String writeFile(String filename, String content) {
        String u = url(filename, true);
        if (u == null) return noStorageOrBad(filename);
        try {
            byte[] bytes = content.getBytes(ENCODING);
            String err = putBytes(u, bytes, false);
            return err != null ? err : "Saved " + shown(u) + " (" + bytes.length + " bytes)";
        } catch (Exception e) {
            return "Error saving file: " + e.getMessage();
        }
    }

    /** @return the file contents, or null when it cannot be read. */
    public String readFile(String filename) {
        String u = urlExisting(filename);
        if (u == null) return null;
        byte[] b = getBytes(u);
        if (b == null) return null;
        return decodeText(b);
    }

    /**
     * [3.1.1] UTF-8 when the bytes are valid UTF-8 (BOM removed), else ISO-8859-1 / Windows-1252.
     * Old phone editors and PC tools often save Latin-1; decoding it as UTF-8 used to break scripts.
     */
    static String decodeText(byte[] b) {
        int n = b.length;
        int i = (n >= 3 && (b[0] & 255) == 0xEF && (b[1] & 255) == 0xBB && (b[2] & 255) == 0xBF) ? 3 : 0;
        StringBuffer sb = new StringBuffer(n);
        boolean ok = true;
        int j = i;
        while (j < n) {
            int c = b[j] & 255;
            if (c < 0x80) { sb.append((char) c); j++; continue; }
            int need = (c >= 0xF0 && c < 0xF8) ? 3 : (c >= 0xE0) ? 2 : (c >= 0xC2 && c < 0xE0) ? 1 : -1;
            if (need < 0 || j + need >= n) { ok = false; break; }
            int v = c & (need == 1 ? 0x1F : need == 2 ? 0x0F : 0x07);
            for (int k = 1; k <= need; k++) {
                if (j + k >= n) { ok = false; break; }
                int d = b[j + k] & 255;
                if ((d & 0xC0) != 0x80) { ok = false; break; }
                v = (v << 6) | (d & 0x3F);
            }
            if (!ok) break;
            if (v >= 0x10000) {
                v -= 0x10000;
                sb.append((char) (0xD800 + (v >> 10))).append((char) (0xDC00 + (v & 0x3FF)));
            } else {
                sb.append((char) v);
            }
            j += need + 1;
        }
        if (ok) return sb.toString();
        sb.setLength(0);
        for (j = i; j < n; j++) sb.append((char) (b[j] & 255));
        return sb.toString();
    }

    /** Appends the text and a newline (file_append). */
    public String appendToFile(String filename, String text) {
        String u = url(filename, true);
        if (u == null) return noStorageOrBad(filename);
        try {
            String err = putBytes(u, (text + "\n").getBytes(ENCODING), true);
            return err != null ? err : "Appended to " + shown(u);
        } catch (Exception e) {
            return "Error appending: " + e.getMessage();
        }
    }

    public String deleteFile(String filename) {
        String u = urlExisting(filename);
        if (u == null) return noStorageOrBad(filename);
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ_WRITE);
            if (!fc.exists()) return "File not found: " + shown(u);
            fc.delete();
            return "Deleted " + shown(u);
        } catch (Throwable e) {
            return "Error deleting: " + e.getMessage();
        } finally {
            close(fc);
        }
    }

    public boolean fileExists(String filename) {
        String u = urlExisting(filename);
        return u != null && exists(u);
    }

    /** *.py files in the storage folder. */
    public String[] listPyFiles() {
        if (baseDir == null) return new String[0];
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(baseDir, Connector.READ);
            if (!fc.exists()) return new String[0];
            Enumeration entries = fc.list("*.py", false);
            Vector v = new Vector();
            while (entries.hasMoreElements()) v.addElement(entries.nextElement());
            return sorted(v);
        } catch (Throwable e) {
            return new String[0];
        } finally {
            close(fc);
        }
    }

    public String getStorageInfo() {
        if (baseDir == null) return "File access is not available on this device.";
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(baseDir, Connector.READ);
            return "Folder: " + baseDir
                + "\nFree: " + (fc.availableSize() / 1024) + " KB of " + (fc.totalSize() / 1024) + " KB";
        } catch (Throwable e) {
            return "Folder: " + baseDir;
        } finally {
            close(fc);
        }
    }

    // ======================================================================
    // Binary / directory API (images, sound, any file)
    // ======================================================================

    /** Whole file as bytes, exact name (no ".py" added); null if missing or unreadable. */
    public byte[] readBytes(String name) {
        String u = url(name, false);
        return u == null ? null : getBytes(u);
    }

    /** Slice of a file without loading all of it: count < 0 = until the end. Null if unreadable. */
    public byte[] readRange(String name, long offset, int count) {
        String u = url(name, false);
        if (u == null || u.endsWith("/")) return null;
        FileConnection fc = null;
        InputStream is = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ);
            if (!fc.exists() || fc.isDirectory()) return null;
            long size = fc.fileSize();
            if (offset < 0) offset = 0;
            if (offset >= size) return new byte[0];
            long avail = size - offset;
            long want = (count < 0 || count > avail) ? avail : count;
            if (want > MAX_READ) return null;
            is = fc.openInputStream();
            long skipped = 0;
            while (skipped < offset) {
                long k = is.skip(offset - skipped);
                if (k <= 0) {
                    if (is.read() < 0) break;
                    k = 1;
                }
                skipped += k;
            }
            byte[] buf = new byte[(int) want];
            int got = 0;
            while (got < buf.length) {
                int n = is.read(buf, got, buf.length - got);
                if (n < 0) break;
                got += n;
            }
            if (got == buf.length) return buf;
            byte[] cut = new byte[got];
            System.arraycopy(buf, 0, cut, 0, got);
            return cut;
        } catch (Throwable e) {
            return null;
        } finally {
            close(is);
            close(fc);
        }
    }

    public String appendBytes(String name, byte[] data) {
        String u = url(name, false);
        if (u == null) return noStorageOrBad(name);
        String err = putBytes(u, data, true);
        return err != null ? err : "Appended to " + shown(u);
    }

    public String writeBytes(String name, byte[] data) {
        String u = url(name, false);
        if (u == null) return noStorageOrBad(name);
        String err = putBytes(u, data, false);
        return err != null ? err : "Saved " + shown(u) + " (" + data.length + " bytes)";
    }

    /** Entries of a folder ("" = storage folder, "file:///" = roots); folders end with '/'. Null if not a folder. */
    public String[] listDir(String path) {
        String u = dirUrl(path);
        if (u == null) return null;
        if (u.equals(ROOTS_URL)) {
            String[] roots = listRoots();
            for (int i = 0; i < roots.length; i++) {
                String r = roots[i].substring(ROOTS_URL.length());
                roots[i] = r.endsWith("/") ? r : r + "/";
            }
            return roots;
        }
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ);
            if (!fc.exists() || !fc.isDirectory()) return null;
            Enumeration entries = fc.list("*", true);
            Vector v = new Vector();
            while (entries.hasMoreElements()) v.addElement(entries.nextElement());
            return sorted(v);
        } catch (Throwable e) {
            return null;
        } finally {
            close(fc);
        }
    }

    public boolean isDir(String path) {
        String u = dirUrl(path);
        if (u == null) return false;
        if (u.equals(ROOTS_URL)) return true;
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ);
            return fc.exists() && fc.isDirectory();
        } catch (Throwable e) {
            return false;
        } finally {
            close(fc);
        }
    }

    /** Size in bytes of a file (exact name); -1 when it does not exist or is a folder. */
    public long fileSize(String path) {
        String u = url(path, false);
        if (u == null) return -1;
        if (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ);
            if (!fc.exists() || fc.isDirectory()) return -1;
            return fc.fileSize();
        } catch (Throwable e) {
            return -1;
        } finally {
            close(fc);
        }
    }

    /** Creates a folder and any missing parents. */
    public String makeDir(String path) {
        String u = dirUrl(path);
        if (u == null || u.equals(ROOTS_URL)) return noStorageOrBad(path);
        String err = mkdirs(u);
        return err != null ? err : "Created " + shown(u);
    }

    /** Renames a file or folder inside its folder; `to` is the new name (a path is cut to its last part). */
    public String rename(String from, String to) {
        String u = url(from, false);
        if (u == null || to == null) return noStorageOrBad(from);
        String name = to.trim().replace('\\', '/');
        if (name.endsWith("/")) name = name.substring(0, name.length() - 1);
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        if (name.length() == 0 || name.equals("..")) return "Error: invalid new name.";
        boolean dir = u.endsWith("/");
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ_WRITE);
            if (!fc.exists()) {
                if (dir) return "File not found: " + shown(u);
                close(fc);                                       // maybe it is a folder
                fc = (FileConnection) Connector.open(u + "/", Connector.READ_WRITE);
                if (!fc.exists()) return "File not found: " + shown(u);
            }
            fc.rename(name);
            return "Renamed to " + name;
        } catch (Throwable e) {
            return "Error renaming: " + e.getMessage();
        } finally {
            close(fc);
        }
    }

    // ======================================================================
    // Low-level helpers
    // ======================================================================

    private String noStorageOrBad(String name) {
        if (baseDir == null) return "Error: no file system access (JSR-75 missing).";
        return "Error: invalid file name.";
    }

    private boolean exists(String u) {
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ);
            return fc.exists();
        } catch (Throwable e) {
            return false;
        } finally {
            close(fc);
        }
    }

    private byte[] getBytes(String u) {
        if (u.endsWith("/")) return null;
        FileConnection fc = null;
        InputStream is = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ);
            if (!fc.exists() || fc.isDirectory()) return null;
            long size = fc.fileSize();
            if (size > MAX_READ) return null;
            is = fc.openInputStream();
            if (size > 0) {
                byte[] buf = new byte[(int) size];
                int got = 0;
                while (got < buf.length) {
                    int n = is.read(buf, got, buf.length - got);
                    if (n < 0) break;
                    got += n;
                }
                if (got == buf.length) return buf;
                byte[] cut = new byte[got];
                System.arraycopy(buf, 0, cut, 0, got);
                return cut;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] chunk = new byte[1024];
            int n;
            while ((n = is.read(chunk)) != -1) baos.write(chunk, 0, n);
            return baos.toByteArray();
        } catch (Throwable e) {                  // includes OutOfMemoryError on big files
            return null;
        } finally {
            close(is);
            close(fc);
        }
    }

    /** Writes (or appends) a whole byte array; creates missing folders. Returns an error text or null. */
    private String putBytes(String u, byte[] data, boolean append) {
        if (u.endsWith("/")) return "Error: invalid file name.";
        String parent = parentOf(u);
        if (!parent.equals(ROOTS_URL)) {
            String err = mkdirs(parent);
            if (err != null) return err;
        }
        FileConnection fc = null;
        OutputStream os = null;
        try {
            fc = (FileConnection) Connector.open(u, Connector.READ_WRITE);
            if (!fc.exists()) fc.create();
            else if (!append) fc.truncate(0);
            os = append ? fc.openOutputStream(fc.fileSize()) : fc.openOutputStream();
            os.write(data);
            os.flush();
            return null;
        } catch (Throwable e) {
            return "Error writing file: " + e.getMessage();
        } finally {
            close(os);
            close(fc);
        }
    }

    /** Creates every missing level of a folder URL (JSR-75 mkdir makes one level only). */
    private String mkdirs(String dirUrl) {
        if (!dirUrl.startsWith(ROOTS_URL)) return "Error: invalid folder.";
        String rest = dirUrl.substring(ROOTS_URL.length());
        int slash = rest.indexOf('/');
        if (slash <= 0) return null;                          // a root itself
        String cur = ROOTS_URL + rest.substring(0, slash + 1);
        int from = slash + 1;
        while (from < rest.length()) {
            int next = rest.indexOf('/', from);
            if (next < 0) next = rest.length();
            if (next > from) {
                cur = cur + rest.substring(from, next) + "/";
                FileConnection fc = null;
                try {
                    fc = (FileConnection) Connector.open(cur, Connector.READ_WRITE);
                    if (!fc.exists()) fc.mkdir();
                } catch (Throwable e) {
                    return "Error: cannot create folder " + cur + " (" + e.getMessage() + ")";
                } finally {
                    close(fc);
                }
            }
            from = next + 1;
        }
        return null;
    }

    /** Case-insensitive sort, folders ("name/") first. */
    private static String[] sorted(Vector v) {
        String[] a = toArray(v);
        for (int i = 1; i < a.length; i++) {
            String x = a[i];
            int j = i - 1;
            while (j >= 0 && before(x, a[j])) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = x;
        }
        return a;
    }

    private static boolean before(String x, String y) {
        boolean dx = x.endsWith("/");
        boolean dy = y.endsWith("/");
        if (dx != dy) return dx;
        return x.toLowerCase().compareTo(y.toLowerCase()) < 0;
    }

    private static String[] toArray(Vector v) {
        String[] arr = new String[v.size()];
        v.copyInto(arr);
        return arr;
    }

    private static void close(FileConnection fc) {
        if (fc != null) try { fc.close(); } catch (Exception e) { ignore(e); }
    }

    private static void close(OutputStream os) {
        if (os != null) try { os.close(); } catch (Exception e) { ignore(e); }
    }

    private static void close(InputStream is) {
        if (is != null) try { is.close(); } catch (Exception e) { ignore(e); }
    }

    /** Failure here is harmless by design (best-effort operation). */
    private static void ignore(Throwable e) {
        // nothing to do
    }
}
