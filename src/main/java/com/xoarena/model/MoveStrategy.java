package com.xoarena.model;

/**
 * Strategy Interface for AI move calculation.
 *
 * Java Concept Demonstrated:
 * - INTERFACE & STRATEGY PATTERN: Defines a strict contract that Easy, Medium,
 *   and Hard (Minimax) AI implementations must fulfill, allowing ComputerPlayer
 *   to swap algorithms polymorphically at runtime.
 */
public interface MoveStrategy {

    /**
     * Determines the next move [row, col] on the given board for the AI mark.
     *
     * @param board  current game board state
     * @param aiMark mark assigned to the computer player (X or O)
     * @return two-element array {row, col} with 0-based coordinates
     */
    int[] chooseMove(Board board, Mark aiMark);

    /**
     * Returns the difficulty level associated with this strategy.
     */
    Difficulty getDifficulty();
}
