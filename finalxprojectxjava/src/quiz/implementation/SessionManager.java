package quiz.implementation;

import db.connection.tester.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SessionManager {
    private static String playerName;
    private static String difficulty;
    private static int totalScore;

    private static final String SELECT_SCORE_QUERY = "SELECT total_score FROM players WHERE name = ? AND difficulty = ?";
    private static final String UPDATE_SCORE_QUERY = "UPDATE players SET total_score = ? WHERE name = ? AND difficulty = ?";

    public static void setCurrentPlayer(String name, String diff, int score) {
        if (name == null || name.trim().isEmpty() || diff == null || diff.trim().isEmpty()) {
            System.out.println("Invalid player name or difficulty.");
            return;
        }

        playerName = name;
        difficulty = diff;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_SCORE_QUERY)) {
            stmt.setString(1, name);
            stmt.setString(2, diff);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                totalScore = rs.getInt("total_score");  // Load score from database
                System.out.println("Loaded score from DB: " + totalScore);
            } else {
                totalScore = score; // Default to provided score (usually 0)
            }
        } catch (Exception e) {
            // Log error here (use a logger if in production)
            e.printStackTrace();
            totalScore = 0; // Fallback if database connection fails
        }
    }

    // Get player name (nickname)
    public static String getPlayerName() {
        return playerName;
    }

    // Get difficulty level
    public static String getDifficulty() {
        return difficulty;
    }

    // Get total score
    public static int getTotalScore() {
        return totalScore;
    }

    // Update total score in session and save it to the database
    public static void setTotalScore(int score) {
        if (score < 0) {
            System.out.println("Invalid score value.");
            return;
        }

        totalScore = score;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SCORE_QUERY)) {
            stmt.setInt(1, totalScore);
            stmt.setString(2, playerName);
            stmt.setString(3, difficulty);
            stmt.executeUpdate();

            System.out.println("Updated score in DB: " + totalScore);
        } catch (Exception e) {
            // Log error here (use a logger if in production)
            e.printStackTrace();
        }
    }
    
    // New method to clear session data (in case of log-out or reset)
    public static void clearSession() {
        playerName = null;
        difficulty = null;
        totalScore = 0;
    }
}
