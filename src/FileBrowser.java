import javax.microedition.lcdui.TextField;

/**
 * Two screens that expose the JSR-75 layer to the user:
 *
 *  - Storage folder: type any folder (file:///e:/py2me/), pick a memory root,
 *    browse for it, or go back to the automatic choice. It is remembered.
 *  - Files: browse every memory of the phone (roots, SD card, folders), open
 *    text files in the editor, create / rename / delete, and use the folder
 *    you are in as the storage folder.
 */
public class FileBrowser {

    private static final String ROOTS = "file:///";
    private static final String[] TEXT_EXT = {
        ".py", ".txt", ".md", ".json", ".csv", ".ini", ".cfg", ".conf", ".log", ".xml", ".html", ".htm", ".properties"
    };
    private static final String[] SOUND_EXT = { ".mid", ".midi", ".wav", ".mp3", ".amr", ".aac", ".ogg", ".m4a", ".awb" };

    private final PythonIDE ide;
    private final FileManager fm;

    public FileBrowser(PythonIDE ide, FileManager fm) {
        this.ide = ide;
        this.fm = fm;
    }

    // ======================================================================
    // Storage folder screen
    // ======================================================================

    void showStorage() { showStorage(null); }

    private void showStorage(String prefill) {
        ide.show(new StorageForm(prefill));
    }

    private final class StorageForm extends PyForm {
        private final int rowUrl, rowRoots, rowBrowse, rowAuto;

        StorageForm(String prefill) {
            super(FileBrowser.this.ide, "Storage folder", "Apply");
            String base = fm.getBaseDir();
            addInfo("Current folder", base != null ? base : "(none - set one below)");
            addInfo("About",
                "Scripts, modules (.py), images and sounds are read from here. Any memory works, e.g. "
                + "file:///e:/py2me/ . Absolute paths in scripts still reach other folders.");
            String start = prefill != null ? prefill : (base != null ? base : "file:///e:/py2me/");
            rowUrl = addText("Folder", start, 200, TextField.URL);
            rowRoots = addButton("Memories...");
            rowBrowse = addButton("Browse...");
            rowAuto = addButton("Auto-detect");
        }

        protected void onOk() {
            apply(getText(rowUrl));
        }

        private void apply(String url) {
            final String u = url;
            final String[] res = new String[1];
            work("Setting folder...", new Runnable() {
                public void run() { res[0] = fm.setBaseDir(u); }
            }, new Runnable() {
                public void run() {
                    showStorage(null);
                    ide.alert("Storage folder", res[0]);
                }
            });
        }

        protected void onButton(int i) {
            if (i == rowRoots) {
                showRoots();
            } else if (i == rowBrowse) {
                String b = FileManager.normalizeDir(getText(rowUrl));
                showBrowser(b != null && fm.isDir(b) ? b : null);
            } else if (i == rowAuto) {
                final String[] res = new String[1];
                work("Detecting memory...", new Runnable() {
                    public void run() { res[0] = fm.autoDetect(); }
                }, new Runnable() {
                    public void run() {
                        showStorage(null);
                        ide.alert("Storage folder", res[0]);
                    }
                });
            }
        }
    }

    /** Pick one of the phone's memories (SD card, phone memory ...). */
    private void showRoots() {
        final String[] roots = fm.listRoots();
        if (roots.length == 0) {
            ide.alert("Memories", "No memory found (JSR-75 missing or permission denied).");
            return;
        }
        String[] names = new String[roots.length];
        int[] icons = new int[roots.length];
        for (int i = 0; i < roots.length; i++) {
            names[i] = roots[i].substring(ROOTS.length());
            icons[i] = Theme.I_STORAGE;
        }
        ide.show(new UiList(ide, "Choose a memory", names, null, icons) {
            protected void onPick(int i) {
                String r = roots[i];
                if (!r.endsWith("/")) r = r + "/";
                showStorage(r + "py2me/");
            }

            protected void onBack() { showStorage(null); }
        });
    }

