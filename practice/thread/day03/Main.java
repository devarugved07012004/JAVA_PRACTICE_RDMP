// class Counter {

//     int count = 0;

//     public synchronized void increment() {
//         count++;
//     }
// }

// class MyTask implements Runnable {

//     Counter counter;

//     MyTask(Counter counter) {
//         this.counter = counter;
//     }

//     @Override
//     public void run() {

//         for (int i = 0; i < 100000; i++) {
//             counter.increment();
//         }
//     }
// }

// public class Main {

//     public static void main(String[] args)
//             throws InterruptedException {

//         Counter counter = new Counter();

//         MyTask task = new MyTask(counter);

//         Thread t1 = new Thread(task, "Worker-1");
//         Thread t2 = new Thread(task, "Worker-2");

//         t1.start();
//         t2.start();

//         t1.join();
//         t2.join();

//         System.out.println(
//             "Final Counter: " + counter.count
//         );
//     }
// }


class Counter {

    private int count = 0;

    private final Object lock = new Object();

    public void increment() {

        synchronized (lock) {
            count++;
        }
    }

    public int getCount() {

        synchronized (lock) {
            return count;
        }
    }
}

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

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
    }
}