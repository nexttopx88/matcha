package org.mike.matcha.message;

public record JoinMatchRequest(String type, String matchId, String playerId) implements ClientMessage {}
