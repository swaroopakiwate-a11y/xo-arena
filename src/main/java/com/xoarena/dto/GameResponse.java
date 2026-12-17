package com.xoarena.dto;

import com.xoarena.model.Difficulty;
import com.xoarena.model.Game;
import com.xoarena.model.GameMode;
import com.xoarena.model.GameStatus;

import java.util.List;

/**
 * Read-only REST response DTO serializing the authoritative server-side game state.
 */
public class GameResponse {

    private final String gameId;
    private final String[][] board;
    private final String playerXName;
    private final String playerOName;
    private final boolean playerXComputer;
    private final boolean playerOComputer;
    private final GameMode mode;
    private final Difficulty difficulty;
    private final String currentTurn;
    private final String activePlayerName;
    private final GameStatus status;
    private final String winnerName;
    private final String winnerMark;
    private final int[][] winningLine;
    private final int[] lastAiMove;
    private final int moveCount;
    private final List<String> moveLog;

    private GameResponse(Game game) {
        this.gameId = game.getId();
        this.board = game.getBoard().toSymbolMatrix();
        this.playerXName = game.getPlayerX().getName();
        this.playerOName = game.getPlayerO().getName();
        this.playerXComputer = game.getPlayerX().isComputer();
        this.playerOComputer = game.getPlayerO().isComputer();
        this.mode = game.getMode();
        this.difficulty = game.getDifficulty();
        this.currentTurn = game.getCurrentTurn().getSymbol();
        this.activePlayerName = game.getStatus().isFinished() ? null : game.getActivePlayer().getName();
        this.status = game.getStatus();
        this.winnerName = game.getWinner() != null ? game.getWinner().getName() : null;
        this.winnerMark = game.getWinner() != null ? game.getWinner().getMark().getSymbol() : null;
        this.winningLine = game.getWinningLine();
        this.lastAiMove = game.getLastAiMove();
        this.moveCount = game.getMoveCount();
        this.moveLog = game.getMoveLog();
    }

    public static GameResponse from(Game game) {
        return new GameResponse(game);
    }

    public String getGameId() {
        return gameId;
    }

    public String[][] getBoard() {
        return board;
    }

    public String getPlayerXName() {
        return playerXName;
    }

    public String getPlayerOName() {
        return playerOName;
    }

    public boolean isPlayerXComputer() {
        return playerXComputer;
    }

    public boolean isPlayerOComputer() {
        return playerOComputer;
    }

    public GameMode getMode() {
        return mode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getCurrentTurn() {
        return currentTurn;
    }

    public String getActivePlayerName() {
        return activePlayerName;
    }

    public GameStatus getStatus() {
        return status;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public String getWinnerMark() {
        return winnerMark;
    }

    public int[][] getWinningLine() {
        return winningLine;
    }

    public int[] getLastAiMove() {
        return lastAiMove;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public List<String> getMoveLog() {
        return moveLog;
    }
}
