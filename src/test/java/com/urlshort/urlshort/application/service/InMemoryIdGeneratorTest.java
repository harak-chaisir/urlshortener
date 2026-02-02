package com.urlshort.urlshort.application.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InMemoryIdGenerator
 */
class InMemoryIdGeneratorTest {

    @Test
    void testNextId_StartsAtOne() {
        InMemoryIdGenerator generator = new InMemoryIdGenerator();
        long firstId = generator.nextId();
        assertEquals(1, firstId, "First ID should be 1");
    }

    @Test
    void testNextId_Increments() {
        InMemoryIdGenerator generator = new InMemoryIdGenerator();
        long id1 = generator.nextId();
        long id2 = generator.nextId();
        long id3 = generator.nextId();

        assertEquals(1, id1);
        assertEquals(2, id2);
        assertEquals(3, id3);
    }

    @Test
    void testNextId_CustomStartValue() {
        InMemoryIdGenerator generator = new InMemoryIdGenerator(1000);
        long firstId = generator.nextId();
        assertEquals(1001, firstId, "First ID should be startValue + 1");
    }

    @Test
    void testGetCurrentValue() {
        InMemoryIdGenerator generator = new InMemoryIdGenerator();
        assertEquals(0, generator.getCurrentValue(), "Initial value should be 0");

        generator.nextId();
        assertEquals(1, generator.getCurrentValue(), "After one call, should be 1");

        generator.nextId();
        generator.nextId();
        assertEquals(3, generator.getCurrentValue(), "After three calls, should be 3");
    }

    @Test
    void testThreadSafety() throws InterruptedException {
        InMemoryIdGenerator generator = new InMemoryIdGenerator();
        int threadCount = 10;
        int idsPerThread = 1000;
        java.util.Set<Long> allIds = java.util.Collections.synchronizedSet(new java.util.HashSet<>());

        // Create threads that generate IDs concurrently
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    long id = generator.nextId();
                    allIds.add(id);
                }
            });
            threads[i].start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Verify all IDs are unique
        int expectedCount = threadCount * idsPerThread;
        assertEquals(expectedCount, allIds.size(),
            "All IDs should be unique despite concurrent generation");

        // Verify final counter value
        assertEquals(expectedCount, generator.getCurrentValue(),
            "Counter should reflect total number of IDs generated");
    }

    @Test
    void testUniqueness_LargeSequence() {
        InMemoryIdGenerator generator = new InMemoryIdGenerator();
        java.util.Set<Long> ids = new java.util.HashSet<>();

        for (int i = 0; i < 100000; i++) {
            long id = generator.nextId();
            assertTrue(ids.add(id), "Each ID should be unique");
        }

        assertEquals(100000, ids.size());
    }
}
