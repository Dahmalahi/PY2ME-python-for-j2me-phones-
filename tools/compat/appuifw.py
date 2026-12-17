# py2me-lib: name=appuifw version=1.1 target=py2me subset=yes requires=e32,graphics,key_codes
# PY2ME subset of the PyS60 "appuifw" module (console version).
#   note / query / popup_menu / selection_list / multi_selection_list: dialogs as text prompts
#   app.title, app.body (Text or Listbox), app.menu, app.exit_key_handler
#   Text, Listbox: console versions; Canvas: needs the PY2ME game screen (see gfx_*)
# Not available: Form, Content_handler, touch input, fonts, real soft keys.

EEventKeyDown = 1
EEventKey = 2
EEventKeyUp = 3

def note(text, type='info', global_=0):
    print('[' + str(type) + '] ' + str(text))

def query(label, type, initial_value=None):
    if type == 'query':
        a = input(str(label) + ' (y/n) ')
        return a.strip().lower().startswith('y')
    s = input(str(label) + ' ')
    if s == '' and initial_value is not None:
        return initial_value
    if type == 'number':
        return int(s)
    if type == 'float':
        return float(s)
    return s

def popup_menu(list, label=''):
    if label:
        print(label)
    for i in range(len(list)):
        item = list[i]
        print(str(i + 1) + ') ' + (item[0] + ' ' + item[1] if isinstance(item, tuple) else str(item)))
    s = input('> ').strip()
    if not s.isdigit():
        return None
    n = int(s) - 1
    return n if 0 <= n < len(list) else None

def selection_list(choices, search_field=0):
    return popup_menu(choices)

def multi_selection_list(choices, style='checkbox', search_field=0):
    for i in range(len(choices)):
        print(str(i + 1) + ') ' + str(choices[i]))
    s = input('numbers separated by spaces > ').split()
    return tuple([int(x) - 1 for x in s if x.isdigit() and 0 < int(x) <= len(choices)])

class Text:
    def __init__(self, text=''):
        self.text = text
        self.style = 0
        self.color = 0
    def add(self, text):
        self.text += text
        print(text, end='')
    def set(self, text):
        self.text = text
        print(text)
    def get(self):
        return self.text
    def clear(self):
        self.text = ''
    def len(self):
        return len(self.text)

class Listbox:
    def __init__(self, items, select_callback=None):
        self._items = items
        self._cb = select_callback
    def current(self):
        return 0
    def set_list(self, items, current=0):
        self._items = items
    def _show(self):
        for i in range(len(self._items)):
            item = self._items[i]
            print(str(i + 1) + ') ' + (item[0] if isinstance(item, tuple) else str(item)))

_KEYMAP = {}

def _init_keymap():
    import key_codes
    k = key_codes
    # Symbian key code -> (PY2ME key number for gfx_key_pressed, scan code)
    _KEYMAP[k.EKeyLeftArrow] = (2, k.EScancodeLeftArrow)
    _KEYMAP[k.EKeyRightArrow] = (5, k.EScancodeRightArrow)
    _KEYMAP[k.EKeyUpArrow] = (1, k.EScancodeUpArrow)
    _KEYMAP[k.EKeyDownArrow] = (6, k.EScancodeDownArrow)
    _KEYMAP[k.EKeySelect] = (8, k.EScancodeSelect)
    _KEYMAP[k.EKeyLeftSoftkey] = (-6, k.EScancodeLeftSoftkey)
    _KEYMAP[k.EKeyRightSoftkey] = (-7, k.EScancodeRightSoftkey)
    _KEYMAP[k.EKeyStar] = (42, k.EScancodeStar)
    _KEYMAP[k.EKeyHash] = (35, k.EScancodeHash)
    for d in range(10):
        _KEYMAP[48 + d] = (48 + d, 48 + d)

