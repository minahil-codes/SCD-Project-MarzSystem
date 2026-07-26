package marz;
import marz.service.UserAuthenticationService;
import java.util.Scanner;

/**
 * MarzSystem — demo entry point for version 1.1.
 *
 * At this stage only Module 1 (User Authentication) has been refactored,
 * so this driver only exercises that module.
 */
public class MarzSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("################################");
        System.out.println("   MARZ E-COMMERCE SYSTEM DEMO   ");
        System.out.println("################################");

        System.out.println("\n>>> MODULE 1: USER AUTHENTICATION <<<");
        UserAuthenticationService authService = new UserAuthenticationService();
        authService.takeUserInput(scanner);

        scanner.close();
    }
}
