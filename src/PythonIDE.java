import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;
import javax.microedition.midlet.MIDlet;
import javax.microedition.rms.RecordStore;

/**
 * PY2ME - a small Python 3 IDE and game runner for J2ME phones.
 *
 * Every screen is a Canvas in the same page shape (see PyScreen). The app opens straight
 * on the home screen; the code editor draws highlighted code on a Canvas, and 5 / a tap
 * opens the phone's native text box.
 */
public class PythonIDE extends MIDlet {

    static final String VERSION = "3.1";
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
        homeSubs[5] = base != null ? base : "Not set - tap to choose";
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
        String[] items = { "Editor", "New script", "Open script", "Examples", "Files (browser)", "Storage folder",
            "Settings", "Help & limits", "About", "Exit" };
        int[] icons = { Theme.I_EDIT, Theme.I_NEW, Theme.I_OPEN, Theme.I_EXAMPLES, Theme.I_FILES, Theme.I_STORAGE,
            Theme.I_SETTINGS, Theme.I_HELP, Theme.I_INFO, Theme.I_EXIT };
        homeSubs = new String[] { "Edit and run code", "Start an empty script", "Scripts in the storage folder",
            "Ready-made programs", "Browse SD card and phone memory", "", "Indent width, game speed",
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
            case 4: browser.showBrowser(null); break;
            case 5: browser.showStorage(); break;
            case 6: display.setCurrent(new SettingsForm()); break;
            case 7: showHelp(); break;
            case 8: showAbout(); break;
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
        String code = e.getCode();
        if (usesGraphics(code)) runGame(code);
        else runText(code);
    }

    /** True when the code (ignoring strings and comments) uses a gfx_* name or pygame. */
    static boolean usesGraphics(String code) {
        try {
            PyTok[] toks = PyLexer.tokenize(code);
            for (int i = 0; i < toks.length; i++) {
                if (toks[i].type != PyTok.NAME) continue;
                if (toks[i].s.startsWith("gfx_") || toks[i].s.equals("pygame")) return true;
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

        final PythonInterpreter interp = new PythonInterpreter(new TextOut(), null, fileManager);
        interp.setSoundHost(soundManager);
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
    // Settings / Help / About
    // ======================================================================

    private static int indexOf(String[] a, String v, int dflt) {
        for (int i = 0; i < a.length; i++) if (a[i].equals(v)) return i;
        return dflt;
    }

    private final class SettingsForm extends PyForm {
        private final int rowIndent, rowFps;

        SettingsForm() {
            super(PythonIDE.this, "Settings", "Save");
            rowIndent = addChoice("Indent width", INDENT_CHOICES, indexOf(INDENT_CHOICES, String.valueOf(indent), 1));
            rowFps = addChoice("Game frame rate (FPS)", FPS_CHOICES, indexOf(FPS_CHOICES, String.valueOf(fps), 2));
            addInfo("Storage folder", fileManager.getBaseDir() == null ? "not set" : fileManager.getBaseDir());
        }

        protected void onOk() {
            indent = Integer.parseInt(INDENT_CHOICES[getChoice(rowIndent)]);
            fps = Integer.parseInt(FPS_CHOICES[getChoice(rowFps)]);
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
            + "Python 3 subset for J2ME: ints, floats, str, list, dict, set, tuple, functions, "
            + "classes, exceptions, comprehensions, f-strings, math / random / time, pygame, os, open().\n"
            + "Not supported: yield, big integers (64-bit only), most of the standard library.\n\n"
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
