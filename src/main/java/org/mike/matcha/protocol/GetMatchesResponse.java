package org.mike.matcha.protocol;

import java.util.List;

public record GetMatchesResponse (String type, List<MatchListItem> matches) {}
