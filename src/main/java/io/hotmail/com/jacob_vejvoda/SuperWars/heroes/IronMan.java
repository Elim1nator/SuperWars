package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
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

public class IronMan extends Hero {
   public IronMan(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onManMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("IronMan") && game.getStarted && user.isJumping()) {
            player.setVelocity(player.getLocation().getDirection().multiply(1));
            plugin.displayParticles("CLOUD", player.getLocation(), 0.0, 2);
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
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("IronMan") && game.getStarted) {
               try {
                  ItemStack it = player.getInventory().getItemInMainHand();
                  if (it.getType().equals(Material.FEATHER) && it.getItemMeta().getDisplayName().equals("§4Use to stop flying")) {
                     ItemStack flyTog = new ItemStack(Material.ANVIL, 1);
                     ItemMeta meta = flyTog.getItemMeta();
                     meta.setDisplayName("§4Use to start flying");
                     flyTog.setItemMeta(meta);
                     player.getInventory().setItemInMainHand(flyTog);
                     user.setJumping(false);
                     player.setAllowFlight(false);
                  } else if (it.getType().equals(Material.ANVIL) && it.getItemMeta().getDisplayName().equals("§4Use to start flying")) {
                     event.setCancelled(true);
                     ItemStack flyTog = new ItemStack(Material.FEATHER, 1);
                     ItemMeta meta = flyTog.getItemMeta();
                     meta.setDisplayName("§4Use to stop flying");
                     flyTog.setItemMeta(meta);
                     player.getInventory().setItemInMainHand(flyTog);
                     user.setJumping(true);
                     player.setAllowFlight(true);
                  } else if (it.getType().equals(Material.BLAZE_ROD) && it.getItemMeta().getDisplayName().equals("§4Unibeam") && !user.isCooling()) {
                     user.setCooling(true);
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
                              ((LivingEntity)attacked).damage((int)Math.round(20.0));
                           }
                        }
                     }

                     for (int i = 1; i <= 50; i++) {
                        Location loc = new Location(player.getWorld(), px + i * x, py + i * z, pz + i * y);
                        plugin.displayParticles("ENCHANT_CRITS", loc, 0.0, 10);
                        if (!loc.getBlock().getType().isAir()) {
                           i = 50;
                        }
                     }

