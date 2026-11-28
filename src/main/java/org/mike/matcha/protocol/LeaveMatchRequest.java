package org.mike.matcha.protocol;

public record LeaveMatchRequest(String type, String matchId) implements ClientMessage {}
