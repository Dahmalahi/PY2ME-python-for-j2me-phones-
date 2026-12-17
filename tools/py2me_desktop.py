"""
py2me_desktop.py - run PY2ME scripts on a desktop CPython 3 (retro compatibility).

PY2ME adds a few phone APIs (file_*, gfx_*, snd_*, fs_*). Put this file next to your
script and add ONE line at the top of the script:

    from py2me_desktop import *

PY2ME 3.1.1 ships an empty py2me_desktop module, so the same line also works on the phone.
Older PY2ME versions: wrap it:

    try:
        from py2me_desktop import *      # desktop only
    except ImportError:
        pass                             # on PY2ME the names already exist

gfx_* uses pygame when it is installed (pip install pygame); without pygame, drawing calls
are accepted and do nothing, so text scripts still run.
"""
import os
import time as _time

STORAGE = os.environ.get("PY2ME_STORAGE", os.path.join(os.getcwd(), "py2me_storage"))
os.makedirs(STORAGE, exist_ok=True)


def _p(name):
    name = name.replace("\\", "/")
    if name.startswith("file:///"):
        name = name[8:]
    if len(name) > 2 and name[1] == ":" and name[2] == "/":
        return name                     # absolute (e:/...)
    if os.path.isabs(name):
        return name
    full = os.path.join(STORAGE, name)
    if not os.path.splitext(full)[1] and not os.path.exists(full):
        full += ".py"
    return full


# ---------------------------------------------------------------- files
def file_read(name):
    try:
        with open(_p(name), encoding="utf-8") as f:
            return f.read()
    except OSError:
        return None

def file_write(name, text):
    os.makedirs(os.path.dirname(_p(name)) or ".", exist_ok=True)
    with open(_p(name), "w", encoding="utf-8") as f:
        f.write(text)
    return "Saved " + name

def file_append(name, text):
    with open(_p(name), "a", encoding="utf-8") as f:
        f.write(text + "\n")
    return "Appended to " + name

def file_delete(name):
    try:
        os.remove(_p(name))
        return "Deleted " + name
    except OSError as e:
        return "Error: " + str(e)

def file_exists(name):
    return os.path.exists(_p(name))

def file_list():
    return sorted(f for f in os.listdir(STORAGE) if f.endswith(".py"))

def file_listdir(path=""):
    p = _p(path) if path else STORAGE
    return sorted(f + ("/" if os.path.isdir(os.path.join(p, f)) else "") for f in os.listdir(p))

def file_isdir(path):
    return os.path.isdir(_p(path))

def file_size(path):
    return os.path.getsize(_p(path)) if os.path.exists(_p(path)) else -1

def file_mkdir(path):
    os.makedirs(_p(path), exist_ok=True)
    return "Created " + path

def file_rename(a, b):
    os.rename(_p(a), os.path.join(os.path.dirname(_p(a)), os.path.basename(b)))
    return "Renamed to " + b

def file_read_bytes(name, offset=0, count=-1):
    with open(_p(name), "rb") as f:
        f.seek(offset)
        return list(f.read(count if count >= 0 else -1))

def file_write_bytes(name, data, append=False):
    with open(_p(name), "ab" if append else "wb") as f:
        f.write(bytes(data))
    return "Saved " + name

def storage_info():
    return "Desktop storage: " + STORAGE

def fs_roots():
    return [STORAGE + "/"]

def fs_root():
    return STORAGE + "/"

def fs_set_root(path):
    global STORAGE
    STORAGE = path
    os.makedirs(STORAGE, exist_ok=True)
    return "Storage folder: " + STORAGE

# ---------------------------------------------------------------- sound (silent on desktop unless pygame)
_snd = {}

def snd_formats():
    return ["audio/x-wav", "audio/midi", "audio/mpeg"]

def snd_load(path):
    try:
        import pygame
        pygame.mixer.init()
        sid = len(_snd) + 1
        _snd[sid] = pygame.mixer.Sound(_p(path))
        return sid
    except Exception:
        return -1

