import java.util.Comparator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;
import java.util.HashSet;

class Product {
        private String sku;
        private String name;
        private int quantity;
        private String category;
        private int reorderLevel;

        public Product(
                        String sku,
                        String name,
                        String category,
                        int reorderLevel) {

                this.sku = sku;
                this.name = name;
                this.category = category;
                this.reorderLevel = reorderLevel;
                this.quantity = 0;
        }

        public String getSku() {
                return sku;
        }

        public int getQuantity() {
                return quantity;
        }

        public String getCategory() {
                return category;
        }

        public int getReorderLevel() {
                return reorderLevel;
        }

        public void addQuantity(int quantity) {
                this.quantity += quantity;
        }

        public boolean issueQuantity(int quantity) {
                if (this.quantity - quantity < 0) {
                        System.out.println("Quantity is not enough");
                        return false;
                }
                this.quantity -= quantity;
                return true;
        }

        @Override
        public String toString() {
                return "SKU           : " + sku +
                                "\nName          : " + name +
                                "\nCategory      : " + category +
                                "\nQuantity      : " + quantity +
                                "\nReorder Level : " + reorderLevel;
        }
}

public class Main {

        private static final Map<String, Product> inventory = new HashMap<>();

        private static final Map<String, Set<String>> categoryIndex = new HashMap<>();

        private static void registerProduct(
                        Scanner scanner) {

                System.out.print("SKU: ");
                String sku = scanner.nextLine();

                if (inventory.containsKey(sku)) {

                        System.out.println(
                                        "SKU already exists.");
                        return;
                }

                System.out.print("Name: ");
                String name = scanner.nextLine();

                System.out.print("Category: ");
                String category = scanner.nextLine();

                System.out.print("Reorder Level: ");
                int reorderLevel = Integer.parseInt(
                                scanner.nextLine());

                Product product = new Product(
                                sku,
                                name,
                                category,
                                reorderLevel);

                inventory.put(
                                sku,
                                product);

                Set<String> skus = categoryIndex.get(category);

                if (skus == null) {

                        skus = new HashSet<>();

                        categoryIndex.put(
                                        category,
                                        skus);
                }

                skus.add(sku);

                System.out.println(
                                "Product Registered.");
        }

        private static void receiveStock(
                        Scanner scanner) {

                System.out.print("SKU: ");
                String sku = scanner.nextLine();

                Product product = inventory.get(sku);

                if (product == null) {

                        System.out.println(
                                        "Product Not Found.");
                        return;
                }

                System.out.print(
                                "Quantity Received: ");

                int qty = Integer.parseInt(
                                scanner.nextLine());

                product.addQuantity(qty);

                System.out.println(
                                "Stock Updated.");
        }

        private static void issueStock(
                        Scanner scanner) {

                System.out.print("SKU: ");
                String sku = scanner.nextLine();

                Product product = inventory.get(sku);

                if (product == null) {

                        System.out.println(
                                        "Product Not Found.");
                        return;
                }

                System.out.print(
                                "Quantity To Issue: ");

                int qty = Integer.parseInt(
                                scanner.nextLine());

                if (product.issueQuantity(qty)) {

                        System.out.println(
                                        "Issued Successfully.");
                } else {

                        System.out.println(
                                        "Insufficient Stock.");
                }
        }

        private static void viewProduct(
                        Scanner scanner) {

                System.out.print("SKU: ");

                String sku = scanner.nextLine();

                Product product = inventory.get(sku);

                if (product == null) {

                        System.out.println(
                                        "Product Not Found.");
                        return;
                }

                System.out.println(product);
        }

        private static void listProductsByCategory(
                        Scanner scanner) {

                System.out.print(
                                "Category: ");

                String category = scanner.nextLine();

                Set<String> skus = categoryIndex.get(category);

                if (skus == null) {

                        System.out.println(
                                        "Category Not Found.");
                        return;
                }

                System.out.println(
                                "\n===== PRODUCTS =====");

                for (String sku : skus) {

                        Product product = inventory.get(sku);

                        System.out.println(product);

                        System.out.println(
                                        "---------------------");
                }
        }

        private static void showLowStockSuggestions() {

                PriorityQueue<Product> lowStockQueue = new PriorityQueue<>(
                                Comparator.comparingInt(
                                                Product::getQuantity));

                for (Product product : inventory.values()) {

                        if (product.getQuantity() <= product.getReorderLevel()) {

                                lowStockQueue.offer(
                                                product);
                        }
                }

                if (lowStockQueue.isEmpty()) {

                        System.out.println(
                                        "No Low Stock Products.");
                        return;
                }

                System.out.println(
                                "\n===== RESTOCK SUGGESTIONS =====");

                while (!lowStockQueue.isEmpty()) {

                        System.out.println(
                                        lowStockQueue.poll());

                        System.out.println(
                                        "---------------------");
                }
        }

        public static void main(
                        String[] args) {

                Scanner scanner = new Scanner(System.in);

                while (true) {

                        System.out.println(
                                        "\n===== WAREHOUSE INVENTORY =====");

                        System.out.println(
                                        "1. Register Product");

                        System.out.println(
                                        "2. Receive Stock");

                        System.out.println(
                                        "3. Issue Stock");

                        System.out.println(
                                        "4. View Product");

                        System.out.println(
                                        "5. List Products By Category");

                        System.out.println(
                                        "6. Low Stock Suggestions");

                        System.out.println(
                                        "7. Exit");

                        System.out.print(
                                        "Choice: ");

                        int choice = Integer.parseInt(
                                        scanner.nextLine());

                        switch (choice) {

                                case 1:
                                        registerProduct(scanner);
                                        break;

                                case 2:
                                        receiveStock(scanner);
                                        break;

                                case 3:
                                        issueStock(scanner);
                                        break;

                                case 4:
                                        viewProduct(scanner);
                                        break;

                                case 5:
                                        listProductsByCategory(scanner);
                                        break;

                                case 6:
                                        showLowStockSuggestions();
                                        break;

                                case 7:
                                        System.out.println(
                                                        "Exiting...");
                                        return;

                                default:
                                        System.out.println(
                                                        "Invalid Choice");
                        }
                }
        }
}