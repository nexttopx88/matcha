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

import org.mike.matcha.protocol.MatchSnapshot;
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
        matchIdToMatch.remove(matchId);
        ScheduledFuture<?> future = matchIdToFuture.remove(matchId);
        if (future != null) {
            future.cancel(false);
        }
    }

    public Collection<Match> getMatches() {
        return List.copyOf(matchIdToMatch.values());
    }

    public synchronized void addPlayer(Player player) {
        playerIdToPlayer.put(player.getPlayerId(), player);
    }

    public synchronized void joinMatch(String matchId, String playerId) {
        if (playerIdToMatchId.containsKey(playerId)) {
            removePlayer(playerId);
        }

        Player player = playerIdToPlayer.get(playerId);
        if (player == null) {
            logger.error("Player not found: {}", playerId);
            return;
        }

        Match match = matchIdToMatch.get(matchId);
        if (match == null) {
            logger.error("Match not found: {}", matchId);
            return;
        }

        match.addPlayer(player);
        playerIdToMatchId.put(playerId, matchId);
    }

    public synchronized void removePlayer(String playerId) {
        playerIdToPlayer.remove(playerId);
        String matchId = playerIdToMatchId.get(playerId);
        if (matchId != null) {
            Match match = matchIdToMatch.get(matchId);
            if (match != null) {
                match.removePlayer(playerId);
            }
            playerIdToMatchId.remove(playerId);
        }
    }

    public void addCommand(String playerId, MatchCommand command) {
        String matchId = playerIdToMatchId.get(playerId);
        if (matchId == null) {
            logger.error("MatchId not found for playerId {}", playerId);
            return;
        }

        Match match = matchIdToMatch.get(matchId);
        if (match == null) {
            logger.error("Match not found for matchId {}", matchId);
            return;
        }

        match.addCommand(command);
    }

    public Map<String, MatchSnapshot> getMatchSnapshots() {
        Map<String, MatchSnapshot> snapshots = new java.util.HashMap<>();
        for (Match match : matchIdToMatch.values()) {
            MatchSnapshot snapshot = match.getSnapshot();
            if (snapshot != null) {
                snapshots.put(match.getMatchId(), snapshot);
            }
        }
        return snapshots;
    }

    @PostConstruct
    public void start() {
        logger.info("MatchManager started");
    }

    @PreDestroy
    public void stop() {
        scheduler.shutdown();
    }
}
