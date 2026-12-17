import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        String text =
                "Java Python Java Angular " +
                "Python Java React Angular " +
                "Java React Python Java";

        String[] words = text.split(" ");

        ConcurrentHashMap<String, Integer> wordCount =
                new ConcurrentHashMap<>();

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        for (String word : words) {

            executor.execute(() -> {

                wordCount.merge(
                    word,
                    1,
                    Integer::sum
                );

            });
        }

        executor.shutdown();

        boolean finished = executor.awaitTermination(
            5, TimeUnit.SECONDS
        );

        if (!finished) {
            executor.shutdownNow();
            System.out.println(
                "Tasks did not finish within timeout"
            );
            return;
        }

        System.out.println("Final Word Counts:");

        for (Map.Entry<String, Integer> entry
                : wordCount.entrySet()) {

            System.out.println(
                entry.getKey() + " = " + entry.getValue()
            );
        }
    }
}