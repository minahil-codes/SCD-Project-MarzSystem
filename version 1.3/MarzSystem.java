package marz;

import marz.service.ProductManagementService;
import marz.service.ShoppingCartService;

import java.util.Scanner;

/**
 * MarzSystem — demo entry point for version 1.3.
 *
 * Only Module 3 (Shopping Cart) has been refactored by this point.
 * Starts a CUSTOMER session manually so this module can be exercised
 * standalone against a seeded Product catalog.
 */
public class MarzSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Session.start("demoCustomer", "CUSTOMER");

        System.out.println("################################");
        System.out.println("   MARZ E-COMMERCE SYSTEM DEMO   ");
        System.out.println("################################");

        System.out.println("\n>>> MODULE 3: SHOPPING CART <<<");
        ProductManagementService productService = new ProductManagementService();
        ShoppingCartService cartService = new ShoppingCartService(productService);
        cartService.takeUserInput(scanner);

        scanner.close();
    }
}
