# JDBC (Java Database Connectivity)

## Table of Contents

1. [Introduction to JDBC](#1-introduction-to-jdbc)
2. [Need for a Database-Specific JAR in a JDBC App](#2-need-for-a-database-specific-jar-in-a-jdbc-app)
3. [Setting Up JDBC Development Environment](#3-setting-up-jdbc-development-environment)
4. [Steps Involved in JDBC App Development (Practical)](#4-steps-involved-in-jdbc-app-development-practical)
5. [Inserting Data into the Database](#5-inserting-data-into-the-database)
6. [Retrieving Records from the Database](#6-retrieving-records-from-the-database)
7. [CRUD Operations with a Single execute() Method](#7-crud-operations-with-a-single-execute-method)
8. [Inserting Data with PreparedStatement](#8-inserting-data-with-preparedstatement)
9. [Updating Data with PreparedStatement - Part 1](#9-updating-data-with-preparedstatement---part-1)
10. [Retrieving Data with PreparedStatement](#10-retrieving-data-with-preparedstatement)
11. [Need for JDBC](#11-need-for-jdbc)
12. [Steps Involved in Developing a JDBC App (Theory)](#12-steps-involved-in-developing-a-jdbc-app-theory)
13. [Setting Up Database](#13-setting-up-database)
14. [Usage of Class.forName() in JDBC](#14-usage-of-classforname-in-jdbc)
15. [Updating Records in the Database](#15-updating-records-in-the-database)
16. [Deleting Records from the Database](#16-deleting-records-from-the-database)
17. [Handling Exceptions and Writing Better Code](#17-handling-exceptions-and-writing-better-code)
18. [Statement vs PreparedStatement](#18-statement-vs-preparedstatement)
19. [Deleting Data with PreparedStatement](#19-deleting-data-with-preparedstatement)
20. [Batch Update](#20-batch-update)

---

## Sample Database and Application Code Used Throughout

Most examples in this file use one small table in a MySQL database. The database setup is shown in full in section 13, and the Java helper classes below are used from section 8 onward. You can read the file in order, but the setup is written here first so every example can be run.

Database objects (run as the MySQL root user, or any user with rights to create databases):

```sql
CREATE DATABASE IF NOT EXISTS company_db;

CREATE TABLE IF NOT EXISTS employees (
    emp_id     INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    department VARCHAR(50),
    salary     DECIMAL(10,2) NOT NULL
);

INSERT INTO employees (name, department, salary) VALUES
('Alice Sharma', 'Engineering', 95000.00),
('Rahul Verma',  'Sales',       72000.00),
('Priya Nair',   'Engineering', 68000.00),
('Karan Mehta',  'HR',          55000.00);
```

The table then contains:

```
emp_id | name          | department  | salary
-------+---------------+-------------+----------
   1   | Alice Sharma  | Engineering | 95000.00
   2   | Rahul Verma   | Sales       | 72000.00
   3   | Priya Nair    | Engineering | 68000.00
   4   | Karan Mehta   | HR          | 55000.00
```

Java helper that holds the connection settings. The password is read from an environment variable so it is not written into source code:

```java
package com.example.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConfig {

    public static final String URL  = "jdbc:mysql://localhost:3306/company_db";
    public static final String USER = "app_user";

    // Set DB_PASSWORD in your environment before running (see section 13)
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    private DBConfig() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
```

Java model class that represents one row of the employees table:

```java
package com.example.jdbc;

import java.math.BigDecimal;

public class Employee {

    private final int id;
    private final String name;
    private final String department;
    private final BigDecimal salary;

    public Employee(int id, String name, String department, BigDecimal salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public BigDecimal getSalary() { return salary; }

    @Override
    public String toString() {
        return id + " | " + name + " | " + department + " | " + salary;
    }
}
```

---

## 1. Introduction to JDBC

**JDBC (Java Database Connectivity)** is the standard Java API for connecting to relational databases and running SQL from Java code. It is part of the JDK, in the packages `java.sql` and `javax.sql`.

JDBC defines a set of interfaces. Each database vendor supplies a **driver**, which is a class library that implements those interfaces for its own database. Java code is written against the interfaces, so the same code can work with MySQL, PostgreSQL, Oracle, or SQL Server by changing the driver and connection URL.

Main JDBC interfaces:

| Interface | Purpose |
|---|---|
| `DriverManager` | Chooses a registered driver and creates connections |
| `Connection` | A live session with the database |
| `Statement` | Runs a plain SQL string |
| `PreparedStatement` | Runs SQL with `?` placeholders for parameters |
| `CallableStatement` | Calls stored procedures |
| `ResultSet` | Rows returned by a query, read one at a time |
| `SQLException` | The checked exception thrown for database errors |

Architecture:

```
+------------------+
|  Java application|
+------------------+
         |  calls interfaces in java.sql
         v
+------------------+
|    JDBC API      |   (part of the JDK)
+------------------+
         |  DriverManager picks a driver
         v
+------------------+
|  MySQL driver    |   (mysql-connector-j JAR, supplied by MySQL)
+------------------+
         |  network protocol
         v
+------------------+
|  MySQL server    |
+------------------+
```

A first look at JDBC code, showing that the application only talks to interfaces:

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class FirstJdbcProgram {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/company_db";

        try (Connection con = DriverManager.getConnection(url, "app_user", System.getenv("DB_PASSWORD"))) {
            System.out.println("Connected: " + !con.isClosed());
            System.out.println("Database: " + con.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            System.err.println("Could not connect: " + e.getMessage());
        }
    }
}
```

Expected output:

```
Connected: true
Database: MySQL
```

A JDBC URL has the form `jdbc:<subprotocol>:<details>`. For MySQL it is `jdbc:mysql://host:port/database`. The `jdbc:mysql:` part tells `DriverManager` which driver to use.

---

## 2. Need for a Database-Specific JAR in a JDBC App

The JDK contains only the JDBC **interfaces**. It does not contain any code that talks to MySQL, Oracle, or any other specific database. That code lives in a **driver JAR** supplied by the database vendor. Without the JAR, Java has no implementation to call.

Attempting to connect without the MySQL connector on the classpath:

```java
String url = "jdbc:mysql://localhost:3306/company_db";
Connection con = DriverManager.getConnection(url, "app_user", "secret");
// SQLException: No suitable driver found for jdbc:mysql://localhost:3306/company_db
```

The fix is to add the driver to the project. Each database has its own JAR, which is why the dependency is described as database-specific:

| Database | Driver artifact | Driver class |
|---|---|---|
| MySQL | mysql-connector-j | com.mysql.cj.jdbc.Driver |
| PostgreSQL | postgresql | org.postgresql.Driver |
| Oracle | ojdbc11 (Oracle JDBC driver) | oracle.jdbc.OracleDriver |
| SQL Server | mssql-jdbc | com.microsoft.sqlserver.jdbc.SQLServerDriver |

Why this design matters:

- Application code depends only on `java.sql`, so it does not change when the database changes.
- Only the JAR and the URL change when you migrate to another database.
- Vendors can add optimizations and features in their own driver without changing the standard.

One caveat: switching databases is rarely free. SQL dialects differ (for example, `LIMIT` in MySQL versus `FETCH FIRST` in Oracle), so queries may still need adjustments.

---

## 3. Setting Up JDBC Development Environment

Requirements:

1. A **JDK** (Java 17 or later is recommended). Check with `java -version` and `javac -version`.
2. A **MySQL server** running locally (see section 13 for the database).
3. The **MySQL Connector/J** driver, added with Maven or manually.
4. An IDE such as IntelliJ IDEA or Eclipse, or a plain text editor with the command line.

Option A: Maven project. Add the driver to `pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>jdbc-demo</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.4.0</version>
        </dependency>
    </dependencies>
</project>
```

Maven then downloads the driver and places it on the classpath automatically. Run the project with `mvn compile exec:java` or from the IDE.

Option B: manual setup without Maven. Download `mysql-connector-j-8.4.0.jar` from the MySQL website and place it in the project folder. Compile and run with the JAR on the classpath:

```
javac -cp ".;mysql-connector-j-8.4.0.jar" FirstJdbcProgram.java
java  -cp ".;mysql-connector-j-8.4.0.jar" FirstJdbcProgram
```

On Linux and macOS the separator is a colon, not a semicolon:

```
javac -cp ".:mysql-connector-j-8.4.0.jar" FirstJdbcProgram.java
java  -cp ".:mysql-connector-j-8.4.0.jar" FirstJdbcProgram
```

Forgetting the separator or the JAR is the most common cause of "No suitable driver found". Check the classpath first if that error appears.

IDE setup, in IntelliJ IDEA: right-click the JAR, choose "Add as Library", then confirm it is listed under the module's dependencies. In Eclipse: right-click the project, choose Build Path, then Add External JARs.

---

## 4. Steps Involved in JDBC App Development (Practical)

A complete JDBC program follows the same sequence every time. Here is a practical example that reads and prints all employees:

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EmployeeReport {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/company_db";
        String user = "app_user";
        String password = System.getenv("DB_PASSWORD");

        String sql = "SELECT emp_id, name, department, salary FROM employees ORDER BY emp_id";

        // Steps 1 and 2: connect (the driver is loaded automatically from the JAR)
        try (Connection con = DriverManager.getConnection(url, user, password);
             // Step 3: create a statement
             Statement stmt = con.createStatement();
             // Step 4: execute the query and get the results
             ResultSet rs = stmt.executeQuery(sql)) {

            // Step 5: process the rows
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s%n",
                        rs.getInt("emp_id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getBigDecimal("salary"));
            }
        } catch (SQLException e) {
            // Handle errors
            System.err.println("Database error: " + e.getMessage());
        }
        // Step 6: resources are closed automatically by try-with-resources
    }
}
```

Expected output:

```
1 | Alice Sharma | Engineering | 95000.00
2 | Rahul Verma | Sales | 72000.00
3 | Priya Nair | Engineering | 68000.00
4 | Karan Mehta | HR | 55000.00
```

Notice that `ResultSet`, `Statement`, and `Connection` are closed in reverse order of creation, and this happens even if an exception is thrown. Closing resources is covered in more depth in section 17.

---

## 5. Inserting Data into the Database

Data-changing statements (INSERT, UPDATE, DELETE) are run with `executeUpdate()`. It returns an `int`: the number of rows affected.

```java
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InsertWithStatement {

    public static void main(String[] args) {
        String sql = "INSERT INTO employees (name, department, salary) "
                   + "VALUES ('Neha Joshi', 'Sales', 74000.00)";

        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement()) {

            int rows = stmt.executeUpdate(sql);
            System.out.println("Rows inserted: " + rows);   // 1

        } catch (SQLException e) {
            System.err.println("Insert failed: " + e.getMessage());
        }
    }
}
```

Getting the auto-generated primary key back. Ask the statement to return generated keys when you execute it:

```java
String sql = "INSERT INTO employees (name, department, salary) "
           + "VALUES ('Ravi Kumar', 'Support', 65000.00)";

try (Connection con = DBConfig.getConnection();
     Statement stmt = con.createStatement()) {

    stmt.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);

    try (ResultSet keys = stmt.getGeneratedKeys()) {
        if (keys.next()) {
            System.out.println("New employee id: " + keys.getInt(1));
        }
    }
}
```

Warning: this example builds SQL by joining strings. Any value containing a quote can break the statement or allow SQL injection. Section 18 explains the safe approach using PreparedStatement, and section 8 shows it in practice.

---

## 6. Retrieving Records from the Database

Queries that return rows use `executeQuery()`, which returns a `ResultSet`. A `ResultSet` has a cursor that starts before the first row. Call `next()` to move to each row. It returns `false` when no rows remain.

```java
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class RetrieveAllEmployees {

    public static void main(String[] args) {
        String sql = "SELECT emp_id, name, department, salary FROM employees";

        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("emp_id");
                String name = rs.getString("name");
                String dept = rs.getString("department");
                double salary = rs.getDouble("salary");

                System.out.println(id + ": " + name + " (" + dept + ") earns " + salary);
            }
        } catch (SQLException e) {
            System.err.println("Query failed: " + e.getMessage());
        }
    }
}
```

Column values can be read by name (`"name"`) or by position (`1` for the first selected column). Names are clearer and survive changes to the column order in the SELECT, so prefer them.

Common getter methods:

| Method | Java type | Typical SQL type |
|---|---|---|
| `getInt("col")` | int | INT |
| `getLong("col")` | long | BIGINT |
| `getDouble("col")` | double | FLOAT, DOUBLE |
| `getBigDecimal("col")` | BigDecimal | DECIMAL |
| `getString("col")` | String | VARCHAR, CHAR, TEXT |
| `getDate("col")` | java.sql.Date | DATE |
| `getTimestamp("col")` | java.sql.Timestamp | DATETIME, TIMESTAMP |
| `getBoolean("col")` | boolean | BOOLEAN, TINYINT(1) |

Handling NULL values. A primitive getter such as `getInt` returns 0 for a NULL column, which is indistinguishable from a real 0. Use `wasNull()` immediately after the getter to check, or use a wrapper type with `getObject`:

```java
int deptId = rs.getInt("dept_id");
if (rs.wasNull()) {
    System.out.println("No department assigned");
}

Integer deptObj = (Integer) rs.getObject("dept_id");   // null when the column is NULL
```

Retrieving into a list of objects, which is the usual pattern in real applications:

```java
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public static List<Employee> findAll() throws SQLException {
    List<Employee> employees = new ArrayList<>();
    String sql = "SELECT emp_id, name, department, salary FROM employees ORDER BY emp_id";

    try (Connection con = DBConfig.getConnection();
         Statement stmt = con.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {

        while (rs.next()) {
            employees.add(new Employee(
                rs.getInt("emp_id"),
                rs.getString("name"),
                rs.getString("department"),
                rs.getBigDecimal("salary")));
        }
    }
    return employees;
}
```

---

## 7. CRUD Operations with a Single execute() Method

CRUD stands for Create, Read, Update, Delete. Usually each operation uses a different method (`executeUpdate` for writes, `executeQuery` for reads). The more general method `Statement.execute(String sql)` accepts any SQL and tells you what kind of result it produced:

- It returns `true` if the statement produced a `ResultSet` (typically a SELECT).
- It returns `false` if the statement produced an update count (INSERT, UPDATE, DELETE).

After `execute()`, call `getResultSet()` or `getUpdateCount()` to read the result.

A single helper method that handles every CRUD statement:

```java
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class CrudWithExecute {

    public static void runSql(Connection con, String sql) throws SQLException {
        try (Statement stmt = con.createStatement()) {

            boolean hasResultSet = stmt.execute(sql);

            if (hasResultSet) {
                // SELECT: print the rows
                try (ResultSet rs = stmt.getResultSet()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int columns = meta.getColumnCount();

                    while (rs.next()) {
                        StringBuilder line = new StringBuilder();
                        for (int i = 1; i <= columns; i++) {
                            line.append(rs.getString(i)).append("  ");
                        }
                        System.out.println(line.toString().trim());
                    }
                }
            } else {
                // INSERT, UPDATE, DELETE: report how many rows changed
                System.out.println("Rows affected: " + stmt.getUpdateCount());
            }
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = DBConfig.getConnection()) {

            runSql(con, "INSERT INTO employees (name, department, salary) VALUES ('Test User', 'QA', 50000.00)");
            runSql(con, "UPDATE employees SET salary = 52000.00 WHERE name = 'Test User'");
            runSql(con, "SELECT emp_id, name, salary FROM employees WHERE name = 'Test User'");
            runSql(con, "DELETE FROM employees WHERE name = 'Test User'");
        }
    }
}
```

Expected output:

```
Rows affected: 1
Rows affected: 1
5  Test User  52000.00
Rows affected: 1
```

The row id in the SELECT output depends on how many rows already exist, so it may differ on your machine.

Multiple statements in one string. MySQL can run several statements in one call, but only when the URL allows it, for example `...company_db?allowMultiQueries=true`. Use this carefully, because it makes SQL injection easier and most applications should keep one statement per call.

Choosing between the methods:

| Method | Use it for | Returns |
|---|---|---|
| `executeQuery(sql)` | SELECT only | ResultSet |
| `executeUpdate(sql)` | INSERT, UPDATE, DELETE, DDL | int (rows affected) |
| `execute(sql)` | Any SQL when the type is not known in advance | boolean, then ResultSet or count |

---

## 8. Inserting Data with PreparedStatement

A **PreparedStatement** sends SQL with `?` placeholders. Values are supplied separately with `setXxx` methods, so they are never treated as SQL code. This prevents SQL injection and lets the database reuse the parsed statement.

```java
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InsertWithPreparedStatement {

    public static void main(String[] args) throws SQLException {
        String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";

        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "Meera Pillai");          // first ?
            ps.setString(2, "Finance");               // second ?
            ps.setBigDecimal(3, new BigDecimal("81000.00"));   // third ?

            int rows = ps.executeUpdate();
            System.out.println("Rows inserted: " + rows);   // 1
        }
    }
}
```

Important rules:

- Placeholders are numbered from 1, not 0.
- Each placeholder must be set before `executeUpdate()` or `executeQuery()` is called. Otherwise you get an `SQLException` about parameters not being set.
- Use the setter that matches the Java type: `setString`, `setInt`, `setBigDecimal`, `setDate`, and so on.

Reusable DAO-style method that returns the generated id:

```java
public static int insertEmployee(String name, String department, BigDecimal salary) throws SQLException {
    String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, name);
        ps.setString(2, department);
        ps.setBigDecimal(3, salary);
        ps.executeUpdate();

        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
    }
    throw new SQLException("Insert succeeded but no generated key was returned");
}
```

Usage:

```java
int newId = insertEmployee("Ananya Rao", "Sales", new BigDecimal("77000.00"));
System.out.println("Created employee with id " + newId);
```

Inserting several rows with one prepared statement, reusing the same object:

```java
String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";

try (Connection con = DBConfig.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)) {

    String[][] people = {
        {"Dev Kapoor", "HR", "58000.00"},
        {"Isha Gupta", "Marketing", "63000.00"}
    };

    for (String[] p : people) {
        ps.setString(1, p[0]);
        ps.setString(2, p[1]);
        ps.setBigDecimal(3, new BigDecimal(p[2]));
        ps.executeUpdate();     // the statement is parsed once and reused
    }
}
```

Section 20 shows a faster way to do this with batches.

---

## 9. Updating Data with PreparedStatement - Part 1

This section covers the basic update pattern with PreparedStatement. Parameters are set in the same order as the `?` placeholders in the SQL, which is the most common source of mistakes.

```java
public static boolean updateSalary(int empId, BigDecimal newSalary) throws SQLException {
    String sql = "UPDATE employees SET salary = ? WHERE emp_id = ?";

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setBigDecimal(1, newSalary);   // first ? is the salary
        ps.setInt(2, empId);              // second ? is the id

        int rows = ps.executeUpdate();
        return rows == 1;                 // true if exactly one row was updated
    }
}
```

Usage:

```java
boolean updated = updateSalary(1, new BigDecimal("98000.00"));
System.out.println(updated ? "Salary updated" : "No employee with that id");
```

Updating several columns. The parameter order follows the SET clause first and the WHERE clause second:

```java
public static boolean updateEmployee(int empId, String department, BigDecimal salary) throws SQLException {
    String sql = "UPDATE employees SET department = ?, salary = ? WHERE emp_id = ?";

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, department);      // SET department = ?
        ps.setBigDecimal(2, salary);      // SET salary = ?
        ps.setInt(3, empId);              // WHERE emp_id = ?

        return ps.executeUpdate() == 1;
    }
}
```

Checking the row count matters. An UPDATE that matches nothing is not an exception. The method returns 0, so the caller must decide what that means:

```java
if (!updateSalary(999, new BigDecimal("1.00"))) {
    System.out.println("Nothing was updated: id 999 does not exist");
}
```

---

## 10. Retrieving Data with PreparedStatement

PreparedStatement is also the right choice for SELECT statements that depend on user input, because filter values are passed as parameters rather than concatenated into the SQL.

```java
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public static List<Employee> findByDepartmentAndMinSalary(String department, BigDecimal minSalary)
        throws SQLException {

    String sql = "SELECT emp_id, name, department, salary FROM employees "
               + "WHERE department = ? AND salary >= ? ORDER BY salary DESC";

    List<Employee> result = new ArrayList<>();

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, department);
        ps.setBigDecimal(2, minSalary);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Employee(
                    rs.getInt("emp_id"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getBigDecimal("salary")));
            }
        }
    }
    return result;
}
```

Usage:

```java
List<Employee> engineers = findByDepartmentAndMinSalary("Engineering", new BigDecimal("70000"));
for (Employee e : engineers) {
    System.out.println(e);
}
```

Expected output:

```
1 | Alice Sharma | Engineering | 95000.00
```

Priya (68000) is excluded because the salary condition is 70000 or more.

Optional filters. When a filter may or may not be present, build the SQL and the parameter list together so they always match:

```java
public static List<String> searchNames(String department, String namePart) throws SQLException {
    StringBuilder sql = new StringBuilder("SELECT name FROM employees WHERE 1 = 1");
    List<Object> params = new ArrayList<>();

    if (department != null) {
        sql.append(" AND department = ?");
        params.add(department);
    }
    if (namePart != null) {
        sql.append(" AND name LIKE ?");
        params.add("%" + namePart + "%");
    }

    List<String> names = new ArrayList<>();
    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql.toString())) {

        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
    }
    return names;
}
```

The `%` characters in the LIKE pattern are added in Java and passed as a value, so the user's text is still treated as data.

---

## 11. Need for JDBC

Before JDBC, each database had its own client library with its own API, data types, and error model. An application tied to one database had to be rewritten to change databases. JDBC solves this with a single standard API.

Compare how code looks with and without a standard API:

```java
// Without a standard API: each vendor has different calls (illustrative pseudo-code)
VendorAConnection a = VendorA.open("host", "user", "pass");
VendorAResult r1 = a.runQueryNative("SELECT ...");

VendorBSession b = VendorB.connect("host", "user", "pass");
VendorBCursor c1 = b.fetch("SELECT ...");

// With JDBC: one API for every database; only the URL and driver differ
Connection con = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/company_db", "app_user", pw);
Connection con2 = DriverManager.getConnection(
        "jdbc:postgresql://localhost:5432/company_db", "app_user", pw);

// The rest of the code is identical
try (PreparedStatement ps = con.prepareStatement("SELECT name FROM employees")) {
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) { System.out.println(rs.getString("name")); }
    }
}
```

What JDBC gives an application:

- A single set of classes for connecting, querying, and handling results.
- Standard exception handling through `SQLException`, with vendor codes and SQL states available for detail.
- Portability between databases, limited by SQL dialect differences.
- Connection handling that works with a connection pool library such as HikariCP, which avoids reconnecting on every request.

JDBC is low level. Frameworks such as Spring JDBC, MyBatis, JPA, and Hibernate are built on top of it, and they remove much of the repetitive code shown in this file. Understanding JDBC is still valuable, because those frameworks surface its exceptions and behaviour.

---

## 12. Steps Involved in Developing a JDBC App (Theory)

Every JDBC application performs the same core steps. Understanding the reason for each one makes the code easier to write correctly.

```
1. Load the driver        - make the vendor driver available (automatic in modern JDBC)
2. Establish a connection - DriverManager.getConnection(url, user, password)
3. Create a statement     - Statement or PreparedStatement from the connection
4. Execute the SQL        - executeQuery, executeUpdate, or execute
5. Process the results    - read the ResultSet, or check the update count
6. Close the resources    - ResultSet, then Statement, then Connection
```

Skeleton with comments explaining each step:

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcStepsSkeleton {

    public static void main(String[] args) {
        // Step 1: driver loading. Modern drivers register themselves when the JAR is on the classpath.
        // Class.forName("com.mysql.cj.jdbc.Driver");   // only needed in older setups (section 14)

        // Step 2: establish the connection
        String url = "jdbc:mysql://localhost:3306/company_db";

        try (Connection con = DriverManager.getConnection(url, "app_user", System.getenv("DB_PASSWORD"))) {

            // Step 3: create a statement
            String sql = "SELECT name FROM employees WHERE department = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {

                // Step 4: execute the SQL with parameters
                ps.setString(1, "Engineering");
                try (ResultSet rs = ps.executeQuery()) {

                    // Step 5: process the results
                    while (rs.next()) {
                        System.out.println(rs.getString("name"));
                    }
                }
            }
            // Step 6: resources are closed automatically when the try blocks end

        } catch (SQLException e) {
            System.err.println("JDBC error: " + e.getMessage());
        }
    }
}
```

