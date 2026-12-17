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

            while (!Thread.currentThread().isInterrupted()) {

                Order order = queue.take();

                // Poison pill
                if (order.getOrderId() == -1) {

                    System.out.println(
                        Thread.currentThread().getName()
                        + " received STOP signal"
                    );

                    break;
                }

                processOrder(order);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                Thread.currentThread().getName()
                + " interrupted"
            );
        }
    }

    private void processOrder(Order order)
            throws InterruptedException {

        try {

            // Stage 1: Validation

            System.out.println(
                Thread.currentThread().getName()
                + " validating Order "
                + order.getOrderId()
            );

            Thread.sleep(100);

            if (!order.isValid()) {

                markFailed(order, "Invalid order details");

                return;
            }

            order.setStatus(OrderStatus.VALIDATED);

            metrics.incrementValidated();

            // Stage 2: Charging

            System.out.println(
                Thread.currentThread().getName()
                + " charging Order "
                + order.getOrderId()
            );

            Thread.sleep(300);

            // Simulated payment failure
            if (order.getOrderId() == 110) {

                throw new RuntimeException(
                    "Payment service failed"
                );
            }

            order.setStatus(OrderStatus.CHARGED);

            // Stage 3: Notification

            System.out.println(
                Thread.currentThread().getName()
                + " notifying Order "
                + order.getOrderId()
            );

            Thread.sleep(300);

            order.setStatus(OrderStatus.NOTIFIED);

            metrics.incrementProcessed();

            System.out.println(
                "Order " + order.getOrderId()
                + " completed successfully"
            );

        } catch (RuntimeException e) {

            markFailed(order, e.getMessage());
        }
    }

    private void markFailed(Order order, String reason) {

        order.setStatus(OrderStatus.FAILED);

        metrics.incrementFailed();

        System.out.println(
            "Order " + order.getOrderId()
            + " FAILED: " + reason
        );
    }
}