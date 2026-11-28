package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;

class GameTest {

    @Test
    void addAndRemovePlayerWorks() {
        MatchManager manager = new MatchManager();
        String matchId = manager.createMatch("Match 1", "desc");

        Player player = new Player("p1", new Position(100f, 100f));
        manager.addPlayer(player);
        manager.joinMatch(matchId, "p1");

        Match match = manager.getMatches().stream()
            .filter(m -> m.getMatchId().equals(matchId))
            .findFirst()
            .orElseThrow();
        match.updateMatch();
        assertNotNull(match.getPlayer("p1"));

        manager.removePlayer("p1");
        match.updateMatch();
        assertNull(match.getPlayer("p1"));
    }

    @Test
    void matchMovesAndClampsPlayersToArenaBounds() {
        Match match = new Match("m1", "Match 1", "desc");
        Player player = new Player("p1", new Position(790f, 590f));
        match.addPlayer(player);
        match.updatePlayerDirection("p1", new Direction(1f, 1f));

        match.updateMatch();

        Position pos = player.getPosition();
        assertEquals(788f, pos.x(), 0.0001f);
        assertEquals(588f, pos.y(), 0.0001f);
    }

    @Test
    void getMatchesReturnsSnapshotCopy() {
        MatchManager manager = new MatchManager();
        manager.createMatch("Match 1", "desc");

        List<Match> snapshot = manager.getMatches().stream().toList();
        manager.createMatch("Match 2", "desc");

        assertEquals(1, snapshot.size());
        assertEquals(2, manager.getMatches().size());
    }
}
