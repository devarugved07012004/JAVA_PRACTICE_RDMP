# Java Multithreading & Concurrency: Complete Learning Notes (Days 1–21)

**Learner:** Rugved Deva  
**Scope:** Theory and hands-on exercises completed in the learning journey, Days 1–21  
**Study cadence:** ~1 hour/day  
**Next:** Days 22–28 mini-project, documented in a **separate** project Markdown file.

> These notes are designed for revision, not just memorization. Read the *problem*, understand the *rule*, trace the *code*, and then run it. Every code block labeled `Main.java` is an independent example: save **one at a time** as `Main.java`, then run `javac Main.java` and `java Main`. Do not paste multiple `public class Main` examples into the same file.

## Course map

| Day | Topic | Key outcome |
|---|---|---|
| 1 | Thread and Runnable | Start real threads; distinguish `start()` from `run()` |
| 2 | Race conditions | Explain lost updates on a shared counter |
| 3 | `synchronized` | Protect critical sections with a shared monitor |
| 4 | `volatile` | Distinguish visibility from atomicity |
| 5 | `sleep()` and `join()` | Coordinate timing and completion |
| 6 | Bank transfers | Protect a two-account operation and preserve total funds |
| 7 | Week 1 review | Consolidate threads, races, locks, visibility |
| 8 | `ReentrantLock` | Explicit locking, reentrancy, `tryLock()` |
| 9 | Deadlocks | Reproduce and prevent circular waiting |
| 10 | `wait()` / `notifyAll()` | Coordinate a bounded producer-consumer buffer |
| 11 | `Callable` / `Future` | Retrieve task results and failures |
| 12 | `ExecutorService` | Submit, shut down, and await a pool |
| 13 | Threads vs pools | Compare resource usage and timing |
| 14 | Task exceptions | Distinguish `execute()` and `submit()` failure reporting |
| 15 | `BlockingQueue` | Producer-consumer without manual wait/notify |
| 16 | `ConcurrentHashMap` | Atomic per-key updates with `merge()` |
| 17 | `CopyOnWriteArrayList` | Snapshot iteration for read-heavy lists |
| 18 | CompletableFuture basics | Async stages and transformations |
| 19 | Combining futures | Combine independent and dependent work |
| 20 | CompletableFuture errors | Recover and time out stages |
| 21 | Design principles | Choose tools, avoid sharing, plan cancellation |

---

# Week 1: Threads and Shared State

## Day 1 — Process, Thread, Runnable, `start()` vs `run()`

### Why it matters
A Java application may need to handle multiple requests or overlap slow I/O. A **process** is a running program; a **thread** is a path of execution within it. Threads in one process can access shared heap objects, which makes communication easy but also introduces races.

- `Thread` represents a thread of execution.
- `Runnable` defines work through `void run()`.
- `new Thread(runnable)` associates work with a thread.
- `start()` starts a new thread; directly calling `run()` is an ordinary method call on the **calling** thread.
- Scheduling and print order are not guaranteed.

### Runnable vs extending Thread

| `extends Thread` | `implements Runnable` |
|---|---|
| Class is itself a `Thread` subtype | Class represents the task |
| Override `run()`; call `start()` on its object | Pass task to `new Thread(task)` |
| Uses up the class's single superclass | Separates work from execution; usually preferable |

### Main.java
```java
class NamedThread extends Thread {
    @Override public void run() {
        System.out.println("Subclass: " + Thread.currentThread().getName());
    }
}
class NamedTask implements Runnable {
    @Override public void run() {
        System.out.println("Runnable: " + Thread.currentThread().getName());
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        NamedThread a = new NamedThread();
        a.setName("Worker-A");
        Thread b = new Thread(new NamedTask(), "Worker-B");
        a.start();
        b.start();
        a.join();
        b.join();
        // Direct run(): this executes on main, not on a new thread.
        new NamedTask().run();
    }
}
```
**Trace:** `main` creates two thread objects → `start()` launches two worker executions → `join()` waits → direct `run()` prints `main`.

**Check yourself:** If `t1.run()` and `t2.run()` are called inside `main`, how many new threads do those calls start? **Zero.**

## Day 2 — Race Conditions and Lost Updates

### The problem
Two employees read a whiteboard count of 10, both calculate 11, and both write 11. The correct result was 12. This is a **lost update**. `counter++` looks like one line but conceptually does **read → add → write**; the whole sequence is not atomic.

Two separate `Runnable` objects can still race if both reference the **same** `Counter` object. Two separate counters do not interfere with each other merely because their methods run concurrently.

