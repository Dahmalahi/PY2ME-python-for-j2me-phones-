# PY2ME copy
def copy(x):
    if isinstance(x, list):
        return list(x)
    if isinstance(x, dict):
        return dict(x)
    if isinstance(x, set):
        return set(x)
    return x

def deepcopy(x, memo=None):
    if isinstance(x, list):
        return [deepcopy(i) for i in x]
    if isinstance(x, tuple):
        return tuple([deepcopy(i) for i in x])
    if isinstance(x, dict):
        return {k: deepcopy(x[k]) for k in x}
    if isinstance(x, set):
        return set([deepcopy(i) for i in x])
    return x
