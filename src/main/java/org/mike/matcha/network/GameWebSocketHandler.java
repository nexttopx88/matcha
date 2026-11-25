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
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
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

    private final Map<String, String> sessionIdMap = new ConcurrentHashMap<>();
    private final Map<String, WebSocketSession> sessionRegistry = new ConcurrentHashMap<>();
    
    private final ScheduledExecutorService broadcastScheduler =
        Executors.newSingleThreadScheduledExecutor();

    public GameWebSocketHandler(GameLoop gameLoop, ObjectMapper objectMapper) {
        this.gameLoop = gameLoop;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, 10_000, 512 * 1024);

        String playerId = UUID.randomUUID().toString();
        sessionIdMap.put(safe.getId(), playerId);
        gameLoop.addCommand(new JoinCommand(playerId));

        sessionRegistry.put(safe.getId(), safe);

        logger.info("Connected: {}", safe.getId());
        JoinMessage joinMessage = new JoinMessage("welcome", playerId);
        safe.sendMessage(new TextMessage(objectMapper.writeValueAsString(joinMessage)));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {
        if (!sessionRegistry.containsKey(session.getId())) {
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
            if (!moveMessage.type().equals("input")) {
                logger.error("Invalid move message type: "+moveMessage.type());
                return;
            }
                
            float dx = moveMessage.dx();
            float dy = moveMessage.dy();                
            if (!Float.isFinite(dx) || !Float.isFinite(dy) ||
                    dx < -1 || dx > 1 ||
                    dy < -1 || dy > 1) {
                logger.error("Invalid move parameter(s) dx: "+dx+", dy: "+dy);
                return;
            }
            
            gameLoop.addCommand(new MoveCommand(playerId, new Direction(dx, dy)));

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
        cleanup(session);
        logger.info("Disconnected: {}", session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {        
        cleanup(session);
        logger.error("Transport error for session {}", session.getId(), exception);
    }

    private void cleanup(WebSocketSession session) {
        String playerId = sessionIdMap.get(session.getId());
        if (playerId != null) {
            gameLoop.addCommand(new LeaveCommand(playerId));
        }

        sessionIdMap.remove(session.getId());
        sessionRegistry.remove(session.getId());
    }

	@PostConstruct
	public void startBroadcastLoop() {
        int periodMs = 50;
        broadcastScheduler.scheduleAtFixedRate(() -> {
            try {
                GameSnapshot gameSnapshot = gameLoop.getGameSnapshot();
                if (gameSnapshot == null) {
                    return;
                }
                
                String gameSnapshotPayload = objectMapper.writeValueAsString(gameSnapshot);
                TextMessage gameStateMessage = new TextMessage(gameSnapshotPayload);
                sessionRegistry.values().forEach(s -> {
                    try {
                        s.sendMessage(gameStateMessage);
                    } catch (Exception e) {
                        String errMsg = "sessionId: " + s.getId() + ", playerId: " + sessionIdMap.get(s.getId());
                        logger.error("Error sending game state: {}", errMsg, e);
                    }
                });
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
