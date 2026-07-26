package marz.exception;

/**
 * Thrown when a status change is not allowed from the entity's
 * current state — e.g. updating an order that is already DELIVERED,
 * paying an order twice, or refunding a transaction twice.
 */
public class InvalidStatusTransitionException extends MarzException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
