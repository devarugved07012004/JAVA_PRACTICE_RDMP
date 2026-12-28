# Module 06: Java 8+ Features — Comprehensive Revision Notes

**Learner:** Rugved Deva  
**Scope:** Days 1–21 | **Language level:** Java 8 core, with newer APIs explicitly marked  
**Purpose:** Relearn the *why*, *how*, syntax, execution flow, pitfalls, and practical decisions without needing the original lessons.

> **Progress honesty:** Days 1–2 and 4–16 were taught and assessed in varying depth; Day 3 code ran but its assessment was not completed. Day 17 fundamentals were assessed, while its full practical exercise was not confirmed. Days 18–21 were covered as an overview rather than a completed project/mastery gate. This document covers all 21 days, including those not fully practiced. The combined programs from the learning journey are condensed into reproducible focused examples here; the original larger programs can be retained separately.

## How to use these notes

1. Read the problem and concept for a day before looking at the code.
2. Predict output, then compile and run the snippet (put snippets in `Main.java` with the imports indicated).
3. Explain the type of every Stream stage, especially `map`, `flatMap`, and primitive conversions.
4. Review the pitfalls and self-check at the end of each day.
5. Revisit Days 15–17 if parallelism, boxing, or stream conversion becomes confusing.

**Common imports:**

```java
import java.util.*;
import java.util.function.*;
import java.util.stream.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;
```

---

# Week 1: Lambdas and Core Streams

## Day 1 — Lambda Expressions and Functional Interfaces

### Why they exist
Before Java 8, supplying a tiny callback often required an anonymous class. A lambda expresses the *behavior* required by a functional interface without boilerplate.

```java
List<String> names = new ArrayList<>(Arrays.asList("Rugved", "amit", "Sravya"));
Collections.sort(names, new Comparator<String>() {
    @Override public int compare(String a, String b) {
        return a.compareToIgnoreCase(b);
    }
});
// Equivalent comparator behavior:
names.sort((a, b) -> a.compareToIgnoreCase(b));
System.out.println(names); // [amit, Rugved, Sravya]
```

A **functional interface** has exactly one abstract method (SAM). Default/static methods do not count; abstract declarations matching public `Object` methods do not count toward the SAM count. `@FunctionalInterface` requests a compile-time check.

```java
@FunctionalInterface
interface StringOp { String apply(String value); }

StringOp upper = value -> value.toUpperCase();
System.out.println(upper.apply("java")); // JAVA
```

**Execution trace:** Assignment creates/evaluates a functional-interface instance representing the behavior; it does **not** call `toUpperCase`. `apply("java")` invokes the lambda body, producing `"JAVA"`.

**Lambda shapes:** `() -> action()`, `x -> x * 2`, `(a,b) -> a+b`, `(a,b) -> { int c=a+b; return c; }`. In a block lambda returning a value, use `return`. Types are inferred from the target functional interface. A lambda is not itself a thread: `Runnable r = () -> ...; r.run()` runs on the caller; `new Thread(r).start()` starts a new thread.

**Common misunderstanding clarified:** Two `Calculator` variables can have the same interface type yet hold different implementations (`(a,b)->a+b` and `(a,b)->a*b`). The variable used for `calculate()` determines the behavior invoked.

**Self-check:** Why does adding a second abstract method prevent lambda assignment? Because no unique SAM contract remains.

## Day 2 — Predicate, Function, Consumer, Supplier

These reusable interfaces from `java.util.function` avoid creating a custom interface for every simple operation.

| Interface | Abstract method | Meaning | Example |
|---|---|---|---|
| `Predicate<T>` | `boolean test(T)` | Check | `n -> n > 10` |
| `Function<T,R>` | `R apply(T)` | Transform | `String::length` |
| `Consumer<T>` | `void accept(T)` | Act | `System.out::println` |
| `Supplier<T>` | `T get()` | Produce with no input | `LocalDate::now` |

```java
Predicate<String> nonBlank = s -> s != null && !s.isBlank(); // isBlank: Java 11+
Function<String,Integer> length = String::length;
Consumer<String> print = System.out::println;
Supplier<LocalDate> today = LocalDate::now;
System.out.println(nonBlank.test(null)); // false, short-circuit &&
System.out.println(length.apply("Rugved")); // 6 (int boxed to Integer)
print.accept("Hello"); // Hello
System.out.println(today.get()); // current date at invocation
```

**Flow:** `test` decides whether to proceed; `apply` transforms; `accept` has no return value; `get` invokes a zero-argument producer. Assigning `printer.accept(...)` to a `String` fails because `accept` returns `void`.

