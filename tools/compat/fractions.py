# py2me-lib: name=fractions version=1.0 target=py2me subset=yes requires=
# PY2ME fractions: Fraction(numerator, denominator) with + - * / ** comparisons, big integers inside.
import math

class Fraction:
    def __init__(self, numerator=0, denominator=1):
        if isinstance(numerator, str):
            s = numerator.strip()
            if '/' in s:
                a, b = s.split('/')
                numerator = int(a)
                denominator = int(b)
            elif '.' in s:
                whole, frac = s.split('.')
                denominator = 10 ** len(frac)
                numerator = int(whole + frac)
            else:
                numerator = int(s)
        elif isinstance(numerator, float):
            den = 1
            while numerator != int(numerator) and den < 10 ** 15:
                numerator *= 10
                den *= 10
            numerator = int(numerator)
            denominator = denominator * den
        elif isinstance(numerator, Fraction):
            denominator = numerator.denominator * denominator
            numerator = numerator.numerator
        if denominator == 0:
            raise ZeroDivisionError('Fraction(' + str(numerator) + ', 0)')
        g = math.gcd(numerator, denominator)
        if denominator < 0:
            g = -g
        self.numerator = numerator // g
        self.denominator = denominator // g
    def _c(self, o):
        return o if isinstance(o, Fraction) else Fraction(o)
    def __add__(self, o):
        o = self._c(o)
        return Fraction(self.numerator * o.denominator + o.numerator * self.denominator, self.denominator * o.denominator)
    __radd__ = __add__
    def __sub__(self, o):
        o = self._c(o)
        return Fraction(self.numerator * o.denominator - o.numerator * self.denominator, self.denominator * o.denominator)
    def __rsub__(self, o):
        return self._c(o) - self
    def __mul__(self, o):
        o = self._c(o)
        return Fraction(self.numerator * o.numerator, self.denominator * o.denominator)
    __rmul__ = __mul__
    def __truediv__(self, o):
        o = self._c(o)
        return Fraction(self.numerator * o.denominator, self.denominator * o.numerator)
    def __rtruediv__(self, o):
        return self._c(o) / self
    def __pow__(self, n):
        if n >= 0:
            return Fraction(self.numerator ** n, self.denominator ** n)
        return Fraction(self.denominator ** (-n), self.numerator ** (-n))
    def __neg__(self):
        return Fraction(-self.numerator, self.denominator)
    def __abs__(self):
        return Fraction(abs(self.numerator), self.denominator)
    def __eq__(self, o):
        o = self._c(o)
        return self.numerator == o.numerator and self.denominator == o.denominator
    def __lt__(self, o):
        o = self._c(o)
        return self.numerator * o.denominator < o.numerator * self.denominator
    def __le__(self, o):
        o = self._c(o)
        return self.numerator * o.denominator <= o.numerator * self.denominator
    def __gt__(self, o):
        return self._c(o) < self
    def __ge__(self, o):
        return self._c(o) <= self
    def __float__(self):
        return self.numerator / self.denominator
    def __int__(self):
        return int(self.numerator / self.denominator) if abs(self.numerator) < 10 ** 15 else self.numerator // self.denominator
    def limit_denominator(self, max_denominator=1000000):
        if self.denominator <= max_denominator:
            return self
        p0, q0, p1, q1 = 0, 1, 1, 0
        n, d = self.numerator, self.denominator
        while True:
            a = n // d
            q2 = q0 + a * q1
            if q2 > max_denominator:
                break
            p0, q0, p1, q1 = p1, q1, p0 + a * p1, q2
            n, d = d, n - a * d
        k = (max_denominator - q0) // q1
        bound1 = Fraction(p0 + k * p1, q0 + k * q1)
        bound2 = Fraction(p1, q1)
        if abs(bound2 - self) <= abs(bound1 - self):
            return bound2
        return bound1
    def __repr__(self):
        return 'Fraction(' + str(self.numerator) + ', ' + str(self.denominator) + ')'
    def __str__(self):
        if self.denominator == 1:
            return str(self.numerator)
        return str(self.numerator) + '/' + str(self.denominator)
