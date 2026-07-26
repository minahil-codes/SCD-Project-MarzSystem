package marz;

import marz.service.UserAuthenticationService;
import marz.service.ProductManagementService;
import marz.service.ShoppingCartService;
import marz.service.OrderProcessingService;
import marz.service.PaymentService;

import java.util.Scanner;

/**
 * MarzSystem — application entry point for version 2.1.
 *
 * Module 2 (Product Management) now catches UnauthorizedAccessException,
 * InvalidInputException, DuplicateEntityException, EntityNotFoundException,
 * and IllegalArgumentException internally, in addition to Module 1's
 * exception handling from version 2.1. The outer try/catch below is a
 * last-resort safety net only.
 */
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

        // ── Module 1: Authentication ──────────────────────────
        System.out.println("\n>>> MODULE 1: USER AUTHENTICATION <<<");
        UserAuthenticationService authService = new UserAuthenticationService();
        authService.takeUserInput(scanner);

        if (!Session.isActive()) {
            System.out.println("No active session. Exiting...");
            return;
        }

        // ── Module 2: Product Management ─────────────────────
        System.out.println("\n>>> MODULE 2: PRODUCT MANAGEMENT <<<");
        ProductManagementService productService = new ProductManagementService();

        if (Session.getRole().equals("SELLER") || Session.getRole().equals("ADMINISTRATOR")) {
            productService.takeUserInput(scanner);
        } else {
            System.out.println("Notice: Product management skipped because you are not a SELLER or ADMINISTRATOR.");
        }

        // ── Module 3: Shopping Cart ────────────────────────────
        System.out.println("\n>>> MODULE 3: SHOPPING CART <<<");
        ShoppingCartService cartService = new ShoppingCartService(productService);
        if (Session.getRole().equals("CUSTOMER")) {
            cartService.takeUserInput(scanner);
        } else {
            System.out.println("Notice: Cart inputs skipped because you are not logged in as a CUSTOMER.");
        }

        // ── Module 4: Order Processing ─────────────────────────
        System.out.println("\n>>> MODULE 4: ORDER PROCESSING <<<");
        OrderProcessingService orderService = new OrderProcessingService();
        if (Session.getRole().equals("ADMINISTRATOR")) {
            orderService.takeUserInput(scanner);
        } else {
            System.out.println("Notice: Order processing skipped because you are not an ADMINISTRATOR.");
        }

        // ── Module 5: Payment ──────────────────────────────────
        System.out.println("\n>>> MODULE 5: PAYMENT PROCESSING <<<");
        PaymentService paymentService = new PaymentService(orderService);
        paymentService.takeUserInput(scanner);

        printBanner("ALL MODULES EXECUTED");
    }

    private static void printBanner(String message) {
        System.out.println("################################");
        System.out.println("   " + message + "   ");
        System.out.println("################################");
    }
}
