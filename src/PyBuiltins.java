import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

/**
 * Built-in functions, the math / random / time modules and the methods of the
 * built-in types (str, list, dict, set, tuple).
 */
final class PyBuiltins {

    private final PythonInterpreter in;
    private long seed;
    private int gfxColor = 0;

    private static final PyBuiltin NONETYPE = new PyBuiltin(-1, "NoneType", true);
    private static final PyBuiltin FUNCTYPE = new PyBuiltin(-1, "function", true);

    // ---- ids (generated) ---------------------------------------------------
    static final int B_PRINT = 0, B_INPUT = 1, B_LEN = 2, B_RANGE = 3;
    static final int B_ABS = 4, B_MIN = 5, B_MAX = 6, B_SUM = 7;
    static final int B_ROUND = 8, B_POW = 9, B_DIVMOD = 10, B_SORTED = 11;
    static final int B_REVERSED = 12, B_ENUMERATE = 13, B_ZIP = 14, B_MAP = 15;
    static final int B_FILTER = 16, B_ALL = 17, B_ANY = 18, B_CHR = 19;
    static final int B_ORD = 20, B_HEX = 21, B_BIN = 22, B_OCT = 23;
    static final int B_REPR = 24, B_ISINSTANCE = 25, B_ISSUBCLASS = 26, B_HASATTR = 27;
    static final int B_GETATTR = 28, B_SETATTR = 29, B_CALLABLE = 30, B_ID = 31;
    static final int B_HASH = 32, B_ITER = 33, B_NEXT = 34, B_VARS = 35;
    static final int B_DIR = 36, B_FORMAT = 37, B_OBJECT_SETATTR = 38, T_INT = 39;
    static final int T_FLOAT = 40, T_STR = 41, T_BOOL = 42, T_LIST = 43;
    static final int T_TUPLE = 44, T_DICT = 45, T_SET = 46, T_FROZENSET = 47;
    static final int T_TYPE = 48, B_FILE_READ = 49, B_FILE_WRITE = 50, B_FILE_APPEND = 51;
    static final int B_FILE_DELETE = 52, B_FILE_EXISTS = 53, B_FILE_LIST = 54, B_STORAGE_INFO = 55;
    static final int B_GFX_CLEAR = 56, B_GFX_COLOR = 57, B_GFX_RECT = 58, B_GFX_CIRCLE = 59;
    static final int B_GFX_LINE = 60, B_GFX_TEXT = 61, B_GFX_REPAINT = 62, B_GFX_WIDTH = 63;
    static final int B_GFX_HEIGHT = 64, B_GFX_KEY_STATE = 65, B_GFX_KEY_PRESSED = 66, B_GFX_KEY_HELD = 67;
    static final int B_GFX_POINTER_X = 68, B_GFX_POINTER_Y = 69, B_GFX_POINTER_PRESSED = 70, B_GFX_PIXEL = 71;
    static final int B_GFX_CLIP = 72, B_GFX_LOAD_IMAGE = 73, B_GFX_DRAW_IMAGE = 74, B_GFX_TEXT_WIDTH = 75;
    static final int B_GFX_TEXT_HEIGHT = 76, B_GFX_IMAGE_WIDTH = 77, B_GFX_IMAGE_HEIGHT = 78, M_SQRT = 79;
    static final int M_FLOOR = 80, M_CEIL = 81, M_TRUNC = 82, M_SIN = 83;
    static final int M_COS = 84, M_TAN = 85, M_ASIN = 86, M_ACOS = 87;
    static final int M_ATAN = 88, M_ATAN2 = 89, M_EXP = 90, M_LOG = 91;
    static final int M_LOG10 = 92, M_LOG2 = 93, M_POW = 94, M_FABS = 95;
    static final int M_GCD = 96, M_FACTORIAL = 97, M_RADIANS = 98, M_DEGREES = 99;
    static final int M_ISNAN = 100, M_ISINF = 101, M_HYPOT = 102, M_FMOD = 103;
    static final int R_RANDOM = 104, R_RANDINT = 105, R_RANDRANGE = 106, R_CHOICE = 107;
    static final int R_SHUFFLE = 108, R_SEED = 109, R_UNIFORM = 110, R_SAMPLE = 111;
    static final int TM_TIME = 112, TM_SLEEP = 113, TM_PERF_COUNTER = 114;
    // file system / sound / open (added in 3.1)
    static final int B_FILE_READ_BYTES = 120, B_FILE_WRITE_BYTES = 121, B_FILE_LISTDIR = 122, B_FILE_ISDIR = 123;
    static final int B_FILE_SIZE = 124, B_FILE_MKDIR = 125, B_FILE_RENAME = 126, B_FS_ROOTS = 127;
    static final int B_FS_ROOT = 128, B_FS_SET_ROOT = 129, B_OPEN = 130;
    static final int B_SND_LOAD = 140, B_SND_PLAY = 141, B_SND_STOP = 142, B_SND_VOLUME = 143;
    static final int B_SND_BUSY = 144, B_SND_FREE = 145, B_SND_STOP_ALL = 146, B_SND_PAUSE = 147;
    static final int B_SND_RESUME = 148, B_SND_ERROR = 149, B_SND_FORMATS = 150;
    // network (added in 3.1.1; goes through the DASH proxy when needed, see Online)
    static final int B_HTTP_GET = 160, B_HTTP_POST = 161, B_HTTP_REQUEST = 162, B_HTML_TEXT = 163;
    static final int B_URL_ENCODE = 164, B_PROXY = 165;
    // [3.1.1] more graphics (triangle, oval, off-screen images) and 3D
    static final int B_GFX_TRIANGLE = 170, B_GFX_OVAL = 171, B_GFX_NEW_IMAGE = 172, B_GFX_COPY_IMAGE = 173;
    static final int B_GFX_TARGET = 174, B_GFX_FREE_IMAGE = 175;
    static final int B_G3D_RESET = 180, B_G3D_CAMERA = 181, B_G3D_FOV = 182, B_G3D_LIGHT = 183, B_G3D_CUBE = 184;
    static final int B_G3D_BOX = 185, B_G3D_PYRAMID = 186, B_G3D_SPHERE = 187, B_G3D_CYLINDER = 188, B_G3D_PLANE = 189;
    static final int B_G3D_MESH = 190, B_G3D_LOAD_OBJ = 191, B_G3D_MOVE = 192, B_G3D_ROTATE = 193, B_G3D_SCALE = 194;
    static final int B_G3D_COLOR = 195, B_G3D_SHOW = 196, B_G3D_REMOVE = 197, B_G3D_AXES = 198, B_G3D_RENDER = 199;
    static final int B_G3D_PROJECT = 200, B_G3D_TEXTURE = 201;
    // [3.1.2] optional M3G (JSR-184) through M3GBridge
    // [3.1.2] more math
    static final int M_ISQRT = 230, M_COMB = 231, M_PERM = 232, M_LCM = 233, M_SINH = 234, M_COSH = 235, M_TANH = 236;
    static final int M_COPYSIGN = 237, M_ISFINITE = 238, M_FSUM = 239, M_PROD = 240, M_LOG1P = 241, M_EXPM1 = 242;
    static final int B_M3G_AVAILABLE = 220, B_M3G_LOAD = 221, B_M3G_ANIMATE = 222, B_M3G_ROTATE = 223, B_M3G_CAMERA = 224, B_M3G_RENDER = 225;
    // [3.1.1] built-in icons for any script
    static final int B_ICON_LIST = 210, B_ICON_COUNT = 211, B_ICON_NAME = 212, B_ICON_IMAGE = 213, B_ICON_DRAW = 214;

    PyBuiltins(PythonInterpreter in) {
        this.in = in;
        this.seed = System.currentTimeMillis() * 2654435761L + 12345L;
    }

    private void def(String name, int id, boolean isType) {
        in.builtins.put(name, new PyBuiltin(id, name, isType));
    }

    void register() {
        def("print", B_PRINT, false);
        def("input", B_INPUT, false);
        def("len", B_LEN, false);
        def("range", B_RANGE, false);
        def("abs", B_ABS, false);
        def("min", B_MIN, false);
        def("max", B_MAX, false);
        def("sum", B_SUM, false);
        def("round", B_ROUND, false);
        def("pow", B_POW, false);
        def("divmod", B_DIVMOD, false);
        def("sorted", B_SORTED, false);
        def("reversed", B_REVERSED, false);
        def("enumerate", B_ENUMERATE, false);
        def("zip", B_ZIP, false);
        def("map", B_MAP, false);
        def("filter", B_FILTER, false);
        def("all", B_ALL, false);
        def("any", B_ANY, false);
        def("chr", B_CHR, false);
        def("ord", B_ORD, false);
        def("hex", B_HEX, false);
        def("bin", B_BIN, false);
        def("oct", B_OCT, false);
        def("repr", B_REPR, false);
        def("isinstance", B_ISINSTANCE, false);
        def("issubclass", B_ISSUBCLASS, false);
        def("hasattr", B_HASATTR, false);
        def("getattr", B_GETATTR, false);
        def("setattr", B_SETATTR, false);
        def("callable", B_CALLABLE, false);
        def("id", B_ID, false);
        def("hash", B_HASH, false);
        def("iter", B_ITER, false);
        def("next", B_NEXT, false);
        def("vars", B_VARS, false);
        def("dir", B_DIR, false);
        def("format", B_FORMAT, false);
        def("object_setattr", B_OBJECT_SETATTR, false);
        def("int", T_INT, true);
        def("float", T_FLOAT, true);
        def("str", T_STR, true);
        def("bool", T_BOOL, true);
        def("list", T_LIST, true);
        def("tuple", T_TUPLE, true);
        def("dict", T_DICT, true);
        def("set", T_SET, true);
        def("frozenset", T_FROZENSET, true);
        def("type", T_TYPE, true);
        def("file_read", B_FILE_READ, false);
        def("file_write", B_FILE_WRITE, false);
        def("file_append", B_FILE_APPEND, false);
        def("file_delete", B_FILE_DELETE, false);
        def("file_exists", B_FILE_EXISTS, false);
        def("file_list", B_FILE_LIST, false);
        def("storage_info", B_STORAGE_INFO, false);
        def("file_read_bytes", B_FILE_READ_BYTES, false);
        def("file_write_bytes", B_FILE_WRITE_BYTES, false);
        def("file_listdir", B_FILE_LISTDIR, false);
        def("file_isdir", B_FILE_ISDIR, false);
        def("file_size", B_FILE_SIZE, false);
        def("file_mkdir", B_FILE_MKDIR, false);
        def("file_rename", B_FILE_RENAME, false);
        def("fs_roots", B_FS_ROOTS, false);
        def("fs_root", B_FS_ROOT, false);
        def("fs_set_root", B_FS_SET_ROOT, false);
        def("open", B_OPEN, false);
        def("snd_load", B_SND_LOAD, false);
        def("snd_play", B_SND_PLAY, false);
        def("snd_stop", B_SND_STOP, false);
        def("snd_volume", B_SND_VOLUME, false);
        def("snd_busy", B_SND_BUSY, false);
        def("snd_free", B_SND_FREE, false);
        def("snd_stop_all", B_SND_STOP_ALL, false);
        def("snd_pause", B_SND_PAUSE, false);
        def("snd_resume", B_SND_RESUME, false);
        def("snd_error", B_SND_ERROR, false);
        def("snd_formats", B_SND_FORMATS, false);
        def("http_get", B_HTTP_GET, false);
        def("http_post", B_HTTP_POST, false);
        def("http_request", B_HTTP_REQUEST, false);
        def("html_to_text", B_HTML_TEXT, false);
        def("url_encode", B_URL_ENCODE, false);
        def("gfx_triangle", B_GFX_TRIANGLE, false);
        def("gfx_oval", B_GFX_OVAL, false);
        def("gfx_new_image", B_GFX_NEW_IMAGE, false);
        def("gfx_copy_image", B_GFX_COPY_IMAGE, false);
        def("gfx_target", B_GFX_TARGET, false);
        def("gfx_free_image", B_GFX_FREE_IMAGE, false);
        def("icon_list", B_ICON_LIST, false);
        def("icon_count", B_ICON_COUNT, false);
        def("icon_name", B_ICON_NAME, false);
        def("icon_image", B_ICON_IMAGE, false);
        def("icon_draw", B_ICON_DRAW, false);
        def("g3d_reset", B_G3D_RESET, false);
        def("g3d_camera", B_G3D_CAMERA, false);
        def("g3d_fov", B_G3D_FOV, false);
        def("g3d_light", B_G3D_LIGHT, false);
        def("g3d_cube", B_G3D_CUBE, false);
        def("g3d_box", B_G3D_BOX, false);
        def("g3d_pyramid", B_G3D_PYRAMID, false);
        def("g3d_sphere", B_G3D_SPHERE, false);
        def("g3d_cylinder", B_G3D_CYLINDER, false);
        def("g3d_plane", B_G3D_PLANE, false);
        def("g3d_mesh", B_G3D_MESH, false);
        def("g3d_load_obj", B_G3D_LOAD_OBJ, false);
        def("g3d_move", B_G3D_MOVE, false);
        def("g3d_rotate", B_G3D_ROTATE, false);
        def("g3d_scale", B_G3D_SCALE, false);
        def("g3d_color", B_G3D_COLOR, false);
        def("g3d_show", B_G3D_SHOW, false);
        def("g3d_remove", B_G3D_REMOVE, false);
        def("g3d_axes", B_G3D_AXES, false);
        def("g3d_render", B_G3D_RENDER, false);
        def("g3d_project", B_G3D_PROJECT, false);
        def("g3d_texture", B_G3D_TEXTURE, false);
        def("m3g_available", B_M3G_AVAILABLE, false);
        def("m3g_load", B_M3G_LOAD, false);
        def("m3g_animate", B_M3G_ANIMATE, false);
        def("m3g_rotate", B_M3G_ROTATE, false);
        def("m3g_camera", B_M3G_CAMERA, false);
        def("m3g_render", B_M3G_RENDER, false);
        def("net_proxy", B_PROXY, false);
        def("gfx_clear", B_GFX_CLEAR, false);
        def("gfx_color", B_GFX_COLOR, false);
        def("gfx_rect", B_GFX_RECT, false);
        def("gfx_circle", B_GFX_CIRCLE, false);
        def("gfx_line", B_GFX_LINE, false);
        def("gfx_text", B_GFX_TEXT, false);
        def("gfx_repaint", B_GFX_REPAINT, false);
        def("gfx_width", B_GFX_WIDTH, false);
        def("gfx_height", B_GFX_HEIGHT, false);
        def("gfx_key_state", B_GFX_KEY_STATE, false);
        def("gfx_key_pressed", B_GFX_KEY_PRESSED, false);
        def("gfx_key_held", B_GFX_KEY_HELD, false);
        def("gfx_pointer_x", B_GFX_POINTER_X, false);
        def("gfx_pointer_y", B_GFX_POINTER_Y, false);
        def("gfx_pointer_pressed", B_GFX_POINTER_PRESSED, false);
        def("gfx_pixel", B_GFX_PIXEL, false);
        def("gfx_clip", B_GFX_CLIP, false);
        def("gfx_load_image", B_GFX_LOAD_IMAGE, false);
        def("gfx_draw_image", B_GFX_DRAW_IMAGE, false);
        def("gfx_text_width", B_GFX_TEXT_WIDTH, false);
        def("gfx_text_height", B_GFX_TEXT_HEIGHT, false);
        def("gfx_image_width", B_GFX_IMAGE_WIDTH, false);
        def("gfx_image_height", B_GFX_IMAGE_HEIGHT, false);
    }

