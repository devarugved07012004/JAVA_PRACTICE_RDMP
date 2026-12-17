package com.learn.orders.pipeline;

import com.learn.orders.model.Order;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;

public class OrderPipeline {

    private final List<Order> orders;

    private final BlockingQueue<Order> queue;

    private final PipelineMetrics metrics;

    private final int workerCount = 3;

    public OrderPipeline(List<Order> orders) {

        this.orders = orders;

        this.queue = new LinkedBlockingQueue<>(10);

        this.metrics = new PipelineMetrics();
    }

    public void start() {

        ExecutorService executor =
                Executors.newFixedThreadPool(workerCount + 1);

        try {

            // Step 1: Submit workers

            for (int i = 1; i <= workerCount; i++) {

                executor.submit(
                    new OrderWorker(queue, metrics)
                );
            }

            // Step 2: Submit producer

            OrderProducer producer =
                    new OrderProducer(queue, orders);

            Future<?> producerFuture =
                    executor.submit(producer);

            // Step 3: Wait for producer

            producerFuture.get();

            System.out.println(
                "Producer finished. Sending STOP signals."
            );

            // Step 4: Send poison pills

            for (int i = 0; i < workerCount; i++) {

                queue.put(
                    new Order(-1, "STOP", 0)
                );
            }

            // Step 5: Shutdown executor

            executor.shutdown();

            // Step 6: Wait for termination

            boolean finished =
                    executor.awaitTermination(
                        10, TimeUnit.SECONDS
                    );

            if (!finished) {

                System.out.println(
                    "Executor did not terminate in time."
                );

                executor.shutdownNow();

            } else {

                System.out.println(
                    "All workers completed successfully."
                );
            }

            // Step 7: Print final results

            System.out.println();
            System.out.println("Final Order Status:");

            for (Order order : orders) {
                System.out.println(order);
            }

            metrics.printMetrics(orders.size());

            // Step 8: Verify invariant

            int totalCompleted =
                    metrics.getProcessed() + metrics.getFailed();

            if (totalCompleted == orders.size()) {

                System.out.println(
                    "All orders accounted for!"
                );

            } else {

                System.out.println(
                    "WARNING: Order count mismatch!"
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            executor.shutdownNow();

            System.out.println(
                "Pipeline interrupted."
            );

        } catch (ExecutionException e) {

            executor.shutdownNow();

            System.out.println(
                "Pipeline failed: " + e.getCause()
            );

        } finally {

            if (!executor.isShutdown()) {
                executor.shutdownNow();
            }
        }
    }
}