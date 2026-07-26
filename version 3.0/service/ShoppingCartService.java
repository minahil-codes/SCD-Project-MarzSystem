package marz.service;

import marz.model.CartItem;
import marz.model.Product;
import marz.Session;
import marz.exception.EmptyCartException;
import marz.exception.EntityNotFoundException;
import marz.exception.InsufficientStockException;
import marz.exception.InvalidInputException;

import java.util.ArrayList;
import java.util.Scanner;

public class ShoppingCartService {

    private static final double HIGH_VALUE_SUBTOTAL_THRESHOLD = 2000.0;
    private static final double HIGH_VALUE_TAX_RATE           = 0.10;
    private static final double STANDARD_TAX_RATE             = 0.05;
    private static final double MEMBER_DISCOUNT_RATE          = 0.15;

    private final ArrayList<CartItem> cartItems = new ArrayList<>();
    private final ProductManagementService productService;
    private final OrderProcessingService orderService;

    public ShoppingCartService(ProductManagementService productService, OrderProcessingService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    public void takeUserInput(Scanner scanner) {
        cartItems.clear(); // Reset cart at the beginning of the customer's session
        boolean inShoppingCartModule = true;

        while (inShoppingCartModule) {
            // 1. Display the catalog immediately
            System.out.println("\n--- AVAILABLE PRODUCT CATALOG ---");
            productService.showAllProducts();

            // 2. Show top-level options
            System.out.println("\n--- Shopping Cart Main Menu ---");
            System.out.println("1. Add Item To Cart");
            System.out.println("2. Exit Shopping Cart Module");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                // Flow to add item
                System.out.print("Enter Item Name to add: ");
                String name = scanner.nextLine();

                Product product = productService.findProduct(name);
                if (product == null) {
                    System.out.println("Error: That product doesn't exist in our catalog!");
                    continue;
                }

                System.out.print("Quantity: ");
                int quantity;
                try {
                    // Built-in exception: NumberFormatException guards the parse
                    // that used to crash the whole program on bad input.
                    quantity = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid Quantity: Please Enter A Whole Number");
                    continue;
                }

                if (product.getStock() < quantity) {
                    System.out.println("Failed: Insufficient inventory! Available stock is: " + product.getStock());
                    continue;
                }

                // Call existing method to perform validation and add
                addItem(name, product.getPrice(), quantity, product.getCategory());

                // Post-Add routing loop
                boolean inPostAddState = true;
                while (inPostAddState) {
                    System.out.println("\n--- What Next? ---");
                    System.out.println("1. Continue Shopping (Add another item)");
                    System.out.println("2. Move to Cart");
                    System.out.print("Choose an option: ");
                    String nextChoice = scanner.nextLine();

                    if (nextChoice.equals("1")) {
                        // Exit the sub-loop to let the top-level loop display the catalog again
                        inPostAddState = false;
                    } else if (nextChoice.equals("2")) {
                        // Move to Cart Flow
                        boolean inCartMenu = true;
                        while (inCartMenu) {
                            // Display the cart and amounts first
                            displayCartContents();

                            System.out.println("\n--- Cart Management Menu ---");
                            System.out.println("1. Update Cart (Modify quantities/remove)");
                            System.out.println("2. Checkout");
                            System.out.println("3. Exit Cart (Back to Catalog)");
                            System.out.print("Choose an option: ");
                            String cartOption = scanner.nextLine();

                            if (cartOption.equals("1")) {
                                handleUpdateCart(scanner);
                            } else if (cartOption.equals("2")) {
                                System.out.print("User Type (member / guest): ");
                                String userType = scanner.nextLine();
                                checkout(userType);
                                // Exit the entire shopping system upon a successful checkout
                                inCartMenu = false;
                                inPostAddState = false;
                                inShoppingCartModule = false;
                            } else if (cartOption.equals("3")) {
                                // Exit Cart and drag user back to the Main Catalog Menu
                                inCartMenu = false;
                                inPostAddState = false;
                            } else {
                                System.out.println("Invalid Choice.");
                            }
                        }
                    } else {
                        System.out.println("Invalid Choice. Please choose 1 or 2.");
                    }
                }

            } else if (choice.equals("2")) {
                System.out.println("Exiting Shopping Cart Module...");
                inShoppingCartModule = false;
            } else {
                System.out.println("Invalid Option.");
            }
        }
    }

    // ── Cart Display Helper ──────────────────────────────────
    private void displayCartContents() {
        System.out.println("\n=================================");
        System.out.println("       YOUR SHOPPING CART        ");
        System.out.println("=================================");
        if (cartItems.isEmpty()) {
            System.out.println("Your cart is currently empty.");
            System.out.println("=================================");
            return;
        }
        double subtotal = 0;
        for (CartItem item : cartItems) {
            double lineTotal = item.getLineTotal();
            System.out.printf("- %s (%s) x%d @ $%.2f = $%.2f\n",
                item.getName(), item.getCategory(), item.getQuantity(), item.getUnitPrice(), lineTotal);
            subtotal += lineTotal;
        }
        System.out.printf("Current Subtotal: $%.2f\n", subtotal);
        System.out.println("=================================");
    }

