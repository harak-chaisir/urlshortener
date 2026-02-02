package com.urlshort.urlshort.application.service;

/**
 * Service interface for generating globally unique IDs for URL shortening.
 *
 * Implementations must guarantee:
 * - Uniqueness across all instances and time
 * - Thread-safety
 * - Monotonically increasing IDs (preferred but not required)
 *
 * Different implementations support different deployment scenarios:
 * - InMemoryIdGenerator: Single-instance testing/development
 * - DatabaseSequenceIdGenerator: Multi-instance production with PostgreSQL
 * - RedisIdGenerator: High-throughput distributed deployments
 */
public interface IdGeneratorService {

    /**
     * Generates the next unique ID.
     *
     * @return A positive, unique numeric ID
     * @throws RuntimeException if ID generation fails
     */
    long nextId();
}
