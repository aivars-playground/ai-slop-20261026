Thread-safe bounded blocking queue (Java, ~35 min)

Implement BoundedQueue<T> with put(T) and take() that block when full/empty respectively. No java.util.concurrent allowed.

Starter brief to hand the candidate:

public class BoundedQueue<T> {
private final T[] items;
private int head, tail, count;

    public BoundedQueue(int capacity) { ... }

    // Blocks if queue is full
    public void put(T item) throws InterruptedException { ... }

    // Blocks if queue is empty
    public T take() throws InterruptedException { ... }

    public int size() { ... }
}

What to listen for, by tier:

Minimum — Circular buffer with synchronized methods; uses wait()/notifyAll() correctly; handles wrap-around on head/tail.
Good — Uses separate notFull and notEmpty Object monitors (or at least guards against spurious wakeups with a while loop, not if); explains why notifyAll is needed vs. notify.
Excellent — Switches to ReentrantLock + two Condition objects (notFull, notEmpty) and explains the advantage of targeted signaling; discusses fairness, interrupt handling (InterruptedException propagation), and what happens if a thread is interrupted while blocked.
Follow-ups