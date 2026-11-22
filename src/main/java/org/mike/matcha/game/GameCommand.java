package org.mike.matcha.game;

import org.mike.matcha.game.Player.Position;

public abstract class GameCommand implements Runnable {
    public Game game;
    public String playerId;
    public CommandType type;

    public enum CommandType {
        JOIN,
        LEAVE,
        MOVE
    }

    public GameCommand(String playerId, Game game) {
        this.playerId = playerId;
        this.game = game;
    }
    
    public abstract void run();

    public static class JoinCommand extends GameCommand {
        public JoinCommand(String playerId, Game game) {
            super(playerId, game);
            this.type = CommandType.JOIN;
        }

        @Override
        public void run() {
            Player player = new Player(playerId);
            game.addPlayer(player);
        }
    }

    public static class LeaveCommand extends GameCommand {
        public LeaveCommand(String playerId, Game game) {
            super(playerId, game);
            this.type = CommandType.LEAVE;
        }

        @Override
        public void run() {
            game.removePlayer(playerId);
        }
    }

    public static class MoveCommand extends GameCommand {
        public Position dirVec;

        public MoveCommand(String playerId, Game game, Position dirVec) {
            super(playerId, game);
            this.dirVec = dirVec;
            this.type = CommandType.MOVE;
        }

        @Override
        public void run() {
            game.updatePlayerPosition(playerId, dirVec);
        }
    }
}