### Main.java: intentionally broken counter
```java
class Counter {
    int count = 0;
    void increment() { count++; }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Counter shared = new Counter();
        Runnable task = () -> {
            for (int i = 0; i < 100_000; i++) shared.increment();
        };
        Thread a = new Thread(task);
        Thread b = new Thread(task);
        a.start(); b.start();
        a.join(); b.join();
        System.out.println("Expected 200000; actual " + shared.count);
    }
}
```
**Your observed runs:** 149,597; 127,579; 141,385 instead of 200,000. The exact outcome varies, and even a correct-looking run does **not** prove thread safety.

**Key point:** `join()` ensures the main thread waits and sees completed worker actions; it does not stop workers from racing with each other.

## Day 3 — `synchronized` and Intrinsic Locks

### The solution
Every Java object has an associated intrinsic monitor lock. Threads entering synchronized code guarded by the **same** monitor exclude one another. A synchronized instance method uses `this` as its lock.

Equivalent for this simple example:
```java
public synchronized void increment() { count++; }
// versus
public void increment() { synchronized (this) { count++; } }
```

A private lock gives clearer ownership:

### Main.java
```java
class Counter {
    private int count;
    private final Object lock = new Object();
    void increment() {
        synchronized (lock) { count++; }
    }
    int getCount() {
        synchronized (lock) { return count; }
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        Runnable task = () -> {
            for (int i = 0; i < 100_000; i++) counter.increment();
        };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start();
        a.join(); b.join();
        System.out.println(counter.getCount()); // 200000
    }
}
```

**Critical distinction:** `synchronized (new Object())` *inside every invocation* does not coordinate callers: each invocation locks a different object. A `private final Object lock` field creates one lock per `Counter` instance. A synchronized getter using the same lock is useful when reads overlap writes; a final read after joining all writers already has the required visibility guarantee.

## Day 4 — `volatile` and Memory Visibility

### Why it matters
A worker checks a stop flag while main updates it. Without proper synchronization, the Java Memory Model does not guarantee that the worker observes the new value. `volatile` provides visibility and ordering guarantees for accesses to that variable.

- `volatile boolean stop`: suitable for a simple stop flag with a writer and readers.
- `volatile int count; count++`: **not** safe for concurrent increments; compound read-modify-write still races.
- `synchronized`: mutual exclusion **and** visibility when used consistently.

### Main.java: stop flag
```java
class Worker implements Runnable {
    private volatile boolean stop;
    public void requestStop() { stop = true; }
    @Override public void run() {
        System.out.println("Worker started");
        while (!stop) { Thread.onSpinWait(); } // demonstration only; busy-spins
        System.out.println("Worker stopped");
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Worker worker = new Worker();
        Thread t = new Thread(worker);
        t.start();
        Thread.sleep(1000);
        worker.requestStop();
        t.join();
        System.out.println("Main finished");
    }
}
```
Your experiment: with `volatile`, worker stopped; without it, worker kept spinning until you pressed Ctrl+C. Non-volatile behavior can vary across runs and JVMs. **Never use a busy-spin as a normal production waiting strategy.**

## Day 5 — `sleep()`, `join()`, and Timing

- `Thread.sleep(ms)` pauses the **calling** thread approximately that long; it **does not release locks** it holds.
- `thread.join()` makes the **calling** thread wait for the target thread to finish.
- `thread.join(timeout)` waits **up to** the timeout; it does not stop the target.
- Both `sleep()` and `join()` can throw `InterruptedException`.

### Main.java: three overlapping workers
```java
public class Main {
    public static void main(String[] args) throws InterruptedException {
        long start = System.currentTimeMillis();
        int[] delays = {200, 400, 600};
        Thread[] workers = new Thread[3];
        for (int i = 0; i < workers.length; i++) {
            final int delay = delays[i];
            workers[i] = new Thread(() -> {
                try {
                    Thread.sleep(delay);
                    System.out.println(Thread.currentThread().getName() + " done");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Worker-" + (i + 1));
        }
        for (Thread t : workers) t.start();
        for (Thread t : workers) t.join();
        System.out.println("All done in ~" +
                (System.currentTimeMillis() - start) + " ms");
    }
}
```
**Timing insight:** `start A → join A → start B → join B` serializes their work. `start A → start B → join A → join B` allows overlap. For sleeps of 1, 3, and 5 seconds, overlapping work takes approximately 5 seconds, not 9.

## Day 6 — Thread-Safe Bank Transfers

### Business invariant
Account A starts at ₹10,000 and B at ₹5,000. Moving money between them must preserve the **combined ₹15,000** after each completed transfer. Protecting `withdraw()` and `deposit()` separately is not enough to make their **combination** atomic to coordinated observers: another thread could read balances between them.

