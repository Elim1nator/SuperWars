package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.util.BlockIterator;
import org.bukkit.util.Vector;

public class Hero implements Listener {
   public static SuperWars plugin;

   public Hero(SuperWars instance) {
      plugin = instance;
   }

   public static Entity getCart(Player p) {
      for (Entity e : p.getNearbyEntities(3.0, 3.0, 3.0)) {
         if (e.getPassenger() != null && e.getPassenger().equals(p)) {
            return e;
         }
      }

      return null;
   }

   public int rand(int min, int max) {
      return min + (int)(Math.random() * (1 + max - min));
   }

   public double rand(double mind, double maxd) {
      int min = (int)(mind * 10.0);
      int max = (int)(maxd * 10.0);
      int r = this.rand(min, max);
      return r / 10.0;
   }

   private static List<Chunk> getNearbyChunks(Location l, int range) {
      List<Chunk> chunkList = new ArrayList<>();
      World world = l.getWorld();
      int chunks = range / 16 + 1;

      for (int x = l.getChunk().getX() - chunks; x < l.getChunk().getX() + chunks; x++) {
         for (int z = l.getChunk().getZ() - chunks; z < l.getChunk().getZ() + chunks; z++) {
            Chunk chunk = world.getChunkAt(x, z);
            if (chunk != null && chunk.isLoaded()) {
               chunkList.add(chunk);
            }
         }
      }

      return chunkList;
   }

   private static List<Entity> getEntitiesInNearbyChunks(Location l, int range, List<EntityType> entityTypes) {
      List<Entity> entities = new ArrayList<>();

      for (Chunk chunk : getNearbyChunks(l, range)) {
         if (entityTypes == null) {
            entities.addAll(Arrays.asList(chunk.getEntities()));
         } else {
            Entity[] var9;
            for (Entity e : var9 = chunk.getEntities()) {
               if (entityTypes.contains(e.getType())) {
                  entities.add(e);
               }
            }
         }
      }

      return entities;
   }

   public static List<Entity> getNearbyEntities(Location l, float range, List<EntityType> entityTypes) {
      List<Entity> entities = new ArrayList<>();

      for (Entity e : getEntitiesInNearbyChunks(l, (int)range, entityTypes)) {
         if (e.getLocation().distance(l) <= range) {
            entities.add(e);
         }
      }

      return entities;
   }

   public static Entity getTarget(Player player) {
      BlockIterator iterator = new BlockIterator(player.getWorld(), player.getLocation().toVector(), player.getEyeLocation().getDirection(), 0.0, 100);
      Entity target = null;

      while (iterator.hasNext()) {
         Block item = iterator.next();

         for (Entity entity : player.getNearbyEntities(100.0, 100.0, 100.0)) {
            if (entity instanceof LivingEntity && !entity.getType().equals(EntityType.BAT)) {
               int acc = 2;

               for (int x = -acc; x < acc; x++) {
                  for (int z = -acc; z < acc; z++) {
                     for (int y = -acc; y < acc; y++) {
                        if (entity.getLocation().getBlock().getRelative(x, y, z).equals(item)) {
                           return entity;
                        }
                     }
                  }
               }
            }
         }
      }

      return target;
   }

   public ArrayList<Player> getNearPlayers(Location l, int r) {
      Entity e = l.getWorld().spawnEntity(l, EntityType.EXPERIENCE_ORB);
      ArrayList<Player> pList = new ArrayList<>();

      for (Entity ent : e.getNearbyEntities(r, r, r)) {
         if (ent instanceof Player) {
            pList.add((Player)ent);
         }
      }

      e.remove();
      return pList;
   }

   public static ArrayList<Player> getNearPlayers(Entity e, int r, boolean addPlayer) {
      ArrayList<Player> pList = new ArrayList<>();

      for (Entity ent : e.getNearbyEntities(r, r, r)) {
         if (ent instanceof Player) {
            pList.add((Player)ent);
         }
      }

      if (addPlayer || e instanceof Player) {
         pList.add((Player)e);
      }

      return pList;
   }

