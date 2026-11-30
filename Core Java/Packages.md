
 # Packages (Java)

## Table of Contents

1. [What Is a Package](#1-what-is-a-package)
2. [Naming Conventions](#2-naming-conventions)
3. [Access Modifiers](#3-access-modifiers)

---

## 1. What Is a Package

A package is a namespace that groups related classes and interfaces together, and maps directly onto a directory structure on disk. A class declares which package it belongs to with a `package` statement as the very first line of the file (before even `import` statements).

```java
package com.company.project.model;

public class User {
    // ...
}
```

The directory layout must mirror the package name exactly: `User.java` above must physically live at `com/company/project/model/User.java` relative to the project's source root — this is not a convention Java merely encourages, the compiler and classpath resolution actually depend on it.

**Using a class from another package** requires an `import` statement (or the fully qualified name written out every time):

```java
import com.company.project.model.User;

public class Main {
    public static void main(String[] args) {
        User u = new User();
    }
}
```

```java
// Without import — fully qualified name used inline instead
com.company.project.model.User u = new com.company.project.model.User();
```

**Why packages matter:**
- **Avoiding name collisions** — two different libraries can each define a class named `Logger` without conflict, as long as they sit in different packages (`org.libraryA.Logger` vs `org.libraryB.Logger`).
- **Logical organization** — grouping related classes (all the data model classes together, all the service classes together) makes a large codebase navigable.
- **Access control** — packages are the boundary the `default` (package-private) access modifier operates at, covered in section 3.

**The default package:** a class with no `package` statement at all belongs to the unnamed "default package." This is fine for a single-file toy program, but is avoided in any real project — classes in the default package cannot be imported by name from any other named package, which makes the default package a dead end for anything beyond a quick script.

### Note for C++ Background

Java packages map most closely to C++ **namespaces**, with one significant difference: a C++ namespace is purely a logical/naming construct with no required relationship to the filesystem — `namespace foo { class Bar {}; }` can live in any file, anywhere, regardless of directory structure. Java's package-to-directory mapping is mandatory, not just conventional. C++ also has no equivalent of Java's package-private access level (section 3) tied to this namespacing — C++ access control (`public`/`protected`/`private`) operates purely at the class level, with no namespace-scoped access tier in between.

---

## 2. Naming Conventions

Java's naming conventions are not enforced by the compiler (with one exception, noted below) — code that ignores them still compiles and runs — but they are followed near-universally, to the point that violating them makes code look immediately unfamiliar to any other Java developer.

| Element | Convention | Example |
|---|---|---|
| Package | all lowercase, reverse-domain style | `com.company.project.model` |
| Class / Interface | `PascalCase` (UpperCamelCase) | `UserAccount`, `Runnable` |
| Method | `camelCase`, usually a verb | `calculateTotal()`, `getName()` |
| Variable | `camelCase`, usually a noun | `totalAmount`, `userList` |
| Constant (`static final`) | `ALL_CAPS_WITH_UNDERSCORES` | `MAX_RETRY_COUNT` |
| Type parameter (generics) | single uppercase letter, conventionally `T`, `E`, `K`, `V` | `List<T>`, `Map<K, V>` |

```java
package com.example.inventory;              // lowercase package

public class WarehouseItem {                // PascalCase class

    public static final int MAX_QUANTITY = 1000;   // ALL_CAPS constant

    private String itemName;                 // camelCase field

    public void updateQuantity(int newQty) {  // camelCase, verb-based method
        // ...
    }
}
```

**The one convention the compiler does enforce:** a **public** top-level class must be declared in a file whose name exactly matches the class name (`WarehouseItem` must live in `WarehouseItem.java`) — this specific rule is a hard compile error if violated, unlike every other naming convention in the table above, which is purely stylistic.

**Reverse-domain package naming** (`com.company.project`, not `project.company.com`) exists specifically to avoid collisions between organizations — since internet domain names are globally unique, reversing a domain a company actually owns (`company.com` → `com.company`) gives every organization a naming prefix nobody else can legitimately also claim.

### Note for C++ Background

C++ has no single dominant convention the way Java does — codebases vary widely (some use `snake_case` for everything, others mirror Java-style `camelCase`/`PascalCase`, others follow project-specific style guides like Google's C++ Style Guide). Java's conventions are unusually uniform across the entire ecosystem by comparison, largely because Sun/Oracle documented them centrally early on and the tooling (IDEs, `javadoc`) reinforces them by default.

---

## 3. Access Modifiers

Encapsulation (see the OOP notes) already introduced `private`, `protected`, and `public`. This section covers the fourth, unnamed level — **package-private** (also called "default" access) — and how all four interact specifically with package boundaries.

```java
package com.example.model;

public class Account {
    public int publicField;          // visible everywhere
    protected int protectedField;    // visible in this package, AND to subclasses elsewhere
    int packagePrivateField;         // no modifier at all -- visible only within com.example.model
    private int privateField;        // visible only within this exact class
}
```

| Modifier | Same class | Same package | Subclass, different package | Everywhere |
|---|---|---|---|---|
| `private` | Yes | No | No | No |
| *(no modifier)* — package-private | Yes | Yes | No | No |
| `protected` | Yes | Yes | Yes | No |
| `public` | Yes | Yes | Yes | Yes |

**Package-private is the actual default** — leaving off an access modifier entirely does not mean "public," it means "visible only to other classes in the same package." This is easy to assume incorrectly coming from languages where an unmarked member defaults to fully public.

```java
package com.example.model;
class InternalHelper {           // package-private class — no modifier
    void doWork() { }             // package-private method
}
```

```java
package com.example.other;
import com.example.model.InternalHelper;   // compile error — InternalHelper isn't public,
                                             // so it cannot be imported/used from another package at all
```

**Why package-private is useful:** it lets a group of closely related classes share internal implementation details with each other freely, while still hiding those details from every other package — a middle ground between "only this one class can see it" (`private`) and "every class everywhere can see it" (`public`).

### Note for C++ Background

This is the one access level with no direct C++ equivalent at all, since C++ has no namespace-scoped access tier (as noted in section 1) — C++ access control is purely `public`/`protected`/`private` at the class level, full stop. The closest a C++ codebase gets to Java's package-private is a naming or documentation convention (e.g., an "internal" or "detail" namespace whose contents are documented as not meant for outside use) rather than anything the compiler actually enforces the way Java's package-private visibility is enforced.
