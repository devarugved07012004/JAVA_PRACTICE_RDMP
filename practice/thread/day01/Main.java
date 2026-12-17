class MyThread extends Thread {

    @Override
    public void run() {

        System.out.println(
            "Extends Thread: " +
            Thread.currentThread().getName()
        );
    }
}

class MyTask implements Runnable {

    @Override
    public void run() {

        System.out.println(
            "Implements Runnable: " +
            Thread.currentThread().getName()
        );
    }
}

public class Main {

    public static void main(String[] args) {

        // Approach 1: Extending Thread
        MyThread t1 = new MyThread();
        t1.setName("Worker-A");

        // Approach 2: Implementing Runnable
        MyTask task = new MyTask();
        Thread t2 = new Thread(task, "Worker-B");

        // Start both threads
        // t1.start();
        // t2.start();

        t1.run();
        t2.run();
        // Main thread
        System.out.println(
            "Main: " +
            Thread.currentThread().getName()
        );
    }
}