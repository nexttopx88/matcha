package org.mike.matcha.game;

public interface GameCommand {
    public void execute(MatchManager matchManager);

    public record CreateMatchCommand(String name, String desc) implements GameCommand {
        @Override
        public void execute(MatchManager matchManager) {
            matchManager.createMatch(name, desc);
        }
    }
}
