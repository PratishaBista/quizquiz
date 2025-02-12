package admin.manager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import db.connection.tester.DatabaseConnection;
import quiz.implementation.UserHomepage;

import java.awt.*;
import java.sql.*;

/**
 * The {@code AddQuestions} class provides a graphical user interface (GUI) for managing quiz questions.
 * It allows admin to view, add, update, and delete questions stored in a database.
 * The GUI is implemented using Java Swing components.
 * <p>
 * This class extends {@code JFrame} and contains a table to display questions, as well as buttons for performing CRUD operations.
 * </p>
 *
 * @author Pratisha Bista
 * @version 1.0
 * @since [Date]
 */
public class AddQuestions extends JFrame {

	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel tableModel;
	private JPanel buttonPanel;

    /**
     * Constructs an {@code AddQuestions} frame with a table displaying questions and buttons for CRUD operations.
     */
	public AddQuestions() {
		setTitle("Question Manager");
		setSize(900, 500);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setLayout(new BorderLayout());

		String[] columnNames = { "ID", "Question", "Option A", "Option B", "Option C", "Option D", "Correct Answer",
				"Difficulty" };
		tableModel = new DefaultTableModel(columnNames, 0) {

			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return column != 0;
			}
		};

		table = new JTable(tableModel);
		JScrollPane scrollPane = new JScrollPane(table);
		add(scrollPane, BorderLayout.CENTER);

		buttonPanel = new JPanel();
		buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

		JButton addButton = new JButton("Add New Question");
		addButton.setFont(new Font("Arial", Font.BOLD, 16));
		addButton.setBackground(Color.decode("#F8F9FA"));
		addButton.setPreferredSize(new Dimension(180, 40));
		addButton.addActionListener(e -> addNewQuestion());
		buttonPanel.add(addButton);

		JButton updateButton = new JButton("Update Question");
		updateButton.setFont(new Font("Arial", Font.BOLD, 16));
		updateButton.setPreferredSize(new Dimension(180, 40));
		updateButton.setBackground(Color.decode("#F8F9FA"));
		updateButton.addActionListener(e -> updateQuestion());
		buttonPanel.add(updateButton);

		JButton deleteButton = new JButton("Delete Question");
		deleteButton.setFont(new Font("Arial", Font.BOLD, 16));
		deleteButton.setPreferredSize(new Dimension(180, 40));
		deleteButton.setBackground(Color.decode("#F8F9FA"));
		deleteButton.addActionListener(e -> deleteQuestion());
		buttonPanel.add(deleteButton);
		
		JButton backButton = new JButton("←");
		backButton.setFont(new Font("Arial", Font.BOLD, 18));
		backButton.setBackground(Color.decode("#D1006C"));
		backButton.setForeground(Color.WHITE);
		backButton.setFocusPainted(false);
		backButton.setBorderPainted(false);
		backButton.setPreferredSize(new Dimension(70, 30));
		buttonPanel.add(backButton);
		backButton.addActionListener(e -> {
			dispose();
			new Homepage().setVisible(true);
		});

		add(buttonPanel, BorderLayout.SOUTH);

