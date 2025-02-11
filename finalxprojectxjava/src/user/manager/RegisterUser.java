package user.manager;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import db.connection.tester.DatabaseConnection;
import quiz.implementation.SessionManager;
import quiz.implementation.UserHomepage;

public class RegisterUser extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField nameField;
    private JComboBox<String> difficultyComboBox;
    private JTextField loginNameField;
    private JButton loginButton;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                RegisterUser frame = new RegisterUser();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public RegisterUser() {
        setTitle("QuizUp - Player Registration & Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contentPane = new JPanel();
        contentPane.setLayout(new GridBagLayout());
        contentPane.setBackground(new Color(25, 25, 25));
        setContentPane(contentPane);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("QuizUp - Player Registration & Login");
        titleLabel.setFont(new Font("Courier New", Font.BOLD, 60));
        titleLabel.setForeground(Color.WHITE);
        contentPane.add(titleLabel, gbc);

        JLabel nameLabel = new JLabel("Enter your nickname:");
        nameLabel.setFont(new Font("Courier New", Font.PLAIN, 25));
        nameLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        contentPane.add(nameLabel, gbc);

        nameField = new JTextField(20);
        nameField.setFont(new Font("Roboto", Font.PLAIN, 18));
        gbc.gridy = 2;
        contentPane.add(nameField, gbc);

        JLabel difficultyLabel = new JLabel("Choose Difficulty Level:");
        difficultyLabel.setFont(new Font("Courier New", Font.PLAIN, 25));
        difficultyLabel.setForeground(Color.WHITE);
        gbc.gridy = 3;
        contentPane.add(difficultyLabel, gbc);

        difficultyComboBox = new JComboBox<>(new String[] { "Easy", "Medium", "Hard" });
        difficultyComboBox.setFont(new Font("Roboto", Font.PLAIN, 18));
        difficultyComboBox.setBackground(Color.ORANGE);
        difficultyComboBox.setForeground(Color.BLACK);
        gbc.gridy = 4;
        contentPane.add(difficultyComboBox, gbc);

        JButton registerButton = new JButton("Register me!");
        registerButton.setFont(new Font("Courier New", Font.BOLD, 20));
        registerButton.setBackground(Color.GREEN);
        registerButton.setForeground(Color.BLACK);
        registerButton.setFocusPainted(false);
        registerButton.addActionListener(this::registerPlayer);
        gbc.gridy = 5;
        contentPane.add(registerButton, gbc);

        // Login section
        JLabel loginLabel = new JLabel("Or login using username:");
        loginLabel.setFont(new Font("Courier New", Font.PLAIN, 25));
        loginLabel.setForeground(Color.WHITE);
        gbc.gridy = 6;
        contentPane.add(loginLabel, gbc);

        loginNameField = new JTextField(20);
        loginNameField.setFont(new Font("Roboto", Font.PLAIN, 18));
        gbc.gridy = 7;
        contentPane.add(loginNameField, gbc);

        // Difficulty ComboBox for login
        JLabel loginDifficultyLabel = new JLabel("Select Difficulty Level:");
        loginDifficultyLabel.setFont(new Font("Courier New", Font.PLAIN, 25));
        loginDifficultyLabel.setForeground(Color.WHITE);
        gbc.gridy = 8;
        contentPane.add(loginDifficultyLabel, gbc);

        difficultyComboBox = new JComboBox<>(new String[] { "Easy", "Medium", "Hard" });
        difficultyComboBox.setFont(new Font("Roboto", Font.PLAIN, 18));
        difficultyComboBox.setBackground(Color.ORANGE);
        difficultyComboBox.setForeground(Color.BLACK);
        gbc.gridy = 9;
        contentPane.add(difficultyComboBox, gbc);

        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Courier New", Font.BOLD, 20));
        loginButton.setBackground(Color.BLUE);
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(this::loginPlayer);
        gbc.gridy = 10;
        contentPane.add(loginButton, gbc);
    }

    private void registerPlayer(ActionEvent e) {
        String name = nameField.getText().trim();
        String difficulty = (String) difficultyComboBox.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (difficulty == null || difficulty.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a difficulty level.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (isPlayerExists(conn, name)) {
                JOptionPane.showMessageDialog(this, "Player already registered.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                registerNewPlayer(conn, name, difficulty);
                SessionManager.setCurrentPlayer(name, difficulty, 0); // Initialize SessionManager
                JOptionPane.showMessageDialog(this, "Player registered successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
                new UserHomepage().setVisible(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loginPlayer(ActionEvent e) {
        String name = loginNameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (isPlayerExists(conn, name)) {
                // Fetch difficulty and score from the database
                String query = "SELECT difficulty, total_score FROM players WHERE name = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                ResultSet rs = stmt.executeQuery();

                String selectedDifficulty = (String) difficultyComboBox.getSelectedItem();
                String difficultyToUse = selectedDifficulty != null ? selectedDifficulty : "";

                if (rs.next()) {
                    String fetchedDifficulty = rs.getString("difficulty");
                    int score = rs.getInt("total_score");

                    // If the fetched difficulty is different from the selected difficulty, update the difficulty
                    if (difficultyToUse.isEmpty()) {
                        difficultyToUse = fetchedDifficulty;  // Use the difficulty from the database if no selection was made
                    }

                    // Use the selected or fetched difficulty
                    SessionManager.setCurrentPlayer(name, difficultyToUse, score);

                    // Log a message confirming login and difficulty
                    JOptionPane.showMessageDialog(this, "Login successful! Welcome back, " + name + " (Difficulty: " + difficultyToUse + ")", "Success", JOptionPane.INFORMATION_MESSAGE);

                    // Close this window and open the user's homepage
                    this.dispose();
                    new UserHomepage().setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Player not found. Please register first.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isPlayerExists(Connection conn, String name) throws Exception {
        String query = "SELECT * FROM players WHERE name = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void registerNewPlayer(Connection conn, String name, String difficulty) throws Exception {
        String query = "INSERT INTO players (name, difficulty, total_score) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.setString(2, difficulty);
            stmt.setInt(3, 0);
            stmt.executeUpdate();
        }
    }
}
