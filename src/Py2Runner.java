import java.util.Hashtable;
import java.util.Vector;

/**
 * [3.1.1] Py2Runner: test other developers' apps and games.
 *
 * Sources: any folder of the phone (memory card, phone memory) through JSR-75 FileConnection,
 * the apps/ folder, and the online catalogue of the website (apps.php: Apps and Games).
 * Opens .p2c packages, plain .py scripts and .p2b block programs. Everything runs in the
 * sandbox: the app only writes inside sandbox/NAME/ and its assets are copied there.
 */
final class Py2Runner extends UiList {

    private static final String[] ITEMS = { "Browse this phone (JSR-75)", "My apps (apps/)", "Online apps", "Online games" };
    private static final String[] SUBS = { "Memory card and phone memory: .p2c .py .p2b", "Packed and downloaded apps",
        "Catalogue of the PY2ME website", "Catalogue of the PY2ME website" };
    private static final int[] ICONS = { Theme.I_SDCARD, Theme.I_APP, Theme.I_GLOBE, Theme.I_GAME };

    Py2Runner(PythonIDE ide) {
        super(ide, "Py2Runner", ITEMS, SUBS, ICONS);
    }

    protected void onPick(int i) {
        if (i == 0) browse(null);
        else if (i == 1) myApps();
        else online(i == 3 ? "game" : "app");
    }

    static boolean runnable(String n) {
        String l = n.toLowerCase();
        return l.endsWith(".p2c") || l.endsWith(".py") || l.endsWith(".p2b");
    }

    // ------------------------------------------------------------ JSR-75 browser

    /** dir = null: list the roots; else an absolute URL "file:///e:/folder/". */
    private void browse(final String dir) {
        final FileManager fm = ide.getFileManager();
        final Vector names = new Vector();
        final Vector targets = new Vector();
        final Vector icons = new Vector();
        work(dir == null ? "Reading memories..." : "Reading folder...", new Runnable() {
            public void run() {
                if (dir == null) {
                    String[] roots = fm.listRoots();
                    for (int i = 0; i < roots.length; i++) {
                        names.addElement(roots[i].substring(roots[i].indexOf("///") + 3));
                        targets.addElement(roots[i].endsWith("/") ? roots[i] : roots[i] + "/");
                        icons.addElement(new Integer(Theme.I_SDCARD));
                    }
                    return;
                }
                names.addElement(".. (up)");
                String parent = FileManager.parentOf(dir);
                targets.addElement(parent == null || parent.equals(dir) || parent.length() <= 8 ? "" : parent);
                icons.addElement(new Integer(Theme.I_UP));
                String[] l = fm.listDir(dir);
                if (l == null) return;
                for (int i = 0; i < l.length; i++) {
                    if (l[i].endsWith("/")) {
                        names.addElement(l[i]);
                        targets.addElement(dir + l[i]);
                        icons.addElement(new Integer(Theme.I_FOLDER));
                    }
                }
                for (int i = 0; i < l.length; i++) {
                    if (!l[i].endsWith("/") && runnable(l[i])) {
                        names.addElement(l[i]);
                        targets.addElement(dir + l[i]);
                        String lo = l[i].toLowerCase();
                        icons.addElement(new Integer(lo.endsWith(".p2c") ? Theme.I_PACKAGE : lo.endsWith(".p2b") ? Theme.I_BLOCKS : Theme.I_CODE));
                    }
                }
            }
        }, new Runnable() {
            public void run() {
                if (names.size() == 0) {
                    ide.alert("Py2Runner", "No memory found: this phone may not support JSR-75 file access.");
                    return;
                }
                final Py2Runner home = Py2Runner.this;
                ide.show(new UiList(ide, dir == null ? "This phone" : dir.substring(dir.indexOf("///") + 3), arr(names), null, ints(icons)) {
                    protected void onBack() { ide.show(home); }

                    protected void onPick(int i) {
                        String t = (String) targets.elementAt(i);
                        if (i == 0 && dir != null) {
                            if (t.length() == 0) browse(null);
                            else browse(t);
                        } else if (t.endsWith("/")) {
                            browse(t);
                        } else {
                            ide.runnerOpen(t);
                        }
                    }
                });
            }
        });
    }

    // ------------------------------------------------------------ apps/ folder

