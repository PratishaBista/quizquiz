package admin.manager;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

public class Homepage extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

    /**
     * Constructor for Homepage class. Sets up the UI components for the admin dashboard.
     * It creates and adds buttons for adding questions and viewing reports.
     */
	public Homepage() {
		setTitle("QuizUp - Admin Dashboard");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		contentPane = new JPanel(new GridBagLayout());
		contentPane.setBackground(Color.BLACK);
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
		addQuestionButton.setFont(new Font("Courier New", Font.BOLD, 25));
		addQuestionButton.setBackground(new Color(80, 200, 120));
		addQuestionButton.setForeground(Color.WHITE);
		addQuestionButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 1;
		contentPane.add(addQuestionButton, gbc);

		addQuestionButton.addActionListener(new ActionListener() {
            /**
             * Action listener for the "Add Questions" button.
             * When clicked, it opens the AddQuestions window and closes the current homepage.
             */
			@Override
			public void actionPerformed(ActionEvent e) {
				AddQuestions addQuestions = new AddQuestions();
				addQuestions.setVisible(true);
				dispose();
			}
		});

		JButton viewReportsButton = new JButton("View Reports");
		viewReportsButton.setFont(new Font("Courier New", Font.BOLD, 25));
		viewReportsButton.setBackground(new Color(70, 130, 180));
		viewReportsButton.setForeground(Color.WHITE);
		viewReportsButton.setFocusPainted(false);
		gbc.gridx = 0;
		gbc.gridy = 2;
		contentPane.add(viewReportsButton, gbc);

		viewReportsButton.addActionListener(new ActionListener() {
			/**
             * Action listener for the "View Reports" button.
             * When clicked, it opens the ViewReports window and closes the current homepage.
             */
			@Override
			public void actionPerformed(ActionEvent e) {
				ViewReports viewReports = new ViewReports();

				viewReports.setVisible(true);
				dispose();
			}
		});
		
		
		JButton logoutButton = new JButton("Logout");
		logoutButton.setFont(new Font("Courier New", Font.BOLD, 25));
		logoutButton.setBackground(Color.decode("#D1006C"));
		logoutButton.setForeground(Color.WHITE);
		logoutButton.setFocusPainted(false);
		logoutButton.setPreferredSize(new Dimension(150, 40));
		gbc.gridx = 0;
		gbc.gridy = 3;
		contentPane.add(logoutButton, gbc);

		logoutButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?",
						"Logout Confirmation", JOptionPane.YES_NO_OPTION);

				if (confirm == JOptionPane.YES_OPTION) {
					new AdminLogin().setVisible(true);
					dispose();
				}
			}
		});

		setVisible(true);
	}

	public static void main(String[] args) {
		new Homepage();
	}
}
