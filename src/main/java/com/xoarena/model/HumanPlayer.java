package com.xoarena.model;

/**
 * Represents a human player whose moves originate from UI / REST API requests.
 *
 * Java Concept Demonstrated:
 * - INHERITANCE & POLYMORPHISM: Extends Player and overrides isComputer().
 */
public class HumanPlayer extends Player {

    public HumanPlayer(String name, Mark mark) {
        super(name, mark);
    }

    @Override
    public boolean isComputer() {
        return false;
    }
}
