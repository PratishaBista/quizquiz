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
/**
 * The {@code RegisterUser} class represents a GUI-based registration and login system 
 * for a quiz application. Users can register with a nickname and select a difficulty level,
 * or log in if they have already registered.
 *
 * <p>The class extends {@code JFrame} and provides a structured UI with components 
 * for both registration and login functionalities.</p>
 *
 * <p>It interacts with a database to store and retrieve user information and utilizes
 * {@code SessionManager} to maintain user sessions.</p>
 *
 * @author Pratisha Bista
 * @version 1.0
 * @since 2025
 */
public class RegisterUser extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField nameField;
    private JComboBox<String> registerDifficultyComboBox;
    private JTextField loginNameField;
    private JComboBox<String> loginDifficultyComboBox;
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
    /**
     * Constructs the {@code RegisterUser} frame with UI components for user registration and login.
     * It sets up the main layout, including text fields, buttons, and combo boxes for difficulty selection.
     */

    public RegisterUser() {
        setTitle("QuizUp - Player Registration & Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contentPane = new JPanel();
        contentPane.setLayout(new GridBagLayout());
        contentPane.setBackground(new Color(240, 248, 255));
        setContentPane(contentPane);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("QuizUp - Player Registration & Login");
        titleLabel.setFont(new Font("Courier New", Font.BOLD, 60));
        titleLabel.setForeground(Color.BLACK);
        contentPane.add(titleLabel, gbc);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 250, 255));
        gbc.gridy = 1;
        contentPane.add(mainPanel, gbc);

        JPanel registerPanel = new JPanel();
        registerPanel.setLayout(new GridBagLayout());
        registerPanel.setBackground(new Color(173, 216, 230)); 
        GridBagConstraints registerGbc = new GridBagConstraints();
        registerGbc.insets = new Insets(10, 10, 10, 10);
        registerGbc.anchor = GridBagConstraints.CENTER;
        
        JLabel nameLabel = new JLabel("Enter your nickname:");
        nameLabel.setFont(new Font("Courier New", Font.BOLD, 20));
        nameLabel.setForeground(Color.BLACK);
        registerGbc.gridy = 0;
        registerPanel.add(nameLabel, registerGbc);

        nameField = new JTextField(20);
        nameField.setFont(new Font("Roboto", Font.PLAIN, 18));
        registerGbc.gridy = 1;
        registerPanel.add(nameField, registerGbc);

        JLabel difficultyLabel = new JLabel("Choose Difficulty Level:");
        difficultyLabel.setFont(new Font("Courier New", Font.BOLD, 20));
        difficultyLabel.setForeground(Color.BLACK);
        registerGbc.gridy = 2;
        registerPanel.add(difficultyLabel, registerGbc);

        registerDifficultyComboBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        registerDifficultyComboBox.setFont(new Font("Roboto", Font.PLAIN, 18));
        registerDifficultyComboBox.setBackground(new Color(80, 200, 120));
        registerDifficultyComboBox.setForeground(Color.BLACK);
        registerGbc.gridy = 3;
        registerPanel.add(registerDifficultyComboBox, registerGbc);

        JButton registerButton = new JButton("Register me!");
        registerButton.setFont(new Font("Courier New", Font.BOLD, 20));
        registerButton.setBackground(Color.LIGHT_GRAY);
        registerButton.setForeground(Color.BLACK);
        registerButton.setFocusPainted(false);
        registerButton.addActionListener(this::registerPlayer);
        registerGbc.gridy = 4;
        registerPanel.add(registerButton, registerGbc);

        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new GridBagLayout());
        loginPanel.setBackground(new Color(173, 216, 230)); 
        GridBagConstraints loginGbc = new GridBagConstraints();
        loginGbc.insets = new Insets(10, 10, 10, 10);
        loginGbc.anchor = GridBagConstraints.CENTER;
        
        JLabel loginLabel = new JLabel("Enter your nickname:");
        loginLabel.setFont(new Font("Courier New", Font.BOLD, 20));
        loginLabel.setForeground(Color.BLACK);
        loginGbc.gridy = 0;
        loginPanel.add(loginLabel, loginGbc);

        loginNameField = new JTextField(20);
        loginNameField.setFont(new Font("Roboto", Font.PLAIN, 18));
        loginGbc.gridy = 1;
        loginPanel.add(loginNameField, loginGbc);

        JLabel loginDifficultyLabel = new JLabel("Choose Difficulty Level:");
        loginDifficultyLabel.setFont(new Font("Courier New", Font.BOLD, 20));
        loginDifficultyLabel.setForeground(Color.BLACK);
        loginGbc.gridy = 2;
        loginPanel.add(loginDifficultyLabel, loginGbc);

        loginDifficultyComboBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        loginDifficultyComboBox.setFont(new Font("Roboto", Font.PLAIN, 18));
        loginDifficultyComboBox.setBackground(new Color(80, 200, 120));
        loginDifficultyComboBox.setForeground(Color.BLACK);
        loginGbc.gridy = 3;
        loginPanel.add(loginDifficultyComboBox, loginGbc);

        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Courier New", Font.BOLD, 20));
        loginButton.setBackground(Color.LIGHT_GRAY);
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(this::loginPlayer);
        loginGbc.gridy = 4;
        loginPanel.add(loginButton, loginGbc);

        gbc.gridx = 0;
        mainPanel.add(registerPanel, gbc); 
        gbc.gridx = 1;
        mainPanel.add(loginPanel, gbc); 
    }
    /**
     * Handles the registration process for a new player.
     *
     * @param e The action event triggered by clicking the register button.
     */

    private void registerPlayer(ActionEvent e) {
        String name = nameField.getText().trim();
        String difficulty = (String) registerDifficultyComboBox.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (isPlayerExists(conn, name, difficulty)) {
                JOptionPane.showMessageDialog(this, "Player already registered for this difficulty.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                registerNewPlayer(conn, name, difficulty);
                SessionManager.setCurrentPlayer(name, difficulty);
                JOptionPane.showMessageDialog(this, "Player registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
                new UserHomepage().setVisible(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * Handles the login process for an existing player.
     *
     * @param e The action event triggered by clicking the login button.
     */

    private void loginPlayer(ActionEvent e) {
        String name = loginNameField.getText().trim();
        String selectedDifficulty = (String) loginDifficultyComboBox.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT total_score FROM players WHERE name = ? AND difficulty = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, name);
            stmt.setString(2, selectedDifficulty);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int totalScore = rs.getInt("total_score");
                SessionManager.setCurrentPlayer(name, selectedDifficulty);
                System.out.println("Player logged in: " + name + " (Difficulty: " + selectedDifficulty + ")");
                System.out.println("Existing Total Score: " + totalScore);
                this.dispose();
                new UserHomepage().setVisible(true);
            } else {
                registerNewPlayer(conn, name, selectedDifficulty);
                SessionManager.setCurrentPlayer(name, selectedDifficulty);
                System.out.println("New difficulty level created for player: " + name + " (Difficulty: " + selectedDifficulty + ")");
                this.dispose();
                new UserHomepage().setVisible(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * Checks if a player with the given nickname and difficulty already exists in the database.
     *
     * @param conn The database connection.
     * @param name The nickname of the player.
     * @param difficulty The selected difficulty level.
     * @return {@code true} if the player exists, otherwise {@code false}.
     * @throws Exception If a database error occurs.
     */

    private boolean isPlayerExists(Connection conn, String name, String difficulty) throws Exception {
        String query = "SELECT * FROM players WHERE name = ? AND difficulty = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.setString(2, difficulty);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    /**
     * Registers a new player in the database with an initial score of zero.
     *
     * @param conn The database connection.
     * @param name The nickname of the player.
     * @param difficulty The selected difficulty level.
     * @throws Exception If a database error occurs.
     */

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
