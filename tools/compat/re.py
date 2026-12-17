# py2me-lib: name=re version=1.0 target=py2me subset=yes requires=
# PY2ME subset of Python's "re": a small backtracking engine.
# Supported: literals . [] [^] ranges, \d \w \s \D \W \S \b \B, ^ $, groups (...) (?:...)
#   (?P<name>...), alternation |, * + ? {n,m} and lazy versions, backreferences \1,
#   lookahead (?=...) (?!...), flags IGNORECASE (I), MULTILINE (M), DOTALL (S).
# API: compile match search fullmatch findall finditer sub subn split escape.
# Not supported: lookbehind, possessive quantifiers, unicode classes, verbose mode.
I = 2
IGNORECASE = 2
M = 8
MULTILINE = 8
S = 16
DOTALL = 16

class error(Exception):
    pass

_DIGITS = '0123456789'
_WORD = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_'
_SPACE = ' \t\n\r\f\v'

def _class_escape(c):
    if c == 'd':
        return (_DIGITS, False)
    if c == 'D':
        return (_DIGITS, True)
    if c == 'w':
        return (_WORD, False)
    if c == 'W':
        return (_WORD, True)
    if c == 's':
        return (_SPACE, False)
    if c == 'S':
        return (_SPACE, True)
    return None

_ESC = {'n': '\n', 't': '\t', 'r': '\r', 'f': '\f', 'v': '\v', '0': '\0'}

# node tuples:
#  ('lit', ch) ('any',) ('set', chars, ranges, negate, classes) ('bol',) ('eol',)
#  ('wordb', want) ('group', index, node) ('ncgroup', node) ('alt', [nodes]) ('seq', [nodes])
#  ('rep', node, min, max, greedy) ('ref', n) ('look', node, positive)

class _Parser:
    def __init__(self, pat):
        self.p = pat
        self.i = 0
        self.ngroups = 0
        self.names = {}
    def more(self):
        return self.i < len(self.p)
    def peek(self):
        return self.p[self.i] if self.i < len(self.p) else ''
    def parse(self):
        node = self.alt()
        if self.more():
            raise error('unbalanced parenthesis')
        return node
    def alt(self):
        branches = [self.seq()]
        while self.peek() == '|':
            self.i += 1
            branches.append(self.seq())
        return branches[0] if len(branches) == 1 else ('alt', branches)
    def seq(self):
        items = []
        while self.more() and self.peek() != '|' and self.peek() != ')':
            items.append(self.repeat())
        return ('seq', items)
    def repeat(self):
        atom = self.atom()
        while self.more():
            c = self.peek()
            lo = None
            if c == '*':
                lo, hi = 0, -1
                self.i += 1
            elif c == '+':
                lo, hi = 1, -1
                self.i += 1
            elif c == '?':
                lo, hi = 0, 1
                self.i += 1
            elif c == '{':
                j = self.p.find('}', self.i)
                body = self.p[self.i + 1:j] if j > 0 else ''
                ok = j > 0 and len(body) > 0
                if ok:
                    parts = body.split(',')
                    if len(parts) > 2:
                        ok = False
                    for x in parts:
                        if x != '' and not x.isdigit():
                            ok = False
                if not ok:
                    break
                if len(parts) == 1:
                    lo = hi = int(parts[0])
                else:
                    lo = int(parts[0]) if parts[0] != '' else 0
                    hi = int(parts[1]) if parts[1] != '' else -1
                self.i = j + 1
            else:
                break
            greedy = True
            if self.peek() == '?':
                greedy = False
                self.i += 1
            atom = ('rep', atom, lo, hi, greedy)
        return atom
    def atom(self):
        c = self.p[self.i]
        self.i += 1
        if c == '.':
            return ('any',)
        if c == '^':
            return ('bol',)
        if c == '$':
            return ('eol',)
        if c == '[':
            return self.charset()
        if c == '(':
            return self.group()
        if c == '\\':
            return self.escape()
        if c in '*+?':
            raise error('nothing to repeat')
        return ('lit', c)
    def escape(self):
        if not self.more():
            raise error('bad escape (end of pattern)')
        c = self.p[self.i]
        self.i += 1
        ce = _class_escape(c)
        if ce is not None:
            return ('set', '', [], ce[1], [ce])
        if c == 'b':
            return ('wordb', True)
        if c == 'B':
            return ('wordb', False)
        if c == 'A':
            return ('bos',)
        if c == 'Z':
            return ('eos',)
        if c.isdigit() and c != '0':
            n = int(c)
            return ('ref', n)
        if c in _ESC:
            return ('lit', _ESC[c])
        return ('lit', c)
    def charset(self):
        negate = False
        if self.peek() == '^':
            negate = True
            self.i += 1
        chars = ''
        ranges = []
        classes = []
        first = True
        while True:
            if not self.more():
                raise error('unterminated character set')
            c = self.p[self.i]
            self.i += 1
            if c == ']' and not first:
                break
            first = False
            if c == '\\':
                e = self.p[self.i]
                self.i += 1
                ce = _class_escape(e)
                if ce is not None:
                    classes.append(ce)
                    continue
                c = _ESC.get(e, e)
            if self.peek() == '-' and self.i + 1 < len(self.p) and self.p[self.i + 1] != ']':
                self.i += 1
                hi = self.p[self.i]
                self.i += 1
                if hi == '\\':
                    hi = self.p[self.i]
                    self.i += 1
                    hi = _ESC.get(hi, hi)
                if hi < c:
                    raise error('bad character range')
                ranges.append((c, hi))
            else:
                chars += c
        return ('set', chars, ranges, negate, classes)
    def group(self):
        if self.peek() == '?':
            self.i += 1
            t = self.p[self.i]
            self.i += 1
            if t == ':':
                node = self.alt()
                self._close()
                return ('ncgroup', node)
            if t == '=' or t == '!':
                node = self.alt()
                self._close()
                return ('look', node, t == '=')
            if t == 'P':
                if self.p[self.i] == '<':
                    j = self.p.index('>', self.i)
                    name = self.p[self.i + 1:j]
                    self.i = j + 1
                    self.ngroups += 1
                    idx = self.ngroups
                    self.names[name] = idx
                    node = self.alt()
                    self._close()
                    return ('group', idx, node)
                if self.p[self.i] == '=':
                    j = self.p.index(')', self.i)
                    name = self.p[self.i + 1:j]
                    self.i = j + 1
                    return ('ref', self.names[name])
            raise error('unsupported group syntax')
        self.ngroups += 1
        idx = self.ngroups
        node = self.alt()
        self._close()
        return ('group', idx, node)
    def _close(self):
        if self.peek() != ')':
            raise error('missing )')
        self.i += 1

