/** [3.1.2] Built-in library subsets for PY2ME, shipped as Python source (generated from tools/compat/*.py). */
final class PyCompat {
    private PyCompat() { }

    /** Names of the built-in subset modules (Library manager). */
    static final String[] NAMES = { "string", "collections", "functools", "itertools", "copy", "json", "typing", "__future__", "abc", "textwrap", "requests", "e32", "appuifw", "audio", "sysinfo", "re", "datetime", "key_codes", "graphics", "icons", "base64", "binascii", "bisect", "calendar", "contextlib", "csv", "enum", "fnmatch", "fractions", "hashlib", "heapq", "html", "io", "logging", "operator", "pprint", "queue", "secrets", "statistics", "struct", "threading", "types", "uuid" };

    static final String STRING =
        "# PY2ME string module (desktop-compatible subset)\n" +
        "ascii_lowercase = 'abcdefghijklmnopqrstuvwxyz'\n" +
        "ascii_uppercase = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'\n" +
        "ascii_letters = ascii_lowercase + ascii_uppercase\n" +
        "digits = '0123456789'\n" +
        "hexdigits = '0123456789abcdefABCDEF'\n" +
        "octdigits = '01234567'\n" +
        "punctuation = '!\"#$%&\\'()*+,-./:;<=>?@[\\\\]^_`{|}~'\n" +
        "whitespace = ' \\t\\n\\r\\x0b\\x0c'\n" +
        "printable = digits + ascii_letters + punctuation + whitespace\n" +
        "\n" +
        "def capwords(s, sep=None):\n" +
        "    parts = s.split(sep)\n" +
        "    out = []\n" +
        "    for p in parts:\n" +
        "        out.append(p[:1].upper() + p[1:].lower())\n" +
        "    return (sep if sep is not None else ' ').join(out)\n" +
        "\n";

    static final String COLLECTIONS =
        "# PY2ME collections (desktop-compatible subset): defaultdict, Counter, deque, OrderedDict, namedtuple\n" +
        "class defaultdict:\n" +
        "    def __init__(self, default_factory=None, *args):\n" +
        "        self.default_factory = default_factory\n" +
        "        self._d = dict(*args)\n" +
        "    def __getitem__(self, k):\n" +
        "        if k in self._d:\n" +
        "            return self._d[k]\n" +
        "        if self.default_factory is None:\n" +
        "            raise KeyError(k)\n" +
        "        v = self.default_factory()\n" +
        "        self._d[k] = v\n" +
        "        return v\n" +
        "    def __setitem__(self, k, v):\n" +
        "        self._d[k] = v\n" +
        "    def __delitem__(self, k):\n" +
        "        del self._d[k]\n" +
        "    def __contains__(self, k):\n" +
        "        return k in self._d\n" +
        "    def __len__(self):\n" +
        "        return len(self._d)\n" +
        "    def __iter__(self):\n" +
        "        return iter(list(self._d.keys()))\n" +
        "    def __repr__(self):\n" +
        "        return 'defaultdict(' + repr(self.default_factory) + ', ' + repr(self._d) + ')'\n" +
        "    def __str__(self):\n" +
        "        return self.__repr__()\n" +
        "    def get(self, k, d=None):\n" +
        "        return self._d.get(k, d)\n" +
        "    def keys(self):\n" +
        "        return self._d.keys()\n" +
        "    def values(self):\n" +
        "        return self._d.values()\n" +
        "    def items(self):\n" +
        "        return self._d.items()\n" +
        "    def pop(self, k, *d):\n" +
        "        return self._d.pop(k, *d)\n" +
        "    def setdefault(self, k, d=None):\n" +
        "        return self._d.setdefault(k, d)\n" +
        "    def update(self, *a, **kw):\n" +
        "        self._d.update(*a, **kw)\n" +
        "    def clear(self):\n" +
        "        self._d.clear()\n" +
        "    def copy(self):\n" +
        "        n = defaultdict(self.default_factory)\n" +
        "        n._d = dict(self._d)\n" +
        "        return n\n" +
        "\n" +
        "def OrderedDict(*args, **kw):\n" +
        "    # PY2ME dicts keep insertion order already\n" +
        "    d = dict(*args)\n" +
        "    d.update(kw)\n" +
        "    return d\n" +
        "\n" +
        "class Counter:\n" +
        "    def __init__(self, iterable=None, **kw):\n" +
        "        self._d = {}\n" +
        "        if iterable is not None:\n" +
        "            self.update(iterable)\n" +
        "        for k in kw:\n" +
        "            self._d[k] = kw[k]\n" +
        "    def update(self, iterable):\n" +
        "        if isinstance(iterable, dict):\n" +
        "            for k in iterable:\n" +
        "                self._d[k] = self._d.get(k, 0) + iterable[k]\n" +
        "        else:\n" +
        "            for x in iterable:\n" +
        "                self._d[x] = self._d.get(x, 0) + 1\n" +
        "    def __getitem__(self, k):\n" +
        "        return self._d.get(k, 0)\n" +
        "    def __setitem__(self, k, v):\n" +
        "        self._d[k] = v\n" +
        "    def __contains__(self, k):\n" +
        "        return k in self._d\n" +
        "    def __len__(self):\n" +
        "        return len(self._d)\n" +
        "    def __iter__(self):\n" +
        "        return iter(list(self._d.keys()))\n" +
        "    def keys(self):\n" +
        "        return self._d.keys()\n" +
        "    def values(self):\n" +
        "        return self._d.values()\n" +
        "    def items(self):\n" +
        "        return self._d.items()\n" +
        "    def get(self, k, d=None):\n" +
        "        return self._d.get(k, d)\n" +
        "    def total(self):\n" +
        "        return sum(self._d.values())\n" +
        "    def most_common(self, n=None):\n" +
        "        pairs = sorted(self._d.items(), key=lambda p: -p[1])\n" +
        "        return pairs if n is None else pairs[:n]\n" +
        "    def elements(self):\n" +
        "        out = []\n" +
        "        for k in self._d:\n" +
        "            for i in range(self._d[k]):\n" +
        "                out.append(k)\n" +
        "        return out\n" +
        "    def __repr__(self):\n" +
        "        return 'Counter(' + repr(dict(self.most_common())) + ')'\n" +
        "    def __str__(self):\n" +
        "        return self.__repr__()\n" +
        "\n" +
        "class deque:\n" +
        "    def __init__(self, iterable=(), maxlen=None):\n" +
        "        self.maxlen = maxlen\n" +
        "        self._l = []\n" +
        "        for x in iterable:\n" +
        "            self.append(x)\n" +
        "    def append(self, x):\n" +
        "        self._l.append(x)\n" +
        "        if self.maxlen is not None and len(self._l) > self.maxlen:\n" +
        "            self._l.pop(0)\n" +
        "    def appendleft(self, x):\n" +
        "        self._l.insert(0, x)\n" +
        "        if self.maxlen is not None and len(self._l) > self.maxlen:\n" +
        "            self._l.pop()\n" +
        "    def pop(self):\n" +
        "        if not self._l:\n" +
        "            raise IndexError('pop from an empty deque')\n" +
        "        return self._l.pop()\n" +
        "    def popleft(self):\n" +
        "        if not self._l:\n" +
        "            raise IndexError('pop from an empty deque')\n" +
        "        return self._l.pop(0)\n" +
        "    def extend(self, it):\n" +
        "        for x in it:\n" +
        "            self.append(x)\n" +
        "    def extendleft(self, it):\n" +
        "        for x in it:\n" +
        "            self.appendleft(x)\n" +
        "    def rotate(self, n=1):\n" +
        "        if self._l:\n" +
        "            n = n % len(self._l)\n" +
        "            self._l = self._l[-n:] + self._l[:-n]\n" +
        "    def clear(self):\n" +
        "        self._l = []\n" +
        "    def __len__(self):\n" +
        "        return len(self._l)\n" +
        "    def __iter__(self):\n" +
        "        return iter(list(self._l))\n" +
        "    def __getitem__(self, i):\n" +
        "        return self._l[i]\n" +
        "    def __setitem__(self, i, v):\n" +
        "        self._l[i] = v\n" +
        "    def __contains__(self, x):\n" +
        "        return x in self._l\n" +
        "    def __repr__(self):\n" +
        "        return 'deque(' + repr(self._l) + ')'\n" +
        "    def __str__(self):\n" +
        "        return self.__repr__()\n" +
        "\n" +
        "def namedtuple(typename, field_names, defaults=None):\n" +
        "    if isinstance(field_names, str):\n" +
        "        field_names = field_names.replace(',', ' ').split()\n" +
        "    fields = list(field_names)\n" +
        "    defs = list(defaults) if defaults else []\n" +
        "    class _NT:\n" +
        "        _fields = tuple(fields)\n" +
        "        def __init__(self, *args, **kw):\n" +
        "            vals = list(args)\n" +
        "            need = len(fields) - len(vals)\n" +
        "            for i in range(len(vals), len(fields)):\n" +
        "                f = fields[i]\n" +
        "                if f in kw:\n" +
        "                    vals.append(kw[f])\n" +
        "                else:\n" +
        "                    j = i - (len(fields) - len(defs))\n" +
        "                    if j < 0:\n" +
        "                        raise TypeError(typename + '() missing argument: ' + f)\n" +
        "                    vals.append(defs[j])\n" +
        "            for i in range(len(fields)):\n" +
        "                setattr(self, fields[i], vals[i])\n" +
        "        def __getitem__(self, i):\n" +
        "            return getattr(self, fields[i])\n" +
        "        def __len__(self):\n" +
        "            return len(fields)\n" +
        "        def __iter__(self):\n" +
        "            return iter([getattr(self, f) for f in fields])\n" +
        "        def __eq__(self, o):\n" +
        "            return list(self) == list(o)\n" +
        "        def _asdict(self):\n" +
        "            return {f: getattr(self, f) for f in fields}\n" +
        "        def _replace(self, **kw):\n" +
        "            d = self._asdict()\n" +
        "            d.update(kw)\n" +
        "            return _NT(**d)\n" +
        "        def __repr__(self):\n" +
        "            return typename + '(' + ', '.join([f + '=' + repr(getattr(self, f)) for f in fields]) + ')'\n" +
        "        def __str__(self):\n" +
        "            return self.__repr__()\n" +
        "    return _NT\n" +
        "\n";

    static final String FUNCTOOLS =
        "# PY2ME functools (desktop-compatible subset)\n" +
        "class _Missing:\n" +
        "    pass\n" +
        "_MISSING = _Missing()\n" +
        "\n" +
        "def reduce(fn, seq, initial=_MISSING):\n" +
        "    it = list(seq)\n" +
        "    if initial is _MISSING:\n" +
        "        if not it:\n" +
        "            raise TypeError('reduce() of empty sequence with no initial value')\n" +
        "        acc = it[0]\n" +
        "        it = it[1:]\n" +
        "    else:\n" +
        "        acc = initial\n" +
        "    for x in it:\n" +
        "        acc = fn(acc, x)\n" +
        "    return acc\n" +
        "\n" +
        "def partial(fn, *args, **kw):\n" +
        "    def call(*a, **k):\n" +
        "        kk = dict(kw)\n" +
        "        kk.update(k)\n" +
        "        return fn(*(args + a), **kk)\n" +
        "    return call\n" +
        "\n" +
        "def wraps(wrapped):\n" +
        "    def deco(f):\n" +
        "        return f\n" +
        "    return deco\n" +
        "\n" +
        "def lru_cache(maxsize=128):\n" +
        "    def deco(fn):\n" +
        "        cache = {}\n" +
        "        def call(*args):\n" +
        "            if args in cache:\n" +
        "                return cache[args]\n" +
        "            v = fn(*args)\n" +
        "            cache[args] = v\n" +
        "            return v\n" +
        "        return call\n" +
        "    if callable(maxsize):\n" +
        "        return deco(maxsize)\n" +
        "    return deco\n" +
        "\n" +
        "cache = lru_cache\n" +
        "\n" +
        "def cmp_to_key(cmp):\n" +
        "    class K:\n" +
        "        def __init__(self, obj):\n" +
        "            self.obj = obj\n" +
        "        def __lt__(self, o):\n" +
        "            return cmp(self.obj, o.obj) < 0\n" +
        "        def __gt__(self, o):\n" +
        "            return cmp(self.obj, o.obj) > 0\n" +
        "        def __eq__(self, o):\n" +
        "            return cmp(self.obj, o.obj) == 0\n" +
        "        def __le__(self, o):\n" +
        "            return cmp(self.obj, o.obj) <= 0\n" +
        "        def __ge__(self, o):\n" +
        "            return cmp(self.obj, o.obj) >= 0\n" +
        "    return K\n" +
        "\n";

    static final String ITERTOOLS =
        "# PY2ME itertools (desktop-compatible subset). count, cycle, repeat, chain, islice, accumulate,\n" +
        "# takewhile, dropwhile, starmap, compress, pairwise are lazy generators (endless ones work);\n" +
        "# product, permutations, combinations, zip_longest and groupby compute their results at once.\n" +
        "def chain(*its):\n" +
        "    for it in its:\n" +
        "        for x in it:\n" +
        "            yield x\n" +
        "\n" +
        "def from_iterable(its):\n" +
        "    for it in its:\n" +
        "        for x in it:\n" +
        "            yield x\n" +
        "\n" +
        "def repeat(x, times=None):\n" +
        "    if times is None:\n" +
        "        while True:\n" +
        "            yield x\n" +
        "    else:\n" +
        "        for i in range(times):\n" +
        "            yield x\n" +
        "\n" +
        "def count(start=0, step=1):\n" +
        "    v = start\n" +
        "    while True:\n" +
        "        yield v\n" +
        "        v += step\n" +
        "\n" +
        "def cycle(it):\n" +
        "    saved = []\n" +
        "    for x in it:\n" +
        "        yield x\n" +
        "        saved.append(x)\n" +
        "    if saved:\n" +
        "        while True:\n" +
        "            for x in saved:\n" +
        "                yield x\n" +
        "\n" +
        "def islice(it, *args):\n" +
        "    if len(args) == 1:\n" +
        "        start, stop, step = 0, args[0], 1\n" +
        "    else:\n" +
        "        start = args[0] or 0\n" +
        "        stop = args[1]\n" +
        "        step = args[2] if len(args) > 2 and args[2] else 1\n" +
        "    i = 0\n" +
        "    nxt = start\n" +
        "    for x in it:\n" +
        "        if stop is not None and i >= stop:\n" +
        "            return\n" +
        "        if i == nxt:\n" +
        "            yield x\n" +
        "            nxt += step\n" +
        "        i += 1\n" +
        "\n" +
        "def accumulate(it, fn=None, initial=None):\n" +
        "    first = initial is None\n" +
        "    acc = initial\n" +
        "    if not first:\n" +
        "        yield acc\n" +
        "    for x in it:\n" +
        "        if first:\n" +
        "            acc = x\n" +
        "            first = False\n" +
        "        else:\n" +
        "            acc = fn(acc, x) if fn else acc + x\n" +
        "        yield acc\n" +
        "\n" +
        "def takewhile(pred, it):\n" +
        "    for x in it:\n" +
        "        if not pred(x):\n" +
        "            return\n" +
        "        yield x\n" +
        "\n" +
        "def dropwhile(pred, it):\n" +
        "    dropping = True\n" +
        "    for x in it:\n" +
        "        if dropping and pred(x):\n" +
        "            continue\n" +
        "        dropping = False\n" +
        "        yield x\n" +
        "\n" +
        "def starmap(fn, it):\n" +
        "    for a in it:\n" +
        "        yield fn(*a)\n" +
        "\n" +
        "def compress(data, sel):\n" +
        "    for d, s in zip(data, sel):\n" +
        "        if s:\n" +
        "            yield d\n" +
        "\n" +
        "def pairwise(it):\n" +
        "    prev = None\n" +
        "    first = True\n" +
        "    for x in it:\n" +
        "        if not first:\n" +
        "            yield (prev, x)\n" +
        "        prev = x\n" +
        "        first = False\n" +
        "\n" +
        "def tee(it, n=2):\n" +
        "    saved = list(it)\n" +
        "    return tuple([iter(saved) for i in range(n)])\n" +
        "\n" +
        "def product(*its, repeat=1):\n" +
        "    pools = [list(p) for p in its] * repeat\n" +
        "    res = [[]]\n" +
        "    for pool in pools:\n" +
        "        res = [r + [y] for r in res for y in pool]\n" +
        "    return iter([tuple(r) for r in res])\n" +
        "\n" +
        "def permutations(it, r=None):\n" +
        "    pool = list(it)\n" +
        "    n = len(pool)\n" +
        "    if r is None:\n" +
        "        r = n\n" +
        "    out = []\n" +
        "    def rec(prefix, used):\n" +
        "        if len(prefix) == r:\n" +
        "            out.append(tuple(prefix))\n" +
        "            return\n" +
        "        for i in range(n):\n" +
        "            if not used[i]:\n" +
        "                used[i] = True\n" +
        "                rec(prefix + [pool[i]], used)\n" +
        "                used[i] = False\n" +
        "    rec([], [False] * n)\n" +
        "    return iter(out)\n" +
        "\n" +
        "def combinations(it, r):\n" +
        "    pool = list(it)\n" +
        "    out = []\n" +
        "    def rec(start, prefix):\n" +
        "        if len(prefix) == r:\n" +
        "            out.append(tuple(prefix))\n" +
        "            return\n" +
        "        for i in range(start, len(pool)):\n" +
        "            rec(i + 1, prefix + [pool[i]])\n" +
        "    rec(0, [])\n" +
        "    return iter(out)\n" +
        "\n" +
        "def combinations_with_replacement(it, r):\n" +
        "    pool = list(it)\n" +
        "    out = []\n" +
        "    def rec(start, prefix):\n" +
        "        if len(prefix) == r:\n" +
        "            out.append(tuple(prefix))\n" +
        "            return\n" +
        "        for i in range(start, len(pool)):\n" +
        "            rec(i, prefix + [pool[i]])\n" +
        "    rec(0, [])\n" +
        "    return iter(out)\n" +
        "\n" +
        "def zip_longest(*its, fillvalue=None):\n" +
        "    ls = [list(i) for i in its]\n" +
        "    n = max([len(l) for l in ls]) if ls else 0\n" +
        "    return iter([tuple([l[i] if i < len(l) else fillvalue for l in ls]) for i in range(n)])\n" +
        "\n" +
        "def groupby(it, key=None):\n" +
        "    out = []\n" +
        "    cur = []\n" +
        "    ck = None\n" +
        "    first = True\n" +
        "    for x in it:\n" +
        "        k = key(x) if key else x\n" +
        "        if first or k != ck:\n" +
        "            if not first:\n" +
        "                out.append((ck, iter(cur)))\n" +
        "            cur = []\n" +
        "            ck = k\n" +
        "            first = False\n" +
        "        cur.append(x)\n" +
        "    if not first:\n" +
        "        out.append((ck, iter(cur)))\n" +
        "    return iter(out)\n" +
        "\n" +
        "\n";

    static final String COPY =
        "# PY2ME copy\n" +
        "def copy(x):\n" +
        "    if isinstance(x, list):\n" +
        "        return list(x)\n" +
        "    if isinstance(x, dict):\n" +
        "        return dict(x)\n" +
        "    if isinstance(x, set):\n" +
        "        return set(x)\n" +
        "    return x\n" +
        "\n" +
        "def deepcopy(x, memo=None):\n" +
        "    if isinstance(x, list):\n" +
        "        return [deepcopy(i) for i in x]\n" +
        "    if isinstance(x, tuple):\n" +
        "        return tuple([deepcopy(i) for i in x])\n" +
        "    if isinstance(x, dict):\n" +
        "        return {k: deepcopy(x[k]) for k in x}\n" +
        "    if isinstance(x, set):\n" +
        "        return set([deepcopy(i) for i in x])\n" +
        "    return x\n" +
        "\n";

