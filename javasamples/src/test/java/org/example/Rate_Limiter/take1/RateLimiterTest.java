package org.example.Rate_Limiter.take1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class RateLimiterTest {

    RateLimiter rateLimiter;
    long windowMillis = 1_000L;
    int maxRequests = 5;

    @BeforeEach
    void setUp() {
        rateLimiter = new RateLimiter(maxRequests, windowMillis);
    }


    @Test
    void allows_requests_under_limit() {
        String userId = "userId";
        long timeStart = System.currentTimeMillis();
        for (int i = 0; i < maxRequests; i++) {
            assertThat(rateLimiter.isAllowed(userId)).isTrue();
        }
        long timeEnd = System.currentTimeMillis();
        assertThat(timeEnd - timeStart).isLessThan(windowMillis);
    }

    @Test
    void blocks_request_over_limit() {
        String userId = "userId";
        long timeStart = System.currentTimeMillis();
        for (int i = 0; i < maxRequests; i++) {
            rateLimiter.isAllowed(userId);
        }
        assertThat(rateLimiter.isAllowed(userId)).isFalse();
        long timeEnd = System.currentTimeMillis();
        assertThat(timeEnd - timeStart).isLessThan(windowMillis);
    }

    @Test
    @Timeout(value = 3, unit = SECONDS)
    void allows_again_after_window_expires() {
        String userId = "userId";
        long timeStart = System.currentTimeMillis();
        for (int i = 0; i < maxRequests; i++) {
            rateLimiter.isAllowed(userId);
        }
        long timeEnd = System.currentTimeMillis();
        assertThat(timeEnd - timeStart).isLessThan(windowMillis);

        await().atMost(Duration.ofSeconds(2)).until(() -> (System.currentTimeMillis() - timeStart) >= windowMillis);
        assertThat(rateLimiter.isAllowed(userId)).isTrue();
    }

    @Test
    void tracks_users_independently(){
        String userId1 = "userId1";
        String userId2 = "userId2";
        long timeStart = System.currentTimeMillis();
        for (int i = 0; i < maxRequests; i++) {
            assertThat(rateLimiter.isAllowed(userId1)).isTrue();
            assertThat(rateLimiter.isAllowed(userId2)).isTrue();
        }
        long timeEnd = System.currentTimeMillis();
        assertThat(timeEnd - timeStart).isLessThan(windowMillis);
    }

    @Test
    void is_safe_under_concurrent_access() throws InterruptedException {
        // 10 threads × 100 calls, assert exactly maxRequests succeed

        int threadCount = 10;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(threadCount);

        ConcurrentHashMap<String, Integer> successes = new ConcurrentHashMap<>();
        ConcurrentHashMap<String, Integer> failures = new ConcurrentHashMap<>();


        Function<Integer, Runnable> testTaskGenerator = id -> () -> {
            String userId = "userId" + id;
            try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            for (int i = 0; i < maxRequests * 10; i++) {
                if (rateLimiter.isAllowed(userId)) {successes.compute(userId, (key, val) -> (val == null) ? 1 : val + 1);}
                else {failures.compute(userId, (key, val) -> (val == null) ? 1 : val + 1);}
            }
            end.countDown();
        };

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        for (int i = 0; i < threadCount; i++) {
            pool.execute(testTaskGenerator.apply(i));
        }

        start.countDown();
        end.await(3, SECONDS);

        pool.shutdown();
        if (!pool.awaitTermination(5, SECONDS)) {
            pool.shutdownNow();
        }

        assertThat(successes)
                .hasSize(threadCount)
                .allSatisfy((key, val) -> assertThat(val).isEqualTo(maxRequests));

        assertThat(failures)
                .hasSize(threadCount)
                .allSatisfy((key, val) -> assertThat(val).isEqualTo(maxRequests * 9));
    }

    @Test
    void concurrent_same_user_respects_limit() throws InterruptedException {
        int threadCount = 10;
        int callsPerThread = 10;
        String userId = "shared";
        AtomicInteger allowed = new AtomicInteger(0);

        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(threadCount);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            pool.execute(() -> {
                try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                for (int j = 0; j < callsPerThread; j++) {
                    if (rateLimiter.isAllowed(userId)) allowed.incrementAndGet();
                }
                end.countDown();
            });
        }

        start.countDown();
        end.await(3, SECONDS);
        pool.shutdown();
        pool.awaitTermination(5, SECONDS);

        assertThat(allowed.get()).isEqualTo(maxRequests); // exactly 5, not more
    }

}