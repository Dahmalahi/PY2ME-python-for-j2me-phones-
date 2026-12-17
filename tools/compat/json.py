# PY2ME json (desktop-compatible subset: dumps, loads, dump, load)
class JSONDecodeError(ValueError):
    pass

def _esc(s):
    out = []
    for c in s:
        if c == '"':
            out.append('\\"')
        elif c == '\\':
            out.append('\\\\')
        elif c == '\n':
            out.append('\\n')
        elif c == '\r':
            out.append('\\r')
        elif c == '\t':
            out.append('\\t')
        elif ord(c) < 32:
            out.append('\\u' + ('0000' + hex(ord(c))[2:])[-4:])
        else:
            out.append(c)
    return '"' + ''.join(out) + '"'

def dumps(obj, indent=None, sort_keys=False, separators=None, ensure_ascii=False, default=None):
    item_sep = ', '
    key_sep = ': '
    if separators:
        item_sep, key_sep = separators
    elif indent is not None:
        item_sep = ','
    def enc(o, level):
        if o is None:
            return 'null'
        if o is True:
            return 'true'
        if o is False:
            return 'false'
        if isinstance(o, (int, float)):
            return repr(o)
        if isinstance(o, str):
            return _esc(o)
        if isinstance(o, (list, tuple)):
            if not o:
                return '[]'
            parts = [enc(x, level + 1) for x in o]
            if indent is None:
                return '[' + item_sep.join(parts) + ']'
            pad = '\n' + ' ' * (indent * (level + 1))
            return '[' + pad + (item_sep + pad).join(parts) + '\n' + ' ' * (indent * level) + ']'
        if isinstance(o, dict):
            if not o:
                return '{}'
            keys = sorted(o.keys()) if sort_keys else list(o.keys())
            parts = [_esc(str(k)) + key_sep + enc(o[k], level + 1) for k in keys]
            if indent is None:
                return '{' + item_sep.join(parts) + '}'
            pad = '\n' + ' ' * (indent * (level + 1))
            return '{' + pad + (item_sep + pad).join(parts) + '\n' + ' ' * (indent * level) + '}'
        if default is not None:
            return enc(default(o), level)
        raise TypeError('Object of type ' + str(type(o)) + ' is not JSON serializable')
    return enc(obj, 0)

def loads(s):
    st = {'i': 0}
    n = len(s)
    def ws():
        while st['i'] < n and s[st['i']] in ' \t\r\n':
            st['i'] += 1
    def fail(msg):
        raise JSONDecodeError(msg + ' at char ' + str(st['i']))
    def val():
        ws()
        if st['i'] >= n:
            fail('Expecting value')
        c = s[st['i']]
        if c == '{':
            st['i'] += 1
            d = {}
            ws()
            if st['i'] < n and s[st['i']] == '}':
                st['i'] += 1
                return d
            while True:
                ws()
                if st['i'] >= n or s[st['i']] != '"':
                    fail('Expecting property name')
                k = string()
                ws()
                if st['i'] >= n or s[st['i']] != ':':
                    fail("Expecting ':'")
                st['i'] += 1
                d[k] = val()
                ws()
                if st['i'] < n and s[st['i']] == ',':
                    st['i'] += 1
                    continue
                if st['i'] < n and s[st['i']] == '}':
                    st['i'] += 1
                    return d
                fail("Expecting ',' or '}'")
        if c == '[':
            st['i'] += 1
            l = []
            ws()
            if st['i'] < n and s[st['i']] == ']':
                st['i'] += 1
                return l
            while True:
                l.append(val())
                ws()
                if st['i'] < n and s[st['i']] == ',':
                    st['i'] += 1
                    continue
                if st['i'] < n and s[st['i']] == ']':
                    st['i'] += 1
                    return l
                fail("Expecting ',' or ']'")
        if c == '"':
            return string()
        if s[st['i']:st['i'] + 4] == 'true':
            st['i'] += 4
            return True
        if s[st['i']:st['i'] + 5] == 'false':
            st['i'] += 5
            return False
        if s[st['i']:st['i'] + 4] == 'null':
            st['i'] += 4
            return None
        j = st['i']
        while j < n and s[j] in '+-0123456789.eE':
            j += 1
        if j == st['i']:
            fail('Expecting value')
        t = s[st['i']:j]
        st['i'] = j
        if '.' in t or 'e' in t or 'E' in t:
            return float(t)
        return int(t)
    def string():
        st['i'] += 1
        out = []
        while st['i'] < n:
            c = s[st['i']]
            if c == '"':
                st['i'] += 1
                return ''.join(out)
            if c == '\\':
                st['i'] += 1
                e = s[st['i']]
                if e == 'n':
                    out.append('\n')
                elif e == 't':
                    out.append('\t')
                elif e == 'r':
                    out.append('\r')
                elif e == 'b':
                    out.append('\b')
                elif e == 'f':
                    out.append('\f')
                elif e == 'u':
                    out.append(chr(int(s[st['i'] + 1:st['i'] + 5], 16)))
                    st['i'] += 4
                else:
                    out.append(e)
                st['i'] += 1
                continue
            out.append(c)
            st['i'] += 1
        fail('Unterminated string')
    v = val()
    ws()
    if st['i'] != n:
        fail('Extra data')
    return v

def dump(obj, fp, **kw):
    fp.write(dumps(obj, **kw))

def load(fp):
    return loads(fp.read())
