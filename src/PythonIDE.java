import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;
import javax.microedition.midlet.MIDlet;
import javax.microedition.rms.RecordStore;
import java.util.Hashtable;
import java.util.Vector;

/**
 * PY2ME - a small Python 3 IDE and game runner for J2ME phones.
 *
 * Every screen is a Canvas in the same page shape (see PyScreen). The app opens straight
 * on the home screen; the code editor draws highlighted code on a Canvas, and 5 / a tap
 * opens the phone's native text box.
 */
public class PythonIDE extends MIDlet {

    static final String VERSION = "3.1.2";
    static final String FULL_VERSION = "3.1.2";          // [3.1.2] compared with the update feed
    private static final String RMS_STORE = "py2me_cfg";
    private static final String STARTER = "print('Hello from PY2ME!')\n";

    private static final String[] INDENT_CHOICES = { "2", "4", "8" };
    private static final String[] FPS_CHOICES = { "15", "20", "30", "60" };

    /** Receives text typed in the phone's native text box. */
    public interface TextHandler {
        void textEntered(String s);
    }

    private Display display;
    private FileManager fileManager;
    private SoundManager soundManager;
    private FileBrowser browser;
    private EditorScreen editor;
    private UiList home;
    private String[] homeSubs;

    // settings
    private int indent = 4;
    private int fps = 30;

    // running script
    private PythonInterpreter runner;
    private GameScreen game;
    private PyText outScreen;
    private volatile boolean userStopped = false;

    // [3.1.2] run context: sandboxed file access and .p2c modules for the next run
    private FileManager runFiles;
    private Hashtable runBundle;

    FileManager runFiles() { return runFiles != null ? runFiles : fileManager; }

    Hashtable runBundle() { return runBundle; }

    private final Object inputLock = new Object();
    private boolean inputDone = true;
    private String inputValue = "";

    // ======================================================================
    // MIDlet lifecycle
    // ======================================================================

    protected void startApp() {
        if (display != null) return;                // resumed after pause
        display = Display.getDisplay(this);
        loadSettings();
        fileManager = new FileManager();
        soundManager = new SoundManager(fileManager);
        browser = new FileBrowser(this, fileManager);
        editor = new EditorScreen(this, null, "script.py", STARTER);
        buildHome();
        showMenu();                                 // straight to the home screen
        Online.load();
        autoCheckUpdates();                         // [3.1.2] update notification
    }

    protected void pauseApp() { }

    protected void destroyApp(boolean unconditional) {
        stopAll();
    }

    // ======================================================================
    // Small shared helpers (used by the screens)
    // ======================================================================

    public FileManager getFileManager() { return fileManager; }

    public SoundManager getSoundManager() { return soundManager; }

    public int getIndent() { return indent; }

    void show(Displayable d) { display.setCurrent(d); }

    /** The screen showing now when it is one of ours, else the home screen. */
    PyScreen screen() {
        Displayable d = display.getCurrent();
        return (d instanceof PyScreen) ? (PyScreen) d : home;
    }

    /** Runs on the UI thread. */
    void later(Runnable r) { display.callSerially(r); }

    void showEditor() {
        stopAll();
        display.setCurrent(editor.getScreen());
    }

    void showMenu() {
        String base = fileManager != null ? fileManager.getBaseDir() : null;
        homeSubs[9] = base != null ? base : "Not set - tap to choose";
        homeSubs[0] = editor.getFileName() != null ? editor.getFileName() : "Edit and run code";
        display.setCurrent(home);
    }

    /** Message page that returns to whatever screen was showing. */
    void alert(String title, String text) {
        Displayable back = display.getCurrent();
        if (back instanceof PyText && ((PyText) back).isMessage) back = ((PyText) back).backTo;
        if (back == null) back = home;
        final Displayable b = back;
        PyText t = new PyText(this, title, text, "", null, "OK", new Runnable() {
            public void run() { display.setCurrent(b); }
        });
        t.isMessage = true;
        t.backTo = b;
        display.setCurrent(t);
    }

    void confirm(String text, final Runnable onYes) {
        Displayable back = display.getCurrent();
        if (back instanceof PyText && ((PyText) back).isMessage) back = ((PyText) back).backTo;
        final Displayable b = back;
        PyText t = new PyText(this, "Please confirm", text, "Yes", new Runnable() {
            public void run() { onYes.run(); }
        }, "No", new Runnable() {
            public void run() { display.setCurrent(b); }
        });
        t.isMessage = true;
        t.backTo = b;
        display.setCurrent(t);
    }

