# py2me-lib: name=hashlib version=1.0 target=py2me subset=yes requires=binascii
# PY2ME hashlib: md5, sha1, sha256 in plain Python (slow on phones: fine for short data).
#   h = hashlib.sha256('text'); h.update('more'); h.hexdigest(); h.digest() -> list of ints
# Input: str (UTF-8) or a list of byte values.
import binascii
import math

def _rol(x, n):
    return ((x << n) | (x >> (32 - n))) & 0xFFFFFFFF

def _ror(x, n):
    return ((x >> n) | (x << (32 - n))) & 0xFFFFFFFF

_K256 = [
    0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
    0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
    0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
    0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
    0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
    0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2]

_S5 = [7, 12, 17, 22] * 4 + [5, 9, 14, 20] * 4 + [4, 11, 16, 23] * 4 + [6, 10, 15, 21] * 4

def _md5_k():
    out = []
    for i in range(64):
        out.append(int(abs(math.sin(i + 1)) * 4294967296) & 0xFFFFFFFF)
    return out

def _pad(msg, big):
    n = len(msg)
    msg = msg + [128]
    while len(msg) % 64 != 56:
        msg.append(0)
    bits = n * 8
    if big:
        for i in range(7, -1, -1):
            msg.append((bits >> (8 * i)) & 255)
    else:
        for i in range(8):
            msg.append((bits >> (8 * i)) & 255)
    return msg

def _md5(data):
    k = _md5_k()
    msg = _pad(list(data), False)
    a0, b0, c0, d0 = 0x67452301, 0xefcdab89, 0x98badcfe, 0x10325476
    for off in range(0, len(msg), 64):
        m = [msg[off + 4 * i] | (msg[off + 4 * i + 1] << 8) | (msg[off + 4 * i + 2] << 16) | (msg[off + 4 * i + 3] << 24) for i in range(16)]
        a, b, c, d = a0, b0, c0, d0
        for i in range(64):
            if i < 16:
                f = (b & c) | ((~b) & d)
                g = i
            elif i < 32:
                f = (d & b) | ((~d) & c)
                g = (5 * i + 1) % 16
            elif i < 48:
                f = b ^ c ^ d
                g = (3 * i + 5) % 16
            else:
                f = c ^ (b | ((~d) & 0xFFFFFFFF))
                g = (7 * i) % 16
            f = (f + a + k[i] + m[g]) & 0xFFFFFFFF
            a = d
            d = c
            c = b
            b = (b + _rol(f, _S5[i])) & 0xFFFFFFFF
        a0 = (a0 + a) & 0xFFFFFFFF
        b0 = (b0 + b) & 0xFFFFFFFF
        c0 = (c0 + c) & 0xFFFFFFFF
        d0 = (d0 + d) & 0xFFFFFFFF
    out = []
    for v in (a0, b0, c0, d0):
        for i in range(4):
            out.append((v >> (8 * i)) & 255)
    return out

def _sha1(data):
    msg = _pad(list(data), True)
    h0, h1, h2, h3, h4 = 0x67452301, 0xEFCDAB89, 0x98BADCFE, 0x10325476, 0xC3D2E1F0
    for off in range(0, len(msg), 64):
        w = [(msg[off + 4 * i] << 24) | (msg[off + 4 * i + 1] << 16) | (msg[off + 4 * i + 2] << 8) | msg[off + 4 * i + 3] for i in range(16)]
        for i in range(16, 80):
            w.append(_rol(w[i - 3] ^ w[i - 8] ^ w[i - 14] ^ w[i - 16], 1))
        a, b, c, d, e = h0, h1, h2, h3, h4
        for i in range(80):
            if i < 20:
                f = (b & c) | ((~b) & d)
                k = 0x5A827999
            elif i < 40:
                f = b ^ c ^ d
                k = 0x6ED9EBA1
            elif i < 60:
                f = (b & c) | (b & d) | (c & d)
                k = 0x8F1BBCDC
            else:
                f = b ^ c ^ d
                k = 0xCA62C1D6
            t = (_rol(a, 5) + (f & 0xFFFFFFFF) + e + k + w[i]) & 0xFFFFFFFF
            e = d
            d = c
            c = _rol(b, 30)
            b = a
            a = t
        h0 = (h0 + a) & 0xFFFFFFFF
        h1 = (h1 + b) & 0xFFFFFFFF
        h2 = (h2 + c) & 0xFFFFFFFF
        h3 = (h3 + d) & 0xFFFFFFFF
        h4 = (h4 + e) & 0xFFFFFFFF
    out = []
    for v in (h0, h1, h2, h3, h4):
        for i in range(3, -1, -1):
            out.append((v >> (8 * i)) & 255)
    return out