The most important habit is step 6. Connections are a limited resource on the database server. A program that forgets to close them will eventually fail with "Too many connections" under load. try-with-resources (section 17) makes this automatic.

---

## 13. Setting Up Database

This section creates the database, a limited user for the application, and the table used throughout the file. Run these statements as the MySQL root user (for example, from MySQL Workbench or `mysql -u root -p`).

```sql
-- 1. Create the database
CREATE DATABASE IF NOT EXISTS company_db;

-- 2. Create an application user that can only work with company_db
CREATE USER IF NOT EXISTS 'app_user'@'localhost' IDENTIFIED BY 'ChangeMe#2026';

-- 3. Grant only the rights the application needs
GRANT SELECT, INSERT, UPDATE, DELETE ON company_db.* TO 'app_user'@'localhost';

-- 4. Apply the privilege changes
FLUSH PRIVILEGES;

-- 5. Create and fill the table
USE company_db;

CREATE TABLE IF NOT EXISTS employees (
    emp_id     INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    department VARCHAR(50),
    salary     DECIMAL(10,2) NOT NULL
);

INSERT INTO employees (name, department, salary) VALUES
('Alice Sharma', 'Engineering', 95000.00),
('Rahul Verma',  'Sales',       72000.00),
('Priya Nair',   'Engineering', 68000.00),
('Karan Mehta',  'HR',          55000.00);
```

