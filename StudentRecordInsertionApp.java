package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class StudentRecordInsertionApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        String sql = "INSERT INTO students (student_name, email, department, marks) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = JdbcConfig.connect("student_db");
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int record = 1; record <= 5; record++) {
                System.out.println("\nEnter student " + record + " of 5:");
                statement.setString(1, readText("Student name: "));
                statement.setString(2, readText("Email: "));
                statement.setString(3, readText("Department: "));
                statement.setDouble(4, readDouble("Marks: "));

                int rows = statement.executeUpdate();
                if (rows == 1) {
                    System.out.println("Student record inserted successfully.");
                } else {
                    System.out.println("Student record was not inserted.");
                }
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Student insertion failed: " + exception.getMessage());
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This value cannot be empty.");
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
