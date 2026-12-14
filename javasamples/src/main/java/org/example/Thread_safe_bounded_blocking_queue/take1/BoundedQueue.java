package org.example.Thread_safe_bounded_blocking_queue.take1;

public class BoundedQueue<T> {
    private final T[] items;
    private int head, tail, count;

    public BoundedQueue(int capacity) {
        items = (T[]) new Object[capacity];
    }

    // Blocks if queue is full
    public void put(T item) throws InterruptedException {
        return;
    }

    // Blocks if queue is empty
    public T take() throws InterruptedException { return  null; }

    public int size() {
        return count;
    }
}
