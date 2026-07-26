package marz.service;

import marz.model.Order;
import marz.exception.DuplicateEntityException;
import marz.exception.EntityNotFoundException;
import marz.exception.InvalidInputException;
import marz.exception.InvalidStatusTransitionException;

import java.util.ArrayList;
import java.util.Scanner;

public class OrderProcessingService {

    private static final String STATUS_PENDING   = "PENDING";
    private static final String STATUS_PACKED    = "PACKED";
    private static final String STATUS_SHIPPED   = "SHIPPED";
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

                try {
                    // Built-in exception: NumberFormatException guards the parse.
                    double amount = Double.parseDouble(amountInput);
                    createOrder(orderId, customerUsername, amount);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid Amount: Please Enter A Numeric Value");
                }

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

    public void createOrder(String orderId, String customerUsername, double amount) {
        System.out.println("================================");
        System.out.println("Creating Order: " + orderId);

        try {
            validateCreateOrderInput(orderId, amount);
            ensureOrderDoesNotExist(orderId);

            orders.add(new Order(orderId, customerUsername, amount));
            printCreateOrderSuccess(customerUsername, amount);

        } catch (InvalidInputException | DuplicateEntityException e) {
            System.out.println(e.getMessage());
            System.out.println("Order Not Created");
            System.out.println("================================");
        }
    }

    public void updateOrderStatus(String orderId, String newStatus) {
        System.out.println("================================");
        System.out.println("Updating Order: " + orderId);

        try {
            Order order = findOrderOrThrow(orderId);
            String currentStatus = order.getStatus();

            ensureNotTerminal(currentStatus);
            applyStatusTransition(order, currentStatus, newStatus);
            System.out.println("================================");

        } catch (EntityNotFoundException | InvalidStatusTransitionException e) {
            System.out.println(e.getMessage());
            System.out.println("================================");
        }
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

    /** Typed lookup used by PaymentService — replaces direct array access. */
    public Order findOrder(String orderId) {
        int index = findOrderIndex(orderId);
        return (index != -1) ? orders.get(index) : null;
    }

    // ── private helpers ──────────────────────────────────────

    private void validateCreateOrderInput(String orderId, double amount) throws InvalidInputException {
        StringBuilder errors = new StringBuilder();

        if (orderId.length() < MIN_ORDER_ID_LENGTH) {
            errors.append("Invalid Order Id").append('\n');
        }
        if (amount <= 0) {
            errors.append("Order Amount Must Be Greater Than Zero").append('\n');
        }

        if (errors.length() > 0) {
            throw new InvalidInputException(errors.toString().trim());
        }
    }

    private void ensureOrderDoesNotExist(String orderId) throws DuplicateEntityException {
        if (findOrderIndex(orderId) != -1) {
            throw new DuplicateEntityException("Order Id Already Exists");
        }
    }

    private Order findOrderOrThrow(String orderId) throws EntityNotFoundException {
        int index = findOrderIndex(orderId);
        if (index == -1) {
            throw new EntityNotFoundException("Order Not Found");
        }
        return orders.get(index);
    }

    private void ensureNotTerminal(String status) throws InvalidStatusTransitionException {
        if (isTerminalStatus(status)) {
            throw new InvalidStatusTransitionException("Cannot Update Order, It Is Already " + status);
        }
    }

    private boolean isTerminalStatus(String status) {
        return status.equals(STATUS_DELIVERED) || status.equals(STATUS_CANCELLED);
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
