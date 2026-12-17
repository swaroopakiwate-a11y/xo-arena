package com.xoarena.model;

import com.xoarena.exception.InvalidMoveException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Represents a complete Tic-Tac-Toe match session, coordinating Board state,
 * Player turns, server-side move validation, winner/draw detection, and AI turns.
 *
 * Java Concepts Demonstrated:
 * - ENCAPSULATION & OBJECT COMPOSITION: Combines Board, Player subclasses, and Collections.
 * - COLLECTIONS: Tracks sequential move history in a List<String>.
 * - POLYMORPHISM: Uses Player references (HumanPlayer / ComputerPlayer) uniformly.
 */
public class Game {

    private final String id;
    private final Board board;
    private final Player playerX;
    private final Player playerO;
    private final GameMode mode;
    private final Difficulty difficulty;
    private final LocalDateTime createdAt;

    private Mark currentTurn;
    private GameStatus status;
    private int moveCount;
    private int[][] winningLine;
    private int[] lastAiMove;
    private final List<String> moveLog;
    private LocalDateTime finishedAt;
    private boolean persisted;

    public Game(Player playerX, Player playerO, GameMode mode, Difficulty difficulty) {
        this.id = UUID.randomUUID().toString();
        this.board = new Board();
        this.playerX = playerX;
        this.playerO = playerO;
        this.mode = mode;
        this.difficulty = difficulty;
        this.createdAt = LocalDateTime.now();
        this.moveLog = new ArrayList<>();
        resetState();
        triggerComputerOpeningMoveIfNeeded();
    }

    /**
     * Resets the board and match flags for a fresh round while preserving players and mode.
     */
    public final void restart() {
        board.reset();
        resetState();
        triggerComputerOpeningMoveIfNeeded();
    }

    private void resetState() {
        this.currentTurn = Mark.X;
        this.status = GameStatus.IN_PROGRESS;
        this.moveCount = 0;
        this.winningLine = null;
        this.lastAiMove = null;
        this.moveLog.clear();
        this.finishedAt = null;
        this.persisted = false;
    }

    /**
     * If Player X is a ComputerPlayer (e.g., human chose to play as O),
     * automatically plays the opening AI move.
     */
    public final void triggerComputerOpeningMoveIfNeeded() {
        if (!status.isFinished()
                && moveCount == 0
                && getActivePlayer() instanceof ComputerPlayer computerPlayer) {
            int[] aiCoords = computerPlayer.chooseNextMove(new Board(board));
            this.lastAiMove = aiCoords;
            applyMove(aiCoords[0], aiCoords[1], computerPlayer);
        }
    }

    /**
     * Executes a validated move for the active player, checks win/draw conditions,
     * and if in Player vs Computer mode, automatically triggers the ComputerPlayer's reply.
     */
    public synchronized void makeMove(int row, int col) {
        if (status.isFinished()) {
            throw new InvalidMoveException("Cannot make a move after the game has already ended.");
        }

        Player activePlayer = getActivePlayer();
        if (activePlayer.isComputer()) {
            throw new InvalidMoveException("It is currently the computer's turn.");
        }

        this.lastAiMove = null;
        applyMove(row, col, activePlayer);

        // If the match continues and the next player is a ComputerPlayer, compute AI move
        if (!status.isFinished() && getActivePlayer() instanceof ComputerPlayer computerPlayer) {
            int[] aiCoords = computerPlayer.chooseNextMove(new Board(board));
            this.lastAiMove = aiCoords;
            applyMove(aiCoords[0], aiCoords[1], computerPlayer);
        }
    }

    private void applyMove(int row, int col, Player player) {
        board.placeMark(row, col, player.getMark());
        moveCount++;
        moveLog.add(String.format("%s (%s) -> [%d,%d]", player.getName(), player.getMark().getSymbol(), row, col));

        int[][] detectedWin = board.getWinningLine();
        if (detectedWin != null) {
            this.winningLine = detectedWin;
            this.status = (player.getMark() == Mark.X) ? GameStatus.X_WON : GameStatus.O_WON;
            this.finishedAt = LocalDateTime.now();
            return;
        }

        if (board.isFull()) {
            this.status = GameStatus.DRAW;
            this.finishedAt = LocalDateTime.now();
            return;
        }

        this.currentTurn = currentTurn.opposite();
    }

    public Player getActivePlayer() {
        return (currentTurn == Mark.X) ? playerX : playerO;
    }

    public Player getWinner() {
        if (status == GameStatus.X_WON) {
            return playerX;
        }
        if (status == GameStatus.O_WON) {
            return playerO;
        }
        return null;
    }

    public String getId() {
        return id;
    }

    public Board getBoard() {
        return board;
    }

    public Player getPlayerX() {
        return playerX;
    }

    public Player getPlayerO() {
        return playerO;
    }

    public GameMode getMode() {
        return mode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Mark getCurrentTurn() {
        return currentTurn;
    }

    public GameStatus getStatus() {
        return status;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public int[][] getWinningLine() {
        return winningLine;
    }

    public int[] getLastAiMove() {
        return lastAiMove;
    }

    public List<String> getMoveLog() {
        return Collections.unmodifiableList(moveLog);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public boolean isPersisted() {
        return persisted;
    }

    public void markPersisted() {
        this.persisted = true;
    }
}
