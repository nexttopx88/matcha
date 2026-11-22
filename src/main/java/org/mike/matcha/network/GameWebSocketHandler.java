
package org.mike.matcha.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.mike.matcha.game.GameCommand;
import org.mike.matcha.game.GameLoop;
import org.mike.matcha.game.Player.Position;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private GameLoop gameLoop;

    private Map<String, String> sessionIdMap = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        String playerId = UUID.randomUUID().toString();
        sessionIdMap.put(session.getId(), playerId);
        gameLoop.addCommand(new GameCommand.JoinCommand(playerId, gameLoop.game));

        System.out.println("Connected: " + session.getId());
        session.sendMessage(new TextMessage("Welcome to Arena!"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {

        String playerId = sessionIdMap.get(session.getId());
        gameLoop.addCommand(
                new GameCommand.MoveCommand(playerId,
                        gameLoop.game,
                        new Position(1.0f, 1.0f)));

        System.out.println("Received: " + message.getPayload());
        session.sendMessage(new TextMessage("Echo: " + message.getPayload()));
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            org.springframework.web.socket.CloseStatus status) {

        String playerId = sessionIdMap.get(session.getId());
        gameLoop.addCommand(new GameCommand.LeaveCommand(playerId, gameLoop.game));

        System.out.println("Disconnected: " + session.getId());
    }
}
