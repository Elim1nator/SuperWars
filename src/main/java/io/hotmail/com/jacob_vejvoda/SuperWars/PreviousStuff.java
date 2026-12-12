package io.hotmail.com.jacob_vejvoda.SuperWars;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

class PreviousStuff {
   public Location getLocation;
   public ItemStack[] getInventory;
   public ItemStack[] getArmour;
   public double getHealth;
   public int getFood;
   public float getXP;
   public int getLevel;
   public GameMode getGameMode;

   PreviousStuff(
      Location previousLocation,
      ItemStack[] previousInventory,
      ItemStack[] previousArmour,
      double previousHealth,
      int previousFood,
      float previousXP,
      int previousLevel,
      GameMode previousGM
   ) {
      this.getLocation = previousLocation;
      this.getInventory = previousInventory;
      this.getArmour = previousArmour;
      this.getHealth = previousHealth;
      this.getFood = previousFood;
      this.getXP = previousXP;
      this.getGameMode = previousGM;
      this.getLevel = previousLevel;
   }
}
