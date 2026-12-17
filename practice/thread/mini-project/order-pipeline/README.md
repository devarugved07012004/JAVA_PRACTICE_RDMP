# Order Processing Pipeline: Complete Project README

> **Phase:** Core Java, Multithreading & Concurrency  
> **Project:** Mini-Project B, Order Processing Pipeline  
> **Status:** Required producer-consumer implementation demonstrated successfully; optional CompletableFuture alternative intentionally skipped.  
> **Target Java:** JDK 17+ (uses `String.isBlank()`)  
> **Code location:** `projects/phase-01/05-multithreading/order-pipeline/` or your existing `practice/thread/mini-project/order-pipeline/`.

## 1. What problem does this solve?

An e-commerce system receives orders faster than a single worker can validate, charge, and notify customers. Instead of processing each order in the request-handling path, the producer enqueues it and three consumers process orders concurrently. A **bounded** queue makes the producer wait when the consumers fall behind. Atomic counters record outcomes; the orchestrator handles task completion and shutdown.

**This is an in-memory educational simulation**, not a production payment system. `Thread.sleep()` stands in for external calls; no money moves, no database persists state, and no notifications are sent.

### Business rules and status lifecycle

- Valid order: `amount > 0` and `customerId != null && !customerId.isBlank()`.
- Success: `NEW → VALIDATED → CHARGED → NOTIFIED`.
- Invalid or failed stage: `NEW/VALIDATED/CHARGED → FAILED`.
- `NOTIFIED` and `FAILED` are terminal outcomes in this demo.
- `-1` is a **reserved order ID** used as a poison pill; real business orders must never use it.
- Metrics: **validated** counts orders passing validation; **processed** counts `NOTIFIED`; **failed** counts `FAILED`. A validated order may later fail.
- Final invariant, **after normal completion**: `processed + failed == total orders`.

### Why each concurrency tool was chosen

| Tool | Why here | Alternative/trade-off |
|---|---|---|
| `Runnable` | Producer and consumer are executable tasks without direct return values | `Callable` if each task must return a result |
| `LinkedBlockingQueue<Order>(2)` | Thread-safe FIFO handoff and visible backpressure | Unbounded queue risks growing backlog; `ArrayBlockingQueue` also works |
| `ExecutorService.newFixedThreadPool(4)` | Three long-running consumers plus one producer can all run | Pool of 3 could starve producer if all consumers block on `take()` |
| `Future.get()` | Wait for producer and surface uncaught worker failures | `CompletableFuture` can compose stages but adds complexity |
| `AtomicInteger` | Atomic independent counters without explicit locks | Plain `int++` can lose updates; `synchronized` also works |
| `synchronized` status getters/setters | Basic visibility for each status access | Does **not** validate legal transitions or make status+metrics atomic together |
| Poison pills | Normal workers finish existing queued orders and exit | Interruption for abnormal cancellation |
| `offer(..., 5, SECONDS)` | Bounded wait for stop signals instead of an indefinite `put()` | Timeout may force abnormal cleanup |
| `shutdown()` + `awaitTermination()` | Orderly finish with bounded wait | `shutdownNow()` only attempts cancellation |

## 2. Architecture and file layout

```text
order-pipeline/
├── README.md
└── src/
    └── com/learn/orders/
        ├── app/Main.java
        ├── model/Order.java
        ├── model/OrderStatus.java
        └── pipeline/
            ├── OrderProducer.java
            ├── OrderWorker.java
            ├── PipelineMetrics.java
            └── OrderPipeline.java
```

**Execution chain:** `Main.main()` → `new OrderPipeline(orders)` → `pipeline.start()` → executor submits 3 `OrderWorker`s and 1 `OrderProducer` → producer `queue.put(order)` → workers `queue.take()` → `processOrder()` → status and atomic metrics → producer Future finishes → orchestrator inserts 3 poison pills → workers exit → executor terminates → final report.

**Ownership:** Main owns seed list and pipeline reference. `OrderPipeline` creates **one** queue and **one** metrics object; producer and all workers receive references to these same objects, not copies. Each worker holds one order while processing it. Each successful `take()` removes a single queue entry for one consumer.

### Important ordering facts

- A worker may log “validating Order 101” **before** the producer logs “added Order 101” because `put()` happens before the producer's print, and scheduling can switch immediately after `put()`.
- `queue.size()` is a momentary snapshot, not a transactionally consistent global count.
- Queue capacity **2** means two waiting entries, not two total orders in the app. Three orders may be in workers, two waiting, and a sixth held by the producer while blocked. Main also holds references to all 20 seeded orders.
- The poison pills are enqueued **after** the producer completes. FIFO ensures earlier queue entries are removed before stop markers; workers finish their current orders before taking a marker.

## 3. Build and run (Windows PowerShell)

From the `order-pipeline` root (the directory containing `src`):

```powershell
java -version
javac -version
javac -d out src/com/learn/orders/model/*.java src/com/learn/orders/pipeline/*.java src/com/learn/orders/app/*.java
java -cp out com.learn.orders.app.Main
```

**Explanation:**
- `java -version`: verify JRE/JDK runtime; `javac -version`: verify compiler.
- `javac`: compiles `.java` source files; the three wildcard paths include all model, pipeline, and app files.
- `-d out`: writes `.class` files into `out`, preserving package folders.
- `java -cp out`: tells Java where to find compiled classes.
- `com.learn.orders.app.Main`: fully qualified class name matching `package com.learn.orders.app`.

If your shell does not expand the wildcard arguments, use explicit paths or compile using a build tool. **Do not** run `java Main` from the project root: `Main` is in a package.

### Rebuild cleanly (optional)

```powershell
Remove-Item -Recurse -Force out -ErrorAction SilentlyContinue
javac -d out src/com/learn/orders/model/*.java src/com/learn/orders/pipeline/*.java src/com/learn/orders/app/*.java
java -cp out com.learn.orders.app.Main
```

## 4. Complete source walkthrough: every file, every line

The following code is a **faithful reconstruction of the final code shared during our lessons**, since the source directory was not uploaded here. It matches the successful Step 8 run and preserves the simulated payment failure for Order 110. If your local source differs, treat your local files as authoritative and compare them to these listings. Every source line is numbered below and explained immediately afterward. Blank lines and closing braces are included for completeness.

### 4.1 `src/com/learn/orders/model/OrderStatus.java`

**Role:** Allowed lifecycle states.

```java
  1 | package com.learn.orders.model;
  2 | 
  3 | public enum OrderStatus {
  4 |     NEW,
  5 |     VALIDATED,
  6 |     CHARGED,
  7 |     NOTIFIED,
  8 |     FAILED
  9 | }
```

> Line numbers are for reading only. Remove the `NN |` prefix when copying code.

**Line-by-line explanation**

