package org.mike.matcha.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;

class PlayerTest {

    @Test
    void positionCanBeUpdated() {
        Player player = new Player("p1", new Position(10f, 20f));

        player.setPosition(new Position(13f, 15f));

        assertEquals(13f, player.getPosition().x(), 0.0001f);
        assertEquals(15f, player.getPosition().y(), 0.0001f);
    }

    @Test
    void directionCanBeUpdated() {
        Player player = new Player("p1", new Position(0f, 0f));

        player.setDirection(new Direction(0.5f, -0.25f));

        assertEquals(0.5f, player.getDirection().x(), 0.0001f);
        assertEquals(-0.25f, player.getDirection().y(), 0.0001f);
    }
}
