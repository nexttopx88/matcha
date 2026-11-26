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
        MatchManager game = new MatchManager();
        String matchId = "m1";
        game.addMatch(new Match(matchId, "Match 1", "desc"));
        Player player = new Player("p1", new Position(100f, 100f));

        game.addPlayer(matchId, player);
        Match match = game.getMatches().stream()
            .filter(m -> m.getMatchId().equals(matchId))
            .findFirst()
            .orElseThrow();
        assertNotNull(match.getPlayer("p1"));

        game.removePlayer("p1");
        assertNull(match.getPlayer("p1"));
    }

    @Test
    void updateMovesAndClampsToArenaBounds() {
        MatchManager game = new MatchManager();
        String matchId = "m1";
        game.addMatch(new Match(matchId, "Match 1", "desc"));
        Player player = new Player("p1", new Position(790f, 590f));
        game.addPlayer(matchId, player);
        game.updatePlayerDirection("p1", new Direction(1f, 1f));

        game.update(1.0f);

        Position pos = player.getPosition();
        assertEquals(788f, pos.x(), 0.0001f);
        assertEquals(588f, pos.y(), 0.0001f);
    }

    @Test
    void getMatchesReturnsCopy() {
        MatchManager game = new MatchManager();
        game.addMatch(new Match("m1", "Match 1", "desc"));
        game.addMatch(new Match("m2", "Match 2", "desc"));
        game.addPlayer("m1", new Player("p1", new Position(1f, 1f)));

        List<Match> snapshot = game.getMatches().stream().toList();

        game.addPlayer("m2", new Player("p2", new Position(2f, 2f)));

        assertEquals(2, snapshot.size());
    }
}
