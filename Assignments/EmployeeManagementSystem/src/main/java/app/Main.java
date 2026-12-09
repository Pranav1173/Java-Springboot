package app;

import dao.DepartmentDAO;
import dao.EmployeeDAO;
import dto.DepartmentPayrollDTO;
import dto.EmployeeDepartmentDTO;
import model.Department;
import model.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        EmployeeDAO employeeDAO = new EmployeeDAO();
        DepartmentDAO departmentDAO = new DepartmentDAO();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                displayMenu();
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> addEmployee(scanner, employeeDAO);
                        case "2" -> getEmployeeById(scanner, employeeDAO);
                        case "3" -> displayAllEmployees(employeeDAO);
                        case "4" -> updateEmployeeSalary(scanner, employeeDAO);
                        case "5" -> deleteEmployee(scanner, employeeDAO);
                        case "6" -> displayAllDepartments(departmentDAO);
                        case "7" -> displayEmployeesByDepartment(scanner, departmentDAO);
                        case "8" -> displayEmployeeDepartmentDetails(employeeDAO);
                        case "9" -> displayDepartmentPayrollReport(departmentDAO);
                        case "0" -> {
                            running = false;
                            System.out.println("Exiting Employee Management System.");
                        }
                        default -> System.out.println("Invalid option. Please try again.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid numeric input. Please try again.");
                } catch (java.time.format.DateTimeParseException e) {
                    System.out.println("Invalid date. Use yyyy-MM-dd format.");
                }

                System.out.println();
            }
        }
    }

    private static void displayMenu() {
        System.out.println("========== Employee Management System ==========");
        System.out.println("1. Add employee");
        System.out.println("2. Find employee by ID");
        System.out.println("3. Display all employees");
        System.out.println("4. Update employee salary");
        System.out.println("5. Delete employee");
        System.out.println("6. Display all departments");
        System.out.println("7. Display employees by department ID");
        System.out.println("8. Display employee-department details");
        System.out.println("9. Display department payroll report");
        System.out.println("0. Exit");
        System.out.println("================================================");
    }

    private static void addEmployee(Scanner scanner, EmployeeDAO employeeDAO) {
        System.out.print("Employee name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Salary: ");
        BigDecimal salary = new BigDecimal(scanner.nextLine().trim());

        System.out.print("Department ID: ");
        int departmentId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Joining date (yyyy-MM-dd): ");
        LocalDate joiningDate = LocalDate.parse(scanner.nextLine().trim());

        Employee employee = new Employee(0, name, email, salary, departmentId, joiningDate);
        boolean inserted = employeeDAO.addEmployee(employee);
        System.out.println("Employee inserted: " + inserted);
    }

    private static void getEmployeeById(Scanner scanner, EmployeeDAO employeeDAO) {
        System.out.print("Enter employee ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Employee employee = employeeDAO.getEmployeeById(id);
        System.out.println(employee != null ? employee : "Employee not found.");
    }

    private static void displayAllEmployees(EmployeeDAO employeeDAO) {
        List<Employee> employees = employeeDAO.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        employees.forEach(System.out::println);
    }

    private static void updateEmployeeSalary(Scanner scanner, EmployeeDAO employeeDAO) {
        System.out.print("Enter employee ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter new salary: ");
        BigDecimal salary = new BigDecimal(scanner.nextLine().trim());

        boolean updated = employeeDAO.updateEmployeeSalary(id, salary);
        System.out.println("Salary updated: " + updated);
    }

    private static void deleteEmployee(Scanner scanner, EmployeeDAO employeeDAO) {
        System.out.print("Enter employee ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Are you sure you want to delete this employee? (y/N): ");
        String confirmation = scanner.nextLine().trim();
        if (!confirmation.equalsIgnoreCase("y")) {
            System.out.println("Delete cancelled.");
            return;
        }

        boolean deleted = employeeDAO.deleteEmployee(id);
        System.out.println("Employee deleted: " + deleted);
    }

    private static void displayAllDepartments(DepartmentDAO departmentDAO) {
        List<Department> departments = departmentDAO.getAllDepartments();
        if (departments.isEmpty()) {
            System.out.println("No departments found.");
            return;
        }
        departments.forEach(System.out::println);
    }

    private static void displayEmployeesByDepartment(Scanner scanner, DepartmentDAO departmentDAO) {
        System.out.print("Enter department ID: ");
        int departmentId = Integer.parseInt(scanner.nextLine().trim());

        List<Employee> employees = departmentDAO.getEmployeesByDepartmentId(departmentId);
        if (employees.isEmpty()) {
            System.out.println("No employees found for this department.");
            return;
        }
        employees.forEach(System.out::println);
    }

    private static void displayEmployeeDepartmentDetails(EmployeeDAO employeeDAO) {
        List<EmployeeDepartmentDTO> details = employeeDAO.getEmployeeDepartmentDetails();
        if (details.isEmpty()) {
            System.out.println("No employee-department records found.");
            return;
        }
        details.forEach(System.out::println);
    }

    private static void displayDepartmentPayrollReport(DepartmentDAO departmentDAO) {
        List<DepartmentPayrollDTO> report = departmentDAO.getDepartmentPayrollReport();
        if (report.isEmpty()) {
            System.out.println("No department payroll data found.");
            return;
        }
        report.forEach(System.out::println);
    }
}
