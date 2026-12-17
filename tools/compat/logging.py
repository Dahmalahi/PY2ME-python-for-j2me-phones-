# py2me-lib: name=logging version=1.0 target=py2me subset=yes requires=
# PY2ME logging: basicConfig, getLogger, debug/info/warning/error/critical printed to the console
# (or appended to basicConfig(filename=...)). Format fields: %(levelname)s %(name)s %(message)s.
DEBUG = 10
INFO = 20
WARNING = 30
ERROR = 40
CRITICAL = 50
_NAMES = {10: 'DEBUG', 20: 'INFO', 30: 'WARNING', 40: 'ERROR', 50: 'CRITICAL'}
_cfg = {'level': WARNING, 'format': '%(levelname)s:%(name)s:%(message)s', 'filename': None}

def basicConfig(level=WARNING, format='%(levelname)s:%(name)s:%(message)s', filename=None, **kw):
    _cfg['level'] = level
    _cfg['format'] = format
    _cfg['filename'] = filename

class Logger:
    def __init__(self, name):
        self.name = name
        self.level = None
    def setLevel(self, level):
        self.level = level
    def _log(self, level, msg, args):
        lim = self.level if self.level is not None else _cfg['level']
        if level < lim:
            return
        if args:
            msg = msg % args
        line = _cfg['format'].replace('%(levelname)s', _NAMES.get(level, str(level))).replace('%(name)s', self.name).replace('%(message)s', str(msg))
        if _cfg['filename']:
            file_append(_cfg['filename'], line)
        else:
            print(line)
    def debug(self, msg, *args):
        self._log(DEBUG, msg, args)
    def info(self, msg, *args):
        self._log(INFO, msg, args)
    def warning(self, msg, *args):
        self._log(WARNING, msg, args)
    warn = warning
    def error(self, msg, *args):
        self._log(ERROR, msg, args)
    def critical(self, msg, *args):
        self._log(CRITICAL, msg, args)
    def exception(self, msg, *args):
        self._log(ERROR, msg, args)

_loggers = {}

def getLogger(name='root'):
    if name not in _loggers:
        _loggers[name] = Logger(name)
    return _loggers[name]

def debug(msg, *args):
    getLogger('root').debug(msg, *args)
def info(msg, *args):
    getLogger('root').info(msg, *args)
def warning(msg, *args):
    getLogger('root').warning(msg, *args)
def error(msg, *args):
    getLogger('root').error(msg, *args)
def critical(msg, *args):
    getLogger('root').critical(msg, *args)
