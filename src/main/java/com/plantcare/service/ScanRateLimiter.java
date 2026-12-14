package com.plantcare.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Simple per-client sliding window (1 hour). The scan endpoint is public and costs money, so cap it. */
@Component
public class ScanRateLimiter {
    private static final long WINDOW_MS = 3_600_000L;

    private final int maxPerHour;
    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public ScanRateLimiter(@Value("${plantcare.scan.max-per-hour:20}") int maxPerHour) {
        this.maxPerHour = maxPerHour;
    }

    public boolean tryAcquire(String clientKey) {
        long now = System.currentTimeMillis();
        long cutoff = now - WINDOW_MS;
        if (hits.size() > 10_000) {
            hits.values().removeIf(d -> {
                synchronized (d) { return d.isEmpty() || d.peekLast() < cutoff; }
            });
        }
        Deque<Long> q = hits.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && q.peekFirst() < cutoff) q.pollFirst();
            if (q.size() >= maxPerHour) return false;
            q.addLast(now);
            return true;
        }
    }
}
