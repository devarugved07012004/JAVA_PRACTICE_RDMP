import java.util.*;
import java.util.function.*;
import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        // =====================================
        // PART 1: PREDICATE
        // =====================================

        System.out.println("=== Predicate ===");

        Predicate<Integer> isEven =
                number -> number % 2 == 0;

        System.out.println("10 is even: " + isEven.test(10));
        System.out.println("7 is even: " + isEven.test(7));

        Predicate<String> nonBlank =
                text -> text != null && !text.isBlank();

        System.out.println("Java is non-blank: "
                + nonBlank.test("Java"));

        System.out.println("Empty is non-blank: "
                + nonBlank.test(""));

        System.out.println("Null is non-blank: "
                + nonBlank.test(null));


        // =====================================
        // PART 2: FUNCTION
        // =====================================

        System.out.println("\n=== Function ===");

        Function<String, Integer> length =
                text -> text.length();

        System.out.println("Length of Rugved: "
                + length.apply("Rugved"));

        Function<String, String> uppercase =
                text -> text.toUpperCase();

        System.out.println("Uppercase: "
                + uppercase.apply("java"));

        List<String> words =
                Arrays.asList("Java", "Spring", "Angular");

        System.out.println("Word lengths:");

        for (String word : words) {
            System.out.println(word + " -> "
                    + length.apply(word));
        }


        // =====================================
        // PART 3: CONSUMER
        // =====================================

        System.out.println("\n=== Consumer ===");

        Consumer<String> printer =
                message -> System.out.println(message);

        printer.accept("Learning Consumer Interface");

        List<String> names =
                Arrays.asList("Rugved", "Amit", "Sravya");

        System.out.println("Printing names:");

        names.forEach(printer);


        // =====================================
        // PART 4: SUPPLIER
        // =====================================

        System.out.println("\n=== Supplier ===");

        Supplier<LocalDate> today =
                () -> LocalDate.now();

        System.out.println("Today's Date: " + today.get());

        Supplier<Integer> randomNumber =
                () -> new Random().nextInt(100);

        System.out.println("Random Number: "
                + randomNumber.get());


        // =====================================
        // PART 5: COMBINING INTERFACES
        // =====================================

        System.out.println("\n=== Combining Interfaces ===");

        List<Integer> numbers =
                Arrays.asList(10, 15, 20, 25, 30);

        Predicate<Integer> greaterThan15 =
                number -> number > 15;

        Function<Integer, Integer> square =
                number -> number * number;

        Consumer<Integer> display =
                number -> System.out.println("Result: " + number);

        for (Integer number : numbers) {

            if (greaterThan15.test(number)) {

                int result = square.apply(number);

                display.accept(result);
            }
        }

    }
}