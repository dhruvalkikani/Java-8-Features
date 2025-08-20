import java.util.*;
import java.util.stream.Collectors;
import java.util.function.Function;

// Employee class
class Employee {
    private int id;
    private String name;
    private String department;
    private double salary;

    public Employee(int id, String name, String department, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getSalary() { return salary; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public String toString() {
        return name + " (ID: " + id + ", Dept: " + department + ", Salary: $" + String.format("%.0f", salary) + ")";
    }
}

// Custom Functional Interface
@FunctionalInterface
interface BonusCalculator {
    double calculate(double salary);
}

public class EmployeeStreamOperations {
    public static void main(String[] args) {
        // Sample data
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Alice", "IT", 60000),
                new Employee(2, "Bob", "Finance", 45000),
                new Employee(3, "Charlie", "IT", 70000),
                new Employee(4, "David", "HR", 40000),
                new Employee(5, "Eva", "Finance", 80000)
        );

        System.out.println("=== Java 8 Streams Operations Demo ===\n");

        // 1. Filter Employees with salary > 50,000
        System.out.println("1. Employees with salary > 50,000:");
        List<Employee> highSalaryEmployees = employees.stream()
                .filter(emp -> emp.getSalary() > 50000)
                .collect(Collectors.toList());

        String highSalaryNames = highSalaryEmployees.stream()
                .map(Employee::getName)
                .collect(Collectors.joining(", "));
        System.out.println("   → " + highSalaryNames);
        System.out.println("   Details: " + highSalaryEmployees + "\n");

        // 2. Map Transformation - Names in uppercase
        System.out.println("2. Names in uppercase:");
        List<String> uppercaseNames = employees.stream()
                .map(Employee::getName)  // Method reference
                .map(String::toUpperCase)  // Method reference
                .collect(Collectors.toList());
        System.out.println("   → " + uppercaseNames + "\n");

        // 3. Grouping by department
        System.out.println("3. Grouped by department:");
        Map<String, List<Employee>> groupedByDept = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment));

        groupedByDept.forEach((dept, empList) -> {
            String names = empList.stream()
                    .map(Employee::getName)
                    .collect(Collectors.joining(", "));
            System.out.println("   " + dept + " = [" + names + "]");
        });
        System.out.println();

        // 4. Sorting by salary (descending)
        System.out.println("4. Sorted by salary (descending):");
        List<Employee> sortedBySalary = employees.stream()
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                .collect(Collectors.toList());

        String sortedNames = sortedBySalary.stream()
                .map(Employee::getName)
                .collect(Collectors.joining(", "));
        System.out.println("   → " + sortedNames);
        System.out.println("   Details: " + sortedBySalary + "\n");

        // 5. Aggregation - Average salary
        System.out.println("5. Average salary:");
        double averageSalary = employees.stream()
                .collect(Collectors.averagingDouble(Employee::getSalary));
        System.out.println("   → $" + String.format("%.0f", averageSalary) + "\n");

        // Alternative way using mapToDouble
        OptionalDouble avgSalaryOptional = employees.stream()
                .mapToDouble(Employee::getSalary)
                .average();
        System.out.println("   Alternative calculation: $" +
                String.format("%.0f", avgSalaryOptional.orElse(0.0)) + "\n");

        // 6. Optional - Safely get first employee
        System.out.println("6. First employee (using Optional):");
        Optional<Employee> firstEmployee = employees.stream()
                .findFirst();

        firstEmployee.ifPresentOrElse(
                emp -> System.out.println("   → " + emp.getName() + " " + emp),
                () -> System.out.println("   → No employees found")
        );
        System.out.println();

        // 7. Custom Functional Interface - Bonus Calculator
        System.out.println("7. Bonus salaries (10% bonus using custom functional interface):");
        BonusCalculator bonusCalculator = salary -> salary * 1.10;  // Lambda expression

        employees.stream()
                .forEach(emp -> {
                    double newSalary = bonusCalculator.calculate(emp.getSalary());
                    System.out.println("   " + emp.getName() + ": $" +
                            String.format("%.0f", emp.getSalary()) + " → $" +
                            String.format("%.0f", newSalary) + " (+10%)");
                });
        System.out.println();

        // 8. Additional Advanced Operations
        System.out.println("8. Additional Advanced Stream Operations:");

        // Find highest paid employee
        Optional<Employee> highestPaid = employees.stream()
                .max(Comparator.comparingDouble(Employee::getSalary));
        highestPaid.ifPresent(emp ->
                System.out.println("   Highest paid: " + emp.getName() + " - $" + String.format("%.0f", emp.getSalary())));

        // Count employees by department
        Map<String, Long> deptCount = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));
        System.out.println("   Employee count by department: " + deptCount);

        // Total salary expense
        double totalSalary = employees.stream()
                .mapToDouble(Employee::getSalary)
                .sum();
        System.out.println("   Total salary expense: $" + String.format("%.0f", totalSalary));

        // Department with highest average salary
        Map<String, Double> avgSalaryByDept = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment,
                        Collectors.averagingDouble(Employee::getSalary)));

        Optional<Map.Entry<String, Double>> highestAvgDept = avgSalaryByDept.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        highestAvgDept.ifPresent(entry ->
                System.out.println("   Department with highest avg salary: " + entry.getKey() +
                        " ($" + String.format("%.0f", entry.getValue()) + ")"));
    }
}
