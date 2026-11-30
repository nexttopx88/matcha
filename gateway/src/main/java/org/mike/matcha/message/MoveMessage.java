package org.mike.matcha.message;

public record MoveMessage(String type, String matchId, float dx, float dy) implements ClientMessage {}
