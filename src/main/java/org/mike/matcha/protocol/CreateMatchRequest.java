package org.mike.matcha.protocol;

public record CreateMatchRequest(String type, String name, String desc) implements ClientMessage {}