### Main.java: two-account transfer with consistent lock ordering
```java
class BankAccount {
    final int id;
    private int balance;
    BankAccount(int id, int initial) {
        if (initial < 0) throw new IllegalArgumentException();
        this.id = id;
        this.balance = initial;
    }
    synchronized int getBalance() { return balance; }
    static boolean transfer(BankAccount from, BankAccount to, int amount) {
        if (from == null || to == null || from == to ||
                from.id == to.id || amount <= 0)
            throw new IllegalArgumentException("Invalid transfer");
        BankAccount first = from.id < to.id ? from : to;
        BankAccount second = from.id < to.id ? to : from;
        synchronized (first) {
            synchronized (second) {
                if (from.balance < amount) return false;
                from.balance -= amount;
                to.balance += amount;
                return true;
            }
        }
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        BankAccount a = new BankAccount(101, 10_000);
        BankAccount b = new BankAccount(102, 5_000);
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) BankAccount.transfer(a, b, 10);
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) BankAccount.transfer(b, a, 10);
        });
        t1.start(); t2.start();
        t1.join(); t2.join();
        System.out.println("A: " + a.getBalance());
        System.out.println("B: " + b.getBalance());
        System.out.println("Total: " + (a.getBalance() + b.getBalance()));
    }
}
```
**Why order locks by ID?** Whether transferring A→B or B→A, acquire 101 before 102. This prevents a circular wait between these two account locks. A consistent total snapshot **while transfers are ongoing** must itself acquire both locks in that same order. This is an educational simulation, not a replacement for database transactions in real banking.

**Your observed result:** A ₹10,000; B ₹5,000; total ₹15,000; “Money conserved!”

## Day 7 — Week 1 Review

Answer without looking:
1. Why does `t.run()` not start a new thread? **It's an ordinary method call.**
2. Why can `count++` lose updates? **Read-modify-write is not atomic.**
3. Why must synchronized callers use the same lock? **Different locks do not exclude each other.**
4. What does `volatile` fix? **Visibility/ordering, not compound atomicity.**
5. Does `sleep()` release a lock? **No.**
6. Does `join()` fix a race? **No; it waits for completion and provides visibility after completion.**

---

# Week 2: Locks, Deadlocks, Executors

## Day 8 — `ReentrantLock`, `finally`, and `tryLock()`

`ReentrantLock` is an explicit lock with features not directly offered by `synchronized`: immediate `tryLock()`, timed `tryLock(timeout, unit)`, and interruptible acquisition. **Always release a successfully acquired lock in `finally`.**

**Reentrant** means a thread holding a lock may acquire it again. Its hold count increments on each acquisition; the lock is fully released only after matching unlocks. Java intrinsic locks are also reentrant. This matters when one lock-protected method calls another using the same lock.

### Main.java: safe counter and timed attempt
```java
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
class Counter {
    private int count;
    private final ReentrantLock lock = new ReentrantLock();
    void increment() {
        lock.lock();
        try { count++; }
        finally { lock.unlock(); }
    }
    int getCount() {
        lock.lock();
        try { return count; }
        finally { lock.unlock(); }
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        Runnable task = () -> {
            for (int i = 0; i < 100_000; i++) counter.increment();
        };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start(); a.join(); b.join();
        System.out.println("Count: " + counter.getCount());

        ReentrantLock lock = new ReentrantLock();
        lock.lock(); // main holds it
        Thread waiter = new Thread(() -> {
            try {
                if (lock.tryLock(100, TimeUnit.MILLISECONDS)) {
                    try { System.out.println("Acquired"); }
                    finally { lock.unlock(); }
                } else System.out.println("Busy after timeout");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        waiter.start();
        waiter.join(); // main deliberately holds lock during waiter's attempt
        lock.unlock();
    }
}
```
`lock()` waits for acquisition; `tryLock()` returns immediately; timed `tryLock()` waits **at most** the timeout, returning early if the lock becomes available.

## Day 9 — Deadlocks

**Deadlock:** threads wait in a circular dependency and cannot make progress. Classic necessary conditions: **mutual exclusion, hold-and-wait, no preemption, circular wait**.

Example: Thread 1 holds A and wants B; Thread 2 holds B and wants A. Opposite ordering makes deadlock **possible**, not guaranteed. Consistent global lock order removes this particular circular wait.

### Main.java: safe, intentional deadlock demonstration
```java
import java.util.concurrent.CountDownLatch;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Object a = new Object(), b = new Object();
        CountDownLatch bothHoldingFirst = new CountDownLatch(2);
        Thread t1 = new Thread(() -> {
            synchronized (a) {
                bothHoldingFirst.countDown();
                try { bothHoldingFirst.await(); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); return;
                }
                synchronized (b) { System.out.println("T1 finished"); }
            }
        }, "T1");
        Thread t2 = new Thread(() -> {
            synchronized (b) {
                bothHoldingFirst.countDown();
                try { bothHoldingFirst.await(); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); return;
                }
                synchronized (a) { System.out.println("T2 finished"); }
            }
        }, "T2");
        t1.setDaemon(true); t2.setDaemon(true); // demo exits despite deadlock
        t1.start(); t2.start();
        t1.join(1500); t2.join(1500);
        System.out.println("Likely deadlocked: " + (t1.isAlive() && t2.isAlive()));
    }
}
```
**Fix:** Have both threads acquire A then B; remove the latch barrier because it intentionally makes both hold different first locks. `Thread.sleep()` does not release monitors. `isAlive()` alone does not diagnose deadlock in real systems; use thread dumps or `ThreadMXBean`.

