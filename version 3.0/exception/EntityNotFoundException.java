package marz.exception;

/**
 * Thrown when a lookup fails to find the requested user, product,
 * order, transaction, or cart item.
 */
public class EntityNotFoundException extends MarzException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
