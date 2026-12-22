import java.util.*;
import java.util.stream.*;
import java.util.function.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;

// =====================================
// EMPLOYEE CLASS
// =====================================

class Employee {

    private int id;
    private String name;
    private String department;
    private int age;

    public Employee(int id, String name,
                    String department, int age) {

        this.id = id;
        this.name = name;
        this.department = department;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String toString() {
        return name + "(" + age + ")";
    }
}

// =====================================
// ORDER CLASS
// =====================================

class Order {

    private List<String> products;

    public Order(List<String> products) {
        this.products = products;
    }

    public List<String> getProducts() {
        return products;
    }
}

// =====================================
// USER CLASS
// =====================================

class User {

    private int id;
    private String name;
    private String email;

    public User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Optional<String> getEmailOptional() {
        return Optional.ofNullable(email);
    }
}

// =====================================
// LIBRARY BOOK CLASS
// =====================================

class LibraryBook {

    private String title;
    private LocalDate dueDate;
    private boolean returned;

    public LibraryBook(String title,
                       LocalDate dueDate,
                       boolean returned) {

        this.title = title;
        this.dueDate = dueDate;
        this.returned = returned;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isOverdue(LocalDate today) {
        return !returned && dueDate.isBefore(today);
    }

    public long getOverdueDays(LocalDate today) {

        if (!isOverdue(today)) {
            return 0;
        }

        return ChronoUnit.DAYS.between(dueDate, today);
    }
}

// =====================================
// MAIN CLASS
// =====================================

public class Main {

    public static Optional<User> findUserById(
            List<User> users, int id) {

        return users.stream()
                .filter(user -> user.getId() == id)
                .findFirst();
    }

    public static void main(String[] args) {

        // =====================================
        // DAY 8: GROUPING BY
        // =====================================

        System.out.println("=== Day 8: Collectors ===");

        List<Employee> employees = Arrays.asList(
                new Employee(101, "Rugved", "IT", 24),
                new Employee(102, "Amit", "HR", 28),
                new Employee(103, "Sravya", "IT", 26),
                new Employee(104, "Deva", "Finance", 17)
        );

        Map<String, List<Employee>> grouped =
                employees.stream()
                        .collect(Collectors.groupingBy(
                                Employee::getDepartment
                        ));

        System.out.println("Grouped: " + grouped);


        // =====================================
        // PARTITIONING BY
        // =====================================

        Map<Boolean, List<Employee>> partitioned =
                employees.stream()
                        .collect(Collectors.partitioningBy(
                                employee -> employee.getAge() >= 18
                        ));

        System.out.println("Partitioned: " + partitioned);


        // =====================================
        // JOINING
        // =====================================

        String joinedNames = employees.stream()
                .map(Employee::getName)
                .collect(Collectors.joining(", "));

        System.out.println("Joined Names: " + joinedNames);


        // =====================================
        // GROUPING WITH COUNTING
        // =====================================

        Map<String, Long> departmentCounts =
                employees.stream()
                        .collect(Collectors.groupingBy(
                                Employee::getDepartment,
                                Collectors.counting()
                        ));

        System.out.println("Department Counts: "
                + departmentCounts);


        // =====================================
        // DAY 9: TO MAP
        // =====================================

        System.out.println("\n=== Day 9: toMap ===");

        Map<Integer, String> employeeMap =
                employees.stream()
                        .collect(Collectors.toMap(
                                Employee::getId,
                                Employee::getName
                        ));

        System.out.println("Employee Map: " + employeeMap);


        // =====================================
        // DUPLICATE KEYS
        // =====================================

        List<String> names =
                Arrays.asList("Rugved", "Rohan", "Amit");

        try {

            names.stream()
                    .collect(Collectors.toMap(
                            name -> name.charAt(0),
                            name -> name
                    ));

        } catch (IllegalStateException e) {

            System.out.println(
                    "Duplicate key detected: "
                    + e.getClass().getSimpleName()
            );
        }

        Map<Character, String> merged =
                names.stream()
                        .collect(Collectors.toMap(
                                name -> name.charAt(0),
                                name -> name,
                                (existing, incoming) ->
                                        existing + "|" + incoming
                        ));

        System.out.println("Merged Map: " + merged);


        // =====================================
        // MAP.MERGE
        // =====================================

        Map<String, Integer> stock = new HashMap<>();

        stock.put("Laptop", 10);

        stock.merge("Laptop", 5, Integer::sum);

        System.out.println("Stock: " + stock);


        // =====================================
        // DAY 10: FLATMAP
        // =====================================

        System.out.println("\n=== Day 10: flatMap ===");

        List<List<String>> nested = Arrays.asList(
                Arrays.asList("Java", "Spring"),
                Arrays.asList("Angular", "React"),
                Arrays.asList("SQL", "MongoDB")
        );

        List<String> flattened = nested.stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        System.out.println("Flattened: " + flattened);


        // =====================================
        // FLATMAP WITH ORDERS
        // =====================================

        List<Order> orders = Arrays.asList(
                new Order(Arrays.asList("Laptop", "Mouse")),
                new Order(Arrays.asList("Keyboard", "Monitor"))
        );

        List<String> allProducts = orders.stream()
                .flatMap(order -> order.getProducts().stream())
                .collect(Collectors.toList());

        System.out.println("All Products: " + allProducts);


        // =====================================
        // DAY 11: OPTIONAL
        // =====================================

        System.out.println("\n=== Day 11: Optional ===");

        List<User> users = Arrays.asList(
                new User(1, "Rugved", "rugved@example.com"),
                new User(2, "Amit", null)
        );

        Optional<User> foundUser = findUserById(users, 1);

        foundUser.ifPresent(user ->
                System.out.println("Found User: "
                        + user.getName())
        );

        Optional<User> missingUser = findUserById(users, 99);

        String missingName = missingUser
                .map(User::getName)
                .orElse("Unknown");

        System.out.println("Missing User: " + missingName);


        // =====================================
        // OPTIONAL FLATMAP
        // =====================================

        Optional<String> email = findUserById(users, 1)
                .flatMap(User::getEmailOptional);

        System.out.println("Email: "
                + email.orElse("No Email"));


        // =====================================
        // ORELSEGET
        // =====================================

        String fallback = missingUser
                .map(User::getName)
                .orElseGet(() -> "Default User");

        System.out.println("Fallback: " + fallback);


        // =====================================
        // ORELSETHROW
        // =====================================

        try {

            User requiredUser = findUserById(users, 99)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "User not found"
                            )
                    );

