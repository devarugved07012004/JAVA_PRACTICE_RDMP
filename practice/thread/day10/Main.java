import java.util.LinkedList;
import java.util.Queue;

// Note: Prefer BlockingQueue (e.g., ArrayBlockingQueue) in real code — wait/notify is error-prone.
class BoundedBuffer {

    private final Queue<Integer> queue = new LinkedList<>();
    private final int capacity;

    public BoundedBuffer(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void put(int item) throws InterruptedException {
        while (queue.size() == capacity) {
            System.out.println(Thread.currentThread().getName() + " waiting (buffer full)");
            wait();
        }

        queue.add(item);
        System.out.println(Thread.currentThread().getName() + " produced: " + item + " | size=" + queue.size());
        notifyAll();
    }

    public synchronized int take() throws InterruptedException {
        while (queue.isEmpty()) {
            System.out.println(Thread.currentThread().getName() + " waiting (buffer empty)");
            wait();
        }

        int item = queue.remove();
        System.out.println(Thread.currentThread().getName() + " consumed: " + item + " | size=" + queue.size());
        notifyAll();
        return item;
    }
}

public class Main {

    public static void main(String[] args) throws InterruptedException {

        final int capacity = 2;
        final int totalItems = 10;

        BoundedBuffer buffer = new BoundedBuffer(capacity);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= totalItems; i++) {
                    buffer.put(i);
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= totalItems; i++) {
                    buffer.take();
                    Thread.sleep(250);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("All " + totalItems + " items exchanged.");
    }
}
