// ============================================================
// MARZ E-commerce System - Combined Legacy-Style Modules
// Merged version: contains every method from the original demo
// version PLUS interactive user input PLUS role-based linkage
// (only the logged-in role can access its own actions).
//
// Modules:
//   1. UserAuthenticationModule
//   2. ProductManagementModule
//   3. ShoppingCartModule
//   4. OrderProcessingModule
//   5. PaymentModule
//
// Intentionally contains code smells for refactoring practice:
// Poor naming, duplicate code, long methods, mixed responsibilities,
// public fields (no encapsulation), magic numbers, temp variables.
// ============================================================

import java.util.ArrayList;
import java.util.Scanner;

public class MarzSystemLegacy {

    // Linkage: Global session state to track who is currently logged in
    public static String currentUser = "";
    public static String currentRole = "";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("################################");
        System.out.println("   MARZ E-COMMERCE SYSTEM DEMO   ");
        System.out.println("################################");

        System.out.println("\n>>> MODULE 1: USER AUTHENTICATION <<<");
        UserAuthenticationModule auth = new UserAuthenticationModule();
        auth.takeUserInput(sc); // This will set the global currentUser and currentRole

        // If no one logged in successfully, we stop
        if (currentUser.isEmpty()) {
            System.out.println("No active session. Exiting...");
            sc.close();
            return;
        }

        System.out.println("\n>>> MODULE 2: PRODUCT MANAGEMENT <<<");
        ProductManagementModule products = new ProductManagementModule();

        // Linkage Check: Only SELLER or ADMINISTRATOR can add/update/remove products
        if (currentRole.equals("SELLER") || currentRole.equals("ADMINISTRATOR")) {
            products.takeUserInput(sc);
        } else {
            System.out.println("ACCESS DENIED: Customers cannot manage products!");
        }

        System.out.println("\n>>> MODULE 3: SHOPPING CART <<<");
        // Linkage: We pass the products module so the cart can check real products/stock
        ShoppingCartModule cart = new ShoppingCartModule(products);

        // Linkage Check: Only CUSTOMERs can use the cart
        if (currentRole.equals("CUSTOMER")) {
            cart.takeUserInput(sc);
        } else {
            System.out.println("Notice: Cart inputs skipped because you are not logged in as a CUSTOMER.");
        }

        System.out.println("\n>>> MODULE 4: ORDER PROCESSING <<<");
        OrderProcessingModule orders = new OrderProcessingModule();

        // Linkage Check: Only ADMINISTRATOR can manage global orders
        if (currentRole.equals("ADMINISTRATOR")) {
            orders.takeUserInput(sc);
        } else {
            System.out.println("ACCESS DENIED: Only administrators can update orders!");
        }

        System.out.println("\n>>> MODULE 5: PAYMENT PROCESSING <<<");
        // Linkage: Pass the orders module to the payment module for validation checks
        PaymentModule payment = new PaymentModule(orders);
        payment.takeUserInput(sc);

        System.out.println("\n################################");
        System.out.println("   ALL MODULES EXECUTED   ");
        System.out.println("################################");

        sc.close();
    }
}


// ============================================================
// MODULE 1: User Authentication (SMELLS INTACT)
// ============================================================
class UserAuthenticationModule {

    // Bad Smells: Parallel arrays, public fields - should be encapsulated
    public ArrayList<String> un = new ArrayList<>();
    public ArrayList<String> pw = new ArrayList<>();
    public ArrayList<String> rl = new ArrayList<>();
    public ArrayList<Integer> tries = new ArrayList<>();

    // interactive entry point - register then log in, which sets the session
    public void takeUserInput(Scanner sc) {
        // Business Logic Fix (Prevent Contamination): Clear demo data before real user interactive session starts
        un.clear();
        pw.clear();
        rl.clear();
        tries.clear();
        MarzSystem.currentUser = "";
        MarzSystem.currentRole = "";

        System.out.println("\n--- Enter A New User To Register ---");
        System.out.print("Username: ");
        String n = sc.nextLine();
        System.out.print("Password: ");
        String p = sc.nextLine();
        System.out.print("Role (CUSTOMER / SELLER / ADMINISTRATOR): ");
        String r = sc.nextLine().toUpperCase().trim();
        a(n, p, r);

        System.out.println("\n--- Try Logging In With That User ---");
        System.out.print("Username: ");
        String ln = sc.nextLine();
        System.out.print("Password: ");
        String lp = sc.nextLine();
        b(ln, lp); // This will set the session if successful
    }