def snd_play(sid, loops=1):
    if sid in _snd:
        _snd[sid].play(loops - 1 if loops > 0 else -1)
    return True

def snd_stop(sid):
    if sid in _snd:
        _snd[sid].stop()

def snd_stop_all():
    for s in _snd.values():
        s.stop()

def snd_volume(sid, v):
    if sid in _snd:
        _snd[sid].set_volume(v / 100.0)

def snd_busy(sid):
    return False

def snd_free(sid):
    _snd.pop(sid, None)

def snd_pause(sid):
    pass

def snd_resume(sid):
    pass

def snd_error():
    return ""

# ---------------------------------------------------------------- graphics (pygame)
W, H = 240, 320
_g = {"screen": None, "color": (255, 255, 255), "font": None, "images": [], "clip": None}

class Canvas:
    UP, DOWN, LEFT, RIGHT, FIRE = 1, 6, 2, 5, 8
    GAME_A, GAME_B, GAME_C, GAME_D = 9, 10, 11, 12

class GameCanvas:
    UP_PRESSED, DOWN_PRESSED, LEFT_PRESSED, RIGHT_PRESSED, FIRE_PRESSED = 2, 64, 4, 32, 256


def _screen():
    if _g["screen"] is None:
        try:
            import pygame
            pygame.init()
            _g["screen"] = pygame.display.set_mode((W, H))
            pygame.display.set_caption("PY2ME desktop")
            _g["font"] = pygame.font.SysFont(None, 18)
        except Exception:
            _g["screen"] = False
    return _g["screen"]

def _rgb(c):
    if isinstance(c, tuple):
        return c
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)

def gfx_width():
    return W

def gfx_height():
    return H

def gfx_color(r, g=None, b=None):
    _g["color"] = _rgb(r) if g is None else (r, g, b)

def gfx_clear(color=0):
    s = _screen()
    if s:
        s.fill(_rgb(color))

def gfx_rect(x, y, w, h, fill=True):
    s = _screen()
    if s:
        import pygame
        pygame.draw.rect(s, _g["color"], (x, y, w, h), 0 if fill else 1)

def gfx_circle(x, y, r, fill=True):
    s = _screen()
    if s:
        import pygame
        pygame.draw.circle(s, _g["color"], (int(x), int(y)), int(r), 0 if fill else 1)

def gfx_line(x1, y1, x2, y2):
    s = _screen()
    if s:
        import pygame
        pygame.draw.line(s, _g["color"], (x1, y1), (x2, y2))

def gfx_pixel(x, y, color):
    s = _screen()
    if s:
        s.set_at((int(x), int(y)), _rgb(color))

def gfx_text(t, x, y):
    s = _screen()
    if s:
        s.blit(_g["font"].render(str(t), True, _g["color"]), (x, y))

def gfx_text_width(t):
    return _g["font"].size(str(t))[0] if _screen() else len(str(t)) * 6

def gfx_text_height():
    return 16

def gfx_clip(x=None, y=None, w=None, h=None):
    s = _screen()
    if s:
        s.set_clip(None if x is None else (x, y, w, h))

def gfx_load_image(path):
    try:
        import pygame
        _g["images"].append(pygame.image.load(_p(path)))
        return len(_g["images"]) - 1
    except Exception:
        return -1

def gfx_draw_image(i, x, y):
    s = _screen()
    if s and 0 <= i < len(_g["images"]):
        s.blit(_g["images"][i], (x, y))

def gfx_image_width(i):
    return _g["images"][i].get_width()

def gfx_image_height(i):
    return _g["images"][i].get_height()

_keys = {}
_pointer = {"x": 0, "y": 0, "down": False}

