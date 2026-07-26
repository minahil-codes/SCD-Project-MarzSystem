package marz.service;

import marz.model.Product;
import marz.Session;
import marz.exception.DuplicateEntityException;
import marz.exception.EntityNotFoundException;
import marz.exception.InvalidInputException;
import marz.exception.UnauthorizedAccessException;

import java.util.ArrayList;
import java.util.Scanner;

public class ProductManagementService {

    private static final int    MIN_PRODUCT_NAME_LENGTH = 2;
    private static final int    LOW_STOCK_THRESHOLD     = 5;

    private static final String CATEGORY_ELECTRONICS = "ELECTRONICS";
    private static final String CATEGORY_CLOTHING    = "CLOTHING";
    private static final String CATEGORY_GROCERY     = "GROCERY";
    private static final String CATEGORY_BOOKS       = "BOOKS";

    private final ArrayList<Product> products = new ArrayList<>();

    public ProductManagementService() {
        seedProducts();
    }

    public void takeUserInput(Scanner scanner) {
        products.clear();
        seedProducts();

        boolean keepGoing = true;
        while (keepGoing) {
            System.out.println("\n--- Product Management Menu ---");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product");
            System.out.println("3. Remove Product");
            System.out.println("4. Show All Products");
            System.out.println("5. Exit Product Management");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Product Name: ");
                String name = scanner.nextLine();
                System.out.print("Category (ELECTRONICS / CLOTHING / GROCERY / BOOKS): ");
                String category = scanner.nextLine().toUpperCase().trim();
                System.out.print("Price: ");
                String priceInput = scanner.nextLine();
                System.out.print("Stock: ");
                String stockInput = scanner.nextLine();

                try {
                    // Built-in exception: NumberFormatException guards the
                    // numeric parsing that used to crash the whole program
                    // on bad input.
                    double price = Double.parseDouble(priceInput);
                    int    stock = Integer.parseInt(stockInput);
                    addProduct(name, category, price, stock, Session.getUsername());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid Price Or Stock: Please Enter Numeric Values Only");
                }

            } else if (choice.equals("2")) {
                System.out.print("Product Name To Update: ");
                String name = scanner.nextLine();
                System.out.print("New Price: ");
                String priceInput = scanner.nextLine();
                System.out.print("New Stock: ");
                String stockInput = scanner.nextLine();

                try {
                    double price = Double.parseDouble(priceInput);
                    int    stock = Integer.parseInt(stockInput);
                    updateProduct(name, price, stock);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid Price Or Stock: Please Enter Numeric Values Only");
                }

            } else if (choice.equals("3")) {
                System.out.print("Product Name To Remove: ");
                String name = scanner.nextLine();
                removeProduct(name);

            } else if (choice.equals("4")) {
                showAllProducts();

            } else if (choice.equals("5")) {
                System.out.println("Exiting Product Management...");
                keepGoing = false;

            } else {
                System.out.println("Invalid Option");
            }
        }
    }

    public void addProduct(String name, String category, double price, int stock, String sellerUsername) {
        System.out.println("================================");
        System.out.println("Adding Product: " + name);

        try {
            ensureAuthorisedToManageProducts();
            validateAddProductInput(name, price, stock, category);
            ensureProductDoesNotExist(name);

            products.add(new Product(name, category, price, stock, sellerUsername));
            printAddProductSuccess(category, price, stock);

        } catch (UnauthorizedAccessException | DuplicateEntityException e) {
            // "Access Denied." and the duplicate-product message stand alone
            // in the original — no extra "Product Not Added" line follows.
            System.out.println(e.getMessage());
            System.out.println("================================");
        } catch (InvalidInputException e) {
            System.out.println(e.getMessage());
            System.out.println("Product Not Added");
            System.out.println("================================");
        }
    }

    public void updateProduct(String name, double newPrice, int newStock) {
        System.out.println("================================");
        System.out.println("Updating Product: " + name);

        try {
            Product product = findProductOrThrow(name);
            ensureAuthorisedToModify(product, "update");
            validateUpdateInput(newPrice, newStock);

            double oldPrice = product.getPrice();
            int    oldStock = product.getStock();

            product.setPrice(newPrice);
            product.setStock(newStock);

            System.out.println("Old Price: " + oldPrice + " -> New Price: " + newPrice);
            System.out.println("Old Stock: " + oldStock + " -> New Stock: " + newStock);

            if (newStock < LOW_STOCK_THRESHOLD) {
                System.out.println("Low Stock Alert Sent To Seller: " + product.getSellerUsername());
            }

            System.out.println("Product Updated Successfully");
            System.out.println("================================");

        } catch (EntityNotFoundException | UnauthorizedAccessException | InvalidInputException e) {
            System.out.println(e.getMessage());
            System.out.println("================================");
        } catch (IllegalArgumentException e) {
            // Built-in exception: backstop from Product's own setters.
            System.out.println("Update Rejected: " + e.getMessage());
            System.out.println("================================");
        }
    }

    public void removeProduct(String name) {
        System.out.println("================================");
        System.out.println("Removing Product: " + name);

        try {
            Product product = findProductOrThrow(name);
            ensureAuthorisedToModify(product, "remove");

            products.remove(product);
            System.out.println("Product Removed Successfully");
            System.out.println("================================");

        } catch (EntityNotFoundException | UnauthorizedAccessException e) {
            System.out.println(e.getMessage());
            System.out.println("================================");
        }
    }

    public void showAllProducts() {
        System.out.println("================================");
        System.out.println("CURRENT PRODUCT LIST");

        for (Product product : products) {
            System.out.println("--------------------------------");
            System.out.println("Name: "     + product.getName());
            System.out.println("Category: " + product.getCategory());
            System.out.println("Price: "    + product.getPrice());
            System.out.println("Stock: "    + product.getStock());
            System.out.println("Seller: "   + product.getSellerUsername());
            System.out.println("Status: "   + resolveStockStatus(product.getStock()));
        }

        System.out.println("================================");
    }

    /** Typed lookup used by ShoppingCartService — replaces direct array access. */
    public Product findProduct(String name) {
        int index = findProductIndex(name);
        return (index != -1) ? products.get(index) : null;
    }

    // ── private helpers ──────────────────────────────────────

    private void seedProducts() {
        products.add(new Product("Wireless Headphones",   "ELECTRONICS", 299.99, 50,  "ADMINISTRATOR"));
        products.add(new Product("Mechanical Keyboard",   "ELECTRONICS", 129.50, 15,  "ADMINISTRATOR"));
        products.add(new Product("Leather Jacket",        "CLOTHING",     89.99, 120, "ADMINISTRATOR"));
        products.add(new Product("Organic Coffee Beans",  "GROCERY",      14.99, 0,   "ADMINISTRATOR"));
        products.add(new Product("Java Programming Guide","BOOKS",         45.00, 30,  "ADMINISTRATOR"));
    }

    private void ensureAuthorisedToManageProducts() throws UnauthorizedAccessException {
        if (!(Session.getRole().equals("SELLER") || Session.getRole().equals("ADMINISTRATOR"))) {
            throw new UnauthorizedAccessException("Access Denied.");
        }
    }

    private void ensureAuthorisedToModify(Product product, String action) throws UnauthorizedAccessException {
        boolean authorised = Session.getRole().equals("ADMINISTRATOR")
            || (Session.getRole().equals("SELLER") && product.getSellerUsername().equals(Session.getUsername()));
        if (!authorised) {
            throw new UnauthorizedAccessException("Access Denied! You can only " + action + " your own products.");
        }
    }

    private Product findProductOrThrow(String name) throws EntityNotFoundException {
        int index = findProductIndex(name);
        if (index == -1) {
            throw new EntityNotFoundException("Product Not Found");
        }
        return products.get(index);
    }

    private void validateAddProductInput(String name, double price, int stock, String category)
            throws InvalidInputException {
        StringBuilder errors = new StringBuilder();

        if (name.length() < MIN_PRODUCT_NAME_LENGTH) {
            errors.append("Invalid Product Name").append('\n');
        }
        if (price <= 0) {
            errors.append("Price Must Be Greater Than Zero").append('\n');
        }
        if (stock < 0) {
            errors.append("Stock Cannot Be Negative").append('\n');
        }
        if (!isValidCategory(category)) {
            errors.append("Invalid Category").append('\n');
        }

        if (errors.length() > 0) {
            throw new InvalidInputException(errors.toString().trim());
        }
    }

    private void ensureProductDoesNotExist(String name) throws DuplicateEntityException {
        if (findProductIndex(name) != -1) {
            throw new DuplicateEntityException("Product Already Exists, Use Update Instead");
        }
    }

    private void validateUpdateInput(double newPrice, int newStock) throws InvalidInputException {
        if (newPrice <= 0) {
            throw new InvalidInputException("Invalid Price, Update Aborted");
        }
        if (newStock < 0) {
            throw new InvalidInputException("Invalid Stock, Update Aborted");
        }
    }

    private boolean isValidCategory(String category) {
        return category.equals(CATEGORY_ELECTRONICS)
            || category.equals(CATEGORY_CLOTHING)
            || category.equals(CATEGORY_GROCERY)
            || category.equals(CATEGORY_BOOKS);
    }

    private void printAddProductSuccess(String category, double price, int stock) {
        System.out.println("Product Added Successfully");
        System.out.println("Category: " + category);
        System.out.println("Price: "    + price);
        if (stock == 0) {
            System.out.println("Warning: Product Added With Zero Stock");
        }
        System.out.println("Notifying Admin Of New Listing...");
        System.out.println("================================");
    }

    private String resolveStockStatus(int stock) {
        if (stock == 0)                  return "OUT OF STOCK";
        if (stock < LOW_STOCK_THRESHOLD) return "LOW STOCK";
        return "AVAILABLE";
    }

    private int findProductIndex(String name) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }
}