    // registration - long method, mixed responsibility (validation + storage + printing)
    public void a(String n, String p, String r) {

        System.out.println("================================");
        System.out.println("Registering User: " + n);

        int flag = 0;

        if (n.length() < 5) {
            System.out.println("Username too short");
            flag = 1;
        }

        if (p.length() < 6) {
            System.out.println("Password too short");
            flag = 1;
        }

        boolean hasDigit = false;
        for (int i = 0; i < p.length(); i++) {
            if (Character.isDigit(p.charAt(i))) {
                hasDigit = true;
            }
        }

        if (hasDigit == false) {
            System.out.println("Password must have a digit");
            flag = 1;
        }

        if (!r.equals("CUSTOMER") && !r.equals("SELLER") && !r.equals("ADMINISTRATOR")) {
            System.out.println("Invalid Role");
            flag = 1;
        }

        if (flag == 1) {
            System.out.println("Registration Failed");
            System.out.println("================================");
            return;
        }

        for (int i = 0; i < un.size(); i++) {
            if (un.get(i).equals(n)) {
                System.out.println("Username Already Exists");
                System.out.println("================================");
                return;
            }
        }

        un.add(n);
        pw.add(p);
        rl.add(r);
        tries.add(0);

        System.out.println("User Registered Successfully");
        System.out.println("Role Assigned: " + r);
        System.out.println("Sending Welcome Email...");
        System.out.println("Email Sent To: " + n + "@marz.com");
        System.out.println("================================");
    }

    // login - long method, duplicate validation logic from registration, mixed responsibility
    public void b(String n, String p) {

        System.out.println("================================");
        System.out.println("Login Attempt For: " + n);

        int idx = -1;

        for (int i = 0; i < un.size(); i++) {
            if (un.get(i).equals(n)) {
                idx = i;
            }
        }

        if (idx == -1) {
            System.out.println("User Not Found");
            System.out.println("================================");
            return;
        }

        if (tries.get(idx) >= 3) {
            System.out.println("Account Locked Due To Too Many Failed Attempts");
            System.out.println("================================");
            return;
        }

        String storedPass = pw.get(idx);

        if (storedPass.equals(p)) {
            tries.set(idx, 0);
            System.out.println("Login Successful");
            System.out.println("Welcome " + n);
            System.out.println("Role: " + rl.get(idx));

            // Linkage: Set the active user session!
            MarzSystem.currentUser = n;
            MarzSystem.currentRole = rl.get(idx);

            if (rl.get(idx).equals("ADMINISTRATOR")) {
                System.out.println("Loading Admin Dashboard...");
            } else if (rl.get(idx).equals("SELLER")) {
                System.out.println("Loading Seller Dashboard...");
            } else {
                System.out.println("Loading Customer Dashboard...");
            }

        } else {
            int t = tries.get(idx);
            t = t + 1;
            tries.set(idx, t);
            System.out.println("Incorrect Password");
            System.out.println("Failed Attempts: " + t);

            if (t >= 3) {
                System.out.println("Account Has Been Locked");
            }
        }

        System.out.println("================================");
    }
}


// ============================================================
// MODULE 2: Product Management (SMELLS INTACT)
// ============================================================
class ProductManagementModule {

    public ArrayList<String> pname = new ArrayList<>();
    public ArrayList<String> pcat = new ArrayList<>();
    public ArrayList<Double> pprice = new ArrayList<>();
    public ArrayList<Integer> pstock = new ArrayList<>();
    public ArrayList<String> pseller = new ArrayList<>();