**Composition:** `p1.and(p2)`, `.or()`, `.negate()` combine predicates; `f.andThen(g)` applies `f` then `g`, while `f.compose(g)` applies `g` then `f`. The methods are default methods, not extra abstract methods.

**Example:** `Predicate<Integer> valid = n -> n > 10; valid = valid.and(n -> n < 50);` gives true for 20, false for 60.

**Pitfall:** `Supplier.get()` can return the same value each time; it is not automatically random or changing.

## Day 3 — Method References

A method reference is a compact lambda when the lambda merely delegates to an existing method. It is not an immediate method call.

| Form | Example | Equivalent lambda |
|---|---|---|
| Static | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| Bound instance | `System.out::println` | `s -> System.out.println(s)` |
| Unbound instance | `String::toUpperCase` | `s -> s.toUpperCase()` |
| Constructor | `Person::new` | `s -> new Person(s)` |

```java
Function<String,Integer> parse = Integer::parseInt;
Function<String,String> upper = String::toUpperCase;
Consumer<String> print = System.out::println;
System.out.println(parse.apply("250")); // 250
System.out.println(upper.apply("spring")); // SPRING
print.accept("done"); // done
```

**Receiver distinction:** `System.out::println` is bound to the existing `PrintStream` receiver. In `String::toUpperCase`, the input String becomes the receiver. For `Comparator<String>`, `String::compareToIgnoreCase` corresponds to `(a,b) -> a.compareToIgnoreCase(b)`; the first argument is the receiver and the second is the method argument.

**Constructor example:**

```java
class Person { final String name; Person(String name) { this.name = name; } }
Function<String,Person> factory = Person::new;
Person p = factory.apply("Rugved"); // constructor runs here, not on assignment
```

Choose a lambda for additional logic; choose a method reference when it genuinely improves readability.

## Day 4 — Stream Pipeline Fundamentals

A Collection stores elements; a Stream describes a one-use processing pipeline over a source. A typical pipeline is **source → intermediate operations → terminal operation**.

```java
List<String> words = Arrays.asList("Java", "Spring", "AI", "Angular", "SQL");
List<String> result = words.stream()                // source
    .filter(w -> w.length() > 3)                    // Predicate, Stream<String>
    .map(String::toLowerCase)                       // Function, Stream<String>
    .collect(Collectors.toList());                 // terminal, List<String>
System.out.println(result); // [java, spring, angular]
System.out.println(words);  // unchanged
```

**Execution:** On terminal collection, `Java` passes filter and becomes `java`; `Spring` becomes `spring`; `AI` fails; `Angular` becomes `angular`; `SQL` fails. Stateless `filter` and `map` can run element-by-element, not necessarily in separate whole-list passes.

**Lazy evaluation:** Building `Stream<Integer> s = Stream.of(10,20,30).filter(n -> {System.out.println(n); return n>10;});` prints nothing. Calling `s.forEach(System.out::println)` triggers traversal. Some terminals can optimize away intermediate actions: `Stream.of(1,2,3).peek(System.out::println).count()` may count without invoking `peek`.

**Pitfall:** Do not reuse a Stream after a terminal operation. Create a new Stream from the collection.

## Day 5 — Intermediate Operations

- `filter(Predicate)` selects elements without changing their type.
- `map(Function)` transforms each element and may change its type.
- `distinct()` removes duplicates using equality; ordered streams preserve first occurrences.
- `sorted()` sorts by natural order or comparator; unlike `List.sort`, it does not reorder the source list.
- `skip(n)` discards the first `n` elements; `limit(n)` takes at most `n`.
- `peek(Consumer)` observes elements at its location in a pipeline, mainly for debugging.

```java
List<Integer> data = Arrays.asList(5,10,5,20,15,10,30);
List<Integer> result = data.stream().distinct().sorted()
    .skip(1).limit(3).collect(Collectors.toList());
System.out.println(result); // [10, 15, 20]
```

**Trace:** distinct → `[5,10,20,15,30]`; sorted → `[5,10,15,20,30]`; skip 1 → `[10,15,20,30]`; limit 3 → `[10,15,20]`.

**`peek` clarified from our discussion:**

```java
List<Integer> out = Stream.of(5,10,15,20)
    .filter(n -> n > 10)
    .map(n -> n * 3)
    .peek(n -> System.out.println("Peek: " + n))
    .collect(Collectors.toList());
// Peek: 45; Peek: 60; out = [45, 60]
```

`peek` sees 45 and 60 because it occurs *after* `map`. Moving `peek` before `map` would show 15 and 20. It does not replace the element. Do not rely on `peek` side effects for business logic: some optimizations may skip them.

