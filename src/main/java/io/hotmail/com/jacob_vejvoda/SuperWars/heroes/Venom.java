package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Venom extends Hero {
   Map<String, ArrayList<Block>> vineMap = new HashMap<>();
   public static ArrayList<String> climbingPlayers = new ArrayList<>();

   public Venom(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onSpideyInteract(PlayerInteractEvent event) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (event.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      if (!event.getAction().equals(Action.PHYSICAL)) {
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null
            && player.getInventory().getItemInMainHand() != null
            && !event.getAction().equals(Action.LEFT_CLICK_BLOCK)
            && !event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            SuperWars.Game game = plugin.getGame(player);
            String hero = plugin.getHero(player);
            if (hero.equals("Venom") && game.getStarted) {
               try {
                  User user = game.getPlayerList.get(plugin.getIndex(player));
                  if (!user.isJumping()) {
                     boolean cool = false;
                     boolean sence = false;
                     if (player.getInventory().getItemInMainHand().getType().equals(Material.INK_SAC)
                        && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("§7Web Shot")) {
                        if (player.isSneaking()) {
                           if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                              cool = true;
                              user.setJumping(true);
                              user.setString("grapple");
                           }
                        } else if (event.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                           cool = true;
                           user.setJumping(true);
                           user.setString("make");
                        } else if (event.getAction().equals(Action.LEFT_CLICK_AIR)) {
                           cool = true;
                           user.setJumping(true);
                           user.setString("remove");
                        }
                     }

                     if (cool) {
                        player.playSound(player.getLocation(), Sound.BLOCK_WOOL_BREAK, 2.0F, 1.0F);
                        EnderPearl ball = (EnderPearl)player.getWorld().spawn(player.getEyeLocation(), EnderPearl.class);
                        ball.setShooter(player);
                        ball.setVelocity(player.getLocation().getDirection().multiply(3));
                        if (sence) {
                           double minAngle = Math.PI * 2;
                           Entity minEntity = null;

                           for (Entity entity : player.getNearbyEntities(64.0, 64.0, 64.0)) {
                              if (player.hasLineOfSight(entity) && entity instanceof LivingEntity && !entity.isDead()) {
                                 Vector toTarget = entity.getLocation().toVector().clone().subtract(player.getLocation().toVector());
                                 double angle = ball.getVelocity().angle(toTarget);
                                 if (angle < minAngle) {
                                    minAngle = angle;
                                    minEntity = entity;
                                 }
                              }
                           }

                           if (minEntity != null) {
                              new HomingTask((Snowball)ball, (LivingEntity)minEntity, plugin);
                           }
                        }
                     }
                  }
               } catch (Exception var17) {
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerMove(PlayerMoveEvent e) {
      try {
         Player p = e.getPlayer();
         SuperWars.Game g = plugin.getGame(p);
         if (g.getStarted) {
            Location l = p.getLocation();
            if (l.getBlock().getType().equals(Material.BLACK_CARPET)) {
               p.setVelocity(p.getVelocity().multiply(0.1).multiply(0.1));
               p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 5, 2), true);
            }
         }
      } catch (Exception var5) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onProjectileHitEvent(ProjectileHitEvent event) {
      try {
         if (event.getEntity() instanceof EnderPearl) {
            EnderPearl sb = (EnderPearl)event.getEntity();
            if (sb.getShooter() instanceof Player) {
               Player shooter = (Player)sb.getShooter();
               SuperWars.Game game = plugin.getGame(shooter);
               User user = game.getPlayerList.get(plugin.getIndex(shooter));
               if (user.getHero().equals("Venom") && game.getStarted) {
                  Location l = event.getEntity().getLocation();
                  Block b = l.getBlock();
                  Location under = l.clone();
                  under.setY(under.getY() - 1.0);
                  if (user.getString().equals("make")) {
                     if (!plugin.transBlocks.contains(under.getBlock().getType()) && b.getType().isAir()) {
                        b.setType(Material.BLACK_CARPET);
                        this.setAir(b, 30);
                     }

                     for (Entity e : sb.getNearbyEntities(1.0, 1.0, 1.0)) {
                        if (e instanceof LivingEntity) {
                           ((LivingEntity)e).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20, 1), true);
                        }
                     }
                  } else if (user.getString().equals("remove")) {
                     this.setNearToAir(b, Material.BLACK_CARPET);
                  } else if (user.getString().equals("grapple")) {
                     try {
                        this.hookPull(shooter, sb.getLocation());
                     } catch (Exception var11) {
                     }
                  }

                  user.setJumping(false);
                  event.getEntity().remove();
               }
            }
         }
      } catch (Exception var12) {
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerTP(PlayerTeleportEvent e) {
      try {
         Player player = e.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = null;

            for (User u : game.getPlayerList) {
               if (u.getPlayer().equals(player)) {
                  user = u;
               }
            }

            if (user.getHero().equals("Venom") && e.getCause().equals(TeleportCause.ENDER_PEARL)) {
               e.setCancelled(true);
            }
         }
      } catch (Exception var7) {
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerInteractEntity(PlayerInteractEntityEvent e) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (e.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      try {
         Player player = e.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = null;

            for (User u : game.getPlayerList) {
               if (u.getPlayer().equals(player)) {
                  user = u;
               }
            }

            if (!user.isCooling() && player.getInventory().getItemInMainHand().getType().equals(Material.FLINT) && user.getHero().equals("Venom")) {
               ((LivingEntity)e.getRightClicked()).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 60, 1), true);
               ((LivingEntity)e.getRightClicked()).damage(2.0);
               user.setCooling(true);
               this.startCoolTimer(player, "Poison Fang", 15, 0);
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

               if (event.getCause() == DamageCause.FALL && user.getHero().equals("Venom")) {
                  event.setDamage(event.getDamage() / 2.0);
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getWeb() {
      ItemStack web = new ItemStack(Material.INK_SAC);
      ItemMeta meta = web.getItemMeta();
      meta.setDisplayName("§7Web Shot");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to make web");
      loreList.add("§8Left click to remove web");
      loreList.add("§8Sneak-right click to grapple");
      meta.setLore(loreList);
      web.setItemMeta(meta);
      return web;
   }

   public ItemStack getClaws() {
      ItemStack claws = new ItemStack(Material.FLINT);
      claws.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
      ItemMeta meta = claws.getItemMeta();
      meta.setDisplayName("§7Claws");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right-click to bite with Poison Fangs");
      meta.setLore(loreList);
      claws.setItemMeta(meta);
      return claws;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(2.0 * plugin.getArmour())), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 4), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 220, 2), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20, 2), true);

         try {
            User userCooler = game.getPlayerList.get(plugin.getIndex(player));
            if (userCooler.isJumping()) {
               userCooler.setJumping(false);
            }
         } catch (Exception var4) {
         }
      }
   }
}
