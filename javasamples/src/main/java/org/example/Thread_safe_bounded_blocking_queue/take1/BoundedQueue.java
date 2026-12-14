package org.example.Thread_safe_bounded_blocking_queue.take1;

public class BoundedQueue<T> {
    private final T[] items;
    private int head, tail;

    public BoundedQueue(int capacity) {
        items = (T[]) new Object[capacity];
    }

    private long getVirtualHead() { return head;}
    private long getVirtualTail() { return (tail < head) ? tail + items.length : tail;}
    private void advanceHead() { head = (head < items.length)? head+1 : 0; }
    private void advanceTail() { tail = (tail < items.length)? tail+1 : 0; }

    // Blocks if queue is full
    public void put(T item) throws InterruptedException {

    }

    // Blocks if queue is empty
    public T take() throws InterruptedException { return  null; }

    public int size() {
        return (int)(getVirtualTail() -  getVirtualHead());
    }
}
