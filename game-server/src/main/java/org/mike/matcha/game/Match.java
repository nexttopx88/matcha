package org.mike.matcha.game;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;
import org.mike.matcha.protocol.MatchSnapshot;
import org.mike.matcha.protocol.PlayerState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Match {
    private static final Logger logger = LoggerFactory.getLogger(Match.class);

    private final String matchId;
    private final String name;
    private final String desc;
    private final Map<String, Player> playerMap = new ConcurrentHashMap<String, Player>();
    private final Queue<MatchCommand> commandQueue = new LinkedBlockingQueue<>();
    private final int arenaWidth = 800;
    private final int arenaHeight = 600;
    private final int avatarRadius = 12; 
    private final float speed = 200.0f;

    private long lastTimeNanos;
    private long tick = 0;
    private volatile MatchSnapshot matchSnapshot;

    public Match(String matchId, String name, String desc) {
        this.matchId = matchId;
        this.name = name;
        this.desc = desc;
        this.lastTimeNanos = System.nanoTime();
    }

    public String getMatchId() {
        return matchId;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    public void addPlayer(Player p) {
        playerMap.put(p.getPlayerId(), p);
    }

    public void removePlayer(String playerId) {
        playerMap.remove(playerId);
    }

    public Player getPlayer(String playerId) {
        return playerMap.get(playerId);
    }

    public Collection<Player> getPlayers() {
        return playerMap.values();
    }

    public void addCommand(MatchCommand command) {
        this.commandQueue.add(command);
    }

    public void updatePlayerDirection(String playerId, Direction direction) {
        Player p = playerMap.get(playerId);
        if (p == null) {
            logger.debug("Stale move command for playerId: "+playerId);
            return;
        }

        p.setDirection(direction);
    }

    public void updateMatch() {
        try {
            int n = commandQueue.size();
            for (int i = 0; i < n; i++) {
                MatchCommand c = commandQueue.poll();
                if (c != null) {
                    c.execute(this);
                }
            }

            long currTimeNanos = System.nanoTime();
            float dt = currTimeNanos - lastTimeNanos;
            lastTimeNanos = currTimeNanos;
            dt /= 1_000_000_000;
            updatePlayers(dt);
            tick++;
            publishSnapshot();
        } catch (Exception e) {
            logger.error("Update match exception: ", e);
        }
    }

    private void updatePlayers(float dt) {
        for (Player p : playerMap.values()) {
            Position oldPos = p.getPosition();
            Direction dir = p.getDirection();
            float dx = dir.x();
            float dy = dir.y();
            float magnitude = (float)Math.hypot(dx, dy);
            if (magnitude > 0) {
                dx /= magnitude;
                dy /= magnitude;
            }
            float newX = oldPos.x() + dx * speed * dt;
            float newY = oldPos.y() + dy * speed * dt;
            newX = Math.clamp(newX, avatarRadius, arenaWidth - avatarRadius);
            newY = Math.clamp(newY, avatarRadius, arenaHeight - avatarRadius);
            p.setPosition(new Position(newX, newY));
        }
    }

    private void publishSnapshot() {
        List<PlayerState> playerStates = playerMap.values().stream()
            .map(player ->
                PlayerState.newBuilder()
                    .setPlayerId(player.getPlayerId())
                    .setX(player.getPosition().x())
                    .setY(player.getPosition().y())
                    .build()
            )
            .toList();

        this.matchSnapshot = MatchSnapshot.newBuilder()
            .setTick(tick)
            .addAllPlayers(playerStates)
            .build();
    }

    public MatchSnapshot getSnapshot() {
        return this.matchSnapshot;
    }
}
