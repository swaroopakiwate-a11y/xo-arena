package com.xoarena.model;

/**
 * Represents the state of a single cell on the 3x3 Tic-Tac-Toe board.
 * Demonstrates Java enums with encapsulated fields and helper methods.
 */
public enum Mark {
    X("X"),
    O("O"),
    EMPTY("");

    private final String symbol;

    Mark(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    /**
     * Returns the opposing player's mark.
     */
    public Mark opposite() {
        if (this == X) {
            return O;
        }
        if (this == O) {
            return X;
        }
        return EMPTY;
    }
}
