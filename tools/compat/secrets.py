# py2me-lib: name=secrets version=1.0 target=py2me subset=yes requires=
# PY2ME secrets: token_hex, choice, randbelow. NOT cryptographically secure on a phone: use for games, not keys.
import random

def randbelow(n):
    return random.randint(0, n - 1)

def choice(seq):
    return seq[random.randint(0, len(seq) - 1)]

def token_hex(nbytes=32):
    d = '0123456789abcdef'
    return ''.join([d[random.randint(0, 15)] for i in range(nbytes * 2)])