    /** Canvas / GameCanvas constants with their real MIDP values. */
    void registerConstants() {
        PyModule c = new PyModule("Canvas");
        c.attrs.put("UP", L(1));
        c.attrs.put("LEFT", L(2));
        c.attrs.put("RIGHT", L(5));
        c.attrs.put("DOWN", L(6));
        c.attrs.put("FIRE", L(8));
        c.attrs.put("GAME_A", L(9));
        c.attrs.put("GAME_B", L(10));
        c.attrs.put("GAME_C", L(11));
        c.attrs.put("GAME_D", L(12));
        for (int i = 0; i <= 9; i++) c.attrs.put("KEY_NUM" + i, L(48 + i));
        c.attrs.put("KEY_STAR", L(42));
        c.attrs.put("KEY_POUND", L(35));
        in.builtins.put("Canvas", c);
        // object.__setattr__(self, name, value): raw store used inside a custom __setattr__
        Object raw = in.builtins.get("object_setattr");
        in.builtins.remove("object_setattr");
        ((PyClass) in.builtins.get("object")).attrs.put("__setattr__", raw);

        PyModule gc = new PyModule("GameCanvas");
        gc.attrs.put("UP_PRESSED", L(1 << 1));
        gc.attrs.put("LEFT_PRESSED", L(1 << 2));
        gc.attrs.put("RIGHT_PRESSED", L(1 << 5));
        gc.attrs.put("DOWN_PRESSED", L(1 << 6));
        gc.attrs.put("FIRE_PRESSED", L(1 << 8));
        gc.attrs.put("GAME_A_PRESSED", L(1 << 9));
        gc.attrs.put("GAME_B_PRESSED", L(1 << 10));
        gc.attrs.put("GAME_C_PRESSED", L(1 << 11));
        gc.attrs.put("GAME_D_PRESSED", L(1 << 12));
        in.builtins.put("GameCanvas", gc);
    }

    private void modFn(PyModule m, String name, int id) {
        m.attrs.put(name, new PyBuiltin(id, name, false));
    }

    PyModule makeModule(String name) {
        if (name.equals("math")) {
            PyModule m = new PyModule("math");
            modFn(m, "sqrt", M_SQRT);
            modFn(m, "floor", M_FLOOR);
            modFn(m, "ceil", M_CEIL);
            modFn(m, "trunc", M_TRUNC);
            modFn(m, "sin", M_SIN);
            modFn(m, "cos", M_COS);
            modFn(m, "tan", M_TAN);
            modFn(m, "asin", M_ASIN);
            modFn(m, "acos", M_ACOS);
            modFn(m, "atan", M_ATAN);
            modFn(m, "atan2", M_ATAN2);
            modFn(m, "exp", M_EXP);
            modFn(m, "log", M_LOG);
            modFn(m, "log10", M_LOG10);
            modFn(m, "log2", M_LOG2);
            modFn(m, "pow", M_POW);
            modFn(m, "fabs", M_FABS);
            modFn(m, "gcd", M_GCD);
            modFn(m, "factorial", M_FACTORIAL);
            modFn(m, "radians", M_RADIANS);
            modFn(m, "degrees", M_DEGREES);
            modFn(m, "isnan", M_ISNAN);
            modFn(m, "isinf", M_ISINF);
            modFn(m, "hypot", M_HYPOT);
            modFn(m, "fmod", M_FMOD);
            modFn(m, "isqrt", M_ISQRT);
            modFn(m, "comb", M_COMB);
            modFn(m, "perm", M_PERM);
            modFn(m, "lcm", M_LCM);
            modFn(m, "sinh", M_SINH);
            modFn(m, "cosh", M_COSH);
            modFn(m, "tanh", M_TANH);
            modFn(m, "copysign", M_COPYSIGN);
            modFn(m, "isfinite", M_ISFINITE);
            modFn(m, "fsum", M_FSUM);
            modFn(m, "prod", M_PROD);
            modFn(m, "log1p", M_LOG1P);
            modFn(m, "expm1", M_EXPM1);
            m.attrs.put("pi", new Double(PyMath.PI));
            m.attrs.put("e", new Double(Math.E));
            m.attrs.put("tau", new Double(2 * PyMath.PI));
            m.attrs.put("inf", new Double(Double.POSITIVE_INFINITY));
            m.attrs.put("nan", new Double(Double.NaN));
            return m;
        }
        if (name.equals("random")) {
            PyModule m = new PyModule("random");
            modFn(m, "random", R_RANDOM);
            modFn(m, "randint", R_RANDINT);
            modFn(m, "randrange", R_RANDRANGE);
            modFn(m, "choice", R_CHOICE);
            modFn(m, "shuffle", R_SHUFFLE);
            modFn(m, "seed", R_SEED);
            modFn(m, "uniform", R_UNIFORM);
            modFn(m, "sample", R_SAMPLE);
            return m;
        }
        if (name.equals("time")) {
            PyModule m = new PyModule("time");
            modFn(m, "time", TM_TIME);
            modFn(m, "sleep", TM_SLEEP);
            modFn(m, "perf_counter", TM_PERF_COUNTER);
            return m;
        }
        return null;
    }

    // ---- small helpers -------------------------------------------------------

    private PyError err(String c, String m) { return in.err(c, m); }

    private String str(Object o) { return in.str(o); }

    private void need(Object[] a, int n, String fn) {
        if (a.length < n) {
            throw err("TypeError", fn + "() takes at least " + n + " argument" + (n == 1 ? "" : "s") + " (" + a.length + " given)");
        }
    }

    private void atMost(Object[] a, int n, String fn) {
        if (a.length > n) {
            throw err("TypeError", fn + "() takes at most " + n + " argument" + (n == 1 ? "" : "s") + " (" + a.length + " given)");
        }
    }

    /** Strict integer argument (int or bool). */
    private long intArg(Object o) {
        if (o instanceof Long) return ((Long) o).longValue();
        if (o instanceof Boolean) return ((Boolean) o).booleanValue() ? 1 : 0;
        if (o instanceof BigInt) throw err("OverflowError", "Python int too large to convert to a 64-bit value");
        throw err("TypeError", "'" + PythonInterpreter.typeName(o) + "' object cannot be interpreted as an integer");
    }

    /** Lenient integer argument: floats are truncated (convenient for gfx_* coordinates). */
    private long intVal(Object o) {
        if (o instanceof Double) {
            double d = ((Double) o).doubleValue();
            if (d != d) throw err("ValueError", "cannot convert float NaN to integer");
            return (long) d;
        }
        return intArg(o);
    }

    private double dbl(Object o) {
        if (PyOps.isNum(o)) return PyOps.num(o);
        throw err("TypeError", "must be real number, not " + PythonInterpreter.typeName(o));
    }

    private Object kwGet(Hashtable kw, String k) { return kw == null ? null : kw.get(k); }

    private static Long L(long v) { return PythonInterpreter.mkInt(v); }

    private static Boolean B(boolean b) { return b ? Boolean.TRUE : Boolean.FALSE; }

    private Object newList(Vector v) { return new PyList(v); }

    // ======================================================================
    // Built-in functions
    // ======================================================================

