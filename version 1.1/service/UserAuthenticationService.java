package marz.service;
import marz.model.User;
import marz.Session;
import java.util.ArrayList;
import java.util.Scanner;

public class UserAuthenticationService {

    private static final int MIN_USERNAME_LENGTH = 5;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_FAILED_ATTEMPTS = 3;

    private static final String ROLE_CUSTOMER = "CUSTOMER";
    private static final String ROLE_SELLER = "SELLER";
    private static final String ROLE_ADMINISTRATOR = "ADMINISTRATOR";
    private final ArrayList<User> users = new ArrayList<>();

    public void takeUserInput(Scanner scanner){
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

    // registration - validation, duplicate check, storage and printing pulled apart
    public void registerUser(String username, String password, String role) {
        System.out.println("================================");
        System.out.println("Registering User: " + username);

        if (!isRegistrationValid(username, password, role)) {
            System.out.println("Registration Failed");
            System.out.println("================================");
            return;
        }

        if (findUserIndex(username) != -1) {
            System.out.println("Username Already Exists");
            System.out.println("================================");
            return;
        }

        users.add(new User(username, password, role));
        printRegistrationSuccess(username, role);
    }

    // login - reuses findUserIndex(), lockout/success/failure split out
    public void loginUser(String username, String password) {
        System.out.println("================================");
        System.out.println("Login Attempt For: " + username);

        int index = findUserIndex(username);

        if (index == -1) {
            System.out.println("User Not Found");
            System.out.println("================================");
            return;
        }

        User user = users.get(index);
        if (user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS) {
            System.out.println("Account Locked Due To Too Many Failed Attempts");
            System.out.println("================================");
            return;
        }

        if (user.getPassword().equals(password)) {
            processSuccessfulLogin(user);
        } else {
            processFailedLogin(user);
        }

        System.out.println("================================");
    }

    private boolean isRegistrationValid(String username, String password, String role) {
        boolean valid = true;

        if (username.length() < MIN_USERNAME_LENGTH) {
            System.out.println("Username too short");
            valid = false;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            System.out.println("Password too short");
            valid = false;
        }
        if (!containsDigit(password)) {
            System.out.println("Password must have a digit");
            valid = false;
        }
        if (!isValidRole(role)) {
            System.out.println("Invalid Role");
            valid = false;
        }
        return valid;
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
        return role.equals(ROLE_CUSTOMER)|| role.equals(ROLE_SELLER)|| role.equals(ROLE_ADMINISTRATOR);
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
