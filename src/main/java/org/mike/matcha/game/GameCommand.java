package org.mike.matcha.game;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.mike.matcha.game.Player.Direction;
import org.mike.matcha.game.Player.Position;

public interface GameCommand {
    public void execute(Game game);

    public record JoinCommand(String playerId) implements GameCommand {
        @Override
        public void execute(Game game) {
            Random r = ThreadLocalRandom.current();
            float x = r.nextFloat() * 800;
            float y = r.nextFloat() * 600;
            x = Math.clamp(x, 12, 800 - 12);
            y = Math.clamp(y, 12, 600 - 12);
            Position pos = new Position(x, y);
            Player player = new Player(playerId, pos);
            game.addPlayer(player);
        }
    }

    public record LeaveCommand(String playerId) implements GameCommand {
        @Override
        public void execute(Game game) {
            game.removePlayer(playerId);
        }
    }

    public record MoveCommand(String playerId, Direction direction) implements GameCommand {
        @Override
        public void execute(Game game) {
            game.updatePlayerDirection(playerId, direction);
        }
    }
}