    Object callBuiltin(PyBuiltin b, Object[] a, Hashtable kw) {
        switch (b.id) {
            case B_PRINT:      return doPrint(a, kw);
            case B_INPUT: {
                in.flushPrint();
                String r = in.out.onInput(a.length > 0 ? str(a[0]) : "");
                return r == null ? "" : r;
            }
            case B_LEN:        need(a, 1, "len"); return len(a[0]);
            case B_RANGE:      return doRange(a);
            case B_ABS:        need(a, 1, "abs"); return abs(a[0]);
            case B_MIN:        return minMax(a, kw, false);
            case B_MAX:        return minMax(a, kw, true);
            case B_SUM: {
                need(a, 1, "sum");
                Object acc = a.length > 1 ? a[1] : L(0);
                Vector v = in.toVec(a[0]);
                for (int i = 0; i < v.size(); i++) acc = in.binop(PyNode.ADD, acc, v.elementAt(i));
                return acc;
            }
            case B_ROUND:      need(a, 1, "round"); return round(a);
            case B_POW:        return pow(a);
            case B_DIVMOD: {
                need(a, 2, "divmod");
                return new PyTuple(new Object[] { in.binop(PyNode.FDIV, a[0], a[1]), in.binop(PyNode.MOD, a[0], a[1]) });
            }
            case B_SORTED: {
                need(a, 1, "sorted");
                Vector v = in.toVec(a[0]);
                sortVec(v, kwGet(kw, "key"), in.truthy(orFalse(kwGet(kw, "reverse"))));
                return newList(v);
            }
            case B_REVERSED: {
                need(a, 1, "reversed");
                Vector v = in.toVec(a[0]);
                Vector r = new Vector(v.size());
                for (int i = v.size() - 1; i >= 0; i--) r.addElement(v.elementAt(i));
                return newList(r);
            }
            case B_ENUMERATE: {
                need(a, 1, "enumerate");
                long start = a.length > 1 ? intArg(a[1]) : 0;
                Object sk = kwGet(kw, "start");
                if (sk != null) start = intArg(sk);
                Vector v = in.toVec(a[0]);
                Vector r = new Vector(v.size());
                for (int i = 0; i < v.size(); i++) r.addElement(new PyTuple(new Object[] { L(start + i), v.elementAt(i) }));
                return newList(r);
            }
            case B_ZIP: {
                Vector[] vs = new Vector[a.length];
                int n = Integer.MAX_VALUE;
                for (int i = 0; i < a.length; i++) {
                    vs[i] = in.toVec(a[i]);
                    n = Math.min(n, vs[i].size());
                }
                if (a.length == 0) n = 0;
                Vector r = new Vector();
                for (int k = 0; k < n; k++) {
                    Object[] t = new Object[a.length];
                    for (int i = 0; i < a.length; i++) t[i] = vs[i].elementAt(k);
                    r.addElement(new PyTuple(t));
                }
                return newList(r);
            }
            case B_MAP: {
                need(a, 2, "map");
                Vector[] vs = new Vector[a.length - 1];
                int n = Integer.MAX_VALUE;
                for (int i = 1; i < a.length; i++) {
                    vs[i - 1] = in.toVec(a[i]);
                    n = Math.min(n, vs[i - 1].size());
                }
                Vector r = new Vector();
                for (int k = 0; k < n; k++) {
                    Object[] args = new Object[vs.length];
                    for (int i = 0; i < vs.length; i++) args[i] = vs[i].elementAt(k);
                    r.addElement(in.call(a[0], args, null));
                }
                return newList(r);
            }
            case B_FILTER: {
                need(a, 2, "filter");
                Vector v = in.toVec(a[1]);
                Vector r = new Vector();
                for (int i = 0; i < v.size(); i++) {
                    Object x = v.elementAt(i);
                    boolean keep = (a[0] == PyNone.NONE) ? in.truthy(x) : in.truthy(in.call(a[0], new Object[] { x }, null));
                    if (keep) r.addElement(x);
                }
                return newList(r);
            }
            case B_ALL: {
                need(a, 1, "all");
                PyIt it = in.iter(a[0]);
                Object x;
                while ((x = it.next()) != null) if (!in.truthy(x)) return Boolean.FALSE;
                return Boolean.TRUE;
            }
            case B_ANY: {
                need(a, 1, "any");
                PyIt it = in.iter(a[0]);
                Object x;
                while ((x = it.next()) != null) if (in.truthy(x)) return Boolean.TRUE;
                return Boolean.FALSE;
            }
            case B_CHR: {
                need(a, 1, "chr");
                long c = intArg(a[0]);
                if (c < 0 || c > 0xFFFF) throw err("ValueError", "chr() arg not in range(0x10000)");
                return String.valueOf((char) c);
            }
            case B_ORD: {
                need(a, 1, "ord");
                if (!(a[0] instanceof String) || ((String) a[0]).length() != 1) {
                    throw err("TypeError", "ord() expected a character");
                }
                return L(((String) a[0]).charAt(0));
            }
            case B_HEX:        need(a, 1, "hex"); return radixStr(a[0], 16, "0x");
            case B_BIN:        need(a, 1, "bin"); return radixStr(a[0], 2, "0b");
            case B_OCT:        need(a, 1, "oct"); return radixStr(a[0], 8, "0o");
            case B_REPR:       need(a, 1, "repr"); return in.repr(a[0]);
            case B_ISINSTANCE: need(a, 2, "isinstance"); return B(isInstance(a[0], a[1]));
            case B_ISSUBCLASS: need(a, 2, "issubclass"); return B(isSubclass(a[0], a[1]));
            case B_HASATTR: {
                need(a, 2, "hasattr");
                try {
                    in.getAttr(a[0], str(a[1]));
                    return Boolean.TRUE;
                } catch (PyError e) {
                    if (e.exc.cls.name.equals("AttributeError")) return Boolean.FALSE;
                    throw e;
                }
            }
            case B_GETATTR: {
                need(a, 2, "getattr");
                try {
                    return in.getAttr(a[0], str(a[1]));
                } catch (PyError e) {
                    if (a.length > 2 && e.exc.cls.name.equals("AttributeError")) return a[2];
                    throw e;
                }
            }
            case B_SETATTR: {
                need(a, 3, "setattr");
                in.setAttr(a[0], str(a[1]), a[2]);          // honours a class-defined __setattr__
                return PythonInterpreter.NONE;
            }
            case B_OBJECT_SETATTR: {
                need(a, 3, "object.__setattr__");
                if (!(a[0] instanceof PyObject)) throw err("TypeError", "object.__setattr__ needs an instance");
                ((PyObject) a[0]).attrs.put(str(a[1]), a[2]);   // raw store, skips the hook
                return PythonInterpreter.NONE;
            }
            case B_CALLABLE: {
                need(a, 1, "callable");
                Object o = a[0];
                boolean c = o instanceof PyFunc || o instanceof PyBuiltin || o instanceof PyBound
                    || o instanceof PyBoundBuiltin || o instanceof PyClass
                    || (o instanceof PyObject && ((PyObject) o).cls.lookup("__call__") != null);
                return B(c);
            }
            case B_ID:         need(a, 1, "id"); return L(System.identityHashCode(a[0]));
            case B_HASH:       need(a, 1, "hash"); return L(PyOps.hash(a[0]));
            case B_ITER: {
                need(a, 1, "iter");
                if (a[0] instanceof PyIt) return a[0];
                return new VecIt(in.toVec(a[0]));
            }
            case B_NEXT: {
                need(a, 1, "next");
                if (!(a[0] instanceof PyIt)) throw err("TypeError", "'" + PythonInterpreter.typeName(a[0]) + "' object is not an iterator");
                Object x = ((PyIt) a[0]).next();
                if (x != null) return x;
                if (a.length > 1) return a[1];
                throw err("StopIteration", "");
            }
            case B_VARS: {
                need(a, 1, "vars");
                return in.getAttr(a[0], "__dict__");
            }
            case B_DIR:        return dir(a.length > 0 ? a[0] : null);
            case B_FORMAT:     need(a, 1, "format"); return PyFmt.format(in, a[0], a.length > 1 ? str(a[1]) : "");

            // ---- type constructors ----
            case T_INT:        return toInt(a);
            case T_FLOAT:      return toFloat(a);
            case T_STR:        return a.length == 0 ? "" : str(a[0]);
            case T_BOOL:       return B(a.length > 0 && in.truthy(a[0]));
            case T_LIST:       return newList(a.length == 0 ? new Vector() : in.toVec(a[0]));
            case T_TUPLE:      return a.length == 0 ? PyTuple.EMPTY : new PyTuple(PythonInterpreter.toArr(in.toVec(a[0])));
            case T_DICT:       return makeDict(a, kw);
            case T_SET:
            case T_FROZENSET: {
                PySet s = new PySet();
                if (a.length > 0) {
                    Vector v = in.toVec(a[0]);
                    for (int i = 0; i < v.size(); i++) s.add(v.elementAt(i));
                }
                return s;
            }
            case T_TYPE: {
                if (a.length != 1) throw err("TypeError", "type() takes 1 argument");
                return typeOf(a[0]);
            }

            // ---- files ----
            case B_FILE_READ: {
                need(a, 1, "file_read");
                String name = str(a[0]);
                String s = files().readFile(name);
                if (s == null) throw err("IOError", "cannot read '" + name + "'");
                return s;
            }
            case B_FILE_WRITE: {
                need(a, 2, "file_write");
                return files().writeFile(str(a[0]), str(a[1]));
            }
            case B_FILE_APPEND: {
                need(a, 2, "file_append");
                return files().appendToFile(str(a[0]), str(a[1]));
            }
            case B_FILE_DELETE: need(a, 1, "file_delete"); return files().deleteFile(str(a[0]));
            case B_FILE_EXISTS: need(a, 1, "file_exists"); return B(files().fileExists(str(a[0])));
            case B_FILE_LIST: {
                String[] names = files().listPyFiles();
                Vector v = new Vector();
                for (int i = 0; i < names.length; i++) v.addElement(names[i]);
                return newList(v);
            }
            case B_STORAGE_INFO: return files().getStorageInfo();

            // ---- file system (3.1) ----
            case B_FILE_READ_BYTES: {                 // file_read_bytes(name, offset=0, count=-1)
                need(a, 1, "file_read_bytes");
                long off = a.length > 1 ? intArg(a[1]) : 0;
                int cnt = a.length > 2 ? (int) intArg(a[2]) : -1;
                byte[] d = files().readRange(str(a[0]), off, cnt);
                if (d == null) throw err("IOError", "cannot read '" + str(a[0]) + "'");
                Vector v = new Vector(d.length);
                for (int i = 0; i < d.length; i++) v.addElement(L(d[i] & 255));
                return newList(v);
            }
            case B_FILE_WRITE_BYTES: {                // file_write_bytes(name, data, append=False)
                need(a, 2, "file_write_bytes");
                Vector v = in.toVec(a[1]);
                byte[] d = new byte[v.size()];
                for (int i = 0; i < d.length; i++) d[i] = (byte) intArg(v.elementAt(i));
                boolean app = a.length > 2 && in.truthy(a[2]);
                return app ? files().appendBytes(str(a[0]), d) : files().writeBytes(str(a[0]), d);
            }
            case B_FILE_LISTDIR: {
                String path = a.length > 0 ? str(a[0]) : "";
                String[] names = files().listDir(path);
                if (names == null) throw err("IOError", "not a folder: '" + path + "'");
                Vector v = new Vector();
                for (int i = 0; i < names.length; i++) v.addElement(names[i]);
                return newList(v);
            }
            case B_FILE_ISDIR: need(a, 1, "file_isdir"); return B(files().isDir(str(a[0])));
            case B_FILE_SIZE: need(a, 1, "file_size"); return L(files().fileSize(str(a[0])));
            case B_FILE_MKDIR: need(a, 1, "file_mkdir"); return files().makeDir(str(a[0]));
            case B_FILE_RENAME: need(a, 2, "file_rename"); return files().rename(str(a[0]), str(a[1]));
            case B_FS_ROOTS: {
                String[] roots = files().listRoots();
                Vector v = new Vector();
                for (int i = 0; i < roots.length; i++) v.addElement(roots[i]);
                return newList(v);
            }
            case B_FS_ROOT: {
                String r = files().getBaseDir();
                return r == null ? "" : r;
            }
            case B_FS_SET_ROOT: need(a, 1, "fs_set_root"); return files().setBaseDir(str(a[0]));
            case B_OPEN: {
                PyModule io = in.importModule("_pyio");
                return in.call(io.attrs.get("open_file"), a, kw);
            }

            // ---- sound (3.1) ----
            case B_SND_LOAD: need(a, 1, "snd_load"); return L(in.needSound().load(str(a[0])));
            case B_SND_PLAY: {
                need(a, 1, "snd_play");
                int loops = a.length > 1 ? (int) intVal(a[1]) : 0;
                return B(in.needSound().play((int) intVal(a[0]), loops));
            }
            case B_SND_STOP: need(a, 1, "snd_stop"); in.needSound().stop((int) intVal(a[0])); return PythonInterpreter.NONE;
            case B_SND_PAUSE: need(a, 1, "snd_pause"); in.needSound().pause((int) intVal(a[0])); return PythonInterpreter.NONE;
            case B_SND_RESUME: need(a, 1, "snd_resume"); in.needSound().resume((int) intVal(a[0])); return PythonInterpreter.NONE;
            case B_SND_VOLUME: {
                need(a, 2, "snd_volume");
                in.needSound().setVolume((int) intVal(a[0]), (int) intVal(a[1]));
                return PythonInterpreter.NONE;
            }
            case B_SND_BUSY: need(a, 1, "snd_busy"); return B(in.needSound().isPlaying((int) intVal(a[0])));
            case B_SND_FREE: need(a, 1, "snd_free"); in.needSound().free((int) intVal(a[0])); return PythonInterpreter.NONE;
            case B_SND_STOP_ALL: in.needSound().stopAll(); return PythonInterpreter.NONE;
            case B_SND_ERROR: return in.needSound().lastError();
            case B_SND_FORMATS: {
                String[] f = in.needSound().formats();
                Vector v = new Vector();
                for (int i = 0; i < f.length; i++) v.addElement(f[i]);
                return newList(v);
            }

            case B_HTTP_GET: {                        // http_get(url, headers=None) -> text
                need(a, 1, "http_get");
                Online.Resp r = net("GET", str(a[0]), null, null, a.length > 1 ? a[1] : null);
                if (r.status >= 400) throw err("IOError", "HTTP " + r.status + " for " + str(a[0]));
                return r.text();
            }
            case B_HTTP_POST: {                       // http_post(url, data, content_type=None, headers=None) -> text
                need(a, 2, "http_post");
                String ct = a.length > 2 && a[2] != NONE_REF() ? str(a[2]) : null;
                if (ct == null && a[1] instanceof PyDict) ct = "application/x-www-form-urlencoded";
                Online.Resp r = net("POST", str(a[0]), body(a[1]), ct, a.length > 3 ? a[3] : null);
                if (r.status >= 400) throw err("IOError", "HTTP " + r.status + " for " + str(a[0]));
                return r.text();
            }
            case B_HTTP_REQUEST: {                    // http_request(method, url, data=None, headers=None, content_type=None) -> (status, text, type)
                need(a, 2, "http_request");
                byte[] bd = a.length > 2 && a[2] != NONE_REF() ? body(a[2]) : null;
                String ct = a.length > 4 && a[4] != NONE_REF() ? str(a[4]) : (a.length > 2 && a[2] instanceof PyDict ? "application/x-www-form-urlencoded" : null);
                Online.Resp r = net(str(a[0]).toUpperCase(), str(a[1]), bd, ct, a.length > 3 ? a[3] : null);
                return new PyTuple(new Object[] { L(r.status), r.text(), r.type });
            }
            case B_HTML_TEXT: need(a, 1, "html_to_text"); return Online.htmlToText(str(a[0]));
            case B_URL_ENCODE: {                      // url_encode("a b") or url_encode({"k": "v"})
                need(a, 1, "url_encode");
                if (a[0] instanceof PyDict) return form((PyDict) a[0]);
                return Online.urlEncode(str(a[0]));
            }
            case B_PROXY: {                           // net_proxy() -> mode; net_proxy("always"/"auto"/"off")
                if (a.length > 0) {
                    String m = str(a[0]).toLowerCase();
                    Online.proxyMode = m.equals("always") ? Online.PROXY_ALWAYS : m.equals("off") ? Online.PROXY_OFF : Online.PROXY_AUTO;
                }
                return Online.proxyMode == Online.PROXY_ALWAYS ? "always" : Online.proxyMode == Online.PROXY_OFF ? "off" : "auto";
            }

            default:
                if (b.id >= B_GFX_CLEAR && b.id <= B_GFX_IMAGE_HEIGHT) return gfxCall(b.id, a);
                if (b.id >= B_GFX_TRIANGLE && b.id <= B_G3D_TEXTURE) return gfx3Call(b.id, a);
                if (b.id >= B_ICON_LIST && b.id <= B_ICON_DRAW) return iconCall(b.id, a);
                if (b.id >= B_M3G_AVAILABLE && b.id <= B_M3G_RENDER) return m3gCall(b.id, a);
                if (b.id >= M_SQRT && b.id <= M_FMOD) return mathCall(b.id, a);
                if (b.id >= M_ISQRT && b.id <= M_EXPM1) return mathCall2(b.id, a);
                if (b.id >= R_RANDOM && b.id <= R_SAMPLE) return randomCall(b.id, a);
                if (b.id >= TM_TIME && b.id <= TM_PERF_COUNTER) return timeCall(b.id, a);
                throw err("TypeError", "'" + b.name + "' cannot be called");
        }
    }

    // ======================================================================
    // [3.1.1] triangle / oval / off-screen images, and g3d_* (3D, see Soft3D)
    // ======================================================================

    // ---- [3.1.1] icon_* ----

    /** icon number from a name ("play") or an index; throws ValueError for unknown icons. */
    private int iconArg(Object o) {
        int id;
        if (o instanceof String) id = Theme.iconId((String) o);
        else id = (int) intVal(o);
        if (id < 0 || id >= Theme.iconCount()) throw err("ValueError", "unknown icon: " + str(o) + " (see icon_list())");
        return id;
    }

    private Object iconCall(int id, Object[] a) {
        switch (id) {
            case B_ICON_LIST: {                       // icon_list() -> ["python", "edit", ...]
                Vector v = new Vector();
                for (int i = 0; i < Theme.iconCount(); i++) v.addElement(Theme.iconName(i));
                return new PyList(v);
            }
            case B_ICON_COUNT: return L(Theme.iconCount());
            case B_ICON_NAME: {                       // icon_name(index) -> "play"
                need(a, 1, "icon_name");
                String n = Theme.iconName((int) intVal(a[0]));
                if (n == null) throw err("IndexError", "icon index out of range");
                return n;
            }
            case B_ICON_IMAGE: {                      // icon_image(name, size=24, color=0xFFFFFF) -> image id
                need(a, 1, "icon_image");
                int size = a.length > 1 ? (int) intVal(a[1]) : 24;
                int color = a.length > 2 ? (int) intVal(a[2]) : 0xFFFFFF;
                int img = in.needGfx().iconImage(iconArg(a[0]), size, color);
                if (img < 0) throw err("MemoryError", "cannot create the icon image");
                return L(img);
            }
            default: {                                // icon_draw(name, x, y, size=24, color=0xFFFFFF)
                need(a, 3, "icon_draw");
                PythonInterpreter.GfxHost g = in.needGfx();
                int size = a.length > 3 ? (int) intVal(a[3]) : 24;
                int color = a.length > 4 ? (int) intVal(a[4]) : 0xFFFFFF;
                int img = g.iconImage(iconArg(a[0]), size, color);
                if (img < 0) throw err("MemoryError", "cannot create the icon image");
                g.drawImage(img, (int) intVal(a[1]), (int) intVal(a[2]));
                return PythonInterpreter.NONE;
            }
        }
    }

    // ---- [3.1.2] m3g_* (optional: needs M3GBridge in the JAR and M3G on the phone) ----

    private M3GHost m3gHost;
    private boolean m3gTried = false;

    private M3GHost m3g() {
        if (!m3gTried) {
            m3gTried = true;
            try {
                M3GHost h = (M3GHost) Class.forName("M3GBridge").newInstance();
                if (h.available()) m3gHost = h;
            } catch (Throwable t) {
                m3gHost = null;                        // bridge not in the JAR, or the phone has no M3G
            }
        }
        return m3gHost;
    }

    private Object m3gCall(int id, Object[] a) {
        M3GHost h = m3g();
        if (id == B_M3G_AVAILABLE) return B(h != null);
        if (h == null) throw err("RuntimeError", "M3G is not available (the phone has no JSR-184, or M3GBridge is not in this build). Use g3d_*.");
        try {
            switch (id) {
                case B_M3G_LOAD: {                    // m3g_load(path) -> world; '/name.m3g' reads from the JAR
                    need(a, 1, "m3g_load");
                    String path = str(a[0]);
                    byte[] data = null;
                    if (path.startsWith("/")) {
                        java.io.InputStream is = getClass().getResourceAsStream(path);
                        if (is != null) {
                            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                            byte[] buf = new byte[1024];
                            int n;
                            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
                            is.close();
                            data = bo.toByteArray();
                        }
                    } else {
                        data = files().readBytes(path);
                    }
                    if (data == null) throw err("IOError", "cannot read " + path);
                    return L(h.load(data));
                }
                case B_M3G_ANIMATE: need(a, 2, "m3g_animate"); h.animate((int) intVal(a[0]), (int) intVal(a[1])); return PythonInterpreter.NONE;
                case B_M3G_ROTATE: need(a, 5, "m3g_rotate"); h.rotate((int) intVal(a[0]), f(a[1]), f(a[2]), f(a[3]), f(a[4])); return PythonInterpreter.NONE;
                case B_M3G_CAMERA: need(a, 4, "m3g_camera"); h.camera((int) intVal(a[0]), f(a[1]), f(a[2]), f(a[3])); return PythonInterpreter.NONE;
                default:                              // m3g_render(world)
                    need(a, 1, "m3g_render");
                    h.render((int) intVal(a[0]), in.needGfx().graphics());
                    return PythonInterpreter.NONE;
            }
        } catch (PyError e) {
            throw e;
        } catch (Throwable t) {
            throw err("RuntimeError", "M3G error: " + t);
        }
    }

