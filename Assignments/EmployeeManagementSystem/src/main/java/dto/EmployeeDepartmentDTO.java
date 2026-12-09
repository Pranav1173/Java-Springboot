package dto;

import java.math.BigDecimal;

public class EmployeeDepartmentDTO {
    private String departmentName;
    private String employeeName;
    private BigDecimal salary;

    public EmployeeDepartmentDTO(){

    }

    public EmployeeDepartmentDTO(String departmentName, String employeeName, BigDecimal salary){
        this.departmentName = departmentName;
        this.employeeName = employeeName;
        this.salary = salary;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    @Override
    public String toString(){
        return "[DepartmentName: " + departmentName +
                ", EmployeeName: " + employeeName +
                ", Salary: " + salary + "]";
    }
}
