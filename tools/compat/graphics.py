# py2me-lib: name=graphics version=1.0 target=py2me subset=yes requires=
# PY2ME subset of the PyS60 "graphics" module: off-screen Image with 2D drawing.
#   img = graphics.Image.new((w, h))      img = graphics.Image.open('hero.png')
#   img.clear(color)   img.line((x1, y1, x2, y2), outline=, width=)   img.rectangle((x1, y1, x2, y2), outline=, fill=)
#   img.ellipse((x1, y1, x2, y2), outline=, fill=)   img.polygon([x1, y1, x2, y2, ...], outline=, fill=)
#   img.point((x, y), outline=)   img.text((x, y), u'text', fill=)   img.blit(other, target=(x, y), source=(x1, y1, x2, y2))
# Colours: 0xRRGGBB or (r, g, b). Not available: masks, scale, resize, getpixel, save, screenshot.
# polygon(fill=...) fills convex shapes only. Draw to the screen with appuifw.Canvas.blit(img).

def _rgb(c):
    if isinstance(c, tuple):
        return (c[0] << 16) | (c[1] << 8) | c[2]
    return c

def _pts(coords):
    if len(coords) > 0 and isinstance(coords[0], tuple):
        return [p[0] for p in coords], [p[1] for p in coords]
    return [coords[i] for i in range(0, len(coords), 2)], [coords[i] for i in range(1, len(coords), 2)]

class Image:
    def __init__(self, image_id, size):
        self.id = image_id          # -1 = the screen
        self.size = size
    def new(size, mode='RGB16'):
        return Image(gfx_new_image(size[0], size[1]), (size[0], size[1]))
    def open(filename):
        src = gfx_load_image(filename)
        if src < 0:
            raise IOError('cannot open image ' + str(filename))
        w = gfx_image_width(src)
        h = gfx_image_height(src)
        return Image(gfx_copy_image(src), (w, h))
    def _use(self, color):
        gfx_target(self.id)
        gfx_color(_rgb(color))
    def _done(self):
        gfx_target(-1)
    def clear(self, color=0xffffff):
        gfx_target(self.id)
        gfx_clear(_rgb(color))
        gfx_target(-1)
    def point(self, coords, outline=0, width=1):
        self._use(outline)
        gfx_pixel(coords[0], coords[1], _rgb(outline))
        self._done()
    def line(self, coords, outline=0, width=1):
        xs, ys = _pts(coords)
        self._use(outline)
        for i in range(len(xs) - 1):
            gfx_line(xs[i], ys[i], xs[i + 1], ys[i + 1])
        self._done()
    def rectangle(self, coords, outline=None, fill=None, width=1):
        x1, y1, x2, y2 = coords if len(coords) == 4 else (coords[0][0], coords[0][1], coords[1][0], coords[1][1])
        w = x2 - x1
        h = y2 - y1
        if fill is not None:
            self._use(fill)
            gfx_rect(x1, y1, w, h, True)
        if outline is not None:
            self._use(outline)
            gfx_rect(x1, y1, w, h, False)
        self._done()
    def ellipse(self, coords, outline=None, fill=None, width=1):
        x1, y1, x2, y2 = coords if len(coords) == 4 else (coords[0][0], coords[0][1], coords[1][0], coords[1][1])
        if fill is not None:
            self._use(fill)
            gfx_oval(x1, y1, x2 - x1, y2 - y1, True)
        if outline is not None:
            self._use(outline)
            gfx_oval(x1, y1, x2 - x1, y2 - y1, False)
        self._done()
    def polygon(self, coords, outline=None, fill=None, width=1):
        xs, ys = _pts(coords)
        n = len(xs)
        if fill is not None and n >= 3:
            self._use(fill)
            for i in range(1, n - 1):
                gfx_triangle(xs[0], ys[0], xs[i], ys[i], xs[i + 1], ys[i + 1])
        if outline is not None or fill is None:
            self._use(outline if outline is not None else 0)
            for i in range(n):
                j = (i + 1) % n
                gfx_line(xs[i], ys[i], xs[j], ys[j])
        self._done()
    def text(self, coords, text, fill=0, font=None):
        self._use(fill)
        gfx_text(str(text), coords[0], coords[1] - gfx_text_height() + 2)    # PyS60: y is the baseline
        self._done()
    def blit(self, image, target=(0, 0), source=None, mask=None, scale=0):
        gfx_target(self.id)
        if source is not None:
            if isinstance(source[0], tuple):
                sx, sy, ex, ey = source[0][0], source[0][1], source[1][0], source[1][1]
            else:
                sx, sy, ex, ey = source
            gfx_clip(target[0], target[1], ex - sx, ey - sy)
            gfx_draw_image(image.id, target[0] - sx, target[1] - sy)
            gfx_clip()
        else:
            gfx_draw_image(image.id, target[0], target[1])
        gfx_target(-1)
    def close(self):
        if self.id >= 0:
            gfx_free_image(self.id)
            self.id = -1
