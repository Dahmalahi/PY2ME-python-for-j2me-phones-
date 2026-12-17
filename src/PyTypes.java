import java.util.Hashtable;
import java.util.Vector;

/*
 * Runtime value types of the PY2ME interpreter.
 *
 * Python value      -> Java representation
 *   None            -> PyNone.NONE
 *   bool            -> java.lang.Boolean
 *   int             -> java.lang.Long
 *   float           -> java.lang.Double
 *   str             -> java.lang.String
 *   list            -> PyList      tuple -> PyTuple
 *   dict            -> PyDict      set   -> PySet
 *   function        -> PyFunc / PyBuiltin / PyBound / PyBoundBuiltin
 *   class/instance  -> PyClass / PyObject
 */

final class PyNone {
    static final PyNone NONE = new PyNone();
    private PyNone() { }
    public String toString() { return "None"; }
}

final class PyList {
    Vector v;
    PyList() { v = new Vector(); }
    PyList(Vector v) { this.v = v; }
}

final class PyTuple {
    final Object[] a;
    static final PyTuple EMPTY = new PyTuple(new Object[0]);

    PyTuple(Object[] a) { this.a = a; }

    public boolean equals(Object o) {
        if (!(o instanceof PyTuple)) return false;
        PyTuple t = (PyTuple) o;
        if (t.a.length != a.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (!PyOps.eq(a[i], t.a[i])) return false;
        }
        return true;
    }

    public int hashCode() {
        int h = 17;
        for (int i = 0; i < a.length; i++) h = h * 31 + PyOps.hash(a[i]);
        return h;
    }
}

/** Insertion-ordered dictionary. */
final class PyDict {
    private final Hashtable map = new Hashtable();   // normalised key -> Object[]{key, value}
    final Vector order = new Vector();               // Object[] entries, insertion order

    int size() { return order.size(); }

    Object get(Object k) {
        Object[] e = (Object[]) map.get(PyOps.normKey(k));
        return e == null ? null : e[1];
    }

    boolean containsKey(Object k) { return map.containsKey(PyOps.normKey(k)); }

    void put(Object k, Object v) {
        Object nk = PyOps.normKey(k);
        Object[] e = (Object[]) map.get(nk);
        if (e != null) {
            e[1] = v;
        } else {
            e = new Object[] { k, v };
            map.put(nk, e);
            order.addElement(e);
        }
    }

    Object remove(Object k) {
        Object[] e = (Object[]) map.remove(PyOps.normKey(k));
        if (e == null) return null;
        order.removeElement(e);
        return e[1];
    }

    void clear() {
        map.clear();
        order.removeAllElements();
    }

    Vector keys() {
        Vector out = new Vector(order.size());
        for (int i = 0; i < order.size(); i++) out.addElement(((Object[]) order.elementAt(i))[0]);
        return out;
    }

    Vector values() {
        Vector out = new Vector(order.size());
        for (int i = 0; i < order.size(); i++) out.addElement(((Object[]) order.elementAt(i))[1]);
        return out;
    }

    PyDict copy() {
        PyDict d = new PyDict();
        for (int i = 0; i < order.size(); i++) {
            Object[] e = (Object[]) order.elementAt(i);
            d.put(e[0], e[1]);
        }
        return d;
    }
}

final class PySet {
    final PyDict d = new PyDict();   // value == key

    int size() { return d.size(); }
    boolean contains(Object o) { return d.containsKey(o); }
    void add(Object o) { d.put(o, o); }
    Vector items() { return d.keys(); }
    PySet copy() {
        PySet s = new PySet();
        Vector it = d.keys();
        for (int i = 0; i < it.size(); i++) s.add(it.elementAt(i));
        return s;
    }
}

final class PyRange {
    final long start, stop, step;
    PyRange(long start, long stop, long step) {
        this.start = start;
        this.stop = stop;
        this.step = step;
    }
    long length() {
        if (step > 0) return stop > start ? (stop - start + step - 1) / step : 0;
        return start > stop ? (start - stop - step - 1) / (-step) : 0;
    }
}

