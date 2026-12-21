package org.mike.matcha.client;

import java.util.Collection;
import java.util.Map;

import org.mike.matcha.message.MatchInfo;
import org.mike.matcha.message.MatchSnapshotInfo;
import org.mike.matcha.protocol.CreateMatch;
import org.mike.matcha.protocol.GatewayMessage;
import org.mike.matcha.protocol.MoveCommand;
import org.mike.matcha.protocol.SubscribeMatch;
import org.mike.matcha.protocol.UnsubscribeMatch;
import org.springframework.stereotype.Component;

@Component
public class GameServerClient {
    private GrpcGameServerClient grpcGameServerClient;

    public GameServerClient(GrpcGameServerClient grpcGameServerClient) {
        this.grpcGameServerClient = grpcGameServerClient;
    }

    public void addPlayer(String playerId) {
        GatewayMessage message = GatewayMessage.newBuilder()
            .setPlayerId(playerId)
            .build();
            grpcGameServerClient.send(message);
    }

    public void removePlayer(String playerId) {
        GatewayMessage removeMsg = GatewayMessage.newBuilder()
            .setPlayerId(playerId)
            .build();
        grpcGameServerClient.send(removeMsg);
    }

    public String createMatch(String name, String desc) {
        CreateMatch createMatch = CreateMatch.newBuilder()
            .setName(name)
            .setDesc(desc)
            .build();
        GatewayMessage createMatchMessage = GatewayMessage.newBuilder()
            .setCreateMatch(createMatch)
            .build();
        grpcGameServerClient.send(createMatchMessage);
        return ""; // TODO: return matchId, remove?
    }

    public Collection<MatchInfo> getMatches() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getMatches'");
    }

    public void joinMatch(String matchId, String playerId) {
        GatewayMessage message = GatewayMessage.newBuilder()
            .setMatchId(matchId)
            .setPlayerId(playerId)
            .setSubscribe(SubscribeMatch.newBuilder().build())
            .build();
        grpcGameServerClient.send(message);
    }

    public void leaveMatch(String matchId, String playerId) {
        GatewayMessage message = GatewayMessage.newBuilder()
            .setMatchId(matchId)
            .setPlayerId(playerId)
            .setUnsubscribe(UnsubscribeMatch.newBuilder().build())
            .build();
        grpcGameServerClient.send(message);
    }

    public void move(String matchId, String playerId, float dx, float dy) {
        GatewayMessage moveMsg = GatewayMessage.newBuilder()
            .setMatchId(matchId)
            .setPlayerId(playerId)
            .setMove(MoveCommand.newBuilder()
                .setDx(dx)
                .setDy(dy)
                .build())
            .build();
        grpcGameServerClient.send(moveMsg);
    }

    public Map<String, MatchSnapshotInfo> getMatchSnapshots() {
        return null;
    }   
}
