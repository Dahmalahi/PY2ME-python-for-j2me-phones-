# py2me-lib: name=enum version=1.0 target=py2me subset=yes requires=
# PY2ME enum (subset): enum.make('Color', 'RED GREEN BLUE') builds an enumeration:
#   Color = enum.make('Color', 'RED GREEN BLUE')      Color.RED.name -> 'RED', Color.RED.value -> 1
#   Color.members() -> list of members, Color.lookup(2) -> the member with value 2
# enum.make(..., ints=True) makes members that compare equal to their integer value (IntEnum).
# Enum and IntEnum exist as base classes so  class Color(Enum): RED = 1  imports and works as plain constants
# (members are then ordinary values, without .name / .value). dataclasses are not available.
class Enum:
    pass

class IntEnum(Enum):
    pass

class _Member:
    def __init__(self, cls, name, value):
        self.name = name
        self.value = value
        self._cls = cls
    def __repr__(self):
        return '<' + self._cls._name + '.' + self.name + ': ' + repr(self.value) + '>'
    def __str__(self):
        return self._cls._name + '.' + self.name
    def __eq__(self, o):
        if isinstance(o, _Member):
            return self._cls is o._cls and self.value == o.value
        return self._cls._ints and self.value == o
    def __lt__(self, o):
        return self.value < (o.value if isinstance(o, _Member) else o)
    def __int__(self):
        return int(self.value)
    def __hash__(self):
        return hash(self.value)

def make(clsname, names, start=1, ints=False):
    pairs = []
    if isinstance(names, dict):
        for k in names:
            pairs.append((k, names[k]))
    else:
        if isinstance(names, str):
            names = names.replace(',', ' ').split()
        n = start
        for item in names:
            if isinstance(item, tuple):
                pairs.append((item[0], item[1]))
            else:
                pairs.append((item, n))
                n += 1
    class _E:
        pass
    _E._name = clsname
    _E._ints = ints
    _E._list = []
    for p in pairs:
        m = _Member(_E, p[0], p[1])
        setattr(_E, p[0], m)
        _E._list.append(m)
    def members():
        return list(_E._list)
    def lookup(v):
        for m in _E._list:
            if m.value == v:
                return m
        raise ValueError(str(v) + ' is not a valid ' + clsname)
    _E.members = members
    _E.lookup = lookup
    return _E

class _Auto:
    pass

def auto():
    return _Auto()
