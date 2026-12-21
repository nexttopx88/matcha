package org.mike.matcha.game;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.game.MatchCommand.JoinCommand;
import org.mike.matcha.game.MatchCommand.LeaveCommand;
import org.mike.matcha.game.MatchCommand.MoveCommand;
import org.mike.matcha.game.Player.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class MatchManager {
    private static final Logger logger = LoggerFactory.getLogger(MatchManager.class);

    private final ScheduledExecutorService scheduler =
        Executors.newScheduledThreadPool(4);
    private final Map<String, Player> playerIdToPlayer = new HashMap<>();
    private final Map<String, Match> matchIdToMatch = new HashMap<>();
    private final Map<String, String> playerIdToMatchId = new HashMap<>();
    private final Map<String, ScheduledFuture<?>> matchIdToFuture = new HashMap<>();
    private final long periodMs = 50;

    private final ScheduledExecutorService snapshotScheduler =
        Executors.newSingleThreadScheduledExecutor();

    private Map<String, Match> matchSnapshots;

    public synchronized String createMatch(String name, String desc) {
        String matchId = UUID.randomUUID().toString();
        Match match = new Match(matchId, name, desc);
        matchIdToMatch.put(match.getMatchId(), match);
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
            () -> {
                match.updateMatch();
            },
            0,
            periodMs, 
            TimeUnit.MILLISECONDS
        );
        matchIdToFuture.put(matchId, future);

        return matchId;
    }

    public synchronized void removeMatch(String matchId) {
        Match match = matchIdToMatch.get(matchId);
        if (match == null) {
            logger.error("Match not found for player removal: {}", matchId);
            return;
        }

        for (Player p : match.getPlayers()) {
            playerIdToMatchId.remove(p.getPlayerId());
        }

        matchIdToMatch.remove(matchId);
        ScheduledFuture<?> future = matchIdToFuture.remove(matchId);
        if (future != null) {
            future.cancel(false);
        }
    }

    public synchronized Collection<Match> getMatches() {
        return List.copyOf(matchIdToMatch.values());
    }

    public synchronized void addPlayer(String playerId) {
        Player player = new Player(playerId, new Player.Position(12.0f, 12.0f));
        playerIdToPlayer.put(playerId, player);
    }

    public synchronized void joinMatch(String matchId, String playerId) {
        Player player = playerIdToPlayer.get(playerId);
        if (player == null) {
            logger.error("Player not found for join operation: {}", playerId);
            return;
        }
        
        if (playerIdToMatchId.containsKey(playerId)) {
            String currentMatchId = playerIdToMatchId.get(playerId);
            leaveMatch(currentMatchId, playerId);
        }

        Match match = matchIdToMatch.get(matchId);
        if (match == null) {
            logger.error("Match not found: {}", matchId);
            return;
        }

        JoinCommand joinCommand = new JoinCommand(matchId, player);
        routeCommand(matchId, joinCommand);
        playerIdToMatchId.put(playerId, matchId);
    }

    public synchronized void removePlayer(String playerId) {
        playerIdToPlayer.remove(playerId);
        String matchId = playerIdToMatchId.get(playerId);
        if (matchId != null) {
            leaveMatch(matchId, playerId);
            playerIdToMatchId.remove(playerId);
        }
    }

    public synchronized void leaveMatch(String matchId, String playerId) {
        LeaveCommand leaveCommand = new LeaveCommand(matchId, playerId);
        routeCommand(matchId, leaveCommand);
        playerIdToMatchId.remove(playerId);
    }

    public void move(String matchId, String playerId, float dx, float dy) {
        MoveCommand moveCommand = new MoveCommand(playerId, new Direction(dx, dy));
        routeCommand(matchId, moveCommand);
    }

    public synchronized void routeCommand(String matchId, MatchCommand command) {
        Match match = matchIdToMatch.get(matchId);
        if (match == null) {
            logger.error("Match {} not round for command routing", matchId);
            return;
        }

        match.addCommand(command);
    }

    public synchronized void updateMatchSnapshots() {
        Map<String, Match> snapshots = new java.util.HashMap<>();
        for (Match match : matchIdToMatch.values()) {
            Match matchSnapshot = match.getSnapshot();
            if (snapshots != null) {
                snapshots.put(match.getMatchId(), matchSnapshot);
            }
        }

        this.matchSnapshots = snapshots;
    }

    public Map<String, Match> getMatchSnapshots() {
        return this.matchSnapshots;
    }

	@PostConstruct
	public void startSnapshotLoop() {
        int periodMs = 50;
        snapshotScheduler.scheduleAtFixedRate(() -> {
            try {
                updateMatchSnapshots();
            } catch (Exception e) {
                logger.error("Snapshot loop exception: ", e);
            }
        }, 50, periodMs, TimeUnit.MILLISECONDS);
	}

    @PreDestroy
    public void stopBroadcastScheduler() {
        snapshotScheduler.close();
    }
}
