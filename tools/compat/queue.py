# py2me-lib: name=queue version=1.0 target=py2me subset=yes requires=heapq
# PY2ME queue: Queue (FIFO), LifoQueue, PriorityQueue. Single thread: get() on an empty queue raises Empty.
import heapq

class Empty(Exception):
    pass

class Full(Exception):
    pass

class Queue:
    def __init__(self, maxsize=0):
        self.maxsize = maxsize
        self._q = []
    def qsize(self):
        return len(self._q)
    def empty(self):
        return len(self._q) == 0
    def full(self):
        return self.maxsize > 0 and len(self._q) >= self.maxsize
    def put(self, item, block=True, timeout=None):
        if self.full():
            raise Full()
        self._put(item)
    def put_nowait(self, item):
        self.put(item)
    def get(self, block=True, timeout=None):
        if not self._q:
            raise Empty()
        return self._get()
    def get_nowait(self):
        return self.get()
    def task_done(self):
        pass
    def join(self):
        pass
    def _put(self, item):
        self._q.append(item)
    def _get(self):
        return self._q.pop(0)

class LifoQueue(Queue):
    def _get(self):
        return self._q.pop()

class PriorityQueue(Queue):
    def _put(self, item):
        heapq.heappush(self._q, item)
    def _get(self):
        return heapq.heappop(self._q)