**Stateful operations:** `sorted` generally needs to buffer input before producing sorted output; this is different from stateless `map`/`filter` and affects short-circuiting and parallel performance.

## Day 6 — Matching and Finding

`anyMatch`, `allMatch`, and `noneMatch` accept predicates and return booleans. They are terminal and can short-circuit.

```java
List<Integer> nums = Arrays.asList(10,20,30,40);
System.out.println(nums.stream().anyMatch(n -> n > 35)); // true
System.out.println(nums.stream().allMatch(n -> n >= 10)); // true
System.out.println(nums.stream().noneMatch(n -> n < 0)); // true
System.out.println(nums.stream().filter(n -> n > 25).findFirst()); // Optional[30]
```

`findFirst()` respects defined encounter order; `findAny()` returns any matching element, particularly useful when order does not matter in parallel. Never rely on `findAny` choosing the first element. Both return `Optional<T>` because no match may exist.

**Empty stream logic:** `anyMatch` → false; `allMatch` → true; `noneMatch` → true (vacuous truth). `findFirst` → `Optional.empty()`.

## Day 7 — `reduce()` versus `collect()`

Reduction combines values with an identity and accumulator:

```java
List<Integer> nums = Arrays.asList(2,3,4);
int product = nums.stream().reduce(1, (a,b) -> a*b); // 24
int sum = nums.stream().reduce(0, Integer::sum);     // 9
```

**Trace for product:** start 1 → `1*2=2` → `2*3=6` → `6*4=24`. Identity 1 is neutral for multiplication; using 0 would force result 0. In parallel, the accumulator/combiner must be associative and identity compatible; mutable shared accumulators are dangerous.

`collect()` uses a collector or supplier/accumulator/combiner to accumulate results. It can produce lists, maps, strings, statistics **or scalar values**:

```java
int total = nums.stream().collect(Collectors.summingInt(Integer::intValue)); // 9
double avg = nums.stream().collect(Collectors.averagingInt(Integer::intValue)); // 3.0
List<Integer> squares = nums.stream().map(n -> n*n).collect(Collectors.toList());
```

`reduce` is often clearest for immutable value combination; `collect` for grouping, mutable containers, joining and rich aggregation. Neither is universally faster.

---

# Week 2: Collectors, Optional, and Date/Time

## Day 8 — `groupingBy`, `partitioningBy`, `joining`, Downstream Collectors

`groupingBy(classifier)` creates groups; by default values are lists. `groupingBy(classifier, downstream)` changes the aggregation per group.

```java
List<String> words = Arrays.asList("Java","Spring","Java","Angular","Spring");
Map<String,List<String>> groups = words.stream()
    .collect(Collectors.groupingBy(w -> w));
Map<String,Long> counts = words.stream()
    .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
// groups: Java->[Java,Java], Spring->[Spring,Spring], Angular->[Angular]
// counts: Java->2, Spring->2, Angular->1 (map iteration order unspecified)
```

This resolves the earlier confusion: removing `counting()` does **not** make key and value both the word; it makes each value a **list of group members**.

`partitioningBy(predicate)` always produces true/false partitions:

```java
Map<Boolean,List<Integer>> parts = Stream.of(5,10,15,20,25)
    .collect(Collectors.partitioningBy(n -> n%2 == 0));
// true=[10,20], false=[5,15,25]
```

`joining(delimiter[,prefix,suffix])` combines strings:

```java
String names = Stream.of("Rugved","Amit","Sravya")
    .collect(Collectors.joining(", ", "[", "]"));
// [Rugved, Amit, Sravya]
```

For objects, first `.map(Employee::getName)` then join. Neither basic grouping nor `toMap` promises map iteration order; request `TreeMap`/`LinkedHashMap` via an appropriate overload when required.

## Day 9 — `toMap()` and Duplicate-Key Merges

`toMap(keyMapper,valueMapper)` fails with `IllegalStateException` if two elements produce the same key.

```java
List<String> names = Arrays.asList("Rugved","Rohan","Amit");
Map<Character,String> merged = names.stream().collect(Collectors.toMap(
    s -> s.charAt(0),
    s -> s,
    (existing,incoming) -> existing + "|" + incoming
));
// R -> Rugved|Rohan; A -> Amit
```

**Flow:** `Rugved` inserts `R`; `Rohan` collides at `R`, invoking merge; `Amit` inserts `A`. Strategies include keep old `(a,b)->a`, keep new `(a,b)->b`, combine `(a,b)->a+b`, or fail deliberately. Pick based on business meaning.

`Map.merge` is for an existing map:

