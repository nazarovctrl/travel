package com.example.travelproject.core.booking;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;

// Deque of failed attempt times, oldest at the front, newest at the back.
// front: attempts older than the window are removed, and the oldest one says when the block ends.
// back: the newest one says how long ago the last try was (too fast retries are not allowed)
public class AttemptLimiter {

    private final int maxFailures;
    private final Duration window;
    private final Duration minGap;
    private final Deque<LocalDateTime> failures = new ArrayDeque<>();

    public AttemptLimiter(int maxFailures, Duration window, Duration minGap) {
        this.maxFailures = maxFailures;
        this.window = window;
        this.minGap = minGap;
    }

    // O(1)
    public void recordFailure(LocalDateTime now) {
        failures.offerLast(now);
    }

    // removes old ones from the front, O(f) at worst but every attempt is removed only once
    private void dropOld(LocalDateTime now) {
        while (!failures.isEmpty() && !failures.peekFirst().plus(window).isAfter(now)) {
            failures.pollFirst();
        }
    }

    public boolean isBlocked(LocalDateTime now) {
        dropOld(now);
        return failures.size() >= maxFailures;
    }

    // minutes until the oldest failure leaves the window, O(1)
    public long minutesLeft(LocalDateTime now) {
        if (!isBlocked(now)) return 0;
        long seconds = Duration.between(now, failures.peekFirst().plus(window)).getSeconds();
        return (seconds + 59) / 60;
    }

    // seconds still to wait after the newest failure, O(1)
    public long secondsToWait(LocalDateTime now) {
        if (failures.isEmpty()) return 0;
        long passed = Duration.between(failures.peekLast(), now).getSeconds();
        return Math.max(0, minGap.getSeconds() - passed);
    }

    public int failureCount(LocalDateTime now) {
        dropOld(now);
        return failures.size();
    }

    public int getMaxFailures() {
        return maxFailures;
    }

    // payment went through, O(f)
    public void reset() {
        failures.clear();
    }
}
