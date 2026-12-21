package org.mike.matcha.grpc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.game.Match;
import org.mike.matcha.game.MatchManager;
import org.mike.matcha.protocol.CommandError;
import org.mike.matcha.protocol.GameServerMessage;
import org.mike.matcha.protocol.GameServiceGrpc;
import org.mike.matcha.protocol.GatewayMessage;
import org.mike.matcha.protocol.MatchCreated;
import org.mike.matcha.protocol.MatchSnapshot;
import org.mike.matcha.protocol.MatchSnapshots;
import org.mike.matcha.protocol.PlayerState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.grpc.stub.StreamObserver;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

public class GameServiceImpl extends GameServiceGrpc.GameServiceImplBase {
    private static final Logger logger = LoggerFactory.getLogger(GameServiceImpl.class);

    private StreamObserver<GameServerMessage> responseObserver;

    private GatewayMessageHandler gatewayMessageHandler;

    private MatchManager matchManager;

    private final ScheduledExecutorService broadcastScheduler =
        Executors.newSingleThreadScheduledExecutor();

    public GameServiceImpl(GatewayMessageHandler gatewayMessageHandler, MatchManager matchManager) {
        this.gatewayMessageHandler = gatewayMessageHandler;
        this.matchManager = matchManager;
    }

    public StreamObserver<GatewayMessage> play(
        StreamObserver<GameServerMessage> responseObserver) {
            this.responseObserver = responseObserver;
            logger.info("Gateway connected");

            return new StreamObserver<GatewayMessage>() {

                @Override
                public void onNext(GatewayMessage message) {
                    logger.info("Received gateway message: {}", message);

                    if (message.hasMove()) {
                        gatewayMessageHandler.handleMoveMessage(message);
                    } else if (message.hasSubscribe()) {
                        gatewayMessageHandler.handleSubscribeMessage(message);
                    } else if (message.hasUnsubscribe()) {
                        gatewayMessageHandler.handleAddPlayerMessage(message);
                    } else if (message.hasAddPlayer()) {
                        gatewayMessageHandler.handleAddPlayerMessage(message);
                    } else if (message.hasRemovePlayer()) {
                        gatewayMessageHandler.handleRemovePlayerMessage(message);
                    } else if (message.hasCreateMatch()) {
                        String matchId = gatewayMessageHandler.handleCreateMatchMessage(message);
                        MatchCreated matchCreated = MatchCreated.newBuilder().build();
                        GameServerMessage response = GameServerMessage.newBuilder()
                            .setMatchId(matchId)
                            .setMatchCreated(matchCreated)
                            .build();
                        responseObserver.onNext(response);
                    } else if (message.hasRemoveMatch()) {
                        gatewayMessageHandler.handleRemoveMatchMessage(message);
                    } else {
                        // TODO: error
                    }

                    CommandError error = CommandError.newBuilder()
                        .setMessage("Test acknowledgement")
                        .build();

                    GameServerMessage response =
                        GameServerMessage.newBuilder()
                            .setError(error)
                            .build();

                    responseObserver.onNext(response);
                }

                @Override
                public void onError(Throwable t) {
                    logger.error("Gateway stream failed", t);
                }

                public void onCompleted() {
                    logger.info("Gateway stream completed.");
                    responseObserver.onCompleted();
                }
            };
        }

    // TODO:
    // - get match snapshots from match manager
    // - convert matchsnapshot to grpc objects
    // - send matchsnapshot to response observer
    // - add handler to gateway, which does a lot of the conversion included below
	@PostConstruct
	public void startBroadcastLoop() {
        int periodMs = 50;
        broadcastScheduler.scheduleAtFixedRate(() -> {
            try {
                Map<String, Match> matchMap = matchManager.getMatchSnapshots();
                if (matchMap == null) {
                    logger.error("Null snapshot");
                    return;
                }

                Map<String, MatchSnapshot> matchSnapshotMap = new HashMap<String, MatchSnapshot>();
                matchMap.forEach(
                    (matchId, match) -> {
                        List<PlayerState> playerStates = new ArrayList<>();
                        match.getPlayers().forEach(
                            (p) -> {
                                PlayerState playerState = PlayerState.newBuilder()
                                    .setPlayerId(p.getPlayerId())
                                    .setX(p.getPosition().x())
                                    .setY(p.getPosition().y())
                                    .build();
                                playerStates.add(playerState);
                            }
                        );

                        MatchSnapshot matchSnapshotMessage = MatchSnapshot.newBuilder()
                            .setTick(match.getTick())
                            .addAllPlayers(playerStates)
                            .build();
                        matchSnapshotMap.put(matchId, matchSnapshotMessage);
                    }
                );

                MatchSnapshots matchSnapshotsMessage = MatchSnapshots.newBuilder()
                    .putAllMatches(matchSnapshotMap)
                    .build();

                GameServerMessage snapshotMessage = GameServerMessage.newBuilder()
                    .setMatchSnapshots(matchSnapshotsMessage)
                    .build();

                try {
                    responseObserver.onNext(snapshotMessage);
                } catch (Exception e) {
                    logger.error("Error sending game state", e);
                }
            } catch (Exception e) {
                logger.error("Broadcast loop exception: ", e);
            }
        }, 50, periodMs, TimeUnit.MILLISECONDS);
	}

    @PreDestroy
    public void stopBroadcastScheduler() {
        broadcastScheduler.close();
    }
}
