package admin.manager;

import quiz.implementation.ViewPlayers;  

public class ViewReports extends ViewPlayers {  
    private static final long serialVersionUID = 1L;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        ViewReports frame = new ViewReports();
        frame.setVisible(true);
    }

    /**
     * Create the frame.
     */
    public ViewReports() {
        setTitle("QuizUp - View Player's Reports"); 
    }
}
