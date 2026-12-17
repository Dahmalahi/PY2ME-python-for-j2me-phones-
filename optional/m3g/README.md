# Optional M3G (JSR-184) bridge

PY2ME's own 3D (`g3d_*`) works on every phone. If you also want to show real **.m3g** models on phones
that have the Mobile 3D Graphics API:

1. Make sure your build has `javax.microedition.m3g` on the classpath (Sun/Oracle WTK, Nokia or Sony Ericsson SDKs, `m3g.jar`).
2. Copy `M3GBridge.java` into `src/` and build as usual. Without this file nothing changes.
3. In a script:
```python
if m3g_available():
    w = m3g_load('robot.m3g')        # file in the storage folder, or '/robot.m3g' inside the JAR
    t = 0
    while True:
        t += 40
        m3g_animate(w, t)
        m3g_rotate(w, 2, 0, 1, 0)    # angle, axis x, y, z
        m3g_render(w)
        gfx_repaint()
else:
    print('no M3G on this phone: use g3d_* instead')
```
OpenGL ES (JSR-239) is not exposed: its API has hundreds of native-style calls and buffers and cannot be
reached from a Python subset in a useful way. Use `g3d_*` (software) or M3G.