def _pump():
    try:
        import pygame
    except ImportError:
        return
    if not _screen():
        return
    for ev in pygame.event.get():
        if ev.type == pygame.QUIT:
            raise SystemExit
        if ev.type == pygame.MOUSEBUTTONDOWN:
            _pointer["down"] = True
        if ev.type == pygame.MOUSEBUTTONUP:
            _pointer["down"] = False
        if ev.type in (pygame.MOUSEMOTION, pygame.MOUSEBUTTONDOWN):
            _pointer["x"], _pointer["y"] = ev.pos
    k = pygame.key.get_pressed()
    _keys.clear()
    _keys[Canvas.UP] = k[pygame.K_UP]
    _keys[Canvas.DOWN] = k[pygame.K_DOWN]
    _keys[Canvas.LEFT] = k[pygame.K_LEFT]
    _keys[Canvas.RIGHT] = k[pygame.K_RIGHT]
    _keys[Canvas.FIRE] = k[pygame.K_RETURN] or k[pygame.K_SPACE]

def gfx_repaint():
    s = _screen()
    if s:
        import pygame
        pygame.display.flip()
        _pump()

def gfx_key_pressed(k):
    _pump()
    return bool(_keys.get(k))

def gfx_key_state():
    _pump()
    m = 0
    for k, bit in ((Canvas.UP, 2), (Canvas.DOWN, 64), (Canvas.LEFT, 4), (Canvas.RIGHT, 32), (Canvas.FIRE, 256)):
        if _keys.get(k):
            m |= bit
    return m

def gfx_key_held(mask):
    return bool(gfx_key_state() & mask)

def gfx_pointer_x():
    return _pointer["x"]

def gfx_pointer_y():
    return _pointer["y"]

def gfx_pointer_pressed():
    _pump()
    return _pointer["down"]


# ---------------------------------------------------------------- network (same names as on the phone)
import urllib.request as _ur
import urllib.parse as _up
import html as _html
import re as _re

PROXY = "http://cf-proxy.ndukadavid70.workers.dev/?url="
_proxy_mode = "auto"


def net_proxy(mode=None):
    global _proxy_mode
    if mode is not None:
        _proxy_mode = mode if mode in ("off", "auto", "always") else "auto"
    return _proxy_mode


def url_encode(x):
    if isinstance(x, dict):
        return _up.urlencode({str(k): str(v) for k, v in x.items()})
    return _up.quote(str(x), safe="-_.~")


def _body(data):
    if data is None:
        return None
    if isinstance(data, dict):
        return url_encode(data).encode("utf-8")
    if isinstance(data, (list, tuple, bytes, bytearray)):
        return bytes(data)
    return str(data).encode("utf-8")


def _raw(method, url, body, headers, ctype):
    h = {"User-Agent": "PY2ME-desktop"}
    if headers:
        h.update({str(k): str(v) for k, v in headers.items()})
    if body is not None:
        h["Content-Type"] = ctype or "application/x-www-form-urlencoded"
    req = _ur.Request(url, data=body, headers=h, method=method)
    try:
        with _ur.urlopen(req, timeout=30) as r:
            return r.status, r.read().decode("utf-8", "replace"), r.headers.get("Content-Type", "")
    except _ur.HTTPError as e:
        return e.code, e.read().decode("utf-8", "replace"), e.headers.get("Content-Type", "")


def http_request(method, url, data=None, headers=None, content_type=None):
    body = _body(data)
    if content_type is None and isinstance(data, dict):
        content_type = "application/x-www-form-urlencoded"
    if _proxy_mode == "always":
        return _raw(method.upper(), PROXY + _up.quote(url, safe=""), body, headers, content_type)
    try:
        r = _raw(method.upper(), url, body, headers, content_type)
        if _proxy_mode == "off" or r[0] < 400:
            return r
    except Exception:
        if _proxy_mode == "off":
            raise
    return _raw(method.upper(), PROXY + _up.quote(url, safe=""), body, headers, content_type)