Verify the user can log in and see the table:

```
mysql -u app_user -p company_db
mysql> SELECT COUNT(*) FROM employees;
```

Set the password in the environment so the Java code can read it without storing it in source files.

Windows (Command Prompt, for the current session only):

```
set DB_PASSWORD=ChangeMe#2026
```

Windows (PowerShell):

```
$env:DB_PASSWORD = "ChangeMe#2026"
```

Linux and macOS:

```
export DB_PASSWORD='ChangeMe#2026'
```

Why not use root? Applications should connect with a user that has only the privileges they need. If the application is compromised, the damage is limited to the granted rights. The grant above does not allow DROP or ALTER, for example.

Changing the password later:

```sql
ALTER USER 'app_user'@'localhost' IDENTIFIED BY 'NewPassword#2027';
```

---

## 14. Usage of Class.forName() in JDBC

`Class.forName("...")` loads a class by its name at runtime. In JDBC it was used to load the driver class, so that the driver could register itself with `DriverManager`.

```java
try {
    Class.forName("com.mysql.cj.jdbc.Driver");
    System.out.println("Driver loaded");
} catch (ClassNotFoundException e) {
    System.err.println("MySQL driver JAR is missing from the classpath");
}
```

How it works:

- Loading a class runs its static initializer.
- The MySQL driver's static block registers an instance with `DriverManager`.
- After that, `DriverManager.getConnection` can find the driver for any `jdbc:mysql:` URL.

