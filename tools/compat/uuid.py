# py2me-lib: name=uuid version=1.0 target=py2me subset=yes requires=
# PY2ME uuid: uuid4() random UUIDs (not cryptographically secure).
import random

class UUID:
    def __init__(self, hex):
        self.hex = hex.replace('-', '')
    def __str__(self):
        h = self.hex
        return h[0:8] + '-' + h[8:12] + '-' + h[12:16] + '-' + h[16:20] + '-' + h[20:32]
    def __repr__(self):
        return "UUID('" + str(self) + "')"
    def __eq__(self, o):
        return isinstance(o, UUID) and o.hex == self.hex

def uuid4():
    d = '0123456789abcdef'
    h = [d[random.randint(0, 15)] for i in range(32)]
    h[12] = '4'
    h[16] = '89ab'[random.randint(0, 3)]
    return UUID(''.join(h))
