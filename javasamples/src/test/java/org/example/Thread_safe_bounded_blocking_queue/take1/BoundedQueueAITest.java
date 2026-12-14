package org.example.Thread_safe_bounded_blocking_queue.take1;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Timeout;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

@Timeout(30)
class BoundedQueueAITest {

    private BoundedQueue<Integer> queue;

    @BeforeEach
    void setUp() {
        queue = new BoundedQueue<>(4);
    }

    // --- Basic single-thread behavior ---

    @Test
    void putAndTakeFifo() throws InterruptedException {
        queue.put(1);
        queue.put(2);
        queue.put(3);

        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(2);
        assertThat(queue.take()).isEqualTo(3);
    }

    @Test
    void sizeTracksCorrectly() throws InterruptedException {
        assertThat(queue.size()).isZero();
        queue.put(1);
        queue.put(2);
        assertThat(queue.size()).isEqualTo(2);
        queue.take();
        assertThat(queue.size()).isEqualTo(1);
    }

    @Test
    void takeOnEmptyBlocksUntilItemArrives() throws InterruptedException, ExecutionException, TimeoutException {
        CountDownLatch itemAvailable = new CountDownLatch(1);
        CompletableFuture<Integer> result = new CompletableFuture<>();

        Thread consumer = new Thread(() -> {
            try {
                result.complete(queue.take());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        consumer.start();

        // Give the consumer a moment to block
        Thread.sleep(100);
        assertThat(result).isNotDone();

        queue.put(42);
        itemAvailable.countDown();

        assertThat(result.get(2, TimeUnit.SECONDS)).isEqualTo(42);
        consumer.join(2000);
    }

    @Test
    void putOnFullBlocksUntilSpaceAvailable() throws InterruptedException, ExecutionException, TimeoutException {
        queue.put(1);
        queue.put(2);
        queue.put(3);
        queue.put(4); // fills capacity=4

        CompletableFuture<Void> putDone = new CompletableFuture<>();
        Thread producer = new Thread(() -> {
            try {
                queue.put(5);
                putDone.complete(null);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        producer.start();

        Thread.sleep(100);
        assertThat(putDone).isNotDone();

        queue.take(); // free a slot
        assertThat(putDone.get(2, TimeUnit.SECONDS)).isNull();
        producer.join(2000);
    }

    // --- Concurrent stress test ---

    @Test
    void concurrentProducersAndConsumersNoLossNoDuplication() throws Exception {
        int capacity = 10;
        int producers = 4;
        int consumers = 4;
        int itemsPerProducer = 100;
        int totalItems = producers * itemsPerProducer;

        BoundedQueue<Integer> q = new BoundedQueue<>(capacity);
        List<Integer> consumed = Collections.synchronizedList(new ArrayList<>());
        CyclicBarrier barrier = new CyclicBarrier(producers + consumers);

        ExecutorService pool = Executors.newFixedThreadPool(producers + consumers);
        List<Future<?>> futures = new ArrayList<>();

        for (int p = 0; p < producers; p++) {
            final int base = p * itemsPerProducer;
            futures.add(pool.submit(() -> {
                try {
                    barrier.await();
                    for (int i = 0; i < itemsPerProducer; i++) {
                        q.put(base + i);
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return null;
            }));
        }

        for (int c = 0; c < consumers; c++) {
            futures.add(pool.submit(() -> {
                try {
                    barrier.await();
                    for (int i = 0; i < itemsPerProducer; i++) {
                        consumed.add(q.take());
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return null;
            }));
        }

        for (Future<?> f : futures) f.get(20, TimeUnit.SECONDS);
        pool.shutdown();

        // Every item delivered exactly once
        assertThat(consumed).hasSize(totalItems);
        assertThat(new HashSet<>(consumed)).hasSize(totalItems);

        // All expected values present
        Set<Integer> expected = new HashSet<>();
        for (int p = 0; p < producers; p++)
            for (int i = 0; i < itemsPerProducer; i++)
                expected.add(p * itemsPerProducer + i);
        assertThat(consumed).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void concurrentSizeNeverNegativeOrOverCapacity() throws Exception {
        int capacity = 8;
        BoundedQueue<Integer> q = new BoundedQueue<>(capacity);
        AtomicInteger maxObserved = new AtomicInteger(0);
        AtomicInteger minObserved = new AtomicInteger(Integer.MAX_VALUE);

        int threads = 8;
        int opsPerThread = 200;
        CyclicBarrier barrier = new CyclicBarrier(threads + 1);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            futures.add(pool.submit(() -> {
                try {
                    barrier.await();
                    for (int i = 0; i < opsPerThread; i++) {
                        if (i % 2 == 0) q.put(i);
                        else q.take();
                        int s = q.size();
                        maxObserved.accumulateAndGet(s, Math::max);
                        minObserved.accumulateAndGet(s, Math::min);
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return null;
            }));
        }

        barrier.await();
        for (Future<?> f : futures) f.get(20, TimeUnit.SECONDS);
        pool.shutdown();

        assertThat(maxObserved.get()).isLessThanOrEqualTo(capacity);
        assertThat(minObserved.get()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void singleProducerSingleConsumerPreservesFifoOrder() throws Exception {
        int capacity = 5;
        int items = 200;
        BoundedQueue<Integer> q = new BoundedQueue<>(capacity);
        List<Integer> consumed = new ArrayList<>();
        CyclicBarrier barrier = new CyclicBarrier(2);

        Thread producer = new Thread(() -> {
            try {
                barrier.await();
                for (int i = 0; i < items; i++) q.put(i);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        Thread consumer = new Thread(() -> {
            try {
                barrier.await();
                for (int i = 0; i < items; i++) consumed.add(q.take());
            } catch (Exception e) { throw new RuntimeException(e); }
        });

        producer.start();
        consumer.start();
        producer.join(10_000);
        consumer.join(10_000);

        assertThat(consumed).hasSize(items);
        for (int i = 0; i < items; i++) {
            assertThat(consumed.get(i)).isEqualTo(i);
        }
    }
}