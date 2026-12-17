# py2me-lib: name=csv version=1.0 target=py2me subset=yes requires=
# PY2ME csv: reader, writer, DictReader, DictWriter over lists of lines / any object with write().
def _parse_line(line, delim, quote):
    row = []
    cur = []
    inq = False
    i = 0
    n = len(line)
    while i < n:
        c = line[i]
        if inq:
            if c == quote:
                if i + 1 < n and line[i + 1] == quote:
                    cur.append(quote)
                    i += 1
                else:
                    inq = False
            else:
                cur.append(c)
        else:
            if c == quote:
                inq = True
            elif c == delim:
                row.append(''.join(cur))
                cur = []
            else:
                cur.append(c)
        i += 1
    row.append(''.join(cur))
    return row

def reader(lines, delimiter=',', quotechar='"'):
    if isinstance(lines, str):
        lines = lines.split('\n')
    out = []
    pending = ''
    for line in lines:
        line = line.rstrip('\r\n')
        if pending:
            line = pending + '\n' + line
            pending = ''
        if line.count(quotechar) % 2 == 1:
            pending = line
            continue
        if line == '':
            out.append([])                       # like CPython: a blank line is an empty row
            continue
        out.append(_parse_line(line, delimiter, quotechar))
    return iter(out)

class DictReader:
    def __init__(self, lines, fieldnames=None, delimiter=',', quotechar='"'):
        rows = list(reader(lines, delimiter, quotechar))
        if fieldnames is None:
            fieldnames = rows[0] if rows else []
            rows = rows[1:]
        self.fieldnames = fieldnames
        self._rows = rows
    def __iter__(self):
        out = []
        for r in self._rows:
            d = {}
            for i in range(len(self.fieldnames)):
                d[self.fieldnames[i]] = r[i] if i < len(r) else None
            out.append(d)
        return iter(out)

def _quote(v, delim, quote):
    s = '' if v is None else str(v)
    if delim in s or quote in s or '\n' in s or '\r' in s:
        return quote + s.replace(quote, quote + quote) + quote
    return s

class writer:
    def __init__(self, f, delimiter=',', quotechar='"', lineterminator='\r\n'):
        self.f = f
        self.d = delimiter
        self.q = quotechar
        self.lt = lineterminator
    def writerow(self, row):
        self.f.write(self.d.join([_quote(v, self.d, self.q) for v in row]) + self.lt)
    def writerows(self, rows):
        for r in rows:
            self.writerow(r)

class DictWriter:
    def __init__(self, f, fieldnames, delimiter=',', quotechar='"', lineterminator='\r\n'):
        self.w = writer(f, delimiter, quotechar, lineterminator)
        self.fieldnames = fieldnames
    def writeheader(self):
        self.w.writerow(self.fieldnames)
    def writerow(self, d):
        self.w.writerow([d.get(k, '') for k in self.fieldnames])
    def writerows(self, rows):
        for d in rows:
            self.writerow(d)
