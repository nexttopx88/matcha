package org.mike.matcha.game;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.protocol.GameSnapshot;
import org.mike.matcha.protocol.PlayerDo;
import org.springframework.stereotype.Component;

@Component
public class GameLoop {
    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor();
    private final Queue<GameCommand> commandQueue = new LinkedBlockingQueue<>();
    private final Game game;
    private final long periodMs = 50;

    private volatile GameSnapshot gameSnapshot;
    private long tick = 0;
    private long lastTime = System.currentTimeMillis();

    public GameLoop(Game game) {
        this.game = game;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            int n = commandQueue.size();
            for (int i = 0; i < n; i++) {
                GameCommand c = commandQueue.remove();
                c.execute(game);
            }

            long currTime = System.currentTimeMillis();
            float dt = currTime - lastTime;
            lastTime = currTime;
            dt /= 1000;
            game.update(dt);
            tick++;
            publishSnapshot();
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    public void addCommand(GameCommand command) {
        commandQueue.add(command);
    }

    private void publishSnapshot() {
        List<PlayerDo> playerDos = game.getPlayers().stream()
            .map(p -> new PlayerDo(
                p.getPlayerId(),
                p.getPosition().x(),
                p.getPosition().y()
            )).toList();
        this.gameSnapshot = new GameSnapshot("state", tick, playerDos);
    }

    public GameSnapshot getGameSnapshot() {
        return gameSnapshot;
    }

    public void stop() {
        scheduler.shutdown();
    }
}
