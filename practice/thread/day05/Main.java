class Worker implements Runnable {

    private final int sleepTime;

    public Worker(int sleepTime) {
        this.sleepTime = sleepTime;
    }

    @Override
    public void run() {

        try {

            System.out.println(
                Thread.currentThread().getName()
                + " started"
            );

            Thread.sleep(sleepTime);

            System.out.println(
                Thread.currentThread().getName()
                + " completed"
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                Thread.currentThread().getName()
                + " interrupted"
            );
        }
    }
}

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        long startTime = System.currentTimeMillis();

        Thread t1 = new Thread(
            new Worker(200), "Worker-1"
        );

        Thread t2 = new Thread(
            new Worker(400), "Worker-2"
        );

        Thread t3 = new Thread(
            new Worker(600), "Worker-3"
        );

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        long endTime = System.currentTimeMillis();

        System.out.println("All workers completed");

        System.out.println(
            "Total time: " + (endTime - startTime) + " ms"
        );
    }
}