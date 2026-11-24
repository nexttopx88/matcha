package org.mike.matcha.game;

import org.mike.matcha.game.Player.Direction;

// TODO: make field immutable (and private?)
// TODO: convert to interface and records
public abstract class GameCommand {
    public String playerId;
    public CommandType type;

    public enum CommandType {
        JOIN,
        LEAVE,
        MOVE
    }

    public GameCommand(String playerId) {
        this.playerId = playerId;
    }

    public abstract void execute(Game game);

    public static class JoinCommand extends GameCommand {
        public JoinCommand(String playerId) {
            super(playerId);
            this.type = CommandType.JOIN;
        }

        @Override
        public void execute(Game game) {
            Player player = new Player(playerId);
            game.addPlayer(player);
        }
    }

    public static class LeaveCommand extends GameCommand {
        public LeaveCommand(String playerId) {
            super(playerId);
            this.type = CommandType.LEAVE;
        }

        @Override
        public void execute(Game game) {
            game.removePlayer(playerId);
        }
    }

    public static class MoveCommand extends GameCommand {
        public Direction direction;

        public MoveCommand(String playerId, Direction direction) {
            super(playerId);
            this.direction = direction;
            this.type = CommandType.MOVE;
        }

        @Override
        public void execute(Game game) {
            game.updatePlayerDirection(playerId, direction);
        }
    }
}
