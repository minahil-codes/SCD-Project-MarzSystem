package marz.model;

public class Order {

    private final String orderId;
    private final String customerUsername;
    private final double amount;
    private  String status;

    public Order(String orderId, String customerUsername, double amount) {
        this.orderId  = orderId;
        this.customerUsername = customerUsername;
        this.amount = amount;
        this.status = "PENDING";
    }

    public String getOrderId(){ 
        return orderId; 
    }
    public String getCustomerUsername(){ 
        return customerUsername; 
    }
    public double getAmount(){ 
        return amount; 
    }
    public String getStatus(){ 
        return status; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }
}
