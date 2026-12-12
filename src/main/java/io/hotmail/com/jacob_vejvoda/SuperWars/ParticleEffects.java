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
   BIG_EXPLODE(Particle.EXPLOSION_EMITTER),
   BLOCK_CRACK(Particle.BLOCK),
   BLOCK_DUST(Particle.BLOCK),
   BUBBLES(Particle.BUBBLE),
   CLOUD(Particle.CLOUD),
   CRITICALS(Particle.CRIT),
   ENCHANT_CRITS(Particle.ENCHANTED_HIT),
   ENCHANTS(Particle.ENCHANT),
   ENDER(Particle.PORTAL),
   EXPLODE(Particle.POOF),
   FLAME(Particle.FLAME),
   FIREWORKS(Particle.FIREWORK),
   HAPPY(Particle.HAPPY_VILLAGER),
   HEARTS(Particle.HEART),
   ITEM_CRACK(Particle.ITEM),
   INVIS_SWIRL(Particle.ENTITY_EFFECT),
   LARGE_EXPLODE(Particle.EXPLOSION),
   LARGE_SMOKE(Particle.LARGE_SMOKE),
   LAVA_SPARK(Particle.LAVA),
   LAVA(Particle.DRIPPING_LAVA),
   MOB_APPEARANCE(Particle.ELDER_GUARDIAN),
   NOTES(Particle.NOTE),
   REDSTONE_DUST(Particle.DUST),
   SLIME(Particle.ITEM_SLIME),
   SMOKE(Particle.SMOKE),
   SNOW(Particle.ITEM_SNOWBALL),
   SNOWBALL(Particle.ITEM_SNOWBALL),
   SPLASH(Particle.INSTANT_EFFECT),
   SUSPEND(Particle.UNDERWATER),
   SWIRL(Particle.ENTITY_EFFECT),
   WHITE_SWIRL(Particle.EFFECT),
   THUNDERCLOUD(Particle.ANGRY_VILLAGER),
   TOWN_AURA(Particle.MYCELIUM),
   VOID(Particle.UNDERWATER),
   WATER_SPLASH(Particle.SPLASH),
   WATER(Particle.DRIPPING_WATER),
   WATER_DROP(Particle.RAIN),
   WATER_WAKE(Particle.FISHING),
   WITCH_MAGIC(Particle.WITCH);

   private final Particle particle;

   ParticleEffects(Particle particle) {
      this.particle = particle;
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
      if (location == null || location.getWorld() == null) {
         return;
      }

      try {
         location.getWorld().spawnParticle(effect.particle, location, Math.max(count, 1), offsetX, offsetY, offsetZ, speed, effect.defaultData(), true);
      } catch (IllegalArgumentException ex) {
         // A particle this server version does not accept: skip it rather than break the ability.
      }
   }
}