def _is_word(c):
    return c != '' and c in _WORD

class _Matcher:
    def __init__(self, node, ngroups, flags, text):
        self.root = node
        self.n = ngroups
        self.flags = flags
        self.s = text
        self.steps = 0
    def run(self, pos, anchored_end=False):
        caps = [None] * (2 * (self.n + 1))
        self.anchored_end = anchored_end
        r = self.m(self.root, pos, caps, self._final)
        return r
    def _final(self, pos, caps):
        if self.anchored_end and pos != len(self.s):
            return None
        out = list(caps)
        out[1] = pos
        return out
    def set_ok(self, node, ch):
        chars = node[1]
        hit = ch in chars
        if not hit and (self.flags & 2):
            hit = ch.lower() in chars.lower()
        if not hit:
            for r in node[2]:
                if r[0] <= ch <= r[1]:
                    hit = True
                    break
                if (self.flags & 2) and (r[0] <= ch.lower() <= r[1] or r[0] <= ch.upper() <= r[1]):
                    hit = True
                    break
        if not hit:
            for cl in node[4]:
                inn = ch in cl[0]
                if cl[1]:
                    inn = not inn
                if inn:
                    hit = True
                    break
        return hit != node[3]
    def m(self, node, pos, caps, k):
        t = node[0]
        s = self.s
        if t == 'seq':
            return self.mseq(node[1], 0, pos, caps, k)
        if t == 'lit':
            if pos < len(s):
                ch = s[pos]
                if ch == node[1] or ((self.flags & 2) and ch.lower() == node[1].lower()):
                    return k(pos + 1, caps)
            return None
        if t == 'any':
            if pos < len(s) and (s[pos] != '\n' or (self.flags & 16)):
                return k(pos + 1, caps)
            return None
        if t == 'set':
            if pos < len(s) and self.set_ok(node, s[pos]):
                return k(pos + 1, caps)
            return None
        if t == 'bol':
            if pos == 0 or ((self.flags & 8) and s[pos - 1] == '\n'):
                return k(pos, caps)
            return None
        if t == 'eol':
            if pos == len(s) or (pos == len(s) - 1 and s[pos] == '\n') or ((self.flags & 8) and s[pos] == '\n'):
                return k(pos, caps)
            return None
        if t == 'bos':
            return k(pos, caps) if pos == 0 else None
        if t == 'eos':
            return k(pos, caps) if pos == len(s) else None
        if t == 'wordb':
            a = _is_word(s[pos - 1]) if pos > 0 else False
            b = _is_word(s[pos]) if pos < len(s) else False
            return k(pos, caps) if ((a != b) == node[1]) else None
        if t == 'ncgroup':
            return self.m(node[1], pos, caps, k)
        if t == 'group':
            idx = node[1]
            def after(p2, c2):
                c3 = list(c2)
                c3[2 * idx] = pos
                c3[2 * idx + 1] = p2
                return k(p2, c3)
            return self.m(node[2], pos, caps, after)
        if t == 'alt':
            for b in node[1]:
                r = self.m(b, pos, caps, k)
                if r is not None:
                    return r
            return None
        if t == 'rep':
            return self.mrep(node, pos, caps, k, 0)
        if t == 'ref':
            a = caps[2 * node[1]] if 2 * node[1] + 1 < len(caps) else None
            b = caps[2 * node[1] + 1] if 2 * node[1] + 1 < len(caps) else None
            if a is None or b is None:
                return None
            sub = s[a:b]
            if s[pos:pos + len(sub)] == sub:
                return k(pos + len(sub), caps)
            return None
        if t == 'look':
            r = self.m(node[1], pos, list(caps), lambda p2, c2: c2)
            if (r is not None) == node[2]:
                return k(pos, caps)
            return None
        raise error('internal: bad node ' + str(t))
    def mseq(self, items, i, pos, caps, k):
        if i == len(items):
            return k(pos, caps)
        return self.m(items[i], pos, caps, lambda p2, c2: self.mseq(items, i + 1, p2, c2, k))
    def mrep(self, node, pos, caps, k, count):
        sub = node[1]
        lo = node[2]
        hi = node[3]
        greedy = node[4]
        self.steps += 1
        if self.steps > 200000:
            raise error('pattern too complex for PY2ME re (backtracking limit)')
        def more():
            if hi != -1 and count >= hi:
                return None
            def again(p2, c2):
                if p2 == pos and count >= lo:
                    return None
                return self.mrep(node, p2, c2, k, count + 1)
            return self.m(sub, pos, caps, again)
        if count < lo:
            return more()
        if greedy:
            r = more()
            if r is not None:
                return r
            return k(pos, caps)
        r = k(pos, caps)
        if r is not None:
            return r
        return more()

