package org.mike.matcha.message;

import java.util.List;

public record MatchSnapshotInfo(String type, long tick, String matchId, List<PlayerInfo> playerDos) {}
