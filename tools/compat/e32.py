# py2me-lib: name=e32 version=1.0 target=py2me subset=yes requires=
# PY2ME subset of the PyS60 "e32" module. Same names, same call style, so simple PyS60
# programs run unchanged. Not available: active-object timers that run in the background,
# start_exe, process control, drive/ROM tools (they return harmless defaults).
import time

pys60_version = '2.0.0 (PY2ME subset)'
pys60_version_info = (2, 0, 0, 'py2me', 0)
s60_version_info = (3, 0)

def in_emulator():
    return False

def is_ui_thread():
    return True

def ao_sleep(interval, callback=None):
    # PyS60: with a callback it returns at once and calls it later. PY2ME has one thread,
    # so the callback runs after the pause (the call blocks for `interval` seconds).
    time.sleep(interval)
    if callback is not None:
        callback()

def ao_yield():
    time.sleep(0.01)

def reset_inactivity():
    pass

def drive_list():
    return ['E:']

def file_copy(target, source):
    data = file_read(source)
    if data is None:
        raise IOError('cannot read ' + str(source))
    file_write(target, data)

def ao_callgate(f):
    def gate(*args, **kw):
        return f(*args, **kw)
    return gate

class Ao_lock:
    # wait() runs the program's "event loop": it shows the appuifw body (a Listbox is a
    # numbered menu on the console) until signal() is called or the exit key is chosen.
    def __init__(self):
        self.signalled = False
    def signal(self):
        self.signalled = True
    def wait(self):
        self.signalled = False
        import appuifw
        appuifw.run_loop(self)

class Ao_timer:
    def __init__(self):
        self.cancelled = False
    def after(self, interval, callback=None):
        ao_sleep(interval, callback)
    def cancel(self):
        self.cancelled = True
