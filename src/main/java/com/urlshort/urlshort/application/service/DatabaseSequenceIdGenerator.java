package com.urlshort.urlshort.application.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Database sequence-backed implementation of IdGeneratorService.
 *
 * This implementation is MySQL-compatible and uses a single-row table
 * to store the counter. It leverages MySQL's LAST_INSERT_ID(...) behavior
 * combined with an atomic UPDATE to return the incremented value
 * for the current connection safely under concurrency.
 *
 * NOTE: Schema creation is handled by Flyway migrations. This class no longer
 * performs DDL at runtime.
 */
@Service
@Profile("!dev")  // Activate in all profiles except 'dev'
public class DatabaseSequenceIdGenerator implements IdGeneratorService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Generates the next unique ID by atomically incrementing the value in MySQL.
     * Uses REQUIRES_NEW transaction propagation to isolate the increment from the
     * caller transaction (prevents gaps on rollback of the outer transaction).
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public long nextId() {
        try {
            // Ensure a row for our sequence exists. INSERT IGNORE will not error if it already exists.
            // (Flyway migration will create the table; this only guarantees the row exists.)
            entityManager.createNativeQuery(
                    "INSERT IGNORE INTO url_sequence (name, id) VALUES ('url_shortener', 0)"
            ).executeUpdate();

            // Atomically increment and set LAST_INSERT_ID for this connection
            entityManager.createNativeQuery(
                    "UPDATE url_sequence SET id = LAST_INSERT_ID(id + 1) WHERE name = 'url_shortener'"
            ).executeUpdate();

            Number result = (Number) entityManager
                    .createNativeQuery("SELECT LAST_INSERT_ID()")
                    .getSingleResult();

            return result.longValue();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate ID from MySQL sequence table. " +
                    "Ensure `url_sequence` exists and is initialized (see class javadoc).", e);
        }
    }

    /**
     * Gets the current sequence value without incrementing.
     * Returns the stored id for name='url_shortener'.
     */
    @Transactional(readOnly = true)
    public long getCurrentValue() {
        try {
            Number result = (Number) entityManager
                    .createNativeQuery("SELECT id FROM url_sequence WHERE name = 'url_shortener' LIMIT 1")
                    .getSingleResult();
            return result.longValue();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get current sequence value", e);
        }
    }
}
