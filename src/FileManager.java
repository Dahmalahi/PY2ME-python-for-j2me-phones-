import java.io.*;
import java.util.Vector;
import javax.microedition.io.*;
import javax.microedition.io.file.*;

/**
 * FileManager – JSR-75 FileConnection API wrapper.
 *
 * Handles:
 *  - Root discovery (card, phone storage)
 *  - Writing .py scripts to device storage
 *  - Reading .py scripts back
 *  - Listing available .py files
 *  - Append mode for log output
 *
 * Falls back gracefully if JSR-75 is not available at runtime.
 *
 * MIDP 2.0 / CLDC 1.1 compatible – no generics, no enhanced-for.
 */
public class FileManager {

    /** Best root found on startup (e.g. "file:///SDCard/Python/" ) */
    private String baseDir = null;

    private static final String SUB_DIR  = "Python/";
    private static final String ENCODING = "UTF-8";

    // ── Constructor ────────────────────────────────────────────────────────
    public FileManager() {
        baseDir = detectBaseDir();
    }

    // ── Root detection ─────────────────────────────────────────────────────
    /**
     * Walk file system roots and pick the best candidate.
     * Priority: external card > phone memory.
     */
    private String detectBaseDir() {
        try {
            java.util.Enumeration roots = FileSystemRegistry.listRoots();
            String phoneRoot = null;
            String cardRoot  = null;

            while (roots.hasMoreElements()) {
                String root = (String) roots.nextElement();
                // Common card root patterns
                if (root.indexOf("Card")  >= 0 ||
                    root.indexOf("card")  >= 0 ||
                    root.indexOf("mmc")   >= 0 ||
                    root.indexOf("SD")    >= 0 ||
                    root.indexOf("External") >= 0) {
                    cardRoot = root;
                } else {
                    phoneRoot = root;
                }
            }

            String chosen = (cardRoot != null) ? cardRoot : phoneRoot;
            if (chosen == null) return null;

            String dir = "file:///" + chosen + SUB_DIR;
            ensureDir(dir);
            return dir;

        } catch (Exception e) {
            // JSR-75 not available or permission denied
            return null;
        }
    }

