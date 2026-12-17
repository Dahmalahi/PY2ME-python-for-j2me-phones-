# py2me-lib: name=html version=1.0 target=py2me subset=yes requires=
# PY2ME html: escape, unescape (common entities and numeric ones).
def escape(s, quote=True):
    s = s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    if quote:
        s = s.replace('"', '&quot;').replace("'", '&#x27;')
    return s

_NAMED = {'amp': '&', 'lt': '<', 'gt': '>', 'quot': '"', 'apos': "'", 'nbsp': ' ', 'copy': '\xa9', 'hellip': '...'}

def unescape(s):
    out = []
    i = 0
    while i < len(s):
        c = s[i]
        if c == '&':
            j = s.find(';', i)
            if j > i and j - i < 10:
                name = s[i + 1:j]
                if name in _NAMED:
                    out.append(_NAMED[name])
                    i = j + 1
                    continue
                if name.startswith('#'):
                    try:
                        v = int(name[2:], 16) if name[1:2] in 'xX' else int(name[1:])
                        out.append(chr(v))
                        i = j + 1
                        continue
                    except ValueError:
                        pass
        out.append(c)
        i += 1
    return ''.join(out)
