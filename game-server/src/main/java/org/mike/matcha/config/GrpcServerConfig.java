package org.mike.matcha.config;

import org.mike.matcha.game.MatchManager;
import org.mike.matcha.grpc.GameServiceImpl;
import org.mike.matcha.grpc.GatewayMessageHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.grpc.Server;
import io.grpc.ServerBuilder;

@Configuration
public class GrpcServerConfig {
    
    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public Server grpcServer() {
        MatchManager matchManager = new MatchManager();
        return ServerBuilder.forPort(9090)
            .addService(new GameServiceImpl(new GatewayMessageHandler(matchManager), matchManager))
            .build();
    }
}
