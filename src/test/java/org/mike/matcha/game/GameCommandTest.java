package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.GameCommand.CreateMatchCommand;
import org.mike.matcha.game.GameCommand.JoinCommand;
import org.mike.matcha.game.GameCommand.LeaveCommand;
import org.mike.matcha.game.MatchCommand.MoveCommand;
import org.mike.matcha.game.Player.Direction;

class GameCommandTest {

    @Test
    void joinCommandAddsPlayerToMatch() {
        MatchManager manager = new MatchManager();
        new CreateMatchCommand("Match 1", "desc").execute(manager);
        String matchId = manager.getMatches().stream().findFirst().orElseThrow().getMatchId();
        manager.addPlayer(new Player("p1", new Player.Position(100f, 100f)));

        new JoinCommand(matchId, "p1").execute(manager);

        Match match = manager.getMatches().stream()
            .filter(m -> m.getMatchId().equals(matchId))
            .findFirst()
            .orElseThrow();
        assertNotNull(match.getPlayer("p1"));
    }

    @Test
    void moveCommandUpdatesDirection() {
        Match match = new Match("m1", "Match 1", "desc");
        Player player = new Player("p1", new Player.Position(100f, 100f));
        match.addPlayer(player);

        new MoveCommand("p1", new Direction(-1f, 0.25f)).execute(match);

        assertEquals(-1f, player.getDirection().x(), 0.0001f);
        assertEquals(0.25f, player.getDirection().y(), 0.0001f);
    }

    @Test
    void leaveCommandRemovesPlayer() {
        MatchManager manager = new MatchManager();
        new CreateMatchCommand("Match 1", "desc").execute(manager);
        String matchId = manager.getMatches().stream().findFirst().orElseThrow().getMatchId();
        manager.addPlayer(new Player("p1", new Player.Position(100f, 100f)));
        new JoinCommand(matchId, "p1").execute(manager);

        new LeaveCommand("p1").execute(manager);

        Match match = manager.getMatches().stream()
            .filter(m -> m.getMatchId().equals(matchId))
            .findFirst()
            .orElseThrow();
        assertTrue(match.getPlayer("p1") == null);
    }
}
