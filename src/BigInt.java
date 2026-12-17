/**
 * [3.1.2] Arbitrary-precision integers for PY2ME (CLDC has no java.math.BigInteger).
 * Sign + magnitude, little-endian limbs in base 10^9. Python ints are java.lang.Long while they
 * fit in 64 bits and become BigInt when they do not (see PythonInterpreter.norm).
 */
final class BigInt {
    static final int BASE = 1000000000;
    private static final String DIGITS = "0123456789abcdefghijklmnopqrstuvwxyz";   // CLDC has no Character.forDigit
    static final BigInt ZERO = new BigInt(0, new int[0]);

    final int sign;          // -1, 0, 1
    final int[] mag;         // little endian, no high zero limbs; empty for 0

    private BigInt(int sign, int[] mag) {
        this.sign = sign;
        this.mag = mag;
    }

    // ------------------------------------------------------------------ construction

    static BigInt make(int sign, int[] m) {
        int n = m.length;
        while (n > 0 && m[n - 1] == 0) n--;
        if (n == 0) return ZERO;
        if (n != m.length) {
            int[] t = new int[n];
            System.arraycopy(m, 0, t, 0, n);
            m = t;
        }
        return new BigInt(sign, m);
    }

    static BigInt fromLong(long v) {
        if (v == 0) return ZERO;
        if (v == Long.MIN_VALUE) return parse("-9223372036854775808", 10);
        int s = v < 0 ? -1 : 1;
        long a = v < 0 ? -v : v;
        int[] m = new int[3];
        int n = 0;
        while (a > 0) {
            m[n++] = (int) (a % BASE);
            a /= BASE;
        }
        int[] t = new int[n];
        System.arraycopy(m, 0, t, 0, n);
        return new BigInt(s, t);
    }

    /** @throws NumberFormatException on bad digits */
    static BigInt parse(String str, int radix) {
        String s = str.trim();
        int sign = 1;
        int i = 0;
        if (s.length() > 0 && (s.charAt(0) == '-' || s.charAt(0) == '+')) {
            if (s.charAt(0) == '-') sign = -1;
            i = 1;
        }
        if (i >= s.length()) throw new NumberFormatException(str);
        if (radix == 10) {
            int digits = s.length() - i;
            int[] m = new int[(digits + 8) / 9];
            int pos = s.length();
            for (int k = 0; k < m.length; k++) {
                int start = Math.max(i, pos - 9);
                int v = 0;
                for (int j = start; j < pos; j++) {
                    char c = s.charAt(j);
                    if (c < '0' || c > '9') throw new NumberFormatException(str);
                    v = v * 10 + (c - '0');
                }
                m[k] = v;
                pos = start;
            }
            return make(sign, m);
        }
        int[] m = new int[0];
        for (; i < s.length(); i++) {
            int d = Character.digit(s.charAt(i), radix);
            if (d < 0) throw new NumberFormatException(str);
            m = addSmall(mulSmall(m, radix), d);
        }
        return make(sign, m);
    }

    // ------------------------------------------------------------------ magnitude helpers

    private static int cmpMag(int[] a, int[] b) {
        if (a.length != b.length) return a.length < b.length ? -1 : 1;
        for (int i = a.length - 1; i >= 0; i--) {
            if (a[i] != b[i]) return a[i] < b[i] ? -1 : 1;
        }
        return 0;
    }

    private static int[] addMag(int[] a, int[] b) {
        if (a.length < b.length) { int[] t = a; a = b; b = t; }
        int[] r = new int[a.length + 1];
        int carry = 0;
        for (int i = 0; i < a.length; i++) {
            int s = a[i] + (i < b.length ? b[i] : 0) + carry;
            if (s >= BASE) { s -= BASE; carry = 1; } else carry = 0;
            r[i] = s;
        }
        r[a.length] = carry;
        return r;
    }

