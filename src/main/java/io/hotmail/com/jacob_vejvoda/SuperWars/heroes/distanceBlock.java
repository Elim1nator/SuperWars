package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import org.bukkit.Location;

class distanceBlock {
   public double distance;
   public Location location;

   distanceBlock(double d, Location l) {
      this.distance = d;
      this.location = l;
   }

   @Override
   public String toString() {
      return "Distance: " + this.distance + " Location: " + this.location;
   }
}
