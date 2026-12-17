import java.util.Hashtable;
import java.util.Vector;

/**
 * [3.1.1] Library manager: built-in subsets, installed libraries (lib/), and the repository.
 *
 * Every library is a SUBSET written for the phone: plain Python that stays inside what PY2ME
 * supports. A library file starts with a header line:
 *     # py2me-lib: name=e32 version=1.0 target=py2me subset=yes requires=a,b
 * The repository keeps the PY2ME subset of every library (plus, optionally, the full desktop version):
 * the app downloads the PY2ME subset. Missing "requires" are installed too.
 */
final class LibManager extends UiList {

    private static final String[] ITEMS = { "Built-in libraries", "Installed (lib/)", "Repository (download)" };
    private static final int[] ICONS = { Theme.I_PYTHON, Theme.I_FOLDER, Theme.I_CLOUD };

    LibManager(PythonIDE ide) {
        super(ide, "Libraries", ITEMS, new String[] { PyCompat.NAMES.length + " subsets inside the app: re, json, e32...",
            "Libraries you downloaded or wrote", "The PY2ME subset of each library" }, ICONS);
    }

    protected void onPick(int i) {
        if (i == 0) builtin();
        else if (i == 1) installed();
        else repository();
    }

    // ---- header ----

    /** key=value pairs of the "# py2me-lib:" header (empty table when there is none). */
    static Hashtable header(String src) {
        Hashtable h = new Hashtable();
        if (src == null) return h;
        int nl = src.indexOf('\n');
        String first = nl < 0 ? src : src.substring(0, nl);
        int c = first.indexOf("py2me-lib:");
        if (c < 0) return h;
        Vector parts = Online.split(first.substring(c + 10).trim(), ' ');
        for (int i = 0; i < parts.size(); i++) {
            String p = (String) parts.elementAt(i);
            int eq = p.indexOf('=');
            if (eq > 0) h.put(p.substring(0, eq), p.substring(eq + 1));
        }
        return h;
    }

    static boolean isBuiltin(String name) {
        for (int i = 0; i < PyCompat.NAMES.length; i++) if (PyCompat.NAMES[i].equals(name)) return true;
        return name.equals("math") || name.equals("random") || name.equals("time") || name.equals("sys")
            || name.equals("os") || name.equals("pygame");
    }

    // ---- lists ----

    private void builtin() {
        final String[] t = new String[PyCompat.NAMES.length];
        final String[] s = new String[t.length];
        int[] ic = new int[t.length];
        for (int i = 0; i < t.length; i++) {
            t[i] = PyCompat.NAMES[i];
            Hashtable h = header(PyCompat.source(t[i]));
            s[i] = "v" + (h.get("version") != null ? (String) h.get("version") : "1") + (h.get("requires") != null && ((String) h.get("requires")).length() > 0 ? "  needs " + h.get("requires") : "");
            ic[i] = Theme.I_PYTHON;
        }
        final LibManager home = this;
        ide.show(new UiList(ide, "Built-in libraries", t, s, ic) {
            protected void onBack() { ide.show(home); }

            protected void onPick(int i) {
                String src = PyCompat.source(t[i]);
                int nl = src.indexOf('\n');
                StringBuffer sb = new StringBuffer("import " + t[i] + "\n\n");
                int p = 0, n = 0;
                while (p < src.length() && n < 12 && src.charAt(p) == '#') {            // the leading comment block
                    int e = src.indexOf('\n', p);
                    if (e < 0) e = src.length();
                    String l = src.substring(p, e);
                    if (l.indexOf("py2me-lib:") < 0) sb.append(l.length() > 2 ? l.substring(2) : "").append('\n');
                    p = e + 1;
                    n++;
                }
                ide.alert(t[i], sb.toString());
            }
        });
    }

    private void installed() {
        final FileManager fm = ide.getFileManager();
        final Vector names = new Vector();
        final Vector info = new Vector();
        work("Reading lib/...", new Runnable() {
            public void run() {
                String[] l = fm.listDir("lib/");
                if (l == null) return;
                for (int i = 0; i < l.length; i++) {
                    if (!l[i].endsWith(".py")) continue;
                    String src = fm.readFile("lib/" + l[i]);
                    Hashtable h = header(src);
                    names.addElement(l[i].substring(0, l[i].length() - 3));
                    info.addElement(h.get("version") == null ? "no header (your own file)"
                        : "v" + h.get("version") + " target " + (h.get("target") == null ? "?" : (String) h.get("target")));
                }
            }
        }, new Runnable() {
            public void run() {
                if (names.size() == 0) {
                    ide.alert("Libraries", "lib/ is empty. Download libraries from the Repository, or put your own .py files there.");
                    return;
                }
                final String[] t = new String[names.size()];
                final String[] s = new String[t.length];
                int[] ic = new int[t.length];
                for (int i = 0; i < t.length; i++) { t[i] = (String) names.elementAt(i); s[i] = (String) info.elementAt(i); ic[i] = Theme.I_CODE; }
                final LibManager home = LibManager.this;
                ide.show(new UiList(ide, "Installed", t, s, ic) {
                    protected void onBack() { ide.show(home); }

                    protected void onPick(int i) { installedMenu(t[i]); }
                });
            }
        });
    }

