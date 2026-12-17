# py2me-lib: name=fnmatch version=1.0 target=py2me subset=yes requires=
# PY2ME fnmatch: fnmatch, fnmatchcase, filter with * ? [seq] [!seq].
def _match(p, s):
    pi = 0
    si = 0
    star = -1
    mark = 0
    while si < len(s):
        if pi < len(p) and p[pi] == '*':
            star = pi
            mark = si
            pi += 1
        elif pi < len(p) and p[pi] == '?':
            pi += 1
            si += 1
        elif pi < len(p) and p[pi] == '[':
            j = p.find(']', pi + 2)
            if j < 0:
                ok = p[pi] == s[si]
                step = pi + 1
            else:
                body = p[pi + 1:j]
                neg = body[:1] in '!^' and len(body) > 0
                if neg:
                    body = body[1:]
                ok = False
                k = 0
                while k < len(body):
                    if k + 2 < len(body) and body[k + 1] == '-':
                        if body[k] <= s[si] <= body[k + 2]:
                            ok = True
                        k += 3
                    else:
                        if body[k] == s[si]:
                            ok = True
                        k += 1
                ok = ok != neg
                step = j + 1
            if ok:
                pi = step
                si += 1
            elif star >= 0:
                pi = star + 1
                mark += 1
                si = mark
            else:
                return False
        elif pi < len(p) and p[pi] == s[si]:
            pi += 1
            si += 1
        elif star >= 0:
            pi = star + 1
            mark += 1
            si = mark
        else:
            return False
    while pi < len(p) and p[pi] == '*':
        pi += 1
    return pi == len(p)

def fnmatchcase(name, pat):
    return _match(pat, name)

def fnmatch(name, pat):
    return _match(pat.lower(), name.lower())

def filter(names, pat):
    return [n for n in names if fnmatch(n, pat)]
