/** Python-source modules shipped inside the app (generated text). Compiled on first import. */
final class PyLibs {
    private PyLibs() { }

    /** Mini pygame (display, draw, sprites, image from storage, mixer on JSR-135). */
    static final String PYGAME =
        "# PY2ME mini-pygame: a small subset of pygame drawn through the gfx_* canvas.\n" +
        "# Not the real pygame: no per-pixel access, images are not scaled/rotated.\n" +
        "# Images and sounds load from the storage folder / any SD path (or the JAR); see mixer below.\n" +
        "import time as _t\n" +
        "import math as _m\n" +
        "\n" +
        "QUIT = 256\n" +
        "KEYDOWN = 768\n" +
        "KEYUP = 769\n" +
        "MOUSEMOTION = 1024\n" +
        "MOUSEBUTTONDOWN = 1025\n" +
        "MOUSEBUTTONUP = 1026\n" +
        "USEREVENT = 8192\n" +
        "NOEVENT = 0\n" +
        "K_UP = 1\n" +
        "K_LEFT = 2\n" +
        "K_RIGHT = 5\n" +
        "K_DOWN = 6\n" +
        "K_SPACE = 8\n" +
        "K_RETURN = 8\n" +
        "K_ESCAPE = 27\n" +
        "K_BACKSPACE = 127\n" +
        "K_TAB = 9\n" +
        "FULLSCREEN = 1\n" +
        "RESIZABLE = 2\n" +
        "SCALED = 4\n" +
        "NOFRAME = 32\n" +
        "DOUBLEBUF = 1073741824\n" +
        "SRCALPHA = 65536\n" +
        "BUTTON_LEFT = 1\n" +
        "K_0 = 48\n" +
        "K_1 = 49\n" +
        "K_2 = 50\n" +
        "K_3 = 51\n" +
        "K_4 = 52\n" +
        "K_5 = 53\n" +
        "K_6 = 54\n" +
        "K_7 = 55\n" +
        "K_8 = 56\n" +
        "K_9 = 57\n" +
        "K_a = 97\n" +
        "K_b = 98\n" +
        "K_c = 99\n" +
        "K_d = 100\n" +
        "K_e = 101\n" +
        "K_f = 102\n" +
        "K_g = 103\n" +
        "K_h = 104\n" +
        "K_i = 105\n" +
        "K_j = 106\n" +
        "K_k = 107\n" +
        "K_l = 108\n" +
        "K_m = 109\n" +
        "K_n = 110\n" +
        "K_o = 111\n" +
        "K_p = 112\n" +
        "K_q = 113\n" +
        "K_r = 114\n" +
        "K_s = 115\n" +
        "K_t = 116\n" +
        "K_u = 117\n" +
        "K_v = 118\n" +
        "K_w = 119\n" +
        "K_x = 120\n" +
        "K_y = 121\n" +
        "K_z = 122\n" +
        "\n" +
        "_CONSTS = {'QUIT': QUIT, 'KEYDOWN': KEYDOWN, 'KEYUP': KEYUP, 'MOUSEMOTION': MOUSEMOTION, 'MOUSEBUTTONDOWN': MOUSEBUTTONDOWN, 'MOUSEBUTTONUP': MOUSEBUTTONUP, 'USEREVENT': USEREVENT, 'NOEVENT': NOEVENT, 'K_UP': K_UP, 'K_LEFT': K_LEFT, 'K_RIGHT': K_RIGHT, 'K_DOWN': K_DOWN, 'K_SPACE': K_SPACE, 'K_RETURN': K_RETURN, 'K_ESCAPE': K_ESCAPE, 'K_BACKSPACE': K_BACKSPACE, 'K_TAB': K_TAB, 'FULLSCREEN': FULLSCREEN, 'RESIZABLE': RESIZABLE, 'SCALED': SCALED, 'NOFRAME': NOFRAME, 'DOUBLEBUF': DOUBLEBUF, 'SRCALPHA': SRCALPHA, 'BUTTON_LEFT': BUTTON_LEFT, 'K_0': K_0, 'K_1': K_1, 'K_2': K_2, 'K_3': K_3, 'K_4': K_4, 'K_5': K_5, 'K_6': K_6, 'K_7': K_7, 'K_8': K_8, 'K_9': K_9, 'K_a': K_a, 'K_b': K_b, 'K_c': K_c, 'K_d': K_d, 'K_e': K_e, 'K_f': K_f, 'K_g': K_g, 'K_h': K_h, 'K_i': K_i, 'K_j': K_j, 'K_k': K_k, 'K_l': K_l, 'K_m': K_m, 'K_n': K_n, 'K_o': K_o, 'K_p': K_p, 'K_q': K_q, 'K_r': K_r, 'K_s': K_s, 'K_t': K_t, 'K_u': K_u, 'K_v': K_v, 'K_w': K_w, 'K_x': K_x, 'K_y': K_y, 'K_z': K_z}\n" +
        "_KEYS = [K_UP, K_DOWN, K_LEFT, K_RIGHT, K_SPACE, K_0, K_1, K_2, K_3, K_4, K_5, K_6, K_7, K_8, K_9]\n" +
        "\n" +
        "class error(Exception):\n" +
        "    pass\n" +
        "\n" +
        "class _NS:\n" +
        "    pass\n" +
        "\n" +
        "def _ns(**kw):\n" +
        "    n = _NS()\n" +
        "    for k in kw:\n" +
        "        setattr(n, k, kw[k])\n" +
        "    return n\n" +
        "\n" +
        "def _noop(*a, **k):\n" +
        "    return None\n" +
        "\n" +
        "_st = {'screen': None, 'start': _t.time()}\n" +
        "_queue = []\n" +
        "_prev = {}\n" +
        "_mouse = {'down': False, 'pos': (0, 0)}\n" +
        "\n" +
        "def _r(v):\n" +
        "    return int(v + 0.5)\n" +
        "\n" +
        "# ---------------------------------------------------------------- colours\n" +
        "\n" +
        "_NAMES = {'white': 0xFFFFFF, 'black': 0, 'red': 0xFF0000, 'green': 0x00FF00, 'blue': 0x0000FF,\n" +
        "          'yellow': 0xFFFF00, 'cyan': 0x00FFFF, 'magenta': 0xFF00FF, 'gray': 0x808080,\n" +
        "          'grey': 0x808080, 'orange': 0xFFA500, 'pink': 0xFFC0CB, 'purple': 0x800080,\n" +
        "          'brown': 0xA52A2A}\n" +
        "\n" +
        "def _col(c):\n" +
        "    if isinstance(c, int):\n" +
        "        return c\n" +
        "    if isinstance(c, str):\n" +
        "        return _NAMES.get(c.lower(), 0)\n" +
        "    return ((int(c[0]) & 255) << 16) | ((int(c[1]) & 255) << 8) | (int(c[2]) & 255)\n" +
        "\n" +
        "def Color(*a):\n" +
        "    if len(a) == 1:\n" +
        "        v = _col(a[0])\n" +
        "        return ((v >> 16) & 255, (v >> 8) & 255, v & 255)\n" +
        "    return (a[0], a[1], a[2])\n" +
        "\n" +
        "# ---------------------------------------------------------------- Rect\n" +
        "\n" +
        "def _xy(a):\n" +
        "    if len(a) == 1:\n" +
        "        return a[0][0], a[0][1]\n" +
        "    return a[0], a[1]\n" +
        "\n" +
        "def _rect(o):\n" +
        "    if isinstance(o, Rect):\n" +
        "        return o\n" +
        "    return Rect(o)\n" +
        "\n" +
        "class Rect:\n" +
        "    def __init__(self, *a):\n" +
        "        if len(a) == 1:\n" +
        "            r = a[0]\n" +
        "            x = r[0]\n" +
        "            y = r[1]\n" +
        "            w = r[2]\n" +
        "            h = r[3]\n" +
        "        elif len(a) == 2:\n" +
        "            x = a[0][0]\n" +
        "            y = a[0][1]\n" +
        "            w = a[1][0]\n" +
        "            h = a[1][1]\n" +
        "        else:\n" +
        "            x = a[0]\n" +
        "            y = a[1]\n" +
        "            w = a[2]\n" +
        "            h = a[3]\n" +
        "        object.__setattr__(self, 'x', x)\n" +
        "        object.__setattr__(self, 'y', y)\n" +
        "        object.__setattr__(self, 'w', w)\n" +
        "        object.__setattr__(self, 'h', h)\n" +
        "\n" +
        "    def __getattr__(self, n):\n" +
        "        if n == 'x' or n == 'y' or n == 'w' or n == 'h':\n" +
        "            raise AttributeError(n)\n" +
        "        x = self.x\n" +
        "        y = self.y\n" +
        "        w = self.w\n" +
        "        h = self.h\n" +
        "        if n == 'left': return x\n" +
        "        if n == 'top': return y\n" +
        "        if n == 'width': return w\n" +
        "        if n == 'height': return h\n" +
        "        if n == 'right': return x + w\n" +
        "        if n == 'bottom': return y + h\n" +
        "        if n == 'centerx': return x + w // 2\n" +
        "        if n == 'centery': return y + h // 2\n" +
        "        if n == 'center': return (x + w // 2, y + h // 2)\n" +
        "        if n == 'size': return (w, h)\n" +
        "        if n == 'topleft': return (x, y)\n" +
        "        if n == 'topright': return (x + w, y)\n" +
        "        if n == 'bottomleft': return (x, y + h)\n" +
        "        if n == 'bottomright': return (x + w, y + h)\n" +
        "        if n == 'midtop': return (x + w // 2, y)\n" +
        "        if n == 'midbottom': return (x + w // 2, y + h)\n" +
        "        if n == 'midleft': return (x, y + h // 2)\n" +
        "        if n == 'midright': return (x + w, y + h // 2)\n" +
        "        raise AttributeError(\"'Rect' object has no attribute '\" + n + \"'\")\n" +
        "\n" +
        "    def __setattr__(self, n, v):\n" +
        "        s = object.__setattr__\n" +
        "        w = self.w\n" +
        "        h = self.h\n" +
        "        if n == 'x' or n == 'left': s(self, 'x', v)\n" +
        "        elif n == 'y' or n == 'top': s(self, 'y', v)\n" +
        "        elif n == 'w' or n == 'width': s(self, 'w', v)\n" +
        "        elif n == 'h' or n == 'height': s(self, 'h', v)\n" +
        "        elif n == 'right': s(self, 'x', v - w)\n" +
        "        elif n == 'bottom': s(self, 'y', v - h)\n" +
        "        elif n == 'centerx': s(self, 'x', v - w // 2)\n" +
        "        elif n == 'centery': s(self, 'y', v - h // 2)\n" +
        "        elif n == 'center': s(self, 'x', v[0] - w // 2); s(self, 'y', v[1] - h // 2)\n" +
        "        elif n == 'size': s(self, 'w', v[0]); s(self, 'h', v[1])\n" +
        "        elif n == 'topleft': s(self, 'x', v[0]); s(self, 'y', v[1])\n" +
        "        elif n == 'topright': s(self, 'x', v[0] - w); s(self, 'y', v[1])\n" +
        "        elif n == 'bottomleft': s(self, 'x', v[0]); s(self, 'y', v[1] - h)\n" +
        "        elif n == 'bottomright': s(self, 'x', v[0] - w); s(self, 'y', v[1] - h)\n" +
        "        elif n == 'midtop': s(self, 'x', v[0] - w // 2); s(self, 'y', v[1])\n" +
        "        elif n == 'midbottom': s(self, 'x', v[0] - w // 2); s(self, 'y', v[1] - h)\n" +
        "        elif n == 'midleft': s(self, 'x', v[0]); s(self, 'y', v[1] - h // 2)\n" +
        "        elif n == 'midright': s(self, 'x', v[0] - w); s(self, 'y', v[1] - h // 2)\n" +
        "        else: s(self, n, v)\n" +
        "\n" +
        "    def __getitem__(self, i):\n" +
        "        return (self.x, self.y, self.w, self.h)[i]\n" +
        "\n" +
        "    def __len__(self):\n" +
        "        return 4\n" +
        "\n" +
        "    def __iter__(self):\n" +
        "        return iter([self.x, self.y, self.w, self.h])\n" +
        "\n" +
        "    def __eq__(self, o):\n" +
        "        try:\n" +
        "            return self.x == o[0] and self.y == o[1] and self.w == o[2] and self.h == o[3]\n" +
        "        except Exception:\n" +
        "            return False\n" +
        "\n" +
        "    def __repr__(self):\n" +
        "        return '<rect(' + str(self.x) + ', ' + str(self.y) + ', ' + str(self.w) + ', ' + str(self.h) + ')>'\n" +
        "\n" +
        "    def copy(self):\n" +
        "        return Rect(self.x, self.y, self.w, self.h)\n" +
        "\n" +
        "    def move(self, *a):\n" +
        "        dx, dy = _xy(a)\n" +
        "        return Rect(self.x + dx, self.y + dy, self.w, self.h)\n" +
        "\n" +
        "    def move_ip(self, *a):\n" +
        "        dx, dy = _xy(a)\n" +
        "        self.x += dx\n" +
        "        self.y += dy\n" +
        "\n" +
        "    def inflate(self, dw, dh):\n" +
        "        return Rect(self.x - dw // 2, self.y - dh // 2, self.w + dw, self.h + dh)\n" +
        "\n" +
        "    def inflate_ip(self, dw, dh):\n" +
        "        self.x -= dw // 2\n" +
        "        self.y -= dh // 2\n" +
        "        self.w += dw\n" +
        "        self.h += dh\n" +
        "\n" +
        "    def collidepoint(self, *a):\n" +
        "        px, py = _xy(a)\n" +
        "        return self.x <= px < self.x + self.w and self.y <= py < self.y + self.h\n" +
        "\n" +
        "    def colliderect(self, o):\n" +
        "        o = _rect(o)\n" +
        "        return self.x < o.x + o.w and o.x < self.x + self.w and self.y < o.y + o.h and o.y < self.y + self.h\n" +
        "\n" +
        "    def collidelist(self, lst):\n" +
        "        for i in range(len(lst)):\n" +
        "            if self.colliderect(lst[i]):\n" +
        "                return i\n" +
        "        return -1\n" +
        "\n" +
        "    def collidelistall(self, lst):\n" +
        "        return [i for i in range(len(lst)) if self.colliderect(lst[i])]\n" +
        "\n" +
        "    def contains(self, o):\n" +
        "        o = _rect(o)\n" +
        "        return self.x <= o.x and self.y <= o.y and o.x + o.w <= self.x + self.w and o.y + o.h <= self.y + self.h\n" +
        "\n" +
        "    def union(self, o):\n" +
        "        o = _rect(o)\n" +
        "        x = min(self.x, o.x)\n" +
        "        y = min(self.y, o.y)\n" +
        "        return Rect(x, y, max(self.x + self.w, o.x + o.w) - x, max(self.y + self.h, o.y + o.h) - y)\n" +
        "\n" +
        "    def clip(self, o):\n" +
        "        o = _rect(o)\n" +
        "        x = max(self.x, o.x)\n" +
        "        y = max(self.y, o.y)\n" +
        "        x2 = min(self.x + self.w, o.x + o.w)\n" +
        "        y2 = min(self.y + self.h, o.y + o.h)\n" +
        "        if x2 <= x or y2 <= y:\n" +
        "            return Rect(self.x, self.y, 0, 0)\n" +
        "        return Rect(x, y, x2 - x, y2 - y)\n" +
        "\n" +
        "    def clamp(self, o):\n" +
        "        o = _rect(o)\n" +
        "        r = self.copy()\n" +
        "        if r.w >= o.w:\n" +
        "            x = o.x + o.w // 2 - r.w // 2\n" +
        "        else:\n" +
        "            x = max(o.x, min(r.x, o.x + o.w - r.w))\n" +
        "        if r.h >= o.h:\n" +
        "            y = o.y + o.h // 2 - r.h // 2\n" +
        "        else:\n" +
        "            y = max(o.y, min(r.y, o.y + o.h - r.h))\n" +
        "        r.x = x\n" +
        "        r.y = y\n" +
        "        return r\n" +
        "\n" +
        "    def clamp_ip(self, o):\n" +
        "        r = self.clamp(o)\n" +
        "        self.x = r.x\n" +
        "        self.y = r.y\n" +
        "\n" +
        "# ---------------------------------------------------------------- drawing core\n" +
        "\n" +
        "def _shift(op, x, y):\n" +
        "    k = op[0]\n" +
        "    if k == 'r': return ('r', op[1], op[2] + x, op[3] + y, op[4], op[5], op[6])\n" +
        "    if k == 'c': return ('c', op[1], op[2] + x, op[3] + y, op[4], op[5])\n" +
        "    if k == 'l': return ('l', op[1], op[2] + x, op[3] + y, op[4] + x, op[5] + y)\n" +
        "    if k == 't': return ('t', op[1], op[2], op[3] + x, op[4] + y)\n" +
        "    if k == 'i': return ('i', op[1], op[2] + x, op[3] + y)\n" +
        "    return ('p', op[1], [(p[0] + x, p[1] + y) for p in op[2]], op[3])\n" +
        "\n" +
        "def _scale_op(op, fx, fy):\n" +
        "    k = op[0]\n" +
        "    if k == 'r': return ('r', op[1], op[2] * fx, op[3] * fy, op[4] * fx, op[5] * fy, op[6])\n" +
        "    if k == 'c': return ('c', op[1], op[2] * fx, op[3] * fy, op[4] * min(fx, fy), op[5])\n" +
        "    if k == 'l': return ('l', op[1], op[2] * fx, op[3] * fy, op[4] * fx, op[5] * fy)\n" +
        "    if k == 't': return ('t', op[1], op[2], op[3] * fx, op[4] * fy)\n" +
        "    if k == 'i': return ('i', op[1], op[2] * fx, op[3] * fy)\n" +
        "    return ('p', op[1], [(p[0] * fx, p[1] * fy) for p in op[2]], op[3])\n" +
        "\n" +
        "def _poly_fill(pts, sx, sy):\n" +
        "    n = len(pts)\n" +
        "    ys = [p[1] * sy for p in pts]\n" +
        "    y = int(min(ys))\n" +
        "    bot = int(max(ys))\n" +
        "    while y <= bot:\n" +
        "        xs = []\n" +
        "        for i in range(n):\n" +
        "            x1 = pts[i][0] * sx\n" +
        "            y1 = pts[i][1] * sy\n" +
        "            x2 = pts[(i + 1) % n][0] * sx\n" +
        "            y2 = pts[(i + 1) % n][1] * sy\n" +
        "            if (y1 <= y < y2) or (y2 <= y < y1):\n" +
        "                xs.append(x1 + (y - y1) * (x2 - x1) / (y2 - y1))\n" +
        "        xs.sort()\n" +
        "        j = 0\n" +
        "        while j + 1 < len(xs):\n" +
        "            a = _r(xs[j])\n" +
        "            b = _r(xs[j + 1])\n" +
        "            gfx_rect(a, y, max(1, b - a), 1, True)\n" +
        "            j += 2\n" +
        "        y += 1\n" +
        "\n" +
        "def _run(op, sx, sy):\n" +
        "    k = op[0]\n" +
        "    if k == 'r':\n" +
        "        gfx_color(op[1])\n" +
        "        x = _r(op[2] * sx)\n" +
        "        y = _r(op[3] * sy)\n" +
        "        w = max(1, _r(op[4] * sx))\n" +
        "        h = max(1, _r(op[5] * sy))\n" +
        "        if op[6] == 0:\n" +
        "            gfx_rect(x, y, w, h, True)\n" +
        "        else:\n" +
        "            t = 0\n" +
        "            while t < op[6] and t * 2 < min(w, h):\n" +
        "                gfx_rect(x + t, y + t, w - 1 - 2 * t, h - 1 - 2 * t, False)\n" +
        "                t += 1\n" +
        "    elif k == 'c':\n" +
        "        gfx_color(op[1])\n" +
        "        cx = _r(op[2] * sx)\n" +
        "        cy = _r(op[3] * sy)\n" +
        "        r = max(1, _r(op[4] * min(sx, sy)))\n" +
        "        if op[5] == 0:\n" +
        "            gfx_circle(cx, cy, r, True)\n" +
        "        else:\n" +
        "            t = 0\n" +
        "            while t < op[5] and r - t > 0:\n" +
        "                gfx_circle(cx, cy, r - t, False)\n" +
        "                t += 1\n" +
        "    elif k == 'l':\n" +
        "        gfx_color(op[1])\n" +
        "        gfx_line(_r(op[2] * sx), _r(op[3] * sy), _r(op[4] * sx), _r(op[5] * sy))\n" +
        "    elif k == 't':\n" +
        "        gfx_color(op[1])\n" +
        "        gfx_text(op[2], _r(op[3] * sx), _r(op[4] * sy))\n" +
        "    elif k == 'i':\n" +
        "        gfx_draw_image(op[1], _r(op[2] * sx), _r(op[3] * sy))\n" +
        "    elif k == 'p':\n" +
        "        pts = op[2]\n" +
        "        if len(pts) < 2:\n" +
        "            return\n" +
        "        gfx_color(op[1])\n" +
        "        if op[3] == 0 and len(pts) > 2:\n" +
        "            _poly_fill(pts, sx, sy)\n" +
        "        else:\n" +
        "            for i in range(len(pts)):\n" +
        "                a = pts[i]\n" +
        "                b = pts[(i + 1) % len(pts)]\n" +
        "                gfx_line(_r(a[0] * sx), _r(a[1] * sy), _r(b[0] * sx), _r(b[1] * sy))\n" +
        "\n" +
        "class Surface:\n" +
        "    def __init__(self, size=(0, 0), flags=0, depth=0):\n" +
        "        self._w = size[0]\n" +
        "        self._h = size[1]\n" +
        "        self._screen = False\n" +
        "        self._ops = []\n" +
        "        self._sx = 1.0\n" +
        "        self._sy = 1.0\n" +
        "\n" +
        "    def _emit(self, op):\n" +
        "        if self._screen:\n" +
        "            _run(op, self._sx, self._sy)\n" +
        "        else:\n" +
        "            self._ops.append(op)\n" +
        "\n" +
        "    def get_width(self):\n" +
        "        return self._w\n" +
        "\n" +
        "    def get_height(self):\n" +
        "        return self._h\n" +
        "\n" +
        "    def get_size(self):\n" +
        "        return (self._w, self._h)\n" +
        "\n" +
        "    def get_rect(self, **kw):\n" +
        "        r = Rect(0, 0, self._w, self._h)\n" +
        "        for k in kw:\n" +
        "            setattr(r, k, kw[k])\n" +
        "        return r\n" +
        "\n" +
        "    def fill(self, color, rect=None, special_flags=0):\n" +
        "        c = _col(color)\n" +
        "        if rect is None:\n" +
        "            if self._screen:\n" +
        "                gfx_clear(c)\n" +
        "            else:\n" +
        "                self._ops = [('r', c, 0, 0, self._w, self._h, 0)]\n" +
        "        else:\n" +
        "            r = _rect(rect)\n" +
        "            self._emit(('r', c, r.x, r.y, r.w, r.h, 0))\n" +
        "\n" +
        "    def blit(self, src, dest=(0, 0), area=None, special_flags=0):\n" +
        "        if isinstance(dest, Rect):\n" +
        "            x = dest.x\n" +
        "            y = dest.y\n" +
        "        else:\n" +
        "            x = dest[0]\n" +
        "            y = dest[1]\n" +
        "        for op in src._ops:\n" +
        "            self._emit(_shift(op, x, y))\n" +
        "        return Rect(x, y, src._w, src._h)\n" +
        "\n" +
        "    def copy(self):\n" +
        "        s = Surface((self._w, self._h))\n" +
        "        s._ops = self._ops[:]\n" +
        "        return s\n" +
        "\n" +
        "    def convert(self):\n" +
        "        return self\n" +
        "\n" +
        "    def convert_alpha(self):\n" +
        "        return self\n" +
        "\n" +
        "    def set_colorkey(self, *a):\n" +
        "        return None\n" +
        "\n" +
        "    def set_alpha(self, *a):\n" +
        "        return None\n" +
        "\n" +
        "# ---------------------------------------------------------------- display\n" +
        "\n" +
        "def _set_mode(size=(0, 0), flags=0, depth=0, display=0, vsync=0):\n" +
        "    pw = gfx_width()\n" +
        "    ph = gfx_height()\n" +
        "    w = size[0] if size[0] > 0 else pw\n" +
        "    h = size[1] if size[1] > 0 else ph\n" +
        "    s = Surface((w, h))\n" +
        "    s._screen = True\n" +
        "    s._sx = pw / w\n" +
        "    s._sy = ph / h\n" +
        "    _st['screen'] = s\n" +
        "    return s\n" +
        "\n" +
        "def _flip(*a):\n" +
        "    gfx_repaint()\n" +
        "\n" +
        "def _get_surface():\n" +
        "    return _st['screen']\n" +
        "\n" +
        "display = _ns(set_mode=_set_mode, flip=_flip, update=_flip, get_surface=_get_surface,\n" +
        "              set_caption=_noop, set_icon=_noop, init=_noop, quit=_noop,\n" +
        "              get_init=lambda: True, toggle_fullscreen=_noop)\n" +
        "\n" +
        "# ---------------------------------------------------------------- draw\n" +
        "\n" +
        "def _draw_rect(surf, color, rect, width=0, border_radius=0):\n" +
        "    r = _rect(rect)\n" +
        "    surf._emit(('r', _col(color), r.x, r.y, r.w, r.h, width))\n" +
        "    return r\n" +
        "\n" +
        "def _draw_circle(surf, color, center, radius, width=0):\n" +
        "    surf._emit(('c', _col(color), center[0], center[1], radius, width))\n" +
        "\n" +
        "def _draw_line(surf, color, a, b, width=1):\n" +
        "    surf._emit(('l', _col(color), a[0], a[1], b[0], b[1]))\n" +
        "\n" +
        "def _draw_lines(surf, color, closed, pts, width=1):\n" +
        "    n = len(pts)\n" +
        "    for i in range(n - 1):\n" +
        "        _draw_line(surf, color, pts[i], pts[i + 1], width)\n" +
        "    if closed and n > 2:\n" +
        "        _draw_line(surf, color, pts[n - 1], pts[0], width)\n" +
        "\n" +
        "def _draw_polygon(surf, color, pts, width=0):\n" +
        "    surf._emit(('p', _col(color), [tuple(p) for p in pts], width))\n" +
        "\n" +
        "def _draw_ellipse(surf, color, rect, width=0):\n" +
        "    r = _rect(rect)\n" +
        "    cx = r.x + r.w / 2.0\n" +
        "    cy = r.y + r.h / 2.0\n" +
        "    pts = []\n" +
        "    for i in range(24):\n" +
        "        a = 6.283185307179586 * i / 24\n" +
        "        pts.append((cx + r.w / 2.0 * _m.cos(a), cy + r.h / 2.0 * _m.sin(a)))\n" +
        "    surf._emit(('p', _col(color), pts, width))\n" +
        "\n" +
        "draw = _ns(rect=_draw_rect, circle=_draw_circle, line=_draw_line, aaline=_draw_line,\n" +
        "           lines=_draw_lines, aalines=_draw_lines, polygon=_draw_polygon, ellipse=_draw_ellipse)\n" +
        "\n" +
        "# ---------------------------------------------------------------- font / image / transform\n" +
        "\n" +
        "class Font:\n" +
        "    def __init__(self, name=None, size=16):\n" +
        "        self._pt = size\n" +
        "\n" +
        "    def render(self, text, antialias=True, color=(255, 255, 255), background=None):\n" +
        "        text = str(text)\n" +
        "        w = gfx_text_width(text)\n" +
        "        h = gfx_text_height()\n" +
        "        s = Surface((w, h))\n" +
        "        if background is not None:\n" +
        "            s._ops.append(('r', _col(background), 0, 0, w, h, 0))\n" +
        "        s._ops.append(('t', _col(color), text, 0, 0))\n" +
        "        return s\n" +
        "\n" +
        "    def size(self, text):\n" +
        "        return (gfx_text_width(str(text)), gfx_text_height())\n" +
        "\n" +
        "    def get_height(self):\n" +
        "        return gfx_text_height()\n" +
        "\n" +
        "    def get_linesize(self):\n" +
        "        return gfx_text_height()\n" +
        "\n" +
        "def _sysfont(name=None, size=16, bold=False, italic=False):\n" +
        "    return Font(name, size)\n" +
        "\n" +
        "font = _ns(Font=Font, SysFont=_sysfont, init=_noop, quit=_noop, get_init=lambda: True,\n" +
        "           get_default_font=lambda: 'default')\n" +
        "\n" +
        "def _img_load(path, *a):\n" +
        "    p = str(path)\n" +
        "    i = gfx_load_image(p)\n" +
        "    if i < 0:\n" +
        "        raise error(\"Unable to load image '\" + p + \"' (not in the storage folder, not an absolute path, not in the JAR)\")\n" +
        "    s = Surface((gfx_image_width(i), gfx_image_height(i)))\n" +
        "    s._ops.append(('i', i, 0, 0))\n" +
        "    return s\n" +
        "\n" +
        "image = _ns(load=_img_load)\n" +
        "\n" +
        "def _tf_scale(surf, size, dest=None):\n" +
        "    fx = size[0] / surf._w if surf._w else 1.0\n" +
        "    fy = size[1] / surf._h if surf._h else 1.0\n" +
        "    s = Surface(size)\n" +
        "    for op in surf._ops:\n" +
        "        s._ops.append(_scale_op(op, fx, fy))\n" +
        "    return s\n" +
        "\n" +
        "transform = _ns(scale=_tf_scale, smoothscale=_tf_scale, flip=lambda s, x, y: s,\n" +
        "                rotate=lambda s, a: s, rotozoom=lambda s, a, z: s)\n" +
        "\n" +
        "# ---------------------------------------------------------------- input\n" +
        "\n" +
        "def _key_down(k):\n" +
        "    if k == K_LEFT: return gfx_key_pressed(Canvas.LEFT) or gfx_key_pressed(Canvas.KEY_NUM4)\n" +
        "    if k == K_RIGHT: return gfx_key_pressed(Canvas.RIGHT) or gfx_key_pressed(Canvas.KEY_NUM6)\n" +
        "    if k == K_UP: return gfx_key_pressed(Canvas.UP) or gfx_key_pressed(Canvas.KEY_NUM2)\n" +
        "    if k == K_DOWN: return gfx_key_pressed(Canvas.DOWN) or gfx_key_pressed(Canvas.KEY_NUM8)\n" +
        "    if k == K_SPACE: return gfx_key_pressed(Canvas.FIRE) or gfx_key_pressed(Canvas.KEY_NUM5)\n" +
        "    return gfx_key_pressed(k)\n" +
        "\n" +
        "class Event:\n" +
        "    def __init__(self, type, **kw):\n" +
        "        self.type = type\n" +
        "        for k in kw:\n" +
        "            setattr(self, k, kw[k])\n" +
        "        self.dict = kw\n" +
        "\n" +
        "    def __repr__(self):\n" +
        "        return '<Event(' + str(self.type) + ')>'\n" +
        "\n" +
        "def _from_px(px, py):\n" +
        "    s = _st['screen']\n" +
        "    if s is None:\n" +
        "        return (px, py)\n" +
        "    return (int(px / s._sx), int(py / s._sy))\n" +
        "\n" +
        "def _poll():\n" +
        "    for k in _KEYS:\n" +
        "        d = _key_down(k)\n" +
        "        if d != _prev.get(k, False):\n" +
        "            _prev[k] = d\n" +
        "            _queue.append(Event(KEYDOWN if d else KEYUP, key=k, unicode='', mod=0))\n" +
        "    down = gfx_pointer_pressed()\n" +
        "    pos = _from_px(gfx_pointer_x(), gfx_pointer_y())\n" +
        "    if down != _mouse['down']:\n" +
        "        _mouse['down'] = down\n" +
        "        _queue.append(Event(MOUSEBUTTONDOWN if down else MOUSEBUTTONUP, pos=pos, button=1))\n" +
        "    elif down and pos != _mouse['pos']:\n" +
        "        _queue.append(Event(MOUSEMOTION, pos=pos, rel=(0, 0), buttons=(1, 0, 0)))\n" +
        "    _mouse['pos'] = pos\n" +
        "\n" +
        "def _ev_get(*a, **k):\n" +
        "    _poll()\n" +
        "    out = _queue[:]\n" +
        "    del _queue[:]\n" +
        "    return out\n" +
        "\n" +
        "def _ev_poll():\n" +
        "    _poll()\n" +
        "    if _queue:\n" +
        "        return _queue.pop(0)\n" +
        "    return Event(0)\n" +
        "\n" +
        "def _ev_clear(*a):\n" +
        "    _poll()\n" +
        "    del _queue[:]\n" +
        "\n" +
        "event = _ns(get=_ev_get, poll=_ev_poll, wait=_ev_poll, pump=_poll, clear=_ev_clear,\n" +
        "            post=lambda e: _queue.append(e), Event=Event, peek=lambda *a: len(_queue) > 0,\n" +
        "            set_allowed=_noop, set_blocked=_noop)\n" +
        "\n" +
        "class _Keys:\n" +
        "    def __getitem__(self, k):\n" +
        "        return _key_down(k)\n" +
        "\n" +
        "key = _ns(get_pressed=lambda: _Keys(), get_mods=lambda: 0, set_repeat=_noop,\n" +
        "          get_focused=lambda: True)\n" +
        "\n" +
        "def _mouse_pressed():\n" +
        "    return (_mouse['down'], False, False)\n" +
        "\n" +
        "mouse = _ns(get_pos=lambda: _from_px(gfx_pointer_x(), gfx_pointer_y()), get_pressed=_mouse_pressed,\n" +
        "            set_visible=_noop, get_rel=lambda: (0, 0), set_pos=_noop)\n" +
        "\n" +
        "# ---------------------------------------------------------------- time\n" +
        "\n" +
        "class Clock:\n" +
        "    def __init__(self):\n" +
        "        self._last = _t.time()\n" +
        "        self._dt = 0\n" +
        "        self._fps = 0.0\n" +
        "\n" +
        "    def tick(self, fps=0):\n" +
        "        now = _t.time()\n" +
        "        self._dt = int((now - self._last) * 1000)\n" +
        "        self._last = now\n" +
        "        if self._dt > 0:\n" +
        "            self._fps = 1000.0 / self._dt\n" +
        "        return self._dt\n" +
        "\n" +
        "    def tick_busy_loop(self, fps=0):\n" +
        "        return self.tick(fps)\n" +
        "\n" +
        "    def get_fps(self):\n" +
        "        return self._fps\n" +
        "\n" +
        "    def get_time(self):\n" +
        "        return self._dt\n" +
        "\n" +
        "def _delay(ms):\n" +
        "    _t.sleep(ms / 1000.0)\n" +
        "    return ms\n" +
        "\n" +
        "def _ticks():\n" +
        "    return int((_t.time() - _st['start']) * 1000)\n" +
        "\n" +
        "time = _ns(Clock=Clock, delay=_delay, wait=_delay, get_ticks=_ticks, set_timer=_noop)\n" +
        "\n" +
        "# ---------------------------------------------------------------- sprites\n" +
        "\n" +
        "class Sprite:\n" +
        "    def __init__(self, *groups):\n" +
        "        self._groups = []\n" +
        "        for g in groups:\n" +
        "            g.add(self)\n" +
        "\n" +
        "    def update(self, *a, **k):\n" +
        "        pass\n" +
        "\n" +
        "    def kill(self):\n" +
        "        if hasattr(self, '_groups'):\n" +
        "            for g in self._groups[:]:\n" +
        "                g.remove(self)\n" +
        "\n" +
        "    def alive(self):\n" +
        "        return hasattr(self, '_groups') and len(self._groups) > 0\n" +
        "\n" +
        "    def groups(self):\n" +
        "        return self._groups[:]\n" +
        "\n" +
        "class Group:\n" +
        "    def __init__(self, *sprites):\n" +
        "        self._items = []\n" +
        "        for s in sprites:\n" +
        "            self.add(s)\n" +
        "\n" +
        "    def add(self, *sprites):\n" +
        "        for s in sprites:\n" +
        "            if isinstance(s, (list, tuple)):\n" +
        "                self.add(*s)\n" +
        "            elif s not in self._items:\n" +
        "                self._items.append(s)\n" +
        "                if not hasattr(s, '_groups'):\n" +
        "                    s._groups = []\n" +
        "                s._groups.append(self)\n" +
        "\n" +
        "    def remove(self, *sprites):\n" +
        "        for s in sprites:\n" +
        "            if s in self._items:\n" +
        "                self._items.remove(s)\n" +
        "                if hasattr(s, '_groups') and self in s._groups:\n" +
        "                    s._groups.remove(self)\n" +
        "\n" +
        "    def has(self, s):\n" +
        "        return s in self._items\n" +
        "\n" +
        "    def sprites(self):\n" +
        "        return self._items[:]\n" +
        "\n" +
        "    def empty(self):\n" +
        "        for s in self._items[:]:\n" +
        "            self.remove(s)\n" +
        "\n" +
        "    def update(self, *a, **k):\n" +
        "        for s in self._items[:]:\n" +
        "            s.update(*a, **k)\n" +
        "\n" +
        "    def draw(self, surface):\n" +
        "        for s in self._items:\n" +
        "            surface.blit(s.image, s.rect)\n" +
        "\n" +
        "    def copy(self):\n" +
        "        g = Group()\n" +
        "        g.add(*self._items)\n" +
        "        return g\n" +
        "\n" +
        "    def __iter__(self):\n" +
        "        return iter(self._items[:])\n" +
        "\n" +
        "    def __len__(self):\n" +
        "        return len(self._items)\n" +
        "\n" +
        "def _collide_rect(a, b):\n" +
        "    return a.rect.colliderect(b.rect)\n" +
        "\n" +
        "def _spritecollide(sprite, group, dokill, collided=None):\n" +
        "    hit = []\n" +
        "    for s in group.sprites():\n" +
        "        if collided is not None:\n" +
        "            ok = collided(sprite, s)\n" +
        "        else:\n" +
        "            ok = sprite.rect.colliderect(s.rect)\n" +
        "        if ok:\n" +
        "            hit.append(s)\n" +
        "    if dokill:\n" +
        "        for s in hit:\n" +
        "            s.kill()\n" +
        "    return hit\n" +
        "\n" +
        "def _spritecollideany(sprite, group, collided=None):\n" +
        "    hit = _spritecollide(sprite, group, False, collided)\n" +
        "    if hit:\n" +
        "        return hit[0]\n" +
        "    return None\n" +
        "\n" +
        "def _groupcollide(g1, g2, dokill1, dokill2, collided=None):\n" +
        "    result = {}\n" +
        "    for s in g1.sprites():\n" +
        "        hit = _spritecollide(s, g2, dokill2, collided)\n" +
        "        if hit:\n" +
        "            result[s] = hit\n" +
        "            if dokill1:\n" +
        "                s.kill()\n" +
        "    return result\n" +
        "\n" +
        "sprite = _ns(Sprite=Sprite, Group=Group, OrderedUpdates=Group, RenderUpdates=Group,\n" +
        "             spritecollide=_spritecollide, spritecollideany=_spritecollideany,\n" +
        "             groupcollide=_groupcollide, collide_rect=_collide_rect)\n" +
        "\n" +
        "# ---------------------------------------------------------------- Vector2\n" +
        "\n" +
        "class Vector2:\n" +
        "    def __init__(self, x=0, y=None):\n" +
        "        if y is None:\n" +
        "            if isinstance(x, (int, float)):\n" +
        "                y = x\n" +
        "            else:\n" +
        "                y = x[1]\n" +
        "                x = x[0]\n" +
        "        self.x = float(x)\n" +
        "        self.y = float(y)\n" +
        "\n" +
        "    def __add__(self, o):\n" +
        "        return Vector2(self.x + o[0], self.y + o[1])\n" +
        "\n" +
        "    def __radd__(self, o):\n" +
        "        return Vector2(self.x + o[0], self.y + o[1])\n" +
        "\n" +
        "    def __sub__(self, o):\n" +
        "        return Vector2(self.x - o[0], self.y - o[1])\n" +
        "\n" +
        "    def __rsub__(self, o):\n" +
        "        return Vector2(o[0] - self.x, o[1] - self.y)\n" +
        "\n" +
        "    def __mul__(self, k):\n" +
        "        if isinstance(k, (int, float)):\n" +
        "            return Vector2(self.x * k, self.y * k)\n" +
        "        return self.x * k[0] + self.y * k[1]\n" +
        "\n" +
        "    def __rmul__(self, k):\n" +
        "        return Vector2(self.x * k, self.y * k)\n" +
        "\n" +
        "    def __truediv__(self, k):\n" +
        "        return Vector2(self.x / k, self.y / k)\n" +
        "\n" +
        "    def __neg__(self):\n" +
        "        return Vector2(-self.x, -self.y)\n" +
        "\n" +
        "    def __eq__(self, o):\n" +
        "        try:\n" +
        "            return self.x == o[0] and self.y == o[1]\n" +
        "        except Exception:\n" +
        "            return False\n" +
        "\n" +
        "    def __getitem__(self, i):\n" +
        "        return (self.x, self.y)[i]\n" +
        "\n" +
        "    def __len__(self):\n" +
        "        return 2\n" +
        "\n" +
        "    def __iter__(self):\n" +
        "        return iter([self.x, self.y])\n" +
        "\n" +
        "    def __repr__(self):\n" +
        "        return '<Vector2(' + str(self.x) + ', ' + str(self.y) + ')>'\n" +
        "\n" +
        "    def length_squared(self):\n" +
        "        return self.x * self.x + self.y * self.y\n" +
        "\n" +
        "    def length(self):\n" +
        "        return self.length_squared() ** 0.5\n" +
        "\n" +
        "    def magnitude(self):\n" +
        "        return self.length()\n" +
        "\n" +
        "    def normalize(self):\n" +
        "        n = self.length()\n" +
        "        if n == 0:\n" +
        "            raise ValueError(\"Can't normalize Vector of length Zero\")\n" +
        "        return Vector2(self.x / n, self.y / n)\n" +
        "\n" +
        "    def distance_to(self, o):\n" +
        "        return Vector2(o[0] - self.x, o[1] - self.y).length()\n" +
        "\n" +
        "    def dot(self, o):\n" +
        "        return self.x * o[0] + self.y * o[1]\n" +
        "\n" +
        "    def copy(self):\n" +
        "        return Vector2(self.x, self.y)\n" +
        "\n" +
        "    def rotate(self, deg):\n" +
        "        a = deg * 3.141592653589793 / 180.0\n" +
        "        c = _m.cos(a)\n" +
        "        s = _m.sin(a)\n" +
        "        return Vector2(self.x * c - self.y * s, self.x * s + self.y * c)\n" +
        "\n" +
        "math = _ns(Vector2=Vector2)\n" +
        "\n" +
        "# ---------------------------------------------------------------- sound (mixer, JSR-135)\n" +
        "# Files come from the storage folder, an absolute path (\"e:/music/a.mid\") or the JAR.\n" +
        "# Formats depend on the phone: usually mid, wav, amr, mp3, aac.\n" +
        "\n" +
        "_mx = {'music': -1, 'vol': 1.0}\n" +
        "\n" +
        "def _snd_err(path):\n" +
        "    return error(\"Unable to load sound '\" + str(path) + \"': \" + str(snd_error()))\n" +
        "\n" +
        "def _lv(v):\n" +
        "    n = int(v * 100 + 0.5)\n" +
        "    if n < 0:\n" +
        "        n = 0\n" +
        "    if n > 100:\n" +
        "        n = 100\n" +
        "    return n\n" +
        "\n" +
        "class _Sound:\n" +
        "    def __init__(self, file=None, **k):\n" +
        "        if file is None:\n" +
        "            raise error(\"mixer.Sound needs a file name (raw buffers are not supported)\")\n" +
        "        self._id = snd_load(str(file))\n" +
        "        if self._id < 0:\n" +
        "            raise _snd_err(file)\n" +
        "        self._vol = 1.0\n" +
        "\n" +
        "    def play(self, loops=0, maxtime=0, fade_ms=0):\n" +
        "        snd_play(self._id, loops)\n" +
        "        return self\n" +
        "\n" +
        "    def stop(self):\n" +
        "        snd_stop(self._id)\n" +
        "\n" +
        "    def fadeout(self, ms):\n" +
        "        snd_stop(self._id)\n" +
        "\n" +
        "    def set_volume(self, v):\n" +
        "        self._vol = v\n" +
        "        snd_volume(self._id, _lv(v))\n" +
        "\n" +
        "    def get_volume(self):\n" +
        "        return self._vol\n" +
        "\n" +
        "    def get_busy(self):\n" +
        "        return snd_busy(self._id)\n" +
        "\n" +
        "    def get_num_channels(self):\n" +
        "        if snd_busy(self._id):\n" +
        "            return 1\n" +
        "        return 0\n" +
        "\n" +
        "    def get_length(self):\n" +
        "        return 0.0\n" +
        "\n" +
        "    def unload(self):\n" +
        "        snd_free(self._id)\n" +
        "\n" +
        "class _Channel:\n" +
        "    def __init__(self, n=0):\n" +
        "        self._s = None\n" +
        "\n" +
        "    def play(self, snd, loops=0, maxtime=0, fade_ms=0):\n" +
        "        self._s = snd\n" +
        "        snd.play(loops)\n" +
        "\n" +
        "    def stop(self):\n" +
        "        if self._s is not None:\n" +
        "            self._s.stop()\n" +
        "\n" +
        "    def get_busy(self):\n" +
        "        return self._s is not None and self._s.get_busy()\n" +
        "\n" +
        "    def set_volume(self, left, right=None):\n" +
        "        if self._s is not None:\n" +
        "            self._s.set_volume(left)\n" +
        "\n" +
        "    def pause(self):\n" +
        "        if self._s is not None:\n" +
        "            snd_pause(self._s._id)\n" +
        "\n" +
        "    def unpause(self):\n" +
        "        if self._s is not None:\n" +
        "            snd_resume(self._s._id)\n" +
        "\n" +
        "def _find_channel(force=False):\n" +
        "    return _Channel()\n" +
        "\n" +
        "def _mx_stop():\n" +
        "    snd_stop_all()\n" +
        "\n" +
        "def _mx_get_init():\n" +
        "    return (22050, -16, 2)\n" +
        "\n" +
        "def _mu_load(path, namehint=''):\n" +
        "    if _mx['music'] >= 0:\n" +
        "        snd_free(_mx['music'])\n" +
        "        _mx['music'] = -1\n" +
        "    i = snd_load(str(path))\n" +
        "    if i < 0:\n" +
        "        raise _snd_err(path)\n" +
        "    _mx['music'] = i\n" +
        "    snd_volume(i, _lv(_mx['vol']))\n" +
        "\n" +
        "def _mu_play(loops=0, start=0.0, fade_ms=0):\n" +
        "    if _mx['music'] < 0:\n" +
        "        raise error('music not loaded')\n" +
        "    snd_play(_mx['music'], loops)\n" +
        "\n" +
        "def _mu_stop():\n" +
        "    if _mx['music'] >= 0:\n" +
        "        snd_stop(_mx['music'])\n" +
        "\n" +
        "def _mu_pause():\n" +
        "    if _mx['music'] >= 0:\n" +
        "        snd_pause(_mx['music'])\n" +
        "\n" +
        "def _mu_unpause():\n" +
        "    if _mx['music'] >= 0:\n" +
        "        snd_resume(_mx['music'])\n" +
        "\n" +
        "def _mu_set_volume(v):\n" +
        "    _mx['vol'] = v\n" +
        "    if _mx['music'] >= 0:\n" +
        "        snd_volume(_mx['music'], _lv(v))\n" +
        "\n" +
        "def _mu_get_volume():\n" +
        "    return _mx['vol']\n" +
        "\n" +
        "def _mu_get_busy():\n" +
        "    return _mx['music'] >= 0 and snd_busy(_mx['music'])\n" +
        "\n" +
        "def _mu_unload():\n" +
        "    if _mx['music'] >= 0:\n" +
        "        snd_free(_mx['music'])\n" +
        "        _mx['music'] = -1\n" +
        "\n" +
        "mixer = _ns(init=_noop, quit=_mx_stop, pre_init=_noop, get_init=_mx_get_init, Sound=_Sound,\n" +
        "            Channel=_Channel, find_channel=_find_channel, set_num_channels=_noop,\n" +
        "            get_num_channels=lambda: 8, stop=_mx_stop, pause=_noop, unpause=_noop,\n" +
        "            music=_ns(load=_mu_load, play=_mu_play, stop=_mu_stop, pause=_mu_pause,\n" +
        "                      unpause=_mu_unpause, set_volume=_mu_set_volume, get_volume=_mu_get_volume,\n" +
        "                      fadeout=lambda ms: _mu_stop(), get_busy=_mu_get_busy, unload=_mu_unload,\n" +
        "                      get_pos=lambda: -1))\n" +
        "\n" +
        "# ---------------------------------------------------------------- top level\n" +
        "\n" +
        "def init():\n" +
        "    return (6, 0)\n" +
        "\n" +
        "def quit():\n" +
        "    return None\n" +
        "\n" +
        "def get_init():\n" +
        "    return True\n" +
        "\n" +
        "version = _ns(ver='2.0-py2me', vernum=(2, 0, 0))\n" +
        "\n" +
        "locals = _ns(**_CONSTS)\n" +
        "locals.Rect = Rect\n" +
        "locals.Color = Color\n";