def _sha256(data):
    msg = _pad(list(data), True)
    h = [0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a, 0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19]
    for off in range(0, len(msg), 64):
        w = [(msg[off + 4 * i] << 24) | (msg[off + 4 * i + 1] << 16) | (msg[off + 4 * i + 2] << 8) | msg[off + 4 * i + 3] for i in range(16)]
        for i in range(16, 64):
            s0 = _ror(w[i - 15], 7) ^ _ror(w[i - 15], 18) ^ (w[i - 15] >> 3)
            s1 = _ror(w[i - 2], 17) ^ _ror(w[i - 2], 19) ^ (w[i - 2] >> 10)
            w.append((w[i - 16] + s0 + w[i - 7] + s1) & 0xFFFFFFFF)
        a, b, c, d, e, f, g, hh = h
        for i in range(64):
            s1 = _ror(e, 6) ^ _ror(e, 11) ^ _ror(e, 25)
            ch = (e & f) ^ ((~e) & g)
            t1 = (hh + s1 + (ch & 0xFFFFFFFF) + _K256[i] + w[i]) & 0xFFFFFFFF
            s0 = _ror(a, 2) ^ _ror(a, 13) ^ _ror(a, 22)
            mj = (a & b) ^ (a & c) ^ (b & c)
            t2 = (s0 + mj) & 0xFFFFFFFF
            hh = g
            g = f
            f = e
            e = (d + t1) & 0xFFFFFFFF
            d = c
            c = b
            b = a
            a = (t1 + t2) & 0xFFFFFFFF
        h = [(h[0] + a) & 0xFFFFFFFF, (h[1] + b) & 0xFFFFFFFF, (h[2] + c) & 0xFFFFFFFF, (h[3] + d) & 0xFFFFFFFF,
             (h[4] + e) & 0xFFFFFFFF, (h[5] + f) & 0xFFFFFFFF, (h[6] + g) & 0xFFFFFFFF, (h[7] + hh) & 0xFFFFFFFF]
    out = []
    for v in h:
        for i in range(3, -1, -1):
            out.append((v >> (8 * i)) & 255)
    return out

class _Hash:
    def __init__(self, name, fn, size, data=None):
        self.name = name
        self._fn = fn
        self.digest_size = size
        self.block_size = 64
        self._data = []
        if data is not None:
            self.update(data)
    def update(self, data):
        self._data.extend(binascii.bytes_list(data))
    def digest(self):
        return self._fn(self._data)
    def hexdigest(self):
        return binascii.hexlify(self.digest())
    def copy(self):
        h = _Hash(self.name, self._fn, self.digest_size)
        h._data = list(self._data)
        return h

def md5(data=None):
    return _Hash('md5', _md5, 16, data)

def sha1(data=None):
    return _Hash('sha1', _sha1, 20, data)

def sha256(data=None):
    return _Hash('sha256', _sha256, 32, data)

def new(name, data=None):
    n = name.lower()
    if n == 'md5':
        return md5(data)
    if n == 'sha1':
        return sha1(data)
    if n == 'sha256':
        return sha256(data)
    raise ValueError('unsupported hash type ' + name)
