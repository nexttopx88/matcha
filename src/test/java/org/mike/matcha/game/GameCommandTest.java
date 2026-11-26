package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.GameCommand.CreateMatchCommand;
import org.mike.matcha.game.GameCommand.JoinCommand;
import org.mike.matcha.game.GameCommand.LeaveCommand;
import org.mike.matcha.game.GameCommand.MoveCommand;
import org.mike.matcha.game.Player.Direction;

class GameCommandTest {

    @Test
    void joinCommandAddsPlayer() {
        MatchManager game = new MatchManager();
        String matchId = "m1";
        new CreateMatchCommand(matchId, "Match 1", "desc").execute(game);

        new JoinCommand(matchId, "p1").execute(game);

        Player player = game.getMatches().stream()
            .filter(m -> m.getMatchId().equals(matchId))
            .flatMap(m -> m.getPlayers().stream())
            .filter(p -> p.getPlayerId().equals("p1"))
            .findFirst()
            .orElse(null);

        assertNotNull(player);
        assertTrue(player.getPosition().x() >= 0f && player.getPosition().x() < 800f);
        assertTrue(player.getPosition().y() >= 0f && player.getPosition().y() < 600f);
    }

    @Test
    void moveCommandUpdatesDirection() {
        MatchManager game = new MatchManager();
        String matchId = "m1";
        new CreateMatchCommand(matchId, "Match 1", "desc").execute(game);
        new JoinCommand(matchId, "p1").execute(game);

        new MoveCommand("p1", new Direction(-1f, 0.25f)).execute(game);

        Player player = game.getMatches().stream()
            .filter(m -> m.getMatchId().equals(matchId))
            .flatMap(m -> m.getPlayers().stream())
            .filter(p -> p.getPlayerId().equals("p1"))
            .findFirst()
            .orElseThrow();
        assertEquals(-1f, player.getDirection().x(), 0.0001f);
        assertEquals(0.25f, player.getDirection().y(), 0.0001f);
    }

    @Test
    void leaveCommandRemovesPlayer() {
        MatchManager game = new MatchManager();
        String matchId = "m1";
        new CreateMatchCommand(matchId, "Match 1", "desc").execute(game);
        new JoinCommand(matchId, "p1").execute(game);

        new LeaveCommand("p1").execute(game);

        assertTrue(game.getMatches().stream()
            .filter(m -> m.getMatchId().equals(matchId))
            .flatMap(m -> m.getPlayers().stream())
            .noneMatch(p -> p.getPlayerId().equals("p1")));
    }
}