```java
Map<String,Integer> stock = new HashMap<>();
stock.put("Laptop",10);
stock.merge("Laptop",5,Integer::sum); // Laptop=15
```

`toMap` creates a map from a Stream; `Map.merge` updates a map entry. Beware null values and non-associative merge logic in parallel collection.

## Day 10 — `flatMap()`

Use `flatMap` when each outer element contains zero, one, or many inner elements and you want a single Stream of those inner elements.

```java
List<List<Integer>> nested = Arrays.asList(
    Arrays.asList(1,2), Arrays.asList(3,4));
// nested.stream()                    : Stream<List<Integer>>
// nested.stream().map(List::stream)  : Stream<Stream<Integer>>
// nested.stream().flatMap(List::stream): Stream<Integer>
List<Integer> flat = nested.stream().flatMap(List::stream)
    .collect(Collectors.toList()); // [1,2,3,4]
```

**Trace:** outer list `[1,2]` becomes an inner Stream of 1,2; `[3,4]` becomes a Stream of 3,4; `flatMap` exposes their elements as one sequence. It does not itself create a list: `collect` does.

**Practical use:** `orders.stream().flatMap(order -> order.getLines().stream())` yields all order lines from all orders. Use `map` for one-to-one transformation and `flatMap` for one-to-many flattening.

## Day 11 — `Optional<T>`

`Optional` represents a result that may be absent, especially as a return type from a find method. It does not eliminate all `null` bugs and is generally not the default choice for every field or parameter.

```java
Optional<String> present = Optional.of("Rugved");
Optional<String> maybe = Optional.ofNullable(null); // empty
Optional<String> absent = Optional.empty();
System.out.println(present.map(String::length)); // Optional[6]
System.out.println(absent.map(String::toUpperCase).orElse("UNKNOWN")); // UNKNOWN
```

`of(null)` throws; `ofNullable(null)` returns empty. Avoid naked `.get()`; prefer `ifPresent`, `orElse`, `orElseGet`, `orElseThrow`.

**Eager vs lazy fallback, a key earlier doubt:**

```java
static String defaultName() {
    System.out.println("Generating default");
    return "Unknown";
}
Optional<String> name = Optional.of("Rugved");
String a = name.orElse(defaultName()); // prints Generating default even though present
String b = name.orElseGet(() -> defaultName()); // does NOT invoke supplier
```

Java evaluates `orElse` arguments before the method call. `orElseGet` accepts a Supplier, invoked only if empty. For a cheap constant fallback, `orElse("Unknown")` is fine.

`Optional.map(f)` wraps a non-null mapping result; if `f` returns `Optional<U>`, map gives `Optional<Optional<U>>`. `flatMap(f)` requires an Optional-returning function and avoids the nesting.

```java
class User {
    final String email;
    User(String email) { this.email = email; }
    Optional<String> email() { return Optional.ofNullable(email); }
}
Optional<User> user = Optional.of(new User("a@example.com"));
Optional<String> email = user.flatMap(User::email);
```

`orElseThrow(() -> new IllegalArgumentException("User not found"))` is appropriate when absence violates a requirement.

## Day 12 — `LocalDate`, `LocalTime`, `LocalDateTime`, `Period`, `Duration`

Java 8 `java.time` replaces many awkward patterns from mutable legacy `Date`/`Calendar` APIs. Most core classes are immutable.

| Type | Represents | Does not contain |
|---|---|---|
| `LocalDate` | Calendar date | Time or zone |
| `LocalTime` | Clock time | Date or zone |
| `LocalDateTime` | Local date + clock time | Zone/offset |
| `Period` | Years/months/days | Precise seconds |
| `Duration` | Seconds/nanos | Calendar months |

```java
LocalDate date = LocalDate.of(2026,10,22);
date.plusDays(10); // ignored result: date remains 2026-10-22
LocalDate updated = date.plusDays(10); // 2026-11-01
LocalDateTime meeting = LocalDateTime.of(2026,10,22,10,30);
System.out.println(meeting.plusHours(2)); // 2026-10-22T12:30
System.out.println(Period.between(LocalDate.of(2026,1,1),
    LocalDate.of(2026,3,1))); // P2M
System.out.println(Duration.between(LocalTime.of(10,0),
    LocalTime.of(12,30))); // PT2H30M
```

`isBefore`, `isAfter`, `isEqual` compare dates. `ChronoUnit.DAYS.between(start,end)` gives elapsed day boundaries: Oct 1 to Oct 10 = 9, not 10. Inclusive business counting may require adding one explicitly.

## Day 13 — `Instant`, Zones, Formatting, Parsing

An `Instant` identifies a specific point on the UTC timeline. A `LocalDateTime` alone does not identify a global moment. A `ZonedDateTime` pairs date/time with zone rules.

