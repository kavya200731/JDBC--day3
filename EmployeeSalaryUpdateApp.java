package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class EmployeeSalaryUpdateApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int employeeId = readInt("Employee ID: ");
        double newSalary = readNonNegativeDouble("New salary: ");
        String sql = "UPDATE employees SET salary = ? WHERE employee_id = ?";

        try (Connection connection = JdbcConfig.connect("company_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, newSalary);
            statement.setInt(2, employeeId);

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 1) {
                System.out.println("Salary updated successfully.");
            } else if (affectedRows == 0) {
                if (employeeExists(connection, employeeId)) {
                    System.out.println("Salary is unchanged; no update was needed.");
                } else {
                    System.out.println("No employee found with ID " + employeeId + ".");
                }
            } else {
                System.out.println("Salary update affected " + affectedRows + " rows.");
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Salary update failed: " + exception.getMessage());
        }
    }

    private static boolean employeeExists(Connection connection, int employeeId) throws SQLException {
        String sql = "SELECT 1 FROM employees WHERE employee_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (Double.isFinite(value) && value >= 0) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // Use the same validation message for invalid text and negative values.
            }
            System.out.println("Salary must be a non-negative number.");
        }
    }
}
