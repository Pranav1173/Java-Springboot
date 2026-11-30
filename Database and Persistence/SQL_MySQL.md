# SQL (Structured Query Language) with MySQL

## Table of Contents

1. [Introduction](#1-introduction)
2. [RDBMS vs DBMS](#2-rdbms-vs-dbms)
3. [Database Components](#3-database-components)
4. [An Overview of MySQL Workbench and CLI Client](#4-an-overview-of-mysql-workbench-and-cli-client)
5. [Data Types](#5-data-types)
6. [Inserting Data into a Table](#6-inserting-data-into-a-table)
7. [Primary Key Constraint](#7-primary-key-constraint)
8. [Select Command](#8-select-command)
9. [AND, OR, NOT Operators](#9-and-or-not-operators)
10. [BETWEEN and NOT BETWEEN Operators](#10-between-and-not-between-operators)
11. [DISTINCT Keyword](#11-distinct-keyword)
12. [Deleting the Records](#12-deleting-the-records)
13. [PRIMARY KEY and FOREIGN KEY Constraints](#13-primary-key-and-foreign-key-constraints)
14. [LEFT JOIN](#14-left-join)
15. [CROSS JOIN](#15-cross-join)
16. [DROP and TRUNCATE Commands](#16-drop-and-truncate-commands)
17. [Data vs Database vs DBMS](#17-data-vs-database-vs-dbms)
18. [Introduction to SQL and MySQL](#18-introduction-to-sql-and-mysql)
19. [Complete Setup and Installation for Windows](#19-complete-setup-and-installation-for-windows)
20. [Creating and Deleting Databases](#20-creating-and-deleting-databases)
21. [Creating Tables in the Database](#21-creating-tables-in-the-database)
22. [Inserting Multiple Rows](#22-inserting-multiple-rows)
23. [SQL Constraints](#23-sql-constraints)
24. [SELECT with WHERE Clause](#24-select-with-where-clause)
25. [IN Operator](#25-in-operator)
26. [SELECT with ORDER BY](#26-select-with-order-by)
27. [Updating the Records](#27-updating-the-records)
28. [COMMIT and ROLLBACK Commands](#28-commit-and-rollback-commands)
29. [INNER JOIN](#29-inner-join)
30. [RIGHT JOIN](#30-right-join)
31. [ALTER Command](#31-alter-command)

---

## Sample Database Used Throughout

Most examples in this file use the same small company database. Run this block once before working through the sections. Sections that change data (deletes and updates) say so, and you can run this block again to restore the original rows.

```sql
CREATE DATABASE IF NOT EXISTS company_db;
USE company_db;

CREATE TABLE departments (
    dept_id   INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(50) NOT NULL UNIQUE,
    location  VARCHAR(100)
);

CREATE TABLE employees (
    emp_id     INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name  VARCHAR(50) NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    salary     DECIMAL(10,2) CHECK (salary > 0),
    hire_date  DATE,
    dept_id    INT,
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

INSERT INTO departments (dept_name, location) VALUES
('Engineering', 'Pune'),
('Sales',       'Mumbai'),
('HR',          'Bengaluru'),
('Finance',     'Delhi');

INSERT INTO employees (first_name, last_name, email, salary, hire_date, dept_id) VALUES
('Alice', 'Sharma', 'alice@company.com', 95000.00, '2021-03-15', 1),
('Rahul', 'Verma',  'rahul@company.com', 72000.00, '2022-07-01', 2),
('Priya', 'Nair',   'priya@company.com', 68000.00, '2020-11-20', 1),
('Karan', 'Mehta',  'karan@company.com', 55000.00, '2023-01-10', 3),
('Sneha', 'Iyer',   'sneha@company.com', 81000.00, '2019-06-05', 2),
('Amit',  'Patel',  'amit@company.com',  60000.00, '2024-02-01', NULL);
```

The tables now contain:

```
departments                                  employees
+---------+-------------+-----------+        +--------+------------+-----------+---------+-----------+
| dept_id | dept_name   | location  |        | emp_id | first_name | last_name | salary  | dept_id   |
+---------+-------------+-----------+        +--------+------------+-----------+---------+-----------+
|    1    | Engineering | Pune      |        |   1    | Alice      | Sharma    | 95000   |    1      |
|    2    | Sales       | Mumbai    |        |   2    | Rahul      | Verma     | 72000   |    2      |
|    3    | HR          | Bengaluru |        |   3    | Priya      | Nair      | 68000   |    1      |
|    4    | Finance     | Delhi     |        |   4    | Karan      | Mehta     | 55000   |    3      |
+---------+-------------+-----------+        |   5    | Sneha      | Iyer      | 81000   |    2      |
                                             |   6    | Amit       | Patel     | 60000   |   NULL    |
                                             +--------+------------+-----------+---------+-----------+
```

Note that Amit has no department (NULL) and the Finance department has no employees. The joins in sections 14, 15, 29, and 30 rely on this.

---

## 1. Introduction

**SQL (Structured Query Language)** is the standard language for storing, retrieving, updating, and managing data in relational databases. Almost every relational database (MySQL, PostgreSQL, Oracle, SQL Server, SQLite) understands SQL, with small dialect differences.

SQL statements are grouped into categories by purpose:

| Category | Full name | Purpose | Main commands |
|---|---|---|---|
| DDL | Data Definition Language | Define and change structure | CREATE, ALTER, DROP, TRUNCATE |
| DML | Data Manipulation Language | Work with the data itself | SELECT, INSERT, UPDATE, DELETE |
| DCL | Data Control Language | Control access and permissions | GRANT, REVOKE |
| TCL | Transaction Control Language | Group changes into units | COMMIT, ROLLBACK, SAVEPOINT |

SQL is **declarative**: you describe the result you want, and the database decides how to compute it. You do not write loops that scan rows yourself.

```sql
-- Declarative: say what you want
SELECT first_name, salary FROM employees WHERE salary > 70000;

-- The database chooses the execution plan (scan, index lookup, sort, and so on)
```

Conventions used in this file:

- Keywords are written in uppercase by convention. SQL itself is case-insensitive for keywords.
- Each statement ends with a semicolon (`;`).
- Comments start with `--` (followed by a space) or `/* ... */`.

---

## 2. RDBMS vs DBMS

A **DBMS (Database Management System)** is software that creates, stores, retrieves, and protects databases. An **RDBMS (Relational Database Management System)** is a DBMS that stores data in tables and links tables through keys and relationships.

| Feature | DBMS | RDBMS |
|---|---|---|
| Data storage | Files or simple structures | Tables with rows and columns |
| Relationships between data | Not enforced by the system | Enforced through keys and foreign keys |
| Constraints (NOT NULL, unique, and so on) | Limited or none | Supported |
| Normalization | Not required | Central design principle |
| Transactions and ACID properties | Often absent | Supported |
| Examples | XML-based storage, simple file stores | MySQL, PostgreSQL, Oracle, SQL Server |

MySQL is an RDBMS. A simple way to see the difference: a DBMS might store employee data in a text file, but an RDBMS can guarantee that every employee belongs to a department that actually exists.

```sql
-- RDBMS guarantees this: the referenced department must exist
INSERT INTO employees (first_name, last_name, email, salary, dept_id)
VALUES ('Test', 'User', 'test@company.com', 50000, 999);
-- ERROR 1452 (23000): Cannot add or update a child row: a foreign key constraint fails
```

---

## 3. Database Components

A relational database is made of several components that work together.

```
Database (company_db)
├── Table (employees)
│   ├── Columns (emp_id, first_name, salary, ...)   - attributes, each with a data type
│   ├── Rows (one per employee)                     - individual records
│   ├── Constraints (PRIMARY KEY, NOT NULL, ...)    - rules the data must follow
│   └── Indexes                                     - structures that speed up lookups
├── Table (departments)
├── Views                                           - saved queries that behave like tables
└── Stored procedures / functions                   - reusable server-side code
```

Terminology:

- **Table** (also called relation): a collection of related data, such as all employees.
- **Column** (also called field or attribute): one property stored for every row, such as `salary`.
- **Row** (also called record or tuple): one complete entry, such as one employee.
- **Key**: a column or set of columns that identifies a row or links two tables.
- **Index**: an auxiliary structure that speeds up searches on a column.
- **View**: a named query whose result can be queried like a table.

Inspecting the components of an existing database:

```sql
SHOW DATABASES;                 -- list all databases on the server
USE company_db;                 -- select the database to work with
SHOW TABLES;                    -- list tables in the current database
DESCRIBE employees;             -- show columns, types, and keys of a table
SHOW INDEX FROM employees;      -- show indexes on a table
```

---

## 4. An Overview of MySQL Workbench and CLI Client

MySQL can be used in two main ways: a graphical tool or a command-line client.

**MySQL Workbench** is the official graphical tool. Its main areas are:

- **Navigator panel** (left side): lists connections, schemas (databases), tables, and views.
- **SQL editor**: where you write and run queries. Run the statement under the cursor with Ctrl+Enter, or the whole script with Ctrl+Shift+Enter.
- **Result grid**: shows query output as a table.
- **Output panel**: shows messages, errors, and execution time.

Workbench enables **safe update mode** by default. In this mode, `UPDATE` and `DELETE` statements must use a key column in the WHERE clause. Without that, you get:

```
ERROR 1175 (HY000): You are using safe update mode and you tried to update a table
without a WHERE that uses a KEY column.
```

To disable it for a session (only do this deliberately):

```sql
SET SQL_SAFE_UPDATES = 0;
```

**The MySQL CLI client** is a text-based tool started from a terminal:

```
mysql -u root -p
```

After entering the password, you get a prompt:

```
mysql> SELECT VERSION();
mysql> SHOW DATABASES;
mysql> USE company_db;
mysql> SELECT * FROM employees\G
mysql> exit
```

Useful CLI features:

- Statements end with a semicolon; without it, the client waits for more input.
- `\G` at the end of a query prints each row vertically, which is easier to read for wide tables.
- `\c` cancels the current statement being typed.
- `\q` or `exit` leaves the client.
- `help` (or `\h`) lists the built-in help commands.

Both tools send the same SQL to the same server. Choose whichever suits your workflow.

---

## 5. Data Types

Every column has a **data type** that determines what values it can hold and how much space it takes. Choosing the right type prevents bad data and saves storage.

**Numeric types:**

```sql
CREATE TABLE numeric_demo (
    small_count   TINYINT,          -- -128 to 127 (0 to 255 if UNSIGNED)
    user_count    INT,              -- about -2.1 billion to 2.1 billion
    big_count     BIGINT,           -- very large integers
    price         DECIMAL(10,2),    -- exact fixed-point: 10 digits, 2 after the decimal point
    ratio         FLOAT,            -- approximate, single precision
    measurement   DOUBLE,           -- approximate, double precision
    is_active     BOOLEAN           -- stored as TINYINT(1): 0 = false, 1 = true
);
```

Use `DECIMAL` for money. `FLOAT` and `DOUBLE` store approximations, so values such as 0.1 cannot always be represented exactly.

```sql
SELECT 0.1 + 0.2 AS float_style;            -- DECIMAL arithmetic: 0.3
SELECT CAST(0.1 AS DOUBLE) + CAST(0.2 AS DOUBLE) AS double_style;  -- may show 0.30000000000000004
```

**String types:**

```sql
CREATE TABLE string_demo (
    code       CHAR(3),             -- always exactly 3 characters, padded if shorter
    name       VARCHAR(100),        -- up to 100 characters, stored only as long as needed
    bio        TEXT,                -- up to about 64 KB
    gender     ENUM('M', 'F', 'O')  -- one value from a fixed list
);
```

`CHAR` suits fixed-length codes such as country codes. `VARCHAR` suits most names and text fields.

**Date and time types:**

```sql
CREATE TABLE datetime_demo (
    birth_date   DATE,              -- YYYY-MM-DD
    login_time   TIME,              -- HH:MM:SS
    created_at   DATETIME,          -- date and time, no timezone conversion
    updated_at   TIMESTAMP          -- stored in UTC, converted to the session time zone on read
);
```

Date literals use the format `'YYYY-MM-DD'`:

```sql
INSERT INTO datetime_demo (birth_date, login_time, created_at)
VALUES ('1998-05-21', '09:30:00', '2026-10-26 14:45:00');
```

---

## 6. Inserting Data into a Table

`INSERT` adds new rows. Name the columns explicitly so the statement keeps working if the table gains columns later.

```sql
INSERT INTO employees (first_name, last_name, email, salary, hire_date, dept_id)
VALUES ('Neha', 'Joshi', 'neha@company.com', 74000.00, '2025-01-06', 2);
```

Rules:

- Values must appear in the same order as the column list.
- Columns with `AUTO_INCREMENT` are omitted, so MySQL fills them in.
- Columns you leave out get their `DEFAULT` value, or NULL if no default exists.
- Strings and dates go in single quotes. Numbers do not.

```sql
-- Omitting dept_id: the column allows NULL, so the row is stored with NULL
INSERT INTO employees (first_name, last_name, email, salary)
VALUES ('Ravi', 'Kumar', 'ravi@company.com', 65000.00);

-- Inserting without a column list: works only if you supply every column in table order
-- Fragile, avoid it in real code
INSERT INTO departments VALUES (NULL, 'Support', 'Chennai');
```

Common errors:

```sql
INSERT INTO departments (dept_name, location) VALUES ('Sales', 'Surat');
-- ERROR 1062 (23000): Duplicate entry 'Sales' for key 'departments.dept_name'

INSERT INTO employees (first_name, last_name, email, salary)
VALUES (NULL, 'Singh', 'x@company.com', 40000);
-- ERROR 1048 (23000): Column 'first_name' cannot be null
```

---

## 7. Primary Key Constraint

A **primary key** uniquely identifies each row in a table. It enforces two rules: values must be unique, and they cannot be NULL. Each table has at most one primary key, which can span one or several columns.

```sql
CREATE TABLE suppliers (
    supplier_id INT PRIMARY KEY,
    name        VARCHAR(80) NOT NULL
);

-- Named primary key constraint (the name helps when altering or reading error messages)
CREATE TABLE customers (
    customer_id INT,
    email       VARCHAR(100),
    CONSTRAINT pk_customers PRIMARY KEY (customer_id)
);
```

Behaviour of the primary key:

```sql
INSERT INTO suppliers (supplier_id, name) VALUES (1, 'Acme Corp');
INSERT INTO suppliers (supplier_id, name) VALUES (1, 'Other Co');
-- ERROR 1062 (23000): Duplicate entry '1' for key 'suppliers.PRIMARY'

INSERT INTO suppliers (supplier_id, name) VALUES (NULL, 'No Id Co');
-- ERROR 1048 (23000) if supplier_id is not AUTO_INCREMENT: cannot be null
```

Using `AUTO_INCREMENT` lets MySQL generate the key:

```sql
CREATE TABLE orders (
    order_id   INT AUTO_INCREMENT PRIMARY KEY,
    order_date DATE NOT NULL
);

INSERT INTO orders (order_date) VALUES ('2026-10-01');
INSERT INTO orders (order_date) VALUES ('2026-10-02');

SELECT * FROM orders;
-- order_id 1 and 2 were assigned automatically
```

A **composite primary key** combines several columns. The combination must be unique, though each column alone may repeat:

```sql
CREATE TABLE order_items (
    order_id   INT,
    product_id INT,
    quantity   INT NOT NULL,
    PRIMARY KEY (order_id, product_id)
);

INSERT INTO order_items VALUES (1, 100, 2);
INSERT INTO order_items VALUES (1, 200, 1);   -- allowed: different product_id
INSERT INTO order_items VALUES (1, 100, 5);   -- ERROR 1062: (1, 100) already exists
```

---

## 8. Select Command

`SELECT` retrieves data. It is the most used SQL command.

```sql
-- All columns, all rows
SELECT * FROM employees;

-- Specific columns
SELECT first_name, last_name, salary FROM employees;

-- Column aliases with AS
SELECT first_name AS name, salary * 12 AS annual_salary FROM employees;

-- Expressions and built-in functions
SELECT CONCAT(first_name, ' ', last_name) AS full_name FROM employees;
SELECT UPPER(first_name), LENGTH(email) FROM employees;

-- Evaluating an expression without a table
SELECT 2 + 3 * 4 AS result;      -- 14 (multiplication before addition)
SELECT NOW();                     -- current date and time
```

Clauses of a SELECT statement, in the order they are written:

```
SELECT    columns or expressions        -- what to return
FROM      table                          -- where to read from
WHERE     condition                      -- which rows to keep (section 24)
ORDER BY  columns                        -- how to sort the result (section 26)
LIMIT     n                              -- how many rows to return
```

Example with a few clauses:

```sql
SELECT first_name, salary
FROM employees
WHERE dept_id = 1
ORDER BY salary DESC
LIMIT 5;
```

---

## 9. AND, OR, NOT Operators

These **logical operators** combine conditions in a WHERE clause.

- `AND` is true only when both conditions are true.
- `OR` is true when at least one condition is true.
- `NOT` reverses a condition.

```sql
-- AND: Engineering employees earning above 70000
SELECT first_name, salary, dept_id
FROM employees
WHERE dept_id = 1 AND salary > 70000;
-- Result: Alice (95000, dept 1). Priya is in dept 1 but earns only 68000.

-- OR: HR employees or anyone earning above 90000
SELECT first_name, salary, dept_id
FROM employees
WHERE dept_id = 3 OR salary > 90000;
-- Result: Alice (95000) and Karan (dept 3)

-- NOT: everyone not in Sales
SELECT first_name, dept_id
FROM employees
WHERE NOT dept_id = 2;
-- Result: Alice, Priya, Karan
-- Amit is missing: his dept_id is NULL, and NULL = 2 is unknown, not true.
```

Operator precedence: `NOT` binds most tightly, then `AND`, then `OR`. Use parentheses to make intent clear:

```sql
-- Without parentheses: AND is evaluated before OR
SELECT * FROM employees
WHERE dept_id = 1 OR dept_id = 2 AND salary > 80000;
-- Read as: dept 1 (any salary) OR (dept 2 with salary above 80000)

-- With parentheses: the intended meaning is explicit
SELECT * FROM employees
WHERE (dept_id = 1 OR dept_id = 2) AND salary > 80000;
-- Result: Alice (dept 1, 95000) and Sneha (dept 2, 81000)
```

---

## 10. BETWEEN and NOT BETWEEN Operators

`BETWEEN` tests whether a value falls within a range. Both ends are **inclusive**.

```sql
-- Salary from 60000 up to and including 80000
SELECT first_name, salary
FROM employees
WHERE salary BETWEEN 60000 AND 80000;
-- Result: Rahul (72000), Priya (68000), Amit (60000)
-- Amit appears because 60000 is included in the range.

-- Equivalent using comparison operators
SELECT first_name, salary
FROM employees
WHERE salary >= 60000 AND salary <= 80000;
```

`NOT BETWEEN` selects values outside the range:

```sql
SELECT first_name, salary
FROM employees
WHERE salary NOT BETWEEN 60000 AND 80000;
-- Result: Alice (95000), Karan (55000), Sneha (81000)
```

BETWEEN works with dates and text too:

```sql
SELECT first_name, hire_date
FROM employees
WHERE hire_date BETWEEN '2021-01-01' AND '2023-12-31';

SELECT first_name FROM employees
WHERE first_name BETWEEN 'A' AND 'M';   -- alphabetical range
```

---

## 11. DISTINCT Keyword

`DISTINCT` removes duplicate rows from the result. It does not change the table.

```sql
-- Without DISTINCT: one entry per employee
SELECT dept_id FROM employees;
-- 1, 2, 1, 3, 2, NULL

-- With DISTINCT: each value appears once
SELECT DISTINCT dept_id FROM employees;
-- 1, 2, 3, NULL
```

`DISTINCT` applies to the combination of all selected columns:

```sql
SELECT DISTINCT dept_id, last_name FROM employees;
-- Rows are duplicates only if both dept_id and last_name match
```

Counting distinct values:

```sql
SELECT COUNT(DISTINCT dept_id) AS department_count FROM employees;
-- 3 (NULL is not counted)
```

---

## 12. Deleting the Records

`DELETE` removes rows. Always write a `WHERE` clause unless you truly intend to remove every row.

```sql
-- Preview the rows first with SELECT using the same WHERE clause
SELECT * FROM employees WHERE emp_id = 6;

-- Then delete them
DELETE FROM employees WHERE emp_id = 6;     -- removes Amit

-- Delete several rows with a condition
DELETE FROM employees WHERE salary < 60000; -- removes Karan (55000)
```

Deleting without a WHERE clause removes everything:

```sql
DELETE FROM employees;   -- every row is removed; the table structure remains
```

Foreign keys can block deletes. Deleting a department that employees still reference fails:

```sql
DELETE FROM departments WHERE dept_id = 1;
-- ERROR 1451 (23000): Cannot delete or update a parent row:
-- a foreign key constraint fails (employees reference department 1)

DELETE FROM departments WHERE dept_id = 4;   -- works: Finance has no employees
```

Ways to handle this are covered in section 13 (ON DELETE actions).

Remember to run the sample database block again after these deletes to restore the rows used in other sections.

---

## 13. PRIMARY KEY and FOREIGN KEY Constraints

A **foreign key** links a column in one table to the primary key of another table. It guarantees **referential integrity**: a value in the child table must exist in the parent table, or be NULL.

```
departments (parent)              employees (child)
+---------+-------------+          +--------+------------+---------+
| dept_id | dept_name   |  <------ | emp_id | first_name | dept_id |
+---------+-------------+          +--------+------------+---------+
|    1    | Engineering |          |   1    | Alice      |    1    |
|    2    | Sales       |          |   2    | Rahul      |    2    |
+---------+-------------+          +--------+------------+---------+
```

Defining a foreign key (already done in the sample database):

```sql
CREATE TABLE employees (
    emp_id  INT AUTO_INCREMENT PRIMARY KEY,
    dept_id INT,
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);
```

The foreign key column and the referenced column must have compatible data types.

**ON DELETE and ON UPDATE actions** control what happens to child rows when the parent changes:

```sql
CREATE TABLE projects (
    project_id INT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(100) NOT NULL,
    dept_id    INT,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
        ON DELETE CASCADE      -- delete projects when their department is deleted
        ON UPDATE CASCADE      -- update projects when the department id changes
);

CREATE TABLE tasks (
    task_id    INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT,
    FOREIGN KEY (project_id) REFERENCES projects(project_id)
        ON DELETE SET NULL     -- keep the task but clear its project reference
);
```

| Action | Effect on child rows when parent row is deleted or updated |
|---|---|
| CASCADE | Child rows are deleted or updated too |
| SET NULL | Child foreign key column is set to NULL (column must allow NULL) |
| RESTRICT / NO ACTION | Operation is rejected (MySQL default behaviour) |

Example of cascade behaviour:

```sql
INSERT INTO projects (title, dept_id) VALUES ('Billing Revamp', 4);
DELETE FROM departments WHERE dept_id = 4;
SELECT * FROM projects;   -- 'Billing Revamp' is gone: it was cascaded
```

**Composite foreign keys** reference a multi-column primary key, usually in a junction table that implements a many-to-many relationship:

```sql
CREATE TABLE project_assignments (
    emp_id     INT,
    project_id INT,
    role       VARCHAR(50),
    PRIMARY KEY (emp_id, project_id),
    FOREIGN KEY (emp_id)     REFERENCES employees(emp_id),
    FOREIGN KEY (project_id) REFERENCES projects(project_id)
);

INSERT INTO project_assignments VALUES (1, 1, 'Lead');   -- Alice leads project 1
```

---

## 14. LEFT JOIN

A **join** combines rows from two or more tables based on a related column. A **LEFT JOIN** returns every row from the left table, and matching rows from the right table. Where no match exists, the right-side columns are NULL.

```sql
SELECT e.emp_id, e.first_name, d.dept_name, d.location
FROM employees e
LEFT JOIN departments d ON e.dept_id = d.dept_id
ORDER BY e.emp_id;
```

Result:

```
emp_id | first_name | dept_name   | location
-------+------------+-------------+----------
   1   | Alice      | Engineering | Pune
   2   | Rahul      | Sales       | Mumbai
   3   | Priya      | Engineering | Pune
   4   | Karan      | HR          | Bengaluru
   5   | Sneha      | Sales       | Mumbai
   6   | Amit       | NULL        | NULL
```

Amit appears even though he has no department. That is the defining behaviour of a LEFT JOIN: keep everything from the left side.

Finding rows with no match (a common pattern):

```sql
-- Employees with no department
SELECT e.first_name
FROM employees e
LEFT JOIN departments d ON e.dept_id = d.dept_id
WHERE d.dept_id IS NULL;
-- Result: Amit
```

Note: `IS NULL` is the correct test for NULL. `= NULL` never matches.

---

## 15. CROSS JOIN

A **CROSS JOIN** produces the **Cartesian product** of two tables: every row from the first table paired with every row from the second. No ON condition is used.

```sql
SELECT e.first_name, d.dept_name
FROM employees e
CROSS JOIN departments d;
```

With 6 employees and 4 departments, this returns 6 x 4 = 24 rows, starting like this:

```
first_name | dept_name
-----------+-------------
Alice      | Engineering
Alice      | Sales
Alice      | HR
Alice      | Finance
Rahul      | Engineering
...
```

Equivalent older syntax with a comma and no join condition:

```sql
SELECT e.first_name, d.dept_name
FROM employees e, departments d;
```

Practical use: generating every combination, such as a schedule of every employee against every training session, or a test data grid.

```sql
-- Create a month list and pair it with every department for a report skeleton
SELECT d.dept_name, m.month_name
FROM departments d
CROSS JOIN (
    SELECT 'January' AS month_name UNION ALL
    SELECT 'February' UNION ALL
    SELECT 'March'
) m;
```

Be careful with large tables: the result size is the product of the row counts, so a CROSS JOIN between two tables of 10,000 rows produces 100,000,000 rows.

---

## 16. DROP and TRUNCATE Commands

These commands remove data or structure in bulk. They are very different from DELETE.

First, a scratch table to experiment with:

```sql
CREATE DATABASE IF NOT EXISTS demo_db;
USE demo_db;

CREATE TABLE temp_logs (
    log_id  INT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(200)
);

INSERT INTO temp_logs (message) VALUES ('start'), ('processing'), ('done');
```

**TRUNCATE** removes all rows and resets the AUTO_INCREMENT counter. The table structure remains.

```sql
TRUNCATE TABLE temp_logs;

INSERT INTO temp_logs (message) VALUES ('after truncate');
SELECT * FROM temp_logs;   -- log_id is 1 again
```

**DROP** removes the table completely, including its structure, data, indexes, and constraints.

```sql
DROP TABLE temp_logs;      -- the table no longer exists
DROP TABLE IF EXISTS temp_logs;   -- avoids an error if the table is already gone
```

Comparison with DELETE:

| Aspect | DELETE | TRUNCATE | DROP |
|---|---|---|---|
| Removes | Selected rows (or all) | All rows | Table and all its data |
| WHERE clause | Supported | Not supported | Not applicable |
| Resets AUTO_INCREMENT | No | Yes | Not applicable |
| Fires DELETE triggers | Yes | No | No |
| Rollback possible | Yes, inside a transaction | No (DDL, auto-commits) | No (DDL, auto-commits) |
| Speed on large tables | Slow (row by row) | Fast | Fast |
| Command type | DML | DDL | DDL |

TRUNCATE fails if another table has a foreign key pointing to it:

```sql
TRUNCATE TABLE departments;
-- ERROR 1701 (42000): Cannot truncate a table referenced in a foreign key constraint
```

Dropping the whole database:

```sql
DROP DATABASE demo_db;     -- removes every table in demo_db. There is no undo.
```

---

## 17. Data vs Database vs DBMS

These three terms are often confused.

- **Data**: raw facts and figures with no context, such as `95000`, `Alice`, `2021-03-15`.
- **Database**: an organized collection of related data, stored so it can be accessed and updated. In our example, `company_db` holds employees and departments together.
- **DBMS (Database Management System)**: the software that manages databases. MySQL, PostgreSQL, and Oracle are DBMSs. The database is the data; the DBMS is the program that stores and serves it.

```
Data           : 95000, Alice, Pune
Information    : Alice (employee 1) earns 95000 and works in Pune
Database       : company_db, containing the employees and departments tables
DBMS           : MySQL server process that stores, protects, and answers queries on company_db
```

Key ideas a DBMS provides:

- **Persistence**: data survives after the program stops.
- **Concurrency**: many users can read and write at the same time safely.
- **Security**: users have permissions (GRANT and REVOKE) that limit what they can do.
- **Integrity**: constraints stop invalid data from being stored.
- **Recovery**: transactions and logs restore consistency after a crash.

---

## 18. Introduction to SQL and MySQL

**MySQL** is an open-source RDBMS, originally developed by MySQL AB and now owned by Oracle. It is widely used for web applications and is a common choice in enterprise Java stacks, typically accessed through JDBC or JPA/Hibernate.

Key facts:

- Client-server design: a MySQL server process listens on a port (default 3306), and clients connect to it.
- Storage engines: InnoDB is the default and supports transactions, foreign keys, and row-level locking. Use it for almost all tables.
- Database names, and on Linux table names, can be case-sensitive depending on the operating system. Column names and keywords are not case-sensitive.

Check the version and the active engine:

```sql
SELECT VERSION();                        -- for example 8.0.x or 8.4.x

SHOW ENGINES;                            -- list storage engines

SHOW TABLE STATUS FROM company_db;       -- Engine column shows InnoDB for each table
```

A first query to confirm everything works:

```sql
SELECT 'Hello, SQL' AS greeting;
```

---

## 19. Complete Setup and Installation for Windows

Steps to install MySQL on Windows:

1. Go to the MySQL downloads page (dev.mysql.com) and download **MySQL Installer for Windows**.
2. Run the installer and choose **Developer Default**. This installs the MySQL Server, MySQL Workbench, and the MySQL Shell.
3. In the **Accounts and Roles** step, set a strong password for the `root` account and write it down. You will need it to log in.
4. Keep the defaults for the **Windows Service**: server name `MySQL80` (or similar), port `3306`, started automatically at boot.
5. Finish the installation and open MySQL Workbench. Create a connection to `localhost` on port 3306 with the user `root`.

Verify from the command line. The `mysql` client is located in the `bin` folder of the installation, typically:

```
C:\Program Files\MySQL\MySQL Server 8.0\bin
```

To use `mysql` from any folder, add that path to the Windows `PATH` environment variable. Then open a new terminal and run:

```
mysql -u root -p
```

Enter the password, then check the installation:

```sql
SELECT VERSION();
SHOW DATABASES;
```

If the command is not recognized, the `PATH` change has not taken effect. Close and reopen the terminal, or use the full path to `mysql.exe`.

If the server does not start, check Windows Services for the MySQL service, and confirm that port 3306 is not used by another program.

---

## 20. Creating and Deleting Databases

A **database** is a container for tables, views, and other objects.

```sql
CREATE DATABASE demo_db;

-- Avoid an error if it already exists
CREATE DATABASE IF NOT EXISTS demo_db;

-- Specify character set and collation (the rules for text comparison and sorting)
CREATE DATABASE shop_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

SHOW DATABASES;     -- confirm it exists

USE demo_db;        -- make it the current database for following statements
SELECT DATABASE();  -- shows the current database name
```

Deleting a database:

```sql
DROP DATABASE shop_db;

-- Only if it exists
DROP DATABASE IF EXISTS shop_db;
```

Warning: `DROP DATABASE` removes every table and all data inside it, immediately and without confirmation. Check the current database with `SELECT DATABASE();` before running it.

The `utf8mb4` character set is recommended because it stores the full range of Unicode, including emoji. Older `utf8` in MySQL only stores 3-byte characters.

---

## 21. Creating Tables in the Database

`CREATE TABLE` defines columns, their types, and constraints.

```sql
USE demo_db;

CREATE TABLE students (
    student_id  INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(60) NOT NULL,
    city        VARCHAR(40),
    marks       INT,
    enrolled_on DATE
);
```

Checking the result:

```sql
DESCRIBE students;
SHOW CREATE TABLE students;     -- shows the full CREATE statement MySQL stored
```

Creating a table only if it does not exist:

```sql
CREATE TABLE IF NOT EXISTS students (
    student_id  INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(60) NOT NULL,
    city        VARCHAR(40),
    marks       INT,
    enrolled_on DATE
);
```

Creating a table from the result of a query (copies structure and data, but not all constraints):

```sql
CREATE TABLE strong_students AS
SELECT name, marks FROM students WHERE marks >= 75;
```

Naming guidelines:

- Use lowercase names with underscores (`student_id`, not `StudentID`).
- Use plural nouns for tables (`students`, `departments`).
- Give primary and foreign keys clear names (`pk_students`, `fk_emp_dept`) so error messages and ALTER statements are easy to read.

---

## 22. Inserting Multiple Rows

Instead of one INSERT per row, a single INSERT can add many rows at once. This is much faster because the statement is parsed and executed once.

```sql
INSERT INTO students (name, city, marks, enrolled_on) VALUES
('Ananya', 'Pune',      88, '2024-06-01'),
('Dev',    'Mumbai',    72, '2024-06-01'),
('Meera',  'Bengaluru', 91, '2024-07-15'),
('Rohit',  'Pune',      65, '2024-07-15'),
('Isha',   'Delhi',     79, '2024-08-02');

SELECT * FROM students;
```

Multiple rows in one statement are atomic in practice: if one row violates a constraint, MySQL rejects the whole statement and inserts none of the rows (with the default InnoDB behaviour for a single statement).

```sql
INSERT INTO students (name, city, marks) VALUES
('Kabir', 'Chennai', 70),
(NULL,    'Chennai', 60);   -- ERROR 1048: name cannot be null, so no rows are inserted
```

Bulk loading from a file is also possible with `LOAD DATA INFILE`, but it requires server file permissions and is outside the scope of this section.

---

## 23. SQL Constraints

**Constraints** are rules the database enforces on column values. They keep data correct even when applications have bugs.

```sql
CREATE TABLE accounts (
    account_id   INT AUTO_INCREMENT PRIMARY KEY,         -- unique and not null
    account_no   VARCHAR(20) NOT NULL UNIQUE,            -- must be present and different across rows
    holder_name  VARCHAR(80) NOT NULL,                   -- must be present
    balance      DECIMAL(12,2) NOT NULL DEFAULT 0.00,    -- default used when value is omitted
    status       VARCHAR(10) NOT NULL DEFAULT 'active',
    age          INT CHECK (age >= 18),                  -- value must satisfy a condition
    CONSTRAINT chk_balance CHECK (balance >= 0)          -- named CHECK constraint
);
```

Each constraint in action:

```sql
-- DEFAULT: balance and status are filled in automatically
INSERT INTO accounts (account_no, holder_name, age)
VALUES ('AC-1001', 'Sana', 25);

-- NOT NULL
INSERT INTO accounts (account_no, holder_name, age)
VALUES ('AC-1002', NULL, 30);
-- ERROR 1048 (23000): Column 'holder_name' cannot be null

-- UNIQUE
INSERT INTO accounts (account_no, holder_name, age)
VALUES ('AC-1001', 'Another', 40);
-- ERROR 1062 (23000): Duplicate entry 'AC-1001' for key 'accounts.account_no'

-- CHECK
INSERT INTO accounts (account_no, holder_name, age)
VALUES ('AC-1003', 'Minor', 15);
-- ERROR 3819 (HY000): Check constraint 'accounts_chk_1' is violated.

-- CHECK on a named constraint
INSERT INTO accounts (account_no, holder_name, age, balance)
VALUES ('AC-1004', 'Overdrawn', 30, -500);
-- ERROR 3819 (HY000): Check constraint 'chk_balance' is violated.
```

CHECK constraints are enforced by MySQL 8.0.16 and later. Earlier versions parsed them but ignored them.

Summary of constraint types:

| Constraint | Purpose | Example |
|---|---|---|
| NOT NULL | Value must be provided | `name VARCHAR(50) NOT NULL` |
| UNIQUE | No two rows share the value | `email VARCHAR(100) UNIQUE` |
| PRIMARY KEY | Unique and not null row identifier | `id INT PRIMARY KEY` |
| FOREIGN KEY | Value must exist in parent table | `FOREIGN KEY (dept_id) REFERENCES departments(dept_id)` |
| CHECK | Value must satisfy an expression | `CHECK (salary > 0)` |
| DEFAULT | Value used when none is supplied | `status VARCHAR(10) DEFAULT 'active'` |

---

## 24. SELECT with WHERE Clause

The WHERE clause filters rows before they are returned.

```sql
USE company_db;

-- Comparison operators: =, <>, !=, <, >, <=, >=
SELECT first_name, salary FROM employees WHERE salary >= 70000;
-- Result: Alice (95000), Rahul (72000), Sneha (81000)

-- Equality on text (case-insensitive under the default collation)
SELECT first_name FROM employees WHERE last_name = 'verma';
-- Result: Rahul

-- Equality and inequality
SELECT first_name FROM employees WHERE dept_id <> 1;
-- Result: Rahul, Karan, Sneha (Amit excluded because NULL <> 1 is unknown)

-- Pattern matching with LIKE
SELECT first_name FROM employees WHERE email LIKE '%@company.com';
-- % matches any sequence of characters, _ matches exactly one character

-- NULL checks must use IS NULL / IS NOT NULL
SELECT first_name FROM employees WHERE dept_id IS NULL;
-- Result: Amit
```

Important rule: `= NULL` and `<> NULL` never match anything. Always use `IS NULL` or `IS NOT NULL`.

```sql
SELECT first_name FROM employees WHERE dept_id = NULL;   -- returns no rows, silently
SELECT first_name FROM employees WHERE dept_id IS NULL;  -- returns Amit
```

---

## 25. IN Operator

`IN` tests whether a value matches any value in a list. It is shorter than several OR conditions.

```sql
-- Same as: dept_id = 1 OR dept_id = 3
SELECT first_name, dept_id FROM employees WHERE dept_id IN (1, 3);
-- Result: Alice, Priya, Karan

-- Negation
SELECT first_name, dept_id FROM employees WHERE dept_id NOT IN (1, 3);
-- Result: Rahul, Sneha
-- Amit is excluded: NULL is not treated as a value that is "not in" the list

-- IN with text
SELECT first_name, city FROM students WHERE city IN ('Pune', 'Mumbai');

-- IN with a subquery: departments located in cities that start with 'M' or 'P'
SELECT dept_name FROM departments
WHERE dept_id IN (
    SELECT dept_id FROM departments WHERE location LIKE 'M%' OR location LIKE 'P%'
);
-- Result: Engineering (Pune), Sales (Mumbai)
```

Use `IN` with a subquery when the list of values comes from another table. It keeps the query correct when the data changes.

---

## 26. SELECT with ORDER BY

`ORDER BY` sorts the result. Without it, MySQL does not guarantee any particular order.

```sql
-- Ascending is the default
SELECT first_name, salary FROM employees ORDER BY salary;

-- Descending
SELECT first_name, salary FROM employees ORDER BY salary DESC;
-- Alice (95000), Sneha (81000), Rahul (72000), Priya (68000), Amit (60000), Karan (55000)

-- Multiple sort keys: dept ascending, then salary descending inside each dept
SELECT first_name, dept_id, salary
FROM employees
ORDER BY dept_id ASC, salary DESC;
-- Amit (NULL dept first in ascending order), Alice, Priya, Sneha, Rahul, Karan

-- Sort by column position (works, but less readable)
SELECT first_name, salary FROM employees ORDER BY 2 DESC;

-- Sort by an expression or alias
SELECT first_name, salary * 12 AS annual FROM employees ORDER BY annual DESC;
```

Notes:

- `NULL` values sort first in ascending order and last in descending order in MySQL.
- Combine with WHERE and LIMIT, in that order:

```sql
SELECT first_name, salary
FROM employees
WHERE salary > 55000
ORDER BY salary DESC
LIMIT 3;
-- Alice, Sneha, Rahul
```

- Sorting text uses the column's collation, so the exact order can depend on the collation setting.

---

## 27. Updating the Records

`UPDATE` modifies existing rows. Like DELETE, always include a WHERE clause that identifies the intended rows.

```sql
-- Give all HR employees a 10 percent raise
UPDATE employees
SET salary = salary * 1.10
WHERE dept_id = 3;
-- Karan: 55000.00 becomes 60500.00

-- Change several columns in one statement
UPDATE employees
SET dept_id = 4, salary = 66000.00
WHERE emp_id = 6;
-- Amit moves to Finance (dept 4) with salary 66000.00

-- Set a column to NULL
UPDATE employees SET dept_id = NULL WHERE emp_id = 6;

-- Update based on a subquery
UPDATE employees
SET salary = salary + 2000
WHERE dept_id IN (SELECT dept_id FROM departments WHERE location = 'Pune');
-- Alice and Priya each get 2000 added
```

Safe practice:

```sql
-- Step 1: check which rows the WHERE clause matches
SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 3;

-- Step 2: run the update
UPDATE employees SET salary = salary * 1.10 WHERE dept_id = 3;

-- Step 3: verify
SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 3;
```

Updating without WHERE changes every row:

```sql
UPDATE employees SET salary = 0;   -- every employee now earns 0
```

In MySQL Workbench with safe update mode on, this statement fails with error 1175 rather than running. Do not disable safe mode to get around the error; add a WHERE clause that uses the primary key instead.

---

## 28. COMMIT and ROLLBACK Commands

A **transaction** is a group of statements that succeed or fail together. MySQL's InnoDB engine supports transactions with the **ACID** properties: Atomicity, Consistency, Isolation, Durability.

Basic transaction:

```sql
START TRANSACTION;

UPDATE employees SET salary = salary - 5000 WHERE emp_id = 1;
UPDATE employees SET salary = salary + 5000 WHERE emp_id = 2;

-- Check the result before deciding
SELECT emp_id, salary FROM employees WHERE emp_id IN (1, 2);

COMMIT;      -- make both changes permanent
```

Undoing changes:

```sql
START TRANSACTION;

DELETE FROM employees WHERE dept_id = 2;
SELECT * FROM employees;      -- the Sales employees are gone inside this transaction

ROLLBACK;                     -- undo the delete; the rows are back
SELECT * FROM employees;      -- Rahul and Sneha are present again
```

**Autocommit**: by default in MySQL (and in Workbench), each statement is committed immediately, so there is nothing to roll back. Turning it off means you must COMMIT or ROLLBACK explicitly:

```sql
SET autocommit = 0;           -- for this session
UPDATE employees SET salary = 0 WHERE emp_id = 1;
ROLLBACK;                     -- salary is restored
SET autocommit = 1;           -- restore the default
```

Savepoints allow partial rollback inside a transaction:

```sql
START TRANSACTION;
UPDATE employees SET salary = salary + 1000 WHERE emp_id = 1;
SAVEPOINT after_first_raise;

UPDATE employees SET salary = salary + 1000 WHERE emp_id = 2;
ROLLBACK TO SAVEPOINT after_first_raise;   -- only the second update is undone

COMMIT;                                     -- the first update is kept
```

Important: DDL statements (CREATE, ALTER, DROP, TRUNCATE) cause an implicit commit in MySQL. Any pending transaction is committed before the DDL runs, so they cannot be rolled back.

---

## 29. INNER JOIN

An **INNER JOIN** returns only rows where the join condition matches in both tables. Rows without a match on either side are excluded.

```sql
SELECT e.emp_id, e.first_name, d.dept_name, d.location
FROM employees e
INNER JOIN departments d ON e.dept_id = d.dept_id
ORDER BY e.emp_id;
```

Result:

```
emp_id | first_name | dept_name   | location
-------+------------+-------------+----------
   1   | Alice      | Engineering | Pune
   2   | Rahul      | Sales       | Mumbai
   3   | Priya      | Engineering | Pune
   4   | Karan      | HR          | Bengaluru
   5   | Sneha      | Sales       | Mumbai
```

Amit is excluded because he has no department. Finance is also excluded because it has no employees.

Notes:

- `INNER` is optional: `JOIN` alone means `INNER JOIN`.
- The older syntax puts the condition in WHERE, but the ON form is clearer and is the modern standard.

```sql
-- Equivalent older style
SELECT e.first_name, d.dept_name
FROM employees e, departments d
WHERE e.dept_id = d.dept_id;
```

Joining three tables works the same way. Imagine a `projects` table with a `dept_id` column:

```sql
SELECT e.first_name, d.dept_name, p.title
FROM employees e
INNER JOIN departments d ON e.dept_id = d.dept_id
INNER JOIN projects p ON p.dept_id = d.dept_id
WHERE e.emp_id = 1;
```

Aggregates with joins (count of employees per department):

```sql
SELECT d.dept_name, COUNT(e.emp_id) AS headcount
FROM departments d
INNER JOIN employees e ON e.dept_id = d.dept_id
GROUP BY d.dept_name;
-- Engineering 2, Sales 2, HR 1
```

---

## 30. RIGHT JOIN

A **RIGHT JOIN** returns every row from the right table, and matching rows from the left table. Where no match exists, the left-side columns are NULL. It is the mirror image of LEFT JOIN.

```sql
SELECT d.dept_id, d.dept_name, e.first_name
FROM employees e
RIGHT JOIN departments d ON e.dept_id = d.dept_id
ORDER BY d.dept_id, e.emp_id;
```

Result:

```
dept_id | dept_name   | first_name
--------+-------------+-----------
   1    | Engineering | Alice
   1    | Engineering | Priya
   2    | Sales       | Rahul
   2    | Sales       | Sneha
   3    | HR          | Karan
   4    | Finance     | NULL
```

Finance appears with NULL for first_name because it has no employees.

Rewriting a RIGHT JOIN as a LEFT JOIN by swapping the tables gives the same result, and many teams prefer LEFT JOIN for consistency:

```sql
SELECT d.dept_id, d.dept_name, e.first_name
FROM departments d
LEFT JOIN employees e ON e.dept_id = d.dept_id
ORDER BY d.dept_id, e.emp_id;
```

Finding departments with no employees:

```sql
SELECT d.dept_name
FROM departments d
LEFT JOIN employees e ON e.dept_id = d.dept_id
WHERE e.emp_id IS NULL;
-- Result: Finance
```

MySQL does not support FULL OUTER JOIN directly. To emulate it, combine a LEFT JOIN and a RIGHT JOIN with UNION:

```sql
SELECT e.first_name, d.dept_name
FROM employees e
LEFT JOIN departments d ON e.dept_id = d.dept_id
UNION
SELECT e.first_name, d.dept_name
FROM employees e
RIGHT JOIN departments d ON e.dept_id = d.dept_id;
-- Includes Amit (no department) and Finance (no employees)
```

---

## 31. ALTER Command

`ALTER TABLE` changes the structure of an existing table without losing its data (in most cases). Use it for adding, changing, or removing columns and constraints.

Working on the `students` table from section 21:

```sql
USE demo_db;

-- Add a column
ALTER TABLE students ADD COLUMN email VARCHAR(100);

-- Add a column at a specific position
ALTER TABLE students ADD COLUMN phone VARCHAR(15) AFTER name;

-- Change a column's data type or constraints (MODIFY keeps the name)
ALTER TABLE students MODIFY COLUMN name VARCHAR(100) NOT NULL;

-- Rename a column (MySQL 8.0 and later)
ALTER TABLE students RENAME COLUMN phone TO mobile;

-- Change name and definition together (older form, still valid)
ALTER TABLE students CHANGE COLUMN mobile contact_no VARCHAR(20);

-- Remove a column
ALTER TABLE students DROP COLUMN email;

-- Add a constraint to an existing table
ALTER TABLE students ADD CONSTRAINT chk_marks CHECK (marks BETWEEN 0 AND 100);

-- Remove a constraint
ALTER TABLE students DROP CHECK chk_marks;

-- Rename the table
ALTER TABLE students RENAME TO learners;
ALTER TABLE learners RENAME TO students;   -- rename back
```

Changing foreign keys requires the constraint name. Use `SHOW CREATE TABLE` to find it:

```sql
SHOW CREATE TABLE employees;   -- look for: CONSTRAINT `fk_emp_dept` FOREIGN KEY ...

ALTER TABLE employees DROP FOREIGN KEY fk_emp_dept;

ALTER TABLE employees
    ADD CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
    ON DELETE SET NULL;
```

Adding a constraint fails if existing data violates it. For example, adding NOT NULL to a column that already contains NULL values:

```sql
ALTER TABLE employees MODIFY COLUMN hire_date DATE NOT NULL;
-- ERROR 1138 (22004): Invalid use of NULL value
-- (fix the NULL rows first with an UPDATE, then retry)
```

Adding a primary key to an existing table:

```sql
ALTER TABLE students ADD PRIMARY KEY (student_id);
```

Remember that ALTER TABLE is DDL, so it cannot be rolled back and causes an implicit commit.

### Note for C++ Background

C++ has no built-in database. Working with persistent data usually means files, a library such as SQLite (embedded, accessed through its C API), or a client library for a server database such as MySQL Connector/C++. In C++, a `struct` describes a record, and you loop over arrays or containers to filter and combine data by hand. SQL inverts that: you describe the result declaratively, and the database engine picks the algorithm, including its own version of joins and indexes. C++ has no concept of NULL for ordinary types; the closest equivalent is `std::optional`, and it is used much less pervasively than NULL in SQL, where three-valued logic (true, false, unknown) affects every comparison. Java's JDBC and JPA sit between the two worlds: Java code issues SQL through a driver, and objects are mapped to rows.