```java
Instant instant = Instant.parse("2026-10-22T10:00:00Z");
ZonedDateTime india = instant.atZone(ZoneId.of("Asia/Kolkata"));
ZonedDateTime utc = instant.atZone(ZoneId.of("UTC"));
System.out.println(india); // 2026-10-22T15:30+05:30[Asia/Kolkata]
System.out.println(utc);   // 2026-10-22T10:00Z[UTC]
System.out.println(india.toInstant().equals(utc.toInstant())); // true
```

**Earlier confusion resolved:** India and UTC *do* represent the same instant here; only the local clock representations differ. For audit/event timestamps prefer `Instant`; for a local appointment time use `LocalDateTime` together with an intended `ZoneId` when mapping it to a real instant.

```java
DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/uuuu");
LocalDate date = LocalDate.of(2026,10,22);
String text = date.format(fmt); // 22/10/2026
LocalDate parsed = LocalDate.parse(text, fmt); // 2026-10-22
```

`MM` = month; `mm` = minute; `HH` = 24-hour clock; `dd` = day; `uuuu` = proleptic year. Use `DateTimeParseException` handling for untrusted input. Time zones may observe daylight-saving rules; do not assume every zone has a constant offset.

## Day 14 — Refactor Project Dates to `LocalDate`

**Problem:** A library due date stored as `String` encourages fragile parsing and string comparisons. Store a `LocalDate` and format only at input/output boundaries.

```java
class LibraryBook {
    final String title;
    final LocalDate dueDate;
    final boolean returned;
    LibraryBook(String title, LocalDate dueDate, boolean returned) {
        this.title=title; this.dueDate=dueDate; this.returned=returned;
    }
    boolean isOverdue(LocalDate today) {
        return !returned && dueDate.isBefore(today);
    }
    long overdueDays(LocalDate today) {
        return isOverdue(today) ? ChronoUnit.DAYS.between(dueDate,today) : 0;
    }
}
LibraryBook book = new LibraryBook("Java Fundamentals", LocalDate.of(2026,10,15), false);
System.out.println(book.isOverdue(LocalDate.of(2026,10,22))); // true
System.out.println(book.overdueDays(LocalDate.of(2026,10,22))); // 7
```

**Execution:** Check `!returned`; check due date before today; only if both true calculate elapsed days. A returned book is not considered currently overdue by this model. Use one parsing method at input and one formatter for display. Tests should pass a fixed `today` (or inject a `Clock`) rather than depend on the real clock.

---

# Week 3: Parallelism, Primitive Streams, Project Integration

## Day 15 — Parallel Streams

A sequential Stream normally processes on the calling thread. `parallelStream()` or `.parallel()` permits work to be split and executed by multiple threads, commonly via the ForkJoinPool common pool. **Parallel does not mean faster by default.**

```java
List<Integer> nums = Arrays.asList(10,20,30,40,50);
nums.parallelStream().forEach(n ->
    System.out.println(n + " on " + Thread.currentThread().getName()));
// Order and thread names vary.
nums.parallelStream().forEachOrdered(System.out::println);
// 10,20,30,40,50 in encounter order for this ordered source
int total = nums.parallelStream().reduce(0,Integer::sum); // 150
```

**Fork:** Divide work into tasks. **Join:** Combine partial results. One task may process many elements; one thread may execute many tasks; there is not one thread/task per element. The calling thread *may* participate, but do not depend on a particular participation pattern.

**When it helps:** large, splittable, independent, CPU-intensive work with spare cores. **When it hurts:** tiny inputs, blocking I/O, contention, expensive merging, order-sensitive operations. `forEachOrdered` preserves order but may constrain parallel speed.

**Benchmark carefully:** `System.nanoTime()` provides rough observations, not rigorous evidence; warm up the JVM and repeat runs, or use JMH for proper microbenchmarks. Compare correctness as well as time.

## Day 16 — Parallel Stream Pitfalls

**Unsafe shared mutation:**

```java
List<Integer> unsafe = new ArrayList<>();
IntStream.rangeClosed(1,1000).parallel().forEach(unsafe::add); // race!
```

`ArrayList.add` is not synchronized; concurrent updates can lose elements, corrupt state, or throw. It may appear correct occasionally because timing varies.

**Safe collection:**

```java
List<Integer> safe = IntStream.rangeClosed(1,1000).parallel()
    .boxed().collect(Collectors.toList());
System.out.println(safe.size()); // 1000
```