    // ======================================================================
    // File browser
    // ======================================================================

    /** @param start folder URL to open, or null for the current storage folder. */
    void showBrowser(String start) {
        String u = (start != null) ? start : fm.getBaseDir();
        if (u == null) u = ROOTS;
        go(ide.screen(), u);
    }

    private void go(PyScreen from, final String url) {
        final String[][] res = new String[1][];
        from.work("Reading folder...", new Runnable() {
            public void run() { res[0] = fm.listDir(url); }
        }, new Runnable() {
            public void run() {
                if (res[0] != null) {
                    render(url, res[0]);
                } else if (url.equals(ROOTS)) {
                    render(url, new String[0]);
                } else {
                    go(ide.screen(), FileManager.parentOf(url));
                    ide.alert("Files", "Cannot open " + url);
                }
            }
        });
    }

    private static boolean hasExt(String name, String[] exts) {
        String low = name.toLowerCase();
        for (int i = 0; i < exts.length; i++) {
            if (low.endsWith(exts[i])) return true;
        }
        return false;
    }

    private void render(final String folder, final String[] names) {
        final boolean atRoots = folder.equals(ROOTS);
        final int offset = atRoots ? 0 : 1;
        String[] items = new String[names.length + offset];
        int[] icons = new int[items.length];
        if (!atRoots) {
            items[0] = ".. (up)";
            icons[0] = Theme.I_UP;
        }
        for (int i = 0; i < names.length; i++) {
            items[i + offset] = names[i];
            if (names[i].endsWith("/")) icons[i + offset] = atRoots ? Theme.I_STORAGE : Theme.I_FOLDER;
            else if (hasExt(names[i], SOUND_EXT)) icons[i + offset] = Theme.I_SOUND;
            else if (names[i].toLowerCase().endsWith(".py")) icons[i + offset] = Theme.I_CODE;
            else icons[i + offset] = Theme.I_FILE;
        }
        String shortName = atRoots ? "Memories" : folder.substring(ROOTS.length());
        if (shortName.length() > 26) shortName = "..." + shortName.substring(shortName.length() - 25);
        UiList l = new UiList(ide, shortName, items, null, icons) {
            private String entryUrl(int i) {
                String e = names[i - offset];
                return atRoots ? ROOTS + e : folder + e;
            }

            protected void onPick(int i) {
                if (i < offset) {
                    go(this, FileManager.parentOf(folder));
                } else if (names[i - offset].endsWith("/")) {
                    go(this, entryUrl(i));
                } else {
                    openFile(entryUrl(i));
                }
            }

            protected void onBack() {
                showOptions(this, folder, atRoots, sel >= offset ? entryUrl(sel) : null);
            }

            protected void onKey(int k) {
                if (k == KEY_STAR) onBack();
            }
        };
        l.softR = "Options";
        l.softC = "* Menu";
        ide.show(l);
    }

    private void openFile(String url) {
        if (hasExt(url, TEXT_EXT)) {
            ide.openInEditor(url);
        } else {
            showInfo(url);
        }
    }

    private void showInfo(String url) {
        String msg;
        if (url.endsWith("/")) {
            msg = "Folder\n" + url;
        } else {
            long size = fm.fileSize(url);
            msg = "File\n" + url + "\n" + (size < 0 ? "size unknown" : size + " bytes")
                + "\nOnly text files (.py .txt ...) open in the editor; images and sounds are loaded by scripts.";
        }
        ide.alert("Info", msg);
    }

    // ---- options for the folder / selected entry ----------------------------------------------

