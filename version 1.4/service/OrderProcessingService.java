package marz.service;

import marz.model.Order;

import java.util.ArrayList;
import java.util.Scanner;

public class OrderProcessingService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PACKED  = "PACKED";
    private static final String STATUS_SHIPPED = "SHIPPED";
    private static final String STATUS_DELIVERED = "DELIVERED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    private static final int MIN_ORDER_ID_LENGTH = 3;

    private final ArrayList<Order> orders = new ArrayList<>();

    public void takeUserInput(Scanner scanner) {
        orders.clear();

        boolean keepGoing = true;
        while (keepGoing) {
            System.out.println("\n--- Order Management Menu (Admin) ---");
            System.out.println("1. Create Order");
            System.out.println("2. Update Order Status");
            System.out.println("3. Show All Orders");
            System.out.println("4. Exit Order Management");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Order Id: ");
                String orderId = scanner.nextLine();
                System.out.print("Customer Username: ");
                String customerUsername = scanner.nextLine();
                System.out.print("Amount: ");
                String amountInput = scanner.nextLine();

                double amount = Double.parseDouble(amountInput);
                createOrder(orderId, customerUsername, amount);

            } else if (choice.equals("2")) {
                System.out.print("Order Id: ");
                String orderId = scanner.nextLine();
                System.out.print("New Status (PACKED / SHIPPED / DELIVERED / CANCELLED): ");
                String newStatus = scanner.nextLine().toUpperCase().trim();
                updateOrderStatus(orderId, newStatus);

            } else if (choice.equals("3")) {
                showAllOrders();

            } else if (choice.equals("4")) {
                System.out.println("Exiting Order Management...");
                keepGoing = false;

            } else {
                System.out.println("Invalid Option");
            }
        }
    }

    // create() - checks pulled into isCreateOrderInputValid(), printing pulled into printCreateOrderSuccess()
    public void createOrder(String orderId, String customerUsername, double amount) {
        System.out.println("================================");
        System.out.println("Creating Order: " + orderId);

        if (!isCreateOrderInputValid(orderId, amount)) {
            System.out.println("Order Not Created");
            System.out.println("================================");
            return;
        }

        if (findOrderIndex(orderId) != -1) {
            System.out.println("Order Id Already Exists");
            System.out.println("Order Not Created");
            System.out.println("================================");
            return;
        }

        orders.add(new Order(orderId, customerUsername, amount));
        printCreateOrderSuccess(customerUsername, amount);
    }

    // update() - status transitions extracted into applyStatusTransition()
    public void updateOrderStatus(String orderId, String newStatus) {
        System.out.println("================================");
        System.out.println("Updating Order: " + orderId);

        int index = findOrderIndex(orderId);
        if (index == -1) {
            System.out.println("Order Not Found");
            System.out.println("================================");
            return;
        }

        Order order = orders.get(index);
        String currentStatus = order.getStatus();

        if (currentStatus.equals(STATUS_DELIVERED) || currentStatus.equals(STATUS_CANCELLED)) {
            System.out.println("Cannot Update Order, It Is Already " + currentStatus);
            System.out.println("================================");
            return;
        }

        applyStatusTransition(order, currentStatus, newStatus);
        System.out.println("================================");
    }

    public void showAllOrders() {
        System.out.println("================================");
        System.out.println("ALL ORDERS");

        for (Order order : orders) {
            System.out.println("--------------------------------");
            System.out.println("Order Id: "  + order.getOrderId());
            System.out.println("Customer: "  + order.getCustomerUsername());
            System.out.println("Amount: "    + order.getAmount());
            System.out.println("Status: "    + order.getStatus());
        }

        System.out.println("================================");
    }

    
    public Order findOrder(String orderId) {
        int index = findOrderIndex(orderId);
        return (index != -1) ? orders.get(index) : null;
    }

    private boolean isCreateOrderInputValid(String orderId, double amount) {
        boolean valid = true;

        if (orderId.length() < MIN_ORDER_ID_LENGTH) {
            System.out.println("Invalid Order Id");
            valid = false;
        }
        if (amount <= 0) {
            System.out.println("Order Amount Must Be Greater Than Zero");
            valid = false;
        }

        return valid;
    }

    private void applyStatusTransition(Order order, String currentStatus, String newStatus) {
        if (newStatus.equals(STATUS_PACKED)) {
            if (currentStatus.equals(STATUS_PENDING)) {
                order.setStatus(STATUS_PACKED);
                System.out.println("Order Status Changed To PACKED");
            } else {
                System.out.println("Cannot Move To PACKED From " + currentStatus);
            }
        } else if (newStatus.equals(STATUS_SHIPPED)) {
            if (currentStatus.equals(STATUS_PACKED)) {
                order.setStatus(STATUS_SHIPPED);
                System.out.println("Order Status Changed To SHIPPED");
                System.out.println("Sending Tracking Number To Customer...");
            } else {
                System.out.println("Cannot Move To SHIPPED From " + currentStatus);
            }
        } else if (newStatus.equals(STATUS_DELIVERED)) {
            if (currentStatus.equals(STATUS_SHIPPED)) {
                order.setStatus(STATUS_DELIVERED);
                System.out.println("Order Status Changed To DELIVERED");
                System.out.println("Requesting Customer Feedback...");
            } else {
                System.out.println("Cannot Move To DELIVERED From " + currentStatus);
            }
        } else if (newStatus.equals(STATUS_CANCELLED)) {
            order.setStatus(STATUS_CANCELLED);
            System.out.println("Order Status Changed To CANCELLED");
            System.out.println("Processing Refund If Applicable...");
        } else {
            System.out.println("Invalid Status Requested");
        }
    }

    private void printCreateOrderSuccess(String customerUsername, double amount) {
        System.out.println("Order Created Successfully");
        System.out.println("Customer: " + customerUsername);
        System.out.println("Amount: "   + amount);
        System.out.println("Sending Order Confirmation Email...");
        System.out.println("Notifying Seller Dashboard...");
        System.out.println("================================");
    }

    private int findOrderIndex(String orderId) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equals(orderId)) {
                return i;
            }
        }
        return -1;
    }
}
