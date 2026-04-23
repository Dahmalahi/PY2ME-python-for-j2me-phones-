import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.rms.*;

/**
 * PythonIDE v3.0 - J2ME MIDP 2.0 / CLDC 1.1
 * Features: JSR-75 FileConnection, Splash Dash Animation V2,
 *           Python 2 + Python 3 syntax, Low-level Graphics demo,
 *           About screen, Settings screen, Developer name prompt.
 */
public class PythonIDE extends MIDlet implements CommandListener {

    // Display & Screens
    private Display            display;
    private SplashScreen       splashScreen;
    private EditorScreen       editorScreen;
    private PythonInterpreter  interpreter;
    private FileManager        fileManager;
    private GraphicsDemo       graphicsDemo;

    // Persistent storage
    private static final String RMS_STORE    = "PythonIDEPrefs";
    private static final String RMS_SETTINGS = "PythonIDESettings";
    private String devName   = null;
    private String pyVersion = "3";   // "2" or "3"

    // Main menu
    private List       mainMenu;
    private Form       outputForm;
    private StringItem outputItem;

    // Commands
    private Command exitCmd;
    private Command selectCmd;
    private Command backCmd;
    private Command runCmd;
    private Command newCmd;
    private Command clearCmd;
    private Command saveCmd;
    private Command openCmd;
    private Command aboutCmd;
    private Command settingsCmd;

    // Script names shown in menu
    private static final String[] SCRIPT_NAMES = {
        "[ New Script ]",
        "Hello World",
        "Variables Demo",
        "Loop Demo",
        "Function Demo",
        "List Demo",
        "String Demo",
        "Math Demo",
        "File I/O Demo",
        "[ Graphics Demo ]"
    };

    // Python 3 script bodies
    private static final String[] SCRIPTS_PY3 = {
        "",
        "# Hello World  (Python 3)\nprint('Hello, World!')\nprint('Python IDE v3 for J2ME')\n",
        "# Variables Demo  (Python 3)\nx = 10\ny = 20\nz = x + y\nprint('x =', x)\nprint('y =', y)\nprint('z =', z)\nname = 'Python'\nprint('Language:', name)\n",
        "# Loop Demo  (Python 3)\nfor i in range(5):\n    print('Count:', i)\nj = 0\nwhile j < 3:\n    print('While:', j)\n    j = j + 1\n",
        "# Function Demo  (Python 3)\ndef greet(name):\n    print('Hello,', name)\ndef add(a, b):\n    return a + b\ngreet('User')\nresult = add(5, 3)\nprint('Sum:', result)\n",
        "# List Demo  (Python 3)\nmy_list = [1, 2, 3, 4, 5]\nprint(my_list)\nmy_list.append(6)\nprint('Length:', len(my_list))\nfor item in my_list:\n    print(item)\n",
        "# String Demo  (Python 3)\ns = 'Hello Python'\nprint(s.upper())\nprint(s.lower())\nprint(len(s))\nprint(s[0:5])\nprint(s.replace('Hello', 'Hi'))\n",
        "# Math Demo  (Python 3)\nimport math\nprint(math.sqrt(16))\nprint(math.pi)\nprint(abs(-10))\nprint(max(1, 2, 3))\nprint(min(1, 2, 3))\n",
        "# File I/O Demo  (Python 3 / JSR-75)\nprint('Writing to file...')\nfile_write('test.py', 'print(\"Hello from file\")')\nprint('Reading from file...')\ncontent = file_read('test.py')\nprint(content)\nprint('Done!')\n",
        ""
    };

