package com.scienceblog.blog.exception;

/**
 * Exception thrown when a concurrent update conflict is detected.
 *
 * This occurs when:
 * - User A fetches an article (version = 1)
 * - User B fetches the same article (version = 1)
 * - User A updates the article (version becomes 2)
 * - User B tries to update with old version 1 → Conflict!
 *
 * Solution: User B must refetch the article and retry the update.
 */
public class ConcurrentUpdateException extends RuntimeException {

    public ConcurrentUpdateException(String message) {
        super(message);
    }

    public ConcurrentUpdateException(String message, Throwable cause) {
        super(message, cause);
    }
}
