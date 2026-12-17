# py2me-lib: name=contextlib version=1.0 target=py2me subset=yes requires=
# PY2ME contextlib: contextmanager (uses lazy generators), suppress, closing, nullcontext.
class _GenCM:
    def __init__(self, gen):
        self.gen = gen
    def __enter__(self):
        return next(self.gen)
    def __exit__(self, t, v, tb):
        if t is None:
            try:
                next(self.gen)
            except StopIteration:
                pass
            return False
        try:
            self.gen.close()
        except Exception:
            pass
        return False

def contextmanager(fn):
    def make(*args, **kw):
        return _GenCM(fn(*args, **kw))
    return make

class suppress:
    def __init__(self, *excs):
        self.excs = excs
    def __enter__(self):
        return None
    def __exit__(self, t, v, tb):
        return t is not None and issubclass(t, self.excs)

class closing:
    def __init__(self, thing):
        self.thing = thing
    def __enter__(self):
        return self.thing
    def __exit__(self, *a):
        self.thing.close()
        return False

class nullcontext:
    def __init__(self, enter_result=None):
        self.r = enter_result
    def __enter__(self):
        return self.r
    def __exit__(self, *a):
        return False
