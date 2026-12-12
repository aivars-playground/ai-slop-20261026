package org.example.simple_carpark.take1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;


class CarParkTest {

    private CarPark carPark;

    @BeforeEach
    void setUp() {
        carPark = new CarPark(10);
    }

    @Nested
    class ConstructorTests {

        @Test
        void rejectsNegativeCount() {
            assertThatThrownBy(() -> new CarPark(-1))
                    .isInstanceOf(IllegalArgumentException.class)   // type
                    .hasMessage("capacity cannot be negative");
        }

        @Test
        void acceptsNonNegativeCount() {
            assertThat(new CarPark(0).parkingSpots)
                    .isEmpty();
            assertThat(new CarPark(1).parkingSpots)
                    .hasSize(1)
                    .containsOnlyNulls();
            assertThat(new CarPark(100).parkingSpots)
                    .hasSize(100)
                    .containsOnlyNulls();
        }
    }
}