package quiz.implementation;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList;
import db.connection.tester.DatabaseConnection;

/**
 * The {@code Leaderboard} class represents the leaderboard window of the QuizUp
 * application. It displays players' scores categorized by difficulty level. The
 * data is fetched from a database and presented in a GUI using Swing
 * components.
 */
public class Leaderboard extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Constructs the Leaderboard frame, setting up the UI layout and loading the
	 * leaderboard data.
	 */

	public Leaderboard() {
		setTitle("QuizUp - Leaderboard");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		JPanel mainPanel = new JPanel(new BorderLayout());
		mainPanel.setBackground(Color.WHITE);
		setContentPane(mainPanel);

		JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		topPanel.setBackground(Color.WHITE);

		JButton backButton = new JButton("←");
		backButton.setFont(new Font("Arial", Font.BOLD, 18));
		backButton.setBackground(Color.decode("#D1006C"));
		backButton.setForeground(Color.WHITE);
		backButton.setFocusPainted(false);
		backButton.setBorderPainted(false);
		backButton.setPreferredSize(new Dimension(70, 30));
		backButton.addActionListener(e -> {
			dispose();
			new UserHomepage().setVisible(true);
		});

		topPanel.add(backButton);
		mainPanel.add(topPanel, BorderLayout.NORTH);

		contentPane = new JPanel(new GridBagLayout());
		contentPane.setBackground(Color.WHITE);
		mainPanel.add(contentPane, BorderLayout.CENTER);

		loadLeaderboard();
	}

	/**
	 * Loads leaderboard data from the database and organizes it by difficulty
	 * level. Data is stored in a {@code Map} with difficulty levels as keys and a
	 * list of player scores as values.
	 */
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

				leaderboardData.computeIfAbsent(difficulty, k -> new ArrayList<>())
						.add(new PlayerScore(username, totalScore));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error loading leaderboard data.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		displayLeaderboard(leaderboardData);
	}

	/**
	 * Displays the leaderboard data on the GUI, grouping scores by difficulty
	 * levels.
	 * 
	 * @param leaderboardData A map containing difficulty levels as keys and lists
	 *                        of player scores as values.
	 */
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
			difficultyLabel.setFont(new Font("Courier New", Font.BOLD, 25));
			difficultyLabel.setForeground(Color.BLACK);
			contentPane.add(difficultyLabel, gbc);
			gbc.gridy++;

			for (PlayerScore player : scores) {
				JLabel playerLabel = new JLabel(player.username + " - " + player.totalScore);
				playerLabel.setFont(new Font("Courier New", Font.PLAIN, 18));
				playerLabel.setForeground(Color.BLACK);
				contentPane.add(playerLabel, gbc);
				gbc.gridy++;
			}

			gbc.gridy++;
		}
	}

	/**
	 * Launches the leaderboard UI.
	 * 
	 * @param args Command-line arguments (not used).
	 */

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

	/**
	 * The {@code PlayerScore} class represents a player's score entry in the
	 * leaderboard.
	 */

	private static class PlayerScore {
		String username;
		int totalScore;

		/**
		 * Constructs a {@code PlayerScore} object with a username and total score.
		 * 
		 * @param username   The player's username.
		 * @param totalScore The player's total score.
		 */

		public PlayerScore(String username, int totalScore) {
			this.username = username;
			this.totalScore = totalScore;
		}
	}
}
