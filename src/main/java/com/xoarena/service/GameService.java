package com.xoarena.service;

import com.xoarena.ai.EasyMoveStrategy;
import com.xoarena.ai.MediumMoveStrategy;
import com.xoarena.ai.MinimaxMoveStrategy;
import com.xoarena.dto.CreateGameRequest;
import com.xoarena.dto.GameResponse;
import com.xoarena.dto.LeaderboardEntryResponse;
import com.xoarena.dto.MatchHistoryResponse;
import com.xoarena.entity.MatchRecord;
import com.xoarena.entity.PlayerStats;
import com.xoarena.exception.GameNotFoundException;
import com.xoarena.model.ComputerPlayer;
import com.xoarena.model.Difficulty;
import com.xoarena.model.Game;
import com.xoarena.model.GameMode;
import com.xoarena.model.GameStatus;
import com.xoarena.model.HumanPlayer;
import com.xoarena.model.Mark;
import com.xoarena.model.MoveStrategy;
import com.xoarena.model.Player;
import com.xoarena.repository.MatchRecordRepository;
import com.xoarena.repository.PlayerStatsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service layer orchestrating XO Arena game sessions, AI strategy wiring,
 * server-side move validation, and H2 database persistence via Spring Data JPA.
 *
 * Java Concepts Demonstrated:
 * - COLLECTIONS: ConcurrentHashMap<String, Game> for thread-safe active session storage.
 * - POLYMORPHISM: Instantiates Player (HumanPlayer / ComputerPlayer) and MoveStrategy implementations.
 * - TRANSACTIONAL DATABASE CONNECTIVITY: Persists MatchRecord and PlayerStats atomically.
 */
@Service
public class GameService {

    private final Map<String, Game> activeGames = new ConcurrentHashMap<>();
    private final MatchRecordRepository matchRecordRepository;
    private final PlayerStatsRepository playerStatsRepository;

    public GameService(
            MatchRecordRepository matchRecordRepository,
            PlayerStatsRepository playerStatsRepository) {
        this.matchRecordRepository = matchRecordRepository;
        this.playerStatsRepository = playerStatsRepository;
    }

    /**
     * Initializes a new Tic-Tac-Toe game session and registers it in memory.
     */
    public GameResponse createGame(CreateGameRequest request) {
        GameMode mode = request.getMode();
        Difficulty difficulty = (mode == GameMode.PVC)
                ? (request.getDifficulty() != null ? request.getDifficulty() : Difficulty.MEDIUM)
                : null;

        Player playerX;
        Player playerO;

        if (mode == GameMode.PVP) {
            String nameX = sanitizeName(request.getPlayerXName(), "Player X");
            String nameO = sanitizeName(request.getPlayerOName(), "Player O");
            if (nameX.equalsIgnoreCase(nameO)) {
                nameO = nameO + " (O)";
            }
            playerX = new HumanPlayer(nameX, Mark.X);
            playerO = new HumanPlayer(nameO, Mark.O);
        } else {
            boolean humanPlaysO = "O".equalsIgnoreCase(request.getHumanMark());
            String humanName = sanitizeName(
                    humanPlaysO ? request.getPlayerOName() : request.getPlayerXName(),
                    "Challenger"
            );
            String botName = formatBotName(difficulty);
            MoveStrategy strategy = resolveStrategy(difficulty);

            if (humanPlaysO) {
                playerX = new ComputerPlayer(botName, Mark.X, strategy);
                playerO = new HumanPlayer(humanName, Mark.O);
            } else {
                playerX = new HumanPlayer(humanName, Mark.X);
                playerO = new ComputerPlayer(botName, Mark.O, strategy);
            }
        }

        Game game = new Game(playerX, playerO, mode, difficulty);
        activeGames.put(game.getId(), game);
        return GameResponse.from(game);
    }

    /**
     * Retrieves an active or recently finished game session by ID.
     */
    public GameResponse getGame(String gameId) {
        return GameResponse.from(findGameOrThrow(gameId));
    }