    // interactive entry point - basic menu, no advanced constructs
    public void takeUserInput(Scanner sc) {
        // Business Logic Fix (Prevent Contamination): Clear demo data before real user interactive session starts
        pname.clear();
        pcat.clear();
        pprice.clear();
        pstock.clear();
        pseller.clear();

        // --- HARDCODED SEED DATA FOR TESTING ---
        pname.add("Wireless Headphones");
        pcat.add("ELECTRONICS");
        pprice.add(299.99);
        pstock.add(50);
        pseller.add("ADMINISTRATOR");

        pname.add("Mechanical Keyboard");
        pcat.add("ELECTRONICS");
        pprice.add(129.50);
        pstock.add(15);
        pseller.add("ADMINISTRATOR");

        pname.add("Leather Jacket");
        pcat.add("CLOTHING");
        pprice.add(89.99);
        pstock.add(120);
        pseller.add("ADMINISTRATOR");

        pname.add("Organic Coffee Beans");
        pcat.add("GROCERY");
        pprice.add(14.99);
        pstock.add(0); // Useful for checking stock logic updates and Out of Stock flags
        pseller.add("ADMINISTRATOR");

        pname.add("Java Programming Guide");
        pcat.add("BOOKS");
        pprice.add(45.00);
        pstock.add(30);
        pseller.add("ADMINISTRATOR");
        // ---------------------------------------

        boolean keepGoing = true;

        while (keepGoing) {

            System.out.println("\n--- Product Management Menu ---");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product");
            System.out.println("3. Remove Product");
            System.out.println("4. Show All Products");
            System.out.println("5. Exit Product Management");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                System.out.print("Product Name: ");
                String n = sc.nextLine();
                System.out.print("Category (ELECTRONICS / CLOTHING / GROCERY / BOOKS): ");
                String c = sc.nextLine().toUpperCase().trim();
                System.out.print("Price: ");
                double pr = Double.parseDouble(sc.nextLine());
                System.out.print("Stock: ");
                int st = Integer.parseInt(sc.nextLine());
                String sel = MarzSystem.currentUser;
                add(n, c, pr, st, sel);

            } else if (choice.equals("2")) {
                System.out.print("Product Name To Update: ");
                String n = sc.nextLine();
                System.out.print("New Price: ");
                double pr = Double.parseDouble(sc.nextLine());
                System.out.print("New Stock: ");
                int st = Integer.parseInt(sc.nextLine());
                update(n, pr, st);

            } else if (choice.equals("3")) {
                System.out.print("Product Name To Remove: ");
                String n = sc.nextLine();
                remove(n);

            } else if (choice.equals("4")) {
                show();

            } else if (choice.equals("5")) {
                System.out.println("Exiting Product Management...");
                keepGoing = false;

            } else {
                System.out.println("Invalid Option");
            }
        }
    }

    // add product - long method, mixed responsibility (validation + storage + printing)
    public void add(String n, String c, double pr, int st, String sel) {

        System.out.println("================================");
        System.out.println("Adding Product: " + n);

        if(!MarzSystem.currentRole.equals("SELLER") && !MarzSystem.currentRole.equals("ADMINISTRATOR")){
            System.out.println("Access Denied.");
            System.out.println("================================");
            return;
        }

        int flag = 0;

        if (n.length() < 2) {
            System.out.println("Invalid Product Name");
            flag = 1;
        }

        if (pr <= 0) {
            System.out.println("Price Must Be Greater Than Zero");
            flag = 1;
        }

        if (st < 0) {
            System.out.println("Stock Cannot Be Negative");
            flag = 1;
        }

        if (!c.equals("ELECTRONICS") && !c.equals("CLOTHING") && !c.equals("GROCERY") && !c.equals("BOOKS")) {
            System.out.println("Invalid Category");
            flag = 1;
        }

        if (flag == 1) {
            System.out.println("Product Not Added");
            System.out.println("================================");
            return;
        }

        for (int i = 0; i < pname.size(); i++) {
            if (pname.get(i).equalsIgnoreCase(n)) {
                System.out.println("Product Already Exists, Use Update Instead");
                System.out.println("================================");
                return;
            }
        }

        pname.add(n);
        pcat.add(c);
        pprice.add(pr);
        pstock.add(st);
        pseller.add(sel);

        System.out.println("Product Added Successfully");
        System.out.println("Category: " + c);
        System.out.println("Price: " + pr);

        if (st == 0) {
            System.out.println("Warning: Product Added With Zero Stock");
        }

        System.out.println("Notifying Admin Of New Listing...");
        System.out.println("================================");
    }

    // update product - duplicate lookup logic, long method
    public void update(String n, double newPrice, int newStock) {

        System.out.println("================================");
        System.out.println("Updating Product: " + n);

        int idx = -1;

        for (int i = 0; i < pname.size(); i++) {
            if (pname.get(i).equalsIgnoreCase(n)) {
                idx = i;
            }
        }

        if (idx == -1) {
            System.out.println("Product Not Found");
            System.out.println("================================");
            return;
        }

        // Business Logic Fix (Seller Ownership): Restrict updates to product owners or administrators
        if (!MarzSystem.currentRole.equals("ADMINISTRATOR") &&
            (!MarzSystem.currentRole.equals("SELLER") || !pseller.get(idx).equals(MarzSystem.currentUser))) {
            System.out.println("Access Denied! You can only update your own products.");
            System.out.println("================================");
            return;
        }

        if (newPrice <= 0) {
            System.out.println("Invalid Price, Update Aborted");
            System.out.println("================================");
            return;
        }

        if (newStock < 0) {
            System.out.println("Invalid Stock, Update Aborted");
            System.out.println("================================");
            return;
        }

        double oldPrice = pprice.get(idx);
        int oldStock = pstock.get(idx);

        pprice.set(idx, newPrice);
        pstock.set(idx, newStock);

        System.out.println("Old Price: " + oldPrice + " -> New Price: " + newPrice);
        System.out.println("Old Stock: " + oldStock + " -> New Stock: " + newStock);

        if (newStock < 5) {
            System.out.println("Low Stock Alert Sent To Seller: " + pseller.get(idx));
        }

        System.out.println("Product Updated Successfully");
        System.out.println("================================");
    }

    // remove product - duplicate lookup logic again
    public void remove(String n) {

        System.out.println("================================");
        System.out.println("Removing Product: " + n);

        int idx = -1;

        for (int i = 0; i < pname.size(); i++) {
            if (pname.get(i).equalsIgnoreCase(n)) {
                idx = i;
            }
        }

        if (idx == -1) {
            System.out.println("Product Not Found");
            System.out.println("================================");
            return;
        }

        // Business Logic Fix (Seller Ownership): Restrict removals to product owners or administrators
        if (!MarzSystem.currentRole.equals("ADMINISTRATOR") &&
            (!MarzSystem.currentRole.equals("SELLER") || !pseller.get(idx).equals(MarzSystem.currentUser))) {
            System.out.println("Access Denied! You can only remove your own products.");
            System.out.println("================================");
            return;
        }

        pname.remove(idx);
        pcat.remove(idx);
        pprice.remove(idx);
        pstock.remove(idx);
        pseller.remove(idx);

        System.out.println("Product Removed Successfully");
        System.out.println("================================");
    }

    // show all products - printing responsibility mixed inside data class
    public void show() {

        System.out.println("================================");
        System.out.println("CURRENT PRODUCT LIST");

        for (int i = 0; i < pname.size(); i++) {
            System.out.println("--------------------------------");
            System.out.println("Name: " + pname.get(i));
            System.out.println("Category: " + pcat.get(i));
            System.out.println("Price: " + pprice.get(i));
            System.out.println("Stock: " + pstock.get(i));
            System.out.println("Seller: " + pseller.get(i));

            if (pstock.get(i) == 0) {
                System.out.println("Status: OUT OF STOCK");
            } else if (pstock.get(i) < 5) {
                System.out.println("Status: LOW STOCK");
            } else {
                System.out.println("Status: AVAILABLE");
            }
        }

        System.out.println("================================");
    }
}


