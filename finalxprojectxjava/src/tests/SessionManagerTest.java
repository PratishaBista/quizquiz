package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import quiz.implementation.SessionManager;

public class SessionManagerTest {

    @BeforeEach
    void setUp() {
        SessionManager.clearSession();
    }

    @Test
    void testSetCurrentPlayerValidInput() {
        SessionManager.setCurrentPlayer("Rajesh", "Hard");
        assertEquals("Rajesh", SessionManager.getPlayerName());
        assertEquals("Hard", SessionManager.getDifficulty());
    }

    @Test
    void testSetCurrentPlayerWithNullName() {
        SessionManager.setCurrentPlayer(null, "Medium");
        assertNull(SessionManager.getPlayerName());
        assertNull(SessionManager.getDifficulty());
    }

    @Test
    void testSetCurrentPlayerWithEmptyName() {
        SessionManager.setCurrentPlayer("  ", "Easy");
        assertNull(SessionManager.getPlayerName());
        assertNull(SessionManager.getDifficulty());
    }

    @Test
    void testSetCurrentPlayerWithNullDifficulty() {
        SessionManager.setCurrentPlayer("Priya", null);
        assertNull(SessionManager.getPlayerName());
        assertNull(SessionManager.getDifficulty());
    }

    @Test
    void testClearSession() {
        SessionManager.setCurrentPlayer("Amit", "Medium");
        SessionManager.clearSession();
        assertNull(SessionManager.getPlayerName());
        assertNull(SessionManager.getDifficulty());
    }
}
