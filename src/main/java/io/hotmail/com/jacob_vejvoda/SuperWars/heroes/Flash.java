package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Flash extends Hero {
   HashMap<Entity, Location> locMap = new HashMap<>();

   public Flash(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onManMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (!user.getHero().equals("Flash") && game.getStarted) {
            for (PotionEffect effect : player.getActivePotionEffects()) {
               if (effect.getType().equals(PotionEffectType.MINING_FATIGUE)) {
                  event.setCancelled(true);
                  return;
               }
            }
         } else if (user.getHero().equals("Flash") && game.getStarted && user.isJumping()) {
            Location l = player.getLocation();
            l.setY(l.getY() - 1.0);
            if (!l.getBlock().getType().isAir()) {
               Vector v = player.getLocation().getDirection().multiply(2);
               player.setVelocity(v);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onManInteract(PlayerInteractEvent event) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (event.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      if (!event.getAction().equals(Action.PHYSICAL)) {
         final Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("Flash") && game.getStarted) {
               try {
                  ItemStack it = player.getInventory().getItemInMainHand();
                  if (it.getType().equals(Material.FEATHER) && it.getItemMeta().getDisplayName().equals("§4Super Speed - on")) {
                     ItemStack flyTog = new ItemStack(Material.ANVIL, 1);
                     ItemMeta meta = flyTog.getItemMeta();
                     meta.setDisplayName("§4Super Speed - off");
                     flyTog.setItemMeta(meta);
                     player.getInventory().setItemInMainHand(flyTog);
                     user.setJumping(true);
                     player.setAllowFlight(false);
                  } else if (it.getType().equals(Material.ANVIL) && it.getItemMeta().getDisplayName().equals("§4Super Speed - off")) {
                     event.setCancelled(true);
                     ItemStack flyTog = new ItemStack(Material.FEATHER, 1);
                     ItemMeta meta = flyTog.getItemMeta();
                     meta.setDisplayName("§4Super Speed - on");
                     flyTog.setItemMeta(meta);
                     player.getInventory().setItemInMainHand(flyTog);
                     user.setJumping(false);
                     player.setAllowFlight(true);
                  } else if (it.getType().equals(Material.GLOWSTONE_DUST) && it.getItemMeta().getDisplayName().equals("§eActions")) {
                     event.setCancelled(true);
                     if (!user.isCooling("punch") && (event.getAction().equals(Action.LEFT_CLICK_BLOCK) || event.getAction().equals(Action.LEFT_CLICK_AIR))) {
                        Vector v = player.getLocation().getDirection().multiply(2);
                        if (v.getY() > 1.0) {
                           v.setY(1);
                        }

                        player.setVelocity(v);

                        for (int i = 0; i < 10; i++) {
                           Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                              @Override
                              public void run() {
                                 try {
                                    Flash.plugin.displayParticles("CRITICALS", player.getLocation(), 1.0, 5);
                                 } catch (Exception var2) {
                                 }
                              }
                           }, 1 * i);
                        }

                        if (getTarget(player) != null) {
                           Entity attacked = getTarget(player);
                           if (attacked instanceof LivingEntity) {
                              ((LivingEntity)attacked).damage((int)Math.round(8.0));
                           }
                        }

                        this.quickCool(player, "punch", 6);
                     }

                     if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) || event.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                        Block feet = event.getClickedBlock().getRelative(event.getBlockFace().getOppositeFace());
                        Location hl = feet.getLocation();
                        hl.setY(hl.getY() + 1.0);
                        Block head = hl.getBlock();
                        if (plugin.transBlocks.contains(head.getType()) && plugin.transBlocks.contains(feet.getType())) {
                           player.teleport(feet.getLocation());
                        }
                     }
                  } else if (!user.isCooling() && it.getType().equals(Material.CLOCK) && it.getItemMeta().getDisplayName().equals("§4Stop Time")) {
                     for (User u : game.getPlayerList) {
                        if (!u.getHero().equals("Flash")) {
                           u.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 160, 9), true);
                        }
                     }

                     for (Entity e : player.getNearbyEntities(100.0, 100.0, 100.0)) {
                        if (!(e instanceof Player)) {
                           this.locMap.put(e, e.getLocation());
                        }
                     }

                     this.mobFreeze(0, 160);
                     user.setCooling(true);
                     this.startCoolTimer(player, "Stop Time", 60, 0);
                  }
               } catch (Exception var9) {
               }
            } else if (!user.getHero().equals("Flash") && game.getStarted) {
               for (PotionEffect effect : player.getActivePotionEffects()) {
                  if (effect.getType().equals(PotionEffectType.MINING_FATIGUE)) {
                     event.setCancelled(true);
                     return;
                  }
               }
            }
         }
      }
   }

   public void mobFreeze(int time, final int orgTime) {
      for (Entry<Entity, Location> hm : this.locMap.entrySet()) {
         try {
            hm.getKey().teleport(hm.getValue());
         } catch (Exception var6) {
         }
      }

      final int nt = time + 1;
      if (time < orgTime) {
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
            @Override
            public void run() {
               try {
                  Flash.this.mobFreeze(nt, orgTime);
               } catch (Exception var2) {
               }
            }
         }, 1L);
      } else {
         this.locMap.clear();
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onProjLaunch(ProjectileLaunchEvent e) {
      if (e.getEntity() instanceof Fireball || e.getEntity() instanceof Arrow) {
         Projectile f = e.getEntity();

         try {
            if (this.locMap.containsKey(f.getShooter())) {
               f.remove();
            }
         } catch (Exception var4) {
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
               if (aHero.equals("Flash") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().equals(Material.GLOWSTONE_DUST)) {
                  event.setDamage(2.0);
                  eVictim.setVelocity(attacker.getLocation().getDirection().multiply(0.3));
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
               User user = null;

               for (User u : game.getPlayerList) {
                  if (u.getPlayer().equals(player)) {
                     user = u;
                  }
               }

               if (user.getHero().equals("Flash")) {
                  if (event.getCause() == DamageCause.FALL) {
                     event.setDamage(event.getDamage() / 2.0);
                  }

                  if (event.getCause() == DamageCause.FIRE_TICK) {
                     event.setDamage(event.getDamage() / 4.0);
                  }
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getSpeed() {
      ItemStack speed = new ItemStack(Material.ANVIL);
      ItemMeta meta = speed.getItemMeta();
      meta.setDisplayName("§4Super Speed - off");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Click to toggle");
      meta.setLore(loreList);
      speed.setItemMeta(meta);
      return speed;
   }

   public ItemStack getFist() {
      ItemStack fist = new ItemStack(Material.GLOWSTONE_DUST);
      ItemMeta meta = fist.getItemMeta();
      meta.setDisplayName("§eActions");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§6Right-click to phase through a wall");
      loreList.add("§6Left-click to throw a super punch");
      meta.setLore(loreList);
      fist.setItemMeta(meta);
      return fist;
   }

   public ItemStack getTime() {
      ItemStack time = new ItemStack(Material.CLOCK);
      ItemMeta meta = time.getItemMeta();
      meta.setDisplayName("§4Stop Time");
      time.setItemMeta(meta);
      return time;
   }

   public void addPotionEffects(Player player) {
      try {
         SuperWars.Game game = plugin.getGame(player);
         if (game.getStarted) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 3), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 1), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
         }
      } catch (Exception var3) {
      }
   }
}
