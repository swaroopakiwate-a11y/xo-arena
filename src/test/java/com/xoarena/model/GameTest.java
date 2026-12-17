package com.xoarena.model;

import com.xoarena.ai.MinimaxMoveStrategy;
import com.xoarena.exception.InvalidMoveException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void pvpWinBlocksSubsequentMovesAndAllowsRestart() {
        Game game = new Game(
                new HumanPlayer("Alice", Mark.X),
                new HumanPlayer("Bob", Mark.O),
                GameMode.PVP,
                null
        );

        game.makeMove(0, 0); // X
        game.makeMove(1, 0); // O
        game.makeMove(0, 1); // X
        game.makeMove(1, 1); // O
        game.makeMove(0, 2); // X wins

        assertEquals(GameStatus.X_WON, game.getStatus());
        assertEquals("Alice", game.getWinner().getName());
        assertEquals(5, game.getMoveCount());

        // Prevent moves after match has ended
        assertThrows(InvalidMoveException.class, () -> game.makeMove(2, 2));

        // Restart clears board and restores active play
        game.restart();
        assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
        assertEquals(0, game.getMoveCount());
        assertEquals(Mark.X, game.getCurrentTurn());
    }

    @Test
    void pvcModeAutomaticallyTriggersAiOpeningWhenHumanPlaysO() {
        Game game = new Game(
                new ComputerPlayer("XO Bot", Mark.X, new MinimaxMoveStrategy()),
                new HumanPlayer("Challenger", Mark.O),
                GameMode.PVC,
                Difficulty.HARD
        );

        assertEquals(1, game.getMoveCount());
        assertEquals(Mark.O, game.getCurrentTurn());
        assertNotNull(game.getLastAiMove());
    }
}
