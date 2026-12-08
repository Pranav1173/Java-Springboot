-- Inserts the sample departments and employees.
-- Run after schema.sql. Intended for initial setup, not repeated execution.

USE employee_management;

INSERT INTO departments (department_id, department_name, location)
VALUES (1, 'Engineering', 'Pune');

INSERT INTO departments (department_name, location)
VALUES
    ('Human Resources', 'Mumbai'),
    ('Finance', 'Bengaluru');

INSERT INTO employees
    (employee_name, email, salary, department_id, joining_date)
VALUES
    ('Aarav Sharma', 'aarav.sharma@company.com', 85000, 1, '2023-04-10'),
    ('Riya Mehta', 'riya.mehta@company.com', 65000, 2, '2022-08-15'),
    ('Kabir Patel', 'kabir.patel@company.com', 95000, 1, '2021-06-20'),
    ('Ananya Rao', 'ananya.rao@company.com', 72000, 3, '2023-01-05'),
    ('Ishaan Verma', 'ishaan.verma@company.com', 78000, 1, '2022-11-12'),
    ('Sneha Kulkarni', 'sneha.kulkarni@company.com', 58000, 2, '2024-02-01'),
    ('Arjun Nair', 'arjun.nair@company.com', 88000, 3, '2021-09-18'),
    ('Meera Iyer', 'meera.iyer@company.com', 62000, 2, '2023-07-25');
