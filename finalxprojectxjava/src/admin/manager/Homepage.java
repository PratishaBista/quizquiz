package admin.manager;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

public class Homepage extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	public Homepage() {
		setTitle("QuizUp - Admin Dashboard");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		contentPane = new JPanel(new GridBagLayout());
		contentPane.setBackground(new Color(25, 25, 25));
		setContentPane(contentPane);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.anchor = GridBagConstraints.CENTER;

		JLabel titleLabel = new JLabel("QuizUp - Admin Dashboard");
		titleLabel.setFont(new Font("Courier New", Font.BOLD, 36));
		titleLabel.setForeground(Color.WHITE);
		titleLabel.setBounds(0, 20, getWidth(), 50);
		contentPane.add(titleLabel, gbc);

		JButton addQuestionButton = new JButton("Add Questions");
		addQuestionButton.setFont(new Font("Arial", Font.BOLD, 20));
		addQuestionButton.setBackground(new Color(50, 205, 50));
		addQuestionButton.setForeground(Color.WHITE);
		addQuestionButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 1;
		contentPane.add(addQuestionButton, gbc);

		addQuestionButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				AddQuestions addQuestions = new AddQuestions();
				addQuestions.setVisible(true);
				dispose();
			}
		});

		JButton viewReportsButton = new JButton("View Reports");
		viewReportsButton.setFont(new Font("Arial", Font.BOLD, 20));
		viewReportsButton.setBackground(new Color(70, 130, 180));
		viewReportsButton.setForeground(Color.WHITE);
		viewReportsButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 2;
		contentPane.add(viewReportsButton, gbc);

		viewReportsButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ViewReports viewReports = new ViewReports();

				viewReports.setVisible(true);
				dispose();
			}
		});

		setVisible(true);
	}

	public static void main(String[] args) {
		new Homepage();
	}
}
