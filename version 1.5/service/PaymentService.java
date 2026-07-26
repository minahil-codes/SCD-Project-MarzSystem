package marz.service;

import marz.model.Transaction;
import marz.Session;

import java.util.ArrayList;
import java.util.Scanner;

public class PaymentService {

    private static final String METHOD_CARD = "CARD";
    private static final String METHOD_CASH = "CASH";
    private static final String METHOD_ONLINE = "ONLINE";

    private static final String STATUS_PAID = "PAID";
    private static final String STATUS_REFUNDED = "REFUNDED";

    private static final double CARD_FEE_RATE = 0.02;
    private static final double ONLINE_FEE_RATE = 0.015;
    private static final double CASH_FEE_RATE = 0.0;

    private final ArrayList<Transaction>  transactions = new ArrayList<>();
    private final OrderProcessingService  orderService;

    public PaymentService(OrderProcessingService orderService) {
        this.orderService = orderService;
    }

    public void takeUserInput(Scanner scanner) {
        transactions.clear();

        boolean keepGoing = true;
        while (keepGoing) {
            System.out.println("\n--- Payment Menu ---");
            System.out.println("1. Process Payment");
            System.out.println("2. Refund Payment");
            System.out.println("3. Exit Payment Menu");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Order Id: ");
                String orderId = scanner.nextLine();
                System.out.print("Amount: ");
                String amountInput = scanner.nextLine();
                System.out.print("Method (CARD / CASH / ONLINE): ");
                String method = scanner.nextLine().toUpperCase().trim();

                double amount = Double.parseDouble(amountInput);
                processPayment(orderId, amount, method);

            } else if (choice.equals("2")) {
                System.out.print("Order Id To Refund: ");
                String orderId = scanner.nextLine();
                processRefund(orderId);

            } else if (choice.equals("3")) {
                System.out.println("Exiting Payment Menu...");
                keepGoing = false;

            } else {
                System.out.println("Invalid Option");
            }
        }
    }

  
    public void processPayment(String orderId, double amount, String paymentMethod) {
        System.out.println("================================");
        System.out.println("Processing Payment For Order: " + orderId);

        if (orderService != null && orderService.findOrder(orderId) == null) {
            System.out.println("Payment Failed: Order ID does not exist");
            System.out.println("================================");
            return;
        }

        if (isAlreadyPaid(orderId)) {
            System.out.println("Payment Failed: Order has already been paid.");
            System.out.println("================================");
            return;
        }

        if (!isPaymentInputValid(amount, paymentMethod)) {
            System.out.println("Payment Failed");
            System.out.println("================================");
            return;
        }

        double processingFee = calculateProcessingFee(amount, paymentMethod);
        System.out.println("Processing Fee: " + processingFee);

        double totalPayable = amount + processingFee;
        System.out.println("Total Payable: " + totalPayable);

        simulatePaymentGateway(paymentMethod);

        transactions.add(new Transaction(orderId, totalPayable, paymentMethod));

        System.out.println("Sending Payment Confirmation SMS...");
        System.out.println("Saving Transaction Record...");
        System.out.println("================================");
    }

    public void processRefund(String orderId) {
        System.out.println("================================");
        System.out.println("Processing Refund For Order: " + orderId);

        if (!Session.getRole().equals("ADMINISTRATOR")) {
            System.out.println("Access Denied! Only administrators can process refunds.");
            System.out.println("================================");
            return;
        }

        int index = findTransactionIndex(orderId);
        if (index == -1) {
            System.out.println("Transaction Not Found");
            System.out.println("================================");
            return;
        }

        Transaction transaction = transactions.get(index);

        if (transaction.getStatus().equals(STATUS_REFUNDED)) {
            System.out.println("Transaction Already Refunded");
            System.out.println("================================");
            return;
        }

        System.out.println("Refund Amount: " + transaction.getTotalAmountPaid());
        simulateRefundGateway(transaction.getPaymentMethod());

        transaction.setStatus(STATUS_REFUNDED);

        System.out.println("Refund Processed Successfully");
        System.out.println("Notifying Customer Of Refund...");
        System.out.println("================================");
    }


    private boolean isAlreadyPaid(String orderId) {
        for (Transaction transaction : transactions) {
            if (transaction.getOrderId().equals(orderId)
                    && transaction.getStatus().equals(STATUS_PAID)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPaymentInputValid(double amount, String paymentMethod) {
        boolean valid = true;

        if (amount <= 0) {
            System.out.println("Invalid Payment Amount");
            valid = false;
        }
        if (!isValidPaymentMethod(paymentMethod)) {
            System.out.println("Unsupported Payment Method");
            valid = false;
        }

        return valid;
    }

    private boolean isValidPaymentMethod(String method) {
        return method.equals(METHOD_CARD)
            || method.equals(METHOD_CASH)
            || method.equals(METHOD_ONLINE);
    }

    private double calculateProcessingFee(double amount, String paymentMethod) {
        if (paymentMethod.equals(METHOD_CARD))   return amount * CARD_FEE_RATE;
        if (paymentMethod.equals(METHOD_ONLINE)) return amount * ONLINE_FEE_RATE;
        return amount * CASH_FEE_RATE;
    }

    private void simulatePaymentGateway(String paymentMethod) {
        if (paymentMethod.equals(METHOD_CARD)) {
            System.out.println("Connecting To Card Gateway...");
            System.out.println("Verifying Card Details...");
            System.out.println("Deducting Amount...");
            System.out.println("Payment Successful");
        } else if (paymentMethod.equals(METHOD_CASH)) {
            System.out.println("Receiving Cash From Delivery Agent...");
            System.out.println("Generating Cash Receipt...");
            System.out.println("Payment Successful");
        } else if (paymentMethod.equals(METHOD_ONLINE)) {
            System.out.println("Connecting To Online Banking Gateway...");
            System.out.println("Verifying Transaction...");
            System.out.println("Payment Successful");
        }
    }

    private void simulateRefundGateway(String paymentMethod) {
        if (paymentMethod.equals(METHOD_CARD)) {
            System.out.println("Reversing Amount To Original Card...");
        } else if (paymentMethod.equals(METHOD_ONLINE)) {
            System.out.println("Reversing Amount To Bank Account...");
        } else if (paymentMethod.equals(METHOD_CASH)) {
            System.out.println("Processing Manual Cash Refund...");
        }
    }

    private int findTransactionIndex(String orderId) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getOrderId().equals(orderId)) {
                return i;
            }
        }
        return -1;
    }
}