Before JDBC 4.0 (Java 6), this step was required in every JDBC application. Since then, drivers listed in a standard file inside their JAR are registered automatically when the JAR is on the classpath. Modern code therefore usually does not need `Class.forName`.

Legacy code you may see:

```java
public static Connection connectLegacy() throws Exception {
    Class.forName("com.mysql.cj.jdbc.Driver");   // required in old applications
    return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/company_db", "app_user", System.getenv("DB_PASSWORD"));
}
```

Important points:

- `Class.forName` throws the checked `ClassNotFoundException`, so it must be caught or declared.
- The error message clearly identifies a missing JAR, which is more helpful than "No suitable driver found".
- It is still used in some frameworks and older tutorials, and it is harmless to keep.

Checking which drivers are registered:

```java
import java.sql.DriverManager;
import java.util.Enumeration;
import java.sql.Driver;

Enumeration<Driver> drivers = DriverManager.getDrivers();
while (drivers.hasMoreElements()) {
    System.out.println("Registered: " + drivers.nextElement().getClass().getName());
}
```

---

## 15. Updating Records in the Database

Updating with a plain Statement works the same way as inserting: `executeUpdate` returns the number of rows changed. This is useful for quick scripts, but it requires careful string construction (see section 18).

```java
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class UpdateWithStatement {

    public static void main(String[] args) throws SQLException {
        String sql = "UPDATE employees SET salary = salary * 1.10 WHERE department = 'HR'";

        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement()) {

            int rows = stmt.executeUpdate(sql);
            System.out.println(rows + " row(s) updated");   // 1 row: Karan Mehta
        }
    }
}
```

