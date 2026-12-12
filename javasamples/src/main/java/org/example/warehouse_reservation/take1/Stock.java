package org.example.warehouse_reservation.take1;

import java.util.HashMap;
import java.util.Map;

public class Stock {

    private long count;
    private Map<String, Long> confirmedReservations = new HashMap<>();
    private final Object lock = new Object();

    public Stock(long count) {
        if (count <= 0) throw new IllegalArgumentException("count must be positive");
        this.count = count;
    }

    public boolean reserve(String requestId, long quantity) {
        if (requestId == null || requestId.isBlank()) throw new IllegalArgumentException("requestId must be non-blank");
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be positive");
        return attemptReserve(requestId, quantity);
    }

    private boolean attemptReserve(String requestId, long quantity) {
        synchronized (lock) {
            Long existing = confirmedReservations.get(requestId);
            if (existing != null) {
                if (existing == quantity) return true;
                throw new IllegalStateException("cannot change quantity for confirmed reservation");
            }

            long totalConfirmedReservationQuantity = confirmedReservations.values().stream().mapToLong(Long::longValue).sum();
            boolean canReserve = totalConfirmedReservationQuantity + quantity <= count;
            if (canReserve) confirmedReservations.put(requestId, quantity);

            return canReserve;
        }
    }
}
