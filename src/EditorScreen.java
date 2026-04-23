import javax.microedition.lcdui.*;
import java.util.Vector;

/**
 * EditorScreen v3 – code editor with Python 2/3 syntax helper and JSR-75 ops.
 * MIDP 2.0 / CLDC 1.1 compatible.
 */
public class EditorScreen {

    private Form       editorForm;
    private TextField  codeField;
    private StringItem lineNumberItem;
    private StringItem fileStatusItem;
    private StringItem pyModeItem;
    private ChoiceGroup syntaxHelper;
    private PythonIDE  midlet;
    private String     pyVersion;

    private String currentFileName = null;

    // Commands as instance fields (not local variables)
    private Command insertCmd;
    private Command fullEditCmd;

    // Python 3 keywords / snippets
    private static final String[] PY3_KEYWORDS = {
        "--- Statements ---",
        "print()",
        "print('', end='')",
        "if :",
        "else:",
        "elif :",
        "for  in range():",
        "while :",
        "def ():",
        "class :",
        "return ",
        "import ",
        "from  import ",
        "try:",
        "except:",
        "except Exception as e:",
        "finally:",
        "raise ",
        "pass",
        "break",
        "continue",
        "del ",
        "global ",
        "in ",
        "not ",
        "and ",
        "or ",
        "is ",
        "lambda :",
        "with  as :",
        "assert ",
        "--- Builtins ---",
        "print()",
        "range()",
        "len()",
        "int()",
        "float()",
        "str()",
        "list()",
        "dict()",
        "tuple()",
        "set()",
        "type()",
        "abs()",
        "max()",
        "min()",
        "sum()",
        "sorted()",
        "reversed()",
        "enumerate()",
        "zip()",
        "input()",
        "repr()",
        "hasattr()",
        "getattr()",
        "isinstance()",
        "open()",
        "--- File I/O (JSR-75) ---",
        "file_write('name.py', content)",
        "file_read('name.py')",
        "file_list()",
        "file_exists('name.py')",
        "file_delete('name.py')",
        "file_append('log.txt', line)",
        "storage_info()",
        "--- Math ---",
        "import math\n",
        "math.sqrt()",
        "math.pi",
        "math.floor()",
        "math.ceil()",
        "math.pow()",
        "math.sin()",
        "math.cos()",
        "--- Snippets (Python 3) ---",
        "for i in range(10):\n    ",
        "def func(x):\n    return x\n",
        "if x == 0:\n    pass\n",
        "while True:\n    break\n",
        "class MyClass:\n    def __init__(self):\n        pass\n",
        "try:\n    pass\nexcept Exception as e:\n    print(str(e))\n",
        "# Read file\ncontent = file_read('script.py')\nprint(content)\n",
        "# Write file\nresult = 'Hello'\nfile_write('out.txt', result)\n"
    };

    // Python 2 keywords / snippets
    private static final String[] PY2_KEYWORDS = {
        "--- Statements ---",
        "print ",
        "print()",
        "if :",
        "else:",
        "elif :",
        "for  in range():",
        "while :",
        "def ():",
        "class :",
        "return ",
        "import ",
        "from  import ",
        "try:",
        "except:",
        "except Exception as e:",
        "finally:",
        "raise ",
        "pass",
        "break",
        "continue",
        "del ",
        "global ",
        "in ",
        "not ",
        "and ",
        "or ",
        "is ",
        "lambda ",
        "with  as :",
        "assert ",
        "--- Builtins ---",
        "range()",
        "len()",
        "int()",
        "float()",
        "str()",
        "list()",
        "dict()",
        "tuple()",
        "set()",
        "type()",
        "abs()",
        "max()",
        "min()",
        "sum()",
        "sorted()",
        "reversed()",
        "enumerate()",
        "zip()",
        "raw_input()",
        "input()",
        "repr()",
        "hasattr()",
        "getattr()",
        "isinstance()",
        "open()",
        "--- File I/O (JSR-75) ---",
        "file_write('name.py', content)",
        "file_read('name.py')",
        "file_list()",
        "file_exists('name.py')",
        "file_delete('name.py')",
        "file_append('log.txt', line)",
        "storage_info()",
        "--- Math ---",
        "import math\n",
        "math.sqrt()",
        "math.pi",
        "math.floor()",
        "math.ceil()",
        "math.pow()",
        "math.sin()",
        "math.cos()",
        "--- Snippets (Python 2) ---",
        "for i in range(10):\n    ",
        "def func(x):\n    return x\n",
        "if x == 0:\n    pass\n",
        "while True:\n    break\n",
        "class MyClass:\n    def __init__(self):\n        pass\n",
        "try:\n    pass\nexcept Exception as e:\n    print str(e)\n",
        "# Read file\ncontent = file_read('script.py')\nprint content\n",
        "# Write file\nresult = 'Hello'\nfile_write('out.txt', result)\n"
    };