## Day 10 — `wait()`, `notify()`, `notifyAll()`

Use these for condition-based coordination with an object's intrinsic monitor:
- `wait()` releases **that object's** monitor and waits; on wakeup it must reacquire the monitor before returning.
- `notify()` wakes one waiter; `notifyAll()` wakes all waiters on that object, but they reacquire the lock one at a time.
- Both must be called while holding that object's monitor, otherwise `IllegalMonitorStateException`.
- Always use `while (conditionNotMet) wait()`, not `if`, because another consumer may take the item first and spurious wakeups are allowed.

### Main.java: one-slot buffer
```java
class Buffer {
    private int item;
    private boolean full;
    synchronized void put(int value) throws InterruptedException {
        while (full) wait();
        item = value;
        full = true;
        notifyAll();
    }
    synchronized int take() throws InterruptedException {
        while (!full) wait();
        int result = item;
        full = false;
        notifyAll();
        return result;
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Buffer buffer = new Buffer();
        Thread producer = new Thread(() -> {
            try { for (int i = 1; i <= 5; i++) buffer.put(i); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++)
                    System.out.println("Consumed " + buffer.take());
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        producer.start(); consumer.start();
        producer.join(); consumer.join();
    }
}
```
**Prefer `BlockingQueue` in production** for ordinary producer-consumer flows.

## Day 11 — `Callable`, `Future`, `ExecutionException`

`Runnable.run()` returns `void`, although it can still use local variables or store data in fields. `Callable<V>.call()` returns a `V` and may declare checked exceptions. A `Thread` constructor accepts `Runnable`, not `Callable`; an `ExecutorService` can submit a `Callable` and return `Future<V>`.

- `future.get()` waits if needed, returns the result, or throws `ExecutionException` for a failed task.
- `e.getCause()` accesses the original exception.
- `future.isDone()` is true for success, failure, or cancellation.

### Main.java
```java
import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<Integer> good = pool.submit(() -> 42);
            Future<Integer> bad = pool.submit(() -> {
                throw new RuntimeException("Payment failed");
            });
            try { System.out.println("Result: " + good.get()); }
            catch (ExecutionException e) { System.out.println(e.getCause()); }
            try { System.out.println(bad.get()); }
            catch (ExecutionException e) { System.out.println("Cause: " + e.getCause()); }
        } finally { pool.shutdown(); }
    }
}
```
**Trace:** main submits → pool worker calls `call()` → `Future` records result/failure → main retrieves it through `get()`.

## Day 12 — ExecutorService Lifecycle

An executor separates **task submission** from **thread management**. A fixed pool of 4 runs up to 4 tasks at once; accepted tasks beyond capacity wait in a queue. A single-thread executor executes one task at a time. A cached pool can grow significantly under load.

- `execute(Runnable)`: submit work, returns `void`.
- `submit(Runnable/Callable)`: returns a `Future`.
- `shutdown()`: stop accepting new tasks; finish accepted tasks.
- `awaitTermination(timeout, unit)`: wait up to timeout after shutdown; returns `true` if terminated, otherwise `false`. **It does not cancel work.**
- `shutdownNow()`: attempt interruption and return tasks that had not started; cannot forcibly stop uncooperative tasks.

### Main.java: 20 tasks, four workers
```java
import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        for (int i = 1; i <= 20; i++) {
            final int id = i;
            pool.execute(() -> {
                try {
                    Thread.sleep(500);
                    System.out.println("Done " + id + " on " +
                            Thread.currentThread().getName());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        pool.shutdown();
        if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
            System.out.println("Timed out; requesting cancellation");
            pool.shutdownNow();
        }
    }
}
```
20 tasks × 0.5 s ÷ 4 workers ≈ **2.5 seconds**, assuming full overlap and little overhead.

## Day 13 — Manual Threads vs Thread Pools

**Manual platform threads:** straightforward for a few tasks, but thousands of threads consume stacks, scheduling time, and operating-system resources. **Thread pools:** reuse a bounded number of workers and limit concurrent execution. Pools are not always faster: for many blocking tasks, an undersized pool can be slower. CPU cores, I/O waiting, memory, queueing, and overhead matter.

