package com.xoarena.model;

import com.xoarena.exception.InvalidMoveException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents the 3x3 Tic-Tac-Toe game board and encapsulates all board-level rules.
 *
 * Java Concepts Demonstrated:
 * - ENCAPSULATION: The internal 2D grid array is private and only mutated via validated methods.
 * - ARRAYS: Uses a 3x3 2D array (Mark[][]) and winning-line coordinate lookup table.
 * - COLLECTIONS: Returns available coordinates as a List<int[]>.
 * - CONSTRUCTORS: Includes both a default constructor and a deep-copy constructor.
 */
public class Board {

    public static final int SIZE = 3;

    // All 8 possible winning combinations on a 3x3 board: 3 rows, 3 cols, 2 diagonals
    private static final int[][][] WINNING_LINES = {
        {{0, 0}, {0, 1}, {0, 2}}, // Row 0
        {{1, 0}, {1, 1}, {1, 2}}, // Row 1
        {{2, 0}, {2, 1}, {2, 2}}, // Row 2
        {{0, 0}, {1, 0}, {2, 0}}, // Column 0
        {{0, 1}, {1, 1}, {2, 1}}, // Column 1
        {{0, 2}, {1, 2}, {2, 2}}, // Column 2
        {{0, 0}, {1, 1}, {2, 2}}, // Main diagonal
        {{0, 2}, {1, 1}, {2, 0}}  // Anti-diagonal
    };

    private final Mark[][] grid;

    /**
     * Default constructor initializing an empty 3x3 board.
     */
    public Board() {
        this.grid = new Mark[SIZE][SIZE];
        reset();
    }

    /**
     * Deep-copy constructor used by AI algorithms (such as Minimax) to simulate
     * future board states without mutating the live game board.
     */
    public Board(Board source) {
        this.grid = new Mark[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(source.grid[r], 0, this.grid[r], 0, SIZE);
        }
    }

    /**
     * Clears every cell back to Mark.EMPTY.
     */
    public final void reset() {
        for (int r = 0; r < SIZE; r++) {
            Arrays.fill(this.grid[r], Mark.EMPTY);
        }
    }

    /**
     * Places a player's mark at (row, col) after validating bounds and availability.
     *
     * @throws InvalidMoveException if coordinates are out of range, mark is invalid, or cell is occupied.
     */
    public void placeMark(int row, int col, Mark mark) {
        validateCoordinates(row, col);
        if (mark == null || mark == Mark.EMPTY) {
            throw new InvalidMoveException("A valid player mark (X or O) is required.");
        }
        if (grid[row][col] != Mark.EMPTY) {
            throw new InvalidMoveException(
                    String.format("Cell (%d, %d) is already occupied by %s.", row, col, grid[row][col].getSymbol()));
        }
        grid[row][col] = mark;
    }

    /**
     * Reverts a cell back to EMPTY (used internally during Minimax backtracking).
     */
    public void clearCell(int row, int col) {
        validateCoordinates(row, col);
        grid[row][col] = Mark.EMPTY;
    }

    /**
     * Reads the mark at (row, col) after validating bounds.
     */
    public Mark getCell(int row, int col) {
        validateCoordinates(row, col);
        return grid[row][col];
    }

    public boolean isCellEmpty(int row, int col) {
        return getCell(row, col) == Mark.EMPTY;
    }

    /**
     * Returns a list of all empty cell coordinates {row, col}.
     */
    public List<int[]> getAvailableMoves() {
        List<int[]> moves = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == Mark.EMPTY) {
                    moves.add(new int[]{r, c});
                }
            }
        }
        return moves;
    }

    /**
     * Checks if all 9 cells are occupied.
     */
    public boolean isFull() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == Mark.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Determines the winning mark (X or O), or Mark.EMPTY if no winner exists yet.
     */
    public Mark checkWinner() {
        int[][] winningLine = getWinningLine();
        if (winningLine == null) {
            return Mark.EMPTY;
        }
        return grid[winningLine[0][0]][winningLine[0][1]];
    }

    /**
     * Returns the 3 winning cell coordinates {{r1,c1}, {r2,c2}, {r3,c3}} or null if none.
     */
    public int[][] getWinningLine() {
        for (int[][] line : WINNING_LINES) {
            Mark first = grid[line[0][0]][line[0][1]];
            if (first != Mark.EMPTY
                    && first == grid[line[1][0]][line[1][1]]
                    && first == grid[line[2][0]][line[2][1]]) {
                return new int[][]{
                    {line[0][0], line[0][1]},
                    {line[1][0], line[1][1]},
                    {line[2][0], line[2][1]}
                };
            }
        }
        return null;
    }

    /**
     * Converts the board into a 3x3 String matrix suitable for JSON API responses.
     */
    public String[][] toSymbolMatrix() {
        String[][] matrix = new String[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                matrix[r][c] = grid[r][c].getSymbol();
            }
        }
        return matrix;
    }

    /**
     * Serializes the 3x3 grid into a 9-character snapshot string (using '-' for empty)
     * for compact storage in the H2 database.
     */
    public String toCompactSnapshot() {
        StringBuilder sb = new StringBuilder(SIZE * SIZE);
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                sb.append(grid[r][c] == Mark.EMPTY ? "-" : grid[r][c].getSymbol());
            }
        }
        return sb.toString();
    }

    private void validateCoordinates(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new InvalidMoveException(
                    String.format("Invalid board coordinates (%d, %d). Must be between 0 and %d.", row, col, SIZE - 1));
        }
    }
}
