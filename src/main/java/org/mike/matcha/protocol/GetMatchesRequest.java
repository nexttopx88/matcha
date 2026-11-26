package org.mike.matcha.protocol;

public record GetMatchesRequest (String type) implements ClientMessage {}
