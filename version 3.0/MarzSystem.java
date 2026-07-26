package marz;

import marz.service.UserAuthenticationService;
import marz.service.ProductManagementService;
import marz.service.ShoppingCartService;
import marz.service.OrderProcessingService;
import marz.service.PaymentService;
import java.util.Scanner;


public class MarzSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            runApplication(scanner);
        } catch (Exception e) {
            
            System.out.println("An unexpected error occurred: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static void runApplication(Scanner scanner) {
        printBanner("MARZ E-COMMERCE SYSTEM DEMO");

        System.out.println("\n>>> MODULE 1: USER AUTHENTICATION <<<");
        UserAuthenticationService authService = new UserAuthenticationService();
        authService.takeUserInput(scanner);

        if (!Session.isActive()) {
            System.out.println("No active session. Exiting...");
            return;
        }

        System.out.println("\n>>> MODULE 2: PRODUCT MANAGEMENT <<<");
        ProductManagementService productService = new ProductManagementService();

        if (Session.getRole().equals("SELLER") || Session.getRole().equals("ADMINISTRATOR")) {
            productService.takeUserInput(scanner);
        } else {
            System.out.println("Notice: Product management skipped because you are not a SELLER or ADMINISTRATOR.");
        }

        // Create OrderProcessingService early so we can pass it to the Cart Service
        OrderProcessingService orderService = new OrderProcessingService();
        
        // Create the Shopping Cart Service
        ShoppingCartService cartService = new ShoppingCartService(productService, orderService);

        // ── Active Session Loop (Modules 3, 4, and 5) ──────────
        boolean systemRunning = true;
        while (systemRunning) {

            // ── Module 3: Shopping Cart ───────────────────────────
            System.out.println("\n>>> MODULE 3: SHOPPING CART <<<");
            if (Session.getRole().equals("CUSTOMER")) {
                cartService.takeUserInput(scanner);
            } else {
                System.out.println("Notice: Cart inputs skipped because you are not logged in as a CUSTOMER.");
            }

            // ── Module 4: Order Processing ────────────────────────
            System.out.println("\n>>> MODULE 4: ORDER PROCESSING <<<");
            if (Session.getRole().equals("ADMINISTRATOR")) {
                orderService.takeUserInput(scanner);
            } else {
                System.out.println("Notice: Order processing skipped because you are not an ADMINISTRATOR.");
            }

            // ── Module 5: Payment ─────────────────────────────────
            System.out.println("\n>>> MODULE 5: PAYMENT PROCESSING <<<");
            // FIX: Only prompt for payment if the logged-in user is a CUSTOMER
            if (Session.getRole().equals("CUSTOMER")) {
                PaymentService paymentService = new PaymentService(orderService);
                paymentService.takeUserInput(scanner);
            } else {
                System.out.println("Notice: Payment processing skipped because you are not a CUSTOMER.");
            }

            // ── Post-Payment Routing (Only for Customers) ─────────
            if (Session.getRole().equals("CUSTOMER")) {
                System.out.println("\n=================================");
                System.out.println("What would you like to do next?");
                System.out.println("1. Continue Shopping");
                System.out.println("2. Logout");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine();
                System.out.println("=================================");

                if (choice.equals("1")) {
                    System.out.println("Returning to Shopping Cart...");
                    // The loop continues, starting again at Module 3 (Shopping Cart)
                } else {
                    System.out.println("Logging out...");
                    Session.clear();
                    systemRunning = false; // Exits loop
                }
            } else {
             
                systemRunning = false;
            }
        }

        printBanner("ALL MODULES EXECUTED");
    }

    private static void printBanner(String message) {
        System.out.println("################################");
        System.out.println("   " + message + "   ");
        System.out.println("################################");
    }
}