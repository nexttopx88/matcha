package org.mike.matcha.grpc;

import org.mike.matcha.game.MatchManager;
import org.mike.matcha.protocol.GatewayMessage;
import org.springframework.stereotype.Component;

@Component
public class GatewayMessageHandler {
    private MatchManager matchManager;

    public GatewayMessageHandler(MatchManager matchManager) {
        this.matchManager = matchManager;
    }

    public String handleCreateMatchMessage(GatewayMessage message) {
        String name = message.getCreateMatch().getName();
        String desc = message.getCreateMatch().getDesc();
        return matchManager.createMatch(name, desc);
    }

    public void handleRemoveMatchMessage(GatewayMessage message) {
        String matchId = message.getMatchId();
        matchManager.removeMatch(matchId);
    }

    public void handleAddPlayerMessage(GatewayMessage message) {
        String playerId = message.getPlayerId();
        matchManager.addPlayer(playerId);
    }

    public void handleRemovePlayerMessage(GatewayMessage message) {
        String playerId = message.getPlayerId();
        matchManager.removePlayer(playerId);
    }

    public void handleSubscribeMessage(GatewayMessage message) {
        String matchId = message.getMatchId();
        String playerId = message.getPlayerId();
        matchManager.joinMatch(matchId, playerId);
    }

    public void handleUnsubscribeMessage(GatewayMessage message) {
        String matchId = message.getMatchId();
        String playerId = message.getPlayerId();
        matchManager.leaveMatch(matchId, playerId);
    }

    public void handleMoveMessage(GatewayMessage message) {
        String matchId = message.getMatchId();
        String playerId = message.getPlayerId();
        float dx = message.getMove().getDx();
        float dy = message.getMove().getDy();
        matchManager.move(matchId, playerId, dx, dy);
    }
}
