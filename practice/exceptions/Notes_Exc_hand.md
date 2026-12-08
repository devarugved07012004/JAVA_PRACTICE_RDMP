# Java Exception Handling Notes (Days 1–14)

---

# 1. What is Exception Handling?

Exception Handling is a mechanism used to handle runtime problems gracefully without abruptly terminating the application.

Purpose:

- Detect errors
- Handle failures gracefully
- Prevent application crashes
- Maintain consistent program state
- Provide meaningful feedback to users

Example:

```java
try {
    int result = 10 / 0;
}
catch (ArithmeticException e) {
    System.out.println("Cannot divide by zero");
}
```

---

# 2. What is an Exception?

An Exception is an object that represents an abnormal condition during program execution.

Examples:

- Invalid input
- Missing file
- Network failure
- Database failure
- Division by zero

Normal Flow:

```text
Program Runs
     ↓
Exception Occurs
     ↓
Exception Object Created
     ↓
Exception Thrown
     ↓
Exception Caught
     ↓
Program Continues
```

---

# 3. Exception Hierarchy

```text
Object
  │
  └── Throwable
         │
         ├── Error
         │
         └── Exception
                │
                └── RuntimeException
```

---

# 4. Throwable

Top-most class for everything that can be thrown.

Examples:

```java
IOException
ArithmeticException
OutOfMemoryError
```

All inherit from:

```java
Throwable
```

---

# 5. Error

Represents JVM or system-level failures.

Examples:

```java
OutOfMemoryError
StackOverflowError
VirtualMachineError
```

Characteristics:

- Serious failures
- Usually unrecoverable
- Should not be caught in normal applications

Example:

```java
while(true) {
    list.add(new int[1000000]);
}
```

May result in:

```java
OutOfMemoryError
```

---

# 6. Exception

Represents application-level failures that can be handled.

Examples:

```java
IOException
SQLException
FileNotFoundException
```

Applications are expected to recover from these.

---

# 7. RuntimeException

Special type of Exception.

Represents programming mistakes and invalid input.

Examples:

```java
NullPointerException
ArithmeticException
IllegalArgumentException
NumberFormatException
IndexOutOfBoundsException
```

---

# 8. Checked vs Unchecked Exceptions

## Checked Exceptions

Compiler forces handling.

Examples:

```java
IOException
SQLException
InterruptedException
FileNotFoundException
```

Must:

```java
catch(...)
```

or

```java
throws ...
```

---

## Unchecked Exceptions

Compiler does not force handling.

Examples:

```java
ArithmeticException
NullPointerException
NumberFormatException
IllegalArgumentException
IndexOutOfBoundsException
```

---

## Golden Rule

```text
RuntimeException and its children
        = Unchecked

Exception children excluding RuntimeException
        = Checked
```

---

# 9. try Block

Code that may throw an exception is placed inside a try block.

Example:

```java
try {
    int x = 10 / 0;
}
```

---

# 10. catch Block

Handles an exception.

Example:

```java
catch (ArithmeticException e) {
    System.out.println("Cannot divide by zero");
}
```

---

# 11. Stack Trace

Shows:

- Exception type
- Line number
- Method call sequence

Example:

```text
at Test.c(Test.java:5)
at Test.b(Test.java:9)
at Test.a(Test.java:13)
at Test.main(Test.java:17)
```

Read from top to bottom.

The first line usually indicates where the problem occurred.

---

# 12. Common Runtime Exceptions

## ArithmeticException

Occurs during invalid arithmetic operations.

Example:

```java
10 / 0
```

---

## NullPointerException

Occurs when accessing a null reference.

Example:

```java
String name = null;
name.length();
```

---

## NumberFormatException

Occurs when converting invalid text into a number.

Example:

```java
Integer.parseInt("abc");
```

---

## IndexOutOfBoundsException

Occurs when accessing an invalid index.

Example:

```java
list.get(100);
```

---

## IllegalArgumentException

Occurs when invalid arguments are passed.

Example:

```java
setAge(-5);
```

---

# 13. finally Block

Executes after try/catch.

Mostly used for cleanup.

Example:

