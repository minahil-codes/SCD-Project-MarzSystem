package marz.model;

public class Transaction {

    private final String orderId;
    private final double totalAmountPaid;
    private final String paymentMethod;
    private String status;

    public Transaction(String orderId, double totalAmountPaid, String paymentMethod) {
        this.orderId  = orderId;
        this.totalAmountPaid = totalAmountPaid;
        this.paymentMethod   = paymentMethod;
        this.status = "PAID";
    }

    public String getOrderId(){ 
        return orderId; 
    }
    public double getTotalAmountPaid() { 
        return totalAmountPaid; 
    }
    public String getPaymentMethod(){ 
        return paymentMethod; 
    }
    public String getStatus(){ 
        return status; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }
}
