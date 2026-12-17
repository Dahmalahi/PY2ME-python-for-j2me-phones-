# PY2ME requests (desktop-compatible subset). Uses http_request, which goes through
# the DASH proxy when a site blocks the phone or needs https.
import json as _json

class RequestException(Exception):
    pass

class Response:
    def __init__(self, url, status, text, ctype):
        self.url = url
        self.status_code = status
        self.text = text
        self.headers = {'Content-Type': ctype}
        self.ok = status < 400
        self.encoding = 'utf-8'
    def json(self):
        return _json.loads(self.text)
    def raise_for_status(self):
        if self.status_code >= 400:
            raise RequestException('HTTP ' + str(self.status_code) + ' for ' + self.url)
    def __repr__(self):
        return '<Response [' + str(self.status_code) + ']>'

def _url(url, params):
    if not params:
        return url
    return url + ('&' if '?' in url else '?') + url_encode(params)

def request(method, url, params=None, data=None, json=None, headers=None, timeout=None):
    ct = None
    if json is not None:
        data = _json.dumps(json)
        ct = 'application/json'
    st, text, typ = http_request(method, _url(url, params), data, headers, ct)
    return Response(url, st, text, typ)

def get(url, params=None, headers=None, timeout=None):
    return request('GET', url, params=params, headers=headers)

def post(url, data=None, json=None, headers=None, timeout=None):
    return request('POST', url, data=data, json=json, headers=headers)
