import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Custom Functional Interface
@FunctionalInterface
interface StringOp {
    String apply(String value);
}

// Another Functional Interface
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}

public class Main {

    public static void main(String[] args) {

        // =========================================
        // PART 1: Anonymous Comparator
        // =========================================

        System.out.println("=== Anonymous Comparator ===");

        List<String> names = new ArrayList<>();

        names.add("Rugved");
        names.add("amit");
        names.add("Sravya");
        names.add("deva");

        System.out.println("Original List: " + names);

        Collections.sort(names, new Comparator<String>() {

            @Override
            public int compare(String a, String b) {
                return a.compareToIgnoreCase(b);
            }

        });

        System.out.println("Sorted List: " + names);


        // =========================================
        // PART 2: Lambda Comparator
        // =========================================

        System.out.println("\n=== Lambda Comparator ===");

        List<String> students = new ArrayList<>();

        students.add("Rugved");
        students.add("amit");
        students.add("Sravya");
        students.add("deva");

        System.out.println("Original List: " + students);

        Collections.sort(students,
                (a, b) -> a.compareToIgnoreCase(b));

        System.out.println("Sorted List: " + students);


        // =========================================
        // PART 3: Runnable Lambda
        // =========================================

        System.out.println("\n=== Runnable Lambda ===");

        Runnable task = () -> {
            System.out.println("Learning Java 8 Features!");
            System.out.println("Running on: "
                    + Thread.currentThread().getName());
        };

        Thread thread = new Thread(task);

        thread.start();

        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


        // =========================================
        // PART 4: Custom Functional Interface
        // =========================================

        System.out.println("\n=== Custom Functional Interface ===");

        StringOp uppercase = value -> value.toUpperCase();

        String result = uppercase.apply("java");

        System.out.println("Uppercase Result: " + result);


        // =========================================
        // PART 5: Lambda With Parameters
        // =========================================

        System.out.println("\n=== Calculator Lambda ===");

        Calculator addition = (a, b) -> a + b;

        Calculator multiplication = (a, b) -> a * b;

        System.out.println("Addition: "
                + addition.calculate(10, 20));

        System.out.println("Multiplication: "
                + multiplication.calculate(10, 20));


        // =========================================
        // PART 6: Block Lambda
        // =========================================

        System.out.println("\n=== Block Lambda ===");

        Calculator subtraction = (a, b) -> {

            int resultValue = a - b;

            System.out.println("Performing subtraction...");

            return resultValue;
        };

        System.out.println("Subtraction: "
                + subtraction.calculate(20, 10));

    }
}