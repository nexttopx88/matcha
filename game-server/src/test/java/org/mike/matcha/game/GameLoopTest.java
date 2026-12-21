package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class GameLoopTest {

    @Test
    void managerPublishesMatchSnapshots() throws InterruptedException {
        MatchManager manager = new MatchManager();
        String matchId = manager.createMatch("Match 1", "desc");
        manager.addPlayer("p1");
        manager.joinMatch(matchId, "p1");

        try {
            manager.startSnapshotLoop();
            Match snapshot = waitForSnapshot(manager, matchId, 2000);

            assertNotNull(snapshot);
            assertTrue(snapshot.getTick() > 0);
            assertTrue(snapshot.getPlayers().stream()
                .anyMatch(p -> p.getPlayerId().equals("p1")));
        } finally {
            manager.stopBroadcastScheduler();
        }
    }

    private Match waitForSnapshot(MatchManager manager, String matchId, long timeoutMs)
            throws InterruptedException {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMs) {
            manager.updateMatchSnapshots();
            Map<String, Match> snapshots = manager.getMatchSnapshots();
            if (snapshots == null) {
                Thread.sleep(25);
                continue;
            }
            Match snapshot = snapshots.get(matchId);
            if (snapshot != null && snapshot.getPlayers().stream()
                    .anyMatch(p -> p.getPlayerId().equals("p1"))) {
                return snapshot;
            }

            Thread.sleep(25);
        }

        Map<String, Match> snapshots = manager.getMatchSnapshots();
        return snapshots == null ? null : snapshots.get(matchId);
    }
}