    // Constructor
    public EditorScreen(String scriptName, String initialCode,
                        PythonIDE midlet, String pyVersion) {
        this.midlet    = midlet;
        this.pyVersion = pyVersion != null ? pyVersion : "3";
        if (scriptName != null && scriptName.endsWith(".py")) {
            currentFileName = scriptName;
        }
        buildUI(scriptName, initialCode != null ? initialCode : "");
    }

    // Build UI
    private void buildUI(String scriptName, String initialCode) {
        String verLabel = "Python " + pyVersion + " Mode";
        editorForm = new Form("Edit: " + scriptName);

        // Python version indicator
        pyModeItem = new StringItem("", "[Py" + pyVersion + "] " + scriptName);
        pyModeItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(pyModeItem);

        // File status
        fileStatusItem = new StringItem("File: ",
            currentFileName != null ? currentFileName : "(unsaved)");
        fileStatusItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(fileStatusItem);

        // Line count
        lineNumberItem = new StringItem("Lines: ", countLines(initialCode));
        lineNumberItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(lineNumberItem);

        // Storage status
        StringItem storageItem = new StringItem("Storage: ",
            midlet.getFileManager().isAvailable()
                ? midlet.getFileManager().getBaseDir()
                : "JSR-75 not detected");
        storageItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(storageItem);

        // Code editor field
        codeField = new TextField("Code:", initialCode, 8000, TextField.ANY);
        editorForm.append(codeField);

        // Keyword / snippet inserter — use Py3 or Py2 list
        String[] kws = pyVersion.equals("2") ? PY2_KEYWORDS : PY3_KEYWORDS;
        syntaxHelper = new ChoiceGroup("Insert:", ChoiceGroup.POPUP, kws, null);
        editorForm.append(syntaxHelper);

        // Create commands as instance fields (not final local variables)
        insertCmd   = new Command("Insert",    Command.SCREEN, 4);
        fullEditCmd = new Command("Full Edit", Command.SCREEN, 5);
        editorForm.addCommand(insertCmd);
        editorForm.addCommand(fullEditCmd);

        // Live line count
        editorForm.setItemStateListener(new ItemStateListener() {
            public void itemStateChanged(Item item) {
                if (item == codeField) {
                    lineNumberItem.setText(countLines(codeField.getString()));
                }
            }
        });

        // Command listener with Full Edit support
        editorForm.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if (cmd == insertCmd) {
                    insertKeyword();
                } else if (cmd == fullEditCmd) {
                    openFullTextBox();
                } else {
                    midlet.commandAction(cmd, d);
                }
            }
        });
    }

    // Insert selected keyword at end of code
    private void insertKeyword() {
        String[] kws = pyVersion.equals("2") ? PY2_KEYWORDS : PY3_KEYWORDS;
        int    idx = syntaxHelper.getSelectedIndex();
        String kw  = kws[idx];
        if (kw.startsWith("---")) return;

        String current = codeField.getString();
        String updated = current + kw;
        codeField.setString(updated);
        lineNumberItem.setText(countLines(updated));
    }

    // Full-screen TextBox editor
    private void openFullTextBox() {
        final TextBox fullEditor = new TextBox(
            "Edit Script",
            codeField.getString(),
            8000,
            TextField.ANY
        );

        final Command doneCmd = new Command("Done", Command.OK, 1);
        fullEditor.addCommand(doneCmd);

        fullEditor.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == doneCmd) {
                    setCode(fullEditor.getString());
                    midlet.getDisplay().setCurrent(editorForm);
                }
            }
        });

        midlet.getDisplay().setCurrent(fullEditor);
    }

    // Helpers
    private String countLines(String code) {
        if (code == null || code.length() == 0) return "1";
        int count = 1;
        for (int i = 0; i < code.length(); i++) {
            if (code.charAt(i) == '\n') count++;
        }
        return String.valueOf(count);
    }

    // Accessors
    public String getCode()  { return codeField.getString(); }
    public Form   getForm()  { return editorForm; }

    public void setCode(String code) {
        codeField.setString(code);
        lineNumberItem.setText(countLines(code));
    }

    public String getCurrentFileName()          { return currentFileName; }
    public void   setCurrentFileName(String fn) {
        currentFileName = fn;
        fileStatusItem.setText(fn != null ? fn : "(unsaved)");
    }
}