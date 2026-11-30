# Stream API (Java)

## Table of Contents

1. [Need of Stream API](#1-need-of-stream-api)
2. [Stream API](#2-stream-api)
3. [Map, Filter, Reduce, and Sorted](#3-map-filter-reduce-and-sorted)
4. [forEach() Method](#4-foreach-method)
5. [Optional class in Java](#5-optional-class-in-java)
6. [ParallelStream in Java](#6-parallelstream-in-java)
7. [Method Reference](#7-method-reference)
8. [Constructor Reference](#8-constructor-reference)

---

## 1. Need of Stream API

Before Java 8, processing collections required writing explicit loops and managing intermediate collections. Consider a typical task: filter a list of numbers to keep only even values, double each, and collect the result.

```java
// Pre-Java 8 style — imperative
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

List<Integer> result = new ArrayList<>();
for (Integer n : numbers) {
    if (n % 2 == 0) {           // filter evens
        result.add(n * 2);       // double each
    }
}

for (Integer n : result) {
    System.out.println(n);       // print result
}
```

Problems with this approach:

- **Verbose** — three separate operations (filter, transform, consume) require three separate code blocks.
- **Mutable state** — an intermediate `result` list must be created and mutated.
- **Hard to optimize** — the JVM cannot easily recognize that this is a pipeline of transformations and parallelize it.
- **Low-level thinking** — the code is cluttered with "how to iterate" rather than "what to compute".

**Streams** (introduced in Java 8) provide a **declarative** way to express data processing pipelines:

```java
// Java 8+ style — declarative with Streams
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

numbers.stream()
    .filter(n -> n % 2 == 0)      // filter evens
    .map(n -> n * 2)               // double each
    .forEach(System.out::println); // print result
```

**Key benefits of Streams:**

1. **Declarative** — express *what* to compute, not *how* to loop.
2. **Concise** — operations chain elegantly, reducing boilerplate.
3. **Lazy evaluation** — operations are not performed until a terminal operation is encountered.
4. **Parallel-friendly** — a single method call (`.parallel()`) can parallelize the pipeline.
5. **Functional style** — integrates lambdas and method references for cleaner code.

Streams do not modify the underlying collection — they create a pipeline of transformations that produce a result (or side effect, like printing).

---

## 2. Stream API

A **Stream** (from `java.util.stream.Stream<T>`) is a sequence of elements supporting sequential and parallel aggregate operations. It is not a data structure itself; rather, it's a conduit for processing data from a source (list, array, file, etc.) through a pipeline of operations.

**Creating a Stream:**

```java
// From a Collection
List<String> list = Arrays.asList("apple", "banana", "cherry");
Stream<String> stream = list.stream();

// From an array
String[] array = {"apple", "banana", "cherry"};
Stream<String> stream = Arrays.stream(array);

// Stream.of() — varargs
Stream<String> stream = Stream.of("apple", "banana", "cherry");

// From a range of numbers
IntStream range = IntStream.range(1, 11);    // 1 to 10 (exclusive end)
IntStream rangeClosed = IntStream.rangeClosed(1, 10);  // 1 to 10 (inclusive)

// Empty stream
Stream<String> empty = Stream.empty();

// Generate infinite stream (use with limit)
Stream<Integer> infinite = Stream.generate(() -> 42);  // infinite stream of 42s
```

**Stream operations are categorized as intermediate or terminal:**

**Intermediate operations** return a new Stream and do not execute the pipeline — they are lazy:

```java
list.stream()
    .filter(s -> s.length() > 5)   // intermediate — returns Stream<String>
    .map(String::toUpperCase)      // intermediate — returns Stream<String>
    .limit(3)                      // intermediate — returns Stream<String>
    // pipeline is not executed yet
```

Common intermediate operations: `filter()`, `map()`, `flatMap()`, `distinct()`, `sorted()`, `limit()`, `skip()`, `peek()`.

**Terminal operations** execute the entire pipeline and produce a final result (or side effect):

```java
list.stream()
    .filter(s -> s.length() > 5)
    .map(String::toUpperCase)
    .forEach(System.out::println);  // terminal — executes pipeline, prints result
```

Common terminal operations: `forEach()`, `collect()`, `reduce()`, `count()`, `findFirst()`, `findAny()`, `anyMatch()`, `allMatch()`, `noneMatch()`, `min()`, `max()`.

**Lazy evaluation** — intermediate operations are not executed until a terminal operation is called:

```java
Stream<Integer> stream = Arrays.asList(1, 2, 3, 4, 5).stream()
    .filter(n -> {
        System.out.println("Filtering " + n);
        return n % 2 == 0;
    })
    .map(n -> {
        System.out.println("Mapping " + n);
        return n * 2;
    });

// Nothing printed yet — pipeline not executed

stream.forEach(System.out::println);  // Now the pipeline executes
// Output:
// Filtering 1
// Filtering 2
// Mapping 2
// 4
// Filtering 3
// Filtering 4
// Mapping 4
// 8
// ... etc
```

Notice that elements are processed one at a time through the entire pipeline before the next element starts — not all elements filtered, then all mapped, etc.

**Key advantage of laziness:** if you have `limit(2)` at the end, the pipeline stops after 2 elements are produced, even if the stream has 1 million elements. Without laziness, all 1 million would be processed.

```java
IntStream.rangeClosed(1, 1_000_000)
    .filter(n -> {
        System.out.println("Checking " + n);
        return n % 2 == 0;
    })
    .limit(3)
    .forEach(System.out::println);

// Output:
// Checking 1
// Checking 2
// 2
// Checking 3
// Checking 4
// 4
// Checking 5
// Checking 6
// 6
// (stops here — limit(3) reached)
```

Only 6 checks are performed, not 1 million — this is the power of lazy evaluation.

**Important:** a Stream can be consumed (used) only once. After a terminal operation, the stream is closed and cannot be reused:

```java
Stream<Integer> stream = Arrays.asList(1, 2, 3).stream();

stream.forEach(System.out::println);  // prints 1, 2, 3

stream.forEach(System.out::println);  // IllegalStateException — stream already consumed
```

**Primitive Streams** — specialized for primitive types to avoid boxing overhead:

```java
IntStream ints = IntStream.range(1, 10);
LongStream longs = LongStream.rangeClosed(1, 100);
DoubleStream doubles = DoubleStream.of(1.1, 2.2, 3.3);

// Terminal operations
int sum = IntStream.range(1, 11).sum();              // 55
double average = IntStream.range(1, 11).average().orElse(0); // Optional<Double>
long count = LongStream.rangeClosed(1, 100).count();         // 100
```

---

## 3. Map, Filter, Reduce, and Sorted

These are the most commonly used intermediate and terminal operations, forming the core of functional data processing.

**Filter — select elements matching a predicate:**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

List<Integer> evens = numbers.stream()
    .filter(n -> n % 2 == 0)         // keep only evens
    .collect(Collectors.toList());

System.out.println(evens);           // [2, 4, 6, 8, 10]

// Chain multiple filters
List<Integer> largeEvens = numbers.stream()
    .filter(n -> n % 2 == 0)         // filter evens
    .filter(n -> n > 5)              // filter > 5
    .collect(Collectors.toList());

System.out.println(largeEvens);      // [6, 8, 10]
```

**Map — transform each element:**

```java
List<String> words = Arrays.asList("hello", "world", "java");

List<Integer> lengths = words.stream()
    .map(s -> s.length())            // transform to length
    .collect(Collectors.toList());

System.out.println(lengths);         // [5, 5, 4]

// Map to objects
List<String> uppercase = words.stream()
    .map(String::toUpperCase)        // transform to uppercase
    .collect(Collectors.toList());

System.out.println(uppercase);       // [HELLO, WORLD, JAVA]
```

**FlatMap — transform each element to a Stream, then flatten:**

```java
List<List<Integer>> listOfLists = Arrays.asList(
    Arrays.asList(1, 2, 3),
    Arrays.asList(4, 5),
    Arrays.asList(6, 7, 8)
);

// Without flatMap — results in Stream<List<Integer>>
List<List<Integer>> same = listOfLists.stream()
    .collect(Collectors.toList());

// With flatMap — flattens to single Stream<Integer>
List<Integer> flattened = listOfLists.stream()
    .flatMap(List::stream)           // each list becomes stream, then flatten
    .collect(Collectors.toList());

System.out.println(flattened);       // [1, 2, 3, 4, 5, 6, 7, 8]
```

**Sorted — order elements:**

```java
List<Integer> numbers = Arrays.asList(5, 2, 8, 1, 9, 3);

List<Integer> sorted = numbers.stream()
    .sorted()                        // natural order (ascending)
    .collect(Collectors.toList());

System.out.println(sorted);          // [1, 2, 3, 5, 8, 9]

// Descending order
List<Integer> descending = numbers.stream()
    .sorted((a, b) -> b.compareTo(a))  // custom comparator
    .collect(Collectors.toList());

System.out.println(descending);      // [9, 8, 5, 3, 2, 1]

// Or use Comparator utility
List<Integer> descending2 = numbers.stream()
    .sorted(Comparator.reverseOrder())
    .collect(Collectors.toList());
```

**Reduce — combine all elements into a single value:**

`reduce()` is a terminal operation that aggregates stream elements using a binary operator (a function taking two arguments and returning one result).

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);

// Sum
Integer sum = numbers.stream()
    .reduce(0, (a, b) -> a + b);      // start with 0, add each element
System.out.println(sum);              // 15

// Product
Integer product = numbers.stream()
    .reduce(1, (a, b) -> a * b);      // start with 1, multiply each element
System.out.println(product);          // 120

// Without initial value — returns Optional (because sum of empty stream is undefined)
Optional<Integer> sumOpt = numbers.stream()
    .reduce((a, b) -> a + b);
System.out.println(sumOpt.orElse(0));  // 15

// Max
Optional<Integer> max = numbers.stream()
    .reduce((a, b) -> a > b ? a : b);
System.out.println(max.orElse(0));     // 5

// String concatenation
List<String> words = Arrays.asList("hello", "world", "java");
String concatenated = words.stream()
    .reduce("", (a, b) -> a + b);
System.out.println(concatenated);      // helloworldjava
```

**Practical example — chain operations:**

```java
List<String> words = Arrays.asList("apple", "banana", "apricot", "cherry", "blueberry");

String result = words.stream()
    .filter(w -> w.startsWith("a"))     // filter words starting with 'a'
    .map(String::toUpperCase)           // convert to uppercase
    .sorted()                           // sort alphabetically
    .reduce("", (a, b) -> a + ", " + b) // join with commas
    .replaceFirst(", ", "");            // remove leading comma-space

System.out.println(result);             // APPLE, APRICOT
```

---

## 4. forEach() Method

**forEach()** is a terminal operation that applies a function (consumer) to each element, typically for side effects like printing or logging.

```java
List<String> fruits = Arrays.asList("apple", "banana", "cherry");

// Simple print
fruits.stream()
    .forEach(System.out::println);

// Output:
// apple
// banana
// cherry
```

**forEach on Collections** — shorthand without creating a stream:

```java
// On a Collection directly
fruits.forEach(System.out::println);  // no need for .stream()

// Using lambda
fruits.forEach(fruit -> System.out.println("Fruit: " + fruit));
```

**forEach vs for-each loop:**

Both iterate over collections, but differ in intent and capabilities:

```java
// Traditional for-each loop
for (String fruit : fruits) {
    System.out.println(fruit);
}

// Stream forEach
fruits.stream()
    .forEach(System.out::println);

// For-each on the collection directly
fruits.forEach(System.out::println);
```

The stream version allows combining `forEach` with other operations:

```java
// Filter, then print
fruits.stream()
    .filter(f -> f.length() > 5)
    .forEach(System.out::println);     // only prints "banana", "cherry"

// Traditional equivalent (more verbose)
for (String fruit : fruits) {
    if (fruit.length() > 5) {
        System.out.println(fruit);
    }
}
```

**Important:** `forEach` is not suitable when you need to break early or skip iterations — it always iterates the entire stream. Use a traditional loop if you need early termination:

```java
// WRONG — cannot break out of forEach early
fruits.stream()
    .forEach(f -> {
        if (f.equals("banana")) {
            // break;  // compile error — cannot break out of lambda
        }
    });

// CORRECT — use traditional loop for early termination
for (String fruit : fruits) {
    if (fruit.equals("banana")) {
        break;  // legal
    }
    System.out.println(fruit);
}
```

**Stateful operations in forEach** — avoid mutable state:

```java
// AVOID — mutable state (not thread-safe if parallel stream)
List<String> result = new ArrayList<>();
fruits.stream()
    .forEach(f -> result.add(f.toUpperCase()));  // mutating external list

System.out.println(result);  // [APPLE, BANANA, CHERRY]

// BETTER — use collect()
List<String> result2 = fruits.stream()
    .map(String::toUpperCase)
    .collect(Collectors.toList());

System.out.println(result2);  // [APPLE, BANANA, CHERRY]
```

`forEach` is for side effects (printing, logging); use `collect()` or `reduce()` to transform data.

---

## 5. Optional class in Java

**Optional** (from `java.util.Optional`) is a container that either holds a value or represents the absence of a value, providing a safe alternative to null references.

**The null problem:**

```java
Person person = findPerson("Alice");

// Without Optional — must check for null
if (person != null) {
    System.out.println(person.getName());
} else {
    System.out.println("Person not found");
}

// Risk of NullPointerException if programmer forgets null check
System.out.println(person.getName());  // crashes if person is null
```

**Using Optional:**

```java
Optional<Person> person = findPerson("Alice");

// Explicit handling of absence
if (person.isPresent()) {
    System.out.println(person.get().getName());
} else {
    System.out.println("Person not found");
}

// Or use ifPresent
person.ifPresent(p -> System.out.println(p.getName()));

// Or provide a default
System.out.println(person.map(Person::getName).orElse("Unknown"));
```

**Creating Optionals:**

```java
Optional<String> present = Optional.of("value");      // contains "value"
Optional<String> empty = Optional.empty();            // no value
Optional<String> nullable = Optional.ofNullable(null); // empty (if null)

System.out.println(present.isPresent());              // true
System.out.println(empty.isPresent());                // false
```

**Common Optional methods:**

```java
Optional<String> opt = Optional.of("hello");

// Checking presence
opt.isPresent();                       // true
opt.isEmpty();                         // false (Java 11+)

// Getting value
String value = opt.get();              // "hello"
String valueOrDefault = opt.orElse("default");  // "hello"
String valueOrNull = opt.orElse(null);        // "hello"

// Get with computation
String computed = opt.orElseGet(() -> "default computed");  // "hello"

// Throw exception if absent
String strict = opt.orElseThrow();    // "hello"
String strictCustom = opt.orElseThrow(() -> new IllegalStateException("Not found"));

// Transform
Optional<Integer> length = opt.map(s -> s.length());  // Optional<Integer> containing 5
Optional<Character> first = opt.map(s -> s.charAt(0)); // Optional<Character> containing 'h'

// Filter
Optional<String> filtered = opt.filter(s -> s.length() > 3);  // Optional containing "hello"
Optional<String> filtered2 = opt.filter(s -> s.length() > 10); // Optional.empty()

// Flat map
Optional<String> flattened = opt.flatMap(s -> Optional.of(s.toUpperCase())); // Optional<String> containing "HELLO"

// Side effect
opt.ifPresent(System.out::println);   // prints "hello"
opt.ifPresentOrElse(
    System.out::println,               // called if present
    () -> System.out.println("Not found")  // called if absent
);
```

**Chaining Optional operations:**

```java
Optional<String> name = findPersonName("Alice");

String result = name
    .map(String::toUpperCase)          // transform to uppercase
    .filter(s -> s.length() > 3)       // filter long names
    .orElse("DEFAULT");

System.out.println(result);
```

**Using Optional with Streams:**

```java
List<String> words = Arrays.asList("apple", "banana", "cherry");

Optional<String> found = words.stream()
    .filter(w -> w.startsWith("a"))
    .findFirst();                      // terminal operation returning Optional

System.out.println(found.orElse("Not found"));  // apple
```

**Important caveat:** Optional should be used for method return values, not for fields in classes. It adds overhead and complicates the design. Use it when a value is truly optional:

```java
// GOOD — method might not find a result
public Optional<User> findUserById(int id) {
    // ... search
    return Optional.ofNullable(user);
}

// AVOID — Optional as a field adds complexity
class Person {
    private Optional<String> nickname;  // just use String, allow null if optional
}
```

---

## 6. ParallelStream in Java

A **ParallelStream** processes elements in parallel using multiple threads, leveraging multi-core processors for performance improvements on large datasets.

**Creating a parallel stream:**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

// From a Collection
Stream<Integer> parallel = numbers.parallelStream();

// Or convert an existing stream to parallel
Stream<Integer> parallel2 = numbers.stream().parallel();

// Back to sequential
Stream<Integer> sequential = parallel.sequential();
```

**Example — processing in parallel:**

```java
List<Integer> numbers = IntStream.rangeClosed(1, 1_000_000).boxed().collect(Collectors.toList());

// Sequential — single-threaded
long startSeq = System.currentTimeMillis();
int sumSeq = numbers.stream()
    .filter(n -> n % 2 == 0)
    .map(n -> n * n)
    .reduce(0, Integer::sum);
long timeSeq = System.currentTimeMillis() - startSeq;

// Parallel — multi-threaded
long startPar = System.currentTimeMillis();
int sumPar = numbers.parallelStream()
    .filter(n -> n % 2 == 0)
    .map(n -> n * n)
    .reduce(0, Integer::sum);
long timePar = System.currentTimeMillis() - startPar;

System.out.println("Sequential: " + timeSeq + " ms");
System.out.println("Parallel: " + timePar + " ms");
// Output depends on hardware, but parallel is typically faster for large datasets on multi-core systems
```

**How parallelism works:**

Internally, a parallel stream splits the data into chunks, processes each chunk in a separate thread (from the ForkJoinPool), and combines results:

```
Original stream: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
                              ↓
Split into chunks:  [1, 2, 3] [4, 5, 6] [7, 8, 9, 10]
                      ↓          ↓          ↓
                   Thread 1  Thread 2  Thread 3
                      ↓          ↓          ↓
Combine results:   [final result]
```

**Stateless vs stateful operations:**

**Stateless** operations (safe for parallel streams) — each element is processed independently:

```java
numbers.parallelStream()
    .filter(n -> n % 2 == 0)       // stateless
    .map(n -> n * 2)               // stateless
    .forEach(System.out::println); // stateless (side effect, safe if idempotent)
```

**Stateful** operations (problematic for parallel streams) — depend on ordering or accumulated state:

```java
numbers.parallelStream()
    .distinct()              // stateful (must track seen elements)
    .limit(5)                // stateful (depends on order)
    .collect(...)            // stateful (combines results)
```

With stateful operations, parallel streams may be slower or produce unexpected results due to non-deterministic ordering.

**When to use parallel streams:**

- **Large datasets** (thousands of elements) — overhead of thread creation pays off.
- **Expensive operations** — filter/map that take significant time per element.
- **Stateless operations** — filter, map, distinct (with care).

**When NOT to use parallel streams:**

- **Small datasets** — threading overhead exceeds computation time.
- **Stateful operations** — limit, distinct, or operations that depend on order.
- **I/O-heavy operations** — blocking on network/disk, threads cannot help.
- **Custom collectors** — unless they are designed for parallel combination.

```java
// GOOD — large dataset, simple filter and map
List<Integer> large = IntStream.rangeClosed(1, 10_000_000).boxed().collect(Collectors.toList());
int result = large.parallelStream()
    .filter(n -> isPrime(n))        // expensive, but parallelizable
    .map(n -> n * 2)
    .reduce(0, Integer::sum);

// POOR — small dataset, overhead not worth it
List<Integer> small = Arrays.asList(1, 2, 3, 4, 5);
int result = small.parallelStream()  // slower than sequential due to threading overhead
    .filter(n -> n % 2 == 0)
    .sum();
```

**Shared mutable state — avoid:**

```java
// WRONG — data race in parallel stream
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
List<Integer> evenDoubled = new ArrayList<>();

numbers.parallelStream()
    .filter(n -> n % 2 == 0)
    .forEach(n -> evenDoubled.add(n * 2));  // multiple threads modifying same list — data race

// CORRECT — use collect
List<Integer> evenDoubled2 = numbers.parallelStream()
    .filter(n -> n % 2 == 0)
    .map(n -> n * 2)
    .collect(Collectors.toList());
```

---

## 7. Method Reference

A **method reference** is a shorthand syntax for a lambda expression that calls a single method, making code more concise and readable.

**Four types of method references:**

**1. Static method reference** — `ClassName::staticMethod`

```java
// Lambda
numbers.stream()
    .map(n -> Integer.valueOf(n))
    .collect(Collectors.toList());

// Method reference
numbers.stream()
    .map(Integer::valueOf)
    .collect(Collectors.toList());
```

**2. Instance method of a particular object** — `object::instanceMethod`

```java
String prefix = "Item: ";

// Lambda
words.stream()
    .map(w -> prefix + w)
    .collect(Collectors.toList());

// Method reference (if method existed to prepend)
// Not always directly applicable, but example:
StringBuilder sb = new StringBuilder();
words.stream()
    .forEach(sb::append);  // calls sb.append(word)
```

**3. Instance method of an arbitrary object** — `ClassName::instanceMethod`

```java
// Lambda
words.stream()
    .map(w -> w.toUpperCase())
    .collect(Collectors.toList());

// Method reference
words.stream()
    .map(String::toUpperCase)
    .collect(Collectors.toList());
```

The target object is passed as the first argument to the method.

**4. Constructor reference** — `ClassName::new` (covered in section 8)

**Real-world examples:**

```java
// Sorting with method reference
List<Integer> numbers = Arrays.asList(5, 2, 8, 1, 9);

numbers.stream()
    .sorted(Integer::compareTo)  // method reference
    .forEach(System.out::println);

// vs lambda
numbers.stream()
    .sorted((a, b) -> a.compareTo(b))
    .forEach(System.out::println);

// Filtering and printing
List<String> words = Arrays.asList("apple", "banana", "cherry");

words.stream()
    .filter(w -> w.length() > 5)
    .forEach(System.out::println);  // System.out::println is a method reference

// Finding
Optional<String> first = words.stream()
    .filter(w -> w.startsWith("a"))
    .findFirst();

// Processing with custom objects
class Student {
    String name;
    int score;
    
    public String getName() { return name; }
    public int getScore() { return score; }
}

List<Student> students = Arrays.asList(...);

// Extracting names with method reference
List<String> names = students.stream()
    .map(Student::getName)  // calls each student's getName()
    .collect(Collectors.toList());

// vs lambda
List<String> names2 = students.stream()
    .map(s -> s.getName())
    .collect(Collectors.toList());
```

**Syntax variants:**

```java
// Reference           Equivalent Lambda
Class::staticMethod    (args) -> Class.staticMethod(args)
obj::instanceMethod    (args) -> obj.instanceMethod(args)
Class::instanceMethod  (obj, args) -> obj.instanceMethod(args)
Class::new             (args) -> new Class(args)
```

Method references are **purely syntactic sugar** — they are converted to lambdas by the compiler and have identical runtime behavior. Use them to improve readability when they make the intent clearer:

```java
// Clear intent
words.stream()
    .forEach(System.out::println);  // obviously printing each word

// Equally clear, but longer
words.stream()
    .forEach(w -> System.out.println(w));

// When method reference is NOT clearer
numbers.stream()
    .filter(n -> n * 2 > 10)        // keep this as lambda, not method reference
    .collect(Collectors.toList());
```

---

## 8. Constructor Reference

A **constructor reference** instantiates a class using the `new` keyword, useful when a stream of objects needs to be transformed into instances of another class.

**Syntax:** `ClassName::new`

**Basic example:**

```java
// Lambda creating objects
List<String> names = Arrays.asList("Alice", "Bob", "Charlie");

List<Person> people = names.stream()
    .map(name -> new Person(name))  // lambda creating Person
    .collect(Collectors.toList());

// Constructor reference
List<Person> people2 = names.stream()
    .map(Person::new)                // constructor reference — more concise
    .collect(Collectors.toList());
```

**With different constructors:**

If the class has multiple constructors, the type context determines which is called:

```java
class Point {
    int x, y;
    
    public Point() { this.x = 0; this.y = 0; }
    public Point(int x, int y) { this.x = x; this.y = y; }
}

// No-arg constructor
Stream<Point> points1 = Stream.generate(Point::new);  // calls Point()

// Two-arg constructor (would need a functional interface with two parameters)
// This is less common in practice
```

**Practical example — parsing and transforming:**

```java
class User {
    String email;
    
    public User(String email) {
        this.email = email;
    }
}

// Reading email strings and converting to User objects
List<String> emails = Arrays.asList("alice@example.com", "bob@example.com", "charlie@example.com");

List<User> users = emails.stream()
    .map(User::new)              // constructor reference
    .collect(Collectors.toList());

for (User user : users) {
    System.out.println(user.email);
}
```

**Constructor reference in functional interfaces:**

```java
@FunctionalInterface
interface Supplier<T> {
    T get();
}

// Creating a supplier of Person objects
Supplier<Person> personSupplier = Person::new;

Person p1 = personSupplier.get();  // calls new Person()
Person p2 = personSupplier.get();  // calls new Person() again
```

**With flatMap — creating collections:**

```java
class Group {
    List<String> members;
    
    public Group(String initialMember) {
        members = new ArrayList<>();
        members.add(initialMember);
    }
}

List<String> people = Arrays.asList("Alice", "Bob", "Charlie");

List<Group> groups = people.stream()
    .map(Group::new)               // each person becomes a Group
    .collect(Collectors.toList());
```

**Constructor references are semantically equivalent to lambdas:**

```java
// These are identical
map.map(Point::new);
map.map(p -> new Point(p));
```

Constructor references make the code more concise and clearly signal intent (instantiation), while lambdas are more explicit about the operation.

### Note for C++ Background

C++ function pointers and callable objects (functors, lambdas) serve a similar purpose to Java's functional interfaces and method references. C++ has no direct equivalent to Java's method reference syntax — instead, you typically use `std::function` or raw function pointers and manually bind member function pointers using `std::bind` or lambda wrappers. C++11 and later lambda syntax is similar to Java's but with more verbose type declarations. C++ streams (ranges in C++20) are less integrated with the language than Java's Stream API, which is built around functional interfaces and syntactic sugar. Java's Optional is similar in spirit to C++17's `std::optional`, though Java's integration with Streams makes Optional more central to Java's design.
