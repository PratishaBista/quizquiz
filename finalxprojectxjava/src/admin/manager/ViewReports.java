package admin.manager;

import java.awt.event.*;
import quiz.implementation.ViewPlayers;

public class ViewReports extends ViewPlayers {  
    private static final long serialVersionUID = 1L;

    public ViewReports() {
        super(); 
        setTitle("QuizUp - View Player's Reports"); 

        for (ActionListener listener : backButton.getActionListeners()) {
            backButton.removeActionListener(listener);
        }

        backButton.addActionListener(e -> {
            dispose();
            new Homepage().setVisible(true);
        });
    }

    public static void main(String[] args) {
        ViewReports frame = new ViewReports();
        frame.setVisible(true);
    }
}
