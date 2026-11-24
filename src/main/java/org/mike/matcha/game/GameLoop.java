package org.mike.matcha.game;

import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.data.GameStateDo;
import org.mike.matcha.data.PlayerDo;
import org.springframework.stereotype.Component;

@Component
public class GameLoop {
    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor();

    private final Queue<GameCommand> commandQueue = new LinkedBlockingQueue<>();

    public final Game game;

    public GameStateDo gameSnapshot;

    public GameLoop(Game game) {
        this.game = game;
    }

    public void start() {
        long periodMs = 50;
        scheduler.scheduleAtFixedRate(() -> {
            // drain commands
            // apply to game
            // advance simulation 50 ms
            // snapshot of current game state
            // broadcast state
            int n = commandQueue.size();
            for (int i = 0; i < n; i++) {
                GameCommand c = commandQueue.remove();
                c.execute(game);
            }

            game.update(50);
            publishSnapshot();
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    public void addCommand(GameCommand command) {
        commandQueue.add(command);
    }

    public void publishSnapshot() {
        List<PlayerDo> playerDos = game.getPlayers().stream()
            .map(p -> new PlayerDo(
                p.getPlayerId(),
                p.getPosition().x(),
                p.getPosition().y()
            )).toList();
        this.gameSnapshot = new GameStateDo("state", 50, playerDos);
    }

    public GameStateDo getGameSnapshot() {
        return gameSnapshot;
    }

    public void stop() {
        scheduler.shutdown();
    }
}
