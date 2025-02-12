package quiz.implementation;

import db.connection.tester.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The PlayQuiz class extends JFrame and provides a graphical user interface
 * (GUI) for playing a quiz. The quiz consists of multiple-choice questions
 * fetched from a database, and users can answer questions, proceed to the next
 * question, and view their results after completing the quiz.
 */
public class PlayQuiz extends JFrame {
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JEditorPane questionLabel;
	private JRadioButton option1, option2, option3, option4;
	private JButton nextButton, quitButton;
	private List<Question> questionsList = new ArrayList<>();
	private ButtonGroup optionsGroup;
	private int currentQuestionIndex = 0;
	private int score = 0;

	/**
	 * Constructs the PlayQuiz frame, sets up the layout, and initializes the
	 * components for the quiz game, including fetching the quiz questions from the
	 * database.
	 */

	public PlayQuiz() {
		setTitle("QuizUp - Play Quiz");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		contentPane = new JPanel();
		contentPane.setLayout(new GridBagLayout());
		contentPane.setBackground(new Color(240, 248, 255));
		setContentPane(contentPane);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.anchor = GridBagConstraints.CENTER;

		questionLabel = new JEditorPane();
		questionLabel.setContentType("text/html");
		questionLabel.setEditable(false);
		questionLabel.setBackground(new Color(240, 248, 255));
		questionLabel.setFont(new Font("Courier New", Font.BOLD, 25));
		questionLabel.setForeground(Color.BLACK);
		questionLabel.setPreferredSize(new Dimension(700, 200));
		questionLabel.setMaximumSize(new Dimension(1200, 300));
		questionLabel.setText(
				"<html><body style='text-align: center; font-size: 20px; font-family:Courier New; font-weight: bold'>"
						+ "Questions Which influential 20th-century Nepali poet revolutionized modern poetry with free-verse compositions and themes of nationalism and social consciousness Which script is used to write the Nepali language?"
						+ "</body></html>");

		gbc.gridx = 0;
		gbc.gridy = 0;
		contentPane.add(questionLabel, gbc);

		option1 = new JRadioButton("Option 1");
		option2 = new JRadioButton("Option 2");
		option3 = new JRadioButton("Option 3");
		option4 = new JRadioButton("Option 4");

		option1.setFont(new Font("Courier New", Font.BOLD, 20));
		option2.setFont(new Font("Courier New", Font.BOLD, 20));
		option3.setFont(new Font("Courier New", Font.BOLD, 20));
		option4.setFont(new Font("Courier New", Font.BOLD, 20));

		option1.setForeground(Color.BLACK);
		option2.setForeground(Color.BLACK);
		option3.setForeground(Color.BLACK);
		option4.setForeground(Color.BLACK);

		option1.setBackground(new Color(173, 216, 230));
		option2.setBackground(new Color(173, 216, 230));
		option3.setBackground(new Color(173, 216, 230));
		option4.setBackground(new Color(173, 216, 230));

		optionsGroup = new ButtonGroup();
		optionsGroup.add(option1);
		optionsGroup.add(option2);
		optionsGroup.add(option3);
		optionsGroup.add(option4);

		gbc.gridy = 1;
		contentPane.add(option1, gbc);
		gbc.gridy = 2;
		contentPane.add(option2, gbc);
		gbc.gridy = 3;
		contentPane.add(option3, gbc);
		gbc.gridy = 4;
		contentPane.add(option4, gbc);

		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 20));
		buttonPanel.setBackground(new Color(240, 248, 255));

		nextButton = new JButton("Next");
		nextButton.setBackground(new Color(80, 200, 120));
		nextButton.setForeground(Color.WHITE);
		nextButton.addActionListener(this::nextQuestion);

		quitButton = new JButton("Quit");
		quitButton.setBackground(new Color(80, 200, 120));
		quitButton.setForeground(Color.WHITE);
		quitButton.addActionListener(e -> {
			String playerName = SessionManager.getPlayerName();
			String difficulty = SessionManager.getDifficulty();
			displayResults(playerName, score, difficulty);
			updateScoreInDatabase(0);
			this.dispose();
			new UserHomepage().setVisible(true);
		});

		buttonPanel.add(quitButton);
		buttonPanel.add(nextButton);

		gbc.gridy = 5;
		contentPane.add(buttonPanel, gbc);

		loadQuestions();
	}

	/**
	 * Loads quiz questions from the database based on the current difficulty.
	 */

	private void loadQuestions() {
		String difficulty = SessionManager.getDifficulty();
		try (Connection conn = DatabaseConnection.getConnection()) {
			PreparedStatement stmt = conn.prepareStatement("SELECT * FROM questions WHERE difficulty = ?");
			stmt.setString(1, difficulty);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				String question = rs.getString("question_text");
				String[] optionsArray = { rs.getString("option_a"), rs.getString("option_b"), rs.getString("option_c"),
						rs.getString("option_d") };
				String correctAnswer = rs.getString("correct_answer");

				questionsList.add(new Question(question, optionsArray, correctAnswer));
			}

			Collections.shuffle(questionsList);
		} catch (Exception e) {
			e.printStackTrace();
		}

		displayQuestion();
	}

	/**
	 * Displays the current question and its options in the GUI.
	 */

	private void displayQuestion() {
		if (currentQuestionIndex < questionsList.size()) {
			Question q = questionsList.get(currentQuestionIndex);
			questionLabel.setText(
					"<html><body style='text-align: center; font-size: 20px; font-family:Courier New; font-weight: bold'>"
							+ q.getQuestionText() + "</body></html>");

			String[] optionsArray = q.getOptions();
			JRadioButton[] options = new JRadioButton[] { option1, option2, option3, option4 };
			for (int i = 0; i < options.length; i++) {
				options[i].setText(optionsArray[i]);
			}
			optionsGroup.clearSelection();
		} else {
			String playerName = SessionManager.getPlayerName();
			String difficulty = SessionManager.getDifficulty();
			displayResults(playerName, score, difficulty);
			updateScoreInDatabase(0);
			this.dispose();
			new UserHomepage().setVisible(true);
		}
	}

	/**
	 * Handles the event when the 'Next' button is clicked, validating the answer
	 * and displaying the next question.
	 *
	 * @param e the ActionEvent triggered by the button click
	 */

	private void nextQuestion(ActionEvent e) {
		if (currentQuestionIndex < questionsList.size()) {
			Question q = questionsList.get(currentQuestionIndex);
			String selectedAnswer = getSelectedAnswer();
			String correctOption = q.getCorrectAnswer();

			String correctAnswerText = "";
			switch (correctOption) {
			case "A":
				correctAnswerText = q.getOptions()[0];
				break;
			case "B":
				correctAnswerText = q.getOptions()[1];
				break;
			case "C":
				correctAnswerText = q.getOptions()[2];
				break;
			case "D":
				correctAnswerText = q.getOptions()[3];
				break;
			}

			System.out.println("Selected Answer: " + selectedAnswer);
			System.out.println("Correct Answer: " + correctAnswerText);

			if (selectedAnswer != null && selectedAnswer.equals(correctAnswerText)) {
				score++;
				System.out.println("Correct! New Score: " + score);
				updateScoreInDatabase(1);
			} else {
				System.out.println("Wrong Answer! Score remains: " + score);
			}

			currentQuestionIndex++;
			displayQuestion();
		}
	}

	/**
	 * Retrieves the selected answer from the radio buttons.
	 *
	 * @return the selected answer as a string
	 */
	private String getSelectedAnswer() {
		for (JRadioButton option : new JRadioButton[] { option1, option2, option3, option4 }) {
			if (option.isSelected()) {
				return option.getText();
			}
		}
		return null;
	}

	/**
	 * Updates the player's score in the database.
	 *
	 * @param pointsToAdd the points to be added to the current score
	 */
	private void updateScoreInDatabase(int pointsToAdd) {
		String playerName = SessionManager.getPlayerName();
		String difficulty = SessionManager.getDifficulty();

		try (Connection conn = DatabaseConnection.getConnection()) {
			String fetchQuery = "SELECT total_score FROM players WHERE name = ? AND difficulty = ?";
			PreparedStatement fetchStmt = conn.prepareStatement(fetchQuery);
			fetchStmt.setString(1, playerName);
			fetchStmt.setString(2, difficulty);
			ResultSet rs = fetchStmt.executeQuery();

			int currentScore = 0;
			if (rs.next()) {
				currentScore = rs.getInt("total_score");
			}

			int updatedScore = currentScore + pointsToAdd;

			String updateQuery = "UPDATE players SET total_score = ? WHERE name = ? AND difficulty = ?";
			PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
			updateStmt.setInt(1, updatedScore);
			updateStmt.setString(2, playerName);
			updateStmt.setString(3, difficulty);
			updateStmt.executeUpdate();

			System.out.println("Current Score in DB: " + currentScore);
			System.out.println("Adding: " + pointsToAdd);
			System.out.println("Updated Score in DB: " + updatedScore);
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error updating score in database.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Displays the final results of the quiz, including the player's score.
	 *
	 * @param playerName the player's name
	 * @param score      the player's score
	 * @param difficulty the difficulty level of the quiz
	 */

	private void displayResults(String playerName, int score, String difficulty) {
		String message = "Quiz Over!\n" + "Player: " + playerName + "\n" + "Score: " + score + "\n" + "Difficulty: "
				+ difficulty;

		JOptionPane.showMessageDialog(this, message, "Quiz Report", JOptionPane.INFORMATION_MESSAGE);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new PlayQuiz().setVisible(true));
	}
}

/**
 * The Question class represents a single question in the quiz, including the
 * question text, the answer options, and the correct answer.
 */
class Question {
	private final String questionText;
	private final String[] options;
	private final String correctAnswer;

	/**
	 * Constructs a new Question with the specified question text, answer options,
	 * and correct answer.
	 *
	 * @param questionText  the text of the question
	 * @param options       the answer options for the question
	 * @param correctAnswer the correct answer option
	 */
	public Question(String questionText, String[] options, String correctAnswer) {
		this.questionText = questionText;
		this.options = options;
		this.correctAnswer = correctAnswer;
	}

	/**
	 * Returns the question text.
	 *
	 * @return the question text
	 */
	public String getQuestionText() {
		return questionText;
	}

	/**
	 * Returns the answer options for the question.
	 *
	 * @return the answer options
	 */

	public String[] getOptions() {
		return options;
	}

	/**
	 * Returns the correct answer option.
	 *
	 * @return the correct answer
	 */

	public String getCorrectAnswer() {
		return correctAnswer;
	}
}