    private Soft3D s3d;

    private Soft3D scene() {
        if (s3d == null) s3d = new Soft3D();
        return s3d;
    }

    private float f(Object o) { return (float) dbl(o); }

    private Soft3D.Obj obj3(Object id) {
        Soft3D.Obj o = scene().get((int) intVal(id));
        if (o == null) throw err("ValueError", "no such 3D object: " + str(id));
        return o;
    }

    private float[] triple(Object[] a, int from, float dflt) {
        float x = a.length > from ? f(a[from]) : dflt;
        float y = a.length > from + 1 ? f(a[from + 1]) : x;
        float z = a.length > from + 2 ? f(a[from + 2]) : y;
        return new float[] { x, y, z };
    }

    private Object gfx3Call(int id, Object[] a) {
        Object none = PythonInterpreter.NONE;
        if (id < B_G3D_RESET) {
            PythonInterpreter.GfxHost g = in.needGfx();
            switch (id) {
                case B_GFX_TRIANGLE: {
                    need(a, 6, "gfx_triangle");
                    int x1 = (int) intVal(a[0]), y1 = (int) intVal(a[1]), x2 = (int) intVal(a[2]), y2 = (int) intVal(a[3]);
                    int x3 = (int) intVal(a[4]), y3 = (int) intVal(a[5]);
                    if (a.length < 7 || in.truthy(a[6])) g.fillTriangle(x1, y1, x2, y2, x3, y3);
                    else { g.drawLine(x1, y1, x2, y2); g.drawLine(x2, y2, x3, y3); g.drawLine(x3, y3, x1, y1); }
                    return none;
                }
                case B_GFX_OVAL: {                 // gfx_oval(x, y, w, h, fill=True): ellipse in a box
                    need(a, 4, "gfx_oval");
                    int x = (int) intVal(a[0]), y = (int) intVal(a[1]), w = (int) intVal(a[2]), h = (int) intVal(a[3]);
                    if (a.length < 5 || in.truthy(a[4])) g.fillArc(x, y, w, h, 0, 360);
                    else g.drawArc(x, y, w, h, 0, 360);
                    return none;
                }
                case B_GFX_NEW_IMAGE: {
                    need(a, 2, "gfx_new_image");
                    int n = g.newImage((int) intVal(a[0]), (int) intVal(a[1]));
                    if (n < 0) throw err("MemoryError", "cannot create an image of that size");
                    return L(n);
                }
                case B_GFX_COPY_IMAGE: {
                    need(a, 1, "gfx_copy_image");
                    int n = g.copyImage((int) intVal(a[0]));
                    if (n < 0) throw err("MemoryError", "cannot copy the image");
                    return L(n);
                }
                case B_GFX_TARGET:
                    g.setTarget(a.length > 0 && a[0] != none ? (int) intVal(a[0]) : -1);
                    return none;
                case B_GFX_FREE_IMAGE:
                    need(a, 1, "gfx_free_image");
                    g.freeImage((int) intVal(a[0]));
                    return none;
                default:
                    throw err("RuntimeError", "unknown graphics function");
            }
        }
        Soft3D s = scene();
        switch (id) {
            case B_G3D_RESET: s.reset(); return none;
            case B_G3D_CAMERA: {                  // g3d_camera(x, y, z, tx=0, ty=0, tz=0)
                need(a, 3, "g3d_camera");
                s.ex = f(a[0]); s.ey = f(a[1]); s.ez = f(a[2]);
                s.tx = a.length > 3 ? f(a[3]) : 0f;
                s.ty = a.length > 4 ? f(a[4]) : 0f;
                s.tz = a.length > 5 ? f(a[5]) : 0f;
                return none;
            }
            case B_G3D_FOV: {
                need(a, 1, "g3d_fov");
                float v = f(a[0]);
                s.fov = v < 10 ? 10 : (v > 150 ? 150 : v);
                return none;
            }
            case B_G3D_LIGHT: {                   // direction TOWARD the light
                need(a, 3, "g3d_light");
                s.lx = f(a[0]); s.ly = f(a[1]); s.lz = f(a[2]);
                return none;
            }
            case B_G3D_CUBE: { float k = a.length > 0 ? f(a[0]) : 1f; return L(s.add(Soft3D.box(k, k, k))); }
            case B_G3D_BOX: { float[] t = triple(a, 0, 1f); return L(s.add(Soft3D.box(t[0], t[1], t[2]))); }
            case B_G3D_PYRAMID: { return L(s.add(Soft3D.pyramid(a.length > 0 ? f(a[0]) : 1f, a.length > 1 ? f(a[1]) : 1f))); }
            case B_G3D_SPHERE: { return L(s.add(Soft3D.sphere(a.length > 0 ? f(a[0]) : 0.5f, a.length > 1 ? (int) intVal(a[1]) : 8))); }
            case B_G3D_CYLINDER: {
                return L(s.add(Soft3D.cylinder(a.length > 0 ? f(a[0]) : 0.5f, a.length > 1 ? f(a[1]) : 1f, a.length > 2 ? (int) intVal(a[2]) : 12)));
            }
            case B_G3D_PLANE: { return L(s.add(Soft3D.plane(a.length > 0 ? f(a[0]) : 1f, a.length > 1 ? f(a[1]) : (a.length > 0 ? f(a[0]) : 1f)))); }
            case B_G3D_MESH: {                    // g3d_mesh(vertices, faces): [(x,y,z), ...], [(a,b,c), (a,b,c,d), ...]
                need(a, 2, "g3d_mesh");
                Vector vs = in.toVec(a[0]);
                float[] v = new float[vs.size() * 3];
                for (int i = 0; i < vs.size(); i++) {
                    Vector p = in.toVec(vs.elementAt(i));
                    if (p.size() < 3) throw err("ValueError", "a vertex needs x, y, z");
                    v[i * 3] = f(p.elementAt(0)); v[i * 3 + 1] = f(p.elementAt(1)); v[i * 3 + 2] = f(p.elementAt(2));
                }
                Vector fs = in.toVec(a[1]);
                Vector faces = new Vector();
                for (int i = 0; i < fs.size(); i++) {
                    Vector p = in.toVec(fs.elementAt(i));
                    if (p.size() < 3) throw err("ValueError", "a face needs 3 or more vertex numbers");
                    int[] fi = new int[p.size()];
                    for (int k = 0; k < fi.length; k++) fi[k] = (int) intVal(p.elementAt(k));
                    faces.addElement(fi);
                }
                float[] vuv = null;
                if (a.length > 2 && a[2] != none) {                  // [3.1.2] per-vertex texture coordinates [(u, v), ...]
                    Vector us = in.toVec(a[2]);
                    if (us.size() != vs.size()) throw err("ValueError", "g3d_mesh: give one (u, v) per vertex");
                    vuv = new float[us.size() * 2];
                    for (int i = 0; i < us.size(); i++) {
                        Vector p = in.toVec(us.elementAt(i));
                        if (p.size() < 2) throw err("ValueError", "a texture coordinate needs u, v");
                        vuv[i * 2] = f(p.elementAt(0)); vuv[i * 2 + 1] = f(p.elementAt(1));
                    }
                }
                try {
                    return L(s.add(Soft3D.fromLists(v, faces, vuv, null, null)));
                } catch (IllegalArgumentException e) {
                    throw err("ValueError", e.getMessage());
                }
            }
            case B_G3D_LOAD_OBJ: {
                need(a, 1, "g3d_load_obj");
                String text = files().readFile(str(a[0]));
                if (text == null) throw err("IOError", "cannot read " + str(a[0]));
                try {
                    return L(s.add(Soft3D.parseObj(text)));
                } catch (RuntimeException e) {
                    throw err("ValueError", "bad .obj file: " + e.getMessage());
                }
            }
            case B_G3D_MOVE: {
                need(a, 4, "g3d_move");
                Soft3D.Obj o = obj3(a[0]);
                o.px = f(a[1]); o.py = f(a[2]); o.pz = f(a[3]);
                return none;
            }
            case B_G3D_ROTATE: {                   // degrees around X, Y, Z
                need(a, 4, "g3d_rotate");
                Soft3D.Obj o = obj3(a[0]);
                o.rx = f(a[1]); o.ry = f(a[2]); o.rz = f(a[3]);
                return none;
            }
            case B_G3D_SCALE: {                    // g3d_scale(id, s) or g3d_scale(id, sx, sy, sz)
                need(a, 2, "g3d_scale");
                Soft3D.Obj o = obj3(a[0]);
                float[] t = triple(a, 1, 1f);
                o.sx = t[0]; o.sy = t[1]; o.sz = t[2];
                return none;
            }
            case B_G3D_COLOR: {
                need(a, 2, "g3d_color");
                Soft3D.Obj o = obj3(a[0]);
                o.color = a.length >= 4 ? (int) ((intVal(a[1]) & 255) << 16 | (intVal(a[2]) & 255) << 8 | (intVal(a[3]) & 255)) : (int) intVal(a[1]);
                return none;
            }
            case B_G3D_SHOW: {
                need(a, 2, "g3d_show");
                obj3(a[0]).visible = in.truthy(a[1]);
                return none;
            }
            case B_G3D_REMOVE: need(a, 1, "g3d_remove"); s.remove((int) intVal(a[0])); return none;
            case B_G3D_TEXTURE: {                  // g3d_texture(id, image) ; g3d_texture(id, None) removes it
                need(a, 2, "g3d_texture");
                Soft3D.Obj o = obj3(a[0]);
                if (a[1] == none || intVal(a[1]) < 0) { o.tex = -1; o.texPx = null; return none; }
                PythonInterpreter.GfxHost g = in.needGfx();
                int im = (int) intVal(a[1]);
                int[] px = g.imageRGB(im);
                if (px == null) throw err("ValueError", "g3d_texture: no such image " + im + " (use gfx_load_image / gfx_new_image / icon_image)");
                o.tex = im;
                o.texPx = px;
                o.texW = g.imageWidth(im);
                o.texH = g.imageHeight(im);
                s.autoUv(o);
                return none;
            }
            case B_G3D_AXES: {                     // g3d_axes(length=1) or g3d_axes(False)
                if (a.length > 0 && a[0] instanceof Boolean) { s.axes = in.truthy(a[0]); return none; }
                s.axes = true;
                s.axesLen = a.length > 0 ? f(a[0]) : 1f;
                return none;
            }
            case B_G3D_RENDER: {                   // g3d_render(mode=1): 0 wire, 1 solid, 2 solid + edges -> faces drawn
                PythonInterpreter.GfxHost g = in.needGfx();
                int mode = a.length > 0 ? (int) intVal(a[0]) : 1;
                return L(s.render(g, mode));
            }
            case B_G3D_PROJECT: {                  // g3d_project(x, y, z) -> (sx, sy) or None
                need(a, 3, "g3d_project");
                PythonInterpreter.GfxHost g = in.needGfx();
                int[] p = s.projectPoint(g.width(), g.height(), f(a[0]), f(a[1]), f(a[2]));
                return p == null ? none : new PyTuple(new Object[] { L(p[0]), L(p[1]) });
            }
            default:
                throw err("RuntimeError", "unknown 3D function");
        }
    }

    // ---- [3.1.1] network helpers ----

    private Object NONE_REF() { return PyNone.NONE; }

    private Online.Resp net(String method, String url, byte[] body, String ct, Object headers) {
        java.util.Hashtable h = null;
        if (headers instanceof PyDict) {
            h = new java.util.Hashtable();
            Vector ks = ((PyDict) headers).keys();
            for (int i = 0; i < ks.size(); i++) h.put(str(ks.elementAt(i)), str(((PyDict) headers).get(ks.elementAt(i))));
        }
        try {
            return Online.request(method, url, body, ct, h);
        } catch (SecurityException e) {
            throw err("IOError", "network permission refused by the phone");
        } catch (Exception e) {
            throw err("IOError", "network error: " + e.getMessage());
        }
    }

    private String form(PyDict d) {
        StringBuffer sb = new StringBuffer();
        Vector ks = d.keys();
        for (int i = 0; i < ks.size(); i++) {
            if (i > 0) sb.append('&');
            sb.append(Online.urlEncode(str(ks.elementAt(i)))).append('=').append(Online.urlEncode(str(d.get(ks.elementAt(i)))));
        }
        return sb.toString();
    }

    private byte[] body(Object o) {
        try {
            if (o instanceof PyDict) return form((PyDict) o).getBytes("UTF-8");
            if (o instanceof PyList || o instanceof PyTuple) {
                Vector v = in.toVec(o);
                byte[] d = new byte[v.size()];
                for (int i = 0; i < d.length; i++) d[i] = (byte) intArg(v.elementAt(i));
                return d;
            }
            return str(o).getBytes("UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            return str(o).getBytes();
        }
    }

    private PythonInterpreter.FileManager files() {
        if (in.files == null) throw err("IOError", "file access is not available");
        return in.files;
    }

    private Object orFalse(Object o) { return o == null ? Boolean.FALSE : o; }

    private Object doPrint(Object[] a, Hashtable kw) {
        String sep = " ";
        String end = "\n";
        Object s = kwGet(kw, "sep");
        if (s != null && s != PyNone.NONE) sep = str(s);
        Object e = kwGet(kw, "end");
        if (e != null && e != PyNone.NONE) end = str(e);
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < a.length; i++) {
            if (i > 0) sb.append(sep);
            sb.append(str(a[i]));
        }
        sb.append(end);
        in.emit(sb.toString());
        return PythonInterpreter.NONE;
    }

    private Object len(Object o) {
        if (o instanceof String) return L(((String) o).length());
        if (o instanceof PyList) return L(((PyList) o).v.size());
        if (o instanceof PyTuple) return L(((PyTuple) o).a.length);
        if (o instanceof PyDict) return L(((PyDict) o).size());
        if (o instanceof PySet) return L(((PySet) o).size());
        if (o instanceof PyRange) return L(((PyRange) o).length());
        if (o instanceof PyObject) {
            Object f = ((PyObject) o).cls.lookup("__len__");
            if (f instanceof PyFunc) return in.call(new PyBound(o, (PyFunc) f), new Object[0], null);
        }
        throw err("TypeError", "object of type '" + PythonInterpreter.typeName(o) + "' has no len()");
    }

    private Object doRange(Object[] a) {
        if (a.length < 1 || a.length > 3) throw err("TypeError", "range expected 1 to 3 arguments, got " + a.length);
        long start = 0, stop, step = 1;
        if (a.length == 1) {
            stop = intArg(a[0]);
        } else {
            start = intArg(a[0]);
            stop = intArg(a[1]);
            if (a.length == 3) step = intArg(a[2]);
        }
        if (step == 0) throw err("ValueError", "range() arg 3 must not be zero");
        return new PyRange(start, stop, step);
    }

