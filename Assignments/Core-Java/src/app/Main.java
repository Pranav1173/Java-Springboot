package app;

import exception.DuplicateEmployeeException;
import exception.EmployeeNotFoundException;
import exception.InvalidEmployeeException;
import model.Employee;
import model.EmploymentStatus;
import service.DepartmentReport;
import service.EmployeeOperations;
import service.EmployeeService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        EmployeeOperations service = new EmployeeService();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                System.out.print("Choose an option: ");
                String choiceText = scanner.nextLine().trim();

                try {
                    int choice = Integer.parseInt(choiceText);
                    switch (choice) {
                        case 1 -> addEmployee(scanner, service);
                        case 2 -> searchEmployee(scanner, service);
                        case 3 -> printEmployees(service.getAllEmployees());
                        case 4 -> filterDepartment(scanner, service);
                        case 5 -> updateEmployee(scanner, service);
                        case 6 -> deleteEmployee(scanner, service);
                        case 7 -> salaryReports(scanner, service);
                        case 8 -> departmentReports(service);
                        case 9 -> dateReport(scanner, service);
                        case 10 -> {
                            running = false;
                            System.out.println("Goodbye.");
                        }
                        default -> System.out.println("Choose a number from 1 to 10.");
                    }
                } catch (NumberFormatException | DateTimeParseException ex) {
                    System.out.println("Invalid input format. Please check the value and try again.");
                } catch (DuplicateEmployeeException | EmployeeNotFoundException | InvalidEmployeeException ex) {
                    System.out.println("Operation failed: " + ex.getMessage());
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid value: " + ex.getMessage());
                }
                System.out.println();
            }
        }
    }

    private static void printMenu() {
        System.out.println("========================================");
        System.out.println("Employee Management System");
        System.out.println("1. Add employee");
        System.out.println("2. Search by ID");
        System.out.println("3. List all employees");
        System.out.println("4. Filter by department");
        System.out.println("5. Update salary or status");
        System.out.println("6. Remove employee");
        System.out.println("7. Salary reports");
        System.out.println("8. Department reports");
        System.out.println("9. Search by joining-date range");
        System.out.println("10. Exit");
        System.out.println("========================================");
    }

    private static void addEmployee(Scanner sc, EmployeeOperations service)
            throws DuplicateEmployeeException, InvalidEmployeeException {
        int id = readInt(sc, "Employee ID: ");
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Department: ");
        String department = sc.nextLine().trim();
        System.out.print("Role: ");
        String role = sc.nextLine().trim();
        double salary = readDouble(sc, "Salary: ");
        LocalDate joiningDate = readDate(sc, "Joining date (YYYY-MM-DD): ");
        EmploymentStatus status = readStatus(sc, "Status (ACTIVE/INACTIVE): ");

        Employee employee = new Employee(id, name, department, role, salary, joiningDate, status);
        service.addEmployee(employee);
        System.out.println("Employee added successfully.");
    }

    private static void searchEmployee(Scanner sc, EmployeeOperations service) throws EmployeeNotFoundException {
        int id = readInt(sc, "Employee ID: ");
        System.out.println(service.getEmployee(id));
    }

    private static void filterDepartment(Scanner sc, EmployeeOperations service) {
        System.out.print("Department: ");
        String department = sc.nextLine().trim();
        printEmployees(service.getEmployeesByDepartment(department));
    }

    private static void updateEmployee(Scanner sc, EmployeeOperations service)
            throws EmployeeNotFoundException, InvalidEmployeeException {
        int id = readInt(sc, "Employee ID: ");
        System.out.println("1. Update salary");
        System.out.println("2. Update employment status");
        int choice = readInt(sc, "Choose update: ");
        if (choice == 1) {
            service.updateSalary(id, readDouble(sc, "New salary: "));
        } else if (choice == 2) {
            service.updateStatus(id, readStatus(sc, "New status (ACTIVE/INACTIVE): "));
        } else {
            System.out.println("Unknown update option.");
            return;
        }
        System.out.println("Employee updated: " + service.getEmployee(id));
    }

    private static void deleteEmployee(Scanner sc, EmployeeOperations service) throws EmployeeNotFoundException {
        int id = readInt(sc, "Employee ID: ");
        service.deleteEmployee(id);
        System.out.println("Employee removed successfully.");
    }

    private static void salaryReports(Scanner sc, EmployeeOperations service) throws InvalidEmployeeException {
        System.out.println("1. Employees above a salary threshold");
        System.out.println("2. Top three active earners");
        System.out.println("3. Total monthly salary of active employees");
        System.out.println("4. Sort all by salary (descending)");
        System.out.println("5. Sort all by name");
        System.out.println("6. Sort all by joining date");
        int choice = readInt(sc, "Choose report: ");
        switch (choice) {
            case 1 -> printEmployees(service.getEmployeesAboveSalary(readDouble(sc, "Salary threshold: ")));
            case 2 -> printEmployees(service.getTopThreeActiveEarners());
            case 3 -> System.out.printf("Total active monthly salary: %.2f%n", service.getTotalActiveSalary());
            case 4 -> printEmployees(service.sortBySalaryDescending());
            case 5 -> printEmployees(service.sortByName());
            case 6 -> printEmployees(service.sortByJoiningDate());
            default -> System.out.println("Unknown report option.");
        }
    }

    private static void departmentReports(EmployeeOperations service) {
        Map<String, DepartmentReport> reports = service.getDepartmentReports();
        if (reports.isEmpty()) {
            System.out.println("No employees available for department reports.");
            return;
        }
        reports.forEach((department, report) ->
                System.out.println(department + " -> " + report));
    }

    private static void dateReport(Scanner sc, EmployeeOperations service) throws InvalidEmployeeException {
        LocalDate start = readDate(sc, "Start date (YYYY-MM-DD): ");
        LocalDate end = readDate(sc, "End date (YYYY-MM-DD): ");
        printEmployees(service.getEmployeesJoinedBetween(start, end));
    }

    private static void printEmployees(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("No matching employees.");
            return;
        }
        employees.forEach(System.out::println); // Method reference
    }

    private static int readInt(Scanner sc, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(sc.nextLine().trim());
    }

    private static double readDouble(Scanner sc, String prompt) {
        System.out.print(prompt);
        return Double.parseDouble(sc.nextLine().trim());
    }

    private static LocalDate readDate(Scanner sc, String prompt) {
        System.out.print(prompt);
        return LocalDate.parse(sc.nextLine().trim());
    }

    private static EmploymentStatus readStatus(Scanner sc, String prompt) {
        System.out.print(prompt);
        return EmploymentStatus.valueOf(sc.nextLine().trim().toUpperCase());
    }
}
