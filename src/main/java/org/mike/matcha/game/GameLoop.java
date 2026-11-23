package org.mike.matcha.game;

import java.util.Collection;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;

@Component
public class GameLoop {
    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor();

    private final Queue<GameCommand> commandQueue = new LinkedBlockingQueue<>();

    public final Game game;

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
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    public void addCommand(GameCommand command) {
        commandQueue.add(command);
    }

    public Collection<Player> getGameSnapshot() {
        return game.getPlayers();
    }

    public void stop() {
        scheduler.shutdown();
    }
}
