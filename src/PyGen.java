/**
 * [3.1.2] Lazy generator: the body of a generator function runs on its own thread, and control
 * is handed back and forth, so only one of the two threads ever runs at a time.
 * resume() (caller side) wakes the generator and waits for its next yield; yieldValue() (generator
 * side) publishes a value and waits to be resumed. This is what makes endless generators
 * (while True: yield ...) work. Limits: at most MAX_LIVE unfinished generators at once.
 */
final class PyGen extends PyIt {
    /** Last swallowed interrupt / stop signal (diagnostics only). */
    private Throwable lastError = null;

    static final int MAX_LIVE = 48;
    private static final int CALLER = 0, GEN = 1;

    private final PythonInterpreter in;
    private final PyFunc f;
    private final PyScope scope;
    private Thread thread;
    private int turn = CALLER;
    private boolean done = false, running = false, started = false, aborted = false, closing = false;
    private Object value, sent;
    private RuntimeException failure;

    PyGen(PythonInterpreter in, PyFunc f, PyScope scope) {
        this.in = in;
        this.f = f;
        this.scope = scope;
    }

    String name() { return f.name; }

    boolean isDone() { return done; }

    // ------------------------------------------------------------------ consumer side

    Object next() { return resume(PythonInterpreter.NONE); }

    /** @return the next yielded value, or null when the generator has finished. */
    synchronized Object resume(Object send) {
        if (done) return null;
        if (running) throw in.err("ValueError", "generator already executing");
        if (!started && send != PythonInterpreter.NONE) {
            throw in.err("TypeError", "can't send non-None value to a just-started generator");
        }
        running = true;
        sent = send;
        PyGen prev = in.curGen;
        in.curGen = this;
        try {
            turn = GEN;
            if (thread == null) {
                if (in.liveGens.size() >= MAX_LIVE) {
                    running = false;
                    done = true;
                    throw in.err("RuntimeError", "too many unfinished generators (max " + MAX_LIVE
                        + "): run them to the end or call .close()");
                }
                started = true;
                in.liveGens.addElement(this);
                thread = new Thread(new Runnable() {
                    public void run() { body(); }
                });
                thread.start();
            } else {
                notifyAll();
            }
            while (turn == GEN) {
                try {
                    wait(250);
                } catch (InterruptedException e) {
                    lastError = e;   // keep waiting
                }
            }
        } finally {
            in.curGen = prev;
            running = false;
        }
        if (failure != null) {
            RuntimeException e = failure;
            failure = null;
            throw e;
        }
        if (done) return null;
        return value;
    }

    /** generator.send(v): resumes with v as the value of the yield expression. */
    Object send(Object v) {
        Object r = resume(v);
        if (r == null) throw in.err("StopIteration", "");
        return r;
    }

    /** generator.close(): lets the generator finish (its finally blocks run). */
    synchronized void close() {
        if (done || !started) { done = true; return; }
        closing = true;
        resume(PythonInterpreter.NONE);
    }

    synchronized void abort() {
        aborted = true;
        notifyAll();
    }

    // ------------------------------------------------------------------ generator side (own thread)

    private void body() {
        try {
            in.execBlock(f.body, scope);
        } catch (PyStop s) {
            lastError = s;   // stopped, closed or aborted: end quietly
        } catch (RuntimeException e) {
            failure = e;
        } catch (OutOfMemoryError e) {
            failure = in.err("MemoryError", "");
        }
        synchronized (this) {
            done = true;
            turn = CALLER;
            in.liveGens.removeElement(this);
            notifyAll();
        }
    }

    /** Called by the yield expression: publish v and wait until resumed. @return the sent value. */
    synchronized Object yieldValue(Object v) {
        value = v;
        turn = CALLER;
        notifyAll();
        while (turn == CALLER) {
            if (aborted || !in.running) throw new PyStop();
            try {
                wait(250);
            } catch (InterruptedException e) {
                lastError = e;   // keep waiting
            }
        }
        if (aborted || closing) throw new PyStop();
        Object s = sent;
        sent = null;
        return s == null ? PythonInterpreter.NONE : s;
    }
}
