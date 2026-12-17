# py2me-lib: name=threading version=1.0 target=py2me subset=yes requires=
# PY2ME threading: NO real threads. Thread.start() runs the target at once, to the end, then returns.
# Lock / RLock / Event / Semaphore exist so desktop code imports and runs in a simple, sequential way.
class Thread:
    def __init__(self, group=None, target=None, name=None, args=(), kwargs=None, daemon=None):
        self._target = target
        self._args = args
        self._kwargs = kwargs or {}
        self.name = name or 'Thread'
        self.daemon = daemon
        self._started = False
    def run(self):
        if self._target is not None:
            self._target(*self._args, **self._kwargs)
    def start(self):
        if self._started:
            raise RuntimeError('threads can only be started once')
        self._started = True
        self.run()
    def join(self, timeout=None):
        pass
    def is_alive(self):
        return False

class Lock:
    def __init__(self):
        self._locked = False
    def acquire(self, blocking=True, timeout=-1):
        if self._locked and not blocking:
            return False
        self._locked = True
        return True
    def release(self):
        self._locked = False
    def locked(self):
        return self._locked
    def __enter__(self):
        self.acquire()
        return self
    def __exit__(self, *a):
        self.release()
        return False

RLock = Lock

class Event:
    def __init__(self):
        self._f = False
    def set(self):
        self._f = True
    def clear(self):
        self._f = False
    def is_set(self):
        return self._f
    def wait(self, timeout=None):
        return self._f

class Semaphore:
    def __init__(self, value=1):
        self._v = value
    def acquire(self, blocking=True, timeout=None):
        if self._v <= 0:
            return False
        self._v -= 1
        return True
    def release(self):
        self._v += 1
    def __enter__(self):
        self.acquire()
        return self
    def __exit__(self, *a):
        self.release()
        return False

def current_thread():
    return Thread(name='MainThread')

def active_count():
    return 1
