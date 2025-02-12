package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.sql.*;

import db.connection.tester.DatabaseConnection;
import quiz.implementation.ViewPlayers;

class ViewPlayersTest {
    
    private ViewPlayers viewPlayers;

    @BeforeEach
    void setUp() {
        viewPlayers = new ViewPlayers();
    }

    @Test
    void testPlayerConstructor() {
        ViewPlayers.Player player = new ViewPlayers.Player(1, "Ram Thapa", "Intermediate", 95.5);
        
        assertEquals(1, player.id, "Player ID should be 1");
        assertEquals("Ram Thapa", player.username, "Player name should be Ram Thapa");
        assertEquals("Intermediate", player.level, "Player level should be Intermediate");
        assertEquals(95.5, player.overallScore, "Player score should be 95.5");
    }

    @Test
    @DisplayName("Test Database Connection")
    void testDatabaseConnection() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            assertNotNull(conn, "Database connection should not be null");
        } catch (SQLException e) {
            fail("Database connection failed: " + e.getMessage());
        }
    }

    @Test
    void testGetHighestScorerForDifficulty() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("DELETE FROM players");

            stmt.execute("INSERT INTO players (competitor_id, name, difficulty, total_score) VALUES (1, 'Ram Thapa', 'Easy', 95.5)");
            stmt.execute("INSERT INTO players (competitor_id, name, difficulty, total_score) VALUES (2, 'Sita Bhandari', 'Easy', 80.0)");

            ViewPlayers.Player highest = viewPlayers.getHighestScorerForDifficulty("Easy");

            assertNotNull(highest, "Highest scorer should not be null");
            assertEquals("Ram Thapa", highest.username, "Highest scorer should be Ram Thapa");
            assertEquals(95.5, highest.overallScore, "Ram Thapa should have the highest score of 95.5");

        } catch (SQLException e) {
            fail("Database operation failed: " + e.getMessage());
        }
    }

    @Test
    void testGenerateStatisticalReport() {
        assertDoesNotThrow(() -> viewPlayers.generateStatisticalReport(), 
                           "Statistical report generation should not throw an exception");
    }
}
