package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;

class GameTest {

    @Test
    void addAndRemovePlayerWorks() {
        Game game = new Game();
        Player player = new Player("p1", new Position(100f, 100f));

        game.addPlayer(player);
        assertEquals(1, game.getPlayers().size());

        game.removePlayer("p1");
        assertEquals(0, game.getPlayers().size());
    }

    @Test
    void updateMovesAndClampsToArenaBounds() {
        Game game = new Game();
        Player player = new Player("p1", new Position(790f, 590f));
        game.addPlayer(player);
        game.updatePlayerDirection("p1", new Direction(1f, 1f));

        game.update(1.0f);

        Position pos = player.getPosition();
        assertEquals(788f, pos.x(), 0.0001f);
        assertEquals(588f, pos.y(), 0.0001f);
    }

    @Test
    void getPlayersReturnsImmutableSnapshot() {
        Game game = new Game();
        game.addPlayer(new Player("p1", new Position(1f, 1f)));

        Collection<Player> snapshot = game.getPlayers();

        assertThrows(UnsupportedOperationException.class,
            () -> snapshot.add(new Player("p2", new Position(2f, 2f))));
    }
}
