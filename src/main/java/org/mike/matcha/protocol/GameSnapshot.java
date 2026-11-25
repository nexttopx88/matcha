package org.mike.matcha.protocol;

import java.util.List;

public record GameSnapshot(String type, long tick, List<PlayerDo> players) {}