   public boolean nearWall(Location l) {
      Location u = l.clone();
      u.setY(u.getY() - 1.0);
      if (u.getBlock().getType().equals(Material.AIR)) {
         for (int x = l.getBlockX() - 1; x <= l.getBlockX() + 1; x++) {
            for (int z = l.getBlockZ() - 1; z <= l.getBlockZ() + 1; z++) {
               Location newLoc = new Location(l.getWorld(), x, l.getY(), z);
               if (!newLoc.getBlock().getType().equals(Material.AIR)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static String getDirection(Player player) {
      double rot = (player.getLocation().getYaw() - 90.0F) % 360.0F;
      if (rot < 0.0) {
         rot += 360.0;
      }

      return getDirection(rot);
   }

   public void setAir(final Block b, int time) {
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            b.setType(Material.AIR);
         }
      }, time * 20);
   }

   public void setNearToAir(Block b, Material m) {
      if (b.getType().equals(m)) {
         b.setType(Material.AIR);
      } else {
         Location l = b.getLocation();

         for (double x = l.getX() - 1.0; x < l.getX() + 1.0; x++) {
            for (double y = l.getY() - 1.0; y < l.getY() + 1.0; y++) {
               for (double z = l.getZ() - 1.0; z < l.getZ() + 1.0; z++) {
                  if (new Location(l.getWorld(), x, y, z).getBlock().getType().equals(m)) {
                     new Location(l.getWorld(), x, y, z).getBlock().setType(Material.AIR);
                     return;
                  }
               }
            }
         }
      }
   }

   public void entityCauseDamage(final Entity source, final FallingBlock e, final int damage) {
      if (!e.isOnGround()) {
         for (Entity de : e.getNearbyEntities(1.0, 1.0, 1.0)) {
            if (de instanceof LivingEntity && !de.equals(source)) {
               ((LivingEntity)de).damage((int)Math.round(2.0 * damage));
            }
         }

         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
            @Override
            public void run() {
               Hero.this.entityCauseDamage(source, e, damage);
            }
         }, 2L);
      }
   }

