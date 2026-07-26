package marz.exception;

/**
 * Thrown when checkout or a cart update is attempted while the
 * shopping cart has no items in it.
 */
public class EmptyCartException extends MarzException {
    public EmptyCartException(String message) {
        super(message);
    }
}