    /**
     * Create directory if it doesn't exist yet.
     */
    private void ensureDir(String dirUrl) {
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(dirUrl, Connector.READ_WRITE);
            if (!fc.exists()) {
                fc.mkdir();
            }
        } catch (Exception e) {
            // ignore – directory may already exist or access denied
        } finally {
            closeQuiet(fc);
        }
    }

    // ── Write file ─────────────────────────────────────────────────────────
    /**
     * Write text content to filename inside our base directory.
     * @return status message suitable for display.
     */
    public String writeFile(String filename, String content) {
        if (baseDir == null) return "Error: No file system access.\nJSR-75 not available.";
        if (filename == null || filename.length() == 0) return "Error: Empty filename.";

        // Ensure .py extension
        if (!filename.endsWith(".py")) filename = filename + ".py";

        String url = baseDir + filename;
        FileConnection fc = null;
        OutputStream   os = null;

        try {
            fc = (FileConnection) Connector.open(url, Connector.READ_WRITE);
            if (fc.exists()) {
                fc.truncate(0);          // overwrite existing
            } else {
                fc.create();
            }
            os = fc.openOutputStream();
            byte[] bytes = content.getBytes(ENCODING);
            os.write(bytes);
            os.flush();
            return "Saved: " + filename + "\nPath: " + url +
                   "\nSize: " + bytes.length + " bytes";
        } catch (Exception e) {
            return "Error saving file: " + e.getMessage();
        } finally {
            closeQuiet(os);
            closeQuiet(fc);
        }
    }

    // ── Read file ──────────────────────────────────────────────────────────
    /**
     * Read text content from filename.
     * @return file contents, or error message.
     */
    public String readFile(String filename) {
        if (baseDir == null) return "// JSR-75 not available";
        if (!filename.endsWith(".py")) filename = filename + ".py";

        String url = baseDir + filename;
        FileConnection fc = null;
        InputStream    is = null;

        try {
            fc = (FileConnection) Connector.open(url, Connector.READ);
            if (!fc.exists()) return "// File not found: " + filename;

            is = fc.openInputStream();
            long size = fc.fileSize();
            byte[] buf = new byte[(int) Math.min(size, 8192)]; // max 8 KB read
            int    read = is.read(buf);
            if (read < 0) return "";
            return new String(buf, 0, read, ENCODING);
        } catch (Exception e) {
            return "// Error reading: " + e.getMessage();
        } finally {
            closeQuiet(is);
            closeQuiet(fc);
        }
    }

    // ── Append to file ─────────────────────────────────────────────────────
    /**
     * Append a line to a log file (e.g. "output.log").
     */
    public String appendToFile(String filename, String line) {
        if (baseDir == null) return "JSR-75 unavailable";

        String url = baseDir + filename;
        FileConnection fc = null;
        OutputStream   os = null;

        try {
            fc = (FileConnection) Connector.open(url, Connector.READ_WRITE);
            if (!fc.exists()) fc.create();
            long existingSize = fc.fileSize();
            os = fc.openOutputStream(existingSize); // append position
            byte[] bytes = (line + "\n").getBytes(ENCODING);
            os.write(bytes);
            os.flush();
            return "Appended to " + filename;
        } catch (Exception e) {
            return "Error appending: " + e.getMessage();
        } finally {
            closeQuiet(os);
            closeQuiet(fc);
        }
    }

    // ── Delete file ────────────────────────────────────────────────────────
    public String deleteFile(String filename) {
        if (baseDir == null) return "JSR-75 unavailable";
        if (!filename.endsWith(".py")) filename += ".py";

        String url = baseDir + filename;
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(url, Connector.READ_WRITE);
            if (!fc.exists()) return "File not found: " + filename;
            fc.delete();
            return "Deleted: " + filename;
        } catch (Exception e) {
            return "Error deleting: " + e.getMessage();
        } finally {
            closeQuiet(fc);
        }
    }

    // ── List .py files ─────────────────────────────────────────────────────
    /**
     * @return array of .py filenames in our base directory, or empty array.
     */
    public String[] listPyFiles() {
        if (baseDir == null) return new String[0];

        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(baseDir, Connector.READ);
            if (!fc.exists()) return new String[0];

            java.util.Enumeration entries = fc.list("*.py", false);
            Vector files = new Vector();
            while (entries.hasMoreElements()) {
                files.addElement((String) entries.nextElement());
            }
            String[] arr = new String[files.size()];
            for (int i = 0; i < arr.length; i++) {
                arr[i] = (String) files.elementAt(i);
            }
            return arr;
        } catch (Exception e) {
            return new String[0];
        } finally {
            closeQuiet(fc);
        }
    }

    // ── File exists check ─────────────────────────────────────────────────
    public boolean fileExists(String filename) {
        if (baseDir == null) return false;
        if (!filename.endsWith(".py")) filename += ".py";
        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(baseDir + filename, Connector.READ);
            return fc.exists();
        } catch (Exception e) {
            return false;
        } finally {
            closeQuiet(fc);
        }
    }

    // ── Storage info ──────────────────────────────────────────────────────
    /**
     * @return human-readable storage status string.
     */
    public String getStorageInfo() {
        if (baseDir == null) return "JSR-75 not available on this device.";

        FileConnection fc = null;
        try {
            fc = (FileConnection) Connector.open(baseDir, Connector.READ);
            long total     = fc.totalSize();
            long available = fc.availableSize();
            long used      = fc.usedSize();
            return "Path: "      + baseDir       + "\n" +
                   "Total:  "    + (total     / 1024) + " KB\n" +
                   "Used:   "    + (used      / 1024) + " KB\n" +
                   "Free:   "    + (available / 1024) + " KB";
        } catch (Exception e) {
            return "Storage info error: " + e.getMessage();
        } finally {
            closeQuiet(fc);
        }
    }


    // ── Set custom user-defined path ──────────────────────────────────────
    /**
     * Override the auto-detected base directory with a user-supplied path.
     * The path should be a valid JSR-75 URL, e.g. "file:///SDCard/MyPython/"
     * or a bare path like "/SDCard/MyPython/" which will be auto-prefixed.
     */
    public void setCustomPath(String path) {
        if (path == null || path.length() == 0) return;
        // Normalise: ensure file:/// prefix and trailing /
        if (!path.startsWith("file:///")) {
            if (path.startsWith("/")) path = "file://" + path;
            else                      path = "file:///" + path;
        }
        if (!path.endsWith("/")) path = path + "/";
        ensureDir(path);
        baseDir = path;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public String getBaseDir()       { return baseDir; }
    public boolean isAvailable()     { return baseDir != null; }

    // ── Close helpers ─────────────────────────────────────────────────────
    private void closeQuiet(FileConnection fc) {
        if (fc != null) try { fc.close(); } catch (Exception e) {}
    }

    private void closeQuiet(OutputStream os) {
        if (os != null) try { os.close(); } catch (Exception e) {}
    }

    private void closeQuiet(InputStream is) {
        if (is != null) try { is.close(); } catch (Exception e) {}
    }
}
