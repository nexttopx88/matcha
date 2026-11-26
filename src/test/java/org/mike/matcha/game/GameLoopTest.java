package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.GameCommand.CreateMatchCommand;
import org.mike.matcha.game.GameCommand.JoinCommand;
import org.mike.matcha.protocol.MatchSnapshot;

class GameLoopTest {

    @Test
    void startPublishesMatchSnapshotsAndAppliesCommands() throws Exception {
        GameLoop gameLoop = new GameLoop(new MatchManager());
        String matchId = "m1";
        String playerId = "p1";
        try {
            gameLoop.start();
            gameLoop.addCommand(new CreateMatchCommand(matchId, "Match 1", "desc"));
            gameLoop.addCommand(new JoinCommand(matchId, playerId));

            MatchSnapshot snapshot = waitForSnapshotWithPlayer(gameLoop, matchId, playerId, 2000);

            assertNotNull(snapshot);
            assertTrue(snapshot.tick() > 0);
            assertTrue(snapshot.playerDos().stream().anyMatch(p -> p.playerId().equals(playerId)));
        } finally {
            gameLoop.stop();
        }
    }

    private MatchSnapshot waitForSnapshotWithPlayer(
            GameLoop gameLoop,
            String matchId,
            String playerId,
            long timeoutMs)
            throws InterruptedException {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMs) {
            Map<String, MatchSnapshot> snapshots = gameLoop.getMatchSnapshots();
            MatchSnapshot snapshot = snapshots == null ? null : snapshots.get(matchId);
            if (snapshot != null && snapshot.playerDos().stream().anyMatch(p -> p.playerId().equals(playerId))) {
                return snapshot;
            }
            Thread.sleep(25);
        }
        Map<String, MatchSnapshot> snapshots = gameLoop.getMatchSnapshots();
        return snapshots == null ? null : snapshots.get(matchId);
    }
}
