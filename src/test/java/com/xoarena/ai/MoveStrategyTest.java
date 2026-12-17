package com.xoarena.ai;

import com.xoarena.model.Board;
import com.xoarena.model.Mark;
import com.xoarena.model.MoveStrategy;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MoveStrategyTest {

    @Test
    void easyStrategyChoosesValidEmptyCell() {
        Board board = new Board();
        board.placeMark(1, 1, Mark.X);
        MoveStrategy easy = new EasyMoveStrategy(new Random(42));

        int[] move = easy.chooseMove(board, Mark.O);
        assertTrue(board.isCellEmpty(move[0], move[1]));
    }

    @Test
    void mediumStrategyWinsImmediatelyAndBlocksThreats() {
        MoveStrategy medium = new MediumMoveStrategy(new Random(7));

        // Immediate winning opportunity for O
        Board winBoard = new Board();
        winBoard.placeMark(0, 0, Mark.O);
        winBoard.placeMark(0, 1, Mark.O);
        winBoard.placeMark(2, 2, Mark.X);
        assertArrayEquals(new int[]{0, 2}, medium.chooseMove(winBoard, Mark.O));

        // Block opponent's winning threat
        Board blockBoard = new Board();
        blockBoard.placeMark(2, 0, Mark.X);
        blockBoard.placeMark(2, 1, Mark.X);
        blockBoard.placeMark(1, 1, Mark.O);
        assertArrayEquals(new int[]{2, 2}, medium.chooseMove(blockBoard, Mark.O));
    }

    @Test
    void minimaxNeverLosesAgainstAnyHumanSequence() {
        MoveStrategy minimax = new MinimaxMoveStrategy();
        // Verify every possible human opening move leads to AI win or draw when AI plays O
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Board board = new Board();
                board.placeMark(r, c, Mark.X);
                assertAiNeverLosesFromState(board, false, minimax);
            }
        }
    }

    private void assertAiNeverLosesFromState(Board board, boolean humanTurn, MoveStrategy minimax) {
        Mark winner = board.checkWinner();
        assertNotEquals(Mark.X, winner, "Minimax AI (O) should never lose!");
        if (winner == Mark.O || board.isFull()) {
            return;
        }

        if (humanTurn) {
            for (int[] move : board.getAvailableMoves()) {
                Board branch = new Board(board);
                branch.placeMark(move[0], move[1], Mark.X);
                assertAiNeverLosesFromState(branch, false, minimax);
            }
        } else {
            int[] aiMove = minimax.chooseMove(board, Mark.O);
            Board next = new Board(board);
            next.placeMark(aiMove[0], aiMove[1], Mark.O);
            assertAiNeverLosesFromState(next, true, minimax);
        }
    }
}
