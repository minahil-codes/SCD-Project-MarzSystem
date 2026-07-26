package marz.service;

import marz.model.User;
import marz.Session;
import marz.exception.AccountLockedException;
import marz.exception.DuplicateEntityException;
import marz.exception.EntityNotFoundException;
import marz.exception.InvalidInputException;

import java.util.ArrayList;
import java.util.Scanner;

public class UserAuthenticationService {

    private static final int    MIN_USERNAME_LENGTH = 5;
    private static final int    MIN_PASSWORD_LENGTH = 6;
    private static final int    MAX_FAILED_ATTEMPTS = 3;

    private static final String ROLE_CUSTOMER      = "CUSTOMER";
    private static final String ROLE_SELLER        = "SELLER";
    private static final String ROLE_ADMINISTRATOR = "ADMINISTRATOR";

    private final ArrayList<User> users = new ArrayList<>();

    public void takeUserInput(Scanner scanner) {
        users.clear();
        Session.clear();

        System.out.println("\n--- Enter A New User To Register ---");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("Role (CUSTOMER / SELLER / ADMINISTRATOR): ");
        String role = scanner.nextLine().toUpperCase().trim();
        registerUser(username, password, role);

        System.out.println("\n--- Try Logging In With That User ---");
        System.out.print("Username: ");
        String loginUsername = scanner.nextLine();
        System.out.print("Password: ");
        String loginPassword = scanner.nextLine();
        loginUser(loginUsername, loginPassword);
    }

    public void registerUser(String username, String password, String role) {
        System.out.println("================================");
        System.out.println("Registering User: " + username);

        try {
            validateRegistrationInput(username, password, role);
            ensureUsernameAvailable(username);

            users.add(new User(username, password, role));
            printRegistrationSuccess(username, role);

        } catch (InvalidInputException e) {
            // User-defined checked exception; message text matches what
            // the old validation branch used to print, in the same order.
            System.out.println(e.getMessage());
            System.out.println("Registration Failed");
            System.out.println("================================");
        } catch (DuplicateEntityException e) {
            // "Username Already Exists" stands alone in the original —
            // no "Registration Failed" line follows it.
            System.out.println(e.getMessage());
            System.out.println("================================");
        }
    }

    public void loginUser(String username, String password) {
        System.out.println("================================");
        System.out.println("Login Attempt For: " + username);

        try {
            User user = findUserOrThrow(username);
            ensureAccountNotLocked(user);

            if (user.getPassword().equals(password)) {
                processSuccessfulLogin(user);
            } else {
                processFailedLogin(user);
            }

        } catch (EntityNotFoundException | AccountLockedException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("================================");
    }

    // ── private helpers ──────────────────────────────────────

    private void validateRegistrationInput(String username, String password, String role)
            throws InvalidInputException {
        StringBuilder errors = new StringBuilder();

        if (username.length() < MIN_USERNAME_LENGTH) {
            errors.append("Username too short").append('\n');
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            errors.append("Password too short").append('\n');
        }
        if (!containsDigit(password)) {
            errors.append("Password must have a digit").append('\n');
        }
        if (!isValidRole(role)) {
            errors.append("Invalid Role").append('\n');
        }

        if (errors.length() > 0) {
            throw new InvalidInputException(errors.toString().trim());
        }
    }

    private void ensureUsernameAvailable(String username) throws DuplicateEntityException {
        if (findUserIndex(username) != -1) {
            throw new DuplicateEntityException("Username Already Exists");
        }
    }

    private User findUserOrThrow(String username) throws EntityNotFoundException {
        int index = findUserIndex(username);
        if (index == -1) {
            throw new EntityNotFoundException("User Not Found");
        }
        return users.get(index);
    }

    private void ensureAccountNotLocked(User user) throws AccountLockedException {
        if (isAccountLocked(user)) {
            throw new AccountLockedException("Account Locked Due To Too Many Failed Attempts");
        }
    }

    private boolean containsDigit(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isDigit(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidRole(String role) {
        return role.equals(ROLE_CUSTOMER)
            || role.equals(ROLE_SELLER)
            || role.equals(ROLE_ADMINISTRATOR);
    }

    private boolean isAccountLocked(User user) {
        return user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS;
    }

    private void processSuccessfulLogin(User user) {
        user.resetFailedAttempts();
        Session.start(user.getUsername(), user.getRole());
        System.out.println("Login Successful");
        System.out.println("Welcome " + user.getUsername());
        System.out.println("Role: " + user.getRole());
        printDashboardMessage(user.getRole());
    }

    private void printDashboardMessage(String role) {
        if (role.equals(ROLE_ADMINISTRATOR)) {
            System.out.println("Loading Admin Dashboard...");
        } else if (role.equals(ROLE_SELLER)) {
            System.out.println("Loading Seller Dashboard...");
        } else {
            System.out.println("Loading Customer Dashboard...");
        }
    }

    private void processFailedLogin(User user) {
        user.incrementFailedAttempts();
        int attempts = user.getFailedLoginAttempts();
        System.out.println("Incorrect Password");
        System.out.println("Failed Attempts: " + attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            System.out.println("Account Has Been Locked");
        }
    }

    private void printRegistrationSuccess(String username, String role) {
        System.out.println("User Registered Successfully");
        System.out.println("Role Assigned: " + role);
        System.out.println("Sending Welcome Email...");
        System.out.println("Email Sent To: " + username + "@marz.com");
        System.out.println("================================");
    }

    private int findUserIndex(String username) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(username)) {
                return i;
            }
        }
        return -1;
    }
}
