import java.io.InputStream;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.io.Connector;
import javax.microedition.io.HttpConnection;
import javax.microedition.rms.RecordStore;

/**
 * [3.1.1] Update notifications and the online library repository.
 *
 * The app reads a small plain-text feed (feed.php on the website):
 *   version=3.1.1  released=...  url=...  news=...  lib=id|name|version|author|description
 * "Push" on J2ME: phones cannot receive a server push from shared hosting, so PY2ME pulls
 * the feed at start-up (at most once a day, when enabled) and shows a notice when a newer
 * version or news is published. The feed address can be changed in Settings (a mirror on
 * GitHub Pages works when the host blocks non-browser clients).
 */
final class Online {
    /** Last swallowed I/O or storage error (kept for diagnostics; never shown). */
    static String lastError = null;

    private Online() { }

    static final String DEFAULT_FEED = "http://py2me.infinityfree.io/feed.php";
    /** [3.1.1] DASH proxy (Cloudflare Worker): target URL is appended, URL-encoded. */
    static final String DEFAULT_PROXY = "http://cf-proxy.ndukadavid70.workers.dev/?url=";
    static final int PROXY_OFF = 0, PROXY_AUTO = 1, PROXY_ALWAYS = 2;
    static String proxyUrl = DEFAULT_PROXY;
    static int proxyMode = PROXY_AUTO;   // auto = direct first, proxy when blocked / failing
    private static final String RMS = "py2me_net";

    static String feedUrl = DEFAULT_FEED;
    static boolean autoCheck = true;
    static long lastCheck = 0;
    static String lastSeen = "";

    // ------------------------------------------------------------------ settings