```java
try {
    return 10;
}
finally {
    System.out.println("Cleanup");
}
```

Output:

```text
Cleanup
10
```

---

## finally Executes When

- No exception occurs
- Exception occurs
- Exception is caught
- Return statement executes

---

## finally May Not Execute

Rare situations:

```text
System.exit()
JVM crash
Power failure
Process kill
```

---

# 14. throw Keyword

Used to manually create and signal an exception.

Example:

```java
throw new IllegalArgumentException(
        "Invalid age");
```

---

## Why Use throw?

To enforce business rules.

Examples:

```text
Invalid age
Invalid email
Negative salary
Missing title
```

---

# 15. Validation

Validation checks whether input satisfies business rules.

Example:

```java
if (age < 0) {
    throw new IllegalArgumentException(
            "Age cannot be negative");
}
```

---

# 16. Fail Fast Principle

Detect invalid data early.

Bad:

```text
Allow invalid input to continue.
```

Good:

```text
Detect issue immediately.
Throw exception.
Stop processing.
```

---

# 17. throw vs catch

## throw

Signals a problem.

```java
throw new IllegalArgumentException(...);
```

---

## catch

Handles a problem.

```java
catch (IllegalArgumentException e)
```

---

Memory Trick:

```text
throw = send

catch = receive
```

---

# 18. throws Keyword

Declares that a method may throw a checked exception.

Example:

```java
void readFile()
        throws IOException
```

Meaning:

```text
This method may fail with IOException.
```

---

# 19. throw vs throws

## throw

Actually creates and throws an exception.

```java
throw new IOException();
```

---

## throws

Declares possibility.

```java
throws IOException
```

---

Memory Trick:

```text
throw = action

throws = warning
```

---

# 20. Propagation

Passing exception responsibility to caller.

Example:

```java
readFile()
    throws IOException
```

Caller must decide what to do.

---

# 21. Handling vs Propagation

## Handling

```java
try {
}
catch(...) {
}
```

Method deals with exception itself.

---

## Propagation

```java
throws IOException
```

Caller deals with exception.

---

## Handle When

You know how to recover.

Examples:

```text
Retry
Default value
User re-input
Alternative option
```

---

## Propagate When

Method cannot decide recovery strategy.

Let higher layers decide.

---

# 22. Empty Catch Block

Never do this:

```java
catch(Exception e) {
}
```

This is called:

```text
Swallowing Exceptions
```

Problems:

- Failures disappear
- Difficult debugging
- Hidden bugs

---

# 23. Multiple Catch Blocks

Handle different exceptions differently.

Example:

```java
catch(NumberFormatException e) {
}

catch(ArithmeticException e) {
}
```

---

# 24. Multi-Catch

Handle multiple exceptions with same logic.

Example:

```java
catch(NumberFormatException |
      ArithmeticException e) {
}
```

---

# 25. Catch Order

Always:

```text
Specific → General
```

Correct:

```java
catch(NumberFormatException e)
catch(Exception e)
```

Wrong:

```java
catch(Exception e)
catch(NumberFormatException e)
```

---

# 26. Unreachable Catch Block

Occurs when parent exception is caught before child exception.

Example:

```java
catch(Exception e)
catch(NumberFormatException e)
```

Compiler Error:

```text
Unreachable catch block
```

---

# 27. Custom Exceptions

User-defined exception classes.

Useful for domain/business failures.

Examples:

```java
BookNotFoundException
LibraryException
ValidationException
InsufficientFundsException
```

---

# 28. Checked Custom Exception

Extends:

```java
Exception
```

Example:

```java
class LibraryException
        extends Exception {
}
```

Compiler forces handling.

---

# 29. Unchecked Custom Exception

Extends:

```java
RuntimeException
```

Example:

```java
class NotFoundException
        extends RuntimeException {
}
```

Compiler does not force handling.

---

# 30. super(message)

Passes message to parent exception class.

Example:

```java
public LibraryException(String message) {
    super(message);
}
```

---

# 31. Exception Wrapping

Converting one exception into another while preserving original cause.

Example:

```java
catch(IOException e) {

    throw new LibraryException(
            "Catalog load failed",
            e);
}
```

---

