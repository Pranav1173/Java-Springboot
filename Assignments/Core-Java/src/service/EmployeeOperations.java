package service;

import exception.DuplicateEmployeeException;
import exception.EmployeeNotFoundException;
import exception.InvalidEmployeeException;
import model.Employee;
import model.EmploymentStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface EmployeeOperations {
    void addEmployee(Employee employee) throws DuplicateEmployeeException, InvalidEmployeeException;
    Employee getEmployee(int id) throws EmployeeNotFoundException;
    List<Employee> getAllEmployees();
    List<Employee> getActiveEmployees();
    List<Employee> getEmployeesByDepartment(String department);
    void updateSalary(int id, double newSalary) throws EmployeeNotFoundException, InvalidEmployeeException;
    void updateStatus(int id, EmploymentStatus status) throws EmployeeNotFoundException, InvalidEmployeeException;
    void deleteEmployee(int id) throws EmployeeNotFoundException;
    List<Employee> sortBySalaryDescending();
    List<Employee> sortByName();
    List<Employee> sortByJoiningDate();
    List<Employee> getEmployeesAboveSalary(double threshold);
    List<Employee> getTopThreeActiveEarners();
    double getTotalActiveSalary();
    Map<String, DepartmentReport> getDepartmentReports();
    List<Employee> getEmployeesJoinedBetween(LocalDate start, LocalDate end) throws InvalidEmployeeException;
    Employee[] toEmployeeArray();
    int getEmployeeCount();
}
