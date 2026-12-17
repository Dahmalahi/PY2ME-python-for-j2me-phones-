# py2me-lib: name=icons version=1.0 target=py2me subset=yes requires=
# The PY2ME built-in icons, for any script. Icons are white masks tinted with the colour you give.
#   icons.names               list of icon names: 'python', 'edit', 'play', 'sdcard', ...
#   icons.draw('play', x, y, size=24, color=0xFFFFFF)     draw on the screen (game mode)
#   img = icons.image('save', 32, 0x00FF00)                image id for gfx_draw_image / off-screen images
#   icons.gallery(cols=5, size=24)                         draw every icon with its name (to browse them)
# The same functions exist without the module: icon_list(), icon_draw(), icon_image(), icon_name(), icon_count().
names = icon_list()

def count():
    return icon_count()

def draw(name, x, y, size=24, color=0xFFFFFF):
    icon_draw(name, x, y, size, color)

def image(name, size=24, color=0xFFFFFF):
    return icon_image(name, size, color)

def gallery(cols=5, size=24, color=0xFFFFFF, top=4):
    cell = gfx_width() // cols
    for i in range(len(names)):
        x = (i % cols) * cell + (cell - size) // 2
        y = top + (i // cols) * (size + gfx_text_height() + 6)
        icon_draw(names[i], x, y, size, color)
        gfx_color(0x9DB4CC)
        label = names[i][:max(3, cell // 6)]
        gfx_text(label, (i % cols) * cell + (cell - gfx_text_width(label)) // 2, y + size + 1)