**Critical terminology correction:** `Collectors.toList()` is safe to use as a collector in a parallel pipeline, but it is **not guaranteed to be a concurrent collector**, and its returned List is **not guaranteed thread-safe**. The Stream framework manages intermediate accumulation/combination according to the collector contract.

**Unsafe counter:**

```java
int[] counter = {0};
IntStream.range(0,1000).parallel().forEach(n -> counter[0]++); // race
```

`++` is read-modify-write, not atomic. Prefer `count()` for counting and `sum()`/`reduce()` for aggregation. `AtomicInteger` could make increments atomic, but often adds unnecessary shared contention. For blocking network calls prefer controlled concurrency (e.g. a dedicated `ExecutorService`) rather than blindly using the common pool.

**Parallel reduction:** associativity matters. Integer addition with identity 0 can safely combine partial sums; a non-associative accumulator such as subtraction is not suitable for arbitrary regrouping.

## Day 17 — Primitive Streams

This day was revisited because it initially felt confusing. The foundation was successfully clarified:

- `Stream<Integer>` contains boxed `Integer` values.
- `IntStream` processes primitive `int` values, with direct `sum`, `average`, `min`, `max`.
- `mapToInt` converts an object Stream to primitive integers.
- `boxed` converts primitive integers to wrapper objects.
- `mapToObj` transforms primitive values into arbitrary object values.

```java
List<Integer> nums = Arrays.asList(10,20,30);
int a = nums.stream().reduce(0,Integer::sum); // 60
int b = IntStream.of(10,20,30).sum();         // 60
int c = nums.stream().mapToInt(Integer::intValue).sum(); // 60
List<Integer> boxed = IntStream.of(10,20,30).boxed()
    .collect(Collectors.toList()); // [10,20,30]
List<String> labels = IntStream.rangeClosed(1,3)
    .mapToObj(n -> "Value-"+n).collect(Collectors.toList());
// [Value-1, Value-2, Value-3]
```

**Type trace:** `Stream<Integer>` → `mapToInt` → `IntStream` → `sum()` → `int`. Conversely `IntStream` → `boxed()` → `Stream<Integer>` → `collect` → `List<Integer>`.

**Range:** `range(1,5)` = 1..4; `rangeClosed(1,5)` = 1..5.

**Overflow:** `IntStream.rangeClosed(1,1_000_000).sum()` overflows 32-bit `int` (true sum 500000500000). Use `.asLongStream().sum()` or `LongStream.rangeClosed(1,1_000_000).sum()` to get `long` arithmetic.

**Other primitives:** `LongStream` processes `long`; `DoubleStream` processes `double`. `average()` on `IntStream` yields `OptionalDouble`; `min/max()` yield `OptionalInt`; these represent absence for empty streams. `DoubleStream` uses floating point; monetary calculations often need `BigDecimal` instead.

## Day 18 — Upgrade Inventory Search and Sorting

**Use case:** Your warehouse inventory project already stores products by SKU and category. Streams can simplify read-only search and sorting, while the original map/index structures can remain for fast exact SKU lookups.

```java
class Product {
    final String sku, name, category;
    final int quantity;
    final double price;
    Product(String sku,String name,String category,int quantity,double price) {
        this.sku=sku; this.name=name; this.category=category;
        this.quantity=quantity; this.price=price;
    }
    String getCategory(){return category;}
    int getQuantity(){return quantity;}
    double getPrice(){return price;}
}
List<Product> products = Arrays.asList(
    new Product("P101","Laptop","Electronics",10,50000),
    new Product("P102","Mouse","Accessories",3,800),
    new Product("P103","Monitor","Electronics",5,12000));
List<Product> lowStock = products.stream()
    .filter(p -> p.getQuantity() < 5)
    .sorted(Comparator.comparingDouble(Product::getPrice))
    .collect(Collectors.toList()); // Mouse
```

**Execution:** `filter` selects quantity below 5; `sorted` orders qualifying products by price; `collect` builds a new list. Original list is unchanged by these operations. For case-insensitive search, normalize consistently, e.g. `p.name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))`.

**Design tradeoff:** A `HashMap<String,Product>` is usually better for exact SKU lookup; Streams are good for ad hoc filter/sort queries. Do not replace efficient indexes just to use Streams.

## Day 19 — Grouping Reports

```java
Map<String,Long> productCounts = products.stream()
    .collect(Collectors.groupingBy(Product::getCategory,Collectors.counting()));
Map<String,Integer> stockTotals = products.stream()
    .collect(Collectors.groupingBy(Product::getCategory,
        Collectors.summingInt(Product::getQuantity)));
```

