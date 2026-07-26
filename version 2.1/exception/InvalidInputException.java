package marz.exception;

/**
 * Thrown when user-supplied data fails a business validation rule
 * (e.g. password too short, price <= 0, invalid role/category).
 * Replaces the old "print message, return false" pattern.
 */
public class InvalidInputException extends MarzException {
    public InvalidInputException(String message) {
        super(message);
    }
}
