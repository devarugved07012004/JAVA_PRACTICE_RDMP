import java.util.*;
import java.util.stream.*;

public class Main {

    public static void main(String[] args) {

        // =====================================
        // PART 1: SEQUENTIAL STREAM
        // =====================================

        System.out.println("=== Sequential Stream ===");

        List<Integer> numbers =
                Arrays.asList(10, 20, 30, 40, 50);

        numbers.stream()
                .forEach(number -> {

                    System.out.println(
                            number + " processed by "
                            + Thread.currentThread().getName()
                    );

                });


        // =====================================
        // PART 2: PARALLEL STREAM
        // =====================================

        System.out.println("\n=== Parallel Stream ===");

        numbers.parallelStream()
                .forEach(number -> {

                    System.out.println(
                            number + " processed by "
                            + Thread.currentThread().getName()
                    );

                });


        // =====================================
        // PART 3: FOREACHORDERED
        // =====================================

        System.out.println("\n=== forEachOrdered ===");

        numbers.parallelStream()
                .forEachOrdered(System.out::println);


        // =====================================
        // PART 4: PARALLEL REDUCTION
        // =====================================

        System.out.println("\n=== Parallel Reduction ===");

        int sequentialSum = numbers.stream()
                .reduce(0, Integer::sum);

        int parallelSum = numbers.parallelStream()
                .reduce(0, Integer::sum);

        System.out.println(
                "Sequential Sum: " + sequentialSum
        );

        System.out.println(
                "Parallel Sum: " + parallelSum
        );

    }
}