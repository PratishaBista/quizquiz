package quiz.implementation;

public class SessionManager {
	private static String playerName;
	private static String difficulty;
    /**
     * Sets the current player name and difficulty level for the session.
     * This method checks if the provided name and difficulty are valid (not null or empty).
     * If valid, it updates the session details; otherwise, it prints an error message.
     *
     * @param name the name of the player.
     * @param diff the difficulty level selected by the player.
     */
	public static void setCurrentPlayer(String name, String diff) {
		if (name == null || name.trim().isEmpty() || diff == null || diff.trim().isEmpty()) {
			System.out.println("Invalid player name or difficulty.");
			return;
		}

		playerName = name;
		difficulty = diff;

		System.out.println("Session Updated - Player: " + playerName + ", Difficulty: " + difficulty);
	}
    /**
     * Retrieves the name of the current player.
     *
     * @return the name of the current player.
     */
	public static String getPlayerName() {
		return playerName;
	}

	/**
     * Retrieves the difficulty level of the current session.
     *
     * @return the difficulty level of the current session.
     */
    public static String getDifficulty() {
        return difficulty;
    }

    /**
     * Clears the current session by resetting the player name and difficulty to null.
     */
    public static void clearSession() {
        playerName = null;
        difficulty = null;
    }
}
