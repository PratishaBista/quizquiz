package admin.manager;

import java.awt.*;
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


        JLabel titleLabel = new JLabel("QuizUp-Admin Dashboard");
        titleLabel.setFont(new Font("Courier New", Font.BOLD, 36)); 
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        contentPane.add(titleLabel, gbc);

     
        JButton addQuestionButton = new JButton("Add Questions");
        addQuestionButton.setFont(new Font("Arial", Font.BOLD, 20));
        addQuestionButton.setBackground(new Color(50, 205, 50)); 
        addQuestionButton.setForeground(Color.WHITE);
        addQuestionButton.setFocusPainted(false);
        addQuestionButton.setPreferredSize(new Dimension(250, 50));
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        contentPane.add(addQuestionButton, gbc);

        JButton viewReportsButton = new JButton("View Reports");
        viewReportsButton.setFont(new Font("Arial", Font.BOLD, 20));
        viewReportsButton.setBackground(new Color(70, 130, 180)); 
        viewReportsButton.setForeground(Color.WHITE);
        viewReportsButton.setFocusPainted(false);
        viewReportsButton.setPreferredSize(new Dimension(250, 50));
        gbc.gridy = 2;
        contentPane.add(viewReportsButton, gbc);

        setVisible(true);
    }
    public static void main(String[] args) {
        new Homepage(); 
    }
}


