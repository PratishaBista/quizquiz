package db.connection.tester;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * The DatabaseConnection class provides utility methods to establish a connection to a MySQL database.
 * It contains a static method to retrieve a database connection and a main method to test the connection.
 * <p>
 * This class is used to connect to the MySQL database 'hck' using the JDBC protocol with the provided 
 * database URL, username, and password.
 * </p>
 */

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hck";
    private static final String USER = "root";
    private static final String PASSWORD = "bista123";
    /**
     * Establishes a connection to the MySQL database using the provided URL, username, and password.
     *
     * @return a {@link Connection} object representing the database connection.
     * @throws SQLException if there is an error while establishing the connection.
     */
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Connection successful!");
            }
        } catch (SQLException e) {
            System.out.println("Connection failed!");
            e.printStackTrace();
        }
    }
}

