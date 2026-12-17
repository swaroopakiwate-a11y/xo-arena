package com.xoarena.model;

/**
 * Abstract base class representing a participant in an XO Arena match.
 *
 * Java Concepts Demonstrated:
 * - ABSTRACTION & INHERITANCE: Shared attributes (name, mark) live here,
 *   while HumanPlayer and ComputerPlayer extend this class with specialized behavior.
 * - ENCAPSULATION: Private fields exposed through validated constructors and getters.
 */
public abstract class Player {

    private final String name;
    private final Mark mark;

    protected Player(String name, Mark mark) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank.");
        }
        if (mark == null || mark == Mark.EMPTY) {
            throw new IllegalArgumentException("Player must be assigned X or O.");
        }
        this.name = name.trim();
        this.mark = mark;
    }

    public String getName() {
        return name;
    }

    public Mark getMark() {
        return mark;
    }

    /**
     * Polymorphic method distinguishing human players from AI players.
     */
    public abstract boolean isComputer();
}
