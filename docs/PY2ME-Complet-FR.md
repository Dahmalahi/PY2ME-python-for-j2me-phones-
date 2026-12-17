# Documentation PY2ME

*Python 3 pour téléphones J2ME - version 3.1.2*

DASH ANIMATION V2 - 2026-12-14

---

## À propos de ce document

Voici le cours PY2ME complet en un seul fichier : installer l'application, apprendre l'éditeur, écrire du Python, utiliser les fichiers et la carte SD, créer des jeux et jouer du son. Il correspond à PY2ME 3.1.2 (MIDP 2.0 / CLDC 1.1). Le même texte se trouve sur le site officiel.

> Une partie de cette version (3D, entiers géants, générateurs, bibliothèques, Py2Runner) a été écrite sans téléphone de test : signalez tout comportement étrange sur le forum.

## Sommaire

1. Leçon 1 - Installation et premier lancement
2. Leçon 2 - L'écran d'accueil et les touches
3. Leçon 3 - L'éditeur de code
4. Leçon 4 - Bases de Python dans PY2ME
5. Leçon 5 - Lancer des scripts, console et input()
6. Leçon 6 - Dossier de stockage et fichiers
7. Leçon 7 - Vos propres modules et paquets
8. Leçon 8 - Canvas de jeu : fonctions gfx
9. Leçon 9 - Le mini-pygame
10. Leçon 10 - Son et musique
11. Leçon 11 - Limites, erreurs et astuces
12. Leçon 12 - Coder avec des blocs
13. Leçon 13 - Empaqueter, partager et tester des apps
14. Leçon 14 - Les bibliothèques
15. Leçon 15 - Entiers géants et générateurs
16. Leçon 16 - La 3D
17. Leçon 17 - Les noms PyS60
18. Leçon 18 - Accès au web
19. Leçon 19 - L'API des icônes
20. Leçon 20 - Le site web et la copie hors ligne
21. Référence de l'API
22. Questions fréquentes
23. Crédits et licences


## Leçon 1 - Installation et premier lancement

*Ce qu'il faut au téléphone, comment installer PY2ME et votre premier script.*

### Ce qu'il faut

- Un téléphone Java avec **MIDP 2.0** et **CLDC 1.1** (la plupart des Nokia, Sony Ericsson, Samsung et Motorola Java à partir de 2005 environ).
- En option **JSR-75** (accès aux fichiers) : sauvegarder des scripts, lire la carte SD et charger vos propres modules.
- En option **JSR-135** (média) : jouer du son et de la musique.
- Toutes les tailles d'écran conviennent. 240x320 est idéal ; les jeux s'adaptent à l'écran.

### Installer

1. Récupérez le fichier `.jar` sur la page de téléchargement. Si vous avez aussi un `.jad`, gardez les deux dans le même dossier.
2. Mettez-le sur le téléphone : câble USB, Bluetooth, carte mémoire, ou téléchargement direct avec le navigateur du téléphone.
3. Ouvrez le fichier depuis le gestionnaire de fichiers et acceptez l'installation.
4. Au premier lancement, le téléphone peut demander l'autorisation d'utiliser les fichiers ou le média. Choisissez **Autoriser** (ou **Toujours demander**) : sans cela, la sauvegarde de fichiers et le son ne marcheront pas.

### Premier lancement

L'application s'ouvre sur l'**écran d'accueil**. Choisissez **Editor**, puis appuyez sur la touche écran gauche (**Run**). La sortie s'affiche sur une page console.


**Exemple:** `hello.py`

```python
print("Hello from PY2ME!")
name = input("Your name? ")
print("Nice to meet you,", name)
```


> Appuyez sur **5** (ou touchez le code) pour modifier le script dans la boîte de texte du téléphone. Voir la leçon sur l'éditeur.

### Si ça ne démarre pas

- Vérifiez dans la fiche technique que le téléphone gère MIDP 2.0 et CLDC 1.1.
- Libérez de la mémoire : fermez les autres applications Java.
- Installation depuis un `.jad` ? Le `.jar` doit porter exactement le nom écrit dans le `.jad`.


## Leçon 2 - L'écran d'accueil et les touches

*Menus, touches écran, tactile et icônes animées.*

### La forme de page

Chaque écran a la même forme : un **en-tête bleu** (logo Python, titre, petite info), le **corps**, et un **pied** avec deux libellés de touches écran et parfois un indice au centre. Les couleurs sont celles de Python : bleu, jaune et blanc.

### Écran d'accueil

| Entrée | Ce qu'elle fait |
|---|---|
| Editor | Retour à votre script en cours |
| New script | Démarre un script vide |
| Open script | Scripts du dossier de stockage (touche `*` pour en supprimer un) |
| Examples | Programmes prêts à l'emploi : maths, classes, fichiers, jeux, son, 3D, grands nombres |
| Code with blocks | Construire un programme avec des blocs (Leçon 12) |
| Pack app (.p2c) | Choisir un projet, le vérifier et l'empaqueter en un fichier (Leçon 13) |
| Py2Runner | Tester des apps et des jeux : fichiers du téléphone ou en ligne (Leçon 13) |
| Updates & libraries | Nouvelles versions, actualités, gestionnaire de bibliothèques (Leçons 14, 20) |
| Files (browser) | Parcourir la carte SD et la mémoire, ouvrir des fichiers texte |
| Storage folder | Choisir où vivent scripts, modules, images et sons |
| Settings | Largeur d'indentation et fréquence d'images des jeux |
| Help & limits | Un résumé, et les formats sonores que le téléphone annonce |
| About | Version et mémoire libre |
| Exit | Ferme PY2ME |

### Touches et tactile

- **Haut / Bas** déplacent la sélection, **5** (ou la touche écran gauche) l'ouvre, la **touche écran droite** revient ou ouvre des options.
- Sur écran tactile : touchez une ligne, glissez pour défiler, touchez le pied de page pour les touches écran.
- Les icônes tombent en rebondissant à l'ouverture d'une page, l'icône sélectionnée « pop » dans un cercle jaune et un toucher envoie une onde sur la ligne. L'animation dure moins d'une seconde puis l'écran est au repos : elle ne coûte rien en batterie.

### Carte avec spinner

Les tâches lentes (lecture d'un dossier, sauvegarde, ouverture d'un fichier) affichent une petite carte avec un spinner. Attendez la fin.


## Leçon 3 - L'éditeur de code

*Couleurs, édition avec la boîte de texte native et menu de l'éditeur.*

### Lire le code

L'éditeur dessine votre programme en **couleurs** : mots-clés en jaune, fonctions intégrées en bleu clair, chaînes en jaune pâle, nombres en bleu, commentaires en gris. Il affiche les **numéros de ligne** et une **ligne de curseur** surlignée.

### Modifier

**Appuyez sur 5, ou touchez le code (écrans tactiles), pour ouvrir la boîte de texte du téléphone** avec tout le programme. Tapez, puis choisissez **Done** pour rapporter le texte, ou **Cancel**. Cela marche avec n'importe quel clavier, T9 ou clavier tactile.

> Si le script est trop long pour la boîte de texte du téléphone, on vous le dit. Utilisez **Edit this line** dans le menu, ou découpez votre script en modules.

### Se déplacer

| Touche | Action |
|---|---|
| Haut / Bas | Ligne précédente / suivante |
| Gauche / Droite | Colonne précédente / suivante |
| 1 / 7 | Page précédente / suivante |
| 9 / 3 | Début / fin de ligne |
| 5 | Modifier dans la boîte de texte |
| `#` | Lancer le script |
| `*` ou touche écran droite | Menu de l'éditeur |

Sur écran tactile, glissez pour faire défiler le code dans tous les sens.

### Le menu de l'éditeur

| Élément | Ce qu'il fait |
|---|---|
| Edit code / Edit this line | Boîte de texte pour tout le programme ou la ligne du curseur |
| Run | Lance le script (console, ou canvas de jeu pour les graphiques) |
| Save / Save As | Écrit dans le dossier de stockage ; un nom peut aussi être un chemin complet |
| Insert snippet | Ajoute un morceau de code prêt à l'emploi à la ligne du curseur |
| Find / Replace | Tout remplacer, ou compter les occurrences |
| Check syntax | Montre l'erreur et place le curseur sur la mauvaise ligne |
| Indent / Unindent / Comment | Agissent sur la ligne du curseur |
| Duplicate / Delete line, Go to line | Outils de ligne |
| Undo last edit | Annule la dernière modification d'outil ou de boîte de texte |
| Home menu | Retour à l'écran d'accueil |

### Sauvegarder

**Save As** demande un nom comme `jeu.py` ou `jeux/snake.py`. Les dossiers sont créés pour vous. Les modifications non sauvegardées sont protégées : PY2ME demande avant de les jeter.


## Leçon 4 - Bases de Python dans PY2ME

*Ce que comprend l'interpréteur, avec de petits programmes.*

PY2ME exécute un grand sous-ensemble de **Python 3** : un vrai analyseur lexical, un parseur et un évaluateur dans votre téléphone.

### Données

- `int` (toute taille : entiers géants, Leçon 15), `float`, `bool`, `str`, `None`
- `list`, `tuple`, `dict`, `set`, `range`


**Exemple:** `basics.py`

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


### Structures de contrôle

`if / elif / else`, `while`, `for` (avec `else`), `break`, `continue`, `try / except / else / finally`, `raise`, `assert`, `with`, `del`, `global`, `nonlocal`.

### Fonctions et classes

Les fonctions ont des valeurs par défaut, `*args`, `**kwargs`, des fermetures et des décorateurs ; `lambda` fonctionne. La récursion va jusqu'à 100 niveaux. Les classes gèrent l'héritage, `super()` et les méthodes spéciales usuelles (`__init__`, `__str__`, `__repr__`, `__eq__`, `__lt__`, `__add__`, `__len__`, `__getitem__`, `__setitem__`, `__contains__`, `__call__`).


**Exemple:** `classes.py`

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


### Erreurs


**Exemple:** `errors.py`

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


### Fonctions pratiques

- Compréhensions de listes, d'ensembles et de dictionnaires, tranches, dépaquetage avec étoile, comparaisons chaînées, `a if c else b`.
- f-strings avec formats (`f"{x:.2f}"`), formatage `%`, `str.format`, `format()`.
- Fonctions intégrées : `print input len range abs min max sum round pow divmod sorted reversed enumerate zip map filter all any chr ord hex bin oct repr isinstance issubclass hasattr getattr setattr callable id hash iter next vars dir format int float str bool list tuple dict set frozenset type`.
- Modules : `math`, `random`, `time` (`time.sleep` peut être arrêté), `sys`, `os`, `pygame`.

### Non géré

