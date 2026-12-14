package org.example.Thread_safe_bounded_blocking_queue.take1;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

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

        Thread producer = new Thread(() -> {
            try {
                queue.put(4);
                fail("result is not expected");
            } catch (InterruptedException ignored) {}
        });
        producer.start();

        // Wait until the thread actually enters the wait set
        long deadline = System.currentTimeMillis() + 2000;
        while (producer.getState() != Thread.State.WAITING && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertThat(producer.getState()).isEqualTo(Thread.State.WAITING);

        producer.interrupt(); // unblock for cleanup
        producer.join(1000);
    }

    @Test
    void emptyBlockTake() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        Thread producer = new Thread(() -> {
            try {
                queue.take();
                fail("result is not expected");
            } catch (InterruptedException ignored) {            }
        });
        producer.start();

        // Wait until the thread actually enters the wait set
        long deadline = System.currentTimeMillis() + 2000;
        while (producer.getState() != Thread.State.WAITING && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertThat(producer.getState()).isEqualTo(Thread.State.WAITING);

        producer.interrupt(); // unblock for cleanup
        producer.join(1000);
    }

    @Test
    void fillAndTakeOneItem() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(0);
        Thread producer = new Thread(() -> {
            try {
                queue.take();
                fail("result is not expected");
            } catch (InterruptedException ignored) {            }
        });
        producer.start();

        // Wait until the thread actually enters the wait set
        long deadline = System.currentTimeMillis() + 2000;
        while (producer.getState() != Thread.State.WAITING && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertThat(producer.getState()).isEqualTo(Thread.State.WAITING);

        producer.interrupt(); // unblock for cleanup
        producer.join(1000);
    }

    @Test
    void fillAndTakeFullQueue() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(2);
        queue.put(3);
        assertThat(queue.size()).isEqualTo(3);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(2);
        assertThat(queue.take()).isEqualTo(2);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(3);
        assertThat(queue.size()).isEqualTo(0);
    }

    @Test
    void fillAndTakeSameItems() throws InterruptedException {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);
        queue.put(1);
        queue.put(1);
        queue.put(1);
        assertThat(queue.size()).isEqualTo(3);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(2);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(1);
        assertThat(queue.take()).isEqualTo(1);
        assertThat(queue.size()).isEqualTo(0);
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
    void InteractWithLocks() throws InterruptedException {

        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        AtomicBoolean failedOnAThread = new AtomicBoolean(false);
        Thread producer = new Thread(() -> {
            try {
                if (queue.take()!=0) {
                    failedOnAThread.set(true);
                    fail("take method released incorrect value");
                };
                queue.put(1);
                queue.put(2);
                queue.put(3);
                queue.put(4);
            } catch (InterruptedException ignored) {
                failedOnAThread.set(true);
            }
        });
        producer.start();


        // Wait until the thread actually enters the wait set
        long deadline = System.currentTimeMillis() + 2000;
        while (producer.getState() != Thread.State.WAITING && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertThat(producer.getState()).isEqualTo(Thread.State.WAITING);

       queue.put(0); //should release take in a thread

        //wait for thread to populate data
       while (queue.size()!=3) {
           Thread.sleep(10);
       }
       assertThat(queue.take()).isEqualTo(1); //release put on a queue

        Thread.sleep(10);
        assertThat(queue.take()).isEqualTo(2);
        assertThat(queue.take()).isEqualTo(3);
        assertThat(queue.take()).isEqualTo(4); //last item


        producer.interrupt(); // unblock for cleanup
        producer.join(1000);
        if (failedOnAThread.get()) fail("failed on thread");
    }

//    @Test
//    void concurrebcyTest() throws InterruptedException {
//        int count = 1_000;
//        BoundedQueue<Integer> queue = new BoundedQueue<>(count);
//
//        AtomicInteger successes = new AtomicInteger();
//        AtomicInteger failures = new AtomicInteger();
//
//
//        CountDownLatch startLatch = new CountDownLatch(1);
//        CountDownLatch end = new CountDownLatch(count);
//
//        Function<Integer, Runnable> testTaskGenerator = id -> () -> {
//            try { startLatch.await(); } catch (InterruptedException e) {
//                System.out.println("-00--------------"+e.getMessage());
//                throw new RuntimeException(e);
//            }
//            try {
//                queue.put(id);
//                successes.incrementAndGet();
//            } catch (InterruptedException e) {
//                failures.incrementAndGet();
//                System.out.println("-11--------------"+e.getMessage());
//            } catch (Exception ex) {
//                System.out.println("-22--------------"+ex.getMessage());
//            }
//            end.countDown();
//        };
//
//        ExecutorService pool = Executors.newFixedThreadPool(count);
//        for (int i = 0; i < count; i++) {
//            pool.execute(testTaskGenerator.apply(i));
//        }
//
//        startLatch.countDown();
//        end.await(100, SECONDS);
//
//        pool.shutdown();
//        if (!pool.awaitTermination(100, SECONDS)) {
//            pool.shutdownNow();
//        }
//
//        assertThat(successes.get()).isEqualTo(count);
//        assertThat(failures.get()).isEqualTo(0);
//
//        Set<Integer> queuedItems = new HashSet<>();
//        while (true) {
//            try {
//                queuedItems.add(queue.take());
//            } catch (Exception e) {
//                break;
//            }
//        }
//        assertThat(queuedItems.size()).isEqualTo(count);
//
//
//    }

}