# PY2ME collections (desktop-compatible subset): defaultdict, Counter, deque, OrderedDict, namedtuple
class defaultdict:
    def __init__(self, default_factory=None, *args):
        self.default_factory = default_factory
        self._d = dict(*args)
    def __getitem__(self, k):
        if k in self._d:
            return self._d[k]
        if self.default_factory is None:
            raise KeyError(k)
        v = self.default_factory()
        self._d[k] = v
        return v
    def __setitem__(self, k, v):
        self._d[k] = v
    def __delitem__(self, k):
        del self._d[k]
    def __contains__(self, k):
        return k in self._d
    def __len__(self):
        return len(self._d)
    def __iter__(self):
        return iter(list(self._d.keys()))
    def __repr__(self):
        return 'defaultdict(' + repr(self.default_factory) + ', ' + repr(self._d) + ')'
    def __str__(self):
        return self.__repr__()
    def get(self, k, d=None):
        return self._d.get(k, d)
    def keys(self):
        return self._d.keys()
    def values(self):
        return self._d.values()
    def items(self):
        return self._d.items()
    def pop(self, k, *d):
        return self._d.pop(k, *d)
    def setdefault(self, k, d=None):
        return self._d.setdefault(k, d)
    def update(self, *a, **kw):
        self._d.update(*a, **kw)
    def clear(self):
        self._d.clear()
    def copy(self):
        n = defaultdict(self.default_factory)
        n._d = dict(self._d)
        return n

def OrderedDict(*args, **kw):
    # PY2ME dicts keep insertion order already
    d = dict(*args)
    d.update(kw)
    return d

class Counter:
    def __init__(self, iterable=None, **kw):
        self._d = {}
        if iterable is not None:
            self.update(iterable)
        for k in kw:
            self._d[k] = kw[k]
    def update(self, iterable):
        if isinstance(iterable, dict):
            for k in iterable:
                self._d[k] = self._d.get(k, 0) + iterable[k]
        else:
            for x in iterable:
                self._d[x] = self._d.get(x, 0) + 1
    def __getitem__(self, k):
        return self._d.get(k, 0)
    def __setitem__(self, k, v):
        self._d[k] = v
    def __contains__(self, k):
        return k in self._d
    def __len__(self):
        return len(self._d)
    def __iter__(self):
        return iter(list(self._d.keys()))
    def keys(self):
        return self._d.keys()
    def values(self):
        return self._d.values()
    def items(self):
        return self._d.items()
    def get(self, k, d=None):
        return self._d.get(k, d)
    def total(self):
        return sum(self._d.values())
    def most_common(self, n=None):
        pairs = sorted(self._d.items(), key=lambda p: -p[1])
        return pairs if n is None else pairs[:n]
    def elements(self):
        out = []
        for k in self._d:
            for i in range(self._d[k]):
                out.append(k)
        return out
    def __repr__(self):
        return 'Counter(' + repr(dict(self.most_common())) + ')'
    def __str__(self):
        return self.__repr__()

class deque:
    def __init__(self, iterable=(), maxlen=None):
        self.maxlen = maxlen
        self._l = []
        for x in iterable:
            self.append(x)
    def append(self, x):
        self._l.append(x)
        if self.maxlen is not None and len(self._l) > self.maxlen:
            self._l.pop(0)
    def appendleft(self, x):
        self._l.insert(0, x)
        if self.maxlen is not None and len(self._l) > self.maxlen:
            self._l.pop()
    def pop(self):
        if not self._l:
            raise IndexError('pop from an empty deque')
        return self._l.pop()
    def popleft(self):
        if not self._l:
            raise IndexError('pop from an empty deque')
        return self._l.pop(0)
    def extend(self, it):
        for x in it:
            self.append(x)
    def extendleft(self, it):
        for x in it:
            self.appendleft(x)
    def rotate(self, n=1):
        if self._l:
            n = n % len(self._l)
            self._l = self._l[-n:] + self._l[:-n]
    def clear(self):
        self._l = []
    def __len__(self):
        return len(self._l)
    def __iter__(self):
        return iter(list(self._l))
    def __getitem__(self, i):
        return self._l[i]
    def __setitem__(self, i, v):
        self._l[i] = v
    def __contains__(self, x):
        return x in self._l
    def __repr__(self):
        return 'deque(' + repr(self._l) + ')'
    def __str__(self):
        return self.__repr__()

def namedtuple(typename, field_names, defaults=None):
    if isinstance(field_names, str):
        field_names = field_names.replace(',', ' ').split()
    fields = list(field_names)
    defs = list(defaults) if defaults else []
    class _NT:
        _fields = tuple(fields)
        def __init__(self, *args, **kw):
            vals = list(args)
            need = len(fields) - len(vals)
            for i in range(len(vals), len(fields)):
                f = fields[i]
                if f in kw:
                    vals.append(kw[f])
                else:
                    j = i - (len(fields) - len(defs))
                    if j < 0:
                        raise TypeError(typename + '() missing argument: ' + f)
                    vals.append(defs[j])
            for i in range(len(fields)):
                setattr(self, fields[i], vals[i])
        def __getitem__(self, i):
            return getattr(self, fields[i])
        def __len__(self):
            return len(fields)
        def __iter__(self):
            return iter([getattr(self, f) for f in fields])
        def __eq__(self, o):
            return list(self) == list(o)
        def _asdict(self):
            return {f: getattr(self, f) for f in fields}
        def _replace(self, **kw):
            d = self._asdict()
            d.update(kw)
            return _NT(**d)
        def __repr__(self):
            return typename + '(' + ', '.join([f + '=' + repr(getattr(self, f)) for f in fields]) + ')'
        def __str__(self):
            return self.__repr__()
    return _NT
