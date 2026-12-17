# PY2ME itertools (desktop-compatible subset; results are computed eagerly, so no endless iterators)
def chain(*its):
    out = []
    for it in its:
        out.extend(list(it))
    return iter(out)

def from_iterable(its):
    return chain(*list(its))

def repeat(x, times=None):
    if times is None:
        raise ValueError('PY2ME: repeat() needs a count (no endless iterators)')
    return iter([x] * times)

def count(start=0, step=1, stop=None):
    if stop is None:
        raise ValueError('PY2ME: count() needs stop= (no endless iterators); use range()')
    out = []
    v = start
    while (step > 0 and v < stop) or (step < 0 and v > stop):
        out.append(v)
        v += step
    return iter(out)

def islice(it, *args):
    l = list(it)
    if len(args) == 1:
        return iter(l[:args[0]])
    start = args[0] or 0
    stop = args[1] if args[1] is not None else len(l)
    step = args[2] if len(args) > 2 and args[2] else 1
    return iter(l[start:stop:step])

def accumulate(it, fn=None, initial=None):
    out = []
    acc = initial
    first = initial is None
    if not first:
        out.append(acc)
    for x in it:
        if first:
            acc = x
            first = False
        else:
            acc = fn(acc, x) if fn else acc + x
        out.append(acc)
    return iter(out)

def product(*its, repeat=1):
    pools = [list(p) for p in its] * repeat
    res = [[]]
    for pool in pools:
        res = [r + [y] for r in res for y in pool]
    return iter([tuple(r) for r in res])

def permutations(it, r=None):
    pool = list(it)
    n = len(pool)
    if r is None:
        r = n
    out = []
    def rec(prefix, used):
        if len(prefix) == r:
            out.append(tuple(prefix))
            return
        for i in range(n):
            if not used[i]:
                used[i] = True
                rec(prefix + [pool[i]], used)
                used[i] = False
    rec([], [False] * n)
    return iter(out)

def combinations(it, r):
    pool = list(it)
    out = []
    def rec(start, prefix):
        if len(prefix) == r:
            out.append(tuple(prefix))
            return
        for i in range(start, len(pool)):
            rec(i + 1, prefix + [pool[i]])
    rec(0, [])
    return iter(out)

def combinations_with_replacement(it, r):
    pool = list(it)
    out = []
    def rec(start, prefix):
        if len(prefix) == r:
            out.append(tuple(prefix))
            return
        for i in range(start, len(pool)):
            rec(i, prefix + [pool[i]])
    rec(0, [])
    return iter(out)

def zip_longest(*its, fillvalue=None):
    ls = [list(i) for i in its]
    n = max([len(l) for l in ls]) if ls else 0
    return iter([tuple([l[i] if i < len(l) else fillvalue for l in ls]) for i in range(n)])

def groupby(it, key=None):
    out = []
    cur = []
    ck = None
    first = True
    for x in it:
        k = key(x) if key else x
        if first or k != ck:
            if not first:
                out.append((ck, iter(cur)))
            cur = []
            ck = k
            first = False
        cur.append(x)
    if not first:
        out.append((ck, iter(cur)))
    return iter(out)

def starmap(fn, it):
    return iter([fn(*a) for a in it])

def takewhile(pred, it):
    out = []
    for x in it:
        if not pred(x):
            break
        out.append(x)
    return iter(out)

def dropwhile(pred, it):
    out = []
    dropping = True
    for x in it:
        if dropping and pred(x):
            continue
        dropping = False
        out.append(x)
    return iter(out)

def compress(data, sel):
    return iter([d for d, s in zip(data, sel) if s])

def pairwise(it):
    l = list(it)
    return iter([(l[i], l[i + 1]) for i in range(len(l) - 1)])
