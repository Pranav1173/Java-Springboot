# Generics and Date/Time API (Java)

## Table of Contents

1. [Need of Generics in Java](#1-need-of-generics-in-java)
2. [Creating and Working with Generic Class](#2-creating-and-working-with-generic-class)
3. [Syntax and Usage of Generics](#3-syntax-and-usage-of-generics)
4. [Upper and Lower Bounds in Generics Part 1](#4-upper-and-lower-bounds-in-generics-part-1)
5. [Using Wildcard Type in Generics](#5-using-wildcard-type-in-generics)
6. [Introduction to Date and Time in Java](#6-introduction-to-date-and-time-in-java)
7. [New Date and Time API in Java](#7-new-date-and-time-api-in-java)

---

## 1. Need of Generics in Java

**Generics** allow classes, interfaces, and methods to be parameterized by type — a single class definition can work with different types (Integer, String, custom objects), with full compile-time type safety.

Before generics (pre-Java 5), collections and other data structures could only store `Object`, requiring explicit casting and risking runtime errors:

```java
// Without generics — old style (still legal, but avoid)
List list = new ArrayList();
list.add("Alice");
list.add(25);           // no type safety — ArrayList accepts anything

String name = (String) list.get(0);    // casting required
int age = (Integer) list.get(1);       // casting required

// If we forget the type and cast wrong:
String wrong = (String) list.get(1);   // ClassCastException at runtime — too late
```

This approach has several problems:

- **No compile-time type checking** — the compiler cannot catch type errors; they surface as `ClassCastException` at runtime.
- **Boilerplate casting** — every retrieval requires an explicit, unchecked cast.
- **Code is cluttered** — the actual type intent (List of Strings) is not visible in the code.

**Generics solve this** by letting the programmer specify the element type at the point of declaration:

```java
// With generics — modern style
List<String> list = new ArrayList<String>();
list.add("Alice");
list.add(25);           // compile error — ArrayList<String> only accepts Strings

String name = list.get(0);    // no cast needed, type-safe
```

**Key benefits:**

1. **Compile-time type safety** — the compiler catches type errors immediately.
2. **No casting** — elements are retrieved already at the correct type.
3. **Readability** — code intent is clear (List of Strings, not List of Objects).
4. **Eliminates runtime ClassCastException** for type mismatches (assuming code compiles without warnings).

Generics also work with custom classes, providing the same type safety for application-specific data structures.

---

## 2. Creating and Working with Generic Class

A **generic class** is parameterized by one or more type variables (usually single uppercase letters like `T`, `E`, `K`, `V`), which are replaced with actual types when the class is used.

**Basic generic class:**

```java
public class Box<T> {
    private T value;
    
    public void set(T value) {
        this.value = value;
    }
    
    public T get() {
        return value;
    }
}
```

The type variable `T` is a placeholder — it can be any type. When you instantiate `Box`, you specify what `T` actually is:

```java
Box<String> stringBox = new Box<>();
stringBox.set("Hello");
String result = stringBox.get();   // no cast, type-safe

Box<Integer> intBox = new Box<>();
intBox.set(42);
Integer result = intBox.get();     // no cast, type-safe

Box<Double> doubleBox = new Box<>();
doubleBox.set(3.14);
Double result = doubleBox.get();   // no cast, type-safe
```

All three `Box` objects are instances of the same class, but parameterized differently. At runtime, Java's type erasure removes the type parameters (see Type Erasure section below), but at compile-time, the type checker ensures safety.

**Multiple type parameters:**

A class can have multiple type variables:

```java
public class Pair<K, V> {
    private K key;
    private V value;
    
    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }
    
    public K getKey() {
        return key;
    }
    
    public V getValue() {
        return value;
    }
}
```

```java
Pair<String, Integer> p1 = new Pair<>("Alice", 25);
System.out.println(p1.getKey());       // Alice
System.out.println(p1.getValue());     // 25

Pair<Integer, String> p2 = new Pair<>(1, "One");
System.out.println(p2.getKey());       // 1
System.out.println(p2.getValue());     // One
```

**Generic methods:**

A method can be generic even if its enclosing class is not:

```java
public class Utility {
    public static <T> void printArray(T[] array) {
        for (T element : array) {
            System.out.print(element + " ");
        }
        System.out.println();
    }
}
```

```java
Integer[] ints = {1, 2, 3, 4, 5};
String[] strings = {"a", "b", "c"};
Double[] doubles = {1.1, 2.2, 3.3};

Utility.printArray(ints);        // 1 2 3 4 5
Utility.printArray(strings);     // a b c
Utility.printArray(doubles);     // 1.1 2.2 3.3
```

The type parameter `T` is inferred from the argument: `printArray(ints)` infers `T = Integer`, `printArray(strings)` infers `T = String`, etc.

**Type erasure:**

A critical point: Java's generics are **erased at runtime**. After the compiler verifies type safety, the type parameters are removed, and `Box<String>`, `Box<Integer>`, etc. all become `Box` at runtime.

```java
Box<String> stringBox = new Box<>();
Box<Integer> intBox = new Box<>();

System.out.println(stringBox.getClass() == intBox.getClass());   // true — both are class Box
System.out.println(stringBox.getClass().getName());              // Box (no type info)
```

This is why you cannot do:

```java
if (obj instanceof Box<String>) { }   // compile error — cannot check generic type at runtime

T[] array = new T[10];               // compile error — cannot create array of type variable
```

Type erasure preserves backward compatibility with pre-generics Java code but means generic type information is lost at runtime — a design trade-off Java made for simplicity.

---

## 3. Syntax and Usage of Generics

**Type parameter declaration:**

Generic type parameters are declared in angle brackets `<>` immediately after the class or method name, before the body:

```java
public class Container<T> { ... }          // single type parameter

public class Map<K, V> { ... }             // multiple type parameters

public <T> T first(List<T> list) { ... }   // generic method
```

**Using generic types:**

```java
List<String> names = new ArrayList<String>();
// or (Java 7+) diamond operator — type inferred from the left side
List<String> names = new ArrayList<>();

Map<String, Integer> ages = new HashMap<>();

Set<Double> values = new HashSet<>();
```

**Nested generics:**

Generics can be nested — a generic type can contain another generic type:

```java
List<List<String>> matrix = new ArrayList<>();
matrix.add(new ArrayList<>(Arrays.asList("a", "b", "c")));
matrix.add(new ArrayList<>(Arrays.asList("d", "e", "f")));

for (List<String> row : matrix) {
    for (String cell : row) {
        System.out.print(cell + " ");
    }
    System.out.println();
}
```

**Limitations — what you cannot do with generics:**

```java
// Cannot use primitives as type parameters (must use wrapper classes)
List<int> list = new ArrayList<>();        // compile error
List<Integer> list = new ArrayList<>();    // correct

// Cannot create array of generic type
T[] array = new T[10];                     // compile error
Object[] array = new Object[10];           // workaround

// Cannot throw or catch generic exception
catch (T e) { }                            // compile error

// Cannot create instance of type variable
T obj = new T();                           // compile error
```

**Raw types (avoid):**

A raw type is a generic class used without type parameters — the compiler allows it for backward compatibility, but issues warnings and removes type safety:

```java
List list = new ArrayList();   // raw type — allowed but discouraged
list.add("Alice");
list.add(25);

String name = (String) list.get(0);   // cast required, no type safety
```

Always provide type arguments: `List<String>` instead of `List`.

---

## 4. Upper and Lower Bounds in Generics Part 1

**Bounded type parameters** restrict which types can be substituted for a type variable, providing more specific type contracts.

**Upper bound (extends keyword):**

An upper bound specifies that the type parameter must be a subclass of (or implement) a specific type:

```java
public class NumberBox<T extends Number> {
    private T value;
    
    public void set(T value) {
        this.value = value;
    }
    
    public T get() {
        return value;
    }
    
    public double getAsDouble() {
        return value.doubleValue();   // safe because T extends Number
    }
}
```

```java
NumberBox<Integer> intBox = new NumberBox<>();
intBox.set(42);
System.out.println(intBox.getAsDouble());   // 42.0

NumberBox<Double> doubleBox = new NumberBox<>();
doubleBox.set(3.14);
System.out.println(doubleBox.getAsDouble());   // 3.14

NumberBox<String> stringBox = new NumberBox<>();
// compile error — String is not a Number
```

The `extends` keyword in this context does not mean inheritance; it means "is-a" in the broader sense (subclass or implementer of an interface).

**Multiple bounds:**

A type variable can have multiple bounds (one class and multiple interfaces):

```java
public class ComparableBox<T extends Number & Comparable<T>> {
    private T value;
    
    public void set(T value) {
        this.value = value;
    }
    
    public int compareTo(T other) {
        return this.value.doubleValue() > other.doubleValue() ? 1 : -1;
    }
}
```

`T extends Number & Comparable<T>` means T must be a Number AND implement Comparable.

**Bounded generic methods:**

```java
public static <T extends Comparable<T>> T max(List<T> list) {
    if (list.isEmpty()) throw new IllegalArgumentException("List is empty");
    
    T max = list.get(0);
    for (int i = 1; i < list.size(); i++) {
        if (list.get(i).compareTo(max) > 0) {
            max = list.get(i);
        }
    }
    return max;
}
```

```java
List<Integer> ints = Arrays.asList(3, 1, 4, 1, 5, 9);
System.out.println(max(ints));     // 9

List<String> strings = Arrays.asList("apple", "zebra", "banana");
System.out.println(max(strings));  // zebra

List<Object> objects = Arrays.asList(new Object(), new Object());
// compile error — Object does not implement Comparable
```

**Lower bound (super keyword):**

A lower bound (used with wildcards, covered in section 5) specifies that the type must be a superclass of a specific type:

```java
public static void addToList(List<? super Integer> list) {
    list.add(1);
    list.add(2);
    list.add(3);
}
```

This allows passing `List<Integer>`, `List<Number>`, or `List<Object>` — any list whose element type is a superclass of Integer.

**Bounded vs unbounded generics:**

```java
<T>                           // unbounded — T can be any type
<T extends Number>            // upper bounded — T must be Number or subclass
<? super Integer>             // lower bounded — type must be Integer or superclass
```

Bounds enable more expressive and reusable generic code by providing constraints that the compiler can verify and that allow safe operations on the type parameters.

---

## 5. Using Wildcard Type in Generics

A **wildcard** (`?`) is a placeholder for an unknown type, used in situations where you want flexibility about what specific type a generic parameter holds.

**Unbounded wildcard `?`:**

Means "any type" — used when the specific type doesn't matter:

```java
public static void printList(List<?> list) {
    for (Object obj : list) {
        System.out.println(obj);
    }
}
```

```java
List<String> strings = Arrays.asList("a", "b", "c");
List<Integer> ints = Arrays.asList(1, 2, 3);
List<Double> doubles = Arrays.asList(1.1, 2.2, 3.3);

printList(strings);   // works
printList(ints);      // works
printList(doubles);   // works
```

Without wildcards, you would need separate methods for each type or use raw types (which lose type safety).

**Upper bounded wildcard `? extends T`:**

Means "any type that is a subclass of T" — used when you only need to read from a collection:

```java
public static double sumNumbers(List<? extends Number> list) {
    double sum = 0;
    for (Number num : list) {
        sum += num.doubleValue();
    }
    return sum;
}
```

```java
List<Integer> ints = Arrays.asList(1, 2, 3);
List<Double> doubles = Arrays.asList(1.1, 2.2, 3.3);
List<Number> numbers = Arrays.asList(1, 2.5, 3);

System.out.println(sumNumbers(ints));      // 6.0
System.out.println(sumNumbers(doubles));   // 6.6
System.out.println(sumNumbers(numbers));   // 6.5
```

**Critical restriction with upper bound wildcards:** you cannot add elements (except null):

```java
List<? extends Number> list = new ArrayList<Integer>();
list.add(1);    // compile error — cannot add to List<? extends Number>
list.add(null); // allowed — null is valid for any type
```

This restriction exists because the actual type is unknown at compile time — `list` might be `List<Integer>`, `List<Double>`, etc., and adding a `Number` might violate the actual type constraint.

**Lower bounded wildcard `? super T`:**

Means "any type that is a superclass of T" — used when you need to write to a collection:

```java
public static void addNumbers(List<? super Integer> list) {
    list.add(1);
    list.add(2);
    list.add(3);
}
```

```java
List<Integer> ints = new ArrayList<>();
List<Number> numbers = new ArrayList<>();
List<Object> objects = new ArrayList<>();

addNumbers(ints);      // works
addNumbers(numbers);   // works
addNumbers(objects);   // works
```

**Critical difference with lower bound wildcards:** you cannot reliably read from the list (except as `Object`):

```java
List<? super Integer> list = new ArrayList<Number>();
Integer first = list.get(0);   // compile error
Object first = list.get(0);    // allowed
```

Because the actual type might be `List<Number>` or `List<Object>`, you cannot safely assign to `Integer`.

**PECS rule** (Producer Extends, Consumer Super):

- Use **`? extends T`** when you're **reading from** (producing values from) a collection.
- Use **`? super T`** when you're **writing to** (consuming values into) a collection.
- Use **`T`** (no wildcard) when you're doing both.

**Example illustrating PECS:**

```java
public static <T> void copy(List<? super T> dest, List<? extends T> src) {
    for (T element : src) {      // read from src — use ? extends
        dest.add(element);        // write to dest — use ? super
    }
}
```

```java
List<Integer> ints = Arrays.asList(1, 2, 3);
List<Number> numbers = new ArrayList<>();

copy(numbers, ints);   // copies integers into numbers list
System.out.println(numbers);   // [1, 2, 3]
```

**Wildcard vs bounded type parameter:**

Both allow flexibility, but serve different purposes:

```java
// Wildcard — used at call site
public static void process(List<?> list) { }
process(new ArrayList<String>());
process(new ArrayList<Integer>());

// Bounded type parameter — flexibility in method definition
public static <T> void process(List<T> list) { }
process(new ArrayList<String>());
process(new ArrayList<Integer>());
```

Wildcards are typically used in method signatures when you don't need the type variable inside the method, and bounded type parameters are used when you need a name to refer to the type.

---

## 6. Introduction to Date and Time in Java

Representing dates and times is a common but surprisingly complex task — time zones, daylight saving, leap seconds, and locale-specific formats all complicate the picture. Java provides two main approaches:

**Legacy Date/Time API (java.util.Date, java.util.Calendar)** — pre-Java 8:

```java
Date now = new Date();
System.out.println(now);        // Tue Oct 04 12:34:56 UTC 2026

Calendar cal = Calendar.getInstance();
cal.set(2026, 9, 4, 12, 30, 0); // October 4, 2026, 12:30:00 (note: months are 0-indexed)
Date date = cal.getTime();
```

Problems with the legacy API:

- `Date` represents an instant in time but is often confused with a calendar date.
- `Calendar` is mutable and not thread-safe — a common source of bugs in multi-threaded code.
- Months are 0-indexed (0 = January, 11 = December) — confusing and error-prone.
- The API is inconsistent and difficult to work with for common operations (adding days, formatting, parsing).

**Modern Date/Time API (java.time, Java 8+)** — strongly preferred:

The `java.time` package provides immutable, thread-safe classes with a clearer API:

```java
LocalDate today = LocalDate.now();        // 2026-10-04
LocalTime time = LocalTime.now();         // 12:34:56.789123456
LocalDateTime dt = LocalDateTime.now();   // 2026-10-04T12:34:56.789123456

System.out.println(today);                // 2026-10-04
System.out.println(time);                 // 12:34:56.789123456
System.out.println(dt);                   // 2026-10-04T12:34:56.789123456
```

**Key differences from legacy API:**

- **Immutable** — operations return new objects, preventing accidental mutation bugs.
- **Thread-safe** — no synchronization needed.
- **Clear API** — methods have descriptive names (`plusDays()`, `withYear()`, etc.).
- **Months are 1-indexed** — 1 = January, 12 = December (as humans expect).
- **Time zone aware** — separate classes (`ZonedDateTime`, `Instant`) handle time zones.

**Main classes in java.time:**

- `LocalDate` — a date (year, month, day) with no time or time zone.
- `LocalTime` — a time (hour, minute, second) with no date or time zone.
- `LocalDateTime` — a date and time with no time zone.
- `ZonedDateTime` — a date and time with time zone information.
- `Instant` — a moment in time on the UTC timeline.
- `Duration` — a length of time (hours, minutes, seconds).
- `Period` — a length of time (years, months, days).

The modern API will be explored in detail in section 7.

---

## 7. New Date and Time API in Java

The **java.time** package (introduced in Java 8) provides a comprehensive, easy-to-use API for working with dates, times, and time-related calculations. It is immutable, thread-safe, and follows consistent design principles.

**LocalDate — dates without time:**

```java
LocalDate today = LocalDate.now();                    // today's date
LocalDate specificDate = LocalDate.of(2026, 10, 4);  // October 4, 2026

System.out.println(today);                            // 2026-10-04
System.out.println(today.getYear());                  // 2026
System.out.println(today.getMonth());                 // OCTOBER
System.out.println(today.getDayOfMonth());            // 4
System.out.println(today.getDayOfWeek());             // SUNDAY

// Arithmetic operations — returns new LocalDate
LocalDate tomorrow = today.plusDays(1);
LocalDate nextMonth = today.plusMonths(1);
LocalDate nextYear = today.plusYears(1);

LocalDate lastWeek = today.minusWeeks(1);

// Comparisons
System.out.println(today.isBefore(tomorrow));         // true
System.out.println(today.isAfter(lastWeek));          // true
System.out.println(today.isEqual(today));             // true
```

**LocalTime — times without date:**

```java
LocalTime now = LocalTime.now();                    // current time
LocalTime specificTime = LocalTime.of(14, 30, 0);  // 2:30 PM

System.out.println(now);                            // 14:35:42.123456789
System.out.println(now.getHour());                  // 14
System.out.println(now.getMinute());                // 35
System.out.println(now.getSecond());                // 42

// Arithmetic
LocalTime later = now.plusHours(2);
LocalTime earlier = now.minusMinutes(30);

// Comparisons
System.out.println(now.isBefore(later));            // true
```

**LocalDateTime — date and time combined:**

```java
LocalDateTime now = LocalDateTime.now();                                // current date and time
LocalDateTime specific = LocalDateTime.of(2026, 10, 4, 14, 30, 0);    // specific date and time

System.out.println(now);                            // 2026-10-04T14:35:42.123456789

// Combine separate LocalDate and LocalTime
LocalDate date = LocalDate.of(2026, 10, 4);
LocalTime time = LocalTime.of(14, 30);
LocalDateTime combined = LocalDateTime.of(date, time);

// Extract components
LocalDate extractedDate = now.toLocalDate();
LocalTime extractedTime = now.toLocalTime();

// Arithmetic and comparisons — same as above
LocalDateTime tomorrow = now.plusDays(1);
System.out.println(now.isBefore(tomorrow));        // true
```

**ZonedDateTime — date and time with time zone:**

```java
import java.time.ZoneId;

ZonedDateTime now = ZonedDateTime.now();   // current date/time with system time zone

// With specific time zone
ZonedDateTime utc = ZonedDateTime.now(ZoneId.of("UTC"));
ZonedDateTime pst = ZonedDateTime.now(ZoneId.of("America/Los_Angeles"));
ZonedDateTime ist = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));

System.out.println(utc);    // 2026-10-04T12:30:00Z[UTC]
System.out.println(pst);    // 2026-10-04T05:30:00-07:00[America/Los_Angeles]
System.out.println(ist);    // 2026-10-04T18:00:00+05:30[Asia/Kolkata]

// Convert between time zones
ZonedDateTime inPST = utc.withZoneSameInstant(ZoneId.of("America/Los_Angeles"));
System.out.println(inPST);  // same moment, displayed in PST
```

**Instant — moment in time (UTC timeline):**

```java
Instant now = Instant.now();          // current moment in UTC

long epochSeconds = now.getEpochSecond();
int nanos = now.getNano();

System.out.println(now);              // 2026-10-04T12:30:45.123456789Z

// Convert between Instant and ZonedDateTime
ZonedDateTime zdt = now.atZone(ZoneId.of("Asia/Kolkata"));
Instant back = zdt.toInstant();
```

**Duration — elapsed time:**

```java
LocalDateTime start = LocalDateTime.of(2026, 10, 4, 10, 0, 0);
LocalDateTime end = LocalDateTime.of(2026, 10, 4, 14, 30, 45);

Duration elapsed = Duration.between(start, end);

System.out.println(elapsed.getSeconds());          // 16245 seconds
System.out.println(elapsed.toHours());             // 4 hours
System.out.println(elapsed.toMinutes());           // 270 minutes
System.out.println(elapsed.toDays());              // 0 days

// Create Duration directly
Duration twoHours = Duration.ofHours(2);
Duration thirtyMinutes = Duration.ofMinutes(30);
Duration fiveSeconds = Duration.ofSeconds(5);

// Arithmetic
Duration extended = elapsed.plusHours(1);
Duration shortened = elapsed.minusMinutes(15);
```

**Period — calendar-based time spans:**

```java
LocalDate start = LocalDate.of(2026, 10, 4);
LocalDate end = LocalDate.of(2027, 12, 15);

Period elapsed = Period.between(start, end);

System.out.println(elapsed);                       // P1Y2M11D (1 year, 2 months, 11 days)
System.out.println(elapsed.getYears());            // 1
System.out.println(elapsed.getMonths());           // 2
System.out.println(elapsed.getDays());             // 11

// Create Period directly
Period twoYears = Period.ofYears(2);
Period threeMonths = Period.ofMonths(3);
Period tenDays = Period.ofDays(10);

// Add to date
LocalDate futureDate = start.plus(twoYears);      // 2028-10-04
```

**Formatting and parsing:**

```java
import java.time.format.DateTimeFormatter;

LocalDate date = LocalDate.of(2026, 10, 4);

// Predefined formatters
DateTimeFormatter isoFormat = DateTimeFormatter.ISO_LOCAL_DATE;
System.out.println(date.format(isoFormat));       // 2026-10-04

// Custom format
DateTimeFormatter custom = DateTimeFormatter.ofPattern("dd/MM/yyyy");
System.out.println(date.format(custom));          // 04/10/2026

DateTimeFormatter longFormat = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
System.out.println(date.format(longFormat));      // Sunday, October 4, 2026

// Parsing
String dateString = "04/10/2026";
LocalDate parsed = LocalDate.parse(dateString, custom);
System.out.println(parsed);                        // 2026-10-04
```

**Common operations:**

```java
LocalDate date = LocalDate.now();

// Day of week, day of year
System.out.println(date.getDayOfWeek());           // SUNDAY
System.out.println(date.getDayOfYear());           // 277

// Is leap year?
System.out.println(date.isLeapYear());             // false

// Length of month
System.out.println(date.lengthOfMonth());          // 31

// First/last day of month
LocalDate firstDay = date.withDayOfMonth(1);
LocalDate lastDay = date.withDayOfMonth(date.lengthOfMonth());

// Next/previous occurrence of day of week
LocalDate nextMonday = date.with(java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.MONDAY));
```

**Why java.time is superior to java.util.Date:**

| Aspect | java.util.Date | java.time |
|---|---|---|
| **Immutability** | Mutable (bugs in multi-threaded code) | Immutable (thread-safe) |
| **Clarity** | Date represents both date and time (confusing) | Separate classes (LocalDate, LocalTime, etc.) |
| **API quality** | Inconsistent, hard to use | Consistent, fluent design |
| **Month indexing** | 0-indexed (0 = January) | 1-indexed (1 = January) |
| **Time zones** | Poor support | Full support (ZonedDateTime, ZoneId) |
| **Formatting/parsing** | SimpleDateFormat (not thread-safe) | DateTimeFormatter (thread-safe) |
| **Arithmetic** | Manual calendar manipulation | Clear methods (plusDays, minusMonths, etc.) |

**Always use java.time for new code.** The legacy java.util.Date should only appear in existing codebases where it cannot be replaced without breaking compatibility.

### Note for C++ Background

C++ does not have a standard date/time library until C++20 (which introduced `<chrono>`). Before that, C++ developers typically used `time.h` (C-style, minimal functionality) or third-party libraries like Boost.Date_Time. C++20's `<chrono>` is somewhat comparable to java.time in providing type-safe, compile-time-checked time representations, but the API design is quite different (more template-heavy, less object-oriented). Java's approach of immutable, well-designed classes is more consistent with modern C++ thinking but distinct from the template-centric design C++ typically uses. Java's generics are also fundamentally different from C++ templates — Java generics are erased at runtime, while C++ templates are instantiated separately for each type (resulting in code bloat but also better runtime specialization).
