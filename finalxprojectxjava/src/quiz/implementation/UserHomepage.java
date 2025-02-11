package quiz.implementation;

import java.awt.event.ActionListener;

import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

public class UserHomepage extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	public UserHomepage() {
		setTitle("QuizUp - User Dashboard");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		contentPane = new JPanel();
		contentPane.setLayout(new GridBagLayout());
		contentPane.setBackground(new Color(25, 25, 25));
		setContentPane(contentPane);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.anchor = GridBagConstraints.CENTER;

		String playerName = SessionManager.getPlayerName();

		JLabel welcomeLabel = new JLabel("Hi, " + playerName + "!");
		welcomeLabel.setFont(new Font("Courier New", Font.BOLD, 50));
		welcomeLabel.setForeground(Color.ORANGE);
		welcomeLabel.setBounds(0, 20, getWidth(), 50);
		contentPane.add(welcomeLabel, gbc);

		JButton leaderboardButton = new JButton("Leaderboard");
		leaderboardButton.setFont(new Font("Courier New", Font.BOLD, 25));
		leaderboardButton.setBackground(Color.ORANGE);
		leaderboardButton.setForeground(Color.BLACK);
		leaderboardButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 1;
		contentPane.add(leaderboardButton, gbc);

		JButton playQuizButton = new JButton("Play Quiz");
		playQuizButton.setFont(new Font("Courier New", Font.BOLD, 25));
		playQuizButton.setBackground(Color.GREEN);
		playQuizButton.setForeground(Color.BLACK);
		playQuizButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 2;
		contentPane.add(playQuizButton, gbc);

		JButton viewPlayersButton = new JButton("View Players Details");
		viewPlayersButton.setFont(new Font("Courier New", Font.BOLD, 25));
		viewPlayersButton.setBackground(Color.CYAN);
		viewPlayersButton.setForeground(Color.BLACK);
		viewPlayersButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 3;
		contentPane.add(viewPlayersButton, gbc);

		leaderboardButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Leaderboard leaderboardPage = new Leaderboard();
				leaderboardPage.setVisible(true);
				dispose();
			}
		});

		playQuizButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String instructions = """
						🏆 Quiz Instructions 🏆
						  What is this quiz about?
						- This quiz is all about Nepal! 
						- Questions will cover history, culture, literature, and more

						- The quiz consists of 20 questions.
						- Each correct answer gives you 20 points.
						- The difficulty level is based on what you chose during registration.
						- You can change your difficulty level before playing again.

						Good luck and have fun!
						""";

				// Show the message in a pop-up dialog
				JOptionPane.showMessageDialog(null, instructions, "Quiz Instructions", JOptionPane.INFORMATION_MESSAGE);

				// Now start the quiz
				PlayQuiz playQuizPage = new PlayQuiz();
				playQuizPage.setVisible(true);
				dispose();
			}
		});

		viewPlayersButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ViewPlayers viewPlayersPage = new ViewPlayers();
				viewPlayersPage.setVisible(true);
				dispose();
			}
		});

		setVisible(true);
	}

	public static void main(String[] args) {
		new UserHomepage();
	}
}
