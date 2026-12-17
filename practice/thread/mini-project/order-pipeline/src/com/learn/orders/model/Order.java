package com.learn.orders.model;

public class Order {

    private final int orderId;
    private final String customerId;
    private final int amount;

    private OrderStatus status;

    public Order(int orderId, String customerId, int amount) {

        this.orderId = orderId;
        this.customerId = customerId;
        this.amount = amount;

        this.status = OrderStatus.NEW;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public int getAmount() {
        return amount;
    }

    public synchronized OrderStatus getStatus() {
        return status;
    }

    public synchronized void setStatus(OrderStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                "Order status cannot be null"
            );
        }

        this.status = status;
    }

    public boolean isValid() {

        return amount > 0
                && customerId != null
                && !customerId.isBlank();
    }

    @Override
    public String toString() {

        return "Order{" +
                "orderId=" + orderId +
                ", customerId='" + customerId + '\'' +
                ", amount=" + amount +
                ", status=" + getStatus() +
                '}';
    }
}