// ============================================================
// MODULE 3: Shopping Cart Processing (SMELLS INTACT + OOP LINKED)
// ============================================================
class ShoppingCartModule {

    public ArrayList<String> cname = new ArrayList<>();
    public ArrayList<Double> cprice = new ArrayList<>();
    public ArrayList<Integer> cqty = new ArrayList<>();
    public ArrayList<String> ccat = new ArrayList<>();

    // Linkage: Direct dependency reference to the smelly Product Module!
    private ProductManagementModule prodMod;

    public ShoppingCartModule(ProductManagementModule prodMod) {
        this.prodMod = prodMod;
    }

    // interactive entry point - basic menu, no advanced constructs
    public void takeUserInput(Scanner sc) {
        // Business Logic Fix (Prevent Contamination): Clear demo data before real user interactive session starts
        cname.clear();
        cprice.clear();
        cqty.clear();
        ccat.clear();

        boolean keepShopping = true;

        while (keepShopping) {

            System.out.println("\n--- Shopping Cart Menu ---");
            System.out.println("1. Add Item To Cart");
            System.out.println("2. Remove Item From Cart");
            System.out.println("3. Checkout");
            System.out.println("4. Exit Shopping Cart");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                System.out.print("Item Name: ");
                String n = sc.nextLine();

                // Linkage Validation (Smelly): Scan the product module's parallel arrays to check if it exists!
                int productIdx = -1;
                for (int i = 0; i < prodMod.pname.size(); i++) {
                    if (prodMod.pname.get(i).equalsIgnoreCase(n)) {
                        productIdx = i;
                    }
                }

                if (productIdx == -1) {
                    System.out.println("Error: That product doesn't exist in our Product catalog!");
                    continue;
                }

                System.out.print("Quantity: ");
                int q = Integer.parseInt(sc.nextLine());

                // Linkage Validation (Smelly): Check if enough stock exists in the product module
                if (prodMod.pstock.get(productIdx) < q) {
                    System.out.println("Failed: Insufficient inventory! Available stock is: " + prodMod.pstock.get(productIdx));
                    continue;
                }

                addItem(n, prodMod.pprice.get(productIdx), q, prodMod.pcat.get(productIdx));

                // After an item is added, ask whether to keep shopping or go to checkout
                System.out.println("\n--- What Next? ---");
                System.out.println("1. Continue Shopping");
                System.out.println("2. Checkout");
                System.out.print("Choose an option: ");
                String nextStep = sc.nextLine();

                if (nextStep.equals("2")) {
                    System.out.print("User Type (member / guest): ");
                    String userType = sc.nextLine();
                    checkout(userType);
                    keepShopping = false;
                }
                // Any other input (e.g. "1") just loops back to the cart menu to keep shopping

            } else if (choice.equals("2")) {
                System.out.print("Item Name To Remove: ");
                String n = sc.nextLine();
                removeItem(n);

            } else if (choice.equals("3")) {
                System.out.print("User Type (member / guest): ");
                String userType = sc.nextLine();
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

    // add item to cart - long method mixing validation and duplicate stock-like checks
    public void addItem(String n, double pr, int q, String cat) {

        System.out.println("================================");
        System.out.println("Adding To Cart: " + n);

        int flag = 0;

        if (n.length() < 2) {
            System.out.println("Invalid Item Name");
            flag = 1;
        }

        if (pr <= 0) {
            System.out.println("Invalid Price");
            flag = 1;
        }

        if (q <= 0) {
            System.out.println("Quantity Must Be Greater Than Zero");
            flag = 1;
        }

        if (flag == 1) {
            System.out.println("Item Not Added To Cart");
            System.out.println("================================");
            return;
        }

        // Linkage Validation (Smelly): Re-check the product module's catalog directly
        int productIdx = -1;
        for (int i = 0; i < prodMod.pname.size(); i++) {
            if (prodMod.pname.get(i).equalsIgnoreCase(n)) {
                productIdx = i;
            }
        }

        if (productIdx == -1) {
            System.out.println("Item Not Added To Cart, Product Not In Catalog");
            System.out.println("================================");
            return;
        }

        // Business Logic Fix (Cart Quantity & Stock Validation): Calculate cumulative quantities and check stock levels
        int currentCartQty = 0;
        int existingCartIdx = -1;
        for (int i = 0; i < cname.size(); i++) {
            if (cname.get(i).equalsIgnoreCase(n)) {
                currentCartQty = cqty.get(i);
                existingCartIdx = i;
            }
        }

        if (prodMod.pstock.get(productIdx) < (currentCartQty + q)) {
            System.out.println("Item Not Added To Cart, Insufficient Stock");
            System.out.println("================================");
            return;
        }

        if (existingCartIdx != -1) {
            int newQty = currentCartQty + q;
            cqty.set(existingCartIdx, newQty);
            System.out.println("Item Already In Cart, Quantity Updated To: " + newQty);
            System.out.println("================================");
            return;
        }

        cname.add(n);
        cprice.add(pr);
        cqty.add(q);
        ccat.add(cat);

        System.out.println("Item Added To Cart Successfully");
        System.out.println("================================");
    }

    // remove item - duplicate lookup logic
    public void removeItem(String n) {

        System.out.println("================================");
        System.out.println("Removing From Cart: " + n);

        int idx = -1;

        for (int i = 0; i < cname.size(); i++) {
            if (cname.get(i).equalsIgnoreCase(n)) {
                idx = i;
            }
        }

        if (idx == -1) {
            System.out.println("Item Not Found In Cart");
            System.out.println("================================");
            return;
        }

        cname.remove(idx);
        cprice.remove(idx);
        cqty.remove(idx);
        ccat.remove(idx);

        System.out.println("Item Removed From Cart");
        System.out.println("================================");
    }

    // checkout - very long method: computes subtotal, tax, discount, prints receipt (mixed responsibilities)
    public void checkout(String userType) {

        System.out.println("================================");
        System.out.println("CART CHECKOUT");

        if (cname.size() == 0) {
            System.out.println("Cart Is Empty, Nothing To Checkout");
            System.out.println("================================");
            return;
        }

        // Business Logic Fix (Stock Validation): Ensure catalog stock matches cart quantities prior to deductions
        for (int i = 0; i < cname.size(); i++) {
            for (int j = 0; j < prodMod.pname.size(); j++) {
                if (prodMod.pname.get(j).equalsIgnoreCase(cname.get(i))) {
                    if (prodMod.pstock.get(j) < cqty.get(i)) {
                        System.out.println("Checkout Failed: Insufficient stock for " + cname.get(i));
                        System.out.println("================================");
                        return;
                    }
                }
            }
        }

        double x = 0;

        for (int i = 0; i < cname.size(); i++) {
            double lineTotal = cprice.get(i) * cqty.get(i);
            System.out.println(cname.get(i) + " x" + cqty.get(i) + " = " + lineTotal);
            x = x + lineTotal;

            // Linkage (Smelly Stock Deduction): Deduct stock directly from the product module's parallel arrays!
            for (int j = 0; j < prodMod.pname.size(); j++) {
                if (prodMod.pname.get(j).equalsIgnoreCase(cname.get(i))) {
                    int updatedStock = prodMod.pstock.get(j) - cqty.get(i);
                    prodMod.pstock.set(j, updatedStock);
                }
            }
        }

        System.out.println("Subtotal: " + x);

        double y = 0;

        if (x > 2000) {
            y = x * 0.10;
        } else {
            y = x * 0.05;
        }

        System.out.println("Tax: " + y);

        double z = x + y;

        if (userType.equals("member")) {
            z = z - (z * 0.15);
            System.out.println("Member Discount Applied");
        } else if (userType.equals("guest")) {
            System.out.println("No Discount For Guest Users");
        } else {
            System.out.println("Unknown User Type, No Discount Applied");
        }

        System.out.println("Final Total: " + z);
        System.out.println("Generating Invoice...");
        System.out.println("Clearing Cart...");

        cname.clear();
        cprice.clear();
        cqty.clear();
        ccat.clear();

        System.out.println("Checkout Completed Successfully");
        System.out.println("================================");
    }
}


// ============================================================
// MODULE 4: Order Processing (SMELLS INTACT)
// ============================================================
class OrderProcessingModule {

    public ArrayList<String> oid = new ArrayList<>();
    public ArrayList<String> ocust = new ArrayList<>();
    public ArrayList<Double> oamount = new ArrayList<>();
    public ArrayList<String> ostatus = new ArrayList<>();

    // interactive entry point - basic menu, no advanced constructs
    public void takeUserInput(Scanner sc) {
        // Business Logic Fix (Prevent Contamination): Clear demo data before real user interactive session starts
        oid.clear();
        ocust.clear();
        oamount.clear();
        ostatus.clear();

        boolean keepGoing = true;

        while (keepGoing) {

            System.out.println("\n--- Order Management Menu (Admin) ---");
            System.out.println("1. Create Order");
            System.out.println("2. Update Order Status");
            System.out.println("3. Show All Orders");
            System.out.println("4. Exit Order Management");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                System.out.print("Order Id: ");
                String id = sc.nextLine();
                System.out.print("Customer Username: ");
                String cust = sc.nextLine();
                System.out.print("Amount: ");
                double amt = Double.parseDouble(sc.nextLine());
                create(id, cust, amt);

            } else if (choice.equals("2")) {
                System.out.print("Order Id: ");
                String id = sc.nextLine();
                System.out.print("New Status (PACKED / SHIPPED / DELIVERED / CANCELLED): ");
                String stat = sc.nextLine().toUpperCase().trim();
                update(id, stat);

            } else if (choice.equals("3")) {
                show();

            } else if (choice.equals("4")) {
                System.out.println("Exiting Order Management...");
                keepGoing = false;

            } else {
                System.out.println("Invalid Option");
            }
        }
    }

    // create order - long method, mixed responsibility (validation + storage + notification)
    public void create(String id, String cust, double amt) {

        System.out.println("================================");
        System.out.println("Creating Order: " + id);

        int flag = 0;

        if (id.length() < 3) {
            System.out.println("Invalid Order Id");
            flag = 1;
        }

        if (amt <= 0) {
            System.out.println("Order Amount Must Be Greater Than Zero");
            flag = 1;
        }

        for (int i = 0; i < oid.size(); i++) {
            if (oid.get(i).equals(id)) {
                System.out.println("Order Id Already Exists");
                flag = 1;
            }
        }

        if (flag == 1) {
            System.out.println("Order Not Created");
            System.out.println("================================");
            return;
        }

        oid.add(id);
        ocust.add(cust);
        oamount.add(amt);
        ostatus.add("PENDING");

        System.out.println("Order Created Successfully");
        System.out.println("Customer: " + cust);
        System.out.println("Amount: " + amt);
        System.out.println("Sending Order Confirmation Email...");
        System.out.println("Notifying Seller Dashboard...");
        System.out.println("================================");
    }

    // update order status - long method with nested conditionals, duplicate lookup
    public void update(String id, String newStatus) {

        System.out.println("================================");
        System.out.println("Updating Order: " + id);

        int idx = -1;

        for (int i = 0; i < oid.size(); i++) {
            if (oid.get(i).equals(id)) {
                idx = i;
            }
        }

        if (idx == -1) {
            System.out.println("Order Not Found");
            System.out.println("================================");
            return;
        }

        String cur = ostatus.get(idx);

        if (cur.equals("DELIVERED") || cur.equals("CANCELLED")) {
            System.out.println("Cannot Update Order, It Is Already " + cur);
            System.out.println("================================");
            return;
        }

        if (newStatus.equals("PACKED")) {
            if (cur.equals("PENDING")) {
                ostatus.set(idx, "PACKED");
                System.out.println("Order Status Changed To PACKED");
            } else {
                System.out.println("Cannot Move To PACKED From " + cur);
            }
        } else if (newStatus.equals("SHIPPED")) {
            if (cur.equals("PACKED")) {
                ostatus.set(idx, "SHIPPED");
                System.out.println("Order Status Changed To SHIPPED");
                System.out.println("Sending Tracking Number To Customer...");
            } else {
                System.out.println("Cannot Move To SHIPPED From " + cur);
            }
        } else if (newStatus.equals("DELIVERED")) {
            if (cur.equals("SHIPPED")) {
                ostatus.set(idx, "DELIVERED");
                System.out.println("Order Status Changed To DELIVERED");
                System.out.println("Requesting Customer Feedback...");
            } else {
                System.out.println("Cannot Move To DELIVERED From " + cur);
            }
        } else if (newStatus.equals("CANCELLED")) {
            ostatus.set(idx, "CANCELLED");
            System.out.println("Order Status Changed To CANCELLED");
            System.out.println("Processing Refund If Applicable...");
        } else {
            System.out.println("Invalid Status Requested");
        }

        System.out.println("================================");
    }

    // show all orders - printing mixed with data class again
    public void show() {

        System.out.println("================================");
        System.out.println("ALL ORDERS");

        for (int i = 0; i < oid.size(); i++) {
            System.out.println("--------------------------------");
            System.out.println("Order Id: " + oid.get(i));
            System.out.println("Customer: " + ocust.get(i));
            System.out.println("Amount: " + oamount.get(i));
            System.out.println("Status: " + ostatus.get(i));
        }

        System.out.println("================================");
    }
}


// ============================================================
// MODULE 5: Payment Processing (SMELLS INTACT)
// ============================================================
class PaymentModule {

