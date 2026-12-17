package com.learn.orders.app;

import com.learn.orders.model.Order;
import com.learn.orders.pipeline.OrderPipeline;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<Order> orders = List.of(

                new Order(101, "CUST001", 2500),
                new Order(102, "CUST002", 0),
                new Order(103, "", 1500),
                new Order(104, "CUST004", 3000),
                new Order(105, "CUST005", 4500)
        );

        OrderPipeline pipeline =
                new OrderPipeline(orders);

        pipeline.start();
    }
}