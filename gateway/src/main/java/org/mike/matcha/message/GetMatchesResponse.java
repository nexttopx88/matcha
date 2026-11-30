package org.mike.matcha.message;

import java.util.List;

public record GetMatchesResponse (String type, List<MatchListItem> matches) {}
