# py2me-lib: name=binascii version=1.0 target=py2me subset=yes requires=
# PY2ME binascii: hexlify / unhexlify on lists of byte values (PY2ME has no bytes type).
# hexlify(data) -> hex string; unhexlify(text) -> list of ints. data: str, or list/tuple of 0..255.
def bytes_list(data):
    if isinstance(data, str):
        out = []
        for c in data:
            o = ord(c)
            if o < 128:
                out.append(o)
            elif o < 2048:
                out.append(192 | (o >> 6))
                out.append(128 | (o & 63))
            elif o < 65536:
                out.append(224 | (o >> 12))
                out.append(128 | ((o >> 6) & 63))
                out.append(128 | (o & 63))
            else:
                out.append(240 | (o >> 18))
                out.append(128 | ((o >> 12) & 63))
                out.append(128 | ((o >> 6) & 63))
                out.append(128 | (o & 63))
        return out
    return [x & 255 for x in data]

def hexlify(data):
    digits = '0123456789abcdef'
    return ''.join([digits[b >> 4] + digits[b & 15] for b in bytes_list(data)])

b2a_hex = hexlify

def unhexlify(text):
    if len(text) % 2:
        raise ValueError('Odd-length string')
    return [int(text[i:i + 2], 16) for i in range(0, len(text), 2)]

a2b_hex = unhexlify

def crc32(data, value=0):
    crc = value ^ 0xFFFFFFFF
    for b in bytes_list(data):
        crc = crc ^ b
        for i in range(8):
            if crc & 1:
                crc = (crc >> 1) ^ 0xEDB88320
            else:
                crc = crc >> 1
    return crc ^ 0xFFFFFFFF
