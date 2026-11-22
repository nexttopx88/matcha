package org.mike.matcha.game;

import java.util.HashMap;
import java.util.Map;

import org.mike.matcha.game.Player.Position;
import org.springframework.stereotype.Component;

@Component
public class Game {
    private Map<String, Player> players = new HashMap<>();
    private int arenaX = 800;
    private int arenaY = 600;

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
}