### Main.java: simple comparison (not a benchmark)
```java
import java.util.concurrent.*;
public class Main {
    static void work() {
        long sum = 0;
        for (int i = 0; i < 1000; i++) sum += i;
        if (sum < 0) System.out.println(sum);
    }
    public static void main(String[] args) throws InterruptedException {
        final int tasks = 1000;
        long start = System.nanoTime();
        Thread[] threads = new Thread[tasks];
        for (int i = 0; i < tasks; i++) {
            threads[i] = new Thread(Main::work);
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("Manual ms: " + (System.nanoTime() - start) / 1e6);

        start = System.nanoTime();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int i = 0; i < tasks; i++) pool.execute(Main::work);
        pool.shutdown();
        if (!pool.awaitTermination(60, TimeUnit.SECONDS)) pool.shutdownNow();
        System.out.println("Pool ms: " + (System.nanoTime() - start) / 1e6);
    }
}
```
**Your observed run:** manual threads **142.3332 ms**; pool of 8 **30.6858 ms** (about **4.64×** faster in that run). This is **not** proof pools always win. JVM warm-up, dead-code optimization, and tiny tasks distort measurements; use **JMH** for serious Java microbenchmarks.

## Day 14 — Exceptions in Executor Tasks

An exception in a worker is **not** automatically caught by a `try/catch` around `execute()` or `submit()` in main.

- `execute()`: an uncaught `RuntimeException` can reach the worker's uncaught exception handler (often a stack trace). Catch/log inside the task when appropriate.
- `submit()`: a task failure is captured in the returned `Future`; `future.get()` throws `ExecutionException` with the original cause. If nobody observes the Future, the failure may be unnoticed.

### Main.java
```java
import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            pool.execute(() -> {
                try { throw new RuntimeException("execute failed"); }
                catch (RuntimeException e) {
                    System.out.println("execute logged: " + e.getMessage());
                }
            });
            Future<?> f = pool.submit(() -> {
                throw new RuntimeException("submit failed");
            });
            try { f.get(); }
            catch (ExecutionException e) {
                System.out.println("submit cause: " + e.getCause());
            }
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) pool.shutdownNow();
        }
    }
}
```

---

# Week 3: Concurrent Collections, Async Pipelines, Design

## Day 15 — BlockingQueue Producer–Consumer

`BlockingQueue` provides thread-safe transfer between producers and consumers. `put()` waits when a bounded queue is full; `take()` waits when empty. Unlike a shared list, each successful `take()` removes an item for one consumer. **Exclusive removal does not by itself guarantee exactly-once successful business processing** if a consumer fails after taking an item.

### Main.java: 50 items, two consumers, two poison pills
```java
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> q = new ArrayBlockingQueue<>(10);
        AtomicInteger consumed = new AtomicInteger();
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 50; i++) q.put(i);
                q.put(-1); q.put(-1); // one stop marker per consumer
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        Runnable consumerTask = () -> {
            try {
                while (true) {
                    int value = q.take();
                    if (value == -1) break;
                    consumed.incrementAndGet();
                    System.out.println(Thread.currentThread().getName() + ": " + value);
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        };
        Thread a = new Thread(consumerTask, "Consumer-A");
        Thread b = new Thread(consumerTask, "Consumer-B");
        producer.start(); a.start(); b.start();
        producer.join(); a.join(); b.join();
        System.out.println("Consumed: " + consumed.get()); // 50
        System.out.println("Remaining: " + q.size());      // 0
    }
}
```
One poison pill would stop only one consumer; the other could remain blocked forever on `take()`.

## Day 16 — ConcurrentHashMap and Atomic Map Updates

Ordinary `HashMap` is not safe for concurrent structural updates without external coordination. `ConcurrentHashMap` supports concurrent operations, but `get()` followed by `put()` is **still a compound race**.

**Use** `map.merge(word, 1, Integer::sum)` for an atomic per-key count update. It inserts `1` for a missing key; otherwise it atomically combines the old value and 1. Different keys can often be updated concurrently.

### Main.java: word histogram
```java
import java.util.Map;
import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        String text = "Java Python Java Angular Python Java React Angular " +
                "Java React Python Java";
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        for (String word : text.split(" ")) {
            pool.execute(() -> counts.merge(word, 1, Integer::sum));
        }
        pool.shutdown();
        if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
            pool.shutdownNow();
            throw new IllegalStateException("Tasks incomplete");
        }
        for (Map.Entry<String, Integer> e : counts.entrySet())
            System.out.println(e.getKey() + " = " + e.getValue());
    }
}
```
Expected counts: **Java 5, Python 3, Angular 2, React 2**; iteration order is unspecified. Another useful atomic map operation is `computeIfAbsent()` for caches.

## Day 17 — CopyOnWriteArrayList

`CopyOnWriteArrayList` is a thread-safe list whose mutating operations copy its underlying array. Iterators use a **snapshot**: if another thread adds an element after an iterator is created, that existing iterator does not see the new element and does not throw `ConcurrentModificationException` due to the addition. A new iterator can see the update.

