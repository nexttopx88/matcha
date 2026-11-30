package org.mike.matcha.message;

public record CreateMatchRequest(String type, String name, String desc) implements ClientMessage {}
