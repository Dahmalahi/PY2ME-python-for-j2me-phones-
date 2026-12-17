# PY2ME IconKit

The PY2ME icon set (33 icons) as a small API you can use in any app.

## In a Java ME app (MIDP 2.0 / CLDC 1.1)
1. Copy `IconKit.java` into your `src/`.
2. Copy the `icons/` folder into your JAR resources, so `/icons/play.png` exists.
3. Use it:
```java
Image ic = IconKit.get("play", 24, 0xFFFFFF);        // name, size in pixels, colour 0xRRGGBB
IconKit.draw(g, "sdcard", 10, 10, 32, 0x4FC3F7);      // draw on a Graphics
String[] all = IconKit.names();                       // every icon name
```
Colour `-1` keeps the original colours (only useful for `python`). Results are cached.

## In a PY2ME script (Python)
```python
icon_draw('play', 10, 10, 32, 0x00FF00)     # game mode: name or number, x, y, size, colour
img = icon_image('save', 24, 0xFFFFFF)      # image id for gfx_draw_image
print(icon_list())                          # all names
import icons
icons.gallery()                             # draws every icon with its name
```

## On a PC (py2me_desktop.py)
`icon_*` work with pygame when the `icons/` folder sits next to the script.

## Names
python, edit, new, open, examples, files, storage, settings, help, info, exit, file, folder, up, play, save,
sound, check, trash, add, find, undo, code, home, blocks, package, runner, cloud, globe, game, app, user, sdcard
