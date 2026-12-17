package com.xoarena.ai;

import com.xoarena.model.Board;
import com.xoarena.model.Difficulty;
import com.xoarena.model.Mark;
import com.xoarena.model.MoveStrategy;

import java.util.List;
import java.util.Random;

/**
 * Easy AI Strategy: selects uniformly at random from all open board cells.
 *
 * Java Concepts Demonstrated:
 * - INTERFACE IMPLEMENTATION: Implements MoveStrategy.
 * - COLLECTIONS: Iterates/selects from List<int[]>.
 */
public class EasyMoveStrategy implements MoveStrategy {

    private final Random random;

    public EasyMoveStrategy() {
        this(new Random());
    }

    public EasyMoveStrategy(Random random) {
        this.random = random;
    }

    @Override
    public int[] chooseMove(Board board, Mark aiMark) {
        List<int[]> available = board.getAvailableMoves();
        if (available.isEmpty()) {
            throw new IllegalStateException("No available moves left on the board.");
        }
        return available.get(random.nextInt(available.size()));
    }

    @Override
    public Difficulty getDifficulty() {
        return Difficulty.EASY;
    }
}
