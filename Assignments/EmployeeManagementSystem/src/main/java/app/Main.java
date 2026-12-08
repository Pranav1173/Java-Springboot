package app;


import dao.EmployeeDAO;
import model.Employee;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {


        BigDecimal salary = new BigDecimal("92000.00");

        Employee employee = new Employee(
                17,
                "Rahul Gupta Duplicate",
                "rahul.gupta@company.com",
                salary,
                2,
                LocalDate.of(2026, 12, 8)
        );

        EmployeeDAO employeeDAO = new EmployeeDAO();
        boolean inserted = employeeDAO.addEmployee(employee);

        System.out.println("Employee inserted: " + inserted);

        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter employee id: ");
        int id = scanner.nextInt();

        Employee employee1 = employeeDAO.getEmployeeById(id);
        System.out.println("Employee details: " + employee1);

        List<Employee> employees = employeeDAO.getAllEmployees();
        System.out.println("All employees: " + employees);

        System.out.println("Enter employee id of employee for which salary to be updated: ");
        int employeeId = scanner.nextInt();
        System.out.println("Enter Salary: ");
        BigDecimal salary1 = new BigDecimal(scanner.next());

        boolean salaryUpdated = employeeDAO.updateEmployeeSalary(employeeId, salary1);
        System.out.println("Salary updated: " + salaryUpdated);

        System.out.println("Enter employee id of employee for which record to be deleted: ");
        int employeeId2 = scanner.nextInt();

        boolean deleted = employeeDAO.deleteEmployee(employeeId2);
        System.out.println("Employee deleted: " + deleted);

        scanner.close();

    }
}