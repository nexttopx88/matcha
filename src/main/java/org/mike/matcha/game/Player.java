package org.mike.matcha.game;

public class Player {
   private String playerId;
   private Position pos = new Position(0.0f, 0.0f);
   private float dir;

   public Player(String playerId) {
      this.playerId = playerId;
   }

   public Player(String playerId, Position pos, float dir) {
    this.playerId = playerId;
    this.pos = pos;
    this.dir = dir;
   }

   public void move(float dx, float dy) {
    pos = new Position(pos.x + dx, pos.y + dy);
   }

   public void updateDirection(float dir) {
    this.dir = dir;
   }

   public String getPlayerId() {
      return this.playerId;
   }

   public Position getPosition() {
    return this.pos;
   }

   public record Position(float x, float y) {}
}
