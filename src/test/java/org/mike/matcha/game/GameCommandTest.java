package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.MatchCommand.JoinCommand;
import org.mike.matcha.game.MatchCommand.LeaveCommand;
import org.mike.matcha.game.MatchCommand.MoveCommand;
import org.mike.matcha.game.Player.Direction;

class GameCommandTest {

    @Test
    void joinCommandAddsPlayerToMatch() {
        Match match = new Match("m1", "Match 1", "desc");
        Player player = new Player("p1", new Player.Position(100f, 100f));

        new JoinCommand("m1", player).execute(match);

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
        Match match = new Match("m1", "Match 1", "desc");
        Player player = new Player("p1", new Player.Position(100f, 100f));
        match.addPlayer(player);

        new LeaveCommand("m1", "p1").execute(match);

        assertTrue(match.getPlayer("p1") == null);
    }
}
