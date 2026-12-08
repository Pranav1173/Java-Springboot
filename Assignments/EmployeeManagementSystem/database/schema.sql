-- Creates the database and its tables. Run this first.

CREATE DATABASE IF NOT EXISTS employee_management;
USE employee_management;

CREATE TABLE IF NOT EXISTS departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE,
    location VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_name VARCHAR(75) NOT NULL,
    email VARCHAR(50) UNIQUE NOT NULL,
    salary DECIMAL(10, 2) NOT NULL,
    department_id INT,
    joining_date DATE NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);