    /** a - b, requires a >= b. */
    private static int[] subMag(int[] a, int[] b) {
        int[] r = new int[a.length];
        int borrow = 0;
        for (int i = 0; i < a.length; i++) {
            int s = a[i] - (i < b.length ? b[i] : 0) - borrow;
            if (s < 0) { s += BASE; borrow = 1; } else borrow = 0;
            r[i] = s;
        }
        return r;
    }

    private static int[] mulMag(int[] a, int[] b) {
        if (a.length == 0 || b.length == 0) return new int[0];
        long[] t = new long[a.length + b.length + 1];
        for (int i = 0; i < a.length; i++) {
            long carry = 0;
            long ai = a[i];
            for (int j = 0; j < b.length; j++) {
                long cur = t[i + j] + ai * b[j] + carry;
                carry = cur / BASE;
                t[i + j] = cur % BASE;
            }
            int k = i + b.length;
            while (carry > 0) {
                long cur = t[k] + carry;
                carry = cur / BASE;
                t[k] = cur % BASE;
                k++;
            }
        }
        int[] r = new int[t.length];
        for (int i = 0; i < r.length; i++) r[i] = (int) t[i];
        return r;
    }

    private static int[] mulSmall(int[] a, int s) {
        int[] r = new int[a.length + 1];
        long carry = 0;
        for (int i = 0; i < a.length; i++) {
            long cur = (long) a[i] * s + carry;
            r[i] = (int) (cur % BASE);
            carry = cur / BASE;
        }
        r[a.length] = (int) carry;
        return trim(r);
    }

    private static int[] addSmall(int[] a, int s) {
        int[] r = new int[a.length + 1];
        long carry = s;
        for (int i = 0; i < a.length; i++) {
            long cur = a[i] + carry;
            r[i] = (int) (cur % BASE);
            carry = cur / BASE;
        }
        r[a.length] = (int) carry;
        return trim(r);
    }

    private static int[] trim(int[] m) {
        int n = m.length;
        while (n > 0 && m[n - 1] == 0) n--;
        if (n == m.length) return m;
        int[] t = new int[n];
        System.arraycopy(m, 0, t, 0, n);
        return t;
    }

    /** magnitude / d (d in 1..BASE-1); remainder in rem[0]. */
    private static int[] divSmall(int[] a, int d, int[] rem) {
        int[] q = new int[a.length];
        long r = 0;
        for (int i = a.length - 1; i >= 0; i--) {
            long cur = r * BASE + a[i];
            q[i] = (int) (cur / d);
            r = cur % d;
        }
        rem[0] = (int) r;
        return trim(q);
    }

    /** Magnitude division: {quotient, remainder}. b must not be zero. */
    private static int[][] divMag(int[] a, int[] b) {
        if (cmpMag(a, b) < 0) return new int[][] { new int[0], a };
        if (b.length == 1) {
            int[] rem = new int[1];
            int[] q = divSmall(a, b[0], rem);
            return new int[][] { q, rem[0] == 0 ? new int[0] : new int[] { rem[0] } };
        }
        int[] q = new int[a.length];
        int[] r = new int[0];
        for (int i = a.length - 1; i >= 0; i--) {
            // r = r * BASE + a[i]
            int[] nr = new int[r.length + 1];
            System.arraycopy(r, 0, nr, 1, r.length);
            nr[0] = a[i];
            r = trim(nr);
            // largest digit d with b * d <= r  (binary search, narrowed by a floating estimate)
            int lo = 0, hi = BASE - 1;
            if (cmpMag(r, b) < 0) {
                hi = 0;
            } else {
                double scale = PyMath.pow((double) BASE, (double) (Math.max(0, r.length - 3) - Math.max(0, b.length - 3)));
                double est = topDouble(r) / topDouble(b) * scale;
                if (est >= 0 && est < BASE) {
                    int e = (int) est;
                    int l = Math.max(0, e - 3), h = Math.min(BASE - 1, e + 3);
                    if (cmpMag(mulSmall(b, l), r) <= 0 && (h == BASE - 1 || cmpMag(mulSmall(b, h + 1), r) > 0)) {
                        lo = l;
                        hi = h;
                    }
                }
            }
            while (lo < hi) {
                int mid = (int) (((long) lo + hi + 1) >>> 1);
                if (cmpMag(mulSmall(b, mid), r) <= 0) lo = mid;
                else hi = mid - 1;
            }
            q[i] = lo;
            if (lo > 0) r = trim(subMag(r, mulSmall(b, lo)));
        }
        return new int[][] { trim(q), r };
    }