def http_get(url, headers=None):
    st, text, _ = http_request("GET", url, None, headers)
    if st >= 400:
        raise IOError("HTTP %d for %s" % (st, url))
    return text


def http_post(url, data, content_type=None, headers=None):
    st, text, _ = http_request("POST", url, data, headers, content_type)
    if st >= 400:
        raise IOError("HTTP %d for %s" % (st, url))
    return text


def html_to_text(h):
    h = _re.sub(r"(?is)<(script|style|head|noscript)\b.*?</\1>", "", h)
    h = _re.sub(r'(?is)<a\b[^>]*href=["\']?([^"\' >]+)[^>]*>(.*?)</a>', r"\2 [\1]", h)
    h = _re.sub(r"(?i)<li\b[^>]*>", "\n- ", h)
    h = _re.sub(r"(?i)</?(br|p|div|tr|h[1-6]|title|table|ul|ol|hr|pre)\b[^>]*>", "\n", h)
    h = _re.sub(r"<[^>]+>", "", h)
    h = _html.unescape(h)
    h = _re.sub(r"[ \t\r]+", " ", h)
    h = _re.sub(r" *\n *", "\n", h)
    return _re.sub(r"\n{3,}", "\n\n", h).strip()


# ---------------------------------------------------------------- icons (needs the icons/ folder, see IconKit)
_ICON_NAMES = ["python", "edit", "new", "open", "examples", "files", "storage", "settings", "help", "info", "exit",
               "file", "folder", "up", "play", "save", "sound", "check", "trash", "add", "find", "undo", "code", "home",
               "blocks", "package", "runner", "cloud", "globe", "game", "app", "user", "sdcard"]
_icon_cache = {}


def icon_list():
    return list(_ICON_NAMES)


def icon_count():
    return len(_ICON_NAMES)


def icon_name(i):
    return _ICON_NAMES[i]


def icon_image(name, size=24, color=0xFFFFFF):
    if isinstance(name, int):
        name = _ICON_NAMES[name]
    if name not in _ICON_NAMES:
        raise ValueError("unknown icon: %s (see icon_list())" % name)
    key = (name, size, color)
    if key not in _g["images"] and key not in _icon_cache:
        import pygame
        here = os.path.dirname(os.path.abspath(__file__))
        for d in (os.path.join(os.getcwd(), "icons"), os.path.join(here, "icons"), os.path.join(here, "IconKit", "icons")):
            f = os.path.join(d, name + ".png")
            if os.path.isfile(f):
                surf = pygame.transform.smoothscale(pygame.image.load(f).convert_alpha(), (size, size))
                if name != "python" and color >= 0:
                    surf.fill(_rgb(color) + (255,), special_flags=pygame.BLEND_RGBA_MULT)
                _g["images"].append(surf)
                _icon_cache[key] = len(_g["images"]) - 1
                break
        else:
            raise IOError("icons/ folder not found (copy tools/IconKit/icons next to your script)")
    return _icon_cache[key]


def icon_draw(name, x, y, size=24, color=0xFFFFFF):
    gfx_draw_image(icon_image(name, size, color), x, y)


# ---------------------------------------------------------------- 3D / M3G are phone-only
def _phone_only(name):
    def f(*a, **k):
        raise NotImplementedError(name + "() is part of the PY2ME software 3D engine and runs on the phone only")
    return f

for _n in ("g3d_reset g3d_camera g3d_fov g3d_light g3d_cube g3d_box g3d_pyramid g3d_sphere g3d_cylinder g3d_plane "
           "g3d_mesh g3d_load_obj g3d_move g3d_rotate g3d_scale g3d_color g3d_show g3d_remove g3d_axes g3d_render "
           "g3d_project g3d_texture gfx_triangle gfx_oval gfx_new_image gfx_copy_image gfx_target gfx_free_image").split():
    if _n not in globals():
        globals()[_n] = _phone_only(_n)

def m3g_available():
    return False
