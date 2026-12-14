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
            while (size == items.length) {
                lock.wait();
            }
            int location = (offset + size) % items.length;
            items[location] = item;
            size++;
            lock.notifyAll();
        }
    }

    // Blocks if queue is empty
    public T take() throws InterruptedException {
        synchronized (lock) {
            while (size == 0) {
                lock.wait();
            }
            T item = items[offset];
            offset = (offset+1)%items.length;
            size--;
            lock.notifyAll();
            return item;
        }
    }

    public int size() {
        synchronized (lock) {
            return size;
        }
    }
}
