# py2me-lib: name=types version=1.0 target=py2me subset=yes requires=
# PY2ME types: SimpleNamespace.
class SimpleNamespace:
    def __init__(self, **kw):
        for k in kw:
            setattr(self, k, kw[k])
    def __repr__(self):
        items = []
        for k in self.__dict__:
            items.append(k + '=' + repr(getattr(self, k)))
        return 'namespace(' + ', '.join(items) + ')'
    def __eq__(self, o):
        return isinstance(o, SimpleNamespace) and self.__dict__ == o.__dict__
