import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        BlockingQueue<Integer> queue =
                new ArrayBlockingQueue<>(10);

        AtomicInteger consumedCount =
                new AtomicInteger(0);

        // Producer task
        Runnable producerTask = () -> {

            try {

                for (int i = 1; i <= 50; i++) {

                    queue.put(i);

                    System.out.println(
                        "Produced: " + i
                    );
                }

                // One stop signal per consumer
                queue.put(-1);
                queue.put(-1);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }
        };

        // Consumer task
        Runnable consumerTask = () -> {

            try {

                while (true) {

                    int product = queue.take();

                    if (product == -1) {
                        break;
                    }

                    System.out.println(
                        Thread.currentThread().getName()
                        + " consumed: " + product
                    );

                    consumedCount.incrementAndGet();
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }
        };

        Thread producer =
                new Thread(producerTask, "Producer");

        Thread consumer1 =
                new Thread(consumerTask, "Consumer-1");

        Thread consumer2 =
                new Thread(consumerTask, "Consumer-2");

        producer.start();
        consumer1.start();
        consumer2.start();

        producer.join();
        consumer1.join();
        consumer2.join();

        System.out.println(
            "Total consumed: " + consumedCount.get()
        );

        System.out.println(
            "Remaining in queue: " + queue.size()
        );
    }
}