package com.learn.orders.pipeline;

import com.learn.orders.model.Order;
import com.learn.orders.model.OrderStatus;

import java.util.concurrent.BlockingQueue;

public class OrderWorker implements Runnable {

    private final BlockingQueue<Order> queue;
    private final PipelineMetrics metrics;

    public OrderWorker(
            BlockingQueue<Order> queue,
            PipelineMetrics metrics) {

        this.queue = queue;
        this.metrics = metrics;
    }

    @Override
    public void run() {

        try {

            while (true) {

                // Step 1: Take order
                Order order = queue.take();

                // Step 2: Check poison pill
                if (order.getOrderId() == -1) {

                    System.out.println(
                        Thread.currentThread().getName()
                        + " received STOP signal"
                    );

                    break;
                }

                // Step 3: Validate order
                System.out.println(
                    Thread.currentThread().getName()
                    + " validating Order "
                    + order.getOrderId()
                );

                Thread.sleep(50);

                if (!order.isValid()) {

                    order.setStatus(OrderStatus.FAILED);

                    metrics.incrementFailed();

                    System.out.println(
                        "Order " + order.getOrderId()
                        + " FAILED validation"
                    );

                    continue;
                }

                order.setStatus(OrderStatus.VALIDATED);

                metrics.incrementValidated();

                // Step 4: Charge order
                System.out.println(
                    Thread.currentThread().getName()
                    + " charging Order "
                    + order.getOrderId()
                );

                Thread.sleep(100);

                order.setStatus(OrderStatus.CHARGED);

                // Step 5: Notify customer
                System.out.println(
                    Thread.currentThread().getName()
                    + " notifying Order "
                    + order.getOrderId()
                );

                Thread.sleep(100);

                order.setStatus(OrderStatus.NOTIFIED);

                metrics.incrementProcessed();

                System.out.println(
                    "Order " + order.getOrderId()
                    + " completed successfully"
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                Thread.currentThread().getName()
                + " interrupted"
            );
        }
    }
}