# 32. Cause

Original exception that triggered another exception.

```text
LibraryException
      ↓
caused by
      ↓
IOException
```

---

# 33. Exception Translation

Converting low-level exceptions into domain exceptions.

Example:

```text
IOException
      ↓
LibraryException

SQLException
      ↓
RepositoryException
```

---

# 34. getCause()

Returns original exception.

Example:

```java
e.getCause();
```

---

# 35. Why Wrap Exceptions?

Benefits:

- Hide implementation details
- Preserve debugging information
- Use domain language
- Keep layers independent

---

# 36. Try-With-Resources

Introduced in Java 7.

Automatically closes resources.

Syntax:

```java
try(Resource r = ...) {

}
```

---

# 37. What is a Resource?

An object that must be closed after use.

Examples:

```java
BufferedReader
Scanner
FileReader
Connection
Socket
InputStream
OutputStream
```

---

# 38. AutoCloseable

Interface allowing automatic closing.

```java
AutoCloseable
```

Contains:

```java
close()
```

---

# 39. Advantages of Try-With-Resources

- Less code
- Automatic cleanup
- Prevents resource leaks
- Safer than finally
- Easier to read

---

# 40. Resource Leak

Occurs when resources remain open.

Examples:

```text
Open file never closed
Database connection never closed
Socket never closed
```

---

# 41. Professional Error-Handling Guidelines

## Rule 1

Use meaningful exception messages.

Bad:

```text
Wrong
```

Good:

```text
Age must be between 0 and 150
```

---

## Rule 2

Catch specific exceptions whenever possible.

Prefer:

```java
catch(IOException e)
```

instead of:

```java
catch(Exception e)
```

---

## Rule 3

Never use empty catch blocks.

---

## Rule 4

Don't use exceptions for normal flow control.

Bad:

```java
try {
}
catch(Exception e) {
}
```

to make decisions.

Use conditionals instead.

---

## Rule 5

Prefer try-with-resources over finally for resource cleanup.

---

## Rule 6

Preserve causes while wrapping exceptions.

```java
new LibraryException(
    "Failed",
    cause);
```

---

## Rule 7

Use custom exceptions for business rules.

Examples:

```java
InsufficientFundsException
OrderException
BookNotFoundException
```

---

## Rule 8

Handle exceptions at the boundary.

Typical architecture:

```text
UI Layer
     ↓ catch

Service Layer
     ↓ throw

Repository Layer
     ↓ throw
```

---

# 42. Interview Quick Revision

What is Exception Handling?

> Mechanism to detect and handle runtime failures gracefully.

---

Difference between Error and Exception?

> Errors are serious JVM failures. Exceptions are application-level failures.

---

Difference between Checked and Unchecked?

> Checked exceptions must be handled or declared. Unchecked exceptions do not require compiler-enforced handling.

---

Difference between throw and throws?

> throw creates and signals an exception.
> throws declares a possible exception.

---

What is finally?

> Cleanup block that runs after try/catch.

---

What is propagation?

> Passing exception responsibility to the caller.

---

What is exception wrapping?

> Converting one exception into another while preserving the original cause.

---

What is try-with-resources?

> Automatic resource management using AutoCloseable.

---

# 43. Top 5 Runtime Exceptions to Remember

```java
NullPointerException
NumberFormatException
ArithmeticException
IndexOutOfBoundsException
IllegalArgumentException
```

---

# 44. Top 5 Checked Exceptions to Remember

```java
IOException
FileNotFoundException
SQLException
InterruptedException
ParseException
```

---

# 45. Final Mastery Checklist

✅ Explains exception hierarchy

✅ Distinguishes Error and Exception

✅ Distinguishes checked and unchecked exceptions

✅ Reads stack traces

✅ Uses try/catch/finally correctly

✅ Uses throw and throws correctly

✅ Understands propagation vs handling

✅ Writes custom checked exceptions

✅ Writes custom unchecked exceptions

✅ Uses exception wrapping and causes

✅ Uses multi-catch

✅ Understands catch order

✅ Uses try-with-resources

✅ Avoids empty catches

✅ Uses meaningful validation messages

✅ Ready for Multithreading