Expected result: Karan's salary becomes 60500.00.

Updating with a condition built from Java values is only safe with PreparedStatement. This example shows why string concatenation is risky:

```java
String newDept = "Operations";
String name = "O'Brien";   // a quote in the data breaks the SQL below

String sql = "UPDATE employees SET department = '" + newDept + "' WHERE name = '" + name + "'";
// Produces: ... WHERE name = 'O'Brien'
// Syntax error: the quote inside the value ends the string early
```

Section 18 shows the correct version using placeholders.

Checking the result to decide whether the update did anything:

```java
int rows = stmt.executeUpdate(sql);
if (rows == 0) {
    System.out.println("No matching employee; nothing changed");
} else {
    System.out.println(rows + " employee(s) updated");
}
```

---

## 16. Deleting Records from the Database

`DELETE` follows the same pattern. Because deletion cannot be undone once committed, always test the WHERE clause with a SELECT first.

```java
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DeleteWithStatement {

    public static void main(String[] args) throws SQLException {
        String sql = "DELETE FROM employees WHERE emp_id = 4";

        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement()) {

            int rows = stmt.executeUpdate(sql);
            System.out.println(rows + " row(s) deleted");   // 1 row: Karan Mehta
        }
    }
}
```

Deleting without a WHERE clause removes every row:

