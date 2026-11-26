package org.mike.matcha.game;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.protocol.MatchSnapshot;
import org.mike.matcha.protocol.PlayerDo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class GameLoop {
    private static final Logger logger = LoggerFactory.getLogger(GameLoop.class);

    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor();
    private final Queue<GameCommand> commandQueue = new LinkedBlockingQueue<>();
    private final MatchManager game;
    private final long periodMs = 50;

    private Map<String, MatchSnapshot> matchSnapshots;
    private long tick = 0;
    private long lastTimeNanos;

    public GameLoop(MatchManager game) {
        this.game = game;
    }

    public void start() {
        lastTimeNanos = System.nanoTime();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int n = commandQueue.size();
                for (int i = 0; i < n; i++) {
                    GameCommand c = commandQueue.remove();
                    c.execute(game);
                }

                long currTimeNanos = System.nanoTime();
                float dt = currTimeNanos - lastTimeNanos;
                lastTimeNanos = currTimeNanos;
                dt /= 1_000_000_000;
                game.update(dt);
                tick++;
                publishMatchSnapshots();
            } catch (Exception e) {
                logger.error("Game loop exception: ", e);
            }
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    public void addCommand(GameCommand command) {
        commandQueue.add(command);
    }

    private void publishMatchSnapshots() {
        this.matchSnapshots = new HashMap<String, MatchSnapshot>();
        for (Match match : game.getMatches()) {
            List<PlayerDo> playerDos = new ArrayList<PlayerDo>();
            for (Player p : match.getPlayers()) {
                playerDos.add(new PlayerDo(p.getPlayerId(), p.getPosition().x(), p.getPosition().y()));
            }
            matchSnapshots.put(match.getMatchId(), new MatchSnapshot("state", tick, match.getMatchId(), playerDos));
        }
    }

    public Map<String, MatchSnapshot> getMatchSnapshots() {
        return this.matchSnapshots;
    }

    public Collection<Match> getMatches() {
        return game.getMatches();
    }

    public void stop() {
        scheduler.shutdown();
    }
}
