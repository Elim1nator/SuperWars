package io.hotmail.com.jacob_vejvoda.SuperWars;

import java.util.ArrayList;
import org.bukkit.entity.Player;

public class User {
   private Player player;
   private PreviousStuff previousStuff;
   private String hero;
   private int lives;
   private boolean sneaking = false;
   private boolean jumping = false;
   private boolean cooling = false;
   private String string = "string";
   private ArrayList<String> coolList = new ArrayList<>();

   public User(Player p, PreviousStuff ps, String h, int l) {
      this.setPlayer(p);
      this.setPreviousStuff(ps);
      this.setHero(h);
      this.setLives(l);
   }

   public void setCooling(String s) {
      if (!this.coolList.contains(s)) {
         this.coolList.add(s);
      }
   }

   public void stopCooling(String s) {
      if (this.coolList.contains(s)) {
         this.coolList.remove(s);
      }
   }

   public boolean isCooling(String s) {
      return this.coolList.contains(s);
   }

   public boolean isCooling() {
      return this.cooling;
   }

   public void setCooling(boolean cooling) {
      this.cooling = cooling;
   }

   public Player getPlayer() {
      return this.player;
   }

   public void setPlayer(Player player) {
      this.player = player;
   }

   public PreviousStuff getPreviousStuff() {
      return this.previousStuff;
   }

   public void setPreviousStuff(PreviousStuff previousStuff) {
      this.previousStuff = previousStuff;
   }

   public String getHero() {
      return this.hero;
   }

   public void setHero(String hero) {
      this.hero = hero;
   }

   public int getLives() {
      return this.lives;
   }

   public void setLives(int lives) {
      this.lives = lives;
   }

   public boolean isSneaking() {
      return this.sneaking;
   }

   public void setSneaking(boolean sneaking) {
      this.sneaking = sneaking;
   }

   public boolean isJumping() {
      return this.jumping;
   }

   public void setJumping(boolean jumping) {
      this.jumping = jumping;
   }

   public String getString() {
      return this.string;
   }

   public void setString(String string) {
      this.string = string;
   }
}