    static final String JSON =
        "# PY2ME json (desktop-compatible subset: dumps, loads, dump, load)\n" +
        "class JSONDecodeError(ValueError):\n" +
        "    pass\n" +
        "\n" +
        "def _esc(s):\n" +
        "    out = []\n" +
        "    for c in s:\n" +
        "        if c == '\"':\n" +
        "            out.append('\\\\\"')\n" +
        "        elif c == '\\\\':\n" +
        "            out.append('\\\\\\\\')\n" +
        "        elif c == '\\n':\n" +
        "            out.append('\\\\n')\n" +
        "        elif c == '\\r':\n" +
        "            out.append('\\\\r')\n" +
        "        elif c == '\\t':\n" +
        "            out.append('\\\\t')\n" +
        "        elif ord(c) < 32:\n" +
        "            out.append('\\\\u' + ('0000' + hex(ord(c))[2:])[-4:])\n" +
        "        else:\n" +
        "            out.append(c)\n" +
        "    return '\"' + ''.join(out) + '\"'\n" +
        "\n" +
        "def dumps(obj, indent=None, sort_keys=False, separators=None, ensure_ascii=False, default=None):\n" +
        "    item_sep = ', '\n" +
        "    key_sep = ': '\n" +
        "    if separators:\n" +
        "        item_sep, key_sep = separators\n" +
        "    elif indent is not None:\n" +
        "        item_sep = ','\n" +
        "    def enc(o, level):\n" +
        "        if o is None:\n" +
        "            return 'null'\n" +
        "        if o is True:\n" +
        "            return 'true'\n" +
        "        if o is False:\n" +
        "            return 'false'\n" +
        "        if isinstance(o, (int, float)):\n" +
        "            return repr(o)\n" +
        "        if isinstance(o, str):\n" +
        "            return _esc(o)\n" +
        "        if isinstance(o, (list, tuple)):\n" +
        "            if not o:\n" +
        "                return '[]'\n" +
        "            parts = [enc(x, level + 1) for x in o]\n" +
        "            if indent is None:\n" +
        "                return '[' + item_sep.join(parts) + ']'\n" +
        "            pad = '\\n' + ' ' * (indent * (level + 1))\n" +
        "            return '[' + pad + (item_sep + pad).join(parts) + '\\n' + ' ' * (indent * level) + ']'\n" +
        "        if isinstance(o, dict):\n" +
        "            if not o:\n" +
        "                return '{}'\n" +
        "            keys = sorted(o.keys()) if sort_keys else list(o.keys())\n" +
        "            parts = [_esc(str(k)) + key_sep + enc(o[k], level + 1) for k in keys]\n" +
        "            if indent is None:\n" +
        "                return '{' + item_sep.join(parts) + '}'\n" +
        "            pad = '\\n' + ' ' * (indent * (level + 1))\n" +
        "            return '{' + pad + (item_sep + pad).join(parts) + '\\n' + ' ' * (indent * level) + '}'\n" +
        "        if default is not None:\n" +
        "            return enc(default(o), level)\n" +
        "        raise TypeError('Object of type ' + str(type(o)) + ' is not JSON serializable')\n" +
        "    return enc(obj, 0)\n" +
        "\n" +
        "def loads(s):\n" +
        "    st = {'i': 0}\n" +
        "    n = len(s)\n" +
        "    def ws():\n" +
        "        while st['i'] < n and s[st['i']] in ' \\t\\r\\n':\n" +
        "            st['i'] += 1\n" +
        "    def fail(msg):\n" +
        "        raise JSONDecodeError(msg + ' at char ' + str(st['i']))\n" +
        "    def val():\n" +
        "        ws()\n" +
        "        if st['i'] >= n:\n" +
        "            fail('Expecting value')\n" +
        "        c = s[st['i']]\n" +
        "        if c == '{':\n" +
        "            st['i'] += 1\n" +
        "            d = {}\n" +
        "            ws()\n" +
        "            if st['i'] < n and s[st['i']] == '}':\n" +
        "                st['i'] += 1\n" +
        "                return d\n" +
        "            while True:\n" +
        "                ws()\n" +
        "                if st['i'] >= n or s[st['i']] != '\"':\n" +
        "                    fail('Expecting property name')\n" +
        "                k = string()\n" +
        "                ws()\n" +
        "                if st['i'] >= n or s[st['i']] != ':':\n" +
        "                    fail(\"Expecting ':'\")\n" +
        "                st['i'] += 1\n" +
        "                d[k] = val()\n" +
        "                ws()\n" +
        "                if st['i'] < n and s[st['i']] == ',':\n" +
        "                    st['i'] += 1\n" +
        "                    continue\n" +
        "                if st['i'] < n and s[st['i']] == '}':\n" +
        "                    st['i'] += 1\n" +
        "                    return d\n" +
        "                fail(\"Expecting ',' or '}'\")\n" +
        "        if c == '[':\n" +
        "            st['i'] += 1\n" +
        "            l = []\n" +
        "            ws()\n" +
        "            if st['i'] < n and s[st['i']] == ']':\n" +
        "                st['i'] += 1\n" +
        "                return l\n" +
        "            while True:\n" +
        "                l.append(val())\n" +
        "                ws()\n" +
        "                if st['i'] < n and s[st['i']] == ',':\n" +
        "                    st['i'] += 1\n" +
        "                    continue\n" +
        "                if st['i'] < n and s[st['i']] == ']':\n" +
        "                    st['i'] += 1\n" +
        "                    return l\n" +
        "                fail(\"Expecting ',' or ']'\")\n" +
        "        if c == '\"':\n" +
        "            return string()\n" +
        "        if s[st['i']:st['i'] + 4] == 'true':\n" +
        "            st['i'] += 4\n" +
        "            return True\n" +
        "        if s[st['i']:st['i'] + 5] == 'false':\n" +
        "            st['i'] += 5\n" +
        "            return False\n" +
        "        if s[st['i']:st['i'] + 4] == 'null':\n" +
        "            st['i'] += 4\n" +
        "            return None\n" +
        "        j = st['i']\n" +
        "        while j < n and s[j] in '+-0123456789.eE':\n" +
        "            j += 1\n" +
        "        if j == st['i']:\n" +
        "            fail('Expecting value')\n" +
        "        t = s[st['i']:j]\n" +
        "        st['i'] = j\n" +
        "        if '.' in t or 'e' in t or 'E' in t:\n" +
        "            return float(t)\n" +
        "        return int(t)\n" +
        "    def string():\n" +
        "        st['i'] += 1\n" +
        "        out = []\n" +
        "        while st['i'] < n:\n" +
        "            c = s[st['i']]\n" +
        "            if c == '\"':\n" +
        "                st['i'] += 1\n" +
        "                return ''.join(out)\n" +
        "            if c == '\\\\':\n" +
        "                st['i'] += 1\n" +
        "                e = s[st['i']]\n" +
        "                if e == 'n':\n" +
        "                    out.append('\\n')\n" +
        "                elif e == 't':\n" +
        "                    out.append('\\t')\n" +
        "                elif e == 'r':\n" +
        "                    out.append('\\r')\n" +
        "                elif e == 'b':\n" +
        "                    out.append('\\b')\n" +
        "                elif e == 'f':\n" +
        "                    out.append('\\f')\n" +
        "                elif e == 'u':\n" +
        "                    out.append(chr(int(s[st['i'] + 1:st['i'] + 5], 16)))\n" +
        "                    st['i'] += 4\n" +
        "                else:\n" +
        "                    out.append(e)\n" +
        "                st['i'] += 1\n" +
        "                continue\n" +
        "            out.append(c)\n" +
        "            st['i'] += 1\n" +
        "        fail('Unterminated string')\n" +
        "    v = val()\n" +
        "    ws()\n" +
        "    if st['i'] != n:\n" +
        "        fail('Extra data')\n" +
        "    return v\n" +
        "\n" +
        "def dump(obj, fp, **kw):\n" +
        "    fp.write(dumps(obj, **kw))\n" +
        "\n" +
        "def load(fp):\n" +
        "    return loads(fp.read())\n" +
        "\n";

    static final String TYPING =
        "# PY2ME typing: names exist so desktop code imports cleanly; annotations are ignored.\n" +
        "class _T:\n" +
        "    def __getitem__(self, k):\n" +
        "        return self\n" +
        "    def __call__(self, *a, **k):\n" +
        "        return a[0] if a else None\n" +
        "Any = _T()\n" +
        "List = _T()\n" +
        "Dict = _T()\n" +
        "Tuple = _T()\n" +
        "Set = _T()\n" +
        "FrozenSet = _T()\n" +
        "Optional = _T()\n" +
        "Union = _T()\n" +
        "Callable = _T()\n" +
        "Iterable = _T()\n" +
        "Iterator = _T()\n" +
        "Generator = _T()\n" +
        "Sequence = _T()\n" +
        "Mapping = _T()\n" +
        "Type = _T()\n" +
        "TypeVar = _T()\n" +
        "NamedTuple = _T()\n" +
        "Literal = _T()\n" +
        "Final = _T()\n" +
        "ClassVar = _T()\n" +
        "NoReturn = _T()\n" +
        "TYPE_CHECKING = False\n" +
        "def cast(t, v):\n" +
        "    return v\n" +
        "def overload(f):\n" +
        "    return f\n" +
        "\n";

    static final String FUTURE =
        "# PY2ME __future__: accepted and ignored (PY2ME is already Python 3 style)\n" +
        "annotations = True\n" +
        "print_function = True\n" +
        "division = True\n" +
        "absolute_import = True\n" +
        "unicode_literals = True\n" +
        "generators = True\n" +
        "with_statement = True\n" +
        "\n";

    static final String ABC =
        "# PY2ME abc: ABC base and abstractmethod marker (not enforced)\n" +
        "class ABC:\n" +
        "    pass\n" +
        "ABCMeta = ABC\n" +
        "def abstractmethod(f):\n" +
        "    return f\n" +
        "\n";

    static final String TEXTWRAP =
        "# PY2ME textwrap (wrap, fill, dedent, indent, shorten)\n" +
        "def wrap(text, width=70):\n" +
        "    words = text.split()\n" +
        "    lines = []\n" +
        "    cur = ''\n" +
        "    for w in words:\n" +
        "        if cur and len(cur) + 1 + len(w) > width:\n" +
        "            lines.append(cur)\n" +
        "            cur = w\n" +
        "        else:\n" +
        "            cur = w if not cur else cur + ' ' + w\n" +
        "    if cur:\n" +
        "        lines.append(cur)\n" +
        "    return lines\n" +
        "\n" +
        "def fill(text, width=70):\n" +
        "    return '\\n'.join(wrap(text, width))\n" +
        "\n" +
        "def dedent(text):\n" +
        "    lines = text.split('\\n')\n" +
        "    m = None\n" +
        "    for l in lines:\n" +
        "        if l.strip():\n" +
        "            k = len(l) - len(l.lstrip())\n" +
        "            m = k if m is None or k < m else m\n" +
        "    if not m:\n" +
        "        return text\n" +
        "    return '\\n'.join([l[m:] if l.strip() else l.strip() for l in lines])\n" +
        "\n" +
        "def indent(text, prefix):\n" +
        "    return '\\n'.join([prefix + l if l.strip() else l for l in text.split('\\n')])\n" +
        "\n" +
        "def shorten(text, width, placeholder=' [...]'):\n" +
        "    t = ' '.join(text.split())\n" +
        "    if len(t) <= width:\n" +
        "        return t\n" +
        "    return t[:max(0, width - len(placeholder))].rstrip() + placeholder\n" +
        "\n";

    static final String REQUESTS =
        "# PY2ME requests (desktop-compatible subset). Uses http_request, which goes through\n" +
        "# the DASH proxy when a site blocks the phone or needs https.\n" +
        "import json as _json\n" +
        "\n" +
        "class RequestException(Exception):\n" +
        "    pass\n" +
        "\n" +
        "class Response:\n" +
        "    def __init__(self, url, status, text, ctype):\n" +
        "        self.url = url\n" +
        "        self.status_code = status\n" +
        "        self.text = text\n" +
        "        self.headers = {'Content-Type': ctype}\n" +
        "        self.ok = status < 400\n" +
        "        self.encoding = 'utf-8'\n" +
        "    def json(self):\n" +
        "        return _json.loads(self.text)\n" +
        "    def raise_for_status(self):\n" +
        "        if self.status_code >= 400:\n" +
        "            raise RequestException('HTTP ' + str(self.status_code) + ' for ' + self.url)\n" +
        "    def __repr__(self):\n" +
        "        return '<Response [' + str(self.status_code) + ']>'\n" +
        "\n" +
        "def _url(url, params):\n" +
        "    if not params:\n" +
        "        return url\n" +
        "    return url + ('&' if '?' in url else '?') + url_encode(params)\n" +
        "\n" +
        "def request(method, url, params=None, data=None, json=None, headers=None, timeout=None):\n" +
        "    ct = None\n" +
        "    if json is not None:\n" +
        "        data = _json.dumps(json)\n" +
        "        ct = 'application/json'\n" +
        "    st, text, typ = http_request(method, _url(url, params), data, headers, ct)\n" +
        "    return Response(url, st, text, typ)\n" +
        "\n" +
        "def get(url, params=None, headers=None, timeout=None):\n" +
        "    return request('GET', url, params=params, headers=headers)\n" +
        "\n" +
        "def post(url, data=None, json=None, headers=None, timeout=None):\n" +
        "    return request('POST', url, data=data, json=json, headers=headers)\n" +
        "\n";

    static final String E32 =
        "# py2me-lib: name=e32 version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME subset of the PyS60 \"e32\" module. Same names, same call style, so simple PyS60\n" +
        "# programs run unchanged. Not available: active-object timers that run in the background,\n" +
        "# start_exe, process control, drive/ROM tools (they return harmless defaults).\n" +
        "import time\n" +
        "\n" +
        "pys60_version = '2.0.0 (PY2ME subset)'\n" +
        "pys60_version_info = (2, 0, 0, 'py2me', 0)\n" +
        "s60_version_info = (3, 0)\n" +
        "\n" +
        "def in_emulator():\n" +
        "    return False\n" +
        "\n" +
        "def is_ui_thread():\n" +
        "    return True\n" +
        "\n" +
        "def ao_sleep(interval, callback=None):\n" +
        "    # PyS60: with a callback it returns at once and calls it later. PY2ME has one thread,\n" +
        "    # so the callback runs after the pause (the call blocks for `interval` seconds).\n" +
        "    time.sleep(interval)\n" +
        "    if callback is not None:\n" +
        "        callback()\n" +
        "\n" +
        "def ao_yield():\n" +
        "    time.sleep(0.01)\n" +
        "\n" +
        "def reset_inactivity():\n" +
        "    pass\n" +
        "\n" +
        "def drive_list():\n" +
        "    return ['E:']\n" +
        "\n" +
        "def file_copy(target, source):\n" +
        "    data = file_read(source)\n" +
        "    if data is None:\n" +
        "        raise IOError('cannot read ' + str(source))\n" +
        "    file_write(target, data)\n" +
        "\n" +
        "def ao_callgate(f):\n" +
        "    def gate(*args, **kw):\n" +
        "        return f(*args, **kw)\n" +
        "    return gate\n" +
        "\n" +
        "class Ao_lock:\n" +
        "    # wait() runs the program's \"event loop\": it shows the appuifw body (a Listbox is a\n" +
        "    # numbered menu on the console) until signal() is called or the exit key is chosen.\n" +
        "    def __init__(self):\n" +
        "        self.signalled = False\n" +
        "    def signal(self):\n" +
        "        self.signalled = True\n" +
        "    def wait(self):\n" +
        "        self.signalled = False\n" +
        "        import appuifw\n" +
        "        appuifw.run_loop(self)\n" +
        "\n" +
        "class Ao_timer:\n" +
        "    def __init__(self):\n" +
        "        self.cancelled = False\n" +
        "    def after(self, interval, callback=None):\n" +
        "        ao_sleep(interval, callback)\n" +
        "    def cancel(self):\n" +
        "        self.cancelled = True\n" +
        "\n";

    static final String APPUIFW =
        "# py2me-lib: name=appuifw version=1.1 target=py2me subset=yes requires=e32,graphics,key_codes\n" +
        "# PY2ME subset of the PyS60 \"appuifw\" module (console version).\n" +
        "#   note / query / popup_menu / selection_list / multi_selection_list: dialogs as text prompts\n" +
        "#   app.title, app.body (Text or Listbox), app.menu, app.exit_key_handler\n" +
        "#   Text, Listbox: console versions; Canvas: needs the PY2ME game screen (see gfx_*)\n" +
        "# Not available: Form, Content_handler, touch input, fonts, real soft keys.\n" +
        "\n" +
        "EEventKeyDown = 1\n" +
        "EEventKey = 2\n" +
        "EEventKeyUp = 3\n" +
        "\n" +
        "def note(text, type='info', global_=0):\n" +
        "    print('[' + str(type) + '] ' + str(text))\n" +
        "\n" +
        "def query(label, type, initial_value=None):\n" +
        "    if type == 'query':\n" +
        "        a = input(str(label) + ' (y/n) ')\n" +
        "        return a.strip().lower().startswith('y')\n" +
        "    s = input(str(label) + ' ')\n" +
        "    if s == '' and initial_value is not None:\n" +
        "        return initial_value\n" +
        "    if type == 'number':\n" +
        "        return int(s)\n" +
        "    if type == 'float':\n" +
        "        return float(s)\n" +
        "    return s\n" +
        "\n" +
        "def popup_menu(list, label=''):\n" +
        "    if label:\n" +
        "        print(label)\n" +
        "    for i in range(len(list)):\n" +
        "        item = list[i]\n" +
        "        print(str(i + 1) + ') ' + (item[0] + ' ' + item[1] if isinstance(item, tuple) else str(item)))\n" +
        "    s = input('> ').strip()\n" +
        "    if not s.isdigit():\n" +
        "        return None\n" +
        "    n = int(s) - 1\n" +
        "    return n if 0 <= n < len(list) else None\n" +
        "\n" +
        "def selection_list(choices, search_field=0):\n" +
        "    return popup_menu(choices)\n" +
        "\n" +
        "def multi_selection_list(choices, style='checkbox', search_field=0):\n" +
        "    for i in range(len(choices)):\n" +
        "        print(str(i + 1) + ') ' + str(choices[i]))\n" +
        "    s = input('numbers separated by spaces > ').split()\n" +
        "    return tuple([int(x) - 1 for x in s if x.isdigit() and 0 < int(x) <= len(choices)])\n" +
        "\n" +
        "class Text:\n" +
        "    def __init__(self, text=''):\n" +
        "        self.text = text\n" +
        "        self.style = 0\n" +
        "        self.color = 0\n" +
        "    def add(self, text):\n" +
        "        self.text += text\n" +
        "        print(text, end='')\n" +
        "    def set(self, text):\n" +
        "        self.text = text\n" +
        "        print(text)\n" +
        "    def get(self):\n" +
        "        return self.text\n" +
        "    def clear(self):\n" +
        "        self.text = ''\n" +
        "    def len(self):\n" +
        "        return len(self.text)\n" +
        "\n" +
        "class Listbox:\n" +
        "    def __init__(self, items, select_callback=None):\n" +
        "        self._items = items\n" +
        "        self._cb = select_callback\n" +
        "    def current(self):\n" +
        "        return 0\n" +
        "    def set_list(self, items, current=0):\n" +
        "        self._items = items\n" +
        "    def _show(self):\n" +
        "        for i in range(len(self._items)):\n" +
        "            item = self._items[i]\n" +
        "            print(str(i + 1) + ') ' + (item[0] if isinstance(item, tuple) else str(item)))\n" +
        "\n" +
        "_KEYMAP = {}\n" +
        "\n" +
        "def _init_keymap():\n" +
        "    import key_codes\n" +
        "    k = key_codes\n" +
        "    # Symbian key code -> (PY2ME key number for gfx_key_pressed, scan code)\n" +
        "    _KEYMAP[k.EKeyLeftArrow] = (2, k.EScancodeLeftArrow)\n" +
        "    _KEYMAP[k.EKeyRightArrow] = (5, k.EScancodeRightArrow)\n" +
        "    _KEYMAP[k.EKeyUpArrow] = (1, k.EScancodeUpArrow)\n" +
        "    _KEYMAP[k.EKeyDownArrow] = (6, k.EScancodeDownArrow)\n" +
        "    _KEYMAP[k.EKeySelect] = (8, k.EScancodeSelect)\n" +
        "    _KEYMAP[k.EKeyLeftSoftkey] = (-6, k.EScancodeLeftSoftkey)\n" +
        "    _KEYMAP[k.EKeyRightSoftkey] = (-7, k.EScancodeRightSoftkey)\n" +
        "    _KEYMAP[k.EKeyStar] = (42, k.EScancodeStar)\n" +
        "    _KEYMAP[k.EKeyHash] = (35, k.EScancodeHash)\n" +
        "    for d in range(10):\n" +
        "        _KEYMAP[48 + d] = (48 + d, 48 + d)\n" +
        "\n" +
        "class Canvas:\n" +
        "    # A drawing surface that fills the PY2ME game screen. Draw on it directly (line, rectangle,\n" +
        "    # ...) or blit a graphics.Image; call blit() once per frame. Keys: canvas.bind(code, callback)\n" +
        "    # or event_callback(event) with keys 'type', 'keycode', 'scancode', 'modifiers'.\n" +
        "    def __init__(self, redraw_callback=None, event_callback=None, resize_callback=None):\n" +
        "        import graphics\n" +
        "        self._g = graphics\n" +
        "        self.size = (gfx_width(), gfx_height())\n" +
        "        self.redraw_callback = redraw_callback\n" +
        "        self.event_callback = event_callback\n" +
        "        self._binds = {}\n" +
        "        self._down = {}\n" +
        "        self._scr = graphics.Image(-1, self.size)\n" +
        "        if not _KEYMAP:\n" +
        "            _init_keymap()\n" +
        "    def bind(self, key_code, callback, event_code=EEventKey):\n" +
        "        self._binds[key_code] = callback\n" +
        "    def clear(self, color=0xffffff):\n" +
        "        self._scr.clear(color)\n" +
        "    def line(self, coords, outline=0, width=1):\n" +
        "        self._scr.line(coords, outline, width)\n" +
        "    def rectangle(self, coords, outline=None, fill=None, width=1):\n" +
        "        self._scr.rectangle(coords, outline, fill, width)\n" +
        "    def ellipse(self, coords, outline=None, fill=None, width=1):\n" +
        "        self._scr.ellipse(coords, outline, fill, width)\n" +
        "    def polygon(self, coords, outline=None, fill=None, width=1):\n" +
        "        self._scr.polygon(coords, outline, fill, width)\n" +
        "    def point(self, coords, outline=0, width=1):\n" +
        "        self._scr.point(coords, outline, width)\n" +
        "    def text(self, coords, text, fill=0, font=None):\n" +
        "        self._scr.text(coords, text, fill, font)\n" +
        "    def blit(self, image, target=(0, 0), source=None, mask=None, scale=0):\n" +
        "        self._scr.blit(image, target, source)\n" +
        "        self.update()\n" +
        "    def update(self):\n" +
        "        gfx_repaint()\n" +
        "        self._poll()\n" +
        "    def _event(self, etype, kc, sc):\n" +
        "        if self.event_callback is not None:\n" +
        "            self.event_callback({'type': etype, 'keycode': kc, 'scancode': sc, 'modifiers': 0})\n" +
        "    def _poll(self):\n" +
        "        for kc in _KEYMAP:\n" +
        "            jk, sc = _KEYMAP[kc]\n" +
        "            now = gfx_key_pressed(jk)\n" +
        "            was = self._down.get(kc, False)\n" +
        "            if now and not was:\n" +
        "                self._down[kc] = True\n" +
        "                self._event(EEventKeyDown, kc, sc)\n" +
        "                self._event(EEventKey, kc, sc)\n" +
        "                if kc in self._binds:\n" +
        "                    self._binds[kc]()\n" +
        "                if kc == _RIGHT_SOFT and app.exit_key_handler is not None:\n" +
        "                    app.exit_key_handler()\n" +
        "            elif was and not now:\n" +
        "                self._down[kc] = False\n" +
        "                self._event(EEventKeyUp, kc, sc)\n" +
        "\n" +
        "_RIGHT_SOFT = 63555\n" +
        "\n" +
        "class _App:\n" +
        "    def __init__(self):\n" +
        "        self.title = u'PY2ME'\n" +
        "        self.body = None\n" +
        "        self.menu = []\n" +
        "        self.exit_key_handler = None\n" +
        "        self.screen = 'normal'\n" +
        "        self.focus = None\n" +
        "    def set_exit(self):\n" +
        "        if self.exit_key_handler is not None:\n" +
        "            self.exit_key_handler()\n" +
        "    def exit_key(self):\n" +
        "        self.set_exit()\n" +
        "\n" +
        "app = _App()\n" +
        "\n" +
        "def run_loop(lock):\n" +
        "    # one-thread \"event loop\" used by e32.Ao_lock.wait()\n" +
        "    while not lock.signalled:\n" +
        "        print('== ' + str(app.title) + ' ==')\n" +
        "        body = app.body\n" +
        "        if isinstance(body, Canvas):\n" +
        "            while not lock.signalled:\n" +
        "                if body.redraw_callback is not None:\n" +
        "                    body.redraw_callback((0, 0, body.size[0], body.size[1]))\n" +
        "                body.update()\n" +
        "            return\n" +
        "        if isinstance(body, Listbox):\n" +
        "            body._show()\n" +
        "            s = input('number, m = menu, 0 = exit > ').strip()\n" +
        "            if s == '0':\n" +
        "                app.set_exit()\n" +
        "                if not lock.signalled:\n" +
        "                    break\n" +
        "            elif s == 'm':\n" +
        "                _menu()\n" +
        "            elif s.isdigit() and 0 < int(s) <= len(body._items) and body._cb is not None:\n" +
        "                body._cb()\n" +
        "        else:\n" +
        "            s = input('m = menu, 0 = exit > ').strip()\n" +
        "            if s == '0':\n" +
        "                app.set_exit()\n" +
        "                if not lock.signalled:\n" +
        "                    break\n" +
        "            elif s == 'm':\n" +
        "                _menu()\n" +
        "\n" +
        "def _menu():\n" +
        "    items = app.menu\n" +
        "    if not items:\n" +
        "        return\n" +
        "    for i in range(len(items)):\n" +
        "        print(str(i + 1) + ') ' + str(items[i][0]))\n" +
        "    s = input('> ').strip()\n" +
        "    if s.isdigit() and 0 < int(s) <= len(items):\n" +
        "        cb = items[int(s) - 1][1]\n" +
        "        if callable(cb):\n" +
        "            cb()\n" +
        "\n";

