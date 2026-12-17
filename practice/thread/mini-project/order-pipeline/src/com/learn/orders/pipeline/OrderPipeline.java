package com.learn.orders.pipeline;

import com.learn.orders.model.Order;

import java.util.ArrayList;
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

        this.queue = new LinkedBlockingQueue<>(2);

        this.metrics = new PipelineMetrics();
    }

    public void start() {

        ExecutorService executor =
                Executors.newFixedThreadPool(workerCount + 1);

        List<Future<?>> workerFutures =
                new ArrayList<>();

        try {

            // Step 1: Submit workers

            for (int i = 1; i <= workerCount; i++) {

                Future<?> future =
                        executor.submit(
                            new OrderWorker(queue, metrics)
                        );

                workerFutures.add(future);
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

            // Step 4: Send poison pills with timeout

            for (int i = 0; i < workerCount; i++) {

                boolean added = queue.offer(
                    new Order(-1, "STOP", 0),
                    5,
                    TimeUnit.SECONDS
                );

                if (!added) {

                    throw new IllegalStateException(
                        "Unable to send STOP signal"
                    );
                }
            }

            // Step 5: Shutdown executor

            executor.shutdown();

            // Step 6: Wait for termination

            boolean finished =
                    executor.awaitTermination(
                        30, TimeUnit.SECONDS
                    );

            if (!finished) {

                throw new IllegalStateException(
                    "Executor shutdown timed out"
                );
            }

            // Step 7: Inspect worker Futures

            for (Future<?> future : workerFutures) {

                future.get();
            }

            System.out.println(
                "All workers completed successfully."
            );

            // Step 8: Print results

            printResults();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                "Pipeline interrupted."
            );

        } catch (ExecutionException e) {

            System.out.println(
                "Worker or producer failed: "
                + e.getCause()
            );

        } catch (RuntimeException e) {

            System.out.println(
                "Pipeline error: " + e.getMessage()
            );

        } finally {

            if (!executor.isTerminated()) {

                executor.shutdownNow();

                try {

                    if (!executor.awaitTermination(
                            5, TimeUnit.SECONDS)) {

                        System.out.println(
                            "WARNING: Some tasks did not terminate"
                        );
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void printResults() {

        System.out.println();
        System.out.println("Final Order Status:");

        for (Order order : orders) {
            System.out.println(order);
        }

        metrics.printMetrics(orders.size());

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
    }
}