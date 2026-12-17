# PY2ME Documentation

*Python 3 for J2ME phones - version 3.1.2*

DASH ANIMATION V2 - 2026-12-14

---

## About this document

This is the complete PY2ME course in one file: install the app, learn the editor, write Python, use files and the SD card, make games and play sound. It matches PY2ME 3.1.2 (MIDP 2.0 / CLDC 1.1). The same text is on the official website.

> Parts of this release (3D, big integers, generators, libraries, Py2Runner) were written without a physical test phone: report anything odd on the forum.

## Contents

1. Lesson 1 - Install and first run
2. Lesson 2 - The home screen and the keys
3. Lesson 3 - The code editor
4. Lesson 4 - Python basics in PY2ME
5. Lesson 5 - Running scripts, console and input()
6. Lesson 6 - Storage folder and files
7. Lesson 7 - Your own modules and packages
8. Lesson 8 - Game canvas: gfx functions
9. Lesson 9 - The mini-pygame
10. Lesson 10 - Sound and music
11. Lesson 11 - Limits, errors and tips
12. Lesson 12 - Code with blocks
13. Lesson 13 - Pack, share and test apps
14. Lesson 14 - Libraries
15. Lesson 15 - Big integers and generators
16. Lesson 16 - 3D
17. Lesson 17 - PyS60 names
18. Lesson 18 - Web access
19. Lesson 19 - The icons API
20. Lesson 20 - The website and the offline copy
21. API reference
22. Frequently asked questions
23. Credits and licences


## Lesson 1 - Install and first run

*What your phone needs, how to install PY2ME, and your first script.*

### What you need

- A Java phone with **MIDP 2.0** and **CLDC 1.1** (most Nokia, Sony Ericsson, Samsung and Motorola Java phones from about 2005 on).
- Optional **JSR-75** (file access): lets you save scripts, read the SD card and load your own modules.
- Optional **JSR-135** (media): lets you play sound and music.
- Any screen size. 240x320 is the best fit; games scale to the screen.

### Install

1. Get the `.jar` file from the download page. If you also have a `.jad`, keep both in the same folder.
2. Put it on the phone: USB cable, Bluetooth, memory card, or download it straight with the phone browser.
3. Open the file from the phone file manager and accept the installation.
4. On the first start the phone may ask for permission to use files or media. Choose **Allow** (or **Ask every time**): without it, saving files and sound will not work.

### First run

The app opens on the **home screen**. Choose **Editor**, then press the left soft key (**Run**). You will see the output on a console page.


**Example:** `hello.py`

```python
print("Hello from PY2ME!")
name = input("Your name? ")
print("Nice to meet you,", name)
```


> Press **5** (or tap the code) to edit the script in the phone's text box. See the editor lesson.

### If it does not start

- Check that your phone supports MIDP 2.0 and CLDC 1.1 in its specifications.
- Free some memory: close other Java apps.
- Installing from a `.jad`? Make sure the `.jar` has the exact name written in the `.jad`.


## Lesson 2 - The home screen and the keys

*Menus, soft keys, touch and the animated icons.*

### The page shape

Every screen has the same shape: a **blue header** (Python logo, title, small info text), the **body**, and a **footer** with two soft-key labels and sometimes a hint in the middle. Colours are the Python ones: blue, yellow and white.

### Home screen

| Entry | What it does |
|---|---|
| Editor | Back to your current script |
| New script | Start an empty script |
| Open script | Scripts in the storage folder (press `*` to delete one) |
| Examples | Ready-made programs: maths, classes, files, games, sound, 3D, big numbers |
| Code with blocks | Build a program from blocks (Lesson 12) |
| Pack app (.p2c) | Choose a project, check it and bundle it in one file (Lesson 13) |
| Py2Runner | Test apps and games: phone files or online (Lesson 13) |
| Updates & libraries | New versions, news, library manager (Lessons 14, 20) |
| Files (browser) | Browse the SD card and phone memory, open text files |
| Storage folder | Choose where scripts, modules, images and sounds live |
| Settings | Indent width, game frame rate, update feed, proxy |
| Help & limits | A summary, and the sound formats your phone reports |
| About | Version and free memory |
| Exit | Close PY2ME |

### Keys and touch

- **Up / Down** move the selection, **5** (or the left soft key) opens it, the **right soft key** goes back or opens options.
- On a touch screen: tap a row, drag to scroll, tap the footer for the soft keys.
- Icons drop in and bounce when a page opens, the selected icon pops inside a yellow circle and a tap sends a ripple across the row. The animation lasts under a second and then the screen is idle, so it costs no battery.

### Spinner card

Slow jobs (reading a folder, saving, opening a file) show a small card with a spinner over the page. Wait for it to finish.


## Lesson 3 - The code editor

*Syntax colours, editing with the native text box, and the editor menu.*

### Reading the code

The editor draws your program with **colours**: keywords yellow, built-in functions light blue, strings pale yellow, numbers blue, comments grey. It shows **line numbers** and a highlighted **cursor line**.

### Editing

**Press 5, or tap the code (touch screens), to open the phone's own text box** with the whole program. Type, then choose **Done** to bring the text back, or **Cancel**. This works with any keyboard, T9, or touch keyboard.

> If the script is too long for the phone's text box, you will be told. Use **Edit this line** from the menu, or split your script into modules.

### Moving

| Key | Action |
|---|---|
| Up / Down | Previous / next line |
| Left / Right | Previous / next column |
| 1 / 7 | Page up / page down |
| 9 / 3 | Start / end of the line |
| 5 | Edit in the text box |
| `#` | Run the script |
| `*` or right soft key | Editor menu |

On touch screens, drag to scroll the code in any direction.

### The editor menu

| Item | What it does |
|---|---|
| Edit code / Edit this line | Text box for the whole program or for the cursor line |
| Run | Runs the script (console, or the game canvas for graphics) |
| Save / Save As | Writes into the storage folder; a name can also be a full path |
| Insert snippet | Adds a ready-made piece of code at the cursor line |
| Find / Replace | Replace all, or count matches |
| Check syntax | Shows the error and moves the cursor to the bad line |
| Indent / Unindent / Comment | Work on the cursor line |
| Duplicate / Delete line, Go to line | Line tools |
| Undo last edit | Reverts the last tool or text-box change |
| Home menu | Back to the home screen |

### Saving

**Save As** asks for a name such as `game.py` or `games/snake.py`. Folders are created for you. Unsaved changes are protected: PY2ME asks before throwing them away.


## Lesson 4 - Python basics in PY2ME

*What the interpreter understands, with small programs.*

PY2ME runs a large subset of **Python 3**: a real lexer, parser and evaluator inside your phone.

### Data

- `int` (any size: big integers, Lesson 15), `float`, `bool`, `str`, `None`
- `list`, `tuple`, `dict`, `set`, `range`


**Example:** `basics.py`

```python
# numbers, text, lists and dicts
n = 7
print(n * 6, n / 2, n // 2, n % 2, 2 ** 10)
text = "PY2ME"
print(text.lower(), text[1:3], len(text))
fruits = ["apple", "pear", "plum"]
fruits.append("fig")
for i, f in enumerate(fruits):
    print(i, f.upper())
ages = {"Ann": 31, "Bob": 27}
ages["Cy"] = 40
for name in sorted(ages):
    print(f"{name} is {ages[name]}")
print([x * x for x in range(6) if x % 2 == 0])
```


### Control flow

`if / elif / else`, `while`, `for` (with `else`), `break`, `continue`, `try / except / else / finally`, `raise`, `assert`, `with`, `del`, `global`, `nonlocal`.

### Functions and classes

Functions have default values, `*args`, `**kwargs`, closures and decorators; `lambda` works. Recursion goes 100 levels deep. Classes support inheritance, `super()` and the usual special methods (`__init__`, `__str__`, `__repr__`, `__eq__`, `__lt__`, `__add__`, `__len__`, `__getitem__`, `__setitem__`, `__contains__`, `__call__`).


**Example:** `classes.py`

```python
class Animal:
    def __init__(self, name):
        self.name = name

    def speak(self):
        return self.name + " makes a sound"

class Dog(Animal):
    def speak(self):
        return self.name + " says woof"

for a in [Animal("Thing"), Dog("Rex")]:
    print(a.speak())
```


### Errors


**Example:** `errors.py`

```python
def safe_div(a, b):
    try:
        return a / b
    except ZeroDivisionError:
        print("cannot divide by zero")
        return None
    finally:
        print("done", a, b)

print(safe_div(10, 4))
print(safe_div(1, 0))
```


### Handy features

- List, set and dict comprehensions, slicing, star-unpacking, chained comparisons, `a if c else b`.
- f-strings with formats (`f"{x:.2f}"`), `%` formatting, `str.format`, `format()`.
- Built-ins: `print input len range abs min max sum round pow divmod sorted reversed enumerate zip map filter all any chr ord hex bin oct repr isinstance issubclass hasattr getattr setattr callable id hash iter next vars dir format int float str bool list tuple dict set frozenset type`.
- Modules: `math`, `random`, `time` (`time.sleep` can be stopped), `sys`, `os`, `pygame`, and the built-in subsets of Lesson 14 (`re`, `json`, `datetime`, `collections`, `itertools`, `hashlib`, `csv`...).
- Lazy generators with `yield` (endless ones work), the walrus `:=`, keyword-only arguments, Python 2 `print x` and `except E, e` for old scripts.

### Not supported

OpenGL ES, `dataclasses`, `async`, `match`, lazy generator *expressions* (`(x for x in ...)` is built at once: write a generator function for an endless one), and the parts of the standard library that are not among the subsets of Lesson 14.

> **Warning:** Phones are slow. Avoid huge loops, keep numbers as `int`, and in games call `gfx_repaint()` once per frame.


## Lesson 5 - Running scripts, console and input()

*Console or game canvas, stopping a script, reading errors.*

### Two ways to run

When you press **Run**, PY2ME looks at your code:

- If it uses a `gfx_*` function or imports `pygame`, it opens the **full-screen game canvas** (see graphics and pygame).
- Otherwise it runs in the **console**: a text page where `print()` writes.

### The console

- The footer shows **Stop** (left) and **Editor** (right).
- The page follows new output. Scroll up with the keys or by dragging; scroll back to the bottom to follow again.
- The console keeps the last few thousand characters, so print less in long loops.

### input()

`input("question")` opens the phone's text box. Choose **OK** to answer or **Stop script** to end the program.


**Example:** `hello.py`

```python
print("Hello from PY2ME!")
name = input("Your name? ")
print("Nice to meet you,", name)
```


### Errors

Errors are shown with their type and **line number**, for example `NameError ... line 4`. Use **Check syntax** in the editor menu to jump to a syntax error before running.

### Stopping

Console: press **Stop**. Game canvas: use the phone's back/soft key shown on screen. `time.sleep()` and `gfx_repaint()` check for a stop request, so a loop that calls them can always be stopped.


## Lesson 6 - Storage folder and files

*Where files live, reading and writing, open(), os, the SD card.*

### The storage folder

Scripts, your modules, images and sounds are read from the **storage folder**. By default it is a `Python/` folder on the memory card (or phone memory). **You choose it**: Menu > **Storage folder**, then type any folder such as `file:///e:/py2me/` (or just `e:/py2me`), pick a memory from **Memories...**, **Browse...** for it, or **Auto-detect**. The choice is remembered. A script can do the same with `fs_set_root("e:/py2me")`.

### Paths

- **Relative**: `saves/game.txt` is inside the storage folder. Folders are created when you write. `..` is refused.
- **Absolute**: `e:/music/song.mid` or `file:///e:/pics/a.png` reaches any file on any memory, so scripts can use the whole SD card.

### Functions

| Function | What it does |
|---|---|
| `file_read(n)`, `file_write(n, s)`, `file_append(n, s)` | Text files |
| `file_delete(n)`, `file_exists(n)`, `file_list()`, `storage_info()` | Manage files |
| `file_read_bytes(n, offset, count)` | Bytes as a list of 0..255 (read big files in slices) |
| `file_write_bytes(n, data, append)` | Write bytes |
| `file_listdir(path)` | Names in a folder, sub-folders end with `/` |
| `file_isdir(p)`, `file_size(p)`, `file_mkdir(p)`, `file_rename(p, new)` | Folders and info |
| `fs_root()`, `fs_roots()`, `fs_set_root(url)` | Read, list or change the storage folder |

> Writing a name with no extension adds `.py`. Reading, deleting and testing take the exact file first, then `NAME.py`.


**Example:** `notes_io.py`

```python
name = "notes.txt"
print(file_write(name, "first line"))
file_append(name, "second line")
print(file_read(name))
print("exists:", file_exists(name))
print("scripts:", file_list())
print(storage_info())
```


### open() and with

`open(name, mode)` supports `r w a x`, plus `b` for binary (a list of ints) and `+`. Methods: `read readline readlines write writelines seek tell truncate`, and you can loop over a file. Changes are saved by `flush()`, `close()` or `with`.


**Example:** `files_demo.py`

```python
# Storage folder: where scripts, modules, images and sounds are read from.
print("storage folder:", fs_root())
print("memories:", fs_roots())
file_mkdir("demo")
with open("demo/hello.txt", "w") as f:
    f.write("line 1\nline 2\n")
for line in open("demo/hello.txt"):
    print(line.strip())
print("size:", file_size("demo/hello.txt"), "bytes")
print("demo has:", file_listdir("demo"))
# Any memory: use an absolute path, e.g.  print(file_listdir("e:/"))
# Change the folder for good: Menu > Storage folder  (or fs_set_root("e:/py2me"))
```


### os and os.path


**Example:** `os_demo.py`

```python
import os
print("folder:", os.getcwd())
os.makedirs("data/logs")
with open("data/logs/a.txt", "w") as f:
    f.write("hello\n")
print(os.listdir("data/logs"))
print(os.path.exists("data/logs/a.txt"), os.path.getsize("data/logs/a.txt"))
print(os.path.splitext("photo.png"), os.path.join("data", "logs", "a.txt"))
os.remove("data/logs/a.txt")
os.rmdir("data/logs")
```


### Bytes


**Example:** `bytes_demo.py`

```python
# Binary files are lists of ints 0..255
file_write_bytes("blob.bin", [72, 101, 108, 108, 111])
print(file_size("blob.bin"))
print(file_read_bytes("blob.bin"))
print(file_read_bytes("blob.bin", 1, 3))      # offset 1, 3 bytes
with open("blob.bin", "rb") as f:
    data = f.read()
print(data)
```


### The file browser

Menu > **Files** lists every memory. Open text files (`.py .txt .md .json .csv`...) in the editor and save them back in place; create, rename and delete files and folders; and use the folder you are in as the storage folder.


## Lesson 7 - Your own modules and packages

*Import your own files, packages, sys.path, extending pygame.*

### Import from files

`import name` first looks in the built-in modules, then for **`name.py`** or **`name/__init__.py`** in:

1. the storage folder,
2. its `modules/` folder,
3. its `lib/` folder,
4. every folder in `sys.path`.


**Example:** `own_module.py`

```python
# Write a module to the storage folder, then import it like any Python file.
file_write("mylib.py", "def double(x):\n    return x * 2\n\nGREETING = 'hello from mylib'\n")
import mylib
print(mylib.GREETING, mylib.double(21))
# Modules are searched in: the storage folder, modules/, lib/ and sys.path
#   import sys; sys.path.append('e:/mylibs')
# Packages work too: mypkg/__init__.py, mypkg/util.py -> import mypkg.util
```


### Extra folders

```python
import sys
sys.path.append("e:/mylibs")
import tools
```

### Packages and relative imports

Dotted imports work (`import shapes.area`, `from shapes.area import square`). Inside a package you can use relative imports: `from . import x`, `from .area import square`, `from ..other import y`.


**Example:** `package_demo.py`

```python
# A package: a folder with __init__.py. Relative imports work inside it.
file_mkdir("shapes")
file_write("shapes/__init__.py", "from .area import square\n")
file_write("shapes/area.py", "def square(x):\n    return x * x\n")
import shapes
print(shapes.square(7))
```


> The main script is not part of a package, so use normal (absolute) imports there.

### Add to the mini-pygame

Because the storage folder is searched for dotted names too, you can drop `pygame/extra.py` into it and `import pygame.extra` will find it. That is how you add missing pieces without touching the app.

### Good to know

- Each module runs once; a second `import` reuses it.
- Circular imports see a partly-filled module.
- A syntax error inside a module is reported with the module name and line.
- A module gets `__name__` (its name) and `__package__`. The main script has `__name__ == "__main__"`.


## Lesson 8 - Game canvas: gfx functions

*Draw shapes, text and images, read keys and touch.*

Scripts that call a `gfx_*` function open a full-screen canvas automatically when you press **Run**.

### Drawing

| Function | What it does |
|---|---|
| `gfx_width()`, `gfx_height()` | Screen size |
| `gfx_clear(color)` | Fill the screen (default black) |
| `gfx_color(0xRRGGBB)` or `gfx_color(r, g, b)` | Current colour |
| `gfx_rect(x, y, w, h, fill=True)` | Rectangle |
| `gfx_circle(x, y, r, fill=True)` | Circle |
| `gfx_line(x1, y1, x2, y2)` | Line |
| `gfx_text(s, x, y)` | Text; `gfx_text_width(s)` and `gfx_text_height()` measure it |
| `gfx_pixel(x, y, color)` | One pixel |
| `gfx_clip(x, y, w, h)` | Limit drawing; `gfx_clip()` resets |
| `gfx_load_image(path)` | Returns an image id, or -1 |
| `gfx_draw_image(id, x, y)` | Draw it; `gfx_image_width(id)` / `gfx_image_height(id)` |
| `gfx_repaint()` | Show the frame. Call it once per frame |


**Example:** `bouncing.py`

```python
# Game: press Run
W = gfx_width()
H = gfx_height()
x, y = W // 2, H // 2
vx, vy = 3, 2
r = 10
while True:
    x += vx
    y += vy
    if x < r or x > W - r:
        vx = -vx
    if y < r or y > H - r:
        vy = -vy
    gfx_clear(0x000000)
    gfx_color(0xFF4040)
    gfx_circle(x, y, r)
    gfx_color(0xFFFFFF)
    gfx_text("Bouncing ball", 4, 4)
    gfx_repaint()
```


### Keys

- `gfx_key_pressed(Canvas.LEFT)` is true while that key is down. Constants: `Canvas.UP DOWN LEFT RIGHT FIRE` and `Canvas.KEY_NUM0` to `KEY_NUM9`.
- `gfx_key_held(GameCanvas.LEFT_PRESSED)` and `gfx_key_state()` use the game-key bit masks.


**Example:** `keys_demo.py`

```python
# Move a square with the arrow keys (or 2 4 6 8)
W = gfx_width()
H = gfx_height()
x = W // 2
y = H // 2
while True:
    if gfx_key_pressed(Canvas.LEFT):
        x -= 3
    if gfx_key_pressed(Canvas.RIGHT):
        x += 3
    if gfx_key_pressed(Canvas.UP):
        y -= 3
    if gfx_key_pressed(Canvas.DOWN):
        y += 3
    gfx_clear(0x102030)
    gfx_color(0xFFD43B)
    gfx_rect(x - 6, y - 6, 12, 12)
    gfx_color(255, 255, 255)
    gfx_text("Arrows move", 4, 4)
    gfx_repaint()
```


### Touch

`gfx_pointer_pressed()`, `gfx_pointer_x()` and `gfx_pointer_y()` give the finger.


**Example:** `touch_demo.py`

```python
# Touch screens: draw where you tap
W = gfx_width()
H = gfx_height()
gfx_clear(0x000000)
while True:
    if gfx_pointer_pressed():
        gfx_color(0x306998)
        gfx_circle(gfx_pointer_x(), gfx_pointer_y(), 6)
    gfx_color(0xFFFFFF)
    gfx_text("Touch to draw", 4, 4)
    gfx_repaint()
```


### Images

`gfx_load_image("/hero.png")` reads the JAR first. Any other name is read from the storage folder, or from an absolute path, and then from the JAR.


**Example:** `image_demo.py`

```python
# Put hero.png in the storage folder (or use a full path such as "e:/pics/hero.png")
img = gfx_load_image("hero.png")
W = gfx_width()
H = gfx_height()
while True:
    gfx_clear(0x000000)
    if img < 0:
        gfx_color(0xFF4040)
        gfx_text("hero.png not found", 4, 4)
    else:
        gfx_draw_image(img, (W - gfx_image_width(img)) // 2, (H - gfx_image_height(img)) // 2)
    gfx_repaint()
```


### A bigger game


**Example:** `snake.py`

```python
# Game: press Run. Arrow keys steer.
import random
CELL = 8
W = gfx_width() // CELL
H = gfx_height() // CELL

def new_food(snake):
    while True:
        f = (random.randint(0, W - 1), random.randint(0, H - 1))
        if f not in snake:
            return f

snake = [(W // 2, H // 2)]
dx, dy = 1, 0
food = new_food(snake)
score = 0
tick = 0
while True:
    if gfx_key_pressed(Canvas.LEFT) and dx == 0:
        dx, dy = -1, 0
    elif gfx_key_pressed(Canvas.RIGHT) and dx == 0:
        dx, dy = 1, 0
    elif gfx_key_pressed(Canvas.UP) and dy == 0:
        dx, dy = 0, -1
    elif gfx_key_pressed(Canvas.DOWN) and dy == 0:
        dx, dy = 0, 1
    tick += 1
    if tick % 3 == 0:
        head = ((snake[0][0] + dx) % W, (snake[0][1] + dy) % H)
        if head in snake:
            snake = [(W // 2, H // 2)]
            score = 0
            dx, dy = 1, 0
        else:
            snake.insert(0, head)
            if head == food:
                score += 1
                food = new_food(snake)
            else:
                snake.pop()
    gfx_clear(0x000000)
    gfx_color(0x00FF00)
    for cx, cy in snake:
        gfx_rect(cx * CELL, cy * CELL, CELL - 1, CELL - 1)
    gfx_color(0xFF3030)
    gfx_rect(food[0] * CELL, food[1] * CELL, CELL - 1, CELL - 1)
    gfx_color(0xFFFFFF)
    gfx_text("Score " + str(score), 2, 2)
    gfx_repaint()
```



## Lesson 9 - The mini-pygame

*Run common pygame games on a phone.*

`import pygame` gives a small version of pygame written in Python on top of the canvas. Run opens the game canvas automatically.

### Supported

- `init`, `quit`, `display.set_mode / flip / update / get_surface`
- `Surface` (`fill`, `blit`, `get_rect`, `copy`), `Rect` (all the usual attributes and `move`, `inflate`, `clamp`, `union`, `colliderect`, `collidepoint`...)
- `draw.rect / circle / line / lines / polygon / ellipse`
- `font.SysFont / Font` and `render`
- `image.load` (storage folder, absolute path or JAR)
- `event.get / poll / pump`, `key.get_pressed`, `mouse.get_pos / get_pressed` (touch)
- `time.Clock / delay / get_ticks`
- `sprite.Sprite / Group`, `spritecollide`, `groupcollide`
- `math.Vector2`, `transform.scale` (vector shapes), `locals`, and `mixer` (see sound)