    /** Opens the phone's native text box; `h` gets the text on OK, then `back` is shown. */
    void prompt(String title, String initial, int max, int constraints, final Displayable back, final TextHandler h) {
        TextBox tb;
        int cap = Math.max(max, initial.length() + 1);
        try {
            tb = new TextBox(title, "", cap, constraints);
        } catch (IllegalArgumentException e) {
            tb = new TextBox(title, "", 200, constraints);
        }
        if (initial.length() > tb.getMaxSize()) initial = initial.substring(0, tb.getMaxSize());
        tb.setString(initial);
        final TextBox box = tb;
        final Command ok = new Command("OK", Command.OK, 1);
        final Command cancel = new Command("Cancel", Command.BACK, 2);
        box.addCommand(ok);
        box.addCommand(cancel);
        box.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                display.setCurrent(back);
                if (c == ok) h.textEntered(box.getString());
            }
        });
        display.setCurrent(box);
    }

    /** Runs `action` right away, or after confirmation when the editor has unsaved changes. */
    private void guardUnsaved(final Runnable action) {
        if (editor != null && editor.isModified()) {
            confirm("The current script has unsaved changes. Discard them?", action);
        } else {
            action.run();
        }
    }

    private void switchTo(EditorScreen e) {
        stopAll();
        editor = e;
        display.setCurrent(e.getScreen());
    }

    /** Opens a text file (storage-relative name or absolute URL) in the editor. */
    void openInEditor(final String name) {
        guardUnsaved(new Runnable() {
            public void run() {
                final PyScreen from = (display.getCurrent() instanceof PyScreen) ? (PyScreen) display.getCurrent() : home;
                final String[] code = new String[1];
                from.work("Opening...", new Runnable() {
                    public void run() { code[0] = fileManager.readFile(name); }
                }, new Runnable() {
                    public void run() {
                        if (code[0] == null) {
                            alert("Open", "Could not read " + name);
                            return;
                        }
                        switchTo(new EditorScreen(PythonIDE.this, name, name, code[0]));
                    }
                });
            }
        });
    }

    // ======================================================================
    // Home screen
    // ======================================================================

    private void buildHome() {
        String[] items = { "Editor", "New script", "Open script", "Examples", "Code with blocks", "Pack app (.p2c)",
            "Py2Runner", "Updates & libraries", "Files (browser)", "Storage folder",
            "Settings", "Help & limits", "About", "Exit" };
        int[] icons = { Theme.I_EDIT, Theme.I_NEW, Theme.I_OPEN, Theme.I_EXAMPLES, Theme.I_BLOCKS, Theme.I_PACKAGE,
            Theme.I_RUNNER, Theme.I_CLOUD, Theme.I_FILES, Theme.I_STORAGE,
            Theme.I_SETTINGS, Theme.I_HELP, Theme.I_INFO, Theme.I_EXIT };
        homeSubs = new String[] { "Edit and run code", "Start an empty script", "Scripts in the storage folder",
            "Ready-made programs", "Build programs from blocks", "Choose a project, check it, bundle it",
            "Test apps & games: phone files or online", "New versions, news, library repository",
            "Browse SD card and phone memory", "", "Indent width, game speed, update feed",
            "Files, imports, sound, limits", "Version and memory", "Close PY2ME" };
        home = new UiList(this, "PY2ME " + VERSION, items, homeSubs, icons) {
            protected void onPick(int i) { homePick(i); }

            protected void onBack() { display.setCurrent(editor.getScreen()); }
        };
        home.softR = "Editor";
    }

    private void homePick(int i) {
        switch (i) {
            case 0: display.setCurrent(editor.getScreen()); break;
            case 1: guardUnsaved(new Runnable() {
                        public void run() { switchTo(new EditorScreen(PythonIDE.this, null, "script.py", "")); }
                    }); break;
            case 2: guardUnsaved(new Runnable() { public void run() { showOpen(); } }); break;
            case 3: guardUnsaved(new Runnable() { public void run() { showExamples(); } }); break;
            case 4: display.setCurrent(blocks()); break;
            case 5: showPackChooser(); break;
            case 6: display.setCurrent(new Py2Runner(this)); break;
            case 7: showUpdates(); break;
            case 8: browser.showBrowser(null); break;
            case 9: browser.showStorage(); break;
            case 10: display.setCurrent(new SettingsForm()); break;
            case 11: showHelp(); break;
            case 12: showAbout(); break;
            default: stopAll(); notifyDestroyed(); break;
        }
    }

    // ======================================================================
    // Open / examples
    // ======================================================================

    private void showOpen() {
        final String[][] found = new String[1][];
        home.work("Reading folder...", new Runnable() {
            public void run() { found[0] = fileManager.listPyFiles(); }
        }, new Runnable() {
            public void run() {
                final String[] files = found[0];
                if (files.length == 0) {
                    alert("Open", fileManager.isAvailable()
                        ? "No .py scripts in\n" + fileManager.getBaseDir() + "\nChange the folder in Storage folder."
                        : "File access is not available on this device. Set a folder in Storage folder.");
                    return;
                }
                int[] icons = new int[files.length];
                for (int i = 0; i < icons.length; i++) icons[i] = Theme.I_FILE;
                UiList l = new UiList(PythonIDE.this, "Open script", files, null, icons) {
                    protected void onPick(int i) { openInEditor(files[i]); }

                    protected void onKey(int k) {
                        if (k != KEY_STAR) return;
                        final int i = sel;
                        final UiList self = this;
                        confirm("Delete " + files[i] + "?", new Runnable() {
                            public void run() {
                                String r = fileManager.deleteFile(files[i]);
                                showMenu();
                                alert("Delete", r);
                            }
                        });
                    }
                };
                l.softC = "* Delete";
                display.setCurrent(l);
            }
        });
    }

    private void showExamples() {
        int[] icons = new int[Library.EXAMPLE_NAMES.length];
        for (int i = 0; i < icons.length; i++) icons[i] = Theme.I_CODE;
        display.setCurrent(new UiList(this, "Examples", Library.EXAMPLE_NAMES, null, icons) {
            protected void onPick(int i) {
                String name = Library.EXAMPLE_NAMES[i].toLowerCase();
                StringBuffer sb = new StringBuffer();
                for (int k = 0; k < name.length(); k++) {
                    char ch = name.charAt(k);
                    if ((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')) sb.append(ch);
                    else if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '_') sb.append('_');
                }
                String file = sb.toString();
                while (file.endsWith("_")) file = file.substring(0, file.length() - 1);
                switchTo(new EditorScreen(PythonIDE.this, null, file + ".py", Library.EXAMPLE_CODE[i]));
            }
        });
    }

    // ======================================================================
    // Save
    // ======================================================================

    void save(final EditorScreen e) {
        if (e.getFileName() == null) {
            saveAs(e);
            return;
        }
        saveTo(e, e.getFileName());
    }

    private void saveTo(final EditorScreen e, final String name) {
        final String[] res = new String[1];
        final String code = e.getCode();
        e.work("Saving...", new Runnable() {
            public void run() { res[0] = fileManager.writeFile(name, code); }
        }, new Runnable() {
            public void run() {
                if (res[0].startsWith("Saved")) {
                    e.setFileName(name);
                    e.markSaved();
                }
                alert("Save", res[0]);
            }
        });
    }

    void saveAs(final EditorScreen e) {
        display.setCurrent(new PyForm(this, "Save As", "Save") {
            private final int row = addText("File name (folder/name.py or full path)", e.getSuggestedName(), 120, TextField.ANY);

            protected void onOk() {
                display.setCurrent(e.getScreen());
                saveTo(e, cleanName(getText(row)));
            }

            protected void onBack() { display.setCurrent(e.getScreen()); }
        });
    }

    private static String cleanName(String raw) {
        StringBuffer sb = new StringBuffer();
        String s = raw.trim();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ("*?\"<>|".indexOf(c) >= 0) c = '_';
            sb.append(c);
        }
        String n = sb.toString();
        if (n.length() == 0 || n.equals(".py")) n = "script";
        if (n.indexOf('.') < 0 || n.endsWith("/")) n = n + ".py";
        return n;
    }

    // ======================================================================
    // Running scripts
    // ======================================================================

    private void stopAll() {
        if (runner != null) {
            runner.stop();
            runner = null;
        }
        if (game != null) {
            game.stop();
            game = null;
        }
        if (soundManager != null) soundManager.closeAll();
        releaseInput();
    }

    /**
     * Run: scripts that use gfx_* or pygame open the full-screen game canvas,
     * everything else runs in the text console.
     */
    void run(EditorScreen e) {
        runCode(e.getCode());
    }

    /** [3.1.2] Runs code with normal file access (editor, blocks). */
    void runCode(String code) {
        runFiles = null;
        runBundle = null;
        soundManager.setFiles(fileManager);
        if (usesGraphics(code)) runGame(code);
        else runText(code);
    }

    /** [3.1.2] Runs a package in the sandbox: files go to sandbox/NAME/, modules come from the package. */
    private void runPackage(P2C p, FileManager box) {
        String code = p.mainSource();
        boolean gfx = usesGraphics(code);
        if (!gfx) {
            for (int i = 0; i < p.order.size() && !gfx; i++) gfx = usesGraphics((String) p.files.get(p.order.elementAt(i)));
        }
        runFiles = box;
        runBundle = p.files;
        soundManager.setFiles(box);
        if (gfx) runGame(code);
        else runText(code);
    }

    /** [3.1.2] Opens generated Python (from Blocks) in a new editor. */
    void openGeneratedCode(final String name, final String code) {
        guardUnsaved(new Runnable() {
            public void run() { switchTo(new EditorScreen(PythonIDE.this, null, name, code)); }
        });
    }

    /** True when the code (ignoring strings and comments) uses a gfx_* name or pygame. */
    static boolean usesGraphics(String code) {
        try {
            PyTok[] toks = PyLexer.tokenize(code);
            for (int i = 0; i < toks.length; i++) {
                if (toks[i].type != PyTok.NAME) continue;
                String w = toks[i].s;
                if (w.startsWith("gfx_") || w.startsWith("g3d_") || w.equals("pygame")
                        || w.equals("icon_draw") || w.equals("icon_image") || w.equals("m3g_render")
                        || w.equals("graphics") || w.equals("Canvas")) return true;      // [3.1.2] 3D, PyS60 graphics
            }
        } catch (RuntimeException e) {
            ignore(e);                       // syntax error: the console run reports it
        }
        return false;
    }

    private void runGame(String code) {
        stopAll();
        game = new GameScreen(this, code, fps);
        display.setCurrent(game);
        game.start();
    }

    private void runText(final String code) {
        stopAll();
        userStopped = false;
        outScreen = new PyText(this, "Output", "", "Stop", new Runnable() {
            public void run() {
                userStopped = true;
                if (runner != null) runner.stop();
                append("\n[stopped]\n");
                releaseInput();
            }
        }, "Editor", new Runnable() {
            public void run() { showEditor(); }
        });
        outScreen.setFollow(true);
        display.setCurrent(outScreen);

        final PythonInterpreter interp = new PythonInterpreter(new TextOut(), null, runFiles());
        interp.setSoundHost(soundManager);
        interp.setBundle(runBundle);
        runner = interp;
        new Thread(new Runnable() {
            public void run() {
                interp.execute(code);
                if (runner == interp && !userStopped) append("\n[finished]\n");
                if (runner == interp) releaseInput();
            }
        }).start();
    }

    /** Receives script output; may be called from the interpreter thread. */
    private class TextOut implements PythonInterpreter.OutputListener {
        public void onOutput(String line) { append(line + "\n"); }

        public void onError(String line) { append("\n" + line + "\n"); }

        public String onInput(String prompt) { return requestInput(prompt); }
    }

    private void append(String s) {
        PyText o = outScreen;
        if (o != null) o.append(s);
    }

    // ---- input() -------------------------------------------------------------

    private String requestInput(final String prompt) {
        synchronized (inputLock) {
            inputDone = false;
            inputValue = "";
        }
        display.callSerially(new Runnable() {
            public void run() { showInputPrompt(prompt); }
        });
        synchronized (inputLock) {
            while (!inputDone) {
                try {
                    inputLock.wait(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
            return inputValue;
        }
    }

    private void releaseInput() {
        synchronized (inputLock) {
            inputDone = true;
            inputLock.notifyAll();
        }
    }

    private void showInputPrompt(String prompt) {
        if (runner == null || outScreen == null) {
            releaseInput();
            return;
        }
        append(prompt);
        String title = prompt.length() == 0 ? "Input" : (prompt.length() > 30 ? prompt.substring(0, 30) : prompt);
        final TextBox tb = new TextBox(title, "", 200, TextField.ANY);
        final Command ok = new Command("OK", Command.OK, 1);
        final Command stop = new Command("Stop script", Command.STOP, 2);
        tb.addCommand(ok);
        tb.addCommand(stop);
        tb.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == stop) {
                    userStopped = true;
                    if (runner != null) runner.stop();
                    append("\n[stopped]\n");
                } else {
                    append(tb.getString() + "\n");
                    synchronized (inputLock) {
                        inputValue = tb.getString();
                    }
                }
                releaseInput();
                display.setCurrent(outScreen);
            }
        });
        display.setCurrent(tb);
    }

    // ======================================================================
    // [3.1.2] Blocks, packager, test runner, updates
    // ======================================================================

    private BlockEditor blockEditor;

    private BlockEditor blocks() {
        if (blockEditor == null) blockEditor = new BlockEditor(this);
        return blockEditor;
    }

    /**
     * [3.1.2] Packager, step 1: choose what to pack. Lists the editor's code, every .py and
     * .p2b in the storage folder, and project folders (projects/NAME/, or any folder with main.py).
     */
    void showPackChooser() {
        final Vector labels = new Vector();
        final Vector paths = new Vector();
        final Vector icons = new Vector();
        labels.addElement("Code in the editor" + (editor.getFileName() != null ? " (" + editor.getFileName() + ")" : ""));
        paths.addElement("");
        icons.addElement(new Integer(Theme.I_EDIT));
        home.work("Looking for projects...", new Runnable() {
            public void run() {
                scanProjects("", 0, labels, paths, icons);
                scanProjects("projects/", 0, labels, paths, icons);
            }
        }, new Runnable() {
            public void run() {
                final String[] t = new String[labels.size()];
                labels.copyInto(t);
                int[] ic = new int[t.length];
                for (int i = 0; i < ic.length; i++) ic[i] = ((Integer) icons.elementAt(i)).intValue();
                display.setCurrent(new UiList(PythonIDE.this, "Pack: choose a project", t, null, ic) {
                    protected void onPick(int i) {
                        String p = (String) paths.elementAt(i);
                        if (p.length() == 0) showPack("", editor.getFileName() != null ? editor.getFileName() : "main.py", null);
                        else if (p.endsWith("/")) showPack(p, "main.py", null);
                        else {
                            int sl = p.lastIndexOf('/');
                            showPack(sl >= 0 ? p.substring(0, sl + 1) : "", sl >= 0 ? p.substring(sl + 1) : p, p);
                        }
                    }
                });
            }
        });
    }

    /** [3.1.2] Opens the packager for one file of the storage folder (.py or .p2b). */
    void packFile(String path) {
        int sl = path.lastIndexOf('/');
        showPack(sl >= 0 ? path.substring(0, sl + 1) : "", sl >= 0 ? path.substring(sl + 1) : path, path);
    }

    private void scanProjects(String dir, int depth, Vector labels, Vector paths, Vector icons) {
        String[] l = fileManager.listDir(dir);
        if (l == null) return;
        for (int i = 0; i < l.length && labels.size() < 120; i++) {
            String n = l[i];
            if (n.endsWith("/")) {
                if (n.equals("sandbox/") || n.equals("apps/") || n.equals("lib/") || n.equals("modules/") || n.equals("projects/")) continue;
                if (depth < 1 && fileManager.fileSize(dir + n + "main.py") >= 0) {
                    labels.addElement("Project " + dir + n + " (main.py)");
                    paths.addElement(dir + n);
                    icons.addElement(new Integer(Theme.I_FOLDER));
                }
            } else if (n.endsWith(".py") || n.endsWith(".p2b")) {
                labels.addElement(dir + n);
                paths.addElement(dir + n);
                icons.addElement(new Integer(n.endsWith(".p2b") ? Theme.I_BLOCKS : Theme.I_CODE));
            }
        }
    }

    /**
     * [3.1.2] Packager, step 2. projectDir = folder that becomes the package root ("" = storage
     * folder); mainName = main file inside it; filePath = file to read (null = editor code, or
     * projectDir + mainName for a folder project). A .p2b block program is turned into Python
     * and the .p2b itself is packed as an asset, so it can be opened in Code with blocks later.
     */
    private void showPack(final String projectDir, final String mainName, final String filePath) {
        final boolean blocksProg = mainName.endsWith(".p2b");
        final String base = mainName.endsWith(".py") ? mainName.substring(0, mainName.length() - 3)
                          : blocksProg ? mainName.substring(0, mainName.length() - 4) : mainName;
        final String title = projectDir.length() > 0 && mainName.equals("main.py")
            ? projectDir.substring(0, projectDir.length() - 1).substring(projectDir.substring(0, projectDir.length() - 1).lastIndexOf('/') + 1)
            : base;
        display.setCurrent(new PyForm(this, "Pack " + (projectDir + mainName), "Pack") {
            private final int rName = addText("App name", title, 40, TextField.ANY);
            private final int rAuthor = addText("Author", "", 40, TextField.ANY);
            private final int rVer = addText("Version", "1.0", 12, TextField.ANY);
            private final int rType = addChoice("Type", new String[] { "App", "Game" }, 0);
            private final int rStrip = addChoice("Remove comments", new String[] { "No", "Yes" }, 1);
            private final int rAssets = addChoice("Pack assets/ folder", new String[] { "No", "Yes" }, 1);
            private final int rExtra = addText("Extra files/folders (a.txt, img/)", "", 200, TextField.ANY);

            {
                addInfo("Project", (projectDir.length() == 0 ? "storage folder" : projectDir) + "  main: " + mainName
                    + (blocksProg ? " (blocks -> Python)" : ""));
                addInfo("How it works", "Every module is syntax-checked; imports and the images, sounds and data files "
                    + "named in the code are bundled. Output: apps/NAME.p2c");
            }

            protected void onOk() {
                final String name = getText(rName).trim().length() == 0 ? "app" : getText(rName).trim();
                final String author = getText(rAuthor);
                final String ver = getText(rVer);
                final String kind = getChoice(rType) == 1 ? "game" : "app";
                final boolean strip = getChoice(rStrip) == 1;
                final boolean withAssets = getChoice(rAssets) == 1;
                final String extra = getText(rExtra);
                final String[] res = new String[1];
                work("Packing...", new Runnable() {
                    public void run() {
                        FileManager root = projectDir.length() == 0 ? fileManager : fileManager.sub(projectDir);
                        String raw = filePath == null && projectDir.length() == 0 ? editor.getCode()
                                   : root.readFile(mainName);
                        if (raw == null) { res[0] = "Could not read " + projectDir + mainName; return; }
                        String src = raw;
                        String main = mainName;
                        if (blocksProg) {
                            src = Blocks.toPython(Blocks.fromText(raw));
                            main = base + ".py";
                        }
                        P2C p = new P2C();
                        p.name = name;
                        p.author = author;
                        p.kind = kind;
                        p.version = ver.trim().length() == 0 ? "1.0" : ver.trim();
                        String err = p.collect(root, main, src);
                        if (err != null) { res[0] = "Not packed - fix this first:\n" + err; return; }
                        p.collectAssets(root, (blocksProg ? mainName + "," : "") + extra, withAssets);
                        fileManager.makeDir("apps");
                        String w = fileManager.writeFile("apps/" + P2C.safeName(name) + ".p2c", p.toText(strip));
                        String warn = p.warningText();
                        res[0] = w + "\n\n" + p.info() + (warn.length() > 0 ? "\n\nNot packed (not found, too big, or a JAR resource): " + warn : "");
                    }
                }, new Runnable() {
                    public void run() { alert("Pack app", res[0]); }
                });
            }
        });
    }

    /** [3.1.2] Py2Runner: opens a .p2c, .py or .p2b from the storage folder or any phone path (JSR-75). */
    void runnerOpen(String path) { runnerOpenText(path, null); }

    /** Same, with the file content already downloaded (online catalogue). */
    void runnerOpenText(final String path, final String preloaded) {
        final Object[] res = new Object[1];
        screen().work("Checking " + path + "...", new Runnable() {
            public void run() {
                try {
                    String text = preloaded != null ? preloaded : fileManager.readFile(path);
                    if (text == null) throw new IllegalArgumentException("cannot read the file");
                    P2C p = path.toLowerCase().endsWith(".p2c") ? P2C.parse(text) : P2C.single(path, text);
                    for (int i = 0; i < p.order.size(); i++) {          // syntax check before running
                        String m = (String) p.order.elementAt(i);
                        try {
                            PyParser.parse((String) p.files.get(m));
                        } catch (PySyntaxError e) {
                            throw new IllegalArgumentException(m + " line " + e.line + ": " + e.getMessage());
                        }
                    }
                    FileManager box = new FileManager(fileManager, p.name);
                    String xe = p.extractAssets(box);                       // [3.1.2] images, sounds, data
                    if (xe != null) throw new IllegalArgumentException("cannot copy asset " + xe);
                    res[0] = new Object[] { p, box };
                } catch (OutOfMemoryError e) {
                    res[0] = "Not enough memory to open " + path + " (assets too big for this phone).";
                } catch (Exception e) {
                    res[0] = "Cannot run " + path + ":\n" + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() {
                if (res[0] instanceof String) { alert("Py2Runner", (String) res[0]); return; }
                final P2C p = (P2C) ((Object[]) res[0])[0];
                final FileManager box = (FileManager) ((Object[]) res[0])[1];
                display.setCurrent(new PyText(PythonIDE.this, p.name, p.info()
                    + "\n\nSANDBOX\nThe app can only write inside sandbox/" + p.name + "/ of the storage folder; "
                    + "absolute paths are refused.", "Run", new Runnable() {
                        public void run() { runPackage(p, box); }
                    }, "Back", new Runnable() {
                        public void run() { display.setCurrent(new Py2Runner(PythonIDE.this)); }
                    }));
            }
        });
    }

    private void showUpdates() {
        String[] items = { "Check for updates now", "Libraries", "Automatic check: " + (Online.autoCheck ? "once a day" : "off") };
        int[] ic = { Theme.I_CHECK, Theme.I_PYTHON, Theme.I_SETTINGS };
        display.setCurrent(new UiList(this, "Updates & libraries", items, new String[] { Online.feedUrl, "Built-in, installed, repository", "Change in Settings" }, ic) {
            protected void onPick(int i) {
                if (i == 0) checkNow();
                else if (i == 1) display.setCurrent(new LibManager(PythonIDE.this));
                else display.setCurrent(new SettingsForm());
            }
        });
    }

    private void checkNow() {
        final Object[] res = new Object[1];
        screen().work("Contacting " + Online.feedUrl, new Runnable() {
            public void run() {
                try {
                    Hashtable f = Online.fetchFeed();
                    Online.lastCheck = System.currentTimeMillis();
                    Online.lastSeen = (String) f.get("version") + "|" + ((Vector) f.get("_news")).size();
                    Online.save();
                    res[0] = Online.describe(f);
                } catch (Exception e) {
                    res[0] = "Could not check: " + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() { alert("Updates", (String) res[0]); }
        });
    }

    private void autoCheckUpdates() {
        if (!Online.autoCheck || System.currentTimeMillis() - Online.lastCheck < 24L * 3600 * 1000) return;
        new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(3000);                  // let the home screen settle first
                    final Hashtable f = Online.fetchFeed();
                    String seen = (String) f.get("version") + "|" + ((Vector) f.get("_news")).size();
                    Online.lastCheck = System.currentTimeMillis();
                    boolean newer = Online.compare((String) f.get("version"), FULL_VERSION) > 0;
                    boolean changed = !seen.equals(Online.lastSeen);
                    Online.lastSeen = seen;
                    Online.save();
                    if (newer || changed) {
                        later(new Runnable() {
                            public void run() {
                                if (display.getCurrent() == home) alert("PY2ME news", Online.describe(f));
                            }
                        });
                    }
                } catch (Exception e) {
                    Online.lastCheck = System.currentTimeMillis();   // offline: try again tomorrow
                    Online.save();
                }
            }
        }).start();
    }

    private void showLibraries() {
        final Object[] res = new Object[1];
        screen().work("Loading the library list...", new Runnable() {
            public void run() {
                try {
                    res[0] = Online.fetchFeed().get("_libs");
                } catch (Exception e) {
                    res[0] = "Could not load: " + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() {
                if (res[0] instanceof String) { alert("Libraries", (String) res[0]); return; }
                Vector libs = (Vector) res[0];
                if (libs.size() == 0) { alert("Libraries", "The repository is empty for now."); return; }
                final String[][] l = new String[libs.size()][];
                String[] t = new String[l.length];
                String[] s = new String[l.length];
                int[] ic = new int[l.length];
                for (int i = 0; i < l.length; i++) {
                    l[i] = Online.lib((String) libs.elementAt(i));
                    t[i] = l[i][1] + " " + l[i][2];
                    s[i] = l[i][3] + ": " + l[i][4];
                    ic[i] = Theme.I_CODE;
                }
                display.setCurrent(new UiList(PythonIDE.this, "Library repository", t, s, ic) {
                    protected void onPick(int i) { downloadLib(l[i]); }
                });
            }
        });
    }

    private void downloadLib(final String[] lib) {
        final String[] res = new String[1];
        screen().work("Downloading " + lib[1] + "...", new Runnable() {
            public void run() {
                try {
                    String src = Online.get(lib[5].length() > 0 ? lib[5] : Online.libUrl(lib[0]));
                    PyParser.parse(src);                                   // never install a broken module
                    fileManager.makeDir("lib");
                    res[0] = fileManager.writeFile("lib/" + lib[0] + ".py", src)
                        + "\nUse it with: import " + lib[0];
                } catch (PySyntaxError e) {
                    res[0] = "Not installed: the module has a syntax error (line " + e.line + "): " + e.getMessage();
                } catch (Exception e) {
                    res[0] = "Download failed: " + e.getMessage();
                }
            }
        }, new Runnable() {
            public void run() { alert("Libraries", res[0]); }
        });
    }

    // ======================================================================
    // Settings / Help / About
    // ======================================================================

    private static int indexOf(String[] a, String v, int dflt) {
        for (int i = 0; i < a.length; i++) if (a[i].equals(v)) return i;
        return dflt;
    }

    private final class SettingsForm extends PyForm {
        private final int rowIndent, rowFps, rowFeed, rowAuto, rowProxy, rowProxyUrl;

        SettingsForm() {
            super(PythonIDE.this, "Settings", "Save");
            rowIndent = addChoice("Indent width", INDENT_CHOICES, indexOf(INDENT_CHOICES, String.valueOf(indent), 1));
            rowFps = addChoice("Game frame rate (FPS)", FPS_CHOICES, indexOf(FPS_CHOICES, String.valueOf(fps), 2));
            addInfo("Storage folder", fileManager.getBaseDir() == null ? "not set" : fileManager.getBaseDir());
            rowAuto = addChoice("Check for updates at start", new String[] { "Off", "Once a day" }, Online.autoCheck ? 1 : 0);
            rowFeed = addText("Update feed address", Online.feedUrl, 200, TextField.URL);
            rowProxy = addChoice("Proxy (web requests)", new String[] { "Off", "Auto (when blocked / https)", "Always" }, Online.proxyMode);
            rowProxyUrl = addText("Proxy address (target URL is appended)", Online.proxyUrl, 200, TextField.URL);
        }

        protected void onOk() {
            indent = Integer.parseInt(INDENT_CHOICES[getChoice(rowIndent)]);
            fps = Integer.parseInt(FPS_CHOICES[getChoice(rowFps)]);
            Online.autoCheck = getChoice(rowAuto) == 1;
            String f = getText(rowFeed).trim();
            Online.feedUrl = f.length() > 0 ? f : Online.DEFAULT_FEED;
            Online.proxyMode = getChoice(rowProxy);
            String px = getText(rowProxyUrl).trim();
            Online.proxyUrl = px.length() > 0 ? px : Online.DEFAULT_PROXY;
            Online.save();
            saveSettings();
            showMenu();
        }
    }

    private void showHelp() {
        StringBuffer sb = new StringBuffer();
        sb.append("FILES\n");
        sb.append("Relative names live in the storage folder, absolute ones (e:/music/a.mid) reach any memory. ");
        sb.append("Writing a name without extension adds .py; reading, deleting and testing take the exact file first, then NAME.py.\n\n");
        sb.append("OPEN()\n");
        sb.append("Text and binary modes (r w a x, b, +). Binary data is a list of ints 0..255. Data is saved by flush(), close() or with.\n\n");
        sb.append("BYTES\n");
        sb.append("file_read_bytes(name, offset, count) reads a slice, file_write_bytes(name, data, append) writes. ");
        sb.append("Data is a Python list, so read big files in slices.\n\n");
        sb.append("IMPORTS\n");
        sb.append("Modules come from the storage folder, modules/, lib/ and sys.path. Absolute and relative imports work: ");
        sb.append("import pkg.util, from . import x, from ..a import b (inside packages).\n\n");
        sb.append("SOUND\n");
        sb.append("snd_* functions and pygame.mixer. The phone decides which formats play; the type is also detected from the file content. ");
        String[] fmts = soundManager != null ? soundManager.formats() : new String[0];
        if (fmts.length == 0) {
            sb.append("This phone did not report its formats.");
        } else {
            sb.append("This phone plays: ");
            for (int i = 0; i < fmts.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(fmts[i]);
            }
            sb.append('.');
        }
        sb.append("\n\nEDITOR\n");
        sb.append("Press 5 or tap the code to edit it in the phone's text box. Up / down move the cursor line, ");
        sb.append("1 / 7 page, # runs, * opens the editor menu.\n\n");
        sb.append("BUILD\nNeeds the JSR-75 and JSR-135 (MMAPI) jars on the classpath, see build.xml.");
        showPage("Help & limits", sb.toString());
    }

    private void showAbout() {
        String text = "PY2ME " + VERSION + "\n"
            + "Developer: DASH ANIMATION V2\n"
            + "Python 3 subset for J2ME: ints, floats, str, list, dict, set, tuple, functions, "
            + "classes, exceptions, comprehensions, f-strings, math / random / time, pygame, os, open().\n"
            + "Code with blocks: block programs (.p2b) run, turn into Python, and pack into .p2c.\n"
            + "Py2Runner: tests .p2c / .py / .p2b from any phone folder (JSR-75) or from the online catalogue.\n"
            + "3.1.1: walrus, keyword-only args, Python 2 print, "
            + "string / json / collections / itertools / functools / copy / typing / textwrap, "
            + "Blocks, .p2c packages (code + images, sounds, data), sandbox test runner, update feed, "
            + "http_get / http_post / http_request / html_to_text / url_encode / net_proxy, requests module "
            + "(web requests use the DASH proxy when a site blocks the phone or needs https).\n"
            + "3D: g3d_* functions (software 3D, X right / Y up / Z toward you): cube, box, sphere, "
            + "cylinder, pyramid, plane, meshes, .obj files, wireframe or flat-shaded, X Y Z axes. "
            + "No textures, no M3G (JSR-184) models, about 3000 triangles per frame.\n"
            + "PyS60 names: e32, appuifw (Canvas, Listbox, note, query), graphics.Image, key_codes, audio, sysinfo.\n"
            + "Libraries: built-in subsets (re, json, datetime, e32, appuifw, audio...) and a repository; "
            + "every library is a subset that stays inside what PY2ME supports.\n"
            + "3.1.2: big integers (no size limit), lazy generators (endless ones work), textured 3D (g3d_texture), "
            + "optional M3G (m3g_*), math.isqrt / comb / perm / lcm, and 25 more library subsets "
            + "(hashlib, base64, struct, heapq, bisect, csv, io, fractions, statistics, logging, queue...).\n"
            + "Not supported: OpenGL ES, dataclasses, async, match, lazy generator expressions "
            + "(a (x for x in ...) is built at once; write a generator function for endless ones).\n\n"
            + "Storage folder: " + (fileManager.isAvailable() ? fileManager.getBaseDir() : "unavailable") + "\n"
            + "Free memory: " + (Runtime.getRuntime().freeMemory() / 1024) + " KB";
        showPage("About", text);
    }

    private void showPage(String title, String text) {
        display.setCurrent(new PyText(this, title, text, "", null, "Back", new Runnable() {
            public void run() { showMenu(); }
        }));
    }

    private void saveSettings() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS_STORE, true);
            byte[] data = (indent + "|" + fps).getBytes();
            if (rs.getNumRecords() == 0) rs.addRecord(data, 0, data.length);
            else rs.setRecord(1, data, 0, data.length);
        } catch (Exception e) {
            ignore(e);                       // settings simply won't persist
        } finally {
            if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) { ignore(e); }
        }
    }

    private void loadSettings() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS_STORE, false);
            if (rs.getNumRecords() > 0) {
                String s = new String(rs.getRecord(1));
                int bar = s.indexOf('|');
                if (bar > 0) {
                    int i = Integer.parseInt(s.substring(0, bar));
                    int f = Integer.parseInt(s.substring(bar + 1));
                    if (indexOf(INDENT_CHOICES, String.valueOf(i), -1) >= 0) indent = i;
                    if (indexOf(FPS_CHOICES, String.valueOf(f), -1) >= 0) fps = f;
                }
            }
        } catch (Exception e) {
            ignore(e);                       // first run or unreadable store: keep defaults
        } finally {
            if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) { ignore(e); }
        }
    }

    /** Failure here is harmless by design (best-effort operation). */
    private static void ignore(Exception e) {
        // nothing to do
    }
}