    private static double topDouble(int[] m) {
        int n = m.length;
        double d = 0;
        for (int i = n - 1; i >= Math.max(0, n - 3); i--) d = d * BASE + m[i];
        return d;
    }

    // ------------------------------------------------------------------ operations

    boolean isZero() { return sign == 0; }

    BigInt neg() { return sign == 0 ? this : new BigInt(-sign, mag); }

    BigInt abs() { return sign < 0 ? neg() : this; }

    BigInt add(BigInt o) {
        if (sign == 0) return o;
        if (o.sign == 0) return this;
        if (sign == o.sign) return make(sign, addMag(mag, o.mag));
        int c = cmpMag(mag, o.mag);
        if (c == 0) return ZERO;
        return c > 0 ? make(sign, subMag(mag, o.mag)) : make(o.sign, subMag(o.mag, mag));
    }

    BigInt sub(BigInt o) { return add(o.neg()); }

    BigInt mul(BigInt o) {
        if (sign == 0 || o.sign == 0) return ZERO;
        return make(sign * o.sign, mulMag(mag, o.mag));
    }

    /** Floor division and modulo (Python semantics): {q, r}. Divisor must not be zero. */
    BigInt[] divmod(BigInt o) {
        int[][] qr = divMag(mag, o.mag);
        BigInt q = make(sign * o.sign, qr[0]);
        BigInt r = make(sign, qr[1]);
        if (r.sign != 0 && sign != o.sign) {
            q = q.sub(fromLong(1));
            r = r.add(o);
        }
        return new BigInt[] { q, r };
    }

    /** this ** e for e >= 0. */
    BigInt pow(long e) {
        BigInt result = fromLong(1);
        BigInt b = this;
        while (e > 0) {
            if ((e & 1) != 0) result = result.mul(b);
            e >>= 1;
            if (e > 0) b = b.mul(b);
        }
        return result;
    }

    /** Estimated decimal digits of this ** e (to refuse hopeless requests). */
    double powDigits(long e) {
        if (sign == 0 || (mag.length == 1 && mag[0] == 1)) return 1;
        double digits = PyMath.log(topDouble(mag)) / PyMath.log(10.0) + 9.0 * Math.max(0, mag.length - 3);
        return digits * e;
    }

    int cmp(BigInt o) {
        if (sign != o.sign) return sign < o.sign ? -1 : 1;
        if (sign == 0) return 0;
        int c = cmpMag(mag, o.mag);
        return sign > 0 ? c : -c;
    }

    boolean equalsBig(BigInt o) { return cmp(o) == 0; }

    public boolean equals(Object o) { return o instanceof BigInt && cmp((BigInt) o) == 0; }

    public int hashCode() { return hash(); }

    int hash() {
        int h = sign;
        for (int i = 0; i < mag.length; i++) h = h * 31 + mag[i];
        return h;
    }

    // ------------------------------------------------------------------ conversions

    boolean fitsLong() {
        if (mag.length > 3) return false;
        if (mag.length < 3) return true;
        if (mag[2] < 9) return true;
        if (mag[2] > 9) return false;
        long rest = (long) mag[1] * BASE + mag[0];
        return sign > 0 ? rest <= 223372036854775807L : rest <= 223372036854775808L;
    }

    /** Only valid when fitsLong(). */
    long toLong() {
        long v = 0;
        for (int i = mag.length - 1; i >= 0; i--) v = v * BASE + mag[i];       // -2^63 wraps correctly
        return sign < 0 ? -v : v;
    }

    double toDouble() {
        double d = 0;
        for (int i = mag.length - 1; i >= 0; i--) d = d * BASE + mag[i];
        return sign < 0 ? -d : d;
    }