                     Location boom = player.getTargetBlock(null, 200).getLocation();
                     boom.getWorld().createExplosion(boom, 3.0F);
                     this.startCoolTimer(player, "Unibeam", 20, 0);
                  } else if (it.getType().equals(Material.DIAMOND) && it.getItemMeta().getDisplayName().equals("§4Hand Pulsars")) {
                     if (!user.isCooling("pulser")) {
                        Location loc = player.getEyeLocation();
                        this.quickCool(player, "pulser", 3);
                        player.playSound(loc, Sound.ENTITY_BAT_TAKEOFF, 2.0F, 1.0F);
                        player.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 2.0F, 50.0F);
                        player.playSound(loc, Sound.ENTITY_ITEM_BREAK, 1.0F, 0.0F);
                        Snowball ball = (Snowball)player.getWorld().spawn(loc, Snowball.class);
                        ball.setShooter(player);
                        ball.setVelocity(player.getLocation().getDirection().multiply(8));
                     }
                  } else if (it.getType().equals(Material.ARROW) && it.getItemMeta().getDisplayName().equals("§4Missile")) {
                     int amount = player.getInventory().getItemInMainHand().getAmount() - 1;
                     if (amount <= 0) {
                        player.getInventory().setItemInMainHand(null);
                     } else {
                        player.getInventory().getItemInMainHand().setAmount(amount);
                     }

                     player.launchProjectile(Arrow.class);
                  }
               } catch (Exception var25) {
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onProjectileLaunch(ProjectileLaunchEvent event) {
      if (event.getEntity().getShooter() instanceof Player && event.getEntity() instanceof Arrow) {
         Player player = (Player)event.getEntity().getShooter();
         Arrow a = (Arrow)event.getEntity();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("IronMan") && game.getStarted) {
               double minAngle = Math.PI * 2;
               Entity minEntity = null;

               for (Entity entity : player.getNearbyEntities(64.0, 64.0, 64.0)) {
                  if (player.hasLineOfSight(entity) && entity instanceof LivingEntity && !entity.isDead()) {
                     Vector toTarget = entity.getLocation().toVector().clone().subtract(player.getLocation().toVector());
                     double angle = a.getVelocity().angle(toTarget);
                     if (angle < minAngle) {
                        minAngle = angle;
                        minEntity = entity;
                     }
                  }
               }

               if (minEntity != null) {
                  new ArrowHomingTask(a, (LivingEntity)minEntity, plugin);
               }

               user.setString("Explosive");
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
         if (eAttacker instanceof Snowball) {
            Snowball sb = (Snowball)eAttacker;
            if (sb.getShooter() instanceof Player) {
               Player shooter = (Player)sb.getShooter();
               String h = plugin.getHero(shooter);
               SuperWars.Game game = plugin.getGame(shooter);
               if (h.equals("IronMan") && game.getStarted) {
                  event.setDamage(4.0);
               }
            }
         }

         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("IronMan") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().isAir()) {
                  event.setDamage(2.0);
                  eVictim.setVelocity(attacker.getLocation().getDirection().multiply(0.25));
               }
            }
         }
      } catch (Exception var8) {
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

               if (user.getHero().equals("IronMan")) {
                  if (event.getCause() == DamageCause.FALL) {
                     event.setDamage(event.getDamage() / 4.0);
                  }

                  if (event.getCause() == DamageCause.BLOCK_EXPLOSION || event.getCause() == DamageCause.ENTITY_EXPLOSION) {
                     event.setDamage(event.getDamage() / 2.0);
                  }

                  if (event.getCause() == DamageCause.FIRE_TICK) {
                     event.setDamage(event.getDamage() / 5.0);
                  }

                  int r = new Random().nextInt(10) + 1;
                  if (r == 5) {
                     this.stopFlying(game, player);
                  }
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getUnibeam() {
      ItemStack unibeam = new ItemStack(Material.BLAZE_ROD);
      ItemMeta meta = unibeam.getItemMeta();
      meta.setDisplayName("§4Unibeam");
      unibeam.setItemMeta(meta);
      return unibeam;
   }

   public ItemStack getPulsars() {
      ItemStack pulsars = new ItemStack(Material.DIAMOND);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§4Hand Pulsars");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getMissiles() {
      ItemStack pulsars = new ItemStack(Material.ARROW, 2);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§4Missile");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getFlight() {
      ItemStack fly = new ItemStack(Material.ANVIL);
      ItemMeta meta = fly.getItemMeta();
      meta.setDisplayName("§4Use to start flying");
      fly.setItemMeta(meta);
      return fly;
   }

   public void addPotionEffects(Player player) {
      try {
         SuperWars.Game game = plugin.getGame(player);
         if (game.getStarted) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 3), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 1), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(2.0 * plugin.getArmour())), true);
            Location l = player.getLocation();
            l.setY(l.getY() - 1.0);
            if (!l.getBlock().getType().isAir()) {
               this.stopFlying(game, player);
            }
         }
      } catch (Exception var4) {
      }
   }

   public void stopFlying(SuperWars.Game game, Player player) {
      User user = game.getPlayerList.get(plugin.getIndex(player));
      user.setJumping(false);
      player.setAllowFlight(false);

      for (ItemStack it : player.getInventory()) {
         if (it.getType().equals(Material.FEATHER) && it.getItemMeta().getDisplayName().equals("§4Use to stop flying")) {
            ItemStack flyTog = new ItemStack(Material.ANVIL, 1);
            ItemMeta meta = flyTog.getItemMeta();
            meta.setDisplayName("§4Use to start flying");
            flyTog.setItemMeta(meta);
            player.getInventory().remove(it);
            player.getInventory().addItem(new ItemStack[]{flyTog});
         }
      }
   }
}
