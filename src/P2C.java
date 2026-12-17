import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

/**
 * [3.1.1] PY2ME package (.p2c): "compile & pack".
 *
 * Packing parses every module (a script with a syntax error is refused, with file and line),
 * follows the imports to collect the user's own modules, optionally strips comments, and writes
 * one text file with a checksum. Running a .p2c loads all modules from memory, so a game made
 * of several files is shared as one file.
 *
 * This is NOT CPython .pyc bytecode: .pyc is tied to one CPython version and cannot run on
 * PY2ME. A .p2c only runs in PY2ME (and in tools/p2c_tool.py on a desktop, which unpacks it).
 *
 * Assets: images, sounds, text and data files used by the code are packed too. They are
 * found from the file names written in the code ("hero.png", "levels/1.txt", f-strings
 * excepted), plus the assets/ folder and any extra files or folders the user lists.
 * When the package runs, assets are copied into its sandbox folder, so file_read,
 * gfx_load_image, snd_load, open() and pygame.image.load find them under the same names.
 *
 * Format (UTF-8 text):
 *   P2C1
 *   name=..  author=..  version=..  main=main.py  files=N  assets=N  sum=adler32-hex
 *   #file &lt;path&gt; &lt;chars&gt;\n&lt;source&gt;\n         (repeated)
 *   #asset &lt;path&gt; &lt;bytes&gt; &lt;b64chars&gt;\n&lt;base64&gt;\n  (repeated)
 */
final class P2C {

    String name = "app";
    String author = "";
    String version = "1.0";
    String main = "main.py";
    String kind = "app";                          // [3.1.1] "app" or "game" (Py2Runner catalogue)
    final Hashtable files = new Hashtable();      // "pkg/mod.py" -> source
    final Vector order = new Vector();            // paths in pack order
    final Vector warnings = new Vector();
    final Hashtable assets = new Hashtable();     // [3.1.1] "img/hero.png" -> byte[]
    final Vector assetOrder = new Vector();
    private final Vector refs = new Vector();     // file names seen in string constants

    static final String[] ASSET_EXT = { ".png", ".jpg", ".jpeg", ".gif", ".bmp", ".wav", ".mid", ".midi", ".mp3",
        ".amr", ".aac", ".ogg", ".m4a", ".txt", ".json", ".csv", ".dat", ".xml", ".map", ".lvl", ".p2b", ".ini",
        ".cfg", ".bin", ".ttf", ".fnt", ".tmx", ".html", ".htm", ".md", ".sav" };
    static final int ASSET_MAX_TOTAL = 3 * 1024 * 1024;          // keep packages loadable on phones
    private int assetTotal = 0;

    static final String[] NATIVE = { "math", "random", "time" };

    // ------------------------------------------------------------------ build

    /**
     * Collects mainSrc and every user module it imports (storage folder, modules/, lib/).
     * @return null on success, or an error message (syntax error, unreadable module).
     */
    String collect(FileManager fm, String mainName, String mainSrc) {
        int slash = mainName.lastIndexOf('/');
        main = slash >= 0 ? mainName.substring(slash + 1) : mainName;
        if (!main.endsWith(".py")) main = main + ".py";
        Vector queue = new Vector();
        String err = add(main, mainSrc, queue);
        if (err != null) return err;
        while (queue.size() > 0) {
            String[] job = (String[]) queue.elementAt(0);      // { module name, importing path }
            queue.removeElementAt(0);
            String mod = job[0];
            if (isBuiltinModule(mod)) continue;
            String rel = mod.replace('.', '/');
            if (files.get(rel + ".py") != null || files.get(rel + "/__init__.py") != null) continue;
            String[] found = find(fm, rel);
            if (found == null) {
                if (!warnings.contains(mod)) warnings.addElement(mod);
                continue;
            }
            err = add(found[0], found[1], queue);
            if (err != null) return err;
            int dot = mod.lastIndexOf('.');                    // parents of pkg.sub are packages too
            if (dot > 0) queue.addElement(new String[] { mod.substring(0, dot), found[0] });
        }
        return null;
    }

