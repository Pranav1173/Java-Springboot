# Arrays (Java)

## Table of Contents

1. [Need for Arrays](#1-need-for-arrays)
2. [Array Creation](#2-array-creation)
3. [Enhanced For Loop](#3-enhanced-for-loop)
4. [Multidimensional Array](#4-multidimensional-array)
5. [Jagged and 3D Arrays](#5-jagged-and-3d-arrays)
6. [Array of Objects](#6-array-of-objects)
7. [Drawbacks of Arrays](#7-drawbacks-of-arrays)

---

## 1. Need for Arrays

Without arrays, storing a collection of related values means declaring one variable per value:

```java
int score1 = 85;
int score2 = 90;
int score3 = 78;
int score4 = 92;
// what happens when there are 500 scores, not 4?
```

This does not scale — the number of variables must be known and hand-written at compile time, there is no way to loop over "all the scores" programmatically, and adding a 501st score means editing the source code itself. An array solves this by holding a fixed-size sequence of same-typed values under a single name, indexed by position:

```java
int[] scores = {85, 90, 78, 92};

for (int i = 0; i < scores.length; i++) {
    System.out.println(scores[i]);
}
```

Now the number of scores can be arbitrary, and a loop can process however many there are without the source code needing to change.

---

## 2. Array Creation

Three ways to bring an array into existence:

```java
// 1. Declare, then allocate with 'new' — elements default-initialized (0, null, false, etc.)
int[] arr1 = new int[5];

// 2. Allocate and initialize with specific values via 'new'
int[] arr2 = new int[]{10, 20, 30};

// 3. Array literal — shorthand for #2, only legal at the point of declaration
int[] arr3 = {10, 20, 30};
```

```java
arr1[0] = 100;              // assign
int x = arr1[0];              // read
int len = arr1.length;         // length is a FIELD, not a method — no parentheses
```

**Array size is fixed at creation and can never change afterward** — `new int[5]` is permanently a 5-element array. This limitation is the entire reason `ArrayList` exists (see section 7, and the Data Structures notes).

`int[] arr` and `int arr[]` are both legal syntax for the declaration (the second is inherited from C-style syntax) — `int[] arr` is the conventional, preferred style in Java, since it keeps the type (`int[]`) visually together rather than splitting the brackets away from the base type.

---

## 3. Enhanced For Loop

The for-each loop reads every element of an array (or any `Iterable`) in order, without needing to manage an index variable at all:

```java
int[] scores = {85, 90, 78, 92};

for (int score : scores) {
    System.out.println(score);
}
```

**The trade-off:** the loop variable (`score` above) is a **copy** of each element, not a reference back into the array — assigning to it has no effect on the underlying array.

```java
for (int score : scores) {
    score = 0;     // does NOT modify the array — this only reassigns the local copy
}
System.out.println(scores[0]);   // still 85, unaffected
```

Mutating the array itself requires the index-based form instead:

```java
for (int i = 0; i < scores.length; i++) {
    scores[i] = 0;    // this genuinely modifies the array
}
```

### Note for C++ Background

This exact trade-off already appears in the C++ notes on range-based for loops: `for (int score : scores)` in C++ is also a value copy by default, and C++'s `for (int &score : scores)` (reference form) is what allows in-place mutation directly through the loop variable — Java has no equivalent syntax; the index-based loop is the only way to mutate array elements while iterating in Java.

---

## 4. Multidimensional Array

A 2D array in Java is, more precisely, an array of arrays — each row is itself a separate, independently-allocated 1D array.

```java
int[][] grid = new int[3][4];    // 3 rows, 4 columns, all initialized to 0

grid[1][2] = 99;                  // row 1, column 2
System.out.println(grid.length);      // 3 — number of rows
System.out.println(grid[0].length);    // 4 — number of columns in row 0
```

**Literal initialization:**

```java
int[][] matrix = {
    {1, 2, 3},
    {4, 5, 6},
    {7, 8, 9}
};
```

**Iterating a 2D array** — nested loops, or a nested enhanced for loop:

```java
for (int i = 0; i < matrix.length; i++) {
    for (int j = 0; j < matrix[i].length; j++) {
        System.out.print(matrix[i][j] + " ");
    }
    System.out.println();
}

// Enhanced form — outer variable is a row (itself an int[]), inner iterates that row
for (int[] row : matrix) {
    for (int val : row) {
        System.out.print(val + " ");
    }
    System.out.println();
}
```

### Note for C++ Background

A C++ `int grid[3][4]` is a single contiguous block of 12 `int`s, with row/column indexing computed by the compiler as offset arithmetic into that one block. Java's `int[3][4]` is structurally different underneath — it is an array of 3 references, each pointing to its own independently-allocated 4-element array. This is precisely what makes jagged arrays (section 5) possible in Java without any special syntax: since each row is already its own separate array object, there is no requirement that every row be the same length.

---

## 5. Jagged and 3D Arrays

**Jagged arrays** — a 2D array whose rows have different lengths, possible because (as section 4's C++ comparison explains) each row is already an independent array object under the hood:

```java
int[][] jagged = new int[3][];    // allocate 3 rows, but not their contents yet
jagged[0] = new int[]{1, 2};
jagged[1] = new int[]{3, 4, 5, 6};
jagged[2] = new int[]{7};

for (int[] row : jagged) {
    System.out.println(Arrays.toString(row));
}
// [1, 2]
// [3, 4, 5, 6]
// [7]
```

This is useful whenever the data itself is naturally ragged — a triangular structure (row `i` having `i+1` elements, as in Pascal's Triangle), or a list of student records where each student took a different number of exams.

**3D arrays** — the same array-of-arrays idea, one level deeper:

```java
int[][][] cube = new int[2][3][4];   // 2 blocks, each 3x4

cube[0][1][2] = 42;

for (int[][] block : cube) {
    for (int[] row : block) {
        System.out.println(Arrays.toString(row));
    }
}
```

3D (and higher) arrays are used far less often than 1D/2D in typical application code, but appear regularly in numerical/scientific computation and in some grid-based algorithmic problems (a 3D state space in dynamic programming, for instance).

---

## 6. Array of Objects

An array's element type can be a class, not only a primitive — each slot then holds a reference, exactly the way a single object variable does.

```java
class Student {
    String name;
    int score;
    Student(String name, int score) {
        this.name = name;
        this.score = score;
    }
}
```

```java
Student[] students = new Student[3];   // 3 slots, each currently null — NOT 3 Student objects yet

students[0] = new Student("Alice", 90);
students[1] = new Student("Bob", 85);
// students[2] is still null

for (Student s : students) {
    if (s != null) {
        System.out.println(s.name + ": " + s.score);
    }
}
```

**The pitfall this example is deliberately showing:** `new Student[3]` allocates space for 3 *references*, each defaulting to `null` — it does **not** call the `Student` constructor three times. Forgetting this and immediately trying `students[2].score` without first assigning `students[2] = new Student(...)` throws a `NullPointerException`, since `students[2]` is still `null` at that point.

### Note for C++ Background

`Student* students[3];` in C++ (an array of pointers) is the closer structural match to Java's `Student[] students` — both are arrays of references/pointers, defaulting to null/uninitialized, requiring explicit construction per slot. `Student students[3];` in C++ (an array of actual objects, not pointers) has no direct Java equivalent at all, since a Java array of a reference type can only ever hold references — there is no way to make a Java array hold the actual objects inline the way a C++ array-of-values can.

---

## 7. Drawbacks of Arrays

- **Fixed size** — an array's length is locked in at creation (section 2) and can never grow or shrink; "resizing" in practice means allocating an entirely new, larger array and copying every element across.
- **Homogeneous type only** — every element must be the declared type (or a subtype, for an object array) — there is no way to mix genuinely unrelated types in one array the way some other languages allow.
- **Costly insertion/deletion in the middle** — inserting or removing an element anywhere other than the end requires manually shifting every subsequent element, an `O(n)` operation with no built-in support (an array has no `insert`/`remove` method at all — this logic has to be hand-written).
- **No built-in search/sort convenience beyond the static helpers** — `Arrays.sort()` and `Arrays.binarySearch()` exist as static utility methods, but there is no `array.sort()` instance method the way collections provide `list.sort()`.

These limitations are exactly what motivate `ArrayList` (a resizable array — see the Data Structures notes) for most everyday code: a plain array remains the right choice specifically when the size is genuinely fixed and known up front, and the direct, unboxed memory layout of a primitive array's performance matters.
