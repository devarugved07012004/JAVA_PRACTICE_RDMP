package com.learn.orders.pipeline;

import com.learn.orders.model.Order;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class OrderProducer implements Runnable {

    private final BlockingQueue<Order> queue;
    private final List<Order> orders;

    public OrderProducer(
            BlockingQueue<Order> queue,
            List<Order> orders) {

        this.queue = queue;
        this.orders = orders;
    }

    @Override
    public void run() {

        try {

            for (Order order : orders) {

                long startTime = System.nanoTime();

                System.out.println(
                    "Producer attempting Order "
                    + order.getOrderId()
                    + " | Queue size: "
                    + queue.size()
                );

                queue.put(order);

                long endTime = System.nanoTime();

                long waitingTime =
                        TimeUnit.NANOSECONDS.toMillis(
                            endTime - startTime
                        );

                System.out.println(
                    "Producer added Order "
                    + order.getOrderId()
                    + " | Waited: "
                    + waitingTime + " ms"
                );
            }

            System.out.println(
                "Producer finished adding orders."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                "Producer interrupted."
            );
        }
    }
}