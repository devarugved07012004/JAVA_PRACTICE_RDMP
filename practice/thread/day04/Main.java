class Worker implements Runnable {

    private boolean stop = false;

    @Override
    public void run() {

        System.out.println("Worker started");

        while (!stop) {
            // Keep working until stop becomes true
        }

        System.out.println("Worker stopped");
    }

    public void stopWork() {
        stop = true;
    }
}

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        Worker worker = new Worker();

        Thread t1 = new Thread(worker, "Worker-1");

        t1.start();

        Thread.sleep(2000);

        System.out.println("Main requesting worker to stop");

        worker.stopWork();

        t1.join();

        System.out.println("Main finished");
    }
}