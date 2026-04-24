import javax.microedition.lcdui.*;
import java.util.Vector;

/**
 * EditorScreen v2.1 – Enhanced code editor.
 *
 * New in v2.1:
 *   - Copy / Paste  (in-app clipboard)
 *   - Character counter  (live, shows X / 8000)
 *   - Word counter
 *   - Clear editor (with confirmation)
 *   - Comment toggle on last line
 *   - Find & Replace dialog
 *   - Line number prefix toggle
 *   - Last-modified timestamp
 *   - Code Examples submenu (loaded from PythonIDE)
 *   - Full-screen TextBox edit mode
 *   - Py2 / Py3 keyword lists
 *
 * MIDP 2.0 / CLDC 1.1 compatible – no generics, no enhanced-for.
 */
public class EditorScreen {

    // ── UI refs ────────────────────────────────────────────────────────────
    private Form       editorForm;
    private TextField  codeField;
    private StringItem lineNumberItem;
    private StringItem charCountItem;
    private StringItem wordCountItem;
    private StringItem modifiedItem;
    private StringItem fileStatusItem;
    private StringItem pyModeItem;
    private ChoiceGroup syntaxHelper;

    private PythonIDE midlet;
    private String    pyVersion;
    private String    currentFileName = null;

    // ── In-app clipboard ──────────────────────────────────────────────────
    private String clipboard = "";

    // ── Timestamp ─────────────────────────────────────────────────────────
    private long lastModifiedTime;

    // ── Commands (instance fields required for MIDP 2.0 CommandListener) ──
    private Command insertCmd;
    private Command fullEditCmd;
    private Command copyCmd;
    private Command pasteCmd;
    private Command clearCmd;
    private Command commentCmd;
    private Command findCmd;
    private Command lineNumCmd;

