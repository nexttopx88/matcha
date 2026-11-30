package org.mike.matcha.message;

public record LeaveMatchRequest(String type, String matchId) implements ClientMessage {}