    private void installedMenu(final String name) {
        final LibManager home = this;
        ide.show(new UiList(ide, name, new String[] { "Open in editor", "Update from repository", "Delete" }, null,
                new int[] { Theme.I_EDIT, Theme.I_CLOUD, Theme.I_TRASH }) {
            protected void onBack() { ide.show(home); }

            protected void onPick(int i) {
                FileManager fm = ide.getFileManager();
                if (i == 0) ide.openGeneratedCode("lib/" + name + ".py", fm.readFile("lib/" + name + ".py"));
                else if (i == 1) install(name, null);
                else { ide.alert("Libraries", fm.deleteFile("lib/" + name + ".py")); ide.show(home); }
            }
        });
    }

    // ---- repository ----

    private void repository() {
        final Object[] res = new Object[1];
        work("Loading the repository...", new Runnable() {
            public void run() {
                try {
                    res[0] = Online.fetchFeed().get("_libs");
                } catch (Exception e) {
                    res[0] = "Could not load: " + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() {
                if (res[0] instanceof String) { ide.alert("Libraries", (String) res[0]); return; }
                Vector libs = (Vector) res[0];
                if (libs.size() == 0) { ide.alert("Libraries", "The repository is empty for now."); return; }
                final String[][] l = new String[libs.size()][];
                String[] t = new String[l.length];
                String[] s = new String[l.length];
                int[] ic = new int[l.length];
                for (int i = 0; i < l.length; i++) {
                    l[i] = Online.lib((String) libs.elementAt(i));
                    t[i] = l[i][1] + " " + l[i][2];
                    s[i] = "[" + (l[i][6].length() > 0 ? l[i][6] : "py2me") + "] " + l[i][4];
                    ic[i] = Theme.I_CODE;
                }
                final LibManager home = LibManager.this;
                ide.show(new UiList(ide, "Repository", t, s, ic) {
                    protected void onBack() { ide.show(home); }

                    protected void onPick(int i) { install(l[i][0], l); }
                });
            }
        });
    }

    /** Downloads the subset of lib `id` for the chosen target, plus the libraries it requires. */
    private void install(final String id, final String[][] known) {
        final String[] res = new String[1];
        work("Installing " + id + "...", new Runnable() {
            public void run() {
                try {
                    Vector libs = (Vector) Online.fetchFeed().get("_libs");
                    Hashtable byId = new Hashtable();
                    for (int i = 0; i < libs.size(); i++) {
                        String[] a = Online.lib((String) libs.elementAt(i));
                        byId.put(a[0], a);
                    }
                    StringBuffer log = new StringBuffer();
                    installOne(id, byId, log, 0);
                    res[0] = log.toString();
                } catch (Exception e) {
                    res[0] = "Install failed: " + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() { ide.alert("Libraries", res[0]); }
        });
    }

    private void installOne(String id, Hashtable byId, StringBuffer log, int depth) throws Exception {
        String[] lib = (String[]) byId.get(id);
        if (lib == null) throw new Exception(id + " is not in the repository");
        if (depth > 4) throw new Exception("libraries require each other in a loop");
        FileManager fm = ide.getFileManager();
        String src = Online.get(Online.libSubsetUrl(lib));
        try {
            PyParser.parse(src);                                         // never install a broken module
        } catch (PySyntaxError e) {
            throw new Exception(id + ": syntax error line " + e.line + ": " + e.getMessage());
        }
        fm.makeDir("lib");
        fm.writeFile("lib/" + id + ".py", src);
        log.append("Installed ").append(id).append(' ').append(lib[2]).append(" [").append(Online.libTarget).append("]\n");
        Vector req = Online.split(lib[7], ',');
        for (int i = 0; i < req.size(); i++) {
            String r = ((String) req.elementAt(i)).trim();
            if (r.length() == 0 || isBuiltin(r) || fm.fileSize("lib/" + r + ".py") >= 0) continue;
            installOne(r, byId, log, depth + 1);
        }
        log.append("Use it: import ").append(id);
    }
}
