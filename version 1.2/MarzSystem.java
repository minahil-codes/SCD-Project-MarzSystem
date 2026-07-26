package marz;

import marz.service.ProductManagementService;

import java.util.Scanner;

/**
 * MarzSystem — demo entry point for version 1.2.
 *
 * Only Module 2 (Product Management) has been refactored by this point.
 * Module 1 normally establishes the active Session (see version 1.1) —
 * here a SELLER session is started manually so this module can be
 * exercised standalone.
 */
public class MarzSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Session.start("demoSeller", "SELLER");

        System.out.println("################################");
        System.out.println("   MARZ E-COMMERCE SYSTEM DEMO   ");
        System.out.println("################################");

        System.out.println("\n>>> MODULE 2: PRODUCT MANAGEMENT <<<");
        ProductManagementService productService = new ProductManagementService();
        productService.takeUserInput(scanner);

        scanner.close();
    }
}
