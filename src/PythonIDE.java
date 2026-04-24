import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.rms.*;
import java.util.Vector;

/**
 * PY2ME - Python for J2ME Phones
 * PythonIDE v2.2 - MIDlet entry point and controller
 *
 * Vendor  : DASH ANIMATION V2
 * YouTube : https://youtube.com/@dash______animationv2
 * GitHub  : https://github.com/Dahmalahi/PY2ME-python-for-j2me-phones-
 *
 * New in v2.2:
 *   - Theme engine  (Dark/Light/Hacker/Sunset) persisted in RMS
 *   - Debug console (step-trace, variable watch)
 *   - Output history (last 10 runs, browseable)
 *   - Snippet library (30+ ready-to-paste blocks)
 *   - Storage manager UI (list, info, open, refresh)
 *   - Sub-runtime menu (clear globals, restart, GC, runtime info)
 *   - Settings v2 (theme, font, tab-size, auto-indent, word-wrap)
 *   - Run & Save combined action
 *   - Error line-number hint in output console
 *   - Runtime stats banner (heap free, elapsed ms)
 *   - File info (lines, chars, path)
 *   - Template chooser for New Script (blank/hello/class/file)
 *   - Vendor / links in About screen
 *   - All v2.1 features retained
 *
 * MIDP 2.0 / CLDC 1.1 compatible.
 */
public class PythonIDE extends MIDlet implements CommandListener {

    // Branding
    public static final String VERSION = "2.2";
    public static final String VENDOR  = "DASH ANIMATION V2";
    public static final String YT_URL  = "https://youtube.com/@dash______animationv2";
    public static final String GH_URL  = "https://github.com/Dahmalahi/PY2ME-python-for-j2me-phones-";

    // Display & screens
    private Display      display;
    private SplashScreen splashScreen;
    private List         mainMenu;
    private EditorScreen editorScreen;
    private FileManager  fileManager;
    private PythonInterpreter interpreter;

    // Commands
    private Command runCmd;
    private Command saveCmd;
    private Command runSaveCmd;
    private Command backCmd;
    private Command exitCmd;
    private Command debugCmd;
    private Command snippetsCmd;

    // Settings (persisted in RMS)
    private String  pyVersion    = "3";
    private String  devName      = "";
    private String  customPath   = "";
    private boolean showLineNums = false;
    private int     theme        = 0;
    private int     fontSize     = 1;
    private int     tabSize      = 4;
    private boolean autoIndent   = true;
    private boolean wordWrap     = true;
    private boolean debugMode    = false;

    // Output console
    private Form         outputForm;
    private StringItem   outputItem;
    private StringBuffer outputBuffer;
    private long         runStartTime;

    // Input dialog
    private String  inputResult = null;
    private boolean inputReady  = false;

    // Output history (last 10 runs)
    private Vector runHistory   = new Vector();
    private Vector runHistNames = new Vector();
    private static final int MAX_HISTORY = 10;

    private String lastDebugDump = "";

    private static final String RMS_STORE = "PY2ME22";
    private static final String[] THEME_NAMES = {"Dark","Light","Hacker","Sunset"};

    public PythonIDE() {
        display     = Display.getDisplay(this);
        fileManager = new FileManager();
        loadSettings();
    }

    public void startApp() {
        if (mainMenu != null) { display.setCurrent(mainMenu); return; }
        String splash = (devName.length() > 0) ? devName : VENDOR;
        splashScreen = new SplashScreen(this, splash, theme);
        display.setCurrent(splashScreen);
        splashScreen.startAnimation();
    }
    public void pauseApp() {}
    public void destroyApp(boolean u) { saveSettings(); notifyDestroyed(); }

    public void onSplashDone() {
        Display.getDisplay(this).callSerially(new Runnable() {
            public void run() { buildAndShowMainMenu(); }
        });
    }