    private static boolean isBuiltinModule(String mod) {
        String top = mod.indexOf('.') > 0 ? mod.substring(0, mod.indexOf('.')) : mod;
        for (int i = 0; i < NATIVE.length; i++) if (NATIVE[i].equals(top)) return true;
        return PyLibs.source(top) != null;
    }

    private static String[] find(FileManager fm, String rel) {
        String[] dirs = { "", "modules/", "lib/" };
        for (int i = 0; i < dirs.length; i++) {
            String s = fm.readFile(dirs[i] + rel + ".py");
            if (s != null) return new String[] { rel + ".py", s };
            s = fm.readFile(dirs[i] + rel + "/__init__.py");
            if (s != null) return new String[] { rel + "/__init__.py", s };
        }
        return null;
    }

    private String add(String path, String src, Vector queue) {
        PyNode[] prog;
        try {
            prog = PyParser.parse(src);
        } catch (PySyntaxError e) {
            return path + " line " + e.line + ": SyntaxError: " + e.getMessage();
        }
        files.put(path, src);
        order.addElement(path);
        String pkg = path.endsWith("/__init__.py") ? path.substring(0, path.length() - 12)
                   : (path.lastIndexOf('/') > 0 ? path.substring(0, path.lastIndexOf('/')) : "");
        walk(prog, pkg.replace('/', '.'), path, queue);
        return null;
    }

    private void walk(PyNode[] ns, String pkg, String path, Vector queue) {
        if (ns == null) return;
        for (int i = 0; i < ns.length; i++) walk(ns[i], pkg, path, queue);
    }

    private void walk(PyNode n, String pkg, String path, Vector queue) {
        if (n == null) return;
        if (n.kind == PyNode.CONST && n.val instanceof String) {      // [3.1.1] asset file names
            String s = ((String) n.val).trim();
            if (s.length() > 2 && s.length() < 160 && isAssetName(s) && !refs.contains(s)) refs.addElement(s);
        }
        if (n.kind == PyNode.IMPORT && n.names != null) {
            for (int i = 0; i < n.names.length; i++) queue.addElement(new String[] { n.names[i], path });
        } else if (n.kind == PyNode.FROM && n.name != null) {
            String m = n.name;
            if (m.startsWith(".")) {
                int dots = 0;
                while (dots < m.length() && m.charAt(dots) == '.') dots++;
                String base = pkg;
                for (int k = 1; k < dots && base.length() > 0; k++) {
                    int d = base.lastIndexOf('.');
                    base = d > 0 ? base.substring(0, d) : "";
                }
                String rest = m.substring(dots);
                m = base.length() == 0 ? rest : (rest.length() == 0 ? base : base + "." + rest);
            }
            if (m.length() > 0) queue.addElement(new String[] { m, path });
            if (n.names != null) {
                for (int i = 0; i < n.names.length; i++) {          // "from pkg import submodule"
                    String sub = m.length() == 0 ? n.names[i] : m + "." + n.names[i];
                    queue.addElement(new String[] { sub, path });
                }
            }
        }
        walk(n.a, pkg, path, queue);
        walk(n.b, pkg, path, queue);
        walk(n.c, pkg, path, queue);
        walk(n.list, pkg, path, queue);
        walk(n.list2, pkg, path, queue);
        walk(n.list3, pkg, path, queue);
    }

    // ------------------------------------------------------------------ assets

    static boolean isAssetName(String s) {
        String l = s.toLowerCase();
        if (l.indexOf('\n') >= 0 || l.indexOf(' ') >= 0 && l.indexOf('/') < 0) return false;
        for (int i = 0; i < ASSET_EXT.length; i++) if (l.endsWith(ASSET_EXT[i])) return true;
        return false;
    }