    public ArrayList<String> tid = new ArrayList<>();
    public ArrayList<Double> tamt = new ArrayList<>();
    public ArrayList<String> tmethod = new ArrayList<>();
    public ArrayList<String> tstatus = new ArrayList<>();

    // Linkage: Direct dependency reference to validating Order module
    private OrderProcessingModule orderMod;

    public PaymentModule() {
    }

    public PaymentModule(OrderProcessingModule orderMod) {
        this.orderMod = orderMod;
    }

    // interactive entry point - basic menu, no advanced constructs
    public void takeUserInput(Scanner sc) {
        // Business Logic Fix (Prevent Contamination): Clear demo data before real user interactive session starts
        tid.clear();
        tamt.clear();
        tmethod.clear();
        tstatus.clear();

        boolean keepGoing = true;

        while (keepGoing) {

            System.out.println("\n--- Payment Menu ---");
            System.out.println("1. Process Payment");
            System.out.println("2. Refund Payment");
            System.out.println("3. Exit Payment Menu");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                System.out.print("Order Id: ");
                String orderId = sc.nextLine();
                System.out.print("Amount: ");
                double amt = Double.parseDouble(sc.nextLine());
                System.out.print("Method (CARD / CASH / ONLINE): ");
                String method = sc.nextLine().toUpperCase().trim();
                pay(orderId, amt, method);

            } else if (choice.equals("2")) {
                System.out.print("Order Id To Refund: ");
                String orderId = sc.nextLine();
                refund(orderId);

            } else if (choice.equals("3")) {
                System.out.println("Exiting Payment Menu...");
                keepGoing = false;

            } else {
                System.out.println("Invalid Option");
            }
        }
    }

