package org.example.warehouse_reservation.take1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class StockTest {

    private Stock sut;

    @BeforeEach
    void setUp() {
        sut = new Stock(10);
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        void rejectsNonPositiveCount() {
            assertThatThrownBy(() -> new Stock(0))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("count must be positive");
            assertThatThrownBy(() -> new Stock(-1))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("count must be positive");
        }

        @Test
        void acceptsPositiveCount() {
            assertThatCode(() -> new Stock(1))
                    .doesNotThrowAnyException();
            assertThatCode(() -> new Stock(100))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Reserve - validation")
    class Reserve_ValidationTests {

        @Test
        void rejectsNullRequestId() {
            assertThatThrownBy(() -> sut.reserve(null,1))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("requestId must be non-blank");
        }

        @Test
        void rejectsBlankRequestId() {
            assertThatThrownBy(() -> sut.reserve("",1))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("requestId must be non-blank");
            assertThatThrownBy(() -> sut.reserve(" ",1))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("requestId must be non-blank");
            assertThatThrownBy(() -> sut.reserve("\t",1))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("requestId must be non-blank");
        }

        @Test
        void rejectsNonPositiveCountQuantity() {
            assertThatThrownBy(() -> sut.reserve("A",0))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("quantity must be positive");
            assertThatThrownBy(() -> sut.reserve("B",-1))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("quantity must be positive");
        }
    }

    @Nested
    @DisplayName("Reserve - basic functionality")
    class Reserve_BasicFunctionalityTests {

        @Test
        void succeedsWhenWithinLimit() {
            assertThat(sut.reserve("r1", 1)).isTrue();
        }

        @Test
        void succeedsWhenExactlyAtLimit() {
            assertThat(sut.reserve("r1", 10)).isTrue();
        }

        @Test
        void failsWhenExceedingLimit() {
            assertThat(sut.reserve("r1", 101)).isFalse();
        }

        @Test
        void multipleReservationsSumToLimit() {
            assertThat(sut.reserve("r1", 1)).isTrue();
            assertThat(sut.reserve("r2", 2)).isTrue();
            assertThat(sut.reserve("r3", 7)).isTrue();
            assertThat(sut.reserve("r4", 1)).isFalse();
        }

        @Test
        void failedReservationDoesNotConsumeStock() {
            assertThat(sut.reserve("r1", 11)).isFalse();
            assertThat(sut.reserve("r2", 10)).isTrue();
        }
    }

    @Nested
    @DisplayName("Reserve - idempotency")
    class Reserve_IdempotencyTests {
        @Test
        void sameIdAndQuantityIsIdempotent() {
            assertThat(sut.reserve("r1", 3)).isTrue();
            assertThat(sut.reserve("r1", 3)).isTrue();
            assertThat(sut.reserve("r2", 7)).isTrue();
        }

        @Test
        void sameIdDifferentQuantityThrows() {
            assertThat(sut.reserve("r1", 3)).isTrue();
            assertThatThrownBy(() -> sut.reserve("r1", 4))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("cannot change quantity for confirmed reservation");
        }
    }

    @Nested
    @DisplayName("Reserve - concurrency")
    class Reserve_ConcurrencyTests {

        @Test
        void concurrentReservationsNeverExceedStock() throws InterruptedException, ExecutionException, TimeoutException {
            int threads = 50;
            int quantityPerThread = 1;

            ExecutorService pool = Executors.newFixedThreadPool(threads);
            CountDownLatch latch = new CountDownLatch(1);
            AtomicInteger successes = new AtomicInteger();

            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                final int id = i;
                futures.add(pool.submit(() -> {
                    try {
                        latch.await();
                        if (sut.reserve("thread-" + id, quantityPerThread)) {
                            successes.incrementAndGet();
                        }
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                    return null;
                }));
            }

            latch.countDown();
            for (var f : futures) f.get(10, TimeUnit.SECONDS);
            pool.shutdown();

            assertThat(successes.get())
                    .isEqualTo(10);
        }
    }
}