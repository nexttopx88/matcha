package org.mike.matcha.protocol;

public record MoveMessage(String type, String matchId, float dx, float dy) implements ClientMessage {}