    // ── Python 3 keywords / snippets ──────────────────────────────────────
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
        "raise Exception()",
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
        "range()",
        "len()",
        "int()",
        "float()",
        "str()",
        "bool()",
        "list()",
        "dict()",
        "tuple()",
        "set()",
        "type()",
        "abs()",
        "max()",
        "min()",
        "sum()",
        "round()",
        "sorted()",
        "reversed()",
        "enumerate()",
        "zip()",
        "input()",
        "chr()",
        "ord()",
        "hex()",
        "bin()",
        "repr()",
        "hasattr()",
        "getattr()",
        "isinstance()",
        "--- Math (import math) ---",
        "import math\n",
        "math.sqrt()",
        "math.pi",
        "math.e",
        "math.floor()",
        "math.ceil()",
        "math.pow()",
        "math.sin()",
        "math.cos()",
        "math.tan()",
        "math.log()",
        "math.factorial()",
        "math.gcd(, )",
        "--- File I/O (JSR-75) ---",
        "file_write('name.py', content)",
        "file_read('name.py')",
        "file_list()",
        "file_exists('name.py')",
        "file_delete('name.py')",
        "file_append('log.txt', line)",
        "storage_info()",
        "--- Snippets (Python 3) ---",
        "for i in range(10):\n    print(i)\n",
        "def func(x):\n    return x\n",
        "if x == 0:\n    pass\nelse:\n    pass\n",
        "while True:\n    break\n",
        "class MyClass:\n    def __init__(self):\n        pass\n    def greet(self):\n        print('Hello')\n",
        "try:\n    pass\nexcept Exception as e:\n    print(str(e))\nfinally:\n    pass\n",
        "nums = [x*x for x in range(10)]\nprint(nums)\n",
        "d = {'key': 'value', 'n': 42}\nfor k, v in d.items():\n    print(k, '=', v)\n",
        "# Fibonacci\na, b = 0, 1\nfor _ in range(10):\n    print(a)\n    a, b = b, a+b\n",
        "# File read\ncontent = file_read('script.py')\nprint(content)\n",
        "# File write\nresult = 'Hello'\nfile_write('out.txt', result)\n"
    };

    // ── Python 2 keywords / snippets ──────────────────────────────────────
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
        "raise",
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
        "xrange()",
        "len()",
        "int()",
        "float()",
        "str()",
        "unicode()",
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
        "--- Math (import math) ---",
        "import math\n",
        "math.sqrt()",
        "math.pi",
        "math.floor()",
        "math.ceil()",
        "math.pow()",
        "math.sin()",
        "math.cos()",
        "--- File I/O (JSR-75) ---",
        "file_write('name.py', content)",
        "file_read('name.py')",
        "file_list()",
        "file_exists('name.py')",
        "file_delete('name.py')",
        "file_append('log.txt', line)",
        "storage_info()",
        "--- Snippets (Python 2) ---",
        "for i in range(10):\n    print i\n",
        "def func(x):\n    return x\n",
        "if x == 0:\n    pass\n",
        "while True:\n    break\n",
        "class MyClass:\n    def __init__(self):\n        pass\n",
        "try:\n    pass\nexcept Exception as e:\n    print str(e)\n",
        "# Fibonacci\na, b = 0, 1\nfor _ in range(10):\n    print a\n    a, b = b, a+b\n",
        "# File read\ncontent = file_read('script.py')\nprint content\n",
        "# File write\nresult = 'Hello'\nfile_write('out.txt', result)\n"
    };

    // ── Constructor ────────────────────────────────────────────────────────
    public EditorScreen(String scriptName, String initialCode,
                        PythonIDE midlet, String pyVersion) {
        this.midlet    = midlet;
        this.pyVersion = (pyVersion != null) ? pyVersion : "3";
        if (scriptName != null && scriptName.endsWith(".py")) {
            currentFileName = scriptName;
        }
        lastModifiedTime = System.currentTimeMillis();
        buildUI(scriptName, (initialCode != null) ? initialCode : "");
    }

    // ── Build UI ───────────────────────────────────────────────────────────
    private void buildUI(String scriptName, String initialCode) {
        editorForm = new Form("Edit: " + scriptName);

        // Python version indicator
        pyModeItem = new StringItem("", "[Py" + pyVersion + "] " + scriptName);
        pyModeItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(pyModeItem);

        // File status
        fileStatusItem = new StringItem("File: ",
            (currentFileName != null) ? currentFileName : "(unsaved)");
        fileStatusItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(fileStatusItem);

        // Line / char / word / modified row
        lineNumberItem = new StringItem("Lines: ", countLines(initialCode));
        lineNumberItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(lineNumberItem);

        charCountItem = new StringItem("Chars: ",
            initialCode.length() + " / 8000");
        charCountItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(charCountItem);

        wordCountItem = new StringItem("Words: ", countWords(initialCode));
        wordCountItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(wordCountItem);

        modifiedItem = new StringItem("Modified: ", "just now");
        modifiedItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        editorForm.append(modifiedItem);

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

        // Keyword / snippet inserter
        String[] kws = pyVersion.equals("2") ? PY2_KEYWORDS : PY3_KEYWORDS;
        syntaxHelper = new ChoiceGroup("Insert:", ChoiceGroup.POPUP, kws, null);
        editorForm.append(syntaxHelper);

        // ── Commands ──────────────────────────────────────────────────────
        insertCmd   = new Command("Insert",    Command.SCREEN, 4);
        fullEditCmd = new Command("Fullscreen", Command.SCREEN, 5);
        copyCmd     = new Command("Copy",      Command.SCREEN, 6);
        pasteCmd    = new Command("Paste",     Command.SCREEN, 7);
        clearCmd    = new Command("Clear",     Command.SCREEN, 8);
        commentCmd  = new Command("# Toggle",  Command.SCREEN, 9);
        findCmd     = new Command("Find/Repl", Command.SCREEN, 10);
        lineNumCmd  = new Command("LineNums",  Command.SCREEN, 11);

        editorForm.addCommand(insertCmd);
        editorForm.addCommand(fullEditCmd);
        editorForm.addCommand(copyCmd);
        editorForm.addCommand(pasteCmd);
        editorForm.addCommand(clearCmd);
        editorForm.addCommand(commentCmd);
        editorForm.addCommand(findCmd);
        editorForm.addCommand(lineNumCmd);

        // ── Live stats ────────────────────────────────────────────────────
        editorForm.setItemStateListener(new ItemStateListener() {
            public void itemStateChanged(Item item) {
                if (item == codeField) {
                    String code = codeField.getString();
                    lineNumberItem.setText(countLines(code));
                    charCountItem.setText(code.length() + " / 8000");
                    wordCountItem.setText(countWords(code));
                    lastModifiedTime = System.currentTimeMillis();
                    modifiedItem.setText("just now");
                }
            }
        });

        // ── Command listener ──────────────────────────────────────────────
        editorForm.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if      (cmd == insertCmd)   { insertKeyword(); }
                else if (cmd == fullEditCmd) { openFullTextBox(); }
                else if (cmd == copyCmd)     { copyToClipboard(); }
                else if (cmd == pasteCmd)    { pasteFromClipboard(); }
                else if (cmd == clearCmd)    { confirmClear(); }
                else if (cmd == commentCmd)  { toggleCommentLine(); }
                else if (cmd == findCmd)     { showFindDialog(); }
                else if (cmd == lineNumCmd)  { toggleLineNumberPrefix(); }
                else                         { midlet.commandAction(cmd, d); }
            }
        });
    }

    // ── Insert keyword ─────────────────────────────────────────────────────
    private void insertKeyword() {
        String[] kws = pyVersion.equals("2") ? PY2_KEYWORDS : PY3_KEYWORDS;
        int    idx = syntaxHelper.getSelectedIndex();
        String kw  = kws[idx];
        if (kw.startsWith("---")) {
            showAlert("Info", "Select a keyword or snippet, not a header.", AlertType.INFO);
            return;
        }
        String updated = codeField.getString() + kw;
        codeField.setString(updated);
        refreshStats(updated);
    }

    // ── Full-screen edit mode (TextBox fills entire display) ─────────────
    private void openFullTextBox() {
        String title = (currentFileName != null ? currentFileName : "script.py") + " [FULL]";
        final TextBox fullEditor = new TextBox(title, codeField.getString(), 8000, TextField.ANY);

        final Command doneCmd   = new Command("Done",   Command.OK,     1);
        final Command runFsCmd  = new Command("Run",    Command.SCREEN, 2);
        final Command saveFsCmd = new Command("Save",   Command.SCREEN, 3);
        final Command cancelCmd = new Command("Cancel", Command.BACK,   4);

        fullEditor.addCommand(doneCmd);
        fullEditor.addCommand(runFsCmd);
        fullEditor.addCommand(saveFsCmd);
        fullEditor.addCommand(cancelCmd);

        fullEditor.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == cancelCmd) {
                    midlet.getDisplay().setCurrent(editorForm);
                    return;
                }
                // Sync code back to main editor field
                String code = fullEditor.getString();
                codeField.setString(code);
                refreshStats(code);
                if (c == doneCmd) {
                    midlet.getDisplay().setCurrent(editorForm);
                } else if (c == runFsCmd) {
                    midlet.getDisplay().setCurrent(editorForm);
                    midlet.runFromEditor();
                } else if (c == saveFsCmd) {
                    midlet.saveCurrentFilePublic();
                    midlet.getDisplay().setCurrent(editorForm);
                }
            }
        });
        midlet.getDisplay().setCurrent(fullEditor);
    }

    // ── Copy ──────────────────────────────────────────────────────────────
    private void copyToClipboard() {
        clipboard = codeField.getString();
        showAlert("Copied", "Code copied (" + clipboard.length() + " chars)", AlertType.INFO);
    }

    // ── Paste ─────────────────────────────────────────────────────────────
    private void pasteFromClipboard() {
        if (clipboard.length() == 0) {
            showAlert("Empty", "Clipboard is empty.", AlertType.ERROR);
            return;
        }
        String updated = codeField.getString() + clipboard;
        codeField.setString(updated);
        refreshStats(updated);
    }

    // ── Clear (with confirmation) ──────────────────────────────────────────
    private void confirmClear() {
        final Alert confirm = new Alert("Clear Editor",
            "Delete ALL code?\n\nThis cannot be undone.",
            null, AlertType.CONFIRMATION);
        final Command yesCmd = new Command("Yes, Clear", Command.OK, 1);
        final Command noCmd  = new Command("Cancel",     Command.CANCEL, 2);
        confirm.addCommand(yesCmd);
        confirm.addCommand(noCmd);
        confirm.setTimeout(Alert.FOREVER);
        confirm.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == yesCmd) {
                    codeField.setString("");
                    refreshStats("");
                }
                midlet.getDisplay().setCurrent(editorForm);
            }
        });
        midlet.getDisplay().setCurrent(confirm);
    }

    // ── Comment toggle ─────────────────────────────────────────────────────
    private void toggleCommentLine() {
        String code = codeField.getString();
        if (code.length() == 0) return;

        // Split on \n preserving empty lines
        Vector lines = splitLines(code);
        if (lines.size() == 0) return;

        // Toggle last non-empty line
        int target = lines.size() - 1;
        while (target > 0 && ((String)lines.elementAt(target)).trim().length() == 0) {
            target--;
        }

        String line = (String) lines.elementAt(target);
        String trimmed = line.trim();
        // Preserve leading whitespace
        // Preserve leading whitespace (manual, CLDC 1.1 compatible)
        int leading = 0;
        while (leading < line.length() && (line.charAt(leading) == ' ' || line.charAt(leading) == '\t'))
            leading++;
        String indent = line.substring(0, leading);
        String content = line.substring(leading);

        if (content.startsWith("#")) {
            lines.setElementAt(indent + content.substring(1), target);
        } else {
            lines.setElementAt(indent + "#" + content, target);
        }

        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append((String) lines.elementAt(i));
        }
        String updated = sb.toString();
        codeField.setString(updated);
        refreshStats(updated);
    }

    // ── Find & Replace ────────────────────────────────────────────────────
    private void showFindDialog() {
        final Form findForm = new Form("Find & Replace");
        final TextField findField    = new TextField("Find:",    "", 100, TextField.ANY);
        final TextField replaceField = new TextField("Replace:", "", 100, TextField.ANY);
        findForm.append(findField);
        findForm.append(replaceField);

        final Command doCmd     = new Command("Replace All", Command.OK,   1);
        final Command findOnCmd = new Command("Find Next",   Command.SCREEN, 2);
        final Command cancelCmd = new Command("Cancel",      Command.BACK,  3);
        findForm.addCommand(doCmd);
        findForm.addCommand(findOnCmd);
        findForm.addCommand(cancelCmd);

        findForm.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == cancelCmd) {
                    midlet.getDisplay().setCurrent(editorForm);
                    return;
                }
                String find    = findField.getString();
                String replace = replaceField.getString();
                if (find.length() == 0) {
                    midlet.getDisplay().setCurrent(editorForm);
                    return;
                }
                if (c == doCmd) {
                    String text = codeField.getString();
                    int count = 0;
                    StringBuffer sb = new StringBuffer();
                    int idx, start = 0;
                    while ((idx = text.indexOf(find, start)) >= 0) {
                        sb.append(text.substring(start, idx)).append(replace);
                        start = idx + find.length();
                        count++;
                    }
                    sb.append(text.substring(start));
                    String updated = sb.toString();
                    codeField.setString(updated);
                    refreshStats(updated);
                    showAlert("Done", count + " replacement(s) made.", AlertType.INFO);
                    midlet.getDisplay().setCurrent(editorForm);
                } else if (c == findOnCmd) {
                    String text = codeField.getString();
                    int idx = text.indexOf(find);
                    if (idx >= 0) {
                        showAlert("Found", "First at char " + idx + "\n\"" + 
                            text.substring(idx, Math.min(idx+30, text.length())) + "\"", AlertType.INFO);
                    } else {
                        showAlert("Not Found", "\"" + find + "\" not found.", AlertType.ERROR);
                    }
                    midlet.getDisplay().setCurrent(findForm);
                }
            }
        });

        midlet.getDisplay().setCurrent(findForm);
    }

    // ── Line number prefix toggle ──────────────────────────────────────────
    private void toggleLineNumberPrefix() {
        String code = codeField.getString();
        Vector lines = splitLines(code);
        if (lines.size() == 0) return;

        boolean hasNumbers = false;
        if (lines.size() > 0) {
            String first = ((String)lines.elementAt(0)).trim();
            if (first.length() > 0 && Character.isDigit(first.charAt(0)) && first.indexOf(' ') > 0) {
                // check it looks like "1 code"
                int sp = first.indexOf(' ');
                String num = first.substring(0, sp);
                hasNumbers = true;
                for (int i = 0; i < num.length(); i++) if (!Character.isDigit(num.charAt(i))) { hasNumbers = false; break; }
            }
        }

        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            String line = (String) lines.elementAt(i);
            if (hasNumbers) {
                // Remove number prefix
                int sp = line.indexOf(' ');
                if (sp >= 0) {
                    String prefix = line.substring(0, sp);
                    boolean isNum = true;
                    for (int c = 0; c < prefix.length(); c++) if (!Character.isDigit(prefix.charAt(c))) { isNum = false; break; }
                    sb.append(isNum ? line.substring(sp+1) : line);
                } else {
                    sb.append(line);
                }
            } else {
                sb.append((i+1) + " " + line);
            }
        }
        String updated = sb.toString();
        codeField.setString(updated);
        refreshStats(updated);
    }

    // ── Stats refresh ──────────────────────────────────────────────────────
    private void refreshStats(String code) {
        lineNumberItem.setText(countLines(code));
        charCountItem.setText(code.length() + " / 8000");
        wordCountItem.setText(countWords(code));
        lastModifiedTime = System.currentTimeMillis();
        modifiedItem.setText("just now");
    }

    // ── Helpers ────────────────────────────────────────────────────────────
    private String countLines(String code) {
        if (code == null || code.length() == 0) return "1";
        int count = 1;
        for (int i = 0; i < code.length(); i++) {
            if (code.charAt(i) == '\n') count++;
        }
        return String.valueOf(count);
    }

    private String countWords(String code) {
        if (code == null || code.trim().length() == 0) return "0";
        int count = 0;
        boolean inWord = false;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            boolean ws = (c == ' ' || c == '\t' || c == '\n' || c == '\r');
            if (!ws && !inWord) { count++; inWord = true; }
            else if (ws) inWord = false;
        }
        return String.valueOf(count);
    }

    private Vector splitLines(String code) {
        Vector v = new Vector();
        int start = 0;
        for (int i = 0; i <= code.length(); i++) {
            if (i == code.length() || code.charAt(i) == '\n') {
                v.addElement(code.substring(start, i));
                start = i + 1;
            }
        }
        return v;
    }

    private void showAlert(String title, String text, AlertType type) {
        Alert a = new Alert(title, text, null, type);
        a.setTimeout(2000);
        midlet.getDisplay().setCurrent(a, editorForm);
    }

    // ── Public accessors ───────────────────────────────────────────────────
    public String getCode()            { return codeField.getString(); }
    public Form   getForm()            { return editorForm; }
    public String getCurrentFileName() { return currentFileName; }

    public void setCode(String code) {
        codeField.setString(code);
        refreshStats(code);
    }

    public void setCurrentFileName(String fn) {
        currentFileName = fn;
        fileStatusItem.setText((fn != null) ? fn : "(unsaved)");
    }
}