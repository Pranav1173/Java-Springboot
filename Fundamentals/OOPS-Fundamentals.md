# OOPS Fundamentals (Java)

## Table of Contents

1. [Encapsulation](#1-encapsulation)
   - [1.1 Constructors](#11-constructors)
   - [1.2 The `static` Keyword](#12-the-static-keyword)
2. [Inheritance](#2-inheritance)
   - [2.1 Types of Inheritance](#21-types-of-inheritance)
3. [Polymorphism](#3-polymorphism)
   - [3.1 Types of Polymorphism](#31-types-of-polymorphism)
4. [Abstraction](#4-abstraction)
   - [4.1 Abstract Classes vs Interfaces](#41-abstract-classes-vs-interfaces)
5. [Classes and Objects](#5-classes-and-objects)
6. [Anonymous Objects](#6-anonymous-objects)
7. [The Object Class: equals(), hashCode(), and toString()](#7-the-object-class-equals-hashcode-and-tostring)

---

## 1. Encapsulation

### What It Is

Encapsulation means bundling data (fields) and the code that operates on that data (methods) into a single unit — a class — and restricting direct access to the internal state from outside that class. Instead of exposing fields directly, a class exposes controlled entry points (getters and setters) that decide what is allowed to happen to that data.

The core idea: an object's internal representation is nobody else's business. Other code should only interact with an object through the methods it chooses to expose.

### Why It Matters

Without encapsulation, any part of a program can reach into an object and set its fields to anything, including invalid states. Consider a bank account balance — if the field is public, any code anywhere can set it to a negative number, bypassing every rule the class was supposed to enforce. Encapsulation puts the class itself in charge of validating and protecting its own state.

Benefits:
- **Control** — the class decides what values are acceptable and what happens when they change.
- **Flexibility** — the internal representation can change later (e.g., storing a name as two fields instead of one) without breaking code that depends on the class, since external code only ever talked to getters/setters, not the fields themselves.
- **Debuggability** — if a field ends up with a wrong value, there is exactly one place (the setter) to check, instead of every line in the codebase that might have touched it directly.

### How to Achieve It in Java

Three ingredients, always used together:

1. Declare fields as `private` — this is the actual barrier. It means no code outside the class can read or write the field directly.
2. Provide `public` getter methods to read a field's value.
3. Provide `public` setter methods to modify a field's value — and validate inside the setter before accepting the new value.

```java
public class BankAccount {

    private double balance;
    private String accountHolder;

    // Getter — read access
    public double getBalance() {
        return balance;
    }

    // Setter — write access, with validation
    public void setBalance(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        this.balance = balance;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        if (accountHolder == null || accountHolder.isBlank()) {
            throw new IllegalArgumentException("Account holder name cannot be empty");
        }
        this.accountHolder = accountHolder;
    }
}
```

Usage from outside the class:

```java
BankAccount account = new BankAccount();
account.setAccountHolder("Pranav");
account.setBalance(5000.0);

System.out.println(account.getBalance());       // 5000.0

account.setBalance(-100);                        // throws IllegalArgumentException
```

Because `balance` is `private`, this line will not even compile from outside the class:

```java
account.balance = -100;   // compile error: balance has private access in BankAccount
```

This is the entire point — the invalid assignment is caught by the compiler, not discovered later at runtime as a mysterious bug.

### Access Modifiers Relevant to Encapsulation

| Modifier | Visible from |
|---|---|
| `private` | Only within the same class |
| (no modifier / package-private) | Same package only |
| `protected` | Same package, plus subclasses in other packages |
| `public` | Everywhere |

For encapsulation specifically, the pattern is almost always: fields `private`, getters and setters `public` (or narrower, if the class only needs to expose read access, in which case the setter is simply omitted).

### Read-Only Fields

Not every field needs a setter. If a value should never change after the object is constructed, provide only a getter:

```java
public class Employee {

    private final String employeeId;

    public Employee(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeId() {
        return employeeId;
    }
    // no setEmployeeId() — this field is effectively read-only after construction
}
```

The `final` keyword reinforces this at the language level: once assigned (in the constructor), `employeeId` can never be reassigned, even from inside the class itself.

### Getters and Setters

The `BankAccount` example earlier already used this pattern without naming it explicitly — it's worth naming directly since it's the single most common concrete shape encapsulation takes in everyday Java code. A **getter** is a method that returns a field's value (conventionally named `getFieldName()`, or `isFieldName()` for a `boolean`); a **setter** is a method that assigns a new value to a field (conventionally `setFieldName(value)`), typically after validating it.

```java
public class Person {

    private String name;
    private int age;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
        this.age = age;
    }
}
```

A getter and setter pair is not automatically "better" than a public field — a getter that returns the raw value with no logic, paired with a setter that assigns it with no validation, provides no actual protection beyond what a `public` field already gives, just with more typing. The real value of this pattern shows up the moment a setter validates (as `setAge` does above) or a getter computes something rather than returning a stored value directly (e.g., `getFullName()` returning `firstName + " " + lastName` without a `fullName` field ever existing) — at that point, callers are insulated from exactly how the class stores or derives its data, which is the actual point of encapsulation, not the getter/setter naming convention itself.

Many IDEs will auto-generate plain getters and setters like the `getName`/`setName` pair above — that generated code is a reasonable starting point, but it is worth deliberately asking, for each field, whether it needs a setter at all (see Read-Only Fields above) and whether the setter should validate anything before accepting a new value.

---

### 1.1 Constructors

A constructor is a special method that runs when an object is created with `new`. Its job is to put the object into a valid initial state — typically by assigning values to its fields, often with validation, the same way a setter would.

Key rules:
- A constructor has the exact same name as the class.
- A constructor has no return type — not even `void`.
- A constructor cannot be called directly like a normal method; it only runs via `new`.

### Default Constructor

If a class defines no constructor at all, Java silently provides a no-argument default constructor that does nothing beyond default-initializing fields (`0` for numeric types, `null` for objects, `false` for booleans).

```java
public class Point {
    private int x;
    private int y;
    // no constructor written — Java provides an implicit no-arg constructor
}

Point p = new Point();   // x = 0, y = 0
```

The moment you write even one constructor of your own, this implicit default constructor disappears. If you still want a no-argument option after adding a parameterized constructor, you must write it explicitly.

### Parameterized Constructor

A constructor that accepts arguments, used to initialize the object with specific values at creation time rather than leaving them at defaults.

```java
public class Point {

    private int x;
    private int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
```

```java
Point p = new Point(3, 7);
System.out.println(p.getX());   // 3
System.out.println(p.getY());   // 7
```

### The `this` Keyword in Constructors

In the example above, the parameter is named `x`, and the field is also named `x`. Inside the constructor body, a plain `x` would refer to the parameter (the closer, more local variable shadows the field of the same name). Writing `this.x` explicitly means "the field belonging to this object," resolving the ambiguity.

```java
public Point(int x, int y) {
    this.x = x;   // this.x is the field; x (right side) is the parameter
    this.y = y;
}
```

If the parameter names were different from the field names (e.g., `xCoord` and `yCoord`), `this` would not be strictly necessary — but many developers use it anyway for clarity and consistency, and it becomes mandatory the moment the names match, which is the common convention for constructors.

### Constructor Overloading

A class can have multiple constructors, as long as each has a different parameter list (different number or types of parameters). This is the same overloading rule that applies to regular methods.

```java
public class Point {

    private int x;
    private int y;

    // No-argument constructor — defaults to origin
    public Point() {
        this.x = 0;
        this.y = 0;
    }

    // Parameterized constructor
    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
```

```java
Point origin = new Point();        // uses no-arg constructor -> (0, 0)
Point custom = new Point(5, 9);    // uses parameterized constructor -> (5, 9)
```

### Constructor Chaining with `this(...)`

When one constructor's logic is a subset of another's, it can delegate to the other constructor instead of repeating the same assignment logic twice. `this(...)` calls another constructor of the same class, and must be the very first statement in the constructor body if used.

```java
public class Point {

    private int x;
    private int y;

    public Point() {
        this(0, 0);          // delegates to the parameterized constructor below
    }

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
```

This avoids duplicating the assignment logic in two places. If validation were later added to the parameterized constructor (e.g., rejecting negative coordinates), the no-argument constructor automatically benefits from it too, since it just calls through.

### Constructors and Encapsulation Working Together

Combining the two ideas from this section: a constructor is often the very first place validation happens, before a setter is even involved.

```java
public class BankAccount {

    private String accountHolder;
    private double balance;

    public BankAccount(String accountHolder, double initialBalance) {
        if (accountHolder == null || accountHolder.isBlank()) {
            throw new IllegalArgumentException("Account holder name cannot be empty");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
    }

    public double getBalance() { return balance; }
    public String getAccountHolder() { return accountHolder; }
}
```

```java
BankAccount acc = new BankAccount("Pranav", 1000.0);   // valid, constructs fine

BankAccount bad = new BankAccount("", -50);            // throws immediately —
                                                         // the invalid object is
                                                         // never allowed to exist
```

This is a stronger guarantee than validating only in setters: with validation in the constructor, there is no window in time where an invalid `BankAccount` object exists at all — it either constructs successfully in a valid state, or it never comes into existence.

### Note for C++ Background

Constructor syntax and the overloading/chaining rules above will feel familiar coming from C++ — the mechanics are nearly identical. Two differences worth knowing up front:

- Java has no destructor. Object cleanup is handled by the garbage collector, not by a symmetric method you write yourself. The closest Java equivalent for releasing resources deterministically is `try-with-resources` combined with `AutoCloseable`, not a destructor.
- Java has no copy constructor. Writing `Point p2 = p1;` in Java copies the reference, not the object — both variables point to the same object in memory. To create an actual independent copy, you write your own copy constructor manually (`public Point(Point other) { this.x = other.x; this.y = other.y; }`), or implement `Cloneable`. C++'s implicit member-wise copy constructor has no automatic counterpart in Java.
---

### 1.2 The `static` Keyword

### What It Is

`static` marks a member (a field, a method, a nested class, or a block) as belonging to the **class itself**, rather than to any individual object created from that class. A non-static field exists once per object — every `new` creates a fresh copy. A static field exists exactly once, period, no matter how many objects (including zero) are ever created.

The mental model: instance members live inside each object; static members live on the class, shared by everyone.

### Static Variables

A static variable is created once, when the class is first loaded, and every instance of the class shares that single copy. Changing it through one object is visible through every other object, because there is only ever one variable, not one per object.

```java
public class Counter {

    private static int totalCreated = 0;   // one copy, shared by every Counter object
    private int id;                         // one copy per Counter object

    public Counter() {
        totalCreated++;          // increments the single shared copy
        this.id = totalCreated;  // each object still gets its own unique id
    }

    public int getId() { return id; }

    public static int getTotalCreated() { return totalCreated; }
}
```

```java
Counter c1 = new Counter();
Counter c2 = new Counter();
Counter c3 = new Counter();

System.out.println(c1.getId());                  // 1
System.out.println(c2.getId());                  // 2
System.out.println(c3.getId());                  // 3
System.out.println(Counter.getTotalCreated());    // 3 — accessed via the class, not an object
```

Every object gets its own `id`, but there is exactly one `totalCreated` in existence, and all three constructors are incrementing that same variable. This is the standard way to track something across every instance of a class, such as a running count of objects created.

### Static Methods

A static method belongs to the class and can be called without creating any object at all — `Counter.getTotalCreated()` above never touched `c1`, `c2`, or `c3`. This is why utility and helper functions that don't need any per-object state are almost always written as static methods.

```java
public class MathUtils {

    public static int square(int n) {
        return n * n;
    }

    public static boolean isEven(int n) {
        return n % 2 == 0;
    }
}
```

```java
int result = MathUtils.square(5);       // 25 — no MathUtils object was ever created
boolean even = MathUtils.isEven(4);     // true
```

This is exactly how `Math.max(a, b)`, `Math.sqrt(x)`, `Integer.parseInt(s)`, and `Collections.sort(list)` from the standard library work — none of them require you to construct a `Math` or `Collections` object first, because none of them need any per-instance state to do their job.

### The Core Restriction: Static Context Cannot See Instance Members

A static method has no `this`, because it does not belong to any particular object — there may be zero objects of the class in existence when a static method runs. This means a static method cannot directly access instance (non-static) fields or call instance (non-static) methods, since there is no specific object to pull that data from.

```java
public class Example {

    private int instanceField = 10;
    private static int staticField = 20;

    public static void staticMethod() {
        System.out.println(staticField);      // fine — staticField belongs to the class
        // System.out.println(instanceField); // compile error: cannot access instance
                                                // field from a static context — which object's
                                                // instanceField would this even refer to?
    }

    public void instanceMethod() {
        System.out.println(staticField);      // fine — instance methods CAN see static members
        System.out.println(instanceField);    // also fine — this method belongs to a specific object
    }
}
```

The relationship only goes one direction: instance methods can freely read and write static fields (there is only one, so no ambiguity), but static methods cannot touch instance fields (there might be many, or none, so there is nothing specific to touch).

### Static Blocks

A static block runs exactly once, when the class is first loaded into memory — before `main` runs, before any object of that class is created, and before any static method on it is called for the first time. It is used to run initialization logic that a simple one-line field assignment cannot express, such as populating a lookup table or wrapping initialization that can throw a checked exception.

```java
public class Config {

    private static final Map<String, String> DEFAULTS;

    static {
        DEFAULTS = new HashMap<>();
        DEFAULTS.put("timeout", "30");
        DEFAULTS.put("retries", "3");
        DEFAULTS.put("region", "ap-south-1");
        System.out.println("Config loaded");   // runs once, at class-load time
    }

    public static String get(String key) {
        return DEFAULTS.get(key);
    }
}
```

```java
System.out.println(Config.get("timeout"));   // triggers class loading first time it's touched
// prints:
// Config loaded
// 30
```

`Config loaded` prints exactly once no matter how many times `Config.get(...)` is called afterward, and no matter how many other classes reference `Config` — class loading (and therefore the static block) happens only the first time the class is actually needed, and never again after that.

A class can have multiple static blocks; they run in the order they appear in the source file, top to bottom, as if they were concatenated into one block.

### Static Constants

The most common real-world use of `static` is combined with `final` to define a constant shared by the whole class — a value that never changes and does not need a separate copy per object.

```java
public class PhysicsConstants {
    public static final double GRAVITY = 9.8;
    public static final double SPEED_OF_LIGHT = 299_792_458.0;
}
```

```java
double force = mass * PhysicsConstants.GRAVITY;
```

Convention: constants declared `public static final` are named in `ALL_CAPS_WITH_UNDERSCORES`, and are accessed through the class name, never through an instance.

### Static Nested Classes

A nested class marked `static` does not hold an implicit reference to an instance of its enclosing class, unlike a regular (non-static) inner class. This is a large enough topic on its own to deserve full coverage in a later nesting/inner-classes section, but the essential distinction is: a static nested class behaves like a completely ordinary top-level class that simply happens to be declared inside another class for namespacing/organizational purposes, and it can be instantiated without ever creating an instance of the outer class.

```java
public class Outer {
    static class Node {         // static nested class — common in data structure implementations
        int value;
        Node next;
    }
}
```

```java
Outer.Node n = new Outer.Node();   // no Outer instance needed anywhere
```

### Real-World Uses of `static`

- **Utility/helper classes** — a class made entirely of static methods with no instance state at all, like `Math`, `Collections`, or a custom `StringUtils`. These classes are often given a `private` constructor specifically to prevent anyone from ever instantiating them, since instances would serve no purpose.
- **Constants** — `public static final` fields for values that are the same across the entire application (configuration keys, physical constants, fixed limits).
- **Counters and shared state across all instances** — the `Counter` example above; also used for things like generating unique IDs.
- **Factory methods** — a static method that constructs and returns an object, often used instead of (or alongside) a public constructor, especially when the constructor logic needs to vary or when you want a more descriptive method name than a bare `new`:

  ```java
  public class Point {
      private final int x, y;

      private Point(int x, int y) {
          this.x = x;
          this.y = y;
      }

      public static Point origin() {
          return new Point(0, 0);
      }

      public static Point of(int x, int y) {
          return new Point(x, y);
      }
  }
  ```

  ```java
  Point p1 = Point.origin();
  Point p2 = Point.of(3, 4);
  ```

- **Singleton pattern** — ensuring exactly one instance of a class exists across the whole application, using a private constructor plus a static field holding the one allowed instance and a static method to access it. This pattern is common enough to deserve its own dedicated section later in these notes rather than a shortened treatment here.
- **`main` method** — `public static void main(String[] args)` is itself static, precisely because the JVM needs to start running code before any object of your class has been created. There is no object yet when a Java program starts, so the entry point cannot be an instance method.

### Pitfalls

- Trying to access an instance field or call an instance method from inside a static method — this is a compile error, not a runtime one, but it is one of the first errors most people writing Java run into, usually while trying to call a helper method from `main` without realizing `main` is static and the helper is not.
- Mutable static state is effectively global, application-wide state, and inherits every problem that comes with global mutable state — in particular, if the same class is used from multiple threads, unsynchronized writes to a static field are a race condition, since every thread is reading and writing the exact same shared variable. A static counter incremented from multiple threads without synchronization can silently lose updates.
- Overusing `static` for convenience (to avoid passing an object around) tends to erode encapsulation and testability — static state is shared globally and cannot easily be swapped out or reset between tests, unlike an instance field that a fresh object naturally resets.
- Assuming a static method can be overridden the way an instance method can. It cannot — a static method with the same signature in a subclass **hides** the parent's version rather than overriding it, and which one runs is decided at compile time based on the reference type, not at runtime based on the actual object type the way real (instance-method) polymorphism works. This distinction becomes important once inheritance and polymorphism are covered later in these notes.

### Note for C++ Background

The core concept transfers directly — a `static` member in C++ also belongs to the class rather than any instance, and is shared across all objects, exactly as in Java. A few syntax and lifecycle differences worth knowing:

- In C++, a static data member must be declared inside the class but then **defined (and given storage) separately outside the class**, typically in a `.cpp` file: `int Counter::totalCreated = 0;`. Java has no such split — a static field is declared and initialized in one place, inline inside the class body, and the JVM handles allocating storage for it automatically.
- Java's static block is roughly analogous to initializing static members at namespace scope in C++, but Java's version is an explicit, ordered block of arbitrary code tied to class loading, which can contain loops, try/catch, and any other logic — not just a single initializer expression.
- C++ also allows free (non-member) functions at file/namespace scope, which don't need to belong to any class at all. Java has no equivalent — every piece of code must live inside some class, which is exactly why Java relies on static methods inside utility classes (`Math.sqrt`, `Collections.sort`) to fill the role that a free function would fill in C++.
---

## 2. Inheritance

### What It Is

Inheritance lets one class acquire the fields and methods of another class, forming an "is-a" relationship between them. The class being inherited from is the **superclass** (also called the parent or base class); the class doing the inheriting is the **subclass** (also called the child or derived class). A subclass automatically has access to everything its superclass exposes (subject to access modifiers), and can add new fields and methods of its own, or change the behavior of inherited methods.

The relationship this models is "is-a," not "has-a." A `Dog` **is an** `Animal` — inheritance fits. A `Car` **has an** `Engine` — that is composition (a field of type `Engine` inside `Car`), not inheritance. Reaching for inheritance where the relationship is really "has-a" is one of the most common design mistakes in object-oriented code; see the note on composition near the end of this section.

### Why It Matters

Without inheritance, every class that needs similar behavior has to duplicate that behavior from scratch. Consider a system with `Dog`, `Cat`, and `Bird` classes — all of them need a `name`, an `age`, and an `eat()` method. Writing that three separate times means fixing a bug in `eat()` later requires fixing it in three places, and adding a fourth animal means writing the same fields and method a fourth time.

Inheritance solves this by letting all three share a common `Animal` superclass that defines `name`, `age`, and `eat()` exactly once. Each subclass then only needs to define what's actually different about it.

### Basic Syntax: `extends`

```java
public class Animal {
    protected String name;
    protected int age;

    public Animal(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public void eat() {
        System.out.println(name + " is eating.");
    }
}

public class Dog extends Animal {
    public Dog(String name, int age) {
        super(name, age);   // calls Animal's constructor — explained below
    }

    public void bark() {
        System.out.println(name + " says woof!");
    }
}
```

```java
Dog d = new Dog("Rocky", 3);
d.eat();    // inherited from Animal — "Rocky is eating."
d.bark();   // defined in Dog itself — "Rocky says woof!"
```

`Dog` never wrote an `eat()` method of its own, yet `d.eat()` works — it was inherited directly from `Animal`. Notice also that `Dog` can read `name` directly (`name + " says woof!"`) without a getter, because `name` was declared `protected` in `Animal`, not `private` — see the `protected` section below for why that distinction matters here.

### The `super` Keyword

`super` refers to the superclass, used in two different ways:

1. **`super(...)`** — calls the superclass's constructor. Must be the very first statement in a subclass constructor if used explicitly.
2. **`super.methodName()`** or **`super.fieldName`** — calls a specific method or accesses a field from the superclass, most often used inside an overriding method that wants to extend rather than fully replace the parent's behavior.

```java
public class Animal {
    protected String name;

    public Animal(String name) {
        this.name = name;
    }

    public void describe() {
        System.out.println("This is an animal named " + name);
    }
}

public class Dog extends Animal {
    public Dog(String name) {
        super(name);   // (1) calls Animal(String name)
    }

    @Override
    public void describe() {
        super.describe();   // (2) runs Animal's version first
        System.out.println("Specifically, a dog.");
    }
}
```

```java
Dog d = new Dog("Rocky");
d.describe();
// This is an animal named Rocky
// Specifically, a dog.
```

`super.describe()` runs the parent's original method body, and then `Dog`'s override adds its own line afterward — this is how a subclass extends behavior rather than fully throwing it away.

### Constructor Chaining in Inheritance

Every subclass constructor must, in some way, call a superclass constructor — this always happens, whether written explicitly or not.

**Explicit:** the subclass writes `super(...)` itself, as in the `Dog` examples above.

**Implicit:** if a subclass constructor does not call `super(...)` at all, Java automatically inserts a call to the superclass's **no-argument** constructor as the very first line, invisibly.

```java
public class Animal {
    public Animal() {
        System.out.println("Animal constructed");
    }
}

public class Dog extends Animal {
    public Dog() {
        // no super(...) written here —
        // Java inserts super() automatically as the first line
        System.out.println("Dog constructed");
    }
}
```

```java
Dog d = new Dog();
// Animal constructed
// Dog constructed
```

This is why, in the very first example in this section, `Dog`'s constructor needed an explicit `super(name, age)` call: `Animal` only defined a parameterized constructor (`Animal(String name, int age)`), not a no-argument one. Without the explicit `super(name, age)` call, Java would try to insert an implicit `super()` — but no such no-argument constructor exists on `Animal`, so the code would fail to compile. **Whenever a superclass has no no-argument constructor, every subclass constructor must call `super(...)` explicitly, with matching arguments.**

The chain runs all the way up: constructing a `Dog` actually constructs `Animal` first (top of the hierarchy down to the most specific class), then returns control back down to finish `Dog`'s own constructor body. A three-level hierarchy (`Animal` → `Dog` → `Puppy`) would print its "constructed" messages in that same top-down order: `Animal`, then `Dog`, then `Puppy`.

### Method Overriding

Overriding lets a subclass provide its own implementation of a method that the superclass already defines, replacing (or, via `super.method()`, extending) the inherited behavior. The `@Override` annotation is not strictly required by the compiler, but should always be used — it makes the compiler verify that a matching method actually exists in the superclass, catching a large class of typos and signature mismatches at compile time instead of silently creating an unrelated new method.

```java
public class Animal {
    public String makeSound() {
        return "...";
    }
}

public class Dog extends Animal {
    @Override
    public String makeSound() {
        return "Woof!";
    }
}

public class Cat extends Animal {
    @Override
    public String makeSound() {
        return "Meow!";
    }
}
```

```java
Animal a1 = new Dog();
Animal a2 = new Cat();

System.out.println(a1.makeSound());   // "Woof!" — NOT "..."
System.out.println(a2.makeSound());   // "Meow!"
```

This is the payoff of overriding: even though both variables are declared with the type `Animal`, the actual method that runs is determined by the object's **real** type at runtime (`Dog` or `Cat`), not by the reference's declared type (`Animal`). This behavior — called dynamic dispatch, or runtime polymorphism — is the default for every instance method in Java, with no special keyword needed to enable it (contrast with C++'s `virtual` keyword, covered in the C++ note at the end of this section).

Overriding rules: the method name and parameter list must match exactly; the return type must be the same or a subtype of the original (covariant return); the access modifier cannot be more restrictive than the parent's version (a `public` method cannot be overridden as `protected`).

### Field Hiding vs Method Overriding

Fields do **not** participate in dynamic dispatch the way methods do — a subclass field with the same name as a superclass field **hides** the parent's field rather than overriding it, and which one is accessed is decided by the reference's declared type at compile time, not the object's actual type.

```java
public class Animal {
    public String category = "Animal";
}

public class Dog extends Animal {
    public String category = "Dog";   // hides Animal's category — does NOT override it
}
```

```java
Animal a = new Dog();
System.out.println(a.category);    // "Animal" — uses the declared type (Animal), not Dog

Dog d = new Dog();
System.out.println(d.category);    // "Dog" — declared type is Dog here
```

This is the single most common source of confusion when first learning inheritance: `a` and `d` point to the exact same object, yet `a.category` and `d.category` print different values, because field access is resolved by the compile-time reference type, while `makeSound()` in the previous example was resolved by the runtime object type. The practical takeaway: avoid giving a subclass field the same name as a superclass field — if the goal is to change what a field represents, that should be done through a method (which properly overrides), not by re-declaring a field with the same name.

### 2.1 Types of Inheritance

Java supports several structural shapes of inheritance between classes. Understanding these shapes is mostly about recognizing which one a given class hierarchy already is, and knowing which one Java does **not** allow for classes.

**Single Inheritance** — one subclass, one direct superclass. This is the simplest and most common shape, and every example so far in this section has been single inheritance.

```
Animal
  |
 Dog
```

```java
class Animal { }
class Dog extends Animal { }
```

**Multilevel Inheritance** — a chain of inheritance, where a subclass of one class becomes the superclass of another. Each class inherits everything from every class above it in the chain.

```
Animal
  |
 Dog
  |
Puppy
```

```java
class Animal {
    public void eat() { System.out.println("Eating..."); }
}

class Dog extends Animal {
    public void bark() { System.out.println("Barking..."); }
}

class Puppy extends Dog {
    public void whine() { System.out.println("Whining..."); }
}
```

```java
Puppy p = new Puppy();
p.eat();    // inherited from Animal (two levels up)
p.bark();   // inherited from Dog (one level up)
p.whine();  // defined in Puppy itself
```

`Puppy` has access to every method from both `Dog` and `Animal`, since inheritance is transitive up the whole chain — this is exactly what the constructor-chaining discussion above meant by "the chain runs all the way up": constructing a `Puppy` would run `Animal`'s constructor, then `Dog`'s, then `Puppy`'s, in that order.

**Hierarchical Inheritance** — multiple subclasses share the same single superclass. This is the shape used in the `Animal` / `Dog` / `Cat` example under Method Overriding above.

```
        Animal
       /      \
     Dog      Cat
```

```java
class Animal { }
class Dog extends Animal { }
class Cat extends Animal { }
```

Each subclass independently inherits from `Animal`, but `Dog` and `Cat` have no relationship to each other — a `Dog` is not a `Cat` and cannot access anything `Cat`-specific, even though both ultimately derive from the same parent.

**Multiple Inheritance (of classes) — Not Supported in Java**

Java deliberately does **not** allow a class to `extends` more than one class:

```java
class A { }
class B { }

class C extends A, B { }   // compile error — Java does not allow this
```

This is a deliberate language design choice, not an oversight. If a class could inherit from two superclasses that each define a method with the same signature but different bodies, the compiler would have no unambiguous way to decide which version the subclass should get — this is known as the **diamond problem**, and it is the exact issue Java sidesteps by allowing only a single direct superclass per class.

```
      A        B
       \      /
         C   <-- if both A and B define the same method,
                 which version does C inherit? Ambiguous.
```

Java instead achieves the practical benefits of multiple inheritance through **interfaces**, covered next.

**Multiple Inheritance (of type) — via Interfaces**

A class can implement any number of interfaces, even though it can extend only one class. This gives a class multiple "is-capable-of" relationships without the diamond-problem ambiguity, because interface methods (until Java 8) had no implementation body to conflict with each other in the first place, and even with Java 8's default methods, the language forces an explicit resolution if two interfaces provide conflicting default implementations, rather than picking one silently.

```java
interface Swimmer {
    void swim();
}

interface Flyer {
    void fly();
}

class Duck implements Swimmer, Flyer {
    @Override
    public void swim() { System.out.println("Duck is swimming"); }

    @Override
    public void fly() { System.out.println("Duck is flying"); }
}
```

```java
Duck d = new Duck();
d.swim();
d.fly();
```

`Duck` behaves as both a `Swimmer` and a `Flyer` simultaneously — something single-class inheritance alone could never express, since `Duck` can only `extends` one class but can `implements` as many interfaces as needed.

**Hybrid Inheritance** — any combination of the shapes above, typically hierarchical combined with multilevel, or single-class inheritance combined with multiple interface implementation. There is no dedicated Java syntax for "hybrid" — it simply falls out naturally from combining `extends` (single, up to one class) with `implements` (as many interfaces as needed).

```
        Animal
       /      \
     Dog      Cat
      |
   Puppy   (Puppy is multilevel from Dog, which is hierarchical from Animal — hybrid)
```

```java
class Animal { }
class Dog extends Animal { }
class Cat extends Animal { }
class Puppy extends Dog { }
```

### `protected` and Inheritance

Recall the access modifier table from the Encapsulation section: `protected` members are visible within the same package, **and** to subclasses even in a different package. This is exactly why `Animal`'s `name` and `age` fields were declared `protected` rather than `private` at the start of this section — a `private` field would not be directly visible inside `Dog` at all, even though `Dog extends Animal`. `private` means "only this exact class," with no exception for subclasses.

```java
public class Animal {
    private String secret = "hidden";
    protected String name;
}

public class Dog extends Animal {
    public void show() {
        System.out.println(name);     // fine — protected is visible to subclasses
        // System.out.println(secret);  // compile error — private is NOT visible,
                                          // even to a direct subclass
    }
}
```

This is the standard reason to reach for `protected` instead of `private`: fields or methods that a subclass genuinely needs direct access to, but that should still stay hidden from unrelated, non-subclass code outside the package.

### Preventing Inheritance with `final`

A class marked `final` cannot be extended at all — attempting to do so is a compile error. A method marked `final` can be inherited but cannot be overridden by any subclass.

```java
public final class ImmutablePoint {
    // no class can ever extend ImmutablePoint
}

// class ExtendedPoint extends ImmutablePoint { }   // compile error
```

```java
public class Animal {
    public final void breathe() {
        System.out.println("Breathing...");
    }
}

public class Dog extends Animal {
    // public void breathe() { }   // compile error — cannot override a final method
}
```

This is used when a class's design guarantees depend on its behavior never changing in a subclass — `String` itself is a `final` class in the Java standard library specifically so that code relying on `String`'s documented, immutable behavior can never be silently broken by someone extending it and overriding its methods.

### The `Object` Class — The Root of Everything

Every class in Java implicitly extends `java.lang.Object`, whether written explicitly or not. A class declared with no `extends` clause at all still inherits from `Object` automatically — there is no such thing as a Java class with zero superclass.

```java
public class Animal {
    // no "extends" written — but this is exactly equivalent to:
    // public class Animal extends Object {
}
```

This is why every object in Java already has methods like `toString()`, `equals(Object other)`, and `hashCode()` available, even on a brand-new class that defines nothing itself — they are inherited from `Object`, and are commonly overridden to provide type-specific behavior:

```java
public class Animal {
    protected String name;

    public Animal(String name) { this.name = name; }

    @Override
    public String toString() {
        return "Animal named " + name;
    }
}
```

```java
Animal a = new Animal("Rocky");
System.out.println(a);            // "Animal named Rocky" — uses the overridden toString()
System.out.println(a.toString()); // identical — System.out.println calls toString() internally
```

Without overriding `toString()`, `println(a)` would instead print `Object`'s default implementation, something like `Animal@1b6d3586` — the class name followed by a hash, which is rarely useful and is the reason overriding `toString()` is one of the most commonly recommended habits for any new class.

### Composition as an Alternative to Inheritance

Not every relationship should be modeled with inheritance, even when it might seem to fit at first glance. A common design guideline is "favor composition over inheritance" — when the relationship is really "has-a" rather than "is-a," give the class a field of the other type instead of extending it.

```java
// Inheritance (is-a) — appropriate here:
class Car extends Vehicle { }

// Composition (has-a) — appropriate here, NOT inheritance:
class Car {
    private Engine engine;   // Car HAS AN Engine, Car IS NOT an Engine
}
```

Reaching for inheritance where composition fits better tends to create fragile hierarchies — a `Car extends Engine` relationship would nonsensically imply a car can do everything an engine does (and be substitutable for one), which is not the actual relationship being modeled. This distinction becomes especially important once these notes reach interfaces and abstraction in more depth, since interfaces plus composition are often a more flexible substitute for what deep inheritance chains are otherwise reached for.

### Pitfalls

- Forgetting that a superclass without a no-argument constructor forces every subclass to call `super(...)` explicitly, with matching arguments — otherwise the implicit `super()` Java tries to insert does not exist, and the code fails to compile. This is the single most common inheritance-related compile error for anyone new to it.
- Confusing field hiding with method overriding. As shown above, fields resolve by the reference's declared type at compile time; methods resolve by the object's actual type at runtime. Giving a subclass field the same name as a superclass field is legal but rarely what's actually intended.
- Forgetting `@Override`. It costs nothing and catches real mistakes — a method intended to override a parent method, but with a slightly wrong signature (a typo, a wrong parameter type), silently becomes an unrelated new method without `@Override`, and the annotation is what turns that silent mistake into a compile error instead.
- Assuming multiple class inheritance is achievable through some workaround. It is not, by design — the diamond problem it would introduce is exactly what Java's single-superclass rule exists to prevent. Interfaces are the intended path to the same practical goal.
- Reaching for inheritance for code reuse alone, when the relationship being modeled is not genuinely "is-a." This tends to produce awkward hierarchies that don't reflect the actual domain — see Composition as an Alternative to Inheritance above.

### Note for C++ Background

- Java classes support only single inheritance (one direct superclass); C++ supports true multiple inheritance of classes directly (`class C : public A, public B`), which means C++ has to solve the diamond problem explicitly (via virtual inheritance), rather than sidestepping it at the language level the way Java does.
- Every instance method in Java is virtual (participates in dynamic dispatch) by default, with no keyword required — this is the opposite of C++, where a method is statically bound unless explicitly marked `virtual`. This is why `Animal a = new Dog(); a.makeSound();` in Java always calls `Dog`'s override with no extra syntax needed, while the equivalent C++ code would call `Animal`'s version unless `makeSound` had been declared `virtual` in the base class.
- Java has no direct equivalent of C++'s access-specifier inheritance (`public`/`protected`/`private` inheritance changing how inherited members are exposed further down the hierarchy) — in Java, a member's accessibility is fixed at the point it is declared and does not change as it passes through further subclasses.
- Every Java class implicitly derives from `Object`, giving every object common inherited behavior (`toString()`, `equals()`, `hashCode()`) for free. C++ has no universal base class — a C++ class with no explicit base class has no inherited members at all.
---

## 3. Polymorphism

### What It Is

Polymorphism — literally "many forms" — means the same method call or the same reference type can behave differently depending on context: either which arguments were passed (resolved once, at compile time), or which actual object a reference is pointing to (resolved fresh, every time, at runtime). Java has already used one form of this throughout the Inheritance section, in the `makeSound()` example: `Animal a = new Dog(); a.makeSound();` runs `Dog`'s version even though `a` is declared as `Animal`. Polymorphism is the general name for that behavior, and for its compile-time counterpart, overloading.

### Why It Matters

Polymorphism is what lets code be written against a general type once, and correctly handle every specific subtype that will ever exist — including ones that don't exist yet at the time the code is written.

```java
Animal[] animals = { new Dog(), new Cat(), new Dog() };

for (Animal a : animals) {
    System.out.println(a.makeSound());
}
```

This loop never mentions `Dog` or `Cat` by name, yet it correctly calls each object's own version of `makeSound()`. If a `Bird` class is added to the codebase six months later, this loop does not need to change at all — `Bird` just needs to extend `Animal` and override `makeSound()`, and the exact same loop already handles it correctly. This is the practical payoff: new subclasses can be introduced without touching the code that already works with the supertype, which is often summarized as "open for extension, closed for modification."

### 3.1 Types of Polymorphism

Java has two distinct kinds of polymorphism, resolved at two different times, by two entirely different mechanisms. Confusing which is which is one of the most common conceptual mistakes in early Java — the distinction matters because they behave differently the moment inheritance and overloading interact (see Pitfalls below).

**Compile-Time Polymorphism (Method Overloading)**

Multiple methods share the same name but differ in their parameter list (different number, types, or order of parameters). Which one gets called is decided by the compiler, once, based on the argument types visible at the call site — this is also called **static binding**.

```java
public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }

    public double add(double a, double b) {
        return a + b;
    }

    public int add(int a, int b, int c) {
        return a + b + c;
    }
}
```

```java
Calculator calc = new Calculator();
calc.add(2, 3);          // calls add(int, int)      -> 5
calc.add(2.5, 3.5);      // calls add(double, double) -> 6.0
calc.add(1, 2, 3);       // calls add(int, int, int)  -> 6
```

The compiler picks which `add` to call by looking at the argument types at each call site — this decision is baked into the compiled code and never changes at runtime, regardless of what kind of object is involved.

**Runtime Polymorphism (Method Overriding)**

A subclass provides its own implementation of a method already defined in its superclass (see Inheritance section 2's Method Overriding). Which version actually executes is decided fresh, every single call, based on the object's real type at runtime — this is **dynamic binding**, and it is the mechanism behind the `Animal`/`Dog`/`Cat` example above.

```java
public class Shape {
    public double area() {
        return 0.0;
    }
}

public class Circle extends Shape {
    private double radius;
    public Circle(double radius) { this.radius = radius; }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}

public class Square extends Shape {
    private double side;
    public Square(double side) { this.side = side; }

    @Override
    public double area() {
        return side * side;
    }
}
```

```java
Shape s1 = new Circle(2.0);
Shape s2 = new Square(3.0);

System.out.println(s1.area());   // 12.566... — Circle's version, not Shape's 0.0
System.out.println(s2.area());   // 9.0 — Square's version
```

Both `s1` and `s2` are declared as `Shape`, yet each calls its own actual class's `area()` implementation — the JVM looks up the correct method at the moment the call happens, based on what `s1` and `s2` actually point to, not based on their declared type.

### The Core Distinction: When the Decision Gets Made

| | Overloading | Overriding |
|---|---|---|
| Resolved by | Argument types at the call site | The object's actual type at runtime |
| Resolved when | Compile time | Every call, at runtime |
| Binding type | Static binding | Dynamic binding |
| Requires inheritance? | No | Yes |
| Method signature | Must differ (parameters) | Must match exactly |

This table is worth returning to whenever a polymorphism-related bug shows up — the vast majority trace back to expecting one row's behavior while the code is actually using the other.

### Upcasting and Downcasting

**Upcasting** — treating a subclass object as its superclass type — happens implicitly and is always safe, since every `Dog` genuinely is an `Animal`:

```java
Dog d = new Dog("Rocky", 3);
Animal a = d;         // upcasting — implicit, no cast needed, always safe
```

**Downcasting** — treating a superclass reference as a more specific subclass type — must be written explicitly, and is only safe if the object being cast actually is an instance of that subclass at runtime:

```java
Animal a = new Dog("Rocky", 3);
Dog d = (Dog) a;       // downcasting — explicit cast required
d.bark();              // now legal, since d is declared as Dog
```

Downcasting to the wrong type compiles fine but fails at runtime:

```java
Animal a = new Cat();
Dog d = (Dog) a;       // compiles, but throws ClassCastException at runtime —
                        // 'a' is actually a Cat, not a Dog
```

The safe way to downcast is to check first with `instanceof`:

```java
if (a instanceof Dog) {
    Dog d = (Dog) a;
    d.bark();
}
```

Since Java 16, `instanceof` can bind the cast variable directly in the same check, avoiding the separate explicit cast line entirely:

```java
if (a instanceof Dog d) {
    d.bark();   // 'd' is already the correctly-typed Dog reference here
}
```

### Polymorphism via Interfaces

Overriding is not limited to class inheritance — implementing an interface and providing method bodies for it is the same runtime-polymorphism mechanism, and is in fact the more common and more flexible way polymorphism shows up in real Java code, since a class can implement multiple interfaces even though it can extend only one class (see Inheritance section 2.1's Multiple Inheritance via Interfaces).

```java
interface Shape {
    double area();
}

class Circle implements Shape {
    private double radius;
    public Circle(double radius) { this.radius = radius; }
    public double area() { return Math.PI * radius * radius; }
}

class Square implements Shape {
    private double side;
    public Square(double side) { this.side = side; }
    public double area() { return side * side; }
}
```

```java
List<Shape> shapes = List.of(new Circle(2.0), new Square(3.0));
for (Shape s : shapes) {
    System.out.println(s.area());   // polymorphic call, resolved per actual object
}
```

This is functionally identical to the abstract-superclass version above — the choice between an interface and an abstract superclass for this kind of polymorphism is a design decision covered in more depth once these notes reach abstraction.

### Constructors Are Not Polymorphic

Constructors can be **overloaded** (a class can have several, with different parameter lists — see Encapsulation section 1.1), but they can never be **overridden**, because a constructor is not inherited at all — every class defines its own, and a subclass's constructor calls the superclass's constructor via `super(...)` rather than replacing it. There is no such thing as dynamic dispatch for constructors, since which constructor runs is always determined directly by which class's `new` expression is being executed, never by an object's runtime type the way an overridden method is.

### Pitfalls

- **Expecting overloading to behave like overriding when inheritance is involved.** This is the single most common source of confusion once both mechanisms are in play at once:

  ```java
  class Animal { }
  class Dog extends Animal { }

  class Handler {
      public void handle(Animal a) { System.out.println("Handling an Animal"); }
      public void handle(Dog d) { System.out.println("Handling a Dog"); }
  }
  ```

  ```java
  Handler h = new Handler();
  Animal a = new Dog();      // declared type Animal, actual type Dog

  h.handle(a);               // prints "Handling an Animal" — NOT "Handling a Dog"
  ```

  This surprises almost everyone the first time: `a` really does hold a `Dog`, but overload resolution is decided by the **declared/static type** of the argument (`Animal`) at compile time, not by its actual runtime type. This is fundamentally different from overriding, where `a.makeSound()` in the earlier example correctly used the runtime type. Overloading and overriding are resolved by two different mechanisms, and it is easy to unconsciously expect the more familiar (overriding) behavior everywhere.

- **`private` and `static` methods do not participate in dynamic dispatch.** A `private` method cannot be overridden at all (it isn't even visible to a subclass to override), and a `static` method with a matching signature in a subclass *hides* the parent's version rather than overriding it — this was already covered as a pitfall under the `static` keyword in Encapsulation section 1.2, and it resurfaces here because it means only ordinary, non-static, non-private instance methods get genuine runtime polymorphism.

- **Ambiguous overload resolution with autoboxing and varargs.** Java's overload resolution has a defined priority order (exact match, then widening primitive conversion, then autoboxing, then varargs), and it is possible to write overloads that compile but resolve to a surprising choice — for example, passing `null` to a method overloaded across multiple reference types is a compile error (ambiguous) unless the call is cast to disambiguate which overload is intended.

- **Downcasting without an `instanceof` check first**, risking a `ClassCastException` at runtime. The compiler cannot catch this — `(Dog) a` compiles fine no matter what `a` actually is, and only fails when that exact line executes with the wrong actual type.

- **Assuming a covariant return type change counts as overloading, not overriding.** A subclass overriding a method may narrow the return type to a subtype of the original return type (covariant return) — this is still overriding, following all of overriding's rules (dynamic dispatch, exact parameter match), not a separate overload.

### Note for C++ Background

- C++ also has both overloading and overriding, resolved the same way in principle — static binding for overloads, dynamic binding for overrides — but C++ requires the `virtual` keyword on the base class method for overriding to use dynamic dispatch at all. Without `virtual`, C++ resolves the call statically based on the declared pointer/reference type, which is closer to how Java's overloading resolution behaves than how Java's overriding behaves — this is the same distinction already flagged in the Inheritance section's C++ note, restated here because it directly explains why the `handle(Animal)` / `handle(Dog)` pitfall above would need to be reasoned about differently in C++ depending on whether `virtual` was used.
- C++ function overloading follows broadly similar rules to Java's (match by parameter list), but C++ additionally allows operator overloading (defining what `+`, `==`, and similar operators mean for a custom type), which Java does not support at all — every operator's meaning in Java is fixed by the language for built-in types only.
- C++'s dynamic dispatch always costs a virtual table lookup, which is opt-in per method via `virtual`. Java's JVM performs similar dispatch for every non-static, non-private, non-final instance method by default, and modern JVMs apply aggressive runtime optimizations (such as inlining a call site that has only ever been observed to resolve to one actual type) to reduce the practical cost of this default — a detail that matters for performance discussions but not for correctness.
---

## 4. Abstraction

### What It Is

Abstraction means exposing only the essential behavior of something, while hiding how that behavior is actually implemented. It answers a different question than encapsulation does: encapsulation is about **protecting** an object's internal state from outside interference; abstraction is about **simplifying** what the outside world even needs to know about an object in the first place. A driver only needs to know that pressing the accelerator makes a car go faster — not how fuel injection, combustion timing, or the throttle body actually accomplish that. The car exposes "accelerate," and hides everything underneath it.

In Java, abstraction is expressed through two language features: **abstract classes** and **interfaces**, both built around the same core idea — defining *what* a class must be able to do, without necessarily saying *how*.

### Why It Matters

Abstraction lets code be written against a description of behavior rather than a specific implementation. This is what made the `Shape` example in the Polymorphism section work at all: the loop calling `s.area()` only needs to know that every `Shape` *can* compute an area — it does not need to know, or care, whether that shape is a circle, a square, or something invented next year. Every one of those calculations is different underneath, but the abstraction (`area()`) is the same.

This also has a direct design consequence: a class that is too abstract to be usable on its own (there is no such thing as "just a generic Shape" with no concrete dimensions) can still be declared, referenced, and reasoned about — Java gives this idea an explicit name and syntax, rather than leaving it as an informal convention.

### The `abstract` Keyword — Abstract Classes

A class marked `abstract` cannot be instantiated directly with `new`, even if it has no abstract methods at all. It exists specifically to be extended.

```java
public abstract class Shape {
    protected String name;

    public Shape(String name) {
        this.name = name;
    }

    public void describe() {
        System.out.println("This shape is called " + name);
    }
}
```

```java
Shape s = new Shape("Generic");   // compile error — cannot instantiate an abstract class
```

Notice this abstract class still has a constructor, a field, and a fully implemented method (`describe()`) — being `abstract` only blocks direct instantiation; it does not require every member to be incomplete. A subclass's constructor still calls this constructor via `super(...)`, exactly as with any other inheritance (see Inheritance section 2).

```java
public class Circle extends Shape {
    private double radius;

    public Circle(double radius) {
        super("Circle");   // still calls the abstract class's constructor
        this.radius = radius;
    }
}
```

```java
Circle c = new Circle(2.0);
c.describe();   // "This shape is called Circle" — inherited directly, nothing abstract about it
```

### The `abstract` Keyword — Abstract Methods

An abstract method declares a method's signature with no body at all, ending in a semicolon instead of `{ }`. It is a promise: "every concrete subclass of this class must provide an implementation for this," without specifying what that implementation should be.

```java
public abstract class Shape {
    protected String name;

    public Shape(String name) {
        this.name = name;
    }

    public abstract double area();   // no body — every subclass must implement this

    public void describe() {
        System.out.println(name + " has an area of " + area());
    }
}
```

```java
public class Circle extends Shape {
    private double radius;

    public Circle(double radius) {
        super("Circle");
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}

public class Square extends Shape {
    private double side;

    public Square(double side) {
        super("Square");
        this.side = side;
    }

    @Override
    public double area() {
        return side * side;
    }
}
```

```java
Circle c = new Circle(2.0);
c.describe();   // "Circle has an area of 12.566..."

Square sq = new Square(3.0);
sq.describe();  // "Square has an area of 9.0"
```

`describe()` is written once, in `Shape`, and it calls `area()` without knowing which subclass it will actually run against — this is runtime polymorphism (Polymorphism section 3) built directly on top of an abstraction contract. If a class extends `Shape` but does not implement `area()`, that subclass must itself be declared `abstract` too — the obligation to implement `area()` simply passes down to whichever class is the first concrete (non-abstract) one in the chain.

**Rules governing abstract methods:**
- A class with even one abstract method must itself be declared `abstract`, even if every other method in it is fully implemented.
- An abstract method cannot be `private` (a subclass could never override something it cannot see), cannot be `static` (static methods do not participate in dynamic dispatch — see Encapsulation section 1.2 and Polymorphism section 3), and cannot be `final` (a `final` method can never be overridden, which directly contradicts the entire purpose of declaring it abstract).
- An abstract class is not required to have any abstract methods at all — see the first `Shape` example above, which was abstract purely to prevent direct instantiation of an intentionally incomplete concept.

### Interfaces as Pure Abstraction

An interface takes abstraction further: historically, every method in an interface was implicitly abstract (no body allowed at all), and every field was implicitly `public static final` (a constant, not an instance field). A class does not `extend` an interface — it `implements` one, and in doing so promises to provide bodies for every method the interface declares.

```java
public interface Drawable {
    void draw();          // implicitly public and abstract — no body allowed
}

public class Circle implements Drawable {
    private double radius;
    public Circle(double radius) { this.radius = radius; }

    @Override
    public void draw() {
        System.out.println("Drawing a circle of radius " + radius);
    }
}
```

```java
Drawable d = new Circle(2.0);
d.draw();   // "Drawing a circle of radius 2.0"
```

A class can implement any number of interfaces (Inheritance section 2.1's "Multiple Inheritance via Interfaces"), which is exactly why interfaces are the more common vehicle for abstraction in real Java code — a class can only ever extend one abstract class, but it can implement `Drawable`, `Comparable`, and `Serializable` all at once.

### Default and Static Methods in Interfaces (Java 8+)

Since Java 8, an interface can include **default methods** — methods with an actual body, providing a shared implementation that implementing classes inherit automatically but may still override if needed. This softened the old "interfaces can never have implementation" rule, primarily to let existing interfaces gain new methods without breaking every class that already implemented them.

```java
public interface Drawable {
    void draw();

    default void highlight() {
        System.out.println("Highlighting before drawing...");
        draw();
    }
}
```

```java
Circle c = new Circle(2.0);
c.highlight();
// Highlighting before drawing...
// Drawing a circle of radius 2.0
```

`Circle` never wrote a `highlight()` method itself, yet `c.highlight()` works, because it was inherited from the interface's default implementation — the same inheritance-of-behavior idea used throughout this file, just coming from an interface instead of a class.

Interfaces can also declare `static` methods, called through the interface name directly, entirely independent of any implementing class or instance:

```java
public interface Drawable {
    void draw();

    static Drawable blank() {
        return () -> System.out.println("Nothing to draw");   // a lambda implementing draw()
    }
}
```

```java
Drawable d = Drawable.blank();
d.draw();   // "Nothing to draw"
```

**The diamond problem, reconsidered.** Inheritance section 2.1 explained that Java disallows multiple class inheritance specifically to avoid the diamond problem. Default methods reopen a narrow version of that same risk: if a class implements two interfaces that both provide a default method with the same signature, Java cannot silently pick one — the implementing class is forced to override that method explicitly and resolve the conflict itself (optionally calling one specific parent's version via `InterfaceName.super.methodName()`), rather than the ambiguity being allowed to pass silently the way it would if Java guessed on the programmer's behalf.

### 4.1 Abstract Classes vs Interfaces

Both express "here is a contract; something else provides the details," but they differ enough in capability and intent that choosing between them is a real design decision, not a stylistic preference.

| | Abstract Class | Interface |
|---|---|---|
| Keyword | `extends` | `implements` |
| Multiple inheritance | No — only one abstract class per class | Yes — a class may implement many interfaces |
| Constructors | Yes | No |
| Instance fields (state) | Yes | No — only `public static final` constants |
| Method bodies allowed | Yes, freely mixed with abstract methods | Only via `default` or `static` (Java 8+) |
| Access modifiers on methods | Any (`public`, `protected`, etc.) | Implicitly `public` (for abstract/default methods) |
| Represents | "is-a," with shared state and partial implementation | "can-do," a capability or role, usually with no shared state |

**When to reach for an abstract class:** subclasses share meaningful state or common implementation logic that would otherwise be duplicated — the first `Shape` example, where `describe()` and the `name` field are genuinely shared, is a good fit.

**When to reach for an interface:** the goal is describing a capability that unrelated classes might all have, with no shared state implied — `Drawable`, `Comparable`, and `Serializable` are capabilities that a `Circle`, a `String`, and a `Report` could all plausibly have in common, despite having nothing else to do with each other and no sensible common superclass.

It is also entirely normal, and common, to combine both: a class can extend one abstract class for its shared implementation while also implementing several interfaces for additional capabilities.

```java
public abstract class Shape {
    public abstract double area();
}

public interface Drawable {
    void draw();
}

public class Circle extends Shape implements Drawable {
    private double radius;
    public Circle(double radius) { this.radius = radius; }

    @Override
    public double area() { return Math.PI * radius * radius; }

    @Override
    public void draw() { System.out.println("Drawing a circle"); }
}
```

### Pitfalls

- **Trying to instantiate an abstract class directly**, even one with no abstract methods at all — `abstract` alone blocks `new`, regardless of how "complete" the class's implementation looks.
- **Forgetting to implement every abstract method in a concrete subclass.** The compiler catches this — a class that extends an abstract class (or implements an interface) but leaves any abstract method unimplemented must itself be declared `abstract`, or the code fails to compile.
- **Declaring an abstract method as `private`, `static`, or `final`.** All three are compile errors, for the reasons given above — each one contradicts what "a subclass must override this" actually requires.
- **Assuming an abstract class needs no constructor** because it can never be instantiated directly. It still can, and often should, have one — subclass constructors call it via `super(...)` exactly as with any other superclass (Inheritance section 2), and it is the natural place to initialize fields that every subclass shares.
- **Assuming interfaces can never hold state**, and then being surprised that `public static final` fields are legal in an interface. They are constants shared by every implementing class, not per-instance fields — an interface still cannot give implementing objects their own independent instance state.
- **Ignoring a default-method conflict between two implemented interfaces**, and expecting the compiler to guess which one to use. It will not — this is a compile error requiring an explicit override, exactly as described above.

### Note for C++ Background

- C++ has no `abstract` keyword and no separate `interface` concept — both ideas are expressed with the same mechanism: a class containing at least one **pure virtual function** (`virtual void draw() = 0;`) cannot be instantiated, exactly like a Java abstract class with an abstract method. A C++ "interface" is simply a class made up entirely of pure virtual functions with no data members — a convention, not a distinct language feature the way Java's `interface` keyword is.
- Because C++ supports true multiple inheritance of classes (Inheritance section 2.1's C++ note), a C++ class can inherit from several of these interface-like abstract classes directly, without needing a separate mechanism the way Java needs `implements` alongside single-class `extends`. This also means C++ inherits the diamond problem risk in that scenario more directly than Java does, requiring virtual inheritance to resolve shared base classes when it comes up.
- Java's `default` interface methods (Java 8+) are a closer match to C++'s ordinary virtual functions with a provided implementation — both let a "contract" type supply real, inherited behavior rather than a pure obligation to override.
---

## 5. Classes and Objects

### Theory

A **class** is a blueprint — a template describing what fields (state) and methods (behavior) something will have, without actually being a usable thing itself. An **object** is a concrete instance created from that blueprint, with its own independent copy of the instance fields the class describes. Every example throughout this file so far has been using classes and objects without pausing to name the distinction directly — `class Animal { ... }` is the blueprint; `new Animal("Rocky")` produces one actual object built from it.

Multiple objects created from the same class share the same structure (the same fields, the same methods) but hold entirely independent state — changing one object's fields never affects another object of the same class.

```java
public class Person {
    String name;
    int age;
}
```

```java
Person p1 = new Person();
p1.name = "Alice";
p1.age = 30;

Person p2 = new Person();
p2.name = "Bob";
p2.age = 25;

System.out.println(p1.name);   // Alice — unaffected by p2
System.out.println(p2.name);   // Bob
```

`p1` and `p2` are both `Person` objects, built from the identical `Person` class, but they are two separate objects living at two separate locations, each with its own `name` and `age`.

### Practical

A slightly fuller example, closer to how a class is actually written in practice — fields kept private (Encapsulation, section 1), a constructor to initialize state (section 1.1), and methods providing behavior:

```java
public class Car {

    private String model;
    private int speed;

    public Car(String model) {
        this.model = model;
        this.speed = 0;
    }

    public void accelerate(int amount) {
        speed += amount;
    }

    public void describe() {
        System.out.println(model + " is going " + speed + " km/h");
    }
}
```

```java
Car car1 = new Car("Civic");
Car car2 = new Car("Model 3");

car1.accelerate(40);
car2.accelerate(100);

car1.describe();   // Civic is going 40 km/h
car2.describe();   // Model 3 is going 100 km/h
```

Every `new Car(...)` call produces a fully independent object — `car1.accelerate(40)` has no effect whatsoever on `car2`'s `speed`, even though both objects were built from the exact same `Car` class and the exact same `accelerate` method body.

### Note for C++ Background

The class/object distinction itself transfers directly — a C++ `class` or `struct` is the same kind of blueprint, and `Car car1("Civic");` produces the same kind of independent instance. The meaningful difference is *where* objects live by default: `new Car("Civic")` in Java always allocates the object on the heap, and `car1` is a reference to it — there is no way to get Java value semantics, where the object itself lives directly in a variable's storage the way `Car car1("Civic");` does in C++ without `new`. This is why passing an object in Java always passes a copy of the reference (see the Methods section of `Java-Fundamentals.md` for the full pass-by-value discussion), while passing a C++ object by value genuinely copies the whole object unless a reference (`&`) or pointer is used deliberately instead.

---

## 6. Anonymous Objects

An anonymous object is created and used inline, in a single expression, without ever being assigned to a variable — there is no name to refer back to it afterward, hence "anonymous."

```java
new Car("Civic").describe();
```

This constructs a `Car`, immediately calls `describe()` on it, and then the object is never referenced again. Compare with the named version:

```java
Car temp = new Car("Civic");
temp.describe();
```

Both produce identical behavior — the anonymous version simply skips giving the object a name, which is reasonable specifically when the object is genuinely only needed once and there is no reason to keep a handle to it afterward.

**Common use case — a throwaway argument:**

```java
processOrder(new Order("Book", 3));
```

Here the `Order` object exists purely to be handed to `processOrder` and is never needed again by name — creating a named local variable first (`Order o = new Order(...); processOrder(o);`) would add a line of code that buys nothing.

**Pitfall — the object becomes immediately eligible for garbage collection.** Since nothing holds a reference to an anonymous object after the expression that created it finishes, it becomes unreachable the moment that expression completes, and the garbage collector is free to reclaim it at some later point. This is invisible and harmless for genuinely one-shot uses like the examples above, but reaching for an anonymous object when the intention was actually to keep using it later is a mistake with no compiler warning — the code compiles fine, and the object is simply gone, with no way to get a reference back to it.

### Note for C++ Background

C++ also has temporary (unnamed) objects — `Car("Civic").describe();` constructs a temporary `Car` and calls `describe()` on it, conceptually the same idea. The lifetime rule is what differs sharply: a C++ temporary is destroyed **deterministically**, at the end of the full expression it was created in — its destructor runs at a precise, predictable point. A Java anonymous object has no destructor and no guaranteed reclamation moment at all; it simply becomes eligible for garbage collection, which runs on its own schedule, at some later time the program does not control or predict.

---

## 7. The Object Class: equals(), hashCode(), and toString()

Every class in Java implicitly extends `java.lang.Object` (Inheritance section 2's "The `Object` Class" already introduced this and covered `toString()`). This section covers `equals()` and `hashCode()`, the two methods most commonly overridden alongside it, and why they must be overridden together, not independently.

### The Default Behavior

Without any overrides, `equals()` behaves identically to `==` for objects — it checks whether two references point to the exact same object in memory, not whether they represent the same logical value.

```java
public class Point {
    int x, y;
    public Point(int x, int y) { this.x = x; this.y = y; }
}
```

```java
Point p1 = new Point(1, 2);
Point p2 = new Point(1, 2);

System.out.println(p1 == p2);          // false — different objects in memory
System.out.println(p1.equals(p2));      // false — default equals() just delegates to ==
```

Even though `p1` and `p2` represent "the same point" by any reasonable definition, Java has no way to know that without being told — `equals()` must be overridden to define what "equal" actually means for this class.

### Overriding equals()

```java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;                          // same object — trivially equal
    if (obj == null || getClass() != obj.getClass()) return false;  // different type — never equal
    Point other = (Point) obj;
    return this.x == other.x && this.y == other.y;          // compare actual field values
}
```

```java
System.out.println(p1.equals(p2));   // true, now that equals() checks x and y directly
```

### Why hashCode() Must Be Overridden Alongside equals()

Hash-based collections (`HashMap`, `HashSet`, `HashSet`'s cousins) do not scan every element to check equality — they use `hashCode()` to decide which internal bucket an object belongs to, and only compare objects with `equals()` against others already in that same bucket. This makes lookups fast, but it depends entirely on one contract being honored: **objects that are `equals()` to each other must return the same `hashCode()`.**

If `equals()` is overridden without also overriding `hashCode()`, two logically equal objects can still be placed into *different* buckets (since the inherited, un-overridden `hashCode()` is still based on memory identity, not field values) — breaking `HashSet`/`HashMap` in a way that is easy to miss, because it doesn't throw an exception, it just silently gives wrong answers.

```java
// equals() overridden above, but suppose hashCode() is NOT overridden:
Set<Point> points = new HashSet<>();
points.add(new Point(1, 2));
points.add(new Point(1, 2));   // logically the same point as above

System.out.println(points.size());
// WITHOUT overriding hashCode(): likely prints 2 — the set doesn't recognize
// them as duplicates, because they landed in different buckets despite equals()
// saying they're equal
```

**The fix — override `hashCode()` to be consistent with `equals()`:**

```java
@Override
public int hashCode() {
    return Objects.hash(x, y);   // combines both fields into one hash value
}
```

```java
Set<Point> points = new HashSet<>();
points.add(new Point(1, 2));
points.add(new Point(1, 2));

System.out.println(points.size());   // 1 — correctly recognized as a duplicate, now that
                                       // equal points also produce equal hash codes
```

`Objects.hash(...)` (from `java.util.Objects`) is the standard, easy way to combine several fields into one hash code without writing the combining arithmetic by hand.

### The Contract, Stated Plainly

- If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()` **must** also be true.
- The reverse is **not** required: two objects can have the same `hashCode()` without being `equals()` — this is called a hash collision, and hash-based collections are already designed to handle it (by falling back to `equals()` within a bucket) — it is only the first direction of the contract that must never be violated.

### toString()

Already introduced in Inheritance section 2 — included here for completeness alongside its two companions, since all three are the standard trio to consider overriding together on a new class:

```java
@Override
public String toString() {
    return "Point(" + x + ", " + y + ")";
}
```

```java
System.out.println(p1);   // Point(1, 2) — instead of the default Point@1b6d3586
```

### Note for C++ Background

C++ has no universal base class and therefore no automatic default for any of these three (Inheritance section 2's C++ note already covers the missing universal base class itself). The closest equivalents are all opt-in, written explicitly per class:

- **`equals()`** maps to overloading `operator==` — C++ has no default `==` for a class at all unless the compiler generates one (C++20's `= default` comparison, or a hand-written overload).
- **`hashCode()`** maps to specializing `std::hash<T>` for a custom type, which is what `std::unordered_map`/`std::unordered_set` consult to bucket objects — conceptually identical to Java's `hashCode()` contract, including the same requirement that equal objects must hash identically.
- **`toString()`** has no single standard equivalent — overloading `operator<<` for `std::ostream` is the conventional way to give a class a printable representation, used as `cout << obj`.

The practical difference worth remembering: skipping all three in C++ simply means the feature (equality checking, hashing, printing) isn't available for that type without extra work — nothing crashes, but also nothing quietly falls back to memory-address comparison the way Java's inherited `Object` defaults do.