**Difference:** `counting()` counts product records; `summingInt()` totals units. If Electronics has 3 products with quantities 10,20,30, the count is 3 and quantity total is 60. For expensive financial reports, consider precision (`BigDecimal`), large totals (`summingLong`), and whether aggregation belongs in the database rather than in-memory.

**Verification:** For seed data, manually compute category counts/totals and compare against the collector output. This project integration was discussed but not yet confirmed as implemented in the original warehouse application.

## Day 20 — `Optional.stream()` Integration

**Java 9+ feature**, not part of Java 8 itself; supported by your Java 25 environment.

```java
List<Optional<Integer>> values = Arrays.asList(
    Optional.of(10),Optional.empty(),Optional.of(20),Optional.empty(),Optional.of(30));
List<Integer> present = values.stream()
    .flatMap(Optional::stream)
    .collect(Collectors.toList());
System.out.println(present); // [10,20,30]
```

**Execution:** Each present Optional contributes a one-element Stream; each empty Optional contributes an empty Stream; `flatMap` merges them. This replaces verbose `filter(Optional::isPresent).map(Optional::get)` in Java 9+.

For Java 8, one alternative is `flatMap(o -> o.map(Stream::of).orElseGet(Stream::empty))`. Prefer returning Optional from find operations, not wrapping everything in Optional by default.

## Day 21 — Mastery Gate and Style Guide

### Streams vs loops: practical rules

**Prefer Streams** for declarative, independent filtering, transformation, grouping, and aggregation:

```java
List<String> available = products.stream()
    .filter(p -> p.getQuantity() > 0)
    .sorted(Comparator.comparing(p -> p.name))
    .map(p -> p.name)
    .collect(Collectors.toList());
```

**Prefer loops** when state changes are central, element indexes matter, or a complex algorithm is clearer imperatively. A short loop is not a failure to use modern Java.

**Personal rules to keep:**
1. Do not enable parallel streams by default; measure first.
2. Avoid shared mutable side effects in `map`, `filter`, `peek`, and parallel `forEach`.
3. Use `Optional` to make potentially missing return values explicit; do not abuse `get()`.
4. Use `java.time` types appropriate to date-only, local-time, and global-instant requirements.
5. Keep pipelines readable; extract named methods when they become too long.

### Honest mastery checklist

- [x] Lambda syntax, SAM interface, method reference examples studied
- [x] Core Stream filter/map/flatMap/sorted concepts studied
- [x] Terminal match/find/reduce/collect studied
- [x] groupingBy/toMap/joining practiced in combined example
- [x] Optional and java.time practiced in combined example
- [x] Lazy evaluation and `peek` clarification understood
- [x] Parallel safety concepts assessed
- [x] Primitive Stream foundation assessed
- [ ] Day 3 standalone conceptual assessment completed
- [ ] Day 17 full runnable practice/output verified
- [ ] Existing inventory/library project actually refactored and regression-tested
- [ ] Final independent mastery gate completed

**Conclusion:** Core syllabus covered, but not every practice/project criterion completed. It is reasonable to proceed to the next module and revisit the unchecked tasks when applying these APIs.

---

# Cross-Topic Quick Reference

| Need | Prefer | Why |
|---|---|---|
| Check a condition | `Predicate<T>` / `filter` | Boolean selection |
| Transform an element | `Function<T,R>` / `map` | One input → one output |
| Flatten nested elements | `flatMap` | One input → stream of outputs |
| Perform terminal action | `forEach` | Side effect at end |
| Debug an intermediate stage | `peek` cautiously | Observation, not guaranteed side effects |
| Count/find/check | `count`, `findFirst`, `anyMatch` | Purpose-specific terminals |
| Sum immutable values | `reduce`, `IntStream.sum` | Value reduction |
| Group/count/summarize | `collect(groupingBy(...))` | Reporting |
| Create map with collisions | `toMap(..., mergeFn)` | Explicit collision policy |
| May be absent | `Optional<T>` | Safe return contract |
| Date only | `LocalDate` | Calendar semantics |
| Absolute event timestamp | `Instant` | Unique moment |
| Zoned display | `ZonedDateTime` | Time-zone rules |
| Heavy independent CPU work | Measured parallel Stream | Potential multi-core speedup |
| Numerical primitives | `IntStream`/`LongStream`/`DoubleStream` | Less boxing, numeric terminals |

# Frequent Mistakes and Corrections

