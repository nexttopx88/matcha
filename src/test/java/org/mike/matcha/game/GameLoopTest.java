package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.GameCommand.JoinCommand;
import org.mike.matcha.protocol.GameSnapshot;

class GameLoopTest {

    @Test
    void startPublishesSnapshotsAndAppliesCommands() throws Exception {
        GameLoop gameLoop = new GameLoop(new Game());
        try {
            gameLoop.start();
            gameLoop.addCommand(new JoinCommand("p1"));

            GameSnapshot snapshot = waitForSnapshotWithPlayer(gameLoop, "p1", 2000);

            assertNotNull(snapshot);
            assertTrue(snapshot.tick() > 0);
            assertTrue(snapshot.players().stream().anyMatch(p -> p.playerId().equals("p1")));
        } finally {
            gameLoop.stop();
        }
    }

    private GameSnapshot waitForSnapshotWithPlayer(GameLoop gameLoop, String playerId, long timeoutMs)
            throws InterruptedException {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMs) {
            GameSnapshot snapshot = gameLoop.getGameSnapshot();
            if (snapshot != null && snapshot.players().stream().anyMatch(p -> p.playerId().equals(playerId))) {
                return snapshot;
            }
            Thread.sleep(25);
        }
        return gameLoop.getGameSnapshot();
    }
}
