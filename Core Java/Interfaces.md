# Interfaces (Java)

## Table of Contents

1. [What Is an Interface?](#1-what-is-an-interface)
2. [Need for Interfaces](#2-need-for-interfaces)
3. [Abstract Keyword in Interfaces](#3-abstract-keyword-in-interfaces)
4. [Types of Interfaces](#4-types-of-interfaces)
5. [More on Interfaces](#5-more-on-interfaces)
6. [Inner Class](#6-inner-class)
7. [Anonymous Inner Class](#7-anonymous-inner-class)
8. [Abstract and Anonymous Inner Classes](#8-abstract-and-anonymous-inner-classes)
9. [What Is Enum?](#9-what-is-enum)
10. [Using Enum with if and switch](#10-using-enum-with-if-and-switch)
11. [Enum Class](#11-enum-class)
12. [What Is an Annotation?](#12-what-is-an-annotation)
13. [Functional Interfaces](#13-functional-interfaces)
14. [Lambda Expressions](#14-lambda-expressions)
15. [Lambda Expression with Return Value](#15-lambda-expression-with-return-value)

---

## 1. What Is an Interface?

An interface defines a **contract** — a set of methods a class promises to implement, without (traditionally) providing any implementation itself. This is pure abstraction (see the OOP notes' Abstraction section): an interface says *what* something must be able to do, never *how*.

```java
interface Drawable {
    void draw();
}

class Circle implements Drawable {
    @Override
    public void draw() {
        System.out.println("Drawing a circle");
    }
}
```

```java
Drawable d = new Circle();
d.draw();   // "Drawing a circle"
```

A class uses `implements`, not `extends`, to fulfil an interface's contract — and, as the OOP notes' Inheritance section already covers, a class can `implements` any number of interfaces at once, even though it can `extends` only one class.

---

## 2. Need for Interfaces

Without interfaces, code that needs to work with several unrelated types the same way would have no shared type to write against. Interfaces solve this by letting unrelated classes all declare the same capability.

```java
interface Payable {
    double calculatePay();
}

class Employee implements Payable {
    public double calculatePay() { return 5000.0; }
}

class Contractor implements Payable {
    public double calculatePay() { return 3000.0; }
}
```

```java
List<Payable> payables = List.of(new Employee(), new Contractor());
double total = 0;
for (Payable p : payables) {
    total += p.calculatePay();   // works identically for both, despite no shared superclass
}
```

`Employee` and `Contractor` share no meaningful common ancestor (beyond `Object`), yet both can be treated as `Payable` — this is exactly the "many forms" idea from the OOP notes' Polymorphism section, achieved through a shared contract rather than a shared inheritance chain. This is also how Java achieves the practical benefit of multiple inheritance (a class implementing several unrelated capabilities) without the diamond-problem risk that multiple *class* inheritance would introduce.

---

## 3. Abstract Keyword in Interfaces

Every method declared in an interface is **implicitly `public` and `abstract`**, whether those keywords are written or not — this was the *only* thing an interface could contain before Java 8 (default/static methods, covered in section 5, came later).

```java
interface Drawable {
    void draw();                    // implicitly: public abstract void draw();
}

// Writing it out explicitly is legal but redundant — nobody does this in practice:
interface DrawableExplicit {
    public abstract void draw();
}
```

This connects directly to the OOP notes' Abstraction section, which covers `abstract` classes and methods in depth: an interface method is conceptually the same kind of "no body, must be implemented by a concrete subclass" obligation as an `abstract` method on an `abstract class` — the difference is that in a plain interface (pre-default-methods), **every** method is automatically abstract, with no way to opt out, whereas an `abstract class` can freely mix abstract and fully-implemented methods side by side.

---

## 4. Types of Interfaces

**Normal interface** — declares more than one abstract method, as in every example above.

**Functional interface** — declares exactly **one** abstract method (a "Single Abstract Method," or SAM, interface). This is the kind of interface a lambda expression can implement (sections 13–15).

```java
@FunctionalInterface
interface Calculator {
    int operate(int a, int b);
}
```

**Marker interface** — declares **no** methods at all. Implementing a marker interface conveys metadata about a class (a tag saying "this class has property X") rather than requiring any specific behavior. `java.io.Serializable` is the canonical example — implementing it tells the JVM's serialization machinery "objects of this class are allowed to be serialized," with no method to actually implement.

```java
interface Serializable { }   // this is literally how the JDK defines it — zero methods

class User implements Serializable {
    String name;
    // no method required by Serializable — implementing it is purely a marker/flag
}
```

Annotations (section 12) have largely replaced marker interfaces for new code, since an annotation can carry additional metadata (values, parameters) that a bare marker interface cannot — but `Serializable` and a handful of other long-established marker interfaces remain in wide use for backward compatibility.

---

## 5. More on Interfaces

Since Java 8, an interface can also declare **default methods** (with a body, inherited automatically but overridable) and **static methods** (called on the interface itself). The OOP notes' Abstraction section already covers both in depth, including the diamond-problem-avoidance discussion for conflicting default methods — summarized briefly here for interface completeness:

```java
interface Greeter {
    void greet();                                   // abstract — must be implemented

    default void greetLoudly() {                     // default — inherited automatically
        greet();
        System.out.println("(said loudly!)");
    }

    static Greeter silent() {                         // static — called via Greeter.silent()
        return () -> {};                                // lambda implementing greet() with an empty body
    }
}
```

**Interface fields are always implicitly `public static final`** (constants) — an interface cannot declare genuine per-instance state the way a class can:

```java
interface Config {
    int MAX_RETRIES = 3;   // implicitly public static final — a constant, not a per-object field
}
```

**Interface inheritance** — an interface can `extends` one or more *other* interfaces (interfaces are the one place `extends` supports multiple inheritance directly, since there is no implementation-state diamond problem to worry about among pure contracts):

```java
interface Readable {
    void read();
}
interface Writable {
    void write();
}
interface ReadWritable extends Readable, Writable {   // inherits BOTH abstract methods
}
```

---

## 6. Inner Class

A class declared entirely inside another class. An **inner class** (specifically, a non-static inner class) holds an implicit reference to the exact outer-class instance that created it, and can freely access that outer instance's fields and methods.

```java
class Outer {
    private int x = 10;

    class Inner {
        void display() {
            System.out.println("Outer's x = " + x);   // direct access to the enclosing instance's field
        }
    }
}
```

```java
Outer outer = new Outer();
Outer.Inner inner = outer.new Inner();   // note the unusual syntax: created THROUGH an Outer instance
inner.display();                           // "Outer's x = 10"
```

The `outer.new Inner()` syntax looks unusual the first time it's seen, but it directly reflects what's actually true underneath: an `Inner` object cannot exist without being tied to one specific `Outer` object, since it needs that instance's state to do anything meaningful.

This is different from a `static` nested class (mentioned briefly in the OOP notes' `static` section) — a `static` nested class holds no implicit reference to any outer instance and can be created independently (`new Outer.StaticNested()`, no outer instance required at all).

---

## 7. Anonymous Inner Class

A class defined and instantiated in a single expression, with no name at all — used when a one-off implementation of an interface or a subclass is needed exactly once, and writing a fully separate named class would be overkill.

```java
interface Greeter {
    void greet();
}
```

```java
Greeter g = new Greeter() {
    @Override
    public void greet() {
        System.out.println("Hello from an anonymous class!");
    }
};

g.greet();
```

`new Greeter() { ... }` simultaneously defines an unnamed class implementing `Greeter` and creates one instance of it, in the same expression. This connects to the OOP notes' Anonymous Objects section — an anonymous inner class instance is very often also used as an anonymous object, passed directly as an argument with no variable ever holding it:

```java
button.setOnClickListener(new ClickListener() {
    @Override
    public void onClick() {
        System.out.println("Clicked!");
    }
});
```

Anonymous inner classes were, for years, the standard way to implement a single-method interface inline — lambda expressions (sections 13–14) are the modern, far more concise replacement specifically for the functional-interface case, but anonymous classes remain necessary for interfaces with more than one abstract method, or when overriding needs access to instance state a lambda can't naturally capture the same way.

---

## 8. Abstract and Anonymous Inner Classes

The anonymous-class pattern from section 7 is not limited to interfaces — it works identically for subclassing an `abstract class` (OOP notes, Abstraction section), providing method bodies inline for whichever abstract methods the class declares, without ever writing a separate named subclass.

```java
abstract class Animal {
    abstract String sound();

    void makeSound() {
        System.out.println(sound());
    }
}
```

```java
Animal anonymousDog = new Animal() {
    @Override
    String sound() {
        return "Woof!";
    }
};

anonymousDog.makeSound();   // "Woof!"
```

This produces an unnamed subclass of `Animal`, with `sound()` implemented inline, instantiated immediately — structurally identical to the interface version in section 7, just anchored to an `abstract class` instead of an `interface`. The same trade-off applies as always with abstraction: `anonymousDog`'s declared type here is `Animal`, and only the methods `Animal` actually declares are callable on it directly, even though the object's real, unnamed runtime type has its own one-off `sound()` implementation.

---

## 9. What Is Enum?

An `enum` defines a fixed, named set of constant values — used whenever a variable should only ever hold one of a small, known-in-advance set of options (days of the week, directions, states of a traffic light).

```java
enum Day {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
}
```

```java
Day today = Day.WEDNESDAY;
System.out.println(today);          // WEDNESDAY
System.out.println(today.name());    // WEDNESDAY — the constant's name as a String
System.out.println(today.ordinal()); // 2 — zero-based position in the declaration order

for (Day d : Day.values()) {         // values() returns every constant, in declaration order
    System.out.println(d);
}
```

**Why not just use `int` constants or `String`s instead?** An `enum` is type-safe in a way neither of those are — `Day today = 3;` or `Day today = "Wednesday";` are both compile errors; only an actual `Day` constant can ever be assigned. A plain `int` constant (`static final int WEDNESDAY = 2;`) has no such protection — nothing stops an unrelated, meaningless `int` from being passed where a day was expected.

### Note for C++ Background

A plain Java `enum` is close in spirit to C++11's `enum class` (scoped enum) — both prevent the value from being implicitly used as a plain integer and require qualifying the constant with its type name (`Day.WEDNESDAY`, `Day::WEDNESDAY`). Java's `enum` goes considerably further than either C++ enum style, however — as section 11 shows, a Java `enum` can have its own fields, constructors, and methods, making it closer to a restricted class than a simple set of integer labels.

---

## 10. Using Enum with if and switch

Enums compare naturally with `==` (each constant is a genuine singleton instance — there is only ever one `Day.WEDNESDAY` object in the whole program) and work directly in a `switch` statement:

```java
Day today = Day.SATURDAY;

if (today == Day.SATURDAY || today == Day.SUNDAY) {
    System.out.println("It's the weekend!");
}
```

```java
switch (today) {
    case SATURDAY:
    case SUNDAY:
        System.out.println("Weekend");
        break;
    default:
        System.out.println("Weekday");
}
```

Note that inside a `switch` on an enum, the case labels are written as the bare constant name (`SATURDAY`), not the qualified form (`Day.SATURDAY`) — the compiler already knows the `switch` is operating on a `Day`, so qualifying it again would be redundant (and is in fact a compile error, not merely discouraged).

---

## 11. Enum Class

An `enum` is not limited to a bare list of names — it can have its own constructor, fields, and methods, run once per constant at class-loading time, making each constant its own fully-formed object with its own associated data.

```java
enum Planet {
    MERCURY(3.303e+23, 2.4397e6),
    VENUS(4.869e+24, 6.0518e6),
    EARTH(5.976e+24, 6.37814e6);

    private final double mass;     // kg
    private final double radius;   // meters

    Planet(double mass, double radius) {   // enum constructors are always private/package-private implicitly
        this.mass = mass;
        this.radius = radius;
    }

    double surfaceGravity() {
        final double G = 6.67300E-11;
        return G * mass / (radius * radius);
    }
}
```

```java
for (Planet p : Planet.values()) {
    System.out.println(p + " gravity: " + p.surfaceGravity());
}
```

Each constant (`MERCURY`, `VENUS`, `EARTH`) is constructed exactly once, automatically, the first time the `Planet` class is loaded — the constructor call happens implicitly as part of declaring the constant list, never via an explicit `new Planet(...)` anywhere in user code (which is in fact not legal — enum constructors cannot be invoked directly).

An `enum` can even give **individual constants** their own method override, via a constant-specific class body:

```java
enum Operation {
    ADD {
        public int apply(int a, int b) { return a + b; }
    },
    SUBTRACT {
        public int apply(int a, int b) { return a - b; }
    };

    public abstract int apply(int a, int b);
}
```

```java
System.out.println(Operation.ADD.apply(3, 4));        // 7
System.out.println(Operation.SUBTRACT.apply(3, 4));     // -1
```

This is, structurally, every constant defining its own anonymous-subclass-style body (section 8) implementing the enum's abstract method — an `enum` is, underneath, a restricted kind of class (implicitly extending `java.lang.Enum`), which is exactly why it can support constructors, fields, methods, and even per-constant overrides this way.

---

## 12. What Is an Annotation?

An annotation attaches metadata to code — a class, method, field, or parameter — without directly changing what that code does at runtime. `@Override` (used throughout the OOP notes) is an annotation already in constant use: it tells the compiler "verify this actually overrides a superclass/interface method," but adds no runtime behavior of its own.

```java
@Override
public String toString() {
    return "...";
}
```

**Common built-in annotations:**

```java
@Deprecated
void oldMethod() { }              // marks a method as discouraged; triggers a compiler warning at call sites

@SuppressWarnings("unchecked")
void riskyMethod() { }             // tells the compiler to suppress a specific category of warning

@FunctionalInterface               // covered in section 13 — verifies an interface has exactly one abstract method
interface MyFunc {
    void run();
}
```

**Custom annotations** can be declared with `@interface`:

```java
@interface Author {
    String name();
    String date() default "unspecified";
}
```

```java
@Author(name = "Pranav", date = "2026")
class MyClass { }
```

A custom annotation like `@Author` above carries no automatic behavior by itself — annotations are read and acted upon by other tools (the compiler, a testing framework like JUnit's `@Test`, a dependency-injection framework like Spring's `@Autowired`) via **reflection**, inspecting a class's annotations at runtime or compile time and reacting to them. Writing a custom annotation with no code anywhere actually reading it is inert metadata — it changes nothing about how the annotated code runs on its own.

---

## 13. Functional Interfaces

Introduced structurally in section 4 — a functional interface has **exactly one** abstract method. This single restriction is what makes an interface eligible to be implemented by a lambda expression (section 14): a lambda's body is exactly one method's worth of code, so it can only ever stand in for an interface with exactly one method to fill.

```java
@FunctionalInterface
interface Calculator {
    int operate(int a, int b);
}
```

The `@FunctionalInterface` annotation (section 12) is optional but recommended — it makes the compiler verify the interface genuinely has only one abstract method, catching an accidental second method being added later as a compile error rather than a confusing lambda-related failure downstream.

**The JDK ships a large set of ready-made general-purpose functional interfaces** in `java.util.function`, so a new one-off interface rarely needs to be declared by hand for common shapes:

```java
Function<Integer, Integer> square = x -> x * x;         // takes one argument, returns a value
Predicate<Integer> isEven = x -> x % 2 == 0;              // takes one argument, returns boolean
Consumer<String> printer = s -> System.out.println(s);     // takes one argument, returns nothing
Supplier<Double> randomValue = () -> Math.random();          // takes nothing, returns a value
BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;  // takes two arguments, returns a value
```

---

## 14. Lambda Expressions

A lambda expression is a concise, inline way to provide the single method body a functional interface (section 13) needs — replacing what would otherwise require a full anonymous inner class (section 7).

```java
// Anonymous inner class version (section 7's pattern) — verbose
Calculator addOld = new Calculator() {
    @Override
    public int operate(int a, int b) {
        return a + b;
    }
};

// Lambda version — same thing, far less ceremony
Calculator add = (a, b) -> a + b;
```

**Lambda syntax variations:**

```java
() -> System.out.println("no parameters");

(String s) -> System.out.println(s);          // explicit parameter type
s -> System.out.println(s);                    // type inferred — usually preferred

(a, b) -> a + b;                                 // multiple parameters, no braces, implicit return (section 15)

(a, b) -> {                                       // braces needed once the body has more than one statement
    int sum = a + b;
    System.out.println("Sum is " + sum);
    return sum;
};
```

A lambda has no name and no explicit type of its own written at the call site — its type is inferred entirely from the functional interface it's being assigned to or passed as. `Calculator add = (a, b) -> a + b;` works specifically because `Calculator`'s single abstract method (`operate(int, int)`) tells the compiler exactly what `a`, `b`, and the return value's types must be.

**Capturing variables:** a lambda can read local variables from its enclosing scope, but only if those variables are *effectively final* (never reassigned after being given their initial value) — this is the same restriction as an anonymous inner class capturing local variables, just enforced without needing the `final` keyword written explicitly.

```java
int factor = 10;
Function<Integer, Integer> multiply = x -> x * factor;   // legal — 'factor' is never reassigned
// factor = 20;   // adding this line anywhere would make the capture above a compile error
```

---

## 15. Lambda Expression with Return Value

A single-expression lambda body (no braces) has an **implicit return** — whatever the expression evaluates to is automatically the returned value, with no `return` keyword written at all:

```java
Function<Integer, Integer> square = x -> x * x;       // implicitly returns x * x
```

A multi-statement lambda body (with braces) needs an **explicit** `return`, exactly like an ordinary method body:

```java
Function<Integer, Integer> squarePlusOne = x -> {
    int result = x * x;
    result = result + 1;
    return result;              // required here — braces mean this is no longer a single implicit-return expression
};
```

**Mixing this up is a common mistake when first switching between the two forms:**

```java
// Compile error — braces present, so 'return' is required, not optional
Function<Integer, Integer> broken = x -> {
    x * x;
};

// Compile error — a return statement is not a bare expression, so braces are required
Function<Integer, Integer> alsoBroken = x -> return x * x;
```

The rule to hold onto: no braces means the lambda body *is* an expression, and its value is the return value automatically; braces mean the lambda body is a block of statements, exactly like a regular method, and an explicit `return` is required the same way it would be there.