OpenGL ES, `dataclasses`, `async`, `match`, les *expressions* génératrices paresseuses (`(x for x in ...)` est construite d'un coup : écrivez une fonction génératrice pour une suite infinie), et les parties de la bibliothèque standard qui ne sont pas dans les sous-ensembles de la Leçon 14.

> **Attention:** Les téléphones sont lents. Évitez les énormes boucles, gardez des `int`, et dans les jeux appelez `gfx_repaint()` une fois par image.


## Leçon 5 - Lancer des scripts, console et input()

*Console ou canvas de jeu, arrêter un script, lire les erreurs.*

### Deux façons de lancer

Quand vous appuyez sur **Run**, PY2ME regarde votre code :

- S'il utilise une fonction `gfx_*` ou importe `pygame`, il ouvre le **canvas de jeu plein écran** (voir graphiques et pygame).
- Sinon il s'exécute dans la **console** : une page de texte où écrit `print()`.

### La console

- Le pied affiche **Stop** (gauche) et **Editor** (droite).
- La page suit les nouvelles lignes. Remontez avec les touches ou en glissant ; redescendez en bas pour suivre à nouveau.
- La console garde les derniers milliers de caractères : affichez moins dans les longues boucles.

### input()

`input("question")` ouvre la boîte de texte du téléphone. Choisissez **OK** pour répondre ou **Stop script** pour arrêter le programme.


**Exemple:** `hello.py`

```python
print("Hello from PY2ME!")
name = input("Your name? ")
print("Nice to meet you,", name)
```


### Erreurs

Les erreurs s'affichent avec leur type et le **numéro de ligne**, par exemple `NameError ... line 4`. Utilisez **Check syntax** dans le menu de l'éditeur pour sauter à une erreur de syntaxe avant de lancer.

### Arrêter

Console : appuyez sur **Stop**. Canvas de jeu : utilisez la touche retour / écran indiquée. `time.sleep()` et `gfx_repaint()` vérifient une demande d'arrêt : une boucle qui les appelle peut toujours être arrêtée.


## Leçon 6 - Dossier de stockage et fichiers

*Où vivent les fichiers, lire et écrire, open(), os, carte SD.*

### Le dossier de stockage

Les scripts, vos modules, images et sons sont lus depuis le **dossier de stockage**. Par défaut c'est un dossier `Python/` sur la carte mémoire (ou la mémoire du téléphone). **Vous le choisissez** : Menu > **Storage folder**, puis tapez un dossier comme `file:///e:/py2me/` (ou simplement `e:/py2me`), choisissez une mémoire avec **Memories...**, cherchez avec **Browse...**, ou **Auto-detect**. Le choix est mémorisé. Un script peut faire pareil avec `fs_set_root("e:/py2me")`.

### Chemins

- **Relatif** : `saves/jeu.txt` est dans le dossier de stockage. Les dossiers sont créés à l'écriture. `..` est refusé.
- **Absolu** : `e:/music/chanson.mid` ou `file:///e:/pics/a.png` atteint n'importe quel fichier de n'importe quelle mémoire : les scripts peuvent utiliser toute la carte SD.

### Fonctions

| Fonction | Ce qu'elle fait |
|---|---|
| `file_read(n)`, `file_write(n, s)`, `file_append(n, s)` | Fichiers texte |
| `file_delete(n)`, `file_exists(n)`, `file_list()`, `storage_info()` | Gérer les fichiers |
| `file_read_bytes(n, offset, count)` | Octets sous forme de liste 0..255 (lisez les gros fichiers par tranches) |
| `file_write_bytes(n, data, append)` | Écrire des octets |
| `file_listdir(path)` | Noms dans un dossier, les sous-dossiers finissent par `/` |
| `file_isdir(p)`, `file_size(p)`, `file_mkdir(p)`, `file_rename(p, new)` | Dossiers et infos |
| `fs_root()`, `fs_roots()`, `fs_set_root(url)` | Lire, lister ou changer le dossier de stockage |

> Écrire un nom sans extension ajoute `.py`. Lire, supprimer et tester prennent d'abord le fichier exact, puis `NOM.py`.


**Exemple:** `notes_io.py`

```python
name = "notes.txt"
print(file_write(name, "first line"))
file_append(name, "second line")
print(file_read(name))
print("exists:", file_exists(name))
print("scripts:", file_list())
print(storage_info())
```


### open() et with

`open(nom, mode)` gère `r w a x`, plus `b` pour le binaire (une liste d'entiers) et `+`. Méthodes : `read readline readlines write writelines seek tell truncate`, et on peut boucler sur un fichier. Les changements sont enregistrés par `flush()`, `close()` ou `with`.


**Exemple:** `files_demo.py`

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


### os et os.path


**Exemple:** `os_demo.py`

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


### Octets


**Exemple:** `bytes_demo.py`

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


### Le navigateur de fichiers

Menu > **Files** liste toutes les mémoires. Ouvrez les fichiers texte (`.py .txt .md .json .csv`...) dans l'éditeur et sauvegardez-les au même endroit ; créez, renommez et supprimez fichiers et dossiers ; utilisez le dossier courant comme dossier de stockage.


## Leçon 7 - Vos propres modules et paquets

*Importer vos fichiers, paquets, sys.path, étendre pygame.*

### Importer depuis des fichiers

`import nom` regarde d'abord les modules intégrés, puis cherche **`nom.py`** ou **`nom/__init__.py`** dans :

1. le dossier de stockage,
2. son dossier `modules/`,
3. son dossier `lib/`,
4. chaque dossier de `sys.path`.


**Exemple:** `own_module.py`

```python
# Write a module to the storage folder, then import it like any Python file.
file_write("mylib.py", "def double(x):\n    return x * 2\n\nGREETING = 'hello from mylib'\n")
import mylib
print(mylib.GREETING, mylib.double(21))
# Modules are searched in: the storage folder, modules/, lib/ and sys.path
#   import sys; sys.path.append('e:/mylibs')
# Packages work too: mypkg/__init__.py, mypkg/util.py -> import mypkg.util
```


### Dossiers supplémentaires

```python
import sys
sys.path.append("e:/mylibs")
import tools
```

### Paquets et imports relatifs

Les imports pointés marchent (`import shapes.area`, `from shapes.area import square`). Dans un paquet, vous pouvez utiliser des imports relatifs : `from . import x`, `from .area import square`, `from ..other import y`.


**Exemple:** `package_demo.py`

```python
# A package: a folder with __init__.py. Relative imports work inside it.
file_mkdir("shapes")
file_write("shapes/__init__.py", "from .area import square\n")
file_write("shapes/area.py", "def square(x):\n    return x * x\n")
import shapes
print(shapes.square(7))
```


> Le script principal ne fait pas partie d'un paquet : utilisez-y des imports normaux (absolus).

### Compléter le mini-pygame

Comme le dossier de stockage est aussi cherché pour les noms pointés, déposez `pygame/extra.py` dedans et `import pygame.extra` le trouvera. C'est ainsi qu'on ajoute les morceaux manquants sans toucher à l'application.

### Bon à savoir

- Chaque module s'exécute une fois ; un second `import` le réutilise.
- Les imports circulaires voient un module à moitié rempli.
- Une erreur de syntaxe dans un module est signalée avec le nom du module et la ligne.
- Un module reçoit `__name__` (son nom) et `__package__`. Le script principal a `__name__ == "__main__"`.


## Leçon 8 - Canvas de jeu : fonctions gfx

*Dessiner formes, texte et images, lire touches et tactile.*

Les scripts qui appellent une fonction `gfx_*` ouvrent automatiquement un canvas plein écran quand vous appuyez sur **Run**.

### Dessiner

| Fonction | Ce qu'elle fait |
|---|---|
| `gfx_width()`, `gfx_height()` | Taille de l'écran |
| `gfx_clear(color)` | Remplit l'écran (noir par défaut) |
| `gfx_color(0xRRGGBB)` ou `gfx_color(r, g, b)` | Couleur courante |
| `gfx_rect(x, y, w, h, fill=True)` | Rectangle |
| `gfx_circle(x, y, r, fill=True)` | Cercle |
| `gfx_line(x1, y1, x2, y2)` | Ligne |
| `gfx_text(s, x, y)` | Texte ; `gfx_text_width(s)` et `gfx_text_height()` le mesurent |
| `gfx_pixel(x, y, color)` | Un pixel |
| `gfx_clip(x, y, w, h)` | Limite le dessin ; `gfx_clip()` réinitialise |
| `gfx_load_image(path)` | Renvoie un id d'image, ou -1 |
| `gfx_draw_image(id, x, y)` | La dessine ; `gfx_image_width(id)` / `gfx_image_height(id)` |
| `gfx_repaint()` | Affiche l'image. À appeler une fois par image |


**Exemple:** `bouncing.py`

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


### Touches

- `gfx_key_pressed(Canvas.LEFT)` est vrai tant que la touche est enfoncée. Constantes : `Canvas.UP DOWN LEFT RIGHT FIRE` et `Canvas.KEY_NUM0` à `KEY_NUM9`.
- `gfx_key_held(GameCanvas.LEFT_PRESSED)` et `gfx_key_state()` utilisent les masques de bits des touches de jeu.


**Exemple:** `keys_demo.py`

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


### Tactile

`gfx_pointer_pressed()`, `gfx_pointer_x()` et `gfx_pointer_y()` donnent le doigt.


**Exemple:** `touch_demo.py`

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

`gfx_load_image("/hero.png")` lit d'abord le JAR. Tout autre nom est lu dans le dossier de stockage, ou depuis un chemin absolu, puis dans le JAR.


**Exemple:** `image_demo.py`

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


### Un jeu plus grand


**Exemple:** `snake.py`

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



## Leçon 9 - Le mini-pygame

*Faire tourner des jeux pygame courants sur un téléphone.*

`import pygame` donne une petite version de pygame écrite en Python au-dessus du canvas. Run ouvre le canvas de jeu automatiquement.

### Géré

- `init`, `quit`, `display.set_mode / flip / update / get_surface`
- `Surface` (`fill`, `blit`, `get_rect`, `copy`), `Rect` (tous les attributs usuels et `move`, `inflate`, `clamp`, `union`, `colliderect`, `collidepoint`...)
- `draw.rect / circle / line / lines / polygon / ellipse`
- `font.SysFont / Font` et `render`
- `image.load` (dossier de stockage, chemin absolu ou JAR)
- `event.get / poll / pump`, `key.get_pressed`, `mouse.get_pos / get_pressed` (tactile)
- `time.Clock / delay / get_ticks`
- `sprite.Sprite / Group`, `spritecollide`, `groupcollide`
- `math.Vector2`, `transform.scale` (formes vectorielles), `locals`, et `mixer` (voir son)


**Exemple:** `pygame_breakout.py`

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


### Taille d'écran

La taille demandée est adaptée au téléphone : un jeu 640x480 tourne sur 240x320, et les cercles utilisent le plus petit facteur d'échelle.

### Touches

Les flèches ou `2 4 6 8` donnent `K_UP K_LEFT K_RIGHT K_DOWN`. La touche centrale ou `5` donne `K_SPACE` et `K_RETURN`. Les chiffres donnent `K_0` à `K_9`. La plupart des téléphones n'ont pas de touches lettres : les lettres n'arrivent jamais.

### Non géré

Accès pixel par pixel (`get_at`), transparence alpha, rotation ou redimensionnement d'images, `subsurface`, `Mask`, `joystick`.


## Leçon 10 - Son et musique

*Fonctions snd, pygame.mixer, formats et dépannage.*

Le son utilise le moteur média du téléphone (JSR-135). Un son peut venir du **dossier de stockage**, d'un **chemin absolu** ou du **JAR**.

### Fonctions

| Fonction | Ce qu'elle fait |
|---|---|
| `snd_load(path)` | Renvoie un id, ou -1 (alors `snd_error()` dit pourquoi) |
| `snd_play(id, loops)` | 0 = une fois, 3 = trois fois de plus, -1 = sans fin |
| `snd_stop(id)`, `snd_pause(id)`, `snd_resume(id)` | Contrôle |
| `snd_volume(id, 0..100)` | Volume |
| `snd_busy(id)` | Vrai pendant la lecture |
| `snd_free(id)`, `snd_stop_all()` | Libérer |
| `snd_formats()` | Les types de contenu que ce téléphone sait jouer |

On peut ouvrir 12 sons à la fois. Tous les sons sont libérés à la fin du script.


**Exemple:** `sound_demo.py`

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


### Avec pygame

`pygame.mixer.Sound(fichier)` avec `play(loops)`, `stop`, `set_volume`, `get_busy` ; `mixer.Channel` ; et `mixer.music.load / play / stop / pause / unpause / set_volume / get_busy`.


**Exemple:** `sound_pygame.py`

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

Les formats lus dépendent du téléphone : en général MIDI, WAV, AMR, MP3 ou AAC. PY2ME regarde aussi les premiers octets du fichier, donc une mauvaise extension marche quand même. **Menu > Help & limits** liste ce que votre téléphone annonce.

### Si rien ne joue

- Affichez `snd_error()` et `snd_formats()`.
- Vérifiez le chemin et que le fichier est bien dans le dossier de stockage.
- Essayez d'abord un petit `.mid` ou `.wav`.
- Montez le volume média du téléphone et vérifiez le mode silencieux.
- Les tampons d'échantillons bruts ne sont pas gérés : utilisez des fichiers.


## Leçon 11 - Limites, erreurs et astuces

*Problèmes courants et comment les résoudre.*

### Limites

- Les entiers n'ont pas de limite de taille, mais les énormes sont lents : un résultat de plus d'environ 100000 chiffres est refusé.
- Les générateurs sont paresseux ; 48 générateurs non terminés au plus en même temps.
- La bibliothèque standard est couverte par des sous-ensembles (Leçon 14), pas complète. Pas d'OpenGL ES, de `dataclasses`, d'`async` ni de `match`.
- La 3D est de la 3D logicielle (Leçon 16) : environ 3000 triangles par image.
- Les fichiers binaires sont des listes Python d'entiers : lisez les gros fichiers par tranches.
- Les formats audio dépendent du téléphone ; les tampons bruts ne sont pas gérés.
- L'accès aux fichiers demande JSR-75 ; le son demande JSR-135.
- La boîte de texte du téléphone a une limite de taille qui varie selon le modèle.

### Erreurs courantes

| Message | Sens et solution |
|---|---|
| `NameError` | Le nom n'existe pas : vérifiez l'orthographe et qu'il est défini avant usage |
| `SyntaxError ... line N` | Utilisez **Check syntax** dans le menu de l'éditeur |
| `ImportError: No module named` | Mettez `nom.py` dans le dossier de stockage, `modules/` ou `lib/` |
| `IOError cannot read` | Mauvais chemin, ou le dossier de stockage n'est pas celui que vous croyez : affichez `fs_root()` |
| `RuntimeError: gfx_ functions need the game canvas` | Lancez avec **Run** depuis l'éditeur : les scripts gfx ouvrent le canvas |
| `RuntimeError: sound is not available` | Le téléphone n'a pas JSR-135 |
| `OverflowError` | Un résultat était trop grand (plus d'environ 100000 chiffres), ou une fonction demandait un nombre 64 bits |

### Astuces de vitesse

- Gardez les boucles courtes ; faites le gros travail une fois, pas à chaque image.
- Appelez `gfx_repaint()` une fois par image.
- Utilisez des entiers (`//`) plutôt que des flottants quand c'est possible.
- Chargez images et sons avant la boucle principale.

### Où trouver de l'aide

Lisez la référence, essayez le quiz et regardez les exemples dans l'application (Menu > Examples). Les nouvelles versions sont sur la page de téléchargement.


## Leçon 12 - Coder avec des blocs

*Construire un programme en choisissant des blocs. Sans taper de code.*

Les blocs servent à ceux qui ne veulent pas taper du Python, et aux essais rapides. Vous construisez une liste de blocs ; PY2ME la transforme en vrai programme Python que vous pouvez lancer, lire, modifier et empaqueter. Les mêmes blocs existent sur le site web (page Coder avec des blocs), et les deux utilisent le même format de fichier, `.p2b`.

### L'ouvrir

Menu > **Code with blocks**. L'écran montre vos blocs, indentés comme du Python. Appuyez sur un bloc pour le modifier, le déplacer ou le supprimer. Les dernières lignes sont des actions : **+ Add block**, **Run**, **See the Python code**, **Save blocks (.p2b)**, **Open blocks (.p2b)**, **Pack as app (.p2c)**, **New**. La touche `*` supprime le bloc sélectionné et `#` lance le programme.

### Les familles de blocs

| Famille | Blocs | Devient |
|---|---|---|
| Parler et demander | `say`, `ask` | `print(...)`, `input(...)` |
| Variables et listes | `set`, `change`, `random`, `list`, `add` | `x = ...`, `x += ...`, `random.randint`, `[]`, `.append` |
| Contrôle | `repeat`, `forever`, `if`, `else`, `while`, `until`, `for each`, `stop`, `wait`, `end` | `for _ in range(n):`, `while True:`, `if`, ... |
| Fonctions | `define`, `run` | `def nom():` et `nom()` |
| Écran de jeu (2D) | `clear`, `pen colour`, `box`, `circle`, `write`, `show frame` | `gfx_clear`, `gfx_color`, `gfx_rect`, `gfx_circle`, `gfx_text`, `gfx_repaint` |
| Avancé | `python line`, `note` | une ligne de Python quelconque, un commentaire |

Les blocs qui en contiennent d'autres (`repeat`, `forever`, `if`, `while`, `until`, `for each`, `define`) se ferment avec un bloc `end`. `else` fait passer un `if` à son autre branche.

### Texte et nombres dans les blocs

- Dans les blocs de **texte** (`say`, `ask`, `write`), tapez du texte simple. `{nom}` insère la valeur de la variable `nom` dans le texte : `Salut {nom} !`.
- Dans les blocs **nombre et condition**, tapez du Python : `score + 1`, `x > 5`, `reponse == "oui"`.

### Exemple : devine le nombre

Blocs (comme l'éditeur les montre) :

```
random secret = random 1..10
set tries = 0
ask "Devine un nombre de 1 à 10" -> g
repeat 3 times [
  change tries by 1
  if g == str(secret) [
    say "Gagné en {tries} essais !"
    stop loop
  ] else [
    say "Non, réessaie"
    ask "Encore ?" -> g
  ]
]
say "Le nombre était {secret}"
```

Python généré :

```python
import random

secret = random.randint(1, 10)
tries = 0
g = input("Devine un nombre de 1 à 10 ")
for _ in range(3):
    tries += 1
    if g == str(secret):
        print(f"Gagné en {tries} essais !")
        break
    else:
        print("Non, réessaie")
        g = input("Encore ? ")
print(f"Le nombre était {secret}")
```

### Aller plus loin

- **See the Python code** montre ce que font les blocs. **Edit** le copie dans l'éditeur, où vous pouvez le changer (il ne suit plus les blocs).
- **Pack as app (.p2c)** enregistre les blocs et ouvre l'empaqueteur : les blocs deviennent du Python, et le fichier `.p2b` est gardé dans le paquet pour pouvoir le rouvrir en blocs plus tard.
- Sur le site, choisissez un bloc dans la palette colorée, remplissez ses champs nommés et dites où il va ; téléchargez le `.py` ou le `.p2b`, puis copiez-le sur votre téléphone.

> **Astuce :** Les blocs de jeu ne marchent qu'en mode jeu : un programme qui utilise `clear`, `box` ou `show frame` ouvre l'écran de jeu quand vous appuyez sur Run.

## Leçon 13 - Empaqueter, partager et tester des apps

*Transformer votre travail en un seul fichier, lancer sans risque les apps des autres.*

### Pourquoi empaqueter ?

Un jeu est souvent fait de plusieurs fichiers : le script principal, les modules qu'il importe, des images, des sons, des fichiers de niveaux. Un paquet **.p2c** met tout cela dans **un seul fichier**, vérifié contre les erreurs de syntaxe, qu'un autre téléphone PY2ME peut lancer. Vous partagez un fichier au lieu de dix.

Un `.p2c` est le format propre à PY2ME. Ce n'est **pas** du bytecode CPython `.pyc` (qui ne marche qu'avec une version de Python et ne peut pas tourner sur un téléphone).

### Empaqueter une app

Menu > **Pack app (.p2c)**. À l'étape 1, choisissez **quoi empaqueter** :

- le code de l'éditeur,
- n'importe quel fichier `.py` ou `.p2b` (blocs) du dossier de stockage,
- ou un **dossier de projet** : `projects/NOM/`, ou tout dossier qui contient `main.py`. Le dossier devient la racine du paquet : les imports et les fichiers marchent comme pendant vos tests.

À l'étape 2, remplissez le nom, l'auteur, la version, le type (**App** ou **Jeu**), l'option de retirer les commentaires, celle d'inclure le dossier `assets/`, et les **fichiers ou dossiers supplémentaires** (`data.txt, levels/`).

Ce qui entre dans le paquet :

1. Votre script principal et tous les modules qu'il importe (depuis le dossier du projet, `modules/` et `lib/`). Un fichier avec une **erreur de syntaxe arrête l'empaquetage** et indique le fichier et la ligne.
2. Les **ressources** : tout fichier dont le nom apparaît comme texte dans votre code (`"hero.png"`, `"levels/1.txt"`), le dossier `assets/`, et vos fichiers supplémentaires. Images, sons, textes et fichiers de données marchent tous. Limite : environ 3 Mo.
3. Pas empaquetés : les fichiers dont le nom est calculé (`"niveau" + str(n) + ".txt"` : mettez-les dans `assets/` ou listez-les en supplément), les chemins absolus, et les classes Java (un téléphone ne peut pas charger de nouveau code Java).

Le résultat est `apps/NOM.p2c`.

### Lancer n'importe quelle app : Py2Runner

Menu > **Py2Runner** teste une app ou un jeu écrit par quelqu'un d'autre :

- **Browse this phone (JSR-75)** : n'importe quel dossier de la carte mémoire ou de la mémoire du téléphone ; ouvre les `.p2c`, `.py` et `.p2b`.
- **My apps** : le dossier `apps/`.
- **Online apps / Online games** : le catalogue du site web PY2ME ; un téléchargement est enregistré dans `apps/online/` et s'ouvre aussitôt.

### Le bac à sable

Py2Runner lance l'app dans un **bac à sable**. L'app ne peut écrire que dans `sandbox/NOM/` de votre dossier de stockage ; les chemins absolus et le changement de dossier de stockage sont refusés. Ses ressources y sont copiées avant le démarrage, donc `file_read`, `open()`, `gfx_load_image`, `snd_load` et `pygame.image.load` les trouvent sous les mêmes noms. Cela protège vos fichiers d'une app que vous ne connaissez pas. Cela n'empêche pas une app d'utiliser le réseau ou l'écran : ne lancez que des apps de personnes de confiance.

### Publier

Sur le site, connectez-vous et utilisez **Apps & jeux** : envoyez votre `.p2c` (ou collez son contenu). Un administrateur l'approuve ; il apparaît ensuite dans Py2Runner > Online apps / games pour tout le monde.

### Outil pour PC

`tools/p2c_tool.py` (Python 3 sur PC) empaquette, dépaquette et lance les fichiers `.p2c` :

```
python p2c_tool.py pack main.py -n "Mon jeu" -a "Ann" -v 1.0
python p2c_tool.py unpack monjeu.p2c
python p2c_tool.py run monjeu.p2c
```

## Leçon 14 - Les bibliothèques

*Utiliser les modules intégrés, en télécharger d'autres, écrire les vôtres.*

### Trois sources de modules

1. **Intégrés** : déjà dans l'app. `import re`, `import json`... rien à télécharger.
2. **Le dépôt** : des modules partagés par la communauté sur le site. Menu > Updates & libraries > **Libraries** > Repository en télécharge un dans `lib/` (et les bibliothèques dont il a besoin).
3. **Vos propres fichiers** : tout fichier `.py` du dossier de stockage, de `modules/` ou de `lib/`. Un de vos fichiers qui porte le nom d'un sous-ensemble intégré (par exemple votre propre `queue.py`) a la priorité.

### Ce que veut dire « sous-ensemble »

Un téléphone ne peut pas contenir toute la bibliothèque Python. Chaque bibliothèque PY2ME est un **sous-ensemble** : la partie qui tient sur un téléphone et n'utilise que ce que PY2ME comprend. Les noms et la façon d'appeler sont les mêmes que sur PC : la plupart du code écrit pour le module complet marche.

### Les sous-ensembles intégrés

| Module | Ce que vous avez |
|---|---|
| `re` | expressions régulières |
| `json` | `dumps`, `loads`, `dump`, `load` |
| `datetime`, `calendar` | dates, heures, tableaux de mois |
| `collections` | `defaultdict`, `Counter`, `deque`, `namedtuple` |
| `itertools`, `functools`, `operator` | itérateurs paresseux, `reduce`, `partial`, `itemgetter` |
| `string`, `textwrap`, `html`, `fnmatch`, `pprint` | outils de texte |
| `copy`, `types`, `typing`, `abc`, `enum`, `contextlib` | outils du langage |
| `hashlib`, `base64`, `binascii`, `struct`, `uuid`, `secrets` | empreintes, encodages, données binaires, identifiants aléatoires |
| `heapq`, `bisect`, `queue`, `threading` | tas, recherche triée, files, « threads » séquentiels |
| `io`, `csv`, `statistics`, `fractions`, `logging` | fichiers en mémoire, tableaux, statistiques, fractions exactes, journaux |
| `requests` | requêtes web |
| `e32`, `appuifw`, `graphics`, `key_codes`, `audio`, `sysinfo` | noms PyS60 (Leçon 17) |
| `icons` | la galerie d'icônes (Leçon 19) |

Menu > Updates & libraries > Libraries > **Built-in libraries** les liste toutes ; appuyez sur l'une pour lire sa description.

### Le gestionnaire de bibliothèques

- **Built-in libraries** : la liste ci-dessus.
- **Installed (lib/)** : les fichiers de `lib/` ; ouvrez-en un dans l'éditeur, mettez-le à jour depuis le dépôt, ou supprimez-le.
- **Repository (download)** : choisissez une bibliothèque ; PY2ME télécharge son sous-ensemble PY2ME, vérifie qu'il n'a pas d'erreur de syntaxe, et installe les bibliothèques dont elle a besoin.

### Écrire votre bibliothèque

Une bibliothèque est un fichier Python ordinaire. Commencez-le par une ligne d'en-tête pour que le gestionnaire affiche sa version :

```python
# py2me-lib: name=mathx version=1.0 subset=yes requires=
def clamp(x, lo, hi):
    return max(lo, min(hi, x))
```

Enregistrez-le sous `lib/mathx.py`, puis `import mathx` partout. Pour le partager, utilisez **Bibliothèques** sur le site : collez le sous-ensemble PY2ME (obligatoire) et, si vous voulez, la version complète pour PC.

> **Astuce :** Gardez une bibliothèque petite et testez-la sur le téléphone : les boucles sur de grosses données y sont lentes.

### Le flux de mises à jour

L'app lit `feed.php` sur le site : version, nouvelles, liste des bibliothèques et catalogue d'apps. Elle vérifie au plus une fois par jour (désactivable dans Settings). Si le site bloque le téléphone, l'app réessaie par le proxy (Leçon 18).

## Leçon 15 - Entiers géants et générateurs

*Deux nouveautés du langage ajoutées en 3.1.1 et 3.1.2.*

### Des entiers de toute taille

Un `int` n'a pas de limite de taille. Les nombres restent des valeurs 64 bits rapides jusqu'à ce qu'un résultat soit trop grand, puis ils deviennent automatiquement des **entiers géants**. Vous n'avez rien à faire.

```python
print(2 ** 100)                  # 1267650600228229401496703205376
f = 1
for i in range(1, 26):
    f *= i
print(f)                         # 25! = 15511210043330985984000000
print(int("123456789012345678901234567890") + 1)
print(pow(7, 12345, 10 ** 9 + 7))   # puissance modulaire rapide
print((2 ** 100).bit_length())      # 101
```

Ce qui marche : `+ - * // % ** divmod abs`, les comparaisons, les décalages et `& | ^ ~`, `int(texte)`, `hex bin oct`, `format`, les grands nombres écrits directement dans le source, et `math.factorial gcd lcm isqrt comb perm prod`.

Limites : un résultat de plus d'environ **100000 chiffres** est refusé, `math.factorial` s'arrête à 5000, et les très grands nombres sont lents sur un téléphone. La division de deux nombres énormes est l'opération la plus lente.

### Générateurs

Une fonction qui contient `yield` est un **générateur**. L'appeler n'exécute pas le corps ; cela renvoie un objet. Le corps s'exécute, un `yield` à la fois, quand vous demandez la valeur suivante (avec `next()` ou une boucle `for`).

```python
def carres(limite):
    n = 1
    while n * n <= limite:
        yield n * n
        n += 1

for s in carres(50):
    print(s)                     # 1 4 9 16 25 36 49
```

#### Générateurs infinis

Comme les générateurs sont paresseux, ils peuvent être infinis :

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

#### Plus d'outils

- `yield from autre` passe la main à un autre itérable.
- `g.send(valeur)` relance un générateur et fait que le `yield` rend `valeur` :

```python
def cumul():
    total = 0
    while True:
        x = yield total
        total += x

t = cumul()
next(t)                 # le démarre
print(t.send(5), t.send(10))    # 5 15
t.close()
```

- `g.close()` termine un générateur.
- `itertools.count`, `cycle`, `repeat`, `chain`, `islice`, `takewhile`, `accumulate` sont aussi des générateurs paresseux.

#### Comment ça marche, et ses limites

Chaque générateur non terminé tourne sur son propre fil, et PY2ME passe la main de l'un à l'autre pour qu'un seul tourne à la fois. Au plus **48 générateurs non terminés** peuvent exister en même temps : finissez-les, fermez-les avec `close()`, ou laissez le script se terminer (tous sont alors nettoyés). Une *expression génératrice* `(x for x in ...)` est encore construite d'un coup : écrivez une fonction génératrice quand il vous en faut une infinie.

## Leçon 16 - La 3D

PY2ME a son propre **moteur 3D logiciel**. Il n'a besoin ni d'une puce 3D ni de M3G (JSR-184) : il dessine des triangles avec le graphisme 2D normal du téléphone, donc il marche sur tout téléphone qui fait tourner PY2ME. Les textures ne sont pas gérées ; les formes sont ombrées à plat.

### Les axes : X, Y et Z

- **X** va vers la droite, **Y** va vers le haut, **Z** vient vers vous (repère direct).
- La caméra est à un point et regarde un point cible. Les angles sont en **degrés**.
- `g3d_axes(1)` dessine les trois axes depuis l'origine : **X rouge, Y vert, Z bleu**.

### Un cube qui tourne

```
a = 0
cube = g3d_cube(1.5)              # taille
g3d_color(cube, 0x3399FF)
g3d_camera(0, 1.5, 5)             # x, y, z de l'oeil ; regarde (0, 0, 0)
g3d_axes(1)
while True:
    a += 3
    g3d_rotate(cube, a * 0.5, a, 0)   # degrés autour de X, Y, Z
    gfx_clear(0x101820)
    g3d_render(1)                  # 0 fil de fer, 1 plein, 2 plein + arêtes
    gfx_repaint()
```

### Les formes

| Fonction | Crée |
|---|---|
| `g3d_cube(taille)`, `g3d_box(l, h, p)` | Cube, boîte |
| `g3d_sphere(rayon, segments=8)` | Sphère (4 à 16 segments) |
| `g3d_cylinder(rayon, hauteur, segments=12)` | Cylindre |
| `g3d_pyramid(base, hauteur)` | Pyramide à base carrée |
| `g3d_plane(largeur, profondeur)` | Sol plat (visible des deux côtés) |
| `g3d_mesh(sommets, faces)` | Votre forme : `[(x, y, z), ...]` et `[(a, b, c), (a, b, c, d), ...]` |
| `g3d_load_obj(chemin)` | Un fichier Wavefront `.obj` du dossier de stockage |

Chaque fonction renvoie un **id**. Les faces doivent être listées **dans le sens inverse des aiguilles d'une montre vues de l'extérieur**.

### Déplacer les objets

| Fonction | Ce qu'elle fait |
|---|---|
| `g3d_move(id, x, y, z)` | Position |
| `g3d_rotate(id, rx, ry, rz)` | Rotation en degrés (X, puis Y, puis Z) |
| `g3d_scale(id, s)` ou `g3d_scale(id, sx, sy, sz)` | Taille |
| `g3d_color(id, 0xRRGGBB)` | Couleur |
| `g3d_show(id, False)`, `g3d_remove(id)` | Cacher, supprimer |
| `g3d_camera(x, y, z, tx=0, ty=0, tz=0)` | Caméra et cible |
| `g3d_fov(degrés)` | Champ de vision (10 à 150, 60 par défaut) |
| `g3d_light(x, y, z)` | Direction **vers** la lumière |
| `g3d_axes(longueur)` / `g3d_axes(False)` | Montrer ou cacher les axes X Y Z |
| `g3d_project(x, y, z)` | Position écran `(sx, sy)` d'un point 3D, pour écrire une étiquette |
| `g3d_reset()` | Vider la scène |
| `g3d_render(mode)` | Dessiner. Renvoie le nombre de triangles dessinés |

### Limites

- Environ **3000 triangles par image** ; une sphère à 8 segments en a 128. Gardez des scènes petites sur les vieux téléphones.
- Les faces sont triées de la plus loin à la plus proche, donc deux grosses formes qui se traversent peuvent montrer de petites erreurs.
- Une face qui touche le plan de la caméra est ignorée : gardez la caméra hors de vos formes.
- Pas de textures, pas de transparence, pas de fichiers M3G.

### Dessiner une scène 3D pas à pas

1. Créez les objets une seule fois, avant la boucle : `cube = g3d_cube(1.5)`.
2. Réglez la caméra (`g3d_camera`) et, si vous voulez, la lumière (`g3d_light`).
3. Dans la boucle : changez les objets (`g3d_rotate`, `g3d_move`), effacez l'écran (`gfx_clear`), dessinez (`g3d_render`), affichez (`gfx_repaint`).

Utilisez `g3d_axes(1)` pendant que vous apprenez : il dessine les axes X, Y et Z, donc vous savez toujours où vous êtes.

## Leçon 17 - Les noms PyS60

PY2ME fournit des **sous-ensembles** des modules Python pour S60 (PyS60) les plus courants, pour que de simples programmes S60 tournent avec peu ou pas de changements. Les programmes se dessinent sur l'écran de jeu de PY2ME.

| Module | Ce que vous avez |
|---|---|
| `e32` | `ao_sleep`, `ao_yield`, `Ao_lock` (wait / signal), `in_emulator`, `file_copy`, `ao_callgate` |
| `appuifw` | `note`, `query`, `popup_menu`, `selection_list`, `Text`, `Listbox`, `Canvas`, `app.title / body / menu / exit_key_handler` |
| `graphics` | `Image.new((l, h))`, `Image.open(fichier)`, `clear`, `line`, `rectangle`, `ellipse`, `polygon`, `point`, `text`, `blit` |
| `key_codes` | `EKeyLeftArrow`, `EScancodeLeftArrow`, touches écran, sélection, chiffres, lettres |
| `audio` | `Sound.open(fichier)`, `play`, `stop`, `set_volume` |
| `sysinfo` | `display_pixels()` et des valeurs par défaut sans danger |

### Un programme PyS60 avec Canvas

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
    img.text((10, 20), u'Les fleches bougent la boite', fill=0xFFFFFF)
    canvas.blit(img)

canvas = appuifw.Canvas(redraw_callback=draw)
canvas.bind(EKeyLeftArrow, left)
canvas.bind(EKeyRightArrow, right)
appuifw.app.body = canvas
lock = e32.Ao_lock()
appuifw.app.exit_key_handler = lock.signal
lock.wait()
```

### Ce qui change par rapport à un vrai téléphone S60

- Un seul fil : `e32.ao_sleep(t, callback)` attend `t` secondes, puis appelle le callback.
- Les dialogues `appuifw` (`note`, `query`, `popup_menu`) sont des questions texte dans la console.
- `Ao_lock.wait()` fait tourner la boucle d'événements : elle redessine un Canvas, lit les touches, ou montre une Listbox comme un menu numéroté.
- Pas de `Form`, pas d'événements tactiles, pas de masques, pas de `Image.resize` / `getpixel` / `save`.

## Leçon 18 - Accès au web

*Télécharger des pages, envoyer des données, lire du JSON.*

PY2ME peut utiliser la connexion du téléphone. Ces fonctions sont intégrées :

| Fonction | Usage |
|---|---|
| `http_get(url)` | télécharger une page sous forme de texte |
| `http_post(url, data)` | envoyer un formulaire ou un texte |
| `http_request(method, url, ...)` | contrôle complet, renvoie `(status, text, type)` |
| `html_to_text(html)` | texte lisible depuis une page web |
| `url_encode(x)` | rendre un texte ou un dict sûr pour une URL |
| `net_proxy(mode)` | lire ou changer le mode du proxy |

### Une première requête

```python
try:
    page = http_get("https://example.com")
    print(html_to_text(page)[:300])
except IOError as e:
    print("échec :", e)
```

Le téléphone peut demander une permission la première fois. Le résultat est limité à 256 Ko.

### Le proxy

Beaucoup de téléphones Java ne savent pas ouvrir les sites https, et certains sites bloquent les clients qui ne sont pas des navigateurs. PY2ME peut passer par un proxy. Settings > **Proxy** a trois modes :

- **Off** : direct seulement.
- **Auto** (par défaut) : direct d'abord ; si cela échoue, est bloqué, ou si l'adresse commence par `https://`, il passe par le proxy.
- **Always** : toujours le proxy.

Le proxy par défaut est `http://cf-proxy.ndukadavid70.workers.dev/?url=` : l'adresse demandée est ajoutée à la fin, encodée. Vous pouvez le changer dans Settings.

### Du JSON depuis le web

```python
import json
texte = http_get("https://api.example.com/scores")
for ligne in json.loads(texte):
    print(ligne["name"], ligne["score"])
```

### Envoyer des données

```python
reponse = http_post("https://example.com/save", {"name": "Ann", "score": 120})
print(reponse)
```

Un dict est envoyé comme un formulaire web. Pour envoyer du JSON, passez le texte et le type de contenu : `http_post(url, json.dumps(data), "application/json")`.

### Comme sur PC : requests

```python
import requests
r = requests.get("https://api.example.com/items", params={"limit": 3})
if r.ok:
    print(r.json())
```

> **Attention :** Ne mettez jamais un mot de passe ou une clé secrète dans un script qui passe par un proxy que vous ne contrôlez pas.

## Leçon 19 - L'API des icônes

*33 icônes à dessiner dans n'importe quel script ou n'importe quelle autre app Java.*

Les icônes de PY2ME sont de petites images blanches que vous teintez avec une couleur. Les scripts Python peuvent les dessiner sans aucun fichier :

```python
icon_draw("play", 10, 10, 32, 0x00FF00)      # nom, x, y, taille, couleur
img = icon_image("save", 24, 0xFFFFFF)       # un id d'image
gfx_draw_image(img, 60, 10)
print(icon_list())                           # tous les noms
```

Noms : python, edit, new, open, examples, files, storage, settings, help, info, exit, file, folder, up, play, save, sound, check, trash, add, find, undo, code, home, blocks, package, runner, cloud, globe, game, app, user, sdcard.

`import icons` puis `icons.gallery()` les dessine toutes avec leur nom.

### Dans n'importe quelle autre app Java ME : IconKit

Le dossier source `tools/IconKit/` contient `IconKit.java`, les icônes et un README. Copiez `IconKit.java` dans votre `src/` et le dossier `icons/` dans les ressources de votre JAR, puis :

```java
Image ic = IconKit.get("play", 24, 0xFFFFFF);
IconKit.draw(g, "sdcard", 10, 10, 32, 0x4FC3F7);
String[] all = IconKit.names();
```

Les images sont mises en cache : l'appeler à chaque image ne pose pas de problème. Un nom inconnu donne un simple carré au lieu d'une erreur.

## Leçon 20 - Le site web et la copie hors ligne

*Compte, forum, publication, et emporter la documentation avec soi.*

### Ce que propose le site

- **Apprendre** : le manuel (ces leçons), le cours, la référence et le quiz.
- **Coder avec des blocs** : le constructeur de blocs dans votre navigateur.
- **Apps & jeux** : le catalogue testé par Py2Runner.
- **Bibliothèques** : le dépôt, avec les pull requests.
- **Forum** : questions, idées et rapports de bugs.

### Les comptes

Pas besoin de compte pour lire. Pour publier des apps, des jeux et des bibliothèques, ou ouvrir des pull requests, créez un compte (page Compte). Le tout premier compte créé est l'administrateur. Un cookie n'est posé que pendant que vous êtes connecté.

### Les pull requests

Sur la page d'une bibliothèque, choisissez **Pull requests**, modifiez le code et expliquez le changement. Un administrateur lit la différence ligne par ligne et la fusionne ou la ferme.

### La copie hors ligne

La page Télécharger propose toute la documentation en **un seul fichier à ouvrir sans internet** : le manuel, la référence de l'API avec exemples, et le cours, en français et en anglais. Copiez-le sur n'importe quel téléphone ou ordinateur et partagez-le librement : c'est une seule page HTML qui marche dans tout navigateur, avec une zone de recherche.


## Référence de l'API

La référence complète de l'API, avec comment appeler chaque fonction et un exemple pour chacune, est la partie suivante de ce livre (et la page *Référence de l'API* du site).

## Questions fréquentes

**Est-ce gratuit ?**

Oui. Téléchargez-le avec les liens de la page de téléchargement.

**Quels téléphones fonctionnent ?**

Les téléphones Java avec MIDP 2.0 et CLDC 1.1. L'accès aux fichiers demande JSR-75 et le son JSR-135.

**Comment taper du code sans clavier ?**

Appuyez sur 5 (ou touchez le code) pour ouvrir la boîte de texte du téléphone. T9 et claviers tactiles fonctionnent.

**Où sont sauvegardés mes scripts ?**

Dans le dossier de stockage. Vous le choisissez dans Menu > Storage folder (par exemple file:///e:/py2me/).

**Puis-je utiliser la carte SD ?**

Oui : utilisez le navigateur de fichiers, ou des chemins absolus comme e:/music/chanson.mid dans vos scripts.

**Fait-il tourner de vrais jeux pygame ?**

Un mini-pygame couvre les parties courantes (dessin, Rect, sprites, événements, mixer). Certaines fonctions avancées manquent - voir la leçon pygame.

**Pourquoi mon son ne joue-t-il pas ?**

Le téléphone décide des formats qu'il sait jouer. Affichez snd_error() et snd_formats(), et essayez un petit fichier MIDI ou WAV.


**Est-ce que PY2ME gère la 3D ?**

Oui, avec le moteur 3D logiciel de PY2ME (`g3d_*`, Leçon 16) : formes, caméra, lumière, textures, fichiers `.obj`, les axes X Y Z. Environ 3000 triangles par image. De vrais modèles `.m3g` marchent par le pont M3G facultatif sur les téléphones avec JSR-184. OpenGL ES n'est pas disponible.

**Les nombres peuvent-ils être aussi grands que je veux ?**

Oui (Leçon 15). Les entiers n'ont pas de limite de taille, mais un résultat de plus d'environ 100000 chiffres est refusé et les nombres énormes sont lents sur un téléphone.

**Est-ce que `while True: yield` marche ?**

Oui. Les générateurs sont paresseux. 48 générateurs non terminés au plus peuvent exister en même temps.

**Puis-je lancer des programmes Python pour S60 (PyS60) ?**

Les simples, oui : PY2ME a des sous-ensembles de `e32`, `appuifw`, `graphics`, `key_codes`, `audio` et `sysinfo` (Leçon 17). Les dialogues sont des questions texte et il n'y a qu'un seul fil.

**Comment partager un jeu avec un ami ?**

Empaquetez-le en un fichier `.p2c` (Leçon 13) et envoyez le fichier. Votre ami l'ouvre avec Py2Runner. Vous pouvez aussi le publier sur le site.

**Pourquoi un téléchargement parle-t-il de « browser check » ?**

Certains hébergeurs gratuits bloquent les applications qui ne sont pas des navigateurs. Laissez le proxy sur Auto (Leçon 18) ou mettez-le sur Always.

**Où trouver toute la documentation hors ligne ?**

Sur la page Télécharger du site : un seul fichier à copier sur n'importe quel téléphone ou ordinateur et à partager.

## Crédits et licences

Icônes : Material Design Icons (Pictogrammers, licence Apache 2.0). Forme du logo Python : Simple Icons (CC0). Le logo Python est une marque de la Python Software Foundation, utilisé ici pour signaler un outil Python. PY2ME est un projet indépendant, non affilié à la Python Software Foundation.

### Liens

- [GitHub](https://github.com/Dahmalahi/PY2ME-python-for-j2me-phones-/releases/tag/v3.1.2)
- [Telegram - Java Game Uploader 240x320](https://t.me/javagameuploader240_320/1817)


---

## PY2ME - Référence de l'API

### Language

Ce sont les fonctions intégrées de Python : toujours disponibles, sans import. Elles se comportent comme en Python 3.

### `print, input, len, range, abs, min, max, sum, round, pow, divmod`

Fonctions intégrées courantes.

**Comment l'appeler.** `print(a, b, sep=" ", end="\n")` écrit dans la console. `input(question)` demande une ligne de texte (l'écran montre une boîte de texte). `len`, `range(stop)` ou `range(start, stop, pas)`, `abs`, `min`, `max`, `sum(liste)`, `round(x, chiffres)`, `pow(x, y)` ou `pow(x, y, mod)`, `divmod(a, b)` -> `(quotient, reste)`.

```python
name = input("Name? ")
print("Hello", name, sep=", ", end="!\n")
print(divmod(17, 5), round(3.14159, 2), sum(range(1, 101)))
```

### `sorted, reversed, enumerate, zip, map, filter, all, any`

Aides pour itérer.

**Comment l'appeler.** `sorted(items, key=None, reverse=False)` renvoie une nouvelle liste triée ; `reversed(seq)` ; `enumerate(items, start=0)` donne `(indice, élément)` ; `zip(a, b)` apparie les éléments ; `map(f, items)`, `filter(f, items)` ; `all(items)` / `any(items)`.

```python
names = ["Cy", "Ann", "Bob"]
print(sorted(names, key=len))
for i, n in enumerate(names, 1):
    print(i, n)
print(list(zip(names, [3, 1, 2])), any(n.startswith("A") for n in names))
```

### `int, float, str, bool, list, tuple, dict, set, frozenset, type`

Types et conversions.

**Comment l'appeler.** Constructeurs et conversions de types : `int("42")`, `int("ff", 16)`, `float("1.5")`, `str(12)`, `bool(0)`, `list("abc")`, `tuple(...)`, `dict(a=1)`, `set(...)`. `type(x)` donne le type d'une valeur.

```python
print(int("42") + 1, float("1.5") * 2, list("abc"), set([1, 1, 2]))
print(type(3), type("x"))
```

### `isinstance, issubclass, hasattr, getattr, setattr, callable`

Introspection.

**Comment l'appeler.** Inspecter et modifier des objets : `isinstance(x, int)` (ou un tuple de types), `issubclass(A, B)`, `hasattr(obj, "nom")`, `getattr(obj, "nom", defaut)`, `setattr(obj, "nom", valeur)`, `callable(x)`.

```python
class P:
    pass
p = P()
setattr(p, "x", 5)
print(getattr(p, "x"), hasattr(p, "y"), isinstance(p, P))
```

### `chr, ord, hex, bin, oct, repr, format, id, hash, iter, next, vars, dir`

Autres fonctions intégrées.

**Comment l'appeler.** `chr(65)` -> `'A'`, `ord('A')` -> `65` ; `hex`, `bin`, `oct` donnent un texte dans cette base (toute taille) ; `repr(x)` le texte du programmeur ; `format(x, spec)` ; `iter(x)` et `next(it, defaut)` ; `vars(obj)` et `dir(obj)` listent les attributs.

```python
print(chr(9731), ord("a"), hex(255), bin(5), format(3.14159, ".2f"))
it = iter([10, 20])
print(next(it), next(it), next(it, "end"))
```

### Integers

Rien à importer : `int` n'a pas de limite de taille. Les valeurs restent des nombres 64 bits rapides jusqu'au débordement, puis deviennent des entiers géants automatiquement.

### `any size: 2 ** 200, int('123...'), pow(a, b, m), x.bit_length()`

Les entiers Python n'ont pas de limite de taille (les énormes sont lents sur un téléphone).

**Comment l'appeler.** Utilisez les entiers comme en Python : `+ - * // % **`, décalages et opérations de bits, `divmod`, `abs`, `hex`, `int(texte)` pour de longues suites de chiffres, `pow(a, b, m)` pour les puissances modulaires rapides, `x.bit_length()`. Les résultats de plus de 100000 chiffres sont refusés, et les très grands nombres sont lents sur un téléphone.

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

Une fonction avec `yield` renvoie un générateur paresseux : rien ne s'exécute avant de demander la valeur suivante. Les générateurs infinis marchent. Chaque générateur non terminé utilise un fil (48 au plus à la fois).

### `def f(): yield x  /  next(g)  /  g.send(v)  /  g.close()`

Générateurs paresseux : while True: yield marche. 48 générateurs non terminés au plus.

**Comment l'appeler.** Écrivez une fonction avec `yield` ; l'appeler donne un générateur. `next(g)` (ou une boucle `for`) l'exécute jusqu'au `yield` suivant. `g.send(v)` le relance et fait renvoyer `v` à `yield`. `g.close()` le termine. `yield from autre` passe la main à un autre itérable.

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

`import math`. Ces noms sont ajoutés en 3.1.2 et marchent avec des entiers de toute taille.

### `math.isqrt / comb / perm / lcm / fsum / prod`

Racine carrée entière, combinaisons, permutations, ppcm, somme exacte, produit (tous compatibles entiers géants).

**Comment l'appeler.** `isqrt(n)` racine carrée entière exacte ; `comb(n, k)` combinaisons ; `perm(n, k=None)` permutations ; `lcm(a, b)` ppcm ; `fsum(liste)` somme flottante précise ; `prod(liste, start=1)` produit. Tous acceptent les entiers géants.

```python
import math
print(math.isqrt(10 ** 40))          # 100000000000000000000
print(math.comb(52, 5))              # 2598960 poker hands
print(math.lcm(12, 18), math.prod([1, 2, 3, 4]))
```

### `math.sinh / cosh / tanh / copysign / isfinite / log1p / expm1`

Plus de fonctions flottantes.

**Comment l'appeler.** Plus de fonctions flottantes : sinus, cosinus et tangente hyperboliques ; `copysign(x, y)` donne `x` avec le signe de `y` ; `isfinite(x)` ; `log1p(x)` = log(1 + x) et `expm1(x)` = exp(x) - 1, précis pour de petits x.

```python
import math
print(math.tanh(0.5), math.copysign(3, -1), math.isfinite(1e308))
```

### Modules

Importez le module, puis appelez ses fonctions.

### `math`

Fonctions et constantes mathématiques.

**Comment l'appeler.** `import math` : `sqrt sin cos tan asin acos atan atan2 exp log log2 log10 pow floor ceil trunc fabs fmod hypot degrees radians gcd factorial isnan isinf pi e` plus les ajouts de la 3.1.2. `math.floor` et `ceil` renvoient un `int`.

```python
import math
print(math.sqrt(2), math.floor(-1.5), math.gcd(12, 18), math.factorial(20))
print(math.degrees(math.atan2(1, 1)))             # 45.0
```

### `random`

random(), randint(a, b), choice(seq), shuffle(list)...

**Comment l'appeler.** `import random` : `random()` flottant dans [0, 1) ; `randint(a, b)` inclut les deux bornes ; `randrange(stop)` ; `choice(liste)` ; `shuffle(liste)` (sur place) ; `uniform(a, b)` ; `seed(n)` pour des résultats répétables ; `sample(liste, k)`.

```python
import random
random.seed(1)
print(random.randint(1, 6), random.choice(["red", "green"]))
deck = list(range(10))
random.shuffle(deck)
print(deck)
```

### `time`

time(), sleep(secondes) (peut être arrêté).

**Comment l'appeler.** `import time` : `time.time()` secondes (flottant) ; `time.sleep(s)` attend (la touche Stop peut l'interrompre) ; `time.perf_counter()` pour mesurer. Pour les dates, utilisez `import datetime`.

```python
import time
t0 = time.perf_counter()
time.sleep(0.5)
print(round(time.perf_counter() - t0, 2), "seconds")
```

### Files

Ces fonctions sont intégrées : on les appelle par leur nom, sans import. Les noms sont relatifs au **dossier de stockage** (Menu > Storage folder). Le texte est lu et écrit en UTF-8. La plupart ne lèvent pas d'erreur en cas d'échec : elles renvoient `None`, `False` ou un texte qui commence par `Error:`, donc testez le résultat. Un chemin absolu comme `e:/music/a.mid` ou `file:///e:/py2me/a.txt` atteint n'importe quelle mémoire.

### `file_read(name)`

Lit un fichier texte ; renvoie le texte.

**Comment l'appeler.** **Paramètre :** `name`, un nom de fichier ou un chemin. **Renvoie :** tout le texte, ou `None` si le fichier est illisible. Un nom sans extension essaie aussi `NOM.py`.

```python
text = file_read("notes.txt")
if text is None:
    print("no such file")
else:
    print(len(text), "characters")
    print(text.split("\n")[0])
```

### `file_write(name, text)`

Écrit un fichier texte (ajoute .py à un nom relatif sans extension).

**Comment l'appeler.** **Paramètres :** `name`, `text`. **Renvoie :** un message (`Saved ...` ou `Error: ...`). Crée ou remplace le fichier. Un nom relatif sans extension reçoit `.py` : écrivez `notes.txt` pour garder votre nom.

```python
msg = file_write("score.txt", "42")
print(msg)                      # Saved score.txt
file_write("hello.py", "print('hi')")   # a script you can run later
```

### `file_append(name, text)`

Ajoute une ligne de texte à un fichier.

**Comment l'appeler.** **Paramètres :** `name`, `text`. **Renvoie :** un message. Ajoute `text` suivi d'un retour à la ligne à la fin du fichier (créé s'il manque). Pratique pour des journaux.

```python
file_append("log.txt", "game started")
file_append("log.txt", "level 1 done")
print(file_read("log.txt"))
```

### `file_delete(name)`

Supprime un fichier (nom exact d'abord, puis NOM.py).

**Comment l'appeler.** **Paramètre :** `name`. **Renvoie :** un message. Le nom exact est essayé d'abord, puis `NOM.py`. La suppression est définitive.

```python
if file_exists("old.txt"):
    print(file_delete("old.txt"))
```

### `file_exists(name)`

Vrai si le fichier existe.

**Comment l'appeler.** **Paramètre :** `name`. **Renvoie :** `True` ou `False`.

```python
if not file_exists("save.dat"):
    file_write("save.dat", "0")
```

### `file_list()`

Liste les fichiers .py du dossier de stockage.

**Comment l'appeler.** **Renvoie :** une liste des noms de fichiers `.py` du dossier de stockage (pas les sous-dossiers). Utilisez `file_listdir()` pour tout voir.

```python
for name in file_list():
    print(name)
```

### `storage_info()`

Texte avec le dossier de stockage et l'espace libre.

**Comment l'appeler.** **Renvoie :** un texte qui décrit le dossier de stockage et l'espace libre. Pratique pour comprendre les erreurs « cannot read ».

```python
print(storage_info())
```

### `file_read_bytes(name, offset=0, count=-1)`

Lit des octets sous forme de liste d'entiers 0..255.

**Comment l'appeler.** **Paramètres :** `name` ; `offset` où commencer ; `count` combien d'octets (`-1` = tout). **Renvoie :** une liste d'entiers 0..255, ou `None`. Lisez les gros fichiers par tranches pour économiser la mémoire.

```python
head = file_read_bytes("pic.png", 0, 8)
print(head)                      # [137, 80, 78, 71, 13, 10, 26, 10]
print(head[1:4] == [80, 78, 71])  # True: it is a PNG
```

### `file_write_bytes(name, data, append=False)`

Écrit une liste d'entiers en octets.

**Comment l'appeler.** **Paramètres :** `name` ; `data`, une liste d'entiers 0..255 ; `append=True` ajoute à la fin au lieu de remplacer. **Renvoie :** un message.

```python
file_write_bytes("data.bin", [1, 2, 3, 255])
file_write_bytes("data.bin", [4, 5], True)     # append
print(file_read_bytes("data.bin"))
```

### `file_listdir(path="")`

Noms dans un dossier ; les sous-dossiers finissent par /.

**Comment l'appeler.** **Paramètre :** `path`, un dossier (`""` = le dossier de stockage). **Renvoie :** une liste de noms ; les dossiers finissent par `/`. Marche avec des chemins absolus comme `"e:/"`.

```python
for name in file_listdir(""):
    kind = "folder" if name.endswith("/") else "file"
    print(kind, name)
print(file_listdir("e:/"))      # the memory card
```

### `file_isdir(path)`

Vrai si le chemin est un dossier.

**Comment l'appeler.** **Paramètre :** `path`. **Renvoie :** `True` si c'est un dossier.

```python
print(file_isdir("images"))
```

### `file_size(path)`

Taille en octets, ou -1 si absent.

**Comment l'appeler.** **Paramètre :** `path`. **Renvoie :** la taille en octets, ou `-1` si le fichier n'existe pas.

```python
n = file_size("music.mid")
print(n, "bytes" if n >= 0 else "missing")
```

### `file_mkdir(path)`

Crée un dossier et ses parents.

**Comment l'appeler.** **Paramètre :** `path`. **Renvoie :** un message. Crée le dossier (un niveau ; créez d'abord les parents).

```python
file_mkdir("saves")
file_write("saves/slot1.txt", "level=3")
```

### `file_rename(path, new_name)`

Renomme un fichier ou un dossier.

**Comment l'appeler.** **Paramètres :** `path` ; `new_name` (un nom, pas un chemin). **Renvoie :** un message.

```python
file_rename("draft.txt", "final.txt")
```

### `open(name, mode)`

Ouvre un fichier texte ou binaire : r w a x, b, +.

**Comment l'appeler.** **Paramètres :** `name` ; `mode` vaut `r` `w` `a` `x`, plus `b` pour le binaire (une liste d'entiers) et `+`. **Renvoie :** un objet fichier avec `read readline readlines write writelines seek tell truncate flush close` ; on peut boucler dessus. Utilisez `with` pour fermer le fichier (les changements sont enregistrés par `flush()`, `close()` ou à la fin du `with`).

```python
with open("todo.txt", "w") as f:
    f.write("milk\n")
    f.write("bread\n")
with open("todo.txt") as f:
    for line in f:
        print(line.strip())
```

### Storage

Choisissez où PY2ME lit et écrit. On le règle normalement une fois dans Menu > Storage folder ; ces fonctions permettent à un script de le lire ou de le changer.

### `fs_root()`

L'URL du dossier de stockage actuel.

**Comment l'appeler.** **Renvoie :** le dossier de stockage actuel sous forme de texte (par exemple `file:///e:/py2me/`), ou `None`.

```python
print(fs_root())
```

### `fs_roots()`

Liste des mémoires (carte SD, téléphone).

**Comment l'appeler.** **Renvoie :** une liste des mémoires (racines) que le téléphone propose : mémoire du téléphone, carte mémoire...

```python
for root in fs_roots():
    print(root)
```

### `fs_set_root(url)`

Change le dossier de stockage (mémorisé).

**Comment l'appeler.** **Paramètre :** `url`, un dossier comme `"e:/py2me"`. **Renvoie :** un message. Mémorisé pour la prochaine fois. Le dossier est créé si besoin.

```python
print(fs_set_root("e:/py2me"))
print(fs_root())
```

### os

`import os` donne les noms habituels. Les chemins utilisent `/`. `os` travaille sur le même dossier de stockage que les fonctions `file_*` ; la plupart lèvent `OSError` en cas d'échec (contrairement à `file_*`).

### `os.listdir(path)`

Noms dans un dossier (sans le / final).

**Comment l'appeler.** **Paramètre :** `path` (`"."` ou `""` = dossier de stockage). **Renvoie :** une liste de noms (dossiers sans le `/` final). Lève `OSError` si la lecture échoue.

```python
import os
for name in os.listdir("."):
    print(name)
```

### `os.getcwd()`

Le dossier de stockage.

**Comment l'appeler.** **Renvoie :** le dossier de stockage sous forme de texte.

```python
import os
print(os.getcwd())
```

### `os.mkdir(path) / os.makedirs(path)`

Crée un dossier.

**Comment l'appeler.** **Paramètre :** `path`. `makedirs` crée aussi tous les dossiers parents manquants. Lève `OSError` en cas d'échec.

```python
import os
os.makedirs("data/levels")
```

### `os.remove(path) / os.unlink(path)`

Supprime un fichier.

**Comment l'appeler.** **Paramètre :** `path`. Supprime un fichier. Lève `OSError` s'il n'existe pas.

```python
import os
try:
    os.remove("tmp.txt")
except OSError:
    print("nothing to delete")
```

### `os.rmdir(path)`

Supprime un dossier vide.

**Comment l'appeler.** **Paramètre :** `path`. Supprime un dossier vide.

```python
import os
os.rmdir("old_saves")
```

### `os.rename(src, dst)`

Renomme.

**Comment l'appeler.** **Paramètres :** `src`, `dst` (le nouveau nom). Lève `OSError` en cas d'échec.

```python
import os
os.rename("a.txt", "b.txt")
```

### `os.path.join(a, b, ...)`

Assemble des morceaux de chemin.

**Comment l'appeler.** **Paramètres :** des morceaux de chemin. **Renvoie :** un chemin avec des `/` entre eux.

```python
import os
p = os.path.join("saves", "slot1", "game.txt")
print(p)                        # saves/slot1/game.txt
```

### `os.path.exists / isfile / isdir(path)`

Teste un chemin.

**Comment l'appeler.** **Paramètre :** `path`. **Renvoie :** `True` ou `False`.

```python
import os
if os.path.isdir("saves") and os.path.exists("saves/slot1.txt"):
    print("save found")
```

### `os.path.getsize(path)`

Taille d'un fichier.

**Comment l'appeler.** **Paramètre :** `path`. **Renvoie :** la taille en octets. Lève `OSError` si absent.

```python
import os
print(os.path.getsize("data.bin"))
```

### `os.path.basename / dirname / split / splitext(path)`

Découpe un chemin.

**Comment l'appeler.** **Paramètre :** `path`. `basename` = dernière partie, `dirname` = tout ce qui précède, `split` = les deux, `splitext` = nom et extension.

```python
import os
p = "saves/slot1/game.txt"
print(os.path.basename(p))      # game.txt
print(os.path.dirname(p))       # saves/slot1
print(os.path.splitext(p))      # ('saves/slot1/game', '.txt')
```

### `os.path.abspath(path)`

Rend un chemin absolu (dans le dossier de stockage).

**Comment l'appeler.** **Paramètre :** `path`. **Renvoie :** le chemin complet dans le dossier de stockage.

```python
import os
print(os.path.abspath("notes.txt"))
```

### sys

`import sys`. Utile pour ajouter des dossiers où `import` cherche vos modules.

### `sys.path`

Liste de dossiers supplémentaires cherchés par import.

**Comment l'appeler.** Une liste de dossiers où `import` cherche, après le dossier de stockage, `modules/` et `lib/`. Ajoutez le vôtre.

```python
import sys
sys.path.append("e:/mylibs")
import mytools               # e:/mylibs/mytools.py
```

### `sys.argv, sys.platform, sys.version`

Informations de base.

**Comment l'appeler.** `sys.argv` est une liste avec le nom du script ; `sys.platform` et `sys.version` sont des textes.

```python
import sys
print(sys.platform, sys.version)
```

### Graphics

Les fonctions `gfx_*` dessinent sur le canvas de jeu. Un script qui utilise un nom `gfx_` ouvre le canvas tout seul quand on appuie sur Run. Les coordonnées commencent à (0, 0) en haut à gauche ; x va vers la droite, y vers le bas. Les couleurs sont des nombres `0xRRVVBB`. Dessinez une image complète, puis appelez `gfx_repaint()` une fois.

### `gfx_triangle(x1, y1, x2, y2, x3, y3, fill=True)`

Triangle.

**Comment l'appeler.** Dessine un triangle (contour avec `fill=False`).

```python
gfx_color(0x33CC66)
gfx_triangle(120, 40, 60, 140, 180, 140)
```

### `gfx_oval(x, y, w, h, fill=True)`

Ellipse dans un cadre.

**Comment l'appeler.** Dessine une ellipse qui tient dans le cadre `x, y, w, h`.

```python
gfx_color(0xFF66AA)
gfx_oval(40, 60, 160, 80)
```

### `gfx_new_image(w, h) / gfx_copy_image(id) / gfx_free_image(id)`

Images hors écran sur lesquelles on peut dessiner (une image chargée est d'abord copiée).

**Comment l'appeler.** `gfx_new_image(w, h)` crée une image hors écran vide (renvoie un id) ; `gfx_copy_image(id)` fait une copie dessinable de n'importe quelle image ; `gfx_free_image(id)` libère la mémoire. Dessinez dessus avec `gfx_target`.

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

Dessiner sur une image hors écran ; gfx_target(-1) revient à l'écran.

**Comment l'appeler.** Envoie tout le dessin vers une image hors écran ; `gfx_target(-1)` revient à l'écran. Revenez toujours à l'écran avant `gfx_repaint()`.

```python
tex = gfx_new_image(32, 32)
gfx_target(tex)
gfx_clear(0x2255AA)
gfx_target(-1)
```

### `gfx_width() / gfx_height()`

Taille de l'écran.

**Comment l'appeler.** **Renvoie :** la taille du canvas en pixels. Utilisez-les pour placer les éléments et que votre jeu s'adapte à tout écran.

```python
W = gfx_width()
H = gfx_height()
print(W, H)                    # for example 240 320
```

### `gfx_clear(color=0)`

Remplit l'écran.

**Comment l'appeler.** **Paramètre :** `color`, `0xRRVVBB` (noir par défaut). Remplit tout le canvas : appelez-le au début de chaque image.

```python
gfx_clear(0x102030)            # dark blue background
gfx_repaint()
```

### `gfx_color(rgb) / gfx_color(r, g, b)`

Choisit la couleur de dessin.

**Comment l'appeler.** Choisit la couleur de dessin pour la suite : `gfx_color(0xFF0000)` ou `gfx_color(255, 0, 0)`.

```python
gfx_color(255, 200, 0)         # orange
gfx_rect(10, 10, 50, 30)
```

### `gfx_rect(x, y, w, h, fill=True)`

Rectangle.

**Comment l'appeler.** **Paramètres :** coin haut gauche `x, y`, taille `w, h` ; `fill=False` ne dessine que le contour.

```python
gfx_clear(0)
gfx_color(0x00AAFF)
gfx_rect(20, 20, 100, 60)
gfx_color(0xFFFFFF)
gfx_rect(20, 20, 100, 60, False)
gfx_repaint()
```

### `gfx_circle(x, y, r, fill=True)`

Cercle.

**Comment l'appeler.** **Paramètres :** centre `x, y`, rayon `r` ; `fill=False` pour un contour.

```python
gfx_color(0xFFDD00)
gfx_circle(gfx_width() // 2, 100, 30)
gfx_repaint()
```

### `gfx_line(x1, y1, x2, y2)`

Ligne.

**Comment l'appeler.** Trace une ligne entre deux points avec la couleur courante.

```python
gfx_color(0xFFFFFF)
gfx_line(0, 0, gfx_width(), gfx_height())
```

### `gfx_text(s, x, y)`

Dessine du texte.

**Comment l'appeler.** **Paramètres :** texte `s` (toute valeur est convertie en texte), position `x, y` du coin haut gauche du texte.

```python
score = 120
gfx_color(0xFFFFFF)
gfx_text("Score: " + str(score), 4, 4)
```

### `gfx_text_width(s) / gfx_text_height()`

Mesure du texte.

**Comment l'appeler.** `gfx_text_width(s)` renvoie la largeur d'un texte ; `gfx_text_height()` la hauteur de ligne. Servent à centrer le texte.

```python
s = "GAME OVER"
x = (gfx_width() - gfx_text_width(s)) // 2
gfx_text(s, x, 150)
```

### `gfx_pixel(x, y, color)`

Dessine un pixel.

**Comment l'appeler.** Colore un pixel. C'est lent dans de grosses boucles : préférez `gfx_rect` pour les formes plus grandes.

```python
for i in range(50):
    gfx_pixel(10 + i, 10 + i, 0xFF0000)
```

### `gfx_clip(x, y, w, h) / gfx_clip()`

Limite ou réinitialise la zone de dessin.

**Comment l'appeler.** `gfx_clip(x, y, w, h)` limite le dessin à un rectangle ; `gfx_clip()` sans argument enlève la limite.

```python
gfx_clip(0, 0, 100, 100)
gfx_rect(0, 0, 240, 320)       # only the 100x100 corner is painted
gfx_clip()
```

### `gfx_load_image(path)`

Charge une image ; renvoie un id ou -1.

**Comment l'appeler.** **Paramètre :** `path` (dossier de stockage, chemin absolu ou ressource du JAR ; le PNG marche partout). **Renvoie :** un **id** d'image, ou `-1`. Chargez avant la boucle de jeu, pas à chaque image.

```python
hero = gfx_load_image("hero.png")
if hero < 0:
    print("image missing")
```

### `gfx_draw_image(id, x, y)`

Dessine une image chargée.

**Comment l'appeler.** **Paramètres :** `id` d'image donné par `gfx_load_image`, `gfx_new_image` ou `icon_image` ; position `x, y` de son coin haut gauche.

```python
gfx_draw_image(hero, 100, 200)
gfx_repaint()
```

### `gfx_image_width(id) / gfx_image_height(id)`

Taille de l'image.

**Comment l'appeler.** Taille d'une image en pixels.

```python
w = gfx_image_width(hero)
h = gfx_image_height(hero)
gfx_draw_image(hero, (gfx_width() - w) // 2, 10)
```

### `gfx_repaint()`

Affiche l'image (une fois par image).

**Comment l'appeler.** Affiche l'image dessinée et attend le temps d'une image (la vitesse du jeu dans Settings). Appelez-le **une fois par image**, après tout le dessin.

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

Lisez les touches et l'écran tactile pendant qu'un jeu tourne. Intégré, sans import. Interrogez une fois par image, après `gfx_repaint()` ou au début de la boucle.

### `gfx_key_pressed(Canvas.LEFT)`

Vrai tant que la touche est enfoncée.

**Comment l'appeler.** **Paramètre :** une constante de touche (`Canvas.UP DOWN LEFT RIGHT FIRE`, `Canvas.GAME_A..D`) ou un code de chiffre. **Renvoie :** `True` tant que la touche est tenue. Lisez-la une fois par image.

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

Teste un masque de touche de jeu.

**Comment l'appeler.** Même idée avec les masques de touches de jeu MIDP (`GameCanvas.LEFT_PRESSED`, `RIGHT_PRESSED`, `UP_PRESSED`, `DOWN_PRESSED`, `FIRE_PRESSED`).

```python
if gfx_key_held(GameCanvas.FIRE_PRESSED):
    print("fire!")
```

### `gfx_key_state()`

Toutes les touches de jeu en masque de bits.

**Comment l'appeler.** **Renvoie :** un nombre dont les bits disent quelles touches de jeu sont appuyées (à combiner avec les masques `GameCanvas.*_PRESSED` par `&`).

```python
state = gfx_key_state()
if state & GameCanvas.LEFT_PRESSED and state & GameCanvas.UP_PRESSED:
    print("up-left")
```

### `gfx_pointer_pressed() / gfx_pointer_x() / gfx_pointer_y()`

État de l'écran tactile.

**Comment l'appeler.** Écrans tactiles : `gfx_pointer_pressed()` vaut `True` tant qu'un doigt touche ; `gfx_pointer_x()` et `gfx_pointer_y()` donnent sa position.

```python
if gfx_pointer_pressed():
    gfx_circle(gfx_pointer_x(), gfx_pointer_y(), 6)
```

### `Canvas.UP DOWN LEFT RIGHT FIRE KEY_NUM0..9`

Constantes de touches.

**Comment l'appeler.** Constantes des touches : `Canvas.UP`, `DOWN`, `LEFT`, `RIGHT`, `FIRE`, `GAME_A` à `GAME_D`, `KEY_NUM0` à `KEY_NUM9`, `KEY_STAR`, `KEY_POUND`. Passez-les à `gfx_key_pressed`.

```python
if gfx_key_pressed(Canvas.KEY_NUM5):
    print("5 pressed")
```

### Sound

Le son demande un téléphone avec JSR-135. Fonctions intégrées, sans import. Chargez une fois, jouez plusieurs fois, libérez ensuite. Si un appel échoue, `snd_error()` dit pourquoi. 12 sons peuvent être ouverts en même temps ; tous sont libérés à la fin du script.

### `snd_load(path)`

Charge un son ; renvoie un id ou -1.

**Comment l'appeler.** **Paramètre :** `path`, un fichier son du dossier de stockage, un chemin absolu, ou dans le JAR. **Renvoie :** un **id** de son (0 ou plus), ou `-1` en cas d'échec (appelez alors `snd_error()`). MIDI et WAV marchent en général ; MP3/AMR dépendent du téléphone.

```python
beep = snd_load("beep.wav")
if beep < 0:
    print("cannot load:", snd_error())
else:
    snd_play(beep)
```

### `snd_play(id, loops=0)`

Joue ; 0 une fois, -1 sans fin.

**Comment l'appeler.** **Paramètres :** `id` donné par `snd_load` ; `loops` : `0` joue une fois, `3` joue trois fois de plus, `-1` joue sans fin. Il n'attend pas : le son joue pendant que le script continue.

```python
music = snd_load("theme.mid")
snd_play(music, -1)             # loop forever
```

### `snd_stop(id) / snd_pause(id) / snd_resume(id)`

Arrête, met en pause, reprend.

**Comment l'appeler.** **Paramètre :** `id`. Stop termine le son, pause garde la position, resume continue.

```python
snd_pause(music)
# ... later
snd_resume(music)
snd_stop(music)
```

### `snd_volume(id, level)`

Volume 0..100.

**Comment l'appeler.** **Paramètres :** `id` ; `level` de 0 (silence) à 100.

```python
snd_volume(music, 40)
```

### `snd_busy(id)`

Vrai pendant la lecture du son.

**Comment l'appeler.** **Paramètre :** `id`. **Renvoie :** `True` tant que le son joue.

```python
snd_play(beep)
while snd_busy(beep):
    pass                         # wait until it ends
print("done")
```

### `snd_free(id) / snd_stop_all()`

Libère un son ou tous.

**Comment l'appeler.** `snd_free(id)` libère un son ; `snd_stop_all()` arrête tout. Libérez les sons dont vous n'avez plus besoin (12 au maximum ouverts).

```python
snd_free(beep)
snd_stop_all()
```

### `snd_error()`

Raison du dernier échec sonore.

**Comment l'appeler.** **Renvoie :** un texte avec la dernière erreur de son (vide s'il n'y en a pas).

```python
if snd_load("song.mp3") < 0:
    print(snd_error())
```

### `snd_formats()`

Types de contenu que le téléphone sait jouer.

**Comment l'appeler.** **Renvoie :** une liste des types de contenu que le téléphone sait jouer (par exemple `audio/midi`, `audio/x-wav`).

```python
print(snd_formats())
```

### `pygame.mixer.Sound(file)`

Objet son : play(loops), stop(), set_volume(v), get_busy().

**Comment l'appeler.** **Paramètre :** `file`. **Renvoie :** un objet Sound avec `play(loops)`, `stop()`, `set_volume(v)` (0,0 à 1,0) et `get_busy()`.

```python
import pygame
pygame.init()
snd = pygame.mixer.Sound("beep.wav")
snd.set_volume(0.5)
snd.play()
```

### `pygame.mixer.music.load / play / stop / pause / unpause`

Contrôle de la musique de fond.

**Comment l'appeler.** Musique de fond : `load(file)` puis `play(loops)` ; `loops=-1` répète.

```python
import pygame
pygame.mixer.music.load("theme.mid")
pygame.mixer.music.play(-1)
```

### Icons

33 icônes intégrées (play, save, sdcard, blocks...) teintées de la couleur voulue. Intégré, sans import ; `import icons` ajoute une galerie. Pour d'autres apps Java ME, utilisez IconKit (tools/IconKit).

### `icon_list() / icon_count() / icon_name(i)`

Les noms des icônes intégrées (33 icônes : play, save, sdcard, blocks...).

**Comment l'appeler.** `icon_list()` renvoie tous les noms ; `icon_count()` combien ; `icon_name(i)` le nom du numéro `i`.

```python
print(icon_count())            # 33
print(icon_list()[:5])
print(icon_name(14))           # play
```

### `icon_draw(name, x, y, size=24, color=0xFFFFFF)`

Dessine une icône intégrée, teintée avec la couleur. Voir la page API des icônes.

**Comment l'appeler.** **Paramètres :** `name` (ou numéro) ; `x, y` coin haut gauche ; `size` de 8 à 128 pixels ; `color` teinte `0xRRVVBB`. Dessine sur l'écran (ou l'image hors écran courante).

```python
gfx_clear(0x102030)
icon_draw("play", 10, 10, 32, 0x00FF00)
icon_draw("sdcard", 60, 10, 32, 0x4FC3F7)
gfx_repaint()
```

### `icon_image(name, size=24, color=0xFFFFFF)`

Id d'image d'une icône, pour gfx_draw_image.

**Comment l'appeler.** Mêmes arguments que `icon_draw` mais renvoie un **id** d'image (mis en cache). Utilisez-le avec `gfx_draw_image`, `gfx_image_width`, ou comme texture 3D.

```python
save_icon = icon_image("save", 24, 0xFFFFFF)
gfx_draw_image(save_icon, 4, 4)
```

### `import icons`

Galerie de toutes les icônes.

**Comment l'appeler.** `icons.names` est la liste des noms ; `icons.draw(nom, x, y, taille, couleur)` et `icons.image(nom, taille, couleur)` sont des raccourcis ; `icons.gallery(cols=5, size=24)` dessine toutes les icônes avec leur nom : un moyen rapide de les parcourir.

```python
import icons
gfx_clear(0x102030)
icons.gallery(5, 28)
gfx_repaint()
```

### 3D

Le moteur 3D logiciel de PY2ME : X vers la droite, Y vers le haut, Z vers vous. Créez des objets (ils renvoient un **id**), réglez la caméra et la lumière une fois, puis dans la boucle de jeu déplacez les objets, effacez l'écran, appelez `g3d_render()` et `gfx_repaint()`. Intégré, sans import. Environ 3000 triangles par image.

### `g3d_cube(size) / g3d_box(w, h, d)`

Ajoute un cube ou une boîte ; renvoie un id. X à droite, Y en haut, Z vers vous.

**Comment l'appeler.** **Paramètres :** `size` (cube) ou `w, h, d` (boîte). **Renvoie :** un **id** d'objet. Centré en (0, 0, 0). Déplacez-le avec `g3d_move`.

```python
cube = g3d_cube(1.5)
wall = g3d_box(4, 2, 0.2)
g3d_move(wall, 0, 1, -3)
```

### `g3d_sphere(r, segments=8) / g3d_cylinder(r, h, segments=12)`

Sphère (4-16 segments) ou cylindre.

**Comment l'appeler.** Sphère de rayon `r` (4 à 16 segments : plus = plus rond et plus lent), cylindre de rayon `r` et hauteur `h`.

```python
ball = g3d_sphere(0.5, 10)
post = g3d_cylinder(0.2, 2, 8)
g3d_move(post, 2, 0, 0)
```

### `g3d_pyramid(base, height) / g3d_plane(w, d)`

Pyramide à base carrée ; sol plat visible des deux côtés.

**Comment l'appeler.** Pyramide à base carrée ; sol plat de `w` sur `d` dans le plan XZ (visible des deux côtés).

```python
roof = g3d_pyramid(2, 1.5)
floor = g3d_plane(10, 10)
g3d_move(floor, 0, -1, 0)
```

### `g3d_mesh(vertices, faces)`

Votre forme depuis [(x,y,z),...] et [(a,b,c),...] (sens inverse des aiguilles vu de l'extérieur ; quadrilatères permis).

**Comment l'appeler.** **Paramètres :** `vertices` une liste de `(x, y, z)` ; `faces` une liste de numéros de sommets `(a, b, c)` ou `(a, b, c, d)`, **dans le sens inverse des aiguilles d'une montre vus de l'extérieur**. Les quadrilatères sont coupés en triangles. **Renvoie :** un id.

```python
# a tetrahedron
v = [(0, 1, 0), (-1, -1, 1), (1, -1, 1), (0, -1, -1)]
f = [(0, 1, 2), (0, 2, 3), (0, 3, 1), (1, 3, 2)]
tetra = g3d_mesh(v, f)
g3d_color(tetra, 0xFF8800)
```

### `g3d_load_obj(path)`

Charge un fichier Wavefront .obj (lignes v et f).

**Comment l'appeler.** **Paramètre :** `path` d'un fichier Wavefront `.obj` du dossier de stockage (lignes `v`, `vt`, `f` ; faces à 3 sommets ou plus). **Renvoie :** un id. Jusqu'à 4000 faces.

```python
ship = g3d_load_obj("ship.obj")
g3d_scale(ship, 0.5)
```

### `g3d_move / g3d_rotate / g3d_scale (id, ...)`

Position, rotation en degrés autour de X, Y, Z, taille.

**Comment l'appeler.** `g3d_move(id, x, y, z)` position ; `g3d_rotate(id, rx, ry, rz)` rotation en **degrés** autour de X, puis Y, puis Z ; `g3d_scale(id, s)` ou `g3d_scale(id, sx, sy, sz)`. Ils fixent la valeur (ils n'ajoutent pas) : gardez vos propres variables d'angle.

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

Couleur, cacher, supprimer.

**Comment l'appeler.** `g3d_color(id, 0xRRVVBB)` fixe la couleur ; `g3d_show(id, False)` cache, `True` montre ; `g3d_remove(id)` supprime l'objet.

```python
g3d_color(cube, 0x3399FF)
g3d_show(cube, False)
g3d_remove(cube)
```

### `g3d_camera(x, y, z, tx=0, ty=0, tz=0) / g3d_fov(deg)`

Position de la caméra, point visé et champ de vision.

**Comment l'appeler.** `g3d_camera(x, y, z, tx, ty, tz)` : l'oeil est en `x, y, z` et regarde `tx, ty, tz` (l'origine par défaut). `g3d_fov(deg)` : champ de vision de 10 à 150 (60 par défaut ; plus petit = zoom). Gardez la caméra hors de vos objets.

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

Direction vers la lumière (ombrage à plat).

**Comment l'appeler.** La direction **vers** la lumière (par défaut en haut à gauche). Les faces tournées vers elle sont claires, les autres plus sombres.

```python
g3d_light(0, 1, 0)             # light from above
```

### `g3d_axes(length) / g3d_axes(False)`

Dessine les axes X (rouge), Y (vert), Z (bleu).

**Comment l'appeler.** `g3d_axes(length)` dessine les trois axes depuis l'origine à chaque `g3d_render` : **X rouge, Y vert, Z bleu**. `g3d_axes(False)` les cache.

```python
g3d_axes(2)                    # 2 units long
```

### `g3d_render(mode=1)`

Dessine la scène : 0 fil de fer, 1 plein, 2 plein + arêtes. Renvoie le nombre de triangles (max environ 3000).

**Comment l'appeler.** **Paramètre :** `mode` 0 = fil de fer, 1 = plein, 2 = plein avec arêtes noires. **Renvoie :** le nombre de triangles dessinés. Les faces sont triées de la plus loin à la plus proche. Effacez l'écran avant, appelez `gfx_repaint()` après.

```python
gfx_clear(0x101820)
n = g3d_render(2)
gfx_color(0xFFFFFF)
gfx_text(str(n) + " triangles", 4, 4)
gfx_repaint()
```

### `g3d_project(x, y, z)`

Position écran (sx, sy) d'un point 3D, ou None derrière la caméra.

**Comment l'appeler.** **Renvoie :** `(sx, sy)`, la position écran d'un point 3D, ou `None` s'il est derrière la caméra. Servez-vous-en pour écrire des étiquettes à côté des objets.

```python
p = g3d_project(0, 1, 0)
if p:
    gfx_text("top", p[0], p[1])
```

### `g3d_texture(id, image)`

Texture un objet avec un id d'image (gfx_load_image, gfx_new_image, icon_image). None l'enlève.

**Comment l'appeler.** **Paramètres :** `id` de l'objet ; `image` un id d'image de `gfx_load_image`, `gfx_new_image` ou `icon_image` (ou `None` pour retirer la texture). Les formes ont déjà des coordonnées de texture. Les petites textures (32 à 128 pixels) sont les plus rapides.

```python
brick = gfx_load_image("brick.png")
box = g3d_box(2, 1, 1)
g3d_texture(box, brick)
```

### `g3d_mesh(vertices, faces, uvs=None)`

Troisième argument : un (u, v) par sommet pour les textures.

**Comment l'appeler.** Troisième argument pour les textures : une liste avec un `(u, v)` par sommet, chacun de 0 à 1 (`v` descend).

```python
v = [(-1, -1, 0), (1, -1, 0), (1, 1, 0), (-1, 1, 0)]
f = [(0, 1, 2, 3)]
uv = [(0, 1), (1, 1), (1, 0), (0, 0)]
quad = g3d_mesh(v, f, uv)
g3d_texture(quad, gfx_load_image("sign.png"))
```

### `g3d_reset()`

Vide la scène et remet caméra et lumière.

**Comment l'appeler.** Supprime tous les objets et remet la caméra, le champ de vision et la lumière à leurs valeurs par défaut.

```python
g3d_reset()
level1 = g3d_cube(1)
```

### M3G

Modèles JSR-184 facultatifs. Demande la classe M3GBridge dans votre build (optional/m3g) et un téléphone avec M3G ; sinon `m3g_available()` vaut False. Intégré, sans import.

### `m3g_available() / m3g_load(path) / m3g_render(world)`

Modèles JSR-184 facultatifs (demande le pont M3G). Aussi m3g_animate, m3g_rotate, m3g_camera.

**Comment l'appeler.** `m3g_available()` vaut `True` quand le téléphone a M3G et que le pont est dans le build. `m3g_load(path)` charge un fichier `.m3g` (un nom du dossier de stockage, ou `/nom.m3g` dans le JAR) et renvoie un numéro de monde. Puis `m3g_animate(monde, ms)`, `m3g_rotate(monde, angle, x, y, z)`, `m3g_camera(monde, x, y, z)` et `m3g_render(monde)`.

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

Un mini-pygame pour porter des jeux de PC. `import pygame` ; il dessine sur le même canvas de jeu que `gfx_*`. Commencez par `pygame.init()` et `pygame.display.set_mode(...)`.

### `pygame.init / quit / display.set_mode / flip`

Démarrer, arrêter, ouvrir la fenêtre, afficher l'image.

**Comment l'appeler.** Commencez par `pygame.init()` et `screen = pygame.display.set_mode((240, 320))`. Dessinez sur `screen`, puis `pygame.display.flip()` affiche l'image. `pygame.quit()` termine.

```python
import pygame
pygame.init()
screen = pygame.display.set_mode((240, 320))
screen.fill((20, 30, 40))
pygame.display.flip()
```

### `pygame.Surface, Rect`

Surfaces hors écran et rectangles avec les attributs usuels.

**Comment l'appeler.** `pygame.Surface((l, h))` est une image hors écran (`fill`, `blit`, `get_width`...). `pygame.Rect(x, y, l, h)` a `x y w h left right top bottom center`, `colliderect(autre)`, `collidepoint(x, y)`, `move(dx, dy)`.

```python
import pygame
a = pygame.Rect(10, 10, 30, 30)
b = pygame.Rect(30, 30, 30, 30)
print(a.colliderect(b))          # True
```

### `pygame.draw.rect / circle / line / polygon / ellipse`

Dessin.

**Comment l'appeler.** `pygame.draw.rect(screen, couleur, rect, epaisseur=0)`, `circle(screen, couleur, centre, rayon)`, `line(screen, couleur, debut, fin)`, `polygon(screen, couleur, points)`, `ellipse(screen, couleur, rect)`. `epaisseur=0` remplit.

```python
pygame.draw.rect(screen, (255, 0, 0), pygame.Rect(10, 10, 50, 30))
pygame.draw.circle(screen, (255, 255, 0), (120, 100), 25)
pygame.display.flip()
```

### `pygame.font.SysFont / Font + render`

Texte.

**Comment l'appeler.** `font = pygame.font.SysFont(None, 20)` puis `img = font.render("texte", True, (255, 255, 255))` et `screen.blit(img, (x, y))`.

```python
font = pygame.font.SysFont(None, 20)
img = font.render("Score: 10", True, (255, 255, 255))
screen.blit(img, (4, 4))
pygame.display.flip()
```

### `pygame.image.load(path)`

Charge une image (stockage, chemin absolu ou JAR).

**Comment l'appeler.** **Renvoie :** une Surface à `blit`. Le fichier est lu dans le dossier de stockage (ou le JAR).

```python
ship = pygame.image.load("ship.png")
screen.blit(ship, (100, 250))
```

### `pygame.event.get, pygame.key.get_pressed, pygame.mouse.get_pos`

Événements, touches et tactile.

**Comment l'appeler.** `for event in pygame.event.get():` donne les événements (`event.type == pygame.QUIT`, `KEYDOWN` avec `event.key`) ; `pygame.key.get_pressed()` donne les touches tenues (`keys[pygame.K_LEFT]`) ; `pygame.mouse.get_pos()` la position du toucher.

```python
keys = pygame.key.get_pressed()
if keys[pygame.K_LEFT]:
    x -= 3
```

### `pygame.time.Clock().tick(fps)`

Cadence des images.

**Comment l'appeler.** Créez `clock = pygame.time.Clock()` une fois, puis appelez `clock.tick(30)` à chaque image pour garder environ 30 images par seconde.

```python
clock = pygame.time.Clock()
while True:
    # ... draw ...
    clock.tick(30)
```

### `pygame.sprite.Sprite / Group`

Sprites et collisions.

**Comment l'appeler.** Dérivez `pygame.sprite.Sprite`, donnez-lui `image` et `rect`, ajoutez les instances à un `pygame.sprite.Group()`, puis `group.update()` et `group.draw(screen)`.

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

Accès au web par la connexion du téléphone. Fonctions intégrées, sans import (le module `requests` est une enveloppe). Chaque appel peut demander la permission réseau au téléphone. Dans Settings, le proxy est Off, Auto ou Always : Auto essaie le site directement puis passe par le proxy DASH s'il est bloqué ou en https. Les pages sont limitées à 256 Ko.

### `http_get(url, headers=None)`

Télécharge une page en texte. Passe par le proxy DASH si le site bloque le téléphone ou utilise https.

**Comment l'appeler.** **Paramètres :** `url` ; `headers` un dict facultatif. **Renvoie :** la page sous forme de texte. Lève `IOError` quand le serveur répond 400 ou plus, ou si le réseau échoue. Le https et les sites bloqués passent par le proxy (Settings).

```python
try:
    page = http_get("https://example.com")
    print(len(page), "characters")
except IOError as e:
    print("failed:", e)
```

### `http_post(url, data, content_type=None, headers=None)`

Envoie du texte, un dict (formulaire) ou une liste d'octets en POST ; renvoie la réponse en texte.

**Comment l'appeler.** **Paramètres :** `url` ; `data` un texte, un dict (envoyé comme un formulaire web) ou une liste d'octets ; `content_type` (par exemple `application/json`). **Renvoie :** le texte de la réponse.

```python
answer = http_post("https://httpbin.org/post", {"name": "Ann", "score": 12})
print(answer[:80])
import json
http_post("https://httpbin.org/post", json.dumps({"a": 1}), "application/json")
```

### `http_request(method, url, data=None, headers=None, content_type=None)`

Toute requête ; renvoie (statut, texte, type).

**Comment l'appeler.** Pour un contrôle complet. **Renvoie :** un tuple `(status, text, content_type)` et ne lève **pas** d'erreur sur les erreurs HTTP, vous lisez donc le statut vous-même.

```python
status, text, kind = http_request("GET", "https://example.com/missing")
if status == 404:
    print("not found")
```

### `html_to_text(html)`

Texte lisible depuis une page HTML (liens gardés en [url]).

**Comment l'appeler.** **Paramètre :** une page HTML sous forme de texte. **Renvoie :** du texte lisible : scripts et styles supprimés, paragraphes et éléments de liste en lignes, liens gardés sous la forme `texte [url]`, entités comme `&amp;` décodées.

```python
print(html_to_text(http_get("https://example.com"))[:500])
```

### `url_encode(text_or_dict)`

Encodage URL / formulaire.

**Comment l'appeler.** Un texte devient sûr pour une URL (`a b` -> `a%20b`) ; un dict devient une chaîne de requête (`k=v&k2=v2`).

```python
url = "https://example.com/search?" + url_encode({"q": "py2me games", "page": 2})
print(url)
```

### `net_proxy("auto" / "always" / "off")`

Mode du proxy pour ce lancement (par défaut : Réglages).

**Comment l'appeler.** Change le mode du proxy pour ce lancement et renvoie le mode courant. `"auto"` (par défaut) : direct d'abord, proxy si bloqué ou https. `"always"` : toujours le proxy. `"off"` : jamais. Sans argument, il renvoie le mode.

```python
print(net_proxy())              # auto
net_proxy("always")
```

### `import requests`

requests.get / post avec .status_code, .text, .json() - le même code que sur PC.

**Comment l'appeler.** Les mêmes noms que le `requests` du PC : `requests.get(url, params=None, headers=None)`, `requests.post(url, data=None, json=None)`. La réponse a `.status_code`, `.ok`, `.text`, `.json()` et `.raise_for_status()`.

```python
import requests
r = requests.get("https://api.example.com/items", params={"limit": 3})
if r.ok:
    for item in r.json():
        print(item)
```

### Libraries

Sous-ensembles de bibliothèques intégrés, écrits en Python simple. On les importe comme n'importe quel module. On peut lire leur source dans Updates & libraries > Libraries > Built-in. Votre propre fichier du même nom (par exemple `queue.py` dans le dossier de stockage) a la priorité.

### `import re`

Expressions régulières : match, search, findall, sub, split, compile.

**Comment l'appeler.** `re.search(motif, texte)` trouve la première occurrence (un objet Match ou `None`) ; `re.findall` renvoie toutes les occurrences ; `re.sub(motif, remplacement, texte)` remplace ; `re.split` ; `re.compile(motif)` pour réutiliser. Gère les groupes, les groupes nommés `(?P<n>...)`, `|`, `* + ? {n,m}` (et paresseux `*?`), `\d \w \s \b`, `^ $`, lookahead, options `re.I re.M re.S`. Non géré : lookbehind.

```python
import re
m = re.search(r"(\d{4})-(\d\d)-(\d\d)", "due 2026-12-13")
if m:
    print(m.group(1), m.groups())          # 2026 ('2026', '12', '13')
print(re.findall(r"\w+@\w+\.com", "a@x.com, b@y.com"))
print(re.sub(r"\s+", " ", "too    many   spaces"))
```

### `import json`

Convertit des données Python en texte et inversement : dumps, loads, dump, load.

**Comment l'appeler.** `json.dumps(obj, indent=None)` renvoie du texte ; `json.loads(texte)` renvoie listes, dicts, nombres, chaînes, `True`, `False`, `None` ; `json.dump(obj, f)` et `json.load(f)` utilisent un fichier ouvert. Un texte invalide lève `json.JSONDecodeError` (une `ValueError`).

```python
import json
save = {"level": 3, "items": ["key", "map"], "alive": True}
file_write("save.json", json.dumps(save, indent=2))
back = json.loads(file_read("save.json"))
print(back["level"], back["items"])
```

### `import datetime`

Dates et heures : date, datetime, timedelta.

**Comment l'appeler.** `datetime.datetime.now()` donne l'horloge du téléphone (UTC ; réglez `datetime.utc_offset_hours = 1` pour l'heure locale). Créez des dates avec `date(a, m, j)` ; ajoutez `timedelta(days=, hours=, minutes=, seconds=)` ; soustrayez deux dates pour un timedelta ; `strftime('%Y-%m-%d %H:%M')`, `isoformat()`, `weekday()` (0 = lundi).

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

**Comment l'appeler.** `defaultdict(list)` crée les clés manquantes au premier usage ; `Counter(items)` compte, `.most_common(n)` ; `deque` est une file à double entrée (`appendleft`, `popleft`, `maxlen`) ; `namedtuple('P', 'x y')` fabrique de petites classes enregistrement.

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

Itérateurs paresseux et combinatoires.

**Comment l'appeler.** Paresseux (et infinis) : `count(debut, pas)`, `cycle(items)`, `repeat(x, n)`, `chain(a, b)`, `islice(it, stop)`, `accumulate`, `takewhile`, `dropwhile`, `starmap`, `compress`, `pairwise`, `tee`. Calculés d'un coup : `product`, `permutations`, `combinations`, `combinations_with_replacement`, `zip_longest`, `groupby`.

```python
import itertools as it
print(list(it.islice(it.count(10, 5), 4)))       # [10, 15, 20, 25]
print(list(it.permutations("abc", 2))[:3])
print(list(it.accumulate([1, 2, 3, 4])))          # [1, 3, 6, 10]
```

### `import functools`

reduce, partial, lru_cache, wraps, cmp_to_key.

**Comment l'appeler.** `reduce(f, items, depart)` replie une liste ; `partial(f, a)` fige des arguments ; `lru_cache` (en `@functools.lru_cache`) mémorise les résultats d'une fonction à arguments simples ; `cmp_to_key` transforme une ancienne fonction de comparaison en clé de tri.

```python
import functools
print(functools.reduce(lambda a, b: a * b, [1, 2, 3, 4]))     # 24

@functools.lru_cache()
def fib(n):
    return n if n < 2 else fib(n - 1) + fib(n - 2)
print(fib(80))
```

### `import string`

Constantes de lettres et chiffres, capwords.

**Comment l'appeler.** `string.ascii_letters`, `ascii_lowercase`, `ascii_uppercase`, `digits`, `hexdigits`, `punctuation`, `whitespace`, `printable`, et `capwords(texte)`.

```python
import string, random
code = "".join([random.choice(string.ascii_uppercase + string.digits) for i in range(6)])
print(code, string.capwords("hello big world"))
```

### `import copy`

copy et deepcopy.

**Comment l'appeler.** `copy.copy(x)` copie un niveau ; `copy.deepcopy(x)` copie listes, dicts, tuples et ensembles jusqu'au bout.

```python
import copy
a = [[1, 2], [3]]
b = copy.deepcopy(a)
b[0].append(99)
print(a, b)                                       # [[1, 2], [3]] [[1, 2, 99], [3]]
```

### `import typing / __future__ / abc`

Des noms pour que le code de PC s'importe sans erreur.

**Comment l'appeler.** `typing` fournit `List, Dict, Optional, Any, Callable...` (les annotations sont ignorées par PY2ME) ; `from __future__ import annotations, print_function, division` est accepté ; `abc` a `ABC` et `abstractmethod` (non imposés).

```python
from __future__ import annotations
from typing import List, Optional

def first(items: List[int]) -> Optional[int]:
    return items[0] if items else None
print(first([4, 5]), first([]))
```

### `import textwrap`

wrap, fill, dedent, indent, shorten.

**Comment l'appeler.** `wrap(texte, largeur)` renvoie des lignes ; `fill` renvoie un texte avec des retours à la ligne ; `shorten(texte, largeur)` coupe avec `[...]`. Pratique pour faire tenir du texte sur un petit écran.

```python
import textwrap
for line in textwrap.wrap("PY2ME runs Python on very small screens", 16):
    print(line)
```

### `import hashlib`

Empreintes md5, sha1, sha256.

**Comment l'appeler.** `hashlib.sha256(texte).hexdigest()` renvoie l'empreinte en texte hexadécimal ; `.digest()` une liste d'octets ; `.update(suite)` ajoute des données. Lent sur téléphone, correct pour de petites données (mots de passe, vérification de fichiers, signature de sauvegardes). Entrée : un texte (UTF-8) ou une liste d'octets.

```python
import hashlib
print(hashlib.md5("abc").hexdigest())            # 900150983cd24fb0d6963f7d28e17f72
h = hashlib.sha256()
h.update("level=3;")
h.update("score=900")
print(h.hexdigest()[:16])
```

### `import base64 / binascii`

Texte base64 et hexadécimal pour des listes d'octets.

**Comment l'appeler.** PY2ME n'a pas de type `bytes` : les octets sont des **listes d'entiers 0..255**. `base64.b64encode(data)` renvoie un texte ; `base64.b64decode(texte)` renvoie une liste ; `base64.bytes_to_str(liste)` décode du texte UTF-8. `binascii.hexlify(data)`, `unhexlify(texte)`, `crc32(data)`.

```python
import base64, binascii
t = base64.b64encode("Hello")
print(t)                                          # SGVsbG8=
print(base64.bytes_to_str(base64.b64decode(t)))   # Hello
print(binascii.hexlify("Hi"), binascii.crc32("Hi"))
```

### `import struct`

Empaqueter des nombres en octets et inversement.

**Comment l'appeler.** `struct.pack(fmt, ...)` renvoie une liste d'octets ; `struct.unpack(fmt, data)` un tuple ; `struct.calcsize(fmt)`. Caractères de format `b B h H i I l L q Q ? s x`, avec `<` petit-boutiste, `>` gros-boutiste. Servez-vous-en pour lire et écrire des formats binaires avec `file_read_bytes` / `file_write_bytes`.

```python
import struct
data = struct.pack("<hI", -2, 70000)
file_write_bytes("rec.bin", data)
print(struct.unpack("<hI", file_read_bytes("rec.bin")))   # (-2, 70000)
```

### `import heapq / bisect`

Files de priorité et recherche dans une liste triée.

**Comment l'appeler.** `heapq.heappush(h, x)`, `heappop(h)`, `heapify`, `nsmallest`, `nlargest` (un tas est une simple liste). `bisect.bisect_left / bisect_right(liste_triee, x)` trouvent une position ; `insort(liste_triee, x)` insère en gardant l'ordre.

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

Les opérateurs comme fonctions : itemgetter, attrgetter...

**Comment l'appeler.** `operator.add(a, b)`, `mul`, `eq`, `lt`..., `itemgetter(cle)` pour `sorted(key=...)`, `attrgetter('nom')`, `methodcaller('upper')`.

```python
import operator
rows = [("Cy", 7), ("Ann", 9), ("Bob", 3)]
print(sorted(rows, key=operator.itemgetter(1)))
```

### `import io`

StringIO et BytesIO : des fichiers en mémoire.

**Comment l'appeler.** `io.StringIO(texte)` se comporte comme un fichier texte ouvert (`read`, `readline`, `write`, `getvalue`, `seek`) ; pratique pour tester du code qui attend un fichier, ou construire du texte avec `csv`. `BytesIO` contient une liste d'octets.

```python
import io
f = io.StringIO("line1\nline2\n")
print(f.readline().strip(), f.readline().strip())
```

### `import csv`

Lire et écrire des tableaux séparés par des virgules.

**Comment l'appeler.** `csv.reader(lignes)` donne des lignes (listes) ; `csv.DictReader(lignes)` donne des dicts avec la première ligne comme noms ; `csv.writer(objet_fichier)` et `csv.DictWriter` écrivent avec les bons guillemets. Passez `file_read(nom).split('\n')` comme lignes, et un `io.StringIO` pour récupérer la sortie.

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

**Comment l'appeler.** `mean`, `median`, `median_low`, `median_high`, `mode`, `multimode`, `pstdev`, `pvariance`, `stdev`, `variance` sur une liste de nombres.

```python
import statistics as st
data = [2, 4, 4, 4, 5, 5, 7, 9]
print(st.mean(data), st.median(data), st.mode(data), st.pstdev(data))
```

### `import fractions`

Fractions exactes.

**Comment l'appeler.** `Fraction(1, 3)`, `Fraction('3/4')`, `Fraction('0.75')` ; addition, soustraction, produit, division, comparaison, `**`, `limit_denominator(n)`, `float(f)`. Numérateur et dénominateur peuvent être des entiers géants.

```python
from fractions import Fraction
x = Fraction(1, 3) + Fraction(1, 6)
print(x, float(x))                                # 1/2 0.5
```

### `import contextlib`

contextmanager, suppress, closing.

**Comment l'appeler.** `@contextlib.contextmanager` transforme un générateur à un seul `yield` en quelque chose qu'on utilise avec `with` ; `suppress(Erreur)` ignore une erreur ; `closing(obj)` appelle `obj.close()` à la fin.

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

SimpleNamespace, identifiants aléatoires.

**Comment l'appeler.** `types.SimpleNamespace(a=1)` fabrique un objet avec des attributs ; `uuid.uuid4()` un identifiant aléatoire ; `secrets.token_hex(8)`, `secrets.choice(seq)`. `secrets` et `uuid` sont aléatoires mais **pas sûrs cryptographiquement** sur un téléphone.

```python
import types, uuid, secrets
p = types.SimpleNamespace(x=1, y=2)
print(p.x + p.y, str(uuid.uuid4())[:8], secrets.token_hex(4))
```

### `import calendar`

Années bissextiles, longueur du mois, jour de la semaine, calendrier texte.

**Comment l'appeler.** `isleap(a)`, `monthrange(a, m)` -> `(jour de la semaine du 1er, nombre de jours)`, `weekday(a, m, j)` (0 = lundi), `monthcalendar(a, m)`, `month(a, m)` un calendrier imprimable.

```python
import calendar
print(calendar.month(2026, 12))
print(calendar.isleap(2028), calendar.monthrange(2026, 2))
```

### `import html / fnmatch / pprint`

Échapper du HTML, comparer des noms de fichiers, afficher des données imbriquées.

**Comment l'appeler.** `html.escape(texte)` / `html.unescape(texte)` ; `fnmatch.fnmatch(nom, '*.png')` et `fnmatch.filter(noms, motif)` ; `pprint.pprint(obj)` affiche de longues listes et dicts sur plusieurs lignes.

```python
import fnmatch, html
pics = fnmatch.filter(file_listdir(""), "*.png")
print(pics, html.escape("<b>Tom & Jerry</b>"))
```

### `import queue / threading`

Files, et « threads » séquentiels.

**Comment l'appeler.** `queue.Queue` (FIFO), `LifoQueue`, `PriorityQueue` avec `put`, `get`, `empty` ; `get()` sur une file vide lève `queue.Empty` (il n'y a pas d'attente). `threading.Thread(target=f).start()` exécute `f` **tout de suite, jusqu'au bout** (pas de vrais threads) ; `Lock`, `Event`, `Semaphore` existent pour que le code de PC tourne.

```python
import queue
q = queue.Queue()
q.put("job1")
q.put("job2")
while not q.empty():
    print(q.get())
```

### `import enum / logging`

Constantes nommées, journalisation simple.

**Comment l'appeler.** `enum.make('Color', 'RED GREEN BLUE')` construit une énumération (les membres ont `.name` et `.value` ; `Color.members()`, `Color.lookup(2)`). `logging.basicConfig(level=logging.INFO)` puis `logging.getLogger('jeu').info('texte %s', x)` ; `filename=` ajoute dans un fichier.

```python
import enum, logging
Color = enum.make("Color", "RED GREEN BLUE")
print(Color.GREEN.name, Color.GREEN.value)        # GREEN 2
logging.basicConfig(level=logging.INFO)
logging.getLogger("game").info("started with %s", Color.RED.name)
```

### PyS60

Sous-ensembles des modules Python pour S60. On les importe par leur nom. Ils dessinent sur l'écran de jeu de PY2ME et lisent les touches avec key_codes.

### `import e32, appuifw, graphics, key_codes, audio, sysinfo`

Sous-ensembles des modules PyS60 (voir la leçon PyS60).

**Comment l'appeler.** Importez-les comme des modules normaux (voir la leçon PyS60). `appuifw.Canvas` + `graphics.Image` donnent un canvas sur lequel dessiner ; `e32.Ao_lock().wait()` fait tourner la boucle d'événements ; `key_codes` contient les numéros de touches pour `canvas.bind`.

```python
import appuifw, e32
appuifw.note(u"Hello from PyS60 names", "info")
name = appuifw.query(u"Your name", "text")
print("Hello", name)
```

### `appuifw.note / query / popup_menu`

Dialogues sous forme de questions texte.

**Comment l'appeler.** `appuifw.note(texte, 'info')` affiche un message ; `appuifw.query(question, 'text' | 'number' | 'float' | 'query')` demande (`'query'` répond oui/non par True/False) ; `appuifw.popup_menu(liste)` et `selection_list(liste)` montrent une liste numérotée et renvoient l'indice choisi (ou `None`).

```python
import appuifw
n = appuifw.query(u"How many?", "number")
i = appuifw.popup_menu([u"Easy", u"Hard"], u"Level")
appuifw.note(u"You chose %d x level %s" % (n, i), "info")
```

### `appuifw.Canvas + graphics.Image`

Une surface de dessin avec des événements clavier.

**Comment l'appeler.** `img = graphics.Image.new((l, h))` ; dessinez avec `img.clear(couleur)`, `line`, `rectangle(cadre, outline=, fill=)`, `ellipse`, `polygon`, `point`, `text((x, y), u'texte', fill=)`, `blit(autre, target=(x, y))` ; affichez avec `canvas.blit(img)`. `canvas = appuifw.Canvas(redraw_callback=f)`, `canvas.bind(code_touche, callback)`, puis `appuifw.app.body = canvas` et `e32.Ao_lock().wait()` fait tourner la boucle. Couleurs : `0xRRVVBB` ou `(r, v, b)` ; le `y` du texte est la ligne de base.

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

Attendre et la boucle d'événements.

**Comment l'appeler.** `e32.ao_sleep(secondes, callback=None)` attend (puis appelle `callback`) ; `e32.ao_yield()` laisse du temps au système ; `lock = e32.Ao_lock()`, `lock.wait()` fait tourner la boucle d'événements (redessine le Canvas, lit les touches, montre un menu Listbox) jusqu'à l'appel de `lock.signal()`. PY2ME n'a qu'un fil : l'appel bloque.

```python
import e32
e32.ao_sleep(1.5)
print("1.5 seconds later")
```

### `key_codes`

Numéros de touches pour Canvas.bind.

**Comment l'appeler.** Constantes comme `EKeyLeftArrow`, `EKeyRightArrow`, `EKeyUpArrow`, `EKeyDownArrow`, `EKeySelect`, `EKeyLeftSoftkey`, `EKeyRightSoftkey`, `EKey0` à `EKey9`, `EKeyStar`, `EKeyHash`, et les scancodes `EScancodeLeftArrow...`, `EScancodeA` à `EScancodeZ`. Servez-vous-en avec `canvas.bind(code, fonction)` ou le `event['keycode']` d'un callback d'événements.

```python
import key_codes
print(key_codes.EKeySelect, key_codes.EScancodeLeftArrow)
```

### `audio.Sound / sysinfo`

Jouer un fichier son ; taille de l'écran.

**Comment l'appeler.** `s = audio.Sound.open(fichier)`, `s.play(times=1)`, `s.stop()`, `s.set_volume(0..100)`, `s.close()`. `sysinfo.display_pixels()` renvoie `(largeur, hauteur)` ; les autres fonctions de `sysinfo` renvoient des valeurs fixes sans danger (un téléphone Java ME ne les expose pas).

```python
import audio, sysinfo
s = audio.Sound.open("beep.wav")
s.set_volume(60)
s.play()
print(sysinfo.display_pixels())
```


---

# Python du débutant à l'expert

*Cours pour PY2ME - le Python de poche des téléphones J2ME*

DASH ANIMATION V2 - 2026-12-09

---

## Comment utiliser ce cours

Ce cours va du **premier `print`** jusqu'aux techniques d'**expert** : architecture d'un jeu, structures de données, sauvegarde, performance et tests. Il est écrit pour **PY2ME**, donc tous les exemples tournent sur un téléphone Java (MIDP 2.0 / CLDC 1.1).

- **Débutant** (chapitres 1 à 8) : variables, texte, conditions, boucles, listes, fonctions.
- **Intermédiaire** (9 à 13) : dictionnaires, compréhensions, erreurs, fichiers, modules.
- **Avancé** (14 à 19) : classes, héritage, méthodes spéciales, fermetures, décorateurs, récursion, itérateurs.
- **Expert** (20 à 25) : architecture de jeu, algorithmes, formats de sauvegarde, performance, tests et projet final.

### Méthode

1. Ouvrez PY2ME, choisissez **Editor** et appuyez sur **5** pour taper (ou collez) le code.
2. Appuyez sur **Run** (touche écran gauche ou `#`). La sortie s'affiche dans la console.
3. Modifiez l'exemple, relancez, observez. **On apprend en cassant le code.**
4. Faites l'**exercice** de chaque chapitre avant de lire la **solution**.

> Les blocs « Résultat » ont été produits en exécutant vraiment le code. Les commentaires dans le code sont en anglais, car le code est le même dans toutes les langues.

### Ce que PY2ME comprend (et ne comprend pas)

PY2ME exécute un grand sous-ensemble de Python 3. Pensez-y comme à un Python « de poche » :

| Oui | Non |
|---|---|
| `int` (toute taille), `float`, `str`, `list`, `tuple`, `dict`, `set` | OpenGL ES, `dataclasses`, `async`, `match` |
| `if`, `for`, `while`, `try`, `with`, `def`, `class`, `lambda`, `yield` | *expressions* génératrices paresseuses (construites d'un coup) |
| compréhensions, f-strings, décorateurs, fermetures | les parties de la bibliothèque standard qui ne sont pas dans les sous-ensembles intégrés |
| `math`, `random`, `time`, `os`, `sys`, `pygame` (mini), `re`, `json`, `datetime`, `collections`, `itertools`... | `@staticmethod`, `@classmethod`, `@property` |
| fichiers (`open`, `file_*`), son (`snd_*`), graphiques (`gfx_*`), 3D (`g3d_*`), web (`http_*`) | 3D texturée avec correction de perspective |

>! Un téléphone est **lent** et a **peu de mémoire** : gardez des programmes courts, évitez les énormes boucles et affichez peu de texte à la fois.

## Sommaire

**Niveau 1 - Débutant**

1. Chapitre 1 - Votre premier programme
2. Chapitre 2 - Variables et types
3. Chapitre 3 - Calculs et comparaisons
4. Chapitre 4 - Le texte
5. Chapitre 5 - Les conditions
6. Chapitre 6 - Les boucles
7. Chapitre 7 - Les listes
8. Chapitre 8 - Les fonctions

**Niveau 2 - Intermédiaire**

9. Chapitre 9 - Tuples, dictionnaires et ensembles
10. Chapitre 10 - Compréhensions et outils
11. Chapitre 11 - Erreurs et exceptions
12. Chapitre 12 - Fichiers
13. Chapitre 13 - Modules et paquets

**Niveau 3 - Avancé**

14. Chapitre 14 - Classes et objets
15. Chapitre 15 - Héritage et polymorphisme
16. Chapitre 16 - Méthodes spéciales
17. Chapitre 17 - Fermetures et décorateurs
18. Chapitre 18 - Récursion et algorithmes classiques
19. Chapitre 19 - Itérateurs maison

**Niveau 4 - Expert**

20. Chapitre 20 - Architecture d'un jeu
21. Chapitre 21 - Structures de données et algorithmes
22. Chapitre 22 - Sauvegarde et formats de fichiers
23. Chapitre 23 - Performance et mémoire
24. Chapitre 24 - Tests et débogage
25. Chapitre 25 - Projet final et feuille de route

**Niveau 5 - PY2ME en profondeur**

26. Chapitre 26 - Grands nombres et mathématiques
27. Chapitre 27 - Générateurs paresseux
28. Chapitre 28 - Jeux en 3D
29. Chapitre 29 - Utiliser les bibliothèques
30. Chapitre 30 - Le web : télécharger et envoyer des données
31. Chapitre 31 - Empaqueter, partager et publier


## Niveau 1 - Débutant

*Variables, texte, conditions, boucles, listes et fonctions.*


### Chapitre 1 - Votre premier programme

Un programme est une suite d'instructions que l'ordinateur exécute de haut en bas. La plus simple : afficher du texte avec `print()`.

```python
print("Hello, PY2ME!")
print("2 + 3 =", 2 + 3)
# a comment: Python ignores it
```

**Résultat :**

```text
Hello, PY2ME!
2 + 3 = 5
```


- `print(a, b)` affiche les valeurs séparées par une espace.
- Le texte va entre guillemets `"..."` ou `'...'`.
- Un `#` commence un **commentaire** : Python l'ignore. Écrivez-en pour vous rappeler pourquoi vous avez fait quelque chose.

**À retenir :** une instruction par ligne ; les erreurs affichent le numéro de ligne ; **Check syntax** (menu de l'éditeur) trouve les fautes de frappe avant de lancer.

**Exercice :** affichez votre prénom sur une ligne, puis le résultat de `6 * 7` sur la ligne suivante.


**Solution :**

```python
print("Ana")
print(6 * 7)
```

**Résultat :**

```text
Ana
42
```



### Chapitre 2 - Variables et types

Une **variable** est un nom qui retient une valeur. On la crée avec `=`, sans déclarer de type : Python devine.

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

**Résultat :**

```text
Ana 15 2.5 True
True True True
next year: 16
```


Les types de base sont `int` (entier), `float` (décimal), `str` (texte) et `bool` (`True` / `False`). Pour passer de l'un à l'autre : `int()`, `float()`, `str()`, `bool()`.

```python
n = int("42") + 8
s = str(n) + "!"
print(n, s)
print(float("3.5") * 2)
print(bool(0), bool(""), bool("hi"), bool(7))
```

**Résultat :**

```text
50 50!
7.0
False False True True
```


`input()` pose une question à l'utilisateur et renvoie **toujours du texte** : il faut convertir avec `int()` pour calculer. Dans PY2ME, `input()` ouvre la boîte de texte du téléphone.

```python
name = input("Name? ")
age = int(input("Age? "))
print(f"Hi {name}, next year you will be {age + 1}")
```

**Résultat :**

```text
Name? Ana
Age? 12
Hi Ana, next year you will be 13
```


**À retenir :** nommez clairement (`score`, pas `s`) ; `int("abc")` provoque une erreur (voir le chapitre 11).

**Exercice :** demandez un prix (entier) puis une quantité, et affichez le total.


**Solution :**

```python
price = int(input("Price? "))
qty = int(input("Quantity? "))
print("Total:", price * qty)
```

**Résultat :**

```text
Price? 4
Quantity? 3
Total: 12
```



### Chapitre 3 - Calculs et comparaisons

Python calcule avec `+ - * /`, plus trois opérateurs très utiles : `//` (division entière), `%` (reste) et `**` (puissance). Les comparaisons (`< <= > >= == !=`) donnent un booléen, qu'on combine avec `and`, `or`, `not`.

```python
print(7 + 2, 7 - 2, 7 * 2, 7 / 2, 7 // 2, 7 % 2, 2 ** 10)
print(-7 // 2, -7 % 2)
print(2 + 3 * 4, (2 + 3) * 4)
print(5 > 3, 5 == 5, 5 != 5, 3 <= 2)
print(True and False, True or False, not True)
print(1 < 2 < 3)
```

**Résultat :**

```text
9 5 14 3.5 3 1 1024
-4 1
14 20
True True False False
False True False
True
```


- `/` donne toujours un décimal ; `//` donne un entier (arrondi vers le bas, même pour les négatifs).
- `%` sert à tester la parité (`n % 2 == 0`) et à faire « tourner » un compteur.
- On peut chaîner : `1 < x < 10`.

**À retenir :** les parenthèses règlent l'ordre des calculs ; `=` affecte, `==` compare.

**Exercice :** écrivez `is_leap(year)` : une année est bissextile si elle est divisible par 4, sauf les siècles non divisibles par 400.


**Solution :**

```python
def is_leap(year):
    return year % 4 == 0 and (year % 100 != 0 or year % 400 == 0)

print(is_leap(1900), is_leap(2000), is_leap(2024))
```

**Résultat :**

```text
False True True
```



### Chapitre 4 - Le texte

Un texte (`str`) est une suite de caractères numérotés depuis 0. On peut le **découper** (`s[0:4]`), le mesurer (`len`), le chercher (`in`, `find`) et le transformer (`upper`, `replace`, `split`, `join`). Il ne se modifie pas : chaque méthode renvoie un **nouveau** texte.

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

**Résultat :**

```text
11 P s PY2M  rocks
PY2ME ROCKS py2me rocks PY2ME works
['PY2ME', 'rocks'] PY2ME-rocks
6 True True
Ana scored 9 points
3.14 |     9 |   x
Ana has 9 points
```


Pour insérer des valeurs dans un texte, utilisez les **f-strings** : `f"{nom} a {score} points"`. Après les deux-points, un format : `.2f` (2 décimales), `5d` (largeur 5), `>3` (aligné à droite).

**À retenir :** `s[-1]` est le dernier caractère ; `"-".join(liste)` assemble ; `s.split()` découpe sur les espaces.

**Exercice :** comptez les voyelles d'une phrase et affichez-la en majuscules.


**Solution :**

```python
sentence = "Python on a phone"
vowels = 0
for ch in sentence.lower():
    if ch in "aeiou":
        vowels += 1
print(vowels, sentence.upper())
```

**Résultat :**

```text
5 PYTHON ON A PHONE
```



### Chapitre 5 - Les conditions

Une **condition** exécute un bloc seulement si elle est vraie. Le bloc est **indenté** (décalé vers la droite, 4 espaces) ; l'indentation fait partie de la syntaxe.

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

**Résultat :**

```text
nice
A B C
adult True True
```


- `if` / `elif` / `else` : le premier cas vrai gagne.
- Les valeurs « vides » (`0`, `""`, `[]`, `None`) comptent comme faux.
- `a if cond else b` est une condition en une ligne.

**À retenir :** une fonction peut quitter dès qu'elle sait la réponse avec `return` : le code reste plat et lisible.

**Exercice :** `sign(n)` renvoie `"positive"`, `"negative"` ou `"zero"`.


**Solution :**

```python
def sign(n):
    if n > 0:
        return "positive"
    elif n < 0:
        return "negative"
    return "zero"

print(sign(5), sign(-2), sign(0))
```

**Résultat :**

```text
positive negative zero
```



### Chapitre 6 - Les boucles

Une **boucle** répète des instructions. `for` parcourt une suite (souvent `range`) ; `while` répète tant qu'une condition est vraie. `break` sort de la boucle, `continue` passe au tour suivant, et un `else` de boucle s'exécute si on n'a pas fait `break`.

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

**Résultat :**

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


- `range(5)` donne 0..4 ; `range(1, 6)` donne 1..5 ; `range(0, 10, 2)` donne 0, 2, 4, 6, 8.
- Dans une boucle `while`, **changez toujours** la condition, sinon elle ne s'arrête jamais (le bouton **Stop** vous sauve).

**À retenir :** `for` quand on sait quoi parcourir, `while` quand on attend un événement.

**Exercice :** FizzBuzz de 1 à 15 : « Fizz » pour les multiples de 3, « Buzz » pour 5, « FizzBuzz » pour les deux, sinon le nombre.


**Solution :**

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

**Résultat :**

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



### Chapitre 7 - Les listes

Une **liste** garde plusieurs valeurs dans l'ordre et se modifie : `append`, `insert`, `remove`, `pop`, `sort`, `reverse`. On y accède par indice (`nums[0]`, `nums[-1]`) et par tranche (`nums[1:3]`).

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

**Résultat :**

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


Une liste de listes fait une **grille** : `grid[ligne][colonne]`. Attention : `[[0] * 3] * 2` répète la *même* ligne ; utilisez une compréhension comme dans l'exemple.

**À retenir :** `for i, x in enumerate(liste)` donne l'indice et la valeur ; `sorted(liste)` renvoie une copie triée sans toucher l'originale.

**Exercice :** supprimez les doublons d'une liste en gardant l'ordre.


**Solution :**

```python
items = [3, 1, 3, 2, 1, 5]
unique = []
for x in items:
    if x not in unique:
        unique.append(x)
print(unique)
```

**Résultat :**

```text
[3, 1, 2, 5]
```



### Chapitre 8 - Les fonctions

Une **fonction** regroupe des instructions sous un nom : on l'écrit une fois, on l'appelle partout. Elle reçoit des **paramètres** (avec des valeurs par défaut possibles) et rend un résultat avec `return` (sans `return`, elle rend `None`).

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

**Résultat :**

```text
12 5 12
2 9 15
level = 3
name = Ana
```


- `*args` ramasse un nombre variable de valeurs dans un tuple ; `**kwargs` ramasse les paramètres nommés dans un dictionnaire.
- On peut renvoyer plusieurs valeurs : c'est un tuple qu'on « déballe » (`lo, hi, total = ...`).
- Une variable créée dans la fonction n'existe que dedans (**portée locale**).

>! N'utilisez jamais une liste ou un dictionnaire comme valeur par défaut (`def f(x=[])`) : elle serait partagée entre tous les appels.

**À retenir :** une fonction fait **une** chose et porte un nom qui la décrit.

**Exercice :** `average(*nums)` renvoie la moyenne entière des nombres reçus.


**Solution :**

```python
def average(*nums):
    return sum(nums) // len(nums)

print(average(4, 8, 9), average(10))
```

**Résultat :**

```text
7 10
```



## Niveau 2 - Intermédiaire

*Dictionnaires, compréhensions, erreurs, fichiers et modules.*


### Chapitre 9 - Tuples, dictionnaires et ensembles

- **Tuple** `(3, 4)` : comme une liste mais **non modifiable**. Parfait pour un point ou un couple.
- **Dictionnaire** `{"Ann": 31}` : des paires clé → valeur, rapide à chercher. `d.get(clé, défaut)` évite l'erreur si la clé manque.
- **Ensemble** `{1, 2, 3}` : des valeurs **uniques** ; `union`, `intersection`, `difference`.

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

**Résultat :**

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


>! L'ordre d'affichage d'un dictionnaire ou d'un ensemble n'est pas garanti sur tous les appareils. Parcourez-les avec `sorted(...)` quand l'ordre compte.

**À retenir :** le motif « compter avec un dictionnaire » (`counts[w] = counts.get(w, 0) + 1`) sert tout le temps.

**Exercice :** comptez les lettres de `"banana"` et affichez-les dans l'ordre alphabétique.


**Solution :**

```python
word = "banana"
counts = {}
for ch in word:
    counts[ch] = counts.get(ch, 0) + 1
for ch in sorted(counts):
    print(ch, counts[ch])
```

**Résultat :**

```text
a 3
b 1
n 2
```



### Chapitre 10 - Compréhensions et outils

Une **compréhension** construit une liste, un dictionnaire ou un ensemble en une ligne : `[x * x for x in range(6) if ...]`. Avec elle, `zip`, `sorted(key=...)`, `map`, `filter`, `any` et `all`, vous manipulez des données sans boucle explicite.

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

**Résultat :**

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


- `zip(a, b)` parcourt deux listes en parallèle.
- `sorted(mots, key=len)` trie selon un critère ; `reverse=True` inverse.
- `lambda v: v * 2` est une petite fonction sans nom.

**À retenir :** si la compréhension devient illisible, utilisez une vraie boucle : la clarté d'abord.

**Exercice :** en une compréhension, la liste des carrés des nombres **impairs** inférieurs à 10.


**Solution :**

```python
print([x * x for x in range(10) if x % 2 == 1])
```

**Résultat :**

```text
[1, 9, 25, 49, 81]
```



### Chapitre 11 - Erreurs et exceptions

Quand quelque chose tourne mal, Python **lève une exception**. Sans protection, le programme s'arrête avec le type d'erreur et le numéro de ligne. Avec `try` / `except`, vous décidez quoi faire.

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

**Résultat :**

```text
12 None
division by zero
always runs
7
caught: negative: -4
no such index
```


- `except ValueError:` n'attrape qu'un type d'erreur : soyez précis.
- `finally` s'exécute toujours (fermer, nettoyer).
- `raise` lève vos propres erreurs ; une classe qui hérite de `Exception` crée un nouveau type.
- `assert condition, "message"` vérifie une hypothèse pendant le développement.

**À retenir :** ne mettez pas `try` autour de tout ; protégez seulement ce qui peut échouer pour une raison extérieure (saisie, fichier, carte absente).

**Exercice :** `to_int(text, default=0)` convertit en entier ou renvoie la valeur par défaut ; additionnez `["3", "x", "5"]`.


**Solution :**

```python
def to_int(text, default=0):
    try:
        return int(text)
    except ValueError:
        return default

print(sum([to_int(t) for t in ["3", "x", "5"]]))
```

**Résultat :**

```text
8
```



### Chapitre 12 - Fichiers

Avec `open()` vous lisez et écrivez des fichiers. Le mot-clé `with` ferme le fichier tout seul, même en cas d'erreur. Les noms relatifs vivent dans le **dossier de stockage** choisi dans le menu *Storage folder* ; un nom absolu (`e:/music/a.mid`) atteint toute la carte SD.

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

**Résultat :**

```text
Cy 15
```


PY2ME propose aussi des fonctions plus directes, et sait créer des dossiers :

```python
print(fs_root())                       # the storage folder
file_write("notes.txt", "first line")
file_append("notes.txt", "second line")
print(file_read("notes.txt"))
print(file_exists("notes.txt"), file_size("notes.txt"))
file_mkdir("saves")
print(file_listdir(""))                # names; folders end with /
```


- Modes : `"r"` lire, `"w"` écrire (efface), `"a"` ajouter, `"rb"`/`"wb"` binaire (liste d'entiers 0..255).
- Un fichier introuvable lève `IOError` : attrapez-le (chapitre 11).

**À retenir :** décidez d'un format simple (`nom points` par ligne) ; lire = `for line in f`.

**Exercice :** écrivez les nombres de 1 à 5 dans un fichier (un par ligne), relisez-les et affichez leur somme.


**Solution :**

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

**Résultat :**

```text
15
```



### Chapitre 13 - Modules et paquets

Un **module** est un fichier de code qu'on réutilise avec `import`. Python en fournit (`math`, `random`, `time`) et vous écrivez les vôtres : un fichier `tools.py` dans le dossier de stockage devient `import tools`.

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

**Résultat :**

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


- `import x` puis `x.fonction()` ; ou `from x import fonction`.
- Cherchés dans : le dossier de stockage, `modules/`, `lib/` et `sys.path`.
- Un dossier avec `__init__.py` est un **paquet** (`import shapes.area`, ou `from . import area` à l'intérieur).

**À retenir :** découpez un gros programme en modules de 100 lignes, chacun avec une responsabilité.

**Exercice :** avec `math`, calculez l'hypoténuse d'un triangle de côtés 3 et 4.


**Solution :**

```python
import math
a = 3
b = 4
print(int(math.sqrt(a * a + b * b)))
```

**Résultat :**

```text
5
```



## Niveau 3 - Avancé

*Classes, héritage, méthodes spéciales, fermetures, récursion et itérateurs.*


### Chapitre 14 - Classes et objets

Une **classe** décrit un type d'objet : ses données (attributs) et ses actions (méthodes). Un **objet** en est un exemplaire. `__init__` initialise ; `self` désigne l'objet courant ; `__str__` dit comment l'afficher.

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

**Résultat :**

```text
Ana (70 hp) True
Ana (0 hp) False
```


**À retenir :** regroupez ce qui va ensemble. Un joueur, un ennemi, un menu : chacun a ses données *et* ses comportements.

**Exercice :** une classe `Counter` avec `add(k=1)`, `reset()` et `value()`.


**Solution :**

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

**Résultat :**

```text
6
0
```



### Chapitre 15 - Héritage et polymorphisme

L'**héritage** crée une classe à partir d'une autre : elle garde tout et peut **redéfinir** des méthodes. `super()` appelle la version du parent. Le **polymorphisme** : on appelle la même méthode (`area()`) sur des objets différents, chacun répond à sa façon.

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

**Résultat :**

```text
blob: area 0
rect: area 10
square: area 16
True False
```


- `isinstance(objet, Classe)` teste l'appartenance (héritage compris).
- Héritez quand « B **est un** A » (un carré est un rectangle) ; sinon, mettez un A **dans** B.

**À retenir :** une hiérarchie de 2 ou 3 niveaux suffit presque toujours.

**Exercice :** `Animal`, `Dog` et `Cat` : chacun répond à `speak()`.


**Solution :**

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

**Résultat :**

```text
Rex Woof
Tom Meow
Thing ...
```



### Chapitre 16 - Méthodes spéciales

Les **méthodes spéciales** (entourées de doubles soulignés) laissent vos objets se comporter comme des types natifs : `__add__` pour `+`, `__eq__` pour `==`, `__lt__` pour `<`, `__len__` pour `len()`, `__getitem__` pour `obj[i]`, `__contains__` pour `in`, `__call__` pour `obj(...)`, `__str__` pour `print`.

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

**Résultat :**

```text
(4, 6) True True 2 4
15
```


**À retenir :** n'ajoutez ces méthodes que si elles rendent le code plus naturel (un vecteur qu'on additionne, une somme d'argent).

**Exercice :** `Money(cents)` avec `+`, `==` et un affichage `4.49`.


**Solution :**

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

**Résultat :**

```text
4.49 True
```



### Chapitre 17 - Fermetures et décorateurs

Une fonction peut en **créer** une autre et lui faire retenir des variables : c'est une **fermeture** (`nonlocal` permet de les modifier). Un **décorateur** est une fonction qui enveloppe une autre : `@shout` placé au-dessus de `def` remplace la fonction par sa version enveloppée.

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

**Résultat :**

```text
1 2 3 1
HELLO ANA!
2 [2, 2]
```


- Les décorateurs servent à journaliser, mesurer le temps, vérifier des arguments.
- `*args` dans l'enveloppe laisse passer n'importe quels paramètres.

**À retenir :** une fermeture est souvent plus légère qu'une classe pour garder un petit état.

**Exercice :** un décorateur `twice` qui appelle la fonction deux fois.


**Solution :**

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

**Résultat :**

```text
hello Ana
hello Ana
```



### Chapitre 18 - Récursion et algorithmes classiques

Une fonction **récursive** s'appelle elle-même sur un problème plus petit, avec un **cas de base** qui arrête. Sur PY2ME, la profondeur maximale est de **100 appels** : pour de grandes valeurs, préférez une boucle. Les entiers font **64 bits** : `factorial(21)` dépasse la limite et lève `OverflowError` sur le téléphone.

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

**Résultat :**

```text
3628800 2432902008176640000
102334155
5 -1
125250
```


- **Mémoïsation** : garder les résultats déjà calculés dans un dictionnaire (`fib(40)` devient instantané).
- **Recherche dichotomique** : sur une liste triée, on divise l'intervalle par deux à chaque pas.

**À retenir :** récursion pour les structures en arbre ; boucle pour compter jusqu'à 1000.

**Exercice :** `reverse(text)` récursif et `power(base, exp)`.


**Solution :**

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

**Résultat :**

```text
nohtyp 1024
```



### Chapitre 19 - Itérateurs maison

Vous rencontrerez `yield` au Chapitre 27, la façon courte d'écrire un itérateur. Voici la façon longue, qui montre ce qui se passe vraiment : vous écrivez un **itérateur** à la main : une classe avec `__iter__` (qui renvoie `self`) et `__next__` (qui renvoie la valeur suivante, ou lève `StopIteration` à la fin). Elle fonctionne dans `for`, `list()`, `sum()`...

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

**Résultat :**

```text
3
2
1
10 [3, 2, 1]
[0, 2, 4, 6, 8, 10]
```


**À retenir :** un itérateur calcule les valeurs une par une : utile pour parcourir des données sans tout stocker.

**Exercice :** `Steps(start, stop, step)` : un `range` écrit par vous.


**Solution :**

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

**Résultat :**

```text
[0, 5, 10, 15]
```



## Niveau 4 - Expert

*Architecture de jeu, algorithmes, sauvegarde, performance, tests et projet final.*


### Chapitre 20 - Architecture d'un jeu

Un jeu est une **boucle** qui, à chaque image : (1) lit les touches, (2) met à jour l'état du monde, (3) dessine, (4) appelle `gfx_repaint()`. La règle d'or de l'expert : **séparer la logique du dessin**. La logique (`World`) ne connaît ni l'écran ni les touches : on peut la tester n'importe où, même sans téléphone.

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

**Résultat :**

```text
score 7 over True blocks 4
```


Le même résultat à chaque lancement : ce petit générateur de nombres pseudo-aléatoires est **déterministe**, donc reproductible (précieux pour déboguer). Voici maintenant le jeu complet qui utilise cette logique (collez les classes `Rng` et `World` en haut du même fichier, avant ce code) : un état (`"play"` / `"over"`), les touches, le dessin et le meilleur score sauvegardé.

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


- **Machine à états** : une variable `state` et un `if` par état évitent les `if` imbriqués.
- Dessinez en cellules (`CELL = W // 8`) pour que le jeu s'adapte à tous les écrans.
- Chargez images et sons **avant** la boucle.

**À retenir :** « état + mise à jour + dessin » est le squelette de presque tous les jeux.

**Exercice :** un feu tricolore (vert 4, jaune 1, rouge 3 tours) simulé sur 10 tours.


**Solution :**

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

**Résultat :**

```text
ggggyrrrgg
```



### Chapitre 21 - Structures de données et algorithmes

Le bon outil rend un problème simple. Une **pile** (`append` / `pop`) vérifie des parenthèses ; une **file** avec un indice de tête parcourt un labyrinthe en **largeur** (BFS) et trouve le chemin le plus court. Astuce de téléphone : encodez une case `(x, y)` en **un seul nombre** `y * largeur + x` : plus rapide, et utilisable comme clé de dictionnaire.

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

**Résultat :**

```text
15
balanced
```


- `list.pop(0)` est lent sur une longue liste : gardez un indice `head`.
- Un dictionnaire `dist` joue deux rôles : « déjà vu » et « distance ».
- Même schéma pour une IA qui poursuit le joueur ou un jeu de cases.

**À retenir :** choisissez la structure avant d'écrire la boucle.

**Exercice :** `is_palindrome` en ignorant les espaces et les majuscules.


**Solution :**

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

**Résultat :**

```text
True False
```



### Chapitre 22 - Sauvegarde et formats de fichiers

Sauvegarder, c'est choisir un **format**. Règles de l'expert : du texte simple (lisible, réparable à la main), une **ligne de version** (`v1`) pour pouvoir évoluer, et une **validation** à la lecture : un fichier abîmé ne doit jamais faire planter le jeu.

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

**Résultat :**

```text
v1
gold=120
level=3
name=Ana

4 Ana 120
refused: unknown save version
```


- `partition("=")` coupe en trois parties sans risque d'erreur.
- Lisez dans un `try` : fichier absent ou corrompu → valeurs par défaut.
- Pour détecter une corruption, ajoutez une petite somme de contrôle.

**À retenir :** écrivez le format **avant** le code qui le lit.

**Exercice :** ajoutez une ligne `check=` (somme des codes des caractères modulo 256) et vérifiez-la à la lecture.


**Solution :**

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

**Résultat :**

```text
True
False
```



### Chapitre 23 - Performance et mémoire

Sur un téléphone chaque opération compte. Quatre habitudes suffisent presque toujours :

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

**Résultat :**

```text
0,1,2,3,4
144 65025
499500
(12, 34)
```


1. **Assemblez avec `join`**, pas avec `+=` dans une boucle : moins de copies.
2. **Précalculez** les tables (carrés, sinus approchés) au lieu de recalculer à chaque image.
3. **Sortez de la boucle** tout ce qui ne change pas (taille, constantes, fonctions utilisées).
4. **Préférez les entiers** aux décimaux : « virgule fixe » (prix en centimes).

Pour savoir où l'on perd du temps, **mesurez** :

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


**À retenir :** mesurez avant d'optimiser. Appelez `gfx_repaint()` une fois par image, chargez les ressources au début, et affichez le moins possible dans la console.

**Exercice :** calculez la moyenne entière de `[1250, 975, 1100]` (en centimes) et affichez-la en euros ; assemblez trois étiquettes avec `join`.


**Solution :**

```python
prices = [1250, 975, 1100]
average = sum(prices) // len(prices)
print(str(average // 100) + "." + str(average % 100).zfill(2))
labels = ["item" + str(i) for i in range(3)]
print("|".join(labels))
```

**Résultat :**

```text
11.08
item0|item1|item2
```



### Chapitre 24 - Tests et débogage

Un programme qui grandit casse facilement. Des **tests** (de petites fonctions avec `assert`) vous préviennent tout de suite. Un mini-lanceur maison suffit ; un décorateur enregistre les tests.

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

**Résultat :**

```text
FAIL broken expected 3
2 passed, 1 failed
```


**Déboguer sur un téléphone :**

- `print()` de variables clés, et `repr(x)` pour voir les guillemets cachés.
- Lire l'erreur : *type*, *message* et surtout **numéro de ligne**.
- Réduire : copiez les 10 lignes en cause dans un nouveau script.
- Écrire un journal dans un fichier (`open("log.txt", "a")`) quand la console ne suffit pas.

**À retenir :** un bug trouvé = un test ajouté, pour qu'il ne revienne pas.

**Exercice :** testez `is_leap` avec trois cas et affichez le bilan.


**Solution :**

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

**Résultat :**

```text
3 ok, 0 failed
```



### Chapitre 25 - Projet final et feuille de route

Voici un petit **module de meilleurs scores** : il réunit classes, fichiers, erreurs, tri et tests, dans le style que vous utiliserez dans vos vrais projets. Enregistrez-le comme `scores.py` pour l'importer dans tous vos jeux.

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

**Résultat :**

```text
30 3
Dee
```


**Plan de projet (à vous de jouer) :**

1. Choisissez un jeu simple (Dodge, Snake, Memory, Pong).
2. Écrivez la **logique** dans une classe, sans dessin, et testez-la (chapitre 24).
3. Ajoutez le **dessin** avec `gfx_*` ou `pygame` (chapitre 20) et une machine à états : menu, jeu, fin.
4. Sauvegardez les scores avec le module ci-dessus (chapitre 22).
5. Ajoutez du **son** (`snd_load`, `snd_play`) et optimisez (chapitre 23).

**Votre feuille de route d'expert :**

- Écrire du code que d'autres (et vous dans 6 mois) comprennent : noms clairs, fonctions courtes.
- Séparer logique, affichage et données.
- Tester, mesurer, puis optimiser.
- Lire le code des autres : les exemples intégrés à PY2ME (*Menu > Examples*) sont un bon début.

#### Aide-mémoire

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

## Niveau 5 - PY2ME en profondeur

Les six chapitres de ce niveau utilisent ce que PY2ME ajoute au Python simple : des nombres de toute taille, les générateurs paresseux, la 3D, les sous-ensembles de bibliothèques, l'accès au web et l'empaquetage. Les chapitres 26, 27, 29 et une partie du 30 montrent de vraies sorties ; les chapitres 28, 30 et 31 décrivent ce que vous verrez sur le téléphone.

### Chapitre 26 - Grands nombres et mathématiques

Dans la plupart des langages, un entier s'arrête vers neuf milliards de milliards (64 bits). Dans PY2ME, comme en Python, un `int` peut être **aussi grand que nécessaire**. Les petits nombres restent rapides ; quand un résultat ne tient plus sur 64 bits, PY2ME passe tout seul à un **entier géant**. Vous n'avez rien à demander.

### Puissances et factorielles

```python
print(2 ** 64)
print(2 ** 200)
f = 1
for i in range(1, 31):
    f = f * i
print(f)           # 30 factorial
print(len(str(f)), "digits")
```

**Sortie :**

```text
18446744073709551616
1606938044258990275541962092341162602522202993782792835301376
265252859812191058636308480000000
33 digits
```

`2 ** 64` dépasse déjà 64 bits (un nombre signé sur 64 bits s'arrête un bit plus tôt), et cela marche. La boucle multiplie 1 x 2 x 3 ... x 30.

### Lire et écrire de grands nombres

```python
n = int("123456789012345678901234567890")
print(n + 1)
print(n // 1000, n % 1000)
print(hex(2 ** 70), bin(5), (2 ** 100).bit_length())
print(f"{2 ** 80:,}")
```

**Sortie :**

```text
123456789012345678901234567891
123456789012345678901234567 890
0x400000000000000000 0b101 101
1,208,925,819,614,629,174,706,176
```

`int(texte)` accepte autant de chiffres que vous voulez. `//` et `%` marchent comme d'habitude, `hex` et `bin` donnent le nombre dans une autre base, `bit_length()` compte les bits, et le format `:,` met des virgules entre les groupes de trois chiffres.

### Puissance modulaire : la cryptographie en une ligne

```python
print(pow(2, 10, 1000))                 # 2**10 mod 1000
print(pow(7, 12345, 10 ** 9 + 7))        # fast even for a huge exponent
p = 10 ** 9 + 7
print(pow(3, p - 1, p))                   # Fermat: 1 when p is prime
```

**Sortie :**

```text
24
709293446
1
```

`pow(a, b, m)` calcule `a ** b % m` **sans** construire l'énorme `a ** b`. C'est le coeur de beaucoup d'algorithmes de sécurité et de casse-têtes avec de très grands nombres.

### Les aides de `math`

```python
import math
print(math.factorial(20), math.gcd(84, 36), math.lcm(4, 6))
print(math.comb(52, 5), math.perm(5, 2))
print(math.isqrt(10 ** 40))
print(math.prod([1, 2, 3, 4, 5]))
```

**Sortie :**

```text
2432902008176640000 12 12
2598960 20
100000000000000000000
120
```

`comb(n, k)` compte les façons d'en choisir `k` parmi `n` (52 cartes, 5 dans une main : 2 598 960 mains). `isqrt` est la racine carrée entière exacte : même pour 10 puissance 40.

### Limites à retenir

Un téléphone est lent. Multiplier des nombres de quelques milliers de chiffres va bien ; des nombres de dizaines de milliers de chiffres prennent des secondes, et les diviser est l'opération la plus lente. Un résultat de plus d'environ **100 000 chiffres** est refusé avec `OverflowError`, et `math.factorial` s'arrête à 5000.

**À retenir :** les entiers ne débordent jamais ; utilisez `pow(a, b, m)` pour les puissances modulaires ; les nombres énormes sont lents, testez-les d'abord avec de petites valeurs.

**Exercice :** Combien de chiffres a `2 ** 1000` ? Quelle est la somme de ces chiffres ?

**Solution :**

```python
n = 2 ** 1000
text = str(n)
print(len(text))
print(sum([int(c) for c in text]))
```

**Sortie :**

```text
302
1366
```

### Chapitre 27 - Générateurs paresseux

Au Chapitre 19 vous avez écrit un itérateur à la main. Un **générateur** fait le même travail avec bien moins de code : écrivez une fonction avec `yield`. L'appeler renvoie un objet qui produit une valeur à chaque demande. Rien ne s'exécute avant la demande, c'est pourquoi un générateur peut être **infini**.

### Le premier générateur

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

**Sortie :**

```text
3
2
1
[4, 3, 2, 1]
2 1
finished
```

Chaque `yield` donne une valeur à l'appelant et **met la fonction en pause** ; la demande suivante reprend juste après le `yield`. Quand la fonction se termine, le générateur est fini (`next(g, defaut)` renvoie alors la valeur par défaut).

### Suites infinies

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

**Sortie :**

```text
[0, 1, 1, 2, 3, 5, 8, 13, 21, 34, 55, 89]
1548008755920
```

`while True` bloquerait une fonction normale, mais ici ce n'est pas un problème : le générateur ne va pas plus loin que ce que vous demandez. `itertools.islice(g, 12)` prend les douze premières valeurs, et la boucle `for` s'arrête avec `break` quand elle a ce qu'elle veut.

### Chaînes de traitement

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

**Sortie :**

```text
[1, 9, 25, 49, 81, 121]
```

Chaque générateur lit dans le précédent, une valeur à la fois, donc **aucune liste n'est jamais construite**. C'est ainsi qu'on traite un énorme fichier ou un flux infini avec très peu de mémoire.

### `send()`, `close()` et `yield from`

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

**Sortie :**

```text
5 15 16
[1, 2, 'a', 'b']
```

`g.send(v)` relance le générateur et fait que l'expression `yield` rend `v`. `g.close()` le termine. `yield from x` passe la main à un autre itérable et transmet ses valeurs.

### Bon à savoir sur un téléphone

Chaque générateur non terminé utilise un fil à lui, et PY2ME en autorise **48 non terminés** en même temps. Un usage normal n'en approche jamais ; si vous créez des milliers de générateurs et les abandonnez à moitié, appelez `close()` ou terminez-les. Une *expression génératrice* `(x for x in ...)` est encore construite d'un coup : pour une suite infinie, écrivez une fonction avec `yield`.

**À retenir :** `yield` rend une fonction paresseuse ; les générateurs peuvent être infinis ; enchaînez-les pour traiter des données sans listes.

**Exercice :** Écrivez un générateur `primes()` qui donne 2, 3, 5, 7, 11... sans fin, et affichez les dix premiers.

**Solution :**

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

**Sortie :**

```text
[2, 3, 5, 7, 11, 13, 17, 19, 23, 29]
```

### Chapitre 28 - Jeux en 3D

PY2ME a son propre moteur 3D : il dessine des triangles avec le graphisme 2D normal, donc il marche sur tout téléphone qui fait tourner PY2ME, sans puce 3D. Ce chapitre construit une petite scène pas à pas. Le code tourne **sur le téléphone** (il lui faut l'écran de jeu), donc le chapitre décrit ce que vous verrez au lieu d'une sortie texte.

### Où est quoi ? Les axes

Le monde a trois axes : **X** vers la droite, **Y** vers le haut, **Z** vers vous. Un point est `(x, y, z)`. La caméra est un autre point qui regarde un point cible. Affichez les axes pour les voir : X est rouge, Y vert, Z bleu.

```python
cube = g3d_cube(1.5)
g3d_color(cube, 0x3399FF)
g3d_camera(0, 1.5, 5)      # the eye: a bit up, 5 units toward us
g3d_axes(1)
gfx_clear(0x101820)
g3d_render(2)
gfx_repaint()
```

Sur le téléphone : un cube bleu vu d'un peu au-dessus, avec une ligne rouge vers la droite, une ligne verte vers le haut et une ligne bleue qui vient vers vous.

### Le faire bouger

Un jeu est une boucle. À chaque tour : changer quelque chose, effacer l'écran, dessiner, afficher. Les rotations sont des **angles en degrés** que vous gardez dans votre propre variable.

```python
angle = 0
while True:
    angle = angle + 3
    g3d_rotate(cube, angle * 0.5, angle, 0)
    gfx_clear(0x101820)
    g3d_render(2)
    gfx_repaint()
```

Sur le téléphone : le cube tourne autour de deux axes à la fois.

### Un petit monde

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

Sur le téléphone : un sol vert, une boule jaune au-dessus et un mur gris derrière. `g3d_light` règle d'où vient la lumière (c'est la direction **vers** la lumière).

### Textures

Donnez une image à un objet avec `g3d_texture(objet, image)`. Vous pouvez dessiner l'image vous-même dans une image hors écran : ici un échiquier.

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

Sur le téléphone : le cube est couvert d'un échiquier bleu et blanc. Les petites images (32 à 128 pixels) sont les plus rapides.

### Piloter avec les touches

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

Sur le téléphone : GAUCHE et DROITE tournent la caméra, HAUT avance : vous marchez dans la scène.

### Limites

Prévoyez environ **3000 triangles par image** : une sphère à 8 segments en a 128, un cube 12. Les faces sont dessinées de la plus loin à la plus proche, donc deux grandes formes qui se traversent peuvent montrer de petites erreurs. Les textures sont dessinées sans correction de perspective, donc une grande face très proche de la caméra peut sembler légèrement courbée. Gardez la caméra hors de vos objets. Pour de vrais modèles `.m3g`, le pont M3G facultatif (voir le manuel, Leçon 16) marche sur les téléphones qui ont JSR-184.

**À retenir :** créez les objets une fois, puis bouclez : changer, effacer, `g3d_render`, `gfx_repaint` ; X à droite, Y en haut, Z vers vous ; angles en degrés.

**Exercice :** faites tourner trois cubes de couleurs différentes à des vitesses différentes autour d'une sphère au milieu, avec les axes affichés.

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

Solution (sur le téléphone) : trois cubes tournent autour de la boule à trois vitesses en tournant sur eux-mêmes.

### Chapitre 29 - Utiliser les bibliothèques

PY2ME fournit beaucoup de modules sous forme de **sous-ensembles** : la partie de chaque bibliothèque Python qui tient sur un téléphone. On les importe exactement comme sur PC. Ce chapitre montre ceux que vous utiliserez le plus. Toutes les sorties ci-dessous viennent d'exécutions réelles.

### `re` : trouver des motifs dans du texte

```python
import re
text = "Call Ann on 555-0134 or Bob on 555-0199."
print(re.findall(r"\d{3}-\d{4}", text))
m = re.search(r"(\w+) on (\d{3}-\d{4})", text)
print(m.group(1), m.group(2))
print(re.sub(r"\d", "#", text))
print(re.split(r"[ ,.]+", "a, b  c.d"))
```

**Sortie :**

```text
['555-0134', '555-0199']
Ann 555-0134
Call Ann on ###-#### or Bob on ###-####.
['a', 'b', 'c', 'd']
```

`findall` renvoie toutes les occurrences ; `search` renvoie la première (ou `None`) ; les groupes `( )` capturent des parties ; `sub` remplace ; `split` découpe. `\d` est un chiffre, `\w` une lettre, `{3}` veut dire exactement trois.

### `json` : enregistrer et charger des données structurées

```python
import json
data = {"name": "Ann", "level": 3, "items": ["key", "map"], "alive": True}
text = json.dumps(data)
print(text)
back = json.loads(text)
print(back["items"][1], back["alive"])
print(json.dumps({"a": [1, 2]}, indent=2))
```

**Sortie :**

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

`dumps` transforme des données en texte que vous pouvez enregistrer avec `file_write` ; `loads` les retransforme. Un fichier de sauvegarde en JSON est facile à lire et facile à étendre plus tard.

### `collections` : des conteneurs plus malins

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

**Sortie :**

```text
[('a', 3), ('n', 2)]
{'a': ['ant', 'ape'], 'b': ['bee', 'bat']}
[2, 3, 4]
```

`Counter` compte, `defaultdict` crée les entrées manquantes, `deque` est une liste rapide aux deux bouts (et peut avoir une longueur maximale : parfait pour un historique de scores).

### `datetime` : les dates

```python
import datetime
start = datetime.date(2026, 12, 13)
end = datetime.date(2026, 12, 25)
print((end - start).days, "days")
print(end.strftime("%A %d %B %Y"))
print(start + datetime.timedelta(days=100))
```

**Sortie :**

```text
12 days
Friday 25 December 2026
2027-03-23
```

Sur le téléphone, `datetime.datetime.now()` donne l'heure en UTC ; réglez une fois `datetime.utc_offset_hours = 1` pour l'heure locale.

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

**Sortie :**

```text
[('a', 'b'), ('a', 'c'), ('b', 'c')]
120
1548008755920
2cf24dba5fb0a30e
```

`lru_cache` mémorise les résultats de `fib`, ce qui transforme une fonction exponentielle en fonction rapide. `hashlib` donne une courte signature de n'importe quel texte : pratique pour vérifier qu'un fichier de sauvegarde n'a pas été modifié.

### Où en trouver d'autres

Menu > Updates & libraries > Libraries liste les sous-ensembles intégrés et télécharge d'autres modules depuis le dépôt de la communauté. Un fichier à vous portant le nom d'un module intégré a la priorité. Lisez le source d'un module intégré pour apprendre : ils sont courts, en Python simple.

**À retenir :** importez un sous-ensemble comme n'importe quel module ; regardez le tableau des bibliothèques du manuel avant d'écrire votre propre outil.

**Exercice :** Lisez ce texte et comptez chaque mot avec un `Counter`, sans tenir compte des majuscules ni de la ponctuation : `the cat and the hat and the bat`. Affichez les deux mots les plus fréquents.

**Solution :**

```python
import re
from collections import Counter
text = "The cat and the hat, and the bat."
words = re.findall(r"[a-z]+", text.lower())
print(Counter(words).most_common(2))
```

**Sortie :**

```text
[('the', 3), ('and', 2)]
```

### Chapitre 30 - Le web : télécharger et envoyer des données

Votre téléphone peut parler à internet : un script peut donc lire une page web, demander des données à un service ou envoyer un score. Les fonctions sont intégrées : `http_get`, `http_post`, `http_request`, `html_to_text`, `url_encode`. Le code qui appelle le réseau est montré sans sortie (elle dépend de la page) ; les parties qui traitent la réponse sont exécutées pour de vrai.

### Télécharger une page

```python
try:
    page = http_get("https://example.com")
    print(html_to_text(page)[:200])
except IOError as e:
    print("no connection:", e)
```

Sur le téléphone : le texte lisible de la page (titres, paragraphes, liens sous la forme `texte [adresse]`). Le premier appel peut demander la permission au téléphone.

Entourez toujours les appels réseau d'un `try / except IOError` : la connexion peut tomber à tout moment.

### Pourquoi le proxy ?

Beaucoup de téléphones Java ne savent pas ouvrir les sites `https://`, et certains sites refusent les clients qui ne sont pas des navigateurs. En mode **Auto** (Settings > Proxy), PY2ME essaie le chemin direct et bascule seul vers un proxy, donc votre script ne change pas. `net_proxy("always")` le force pour un lancement.

### Lire des données structurées (JSON)

La plupart des services répondent en JSON. Voici la partie traitement, exécutée avec une réponse d'exemple :

```python
import json
answer = '[{"name": "Ann", "score": 120}, {"name": "Bob", "score": 95}, {"name": "Cy", "score": 140}]'
rows = json.loads(answer)
rows.sort(key=lambda r: r["score"], reverse=True)
for i, r in enumerate(rows, 1):
    print(i, r["name"], r["score"])
```

**Sortie :**

```text
1 Cy 140
2 Ann 120
3 Bob 95
```

```python
text = http_get("https://example.com/api/scores")
rows = json.loads(text)             # then the same loop as above
```

Sur le téléphone : votre script lit un vrai tableau de scores au lieu de l'exemple.

### Envoyer des données

```python
reply = http_post("https://example.com/api/score", {"name": "Ann", "score": 130})
print(reply)
# JSON body instead of a form:
import json
http_post(url, json.dumps({"score": 130}), "application/json")
```

Un dict est envoyé comme un formulaire web (`name=Ann&score=130`). Pour envoyer du JSON, donnez le texte et le type de contenu.

### Construire des adresses proprement

Ne collez jamais à la main un texte saisi dans une adresse : les espaces et les symboles la cassent. `url_encode` le fait correctement :

```python
url = "https://example.com/search?" + url_encode({"q": "py2me games", "page": 2})
print(url)
```

Résultat : `https://example.com/search?q=py2me%20games&page=2`.

### La façon du PC : `requests`

```python
import requests
r = requests.get("https://example.com/api/items", params={"limit": 3})
if r.ok:
    print(r.json())
```

Le même code marche sur PC et sur PY2ME.

> **Attention :** le proxy voit ce que vous envoyez. N'envoyez jamais de mots de passe ou de clés secrètes par un proxy que vous ne contrôlez pas, et rappelez-vous qu'une page est limitée à 256 Ko.

**À retenir :** entourez les appels réseau de `try / except IOError` ; utilisez `url_encode` pour les adresses ; du JSON en entrée, du JSON en sortie.

**Exercice :** À partir du texte d'une page sous forme de chaîne, affichez une fois chaque mot de plus de six lettres, par ordre alphabétique (utilisez d'abord `html_to_text` sur une vraie page).

**Solution :**

```python
text = "Programming languages and programmers: programming is fascinating, fascinating indeed"
words = set()
for w in text.lower().replace(",", " ").replace(":", " ").split():
    if len(w) > 6:
        words.add(w)
print(sorted(words))
```

**Sortie :**

```text
['fascinating', 'languages', 'programmers', 'programming']
```

### Chapitre 31 - Empaqueter, partager et publier

Vous avez écrit un jeu. Maintenant d'autres personnes doivent pouvoir y jouer, avec un seul fichier et sans installation. Ce chapitre emmène un projet d'un dossier jusqu'au catalogue du site. Les étapes se passent dans l'app et sur le site, donc il n'y a pas de sortie de programme ici, seulement une liste de contrôle et une organisation de fichiers.

### 1. Organiser le projet

Mettez le projet dans son propre dossier, avec `main.py` comme point d'entrée :

```text
projects/spacegame/
    main.py            la boucle ; importe les autres
    ship.py            classe Ship
    levels.py          données des niveaux
    assets/
        ship.png
        boom.wav
        level1.txt
```

Dans votre code, désignez les fichiers par les noms que vous voyez ici (`gfx_load_image("assets/ship.png")`) : le paquet garde ces noms.

### 2. Le tester d'abord

Lancez `main.py` depuis l'éditeur. Corrigez toutes les erreurs. Puis vérifiez que rien ne dépend d'un fichier extérieur au dossier du projet : un paquet ne contient que ce que vous listez ou ce que le code nomme.

### 3. L'empaqueter

Menu > **Pack app (.p2c)** > choisissez *Project spacegame (main.py)* > remplissez le nom, l'auteur, la version et **Type : Jeu** > Pack. PY2ME vérifie la syntaxe de chaque fichier (une faute arrête l'empaquetage et indique le fichier et la ligne), suit les imports, copie les images, sons et fichiers de données nommés dans le code et dans `assets/`, et écrit `apps/spacegame.p2c`.

Un nom de fichier construit à l'exécution (`"level" + str(n) + ".txt"`) est invisible pour l'empaqueteur : gardez ces fichiers dans `assets/` ou ajoutez-les aux *fichiers supplémentaires*.

### 4. L'essayer comme un inconnu

Menu > **Py2Runner** > My apps > `spacegame.p2c`. Il s'ouvre dans le **bac à sable** : le jeu ne peut écrire que dans `sandbox/spacegame/`. Si votre jeu enregistre un fichier de score, il sera là. Si quelque chose échoue ici mais marchait dans l'éditeur, vous avez oublié un fichier.

### 5. Le partager

- **Un fichier** : envoyez `spacegame.p2c` par Bluetooth, carte mémoire ou n'importe quel message. Sur l'autre téléphone : Py2Runner > Browse this phone.
- **Le catalogue** : sur le site, créez un compte, ouvrez **Apps & jeux**, envoyez le fichier, choisissez *Jeu*, écrivez une description. Un administrateur l'approuve ; ensuite tout le monde le trouve dans Py2Runner > Online games.

### Les bibliothèques : la même idée

Un outil que vous avez écrit peut devenir une **bibliothèque** : mettez-le dans `lib/`, commencez-le par `# py2me-lib: name=... version=...`, et partagez son sous-ensemble PY2ME sur la page Bibliothèques. D'autres programmes l'importent alors, et l'empaqueteur l'ajoute tout seul.

### Un mot sur la confiance

Le bac à sable protège vos fichiers, pas votre attention : un jeu peut quand même utiliser le réseau et l'écran. Lancez des apps de personnes que vous connaissez, et lisez la description avant d'installer.

**À retenir :** un dossier, un `main.py`, des ressources dans `assets/` ; empaquetez, testez dans le bac à sable, puis partagez le `.p2c` unique.

**Exercice :** prenez un programme de ce cours qui utilise un fichier (par exemple le carnet du Chapitre 12), mettez-le dans `projects/notebook/main.py`, empaquetez-le comme *App*, puis ouvrez-le depuis Py2Runner et vérifiez où son fichier atterrit.

**Solution :** le fichier du carnet est dans `sandbox/notebook/` de votre dossier de stockage, pas à côté de votre script d'origine : c'est le bac à sable à l'oeuvre.

