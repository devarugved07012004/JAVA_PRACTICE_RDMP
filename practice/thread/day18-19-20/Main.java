import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {

            // TASK 1: Fetch product
            CompletableFuture<String> productFuture =
                    CompletableFuture.supplyAsync(() -> {

                        sleep(2000);

                        System.out.println(
                            "Product fetched by: " +
                            Thread.currentThread().getName()
                        );

                        return "Laptop";

                    }, executor);

            // TASK 2: Fetch inventory
            CompletableFuture<String> inventoryFuture =
                    CompletableFuture.supplyAsync(() -> {

                        sleep(3000);

                        System.out.println(
                            "Inventory checked by: " +
                            Thread.currentThread().getName()
                        );

                        return "Available";

                    }, executor).exceptionally(ex -> {

                        return "Inventory unavailable";
                    });

            // TASK 3: Fetch pricing
            CompletableFuture<Integer> priceFuture =
                    CompletableFuture.supplyAsync(() -> {

                        sleep(2000);

                        System.out.println(
                            "Price fetched by: " +
                            Thread.currentThread().getName()
                        );

                        return 50000;

                    }, executor);

            // Combine product and price
            CompletableFuture<String> productPriceFuture =
                    productFuture.thenCombine(
                        priceFuture,
                        (product, price) ->
                            product + " costs ₹" + price
                    );

            // Combine with inventory
            CompletableFuture<String> finalFuture =
                    productPriceFuture.thenCombine(
                        inventoryFuture,
                        (productPrice, inventory) ->
                            productPrice +
                            " | Inventory: " + inventory
                    );

            System.out.println(
                "Main thread doing other work..."
            );

            // Wait for the final result
            String result = finalFuture.join();

            System.out.println();
            System.out.println("Final Product Information:");
            System.out.println(result);

        } finally {

            executor.shutdown();

            try {

                if (!executor.awaitTermination(
                        5, TimeUnit.SECONDS)) {

                    executor.shutdownNow();
                }

            } catch (InterruptedException e) {

                executor.shutdownNow();

                Thread.currentThread().interrupt();
            }
        }
    }

    private static void sleep(long milliseconds) {

        try {

            Thread.sleep(milliseconds);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                "Task interrupted", e
            );
        }
    }
}