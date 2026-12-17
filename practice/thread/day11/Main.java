import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

public class Main {

    public static void main(String[] args) {

        // Step 1: Create ExecutorService
        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        try {

            // Step 2: Create successful Callable task
            Callable<Integer> successTask = () -> {

                System.out.println(
                    "Success task running on: " +
                    Thread.currentThread().getName()
                );

                Thread.sleep(1000);

                return 42;
            };

            // Step 3: Create failing Callable task
            Callable<Integer> failureTask = () -> {

                System.out.println(
                    "Failure task running on: " +
                    Thread.currentThread().getName()
                );

                throw new RuntimeException(
                    "Something went wrong!"
                );
            };

            // Step 4: Submit both tasks
            Future<Integer> successFuture =
                    executor.submit(successTask);

            Future<Integer> failureFuture =
                    executor.submit(failureTask);

            System.out.println("Both tasks submitted!");

            // Step 5: Retrieve successful task result
            try {

                int result = successFuture.get();

                System.out.println(
                    "Successful Result: " + result
                );

            } catch (ExecutionException e) {

                System.out.println(
                    "Success task failed: " + e.getCause()
                );
            }

            // Step 6: Retrieve failing task result
            try {

                int result = failureFuture.get();

                System.out.println(
                    "Failure Result: " + result
                );

            } catch (ExecutionException e) {

                System.out.println(
                    "Failure task exception: " + e.getCause()
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Main thread interrupted");

        } finally {

            // Step 7: Shutdown ExecutorService
            executor.shutdown();

            System.out.println("Executor shutdown requested");
        }

        System.out.println("Main method completed");
    }
}