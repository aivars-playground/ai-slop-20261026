package org.example.Rate_Limiter.take1;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiter {

    private final int maxRequests;
    private final long windowMillis;


    public RateLimiter(int maxRequests, long windowMillis) {
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
    }

    ConcurrentHashMap<String, Deque<Long>> requests = new ConcurrentHashMap<>();

    public boolean isAllowed(String userId) {
        long now = System.currentTimeMillis();
        long cutoff = now - windowMillis;
        synchronized (requests.computeIfAbsent(userId, _ -> new ArrayDeque<>(maxRequests))) {
            Deque<Long> current = requests.get(userId);
            while (!current.isEmpty() && current.peekFirst() <= cutoff)
                current.pollFirst();
            if (current.size() < maxRequests) {
                current.offerLast(now);
                return true;
            } else {
                return  false;
            }
        }
    }
}