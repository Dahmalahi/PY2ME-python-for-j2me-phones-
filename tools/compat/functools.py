# PY2ME functools (desktop-compatible subset)
class _Missing:
    pass
_MISSING = _Missing()

def reduce(fn, seq, initial=_MISSING):
    it = list(seq)
    if initial is _MISSING:
        if not it:
            raise TypeError('reduce() of empty sequence with no initial value')
        acc = it[0]
        it = it[1:]
    else:
        acc = initial
    for x in it:
        acc = fn(acc, x)
    return acc

def partial(fn, *args, **kw):
    def call(*a, **k):
        kk = dict(kw)
        kk.update(k)
        return fn(*(args + a), **kk)
    return call

def wraps(wrapped):
    def deco(f):
        return f
    return deco

def lru_cache(maxsize=128):
    def deco(fn):
        cache = {}
        def call(*args):
            if args in cache:
                return cache[args]
            v = fn(*args)
            cache[args] = v
            return v
        return call
    if callable(maxsize):
        return deco(maxsize)
    return deco

cache = lru_cache

def cmp_to_key(cmp):
    class K:
        def __init__(self, obj):
            self.obj = obj
        def __lt__(self, o):
            return cmp(self.obj, o.obj) < 0
        def __gt__(self, o):
            return cmp(self.obj, o.obj) > 0
        def __eq__(self, o):
            return cmp(self.obj, o.obj) == 0
        def __le__(self, o):
            return cmp(self.obj, o.obj) <= 0
        def __ge__(self, o):
            return cmp(self.obj, o.obj) >= 0
    return K
