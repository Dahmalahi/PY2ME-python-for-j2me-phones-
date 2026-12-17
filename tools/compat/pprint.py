# py2me-lib: name=pprint version=1.0 target=py2me subset=yes requires=
# PY2ME pprint: pprint(obj, width=40) and pformat(obj, width=40, indent=1) for nested lists / dicts / tuples.
def _fmt(o, width, indent, level):
    r = repr(o)
    if len(r) + level * indent <= width or not isinstance(o, (list, tuple, dict, set)):
        return r
    pad = ' ' * ((level + 1) * indent)
    if isinstance(o, dict):
        parts = [repr(k) + ': ' + _fmt(o[k], width, indent, level + 1) for k in o]
        return '{' + (',\n' + pad).join(parts) + '}'
    if isinstance(o, list):
        open_, close = '[', ']'
        items = o
    elif isinstance(o, tuple):
        open_, close = '(', ')' if len(o) != 1 else ',)'
        items = o
    else:
        open_, close = '{', '}'
        items = sorted(o)
    parts = [_fmt(x, width, indent, level + 1) for x in items]
    return open_ + (',\n' + pad).join(parts) + close

def pformat(obj, indent=1, width=80):
    return _fmt(obj, width, indent, 0)

def pprint(obj, indent=1, width=80):
    print(pformat(obj, indent, width))
