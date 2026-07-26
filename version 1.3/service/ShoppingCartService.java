package marz.service;

import marz.model.CartItem;
import marz.model.Product;
import java.util.ArrayList;
import java.util.Scanner;

public class ShoppingCartService {

    private static final double HIGH_VALUE_SUBTOTAL_THRESHOLD = 2000.0;
    private static final double HIGH_VALUE_TAX_RATE = 0.10;
    private static final double STANDARD_TAX_RATE = 0.05;
    private static final double MEMBER_DISCOUNT_RATE = 0.15;

    private final ArrayList<CartItem> cartItems = new ArrayList<>();

    // Linkage: uses productService.findProduct() instead of reaching into
    // the product module's public arrays directly.
    private final ProductManagementService productService;

    public ShoppingCartService(ProductManagementService productService) {
        this.productService = productService;
    }

    public void takeUserInput(Scanner scanner) {
        cartItems.clear();

        boolean keepShopping = true;

        while (keepShopping) {
            System.out.println("\n--- Shopping Cart Menu ---");
            System.out.println("1. Add Item To Cart");
            System.out.println("2. Remove Item From Cart");
            System.out.println("3. Checkout");
            System.out.println("4. Exit Shopping Cart");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Item Name: ");
                String name = scanner.nextLine();

                Product product = productService.findProduct(name);
                if (product == null) {
                    System.out.println("Error: That product doesn't exist in our Product catalog!");
                    continue;
                }

                System.out.print("Quantity: ");
                int quantity = Integer.parseInt(scanner.nextLine());

                if (product.getStock() < quantity) {
                    System.out.println("Failed: Insufficient inventory! Available stock is: " + product.getStock());
                    continue;
                }

                addItem(name, product.getPrice(), quantity, product.getCategory());

                System.out.println("\n--- What Next? ---");
                System.out.println("1. Continue Shopping");
                System.out.println("2. Checkout");
                System.out.print("Choose an option: ");
                String nextStep = scanner.nextLine();

                if (nextStep.equals("2")) {
                    System.out.print("User Type (member / guest): ");
                    String userType = scanner.nextLine();
                    checkout(userType);
                    keepShopping = false;
                }

            } else if (choice.equals("2")) {
                System.out.print("Item Name To Remove: ");
                String name = scanner.nextLine();
                removeItem(name);

            } else if (choice.equals("3")) {
                System.out.print("User Type (member / guest): ");
                String userType = scanner.nextLine();
                checkout(userType);
                keepShopping = false;

            } else if (choice.equals("4")) {
                System.out.println("Exiting Shopping Cart...");
                keepShopping = false;

            } else {
                System.out.println("Invalid Option");
            }
        }
    }

    public void addItem(String name, double unitPrice, int quantity, String category) {
        System.out.println("================================");
        System.out.println("Adding To Cart: " + name);

        if (!isAddItemInputValid(name, unitPrice, quantity)) {
            System.out.println("Item Not Added To Cart");
            System.out.println("================================");
            return;
        }

        Product product = productService.findProduct(name);
        if (product == null) {
            System.out.println("Item Not Added To Cart, Product Not In Catalog");
            System.out.println("================================");
            return;
        }

        int existingCartIndex   = findCartIndex(name);
        int currentCartQuantity = (existingCartIndex != -1) ? cartItems.get(existingCartIndex).getQuantity() : 0;

        if (product.getStock() < (currentCartQuantity + quantity)) {
            System.out.println("Item Not Added To Cart, Insufficient Stock");
            System.out.println("================================");
            return;
        }

        if (existingCartIndex != -1) {
            int updatedQuantity = currentCartQuantity + quantity;
            cartItems.get(existingCartIndex).setQuantity(updatedQuantity);
            System.out.println("Item Already In Cart, Quantity Updated To: " + updatedQuantity);
            System.out.println("================================");
            return;
        }

        cartItems.add(new CartItem(name, unitPrice, quantity, category));
        System.out.println("Item Added To Cart Successfully");
        System.out.println("================================");
    }

    // remove item - reuses findCartIndex() instead of a separate lookup loop
    public void removeItem(String name) {
        System.out.println("================================");
        System.out.println("Removing From Cart: " + name);

        int index = findCartIndex(name);
        if (index == -1) {
            System.out.println("Item Not Found In Cart");
            System.out.println("================================");
            return;
        }

        cartItems.remove(index);
        System.out.println("Item Removed From Cart");
        System.out.println("================================");
    }

    // checkout - stock check, subtotal/tax/discount extracted into dedicated helpers
    public void checkout(String userType) {
        System.out.println("================================");
        System.out.println("CART CHECKOUT");

        if (cartItems.isEmpty()) {
            System.out.println("Cart Is Empty, Nothing To Checkout");
            System.out.println("================================");
            return;
        }

        if (!isStockSufficientForCheckout()) {
            System.out.println("================================");
            return;
        }

        double subtotal = printItemsAndCalculateSubtotal();
        System.out.println("Subtotal: " + subtotal);

        double tax = calculateTax(subtotal);
        System.out.println("Tax: " + tax);

        double total = applyDiscount(subtotal + tax, userType);
        System.out.println("Final Total: " + total);

        System.out.println("Generating Invoice...");
        System.out.println("Clearing Cart...");
        cartItems.clear();

        System.out.println("Checkout Completed Successfully");
        System.out.println("================================");
    }


    private boolean isAddItemInputValid(String name, double unitPrice, int quantity) {
        boolean valid = true;

        if (name.length() < 2) {
            System.out.println("Invalid Item Name");
            valid = false;
        }
        if (unitPrice <= 0) {
            System.out.println("Invalid Price");
            valid = false;
        }
        if (quantity <= 0) {
            System.out.println("Quantity Must Be Greater Than Zero");
            valid = false;
        }

        return valid;
    }

    private boolean isStockSufficientForCheckout() {
        for (CartItem item : cartItems) {
            Product product = productService.findProduct(item.getName());
            if (product != null && product.getStock() < item.getQuantity()) {
                System.out.println("Checkout Failed: Insufficient stock for " + item.getName());
                return false;
            }
        }
        return true;
    }

    private double printItemsAndCalculateSubtotal() {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            double lineTotal = item.getLineTotal();
            System.out.println(item.getName() + " x" + item.getQuantity() + " = " + lineTotal);
            subtotal += lineTotal;
            deductProductStock(item);
        }
        return subtotal;
    }

    private void deductProductStock(CartItem item) {
        Product product = productService.findProduct(item.getName());
        if (product != null) {
            product.deductStock(item.getQuantity());
        }
    }

    private double calculateTax(double subtotal) {
        return (subtotal > HIGH_VALUE_SUBTOTAL_THRESHOLD)
            ? subtotal * HIGH_VALUE_TAX_RATE
            : subtotal * STANDARD_TAX_RATE;
    }

    private double applyDiscount(double total, String userType) {
        if (userType.equals("member")) {
            System.out.println("Member Discount Applied");
            return total - (total * MEMBER_DISCOUNT_RATE);
        } else if (userType.equals("guest")) {
            System.out.println("No Discount For Guest Users");
        } else {
            System.out.println("Unknown User Type, No Discount Applied");
        }
        return total;
    }

    private int findCartIndex(String name) {
        for (int i = 0; i < cartItems.size(); i++) {
            if (cartItems.get(i).getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }
}
