package org.mike.matcha.game;

import org.mike.matcha.game.Player.Direction;

public interface MatchCommand {
    public void execute(Match match);

    public record MoveCommand(String playerId, Direction direction) implements MatchCommand {
        @Override
        public void execute(Match match) {
            match.updatePlayerDirection(playerId, direction);
        }
    }
}