    static final String AUDIO =
        "# py2me-lib: name=audio version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME subset of the PyS60 \"audio\" module: Sound.open / play / stop / volume.\n" +
        "# Not available: recording, text-to-speech, streaming URLs.\n" +
        "ENotReady = 0\n" +
        "EOpen = 1\n" +
        "EPlaying = 2\n" +
        "ERecording = 3\n" +
        "\n" +
        "KMdaRepeatForever = -2\n" +
        "\n" +
        "class Sound:\n" +
        "    def __init__(self):\n" +
        "        self._id = -1\n" +
        "        self._state = ENotReady\n" +
        "        self._vol = 100\n" +
        "        self._callback = None\n" +
        "    def open(filename):\n" +
        "        # called as Sound.open(file) on the class (no self), like PyS60\n" +
        "        s = Sound()\n" +
        "        s._id = snd_load(filename)\n" +
        "        if s._id < 0:\n" +
        "            raise IOError('cannot open sound ' + str(filename))\n" +
        "        s._state = EOpen\n" +
        "        return s\n" +
        "    def play(self, times=1, interval=0, callback=None):\n" +
        "        loops = 0 if times == KMdaRepeatForever else times\n" +
        "        snd_play(self._id, loops)\n" +
        "        self._state = EPlaying\n" +
        "        self._callback = callback\n" +
        "    def stop(self):\n" +
        "        snd_stop(self._id)\n" +
        "        self._state = EOpen\n" +
        "    def close(self):\n" +
        "        snd_free(self._id)\n" +
        "        self._state = ENotReady\n" +
        "    def state(self):\n" +
        "        if self._state == EPlaying and not snd_busy(self._id):\n" +
        "            self._state = EOpen\n" +
        "        return self._state\n" +
        "    def max_volume(self):\n" +
        "        return 100\n" +
        "    def current_volume(self):\n" +
        "        return self._vol\n" +
        "    def set_volume(self, v):\n" +
        "        self._vol = v\n" +
        "        snd_volume(self._id, v)\n" +
        "    def duration(self):\n" +
        "        return 0\n" +
        "\n";

    static final String SYSINFO =
        "# py2me-lib: name=sysinfo version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME subset of the PyS60 \"sysinfo\" module. Java ME phones do not expose most of this,\n" +
        "# so the functions return fixed, harmless values (screen size is real).\n" +
        "def display_pixels():\n" +
        "    return (gfx_width(), gfx_height())\n" +
        "\n" +
        "def display_twips():\n" +
        "    return (gfx_width() * 15, gfx_height() * 15)\n" +
        "\n" +
        "def os_version():\n" +
        "    return (1, 0, 0)\n" +
        "\n" +
        "def sw_version():\n" +
        "    return 'PY2ME'\n" +
        "\n" +
        "def imei():\n" +
        "    return u''\n" +
        "\n" +
        "def battery():\n" +
        "    return 100\n" +
        "\n" +
        "def signal():\n" +
        "    return 100\n" +
        "\n" +
        "def total_ram():\n" +
        "    return 0\n" +
        "\n" +
        "def free_ram():\n" +
        "    return 0\n" +
        "\n" +
        "def total_rom():\n" +
        "    return 0\n" +
        "\n" +
        "def ring_type():\n" +
        "    return 'normal'\n" +
        "\n" +
        "def active_profile():\n" +
        "    return 'general'\n" +
        "\n";

