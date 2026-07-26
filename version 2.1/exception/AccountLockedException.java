package marz.exception;

/**
 * Thrown when a login attempt is made against an account that has
 * exceeded the maximum allowed failed attempts.
 */
public class AccountLockedException extends MarzException {
    public AccountLockedException(String message) {
        super(message);
    }
}