class Canvas:
    # A drawing surface that fills the PY2ME game screen. Draw on it directly (line, rectangle,
    # ...) or blit a graphics.Image; call blit() once per frame. Keys: canvas.bind(code, callback)
    # or event_callback(event) with keys 'type', 'keycode', 'scancode', 'modifiers'.
    def __init__(self, redraw_callback=None, event_callback=None, resize_callback=None):
        import graphics
        self._g = graphics
        self.size = (gfx_width(), gfx_height())
        self.redraw_callback = redraw_callback
        self.event_callback = event_callback
        self._binds = {}
        self._down = {}
        self._scr = graphics.Image(-1, self.size)
        if not _KEYMAP:
            _init_keymap()
    def bind(self, key_code, callback, event_code=EEventKey):
        self._binds[key_code] = callback
    def clear(self, color=0xffffff):
        self._scr.clear(color)
    def line(self, coords, outline=0, width=1):
        self._scr.line(coords, outline, width)
    def rectangle(self, coords, outline=None, fill=None, width=1):
        self._scr.rectangle(coords, outline, fill, width)
    def ellipse(self, coords, outline=None, fill=None, width=1):
        self._scr.ellipse(coords, outline, fill, width)
    def polygon(self, coords, outline=None, fill=None, width=1):
        self._scr.polygon(coords, outline, fill, width)
    def point(self, coords, outline=0, width=1):
        self._scr.point(coords, outline, width)
    def text(self, coords, text, fill=0, font=None):
        self._scr.text(coords, text, fill, font)
    def blit(self, image, target=(0, 0), source=None, mask=None, scale=0):
        self._scr.blit(image, target, source)
        self.update()
    def update(self):
        gfx_repaint()
        self._poll()
    def _event(self, etype, kc, sc):
        if self.event_callback is not None:
            self.event_callback({'type': etype, 'keycode': kc, 'scancode': sc, 'modifiers': 0})
    def _poll(self):
        for kc in _KEYMAP:
            jk, sc = _KEYMAP[kc]
            now = gfx_key_pressed(jk)
            was = self._down.get(kc, False)
            if now and not was:
                self._down[kc] = True
                self._event(EEventKeyDown, kc, sc)
                self._event(EEventKey, kc, sc)
                if kc in self._binds:
                    self._binds[kc]()
                if kc == _RIGHT_SOFT and app.exit_key_handler is not None:
                    app.exit_key_handler()
            elif was and not now:
                self._down[kc] = False
                self._event(EEventKeyUp, kc, sc)

_RIGHT_SOFT = 63555

class _App:
    def __init__(self):
        self.title = u'PY2ME'
        self.body = None
        self.menu = []
        self.exit_key_handler = None
        self.screen = 'normal'
        self.focus = None
    def set_exit(self):
        if self.exit_key_handler is not None:
            self.exit_key_handler()
    def exit_key(self):
        self.set_exit()

app = _App()

def run_loop(lock):
    # one-thread "event loop" used by e32.Ao_lock.wait()
    while not lock.signalled:
        print('== ' + str(app.title) + ' ==')
        body = app.body
        if isinstance(body, Canvas):
            while not lock.signalled:
                if body.redraw_callback is not None:
                    body.redraw_callback((0, 0, body.size[0], body.size[1]))
                body.update()
            return
        if isinstance(body, Listbox):
            body._show()
            s = input('number, m = menu, 0 = exit > ').strip()
            if s == '0':
                app.set_exit()
                if not lock.signalled:
                    break
            elif s == 'm':
                _menu()
            elif s.isdigit() and 0 < int(s) <= len(body._items) and body._cb is not None:
                body._cb()
        else:
            s = input('m = menu, 0 = exit > ').strip()
            if s == '0':
                app.set_exit()
                if not lock.signalled:
                    break
            elif s == 'm':
                _menu()

def _menu():
    items = app.menu
    if not items:
        return
    for i in range(len(items)):
        print(str(i + 1) + ') ' + str(items[i][0]))
    s = input('> ').strip()
    if s.isdigit() and 0 < int(s) <= len(items):
        cb = items[int(s) - 1][1]
        if callable(cb):
            cb()
