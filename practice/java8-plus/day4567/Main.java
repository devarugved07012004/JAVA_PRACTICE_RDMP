import java.util.*;
import java.util.stream.*;

public class Main {

    public static void main(String[] args) {

        // =====================================
        // DAY 4: STREAM FUNDAMENTALS
        // =====================================

        System.out.println("=== Day 4: Stream Basics ===");

        List<String> words = Arrays.asList(
                "Java", "Spring", "AI", "Angular", "SQL"
        );

        System.out.println("Original: " + words);

        List<String> result = words.stream()
                .filter(word -> word.length() > 3)
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        System.out.println("Filtered and Mapped: " + result);

        System.out.println("Original After Stream: " + words);


        // =====================================
        // DAY 4: LAZY EVALUATION
        // =====================================

        System.out.println("\n=== Lazy Evaluation ===");

        List<Integer> lazyNumbers =
                Arrays.asList(10, 20, 30);

        Stream<Integer> lazyStream = lazyNumbers.stream()
                .filter(n -> {
                    System.out.println("Filtering: " + n);
                    return n > 10;
                });

        System.out.println("Pipeline Created");

        lazyStream.forEach(System.out::println);


        // =====================================
        // DAY 5: INTERMEDIATE OPERATIONS
        // =====================================

        System.out.println("\n=== Day 5: Intermediate Operations ===");

        List<Integer> numbers = Arrays.asList(
                40, 10, 20, 10, 30, 20, 50
        );

        System.out.println("Original: " + numbers);

        List<Integer> uniqueSorted = numbers.stream()
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        System.out.println("Distinct + Sorted: " + uniqueSorted);

        List<Integer> window = numbers.stream()
                .skip(2)
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("Skip 2 + Limit 3: " + window);

        List<Integer> descending = numbers.stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        System.out.println("Descending: " + descending);


        // =====================================
        // DAY 5: PEEK
        // =====================================

        System.out.println("\n=== Peek Demonstration ===");

        List<Integer> peekResult = numbers.stream()
                .filter(n -> n > 20)
                .peek(n -> System.out.println("After Filter: " + n))
                .map(n -> n * 2)
                .collect(Collectors.toList());

        System.out.println("Peek Result: " + peekResult);


        // =====================================
        // DAY 6: MATCHING OPERATIONS
        // =====================================

        System.out.println("\n=== Day 6: Matching ===");

        List<Integer> matchNumbers =
                Arrays.asList(10, 20, 30, 40);

        boolean any = matchNumbers.stream()
                .anyMatch(n -> n > 25);

        boolean all = matchNumbers.stream()
                .allMatch(n -> n > 5);

        boolean none = matchNumbers.stream()
                .noneMatch(n -> n < 0);

        System.out.println("Any > 25: " + any);
        System.out.println("All > 5: " + all);
        System.out.println("None < 0: " + none);


        // =====================================
        // DAY 6: FINDING OPERATIONS
        // =====================================

        System.out.println("\n=== Finding Operations ===");

        Optional<Integer> first = matchNumbers.stream()
                .filter(n -> n > 15)
                .findFirst();

        Optional<Integer> anyNumber = matchNumbers.stream()
                .filter(n -> n > 15)
                .findAny();

        System.out.println("Find First: " + first);
        System.out.println("Find Any: " + anyNumber);

        int missing = matchNumbers.stream()
                .filter(n -> n > 100)
                .findFirst()
                .orElse(-1);

        System.out.println("Missing Value: " + missing);


        // =====================================
        // DAY 7: REDUCE
        // =====================================

        System.out.println("\n=== Day 7: Reduce ===");

        List<Integer> values =
                Arrays.asList(10, 20, 30, 40);

        int sum = values.stream()
                .reduce(0, Integer::sum);

        System.out.println("Reduce Sum: " + sum);

        int product = values.stream()
                .reduce(1, (a, b) -> a * b);

        System.out.println("Reduce Product: " + product);


        // =====================================
        // DAY 7: COLLECT
        // =====================================

        System.out.println("\n=== Collect ===");

        List<Integer> squares = values.stream()
                .map(n -> n * n)
                .collect(Collectors.toList());

        System.out.println("Squares: " + squares);

        int collectedSum = values.stream()
                .collect(Collectors.summingInt(Integer::intValue));

        double average = values.stream()
                .collect(Collectors.averagingInt(Integer::intValue));

        System.out.println("Collected Sum: " + collectedSum);
        System.out.println("Average: " + average);

        System.out.println("Sums Equal: " + (sum == collectedSum));
    }
}