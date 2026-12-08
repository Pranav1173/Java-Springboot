-- SQL practice queries and reports. Run after schema.sql and data.sql.

USE employee_management;

-- Query 1: Employees ordered by salary, highest first.
SELECT *
FROM employees
ORDER BY salary DESC;

-- Query 2: Employees in department 1 (Engineering).
SELECT *
FROM employees
WHERE department_id = 1;

-- Query 3: Employees earning more than 65,000.
SELECT *
FROM employees
WHERE salary > 65000.00;

-- Query 4: Average employee salary.
SELECT AVG(salary) AS average_salary
FROM employees;

-- Query 5: Total salary expenditure per department.
SELECT department_id, SUM(salary) AS total_expenditure
FROM employees
GROUP BY department_id;

-- Query 6: Employee names with department names.
SELECT e.employee_name, d.department_name
FROM employees AS e
LEFT JOIN departments AS d
    ON e.department_id = d.department_id;

-- Query 7: Department with the largest employee count.
-- LIMIT 1 returns one department only if there is a tie.
SELECT
    d.department_name,
    COUNT(e.employee_id) AS no_of_employees
FROM departments AS d
LEFT JOIN employees AS e
    ON d.department_id = e.department_id
GROUP BY d.department_id, d.department_name
ORDER BY no_of_employees DESC
LIMIT 1;