    private Object abs(Object x) {
        if (x instanceof BigInt) return PythonInterpreter.norm(((BigInt) x).abs());
        if (x instanceof Long) {
            long v = ((Long) x).longValue();
            if (v == Long.MIN_VALUE) return PythonInterpreter.norm(BigInt.fromLong(v).abs());
            return L(v < 0 ? -v : v);
        }
        if (x instanceof Double) return new Double(Math.abs(((Double) x).doubleValue()));
        if (x instanceof Boolean) return L(PythonInterpreter.asLong(x));
        if (x instanceof PyObject) {
            Object f = ((PyObject) x).cls.lookup("__abs__");
            if (f instanceof PyFunc) return in.call(new PyBound(x, (PyFunc) f), new Object[0], null);
        }
        throw err("TypeError", "bad operand type for abs(): '" + PythonInterpreter.typeName(x) + "'");
    }

    private Object minMax(Object[] a, Hashtable kw, boolean isMax) {
        String fn = isMax ? "max" : "min";
        Vector items;
        if (a.length == 1) items = in.toVec(a[0]);
        else {
            items = new Vector();
            for (int i = 0; i < a.length; i++) items.addElement(a[i]);
        }
        Object key = kwGet(kw, "key");
        if (items.size() == 0) {
            Object d = kwGet(kw, "default");
            if (d != null) return d;
            throw err("ValueError", fn + "() arg is an empty sequence");
        }
        Object best = items.elementAt(0);
        Object bestKey = (key == null || key == PyNone.NONE) ? best : in.call(key, new Object[] { best }, null);
        for (int i = 1; i < items.size(); i++) {
            Object x = items.elementAt(i);
            Object k = (key == null || key == PyNone.NONE) ? x : in.call(key, new Object[] { x }, null);
            boolean better = isMax ? in.less(bestKey, k) : in.less(k, bestKey);
            if (better) {
                best = x;
                bestKey = k;
            }
        }
        return best;
    }

    private Object round(Object[] a) {
        Object x = a[0];
        boolean hasN = a.length > 1 && a[1] != PyNone.NONE;
        long nd = hasN ? intArg(a[1]) : 0;
        if (x instanceof BigInt && (!hasN || nd >= 0)) return x;
        if (x instanceof Long || x instanceof Boolean) {
            long v = PythonInterpreter.asLong(x);
            if (!hasN || nd >= 0) return L(v);
            double scale = PyMath.pow(10.0, (double) -nd);
            return L((long) (PyMath.roundEven((double) v / scale) * scale));
        }
        if (x instanceof Double) {
            double d = ((Double) x).doubleValue();
            if (d != d || Math.abs(d) == Double.POSITIVE_INFINITY) {
                if (!hasN) throw err("ValueError", "cannot convert float NaN or infinity to integer");
                return x;
            }
            if (!hasN) return L((long) PyMath.roundEven(d));
            if (nd > 15) return x;
            double scale = PyMath.pow(10.0, (double) Math.abs(nd));
            double r = nd >= 0 ? PyMath.roundEven(d * scale) / scale : PyMath.roundEven(d / scale) * scale;
            return new Double(r);
        }
        throw err("TypeError", "type " + PythonInterpreter.typeName(x) + " doesn't define __round__ method");
    }

    private Object pow(Object[] a) {
        need(a, 2, "pow");
        if (a.length == 2) return in.binop(PyNode.POW, a[0], a[1]);
        if (!PythonInterpreter.isIntLike(a[0]) || !PythonInterpreter.isIntLike(a[1]) || !PythonInterpreter.isIntLike(a[2])) {
            throw err("TypeError", "pow() 3rd argument not allowed unless all arguments are integers");
        }
        BigInt base = PythonInterpreter.big(a[0]);
        BigInt e = PythonInterpreter.big(a[1]);
        BigInt m = PythonInterpreter.big(a[2]);
        if (m.isZero()) throw err("ValueError", "pow() 3rd argument cannot be 0");
        if (e.sign < 0) throw err("ValueError", "pow() 2nd argument cannot be negative when 3rd argument specified");
        BigInt result = BigInt.fromLong(1).divmod(m)[1];
        BigInt b = base.divmod(m)[1];
        BigInt two = BigInt.fromLong(2);
        while (!e.isZero()) {                                   // square and multiply, exponent halved each round
            BigInt[] qr = e.divmod(two);
            if (!qr[1].isZero()) result = result.mul(b).divmod(m)[1];
            e = qr[0];
            if (!e.isZero()) b = b.mul(b).divmod(m)[1];
        }
        return PythonInterpreter.norm(result);
    }

    private String radixStr(Object o, int radix, String prefix) {
        if (!PythonInterpreter.isIntLike(o)) throw err("TypeError", "'" + PythonInterpreter.typeName(o) + "' object cannot be interpreted as an integer");
        BigInt v = PythonInterpreter.big(o);
        String d = v.abs().toString(radix);
        return v.sign < 0 ? "-" + prefix + d : prefix + d;
    }

    // ---- type conversion -------------------------------------------------------

    private static boolean isIntText(String s, int radix) {
        int i = 0;
        int n = s.length();
        if (n == 0) return false;
        if (s.charAt(0) == '+' || s.charAt(0) == '-') i = 1;
        if (i >= n) return false;
        boolean lastUnderscore = true;
        for (; i < n; i++) {
            char c = s.charAt(i);
            if (c == '_') {
                if (lastUnderscore) return false;
                lastUnderscore = true;
                continue;
            }
            if (Character.digit(c, radix) < 0) return false;
            lastUnderscore = false;
        }
        return !lastUnderscore;
    }

    private Object toInt(Object[] a) {
        if (a.length == 0) return L(0);
        Object x = a[0];
        if (a.length > 1) {
            if (!(x instanceof String)) throw err("TypeError", "int() can't convert non-string with explicit base");
            return parseInt((String) x, (int) intArg(a[1]));
        }
        if (x instanceof Long || x instanceof BigInt) return x;
        if (x instanceof Boolean) return L(PythonInterpreter.asLong(x));
        if (x instanceof Double) {
            double d = ((Double) x).doubleValue();
            if (d != d) throw err("ValueError", "cannot convert float NaN to integer");
            if (Double.isInfinite(d)) throw err("OverflowError", "cannot convert float infinity to integer");
            if (Math.abs(d) >= 9.2e18) return PythonInterpreter.norm(BigInt.fromDouble(d < 0 ? Math.ceil(d) : Math.floor(d)));
            return L((long) d);
        }
        if (x instanceof String) return parseInt((String) x, 10);
        if (x instanceof PyObject) {
            Object f = ((PyObject) x).cls.lookup("__int__");
            if (f instanceof PyFunc) return in.call(new PyBound(x, (PyFunc) f), new Object[0], null);
        }
        throw err("TypeError", "int() argument must be a string or a number, not '" + PythonInterpreter.typeName(x) + "'");
    }

    private Object parseInt(String raw, int radix) {
        String s = raw.trim();
        String body = s;
        boolean neg = false;
        if (body.length() > 0 && (body.charAt(0) == '+' || body.charAt(0) == '-')) {
            neg = body.charAt(0) == '-';
            body = body.substring(1);
        }
        if (radix == 0) radix = 10;
        String lower = body.toLowerCase();
        if (radix == 16 && lower.startsWith("0x")) body = body.substring(2);
        else if (radix == 8 && lower.startsWith("0o")) body = body.substring(2);
        else if (radix == 2 && lower.startsWith("0b")) body = body.substring(2);
        if (!isIntText(body, radix)) {
            throw err("ValueError", "invalid literal for int() with base " + radix + ": " + PyFmt.quote(raw));
        }
        StringBuffer clean = new StringBuffer();
        for (int i = 0; i < body.length(); i++) if (body.charAt(i) != '_') clean.append(body.charAt(i));
        try {
            long v = Long.parseLong(clean.toString(), radix);
            return L(neg ? -v : v);
        } catch (NumberFormatException e) {
            try {                                                       // [3.1.2] too big for 64 bits: big integer
                BigInt bv = BigInt.parse(clean.toString(), radix);
                return PythonInterpreter.norm(neg ? bv.neg() : bv);
            } catch (NumberFormatException e2) {
                throw err("ValueError", "invalid literal for int() with base " + radix + ": " + PyFmt.quote(raw));
            }
        }
    }

    private Object toFloat(Object[] a) {
        if (a.length == 0) return new Double(0.0);
        Object x = a[0];
        if (x instanceof Double) return x;
        if (x instanceof BigInt) {
            double d = ((BigInt) x).toDouble();
            if (Double.isInfinite(d)) throw err("OverflowError", "int too large to convert to float");
            return new Double(d);
        }
        if (x instanceof Long || x instanceof Boolean) return new Double(PyOps.num(x));
        if (x instanceof String) {
            String s = ((String) x).trim();
            String l = s.toLowerCase();
            boolean neg = l.startsWith("-");
            String core = (neg || l.startsWith("+")) ? l.substring(1) : l;
            if (core.equals("inf") || core.equals("infinity")) return new Double(neg ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY);
            if (core.equals("nan")) return new Double(Double.NaN);
            boolean ok = core.length() > 0;
            boolean digit = false;
            for (int i = 0; i < core.length() && ok; i++) {
                char c = core.charAt(i);
                if (c >= '0' && c <= '9') digit = true;
                else if (c == '.' || c == '_') { }
                else if (c == 'e') { }
                else if ((c == '+' || c == '-') && i > 0 && core.charAt(i - 1) == 'e') { }
                else ok = false;
            }
            if (ok && digit && core.indexOf('_') < 0) {
                try {
                    return new Double(Double.parseDouble(s));
                } catch (NumberFormatException e) {
                    ok = false;                  // reported as ValueError below
                }
            }
            throw err("ValueError", "could not convert string to float: " + PyFmt.quote((String) x));
        }
        if (x instanceof PyObject) {
            Object f = ((PyObject) x).cls.lookup("__float__");
            if (f instanceof PyFunc) return in.call(new PyBound(x, (PyFunc) f), new Object[0], null);
        }
        throw err("TypeError", "float() argument must be a string or a number, not '" + PythonInterpreter.typeName(x) + "'");
    }

    private Object makeDict(Object[] a, Hashtable kw) {
        PyDict d = new PyDict();
        if (a.length > 0) {
            Object src = a[0];
            if (src instanceof PyDict) {
                Vector ks = ((PyDict) src).keys();
                for (int i = 0; i < ks.size(); i++) d.put(ks.elementAt(i), ((PyDict) src).get(ks.elementAt(i)));
            } else {
                Vector items = in.toVec(src);
                for (int i = 0; i < items.size(); i++) {
                    Vector pair = in.toVec(items.elementAt(i));
                    if (pair.size() != 2) throw err("ValueError", "dictionary update sequence element #" + i + " has length " + pair.size() + "; 2 is required");
                    d.put(pair.elementAt(0), pair.elementAt(1));
                }
            }
        }
        if (kw != null) {
            Enumeration e = kw.keys();
            while (e.hasMoreElements()) {
                Object k = e.nextElement();
                d.put(k, kw.get(k));
            }
        }
        return d;
    }

    private Object typeOf(Object o) {
        if (o instanceof PyObject) return ((PyObject) o).cls;
        if (o == PyNone.NONE) return NONETYPE;
        String n = PythonInterpreter.typeName(o);
        Object t = in.builtins.get(n);
        if (t instanceof PyBuiltin) return t;
        if (n.equals("type")) return in.builtins.get("type");
        return FUNCTYPE;
    }

    private Object dir(Object o) {
        Vector names = new Vector();
        if (o == null) {
            // no globals reachable from here; list builtin names
            Enumeration e = in.builtins.keys();
            while (e.hasMoreElements()) names.addElement(e.nextElement());
        } else if (o instanceof PyObject) {
            PyObject po = (PyObject) o;
            Enumeration e = po.attrs.keys();
            while (e.hasMoreElements()) names.addElement(e.nextElement());
            Vector m = po.cls.mro();
            for (int i = 0; i < m.size(); i++) {
                Enumeration k = ((PyClass) m.elementAt(i)).attrs.keys();
                while (k.hasMoreElements()) {
                    Object n = k.nextElement();
                    if (!names.contains(n)) names.addElement(n);
                }
            }
        } else if (o instanceof PyModule) {
            Enumeration e = ((PyModule) o).attrs.keys();
            while (e.hasMoreElements()) names.addElement(e.nextElement());
        } else if (o instanceof PyClass) {
            Vector m = ((PyClass) o).mro();
            for (int i = 0; i < m.size(); i++) {
                Enumeration k = ((PyClass) m.elementAt(i)).attrs.keys();
                while (k.hasMoreElements()) {
                    Object n = k.nextElement();
                    if (!names.contains(n)) names.addElement(n);
                }
            }
        } else {
            String[] ms = methodNames(o);
            if (ms != null) for (int i = 0; i < ms.length; i++) names.addElement(ms[i]);
        }
        sortVec(names, null, false);
        return newList(names);
    }

    // ---- isinstance / issubclass ----------------------------------------------------

    private boolean isInstance(Object o, Object t) {
        if (t instanceof PyTuple) {
            Object[] ts = ((PyTuple) t).a;
            for (int i = 0; i < ts.length; i++) if (isInstance(o, ts[i])) return true;
            return false;
        }
        if (t instanceof PyClass) {
            PyClass c = (PyClass) t;
            if (o instanceof PyObject) return ((PyObject) o).cls.isSub(c);
            return c == in.builtins.get("object");
        }
        if (t instanceof PyBuiltin && ((PyBuiltin) t).isType) {
            String n = ((PyBuiltin) t).name;
            if (n.equals("int"))       return o instanceof Long || o instanceof Boolean || o instanceof BigInt;
            if (n.equals("float"))     return o instanceof Double;
            if (n.equals("str"))       return o instanceof String;
            if (n.equals("bool"))      return o instanceof Boolean;
            if (n.equals("list"))      return o instanceof PyList;
            if (n.equals("tuple"))     return o instanceof PyTuple;
            if (n.equals("dict"))      return o instanceof PyDict;
            if (n.equals("set") || n.equals("frozenset")) return o instanceof PySet;
            if (n.equals("type"))      return o instanceof PyClass;
            if (n.equals("NoneType"))  return o == PyNone.NONE;
            if (n.equals("function"))  return o instanceof PyFunc || o instanceof PyBuiltin || o instanceof PyBound;
            return false;
        }
        throw err("TypeError", "isinstance() arg 2 must be a type or tuple of types");
    }

    private boolean isSubclass(Object c, Object t) {
        if (t instanceof PyTuple) {
            Object[] ts = ((PyTuple) t).a;
            for (int i = 0; i < ts.length; i++) if (isSubclass(c, ts[i])) return true;
            return false;
        }
        if (c instanceof PyClass && t instanceof PyClass) {
            return ((PyClass) c).isSub((PyClass) t) || t == in.builtins.get("object");
        }
        if (c instanceof PyBuiltin && t instanceof PyBuiltin) {
            String a = ((PyBuiltin) c).name;
            String b = ((PyBuiltin) t).name;
            return a.equals(b) || (a.equals("bool") && b.equals("int"));
        }
        if (c instanceof PyClass || c instanceof PyBuiltin) return t == in.builtins.get("object");
        throw err("TypeError", "issubclass() arg 1 must be a class");
    }

