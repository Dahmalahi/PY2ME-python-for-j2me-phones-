import java.util.Vector;

/**
 * [3.1.1] PY2ME 3D: a small software 3D engine (no M3G / JSR-184 needed, runs on any MIDP 2 phone).
 *
 * Coordinates: X to the right, Y up, Z toward the viewer (right-handed). The camera looks at a
 * target point. Meshes are triangles listed counter-clockwise when seen from outside. Rendering:
 * wireframe, or flat-shaded solid faces (one directional light), sorted far to near. No textures.
 * Limits (phones are slow): 3000 visible triangles per frame, 4000 faces per mesh.
 */
final class Soft3D {

    static final int MAX_TRIS = 3000;
    static final int MAX_FACES = 4000;

    /** One object of the scene. */
    static final class Obj {
        float[] vx, vy, vz;           // local vertices
        int[] tri;                    // 3 indices per triangle
        float px, py, pz;             // position
        float rx, ry, rz;             // rotation in degrees (applied X, then Y, then Z)
        float sx = 1, sy = 1, sz = 1; // scale
        int color = 0xCCCCCC;
        boolean visible = true;
        boolean twoSided = false;
        float[] lines;
        // [3.1.2] texture: image id, its pixels, and a texture coordinate pair per triangle corner
        int tex = -1;
        int[] texPx;
        int texW, texH;
        float[] uv;                   // 2 floats (u, v in 0..1) per entry of tri
    }

    private final Vector objs = new Vector();
    float ex = 0, ey = 0, ez = 5, tx = 0, ty = 0, tz = 0;   // eye and target
    float fov = 60;
    float lx = -0.4f, ly = 0.8f, lz = 0.6f;                 // direction TOWARD the light
    float near = 0.1f;
    boolean axes = false;
    float axesLen = 1;

    // projected triangles of the last render
    private int[] sx = new int[MAX_TRIS * 3], sy = new int[MAX_TRIS * 3];
    private int[] depth = new int[MAX_TRIS];
    private int[] col = new int[MAX_TRIS];
    private int[] order = new int[MAX_TRIS];

    // ------------------------------------------------------------------ scene

    void reset() {
        objs.removeAllElements();
        ex = 0; ey = 0; ez = 5; tx = 0; ty = 0; tz = 0;
        fov = 60;
        lx = -0.4f; ly = 0.8f; lz = 0.6f;
        axes = false;
    }

    int add(Obj o) {
        for (int i = 0; i < objs.size(); i++) {
            if (objs.elementAt(i) == null) { objs.setElementAt(o, i); return i; }
        }
        objs.addElement(o);
        return objs.size() - 1;
    }

    Obj get(int id) {
        if (id < 0 || id >= objs.size() || objs.elementAt(id) == null) return null;
        return (Obj) objs.elementAt(id);
    }

    void remove(int id) {
        if (id >= 0 && id < objs.size()) objs.setElementAt(null, id);
    }

    // ------------------------------------------------------------------ primitives

    private static Obj mesh(float[] v, int[] t) {
        Obj o = new Obj();
        int n = v.length / 3;
        o.vx = new float[n]; o.vy = new float[n]; o.vz = new float[n];
        for (int i = 0; i < n; i++) { o.vx[i] = v[i * 3]; o.vy[i] = v[i * 3 + 1]; o.vz[i] = v[i * 3 + 2]; }
        o.tri = t;
        return o;
    }

    static Obj box(float w, float h, float d) {
        float a = w / 2, b = h / 2, c = d / 2;
        float[] v = { -a, -b, -c,  a, -b, -c,  a, b, -c,  -a, b, -c,  -a, -b, c,  a, -b, c,  a, b, c,  -a, b, c };
        int[] t = { 4, 5, 6, 4, 6, 7,   1, 0, 3, 1, 3, 2,   1, 2, 6, 1, 6, 5,
                    0, 4, 7, 0, 7, 3,   3, 7, 6, 3, 6, 2,   0, 1, 5, 0, 5, 4 };
        Obj o = mesh(v, t);
        float[] q = { 0, 1, 1, 1, 1, 0,   0, 1, 1, 0, 0, 0 };                  // every face shows the whole texture
        o.uv = new float[72];
        for (int f = 0; f < 6; f++) System.arraycopy(q, 0, o.uv, f * 12, 12);
        return o;
    }

