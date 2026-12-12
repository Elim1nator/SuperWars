package io.hotmail.com.jacob_vejvoda.SuperWars.skins;

import java.util.List;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

/** One way of changing how a player looks to everyone else. */
interface SkinBackend {
   /** Name shown in the console and in /sw skins. */
   String name();

   /**
    * Make the player look like the skin.
    *
    * @param shownName the name to show above the player's head, or null to keep their own
    */
   void apply(Player player, Skin skin, String shownName);

   /** Give the player their own skin back. */
   void reset(Player player);

   /** The skin the player shows right now, if the backend can tell. */
   Skin current(Player player);

   /** Make the player look like the target mob or player. Returns false when the backend cannot. */
   boolean disguiseAs(Player player, LivingEntity target);

   /**
    * Spawn look-alikes of the player that disappear on their own after the given time.
    * Returns the entities spawned; empty when the backend cannot make look-alikes.
    */
   List<LivingEntity> spawnDecoys(Player owner, Skin skin, String shownName, int count, int lifeTicks);
}
