# py2me-lib: name=operator version=1.0 target=py2me subset=yes requires=
# PY2ME operator: arithmetic / comparison functions, itemgetter, attrgetter, methodcaller.
def add(a, b):
    return a + b
def sub(a, b):
    return a - b
def mul(a, b):
    return a * b
def truediv(a, b):
    return a / b
def floordiv(a, b):
    return a // b
def mod(a, b):
    return a % b
def pow(a, b):
    return a ** b
def neg(a):
    return -a
def pos(a):
    return +a
def not_(a):
    return not a
def truth(a):
    return bool(a)
def eq(a, b):
    return a == b
def ne(a, b):
    return a != b
def lt(a, b):
    return a < b
def le(a, b):
    return a <= b
def gt(a, b):
    return a > b
def ge(a, b):
    return a >= b
def and_(a, b):
    return a & b
def or_(a, b):
    return a | b
def xor(a, b):
    return a ^ b
def lshift(a, b):
    return a << b
def rshift(a, b):
    return a >> b
def invert(a):
    return ~a
def concat(a, b):
    return a + b
def contains(a, b):
    return b in a
def getitem(a, i):
    return a[i]
def setitem(a, i, v):
    a[i] = v
def delitem(a, i):
    del a[i]
def is_(a, b):
    return a is b
def is_not(a, b):
    return a is not b

def itemgetter(*items):
    if len(items) == 1:
        k = items[0]
        return lambda o: o[k]
    return lambda o: tuple([o[k] for k in items])

def attrgetter(*names):
    def get(o, name):
        for part in name.split('.'):
            o = getattr(o, part)
        return o
    if len(names) == 1:
        n = names[0]
        return lambda o: get(o, n)
    return lambda o: tuple([get(o, n) for n in names])

def methodcaller(name, *args):
    return lambda o: getattr(o, name)(*args)
