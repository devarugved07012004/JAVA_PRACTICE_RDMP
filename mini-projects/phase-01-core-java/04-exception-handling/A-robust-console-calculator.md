# Mini-Project A — Robust Console Calculator

**Phase:** 1 Core Java  
**Topic:** [../../phase-01-core-java/04-exception-handling.md](../../phase-01-core-java/04-exception-handling.md)  
**Code folder suggestion:** `projects/phase-01/04-exception-handling/robust-calculator/`  
**Time:** ~6–8 hours at 1 hr/day  

## Goal

Menu-driven calculator where **invalid input never crashes** the app. Domain errors (e.g. divide by zero) become clear messages. Separate `Calculator` (throws) from `ConsoleApp` (catches/displays).

## Prerequisites

- [x] try/catch/finally, throw, custom exceptions basics
- [x] Clean methods and packages from earlier phases

## Learn (open before coding)

- [Exceptions trail](https://docs.oracle.com/javase/tutorial/essential/exceptions/index.html)
- [Catching and Handling](https://docs.oracle.com/javase/tutorial/essential/exceptions/handling.html)
- [How to Throw Exceptions](https://docs.oracle.com/javase/tutorial/essential/exceptions/throwing.html)
- [Creating Exception Classes](https://docs.oracle.com/javase/tutorial/essential/exceptions/creating.html)
- [The catch Blocks](https://docs.oracle.com/javase/tutorial/essential/exceptions/catch.html)

## Project layout

```text
robust-calculator/
  README.md
  src/
    com/learn/calc/
      app/ConsoleApp.java
      app/Main.java
      engine/Calculator.java
      engine/Operation.java
      exception/InvalidInputException.java
      exception/CalculationException.java
```

## Build steps

### Step 1 — Custom exceptions

- [x] `InvalidInputException` (checked or unchecked—pick one style and stick to it)
- [x] `CalculationException` for domain math errors (divide by zero, etc.)
- [x] Meaningful messages in constructors
- [x] Compile exception classes alone first

- **Done when:** You can `throw new CalculationException("divide by zero")` in a tiny test main.

### Step 2 — `Calculator` that throws

- [x] Methods: `add`, `subtract`, `multiply`, `divide(a,b)`
- [x] `divide`: if `b == 0` throw `CalculationException` (do **not** return a magic number)
- [x] No console printing inside `Calculator`
- [x] Compile:
  ```bash
  javac -d out src/com/learn/calc/exception/*.java src/com/learn/calc/engine/*.java
  ```

- **Done when:** Unit-style main calling divide(1,0) throws as expected.

### Step 3 — Parse helpers that throw

- [x] `parseDouble(String)` → throws `InvalidInputException` on blank/non-numeric
- [x] Optional: `parseOperation(String)` for `+ - * /`
- [x] Keep parsing out of raw `Scanner.nextDouble` crash path

- **Done when:** `"abc"` yields your exception, not uncaught `NumberFormatException` at UI boundary (wrap/translate).

### Step 4 — Console loop catches

- [x] `ConsoleApp` menu: choose op → read two numbers → call Calculator → print result
- [x] `catch (InvalidInputException | CalculationException ex)` print `ex.getMessage()` and continue
- [x] Never empty `catch`
- [x] Quit option

- **Done when:** Bad input and /0 show messages; loop continues.

### Step 5 — Multi-catch / specific order

- [x] Demonstrate specific catches before broader ones if you use a hierarchy
- [x] Optionally catch `Exception` only as last resort logging “unexpected” (still message user)

- **Done when:** You can explain catch order in README one-liner.

### Step 6 — Extra operations (optional but good)

- [x] `%` modulo with zero divisor guard
- [x] Power / sqrt with domain checks (sqrt of negative → CalculationException)
- [x] Same throw/catch pattern

- **Done when:** ≥1 extra op follows the same architecture.

### Step 7 — No logic leak into UI

- [x] Grep/self-check: no `a/b` division in `ConsoleApp`
- [x] All math in `Calculator`
- [x] README documents the separation rule

- **Done when:** Architecture rule holds.

### Step 8 — Demo hardening pass

- [x] Script: valid add, divide by zero, garbage input, quit
- [x] Ensure JVM doesn’t dump stack to user for expected errors (stack OK for unexpected if you choose—document)
- [x] Compile full app:
  ```bash
  javac -d out src/com/learn/calc/**/*.java
  java -cp out com.learn.calc.app.Main
  ```

- **Done when:** Demo script passes cleanly.

## Definition of Done

- [x] Calculator throws; Console catches/displays
- [x] Invalid input never kills the process
- [x] Divide-by-zero is a clear domain message
- [x] No empty catch blocks
- [x] README + demo verified

## Demo script

1. Add `2` + `3` → `5`
2. Divide `8` / `0` → friendly error
3. Enter `nope` as a number → friendly error; menu returns
4. Multiply `4` * `5` → `20`
5. Quit

## Common mistakes

| Mistake | Fix |
|--------|-----|
| Catching and ignoring | Always message or rethrow |
| Returning `Double.NaN` for errors | Throw domain exception |
| Printing inside Calculator | UI layer only |
| Catching `Exception` too early | Catch specific types first |
| Letting `nextDouble` crash | Parse strings; translate to InvalidInput |

## After this

Next: [B — Library Service Hardening](B-library-service-hardening.md) · Topic: [04-exception-handling.md](../../phase-01-core-java/04-exception-handling.md)
