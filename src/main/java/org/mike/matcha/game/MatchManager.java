package org.mike.matcha.game;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.protocol.MatchSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MatchManager {
    private static final Logger logger = LoggerFactory.getLogger(MatchManager.class);

    private final ScheduledExecutorService scheduler =
        Executors.newScheduledThreadPool(4);
    private final Map<String, Player> playerIdToPlayer = new HashMap<>();
    private final Map<String, Match> matchIdToMatch = new HashMap<>();
    private final Map<String, String> playerIdToMatchId = new HashMap<>();
    private int nextMatch = 0;
    private final long periodMs = 50;

    public synchronized void addPlayer(Player player) {
        playerIdToPlayer.put(player.getPlayerId(), player);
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

    public synchronized String createMatch(String name, String desc) {
        return createMatch(UUID.randomUUID().toString(), name, desc);
    }

    public synchronized String createMatch(String matchId, String name, String desc) {
        Match match = new Match(matchId, name, desc);
        matchIdToMatch.put(match.getMatchId(), match);
        return matchId;
    }

    public synchronized void joinMatch(String matchId, String playerId) {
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

    public synchronized void removeMatch(String matchId) {
        matchIdToMatch.remove(matchId);
    }

    public Collection<Match> getMatches() {
        return List.copyOf(matchIdToMatch.values());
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

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            updateMatch();
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    private synchronized void updateMatch() {
        Match[] matches = matchIdToMatch.values().toArray(Match[]::new);
        if (matches.length == 0) {
            nextMatch = 0;
            return;
        }
        Match match = matches[nextMatch];
        match.updateMatch();
        nextMatch = (nextMatch + 1) % matchIdToMatch.size();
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

    public void stop() {
        scheduler.shutdown();
    }
}