**Example:** `pygame_breakout.py`

```python
# Uses the mini-pygame layer; press Run. Left/Right (or 4/6) move the paddle.
import pygame
pygame.init()
screen = pygame.display.set_mode((240, 320))
clock = pygame.time.Clock()
font = pygame.font.SysFont(None, 18)
player = pygame.Rect(100, 296, 40, 10)
ball = pygame.Rect(116, 160, 10, 10)
vx, vy = 3, -3
score = 0
running = True
while running:
    for event in pygame.event.get():
        if event.type == pygame.QUIT:
            running = False
    keys = pygame.key.get_pressed()
    if keys[pygame.K_LEFT]:
        player.x -= 5
    if keys[pygame.K_RIGHT]:
        player.x += 5
    player.clamp_ip(screen.get_rect())
    ball.x += vx
    ball.y += vy
    if ball.left < 0 or ball.right > 240:
        vx = -vx
    if ball.top < 0:
        vy = -vy
    if ball.colliderect(player):
        vy = -abs(vy)
        score += 1
    if ball.top > 320:
        ball.center = (120, 160)
        score = 0
    screen.fill((10, 10, 30))
    pygame.draw.rect(screen, (240, 240, 240), player)
    pygame.draw.circle(screen, (255, 80, 80), ball.center, 5)
    screen.blit(font.render("Score " + str(score), True, (255, 255, 255)), (4, 4))
    pygame.display.flip()
    clock.tick(30)
pygame.quit()
```


### Screen size

The size you ask for is scaled to the phone: a 640x480 game runs on 240x320, and circles use the smaller scale factor.

### Keys

Arrows or `2 4 6 8` give `K_UP K_LEFT K_RIGHT K_DOWN`. The centre key or `5` gives `K_SPACE` and `K_RETURN`. Digits give `K_0` to `K_9`. Most phones have no letter keys, so letters never arrive.

### Not supported

Per-pixel access (`get_at`), alpha blending, rotating or resizing images, `subsurface`, `Mask`, `joystick`.


## Lesson 10 - Sound and music

*snd functions, pygame.mixer, formats and troubleshooting.*

Sound uses the phone's media engine (JSR-135). A sound can come from the **storage folder**, an **absolute path**, or the **JAR**.

### Functions

| Function | What it does |
|---|---|
| `snd_load(path)` | Returns an id, or -1 (then `snd_error()` tells why) |
| `snd_play(id, loops)` | 0 = once, 3 = three more times, -1 = forever |
| `snd_stop(id)`, `snd_pause(id)`, `snd_resume(id)` | Control |
| `snd_volume(id, 0..100)` | Volume |
| `snd_busy(id)` | True while playing |
| `snd_free(id)`, `snd_stop_all()` | Release |
| `snd_formats()` | The content types this phone can play |

Up to 12 sounds can be open at once. All sounds are freed when the script ends.


**Example:** `sound_demo.py`

```python
# Put beep.wav in the storage folder, or use a full path such as "e:/music/song.mid"
print("This phone plays:", snd_formats())
s = snd_load("beep.wav")
if s < 0:
    print("cannot load:", snd_error())
else:
    snd_volume(s, 80)
    snd_play(s)               # snd_play(s, -1) loops forever
    import time
    while snd_busy(s):
        time.sleep(0.2)
    snd_free(s)
    print("finished")
```


### With pygame

`pygame.mixer.Sound(file)` with `play(loops)`, `stop`, `set_volume`, `get_busy`; `mixer.Channel`; and `mixer.music.load / play / stop / pause / unpause / set_volume / get_busy`.


**Example:** `sound_pygame.py`

```python
# Put a sound in the storage folder, or use a full path such as "e:/music/song.mid".
import pygame
pygame.init()
screen = pygame.display.set_mode((240, 320))
font = pygame.font.SysFont(None, 18)
NAME = "beep.wav"
try:
    snd = pygame.mixer.Sound(NAME)
    msg = "Loaded " + NAME
except pygame.error:
    snd = None
    msg = "Cannot load " + NAME
clock = pygame.time.Clock()
running = True
while running:
    for event in pygame.event.get():
        if event.type == pygame.QUIT:
            running = False
        elif event.type == pygame.KEYDOWN and event.key == pygame.K_SPACE and snd:
            snd.play()
    screen.fill((10, 10, 30))
    screen.blit(font.render(msg, True, (255, 255, 255)), (4, 4))
    screen.blit(font.render("Press OK to play", True, (200, 200, 200)), (4, 24))
    pygame.display.flip()
    clock.tick(20)
```


### Formats

Which formats play depends on the phone: usually MIDI, WAV, AMR, MP3 or AAC. PY2ME also looks at the first bytes of the file, so a wrong extension still works. **Menu > Help & limits** lists what your phone reports.

### If nothing plays

- Print `snd_error()` and `snd_formats()`.
- Check the file path and that the file is really in the storage folder.
- Try a small `.mid` or `.wav` first.
- Raise the phone's media volume and check silent mode.
- Raw sample buffers are not supported: use files.


## Lesson 11 - Limits, errors and tips

*Common problems and how to fix them.*

### Limits

- Integers have no size limit, but huge ones are slow: a result over about 100000 digits is refused.
- Generators are lazy; at most 48 unfinished generators at once.
- The standard library is covered by subsets (Lesson 14), not complete. No OpenGL ES, `dataclasses`, `async` or `match`.
- 3D is software 3D (Lesson 16): about 3000 triangles per frame.
- Binary files are Python lists of ints: read big files in slices.
- Audio formats depend on the phone; raw buffers are not supported.
- File access needs JSR-75; sound needs JSR-135.
- The phone's text box has a size limit that varies by model.

### Common errors

| Message | Meaning and fix |
|---|---|
| `NameError` | The name does not exist: check spelling and that it is defined before use |
| `SyntaxError ... line N` | Use **Check syntax** in the editor menu |
| `ImportError: No module named` | Put `name.py` in the storage folder, `modules/` or `lib/` |
| `IOError cannot read` | Wrong path, or the storage folder is not the one you think: print `fs_root()` |
| `RuntimeError: gfx_ functions need the game canvas` | Press **Run** from the editor: scripts using gfx open the canvas |
| `RuntimeError: sound is not available` | The phone has no JSR-135 |
| `OverflowError` | A result was too big (over about 100000 digits), or a function needed a 64-bit number |

### Speed tips

- Keep loops short; do heavy work once, not every frame.
- Call `gfx_repaint()` once per frame.
- Use integers (`//`) instead of floats when you can.
- Load images and sounds before the main loop.

### Where to get help

Read the API reference, follow the course, try the quiz, and look at the examples inside the app (Menu > Examples). New versions are on the download page.


## Lesson 12 - Code with blocks

*Build a program by choosing blocks. No typing of code.*

Blocks are for people who do not want to type Python, and for quick experiments. You build a list of blocks; PY2ME turns it into a real Python program that you can run, read, edit and pack. The same blocks exist on the website (Code with blocks page), and the two use the same file format, `.p2b`.

### Open it

Menu > **Code with blocks**. The screen shows your blocks, indented like Python. Press a block to edit, move or delete it. The last rows are actions: **+ Add block**, **Run**, **See the Python code**, **Save blocks (.p2b)**, **Open blocks (.p2b)**, **Pack as app (.p2c)**, **New**. The `*` key deletes the selected block and `#` runs the program.

### The kinds of block

| Kind | Blocks | Becomes |
|---|---|---|
| Talk & ask | `say`, `ask` | `print(...)`, `input(...)` |
| Variables & lists | `set`, `change`, `random`, `list`, `add` | `x = ...`, `x += ...`, `random.randint`, `[]`, `.append` |
| Control | `repeat`, `forever`, `if`, `else`, `while`, `until`, `for each`, `stop`, `wait`, `end` | `for _ in range(n):`, `while True:`, `if`, ... |
| Functions | `define`, `run` | `def name():` and `name()` |
| Game screen (2D) | `clear`, `pen colour`, `box`, `circle`, `write`, `show frame` | `gfx_clear`, `gfx_color`, `gfx_rect`, `gfx_circle`, `gfx_text`, `gfx_repaint` |
| Advanced | `python line`, `note` | any line of Python, a comment |

Blocks that hold other blocks (`repeat`, `forever`, `if`, `while`, `until`, `for each`, `define`) are closed by an `end` block. `else` switches an `if` to its other branch.

### Text and numbers in blocks

- In **text** blocks (`say`, `ask`, `write`) type plain text. `{name}` puts the value of the variable `name` inside the text: `Hi {name}!`.
- In **number and condition** blocks type Python: `score + 1`, `x > 5`, `answer == "yes"`.

### Example: guess the number

Blocks (shown the way the editor shows them):

```
random secret = random 1..10
set tries = 0
ask "Guess a number 1-10" -> g
repeat 3 times [
  change tries by 1
  if g == str(secret) [
    say "You win in {tries} tries!"
    stop loop
  ] else [
    say "No, try again"
    ask "Again?" -> g
  ]
]
say "The number was {secret}"
```

Python generated:

```python
import random

secret = random.randint(1, 10)
tries = 0
g = input("Guess a number 1-10 ")
for _ in range(3):
    tries += 1
    if g == str(secret):
        print(f"You win in {tries} tries!")
        break
    else:
        print("No, try again")
        g = input("Again? ")
print(f"The number was {secret}")
```

### Go further

- **See the Python code** shows what the blocks make. **Edit** copies it into the editor, where you can change it (it no longer follows the blocks).
- **Pack as app (.p2c)** saves the blocks and opens the packager: the blocks become Python, and the `.p2b` file is kept inside the package so you can open it in blocks again later.
- On the website, pick a block from the coloured palette, fill its labelled fields and choose where it goes; download the `.py` or the `.p2b`, then copy it to your phone.

> **Tip:** Game blocks only work in game mode: a program that uses `clear`, `box` or `show frame` opens the game screen when you press Run.

## Lesson 13 - Pack, share and test apps

*Turn your work into one file, run other people's apps safely.*

### Why package?

A game is often several files: the main script, modules it imports, images, sounds, level files. A **.p2c** package puts all of them in **one file**, checked for syntax errors, that another PY2ME phone can run. You share one file instead of ten.

A `.p2c` is PY2ME's own format. It is **not** CPython `.pyc` bytecode (which only works with one Python version and cannot run on a phone).

### Pack an app

Menu > **Pack app (.p2c)**. In step 1 choose **what to pack**:

- the code in the editor,
- any `.py` or `.p2b` (blocks) file in the storage folder,
- or a **project folder**: `projects/NAME/`, or any folder that contains `main.py`. The folder becomes the root of the package, so imports and files work the same way as when you tested.

In step 2 fill in the name, author, version, the type (**App** or **Game**), whether to remove comments, whether to include the `assets/` folder, and any **extra files or folders** (`data.txt, levels/`).

What goes into the package:

1. Your main script and every module it imports (from the project folder, `modules/` and `lib/`). A file with a **syntax error stops the packing** and shows the file and line.
2. **Assets**: every file whose name appears as text in your code (`"hero.png"`, `"levels/1.txt"`), the `assets/` folder, and your extra files. Images, sounds, text and data files all work. Limit: about 3 MB.
3. Not packed: files named with a calculated name (`"level" + str(n) + ".txt"`: put them in `assets/` or list them as extras), absolute paths, and Java classes (a phone cannot load new Java code).

The result is `apps/NAME.p2c`.

### Run any app: Py2Runner

Menu > **Py2Runner** tests an app or game written by somebody else:

- **Browse this phone (JSR-75)**: any folder of the memory card or phone memory; opens `.p2c`, `.py` and `.p2b`.
- **My apps**: the `apps/` folder.
- **Online apps / Online games**: the catalogue of the PY2ME website; a download is saved in `apps/online/` and opens at once.

### The sandbox

Py2Runner runs the app in a **sandbox**. The app can only write inside `sandbox/NAME/` of your storage folder; absolute paths and changing the storage folder are refused. Its assets are copied there before it starts, so `file_read`, `open()`, `gfx_load_image`, `snd_load` and `pygame.image.load` find them under the same names. This protects your files from an app you do not know. It does not stop an app from using the network or the screen, so only run apps from people you trust.

### Publish

On the website, sign in and use **Apps & games**: upload your `.p2c` (or paste its content). An administrator approves it; then it appears in Py2Runner > Online apps / games for everybody.

### Desktop tool

`tools/p2c_tool.py` (Python 3 on a PC) packs, unpacks and runs `.p2c` files:

```
python p2c_tool.py pack main.py -n "My Game" -a "Ann" -v 1.0
python p2c_tool.py unpack mygame.p2c
python p2c_tool.py run mygame.p2c
```

## Lesson 14 - Libraries

*Use the built-in modules, download more, write your own.*

### Three sources of modules

1. **Built in**: already inside the app. `import re`, `import json`... nothing to download.
2. **The repository**: modules shared by the community on the website. Menu > Updates & libraries > **Libraries** > Repository downloads one into `lib/` (and the libraries it needs).
3. **Your own files**: any `.py` file in the storage folder, `modules/` or `lib/`. A file of yours with the same name as a built-in subset (for example your own `queue.py`) takes priority.

### What "subset" means

A phone cannot hold the whole Python library. Every PY2ME library is a **subset**: the part that fits a phone and uses only what PY2ME understands. The names and call style are the same as on a PC, so most code written for the full module works.

### Built-in subsets

| Module | What you get |
|---|---|
| `re` | regular expressions |
| `json` | `dumps`, `loads`, `dump`, `load` |
| `datetime`, `calendar` | dates, times, month tables |
| `collections` | `defaultdict`, `Counter`, `deque`, `namedtuple` |
| `itertools`, `functools`, `operator` | lazy iterators, `reduce`, `partial`, `itemgetter` |
| `string`, `textwrap`, `html`, `fnmatch`, `pprint` | text helpers |
| `copy`, `types`, `typing`, `abc`, `enum`, `contextlib` | language helpers |
| `hashlib`, `base64`, `binascii`, `struct`, `uuid`, `secrets` | hashes, encodings, binary data, random ids |
| `heapq`, `bisect`, `queue`, `threading` | heaps, sorted search, queues, sequential "threads" |
| `io`, `csv`, `statistics`, `fractions`, `logging` | memory files, tables, statistics, exact fractions, logs |
| `requests` | web requests |
| `e32`, `appuifw`, `graphics`, `key_codes`, `audio`, `sysinfo` | PyS60 names (Lesson 17) |
| `icons` | the icon gallery (Lesson 19) |

Menu > Updates & libraries > Libraries > **Built-in libraries** lists them all; press one to read its description.

### The Library manager

- **Built-in libraries**: the list above.
- **Installed (lib/)**: the files in `lib/`; open one in the editor, update it from the repository, or delete it.
- **Repository (download)**: pick a library; PY2ME downloads its PY2ME subset, checks that it has no syntax error, and installs the libraries it requires.

### Write your own library

A library is an ordinary Python file. Start it with a header line so the manager can show its version:

```python
# py2me-lib: name=mathx version=1.0 subset=yes requires=
def clamp(x, lo, hi):
    return max(lo, min(hi, x))
```

Save it as `lib/mathx.py`, then `import mathx` anywhere. To share it, use **Libraries** on the website: paste the PY2ME subset (required) and, if you like, the full desktop version.

> **Tip:** Keep a library small and test it on the phone: loops over big data are slow there.

### The update feed

The app reads `feed.php` on the website: version, news, the library list and the apps catalogue. It checks at most once a day (switch it off in Settings). If the site blocks the phone, the app retries through the proxy (Lesson 18).

## Lesson 15 - Big integers and generators

*Two language features added in 3.1.1 and 3.1.2.*

### Integers of any size

An `int` has no size limit. Numbers stay fast 64-bit values until a result is too big, then they become **big integers** automatically. You do nothing special.

```python
print(2 ** 100)                  # 1267650600228229401496703205376
f = 1
for i in range(1, 26):
    f *= i
print(f)                         # 25! = 15511210043330985984000000
print(int("123456789012345678901234567890") + 1)
print(pow(7, 12345, 10 ** 9 + 7))   # fast modular power
print((2 ** 100).bit_length())      # 101
```

What works: `+ - * // % ** divmod abs`, comparisons, shifts and `& | ^ ~`, `int(text)`, `hex bin oct`, `format`, big numbers written directly in source, and `math.factorial gcd lcm isqrt comb perm prod`.

Limits: a result of more than about **100000 digits** is refused, `math.factorial` stops at 5000, and very large numbers are slow on a phone. Dividing two huge numbers is the slowest operation.

### Generators

A function that contains `yield` is a **generator**. Calling it does not run the body; it returns an object. The body runs, one `yield` at a time, when you ask for the next value (with `next()` or a `for` loop).

```python
def squares(limit):
    n = 1
    while n * n <= limit:
        yield n * n
        n += 1

for s in squares(50):
    print(s)                     # 1 4 9 16 25 36 49
```

#### Endless generators

Because generators are lazy, they can be endless:

```python
import itertools

def fib():
    a, b = 0, 1
    while True:
        yield a
        a, b = b, a + b

print(list(itertools.islice(fib(), 10)))   # [0, 1, 1, 2, 3, 5, 8, 13, 21, 34]
for n in fib():
    if n > 10 ** 20:
        print(n)
        break
```

#### More tools

- `yield from other` hands over to another iterable.
- `g.send(value)` resumes a generator and makes the `yield` give back `value`:

```python
def running_total():
    total = 0
    while True:
        x = yield total
        total += x

t = running_total()
next(t)                 # start it
print(t.send(5), t.send(10))    # 5 15
t.close()
```

- `g.close()` ends a generator.
- `itertools.count`, `cycle`, `repeat`, `chain`, `islice`, `takewhile`, `accumulate` are lazy generators too.

#### How it works, and its limits

Each unfinished generator runs on its own thread, and PY2ME hands control back and forth so only one runs at a time. At most **48 unfinished generators** can exist at once: finish them, close them with `close()`, or let the script end (all are cleaned up then). A *generator expression* `(x for x in ...)` is still built at once: write a generator function when you need an endless one.

## Lesson 16 - 3D

PY2ME has its own **software 3D engine**. It needs no 3D chip and no M3G (JSR-184): it draws triangles with the phone's normal 2D graphics, so it works on any phone that runs PY2ME. Textures are not supported; shapes are flat-shaded.

### The axes: X, Y and Z

- **X** goes to the right, **Y** goes up, **Z** comes toward you (right-handed).
- The camera sits at a point and looks at a target point. Angles are in **degrees**.
- `g3d_axes(1)` draws the three axes from the origin: **X red, Y green, Z blue**.

### A spinning cube

```
a = 0
cube = g3d_cube(1.5)              # size
g3d_color(cube, 0x3399FF)
g3d_camera(0, 1.5, 5)             # x, y, z of the eye; looks at (0, 0, 0)
g3d_axes(1)
while True:
    a += 3
    g3d_rotate(cube, a * 0.5, a, 0)   # degrees around X, Y, Z
    gfx_clear(0x101820)
    g3d_render(1)                  # 0 wire, 1 solid, 2 solid + edges
    gfx_repaint()
```

### Shapes

| Function | Makes |
|---|---|
| `g3d_cube(size)`, `g3d_box(w, h, d)` | Cube, box |
| `g3d_sphere(radius, segments=8)` | Sphere (4 to 16 segments) |
| `g3d_cylinder(radius, height, segments=12)` | Cylinder |
| `g3d_pyramid(base, height)` | Square pyramid |
| `g3d_plane(width, depth)` | Flat floor (visible from both sides) |
| `g3d_mesh(vertices, faces)` | Your own shape: `[(x, y, z), ...]` and `[(a, b, c), (a, b, c, d), ...]` |
| `g3d_load_obj(path)` | A Wavefront `.obj` file from the storage folder |

Each function returns an **id**. Faces must be listed **counter-clockwise when seen from outside**.

### Moving things

| Function | What it does |
|---|---|
| `g3d_move(id, x, y, z)` | Position |
| `g3d_rotate(id, rx, ry, rz)` | Rotation in degrees (X, then Y, then Z) |
| `g3d_scale(id, s)` or `g3d_scale(id, sx, sy, sz)` | Size |
| `g3d_color(id, 0xRRGGBB)` | Colour |
| `g3d_show(id, False)`, `g3d_remove(id)` | Hide, delete |
| `g3d_camera(x, y, z, tx=0, ty=0, tz=0)` | Camera and target |
| `g3d_fov(degrees)` | Field of view (10 to 150, default 60) |
| `g3d_light(x, y, z)` | Direction **toward** the light |
| `g3d_axes(length)` / `g3d_axes(False)` | Show or hide the X Y Z axes |
| `g3d_project(x, y, z)` | Screen position `(sx, sy)` of a 3D point, to write a label |
| `g3d_reset()` | Empty the scene |
| `g3d_render(mode)` | Draw. Returns the number of triangles drawn |

### Limits

