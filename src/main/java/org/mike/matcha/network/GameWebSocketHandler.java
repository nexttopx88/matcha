package org.mike.matcha.network;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.mike.matcha.data.GameStateDo;
import org.mike.matcha.data.JoinCommandDo;
import org.mike.matcha.data.MoveCommandDo;
import org.mike.matcha.data.PlayerDo;
import org.mike.matcha.game.GameCommand.JoinCommand;
import org.mike.matcha.game.GameCommand.LeaveCommand;
import org.mike.matcha.game.GameCommand.MoveCommand;
import org.mike.matcha.game.GameLoop;
import org.mike.matcha.game.Player;
import org.mike.matcha.game.Player.Position;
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
        JoinCommandDo joinCmdDo = new JoinCommandDo("welcome", playerId);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(joinCmdDo)));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {

        String playerId = sessionIdMap.get(session.getId());

        try {
            MoveCommandDo moveCmdDo = objectMapper.readValue(
                message.getPayload(), MoveCommandDo.class);
            gameLoop.addCommand(new MoveCommand(playerId, new Position(moveCmdDo.dx(), moveCmdDo.dy())));

            logger.debug("Received: {}", message.getPayload());
            session.sendMessage(new TextMessage("Echo: " + message.getPayload()));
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
            Collection<Player> players = gameLoop.getGameSnapshot();
            List<PlayerDo> playerDos = players.stream()
                .map(p -> new PlayerDo(
                    p.getPlayerId(),
                    p.getPosition().x(),
                    p.getPosition().y()
                )).toList();
            GameStateDo gameStateDo = new GameStateDo("state", 50, playerDos);
            String gameStatePayload = objectMapper.writeValueAsString(gameStateDo);
            TextMessage gameStateMessage = new TextMessage(gameStatePayload);
            sessionRegistry.forEach(s -> {
                try {
                    s.sendMessage(gameStateMessage);
                } catch (Exception e) {
                    String errMsg = "sessionId: " + s.getId() + ", playerId: " + sessionIdMap.get(s.getId());
                    logger.error("Error sending game state: {}", errMsg, e);
                }
            });
        }, 0, periodMs, TimeUnit.MILLISECONDS);
	}

    @PreDestroy
    public void stopBroadcastScheduler() {
        broadcastScheduler.close();
    }
}
