# PY2ME typing: names exist so desktop code imports cleanly; annotations are ignored.
class _T:
    def __getitem__(self, k):
        return self
    def __call__(self, *a, **k):
        return a[0] if a else None
Any = _T()
List = _T()
Dict = _T()
Tuple = _T()
Set = _T()
FrozenSet = _T()
Optional = _T()
Union = _T()
Callable = _T()
Iterable = _T()
Iterator = _T()
Generator = _T()
Sequence = _T()
Mapping = _T()
Type = _T()
TypeVar = _T()
NamedTuple = _T()
Literal = _T()
Final = _T()
ClassVar = _T()
NoReturn = _T()
TYPE_CHECKING = False
def cast(t, v):
    return v
def overload(f):
    return f