**Best fit:** many reads/iterations, rare writes (e.g., listener registrations). **Poor fit:** frequent additions/removals on large lists because copying costs CPU, allocations, and garbage collection.

### Main.java
```java
import java.util.concurrent.CopyOnWriteArrayList;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        CopyOnWriteArrayList<String> listeners = new CopyOnWriteArrayList<>();
        listeners.add("Email"); listeners.add("SMS"); listeners.add("Push");
        Thread reader = new Thread(() -> {
            for (String listener : listeners) {
                System.out.println("Reading " + listener);
                try { Thread.sleep(500); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); return;
                }
            }
        });
        Thread writer = new Thread(() -> {
            try { Thread.sleep(700); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            listeners.add("WhatsApp");
        });
        reader.start(); writer.start();
        reader.join(); writer.join();
        System.out.println("Final list: " + listeners);
    }
}
```

## Day 18 — CompletableFuture Basics

Traditional `Future.get()` blocks when the result isn't ready. `CompletableFuture` lets you **attach dependent stages** that execute when prior stages complete, avoiding manual blocking between stages.

- `supplyAsync(Supplier<T>)`: asynchronously produce a value.
- `thenApply(Function<T,U>)`: transform a completed result.
- `thenAccept(Consumer<T>)`: consume a result; returns `CompletableFuture<Void>`.
- `join()`: wait for completion and return the result; failures are typically wrapped in unchecked `CompletionException`.
- Without an explicit executor, `supplyAsync()` normally uses the common ForkJoinPool. Non-`Async` continuation stages are **not guaranteed** to execute on a new worker thread.

### Main.java
```java
import java.util.concurrent.CompletableFuture;
public class Main {
    public static void main(String[] args) {
        CompletableFuture<Void> pipeline = CompletableFuture
                .supplyAsync(() -> "hello")
                .thenApply(String::toUpperCase)
                .thenAccept(System.out::println);
        System.out.println("Main can do other work");
        pipeline.join(); // ensures HELLO is printed before exit
    }
}
```

## Day 19 — Combining Futures

- `thenCombine(other, fn)`: combine two **independent** future results.
- `thenCompose(fn)`: start a **dependent** async operation returning another future, flattening `CompletableFuture<CompletableFuture<T>>` into `CompletableFuture<T>`.
- `allOf(f1, f2, ...)`: a future completing when all supplied futures complete; retrieve individual results separately.
- `orTimeout(time, unit)`: complete exceptionally with timeout if still incomplete; it does **not** necessarily cancel the underlying task.

### Main.java
```java
import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) {
        CompletableFuture<Integer> a = CompletableFuture.supplyAsync(() -> 10);
        CompletableFuture<Integer> b = CompletableFuture.supplyAsync(() -> 20);
        CompletableFuture<Integer> sum = a.thenCombine(b, Integer::sum);
        System.out.println("Sum: " + sum.join()); // 30

        CompletableFuture<String> details = CompletableFuture
                .supplyAsync(() -> 101)
                .thenCompose(id -> CompletableFuture.supplyAsync(
                        () -> "Details for product " + id));
        CompletableFuture.allOf(sum, details).join();
        System.out.println(details.join());
    }
}
```
If independent tasks take 2, 3, and 4 seconds and start together with enough workers, `allOf(...).join()` takes approximately **4 seconds**, plus overhead, not 9.

## Day 20 — CompletableFuture Failure Handling

- `exceptionally(ex -> fallback)`: recover from an exceptional completion with a fallback.
- `handle((value, ex) -> ...)`: process both success and failure; exception is `null` on success.
- `orTimeout(...)`: produce a timeout failure if incomplete by deadline.
- Recovery applies to the **stage where attached**, not magically to every independent future.

### Main.java
```java
import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) {
        CompletableFuture<String> recovered = CompletableFuture
                .<String>supplyAsync(() -> {
                    throw new RuntimeException("Inventory unavailable");
                })
                .exceptionally(ex -> "Fallback inventory status");
        System.out.println(recovered.join());

        CompletableFuture<String> handled = CompletableFuture
                .supplyAsync(() -> "Laptop")
                .handle((value, error) ->
                        error == null ? value : "Fallback product");
        System.out.println(handled.join());

        CompletableFuture<String> slow = CompletableFuture
                .supplyAsync(() -> {
                    try { Thread.sleep(2000); }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(e);
                    }
                    return "Finished";
                })
                .orTimeout(1, TimeUnit.SECONDS)
                .exceptionally(ex -> "Timed out");
        System.out.println(slow.join());
    }
}
```

## Day 21 — Design Principles, Lambda Expressions, Cancellation

### Choose the design before the API

**Shared mutable state:** threads directly modify the same data. Protect compound operations with a common lock or appropriate atomic API. Examples: `AtomicInteger` progress counter; `ConcurrentHashMap` statuses.