```java
stmt.executeUpdate("DELETE FROM employees");   // all employees removed
```

Safe pattern: check the count first, then delete.

```java
try (Connection con = DBConfig.getConnection();
     Statement stmt = con.createStatement()) {

    try (ResultSet rs = stmt.executeQuery(
            "SELECT COUNT(*) FROM employees WHERE department = 'HR'")) {
        rs.next();
        System.out.println("Rows that would be deleted: " + rs.getInt(1));
    }

    // Only proceed once the count looks right
    int deleted = stmt.executeUpdate("DELETE FROM employees WHERE department = 'HR'");
    System.out.println("Deleted: " + deleted);
}
```

Foreign keys can block a delete. If another table references the row, MySQL throws an exception with SQLState `23000`, which section 17 shows how to handle.

---

## 17. Handling Exceptions and Writing Better Code

Almost every JDBC method throws `SQLException`, which is a checked exception. The exception carries three useful pieces of information:

| Method | Meaning |
|---|---|
| `getMessage()` | Human-readable description from the driver |
| `getSQLState()` | Standard five-character code, such as `23000` for integrity violations |
| `getErrorCode()` | Vendor-specific code, such as `1062` for a duplicate key in MySQL |

Example that reports every detail:

```java
try (Connection con = DBConfig.getConnection();
     PreparedStatement ps = con.prepareStatement(
             "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)")) {

    ps.setString(1, "Alice Sharma");           // duplicates the existing row in our example
    ps.setString(2, "Engineering");
    ps.setBigDecimal(3, new BigDecimal("95000.00"));
    ps.executeUpdate();

} catch (SQLException e) {
    System.err.println("Message:   " + e.getMessage());
    System.err.println("SQLState:  " + e.getSQLState());
    System.err.println("ErrorCode: " + e.getErrorCode());
}
```

A duplicate key on a table that has no unique constraint would succeed; this example assumes the name is unique or the message will differ. For the schema in this file, the output reads roughly:

```
Message:   Duplicate entry ...
SQLState:  23000
ErrorCode: 1062
```

Handling a known error with a meaningful response, instead of a generic failure:

```java
public static String addEmployee(String name, String dept, BigDecimal salary) {
    String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, name);
        ps.setString(2, dept);
        ps.setBigDecimal(3, salary);
        ps.executeUpdate();
        return "Added " + name;

    } catch (SQLException e) {
        if (e.getErrorCode() == 1062) {
            return "An employee with that name already exists";
        }
        if ("23000".equals(e.getSQLState())) {
            return "The data violates a database rule";
        }
        return "Unexpected database error";
    }
}
```

Chained exceptions. One call can produce several `SQLException` objects linked together. Iterate through them to see all of them:

```java
catch (SQLException e) {
    for (Throwable t : e) {        // SQLException is Iterable over its chain
        System.err.println(t.getMessage());
    }
}
```