    private void buildAndShowMainMenu() {
        mainMenu = new List("PY2ME  v" + VERSION, List.IMPLICIT);
        mainMenu.append("[ New Script ]",       null);
        mainMenu.append("[ Open File ]",        null);
        mainMenu.append("[ Snippets ]",         null);
        mainMenu.append("[ Examples ]",         null);
        mainMenu.append("[ Run Last ]",         null);
        mainMenu.append("[ Output History ]",   null);
        mainMenu.append("[ Storage Manager ]",  null);
        mainMenu.append("[ Sub-Runtime ]",      null);
        mainMenu.append("[ Settings ]",         null);
        mainMenu.append("[ About ]",            null);
        mainMenu.append("[ Exit ]",             null);

        runCmd      = new Command("Run",      Command.SCREEN,  1);
        saveCmd     = new Command("Save",     Command.SCREEN,  2);
        runSaveCmd  = new Command("Run+Save", Command.SCREEN,  3);
        backCmd     = new Command("Back",     Command.BACK,    4);
        exitCmd     = new Command("Exit",     Command.EXIT,    5);
        debugCmd    = new Command("Debug",    Command.SCREEN,  6);
        snippetsCmd = new Command("Snippets", Command.SCREEN,  7);

        mainMenu.setSelectCommand(List.SELECT_COMMAND);
        mainMenu.addCommand(exitCmd);
        mainMenu.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if (cmd == List.SELECT_COMMAND) {
                    int idx = mainMenu.getSelectedIndex();
                    switch (idx) {
                        case 0:  newScript();          break;
                        case 1:  showFileOpen();       break;
                        case 2:  showSnippets();       break;
                        case 3:  showExamples();       break;
                        case 4:  runCurrentEditor();   break;
                        case 5:  showOutputHistory();  break;
                        case 6:  showStorageManager(); break;
                        case 7:  showSubRuntime();     break;
                        case 8:  showSettings();       break;
                        case 9:  showAbout();          break;
                        case 10: notifyDestroyed();    break;
                    }
                } else if (cmd == exitCmd) {
                    notifyDestroyed();
                }
            }
        });

        if (editorScreen == null) {
            String hello = "# PY2ME  v" + VERSION + " - Python for J2ME Phones\n"
                + "# Vendor : " + VENDOR + "\n"
                + "# GitHub : " + GH_URL + "\n\n"
                + "print('Hello from PY2ME v" + VERSION + "!')\n"
                + "print('Running on J2ME MIDP 2.0 / CLDC 1.1')\n";
            editorScreen = new EditorScreen("main.py", hello, this, pyVersion);
            attachEditorCommands();
        }
        display.setCurrent(mainMenu);
    }

    private void newScript() {
        final Form f = new Form("New Script");
        final TextField nameFld = new TextField("Filename:", "script.py", 40, TextField.ANY);
        final TextField tmplFld = new TextField("Template (blank/hello/class/file):", "blank", 20, TextField.ANY);
        f.append(nameFld); f.append(tmplFld);
        final Command ok  = new Command("Create", Command.OK,   1);
        final Command can = new Command("Cancel", Command.BACK, 2);
        f.addCommand(ok); f.addCommand(can);
        f.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == ok) {
                    String name = nameFld.getString().trim();
                    if (!name.endsWith(".py")) name += ".py";
                    String tmpl = tmplFld.getString().trim().toLowerCase();
                    editorScreen = new EditorScreen(name, buildTemplate(name, tmpl), PythonIDE.this, pyVersion);
                    attachEditorCommands();
                    display.setCurrent(editorScreen.getForm());
                } else {
                    display.setCurrent(mainMenu);
                }
            }
        });
        display.setCurrent(f);
    }

    private String buildTemplate(String name, String tmpl) {
        String h = "# " + name + "\n# PY2ME v" + VERSION + " / Python " + pyVersion + "\n\n";
        if ("hello".equals(tmpl))
            return h + "print('Hello, World!')\nname = input('Your name: ')\nprint('Hi ' + name + '!')\n";
        if ("class".equals(tmpl))
            return h + "class MyClass:\n    def __init__(self, value):\n        self.value = value\n\n"
                + "    def show(self):\n        print('Value:', self.value)\n\nobj = MyClass(42)\nobj.show()\n";
        if ("file".equals(tmpl))
            return h + "# JSR-75 File I/O\nfile_write('output.txt', 'Hello from PY2ME')\ncontent = file_read('output.txt')\nprint(content)\nprint(file_list())\n";
        return h;
    }

    private void showFileOpen() {
        String[] files = fileManager.listPyFiles();
        if (files.length == 0) {
            Alert a = new Alert("No Files", "No .py files found.\nCreate one first.", null, AlertType.INFO);
            a.setTimeout(2500); display.setCurrent(a, mainMenu); return;
        }
        final List fl = new List("Open (" + files.length + " files)", List.IMPLICIT, files, null);
        final Command selCmd  = new Command("Open",   Command.OK,     1);
        final Command delCmd  = new Command("Delete", Command.SCREEN, 2);
        final Command infoCmd = new Command("Info",   Command.SCREEN, 3);
        final Command canCmd  = new Command("Cancel", Command.BACK,   4);
        fl.addCommand(selCmd); fl.addCommand(delCmd); fl.addCommand(infoCmd); fl.addCommand(canCmd);
        fl.setSelectCommand(selCmd);
        fl.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == canCmd) { display.setCurrent(mainMenu); return; }
                int idx = fl.getSelectedIndex();
                if (idx < 0) { display.setCurrent(mainMenu); return; }
                String fn = fl.getString(idx);
                if (c == selCmd || c == List.SELECT_COMMAND) {
                    String content = fileManager.readFile(fn);
                    editorScreen = new EditorScreen(fn, content, PythonIDE.this, pyVersion);
                    editorScreen.setCurrentFileName(fn);
                    attachEditorCommands();
                    display.setCurrent(editorScreen.getForm());
                } else if (c == delCmd) {
                    confirmDelete(fn, fl);
                } else if (c == infoCmd) {
                    showFileInfo(fn);
                }
            }
        });
        display.setCurrent(fl);
    }

    private void showFileInfo(String fn) {
        String content = fileManager.readFile(fn);
        int lines = 1;
        for (int i = 0; i < content.length(); i++) if (content.charAt(i) == '\n') lines++;
        Alert a = new Alert("File: " + fn,
            "Name : " + fn + "\nLines: " + lines + "\nChars: " + content.length() + " B"
            + "\nPath : " + fileManager.getBaseDir(), null, AlertType.INFO);
        a.setTimeout(Alert.FOREVER);
        final Command ok = new Command("OK", Command.OK, 1);
        a.addCommand(ok);
        a.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) { display.setCurrent(mainMenu); }
        });
        display.setCurrent(a);
    }

    private void confirmDelete(final String fn, final List returnTo) {
        final Alert c = new Alert("Delete " + fn + "?",
            "Permanently delete\n" + fn + "?", null, AlertType.CONFIRMATION);
        final Command yes = new Command("Delete", Command.OK,     1);
        final Command no  = new Command("Cancel", Command.CANCEL, 2);
        c.addCommand(yes); c.addCommand(no); c.setTimeout(Alert.FOREVER);
        c.setCommandListener(new CommandListener() {
            public void commandAction(Command cmd, Displayable d) {
                if (cmd == yes) {
                    Alert done = new Alert("Deleted", fileManager.deleteFile(fn), null, AlertType.INFO);
                    done.setTimeout(2000); display.setCurrent(done, mainMenu);
                } else { display.setCurrent(returnTo != null ? returnTo : mainMenu); }
            }
        });
        display.setCurrent(c);
    }

    private static final String[] SNIPPET_NAMES = {
        "-- Basics --","Hello World","Variables","For loop","While loop","If/elif/else",
        "-- Functions --","Simple function","Default args","Lambda","Recursive func",
        "-- Data Structures --","List comprehension","Dict iteration","Tuple unpack",
        "-- OOP --","Basic class","Inheritance",
        "-- Error Handling --","Try/except","Custom exception",
        "-- String Ops --","String methods","String format","Slice & index",
        "-- Math --","import math","Random (LCG)",
        "-- File I/O --","Write & read file","File listing","Append log",
        "-- Input --","input() loop",
        "-- Algorithms --","Bubble sort","Binary search","Prime sieve"
    };

    private static final String[] SNIPPET_CODE = {
        null,
        "print('Hello, World!')\n",
        "x = 10\ny = 3.14\nname = 'PY2ME'\nflag = True\nnothing = None\nprint(x, y, name, flag, nothing)\n",
        "for i in range(5):\n    print('i =', i)\n",
        "n = 5\nwhile n > 0:\n    print(n)\n    n -= 1\nprint('Done')\n",
        "x = 7\nif x > 10:\n    print('big')\nelif x > 4:\n    print('medium')\nelse:\n    print('small')\n",
        null,
        "def greet(name):\n    return 'Hello, ' + name + '!'\nprint(greet('PY2ME'))\n",
        "def power(base, exp=2):\n    return base ** exp\nprint(power(3))\nprint(power(2, 10))\n",
        "square = lambda x: x * x\nprint(square(5))\n",
        "def fib(n):\n    if n <= 1: return n\n    return fib(n-1) + fib(n-2)\nfor i in range(8):\n    print(fib(i))\n",
        null,
        "squares = [x*x for x in range(1, 11)]\nprint(squares)\nevens = [x for x in range(20) if x % 2 == 0]\nprint(evens)\n",
        "d = {'a': 1, 'b': 2}\nfor k, v in d.items():\n    print(k, '->', v)\n",
        "point = (10, 20)\nx, y = point\nprint('x =', x, 'y =', y)\n",
        null,
        "class Animal:\n    def __init__(self, name):\n        self.name = name\n    def speak(self):\n        print(self.name + ' speaks!')\ndog = Animal('Dog')\ndog.speak()\n",
        "class Vehicle:\n    def __init__(self, brand):\n        self.brand = brand\n    def info(self):\n        return 'Brand: ' + self.brand\nclass Car(Vehicle):\n    def __init__(self, brand, doors):\n        Vehicle.__init__(self, brand)\n        self.doors = doors\n    def info(self):\n        return Vehicle.info(self) + ', Doors: ' + str(self.doors)\nc = Car('Toyota', 4)\nprint(c.info())\n",
        null,
        "try:\n    x = int('bad')\nexcept Exception as e:\n    print('Caught:', str(e))\nfinally:\n    print('Done')\n",
        "class MyError(Exception):\n    def __init__(self, msg):\n        self.message = msg\ntry:\n    raise MyError('Something went wrong')\nexcept MyError as e:\n    print('MyError:', e.message)\n",
        null,
        "s = '  Hello PY2ME!  '\nprint(s.strip())\nprint(s.upper())\nprint(s.lower())\nprint(s.replace('PY2ME', 'J2ME'))\nprint(s.strip().split(' '))\n",
        "name = 'Alice'\nage = 30\nprint('Name: ' + name + ', Age: ' + str(age))\n",
        "s = 'Python'\nprint(s[0])\nprint(s[-1])\nprint(s[1:4])\nprint(s[::-1])\n",
        null,
        "import math\nprint('pi:', math.pi)\nprint('sqrt(2):', math.sqrt(2))\nprint('sin(pi/2):', math.sin(math.pi / 2))\nprint('log(100,10):', math.log(100, 10))\n",
        "seed = 12345\ndef lcg_rand():\n    global seed\n    seed = (seed * 1664525 + 1013904223) & 0x7FFFFFFF\n    return seed\nfor i in range(5):\n    print(lcg_rand() % 100)\n",
        null,
        "file_write('demo.txt', 'Hello from PY2ME v2.2!')\ndata = file_read('demo.txt')\nprint('Read:', data)\n",
        "files = file_list()\nprint('Files:', len(files))\nfor f in files:\n    print(' -', f)\nprint(storage_info())\n",
        "file_append('log.txt', 'Entry 1')\nfile_append('log.txt', 'Entry 2')\nprint(file_read('log.txt'))\n",
        null,
        "while True:\n    line = input('Enter (q=quit): ')\n    if line == 'q': break\n    print('You said:', line)\nprint('Bye!')\n",
        null,
        "def bubble_sort(arr):\n    n = len(arr)\n    for i in range(n):\n        for j in range(0, n-i-1):\n            if arr[j] > arr[j+1]:\n                arr[j], arr[j+1] = arr[j+1], arr[j]\n    return arr\ndata = [64, 34, 25, 12, 22, 11, 90]\nprint('Before:', data)\nbubble_sort(data)\nprint('After:', data)\n",
        "def binary_search(arr, target):\n    lo, hi = 0, len(arr) - 1\n    while lo <= hi:\n        mid = (lo + hi) // 2\n        if arr[mid] == target: return mid\n        elif arr[mid] < target: lo = mid + 1\n        else: hi = mid - 1\n    return -1\narr = [1, 3, 5, 7, 9, 11, 13]\nprint(binary_search(arr, 7))\nprint(binary_search(arr, 6))\n",
        "import math\ndef is_prime(n):\n    if n < 2: return False\n    for i in range(2, int(math.sqrt(n)) + 1):\n        if n % i == 0: return False\n    return True\nprimes = [x for x in range(2, 50) if is_prime(x)]\nprint('Primes:', primes)\n"
    };

    private void showSnippets() {
        final List sl = new List("Snippets", List.IMPLICIT, SNIPPET_NAMES, null);
        final Command loadCmd = new Command("Load", Command.OK,   1);
        final Command canCmd  = new Command("Back", Command.BACK, 2);
        sl.addCommand(loadCmd); sl.addCommand(canCmd);
        sl.setSelectCommand(loadCmd);
        sl.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == canCmd) { display.setCurrent(mainMenu); return; }
                int idx = sl.getSelectedIndex();
                if (idx < 0 || idx >= SNIPPET_CODE.length) return;
                String code = SNIPPET_CODE[idx];
                if (code == null) { display.setCurrent(sl); return; }
                if (editorScreen == null) {
                    editorScreen = new EditorScreen("snippet.py", code, PythonIDE.this, pyVersion);
                    attachEditorCommands();
                    display.setCurrent(editorScreen.getForm());
                } else {
                    editorScreen.setCode(editorScreen.getCode()
                        + "\n# --- Snippet: " + SNIPPET_NAMES[idx] + " ---\n" + code);
                    display.setCurrent(editorScreen.getForm());
                }
            }
        });
        display.setCurrent(sl);
    }

    private static final String[] EXAMPLE_NAMES = {
        "Hello World","Variables & Math","Fibonacci","Factorial (recursion)",
        "List operations","Dict & items()","String methods","Classes & OOP",
        "Exception handling","FizzBuzz","Bubble Sort","File I/O demo",
        "Guess the number","Simple calculator","Matrix multiply"
    };

    private static final String[] EXAMPLE_CODE = {
        "print('Hello, World!')\nprint('Welcome to PY2ME v2.2')\nprint('Vendor: DASH ANIMATION V2')\n",
        "x=10\ny=3\nprint('x+y=',x+y)\nprint('x*y=',x*y)\nprint('x/y=',x/y)\nprint('x**y=',x**y)\nimport math\nprint('sqrt(x)=',math.sqrt(x))\n",
        "def fibonacci(n):\n    a,b=0,1\n    r=[]\n    for i in range(n):\n        r.append(a)\n        a,b=b,a+b\n    return r\nprint('Fibonacci:',fibonacci(12))\n",
        "def factorial(n):\n    if n<=1: return 1\n    return n*factorial(n-1)\nfor i in range(1,11):\n    print(str(i)+'!='+str(factorial(i)))\n",
        "nums=[3,1,4,1,5,9,2,6]\nprint('Orig:',nums)\nprint('Max:',max(nums))\nprint('Sum:',sum(nums))\nnums.sort()\nprint('Sorted:',nums)\nprint('Squares:',[x*x for x in range(1,6)])\n",
        "person={'name':'Alice','age':30,'city':'Abidjan'}\nfor k,v in person.items():\n    print(k+':',str(v))\nperson['job']='Developer'\nprint('Updated:',person)\n",
        "s='  Hello PY2ME v2.2!  '\nprint(s.strip())\nprint(s.strip().upper())\nprint(s.strip().lower())\nprint(s.replace('PY2ME','J2ME'))\n",
        "class Animal:\n    def __init__(self,name,sound):\n        self.name=name\n        self.sound=sound\n    def speak(self):\n        print(self.name+' says '+self.sound)\ndog=Animal('Dog','Woof!')\ncat=Animal('Cat','Meow!')\ndog.speak()\ncat.speak()\n",
        "def safe_div(a,b):\n    try:\n        return a/b\n    except Exception as e:\n        return 'Error: '+str(e)\n    finally:\n        print('attempted')\nprint(safe_div(10,2))\nprint(safe_div(10,0))\n",
        "for i in range(1,31):\n    if i%15==0: print('FizzBuzz')\n    elif i%3==0: print('Fizz')\n    elif i%5==0: print('Buzz')\n    else: print(i)\n",
        "def bubble_sort(arr):\n    n=len(arr)\n    for i in range(n):\n        for j in range(0,n-i-1):\n            if arr[j]>arr[j+1]:\n                arr[j],arr[j+1]=arr[j+1],arr[j]\ndata=[64,34,25,12,22,11,90]\nprint('Before:',data)\nbubble_sort(data)\nprint('After: ',data)\n",
        "if file_exists('demo.py'):\n    content=file_read('demo.py')\n    print('Read:',content)\nelse:\n    print(file_write('demo.py','print(\"Saved!\")'))\n    print('Files:',file_list())\n    print(storage_info())\n",
        "seed=42\ndef rand100():\n    global seed\n    seed=(seed*1664525+1013904223)&0x7FFFFFFF\n    return (seed%100)+1\nsecret=rand100()\nprint('Guess 1-100!')\nguess=int(input('Your guess: '))\nif guess==secret: print('Correct!')\nelif guess<secret: print('Too low! It was',secret)\nelse: print('Too high! It was',secret)\n",
        "a=float(input('First number: '))\nop=input('Operator (+,-,*,/): ')\nb=float(input('Second number: '))\nif op=='+':\n    print('Result:',a+b)\nelif op=='-':\n    print('Result:',a-b)\nelif op=='*':\n    print('Result:',a*b)\nelif op=='/':\n    if b!=0: print('Result:',a/b)\n    else: print('Division by zero!')\n",
        "def mat_mul(A,B):\n    n=len(A)\n    C=[[0,0],[0,0]]\n    for i in range(n):\n        for j in range(n):\n            for k in range(n):\n                C[i][j]+=A[i][k]*B[k][j]\n    return C\nA=[[1,2],[3,4]]\nB=[[5,6],[7,8]]\nprint('AxB=')\nfor row in mat_mul(A,B):\n    print(row)\n"
    };

    private void showExamples() {
        final List el = new List("Examples (" + EXAMPLE_NAMES.length + ")", List.IMPLICIT, EXAMPLE_NAMES, null);
        final Command loadCmd = new Command("Load",   Command.OK,   1);
        final Command canCmd  = new Command("Cancel", Command.BACK, 2);
        el.addCommand(loadCmd); el.addCommand(canCmd);
        el.setSelectCommand(loadCmd);
        el.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == canCmd) { display.setCurrent(mainMenu); return; }
                int idx = el.getSelectedIndex();
                if (idx < 0 || idx >= EXAMPLE_NAMES.length) return;
                String name = EXAMPLE_NAMES[idx].toLowerCase().replace(' ', '_') + ".py";
                editorScreen = new EditorScreen(name, EXAMPLE_CODE[idx], PythonIDE.this, pyVersion);
                attachEditorCommands();
                display.setCurrent(editorScreen.getForm());
            }
        });
        display.setCurrent(el);
    }

    private void runCode(final String code, final String scriptName) {
        outputBuffer = new StringBuffer();
        outputForm   = new Form("Output: " + (scriptName != null ? scriptName : "script"));
        outputItem   = new StringItem("", "Running...\n");
        outputItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        final StringItem statsItem = new StringItem("Stats:", "...");
        statsItem.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        outputForm.append(outputItem);
        outputForm.append(statsItem);

        final Command stopCmd    = new Command("Stop",     Command.STOP,   1);
        final Command backBtn    = new Command("Back",     Command.BACK,   2);
        final Command clearBtn   = new Command("Clear",    Command.SCREEN, 3);
        final Command debugBtn   = new Command("Debug",    Command.SCREEN, 4);
        final Command saveLogBtn = new Command("Save Log", Command.SCREEN, 5);
        outputForm.addCommand(stopCmd); outputForm.addCommand(backBtn);
        outputForm.addCommand(clearBtn); outputForm.addCommand(debugBtn);
        outputForm.addCommand(saveLogBtn);
        outputForm.setCommandListener(new CommandListener() {
           public void commandAction(Command c, Displayable d) {
                if (c == stopCmd && interpreter != null) {
                    interpreter.stop(); appendOutput("\n[Stopped by user]");
                } else if (c == backBtn) {
                    display.setCurrent(editorScreen != null ? (Displayable)editorScreen.getForm() : (Displayable)mainMenu);
                } else if (c == clearBtn) {
                    outputBuffer = new StringBuffer();
                    if (outputItem != null) outputItem.setText("");
                } else if (c == debugBtn) {
                    showDebugOverlay();
                } else if (c == saveLogBtn && outputBuffer != null) {
                    // J2ME CLDC 1.1 safe string manipulation
                    String namePart = "run";
                    if (scriptName != null) {
                        if (scriptName.endsWith(".py")) {
                            namePart = scriptName.substring(0, scriptName.length() - 3);
                        } else {
                            namePart = scriptName;
                        }
                    }
                    String logName = "log_" + namePart + ".txt";
                    showAlert("Log", fileManager.appendToFile(logName, outputBuffer.toString()), AlertType.INFO);
                }
            }
        });

        display.setCurrent(outputForm);
        runStartTime = System.currentTimeMillis();

        final StringItem statsFinal = statsItem;
        interpreter = new PythonInterpreter(
            new PythonInterpreter.OutputListener() {
                public void onOutput(String line) { appendOutput(line); }
                public void onError(String line) {
                    appendOutput("[ERROR] " + line);
                    if (line.indexOf("line") >= 0 || line.indexOf("Line") >= 0)
                        appendOutput("  ^ Use LineNums in editor to locate");
                }
                public String onInput(String prompt) { return requestInput(prompt); }
                public void   onDebug(String dump)   { lastDebugDump = dump; }
            },
            fileManager
        );
        interpreter.setDebugMode(debugMode);

        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    interpreter.execute(code);
                    final long elapsed = System.currentTimeMillis() - runStartTime;
                    final long heapFree = Runtime.getRuntime().freeMemory() / 1024;
                    Display.getDisplay(PythonIDE.this).callSerially(new Runnable() {
                        public void run() { statsFinal.setText("Time: " + elapsed + "ms | Heap: " + heapFree + "KB free"); }
                    });
                    appendOutput("\n[Done in " + elapsed + " ms | Heap: " + heapFree + " KB]");
                    pushHistory(scriptName != null ? scriptName : "script", outputBuffer.toString());
                } catch (Exception e) {
                    appendOutput("\n[Fatal: " + e.getMessage() + "]");
                }
            }
        });
        t.start();
    }

    private synchronized void appendOutput(final String text) {
        Display.getDisplay(this).callSerially(new Runnable() {
            public void run() {
                if (outputBuffer == null) return;
                outputBuffer.append(text).append('\n');
                if (outputBuffer.length() > 4000)
                    outputBuffer.delete(0, outputBuffer.length() - 4000);
                if (outputItem != null) outputItem.setText(outputBuffer.toString());
            }
        });
    }

    private synchronized void pushHistory(String name, String output) {
        if (runHistory.size() >= MAX_HISTORY) { runHistory.removeElementAt(0); runHistNames.removeElementAt(0); }
        runHistory.addElement(output); runHistNames.addElement(name);
    }

    private void showOutputHistory() {
        if (runHistory.size() == 0) {
            Alert a = new Alert("History","No runs yet.\nRun a script first.", null, AlertType.INFO);
            a.setTimeout(2000); display.setCurrent(a, mainMenu); return;
        }
        String[] names = new String[runHistory.size()];
        for (int i = 0; i < runHistNames.size(); i++)
            names[i] = "#" + (i+1) + " " + (String)runHistNames.elementAt(i);
        final List hl = new List("Output History", List.IMPLICIT, names, null);
        final Command viewCmd = new Command("View", Command.OK,   1);
        final Command canCmd  = new Command("Back", Command.BACK, 2);
        hl.addCommand(viewCmd); hl.addCommand(canCmd);
        hl.setSelectCommand(viewCmd);
        hl.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == canCmd) { display.setCurrent(mainMenu); return; }
                int idx = hl.getSelectedIndex();
                if (idx < 0) return;
                String out = (String) runHistory.elementAt(idx);
                Form hf = new Form("History #" + (idx+1));
                StringItem si = new StringItem("", out.length() > 3000 ? out.substring(out.length()-3000) : out);
                si.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
                hf.append(si);
                final Command bk = new Command("Back", Command.BACK, 1);
                hf.addCommand(bk);
                hf.setCommandListener(new CommandListener() {
                    public void commandAction(Command c2, Displayable d2) { display.setCurrent(mainMenu); }
                });
                display.setCurrent(hf);
            }
        });
        display.setCurrent(hl);
    }

    private void showStorageManager() {
        Form f = new Form("Storage Manager");
        StringItem si = new StringItem("Storage Info:\n", fileManager.getStorageInfo());
        si.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        f.append(si);
        String[] files = fileManager.listPyFiles();
        StringBuffer sb = new StringBuffer("Files in Python/:\n");
        if (files.length == 0) { sb.append("  (none)\n"); }
        else {
            for (int i = 0; i < files.length; i++) {
                String content = fileManager.readFile(files[i]);
                sb.append("  ").append(i+1).append(". ").append(files[i])
                  .append(" (").append(content.length()).append("B)\n");
            }
        }
        StringItem fl = new StringItem("", sb.toString());
        fl.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        f.append(fl);
        final Command openCmd    = new Command("Open File", Command.SCREEN, 1);
        final Command refreshCmd = new Command("Refresh",   Command.SCREEN, 2);
        final Command backCmd2   = new Command("Back",      Command.BACK,   3);
        f.addCommand(openCmd); f.addCommand(refreshCmd); f.addCommand(backCmd2);
        f.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if      (c == backCmd2)   display.setCurrent(mainMenu);
                else if (c == openCmd)    showFileOpen();
                else if (c == refreshCmd) showStorageManager();
            }
        });
        display.setCurrent(f);
    }

    private void showSubRuntime() {
        final List rl = new List("Sub-Runtime", List.IMPLICIT);
        rl.append("[ Clear Global Scope ]",    null);
        rl.append("[ Restart Interpreter ]",   null);
        rl.append("[ GC Hint ]",               null);
        rl.append("[ Debug Mode: " + (debugMode ? "ON " : "OFF") + " ]", null);
        rl.append("[ Runtime Info ]",           null);
        rl.append("[ View Last Debug Dump ]",   null);
        rl.append("[ Back ]",                   null);
        final Command selCmd = new Command("Select", Command.OK,   1);
        final Command bakCmd = new Command("Back",   Command.BACK, 2);
        rl.addCommand(selCmd); rl.addCommand(bakCmd);
        rl.setSelectCommand(selCmd);
        rl.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == bakCmd || rl.getSelectedIndex() == 6) { display.setCurrent(mainMenu); return; }
                int idx = rl.getSelectedIndex();
                switch(idx) {
                    case 0:
                        if (interpreter != null) interpreter.clearScope();
                        showAlert("Runtime", "Global scope cleared.", AlertType.INFO); break;
                    case 1:
                        interpreter = null;
                        showAlert("Runtime", "Interpreter reset.\nNext run starts fresh.", AlertType.INFO); break;
                    case 2:
                        Runtime.getRuntime().gc();
                        long free  = Runtime.getRuntime().freeMemory()  / 1024;
                        long total = Runtime.getRuntime().totalMemory()  / 1024;
                        showAlert("GC Done", "Free : " + free + " KB\nTotal: " + total + " KB", AlertType.INFO); break;
                    case 3:
                        debugMode = !debugMode;
                        if (interpreter != null) interpreter.setDebugMode(debugMode);
                        showAlert("Debug", "Debug mode: " + (debugMode ? "ON" : "OFF"), AlertType.INFO); break;
                    case 4:
                        showAlertForever("Runtime Info",
                            "MIDP 2.0 / CLDC 1.1\n"
                            + "PY2ME sub-runtime v" + VERSION + "\n"
                            + "Heap free : " + (Runtime.getRuntime().freeMemory()/1024) + " KB\n"
                            + "Heap total: " + (Runtime.getRuntime().totalMemory()/1024) + " KB\n"
                            + "Debug mode: " + (debugMode ? "ON" : "OFF") + "\n"
                            + "JSR-75    : " + (fileManager.isAvailable() ? "Available" : "N/A") + "\n"
                            + "History   : " + runHistory.size() + " entries"); break;
                    case 5:
                        if (lastDebugDump.length() == 0)
                            showAlert("Debug", "No dump yet.\nEnable debug, run a script.", AlertType.INFO);
                        else
                            showAlertForever("Debug Dump", lastDebugDump); break;
                }
            }
        });
        display.setCurrent(rl);
    }

    private void showDebugOverlay() {
        String dump = (interpreter != null) ? interpreter.getDebugDump() : "(no interpreter)";
        lastDebugDump = dump;
        Form df = new Form("Debug Info");
        StringItem di = new StringItem("", dump);
        di.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        df.append(di);
        final Command closeCmd = new Command("Close", Command.BACK, 1);
        df.addCommand(closeCmd);
        df.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                display.setCurrent(outputForm != null ? (Displayable)outputForm : (Displayable)mainMenu);
            }
        });
        display.setCurrent(df);
    }

    private void showSettings() {
        final Form sf = new Form("Settings  v" + VERSION);
        final ChoiceGroup pyGrp = new ChoiceGroup("Python Version:",
            ChoiceGroup.EXCLUSIVE, new String[]{"Python 3","Python 2"}, null);
        pyGrp.setSelectedIndex(pyVersion.equals("2") ? 1 : 0, true); sf.append(pyGrp);
        final ChoiceGroup themeGrp = new ChoiceGroup("Theme:",
            ChoiceGroup.EXCLUSIVE, THEME_NAMES, null);
        themeGrp.setSelectedIndex(theme, true); sf.append(themeGrp);
        final ChoiceGroup fontGrp = new ChoiceGroup("Font Size:",
            ChoiceGroup.EXCLUSIVE, new String[]{"Small","Medium","Large"}, null);
        fontGrp.setSelectedIndex(fontSize, true); sf.append(fontGrp);
        final ChoiceGroup tabGrp = new ChoiceGroup("Tab Size:",
            ChoiceGroup.EXCLUSIVE, new String[]{"2","4","8"}, null);
        tabGrp.setSelectedIndex(tabSize == 2 ? 0 : tabSize == 8 ? 2 : 1, true); sf.append(tabGrp);
        final ChoiceGroup indGrp = new ChoiceGroup("Auto-Indent:",
            ChoiceGroup.EXCLUSIVE, new String[]{"Off","On"}, null);
        indGrp.setSelectedIndex(autoIndent ? 1 : 0, true); sf.append(indGrp);
        final ChoiceGroup wrapGrp = new ChoiceGroup("Word Wrap:",
            ChoiceGroup.EXCLUSIVE, new String[]{"Off","On"}, null);
        wrapGrp.setSelectedIndex(wordWrap ? 1 : 0, true); sf.append(wrapGrp);
        final ChoiceGroup lineGrp = new ChoiceGroup("Line Numbers:",
            ChoiceGroup.EXCLUSIVE, new String[]{"Off","On"}, null);
        lineGrp.setSelectedIndex(showLineNums ? 1 : 0, true); sf.append(lineGrp);
        final TextField devNF  = new TextField("Dev Name (splash):",   devName,    30, TextField.ANY);
        final TextField pathF  = new TextField("Custom Storage Path:", customPath, 80, TextField.ANY);
        sf.append(devNF); sf.append(pathF);
        final Command saveSet = new Command("Save", Command.OK,   1);
        final Command canSet  = new Command("Back", Command.BACK, 2);
        sf.addCommand(saveSet); sf.addCommand(canSet);
        sf.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == saveSet) {
                    pyVersion    = (pyGrp.getSelectedIndex() == 0) ? "3" : "2";
                    theme        = themeGrp.getSelectedIndex();
                    fontSize     = fontGrp.getSelectedIndex();
                    int ti       = tabGrp.getSelectedIndex();
                    tabSize      = (ti == 0) ? 2 : (ti == 2) ? 8 : 4;
                    autoIndent   = (indGrp.getSelectedIndex() == 1);
                    wordWrap     = (wrapGrp.getSelectedIndex() == 1);
                    showLineNums = (lineGrp.getSelectedIndex() == 1);
                    devName      = devNF.getString().trim();
                    customPath   = pathF.getString().trim();
                    if (customPath.length() > 0) fileManager.setCustomPath(customPath);
                    saveSettings();
                    showAlert("Settings",
                        "Saved!\nTheme: " + THEME_NAMES[theme]
                        + "\nPython " + pyVersion
                        + "\nTab: " + tabSize
                        + "\nRestart app for theme.", AlertType.INFO);
                }
                display.setCurrent(mainMenu);
            }
        });
        display.setCurrent(sf);
    }

    private void showAbout() {
        String txt =
            "PY2ME  v" + VERSION + "\n"
            + "Python for J2ME Phones\n\n"
            + "Vendor  : " + VENDOR + "\n"
            + "YouTube : " + YT_URL + "\n"
            + "GitHub  : " + GH_URL + "\n\n"
            + "Platform : MIDP 2.0 / CLDC 1.1\n"
            + "Runtime  : Java sub-interpreter\n\n"
            + "-- v2.2 Features --\n"
            + "Theme engine (4 palettes)\n"
            + "Debug console + var watch\n"
            + "Output history (10 runs)\n"
            + "Snippet library (30+ blocks)\n"
            + "Storage manager UI\n"
            + "Sub-runtime menu\n"
            + "Runtime stats banner\n"
            + "Undo/Redo (10 levels)\n"
            + "Goto line, Duplicate line\n"
            + "Indent+/Indent- with tab size\n"
            + "Run+Save combined action\n"
            + "Find count, Error line hints\n\n"
            + "-- Runtime Support --\n"
            + "int/float/str/bool/None\n"
            + "list/dict/tuple/set\n"
            + "if/elif/else/for/while\n"
            + "def/recursion/lambda\n"
            + "class/OOP/inheritance\n"
            + "try/except/finally\n"
            + "import math, input()\n"
            + "40+ builtins, JSR-75 I/O\n\n"
            + (devName.length() > 0 ? "Dev : " + devName + "\n" : "")
            + "JSR-75: " + (fileManager.isAvailable() ? fileManager.getBaseDir() : "N/A") + "\n"
            + "Heap  : " + (Runtime.getRuntime().freeMemory()/1024) + " KB free";

        Form af = new Form("About PY2ME v" + VERSION);
        StringItem si = new StringItem("", txt);
        si.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        af.append(si);
        final Command ok = new Command("OK", Command.OK, 1);
        af.addCommand(ok);
        af.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) { display.setCurrent(mainMenu); }
        });
        display.setCurrent(af);
    }

    private String requestInput(final String prompt) {
        inputResult = null; inputReady = false;
        Display.getDisplay(this).callSerially(new Runnable() {
            public void run() { showInputDialog(prompt); }
        });
        int waited = 0;
        while (!inputReady && waited < 120000) {
            try { Thread.sleep(100); } catch (InterruptedException e) {}
            waited += 100;
        }
        return (inputResult != null) ? inputResult : "";
    }

    private void showInputDialog(String prompt) {
        final Form inf = new Form("Input");
        if (prompt.length() > 0) inf.append(new StringItem("", prompt));
        final TextField tf = new TextField("", "", 200, TextField.ANY);
        inf.append(tf);
        final Command ok = new Command("OK", Command.OK, 1);
        inf.addCommand(ok);
        inf.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                inputResult = tf.getString(); inputReady = true;
                if (outputForm != null) display.setCurrent(outputForm);
            }
        });
        display.setCurrent(inf);
    }

    private void saveCurrentFile() {
        if (editorScreen == null) return;
        String fn = editorScreen.getCurrentFileName();
        if (fn == null) { promptSaveAs(); return; }
        showAlert("Save", fileManager.writeFile(fn, editorScreen.getCode()), AlertType.INFO);
    }

    private void promptSaveAs() {
        final Form sf2 = new Form("Save As");
        final TextField nf = new TextField("Filename:", "script.py", 40, TextField.ANY);
        sf2.append(nf);
        final Command s2 = new Command("Save",   Command.OK,   1);
        final Command c2 = new Command("Cancel", Command.BACK, 2);
        sf2.addCommand(s2); sf2.addCommand(c2);
        sf2.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == s2) {
                    String name = nf.getString().trim();
                    if (!name.endsWith(".py")) name += ".py";
                    editorScreen.setCurrentFileName(name);
                    showAlert("Saved", fileManager.writeFile(name, editorScreen.getCode()), AlertType.INFO);
                }
                display.setCurrent(editorScreen.getForm());
            }
        });
        display.setCurrent(sf2);
    }

    private void runAndSave() {
        if (editorScreen == null) return;
        String fn = editorScreen.getCurrentFileName();
        if (fn != null) fileManager.writeFile(fn, editorScreen.getCode());
        runCode(editorScreen.getCode(), fn);
    }

    private void attachEditorCommands() {
        Form form = editorScreen.getForm();
        form.addCommand(runCmd); form.addCommand(saveCmd);
        form.addCommand(runSaveCmd); form.addCommand(debugCmd);
        form.addCommand(snippetsCmd); form.addCommand(backCmd);
        form.setCommandListener(this);
    }

    public void commandAction(Command cmd, Displayable d) {
        if      (cmd == runCmd)     { if (editorScreen != null) runCode(editorScreen.getCode(), editorScreen.getCurrentFileName()); }
        else if (cmd == saveCmd)    { saveCurrentFile(); }
        else if (cmd == runSaveCmd) { runAndSave(); }
        else if (cmd == debugCmd)   { debugMode = !debugMode; if (interpreter != null) interpreter.setDebugMode(debugMode); showAlert("Debug","Debug mode: " + (debugMode?"ON":"OFF"),AlertType.INFO); }
        else if (cmd == snippetsCmd){ showSnippets(); }
        else if (cmd == backCmd)    { display.setCurrent(mainMenu); }
        else if (cmd == exitCmd)    { notifyDestroyed(); }
    }

    private void saveSettings() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS_STORE, true);
            String data = pyVersion+"|"+devName+"|"+(showLineNums?"1":"0")+"|"+customPath
                +"|"+theme+"|"+fontSize+"|"+tabSize
                +"|"+(autoIndent?"1":"0")+"|"+(wordWrap?"1":"0")+"|"+(debugMode?"1":"0");
            byte[] bytes = data.getBytes("UTF-8");
            if (rs.getNumRecords() == 0) rs.addRecord(bytes, 0, bytes.length);
            else rs.setRecord(1, bytes, 0, bytes.length);
        } catch (Exception e) {
        } finally { if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) {} }
    }

    private void loadSettings() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS_STORE, false);
            if (rs.getNumRecords() > 0) {
                String data = new String(rs.getRecord(1), "UTF-8");
                String[] p = splitPipe(data);
                if (p.length > 0) pyVersion    = p[0];
                if (p.length > 1) devName      = p[1];
                if (p.length > 2) showLineNums = "1".equals(p[2]);
                if (p.length > 3) customPath   = p[3];
                if (p.length > 4) try { theme    = Integer.parseInt(p[4]); } catch(Exception e){}
                if (p.length > 5) try { fontSize = Integer.parseInt(p[5]); } catch(Exception e){}
                if (p.length > 6) try { tabSize  = Integer.parseInt(p[6]); } catch(Exception e){}
                if (p.length > 7) autoIndent    = "1".equals(p[7]);
                if (p.length > 8) wordWrap      = "1".equals(p[8]);
                if (p.length > 9) debugMode     = "1".equals(p[9]);
            }
        } catch (Exception e) {
        } finally { if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) {} }
    }

    private String[] splitPipe(String s) {
        java.util.Vector v = new java.util.Vector();
        int start = 0;
        for (int i = 0; i <= s.length(); i++) {
            if (i == s.length() || s.charAt(i) == '|') {
                v.addElement(s.substring(start, i)); start = i+1;
            }
        }
        String[] arr = new String[v.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = (String)v.elementAt(i);
        return arr;
    }

    private void showAlert(String title, String text, AlertType type) {
        Alert a = new Alert(title, text, null, type); a.setTimeout(3000);
        Displayable back = (editorScreen != null) ? (Displayable)editorScreen.getForm() : (Displayable)mainMenu;
        display.setCurrent(a, back);
    }
    private void showAlertForever(String title, String text) {
        Alert a = new Alert(title, text, null, AlertType.INFO); a.setTimeout(Alert.FOREVER);
        final Command ok = new Command("OK", Command.OK, 1); a.addCommand(ok);
        a.setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) { display.setCurrent(mainMenu); }
        });
        display.setCurrent(a);
    }
    private void runCurrentEditor() {
        if (editorScreen == null) { showAlert("No Script","Open or create a script first.",AlertType.INFO); return; }
        runCode(editorScreen.getCode(), editorScreen.getCurrentFileName());
    }

    public void saveCurrentFilePublic() { saveCurrentFile(); }
    public void runFromEditor() { if (editorScreen != null) runCode(editorScreen.getCode(), editorScreen.getCurrentFileName()); }

    public Display     getDisplay()     { return display; }
    public FileManager getFileManager() { return fileManager; }
    public String      getPyVersion()   { return pyVersion; }
    public int         getTheme()       { return theme; }
    public int         getFontSize()    { return fontSize; }
    public int         getTabSize()     { return tabSize; }
    public boolean     getAutoIndent()  { return autoIndent; }
}
