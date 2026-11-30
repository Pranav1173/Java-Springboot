package service;

import exception.DuplicateEmployeeException;
import exception.EmployeeNotFoundException;
import exception.InvalidEmployeeException;
import model.Employee;
import model.EmploymentStatus;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class EmployeeService implements EmployeeOperations {
    private final Map<Integer, Employee> employees = new HashMap<>();

    @Override
    public void addEmployee(Employee employee) throws DuplicateEmployeeException, InvalidEmployeeException {
        if (employee == null) throw new InvalidEmployeeException("Employee cannot be null.");
        if (employees.containsKey(employee.getId())) {
            throw new DuplicateEmployeeException("Employee ID " + employee.getId() + " already exists.");
        }
        employees.put(employee.getId(), employee);
    }

    @Override
    public Employee getEmployee(int id) throws EmployeeNotFoundException {
        Employee employee = employees.get(id);
        if (employee == null) throw new EmployeeNotFoundException("No employee found with ID " + id + ".");
        return employee;
    }

    @Override
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    @Override
    public List<Employee> getActiveEmployees() {
        return employees.values().stream()
                .filter(e -> e.getStatus() == EmploymentStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> getEmployeesByDepartment(String department) {
        if (department == null) return List.of();
        return employees.values().stream()
                .filter(e -> e.getDepartment().equalsIgnoreCase(department.trim()))
                .collect(Collectors.toList());
    }

    @Override
    public void updateSalary(int id, double newSalary) throws EmployeeNotFoundException, InvalidEmployeeException {
        getEmployee(id).updateSalary(newSalary);
    }

    @Override
    public void updateStatus(int id, EmploymentStatus status) throws EmployeeNotFoundException, InvalidEmployeeException {
        getEmployee(id).updateStatus(status);
    }

    @Override
    public void deleteEmployee(int id) throws EmployeeNotFoundException {
        if (employees.remove(id) == null) {
            throw new EmployeeNotFoundException("Cannot remove: no employee found with ID " + id + ".");
        }
    }

    @Override
    public List<Employee> sortBySalaryDescending() {
        return employees.values().stream()
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed()
                        .thenComparingInt(Employee::getId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> sortByName() {
        return employees.values().stream()
                .sorted(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparingInt(Employee::getId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> sortByJoiningDate() {
        return employees.values().stream()
                .sorted(Comparator.comparing(Employee::getJoiningDate)
                        .thenComparingInt(Employee::getId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> getEmployeesAboveSalary(double threshold) {
        return employees.values().stream()
                .filter(e -> e.getSalary() > threshold)
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> getTopThreeActiveEarners() {
        return employees.values().stream()
                .filter(e -> e.getStatus() == EmploymentStatus.ACTIVE)
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed()
                        .thenComparingInt(Employee::getId))
                .limit(3)
                .collect(Collectors.toList());
    }

    @Override
    public double getTotalActiveSalary() {
        return employees.values().stream()
                .filter(e -> e.getStatus() == EmploymentStatus.ACTIVE)
                .mapToDouble(Employee::getSalary)
                .sum();
    }

    @Override
    public Map<String, DepartmentReport> getDepartmentReports() {
        Map<String, List<Employee>> groups = employees.values().stream()
                .collect(Collectors.groupingBy(Employee::getDepartment));

        Map<String, DepartmentReport> reports = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        groups.forEach((department, members) -> {
            double average = members.stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
            Employee highestPaid = members.stream()
                    .max(Comparator.comparingDouble(Employee::getSalary)
                            .thenComparingInt(e -> -e.getId()))
                    .orElseThrow();
            reports.put(department, new DepartmentReport(members.size(), average, highestPaid));
        });
        return Collections.unmodifiableMap(reports);
    }

    @Override
    public List<Employee> getEmployeesJoinedBetween(LocalDate start, LocalDate end) throws InvalidEmployeeException {
        if (start == null || end == null) {
            throw new InvalidEmployeeException("Start and end dates are required.");
        }
        if (start.isAfter(end)) {
            throw new InvalidEmployeeException("Start date must not be after end date.");
        }
        return employees.values().stream()
                .filter(e -> !e.getJoiningDate().isBefore(start) && !e.getJoiningDate().isAfter(end))
                .sorted(Comparator.comparing(Employee::getJoiningDate))
                .collect(Collectors.toList());
    }

    @Override
    public Employee[] toEmployeeArray() {
        return employees.values().toArray(new Employee[0]);
    }

    @Override
    public int getEmployeeCount() {
        return employees.size();
    }
}
