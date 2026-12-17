package com.xoarena.model;

/**
 * Lifecycle state of a Tic-Tac-Toe match.
 */
public enum GameStatus {
    IN_PROGRESS,
    X_WON,
    O_WON,
    DRAW;

    public boolean isFinished() {
        return this != IN_PROGRESS;
    }
}