1. **“A lambda runs when assigned.”** No. It runs when the SAM method is invoked.
2. **“A method reference calls the method immediately.”** No. It provides a compatible behavior reference.
3. **“`filter` and `map` process whole lists in separate passes.”** Not generally; sequential stateless pipelines can be element-by-element.
4. **“`peek` always runs once per element.”** Not guaranteed; optimizations/short-circuiting can skip actions.
5. **“A Stream can be reused.”** No; create a fresh Stream after a terminal operation.
6. **“`findAny` means first.”** No ordering promise.
7. **“`collect` always returns a mutable collection.”** No; collectors can produce strings, counts, averages, and other results.
8. **“Removing `counting` from `groupingBy` gives word-to-word.”** No; default gives word-to-list-of-words.
9. **“`map(List::stream)` flattens.”** No; it creates `Stream<Stream<T>>`; `flatMap` flattens.
10. **“`orElse` computes fallback only when empty.”** No; argument evaluation is eager; use `orElseGet` for lazy fallback.
11. **“India and UTC zoned values created from one Instant are different moments.”** No; same instant, different local display.
12. **“`LocalDate.plusDays` mutates the date.”** No; assign the returned new value.
13. **“Parallel always faster.”** No; overhead, splitting, blocking, and contention matter.
14. **“`Collectors.toList` is a thread-safe list.”** Not guaranteed; the parallel collection *process* is safe, not necessarily the returned list.
15. **“One task/thread per parallel element.”** No; tasks can process chunks and threads can execute many tasks.
16. **“`IntStream.sum` cannot overflow.”** It can; widen to `long` when necessary.

# Revision Exercises (with answers)

1. `Stream.of("a","bb","ccc").filter(s->s.length()>1).map(String::length).collect(toList())` → `[2,3]`.
2. `Stream.of(1,2,2,3).distinct().skip(1).count()` → `2`.
3. `Stream.of(2,3,4).reduce(1,(a,b)->a*b)` → `24`.
4. `Stream.of(1,2,3).anyMatch(n->n>2)` → `true`.
5. `Optional.<String>empty().map(String::length).orElse(-1)` → `-1`.
6. `LocalDate.of(2026,10,22).plusDays(10)` → `2026-11-01` (original unchanged).
7. `IntStream.range(1,5).sum()` → `10`; `rangeClosed(1,5).sum()` → `15`.
8. `Stream.of("Rugved","Rohan").collect(toMap(s->s.charAt(0),s->s))` → duplicate-key `IllegalStateException`.
9. `Stream.of(Optional.of(1),Optional.empty(),Optional.of(2)).flatMap(Optional::stream).count()` → `2` (Java 9+).
10. `List.of(10,20,30).parallelStream().reduce(0,Integer::sum)` → `60` (Java 9+ `List.of`).

# Mini-Project Follow-up: Inventory Analytics CLI

When you have time, extend the existing warehouse inventory application rather than starting from scratch:

1. Keep a `Map<String,Product>` for exact SKU lookup.
2. Add `searchByName(query)` using `filter` with case normalization.
3. Add `lowStock(threshold)` using `filter` and `sorted` by quantity.
4. Add `stockByCategory()` using `groupingBy` + `summingInt`.
5. Add `productCountByCategory()` using `groupingBy` + `counting`.
6. Return `Optional<Product>` from `findBySku` when appropriate.
7. If modeling expiry or due dates, store `LocalDate`, not date strings.
8. Test duplicate names, zero stock, empty inventory, missing SKU, and date boundaries.
9. Keep operations sequential unless a benchmark demonstrates that parallel processing is worthwhile.

**Acceptance tests:** Exact SKU search returns correct product; missing SKU returns empty; name search is case-insensitive; low-stock result contains only quantities below threshold; category counts and sums match hand-calculated seed data; original inventory is not accidentally mutated by reporting pipelines.

# Official Reference Index

- [Oracle: Lambda Expressions](https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html)
- [Oracle: Method References](https://docs.oracle.com/javase/tutorial/java/javaOO/methodreferences.html)
- [Java 17 Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html)
- [Java 17 Collectors API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collectors.html)
- [Java 17 Optional API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Optional.html)
- [Java 17 Function Package](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/function/package-summary.html)
- [Oracle Date/Time Tutorial](https://docs.oracle.com/javase/tutorial/datetime/index.html)
- [Java 17 LocalDate API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalDate.html)
- [Java 17 DateTimeFormatter API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/format/DateTimeFormatter.html)
- [Oracle Parallelism Tutorial](https://docs.oracle.com/javase/tutorial/collections/streams/parallelism.html)

**Version notes:** Core lambdas, Streams, Optional, and java.time date types are Java 8. `Optional.stream()` and `List.of()` are Java 9; `String.isBlank()` is Java 11; `Stream.toList()` is Java 16. Use `collect(Collectors.toList())` when targeting Java 8.

---

**End of Module 06 revision notes.** Keep this document as a conceptual reference; verify the unchecked practice items when time permits.
