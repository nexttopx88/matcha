package org.mike.matcha.message;

public record GetMatchesRequest (String type) implements ClientMessage {}
