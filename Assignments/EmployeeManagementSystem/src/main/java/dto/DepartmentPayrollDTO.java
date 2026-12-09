package dto;

import java.math.BigDecimal;

public class DepartmentPayrollDTO {
    private String departmentName;
    private int employeeCount;
    private BigDecimal totalSalaryExpenditure;
    private BigDecimal averageSalary;

    public DepartmentPayrollDTO() {

    }

    public DepartmentPayrollDTO(String departmentName, int employeeCount,  BigDecimal totalSalaryExpenditure, BigDecimal averageSalary) {
        this.departmentName = departmentName;
        this.employeeCount = employeeCount;
        this.totalSalaryExpenditure = totalSalaryExpenditure;
        this.averageSalary = averageSalary;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(int employeeCount) {
        this.employeeCount = employeeCount;
    }

    public BigDecimal getTotalSalaryExpenditure() {
        return totalSalaryExpenditure;
    }

    public void setTotalSalaryExpenditure(BigDecimal totalSalaryExpenditure) {
        this.totalSalaryExpenditure = totalSalaryExpenditure;
    }

    public BigDecimal getAverageSalary() {
        return averageSalary;
    }

    public void setAverageSalary(BigDecimal averageSalary) {
        this.averageSalary = averageSalary;
    }

    @Override
    public String toString() {
        return "[DepartmentName: " + departmentName
                + ", EmployeeCount: " + employeeCount
                + ", TotalSalaryExpenditure: " + totalSalaryExpenditure
                + ", AverageSalary: " + averageSalary + "]";
    }
}