    /**
     * [3.1.1] Packs the files named in the code, the assets/ folder (when wanted) and the extra
     * files/folders listed by the user ("data.txt, sprites/"). Paths are relative to the
     * storage folder; absolute paths and JAR resources ("/x.png") are left out.
     */
    void collectAssets(FileManager fm, String extra, boolean assetsDir) {
        for (int i = 0; i < refs.size(); i++) addAsset(fm, (String) refs.elementAt(i), false);
        if (assetsDir && fm.isDir("assets")) addFolder(fm, "assets/", 0);
        if (extra != null) {
            Vector parts = Online.split(extra, ',');
            for (int i = 0; i < parts.size(); i++) {
                String p = ((String) parts.elementAt(i)).trim();
                if (p.length() == 0) continue;
                if (p.endsWith("/") || fm.isDir(p)) addFolder(fm, p.endsWith("/") ? p : p + "/", 0);
                else addAsset(fm, p, true);
            }
        }
    }

    private void addFolder(FileManager fm, String dir, int depth) {
        if (depth > 4) return;
        String[] l = fm.listDir(dir);
        if (l == null) return;
        for (int i = 0; i < l.length; i++) {
            if (l[i].endsWith("/")) addFolder(fm, dir + l[i], depth + 1);
            else if (!l[i].endsWith(".py") && !l[i].endsWith(".p2c")) addAsset(fm, dir + l[i], true);
        }
    }

    private void addAsset(FileManager fm, String path, boolean explicit) {
        String p = path.replace('\\', '/');
        while (p.startsWith("./")) p = p.substring(2);
        if (p.startsWith("/") || p.indexOf(":") >= 0 || p.indexOf("..") >= 0) return;   // JAR resource / absolute
        if (assets.get(p) != null || files.get(p) != null) return;
        byte[] d = fm.readBytes(p);
        if (d == null) {
            if (explicit && !warnings.contains(p)) warnings.addElement(p);
            return;
        }
        if (assetTotal + d.length > ASSET_MAX_TOTAL) {
            if (!warnings.contains(p + " (too big)")) warnings.addElement(p + " (too big for one package)");
            return;
        }
        assetTotal += d.length;
        assets.put(p, d);
        assetOrder.addElement(p);
    }

    /** Copies the assets into a folder (the sandbox) when missing or changed. @return error or null */
    String extractAssets(FileManager to) {
        for (int i = 0; i < assetOrder.size(); i++) {
            String p = (String) assetOrder.elementAt(i);
            byte[] d = (byte[]) assets.get(p);
            if (to.fileSize(p) == d.length) continue;
            int slash = p.lastIndexOf('/');
            if (slash > 0) {
                for (int k = p.indexOf('/'); k > 0 && k <= slash; k = p.indexOf('/', k + 1)) to.makeDir(p.substring(0, k));
            }
            String r = to.writeBytes(p, d);
            if (r != null && r.startsWith("Error")) return p + ": " + r;
        }
        return null;
    }

    // ------------------------------------------------------------------ base64

    private static final String B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

    static String b64(byte[] d) {
        StringBuffer sb = new StringBuffer((d.length + 2) / 3 * 4 + d.length / 57 + 1);
        for (int i = 0; i < d.length; i += 3) {
            int b0 = d[i] & 255;
            int b1 = i + 1 < d.length ? d[i + 1] & 255 : 0;
            int b2 = i + 2 < d.length ? d[i + 2] & 255 : 0;
            sb.append(B64.charAt(b0 >> 2)).append(B64.charAt(((b0 & 3) << 4) | (b1 >> 4)));
            sb.append(i + 1 < d.length ? B64.charAt(((b1 & 15) << 2) | (b2 >> 6)) : '=');
            sb.append(i + 2 < d.length ? B64.charAt(b2 & 63) : '=');
            if ((i / 3 + 1) % 19 == 0) sb.append('\n');           // 76-char lines
        }
        return sb.toString();
    }

