package io.hotmail.com.jacob_vejvoda.SuperWars.skins;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

/**
 * Changes the player's real game profile through Paper's API. Everyone,
 * the player included, sees the new skin, and no other plugin is needed.
 * Only loaded on Paper (and its forks): Spigot has no such API.
 */
final class PaperSkinBackend implements SkinBackend {
   private static final String TEXTURES = "textures";

   private final Plugin plugin;
   /** Each player's own skin before we changed it; an empty Optional means they had none. */
   private final Map<UUID, Optional<ProfileProperty>> originals = new HashMap<>();
   private final boolean mannequins;

   PaperSkinBackend(Plugin plugin) {
      this.plugin = plugin;
      this.mannequins = classExists("org.bukkit.entity.Mannequin");
   }

   static boolean isSupported() {
      try {
         Player.class.getMethod("setPlayerProfile", PlayerProfile.class);
         return true;
      } catch (NoClassDefFoundError | NoSuchMethodException ex) {
         return false;
      }
   }

   private static boolean classExists(String name) {
      try {
         Class.forName(name);
         return true;
      } catch (ClassNotFoundException ex) {
         return false;
      }
   }

   @Override
   public String name() {
      return "Paper";
   }

   @Override
   public void apply(Player player, Skin skin, String shownName) {
      PlayerProfile profile = player.getPlayerProfile();
      this.originals.computeIfAbsent(player.getUniqueId(), id -> texturesOf(profile));
      profile.removeProperty(TEXTURES);
      profile.setProperty(new ProfileProperty(TEXTURES, skin.value(), skin.signature()));
      player.setPlayerProfile(profile);
      if (shownName != null) {
         player.setDisplayName(shownName);
         player.setPlayerListName(shownName);
      }
   }

   @Override
   public void reset(Player player) {
      Optional<ProfileProperty> original = this.originals.remove(player.getUniqueId());
      if (original == null) {
         return;
      }

      PlayerProfile profile = player.getPlayerProfile();
      profile.removeProperty(TEXTURES);
      original.ifPresent(profile::setProperty);
      player.setPlayerProfile(profile);
      player.setDisplayName(null);
      player.setPlayerListName(null);
   }

   @Override
   public Skin current(Player player) {
      return texturesOf(player.getPlayerProfile()).map(p -> new Skin(p.getValue(), p.getSignature())).orElse(null);
   }

   @Override
   public boolean disguiseAs(Player player, LivingEntity target) {
      if (!(target instanceof Player other)) {
         return false;
      }

      Skin skin = this.current(other);
      if (skin == null || !skin.isValid()) {
         return false;
      }

      this.apply(player, skin, null);
      return true;
   }

   @Override
   public List<LivingEntity> spawnDecoys(Player owner, Skin skin, String shownName, int count, int lifeTicks) {
      if (!this.mannequins || skin == null) {
         return List.of();
      }

      return Decoys.spawn(this.plugin, owner, skin, shownName == null ? owner.getName() : shownName, count, lifeTicks);
   }

   private static Optional<ProfileProperty> texturesOf(PlayerProfile profile) {
      for (ProfileProperty property : profile.getProperties()) {
         if (TEXTURES.equals(property.getName())) {
            return Optional.of(property);
         }
      }

      return Optional.empty();
   }

   /** Kept apart so servers older than 1.21.9, which have no mannequins, never load it. */
   private static final class Decoys {
      static List<LivingEntity> spawn(Plugin plugin, Player owner, Skin skin, String name, int count, int lifeTicks) {
         ResolvableProfile profile = ResolvableProfile.resolvableProfile()
            .name(name.length() > 16 ? name.substring(0, 16) : name)
            .addProperty(new ProfileProperty(TEXTURES, skin.value(), skin.signature()))
            .build();
         List<LivingEntity> spawned = new ArrayList<>();

         for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            Location at = owner.getLocation().add(Math.cos(angle) * 1.5, 0, Math.sin(angle) * 1.5);
            Mannequin decoy = owner.getWorld().spawn(at, Mannequin.class, m -> {
               m.setProfile(profile);
               m.setDescription(null);
               m.setCustomName(name);
               m.setCustomNameVisible(true);
               m.setPersistent(false);
            });
            spawned.add(decoy);
         }

         // Shuffle the decoys around so they don't stand still like statues.
         final int[] age = {0};
         plugin.getServer().getScheduler().runTaskTimer(plugin, task -> {
            age[0] += 10;
            boolean anyAlive = false;
            for (LivingEntity decoy : spawned) {
               if (decoy.isValid()) {
                  anyAlive = true;
                  if (age[0] >= lifeTicks) {
                     decoy.remove();
                  } else if (decoy.isOnGround()) {
                     decoy.setVelocity(new Vector(Math.random() - 0.5, 0.35, Math.random() - 0.5).multiply(0.6));
                  }
               }
            }

            if (!anyAlive || age[0] >= lifeTicks) {
               task.cancel();
            }
         }, 10L, 10L);
         return spawned;
      }
   }
}
