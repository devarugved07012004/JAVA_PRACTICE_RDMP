package com.learn.orders.app;

import com.learn.orders.model.Order;
import com.learn.orders.pipeline.OrderPipeline;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<Order> orders = new ArrayList<>();

        for (int i = 1; i <= 20; i++) {

            int orderId = 100 + i;

            String customerId = "CUST" + i;

            int amount = 1000 + (i * 100);

            // Create two invalid orders
            if (i == 5) {
                amount = 0;
            }

            if (i == 12) {
                customerId = "";
            }

            orders.add(
                new Order(
                    orderId,
                    customerId,
                    amount
                )
            );
        }

        OrderPipeline pipeline =
                new OrderPipeline(orders);

        pipeline.start();
    }
}