final class PySlice {
    final Object lo, hi, step;   // Long or PyNone.NONE
    PySlice(Object lo, Object hi, Object step) {
        this.lo = lo;
        this.hi = hi;
        this.step = step;
    }
}

/** Iterator protocol: next() returns null when exhausted. */
abstract class PyIt {
    abstract Object next();
}

final class VecIt extends PyIt {
    private final Vector v;
    private int i = 0;
    VecIt(Vector v) { this.v = v; }
    Object next() { return i < v.size() ? v.elementAt(i++) : null; }
}

final class RangeIt extends PyIt {
    private long i;
    private final long stop, step;
    RangeIt(PyRange r) {
        i = r.start;
        stop = r.stop;
        step = r.step;
    }
    Object next() {
        if (step > 0 ? i >= stop : i <= stop) return null;
        Object r = PythonInterpreter.mkInt(i);
        i += step;
        return r;
    }
}

final class PyScope {
    final Hashtable vars = new Hashtable();
    final PyScope parent;      // enclosing scope (closure chain)
    final PyScope globals;     // module scope, null for the module scope itself
    Hashtable globalDecl;      // names declared 'global'
    Hashtable nonlocalDecl;    // names declared 'nonlocal'
    PyFunc fn;                 // function being executed (for super())
    Object self0;              // first argument (for super())
    boolean isClass;

    PyScope(PyScope parent, PyScope globals) {
        this.parent = parent;
        this.globals = globals;
    }

    PyScope root() { return globals != null ? globals : this; }
}

final class PyFunc {
    String name;
    PyParams params;
    Object[] defaults;         // evaluated defaults, null = required
    PyNode[] body;
    PyNode exprBody;           // lambda
    PyScope closure;
    PyClass owner;             // class this function was defined in
    boolean isGen;             // [3.1.1] contains yield: runs eagerly, returns an iterator
}

final class PyClass {
    final String name;
    final PyClass[] bases;
    final Hashtable attrs = new Hashtable();
    final boolean isException;
    private Vector mroCache;

    PyClass(String name, PyClass[] bases, boolean forceException) {
        this.name = name;
        this.bases = bases;
        boolean ex = forceException;
        for (int i = 0; i < bases.length; i++) if (bases[i].isException) ex = true;
        isException = ex;
    }

    Vector mro() {
        if (mroCache == null) {
            Vector all = new Vector();
            collect(this, all);
            Vector out = new Vector();
            for (int i = 0; i < all.size(); i++) {      // keep the last occurrence of each class
                Object c = all.elementAt(i);
                boolean later = false;
                for (int j = i + 1; j < all.size(); j++) {
                    if (all.elementAt(j) == c) { later = true; break; }
                }
                if (!later) out.addElement(c);
            }
            mroCache = out;
        }
        return mroCache;
    }

    private static void collect(PyClass c, Vector out) {
        out.addElement(c);
        for (int i = 0; i < c.bases.length; i++) collect(c.bases[i], out);
    }

    Object lookup(String n) {
        Vector m = mro();
        for (int i = 0; i < m.size(); i++) {
            Object v = ((PyClass) m.elementAt(i)).attrs.get(n);
            if (v != null) return v;
        }
        return null;
    }

    boolean isSub(PyClass other) { return mro().contains(other); }
}

final class PyObject {
    final PyClass cls;
    final Hashtable attrs = new Hashtable();
    PyObject(PyClass cls) { this.cls = cls; }
}

final class PyBound {
    final Object self;
    final PyFunc fn;
    PyBound(Object self, PyFunc fn) {
        this.self = self;
        this.fn = fn;
    }
}

/** Method of a built-in type, e.g. "abc".upper */
final class PyBoundBuiltin {
    final Object self;
    final String name;
    PyBoundBuiltin(Object self, String name) {
        this.self = self;
        this.name = name;
    }
}

final class PyBuiltin {
    final int id;
    final String name;
    final boolean isType;
    PyBuiltin(int id, String name, boolean isType) {
        this.id = id;
        this.name = name;
        this.isType = isType;
    }
}