- **L001:** `package com.learn.orders.model;`: Declares this file’s package, matching its directory path.
- **L002:** `(blank)`: Blank line separates logical sections for readability.
- **L003:** `public enum OrderStatus {`: Defines a restricted set of legal order states, avoiding fragile string literals.
- **L004:** `NEW,`: Initial state assigned in the Order constructor.
- **L005:** `VALIDATED,`: The order passed the input validation rule.
- **L006:** `CHARGED,`: The simulated payment stage completed.
- **L007:** `NOTIFIED,`: The simulated notification stage completed; this is a successful terminal outcome.
- **L008:** `FAILED`: A validation or processing stage failed; this is a failure terminal outcome.
- **L009:** `}`: Closes the current block or declaration.

### 4.2 `src/com/learn/orders/model/Order.java`

**Role:** Order identity, input validation, synchronized status and display.

```java
  1 | package com.learn.orders.model;
  2 | 
  3 | public class Order {
  4 |     private final int orderId;
  5 |     private final String customerId;
  6 |     private final int amount;
  7 |     private OrderStatus status;
  8 | 
  9 |     public Order(int orderId, String customerId, int amount) {
 10 |         this.orderId = orderId;
 11 |         this.customerId = customerId;
 12 |         this.amount = amount;
 13 |         this.status = OrderStatus.NEW;
 14 |     }
 15 | 
 16 |     public int getOrderId() { return orderId; }
 17 |     public String getCustomerId() { return customerId; }
 18 |     public int getAmount() { return amount; }
 19 |     public synchronized OrderStatus getStatus() { return status; }
 20 | 
 21 |     public synchronized void setStatus(OrderStatus status) {
 22 |         if (status == null) {
 23 |             throw new IllegalArgumentException("Order status cannot be null");
 24 |         }
 25 |         this.status = status;
 26 |     }
 27 | 
 28 |     public boolean isValid() {
 29 |         return amount > 0 && customerId != null && !customerId.isBlank();
 30 |     }
 31 | 
 32 |     @Override
 33 |     public String toString() {
 34 |         return "Order{" +
 35 |                 "orderId=" + orderId +
 36 |                 ", customerId='" + customerId + '\'' +
 37 |                 ", amount=" + amount +
 38 |                 ", status=" + getStatus() +
 39 |                 '}';
 40 |     }
 41 | }
```

> Line numbers are for reading only. Remove the `NN |` prefix when copying code.

**Line-by-line explanation**

- **L001:** `package com.learn.orders.model;`: Declares this file’s package, matching its directory path.
- **L002:** `(blank)`: Blank line separates logical sections for readability.
- **L003:** `public class Order {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L004:** `private final int orderId;`: Immutable identity; the producer and worker use it for logs and the -1 stop marker.
- **L005:** `private final String customerId;`: Immutable customer identifier; validation checks for null/blank.
- **L006:** `private final int amount;`: Immutable whole-rupee simulation amount; real payments need a proper money representation.
- **L007:** `private OrderStatus status;`: Mutable lifecycle state, unlike identity and input fields.
- **L008:** `(blank)`: Blank line separates logical sections for readability.
- **L009:** `public Order(int orderId, String customerId, int amount) {`: Constructs a new order with supplied ID, customer, and amount.
- **L010:** `this.orderId = orderId;`: Assigns the constructor parameter to the object field.
- **L011:** `this.customerId = customerId;`: Assigns the constructor parameter to the object field.
- **L012:** `this.amount = amount;`: Assigns the constructor parameter to the object field.
- **L013:** `this.status = OrderStatus.NEW;`: Every normal new order starts unprocessed.
- **L014:** `}`: Closes the current block or declaration.
- **L015:** `(blank)`: Blank line separates logical sections for readability.
- **L016:** `public int getOrderId() { return orderId; }`: Executes the indicated Java statement as part of this method or declaration.
- **L017:** `public String getCustomerId() { return customerId; }`: Executes the indicated Java statement as part of this method or declaration.
- **L018:** `public int getAmount() { return amount; }`: Executes the indicated Java statement as part of this method or declaration.
- **L019:** `public synchronized OrderStatus getStatus() { return status; }`: Acquires this Order object’s monitor for a visible, coordinated status read.
- **L020:** `(blank)`: Blank line separates logical sections for readability.
- **L021:** `public synchronized void setStatus(OrderStatus status) {`: Acquires the same monitor for a status write; individual writes are synchronized, but transition rules are not enforced.
- **L022:** `if (status == null) {`: Rejects an invalid null state.
- **L023:** `throw new IllegalArgumentException("Order status cannot be null");`: Executes the indicated Java statement as part of this method or declaration.
- **L024:** `}`: Closes the current block or declaration.
- **L025:** `this.status = status;`: Applies the requested state transition.
- **L026:** `}`: Closes the current block or declaration.
- **L027:** `(blank)`: Blank line separates logical sections for readability.
- **L028:** `public boolean isValid() {`: Pure check: does not change status.
- **L029:** `return amount > 0 && customerId != null && !customerId.isBlank();`: Requires a positive amount and a non-null, non-blank customer ID.
- **L030:** `}`: Closes the current block or declaration.
- **L031:** `(blank)`: Blank line separates logical sections for readability.
- **L032:** `@Override`: Signals that the next method overrides a method inherited from Object.
- **L033:** `public String toString() {`: Provides readable output for final status reporting.
- **L034:** `return "Order{" +`: Starts the text representation; subsequent concatenations add fields.
- **L035:** `"orderId=" + orderId +`: Contributes to the human-readable console log or report.
- **L036:** `", customerId='" + customerId + '\'' +`: Contributes to the human-readable console log or report.
- **L037:** `", amount=" + amount +`: Contributes to the human-readable console log or report.
- **L038:** `", status=" + getStatus() +`: Uses the synchronized getter rather than reading status directly.
- **L039:** `'}';`: Executes the indicated Java statement as part of this method or declaration.
- **L040:** `}`: Closes the current block or declaration.
- **L041:** `}`: Closes the current block or declaration.

### 4.3 `src/com/learn/orders/pipeline/OrderProducer.java`

**Role:** Enqueue orders and measure backpressure.

```java
  1 | package com.learn.orders.pipeline;
  2 | 
  3 | import com.learn.orders.model.Order;
  4 | import java.util.List;
  5 | import java.util.concurrent.BlockingQueue;
  6 | import java.util.concurrent.TimeUnit;
  7 | 
  8 | public class OrderProducer implements Runnable {
  9 |     private final BlockingQueue<Order> queue;
 10 |     private final List<Order> orders;
 11 | 
 12 |     public OrderProducer(BlockingQueue<Order> queue, List<Order> orders) {
 13 |         this.queue = queue;
 14 |         this.orders = orders;
 15 |     }
 16 | 
 17 |     @Override
 18 |     public void run() {
 19 |         try {
 20 |             for (Order order : orders) {
 21 |                 long startTime = System.nanoTime();
 22 |                 System.out.println("Producer attempting Order " + order.getOrderId()
 23 |                         + " | Queue size: " + queue.size());
 24 |                 queue.put(order);
 25 |                 long endTime = System.nanoTime();
 26 |                 long waitingTime = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
 27 |                 System.out.println("Producer added Order " + order.getOrderId()
 28 |                         + " | Waited: " + waitingTime + " ms");
 29 |             }
 30 |             System.out.println("Producer finished adding orders.");
 31 |         } catch (InterruptedException e) {
 32 |             Thread.currentThread().interrupt();
 33 |             System.out.println("Producer interrupted.");
 34 |         }
 35 |     }
 36 | }
