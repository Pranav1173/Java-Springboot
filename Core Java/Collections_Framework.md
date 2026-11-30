# Collections Framework (Java)

## Table of Contents

1. [Collection API](#1-collection-api)
2. [ArrayList](#2-arraylist)
3. [Set in Java](#3-set-in-java)
4. [Map in Java](#4-map-in-java)
5. [Comparator vs Comparable](#5-comparator-vs-comparable)

---

## 1. Collection API

The **Collections Framework** is Java's standard library for storing and manipulating groups of objects. It provides a unified architecture of interfaces and implementations that handle dynamic collections — groups of objects that can grow, shrink, and be accessed/modified in various ways.

**Why Collections exist:** Arrays (section on Arrays) have a fixed size known at creation time and cannot change. Real applications need dynamic containers — lists that grow as elements are added, sets that prevent duplicates, maps that associate keys with values. The Collections Framework provides all of this with well-optimized implementations.

**Core interfaces:**

```
        Iterable
            ↓
        Collection (root interface for collections)
       /    |    \
    List   Set   Map
```

**Collection** (the root interface) defines operations common to all collections:

```java
public interface Collection<E> {
    boolean add(E e);              // add element
    boolean remove(Object o);      // remove element
    boolean contains(Object o);    // check if element exists
    int size();                    // number of elements
    boolean isEmpty();             // true if size is 0
    void clear();                  // remove all elements
    Iterator<E> iterator();        // iterate over elements
    // ... and more
}
```

**Three main branches:**

1. **List** — ordered collection, allows duplicates, accessed by index.
   - `ArrayList` — resizable array, fast random access.
   - `LinkedList` — doubly-linked list, fast insertion/deletion at ends.

2. **Set** — unordered, no duplicates, membership checking is primary use.
   - `HashSet` — hash table based, fastest for lookup and addition.
   - `TreeSet` — sorted set, maintains elements in order.

3. **Map** — key-value pairs, no duplicate keys, lookup by key.
   - `HashMap` — hash table based, fastest for lookup.
   - `TreeMap` — sorted by key, maintains order.

(Queue also exists but is less commonly used in typical application code compared to List, Set, Map.)

**Generic syntax** — Collections use Java's generics (type parameters) to enforce type safety at compile time:

```java
List<String> names = new ArrayList<>();   // List of Strings
names.add("Alice");
names.add("Bob");
// names.add(123);   // compile error — ArrayList<String> only accepts Strings

for (String name : names) {
    System.out.println(name.toUpperCase());   // safe to call String methods
}
```

Without generics (old pre-Java 5 style, rarely seen now but still legal):

```java
List names = new ArrayList();   // untyped List
names.add("Alice");
names.add(123);                  // allowed — List accepts anything
String first = (String) names.get(0);   // requires explicit cast
```

This old style is error-prone (casts can fail at runtime) and is avoided in modern code.

**Choosing a collection type:**

- Need ordered access by index? Use `List` (typically `ArrayList`).
- Need to prevent duplicates and check membership? Use `Set` (typically `HashSet`).
- Need to associate values with keys? Use `Map` (typically `HashMap`).

---

## 2. ArrayList

**ArrayList** is a resizable array implementation of the `List` interface — it dynamically grows as elements are added, providing convenient methods for insertion, deletion, and access by index.

```java
List<Integer> nums = new ArrayList<>();

nums.add(10);           // append to end
nums.add(20);
nums.add(30);

System.out.println(nums.get(0));          // 10 — access by index
System.out.println(nums.size());          // 3

nums.add(1, 15);        // insert 15 at index 1
System.out.println(nums);                 // [10, 15, 20, 30]

nums.remove(1);         // remove element at index 1
System.out.println(nums);                 // [10, 20, 30]

nums.set(0, 100);       // replace element at index 0
System.out.println(nums);                 // [100, 20, 30]
```

**Key methods:**

```java
List<String> list = new ArrayList<>();

list.add(element);              // append
list.add(index, element);       // insert at index
list.remove(index);             // remove by index
list.remove(object);            // remove by value (first occurrence)
list.get(index);                // retrieve by index
list.set(index, element);       // replace at index
list.size();                    // number of elements
list.contains(object);          // true if element is in list
list.indexOf(object);           // index of first occurrence, -1 if not found
list.clear();                   // remove all elements
list.subList(from, to);         // view of elements from index 'from' to 'to' (exclusive)
```

**Iterating an ArrayList:**

```java
List<String> fruits = new ArrayList<>();
fruits.add("apple");
fruits.add("banana");
fruits.add("cherry");

// Enhanced for loop
for (String fruit : fruits) {
    System.out.println(fruit);
}

// Traditional index-based loop
for (int i = 0; i < fruits.size(); i++) {
    System.out.println(fruits.get(i));
}

// Iterator (useful if removing while iterating)
Iterator<String> it = fruits.iterator();
while (it.hasNext()) {
    String fruit = it.next();
    if (fruit.length() > 5) {
        it.remove();   // safe to remove via iterator
    }
}
```

**Important: don't remove elements from a List while iterating with enhanced for loop or index-based loop — this causes exceptions or skipped elements.** Use an Iterator's `remove()` method instead, or collect elements to remove separately and remove them after iteration.

```java
// WRONG — causes exceptions or skips elements
for (String fruit : fruits) {
    if (fruit.equals("banana")) {
        fruits.remove(fruit);   // ConcurrentModificationException
    }
}

// CORRECT — use iterator
Iterator<String> it = fruits.iterator();
while (it.hasNext()) {
    if (it.next().equals("banana")) {
        it.remove();   // safe
    }
}
```

**ArrayList internals:**

Internally, `ArrayList` maintains a backing array that starts small (capacity ~10) and doubles whenever it runs out of space. This amortized O(1) growth means `add()` to the end is fast on average, even though occasionally a resize forces an O(n) copy of all existing elements.

```
Initial: capacity = 10, size = 0, array = [_, _, _, _, _, _, _, _, _, _]

After 10 adds: capacity = 10, size = 10, array = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]

11th add: array is full, so allocate new array of capacity 20, copy all 10 elements, add 11th
          capacity = 20, size = 11, array = [1, 2, 3, ..., 10, 11, _, _, _, _, _, _, _, _, _, _, _, _, _, _]
```

**Performance characteristics:**

| Operation | Time Complexity | Notes |
|---|---|---|
| `add(E e)` — append | O(1) amortized | Usually fast; occasionally O(n) on resize |
| `add(int index, E e)` — insert at index | O(n) | Must shift elements after insertion point |
| `get(int index)` | O(1) | Direct array access |
| `set(int index, E e)` | O(1) | Direct array access |
| `remove(int index)` | O(n) | Must shift subsequent elements |
| `remove(Object o)` | O(n) | Must scan entire list to find and remove |
| `contains(Object o)` | O(n) | Must scan entire list |

**ArrayList is ideal for:**

- Sequential access (`for` loop over indices).
- Appending to the end frequently.
- Random access by index.

**ArrayList is poor for:**

- Frequent insertion/deletion in the middle (use `LinkedList` instead).
- Checking presence of an element millions of times (use `HashSet` instead).

**Initialization shortcuts:**

```java
// Empty ArrayList
List<Integer> nums = new ArrayList<>();

// With initial capacity hint (doesn't populate, just preallocates storage)
List<String> names = new ArrayList<>(100);

// Literal initialization (immutable list)
List<String> colors = Arrays.asList("red", "green", "blue");

// Or mutable version of literal
List<String> colors2 = new ArrayList<>(Arrays.asList("red", "green", "blue"));
```

---

## 3. Set in Java

A **Set** is an unordered collection that enforces uniqueness — no two elements are equal (by the object's `equals()` method). Sets are typically used when membership checking ("Is X in the set?") or duplicate elimination is the primary concern, not ordered access.

**Common Set implementations:**

**HashSet** — uses a hash table, fastest for add/remove/lookup:

```java
Set<String> fruits = new HashSet<>();
fruits.add("apple");
fruits.add("banana");
fruits.add("apple");     // duplicate — not added

System.out.println(fruits.size());       // 2, not 3
System.out.println(fruits.contains("apple"));   // true
fruits.remove("banana");
System.out.println(fruits);              // [apple] (order is unpredictable)
```

**TreeSet** — maintains elements in sorted order (by their natural order or a custom Comparator):

```java
Set<Integer> nums = new TreeSet<>();
nums.add(5);
nums.add(2);
nums.add(8);
nums.add(2);     // duplicate — not added

System.out.println(nums);                // [2, 5, 8] — sorted order
System.out.println(nums.first());        // 2
System.out.println(nums.last());         // 8
System.out.println(nums.headSet(7));     // [2, 5] — elements < 7
```

**Key Set methods:**

```java
Set<String> set = new HashSet<>();

set.add(element);              // add element (returns false if already present)
set.remove(element);           // remove element
set.contains(element);         // true if present
set.size();                    // number of elements
set.isEmpty();                 // true if empty
set.clear();                   // remove all

// Set operations
Set<String> other = new HashSet<>(Arrays.asList("a", "b", "c"));
set.addAll(other);             // union
set.retainAll(other);          // intersection (keep only elements in other)
set.removeAll(other);          // difference (remove elements in other)
```

**Iterating a Set:**

```java
Set<String> names = new HashSet<>(Arrays.asList("Alice", "Bob", "Charlie"));

// Enhanced for loop
for (String name : names) {
    System.out.println(name);
}

// Iterator
Iterator<String> it = names.iterator();
while (it.hasNext()) {
    System.out.println(it.next());
}

// Stream API (modern)
names.forEach(name -> System.out.println(name));
```

Note that Set iteration order is unpredictable for `HashSet` (depends on hash codes) but sorted for `TreeSet`.

**Equality in Sets:**

For an object to be added to a Set (and checked for duplicates), it must implement `equals()` correctly. Two objects are considered equal (duplicate) if `equals()` returns true:

```java
class Student {
    String name;
    int id;
    
    public Student(String name, int id) {
        this.name = name;
        this.id = id;
    }
    
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Student)) return false;
        Student s = (Student) o;
        return this.id == s.id;   // two students are equal if same ID
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);   // must override hashCode too for HashSet
    }
}
```

```java
Set<Student> students = new HashSet<>();
students.add(new Student("Alice", 1));
students.add(new Student("Bob", 2));
students.add(new Student("Alice", 1));   // same ID as first — not added

System.out.println(students.size());     // 2
```

**Important for HashSet:** if you override `equals()`, you *must* also override `hashCode()` consistently. If two objects are equal, they must have the same hash code. Violating this breaks HashSet's internal organization.

**Performance characteristics:**

| Operation | HashSet | TreeSet |
|---|---|---|
| `add(E e)` | O(1) avg | O(log n) |
| `remove(E e)` | O(1) avg | O(log n) |
| `contains(E e)` | O(1) avg | O(log n) |
| Iteration | O(n) | O(n) |
| Space | O(n) | O(n) |

HashSet is faster for most operations; TreeSet is preferred when sorted order is needed.

---

## 4. Map in Java

A **Map** is a collection of key-value pairs, where each key maps to exactly one value. Maps are used for lookups by key, caching, configuration, and any situation where you need to associate data with unique identifiers.

**Common Map implementations:**

**HashMap** — uses a hash table, fastest for lookup by key:

```java
Map<String, Integer> ages = new HashMap<>();

ages.put("Alice", 25);
ages.put("Bob", 30);
ages.put("Charlie", 35);

System.out.println(ages.get("Alice"));        // 25
System.out.println(ages.get("David"));        // null (key not present)
System.out.println(ages.getOrDefault("David", 0));   // 0 (default if not found)

ages.put("Alice", 26);                        // overwrites previous value
System.out.println(ages.get("Alice"));        // 26

ages.remove("Bob");
System.out.println(ages.size());              // 2
```

**TreeMap** — maintains keys in sorted order:

```java
Map<Integer, String> scores = new TreeMap<>();

scores.put(100, "Alice");
scores.put(85, "Bob");
scores.put(92, "Charlie");

System.out.println(scores);                   // {85=Bob, 92=Charlie, 100=Alice} — sorted by key
System.out.println(scores.firstKey());        // 85
System.out.println(scores.lastKey());         // 100
System.out.println(scores.headMap(95));       // {85=Bob, 92=Charlie} — keys < 95
```

**Key Map methods:**

```java
Map<String, String> map = new HashMap<>();

map.put(key, value);           // associate key with value
map.get(key);                  // retrieve value for key (null if not found)
map.getOrDefault(key, default); // retrieve value, or default if not found
map.containsKey(key);          // true if key exists
map.containsValue(value);      // true if value exists (slower, must scan all)
map.remove(key);               // remove key-value pair
map.size();                    // number of key-value pairs
map.clear();                   // remove all pairs
map.keySet();                  // Set of all keys
map.values();                  // Collection of all values
map.entrySet();                // Set of all key-value pairs (as Entry objects)
```

**Iterating a Map:**

```java
Map<String, Integer> ages = new HashMap<>();
ages.put("Alice", 25);
ages.put("Bob", 30);
ages.put("Charlie", 35);

// Iterate over keys
for (String name : ages.keySet()) {
    System.out.println(name + ": " + ages.get(name));
}

// Iterate over values
for (Integer age : ages.values()) {
    System.out.println("Age: " + age);
}

// Iterate over key-value pairs (most efficient)
for (Map.Entry<String, Integer> entry : ages.entrySet()) {
    System.out.println(entry.getKey() + ": " + entry.getValue());
}

// Using forEach with lambda
ages.forEach((name, age) -> System.out.println(name + ": " + age));
```

**Entry.getValue()** and **Entry.getKey()** allow direct access to both parts of a key-value pair without a second lookup — this is the most efficient way to iterate when you need both key and value.

**Practical example — counting word frequency:**

```java
Map<String, Integer> wordCount = new HashMap<>();

String[] words = {"apple", "banana", "apple", "cherry", "banana", "apple"};

for (String word : words) {
    wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
}

System.out.println(wordCount);     // {apple=3, banana=2, cherry=1}

// Find most frequent word
String mostFrequent = "";
int maxCount = 0;
for (Map.Entry<String, Integer> entry : wordCount.entrySet()) {
    if (entry.getValue() > maxCount) {
        maxCount = entry.getValue();
        mostFrequent = entry.getKey();
    }
}
System.out.println(mostFrequent + ": " + maxCount);   // apple: 3
```

**Null keys and values:**

HashMap allows one null key and multiple null values:

```java
Map<String, String> map = new HashMap<>();

map.put(null, "no key");        // allowed
map.put("null", null);          // allowed

System.out.println(map.get(null));    // "no key"
System.out.println(map.get("null"));  // null (ambiguous — is value null, or key not found?)
```

TreeMap does not allow null keys (because it cannot compare null with other keys to determine sort order), but does allow null values.

**Performance characteristics:**

| Operation | HashMap | TreeMap |
|---|---|---|
| `put(K, V)` | O(1) avg | O(log n) |
| `get(K)` | O(1) avg | O(log n) |
| `remove(K)` | O(1) avg | O(log n) |
| `containsKey(K)` | O(1) avg | O(log n) |
| Iteration | O(n) | O(n) |
| Space | O(n) | O(n) |

HashMap is faster; TreeMap is preferred when sorted key order is needed.

---

## 5. Comparator vs Comparable

When sorting a collection, Java needs to know how to order elements. Two interfaces provide this:

**Comparable** — an object defines its natural ordering by implementing the `Comparable<T>` interface (one-time, built-in to the class):

```java
class Student implements Comparable<Student> {
    String name;
    int score;
    
    public Student(String name, int score) {
        this.name = name;
        this.score = score;
    }
    
    @Override
    public int compareTo(Student other) {
        // return negative if this < other, 0 if equal, positive if this > other
        // natural ordering: sort by score (ascending)
        return Integer.compare(this.score, other.score);
    }
    
    @Override
    public String toString() {
        return name + "(" + score + ")";
    }
}
```

```java
List<Student> students = new ArrayList<>();
students.add(new Student("Alice", 85));
students.add(new Student("Bob", 92));
students.add(new Student("Charlie", 78));

Collections.sort(students);   // uses compareTo() — sorts by score

for (Student s : students) {
    System.out.println(s);    // Charlie(78), Alice(85), Bob(92)
}
```

The `compareTo()` method's return value convention:

```java
int result = a.compareTo(b);

if (result < 0) {
    // a is less than b — a should come before b in sorted order
}
else if (result == 0) {
    // a equals b
}
else {
    // a is greater than b — a should come after b
}
```

**Comparator** — a separate object defines a custom ordering (can define multiple per class, swapped in as needed):

```java
class Student {
    String name;
    int score;
    
    // no implements Comparable — natural ordering undefined
    
    public Student(String name, int score) {
        this.name = name;
        this.score = score;
    }
    
    @Override
    public String toString() {
        return name + "(" + score + ")";
    }
}
```

```java
// Custom comparators — each defines a different ordering
Comparator<Student> byScore = new Comparator<Student>() {
    @Override
    public int compare(Student a, Student b) {
        return Integer.compare(a.score, b.score);   // ascending by score
    }
};

Comparator<Student> byScoreDesc = new Comparator<Student>() {
    @Override
    public int compare(Student a, Student b) {
        return Integer.compare(b.score, a.score);   // descending (reversed)
    }
};

Comparator<Student> byName = new Comparator<Student>() {
    @Override
    public int compare(Student a, Student b) {
        return a.name.compareTo(b.name);            // alphabetical
    }
};
```

```java
List<Student> students = new ArrayList<>();
students.add(new Student("Alice", 85));
students.add(new Student("Bob", 92));
students.add(new Student("Charlie", 78));

Collections.sort(students, byScore);       // sort by score ascending
System.out.println(students);              // Charlie(78), Alice(85), Bob(92)

Collections.sort(students, byScoreDesc);   // sort by score descending
System.out.println(students);              // Bob(92), Alice(85), Charlie(78)

Collections.sort(students, byName);        // sort alphabetically
System.out.println(students);              // Alice(85), Bob(92), Charlie(78)
```

**Modern (Java 8+) syntax using lambdas:**

```java
// instead of verbose Comparator with anonymous class, use lambda
students.sort((a, b) -> Integer.compare(a.score, b.score));
// or
students.sort(Comparator.comparingInt(s -> s.score));
students.sort(Comparator.comparingInt(s -> s.score).reversed());   // descending
students.sort(Comparator.comparing(s -> s.name));                 // alphabetical
```

**Choosing between Comparable and Comparator:**

| Aspect | Comparable | Comparator |
|---|---|---|
| **Definition** | Implement in the class | Create as separate object |
| **Natural order** | One per class (built-in) | Multiple per class (swappable) |
| **Flexibility** | Less flexible | More flexible |
| **Usage** | `Collections.sort(list)` | `Collections.sort(list, comp)` |
| **Best for** | Classes with obvious "natural" order (e.g., Person by age) | Custom or temporary orderings |

Use **Comparable** if the class has a clear, single natural ordering (e.g., Student by ID). Use **Comparator** for alternative orderings or when you cannot modify the original class.

**Comparators in Collections:**

Comparator is especially useful with `TreeSet` and `TreeMap`, which use it to maintain sorted order:

```java
// TreeSet with custom order — highest score first
Set<Student> topStudents = new TreeSet<>(
    (a, b) -> Integer.compare(b.score, a.score)   // descending
);

topStudents.add(new Student("Alice", 85));
topStudents.add(new Student("Bob", 92));
topStudents.add(new Student("Charlie", 78));

for (Student s : topStudents) {
    System.out.println(s);   // Bob(92), Alice(85), Charlie(78) — order is maintained
}
```

**Chaining Comparators** (Java 8+) — sort by multiple criteria:

```java
List<Student> students = new ArrayList<>();
students.add(new Student("Alice", "A", 85));
students.add(new Student("Bob", "B", 92));
students.add(new Student("Charlie", "A", 85));

// Sort first by grade, then by score (descending), then by name
Comparator<Student> comp = Comparator.comparing((Student s) -> s.grade)
    .thenComparingInt(s -> -s.score)
    .thenComparing(s -> s.name);

students.sort(comp);
```

### Note for C++ Background

C++ function pointers and `std::function` provide similar custom comparison functionality. `std::sort()` accepts a comparison function (or function object/lambda). A key difference: Java's distinction between `Comparable` (object defines self-comparison) and `Comparator` (external ordering object) is more explicit than C++'s approach, where `operator<` is overloaded in the class and external comparators are passed separately. C++ also does not have the equivalent of Java's `TreeSet`/`TreeMap` built-in (though `std::set` and `std::map` exist, they require a comparison function template parameter, not a runtime object). Java's design is more object-oriented; C++'s is more template-driven.