		fetchQuestions();
	}
    /**
     * Adjusts the column widths of the question table to improve readability.
     */

	private void adjustTableColumnWidths() {
	
		table.getColumnModel().getColumn(0).setPreferredWidth(10); 
		table.getColumnModel().getColumn(1).setPreferredWidth(300); 
		table.getColumnModel().getColumn(2).setPreferredWidth(100); 
		table.getColumnModel().getColumn(3).setPreferredWidth(100); 
		table.getColumnModel().getColumn(4).setPreferredWidth(100);
		table.getColumnModel().getColumn(5).setPreferredWidth(100);
		table.getColumnModel().getColumn(6).setPreferredWidth(30); 
		table.getColumnModel().getColumn(7).setPreferredWidth(30); 
	}
	
    /**
     * Fetches the list of questions from the database and populates the table.
     */

	private void fetchQuestions() {
		tableModel.setRowCount(0);
		try (Connection conn = DatabaseConnection.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery("SELECT * FROM questions")) {

			while (rs.next()) {
				tableModel.addRow(new Object[] { rs.getInt("id"), rs.getString("question_text"),
						rs.getString("option_a"), rs.getString("option_b"), rs.getString("option_c"),
						rs.getString("option_d"), rs.getString("correct_answer"), rs.getString("difficulty") });
			}
			adjustTableColumnWidths();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
    /**
     * Adds a new question to the database and updates the table.
     */

	private void addNewQuestion() {
		String question = JOptionPane.showInputDialog(this, "Enter the question:");
		if (question == null || question.trim().isEmpty())
			return;

		String optionA = JOptionPane.showInputDialog(this, "Enter option A:");
		String optionB = JOptionPane.showInputDialog(this, "Enter option B:");
		String optionC = JOptionPane.showInputDialog(this, "Enter option C:");
		String optionD = JOptionPane.showInputDialog(this, "Enter option D:");
		String correctAnswer = JOptionPane.showInputDialog(this, "Enter the correct answer (A, B, C, or D):");
		String difficulty = JOptionPane.showInputDialog(this, "Enter difficulty level (Easy, Medium, Hard):");

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(
						"INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_answer, difficulty) VALUES (?, ?, ?, ?, ?, ?, ?)",
						Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, question);
			ps.setString(2, optionA);
			ps.setString(3, optionB);
			ps.setString(4, optionC);
			ps.setString(5, optionD);
			ps.setString(6, correctAnswer);
			ps.setString(7, difficulty);

			int affectedRows = ps.executeUpdate();
			if (affectedRows > 0) {
				ResultSet generatedKeys = ps.getGeneratedKeys();
				if (generatedKeys.next()) {
					int newId = generatedKeys.getInt(1);
					tableModel.addRow(new Object[] { newId, question, optionA, optionB, optionC, optionD, correctAnswer,
							difficulty });
					JOptionPane.showMessageDialog(this, "Question added successfully.");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
    /**
     * Updates the selected question in the database and refreshes the table.
     */

	private void updateQuestion() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a question to update.");
			return;
		}

		int id = (int) tableModel.getValueAt(selectedRow, 0);
		String updatedQuestion = JOptionPane.showInputDialog(this, "Update question:",
				tableModel.getValueAt(selectedRow, 1));
		if (updatedQuestion == null)
			return;

		String updatedOptionA = JOptionPane.showInputDialog(this, "Update option A:",
				tableModel.getValueAt(selectedRow, 2));
		String updatedOptionB = JOptionPane.showInputDialog(this, "Update option B:",
				tableModel.getValueAt(selectedRow, 3));
		String updatedOptionC = JOptionPane.showInputDialog(this, "Update option C:",
				tableModel.getValueAt(selectedRow, 4));
		String updatedOptionD = JOptionPane.showInputDialog(this, "Update option D:",
				tableModel.getValueAt(selectedRow, 5));

		JPanel correctAnswerPanel = new JPanel();
		correctAnswerPanel.setLayout(new GridLayout(4, 1));

		JRadioButton optionAButton = new JRadioButton("A");
		JRadioButton optionBButton = new JRadioButton("B");
		JRadioButton optionCButton = new JRadioButton("C");
		JRadioButton optionDButton = new JRadioButton("D");

		ButtonGroup answerGroup = new ButtonGroup();
		answerGroup.add(optionAButton);
		answerGroup.add(optionBButton);
		answerGroup.add(optionCButton);
		answerGroup.add(optionDButton);

		String currentCorrectAnswer = (String) tableModel.getValueAt(selectedRow, 6);
		switch (currentCorrectAnswer.toUpperCase()) {
		case "A":
			optionAButton.setSelected(true);
			break;
		case "B":
			optionBButton.setSelected(true);
			break;
		case "C":
			optionCButton.setSelected(true);
			break;
		case "D":
			optionDButton.setSelected(true);
			break;
		}

		correctAnswerPanel.add(optionAButton);
		correctAnswerPanel.add(optionBButton);
		correctAnswerPanel.add(optionCButton);
		correctAnswerPanel.add(optionDButton);

		int answerResult = JOptionPane.showConfirmDialog(this, correctAnswerPanel, "Update Correct Answer",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

		String updatedCorrectAnswer = currentCorrectAnswer;
		if (answerResult == JOptionPane.OK_OPTION) {
			if (optionAButton.isSelected()) {
				updatedCorrectAnswer = "A";
			} else if (optionBButton.isSelected()) {
				updatedCorrectAnswer = "B";
			} else if (optionCButton.isSelected()) {
				updatedCorrectAnswer = "C";
			} else if (optionDButton.isSelected()) {
				updatedCorrectAnswer = "D";
			}
		}

		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(3, 1));

		JRadioButton easyButton = new JRadioButton("Easy");
		JRadioButton intermediateButton = new JRadioButton("Intermediate");
		JRadioButton advancedButton = new JRadioButton("Advanced");

		ButtonGroup group = new ButtonGroup();
		group.add(easyButton);
		group.add(intermediateButton);
		group.add(advancedButton);

		String currentDifficulty = (String) tableModel.getValueAt(selectedRow, 7);
		switch (currentDifficulty.toLowerCase()) {
		case "easy":
			easyButton.setSelected(true);
			break;
		case "intermediate":
			intermediateButton.setSelected(true);
			break;
		case "advanced":
			advancedButton.setSelected(true);
			break;
		}

		panel.add(easyButton);
		panel.add(intermediateButton);
		panel.add(advancedButton);

		int result = JOptionPane.showConfirmDialog(this, panel, "Update Difficulty Level", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.QUESTION_MESSAGE);

		String updatedDifficulty = currentDifficulty;
		if (result == JOptionPane.OK_OPTION) {
			if (easyButton.isSelected()) {
				updatedDifficulty = "Easy";
			} else if (intermediateButton.isSelected()) {
				updatedDifficulty = "Intermediate";
			} else if (advancedButton.isSelected()) {
				updatedDifficulty = "Advanced";
			}
		}

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(
						"UPDATE questions SET question_text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_answer=?, difficulty=? WHERE id=?")) {

			ps.setString(1, updatedQuestion);
			ps.setString(2, updatedOptionA);
			ps.setString(3, updatedOptionB);
			ps.setString(4, updatedOptionC);
			ps.setString(5, updatedOptionD);
			ps.setString(6, updatedCorrectAnswer);
			ps.setString(7, updatedDifficulty);
			ps.setInt(8, id);

			int affectedRows = ps.executeUpdate();
			if (affectedRows > 0) {
				JOptionPane.showMessageDialog(this, "Question updated successfully.");
				fetchQuestions();
			} else {
				JOptionPane.showMessageDialog(this, "Failed to update the question.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
    /**
     * Deletes the selected question from the database and updates the table.
     */

	private void deleteQuestion() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select a question to delete.");
			return;
		}

		int id = (int) tableModel.getValueAt(selectedRow, 0);

		int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this question?",
				"Delete Question", JOptionPane.YES_NO_OPTION);
		if (confirm == JOptionPane.YES_OPTION) {
			try (Connection conn = DatabaseConnection.getConnection();
					PreparedStatement ps = conn.prepareStatement("DELETE FROM questions WHERE id = ?")) {
				ps.setInt(1, id);

				int affectedRows = ps.executeUpdate();
				if (affectedRows > 0) {
					JOptionPane.showMessageDialog(this, "Question deleted successfully.");
					tableModel.removeRow(selectedRow); 
				} else {
					JOptionPane.showMessageDialog(this, "Failed to delete the question.");
				}
			} catch (SQLException e) {
				e.printStackTrace();
				JOptionPane.showMessageDialog(this, "Error occurred while deleting the question.");
			}
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new AddQuestions().setVisible(true));
	}
}