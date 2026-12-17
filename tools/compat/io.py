# py2me-lib: name=io version=1.0 target=py2me subset=yes requires=
# PY2ME io: StringIO (text in memory). BytesIO keeps a list of byte values.
class StringIO:
    def __init__(self, initial=''):
        self._s = initial
        self._p = 0
        self.closed = False
    def write(self, s):
        self._s = self._s[:self._p] + s + self._s[self._p + len(s):]
        self._p += len(s)
        return len(s)
    def read(self, n=-1):
        if n is None or n < 0:
            r = self._s[self._p:]
        else:
            r = self._s[self._p:self._p + n]
        self._p += len(r)
        return r
    def readline(self):
        i = self._s.find('\n', self._p)
        end = len(self._s) if i < 0 else i + 1
        r = self._s[self._p:end]
        self._p = end
        return r
    def readlines(self):
        out = []
        while True:
            l = self.readline()
            if not l:
                break
            out.append(l)
        return out
    def __iter__(self):
        return iter(self.readlines())
    def getvalue(self):
        return self._s
    def seek(self, pos, whence=0):
        if whence == 1:
            pos += self._p
        elif whence == 2:
            pos += len(self._s)
        self._p = max(0, pos)
        return self._p
    def tell(self):
        return self._p
    def truncate(self, size=None):
        if size is None:
            size = self._p
        self._s = self._s[:size]
        return size
    def close(self):
        self.closed = True
    def __enter__(self):
        return self
    def __exit__(self, *a):
        self.close()
        return False

class BytesIO:
    def __init__(self, initial=None):
        self._b = list(initial) if initial else []
        self._p = 0
    def write(self, data):
        data = [ord(c) & 255 for c in data] if isinstance(data, str) else list(data)
        self._b[self._p:self._p + len(data)] = data
        self._p += len(data)
        return len(data)
    def read(self, n=-1):
        r = self._b[self._p:] if n is None or n < 0 else self._b[self._p:self._p + n]
        self._p += len(r)
        return r
    def getvalue(self):
        return list(self._b)
    def seek(self, pos, whence=0):
        if whence == 1:
            pos += self._p
        elif whence == 2:
            pos += len(self._b)
        self._p = max(0, pos)
        return self._p
    def tell(self):
        return self._p
    def close(self):
        pass
