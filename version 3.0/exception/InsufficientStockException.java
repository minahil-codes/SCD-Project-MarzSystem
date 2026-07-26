package marz.exception;

/**
 * Thrown when a requested quantity (add to cart, update cart,
 * checkout) exceeds the stock available in the catalog.
 */
public class InsufficientStockException extends MarzException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