final class PyModule {
    final String name;
    final Hashtable attrs = new Hashtable();
    PyModule(String name) { this.name = name; }
}

final class PySuper {
    final PyClass owner;
    final Object self;
    PySuper(PyClass owner, Object self) {
        this.owner = owner;
        this.self = self;
    }
}

/** A Python exception travelling through Java code. */
final class PyError extends RuntimeException {
    final PyObject exc;
    final int line;
    PyError(PyObject exc, String text, int line) {
        super(text);
        this.exc = exc;
        this.line = line;
    }
}

/** Thrown to abort a running script (Stop pressed). */
final class PyStop extends RuntimeException {
    PyStop() { super("stopped"); }
}

/** Equality / hashing that does not need the interpreter. */
final class PyOps {
    private PyOps() { }

    /** Key used inside Hashtable so that 1 == 1.0 == True, as in Python. */
    static Object normKey(Object k) {
        if (k instanceof Boolean) return PythonInterpreter.mkInt(((Boolean) k).booleanValue() ? 1 : 0);
        if (k instanceof Double) {
            double d = ((Double) k).doubleValue();
            if (d == Math.floor(d) && Math.abs(d) < 9.0e18) return PythonInterpreter.mkInt((long) d);
            return k;
        }
        if (k instanceof PyList || k instanceof PyDict || k instanceof PySet) {
            throw new RuntimeException("TypeError: unhashable type: '" + PythonInterpreter.typeName(k) + "'");
        }
        return k;
    }

    static boolean isNum(Object o) {
        return o instanceof Long || o instanceof Double || o instanceof Boolean || o instanceof BigInt;
    }

    static double num(Object o) {
        if (o instanceof BigInt) return ((BigInt) o).toDouble();
        if (o instanceof Long) return ((Long) o).doubleValue();
        if (o instanceof Double) return ((Double) o).doubleValue();
        return ((Boolean) o).booleanValue() ? 1.0 : 0.0;
    }

    static boolean eq(Object a, Object b) {
        if (a == b) return true;
        if (isNum(a) && isNum(b)) {
            if (a instanceof Double || b instanceof Double) return num(a) == num(b);
            if (a instanceof BigInt || b instanceof BigInt) return PythonInterpreter.big(a).equals(PythonInterpreter.big(b));
            return PythonInterpreter.asLong(a) == PythonInterpreter.asLong(b);
        }
        if (a instanceof String) return a.equals(b);
        if (a instanceof PyList && b instanceof PyList) {
            Vector x = ((PyList) a).v, y = ((PyList) b).v;
            if (x.size() != y.size()) return false;
            for (int i = 0; i < x.size(); i++) if (!eq(x.elementAt(i), y.elementAt(i))) return false;
            return true;
        }
        if (a instanceof PyTuple && b instanceof PyTuple) return a.equals(b);
        if (a instanceof PyDict && b instanceof PyDict) {
            PyDict x = (PyDict) a, y = (PyDict) b;
            if (x.size() != y.size()) return false;
            for (int i = 0; i < x.order.size(); i++) {
                Object[] e = (Object[]) x.order.elementAt(i);
                Object o = y.get(e[0]);
                if (o == null || !eq(e[1], o)) return false;
            }
            return true;
        }
        if (a instanceof PySet && b instanceof PySet) {
            PySet x = (PySet) a, y = (PySet) b;
            if (x.size() != y.size()) return false;
            Vector it = x.items();
            for (int i = 0; i < it.size(); i++) if (!y.contains(it.elementAt(i))) return false;
            return true;
        }
        return false;
    }

    static int hash(Object o) {
        if (o instanceof String || o instanceof PyTuple) return o.hashCode();
        if (isNum(o)) {
            Object k = normKey(o);
            return k.hashCode();
        }
        if (o instanceof PyList || o instanceof PyDict || o instanceof PySet) {
            throw new RuntimeException("TypeError: unhashable type: '" + PythonInterpreter.typeName(o) + "'");
        }
        return System.identityHashCode(o);
    }
}