    /**
     * Validates and applies a player's move on the server, triggers AI response in PVC mode,
     * and persists the match outcome to H2 once the game concludes.
     */
    @Transactional
    public GameResponse makeMove(String gameId, int row, int col) {
        Game game = findGameOrThrow(gameId);
        game.makeMove(row, col);

        if (game.getStatus().isFinished() && !game.isPersisted()) {
            persistCompletedGame(game);
            game.markPersisted();
        }

        return GameResponse.from(game);
    }

    /**
     * Restarts an existing game session with the same players and mode.
     */
    public GameResponse restartGame(String gameId) {
        Game game = findGameOrThrow(gameId);
        game.restart();
        return GameResponse.from(game);
    }

    /**
     * Fetches the ranked leaderboard from H2, ordered by wins and win rate.
     */
    @Transactional(readOnly = true)
    public List<LeaderboardEntryResponse> getLeaderboard() {
        List<PlayerStats> allStats = playerStatsRepository.findAllByOrderByWinsDescWinRateDescGamesPlayedDesc();
        List<LeaderboardEntryResponse> entries = new ArrayList<>(allStats.size());
        for (int i = 0; i < allStats.size(); i++) {
            entries.add(new LeaderboardEntryResponse(i + 1, allStats.get(i)));
        }
        return entries;
    }

    /**
     * Fetches recent match history from H2, newest first.
     */
    @Transactional(readOnly = true)
    public List<MatchHistoryResponse> getMatchHistory() {
        return matchRecordRepository.findAllByOrderByPlayedAtDesc()
                .stream()
                .map(MatchHistoryResponse::new)
                .toList();
    }

    private void persistCompletedGame(Game game) {
        Player winner = game.getWinner();
        String winnerName = (winner != null) ? winner.getName() : "Draw";
        String winnerMark = (winner != null) ? winner.getMark().getSymbol() : "DRAW";
        LocalDateTime playedAt = game.getFinishedAt() != null ? game.getFinishedAt() : LocalDateTime.now();

        MatchRecord record = new MatchRecord(
                game.getId(),
                game.getPlayerX().getName(),
                game.getPlayerO().getName(),
                game.getMode(),
                game.getDifficulty(),
                game.getStatus(),
                winnerName,
                winnerMark,
                game.getMoveCount(),
                game.getBoard().toCompactSnapshot(),
                playedAt
        );
        matchRecordRepository.save(record);

        updatePlayerStats(game.getPlayerX(), game.getStatus(), Mark.X);
        updatePlayerStats(game.getPlayerO(), game.getStatus(), Mark.O);
    }

    private void updatePlayerStats(Player player, GameStatus status, Mark playerMark) {
        PlayerStats stats = playerStatsRepository
                .findByPlayerNameIgnoreCase(player.getName())
                .orElseGet(() -> new PlayerStats(player.getName(), player.isComputer()));

        if (status == GameStatus.DRAW) {
            stats.recordDraw();
        } else if ((status == GameStatus.X_WON && playerMark == Mark.X)
                || (status == GameStatus.O_WON && playerMark == Mark.O)) {
            stats.recordWin();
        } else {
            stats.recordLoss();
        }

        playerStatsRepository.save(stats);
    }

    private Game findGameOrThrow(String gameId) {
        Game game = activeGames.get(gameId);
        if (game == null) {
            throw new GameNotFoundException(gameId);
        }
        return game;
    }

    private MoveStrategy resolveStrategy(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> new EasyMoveStrategy();
            case MEDIUM -> new MediumMoveStrategy();
            case HARD -> new MinimaxMoveStrategy();
        };
    }

    private String formatBotName(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> "XO Bot (Easy)";
            case MEDIUM -> "XO Bot (Medium)";
            case HARD -> "XO Bot (Minimax)";
        };
    }

    private String sanitizeName(String rawName, String fallback) {
        if (rawName == null || rawName.isBlank()) {
            return fallback;
        }
        String trimmed = rawName.trim();
        return trimmed.length() > 30 ? trimmed.substring(0, 30) : trimmed;
    }
}
