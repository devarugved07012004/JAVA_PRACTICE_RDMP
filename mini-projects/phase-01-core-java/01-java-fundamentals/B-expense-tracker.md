# Mini-Project B — Personal Expense Tracker (In-Memory)

**Phase:** 1 Core Java  
**Topic:** [../../phase-01-core-java/01-java-fundamentals.md](../../phase-01-core-java/01-java-fundamentals.md)  
**Code folder suggestion:** `projects/phase-01/01-java-fundamentals/expense-tracker/`  
**Time:** ~6–8 hours at 1 hr/day  

## Goal

Build a console expense tracker that **adds**, **lists**, and **totals** expenses (overall and by category) using arrays (or parallel arrays). Persist nothing—session only. Focus on clean methods and a readable menu; no giant `main`.

## Prerequisites

- [x] Mini-project A recommended (menu + validation habits)
- [x] Arrays, methods, loops, `Scanner`, packages from topic Weeks 2–3



## Learn (open before coding)

- [Arrays](https://docs.oracle.com/javase/tutorial/java/nutsandbolts/arrays.html)
- [Defining Methods](https://docs.oracle.com/javase/tutorial/java/javaOO/methods.html)
- [for Statement](https://docs.oracle.com/javase/tutorial/java/nutsandbolts/for.html)
- `Scanner` [API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Scanner.html)
- [Packages](https://docs.oracle.com/javase/tutorial/java/package/index.html)
- [switch Statement](https://docs.oracle.com/javase/tutorial/java/nutsandbolts/switch.html)



## Project layout

```text
expense-tracker/
  README.md
  src/
    expenses/
      Main.java
      ExpenseStore.java
      Menu.java
      InputHelper.java
```



## Build steps



### Step 1 — Package & fixed-capacity store

- [x] Create package `expenses` under `src/`
- [x] Decide capacity (e.g. max 100 expenses) with parallel arrays:
  - `String[] categories`, `double[] amounts`, `String[] notes`, `int count`
- [x] Or a single class `Expense` later—**for this topic prefer arrays / parallel arrays**
- [x] Stub `Main` that prints package name and exits
- [x] Compile/run:
  ```bash
  javac -d out src/expenses/*.java
  java -cp out expenses.Main
  ```

- **Done when:** Project compiles; arrays declared with a clear `count`.



### Step 2 — Add expense

- [x] Implement `addExpense(category, amount, note)` that writes at index `count` then increments
- [x] Reject add when `count == capacity` with a clear message
- [x] Reject blank category; reject amount ≤ 0
- [x] Wire menu option “Add expense”

- **Done when:** You can add 2–3 expenses and they occupy consecutive slots.



### Step 3 — List expenses

- [x] Implement `listExpenses()` printing index, category, amount, note for `0..count-1`
- [x] Format amounts consistently (e.g. 2 decimals)
- [x] If `count == 0`, print “No expenses yet”

- **Done when:** List matches what you added, in order.



### Step 4 — Grand total

- [x] Implement `double totalAll()` summing `amounts[0..count)`
- [x] Menu option “Show total”
- [x] Verify with a hand-calculated example (e.g. 10.50 + 3.25 = 13.75)

- **Done when:** Printed total matches sum of listed amounts.



### Step 5 — Total by category

- [x] Implement `double totalByCategory(String category)` (case-insensitive match with `equalsIgnoreCase`)
- [x] Menu: prompt for category → print total (0 if none)
- [x] Optional stretch: print a breakdown for each distinct category found so far

- **Done when:** Food vs Transport totals differ correctly on sample data.



### Step 6 — Input helpers & menu shell

- [x] Extract `InputHelper` for safe int/double/line reads
- [x] Put menu loop in `Menu` or methods on `Main`—keep `main` thin
- [x] Options: Add / List / Total / Total by category / Quit

- **Done when:** Bad numbers re-prompt; quit exits cleanly.



### Step 7 — Sample seed for demos

- [x] Optional `seedSampleData()` called once at start (or menu “Load samples”)
- [x] Seed ≥5 expenses across ≥3 categories
- [x] Document sample categories in README

- **Done when:** Fresh run can demo totals without typing everything.



### Step 8 — Harden edge cases

- [x] Trim whitespace on category/note
- [x] Decide: store money as `double` for learning, note in README that real apps use cents/`BigDecimal`
- [x] Prevent array overflow message from being cryptic
- [x] Full walkthrough; fix crashes

- **Done when:** Empty store, full store, and bad input all behave calmly.



## Definition of Done

- [x] Add / list / grand total / total-by-category work
- [x] Capacity limit handled
- [x] No persistence required; session-only is fine
- [x] Methods are clear; `main` is not a wall of logic
- [x] README with compile/run + sample session



## Demo script

1. Add: Food / 12.50 / “lunch”
2. Add: Transport / 40 / “metro card”
3. Add: Food / 5.25 / “coffee”
4. List → three rows
5. Total → `57.75`
6. Total by category `Food` → `17.75`
7. Quit



## Common mistakes


| Mistake                                       | Fix                                     |
| --------------------------------------------- | --------------------------------------- |
| Forgetting to increment `count`               | Increment only after a successful write |
| Looping to `array.length` instead of `count`  | Always use `count` as live size         |
| Using `==` for category strings               | Use `equals` / `equalsIgnoreCase`       |
| Mixing money as int and double inconsistently | Pick one; format on print               |
| Giant `main`                                  | Extract store + menu methods            |




## After this

Optional stretch: [C — Text Analyzer](C-text-analyzer.md) · Or start [02-oops.md](../../phase-01-core-java/02-oops.md) when fundamentals checklist ≥90%