package org.mike.matcha.client;

import java.util.Collection;
import java.util.Map;

import org.mike.matcha.message.MatchInfo;
import org.mike.matcha.message.MatchSnapshotInfo;
import org.mike.matcha.protocol.MatchSnapshot;
import org.mike.matcha.protocol.MoveCommand;
import org.springframework.stereotype.Component;

@Component
public class GameServerClient {

    public void addPlayer(String playerId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addPlayer'");
    }

    public String createMatch(String name, String desc) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createMatch'");
    }

    public Collection<MatchInfo> getMatches() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getMatches'");
    }

    public void joinMatch(String matchId, String playerId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'joinMatch'");
    }

    public void leaveMatch(String matchId, String playerId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'leaveMatch'");
    }

    public void routeCommand(String matchId, String playerId, float dx, float dy) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'routeCommand'");
    }

    public void removePlayer(String playerId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'removePlayer'");
    }

    public Map<String, MatchSnapshotInfo> getMatchSnapshots() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getMatchSnapshots'");
    }
    
}