    static final String RE =
        "# py2me-lib: name=re version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME subset of Python's \"re\": a small backtracking engine.\n" +
        "# Supported: literals . [] [^] ranges, \\d \\w \\s \\D \\W \\S \\b \\B, ^ $, groups (...) (?:...)\n" +
        "#   (?P<name>...), alternation |, * + ? {n,m} and lazy versions, backreferences \\1,\n" +
        "#   lookahead (?=...) (?!...), flags IGNORECASE (I), MULTILINE (M), DOTALL (S).\n" +
        "# API: compile match search fullmatch findall finditer sub subn split escape.\n" +
        "# Not supported: lookbehind, possessive quantifiers, unicode classes, verbose mode.\n" +
        "I = 2\n" +
        "IGNORECASE = 2\n" +
        "M = 8\n" +
        "MULTILINE = 8\n" +
        "S = 16\n" +
        "DOTALL = 16\n" +
        "\n" +
        "class error(Exception):\n" +
        "    pass\n" +
        "\n" +
        "_DIGITS = '0123456789'\n" +
        "_WORD = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_'\n" +
        "_SPACE = ' \\t\\n\\r\\f\\v'\n" +
        "\n" +
        "def _class_escape(c):\n" +
        "    if c == 'd':\n" +
        "        return (_DIGITS, False)\n" +
        "    if c == 'D':\n" +
        "        return (_DIGITS, True)\n" +
        "    if c == 'w':\n" +
        "        return (_WORD, False)\n" +
        "    if c == 'W':\n" +
        "        return (_WORD, True)\n" +
        "    if c == 's':\n" +
        "        return (_SPACE, False)\n" +
        "    if c == 'S':\n" +
        "        return (_SPACE, True)\n" +
        "    return None\n" +
        "\n" +
        "_ESC = {'n': '\\n', 't': '\\t', 'r': '\\r', 'f': '\\f', 'v': '\\v', '0': '\\0'}\n" +
        "\n" +
        "# node tuples:\n" +
        "#  ('lit', ch) ('any',) ('set', chars, ranges, negate, classes) ('bol',) ('eol',)\n" +
        "#  ('wordb', want) ('group', index, node) ('ncgroup', node) ('alt', [nodes]) ('seq', [nodes])\n" +
        "#  ('rep', node, min, max, greedy) ('ref', n) ('look', node, positive)\n" +
        "\n" +
        "class _Parser:\n" +
        "    def __init__(self, pat):\n" +
        "        self.p = pat\n" +
        "        self.i = 0\n" +
        "        self.ngroups = 0\n" +
        "        self.names = {}\n" +
        "    def more(self):\n" +
        "        return self.i < len(self.p)\n" +
        "    def peek(self):\n" +
        "        return self.p[self.i] if self.i < len(self.p) else ''\n" +
        "    def parse(self):\n" +
        "        node = self.alt()\n" +
        "        if self.more():\n" +
        "            raise error('unbalanced parenthesis')\n" +
        "        return node\n" +
        "    def alt(self):\n" +
        "        branches = [self.seq()]\n" +
        "        while self.peek() == '|':\n" +
        "            self.i += 1\n" +
        "            branches.append(self.seq())\n" +
        "        return branches[0] if len(branches) == 1 else ('alt', branches)\n" +
        "    def seq(self):\n" +
        "        items = []\n" +
        "        while self.more() and self.peek() != '|' and self.peek() != ')':\n" +
        "            items.append(self.repeat())\n" +
        "        return ('seq', items)\n" +
        "    def repeat(self):\n" +
        "        atom = self.atom()\n" +
        "        while self.more():\n" +
        "            c = self.peek()\n" +
        "            lo = None\n" +
        "            if c == '*':\n" +
        "                lo, hi = 0, -1\n" +
        "                self.i += 1\n" +
        "            elif c == '+':\n" +
        "                lo, hi = 1, -1\n" +
        "                self.i += 1\n" +
        "            elif c == '?':\n" +
        "                lo, hi = 0, 1\n" +
        "                self.i += 1\n" +
        "            elif c == '{':\n" +
        "                j = self.p.find('}', self.i)\n" +
        "                body = self.p[self.i + 1:j] if j > 0 else ''\n" +
        "                ok = j > 0 and len(body) > 0\n" +
        "                if ok:\n" +
        "                    parts = body.split(',')\n" +
        "                    if len(parts) > 2:\n" +
        "                        ok = False\n" +
        "                    for x in parts:\n" +
        "                        if x != '' and not x.isdigit():\n" +
        "                            ok = False\n" +
        "                if not ok:\n" +
        "                    break\n" +
        "                if len(parts) == 1:\n" +
        "                    lo = hi = int(parts[0])\n" +
        "                else:\n" +
        "                    lo = int(parts[0]) if parts[0] != '' else 0\n" +
        "                    hi = int(parts[1]) if parts[1] != '' else -1\n" +
        "                self.i = j + 1\n" +
        "            else:\n" +
        "                break\n" +
        "            greedy = True\n" +
        "            if self.peek() == '?':\n" +
        "                greedy = False\n" +
        "                self.i += 1\n" +
        "            atom = ('rep', atom, lo, hi, greedy)\n" +
        "        return atom\n" +
        "    def atom(self):\n" +
        "        c = self.p[self.i]\n" +
        "        self.i += 1\n" +
        "        if c == '.':\n" +
        "            return ('any',)\n" +
        "        if c == '^':\n" +
        "            return ('bol',)\n" +
        "        if c == '$':\n" +
        "            return ('eol',)\n" +
        "        if c == '[':\n" +
        "            return self.charset()\n" +
        "        if c == '(':\n" +
        "            return self.group()\n" +
        "        if c == '\\\\':\n" +
        "            return self.escape()\n" +
        "        if c in '*+?':\n" +
        "            raise error('nothing to repeat')\n" +
        "        return ('lit', c)\n" +
        "    def escape(self):\n" +
        "        if not self.more():\n" +
        "            raise error('bad escape (end of pattern)')\n" +
        "        c = self.p[self.i]\n" +
        "        self.i += 1\n" +
        "        ce = _class_escape(c)\n" +
        "        if ce is not None:\n" +
        "            return ('set', '', [], ce[1], [ce])\n" +
        "        if c == 'b':\n" +
        "            return ('wordb', True)\n" +
        "        if c == 'B':\n" +
        "            return ('wordb', False)\n" +
        "        if c == 'A':\n" +
        "            return ('bos',)\n" +
        "        if c == 'Z':\n" +
        "            return ('eos',)\n" +
        "        if c.isdigit() and c != '0':\n" +
        "            n = int(c)\n" +
        "            return ('ref', n)\n" +
        "        if c in _ESC:\n" +
        "            return ('lit', _ESC[c])\n" +
        "        return ('lit', c)\n" +
        "    def charset(self):\n" +
        "        negate = False\n" +
        "        if self.peek() == '^':\n" +
        "            negate = True\n" +
        "            self.i += 1\n" +
        "        chars = ''\n" +
        "        ranges = []\n" +
        "        classes = []\n" +
        "        first = True\n" +
        "        while True:\n" +
        "            if not self.more():\n" +
        "                raise error('unterminated character set')\n" +
        "            c = self.p[self.i]\n" +
        "            self.i += 1\n" +
        "            if c == ']' and not first:\n" +
        "                break\n" +
        "            first = False\n" +
        "            if c == '\\\\':\n" +
        "                e = self.p[self.i]\n" +
        "                self.i += 1\n" +
        "                ce = _class_escape(e)\n" +
        "                if ce is not None:\n" +
        "                    classes.append(ce)\n" +
        "                    continue\n" +
        "                c = _ESC.get(e, e)\n" +
        "            if self.peek() == '-' and self.i + 1 < len(self.p) and self.p[self.i + 1] != ']':\n" +
        "                self.i += 1\n" +
        "                hi = self.p[self.i]\n" +
        "                self.i += 1\n" +
        "                if hi == '\\\\':\n" +
        "                    hi = self.p[self.i]\n" +
        "                    self.i += 1\n" +
        "                    hi = _ESC.get(hi, hi)\n" +
        "                if hi < c:\n" +
        "                    raise error('bad character range')\n" +
        "                ranges.append((c, hi))\n" +
        "            else:\n" +
        "                chars += c\n" +
        "        return ('set', chars, ranges, negate, classes)\n" +
        "    def group(self):\n" +
        "        if self.peek() == '?':\n" +
        "            self.i += 1\n" +
        "            t = self.p[self.i]\n" +
        "            self.i += 1\n" +
        "            if t == ':':\n" +
        "                node = self.alt()\n" +
        "                self._close()\n" +
        "                return ('ncgroup', node)\n" +
        "            if t == '=' or t == '!':\n" +
        "                node = self.alt()\n" +
        "                self._close()\n" +
        "                return ('look', node, t == '=')\n" +
        "            if t == 'P':\n" +
        "                if self.p[self.i] == '<':\n" +
        "                    j = self.p.index('>', self.i)\n" +
        "                    name = self.p[self.i + 1:j]\n" +
        "                    self.i = j + 1\n" +
        "                    self.ngroups += 1\n" +
        "                    idx = self.ngroups\n" +
        "                    self.names[name] = idx\n" +
        "                    node = self.alt()\n" +
        "                    self._close()\n" +
        "                    return ('group', idx, node)\n" +
        "                if self.p[self.i] == '=':\n" +
        "                    j = self.p.index(')', self.i)\n" +
        "                    name = self.p[self.i + 1:j]\n" +
        "                    self.i = j + 1\n" +
        "                    return ('ref', self.names[name])\n" +
        "            raise error('unsupported group syntax')\n" +
        "        self.ngroups += 1\n" +
        "        idx = self.ngroups\n" +
        "        node = self.alt()\n" +
        "        self._close()\n" +
        "        return ('group', idx, node)\n" +
        "    def _close(self):\n" +
        "        if self.peek() != ')':\n" +
        "            raise error('missing )')\n" +
        "        self.i += 1\n" +
        "\n" +
        "def _is_word(c):\n" +
        "    return c != '' and c in _WORD\n" +
        "\n" +
        "class _Matcher:\n" +
        "    def __init__(self, node, ngroups, flags, text):\n" +
        "        self.root = node\n" +
        "        self.n = ngroups\n" +
        "        self.flags = flags\n" +
        "        self.s = text\n" +
        "        self.steps = 0\n" +
        "    def run(self, pos, anchored_end=False):\n" +
        "        caps = [None] * (2 * (self.n + 1))\n" +
        "        self.anchored_end = anchored_end\n" +
        "        r = self.m(self.root, pos, caps, self._final)\n" +
        "        return r\n" +
        "    def _final(self, pos, caps):\n" +
        "        if self.anchored_end and pos != len(self.s):\n" +
        "            return None\n" +
        "        out = list(caps)\n" +
        "        out[1] = pos\n" +
        "        return out\n" +
        "    def set_ok(self, node, ch):\n" +
        "        chars = node[1]\n" +
        "        hit = ch in chars\n" +
        "        if not hit and (self.flags & 2):\n" +
        "            hit = ch.lower() in chars.lower()\n" +
        "        if not hit:\n" +
        "            for r in node[2]:\n" +
        "                if r[0] <= ch <= r[1]:\n" +
        "                    hit = True\n" +
        "                    break\n" +
        "                if (self.flags & 2) and (r[0] <= ch.lower() <= r[1] or r[0] <= ch.upper() <= r[1]):\n" +
        "                    hit = True\n" +
        "                    break\n" +
        "        if not hit:\n" +
        "            for cl in node[4]:\n" +
        "                inn = ch in cl[0]\n" +
        "                if cl[1]:\n" +
        "                    inn = not inn\n" +
        "                if inn:\n" +
        "                    hit = True\n" +
        "                    break\n" +
        "        return hit != node[3]\n" +
        "    def m(self, node, pos, caps, k):\n" +
        "        t = node[0]\n" +
        "        s = self.s\n" +
        "        if t == 'seq':\n" +
        "            return self.mseq(node[1], 0, pos, caps, k)\n" +
        "        if t == 'lit':\n" +
        "            if pos < len(s):\n" +
        "                ch = s[pos]\n" +
        "                if ch == node[1] or ((self.flags & 2) and ch.lower() == node[1].lower()):\n" +
        "                    return k(pos + 1, caps)\n" +
        "            return None\n" +
        "        if t == 'any':\n" +
        "            if pos < len(s) and (s[pos] != '\\n' or (self.flags & 16)):\n" +
        "                return k(pos + 1, caps)\n" +
        "            return None\n" +
        "        if t == 'set':\n" +
        "            if pos < len(s) and self.set_ok(node, s[pos]):\n" +
        "                return k(pos + 1, caps)\n" +
        "            return None\n" +
        "        if t == 'bol':\n" +
        "            if pos == 0 or ((self.flags & 8) and s[pos - 1] == '\\n'):\n" +
        "                return k(pos, caps)\n" +
        "            return None\n" +
        "        if t == 'eol':\n" +
        "            if pos == len(s) or (pos == len(s) - 1 and s[pos] == '\\n') or ((self.flags & 8) and s[pos] == '\\n'):\n" +
        "                return k(pos, caps)\n" +
        "            return None\n" +
        "        if t == 'bos':\n" +
        "            return k(pos, caps) if pos == 0 else None\n" +
        "        if t == 'eos':\n" +
        "            return k(pos, caps) if pos == len(s) else None\n" +
        "        if t == 'wordb':\n" +
        "            a = _is_word(s[pos - 1]) if pos > 0 else False\n" +
        "            b = _is_word(s[pos]) if pos < len(s) else False\n" +
        "            return k(pos, caps) if ((a != b) == node[1]) else None\n" +
        "        if t == 'ncgroup':\n" +
        "            return self.m(node[1], pos, caps, k)\n" +
        "        if t == 'group':\n" +
        "            idx = node[1]\n" +
        "            def after(p2, c2):\n" +
        "                c3 = list(c2)\n" +
        "                c3[2 * idx] = pos\n" +
        "                c3[2 * idx + 1] = p2\n" +
        "                return k(p2, c3)\n" +
        "            return self.m(node[2], pos, caps, after)\n" +
        "        if t == 'alt':\n" +
        "            for b in node[1]:\n" +
        "                r = self.m(b, pos, caps, k)\n" +
        "                if r is not None:\n" +
        "                    return r\n" +
        "            return None\n" +
        "        if t == 'rep':\n" +
        "            return self.mrep(node, pos, caps, k, 0)\n" +
        "        if t == 'ref':\n" +
        "            a = caps[2 * node[1]] if 2 * node[1] + 1 < len(caps) else None\n" +
        "            b = caps[2 * node[1] + 1] if 2 * node[1] + 1 < len(caps) else None\n" +
        "            if a is None or b is None:\n" +
        "                return None\n" +
        "            sub = s[a:b]\n" +
        "            if s[pos:pos + len(sub)] == sub:\n" +
        "                return k(pos + len(sub), caps)\n" +
        "            return None\n" +
        "        if t == 'look':\n" +
        "            r = self.m(node[1], pos, list(caps), lambda p2, c2: c2)\n" +
        "            if (r is not None) == node[2]:\n" +
        "                return k(pos, caps)\n" +
        "            return None\n" +
        "        raise error('internal: bad node ' + str(t))\n" +
        "    def mseq(self, items, i, pos, caps, k):\n" +
        "        if i == len(items):\n" +
        "            return k(pos, caps)\n" +
        "        return self.m(items[i], pos, caps, lambda p2, c2: self.mseq(items, i + 1, p2, c2, k))\n" +
        "    def mrep(self, node, pos, caps, k, count):\n" +
        "        sub = node[1]\n" +
        "        lo = node[2]\n" +
        "        hi = node[3]\n" +
        "        greedy = node[4]\n" +
        "        self.steps += 1\n" +
        "        if self.steps > 200000:\n" +
        "            raise error('pattern too complex for PY2ME re (backtracking limit)')\n" +
        "        def more():\n" +
        "            if hi != -1 and count >= hi:\n" +
        "                return None\n" +
        "            def again(p2, c2):\n" +
        "                if p2 == pos and count >= lo:\n" +
        "                    return None\n" +
        "                return self.mrep(node, p2, c2, k, count + 1)\n" +
        "            return self.m(sub, pos, caps, again)\n" +
        "        if count < lo:\n" +
        "            return more()\n" +
        "        if greedy:\n" +
        "            r = more()\n" +
        "            if r is not None:\n" +
        "                return r\n" +
        "            return k(pos, caps)\n" +
        "        r = k(pos, caps)\n" +
        "        if r is not None:\n" +
        "            return r\n" +
        "        return more()\n" +
        "\n" +
        "class Match:\n" +
        "    def __init__(self, regex, text, caps, pos0):\n" +
        "        self.re = regex\n" +
        "        self.string = text\n" +
        "        self._caps = caps\n" +
        "        self.pos = pos0\n" +
        "        self.lastindex = None\n" +
        "        for i in range(1, len(caps) // 2):\n" +
        "            if caps[2 * i + 1] is not None:\n" +
        "                self.lastindex = i\n" +
        "    def _idx(self, g):\n" +
        "        if isinstance(g, str):\n" +
        "            if g not in self.re.groupindex:\n" +
        "                raise IndexError('no such group')\n" +
        "            return self.re.groupindex[g]\n" +
        "        if g < 0 or 2 * g + 1 >= len(self._caps):\n" +
        "            raise IndexError('no such group')\n" +
        "        return g\n" +
        "    def group(self, *gs):\n" +
        "        if len(gs) == 0:\n" +
        "            gs = (0,)\n" +
        "        out = []\n" +
        "        for g in gs:\n" +
        "            i = self._idx(g)\n" +
        "            a = self._caps[2 * i]\n" +
        "            b = self._caps[2 * i + 1]\n" +
        "            out.append(None if a is None or b is None else self.string[a:b])\n" +
        "        return out[0] if len(out) == 1 else tuple(out)\n" +
        "    def __getitem__(self, g):\n" +
        "        return self.group(g)\n" +
        "    def groups(self, default=None):\n" +
        "        out = []\n" +
        "        for i in range(1, len(self._caps) // 2):\n" +
        "            v = self.group(i)\n" +
        "            out.append(default if v is None else v)\n" +
        "        return tuple(out)\n" +
        "    def groupdict(self, default=None):\n" +
        "        d = {}\n" +
        "        for name in self.re.groupindex:\n" +
        "            v = self.group(name)\n" +
        "            d[name] = default if v is None else v\n" +
        "        return d\n" +
        "    def start(self, g=0):\n" +
        "        return self._caps[2 * self._idx(g)]\n" +
        "    def end(self, g=0):\n" +
        "        return self._caps[2 * self._idx(g) + 1]\n" +
        "    def span(self, g=0):\n" +
        "        i = self._idx(g)\n" +
        "        return (self._caps[2 * i], self._caps[2 * i + 1])\n" +
        "    def expand(self, template):\n" +
        "        return _expand(template, self)\n" +
        "    def __repr__(self):\n" +
        "        return '<re.Match span=' + str(self.span()) + ', match=' + repr(self.group()) + '>'\n" +
        "\n" +
        "def _expand(tpl, m):\n" +
        "    out = []\n" +
        "    i = 0\n" +
        "    while i < len(tpl):\n" +
        "        c = tpl[i]\n" +
        "        if c == '\\\\' and i + 1 < len(tpl):\n" +
        "            d = tpl[i + 1]\n" +
        "            if d.isdigit():\n" +
        "                v = m.group(int(d))\n" +
        "                out.append(v if v is not None else '')\n" +
        "                i += 2\n" +
        "                continue\n" +
        "            if d == 'g' and i + 2 < len(tpl) and tpl[i + 2] == '<':\n" +
        "                j = tpl.index('>', i)\n" +
        "                name = tpl[i + 3:j]\n" +
        "                v = m.group(int(name) if name.isdigit() else name)\n" +
        "                out.append(v if v is not None else '')\n" +
        "                i = j + 1\n" +
        "                continue\n" +
        "            if d in _ESC:\n" +
        "                out.append(_ESC[d])\n" +
        "                i += 2\n" +
        "                continue\n" +
        "            out.append(d)\n" +
        "            i += 2\n" +
        "            continue\n" +
        "        out.append(c)\n" +
        "        i += 1\n" +
        "    return ''.join(out)\n" +
        "\n" +
        "class Pattern:\n" +
        "    def __init__(self, pattern, flags=0):\n" +
        "        self.pattern = pattern\n" +
        "        self.flags = flags\n" +
        "        p = _Parser(pattern)\n" +
        "        self._node = p.parse()\n" +
        "        self.groups = p.ngroups\n" +
        "        self.groupindex = p.names\n" +
        "    def _at(self, text, pos, anchored_end):\n" +
        "        mt = _Matcher(self._node, self.groups, self.flags, text)\n" +
        "        caps = mt.run(pos, anchored_end)\n" +
        "        if caps is None:\n" +
        "            return None\n" +
        "        caps[0] = pos\n" +
        "        return caps\n" +
        "    def match(self, text, pos=0):\n" +
        "        c = self._at(text, pos, False)\n" +
        "        return None if c is None else Match(self, text, c, pos)\n" +
        "    def fullmatch(self, text, pos=0):\n" +
        "        c = self._at(text, pos, True)\n" +
        "        return None if c is None else Match(self, text, c, pos)\n" +
        "    def search(self, text, pos=0):\n" +
        "        for i in range(pos, len(text) + 1):\n" +
        "            c = self._at(text, i, False)\n" +
        "            if c is not None:\n" +
        "                return Match(self, text, c, pos)\n" +
        "        return None\n" +
        "    def finditer(self, text):\n" +
        "        out = []\n" +
        "        pos = 0\n" +
        "        last_end = -1\n" +
        "        while pos <= len(text):\n" +
        "            m = None\n" +
        "            i = pos\n" +
        "            while i <= len(text):\n" +
        "                c = self._at(text, i, False)\n" +
        "                if c is not None:\n" +
        "                    m = Match(self, text, c, pos)\n" +
        "                    break\n" +
        "                i += 1\n" +
        "            if m is None:\n" +
        "                break\n" +
        "            out.append(m)\n" +
        "            s, e = m.span()\n" +
        "            pos = e if e > s else e + 1\n" +
        "        return iter(out)\n" +
        "    def findall(self, text):\n" +
        "        out = []\n" +
        "        for m in self.finditer(text):\n" +
        "            if self.groups == 0:\n" +
        "                out.append(m.group())\n" +
        "            elif self.groups == 1:\n" +
        "                out.append(m.group(1) or '')\n" +
        "            else:\n" +
        "                out.append(m.groups(''))\n" +
        "        return out\n" +
        "    def subn(self, repl, text, count=0):\n" +
        "        out = []\n" +
        "        last = 0\n" +
        "        n = 0\n" +
        "        for m in self.finditer(text):\n" +
        "            if count and n >= count:\n" +
        "                break\n" +
        "            s, e = m.span()\n" +
        "            out.append(text[last:s])\n" +
        "            out.append(repl(m) if callable(repl) else _expand(repl, m))\n" +
        "            last = e\n" +
        "            n += 1\n" +
        "        out.append(text[last:])\n" +
        "        return (''.join(out), n)\n" +
        "    def sub(self, repl, text, count=0):\n" +
        "        return self.subn(repl, text, count)[0]\n" +
        "    def split(self, text, maxsplit=0):\n" +
        "        out = []\n" +
        "        last = 0\n" +
        "        n = 0\n" +
        "        for m in self.finditer(text):\n" +
        "            if maxsplit and n >= maxsplit:\n" +
        "                break\n" +
        "            s, e = m.span()\n" +
        "            if e == s:\n" +
        "                continue\n" +
        "            out.append(text[last:s])\n" +
        "            for i in range(1, self.groups + 1):\n" +
        "                out.append(m.group(i))\n" +
        "            last = e\n" +
        "            n += 1\n" +
        "        out.append(text[last:])\n" +
        "        return out\n" +
        "\n" +
        "_cache = {}\n" +
        "\n" +
        "def compile(pattern, flags=0):\n" +
        "    if isinstance(pattern, Pattern):\n" +
        "        return pattern\n" +
        "    key = (pattern, flags)\n" +
        "    if key in _cache:\n" +
        "        return _cache[key]\n" +
        "    p = Pattern(pattern, flags)\n" +
        "    if len(_cache) > 30:\n" +
        "        _cache.clear()\n" +
        "    _cache[key] = p\n" +
        "    return p\n" +
        "\n" +
        "def match(pattern, text, flags=0):\n" +
        "    return compile(pattern, flags).match(text)\n" +
        "\n" +
        "def fullmatch(pattern, text, flags=0):\n" +
        "    return compile(pattern, flags).fullmatch(text)\n" +
        "\n" +
        "def search(pattern, text, flags=0):\n" +
        "    return compile(pattern, flags).search(text)\n" +
        "\n" +
        "def findall(pattern, text, flags=0):\n" +
        "    return compile(pattern, flags).findall(text)\n" +
        "\n" +
        "def finditer(pattern, text, flags=0):\n" +
        "    return compile(pattern, flags).finditer(text)\n" +
        "\n" +
        "def sub(pattern, repl, text, count=0, flags=0):\n" +
        "    return compile(pattern, flags).sub(repl, text, count)\n" +
        "\n" +
        "def subn(pattern, repl, text, count=0, flags=0):\n" +
        "    return compile(pattern, flags).subn(repl, text, count)\n" +
        "\n" +
        "def split(pattern, text, maxsplit=0, flags=0):\n" +
        "    return compile(pattern, flags).split(text, maxsplit)\n" +
        "\n" +
        "def escape(text):\n" +
        "    out = []\n" +
        "    for c in text:\n" +
        "        out.append(c if (c in _WORD) else '\\\\' + c)\n" +
        "    return ''.join(out)\n" +
        "\n";

    static final String DATETIME =
        "# py2me-lib: name=datetime version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME subset of \"datetime\": date, time-less arithmetic, datetime, timedelta.\n" +
        "# now() uses the phone clock as UTC; set datetime.utc_offset_hours (e.g. 1 or -5) for local time.\n" +
        "# strftime supports %Y %m %d %H %M %S %y %B %b %A %a %j %%.\n" +
        "utc_offset_hours = 0\n" +
        "\n" +
        "_MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December']\n" +
        "_DAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']\n" +
        "\n" +
        "def _leap(y):\n" +
        "    return y % 4 == 0 and (y % 100 != 0 or y % 400 == 0)\n" +
        "\n" +
        "def _dim(y, m):\n" +
        "    if m == 2:\n" +
        "        return 29 if _leap(y) else 28\n" +
        "    return 30 if m in (4, 6, 9, 11) else 31\n" +
        "\n" +
        "def _to_ordinal(y, m, d):\n" +
        "    yy = y - 1\n" +
        "    n = yy * 365 + yy // 4 - yy // 100 + yy // 400\n" +
        "    for i in range(1, m):\n" +
        "        n += _dim(y, i)\n" +
        "    return n + d\n" +
        "\n" +
        "def _from_ordinal(n):\n" +
        "    y = 1\n" +
        "    while True:\n" +
        "        ylen = 366 if _leap(y) else 365\n" +
        "        if n <= ylen:\n" +
        "            break\n" +
        "        n -= ylen\n" +
        "        y += 1\n" +
        "    m = 1\n" +
        "    while n > _dim(y, m):\n" +
        "        n -= _dim(y, m)\n" +
        "        m += 1\n" +
        "    return (y, m, n)\n" +
        "\n" +
        "class timedelta:\n" +
        "    def __init__(self, days=0, seconds=0, minutes=0, hours=0, weeks=0):\n" +
        "        total = ((weeks * 7 + days) * 86400) + hours * 3600 + minutes * 60 + seconds\n" +
        "        self.days = total // 86400\n" +
        "        self.seconds = total - self.days * 86400\n" +
        "    def total_seconds(self):\n" +
        "        return self.days * 86400 + self.seconds\n" +
        "    def __add__(self, o):\n" +
        "        return timedelta(seconds=self.total_seconds() + o.total_seconds())\n" +
        "    def __sub__(self, o):\n" +
        "        return timedelta(seconds=self.total_seconds() - o.total_seconds())\n" +
        "    def __neg__(self):\n" +
        "        return timedelta(seconds=-self.total_seconds())\n" +
        "    def __mul__(self, k):\n" +
        "        return timedelta(seconds=self.total_seconds() * k)\n" +
        "    def __eq__(self, o):\n" +
        "        return self.total_seconds() == o.total_seconds()\n" +
        "    def __lt__(self, o):\n" +
        "        return self.total_seconds() < o.total_seconds()\n" +
        "    def __repr__(self):\n" +
        "        return 'timedelta(days=' + str(self.days) + ', seconds=' + str(self.seconds) + ')'\n" +
        "    def __str__(self):\n" +
        "        s = self.seconds\n" +
        "        t = str(s // 3600) + ':' + ('0' + str(s % 3600 // 60))[-2:] + ':' + ('0' + str(s % 60))[-2:]\n" +
        "        return t if self.days == 0 else str(self.days) + ' days, ' + t\n" +
        "\n" +
        "class date:\n" +
        "    def __init__(self, year, month, day):\n" +
        "        if not (1 <= month <= 12) or not (1 <= day <= _dim(year, month)):\n" +
        "            raise ValueError('day is out of range for month')\n" +
        "        self.year = year\n" +
        "        self.month = month\n" +
        "        self.day = day\n" +
        "    def toordinal(self):\n" +
        "        return _to_ordinal(self.year, self.month, self.day)\n" +
        "    def weekday(self):\n" +
        "        return (self.toordinal() + 6) % 7\n" +
        "    def isoweekday(self):\n" +
        "        return self.weekday() + 1\n" +
        "    def isoformat(self):\n" +
        "        return str(self.year) + '-' + ('0' + str(self.month))[-2:] + '-' + ('0' + str(self.day))[-2:]\n" +
        "    def strftime(self, fmt):\n" +
        "        return _strftime(self, fmt)\n" +
        "    def __str__(self):\n" +
        "        return self.isoformat()\n" +
        "    def __repr__(self):\n" +
        "        return 'date(' + str(self.year) + ', ' + str(self.month) + ', ' + str(self.day) + ')'\n" +
        "    def __eq__(self, o):\n" +
        "        return self.toordinal() == o.toordinal()\n" +
        "    def __lt__(self, o):\n" +
        "        return self.toordinal() < o.toordinal()\n" +
        "    def __add__(self, td):\n" +
        "        y, m, d = _from_ordinal(self.toordinal() + td.days)\n" +
        "        return date(y, m, d)\n" +
        "    def __sub__(self, o):\n" +
        "        if isinstance(o, timedelta):\n" +
        "            return self + (-o)\n" +
        "        return timedelta(days=self.toordinal() - o.toordinal())\n" +
        "\n" +
        "class datetime(date):\n" +
        "    def __init__(self, year, month, day, hour=0, minute=0, second=0):\n" +
        "        date.__init__(self, year, month, day)\n" +
        "        self.hour = hour\n" +
        "        self.minute = minute\n" +
        "        self.second = second\n" +
        "    def _secs(self):\n" +
        "        return self.toordinal() * 86400 + self.hour * 3600 + self.minute * 60 + self.second\n" +
        "    def date(self):\n" +
        "        return date(self.year, self.month, self.day)\n" +
        "    def isoformat(self, sep='T'):\n" +
        "        return date.isoformat(self) + sep + ('0' + str(self.hour))[-2:] + ':' + ('0' + str(self.minute))[-2:] + ':' + ('0' + str(self.second))[-2:]\n" +
        "    def __str__(self):\n" +
        "        return self.isoformat(' ')\n" +
        "    def __repr__(self):\n" +
        "        return 'datetime(' + ', '.join([str(x) for x in (self.year, self.month, self.day, self.hour, self.minute, self.second)]) + ')'\n" +
        "    def __eq__(self, o):\n" +
        "        return self._secs() == o._secs()\n" +
        "    def __lt__(self, o):\n" +
        "        return self._secs() < o._secs()\n" +
        "    def __add__(self, td):\n" +
        "        return _from_secs(self._secs() + td.total_seconds())\n" +
        "    def __sub__(self, o):\n" +
        "        if isinstance(o, timedelta):\n" +
        "            return self + (-o)\n" +
        "        return timedelta(seconds=self._secs() - o._secs())\n" +
        "    def timestamp(self):\n" +
        "        return self._secs() - 719163 * 86400\n" +
        "    def now():\n" +
        "        import time\n" +
        "        return datetime.fromtimestamp(time.time() + utc_offset_hours * 3600)\n" +
        "    def utcnow():\n" +
        "        import time\n" +
        "        return datetime.fromtimestamp(time.time())\n" +
        "    def today():\n" +
        "        return datetime.now()\n" +
        "    def fromtimestamp(ts):\n" +
        "        return _from_secs(int(ts) + 719163 * 86400)\n" +
        "\n" +
        "def _from_secs(total):\n" +
        "    total = int(total)\n" +
        "    days = total // 86400\n" +
        "    rest = total - days * 86400\n" +
        "    y, m, d = _from_ordinal(days)\n" +
        "    return datetime(y, m, d, rest // 3600, rest % 3600 // 60, rest % 60)\n" +
        "\n" +
        "def _strftime(dt, fmt):\n" +
        "    out = []\n" +
        "    i = 0\n" +
        "    while i < len(fmt):\n" +
        "        c = fmt[i]\n" +
        "        if c == '%' and i + 1 < len(fmt):\n" +
        "            k = fmt[i + 1]\n" +
        "            i += 2\n" +
        "            h = getattr(dt, 'hour', 0)\n" +
        "            mi = getattr(dt, 'minute', 0)\n" +
        "            se = getattr(dt, 'second', 0)\n" +
        "            if k == 'Y':\n" +
        "                out.append(str(dt.year))\n" +
        "            elif k == 'y':\n" +
        "                out.append(('0' + str(dt.year))[-2:])\n" +
        "            elif k == 'm':\n" +
        "                out.append(('0' + str(dt.month))[-2:])\n" +
        "            elif k == 'd':\n" +
        "                out.append(('0' + str(dt.day))[-2:])\n" +
        "            elif k == 'H':\n" +
        "                out.append(('0' + str(h))[-2:])\n" +
        "            elif k == 'M':\n" +
        "                out.append(('0' + str(mi))[-2:])\n" +
        "            elif k == 'S':\n" +
        "                out.append(('0' + str(se))[-2:])\n" +
        "            elif k == 'B':\n" +
        "                out.append(_MONTHS[dt.month - 1])\n" +
        "            elif k == 'b':\n" +
        "                out.append(_MONTHS[dt.month - 1][:3])\n" +
        "            elif k == 'A':\n" +
        "                out.append(_DAYS[dt.weekday()])\n" +
        "            elif k == 'a':\n" +
        "                out.append(_DAYS[dt.weekday()][:3])\n" +
        "            elif k == 'j':\n" +
        "                out.append(('00' + str(dt.toordinal() - _to_ordinal(dt.year, 1, 1) + 1))[-3:])\n" +
        "            elif k == '%':\n" +
        "                out.append('%')\n" +
        "            else:\n" +
        "                out.append('%' + k)\n" +
        "            continue\n" +
        "        out.append(c)\n" +
        "        i += 1\n" +
        "    return ''.join(out)\n" +
        "\n";

