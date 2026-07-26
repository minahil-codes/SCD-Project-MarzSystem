package marz.service;

import marz.model.Transaction;
import marz.Session;
import marz.exception.EntityNotFoundException;
import marz.exception.InvalidInputException;
import marz.exception.InvalidStatusTransitionException;
import marz.exception.UnauthorizedAccessException;

import java.util.ArrayList;
import java.util.Scanner;

public class PaymentService {

    private static final String METHOD_CARD   = "CARD";
    private static final String METHOD_CASH   = "CASH";
    private static final String METHOD_ONLINE = "ONLINE";

    private static final String STATUS_PAID     = "PAID";
    private static final String STATUS_REFUNDED = "REFUNDED";

    private static final double CARD_FEE_RATE   = 0.02;
    private static final double ONLINE_FEE_RATE = 0.015;
    private static final double CASH_FEE_RATE   = 0.0;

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

                try {
                    // Built-in exception: NumberFormatException guards the parse.
                    double amount = Double.parseDouble(amountInput);
                    processPayment(orderId, amount, method);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid Amount: Please Enter A Numeric Value");
                }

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

        try {
            ensureOrderExists(orderId);
            ensureNotAlreadyPaid(orderId);
            validatePaymentInput(amount, paymentMethod);

            double processingFee = calculateProcessingFee(amount, paymentMethod);
            System.out.println("Processing Fee: " + processingFee);

            double totalPayable = amount + processingFee;
            System.out.println("Total Payable: " + totalPayable);

            simulatePaymentGateway(paymentMethod);

            transactions.add(new Transaction(orderId, totalPayable, paymentMethod));

            System.out.println("Sending Payment Confirmation SMS...");
            System.out.println("Saving Transaction Record...");
            System.out.println("================================");

        } catch (EntityNotFoundException | InvalidStatusTransitionException e) {
            // These messages already carry a "Payment Failed: ..." prefix,
            // matching the original single-line output exactly.
            System.out.println(e.getMessage());
            System.out.println("================================");
        } catch (InvalidInputException e) {
            // validatePaymentInput's message has no prefix, so the generic
            // "Payment Failed" line is added here — same as the original.
            System.out.println(e.getMessage());
            System.out.println("Payment Failed");
            System.out.println("================================");
        }
    }

    public void processRefund(String orderId) {
        System.out.println("================================");
        System.out.println("Processing Refund For Order: " + orderId);

        try {
            ensureAdministrator();
            Transaction transaction = findTransactionOrThrow(orderId);
            ensureNotAlreadyRefunded(transaction);

            System.out.println("Refund Amount: " + transaction.getTotalAmountPaid());
            simulateRefundGateway(transaction.getPaymentMethod());

            transaction.setStatus(STATUS_REFUNDED);

            System.out.println("Refund Processed Successfully");
            System.out.println("Notifying Customer Of Refund...");
            System.out.println("================================");

        } catch (UnauthorizedAccessException | EntityNotFoundException | InvalidStatusTransitionException e) {
            System.out.println(e.getMessage());
            System.out.println("================================");
        }
    }

    // ── private helpers ──────────────────────────────────────

    private void ensureOrderExists(String orderId) throws EntityNotFoundException {
        boolean exists = (orderService == null) || (orderService.findOrder(orderId) != null);
        if (!exists) {
            throw new EntityNotFoundException("Payment Failed: Order ID does not exist");
        }
    }

    private void ensureNotAlreadyPaid(String orderId) throws InvalidStatusTransitionException {
        if (isAlreadyPaid(orderId)) {
            throw new InvalidStatusTransitionException("Payment Failed: Order has already been paid.");
        }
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

    private void validatePaymentInput(double amount, String paymentMethod) throws InvalidInputException {
        StringBuilder errors = new StringBuilder();

        if (amount <= 0) {
            errors.append("Invalid Payment Amount").append('\n');
        }
        if (!isValidPaymentMethod(paymentMethod)) {
            errors.append("Unsupported Payment Method").append('\n');
        }

        if (errors.length() > 0) {
            throw new InvalidInputException(errors.toString().trim());
        }
    }

    private boolean isValidPaymentMethod(String method) {
        return method.equals(METHOD_CARD)
            || method.equals(METHOD_CASH)
            || method.equals(METHOD_ONLINE);
    }

    private void ensureAdministrator() throws UnauthorizedAccessException {
        if (!Session.getRole().equals("ADMINISTRATOR")) {
            throw new UnauthorizedAccessException("Access Denied! Only administrators can process refunds.");
        }
    }

    private Transaction findTransactionOrThrow(String orderId) throws EntityNotFoundException {
        int index = findTransactionIndex(orderId);
        if (index == -1) {
            throw new EntityNotFoundException("Transaction Not Found");
        }
        return transactions.get(index);
    }

    private void ensureNotAlreadyRefunded(Transaction transaction) throws InvalidStatusTransitionException {
        if (transaction.getStatus().equals(STATUS_REFUNDED)) {
            throw new InvalidStatusTransitionException("Transaction Already Refunded");
        }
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
