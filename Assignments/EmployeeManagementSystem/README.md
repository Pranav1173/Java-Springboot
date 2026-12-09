# Employee Management System

A console-based Employee Management System built with Java and plain JDBC. The project demonstrates database connectivity, CRUD operations, department-based queries, JOINs, and aggregate payroll reporting using MySQL.

## Technology stack

- Java 21
- JDBC (plain JDBC; no ORM or Spring framework)
- MySQL 8
- Maven
- MySQL Connector/J 9.5.0

## Project structure

```text
EmployeeManagementSystem/
├── pom.xml
├── README.md
├── database/
│   └── schema.sql
└── src/
    └── main/
        ├── java/
        │   ├── app/
        │   │   └── Main.java
        │   ├── config/
        │   │   └── DatabaseConnection.java
        │   ├── dao/
        │   │   ├── DepartmentDAO.java
        │   │   └── EmployeeDAO.java
        │   ├── dto/
        │   │   ├── DepartmentPayrollDTO.java
        │   │   └── EmployeeDepartmentDTO.java
        │   └── model/
        │       ├── Department.java
        │       └── Employee.java
        └── resources/
            └── db.properties  (create locally; do not commit)
```

## Database setup

1. Start your MySQL server.
2. Open MySQL Workbench or a MySQL client.
3. Execute `database/schema.sql`. It creates the `employee_management` database and the `departments` and `employees` tables.
4. Insert department records before inserting employees, because employees reference departments through a foreign key.

Example department seed data (optional):

```sql
USE employee_management;

INSERT INTO departments (department_name, location) VALUES
('Engineering', 'Pune'),
('Human Resources', 'Mumbai'),
('Finance', 'Bengaluru'),
('Marketing', 'Delhi'),
('Operations', 'Hyderabad');
```

## Database configuration

Create `src/main/resources/db.properties` on your local machine:

```properties
db.url=jdbc:mysql://localhost:3306/employee_management
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
```

Replace the values with your local MySQL credentials. This file is excluded by `.gitignore`; never commit database passwords or other secrets.

## Build and run

From the `EmployeeManagementSystem` directory:

```bash
mvn clean package
```

Run the application from your IDE by executing `app.Main`, or use Maven's exec plugin if you add/configure it. The current `pom.xml` does not configure the exec plugin.

## Implemented operations

### EmployeeDAO

- Add an employee
- Retrieve an employee by ID
- Retrieve all employees
- Update an employee's salary
- Delete an employee
- Retrieve employee and department details using an INNER JOIN

### DepartmentDAO

- Retrieve all departments
- Retrieve employees belonging to a department
- Generate a department payroll report using LEFT JOIN, COUNT, SUM, and AVG

## Notes

- The application uses `PreparedStatement` for parameterized SQL operations.
- `try-with-resources` manages JDBC connections, statements, and result sets.
- DAO classes contain database-access logic; model classes represent entities; DTO classes carry query/report results.
- The current `Main.java` is a simple interactive demonstration of EmployeeDAO operations. It attempts to insert a sample employee each time it runs; use a unique email for each run or remove/change the sample insertion after the first run to avoid the email unique-constraint error.
