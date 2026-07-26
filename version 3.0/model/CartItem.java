package marz.model;

public class CartItem {

    private final String name;
    private final double unitPrice;
    private  int quantity;
    private final String category;

    public CartItem(String name, double unitPrice, int quantity, String category) {
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.category = category;
    }

    public String getName(){ 
        return name; 
    }
    public double getUnitPrice() { 
        return unitPrice; 
    }
    public int getQuantity(){ 
        return quantity; 
    }
    public String getCategory(){ 
        return category; 
    }

    public void setQuantity(int quantity) {

        if (quantity < 0) {
            throw new IllegalArgumentException("CartItem quantity cannot be negative: " + quantity);
        }
        this.quantity = quantity;
    }

    public double getLineTotal() { return unitPrice * quantity; }
}
