package com.xoarena.model;

import com.xoarena.exception.InvalidMoveException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void detectsHorizontalWinnerAndWinningLine() {
        Board board = new Board();
        board.placeMark(1, 0, Mark.X);
        board.placeMark(1, 1, Mark.X);
        board.placeMark(1, 2, Mark.X);

        assertEquals(Mark.X, board.checkWinner());
        int[][] line = board.getWinningLine();
        assertNotNull(line);
        assertArrayEquals(new int[]{1, 0}, line[0]);
        assertArrayEquals(new int[]{1, 1}, line[1]);
        assertArrayEquals(new int[]{1, 2}, line[2]);
    }

    @Test
    void detectsVerticalAndDiagonalWinners() {
        Board vertical = new Board();
        vertical.placeMark(0, 2, Mark.O);
        vertical.placeMark(1, 2, Mark.O);
        vertical.placeMark(2, 2, Mark.O);
        assertEquals(Mark.O, vertical.checkWinner());

        Board diagonal = new Board();
        diagonal.placeMark(0, 2, Mark.X);
        diagonal.placeMark(1, 1, Mark.X);
        diagonal.placeMark(2, 0, Mark.X);
        assertEquals(Mark.X, diagonal.checkWinner());
    }

    @Test
    void detectsFullBoardDrawWithoutWinner() {
        Board board = new Board();
        // X O X
        // X O O
        // O X X
        board.placeMark(0, 0, Mark.X);
        board.placeMark(0, 1, Mark.O);
        board.placeMark(0, 2, Mark.X);
        board.placeMark(1, 0, Mark.X);
        board.placeMark(1, 1, Mark.O);
        board.placeMark(1, 2, Mark.O);
        board.placeMark(2, 0, Mark.O);
        board.placeMark(2, 1, Mark.X);
        board.placeMark(2, 2, Mark.X);

        assertTrue(board.isFull());
        assertEquals(Mark.EMPTY, board.checkWinner());
        assertNull(board.getWinningLine());
        assertTrue(board.getAvailableMoves().isEmpty());
    }

    @Test
    void rejectsDuplicateAndOutOfBoundsMoves() {
        Board board = new Board();
        board.placeMark(0, 0, Mark.X);

        assertThrows(InvalidMoveException.class, () -> board.placeMark(0, 0, Mark.O));
        assertThrows(InvalidMoveException.class, () -> board.placeMark(-1, 0, Mark.O));
        assertThrows(InvalidMoveException.class, () -> board.placeMark(0, 3, Mark.O));
        assertThrows(InvalidMoveException.class, () -> board.placeMark(1, 1, Mark.EMPTY));
    }

    @Test
    void copyConstructorProducesIndependentBoard() {
        Board original = new Board();
        original.placeMark(1, 1, Mark.X);

        Board copy = new Board(original);
        copy.placeMark(0, 0, Mark.O);

        assertEquals(Mark.EMPTY, original.getCell(0, 0));
        assertEquals(Mark.O, copy.getCell(0, 0));
    }
}
