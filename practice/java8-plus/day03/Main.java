import java.util.*;
import java.util.function.*;

// Person class
class Person {

    private String name;

    public Person(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

public class Main {

    public static void main(String[] args) {

        // =====================================
        // PART 1: STATIC METHOD REFERENCE
        // =====================================

        System.out.println("=== Static Method Reference ===");

        Function<String, Integer> lambdaConverter =
                text -> Integer.parseInt(text);

        Function<String, Integer> methodConverter =
                Integer::parseInt;

        System.out.println("Lambda Result: "
                + lambdaConverter.apply("100"));

        System.out.println("Method Reference Result: "
                + methodConverter.apply("200"));


        // =====================================
        // PART 2: BOUND INSTANCE METHOD REFERENCE
        // =====================================

        System.out.println("\n=== Bound Instance Method Reference ===");

        Consumer<String> lambdaPrinter =
                message -> System.out.println(message);

        Consumer<String> methodPrinter =
                System.out::println;

        lambdaPrinter.accept("Printed using Lambda");

        methodPrinter.accept("Printed using Method Reference");


        // =====================================
        // PART 3: UNBOUND INSTANCE METHOD REFERENCE
        // =====================================

        System.out.println("\n=== Unbound Instance Method Reference ===");

        Function<String, String> lambdaUppercase =
                text -> text.toUpperCase();

        Function<String, String> methodUppercase =
                String::toUpperCase;

        System.out.println("Lambda: "
                + lambdaUppercase.apply("java"));

        System.out.println("Method Reference: "
                + methodUppercase.apply("spring"));


        // =====================================
        // PART 4: CONSTRUCTOR REFERENCE
        // =====================================

        System.out.println("\n=== Constructor Reference ===");

        Function<String, Person> lambdaCreator =
                name -> new Person(name);

        Function<String, Person> methodCreator =
                Person::new;

        Person person1 = lambdaCreator.apply("Rugved");

        Person person2 = methodCreator.apply("Deva");

        System.out.println("Lambda Created: "
                + person1.getName());

        System.out.println("Method Reference Created: "
                + person2.getName());


        // =====================================
        // PART 5: METHOD REFERENCES WITH LISTS
        // =====================================

        System.out.println("\n=== Method References With Lists ===");

        List<String> names =
                Arrays.asList("rugved", "amit", "sravya");

        System.out.println("Original Names:");

        names.forEach(System.out::println);

        System.out.println("Uppercase Names:");

        names.stream()
                .map(String::toUpperCase)
                .forEach(System.out::println);


        // =====================================
        // PART 6: COMPARATOR METHOD REFERENCE
        // =====================================

        System.out.println("\n=== Comparator Method Reference ===");

        List<String> students =
                new ArrayList<>(
                        Arrays.asList("Rugved", "amit", "Sravya", "deva")
                );

        students.sort(String::compareToIgnoreCase);

        System.out.println("Sorted Students: " + students);

    }
}