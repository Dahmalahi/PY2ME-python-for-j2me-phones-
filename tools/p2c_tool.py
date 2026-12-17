"""
p2c_tool.py - PY2ME .p2c packages on a desktop (Python 3).

  python p2c_tool.py pack main.py [-n NAME] [-a AUTHOR] [-v VERSION] [--keep-comments]
                         [--no-assets] [-x "data.txt,img/"]
      packs the modules AND the images / sounds / data files named in the code,
      the assets/ folder and the extra files or folders given with -x
  python p2c_tool.py unpack app.p2c [outdir]
  python p2c_tool.py run app.p2c            (desktop: unpacks to a temp folder and runs main
                                             with py2me_desktop.py available)

Packing checks every module with CPython's own parser, so a package made here also
loads on the phone (as long as it stays inside the PY2ME subset).
"""
import ast, os, sys, shutil, tempfile, subprocess, tokenize, io, base64

ASSET_EXT = (".png", ".jpg", ".jpeg", ".gif", ".bmp", ".wav", ".mid", ".midi", ".mp3", ".amr", ".aac", ".ogg",
             ".m4a", ".txt", ".json", ".csv", ".dat", ".xml", ".map", ".lvl", ".p2b", ".ini", ".cfg", ".bin",
             ".ttf", ".fnt", ".tmx", ".html", ".htm", ".md", ".sav")
ASSET_MAX = 3 * 1024 * 1024

NATIVE = {"math", "random", "time", "pygame", "sys", "os", "_pyio", "string", "collections", "functools",
          "itertools", "copy", "json", "typing", "__future__", "abc", "textwrap", "py2me_desktop"}


def adler(s):
    a, b = 1, 0
    for ch in s:
        a = (a + (ord(ch) & 0xFFFF)) % 65521
        b = (b + a) % 65521
    return (b << 16) | a


def strip_comments(src):
    out = []
    lines = src.split("\n")
    drop = {}
    for tok in tokenize.generate_tokens(io.StringIO(src).readline):
        if tok.type == tokenize.COMMENT:
            drop[tok.start[0]] = tok.start[1]
    for i, l in enumerate(lines, 1):
        out.append(l[:drop[i]].rstrip() if i in drop else l)
    return "\n".join(out)


def find(root, rel):
    for d in ("", "modules", "lib"):
        for cand in (rel + ".py", rel + "/__init__.py"):
            p = os.path.join(root, d, cand)
            if os.path.isfile(p):
                return cand, open(p, encoding="utf-8").read()
    return None


