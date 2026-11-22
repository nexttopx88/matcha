package org.mike.matcha.game;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class GameLoop {
    
    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor();

    // TODO: use concurrent collection
    private Queue<GameCommand> commandQueue = new ConcurrentLinkedQueue<>();

    @Autowired 
    public Game game;

    public void start() {
        long periodMs = 50;
        scheduler.scheduleAtFixedRate(() -> {
            // drain commands
            // apply to game
            // - join: create new player and add to game instance
            //     return new player id
            // - leave: remove player from game instance
            // - move: apply movement to specific player
            // advance simulation 50 ms
            // snapshot of current game state
            // broadcast state
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    public void addCommand(GameCommand command) {
        commandQueue.add(command);
    }

    public void stop() {
        scheduler.shutdown();
    }
}
