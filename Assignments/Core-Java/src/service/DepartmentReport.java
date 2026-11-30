package service;

import model.Employee;

public class DepartmentReport {
    private final long employeeCount;
    private final double averageSalary;
    private final Employee highestPaidEmployee;

    public DepartmentReport(long employeeCount, double averageSalary, Employee highestPaidEmployee) {
        this.employeeCount = employeeCount;
        this.averageSalary = averageSalary;
        this.highestPaidEmployee = highestPaidEmployee;
    }

    public long getEmployeeCount() { return employeeCount; }
    public double getAverageSalary() { return averageSalary; }
    public Employee getHighestPaidEmployee() { return highestPaidEmployee; }

    @Override
    public String toString() {
        return "count=" + employeeCount +
                ", averageSalary=" + String.format("%.2f", averageSalary) +
                ", highestPaid=" + highestPaidEmployee;
    }
}