    private void showOptions(final PyScreen browserScreen, final String folder, final boolean atRoots, final String target) {
        String[] names = { "Use this folder as storage", "New folder", "Info", "Rename", "Delete", "Memories", "Home menu" };
        int[] icons = { Theme.I_STORAGE, Theme.I_ADD, Theme.I_INFO, Theme.I_EDIT, Theme.I_TRASH, Theme.I_FILES, Theme.I_HOME };
        ide.show(new UiList(ide, "Files menu", names, null, icons) {
            protected void onBack() { ide.show(browserScreen); }

            protected void onPick(int i) {
                switch (i) {
                    case 0:
                        ide.show(browserScreen);
                        if (atRoots) ide.alert("Storage folder", "Open a folder first.");
                        else setStorage(folder);
                        break;
                    case 1:
                        ide.show(browserScreen);
                        if (atRoots) ide.alert("New folder", "Open a memory first.");
                        else askNewFolder(browserScreen, folder);
                        break;
                    case 2:
                        ide.show(browserScreen);
                        if (target == null) ide.alert("Info", folder);
                        else showInfo(target);
                        break;
                    case 3:
                        ide.show(browserScreen);
                        if (target == null) ide.alert("Rename", "Select a file or folder first.");
                        else askRename(browserScreen, folder, target);
                        break;
                    case 4:
                        ide.show(browserScreen);
                        if (target == null) ide.alert("Delete", "Select a file or folder first.");
                        else askDelete(browserScreen, folder, target);
                        break;
                    case 5: go(this, ROOTS); break;
                    default: ide.showMenu(); break;
                }
            }
        });
    }

    private void setStorage(String folder) {
        final String f = folder;
        final String[] res = new String[1];
        ide.screen().work("Setting folder...", new Runnable() {
            public void run() { res[0] = fm.setBaseDir(f); }
        }, new Runnable() {
            public void run() { ide.alert("Storage folder", res[0]); }
        });
    }

    private void askNewFolder(final PyScreen back, final String folder) {
        ide.prompt("New folder", "", 40, TextField.ANY, back, new PythonIDE.TextHandler() {
            public void textEntered(String s) {
                final String n = clean(s);
                if (n.length() == 0) {
                    ide.alert("New folder", "Error: invalid name.");
                    return;
                }
                final String[] res = new String[1];
                back.work("Creating folder...", new Runnable() {
                    public void run() { res[0] = fm.makeDir(folder + n + "/"); }
                }, new Runnable() {
                    public void run() {
                        go(ide.screen(), folder);
                        ide.alert("New folder", res[0]);
                    }
                });
            }
        });
    }

    private void askRename(final PyScreen back, final String folder, final String target) {
        String old = target.endsWith("/") ? target.substring(0, target.length() - 1) : target;
        old = old.substring(old.lastIndexOf('/') + 1);
        ide.prompt("Rename", old, 60, TextField.ANY, back, new PythonIDE.TextHandler() {
            public void textEntered(String s) {
                final String n = clean(s);
                if (n.length() == 0) {
                    ide.alert("Rename", "Error: invalid name.");
                    return;
                }
                final String[] res = new String[1];
                back.work("Renaming...", new Runnable() {
                    public void run() { res[0] = fm.rename(target, n); }
                }, new Runnable() {
                    public void run() {
                        go(ide.screen(), folder);
                        ide.alert("Rename", res[0]);
                    }
                });
            }
        });
    }

    private void askDelete(final PyScreen back, final String folder, final String target) {
        ide.confirm("Delete " + target.substring(ROOTS.length()) + "? (a folder must be empty)", new Runnable() {
            public void run() {
                final String[] res = new String[1];
                ide.screen().work("Deleting...", new Runnable() {
                    public void run() { res[0] = fm.deleteFile(target); }
                }, new Runnable() {
                    public void run() {
                        go(ide.screen(), folder);
                        ide.alert("Delete", res[0]);
                    }
                });
            }
        });
    }

    private static String clean(String raw) {
        StringBuffer sb = new StringBuffer();
        String s = raw.trim();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ("/\\:*?\"<>|".indexOf(c) >= 0) c = '_';
            sb.append(c);
        }
        String n = sb.toString();
        return n.equals("..") || n.equals(".") ? "" : n;
    }
}
