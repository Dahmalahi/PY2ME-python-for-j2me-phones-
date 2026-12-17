# py2me-lib: name=audio version=1.0 target=py2me subset=yes requires=
# PY2ME subset of the PyS60 "audio" module: Sound.open / play / stop / volume.
# Not available: recording, text-to-speech, streaming URLs.
ENotReady = 0
EOpen = 1
EPlaying = 2
ERecording = 3

KMdaRepeatForever = -2

class Sound:
    def __init__(self):
        self._id = -1
        self._state = ENotReady
        self._vol = 100
        self._callback = None
    def open(filename):
        # called as Sound.open(file) on the class (no self), like PyS60
        s = Sound()
        s._id = snd_load(filename)
        if s._id < 0:
            raise IOError('cannot open sound ' + str(filename))
        s._state = EOpen
        return s
    def play(self, times=1, interval=0, callback=None):
        loops = 0 if times == KMdaRepeatForever else times
        snd_play(self._id, loops)
        self._state = EPlaying
        self._callback = callback
    def stop(self):
        snd_stop(self._id)
        self._state = EOpen
    def close(self):
        snd_free(self._id)
        self._state = ENotReady
    def state(self):
        if self._state == EPlaying and not snd_busy(self._id):
            self._state = EOpen
        return self._state
    def max_volume(self):
        return 100
    def current_volume(self):
        return self._vol
    def set_volume(self, v):
        self._vol = v
        snd_volume(self._id, v)
    def duration(self):
        return 0
