package org.mike.matcha.protocol;

import java.util.List;

public record MatchSnapshot(String type, long tick, String matchId, List<PlayerDo> playerDos) {}
