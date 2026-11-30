# Testing with JUnit 5 (Java)

## Table of Contents

1. [Introduction to JUnit 5](#1-introduction-to-junit-5)
2. [Unit Testing Without JUnit 5](#2-unit-testing-without-junit-5)
3. [@Test Annotation](#3-test-annotation)
4. [Maven Project Setup](#4-maven-project-setup)
5. [Multiple Test Cases](#5-multiple-test-cases)
6. [Surefire Plugin for Maven Project](#6-surefire-plugin-for-maven-project)
7. [assertNotEquals() Method](#7-assertnotequals-method)
8. [Assertions on an Array](#8-assertions-on-an-array)
9. [Testing Performance of a Unit](#9-testing-performance-of-a-unit)
10. [@BeforeEach and @AfterEach](#10-beforeeach-and-aftereach)
11. [TestInstance Behaviour](#11-testinstance-behaviour)
12. [Assumptions](#12-assumptions)
13. [Executing Tests Repeatedly](#13-executing-tests-repeatedly)
14. [@ParameterizedTest and @CsvSource](#14-parameterizedtest-and-csvsource)
15. [Unit Testing vs Regular Application Testing](#15-unit-testing-vs-regular-application-testing)
16. [Writing Tests with JUnit 5 Without Maven](#16-writing-tests-with-junit-5-without-maven)
17. [Assertions](#17-assertions)
18. [Writing Test Cases and Running Them in a Maven Project](#18-writing-test-cases-and-running-them-in-a-maven-project)
19. [Write Tests Then Code](#19-write-tests-then-code)
20. [More on assertEquals() Method](#20-more-on-assertequals-method)
21. [assertTrue()](#21-asserttrue)
22. [Testing for an Exception](#22-testing-for-an-exception)
23. [Making Tests Selective and Readable](#23-making-tests-selective-and-readable)
24. [@BeforeAll and @AfterAll](#24-beforeall-and-afterall)
25. [Conditional Test Execution](#25-conditional-test-execution)
26. [Nested Test Classes](#26-nested-test-classes)
27. [@ParameterizedTest and @ValueSource](#27-parameterizedtest-and-valuesource)

---

Most examples in this file use the same small class under test, so it is defined once here:

```java
package com.example.calc;

public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Divisor cannot be zero");
        }
        return a / b;
    }

    public boolean isEven(int n) {
        return n % 2 == 0;
    }
}
```

---

## 1. Introduction to JUnit 5

**JUnit** is the de facto standard unit testing framework for Java. A **unit test** verifies that one small piece of code (usually a method or a class) behaves as expected, in isolation from the rest of the system.

JUnit 5 is composed of three sub-projects:

```
JUnit 5
├── JUnit Platform    - foundation; launches test frameworks from IDEs, Maven, Gradle
├── JUnit Jupiter     - the programming model used to write tests (what we use)
└── JUnit Vintage     - runs older JUnit 3 and JUnit 4 tests on the new platform
```

Annotations and assertions come from packages under `org.junit.jupiter.api`:

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
```

A minimal JUnit 5 test:

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculatorTest {

    @Test
    void addingTwoPositiveNumbersReturnsTheirSum() {
        Calculator calc = new Calculator();
        assertEquals(5, calc.add(2, 3));
    }
}
```

Key points:

- Test classes and methods do not need to be `public` (package-private is the norm).
- Test methods must not be `private`, must not return a value, and must not take parameters (unless used with parameterized tests, section 14).
- A test passes if it completes without throwing an exception; a failed assertion throws `AssertionFailedError`, which marks the test as failed.

### Note for C++ Background

C++ has several testing frameworks (Google Test, Catch2, Boost.Test, doctest). They serve the same purpose as JUnit, but JUnit is more tightly integrated with the build tool ecosystem. In C++ you often register tests with macros such as `TEST(Suite, Name)` in Google Test, whereas JUnit uses plain annotations like `@Test` on ordinary methods.

---

## 2. Unit Testing Without JUnit 5

Before frameworks, developers often wrote tests as a plain `main` method using `if` statements and print output:

```java
public class CalculatorManualTest {

    public static void main(String[] args) {
        Calculator calc = new Calculator();

        if (calc.add(2, 3) == 5) {
            System.out.println("add test PASSED");
        } else {
            System.out.println("add test FAILED");
        }

        if (calc.isEven(4)) {
            System.out.println("isEven test PASSED");
        } else {
            System.out.println("isEven test FAILED");
        }
    }
}
```

This approach has serious limitations:

- There is no standard way to report results. Each developer invents their own output format.
- Exceptions thrown inside a check can stop the whole program, so later checks never run.
- Nothing integrates with build tools, so results are not collected automatically.
- There are no lifecycle hooks for setup and cleanup, and no way to run a subset of tests.
- Comparing results with `==` on objects, strings, or floating point values is error-prone.

JUnit replaces all of this with a standard runner, structured reporting, assertion methods that describe failures clearly, and lifecycle annotations.

---

## 3. @Test Annotation

The `@Test` annotation marks a method as a test case. The JUnit runner discovers it and executes it.

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    @Test
    void addReturnsSum() {
        Calculator calc = new Calculator();
        assertEquals(7, calc.add(3, 4));
    }

    @Test
    void isEvenReturnsTrueForEvenNumbers() {
        Calculator calc = new Calculator();
        assertTrue(calc.isEven(10));
    }

    // Not a test: no @Test annotation, so the runner ignores it
    void helperMethod() {
        System.out.println("This never runs as a test");
    }
}
```

Test method naming is a matter of style. Descriptive names such as `addReturnsSum` or `divideByZeroThrowsException` make failure reports readable, because the name appears directly in the test report.

---

## 4. Maven Project Setup

Maven manages dependencies and the build. A standard project layout separates production code from test code:

```
my-calculator/
├── pom.xml
└── src/
    ├── main/
    │   └── java/
    │       └── com/example/calc/
    │           └── Calculator.java
    └── test/
        └── java/
            └── com/example/calc/
                └── CalculatorTest.java
```

A `pom.xml` that enables JUnit 5:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>my-calculator</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.2</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

Key points:

- `<scope>test</scope>` means the JUnit jar is available only when compiling and running tests, not in the shipped application.
- The `junit-jupiter` artifact is an aggregator. It pulls in the API, the engine, and the parameterized-test support (section 14).
- Common commands:

```
mvn clean        # delete old build output
mvn compile      # compile main code
mvn test         # compile and run all tests
mvn package      # build the jar (also runs tests)
```

---

## 5. Multiple Test Cases

A test class usually contains many test methods, each covering one behaviour. Each method runs independently.

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    private final Calculator calc = new Calculator();

    @Test
    void addPositiveNumbers() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    void addNegativeNumbers() {
        assertEquals(-5, calc.add(-2, -3));
    }

    @Test
    void addZero() {
        assertEquals(4, calc.add(4, 0));
    }

    @Test
    void divideEvenly() {
        assertEquals(3, calc.divide(9, 3));
    }

    @Test
    void isEvenDetectsEvenAndOddNumbers() {
        assertTrue(calc.isEven(8));
        assertFalse(calc.isEven(7));
    }
}
```

Guidelines for good test suites:

- One concept per test method. Multiple assertions are fine when they describe one behaviour.
- Tests must not depend on each other. JUnit does not guarantee execution order.
- Cover normal cases, boundary cases (zero, negative, maximum values), and error cases.

---

## 6. Surefire Plugin for Maven Project

The **Maven Surefire plugin** is the component that actually runs tests during the `test` phase. It discovers test classes, launches them through the JUnit Platform, and writes reports.

For JUnit 5 you need Surefire 2.22.0 or later. Declaring the version explicitly avoids relying on an old default:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.2.5</version>
        </plugin>
    </plugins>
</build>
```

Surefire's default naming pattern picks up classes whose names match:

```
**/Test*.java
**/*Test.java
**/*Tests.java
**/*TestCase.java
```

So `CalculatorTest.java` is detected automatically, but `CalculatorChecks.java` is not.

Typical output of `mvn test`:

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.example.calc.CalculatorTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.042 s
[INFO] BUILD SUCCESS
```

Reports are written to `target/surefire-reports/`. Failure details, including stack traces, appear there as XML and text files.

Surefire can also be used to run a single test class from the command line:

```
mvn test -Dtest=CalculatorTest
mvn test -Dtest=CalculatorTest#addPositiveNumbers
```

---

## 7. assertNotEquals() Method

`assertNotEquals` verifies that two values are different. It is the negation of `assertEquals`.

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotEqualsExamples {

    @Test
    void differentValuesAreNotEqual() {
        Calculator calc = new Calculator();
        assertNotEquals(10, calc.add(2, 3));   // 5 is not 10, so this passes
    }

    @Test
    void stringsWithDifferentContentAreNotEqual() {
        String result = "hello".toUpperCase();
        assertNotEquals("hello", result);      // "HELLO" is not "hello"
    }

    @Test
    void objectsAreComparedByEquals() {
        // assertNotEquals uses equals(), not ==
        assertNotEquals(new String("java"), "python");
    }
}
```

Using `assertNotEquals` makes the intent clearer than `assertTrue(a != b)`, and the failure message shows both values.

---

## 8. Assertions on an Array

Arrays in Java use reference equality with `==`, and `assertEquals` on two arrays compares references, not contents. This is a common mistake. Use `assertArrayEquals` instead.

```java
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class ArrayAssertionExamples {

    static int[] doubleEach(int[] input) {
        int[] result = new int[input.length];
        for (int i = 0; i < input.length; i++) {
            result[i] = input[i] * 2;
        }
        return result;
    }

    @Test
    void wrongWayFailsEvenWithSameContents() {
        int[] expected = {2, 4, 6};
        int[] actual = doubleEach(new int[]{1, 2, 3});

        // assertEquals(expected, actual);   // FAILS: compares array references
        assertArrayEquals(expected, actual); // PASSES: compares element by element
    }

    @Test
    void arrayOrderMatters() {
        int[] expected = {1, 2, 3};
        int[] actual = {3, 2, 1};
        assertNotEquals(Arrays.toString(expected), Arrays.toString(actual));
    }

    @Test
    void arraysOfObjects() {
        String[] expected = {"a", "b", "c"};
        String[] actual = "a,b,c".split(",");
        assertArrayEquals(expected, actual);
    }

    @Test
    void multiDimensionalArrays() {
        int[][] expected = {{1, 2}, {3, 4}};
        int[][] actual = {{1, 2}, {3, 4}};
        assertArrayEquals(expected, actual);   // deep comparison of nested arrays
    }
}
```

Note: `assertArrayEquals` compares arrays by content and respects element order. For unordered comparisons, sort both arrays first:

```java
int[] actual = {3, 1, 2};
int[] expected = {1, 2, 3};
Arrays.sort(actual);
assertArrayEquals(expected, actual);
```

---

## 9. Testing Performance of a Unit

`Assertions.assertTimeout` verifies that a piece of code finishes within a time limit. If it does not, the test fails.

```java
import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class PerformanceTests {

    static long sumTo(long n) {
        long total = 0;
        for (long i = 1; i <= n; i++) {
            total += i;
        }
        return total;
    }

    @Test
    void sumCompletesWithinLimit() {
        assertTimeout(Duration.ofMillis(500), () -> {
            long result = sumTo(10_000_000L);
            assertEquals(50000005000000L, result);
        });
    }

    @Test
    void returnsValueWhenFast() {
        String result = assertTimeout(Duration.ofSeconds(1), () -> {
            return "computed";
        });
        assertEquals("computed", result);
    }
}
```

There are two variants with different behaviour:

- `assertTimeout` lets the code finish, then checks the elapsed time. The test always runs to completion.
- `assertTimeoutPreemptively` runs the code in a separate thread and aborts it when the time limit is reached.

```java
@Test
void slowOperationIsAbortedEarly() {
    assertTimeoutPreemptively(Duration.ofMillis(100), () -> {
        Thread.sleep(5_000);   // would take 5 seconds; aborted after 100 ms
    });
}
```

Caution: timing tests are sensitive to machine load. Use generous limits, and prefer them for catching gross regressions rather than measuring precise speed. Real benchmarking belongs in dedicated tools such as JMH.

---

## 10. @BeforeEach and @AfterEach

`@BeforeEach` runs before every test method. `@AfterEach` runs after every test method. They are used for setup and cleanup that each test needs in a fresh state.

```java
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShoppingCartTest {

    private ShoppingCart cart;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();     // fresh cart before every test
        System.out.println("setUp: new cart created");
    }

    @AfterEach
    void tearDown() {
        cart = null;                   // release resources if needed
        System.out.println("tearDown: cart discarded");
    }

    @Test
    void newCartIsEmpty() {
        assertEquals(0, cart.size());
    }

    @Test
    void addingItemIncreasesSize() {
        cart.add("Book");
        assertEquals(1, cart.size());
    }

    @Test
    void cartDoesNotShareStateBetweenTests() {
        // Because setUp runs before each test, this is always empty
        assertEquals(0, cart.size());
    }
}
```

Output order for the above, per test:

```
setUp: new cart created
(test method runs)
tearDown: cart discarded
```

Rules:

- These methods must not be `private` and must not be `static` (with the default lifecycle; see section 11).
- Each test receives its own setup, so one test cannot corrupt another test's data.
- Use `@AfterEach` for cleanup such as closing files or database connections that the test opened.

---

## 11. TestInstance Behaviour

By default, JUnit creates a **new instance of the test class for each test method**. This is why instance fields set in one test are not visible in another. The annotation `@TestInstance` changes this behaviour.

Default lifecycle, `PER_METHOD`:

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DefaultLifecycleTest {

    private int counter = 0;          // reset for every test, because a new instance is created

    @Test
    void firstTest() {
        counter++;
        assertEquals(1, counter);     // always 1
    }

    @Test
    void secondTest() {
        counter++;
        assertEquals(1, counter);     // still 1, not 2 — a fresh instance was used
    }
}
```

Using `PER_CLASS`, one instance is shared by all tests in the class:

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SharedInstanceTest {

    private int counter = 0;

    @Test
    void firstTest() {
        counter++;
        assertEquals(1, counter);
    }

    @Test
    void secondTest() {
        counter++;
        // Test order is not guaranteed, so do not depend on it.
        // With PER_CLASS, counter carries over between tests.
        assertTrue(counter >= 1);
    }
}
```

With `PER_CLASS`, `@BeforeAll` and `@AfterAll` may be non-static methods (section 24). Use this lifecycle when setup is expensive, such as starting an embedded server, and the tests can safely share state. Avoid it when tests modify shared state, because it introduces order dependencies.

You can also set the default for a whole project with a file `src/test/resources/junit-platform.properties`:

```
junit.jupiter.testinstance.lifecycle.default = per_class
```

---

## 12. Assumptions

An **assumption** states a precondition for a test. If the assumption is false, the test is **aborted** (reported as skipped), not failed. This distinguishes "the environment does not support this test" from "the code is broken."

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assumptions.*;
import static org.junit.jupiter.api.Assertions.*;

class AssumptionExamples {

    @Test
    void testOnlyRunsOnLinux() {
        assumeTrue(System.getProperty("os.name").toLowerCase().contains("linux"));
        // If not Linux, the test is skipped; the rest of this body runs only on Linux
        assertEquals("/", java.io.File.separator);
    }

    @Test
    void testOnlyRunsWhenEnvironmentVariableIsSet() {
        assumeFalse(System.getenv("CI") == null);
        assertNotNull(System.getenv("CI"));
    }

    @Test
    void partialAssumption() {
        String env = System.getenv("API_KEY");

        // Only the block inside assumingThat is conditional;
        // the assertion outside it always runs.
        assumingThat(env != null, () -> {
            assertFalse(env.isBlank());
        });

        assertTrue(true);
    }
}
```

Summary of the three methods:

- `assumeTrue(condition)` aborts the test if the condition is false.
- `assumeFalse(condition)` aborts the test if the condition is true.
- `assumingThat(condition, executable)` runs the executable only when the condition holds, and lets the rest of the test continue regardless.

Assumptions are best for environment checks (operating system, JDK version, network availability), not for hiding real failures.

---

## 13. Executing Tests Repeatedly

`@RepeatedTest` runs the same test method multiple times. It is useful for checking consistent behaviour, or for exercising code with a changing internal state.

```java
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.TestInfo;
import static org.junit.jupiter.api.Assertions.*;

class RepeatedTestExamples {

    private final Calculator calc = new Calculator();

    @RepeatedTest(5)
    void addIsConsistentAcrossRepetitions() {
        assertEquals(10, calc.add(4, 6));
    }

    @RepeatedTest(value = 3, name = "Repetition {currentRepetition} of {totalRepetitions}")
    void namedRepetitions(RepetitionInfo info) {
        assertTrue(info.getCurrentRepetition() <= info.getTotalRepetitions());
    }

    @RepeatedTest(3)
    void repeatedWithTestInfo(TestInfo testInfo) {
        System.out.println("Running: " + testInfo.getDisplayName());
        assertTrue(calc.isEven(2));
    }
}
```

The default display name for each repetition is `repetition 1 of 5`, `repetition 2 of 5`, and so on. The `name` attribute customizes it using the placeholders `{displayName}`, `{currentRepetition}`, and `{totalRepetitions}`.

Each repetition runs the `@BeforeEach` and `@AfterEach` methods, so every repetition gets fresh setup.

For randomized inputs, combine repetitions with `Random` and a fixed seed when you need reproducibility:

```java
@RepeatedTest(10)
void divisionOfNonZeroDivisorDoesNotThrow(RepetitionInfo info) {
    java.util.Random rnd = new java.util.Random(info.getCurrentRepetition());
    int a = rnd.nextInt(1000);
    int b = rnd.nextInt(999) + 1;   // never zero
    assertDoesNotThrow(() -> calc.divide(a, b));
}
```

---

## 14. @ParameterizedTest and @CsvSource

A **parameterized test** runs one test method with multiple sets of arguments. Instead of writing five nearly identical tests, write one method and supply the data.

This requires the `junit-jupiter-params` module, which is included in the `junit-jupiter` dependency from section 4.

`@CsvSource` supplies each row as comma-separated values:

```java
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class AddParameterizedTest {

    private final Calculator calc = new Calculator();

    @ParameterizedTest
    @CsvSource({
        "1, 2, 3",
        "0, 0, 0",
        "-5, 5, 0",
        "100, 250, 350"
    })
    void addReturnsExpectedSum(int a, int b, int expected) {
        assertEquals(expected, calc.add(a, b));
    }
}
```

JUnit runs `addReturnsExpectedSum` four times, once per row. Each row appears as a separate result in the report.

Values are converted from strings to the parameter types automatically (`int`, `long`, `double`, `boolean`, `String`, enums, and so on). Use `''` to supply an empty string and `null` for a null value:

```java
@ParameterizedTest
@CsvSource({
    "hello, HELLO",
    "'', ''",
    "null, null"
})
void upperCaseHandlesEdgeCases(String input, String expected) {
    if ("null".equals(input)) {
        assertNull(null);
    } else {
        assertEquals(expected, input == null ? null : input.toUpperCase());
    }
}
```

Use `@CsvSource(delimiter = '|')` when values themselves contain commas:

```java
@ParameterizedTest
@CsvSource(delimiter = '|', value = {
    "Smith, John | 2",
    "Doe, Jane | 1"
})
void formatsNameAndCount(String name, int count) {
    assertNotNull(name);
    assertTrue(count > 0);
}
```

For larger datasets, `@CsvFileSource(resources = "/data.csv", numLinesToSkip = 1)` reads rows from a file on the test classpath.

---

## 15. Unit Testing vs Regular Application Testing

Testing covers several levels. Unit tests are one part of the picture.

```
                 Few tests, slow, realistic
                 ^
   End-to-end    |   Full system through UI or API
   Integration   |   Several components together, possibly with a database
   Unit          |   Single method or class, isolated, very fast
                 v
                 Many tests, fast, precise
```

Comparison:

| Aspect | Unit Test | Regular Application Testing (integration/system) |
|---|---|---|
| Scope | One class or method | Multiple components or the whole system |
| Dependencies | Replaced or avoided | Real databases, network, files |
| Speed | Milliseconds | Seconds to minutes |
| Failure diagnosis | Points directly at the broken unit | Harder: the failure could be in any component |
| Reliability | Deterministic | May depend on environment |

A unit test for a service that normally talks to a database should avoid the database. Instead, the test passes simple inputs directly to the logic under test:

```java
// Unit test: tests only the pure logic
@Test
void discountIsTenPercentForOrdersOverOneHundred() {
    PricingRules rules = new PricingRules();
    assertEquals(90.0, rules.priceAfterDiscount(100.0), 0.001);
}
```

```java
// Integration test: uses a real database connection (heavier, runs separately)
@Test
void savedOrderCanBeReadBack() {
    OrderRepository repo = new OrderRepository(realDataSource());
    Order saved = repo.save(new Order("A-1"));
    assertNotNull(repo.findById(saved.getId()));
}
```

Both are valuable. A healthy project has many unit tests and fewer integration tests.

---

## 16. Writing Tests with JUnit 5 Without Maven

Maven is the usual choice, but JUnit can be used directly with the `javac` and `java` commands. The **JUnit Platform Console Standalone** jar bundles everything needed to run tests.

Download `junit-platform-console-standalone-1.10.2.jar` from Maven Central, then place it in the project folder:

```
project/
├── junit-platform-console-standalone-1.10.2.jar
├── Calculator.java
└── CalculatorTest.java
```

Compile both files, with the JUnit jar on the classpath:

```
javac -cp junit-platform-console-standalone-1.10.2.jar Calculator.java CalculatorTest.java
```

Run the tests:

```
java -jar junit-platform-console-standalone-1.10.2.jar -cp . --select-class CalculatorTest
```

Typical output:

```
Test run finished after 45 ms
[         3 tests found           ]
[         3 tests successful      ]
[         0 tests failed          ]
```

Options worth knowing:

```
--select-class CalculatorTest                  run one class
--select-method CalculatorTest#addPositiveNumbers   run one method
--scan-class-path                              discover all tests on the classpath
--details tree                                 print a hierarchical report
```

The console launcher needs no build file. This is useful for quick experiments, learning, or environments without Maven. For real projects, Maven or Gradle handles dependencies and reporting.

---

## 17. Assertions

Assertions check that the actual result matches the expected result. JUnit 5 provides many, all as static methods of `org.junit.jupiter.api.Assertions`.

Commonly used assertions:

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AssertionOverview {

    @Test
    void commonAssertions() {
        assertEquals(4, 2 + 2);                  // values equal
        assertNotEquals(5, 2 + 2);               // values differ
        assertTrue(3 > 1);                       // condition is true
        assertFalse(3 < 1);                      // condition is false
        assertNull(null);                        // reference is null
        assertNotNull("text");                   // reference is not null
        assertSame(Boolean.TRUE, true);          // same object reference
        assertNotSame(new Object(), new Object());
        assertArrayEquals(new int[]{1, 2}, new int[]{1, 2});
        assertIterableEquals(java.util.List.of(1, 2), java.util.List.of(1, 2));
    }

    @Test
    void assertionsWithMessages() {
        int result = 2 + 2;
        assertEquals(5, result, "Addition result was wrong");

        // Lambda form: message is built only if the assertion fails
        assertEquals(5, result, () -> "Expected 5 but computed " + result);
    }

    @Test
    void groupedAssertions() {
        Calculator calc = new Calculator();

        // assertAll runs every assertion and reports all failures together
        assertAll("calculator basics",
            () -> assertEquals(3, calc.add(1, 2)),
            () -> assertEquals(0, calc.add(0, 0)),
            () -> assertTrue(calc.isEven(4))
        );
    }
}
```

Two important rules:

- Put the expected value first and the actual value second: `assertEquals(expected, actual)`. The order does not affect whether the test passes, but it makes failure messages accurate.
- A message is optional, but a good message explains the business meaning, for example `"Discount not applied for VIP customer"`.

---

## 18. Writing Test Cases and Running Them in a Maven Project

This section combines the earlier pieces into a complete workflow.

Step 1: production code, `src/main/java/com/example/calc/Calculator.java` (shown at the top of this file).

Step 2: test code, `src/test/java/com/example/calc/CalculatorTest.java`:

```java
package com.example.calc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    private Calculator calc;

    @BeforeEach
    void setUp() {
        calc = new Calculator();
    }

    @Test
    void addReturnsSum() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    void divideReturnsQuotient() {
        assertEquals(4, calc.divide(20, 5));
    }

    @Test
    void divideByZeroThrowsException() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> calc.divide(10, 0)
        );
        assertEquals("Divisor cannot be zero", ex.getMessage());
    }

    @Test
    void isEvenDetectsParity() {
        assertTrue(calc.isEven(12));
        assertFalse(calc.isEven(13));
    }
}
```

Step 3: run from the project root:

```
mvn clean test
```

Expected result:

```
[INFO] Running com.example.calc.CalculatorTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

If a test fails, Maven reports the failure and exits with an error status, which is what makes it useful in continuous integration pipelines.

Deliberately breaking a test is a good way to see the failure output. Change `add` to return `a - b`, run the tests again, then restore the code.

---

## 19. Write Tests Then Code

**Test-Driven Development (TDD)** is a workflow where tests are written before the code they check. The cycle is:

```
1. RED      Write a test for behaviour that does not exist yet. It fails.
2. GREEN    Write the simplest code that makes the test pass.
3. REFACTOR Clean up the code while keeping tests green.
```

Example: we want a `StringUtils.isPalindrome` method. Start with the test only:

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StringUtilsTest {

    @Test
    void recognizesPalindrome() {
        assertTrue(StringUtils.isPalindrome("racecar"));
    }

    @Test
    void rejectsNonPalindrome() {
        assertFalse(StringUtils.isPalindrome("java"));
    }

    @Test
    void emptyStringIsPalindrome() {
        assertTrue(StringUtils.isPalindrome(""));
    }
}
```

At this point the code does not compile, because `StringUtils` does not exist. Create the minimum to compile, then run the tests and watch them fail. Then implement:

```java
public class StringUtils {

    public static boolean isPalindrome(String s) {
        int left = 0;
        int right = s.length() - 1;
        while (left < right) {
            if (s.charAt(left) != s.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
}
```

Now all three tests pass. The tests act as a specification: they describe what the code must do before anyone writes it.

Benefits:

- Tests document the intended behaviour.
- Code is written only to satisfy real requirements, which avoids speculative features.
- Every behaviour has a test from the start, so coverage stays high.

Trade-offs: TDD takes discipline, and it is not always the best fit for exploratory work or UI code.

---

## 20. More on assertEquals() Method

`assertEquals` has several overloads, and its behaviour depends on the types involved.

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AssertEqualsDetails {

    @Test
    void primitivesAreComparedByValue() {
        assertEquals(10, 5 + 5);
        assertEquals(10L, 10);          // int widened to long
    }

    @Test
    void objectsUseEqualsMethod() {
        assertEquals("java", "ja" + "va");     // equals(), not ==
        assertEquals(List.of(1, 2), List.of(1, 2));
    }

    @Test
    void doublesNeedAToleranceDelta() {
        double result = 0.1 + 0.2;
        // assertEquals(0.3, result);          // may fail: floating point error
        assertEquals(0.3, result, 0.0001);     // delta-based comparison passes
    }

    @Test
    void nullHandling() {
        assertEquals(null, null);              // both null: passes
        // assertEquals("text", null);         // fails: one side is null
    }

    @Test
    void customObjectNeedsEquals() {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);
        assertEquals(a, b);                    // works only if Point overrides equals()
    }

    static class Point {
        final int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }

        @Override
        public int hashCode() {
            return 31 * x + y;
        }
    }
}
```

Pitfalls:

- Floating point numbers should be compared with a delta, because `0.1 + 0.2` is not exactly `0.3`.
- Custom classes need a correct `equals()` (and `hashCode()`), otherwise `assertEquals` compares references and fails.
- `assertEquals(5, x)` where `x` is `Integer` or `long` may pick a different overload. Check the failure output if the types look surprising.

---

## 21. assertTrue()

`assertTrue` passes when the condition is `true`, and fails otherwise. Its counterpart is `assertFalse`.

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AssertTrueExamples {

    private final Calculator calc = new Calculator();

    @Test
    void basicConditions() {
        assertTrue(calc.isEven(8));
        assertFalse(calc.isEven(9));
    }

    @Test
    void comparisonsRead() {
        assertTrue(calc.add(2, 2) > 3, "sum should exceed 3");
    }

    @Test
    void collectionChecks() {
        java.util.List<String> names = java.util.List.of("Alice", "Bob");
        assertTrue(names.contains("Alice"));
        assertFalse(names.isEmpty());
    }

    @Test
    void multipleConditionsWithMessages() {
        String email = "user@example.com";
        assertTrue(email.contains("@"), "email must contain @");
        assertTrue(email.endsWith(".com"), () -> "unexpected domain in " + email);
    }
}
```

Prefer specific assertions over `assertTrue(a == b)`. For example, `assertEquals(expected, actual)` prints both values when it fails, while `assertTrue(actual == expected)` only reports that a condition was false.

---

## 22. Testing for an Exception

`assertThrows` verifies that a piece of code throws a specific exception. `assertDoesNotThrow` verifies the opposite.

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionTests {

    private final Calculator calc = new Calculator();

    @Test
    void divideByZeroThrowsIllegalArgumentException() {
        IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> calc.divide(5, 0)
        );
        assertEquals("Divisor cannot be zero", thrown.getMessage());
    }

    @Test
    void validDivisionDoesNotThrow() {
        assertDoesNotThrow(() -> calc.divide(5, 1));
    }

    @Test
    void nullInputThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            String s = null;
            s.length();
        });
    }

    @Test
    void wrongExceptionTypeFailsTheTest() {
        // Test fails if the code throws a different exception type.
        // Here, a NullPointerException would fail this test because
        // assertThrows expects IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> calc.divide(1, 0));
    }
}
```

Key points:

- `assertThrows` fails if no exception is thrown, or if the wrong type is thrown.
- The returned exception object can be inspected further, for its message or cause.
- Keep the code inside the lambda small. Put only the call that should throw inside it, so the test does not accidentally pass for an unrelated reason.

---

## 23. Making Tests Selective and Readable

As a test suite grows, you need ways to name, group, skip, and select tests.

**@DisplayName** gives a human-readable name in reports, which can include spaces and symbols:

```java
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadableTests {

    private final Calculator calc = new Calculator();

    @Test
    @DisplayName("Adding a negative number to a positive one gives a smaller result")
    void addNegativeToPositive() {
        assertEquals(2, calc.add(5, -3));
    }

    @Test
    @DisplayName("Dividing by zero is rejected with a clear error")
    void divideByZeroRejected() {
        assertThrows(IllegalArgumentException.class, () -> calc.divide(1, 0));
    }
}
```

**@Disabled** skips a test. Always add a reason, so the skip is not forgotten:

```java
@Test
@Disabled("Waiting for bug fix JIRA-1234")
void knownBrokenFeature() {
    assertTrue(false);
}
```

**@Tag** labels tests so they can be included or excluded in a run:

```java
import org.junit.jupiter.api.Tag;

class TaggedTests {

    @Test
    @Tag("fast")
    void quickCheck() {
        assertTrue(true);
    }

    @Test
    @Tag("slow")
    void expensiveCheck() throws InterruptedException {
        Thread.sleep(2000);
        assertTrue(true);
    }
}
```

To run only tagged tests with Maven, configure Surefire in `pom.xml`:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.2.5</version>
    <configuration>
        <groups>fast</groups>
    </configuration>
</plugin>
```

Run it with the `groups` setting from the command line:

```
mvn test -Dgroups=fast
```

Good naming matters too. A test name should state the behaviour being checked, for example `withdrawalExceedingBalanceIsRejected`, rather than `test1`.

---

## 24. @BeforeAll and @AfterAll

`@BeforeAll` runs once before all tests in the class. `@AfterAll` runs once after all tests in the class. Use them for expensive setup that can be shared, such as starting a server or opening a connection pool.

With the default lifecycle, these methods must be `static`:

```java
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseTests {

    private static String connectionUrl;

    @BeforeAll
    static void startDatabase() {
        System.out.println("BeforeAll: starting test database");
        connectionUrl = "jdbc:h2:mem:testdb";
    }

    @AfterAll
    static void stopDatabase() {
        System.out.println("AfterAll: stopping test database");
        connectionUrl = null;
    }

    @Test
    void connectionUrlIsSet() {
        assertNotNull(connectionUrl);
    }

    @Test
    void urlUsesJdbcScheme() {
        assertTrue(connectionUrl.startsWith("jdbc:"));
    }
}
```

Output order:

```
BeforeAll: starting test database
(test 1 runs)
(test 2 runs)
AfterAll: stopping test database
```

Compare the lifecycle methods:

| Annotation | Runs | Static required? (default lifecycle) |
|---|---|---|
| `@BeforeAll` | Once, before all tests | Yes |
| `@BeforeEach` | Before each test | No |
| `@AfterEach` | After each test | No |
| `@AfterAll` | Once, after all tests | Yes |

With `@TestInstance(PER_CLASS)` (section 11), the `@BeforeAll` and `@AfterAll` methods may be non-static, which lets them use instance fields.

---

## 25. Conditional Test Execution

Conditional annotations decide at runtime whether a test or class runs. They are more declarative than assumptions (section 12): the test is reported as disabled rather than aborted.

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.*;
import static org.junit.jupiter.api.Assertions.*;

class ConditionalExamples {

    @Test
    @EnabledOnOs(OS.LINUX)
    void runsOnlyOnLinux() {
        assertEquals("/", java.io.File.separator);
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void skippedOnWindows() {
        assertTrue(System.lineSeparator().equals("\n"));
    }

    @Test
    @EnabledOnJre(JRE.JAVA_17)
    void runsOnlyOnJava17() {
        assertTrue(Runtime.version().feature() == 17);
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "CI", matches = "true")
    void runsOnlyInContinuousIntegration() {
        assertEquals("true", System.getenv("CI"));
    }

    @Test
    @EnabledIfSystemProperty(named = "run.slow.tests", matches = "yes")
    void runsOnlyWhenSystemPropertySet() {
        assertTrue(true);
    }

    @Test
    @EnabledIf("isDatabaseAvailable")
    void runsOnlyIfDatabaseIsAvailable() {
        assertTrue(true);
    }

    // Condition method: must be static (or the class must use PER_CLASS lifecycle)
    static boolean isDatabaseAvailable() {
        return System.getenv("DB_URL") != null;
    }
}
```

Annotations can also be applied to a whole class:

```java
@EnabledOnOs(OS.MAC)
class MacOnlyTests {
    // all tests here run only on macOS
}
```

Use these annotations for environment differences (operating system, JDK version, CI versus local). Do not use them to hide failing tests.

---

## 26. Nested Test Classes

A `@Nested` inner class groups related tests under a shared context, with its own setup. This makes tests read like a specification of behaviour in different states.

```java
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShoppingCartNestedTest {

    private ShoppingCart cart;

    @BeforeEach
    void createCart() {
        cart = new ShoppingCart();
    }

    @Test
    void newCartIsEmpty() {
        assertEquals(0, cart.size());
    }

    @Nested
    @DisplayName("when items have been added")
    class WhenItemsAdded {

        @BeforeEach
        void addItems() {
            cart.add("Book");
            cart.add("Pen");
        }

        @Test
        void sizeReflectsAddedItems() {
            assertEquals(2, cart.size());
        }

        @Test
        void removingOneItemLeavesOne() {
            cart.remove("Book");
            assertEquals(1, cart.size());
        }

        @Nested
        @DisplayName("and the cart is cleared")
        class AndCleared {

            @BeforeEach
            void clearCart() {
                cart.clear();
            }

            @Test
            void cartIsEmptyAgain() {
                assertEquals(0, cart.size());
            }
        }
    }
}
```

Rules:

- The nested class must be non-static (an inner class), so it can access the outer class's fields and methods.
- The outer `@BeforeEach` runs first, then the inner `@BeforeEach` methods, from outermost to innermost.
- Nested classes can be nested further, as in `AndCleared` above.

The report groups the results hierarchically:

```
ShoppingCartNestedTest
  newCartIsEmpty
  when items have been added
    sizeReflectsAddedItems
    removingOneItemLeavesOne
    and the cart is cleared
      cartIsEmptyAgain
```

Use `--details tree` with the console launcher (section 16) to see this structure from the command line.

---

## 27. @ParameterizedTest and @ValueSource

`@ValueSource` provides a single list of literal values, one per invocation. It is simpler than `@CsvSource` when each test takes only one argument.

```java
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ValueSourceExamples {

    @ParameterizedTest
    @ValueSource(ints = {2, 4, 6, 8, 10})
    void allListedNumbersAreEven(int number) {
        assertEquals(0, number % 2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"racecar", "level", "madam"})
    void palindromesAreRecognized(String word) {
        assertTrue(StringUtils.isPalindrome(word));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void blankStringsAreDetected(String input) {
        assertTrue(input.isBlank());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.5, -2.25})
    void doublesAreNotNaN(double value) {
        assertFalse(Double.isNaN(value));
    }
}
```

Other sources in the same family:

```java
@ParameterizedTest
@NullSource                       // passes a single null
void nullIsHandled(String input) {
    assertNull(input);
}

@ParameterizedTest
@NullAndEmptySource               // passes null, then ""
void nullOrEmptyIsBlank(String input) {
    assertTrue(input == null || input.isEmpty());
}

@ParameterizedTest
@EnumSource(java.time.DayOfWeek.class)   // every enum constant
void everyDayHasLengthGreaterThanZero(java.time.DayOfWeek day) {
    assertFalse(day.name().isEmpty());
}
```

`@MethodSource` is the next step up when the arguments need computing:

```java
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ParameterizedTest
@MethodSource("evenCases")
void isEvenMatchesExpected(int n, boolean expected) {
    assertEquals(expected, new Calculator().isEven(n));
}

static Stream<Arguments> evenCases() {
    return Stream.of(
        Arguments.of(0, true),
        Arguments.of(1, false),
        Arguments.of(42, true)
    );
}
```

Choose the lightest source that fits: `@ValueSource` for single values, `@CsvSource` for several columns, `@MethodSource` for computed or complex arguments.

### Note for C++ Background

Google Test provides `TEST_P` with `INSTANTIATE_TEST_SUITE_P` for parameterized tests, and Catch2 has `SECTION` and generator features. The conceptual model is the same as JUnit's parameterized tests, but JUnit's annotation-driven style and its built-in data sources (`@CsvSource`, `@MethodSource`) are more declarative. Assertions in C++ frameworks typically use macros (`EXPECT_EQ`, `REQUIRE`) that capture file and line automatically, whereas JUnit assertions are ordinary static method calls that rely on the stack trace for location.
