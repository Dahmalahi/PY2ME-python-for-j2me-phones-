import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

/**
 * PY2ME Python interpreter (v3).
 *
 *   source -> PyLexer -> PyParser -> PyNode tree -> evaluated here.
 *
 * Supports a practical Python 3 subset: ints/floats/str/bool/None, list, tuple,
 * dict, set, functions (defaults, *args, **kwargs, closures, lambda), classes
 * with inheritance and super(), exceptions, comprehensions, f-strings,
 * slicing, with-blocks and the math / random / time modules. Integers are 64
 * bit (overflow raises OverflowError). Generators (yield) are not supported.
 *
 * CLDC 1.1 compatible: no generics, no StringBuilder, no String.format.
 */
public class PythonInterpreter {

    // ======================================================================
    // Public interfaces
    // ======================================================================

    /** Text I/O of a running script. */
    public interface OutputListener {
        void onOutput(String line);
        void onError(String line);
        String onInput(String prompt);
    }

    /** Drawing surface used by the gfx_* functions (Game Mode). */
    public interface GfxHost {
        void clear(int color);
        void setColor(int color);
        void fillRect(int x, int y, int w, int h);
        void drawRect(int x, int y, int w, int h);
        void fillArc(int x, int y, int w, int h, int start, int arc);
        void drawArc(int x, int y, int w, int h, int start, int arc);
        void drawLine(int x1, int y1, int x2, int y2);
        void drawString(String s, int x, int y);
        void drawPixel(int x, int y, int color);
        void setClip(int x, int y, int w, int h);
        void resetClip();
        void present();
        int width();
        int height();
        int keyStates();
        boolean keyDown(int code);
        int pointerX();
        int pointerY();
        boolean pointerDown();
        int loadImage(String path);
        void drawImage(int id, int x, int y);
        int stringWidth(String s);
        int fontHeight();
        int imageWidth(int id);
        int imageHeight(int id);
        // [3.1.1] 3D triangles, off-screen images (PyS60 graphics.Image), drawing target
        void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3);
        int newImage(int w, int h);          // mutable image, filled black; -1 when out of memory
        int copyImage(int id);               // mutable copy of an image
        void freeImage(int id);
        void setTarget(int id);              // -1 = the screen
        int iconImage(int icon, int size, int color);   // image id of a built-in icon, tinted with color; -1 on error
        javax.microedition.lcdui.Graphics graphics();    // [3.1.2] current drawing target (for M3G)
        int[] imageRGB(int id);                          // [3.1.2] pixels (0xAARRGGBB) of an image, or null
        void drawRGB(int[] argb, int x, int y, int w, int h);   // [3.1.2] draw a pixel buffer with alpha
    }

    /**
     * File access used by file_read() & co., open(), os, images, sound and module loading.
     * Relative names live in the storage folder; absolute names ("file:///e:/x", "e:/x")
     * reach any memory. readFile returns null when unreadable.
     */
    public interface FileManager {
        String readFile(String name);
        String writeFile(String name, String content);
        String appendToFile(String name, String content);
        String deleteFile(String name);
        boolean fileExists(String name);
        String[] listPyFiles();
        String getBaseDir();
        String getStorageInfo();
        // byte / folder level
        byte[] readBytes(String name);
        String writeBytes(String name, byte[] data);
        String[] listDir(String path);
        boolean isDir(String path);
        long fileSize(String path);
        String makeDir(String path);
        String rename(String from, String to);
        String[] listRoots();
        String setBaseDir(String url);
        String resolveUrl(String name);
        byte[] readRange(String name, long offset, int count);
        String appendBytes(String name, byte[] data);
    }

    /** Audio output used by the snd_* functions and pygame.mixer (JSR-135). */
    public interface SoundHost {
        int load(String path);                 // -1 on failure (see lastError)
        boolean play(int id, int loops);       // loops: 0 once, -1 forever
        void stop(int id);
        void pause(int id);
        void resume(int id);
        void setVolume(int id, int level);     // 0..100
        boolean isPlaying(int id);
        void free(int id);
        void stopAll();
        String lastError();
        String[] formats();                    // content types the phone can play
    }

    // ======================================================================
    // Shared helpers
    // ======================================================================

    static final Object NONE = PyNone.NONE;
    static final int F_NORMAL = 0, F_BREAK = 1, F_CONTINUE = 2, F_RETURN = 3;
    private static final int MAX_DEPTH = 100;

    private static final Long[] SMALL = new Long[1280];
    static {
        for (int i = 0; i < SMALL.length; i++) SMALL[i] = new Long(i - 256);
    }

    static Long mkInt(long v) {
        if (v >= -256 && v < 1024) return SMALL[(int) (v + 256)];
        return new Long(v);
    }

    static Boolean mkBool(boolean b) { return b ? Boolean.TRUE : Boolean.FALSE; }

    // ---- [3.1.2] big integers: Long while it fits in 64 bits, BigInt beyond ----

    /** Back to Long when the value fits. */
    static Object norm(BigInt b) { return b.fitsLong() ? (Object) mkInt(b.toLong()) : (Object) b; }

    static BigInt big(Object o) {
        if (o instanceof BigInt) return (BigInt) o;
        return BigInt.fromLong(asLong(o));
    }

    static boolean isIntLike(Object o) { return o instanceof Long || o instanceof Boolean || o instanceof BigInt; }

    static long asLong(Object o) {
        if (o instanceof Long) return ((Long) o).longValue();
        if (o instanceof Boolean) return ((Boolean) o).booleanValue() ? 1 : 0;
        if (o instanceof BigInt) throw new RuntimeException("OverflowError: Python int too large to use here (64-bit limit)");
        throw new RuntimeException("TypeError: expected an integer, got '" + typeName(o) + "'");
    }

    static String typeName(Object o) {
        if (o instanceof PyGen) return "generator";
        if (o instanceof Long || o instanceof BigInt) return "int";
        if (o instanceof Double) return "float";
        if (o instanceof Boolean) return "bool";
        if (o instanceof String) return "str";
        if (o instanceof PyList) return "list";
        if (o instanceof PyTuple) return "tuple";
        if (o instanceof PyDict) return "dict";
        if (o instanceof PySet) return "set";
        if (o == PyNone.NONE) return "NoneType";
        if (o instanceof PyObject) return ((PyObject) o).cls.name;
        if (o instanceof PyClass) return "type";
        if (o instanceof PyModule) return "module";
        if (o instanceof PyRange) return "range";
        if (o instanceof PyFunc || o instanceof PyBuiltin || o instanceof PyBound
                || o instanceof PyBoundBuiltin) return "function";
        return "object";
    }

    static Object[] toArr(Vector v) {
        Object[] a = new Object[v.size()];
        v.copyInto(a);
        return a;
    }

    // ======================================================================
    // State
    // ======================================================================

    final OutputListener out;
    final GfxHost gfx;
    final FileManager files;
    private SoundHost sound;
    private boolean lastWasPackage = false;     // set by findUserSource
    final Hashtable builtins = new Hashtable();
    final Hashtable modules = new Hashtable();
    private Hashtable bundle;        // [3.1.1] modules of a .p2c package: "pkg/mod.py" -> source

    /** [3.1.1] Modules of a loaded .p2c package; they win over files on storage. */
    public void setBundle(Hashtable b) { bundle = b; }
    final PyBuiltins lib;

    volatile boolean running = false;
    private PyScope globals;
    private int curLine = 0;
    int depth = 0;
    private Object retVal = null;
    private final StringBuffer printBuf = new StringBuffer();
    private final Vector excStack = new Vector();

    public PythonInterpreter(OutputListener out, GfxHost gfx, FileManager files) {
        this.out = out;
        this.gfx = gfx;
        this.files = files;
        this.lib = new PyBuiltins(this);
        initExceptions();
        lib.register();
        lib.registerConstants();
    }

    public void stop() { running = false; }

    boolean isRunning() { return running; }

    int line() { return curLine; }

    // ======================================================================
    // Entry point
    // ======================================================================

    public void execute(String source) {
        running = true;
        depth = 0;
        retVal = null;
        excStack.removeAllElements();
        printBuf.setLength(0);
        globals = new PyScope(null, null);
        globals.vars.put("__name__", "__main__");
        try {
            PyNode[] prog = PyParser.parse(source);
            execBlock(prog, globals);
        } catch (PySyntaxError e) {
            flushPrint();
            out.onError("SyntaxError: " + e.getMessage() + " (line " + e.line + ")");
        } catch (PyStop s) {
            flushPrint();                    // user pressed Stop: keep what was printed so far
        } catch (RuntimeException e) {
            flushPrint();
            PyError pe = toPyError(e);
            if (!pe.exc.cls.name.equals("SystemExit")) {          // sys.exit() ends the script quietly
                String text = pe.getMessage();
                String type = pe.exc.cls.name;
                out.onError("Line " + pe.line + ": " + type + (text != null && text.length() > 0 ? ": " + text : ""));
            }
        } catch (VirtualMachineError e) {
            flushPrint();
            if (e instanceof OutOfMemoryError) out.onError("Line " + curLine + ": MemoryError");
            else out.onError("Line " + curLine + ": RuntimeError: maximum recursion depth exceeded");
        } finally {
            flushPrint();
            running = false;
            abortGenerators();
        }
    }

    // ======================================================================
    // Output
    // ======================================================================

    void emit(String text) {
        int start = 0;
        int n = text.length();
        for (int i = 0; i < n; i++) {
            if (text.charAt(i) == '\n') {
                printBuf.append(text.substring(start, i));
                out.onOutput(printBuf.toString());
                printBuf.setLength(0);
                start = i + 1;
            }
        }
        if (start < n) printBuf.append(text.substring(start));
    }

    void flushPrint() {
        if (printBuf.length() > 0) {
            out.onOutput(printBuf.toString());
            printBuf.setLength(0);
        }
    }

    // ======================================================================
    // Exceptions
    // ======================================================================

    private PyClass newExc(String name, PyClass base) {
        PyClass c = new PyClass(name, base == null ? new PyClass[0] : new PyClass[] { base }, true);
        builtins.put(name, c);
        return c;
    }

    private void initExceptions() {
        builtins.put("object", new PyClass("object", new PyClass[0], false));
        PyClass base = newExc("BaseException", null);
        PyClass ex = newExc("Exception", base);
        PyClass arith = newExc("ArithmeticError", ex);
        newExc("ZeroDivisionError", arith);
        newExc("OverflowError", arith);
        PyClass lookup = newExc("LookupError", ex);
        newExc("IndexError", lookup);
        newExc("KeyError", lookup);
        newExc("ValueError", ex);
        newExc("TypeError", ex);
        newExc("AttributeError", ex);
        newExc("NameError", ex);
        PyClass rt = newExc("RuntimeError", ex);
        newExc("NotImplementedError", rt);
        newExc("AssertionError", ex);
        newExc("StopIteration", ex);
        newExc("ImportError", ex);
        newExc("SyntaxError", ex);
        newExc("EOFError", ex);
        newExc("MemoryError", ex);
        newExc("SystemExit", base);
        PyClass io = newExc("IOError", ex);
        builtins.put("OSError", io);
    }

    PyError err(String cls, String msg) {
        PyClass c = (PyClass) builtins.get(cls);
        PyObject o = new PyObject(c);
        o.attrs.put("args", new PyTuple(new Object[] { msg }));
        return new PyError(o, msg, curLine);
    }

    private PyError overflow() {
        return err("OverflowError", "integer overflow (J2ME integers are 64-bit)");
    }

    PyError toPyError(RuntimeException e) {
        if (e instanceof PyError) return (PyError) e;
        String m = e.getMessage();
        if (m == null) m = e.getClass().getName();
        int c = m.indexOf(": ");
        if (c > 0) {
            String k = m.substring(0, c);
            Object cls = builtins.get(k);
            if (cls instanceof PyClass && ((PyClass) cls).isException) return err(k, m.substring(c + 2));
        }
        if (e instanceof ArithmeticException) return err("ZeroDivisionError", m);
        if (e instanceof IndexOutOfBoundsException) return err("IndexError", m);
        if (e instanceof ClassCastException) return err("TypeError", "unsupported operand type");
        return err("RuntimeError", m);
    }

    /** Audio backend; optional (null = sound functions raise RuntimeError). */
    public void setSoundHost(SoundHost s) { this.sound = s; }

    SoundHost needSound() {
        if (sound == null) throw err("RuntimeError", "sound is not available on this device (JSR-135 missing)");
        return sound;
    }

    GfxHost needGfx() {
        if (gfx == null) throw err("RuntimeError", "gfx_* functions need the game canvas; they only work in scripts that Run opens as a game");
        return gfx;
    }

    // ======================================================================
    // Scopes
    // ======================================================================

    private Object lookup(String name, PyScope sc) {
        PyScope s = sc;
        while (s != null) {
            if (s.globalDecl != null && s.globalDecl.containsKey(name)) {
                Object g = s.root().vars.get(name);
                if (g != null) return g;
                break;
            }
            Object v = s.vars.get(name);
            if (v != null) return v;
            s = s.parent;
        }
        Object b = builtins.get(name);
        if (b != null) return b;
        throw err("NameError", "name '" + name + "' is not defined");
    }

    private void setVar(String name, Object v, PyScope sc) {
        if (sc.globalDecl != null && sc.globalDecl.containsKey(name)) {
            sc.root().vars.put(name, v);
            return;
        }
        if (sc.nonlocalDecl != null && sc.nonlocalDecl.containsKey(name)) {
            PyScope s = sc.parent;
            while (s != null) {
                if (s.vars.containsKey(name)) { s.vars.put(name, v); return; }
                s = s.parent;
            }
            throw err("SyntaxError", "no binding for nonlocal '" + name + "' found");
        }
        sc.vars.put(name, v);
    }

    // ======================================================================
    // Statements
    // ======================================================================

    int execBlock(PyNode[] body, PyScope sc) {
        for (int i = 0; i < body.length; i++) {
            int f = exec(body[i], sc);
            if (f != F_NORMAL) return f;
        }
        return F_NORMAL;
    }

    private int exec(PyNode n, PyScope sc) {
        if (!running) throw new PyStop();
        curLine = n.line;
        switch (n.kind) {
            case PyNode.EXPR:
                eval(n.a, sc);
                return F_NORMAL;
            case PyNode.ASSIGN: {
                Object v = eval(n.a, sc);
                for (int i = 0; i < n.list.length; i++) assignTarget(n.list[i], v, sc);
                return F_NORMAL;
            }
            case PyNode.AUG:
                execAug(n, sc);
                return F_NORMAL;
            case PyNode.PASS:
                return F_NORMAL;
            case PyNode.BREAK:
                return F_BREAK;
            case PyNode.CONTINUE:
                return F_CONTINUE;
            case PyNode.RETURN:
                retVal = (n.a == null) ? NONE : eval(n.a, sc);
                return F_RETURN;
            case PyNode.IF: {
                if (truthy(eval(n.a, sc))) return execBlock(n.list, sc);
                if (n.list2 != null) return execBlock(n.list2, sc);
                return F_NORMAL;
            }
            case PyNode.WHILE:
                return execWhile(n, sc);
            case PyNode.FOR:
                return execFor(n, sc);
            case PyNode.DEF:
                execDef(n, sc);
                return F_NORMAL;
            case PyNode.CLASS:
                execClass(n, sc);
                return F_NORMAL;
            case PyNode.TRY:
                return execTry(n, sc);
            case PyNode.RAISE:
                execRaise(n, sc);
                return F_NORMAL;
            case PyNode.ASSERT:
                if (!truthy(eval(n.a, sc))) {
                    String msg = (n.b == null) ? "" : str(eval(n.b, sc));
                    throw err("AssertionError", msg);
                }
                return F_NORMAL;
            case PyNode.GLOBAL:
                if (sc.globalDecl == null) sc.globalDecl = new Hashtable();
                for (int i = 0; i < n.names.length; i++) sc.globalDecl.put(n.names[i], Boolean.TRUE);
                return F_NORMAL;
            case PyNode.NONLOCAL:
                if (sc.nonlocalDecl == null) sc.nonlocalDecl = new Hashtable();
                for (int i = 0; i < n.names.length; i++) sc.nonlocalDecl.put(n.names[i], Boolean.TRUE);
                return F_NORMAL;
            case PyNode.DEL:
                for (int i = 0; i < n.list.length; i++) execDel(n.list[i], sc);
                return F_NORMAL;
            case PyNode.IMPORT:
                execImport(n, sc);
                return F_NORMAL;
            case PyNode.FROM:
                execFrom(n, sc);
                return F_NORMAL;
            case PyNode.WITH:
                return execWith(n, sc);
            default:
                throw err("RuntimeError", "cannot execute node " + n.kind);
        }
    }

    private int execWhile(PyNode n, PyScope sc) {
        while (truthy(eval(n.a, sc))) {
            int f = execBlock(n.list, sc);
            if (f == F_BREAK) return F_NORMAL;
            if (f == F_RETURN) return f;
        }
        if (n.list2 != null) return execBlock(n.list2, sc);
        return F_NORMAL;
    }

    private int execFor(PyNode n, PyScope sc) {
        Object src = eval(n.b, sc);
        PyIt it = iter(src);
        PyNode target = n.a;
        boolean simple = target.kind == PyNode.NAME;
        Object item;
        while ((item = it.next()) != null) {
            if (simple) setVar(target.name, item, sc);
            else assignTarget(target, item, sc);
            int f = execBlock(n.list, sc);
            if (f == F_BREAK) return F_NORMAL;
            if (f == F_RETURN) return f;
        }
        if (n.list2 != null) return execBlock(n.list2, sc);
        return F_NORMAL;
    }

    private void execDef(PyNode n, PyScope sc) {
        PyParams p = (PyParams) n.val;
        PyFunc f = new PyFunc();
        f.name = n.name;
        f.params = p;
        f.body = n.list;
        f.isGen = (n.op == 1);                       // [3.1.1]
        f.closure = sc.isClass ? sc.parent : sc;
        f.defaults = new Object[p.names.length];
        for (int i = 0; i < p.names.length; i++) {
            if (p.defaults[i] != null) f.defaults[i] = eval(p.defaults[i], sc);
        }
        Object result = f;
        if (n.list3 != null) {
            for (int i = n.list3.length - 1; i >= 0; i--) {
                Object dec = eval(n.list3[i], sc);
                result = call(dec, new Object[] { result }, null);
            }
        }
        setVar(n.name, result, sc);
    }

    private void execClass(PyNode n, PyScope sc) {
        PyClass[] bases = new PyClass[n.list2.length];
        for (int i = 0; i < bases.length; i++) {
            Object b = eval(n.list2[i], sc);
            if (!(b instanceof PyClass)) throw err("TypeError", "class bases must be classes");
            bases[i] = (PyClass) b;
        }
        PyClass cls = new PyClass(n.name, bases, false);
        PyScope cs = new PyScope(sc, sc.root());
        cs.isClass = true;
        execBlock(n.list, cs);
        Enumeration keys = cs.vars.keys();
        while (keys.hasMoreElements()) {
            Object k = keys.nextElement();
            Object v = cs.vars.get(k);
            cls.attrs.put(k, v);
            if (v instanceof PyFunc) ((PyFunc) v).owner = cls;
        }
        Object result = cls;
        if (n.list3 != null) {
            for (int i = n.list3.length - 1; i >= 0; i--) {
                result = call(eval(n.list3[i], sc), new Object[] { result }, null);
            }
        }
        setVar(n.name, result, sc);
    }

    private void execRaise(PyNode n, PyScope sc) {
        if (n.a == null) {
            if (excStack.isEmpty()) throw err("RuntimeError", "No active exception to reraise");
            throw (PyError) excStack.lastElement();
        }
        Object e = eval(n.a, sc);
        if (e instanceof PyClass) e = instantiate((PyClass) e, new Object[0], null);
        if (!(e instanceof PyObject) || !((PyObject) e).cls.isException) {
            throw err("TypeError", "exceptions must derive from BaseException");
        }
        throw new PyError((PyObject) e, str(e), n.line);
    }

    private int execTry(PyNode n, PyScope sc) {
        int flow = F_NORMAL;
        try {
            PyError caught = null;
            try {
                flow = execBlock(n.list, sc);
            } catch (PyStop st) {
                throw st;
            } catch (RuntimeException re) {
                caught = toPyError(re);
            }
            if (caught != null) {
                boolean handled = false;
                for (int i = 0; i < n.list2.length && !handled; i++) {
                    PyNode h = n.list2[i];
                    if (h.a == null || excMatches(eval(h.a, sc), caught.exc)) {
                        handled = true;
                        if (h.name != null) setVar(h.name, caught.exc, sc);
                        excStack.addElement(caught);
                        try {
                            flow = execBlock(h.list, sc);
                        } finally {
                            excStack.removeElementAt(excStack.size() - 1);
                        }
                    }
                }
                if (!handled) throw caught;
            } else if (n.b != null && flow == F_NORMAL) {
                flow = execBlock(n.b.list, sc);
            }
        } finally {
            if (n.c != null && running) {
                Object rv = retVal;
                int ff = execBlock(n.c.list, sc);
                if (ff != F_NORMAL) flow = ff;
                else retVal = rv;
            }
        }
        return flow;
    }

    private boolean excMatches(Object type, PyObject exc) {
        if (type instanceof PyClass) return exc.cls.isSub((PyClass) type);
        if (type instanceof PyTuple) {
            Object[] a = ((PyTuple) type).a;
            for (int i = 0; i < a.length; i++) if (excMatches(a[i], exc)) return true;
            return false;
        }
        throw err("TypeError", "catching classes that do not inherit from BaseException is not allowed");
    }

    private int execWith(PyNode n, PyScope sc) {
        Object ctx = eval(n.a, sc);
        Object val = ctx;
        PyObject po = (ctx instanceof PyObject) ? (PyObject) ctx : null;
        Object exitF = null;
        if (po != null) {
            Object enter = po.cls.lookup("__enter__");
            if (enter instanceof PyFunc) val = callFunc((PyFunc) enter, po, new Object[0], null);
            exitF = po.cls.lookup("__exit__");
        }
        if (n.b != null) assignTarget(n.b, val, sc);
        int fl;
        try {
            fl = execBlock(n.list, sc);
        } finally {
            if (exitF instanceof PyFunc && running) {
                callFunc((PyFunc) exitF, po, new Object[] { NONE, NONE, NONE }, null);
            }
        }
        return fl;
    }

    private void execDel(PyNode t, PyScope sc) {
        switch (t.kind) {
            case PyNode.NAME:
                if (sc.vars.remove(t.name) == null) throw err("NameError", "name '" + t.name + "' is not defined");
                break;
            case PyNode.INDEX:
                delItem(eval(t.a, sc), evalIndex(t.b, sc));
                break;
            case PyNode.ATTR: {
                Object o = eval(t.a, sc);
                if (o instanceof PyObject) ((PyObject) o).attrs.remove(t.name);
                break;
            }
            case PyNode.TUPLE:
            case PyNode.LIST:
                for (int i = 0; i < t.list.length; i++) execDel(t.list[i], sc);
                break;
            default:
                throw err("SyntaxError", "cannot delete expression");
        }
    }

    /** import by name: used by the interpreter and by builtins such as open(). */
    PyModule importModule(String name) { return getModule(name); }

    private PyModule getModule(String name) {
        Object m = modules.get(name);
        if (m == null) {
            int dot = name.indexOf('.');
            if (dot > 0) {                                         // e.g. pygame.locals, mypkg.util
                String us = findUserSource(name);                  // a file on storage wins
                if (us != null) {
                    boolean pkg = lastWasPackage;
                    PyModule parent = getModule(name.substring(0, name.lastIndexOf('.')));
                    m = loadSourceModule(name, us, true, pkg);
                    parent.attrs.put(name.substring(name.lastIndexOf('.') + 1), m);
                } else {
                    PyModule parent = getModule(name.substring(0, dot));
                    Object sub = parent.attrs.get(name.substring(dot + 1));
                    if (!(sub instanceof PyObject)) throw err("ImportError", "No module named '" + name + "'");
                    PyModule pm = new PyModule(name);
                    Hashtable at = ((PyObject) sub).attrs;
                    Enumeration keys = at.keys();
                    while (keys.hasMoreElements()) {
                        Object k = keys.nextElement();
                        pm.attrs.put(k, at.get(k));
                    }
                    m = pm;
                }
            } else {
                if (PyCompat.source(name) != null) {                 // [3.1.2] your own queue.py / types.py ... beats the built-in subset
                    String mine = findUserSource(name);
                    if (mine != null) m = loadSourceModule(name, mine, true, lastWasPackage);
                }
                String src = m == null ? PyLibs.source(name) : null;
                if (m != null) {
                    // user file chosen above
                } else if (src != null) {
                    m = loadSourceModule(name, src, false, false);
                } else {
                    m = lib.makeModule(name);
                    if (m == null) {                               // user module on the storage folder
                        String us = findUserSource(name);
                        if (us != null) m = loadSourceModule(name, us, true, lastWasPackage);
                    }
                }
                if (m == null) {
                    throw err("ImportError", "No module named '" + name + "'" + (files != null && files.getBaseDir() != null
                        ? " (looked in " + files.getBaseDir() + ", modules/, lib/ and sys.path)" : ""));
                }
            }
            modules.put(name, m);
        }
        return (PyModule) m;
    }

    /** Folders searched for user modules: storage folder, modules/, lib/, then sys.path entries. */
    private Vector moduleDirs() {
        Vector d = new Vector();
        d.addElement("");
        d.addElement("modules");
        d.addElement("lib");
        Object sys = modules.get("sys");
        if (sys instanceof PyModule) {
            Object p = ((PyModule) sys).attrs.get("path");
            if (p instanceof PyList) {
                Vector pv = ((PyList) p).v;
                for (int i = 0; i < pv.size(); i++) {
                    Object e = pv.elementAt(i);
                    if (e instanceof String && ((String) e).length() > 0 && !d.contains(e)) d.addElement(e);
                }
            }
        }
        return d;
    }

    /** Source of NAME.py or NAME/__init__.py (dots = folders) from the file system, or null. */
    private String findUserSource(String name) {
        String rel = name.replace('.', '/');
        if (bundle != null) {                                      // [3.1.1] packaged modules first
            lastWasPackage = false;
            Object s = bundle.get(rel + ".py");
            if (s == null) {
                s = bundle.get(rel + "/__init__.py");
                lastWasPackage = (s != null);
            }
            if (s != null) return (String) s;
        }
        if (files == null) return null;
        Vector dirs = moduleDirs();
        for (int i = 0; i < dirs.size(); i++) {
            String d = ((String) dirs.elementAt(i)).trim();
            if (d.length() > 0 && !d.endsWith("/")) d = d + "/";
            lastWasPackage = false;
            String src = files.readFile(d + rel + ".py");
            if (src == null) {
                src = files.readFile(d + rel + "/__init__.py");
                lastWasPackage = (src != null);
            }
            if (src != null) return src;
        }
        return null;
    }

    /**
     * Runs a module's Python source once; its names become the module.
     * Bundled modules export public (non-underscore) names; user modules export everything.
     */
    private PyModule loadSourceModule(String name, String src, boolean user, boolean isPackage) {
        PyModule m = new PyModule(name);
        modules.put(name, m);                                      // circular imports see the partial module
        PyScope ms = new PyScope(null, null);
        if (user) {
            ms.vars.put("__name__", name);
            int lastDot = name.lastIndexOf('.');
            ms.vars.put("__package__", isPackage ? name : (lastDot > 0 ? name.substring(0, lastDot) : ""));
        }
        int savedLine = curLine;
        try {
            execBlock(PyParser.parse(src), ms);
        } catch (PySyntaxError e) {
            modules.remove(name);
            throw err("ImportError", "syntax error in module '" + name + "' line " + e.line + ": " + e.getMessage());
        } catch (RuntimeException e) {
            modules.remove(name);
            throw e;
        }
        curLine = savedLine;
        Enumeration keys = ms.vars.keys();
        while (keys.hasMoreElements()) {
            String k = (String) keys.nextElement();
            if (user || !k.startsWith("_")) m.attrs.put(k, ms.vars.get(k));
        }
        return m;
    }

    private void execImport(PyNode n, PyScope sc) {
        for (int i = 0; i < n.names.length; i++) {
            String full = n.names[i];
            PyModule m = getModule(full);
            String bind = n.names2[i];
            if (bind == null) {                       // "import a.b" binds the top-level package
                int dot = full.indexOf('.');
                if (dot < 0) {
                    bind = full;
                } else {
                    bind = full.substring(0, dot);
                    m = getModule(bind);
                }
            }
            setVar(bind, m, sc);
        }
    }

    /** "..util" in module "a.b.c" (package "a.b") -> "a.util". Absolute names are returned unchanged. */
    private String resolveRelative(String name, PyScope sc) {
        if (!name.startsWith(".")) return name;
        int levels = 0;
        while (levels < name.length() && name.charAt(levels) == '.') levels++;
        String rest = name.substring(levels);
        Object pk = sc.root().vars.get("__package__");
        if (!(pk instanceof String) || ((String) pk).length() == 0) {
            throw err("ImportError", "attempted relative import with no known parent package");
        }
        String base = (String) pk;
        for (int i = 1; i < levels; i++) {
            int dot = base.lastIndexOf('.');
            if (dot < 0) throw err("ImportError", "attempted relative import beyond top-level package");
            base = base.substring(0, dot);
        }
        return rest.length() == 0 ? base : base + "." + rest;
    }

    private void execFrom(PyNode n, PyScope sc) {
        String full = resolveRelative(n.name, sc);
        PyModule m = getModule(full);
        if (n.names == null) {
            Enumeration keys = m.attrs.keys();
            while (keys.hasMoreElements()) {
                Object k = keys.nextElement();
                setVar((String) k, m.attrs.get(k), sc);
            }
            return;
        }
        for (int i = 0; i < n.names.length; i++) {
            Object v = m.attrs.get(n.names[i]);
            if (v == null) {                                       // "from pkg import submodule"
                try {
                    v = getModule(full + "." + n.names[i]);
                } catch (PyError e) {
                    v = null;
                }
            }
            if (v == null) throw err("ImportError", "cannot import name '" + n.names[i] + "' from '" + full + "'");
            setVar(n.names2[i] != null ? n.names2[i] : n.names[i], v, sc);
        }
    }

    // ---- assignment ----------------------------------------------------

    private void assignTarget(PyNode t, Object v, PyScope sc) {
        switch (t.kind) {
            case PyNode.NAME:
                setVar(t.name, v, sc);
                return;
            case PyNode.ATTR:
                setAttr(eval(t.a, sc), t.name, v);
                return;
            case PyNode.INDEX:
                setItem(eval(t.a, sc), evalIndex(t.b, sc), v);
                return;
            case PyNode.TUPLE:
            case PyNode.LIST: {
                Vector items = toVec(v);
                PyNode[] ts = t.list;
                int star = -1;
                for (int i = 0; i < ts.length; i++) if (ts[i].kind == PyNode.STAR) star = i;
                if (star < 0) {
                    if (items.size() != ts.length) {
                        throw err("ValueError", items.size() > ts.length
                            ? "too many values to unpack (expected " + ts.length + ")"
                            : "not enough values to unpack (expected " + ts.length + ", got " + items.size() + ")");
                    }
                    for (int i = 0; i < ts.length; i++) assignTarget(ts[i], items.elementAt(i), sc);
                } else {
                    int after = ts.length - star - 1;
                    if (items.size() < ts.length - 1) {
                        throw err("ValueError", "not enough values to unpack (expected at least " + (ts.length - 1) + ")");
                    }
                    for (int i = 0; i < star; i++) assignTarget(ts[i], items.elementAt(i), sc);
                    Vector mid = new Vector();
                    for (int i = star; i < items.size() - after; i++) mid.addElement(items.elementAt(i));
                    assignTarget(ts[star].a, new PyList(mid), sc);
                    for (int i = 0; i < after; i++) {
                        assignTarget(ts[star + 1 + i], items.elementAt(items.size() - after + i), sc);
                    }
                }
                return;
            }
            default:
                throw err("SyntaxError", "cannot assign to this expression");
        }
    }

    private void execAug(PyNode n, PyScope sc) {
        PyNode t = n.a;
        switch (t.kind) {
            case PyNode.NAME: {
                Object cur = lookup(t.name, sc);
                Object r = augValue(n.op, cur, eval(n.b, sc));
                setVar(t.name, r, sc);
                return;
            }
            case PyNode.ATTR: {
                Object obj = eval(t.a, sc);
                Object r = augValue(n.op, getAttr(obj, t.name), eval(n.b, sc));
                setAttr(obj, t.name, r);
                return;
            }
            case PyNode.INDEX: {
                Object obj = eval(t.a, sc);
                Object idx = evalIndex(t.b, sc);
                Object r = augValue(n.op, getIndex(obj, idx), eval(n.b, sc));
                setItem(obj, idx, r);
                return;
            }
            default:
                throw err("SyntaxError", "illegal expression for augmented assignment");
        }
    }

    private Object augValue(int op, Object cur, Object val) {
        if (op == PyNode.ADD && cur instanceof PyList) {        // lst += x extends in place
            Vector add = toVec(val);
            Vector v = ((PyList) cur).v;
            for (int i = 0; i < add.size(); i++) v.addElement(add.elementAt(i));
            return cur;
        }
        return binop(op, cur, val);
    }

    // ======================================================================
    // Expressions
    // ======================================================================

    Object eval(PyNode n, PyScope sc) {
        switch (n.kind) {
            case PyNode.CONST:
                return n.val;
            case PyNode.NAME:
                return lookup(n.name, sc);
            case PyNode.BIN:
                return binop(n.op, eval(n.a, sc), eval(n.b, sc));
            case PyNode.UNARY:
                return unary(n.op, eval(n.a, sc));
            case PyNode.NOT:
                return truthy(eval(n.a, sc)) ? Boolean.FALSE : Boolean.TRUE;
            case PyNode.AND: {
                Object l = eval(n.a, sc);
                return truthy(l) ? eval(n.b, sc) : l;
            }
            case PyNode.OR: {
                Object l = eval(n.a, sc);
                return truthy(l) ? l : eval(n.b, sc);
            }
            case PyNode.CMP:
                return evalCmp(n, sc);
            case PyNode.CALL:
                return evalCall(n, sc);
            case PyNode.ATTR:
                return getAttr(eval(n.a, sc), n.name);
            case PyNode.INDEX: {
                Object obj = eval(n.a, sc);
                return getIndex(obj, evalIndex(n.b, sc));
            }
            case PyNode.LIST:
                return new PyList(evalItems(n.list, sc));
            case PyNode.TUPLE:
                return new PyTuple(toArr(evalItems(n.list, sc)));
            case PyNode.SET: {
                PySet s = new PySet();
                Vector items = evalItems(n.list, sc);
                for (int i = 0; i < items.size(); i++) s.add(items.elementAt(i));
                return s;
            }
            case PyNode.DICT: {
                PyDict d = new PyDict();
                for (int i = 0; i < n.list.length; i++) {
                    if (n.list[i] == null) {                       // [3.1.1] **mapping
                        Object m = eval(n.list2[i].a, sc);
                        Vector ks = toVec(m);
                        for (int j = 0; j < ks.size(); j++) d.put(ks.elementAt(j), getIndex(m, ks.elementAt(j)));
                        continue;
                    }
                    Object k = eval(n.list[i], sc);
                    d.put(k, eval(n.list2[i], sc));
                }
                return d;
            }
            case PyNode.NAMED: {                                     // [3.1.1] x := value
                Object v = eval(n.a, sc);
                setVar(n.name, v, sc);
                return v;
            }
            case PyNode.YIELD: {                                     // [3.1.2] lazy generator
                PyGen g = curGen;
                if (g == null) throw err("SyntaxError", "'yield' outside function");
                if (n.op == 1) {                                     // yield from: delegate lazily
                    PyIt it = iter(eval(n.a, sc));
                    Object x;
                    while ((x = it.next()) != null) g.yieldValue(x);
                    return NONE;
                }
                return g.yieldValue(n.a == null ? NONE : eval(n.a, sc));
            }
            case PyNode.COMP:
                return evalComp(n, sc);
            case PyNode.LAMBDA: {
                PyParams p = (PyParams) n.val;
                PyFunc f = new PyFunc();
                f.name = "<lambda>";
                f.params = p;
                f.exprBody = n.a;
                f.closure = sc.isClass ? sc.parent : sc;
                f.defaults = new Object[p.names.length];
                for (int i = 0; i < p.names.length; i++) {
                    if (p.defaults[i] != null) f.defaults[i] = eval(p.defaults[i], sc);
                }
                return f;
            }
            case PyNode.IFEXP:
                return truthy(eval(n.a, sc)) ? eval(n.b, sc) : eval(n.c, sc);
            case PyNode.FSTR:
                return evalFstr(n, sc);
            case PyNode.STAR:
                throw err("SyntaxError", "can't use starred expression here");
            default:
                throw err("RuntimeError", "cannot evaluate node " + n.kind);
        }
    }

    /** [3.1.2] The generator whose body is running right now (see PyGen), and the unfinished ones. */
    PyGen curGen;
    final Vector liveGens = new Vector();

    /** Ends every unfinished generator thread (script finished or stopped). */
    private void abortGenerators() {
        Vector v = new Vector();
        for (int i = 0; i < liveGens.size(); i++) v.addElement(liveGens.elementAt(i));
        for (int i = 0; i < v.size(); i++) ((PyGen) v.elementAt(i)).abort();
        liveGens.removeAllElements();
        curGen = null;
    }

    private Vector evalItems(PyNode[] list, PyScope sc) {
        Vector v = new Vector(list.length);
        for (int i = 0; i < list.length; i++) {
            PyNode x = list[i];
            if (x.kind == PyNode.STAR) {
                Vector s = toVec(eval(x.a, sc));
                for (int j = 0; j < s.size(); j++) v.addElement(s.elementAt(j));
            } else {
                v.addElement(eval(x, sc));
            }
        }
        return v;
    }

    private Object evalIndex(PyNode b, PyScope sc) {
        if (b.kind == PyNode.SLICE) {
            Object lo = b.a == null ? NONE : eval(b.a, sc);
            Object hi = b.b == null ? NONE : eval(b.b, sc);
            Object st = b.c == null ? NONE : eval(b.c, sc);
            return new PySlice(lo, hi, st);
        }
        return eval(b, sc);
    }

    private Object evalFstr(PyNode n, PyScope sc) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < n.list.length; i++) {
            PyNode p = n.list[i];
            if (p.kind == PyNode.CONST) {
                sb.append((String) p.val);
                continue;
            }
            Object v = eval(p.a, sc);
            if (p.name != null) {
                if (p.name.equals("r") || p.name.equals("a")) v = repr(v);
                else if (p.name.equals("s")) v = str(v);
                else throw err("ValueError", "unknown conversion '" + p.name + "'");
            }
            if (p.b != null) sb.append(PyFmt.format(this, v, (String) evalFstr(p.b, sc)));
            else sb.append(str(v));
        }
        return sb.toString();
    }

    private Object evalComp(PyNode n, PyScope sc) {
        PyScope cs = new PyScope(sc, sc.root());
        Object acc;
        if (n.op == PyNode.COMP_SET) acc = new PySet();
        else if (n.op == PyNode.COMP_DICT) acc = new PyDict();
        else acc = new PyList();
        compRun(n, 0, cs, acc);
        return acc;
    }

    private void compRun(PyNode n, int gi, PyScope cs, Object acc) {
        if (gi == n.list.length) {
            if (n.op == PyNode.COMP_DICT) {
                Object k = eval(n.b, cs);
                ((PyDict) acc).put(k, eval(n.a, cs));
            } else if (n.op == PyNode.COMP_SET) {
                ((PySet) acc).add(eval(n.a, cs));
            } else {
                ((PyList) acc).v.addElement(eval(n.a, cs));
            }
            return;
        }
        PyNode g = n.list[gi];
        PyIt it = iter(eval(g.b, cs));
        Object item;
        while ((item = it.next()) != null) {
            if (!running) throw new PyStop();
            assignTarget(g.a, item, cs);
            boolean ok = true;
            for (int i = 0; i < g.list.length; i++) {
                if (!truthy(eval(g.list[i], cs))) { ok = false; break; }
            }
            if (ok) compRun(n, gi + 1, cs, acc);
        }
    }

    private Object evalCmp(PyNode n, PyScope sc) {
        Object left = eval(n.a, sc);
        for (int i = 0; i < n.list.length; i++) {
            Object right = eval(n.list[i], sc);
            if (!cmp(n.ops[i], left, right)) return Boolean.FALSE;
            left = right;
        }
        return Boolean.TRUE;
    }

    // ---- calls ---------------------------------------------------------

    private Object[] evalPositional(PyNode n, PyScope sc) {
        PyNode[] l = n.list;
        boolean star = false;
        for (int i = 0; i < l.length; i++) if (l[i].kind == PyNode.STAR) star = true;
        if (!star) {
            Object[] a = new Object[l.length];
            for (int i = 0; i < l.length; i++) a[i] = eval(l[i], sc);
            return a;
        }
        return toArr(evalItems(l, sc));
    }

    private Hashtable evalKeywords(PyNode n, PyScope sc) {
        if (n.names.length == 0) return null;
        Hashtable kw = new Hashtable();
        for (int i = 0; i < n.names.length; i++) {
            if (n.names[i] == null) {
                Object d = eval(n.list2[i].a, sc);
                if (!(d instanceof PyDict)) throw err("TypeError", "argument after ** must be a mapping");
                Vector ks = ((PyDict) d).keys();
                for (int j = 0; j < ks.size(); j++) {
                    Object k = ks.elementAt(j);
                    if (!(k instanceof String)) throw err("TypeError", "keywords must be strings");
                    kw.put(k, ((PyDict) d).get(k));
                }
            } else {
                kw.put(n.names[i], eval(n.list2[i], sc));
            }
        }
        return kw;
    }

    private Object evalCall(PyNode n, PyScope sc) {
        PyNode fn = n.a;
        if (fn.kind == PyNode.NAME && fn.name.equals("super")) return makeSuper(n, sc);
        if (fn.kind == PyNode.ATTR) {
            Object obj = eval(fn.a, sc);
            Object[] args = evalPositional(n, sc);
            Hashtable kw = evalKeywords(n, sc);
            return callMethod(obj, fn.name, args, kw);
        }
        Object f = eval(fn, sc);
        Object[] args = evalPositional(n, sc);
        Hashtable kw = evalKeywords(n, sc);
        return call(f, args, kw);
    }

    private Object makeSuper(PyNode n, PyScope sc) {
        if (n.list.length == 2) {
            Object c = eval(n.list[0], sc);
            Object s = eval(n.list[1], sc);
            if (c instanceof PyClass) return new PySuper((PyClass) c, s);
        }
        PyScope s = sc;
        while (s != null && s.fn == null) s = s.parent;
        if (s == null || s.fn.owner == null) throw err("RuntimeError", "super(): no arguments outside of a method");
        return new PySuper(s.fn.owner, s.self0);
    }

    Object callMethod(Object obj, String name, Object[] args, Hashtable kw) {
        if (obj instanceof PyObject) {
            PyObject po = (PyObject) obj;
            Object a = po.attrs.get(name);
            if (a != null) return call(a, args, kw);
            Object f = po.cls.lookup(name);
            if (f instanceof PyFunc) return callFunc((PyFunc) f, po, args, kw);
            if (f != null) return call(f, args, kw);
            return lib.callMethod(obj, name, args, kw);
        }
        if (obj instanceof PyModule || obj instanceof PyClass || obj instanceof PySuper) {
            return call(getAttr(obj, name), args, kw);
        }
        return lib.callMethod(obj, name, args, kw);
    }

    Object call(Object f, Object[] args, Hashtable kw) {
        if (f instanceof PyFunc) return callFunc((PyFunc) f, null, args, kw);
        if (f instanceof PyBound) {
            PyBound b = (PyBound) f;
            return callFunc(b.fn, b.self, args, kw);
        }
        if (f instanceof PyBuiltin) return lib.callBuiltin((PyBuiltin) f, args, kw);
        if (f instanceof PyBoundBuiltin) {
            PyBoundBuiltin b = (PyBoundBuiltin) f;
            return lib.callMethod(b.self, b.name, args, kw);
        }
        if (f instanceof PyClass) return instantiate((PyClass) f, args, kw);
        if (f instanceof PyObject) {
            Object c = ((PyObject) f).cls.lookup("__call__");
            if (c instanceof PyFunc) return callFunc((PyFunc) c, f, args, kw);
        }
        throw err("TypeError", "'" + typeName(f) + "' object is not callable");
    }

    private static int indexOf(String[] a, String s) {
        for (int i = 0; i < a.length; i++) if (a[i].equals(s)) return i;
        return -1;
    }

    private Object callFunc(PyFunc f, Object self, Object[] args, Hashtable kw) {
        PyParams p = f.params;
        int np = p.names.length;
        int given = args.length + (self != null ? 1 : 0);
        Object[] vals = new Object[np];
        int k = 0;
        if (self != null) {
            if (np == 0) {
                throw err("TypeError", f.name + "() takes 0 positional arguments but " + given + " were given");
            }
            vals[0] = self;
            k = 1;
        }
        Vector extra = null;
        int npos = (p.nPos >= 0 && p.nPos < np) ? p.nPos : np;     // [3.1.1] keyword-only params
        for (int i = 0; i < args.length; i++) {
            if (k < npos) {
                vals[k++] = args[i];
            } else if (p.varArg != null) {
                if (extra == null) extra = new Vector();
                extra.addElement(args[i]);
            } else {
                throw err("TypeError", f.name + "() takes " + np + " positional argument" + (np == 1 ? "" : "s")
                    + " but " + given + " were given");
            }
        }
        PyDict extraKw = null;
        if (kw != null) {
            Enumeration e = kw.keys();
            while (e.hasMoreElements()) {
                String key = (String) e.nextElement();
                Object v = kw.get(key);
                int idx = indexOf(p.names, key);
                if (idx >= 0) {
                    if (vals[idx] != null) throw err("TypeError", f.name + "() got multiple values for argument '" + key + "'");
                    vals[idx] = v;
                } else if (p.kwArg != null) {
                    if (extraKw == null) extraKw = new PyDict();
                    extraKw.put(key, v);
                } else {
                    throw err("TypeError", f.name + "() got an unexpected keyword argument '" + key + "'");
                }
            }
        }
        PyScope s = new PyScope(f.closure, f.closure == null ? null : f.closure.root());
        s.fn = f;
        for (int i = 0; i < np; i++) {
            if (vals[i] == null) {
                Object d = f.defaults[i];
                if (d == null) throw err("TypeError", f.name + "() missing required argument: '" + p.names[i] + "'");
                vals[i] = d;
            }
            s.vars.put(p.names[i], vals[i]);
        }
        if (np > 0) s.self0 = vals[0];
        if (p.varArg != null) {
            s.vars.put(p.varArg, extra == null ? PyTuple.EMPTY : new PyTuple(toArr(extra)));
        }
        if (p.kwArg != null) s.vars.put(p.kwArg, extraKw == null ? new PyDict() : extraKw);

        if (depth >= MAX_DEPTH) throw err("RuntimeError", "maximum recursion depth exceeded");
        int savedLine = curLine;
        depth++;
        try {
            Object result;
            if (f.exprBody != null) {
                result = eval(f.exprBody, s);
            } else if (f.isGen) {                                    // [3.1.2] lazy: body runs on first next()
                result = new PyGen(this, f, s);
            } else {
                int fl = execBlock(f.body, s);
                result = (fl == F_RETURN) ? retVal : NONE;
                retVal = null;
            }
            curLine = savedLine;
            return result;
        } finally {
            depth--;
        }
    }

    Object instantiate(PyClass cls, Object[] args, Hashtable kw) {
        PyObject o = new PyObject(cls);
        if (cls.isException) o.attrs.put("args", new PyTuple(args));
        Object init = cls.lookup("__init__");
        if (init instanceof PyFunc) {
            callFunc((PyFunc) init, o, args, kw);
        } else if (args.length > 0 && !cls.isException) {
            throw err("TypeError", cls.name + "() takes no arguments");
        }
        return o;
    }

    // ---- attributes ----------------------------------------------------

    Object getAttr(Object obj, String name) {
        if (obj instanceof PyObject) {
            PyObject po = (PyObject) obj;
            Object a = po.attrs.get(name);
            if (a != null) return a;
            Object c = po.cls.lookup(name);
            if (c instanceof PyFunc) return new PyBound(po, (PyFunc) c);
            if (c != null) return c;
            if (name.equals("__class__")) return po.cls;
            if (name.equals("__dict__")) {
                PyDict d = new PyDict();
                Enumeration e = po.attrs.keys();
                while (e.hasMoreElements()) {
                    Object k = e.nextElement();
                    d.put(k, po.attrs.get(k));
                }
                return d;
            }
            Object hook = po.cls.lookup("__getattr__");
            if (hook instanceof PyFunc) return callFunc((PyFunc) hook, po, new Object[] { name }, null);
            throw err("AttributeError", "'" + po.cls.name + "' object has no attribute '" + name + "'");
        }
        if (obj instanceof PyModule) {
            Object v = ((PyModule) obj).attrs.get(name);
            if (v == null) throw err("AttributeError", "module '" + ((PyModule) obj).name + "' has no attribute '" + name + "'");
            return v;
        }
        if (obj instanceof PyClass) {
            PyClass c = (PyClass) obj;
            Object v = c.lookup(name);
            if (v != null) return v;
            if (name.equals("__name__")) return c.name;
            throw err("AttributeError", "type object '" + c.name + "' has no attribute '" + name + "'");
        }
        if (obj instanceof PySuper) {
            PySuper sp = (PySuper) obj;
            Vector m = (sp.self instanceof PyObject) ? ((PyObject) sp.self).cls.mro() : sp.owner.mro();
            int at = m.indexOf(sp.owner);
            for (int i = at + 1; i < m.size(); i++) {
                Object v = ((PyClass) m.elementAt(i)).attrs.get(name);
                if (v instanceof PyFunc) return new PyBound(sp.self, (PyFunc) v);
                if (v instanceof PyBuiltin && name.equals("__setattr__")) return new PyBoundBuiltin(sp.self, name);
                if (v != null) return v;
            }
            if (name.equals("__init__")) return new PyBoundBuiltin(sp.self, "__init__");
            throw err("AttributeError", "'super' object has no attribute '" + name + "'");
        }
        if (obj instanceof PyFunc && name.equals("__name__")) return ((PyFunc) obj).name;
        if (obj instanceof PyBuiltin && name.equals("__name__")) return ((PyBuiltin) obj).name;
        if (lib.hasMethod(obj, name)) return new PyBoundBuiltin(obj, name);
        throw err("AttributeError", "'" + typeName(obj) + "' object has no attribute '" + name + "'");
    }

    void setAttr(Object obj, String name, Object v) {
        if (obj instanceof PyObject) {
            PyObject po = (PyObject) obj;
            Object hook = po.cls.lookup("__setattr__");
            if (hook instanceof PyFunc) {
                callFunc((PyFunc) hook, po, new Object[] { name, v }, null);
                return;
            }
            po.attrs.put(name, v);
            return;
        }
        if (obj instanceof PyClass) { ((PyClass) obj).attrs.put(name, v); return; }
        if (obj instanceof PyModule) { ((PyModule) obj).attrs.put(name, v); return; }
        throw err("AttributeError", "'" + typeName(obj) + "' object has no attribute '" + name + "'");
    }

    // ---- indexing ------------------------------------------------------

    /** Normalised slice: iterate i = r[0]; step>0 ? i<r[1] : i>r[1]; i += r[2]. */
    int[] sliceIdx(PySlice s, int len) {
        long step = (s.step == NONE) ? 1 : asLong(s.step);
        if (step == 0) throw err("ValueError", "slice step cannot be zero");
        long start, stop;
        if (step > 0) {
            start = (s.lo == NONE) ? 0 : asLong(s.lo);
            stop = (s.hi == NONE) ? len : asLong(s.hi);
            if (start < 0) { start += len; if (start < 0) start = 0; }
            if (start > len) start = len;
            if (stop < 0) { stop += len; if (stop < 0) stop = 0; }
            if (stop > len) stop = len;
        } else {
            start = (s.lo == NONE) ? len - 1 : asLong(s.lo);
            stop = (s.hi == NONE) ? -1 : asLong(s.hi);
            if (start < 0) { start += len; if (start < 0) start = -1; }
            if (start >= len) start = len - 1;
            if (s.hi != NONE) {
                if (stop < 0) { stop += len; if (stop < 0) stop = -1; }
                if (stop >= len) stop = len - 1;
            }
        }
        return new int[] { (int) start, (int) stop, (int) step };
    }

    private int fixIndex(Object idx, int len, String what) {
        if (!(idx instanceof Long) && !(idx instanceof Boolean)) {
            throw err("TypeError", what + " indices must be integers, not " + typeName(idx));
        }
        long i = asLong(idx);
        if (i < 0) i += len;
        if (i < 0 || i >= len) throw err("IndexError", what + " index out of range");
        return (int) i;
    }

    Object getIndex(Object obj, Object idx) {
        if (obj instanceof PyList) {
            Vector v = ((PyList) obj).v;
            if (idx instanceof PySlice) {
                int[] r = sliceIdx((PySlice) idx, v.size());
                Vector out = new Vector();
                for (int i = r[0]; r[2] > 0 ? i < r[1] : i > r[1]; i += r[2]) out.addElement(v.elementAt(i));
                return new PyList(out);
            }
            return v.elementAt(fixIndex(idx, v.size(), "list"));
        }
        if (obj instanceof String) {
            String s = (String) obj;
            if (idx instanceof PySlice) {
                int[] r = sliceIdx((PySlice) idx, s.length());
                if (r[2] == 1) return r[0] < r[1] ? s.substring(r[0], r[1]) : "";
                StringBuffer sb = new StringBuffer();
                for (int i = r[0]; r[2] > 0 ? i < r[1] : i > r[1]; i += r[2]) sb.append(s.charAt(i));
                return sb.toString();
            }
            int i = fixIndex(idx, s.length(), "string");
            return String.valueOf(s.charAt(i));
        }
        if (obj instanceof PyTuple) {
            Object[] a = ((PyTuple) obj).a;
            if (idx instanceof PySlice) {
                int[] r = sliceIdx((PySlice) idx, a.length);
                Vector out = new Vector();
                for (int i = r[0]; r[2] > 0 ? i < r[1] : i > r[1]; i += r[2]) out.addElement(a[i]);
                return new PyTuple(toArr(out));
            }
            return a[fixIndex(idx, a.length, "tuple")];
        }
        if (obj instanceof PyDict) {
            Object v = ((PyDict) obj).get(idx);
            if (v == null) throw err("KeyError", repr(idx));
            return v;
        }
        if (obj instanceof PyRange) {
            PyRange r = (PyRange) obj;
            int len = (int) r.length();
            return mkInt(r.start + fixIndex(idx, len, "range") * r.step);
        }
        if (obj instanceof PyObject) {
            Object f = ((PyObject) obj).cls.lookup("__getitem__");
            if (f instanceof PyFunc) return callFunc((PyFunc) f, obj, new Object[] { idx }, null);
        }
        throw err("TypeError", "'" + typeName(obj) + "' object is not subscriptable");
    }

    void setItem(Object obj, Object idx, Object val) {
        if (obj instanceof PyList) {
            Vector v = ((PyList) obj).v;
            if (idx instanceof PySlice) {
                int[] r = sliceIdx((PySlice) idx, v.size());
                if (r[2] != 1) throw err("ValueError", "extended slice assignment is not supported");
                Vector items = toVec(val);
                int from = r[0];
                int to = Math.max(r[0], r[1]);
                Vector out = new Vector();
                for (int i = 0; i < from; i++) out.addElement(v.elementAt(i));
                for (int i = 0; i < items.size(); i++) out.addElement(items.elementAt(i));
                for (int i = to; i < v.size(); i++) out.addElement(v.elementAt(i));
                v.removeAllElements();
                for (int i = 0; i < out.size(); i++) v.addElement(out.elementAt(i));
                return;
            }
            v.setElementAt(val, fixIndex(idx, v.size(), "list assignment"));
            return;
        }
        if (obj instanceof PyDict) { ((PyDict) obj).put(idx, val); return; }
        if (obj instanceof PyObject) {
            Object f = ((PyObject) obj).cls.lookup("__setitem__");
            if (f instanceof PyFunc) {
                callFunc((PyFunc) f, obj, new Object[] { idx, val }, null);
                return;
            }
        }
        throw err("TypeError", "'" + typeName(obj) + "' object does not support item assignment");
    }

    private void delItem(Object obj, Object idx) {
        if (obj instanceof PyList) {
            Vector v = ((PyList) obj).v;
            if (idx instanceof PySlice) {
                int[] r = sliceIdx((PySlice) idx, v.size());
                if (r[2] == 1) {
                    for (int i = Math.max(r[0], r[1]) - 1; i >= r[0]; i--) v.removeElementAt(i);
                    return;
                }
                throw err("ValueError", "extended slice deletion is not supported");
            }
            v.removeElementAt(fixIndex(idx, v.size(), "list assignment"));
            return;
        }
        if (obj instanceof PyDict) {
            if (((PyDict) obj).remove(idx) == null) throw err("KeyError", repr(idx));
            return;
        }
        throw err("TypeError", "'" + typeName(obj) + "' object doesn't support item deletion");
    }

    // ======================================================================
    // Iteration
    // ======================================================================

    PyIt iter(Object o) {
        if (o instanceof PyRange) return new RangeIt((PyRange) o);
        if (o instanceof PyList) return new VecIt(((PyList) o).v);      // live, like Python
        if (o instanceof PyIt) return (PyIt) o;
        if (o instanceof PyTuple) {
            Object[] a = ((PyTuple) o).a;
            Vector v = new Vector(a.length);
            for (int i = 0; i < a.length; i++) v.addElement(a[i]);
            return new VecIt(v);
        }
        if (o instanceof String) {
            String s = (String) o;
            Vector v = new Vector(s.length());
            for (int i = 0; i < s.length(); i++) v.addElement(String.valueOf(s.charAt(i)));
            return new VecIt(v);
        }
        if (o instanceof PyDict) return new VecIt(((PyDict) o).keys());
        if (o instanceof PySet) return new VecIt(((PySet) o).items());
        if (o instanceof PyObject) {
            final PyObject po = (PyObject) o;
            Object itf = po.cls.lookup("__iter__");
            if (itf instanceof PyFunc) {
                Object it = callFunc((PyFunc) itf, po, new Object[0], null);
                if (it instanceof PyObject) {
                    final PyObject iobj = (PyObject) it;
                    final Object nxt = iobj.cls.lookup("__next__");
                    if (nxt instanceof PyFunc) {
                        return new PyIt() {
                            Object next() {
                                try {
                                    return callFunc((PyFunc) nxt, iobj, new Object[0], null);
                                } catch (PyError e) {
                                    if (e.exc.cls.name.equals("StopIteration")) return null;
                                    throw e;
                                }
                            }
                        };
                    }
                }
                return iter(it);
            }
        }
        throw err("TypeError", "'" + typeName(o) + "' object is not iterable");
    }

    /** Always returns a fresh Vector. */
    Vector toVec(Object o) {
        if (o instanceof PyList) {
            Vector src = ((PyList) o).v;
            Vector v = new Vector(src.size());
            for (int i = 0; i < src.size(); i++) v.addElement(src.elementAt(i));
            return v;
        }
        Vector v = new Vector();
        PyIt it = iter(o);
        Object x;
        while ((x = it.next()) != null) v.addElement(x);
        return v;
    }

    // ======================================================================
    // Operators
    // ======================================================================

    boolean truthy(Object o) {
        if (o instanceof Boolean) return ((Boolean) o).booleanValue();
        if (o == NONE) return false;
        if (o instanceof BigInt) return true;
        if (o instanceof Long) return ((Long) o).longValue() != 0;
        if (o instanceof Double) return ((Double) o).doubleValue() != 0.0;
        if (o instanceof String) return ((String) o).length() > 0;
        if (o instanceof PyList) return ((PyList) o).v.size() > 0;
        if (o instanceof PyTuple) return ((PyTuple) o).a.length > 0;
        if (o instanceof PyDict) return ((PyDict) o).size() > 0;
        if (o instanceof PySet) return ((PySet) o).size() > 0;
        if (o instanceof PyRange) return ((PyRange) o).length() > 0;
        if (o instanceof PyObject) {
            PyObject po = (PyObject) o;
            Object f = po.cls.lookup("__bool__");
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, po, new Object[0], null));
            f = po.cls.lookup("__len__");
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, po, new Object[0], null));
        }
        return true;
    }

    private static final String[] OP_SYM = {
        "", "+", "-", "*", "/", "//", "%", "**", "<<", ">>", "&", "|", "^"
    };
    private static final String[] OP_DUNDER = {
        "", "__add__", "__sub__", "__mul__", "__truediv__", "__floordiv__", "__mod__", "__pow__",
        "__lshift__", "__rshift__", "__and__", "__or__", "__xor__"
    };

    private static long floorDiv(long x, long y) {
        long q = x / y;
        if ((x % y != 0) && ((x < 0) != (y < 0))) q--;
        return q;
    }

    private static long floorMod(long x, long y) {
        long m = x % y;
        if (m != 0 && ((m < 0) != (y < 0))) m += y;
        return m;
    }

    private long mulExact(long x, long y) {
        long r = x * y;
        if (x != 0 && (r / x != y || (x == -1 && y == Long.MIN_VALUE))) throw overflow();
        return r;
    }

    private Object intPow(long x, long y) {
        if (y < 0) {
            if (x == 0) throw err("ZeroDivisionError", "0.0 cannot be raised to a negative power");
            return new Double(PyMath.pow((double) x, (double) y));
        }
        long result = 1;
        long base = x;
        long e = y;
        boolean ok = true;
        while (e > 0) {
            if ((e & 1) != 0) {
                long r = result * base;
                if (result != 0 && (r / result != base || (result == -1 && base == Long.MIN_VALUE))) { ok = false; break; }
                result = r;
            }
            e >>= 1;
            if (e > 0) {
                long r = base * base;
                if (base != 0 && r / base != base) { ok = false; break; }
                base = r;
            }
        }
        if (ok) return mkInt(result);
        return bigPow(BigInt.fromLong(x), y);
    }

    /** x ** y for big x; refuses results with more than ~100000 digits. */
    private Object bigPow(BigInt x, long y) {
        if (x.powDigits(y) > 100000) throw err("OverflowError", "result too large (limit about 100000 digits)");
        return norm(x.pow(y));
    }

    private Object bigShift(BigInt x, long n, boolean left) {
        if (n < 0) throw err("ValueError", "negative shift count");
        if (left && n > 400000) throw err("OverflowError", "shift too large");
        if (!left && n > 400000) return mkInt(x.sign < 0 ? -1 : 0);
        return norm(left ? x.shiftLeft(n) : x.shiftRight(n));
    }

    /** Arithmetic when at least one operand is a BigInt and the other an int. */
    private Object bigBinop(int op, Object a, Object b) {
        BigInt x = big(a);
        BigInt y = big(b);
        switch (op) {
            case PyNode.ADD: return norm(x.add(y));
            case PyNode.SUB: return norm(x.sub(y));
            case PyNode.MUL: return norm(x.mul(y));
            case PyNode.DIV: {
                if (y.isZero()) throw err("ZeroDivisionError", "division by zero");
                double r = x.toDouble() / y.toDouble();
                if (Double.isInfinite(r) || r != r) {                        // both huge: divide exactly, then convert
                    BigInt[] qr = x.divmod(y);
                    r = qr[0].toDouble();
                    if (Double.isInfinite(r)) throw err("OverflowError", "integer division result too large for a float");
                }
                return new Double(r);
            }
            case PyNode.FDIV:
                if (y.isZero()) throw err("ZeroDivisionError", "integer division or modulo by zero");
                return norm(x.divmod(y)[0]);
            case PyNode.MOD:
                if (y.isZero()) throw err("ZeroDivisionError", "integer division or modulo by zero");
                return norm(x.divmod(y)[1]);
            case PyNode.POW: {
                if (y.sign < 0) {
                    if (x.isZero()) throw err("ZeroDivisionError", "0.0 cannot be raised to a negative power");
                    return new Double(PyMath.pow(x.toDouble(), y.toDouble()));
                }
                if (x.isZero()) return mkInt(0);
                if (x.mag.length == 1 && x.mag[0] == 1) {                       // 1 ** n, (-1) ** n
                    if (x.sign > 0) return mkInt(1);
                    return mkInt(y.divmod(BigInt.fromLong(2))[1].isZero() ? 1 : -1);
                }
                if (!y.fitsLong()) throw err("OverflowError", "exponent too large");
                return bigPow(x, y.toLong());
            }
            case PyNode.LSH:
                if (!y.fitsLong()) throw err("OverflowError", "shift count too large");
                return bigShift(x, y.toLong(), true);
            case PyNode.RSH:
                if (!y.fitsLong()) return mkInt(x.sign < 0 ? -1 : 0);
                return bigShift(x, y.toLong(), false);
            case PyNode.BAND: return norm(x.bitop(y, 0));
            case PyNode.BOR:  return norm(x.bitop(y, 1));
            case PyNode.BXOR: return norm(x.bitop(y, 2));
            default:
                throw err("TypeError", "unsupported operand type(s) for " + OP_SYM[op] + ": 'int' and 'int'");
        }
    }

    Object binop(int op, Object a, Object b) {
        if (a instanceof Long && b instanceof Long) {
            long x = ((Long) a).longValue();
            long y = ((Long) b).longValue();
            switch (op) {
                case PyNode.ADD: {
                    long r = x + y;
                    if (((x ^ r) & (y ^ r)) < 0) return norm(BigInt.fromLong(x).add(BigInt.fromLong(y)));
                    return mkInt(r);
                }
                case PyNode.SUB: {
                    long r = x - y;
                    if (((x ^ y) & (x ^ r)) < 0) return norm(BigInt.fromLong(x).sub(BigInt.fromLong(y)));
                    return mkInt(r);
                }
                case PyNode.MUL: {
                    long r = x * y;
                    if (x != 0 && (r / x != y || (x == -1 && y == Long.MIN_VALUE))) return norm(BigInt.fromLong(x).mul(BigInt.fromLong(y)));
                    return mkInt(r);
                }
                case PyNode.DIV:
                    if (y == 0) throw err("ZeroDivisionError", "division by zero");
                    return new Double((double) x / (double) y);
                case PyNode.FDIV:
                    if (y == 0) throw err("ZeroDivisionError", "integer division or modulo by zero");
                    return mkInt(floorDiv(x, y));
                case PyNode.MOD:
                    if (y == 0) throw err("ZeroDivisionError", "integer division or modulo by zero");
                    return mkInt(floorMod(x, y));
                case PyNode.POW:
                    return intPow(x, y);
                case PyNode.LSH: {
                    if (y < 0) throw err("ValueError", "negative shift count");
                    if (y >= 63 || ((x << y) >> y) != x) return bigShift(BigInt.fromLong(x), y, true);
                    return mkInt(x << y);
                }
                case PyNode.RSH:
                    if (y < 0) throw err("ValueError", "negative shift count");
                    return mkInt(y >= 64 ? (x < 0 ? -1 : 0) : (x >> y));
                case PyNode.BAND: return mkInt(x & y);
                case PyNode.BOR:  return mkInt(x | y);
                case PyNode.BXOR: return mkInt(x ^ y);
                default:
                    break;
            }
        }
        return binopSlow(op, a, b);
    }

    private Object binopSlow(int op, Object a, Object b) {
        if (PyOps.isNum(a) && PyOps.isNum(b)) {
            boolean fa = a instanceof Double;
            boolean fb = b instanceof Double;
            if (!fa && !fb && (a instanceof BigInt || b instanceof BigInt)) return bigBinop(op, a, b);
            if (!fa && !fb) return binop(op, mkInt(asLong(a)), mkInt(asLong(b)));
            double x = PyOps.num(a);
            double y = PyOps.num(b);
            switch (op) {
                case PyNode.ADD: return new Double(x + y);
                case PyNode.SUB: return new Double(x - y);
                case PyNode.MUL: return new Double(x * y);
                case PyNode.DIV:
                    if (y == 0) throw err("ZeroDivisionError", "float division by zero");
                    return new Double(x / y);
                case PyNode.FDIV:
                    if (y == 0) throw err("ZeroDivisionError", "float floor division by zero");
                    return new Double(Math.floor(x / y));
                case PyNode.MOD:
                    if (y == 0) throw err("ZeroDivisionError", "float modulo");
                    return new Double(x - Math.floor(x / y) * y);
                case PyNode.POW:
                    if (x == 0 && y < 0) throw err("ZeroDivisionError", "0.0 cannot be raised to a negative power");
                    if (x < 0 && y != Math.floor(y)) throw err("ValueError", "math domain error");
                    return new Double(PyMath.pow(x, y));
                default:
                    break;
            }
        } else if (a instanceof String) {
            if (op == PyNode.ADD && b instanceof String) return ((String) a).concat((String) b);
            if (op == PyNode.MUL && (b instanceof Long || b instanceof Boolean)) return repeat((String) a, asLong(b));
            if (op == PyNode.MOD) return PyFmt.percent(this, (String) a, b);
        } else if (a instanceof PyList) {
            if (op == PyNode.ADD && b instanceof PyList) {
                Vector v = toVec(a);
                Vector w = ((PyList) b).v;
                for (int i = 0; i < w.size(); i++) v.addElement(w.elementAt(i));
                return new PyList(v);
            }
            if (op == PyNode.MUL && (b instanceof Long || b instanceof Boolean)) {
                Vector src = ((PyList) a).v;
                Vector v = new Vector();
                long n = asLong(b);
                for (long k = 0; k < n; k++) for (int i = 0; i < src.size(); i++) v.addElement(src.elementAt(i));
                return new PyList(v);
            }
        } else if (a instanceof PyTuple) {
            if (op == PyNode.ADD && b instanceof PyTuple) {
                Object[] x = ((PyTuple) a).a;
                Object[] y = ((PyTuple) b).a;
                Object[] r = new Object[x.length + y.length];
                System.arraycopy(x, 0, r, 0, x.length);
                System.arraycopy(y, 0, r, x.length, y.length);
                return new PyTuple(r);
            }
            if (op == PyNode.MUL && (b instanceof Long || b instanceof Boolean)) {
                Object[] x = ((PyTuple) a).a;
                long n = asLong(b);
                Vector v = new Vector();
                for (long k = 0; k < n; k++) for (int i = 0; i < x.length; i++) v.addElement(x[i]);
                return new PyTuple(toArr(v));
            }
        } else if (a instanceof PySet && b instanceof PySet) {
            return setOp(op, (PySet) a, (PySet) b);
        } else if (a instanceof PyDict && b instanceof PyDict && op == PyNode.BOR) {
            PyDict d = ((PyDict) a).copy();
            Vector ks = ((PyDict) b).keys();
            for (int i = 0; i < ks.size(); i++) d.put(ks.elementAt(i), ((PyDict) b).get(ks.elementAt(i)));
            return d;
        }
        // (int|float|bool) * (str|list|tuple)
        if ((a instanceof Long || a instanceof Boolean) && op == PyNode.MUL
                && (b instanceof String || b instanceof PyList || b instanceof PyTuple)) {
            return binop(op, b, a);
        }
        // user-defined operators
        if (a instanceof PyObject) {
            Object f = ((PyObject) a).cls.lookup(OP_DUNDER[op]);
            if (f instanceof PyFunc) return callFunc((PyFunc) f, a, new Object[] { b }, null);
        }
        if (b instanceof PyObject) {
            String rn = "__r" + OP_DUNDER[op].substring(2);
            Object f = ((PyObject) b).cls.lookup(rn);
            if (f instanceof PyFunc) return callFunc((PyFunc) f, b, new Object[] { a }, null);
        }
        throw err("TypeError", "unsupported operand type(s) for " + OP_SYM[op] + ": '"
            + typeName(a) + "' and '" + typeName(b) + "'");
    }

    private Object setOp(int op, PySet a, PySet b) {
        PySet r = new PySet();
        Vector x = a.items();
        Vector y = b.items();
        switch (op) {
            case PyNode.BOR:
                for (int i = 0; i < x.size(); i++) r.add(x.elementAt(i));
                for (int i = 0; i < y.size(); i++) r.add(y.elementAt(i));
                return r;
            case PyNode.BAND:
                for (int i = 0; i < x.size(); i++) if (b.contains(x.elementAt(i))) r.add(x.elementAt(i));
                return r;
            case PyNode.SUB:
                for (int i = 0; i < x.size(); i++) if (!b.contains(x.elementAt(i))) r.add(x.elementAt(i));
                return r;
            case PyNode.BXOR:
                for (int i = 0; i < x.size(); i++) if (!b.contains(x.elementAt(i))) r.add(x.elementAt(i));
                for (int i = 0; i < y.size(); i++) if (!a.contains(y.elementAt(i))) r.add(y.elementAt(i));
                return r;
            default:
                throw err("TypeError", "unsupported operand type(s) for " + OP_SYM[op] + ": 'set' and 'set'");
        }
    }

    private static String repeat(String s, long n) {
        if (n <= 0 || s.length() == 0) return "";
        StringBuffer sb = new StringBuffer((int) Math.min(s.length() * n, 100000));
        for (long i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    private Object unary(int op, Object a) {
        if (a instanceof BigInt) {
            BigInt x = (BigInt) a;
            if (op == PyNode.NEG) return norm(x.neg());
            if (op == PyNode.POS) return a;
            return norm(x.neg().sub(BigInt.fromLong(1)));                      // ~x = -x - 1
        }
        if (a instanceof Long) {
            long x = ((Long) a).longValue();
            if (op == PyNode.NEG) return x == Long.MIN_VALUE ? norm(BigInt.fromLong(x).neg()) : (Object) mkInt(-x);
            if (op == PyNode.POS) return a;
            return mkInt(~x);
        }
        if (a instanceof Double) {
            if (op == PyNode.NEG) return new Double(-((Double) a).doubleValue());
            if (op == PyNode.POS) return a;
        }
        if (a instanceof Boolean) return unary(op, mkInt(asLong(a)));
        if (a instanceof PyObject) {
            String dn = (op == PyNode.NEG) ? "__neg__" : (op == PyNode.POS) ? "__pos__" : "__invert__";
            Object f = ((PyObject) a).cls.lookup(dn);
            if (f instanceof PyFunc) return callFunc((PyFunc) f, a, new Object[0], null);
        }
        throw err("TypeError", "bad operand type for unary " + (op == PyNode.NEG ? "-" : op == PyNode.POS ? "+" : "~")
            + ": '" + typeName(a) + "'");
    }

    // ---- comparison ----------------------------------------------------

    boolean eqv(Object a, Object b) {
        if (a == b) return true;
        if (a instanceof PyObject) {
            Object f = ((PyObject) a).cls.lookup("__eq__");
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, a, new Object[] { b }, null));
            return false;
        }
        if (b instanceof PyObject) {
            Object f = ((PyObject) b).cls.lookup("__eq__");
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, b, new Object[] { a }, null));
            return false;
        }
        return PyOps.eq(a, b);
    }

    private static final String[] CMP_SYM = { "", "==", "!=", "<", "<=", ">", ">=" };
    private static final String[] CMP_DUNDER = { "", "__eq__", "__ne__", "__lt__", "__le__", "__gt__", "__ge__" };

    private boolean cmp(int op, Object a, Object b) {
        switch (op) {
            case PyNode.EQ:    return eqv(a, b);
            case PyNode.NE:    return !eqv(a, b);
            case PyNode.IS:    return a == b || (a instanceof Long && b instanceof Long && eqv(a, b) && isSmall(a));
            case PyNode.ISNOT: return !cmp(PyNode.IS, a, b);
            case PyNode.IN:    return contains(b, a);
            case PyNode.NOTIN: return !contains(b, a);
            default:           return order(op, a, b);
        }
    }

    private static boolean isSmall(Object o) {
        long v = ((Long) o).longValue();
        return v >= -256 && v < 1024;
    }

    private boolean order(int op, Object a, Object b) {
        if (a instanceof PyObject) {
            Object f = ((PyObject) a).cls.lookup(CMP_DUNDER[op]);
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, a, new Object[] { b }, null));
        }
        if (op == PyNode.LT) return less(a, b);
        if (op == PyNode.GT) return less(b, a);
        if (op == PyNode.LE) return !less(b, a);
        return !less(a, b);                                   // GE
    }

    /** a < b with Python 3 typing rules. */
    boolean less(Object a, Object b) {
        if (a instanceof Long && b instanceof Long) return ((Long) a).longValue() < ((Long) b).longValue();
        if ((a instanceof BigInt || b instanceof BigInt) && isIntLike(a) && isIntLike(b)) return big(a).cmp(big(b)) < 0;
        if (PyOps.isNum(a) && PyOps.isNum(b)) return PyOps.num(a) < PyOps.num(b);
        if (a instanceof String && b instanceof String) return ((String) a).compareTo((String) b) < 0;
        if ((a instanceof PyList && b instanceof PyList) || (a instanceof PyTuple && b instanceof PyTuple)) {
            Vector x = (a instanceof PyList) ? ((PyList) a).v : tupleVec((PyTuple) a);
            Vector y = (b instanceof PyList) ? ((PyList) b).v : tupleVec((PyTuple) b);
            int n = Math.min(x.size(), y.size());
            for (int i = 0; i < n; i++) {
                if (!eqv(x.elementAt(i), y.elementAt(i))) return less(x.elementAt(i), y.elementAt(i));
            }
            return x.size() < y.size();
        }
        if (a instanceof PyObject) {
            Object f = ((PyObject) a).cls.lookup("__lt__");
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, a, new Object[] { b }, null));
        }
        if (b instanceof PyObject) {
            Object f = ((PyObject) b).cls.lookup("__gt__");
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, b, new Object[] { a }, null));
        }
        throw err("TypeError", "'<' not supported between instances of '" + typeName(a) + "' and '" + typeName(b) + "'");
    }

    private static Vector tupleVec(PyTuple t) {
        Vector v = new Vector(t.a.length);
        for (int i = 0; i < t.a.length; i++) v.addElement(t.a[i]);
        return v;
    }

    boolean contains(Object c, Object item) {
        if (c instanceof PyList) {
            Vector v = ((PyList) c).v;
            for (int i = 0; i < v.size(); i++) if (eqv(v.elementAt(i), item)) return true;
            return false;
        }
        if (c instanceof PyTuple) {
            Object[] a = ((PyTuple) c).a;
            for (int i = 0; i < a.length; i++) if (eqv(a[i], item)) return true;
            return false;
        }
        if (c instanceof String) {
            if (!(item instanceof String)) {
                throw err("TypeError", "'in <string>' requires string as left operand, not " + typeName(item));
            }
            return ((String) c).indexOf((String) item) >= 0;
        }
        if (c instanceof PyDict) return ((PyDict) c).containsKey(item);
        if (c instanceof PySet) return ((PySet) c).contains(item);
        if (c instanceof PyRange) {
            PyRange r = (PyRange) c;
            if (!PyOps.isNum(item) || item instanceof Double) {
                if (!(item instanceof Double)) return false;
                double d = ((Double) item).doubleValue();
                if (d != Math.floor(d)) return false;
                item = mkInt((long) d);
            }
            long v = asLong(item);
            if (r.step > 0 ? (v < r.start || v >= r.stop) : (v > r.start || v <= r.stop)) return false;
            return (v - r.start) % r.step == 0;
        }
        if (c instanceof PyObject) {
            Object f = ((PyObject) c).cls.lookup("__contains__");
            if (f instanceof PyFunc) return truthy(callFunc((PyFunc) f, c, new Object[] { item }, null));
            PyIt it = iter(c);
            Object x;
            while ((x = it.next()) != null) if (eqv(x, item)) return true;
            return false;
        }
        throw err("TypeError", "argument of type '" + typeName(c) + "' is not iterable");
    }

    // ======================================================================
    // str() / repr()
    // ======================================================================

    String str(Object o) {
        if (o instanceof String) return (String) o;
        if (o instanceof Long || o instanceof BigInt) return o.toString();
        if (o instanceof Boolean) return ((Boolean) o).booleanValue() ? "True" : "False";
        if (o instanceof Double) return PyFmt.fmtFloat(((Double) o).doubleValue());
        if (o instanceof PyObject) {
            PyObject po = (PyObject) o;
            Object f = po.cls.lookup("__str__");
            if (f instanceof PyFunc) return mustStr(callFunc((PyFunc) f, po, new Object[0], null), "__str__");
            if (po.cls.isException && po.cls.lookup("__repr__") == null) {
                Object args = po.attrs.get("args");
                if (args instanceof PyTuple) {
                    Object[] a = ((PyTuple) args).a;
                    if (a.length == 0) return "";
                    if (a.length == 1) return str(a[0]);
                    return repr(args);
                }
                return "";
            }
        }
        return repr(o);
    }

    private String mustStr(Object r, String what) {
        if (!(r instanceof String)) throw err("TypeError", what + " returned non-string (type " + typeName(r) + ")");
        return (String) r;
    }

    String repr(Object o) {
        if (o instanceof String) return PyFmt.quote((String) o);
        if (o == NONE) return "None";
        if (o instanceof Long || o instanceof Double || o instanceof Boolean || o instanceof BigInt) return str(o);
        if (o instanceof PyList) {
            Vector v = ((PyList) o).v;
            StringBuffer sb = new StringBuffer("[");
            for (int i = 0; i < v.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(repr(v.elementAt(i)));
            }
            return sb.append(']').toString();
        }
        if (o instanceof PyTuple) {
            Object[] a = ((PyTuple) o).a;
            StringBuffer sb = new StringBuffer("(");
            for (int i = 0; i < a.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(repr(a[i]));
            }
            if (a.length == 1) sb.append(',');
            return sb.append(')').toString();
        }
        if (o instanceof PyDict) {
            PyDict d = (PyDict) o;
            StringBuffer sb = new StringBuffer("{");
            for (int i = 0; i < d.order.size(); i++) {
                Object[] e = (Object[]) d.order.elementAt(i);
                if (i > 0) sb.append(", ");
                sb.append(repr(e[0])).append(": ").append(repr(e[1]));
            }
            return sb.append('}').toString();
        }
        if (o instanceof PySet) {
            Vector v = ((PySet) o).items();
            if (v.size() == 0) return "set()";
            StringBuffer sb = new StringBuffer("{");
            for (int i = 0; i < v.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(repr(v.elementAt(i)));
            }
            return sb.append('}').toString();
        }
        if (o instanceof PyObject) {
            PyObject po = (PyObject) o;
            Object f = po.cls.lookup("__repr__");
            if (f instanceof PyFunc) return mustStr(callFunc((PyFunc) f, po, new Object[0], null), "__repr__");
            if (po.cls.isException) {
                Object args = po.attrs.get("args");
                StringBuffer sb = new StringBuffer(po.cls.name).append('(');
                if (args instanceof PyTuple) {
                    Object[] a = ((PyTuple) args).a;
                    for (int i = 0; i < a.length; i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(repr(a[i]));
                    }
                }
                return sb.append(')').toString();
            }
            return "<" + po.cls.name + " object>";
        }
        if (o instanceof PyClass) return "<class '" + ((PyClass) o).name + "'>";
        if (o instanceof PyFunc) return "<function " + ((PyFunc) o).name + ">";
        if (o instanceof PyBound) return "<bound method " + ((PyBound) o).fn.name + ">";
        if (o instanceof PyBuiltin) {
            PyBuiltin b = (PyBuiltin) o;
            return b.isType ? "<class '" + b.name + "'>" : "<built-in function " + b.name + ">";
        }
        if (o instanceof PyBoundBuiltin) return "<built-in method " + ((PyBoundBuiltin) o).name + ">";
        if (o instanceof PyModule) return "<module '" + ((PyModule) o).name + "'>";
        if (o instanceof PyRange) {
            PyRange r = (PyRange) o;
            return "range(" + r.start + ", " + r.stop + (r.step != 1 ? ", " + r.step : "") + ")";
        }
        return String.valueOf(o);
    }
}