    // Python 2 script bodies
    private static final String[] SCRIPTS_PY2 = {
        "",
        "# Hello World  (Python 2)\nprint 'Hello, World!'\nprint 'Python IDE v2 for J2ME'\n",
        "# Variables Demo  (Python 2)\nx = 10\ny = 20\nz = x + y\nprint 'x =', x\nprint 'y =', y\nprint 'z =', z\nname = 'Python'\nprint 'Language:', name\n",
        "# Loop Demo  (Python 2)\nfor i in range(5):\n    print 'Count:', i\nj = 0\nwhile j < 3:\n    print 'While:', j\n    j = j + 1\n",
        "# Function Demo  (Python 2)\ndef greet(name):\n    print 'Hello,', name\ndef add(a, b):\n    return a + b\ngreet('User')\nresult = add(5, 3)\nprint 'Sum:', result\n",
        "# List Demo  (Python 2)\nmy_list = [1, 2, 3, 4, 5]\nprint my_list\nmy_list.append(6)\nprint 'Length:', len(my_list)\nfor item in my_list:\n    print item\n",
        "# String Demo  (Python 2)\ns = 'Hello Python'\nprint s.upper()\nprint s.lower()\nprint len(s)\nprint s[0:5]\nprint s.replace('Hello', 'Hi')\n",
        "# Math Demo  (Python 2)\nimport math\nprint math.sqrt(16)\nprint math.pi\nprint abs(-10)\nprint max(1, 2, 3)\nprint min(1, 2, 3)\n",
        "# File I/O Demo  (Python 2 / JSR-75)\nprint 'Writing to file...'\nfile_write('test.py', 'print Hello from file')\nprint 'Reading from file...'\ncontent = file_read('test.py')\nprint content\nprint 'Done!'\n",
        ""
    };

    // Constructor
    public PythonIDE() {
        display     = Display.getDisplay(this);
        interpreter = new PythonInterpreter();
        fileManager = new FileManager();

        exitCmd     = new Command("Exit",     Command.EXIT,   1);
        selectCmd   = new Command("Select",   Command.OK,     1);
        backCmd     = new Command("Back",     Command.BACK,   1);
        runCmd      = new Command("Run",      Command.SCREEN, 1);
        newCmd      = new Command("New",      Command.SCREEN, 2);
        clearCmd    = new Command("Clear",    Command.SCREEN, 3);
        saveCmd     = new Command("Save",     Command.SCREEN, 4);
        openCmd     = new Command("Open",     Command.SCREEN, 5);
        aboutCmd    = new Command("About",    Command.SCREEN, 6);
        settingsCmd = new Command("Settings", Command.SCREEN, 7);

        buildOutputForm();
    }

    // MIDlet lifecycle
    protected void startApp() throws MIDletStateChangeException {
        devName   = loadDevName();
        pyVersion = loadSetting("pyVer", "3");
        splashScreen = new SplashScreen(this, devName);
        display.setCurrent(splashScreen);
        splashScreen.startAnimation();
    }

    protected void pauseApp() {}

    protected void destroyApp(boolean unconditional)
            throws MIDletStateChangeException {
        notifyDestroyed();
    }

    // Called by SplashScreen when animation finishes
    public void onSplashDone() {
        if (devName == null || devName.length() == 0) {
            showDevNamePrompt();
        } else {
            buildAndShowMainMenu();
        }
    }

