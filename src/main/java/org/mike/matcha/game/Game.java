package org.mike.matcha.game;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;
import org.springframework.stereotype.Component;

@Component
public class Game {
    private final Map<String, Player> players = new HashMap<>();
    private final int arenaWidth = 800;
    private final int arenaHeight = 600;
    private final int avatarRadius = 12; 
    private final float speed = 200.0f;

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

    public void update(float dt) {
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
            if (newX < avatarRadius) newX = avatarRadius;
            else if (newX > arenaWidth - avatarRadius) newX = arenaWidth - avatarRadius;
            if (newY < avatarRadius) newY = avatarRadius;
            else if (newY > arenaHeight - avatarRadius) newY = arenaHeight - avatarRadius;
            p.setPosition(new Position(newX, newY));
        }
    }

    public Collection<Player> getPlayers() {
        return List.copyOf(players.values());
    }    
}
