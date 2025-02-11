package quiz.implementation;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList;
import db.connection.tester.DatabaseConnection;

public class Leaderboard extends JFrame {
    
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public Leaderboard() {
        setTitle("QuizUp - Leaderboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        contentPane = new JPanel();
        contentPane.setLayout(new GridBagLayout());
        contentPane.setBackground(new Color(25, 25, 25));
        setContentPane(contentPane);

        loadLeaderboard();
    }

    private void loadLeaderboard() {
        Map<String, List<PlayerScore>> leaderboardData = new HashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT name, total_score, difficulty FROM players ORDER BY difficulty, total_score DESC")) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String username = rs.getString("name");
                int totalScore = rs.getInt("total_score");
                String difficulty = rs.getString("difficulty");

                leaderboardData
                        .computeIfAbsent(difficulty, k -> new ArrayList<>())
                        .add(new PlayerScore(username, totalScore));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading leaderboard data.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        displayLeaderboard(leaderboardData);
    }

    private void displayLeaderboard(Map<String, List<PlayerScore>> leaderboardData) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = 0;

        for (Map.Entry<String, List<PlayerScore>> entry : leaderboardData.entrySet()) {
            String difficulty = entry.getKey();
            List<PlayerScore> scores = entry.getValue();

            JLabel difficultyLabel = new JLabel(difficulty + " Mode Leaderboard");
            difficultyLabel.setFont(new Font("Courier New", Font.BOLD, 20));
            difficultyLabel.setForeground(Color.WHITE);
            contentPane.add(difficultyLabel, gbc);
            gbc.gridy++;

            for (PlayerScore player : scores) {
                JLabel playerLabel = new JLabel(player.username + " - " + player.totalScore);
                playerLabel.setFont(new Font("Courier New", Font.PLAIN, 18));
                playerLabel.setForeground(Color.LIGHT_GRAY);
                contentPane.add(playerLabel, gbc);
                gbc.gridy++;
            }

            gbc.gridy++; 
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Leaderboard frame = new Leaderboard();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static class PlayerScore {
        String username;
        int totalScore;

        public PlayerScore(String username, int totalScore) {
            this.username = username;
            this.totalScore = totalScore;
        }
    }
}
