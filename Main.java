import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    // These database credentials and URL must be correct for your setup.
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/dothraki";
    private static final String USER = "root";
    private static final String PASS = "wicked";

    private Connection connection;
    private Scanner scanner;

    public Main() {
        try {
            Class.forName(JDBC_DRIVER);
            System.out.println("Connecting to database...");
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("Connected to database successfully!");
            scanner = new Scanner(System.in);
        } catch (SQLException se) {
            se.printStackTrace();
            System.err.println("Database connection failed. Check your DB_URL, USER, PASS, and ensure MySQL is running.");
            // Exiting the application on a critical failure
            System.exit(1); 
        } catch (ClassNotFoundException cnfe) {
            cnfe.printStackTrace();
            System.err.println("JDBC Driver not found. Make sure mysql-connector-j-x.x.x.jar is in your classpath.");
            // Exiting the application on a critical failure
            System.exit(1);
        }
    }

    public void start() {
        if (connection == null) {
            System.err.println("Application cannot start without a database connection.");
            return;
        }

        int choice;
        do {
            displayMenu();
            System.out.print("Enter your choice: ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
            } else {
                choice = -1;
            }
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addProduct();
                    break;
                case 2:
                    viewAllProducts();
                    break;
                case 3:
                    updateProduct();
                    break;
                case 4:
                    deleteProduct();
                    break;
                case 5:
                    System.out.println("Exiting Inventory Application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            System.out.println("\n------------------------------------\n");
        } while (choice != 5);

        closeResources();
    }

    private void displayMenu() {
        System.out.println("--- Simple Inventory Application ---");
        System.out.println("1. Add Product");
        System.out.println("2. View All Products");
        System.out.println("3. Update Product Type/Price");
        System.out.println("4. Delete Product");
        System.out.println("5. Exit");
    }

    // CREATE
    private void addProduct() {
        System.out.println("\n--- Adding New Product ---");
        try {
            System.out.print("Enter gun name: ");
            String name = scanner.nextLine();

            System.out.print("Enter gun type: ");
            String type = scanner.nextLine();

            System.out.print("Enter gun price: ");
            double price = scanner.nextDouble();
            scanner.nextLine();

            System.out.print("Enter kill ranges: ");
            String ranges = scanner.nextLine();
            
            // Corrected SQL to match the table's column names
            String sql = "INSERT INTO products (Gun_Name, Gun_Type, Gun_Price, Gun_kill_Range) VALUES (?, ?, ?, ?)";
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                // Corrected variable names to use the ones read from the scanner
                pstmt.setString(1, name);
                pstmt.setString(2, type);
                pstmt.setDouble(3, price);
                pstmt.setString(4, ranges);

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    System.out.println("Product '" + name + "' added successfully.");
                } else {
                    System.out.println("Failed to add product.");
                }
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    // READ
    private void viewAllProducts() {
        System.out.println("\n--- All Products in Inventory ---");
        // Corrected SQL to match the table's column names
        String sql = "SELECT Id, Gun_Name, Gun_Type, Gun_Price, Gun_kill_Range FROM products";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (!rs.isBeforeFirst()) {
                System.out.println("No products found in inventory.");
                return;
            }

            while (rs.next()) {
                // Corrected ResultSet getters to match the table's column names
                int id = rs.getInt("Id");
                String name = rs.getString("Gun_Name");
                String type = rs.getString("Gun_Type");
                double price = rs.getDouble("Gun_Price");
                String ranges = rs.getString("Gun_kill_Range");

                System.out.printf("ID: %d, Name: %s, Type: %s, Price: %.2f, Ranges: %s%n", id, name, type, price, ranges);
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    // UPDATE
    private void updateProduct() {
        System.out.println("\n--- Update Product ---");
        try {
            System.out.print("Enter product ID to update: ");
            int id = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Enter new gun type: ");
            String newType = scanner.nextLine();

            System.out.print("Enter new gun price: ");
            double newPrice = scanner.nextDouble();
            scanner.nextLine();

            // Corrected SQL to match the table's column names
            String sql = "UPDATE products SET Gun_Type = ?, Gun_Price = ? WHERE Id = ?";
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, newType);
                pstmt.setDouble(2, newPrice);
                pstmt.setInt(3, id);

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    System.out.println("Product with ID " + id + " updated successfully.");
                } else {
                    System.out.println("No product found with ID " + id + " to update.");
                }
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    // DELETE
    private void deleteProduct() {
        System.out.println("\n--- Delete Product ---");
        System.out.print("Enter product ID to delete: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        // Corrected SQL to match the table's column name
        String sql = "DELETE FROM products WHERE Id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Product with ID " + id + " deleted successfully.");
            } else {
                System.out.println("No product found with ID " + id + " to delete.");
            }
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    // Method to close resources
    private void closeResources() {
        try {
            if (scanner != null) scanner.close();
            if (connection != null) connection.close();
            System.out.println("Resources closed successfully.");
        } catch (SQLException se) {
            se.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }
}
