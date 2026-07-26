package marz.exception;

/**
 * Thrown when an operation would create a duplicate record —
 * a username, product name, or order id that already exists.
 */
public class DuplicateEntityException extends MarzException {
    public DuplicateEntityException(String message) {
        super(message);
    }
}
