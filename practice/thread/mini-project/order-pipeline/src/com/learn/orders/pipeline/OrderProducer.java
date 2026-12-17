package com.learn.orders.pipeline;

import com.learn.orders.model.Order;

import java.util.List;
import java.util.concurrent.BlockingQueue;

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

                queue.put(order);

                System.out.println(
                    Thread.currentThread().getName()
                    + " produced Order: "
                    + order.getOrderId()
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