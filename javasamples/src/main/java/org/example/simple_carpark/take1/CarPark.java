package org.example.simple_carpark.take1;

public class CarPark {

    final Car[] parkingSpots;

    public CarPark(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("capacity cannot be negative");
        parkingSpots = new Car[capacity];
    }



}
