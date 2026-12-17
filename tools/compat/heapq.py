# py2me-lib: name=heapq version=1.0 target=py2me subset=yes requires=
# PY2ME heapq: heappush, heappop, heapify, heappushpop, heapreplace, nlargest, nsmallest, merge.
def _up(h, i):
    x = h[i]
    while i > 0:
        p = (i - 1) // 2
        if x < h[p]:
            h[i] = h[p]
            i = p
        else:
            break
    h[i] = x

def _down(h, i):
    n = len(h)
    x = h[i]
    while True:
        c = 2 * i + 1
        if c >= n:
            break
        if c + 1 < n and h[c + 1] < h[c]:
            c += 1
        if h[c] < x:
            h[i] = h[c]
            i = c
        else:
            break
    h[i] = x

def heappush(h, x):
    h.append(x)
    _up(h, len(h) - 1)

def heappop(h):
    last = h.pop()
    if h:
        top = h[0]
        h[0] = last
        _down(h, 0)
        return top
    return last

def heapify(h):
    for i in range(len(h) // 2 - 1, -1, -1):
        _down(h, i)

def heappushpop(h, x):
    if h and h[0] < x:
        top = h[0]
        h[0] = x
        _down(h, 0)
        return top
    return x

def heapreplace(h, x):
    top = h[0]
    h[0] = x
    _down(h, 0)
    return top

def nsmallest(n, it, key=None):
    return sorted(it, key=key)[:n]

def nlargest(n, it, key=None):
    return sorted(it, key=key, reverse=True)[:n]

def merge(*its):
    out = []
    for it in its:
        out.extend(list(it))
    return iter(sorted(out))