            System.out.println(requiredUser.getName());

        } catch (IllegalArgumentException e) {

            System.out.println("Error: " + e.getMessage());
        }


        // =====================================
        // DAY 12: LOCAL DATE
        // =====================================

        System.out.println("\n=== Day 12: Date/Time ===");

        LocalDate fixedDate = LocalDate.of(2026, 10, 22);

        LocalDate nextWeek = fixedDate.plusDays(7);

        LocalDate previousMonth = fixedDate.minusMonths(1);

        System.out.println("Original Date: " + fixedDate);
        System.out.println("Next Week: " + nextWeek);
        System.out.println("Previous Month: " + previousMonth);

        System.out.println("Is Before: "
                + fixedDate.isBefore(nextWeek));


        // =====================================
        // LOCAL DATE TIME
        // =====================================

        LocalDateTime meeting =
                LocalDateTime.of(2026, 10, 22, 10, 30);

        System.out.println("Meeting: " + meeting);

        System.out.println("After 2 Hours: "
                + meeting.plusHours(2));


        // =====================================
        // PERIOD AND DURATION
        // =====================================

        Period period = Period.between(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1)
        );

        Duration duration = Duration.between(
                LocalTime.of(10, 0),
                LocalTime.of(12, 30)
        );

        System.out.println("Period: " + period);
        System.out.println("Duration: " + duration);


        // =====================================
        // CHRONOUNIT
        // =====================================

        long days = ChronoUnit.DAYS.between(
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 10)
        );

        System.out.println("Days Between: " + days);


        // =====================================
        // DAY 13: TIME ZONES
        // =====================================

        System.out.println("\n=== Day 13: Time Zones ===");

        Instant instant = Instant.now();

        ZonedDateTime indiaTime =
                instant.atZone(ZoneId.of("Asia/Kolkata"));

        ZonedDateTime utcTime =
                instant.atZone(ZoneId.of("UTC"));

        DateTimeFormatter zoneFormatter =
                DateTimeFormatter.ofPattern(
                        "uuuu-MM-dd HH:mm XXX"
                );

        System.out.println("India: "
                + indiaTime.format(zoneFormatter));

        System.out.println("UTC: "
                + utcTime.format(zoneFormatter));


        // =====================================
        // FORMATTING AND PARSING
        // =====================================

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd/MM/uuuu");

        LocalDate date = LocalDate.of(2026, 10, 22);

        String formatted = date.format(formatter);

        LocalDate parsed = LocalDate.parse(
                formatted, formatter
        );

        System.out.println("Formatted: " + formatted);
        System.out.println("Parsed: " + parsed);


        // =====================================
        // DAY 14: LIBRARY PROJECT
        // =====================================

        System.out.println("\n=== Day 14: Library Project ===");

        LocalDate today = LocalDate.of(2026, 10, 22);

        List<LibraryBook> books = Arrays.asList(
                new LibraryBook(
                        "Java Fundamentals",
                        LocalDate.of(2026, 10, 15),
                        false
                ),
                new LibraryBook(
                        "Spring Boot",
                        LocalDate.of(2026, 10, 30),
                        false
                ),
                new LibraryBook(
                        "Clean Code",
                        LocalDate.of(2026, 10, 10),
                        true
                )
        );

        List<LibraryBook> overdueBooks = books.stream()
                .filter(book -> book.isOverdue(today))
                .collect(Collectors.toList());

        for (LibraryBook book : overdueBooks) {

            System.out.println(
                    book.getTitle()
                    + " - Overdue Days: "
                    + book.getOverdueDays(today)
            );
        }

    }
}