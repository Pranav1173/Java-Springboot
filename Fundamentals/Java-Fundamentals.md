# **Java Fundamentals: Platform Independence**

Java is renowned for its **"Write Once, Run Anywhere" (WORA)** capability. This platform independence is achieved through a unique two-step translation process that sets it apart from traditional compiled languages.


## **Table of Contents**

1. [The Core Architecture](#the-core-architecture)
2. [Execution Flow Diagram](#execution-flow-diagram)
3. [Java is an OOP-Based Language](#java-is-an-oop-based-language)
   - [Encapsulation](#1-encapsulation)
   - [Abstraction](#2-abstraction)
   - [Inheritance](#3-inheritance)
   - [Polymorphism](#4-polymorphism)
4. [Java is Case-Sensitive](#java-is-case-sensitive)
5. [Filename, Class Name, and `.class` File Generation](#filename-class-name-and-class-file-generation)
   - [Rule: Filename Must Match the `public` Class Name](#rule-filename-must-match-the-public-class-name)
   - [Why Does This Rule Exist?](#why-does-this-rule-exist)
   - [When Does the `.class` File Get Created?](#when-does-the-class-file-get-created)
6. [Statically vs. Dynamically Typed Languages](#statically-vs-dynamically-typed-languages)
   - [Static Typing vs. Dynamic Typing](#1-static-typing-vs-dynamic-typing--when-is-the-type-checked)
   - [Strong Typing vs. Weak Typing](#2-strong-typing-vs-weak-typing--how-strict-are-the-type-rules)
7. [Java Data Types](#java-data-types)
   - [Primitive Data Types](#1-primitive-data-types)
   - [Non-Primitive (Reference) Data Types](#2-non-primitive-reference-data-types)
   - [Type Conversion Note (Widening vs. Narrowing)](#type-conversion-note-widening-vs-narrowing)
8. [Common Type Conversions — C++ Idioms vs. Java Equivalents](#common-type-conversions--c-idioms-vs-java-equivalents)
   - [Char to Int (Digit Extraction)](#1-char-to-int-digit-extraction)
   - [Number to String](#2-number-to-string)
   - [String to Number](#3-string-to-number-reverse-direction)
   - [Type Casting](#4-type-casting-explicit-conversion)
   - [Autoboxing Note](#bonus-autoboxing-note-java-specific-no-c-equivalent)
9. [Controlling Decimal Precision — Java vs. C++](#controlling-decimal-precision--java-vs-c)
   - [Printing with Fixed Decimal Places](#1-printing-with-fixed-decimal-places)
   - [Storing the Rounded Value as a Number](#2-storing-the-rounded-value-as-a-number-not-a-string)
   - [BigDecimal Precision Control](#3-precise-rounding-control-java-specific-bigdecimal)
10. [Operators in Java — with C++ Comparisons](#operators-in-java--with-c-comparisons)
    - [Arithmetic Operators](#1-arithmetic-operators)
    - [Relational Operators](#2-relational-comparison-operators)
    - [Logical Operators](#3-logical-operators)
    - [Bitwise Operators](#4-bitwise-operators)
    - [Assignment Operators](#5-assignment-operators)
    - [Increment / Decrement Operators](#6-increment--decrement-operators)
    - [Ternary Operator](#7-ternary-conditional-operator)
    - [`instanceof` Operator](#8-instanceof-operator-java-only--no-direct-c-equivalent)
    - [What Java Does NOT Have](#9-what-java-does-not-have-vs-c)
11. [Loops in Java](#loops-in-java)
    - [`for` Loop](#1-for-loop)
    - [`while` Loop](#2-while-loop)
    - [`do-while` Loop](#3-do-while-loop)
    - [For-Each Loop (Enhanced `for` Loop)](#4-for-each-loop-enhanced-for-loop)
    - [Nested Loops](#5-nested-loops)
    - [Loop Control Statements](#6-loop-control-statements)
12. [JDK, JRE, and JVM](#jdk-jre-and-jvm)
13. [Strings in Java](#strings-in-java)
    - [What Is a String](#1-what-is-a-string)
    - [Mutable vs Immutable Strings](#2-mutable-vs-immutable-strings)
    - [StringBuilder and StringBuffer](#3-stringbuilder-and-stringbuffer)
14. [Wrapper Classes](#wrapper-classes)
15. [Methods in Java](#methods-in-java)
    - [Java Is Always Pass-by-Value](#java-is-always-pass-by-value)
16. [Stack and Heap Memory](#stack-and-heap-memory)
---
## **The Core Architecture**

Unlike languages like C or C++ that compile source code directly into OS-specific machine code, Java introduces an intermediate step:

* **Compilation:** The Java Compiler (`javac`) translates your human-readable **Java Code** (`.java` file) into an optimized, intermediate form known as **Bytecode** (`.class` file). This bytecode is entirely neutral and does not understand any specific hardware.
* **Interpretation & Execution:** The **Java Virtual Machine (JVM)** acts as the bridge. Every operating system (Windows, Mac, Linux) has its own native version of the JVM. The JVM takes the universal bytecode and translates it on the fly into the exact **Machine Code** required by the host operating system.

> **Important Distinction:** While Java software is *platform-independent*, the JVM itself is *platform-dependent*. You must install the specific JVM built for your operating system.

---

## **Execution Flow Diagram**

```text
 ________________________
|       Java Code        |  <-- Your source code (.java)
|________________________|
            |
            | Compiled by 'javac'
            v
 ________________________
|        Bytecode        |  <-- Platform-neutral (.class)
|________________________|
            |
            | Read by the JVM
            v
 ________________________
|  Java Virtual Machine  |  <-- Specific to the host OS
|_________(JVM)__________|     (Windows, Mac, Linux)
            |
            | Translated to native instructions
            v
 ________________________
|      Machine Code      |  <-- Binary executed by the CPU
|________________________|
```
---

## **Java is an OOP-Based Language**

Java is built around **Object-Oriented Programming (OOP)**, a paradigm that models real-world entities as objects containing both data (fields) and behavior (methods). OOP in Java rests on **four pillars**.

---

### **1. Encapsulation**

Encapsulation means **bundling data (variables) and methods that operate on that data into a single unit (class)**, while restricting direct access to the internal state using access modifiers (`private`, `public`, `protected`).

* Achieved using **private fields** + **public getters/setters**.
* Protects data integrity by preventing uncontrolled external modification.

```java
class BankAccount {
    private double balance; // hidden from outside

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
}
```

> **Why it matters:** Outside code cannot directly do `account.balance = -500;` — it must go through controlled methods.

---

### **2. Abstraction**

Abstraction means **hiding implementation details and exposing only the essential features** of an object. It answers *"what it does"* rather than *"how it does it."*

* Achieved using **abstract classes** or **interfaces**.

```java
abstract class Shape {
    abstract double area(); // no implementation here
}

class Circle extends Shape {
    double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    double area() {
        return Math.PI * radius * radius;
    }
}
```

> **Why it matters:** The caller just calls `shape.area()` without needing to know the formula used internally.

---

### **3. Inheritance**

Inheritance allows a class (**child/subclass**) to **acquire properties and behavior** from another class (**parent/superclass**), enabling code reuse and hierarchical relationships.

* Achieved using the `extends` keyword.

```java
class Animal {
    void eat() {
        System.out.println("This animal eats food");
    }
}

class Dog extends Animal {
    void bark() {
        System.out.println("Dog barks");
    }
}

// Dog d = new Dog();
// d.eat();  -> inherited from Animal
// d.bark(); -> defined in Dog
```

> **Why it matters:** `Dog` reuses `Animal`'s behavior instead of rewriting `eat()`.

---

### **4. Polymorphism**

Polymorphism means **"many forms"** — the same method or reference type can behave differently depending on context. It comes in two types:

| Type | Also Known As | Resolved At |
|---|---|---|
| **Compile-time Polymorphism** | Method Overloading | Compile time |
| **Runtime Polymorphism** | Method Overriding | Run time |

**Method Overloading (same class, different signatures):**
```java
class Calculator {
    int add(int a, int b) {
        return a + b;
    }

    double add(double a, double b) {
        return a + b;
    }
}
```

**Method Overriding (subclass redefines parent's method):**
```java
class Animal {
    void sound() {
        System.out.println("Animal makes a sound");
    }
}

class Cat extends Animal {
    @Override
    void sound() {
        System.out.println("Cat meows");
    }
}

// Animal a = new Cat();
// a.sound(); -> "Cat meows" (decided at runtime)
```

> **Why it matters:** The exact method invoked depends on the **actual object type**, not the reference type — this is the foundation of runtime polymorphism.

---

## **Java is Case-Sensitive**

Java treats uppercase and lowercase letters as **distinct characters**. This means identifiers, keywords, class names, and variable names must match **exactly** in case.

```java
int age = 25;
int Age = 30;  // a completely different variable from 'age'

// 'Main' and 'main' are NOT the same
class Main {
    public static void main(String[] args) {
        System.out.println(age); // 25
        System.out.println(Age); // 30
    }
}
```

> **Common Pitfall:** Writing `String` as `string`, or `main` as `Main` (when not naming the class) will cause a **compilation error**, since Java keywords and class/method references must match case exactly.

---


## **Filename, Class Name, and `.class` File Generation**

### **Rule: Filename Must Match the `public` Class Name**

When you write a Java file, if the file contains a **`public` class**, the **filename must exactly match the class name** (including case) — otherwise compilation fails.

```java
// File: Main.java
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, Java!");
    }
}
```

* File name: `Main.java`
* Class name: `Main`
*  These **must match exactly** (case-sensitive too, per the earlier rule).

```java
// File: Main.java
public class Hello {   //  Compilation Error
    public static void main(String[] args) { }
}
```
> **Error:** `class Hello is public, should be declared in a file named Hello.java`

---

### **Why Does This Rule Exist?**

Java enforces a **one-to-one mapping between a public class and its source file** so the compiler and JVM can **locate classes predictably** by filename — without needing to scan the entire file's contents first. This convention enables fast classloading purely from file paths.

> **Exception:** A `.java` file *can* contain **multiple classes**, but **only one of them can be `public`**, and *that one* must match the filename. Non-public (package-private) classes have no naming restriction.

```java
// File: Main.java
public class Main {              // must match filename
    public static void main(String[] args) {
        Helper h = new Helper();
        h.greet();
    }
}

class Helper {                   // not public, no naming restriction
    void greet() {
        System.out.println("Helper says hi!");
    }
}
```

---

### **When Does the `.class` File Get Created?**

The `.class` file (bytecode) is generated **automatically by `javac`** the moment compilation succeeds — **not** during execution.

```text
javac Main.java     →  Generates: Main.class (automatically)
java Main            →  Just RUNS the existing Main.class (JVM reads it)
```

* **`javac Main.java`** → triggers compilation → **automatically produces `Main.class`** in the same directory (unless an output directory is specified via `-d`).
* **`java Main`** → does **not** compile anything; it simply tells the JVM to **load and execute** the already-existing `Main.class`.

> **Important:** If your file has **multiple classes** (like the `Helper` example above), compiling it generates **one `.class` file per class** — so `javac Main.java` would produce **both** `Main.class` and `Helper.class`.

```text
Main.java  --(javac)-->  Main.class    auto-generated
                          Helper.class  auto-generated (separate file, separate class)
```

---

### **Quick Summary**

| Action | Command | Result |
|---|---|---|
| Compile | `javac Main.java` | Auto-generates `.class` file(s) — one per class in the file |
| Run | `java Main` | Loads existing `.class` via JVM, executes `main()` — no compilation happens here |
| If `public class` name ≠ filename | — |  Compilation fails immediately |

---

## **Statically vs. Dynamically Typed Languages**

Programming languages can be classified based on **when** the data type of a variable is checked, and **how strictly** type rules are enforced. These are actually **two different axes**, often confused as one.

---

### **1. Static Typing vs. Dynamic Typing — (When is the type checked?)**

| Aspect | Statically Typed | Dynamically Typed |
|---|---|---|
| **Type checked at** | Compile time | Runtime |
| **Declaration** | Variable's data type must be **explicitly declared** | Type is **inferred automatically** from the assigned value |
| **Error detection** | Type errors caught **before** execution | Type errors surface **during** execution |
| **Performance** | Generally faster (type known ahead of time) | Generally slower (type resolved on the fly) |
| **Examples** | Java, C, C++, C#, Go, Rust | Python, JavaScript, Ruby, PHP |

```java
// Statically typed (Java) — type declared explicitly, fixed forever
int age = 25;
age = "twenty five"; //  Compile-time error
```

```python
# Dynamically typed (Python) — type inferred, can change at runtime
age = 25
age = "twenty five"  #  Perfectly legal, 'age' now refers to a String
```

---

### **2. Strong Typing vs. Weak Typing — (How strict are the type rules?)**

| Aspect | Strongly Typed | Weakly Typed |
|---|---|---|
| **Type conversion** | Implicit conversions are restricted/disallowed | Implicit (automatic) conversions happily allowed |
| **Mixing types in operations** | Throws error / requires explicit cast | Silently coerces types |
| **Examples** | Java, Python, C# | JavaScript, PHP, C (to an extent) |

```java
// Strongly typed (Java)
int x = 5;
String y = "5";
// System.out.println(x + y); // "5" is concatenated, but x+"text" needs explicit handling for math
int z = x + Integer.parseInt(y); //  explicit conversion required for arithmetic
```

```javascript
// Weakly typed (JavaScript)
let x = 5;
let y = "5";
console.log(x + y);   // "55"  -> silently coerced to string concatenation
console.log(x - y);   // 0     -> silently coerced back to number subtraction
```

> **Key Insight:** Java is both **statically AND strongly typed** — types are checked at compile time *and* enforced strictly with minimal silent coercion.
> Python is **dynamically typed but strongly typed** — type is inferred at runtime, but Python won't silently let you add a string and an integer (`"5" + 5` throws a `TypeError`).
> JavaScript is **dynamically typed and weakly typed** — type is inferred *and* loosely coerced.

---

### **Corrected Classification**

| # | Category | Description | Examples |
|---|---|---|---|
| 1 | **Statically Typed** | Variable type explicitly declared, checked at compile time | **Java, C, C++, C#, Go, Rust** |
| 2 | **Dynamically Typed** | Variable type inferred automatically from the assigned value, checked at runtime | **Python, JavaScript, Ruby, PHP** |

>  **Note:** `C#` is **statically typed** (you declare `int x = 5;` just like Java), though it does offer an optional `var`/`dynamic` keyword for type inference/dynamic behavior in specific contexts.

> **Where Java stands:** Java is **statically typed** (type declared & checked at compile time) **and strongly typed** (no silent/implicit type coercion that could cause data loss or ambiguity) — making it one of the strictest and safest languages in terms of type handling.

---

## **Java Data Types**

Java has **two categories** of data types: **Primitive** (built-in, fixed-size) and **Non-Primitive / Reference** (objects, arrays, etc.).

---

### **1. Primitive Data Types**

There are **8 primitive types** in Java — these store actual values directly in memory (not references) and their sizes are **fixed across all platforms** (a key reason Java achieves true platform independence at the data level too).

| Type | Size | Range | Default Value | Example |
|---|---|---|---|---|
| `byte` | 1 byte (8 bits) | -128 to 127 | `0` | `byte b = 100;` |
| `short` | 2 bytes (16 bits) | -32,768 to 32,767 | `0` | `short s = 30000;` |
| `int` | 4 bytes (32 bits) | -2,147,483,648 to 2,147,483,647 | `0` | `int i = 100000;` |
| `long` | 8 bytes (64 bits) | -9,223,372,036,854,775,808 to 9,223,372,036,854,775,807 | `0L` | `long l = 9999999999L;` |
| `float` | 4 bytes (32 bits) | ~±3.4 × 10³⁸ (≈6-7 decimal digits precision) | `0.0f` | `float f = 3.14f;` |
| `double` | 8 bytes (64 bits) | ~±1.8 × 10³⁰⁸ (≈15-16 decimal digits precision) | `0.0d` | `double d = 3.14159265;` |
| `char` | 2 bytes (16 bits) | `0` to `65,535` (Unicode characters) | `'\u0000'` | `char c = 'A';` |
| `boolean` | **JVM-dependent** (not precisely defined; conceptually 1 bit, often implemented as 1 byte) | `true` or `false` | `false` | `boolean flag = true;` |

```java
byte b = 127;
short s = 32000;
int i = 2_000_000;      // underscores allowed for readability
long l = 10_000_000_000L; // 'L' suffix mandatory for long literals
float f = 9.81f;        // 'f' suffix mandatory for float literals
double d = 9.81;        // default for decimals if no suffix
char c = 'J';
boolean flag = true;
```

> **Why `long` needs `L` and `float` needs `f`:** Java treats integer literals as `int` and decimal literals as `double` **by default**. Without the suffix, the compiler either truncates (`float`) or throws an overflow/incompatible-type error (`long`).

```java
long big = 10000000000;   // Compile error — literal is treated as int, exceeds int range
long big = 10000000000L;  // Correct
float pi = 3.14;          // Compile error — 3.14 is a double, can't narrow without cast
float pi = 3.14f;         // Correct
```

---

### **2. Non-Primitive (Reference) Data Types**

These don't store the value directly — they store a **reference (memory address)** pointing to the actual object/data.

| Type | Description | Example |
|---|---|---|
| `String` | Sequence of characters (immutable) | `String name = "Pranav";` |
| `Array` | Fixed-size collection of same-type elements | `int[] arr = {1, 2, 3};` |
| `Class` | Blueprint for objects | `class Dog { }` |
| `Interface` | Contract of abstract methods | `interface Drawable { }` |
| `Enum` | Fixed set of named constants | `enum Day { MON, TUE }` |
| `Collections` (List, Map, Set, etc.) | Dynamic data structures | `List<Integer> list = new ArrayList<>();` |

> **Key Distinction:** Primitive default value is a literal (`0`, `false`, etc.); **reference type default value is always `null`** — since it represents "no object assigned" rather than "no data."

```java
int x;        // default: 0
boolean flag; // default: false
String name;  // default: null
int[] arr;    // default: null
```

---

### **Primitive vs. Non-Primitive — Quick Comparison**

| Aspect | Primitive | Non-Primitive |
|---|---|---|
| **Storage** | Actual value in stack | Reference/address (object itself in heap) |
| **Default value** | Type-specific (`0`, `false`, etc.) | `null` |
| **Size** | Fixed, known at compile time | Varies (depends on object content) |
| **Defined by** | Built into the language (8 types only) | Defined by programmer or Java API |
| **Methods callable on it?** | No (e.g., `5.toString()` invalid) | Yes (e.g., `"text".length()`) |

---

### **Type Conversion Note (Widening vs. Narrowing)**

Since types have fixed sizes, converting between them follows specific rules — relevant when assigning one primitive to another:

```text
byte → short → int → long → float → double   (Widening: automatic, safe)
```

```java
int i = 100;
double d = i;       // Widening — automatic, no data loss

double d2 = 9.99;
int i2 = (int) d2;  // Narrowing — requires explicit cast, may lose data (i2 becomes 9)
```

> `char` sits in a slightly special spot — it can widen to `int` (since it's stored as an unsigned 16-bit value), but going from `int`/`byte`/`short` to `char` requires an explicit cast.

---

## **Common Type Conversions — C++ Idioms vs. Java Equivalents**

Coming from competitive programming in C++, several everyday conversion tricks have **direct Java equivalents** — though Java sometimes requires a slightly different (more explicit) approach.

---

### **1. Char to Int (Digit Extraction)**

**C++:**
```cpp
char c = '7';
int digit = c - '0';   // 7
```

**Java — same trick works identically**, since `char` is internally a 16-bit unsigned integer (Unicode code point), and arithmetic on `char` promotes it to `int`:
```java
char c = '7';
int digit = c - '0';   // 7  works exactly like C++
```

```java
// Reverse: int digit to char
int digit = 7;
char c = (char) (digit + '0');   // '7'  -- explicit cast needed (int -> char is narrowing)
```

> **Why it works:** `'0'` through `'9'` are **consecutive in the ASCII/Unicode table** (48–57), so subtracting the code point of `'0'` gives the actual numeric value — identical logic in both languages.

---

### **2. Number to String**

**C++:**
```cpp
int x = 42;
string s = to_string(x);      // "42"

double d = 3.14;
string s2 = to_string(d);     // "3.140000"
```

**Java — multiple equivalent options:**
```java
int x = 42;
String s = String.valueOf(x);     // "42"  most common/idiomatic
String s2 = Integer.toString(x);  // "42"  equivalent, type-specific
String s3 = "" + x;               // "42"  works but less efficient (implicit StringBuilder use)

double d = 3.14;
String s4 = String.valueOf(d);    // "3.14"
String s5 = Double.toString(d);   // "3.14"
```

| C++ | Java Equivalent |
|---|---|
| `to_string(x)` | `String.valueOf(x)` or `Integer.toString(x)` |
| `to_string(d)` (double) | `String.valueOf(d)` or `Double.toString(d)` |
| `to_string(c)` (char) | `String.valueOf(c)` or `Character.toString(c)` |

> **CP Tip:** `String.valueOf()` works for **all types** (int, double, char, boolean, Object) — it's the closest single function to C++'s universal `to_string()`.

---

### **3. String to Number (Reverse Direction)**

**C++:**
```cpp
string s = "42";
int x = stoi(s);          // 42
double d = stod("3.14");  // 3.14
```

**Java:**
```java
String s = "42";
int x = Integer.parseInt(s);     // 42
long l = Long.parseLong(s);      // 42L
double d = Double.parseDouble("3.14");  // 3.14
```

| C++ | Java Equivalent |
|---|---|
| `stoi(s)` | `Integer.parseInt(s)` |
| `stol(s)` | `Long.parseLong(s)` |
| `stod(s)` | `Double.parseDouble(s)` |

> **Throws exception** (`NumberFormatException`) if the string isn't a valid number — same spirit as C++'s `invalid_argument` exception from `stoi`.

---

### **4. Type Casting (Explicit Conversion)**

**C++:**
```cpp
double d = 9.99;
int i = (int) d;        // 9  (C-style cast)
int i2 = static_cast<int>(d);  // 9  (preferred modern C++)
```

**Java — same C-style cast syntax works directly:**
```java
double d = 9.99;
int i = (int) d;        // 9  identical syntax to C++ C-style cast

long l = 100000L;
int i2 = (int) l;       // explicit narrowing cast required

int x = 65;
char c = (char) x;      // 'A'  -- int to char via cast
```

> **Good news for C++ devs:** Java's explicit cast syntax `(type) value` is **literally the same syntax** as C's old-style cast — no `static_cast`/`dynamic_cast` equivalents needed for primitives, since Java doesn't have multiple cast styles.

---

### **5. Quick Reference Table**

| Conversion | C++ | Java |
|---|---|---|
| char → int (digit) | `c - '0'` | `c - '0'` (identical) |
| int → string | `to_string(x)` | `String.valueOf(x)` |
| string → int | `stoi(s)` | `Integer.parseInt(s)` |
| string → double | `stod(s)` | `Double.parseDouble(s)` |
| double → int (cast) | `(int) d` | `(int) d` (identical) |
| int → char (cast) | `(char) x` | `(char) x` (identical) |
| char → string | `string(1, c)` | `String.valueOf(c)` or `Character.toString(c)` |

---

### **Bonus: Autoboxing Note (Java-specific, no C++ equivalent)**

Java has **wrapper classes** (`Integer`, `Double`, `Character`, etc.) that auto-convert to/from primitives — something C++ doesn't need since it lacks Java's strict primitive/object split:

```java
int x = 5;
Integer boxed = x;        // autoboxing: int -> Integer (automatic)
int unboxed = boxed;      // unboxing: Integer -> int (automatic)
```

> This becomes relevant when using **Collections** (`List<Integer>` can't hold raw `int`) — a concept with no direct C++ STL parallel, since `vector<int>` works fine with primitives directly.

---

## **Controlling Decimal Precision — Java vs. C++**

When displaying or rounding a floating-point value to a fixed number of decimal places, Java and C++ take different approaches — though Java's syntax ends up closer to C's `printf` than to C++'s stream-based style.

---

### **1. Printing with Fixed Decimal Places**

**C++ (needs `<iomanip>`):**
```cpp
#include <iomanip>

double val = 3.14159;
cout << fixed << setprecision(2) << val << endl;   // 3.14
```
* `fixed` → forces fixed-point notation (not scientific)
* `setprecision(2)` → digits **after the decimal point**, but only when combined with `fixed`

>  **C++ Gotcha:** Without `fixed`, `setprecision(2)` means 2 **significant digits total**, not 2 decimal places:
> ```cpp
> cout << setprecision(2) << 3.14159;          // 3.1  (2 sig figs)
> cout << fixed << setprecision(2) << 3.14159; // 3.14 (now decimal places)
> ```

**Java (`printf` — same `%.2f` syntax as C):**
```java
System.out.printf("%.2f%n", 3.14159);   // 3.14
```

**Java (`String.format` — returns a `String` instead of printing directly):**
```java
double val = 3.14159;
String formatted = String.format("%.2f", val);   // "3.14"
System.out.println(formatted);
```

> **Key Insight:** Java's format specifiers (`%.2f`, `%d`, `%s`) are **literally identical** to C's `printf` syntax — no stream manipulators like `fixed`/`setprecision` needed. `%n` is preferred over `\n` in Java for platform-independent newlines.

---

### **2. Storing the Rounded Value as a Number (Not a String)**

Neither C++ nor Java has a built-in one-liner that returns a clean rounded numeric value directly (unlike Python's `round(val, 2)`). Both rely on the same **multiply → round → divide** trick:

**C++:**
```cpp
double val = 3.14159;
double rounded = round(val * 100) / 100.0;   // 3.14
```

**Java:**
```java
double val = 3.14159;
double rounded = Math.round(val * 100) / 100.0;   // 3.14
```

> Identical logic in both languages — `String.format`/`printf` only gives formatted **text**, so this trick is needed whenever the rounded value must be used in further calculations.

---

### **3. Precise Rounding Control (Java-specific: `BigDecimal`)**

For financial or precision-sensitive rounding (avoiding floating-point quirks), Java offers `BigDecimal` — there's no direct one-line C++ equivalent:

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

double val = 3.14159;
BigDecimal bd = new BigDecimal(val).setScale(2, RoundingMode.HALF_UP);
double rounded = bd.doubleValue();   // 3.14
```

---

### **Quick Comparison — Java vs. C++**

| Goal | C++ | Java |
|---|---|---|
| Print with 2 decimals | `cout << fixed << setprecision(2) << val;` | `System.out.printf("%.2f%n", val);` |
| `printf`-style format | `printf("%.2f", val);` | `String.format("%.2f", val)` or `printf("%.2f%n", val)` |
| Store rounded value (numeric) | `round(val*100)/100.0` | `Math.round(val*100)/100.0` |
| Precise/financial rounding | manual / `round()` trick | `BigDecimal` with `RoundingMode` |

---

## **Operators in Java — with C++ Comparisons**

Java's operator set is largely borrowed from C/C++, but with a few key differences: **no operator overloading**, an extra **unsigned right shift (`>>>`)**, and the **`instanceof`** operator for type checking (no direct C++ equivalent).

---

### **1. Arithmetic Operators**

| Operator | Meaning | Java Example | C++ Equivalent |
|---|---|---|---|
| `+` | Addition | `int sum = 5 + 3;` // 8 | Identical |
| `-` | Subtraction | `int diff = 5 - 3;` // 2 | Identical |
| `*` | Multiplication | `int prod = 5 * 3;` // 15 | Identical |
| `/` | Division | `int q = 7 / 2;` // 3 (int division) | Identical |
| `%` | Modulus | `int r = 7 % 2;` // 1 | Identical |

```java
int a = 7, b = 2;
System.out.println(a / b);   // 3  -- integer division truncates, same as C++
System.out.println(a % b);   // 1

double x = 7.0, y = 2.0;
System.out.println(x / y);   // 3.5 -- floating-point division
```

> **Same gotcha as C++:** Mixing `int` and `double` in an expression promotes the result to `double`, but `int / int` always truncates.

---

### **2. Relational (Comparison) Operators**

| Operator | Meaning | Example |
|---|---|---|
| `==` | Equal to | `5 == 5` → `true` |
| `!=` | Not equal to | `5 != 3` → `true` |
| `>` | Greater than | `5 > 3` → `true` |
| `<` | Less than | `5 < 3` → `false` |
| `>=` | Greater than or equal | `5 >= 5` → `true` |
| `<=` | Less than or equal | `5 <= 4` → `false` |

> **Critical Java-specific gotcha:** `==` compares **references** for objects (not content) — unlike C++ where `==` can be overloaded to compare values directly (e.g., `std::string a == b` compares content).
```java
String a = new String("hi");
String b = new String("hi");
System.out.println(a == b);        // false -- compares references, NOT content
System.out.println(a.equals(b));   // true  -- use .equals() for content comparison
```
> In C++, `std::string a == b` works as expected because `std::string` **overloads** `==`. Java has **no operator overloading**, so every class must use `.equals()` explicitly.

---

### **3. Logical Operators**

| Operator | Meaning | Example |
|---|---|---|
| `&&` | Logical AND (short-circuit) | `(5 > 3) && (2 < 4)` → `true` |
| `\|\|` | Logical OR (short-circuit) | `(5 > 3) \|\| (2 > 4)` → `true` |
| `!` | Logical NOT | `!(5 > 3)` → `false` |

```java
int x = 5;
if (x != 0 && (10 / x > 1)) {   // short-circuit prevents divide-by-zero issues
    System.out.println("Safe check passed");
}
```
> Identical short-circuit behavior to C++'s `&&` and `||`.

---

### **4. Bitwise Operators**

| Operator | Meaning | Example |
|---|---|---|
| `&` | Bitwise AND | `5 & 3` → `1` |
| `\|` | Bitwise OR | `5 \| 3` → `7` |
| `^` | Bitwise XOR | `5 ^ 3` → `6` |
| `~` | Bitwise NOT (complement) | `~5` → `-6` |
| `<<` | Left shift | `5 << 1` → `10` |
| `>>` | Signed right shift | `-8 >> 1` → `-4` |
| `>>>` | **Unsigned** right shift (**Java-only**) | `-8 >>> 1` → large positive number |

```java
int a = 5, b = 3;
System.out.println(a & b);   // 1   (0101 & 0011)
System.out.println(a | b);   // 7   (0101 | 0011)
System.out.println(a ^ b);   // 6   (0101 ^ 0011)
System.out.println(~a);      // -6  (two's complement flip)

int neg = -8;
System.out.println(neg >> 1);    // -4  -- sign-extending right shift (same as C++ '>>' on signed int)
System.out.println(neg >>> 1);   // 2147483644 -- fills with 0s regardless of sign (NO C++ equivalent)
```

> **Key Difference:** C++ does **not** have `>>>`. In C++, right-shifting a signed negative number is **implementation-defined** behavior, whereas Java's `>>` (signed) and `>>>` (unsigned) are **strictly defined** — another platform-independence guarantee.

---

### **5. Assignment Operators**

| Operator | Meaning | Example |
|---|---|---|
| `=` | Assign | `int x = 5;` |
| `+=` | Add and assign | `x += 3;` → `x = x + 3` |
| `-=` | Subtract and assign | `x -= 3;` |
| `*=` | Multiply and assign | `x *= 3;` |
| `/=` | Divide and assign | `x /= 3;` |
| `%=` | Modulus and assign | `x %= 3;` |
| `&=`, `\|=`, `^=`, `<<=`, `>>=`, `>>>=` | Bitwise compound assignment | `x &= 5;`, `x <<= 2;` |

```java
int x = 10;
x += 5;   // 15
x -= 3;   // 12
x *= 2;   // 24
x /= 4;   // 6
x %= 4;   // 2
```
> All identical to C++ — these are 1:1 transferable.

---

### **6. Increment / Decrement Operators**

| Operator | Meaning | Example |
|---|---|---|
| `++` | Increment by 1 | `x++` (post) / `++x` (pre) |
| `--` | Decrement by 1 | `x--` (post) / `--x` (pre) |

```java
int x = 5;
System.out.println(x++);   // prints 5, THEN increments -> x is now 6
System.out.println(++x);   // increments FIRST -> prints 7
```
> Pre vs. post-increment semantics are **exactly the same** as C++.

---

### **7. Ternary (Conditional) Operator**

```java
int a = 5, b = 10;
int max = (a > b) ? a : b;   // 10
```
> Identical syntax and behavior to C++'s `?:` operator.

---

### **8. `instanceof` Operator (Java-only — no direct C++ equivalent)**

Used to check whether an object is an instance of a particular class/type at runtime:
```java
Object obj = "Hello";
System.out.println(obj instanceof String);   // true
```
> Closest C++ equivalent would be `dynamic_cast` combined with a null/exception check (in a polymorphic class hierarchy with RTTI enabled) — but `instanceof` is simpler and built into the language itself, without needing inheritance or virtual functions.

---

### **9. What Java Does NOT Have (vs. C++)**

| C++ Feature | Java Equivalent / Status |
|---|---|
| Operator overloading (`operator+`, etc.) | **Not supported** — Java has no custom operator overloading at all (except `+` for `String` concatenation, which is built-in, not user-definable) |
| Pointer arithmetic (`*ptr`, `ptr++`, `&var`) | **Not supported** — Java has no raw pointers, only references |
| `sizeof` operator | **Not supported** — primitive sizes are fixed by the JVM spec (see earlier Data Types section), so `sizeof` is unnecessary |
| Scope resolution `::` |  Replaced by `.` (dot) for member/static access, e.g. `ClassName.staticMethod()` |

> **Note on `+` for Strings:** `"a" + "b"` works in Java only because the language **builtin-overloads `+` exclusively for `String`** — this is a special case, not general operator overloading support.

---

### **Quick Comparison — Java vs. C++**

| Category | Java | C++ |
|---|---|---|
| Arithmetic, Relational, Logical | Identical syntax | Identical syntax |
| Bitwise | Has extra `>>>` (unsigned shift) | No `>>>`; signed shift on negative numbers is implementation-defined |
| `==` for objects | Compares references; use `.equals()` for content | Can be overloaded to compare content directly |
| Operator overloading | Not supported | Supported |
| Type checking | `instanceof` | `dynamic_cast` (needs RTTI + polymorphism) |
| Pointers | None (references only) | Full pointer arithmetic support |

---

## **Loops in Java**

Java supports the same core loop constructs as C++, plus a more streamlined **for-each loop**. All loops share the same fundamental purpose — repeating a block of code — but differ in **when** the condition is checked and **how** the iteration is controlled.

---

### **1. `for` Loop**

Used when the **number of iterations is known in advance**. Has three parts: initialization, condition, and update — all on one line.

```java
for (int i = 0; i < 5; i++) {
    System.out.println("i = " + i);
}
// Output: i = 0, 1, 2, 3, 4
```

**Syntax breakdown:**
```text
for (initialization; condition; update) {
    // loop body
}
```

> Identical syntax and behavior to C++'s classic `for` loop — direct 1:1 transfer.

---

### **2. `while` Loop**

Used when the **number of iterations is NOT known in advance** — keeps running **as long as the condition is true**. Condition is checked **before** each iteration (entry-controlled).

```java
int i = 0;
while (i < 5) {
    System.out.println("i = " + i);
    i++;
}
// Output: i = 0, 1, 2, 3, 4
```

> If the condition is `false` initially, the loop body **never executes** — same as C++.

---

### **3. `do-while` Loop**

Similar to `while`, but the condition is checked **after** each iteration (exit-controlled) — so the body **always runs at least once**, regardless of the condition.

```java
int i = 10;
do {
    System.out.println("i = " + i);
    i++;
} while (i < 5);
// Output: i = 10   (runs once even though condition is false from the start)
```

> Note the **mandatory semicolon** after `while(condition);` in `do-while` — easy to forget, identical requirement in C++.

---

### **4. For-Each Loop (Enhanced `for` Loop)**

Java's version of a **range-based/iterator-style loop**, used to iterate directly over arrays or collections **without manual indexing**.

```java
int[] arr = {10, 20, 30, 40};

for (int num : arr) {
    System.out.println(num);
}
// Output: 10, 20, 30, 40
```

```java
List<String> names = List.of("Alice", "Bob", "Charlie");
for (String name : names) {
    System.out.println(name);
}
```

> **C++ Comparison:** This is Java's equivalent of C++11's range-based for loop:
> ```cpp
> int arr[] = {10, 20, 30, 40};
> for (int &i : arr) {
>     cout << i << endl;
> }
> ```
> **Key difference:** Java's for-each loop variable is **always a copy of the value** for primitives — there's no `&` reference syntax in Java, so you **cannot modify the original array/collection element** through the loop variable.
> ```java
> int[] arr = {1, 2, 3};
> for (int num : arr) {
>     num = num * 2;   // modifies the LOCAL COPY only
> }
> System.out.println(arr[0]);   // still 1, unchanged!
> ```
> In C++, `for (int &i : arr) i *= 2;` **would** modify the original array, since `&i` binds a true reference. Java has no equivalent — to mutate elements, you must fall back to an index-based loop.

---

### **5. Nested Loops**

Loops inside loops — commonly used for grids, matrices, and pattern problems.

```java
for (int i = 1; i <= 3; i++) {
    for (int j = 1; j <= 3; j++) {
        System.out.print(i * j + " ");
    }
    System.out.println();
}
// Output:
// 1 2 3
// 2 4 6
// 3 6 9
```

> Identical to nested loops in C++ — no behavioral difference.

---

### **6. Loop Control Statements**

| Statement | Behavior |
|---|---|
| `break` | Exits the **entire loop** immediately |
| `continue` | Skips to the **next iteration**, ignoring remaining code in current iteration |
| **Labeled `break`/`continue`** | Java-specific — breaks/continues an **outer** loop from within a nested loop |

```java
for (int i = 0; i < 5; i++) {
    if (i == 3) break;
    System.out.println(i);
}
// Output: 0, 1, 2  (stops at i == 3)
```

```java
for (int i = 0; i < 5; i++) {
    if (i == 2) continue;
    System.out.println(i);
}
// Output: 0, 1, 3, 4  (skips i == 2)
```

**Labeled loops (Java-specific — no direct C++ equivalent):**
```java
outer:
for (int i = 0; i < 3; i++) {
    for (int j = 0; j < 3; j++) {
        if (j == 1) break outer;   // breaks BOTH loops, not just the inner one
        System.out.println("i=" + i + ", j=" + j);
    }
}
// Output: i=0, j=0   (then breaks out of BOTH loops entirely)
```

> **C++ Comparison:** C++ has **no labeled break/continue** — the closest equivalent is using a `goto` statement (generally discouraged) or a boolean flag checked in the outer loop to manually break out of multiple levels:
> ```cpp
> bool stop = false;
> for (int i = 0; i < 3 && !stop; i++) {
>     for (int j = 0; j < 3; j++) {
>         if (j == 1) { stop = true; break; }
>         cout << "i=" << i << ", j=" << j << endl;
>     }
> }
> ```
> Java's labeled loops make this **cleaner and more readable** than C++'s flag-based or `goto`-based workarounds.

---

### **Quick Comparison — Java vs. C++**

| Loop Type | Java | C++ |
|---|---|---|
| Classic `for` | Identical syntax | Identical syntax |
| `while` / `do-while` | Identical syntax (incl. mandatory `;` after `do-while`) | Identical syntax |
| Range-based iteration | `for (int num : arr)` — value copy only | `for (int &i : arr)` — `&` allows in-place mutation |
| Mutate elements while iterating | Not possible via for-each; use index-based loop | Possible directly via reference (`&`) |
| Break out of nested loops | Labeled `break`/`continue` (clean, built-in) | No labels; needs `goto` or flag variables |
---

## **JDK, JRE, and JVM**

The Core Architecture section already introduced the JVM as the piece that executes bytecode. JDK, JRE, and JVM are three related but distinctly-scoped terms, each one containing the previous:

```text
 _________________________________________________
|                     JDK                        |
|   (Java Development Kit — for WRITING code)    |
|    __________________________________________  |
|  |                   JRE                     | |
|  |   (Java Runtime Environment — for         | |
|  |    RUNNING code)                          | |
|  |   ______________________________________  | |
|  |  |                 JVM                  | | |
|  |  |  (Java Virtual Machine — executes    | | |
|  |  |   bytecode, per the Execution Flow   | | |
|  |  |   Diagram above)                     | | |
|  |  |______________________________________| | |
|  |___________________________________________| |
|________________________________________________|
```

* **JVM (Java Virtual Machine)** — the engine that actually runs bytecode, translating it into the host machine's native instructions. This is the part that is platform-*dependent* (a different JVM build exists per OS), even though the bytecode it runs is platform-*neutral*.
* **JRE (Java Runtime Environment)** — the JVM, plus the core Java class libraries (`java.lang`, `java.util`, and so on) that compiled programs actually call into at runtime. Installing only a JRE is enough to **run** an existing Java program, but not to compile one — `javac` is not included.
* **JDK (Java Development Kit)** — the full JRE, plus the tools needed to actually **write and compile** Java code: `javac` (the compiler), a debugger, `javadoc`, and other development tooling. A JDK is what's needed to develop Java software; a JRE alone is enough to merely run it.

| Need | Minimum required |
|---|---|
| Run an existing `.jar` or `.class` file | JRE |
| Compile `.java` source files with `javac` | JDK |
| Debug, generate documentation, use other dev tools | JDK |

> **Note:** Oracle stopped distributing a standalone JRE after Java 11 — modern Java distributions ship the JDK only, with `jlink` available to build a minimal custom runtime image if a JRE-sized footprint is specifically needed. The three-layer *conceptual* model above still holds regardless of how the installers are packaged today.

**C++ Comparison:** C++ has no equivalent layered bundling. A C++ toolchain is a compiler (e.g. `g++`) plus a standard library, invoked directly against the host machine — there is no intermediate bytecode format and therefore no separate "runtime engine" layer analogous to the JVM sitting between compiled output and the OS. Running a compiled C++ binary requires only the OS and whatever dynamic libraries it links against; there is nothing structurally equivalent to "needing a JRE to run it, or a JDK to build it."

---

## **Strings in Java**

### **1. What Is a String**

A `String` in Java is an object (`java.lang.String`), not a primitive — but it gets special language support (literal syntax, `+` concatenation) that primitives don't extend to other classes.

```java
String s1 = "hello";                 // string literal — stored in a special memory area called the string pool
String s2 = new String("hello");      // explicit object creation — bypasses the pool, always a new object

System.out.println(s1 == s2);         // false — different objects in memory
System.out.println(s1.equals(s2));     // true — same character content
```

`s1 == s2` being `false` here is the same reference-vs-content distinction covered in the Relational Operators section above and in `OOPS-Fundamentals.md`'s `equals()`/`hashCode()` section — `String` is a perfectly ordinary example of why `.equals()`, not `==`, is used to compare object content.

**The string pool:** string literals (not objects created with `new`) are interned — reused from a shared pool rather than allocated fresh every time an identical literal appears.

```java
String a = "hello";
String b = "hello";
System.out.println(a == b);   // true — both literals point to the SAME pooled object
```

### **2. Mutable vs Immutable Strings**

`String` objects are **immutable** — once created, a `String`'s content can never be changed. Every operation that looks like it modifies a string actually creates and returns a brand-new `String` object, leaving the original untouched.

```java
String s = "hello";
s.concat(" world");         // creates a NEW string "hello world" — but the result is discarded here!
System.out.println(s);       // still "hello" — s itself was never modified

s = s.concat(" world");      // must reassign to actually capture the new string
System.out.println(s);       // "hello world"
```

**Why immutability matters:**
- **String pool safety** — if strings were mutable, changing one variable's string could silently corrupt every other variable sharing the same pooled literal.
- **Thread safety** — an immutable object can be freely shared across threads with no risk of one thread seeing a partially-modified value.
- **Safe use as a `HashMap` key** — a mutable key whose `hashCode()` changed after insertion would make it unfindable in its own bucket afterward; immutability makes this impossible by construction.

### **3. StringBuilder and StringBuffer**

Since every `String` "modification" allocates a new object, repeatedly building up a string in a loop with `+=` is wasteful — each iteration discards the previous object entirely. `StringBuilder` (and `StringBuffer`) are genuinely **mutable** character sequences designed for exactly this situation.

```java
StringBuilder sb = new StringBuilder();
sb.append("hello");
sb.append(" world");
sb.insert(5, ",");
sb.reverse();

String result = sb.toString();   // convert back to an immutable String when done
```

```java
// Wasteful — creates a new String object on every single iteration
String s = "";
for (int i = 0; i < 1000; i++) {
    s += i;
}

// Efficient — mutates the same underlying buffer throughout
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append(i);
}
String s = sb.toString();
```

**`StringBuilder` vs `StringBuffer`:** identical API, one difference — `StringBuffer`'s methods are `synchronized` (thread-safe, at a performance cost), `StringBuilder`'s are not. `StringBuilder` is preferred by default in ordinary single-threaded code; `StringBuffer` is reached for specifically when the same buffer is genuinely being mutated from multiple threads.

**C++ Comparison:** `std::string` in C++ is mutable by default — `s += " world";` modifies `s` in place, with no immutability, no string pool, and therefore no `StringBuilder`-style companion class needed at all; the same `std::string` already supports efficient repeated appending directly. Java's `String` immutability (and the resulting need for `StringBuilder`) is a deliberate design trade-off C++ simply doesn't make the same way.

---

## **Wrapper Classes**

Java's 8 primitive types each have a corresponding wrapper class — an object that holds the same value inside a proper `Object`:

| Primitive | Wrapper Class |
|---|---|
| `byte` | `Byte` |
| `short` | `Short` |
| `int` | `Integer` |
| `long` | `Long` |
| `float` | `Float` |
| `double` | `Double` |
| `char` | `Character` |
| `boolean` | `Boolean` |

**Why they're needed:** generics and the Collections Framework (`ArrayList<T>`, `HashMap<K,V>`, and so on) work only with reference types — `ArrayList<int>` is not legal Java, but `ArrayList<Integer>` is, since `Integer` is a proper object. Wrapper classes also provide utility methods primitives can't have directly, like `Integer.parseInt(String)` (already used in the Type Conversion section above) and `Integer.MAX_VALUE`.

```java
Integer boxed = 5;              // autoboxing — int automatically wrapped into an Integer
int unboxed = boxed;             // auto-unboxing — Integer automatically converted back to int

ArrayList<Integer> list = new ArrayList<>();
list.add(10);                    // autoboxed to Integer automatically when added
int first = list.get(0);          // auto-unboxed automatically when read back out
```

**Pitfall — wrapper objects compare by reference with `==`, same as any other object:**

```java
Integer a = 200;
Integer b = 200;
System.out.println(a == b);        // false — two distinct Integer objects (outside the cache range below)

Integer c = 100;
Integer d = 100;
System.out.println(c == d);        // true! — Java caches Integer objects for values -128 to 127
```

This is a famous, genuinely confusing Java gotcha: small integers are cached and reused (so `==` happens to work by accident), but the exact same code with larger values silently breaks, since those fall outside the cached range and get freshly allocated. `.equals()`, not `==`, is the correct way to compare wrapper objects by value, every time — never rely on the caching behavior.

**C++ Comparison:** C++ has no wrapper-class need at all — templates operate directly on primitive types without any boxing step, so `std::vector<int>` stores actual `int` values contiguously, with none of Java's boxing/unboxing overhead or `==`-vs-`.equals()` distinction to worry about in the first place.

---

## **Methods in Java**

A method's signature is its name plus its parameter types (already relevant to Method Overloading, covered in `OOPS-Fundamentals.md`). Java methods always declare a return type (or `void`), and parameters are always passed the same way — see below.

```java
public int add(int a, int b) {
    return a + b;
}

public void greet(String name) {
    System.out.println("Hello, " + name);
}
```

**Varargs** — a method can accept a variable number of arguments of the same type, using `...`:

```java
public int sum(int... nums) {
    int total = 0;
    for (int n : nums) total += n;
    return total;
}
```

```java
sum(1, 2, 3);        // 6
sum(1, 2, 3, 4, 5);   // 15
sum();                // 0 — varargs can be called with zero arguments too
```

### **Java Is Always Pass-by-Value**

This is one of the most commonly misunderstood facts about Java: **every** argument passed to a method in Java is passed by value — including objects. What gets copied for an object argument is the **reference itself**, not the object it points to. This produces two behaviors that look contradictory until this distinction is clear:

```java
public void reassign(Point p) {
    p = new Point(99, 99);   // reassigns the LOCAL COPY of the reference — has no effect on the caller
}

public void mutate(Point p) {
    p.x = 99;                 // follows the copied reference to the SAME object, and changes its field
}
```

```java
Point original = new Point(1, 1);

reassign(original);
System.out.println(original.x);   // still 1 — reassigning the parameter did nothing to the caller's variable

mutate(original);
System.out.println(original.x);   // 99 — mutating through the reference DOES affect the shared object
```

`reassign` receives a **copy** of the reference — pointing that copy at a new object has no way to reach back and change what `original` itself points to. `mutate` receives that same copy, but follows it to the one shared object and changes a field on it — since both the caller's `original` and the method's `p` point at the identical object, that change is visible to both.

**C++ Comparison:** C++ genuinely supports three distinct parameter-passing modes — pass-by-value (`void f(Point p)`, a full independent copy of the object itself), pass-by-reference (`void f(Point &p)`, a true alias for the caller's variable, where reassigning `p` inside the function *does* change the caller's variable), and pass-by-pointer (`void f(Point *p)`). Java has no equivalent of C++'s pass-by-reference for reassignment purposes — Java's "pass-by-value of the reference" only ever allows mutating the *pointed-to* object's fields, never redirecting the caller's own variable to point somewhere else, the way `Point &p` genuinely would in C++.

---

## **Stack and Heap Memory**

Every running Java program uses two very differently-managed memory regions.

**Stack** — stores method call frames: local variables, method parameters, and (for objects) the **reference itself** — not the object's actual data. Each method call gets its own frame, pushed when the method starts and popped when it returns; stack memory is reclaimed automatically and deterministically the instant a method returns.

**Heap** — stores the actual objects and arrays that references point to. Objects on the heap are reclaimed only by the garbage collector, at some later, unpredictable time — not the instant they become unreachable (this is the same behavior already noted for anonymous objects in `OOPS-Fundamentals.md` section 6).

```java
void example() {
    int x = 5;                     // x: stored directly ON THE STACK (primitive)
    Point p = new Point(1, 2);      // p (the reference): ON THE STACK
                                     // the actual Point object: ON THE HEAP
}
```

```text
STACK                          HEAP
+----------------+             +------------------+
| x = 5          |             |  Point object    |
| p = 0xA1B2     |------------>|  { x: 1, y: 2 }  |
+----------------+             +------------------+
  (this frame is popped         (this object stays until the
   the instant example()        garbage collector determines
   returns)                     nothing references it anymore)
```

This is the same underlying model already touched on for pass-by-value above: `p` living on the stack is exactly what gets copied when `p` is passed to a method — the copy is a new stack entry holding the identical heap address, which is why mutating the object through either copy is visible everywhere, but reassigning one copy's address never affects the other.

**C++ Comparison:** The stack/heap split is conceptually identical in C++, but C++ additionally allows objects themselves (not just references to them) to live directly on the stack — `Point p(1, 2);` with no `new` allocates the whole `Point` object on the stack, with automatic, deterministic destruction when it goes out of scope. Java has no equivalent: every object created with `new` always lives on the heap, and a Java reference variable is always just a stack-resident pointer to it — there is no way to get a Java object to live directly in stack storage the way a C++ value-type local variable can.