    // Developer name prompt (first run only)
    private void showDevNamePrompt() {
        final Form form = new Form("Welcome to Python IDE v3");
        final StringItem msg = new StringItem("",
            "First run setup\n\nEnter your developer name\nto personalize your IDE:");
        msg.setLayout(Item.LAYOUT_LEFT);
        form.append(msg);

        final TextField nameField = new TextField("Dev Name:", "", 30, TextField.ANY);
        form.append(nameField);

        final Command okCmd = new Command("OK", Command.OK, 1);
        form.addCommand(okCmd);
        form.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if (cmd == okCmd) {
                    String entered = nameField.getString().trim();
                    if (entered.length() == 0) entered = "Dev";
                    devName = entered;
                    saveDevName(devName);
                    buildAndShowMainMenu();
                }
            }
        });
        display.setCurrent(form);
    }

    // Build main menu
    private void buildAndShowMainMenu() {
        String title = (devName != null && devName.length() > 0)
            ? "PyIDE [" + devName + "] Py" + pyVersion
            : "Python IDE v3 | Py" + pyVersion;
        mainMenu = new List(title, List.IMPLICIT, SCRIPT_NAMES, null);
        mainMenu.addCommand(exitCmd);
        mainMenu.addCommand(selectCmd);
        mainMenu.addCommand(openCmd);
        mainMenu.addCommand(aboutCmd);
        mainMenu.addCommand(settingsCmd);
        mainMenu.setCommandListener(this);
        display.setCurrent(mainMenu);
    }

    // Output form
    private void buildOutputForm() {
        outputForm = new Form("Output");
        outputItem = new StringItem("Result:", "\n(Run a script to see output)");
        outputItem.setLayout(Item.LAYOUT_LEFT);
        outputForm.append(outputItem);
        outputForm.addCommand(backCmd);
        outputForm.addCommand(clearCmd);
        outputForm.setCommandListener(this);
    }

    // Command handler
    public void commandAction(Command cmd, Displayable d) {
        if (cmd == exitCmd) {
            try { destroyApp(true); } catch (MIDletStateChangeException e) {}
            notifyDestroyed();

        } else if (cmd == selectCmd ||
                   (d == mainMenu && cmd == List.SELECT_COMMAND)) {
            int index = mainMenu.getSelectedIndex();
            if (index == SCRIPT_NAMES.length - 1) {
                showGraphicsDemo();
            } else {
                openEditor(index);
            }

        } else if (cmd == backCmd) {
            if (d == graphicsDemo) {
                if (graphicsDemo != null) graphicsDemo.stopAnimation();
                display.setCurrent(mainMenu);
            } else if (d == outputForm) {
                display.setCurrent(editorScreen.getForm());
            } else {
                display.setCurrent(mainMenu);
            }

        } else if (cmd == runCmd) {
            runScript();

        } else if (cmd == newCmd) {
            openEditor(0);

        } else if (cmd == clearCmd) {
            outputItem.setText("\n(Output cleared)");
            if (editorScreen != null) {
                display.setCurrent(editorScreen.getForm());
            } else {
                display.setCurrent(mainMenu);
            }

        } else if (cmd == saveCmd) {
            saveCurrentScript();

        } else if (cmd == openCmd) {
            showFileBrowser();

        } else if (cmd == aboutCmd) {
            showAbout();

        } else if (cmd == settingsCmd) {
            showSettings();
        }
    }

    // Open editor
    private void openEditor(int index) {
        String   name    = SCRIPT_NAMES[index];
        String[] src     = pyVersion.equals("2") ? SCRIPTS_PY2 : SCRIPTS_PY3;
        String   content = src[index];

        editorScreen = new EditorScreen(name, content, this, pyVersion);
        editorScreen.getForm().addCommand(runCmd);
        editorScreen.getForm().addCommand(backCmd);
        editorScreen.getForm().addCommand(newCmd);
        editorScreen.getForm().addCommand(saveCmd);
        editorScreen.getForm().setCommandListener(this);
        display.setCurrent(editorScreen.getForm());
    }

    // Run script
    private void runScript() {
        String code = editorScreen.getCode();
        interpreter.setFileManager(fileManager);
        String output = interpreter.execute(code);
        outputItem.setText("\n" + output);
        display.setCurrent(outputForm);
    }

    // Graphics Demo
    private void showGraphicsDemo() {
        if (graphicsDemo == null) {
            graphicsDemo = new GraphicsDemo(this);
        }
        graphicsDemo.addCommand(backCmd);
        graphicsDemo.setCommandListener(this);
        display.setCurrent(graphicsDemo);
        graphicsDemo.startAnimation();
    }

    // About screen
    private void showAbout() {
        Form about = new Form("About");

        StringItem t = new StringItem("", "Python IDE v3.0");
        t.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        about.append(t);

        StringItem sep = new StringItem("", "-------------------");
        sep.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
        about.append(sep);

        about.append(makeInfo("Platform",  "J2ME MIDP 2.0 / CLDC 1.1"));
        about.append(makeInfo("File I/O",  "JSR-75 FileConnection API"));
        about.append(makeInfo("Graphics",  "MIDP Low-Level Canvas API"));
        about.append(makeInfo("Python 3",  "print(x), parentheses style"));
        about.append(makeInfo("Python 2",  "print x, legacy style"));
        about.append(makeInfo("Storage",   fileManager.isAvailable()
                                            ? fileManager.getBaseDir()
                                            : "JSR-75 not detected"));
        about.append(makeInfo("Developer", devName != null ? devName : "---"));
        about.append(makeInfo("Mode",      "Python " + pyVersion + " active"));

        about.addCommand(backCmd);
        about.setCommandListener(this);
        display.setCurrent(about);
    }

    private StringItem makeInfo(String label, String value) {
        StringItem si = new StringItem(label + ": ", value);
        si.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        return si;
    }

    // Settings screen
    private void showSettings() {
        final Form settings = new Form("Settings");

        // Python version selector
        final ChoiceGroup pyVer = new ChoiceGroup(
            "Python Version:", ChoiceGroup.EXCLUSIVE,
            new String[]{"Python 3  (modern)", "Python 2  (legacy)"},
            null);
        pyVer.setSelectedIndex(pyVersion.equals("2") ? 1 : 0, true);
        settings.append(pyVer);

        // Developer name
        final TextField devField = new TextField(
            "Developer Name:", devName != null ? devName : "", 30, TextField.ANY);
        settings.append(devField);

        // Storage info (read-only)
        StringItem storInfo = new StringItem(
            "Storage:", fileManager.isAvailable()
                ? "\n" + fileManager.getStorageInfo()
                : "\nJSR-75 not available");
        storInfo.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        settings.append(storInfo);

        final Command saveSetCmd = new Command("Save",   Command.OK,   1);
        final Command canSetCmd  = new Command("Cancel", Command.BACK, 2);
        settings.addCommand(saveSetCmd);
        settings.addCommand(canSetCmd);
        settings.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if (cmd == saveSetCmd) {
                    pyVersion = (pyVer.getSelectedIndex() == 1) ? "2" : "3";
                    saveSetting("pyVer", pyVersion);
                    String newName = devField.getString().trim();
                    if (newName.length() > 0) {
                        devName = newName;
                        saveDevName(devName);
                    }
                    buildAndShowMainMenu();
                } else {
                    display.setCurrent(mainMenu);
                }
            }
        });
        display.setCurrent(settings);
    }

    // Save current script via JSR-75
    private void saveCurrentScript() {
        if (editorScreen == null) return;
        final String code = editorScreen.getCode();

        final Form saveForm = new Form("Save Script");
        saveForm.append(new StringItem("", "Enter filename to save:"));
        final TextField nameField = new TextField(
            "Filename:", "script.py", 50, TextField.ANY);
        saveForm.append(nameField);

        final Command okCmd  = new Command("Save",   Command.OK,   1);
        final Command canCmd = new Command("Cancel", Command.BACK, 2);
        saveForm.addCommand(okCmd);
        saveForm.addCommand(canCmd);
        saveForm.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if (cmd == okCmd) {
                    String fname = nameField.getString().trim();
                    if (fname.length() == 0) fname = "script.py";
                    String result = fileManager.writeFile(fname, code);
                    outputItem.setText("\n" + result);
                    display.setCurrent(outputForm);
                } else {
                    display.setCurrent(editorScreen.getForm());
                }
            }
        });
        display.setCurrent(saveForm);
    }

    // File browser (JSR-75)
    private void showFileBrowser() {
        final String[] files = fileManager.listPyFiles();
        if (files == null || files.length == 0) {
            Alert alert = new Alert("No Files",
                "No .py files found.\nSave a script first.",
                null, AlertType.INFO);
            alert.setTimeout(2500);
            display.setCurrent(alert, mainMenu);
            return;
        }

        final List fileList = new List("Open File", List.IMPLICIT, files, null);
        final Command selCmd = new Command("Open",   Command.OK,   1);
        final Command canCmd = new Command("Cancel", Command.BACK, 2);
        fileList.addCommand(selCmd);
        fileList.addCommand(canCmd);
        fileList.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if (cmd == selCmd || cmd == List.SELECT_COMMAND) {
                    int    idx     = fileList.getSelectedIndex();
                    String fn      = files[idx];
                    String content = fileManager.readFile(fn);
                    editorScreen = new EditorScreen(fn, content, PythonIDE.this, pyVersion);
                    editorScreen.getForm().addCommand(runCmd);
                    editorScreen.getForm().addCommand(backCmd);
                    editorScreen.getForm().addCommand(newCmd);
                    editorScreen.getForm().addCommand(saveCmd);
                    editorScreen.getForm().setCommandListener(PythonIDE.this);
                    display.setCurrent(editorScreen.getForm());
                } else {
                    display.setCurrent(mainMenu);
                }
            }
        });
        display.setCurrent(fileList);
    }

    // RMS: dev name
    private String loadDevName() {
        try {
            RecordStore rs = RecordStore.openRecordStore(RMS_STORE, true);
            if (rs.getNumRecords() > 0) {
                byte[] data = rs.getRecord(1);
                rs.closeRecordStore();
                return new String(data, "UTF-8");
            }
            rs.closeRecordStore();
        } catch (Exception e) {}
        return null;
    }

    private void saveDevName(String name) {
        try {
            RecordStore rs = RecordStore.openRecordStore(RMS_STORE, true);
            byte[] data = name.getBytes("UTF-8");
            if (rs.getNumRecords() == 0) rs.addRecord(data, 0, data.length);
            else                          rs.setRecord(1, data, 0, data.length);
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    // RMS: generic key=value settings store
    private String loadSetting(String key, String def) {
        try {
            RecordStore rs = RecordStore.openRecordStore(RMS_SETTINGS, true);
            RecordEnumeration en = rs.enumerateRecords(null, null, false);
            while (en.hasNextElement()) {
                int    id = en.nextRecordId();
                String s  = new String(rs.getRecord(id), "UTF-8");
                if (s.startsWith(key + "=")) {
                    en.destroy();
                    rs.closeRecordStore();
                    return s.substring(key.length() + 1);
                }
            }
            en.destroy();
            rs.closeRecordStore();
        } catch (Exception e) {}
        return def;
    }

    private void saveSetting(String key, String value) {
        try {
            RecordStore rs   = RecordStore.openRecordStore(RMS_SETTINGS, true);
            String      entry = key + "=" + value;
            byte[]      data  = entry.getBytes("UTF-8");
            RecordEnumeration en = rs.enumerateRecords(null, null, false);
            while (en.hasNextElement()) {
                int    id = en.nextRecordId();
                String s  = new String(rs.getRecord(id), "UTF-8");
                if (s.startsWith(key + "=")) {
                    rs.setRecord(id, data, 0, data.length);
                    en.destroy();
                    rs.closeRecordStore();
                    return;
                }
            }
            en.destroy();
            rs.addRecord(data, 0, data.length);
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    // Accessors
    public Display     getDisplay()     { return display; }
    public String      getDevName()     { return devName; }
    public String      getPyVersion()   { return pyVersion; }
    public FileManager getFileManager() { return fileManager; }

    public void showOutput(String text) {
        outputItem.setText("\n" + text);
        display.setCurrent(outputForm);
    }
}
