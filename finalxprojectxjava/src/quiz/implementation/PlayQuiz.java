package quiz.implementation;

import db.connection.tester.DatabaseConnection;
import java.util.Collections;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayQuiz extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JLabel questionLabel;
    private JRadioButton option1, option2, option3, option4;
    private JButton nextButton, quitButton;
    private List<Question> questionsList = new ArrayList<>();
    private ButtonGroup optionsGroup;
    private int currentQuestionIndex = 0;
    private int score = 0; 

    public PlayQuiz() {
        setTitle("QuizUp - Play Quiz");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        contentPane = new JPanel();
        contentPane.setLayout(new GridBagLayout());
        contentPane.setBackground(new Color(25, 25, 25));
        setContentPane(contentPane);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        // Label to display questions
        questionLabel = new JLabel(
                "<html>Here is a long question that will wrap automatically to the next line if it is too long.</html>");
        questionLabel.setFont(new Font("Courier New", Font.PLAIN, 15));
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setMaximumSize(new Dimension(600, 0)); // Width limit, height auto-adjusts

        contentPane.add(questionLabel);

        // Options for questions
        option1 = new JRadioButton("Option 1");
        option2 = new JRadioButton("Option 2");
        option3 = new JRadioButton("Option 3");
        option4 = new JRadioButton("Option 4");

        option1.setFont(new Font("Courier New", Font.PLAIN, 20));
        option2.setFont(new Font("Courier New", Font.PLAIN, 20));
        option3.setFont(new Font("Courier New", Font.PLAIN, 20));
        option4.setFont(new Font("Courier New", Font.PLAIN, 20));

        option1.setForeground(Color.BLACK);
        option2.setForeground(Color.BLACK);
        option3.setForeground(Color.BLACK);
        option4.setForeground(Color.BLACK);

        optionsGroup = new ButtonGroup();
        optionsGroup.add(option1);
        optionsGroup.add(option2);
        optionsGroup.add(option3);
        optionsGroup.add(option4);

        // Next button to go to the next question
        nextButton = new JButton("Next");
        nextButton.setFont(new Font("Courier New", Font.BOLD, 25));
        nextButton.setBackground(Color.GREEN);
        nextButton.setForeground(Color.BLACK);
        nextButton.setFocusPainted(false);
        nextButton.addActionListener(this::nextQuestion);

        // Quit button to exit quiz
        quitButton = new JButton("Quit");
        quitButton.setFont(new Font("Courier New", Font.BOLD, 25));
        quitButton.setBackground(Color.RED);
        quitButton.setForeground(Color.WHITE);
        quitButton.setFocusPainted(false);
        quitButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Quiz Over! Your final score: " + score);
            this.dispose();
            new UserHomepage().setVisible(true);
        });

        gbc.gridy = 0;
        contentPane.add(questionLabel, gbc);
        gbc.gridy = 1;
        contentPane.add(option1, gbc);
        gbc.gridy = 2;
        contentPane.add(option2, gbc);
        gbc.gridy = 3;
        contentPane.add(option3, gbc);
        gbc.gridy = 4;
        contentPane.add(option4, gbc);
        gbc.gridy = 5;
        contentPane.add(nextButton, gbc);
        gbc.gridy = 6;
        contentPane.add(quitButton, gbc);

        loadQuestions();
    }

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

            // Shuffle questions so they appear in random order
            Collections.shuffle(questionsList);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initially display the first question
        displayQuestion();
    }

    private void displayQuestion() {
        if (currentQuestionIndex < questionsList.size()) {
            Question q = questionsList.get(currentQuestionIndex);
            questionLabel.setText("<html>" + q.getQuestionText() + "</html>"); // Ensuring wrapping

            // Set options correctly
            option1.setText(q.getOptions()[0]);
            option2.setText(q.getOptions()[1]);
            option3.setText(q.getOptions()[2]);
            option4.setText(q.getOptions()[3]);

            // Clear selection
            optionsGroup.clearSelection();
        } else {
            JOptionPane.showMessageDialog(this, "Quiz Completed! Your final score: " + score);
            // Save final score to session and database
            updateScoreInDatabase(SessionManager.getPlayerName(), score);
            SessionManager.setTotalScore(score);
            this.dispose();
            new UserHomepage().setVisible(true);
        }
    }

    private void nextQuestion(ActionEvent e) {
        if (currentQuestionIndex < questionsList.size()) {
            Question q = questionsList.get(currentQuestionIndex);
            String selectedAnswer = getSelectedAnswer();

            if (selectedAnswer != null) {
                if (selectedAnswer.equals(q.getCorrectAnswer())) {
                    score++; // Increase score for correct answer
                    System.out.println("Correct answer selected! Current score: " + score); // Debug statement
                    // Update score in session
                    SessionManager.setTotalScore(score);
                }
                // Move to the next question
                currentQuestionIndex++;
                displayQuestion();
            } else {
                JOptionPane.showMessageDialog(this, "Please select an answer.", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private String getSelectedAnswer() {
        for (JRadioButton option : new JRadioButton[] { option1, option2, option3, option4 }) {
            if (option.isSelected()) {
                return option.getText();
            }
        }
        return null;
    }

    private void updateScoreInDatabase(String playerName, int newScore) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String updateQuery = "UPDATE players SET total_score = ? WHERE name = ? AND difficulty = ?";
            PreparedStatement stmt = conn.prepareStatement(updateQuery);
            stmt.setInt(1, newScore);
            stmt.setString(2, playerName);
            stmt.setString(3, SessionManager.getDifficulty()); // Ensure you're passing the correct difficulty
            stmt.executeUpdate();
            System.out.println("Updated score in DB: " + newScore);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating score in database.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PlayQuiz().setVisible(true));
    }
}

class Question {
    private final String questionText;
    private final String[] options;
    private final String correctAnswer;

    public Question(String questionText, String[] options, String correctAnswer) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String[] getOptions() {
        return options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }
}