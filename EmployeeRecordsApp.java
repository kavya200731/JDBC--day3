package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeRecordsApp {
    public static void main(String[] args) {
        String sql = "SELECT employee_id, employee_name, designation, department, salary "
                + "FROM employees ORDER BY employee_id";

        try (Connection connection = JdbcConfig.connect("company_db");
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            System.out.printf("%-12s %-24s %-20s %-20s %12s%n",
                    "ID", "Name", "Designation", "Department", "Salary");
            System.out.println("--------------------------------------------------------------------------------------");

            boolean found = false;
            while (results.next()) {
                found = true;
                System.out.printf("%-12d %-24s %-20s %-20s %12.2f%n",
                        results.getInt("employee_id"),
                        results.getString("employee_name"),
                        results.getString("designation"),
                        results.getString("department"),
                        results.getDouble("salary"));
            }
            if (!found) {
                System.out.println("No employee records found.");
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Could not retrieve employee records: " + exception.getMessage());
        }
    }
}
