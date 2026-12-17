# py2me-lib: name=calendar version=1.0 target=py2me subset=yes requires=
# PY2ME calendar: isleap, monthrange, weekday, month_name, day_name, month (text calendar), monthcalendar.
month_name = ['', 'January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December']
day_name = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']
month_abbr = [m[:3] for m in month_name]
day_abbr = [d[:3] for d in day_name]

def isleap(y):
    return y % 4 == 0 and (y % 100 != 0 or y % 400 == 0)

def leapdays(y1, y2):
    return len([y for y in range(y1, y2) if isleap(y)])

def weekday(y, m, d):
    # 0 = Monday (Zeller-style, valid for the Gregorian calendar)
    t = [0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4]
    if m < 3:
        y -= 1
    return (y + y // 4 - y // 100 + y // 400 + t[m - 1] + d + 6) % 7

def monthrange(y, m):
    if m < 1 or m > 12:
        raise ValueError('bad month number ' + str(m))
    n = 29 if (m == 2 and isleap(y)) else [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31][m - 1]
    return (weekday(y, m, 1), n)

def monthcalendar(y, m):
    first, n = monthrange(y, m)
    weeks = []
    week = [0] * first
    for d in range(1, n + 1):
        week.append(d)
        if len(week) == 7:
            weeks.append(week)
            week = []
    if week:
        weeks.append(week + [0] * (7 - len(week)))
    return weeks

def month(y, m):
    head = (month_name[m] + ' ' + str(y)).center(20).rstrip()
    lines = [head, 'Mo Tu We Th Fr Sa Su']
    for w in monthcalendar(y, m):
        lines.append(' '.join([('%2d' % d) if d else '  ' for d in w]).rstrip())
    return '\n'.join(lines) + '\n'
