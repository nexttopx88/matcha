package org.mike.matcha.network;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.game.GameCommand.JoinCommand;
import org.mike.matcha.game.GameCommand.LeaveCommand;
import org.mike.matcha.game.GameCommand.MoveCommand;
import org.mike.matcha.game.GameLoop;
import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.protocol.GameSnapshot;
import org.mike.matcha.protocol.JoinMessage;
import org.mike.matcha.protocol.MoveMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(GameWebSocketHandler.class);

    private final GameLoop gameLoop;
    private final ObjectMapper objectMapper;

    private Map<String, String> sessionIdMap = new ConcurrentHashMap<>();
    private Set<WebSocketSession> sessionRegistry = ConcurrentHashMap.newKeySet();
    
    private final ScheduledExecutorService broadcastScheduler =
        Executors.newSingleThreadScheduledExecutor();

    public GameWebSocketHandler(GameLoop gameLoop, ObjectMapper objectMapper) {
        this.gameLoop = gameLoop;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        String playerId = UUID.randomUUID().toString();
        sessionIdMap.put(session.getId(), playerId);
        gameLoop.addCommand(new JoinCommand(playerId));

        sessionRegistry.add(session);

        logger.info("Connected: {}", session.getId());
        JoinMessage joinCmdDo = new JoinMessage("welcome", playerId);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(joinCmdDo)));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {
        if (!sessionRegistry.contains(session)) {
            logger.error("Command sent to disconnected session: " + session.getId());
            return;
        }

        String playerId = sessionIdMap.get(session.getId());
        if (playerId == null) {
            logger.error("Player not found for session: " + session.getId());
            return;
        }

        try {
            MoveMessage moveMessage = objectMapper.readValue(
                message.getPayload(), MoveMessage.class);
            if (moveMessage.dx() < -1 || moveMessage.dx() > 1 || moveMessage.dy() < -1 || moveMessage.dy() > 1) {
                logger.error("Invalid move parameter(s) dx: "+moveMessage.dx()+", dy: "+moveMessage.dy());
                return;
            }
            
            gameLoop.addCommand(new MoveCommand(playerId, new Direction(moveMessage.dx(), moveMessage.dy())));

            logger.debug("Received: {}", message.getPayload());
        } catch (JacksonException ex) {
            logger.warn("Move message parse error: {}", ex.getMessage(), ex);
            session.sendMessage(new TextMessage("Error: invalid message format"));
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            org.springframework.web.socket.CloseStatus status) {

        String playerId = sessionIdMap.get(session.getId());
        gameLoop.addCommand(new LeaveCommand(playerId));

        sessionIdMap.remove(session.getId());
        sessionRegistry.remove(session);

        logger.info("Disconnected: {}", session.getId());
    }

	@PostConstruct
	public void startBroadcastLoop() {
        int periodMs = 50;
        broadcastScheduler.scheduleAtFixedRate(() -> {
            GameSnapshot gameSnapshot = gameLoop.getGameSnapshot();
            if (gameSnapshot == null) {
                return;
            }
            
            String gameSnapshotPayload = objectMapper.writeValueAsString(gameSnapshot);
            TextMessage gameStateMessage = new TextMessage(gameSnapshotPayload);
            sessionRegistry.forEach(s -> {
                try {
                    s.sendMessage(gameStateMessage);
                } catch (Exception e) {
                    String errMsg = "sessionId: " + s.getId() + ", playerId: " + sessionIdMap.get(s.getId());
                    logger.error("Error sending game state: {}", errMsg, e);
                }
            });
        }, 50, periodMs, TimeUnit.MILLISECONDS);
	}

    @PreDestroy
    public void stopBroadcastScheduler() {
        broadcastScheduler.close();
    }
}
