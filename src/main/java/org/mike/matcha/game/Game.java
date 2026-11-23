package org.mike.matcha.game;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.mike.matcha.game.Player.Position;
import org.springframework.stereotype.Component;

@Component
public class Game {
    private Map<String, Player> players = new ConcurrentHashMap<>();
    private int arenaWidth = 800;
    private int arenaHeight = 600;

    public void addPlayer(Player player) {
        players.put(player.getPlayerId(), player);
    }

    public void removePlayer(String playerId) {
        players.remove(playerId);
    }

    public void updatePlayerPosition(String playerId, Position position) {
        Player p = players.get(playerId);
    }

    public void update(long time) {

    }

    public Collection<Player> getPlayers() {
        return List.copyOf(players.values());
    }    
}