    static byte[] unb64(String s, int len) {
        byte[] out = new byte[len];
        int o = 0, acc = 0, bits = 0;
        for (int i = 0; i < s.length() && o < len; i++) {
            int v = B64.indexOf(s.charAt(i));
            if (v < 0) continue;                                   // newlines, '='
            acc = (acc << 6) | v;
            bits += 6;
            if (bits >= 8) {
                bits -= 8;
                out[o++] = (byte) ((acc >> bits) & 255);
            }
        }
        if (o != len) throw new IllegalArgumentException("asset data is cut short");
        return out;
    }

    /** "from pkg import name" also queues pkg.name; drop warnings for those that are plain names. */
    String warningText() {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < warnings.size(); i++) {
            String w = (String) warnings.elementAt(i);
            int dot = w.lastIndexOf('.');
            if (dot > 0 && (files.get(w.substring(0, dot).replace('.', '/') + ".py") != null
                    || files.get(w.substring(0, dot).replace('.', '/') + "/__init__.py") != null
                    || isBuiltinModule(w.substring(0, dot)))) continue;   // imported name, not a module
            if (sb.length() > 0) sb.append(", ");
            sb.append(w);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ text form

    String toText(boolean stripComments) {
        StringBuffer body = new StringBuffer();
        for (int i = 0; i < order.size(); i++) {
            String p = (String) order.elementAt(i);
            String s = (String) files.get(p);
            if (stripComments) {
                s = PyLexer.stripComments(s);
                files.put(p, s);
            }
            body.append("#file ").append(p).append(' ').append(s.length()).append('\n').append(s).append('\n');
        }
        for (int i = 0; i < assetOrder.size(); i++) {
            String p = (String) assetOrder.elementAt(i);
            byte[] d = (byte[]) assets.get(p);
            String enc = b64(d);
            body.append("#asset ").append(p).append(' ').append(d.length).append(' ').append(enc.length()).append('\n')
                .append(enc).append('\n');
        }
        StringBuffer sb = new StringBuffer();
        sb.append("P2C1\n");
        sb.append("name=").append(oneLine(name)).append('\n');
        sb.append("author=").append(oneLine(author)).append('\n');
        sb.append("version=").append(oneLine(version)).append('\n');
        sb.append("main=").append(main).append('\n');
        sb.append("type=").append(kind).append('\n');
        sb.append("files=").append(order.size()).append('\n');
        sb.append("assets=").append(assetOrder.size()).append('\n');
        sb.append("sum=").append(Long.toString(adler(body.toString()), 16)).append('\n');
        sb.append(body);
        return sb.toString();
    }

    /** @return the package, or throws IllegalArgumentException with a readable reason. */
    static P2C parse(String text) {
        if (text == null || !text.startsWith("P2C1")) throw new IllegalArgumentException("not a PY2ME package (P2C1 header missing)");
        P2C p = new P2C();
        int pos = text.indexOf('\n') + 1;
        String sum = null;
        int expect = -1;
        while (pos > 0 && pos < text.length() && !text.startsWith("#file ", pos)) {
            int nl = text.indexOf('\n', pos);
            if (nl < 0) nl = text.length();
            String line = text.substring(pos, nl);
            int eq = line.indexOf('=');
            if (eq > 0) {
                String k = line.substring(0, eq);
                String v = line.substring(eq + 1);
                if (k.equals("name")) p.name = v;
                else if (k.equals("author")) p.author = v;
                else if (k.equals("version")) p.version = v;
                else if (k.equals("main")) p.main = v;
                else if (k.equals("type")) p.kind = v.trim();
                else if (k.equals("sum")) sum = v;
                else if (k.equals("files")) expect = Integer.parseInt(v.trim());
            }
            pos = nl + 1;
        }
        int bodyStart = pos;
        while (pos < text.length() && (text.startsWith("#file ", pos) || text.startsWith("#asset ", pos))) {
            boolean asset = text.startsWith("#asset ", pos);
            int nl = text.indexOf('\n', pos);
            String hdr = text.substring(pos + (asset ? 7 : 6), nl);
            int sp = hdr.lastIndexOf(' ');
            int len = Integer.parseInt(hdr.substring(sp + 1).trim());
            String path = hdr.substring(0, sp);
            int bytes = 0;
            if (asset) {                                   // "#asset path bytes b64chars"
                int sp2 = path.lastIndexOf(' ');
                bytes = Integer.parseInt(path.substring(sp2 + 1).trim());
                path = path.substring(0, sp2);
            }
            int start = nl + 1;
            if (start + len > text.length()) throw new IllegalArgumentException("package is cut short (" + path + ")");
            if (asset) {
                p.assets.put(path, unb64(text.substring(start, start + len), bytes));
                p.assetOrder.addElement(path);
            } else {
                p.files.put(path, text.substring(start, start + len));
                p.order.addElement(path);
            }
            pos = start + len + 1;
        }
        if (sum != null) {
            long got = adler(text.substring(bodyStart, Math.min(pos, text.length())));
            if (!Long.toString(got, 16).equals(sum.trim())) throw new IllegalArgumentException("checksum mismatch: the file is damaged");
        }
        if (expect >= 0 && expect != p.order.size()) throw new IllegalArgumentException("expected " + expect + " files, found " + p.order.size());
        if (p.files.get(p.main) == null) throw new IllegalArgumentException("main script " + p.main + " is missing");
        return p;
    }

    String mainSource() { return (String) files.get(main); }

    String info() {
        StringBuffer sb = new StringBuffer();
        sb.append("Name: ").append(name).append('\n');
        sb.append("Author: ").append(author.length() == 0 ? "-" : author).append('\n');
        sb.append("Version: ").append(version).append('\n');
        sb.append("Main: ").append(main).append("   Type: ").append(kind).append('\n');
        sb.append("Modules (").append(order.size()).append("):\n");
        int total = 0;
        Enumeration e = order.elements();
        while (e.hasMoreElements()) {
            String p = (String) e.nextElement();
            int n = ((String) files.get(p)).length();
            total += n;
            sb.append("  ").append(p).append("  ").append(n).append(" chars\n");
        }
        sb.append("Total: ").append(total).append(" chars");
        if (assetOrder.size() > 0) {
            sb.append("\nAssets (").append(assetOrder.size()).append("):\n");
            int bytes = 0;
            for (int i = 0; i < assetOrder.size(); i++) {
                String a = (String) assetOrder.elementAt(i);
                int n = ((byte[]) assets.get(a)).length;
                bytes += n;
                if (i < 40) sb.append("  ").append(a).append("  ").append(n).append(" bytes\n");
            }
            if (assetOrder.size() > 40) sb.append("  ...\n");
            sb.append("Assets total: ").append(bytes / 1024).append(" KB");
        }
        return sb.toString();
    }

    /** File-name-safe version of an app name. */
    static String safeName(String name) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < name.length() && sb.length() < 40; i++) {
            char c = name.charAt(i);
            sb.append(((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '-') ? c : '_');
        }
        return sb.length() == 0 ? "app" : sb.toString();
    }

    /** [3.1.1] A single script (.py) or block program (.p2b) as a one-module package. */
    static P2C single(String fileName, String text) {
        P2C p = new P2C();
        String base = fileName;
        int sl = base.lastIndexOf('/');
        if (sl >= 0) base = base.substring(sl + 1);
        boolean blocks = base.endsWith(".p2b");
        if (base.endsWith(".py")) base = base.substring(0, base.length() - 3);
        else if (blocks) base = base.substring(0, base.length() - 4);
        p.name = base;
        p.main = base + ".py";
        String src = blocks ? Blocks.toPython(Blocks.fromText(text)) : text;
        p.files.put(p.main, src);
        p.order.addElement(p.main);
        return p;
    }

    private static String oneLine(String s) {
        return s == null ? "" : s.replace('\n', ' ').replace('\r', ' ').trim();
    }

    static long adler(String s) {
        long a = 1, b = 0;
        for (int i = 0; i < s.length(); i++) {
            a = (a + (s.charAt(i) & 0xFFFF)) % 65521;
            b = (b + a) % 65521;
        }
        return (b << 16) | a;
    }
}
