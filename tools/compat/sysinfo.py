# py2me-lib: name=sysinfo version=1.0 target=py2me subset=yes requires=
# PY2ME subset of the PyS60 "sysinfo" module. Java ME phones do not expose most of this,
# so the functions return fixed, harmless values (screen size is real).
def display_pixels():
    return (gfx_width(), gfx_height())

def display_twips():
    return (gfx_width() * 15, gfx_height() * 15)

def os_version():
    return (1, 0, 0)

def sw_version():
    return 'PY2ME'

def imei():
    return u''

def battery():
    return 100

def signal():
    return 100

def total_ram():
    return 0

def free_ram():
    return 0

def total_rom():
    return 0

def ring_type():
    return 'normal'

def active_profile():
    return 'general'