    private void myApps() {
        final FileManager fm = ide.getFileManager();
        final Vector found = new Vector();
        work("Looking for apps...", new Runnable() {
            public void run() {
                String[] dirs = { "", "apps/", "apps/online/" };
                for (int d = 0; d < dirs.length; d++) {
                    String[] l = fm.listDir(dirs[d]);
                    if (l == null) continue;
                    for (int i = 0; i < l.length; i++) {
                        if (l[i].toLowerCase().endsWith(".p2c")) found.addElement(dirs[d] + l[i]);
                    }
                }
            }
        }, new Runnable() {
            public void run() {
                if (found.size() == 0) {
                    ide.alert("Py2Runner", "No .p2c apps yet. Make one with Pack app, or download one from Online apps / games.");
                    return;
                }
                final String[] t = arr(found);
                int[] ic = new int[t.length];
                for (int i = 0; i < ic.length; i++) ic[i] = Theme.I_PACKAGE;
                final Py2Runner home = Py2Runner.this;
                ide.show(new UiList(ide, "My apps", t, null, ic) {
                    protected void onBack() { ide.show(home); }

                    protected void onPick(int i) { ide.runnerOpen(t[i]); }
                });
            }
        });
    }

    // ------------------------------------------------------------ online catalogue

    private void online(final String kind) {
        final Object[] res = new Object[1];
        work("Loading the catalogue...", new Runnable() {
            public void run() {
                try {
                    Hashtable f = Online.fetchFeed();
                    Vector all = (Vector) f.get("_apps");
                    Vector mine = new Vector();
                    for (int i = 0; i < all.size(); i++) {
                        String[] a = Online.app((String) all.elementAt(i));
                        if (a[4].equals(kind)) mine.addElement(a);
                    }
                    res[0] = mine;
                } catch (Exception e) {
                    res[0] = "Could not load the catalogue: " + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() {
                if (res[0] instanceof String) { ide.alert("Py2Runner", (String) res[0]); return; }
                final Vector v = (Vector) res[0];
                if (v.size() == 0) {
                    ide.alert("Py2Runner", "No " + kind + " in the catalogue yet. Publish yours on the website (Apps & games).");
                    return;
                }
                String[] t = new String[v.size()];
                String[] s = new String[v.size()];
                int[] ic = new int[v.size()];
                for (int i = 0; i < t.length; i++) {
                    String[] a = (String[]) v.elementAt(i);
                    t[i] = a[1] + " " + a[2];
                    s[i] = a[3] + ": " + a[5];
                    ic[i] = kind.equals("game") ? Theme.I_GAME : Theme.I_APP;
                }
                final Py2Runner home = Py2Runner.this;
                ide.show(new UiList(ide, kind.equals("game") ? "Online games" : "Online apps", t, s, ic) {
                    protected void onBack() { ide.show(home); }

                    protected void onPick(int i) { download((String[]) v.elementAt(i)); }
                });
            }
        });
    }

    private void download(final String[] a) {
        final String[] res = new String[2];
        work("Downloading " + a[1] + "...", new Runnable() {
            public void run() {
                try {
                    if (a[6].length() == 0) throw new Exception("no download address");
                    String text = Online.get(a[6]);
                    if (!text.startsWith("P2C1")) throw new Exception("the answer is not a .p2c package");
                    FileManager fm = ide.getFileManager();
                    fm.makeDir("apps");
                    fm.makeDir("apps/online");
                    String path = "apps/online/" + P2C.safeName(a[0]) + ".p2c";
                    fm.writeFile(path, text);
                    res[0] = path;
                    res[1] = text;
                } catch (Exception e) {
                    res[0] = null;
                    res[1] = "Download failed: " + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() {
                if (res[0] == null) ide.alert("Py2Runner", res[1]);
                else ide.runnerOpenText(res[0], res[1]);
            }
        });
    }

    // ------------------------------------------------------------ helpers

    private static String[] arr(Vector v) {
        String[] a = new String[v.size()];
        v.copyInto(a);
        return a;
    }

    private static int[] ints(Vector v) {
        int[] a = new int[v.size()];
        for (int i = 0; i < a.length; i++) a[i] = ((Integer) v.elementAt(i)).intValue();
        return a;
    }
}