    // ---- sorting ---------------------------------------------------------------------

    /** Stable merge sort, optionally by key function and/or reversed. */
    void sortVec(Vector v, Object keyFn, boolean reverse) {
        int n = v.size();
        if (n < 2) return;
        Object[] items = new Object[n];
        Object[] keys = new Object[n];
        for (int i = 0; i < n; i++) {
            items[i] = v.elementAt(i);
            keys[i] = (keyFn == null || keyFn == PyNone.NONE) ? items[i] : in.call(keyFn, new Object[] { items[i] }, null);
        }
        msort(items, keys, new Object[n], new Object[n], 0, n, reverse);
        for (int i = 0; i < n; i++) v.setElementAt(items[i], i);
    }

    private void msort(Object[] it, Object[] ky, Object[] ti, Object[] tk, int lo, int hi, boolean rev) {
        if (hi - lo < 2) return;
        int mid = (lo + hi) / 2;
        msort(it, ky, ti, tk, lo, mid, rev);
        msort(it, ky, ti, tk, mid, hi, rev);
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) {
            boolean takeRight = rev ? in.less(ky[i], ky[j]) : in.less(ky[j], ky[i]);
            if (takeRight) { ti[k] = it[j]; tk[k] = ky[j]; j++; }
            else { ti[k] = it[i]; tk[k] = ky[i]; i++; }
            k++;
        }
        while (i < mid) { ti[k] = it[i]; tk[k] = ky[i]; i++; k++; }
        while (j < hi) { ti[k] = it[j]; tk[k] = ky[j]; j++; k++; }
        for (k = lo; k < hi; k++) { it[k] = ti[k]; ky[k] = tk[k]; }
    }

    // ======================================================================
    // gfx_* (Game Mode)
    // ======================================================================

    private Object gfxCall(int id, Object[] a) {
        PythonInterpreter.GfxHost g = in.needGfx();
        Object none = PythonInterpreter.NONE;
        switch (id) {
            case B_GFX_CLEAR:
                g.clear(a.length > 0 ? (int) intVal(a[0]) : 0x000000);
                return none;
            case B_GFX_COLOR: {
                need(a, 1, "gfx_color");
                int c;
                if (a.length >= 3) c = (int) ((intVal(a[0]) & 255) << 16 | (intVal(a[1]) & 255) << 8 | (intVal(a[2]) & 255));
                else c = (int) intVal(a[0]);
                gfxColor = c;
                g.setColor(c);
                return none;
            }
            case B_GFX_RECT: {
                need(a, 4, "gfx_rect");
                int x = (int) intVal(a[0]), y = (int) intVal(a[1]), w = (int) intVal(a[2]), h = (int) intVal(a[3]);
                if (a.length < 5 || in.truthy(a[4])) g.fillRect(x, y, w, h);
                else g.drawRect(x, y, w, h);
                return none;
            }
            case B_GFX_CIRCLE: {
                need(a, 3, "gfx_circle");
                int x = (int) intVal(a[0]), y = (int) intVal(a[1]), r = (int) intVal(a[2]);
                if (a.length < 4 || in.truthy(a[3])) g.fillArc(x - r, y - r, r * 2, r * 2, 0, 360);
                else g.drawArc(x - r, y - r, r * 2, r * 2, 0, 360);
                return none;
            }
            case B_GFX_LINE:
                need(a, 4, "gfx_line");
                g.drawLine((int) intVal(a[0]), (int) intVal(a[1]), (int) intVal(a[2]), (int) intVal(a[3]));
                return none;
            case B_GFX_TEXT:
                need(a, 3, "gfx_text");
                g.drawString(str(a[0]), (int) intVal(a[1]), (int) intVal(a[2]));
                return none;
            case B_GFX_REPAINT:
                in.flushPrint();
                g.present();
                if (!in.isRunning()) throw new PyStop();
                return none;
            case B_GFX_WIDTH:          return L(g.width());
            case B_GFX_HEIGHT:         return L(g.height());
            case B_GFX_KEY_STATE:      return L(g.keyStates());
            case B_GFX_KEY_PRESSED:    need(a, 1, "gfx_key_pressed"); return B(g.keyDown((int) intVal(a[0])));
            case B_GFX_KEY_HELD:       need(a, 1, "gfx_key_held"); return B((g.keyStates() & (int) intVal(a[0])) != 0);
            case B_GFX_POINTER_X:      return L(g.pointerX());
            case B_GFX_POINTER_Y:      return L(g.pointerY());
            case B_GFX_POINTER_PRESSED: return B(g.pointerDown());
            case B_GFX_PIXEL: {
                need(a, 2, "gfx_pixel");
                g.drawPixel((int) intVal(a[0]), (int) intVal(a[1]), a.length > 2 ? (int) intVal(a[2]) : gfxColor);
                return none;
            }
            case B_GFX_CLIP:
                if (a.length == 0) g.resetClip();
                else {
                    need(a, 4, "gfx_clip");
                    g.setClip((int) intVal(a[0]), (int) intVal(a[1]), (int) intVal(a[2]), (int) intVal(a[3]));
                }
                return none;
            case B_GFX_LOAD_IMAGE:
                need(a, 1, "gfx_load_image");
                return L(g.loadImage(str(a[0])));
            case B_GFX_DRAW_IMAGE:
                need(a, 3, "gfx_draw_image");
                g.drawImage((int) intVal(a[0]), (int) intVal(a[1]), (int) intVal(a[2]));
                return none;
            case B_GFX_TEXT_WIDTH:
                need(a, 1, "gfx_text_width");
                return L(g.stringWidth(str(a[0])));
            case B_GFX_TEXT_HEIGHT:
                return L(g.fontHeight());
            case B_GFX_IMAGE_WIDTH:
                need(a, 1, "gfx_image_width");
                return L(g.imageWidth((int) intVal(a[0])));
            case B_GFX_IMAGE_HEIGHT:
                need(a, 1, "gfx_image_height");
                return L(g.imageHeight((int) intVal(a[0])));
            default:
                throw err("RuntimeError", "unknown graphics function");
        }
    }

    // ======================================================================
    // math / random / time modules
    // ======================================================================

    private static final double LN10 = 2.302585092994046;

    private PyError domain() { return err("ValueError", "math domain error"); }

    private Object toIntResult(double d) {
        if (d != d || Math.abs(d) == Double.POSITIVE_INFINITY) throw err("OverflowError", "cannot convert float infinity or NaN to integer");
        if (Math.abs(d) >= 9.2e18) return PythonInterpreter.norm(BigInt.fromDouble(d));
        return L((long) d);
    }

    private Object mathCall(int id, Object[] a) {
        need(a, (id == M_ATAN2 || id == M_POW || id == M_HYPOT || id == M_FMOD || id == M_GCD) ? 2 : 1, "math function");
        switch (id) {
            case M_SQRT: {
                double d = dbl(a[0]);
                if (d < 0) throw domain();
                return new Double(Math.sqrt(d));
            }
            case M_FLOOR: if (a[0] instanceof Long) return a[0]; return toIntResult(Math.floor(dbl(a[0])));
            case M_CEIL:  if (a[0] instanceof Long) return a[0]; return toIntResult(Math.ceil(dbl(a[0])));
            case M_TRUNC: {
                if (a[0] instanceof Long) return a[0];
                double d = dbl(a[0]);
                return toIntResult(d < 0 ? Math.ceil(d) : Math.floor(d));
            }
            case M_SIN: return new Double(Math.sin(dbl(a[0])));
            case M_COS: return new Double(Math.cos(dbl(a[0])));
            case M_TAN: return new Double(Math.tan(dbl(a[0])));
            case M_ASIN: {
                double d = dbl(a[0]);
                if (d > 1.0 || d < -1.0) throw domain();
                return new Double(PyMath.asin(d));
            }
            case M_ACOS: {
                double d = dbl(a[0]);
                if (d > 1.0 || d < -1.0) throw domain();
                return new Double(PyMath.acos(d));
            }
            case M_ATAN:  return new Double(PyMath.atan(dbl(a[0])));
            case M_ATAN2: return new Double(PyMath.atan2(dbl(a[0]), dbl(a[1])));
            case M_EXP: {
                double r = PyMath.exp(dbl(a[0]));
                if (r == Double.POSITIVE_INFINITY) throw err("OverflowError", "math range error");
                return new Double(r);
            }
            case M_LOG: {
                double d = dbl(a[0]);
                if (d <= 0) throw domain();
                if (a.length > 1) {
                    double base = dbl(a[1]);
                    if (base <= 0 || base == 1.0) throw domain();
                    return new Double(PyMath.log(d) / PyMath.log(base));
                }
                return new Double(PyMath.log(d));
            }
            case M_LOG10: {
                double d = dbl(a[0]);
                if (d <= 0) throw domain();
                return new Double(PyMath.log(d) / LN10);
            }
            case M_LOG2: {
                double d = dbl(a[0]);
                if (d <= 0) throw domain();
                return new Double(PyMath.log(d) / PyMath.LN2);
            }
            case M_POW: {
                double x = dbl(a[0]);
                double y = dbl(a[1]);
                if (x == 0 && y < 0) throw domain();
                if (x < 0 && y != Math.floor(y)) throw domain();
                return new Double(PyMath.pow(x, y));
            }
            case M_FABS:    return new Double(Math.abs(dbl(a[0])));
            case M_GCD: {
                if (a[0] instanceof BigInt || a[1] instanceof BigInt) {         // [3.1.2]
                    Object x = abs(a[0]), y = abs(a[1]);
                    while (in.truthy(y)) { Object t = in.binop(PyNode.MOD, x, y); x = y; y = t; }
                    return x;
                }
                long x = Math.abs(intArg(a[0]));
                long y = Math.abs(intArg(a[1]));
                while (y != 0) { long t = x % y; x = y; y = t; }
                return L(x);
            }
            case M_FACTORIAL: {
                long n = intArg(a[0]);
                if (n < 0) throw err("ValueError", "factorial() not defined for negative values");
                if (n > 5000) throw err("OverflowError", "factorial() argument too large for a phone (max 5000)");
                Object r = L(1);
                for (long i = 2; i <= n; i++) r = in.binop(PyNode.MUL, r, L(i));
                return r;
            }
            case M_RADIANS: return new Double(dbl(a[0]) * PyMath.PI / 180.0);
            case M_DEGREES: return new Double(dbl(a[0]) * 180.0 / PyMath.PI);
            case M_ISNAN:   { double d = dbl(a[0]); return B(d != d); }
            case M_ISINF:   { double d = dbl(a[0]); return B(Math.abs(d) == Double.POSITIVE_INFINITY); }
            case M_HYPOT: {
                double x = dbl(a[0]);
                double y = dbl(a[1]);
                return new Double(Math.sqrt(x * x + y * y));
            }
            case M_FMOD: {
                double x = dbl(a[0]);
                double y = dbl(a[1]);
                if (y == 0) throw domain();
                double q = x / y;
                return new Double(x - (q < 0 ? Math.ceil(q) : Math.floor(q)) * y);
            }
            default:
                throw err("RuntimeError", "unknown math function");
        }
    }

    /** [3.1.2] isqrt, comb, perm, lcm, sinh..., fsum, prod (big integers aware). */
    private Object mathCall2(int id, Object[] a) {
        need(a, (id == M_COMB || id == M_PERM || id == M_LCM || id == M_COPYSIGN) ? 2 : 1, "math function");
        switch (id) {
            case M_ISQRT: {
                if (!PythonInterpreter.isIntLike(a[0])) throw err("TypeError", "isqrt() argument must be an integer");
                BigInt n = PythonInterpreter.big(a[0]);
                if (n.sign < 0) throw err("ValueError", "isqrt() argument must be nonnegative");
                if (n.isZero()) return L(0);
                BigInt two = BigInt.fromLong(2);
                BigInt x = BigInt.fromDouble(Math.floor(Math.sqrt(n.toDouble()) + 1));      // start at or above the root
                if (Double.isInfinite(n.toDouble())) x = BigInt.fromLong(10).pow(n.toString().length() / 2 + 1);
                while (true) {                                                             // Newton: y = (x + n / x) / 2
                    BigInt y = x.add(n.divmod(x)[0]).divmod(two)[0];
                    if (y.cmp(x) >= 0) break;
                    x = y;
                }
                return PythonInterpreter.norm(x);
            }
            case M_COMB: case M_PERM: {
                long n = intArg(a[0]);
                long k = a.length > 1 && a[1] != PythonInterpreter.NONE ? intArg(a[1]) : n;
                if (n < 0 || k < 0) throw err("ValueError", "n and k must be non-negative");
                if (k > n) return L(0);
                if (id == M_COMB && k > n - k) k = n - k;
                if (k > 20000) throw err("OverflowError", "k too large for a phone");
                Object r = L(1);
                for (long i = 0; i < k; i++) {
                    r = in.binop(PyNode.MUL, r, L(n - i));
                    if (id == M_COMB) r = in.binop(PyNode.FDIV, r, L(i + 1));
                }
                return r;
            }
            case M_LCM: {
                Object x = abs(a[0]), y = abs(a[1]);
                if (!in.truthy(x) || !in.truthy(y)) return L(0);
                Object p = in.binop(PyNode.MUL, x, y);
                Object gx = x, gy = y;
                while (in.truthy(gy)) { Object t = in.binop(PyNode.MOD, gx, gy); gx = gy; gy = t; }
                return in.binop(PyNode.FDIV, p, gx);
            }
            case M_SINH: { double x = dbl(a[0]); return new Double((PyMath.exp(x) - PyMath.exp(-x)) / 2); }
            case M_COSH: { double x = dbl(a[0]); return new Double((PyMath.exp(x) + PyMath.exp(-x)) / 2); }
            case M_TANH: {
                double x = dbl(a[0]);
                if (x > 20) return new Double(1.0);
                if (x < -20) return new Double(-1.0);
                double e2 = PyMath.exp(2 * x);
                return new Double((e2 - 1) / (e2 + 1));
            }
            case M_COPYSIGN: {
                double x = Math.abs(dbl(a[0])), y = dbl(a[1]);
                return new Double(y < 0 || (y == 0 && 1 / y < 0) ? -x : x);
            }
            case M_ISFINITE: { double x = dbl(a[0]); return B(!(x != x) && !Double.isInfinite(x)); }
            case M_FSUM: {
                Vector v = in.toVec(a[0]);
                double s = 0, c = 0;                                                       // Kahan summation
                for (int i = 0; i < v.size(); i++) {
                    double y = dbl(v.elementAt(i)) - c;
                    double t = s + y;
                    c = (t - s) - y;
                    s = t;
                }
                return new Double(s);
            }
            case M_PROD: {
                Vector v = in.toVec(a[0]);
                Object r = a.length > 1 ? a[1] : L(1);
                for (int i = 0; i < v.size(); i++) r = in.binop(PyNode.MUL, r, v.elementAt(i));
                return r;
            }
            case M_LOG1P: { double x = dbl(a[0]); if (x <= -1) throw domain(); return new Double(Math.abs(x) < 1e-5 ? x - x * x / 2 + x * x * x / 3 : PyMath.log(1 + x)); }
            case M_EXPM1: { double x = dbl(a[0]); return new Double(Math.abs(x) < 1e-5 ? x + x * x / 2 + x * x * x / 6 : PyMath.exp(x) - 1); }
            default:
                throw err("RuntimeError", "unknown math function");
        }
    }

    private double nextRand() {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (double) (seed >>> 11) * (1.0 / 9007199254740992.0);
    }

    private long randBelow(long n) {
        long r = (long) (nextRand() * (double) n);
        return r >= n ? n - 1 : r;
    }

    private Object randomCall(int id, Object[] a) {
        switch (id) {
            case R_RANDOM:
                return new Double(nextRand());
            case R_RANDINT: {
                need(a, 2, "randint");
                long lo = intArg(a[0]);
                long hi = intArg(a[1]);
                if (lo > hi) throw err("ValueError", "empty range for randint()");
                return L(lo + randBelow(hi - lo + 1));
            }
            case R_RANDRANGE: {
                need(a, 1, "randrange");
                long start = 0, stop, step = 1;
                if (a.length == 1) stop = intArg(a[0]);
                else {
                    start = intArg(a[0]);
                    stop = intArg(a[1]);
                    if (a.length > 2) step = intArg(a[2]);
                }
                if (step == 0) throw err("ValueError", "zero step for randrange()");
                long count = new PyRange(start, stop, step).length();
                if (count <= 0) throw err("ValueError", "empty range for randrange()");
                return L(start + randBelow(count) * step);
            }
            case R_CHOICE: {
                need(a, 1, "choice");
                Vector v = in.toVec(a[0]);
                if (v.size() == 0) throw err("IndexError", "Cannot choose from an empty sequence");
                return v.elementAt((int) randBelow(v.size()));
            }
            case R_SHUFFLE: {
                need(a, 1, "shuffle");
                if (!(a[0] instanceof PyList)) throw err("TypeError", "shuffle() needs a list");
                Vector v = ((PyList) a[0]).v;
                for (int i = v.size() - 1; i > 0; i--) {
                    int j = (int) randBelow(i + 1);
                    Object t = v.elementAt(i);
                    v.setElementAt(v.elementAt(j), i);
                    v.setElementAt(t, j);
                }
                return PythonInterpreter.NONE;
            }
            case R_SEED: {
                long s;
                if (a.length == 0 || a[0] == PyNone.NONE) s = System.currentTimeMillis();
                else if (a[0] instanceof Long || a[0] instanceof Boolean) s = PythonInterpreter.asLong(a[0]);
                else s = PyOps.hash(a[0]);
                seed = s * 2654435761L + 1L;
                nextRand();
                nextRand();
                return PythonInterpreter.NONE;
            }
            case R_UNIFORM: {
                need(a, 2, "uniform");
                double lo = dbl(a[0]);
                double hi = dbl(a[1]);
                return new Double(lo + (hi - lo) * nextRand());
            }
            case R_SAMPLE: {
                need(a, 2, "sample");
                Vector v = in.toVec(a[0]);
                long k = intArg(a[1]);
                if (k < 0 || k > v.size()) throw err("ValueError", "Sample larger than population or is negative");
                Vector out = new Vector();
                for (int i = 0; i < k; i++) {
                    int j = (int) randBelow(v.size());
                    out.addElement(v.elementAt(j));
                    v.removeElementAt(j);
                }
                return newList(out);
            }
            default:
                throw err("RuntimeError", "unknown random function");
        }
    }

    private Object timeCall(int id, Object[] a) {
        if (id == TM_SLEEP) {
            need(a, 1, "sleep");
            double secs = dbl(a[0]);
            if (secs < 0) throw err("ValueError", "sleep length must be non-negative");
            long remaining = (long) (secs * 1000.0);
            in.flushPrint();
            while (remaining > 0) {
                if (!in.isRunning()) throw new PyStop();
                long step = Math.min(40L, remaining);
                try {
                    Thread.sleep(step);
                } catch (InterruptedException e) {
                    remaining = 0;               // woken up: stop sleeping
                }
                remaining -= step;
            }
            if (!in.isRunning()) throw new PyStop();
            return PythonInterpreter.NONE;
        }
        return new Double(System.currentTimeMillis() / 1000.0);
    }

    // ======================================================================
    // Methods of built-in types
    // ======================================================================

    private static final String[] STR_M = {
        "upper", "lower", "capitalize", "title", "swapcase", "casefold", "strip", "lstrip", "rstrip",
        "split", "rsplit", "splitlines", "join", "replace", "startswith", "endswith", "find", "rfind",
        "index", "rindex", "count", "format", "zfill", "center", "ljust", "rjust", "isdigit",
        "isnumeric", "isdecimal", "isalpha", "isalnum", "isspace", "isupper", "islower",
        "partition", "rpartition", "removeprefix", "removesuffix"
    };
    private static final String[] LIST_M = {
        "append", "extend", "insert", "remove", "pop", "index", "count", "sort", "reverse", "copy", "clear"
    };
    private static final String[] DICT_M = {
        "keys", "values", "items", "get", "pop", "popitem", "update", "setdefault", "copy", "clear"
    };
    private static final String[] SET_M = {
        "add", "remove", "discard", "pop", "clear", "copy", "union", "intersection", "difference",
        "symmetric_difference", "update", "issubset", "issuperset", "isdisjoint"
    };
    private static final String[] TUPLE_M = { "index", "count" };

    private String[] methodNames(Object o) {
        if (o instanceof String) return STR_M;
        if (o instanceof PyList) return LIST_M;
        if (o instanceof PyDict) return DICT_M;
        if (o instanceof PySet) return SET_M;
        if (o instanceof PyTuple) return TUPLE_M;
        if (o instanceof PyGen) return GEN_M;
        if (o instanceof Long || o instanceof BigInt || o instanceof Boolean) return INT_M;       // [3.1.2]
        if (o instanceof Double) return FLOAT_M;
        return null;
    }

    private static final String[] INT_M = { "bit_length", "conjugate", "real", "imag", "numerator", "denominator", "is_integer" };
    private static final String[] FLOAT_M = { "is_integer" };
    private static final String[] GEN_M = { "send", "close", "__next__", "__iter__" };

    boolean hasMethod(Object o, String name) {
        String[] ms = methodNames(o);
        if (ms == null) return false;
        for (int i = 0; i < ms.length; i++) if (ms[i].equals(name)) return true;
        return false;
    }

    Object callMethod(Object self, String name, Object[] a, Hashtable kw) {
        if (self instanceof String) return strMethod((String) self, name, a, kw);
        if (self instanceof PyList) return listMethod((PyList) self, name, a, kw);
        if (self instanceof PyDict) return dictMethod((PyDict) self, name, a, kw);
        if (self instanceof PySet) return setMethod((PySet) self, name, a);
        if (self instanceof PyTuple) return tupleMethod((PyTuple) self, name, a);
        if (self instanceof PyGen) {                                              // [3.1.2] generator methods
            PyGen g = (PyGen) self;
            if (name.equals("send")) { need(a, 1, "send"); return g.send(a[0]); }
            if (name.equals("close")) { g.close(); return PythonInterpreter.NONE; }
            if (name.equals("__next__")) {
                Object r = g.next();
                if (r == null) throw err("StopIteration", "");
                return r;
            }
            if (name.equals("__iter__")) return self;
        }
        if (PythonInterpreter.isIntLike(self)) {                                  // [3.1.2] int methods
            if (name.equals("bit_length")) return L(PythonInterpreter.big(self).bitLength());
            if (name.equals("conjugate") || name.equals("real") || name.equals("numerator")) return self instanceof Boolean ? L(PythonInterpreter.asLong(self)) : self;
            if (name.equals("imag")) return L(0);
            if (name.equals("denominator")) return L(1);
            if (name.equals("is_integer")) return Boolean.TRUE;
        }
        if (self instanceof Double && name.equals("is_integer")) {
            double d = ((Double) self).doubleValue();
            return B(d == Math.floor(d) && Math.abs(d) != Double.POSITIVE_INFINITY);
        }
        if (self instanceof PyObject) {
            PyObject po = (PyObject) self;
            if (name.equals("__init__")) {
                if (po.cls.isException) po.attrs.put("args", new PyTuple(a));
                return PythonInterpreter.NONE;
            }
            if (name.equals("__setattr__")) {
                need(a, 2, "__setattr__");
                po.attrs.put(str(a[0]), a[1]);
                return PythonInterpreter.NONE;
            }
            if (name.equals("__str__")) return str(self);
            if (name.equals("__repr__")) return in.repr(self);
        }
        throw err("AttributeError", "'" + PythonInterpreter.typeName(self) + "' object has no attribute '" + name + "'");
    }

    private PyError noMethod(Object self, String name) {
        return err("AttributeError", "'" + PythonInterpreter.typeName(self) + "' object has no attribute '" + name + "'");
    }

    private int clampIdx(Object[] a, int i, int len, int dflt) {
        if (a.length <= i || a[i] == PyNone.NONE) return dflt;
        long v = intArg(a[i]);
        if (v < 0) v += len;
        if (v < 0) v = 0;
        if (v > len) v = len;
        return (int) v;
    }

    private String strArg(Object[] a, int i, String fn) {
        if (a.length <= i) throw err("TypeError", fn + "() missing required argument");
        if (!(a[i] instanceof String)) {
            throw err("TypeError", fn + "() argument must be str, not " + PythonInterpreter.typeName(a[i]));
        }
        return (String) a[i];
    }

    /** CLDC's String.lastIndexOf only accepts a char, so search for a String by hand. */
    private static int lastIndexOfStr(String s, String sub, int from) {
        int start = Math.min(from, s.length() - sub.length());
        for (int i = start; i >= 0; i--) {
            if (s.startsWith(sub, i)) return i;
        }
        return -1;
    }

    private static boolean isWs(char c) { return c <= ' ' || c == '\u00a0'; }

    private static boolean isLetter(char c) {
        return Character.isLowerCase(c) || Character.isUpperCase(c) || c > 127;
    }

    private static String strip(String s, String chars, boolean left, boolean right) {
        int st = 0;
        int en = s.length();
        if (left) while (st < en && (chars == null ? isWs(s.charAt(st)) : chars.indexOf(s.charAt(st)) >= 0)) st++;
        if (right) while (en > st && (chars == null ? isWs(s.charAt(en - 1)) : chars.indexOf(s.charAt(en - 1)) >= 0)) en--;
        return s.substring(st, en);
    }

    private static String replaceAll(String s, String old, String nw, long max) {
        if (max == 0) return s;
        StringBuffer sb = new StringBuffer();
        if (old.length() == 0) {
            long cnt = 0;
            for (int i = 0; i <= s.length(); i++) {
                if (max < 0 || cnt < max) { sb.append(nw); cnt++; }
                if (i < s.length()) sb.append(s.charAt(i));
            }
            return sb.toString();
        }
        int i = 0;
        long cnt = 0;
        while (true) {
            int j = s.indexOf(old, i);
            if (j < 0 || (max >= 0 && cnt >= max)) break;
            sb.append(s.substring(i, j)).append(nw);
            i = j + old.length();
            cnt++;
        }
        sb.append(s.substring(i));
        return sb.toString();
    }

    private Vector splitStr(String s, String sep, long max, boolean right) {
        Vector parts = new Vector();
        int n = s.length();
        if (sep == null) {                                   // whitespace split
            if (!right) {
                int i = 0;
                while (true) {
                    while (i < n && isWs(s.charAt(i))) i++;
                    if (i >= n) break;
                    if (max >= 0 && parts.size() >= max) {
                        parts.addElement(strip(s.substring(i), null, false, true));
                        break;
                    }
                    int j = i;
                    while (j < n && !isWs(s.charAt(j))) j++;
                    parts.addElement(s.substring(i, j));
                    i = j;
                }
            } else {
                int end = n;
                while (true) {
                    while (end > 0 && isWs(s.charAt(end - 1))) end--;
                    if (end <= 0) break;
                    if (max >= 0 && parts.size() >= max) {
                        parts.insertElementAt(strip(s.substring(0, end), null, false, true), 0);
                        break;
                    }
                    int st = end;
                    while (st > 0 && !isWs(s.charAt(st - 1))) st--;
                    parts.insertElementAt(s.substring(st, end), 0);
                    end = st;
                }
            }
            return parts;
        }
        if (sep.length() == 0) throw err("ValueError", "empty separator");
        if (!right) {
            int i = 0;
            while (true) {
                int j = s.indexOf(sep, i);
                if (j < 0 || (max >= 0 && parts.size() >= max)) break;
                parts.addElement(s.substring(i, j));
                i = j + sep.length();
            }
            parts.addElement(s.substring(i));
        } else {
            int end = n;
            while (true) {
                int j = lastIndexOfStr(s, sep, end - sep.length());
                if (j < 0 || end - sep.length() < 0 || (max >= 0 && parts.size() >= max)) break;
                parts.insertElementAt(s.substring(j + sep.length(), end), 0);
                end = j;
            }
            parts.insertElementAt(s.substring(0, end), 0);
        }
        return parts;
    }

    private Object strMethod(String s, String name, Object[] a, Hashtable kw) {
        int n = s.length();
        if (name.equals("upper")) return s.toUpperCase();
        if (name.equals("lower") || name.equals("casefold")) return s.toLowerCase();
        if (name.equals("strip") || name.equals("lstrip") || name.equals("rstrip")) {
            String chars = (a.length > 0 && a[0] != PyNone.NONE) ? strArg(a, 0, name) : null;
            return strip(s, chars, !name.equals("rstrip"), !name.equals("lstrip"));
        }
        if (name.equals("split") || name.equals("rsplit")) {
            Object sepO = a.length > 0 ? a[0] : kwGet(kw, "sep");
            Object maxO = a.length > 1 ? a[1] : kwGet(kw, "maxsplit");
            String sep = (sepO == null || sepO == PyNone.NONE) ? null : (String) strArgObj(sepO, name);
            long max = (maxO == null) ? -1 : intArg(maxO);
            return newList(splitStr(s, sep, max, name.equals("rsplit")));
        }
        if (name.equals("join")) {
            need(a, 1, "join");
            Vector items = in.toVec(a[0]);
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < items.size(); i++) {
                Object x = items.elementAt(i);
                if (!(x instanceof String)) {
                    throw err("TypeError", "sequence item " + i + ": expected str instance, " + PythonInterpreter.typeName(x) + " found");
                }
                if (i > 0) sb.append(s);
                sb.append((String) x);
            }
            return sb.toString();
        }
        if (name.equals("replace")) {
            long max = a.length > 2 ? intArg(a[2]) : -1;
            return replaceAll(s, strArg(a, 0, name), strArg(a, 1, name), max);
        }
        if (name.equals("startswith") || name.equals("endswith")) {
            need(a, 1, name);
            int st = clampIdx(a, 1, n, 0);
            int en = clampIdx(a, 2, n, n);
            if (st > en) return Boolean.FALSE;
            String sub = s.substring(st, en);
            Object[] opts = (a[0] instanceof PyTuple) ? ((PyTuple) a[0]).a : new Object[] { a[0] };
            for (int i = 0; i < opts.length; i++) {
                if (!(opts[i] instanceof String)) throw err("TypeError", name + " first arg must be str or a tuple of str");
                String p = (String) opts[i];
                if (name.equals("startswith") ? sub.startsWith(p) : sub.endsWith(p)) return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }
        if (name.equals("find") || name.equals("rfind") || name.equals("index") || name.equals("rindex")) {
            String sub = strArg(a, 0, name);
            int st = clampIdx(a, 1, n, 0);
            int en = clampIdx(a, 2, n, n);
            int r = -1;
            if (st <= en) {
                String hay = s.substring(st, en);
                int k = name.charAt(0) == 'r' ? lastIndexOfStr(hay, sub, hay.length()) : hay.indexOf(sub);
                r = k < 0 ? -1 : k + st;
            }
            if (r < 0 && name.endsWith("index")) throw err("ValueError", "substring not found");
            return L(r);
        }
        if (name.equals("count")) {
            String sub = strArg(a, 0, name);
            int st = clampIdx(a, 1, n, 0);
            int en = clampIdx(a, 2, n, n);
            if (st > en) return L(0);
            String hay = s.substring(st, en);
            if (sub.length() == 0) return L(hay.length() + 1);
            long cnt = 0;
            int i = 0;
            while (true) {
                int j = hay.indexOf(sub, i);
                if (j < 0) break;
                cnt++;
                i = j + sub.length();
            }
            return L(cnt);
        }
        if (name.equals("format")) return PyFmt.strFormat(in, s, a, kw);
        if (name.equals("zfill")) {
            need(a, 1, "zfill");
            int w = (int) intArg(a[0]);
            if (n >= w) return s;
            boolean sign = n > 0 && (s.charAt(0) == '-' || s.charAt(0) == '+');
            StringBuffer sb = new StringBuffer();
            if (sign) sb.append(s.charAt(0));
            for (int i = n; i < w; i++) sb.append('0');
            sb.append(sign ? s.substring(1) : s);
            return sb.toString();
        }
        if (name.equals("center") || name.equals("ljust") || name.equals("rjust")) {
            need(a, 1, name);
            int w = (int) intArg(a[0]);
            String fc = a.length > 1 ? strArg(a, 1, name) : " ";
            if (fc.length() != 1) throw err("TypeError", "The fill character must be exactly one character long");
            int k = w - n;
            if (k <= 0) return s;
            StringBuffer sb = new StringBuffer();
            int left = name.equals("rjust") ? k : (name.equals("ljust") ? 0 : k / 2);
            for (int i = 0; i < left; i++) sb.append(fc);
            sb.append(s);
            for (int i = 0; i < k - left; i++) sb.append(fc);
            return sb.toString();
        }
        if (name.equals("isdigit") || name.equals("isnumeric") || name.equals("isdecimal")) {
            if (n == 0) return Boolean.FALSE;
            for (int i = 0; i < n; i++) if (!Character.isDigit(s.charAt(i))) return Boolean.FALSE;
            return Boolean.TRUE;
        }
        if (name.equals("isalpha")) {
            if (n == 0) return Boolean.FALSE;
            for (int i = 0; i < n; i++) if (!isLetter(s.charAt(i))) return Boolean.FALSE;
            return Boolean.TRUE;
        }
        if (name.equals("isalnum")) {
            if (n == 0) return Boolean.FALSE;
            for (int i = 0; i < n; i++) if (!isLetter(s.charAt(i)) && !Character.isDigit(s.charAt(i))) return Boolean.FALSE;
            return Boolean.TRUE;
        }
        if (name.equals("isspace")) {
            if (n == 0) return Boolean.FALSE;
            for (int i = 0; i < n; i++) if (!isWs(s.charAt(i))) return Boolean.FALSE;
            return Boolean.TRUE;
        }
        if (name.equals("isupper") || name.equals("islower")) {
            boolean up = name.equals("isupper");
            boolean any = false;
            for (int i = 0; i < n; i++) {
                char c = s.charAt(i);
                if (Character.isUpperCase(c)) { if (!up) return Boolean.FALSE; any = true; }
                else if (Character.isLowerCase(c)) { if (up) return Boolean.FALSE; any = true; }
            }
            return B(any);
        }
        if (name.equals("capitalize")) {
            return n == 0 ? s : s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
        }
        if (name.equals("title")) {
            StringBuffer sb = new StringBuffer();
            boolean startWord = true;
            for (int i = 0; i < n; i++) {
                char c = s.charAt(i);
                if (isLetter(c)) {
                    sb.append(startWord ? Character.toUpperCase(c) : Character.toLowerCase(c));
                    startWord = false;
                } else {
                    sb.append(c);
                    startWord = true;
                }
            }
            return sb.toString();
        }
        if (name.equals("swapcase")) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < n; i++) {
                char c = s.charAt(i);
                sb.append(Character.isUpperCase(c) ? Character.toLowerCase(c) : Character.toUpperCase(c));
            }
            return sb.toString();
        }
        if (name.equals("splitlines")) {
            Vector parts = splitStr(s, "\n", -1, false);
            if (parts.size() > 0 && ((String) parts.lastElement()).length() == 0) parts.removeElementAt(parts.size() - 1);
            return newList(parts);
        }
        if (name.equals("partition") || name.equals("rpartition")) {
            String sep = strArg(a, 0, name);
            if (sep.length() == 0) throw err("ValueError", "empty separator");
            int k = name.equals("partition") ? s.indexOf(sep) : lastIndexOfStr(s, sep, n);
            if (k < 0) {
                return name.equals("partition") ? new PyTuple(new Object[] { s, "", "" }) : new PyTuple(new Object[] { "", "", s });
            }
            return new PyTuple(new Object[] { s.substring(0, k), sep, s.substring(k + sep.length()) });
        }
        if (name.equals("removeprefix")) {
            String p = strArg(a, 0, name);
            return s.startsWith(p) ? s.substring(p.length()) : s;
        }
        if (name.equals("removesuffix")) {
            String p = strArg(a, 0, name);
            return (p.length() > 0 && s.endsWith(p)) ? s.substring(0, n - p.length()) : s;
        }
        throw noMethod(s, name);
    }

    private Object strArgObj(Object o, String fn) {
        if (!(o instanceof String)) throw err("TypeError", fn + "() argument must be str or None, not " + PythonInterpreter.typeName(o));
        return o;
    }

    private Object listMethod(PyList lst, String name, Object[] a, Hashtable kw) {
        Vector v = lst.v;
        if (name.equals("append")) {
            need(a, 1, "append");
            v.addElement(a[0]);
            return PythonInterpreter.NONE;
        }
        if (name.equals("extend")) {
            need(a, 1, "extend");
            Vector add = in.toVec(a[0]);
            for (int i = 0; i < add.size(); i++) v.addElement(add.elementAt(i));
            return PythonInterpreter.NONE;
        }
        if (name.equals("insert")) {
            need(a, 2, "insert");
            long i = intArg(a[0]);
            if (i < 0) i += v.size();
            if (i < 0) i = 0;
            if (i > v.size()) i = v.size();
            v.insertElementAt(a[1], (int) i);
            return PythonInterpreter.NONE;
        }
        if (name.equals("remove")) {
            need(a, 1, "remove");
            for (int i = 0; i < v.size(); i++) {
                if (in.eqv(v.elementAt(i), a[0])) {
                    v.removeElementAt(i);
                    return PythonInterpreter.NONE;
                }
            }
            throw err("ValueError", "list.remove(x): x not in list");
        }
        if (name.equals("pop")) {
            if (v.size() == 0) throw err("IndexError", "pop from empty list");
            long i = a.length > 0 ? intArg(a[0]) : v.size() - 1;
            if (i < 0) i += v.size();
            if (i < 0 || i >= v.size()) throw err("IndexError", "pop index out of range");
            Object r = v.elementAt((int) i);
            v.removeElementAt((int) i);
            return r;
        }
        if (name.equals("index")) {
            need(a, 1, "index");
            int st = clampIdx(a, 1, v.size(), 0);
            for (int i = st; i < v.size(); i++) if (in.eqv(v.elementAt(i), a[0])) return L(i);
            throw err("ValueError", in.repr(a[0]) + " is not in list");
        }
        if (name.equals("count")) {
            need(a, 1, "count");
            long c = 0;
            for (int i = 0; i < v.size(); i++) if (in.eqv(v.elementAt(i), a[0])) c++;
            return L(c);
        }
        if (name.equals("sort")) {
            sortVec(v, kwGet(kw, "key"), in.truthy(orFalse(kwGet(kw, "reverse"))));
            return PythonInterpreter.NONE;
        }
        if (name.equals("reverse")) {
            for (int i = 0, j = v.size() - 1; i < j; i++, j--) {
                Object t = v.elementAt(i);
                v.setElementAt(v.elementAt(j), i);
                v.setElementAt(t, j);
            }
            return PythonInterpreter.NONE;
        }
        if (name.equals("copy")) return newList(in.toVec(lst));
        if (name.equals("clear")) {
            v.removeAllElements();
            return PythonInterpreter.NONE;
        }
        throw noMethod(lst, name);
    }

    private Object dictMethod(PyDict d, String name, Object[] a, Hashtable kw) {
        if (name.equals("keys")) return newList(d.keys());
        if (name.equals("values")) return newList(d.values());
        if (name.equals("items")) {
            Vector r = new Vector(d.size());
            for (int i = 0; i < d.order.size(); i++) {
                Object[] e = (Object[]) d.order.elementAt(i);
                r.addElement(new PyTuple(new Object[] { e[0], e[1] }));
            }
            return newList(r);
        }
        if (name.equals("get")) {
            need(a, 1, "get");
            Object v = d.get(a[0]);
            if (v != null) return v;
            return a.length > 1 ? a[1] : PythonInterpreter.NONE;
        }
        if (name.equals("pop")) {
            need(a, 1, "pop");
            Object v = d.remove(a[0]);
            if (v != null) return v;
            if (a.length > 1) return a[1];
            throw err("KeyError", in.repr(a[0]));
        }
        if (name.equals("popitem")) {
            if (d.size() == 0) throw err("KeyError", "'popitem(): dictionary is empty'");
            Object[] e = (Object[]) d.order.elementAt(d.order.size() - 1);
            d.remove(e[0]);
            return new PyTuple(new Object[] { e[0], e[1] });
        }
        if (name.equals("update")) {
            if (a.length > 0) {
                PyDict src = (PyDict) makeDict(new Object[] { a[0] }, null);
                Vector ks = src.keys();
                for (int i = 0; i < ks.size(); i++) d.put(ks.elementAt(i), src.get(ks.elementAt(i)));
            }
            if (kw != null) {
                Enumeration e = kw.keys();
                while (e.hasMoreElements()) {
                    Object k = e.nextElement();
                    d.put(k, kw.get(k));
                }
            }
            return PythonInterpreter.NONE;
        }
        if (name.equals("setdefault")) {
            need(a, 1, "setdefault");
            Object v = d.get(a[0]);
            if (v != null) return v;
            Object dv = a.length > 1 ? a[1] : PythonInterpreter.NONE;
            d.put(a[0], dv);
            return dv;
        }
        if (name.equals("copy")) return d.copy();
        if (name.equals("clear")) {
            d.clear();
            return PythonInterpreter.NONE;
        }
        throw noMethod(d, name);
    }

    private PySet toSet(Object o) {
        if (o instanceof PySet) return (PySet) o;
        PySet s = new PySet();
        Vector v = in.toVec(o);
        for (int i = 0; i < v.size(); i++) s.add(v.elementAt(i));
        return s;
    }

    private Object setMethod(PySet s, String name, Object[] a) {
        if (name.equals("add")) {
            need(a, 1, "add");
            s.add(a[0]);
            return PythonInterpreter.NONE;
        }
        if (name.equals("remove")) {
            need(a, 1, "remove");
            if (s.d.remove(a[0]) == null) throw err("KeyError", in.repr(a[0]));
            return PythonInterpreter.NONE;
        }
        if (name.equals("discard")) {
            need(a, 1, "discard");
            s.d.remove(a[0]);
            return PythonInterpreter.NONE;
        }
        if (name.equals("pop")) {
            if (s.size() == 0) throw err("KeyError", "'pop from an empty set'");
            Object k = ((Object[]) s.d.order.elementAt(0))[0];
            s.d.remove(k);
            return k;
        }
        if (name.equals("clear")) {
            s.d.clear();
            return PythonInterpreter.NONE;
        }
        if (name.equals("copy")) return s.copy();
        if (name.equals("union") || name.equals("intersection") || name.equals("difference")
                || name.equals("symmetric_difference")) {
            int op = name.equals("union") ? PyNode.BOR : name.equals("intersection") ? PyNode.BAND
                   : name.equals("difference") ? PyNode.SUB : PyNode.BXOR;
            Object r = s;
            if (a.length == 0) return s.copy();
            for (int i = 0; i < a.length; i++) r = in.binop(op, r, toSet(a[i]));
            return r;
        }
        if (name.equals("update")) {
            for (int i = 0; i < a.length; i++) {
                Vector v = in.toVec(a[i]);
                for (int j = 0; j < v.size(); j++) s.add(v.elementAt(j));
            }
            return PythonInterpreter.NONE;
        }
        if (name.equals("issubset") || name.equals("issuperset") || name.equals("isdisjoint")) {
            need(a, 1, name);
            PySet o = toSet(a[0]);
            PySet small = name.equals("issuperset") ? o : s;
            PySet big = name.equals("issuperset") ? s : o;
            Vector items = small.items();
            if (name.equals("isdisjoint")) {
                for (int i = 0; i < items.size(); i++) if (big.contains(items.elementAt(i))) return Boolean.FALSE;
                return Boolean.TRUE;
            }
            for (int i = 0; i < items.size(); i++) if (!big.contains(items.elementAt(i))) return Boolean.FALSE;
            return Boolean.TRUE;
        }
        throw noMethod(s, name);
    }

    private Object tupleMethod(PyTuple t, String name, Object[] a) {
        need(a, 1, name);
        if (name.equals("index")) {
            for (int i = 0; i < t.a.length; i++) if (in.eqv(t.a[i], a[0])) return L(i);
            throw err("ValueError", "tuple.index(x): x not in tuple");
        }
        if (name.equals("count")) {
            long c = 0;
            for (int i = 0; i < t.a.length; i++) if (in.eqv(t.a[i], a[0])) c++;
            return L(c);
        }
        throw noMethod(t, name);
    }
}