def pack(main, name=None, author="", version="1.0", keep=False, assets=True, extra=""):
    root = os.path.dirname(os.path.abspath(main))
    files, order, queue, refs = {}, [], [], []
    def add(path, src):
        tree = ast.parse(src, path)
        files[path] = src
        order.append(path)
        for n in ast.walk(tree):
            if isinstance(n, ast.Constant) and isinstance(n.value, str):
                v = n.value.strip()
                if 2 < len(v) < 160 and v.lower().endswith(ASSET_EXT) and "\n" not in v and (" " not in v or "/" in v):
                    refs.append(v)
            if isinstance(n, ast.Import):
                queue.extend(a.name for a in n.names)
            elif isinstance(n, ast.ImportFrom) and n.module and n.level == 0:
                queue.append(n.module)
                queue.extend(n.module + "." + a.name for a in n.names)
    mainname = os.path.basename(main)
    add(mainname, open(main, encoding="utf-8").read())
    while queue:
        m = queue.pop(0)
        if m.split(".")[0] in NATIVE:
            continue
        rel = m.replace(".", "/")
        if rel + ".py" in files or rel + "/__init__.py" in files:
            continue
        f = find(root, rel)
        if f:
            add(*f)
    blobs, total = {}, 0
    def add_asset(rel, explicit):
        nonlocal total
        rel = rel.replace("\\", "/").lstrip("./") if rel.startswith("./") else rel.replace("\\", "/")
        if rel.startswith("/") or ":" in rel or ".." in rel or rel in blobs or rel in files:
            return
        full = os.path.join(root, rel)
        if not os.path.isfile(full):
            if explicit:
                print("not found:", rel)
            return
        data = open(full, "rb").read()
        if total + len(data) > ASSET_MAX:
            print("too big, left out:", rel)
            return
        total += len(data)
        blobs[rel] = data
    def add_dir(rel):
        for dp, dn, fn in os.walk(os.path.join(root, rel)):
            for f in sorted(fn):
                if not f.endswith((".py", ".p2c")):
                    add_asset(os.path.relpath(os.path.join(dp, f), root).replace(os.sep, "/"), True)
    for r in refs:
        add_asset(r, False)
    if assets and os.path.isdir(os.path.join(root, "assets")):
        add_dir("assets")
    for x in [e.strip() for e in extra.split(",") if e.strip()]:
        if os.path.isdir(os.path.join(root, x)):
            add_dir(x.rstrip("/"))
        else:
            add_asset(x, True)
    body = ""
    for p in order:
        s = files[p] if keep else strip_comments(files[p])
        body += "#file %s %d\n%s\n" % (p, len(s), s)
    for p, data in blobs.items():
        enc = base64.encodebytes(data).decode("ascii")
        if enc.endswith("\n"):
            enc = enc[:-1]
        body += "#asset %s %d %d\n%s\n" % (p, len(data), len(enc), enc)
    name = name or os.path.splitext(mainname)[0]
    head = "P2C1\nname=%s\nauthor=%s\nversion=%s\nmain=%s\nfiles=%d\nassets=%d\nsum=%x\n" % (name, author, version, mainname, len(order), len(blobs), adler(body))
    out = name + ".p2c"
    with open(out, "w", encoding="utf-8", newline="\n") as f:
        f.write(head + body)
    print("wrote", out, "with", len(order), "module(s):", ", ".join(order))
    if blobs:
        print("assets (%d, %d KB):" % (len(blobs), total // 1024), ", ".join(sorted(blobs)))


def parse(path):
    t = open(path, encoding="utf-8").read()
    assert t.startswith("P2C1"), "not a .p2c file"
    meta, pos = {}, t.index("\n") + 1
    while not t.startswith("#file ", pos):
        nl = t.index("\n", pos)
        k, _, v = t[pos:nl].partition("=")
        meta[k] = v
        pos = nl + 1
    start, files = pos, {}
    while t.startswith("#file ", pos) or t.startswith("#asset ", pos):
        nl = t.index("\n", pos)
        if t.startswith("#asset ", pos):
            p, nb, n = t[pos + 7:nl].rsplit(" ", 2)
            files[p] = base64.b64decode("".join(t[nl + 1:nl + 1 + int(n)].split()))
        else:
            p, n = t[pos + 6:nl].rsplit(" ", 1)
            files[p] = t[nl + 1:nl + 1 + int(n)]
        pos = nl + 1 + int(n) + 1
    if "sum" in meta and "%x" % adler(t[start:pos]) != meta["sum"].strip():
        raise SystemExit("checksum mismatch: damaged package")
    return meta, files


def unpack(path, out=None):
    meta, files = parse(path)
    out = out or meta.get("name", "app")
    for p, s in files.items():
        full = os.path.join(out, p)
        os.makedirs(os.path.dirname(full) or ".", exist_ok=True)
        if isinstance(s, bytes):
            open(full, "wb").write(s)
        else:
            open(full, "w", encoding="utf-8").write(s)
    print("unpacked", len(files), "module(s) into", out)
    return out, meta


if __name__ == "__main__":
    a = sys.argv[1:]
    if not a:
        print(__doc__); sys.exit(1)
    if a[0] == "pack":
        kw = {"keep": "--keep-comments" in a, "assets": "--no-assets" not in a}
        for flag, key in (("-n", "name"), ("-a", "author"), ("-v", "version"), ("-x", "extra")):
            if flag in a:
                kw[key] = a[a.index(flag) + 1]
        pack(a[1], **kw)
    elif a[0] == "unpack":
        unpack(a[1], a[2] if len(a) > 2 else None)
    elif a[0] == "run":
        d = tempfile.mkdtemp()
        out, meta = unpack(a[1], d)
        shim = os.path.join(os.path.dirname(os.path.abspath(__file__)), "py2me_desktop.py")
        if os.path.exists(shim):
            shutil.copy(shim, d)
        main = os.path.join(d, meta["main"])
        src = open(main, encoding="utf-8").read()
        open(main, "w", encoding="utf-8").write("from py2me_desktop import *\n" + src)
        sys.exit(subprocess.call([sys.executable, meta["main"]], cwd=d))
    else:
        print(__doc__)
