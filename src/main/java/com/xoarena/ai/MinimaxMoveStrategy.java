package com.xoarena.ai;

import com.xoarena.model.Board;
import com.xoarena.model.Difficulty;
import com.xoarena.model.Mark;
import com.xoarena.model.MoveStrategy;

import java.util.List;

/**
 * Hard AI Strategy: Unbeatable AI powered by the Minimax algorithm with Alpha-Beta pruning.
 *
 * Algorithm Explanation:
 * - Recursively explores all legal future board states.
 * - Maximizes score when it is the AI's turn (+10 - depth for AI win).
 * - Minimizes score when simulating the human opponent's turn (depth - 10 for opponent win).
 * - Depth weighting guarantees the AI chooses the fastest win and delays any loss.
 * - Alpha-beta pruning skips branches that cannot affect the optimal decision.
 */
public class MinimaxMoveStrategy implements MoveStrategy {

    @Override
    public int[] chooseMove(Board board, Mark aiMark) {
        List<int[]> available = board.getAvailableMoves();
        if (available.isEmpty()) {
            throw new IllegalStateException("No available moves left on the board.");
        }

        // Fast-path optimal opening if AI moves first on an empty board
        if (available.size() == Board.SIZE * Board.SIZE) {
            return new int[]{1, 1};
        }

        Board simulation = new Board(board);
        Mark opponentMark = aiMark.opposite();

        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = available.get(0);

        for (int[] move : available) {
            simulation.placeMark(move[0], move[1], aiMark);
            int score = minimax(simulation, 0, false, aiMark, opponentMark, Integer.MIN_VALUE, Integer.MAX_VALUE);
            simulation.clearCell(move[0], move[1]);

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int minimax(
            Board board,
            int depth,
            boolean isMaximizing,
            Mark aiMark,
            Mark opponentMark,
            int alpha,
            int beta) {

        Mark winner = board.checkWinner();
        if (winner == aiMark) {
            return 10 - depth;
        }
        if (winner == opponentMark) {
            return depth - 10;
        }
        if (board.isFull()) {
            return 0;
        }

        List<int[]> available = board.getAvailableMoves();

        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (int[] move : available) {
                board.placeMark(move[0], move[1], aiMark);
                int eval = minimax(board, depth + 1, false, aiMark, opponentMark, alpha, beta);
                board.clearCell(move[0], move[1]);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int[] move : available) {
                board.placeMark(move[0], move[1], opponentMark);
                int eval = minimax(board, depth + 1, true, aiMark, opponentMark, alpha, beta);
                board.clearCell(move[0], move[1]);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return minEval;
        }
    }

    @Override
    public Difficulty getDifficulty() {
        return Difficulty.HARD;
    }
}