Transactions. When several statements must succeed or fail together, turn off auto-commit, commit only at the end, and roll back on error:

```java
public static void transferSalary(int fromId, int toId, BigDecimal amount) throws SQLException {
    String take = "UPDATE employees SET salary = salary - ? WHERE emp_id = ?";
    String give = "UPDATE employees SET salary = salary + ? WHERE emp_id = ?";

    try (Connection con = DBConfig.getConnection()) {
        con.setAutoCommit(false);                   // start a transaction
        try (PreparedStatement p1 = con.prepareStatement(take);
             PreparedStatement p2 = con.prepareStatement(give)) {

            p1.setBigDecimal(1, amount);
            p1.setInt(2, fromId);
            p1.executeUpdate();

            p2.setBigDecimal(1, amount);
            p2.setInt(2, toId);
            p2.executeUpdate();

            con.commit();                           // both changes become permanent
            System.out.println("Transfer committed");
        } catch (SQLException e) {
            con.rollback();                         // undo everything from this transaction
            System.err.println("Transfer rolled back: " + e.getMessage());
            throw e;
        } finally {
            con.setAutoCommit(true);                // restore the default for the connection
        }
    }
}
```

Usage:

```java
transferSalary(1, 3, new BigDecimal("2000.00"));
```

Summary of good practice:

1. Use try-with-resources for every Connection, Statement, PreparedStatement, and ResultSet. Resources are closed even when an exception occurs.
2. Use PreparedStatement for any SQL that includes values from outside the code.
3. Catch `SQLException` where you can act on it, and turn it into a clear message for the caller. Do not swallow it silently.
4. Never show raw SQL or driver messages to end users. They can reveal table names and internal details. Log them for developers instead.
5. Group related statements into a transaction, and roll back on failure.
6. Keep database code in a separate class (a DAO) so the rest of the application does not depend on JDBC details.
7. Avoid opening a new connection for every small operation in production. Use a connection pool such as HikariCP.

---

## 18. Statement vs PreparedStatement

Both `Statement` and `PreparedStatement` run SQL, but they differ in safety, performance, and convenience.

| Aspect | Statement | PreparedStatement |
|---|---|---|
| SQL text | Built by joining strings | Fixed text with `?` placeholders |
| Values | Inserted into the string | Passed separately with `setXxx` |
| SQL injection | Vulnerable if input is not escaped | Protected: values are data, never code |
| Parsing | Parsed each time it runs | Parsed once and reusable |
| Batch support | Limited | Full support (`addBatch`, `executeBatch`) |
| Typical use | Fixed SQL with no user input, DDL | Almost everything else |

SQL injection demonstration. Suppose a login or search screen builds its query from user input:

```java
String input = "' OR '1'='1";      // what an attacker types into a search box

// Unsafe: Statement with string concatenation
String unsafeSql = "SELECT * FROM employees WHERE name = '" + input + "'";
// Becomes: SELECT * FROM employees WHERE name = '' OR '1'='1'
// '1'='1' is always true, so every row is returned
try (Connection con = DBConfig.getConnection();
     Statement stmt = con.createStatement();
     ResultSet rs = stmt.executeQuery(unsafeSql)) {
    int count = 0;
    while (rs.next()) count++;
    System.out.println("Unsafe query returned " + count + " rows");   // 4: all employees
}

// Safe: PreparedStatement with a placeholder
String safeSql = "SELECT * FROM employees WHERE name = ?";
try (Connection con = DBConfig.getConnection();
     PreparedStatement ps = con.prepareStatement(safeSql)) {
    ps.setString(1, input);        // searched as the literal text ' OR '1'='1
    try (ResultSet rs = ps.executeQuery()) {
        int count = 0;
        while (rs.next()) count++;
        System.out.println("Safe query returned " + count + " rows");   // 0
    }
}
```

Expected output:

```
Unsafe query returned 4 rows
Safe query returned 0 rows
```

Performance. A PreparedStatement can be reused. The server parses and plans the SQL once, then runs it many times with different values:

```java
try (Connection con = DBConfig.getConnection();
     PreparedStatement ps = con.prepareStatement("SELECT name FROM employees WHERE emp_id = ?")) {

    for (int id = 1; id <= 4; id++) {
        ps.setInt(1, id);                       // only the value changes
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                System.out.println(id + ": " + rs.getString(1));
            }
        }
    }
}
```

With a plain Statement, the same loop would build and send four different SQL strings.

Types. A PreparedStatement also handles type conversion and escaping for you. Dates, numbers, and strings containing quotes are passed correctly without manual formatting.

When to use which: use PreparedStatement for any query that includes a value from a variable, and use Statement only for fixed SQL that has no changing values, such as `CREATE TABLE` or a one-off maintenance query.

---

## 19. Deleting Data with PreparedStatement

Delete with a PreparedStatement, using the primary key so only one row is affected.

```java
public static boolean deleteEmployee(int empId) throws SQLException {
    String sql = "DELETE FROM employees WHERE emp_id = ?";

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, empId);
        return ps.executeUpdate() == 1;      // false means no such employee
    }
}
```

Usage:

```java
if (deleteEmployee(4)) {
    System.out.println("Employee deleted");
} else {
    System.out.println("No employee with that id");
}
```

Deleting several rows by a list of ids. Build one placeholder per id:

```java
import java.util.List;
import java.util.stream.Collectors;

public static int deleteEmployees(List<Integer> ids) throws SQLException {
    if (ids.isEmpty()) {
        return 0;
    }

    String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(", "));
    String sql = "DELETE FROM employees WHERE emp_id IN (" + placeholders + ")";

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        for (int i = 0; i < ids.size(); i++) {
            ps.setInt(i + 1, ids.get(i));    // values are bound safely, not joined into the SQL
        }
        return ps.executeUpdate();
    }
}
```