```

> Line numbers are for reading only. Remove the `NN |` prefix when copying code.

**Line-by-line explanation**

- **L001:** `package com.learn.orders.pipeline;`: Declares this file’s package, matching its directory path.
- **L002:** `(blank)`: Blank line separates logical sections for readability.
- **L003:** `import com.learn.orders.model.Order;`: Imports the named Java type used in this file.
- **L004:** `import java.util.List;`: Imports the named Java type used in this file.
- **L005:** `import java.util.concurrent.BlockingQueue;`: Imports the named Java type used in this file.
- **L006:** `import java.util.concurrent.TimeUnit;`: Imports the named Java type used in this file.
- **L007:** `(blank)`: Blank line separates logical sections for readability.
- **L008:** `public class OrderProducer implements Runnable {`: Lets ExecutorService execute this producer as a task.
- **L009:** `private final BlockingQueue<Order> queue;`: Holds a reference to the same queue used by consumers; no queue copy is created.
- **L010:** `private final List<Order> orders;`: Holds the input order list supplied by the orchestrator.
- **L011:** `(blank)`: Blank line separates logical sections for readability.
- **L012:** `public OrderProducer(BlockingQueue<Order> queue, List<Order> orders) {`: Constructor receives dependencies instead of creating another queue.
- **L013:** `this.queue = queue;`: Assigns the constructor parameter to the object field.
- **L014:** `this.orders = orders;`: Assigns the constructor parameter to the object field.
- **L015:** `}`: Closes the current block or declaration.
- **L016:** `(blank)`: Blank line separates logical sections for readability.
- **L017:** `@Override`: Implements Runnable.run().
- **L018:** `public void run() {`: Worker-pool thread executes this method after submit().
- **L019:** `try {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L020:** `for (Order order : orders) {`: Visits each seeded order exactly once in list order.
- **L021:** `long startTime = System.nanoTime();`: Starts elapsed-time measurement for queue insertion.
- **L022:** `System.out.println("Producer attempting Order " + order.getOrderId()`: Logs intent and a momentary queue-size snapshot; size can change immediately.
- **L023:** `+ " | Queue size: " + queue.size());`: Contributes to the human-readable console log or report.
- **L024:** `queue.put(order);`: Blocks when the bounded queue is full; transfers the order reference when space exists.
- **L025:** `long endTime = System.nanoTime();`: Captures elapsed time after put succeeds.
- **L026:** `long waitingTime = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);`: Converts nanoseconds to milliseconds; includes scheduling and logging-adjacent overhead, not only queue wait.
- **L027:** `System.out.println("Producer added Order " + order.getOrderId()`: Shows how long that insertion took, demonstrating backpressure.
- **L028:** `+ " | Waited: " + waitingTime + " ms");`: Contributes to the human-readable console log or report.
- **L029:** `}`: Closes the current block or declaration.
- **L030:** `System.out.println("Producer finished adding orders.");`: Signals normal end of the producer loop in logs.
- **L031:** `} catch (InterruptedException e) {`: Handles interruption from blocking put().
- **L032:** `Thread.currentThread().interrupt();`: Restores the interrupt flag and allows run() to finish.
- **L033:** `System.out.println("Producer interrupted.");`: Reports cancellation to console.
- **L034:** `}`: Closes the current block or declaration.
- **L035:** `}`: Closes the current block or declaration.
- **L036:** `}`: Closes the current block or declaration.

### 4.4 `src/com/learn/orders/pipeline/PipelineMetrics.java`

**Role:** Atomic outcome counts.

```java
  1 | package com.learn.orders.pipeline;
  2 | 
  3 | import java.util.concurrent.atomic.AtomicInteger;
  4 | 
  5 | public class PipelineMetrics {
  6 |     private final AtomicInteger validated = new AtomicInteger(0);
  7 |     private final AtomicInteger processed = new AtomicInteger(0);
  8 |     private final AtomicInteger failed = new AtomicInteger(0);
  9 | 
 10 |     public void incrementValidated() { validated.incrementAndGet(); }
 11 |     public void incrementProcessed() { processed.incrementAndGet(); }
 12 |     public void incrementFailed() { failed.incrementAndGet(); }
 13 | 
 14 |     public int getValidated() { return validated.get(); }
 15 |     public int getProcessed() { return processed.get(); }
 16 |     public int getFailed() { return failed.get(); }
 17 | 
 18 |     public void printMetrics(int totalOrders) {
 19 |         System.out.println();
 20 |         System.out.println("===== PIPELINE METRICS =====");
 21 |         System.out.println("Total Orders: " + totalOrders);
 22 |         System.out.println("Validated: " + getValidated());
 23 |         System.out.println("Processed: " + getProcessed());
 24 |         System.out.println("Failed: " + getFailed());
 25 |         System.out.println("============================");
 26 |     }
 27 | }
```

> Line numbers are for reading only. Remove the `NN |` prefix when copying code.

**Line-by-line explanation**

- **L001:** `package com.learn.orders.pipeline;`: Declares this file’s package, matching its directory path.
- **L002:** `(blank)`: Blank line separates logical sections for readability.
- **L003:** `import java.util.concurrent.atomic.AtomicInteger;`: Imports the named Java type used in this file.
- **L004:** `(blank)`: Blank line separates logical sections for readability.
- **L005:** `public class PipelineMetrics {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L006:** `private final AtomicInteger validated = new AtomicInteger(0);`: Thread-safe count of orders that passed validation.
- **L007:** `private final AtomicInteger processed = new AtomicInteger(0);`: Thread-safe count of orders reaching NOTIFIED.
- **L008:** `private final AtomicInteger failed = new AtomicInteger(0);`: Thread-safe count of orders reaching FAILED.
- **L009:** `(blank)`: Blank line separates logical sections for readability.
- **L010:** `public void incrementValidated() { validated.incrementAndGet(); }`: Wraps the atomic increment so callers do not access internal fields.
- **L011:** `public void incrementProcessed() { processed.incrementAndGet(); }`: Records successful terminal completion.
- **L012:** `public void incrementFailed() { failed.incrementAndGet(); }`: Records failure terminal completion.
- **L013:** `(blank)`: Blank line separates logical sections for readability.
- **L014:** `public int getValidated() { return validated.get(); }`: Reads the atomic validation counter.
- **L015:** `public int getProcessed() { return processed.get(); }`: Reads the atomic success counter.
- **L016:** `public int getFailed() { return failed.get(); }`: Reads the atomic failure counter.
- **L017:** `(blank)`: Blank line separates logical sections for readability.
- **L018:** `public void printMetrics(int totalOrders) {`: Formats a summary after all workers terminate.
- **L019:** `System.out.println();`: Contributes to the human-readable console log or report.
- **L020:** `System.out.println("===== PIPELINE METRICS =====");`: Contributes to the human-readable console log or report.
- **L021:** `System.out.println("Total Orders: " + totalOrders);`: Prints the input count supplied by the pipeline.
- **L022:** `System.out.println("Validated: " + getValidated());`: Prints the count of orders that passed validation.
- **L023:** `System.out.println("Processed: " + getProcessed());`: Prints the count of successful notifications.
- **L024:** `System.out.println("Failed: " + getFailed());`: Prints the count of failed orders.
- **L025:** `System.out.println("============================");`: Contributes to the human-readable console log or report.
- **L026:** `}`: Closes the current block or declaration.
- **L027:** `}`: Closes the current block or declaration.

### 4.5 `src/com/learn/orders/pipeline/OrderWorker.java`

**Role:** Take, validate, charge, notify, and handle per-order failures.

```java
  1 | package com.learn.orders.pipeline;
  2 | 
  3 | import com.learn.orders.model.Order;
  4 | import com.learn.orders.model.OrderStatus;
  5 | import java.util.concurrent.BlockingQueue;
  6 | 
  7 | public class OrderWorker implements Runnable {
  8 |     private final BlockingQueue<Order> queue;
  9 |     private final PipelineMetrics metrics;
 10 | 
 11 |     public OrderWorker(BlockingQueue<Order> queue, PipelineMetrics metrics) {
 12 |         this.queue = queue;
 13 |         this.metrics = metrics;
 14 |     }
 15 | 
 16 |     @Override
 17 |     public void run() {
 18 |         try {
 19 |             while (!Thread.currentThread().isInterrupted()) {
 20 |                 Order order = queue.take();
 21 |                 if (order.getOrderId() == -1) {
 22 |                     System.out.println(Thread.currentThread().getName()
 23 |                             + " received STOP signal");
 24 |                     break;
 25 |                 }
 26 |                 processOrder(order);
 27 |             }
 28 |         } catch (InterruptedException e) {
 29 |             Thread.currentThread().interrupt();
 30 |             System.out.println(Thread.currentThread().getName() + " interrupted");
 31 |         }
 32 |     }
 33 | 
 34 |     private void processOrder(Order order) throws InterruptedException {
 35 |         try {
 36 |             System.out.println(Thread.currentThread().getName()
 37 |                     + " validating Order " + order.getOrderId());
 38 |             Thread.sleep(100);
 39 |             if (!order.isValid()) {
 40 |                 markFailed(order, "Invalid order details");
 41 |                 return;
 42 |             }
 43 |             order.setStatus(OrderStatus.VALIDATED);
 44 |             metrics.incrementValidated();
 45 | 
 46 |             System.out.println(Thread.currentThread().getName()
 47 |                     + " charging Order " + order.getOrderId());
 48 |             Thread.sleep(300);
 49 |             if (order.getOrderId() == 110) {
 50 |                 throw new RuntimeException("Payment service failed");
 51 |             }
 52 |             order.setStatus(OrderStatus.CHARGED);
 53 | 
 54 |             System.out.println(Thread.currentThread().getName()
 55 |                     + " notifying Order " + order.getOrderId());
 56 |             Thread.sleep(300);
 57 |             order.setStatus(OrderStatus.NOTIFIED);
 58 |             metrics.incrementProcessed();
 59 |             System.out.println("Order " + order.getOrderId()
 60 |                     + " completed successfully");
 61 |         } catch (RuntimeException e) {
 62 |             markFailed(order, e.getMessage());
 63 |         }
 64 |     }
 65 | 
 66 |     private void markFailed(Order order, String reason) {
 67 |         order.setStatus(OrderStatus.FAILED);
 68 |         metrics.incrementFailed();
 69 |         System.out.println("Order " + order.getOrderId() + " FAILED: " + reason);
 70 |     }
 71 | }
```

> Line numbers are for reading only. Remove the `NN |` prefix when copying code.

**Line-by-line explanation**

- **L001:** `package com.learn.orders.pipeline;`: Declares this file’s package, matching its directory path.
- **L002:** `(blank)`: Blank line separates logical sections for readability.
- **L003:** `import com.learn.orders.model.Order;`: Imports the named Java type used in this file.
- **L004:** `import com.learn.orders.model.OrderStatus;`: Imports the named Java type used in this file.
- **L005:** `import java.util.concurrent.BlockingQueue;`: Imports the named Java type used in this file.
- **L006:** `(blank)`: Blank line separates logical sections for readability.
- **L007:** `public class OrderWorker implements Runnable {`: Each instance becomes a long-running consumer task in the executor.
- **L008:** `private final BlockingQueue<Order> queue;`: Shares the producer’s queue, so take() removes enqueued entries.
- **L009:** `private final PipelineMetrics metrics;`: Shares one atomic metrics object across workers.
- **L010:** `(blank)`: Blank line separates logical sections for readability.
- **L011:** `public OrderWorker(BlockingQueue<Order> queue, PipelineMetrics metrics) {`: Receives queue and metrics by reference; it does not create new shared resources.
- **L012:** `this.queue = queue;`: Assigns the constructor parameter to the object field.
- **L013:** `this.metrics = metrics;`: Assigns the constructor parameter to the object field.
- **L014:** `}`: Closes the current block or declaration.
- **L015:** `(blank)`: Blank line separates logical sections for readability.
- **L016:** `@Override`: Executes the indicated Java statement as part of this method or declaration.
- **L017:** `public void run() {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L018:** `try {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L019:** `while (!Thread.currentThread().isInterrupted()) {`: Keeps consuming until interrupted or a poison pill arrives.
- **L020:** `Order order = queue.take();`: Waits when empty; removes one entry atomically when available.
- **L021:** `if (order.getOrderId() == -1) {`: Recognizes the reserved sentinel order; no business processing or metrics.
- **L022:** `System.out.println(Thread.currentThread().getName()`: Contributes to the human-readable console log or report.
- **L023:** `+ " received STOP signal");`: Contributes to the human-readable console log or report.
- **L024:** `break;`: Exits the worker loop on poison pill.
- **L025:** `}`: Closes the current block or declaration.
- **L026:** `processOrder(order);`: Delegates business stages to a separate method.
- **L027:** `}`: Closes the current block or declaration.
- **L028:** `} catch (InterruptedException e) {`: Handles interruption from take() or stage sleeps.
- **L029:** `Thread.currentThread().interrupt();`: Restores the cancellation signal before worker exits.
- **L030:** `System.out.println(Thread.currentThread().getName() + " interrupted");`: Contributes to the human-readable console log or report.
- **L031:** `}`: Closes the current block or declaration.
- **L032:** `}`: Closes the current block or declaration.
- **L033:** `(blank)`: Blank line separates logical sections for readability.
- **L034:** `private void processOrder(Order order) throws InterruptedException {`: Processes one business order, with interruption propagated outward.
- **L035:** `try {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L036:** `System.out.println(Thread.currentThread().getName()`: Contributes to the human-readable console log or report.
- **L037:** `+ " validating Order " + order.getOrderId());`: Contributes to the human-readable console log or report.
- **L038:** `Thread.sleep(100);`: Simulates 100 ms validation I/O; this is not real network I/O.
- **L039:** `if (!order.isValid()) {`: Rejects zero/negative amounts or blank customer IDs.
- **L040:** `markFailed(order, "Invalid order details");`: Sets FAILED and increments failed; exits this order only.
- **L041:** `return;`: Stops processing the invalid order without stopping the consumer loop.
- **L042:** `}`: Closes the current block or declaration.
- **L043:** `order.setStatus(OrderStatus.VALIDATED);`: Records the successful validation stage.
- **L044:** `metrics.incrementValidated();`: Counts the validated order atomically.
- **L045:** `(blank)`: Blank line separates logical sections for readability.
- **L046:** `System.out.println(Thread.currentThread().getName()`: Contributes to the human-readable console log or report.
- **L047:** `+ " charging Order " + order.getOrderId());`: Contributes to the human-readable console log or report.
- **L048:** `Thread.sleep(300);`: Simulates a slow charge or notification stage (300 ms).
- **L049:** `if (order.getOrderId() == 110) {`: Injects a deliberate payment failure to test recovery.
- **L050:** `throw new RuntimeException("Payment service failed");`: Simulates a charge-stage failure; not a real payment API.
- **L051:** `}`: Closes the current block or declaration.
- **L052:** `order.setStatus(OrderStatus.CHARGED);`: Marks successful simulated charge.
- **L053:** `(blank)`: Blank line separates logical sections for readability.
- **L054:** `System.out.println(Thread.currentThread().getName()`: Contributes to the human-readable console log or report.
- **L055:** `+ " notifying Order " + order.getOrderId());`: Contributes to the human-readable console log or report.
- **L056:** `Thread.sleep(300);`: Simulates a slow charge or notification stage (300 ms).
- **L057:** `order.setStatus(OrderStatus.NOTIFIED);`: Marks success only after notification delay completes.
- **L058:** `metrics.incrementProcessed();`: Increments processed only for successfully notified orders.
- **L059:** `System.out.println("Order " + order.getOrderId()`: Contributes to the human-readable console log or report.
- **L060:** `+ " completed successfully");`: Contributes to the human-readable console log or report.
- **L061:** `} catch (RuntimeException e) {`: Handles ordinary per-order runtime failures so the consumer can continue.
- **L062:** `markFailed(order, e.getMessage());`: Records the failed order and error reason.
- **L063:** `}`: Closes the current block or declaration.
- **L064:** `}`: Closes the current block or declaration.
- **L065:** `(blank)`: Blank line separates logical sections for readability.
- **L066:** `private void markFailed(Order order, String reason) {`: Centralizes the failure transition and metric increment.
- **L067:** `order.setStatus(OrderStatus.FAILED);`: Sets terminal failure state.
- **L068:** `metrics.incrementFailed();`: Records one failed outcome.
- **L069:** `System.out.println("Order " + order.getOrderId() + " FAILED: " + reason);`: Logs which order failed and why.
- **L070:** `}`: Closes the current block or declaration.
- **L071:** `}`: Closes the current block or declaration.

### 4.6 `src/com/learn/orders/pipeline/OrderPipeline.java`

**Role:** Orchestrate executor lifecycle, poison pills, Futures, shutdown, reporting.

```java
  1 | package com.learn.orders.pipeline;
  2 | 
  3 | import com.learn.orders.model.Order;
  4 | import java.util.ArrayList;
  5 | import java.util.List;
  6 | import java.util.concurrent.BlockingQueue;
  7 | import java.util.concurrent.LinkedBlockingQueue;
  8 | import java.util.concurrent.ExecutorService;
  9 | import java.util.concurrent.Executors;
 10 | import java.util.concurrent.Future;
 11 | import java.util.concurrent.TimeUnit;
 12 | import java.util.concurrent.ExecutionException;
 13 | 
 14 | public class OrderPipeline {
 15 |     private final List<Order> orders;
 16 |     private final BlockingQueue<Order> queue;
 17 |     private final PipelineMetrics metrics;
 18 |     private final int workerCount = 3;
 19 | 
 20 |     public OrderPipeline(List<Order> orders) {
 21 |         this.orders = orders;
 22 |         this.queue = new LinkedBlockingQueue<>(2);
 23 |         this.metrics = new PipelineMetrics();
 24 |     }
 25 | 
 26 |     public void start() {
 27 |         ExecutorService executor = Executors.newFixedThreadPool(workerCount + 1);
 28 |         List<Future<?>> workerFutures = new ArrayList<>();
 29 |         try {
 30 |             for (int i = 1; i <= workerCount; i++) {
 31 |                 Future<?> future = executor.submit(new OrderWorker(queue, metrics));
 32 |                 workerFutures.add(future);
 33 |             }
 34 |             OrderProducer producer = new OrderProducer(queue, orders);
 35 |             Future<?> producerFuture = executor.submit(producer);
 36 |             producerFuture.get();
 37 |             System.out.println("Producer finished. Sending STOP signals.");
 38 | 
 39 |             for (int i = 0; i < workerCount; i++) {
 40 |                 boolean added = queue.offer(new Order(-1, "STOP", 0),
 41 |                         5, TimeUnit.SECONDS);
 42 |                 if (!added) {
 43 |                     throw new IllegalStateException("Unable to send STOP signal");
 44 |                 }
 45 |             }
 46 |             executor.shutdown();
 47 |             boolean finished = executor.awaitTermination(30, TimeUnit.SECONDS);
 48 |             if (!finished) {
 49 |                 throw new IllegalStateException("Executor shutdown timed out");
 50 |             }
 51 |             for (Future<?> future : workerFutures) {
 52 |                 future.get();
 53 |             }
 54 |             System.out.println("All workers completed successfully.");
 55 |             printResults();
 56 |         } catch (InterruptedException e) {
 57 |             Thread.currentThread().interrupt();
 58 |             System.out.println("Pipeline interrupted.");
 59 |         } catch (ExecutionException e) {
 60 |             System.out.println("Worker or producer failed: " + e.getCause());
 61 |         } catch (RuntimeException e) {
 62 |             System.out.println("Pipeline error: " + e.getMessage());
 63 |         } finally {
 64 |             if (!executor.isTerminated()) {
 65 |                 executor.shutdownNow();
 66 |                 try {
 67 |                     if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
 68 |                         System.out.println("WARNING: Some tasks did not terminate");
 69 |                     }
 70 |                 } catch (InterruptedException e) {
 71 |                     Thread.currentThread().interrupt();
 72 |                 }
 73 |             }
 74 |         }
 75 |     }
 76 | 
 77 |     private void printResults() {
 78 |         System.out.println();
 79 |         System.out.println("Final Order Status:");
 80 |         for (Order order : orders) {
 81 |             System.out.println(order);
 82 |         }
 83 |         metrics.printMetrics(orders.size());
 84 |         int totalCompleted = metrics.getProcessed() + metrics.getFailed();
 85 |         if (totalCompleted == orders.size()) {
 86 |             System.out.println("All orders accounted for!");
 87 |         } else {
 88 |             System.out.println("WARNING: Order count mismatch!");
 89 |         }
 90 |     }
 91 | }
```

> Line numbers are for reading only. Remove the `NN |` prefix when copying code.

**Line-by-line explanation**

- **L001:** `package com.learn.orders.pipeline;`: Declares this file’s package, matching its directory path.
- **L002:** `(blank)`: Blank line separates logical sections for readability.
- **L003:** `import com.learn.orders.model.Order;`: Imports the named Java type used in this file.
- **L004:** `import java.util.ArrayList;`: Imports the named Java type used in this file.
- **L005:** `import java.util.List;`: Imports the named Java type used in this file.
- **L006:** `import java.util.concurrent.BlockingQueue;`: Imports the named Java type used in this file.
- **L007:** `import java.util.concurrent.LinkedBlockingQueue;`: Imports the named Java type used in this file.
- **L008:** `import java.util.concurrent.ExecutorService;`: Imports the named Java type used in this file.
- **L009:** `import java.util.concurrent.Executors;`: Imports the named Java type used in this file.
- **L010:** `import java.util.concurrent.Future;`: Imports the named Java type used in this file.
- **L011:** `import java.util.concurrent.TimeUnit;`: Imports the named Java type used in this file.
- **L012:** `import java.util.concurrent.ExecutionException;`: Imports the named Java type used in this file.
- **L013:** `(blank)`: Blank line separates logical sections for readability.
- **L014:** `public class OrderPipeline {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L015:** `private final List<Order> orders;`: Holds seeded orders for producer input and final reporting.
- **L016:** `private final BlockingQueue<Order> queue;`: One bounded queue shared by producer and all workers.
- **L017:** `private final PipelineMetrics metrics;`: One shared metrics object.
- **L018:** `private final int workerCount = 3;`: Configures three consumers; producer needs one additional pool thread.
- **L019:** `(blank)`: Blank line separates logical sections for readability.
- **L020:** `public OrderPipeline(List<Order> orders) {`: Constructs orchestrator dependencies.
- **L021:** `this.orders = orders;`: Assigns the constructor parameter to the object field.
- **L022:** `this.queue = new LinkedBlockingQueue<>(2);`: Capacity two intentionally exposes backpressure.
- **L023:** `this.metrics = new PipelineMetrics();`: Initializes all counters at zero.
- **L024:** `}`: Closes the current block or declaration.
- **L025:** `(blank)`: Blank line separates logical sections for readability.
- **L026:** `public void start() {`: Coordinates the entire run on the main calling thread.
- **L027:** `ExecutorService executor = Executors.newFixedThreadPool(workerCount + 1);`: Provides four reusable platform workers: three consumers and one producer.
- **L028:** `List<Future<?>> workerFutures = new ArrayList<>();`: Keeps task handles so unexpected worker failures can be inspected.
- **L029:** `try {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L030:** `for (int i = 1; i <= workerCount; i++) {`: Submits exactly three consumer tasks.
- **L031:** `Future<?> future = executor.submit(new OrderWorker(queue, metrics));`: Schedules a consumer and returns its Future.
- **L032:** `workerFutures.add(future);`: Retains that Future for post-run exception checking.
- **L033:** `}`: Closes the current block or declaration.
- **L034:** `OrderProducer producer = new OrderProducer(queue, orders);`: Builds the producer using the same queue and orders.
- **L035:** `Future<?> producerFuture = executor.submit(producer);`: Schedules producer and captures its completion handle.
- **L036:** `producerFuture.get();`: Blocks main until producer completes; reports uncaught task exceptions.
- **L037:** `System.out.println("Producer finished. Sending STOP signals.");`: Logs that normal order production is over before stop markers are sent.
- **L038:** `(blank)`: Blank line separates logical sections for readability.
- **L039:** `for (int i = 0; i < workerCount; i++) {`: Attempts one poison pill per consumer.
- **L040:** `boolean added = queue.offer(new Order(-1, "STOP", 0),`: Waits up to five seconds for space instead of hanging indefinitely on put().
- **L041:** `5, TimeUnit.SECONDS);`: Timeout for each individual poison-pill insertion.
- **L042:** `if (!added) {`: Treats inability to enqueue a stop marker as an abnormal shutdown condition.
- **L043:** `throw new IllegalStateException("Unable to send STOP signal");`: Escalates the failure to the catch/finally cleanup path.
- **L044:** `}`: Closes the current block or declaration.
- **L045:** `}`: Closes the current block or declaration.
- **L046:** `executor.shutdown();`: Stops new submissions but lets accepted tasks finish.
- **L047:** `boolean finished = executor.awaitTermination(30, TimeUnit.SECONDS);`: Waits up to 30 seconds for executor termination; does not itself interrupt.
- **L048:** `if (!finished) {`: Detects termination timeout.
- **L049:** `throw new IllegalStateException("Executor shutdown timed out");`: Escalates the failure to the catch/finally cleanup path.
- **L050:** `}`: Closes the current block or declaration.
- **L051:** `for (Future<?> future : workerFutures) {`: Checks every worker result after successful executor termination.
- **L052:** `future.get();`: Surfaces a worker exception as ExecutionException.
- **L053:** `}`: Closes the current block or declaration.
- **L054:** `System.out.println("All workers completed successfully.");`: Logs success after all worker Futures have completed normally.
- **L055:** `printResults();`: Prints final statuses, metrics, and invariant only on successful orchestration.
- **L056:** `} catch (InterruptedException e) {`: Restores interruption when main is interrupted during get/offer/wait.
- **L057:** `Thread.currentThread().interrupt();`: Executes the indicated Java statement as part of this method or declaration.
- **L058:** `System.out.println("Pipeline interrupted.");`: Contributes to the human-readable console log or report.
- **L059:** `} catch (ExecutionException e) {`: Reports the underlying failure from a submitted task.
- **L060:** `System.out.println("Worker or producer failed: " + e.getCause());`: Contributes to the human-readable console log or report.
- **L061:** `} catch (RuntimeException e) {`: Reports orchestrator errors such as stop-marker timeout.
- **L062:** `System.out.println("Pipeline error: " + e.getMessage());`: Contributes to the human-readable console log or report.
- **L063:** `} finally {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L064:** `if (!executor.isTerminated()) {`: Runs emergency cleanup only if normal termination did not happen.
- **L065:** `executor.shutdownNow();`: Attempts to interrupt running tasks and drain queued tasks; not a forced kill.
- **L066:** `try {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L067:** `if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {`: Timeout for each individual poison-pill insertion.
- **L068:** `System.out.println("WARNING: Some tasks did not terminate");`: Warns if threads remain after the emergency timeout.
- **L069:** `}`: Closes the current block or declaration.
- **L070:** `} catch (InterruptedException e) {`: Restores interruption when main is interrupted during get/offer/wait.
- **L071:** `Thread.currentThread().interrupt();`: Executes the indicated Java statement as part of this method or declaration.
- **L072:** `}`: Closes the current block or declaration.
- **L073:** `}`: Closes the current block or declaration.
- **L074:** `}`: Closes the current block or declaration.
- **L075:** `}`: Closes the current block or declaration.
- **L076:** `(blank)`: Blank line separates logical sections for readability.
- **L077:** `private void printResults() {`: Prints final statuses, metrics, and invariant only on successful orchestration.
- **L078:** `System.out.println();`: Contributes to the human-readable console log or report.
- **L079:** `System.out.println("Final Order Status:");`: Contributes to the human-readable console log or report.
- **L080:** `for (Order order : orders) {`: Prints every seeded order and its final status.
- **L081:** `System.out.println(order);`: Contributes to the human-readable console log or report.
- **L082:** `}`: Closes the current block or declaration.
- **L083:** `metrics.printMetrics(orders.size());`: Prints the three counters and input count.
- **L084:** `int totalCompleted = metrics.getProcessed() + metrics.getFailed();`: Calculates successful plus failed terminal outcomes.
- **L085:** `if (totalCompleted == orders.size()) {`: Checks the final accounting invariant.
- **L086:** `System.out.println("All orders accounted for!");`: Confirms every seeded order has a terminal metric.
- **L087:** `} else {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L088:** `System.out.println("WARNING: Order count mismatch!");`: Warns about missing or double-counted outcomes.
- **L089:** `}`: Closes the current block or declaration.
- **L090:** `}`: Closes the current block or declaration.
- **L091:** `}`: Closes the current block or declaration.

### 4.7 `src/com/learn/orders/app/Main.java`

**Role:** Generate 20 orders and start the orchestrator.

```java
  1 | package com.learn.orders.app;
  2 | 
  3 | import com.learn.orders.model.Order;
  4 | import com.learn.orders.pipeline.OrderPipeline;
  5 | import java.util.ArrayList;
  6 | import java.util.List;
  7 | 
  8 | public class Main {
  9 |     public static void main(String[] args) {
 10 |         List<Order> orders = new ArrayList<>();
 11 |         for (int i = 1; i <= 20; i++) {
 12 |             int orderId = 100 + i;
 13 |             String customerId = "CUST" + i;
 14 |             int amount = 1000 + (i * 100);
 15 |             if (i == 5) { amount = 0; }
 16 |             if (i == 12) { customerId = ""; }
 17 |             orders.add(new Order(orderId, customerId, amount));
 18 |         }
 19 |         OrderPipeline pipeline = new OrderPipeline(orders);
 20 |         pipeline.start();
 21 |     }
 22 | }
```

> Line numbers are for reading only. Remove the `NN |` prefix when copying code.

**Line-by-line explanation**

- **L001:** `package com.learn.orders.app;`: Declares this file’s package, matching its directory path.
- **L002:** `(blank)`: Blank line separates logical sections for readability.
- **L003:** `import com.learn.orders.model.Order;`: Imports the named Java type used in this file.
- **L004:** `import com.learn.orders.pipeline.OrderPipeline;`: Imports the named Java type used in this file.
- **L005:** `import java.util.ArrayList;`: Imports the named Java type used in this file.
- **L006:** `import java.util.List;`: Imports the named Java type used in this file.
- **L007:** `(blank)`: Blank line separates logical sections for readability.
- **L008:** `public class Main {`: Opens the indicated class, method, loop, conditional, or exception-handling block.
- **L009:** `public static void main(String[] args) {`: JVM entry point; intentionally contains only seed setup and orchestration start.
- **L010:** `List<Order> orders = new ArrayList<>();`: Mutable list used to construct 20 seed orders.
- **L011:** `for (int i = 1; i <= 20; i++) {`: Generates exactly 20 orders with IDs 101 through 120.
- **L012:** `int orderId = 100 + i;`: Maps i=1..20 to order IDs 101..120.
- **L013:** `String customerId = "CUST" + i;`: Builds CUST1..CUST20.
- **L014:** `int amount = 1000 + (i * 100);`: Builds sample whole-rupee amounts 1100..3000.
- **L015:** `if (i == 5) { amount = 0; }`: Makes Order 105 invalid by setting amount to zero.
- **L016:** `if (i == 12) { customerId = ""; }`: Makes Order 112 invalid by blanking customer ID.
- **L017:** `orders.add(new Order(orderId, customerId, amount));`: Creates each Order and stores it in the seed list.
- **L018:** `}`: Closes the current block or declaration.
- **L019:** `OrderPipeline pipeline = new OrderPipeline(orders);`: Constructs the orchestrator with the same order list.
- **L020:** `pipeline.start();`: Runs the full producer-consumer lifecycle and final reporting.
- **L021:** `}`: Closes the current block or declaration.
- **L022:** `}`: Closes the current block or declaration.

## 5. Trace one complete run across classes

1. `Main.main()` constructs IDs 101–120. `i == 5` creates invalid amount for **105**; `i == 12` creates blank customer ID for **112**.
2. `new OrderPipeline(orders)` stores the list and creates `LinkedBlockingQueue<>(2)` and `PipelineMetrics`.
3. `start()` creates four executor workers. Three `OrderWorker.run()` loops begin and may block on `take()`; the fourth runs `OrderProducer.run()`.
4. Producer measures time around `queue.put(order)`. When two queue slots are occupied and three consumers are busy, the producer blocks. One of your observed waits was **705 ms** for Order 106.
5. Each consumer removes an order, calls `processOrder`, sleeps 100 ms to simulate validation, then either marks `FAILED` or sets `VALIDATED` and increments validated.
6. Valid orders sleep 300 ms for simulated charging. **Order 110** throws a deliberate `RuntimeException`, caught per order, then becomes `FAILED` and increments failed.
7. Other valid orders become `CHARGED`, sleep 300 ms for simulated notification, become `NOTIFIED`, and increment processed.
8. Main's `producerFuture.get()` returns after the producer submits all 20 orders. Main inserts three `-1` poison-pill orders with timed `offer()`.
9. Workers consume remaining business orders, then each takes one poison pill and exits. Main calls `shutdown()`, waits up to 30 seconds, then inspects worker Futures.
10. Only after normal termination does `printResults()` show each status and the final metrics.

### Observed Step 8 execution (from your console)

| Metric | Actual |
|---|---:|
| Total orders | 20 |
| Validated | 18 |
| Processed | 17 |
| Failed | 3 |
| Poison-pill stop messages | 3 |
| Executor outcome | `All workers completed successfully.` |
| Final invariant | `17 + 3 = 20`, passed |

**Failure breakdown:** Order **105** invalid amount; **112** blank customer ID; **110** simulated payment failure after validation. All others reached `NOTIFIED`. The program returned to your PowerShell prompt after printing the report.

**Backpressure samples from your final run:** Order 106 waited **705 ms**, Order 110 **607 ms**, Order 113 **407 ms**, Order 117 **392 ms**. The exact times and log order change across runs.

## 6. Shutdown and exception handling, carefully explained

### Normal path

1. Producer Future completes (`producerFuture.get()`).
2. Main enqueues three stop markers with `offer(..., 5, SECONDS)`; each may block temporarily when the queue is full.
3. Main calls `executor.shutdown()` to reject new tasks but allow existing ones to finish.
4. `awaitTermination(30, SECONDS)` waits **up to** 30 seconds; it returns early if terminated.
5. `workerFuture.get()` reveals unexpected worker failures; then final results print.

### Abnormal path

- `InterruptedException` from producer wait, stop-marker insertion, or termination wait: restore main's interrupt flag; `finally` attempts `shutdownNow()` if the executor has not terminated.
- `ExecutionException`: a submitted task threw an uncaught exception; inspect `getCause()`.
- Failed timed `offer()` or termination timeout: throw an error, report it, and attempt emergency shutdown.
- `shutdownNow()` **attempts** to interrupt running workers; it does not forcibly kill them. `queue.take()` and `Thread.sleep()` are interruptible; our workers restore their interrupt status and exit.

**Known hardening gap:** `OrderProducer.run()` catches `InterruptedException` and returns normally, so `producerFuture.get()` cannot distinguish cancellation from successful production. A production design should propagate failure or return an explicit production outcome. Also, `OrderPipeline.start()` logs errors rather than propagating them to the caller. Do not interpret an absence of an exception in `Main` as proof of business success.

**Another gap:** If a worker is interrupted while processing an order, the current code exits without necessarily marking that in-flight order `FAILED`; therefore final accounting may not hold during abnormal shutdown. That is why the invariant is checked only on the normal-completion path. Recovery would require durable work state, retries, or a cancellation status.

## 7. How to test it

| Test | Change or action | Expected observation |
|---|---|---|
| Normal demo | Run as supplied | 20 total, 18 validated, 17 processed, 3 failed |
| Validation | Set another amount to 0 | That order becomes FAILED without charging |
| Blank customer | Use `"   "` as customer ID | `isBlank()` rejects it |
| Payment failure | Keep Order 110 failure injection | Validated count includes 110; processed does not |
| Backpressure | Keep queue capacity 2 and stage sleeps | Some `put()` calls wait noticeably |
| Larger queue | Change capacity 2 to 20 | Less producer blocking for this 20-order seed |
| Poison pills | Normal run sends 3 | All three consumers exit |
| Metrics invariant | Check after normal shutdown | `processed + failed == orders.size()` |
| Failure reporting | Force an uncaught worker exception (separate test) | Worker Future exposes failure after termination; stop-marker logic may need recovery |

For stress testing, repeat runs and vary worker count, queue capacity, and delays. **Do not** conclude concurrency correctness from a single successful run. Avoid using arbitrary sleeps as correctness coordination; here sleeps are only simulated I/O.

## 8. Design trade-offs and limitations

1. **No persistence:** Process crash loses queued and in-progress orders. A real system would use durable storage or messaging (e.g., a database-backed outbox, Kafka, or RabbitMQ).
2. **No exactly-once processing:** `take()` guarantees exclusive removal of an entry, not guaranteed exactly-once successful payment. Real charging needs idempotency keys and transaction records.
3. **No real payment or notifications:** `Thread.sleep()` only simulates latency; status `CHARGED` does not mean money moved.
4. **No retry policy:** Payment failure for 110 is terminal in this demo; production retries need limits, backoff, and idempotency.
5. **Single pipeline run assumed:** `OrderPipeline` holds its queue, counters, and order objects. Reusing the same instance for another run would retain old state; create a fresh instance per run.
6. **Status transitions not enforced:** `setStatus()` synchronizes individual reads/writes but does not prevent `CHARGED → VALIDATED` if a caller misuses it. A transition method or state machine would help.
7. **Status and metrics are separate writes:** Their updates are individually thread-safe, not one atomic multi-field transaction. Final metrics are read only after normal worker completion.
8. **Sentinel ID collision:** `-1` must be reserved. A typed queue message (`OrderMessage` with `Order` or `Stop`) would be clearer.
9. **Bounded queue, not bounded application memory:** The queue holds at most 2 waiting entries, but `Main` pre-creates all 20 orders; upstream inputs could still grow elsewhere.
10. **Executor sizing:** Four pool threads work for three blocking consumers plus one producer. If the pool had only three and all consumers waited on an empty queue, the queued producer could starve.
11. **Interruption handling:** Cooperative only. In-flight work can be left without a terminal state during abnormal shutdown.
12. **Optional CompletableFuture mode:** Deliberately skipped. The queue-and-worker design already demonstrates the primary concurrency objectives.

## 9. Why this project matters for Java backend development

The exercise resembles an order-processing backend in miniature: **accept work → buffer it → process concurrently → record outcomes → shut down safely**. The same concepts appear in Spring Boot background jobs, message consumers, batch processing, and notification workers. Production systems add durability, observability, idempotency, retries, security, and service-level timeouts.

## 10. Project completion checklist

- [x] Order model and enum
- [x] Pure input validation
- [x] Producer + bounded `BlockingQueue`
- [x] Three consumer tasks
- [x] Fake validation, charge, and notify delays
- [x] Validation and simulated payment failure handling
- [x] `AtomicInteger` metrics
- [x] ExecutorService orchestration and Futures
- [x] Poison-pill termination and bounded waits
- [x] Backpressure observed in console
- [x] Normal-run invariant verified: 17 + 3 = 20
- [x] README architecture, commands, code walkthrough, and limitations
- [ ] Optional CompletableFuture alternative (intentionally skipped)
- [ ] Production features (persistence, idempotency, retries): out of scope

## 11. Quick revision questions

1. Why do all consumers share the **same** queue reference?
2. Why is a pool of **4** used for **3** consumers and **1** producer?
3. Why does `queue.put()` block with capacity **2**?
4. Why does the producer's log sometimes appear **after** a worker's validation log?
5. Why is `AtomicInteger` safer than `int++` for metrics?
6. Why can `validated` be **18** while `processed` is **17**?
7. Why do we enqueue **3** poison pills?
8. Why does `shutdown()` alone not wake workers blocked in `take()`?
9. Why do we store worker Futures and call `get()`?
10. What happens to an in-flight order if the worker is interrupted during `sleep()`?

**Answer key:** 1. One work stream, exclusive removal. 2. Prevent producer starvation. 3. Queue full, waits for a take. 4. Scheduling after put. 5. Atomic increments. 6. Order 110 passed validation but failed payment. 7. One per consumer. 8. Orderly shutdown doesn't interrupt running tasks. 9. Observe task failures. 10. It may remain nonterminal; recovery is a known limitation.

---

**End of README.** The project is complete as a concurrency-learning simulation; the optional CompletableFuture alternative and production-grade reliability features remain out of scope.
