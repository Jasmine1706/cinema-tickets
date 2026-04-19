package uk.gov.dwp.uc.pairtest.exception;

/**
 * Thrown when a ticket purchase request violates one or more business rules.
 *
 * Extends RuntimeException so callers are not forced to catch it explicitly,
 * keeping the calling code clean and readable.
 */
public class InvalidPurchaseException extends RuntimeException {

    public InvalidPurchaseException(String message) {
        super(message);
    }
}