    static final String KEY_CODES =
        "# py2me-lib: name=key_codes version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME subset of the PyS60 \"key_codes\" module. Key codes (EKey*) and scan codes (EScancode*).\n" +
        "# Arrows, soft keys, select and volume keys follow PyS60 / Symbian e32keys.h; letters and digits are ASCII.\n" +
        "# Used with appuifw.Canvas: canvas.bind(EKeyLeftArrow, callback) or the event dictionary.\n" +
        "\n" +
        "EKeyBackspace = 8\n" +
        "EKeyEnter = 13\n" +
        "EKeyEscape = 27\n" +
        "EKeySpace = 32\n" +
        "EKeyDelete = 127\n" +
        "EKeyStar = 42\n" +
        "EKeyHash = 35\n" +
        "EKeyPageUp = 63492\n" +
        "EKeyPageDown = 63493\n" +
        "EKeyInsert = 63494\n" +
        "EKeyLeftArrow = 63495\n" +
        "EKeyRightArrow = 63496\n" +
        "EKeyUpArrow = 63497\n" +
        "EKeyDownArrow = 63498\n" +
        "EKeyIncVolume = 63552\n" +
        "EKeyDecVolume = 63553\n" +
        "EKeyLeftSoftkey = 63554\n" +
        "EKeyRightSoftkey = 63555\n" +
        "EKeyDevice2 = 63556\n" +
        "EKeySelect = 63557\n" +
        "\n" +
        "EKey0 = 48\n" +
        "EKey1 = 49\n" +
        "EKey2 = 50\n" +
        "EKey3 = 51\n" +
        "EKey4 = 52\n" +
        "EKey5 = 53\n" +
        "EKey6 = 54\n" +
        "EKey7 = 55\n" +
        "EKey8 = 56\n" +
        "EKey9 = 57\n" +
        "\n" +
        "EScancodeBackspace = 1\n" +
        "EScancodeEnter = 3\n" +
        "EScancodeEscape = 4\n" +
        "EScancodeLeftArrow = 14\n" +
        "EScancodeRightArrow = 15\n" +
        "EScancodeUpArrow = 16\n" +
        "EScancodeDownArrow = 17\n" +
        "EScancodeLeftSoftkey = 164\n" +
        "EScancodeRightSoftkey = 165\n" +
        "EScancodeSelect = 167\n" +
        "EScancodeStar = 42\n" +
        "EScancodeHash = 127\n" +
        "\n" +
        "EScancode0 = 48\n" +
        "EScancode1 = 49\n" +
        "EScancode2 = 50\n" +
        "EScancode3 = 51\n" +
        "EScancode4 = 52\n" +
        "EScancode5 = 53\n" +
        "EScancode6 = 54\n" +
        "EScancode7 = 55\n" +
        "EScancode8 = 56\n" +
        "EScancode9 = 57\n" +
        "EScancodeA = 65\n" +
        "EScancodeB = 66\n" +
        "EScancodeC = 67\n" +
        "EScancodeD = 68\n" +
        "EScancodeE = 69\n" +
        "EScancodeF = 70\n" +
        "EScancodeG = 71\n" +
        "EScancodeH = 72\n" +
        "EScancodeI = 73\n" +
        "EScancodeJ = 74\n" +
        "EScancodeK = 75\n" +
        "EScancodeL = 76\n" +
        "EScancodeM = 77\n" +
        "EScancodeN = 78\n" +
        "EScancodeO = 79\n" +
        "EScancodeP = 80\n" +
        "EScancodeQ = 81\n" +
        "EScancodeR = 82\n" +
        "EScancodeS = 83\n" +
        "EScancodeT = 84\n" +
        "EScancodeU = 85\n" +
        "EScancodeV = 86\n" +
        "EScancodeW = 87\n" +
        "EScancodeX = 88\n" +
        "EScancodeY = 89\n" +
        "EScancodeZ = 90\n" +
        "\n";

    static final String GRAPHICS =
        "# py2me-lib: name=graphics version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME subset of the PyS60 \"graphics\" module: off-screen Image with 2D drawing.\n" +
        "#   img = graphics.Image.new((w, h))      img = graphics.Image.open('hero.png')\n" +
        "#   img.clear(color)   img.line((x1, y1, x2, y2), outline=, width=)   img.rectangle((x1, y1, x2, y2), outline=, fill=)\n" +
        "#   img.ellipse((x1, y1, x2, y2), outline=, fill=)   img.polygon([x1, y1, x2, y2, ...], outline=, fill=)\n" +
        "#   img.point((x, y), outline=)   img.text((x, y), u'text', fill=)   img.blit(other, target=(x, y), source=(x1, y1, x2, y2))\n" +
        "# Colours: 0xRRGGBB or (r, g, b). Not available: masks, scale, resize, getpixel, save, screenshot.\n" +
        "# polygon(fill=...) fills convex shapes only. Draw to the screen with appuifw.Canvas.blit(img).\n" +
        "\n" +
        "def _rgb(c):\n" +
        "    if isinstance(c, tuple):\n" +
        "        return (c[0] << 16) | (c[1] << 8) | c[2]\n" +
        "    return c\n" +
        "\n" +
        "def _pts(coords):\n" +
        "    if len(coords) > 0 and isinstance(coords[0], tuple):\n" +
        "        return [p[0] for p in coords], [p[1] for p in coords]\n" +
        "    return [coords[i] for i in range(0, len(coords), 2)], [coords[i] for i in range(1, len(coords), 2)]\n" +
        "\n" +
        "class Image:\n" +
        "    def __init__(self, image_id, size):\n" +
        "        self.id = image_id          # -1 = the screen\n" +
        "        self.size = size\n" +
        "    def new(size, mode='RGB16'):\n" +
        "        return Image(gfx_new_image(size[0], size[1]), (size[0], size[1]))\n" +
        "    def open(filename):\n" +
        "        src = gfx_load_image(filename)\n" +
        "        if src < 0:\n" +
        "            raise IOError('cannot open image ' + str(filename))\n" +
        "        w = gfx_image_width(src)\n" +
        "        h = gfx_image_height(src)\n" +
        "        return Image(gfx_copy_image(src), (w, h))\n" +
        "    def _use(self, color):\n" +
        "        gfx_target(self.id)\n" +
        "        gfx_color(_rgb(color))\n" +
        "    def _done(self):\n" +
        "        gfx_target(-1)\n" +
        "    def clear(self, color=0xffffff):\n" +
        "        gfx_target(self.id)\n" +
        "        gfx_clear(_rgb(color))\n" +
        "        gfx_target(-1)\n" +
        "    def point(self, coords, outline=0, width=1):\n" +
        "        self._use(outline)\n" +
        "        gfx_pixel(coords[0], coords[1], _rgb(outline))\n" +
        "        self._done()\n" +
        "    def line(self, coords, outline=0, width=1):\n" +
        "        xs, ys = _pts(coords)\n" +
        "        self._use(outline)\n" +
        "        for i in range(len(xs) - 1):\n" +
        "            gfx_line(xs[i], ys[i], xs[i + 1], ys[i + 1])\n" +
        "        self._done()\n" +
        "    def rectangle(self, coords, outline=None, fill=None, width=1):\n" +
        "        x1, y1, x2, y2 = coords if len(coords) == 4 else (coords[0][0], coords[0][1], coords[1][0], coords[1][1])\n" +
        "        w = x2 - x1\n" +
        "        h = y2 - y1\n" +
        "        if fill is not None:\n" +
        "            self._use(fill)\n" +
        "            gfx_rect(x1, y1, w, h, True)\n" +
        "        if outline is not None:\n" +
        "            self._use(outline)\n" +
        "            gfx_rect(x1, y1, w, h, False)\n" +
        "        self._done()\n" +
        "    def ellipse(self, coords, outline=None, fill=None, width=1):\n" +
        "        x1, y1, x2, y2 = coords if len(coords) == 4 else (coords[0][0], coords[0][1], coords[1][0], coords[1][1])\n" +
        "        if fill is not None:\n" +
        "            self._use(fill)\n" +
        "            gfx_oval(x1, y1, x2 - x1, y2 - y1, True)\n" +
        "        if outline is not None:\n" +
        "            self._use(outline)\n" +
        "            gfx_oval(x1, y1, x2 - x1, y2 - y1, False)\n" +
        "        self._done()\n" +
        "    def polygon(self, coords, outline=None, fill=None, width=1):\n" +
        "        xs, ys = _pts(coords)\n" +
        "        n = len(xs)\n" +
        "        if fill is not None and n >= 3:\n" +
        "            self._use(fill)\n" +
        "            for i in range(1, n - 1):\n" +
        "                gfx_triangle(xs[0], ys[0], xs[i], ys[i], xs[i + 1], ys[i + 1])\n" +
        "        if outline is not None or fill is None:\n" +
        "            self._use(outline if outline is not None else 0)\n" +
        "            for i in range(n):\n" +
        "                j = (i + 1) % n\n" +
        "                gfx_line(xs[i], ys[i], xs[j], ys[j])\n" +
        "        self._done()\n" +
        "    def text(self, coords, text, fill=0, font=None):\n" +
        "        self._use(fill)\n" +
        "        gfx_text(str(text), coords[0], coords[1] - gfx_text_height() + 2)    # PyS60: y is the baseline\n" +
        "        self._done()\n" +
        "    def blit(self, image, target=(0, 0), source=None, mask=None, scale=0):\n" +
        "        gfx_target(self.id)\n" +
        "        if source is not None:\n" +
        "            if isinstance(source[0], tuple):\n" +
        "                sx, sy, ex, ey = source[0][0], source[0][1], source[1][0], source[1][1]\n" +
        "            else:\n" +
        "                sx, sy, ex, ey = source\n" +
        "            gfx_clip(target[0], target[1], ex - sx, ey - sy)\n" +
        "            gfx_draw_image(image.id, target[0] - sx, target[1] - sy)\n" +
        "            gfx_clip()\n" +
        "        else:\n" +
        "            gfx_draw_image(image.id, target[0], target[1])\n" +
        "        gfx_target(-1)\n" +
        "    def close(self):\n" +
        "        if self.id >= 0:\n" +
        "            gfx_free_image(self.id)\n" +
        "            self.id = -1\n" +
        "\n";

    static final String ICONS =
        "# py2me-lib: name=icons version=1.0 target=py2me subset=yes requires=\n" +
        "# The PY2ME built-in icons, for any script. Icons are white masks tinted with the colour you give.\n" +
        "#   icons.names               list of icon names: 'python', 'edit', 'play', 'sdcard', ...\n" +
        "#   icons.draw('play', x, y, size=24, color=0xFFFFFF)     draw on the screen (game mode)\n" +
        "#   img = icons.image('save', 32, 0x00FF00)                image id for gfx_draw_image / off-screen images\n" +
        "#   icons.gallery(cols=5, size=24)                         draw every icon with its name (to browse them)\n" +
        "# The same functions exist without the module: icon_list(), icon_draw(), icon_image(), icon_name(), icon_count().\n" +
        "names = icon_list()\n" +
        "\n" +
        "def count():\n" +
        "    return icon_count()\n" +
        "\n" +
        "def draw(name, x, y, size=24, color=0xFFFFFF):\n" +
        "    icon_draw(name, x, y, size, color)\n" +
        "\n" +
        "def image(name, size=24, color=0xFFFFFF):\n" +
        "    return icon_image(name, size, color)\n" +
        "\n" +
        "def gallery(cols=5, size=24, color=0xFFFFFF, top=4):\n" +
        "    cell = gfx_width() // cols\n" +
        "    for i in range(len(names)):\n" +
        "        x = (i % cols) * cell + (cell - size) // 2\n" +
        "        y = top + (i // cols) * (size + gfx_text_height() + 6)\n" +
        "        icon_draw(names[i], x, y, size, color)\n" +
        "        gfx_color(0x9DB4CC)\n" +
        "        label = names[i][:max(3, cell // 6)]\n" +
        "        gfx_text(label, (i % cols) * cell + (cell - gfx_text_width(label)) // 2, y + size + 1)\n" +
        "\n";

    static final String BASE64 =
        "# py2me-lib: name=base64 version=1.0 target=py2me subset=yes requires=binascii\n" +
        "# PY2ME base64: b64encode / b64decode / urlsafe variants. Input: str or list of byte values.\n" +
        "# b64encode returns a str; b64decode returns a list of ints (use bytes_to_str to get text).\n" +
        "import binascii\n" +
        "_A = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/'\n" +
        "\n" +
        "def b64encode(data):\n" +
        "    b = binascii.bytes_list(data)\n" +
        "    out = []\n" +
        "    for i in range(0, len(b), 3):\n" +
        "        chunk = b[i:i + 3]\n" +
        "        n = len(chunk)\n" +
        "        v = (chunk[0] << 16) | ((chunk[1] if n > 1 else 0) << 8) | (chunk[2] if n > 2 else 0)\n" +
        "        out.append(_A[(v >> 18) & 63])\n" +
        "        out.append(_A[(v >> 12) & 63])\n" +
        "        out.append(_A[(v >> 6) & 63] if n > 1 else '=')\n" +
        "        out.append(_A[v & 63] if n > 2 else '=')\n" +
        "    return ''.join(out)\n" +
        "\n" +
        "def b64decode(text):\n" +
        "    if not isinstance(text, str):\n" +
        "        text = ''.join([chr(x) for x in text])\n" +
        "    text = text.replace('-', '+').replace('_', '/')\n" +
        "    out = []\n" +
        "    acc = 0\n" +
        "    bits = 0\n" +
        "    for c in text:\n" +
        "        if c == '=':\n" +
        "            break\n" +
        "        i = _A.find(c)\n" +
        "        if i < 0:\n" +
        "            continue\n" +
        "        acc = (acc << 6) | i\n" +
        "        bits += 6\n" +
        "        if bits >= 8:\n" +
        "            bits -= 8\n" +
        "            out.append((acc >> bits) & 255)\n" +
        "            acc = acc & ((1 << bits) - 1)\n" +
        "    return out\n" +
        "\n" +
        "def urlsafe_b64encode(data):\n" +
        "    return b64encode(data).replace('+', '-').replace('/', '_')\n" +
        "\n" +
        "def urlsafe_b64decode(text):\n" +
        "    return b64decode(text)\n" +
        "\n" +
        "def bytes_to_str(data):\n" +
        "    # UTF-8 decode of a list of byte values\n" +
        "    out = []\n" +
        "    i = 0\n" +
        "    while i < len(data):\n" +
        "        b = data[i]\n" +
        "        if b < 128:\n" +
        "            out.append(chr(b))\n" +
        "            i += 1\n" +
        "        elif b < 224:\n" +
        "            out.append(chr(((b & 31) << 6) | (data[i + 1] & 63)))\n" +
        "            i += 2\n" +
        "        elif b < 240:\n" +
        "            out.append(chr(((b & 15) << 12) | ((data[i + 1] & 63) << 6) | (data[i + 2] & 63)))\n" +
        "            i += 3\n" +
        "        else:\n" +
        "            out.append(chr(((b & 7) << 18) | ((data[i + 1] & 63) << 12) | ((data[i + 2] & 63) << 6) | (data[i + 3] & 63)))\n" +
        "            i += 4\n" +
        "    return ''.join(out)\n" +
        "\n";

    static final String BINASCII =
        "# py2me-lib: name=binascii version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME binascii: hexlify / unhexlify on lists of byte values (PY2ME has no bytes type).\n" +
        "# hexlify(data) -> hex string; unhexlify(text) -> list of ints. data: str, or list/tuple of 0..255.\n" +
        "def bytes_list(data):\n" +
        "    if isinstance(data, str):\n" +
        "        out = []\n" +
        "        for c in data:\n" +
        "            o = ord(c)\n" +
        "            if o < 128:\n" +
        "                out.append(o)\n" +
        "            elif o < 2048:\n" +
        "                out.append(192 | (o >> 6))\n" +
        "                out.append(128 | (o & 63))\n" +
        "            elif o < 65536:\n" +
        "                out.append(224 | (o >> 12))\n" +
        "                out.append(128 | ((o >> 6) & 63))\n" +
        "                out.append(128 | (o & 63))\n" +
        "            else:\n" +
        "                out.append(240 | (o >> 18))\n" +
        "                out.append(128 | ((o >> 12) & 63))\n" +
        "                out.append(128 | ((o >> 6) & 63))\n" +
        "                out.append(128 | (o & 63))\n" +
        "        return out\n" +
        "    return [x & 255 for x in data]\n" +
        "\n" +
        "def hexlify(data):\n" +
        "    digits = '0123456789abcdef'\n" +
        "    return ''.join([digits[b >> 4] + digits[b & 15] for b in bytes_list(data)])\n" +
        "\n" +
        "b2a_hex = hexlify\n" +
        "\n" +
        "def unhexlify(text):\n" +
        "    if len(text) % 2:\n" +
        "        raise ValueError('Odd-length string')\n" +
        "    return [int(text[i:i + 2], 16) for i in range(0, len(text), 2)]\n" +
        "\n" +
        "a2b_hex = unhexlify\n" +
        "\n" +
        "def crc32(data, value=0):\n" +
        "    crc = value ^ 0xFFFFFFFF\n" +
        "    for b in bytes_list(data):\n" +
        "        crc = crc ^ b\n" +
        "        for i in range(8):\n" +
        "            if crc & 1:\n" +
        "                crc = (crc >> 1) ^ 0xEDB88320\n" +
        "            else:\n" +
        "                crc = crc >> 1\n" +
        "    return crc ^ 0xFFFFFFFF\n" +
        "\n";

    static final String BISECT =
        "# py2me-lib: name=bisect version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME bisect: bisect_left, bisect_right, bisect, insort_left, insort_right, insort.\n" +
        "def bisect_left(a, x, lo=0, hi=None):\n" +
        "    if hi is None:\n" +
        "        hi = len(a)\n" +
        "    while lo < hi:\n" +
        "        mid = (lo + hi) // 2\n" +
        "        if a[mid] < x:\n" +
        "            lo = mid + 1\n" +
        "        else:\n" +
        "            hi = mid\n" +
        "    return lo\n" +
        "\n" +
        "def bisect_right(a, x, lo=0, hi=None):\n" +
        "    if hi is None:\n" +
        "        hi = len(a)\n" +
        "    while lo < hi:\n" +
        "        mid = (lo + hi) // 2\n" +
        "        if x < a[mid]:\n" +
        "            hi = mid\n" +
        "        else:\n" +
        "            lo = mid + 1\n" +
        "    return lo\n" +
        "\n" +
        "bisect = bisect_right\n" +
        "\n" +
        "def insort_left(a, x, lo=0, hi=None):\n" +
        "    a.insert(bisect_left(a, x, lo, hi), x)\n" +
        "\n" +
        "def insort_right(a, x, lo=0, hi=None):\n" +
        "    a.insert(bisect_right(a, x, lo, hi), x)\n" +
        "\n" +
        "insort = insort_right\n" +
        "\n";

