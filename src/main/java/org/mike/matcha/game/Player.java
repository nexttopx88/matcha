package org.mike.matcha.game;

public class Player {
   private static final Position START_POSITION = new Position(400.0f, 300.0f);
   private String playerId;
   private Position pos = START_POSITION;

   public Player(String playerId) {
      this.playerId = playerId;
   }

   public Player(String playerId, Position pos) {
    this.playerId = playerId;
    this.pos = pos;
   }

   public void move(float dx, float dy) {
    pos = new Position(pos.x + dx, pos.y + dy);
   }

   public String getPlayerId() {
      return this.playerId;
   }

   public Position getPosition() {
    return this.pos;
   }

   public record Position(float x, float y) {}
}
