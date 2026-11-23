package org.mike.matcha.data;

import java.util.List;

public record GameStateDo(String type, long tick, List<PlayerDo> players) {}