- About **3000 triangles per frame**; a sphere with 8 segments has 128. Keep scenes small on old phones.
- Faces are sorted far to near (painter's algorithm), so two big shapes that cross each other can show small errors.
- A face that touches the camera plane is skipped (simple clipping): keep the camera outside your shapes.
- No textures, no transparency, no M3G files.

### Draw a 3D scene step by step

1. Create the objects once, before the loop: `cube = g3d_cube(1.5)`.
2. Set the camera (`g3d_camera`) and, if you like, the light (`g3d_light`).
3. In the loop: change the objects (`g3d_rotate`, `g3d_move`), clear the screen (`gfx_clear`), draw (`g3d_render`), show (`gfx_repaint`).

Use `g3d_axes(1)` while you learn: it draws the X, Y and Z axes so you always know where you are.

## Lesson 17 - PyS60 names

PY2ME ships **subsets** of the most common Python for S60 (PyS60) modules, so simple S60 programs run with little or no change. Programs are drawn on the PY2ME game screen.

| Module | What you get |
|---|---|
| `e32` | `ao_sleep`, `ao_yield`, `Ao_lock` (wait / signal), `in_emulator`, `file_copy`, `ao_callgate` |
| `appuifw` | `note`, `query`, `popup_menu`, `selection_list`, `Text`, `Listbox`, `Canvas`, `app.title / body / menu / exit_key_handler` |
| `graphics` | `Image.new((w, h))`, `Image.open(file)`, `clear`, `line`, `rectangle`, `ellipse`, `polygon`, `point`, `text`, `blit` |
| `key_codes` | `EKeyLeftArrow`, `EScancodeLeftArrow`, soft keys, select, digits, letters |
| `audio` | `Sound.open(file)`, `play`, `stop`, `set_volume` |
| `sysinfo` | `display_pixels()` and harmless defaults |

### A PyS60 canvas program

```
import appuifw, e32, graphics
from key_codes import EKeyLeftArrow, EKeyRightArrow

img = graphics.Image.new((240, 320))
x = 100

def left():
    global x
    x -= 8

def right():
    global x
    x += 8

def draw(rect):
    img.clear(0)
    img.rectangle((x, 150, x + 40, 190), fill=0x00AAFF)
    img.text((10, 20), u'Arrows move the box', fill=0xFFFFFF)
    canvas.blit(img)

canvas = appuifw.Canvas(redraw_callback=draw)
canvas.bind(EKeyLeftArrow, left)
canvas.bind(EKeyRightArrow, right)
appuifw.app.body = canvas
lock = e32.Ao_lock()
appuifw.app.exit_key_handler = lock.signal
lock.wait()
```

### What is different from a real S60 phone

- One thread: `e32.ao_sleep(t, callback)` waits `t` seconds, then calls the callback.
- `appuifw` dialogs (`note`, `query`, `popup_menu`) are text prompts on the console.
- `Ao_lock.wait()` runs the event loop: it redraws a Canvas, reads keys, or shows a Listbox as a numbered menu.
- No `Form`, no touch events, no masks, no `Image.resize` / `getpixel` / `save`.

## Lesson 18 - Web access

*Download pages, send data, read JSON.*

PY2ME can use the phone's connection. These functions are built in:

| Function | Use |
|---|---|
| `http_get(url)` | download a page as text |
| `http_post(url, data)` | send a form or a text |
| `http_request(method, url, ...)` | full control, returns `(status, text, type)` |
| `html_to_text(html)` | readable text from a web page |
| `url_encode(x)` | make text or a dict safe for a URL |
| `net_proxy(mode)` | read or change the proxy mode |

### A first request

```python
try:
    page = http_get("https://example.com")
    print(html_to_text(page)[:300])
except IOError as e:
    print("failed:", e)
```

The phone may ask for permission the first time. The result is limited to 256 KB.

### The proxy

Many Java phones cannot open https sites, and some sites block non-browser clients. PY2ME can send requests through a proxy. Settings > **Proxy** has three modes:

- **Off**: direct only.
- **Auto** (default): direct first; if that fails, is blocked, or the address starts with `https://`, use the proxy.
- **Always**: always the proxy.

The default proxy is `http://cf-proxy.ndukadavid70.workers.dev/?url=`: the address you ask for is added at the end, encoded. You can change it in Settings.

### JSON from the web

```python
import json
text = http_get("https://api.example.com/scores")
for row in json.loads(text):
    print(row["name"], row["score"])
```

### Sending data

```python
reply = http_post("https://example.com/save", {"name": "Ann", "score": 120})
print(reply)
```

A dict is sent as a web form. To send JSON, pass the text and the content type: `http_post(url, json.dumps(data), "application/json")`.

### Like the desktop: requests

```python
import requests
r = requests.get("https://api.example.com/items", params={"limit": 3})
if r.ok:
    print(r.json())
```

> **Warning:** Never put a password or a secret key in a script that goes through a proxy you do not control.

## Lesson 19 - The icons API

*33 icons you can draw in any script or any other Java app.*

PY2ME's icons are small white pictures that you tint with a colour. Python scripts can draw them with no file:

```python
icon_draw("play", 10, 10, 32, 0x00FF00)      # name, x, y, size, colour
img = icon_image("save", 24, 0xFFFFFF)       # an image id
gfx_draw_image(img, 60, 10)
print(icon_list())                           # every name
```

Names: python, edit, new, open, examples, files, storage, settings, help, info, exit, file, folder, up, play, save, sound, check, trash, add, find, undo, code, home, blocks, package, runner, cloud, globe, game, app, user, sdcard.

`import icons` then `icons.gallery()` draws them all with their names.

### In any other Java ME app: IconKit

The source folder `tools/IconKit/` holds `IconKit.java`, the icons and a README. Copy `IconKit.java` into your `src/` and the `icons/` folder into your JAR resources, then:

```java
Image ic = IconKit.get("play", 24, 0xFFFFFF);
IconKit.draw(g, "sdcard", 10, 10, 32, 0x4FC3F7);
String[] all = IconKit.names();
```

Images are cached, so calling it every frame is fine. An unknown name gives a plain square instead of an error.

## Lesson 20 - The website and the offline copy

*Account, forum, publishing, and taking the documentation with you.*

### What the site offers

- **Learn**: the manual (these lessons), the course, the reference and the quiz.
- **Code with blocks**: the block builder in your browser.
- **Apps & games**: the catalogue tested by Py2Runner.
- **Libraries**: the repository, with pull requests.
- **Forum**: questions, ideas and bug reports.

### Accounts

You do not need an account to read. To publish apps, games and libraries, or to open pull requests, create an account (Account page). The first account ever created is the administrator. A cookie is set only while you are signed in.

### Pull requests

On a library page choose **Pull requests**, edit the code and explain the change. An administrator reads the line-by-line difference and merges or closes it.

### The offline copy

The Download page offers the whole documentation as **one file you can open without internet**: the manual, the API reference with examples, and the course, in French and English. Copy it to any phone or computer and share it freely: it is a single HTML page that works in any browser, with a search box.


## API reference

The complete API reference, with how to call each function and an example for each, is the next part of this book (and the *API reference* page of the website).

## Frequently asked questions

**Is it free?**

Yes. Download it from the links on the download page.

**Which phones work?**

Java phones with MIDP 2.0 and CLDC 1.1. File access needs JSR-75 and sound needs JSR-135.

**How do I type code without a keyboard?**

Press 5 (or tap the code) to open the phone's own text box. T9 and touch keyboards work.

**Where are my scripts saved?**

In the storage folder. You choose it in Menu > Storage folder (for example file:///e:/py2me/).

**Can I use the SD card?**

Yes: use the file browser, or absolute paths such as e:/music/song.mid in your scripts.

**Does it run real pygame games?**

A mini-pygame covers the common parts (draw, Rect, sprites, events, mixer). Some advanced features are missing - see the pygame lesson.

**Why does my sound not play?**

The phone decides which formats it can play. Print snd_error() and snd_formats(), and try a small MIDI or WAV file.


**Does it support 3D?**

Yes, with PY2ME's own software 3D engine (`g3d_*`, Lesson 16): shapes, camera, light, textures, `.obj` files, the X Y Z axes. About 3000 triangles per frame. Real `.m3g` models work through the optional M3G bridge on phones with JSR-184. OpenGL ES is not available.

**Can numbers be as big as I want?**

Yes (Lesson 15). Integers have no size limit, but a result over about 100000 digits is refused and huge numbers are slow on a phone.

**Does `while True: yield` work?**

Yes. Generators are lazy. At most 48 unfinished generators can exist at once.

**Can I run Python for S60 (PyS60) programs?**

Simple ones, yes: PY2ME has subsets of `e32`, `appuifw`, `graphics`, `key_codes`, `audio` and `sysinfo` (Lesson 17). Dialogs are text prompts and there is a single thread.

**How do I share a game with a friend?**

Pack it into one `.p2c` file (Lesson 13) and send the file. Your friend opens it with Py2Runner. You can also publish it on the website.

**Why does a download say "browser check"?**

Some free hosts block apps that are not web browsers. Leave the proxy on Auto (Lesson 18) or set it to Always.

**Where do I find the whole documentation offline?**

On the website's Download page: one file you can copy to any phone or computer and share.

## Credits and licences

Icons: Material Design Icons (Pictogrammers, Apache License 2.0). Python logo shape: Simple Icons (CC0). The Python logo is a trademark of the Python Software Foundation, used here to mark a Python tool. PY2ME is an independent project and is not affiliated with the Python Software Foundation.

### Links

- [GitHub](https://github.com/Dahmalahi/PY2ME-python-for-j2me-phones-/releases/tag/v3.1.2)
- [Telegram - Java Game Uploader 240x320](https://t.me/javagameuploader240_320/1817)


---

## PY2ME - API reference

### Language

These are Python built-ins: always available, no import. They behave like Python 3.

### `print, input, len, range, abs, min, max, sum, round, pow, divmod`

Common built-ins.

**How to call.** `print(a, b, sep=" ", end="\n")` writes to the console. `input(prompt)` asks for a line of text (the screen shows a text box). `len`, `range(stop)` or `range(start, stop, step)`, `abs`, `min`, `max`, `sum(list)`, `round(x, digits)`, `pow(x, y)` or `pow(x, y, mod)`, `divmod(a, b)` -> `(quotient, remainder)`.

```python
name = input("Name? ")
print("Hello", name, sep=", ", end="!\n")
print(divmod(17, 5), round(3.14159, 2), sum(range(1, 101)))
```

### `sorted, reversed, enumerate, zip, map, filter, all, any`

Iteration helpers.

**How to call.** `sorted(items, key=None, reverse=False)` returns a new sorted list; `reversed(seq)`; `enumerate(items, start=0)` gives `(index, item)`; `zip(a, b)` pairs items; `map(f, items)`, `filter(f, items)`; `all(items)` / `any(items)`.

```python
names = ["Cy", "Ann", "Bob"]
print(sorted(names, key=len))
for i, n in enumerate(names, 1):
    print(i, n)
print(list(zip(names, [3, 1, 2])), any(n.startswith("A") for n in names))
```

### `int, float, str, bool, list, tuple, dict, set, frozenset, type`

Types and conversions.

**How to call.** Type constructors and conversions: `int("42")`, `int("ff", 16)`, `float("1.5")`, `str(12)`, `bool(0)`, `list("abc")`, `tuple(...)`, `dict(a=1)`, `set(...)`. `type(x)` tells the type of a value.

```python
print(int("42") + 1, float("1.5") * 2, list("abc"), set([1, 1, 2]))
print(type(3), type("x"))
```

### `isinstance, issubclass, hasattr, getattr, setattr, callable`

Introspection.

**How to call.** Inspect and change objects: `isinstance(x, int)` (or a tuple of types), `issubclass(A, B)`, `hasattr(obj, "name")`, `getattr(obj, "name", default)`, `setattr(obj, "name", value)`, `callable(x)`.

```python
class P:
    pass
p = P()
setattr(p, "x", 5)
print(getattr(p, "x"), hasattr(p, "y"), isinstance(p, P))
```

### `chr, ord, hex, bin, oct, repr, format, id, hash, iter, next, vars, dir`

Other built-ins.

**How to call.** `chr(65)` -> `'A'`, `ord('A')` -> `65`; `hex`, `bin`, `oct` give text in that base (any size); `repr(x)` the programmer text; `format(x, spec)`; `iter(x)` and `next(it, default)`; `vars(obj)` and `dir(obj)` list attributes.

```python
print(chr(9731), ord("a"), hex(255), bin(5), format(3.14159, ".2f"))
it = iter([10, 20])
print(next(it), next(it), next(it, "end"))
```

### Integers

Nothing to import: `int` has no size limit. Values stay fast 64-bit numbers until they overflow, then become big integers automatically.

### `any size: 2 ** 200, int('123...'), pow(a, b, m), x.bit_length()`

Python ints have no size limit (huge ones are slow on a phone).

**How to call.** Use integers as in Python: `+ - * // % **`, shifts and bit operations, `divmod`, `abs`, `hex`, `int(text)` for long digit strings, `pow(a, b, m)` for fast modular powers, `x.bit_length()`. Results over about 100000 digits are refused, and very large numbers are slow on a phone.

```python
print(2 ** 200)
f = 1
for i in range(1, 31):
    f *= i
print(f)                              # 30! = 265252859812191058636308480000000
print(pow(7, 12345, 10 ** 9 + 7))
print((2 ** 100).bit_length())        # 101
```

### Generators

A function with `yield` returns a lazy generator: nothing runs until you ask for the next value. Endless generators work. Each unfinished generator uses a thread (48 at once at most).

### `def f(): yield x  /  next(g)  /  g.send(v)  /  g.close()`

Lazy generators: while True: yield works. At most 48 unfinished generators.

**How to call.** Write a function with `yield`; calling it gives a generator. `next(g)` (or a `for` loop) runs it to the next `yield`. `g.send(v)` resumes it and makes `yield` return `v`. `g.close()` ends it. `yield from other` hands over to another iterable.

```python
def counter(start):
    n = start
    while True:                 # endless: fine, it is lazy
        yield n
        n += 1

c = counter(10)
print(next(c), next(c), next(c))      # 10 11 12

import itertools
print(list(itertools.islice(counter(0), 5)))   # [0, 1, 2, 3, 4]
```

### Math

`import math`. These names are added in 3.1.2 and work with integers of any size.

### `math.isqrt / comb / perm / lcm / fsum / prod`

Integer square root, combinations, permutations, lcm, exact sum, product (all big-integer aware).

**How to call.** `isqrt(n)` exact integer square root; `comb(n, k)` combinations; `perm(n, k=None)` permutations; `lcm(a, b)`; `fsum(list)` accurate float sum; `prod(list, start=1)` product. All accept big integers.

```python
import math
print(math.isqrt(10 ** 40))          # 100000000000000000000
print(math.comb(52, 5))              # 2598960 poker hands
print(math.lcm(12, 18), math.prod([1, 2, 3, 4]))
```

### `math.sinh / cosh / tanh / copysign / isfinite / log1p / expm1`

More float functions.

**How to call.** More float functions: hyperbolic sine, cosine and tangent; `copysign(x, y)` gives `x` with the sign of `y`; `isfinite(x)`; `log1p(x)` = log(1 + x) and `expm1(x)` = exp(x) - 1, accurate for small x.

```python
import math
print(math.tanh(0.5), math.copysign(3, -1), math.isfinite(1e308))
```

### Modules

`import` the module, then call its functions.

### `math`

Maths functions and constants.

**How to call.** `import math`: `sqrt sin cos tan asin acos atan atan2 exp log log2 log10 pow floor ceil trunc fabs fmod hypot degrees radians gcd factorial isnan isinf pi e` plus the 3.1.2 additions. `math.floor` and `ceil` return `int`.

```python
import math
print(math.sqrt(2), math.floor(-1.5), math.gcd(12, 18), math.factorial(20))
print(math.degrees(math.atan2(1, 1)))             # 45.0
```

### `random`

random(), randint(a, b), choice(seq), shuffle(list)...

**How to call.** `import random`: `random()` float in [0, 1); `randint(a, b)` includes both ends; `randrange(stop)`; `choice(list)`; `shuffle(list)` (in place); `uniform(a, b)`; `seed(n)` for repeatable results; `sample(list, k)`.

```python
import random
random.seed(1)
print(random.randint(1, 6), random.choice(["red", "green"]))
deck = list(range(10))
random.shuffle(deck)
print(deck)
```

### `time`

time(), sleep(seconds) (can be stopped).

**How to call.** `import time`: `time.time()` seconds (as a float); `time.sleep(s)` waits (the Stop key can interrupt it); `time.perf_counter()` for timing. For dates use `import datetime`.

```python
import time
t0 = time.perf_counter()
time.sleep(0.5)
print(round(time.perf_counter() - t0, 2), "seconds")
```

### Files

These functions are built in: you call them by name, with no import. Names are relative to the **storage folder** (Menu > Storage folder). Text is read and written as UTF-8. Most functions never raise an error on failure: they return `None`, `False` or a text starting with `Error:`, so test the result. An absolute path such as `e:/music/a.mid` or `file:///e:/py2me/a.txt` reaches any memory.

### `file_read(name)`

Read a text file; returns the text.

**How to call.** **Parameter:** `name`, a file name or path. **Returns:** the whole text, or `None` if the file cannot be read. A name without extension also tries `NAME.py`.

```python
text = file_read("notes.txt")
if text is None:
    print("no such file")
else:
    print(len(text), "characters")
    print(text.split("\n")[0])
```

### `file_write(name, text)`

Write a text file (adds .py to a relative name with no extension).

**How to call.** **Parameters:** `name`, `text`. **Returns:** a message (`Saved ...`, or `Error: ...`). Creates or replaces the file. A relative name with no extension gets `.py` added: use `notes.txt` to keep your name.

```python
msg = file_write("score.txt", "42")
print(msg)                      # Saved score.txt
file_write("hello.py", "print('hi')")   # a script you can run later
```

### `file_append(name, text)`

Append a line of text to a file.

**How to call.** **Parameters:** `name`, `text`. **Returns:** a message. Adds `text` followed by a new line at the end of the file (the file is created if missing). Good for logs.

```python
file_append("log.txt", "game started")
file_append("log.txt", "level 1 done")
print(file_read("log.txt"))
```

### `file_delete(name)`

Delete a file (exact name first, then NAME.py).

**How to call.** **Parameter:** `name`. **Returns:** a message. The exact name is tried first, then `NAME.py`. Deleting is permanent.

```python
if file_exists("old.txt"):
    print(file_delete("old.txt"))
```

### `file_exists(name)`

True if the file exists.

**How to call.** **Parameter:** `name`. **Returns:** `True` or `False`.

```python
if not file_exists("save.dat"):
    file_write("save.dat", "0")
```

### `file_list()`

List the .py files of the storage folder.

**How to call.** **Returns:** a list of the `.py` file names in the storage folder (not sub-folders). Use `file_listdir()` to see everything.

```python
for name in file_list():
    print(name)
```

### `storage_info()`

Text with the storage folder and free space.

**How to call.** **Returns:** a text describing the storage folder and the free space. Handy for debugging 'cannot read' problems.

```python
print(storage_info())
```

### `file_read_bytes(name, offset=0, count=-1)`

Read bytes as a list of ints 0..255.

**How to call.** **Parameters:** `name`; `offset` where to start; `count` how many bytes (`-1` = all). **Returns:** a list of ints 0..255, or `None`. Read big files in slices to save memory.

```python
head = file_read_bytes("pic.png", 0, 8)
print(head)                      # [137, 80, 78, 71, 13, 10, 26, 10]
print(head[1:4] == [80, 78, 71])  # True: it is a PNG
```

### `file_write_bytes(name, data, append=False)`

Write a list of ints as bytes.

**How to call.** **Parameters:** `name`; `data`, a list of ints 0..255; `append=True` adds to the end instead of replacing. **Returns:** a message.

```python
file_write_bytes("data.bin", [1, 2, 3, 255])
file_write_bytes("data.bin", [4, 5], True)     # append
print(file_read_bytes("data.bin"))
```

### `file_listdir(path="")`

Names in a folder; sub-folders end with /.

**How to call.** **Parameter:** `path`, a folder (`""` = the storage folder). **Returns:** a list of names; folders end with `/`. Works with absolute paths such as `"e:/"`.

```python
for name in file_listdir(""):
    kind = "folder" if name.endswith("/") else "file"
    print(kind, name)
print(file_listdir("e:/"))      # the memory card
```

### `file_isdir(path)`

True if the path is a folder.

**How to call.** **Parameter:** `path`. **Returns:** `True` if it is a folder.

```python
print(file_isdir("images"))
```

### `file_size(path)`

Size in bytes, or -1 if missing.

**How to call.** **Parameter:** `path`. **Returns:** the size in bytes, or `-1` if the file does not exist.

```python
n = file_size("music.mid")
print(n, "bytes" if n >= 0 else "missing")
```

### `file_mkdir(path)`

Create a folder and its parents.

**How to call.** **Parameter:** `path`. **Returns:** a message. Creates the folder (one level; create parents first).

```python
file_mkdir("saves")
file_write("saves/slot1.txt", "level=3")
```

### `file_rename(path, new_name)`

Rename a file or folder.

**How to call.** **Parameters:** `path`; `new_name` (a name, not a path). **Returns:** a message.

```python
file_rename("draft.txt", "final.txt")
```

### `open(name, mode)`

Open a text or binary file: r w a x, b, +.

**How to call.** **Parameters:** `name`; `mode` is `r` `w` `a` `x`, plus `b` for binary (a list of ints) and `+`. **Returns:** a file object with `read readline readlines write writelines seek tell truncate flush close`; you can loop over it. Use `with` so the file is closed (changes are saved on `flush()`, `close()` or when the `with` ends).

```python
with open("todo.txt", "w") as f:
    f.write("milk\n")
    f.write("bread\n")
with open("todo.txt") as f:
    for line in f:
        print(line.strip())
```

### Storage

Choose where PY2ME reads and writes. Normally you set it once in Menu > Storage folder; these functions let a script read or change it.

### `fs_root()`

The current storage folder URL.

**How to call.** **Returns:** the current storage folder as a text (for example `file:///e:/py2me/`), or `None`.

```python
print(fs_root())
```

### `fs_roots()`

List of memories (SD card, phone).

**How to call.** **Returns:** a list of the memories (roots) the phone offers: phone memory, memory card...

```python
for root in fs_roots():
    print(root)
```

### `fs_set_root(url)`

Change the storage folder (remembered).

**How to call.** **Parameter:** `url`, a folder such as `"e:/py2me"`. **Returns:** a message. Saved for next time. The folder is created if needed.

```python
print(fs_set_root("e:/py2me"))
print(fs_root())
```

### os

`import os` gives the usual names. Paths use `/`. `os` works on the same storage folder as the `file_*` functions; most functions raise `OSError` on failure (unlike `file_*`).

### `os.listdir(path)`

Names in a folder (without the trailing /).

**How to call.** **Parameter:** `path` (`"."` or `""` = storage folder). **Returns:** a list of names (folders without the final `/`). Raises `OSError` if it cannot read.

```python
import os
for name in os.listdir("."):
    print(name)
```

### `os.getcwd()`

The storage folder.

**How to call.** **Returns:** the storage folder as a text.

```python
import os
print(os.getcwd())
```

### `os.mkdir(path) / os.makedirs(path)`

Create a folder.

**How to call.** **Parameter:** `path`. `makedirs` creates every missing parent folder as well. Raises `OSError` on failure.

```python
import os
os.makedirs("data/levels")
```

### `os.remove(path) / os.unlink(path)`

Delete a file.

**How to call.** **Parameter:** `path`. Deletes a file. Raises `OSError` if it does not exist.

```python
import os
try:
    os.remove("tmp.txt")
except OSError:
    print("nothing to delete")
```

### `os.rmdir(path)`

Delete an empty folder.

**How to call.** **Parameter:** `path`. Deletes an empty folder.

```python
import os
os.rmdir("old_saves")
```

### `os.rename(src, dst)`

Rename.

**How to call.** **Parameters:** `src`, `dst` (the new name). Raises `OSError` on failure.

```python
import os
os.rename("a.txt", "b.txt")
```

### `os.path.join(a, b, ...)`

Join path parts.

**How to call.** **Parameters:** path pieces. **Returns:** one path with `/` between them.

```python
import os
p = os.path.join("saves", "slot1", "game.txt")
print(p)                        # saves/slot1/game.txt
```

### `os.path.exists / isfile / isdir(path)`

Test a path.

**How to call.** **Parameter:** `path`. **Returns:** `True` or `False`.

```python
import os
if os.path.isdir("saves") and os.path.exists("saves/slot1.txt"):
    print("save found")
```

### `os.path.getsize(path)`

Size of a file.

**How to call.** **Parameter:** `path`. **Returns:** the size in bytes. Raises `OSError` if missing.

```python
import os
print(os.path.getsize("data.bin"))
```

### `os.path.basename / dirname / split / splitext(path)`

Cut a path into parts.

**How to call.** **Parameter:** `path`. `basename` = last part, `dirname` = everything before it, `split` = both, `splitext` = name and extension.

```python
import os
p = "saves/slot1/game.txt"
print(os.path.basename(p))      # game.txt
print(os.path.dirname(p))       # saves/slot1
print(os.path.splitext(p))      # ('saves/slot1/game', '.txt')
```

### `os.path.abspath(path)`

Make a path absolute (inside the storage folder).

**How to call.** **Parameter:** `path`. **Returns:** the full path inside the storage folder.

```python
import os
print(os.path.abspath("notes.txt"))
```

### sys

`import sys`. Useful to add folders where `import` looks for your modules.

### `sys.path`

List of extra folders searched by import.

**How to call.** A list of folders searched by `import`, after the storage folder, `modules/` and `lib/`. Append your own folder.

```python
import sys
sys.path.append("e:/mylibs")
import mytools               # e:/mylibs/mytools.py
```

### `sys.argv, sys.platform, sys.version`

Basic information.

**How to call.** `sys.argv` is a list with the script name; `sys.platform` and `sys.version` are texts.

```python
import sys
print(sys.platform, sys.version)
```

### Graphics

The `gfx_*` functions draw on the game canvas. A script that uses any `gfx_` name opens the canvas automatically when you press Run. Coordinates start at (0, 0) in the top-left corner; x goes right, y goes down. Colours are `0xRRGGBB` numbers. Draw a whole frame, then call `gfx_repaint()` once.

### `gfx_triangle(x1, y1, x2, y2, x3, y3, fill=True)`

Triangle.

**How to call.** Draws a triangle (outline with `fill=False`).

```python
gfx_color(0x33CC66)
gfx_triangle(120, 40, 60, 140, 180, 140)
```

### `gfx_oval(x, y, w, h, fill=True)`

Ellipse inside a box.

**How to call.** Draws an ellipse that fits in the box `x, y, w, h`.

```python
gfx_color(0xFF66AA)
gfx_oval(40, 60, 160, 80)
```

### `gfx_new_image(w, h) / gfx_copy_image(id) / gfx_free_image(id)`

Off-screen images you can draw on (a loaded image is copied first).

**How to call.** `gfx_new_image(w, h)` makes an empty off-screen image (returns an id); `gfx_copy_image(id)` makes a drawable copy of any image; `gfx_free_image(id)` releases memory. Draw on them with `gfx_target`.

```python
sprite = gfx_new_image(16, 16)
gfx_target(sprite)
gfx_clear(0xFF0000)
gfx_color(0xFFFFFF)
gfx_circle(8, 8, 5)
gfx_target(-1)                 # back to the screen
gfx_draw_image(sprite, 50, 50)
```

### `gfx_target(id)`

Draw on an off-screen image; gfx_target(-1) goes back to the screen.

**How to call.** Sends all drawing to an off-screen image; `gfx_target(-1)` goes back to the screen. Always return to the screen before `gfx_repaint()`.

```python
tex = gfx_new_image(32, 32)
gfx_target(tex)
gfx_clear(0x2255AA)
gfx_target(-1)
```

### `gfx_width() / gfx_height()`

Screen size.

**How to call.** **Returns:** the canvas size in pixels. Use them to place things so your game fits any screen.

```python
W = gfx_width()
H = gfx_height()
print(W, H)                    # for example 240 320
```

### `gfx_clear(color=0)`

Fill the screen.

**How to call.** **Parameter:** `color`, `0xRRGGBB` (default black). Fills the whole canvas: call it at the start of every frame.

```python
gfx_clear(0x102030)            # dark blue background
gfx_repaint()
```

### `gfx_color(rgb) / gfx_color(r, g, b)`

Set the drawing colour.

**How to call.** Sets the drawing colour for what comes next: `gfx_color(0xFF0000)` or `gfx_color(255, 0, 0)`.

```python
gfx_color(255, 200, 0)         # orange
gfx_rect(10, 10, 50, 30)
```

### `gfx_rect(x, y, w, h, fill=True)`

Rectangle.

**How to call.** **Parameters:** top-left corner `x, y`, size `w, h`; `fill=False` draws only the outline.

```python
gfx_clear(0)
gfx_color(0x00AAFF)
gfx_rect(20, 20, 100, 60)
gfx_color(0xFFFFFF)
gfx_rect(20, 20, 100, 60, False)
gfx_repaint()
```

### `gfx_circle(x, y, r, fill=True)`

Circle.

**How to call.** **Parameters:** centre `x, y`, radius `r`; `fill=False` for an outline.

```python
gfx_color(0xFFDD00)
gfx_circle(gfx_width() // 2, 100, 30)
gfx_repaint()
```

### `gfx_line(x1, y1, x2, y2)`

Line.

**How to call.** Draws a line between two points in the current colour.

```python
gfx_color(0xFFFFFF)
gfx_line(0, 0, gfx_width(), gfx_height())
```

### `gfx_text(s, x, y)`

Draw text.

**How to call.** **Parameters:** text `s` (any value is turned into text), position `x, y` of the top-left of the text.

```python
score = 120
gfx_color(0xFFFFFF)
gfx_text("Score: " + str(score), 4, 4)
```

### `gfx_text_width(s) / gfx_text_height()`

Measure text.

**How to call.** `gfx_text_width(s)` returns the width of a text; `gfx_text_height()` the line height. Use them to centre text.

```python
s = "GAME OVER"
x = (gfx_width() - gfx_text_width(s)) // 2
gfx_text(s, x, 150)
```

### `gfx_pixel(x, y, color)`

Draw one pixel.

**How to call.** Sets one pixel. It is slow in big loops: prefer `gfx_rect` for bigger shapes.

```python
for i in range(50):
    gfx_pixel(10 + i, 10 + i, 0xFF0000)
```

### `gfx_clip(x, y, w, h) / gfx_clip()`

Limit or reset the drawing area.

**How to call.** `gfx_clip(x, y, w, h)` limits drawing to a rectangle; `gfx_clip()` with no argument removes the limit.

```python
gfx_clip(0, 0, 100, 100)
gfx_rect(0, 0, 240, 320)       # only the 100x100 corner is painted
gfx_clip()
```

### `gfx_load_image(path)`

Load an image; returns an id or -1.

**How to call.** **Parameter:** `path` (storage folder, absolute path or JAR resource; PNG works everywhere). **Returns:** an image **id**, or `-1`. Load before the game loop, not every frame.

```python
hero = gfx_load_image("hero.png")
if hero < 0:
    print("image missing")
```

### `gfx_draw_image(id, x, y)`

Draw a loaded image.

**How to call.** **Parameters:** image `id` from `gfx_load_image`, `gfx_new_image` or `icon_image`; position `x, y` of its top-left corner.

```python
gfx_draw_image(hero, 100, 200)
gfx_repaint()
```

### `gfx_image_width(id) / gfx_image_height(id)`

Image size.

**How to call.** Size of an image in pixels.

```python
w = gfx_image_width(hero)
h = gfx_image_height(hero)
gfx_draw_image(hero, (gfx_width() - w) // 2, 10)
```

### `gfx_repaint()`

Show the frame (once per frame).

**How to call.** Shows the frame you drew and waits for the frame time (the game speed in Settings). Call it **once per frame**, after all drawing.

```python
x = 0
while True:
    gfx_clear(0)
    gfx_color(0xFFFFFF)
    gfx_rect(x, 100, 20, 20)
    x = (x + 3) % gfx_width()
    gfx_repaint()
```

### Input

Read the keys and the touch screen while a game runs. Built in, no import. Poll once per frame, after `gfx_repaint()` or at the start of the loop.

### `gfx_key_pressed(Canvas.LEFT)`

True while that key is down.

**How to call.** **Parameter:** a key constant (`Canvas.UP DOWN LEFT RIGHT FIRE`, `Canvas.GAME_A..D`) or a digit key code. **Returns:** `True` while the key is held. Read it once per frame.

```python
x = 100
while True:
    if gfx_key_pressed(Canvas.LEFT):
        x -= 4
    if gfx_key_pressed(Canvas.RIGHT):
        x += 4
    gfx_clear(0)
    gfx_color(0xFFFFFF)
    gfx_rect(x, 280, 30, 10)
    gfx_repaint()
```

### `gfx_key_held(GameCanvas.LEFT_PRESSED)`

Test a game-key bit mask.

**How to call.** Same idea with the MIDP game-key masks (`GameCanvas.LEFT_PRESSED`, `RIGHT_PRESSED`, `UP_PRESSED`, `DOWN_PRESSED`, `FIRE_PRESSED`).

```python
if gfx_key_held(GameCanvas.FIRE_PRESSED):
    print("fire!")
```

### `gfx_key_state()`

All game keys as a bit mask.

**How to call.** **Returns:** a number whose bits tell which game keys are pressed (combine with the `GameCanvas.*_PRESSED` masks using `&`).

```python
state = gfx_key_state()
if state & GameCanvas.LEFT_PRESSED and state & GameCanvas.UP_PRESSED:
    print("up-left")
```

### `gfx_pointer_pressed() / gfx_pointer_x() / gfx_pointer_y()`

Touch screen state.

**How to call.** Touch screens: `gfx_pointer_pressed()` is `True` while a finger is down; `gfx_pointer_x()` and `gfx_pointer_y()` give its position.

```python
if gfx_pointer_pressed():
    gfx_circle(gfx_pointer_x(), gfx_pointer_y(), 6)
```

### `Canvas.UP DOWN LEFT RIGHT FIRE KEY_NUM0..9`

Key constants.

**How to call.** Constants for the keys: `Canvas.UP`, `DOWN`, `LEFT`, `RIGHT`, `FIRE`, `GAME_A` to `GAME_D`, `KEY_NUM0` to `KEY_NUM9`, `KEY_STAR`, `KEY_POUND`. Pass them to `gfx_key_pressed`.

```python
if gfx_key_pressed(Canvas.KEY_NUM5):
    print("5 pressed")
```

### Sound

Sound needs a phone with JSR-135. Built-in functions, no import. Load once, play many times, free when done. If a call fails, `snd_error()` tells why. Up to 12 sounds can be open at once; all are freed when the script ends.

### `snd_load(path)`

Load a sound; returns an id or -1.

**How to call.** **Parameter:** `path`, a sound file in the storage folder, an absolute path, or inside the JAR. **Returns:** a sound **id** (0 or more), or `-1` on failure (then call `snd_error()`). MIDI and WAV usually work; MP3/AMR depend on the phone.

```python
beep = snd_load("beep.wav")
if beep < 0:
    print("cannot load:", snd_error())
else:
    snd_play(beep)
```

### `snd_play(id, loops=0)`

Play; 0 once, -1 forever.

**How to call.** **Parameters:** `id` from `snd_load`; `loops`: `0` plays once, `3` plays three more times, `-1` plays forever. It does not wait: the sound plays while your script goes on.

```python
music = snd_load("theme.mid")
snd_play(music, -1)             # loop forever
```

### `snd_stop(id) / snd_pause(id) / snd_resume(id)`

Stop, pause, resume.

**How to call.** **Parameter:** `id`. Stop ends the sound, pause keeps the position, resume continues.

```python
snd_pause(music)
# ... later
snd_resume(music)
snd_stop(music)
```

### `snd_volume(id, level)`

Volume 0..100.

**How to call.** **Parameters:** `id`; `level` from 0 (silence) to 100.

```python
snd_volume(music, 40)
```

### `snd_busy(id)`

True while the sound plays.

**How to call.** **Parameter:** `id`. **Returns:** `True` while the sound is playing.

```python
snd_play(beep)
while snd_busy(beep):
    pass                         # wait until it ends
print("done")
```

### `snd_free(id) / snd_stop_all()`

Release one sound or all.

**How to call.** `snd_free(id)` releases one sound; `snd_stop_all()` stops everything. Free sounds you no longer need (only 12 can be open).

```python
snd_free(beep)
snd_stop_all()
```

### `snd_error()`

Reason of the last sound failure.

**How to call.** **Returns:** a text with the last sound error (empty if none).

```python
if snd_load("song.mp3") < 0:
    print(snd_error())
```

### `snd_formats()`

Content types the phone can play.

**How to call.** **Returns:** a list of the content types the phone can play (for example `audio/midi`, `audio/x-wav`).

```python
print(snd_formats())
```

### `pygame.mixer.Sound(file)`

Sound object: play(loops), stop(), set_volume(v), get_busy().

**How to call.** **Parameter:** `file`. **Returns:** a Sound object with `play(loops)`, `stop()`, `set_volume(v)` (0.0 to 1.0) and `get_busy()`.

```python
import pygame
pygame.init()
snd = pygame.mixer.Sound("beep.wav")
snd.set_volume(0.5)
snd.play()
```

### `pygame.mixer.music.load / play / stop / pause / unpause`

Background music control.

**How to call.** Background music: `load(file)` then `play(loops)`; `loops=-1` repeats.

```python
import pygame
pygame.mixer.music.load("theme.mid")
pygame.mixer.music.play(-1)
```

### Icons

33 built-in icons (play, save, sdcard, blocks...) tinted with any colour. Built in, no import; `import icons` adds a gallery helper. For other Java ME apps, use IconKit (tools/IconKit).

### `icon_list() / icon_count() / icon_name(i)`

The built-in icon names (33 icons: play, save, sdcard, blocks...).

**How to call.** `icon_list()` returns all names; `icon_count()` how many; `icon_name(i)` the name of number `i`.

```python
print(icon_count())            # 33
print(icon_list()[:5])
print(icon_name(14))           # play
```

### `icon_draw(name, x, y, size=24, color=0xFFFFFF)`

Draw a built-in icon, tinted with the colour. See the Icons API page.

**How to call.** **Parameters:** `name` (or number); `x, y` top-left; `size` 8 to 128 pixels; `color` `0xRRGGBB` tint. Draws on the screen (or the current off-screen image).

```python
gfx_clear(0x102030)
icon_draw("play", 10, 10, 32, 0x00FF00)
icon_draw("sdcard", 60, 10, 32, 0x4FC3F7)
gfx_repaint()
```

### `icon_image(name, size=24, color=0xFFFFFF)`

Image id of an icon, for gfx_draw_image.

**How to call.** Same arguments as `icon_draw` but returns an image **id** (cached). Use it with `gfx_draw_image`, `gfx_image_width`, or as a 3D texture.

```python
save_icon = icon_image("save", 24, 0xFFFFFF)
gfx_draw_image(save_icon, 4, 4)
```

### `import icons`

Gallery of all the icons.

**How to call.** `icons.names` is the list of names; `icons.draw(name, x, y, size, color)` and `icons.image(name, size, color)` are shortcuts; `icons.gallery(cols=5, size=24)` draws every icon with its name: a quick way to browse them.

```python
import icons
gfx_clear(0x102030)
icons.gallery(5, 28)
gfx_repaint()
```

### 3D

PY2ME's software 3D engine: X goes right, Y up, Z toward you. Create objects (they return an **id**), set the camera and light once, then in the game loop move the objects, clear the screen, call `g3d_render()` and `gfx_repaint()`. Built in, no import. About 3000 triangles per frame.

### `g3d_cube(size) / g3d_box(w, h, d)`

Add a cube or box; returns an id. X right, Y up, Z toward you.

**How to call.** **Parameters:** `size` (cube) or `w, h, d` (box). **Returns:** an object **id**. Centred on (0, 0, 0). Move it with `g3d_move`.

```python
cube = g3d_cube(1.5)
wall = g3d_box(4, 2, 0.2)
g3d_move(wall, 0, 1, -3)
```

### `g3d_sphere(r, segments=8) / g3d_cylinder(r, h, segments=12)`

Sphere (4-16 segments) or cylinder.

**How to call.** Sphere of radius `r` (4 to 16 segments: more = rounder and slower), cylinder of radius `r` and height `h`.

```python
ball = g3d_sphere(0.5, 10)
post = g3d_cylinder(0.2, 2, 8)
g3d_move(post, 2, 0, 0)
```

### `g3d_pyramid(base, height) / g3d_plane(w, d)`

Square pyramid; flat two-sided floor.

**How to call.** Square pyramid; flat floor `w` by `d` in the XZ plane (visible from both sides).

```python
roof = g3d_pyramid(2, 1.5)
floor = g3d_plane(10, 10)
g3d_move(floor, 0, -1, 0)
```

### `g3d_mesh(vertices, faces)`

Own shape from [(x,y,z),...] and [(a,b,c),...] (counter-clockwise from outside; quads allowed).

**How to call.** **Parameters:** `vertices` a list of `(x, y, z)`; `faces` a list of `(a, b, c)` or `(a, b, c, d)` vertex numbers, **counter-clockwise seen from outside**. Quads are split into triangles. **Returns:** an id.

```python
# a tetrahedron
v = [(0, 1, 0), (-1, -1, 1), (1, -1, 1), (0, -1, -1)]
f = [(0, 1, 2), (0, 2, 3), (0, 3, 1), (1, 3, 2)]
tetra = g3d_mesh(v, f)
g3d_color(tetra, 0xFF8800)
```

### `g3d_load_obj(path)`

Load a Wavefront .obj file (v and f lines).

**How to call.** **Parameter:** `path` of a Wavefront `.obj` file in the storage folder (lines `v`, `vt`, `f`; faces with 3+ corners). **Returns:** an id. Up to 4000 faces.

```python
ship = g3d_load_obj("ship.obj")
g3d_scale(ship, 0.5)
```

### `g3d_move / g3d_rotate / g3d_scale (id, ...)`

Position, rotation in degrees around X, Y, Z, size.

**How to call.** `g3d_move(id, x, y, z)` position; `g3d_rotate(id, rx, ry, rz)` rotation in **degrees** around X, then Y, then Z; `g3d_scale(id, s)` or `g3d_scale(id, sx, sy, sz)`. They set the value (not add to it): keep your own angle variables.

```python
angle = 0
while True:
    angle += 3
    g3d_rotate(cube, 0, angle, 0)
    gfx_clear(0)
    g3d_render(1)
    gfx_repaint()
```

### `g3d_color(id, 0xRRGGBB) / g3d_show(id, flag) / g3d_remove(id)`

Colour, hide, delete.

**How to call.** `g3d_color(id, 0xRRGGBB)` sets the colour; `g3d_show(id, False)` hides, `True` shows; `g3d_remove(id)` deletes the object.

```python
g3d_color(cube, 0x3399FF)
g3d_show(cube, False)
g3d_remove(cube)
```

### `g3d_camera(x, y, z, tx=0, ty=0, tz=0) / g3d_fov(deg)`

Camera position, target point and field of view.

**How to call.** `g3d_camera(x, y, z, tx, ty, tz)`: the eye is at `x, y, z` and looks at `tx, ty, tz` (default the origin). `g3d_fov(deg)`: field of view 10 to 150 (default 60; smaller zooms in). Keep the camera outside your objects.

```python
import math
t = 0
while True:
    t += 2
    cx = 6 * math.sin(math.radians(t))
    cz = 6 * math.cos(math.radians(t))
    g3d_camera(cx, 2, cz)       # orbit around the origin
    gfx_clear(0)
    g3d_render(1)
    gfx_repaint()
```

### `g3d_light(x, y, z)`

Direction toward the light (flat shading).

**How to call.** The direction **toward** the light (default from the upper left). Faces turned to it are bright, others darker.

```python
g3d_light(0, 1, 0)             # light from above
```

### `g3d_axes(length) / g3d_axes(False)`

Draw the X (red), Y (green), Z (blue) axes.

**How to call.** `g3d_axes(length)` draws the three axes from the origin on every `g3d_render`: **X red, Y green, Z blue**. `g3d_axes(False)` hides them.

```python
g3d_axes(2)                    # 2 units long
```

### `g3d_render(mode=1)`

Draw the scene: 0 wire, 1 solid, 2 solid + edges. Returns triangles drawn (max about 3000).

**How to call.** **Parameter:** `mode` 0 = wireframe, 1 = solid, 2 = solid with black edges. **Returns:** the number of triangles drawn. Faces are sorted far to near. Clear the screen first, call `gfx_repaint()` after.

```python
gfx_clear(0x101820)
n = g3d_render(2)
gfx_color(0xFFFFFF)
gfx_text(str(n) + " triangles", 4, 4)
gfx_repaint()
```

### `g3d_project(x, y, z)`

Screen position (sx, sy) of a 3D point, or None behind the camera.

**How to call.** **Returns:** `(sx, sy)`, the screen position of a 3D point, or `None` if it is behind the camera. Use it to write labels next to objects.

```python
p = g3d_project(0, 1, 0)
if p:
    gfx_text("top", p[0], p[1])
```

### `g3d_texture(id, image)`

Texture an object with an image id (gfx_load_image, gfx_new_image, icon_image). None removes it.

**How to call.** **Parameters:** object `id`; `image` an image id from `gfx_load_image`, `gfx_new_image` or `icon_image` (or `None` to remove the texture). Shapes have texture coordinates already. Small textures (32 to 128 pixels) are fastest.

```python
brick = gfx_load_image("brick.png")
box = g3d_box(2, 1, 1)
g3d_texture(box, brick)
```

### `g3d_mesh(vertices, faces, uvs=None)`

Third argument: one (u, v) per vertex for textures.

**How to call.** Third argument for textures: a list with one `(u, v)` per vertex, each from 0 to 1 (`v` counts downward).

```python
v = [(-1, -1, 0), (1, -1, 0), (1, 1, 0), (-1, 1, 0)]
f = [(0, 1, 2, 3)]
uv = [(0, 1), (1, 1), (1, 0), (0, 0)]
quad = g3d_mesh(v, f, uv)
g3d_texture(quad, gfx_load_image("sign.png"))
```

### `g3d_reset()`

Empty the scene and reset camera and light.

**How to call.** Deletes every object and puts the camera, field of view and light back to their defaults.

```python
g3d_reset()
level1 = g3d_cube(1)
```

### M3G

Optional JSR-184 models. Needs the M3GBridge class in your build (optional/m3g) and a phone with M3G; otherwise `m3g_available()` is False. Built in, no import.

### `m3g_available() / m3g_load(path) / m3g_render(world)`

Optional JSR-184 models (needs the M3G bridge). Also m3g_animate, m3g_rotate, m3g_camera.

**How to call.** `m3g_available()` is `True` when the phone has M3G and the bridge is in the build. `m3g_load(path)` loads a `.m3g` file (a name in the storage folder, or `/name.m3g` inside the JAR) and returns a world number. Then `m3g_animate(world, ms)`, `m3g_rotate(world, angle, x, y, z)`, `m3g_camera(world, x, y, z)` and `m3g_render(world)`.

```python
if m3g_available():
    w = m3g_load("robot.m3g")
    t = 0
    while True:
        t += 40
        m3g_animate(w, t)
        m3g_rotate(w, 2, 0, 1, 0)
        m3g_render(w)
        gfx_repaint()
else:
    print("no M3G: use g3d_* instead")
```

### pygame

A mini-pygame for porting desktop games. `import pygame`; it draws on the same game canvas as `gfx_*`. Start with `pygame.init()` and `pygame.display.set_mode(...)`.

### `pygame.init / quit / display.set_mode / flip`

Start, stop, open the window, show the frame.

**How to call.** Start with `pygame.init()` and `screen = pygame.display.set_mode((240, 320))`. Draw on `screen`, then `pygame.display.flip()` shows the frame. `pygame.quit()` ends.

```python
import pygame
pygame.init()
screen = pygame.display.set_mode((240, 320))
screen.fill((20, 30, 40))
pygame.display.flip()
```

### `pygame.Surface, Rect`

Off-screen surfaces and rectangles with usual attributes.

**How to call.** `pygame.Surface((w, h))` is an off-screen picture (`fill`, `blit`, `get_width`...). `pygame.Rect(x, y, w, h)` has `x y w h left right top bottom center`, `colliderect(other)`, `collidepoint(x, y)`, `move(dx, dy)`.

```python
import pygame
a = pygame.Rect(10, 10, 30, 30)
b = pygame.Rect(30, 30, 30, 30)
print(a.colliderect(b))          # True
```

### `pygame.draw.rect / circle / line / polygon / ellipse`

Drawing.

**How to call.** `pygame.draw.rect(screen, color, rect, width=0)`, `circle(screen, color, center, radius)`, `line(screen, color, start, end)`, `polygon(screen, color, points)`, `ellipse(screen, color, rect)`. `width=0` fills.

```python
pygame.draw.rect(screen, (255, 0, 0), pygame.Rect(10, 10, 50, 30))
pygame.draw.circle(screen, (255, 255, 0), (120, 100), 25)
pygame.display.flip()
```

### `pygame.font.SysFont / Font + render`

Text.

**How to call.** `font = pygame.font.SysFont(None, 20)` then `img = font.render("text", True, (255, 255, 255))` and `screen.blit(img, (x, y))`.

```python
font = pygame.font.SysFont(None, 20)
img = font.render("Score: 10", True, (255, 255, 255))
screen.blit(img, (4, 4))
pygame.display.flip()
```

### `pygame.image.load(path)`

Load an image (storage, absolute path or JAR).

**How to call.** **Returns:** a Surface to `blit`. The file is read from the storage folder (or the JAR).

```python
ship = pygame.image.load("ship.png")
screen.blit(ship, (100, 250))
```

### `pygame.event.get, pygame.key.get_pressed, pygame.mouse.get_pos`

Events, keys and touch.

**How to call.** `for event in pygame.event.get():` gives events (`event.type == pygame.QUIT`, `KEYDOWN` with `event.key`); `pygame.key.get_pressed()` gives the held keys (`keys[pygame.K_LEFT]`); `pygame.mouse.get_pos()` the touch position.

```python
keys = pygame.key.get_pressed()
if keys[pygame.K_LEFT]:
    x -= 3
```

### `pygame.time.Clock().tick(fps)`

Frame pacing.

**How to call.** Create `clock = pygame.time.Clock()` once, then call `clock.tick(30)` each frame to keep about 30 frames per second.

```python
clock = pygame.time.Clock()
while True:
    # ... draw ...
    clock.tick(30)
```

### `pygame.sprite.Sprite / Group`

Sprites and collisions.

**How to call.** Subclass `pygame.sprite.Sprite`, give it `image` and `rect`, add instances to a `pygame.sprite.Group()`, then `group.update()` and `group.draw(screen)`.

```python
class Ball(pygame.sprite.Sprite):
    def __init__(self):
        pygame.sprite.Sprite.__init__(self)
        self.image = pygame.Surface((10, 10))
        self.image.fill((255, 255, 255))
        self.rect = self.image.get_rect()
    def update(self):
        self.rect.x += 2

balls = pygame.sprite.Group()
balls.add(Ball())
```

### Network

Web access through the phone's connection. Built-in functions, no import (the `requests` module is a wrapper). Each call may ask the phone for network permission. In Settings the proxy mode is Off, Auto or Always: Auto tries the site directly and falls back to the DASH proxy when it is blocked or uses https. Pages are limited to 256 KB.

### `http_get(url, headers=None)`

Downloads a page as text. Goes through the DASH proxy when the site blocks the phone or uses https.

**How to call.** **Parameters:** `url`; `headers` an optional dict. **Returns:** the page as text. Raises `IOError` when the server answers 400 or more, or the network fails. https and blocked sites go through the proxy (Settings).

```python
try:
    page = http_get("https://example.com")
    print(len(page), "characters")
except IOError as e:
    print("failed:", e)
```

### `http_post(url, data, content_type=None, headers=None)`

POST text, a dict (form) or a list of bytes; returns the answer as text.

**How to call.** **Parameters:** `url`; `data` a text, a dict (sent as a web form) or a list of bytes; `content_type` (for example `application/json`). **Returns:** the answer text.

```python
answer = http_post("https://httpbin.org/post", {"name": "Ann", "score": 12})
print(answer[:80])
import json
http_post("https://httpbin.org/post", json.dumps({"a": 1}), "application/json")
```

### `http_request(method, url, data=None, headers=None, content_type=None)`

Any request; returns (status, text, content_type).

**How to call.** For full control. **Returns:** a tuple `(status, text, content_type)` and does **not** raise on HTTP errors, so you can read the status yourself.

```python
status, text, kind = http_request("GET", "https://example.com/missing")
if status == 404:
    print("not found")
```

### `html_to_text(html)`

Readable text from an HTML page (links kept as [url]).

**How to call.** **Parameter:** an HTML page as text. **Returns:** readable text: scripts and styles are removed, paragraphs and list items become lines, links are kept as `text [url]`, entities like `&amp;` are decoded.

```python
print(html_to_text(http_get("https://example.com"))[:500])
```

### `url_encode(text_or_dict)`

URL / form encoding.

**How to call.** A text becomes URL-safe (`a b` -> `a%20b`); a dict becomes a query string (`k=v&k2=v2`).

```python
url = "https://example.com/search?" + url_encode({"q": "py2me games", "page": 2})
print(url)
```

### `net_proxy("auto" / "always" / "off")`

Proxy mode for this run (default from Settings).

**How to call.** Changes the proxy mode for this run and returns the current mode. `"auto"` (default): direct first, proxy if blocked or https. `"always"`: always the proxy. `"off"`: never. Call it with no argument to read the mode.

```python
print(net_proxy())              # auto
net_proxy("always")
```

### `import requests`

requests.get / post with .status_code, .text, .json() - same code as on a PC.

**How to call.** The same names as the desktop `requests`: `requests.get(url, params=None, headers=None)`, `requests.post(url, data=None, json=None)`. The response has `.status_code`, `.ok`, `.text`, `.json()` and `.raise_for_status()`.

```python
import requests
r = requests.get("https://api.example.com/items", params={"limit": 3})
if r.ok:
    for item in r.json():
        print(item)
```

### Libraries

Built-in library subsets written in plain Python. `import` them like any module. You can read their source in Updates & libraries > Libraries > Built-in. Your own file with the same name (for example `queue.py` in the storage folder) takes priority.

### `import re`

Regular expressions: match, search, findall, sub, split, compile.

**How to call.** `re.search(pattern, text)` finds the first match (a Match object or `None`); `re.findall` returns all matches; `re.sub(pattern, repl, text)` replaces; `re.split`; `re.compile(pattern)` for reuse. Supports groups, named groups `(?P<n>...)`, `|`, `* + ? {n,m}` (and lazy `*?`), `\d \w \s \b`, `^ $`, lookahead, flags `re.I re.M re.S`. Not supported: lookbehind.

```python
import re
m = re.search(r"(\d{4})-(\d\d)-(\d\d)", "due 2026-12-13")
if m:
    print(m.group(1), m.groups())          # 2026 ('2026', '12', '13')
print(re.findall(r"\w+@\w+\.com", "a@x.com, b@y.com"))
print(re.sub(r"\s+", " ", "too    many   spaces"))
```

### `import json`

Convert Python data to text and back: dumps, loads, dump, load.

**How to call.** `json.dumps(obj, indent=None)` returns text; `json.loads(text)` returns lists, dicts, numbers, strings, `True`, `False`, `None`; `json.dump(obj, f)` and `json.load(f)` use an open file. Bad text raises `json.JSONDecodeError` (a `ValueError`).

```python
import json
save = {"level": 3, "items": ["key", "map"], "alive": True}
file_write("save.json", json.dumps(save, indent=2))
back = json.loads(file_read("save.json"))
print(back["level"], back["items"])
```

### `import datetime`

Dates and times: date, datetime, timedelta.

**How to call.** `datetime.datetime.now()` gives the phone clock (UTC; set `datetime.utc_offset_hours = 1` for local time). Build dates with `date(y, m, d)`; add `timedelta(days=, hours=, minutes=, seconds=)`; subtract two dates for a timedelta; `strftime('%Y-%m-%d %H:%M')`, `isoformat()`, `weekday()` (0 = Monday).

```python
import datetime
datetime.utc_offset_hours = 1
now = datetime.datetime.now()
print(now.strftime("%A %d %B %Y, %H:%M"))
d = datetime.date(2026, 12, 25) - datetime.date(2026, 12, 13)
print(d.days, "days to Christmas")
```

### `import collections`

defaultdict, Counter, deque, OrderedDict, namedtuple.

**How to call.** `defaultdict(list)` creates missing keys on first use; `Counter(items)` counts, `.most_common(n)`; `deque` is a double-ended queue (`appendleft`, `popleft`, `maxlen`); `namedtuple('P', 'x y')` makes small record classes.

```python
from collections import Counter, defaultdict, deque
print(Counter("mississippi").most_common(2))     # [('i', 4), ('s', 4)]
groups = defaultdict(list)
for w in ["ant", "bee", "ape"]:
    groups[w[0]].append(w)
print(dict(groups.items()))
q = deque([1, 2, 3], maxlen=3)
q.append(4)
print(list(q))                                    # [2, 3, 4]
```

### `import itertools`

Lazy and combinatorial iterators.

**How to call.** Lazy (and endless): `count(start, step)`, `cycle(items)`, `repeat(x, n)`, `chain(a, b)`, `islice(it, stop)`, `accumulate`, `takewhile`, `dropwhile`, `starmap`, `compress`, `pairwise`, `tee`. Computed at once: `product`, `permutations`, `combinations`, `combinations_with_replacement`, `zip_longest`, `groupby`.

```python
import itertools as it
print(list(it.islice(it.count(10, 5), 4)))       # [10, 15, 20, 25]
print(list(it.permutations("abc", 2))[:3])
print(list(it.accumulate([1, 2, 3, 4])))          # [1, 3, 6, 10]
```

### `import functools`

reduce, partial, lru_cache, wraps, cmp_to_key.

**How to call.** `reduce(f, items, start)` folds a list; `partial(f, a)` fixes arguments; `lru_cache` (as `@functools.lru_cache`) remembers results of a function with simple arguments; `cmp_to_key` turns an old comparison function into a sort key.

```python
import functools
print(functools.reduce(lambda a, b: a * b, [1, 2, 3, 4]))     # 24

@functools.lru_cache()
def fib(n):
    return n if n < 2 else fib(n - 1) + fib(n - 2)
print(fib(80))
```

### `import string`

Letter and digit constants, capwords.

**How to call.** `string.ascii_letters`, `ascii_lowercase`, `ascii_uppercase`, `digits`, `hexdigits`, `punctuation`, `whitespace`, `printable`, and `capwords(text)`.

```python
import string, random
code = "".join([random.choice(string.ascii_uppercase + string.digits) for i in range(6)])
print(code, string.capwords("hello big world"))
```

### `import copy`

copy and deepcopy.

**How to call.** `copy.copy(x)` copies one level; `copy.deepcopy(x)` copies lists, dicts, tuples and sets all the way down.

```python
import copy
a = [[1, 2], [3]]
b = copy.deepcopy(a)
b[0].append(99)
print(a, b)                                       # [[1, 2], [3]] [[1, 2, 99], [3]]
```

### `import typing / __future__ / abc`

Names so desktop code imports cleanly.

**How to call.** `typing` provides `List, Dict, Optional, Any, Callable...` (annotations are ignored by PY2ME); `from __future__ import annotations, print_function, division` is accepted; `abc` has `ABC` and `abstractmethod` (not enforced).

```python
from __future__ import annotations
from typing import List, Optional

def first(items: List[int]) -> Optional[int]:
    return items[0] if items else None
print(first([4, 5]), first([]))
```

### `import textwrap`

wrap, fill, dedent, indent, shorten.

**How to call.** `wrap(text, width)` returns lines; `fill` returns one text with newlines; `shorten(text, width)` cuts with `[...]`. Handy to fit text on a small screen.

```python
import textwrap
for line in textwrap.wrap("PY2ME runs Python on very small screens", 16):
    print(line)
```

### `import hashlib`

md5, sha1, sha256 hashes.

**How to call.** `hashlib.sha256(text).hexdigest()` returns the hash as hex text; `.digest()` a list of byte values; `.update(more)` adds data. Slow on phones, fine for short data (passwords, file checks, save-file signatures). Input: a text (UTF-8) or a list of byte values.

```python
import hashlib
print(hashlib.md5("abc").hexdigest())            # 900150983cd24fb0d6963f7d28e17f72
h = hashlib.sha256()
h.update("level=3;")
h.update("score=900")
print(h.hexdigest()[:16])
```

### `import base64 / binascii`

Base64 and hex text for byte lists.

**How to call.** PY2ME has no `bytes` type: bytes are **lists of ints 0..255**. `base64.b64encode(data)` returns a text; `base64.b64decode(text)` returns a list; `base64.bytes_to_str(list)` decodes UTF-8 text. `binascii.hexlify(data)`, `unhexlify(text)`, `crc32(data)`.

```python
import base64, binascii
t = base64.b64encode("Hello")
print(t)                                          # SGVsbG8=
print(base64.bytes_to_str(base64.b64decode(t)))   # Hello
print(binascii.hexlify("Hi"), binascii.crc32("Hi"))
```

### `import struct`

Pack numbers into bytes and back.

**How to call.** `struct.pack(fmt, ...)` returns a list of bytes; `struct.unpack(fmt, data)` a tuple; `struct.calcsize(fmt)`. Format characters `b B h H i I l L q Q ? s x`, with `<` little-endian, `>` big-endian. Use it to read and write binary file formats with `file_read_bytes` / `file_write_bytes`.

```python
import struct
data = struct.pack("<hI", -2, 70000)
file_write_bytes("rec.bin", data)
print(struct.unpack("<hI", file_read_bytes("rec.bin")))   # (-2, 70000)
```

### `import heapq / bisect`

Priority queues and sorted-list search.

**How to call.** `heapq.heappush(h, x)`, `heappop(h)`, `heapify`, `nsmallest`, `nlargest` (a heap is a plain list). `bisect.bisect_left / bisect_right(sorted_list, x)` find a position; `insort(sorted_list, x)` inserts keeping order.

```python
import heapq, bisect
h = []
for x in [5, 1, 4]:
    heapq.heappush(h, x)
print(heapq.heappop(h))                           # 1
scores = [10, 20, 30]
bisect.insort(scores, 25)
print(scores)                                     # [10, 20, 25, 30]
```

### `import operator`

Operators as functions: itemgetter, attrgetter...

**How to call.** `operator.add(a, b)`, `mul`, `eq`, `lt`..., `itemgetter(key)` for `sorted(key=...)`, `attrgetter('name')`, `methodcaller('upper')`.

```python
import operator
rows = [("Cy", 7), ("Ann", 9), ("Bob", 3)]
print(sorted(rows, key=operator.itemgetter(1)))
```

### `import io`

StringIO and BytesIO: files in memory.

**How to call.** `io.StringIO(text)` acts like an open text file (`read`, `readline`, `write`, `getvalue`, `seek`); handy to test code that expects a file, or to build text with `csv`. `BytesIO` holds a list of bytes.

```python
import io
f = io.StringIO("line1\nline2\n")
print(f.readline().strip(), f.readline().strip())
```

### `import csv`

Read and write comma-separated tables.

**How to call.** `csv.reader(lines)` gives rows (lists); `csv.DictReader(lines)` gives dicts using the first row as names; `csv.writer(file_like)` and `csv.DictWriter` write with correct quoting. Pass `file_read(name).split('\n')` as the lines, and an `io.StringIO` to collect output.

```python
import csv, io
out = io.StringIO()
w = csv.writer(out)
w.writerow(["name", "score"])
w.writerow(["Ann, the great", 12])
file_write("scores.csv", out.getvalue())
for row in csv.reader(file_read("scores.csv").split("\n")):
    print(row)
```

### `import statistics`

mean, median, mode, stdev, variance.

**How to call.** `mean`, `median`, `median_low`, `median_high`, `mode`, `multimode`, `pstdev`, `pvariance`, `stdev`, `variance` on a list of numbers.

```python
import statistics as st
data = [2, 4, 4, 4, 5, 5, 7, 9]
print(st.mean(data), st.median(data), st.mode(data), st.pstdev(data))
```

### `import fractions`

Exact fractions.

**How to call.** `Fraction(1, 3)`, `Fraction('3/4')`, `Fraction('0.75')`; add, subtract, multiply, divide, compare, `**`, `limit_denominator(n)`, `float(f)`. Numerator and denominator can be big integers.

```python
from fractions import Fraction
x = Fraction(1, 3) + Fraction(1, 6)
print(x, float(x))                                # 1/2 0.5
```

### `import contextlib`

contextmanager, suppress, closing.

**How to call.** `@contextlib.contextmanager` turns a generator with one `yield` into something you can use with `with`; `suppress(Error)` ignores an error; `closing(obj)` calls `obj.close()` at the end.

```python
import contextlib

@contextlib.contextmanager
def banner(title):
    print("== " + title + " ==")
    yield
    print("== end ==")

with banner("Level 1"):
    print("playing")
```

### `import types / uuid / secrets`

SimpleNamespace, random identifiers.

**How to call.** `types.SimpleNamespace(a=1)` makes an object with attributes; `uuid.uuid4()` a random id; `secrets.token_hex(8)`, `secrets.choice(seq)`. `secrets` and `uuid` are random but **not cryptographically secure** on a phone.

```python
import types, uuid, secrets
p = types.SimpleNamespace(x=1, y=2)
print(p.x + p.y, str(uuid.uuid4())[:8], secrets.token_hex(4))
```

### `import calendar`

Leap years, month length, weekday, text calendar.

**How to call.** `isleap(y)`, `monthrange(y, m)` -> `(weekday of day 1, days in month)`, `weekday(y, m, d)` (0 = Monday), `monthcalendar(y, m)`, `month(y, m)` a printable calendar.

```python
import calendar
print(calendar.month(2026, 12))
print(calendar.isleap(2028), calendar.monthrange(2026, 2))
```

### `import html / fnmatch / pprint`

Escape HTML, match file names, print nested data.

**How to call.** `html.escape(text)` / `html.unescape(text)`; `fnmatch.fnmatch(name, '*.png')` and `fnmatch.filter(names, pattern)`; `pprint.pprint(obj)` prints long lists and dicts over several lines.

```python
import fnmatch, html
pics = fnmatch.filter(file_listdir(""), "*.png")
print(pics, html.escape("<b>Tom & Jerry</b>"))
```

### `import queue / threading`

Queues, and sequential 'threads'.

**How to call.** `queue.Queue` (FIFO), `LifoQueue`, `PriorityQueue` with `put`, `get`, `empty`; `get()` on an empty queue raises `queue.Empty` (there is no waiting). `threading.Thread(target=f).start()` runs `f` **immediately, to the end** (no real threads); `Lock`, `Event`, `Semaphore` exist so desktop code runs.

```python
import queue
q = queue.Queue()
q.put("job1")
q.put("job2")
while not q.empty():
    print(q.get())
```

### `import enum / logging`

Named constants, simple logging.

**How to call.** `enum.make('Color', 'RED GREEN BLUE')` builds an enumeration (members have `.name` and `.value`; `Color.members()`, `Color.lookup(2)`). `logging.basicConfig(level=logging.INFO)` then `logging.getLogger('game').info('text %s', x)`; `filename=` appends to a file.

```python
import enum, logging
Color = enum.make("Color", "RED GREEN BLUE")
print(Color.GREEN.name, Color.GREEN.value)        # GREEN 2
logging.basicConfig(level=logging.INFO)
logging.getLogger("game").info("started with %s", Color.RED.name)
```

### PyS60

Subsets of the Python for S60 modules. `import` them by name. They draw on the PY2ME game screen and read keys through key_codes.

### `import e32, appuifw, graphics, key_codes, audio, sysinfo`

Subsets of the PyS60 modules (see the PyS60 lesson).

**How to call.** Import them like normal modules (see the PyS60 lesson). `appuifw.Canvas` + `graphics.Image` give a canvas you draw on; `e32.Ao_lock().wait()` runs the event loop; `key_codes` has the key numbers for `canvas.bind`.

```python
import appuifw, e32
appuifw.note(u"Hello from PyS60 names", "info")
name = appuifw.query(u"Your name", "text")
print("Hello", name)
```

### `appuifw.note / query / popup_menu`

Dialogs as text prompts.

**How to call.** `appuifw.note(text, 'info')` prints a message; `appuifw.query(label, 'text' | 'number' | 'float' | 'query')` asks (`'query'` answers yes/no with True/False); `appuifw.popup_menu(list)` and `selection_list(list)` show a numbered list and return the chosen index (or `None`).

```python
import appuifw
n = appuifw.query(u"How many?", "number")
i = appuifw.popup_menu([u"Easy", u"Hard"], u"Level")
appuifw.note(u"You chose %d x level %s" % (n, i), "info")
```

### `appuifw.Canvas + graphics.Image`

A drawing surface with key events.

**How to call.** `img = graphics.Image.new((w, h))`; draw with `img.clear(color)`, `line`, `rectangle(box, outline=, fill=)`, `ellipse`, `polygon`, `point`, `text((x, y), u'text', fill=)`, `blit(other, target=(x, y))`; show it with `canvas.blit(img)`. `canvas = appuifw.Canvas(redraw_callback=f)`, `canvas.bind(key_code, callback)`, then `appuifw.app.body = canvas` and `e32.Ao_lock().wait()` runs the loop. Colours: `0xRRGGBB` or `(r, g, b)`; text `y` is the baseline.

```python
import appuifw, e32, graphics
from key_codes import EKeyLeftArrow, EKeyRightArrow
img = graphics.Image.new((240, 320))
x = 100
def left():
    global x
    x -= 8
def right():
    global x
    x += 8
def draw(rect):
    img.clear(0)
    img.rectangle((x, 150, x + 40, 190), fill=0x00AAFF)
    canvas.blit(img)
canvas = appuifw.Canvas(redraw_callback=draw)
canvas.bind(EKeyLeftArrow, left)
canvas.bind(EKeyRightArrow, right)
appuifw.app.body = canvas
lock = e32.Ao_lock()
appuifw.app.exit_key_handler = lock.signal
lock.wait()
```

### `e32.ao_sleep / Ao_lock`

Waiting and the event loop.

**How to call.** `e32.ao_sleep(seconds, callback=None)` waits (then calls `callback`); `e32.ao_yield()` gives time to the system; `lock = e32.Ao_lock()`, `lock.wait()` runs the event loop (redraws the Canvas, reads keys, shows a Listbox menu) until `lock.signal()` is called. PY2ME has one thread: the call blocks.

```python
import e32
e32.ao_sleep(1.5)
print("1.5 seconds later")
```

### `key_codes`

Key numbers for Canvas.bind.

**How to call.** Constants such as `EKeyLeftArrow`, `EKeyRightArrow`, `EKeyUpArrow`, `EKeyDownArrow`, `EKeySelect`, `EKeyLeftSoftkey`, `EKeyRightSoftkey`, `EKey0` to `EKey9`, `EKeyStar`, `EKeyHash`, and scan codes `EScancodeLeftArrow...`, `EScancodeA` to `EScancodeZ`. Use them with `canvas.bind(code, function)` or the `event['keycode']` of an event callback.

```python
import key_codes
print(key_codes.EKeySelect, key_codes.EScancodeLeftArrow)
```

### `audio.Sound / sysinfo`

Play a sound file; screen size.

**How to call.** `s = audio.Sound.open(file)`, `s.play(times=1)`, `s.stop()`, `s.set_volume(0..100)`, `s.close()`. `sysinfo.display_pixels()` returns `(width, height)`; other `sysinfo` functions return harmless fixed values (a Java ME phone does not expose them).

```python
import audio, sysinfo
s = audio.Sound.open("beep.wav")
s.set_volume(60)
s.play()
print(sysinfo.display_pixels())
```


---

# Python from beginner to expert

*A course for PY2ME - the pocket Python for J2ME phones*

DASH ANIMATION V2 - 2026-12-09

---

## How to use this course

This course goes from your **first `print`** to **expert** techniques: game architecture, data structures, saving, performance and tests. It is written for **PY2ME**, so every example runs on a Java phone (MIDP 2.0 / CLDC 1.1).

- **Beginner** (chapters 1 to 8): variables, text, conditions, loops, lists, functions.
- **Intermediate** (9 to 13): dictionaries, comprehensions, errors, files, modules.
- **Advanced** (14 to 19): classes, inheritance, special methods, closures, decorators, recursion, iterators.
- **Expert** (20 to 25): game architecture, algorithms, save formats, performance, tests and a final project.

### Method

1. Open PY2ME, choose **Editor** and press **5** to type (or paste) the code.
2. Press **Run** (left soft key or `#`). The output appears in the console.
3. Change the example, run again, watch. **You learn by breaking code.**
4. Do each chapter's **exercise** before reading the **solution**.

> The "Output" blocks were produced by really running the code. Comments inside the code are in English because the code is the same in every language.

### What PY2ME understands (and does not)

PY2ME runs a large subset of Python 3. Think of it as a "pocket" Python:

| Yes | No |
|---|---|
| `int` (any size), `float`, `str`, `list`, `tuple`, `dict`, `set` | OpenGL ES, `dataclasses`, `async`, `match` |
| `if`, `for`, `while`, `try`, `with`, `def`, `class`, `lambda`, `yield` | lazy generator *expressions* (built at once) |
| comprehensions, f-strings, decorators, closures | the parts of the standard library that are not among the built-in subsets |
| `math`, `random`, `time`, `os`, `sys`, `pygame` (mini), `re`, `json`, `datetime`, `collections`, `itertools`... | `@staticmethod`, `@classmethod`, `@property` |
| files (`open`, `file_*`), sound (`snd_*`), graphics (`gfx_*`), 3D (`g3d_*`), web (`http_*`) | textured 3D with perspective correction |

>! A phone is **slow** and has **little memory**: keep programs short, avoid huge loops and print little text at a time.

## Contents

**Level 1 - Beginner**

1. Chapter 1 - Your first program
2. Chapter 2 - Variables and types
3. Chapter 3 - Calculations and comparisons
4. Chapter 4 - Text
5. Chapter 5 - Conditions
6. Chapter 6 - Loops
7. Chapter 7 - Lists
8. Chapter 8 - Functions

**Level 2 - Intermediate**

9. Chapter 9 - Tuples, dictionaries and sets
10. Chapter 10 - Comprehensions and tools
11. Chapter 11 - Errors and exceptions
12. Chapter 12 - Files
13. Chapter 13 - Modules and packages

**Level 3 - Advanced**

14. Chapter 14 - Classes and objects
15. Chapter 15 - Inheritance and polymorphism
16. Chapter 16 - Special methods
17. Chapter 17 - Closures and decorators
18. Chapter 18 - Recursion and classic algorithms
19. Chapter 19 - Home-made iterators

**Level 4 - Expert**

20. Chapter 20 - Game architecture
21. Chapter 21 - Data structures and algorithms
22. Chapter 22 - Saving and file formats
23. Chapter 23 - Performance and memory
24. Chapter 24 - Tests and debugging
25. Chapter 25 - Final project and roadmap

**Level 5 - PY2ME in depth**

26. Chapter 26 - Big numbers and mathematics
27. Chapter 27 - Lazy generators
28. Chapter 28 - 3D games
29. Chapter 29 - Using libraries
30. Chapter 30 - The web: download and send data
31. Chapter 31 - Package, share and publish


## Level 1 - Beginner

*Variables, text, conditions, loops, lists and functions.*


### Chapter 1 - Your first program

A program is a list of instructions the computer runs from top to bottom. The simplest one: show text with `print()`.

```python
print("Hello, PY2ME!")
print("2 + 3 =", 2 + 3)
# a comment: Python ignores it
```

**Output:**

```text
Hello, PY2ME!
2 + 3 = 5
```


- `print(a, b)` shows the values separated by a space.
- Text goes between quotes `"..."` or `'...'`.
- A `#` starts a **comment**: Python ignores it. Write comments to remember why you did something.

**Remember:** one instruction per line; errors show the line number; **Check syntax** (editor menu) finds typos before you run.

**Exercise:** print your first name on one line, then the result of `6 * 7` on the next.


**Solution:**

```python
print("Ana")
print(6 * 7)
```

**Output:**

```text
Ana
42
```



### Chapter 2 - Variables and types

A **variable** is a name that holds a value. You create it with `=`, with no type declaration: Python works it out.

```python
age = 15
price = 2.5
name = "Ana"
ready = True
print(name, age, price, ready)
print(isinstance(age, int), isinstance(price, float), isinstance(name, str))
age = age + 1
print("next year:", age)
```

**Output:**

```text
Ana 15 2.5 True
True True True
next year: 16
```


The basic types are `int` (whole number), `float` (decimal), `str` (text) and `bool` (`True` / `False`). To convert: `int()`, `float()`, `str()`, `bool()`.

```python
n = int("42") + 8
s = str(n) + "!"
print(n, s)
print(float("3.5") * 2)
print(bool(0), bool(""), bool("hi"), bool(7))
```

**Output:**

```text
50 50!
7.0
False False True True
```


`input()` asks the user a question and **always returns text**: convert with `int()` to calculate. In PY2ME, `input()` opens the phone's text box.

```python
name = input("Name? ")
age = int(input("Age? "))
print(f"Hi {name}, next year you will be {age + 1}")
```

**Output:**

```text
Name? Ana
Age? 12
Hi Ana, next year you will be 13
```


**Remember:** name things clearly (`score`, not `s`); `int("abc")` raises an error (see chapter 11).

**Exercise:** ask for a price (integer) and a quantity, then print the total.


**Solution:**

```python
price = int(input("Price? "))
qty = int(input("Quantity? "))
print("Total:", price * qty)
```

**Output:**

```text
Price? 4
Quantity? 3
Total: 12
```



### Chapter 3 - Calculations and comparisons

Python calculates with `+ - * /`, plus three very useful operators: `//` (whole division), `%` (remainder) and `**` (power). Comparisons (`< <= > >= == !=`) give a boolean, which you combine with `and`, `or`, `not`.

```python
print(7 + 2, 7 - 2, 7 * 2, 7 / 2, 7 // 2, 7 % 2, 2 ** 10)
print(-7 // 2, -7 % 2)
print(2 + 3 * 4, (2 + 3) * 4)
print(5 > 3, 5 == 5, 5 != 5, 3 <= 2)
print(True and False, True or False, not True)
print(1 < 2 < 3)
```

**Output:**

```text
9 5 14 3.5 3 1 1024
-4 1
14 20
True True False False
False True False
True
```


- `/` always gives a decimal; `//` gives a whole number (rounded down, even for negatives).
- `%` tests parity (`n % 2 == 0`) and makes a counter "wrap around".
- You can chain: `1 < x < 10`.

**Remember:** parentheses set the order; `=` assigns, `==` compares.

**Exercise:** write `is_leap(year)`: a year is a leap year if divisible by 4, except centuries not divisible by 400.


**Solution:**

```python
def is_leap(year):
    return year % 4 == 0 and (year % 100 != 0 or year % 400 == 0)

print(is_leap(1900), is_leap(2000), is_leap(2024))
```

**Output:**

```text
False True True
```



### Chapter 4 - Text

Text (`str`) is a sequence of characters numbered from 0. You can **slice** it (`s[0:4]`), measure it (`len`), search it (`in`, `find`) and transform it (`upper`, `replace`, `split`, `join`). It never changes in place: every method returns a **new** string.

```python
s = "PY2ME rocks"
print(len(s), s[0], s[-1], s[0:4], s[5:])
print(s.upper(), s.lower(), s.replace("rocks", "works"))
words = s.split()
print(words, "-".join(words))
print(s.find("rocks"), s.startswith("PY"), "ME" in s)
name = "Ana"
score = 9
pi = 3.14159
ch = "x"
print(f"{name} scored {score} points")
print(f"{pi:.2f} | {score:5d} | {ch:>3}")
print("%s has %d points" % (name, score))
```

**Output:**

```text
11 P s PY2M  rocks
PY2ME ROCKS py2me rocks PY2ME works
['PY2ME', 'rocks'] PY2ME-rocks
6 True True
Ana scored 9 points
3.14 |     9 |   x
Ana has 9 points
```


To put values inside text use **f-strings**: `f"{name} has {score} points"`. After a colon, a format: `.2f` (2 decimals), `5d` (width 5), `>3` (right-aligned).

**Remember:** `s[-1]` is the last character; `"-".join(items)` glues; `s.split()` cuts on spaces.

**Exercise:** count the vowels in a sentence and print it in upper case.


**Solution:**

```python
sentence = "Python on a phone"
vowels = 0
for ch in sentence.lower():
    if ch in "aeiou":
        vowels += 1
print(vowels, sentence.upper())
```

**Output:**

```text
5 PYTHON ON A PHONE
```



### Chapter 5 - Conditions

A **condition** runs a block only if it is true. The block is **indented** (shifted right, 4 spaces); indentation is part of the syntax.

```python
temp = 18
if temp < 10:
    print("cold")
elif temp < 25:
    print("nice")
else:
    print("hot")

def grade(points):
    if points >= 90:
        return "A"
    elif points >= 70:
        return "B"
    return "C"

print(grade(95), grade(72), grade(40))
label = "adult" if temp >= 18 else "child"
print(label, 3 in [1, 2, 3], "z" not in "abc")
```

**Output:**

```text
nice
A B C
adult True True
```


- `if` / `elif` / `else`: the first true case wins.
- "Empty" values (`0`, `""`, `[]`, `None`) count as false.
- `a if cond else b` is a one-line condition.

**Remember:** a function can leave as soon as it knows the answer with `return`: the code stays flat and readable.

**Exercise:** `sign(n)` returns `"positive"`, `"negative"` or `"zero"`.


**Solution:**

```python
def sign(n):
    if n > 0:
        return "positive"
    elif n < 0:
        return "negative"
    return "zero"

print(sign(5), sign(-2), sign(0))
```

**Output:**

```text
positive negative zero
```



### Chapter 6 - Loops

A **loop** repeats instructions. `for` walks through a sequence (often `range`); `while` repeats as long as a condition is true. `break` leaves the loop, `continue` jumps to the next turn, and a loop `else` runs if no `break` happened.

```python
total = 0
for i in range(1, 6):
    total += i
print("sum 1..5 =", total)

n = 3
while n > 0:
    print("countdown", n)
    n -= 1
print("liftoff")

for k in range(2, 10):
    if k % 7 == 0:
        print("found", k)
        break
else:
    print("no multiple of 7")

for k in range(6):
    if k % 2 == 1:
        continue
    print("even", k)
```

**Output:**

```text
sum 1..5 = 15
countdown 3
countdown 2
countdown 1
liftoff
found 7
even 0
even 2
even 4
```


- `range(5)` gives 0..4; `range(1, 6)` gives 1..5; `range(0, 10, 2)` gives 0, 2, 4, 6, 8.
- In a `while` loop, **always change** something the condition depends on, otherwise it never ends (the **Stop** button saves you).

**Remember:** `for` when you know what to walk through, `while` when you wait for an event.

**Exercise:** FizzBuzz from 1 to 15: "Fizz" for multiples of 3, "Buzz" for 5, "FizzBuzz" for both, otherwise the number.


**Solution:**

```python
for i in range(1, 16):
    if i % 15 == 0:
        print("FizzBuzz")
    elif i % 3 == 0:
        print("Fizz")
    elif i % 5 == 0:
        print("Buzz")
    else:
        print(i)
```

**Output:**

```text
1
2
Fizz
4
Buzz
Fizz
7
8
Fizz
Buzz
11
Fizz
13
14
FizzBuzz
```



### Chapter 7 - Lists

A **list** keeps several values in order and can change: `append`, `insert`, `remove`, `pop`, `sort`, `reverse`. Access by index (`nums[0]`, `nums[-1]`) and by slice (`nums[1:3]`).

```python
nums = [5, 3, 8, 1]
nums.append(9)
nums.insert(0, 7)
nums.remove(3)
print(nums, len(nums), nums[0], nums[-1], nums[1:3])
nums.sort()
print(nums)
nums.reverse()
print(nums)
print(sum(nums), min(nums), max(nums))
for i, n in enumerate(nums):
    print(i, n)
grid = [[0] * 3 for row in range(2)]
grid[1][2] = 5
print(grid)
```

**Output:**

```text
[7, 5, 8, 1, 9] 5 7 9 [5, 8]
[1, 5, 7, 8, 9]
[9, 8, 7, 5, 1]
30 1 9
0 9
1 8
2 7
3 5
4 1
[[0, 0, 0], [0, 0, 5]]
```


A list of lists makes a **grid**: `grid[row][column]`. Careful: `[[0] * 3] * 2` repeats the *same* row; use a comprehension as in the example.

**Remember:** `for i, x in enumerate(items)` gives index and value; `sorted(items)` returns a sorted copy and leaves the original alone.

**Exercise:** remove duplicates from a list, keeping the order.


**Solution:**

```python
items = [3, 1, 3, 2, 1, 5]
unique = []
for x in items:
    if x not in unique:
        unique.append(x)
print(unique)
```

**Output:**

```text
[3, 1, 2, 5]
```



### Chapter 8 - Functions

A **function** groups instructions under a name: write it once, call it anywhere. It takes **parameters** (with optional defaults) and gives back a result with `return` (without `return` it gives `None`).

```python
def area(w, h=1):
    return w * h

print(area(3, 4), area(5), area(h=2, w=6))

def stats(*nums):
    return min(nums), max(nums), sum(nums)

lo, hi, total = stats(4, 9, 2)
print(lo, hi, total)

def describe(**info):
    for key in sorted(info):
        print(key, "=", info[key])

describe(name="Ana", level=3)
```

**Output:**

```text
12 5 12
2 9 15
level = 3
name = Ana
```


- `*args` collects a variable number of values into a tuple; `**kwargs` collects named parameters into a dictionary.
- You can return several values: it is a tuple you "unpack" (`lo, hi, total = ...`).
- A variable created inside a function exists only there (**local scope**).

>! Never use a list or dictionary as a default value (`def f(x=[])`): it would be shared by every call.

**Remember:** a function does **one** thing and has a name that describes it.

**Exercise:** `average(*nums)` returns the whole-number average of the numbers received.


**Solution:**

```python
def average(*nums):
    return sum(nums) // len(nums)

print(average(4, 8, 9), average(10))
```

**Output:**

```text
7 10
```



## Level 2 - Intermediate

*Dictionaries, comprehensions, errors, files and modules.*


### Chapter 9 - Tuples, dictionaries and sets

- **Tuple** `(3, 4)`: like a list but **not changeable**. Perfect for a point or a pair.
- **Dictionary** `{"Ann": 31}`: key → value pairs, fast to search. `d.get(key, default)` avoids an error when the key is missing.
- **Set** `{1, 2, 3}`: **unique** values; `union`, `intersection`, `difference`.

```python
point = (3, 4)
x, y = point
print(x, y)

ages = {"Ann": 31, "Bob": 27}
ages["Cy"] = 40
print(ages.get("Dan", 0), "Ann" in ages, len(ages))
for name in sorted(ages):
    print(name, ages[name])
del ages["Bob"]
print(sorted(ages.keys()))

a = {1, 2, 3}
b = {3, 4}
print(sorted(a.union(b)), sorted(a.intersection(b)), sorted(a.difference(b)))

counts = {}
for w in "to be or not to be".split():
    counts[w] = counts.get(w, 0) + 1
for w in sorted(counts):
    print(w, counts[w])
```

**Output:**

```text
3 4
0 True 3
Ann 31
Bob 27
Cy 40
['Ann', 'Cy']
[1, 2, 3, 4] [3] [1, 2]
be 2
not 1
or 1
to 2
```


>! The print order of a dictionary or set is not guaranteed on every device. Walk through them with `sorted(...)` when order matters.

**Remember:** the "count with a dictionary" pattern (`counts[w] = counts.get(w, 0) + 1`) is used all the time.

**Exercise:** count the letters of `"banana"` and print them in alphabetical order.


**Solution:**

```python
word = "banana"
counts = {}
for ch in word:
    counts[ch] = counts.get(ch, 0) + 1
for ch in sorted(counts):
    print(ch, counts[ch])
```

**Output:**

```text
a 3
b 1
n 2
```



### Chapter 10 - Comprehensions and tools

A **comprehension** builds a list, dictionary or set in one line: `[x * x for x in range(6) if ...]`. With it, `zip`, `sorted(key=...)`, `map`, `filter`, `any` and `all`, you handle data without an explicit loop.

```python
squares = [x * x for x in range(6)]
evens = [x for x in range(10) if x % 2 == 0]
print(squares, evens)
lengths = {w: len(w) for w in ["a", "bb", "ccc"]}
print(lengths["bb"], sorted({x % 3 for x in range(10)}))

names = ["Ann", "Bob", "Cy"]
scores = [90, 72, 85]
for n, s in zip(names, scores):
    print(n, s)

words = ["pear", "fig", "banana"]
print(sorted(words, key=len), sorted(words, reverse=True))
print(list(map(lambda v: v * 2, [1, 2, 3])), list(filter(lambda v: v > 1, [1, 2, 3])))
print(any(v > 2 for v in [1, 2, 3]), all(v > 0 for v in [1, 2, 3]))
```

**Output:**

```text
[0, 1, 4, 9, 16, 25] [0, 2, 4, 6, 8]
2 [0, 1, 2]
Ann 90
Bob 72
Cy 85
['fig', 'pear', 'banana'] ['pear', 'fig', 'banana']
[2, 4, 6] [2, 3]
True True
```


- `zip(a, b)` walks two lists in parallel.
- `sorted(words, key=len)` sorts by a rule; `reverse=True` flips it.
- `lambda v: v * 2` is a small nameless function.

**Remember:** if a comprehension gets hard to read, use a real loop: clarity first.

**Exercise:** in one comprehension, the squares of the **odd** numbers below 10.


**Solution:**

```python
print([x * x for x in range(10) if x % 2 == 1])
```

**Output:**

```text
[1, 9, 25, 49, 81]
```



### Chapter 11 - Errors and exceptions

When something goes wrong, Python **raises an exception**. Unprotected, the program stops with the error type and the line number. With `try` / `except` you decide what to do.

```python
def safe_int(text):
    try:
        return int(text)
    except ValueError:
        return None

print(safe_int("12"), safe_int("zz"))

try:
    x = 10 / 0
except ZeroDivisionError:
    print("division by zero")
finally:
    print("always runs")

class NegativeError(Exception):
    pass

def root(n):
    if n < 0:
        raise NegativeError("negative: " + str(n))
    return int(n ** 0.5)

for v in (49, -4):
    try:
        print(root(v))
    except NegativeError as e:
        print("caught:", e)

try:
    [1, 2][5]
except IndexError:
    print("no such index")
assert 1 + 1 == 2, "math is broken"
```

**Output:**

```text
12 None
division by zero
always runs
7
caught: negative: -4
no such index
```


- `except ValueError:` catches one error type only: be precise.
- `finally` always runs (close, clean up).
- `raise` raises your own errors; a class inheriting from `Exception` makes a new type.
- `assert condition, "message"` checks an assumption while developing.

**Remember:** do not wrap everything in `try`; protect only what can fail for an outside reason (input, file, missing card).

**Exercise:** `to_int(text, default=0)` converts to an integer or returns the default; add up `["3", "x", "5"]`.


**Solution:**

```python
def to_int(text, default=0):
    try:
        return int(text)
    except ValueError:
        return default

print(sum([to_int(t) for t in ["3", "x", "5"]]))
```

**Output:**

```text
8
```



### Chapter 12 - Files

With `open()` you read and write files. The `with` keyword closes the file for you, even after an error. Relative names live in the **storage folder** chosen in the *Storage folder* menu; an absolute name (`e:/music/a.mid`) reaches the whole SD card.

```python
with open("scores.txt", "w") as f:
    f.write("Ana 12\nBob 9\nCy 15\n")

best = None
with open("scores.txt") as f:
    for line in f:
        name, pts = line.split()
        pts = int(pts)
        if best is None or pts > best[1]:
            best = (name, pts)
print(best[0], best[1])
```

**Output:**

```text
Cy 15
```


PY2ME also offers more direct functions, and can create folders:

```python
print(fs_root())                       # the storage folder
file_write("notes.txt", "first line")
file_append("notes.txt", "second line")
print(file_read("notes.txt"))
print(file_exists("notes.txt"), file_size("notes.txt"))
file_mkdir("saves")
print(file_listdir(""))                # names; folders end with /
```


- Modes: `"r"` read, `"w"` write (erases), `"a"` append, `"rb"`/`"wb"` binary (list of ints 0..255).
- A missing file raises `IOError`: catch it (chapter 11).

**Remember:** pick a simple format (`name points` per line); reading = `for line in f`.

**Exercise:** write the numbers 1 to 5 to a file (one per line), read them back and print their sum.


**Solution:**

```python
with open("numbers.txt", "w") as f:
    for n in range(1, 6):
        f.write(str(n) + "\n")
total = 0
with open("numbers.txt") as f:
    for line in f:
        total += int(line)
print(total)
```

**Output:**

```text
15
```



### Chapter 13 - Modules and packages

A **module** is a code file you reuse with `import`. Python provides some (`math`, `random`, `time`) and you write your own: a file `tools.py` in the storage folder becomes `import tools`.

```python
import math
import random
import time

print(int(math.sqrt(144)), math.floor(2.7), math.ceil(2.1))
n = random.randint(1, 6)
print(1 <= n <= 6)
start = time.time()
time.sleep(0.01)
print(time.time() >= start)
```

**Output:**

```text
12 2 3
True
True
```


```python
file_write("tools.py", "def double(x):\n    return x * 2\n\nPI2 = 6\n")
import tools
print(tools.double(21), tools.PI2)
```


- `import x` then `x.function()`; or `from x import function`.
- Searched in: the storage folder, `modules/`, `lib/` and `sys.path`.
- A folder with `__init__.py` is a **package** (`import shapes.area`, or `from . import area` inside it).

**Remember:** split a big program into modules of about 100 lines, each with one responsibility.

**Exercise:** with `math`, compute the hypotenuse of a triangle with sides 3 and 4.


**Solution:**

```python
import math
a = 3
b = 4
print(int(math.sqrt(a * a + b * b)))
```

**Output:**

```text
5
```



## Level 3 - Advanced

*Classes, inheritance, special methods, closures, recursion and iterators.*


### Chapter 14 - Classes and objects

A **class** describes a kind of object: its data (attributes) and its actions (methods). An **object** is one copy of it. `__init__` sets it up; `self` is the current object; `__str__` says how to print it.

```python
class Player:
    def __init__(self, name):
        self.name = name
        self.hp = 100

    def hit(self, dmg):
        self.hp -= dmg
        if self.hp < 0:
            self.hp = 0

    def alive(self):
        return self.hp > 0

    def __str__(self):
        return f"{self.name} ({self.hp} hp)"

p = Player("Ana")
p.hit(30)
print(p, p.alive())
p.hit(100)
print(p, p.alive())
```

**Output:**

```text
Ana (70 hp) True
Ana (0 hp) False
```


**Remember:** group what belongs together. A player, an enemy, a menu: each has its data *and* its behaviour.

**Exercise:** a `Counter` class with `add(k=1)`, `reset()` and `value()`.


**Solution:**

```python
class Counter:
    def __init__(self):
        self.n = 0

    def add(self, k=1):
        self.n += k

    def reset(self):
        self.n = 0

    def value(self):
        return self.n

c = Counter()
c.add()
c.add(5)
print(c.value())
c.reset()
print(c.value())
```

**Output:**

```text
6
0
```



### Chapter 15 - Inheritance and polymorphism

**Inheritance** builds a class from another: it keeps everything and can **override** methods. `super()` calls the parent's version. **Polymorphism**: you call the same method (`area()`) on different objects and each answers its own way.

```python
class Shape:
    def __init__(self, name):
        self.name = name

    def area(self):
        return 0

    def describe(self):
        return f"{self.name}: area {self.area()}"

class Rect(Shape):
    def __init__(self, w, h):
        super().__init__("rect")
        self.w = w
        self.h = h

    def area(self):
        return self.w * self.h

class Square(Rect):
    def __init__(self, side):
        super().__init__(side, side)
        self.name = "square"

for shape in [Shape("blob"), Rect(2, 5), Square(4)]:
    print(shape.describe())
print(isinstance(Square(1), Rect), isinstance(Rect(1, 1), Square))
```

**Output:**

```text
blob: area 0
rect: area 10
square: area 16
True False
```


- `isinstance(obj, Class)` tests membership (inheritance included).
- Inherit when "B **is a** A" (a square is a rectangle); otherwise put an A **inside** B.

**Remember:** a hierarchy of 2 or 3 levels is almost always enough.

**Exercise:** `Animal`, `Dog` and `Cat`: each answers `speak()`.


**Solution:**

```python
class Animal:
    def __init__(self, name):
        self.name = name

    def speak(self):
        return "..."

class Dog(Animal):
    def speak(self):
        return "Woof"

class Cat(Animal):
    def speak(self):
        return "Meow"

for a in [Dog("Rex"), Cat("Tom"), Animal("Thing")]:
    print(a.name, a.speak())
```

**Output:**

```text
Rex Woof
Tom Meow
Thing ...
```



### Chapter 16 - Special methods

**Special methods** (wrapped in double underscores) let your objects behave like built-in types: `__add__` for `+`, `__eq__` for `==`, `__lt__` for `<`, `__len__` for `len()`, `__getitem__` for `obj[i]`, `__contains__` for `in`, `__call__` for `obj(...)`, `__str__` for `print`.

```python
class Vec:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __add__(self, other):
        return Vec(self.x + other.x, self.y + other.y)

    def __eq__(self, other):
        return self.x == other.x and self.y == other.y

    def __lt__(self, other):
        return self.x * self.x + self.y * self.y < other.x * other.x + other.y * other.y

    def __len__(self):
        return 2

    def __getitem__(self, i):
        return self.x if i == 0 else self.y

    def __str__(self):
        return f"({self.x}, {self.y})"

a = Vec(1, 2)
b = Vec(3, 4)
print(a + b, a == Vec(1, 2), a < b, len(a), b[1])

class Adder:
    def __init__(self, n):
        self.n = n

    def __call__(self, x):
        return x + self.n

add5 = Adder(5)
print(add5(10))
```

**Output:**

```text
(4, 6) True True 2 4
15
```


**Remember:** add these only when they make the code more natural (a vector you add, an amount of money).

**Exercise:** `Money(cents)` with `+`, `==` and a `4.49` display.


**Solution:**

```python
class Money:
    def __init__(self, cents):
        self.cents = cents

    def __add__(self, other):
        return Money(self.cents + other.cents)

    def __eq__(self, other):
        return self.cents == other.cents

    def __str__(self):
        return f"{self.cents // 100}.{self.cents % 100:02d}"

total = Money(250) + Money(199)
print(total, total == Money(449))
```

**Output:**

```text
4.49 True
```



### Chapter 17 - Closures and decorators

A function can **create** another and make it remember variables: that is a **closure** (`nonlocal` lets it change them). A **decorator** is a function that wraps another: `@shout` above a `def` replaces the function with its wrapped version.

```python
def make_counter():
    count = 0
    def inc():
        nonlocal count
        count += 1
        return count
    return inc

c1 = make_counter()
c2 = make_counter()
print(c1(), c1(), c1(), c2())

def shout(fn):
    def wrapper(*args):
        return fn(*args).upper() + "!"
    return wrapper

@shout
def greet(name):
    return "hello " + name

print(greet("ana"))

calls = []
def logged(fn):
    def wrapper(*args):
        calls.append(len(args))
        return fn(*args)
    return wrapper

@logged
def add(a, b):
    return a + b

add(1, 2)
add(3, 4)
print(len(calls), calls)
```

**Output:**

```text
1 2 3 1
HELLO ANA!
2 [2, 2]
```


- Decorators are used for logging, timing, checking arguments.
- `*args` in the wrapper lets any parameters through.

**Remember:** a closure is often lighter than a class for keeping a little state.

**Exercise:** a `twice` decorator that calls the function two times.


**Solution:**

```python
def twice(fn):
    def wrapper(*args):
        fn(*args)
        return fn(*args)
    return wrapper

@twice
def hello(name):
    print("hello", name)

hello("Ana")
```

**Output:**

```text
hello Ana
hello Ana
```



### Chapter 18 - Recursion and classic algorithms

A **recursive** function calls itself on a smaller problem, with a **base case** that stops. On PY2ME the maximum depth is **100 calls**: for large values prefer a loop. Integers are **64-bit**: `factorial(21)` goes past the limit and raises `OverflowError` on the phone.

```python
def factorial(n):
    if n <= 1:
        return 1
    return n * factorial(n - 1)

print(factorial(10), factorial(20))

memo = {}
def fib(n):
    if n < 2:
        return n
    if n in memo:
        return memo[n]
    memo[n] = fib(n - 1) + fib(n - 2)
    return memo[n]

print(fib(40))

def binary_search(items, target):
    lo = 0
    hi = len(items) - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        if items[mid] == target:
            return mid
        if items[mid] < target:
            lo = mid + 1
        else:
            hi = mid - 1
    return -1

data = [2, 5, 8, 12, 16, 23, 38]
print(binary_search(data, 23), binary_search(data, 7))

def total_to(n):
    total = 0
    for i in range(1, n + 1):
        total += i
    return total

print(total_to(500))
```

**Output:**

```text
3628800 2432902008176640000
102334155
5 -1
125250
```


- **Memoization**: keep already computed results in a dictionary (`fib(40)` becomes instant).
- **Binary search**: on a sorted list, halve the range at every step.

**Remember:** recursion for tree-shaped data; a loop to count up to 1000.

**Exercise:** a recursive `reverse(text)` and `power(base, exp)`.


**Solution:**

```python
def reverse(text):
    if len(text) <= 1:
        return text
    return reverse(text[1:]) + text[0]

def power(base, exp):
    if exp == 0:
        return 1
    return base * power(base, exp - 1)

print(reverse("python"), power(2, 10))
```

**Output:**

```text
nohtyp 1024
```



### Chapter 19 - Home-made iterators

You will meet `yield` in Chapter 27, which is the short way to write an iterator. Here is the long way, which shows what really happens: you write an **iterator** by hand: a class with `__iter__` (returning `self`) and `__next__` (returning the next value, or raising `StopIteration` at the end). It works in `for`, `list()`, `sum()`...

```python
class Countdown:
    def __init__(self, start):
        self.n = start

    def __iter__(self):
        return self

    def __next__(self):
        if self.n <= 0:
            raise StopIteration
        self.n -= 1
        return self.n + 1

for v in Countdown(3):
    print(v)
print(sum(Countdown(4)), list(Countdown(3)))

class Evens:
    def __init__(self, limit):
        self.limit = limit
        self.cur = 0

    def __iter__(self):
        return self

    def __next__(self):
        if self.cur > self.limit:
            raise StopIteration
        v = self.cur
        self.cur += 2
        return v

print(list(Evens(10)))
```

**Output:**

```text
3
2
1
10 [3, 2, 1]
[0, 2, 4, 6, 8, 10]
```


**Remember:** an iterator computes values one by one: useful to walk through data without storing it all.

**Exercise:** `Steps(start, stop, step)`: a `range` written by you.


**Solution:**

```python
class Steps:
    def __init__(self, start, stop, step):
        self.cur = start
        self.stop = stop
        self.step = step

    def __iter__(self):
        return self

    def __next__(self):
        if self.cur >= self.stop:
            raise StopIteration
        v = self.cur
        self.cur += self.step
        return v

print(list(Steps(0, 20, 5)))
```

**Output:**

```text
[0, 5, 10, 15]
```



## Level 4 - Expert

*Game architecture, algorithms, saving, performance, tests and a final project.*


### Chapter 20 - Game architecture

A game is a **loop** that, every frame: (1) reads the keys, (2) updates the world state, (3) draws, (4) calls `gfx_repaint()`. The expert's golden rule: **separate logic from drawing**. The logic (`World`) knows nothing about the screen or keys, so you can test it anywhere, even without a phone.

```python
class Rng:
    """Tiny deterministic random numbers (same on every phone and on a PC)."""
    def __init__(self, seed):
        self.state = seed

    def next(self, limit):
        self.state = (self.state * 1103515245 + 12345) % 2147483648
        return (self.state // 65536) % limit

class World:
    """Game logic only: no drawing, so it can be tested anywhere."""
    def __init__(self, width, seed):
        self.width = width
        self.player = width // 2
        self.rng = Rng(seed)
        self.blocks = []          # [x, y]
        self.score = 0
        self.over = False

    def update(self, move):
        if self.over:
            return
        self.player = max(0, min(self.width - 1, self.player + move))
        if self.rng.next(3) == 0:
            self.blocks.append([self.rng.next(self.width), 0])
        keep = []
        for b in self.blocks:
            b[1] += 1
            if b[1] == 10 and b[0] == self.player:
                self.over = True
            elif b[1] < 10:
                keep.append(b)
            else:
                self.score += 1
        self.blocks = keep

w = World(8, 7)
for step in range(60):
    w.update(1 if step % 8 < 4 else -1)
print("score", w.score, "over", w.over, "blocks", len(w.blocks))
```

**Output:**

```text
score 7 over True blocks 4
```


The same result on every run: this tiny pseudo-random generator is **deterministic**, so it is reproducible (precious for debugging). Here is the complete game that uses this logic (paste the `Rng` and `World` classes at the top of the same file, before this code): a state (`"play"` / `"over"`), the keys, the drawing and the saved best score.

```python
# Dodge: left / right to move. The logic comes from the World class above.
W = gfx_width()
H = gfx_height()
CELL = W // 8
world = World(8, 7)
best = 0
try:
    with open("dodge.txt") as f:
        best = int(f.read().strip())
except IOError:
    best = 0

state = "play"
while True:
    move = 0
    if gfx_key_pressed(Canvas.LEFT):
        move = -1
    elif gfx_key_pressed(Canvas.RIGHT):
        move = 1
    if state == "play":
        world.update(move)
        if world.over:
            state = "over"
            if world.score > best:
                best = world.score
                with open("dodge.txt", "w") as f:
                    f.write(str(best))
    elif gfx_key_pressed(Canvas.FIRE):
        world = World(8, 7)
        state = "play"

    gfx_clear(0x102030)
    gfx_color(0xFFD43B)
    gfx_rect(world.player * CELL, H - 12, CELL, 10)
    gfx_color(0x6CB6FF)
    for b in world.blocks:
        gfx_rect(b[0] * CELL, b[1] * (H // 11), CELL - 2, 8)
    gfx_color(255, 255, 255)
    gfx_text("score " + str(world.score) + "  best " + str(best), 2, 2)
    if state == "over":
        gfx_text("Game over - press OK", 10, H // 2)
    gfx_repaint()
```


- **State machine**: one `state` variable and one `if` per state avoid nested `if`s.
- Draw in cells (`CELL = W // 8`) so the game fits every screen.
- Load images and sounds **before** the loop.

**Remember:** "state + update + draw" is the skeleton of almost every game.

**Exercise:** a traffic light (green 4, yellow 1, red 3 turns) simulated for 10 turns.


**Solution:**

```python
class Light:
    ORDER = ["green", "yellow", "red"]
    TIME = {"green": 4, "yellow": 1, "red": 3}

    def __init__(self):
        self.state = "green"
        self.left = Light.TIME["green"]

    def tick(self):
        self.left -= 1
        if self.left == 0:
            i = (Light.ORDER.index(self.state) + 1) % 3
            self.state = Light.ORDER[i]
            self.left = Light.TIME[self.state]

light = Light()
line = []
for t in range(10):
    line.append(light.state[0])
    light.tick()
print("".join(line))
```

**Output:**

```text
ggggyrrrgg
```



### Chapter 21 - Data structures and algorithms

The right tool makes a problem simple. A **stack** (`append` / `pop`) checks brackets; a **queue** with a head index walks a maze **breadth-first** (BFS) and finds the shortest path. Phone trick: encode a cell `(x, y)` as **one number** `y * width + x`: faster, and usable as a dictionary key.

```python
MAP = [
    "S..#....",
    ".#.#.##.",
    ".#...#..",
    ".####.#.",
    "......#E",
]
WIDTH = 8
HEIGHT = len(MAP)

def find(ch):
    for y in range(HEIGHT):
        x = MAP[y].find(ch)
        if x >= 0:
            return y * WIDTH + x          # one number per cell: fast and simple
    return -1

def shortest(start, goal):
    queue = [start]
    dist = {start: 0}
    head = 0                              # an index instead of pop(0): much faster
    while head < len(queue):
        cur = queue[head]
        head += 1
        if cur == goal:
            return dist[cur]
        x = cur % WIDTH
        y = cur // WIDTH
        for nx, ny in [[x + 1, y], [x - 1, y], [x, y + 1], [x, y - 1]]:
            if 0 <= nx < WIDTH and 0 <= ny < HEIGHT:
                cell = ny * WIDTH + nx
                if MAP[ny][nx] != "#" and cell not in dist:
                    dist[cell] = dist[cur] + 1
                    queue.append(cell)
    return -1

print(shortest(find("S"), find("E")))

stack = []
for ch in "(a[b]{c})":
    if ch in "([{":
        stack.append(ch)
    elif ch in ")]}":
        stack.pop()
print("balanced" if len(stack) == 0 else "broken")
```

**Output:**

```text
15
balanced
```


- `list.pop(0)` is slow on a long list: keep a `head` index.
- A `dist` dictionary plays two roles: "already seen" and "distance".
- The same pattern drives an AI chasing the player or a board game.

**Remember:** choose the data structure before writing the loop.

**Exercise:** `is_palindrome` ignoring spaces and capitals.


**Solution:**

```python
def is_palindrome(text):
    chars = [c for c in text.lower() if c != " "]
    i = 0
    j = len(chars) - 1
    while i < j:
        if chars[i] != chars[j]:
            return False
        i += 1
        j -= 1
    return True

print(is_palindrome("A man a plan a canal Panama"), is_palindrome("phone"))
```

**Output:**

```text
True False
```



### Chapter 22 - Saving and file formats

Saving means choosing a **format**. Expert rules: plain text (readable, fixable by hand), a **version line** (`v1`) so you can evolve it, and **validation** on reading: a damaged file must never crash the game.

```python
def dumps(data):
    lines = ["v1"]
    for key in sorted(data):
        lines.append(key + "=" + str(data[key]))
    return "\n".join(lines) + "\n"

def loads(text):
    lines = text.split("\n")
    if lines[0] != "v1":
        raise ValueError("unknown save version")
    data = {}
    for line in lines[1:]:
        if line == "":
            continue
        key, _, value = line.partition("=")
        data[key] = int(value) if value.isdigit() else value
    return data

save = {"level": 3, "name": "Ana", "gold": 120}
text = dumps(save)
print(text)
back = loads(text)
print(back["level"] + 1, back["name"], back["gold"])
try:
    loads("v9\nlevel=1\n")
except ValueError as e:
    print("refused:", e)
```

**Output:**

```text
v1
gold=120
level=3
name=Ana

4 Ana 120
refused: unknown save version
```


- `partition("=")` cuts into three parts with no risk of error.
- Read inside a `try`: missing or corrupt file → default values.
- To detect corruption, add a small checksum.

**Remember:** write the format **before** the code that reads it.

**Exercise:** add a `check=` line (sum of the character codes modulo 256) and verify it when reading.


**Solution:**

```python
def checksum(text):
    total = 0
    for ch in text:
        total = (total + ord(ch)) % 256
    return total

body = "level=3\nname=Ana\n"
saved = body + "check=" + str(checksum(body)) + "\n"
head, _, tail = saved.rpartition("check=")
print(int(tail) == checksum(head))
print(int(tail) == checksum(head + "x"))
```

**Output:**

```text
True
False
```



### Chapter 23 - Performance and memory

On a phone every operation counts. Four habits are almost always enough:

```python
# 1) build strings with join, not += in a loop
parts = []
for i in range(5):
    parts.append(str(i))
line = ",".join(parts)
print(line)

# 2) precompute what never changes
SQUARES = [i * i for i in range(256)]
print(SQUARES[12], SQUARES[255])

# 3) lookups once, outside the loop
data = list(range(1000))
total = 0
size = len(data)
for i in range(size):
    total += data[i]
print(total)

# 4) integers are faster than floats on a phone: use fixed point
def to_fixed(x_times_100):
    return x_times_100 // 100, x_times_100 % 100

print(to_fixed(1234))
```

**Output:**

```text
0,1,2,3,4
144 65025
499500
(12, 34)
```


1. **Build strings with `join`**, not `+=` in a loop: fewer copies.
2. **Precompute** tables (squares, rough sines) instead of recomputing every frame.
3. **Hoist** whatever does not change out of the loop (size, constants, functions you use).
4. **Prefer integers** to decimals: "fixed point" (prices in cents).

To find where time goes, **measure**:

```python
import time

def bench(fn, repeat=1):
    start = time.time()
    for i in range(repeat):
        fn()
    return time.time() - start

def work():
    total = 0
    for i in range(2000):
        total += i * i
    return total

print("seconds:", bench(work, 5))
```


**Remember:** measure before you optimise. Call `gfx_repaint()` once per frame, load resources at the start, and print as little as possible to the console.

**Exercise:** compute the whole-number average of `[1250, 975, 1100]` (cents) and show it in euros; join three labels with `join`.


**Solution:**

```python
prices = [1250, 975, 1100]
average = sum(prices) // len(prices)
print(str(average // 100) + "." + str(average % 100).zfill(2))
labels = ["item" + str(i) for i in range(3)]
print("|".join(labels))
```

**Output:**

```text
11.08
item0|item1|item2
```



### Chapter 24 - Tests and debugging

A growing program breaks easily. **Tests** (small functions with `assert`) warn you at once. A tiny home-made runner is enough; a decorator registers the tests.

```python
def clamp(v, lo, hi):
    return max(lo, min(hi, v))

def word_count(text):
    return len(text.split())

TESTS = []
def test(name):
    def register(fn):
        TESTS.append((name, fn))
        return fn
    return register

@test("clamp")
def clamp_works():
    assert clamp(5, 0, 3) == 3
    assert clamp(-1, 0, 3) == 0
    assert clamp(2, 0, 3) == 2

@test("words")
def words():
    assert word_count("a b  c") == 3
    assert word_count("") == 0

@test("broken")
def broken():
    assert word_count("x y") == 3, "expected 3"

passed = 0
failed = 0
for name, fn in TESTS:
    try:
        fn()
        passed += 1
    except AssertionError as e:
        failed += 1
        print("FAIL", name, e)
print(passed, "passed,", failed, "failed")
```

**Output:**

```text
FAIL broken expected 3
2 passed, 1 failed
```


**Debugging on a phone:**

- `print()` key variables, and `repr(x)` to see hidden quotes.
- Read the error: *type*, *message* and above all the **line number**.
- Shrink it: copy the 10 guilty lines into a new script.
- Write a log to a file (`open("log.txt", "a")`) when the console is not enough.

**Remember:** a bug found = a test added, so it never comes back.

**Exercise:** test `is_leap` with three cases and print the summary.


**Solution:**

```python
def is_leap(year):
    return year % 4 == 0 and (year % 100 != 0 or year % 400 == 0)

cases = [(2024, True), (1900, False), (2000, True)]
bad = 0
for year, expected in cases:
    if is_leap(year) != expected:
        bad += 1
        print("FAIL", year)
print(len(cases) - bad, "ok,", bad, "failed")
```

**Output:**

```text
3 ok, 0 failed
```



### Chapter 25 - Final project and roadmap

Here is a small **high-score module**: it brings together classes, files, errors, sorting and tests, in the style you will use in real projects. Save it as `scores.py` to import it in all your games.

```python
class Scores:
    """Top-N high scores kept in a text file, one 'name points' per line."""
    def __init__(self, path, keep=3):
        self.path = path
        self.keep = keep
        self.items = []
        self.load()

    def load(self):
        self.items = []
        try:
            with open(self.path) as f:
                for line in f:
                    parts = line.split()
                    if len(parts) == 2 and parts[1].isdigit():
                        self.items.append((parts[0], int(parts[1])))
        except IOError:
            pass

    def add(self, name, points):
        self.items.append((name, points))
        self.items.sort(key=lambda it: it[1], reverse=True)
        self.items = self.items[:self.keep]
        with open(self.path, "w") as f:
            for name, points in self.items:
                f.write(name + " " + str(points) + "\n")

    def best(self):
        return self.items[0][1] if self.items else 0

s = Scores("top.txt")
s.add("Ana", 12)
s.add("Bob", 30)
s.add("Cy", 7)
s.add("Dee", 19)
print(s.best(), len(s.items))
print(Scores("top.txt").items[1][0])
```

**Output:**

```text
30 3
Dee
```


**Project plan (your turn):**

1. Pick a simple game (Dodge, Snake, Memory, Pong).
2. Write the **logic** in a class, with no drawing, and test it (chapter 24).
3. Add the **drawing** with `gfx_*` or `pygame` (chapter 20) and a state machine: menu, play, over.
4. Save scores with the module above (chapter 22).
5. Add **sound** (`snd_load`, `snd_play`) and optimise (chapter 23).

**Your expert roadmap:**

- Write code that others (and you in 6 months) understand: clear names, short functions.
- Separate logic, display and data.
- Test, measure, then optimise.
- Read other people's code: the examples built into PY2ME (*Menu > Examples*) are a good start.

#### Cheat sheet

```python
# Types      int float str bool None list tuple dict set
# Loops      for x in range(n):   while cond:   break / continue
# Functions  def f(a, b=1, *args, **kw):   lambda x: x + 1
# Classes    class B(A):  super().__init__(...)   __str__ __eq__ __lt__ __add__
# Errors     try / except E as e / finally     raise E("text")     assert cond
# Files      with open(name, "w") as f:   file_read file_write file_listdir
# Imports    import math   from pkg import mod   from . import sibling
# Games      gfx_clear gfx_rect gfx_text gfx_repaint gfx_key_pressed
```

## Level 5 - PY2ME in depth

The six chapters of this level use what PY2ME added beyond plain Python: numbers of any size, lazy generators, 3D, the library subsets, web access and packaging. Chapters 26, 27, 29 and part of 30 show real outputs; chapters 28, 30 and 31 describe what you will see on the phone.

### Chapter 26 - Big numbers and mathematics

In most languages an integer stops at about nine billion billion (64 bits). In PY2ME, as in Python, an `int` can be **as big as you need**. Small numbers stay fast; when a result no longer fits in 64 bits, PY2ME switches to a **big integer** by itself. You never have to ask for it.

### Powers and factorials

```python
print(2 ** 64)
print(2 ** 200)
f = 1
for i in range(1, 31):
    f = f * i
print(f)           # 30 factorial
print(len(str(f)), "digits")
```

**Output:**

```text
18446744073709551616
1606938044258990275541962092341162602522202993782792835301376
265252859812191058636308480000000
33 digits
```

`2 ** 64` is already beyond 64 bits (a signed 64-bit number stops one bit sooner), and it works. The loop multiplies 1 x 2 x 3 ... x 30.

### Reading and writing big numbers

```python
n = int("123456789012345678901234567890")
print(n + 1)
print(n // 1000, n % 1000)
print(hex(2 ** 70), bin(5), (2 ** 100).bit_length())
print(f"{2 ** 80:,}")
```

**Output:**

```text
123456789012345678901234567891
123456789012345678901234567 890
0x400000000000000000 0b101 101
1,208,925,819,614,629,174,706,176
```

`int(text)` accepts as many digits as you like. `//` and `%` work as usual, `hex` and `bin` give the number in another base, `bit_length()` counts the bits, and the format `:,` puts commas between groups of three digits.

### Modular power: cryptography in one line

```python
print(pow(2, 10, 1000))                 # 2**10 mod 1000
print(pow(7, 12345, 10 ** 9 + 7))        # fast even for a huge exponent
p = 10 ** 9 + 7
print(pow(3, p - 1, p))                   # Fermat: 1 when p is prime
```

**Output:**

```text
24
709293446
1
```

`pow(a, b, m)` computes `a ** b % m` **without** building the enormous `a ** b`. It is the heart of many security algorithms and of puzzles with huge numbers.

### The `math` helpers

```python
import math
print(math.factorial(20), math.gcd(84, 36), math.lcm(4, 6))
print(math.comb(52, 5), math.perm(5, 2))
print(math.isqrt(10 ** 40))
print(math.prod([1, 2, 3, 4, 5]))
```

**Output:**

```text
2432902008176640000 12 12
2598960 20
100000000000000000000
120
```

`comb(n, k)` counts the ways to choose `k` among `n` (52 cards, 5 in a hand: 2 598 960 hands). `isqrt` is the exact integer square root: even for 10 to the power 40.

### Limits to remember

A phone is slow. Multiplying numbers of a few thousand digits is fine; numbers of tens of thousands of digits take seconds, and dividing them is the slowest operation. A result with more than about **100 000 digits** is refused with `OverflowError`, and `math.factorial` stops at 5000.

**Remember:** integers never overflow; use `pow(a, b, m)` for modular powers; huge numbers are slow, so test them with small values first.

**Exercise:** How many digits does `2 ** 1000` have? What is the sum of those digits?

**Solution:**

```python
n = 2 ** 1000
text = str(n)
print(len(text))
print(sum([int(c) for c in text]))
```

**Output:**

```text
302
1366
```

### Chapter 27 - Lazy generators

In Chapter 19 you wrote an iterator by hand. A **generator** does the same job with much less code: write a function with `yield`. Calling it returns an object that produces one value each time you ask. Nothing runs until you ask, which is why a generator can be **endless**.

### The first generator

```python
def countdown(n):
    while n > 0:
        yield n
        n = n - 1

for v in countdown(3):
    print(v)
print(list(countdown(4)))
g = countdown(2)
print(next(g), next(g))
print(next(g, "finished"))
```

**Output:**

```text
3
2
1
[4, 3, 2, 1]
2 1
finished
```

Each `yield` hands one value to the caller and **pauses** the function; the next request continues right after the `yield`. When the function ends, the generator is finished (`next(g, default)` then returns the default).

### Endless sequences

```python
import itertools

def fib():
    a, b = 0, 1
    while True:
        yield a
        a, b = b, a + b

print(list(itertools.islice(fib(), 12)))
for n in fib():
    if n > 10 ** 12:
        print(n)
        break
```

**Output:**

```text
[0, 1, 1, 2, 3, 5, 8, 13, 21, 34, 55, 89]
1548008755920
```

`while True` would hang a normal function, but here it is fine: the generator only runs as far as you ask. `itertools.islice(g, 12)` takes the first twelve values, and the `for` loop stops with `break` when it has what it wants.

### Pipelines

```python
def numbers():
    n = 1
    while True:
        yield n
        n += 1

def squares(source):
    for x in source:
        yield x * x

def keep_odd(source):
    for x in source:
        if x % 2 == 1:
            yield x

import itertools
print(list(itertools.islice(keep_odd(squares(numbers())), 6)))
```

**Output:**

```text
[1, 9, 25, 49, 81, 121]
```

Each generator reads from the previous one, one value at a time, so **no list is ever built**. This is how you handle a huge file or an endless stream with very little memory.

### `send()`, `close()` and `yield from`

```python
def running_total():
    total = 0
    while True:
        x = yield total
        total += x

t = running_total()
next(t)                  # run to the first yield
print(t.send(5), t.send(10), t.send(1))
t.close()

def both():
    yield from [1, 2]
    yield from "ab"
print(list(both()))
```

**Output:**

```text
5 15 16
[1, 2, 'a', 'b']
```

`g.send(v)` resumes the generator and makes the `yield` expression give back `v`. `g.close()` ends it. `yield from x` hands over to another iterable and passes its values along.

### Good to know on a phone

Every unfinished generator uses a thread of its own, and PY2ME allows **48 unfinished generators** at once. Normal use never gets near that; if you create thousands of generators and abandon them half-way, call `close()` or finish them. A *generator expression* `(x for x in ...)` is still built at once: for an endless sequence, write a function with `yield`.

**Remember:** `yield` makes a function lazy; generators can be endless; chain them to process data without lists.

**Exercise:** Write a generator `primes()` that gives 2, 3, 5, 7, 11... forever, and print the first ten.

**Solution:**

```python
import itertools

def primes():
    found = []
    n = 2
    while True:
        if all(n % p != 0 for p in found):
            found.append(n)
            yield n
        n += 1

print(list(itertools.islice(primes(), 10)))
```

**Output:**

```text
[2, 3, 5, 7, 11, 13, 17, 19, 23, 29]
```

### Chapter 28 - 3D games

PY2ME has its own 3D engine: it draws triangles with the normal 2D graphics, so it works on every phone that runs PY2ME, with no 3D chip. This chapter builds a small scene step by step. The code runs **on the phone** (it needs the game screen), so the chapter shows what to expect instead of printed output.

### Where is everything? The axes

The world has three axes: **X** to the right, **Y** up, **Z** toward you. A point is `(x, y, z)`. The camera is another point that looks at a target point. Turn the axes on to see them: X is red, Y green, Z blue.

```python
cube = g3d_cube(1.5)
g3d_color(cube, 0x3399FF)
g3d_camera(0, 1.5, 5)      # the eye: a bit up, 5 units toward us
g3d_axes(1)
gfx_clear(0x101820)
g3d_render(2)
gfx_repaint()
```

On the phone: a blue cube seen from slightly above, with a red line going right, a green line going up and a blue line coming toward you.

### Make it move

A game is a loop. Each turn: change something, clear the screen, draw, show. Rotations are **angles in degrees** that you keep in your own variable.

```python
angle = 0
while True:
    angle = angle + 3
    g3d_rotate(cube, angle * 0.5, angle, 0)
    gfx_clear(0x101820)
    g3d_render(2)
    gfx_repaint()
```

On the phone: the cube spins around two axes at once.

### A small world

```python
floor = g3d_plane(10, 10)
g3d_move(floor, 0, -1, 0)
g3d_color(floor, 0x224422)
sun = g3d_sphere(0.6, 10)
g3d_color(sun, 0xFFCC22)
g3d_move(sun, 0, 2, 0)
wall = g3d_box(4, 2, 0.3)
g3d_move(wall, 0, 0, -3)
g3d_light(0.3, 1, 0.6)
```

On the phone: a green floor, a yellow ball above it and a grey wall behind. `g3d_light` sets where the light comes from (it is the direction **toward** the light).

### Textures

Give an object a picture with `g3d_texture(object, image)`. You can draw the picture yourself in an off-screen image: here a chessboard.

```python
tex = gfx_new_image(32, 32)
gfx_target(tex)
for y in range(8):
    for x in range(8):
        gfx_color(0xFFFFFF if (x + y) % 2 == 0 else 0x2255AA)
        gfx_rect(x * 4, y * 4, 4, 4)
gfx_target(-1)
g3d_texture(cube, tex)
```

On the phone: the cube is covered with a blue and white chessboard. Small pictures (32 to 128 pixels) are the fastest.

### Steer with the keys

```python
import math
x, z, turn = 0.0, 4.0, 0.0
while True:
    if gfx_key_pressed(Canvas.LEFT):
        turn = turn - 3
    if gfx_key_pressed(Canvas.RIGHT):
        turn = turn + 3
    if gfx_key_pressed(Canvas.UP):
        x = x + 0.1 * math.sin(math.radians(turn))
        z = z - 0.1 * math.cos(math.radians(turn))
    g3d_camera(x, 0.5, z, x + math.sin(math.radians(turn)), 0.5, z - math.cos(math.radians(turn)))
    gfx_clear(0x000010)
    g3d_render(1)
    gfx_repaint()
```

On the phone: LEFT and RIGHT turn the camera, UP walks forward: you walk through the scene.

### Limits

Plan for about **3000 triangles per frame**: a sphere with 8 segments has 128, a cube 12. Faces are drawn far to near, so two big shapes that cross can show small errors. Textures are drawn without perspective correction, so a big face very near the camera can look slightly bent. Keep the camera outside your objects. For real `.m3g` models, the optional M3G bridge (see the manual, Lesson 16) works on phones that have JSR-184.

**Remember:** create objects once, then loop: change, clear, `g3d_render`, `gfx_repaint`; X right, Y up, Z toward you; angles in degrees.

**Exercise:** make three cubes of different colours turn at different speeds around a sphere in the middle, with the axes shown.

```python
centre = g3d_sphere(0.5, 8)
cubes = []
for i in range(3):
    c = g3d_cube(0.5)
    g3d_color(c, [0xFF4444, 0x44FF44, 0x4488FF][i])
    cubes.append(c)
g3d_camera(0, 3, 7)
g3d_axes(1.5)
import math
t = 0
while True:
    t = t + 2
    for i in range(3):
        a = math.radians(t * (i + 1) + i * 120)
        g3d_move(cubes[i], 2 * math.cos(a), 0, 2 * math.sin(a))
        g3d_rotate(cubes[i], t, t * 2, 0)
    gfx_clear(0)
    g3d_render(1)
    gfx_repaint()
```

Solution (on the phone): three cubes orbit the ball at three speeds while spinning.

### Chapter 29 - Using libraries

PY2ME ships many modules as **subsets**: the part of each Python library that fits a phone. You import them exactly like on a PC. This chapter shows the ones you will use most. All the outputs below come from real runs.

### `re`: find patterns in text

```python
import re
text = "Call Ann on 555-0134 or Bob on 555-0199."
print(re.findall(r"\d{3}-\d{4}", text))
m = re.search(r"(\w+) on (\d{3}-\d{4})", text)
print(m.group(1), m.group(2))
print(re.sub(r"\d", "#", text))
print(re.split(r"[ ,.]+", "a, b  c.d"))
```

**Output:**

```text
['555-0134', '555-0199']
Ann 555-0134
Call Ann on ###-#### or Bob on ###-####.
['a', 'b', 'c', 'd']
```

`findall` returns every match; `search` returns the first one (or `None`); groups `( )` capture parts; `sub` replaces; `split` cuts. `\d` is a digit, `\w` a letter, `{3}` means exactly three.

### `json`: save and load structured data

```python
import json
data = {"name": "Ann", "level": 3, "items": ["key", "map"], "alive": True}
text = json.dumps(data)
print(text)
back = json.loads(text)
print(back["items"][1], back["alive"])
print(json.dumps({"a": [1, 2]}, indent=2))
```

**Output:**

```text
{"name": "Ann", "level": 3, "items": ["key", "map"], "alive": true}
map True
{
  "a": [
    1,
    2
  ]
}
```

`dumps` turns data into text you can save with `file_write`; `loads` turns it back. A save file in JSON is easy to read and easy to extend later.

### `collections`: smarter containers

```python
from collections import Counter, defaultdict, deque
print(Counter("banana").most_common(2))
groups = defaultdict(list)
for w in ["ant", "bee", "ape", "bat"]:
    groups[w[0]].append(w)
print(dict(groups))
q = deque([1, 2, 3], maxlen=3)
q.append(4)
print(list(q))
```

**Output:**

```text
[('a', 3), ('n', 2)]
{'a': ['ant', 'ape'], 'b': ['bee', 'bat']}
[2, 3, 4]
```

`Counter` counts, `defaultdict` creates missing entries, `deque` is a list that is fast at both ends (and can have a maximum length: perfect for a score history).

### `datetime`: dates

```python
import datetime
start = datetime.date(2026, 12, 13)
end = datetime.date(2026, 12, 25)
print((end - start).days, "days")
print(end.strftime("%A %d %B %Y"))
print(start + datetime.timedelta(days=100))
```

**Output:**

```text
12 days
Friday 25 December 2026
2027-03-23
```

On the phone, `datetime.datetime.now()` gives the clock in UTC; set `datetime.utc_offset_hours = 1` once for local time.

### `itertools`, `functools`, `hashlib`

```python
import itertools, functools, hashlib
print(list(itertools.combinations("abc", 2)))
print(functools.reduce(lambda a, b: a * b, range(1, 6)))

@functools.lru_cache()
def fib(n):
    return n if n < 2 else fib(n - 1) + fib(n - 2)
print(fib(60))
print(hashlib.sha256("hello").hexdigest()[:16])
```

**Output:**

```text
[('a', 'b'), ('a', 'c'), ('b', 'c')]
120
1548008755920
2cf24dba5fb0a30e
```

`lru_cache` remembers the results of `fib`, turning an exponential function into a fast one. `hashlib` gives a short signature of any text: handy to check that a save file was not changed.

### Where to find more

Menu > Updates & libraries > Libraries lists the built-in subsets and downloads more from the community repository. A file of your own with the same name as a built-in module takes priority. Read the source of a built-in module to learn: they are short, plain Python.

**Remember:** `import` a subset like any module; check the manual's library table before writing your own helper.

**Exercise:** Read this text and count each word with a `Counter`, ignoring case and punctuation: `the cat and the hat and the bat`. Print the two most common words.

**Solution:**

```python
import re
from collections import Counter
text = "The cat and the hat, and the bat."
words = re.findall(r"[a-z]+", text.lower())
print(Counter(words).most_common(2))
```

**Output:**

```text
[('the', 3), ('and', 2)]
```

### Chapter 30 - The web: download and send data

Your phone can talk to the internet, so a script can read a web page, ask a service for data, or send a score. The functions are built in: `http_get`, `http_post`, `http_request`, `html_to_text`, `url_encode`. The code that calls the network is shown without output (it depends on the page); the parts that process the answer are run for real.

### Download a page

```python
try:
    page = http_get("https://example.com")
    print(html_to_text(page)[:200])
except IOError as e:
    print("no connection:", e)
```

On the phone: the readable text of the page (headings, paragraphs, links as `text [address]`). The first call may ask the phone for permission.

Always wrap network calls in `try / except IOError`: the connection can fail at any time.

### Why the proxy?

Many Java phones cannot open `https://` sites, and some sites refuse non-browser clients. In **Auto** mode (Settings > Proxy) PY2ME tries the direct way and falls back to a proxy by itself, so your script does not change. `net_proxy("always")` forces it for one run.

### Read structured data (JSON)

Most services answer in JSON. Here is the processing part, run with a sample answer:

```python
import json
answer = '[{"name": "Ann", "score": 120}, {"name": "Bob", "score": 95}, {"name": "Cy", "score": 140}]'
rows = json.loads(answer)
rows.sort(key=lambda r: r["score"], reverse=True)
for i, r in enumerate(rows, 1):
    print(i, r["name"], r["score"])
```

**Output:**

```text
1 Cy 140
2 Ann 120
3 Bob 95
```

```python
text = http_get("https://example.com/api/scores")
rows = json.loads(text)             # then the same loop as above
```

On the phone: your script reads a real score table instead of the sample.

### Send data

```python
reply = http_post("https://example.com/api/score", {"name": "Ann", "score": 130})
print(reply)
# JSON body instead of a form:
import json
http_post(url, json.dumps({"score": 130}), "application/json")
```

A dict is sent as a web form (`name=Ann&score=130`). To send JSON, give the text and the content type.

### Build addresses safely

Never glue user text into an address by hand: spaces and symbols break it. `url_encode` does it right:

```python
url = "https://example.com/search?" + url_encode({"q": "py2me games", "page": 2})
print(url)
```

Result: `https://example.com/search?q=py2me%20games&page=2`.

### The desktop way: `requests`

```python
import requests
r = requests.get("https://example.com/api/items", params={"limit": 3})
if r.ok:
    print(r.json())
```

The same code works on a PC and on PY2ME.

> **Warning:** the proxy sees what you send. Never send passwords or secret keys through a proxy you do not control, and remember that a page is limited to 256 KB.

**Remember:** wrap network calls in `try / except IOError`; use `url_encode` for addresses; JSON in, JSON out.

**Exercise:** Given the text of a page as a string, print every word of more than six letters once, in alphabetical order (use `html_to_text` first on a real page).

**Solution:**

```python
text = "Programming languages and programmers: programming is fascinating, fascinating indeed"
words = set()
for w in text.lower().replace(",", " ").replace(":", " ").split():
    if len(w) > 6:
        words.add(w)
print(sorted(words))
```

**Output:**

```text
['fascinating', 'languages', 'programmers', 'programming']
```

### Chapter 31 - Package, share and publish

You wrote a game. Now other people should be able to play it, with one file and no setup. This chapter takes a project from a folder to the catalogue on the website. The steps happen in the app and the site, so there is no program output here, only a checklist and a layout.

### 1. Lay the project out

Put the project in its own folder, with `main.py` as the entry point:

```text
projects/spacegame/
    main.py            the loop; imports the others
    ship.py            class Ship
    levels.py          level data
    assets/
        ship.png
        boom.wav
        level1.txt
```

In your code, refer to files by the names you see here (`gfx_load_image("assets/ship.png")`): the package keeps those names.

### 2. Test it first

Run `main.py` from the editor. Fix every error. Then check that nothing depends on a file outside the project folder: a package contains only what you list or what the code names.

### 3. Pack it

Menu > **Pack app (.p2c)** > choose *Project spacegame (main.py)* > fill in the name, author, version and **Type: Game** > Pack. PY2ME checks the syntax of every file (a mistake stops the packing and shows the file and line), follows the imports, copies the images, sounds and data files named in the code and in `assets/`, and writes `apps/spacegame.p2c`.

A file name built at run time (`"level" + str(n) + ".txt"`) cannot be seen by the packer: keep such files in `assets/` or add them to *Extra files*.

### 4. Try it like a stranger would

Menu > **Py2Runner** > My apps > `spacegame.p2c`. It opens in the **sandbox**: the game can only write inside `sandbox/spacegame/`. If your game saves a score file, it will be there. If something fails here but worked in the editor, you forgot a file.

### 5. Share it

- **One file**: send `spacegame.p2c` by Bluetooth, memory card or any message. On the other phone: Py2Runner > Browse this phone.
- **The catalogue**: on the website, create an account, open **Apps & games**, upload the file, choose *Game*, write a description. An administrator approves it; then everybody finds it in Py2Runner > Online games.

### Libraries: the same idea

A helper you wrote can become a **library**: put it in `lib/`, start it with `# py2me-lib: name=... version=...`, and share its PY2ME subset on the Libraries page. Other programs then `import` it, and the packer bundles it automatically.

### A word on trust

The sandbox protects your files, not your attention: a game can still use the network and the screen. Run apps from people you know, and read the description before you install.

**Remember:** one folder, one `main.py`, assets in `assets/`; pack, test in the sandbox, then share the single `.p2c`.

**Exercise:** take any program from this course that uses a file (for example the notebook of Chapter 12), put it in `projects/notebook/main.py`, pack it as an *App*, then open it from Py2Runner and check where its file ends up.

**Solution:** the notebook file is in `sandbox/notebook/` of your storage folder, not next to your original script: that is the sandbox at work.

