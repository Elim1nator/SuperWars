package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class ScarletWitch extends Hero {
   public ScarletWitch(SuperWars instance) {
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
            if (user.getHero().equals("ScarletWitch") && game.getStarted) {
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
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (event.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      if (!event.getAction().equals(Action.PHYSICAL)) {
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("ScarletWitch") && game.getStarted) {
               try {
                  ItemStack item = player.getInventory().getItemInMainHand();
                  String name = item.getItemMeta().getDisplayName();
                  if (item.getType().equals(Material.REDSTONE_BLOCK) && name.contains("§cReality Bender")) {
                     event.setCancelled(true);
                     if (!user.isCooling()) {
                        if (!event.getAction().equals(Action.RIGHT_CLICK_AIR) && !event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                           if (event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                              for (Entity e : player.getNearbyEntities(8.0, 8.0, 8.0)) {
                                 if (e instanceof Player) {
                                    ((Player)e).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 1, true));
                                    ((Player)e).addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 40, 1, true));
                                    ((Player)e).damage(6.0);
                                    this.launchFirework((Player)e, 0);
                                    this.randomTP((Player)e);
                                 }
                              }
                           }
                        } else {
                           this.launchFirework(player, 0);

                           for (Entity ex : player.getNearbyEntities(9.0, 9.0, 9.0)) {
                              if (ex instanceof LivingEntity) {
                                 ((LivingEntity)ex).addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 100, 5, true));
                                 ((LivingEntity)ex).setVelocity(player.getLocation().toVector().subtract(player.getLocation().toVector()));
                                 ((LivingEntity)ex).damage(4.0);
                              }
                           }
                        }

                        user.setCooling(true);
                        this.startCoolTimer(player, "Reality Bend", 15, 0);
                     }
                  } else if (item.getType().equals(Material.RED_DYE) && name.contains("§cHex")) {
                     event.setCancelled(true);
                     if (!user.isCooling("bolt")) {
                        if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                           this.shootHex(player, false);
                        } else if (event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                           this.shootHex(player, true);
                        }

                        this.quickCool(player, "bolt", 3);
                     }
                  } else if (item.getType().equals(Material.FEATHER) && name.contains("§7Flight")) {
                     String newState = "off";
                     if (name.contains("on")) {
                        player.getInventory().setItemInMainHand(this.getFly("hover"));
                        newState = "hover";
                        player.setAllowFlight(true);
                        player.setFlying(true);
                     } else if (name.contains("off")) {
                        player.getInventory().setItemInMainHand(this.getFly("on"));
                        newState = "on";
                        player.setAllowFlight(true);
                     } else if (name.contains("hover")) {
                        player.getInventory().setItemInMainHand(this.getFly("off"));
                        newState = "off";
                        player.setAllowFlight(false);
                     }

                     user.setString(newState);
                  }
               } catch (Exception var9) {
               }
            }
         }
      }
   }

   public void randomTP(Player p) {
      Location l = p.getLocation();
      ArrayList<Location> lList = new ArrayList<>();

      for (double x = l.getX() - 10.0; x < l.getX() + 10.0; x++) {
         for (double z = l.getZ() - 10.0; z < l.getZ() + 10.0; z++) {
            Location tmp = new Location(p.getWorld(), x, 1.0, z);
            if (!tmp.getWorld().getHighestBlockAt(tmp).getType().isAir()) {
               Location newLoc = new Location(p.getWorld(), x, tmp.getWorld().getHighestBlockYAt(tmp) + 1, z);
               lList.add(newLoc);
            }
         }
      }

      int index = new Random().nextInt(lList.size());
      Location tp = lList.get(index);
      p.teleport(tp);
   }

   public void launchFirework(Player p, int speed) {
      Firework fw = (Firework)p.getWorld().spawn(p.getEyeLocation(), Firework.class);
      FireworkMeta meta = fw.getFireworkMeta();
      meta.addEffect(FireworkEffect.builder().withColor(Color.RED).with(Type.BALL_LARGE).build());
      fw.setFireworkMeta(meta);
      fw.setVelocity(p.getLocation().getDirection().multiply(speed));
      this.detonate(fw);
   }

   public void detonate(final Firework fw) {
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               fw.detonate();
            } catch (Exception var2) {
            }
         }
      }, 2L);
   }

   public void shootHex(Player player, boolean orb) {
      final Item bolt = player.getWorld().dropItem(player.getEyeLocation(), player.getInventory().getItemInMainHand());
      bolt.setVelocity(player.getLocation().getDirection().normalize().multiply(1.8));
      ItemMeta m = bolt.getItemStack().getItemMeta();
      m.setDisplayName("§7Thrown Shield");
      bolt.getItemStack().setItemMeta(m);
      bolt.getItemStack().setAmount(1);
      this.hexEffect(bolt, new ArrayList<>(Arrays.asList(player.getUniqueId())), orb);
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               bolt.remove();
            } catch (Exception var2) {
            }
         }
      }, 40L);
   }

   public void hexEffect(final Item i, ArrayList<UUID> dList, final boolean orb) {
      if (!i.isDead()) {
         if (orb) {
            i.getLocation().getWorld().playEffect(i.getLocation(), Effect.STEP_SOUND, Material.REDSTONE_BLOCK);
         } else {
            plugin.displayParticles("REDSTONE_DUST", i.getLocation(), 0.0, 3);
         }

         ArrayList<UUID> tmp = (ArrayList<UUID>)dList.clone();

         for (Entity e : i.getNearbyEntities(1.0, 1.0, 1.0)) {
            if (e instanceof LivingEntity && !tmp.contains(e.getUniqueId())) {
               tmp.add(e.getUniqueId());
               if (orb) {
                  ((LivingEntity)e).damage(1.0);
                  ((LivingEntity)e).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 5), true);
                  ((LivingEntity)e).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 5), true);
               } else {
                  ((LivingEntity)e).damage(3.0);
               }
            }
         }

         if (i.getLocation().toVector().getY() == 0.0) {
            i.remove();
         }

         final ArrayList<UUID> dList2 = (ArrayList<UUID>)tmp.clone();
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
            @Override
            public void run() {
               try {
                  ScarletWitch.this.hexEffect(i, dList2, orb);
               } catch (Exception var2) {
               }
            }
         }, 1L);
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
               if (event.getCause() == DamageCause.FALL && user.getHero().equals("ScarletWitch")) {
                  event.setDamage(event.getDamage() / 2.0);
               }
            }
         } catch (Exception var5) {
         }
      }
   }

   public ItemStack getRealityBend() {
      ItemStack star = new ItemStack(Material.REDSTONE_BLOCK);
      ItemMeta meta = star.getItemMeta();
      meta.setDisplayName("§cReality Bender");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§4Right-click cast a tempest of reality-warping");
      loreList.add("§4Left-click to cast a tempest of chaos");
      meta.setLore(loreList);
      star.setItemMeta(meta);
      return star;
   }

   public ItemStack getHexBolt() {
      ItemStack bolt = new ItemStack(Material.RED_DYE);
      ItemMeta meta = bolt.getItemMeta();
      meta.setDisplayName("§cHex");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§4Right-click to fire hex bolt");
      loreList.add("§4Left-click to fire hex orb");
      meta.setLore(loreList);
      bolt.setItemMeta(meta);
      return bolt;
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
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
            Location l = player.getLocation();
            l.setY(l.getY() - 1.0);
            if (!l.getBlock().getType().isAir()) {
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
}
