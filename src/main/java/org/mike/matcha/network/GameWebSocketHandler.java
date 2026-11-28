package org.mike.matcha.network;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.mike.matcha.game.Match;
import org.mike.matcha.game.MatchCommand.JoinCommand;
import org.mike.matcha.game.MatchCommand.LeaveCommand;
import org.mike.matcha.game.MatchCommand.MoveCommand;
import org.mike.matcha.game.MatchManager;
import org.mike.matcha.game.Player;
import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;
import org.mike.matcha.protocol.ClientMessage;
import org.mike.matcha.protocol.ConnectMessage;
import org.mike.matcha.protocol.CreateMatchRequest;
import org.mike.matcha.protocol.CreateMatchResponse;
import org.mike.matcha.protocol.GetMatchesRequest;
import org.mike.matcha.protocol.GetMatchesResponse;
import org.mike.matcha.protocol.JoinMatchRequest;
import org.mike.matcha.protocol.JoinMatchResponse;
import org.mike.matcha.protocol.LeaveMatchRequest;
import org.mike.matcha.protocol.MatchListItem;
import org.mike.matcha.protocol.MatchSnapshot;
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

    private final MatchManager matchManager;
    private final ObjectMapper objectMapper;

    private final Map<String, String> sessionIdMap = new ConcurrentHashMap<>();
    private final Map<String, WebSocketSession> sessionRegistry = new ConcurrentHashMap<>();
    
    private final ScheduledExecutorService broadcastScheduler =
        Executors.newSingleThreadScheduledExecutor();

    public GameWebSocketHandler(MatchManager matchManager, ObjectMapper objectMapper) {
        this.matchManager = matchManager;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, 10_000, 512 * 1024);
        String playerId = UUID.randomUUID().toString();
        sessionIdMap.put(safe.getId(), playerId);
        sessionRegistry.put(safe.getId(), safe);

        Player player = new Player(playerId, new Position(10.0f, 10.0f));
        matchManager.addPlayer(player);

        logger.info("Connected: {}", safe.getId());
        ConnectMessage connectMessage = new ConnectMessage("welcome", playerId);
        safe.sendMessage(new TextMessage(objectMapper.writeValueAsString(connectMessage)));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {
        WebSocketSession safe = sessionRegistry.get(session.getId());
        if (safe == null) {
            logger.error("Command sent to disconnected session: " + session.getId());
            return;
        }

        String playerId = sessionIdMap.get(session.getId());
        if (playerId == null) {
            logger.error("Player not found for session: " + session.getId());
            return;
        }


        ClientMessage msg = objectMapper.readValue(message.getPayload(), ClientMessage.class);

        switch(msg) {
            // leave match
            case CreateMatchRequest c -> handleCreateMatch(safe, c);
            case GetMatchesRequest g -> handleGetMatches(safe, g);
            case JoinMatchRequest j -> handleJoinMatch(safe, playerId, j);
            case LeaveMatchRequest l -> handleLeaveMatch(safe, playerId, l);
            case MoveMessage m -> handleMove(safe, playerId, m);
            default -> throw new IllegalArgumentException("Invalid command type: "+msg);
        }
    }

    private void handleCreateMatch(WebSocketSession session, CreateMatchRequest createMatchRequest) {
        try {
            if (!"create_match".equals(createMatchRequest.type())) {
                logger.error("Invalid create match request type: "+createMatchRequest.type());
                return;
            }

            String matchId = matchManager.createMatch(createMatchRequest.name(), createMatchRequest.desc());
            logger.info("Created match: session: {}, match{}", session.getId(), matchId);
            CreateMatchResponse createMatchResponse = new CreateMatchResponse("create_match", matchId);
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(createMatchResponse)));
        } catch (JacksonException | IOException ex) {
            logger.warn("Create match operation failed: {}", ex.getMessage(), ex);
        }
    }

    private void handleGetMatches(WebSocketSession session, GetMatchesRequest getMatchesRequest) {
        try {
            if (!"get_matches".equals(getMatchesRequest.type())) {
                logger.error("Invalid get match request type: "+getMatchesRequest.type());
                return;
            }

            Collection<Match> matches = matchManager.getMatches();
            List<MatchListItem> matchListItems = matches.stream().map(
                match -> new MatchListItem(match.getMatchId(), match.getName(), match.getDesc())
            ).toList();
            logger.info("Retrieved matches: session: {}", session.getId());
            GetMatchesResponse getMatchesResponse = new GetMatchesResponse("get_matches", matchListItems);
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(getMatchesResponse)));
        } catch (JacksonException | IOException ex) {
            logger.warn("Get matches operation failed: {}", ex.getMessage(), ex);
        }
    }

    private void handleJoinMatch(WebSocketSession session, String playerId, JoinMatchRequest joinRequest) {
        try {
            if (!"join_match".equals(joinRequest.type())) {
                logger.error("Invalid join request type: "+joinRequest.type());
                return;
            }

            matchManager.joinMatch(joinRequest.matchId(), playerId);
            logger.info("Joined: session: {}, player {}, match {}", session.getId(), joinRequest.playerId(), joinRequest.matchId());
            JoinMatchResponse joinResponse = new JoinMatchResponse("join_match", joinRequest.matchId(), playerId);
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(joinResponse)));
        } catch (JacksonException | IOException ex) {
            logger.warn("Join operation failed: {}", ex.getMessage(), ex);
        }
    }

    private void handleLeaveMatch(WebSocketSession session, String playerId, LeaveMatchRequest leaveRequest) {
        try {
            if (!"leave_match".equals(leaveRequest.type())) {
                logger.error("Invalid leave request type: "+leaveRequest.type());
                return;
            }

            matchManager.leaveMatch(leaveRequest.matchId(), playerId);
            logger.info("Left: session: {}, player {}, match {}", session.getId(), playerId, leaveRequest.matchId());
        } catch (JacksonException ex) {
            logger.warn("Leave operation failed: {}", ex.getMessage(), ex);
        }
    }

    private void handleMove(WebSocketSession session, String playerId, MoveMessage moveMessage) {
        try {
            if (!"input".equals(moveMessage.type())) {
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
            
            matchManager.routeCommand(moveMessage.matchId(), new MoveCommand(playerId, new Direction(dx, dy)));

            logger.debug("Received: {}", moveMessage);
        } catch (JacksonException ex) {
            logger.warn("Move message parse error: {}", ex.getMessage(), ex);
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
            matchManager.removePlayer(playerId);
        }

        sessionIdMap.remove(session.getId());
        sessionRegistry.remove(session.getId());
    }

	@PostConstruct
	public void startBroadcastLoop() {
        int periodMs = 50;
        broadcastScheduler.scheduleAtFixedRate(() -> {
            try {
                Map<String, MatchSnapshot> matchSnapshots = matchManager.getMatchSnapshots();
                Map<String, String> playerToMatch = matchSnapshots.entrySet().stream()
                    .flatMap(e -> e.getValue().playerDos().stream()
                        .map(v -> Map.entry(v.playerId(), e.getKey())))
                    .collect(Collectors.toMap(e -> e.getKey(), e -> e.getValue()));
                Map<String, TextMessage> matchIdToMessage = new HashMap<>();
                sessionRegistry.values().forEach(s -> {
                    String playerId = sessionIdMap.get(s.getId());
                    String matchId = playerToMatch.get(playerId);
                    if (matchId == null) {
                        logger.debug("No match found for playerId {}", playerId);
                        return;
                    }

                    TextMessage matchSnapshotMessage = 
                        matchIdToMessage.computeIfAbsent(
                            matchId,
                            key -> {
                                MatchSnapshot matchSnapshot = matchSnapshots.get(key);
                                if (matchSnapshot == null) {
                                    logger.error("Snapshot not found for matchId {}", key);
                                    return null;
                                }

                                String matchSnapshotPayload = objectMapper.writeValueAsString(matchSnapshot);
                                return new TextMessage(matchSnapshotPayload);
                            });

                    if (matchSnapshotMessage == null) {
                        logger.error("No snapshot found for matchId: {}", matchId);
                        return;
                    }

                    try {
                        s.sendMessage(matchSnapshotMessage);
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
