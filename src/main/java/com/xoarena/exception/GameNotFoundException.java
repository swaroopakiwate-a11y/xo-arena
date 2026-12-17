package com.xoarena.exception;

/**
 * Custom unchecked exception thrown when a requested game session ID does not exist.
 */
public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String gameId) {
        super("Game session not found with ID: " + gameId);
    }
}