Usage:

```java
int removed = deleteEmployees(List.of(2, 3));
System.out.println(removed + " employee(s) removed");   // 2
```

The only text added to the SQL is a list of `?` markers. The ids themselves are bound as parameters, so this stays safe.

A check before deleting, combined in one transaction, avoids surprises:

```java
public static void deleteDepartmentStaff(String department) throws SQLException {
    try (Connection con = DBConfig.getConnection()) {
        con.setAutoCommit(false);
        try (PreparedStatement count = con.prepareStatement(
                "SELECT COUNT(*) FROM employees WHERE department = ?");
             PreparedStatement del = con.prepareStatement(
                "DELETE FROM employees WHERE department = ?")) {

            count.setString(1, department);
            try (ResultSet rs = count.executeQuery()) {
                rs.next();
                System.out.println("About to delete " + rs.getInt(1) + " employee(s)");
            }

            del.setString(1, department);
            del.executeUpdate();
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}
```

---

## 20. Batch Update

When many rows must be inserted or updated, sending one statement per row means one network round trip per row. A **batch** collects statements on the client and sends them together.

Basic batch insert with PreparedStatement:

```java
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BatchInsert {

    public static void main(String[] args) throws SQLException {
        String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";

        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);                 // group the batch into one transaction

            for (int i = 1; i <= 5; i++) {
                ps.setString(1, "Trainee " + i);
                ps.setString(2, "Graduate Program");
                ps.setBigDecimal(3, new BigDecimal("45000.00"));
                ps.addBatch();                        // queue this row; nothing is sent yet
            }

            int[] results = ps.executeBatch();        // send all queued rows at once
            con.commit();

            System.out.println("Rows in batch: " + results.length);   // 5
        }
    }
}
```

Understanding the return value. `executeBatch()` returns an `int[]` with one entry per queued statement:

- A positive number is the rows affected by that statement.
- `Statement.SUCCESS_NO_INFO` (-2) means the statement succeeded but the driver did not report a count. This is common with batches.
- `Statement.EXECUTE_FAILED` (-3) means that statement failed. Processing stops at the first failure, so the batch must be rolled back.

Large batches. Sending 100,000 rows in one batch uses a lot of memory. Flush in chunks, for example every 500 rows:

```java
public static void insertInChunks(int total) throws SQLException {
    String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";
    int chunk = 500;

    try (Connection con = DBConfig.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        con.setAutoCommit(false);
        try {
            for (int i = 1; i <= total; i++) {
                ps.setString(1, "Bulk " + i);
                ps.setString(2, "Imported");
                ps.setBigDecimal(3, BigDecimal.valueOf(40000 + i));
                ps.addBatch();

                if (i % chunk == 0) {
                    ps.executeBatch();            // send the current chunk
                }
            }
            ps.executeBatch();                    // send any remaining rows
            con.commit();
            System.out.println("Inserted " + total + " rows");
        } catch (SQLException e) {
            con.rollback();                       // all or nothing
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}
```

Usage:

```java
insertInChunks(2000);   // four chunks of 500
```

Batch update. The same approach works for updates. Each queued statement changes one row:

```java
String sql = "UPDATE employees SET salary = ? WHERE emp_id = ?";

try (Connection con = DBConfig.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)) {

    con.setAutoCommit(false);

    ps.setBigDecimal(1, new BigDecimal("70000.00")); ps.setInt(2, 1); ps.addBatch();
    ps.setBigDecimal(1, new BigDecimal("69000.00")); ps.setInt(2, 2); ps.addBatch();
    ps.setBigDecimal(1, new BigDecimal("67000.00")); ps.setInt(2, 3); ps.addBatch();

    int[] counts = ps.executeBatch();
    con.commit();
    System.out.println(java.util.Arrays.toString(counts));   // for example [1, 1, 1]
}
```

Speeding up batches with the driver. MySQL Connector/J can rewrite many batched INSERT statements into a single multi-row INSERT. Enable it with a URL property:

```java
String url = "jdbc:mysql://localhost:3306/company_db?rewriteBatchedStatements=true";
try (Connection con = DriverManager.getConnection(url, "app_user", System.getenv("DB_PASSWORD"))) {
    // batched INSERTs on this connection are rewritten into multi-row statements
}
```

This can make large inserts many times faster. The return value per statement may then be `SUCCESS_NO_INFO`, so do not rely on individual counts when this option is on.

Rules for batches:

1. Turn off auto-commit before batching so the whole batch can be rolled back on error.
2. Use chunks for very large data sets to keep memory and transaction size under control.
3. A batch is not a substitute for a set-based SQL statement. `UPDATE employees SET salary = salary * 1.1 WHERE department = 'HR'` is one round trip and is usually faster than batching the same change row by row.

### Note for C++ Background

C++ does not have a standard database API. Applications typically use a vendor client library (MySQL Connector/C++, libpq for PostgreSQL), an ODBC driver, or an embedded engine such as SQLite. The idea of a driver behind a common interface exists in ODBC, which is conceptually closest to JDBC: an application calls the ODBC API, and a database-specific driver does the work. Prepared statements in C++ are usually implemented with bind functions that attach values to placeholders, which is the same protection against injection that PreparedStatement provides. Error handling differs as well: JDBC reports problems with a checked `SQLException` that the compiler forces you to handle, while C++ database libraries usually return error codes or throw exceptions that are not checked. Resource management maps onto RAII in C++: a destructor closes a connection as the object goes out of scope, which plays the same role as Java's try-with-resources.