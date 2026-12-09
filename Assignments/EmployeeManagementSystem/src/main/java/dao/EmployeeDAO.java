package dao;

import config.DatabaseConnection;
import dto.EmployeeDepartmentDTO;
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

public class EmployeeDAO {
    public boolean addEmployee(Employee employee){
        DatabaseConnection databaseConnection = new DatabaseConnection();

        String employeeName = employee.getEmployeeName();
        String email = employee.getEmail();
        BigDecimal salary = employee.getSalary();
        int departmentId = employee.getDepartmentId();
        LocalDate joiningDate = employee.getJoinDate();

        int rowsAffected = 0;

        String sql = "INSERT INTO employees " +
                "(employee_name, email, salary, department_id, joining_date) " +
                "VALUES (?, ?, ?, ?, ?)";


        try (Connection conn = databaseConnection.createDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);) {
            pstmt.setString(1, employeeName);
            pstmt.setString(2, email);
            pstmt.setBigDecimal(3, salary);
            pstmt.setInt(4, departmentId);
            pstmt.setDate(5, java.sql.Date.valueOf(joiningDate));

             rowsAffected = pstmt.executeUpdate();
             System.out.println("Rows Inserted: " + rowsAffected);

        } catch (SQLException | IOException ex) {
            System.err.println("Database operation Failed: " + ex.getMessage());
        }

        return rowsAffected != 0;
    }

    public Employee getEmployeeById(int id){
        DatabaseConnection databaseConnection = new DatabaseConnection();
        String sql = "SELECT employee_id, employee_name, email, salary, department_id, joining_date  FROM employees WHERE employee_id = ?";
        Employee employee = null;

        try(Connection conn = databaseConnection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);) {

            pstmt.setInt(1, id);

            try(ResultSet rs = pstmt.executeQuery();){
                if(rs.next()){
                    int employeeId = rs.getInt("employee_id");
                    String employeeName = rs.getString("employee_name");
                    String email = rs.getString("email");
                    BigDecimal salary = rs.getBigDecimal("salary");
                    int departmentId = rs.getInt("department_id");
                    LocalDate joiningDate = rs.getDate("joining_date").toLocalDate();

                    employee = new Employee(employeeId, employeeName, email, salary, departmentId, joiningDate);
                }
            }


        } catch (SQLException | IOException e) {
            System.err.println("Database operation Failed: " + e.getMessage());
        }
        return employee;
    }

    public List<Employee> getAllEmployees(){
        DatabaseConnection databaseConnection = new DatabaseConnection();
        String sql = "SELECT employee_id, employee_name, email, salary, department_id, joining_date FROM employees";

        List<Employee> employees = new ArrayList<>();

        try(Connection conn = databaseConnection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);) {

            try(ResultSet rs = pstmt.executeQuery();){
                while(rs.next()){
                    int employeeId = rs.getInt("employee_id");
                    String employeeName = rs.getString("employee_name");
                    String email = rs.getString("email");
                    BigDecimal salary = rs.getBigDecimal("salary");
                    int departmentId = rs.getInt("department_id");
                    LocalDate joiningDate = rs.getDate("joining_date").toLocalDate();

                    employees.add(new Employee(employeeId, employeeName, email, salary, departmentId, joiningDate));
                }
            }

        } catch (SQLException | IOException e) {
            System.err.println("Database operation Failed: " + e.getMessage());
        }
        return employees;
    }

    public boolean updateEmployeeSalary(int id, BigDecimal salary){
        DatabaseConnection databaseConnection = new DatabaseConnection();
        String sql = "UPDATE employees SET salary = ? WHERE employee_id = ?";

        int rowsUpdated = 0;

        try(Connection conn = databaseConnection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setBigDecimal(1, salary);
            pstmt.setInt(2, id);
            rowsUpdated = pstmt.executeUpdate();

            System.out.println("Rows Updated: " + rowsUpdated);
        }
        catch (SQLException | IOException e) {
            System.err.println("Database operation Failed: " + e.getMessage());
        }
        return rowsUpdated > 0;
    }

    public boolean deleteEmployee(int id){
        DatabaseConnection databaseConnection = new DatabaseConnection();
        String sql = "DELETE FROM employees WHERE employee_id = ?";

        int rowsDeleted = 0;

        try(Connection conn = databaseConnection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, id);
            rowsDeleted = pstmt.executeUpdate();

            System.out.println("Rows Deleted: " + rowsDeleted);
        }
        catch (SQLException | IOException e) {
            System.err.println("Database operation Failed: " + e.getMessage());
        }
        return rowsDeleted > 0;
    }

    public List<EmployeeDepartmentDTO> getEmployeeDepartmentDetails(){
        DatabaseConnection databaseConnection = new DatabaseConnection();
        List<EmployeeDepartmentDTO> employeeSalaryDepartment = new ArrayList<>();
        String sql = "SELECT d.department_name, e.employee_name, e.salary FROM employees e INNER JOIN departments d WHERE ON e.department_id = d.department_id;";

        try(Connection conn = databaseConnection.createDatabaseConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){

            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    String departmentName = rs.getString("department_name");
                    String employeeName = rs.getString("employee_name");
                    BigDecimal salary = rs.getBigDecimal("salary");

                    employeeSalaryDepartment.add(new EmployeeDepartmentDTO(departmentName, employeeName, salary));
                }
            }
        }
        catch (SQLException | IOException e) {
            System.err.println("Database operation Failed: " + e.getMessage());
        }
        return employeeSalaryDepartment;
    }
}
