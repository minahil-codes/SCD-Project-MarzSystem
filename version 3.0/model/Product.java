package marz.model;

public class Product {

    private final String name;
    private final String category;
    private double price;
    private int stock;
    private final String sellerUsername;

    public Product(String name, String category, double price, int stock, String sellerUsername) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.sellerUsername = sellerUsername;
    }

    public String getName(){ 
        return name; 
    }
    public String getCategory(){ 
        return category;
    }
    public double getPrice(){ 
        return price; 
    }
    public int getStock(){ 
        return stock; 
    }
    public String getSellerUsername() { 
        return sellerUsername; 
    }
    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Product price must be greater than zero: " + price);
        }
        this.price = price;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Product stock cannot be negative: " + stock);
        }
        this.stock = stock;
    }

    public void deductStock(int qty) {
        if (qty > this.stock) {
            throw new IllegalArgumentException("Cannot deduct " + qty + " units; only " + this.stock + " in stock");
        }
        this.stock -= qty;
    }
}
