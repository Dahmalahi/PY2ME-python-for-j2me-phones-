# py2me-lib: name=struct version=1.0 target=py2me subset=yes requires=
# PY2ME struct: pack / unpack / calcsize for formats of  < > = !  and  b B h H i I l L q Q ? x  (counts allowed).
# pack returns a list of byte values (PY2ME has no bytes type); unpack takes such a list.
_SIZES = {'b': 1, 'B': 1, 'h': 2, 'H': 2, 'i': 4, 'I': 4, 'l': 4, 'L': 4, 'q': 8, 'Q': 8, '?': 1, 'x': 1, 'c': 1}

def _parse(fmt):
    little = True
    i = 0
    if fmt and fmt[0] in '<>=!@':
        little = fmt[0] in '<=@'
        i = 1
    items = []
    while i < len(fmt):
        n = ''
        while i < len(fmt) and fmt[i].isdigit():
            n += fmt[i]
            i += 1
        c = fmt[i]
        i += 1
        if c not in _SIZES and c != 's':
            raise ValueError('bad char in struct format: ' + c)
        items.append((c, int(n) if n else 1))
    return little, items

def calcsize(fmt):
    little, items = _parse(fmt)
    total = 0
    for c, n in items:
        total += n * (1 if c == 's' else _SIZES[c])
    return total

def pack(fmt, *vals):
    little, items = _parse(fmt)
    out = []
    k = 0
    for c, n in items:
        if c == 's':
            s = vals[k]
            k += 1
            data = [ord(ch) & 255 for ch in s] if isinstance(s, str) else list(s)
            data = (data + [0] * n)[:n]
            out.extend(data)
            continue
        for r in range(n):
            if c == 'x':
                out.append(0)
                continue
            v = vals[k]
            k += 1
            if c == '?':
                v = 1 if v else 0
            elif c == 'c':
                v = ord(v) if isinstance(v, str) else v
            size = _SIZES[c]
            if c in 'bhilq' and v < 0:
                v = v + (1 << (8 * size))
            if v < 0 or v >= (1 << (8 * size)):
                raise ValueError('argument out of range for format ' + c)
            b = [(v >> (8 * j)) & 255 for j in range(size)]
            if not little:
                b.reverse()
            out.extend(b)
    return out

def unpack(fmt, data):
    little, items = _parse(fmt)
    data = list(data)
    if len(data) != calcsize(fmt):
        raise ValueError('unpack requires a buffer of ' + str(calcsize(fmt)) + ' bytes')
    out = []
    p = 0
    for c, n in items:
        if c == 's':
            out.append(''.join([chr(x) for x in data[p:p + n]]))
            p += n
            continue
        for r in range(n):
            size = _SIZES[c]
            b = data[p:p + size]
            p += size
            if c == 'x':
                continue
            if not little:
                b = b[::-1]
            v = 0
            for j in range(size):
                v |= b[j] << (8 * j)
            if c in 'bhilq' and v >= (1 << (8 * size - 1)):
                v -= (1 << (8 * size))
            if c == '?':
                v = bool(v)
            elif c == 'c':
                v = chr(v)
            out.append(v)
    return tuple(out)
