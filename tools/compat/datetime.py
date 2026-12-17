# py2me-lib: name=datetime version=1.0 target=py2me subset=yes requires=
# PY2ME subset of "datetime": date, time-less arithmetic, datetime, timedelta.
# now() uses the phone clock as UTC; set datetime.utc_offset_hours (e.g. 1 or -5) for local time.
# strftime supports %Y %m %d %H %M %S %y %B %b %A %a %j %%.
utc_offset_hours = 0

_MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December']
_DAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']

def _leap(y):
    return y % 4 == 0 and (y % 100 != 0 or y % 400 == 0)

def _dim(y, m):
    if m == 2:
        return 29 if _leap(y) else 28
    return 30 if m in (4, 6, 9, 11) else 31

def _to_ordinal(y, m, d):
    yy = y - 1
    n = yy * 365 + yy // 4 - yy // 100 + yy // 400
    for i in range(1, m):
        n += _dim(y, i)
    return n + d

def _from_ordinal(n):
    y = 1
    while True:
        ylen = 366 if _leap(y) else 365
        if n <= ylen:
            break
        n -= ylen
        y += 1
    m = 1
    while n > _dim(y, m):
        n -= _dim(y, m)
        m += 1
    return (y, m, n)

class timedelta:
    def __init__(self, days=0, seconds=0, minutes=0, hours=0, weeks=0):
        total = ((weeks * 7 + days) * 86400) + hours * 3600 + minutes * 60 + seconds
        self.days = total // 86400
        self.seconds = total - self.days * 86400
    def total_seconds(self):
        return self.days * 86400 + self.seconds
    def __add__(self, o):
        return timedelta(seconds=self.total_seconds() + o.total_seconds())
    def __sub__(self, o):
        return timedelta(seconds=self.total_seconds() - o.total_seconds())
    def __neg__(self):
        return timedelta(seconds=-self.total_seconds())
    def __mul__(self, k):
        return timedelta(seconds=self.total_seconds() * k)
    def __eq__(self, o):
        return self.total_seconds() == o.total_seconds()
    def __lt__(self, o):
        return self.total_seconds() < o.total_seconds()
    def __repr__(self):
        return 'timedelta(days=' + str(self.days) + ', seconds=' + str(self.seconds) + ')'
    def __str__(self):
        s = self.seconds
        t = str(s // 3600) + ':' + ('0' + str(s % 3600 // 60))[-2:] + ':' + ('0' + str(s % 60))[-2:]
        return t if self.days == 0 else str(self.days) + ' days, ' + t

class date:
    def __init__(self, year, month, day):
        if not (1 <= month <= 12) or not (1 <= day <= _dim(year, month)):
            raise ValueError('day is out of range for month')
        self.year = year
        self.month = month
        self.day = day
    def toordinal(self):
        return _to_ordinal(self.year, self.month, self.day)
    def weekday(self):
        return (self.toordinal() + 6) % 7
    def isoweekday(self):
        return self.weekday() + 1
    def isoformat(self):
        return str(self.year) + '-' + ('0' + str(self.month))[-2:] + '-' + ('0' + str(self.day))[-2:]
    def strftime(self, fmt):
        return _strftime(self, fmt)
    def __str__(self):
        return self.isoformat()
    def __repr__(self):
        return 'date(' + str(self.year) + ', ' + str(self.month) + ', ' + str(self.day) + ')'
    def __eq__(self, o):
        return self.toordinal() == o.toordinal()
    def __lt__(self, o):
        return self.toordinal() < o.toordinal()
    def __add__(self, td):
        y, m, d = _from_ordinal(self.toordinal() + td.days)
        return date(y, m, d)
    def __sub__(self, o):
        if isinstance(o, timedelta):
            return self + (-o)
        return timedelta(days=self.toordinal() - o.toordinal())

class datetime(date):
    def __init__(self, year, month, day, hour=0, minute=0, second=0):
        date.__init__(self, year, month, day)
        self.hour = hour
        self.minute = minute
        self.second = second
    def _secs(self):
        return self.toordinal() * 86400 + self.hour * 3600 + self.minute * 60 + self.second
    def date(self):
        return date(self.year, self.month, self.day)
    def isoformat(self, sep='T'):
        return date.isoformat(self) + sep + ('0' + str(self.hour))[-2:] + ':' + ('0' + str(self.minute))[-2:] + ':' + ('0' + str(self.second))[-2:]
    def __str__(self):
        return self.isoformat(' ')
    def __repr__(self):
        return 'datetime(' + ', '.join([str(x) for x in (self.year, self.month, self.day, self.hour, self.minute, self.second)]) + ')'
    def __eq__(self, o):
        return self._secs() == o._secs()
    def __lt__(self, o):
        return self._secs() < o._secs()
    def __add__(self, td):
        return _from_secs(self._secs() + td.total_seconds())
    def __sub__(self, o):
        if isinstance(o, timedelta):
            return self + (-o)
        return timedelta(seconds=self._secs() - o._secs())
    def timestamp(self):
        return self._secs() - 719163 * 86400
    def now():
        import time
        return datetime.fromtimestamp(time.time() + utc_offset_hours * 3600)
    def utcnow():
        import time
        return datetime.fromtimestamp(time.time())
    def today():
        return datetime.now()
    def fromtimestamp(ts):
        return _from_secs(int(ts) + 719163 * 86400)

def _from_secs(total):
    total = int(total)
    days = total // 86400
    rest = total - days * 86400
    y, m, d = _from_ordinal(days)
    return datetime(y, m, d, rest // 3600, rest % 3600 // 60, rest % 60)

def _strftime(dt, fmt):
    out = []
    i = 0
    while i < len(fmt):
        c = fmt[i]
        if c == '%' and i + 1 < len(fmt):
            k = fmt[i + 1]
            i += 2
            h = getattr(dt, 'hour', 0)
            mi = getattr(dt, 'minute', 0)
            se = getattr(dt, 'second', 0)
            if k == 'Y':
                out.append(str(dt.year))
            elif k == 'y':
                out.append(('0' + str(dt.year))[-2:])
            elif k == 'm':
                out.append(('0' + str(dt.month))[-2:])
            elif k == 'd':
                out.append(('0' + str(dt.day))[-2:])
            elif k == 'H':
                out.append(('0' + str(h))[-2:])
            elif k == 'M':
                out.append(('0' + str(mi))[-2:])
            elif k == 'S':
                out.append(('0' + str(se))[-2:])
            elif k == 'B':
                out.append(_MONTHS[dt.month - 1])
            elif k == 'b':
                out.append(_MONTHS[dt.month - 1][:3])
            elif k == 'A':
                out.append(_DAYS[dt.weekday()])
            elif k == 'a':
                out.append(_DAYS[dt.weekday()][:3])
            elif k == 'j':
                out.append(('00' + str(dt.toordinal() - _to_ordinal(dt.year, 1, 1) + 1))[-3:])
            elif k == '%':
                out.append('%')
            else:
                out.append('%' + k)
            continue
        out.append(c)
        i += 1
    return ''.join(out)
