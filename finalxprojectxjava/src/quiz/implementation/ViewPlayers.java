package quiz.implementation;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import db.connection.tester.DatabaseConnection;

/**
 * This class represents the main frame for viewing players' reports in the
 * QuizUp application. It provides functionality to display detailed player
 * information and generate a statistical report.
 */

public class ViewPlayers extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	protected JButton backButton;
	private JButton generateReportButton;
	private JPanel buttonPanel;

	/**
	 * Constructs the ViewPlayers frame with necessary components. Initializes the
	 * UI components, sets up the layout, and loads player details from the
	 * database.
	 */

	public ViewPlayers() {
		setTitle("QuizUp - View Player's Reports");

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		contentPane = new JPanel();
		contentPane.setLayout(new BorderLayout());
		contentPane.setBackground(Color.BLACK);
		setContentPane(contentPane);

		backButton = new JButton("←");
		backButton.setFont(new Font("Arial", Font.BOLD, 18));
		backButton.setBackground(Color.decode("#D1006C"));
		backButton.setForeground(Color.WHITE);
		backButton.setFocusPainted(false);
		backButton.setBorderPainted(false);
		backButton.setPreferredSize(new Dimension(70, 20));

		backButton.addActionListener(e -> {
			dispose();
			new UserHomepage().setVisible(true);
		});

		JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		topPanel.setBackground(Color.WHITE);
		topPanel.add(backButton);

		contentPane.add(topPanel, BorderLayout.NORTH);

		buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
		buttonPanel.setBackground(Color.WHITE);

		generateReportButton = new JButton("Generate Statistical Report");
		generateReportButton.setFont(new Font("Arial", Font.BOLD, 18));
		generateReportButton.setBackground(new Color(80, 200, 120));
		generateReportButton.setForeground(Color.WHITE);
		generateReportButton.setFocusPainted(false);
		generateReportButton.setPreferredSize(new Dimension(300, 40));

		generateReportButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				generateStatisticalReport();
			}
		});

		buttonPanel.add(generateReportButton);
		contentPane.add(buttonPanel, BorderLayout.SOUTH);

		loadPlayerDetails();
	}

	/**
	 * Loads player details from the database and displays them in the
	 * playerDetailsTextArea. The details include the player's ID, name, difficulty
	 * level, and total score.
	 */

	private void loadPlayerDetails() {
		List<Player> players = new ArrayList<>();
		JPanel reportPanel = new JPanel();
		reportPanel.setLayout(new BoxLayout(reportPanel, BoxLayout.Y_AXIS)); // Use vertical BoxLayout for stacked cards
		reportPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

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

				JPanel playerReportCard = new JPanel();
				playerReportCard.setLayout(new BoxLayout(playerReportCard, BoxLayout.Y_AXIS));

				playerReportCard.setBackground(Color.WHITE);
				playerReportCard.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100), 1));

				playerReportCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));

				playerReportCard.setAlignmentX(Component.CENTER_ALIGNMENT);

				String detailedReport = String.format(
						"<html><pre>%s\nFull Details for CompetitorID %d:\nCompetitorID %d, name: %s.\n%s is a %s and received an overall score of %.2f\n</pre></html>",
						username, id, id, username, username, level, overallScore);

				String shortReport = String.format(
						"<html><pre>Short Details for CompetitorID %d:\n%s (%cW) has an overall score of %.2f.</pre></html>",
						id, username, username.charAt(0), overallScore);

				JLabel detailedLabel = new JLabel(detailedReport);
				detailedLabel.setForeground(Color.BLACK);
				detailedLabel.setFont(new Font("Courier New", Font.BOLD, 18));
				detailedLabel.setHorizontalAlignment(SwingConstants.CENTER);

				JLabel shortLabel = new JLabel(shortReport);
				shortLabel.setForeground(Color.BLACK);
				shortLabel.setFont(new Font("Arial", Font.BOLD, 14));
				shortLabel.setHorizontalAlignment(SwingConstants.CENTER);

				playerReportCard.add(detailedLabel);
				playerReportCard.add(shortLabel);

				reportPanel.add(playerReportCard);
			}

			JScrollPane scrollPane = new JScrollPane(reportPanel);
			scrollPane.setBackground(new Color(255, 255, 255));
			contentPane.add(scrollPane, BorderLayout.CENTER);

		} catch (SQLException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error loading player data.", "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Generates and displays a statistical report showing the highest score for
	 * each difficulty level (Easy, Medium, Hard), as well as the total number of
	 * competitors in the database.
	 */

	public void generateStatisticalReport() {
		Player highestEasy = getHighestScorerForDifficulty("Easy");
		Player highestMedium = getHighestScorerForDifficulty("Medium");
		Player highestHard = getHighestScorerForDifficulty("Hard");
		int totalCompetitors = 0;

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) AS count FROM players")) {

			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				totalCompetitors = rs.getInt("count");
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		String reportMessage = "Statistical Summary:\n" + "• Total number of competitors: " + totalCompetitors + "\n";

		if (highestEasy != null) {
			reportMessage += "• Highest score in Easy: " + highestEasy.username + " with " + highestEasy.overallScore
					+ "\n";
		} else {
			reportMessage += "• No competitors for Easy difficulty.\n";
		}

		if (highestMedium != null) {
			reportMessage += "• Highest score in Medium: " + highestMedium.username + " with "
					+ highestMedium.overallScore + "\n";
		} else {
			reportMessage += "• No competitors for Medium difficulty.\n";
		}

		if (highestHard != null) {
			reportMessage += "• Highest score in Hard: " + highestHard.username + " with " + highestHard.overallScore
					+ "\n";
		} else {
			reportMessage += "• No competitors for Hard difficulty.\n";
		}

		JOptionPane.showMessageDialog(this, reportMessage, "Statistical Report", JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Retrieves the highest scorer for a specific difficulty level from the
	 * database.
	 *
	 * @param difficulty The difficulty level (Easy, Medium, Hard).
	 * @return The Player with the highest score for the specified difficulty, or
	 *         null if no data exists for that level.
	 */

	public Player getHighestScorerForDifficulty(String difficulty) {
		Player highest = null;
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(
						"SELECT competitor_id, name, total_score FROM players WHERE difficulty = ? ORDER BY total_score DESC LIMIT 1")) {
			stmt.setString(1, difficulty);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				int id = rs.getInt("competitor_id");
				String username = rs.getString("name");
				double overallScore = rs.getDouble("total_score");
				highest = new Player(id, username, overallScore);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return highest;
	}

	/**
	 * The main method to launch the ViewPlayers frame.
	 *
	 * @param args Command-line arguments.
	 *
	 *             public static void main(String[] args) {
	 *             EventQueue.invokeLater(() -> { try { ViewPlayers frame = new
	 *             ViewPlayers(); frame.setVisible(true); } catch (Exception e) {
	 *             e.printStackTrace(); } }); }
	 * 
	 *             /** The Player class represents a player with information about
	 *             their ID, username, difficulty level, and overall score.
	 */
	public static class Player {
		public int id;
		public String username;
		public String level;
		public double overallScore;

		/**
		 * Constructor to create a player with full details.
		 *
		 * @param id           The competitor ID.
		 * @param username     The player's username.
		 * @param level        The player's difficulty level (Beginner, Intermediate,
		 *                     Pro).
		 * @param overallScore The player's overall score.
		 */

		public Player(int id, String username, String level, double overallScore) {
			this.id = id;
			this.username = username;
			this.level = level;
			this.overallScore = overallScore;
		}

		/**
		 * Constructor to create a player with limited details (used for statistical
		 * reports).
		 *
		 * @param id           The competitor ID.
		 * @param username     The player's username.
		 * @param overallScore The player's overall score.
		 */

		public Player(int id, String username, double overallScore) {
			this.id = id;
			this.username = username;
			this.overallScore = overallScore;
		}
	}

//	public static void main(String[] args) {
//		new ViewPlayers();
//	}
}
