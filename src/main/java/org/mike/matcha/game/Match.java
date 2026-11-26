package org.mike.matcha.game;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class Match {
    private final String matchId;
    private final String name;
    private final String desc;
    private final Map<String, Player> playerMap = new HashMap<String, Player>();

    public Match(String matchId, String name, String desc) {
        this.matchId = matchId;
        this.name = name;
        this.desc = desc;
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
}
