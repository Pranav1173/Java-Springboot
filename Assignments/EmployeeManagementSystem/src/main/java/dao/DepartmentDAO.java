package dao;

import config.DatabaseConnection;
import dto.DepartmentPayrollDTO;
import model.Department;
import model.Employee;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {
    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>();
        DatabaseConnection connection = new DatabaseConnection();

        String sql = "SELECT department_id, department_name, location FROM department";
        try(Connection conn = connection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
            try(ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int departmentId = rs.getInt("department_id");
                    String departmentName = rs.getString("department_name");
                    String location = rs.getString("location");

                    departments.add(new Department(departmentId, departmentName, location));
                }
            }

        } catch (SQLException | IOException e) {
            System.err.println("Error while retrieving departments: " + e.getMessage());
        }
        return departments;
    }

    public List<Employee> getEmployeesByDepartmentId(int departmentId){
        List<Employee> employees = new ArrayList<>();
        DatabaseConnection connection = new DatabaseConnection();
        String sql = "SELECT employee_id, employee_name, email, salary, department_id, joining_date FROM employee WHERE department_id = ?";

        try(Connection conn = connection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, departmentId);
            try(ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int employeeId = rs.getInt("employee_id");
                    String employeeName = rs.getString("employee_name");
                    String email = rs.getString("email");
                    BigDecimal salary = rs.getBigDecimal("salary");
                    int employeeDepartmentId = rs.getInt("department_id");
                    java.sql.Date sqlDate = rs.getDate("joining_date");
                    LocalDate joiningDate = sqlDate != null ? sqlDate.toLocalDate() : null;

                    employees.add(new Employee(employeeId, employeeName, email, salary, employeeDepartmentId, joiningDate));

                }
            }

        }catch (SQLException | IOException e) {
            System.err.println("Error while retrieving employees by department ID: " + e.getMessage());
        }
        return employees;
    }

    public List<DepartmentPayrollDTO> getDepartmentPayrollReport(){
        List<DepartmentPayrollDTO> departmentPayrolls = new ArrayList<>();
        DatabaseConnection connection = new DatabaseConnection();
        String sql = "SELECT d.department_name, COUNT(e.employee_id) AS no_of_employees, " +
                "SUM(e.salary) AS total_salary_exp, AVG(e.salary) AS avg_salary " +
                "FROM department AS d " +
                "LEFT JOIN employee AS e " +
                "ON d.department_id = e.department_id " +
                "GROUP BY d.department_id, d.department_name";

        try(Connection conn = connection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
            try(ResultSet rs = pstmt.executeQuery()){
                while (rs.next()) {
                    String departmentName = rs.getString("department_name");
                    int noOfEmployees = rs.getInt("no_of_employees");
                    BigDecimal totalSalaryExp = rs.getBigDecimal("total_salary_exp");
                    BigDecimal avgSalary = rs.getBigDecimal("avg_salary");

                    departmentPayrolls.add(new DepartmentPayrollDTO(departmentName, noOfEmployees, totalSalaryExp, avgSalary));
                }
            }
        }
        catch (SQLException | IOException e) {
            System.err.println("Error while retrieving departments payroll report: " + e.getMessage());
        }
        return departmentPayrolls;
    }
}
