package org.mike.matcha.game;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;
import org.springframework.stereotype.Component;

@Component
public class Game {
    private Map<String, Player> players = new ConcurrentHashMap<>();
    private final int arenaWidth = 800;
    private final int arenaHeight = 600;
    private final float speed = 200.0f;
    private final float dt = 0.05f;

    public void addPlayer(Player player) {
        players.put(player.getPlayerId(), player);
    }

    public void removePlayer(String playerId) {
        players.remove(playerId);
    }

    public void updatePlayerDirection(String playerId, Direction direction) {
        Player p = players.get(playerId);
        p.setDirection(direction);
    }

    public void update(long time) {
        for (Player p : players.values()) {
            Position oldPos = p.getPosition();
            Direction dir = p.getDirection();
            float dx = dir.x();
            float dy = dir.y();
            float magnitude = (float)Math.sqrt(dx*dx + dy*dy);
            if (magnitude > 0) {
                dx /= magnitude;
                dy /= magnitude;
            }
            float newX = oldPos.x() + dx * speed * dt;
            float newY = oldPos.y() + dy * speed * dt;
            if (newX < 0) newX = 0;
            else if (newX > arenaWidth) newX = arenaWidth;
            if (newY < 0) newY = 0;
            else if (newY > arenaHeight) newY = arenaHeight;
            p.setPosition(new Position(newX, newY));
        }
    }

    public Collection<Player> getPlayers() {
        return List.copyOf(players.values());
    }    
}
