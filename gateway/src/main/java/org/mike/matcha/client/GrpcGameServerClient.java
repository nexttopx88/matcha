package org.mike.matcha.client;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.protocol.GameServerMessage;
import org.mike.matcha.protocol.GameServiceGrpc;
import org.mike.matcha.protocol.GatewayMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

public class GrpcGameServerClient {

    private static final Logger logger =
        LoggerFactory.getLogger(GrpcGameServerClient.class);

    private final ManagedChannel channel;
    private final StreamObserver<GatewayMessage> requestObserver;

    public GrpcGameServerClient(String host, int port) {

        channel = ManagedChannelBuilder
            .forAddress(host, port)
            .usePlaintext()
            .build();

        GameServiceGrpc.GameServiceStub stub =
            GameServiceGrpc.newStub(channel);

        // Observer for messages coming FROM the game server.
        StreamObserver<GameServerMessage> responseObserver =
            new StreamObserver<>() {

                @Override
                public void onNext(GameServerMessage message) {
                    logger.info("Received from game server: {}", message);
                    if (message.hasMatchCreated()) {
                        logger.info("Match created: {}", message.getMatchId());
                    }
                }

                @Override
                public void onError(Throwable t) {
                    logger.error("Game server stream failed", t);
                }

                @Override
                public void onCompleted() {
                    logger.info("Game server stream completed");
                }
            };

        // Establish bidirectional stream.
        // Retain the returned observer for outbound messages.
        requestObserver = stub.play(responseObserver);

        logger.info("Created gRPC stream to {}:{}", host, port);
    }

    public void send(GatewayMessage message) {
        requestObserver.onNext(message);
    }

    public void shutdown() {
        requestObserver.onCompleted();
        channel.shutdown();

        try {
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        } catch (InterruptedException e) {
            channel.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
