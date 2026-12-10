import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

class Counter {

    private int count = 0;

    private final ReentrantLock lock = new ReentrantLock();

    public void increment() {

        lock.lock();

        try {
            count++;
        } finally {
            lock.unlock();
        }
    }

    public int getCount() {

        lock.lock();

        try {
            return count;
        } finally {
            lock.unlock();
        }
    }
}

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        // PART 1: Thread-safe counter

        Counter counter = new Counter();

        Runnable task = () -> {

            for (int i = 0; i < 100000; i++) {
                counter.increment();
            }
        };

        Thread t1 = new Thread(task, "Worker-1");
        Thread t2 = new Thread(task, "Worker-2");

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println(
            "Final Counter: " + counter.getCount()
        );

        // PART 2: Timed tryLock demonstration

        ReentrantLock demoLock = new ReentrantLock();

        Thread holder = new Thread(() -> {

            demoLock.lock();

            try {

                System.out.println("Thread 1 acquired lock");

                Thread.sleep(3000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } finally {

                demoLock.unlock();

                System.out.println("Thread 1 released lock");
            }

        }, "Thread-1");

        Thread waiter = new Thread(() -> {

            try {

                if (demoLock.tryLock(
                        1000, TimeUnit.MILLISECONDS)) {

                    try {

                        System.out.println(
                            "Thread 2 acquired lock"
                        );

                    } finally {

                        demoLock.unlock();
                    }

                } else {

                    System.out.println(
                        "Thread 2 could not acquire lock"
                    );
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }

        }, "Thread-2");

        holder.start();

        // Ensure holder has acquired the lock
        // before starting waiter.
        while (!demoLock.isLocked()) {
            Thread.yield();
        }

        waiter.start();

        holder.join();
        waiter.join();

        System.out.println("Program completed");
    }
}
