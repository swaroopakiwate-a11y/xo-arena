package com.xoarena.ai;

import com.xoarena.model.Board;
import com.xoarena.model.Difficulty;
import com.xoarena.model.Mark;
import com.xoarena.model.MoveStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Medium AI Strategy: uses tactical heuristics rather than full game-tree search.
 * 1. Take an immediate winning move if available.
 * 2. Block the opponent's immediate winning threat.
 * 3. Prefer the center cell (1,1).
 * 4. Prefer a random open corner, otherwise pick any remaining open cell.
 *
 * This makes Medium feel smart and reactive while remaining beatable via forks.
 */
public class MediumMoveStrategy implements MoveStrategy {

    private static final int[][] CORNERS = {{0, 0}, {0, 2}, {2, 0}, {2, 2}};
    private final Random random;

    public MediumMoveStrategy() {
        this(new Random());
    }

    public MediumMoveStrategy(Random random) {
        this.random = random;
    }

    @Override
    public int[] chooseMove(Board board, Mark aiMark) {
        List<int[]> available = board.getAvailableMoves();
        if (available.isEmpty()) {
            throw new IllegalStateException("No available moves left on the board.");
        }

        // 1. Win immediately if possible
        int[] winningMove = findTacticalMove(board, aiMark, available);
        if (winningMove != null) {
            return winningMove;
        }

        // 2. Block opponent's immediate winning move
        int[] blockingMove = findTacticalMove(board, aiMark.opposite(), available);
        if (blockingMove != null) {
            return blockingMove;
        }

        // 3. Control center if free
        if (board.isCellEmpty(1, 1)) {
            return new int[]{1, 1};
        }

        // 4. Prefer corners
        List<int[]> openCorners = new ArrayList<>();
        for (int[] corner : CORNERS) {
            if (board.isCellEmpty(corner[0], corner[1])) {
                openCorners.add(corner);
            }
        }
        if (!openCorners.isEmpty()) {
            return openCorners.get(random.nextInt(openCorners.size()));
        }

        // 5. Fallback to any remaining move
        return available.get(random.nextInt(available.size()));
    }

    private int[] findTacticalMove(Board board, Mark targetMark, List<int[]> available) {
        for (int[] move : available) {
            board.placeMark(move[0], move[1], targetMark);
            boolean wins = board.checkWinner() == targetMark;
            board.clearCell(move[0], move[1]);
            if (wins) {
                return move;
            }
        }
        return null;
    }

    @Override
    public Difficulty getDifficulty() {
        return Difficulty.MEDIUM;
    }
}
