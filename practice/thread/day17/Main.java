import java.util.concurrent.CopyOnWriteArrayList;

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        CopyOnWriteArrayList<String> listeners =
                new CopyOnWriteArrayList<>();

        listeners.add("Email");
        listeners.add("SMS");
        listeners.add("Push");

        Thread reader = new Thread(() -> {

            System.out.println("Reader started");

            for (String listener : listeners) {

                System.out.println(
                    "Reading listener: " + listener
                );

                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            System.out.println("Reader finished");

        }, "Reader");

        Thread writer = new Thread(() -> {

            try {

                Thread.sleep(700);

                listeners.add("WhatsApp");

                System.out.println(
                    "Writer added WhatsApp"
                );

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }

        }, "Writer");

        reader.start();
        writer.start();

        reader.join();
        writer.join();

        System.out.println("Final List:");

        for (String listener : listeners) {
            System.out.println(listener);
        }
    }
}