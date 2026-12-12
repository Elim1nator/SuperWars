package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Storm extends Hero {
   public Storm(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         try {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("Storm") && game.getStarted) {
               String state = user.getString();
               if (state.equals("on")) {
                  player.setVelocity(player.getLocation().getDirection().multiply(1));
               } else if (state.equals("hover")) {
                  player.setVelocity(new Vector(0, 0, 0));
               }
            }
         } catch (Exception var6) {
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerInteract(PlayerInteractEvent event) {
      if (!event.getAction().equals(Action.PHYSICAL)) {
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("Storm") && game.getStarted) {
               try {
                  ItemStack item = player.getItemInHand();
                  String name = item.getItemMeta().getDisplayName();
                  if (!item.getType().equals(Material.NETHER_STAR) || !name.contains("§fWeather")) {
                     if (item.getType().equals(Material.SNOW_BALL) && name.contains("§fWind")) {
                        event.setCancelled(true);
                        player.updateInventory();
                        if (!user.isCooling("wind")) {
                           if (!event.getAction().equals(Action.LEFT_CLICK_AIR) && !event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                              if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                                 Location eyeLoc = player.getEyeLocation();
                                 double px = eyeLoc.getX();
                                 double py = eyeLoc.getY();
                                 double pz = eyeLoc.getZ();
                                 double yaw = Math.toRadians(eyeLoc.getYaw() + 90.0F);
                                 double pitch = Math.toRadians(eyeLoc.getPitch() + 90.0F);
                                 double x = Math.sin(pitch) * Math.cos(yaw);
                                 double y = Math.sin(pitch) * Math.sin(yaw);
                                 double z = Math.cos(pitch);

                                 for (int j = 1; j <= 10; j++) {
                                    if (getTarget(player) != null) {
                                       Entity attacked = getTarget(player);
                                       if (attacked instanceof LivingEntity) {
                                          ((LivingEntity)attacked).damage((int)Math.round(12.0));
                                          plugin.displayParticles("LARGE_SMOKE", attacked.getLocation(), 1.0, 15);
                                          attacked.setVelocity(player.getLocation().getDirection().multiply(2.5));
                                       }
                                    }
                                 }

                                 for (int i = 1; i <= 15; i++) {
                                    Location loc = new Location(player.getWorld(), px + i * x, py + i * z, pz + i * y);
                                    plugin.displayParticles("LARGE_SMOKE", loc, 1.0, 5);
                                    if (loc.getBlock().getType() != Material.AIR) {
                                       i = 50;
                                    }
                                 }
                              }
                           } else if (getTarget(player) != null) {
                              Entity attacked = getTarget(player);
                              if (attacked instanceof LivingEntity) {
                                 ((LivingEntity)attacked).damage((int)Math.round(2.0));
                                 ((LivingEntity)attacked).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 110, 2), true);
                                 plugin.displayParticles("LARGE_SMOKE", attacked.getLocation(), 1.0, 15);
                              }
                           }

                           this.quickCool(player, "wind", 8);
                        }
                     } else if (item.getType().equals(Material.BUCKET) && name.contains("§9Rain")) {
                        player.getWorld().setStorm(true);
                        player.sendMessage("Calling rain clouds...");
                        player.setItemInHand(this.getRain("on"));
                        player.updateInventory();
                     } else if (item.getType().equals(Material.WATER_BUCKET) && name.contains("§9Rain")) {
                        player.getWorld().setStorm(false);
                        player.sendMessage("Dispersing rain clouds...");
                        player.setItemInHand(this.getRain("off"));
                        event.setCancelled(true);
                        player.updateInventory();
                     } else if (item.getType().equals(Material.FEATHER) && name.contains("§7Flight")) {
                        String newState = "off";
                        if (name.contains("on")) {
                           player.setItemInHand(this.getFly("hover"));
                           newState = "hover";
                           player.setAllowFlight(true);
                           player.setFlying(true);
                        } else if (name.contains("off")) {
                           player.setItemInHand(this.getFly("on"));
                           newState = "on";
                           player.setAllowFlight(true);
                        } else if (name.contains("hover")) {
                           player.setItemInHand(this.getFly("off"));
                           newState = "off";
                           player.setAllowFlight(false);
                        }

                        user.setString(newState);
                     }
                  } else if (player.getWorld().hasStorm()) {
                     if (!event.getAction().equals(Action.LEFT_CLICK_AIR) && !event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                        if ((event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) && !user.isCooling()) {
                           spawnTornado(
                              plugin,
                              player.getTargetBlock(null, 200).getLocation(),
                              Material.WEB,
                              (byte)0,
                              player.getLocation().getDirection(),
                              2.0,
                              50,
                              1000L,
                              true,
                              true
                           );
                           user.setCooling(true);
                           this.startCoolTimer(player, "Tornado", 30, 0);
                        }
                     } else if (!user.isCooling("lightning")) {
                        Location strike = player.getTargetBlock(null, 200).getLocation();
                        player.getWorld().strikeLightning(strike);
                        Double x = strike.getX();
                        Double y = strike.getY();
                        Double z = strike.getZ();
                        strike.getWorld().createExplosion(x, y, z, 2.0F, true, true);
                        this.quickCool(player, "lightning", 3);
                     }
                  }
               } catch (Exception var26) {
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onEntityAttack(EntityDamageByEntityEvent event) {
      try {
         Entity eAttacker = event.getDamager();
         Entity eVictim = event.getEntity();
         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("Storm") && game.getStarted && attacker.getItemInHand().getType().equals(Material.AIR)) {
                  event.setDamage(1.5);
                  eVictim.setVelocity(attacker.getLocation().getDirection().multiply(0.5));
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEntityDamage(EntityDamageEvent event) {
      if (event.getEntity() instanceof Player) {
         try {
            Player player = (Player)event.getEntity();
            if (plugin.getGame(player) != null) {
               SuperWars.Game game = plugin.getGame(player);
               User user = game.getPlayerList.get(plugin.getIndex(player));
               if (event.getCause() == DamageCause.FALL && user.getHero().equals("Storm")) {
                  event.setDamage(event.getDamage() / 2.0);
               }
            }
         } catch (Exception var5) {
         }
      }
   }

   public ItemStack getWind() {
      ItemStack ball = new ItemStack(Material.SNOW_BALL);
      ItemMeta meta = ball.getItemMeta();
      meta.setDisplayName("§fWind");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right-click to blow players");
      loreList.add("§8Left-click to freeze players");
      meta.setLore(loreList);
      ball.setItemMeta(meta);
      return ball;
   }

   public ItemStack getWeather() {
      ItemStack star = new ItemStack(Material.NETHER_STAR);
      ItemMeta meta = star.getItemMeta();
      meta.setDisplayName("§fWeather");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§7Right-click to strike lightning");
      loreList.add("§7Left-click to create a tornado");
      loreList.add("§7It must be raining to do these");
      meta.setLore(loreList);
      star.setItemMeta(meta);
      return star;
   }

   public ItemStack getRain(String state) {
      ItemStack bucket;
      if (state.equals("on")) {
         bucket = new ItemStack(Material.WATER_BUCKET);
      } else {
         if (!state.equals("off")) {
            return null;
         }

         bucket = new ItemStack(Material.BUCKET);
      }

      ItemMeta meta = bucket.getItemMeta();
      meta.setDisplayName("§9Rain - " + state);
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§1Right-click to toggle the rain");
      meta.setLore(loreList);
      bucket.setItemMeta(meta);
      return bucket;
   }

   public ItemStack getFly(String state) {
      ItemStack feather = new ItemStack(Material.FEATHER);
      ItemMeta meta = feather.getItemMeta();
      if (state.equals("on")) {
         meta.setDisplayName("§7Flight - on");
      } else if (state.equals("hover")) {
         meta.setDisplayName("§7Flight - hover");
      } else {
         meta.setDisplayName("§7Flight - off");
      }

      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right-click to toggle flight type");
      meta.setLore(loreList);
      feather.setItemMeta(meta);
      return feather;
   }

   public void addPotionEffects(Player player) {
      try {
         SuperWars.Game game = plugin.getGame(player);
         if (game.getStarted) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 1), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
            Location l = player.getLocation();
            l.setY(l.getY() - 1.0);
            if (!l.getBlock().getType().equals(Material.AIR)) {
               User user = game.getPlayerList.get(plugin.getIndex(player));
               user.setString("off");
               player.setAllowFlight(false);

               for (ItemStack it : player.getInventory()) {
                  if (it.getType().equals(Material.FEATHER) && it.getItemMeta().getDisplayName().contains("§7Flight")) {
                     player.getInventory().remove(it);
                     player.getInventory().addItem(new ItemStack[]{this.getFly("off")});
                  }
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   public static void spawnTornado(
      final JavaPlugin plugin,
      final Location location,
      final Material material,
      final byte data,
      final Vector direction,
      double speed,
      final int amount_of_blocks,
      long time,
      final boolean spew,
      final boolean explode
   ) {
      if (direction != null) {
         direction.normalize().multiply(speed);
      }

      class VortexBlock {
         private Entity entity;
         public boolean removable;
         private float ticker_vertical;
         private float ticker_horisontal;

         public VortexBlock(Location l, Material m, byte d, boolean var4, boolean var5, JavaPlugin var6) {
            this.val$spew = var4;
            this.val$explode = var5;
            this.val$plugin = var6;
            this.removable = true;
            this.ticker_vertical = 0.0F;
            this.ticker_horisontal = (float)(Math.random() * 2.0 * Math.PI);
            if (l.getBlock().getType() != Material.AIR) {
               Block b = l.getBlock();
               this.entity = l.getWorld().spawnFallingBlock(l, b.getType(), b.getData());
               if (b.getType() != Material.WATER) {
                  b.setType(Material.AIR);
               }

               this.removable = !var4;
            } else {
               this.entity = l.getWorld().spawnFallingBlock(l, m, d);
               this.removable = !var5;
            }

            this.addMetadata();
         }

         public VortexBlock(Entity e, boolean var2, boolean var3, JavaPlugin var4) {
            this.val$spew = var2;
            this.val$explode = var3;
            this.val$plugin = var4;
            this.removable = true;
            this.ticker_vertical = 0.0F;
            this.ticker_horisontal = (float)(Math.random() * 2.0 * Math.PI);
            this.entity = e;
            this.removable = false;
            this.addMetadata();
         }

         private void addMetadata() {
            this.entity.setMetadata("vortex", new FixedMetadataValue(this.val$plugin, "protected"));
         }

         public void remove() {
            if (this.removable) {
               this.entity.remove();
            }

            this.entity.removeMetadata("vortex", this.val$plugin);
         }

         public HashSet<VortexBlock> tick() {
            double radius = Math.sin(this.verticalTicker()) * 2.0;
            float horisontal = this.horisontalTicker();
            Vector v = new Vector(radius * Math.cos(horisontal), 0.5, radius * Math.sin(horisontal));
            HashSet<VortexBlock> new_blocks = new HashSet<>();
            Block b = this.entity.getLocation().add(v.clone().normalize()).getBlock();
            if (b.getType() != Material.AIR) {
               new_blocks.add(new VortexBlock(b.getLocation(), b.getType(), b.getData(), this.val$spew, this.val$explode, this.val$plugin));
            }

            for (Entity e : this.entity.getNearbyEntities(1.0, 1.0, 1.0)) {
               if (!e.hasMetadata("vortex")) {
                  new_blocks.add(new VortexBlock(e, this.val$spew, this.val$explode, this.val$plugin));
               }
            }

            this.setVelocity(v);
            return new_blocks;
         }

         private void setVelocity(Vector v) {
            this.entity.setVelocity(v);
         }

         private float verticalTicker() {
            if (this.ticker_vertical < 1.0F) {
               this.ticker_vertical += 0.05F;
            }

            return this.ticker_vertical;
         }

         private float horisontalTicker() {
            return this.ticker_horisontal += 0.8F;
         }
      }

      final HashSet<VortexBlock> clear = new HashSet<>();
      final int id = (new BukkitRunnable() {
         private ArrayDeque<VortexBlock> blocks = new ArrayDeque<>();

         public void run() {
            if (direction != null) {
               location.add(direction);
            }

            for (int i = 0; i < 10; i++) {
               this.checkListSize();
               VortexBlock vb = new VortexBlock(location, material, data, spew, explode, plugin);
               this.blocks.add(vb);
               clear.add(vb);
            }

            ArrayDeque<VortexBlock> que = new ArrayDeque<>();

            for (VortexBlock vb : this.blocks) {
               for (VortexBlock temp : vb.tick()) {
                  que.add(temp);
               }
            }

            for (VortexBlock vb : que) {
               this.checkListSize();
               this.blocks.add(vb);
               clear.add(vb);
            }
         }

         private void checkListSize() {
            while (this.blocks.size() >= amount_of_blocks) {
               VortexBlock vb = this.blocks.getFirst();
               vb.remove();
               this.blocks.remove(vb);
               clear.remove(vb);
            }
         }
      }).runTaskTimer(plugin, 5L, 5L).getTaskId();
      (new BukkitRunnable() {
         public void run() {
            for (VortexBlock vb : clear) {
               vb.remove();
            }

            plugin.getServer().getScheduler().cancelTask(id);
         }
      }).runTaskLater(plugin, time);
   }
}
