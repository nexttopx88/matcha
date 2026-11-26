package org.mike.matcha.protocol;

public record MoveMessage(String type, float dx, float dy) implements ClientMessage {}