    /** From a double that holds an integer value (may be huge). */
    static BigInt fromDouble(double d) {
        if (d == 0) return ZERO;
        boolean neg = d < 0;
        if (neg) d = -d;
        int n = 1;
        double t = d;
        while (t >= BASE) { t /= BASE; n++; }
        int[] m = new int[n];
        double r = d;
        double[] pw = new double[n];
        pw[0] = 1;
        for (int i = 1; i < n; i++) pw[i] = pw[i - 1] * BASE;
        for (int i = n - 1; i >= 0; i--) {
            double q = Math.floor(r / pw[i]);
            if (q >= BASE) q = BASE - 1;
            m[i] = (int) q;
            r -= q * pw[i];
        }
        return make(neg ? -1 : 1, m);
    }

    public String toString() { return toString(10); }

    String toString(int radix) {
        if (sign == 0) return "0";
        StringBuffer sb = new StringBuffer();
        if (radix == 10) {
            sb.append(mag[mag.length - 1]);
            for (int i = mag.length - 2; i >= 0; i--) {
                String p = Integer.toString(mag[i]);
                for (int k = p.length(); k < 9; k++) sb.append('0');
                sb.append(p);
            }
        } else {
            int[] cur = mag;
            int[] rem = new int[1];
            StringBuffer rev = new StringBuffer();
            while (cur.length > 0) {
                cur = divSmall(cur, radix, rem);
                rev.append(DIGITS.charAt(rem[0]));
            }
            for (int i = rev.length() - 1; i >= 0; i--) sb.append(rev.charAt(i));
        }
        return sign < 0 ? "-" + sb.toString() : sb.toString();
    }

    // ------------------------------------------------------------------ bits

    /** Two's complement words (16 bit, little endian), `words` long, sign-extended. */
    private int[] toWords(int words) {
        int[] w = new int[words];
        int[] cur = mag;
        int[] rem = new int[1];
        int i = 0;
        while (cur.length > 0 && i < words) {
            cur = divSmall(cur, 65536, rem);
            w[i++] = rem[0];
        }
        if (sign < 0) {                                  // negate: invert and add 1
            int carry = 1;
            for (int k = 0; k < words; k++) {
                int v = ((~w[k]) & 0xFFFF) + carry;
                w[k] = v & 0xFFFF;
                carry = v >> 16;
            }
        }
        return w;
    }

    private static BigInt fromWords(int[] w) {
        boolean negative = (w[w.length - 1] & 0x8000) != 0;
        int[] t = new int[w.length];
        System.arraycopy(w, 0, t, 0, w.length);
        if (negative) {
            int carry = 1;
            for (int k = 0; k < t.length; k++) {
                int v = ((~t[k]) & 0xFFFF) + carry;
                t[k] = v & 0xFFFF;
                carry = v >> 16;
            }
        }
        int[] m = new int[0];
        for (int k = t.length - 1; k >= 0; k--) m = addSmall(mulSmall(m, 65536), t[k]);
        return make(negative ? -1 : 1, m);
    }

    int bitLength() {
        if (sign == 0) return 0;
        int bits = 0;
        int[] cur = mag;
        int[] rem = new int[1];
        while (cur.length > 0) {
            cur = divSmall(cur, 2, rem);
            bits++;
        }
        return bits;
    }

    /** op: 0 and, 1 or, 2 xor (Python semantics for negative numbers). */
    BigInt bitop(BigInt o, int op) {
        int words = Math.max(bitLength(), o.bitLength()) / 16 + 2;
        int[] a = toWords(words), b = o.toWords(words);
        for (int i = 0; i < words; i++) a[i] = op == 0 ? (a[i] & b[i]) : op == 1 ? (a[i] | b[i]) : (a[i] ^ b[i]);
        return fromWords(a);
    }

    BigInt shiftLeft(long n) { return mul(fromLong(2).pow(n)); }

    BigInt shiftRight(long n) { return divmod(fromLong(2).pow(n))[0]; }
}
