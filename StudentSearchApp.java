package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class StudentSearchApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int studentId = readInt("Student ID to search: ");
        String sql = "SELECT student_id, student_name, email, department, marks "
                + "FROM students WHERE student_id = ?";

        try (Connection connection = JdbcConfig.connect("student_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    System.out.println("\nStudent details");
                    System.out.println("ID: " + result.getInt("student_id"));
                    System.out.println("Name: " + result.getString("student_name"));
                    System.out.println("Email: " + result.getString("email"));
                    System.out.println("Department: " + result.getString("department"));
                    System.out.println("Marks: " + result.getDouble("marks"));
                } else {
                    System.out.println("No student found with ID " + studentId + ".");
                }
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Student search failed: " + exception.getMessage());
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
}
