package marz;

import marz.service.OrderProcessingService;
import marz.service.PaymentService;

import java.util.Scanner;

/**
 * MarzSystem — demo entry point for version 1.5.
 *
 * Only Module 5 (Payment) has been refactored by this point. An
 * OrderProcessingService is created alongside it so payments can be
 * linked to an order id, matching the module's real dependency.
 */
public class MarzSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Session.start("demoCustomer", "CUSTOMER");

        System.out.println("################################");
        System.out.println("   MARZ E-COMMERCE SYSTEM DEMO   ");
        System.out.println("################################");

        System.out.println("\n>>> MODULE 5: PAYMENT PROCESSING <<<");
        OrderProcessingService orderService = new OrderProcessingService();
        PaymentService paymentService = new PaymentService(orderService);
        paymentService.takeUserInput(scanner);

        scanner.close();
    }
}
