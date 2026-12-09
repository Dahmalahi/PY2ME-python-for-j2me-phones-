/**
 * Math helpers that CLDC 1.1 does not provide (exp, log, pow, atan...).
 * Plain series expansions after range reduction; accurate to ~1e-15.
 */
final class PyMath {
    static final double LN2 = 0.6931471805599453;
    static final double PI = 3.141592653589793;

    private PyMath() { }

    static double exp(double x) {
        if (x != x) return x;
        if (x > 709.78) return Double.POSITIVE_INFINITY;
        if (x < -745.0) return 0.0;
        double kd = Math.floor(x / LN2 + 0.5);
        double r = x - kd * LN2;
        double term = 1.0;
        double sum = 1.0;
        for (int i = 1; i < 25; i++) {
            term = term * r / i;
            sum += term;
        }
        int k = (int) kd;
        int n = k >= 0 ? k : -k;
        double base = k >= 0 ? 2.0 : 0.5;
        double scale = 1.0;
        while (n > 0) {
            if ((n & 1) != 0) scale *= base;
            base *= base;
            n >>= 1;
        }
        return sum * scale;
    }

    /** Natural logarithm; NaN for x < 0, -Infinity for 0. */
    static double log(double x) {
        if (x != x || x < 0) return Double.NaN;
        if (x == 0) return Double.NEGATIVE_INFINITY;
        if (x == Double.POSITIVE_INFINITY) return x;
        int k = 0;
        while (x >= 2.0) { x /= 2.0; k++; }
        while (x < 1.0) { x *= 2.0; k--; }
        if (x > 1.4142135623730951) { x /= 2.0; k++; }
        double z = (x - 1.0) / (x + 1.0);
        double z2 = z * z;
        double term = z;
        double sum = 0.0;
        for (int i = 1; i < 40; i += 2) {
            sum += term / i;
            term *= z2;
        }
        return 2.0 * sum + k * LN2;
    }

    static double pow(double a, double b) {
        if (b == 0) return 1.0;
        if (a != a || b != b) return Double.NaN;
        if (a == 0) return b > 0 ? 0.0 : Double.POSITIVE_INFINITY;
        if (b == 0.5 && a > 0) return Math.sqrt(a);
        if (b == Math.floor(b) && Math.abs(b) <= 2048) {
            long n = (long) Math.abs(b);
            double r = 1.0;
            double base = a;
            while (n > 0) {
                if ((n & 1) != 0) r *= base;
                base *= base;
                n >>= 1;
            }
            return b < 0 ? 1.0 / r : r;
        }
        if (a < 0) return Double.NaN;
        return exp(b * log(a));
    }

    static double atan(double x) {
        if (x != x) return x;
        boolean neg = x < 0;
        if (neg) x = -x;
        double r;
        if (x > 1e16) {
            r = PI / 2;
        } else {
            boolean inv = x > 1.0;
            if (inv) x = 1.0 / x;
            x = x / (1.0 + Math.sqrt(1.0 + x * x));       // atan(x) = 2 atan(x / (1 + sqrt(1 + x^2)))
            x = x / (1.0 + Math.sqrt(1.0 + x * x));
            double x2 = x * x;
            double term = x;
            double sgn = 1.0;
            double sum = 0.0;
            for (int i = 1; i < 40; i += 2) {
                sum += sgn * term / i;
                term *= x2;
                sgn = -sgn;
            }
            r = 4.0 * sum;
            if (inv) r = PI / 2 - r;
        }
        return neg ? -r : r;
    }

    static double asin(double x) {
        if (x > 1.0 || x < -1.0) return Double.NaN;
        if (x == 1.0) return PI / 2;
        if (x == -1.0) return -PI / 2;
        return atan(x / Math.sqrt(1.0 - x * x));
    }

    static double acos(double x) {
        if (x > 1.0 || x < -1.0) return Double.NaN;
        return PI / 2 - asin(x);
    }

    static double atan2(double y, double x) {
        if (x > 0) return atan(y / x);
        if (x < 0) return y >= 0 ? atan(y / x) + PI : atan(y / x) - PI;
        if (y > 0) return PI / 2;
        if (y < 0) return -PI / 2;
        return 0.0;
    }

    /** Round half to even, like Python's round(). */
    static double roundEven(double d) {
        double f = Math.floor(d);
        double diff = d - f;
        if (diff > 0.5) return f + 1.0;
        if (diff < 0.5) return f;
        return (f % 2.0 == 0.0) ? f : f + 1.0;
    }
}
