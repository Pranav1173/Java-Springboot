# Exception Handling (Java)

## Table of Contents

1. [What Is an Exception](#1-what-is-an-exception)
2. [try-catch Block](#2-try-catch-block)
3. [Multiple catch Blocks](#3-multiple-catch-blocks)
4. [throw Keyword](#4-throw-keyword)
5. [Exception Ducking Using throws](#5-exception-ducking-using-throws)
6. [Exception Hierarchy](#6-exception-hierarchy)
7. [Custom Exceptions](#7-custom-exceptions)
8. [try-with-resources](#8-try-with-resources)
9. [Exception Handling Using try-catch](#9-exception-handling-using-try-catch)
10. [User Input Using BufferedReader and Scanner](#10-user-input-using-bufferedreader-and-scanner)

---

## 1. What Is an Exception

An **exception** is an event that disrupts normal program flow when something unexpected or erroneous occurs — a requested file does not exist, an integer divide by zero is attempted, a method receives an argument outside its valid range. Without exception handling, such errors crash the program immediately, often with minimal feedback about what went wrong.

Java's exception mechanism provides a structured way to detect these errors, signal that they occurred, and choose how to respond — either recovering from the error and continuing, or stopping gracefully with meaningful information about what failed and why.

```java
// Without exception handling — program crashes if division by zero occurs
int a = 10;
int b = 0;
int result = a / b;           // ArithmeticException — program terminates here
System.out.println(result);    // never reached
```

```java
// With exception handling — error is caught, handled, program continues
int a = 10;
int b = 0;
try {
    int result = a / b;
} catch (ArithmeticException e) {
    System.out.println("Cannot divide by zero");   // program continues here instead
}
```

In Java, exceptions are objects — instances of classes inheriting from `java.lang.Throwable`. The exception object carries data: a message describing what went wrong, a stack trace showing exactly where the exception originated, and potentially custom fields an application defines. Exception handling is fundamentally about creating, throwing, and catching these objects at key points in code.

---

## 2. try-catch Block

A **try-catch block** wraps risky code (code that *might* throw an exception) in a `try` clause, then specifies one or more `catch` clauses to handle specific types of exceptions if they occur.

```java
try {
    // code that might throw an exception
    int[] arr = {1, 2, 3};
    System.out.println(arr[5]);   // ArrayIndexOutOfBoundsException here
} catch (ArrayIndexOutOfBoundsException e) {
    // this block runs ONLY if the exception above occurred
    System.out.println("Array index out of bounds: " + e.getMessage());
}
// program continues normally after the catch block
System.out.println("Program continues");
```

**How it works:**

1. Execution enters the `try` block line-by-line.
2. If no exception occurs, all lines in the `try` block execute, then the `catch` block is skipped and execution jumps past both blocks.
3. If an exception occurs, execution immediately stops at that line, jumps to a `catch` block with a matching exception type, runs that catch block, then continues normally afterward.
4. If an exception occurs but no matching `catch` is present, the exception propagates up the call stack (section 5).

**The exception object itself** — caught as `e` above — provides useful information:

```java
try {
    int x = Integer.parseInt("abc");   // NumberFormatException
} catch (NumberFormatException e) {
    System.out.println(e.getMessage());          // "For input string: \"abc\""
    System.out.println(e.getClass().getName());  // "java.lang.NumberFormatException"
    e.printStackTrace();                         // prints the entire stack trace
}
```

**The finally block** — optional, but if present, always runs after `try` or `catch`, whether or not an exception occurred:

```java
try {
    // risky code
} catch (SomeException e) {
    // handle it
} finally {
    // runs ALWAYS — clean up resources, close files, etc.
    System.out.println("This always runs");
}
```

`finally` is typically used for **resource cleanup** — closing file handles, database connections, etc. — because cleanup code here is guaranteed to run even if an exception interrupted the try block partway through. Modern Java uses try-with-resources (section 8) for this more cleanly; `finally` is still useful for other cleanup needs (e.g., resetting global state).

---

## 3. Multiple catch Blocks

A single `try` can be followed by multiple `catch` blocks, each handling a different exception type. When an exception occurs, the `catch` blocks are checked in order from top to bottom — the first one matching the thrown exception's type executes, and the rest are skipped.

```java
try {
    String[] arr = {"10", "20", "abc"};
    int sum = 0;
    for (String s : arr) {
        sum += Integer.parseInt(s);          // NumberFormatException on third iteration
    }
    int result = sum / 0;                     // never reached if exception above occurs
} catch (NumberFormatException e) {
    System.out.println("Invalid number format");
} catch (ArithmeticException e) {
    System.out.println("Division by zero");
} catch (Exception e) {
    System.out.println("Some other exception");
}
```

**Catch-block ordering matters:** a `catch` for a superclass will match exceptions of its subclasses, so an overly broad `catch` placed first can prevent more specific ones below from ever executing.

```java
try {
    // code that might throw various exceptions
} catch (Exception e) {
    // catches EVERYTHING — ArithmeticException, NumberFormatException, all of it
    System.out.println("Caught something");
} catch (ArithmeticException e) {
    // this will NEVER run — Exception above already matched it
    System.out.println("Caught arithmetic error");
}
```

**Correct ordering places more specific exceptions first:**

```java
try {
    // code
} catch (ArithmeticException e) {
    System.out.println("Arithmetic error");
} catch (NumberFormatException e) {
    System.out.println("Format error");
} catch (Exception e) {
    // superclass catch, placed last — catches anything the above two missed
    System.out.println("Some other error");
}
```

**Multi-catch syntax** (Java 7+) — handle multiple exception types in a single `catch` if they should all be handled identically:

```java
try {
    // code
} catch (IOException | SQLException | NumberFormatException e) {
    // runs if ANY of these three exceptions occur — treat them all the same way
    System.out.println("Error occurred: " + e.getMessage());
}
```

The types in a multi-catch are separated by `|` (not a type hierarchy — they cannot be superclass/subclass of each other), and the caught variable `e` has the type of their common supertype (or `Object` if no useful common ancestor exists).

---

## 4. throw Keyword

The `throw` keyword explicitly throws (creates and raises) an exception from within code, interrupting normal flow and jumping to the nearest enclosing `catch` block (or the caller's error handler, section 5).

```java
public static int dividePositive(int a, int b) {
    if (b == 0) {
        throw new ArithmeticException("Divisor cannot be zero");   // manually throw
    }
    if (a < 0 || b < 0) {
        throw new IllegalArgumentException("Arguments must be positive");
    }
    return a / b;
}
```

```java
try {
    int result = dividePositive(10, -5);     // throws IllegalArgumentException
} catch (IllegalArgumentException e) {
    System.out.println("Invalid argument: " + e.getMessage());
}
```

**Throwing is useful for:**

- **Validating preconditions** — a method rejects invalid inputs by throwing rather than trying to proceed with bad data.
- **Failing fast** — an error is caught and signaled immediately, rather than silently corrupting state and crashing later with a confusing error message far from the actual problem.
- **Signaling abnormal situations** — a method's caller needs to know something unexpected happened and must decide how to respond (e.g., retry, cancel, or fail the entire operation).

**Creating the exception object** — `throw` is always followed by an exception instance (never a class name alone):

```java
throw new ArithmeticException();                    // no message
throw new ArithmeticException("Division by zero");  // with message
```

Most built-in exceptions accept a message (a `String`) as a constructor argument; custom exceptions can define additional constructors (section 7).

---

## 5. Exception Ducking Using throws

If a method encounters an exception it doesn't want to handle itself, it can **duck** (postpone) the responsibility by declaring that it `throws` the exception. This means the exception will propagate up the call stack to whoever called this method, letting that caller decide how to handle it.

```java
public static int readNumber(String filename) throws FileNotFoundException {
    // does NOT catch FileNotFoundException — instead, declares it will throw
    FileInputStream fis = new FileInputStream(filename);   // FileNotFoundException if file missing
    // ... rest of code
    return someNumber;
}
```

```java
public static void main(String[] args) {
    try {
        int num = readNumber("data.txt");
        System.out.println(num);
    } catch (FileNotFoundException e) {
        System.out.println("File not found: " + e.getMessage());
    }
}
```

The `throws` declaration in `readNumber` means: "I might throw this exception; I'm not handling it, so the caller must." The `main` method receives it and wraps it in a try-catch to handle it.

**The exception propagation chain:**

```
readNumber() throws FileNotFoundException
        ↑
     caught by main()'s try-catch
        ↑
    if main() also didn't catch it, it propagates to whoever called main()
        ↑
    eventually reaches the JVM, which prints a stack trace and exits
```

**A method can throw multiple exception types:**

```java
public void processFile(String filename) throws FileNotFoundException, IOException, NumberFormatException {
    // method code — if ANY of these occur, they propagate up to the caller
}
```

**When to use throws vs. try-catch:**

- Use **try-catch** if this method knows how to recover from the error (retry, use a default value, log and continue).
- Use **throws** if this method has no sensible recovery strategy and the caller is better positioned to decide what to do.
- A method can also do both — catch some exceptions, handle them, but `throw` (or re-throw) others it cannot handle.

```java
public void robustProcess() throws CriticalException {
    try {
        riskyOperation();
    } catch (RecoverableException e) {
        // handle this one — program continues
        System.out.println("Recovered from: " + e);
    } catch (CriticalException e) {
        // can't recover — propagate it up
        throw e;   // re-throw
    }
}
```

---

## 6. Exception Hierarchy

Java's exceptions form an inheritance hierarchy, all stemming from `java.lang.Throwable`:

```
Throwable
    ├── Error (serious, typically not caught)
    │   ├── OutOfMemoryError
    │   ├── StackOverflowError
    │   └── ...
    └── Exception (normal, application-level exceptions — these are what get caught)
        ├── IOException (file/stream errors)
        │   └── FileNotFoundException
        ├── RuntimeException (unchecked — can be thrown anywhere, no throws declaration required)
        │   ├── NullPointerException
        │   ├── ArrayIndexOutOfBoundsException
        │   ├── ArithmeticException
        │   ├── NumberFormatException
        │   └── IllegalArgumentException
        └── Other checked exceptions (see below)
```

**Checked vs. Unchecked exceptions:**

A **checked exception** (inherits from `Exception` but not `RuntimeException`) *must* be either caught or declared with `throws` — the compiler enforces this, rejecting code that tries to use a method throwing a checked exception without handling it somehow.

```java
public void readFile() {
    FileInputStream fis = new FileInputStream("data.txt");   // FileNotFoundException is checked
    // compile error — must either wrap this in try-catch or declare throws FileNotFoundException
}
```

An **unchecked exception** (inherits from `RuntimeException` or `Error`) can be thrown anywhere without any try-catch or `throws` declaration — the compiler does not enforce handling.

```java
public int divide(int a, int b) {
    return a / b;   // ArithmeticException is unchecked — no throws required
}
```

This distinction exists because checked exceptions represent *anticipated* failure modes a programmer should plan for (file missing, network down, database unavailable), while unchecked exceptions usually represent logic errors (null pointer, out-of-bounds access) that the programmer should fix at the source rather than "handle" by recovering.

**The practical consequence:**

- Checked exceptions force the programmer to be explicit: "I know this might fail, here's my plan if it does."
- Unchecked exceptions are convenient for rapid development but can hide bugs if their causes (null pointers, bad indices) are not fixed properly.

---

## 7. Custom Exceptions

An application can define its own exception classes, usually inheriting from `Exception` (making them checked) or `RuntimeException` (making them unchecked), to represent domain-specific errors.

```java
class InsufficientFundsException extends Exception {
    public InsufficientFundsException() {
        super("Insufficient funds");
    }

    public InsufficientFundsException(String message) {
        super(message);
    }

    public InsufficientFundsException(String message, Throwable cause) {
        super(message, cause);   // 'cause' lets you chain exceptions (see below)
    }
}
```

```java
class BankAccount {
    private double balance = 100.0;

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount > balance) {
            throw new InsufficientFundsException("Cannot withdraw " + amount + " from balance " + balance);
        }
        balance -= amount;
        System.out.println("Withdrew " + amount);
    }
}
```

```java
BankAccount acc = new BankAccount();
try {
    acc.withdraw(150);
} catch (InsufficientFundsException e) {
    System.out.println(e.getMessage());   // "Cannot withdraw 150.0 from balance 100.0"
}
```

**Exception chaining** — wrapping a low-level exception in a high-level one, preserving the original cause:

```java
class DataProcessingException extends Exception {
    public DataProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}

public void processData(String filename) throws DataProcessingException {
    try {
        FileInputStream fis = new FileInputStream(filename);   // FileNotFoundException
        // ... parsing code might throw NumberFormatException
    } catch (FileNotFoundException | NumberFormatException e) {
        throw new DataProcessingException("Failed to process file " + filename, e);
        // original exception is preserved in the 'cause'
    }
}
```

Calling code catches `DataProcessingException`, but can still inspect the original error via `e.getCause()` if needed — important for debugging.

---

## 8. try-with-resources

The **try-with-resources statement** automatically closes any resource (file, connection, stream) used within the `try` block, making cleanup code in `finally` unnecessary. Any class implementing `AutoCloseable` can be used this way.

```java
// Traditional try-finally approach
try {
    FileInputStream fis = new FileInputStream("data.txt");
    // ... read from fis
} finally {
    fis.close();   // cleanup — must remember to do this
}
```

```java
// Modern try-with-resources approach
try (FileInputStream fis = new FileInputStream("data.txt")) {
    // ... read from fis
}   // fis is automatically closed here, even if an exception occurs
```

The resource (`fis` above) is declared inside parentheses immediately after `try`, initialized, used in the block, and automatically closed when the block exits (either normally or via an exception).

**Multiple resources** can be managed in one try-with-resources:

```java
try (
    FileInputStream fis = new FileInputStream("input.txt");
    FileOutputStream fos = new FileOutputStream("output.txt")
) {
    // read from fis, write to fos
}   // both fis and fos are automatically closed
```

**Why this matters:**

- **Exception safety** — a resource is guaranteed to close even if an exception interrupts the try block, preventing resource leaks (open files, unclosed database connections).
- **Cleaner code** — no need to write explicit `finally` blocks for basic cleanup.
- **Works with any AutoCloseable** — including user-defined classes if they implement `AutoCloseable` (define a `close()` method).

```java
class DatabaseConnection implements AutoCloseable {
    public void query(String sql) { /* ... */ }

    @Override
    public void close() {
        System.out.println("Connection closed");
    }
}

try (DatabaseConnection conn = new DatabaseConnection()) {
    conn.query("SELECT * FROM users");
}   // close() is automatically called here
```

---

## 9. Exception Handling Using try-catch

A practical workflow for exception handling in real applications — detecting errors, logging them meaningfully, and providing recovery or graceful failure.

```java
public class FileProcessor {
    public static void processFile(String filename) {
        try {
            FileReader reader = new FileReader(filename);
            BufferedReader br = new BufferedReader(reader);
            
            String line;
            while ((line = br.readLine()) != null) {
                int value = Integer.parseInt(line);   // NumberFormatException possible
                System.out.println("Processed: " + value);
            }
            br.close();
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filename);
        } catch (NumberFormatException e) {
            System.err.println("Invalid number format in file");
        } catch (IOException e) {
            System.err.println("I/O error while reading file: " + e.getMessage());
        }
    }
}
```

**Good practices shown above:**

- **Specific catches first** — `FileNotFoundException`, `NumberFormatException` are caught before the broader `IOException`.
- **Meaningful messages** — each catch explains what went wrong in application terms ("File not found", not just the raw exception name).
- **System.err** — error output goes to `stderr` (different stream from stdout), following Unix convention.
- **Continuing after non-fatal errors** — the method handles the error and returns normally; the caller isn't burdened with the exception.

**When to re-throw:**

```java
public void criticalOperation() throws CriticalException {
    try {
        dangerousCode();
    } catch (CriticalException e) {
        System.err.println("Critical error: " + e.getMessage());
        throw e;   // propagate it — let the caller know this is serious
    }
}
```

---

## 10. User Input Using BufferedReader and Scanner

Reading user input is a common source of exceptions — input might be malformed, closed unexpectedly, or invalid. Two standard approaches exist:

**BufferedReader** — reads text from a stream efficiently, line-by-line:

```java
try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
    System.out.print("Enter your name: ");
    String name = br.readLine();      // reads one line, returns null at EOF
    
    System.out.print("Enter your age: ");
    String ageStr = br.readLine();
    int age = Integer.parseInt(ageStr);   // NumberFormatException if not a valid integer
    
    System.out.println("Hello " + name + ", you are " + age + " years old");
} catch (IOException e) {
    System.err.println("I/O error: " + e.getMessage());
} catch (NumberFormatException e) {
    System.err.println("Please enter a valid integer");
}
```

**Scanner** — parses input more conveniently, with methods for reading specific types directly:

```java
Scanner sc = new Scanner(System.in);

try {
    System.out.print("Enter your name: ");
    String name = sc.nextLine();        // reads one line

    System.out.print("Enter your age: ");
    int age = sc.nextInt();               // reads and parses integer directly
    
    System.out.println("Hello " + name + ", you are " + age + " years old");
} catch (InputMismatchException e) {
    System.err.println("Input type mismatch: " + e.getMessage());
} catch (NoSuchElementException e) {
    System.err.println("Unexpected end of input");
} finally {
    sc.close();   // always close Scanner when done
}
```

**Comparison:**

| Aspect | BufferedReader | Scanner |
|---|---|---|
| **Parsing** | Manual (need `Integer.parseInt()`, etc.) | Built-in methods (`nextInt()`, `nextDouble()`, etc.) |
| **Performance** | Faster, simpler | Slower, more overhead (uses regex internally) |
| **Preferred for** | Large files, raw text processing | User input, formatted parsing |
| **Exception handling** | `IOException` for I/O errors | `InputMismatchException`, `NoSuchElementException` |

**A robust input example combining both:**

```java
public class InputHandler {
    public static int readPositiveInteger(String prompt) {
        Scanner sc = new Scanner(System.in);
        int result = -1;
        boolean valid = false;
        
        while (!valid) {
            try {
                System.out.print(prompt);
                result = sc.nextInt();
                if (result <= 0) {
                    System.out.println("Please enter a positive integer");
                    continue;
                }
                valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter an integer.");
                sc.nextLine();   // consume the invalid input
            }
        }
        return result;
    }
}
```

This method catches format errors and asks the user to try again, rather than crashing — a typical pattern in interactive applications.

### Note for C++ Background

C++ has no built-in exception hierarchy or automatic exception propagation the way Java does; `throw` and `catch` exist but must be used manually, and there's no equivalent to Java's checked exceptions (the compiler doesn't force you to declare what exceptions a function might throw). C++ also has RAII (Resource Acquisition Is Initialization, using destructors), which automatically cleans up resources — Java's closest equivalent is `try-with-resources` (this section), since Java has no destructors. C++ exceptions are also typically more expensive to throw than in Java (fewer optimizations possible), so they're used less frequently for expected error conditions and more for truly exceptional situations.
