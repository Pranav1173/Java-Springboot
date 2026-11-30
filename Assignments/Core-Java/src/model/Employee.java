package model;

import exception.InvalidEmployeeException;

import java.time.LocalDate;
import java.util.Objects;

public class Employee {
    private final int id;
    private final String name;
    private final String department;
    private final String role;
    private double salary;
    private final LocalDate joiningDate;
    private EmploymentStatus status;

    public Employee(int id, String name, String department, String role,
                    double salary, LocalDate joiningDate, EmploymentStatus status)
            throws InvalidEmployeeException {
        if (id <= 0) {
            throw new InvalidEmployeeException("Employee ID must be positive.");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidEmployeeException("Employee name cannot be blank.");
        }
        if (department == null || department.isBlank()) {
            throw new InvalidEmployeeException("Department cannot be blank.");
        }
        if (role == null || role.isBlank()) {
            throw new InvalidEmployeeException("Role cannot be blank.");
        }
        if (!Double.isFinite(salary) || salary <= 0) {
            throw new InvalidEmployeeException("Salary must be finite and greater than zero.");
        }
        if (joiningDate == null) {
            throw new InvalidEmployeeException("Joining date is required.");
        }
        if (status == null) {
            throw new InvalidEmployeeException("Employment status is required.");
        }

        this.id = id;
        this.name = name.trim();
        this.department = department.trim();
        this.role = role.trim();
        this.salary = salary;
        this.joiningDate = joiningDate;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getRole() { return role; }
    public double getSalary() { return salary; }
    public LocalDate getJoiningDate() { return joiningDate; }
    public EmploymentStatus getStatus() { return status; }

    public void updateSalary(double salary) throws InvalidEmployeeException {
        if (!Double.isFinite(salary) || salary <= 0) {
            throw new InvalidEmployeeException("Salary must be finite and greater than zero.");
        }
        this.salary = salary;
    }

    public void updateStatus(EmploymentStatus status) throws InvalidEmployeeException {
        if (status == null) {
            throw new InvalidEmployeeException("Employment status is required.");
        }
        this.status = status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Employee employee)) return false;
        return id == employee.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Employee{id=" + id +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                ", role='" + role + '\'' +
                ", salary=" + String.format("%.2f", salary) +
                ", joiningDate=" + joiningDate +
                ", status=" + status + '}';
    }
}