    static void load() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS, false);
            if (rs.getNumRecords() > 0) {
                String s = new String(rs.getRecord(1), "UTF-8");
                Vector p = split(s, '\n');
                if (p.size() > 0 && ((String) p.elementAt(0)).length() > 0) feedUrl = (String) p.elementAt(0);
                if (p.size() > 1) autoCheck = "1".equals(p.elementAt(1));
                if (p.size() > 2) lastCheck = Long.parseLong((String) p.elementAt(2));
                if (p.size() > 3) lastSeen = (String) p.elementAt(3);
                if (p.size() > 4 && ((String) p.elementAt(4)).length() > 0) proxyUrl = (String) p.elementAt(4);
                if (p.size() > 5) proxyMode = Integer.parseInt((String) p.elementAt(5));
            }
        } catch (Exception e) {
            lastError = e.toString();   // first run: defaults are used
        } finally {
            if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) { lastError = e.toString(); }
        }
    }

    static void save() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(RMS, true);
            byte[] d = (feedUrl + "\n" + (autoCheck ? "1" : "0") + "\n" + lastCheck + "\n" + lastSeen
                + "\n" + proxyUrl + "\n" + proxyMode).getBytes("UTF-8");
            if (rs.getNumRecords() == 0) rs.addRecord(d, 0, d.length);
            else rs.setRecord(1, d, 0, d.length);
        } catch (Exception e) {
            lastError = e.toString();   // settings not persisted
        } finally {
            if (rs != null) try { rs.closeRecordStore(); } catch (Exception e) { lastError = e.toString(); }
        }
    }

    // ------------------------------------------------------------------ HTTP

    /** Answer of an HTTP request. */
    static final class Resp {
        int status;
        byte[] body;
        String type = "";
        boolean viaProxy;

        String text() { return FileManager.decodeText(body); }
    }

    /** GET a URL as text (feed, libraries). Throws with a readable message. */
    static String get(String url) throws Exception {
        Resp r = request("GET", url, null, null, null);
        if (r.status != 200) throw new Exception("HTTP " + r.status);
        String s = r.text();
        if (looksLikeBotCheck(s)) {
            throw new Exception("the server answered with a browser check page. Set Settings > Proxy to Always.");
        }
        return s;
    }

    /**
     * [3.1.1] HTTP request with the proxy rules: OFF = direct only; ALWAYS = through the proxy;
     * AUTO = direct first, then through the proxy when the direct request fails (no route,
     * TLS not supported by the phone, HTTP error) or returns an anti-bot JavaScript page.
     * https URLs go through the proxy in AUTO mode too, because most J2ME phones cannot
     * open modern TLS sites.
     */
    static Resp request(String method, String url, byte[] body, String ctype, java.util.Hashtable headers) throws Exception {
        if (!url.startsWith("http://") && !url.startsWith("https://")) throw new Exception("only http:// and https:// URLs");
        boolean https = url.startsWith("https://");
        if (proxyMode == PROXY_ALWAYS || (proxyMode == PROXY_AUTO && https)) {
            Resp r = raw(method, proxied(url), body, ctype, headers, 3);
            r.viaProxy = true;
            return r;
        }
        Exception first;
        try {
            Resp r = raw(method, url, body, ctype, headers, 3);
            if (proxyMode == PROXY_OFF) return r;
            if (r.status < 400 && !(r.type.indexOf("html") >= 0 && looksLikeBotCheck(r.text()))) return r;
            first = new Exception("HTTP " + r.status);
        } catch (Exception e) {
            if (proxyMode == PROXY_OFF) throw e;
            first = e;
        }
        try {
            Resp r = raw(method, proxied(url), body, ctype, headers, 3);
            r.viaProxy = true;
            return r;
        } catch (Exception e) {
            throw new Exception(first.getMessage() + " (proxy: " + e.getMessage() + ")");
        }
    }

    static String proxied(String url) {
        return proxyUrl + urlEncode(url);
    }

    static boolean looksLikeBotCheck(String s) {
        String l = s.length() > 3000 ? s.substring(0, 3000).toLowerCase() : s.toLowerCase();
        return l.indexOf("aes.js") >= 0 || l.indexOf("__test=") >= 0 || l.indexOf("checking your browser") >= 0
            || l.indexOf("enable javascript") >= 0 || l.indexOf("cf-chl") >= 0;
    }

    private static Resp raw(String method, String url, byte[] body, String ctype, java.util.Hashtable headers, int redirects) throws Exception {
        HttpConnection c = null;
        InputStream in = null;
        java.io.OutputStream out = null;
        try {
            c = (HttpConnection) Connector.open(url);
            c.setRequestMethod(body != null || "POST".equals(method) ? HttpConnection.POST : HttpConnection.GET);
            c.setRequestProperty("User-Agent", "PY2ME/" + PythonIDE.VERSION + " (J2ME; Opera Mini compatible)");
            c.setRequestProperty("Accept", "*/*");
            if (headers != null) {
                java.util.Enumeration e = headers.keys();
                while (e.hasMoreElements()) {
                    String k = (String) e.nextElement();
                    c.setRequestProperty(k, (String) headers.get(k));
                }
            }
            if (body != null) {
                c.setRequestProperty("Content-Type", ctype != null ? ctype : "application/x-www-form-urlencoded");
                c.setRequestProperty("Content-Length", Integer.toString(body.length));
                out = c.openOutputStream();
                out.write(body);
                out.flush();
            }
            Resp r = new Resp();
            r.status = c.getResponseCode();
            String loc = c.getHeaderField("Location");
            if (r.status >= 300 && r.status < 400 && loc != null && redirects > 0) {
                if (loc.startsWith("/")) {
                    int s = url.indexOf('/', url.indexOf("//") + 2);
                    loc = (s > 0 ? url.substring(0, s) : url) + loc;
                }
                return raw(r.status == 307 || r.status == 308 ? method : "GET", loc, r.status == 307 || r.status == 308 ? body : null, ctype, headers, redirects - 1);
            }
            r.type = c.getType() == null ? "" : c.getType().toLowerCase();
            in = c.openInputStream();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
                if (bo.size() > MAX_BODY) break;
            }
            r.body = bo.toByteArray();
            return r;
        } finally {
            if (out != null) try { out.close(); } catch (Exception e) { lastError = e.toString(); }
            if (in != null) try { in.close(); } catch (Exception e) { lastError = e.toString(); }
            if (c != null) try { c.close(); } catch (Exception e) { lastError = e.toString(); }
        }
    }

    static final int MAX_BODY = 256 * 1024;

    /** application/x-www-form-urlencoded encoding of UTF-8 text. */
    static String urlEncode(String s) {
        StringBuffer sb = new StringBuffer();
        byte[] b;
        try { b = s.getBytes("UTF-8"); } catch (Exception e) { b = s.getBytes(); }
        String hex = "0123456789ABCDEF";
        for (int i = 0; i < b.length; i++) {
            int c = b[i] & 255;
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.' || c == '~') {
                sb.append((char) c);
            } else {
                sb.append('%').append(hex.charAt(c >> 4)).append(hex.charAt(c & 15));
            }
        }
        return sb.toString();
    }

    /**
     * [3.1.1] HTML page -> readable text: drops script/style/head, turns block tags into
     * line breaks, links into "text [url]", decodes the common entities.
     */
    static synchronized String htmlToText(String h) {
        StringBuffer out = new StringBuffer(h.length() / 2);
        String low = h.toLowerCase();
        int n = h.length();
        int i = 0;
        while (i < n) {
            char c = h.charAt(i);
            if (c == '<') {
                int end = h.indexOf('>', i);
                if (end < 0) break;
                String tag = low.substring(i + 1, end).trim();
                String name = tag;
                int sp = 0;
                while (sp < name.length() && name.charAt(sp) != ' ' && name.charAt(sp) != '/' && name.charAt(sp) != '\t' && name.charAt(sp) != '\n') sp++;
                if (name.startsWith("/")) { name = name.substring(1); sp = name.length(); for (int k = 0; k < name.length(); k++) if (name.charAt(k) == ' ') { sp = k; break; } }
                name = name.substring(0, Math.min(sp, name.length()));
                if (name.equals("script") || name.equals("style") || name.equals("head") || name.equals("noscript")) {
                    if (!tag.startsWith("/")) {
                        int close = low.indexOf("</" + name, end);
                        i = close < 0 ? n : low.indexOf('>', close) + 1;
                        if (i <= 0) i = n;
                        continue;
                    }
                }
                if (name.equals("br") || name.equals("p") || name.equals("div") || name.equals("li") || name.equals("tr")
                        || name.equals("h1") || name.equals("h2") || name.equals("h3") || name.equals("h4") || name.equals("title")
                        || name.equals("table") || name.equals("ul") || name.equals("ol") || name.equals("hr") || name.equals("pre")) {
                    if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                    if (name.equals("li") && !tag.startsWith("/")) out.append("- ");
                } else if (name.equals("td") || name.equals("th")) {
                    out.append(' ');
                } else if (name.equals("a") && !tag.startsWith("/")) {
                    int hp = tag.indexOf("href=");
                    if (hp >= 0) {
                        String rest = h.substring(i + 1 + hp + 5, end).trim();
                        char q = rest.length() > 0 ? rest.charAt(0) : ' ';
                        int stop = (q == '"' || q == '\'') ? rest.indexOf(q, 1) : rest.indexOf(' ');
                        String href = (q == '"' || q == '\'') ? rest.substring(1, stop < 0 ? rest.length() : stop) : rest.substring(0, stop < 0 ? rest.length() : stop);
                        pendingHref = href;
                    }
                } else if (name.equals("a") && pendingHref != null) {
                    if (!pendingHref.startsWith("#") && !pendingHref.startsWith("javascript")) out.append(" [").append(pendingHref).append(']');
                    pendingHref = null;
                }
                i = end + 1;
                continue;
            }
            if (c == '&') {
                int semi = h.indexOf(';', i);
                if (semi > i && semi - i < 10) {
                    String ent = h.substring(i + 1, semi);
                    String rep = entity(ent);
                    if (rep != null) { out.append(rep); i = semi + 1; continue; }
                }
            }
            if (c == '\r' || c == '\t' || c == '\n') c = ' ';
            if (c == ' ' && (out.length() == 0 || out.charAt(out.length() - 1) == ' ' || out.charAt(out.length() - 1) == '\n')) { i++; continue; }
            out.append(c);
            i++;
        }
        pendingHref = null;
        // collapse 3+ blank lines
        String s = out.toString().trim();
        StringBuffer t = new StringBuffer(s.length());
        int nl = 0;
        for (int k = 0; k < s.length(); k++) {
            char d = s.charAt(k);
            if (d == '\n') { if (++nl > 2) continue; } else nl = 0;
            t.append(d);
        }
        return t.toString();
    }

    private static String pendingHref;

    private static String entity(String e) {
        if (e.equals("amp")) return "&";
        if (e.equals("lt")) return "<";
        if (e.equals("gt")) return ">";
        if (e.equals("quot")) return "\"";
        if (e.equals("apos") || e.equals("#39")) return "'";
        if (e.equals("nbsp")) return " ";
        if (e.equals("copy")) return "(c)";
        if (e.equals("hellip")) return "...";
        if (e.equals("mdash") || e.equals("ndash")) return "-";
        if (e.startsWith("#")) {
            try {
                int v = (e.length() > 1 && (e.charAt(1) == 'x' || e.charAt(1) == 'X'))
                    ? Integer.parseInt(e.substring(2), 16) : Integer.parseInt(e.substring(1));
                if (v > 0 && v < 0xFFFF) return String.valueOf((char) v);
            } catch (Exception x) {
                return null;
            }
        }
        return null;
    }

    /** Parsed feed: key -> value (first one), "news" and "lib" lines in Vectors. */
    static Hashtable fetchFeed() throws Exception {
        String sep = feedUrl.indexOf('?') >= 0 ? "&" : "?";
        String txt = get(feedUrl + sep + "v=" + PythonIDE.VERSION);
        Hashtable h = new Hashtable();
        Vector news = new Vector();
        Vector libs = new Vector();
        Vector apps = new Vector();
        Vector lines = split(txt, '\n');
        for (int i = 0; i < lines.size(); i++) {
            String l = ((String) lines.elementAt(i)).trim();
            int eq = l.indexOf('=');
            if (eq <= 0) continue;
            String k = l.substring(0, eq);
            String v = l.substring(eq + 1);
            if (k.equals("news")) news.addElement(v);
            else if (k.equals("lib")) libs.addElement(v);
            else if (k.equals("app")) apps.addElement(v);
            else if (h.get(k) == null) h.put(k, v);
        }
        h.put("_news", news);
        h.put("_libs", libs);
        h.put("_apps", apps);
        if (h.get("version") == null) throw new Exception("not a PY2ME feed");
        return h;
    }

    /** 1 when a is a newer version than b ("3.1.10" > "3.1.9"). */
    static int compare(String a, String b) {
        Vector x = split(a.trim(), '.');
        Vector y = split(b.trim(), '.');
        for (int i = 0; i < Math.max(x.size(), y.size()); i++) {
            int p = i < x.size() ? num((String) x.elementAt(i)) : 0;
            int q = i < y.size() ? num((String) y.elementAt(i)) : 0;
            if (p != q) return p > q ? 1 : -1;
        }
        return 0;
    }

    private static int num(String s) {
        int v = 0;
        for (int i = 0; i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9'; i++) v = v * 10 + (s.charAt(i) - '0');
        return v;
    }

    /** Text shown to the user for a feed. */
    static String describe(Hashtable f) {
        String v = (String) f.get("version");
        StringBuffer sb = new StringBuffer();
        if (compare(v, PythonIDE.FULL_VERSION) > 0) {
            sb.append("NEW VERSION ").append(v).append(" is available (you have ").append(PythonIDE.FULL_VERSION).append(").\n");
            if (f.get("released") != null) sb.append("Released: ").append(f.get("released")).append('\n');
            if (f.get("url") != null) sb.append("Get it: ").append(f.get("url")).append('\n');
        } else {
            sb.append("PY2ME ").append(PythonIDE.FULL_VERSION).append(" is up to date.\n");
        }
        Vector news = (Vector) f.get("_news");
        if (news.size() > 0) {
            sb.append("\nNEWS\n");
            for (int i = 0; i < news.size(); i++) sb.append("- ").append(news.elementAt(i)).append('\n');
        }
        return sb.toString();
    }

    /** Which subset of a library the app downloads: the PY2ME (phone) subset. */
    static final String libTarget = "py2me";

    /**
     * "id|name|version|author|description|url|targets|requires" -> array of 8.
     * targets = subsets offered ("py2me"), requires = other libraries it imports.
     */
    static String[] lib(String line) {
        Vector p = split(line, '|');
        String[] a = new String[8];
        for (int i = 0; i < 8; i++) a[i] = i < p.size() ? ((String) p.elementAt(i)).trim() : "";
        return a;
    }

    /** [3.1.1] "id|name|version|author|type|description|url" (Py2Runner catalogue) -> array of 7. */
    static String[] app(String line) {
        Vector p = split(line, '|');
        String[] a = new String[7];
        for (int i = 0; i < 7; i++) a[i] = i < p.size() ? ((String) p.elementAt(i)).trim() : "";
        return a;
    }

    /** Address of the subset of a library for the chosen target. */
    static String libSubsetUrl(String[] lib) {
        String u = lib[5].length() > 0 ? lib[5] : libUrl(lib[0]);
        return u + (u.indexOf('?') >= 0 ? "&" : "?") + "t=" + urlEncode(libTarget);
    }

    /** Raw source of a repository library. */
    static String libUrl(String id) {
        String base = feedUrl;
        int q = base.indexOf('?');
        if (q >= 0) base = base.substring(0, q);
        int slash = base.lastIndexOf('/');
        return base.substring(0, slash + 1) + "libs.php?raw=" + id;
    }

    static Vector split(String s, char c) {
        Vector v = new Vector();
        int st = 0;
        for (int i = 0; i <= s.length(); i++) {
            if (i == s.length() || s.charAt(i) == c) {
                String part = s.substring(st, i);
                if (part.endsWith("\r")) part = part.substring(0, part.length() - 1);
                v.addElement(part);
                st = i + 1;
            }
        }
        return v;
    }
}
