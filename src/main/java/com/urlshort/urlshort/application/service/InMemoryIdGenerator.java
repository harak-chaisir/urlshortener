package com.urlshort.urlshort.application.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of IdGeneratorService using AtomicLong.
 *
 * SUITABLE FOR:
 * - Single-instance deployments
 * - Local development and testing
 * - Proof-of-concept deployments
 *
 * NOT SUITABLE FOR:
 * - Multi-instance production deployments (IDs will collide across instances)
 * - High-availability setups requiring multiple replicas
 *
 * This implementation is thread-safe within a single JVM but does not coordinate
 * across multiple JVM instances. For production, use DatabaseSequenceIdGenerator
 * or RedisIdGenerator instead.
 */
@Service
@Profile("dev")  // Only activate in 'dev' profile
public class InMemoryIdGenerator implements IdGeneratorService {

    private final AtomicLong counter;

    /**
     * Creates a new InMemoryIdGenerator starting from ID 1.
     */
    public InMemoryIdGenerator() {
        this.counter = new AtomicLong(0);
    }

    /**
     * Creates a new InMemoryIdGenerator starting from a specific ID.
     * Useful for testing or resuming from a known state.
     *
     * @param startValue The starting value (exclusive, first ID will be startValue + 1)
     */
    public InMemoryIdGenerator(long startValue) {
        this.counter = new AtomicLong(startValue);
    }

    /**
     * Returns the next unique ID by atomically incrementing the counter.
     * Thread-safe for a single JVM instance.
     *
     * @return The next unique ID (starting from 1)
     */
    @Override
    public long nextId() {
        return counter.incrementAndGet();
    }

    /**
     * Gets the current counter value without incrementing.
     * Useful for monitoring and testing.
     *
     * @return The current counter value
     */
    public long getCurrentValue() {
        return counter.get();
    }
}