    /** sys: argv, platform, path (extra import folders), exit(). */
    static final String SYS =
        "# Minimal sys module for PY2ME.\n" +
        "argv = ['main.py']\n" +
        "platform = 'j2me'\n" +
        "version = '3.1 (PY2ME)'\n" +
        "maxsize = 9223372036854775807\n" +
        "\n" +
        "# Extra folders searched by import (after the storage folder, modules/ and lib/).\n" +
        "# Relative to the storage folder, or absolute: sys.path.append('e:/mylibs')\n" +
        "path = []\n" +
        "\n" +
        "def exit(code=0):\n" +
        "    raise SystemExit(code)\n";

    /** os / os.path on top of the file_* functions. */
    static final String OS =
        "# Minimal os / os.path for PY2ME, on top of the file functions.\n" +
        "# Relative paths live in the storage folder; absolute paths (\"e:/music\", \"file:///e:/x\") reach any memory.\n" +
        "name = 'j2me'\n" +
        "sep = '/'\n" +
        "linesep = '\\n'\n" +
        "curdir = '.'\n" +
        "pardir = '..'\n" +
        "\n" +
        "class _NS:\n" +
        "    pass\n" +
        "\n" +
        "def _ns(**kw):\n" +
        "    n = _NS()\n" +
        "    for k in kw:\n" +
        "        setattr(n, k, kw[k])\n" +
        "    return n\n" +
        "\n" +
        "def _fail(r):\n" +
        "    if r.startswith('Error') or r.startswith('File not found'):\n" +
        "        raise IOError(r)\n" +
        "    return r\n" +
        "\n" +
        "def getcwd():\n" +
        "    return fs_root()\n" +
        "\n" +
        "def listdir(path='.'):\n" +
        "    if path == '.':\n" +
        "        path = ''\n" +
        "    out = []\n" +
        "    for n in file_listdir(path):\n" +
        "        if n.endswith('/'):\n" +
        "            n = n[:-1]\n" +
        "        out.append(n)\n" +
        "    return out\n" +
        "\n" +
        "def mkdir(path, mode=0):\n" +
        "    _fail(file_mkdir(path))\n" +
        "\n" +
        "def makedirs(path, mode=0, exist_ok=False):\n" +
        "    _fail(file_mkdir(path))\n" +
        "\n" +
        "def remove(path):\n" +
        "    _fail(file_delete(path))\n" +
        "\n" +
        "def unlink(path):\n" +
        "    _fail(file_delete(path))\n" +
        "\n" +
        "def rmdir(path):\n" +
        "    if not path.endswith('/'):\n" +
        "        path = path + '/'\n" +
        "    _fail(file_delete(path))\n" +
        "\n" +
        "def rename(src, dst):\n" +
        "    _fail(file_rename(src, dst))\n" +
        "\n" +
        "def _isabs(p):\n" +
        "    return p.startswith('/') or p.lower().startswith('file:') or (len(p) > 2 and p[1] == ':' and p[2] == '/')\n" +
        "\n" +
        "def _join(*parts):\n" +
        "    r = ''\n" +
        "    for p in parts:\n" +
        "        if _isabs(p):\n" +
        "            r = p\n" +
        "        elif r == '' or r.endswith('/'):\n" +
        "            r = r + p\n" +
        "        else:\n" +
        "            r = r + '/' + p\n" +
        "    return r\n" +
        "\n" +
        "def _basename(p):\n" +
        "    return p[p.rfind('/') + 1:]\n" +
        "\n" +
        "def _dirname(p):\n" +
        "    i = p.rfind('/')\n" +
        "    if i < 0:\n" +
        "        return ''\n" +
        "    return p[:i]\n" +
        "\n" +
        "def _split(p):\n" +
        "    return (_dirname(p), _basename(p))\n" +
        "\n" +
        "def _splitext(p):\n" +
        "    b = p.rfind('/')\n" +
        "    d = p.rfind('.')\n" +
        "    if d <= b + 1:\n" +
        "        return (p, '')\n" +
        "    return (p[:d], p[d:])\n" +
        "\n" +
        "def _exists(p):\n" +
        "    return file_size(p) >= 0 or file_isdir(p)\n" +
        "\n" +
        "def _isfile(p):\n" +
        "    return file_size(p) >= 0\n" +
        "\n" +
        "def _isdir(p):\n" +
        "    return file_isdir(p)\n" +
        "\n" +
        "def _getsize(p):\n" +
        "    n = file_size(p)\n" +
        "    if n < 0:\n" +
        "        raise IOError(\"[Errno 2] No such file or directory: '\" + str(p) + \"'\")\n" +
        "    return n\n" +
        "\n" +
        "def _abspath(p):\n" +
        "    if _isabs(p):\n" +
        "        return p\n" +
        "    return _join(fs_root(), p)\n" +
        "\n" +
        "path = _ns(join=_join, basename=_basename, dirname=_dirname, split=_split, splitext=_splitext,\n" +
        "           exists=_exists, isfile=_isfile, isdir=_isdir, getsize=_getsize, isabs=_isabs,\n" +
        "           abspath=_abspath, normpath=lambda p: p, sep='/')\n";

