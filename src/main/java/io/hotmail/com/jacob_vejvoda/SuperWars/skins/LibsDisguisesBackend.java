package io.hotmail.com.jacob_vejvoda.SuperWars.skins;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.plugin.Plugin;

/**
 * Uses the LibsDisguises plugin, when it is installed. This is the way to get
 * skins on plain Spigot, and it can also show the hero's name above the
 * player's head and disguise players as mobs. LibsDisguises is called through
 * reflection so SuperWars still loads when it is missing.
 */
final class LibsDisguisesBackend implements SkinBackend {
   private final Plugin plugin;
   private final Class<?> disguiseClass;
   private final Class<?> playerDisguiseClass;
   private final Class<?> mobDisguiseClass;
   private final Class<?> disguiseTypeClass;
   private final Method disguiseToAll;
   private final Method undisguiseToAll;
   private final Method getDisguise;
   private final Method setSkin;
   private final Method getType;

   LibsDisguisesBackend(Plugin plugin, Plugin libsDisguises) throws ReflectiveOperationException {
      this.plugin = plugin;
      ClassLoader loader = libsDisguises.getClass().getClassLoader();
      Class<?> api = Class.forName("me.libraryaddict.disguise.DisguiseAPI", true, loader);
      this.disguiseClass = Class.forName("me.libraryaddict.disguise.disguisetypes.Disguise", true, loader);
      this.playerDisguiseClass = Class.forName("me.libraryaddict.disguise.disguisetypes.PlayerDisguise", true, loader);
      this.mobDisguiseClass = Class.forName("me.libraryaddict.disguise.disguisetypes.MobDisguise", true, loader);
      this.disguiseTypeClass = Class.forName("me.libraryaddict.disguise.disguisetypes.DisguiseType", true, loader);
      this.disguiseToAll = api.getMethod("disguiseToAll", Entity.class, this.disguiseClass);
      this.undisguiseToAll = api.getMethod("undisguiseToAll", Entity.class);
      this.getDisguise = api.getMethod("getDisguise", Entity.class);
      this.setSkin = this.playerDisguiseClass.getMethod("setSkin", String.class);
      this.getType = this.disguiseTypeClass.getMethod("getType", Entity.class);
   }

   @Override
   public String name() {
      return "LibsDisguises";
   }

   @Override
   public void apply(Player player, Skin skin, String shownName) {
      this.disguise(player, skin, shownName == null ? player.getName() : shownName);
   }

   private boolean disguise(Entity entity, Skin skin, String shownName) {
      try {
         Object disguise = this.playerDisguiseClass.getConstructor(String.class).newInstance(shownName);
         this.setSkin.invoke(disguise, profileJson(shownName, skin));
         this.disguiseToAll.invoke(null, entity, disguise);
         return true;
      } catch (ReflectiveOperationException | RuntimeException ex) {
         this.plugin.getLogger().log(Level.WARNING, "LibsDisguises could not disguise " + entity.getName(), ex);
         return false;
      }
   }

   @Override
   public void reset(Player player) {
      try {
         this.undisguiseToAll.invoke(null, player);
      } catch (ReflectiveOperationException | RuntimeException ex) {
         this.plugin.getLogger().log(Level.WARNING, "LibsDisguises could not undisguise " + player.getName(), ex);
      }
   }

   @Override
   public Skin current(Player player) {
      return null;
   }

   @Override
   public boolean disguiseAs(Player player, LivingEntity target) {
      try {
         Object existing = this.getDisguise.invoke(null, target);
         Object disguise;
         if (existing != null) {
            disguise = this.disguiseClass.getMethod("clone").invoke(existing);
         } else {
            Object type = this.getType.invoke(null, target);
            disguise = this.mobDisguiseClass.getConstructor(this.disguiseTypeClass).newInstance(type);
         }

         this.disguiseToAll.invoke(null, player, disguise);
         return true;
      } catch (ReflectiveOperationException | RuntimeException ex) {
         this.plugin.getLogger().log(Level.WARNING, "LibsDisguises could not disguise " + player.getName() + " as " + target.getType(), ex);
         return false;
      }
   }

   @Override
   public List<LivingEntity> spawnDecoys(Player owner, Skin skin, String shownName, int count, int lifeTicks) {
      List<LivingEntity> spawned = new ArrayList<>();
      String name = shownName == null ? owner.getName() : shownName;

      for (int i = 0; i < count; i++) {
         Wolf wolf = (Wolf)owner.getWorld().spawnEntity(owner.getLocation(), EntityType.WOLF);
         wolf.setAdult();
         wolf.setOwner(owner);
         wolf.setPersistent(false);
         spawned.add(wolf);
         if (skin != null) {
            this.disguise(wolf, skin, name);
         }
      }

      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> spawned.forEach(Entity::remove), lifeTicks);
      return spawned;
   }

   /** LibsDisguises reads a game profile written as JSON in setSkin. */
   private static String profileJson(String name, Skin skin) {
      JsonObject property = new JsonObject();
      property.addProperty("name", "textures");
      property.addProperty("value", skin.value());
      property.addProperty("signature", skin.signature());
      JsonArray properties = new JsonArray();
      properties.add(property);
      JsonObject profile = new JsonObject();
      profile.addProperty("id", java.util.UUID.nameUUIDFromBytes(("SuperWars:" + name).getBytes()).toString());
      profile.addProperty("name", name.length() > 16 ? name.substring(0, 16) : name);
      profile.add("properties", properties);
      return profile.toString();
   }
}
