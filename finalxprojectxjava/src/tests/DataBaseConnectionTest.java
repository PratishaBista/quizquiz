package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import db.connection.tester.DatabaseConnection;

class DatabaseConnectionTest {

	@Test
	void testDatabaseConnectionIsSuccessful() {
		try (Connection conn = DatabaseConnection.getConnection()) {
			assertNotNull(conn, "Connection should not be null");
			assertFalse(conn.isClosed(), "Connection should be open");
		} catch (SQLException e) {
			fail("Database connection failed: " + e.getMessage());
		}
	}
}
