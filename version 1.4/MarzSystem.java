package marz;

import marz.service.OrderProcessingService;

import java.util.Scanner;

/**
 * MarzSystem — demo entry point for version 1.4.
 *
 * Only Module 4 (Order Processing) has been refactored by this point.
 * Starts an ADMINISTRATOR session manually so this module can be
 * exercised standalone.
 */
public class MarzSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Session.start("demoAdmin", "ADMINISTRATOR");

        System.out.println("################################");
        System.out.println("   MARZ E-COMMERCE SYSTEM DEMO   ");
        System.out.println("################################");

        System.out.println("\n>>> MODULE 4: ORDER PROCESSING <<<");
        OrderProcessingService orderService = new OrderProcessingService();
        orderService.takeUserInput(scanner);

        scanner.close();
    }
}
