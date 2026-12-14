package org.example.Thread_safe_bounded_blocking_queue.take1;

import java.util.concurrent.ThreadLocalRandom;

public class BoundedQueue<T> {
    private final T[] items;
    private int offset, size;
    private Object lock = new Object();

    public BoundedQueue(int capacity) {
        items = (T[]) new Object[capacity];
    }

    // Blocks if queue is full
    public void put(T item) throws InterruptedException {
        synchronized (lock) {
            if (size == items.length) throw new IllegalStateException("queue is full");
            int location = (offset + size) % items.length;
            items[location] = item;
            size++;
        }
    }

    // Blocks if queue is empty
    public T take() throws InterruptedException {
        synchronized (lock) {
            if (size == 0) throw new IllegalStateException("queue is empty");
            var location = offset % items.length;
            T item = items[location];
            offset = location + 1;
            size--;
            return item;
        }
    }

    public int size() {
        synchronized (lock) {
            return size;
        }
    }
}
