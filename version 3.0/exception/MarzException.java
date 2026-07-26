package marz.exception;

/**
 * Base checked exception for every user-defined exception in the MARZ
 * system. Keeping one common root lets callers catch broadly
 * (catch (MarzException e)) or narrowly (catch a specific subclass),
 * without changing the outward behaviour of any calling method.
 */
public abstract class MarzException extends Exception {
    public MarzException(String message) {
        super(message);
    }
}
