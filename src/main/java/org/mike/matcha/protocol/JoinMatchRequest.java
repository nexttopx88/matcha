package org.mike.matcha.protocol;

public record JoinMatchRequest(String type, String matchId, String playerId) implements ClientMessage {}
