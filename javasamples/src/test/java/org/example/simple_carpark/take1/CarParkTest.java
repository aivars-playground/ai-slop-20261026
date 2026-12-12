package org.example.simple_carpark.take1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;


class CarParkTest {

    private CarPark carPark;

    @BeforeEach
    void setUp() {
        carPark = new CarPark(5);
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

    @Nested
    class ParkingCarValidationTests {
        @Test
        void rejectsNullCar() {
            assertThatThrownBy(() -> carPark.park(null))
                    .isInstanceOf(NullPointerException.class)   // type
                    .hasMessage("car must not be null");
        }
    }

    @Nested
    class UnparkingCarValidationTests {
        @Test
        void rejectsNullCar() {
            assertThatThrownBy(() -> carPark.unpark(null))
                    .isInstanceOf(NullPointerException.class)   // type
                    .hasMessage("car must not be null");
        }
    }

    @Nested
    class CarparkInteractionTests {
        Car car0 = new Car();
        Car car1 = new Car();
        Car car2 = new Car();
        Car car3 = new Car();
        Car car4 = new Car();
        Car car5 = new Car();

        @Test
        void carparkInteraction() {
            assertThat(carPark.park(car0)).isEqualTo(OptionalInt.of(0));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, null, null, null, null});
            assertThat(carPark.park(car3)).isEqualTo(OptionalInt.of(1));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, car3, null, null, null});
            assertThat(carPark.park(car2)).isEqualTo(OptionalInt.of(2));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, car3, car2, null, null});
            assertThat(carPark.unpark(car3)).isEqualTo(car3);
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, null, car2, null, null});
            assertThatThrownBy(() -> carPark.unpark(car3))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("car does not have any parking spot");
            assertThat(carPark.park(car1)).isEqualTo(OptionalInt.of(1));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, car1, car2, null, null});
            assertThat(carPark.unpark(car1)).isEqualTo(car1);
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, null, car2, null, null});
            assertThat(carPark.park(car1)).isEqualTo(OptionalInt.of(1));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, car1, car2, null, null});
            assertThat(carPark.park(car3)).isEqualTo(OptionalInt.of(3));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, car1, car2, car3, null});
            assertThat(carPark.park(car4)).isEqualTo(OptionalInt.of(4));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, car1, car2, car3, car4});
            assertThat(carPark.park(car5)).isEqualTo(OptionalInt.empty());
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car0, car1, car2, car3, car4});
            assertThat(carPark.unpark(car0)).isEqualTo(car0);
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{null, car1, car2, car3, car4});
            assertThat(carPark.park(car5)).isEqualTo(OptionalInt.of(0));
            assertThat(carPark.parkingSpots).isEqualTo(new Car[]{car5, car1, car2, car3, car4});
        }
    }
}