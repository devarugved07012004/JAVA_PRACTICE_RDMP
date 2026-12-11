import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int TASK_COUNT = 1000;

    public static void main(String[] args)
            throws InterruptedException {

        // APPROACH 1: Creating threads manually

        long start1 = System.nanoTime();

        Thread[] threads = new Thread[TASK_COUNT];

        for (int i = 0; i < TASK_COUNT; i++) {

            threads[i] = new Thread(() -> {

                int result = 0;

                for (int j = 0; j < 1000; j++) {
                    result += j;
                }

            });

            threads[i].start();
        }

        // Wait for all threads
        for (Thread thread : threads) {
            thread.join();
        }

        long end1 = System.nanoTime();

        System.out.println(
            "Manual Threads Time: " +
            (end1 - start1) / 1_000_000.0 +
            " ms"
        );

        // APPROACH 2: Fixed thread pool

        long start2 = System.nanoTime();

        ExecutorService executor =
            Executors.newFixedThreadPool(8);

        for (int i = 0; i < TASK_COUNT; i++) {

            executor.submit(() -> {

                int result = 0;

                for (int j = 0; j < 1000; j++) {
                    result += j;
                }

            });
        }

        executor.shutdown();

        boolean finished = executor.awaitTermination(
            60, TimeUnit.SECONDS
        );

        if (!finished) {
            executor.shutdownNow();
            throw new IllegalStateException(
                "Thread pool did not finish within timeout"
            );
        }

        long end2 = System.nanoTime();

        System.out.println(
            "Thread Pool Time: " +
            (end2 - start2) / 1_000_000.0 +
            " ms"
        );
    }
}