    // process payment - long method, mixed responsibility (fee calc + gateway simulation + printing)
    public void pay(String orderId, double amt, String method) {

        System.out.println("================================");
        System.out.println("Processing Payment For Order: " + orderId);

        // Business Logic Fix (Existing Orders): Prevent processing payments for orders that do not exist
        if (orderMod != null) {
            int orderIdx = -1;
            for (int i = 0; i < orderMod.oid.size(); i++) {
                if (orderMod.oid.get(i).equals(orderId)) {
                    orderIdx = i;
                }
            }
            if (orderIdx == -1) {
                System.out.println("Payment Failed: Order ID does not exist");
                System.out.println("================================");
                return;
            }
        }

        // Business Logic Fix (Duplicate Payment Prevention): Block subsequent payments for an already paid order
        for (int i = 0; i < tid.size(); i++) {
            if (tid.get(i).equals(orderId) && tstatus.get(i).equals("PAID")) {
                System.out.println("Payment Failed: Order has already been paid.");
                System.out.println("================================");
                return;
            }
        }

        int flag = 0;

        if (amt <= 0) {
            System.out.println("Invalid Payment Amount");
            flag = 1;
        }

        if (!method.equals("CARD") && !method.equals("CASH") && !method.equals("ONLINE")) {
            System.out.println("Unsupported Payment Method");
            flag = 1;
        }

        if (flag == 1) {
            System.out.println("Payment Failed");
            System.out.println("================================");
            return;
        }

        double x = 0;

        if (method.equals("CARD")) {
            x = amt * 0.02;
        } else if (method.equals("ONLINE")) {
            x = amt * 0.015;
        } else {
            x = 0;
        }

        System.out.println("Processing Fee: " + x);

        double z = amt + x;

        System.out.println("Total Payable: " + z);

        if (method.equals("CARD")) {
            System.out.println("Connecting To Card Gateway...");
            System.out.println("Verifying Card Details...");
            System.out.println("Deducting Amount...");
            System.out.println("Payment Successful");
        } else if (method.equals("CASH")) {
            System.out.println("Receiving Cash From Delivery Agent...");
            System.out.println("Generating Cash Receipt...");
            System.out.println("Payment Successful");
        } else if (method.equals("ONLINE")) {
            System.out.println("Connecting To Online Banking Gateway...");
            System.out.println("Verifying Transaction...");
            System.out.println("Payment Successful");
        }

        tid.add(orderId);
        tamt.add(z);
        tmethod.add(method);
        tstatus.add("PAID");

        System.out.println("Sending Payment Confirmation SMS...");
        System.out.println("Saving Transaction Record...");
        System.out.println("================================");
    }