   public static List<Block> getSphere(Block block1, int radius) {
      List<Block> blocks = new LinkedList<>();
      double xi = block1.getLocation().getX() + 0.5;
      double yi = block1.getLocation().getY() + 0.5;
      double zi = block1.getLocation().getZ() + 0.5;

      for (int v1 = 0; v1 <= 90; v1++) {
         double y = Math.sin((Math.PI / 180.0) * v1) * radius;
         double r = Math.cos((Math.PI / 180.0) * v1) * radius;
         if (v1 == 90) {
            r = 0.0;
         }

         for (int v2 = 0; v2 <= 90; v2++) {
            double x = Math.sin((Math.PI / 180.0) * v2) * r;
            double z = Math.cos((Math.PI / 180.0) * v2) * r;
            if (v2 == 90) {
               z = 0.0;
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi + y), (int)(zi + z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi + y), (int)(zi + z)));
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi + y), (int)(zi + z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi + y), (int)(zi + z)));
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi - y), (int)(zi + z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi - y), (int)(zi + z)));
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi + y), (int)(zi - z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi + y), (int)(zi - z)));
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi - y), (int)(zi - z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi - y), (int)(zi - z)));
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi - y), (int)(zi - z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi + x), (int)(yi - y), (int)(zi - z)));
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi + y), (int)(zi - z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi + y), (int)(zi - z)));
            }

            if (!blocks.contains(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi - y), (int)(zi + z)))) {
               blocks.add(block1.getWorld().getBlockAt((int)(xi - x), (int)(yi - y), (int)(zi + z)));
            }
         }
      }

      return blocks;
   }

   public static List<Location> circle(Player player, Location loc, Integer r, Integer h, Boolean hollow, Boolean sphere, int plus_y) {
      List<Location> circleblocks = new ArrayList<>();
      int cx = loc.getBlockX();
      int cy = loc.getBlockY();
      int cz = loc.getBlockZ();

      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            for (int y = sphere ? cy - r : cy; y < (sphere ? cy + r : cy + h); y++) {
               double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? (cy - y) * (cy - y) : 0);
               if (dist < r * r && (!hollow || !(dist < (r - 1) * (r - 1)))) {
                  Location l = new Location(loc.getWorld(), x, y + plus_y, z);
                  circleblocks.add(l);
               }
            }
         }
      }

      return circleblocks;
   }

   private static String getDirection(double rot) {
      if (0.0 <= rot && rot < 22.5) {
         return "North";
      } else if (22.5 <= rot && rot < 67.5) {
         return "Northeast";
      } else if (67.5 <= rot && rot < 112.5) {
         return "East";
      } else if (112.5 <= rot && rot < 157.5) {
         return "Southeast";
      } else if (157.5 <= rot && rot < 202.5) {
         return "South";
      } else if (202.5 <= rot && rot < 247.5) {
         return "Southwest";
      } else if (247.5 <= rot && rot < 292.5) {
         return "West";
      } else if (292.5 <= rot && rot < 337.5) {
         return "Northwest";
      } else {
         return 337.5 <= rot && rot < 360.0 ? "North" : null;
      }
   }

   public void hookPull(Entity e, Location loc) {
      Location entityLoc = e.getLocation();
      entityLoc.setY(entityLoc.getY() + 0.5);
      e.teleport(entityLoc);
      double g = -0.08;
      double d = loc.distance(entityLoc);
      double v_x = (1.0 + 0.07 * d) * (loc.getX() - entityLoc.getX()) / d;
      double v_y = (1.0 + 0.03 * d) * (loc.getY() - entityLoc.getY()) / d - 0.5 * g * d;
      double v_z = (1.0 + 0.07 * d) * (loc.getZ() - entityLoc.getZ()) / d;
      Vector v = e.getVelocity();
      v.setX(v_x);
      v.setY(v_y);
      v.setZ(v_z);
      e.setVelocity(v);
   }

   public void quickCool(Player p, final String s, int time) {
      SuperWars.Game g = plugin.getGame(p);
      final User u = g.getPlayerList.get(plugin.getIndex(p));
      u.setCooling(s);
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               u.stopCooling(s);
            } catch (Exception var2) {
            }
         }
      }, 20 * time);
   }

   public void quickTickCool(Player p, final String s, int time) {
      SuperWars.Game g = plugin.getGame(p);
      final User u = g.getPlayerList.get(plugin.getIndex(p));
      u.setCooling(s);
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               u.stopCooling(s);
            } catch (Exception var2) {
            }
         }
      }, time);
   }

   public void startCoolTimer(final Player player, final String ability, final int startSeconds, int passedSeconds) {
      if (passedSeconds <= 0 && plugin.langFile.getString("usePower") != null) {
         player.getPlayer()
            .sendMessage(plugin.langFile.getString("usePower").replace("&", "§").replace("<player>", player.getDisplayName()).replace("<power>", ability));
      }

      if (plugin.getGame(player) != null) {
         if (plugin.getConfig().getBoolean("enableBossBar")) {
            String tittle = ability + " Ability";
            BossBar bar;
            if (!plugin.bossBars.containsKey(player)) {
               BarColor bc = BarColor.valueOf(plugin.getConfig().getString("bossBarSettings.defaultColor"));
               BarStyle bs = BarStyle.valueOf(plugin.getConfig().getString("bossBarSettings.defaultStyle"));
               bar = Bukkit.createBossBar(tittle, bc, bs, new BarFlag[]{BarFlag.CREATE_FOG});
               bar.setVisible(true);
               plugin.bossBars.put(player, bar);
               bar.addPlayer(player);
            } else {
               bar = plugin.bossBars.get(player);
            }

            float time = (float)startSeconds - passedSeconds;
            float maxTime = startSeconds;
            float setTime = time * 100.0F / maxTime;
            bar.setProgress(setTime / 100.0F);
         }

         if (passedSeconds != startSeconds) {
            final int newPassedSeconds = passedSeconds + 1;
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  Hero.this.startCoolTimer(player, ability, startSeconds, newPassedSeconds);
               }
            }, 20L);
         } else {
            try {
               SuperWars.Game game2 = plugin.getGame(player);
               User uc = game2.getPlayerList.get(plugin.getIndex(player));
               uc.setCooling(false);
               if (plugin.langFile.getString("powerAvailable") != null) {
                  player.getPlayer()
                     .sendMessage(
                        plugin.langFile.getString("powerAvailable").replace("&", "§").replace("<player>", player.getDisplayName()).replace("<power>", ability)
                     );
               }

               if (plugin.getConfig().getBoolean("enableBossBar")) {
                  plugin.clearBossBar(player);
               }
            } catch (Exception var10) {
            }
         }
      }
   }
}
