package org.example.Thread_safe_bounded_blocking_queue.take1;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class BoundedQueueTest {

    @Test
    void empty() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        assertThat(queue.size()).isEqualTo(0);
    }

    @Test
    void putOneItem() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        assertThat(queue.size()).isEqualTo(1);
    }

    @Test
    void putFullQueue() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(2);
        queue.put(3);
        assertThat(queue.size()).isEqualTo(3);
    }

    @Test
    void putRejectIfFullQueue() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(2);
        queue.put(3);
        assertThatThrownBy(() -> queue.put(4))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("queue is full");
    }

    @Test
    void emptyRejectTake() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        assertThatThrownBy(() -> queue.take())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("queue is empty");
    }

    @Test
    void fillAndTakeOneItem() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(0);
        assertThatThrownBy(() -> queue.take())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("queue is empty");
    }

    @Test
    void fillAndTakeFullQueue() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(2);
        queue.put(3);
        assertThatThrownBy(() -> queue.put(4))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("queue is full");
        assertThat(queue.size()).isEqualTo(3);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(2);
        assertThat(queue.take()).isEqualTo(2);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(3);
        assertThat(queue.size()).isEqualTo(0);
        assertThatThrownBy(() -> queue.take())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("queue is empty");
    }

    @Test
    void fillAndTakeSameItems() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(1);
        queue.put(1);
        assertThatThrownBy(() -> queue.put(4))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("queue is full");
        assertThat(queue.size()).isEqualTo(3);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(2);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(0);
        assertThatThrownBy(() -> queue.take())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("queue is empty");
    }

    @Test
    void fillAndTakeNulls() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(null);
        queue.put(2);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(null);
        assertThat(queue.take()).isEqualTo(2);
    }

    @Test
    void fillAndTakeOtherTypes() throws InterruptedException {
        BoundedQueue<String> queue = new BoundedQueue<>(3);
        queue.put("abc");
        queue.put("cde");
        queue.put(null);
        assertThat(queue.take()).isEqualTo("abc");
        assertThat(queue.take()).isEqualTo("cde");
        assertThat(queue.take()).isEqualTo(null);
    }

    @Test
    void fillAndTakeObject() throws InterruptedException {
        Instant testTime = Instant.now();
        BoundedQueue<Object> queue = new BoundedQueue<>(3);
        queue.put("abc");
        queue.put(testTime);
        queue.put(null);
        assertThat(queue.take()).isEqualTo("abc");
        assertThat(queue.take()).isEqualTo(testTime);
        assertThat(queue.take()).isEqualTo(null);
    }

    @Test
    void WrapsAndReusesArray() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(0);
        queue.put(2);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(2);
        assertThat(queue.size()).isEqualTo(0);
        queue.put(3);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(3);
        assertThat(queue.size()).isEqualTo(0);
        queue.put(4);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(4);
        assertThat(queue.size()).isEqualTo(0);
        queue.put(5);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(5);
        assertThat(queue.size()).isEqualTo(0);
    }

    @Test
    void WrapsAndReusesArrayMultipleItems() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(2);
        queue.put(3);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(2);
        queue.put(4);
        queue.put(5);
        assertThat(queue.take()).isEqualTo(3);
        queue.put(6);
        assertThat(queue.take()).isEqualTo(4);
        assertThat(queue.take()).isEqualTo(5);
        assertThat(queue.take()).isEqualTo(6);
    }

    @Test
    void concurrebcyTest() throws InterruptedException {
        int count = 1_000;
        BoundedQueue<Integer> queue = new BoundedQueue<>(count);

        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();


        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(count);

        Function<Integer, Runnable> testTaskGenerator = id -> () -> {
            try { startLatch.await(); } catch (InterruptedException e) {
                System.out.println("-00--------------"+e.getMessage());
                throw new RuntimeException(e);
            }
            try {
                queue.put(id);
                successes.incrementAndGet();
            } catch (InterruptedException e) {
                failures.incrementAndGet();
                System.out.println("-11--------------"+e.getMessage());
            } catch (Exception ex) {
                System.out.println("-22--------------"+ex.getMessage());
            }
            end.countDown();
        };

        ExecutorService pool = Executors.newFixedThreadPool(count);
        for (int i = 0; i < count; i++) {
            pool.execute(testTaskGenerator.apply(i));
        }

        startLatch.countDown();
        end.await(100, SECONDS);

        pool.shutdown();
        if (!pool.awaitTermination(100, SECONDS)) {
            pool.shutdownNow();
        }

        assertThat(successes.get()).isEqualTo(count);
        assertThat(failures.get()).isEqualTo(0);

        Set<Integer> queuedItems = new HashSet<>();
        while (true) {
            try {
                queuedItems.add(queue.take());
            } catch (Exception e) {
                break;
            }
        }
        assertThat(queuedItems.size()).isEqualTo(count);


    }

}