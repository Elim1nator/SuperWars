package io.hotmail.com.jacob_vejvoda.SuperWars;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.inventory.ItemStack;

/**
 * Replacement for the old NMS packet based particle helper. Keeps the
 * original effect names so the hero code did not have to change, and maps
 * them onto the Bukkit {@link Particle} API, which works on Spigot and Paper.
 */
public enum ParticleEffects {
   BIG_EXPLODE("EXPLOSION_EMITTER"),
   BLOCK_CRACK("BLOCK"),
   BLOCK_DUST("BLOCK"),
   BUBBLES("BUBBLE"),
   CLOUD("CLOUD"),
   CRITICALS("CRIT"),
   ENCHANT_CRITS("ENCHANTED_HIT"),
   ENCHANTS("ENCHANT"),
   ENDER("PORTAL"),
   EXPLODE("POOF"),
   FLAME("FLAME"),
   FIREWORKS("FIREWORK"),
   HAPPY("HAPPY_VILLAGER"),
   HEARTS("HEART"),
   ITEM_CRACK("ITEM"),
   INVIS_SWIRL("ENTITY_EFFECT"),
   LARGE_EXPLODE("EXPLOSION"),
   LARGE_SMOKE("LARGE_SMOKE"),
   LAVA_SPARK("LAVA"),
   LAVA("DRIPPING_LAVA"),
   MOB_APPEARANCE("ELDER_GUARDIAN"),
   NOTES("NOTE"),
   REDSTONE_DUST("DUST"),
   SLIME("ITEM_SLIME"),
   SMOKE("SMOKE"),
   SNOW("ITEM_SNOWBALL", "SNOWFLAKE"),
   SNOWBALL("ITEM_SNOWBALL", "SNOWFLAKE"),
   SPLASH("INSTANT_EFFECT"),
   SUSPEND("UNDERWATER"),
   SWIRL("ENTITY_EFFECT"),
   WHITE_SWIRL("EFFECT"),
   THUNDERCLOUD("ANGRY_VILLAGER"),
   TOWN_AURA("MYCELIUM"),
   VOID("UNDERWATER"),
   WATER_SPLASH("SPLASH"),
   WATER("DRIPPING_WATER"),
   WATER_DROP("RAIN"),
   WATER_WAKE("FISHING"),
   WITCH_MAGIC("WITCH");

   /** Null when this server has none of the candidate particles. */
   private final Particle particle;

   /**
    * Particles are looked up by name, newest name first, so a particle that a
    * later Minecraft version renames or drops only disables that one effect
    * instead of failing to load the whole enum.
    */
   ParticleEffects(String... names) {
      Particle found = null;
      for (String name : names) {
         try {
            found = Particle.valueOf(name);
            break;
         } catch (IllegalArgumentException ex) {
            // Not on this server version; try the next name.
         }
      }

      this.particle = found;
   }

   public Particle getParticle() {
      return this.particle;
   }

   /** Default data for particles that need some (dust colour, block or item). */
   private Object defaultData() {
      Class<?> type = this.particle.getDataType();
      if (type == Particle.DustOptions.class) {
         return new Particle.DustOptions(Color.RED, 1.0F);
      } else if (type == Color.class) {
         return Color.WHITE;
      } else if (type == ItemStack.class) {
         return new ItemStack(Material.STONE);
      } else if (type == org.bukkit.block.data.BlockData.class) {
         return Material.STONE.createBlockData();
      } else if (type == Float.class) {
         return 1.0F;
      } else if (type == Integer.class) {
         return 0;
      }
      return null;
   }

   public static void sendToLocation(ParticleEffects effect, Location location, float offsetX, float offsetY, float offsetZ, float speed, int count) {
      if (effect.particle == null || location == null || location.getWorld() == null) {
         return;
      }

      try {
         location.getWorld().spawnParticle(effect.particle, location, Math.max(count, 1), offsetX, offsetY, offsetZ, speed, effect.defaultData(), true);
      } catch (IllegalArgumentException ex) {
         // A particle this server version does not accept: skip it rather than break the ability.
      }
   }
}
