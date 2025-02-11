package quiz.implementation;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import db.connection.tester.DatabaseConnection;

public class ViewPlayers extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextArea playerDetailsTextArea;
    private JButton generateReportButton;

    public ViewPlayers() {
        setTitle("QuizUp - View Player's Reports");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        contentPane = new JPanel();
        contentPane.setLayout(new BorderLayout());
        contentPane.setBackground(new Color(25, 25, 25));
        setContentPane(contentPane);

        playerDetailsTextArea = new JTextArea();
        playerDetailsTextArea.setFont(new Font("Courier New", Font.PLAIN, 16));
        playerDetailsTextArea.setForeground(Color.WHITE);
        playerDetailsTextArea.setBackground(new Color(30, 30, 30));
        playerDetailsTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(playerDetailsTextArea);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        generateReportButton = new JButton("Generate Statistical Report");
        generateReportButton.setFont(new Font("Arial", Font.BOLD, 18));
        generateReportButton.setBackground(new Color(70, 130, 180));
        generateReportButton.setForeground(Color.WHITE);
        generateReportButton.setFocusPainted(false);
        generateReportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generateStatisticalReport();
            }
        });
        contentPane.add(generateReportButton, BorderLayout.SOUTH);

        loadPlayerDetails();
    }

    private void loadPlayerDetails() {
        StringBuilder reportBuilder = new StringBuilder();
        List<Player> players = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT competitor_id, name, difficulty, total_score FROM players ORDER BY total_score DESC")) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("competitor_id");
                String username = rs.getString("name");
                String difficulty = rs.getString("difficulty");
                double overallScore = rs.getDouble("total_score");

                String level = switch (difficulty.toLowerCase()) {
                    case "easy" -> "Beginner";
                    case "medium" -> "Intermediate";
                    case "hard" -> "Pro";
                    default -> "Unknown";
                };

                Player player = new Player(id, username, level, overallScore);
                players.add(player);

                reportBuilder.append(username).append("\n")
                        .append("Full Details for CompetitorID ").append(id).append(":\n")
                        .append("CompetitorID ").append(id).append(", name ").append(username).append(".\n")
                        .append(username).append(" is a ").append(level)
                        .append(" and received overall score of ").append(overallScore).append("\n\n");

                reportBuilder.append("Short Details for CompetitorID ").append(id).append(":\n")
                        .append("CN ").append(id).append(" (").append(username.charAt(0)).append("W)")
                        .append(" has an overall score of ").append(overallScore).append(".\n\n");
            }

            playerDetailsTextArea.setText(reportBuilder.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading player data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateStatisticalReport() {
        List<Player> players = new ArrayList<>();
        int totalCompetitors = 0;
        Player highestScorer = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT competitor_id, name, total_score FROM players ORDER BY total_score DESC")) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("competitor_id");
                String username = rs.getString("name");
                double overallScore = rs.getDouble("total_score");

                Player player = new Player(id, username, overallScore);
                players.add(player);
                totalCompetitors++;

                if (highestScorer == null || overallScore > highestScorer.overallScore) {
                    highestScorer = player;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating statistical report.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (highestScorer != null) {
            JOptionPane.showMessageDialog(this,
                    "Statistical Summary:\n" +
                            "• Total number of competitors: " + totalCompetitors + "\n" +
                            "• Competitor with the highest score: " + highestScorer.username + " with an overall score of " + highestScorer.overallScore,
                    "Statistical Report", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                ViewPlayers frame = new ViewPlayers();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static class Player {
        int id;
        String username;
        String level;
        double overallScore;

        public Player(int id, String username, String level, double overallScore) {
            this.id = id;
            this.username = username;
            this.level = level;
            this.overallScore = overallScore;
        }

        public Player(int id, String username, double overallScore) {
            this.id = id;
            this.username = username;
            this.overallScore = overallScore;
        }
    }
}