    // ── Cart Modification Helper ─────────────────────────────
    private void handleUpdateCart(Scanner scanner) {
        try {
            ensureCartNotEmpty("Your cart is empty. Nothing to update!");

            System.out.print("Enter the name of the item to update: ");
            String name = scanner.nextLine();
            CartItem item = findCartItemOrThrow(name);

            System.out.println("Found: " + item.getName() + " (Current quantity in cart: " + item.getQuantity() + ")");
            System.out.print("Enter new quantity (0 to remove): ");

            int newQty;
            try {
                // Built-in exception: NumberFormatException guards the parse.
                newQty = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid Quantity: Please Enter A Whole Number");
                return;
            }

            if (newQty < 0) {
                System.out.println("Quantity cannot be negative. Update cancelled.");
                return;
            }

            if (newQty == 0) {
                cartItems.remove(item);
                System.out.println(item.getName() + " has been removed from your cart.");
                return;
            }

            // Validate stock logic for the new requested quantity
            Product product = productService.findProduct(name);
            if (product != null && product.getStock() < newQty) {
                throw new InsufficientStockException(
                    "Failed: Insufficient stock in catalog! Available stock is: " + product.getStock());
            }

            item.setQuantity(newQty);
            System.out.println("Cart updated! " + item.getName() + " quantity is now " + newQty + ".");

        } catch (EmptyCartException | EntityNotFoundException | InsufficientStockException e) {
            System.out.println(e.getMessage());
        }
    }

    public void addItem(String name, double unitPrice, int quantity, String category) {
        System.out.println("================================");
        System.out.println("Adding To Cart: " + name);

        try {
            validateAddItemInput(name, unitPrice, quantity);
            Product product = findProductOrThrow(name);

            int existingCartIndex   = findCartIndex(name);
            int currentCartQuantity = (existingCartIndex != -1) ? cartItems.get(existingCartIndex).getQuantity() : 0;

            if (product.getStock() < (currentCartQuantity + quantity)) {
                throw new InsufficientStockException("Item Not Added To Cart, Insufficient Stock");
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

        } catch (InvalidInputException e) {
            System.out.println(e.getMessage());
            System.out.println("Item Not Added To Cart");
            System.out.println("================================");
        } catch (EntityNotFoundException e) {
            System.out.println("Item Not Added To Cart, Product Not In Catalog");
            System.out.println("================================");
        } catch (InsufficientStockException e) {
            System.out.println(e.getMessage());
            System.out.println("================================");
        }
    }

    public void checkout(String userType) {
        System.out.println("================================");
        System.out.println("COMBINED CART CHECKOUT");

        try {
            ensureCartNotEmpty("Cart Is Empty, Nothing To Checkout");
            validateStockForCheckout();

            double subtotal = printItemsAndCalculateSubtotal();
            System.out.println("Subtotal: " + subtotal);

            double tax = calculateTax(subtotal);
            System.out.println("Tax: " + tax);

            double total = applyDiscount(subtotal + tax, userType);
            System.out.println("Final Combined Total: " + total);

            // Generate a valid unique Order ID (e.g., ORD-7345)
            String orderId = "ORD-" + (int)(Math.random() * 9000 + 1000);

            System.out.println("Generating Combined Invoice...");

            // Register the order inside OrderProcessingService automatically
            orderService.createOrder(orderId, Session.getUsername(), total);

            System.out.println("\n>>> Please write down your Order ID: " + orderId + " <<<");
            System.out.println("You will need this Order ID during Module 5: Payment Processing.");

            System.out.println("Clearing Cart...");
            cartItems.clear();
            System.out.println("Checkout Completed Successfully");
            System.out.println("================================");

        } catch (EmptyCartException e) {
            System.out.println(e.getMessage());
            System.out.println("================================");
        } catch (InsufficientStockException e) {
            System.out.println(e.getMessage());
            System.out.println("================================");
        }
    }

    // ── Private Helpers ──────────────────────────────────────

    private void ensureCartNotEmpty(String message) throws EmptyCartException {
        if (cartItems.isEmpty()) {
            throw new EmptyCartException(message);
        }
    }

    private CartItem findCartItemOrThrow(String name) throws EntityNotFoundException {
        int index = findCartIndex(name);
        if (index == -1) {
            throw new EntityNotFoundException("Item not found in your cart.");
        }
        return cartItems.get(index);
    }

    private Product findProductOrThrow(String name) throws EntityNotFoundException {
        Product product = productService.findProduct(name);
        if (product == null) {
            throw new EntityNotFoundException("Product not found");
        }
        return product;
    }

    private void validateAddItemInput(String name, double unitPrice, int quantity) throws InvalidInputException {
        StringBuilder errors = new StringBuilder();

        if (name.length() < 2) {
            errors.append("Invalid Item Name").append('\n');
        }
        if (unitPrice <= 0) {
            errors.append("Invalid Price").append('\n');
        }
        if (quantity <= 0) {
            errors.append("Quantity Must Be Greater Than Zero").append('\n');
        }

        if (errors.length() > 0) {
            throw new InvalidInputException(errors.toString().trim());
        }
    }

    private void validateStockForCheckout() throws InsufficientStockException {
        for (CartItem item : cartItems) {
            Product product = productService.findProduct(item.getName());
            if (product != null && product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException("Checkout Failed: Insufficient stock for " + item.getName());
            }
        }
    }

    private double printItemsAndCalculateSubtotal() {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            double lineTotal = item.getLineTotal();
            System.out.println("- " + item.getName() + " x" + item.getQuantity() + " = " + lineTotal);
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
        if (userType.equalsIgnoreCase("member")) {
            System.out.println("Member Discount Applied");
            return total - (total * MEMBER_DISCOUNT_RATE);
        } else if (userType.equalsIgnoreCase("guest")) {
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