    static final String CALENDAR =
        "# py2me-lib: name=calendar version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME calendar: isleap, monthrange, weekday, month_name, day_name, month (text calendar), monthcalendar.\n" +
        "month_name = ['', 'January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December']\n" +
        "day_name = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']\n" +
        "month_abbr = [m[:3] for m in month_name]\n" +
        "day_abbr = [d[:3] for d in day_name]\n" +
        "\n" +
        "def isleap(y):\n" +
        "    return y % 4 == 0 and (y % 100 != 0 or y % 400 == 0)\n" +
        "\n" +
        "def leapdays(y1, y2):\n" +
        "    return len([y for y in range(y1, y2) if isleap(y)])\n" +
        "\n" +
        "def weekday(y, m, d):\n" +
        "    # 0 = Monday (Zeller-style, valid for the Gregorian calendar)\n" +
        "    t = [0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4]\n" +
        "    if m < 3:\n" +
        "        y -= 1\n" +
        "    return (y + y // 4 - y // 100 + y // 400 + t[m - 1] + d + 6) % 7\n" +
        "\n" +
        "def monthrange(y, m):\n" +
        "    if m < 1 or m > 12:\n" +
        "        raise ValueError('bad month number ' + str(m))\n" +
        "    n = 29 if (m == 2 and isleap(y)) else [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31][m - 1]\n" +
        "    return (weekday(y, m, 1), n)\n" +
        "\n" +
        "def monthcalendar(y, m):\n" +
        "    first, n = monthrange(y, m)\n" +
        "    weeks = []\n" +
        "    week = [0] * first\n" +
        "    for d in range(1, n + 1):\n" +
        "        week.append(d)\n" +
        "        if len(week) == 7:\n" +
        "            weeks.append(week)\n" +
        "            week = []\n" +
        "    if week:\n" +
        "        weeks.append(week + [0] * (7 - len(week)))\n" +
        "    return weeks\n" +
        "\n" +
        "def month(y, m):\n" +
        "    head = (month_name[m] + ' ' + str(y)).center(20).rstrip()\n" +
        "    lines = [head, 'Mo Tu We Th Fr Sa Su']\n" +
        "    for w in monthcalendar(y, m):\n" +
        "        lines.append(' '.join([('%2d' % d) if d else '  ' for d in w]).rstrip())\n" +
        "    return '\\n'.join(lines) + '\\n'\n" +
        "\n";

    static final String CONTEXTLIB =
        "# py2me-lib: name=contextlib version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME contextlib: contextmanager (uses lazy generators), suppress, closing, nullcontext.\n" +
        "class _GenCM:\n" +
        "    def __init__(self, gen):\n" +
        "        self.gen = gen\n" +
        "    def __enter__(self):\n" +
        "        return next(self.gen)\n" +
        "    def __exit__(self, t, v, tb):\n" +
        "        if t is None:\n" +
        "            try:\n" +
        "                next(self.gen)\n" +
        "            except StopIteration:\n" +
        "                pass\n" +
        "            return False\n" +
        "        try:\n" +
        "            self.gen.close()\n" +
        "        except Exception:\n" +
        "            pass\n" +
        "        return False\n" +
        "\n" +
        "def contextmanager(fn):\n" +
        "    def make(*args, **kw):\n" +
        "        return _GenCM(fn(*args, **kw))\n" +
        "    return make\n" +
        "\n" +
        "class suppress:\n" +
        "    def __init__(self, *excs):\n" +
        "        self.excs = excs\n" +
        "    def __enter__(self):\n" +
        "        return None\n" +
        "    def __exit__(self, t, v, tb):\n" +
        "        return t is not None and issubclass(t, self.excs)\n" +
        "\n" +
        "class closing:\n" +
        "    def __init__(self, thing):\n" +
        "        self.thing = thing\n" +
        "    def __enter__(self):\n" +
        "        return self.thing\n" +
        "    def __exit__(self, *a):\n" +
        "        self.thing.close()\n" +
        "        return False\n" +
        "\n" +
        "class nullcontext:\n" +
        "    def __init__(self, enter_result=None):\n" +
        "        self.r = enter_result\n" +
        "    def __enter__(self):\n" +
        "        return self.r\n" +
        "    def __exit__(self, *a):\n" +
        "        return False\n" +
        "\n";

    static final String CSV =
        "# py2me-lib: name=csv version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME csv: reader, writer, DictReader, DictWriter over lists of lines / any object with write().\n" +
        "def _parse_line(line, delim, quote):\n" +
        "    row = []\n" +
        "    cur = []\n" +
        "    inq = False\n" +
        "    i = 0\n" +
        "    n = len(line)\n" +
        "    while i < n:\n" +
        "        c = line[i]\n" +
        "        if inq:\n" +
        "            if c == quote:\n" +
        "                if i + 1 < n and line[i + 1] == quote:\n" +
        "                    cur.append(quote)\n" +
        "                    i += 1\n" +
        "                else:\n" +
        "                    inq = False\n" +
        "            else:\n" +
        "                cur.append(c)\n" +
        "        else:\n" +
        "            if c == quote:\n" +
        "                inq = True\n" +
        "            elif c == delim:\n" +
        "                row.append(''.join(cur))\n" +
        "                cur = []\n" +
        "            else:\n" +
        "                cur.append(c)\n" +
        "        i += 1\n" +
        "    row.append(''.join(cur))\n" +
        "    return row\n" +
        "\n" +
        "def reader(lines, delimiter=',', quotechar='\"'):\n" +
        "    if isinstance(lines, str):\n" +
        "        lines = lines.split('\\n')\n" +
        "    out = []\n" +
        "    pending = ''\n" +
        "    for line in lines:\n" +
        "        line = line.rstrip('\\r\\n')\n" +
        "        if pending:\n" +
        "            line = pending + '\\n' + line\n" +
        "            pending = ''\n" +
        "        if line.count(quotechar) % 2 == 1:\n" +
        "            pending = line\n" +
        "            continue\n" +
        "        if line == '':\n" +
        "            out.append([])                       # like CPython: a blank line is an empty row\n" +
        "            continue\n" +
        "        out.append(_parse_line(line, delimiter, quotechar))\n" +
        "    return iter(out)\n" +
        "\n" +
        "class DictReader:\n" +
        "    def __init__(self, lines, fieldnames=None, delimiter=',', quotechar='\"'):\n" +
        "        rows = list(reader(lines, delimiter, quotechar))\n" +
        "        if fieldnames is None:\n" +
        "            fieldnames = rows[0] if rows else []\n" +
        "            rows = rows[1:]\n" +
        "        self.fieldnames = fieldnames\n" +
        "        self._rows = rows\n" +
        "    def __iter__(self):\n" +
        "        out = []\n" +
        "        for r in self._rows:\n" +
        "            d = {}\n" +
        "            for i in range(len(self.fieldnames)):\n" +
        "                d[self.fieldnames[i]] = r[i] if i < len(r) else None\n" +
        "            out.append(d)\n" +
        "        return iter(out)\n" +
        "\n" +
        "def _quote(v, delim, quote):\n" +
        "    s = '' if v is None else str(v)\n" +
        "    if delim in s or quote in s or '\\n' in s or '\\r' in s:\n" +
        "        return quote + s.replace(quote, quote + quote) + quote\n" +
        "    return s\n" +
        "\n" +
        "class writer:\n" +
        "    def __init__(self, f, delimiter=',', quotechar='\"', lineterminator='\\r\\n'):\n" +
        "        self.f = f\n" +
        "        self.d = delimiter\n" +
        "        self.q = quotechar\n" +
        "        self.lt = lineterminator\n" +
        "    def writerow(self, row):\n" +
        "        self.f.write(self.d.join([_quote(v, self.d, self.q) for v in row]) + self.lt)\n" +
        "    def writerows(self, rows):\n" +
        "        for r in rows:\n" +
        "            self.writerow(r)\n" +
        "\n" +
        "class DictWriter:\n" +
        "    def __init__(self, f, fieldnames, delimiter=',', quotechar='\"', lineterminator='\\r\\n'):\n" +
        "        self.w = writer(f, delimiter, quotechar, lineterminator)\n" +
        "        self.fieldnames = fieldnames\n" +
        "    def writeheader(self):\n" +
        "        self.w.writerow(self.fieldnames)\n" +
        "    def writerow(self, d):\n" +
        "        self.w.writerow([d.get(k, '') for k in self.fieldnames])\n" +
        "    def writerows(self, rows):\n" +
        "        for d in rows:\n" +
        "            self.writerow(d)\n" +
        "\n";

    static final String ENUM =
        "# py2me-lib: name=enum version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME enum (subset): enum.make('Color', 'RED GREEN BLUE') builds an enumeration:\n" +
        "#   Color = enum.make('Color', 'RED GREEN BLUE')      Color.RED.name -> 'RED', Color.RED.value -> 1\n" +
        "#   Color.members() -> list of members, Color.lookup(2) -> the member with value 2\n" +
        "# enum.make(..., ints=True) makes members that compare equal to their integer value (IntEnum).\n" +
        "# Enum and IntEnum exist as base classes so  class Color(Enum): RED = 1  imports and works as plain constants\n" +
        "# (members are then ordinary values, without .name / .value). dataclasses are not available.\n" +
        "class Enum:\n" +
        "    pass\n" +
        "\n" +
        "class IntEnum(Enum):\n" +
        "    pass\n" +
        "\n" +
        "class _Member:\n" +
        "    def __init__(self, cls, name, value):\n" +
        "        self.name = name\n" +
        "        self.value = value\n" +
        "        self._cls = cls\n" +
        "    def __repr__(self):\n" +
        "        return '<' + self._cls._name + '.' + self.name + ': ' + repr(self.value) + '>'\n" +
        "    def __str__(self):\n" +
        "        return self._cls._name + '.' + self.name\n" +
        "    def __eq__(self, o):\n" +
        "        if isinstance(o, _Member):\n" +
        "            return self._cls is o._cls and self.value == o.value\n" +
        "        return self._cls._ints and self.value == o\n" +
        "    def __lt__(self, o):\n" +
        "        return self.value < (o.value if isinstance(o, _Member) else o)\n" +
        "    def __int__(self):\n" +
        "        return int(self.value)\n" +
        "    def __hash__(self):\n" +
        "        return hash(self.value)\n" +
        "\n" +
        "def make(clsname, names, start=1, ints=False):\n" +
        "    pairs = []\n" +
        "    if isinstance(names, dict):\n" +
        "        for k in names:\n" +
        "            pairs.append((k, names[k]))\n" +
        "    else:\n" +
        "        if isinstance(names, str):\n" +
        "            names = names.replace(',', ' ').split()\n" +
        "        n = start\n" +
        "        for item in names:\n" +
        "            if isinstance(item, tuple):\n" +
        "                pairs.append((item[0], item[1]))\n" +
        "            else:\n" +
        "                pairs.append((item, n))\n" +
        "                n += 1\n" +
        "    class _E:\n" +
        "        pass\n" +
        "    _E._name = clsname\n" +
        "    _E._ints = ints\n" +
        "    _E._list = []\n" +
        "    for p in pairs:\n" +
        "        m = _Member(_E, p[0], p[1])\n" +
        "        setattr(_E, p[0], m)\n" +
        "        _E._list.append(m)\n" +
        "    def members():\n" +
        "        return list(_E._list)\n" +
        "    def lookup(v):\n" +
        "        for m in _E._list:\n" +
        "            if m.value == v:\n" +
        "                return m\n" +
        "        raise ValueError(str(v) + ' is not a valid ' + clsname)\n" +
        "    _E.members = members\n" +
        "    _E.lookup = lookup\n" +
        "    return _E\n" +
        "\n" +
        "class _Auto:\n" +
        "    pass\n" +
        "\n" +
        "def auto():\n" +
        "    return _Auto()\n" +
        "\n";

    static final String FNMATCH =
        "# py2me-lib: name=fnmatch version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME fnmatch: fnmatch, fnmatchcase, filter with * ? [seq] [!seq].\n" +
        "def _match(p, s):\n" +
        "    pi = 0\n" +
        "    si = 0\n" +
        "    star = -1\n" +
        "    mark = 0\n" +
        "    while si < len(s):\n" +
        "        if pi < len(p) and p[pi] == '*':\n" +
        "            star = pi\n" +
        "            mark = si\n" +
        "            pi += 1\n" +
        "        elif pi < len(p) and p[pi] == '?':\n" +
        "            pi += 1\n" +
        "            si += 1\n" +
        "        elif pi < len(p) and p[pi] == '[':\n" +
        "            j = p.find(']', pi + 2)\n" +
        "            if j < 0:\n" +
        "                ok = p[pi] == s[si]\n" +
        "                step = pi + 1\n" +
        "            else:\n" +
        "                body = p[pi + 1:j]\n" +
        "                neg = body[:1] in '!^' and len(body) > 0\n" +
        "                if neg:\n" +
        "                    body = body[1:]\n" +
        "                ok = False\n" +
        "                k = 0\n" +
        "                while k < len(body):\n" +
        "                    if k + 2 < len(body) and body[k + 1] == '-':\n" +
        "                        if body[k] <= s[si] <= body[k + 2]:\n" +
        "                            ok = True\n" +
        "                        k += 3\n" +
        "                    else:\n" +
        "                        if body[k] == s[si]:\n" +
        "                            ok = True\n" +
        "                        k += 1\n" +
        "                ok = ok != neg\n" +
        "                step = j + 1\n" +
        "            if ok:\n" +
        "                pi = step\n" +
        "                si += 1\n" +
        "            elif star >= 0:\n" +
        "                pi = star + 1\n" +
        "                mark += 1\n" +
        "                si = mark\n" +
        "            else:\n" +
        "                return False\n" +
        "        elif pi < len(p) and p[pi] == s[si]:\n" +
        "            pi += 1\n" +
        "            si += 1\n" +
        "        elif star >= 0:\n" +
        "            pi = star + 1\n" +
        "            mark += 1\n" +
        "            si = mark\n" +
        "        else:\n" +
        "            return False\n" +
        "    while pi < len(p) and p[pi] == '*':\n" +
        "        pi += 1\n" +
        "    return pi == len(p)\n" +
        "\n" +
        "def fnmatchcase(name, pat):\n" +
        "    return _match(pat, name)\n" +
        "\n" +
        "def fnmatch(name, pat):\n" +
        "    return _match(pat.lower(), name.lower())\n" +
        "\n" +
        "def filter(names, pat):\n" +
        "    return [n for n in names if fnmatch(n, pat)]\n" +
        "\n";

    static final String FRACTIONS =
        "# py2me-lib: name=fractions version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME fractions: Fraction(numerator, denominator) with + - * / ** comparisons, big integers inside.\n" +
        "import math\n" +
        "\n" +
        "class Fraction:\n" +
        "    def __init__(self, numerator=0, denominator=1):\n" +
        "        if isinstance(numerator, str):\n" +
        "            s = numerator.strip()\n" +
        "            if '/' in s:\n" +
        "                a, b = s.split('/')\n" +
        "                numerator = int(a)\n" +
        "                denominator = int(b)\n" +
        "            elif '.' in s:\n" +
        "                whole, frac = s.split('.')\n" +
        "                denominator = 10 ** len(frac)\n" +
        "                numerator = int(whole + frac)\n" +
        "            else:\n" +
        "                numerator = int(s)\n" +
        "        elif isinstance(numerator, float):\n" +
        "            den = 1\n" +
        "            while numerator != int(numerator) and den < 10 ** 15:\n" +
        "                numerator *= 10\n" +
        "                den *= 10\n" +
        "            numerator = int(numerator)\n" +
        "            denominator = denominator * den\n" +
        "        elif isinstance(numerator, Fraction):\n" +
        "            denominator = numerator.denominator * denominator\n" +
        "            numerator = numerator.numerator\n" +
        "        if denominator == 0:\n" +
        "            raise ZeroDivisionError('Fraction(' + str(numerator) + ', 0)')\n" +
        "        g = math.gcd(numerator, denominator)\n" +
        "        if denominator < 0:\n" +
        "            g = -g\n" +
        "        self.numerator = numerator // g\n" +
        "        self.denominator = denominator // g\n" +
        "    def _c(self, o):\n" +
        "        return o if isinstance(o, Fraction) else Fraction(o)\n" +
        "    def __add__(self, o):\n" +
        "        o = self._c(o)\n" +
        "        return Fraction(self.numerator * o.denominator + o.numerator * self.denominator, self.denominator * o.denominator)\n" +
        "    __radd__ = __add__\n" +
        "    def __sub__(self, o):\n" +
        "        o = self._c(o)\n" +
        "        return Fraction(self.numerator * o.denominator - o.numerator * self.denominator, self.denominator * o.denominator)\n" +
        "    def __rsub__(self, o):\n" +
        "        return self._c(o) - self\n" +
        "    def __mul__(self, o):\n" +
        "        o = self._c(o)\n" +
        "        return Fraction(self.numerator * o.numerator, self.denominator * o.denominator)\n" +
        "    __rmul__ = __mul__\n" +
        "    def __truediv__(self, o):\n" +
        "        o = self._c(o)\n" +
        "        return Fraction(self.numerator * o.denominator, self.denominator * o.numerator)\n" +
        "    def __rtruediv__(self, o):\n" +
        "        return self._c(o) / self\n" +
        "    def __pow__(self, n):\n" +
        "        if n >= 0:\n" +
        "            return Fraction(self.numerator ** n, self.denominator ** n)\n" +
        "        return Fraction(self.denominator ** (-n), self.numerator ** (-n))\n" +
        "    def __neg__(self):\n" +
        "        return Fraction(-self.numerator, self.denominator)\n" +
        "    def __abs__(self):\n" +
        "        return Fraction(abs(self.numerator), self.denominator)\n" +
        "    def __eq__(self, o):\n" +
        "        o = self._c(o)\n" +
        "        return self.numerator == o.numerator and self.denominator == o.denominator\n" +
        "    def __lt__(self, o):\n" +
        "        o = self._c(o)\n" +
        "        return self.numerator * o.denominator < o.numerator * self.denominator\n" +
        "    def __le__(self, o):\n" +
        "        o = self._c(o)\n" +
        "        return self.numerator * o.denominator <= o.numerator * self.denominator\n" +
        "    def __gt__(self, o):\n" +
        "        return self._c(o) < self\n" +
        "    def __ge__(self, o):\n" +
        "        return self._c(o) <= self\n" +
        "    def __float__(self):\n" +
        "        return self.numerator / self.denominator\n" +
        "    def __int__(self):\n" +
        "        return int(self.numerator / self.denominator) if abs(self.numerator) < 10 ** 15 else self.numerator // self.denominator\n" +
        "    def limit_denominator(self, max_denominator=1000000):\n" +
        "        if self.denominator <= max_denominator:\n" +
        "            return self\n" +
        "        p0, q0, p1, q1 = 0, 1, 1, 0\n" +
        "        n, d = self.numerator, self.denominator\n" +
        "        while True:\n" +
        "            a = n // d\n" +
        "            q2 = q0 + a * q1\n" +
        "            if q2 > max_denominator:\n" +
        "                break\n" +
        "            p0, q0, p1, q1 = p1, q1, p0 + a * p1, q2\n" +
        "            n, d = d, n - a * d\n" +
        "        k = (max_denominator - q0) // q1\n" +
        "        bound1 = Fraction(p0 + k * p1, q0 + k * q1)\n" +
        "        bound2 = Fraction(p1, q1)\n" +
        "        if abs(bound2 - self) <= abs(bound1 - self):\n" +
        "            return bound2\n" +
        "        return bound1\n" +
        "    def __repr__(self):\n" +
        "        return 'Fraction(' + str(self.numerator) + ', ' + str(self.denominator) + ')'\n" +
        "    def __str__(self):\n" +
        "        if self.denominator == 1:\n" +
        "            return str(self.numerator)\n" +
        "        return str(self.numerator) + '/' + str(self.denominator)\n" +
        "\n";

