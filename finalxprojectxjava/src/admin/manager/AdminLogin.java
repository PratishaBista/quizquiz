package admin.manager;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import db.connection.tester.DatabaseConnection;

public class AdminLogin extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField emailField;
    private JPasswordField passwordField;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                AdminLogin frame = new AdminLogin();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Constructor for AdminLogin class. Sets up the login window UI and initializes components.
     * It defines the layout, components like labels, text fields, buttons, and their actions.
     */

    public AdminLogin() {
        setTitle("QuizUp - Admin Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        contentPane = new JPanel();
        contentPane.setLayout(new GridBagLayout()); 
        contentPane.setBackground(Color.BLACK); 
        setContentPane(contentPane);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("QuizUp-ADMIN");
        titleLabel.setFont(new Font("Courier New", Font.BOLD, 60)); 
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(0, 20, getWidth(), 50);

        contentPane.add(titleLabel, gbc);
        
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(new Font("Courier New", Font.PLAIN, 25));
        emailLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 1;
        contentPane.add(emailLabel, gbc);

        emailField = new JTextField(20);
        emailField.setFont(new Font("Roboto", Font.PLAIN, 18));
        gbc.gridx = 0; gbc.gridy = 2;
        contentPane.add(emailField, gbc);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Courier New", Font.PLAIN, 25));
        passwordLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 3;
        contentPane.add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Roboto", Font.PLAIN, 18));
        gbc.gridx = 0; gbc.gridy = 4;
        contentPane.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Courier New", Font.BOLD, 20));
        loginButton.setBackground(Color.ORANGE);
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                authenticateAdmin();
            }
        });
        gbc.gridx = 0; gbc.gridy = 5;
        contentPane.add(loginButton, gbc);
    }
    
    /**
     * Authenticates the admin using the email and password entered in the login form.
     * It checks the credentials against the database and grants access if valid.
     */

    private void authenticateAdmin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE email = ? AND password = ?")) {

            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                this.dispose(); 
                new Homepage().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}