**Message passing:** producer puts work into a `BlockingQueue`; consumers take separate items. This reduces some shared-state interference but does not automatically make mutable payloads safe.

**Thread confinement:** keep mutable variables local to each invocation/worker. Two threads running the same Runnable each get their own method-local `localCount`.

**Immutability:** an object whose state cannot change after construction avoids races on those fields; safe construction/publication still matters. `final` on a reference alone does not freeze a mutable referenced object.

### Lambda reminder
A lambda is a concise implementation of a **functional interface** (one abstract method). It **does not itself create a thread**.

```java
Runnable task = () -> System.out.println("Hello");
new Thread(task).start();
```

Equivalent conceptually to a class implementing `Runnable.run()`.

```java
Callable<Integer> task = () -> 42; // Callable.call() returns Integer
```

Parameters and body: `(a, b) -> a + b`. A lambda is simply a way to express behavior; the API receiving it decides how and where it runs.

### Main.java: thread-local variables and cooperative cancellation
```java
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Runnable localTask = () -> {
            int localCount = 0;
            for (int i = 0; i < 100; i++) localCount++;
            System.out.println(Thread.currentThread().getName() + ": " + localCount);
        };
        Thread a = new Thread(localTask, "A");
        Thread b = new Thread(localTask, "B");
        a.start(); b.start(); a.join(); b.join(); // each prints 100

        Thread sleeper = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(10_000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // restore flag
            }
            System.out.println("Stopped cooperatively");
        });
        sleeper.start();
        Thread.sleep(100);
        sleeper.interrupt();
        sleeper.join();
    }
}
```
**Interruption is a request, not forced termination.** `sleep()` throws `InterruptedException` when interrupted and clears the interrupt status; restore it when appropriate and exit/clean up. For an executor, request `shutdown()`, wait with `awaitTermination()`, and use `shutdownNow()` only when necessary, understanding that tasks must cooperate.

### Day 21 design exercise: report-processing simulator (preview only)
- **Main:** create a fixed pool of 4; submit 10 simulated reports; monitor and shut down.
- **Workers:** fetch → process → generate → update status; avoid unnecessary shared mutable data.
- **Progress:** `AtomicInteger completed`.
- **Status:** `ConcurrentHashMap<Integer, String>`.
- **Optional async pipeline:** `CompletableFuture` stages.
- **Cancellation:** respond to interrupts; do not swallow them.

The implementation and execution log for Days 22–28 belong in a **separate project Markdown file**, as requested.

---

# Quick Reference: Which Tool Should I Use?

| Need | Prefer | Watch out for |
|---|---|---|
| A simple worker | `Runnable` + `Thread` | Calling `run()` instead of `start()` |
| Shared counter | `AtomicInteger` or `synchronized` | `volatile count++` still races |
| Simple stop flag | `volatile boolean` | Doesn't cancel blocking operations by itself |
| Protect several related fields | Shared `synchronized` lock | Wrong lock / partial critical section |
| Timed lock attempt | `ReentrantLock.tryLock()` | Missing `unlock()` in `finally` |
| Prevent multi-lock deadlock | Global lock order | Opposite nested acquisition orders |
| Wait for thread completion | `Thread.join()` | Joining too early serializes work |
| Task result | `Callable` + `Future` | `get()` blocks and may throw `ExecutionException` |
| Reuse workers | `ExecutorService` | Unbounded queue, missing shutdown |
| Producer-consumer | `BlockingQueue` | Poison pill count, payload ownership |
| Shared keyword counts | `ConcurrentHashMap.merge()` | `get()` + `put()` isn't atomic together |
| Read-heavy listener list | `CopyOnWriteArrayList` | High cost of frequent writes |
| Async dependent pipeline | `CompletableFuture` | `join()` still blocks; thread selection varies |
| Recover async failures | `exceptionally()` / `handle()` | Recovery only where attached |

# Common Mistakes and Corrections

1. **“Two Runnable objects means no shared data.”** Wrong: they may both reference the same Counter.
2. **“One `synchronized` method makes an entire transfer atomic.”** Wrong: separate calls release locks between them unless the full operation is coordinated.
3. **“`volatile` fixes increments.”** Wrong: it gives visibility/ordering, not atomic compound updates.
4. **“`sleep()` releases locks.”** Wrong: it does not; `Object.wait()` releases the monitor it waits on.
5. **“`join()` starts or stops a worker.”** Wrong: it only waits for a target thread to finish.
6. **“`tryLock(5, SECONDS)` always waits five seconds.”** Wrong: five seconds is the maximum wait.
7. **“Every blocked thread is deadlocked.”** Wrong: ordinary lock waiting can resolve when the owner releases it.
8. **“`shutdownNow()` forcibly kills tasks.”** Wrong: it attempts interruption.
9. **“`awaitTermination(false)` means tasks stopped.”** Wrong: it means termination did not happen before timeout.
10. **“`submit()` exceptions always print automatically.”** Wrong: failures are recorded in the Future and may go unobserved.
11. **“ConcurrentHashMap makes every multi-step algorithm atomic.”** Wrong: use `merge`, `compute`, or external coordination for compound logic.
12. **“CopyOnWriteArrayList is ideal for frequent writes.”** Wrong: each mutation copies the array.
13. **“CompletableFuture always uses a new thread for each stage.”** Wrong: non-Async stages may run on the completing or attaching thread.
14. **“An interrupt kills a thread.”** Wrong: interruption is cooperative.

