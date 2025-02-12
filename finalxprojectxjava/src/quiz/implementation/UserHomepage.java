package quiz.implementation;

import java.awt.event.ActionListener;

import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

import user.manager.RegisterUser;

/**
 * UserHomepage class represents the main user dashboard of the QuizUp application.
 * It provides various buttons for navigation to different sections like leaderboard, 
 * playing quiz, viewing player details, and logging out.
 * This class creates and displays the main user interface (UI) for the user to interact with.
 * 
 * The UI includes the following components:
 * - A welcome message displaying the player's name.
 * - Buttons to navigate to leaderboard, play quiz, view players' details, and logout.
 * - Logout functionality prompts the user for confirmation before proceeding.
 * 
 * The layout is organized using GridBagLayout for flexible placement of components.
 * 
 * @see RegisterUser
 * @see Leaderboard
 * @see PlayQuiz
 * @see ViewPlayers
 */
public class UserHomepage extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
     * Constructor for UserHomepage that initializes the user interface and 
     * sets up the event listeners for different buttons.
     * It also retrieves the player’s name from the session and displays it.
     */
	public UserHomepage() {
		setTitle("QuizUp - User Dashboard");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		contentPane = new JPanel();
		contentPane.setLayout(new GridBagLayout());
		contentPane.setBackground(new Color(240, 248, 255));
		setContentPane(contentPane);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.anchor = GridBagConstraints.CENTER;

		String playerName = SessionManager.getPlayerName();

		JLabel welcomeLabel = new JLabel("Hi, " + playerName + "!");
		welcomeLabel.setFont(new Font("Courier New", Font.BOLD, 50));
		welcomeLabel.setForeground(Color.BLACK);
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
		playQuizButton.setBackground(new Color(173, 216, 230));
		playQuizButton.setForeground(Color.BLACK);
		playQuizButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 2;
		contentPane.add(playQuizButton, gbc);

		JButton viewPlayersButton = new JButton("View Players Details");
		viewPlayersButton.setFont(new Font("Courier New", Font.BOLD, 25));
		viewPlayersButton.setBackground(new Color(80, 200, 120));
		viewPlayersButton.setForeground(Color.BLACK);
		viewPlayersButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 3;
		contentPane.add(viewPlayersButton, gbc);

		JButton logoutButton = new JButton("Logout");
		logoutButton.setFont(new Font("Courier New", Font.BOLD, 25));
		logoutButton.setBackground(Color.decode("#D1006C"));
		logoutButton.setForeground(Color.WHITE);
		logoutButton.setFocusPainted(false);
		logoutButton.setPreferredSize(new Dimension(150, 40));

		logoutButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?",
						"Logout Confirmation", JOptionPane.YES_NO_OPTION);

				if (confirm == JOptionPane.YES_OPTION) {
					new RegisterUser().setVisible(true);
					dispose();
				}
			}
		});
		
		gbc.gridx = 0;
        gbc.gridy = 4; 
        contentPane.add(logoutButton, gbc);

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
						   Quiz Instructions
						  What is this quiz about?
						- This quiz is all about Nepal!
						- Questions will cover history, culture, literature, and more

						- The quiz consists of 20 questions.
						- Each correct answer gives you 20 points.
						- The difficulty level is based on what you chose during registration and login.
						- However, you can also quit if you want!

						Good luck and have fun!
						""";

				JOptionPane.showMessageDialog(null, instructions, "Quiz Instructions", JOptionPane.INFORMATION_MESSAGE);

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
	 /**
     * Main method to launch the UserHomepage window.
     * 
     */

	public static void main(String[] args) {
		new UserHomepage();
	}
}