    static final String HASHLIB =
        "# py2me-lib: name=hashlib version=1.0 target=py2me subset=yes requires=binascii\n" +
        "# PY2ME hashlib: md5, sha1, sha256 in plain Python (slow on phones: fine for short data).\n" +
        "#   h = hashlib.sha256('text'); h.update('more'); h.hexdigest(); h.digest() -> list of ints\n" +
        "# Input: str (UTF-8) or a list of byte values.\n" +
        "import binascii\n" +
        "import math\n" +
        "\n" +
        "def _rol(x, n):\n" +
        "    return ((x << n) | (x >> (32 - n))) & 0xFFFFFFFF\n" +
        "\n" +
        "def _ror(x, n):\n" +
        "    return ((x >> n) | (x << (32 - n))) & 0xFFFFFFFF\n" +
        "\n" +
        "_K256 = [\n" +
        "    0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,\n" +
        "    0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,\n" +
        "    0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,\n" +
        "    0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,\n" +
        "    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,\n" +
        "    0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,\n" +
        "    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,\n" +
        "    0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2]\n" +
        "\n" +
        "_S5 = [7, 12, 17, 22] * 4 + [5, 9, 14, 20] * 4 + [4, 11, 16, 23] * 4 + [6, 10, 15, 21] * 4\n" +
        "\n" +
        "def _md5_k():\n" +
        "    out = []\n" +
        "    for i in range(64):\n" +
        "        out.append(int(abs(math.sin(i + 1)) * 4294967296) & 0xFFFFFFFF)\n" +
        "    return out\n" +
        "\n" +
        "def _pad(msg, big):\n" +
        "    n = len(msg)\n" +
        "    msg = msg + [128]\n" +
        "    while len(msg) % 64 != 56:\n" +
        "        msg.append(0)\n" +
        "    bits = n * 8\n" +
        "    if big:\n" +
        "        for i in range(7, -1, -1):\n" +
        "            msg.append((bits >> (8 * i)) & 255)\n" +
        "    else:\n" +
        "        for i in range(8):\n" +
        "            msg.append((bits >> (8 * i)) & 255)\n" +
        "    return msg\n" +
        "\n" +
        "def _md5(data):\n" +
        "    k = _md5_k()\n" +
        "    msg = _pad(list(data), False)\n" +
        "    a0, b0, c0, d0 = 0x67452301, 0xefcdab89, 0x98badcfe, 0x10325476\n" +
        "    for off in range(0, len(msg), 64):\n" +
        "        m = [msg[off + 4 * i] | (msg[off + 4 * i + 1] << 8) | (msg[off + 4 * i + 2] << 16) | (msg[off + 4 * i + 3] << 24) for i in range(16)]\n" +
        "        a, b, c, d = a0, b0, c0, d0\n" +
        "        for i in range(64):\n" +
        "            if i < 16:\n" +
        "                f = (b & c) | ((~b) & d)\n" +
        "                g = i\n" +
        "            elif i < 32:\n" +
        "                f = (d & b) | ((~d) & c)\n" +
        "                g = (5 * i + 1) % 16\n" +
        "            elif i < 48:\n" +
        "                f = b ^ c ^ d\n" +
        "                g = (3 * i + 5) % 16\n" +
        "            else:\n" +
        "                f = c ^ (b | ((~d) & 0xFFFFFFFF))\n" +
        "                g = (7 * i) % 16\n" +
        "            f = (f + a + k[i] + m[g]) & 0xFFFFFFFF\n" +
        "            a = d\n" +
        "            d = c\n" +
        "            c = b\n" +
        "            b = (b + _rol(f, _S5[i])) & 0xFFFFFFFF\n" +
        "        a0 = (a0 + a) & 0xFFFFFFFF\n" +
        "        b0 = (b0 + b) & 0xFFFFFFFF\n" +
        "        c0 = (c0 + c) & 0xFFFFFFFF\n" +
        "        d0 = (d0 + d) & 0xFFFFFFFF\n" +
        "    out = []\n" +
        "    for v in (a0, b0, c0, d0):\n" +
        "        for i in range(4):\n" +
        "            out.append((v >> (8 * i)) & 255)\n" +
        "    return out\n" +
        "\n" +
        "def _sha1(data):\n" +
        "    msg = _pad(list(data), True)\n" +
        "    h0, h1, h2, h3, h4 = 0x67452301, 0xEFCDAB89, 0x98BADCFE, 0x10325476, 0xC3D2E1F0\n" +
        "    for off in range(0, len(msg), 64):\n" +
        "        w = [(msg[off + 4 * i] << 24) | (msg[off + 4 * i + 1] << 16) | (msg[off + 4 * i + 2] << 8) | msg[off + 4 * i + 3] for i in range(16)]\n" +
        "        for i in range(16, 80):\n" +
        "            w.append(_rol(w[i - 3] ^ w[i - 8] ^ w[i - 14] ^ w[i - 16], 1))\n" +
        "        a, b, c, d, e = h0, h1, h2, h3, h4\n" +
        "        for i in range(80):\n" +
        "            if i < 20:\n" +
        "                f = (b & c) | ((~b) & d)\n" +
        "                k = 0x5A827999\n" +
        "            elif i < 40:\n" +
        "                f = b ^ c ^ d\n" +
        "                k = 0x6ED9EBA1\n" +
        "            elif i < 60:\n" +
        "                f = (b & c) | (b & d) | (c & d)\n" +
        "                k = 0x8F1BBCDC\n" +
        "            else:\n" +
        "                f = b ^ c ^ d\n" +
        "                k = 0xCA62C1D6\n" +
        "            t = (_rol(a, 5) + (f & 0xFFFFFFFF) + e + k + w[i]) & 0xFFFFFFFF\n" +
        "            e = d\n" +
        "            d = c\n" +
        "            c = _rol(b, 30)\n" +
        "            b = a\n" +
        "            a = t\n" +
        "        h0 = (h0 + a) & 0xFFFFFFFF\n" +
        "        h1 = (h1 + b) & 0xFFFFFFFF\n" +
        "        h2 = (h2 + c) & 0xFFFFFFFF\n" +
        "        h3 = (h3 + d) & 0xFFFFFFFF\n" +
        "        h4 = (h4 + e) & 0xFFFFFFFF\n" +
        "    out = []\n" +
        "    for v in (h0, h1, h2, h3, h4):\n" +
        "        for i in range(3, -1, -1):\n" +
        "            out.append((v >> (8 * i)) & 255)\n" +
        "    return out\n" +
        "\n" +
        "def _sha256(data):\n" +
        "    msg = _pad(list(data), True)\n" +
        "    h = [0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a, 0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19]\n" +
        "    for off in range(0, len(msg), 64):\n" +
        "        w = [(msg[off + 4 * i] << 24) | (msg[off + 4 * i + 1] << 16) | (msg[off + 4 * i + 2] << 8) | msg[off + 4 * i + 3] for i in range(16)]\n" +
        "        for i in range(16, 64):\n" +
        "            s0 = _ror(w[i - 15], 7) ^ _ror(w[i - 15], 18) ^ (w[i - 15] >> 3)\n" +
        "            s1 = _ror(w[i - 2], 17) ^ _ror(w[i - 2], 19) ^ (w[i - 2] >> 10)\n" +
        "            w.append((w[i - 16] + s0 + w[i - 7] + s1) & 0xFFFFFFFF)\n" +
        "        a, b, c, d, e, f, g, hh = h\n" +
        "        for i in range(64):\n" +
        "            s1 = _ror(e, 6) ^ _ror(e, 11) ^ _ror(e, 25)\n" +
        "            ch = (e & f) ^ ((~e) & g)\n" +
        "            t1 = (hh + s1 + (ch & 0xFFFFFFFF) + _K256[i] + w[i]) & 0xFFFFFFFF\n" +
        "            s0 = _ror(a, 2) ^ _ror(a, 13) ^ _ror(a, 22)\n" +
        "            mj = (a & b) ^ (a & c) ^ (b & c)\n" +
        "            t2 = (s0 + mj) & 0xFFFFFFFF\n" +
        "            hh = g\n" +
        "            g = f\n" +
        "            f = e\n" +
        "            e = (d + t1) & 0xFFFFFFFF\n" +
        "            d = c\n" +
        "            c = b\n" +
        "            b = a\n" +
        "            a = (t1 + t2) & 0xFFFFFFFF\n" +
        "        h = [(h[0] + a) & 0xFFFFFFFF, (h[1] + b) & 0xFFFFFFFF, (h[2] + c) & 0xFFFFFFFF, (h[3] + d) & 0xFFFFFFFF,\n" +
        "             (h[4] + e) & 0xFFFFFFFF, (h[5] + f) & 0xFFFFFFFF, (h[6] + g) & 0xFFFFFFFF, (h[7] + hh) & 0xFFFFFFFF]\n" +
        "    out = []\n" +
        "    for v in h:\n" +
        "        for i in range(3, -1, -1):\n" +
        "            out.append((v >> (8 * i)) & 255)\n" +
        "    return out\n" +
        "\n" +
        "class _Hash:\n" +
        "    def __init__(self, name, fn, size, data=None):\n" +
        "        self.name = name\n" +
        "        self._fn = fn\n" +
        "        self.digest_size = size\n" +
        "        self.block_size = 64\n" +
        "        self._data = []\n" +
        "        if data is not None:\n" +
        "            self.update(data)\n" +
        "    def update(self, data):\n" +
        "        self._data.extend(binascii.bytes_list(data))\n" +
        "    def digest(self):\n" +
        "        return self._fn(self._data)\n" +
        "    def hexdigest(self):\n" +
        "        return binascii.hexlify(self.digest())\n" +
        "    def copy(self):\n" +
        "        h = _Hash(self.name, self._fn, self.digest_size)\n" +
        "        h._data = list(self._data)\n" +
        "        return h\n" +
        "\n" +
        "def md5(data=None):\n" +
        "    return _Hash('md5', _md5, 16, data)\n" +
        "\n" +
        "def sha1(data=None):\n" +
        "    return _Hash('sha1', _sha1, 20, data)\n" +
        "\n" +
        "def sha256(data=None):\n" +
        "    return _Hash('sha256', _sha256, 32, data)\n" +
        "\n" +
        "def new(name, data=None):\n" +
        "    n = name.lower()\n" +
        "    if n == 'md5':\n" +
        "        return md5(data)\n" +
        "    if n == 'sha1':\n" +
        "        return sha1(data)\n" +
        "    if n == 'sha256':\n" +
        "        return sha256(data)\n" +
        "    raise ValueError('unsupported hash type ' + name)\n" +
        "\n";

    static final String HEAPQ =
        "# py2me-lib: name=heapq version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME heapq: heappush, heappop, heapify, heappushpop, heapreplace, nlargest, nsmallest, merge.\n" +
        "def _up(h, i):\n" +
        "    x = h[i]\n" +
        "    while i > 0:\n" +
        "        p = (i - 1) // 2\n" +
        "        if x < h[p]:\n" +
        "            h[i] = h[p]\n" +
        "            i = p\n" +
        "        else:\n" +
        "            break\n" +
        "    h[i] = x\n" +
        "\n" +
        "def _down(h, i):\n" +
        "    n = len(h)\n" +
        "    x = h[i]\n" +
        "    while True:\n" +
        "        c = 2 * i + 1\n" +
        "        if c >= n:\n" +
        "            break\n" +
        "        if c + 1 < n and h[c + 1] < h[c]:\n" +
        "            c += 1\n" +
        "        if h[c] < x:\n" +
        "            h[i] = h[c]\n" +
        "            i = c\n" +
        "        else:\n" +
        "            break\n" +
        "    h[i] = x\n" +
        "\n" +
        "def heappush(h, x):\n" +
        "    h.append(x)\n" +
        "    _up(h, len(h) - 1)\n" +
        "\n" +
        "def heappop(h):\n" +
        "    last = h.pop()\n" +
        "    if h:\n" +
        "        top = h[0]\n" +
        "        h[0] = last\n" +
        "        _down(h, 0)\n" +
        "        return top\n" +
        "    return last\n" +
        "\n" +
        "def heapify(h):\n" +
        "    for i in range(len(h) // 2 - 1, -1, -1):\n" +
        "        _down(h, i)\n" +
        "\n" +
        "def heappushpop(h, x):\n" +
        "    if h and h[0] < x:\n" +
        "        top = h[0]\n" +
        "        h[0] = x\n" +
        "        _down(h, 0)\n" +
        "        return top\n" +
        "    return x\n" +
        "\n" +
        "def heapreplace(h, x):\n" +
        "    top = h[0]\n" +
        "    h[0] = x\n" +
        "    _down(h, 0)\n" +
        "    return top\n" +
        "\n" +
        "def nsmallest(n, it, key=None):\n" +
        "    return sorted(it, key=key)[:n]\n" +
        "\n" +
        "def nlargest(n, it, key=None):\n" +
        "    return sorted(it, key=key, reverse=True)[:n]\n" +
        "\n" +
        "def merge(*its):\n" +
        "    out = []\n" +
        "    for it in its:\n" +
        "        out.extend(list(it))\n" +
        "    return iter(sorted(out))\n" +
        "\n";

    static final String HTML =
        "# py2me-lib: name=html version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME html: escape, unescape (common entities and numeric ones).\n" +
        "def escape(s, quote=True):\n" +
        "    s = s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')\n" +
        "    if quote:\n" +
        "        s = s.replace('\"', '&quot;').replace(\"'\", '&#x27;')\n" +
        "    return s\n" +
        "\n" +
        "_NAMED = {'amp': '&', 'lt': '<', 'gt': '>', 'quot': '\"', 'apos': \"'\", 'nbsp': ' ', 'copy': '\\xa9', 'hellip': '...'}\n" +
        "\n" +
        "def unescape(s):\n" +
        "    out = []\n" +
        "    i = 0\n" +
        "    while i < len(s):\n" +
        "        c = s[i]\n" +
        "        if c == '&':\n" +
        "            j = s.find(';', i)\n" +
        "            if j > i and j - i < 10:\n" +
        "                name = s[i + 1:j]\n" +
        "                if name in _NAMED:\n" +
        "                    out.append(_NAMED[name])\n" +
        "                    i = j + 1\n" +
        "                    continue\n" +
        "                if name.startswith('#'):\n" +
        "                    try:\n" +
        "                        v = int(name[2:], 16) if name[1:2] in 'xX' else int(name[1:])\n" +
        "                        out.append(chr(v))\n" +
        "                        i = j + 1\n" +
        "                        continue\n" +
        "                    except ValueError:\n" +
        "                        pass\n" +
        "        out.append(c)\n" +
        "        i += 1\n" +
        "    return ''.join(out)\n" +
        "\n";

    static final String IO =
        "# py2me-lib: name=io version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME io: StringIO (text in memory). BytesIO keeps a list of byte values.\n" +
        "class StringIO:\n" +
        "    def __init__(self, initial=''):\n" +
        "        self._s = initial\n" +
        "        self._p = 0\n" +
        "        self.closed = False\n" +
        "    def write(self, s):\n" +
        "        self._s = self._s[:self._p] + s + self._s[self._p + len(s):]\n" +
        "        self._p += len(s)\n" +
        "        return len(s)\n" +
        "    def read(self, n=-1):\n" +
        "        if n is None or n < 0:\n" +
        "            r = self._s[self._p:]\n" +
        "        else:\n" +
        "            r = self._s[self._p:self._p + n]\n" +
        "        self._p += len(r)\n" +
        "        return r\n" +
        "    def readline(self):\n" +
        "        i = self._s.find('\\n', self._p)\n" +
        "        end = len(self._s) if i < 0 else i + 1\n" +
        "        r = self._s[self._p:end]\n" +
        "        self._p = end\n" +
        "        return r\n" +
        "    def readlines(self):\n" +
        "        out = []\n" +
        "        while True:\n" +
        "            l = self.readline()\n" +
        "            if not l:\n" +
        "                break\n" +
        "            out.append(l)\n" +
        "        return out\n" +
        "    def __iter__(self):\n" +
        "        return iter(self.readlines())\n" +
        "    def getvalue(self):\n" +
        "        return self._s\n" +
        "    def seek(self, pos, whence=0):\n" +
        "        if whence == 1:\n" +
        "            pos += self._p\n" +
        "        elif whence == 2:\n" +
        "            pos += len(self._s)\n" +
        "        self._p = max(0, pos)\n" +
        "        return self._p\n" +
        "    def tell(self):\n" +
        "        return self._p\n" +
        "    def truncate(self, size=None):\n" +
        "        if size is None:\n" +
        "            size = self._p\n" +
        "        self._s = self._s[:size]\n" +
        "        return size\n" +
        "    def close(self):\n" +
        "        self.closed = True\n" +
        "    def __enter__(self):\n" +
        "        return self\n" +
        "    def __exit__(self, *a):\n" +
        "        self.close()\n" +
        "        return False\n" +
        "\n" +
        "class BytesIO:\n" +
        "    def __init__(self, initial=None):\n" +
        "        self._b = list(initial) if initial else []\n" +
        "        self._p = 0\n" +
        "    def write(self, data):\n" +
        "        data = [ord(c) & 255 for c in data] if isinstance(data, str) else list(data)\n" +
        "        self._b[self._p:self._p + len(data)] = data\n" +
        "        self._p += len(data)\n" +
        "        return len(data)\n" +
        "    def read(self, n=-1):\n" +
        "        r = self._b[self._p:] if n is None or n < 0 else self._b[self._p:self._p + n]\n" +
        "        self._p += len(r)\n" +
        "        return r\n" +
        "    def getvalue(self):\n" +
        "        return list(self._b)\n" +
        "    def seek(self, pos, whence=0):\n" +
        "        if whence == 1:\n" +
        "            pos += self._p\n" +
        "        elif whence == 2:\n" +
        "            pos += len(self._b)\n" +
        "        self._p = max(0, pos)\n" +
        "        return self._p\n" +
        "    def tell(self):\n" +
        "        return self._p\n" +
        "    def close(self):\n" +
        "        pass\n" +
        "\n";

    static final String LOGGING =
        "# py2me-lib: name=logging version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME logging: basicConfig, getLogger, debug/info/warning/error/critical printed to the console\n" +
        "# (or appended to basicConfig(filename=...)). Format fields: %(levelname)s %(name)s %(message)s.\n" +
        "DEBUG = 10\n" +
        "INFO = 20\n" +
        "WARNING = 30\n" +
        "ERROR = 40\n" +
        "CRITICAL = 50\n" +
        "_NAMES = {10: 'DEBUG', 20: 'INFO', 30: 'WARNING', 40: 'ERROR', 50: 'CRITICAL'}\n" +
        "_cfg = {'level': WARNING, 'format': '%(levelname)s:%(name)s:%(message)s', 'filename': None}\n" +
        "\n" +
        "def basicConfig(level=WARNING, format='%(levelname)s:%(name)s:%(message)s', filename=None, **kw):\n" +
        "    _cfg['level'] = level\n" +
        "    _cfg['format'] = format\n" +
        "    _cfg['filename'] = filename\n" +
        "\n" +
        "class Logger:\n" +
        "    def __init__(self, name):\n" +
        "        self.name = name\n" +
        "        self.level = None\n" +
        "    def setLevel(self, level):\n" +
        "        self.level = level\n" +
        "    def _log(self, level, msg, args):\n" +
        "        lim = self.level if self.level is not None else _cfg['level']\n" +
        "        if level < lim:\n" +
        "            return\n" +
        "        if args:\n" +
        "            msg = msg % args\n" +
        "        line = _cfg['format'].replace('%(levelname)s', _NAMES.get(level, str(level))).replace('%(name)s', self.name).replace('%(message)s', str(msg))\n" +
        "        if _cfg['filename']:\n" +
        "            file_append(_cfg['filename'], line)\n" +
        "        else:\n" +
        "            print(line)\n" +
        "    def debug(self, msg, *args):\n" +
        "        self._log(DEBUG, msg, args)\n" +
        "    def info(self, msg, *args):\n" +
        "        self._log(INFO, msg, args)\n" +
        "    def warning(self, msg, *args):\n" +
        "        self._log(WARNING, msg, args)\n" +
        "    warn = warning\n" +
        "    def error(self, msg, *args):\n" +
        "        self._log(ERROR, msg, args)\n" +
        "    def critical(self, msg, *args):\n" +
        "        self._log(CRITICAL, msg, args)\n" +
        "    def exception(self, msg, *args):\n" +
        "        self._log(ERROR, msg, args)\n" +
        "\n" +
        "_loggers = {}\n" +
        "\n" +
        "def getLogger(name='root'):\n" +
        "    if name not in _loggers:\n" +
        "        _loggers[name] = Logger(name)\n" +
        "    return _loggers[name]\n" +
        "\n" +
        "def debug(msg, *args):\n" +
        "    getLogger('root').debug(msg, *args)\n" +
        "def info(msg, *args):\n" +
        "    getLogger('root').info(msg, *args)\n" +
        "def warning(msg, *args):\n" +
        "    getLogger('root').warning(msg, *args)\n" +
        "def error(msg, *args):\n" +
        "    getLogger('root').error(msg, *args)\n" +
        "def critical(msg, *args):\n" +
        "    getLogger('root').critical(msg, *args)\n" +
        "\n";

