import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            // PART 1: execute() with exception handling

            executor.execute(() -> {

                try {

                    System.out.println(
                        "execute() task started on " +
                        Thread.currentThread().getName()
                    );

                    throw new RuntimeException(
                        "Error in execute task"
                    );

                } catch (RuntimeException e) {

                    System.out.println(
                        "execute() caught: " +
                        e.getMessage()
                    );
                }
            });

            // PART 2: submit() with Future

            Future<?> future = executor.submit(() -> {

                System.out.println(
                    "submit() task started on " +
                    Thread.currentThread().getName()
                );

                throw new RuntimeException(
                    "Error in submit task"
                );
            });

            // Retrieve the failure from Future

            try {

                future.get();

            } catch (ExecutionException e) {

                System.out.println(
                    "submit() caught: " +
                    e.getCause()
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                "Main thread interrupted"
            );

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

        System.out.println("Program completed");
    }
}