    static Obj pyramid(float base, float h) {
        float a = base / 2, y0 = -h / 2, y1 = h / 2;
        float[] v = { -a, y0, -a,  a, y0, -a,  a, y0, a,  -a, y0, a,  0, y1, 0 };
        int[] t = { 0, 1, 2, 0, 2, 3,   3, 2, 4,   2, 1, 4,   1, 0, 4,   0, 3, 4 };
        Obj o = mesh(v, t);
        o.uv = new float[] { 0, 0, 1, 0, 1, 1,   0, 0, 1, 1, 0, 1,
                             0, 1, 1, 1, 0.5f, 0,   0, 1, 1, 1, 0.5f, 0,   0, 1, 1, 1, 0.5f, 0,   0, 1, 1, 1, 0.5f, 0 };
        return o;
    }

    static Obj plane(float w, float d) {
        float a = w / 2, c = d / 2;
        float[] v = { -a, 0, -c,  -a, 0, c,  a, 0, c,  a, 0, -c };
        Obj o = mesh(v, new int[] { 0, 1, 2, 0, 2, 3 });
        o.twoSided = true;
        o.uv = new float[] { 0, 0, 0, 1, 1, 1,   0, 0, 1, 1, 1, 0 };
        return o;
    }

    static Obj sphere(float r, int n) {
        if (n < 4) n = 4;
        if (n > 16) n = 16;
        int lon = n * 2;
        float[] v = new float[(n + 1) * lon * 3];
        int k = 0;
        for (int i = 0; i <= n; i++) {
            double th = Math.PI * i / n;
            for (int j = 0; j < lon; j++) {
                double ph = 2 * Math.PI * j / lon;
                v[k++] = (float) (r * Math.sin(th) * Math.cos(ph));
                v[k++] = (float) (r * Math.cos(th));
                v[k++] = (float) (r * Math.sin(th) * Math.sin(ph));
            }
        }
        int[] t = new int[n * lon * 6];
        float[] uv = new float[t.length * 2];
        int q = 0, w = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < lon; j++) {
                int j1 = (j + 1) % lon;
                int p00 = i * lon + j, p01 = i * lon + j1, p10 = (i + 1) * lon + j, p11 = (i + 1) * lon + j1;
                float u0 = j / (float) lon, u1 = (j + 1) / (float) lon, v0 = i / (float) n, v1 = (i + 1) / (float) n;
                t[q++] = p00; t[q++] = p01; t[q++] = p10;
                uv[w++] = u0; uv[w++] = v0; uv[w++] = u1; uv[w++] = v0; uv[w++] = u0; uv[w++] = v1;
                t[q++] = p01; t[q++] = p11; t[q++] = p10;
                uv[w++] = u1; uv[w++] = v0; uv[w++] = u1; uv[w++] = v1; uv[w++] = u0; uv[w++] = v1;
            }
        }
        Obj o = mesh(v, t);
        o.uv = uv;
        return o;
    }

    static Obj cylinder(float r, float h, int n) {
        if (n < 3) n = 3;
        if (n > 32) n = 32;
        float[] v = new float[(n * 2 + 2) * 3];
        int k = 0;
        for (int j = 0; j < n; j++) {                       // bottom ring 0..n-1
            double ph = 2 * Math.PI * j / n;
            v[k++] = (float) (r * Math.cos(ph)); v[k++] = -h / 2; v[k++] = (float) (r * Math.sin(ph));
        }
        for (int j = 0; j < n; j++) {                       // top ring n..2n-1
            double ph = 2 * Math.PI * j / n;
            v[k++] = (float) (r * Math.cos(ph)); v[k++] = h / 2; v[k++] = (float) (r * Math.sin(ph));
        }
        v[k++] = 0; v[k++] = -h / 2; v[k++] = 0;            // bottom centre 2n
        v[k++] = 0; v[k++] = h / 2; v[k++] = 0;             // top centre 2n+1
        int[] t = new int[n * 12];
        float[] uv = new float[t.length * 2];
        int q = 0, w = 0;
        for (int j = 0; j < n; j++) {
            int j1 = (j + 1) % n;
            float u0 = j / (float) n, u1 = (j + 1) / (float) n;
            float c0 = (float) Math.cos(2 * Math.PI * j / n) * 0.5f + 0.5f, s0 = (float) Math.sin(2 * Math.PI * j / n) * 0.5f + 0.5f;
            float c1 = (float) Math.cos(2 * Math.PI * (j + 1) / n) * 0.5f + 0.5f, s1 = (float) Math.sin(2 * Math.PI * (j + 1) / n) * 0.5f + 0.5f;
            t[q++] = j; t[q++] = n + j; t[q++] = n + j1;
            uv[w++] = u0; uv[w++] = 1; uv[w++] = u0; uv[w++] = 0; uv[w++] = u1; uv[w++] = 0;
            t[q++] = j; t[q++] = n + j1; t[q++] = j1;
            uv[w++] = u0; uv[w++] = 1; uv[w++] = u1; uv[w++] = 0; uv[w++] = u1; uv[w++] = 1;
            t[q++] = 2 * n + 1; t[q++] = n + j1; t[q++] = n + j;      // top cap
            uv[w++] = 0.5f; uv[w++] = 0.5f; uv[w++] = c1; uv[w++] = s1; uv[w++] = c0; uv[w++] = s0;
            t[q++] = 2 * n; t[q++] = j; t[q++] = j1;                  // bottom cap
            uv[w++] = 0.5f; uv[w++] = 0.5f; uv[w++] = c0; uv[w++] = s0; uv[w++] = c1; uv[w++] = s1;
        }
        Obj o = mesh(v, t);
        o.uv = uv;
        return o;
    }

    /** Mesh from vertex and face lists; faces with 4+ corners are split into triangles. */
    static Obj fromLists(float[] v, Vector faces) {
        return fromLists(v, faces, null, null, null);
    }

    /**
     * [3.1.2] With texture coordinates: vertexUv = 2 floats per vertex (or null); or faceUv = per face the
     * indices into vtTable (OBJ "vt" lines, 2 floats each). Without any, uv stays null (auto mapping later).
     */
    static Obj fromLists(float[] v, Vector faces, float[] vertexUv, Vector faceUv, float[] vtTable) {
        Vector t = new Vector();
        Vector uvs = new Vector();
        int nv = v.length / 3;
        for (int i = 0; i < faces.size() && t.size() < MAX_FACES * 3; i++) {
            int[] f = (int[]) faces.elementAt(i);
            int[] fu = faceUv == null ? null : (int[]) faceUv.elementAt(i);
            for (int k = 1; k + 1 < f.length; k++) {
                int[] corner = { 0, k, k + 1 };
                for (int c = 0; c < 3; c++) {
                    int vi = f[corner[c]];
                    t.addElement(new Integer(vi));
                    float u = 0, w = 0;
                    if (vertexUv != null && vi >= 0 && vi < nv) { u = vertexUv[vi * 2]; w = vertexUv[vi * 2 + 1]; }
                    else if (fu != null && fu[corner[c]] >= 0 && fu[corner[c]] * 2 + 1 < vtTable.length) {
                        u = vtTable[fu[corner[c]] * 2];
                        w = vtTable[fu[corner[c]] * 2 + 1];
                    }
                    uvs.addElement(new Float(u));
                    uvs.addElement(new Float(w));
                }
            }
        }
        int[] tri = new int[t.size()];
        for (int i = 0; i < tri.length; i++) {
            tri[i] = ((Integer) t.elementAt(i)).intValue();
            if (tri[i] < 0 || tri[i] >= nv) throw new IllegalArgumentException("face uses vertex " + tri[i] + " but there are only " + nv);
        }
        Obj o = mesh(v, tri);
        if (vertexUv != null || faceUv != null) {
            o.uv = new float[uvs.size()];
            for (int i = 0; i < o.uv.length; i++) o.uv[i] = ((Float) uvs.elementAt(i)).floatValue();
        }
        return o;
    }

    /** Planar texture coordinates from the bounding box (x, y) when a mesh has none. */
    void autoUv(Obj o) {
        if (o.uv != null) return;
        float minx = 1e30f, maxx = -1e30f, miny = 1e30f, maxy = -1e30f;
        for (int i = 0; i < o.vx.length; i++) {
            minx = Math.min(minx, o.vx[i]); maxx = Math.max(maxx, o.vx[i]);
            miny = Math.min(miny, o.vy[i]); maxy = Math.max(maxy, o.vy[i]);
        }
        float dx = maxx - minx < 1e-6f ? 1 : maxx - minx, dy = maxy - miny < 1e-6f ? 1 : maxy - miny;
        o.uv = new float[o.tri.length * 2];
        for (int i = 0; i < o.tri.length; i++) {
            o.uv[i * 2] = (o.vx[o.tri[i]] - minx) / dx;
            o.uv[i * 2 + 1] = 1 - (o.vy[o.tri[i]] - miny) / dy;
        }
    }

    /** Wavefront .obj text: "v x y z" and "f a b c ..." lines (a, a/b, a/b/c, negative indices). */
    static Obj parseObj(String text) {
        Vector verts = new Vector();
        Vector faces = new Vector();
        Vector vts = new Vector();
        Vector faceUv = new Vector();
        boolean anyUv = false;
        int p = 0;
        int n = text.length();
        while (p < n) {
            int e = text.indexOf('\n', p);
            if (e < 0) e = n;
            String l = text.substring(p, e).trim();
            p = e + 1;
            if (l.startsWith("v ")) {
                Vector w = Online.split(collapse(l.substring(2)), ' ');
                if (w.size() >= 3) {
                    try {
                        verts.addElement(new float[] { Float.parseFloat((String) w.elementAt(0)),
                            Float.parseFloat((String) w.elementAt(1)), Float.parseFloat((String) w.elementAt(2)) });
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException("bad vertex line: " + l);
                    }
                }
            } else if (l.startsWith("vt ")) {
                Vector w = Online.split(collapse(l.substring(3)), ' ');
                try {
                    vts.addElement(new float[] { Float.parseFloat((String) w.elementAt(0)),
                        1 - Float.parseFloat((String) w.elementAt(w.size() > 1 ? 1 : 0)) });     // OBJ v points up, texture rows go down
                } catch (RuntimeException ex) {
                    vts.addElement(new float[] { 0, 0 });
                }
            } else if (l.startsWith("f ")) {
                Vector w = Online.split(collapse(l.substring(2)), ' ');
                int[] f = new int[w.size()];
                int[] fu = new int[w.size()];
                for (int i = 0; i < f.length; i++) {
                    String s = (String) w.elementAt(i);
                    int sl = s.indexOf('/');
                    String vs = sl >= 0 ? s.substring(0, sl) : s;
                    int idx = Integer.parseInt(vs);
                    f[i] = idx > 0 ? idx - 1 : verts.size() + idx;
                    fu[i] = -1;
                    if (sl >= 0) {
                        int sl2 = s.indexOf('/', sl + 1);
                        String ts = sl2 >= 0 ? s.substring(sl + 1, sl2) : s.substring(sl + 1);
                        if (ts.length() > 0) {
                            int ti = Integer.parseInt(ts);
                            fu[i] = ti > 0 ? ti - 1 : vts.size() + ti;
                            anyUv = true;
                        }
                    }
                }
                if (f.length >= 3) { faces.addElement(f); faceUv.addElement(fu); }
            }
        }
        if (verts.size() == 0) throw new IllegalArgumentException("no vertices in the .obj file");
        float[] v = new float[verts.size() * 3];
        for (int i = 0; i < verts.size(); i++) {
            float[] a = (float[]) verts.elementAt(i);
            v[i * 3] = a[0]; v[i * 3 + 1] = a[1]; v[i * 3 + 2] = a[2];
        }
        if (anyUv && vts.size() > 0) {
            float[] vt = new float[vts.size() * 2];
            for (int i = 0; i < vts.size(); i++) {
                float[] a = (float[]) vts.elementAt(i);
                vt[i * 2] = a[0]; vt[i * 2 + 1] = a[1];
            }
            return fromLists(v, faces, null, faceUv, vt);
        }
        return fromLists(v, faces);
    }

    private static String collapse(String s) {
        StringBuffer sb = new StringBuffer();
        boolean sp = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ' || c == '\t' || c == '\r') { sp = sb.length() > 0; continue; }
            if (sp) { sb.append(' '); sp = false; }
            sb.append(c);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ rendering

    private static float[] cross(float ax, float ay, float az, float bx, float by, float bz) {
        return new float[] { ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx };
    }

    private static float len(float x, float y, float z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    /**
     * Draws the scene on `g` (screen or off-screen image). mode 0 = wireframe, 1 = solid,
     * 2 = solid with edges. @return number of triangles drawn.
     */
    int render(PythonInterpreter.GfxHost g, int mode) {
        int w = g.width(), h = g.height();
        // camera basis
        float fx = tx - ex, fy = ty - ey, fz = tz - ez;
        float fl = len(fx, fy, fz);
        if (fl < 1e-6f) { fx = 0; fy = 0; fz = -1; fl = 1; }
        fx /= fl; fy /= fl; fz /= fl;
        float[] r = cross(fx, fy, fz, 0, 1, 0);
        float rl = len(r[0], r[1], r[2]);
        if (rl < 1e-4f) { r = new float[] { 1, 0, 0 }; rl = 1; }              // looking straight up/down
        float rx = r[0] / rl, ry = r[1] / rl, rz = r[2] / rl;
        float[] u = cross(rx, ry, rz, fx, fy, fz);
        float ux = u[0], uy = u[1], uz = u[2];
        float focal = (Math.min(w, h) / 2f) / (float) Math.tan(Math.toRadians(fov / 2));
        float hw = w / 2f, hh = h / 2f;
        float ll = len(lx, ly, lz);
        float Lx = lx / ll, Ly = ly / ll, Lz = lz / ll;

        // [3.1.2] textured scene? then every triangle goes through the pixel rasteriser
        boolean textured = false;
        if (mode != 0) {
            for (int oi = 0; oi < objs.size(); oi++) {
                Obj o = (Obj) objs.elementAt(oi);
                if (o != null && o.visible && o.texPx != null) { textured = true; break; }
            }
        }

        int nt = 0;
        for (int oi = 0; oi < objs.size(); oi++) {
            Obj o = (Obj) objs.elementAt(oi);
            if (o == null || !o.visible) continue;
            if (o.lines != null) continue;
            int nv = o.vx.length;
            float cxr = (float) Math.cos(Math.toRadians(o.rx)), sxr = (float) Math.sin(Math.toRadians(o.rx));
            float cyr = (float) Math.cos(Math.toRadians(o.ry)), syr = (float) Math.sin(Math.toRadians(o.ry));
            float czr = (float) Math.cos(Math.toRadians(o.rz)), szr = (float) Math.sin(Math.toRadians(o.rz));
            float[] wx = new float[nv], wy = new float[nv], wz = new float[nv];
            float[] cz = new float[nv];
            int[] px = new int[nv], py = new int[nv];
            for (int i = 0; i < nv; i++) {
                float x = o.vx[i] * o.sx, y = o.vy[i] * o.sy, z = o.vz[i] * o.sz;
                float y1 = y * cxr - z * sxr, z1 = y * sxr + z * cxr; y = y1; z = z1;           // X
                float x2 = x * cyr + z * syr, z2 = -x * syr + z * cyr; x = x2; z = z2;          // Y
                float x3 = x * czr - y * szr, y3 = x * szr + y * czr; x = x3; y = y3;           // Z
                x += o.px; y += o.py; z += o.pz;
                wx[i] = x; wy[i] = y; wz[i] = z;
                float dx = x - ex, dy = y - ey, dz = z - ez;
                float cx = dx * rx + dy * ry + dz * rz;
                float cy = dx * ux + dy * uy + dz * uz;
                float cd = dx * fx + dy * fy + dz * fz;
                cz[i] = cd;
                if (cd > near) {
                    px[i] = (int) (hw + cx / cd * focal);
                    py[i] = (int) (hh - cy / cd * focal);
                }
            }
            int base = o.color;
            int br = (base >> 16) & 255, bg = (base >> 8) & 255, bb = base & 255;
            boolean useTex = textured && o.texPx != null && o.uv != null;
            for (int t = 0; t + 2 < o.tri.length && nt < MAX_TRIS; t += 3) {
                int a = o.tri[t], b = o.tri[t + 1], c = o.tri[t + 2];
                if (cz[a] <= near || cz[b] <= near || cz[c] <= near) continue;          // simple near clipping
                float[] n = cross(wx[b] - wx[a], wy[b] - wy[a], wz[b] - wz[a], wx[c] - wx[a], wy[c] - wy[a], wz[c] - wz[a]);
                float nl = len(n[0], n[1], n[2]);
                if (nl < 1e-9f) continue;
                float nx = n[0] / nl, ny = n[1] / nl, nz = n[2] / nl;
                float facing = nx * (ex - wx[a]) + ny * (ey - wy[a]) + nz * (ez - wz[a]);
                if (facing < 0) {
                    if (!o.twoSided) continue;                                          // back face
                    nx = -nx; ny = -ny; nz = -nz;
                }
                float lit = nx * Lx + ny * Ly + nz * Lz;
                if (lit < 0) lit = 0;
                float k = 0.25f + 0.75f * lit;
                int rr = (int) (br * k), gg = (int) (bg * k), b2 = (int) (bb * k);
                col[nt] = (Math.min(rr, 255) << 16) | (Math.min(gg, 255) << 8) | Math.min(b2, 255);
                if (mode == 0) col[nt] = base;
                shade[nt] = (int) (k * 256);
                sx[nt * 3] = px[a]; sy[nt * 3] = py[a];
                sx[nt * 3 + 1] = px[b]; sy[nt * 3 + 1] = py[b];
                sx[nt * 3 + 2] = px[c]; sy[nt * 3 + 2] = py[c];
                depth[nt] = (int) ((cz[a] + cz[b] + cz[c]) * 100);
                if (useTex) {
                    texOf[nt] = o;
                    float tw1 = (o.texW - 1) * 65536f, th1 = (o.texH - 1) * 65536f;
                    for (int q = 0; q < 3; q++) {
                        tu[nt * 3 + q] = (int) (o.uv[(t + q) * 2] * tw1);
                        tv[nt * 3 + q] = (int) (o.uv[(t + q) * 2 + 1] * th1);
                    }
                } else {
                    texOf[nt] = null;
                }
                nt++;
            }
        }
        // painter's algorithm: far to near (shell sort of indices)
        for (int i = 0; i < nt; i++) order[i] = i;
        for (int gap = nt / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < nt; i++) {
                int tmp = order[i];
                int j = i;
                while (j >= gap && depth[order[j - gap]] < depth[tmp]) { order[j] = order[j - gap]; j -= gap; }
                order[j] = tmp;
            }
        }
        if (textured) {
            if (fb == null || fb.length != w * h) fb = new int[w * h];
            else for (int i = 0; i < fb.length; i++) fb[i] = 0;
            for (int q = 0; q < nt; q++) {
                int idx = order[q];
                int i = idx * 3;
                raster(w, h, sx[i], sy[i], tu[i], tv[i], sx[i + 1], sy[i + 1], tu[i + 1], tv[i + 1],
                       sx[i + 2], sy[i + 2], tu[i + 2], tv[i + 2], texOf[idx], shade[idx], col[idx]);
            }
            g.drawRGB(fb, 0, 0, w, h);
        } else {
            for (int q = 0; q < nt; q++) {
                int i = order[q] * 3;
                g.setColor(col[order[q]]);
                if (mode == 0) {
                    g.drawLine(sx[i], sy[i], sx[i + 1], sy[i + 1]);
                    g.drawLine(sx[i + 1], sy[i + 1], sx[i + 2], sy[i + 2]);
                    g.drawLine(sx[i + 2], sy[i + 2], sx[i], sy[i]);
                } else {
                    g.fillTriangle(sx[i], sy[i], sx[i + 1], sy[i + 1], sx[i + 2], sy[i + 2]);
                    if (mode == 2) {
                        g.setColor(0x000000);
                        g.drawLine(sx[i], sy[i], sx[i + 1], sy[i + 1]);
                        g.drawLine(sx[i + 1], sy[i + 1], sx[i + 2], sy[i + 2]);
                        g.drawLine(sx[i + 2], sy[i + 2], sx[i], sy[i]);
                    }
                }
            }
        }
        if (axes) drawAxes(g, w, h, ex, ey, ez, rx, ry, rz, ux, uy, uz, fx, fy, fz, focal);
        return nt;
    }

    // ------------------------------------------------------------------ [3.1.2] textured triangles

    private int[] fb;                                   // ARGB frame buffer used when the scene has textures
    private int[] shade = new int[MAX_TRIS];            // light factor 0..256 per triangle
    private int[] tu = new int[MAX_TRIS * 3], tv = new int[MAX_TRIS * 3];   // 16.16 texel coordinates per corner
    private Obj[] texOf = new Obj[MAX_TRIS];

    /**
     * Fills one triangle into fb: texels (affine mapping, 16.16 fixed point) shaded by shade/256,
     * or the flat colour `flat` when the object has no texture. Transparent texels (alpha < 128) are skipped.
     */
    private void raster(int w, int h, int x0, int y0, int u0, int v0, int x1, int y1, int u1, int v1,
                        int x2, int y2, int u2, int v2, Obj tex, int shade, int flat) {
        int t;
        if (y0 > y1) { t = x0; x0 = x1; x1 = t; t = y0; y0 = y1; y1 = t; t = u0; u0 = u1; u1 = t; t = v0; v0 = v1; v1 = t; }
        if (y1 > y2) { t = x1; x1 = x2; x2 = t; t = y1; y1 = y2; y2 = t; t = u1; u1 = u2; u2 = t; t = v1; v1 = v2; v2 = t; }
        if (y0 > y1) { t = x0; x0 = x1; x1 = t; t = y0; y0 = y1; y1 = t; t = u0; u0 = u1; u1 = t; t = v0; v0 = v1; v1 = t; }
        if (y2 == y0 || y2 < 0 || y0 >= h) return;
        int[] px = tex == null ? null : tex.texPx;
        int tw = tex == null ? 0 : tex.texW, th = tex == null ? 0 : tex.texH;
        int flatArgb = 0xFF000000 | flat;
        int yStart = Math.max(y0, 0), yEnd = Math.min(y2, h - 1);
        for (int y = yStart; y <= yEnd; y++) {
            boolean second = y > y1 || y1 == y0;
            long ta = ((long) (y - y0) << 16) / (y2 - y0);                           // long edge 0-2
            int xa = x0 + (int) (((long) (x2 - x0) * ta) >> 16);
            int ua = u0 + (int) (((long) (u2 - u0) * ta) >> 16), va = v0 + (int) (((long) (v2 - v0) * ta) >> 16);
            int xb, ub, vb;
            if (!second) {
                long tb = ((long) (y - y0) << 16) / (y1 - y0);
                xb = x0 + (int) (((long) (x1 - x0) * tb) >> 16);
                ub = u0 + (int) (((long) (u1 - u0) * tb) >> 16);
                vb = v0 + (int) (((long) (v1 - v0) * tb) >> 16);
            } else if (y2 == y1) {
                xb = x1; ub = u1; vb = v1;
            } else {
                long tb = ((long) (y - y1) << 16) / (y2 - y1);
                xb = x1 + (int) (((long) (x2 - x1) * tb) >> 16);
                ub = u1 + (int) (((long) (u2 - u1) * tb) >> 16);
                vb = v1 + (int) (((long) (v2 - v1) * tb) >> 16);
            }
            if (xa > xb) { t = xa; xa = xb; xb = t; t = ua; ua = ub; ub = t; t = va; va = vb; vb = t; }
            int span = xb - xa;
            long du = span == 0 ? 0 : ((long) (ub - ua) << 8) / span;                // per pixel, 8 more fraction bits
            long dv = span == 0 ? 0 : ((long) (vb - va) << 8) / span;
            long cu = (long) ua << 8, cv = (long) va << 8;
            int xs = xa, xe = xb;
            if (xs < 0) { cu += du * -xs; cv += dv * -xs; xs = 0; }
            if (xe >= w) xe = w - 1;
            int row = y * w;
            for (int x = xs; x <= xe; x++) {
                if (px == null) {
                    fb[row + x] = flatArgb;
                } else {
                    int iu = (int) (cu >> 24), iv = (int) (cv >> 24);
                    if (iu < 0) iu = 0; else if (iu >= tw) iu = tw - 1;
                    if (iv < 0) iv = 0; else if (iv >= th) iv = th - 1;
                    int p = px[iv * tw + iu];
                    if ((p >>> 24) >= 128) {
                        int rr = (((p >> 16) & 255) * shade) >> 8, gg = (((p >> 8) & 255) * shade) >> 8, bb = ((p & 255) * shade) >> 8;
                        fb[row + x] = 0xFF000000 | (Math.min(rr, 255) << 16) | (Math.min(gg, 255) << 8) | Math.min(bb, 255);
                    }
                }
                cu += du;
                cv += dv;
            }
        }
    }

    /** X axis red, Y axis green, Z axis blue; each from the origin to axesLen. */
    private void drawAxes(PythonInterpreter.GfxHost g, int w, int h, float ex, float ey, float ez,
                          float rx, float ry, float rz, float ux, float uy, float uz, float fx, float fy, float fz, float focal) {
        float[][] ends = { { axesLen, 0, 0 }, { 0, axesLen, 0 }, { 0, 0, axesLen } };
        int[] colors = { 0xFF3030, 0x30E050, 0x4080FF };
        String[] names = { "X", "Y", "Z" };
        int[] o = project(0, 0, 0, w, h, ex, ey, ez, rx, ry, rz, ux, uy, uz, fx, fy, fz, focal);
        for (int a = 0; a < 3; a++) {
            int[] e = project(ends[a][0], ends[a][1], ends[a][2], w, h, ex, ey, ez, rx, ry, rz, ux, uy, uz, fx, fy, fz, focal);
            if (o == null || e == null) continue;
            g.setColor(colors[a]);
            g.drawLine(o[0], o[1], e[0], e[1]);
            g.drawString(names[a], e[0] + 2, e[1] - 6);
        }
    }

    private int[] project(float x, float y, float z, int w, int h, float ex, float ey, float ez,
                          float rx, float ry, float rz, float ux, float uy, float uz, float fx, float fy, float fz, float focal) {
        float dx = x - ex, dy = y - ey, dz = z - ez;
        float cd = dx * fx + dy * fy + dz * fz;
        if (cd <= near) return null;
        float cx = dx * rx + dy * ry + dz * rz, cy = dx * ux + dy * uy + dz * uz;
        return new int[] { (int) (w / 2f + cx / cd * focal), (int) (h / 2f - cy / cd * focal) };
    }

    /** Screen position of a world point, or null when it is behind the camera. */
    int[] projectPoint(int w, int h, float x, float y, float z) {
        float fx = tx - ex, fy = ty - ey, fz = tz - ez;
        float fl = len(fx, fy, fz);
        if (fl < 1e-6f) return null;
        fx /= fl; fy /= fl; fz /= fl;
        float[] r = cross(fx, fy, fz, 0, 1, 0);
        float rl = len(r[0], r[1], r[2]);
        if (rl < 1e-4f) { r = new float[] { 1, 0, 0 }; rl = 1; }
        float rx = r[0] / rl, ry = r[1] / rl, rz = r[2] / rl;
        float[] u = cross(rx, ry, rz, fx, fy, fz);
        float focal = (Math.min(w, h) / 2f) / (float) Math.tan(Math.toRadians(fov / 2));
        return project(x, y, z, w, h, ex, ey, ez, rx, ry, rz, u[0], u[1], u[2], fx, fy, fz, focal);
    }
}
