package org.mike.matcha.game;

import org.mike.matcha.game.Player.Position;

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
        public Position dirVec;

        public MoveCommand(String playerId, Position dirVec) {
            super(playerId);
            this.dirVec = dirVec;
            this.type = CommandType.MOVE;
        }

        @Override
        public void execute(Game game) {
            game.updatePlayerPosition(playerId, dirVec);
        }
    }
}