    /** open() for text and binary files; the builtin open() calls open_file(). */
    static final String PYIO =
        "# open() for PY2ME: text and binary files, built on file_read / file_write / file_*_bytes.\n" +
        "# Modes: r w a x, optional b (data = list of ints 0..255) and + (read and write).\n" +
        "# The file is loaded whole when opened for reading; changes are saved by flush() / close() / with.\n" +
        "\n" +
        "def _no_file(name):\n" +
        "    return IOError(\"[Errno 2] No such file or directory: '\" + str(name) + \"'\")\n" +
        "\n" +
        "class _File:\n" +
        "    def __init__(self, name, mode):\n" +
        "        self.name = name\n" +
        "        self.mode = mode\n" +
        "        self.closed = False\n" +
        "        self._pos = 0\n" +
        "        self._dirty = False\n" +
        "        self._out = []\n" +
        "        self._data = None\n" +
        "        for ch in mode:\n" +
        "            if ch not in 'rwaxbt+':\n" +
        "                raise ValueError(\"invalid mode: '\" + str(mode) + \"'\")\n" +
        "        self._bin = 'b' in mode\n" +
        "        plus = '+' in mode\n" +
        "        kind = ''\n" +
        "        if 'r' in mode:\n" +
        "            kind = 'r'\n" +
        "        elif 'w' in mode:\n" +
        "            kind = 'w'\n" +
        "        elif 'a' in mode:\n" +
        "            kind = 'a'\n" +
        "        elif 'x' in mode:\n" +
        "            kind = 'x'\n" +
        "        else:\n" +
        "            raise ValueError(\"invalid mode: '\" + str(mode) + \"'\")\n" +
        "        self._append = kind == 'a'\n" +
        "        self._can_read = kind == 'r' or plus\n" +
        "        self._can_write = kind != 'r' or plus\n" +
        "        # write-only text files collect pieces and join them once (fast on a phone)\n" +
        "        self._fast = (not self._can_read) and (not self._bin)\n" +
        "        if self._bin:\n" +
        "            empty = []\n" +
        "        else:\n" +
        "            empty = ''\n" +
        "        if kind == 'r':\n" +
        "            self._data = self._load()\n" +
        "        elif kind == 'w':\n" +
        "            self._start(empty)\n" +
        "        elif kind == 'a':\n" +
        "            if file_exists(name):\n" +
        "                self._start(self._load())\n" +
        "                self._pos = len(self._data) if self._data is not None else 0\n" +
        "            else:\n" +
        "                self._start(empty)\n" +
        "        else:\n" +
        "            if file_exists(name):\n" +
        "                raise IOError(\"[Errno 17] File exists: '\" + str(name) + \"'\")\n" +
        "            self._start(empty)\n" +
        "\n" +
        "    def _load(self):\n" +
        "        try:\n" +
        "            if self._bin:\n" +
        "                return file_read_bytes(self.name)\n" +
        "            return file_read(self.name)\n" +
        "        except IOError:\n" +
        "            raise _no_file(self.name)\n" +
        "\n" +
        "    def _start(self, content):\n" +
        "        if self._fast:\n" +
        "            self._out = [content] if content != '' else []\n" +
        "        else:\n" +
        "            self._data = content\n" +
        "            self._pos = 0\n" +
        "        self._store()\n" +
        "\n" +
        "    def _store(self):\n" +
        "        if self._bin:\n" +
        "            r = file_write_bytes(self.name, self._data)\n" +
        "        elif self._fast:\n" +
        "            r = file_write(self.name, ''.join(self._out))\n" +
        "        else:\n" +
        "            r = file_write(self.name, self._data)\n" +
        "        if r.startswith('Error'):\n" +
        "            raise IOError(r)\n" +
        "        self._dirty = False\n" +
        "\n" +
        "    def _check(self):\n" +
        "        if self.closed:\n" +
        "            raise ValueError('I/O operation on closed file')\n" +
        "\n" +
        "    def read(self, n=-1):\n" +
        "        self._check()\n" +
        "        if not self._can_read:\n" +
        "            raise IOError('not readable')\n" +
        "        d = self._data\n" +
        "        if n is None or n < 0:\n" +
        "            r = d[self._pos:]\n" +
        "        else:\n" +
        "            r = d[self._pos:self._pos + n]\n" +
        "        self._pos += len(r)\n" +
        "        return r\n" +
        "\n" +
        "    def readline(self, limit=-1):\n" +
        "        self._check()\n" +
        "        if not self._can_read:\n" +
        "            raise IOError('not readable')\n" +
        "        if self._bin:\n" +
        "            raise IOError('readline needs a text file')\n" +
        "        t = self._data\n" +
        "        if self._pos >= len(t):\n" +
        "            return ''\n" +
        "        i = t.find('\\n', self._pos)\n" +
        "        if i < 0:\n" +
        "            end = len(t)\n" +
        "        else:\n" +
        "            end = i + 1\n" +
        "        r = t[self._pos:end]\n" +
        "        self._pos = end\n" +
        "        return r\n" +
        "\n" +
        "    def readlines(self, hint=-1):\n" +
        "        out = []\n" +
        "        while True:\n" +
        "            line = self.readline()\n" +
        "            if line == '':\n" +
        "                break\n" +
        "            out.append(line)\n" +
        "        return out\n" +
        "\n" +
        "    def __iter__(self):\n" +
        "        return iter(self.readlines())\n" +
        "\n" +
        "    def write(self, s):\n" +
        "        self._check()\n" +
        "        if not self._can_write:\n" +
        "            raise IOError('not writable')\n" +
        "        if self._bin:\n" +
        "            if isinstance(s, str):\n" +
        "                raise TypeError('binary files take a list of ints, not str')\n" +
        "            d = self._data\n" +
        "            if self._append:\n" +
        "                self._pos = len(d)\n" +
        "            for x in s:\n" +
        "                if self._pos < len(d):\n" +
        "                    d[self._pos] = x\n" +
        "                else:\n" +
        "                    d.append(x)\n" +
        "                self._pos += 1\n" +
        "            self._dirty = True\n" +
        "            return len(s)\n" +
        "        s = str(s)\n" +
        "        if self._fast:\n" +
        "            self._out.append(s)\n" +
        "        else:\n" +
        "            d = self._data\n" +
        "            if self._append:\n" +
        "                self._pos = len(d)\n" +
        "            self._data = d[:self._pos] + s + d[self._pos + len(s):]\n" +
        "            self._pos += len(s)\n" +
        "        self._dirty = True\n" +
        "        return len(s)\n" +
        "\n" +
        "    def writelines(self, lines):\n" +
        "        for line in lines:\n" +
        "            self.write(line)\n" +
        "\n" +
        "    def seek(self, pos, whence=0):\n" +
        "        if self._fast:\n" +
        "            raise IOError('cannot seek in a write-only text file')\n" +
        "        if whence == 1:\n" +
        "            pos = self._pos + pos\n" +
        "        elif whence == 2:\n" +
        "            pos = len(self._data) + pos\n" +
        "        if pos < 0:\n" +
        "            pos = 0\n" +
        "        self._pos = pos\n" +
        "        return pos\n" +
        "\n" +
        "    def tell(self):\n" +
        "        if self._fast:\n" +
        "            return len(''.join(self._out))\n" +
        "        return self._pos\n" +
        "\n" +
        "    def truncate(self, size=None):\n" +
        "        if self._fast:\n" +
        "            raise IOError('cannot truncate a write-only text file')\n" +
        "        if size is None:\n" +
        "            size = self._pos\n" +
        "        self._data = self._data[:size]\n" +
        "        self._dirty = True\n" +
        "        return size\n" +
        "\n" +
        "    def flush(self):\n" +
        "        if self._can_write and self._dirty and not self.closed:\n" +
        "            self._store()\n" +
        "\n" +
        "    def close(self):\n" +
        "        if not self.closed:\n" +
        "            self.flush()\n" +
        "            self.closed = True\n" +
        "\n" +
        "    def readable(self):\n" +
        "        return self._can_read\n" +
        "\n" +
        "    def writable(self):\n" +
        "        return self._can_write\n" +
        "\n" +
        "    def __enter__(self):\n" +
        "        return self\n" +
        "\n" +
        "    def __exit__(self, a, b, c):\n" +
        "        self.close()\n" +
        "        return False\n" +
        "\n" +
        "def open_file(file, mode='r', buffering=-1, encoding=None, errors=None, newline=None):\n" +
        "    return _File(file, mode)\n";

    /** @return Python source of a bundled module, or null. */
    static String source(String name) {
        if (name.equals("pygame")) return PYGAME;
        if (name.equals("sys")) return SYS;
        if (name.equals("os")) return OS;
        if (name.equals("_pyio")) return PYIO;
        return PyCompat.source(name);                 // [3.1.1] string, json, collections, ...
    }
}
