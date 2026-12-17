import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        long startTime = System.currentTimeMillis();

        // Submit 20 tasks
        for (int i = 1; i <= 20; i++) {

            int taskId = i;

            executor.submit(() -> {

                String threadName =
                        Thread.currentThread().getName();

                System.out.println(
                    "Task " + taskId +
                    " started by " + threadName
                );

                try {

                    Thread.sleep(500);

                    System.out.println(
                        "Task " + taskId +
                        " completed by " + threadName
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    System.out.println(
                        "Task " + taskId + " interrupted"
                    );
                }
            });
        }

        // Stop accepting new tasks
        executor.shutdown();

        try {

            boolean finished =
                    executor.awaitTermination(
                        10, TimeUnit.SECONDS
                    );

            long endTime = System.currentTimeMillis();

            if (finished) {

                System.out.println(
                    "All tasks completed successfully!"
                );

            } else {

                System.out.println(
                    "Executor did not terminate within timeout"
                );

                executor.shutdownNow();
            }

            System.out.println(
                "Total execution time: " +
                (endTime - startTime) + " ms"
            );

        } catch (InterruptedException e) {

            executor.shutdownNow();

            Thread.currentThread().interrupt();

            System.out.println("Main thread interrupted");
        }
    }
}