    static final String OPERATOR =
        "# py2me-lib: name=operator version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME operator: arithmetic / comparison functions, itemgetter, attrgetter, methodcaller.\n" +
        "def add(a, b):\n" +
        "    return a + b\n" +
        "def sub(a, b):\n" +
        "    return a - b\n" +
        "def mul(a, b):\n" +
        "    return a * b\n" +
        "def truediv(a, b):\n" +
        "    return a / b\n" +
        "def floordiv(a, b):\n" +
        "    return a // b\n" +
        "def mod(a, b):\n" +
        "    return a % b\n" +
        "def pow(a, b):\n" +
        "    return a ** b\n" +
        "def neg(a):\n" +
        "    return -a\n" +
        "def pos(a):\n" +
        "    return +a\n" +
        "def not_(a):\n" +
        "    return not a\n" +
        "def truth(a):\n" +
        "    return bool(a)\n" +
        "def eq(a, b):\n" +
        "    return a == b\n" +
        "def ne(a, b):\n" +
        "    return a != b\n" +
        "def lt(a, b):\n" +
        "    return a < b\n" +
        "def le(a, b):\n" +
        "    return a <= b\n" +
        "def gt(a, b):\n" +
        "    return a > b\n" +
        "def ge(a, b):\n" +
        "    return a >= b\n" +
        "def and_(a, b):\n" +
        "    return a & b\n" +
        "def or_(a, b):\n" +
        "    return a | b\n" +
        "def xor(a, b):\n" +
        "    return a ^ b\n" +
        "def lshift(a, b):\n" +
        "    return a << b\n" +
        "def rshift(a, b):\n" +
        "    return a >> b\n" +
        "def invert(a):\n" +
        "    return ~a\n" +
        "def concat(a, b):\n" +
        "    return a + b\n" +
        "def contains(a, b):\n" +
        "    return b in a\n" +
        "def getitem(a, i):\n" +
        "    return a[i]\n" +
        "def setitem(a, i, v):\n" +
        "    a[i] = v\n" +
        "def delitem(a, i):\n" +
        "    del a[i]\n" +
        "def is_(a, b):\n" +
        "    return a is b\n" +
        "def is_not(a, b):\n" +
        "    return a is not b\n" +
        "\n" +
        "def itemgetter(*items):\n" +
        "    if len(items) == 1:\n" +
        "        k = items[0]\n" +
        "        return lambda o: o[k]\n" +
        "    return lambda o: tuple([o[k] for k in items])\n" +
        "\n" +
        "def attrgetter(*names):\n" +
        "    def get(o, name):\n" +
        "        for part in name.split('.'):\n" +
        "            o = getattr(o, part)\n" +
        "        return o\n" +
        "    if len(names) == 1:\n" +
        "        n = names[0]\n" +
        "        return lambda o: get(o, n)\n" +
        "    return lambda o: tuple([get(o, n) for n in names])\n" +
        "\n" +
        "def methodcaller(name, *args):\n" +
        "    return lambda o: getattr(o, name)(*args)\n" +
        "\n";

    static final String PPRINT =
        "# py2me-lib: name=pprint version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME pprint: pprint(obj, width=40) and pformat(obj, width=40, indent=1) for nested lists / dicts / tuples.\n" +
        "def _fmt(o, width, indent, level):\n" +
        "    r = repr(o)\n" +
        "    if len(r) + level * indent <= width or not isinstance(o, (list, tuple, dict, set)):\n" +
        "        return r\n" +
        "    pad = ' ' * ((level + 1) * indent)\n" +
        "    if isinstance(o, dict):\n" +
        "        parts = [repr(k) + ': ' + _fmt(o[k], width, indent, level + 1) for k in o]\n" +
        "        return '{' + (',\\n' + pad).join(parts) + '}'\n" +
        "    if isinstance(o, list):\n" +
        "        open_, close = '[', ']'\n" +
        "        items = o\n" +
        "    elif isinstance(o, tuple):\n" +
        "        open_, close = '(', ')' if len(o) != 1 else ',)'\n" +
        "        items = o\n" +
        "    else:\n" +
        "        open_, close = '{', '}'\n" +
        "        items = sorted(o)\n" +
        "    parts = [_fmt(x, width, indent, level + 1) for x in items]\n" +
        "    return open_ + (',\\n' + pad).join(parts) + close\n" +
        "\n" +
        "def pformat(obj, indent=1, width=80):\n" +
        "    return _fmt(obj, width, indent, 0)\n" +
        "\n" +
        "def pprint(obj, indent=1, width=80):\n" +
        "    print(pformat(obj, indent, width))\n" +
        "\n";

    static final String QUEUE =
        "# py2me-lib: name=queue version=1.0 target=py2me subset=yes requires=heapq\n" +
        "# PY2ME queue: Queue (FIFO), LifoQueue, PriorityQueue. Single thread: get() on an empty queue raises Empty.\n" +
        "import heapq\n" +
        "\n" +
        "class Empty(Exception):\n" +
        "    pass\n" +
        "\n" +
        "class Full(Exception):\n" +
        "    pass\n" +
        "\n" +
        "class Queue:\n" +
        "    def __init__(self, maxsize=0):\n" +
        "        self.maxsize = maxsize\n" +
        "        self._q = []\n" +
        "    def qsize(self):\n" +
        "        return len(self._q)\n" +
        "    def empty(self):\n" +
        "        return len(self._q) == 0\n" +
        "    def full(self):\n" +
        "        return self.maxsize > 0 and len(self._q) >= self.maxsize\n" +
        "    def put(self, item, block=True, timeout=None):\n" +
        "        if self.full():\n" +
        "            raise Full()\n" +
        "        self._put(item)\n" +
        "    def put_nowait(self, item):\n" +
        "        self.put(item)\n" +
        "    def get(self, block=True, timeout=None):\n" +
        "        if not self._q:\n" +
        "            raise Empty()\n" +
        "        return self._get()\n" +
        "    def get_nowait(self):\n" +
        "        return self.get()\n" +
        "    def task_done(self):\n" +
        "        pass\n" +
        "    def join(self):\n" +
        "        pass\n" +
        "    def _put(self, item):\n" +
        "        self._q.append(item)\n" +
        "    def _get(self):\n" +
        "        return self._q.pop(0)\n" +
        "\n" +
        "class LifoQueue(Queue):\n" +
        "    def _get(self):\n" +
        "        return self._q.pop()\n" +
        "\n" +
        "class PriorityQueue(Queue):\n" +
        "    def _put(self, item):\n" +
        "        heapq.heappush(self._q, item)\n" +
        "    def _get(self):\n" +
        "        return heapq.heappop(self._q)\n" +
        "\n";

    static final String SECRETS =
        "# py2me-lib: name=secrets version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME secrets: token_hex, choice, randbelow. NOT cryptographically secure on a phone: use for games, not keys.\n" +
        "import random\n" +
        "\n" +
        "def randbelow(n):\n" +
        "    return random.randint(0, n - 1)\n" +
        "\n" +
        "def choice(seq):\n" +
        "    return seq[random.randint(0, len(seq) - 1)]\n" +
        "\n" +
        "def token_hex(nbytes=32):\n" +
        "    d = '0123456789abcdef'\n" +
        "    return ''.join([d[random.randint(0, 15)] for i in range(nbytes * 2)])\n" +
        "\n";

    static final String STATISTICS =
        "# py2me-lib: name=statistics version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME statistics: mean, fmean, median, median_low, median_high, mode, multimode, pstdev, pvariance, stdev, variance.\n" +
        "import math\n" +
        "\n" +
        "def mean(data):\n" +
        "    d = list(data)\n" +
        "    if not d:\n" +
        "        raise ValueError('mean requires at least one data point')\n" +
        "    return sum(d) / len(d)\n" +
        "\n" +
        "fmean = mean\n" +
        "\n" +
        "def median(data):\n" +
        "    d = sorted(data)\n" +
        "    n = len(d)\n" +
        "    if n == 0:\n" +
        "        raise ValueError('no median for empty data')\n" +
        "    if n % 2 == 1:\n" +
        "        return d[n // 2]\n" +
        "    return (d[n // 2 - 1] + d[n // 2]) / 2\n" +
        "\n" +
        "def median_low(data):\n" +
        "    d = sorted(data)\n" +
        "    n = len(d)\n" +
        "    return d[(n - 1) // 2]\n" +
        "\n" +
        "def median_high(data):\n" +
        "    d = sorted(data)\n" +
        "    return d[len(d) // 2]\n" +
        "\n" +
        "def multimode(data):\n" +
        "    counts = {}\n" +
        "    for x in data:\n" +
        "        counts[x] = counts.get(x, 0) + 1\n" +
        "    if not counts:\n" +
        "        return []\n" +
        "    best = max(counts.values())\n" +
        "    return [k for k in counts if counts[k] == best]\n" +
        "\n" +
        "def mode(data):\n" +
        "    m = multimode(data)\n" +
        "    if not m:\n" +
        "        raise ValueError('no mode for empty data')\n" +
        "    return m[0]\n" +
        "\n" +
        "def pvariance(data, mu=None):\n" +
        "    d = list(data)\n" +
        "    if not d:\n" +
        "        raise ValueError('pvariance requires at least one data point')\n" +
        "    if mu is None:\n" +
        "        mu = sum(d) / len(d)\n" +
        "    return sum([(x - mu) ** 2 for x in d]) / len(d)\n" +
        "\n" +
        "def variance(data, xbar=None):\n" +
        "    d = list(data)\n" +
        "    if len(d) < 2:\n" +
        "        raise ValueError('variance requires at least two data points')\n" +
        "    if xbar is None:\n" +
        "        xbar = sum(d) / len(d)\n" +
        "    return sum([(x - xbar) ** 2 for x in d]) / (len(d) - 1)\n" +
        "\n" +
        "def pstdev(data, mu=None):\n" +
        "    return math.sqrt(pvariance(data, mu))\n" +
        "\n" +
        "def stdev(data, xbar=None):\n" +
        "    return math.sqrt(variance(data, xbar))\n" +
        "\n";

    static final String STRUCT =
        "# py2me-lib: name=struct version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME struct: pack / unpack / calcsize for formats of  < > = !  and  b B h H i I l L q Q ? x  (counts allowed).\n" +
        "# pack returns a list of byte values (PY2ME has no bytes type); unpack takes such a list.\n" +
        "_SIZES = {'b': 1, 'B': 1, 'h': 2, 'H': 2, 'i': 4, 'I': 4, 'l': 4, 'L': 4, 'q': 8, 'Q': 8, '?': 1, 'x': 1, 'c': 1}\n" +
        "\n" +
        "def _parse(fmt):\n" +
        "    little = True\n" +
        "    i = 0\n" +
        "    if fmt and fmt[0] in '<>=!@':\n" +
        "        little = fmt[0] in '<=@'\n" +
        "        i = 1\n" +
        "    items = []\n" +
        "    while i < len(fmt):\n" +
        "        n = ''\n" +
        "        while i < len(fmt) and fmt[i].isdigit():\n" +
        "            n += fmt[i]\n" +
        "            i += 1\n" +
        "        c = fmt[i]\n" +
        "        i += 1\n" +
        "        if c not in _SIZES and c != 's':\n" +
        "            raise ValueError('bad char in struct format: ' + c)\n" +
        "        items.append((c, int(n) if n else 1))\n" +
        "    return little, items\n" +
        "\n" +
        "def calcsize(fmt):\n" +
        "    little, items = _parse(fmt)\n" +
        "    total = 0\n" +
        "    for c, n in items:\n" +
        "        total += n * (1 if c == 's' else _SIZES[c])\n" +
        "    return total\n" +
        "\n" +
        "def pack(fmt, *vals):\n" +
        "    little, items = _parse(fmt)\n" +
        "    out = []\n" +
        "    k = 0\n" +
        "    for c, n in items:\n" +
        "        if c == 's':\n" +
        "            s = vals[k]\n" +
        "            k += 1\n" +
        "            data = [ord(ch) & 255 for ch in s] if isinstance(s, str) else list(s)\n" +
        "            data = (data + [0] * n)[:n]\n" +
        "            out.extend(data)\n" +
        "            continue\n" +
        "        for r in range(n):\n" +
        "            if c == 'x':\n" +
        "                out.append(0)\n" +
        "                continue\n" +
        "            v = vals[k]\n" +
        "            k += 1\n" +
        "            if c == '?':\n" +
        "                v = 1 if v else 0\n" +
        "            elif c == 'c':\n" +
        "                v = ord(v) if isinstance(v, str) else v\n" +
        "            size = _SIZES[c]\n" +
        "            if c in 'bhilq' and v < 0:\n" +
        "                v = v + (1 << (8 * size))\n" +
        "            if v < 0 or v >= (1 << (8 * size)):\n" +
        "                raise ValueError('argument out of range for format ' + c)\n" +
        "            b = [(v >> (8 * j)) & 255 for j in range(size)]\n" +
        "            if not little:\n" +
        "                b.reverse()\n" +
        "            out.extend(b)\n" +
        "    return out\n" +
        "\n" +
        "def unpack(fmt, data):\n" +
        "    little, items = _parse(fmt)\n" +
        "    data = list(data)\n" +
        "    if len(data) != calcsize(fmt):\n" +
        "        raise ValueError('unpack requires a buffer of ' + str(calcsize(fmt)) + ' bytes')\n" +
        "    out = []\n" +
        "    p = 0\n" +
        "    for c, n in items:\n" +
        "        if c == 's':\n" +
        "            out.append(''.join([chr(x) for x in data[p:p + n]]))\n" +
        "            p += n\n" +
        "            continue\n" +
        "        for r in range(n):\n" +
        "            size = _SIZES[c]\n" +
        "            b = data[p:p + size]\n" +
        "            p += size\n" +
        "            if c == 'x':\n" +
        "                continue\n" +
        "            if not little:\n" +
        "                b = b[::-1]\n" +
        "            v = 0\n" +
        "            for j in range(size):\n" +
        "                v |= b[j] << (8 * j)\n" +
        "            if c in 'bhilq' and v >= (1 << (8 * size - 1)):\n" +
        "                v -= (1 << (8 * size))\n" +
        "            if c == '?':\n" +
        "                v = bool(v)\n" +
        "            elif c == 'c':\n" +
        "                v = chr(v)\n" +
        "            out.append(v)\n" +
        "    return tuple(out)\n" +
        "\n";

    static final String THREADING =
        "# py2me-lib: name=threading version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME threading: NO real threads. Thread.start() runs the target at once, to the end, then returns.\n" +
        "# Lock / RLock / Event / Semaphore exist so desktop code imports and runs in a simple, sequential way.\n" +
        "class Thread:\n" +
        "    def __init__(self, group=None, target=None, name=None, args=(), kwargs=None, daemon=None):\n" +
        "        self._target = target\n" +
        "        self._args = args\n" +
        "        self._kwargs = kwargs or {}\n" +
        "        self.name = name or 'Thread'\n" +
        "        self.daemon = daemon\n" +
        "        self._started = False\n" +
        "    def run(self):\n" +
        "        if self._target is not None:\n" +
        "            self._target(*self._args, **self._kwargs)\n" +
        "    def start(self):\n" +
        "        if self._started:\n" +
        "            raise RuntimeError('threads can only be started once')\n" +
        "        self._started = True\n" +
        "        self.run()\n" +
        "    def join(self, timeout=None):\n" +
        "        pass\n" +
        "    def is_alive(self):\n" +
        "        return False\n" +
        "\n" +
        "class Lock:\n" +
        "    def __init__(self):\n" +
        "        self._locked = False\n" +
        "    def acquire(self, blocking=True, timeout=-1):\n" +
        "        if self._locked and not blocking:\n" +
        "            return False\n" +
        "        self._locked = True\n" +
        "        return True\n" +
        "    def release(self):\n" +
        "        self._locked = False\n" +
        "    def locked(self):\n" +
        "        return self._locked\n" +
        "    def __enter__(self):\n" +
        "        self.acquire()\n" +
        "        return self\n" +
        "    def __exit__(self, *a):\n" +
        "        self.release()\n" +
        "        return False\n" +
        "\n" +
        "RLock = Lock\n" +
        "\n" +
        "class Event:\n" +
        "    def __init__(self):\n" +
        "        self._f = False\n" +
        "    def set(self):\n" +
        "        self._f = True\n" +
        "    def clear(self):\n" +
        "        self._f = False\n" +
        "    def is_set(self):\n" +
        "        return self._f\n" +
        "    def wait(self, timeout=None):\n" +
        "        return self._f\n" +
        "\n" +
        "class Semaphore:\n" +
        "    def __init__(self, value=1):\n" +
        "        self._v = value\n" +
        "    def acquire(self, blocking=True, timeout=None):\n" +
        "        if self._v <= 0:\n" +
        "            return False\n" +
        "        self._v -= 1\n" +
        "        return True\n" +
        "    def release(self):\n" +
        "        self._v += 1\n" +
        "    def __enter__(self):\n" +
        "        self.acquire()\n" +
        "        return self\n" +
        "    def __exit__(self, *a):\n" +
        "        self.release()\n" +
        "        return False\n" +
        "\n" +
        "def current_thread():\n" +
        "    return Thread(name='MainThread')\n" +
        "\n" +
        "def active_count():\n" +
        "    return 1\n" +
        "\n";

    static final String TYPES =
        "# py2me-lib: name=types version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME types: SimpleNamespace.\n" +
        "class SimpleNamespace:\n" +
        "    def __init__(self, **kw):\n" +
        "        for k in kw:\n" +
        "            setattr(self, k, kw[k])\n" +
        "    def __repr__(self):\n" +
        "        items = []\n" +
        "        for k in self.__dict__:\n" +
        "            items.append(k + '=' + repr(getattr(self, k)))\n" +
        "        return 'namespace(' + ', '.join(items) + ')'\n" +
        "    def __eq__(self, o):\n" +
        "        return isinstance(o, SimpleNamespace) and self.__dict__ == o.__dict__\n" +
        "\n";

    static final String UUID =
        "# py2me-lib: name=uuid version=1.0 target=py2me subset=yes requires=\n" +
        "# PY2ME uuid: uuid4() random UUIDs (not cryptographically secure).\n" +
        "import random\n" +
        "\n" +
        "class UUID:\n" +
        "    def __init__(self, hex):\n" +
        "        self.hex = hex.replace('-', '')\n" +
        "    def __str__(self):\n" +
        "        h = self.hex\n" +
        "        return h[0:8] + '-' + h[8:12] + '-' + h[12:16] + '-' + h[16:20] + '-' + h[20:32]\n" +
        "    def __repr__(self):\n" +
        "        return \"UUID('\" + str(self) + \"')\"\n" +
        "    def __eq__(self, o):\n" +
        "        return isinstance(o, UUID) and o.hex == self.hex\n" +
        "\n" +
        "def uuid4():\n" +
        "    d = '0123456789abcdef'\n" +
        "    h = [d[random.randint(0, 15)] for i in range(32)]\n" +
        "    h[12] = '4'\n" +
        "    h[16] = '89ab'[random.randint(0, 3)]\n" +
        "    return UUID(''.join(h))\n" +
        "\n";

    /** @return Python source of a compat module, or null. */
    static String source(String name) {
        if (name.equals("string")) return STRING;
        if (name.equals("collections")) return COLLECTIONS;
        if (name.equals("functools")) return FUNCTOOLS;
        if (name.equals("itertools")) return ITERTOOLS;
        if (name.equals("copy")) return COPY;
        if (name.equals("json")) return JSON;
        if (name.equals("typing")) return TYPING;
        if (name.equals("__future__")) return FUTURE;
        if (name.equals("abc")) return ABC;
        if (name.equals("textwrap")) return TEXTWRAP;
        if (name.equals("requests")) return REQUESTS;
        if (name.equals("e32")) return E32;
        if (name.equals("appuifw")) return APPUIFW;
        if (name.equals("audio")) return AUDIO;
        if (name.equals("sysinfo")) return SYSINFO;
        if (name.equals("re")) return RE;
        if (name.equals("datetime")) return DATETIME;
        if (name.equals("key_codes")) return KEY_CODES;
        if (name.equals("graphics")) return GRAPHICS;
        if (name.equals("icons")) return ICONS;
        if (name.equals("base64")) return BASE64;
        if (name.equals("binascii")) return BINASCII;
        if (name.equals("bisect")) return BISECT;
        if (name.equals("calendar")) return CALENDAR;
        if (name.equals("contextlib")) return CONTEXTLIB;
        if (name.equals("csv")) return CSV;
        if (name.equals("enum")) return ENUM;
        if (name.equals("fnmatch")) return FNMATCH;
        if (name.equals("fractions")) return FRACTIONS;
        if (name.equals("hashlib")) return HASHLIB;
        if (name.equals("heapq")) return HEAPQ;
        if (name.equals("html")) return HTML;
        if (name.equals("io")) return IO;
        if (name.equals("logging")) return LOGGING;
        if (name.equals("operator")) return OPERATOR;
        if (name.equals("pprint")) return PPRINT;
        if (name.equals("queue")) return QUEUE;
        if (name.equals("secrets")) return SECRETS;
        if (name.equals("statistics")) return STATISTICS;
        if (name.equals("struct")) return STRUCT;
        if (name.equals("threading")) return THREADING;
        if (name.equals("types")) return TYPES;
        if (name.equals("uuid")) return UUID;
        if (name.equals("py2me_desktop")) return "# On the phone the PY2ME APIs are built in: nothing to do.\n";
        return null;
    }
}
