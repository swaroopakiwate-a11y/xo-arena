package com.xoarena.exception;

/**
 * Custom unchecked exception thrown when a player attempts an illegal move
 * (out-of-bounds cell, already occupied cell, or move after game completion).
 *
 * Java Concept Demonstrated:
 * - EXCEPTION HANDLING: Extending RuntimeException for domain-specific validation errors.
 */
public class InvalidMoveException extends RuntimeException {

    public InvalidMoveException(String message) {
        super(message);
    }
}
