# py2me-lib: name=base64 version=1.0 target=py2me subset=yes requires=binascii
# PY2ME base64: b64encode / b64decode / urlsafe variants. Input: str or list of byte values.
# b64encode returns a str; b64decode returns a list of ints (use bytes_to_str to get text).
import binascii
_A = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/'

def b64encode(data):
    b = binascii.bytes_list(data)
    out = []
    for i in range(0, len(b), 3):
        chunk = b[i:i + 3]
        n = len(chunk)
        v = (chunk[0] << 16) | ((chunk[1] if n > 1 else 0) << 8) | (chunk[2] if n > 2 else 0)
        out.append(_A[(v >> 18) & 63])
        out.append(_A[(v >> 12) & 63])
        out.append(_A[(v >> 6) & 63] if n > 1 else '=')
        out.append(_A[v & 63] if n > 2 else '=')
    return ''.join(out)

def b64decode(text):
    if not isinstance(text, str):
        text = ''.join([chr(x) for x in text])
    text = text.replace('-', '+').replace('_', '/')
    out = []
    acc = 0
    bits = 0
    for c in text:
        if c == '=':
            break
        i = _A.find(c)
        if i < 0:
            continue
        acc = (acc << 6) | i
        bits += 6
        if bits >= 8:
            bits -= 8
            out.append((acc >> bits) & 255)
            acc = acc & ((1 << bits) - 1)
    return out

def urlsafe_b64encode(data):
    return b64encode(data).replace('+', '-').replace('/', '_')

def urlsafe_b64decode(text):
    return b64decode(text)

def bytes_to_str(data):
    # UTF-8 decode of a list of byte values
    out = []
    i = 0
    while i < len(data):
        b = data[i]
        if b < 128:
            out.append(chr(b))
            i += 1
        elif b < 224:
            out.append(chr(((b & 31) << 6) | (data[i + 1] & 63)))
            i += 2
        elif b < 240:
            out.append(chr(((b & 15) << 12) | ((data[i + 1] & 63) << 6) | (data[i + 2] & 63)))
            i += 3
        else:
            out.append(chr(((b & 7) << 18) | ((data[i + 1] & 63) << 12) | ((data[i + 2] & 63) << 6) | (data[i + 3] & 63)))
            i += 4
    return ''.join(out)
