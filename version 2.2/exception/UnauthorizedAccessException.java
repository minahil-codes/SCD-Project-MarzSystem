package marz.exception;

/**
 * Thrown when the active session's role is not permitted to perform
 * the requested action (e.g. a CUSTOMER trying to manage products).
 */
public class UnauthorizedAccessException extends MarzException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
