# PY2ME textwrap (wrap, fill, dedent, indent, shorten)
def wrap(text, width=70):
    words = text.split()
    lines = []
    cur = ''
    for w in words:
        if cur and len(cur) + 1 + len(w) > width:
            lines.append(cur)
            cur = w
        else:
            cur = w if not cur else cur + ' ' + w
    if cur:
        lines.append(cur)
    return lines

def fill(text, width=70):
    return '\n'.join(wrap(text, width))

def dedent(text):
    lines = text.split('\n')
    m = None
    for l in lines:
        if l.strip():
            k = len(l) - len(l.lstrip())
            m = k if m is None or k < m else m
    if not m:
        return text
    return '\n'.join([l[m:] if l.strip() else l.strip() for l in lines])

def indent(text, prefix):
    return '\n'.join([prefix + l if l.strip() else l for l in text.split('\n')])

def shorten(text, width, placeholder=' [...]'):
    t = ' '.join(text.split())
    if len(t) <= width:
        return t
    return t[:max(0, width - len(placeholder))].rstrip() + placeholder
