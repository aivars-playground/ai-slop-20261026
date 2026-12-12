package org.example.simple_carpark.take1;

import org.jspecify.annotations.NullMarked;

import java.util.Objects;
import java.util.OptionalInt;

@NullMarked
public class CarPark {

    final Car[] parkingSpots;

    public CarPark(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("capacity cannot be negative");
        parkingSpots = new Car[capacity];
    }

    public OptionalInt park(Car car) {
        Objects.requireNonNull(car, "car must not be null");
        OptionalInt firstFreeSpot = OptionalInt.empty();
        for (int i = 0; i < parkingSpots.length; i++) {
            if (parkingSpots[i] == car) throw new IllegalStateException("car already parked");
            if (parkingSpots[i] == null && firstFreeSpot.isEmpty()) {
                firstFreeSpot = OptionalInt.of(i);
                parkingSpots[i] = car;
            }
        }
        return firstFreeSpot;
    }

    public Car unpark(Car car) {
        Objects.requireNonNull(car, "car must not be null");
        for (int i = 0; i < parkingSpots.length; i++) {
            if (parkingSpots[i] == car) {
                parkingSpots[i] = null;
                return car;
            }
        }
        throw new IllegalStateException("car does not have any parking spot");
    }

}
