import java.util.*;
import java.util.stream.*;

public class Main {

    public static void main(String[] args) {

        // =====================================
        // PART 1: SAFE PARALLEL COLLECTION
        // =====================================

        System.out.println("=== Safe Parallel Collection ===");

        List<Integer> numbers =
                IntStream.rangeClosed(1, 1000)
                        .parallel()
                        .boxed()
                        .collect(Collectors.toList());

        System.out.println(
                "Collected Size: " + numbers.size()
        );


        // =====================================
        // PART 2: SAFE PARALLEL COUNTING
        // =====================================

        System.out.println("\n=== Safe Parallel Counting ===");

        long count =
                IntStream.rangeClosed(1, 1000)
                        .parallel()
                        .count();

        System.out.println("Count: " + count);


        // =====================================
        // PART 3: SAFE PARALLEL REDUCTION
        // =====================================

        System.out.println("\n=== Safe Parallel Reduction ===");

        int sum =
                IntStream.rangeClosed(1, 1000)
                        .parallel()
                        .sum();

        System.out.println("Sum: " + sum);

    }
}