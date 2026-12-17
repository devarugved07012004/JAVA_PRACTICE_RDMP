package com.learn.orders.pipeline;

import java.util.concurrent.atomic.AtomicInteger;

public class PipelineMetrics {

    private final AtomicInteger validated =
            new AtomicInteger(0);

    private final AtomicInteger processed =
            new AtomicInteger(0);

    private final AtomicInteger failed =
            new AtomicInteger(0);

    public void incrementValidated() {
        validated.incrementAndGet();
    }

    public void incrementProcessed() {
        processed.incrementAndGet();
    }

    public void incrementFailed() {
        failed.incrementAndGet();
    }

    public int getValidated() {
        return validated.get();
    }

    public int getProcessed() {
        return processed.get();
    }

    public int getFailed() {
        return failed.get();
    }

    public void printMetrics(int totalOrders) {

        System.out.println();
        System.out.println("===== PIPELINE METRICS =====");

        System.out.println(
                "Total Orders: " + totalOrders
        );

        System.out.println(
                "Validated: " + getValidated()
        );

        System.out.println(
                "Processed: " + getProcessed()
        );

        System.out.println(
                "Failed: " + getFailed()
        );

        System.out.println(
                "============================"
        );
    }
}