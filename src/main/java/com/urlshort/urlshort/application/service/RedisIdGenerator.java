package com.urlshort.urlshort.application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Redis-backed distributed ID generator using atomic INCR command.
 *
 * SUITABLE FOR:
 * - High-throughput distributed deployments (>10K writes/sec)
 * - Scenarios requiring sub-millisecond ID generation latency
 * - Microservices architectures already using Redis
 *
 * ADVANTAGES:
 * - Extremely fast: ~0.5ms latency (vs ~10ms for database sequence)
 * - Handles 100K+ ops/sec easily on a single Redis instance
 * - Atomic operation, distributed-safe across all instances
 * - No database dependency for ID generation
 *
 * CONSIDERATIONS:
 * - Requires Redis infrastructure and maintenance
 * - Need backup/persistence strategy for counter (enable AOF or RDB snapshots)
 * - Counter resets if Redis loses data (mitigation: start sequence high enough)
 * - Slightly more complex than database sequence
 *
 * SETUP REQUIRED:
 * 1. Redis server with persistence enabled (AOF or RDB)
 * 2. Spring Data Redis dependencies in pom.xml
 * 3. RedisTemplate bean configured
 * 4. Set property: id-generator.type=redis
 *
 * REDIS PERSISTENCE RECOMMENDATION:
 * Enable both RDB (snapshots) and AOF (append-only file) for durability:
 *   redis-cli CONFIG SET appendonly yes
 *   redis-cli CONFIG SET save "900 1 300 10 60 10000"
 */
@Service
@ConditionalOnProperty(name = "id-generator.type", havingValue = "redis")
public class RedisIdGenerator implements IdGeneratorService {

    private static final String COUNTER_KEY = "url_shortener:id_counter";

    private final RedisTemplate<String, String> redisTemplate;

    @Autowired
    public RedisIdGenerator(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Generates the next unique ID using Redis INCR command.
     *
     * The INCR command is atomic and returns the incremented value,
     * making it perfect for distributed ID generation. Even with multiple
     * application instances calling this simultaneously, Redis guarantees
     * each gets a unique sequential ID.
     *
     * @return The next unique ID from Redis
     * @throws RuntimeException if Redis is unavailable
     */
    @Override
    public long nextId() {
        try {
            Long id = redisTemplate.opsForValue().increment(COUNTER_KEY);
            if (id == null) {
                throw new RuntimeException("Redis INCR returned null - unexpected state");
            }
            return id;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate ID from Redis. " +
                    "Ensure Redis is running and accessible.", e);
        }
    }

    /**
     * Gets the current counter value without incrementing.
     * Useful for monitoring and debugging.
     *
     * @return The current counter value, or 0 if the key doesn't exist
     */
    public long getCurrentValue() {
        try {
            String value = redisTemplate.opsForValue().get(COUNTER_KEY);
            return value != null ? Long.parseLong(value) : 0L;
        } catch (Exception e) {
            throw new RuntimeException("Failed to get current counter value from Redis", e);
        }
    }

    /**
     * Initializes the counter to a specific value.
     * Useful for:
     * - Starting ID generation at a high number to avoid conflicts
     * - Migrating from another ID generation strategy
     * - Recovery after Redis data loss
     *
     * WARNING: Only call this during initial setup or recovery.
     * Calling this while the system is running can cause ID collisions.
     *
     * @param startValue The value to set the counter to
     */
    public void initializeCounter(long startValue) {
        redisTemplate.opsForValue().set(COUNTER_KEY, String.valueOf(startValue));
    }
}
