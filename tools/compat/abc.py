# PY2ME abc: ABC base and abstractmethod marker (not enforced)
class ABC:
    pass
ABCMeta = ABC
def abstractmethod(f):
    return f
