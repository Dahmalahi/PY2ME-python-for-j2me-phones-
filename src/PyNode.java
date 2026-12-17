/**
 * AST node for the PY2ME interpreter. One generic class keeps the parser and
 * evaluator small: "kind" says what the node is, the other fields are used
 * according to the kind (documented next to each constant).
 */
final class PyNode {

    // ---- node kinds --------------------------------------------------
    // expressions
    static final int CONST   = 1;   // val
    static final int NAME    = 2;   // name
    static final int BIN     = 3;   // op, a, b
    static final int UNARY   = 4;   // op, a
    static final int NOT     = 5;   // a
    static final int AND     = 6;   // a, b
    static final int OR      = 7;   // a, b
    static final int CMP     = 8;   // a, list = rights, ops
    static final int CALL    = 9;   // a = func, list = args, names/list2 = keyword names/values
    static final int ATTR    = 10;  // a, name
    static final int INDEX   = 11;  // a, b (b may be SLICE)
    static final int SLICE   = 12;  // a, b, c (each may be null)
    static final int LIST    = 13;  // list
    static final int TUPLE   = 14;  // list
    static final int SET     = 15;  // list
    static final int DICT    = 16;  // list = keys, list2 = values
    static final int COMP    = 17;  // op = COMP_*, a = element (dict: value), b = dict key, list = COMPFOR
    static final int COMPFOR = 18;  // a = target, b = iterable, list = conditions
    static final int LAMBDA  = 19;  // val = PyParams, a = body expression
    static final int IFEXP   = 20;  // a = cond, b = then, c = else
    static final int FSTR    = 21;  // list = parts (CONST or FMT)
    static final int FMT     = 22;  // a = expr, name = conversion or null, b = spec FSTR or null
    static final int STAR    = 23;  // a  (*x in calls / targets)
    static final int DSTAR   = 24;  // a  (**x in calls)
    // statements
    static final int EXPR    = 30;  // a
    static final int ASSIGN  = 31;  // list = targets, a = value
    static final int AUG     = 32;  // op, a = target, b = value
    static final int PASS    = 33;
    static final int BREAK   = 34;
    static final int CONTINUE = 35;
    static final int RETURN  = 36;  // a (may be null)
    static final int IF      = 37;  // a, list = body, list2 = else (may be null)
    static final int WHILE   = 38;  // a, list = body, list2 = else
    static final int FOR     = 39;  // a = target, b = iterable, list = body, list2 = else
    static final int DEF     = 40;  // name, val = PyParams, list = body, list3 = decorators
    static final int CLASS   = 41;  // name, list = body, list2 = bases, list3 = decorators
    static final int TRY     = 42;  // list = body, list2 = handlers, b = else BLOCK, c = finally BLOCK
    static final int HANDLER = 43;  // a = type expr or null, name = bind name, list = body
    static final int RAISE   = 44;  // a (may be null)
    static final int ASSERT  = 45;  // a, b = message
    static final int GLOBAL  = 46;  // names
    static final int NONLOCAL = 47; // names
    static final int DEL     = 48;  // list
    static final int IMPORT  = 49;  // names = modules, names2 = aliases
    static final int FROM    = 50;  // name = module, names = items (null = *), names2 = aliases
    static final int WITH    = 51;  // a = context expr, b = target or null, list = body
    static final int BLOCK   = 52;  // list
    static final int YIELD   = 53;  // a (may be null), op = 1 for "yield from"   [3.1.1]
    static final int NAMED   = 54;  // name := a                                   [3.1.1]

    // ---- binary / unary operators -----------------------------------
    static final int ADD = 1, SUB = 2, MUL = 3, DIV = 4, FDIV = 5, MOD = 6, POW = 7,
                     LSH = 8, RSH = 9, BAND = 10, BOR = 11, BXOR = 12,
                     NEG = 13, POS = 14, INV = 15;

    // ---- comparison operators ---------------------------------------
    static final int EQ = 1, NE = 2, LT = 3, LE = 4, GT = 5, GE = 6,
                     IN = 7, NOTIN = 8, IS = 9, ISNOT = 10;

    // ---- comprehension flavours -------------------------------------
    static final int COMP_LIST = 0, COMP_SET = 1, COMP_DICT = 2, COMP_GEN = 3;

    final int kind;
    final int line;
    int op;
    PyNode a, b, c;
    PyNode[] list, list2, list3;
    String name;
    String[] names, names2;
    int[] ops;
    Object val;

    PyNode(int kind, int line) {
        this.kind = kind;
        this.line = line;
    }
}

/** Parameter list of a def or lambda. */
final class PyParams {
    String[] names;
    PyNode[] defaults;   // same length as names, null entries = required
    String varArg;       // *args name or null
    String kwArg;        // **kwargs name or null
    int nPos = -1;       // [3.1.1] params that take positional args (-1 = all); keyword-only after * 
}
