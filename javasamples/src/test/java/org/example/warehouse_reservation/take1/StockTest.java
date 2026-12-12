package org.example.warehouse_reservation.take1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;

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
}