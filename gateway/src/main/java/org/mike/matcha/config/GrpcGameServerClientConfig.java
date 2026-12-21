package org.mike.matcha.config;

import org.mike.matcha.client.GrpcGameServerClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcGameServerClientConfig {

    @Bean(destroyMethod = "shutdown")
    public GrpcGameServerClient grpcGameServerClient(
            @Value("${game-server.host:localhost}") String host,
            @Value("${game-server.port:9090}") int port) {

        return new GrpcGameServerClient(host, port);
    }
}
