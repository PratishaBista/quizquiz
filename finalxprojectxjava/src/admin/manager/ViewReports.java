package admin.manager;

import quiz.implementation.ViewPlayers;  

public class ViewReports extends ViewPlayers {  
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        ViewReports frame = new ViewReports();
        frame.setVisible(true);
    }
    
    /**
     * Constructor for the ViewReports class.
     * Sets the title of the window to "QuizUp - View Player's Reports" and inherits UI features
     * from the ViewPlayers class.
     */
    public ViewReports() {
        setTitle("QuizUp - View Player's Reports"); 
    }
}