# Interview and Self-Assessment Questions (With Short Answers)

1. **Process vs thread?** A process is a running program; threads are execution paths within it, sharing process resources.
2. **`start()` vs `run()`?** `start()` starts a new thread; direct `run()` executes on caller.
3. **Race condition?** Correctness depends on interleaving of concurrent operations.
4. **Why isn't `counter++` atomic?** It involves read, modification, and write.
5. **How does `synchronized` work?** It acquires a shared monitor and provides mutual exclusion and visibility.
6. **`volatile` vs `synchronized`?** Visibility/ordering vs lock-based exclusion plus visibility.
7. **Does `sleep()` release a lock?** No.
8. **What does `join()` guarantee?** Completion wait and visibility of completed thread actions.
9. **What is reentrancy?** A lock owner can acquire the same lock again; acquisitions must be matched by releases.
10. **What causes deadlock?** A circular wait for resources held by participating threads.
11. **Why `while` around `wait()`?** Recheck conditions after notifications and spurious wakeups.
12. **Callable vs Runnable?** Callable returns a result and can declare checked exceptions; Runnable.run returns void.
13. **`Future.get()`?** Blocks if needed, returns result, or reports failure through ExecutionException.
14. **`shutdown()` vs `shutdownNow()`?** Orderly finish vs attempt interruption and drain pending tasks.
15. **Why a pool?** Reuse workers and control concurrency/resources.
16. **`execute()` vs `submit()` failures?** Uncaught worker exception vs Future-recorded failure.
17. **Why BlockingQueue?** Built-in safe producer-consumer coordination.
18. **Why `merge()`?** Atomic per-key update rather than racing `get()` and `put()`.
19. **Why CopyOnWriteArrayList?** Snapshot iteration for frequent reads and rare writes.
20. **`thenApply` vs `thenCompose`?** Transform ordinary result vs flatten future-returning next step.
21. **`thenCombine` vs `allOf`?** Combine two results vs await completion of multiple futures.
22. **How to stop a worker?** Request interruption, handle InterruptedException, clean up and exit cooperatively.

# Practical Mastery Checklist

Tick only after you can **explain and demonstrate** each item:

- [ ] Start workers with `Runnable` and distinguish `start()`/`run()`.
- [ ] Reproduce a lost update and fix it with synchronization.
- [ ] Explain `volatile` visibility without claiming it fixes `count++`.
- [ ] Use `sleep()` and `join()` with correct timing reasoning.
- [ ] Preserve a bank transfer invariant with ordered locks.
- [ ] Use `ReentrantLock`, `finally`, and timed `tryLock()`.
- [ ] Explain/reproduce/fix a deadlock.
- [ ] Implement a bounded buffer with `wait()` and `notifyAll()`.
- [ ] Submit `Callable` tasks, retrieve `Future` results, and inspect failures.
- [ ] Shut down an executor and handle termination timeout.
- [ ] Compare manual threads with a pool without overgeneralizing timings.
- [ ] Use `BlockingQueue` with one poison pill per consumer.
- [ ] Update a `ConcurrentHashMap` using `merge()`.
- [ ] Explain CopyOnWriteArrayList snapshot behavior and write cost.
- [ ] Chain and combine CompletableFuture stages; recover failures.
- [ ] Explain confinement, immutability, and cooperative interruption.
- [ ] Complete and document a concurrency mini-project (Days 22–28).

# Official Java References (JDK 17)

- [Oracle Concurrency Tutorial](https://docs.oracle.com/javase/tutorial/essential/concurrency/index.html)
- [Thread](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.html)
- [Runnable](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Runnable.html)
- [ReentrantLock](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/locks/ReentrantLock.html)
- [ExecutorService](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ExecutorService.html)
- [Future](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Future.html)
- [BlockingQueue](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/BlockingQueue.html)
- [ConcurrentHashMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)
- [CompletableFuture](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CompletableFuture.html)
- [AtomicInteger](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/atomic/AtomicInteger.html)

---

**End of Days 1–21 notes.** Keep the Days 22–28 project requirements, code changes, execution outputs, test observations, and final thread model in your separate project Markdown file.