    // refund - duplicate lookup logic, long method
    public void refund(String orderId) {

        System.out.println("================================");
        System.out.println("Processing Refund For Order: " + orderId);

        // Business Logic Fix (Refund Authorization): Enforce administrator role validation
        if (!MarzSystem.currentRole.equals("ADMINISTRATOR")) {
            System.out.println("Access Denied! Only administrators can process refunds.");
            System.out.println("================================");
            return;
        }

        int idx = -1;

        for (int i = 0; i < tid.size(); i++) {
            if (tid.get(i).equals(orderId)) {
                idx = i;
            }
        }

        if (idx == -1) {
            System.out.println("Transaction Not Found");
            System.out.println("================================");
            return;
        }

        if (tstatus.get(idx).equals("REFUNDED")) {
            System.out.println("Transaction Already Refunded");
            System.out.println("================================");
            return;
        }

        double amtToRefund = tamt.get(idx);

        System.out.println("Refund Amount: " + amtToRefund);

        String m = tmethod.get(idx);

        if (m.equals("CARD")) {
            System.out.println("Reversing Amount To Original Card...");
        } else if (m.equals("ONLINE")) {
            System.out.println("Reversing Amount To Bank Account...");
        } else if (m.equals("CASH")) {
            System.out.println("Processing Manual Cash Refund...");
        }

        tstatus.set(idx, "REFUNDED");

        System.out.println("Refund Processed Successfully");
        System.out.println("Notifying Customer Of Refund...");
        System.out.println("================================");
    }
}