class Match:
    def __init__(self, regex, text, caps, pos0):
        self.re = regex
        self.string = text
        self._caps = caps
        self.pos = pos0
        self.lastindex = None
        for i in range(1, len(caps) // 2):
            if caps[2 * i + 1] is not None:
                self.lastindex = i
    def _idx(self, g):
        if isinstance(g, str):
            if g not in self.re.groupindex:
                raise IndexError('no such group')
            return self.re.groupindex[g]
        if g < 0 or 2 * g + 1 >= len(self._caps):
            raise IndexError('no such group')
        return g
    def group(self, *gs):
        if len(gs) == 0:
            gs = (0,)
        out = []
        for g in gs:
            i = self._idx(g)
            a = self._caps[2 * i]
            b = self._caps[2 * i + 1]
            out.append(None if a is None or b is None else self.string[a:b])
        return out[0] if len(out) == 1 else tuple(out)
    def __getitem__(self, g):
        return self.group(g)
    def groups(self, default=None):
        out = []
        for i in range(1, len(self._caps) // 2):
            v = self.group(i)
            out.append(default if v is None else v)
        return tuple(out)
    def groupdict(self, default=None):
        d = {}
        for name in self.re.groupindex:
            v = self.group(name)
            d[name] = default if v is None else v
        return d
    def start(self, g=0):
        return self._caps[2 * self._idx(g)]
    def end(self, g=0):
        return self._caps[2 * self._idx(g) + 1]
    def span(self, g=0):
        i = self._idx(g)
        return (self._caps[2 * i], self._caps[2 * i + 1])
    def expand(self, template):
        return _expand(template, self)
    def __repr__(self):
        return '<re.Match span=' + str(self.span()) + ', match=' + repr(self.group()) + '>'

def _expand(tpl, m):
    out = []
    i = 0
    while i < len(tpl):
        c = tpl[i]
        if c == '\\' and i + 1 < len(tpl):
            d = tpl[i + 1]
            if d.isdigit():
                v = m.group(int(d))
                out.append(v if v is not None else '')
                i += 2
                continue
            if d == 'g' and i + 2 < len(tpl) and tpl[i + 2] == '<':
                j = tpl.index('>', i)
                name = tpl[i + 3:j]
                v = m.group(int(name) if name.isdigit() else name)
                out.append(v if v is not None else '')
                i = j + 1
                continue
            if d in _ESC:
                out.append(_ESC[d])
                i += 2
                continue
            out.append(d)
            i += 2
            continue
        out.append(c)
        i += 1
    return ''.join(out)

class Pattern:
    def __init__(self, pattern, flags=0):
        self.pattern = pattern
        self.flags = flags
        p = _Parser(pattern)
        self._node = p.parse()
        self.groups = p.ngroups
        self.groupindex = p.names
    def _at(self, text, pos, anchored_end):
        mt = _Matcher(self._node, self.groups, self.flags, text)
        caps = mt.run(pos, anchored_end)
        if caps is None:
            return None
        caps[0] = pos
        return caps
    def match(self, text, pos=0):
        c = self._at(text, pos, False)
        return None if c is None else Match(self, text, c, pos)
    def fullmatch(self, text, pos=0):
        c = self._at(text, pos, True)
        return None if c is None else Match(self, text, c, pos)
    def search(self, text, pos=0):
        for i in range(pos, len(text) + 1):
            c = self._at(text, i, False)
            if c is not None:
                return Match(self, text, c, pos)
        return None
    def finditer(self, text):
        out = []
        pos = 0
        last_end = -1
        while pos <= len(text):
            m = None
            i = pos
            while i <= len(text):
                c = self._at(text, i, False)
                if c is not None:
                    m = Match(self, text, c, pos)
                    break
                i += 1
            if m is None:
                break
            out.append(m)
            s, e = m.span()
            pos = e if e > s else e + 1
        return iter(out)
    def findall(self, text):
        out = []
        for m in self.finditer(text):
            if self.groups == 0:
                out.append(m.group())
            elif self.groups == 1:
                out.append(m.group(1) or '')
            else:
                out.append(m.groups(''))
        return out
    def subn(self, repl, text, count=0):
        out = []
        last = 0
        n = 0
        for m in self.finditer(text):
            if count and n >= count:
                break
            s, e = m.span()
            out.append(text[last:s])
            out.append(repl(m) if callable(repl) else _expand(repl, m))
            last = e
            n += 1
        out.append(text[last:])
        return (''.join(out), n)
    def sub(self, repl, text, count=0):
        return self.subn(repl, text, count)[0]
    def split(self, text, maxsplit=0):
        out = []
        last = 0
        n = 0
        for m in self.finditer(text):
            if maxsplit and n >= maxsplit:
                break
            s, e = m.span()
            if e == s:
                continue
            out.append(text[last:s])
            for i in range(1, self.groups + 1):
                out.append(m.group(i))
            last = e
            n += 1
        out.append(text[last:])
        return out

_cache = {}

def compile(pattern, flags=0):
    if isinstance(pattern, Pattern):
        return pattern
    key = (pattern, flags)
    if key in _cache:
        return _cache[key]
    p = Pattern(pattern, flags)
    if len(_cache) > 30:
        _cache.clear()
    _cache[key] = p
    return p

def match(pattern, text, flags=0):
    return compile(pattern, flags).match(text)

def fullmatch(pattern, text, flags=0):
    return compile(pattern, flags).fullmatch(text)

def search(pattern, text, flags=0):
    return compile(pattern, flags).search(text)

def findall(pattern, text, flags=0):
    return compile(pattern, flags).findall(text)

def finditer(pattern, text, flags=0):
    return compile(pattern, flags).finditer(text)

def sub(pattern, repl, text, count=0, flags=0):
    return compile(pattern, flags).sub(repl, text, count)

def subn(pattern, repl, text, count=0, flags=0):
    return compile(pattern, flags).subn(repl, text, count)

def split(pattern, text, maxsplit=0, flags=0):
    return compile(pattern, flags).split(text, maxsplit)

def escape(text):
    out = []
    for c in text:
        out.append(c if (c in _WORD) else '\\' + c)
    return ''.join(out)
