package com.xoarena.model;

/**
 * Represents an AI-controlled opponent powered by a pluggable MoveStrategy.
 *
 * Java Concepts Demonstrated:
 * - INHERITANCE & POLYMORPHISM: Extends Player and overrides isComputer().
 * - COMPOSITION & INTERFACE POLYMORPHISM: Delegates move selection to a MoveStrategy
 *   interface (Easy, Medium, or Minimax Hard).
 */
public class ComputerPlayer extends Player {

    private final MoveStrategy moveStrategy;

    public ComputerPlayer(String name, Mark mark, MoveStrategy moveStrategy) {
        super(name, mark);
        if (moveStrategy == null) {
            throw new IllegalArgumentException("MoveStrategy is required for ComputerPlayer.");
        }
        this.moveStrategy = moveStrategy;
    }

    @Override
    public boolean isComputer() {
        return true;
    }

    /**
     * Computes the computer's next move {row, col} using its configured strategy.
     */
    public int[] chooseNextMove(Board board) {
        return moveStrategy.chooseMove(board, getMark());
    }

    public Difficulty getDifficulty() {
        return moveStrategy.getDifficulty();
    }
}
