package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ProductDeletionApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int productId = readInt("Product ID to delete: ");
        String deleteSql = "DELETE FROM products WHERE product_id = ?";
        String selectSql = "SELECT product_id, product_name, category, price, quantity "
                + "FROM products ORDER BY product_id";

        try (Connection connection = JdbcConfig.connect("inventory_db");
             PreparedStatement deleteStatement = connection.prepareStatement(deleteSql)) {
            deleteStatement.setInt(1, productId);
            int affectedRows = deleteStatement.executeUpdate();
            System.out.println("Rows affected: " + affectedRows);
            if (affectedRows == 0) {
                System.out.println("No product found with ID " + productId + ".");
            } else {
                System.out.println("Product deleted successfully.");
            }

            try (PreparedStatement selectStatement = connection.prepareStatement(selectSql);
                 ResultSet results = selectStatement.executeQuery()) {
                System.out.println("\nProducts remaining in inventory:");
                System.out.printf("%-12s %-24s %-20s %12s %10s%n",
                        "ID", "Name", "Category", "Price", "Quantity");
                System.out.println("--------------------------------------------------------------------------------");

                boolean found = false;
                while (results.next()) {
                    found = true;
                    System.out.printf("%-12d %-24s %-20s %12.2f %10d%n",
                            results.getInt("product_id"),
                            results.getString("product_name"),
                            results.getString("category"),
                            results.getDouble("price"),
                            results.getInt("quantity"));
                }
                if (!found) {
                    System.out.println("No products found.");
                }
            }
        } catch (IllegalStateException exception) {
            System.err.println(exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Product deletion or verification failed: "
                    + exception.getMessage());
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
