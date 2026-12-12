package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SuperMan extends Hero {
   public SuperMan(SuperWars instance) {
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
         if (user.getHero().equals("SuperMan") && game.getStarted && user.isJumping()) {
            player.setVelocity(player.getLocation().getDirection().multiply(1));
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
            if (user.getHero().equals("SuperMan") && game.getStarted) {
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
                  } else if (it.getType().equals(Material.ENDER_EYE) && it.getItemMeta().getDisplayName().equals("§4Vision Control")) {
                     event.setCancelled(true);
                     if (!user.isCooling("beam") && (event.getAction().equals(Action.LEFT_CLICK_BLOCK) || event.getAction().equals(Action.LEFT_CLICK_AIR))) {
                        this.quickCool(player, "beam", 6);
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
                                 ((LivingEntity)attacked).damage((int)Math.round(8.0));
                              }
                           }

                           for (int i = 1; i <= 50; i++) {
                              Location loc = new Location(player.getWorld(), px + i * x, py + i * z, pz + i * y);
                              plugin.displayParticles("REDSTONE_DUST", loc, 0.0, 1);
                           }
                        }

                        Location boom = player.getTargetBlock(null, 200).getLocation();
                        boom.getWorld().createExplosion(boom, 1.0F);
                     } else if (!user.isCooling("xray")
                        && (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) || event.getAction().equals(Action.RIGHT_CLICK_AIR))) {
                        List<Block> blocks = SpiderMan.getSphere(player.getTargetBlock(null, 100), 1);
                        blocks.addAll(SpiderMan.getSphere(player.getTargetBlock(null, 100), 2));
                        blocks.addAll(SpiderMan.getSphere(player.getTargetBlock(null, 100), 3));
                        blocks.addAll(SpiderMan.getSphere(player.getTargetBlock(null, 100), 4));

                        for (final Block bl : blocks) {
                           if (!bl.getType().isAir()) {
                              player.sendBlockChange(bl.getLocation(), Material.GLASS.createBlockData());
                              Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                                 @Override
                                 public void run() {
                                    try {
                                       player.sendBlockChange(bl.getLocation(), bl.getBlockData());
                                    } catch (Exception var2) {
                                    }
                                 }
                              }, 100L);
                           }
                        }

                        this.quickCool(player, "xray", 12);
                     }
                  } else if (it.getType().equals(Material.LIGHT_GRAY_DYE) && it.getItemMeta().getDisplayName().equals("§4Super Breath")) {
                     if (!user.isCooling()) {
                        Location loc = player.getEyeLocation();
                        user.setCooling(true);
                        player.playSound(loc, Sound.ENTITY_BAT_TAKEOFF, 2.0F, 1.0F);
                        player.playSound(loc, Sound.ENTITY_BLAZE_AMBIENT, 2.0F, 50.0F);
                        player.playSound(loc, Sound.BLOCK_LAVA_EXTINGUISH, 1.0F, 0.0F);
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
                                 ((LivingEntity)attacked).damage((int)Math.round(8.0));
                                 ((LivingEntity)attacked).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1), true);
                                 ((LivingEntity)attacked).setVelocity(player.getLocation().getDirection().multiply(5));
                              }
                           }
                        }

                        for (int i = 1; i <= 50; i++) {
                           Location loc2 = new Location(player.getWorld(), px + i * x, py + i * z, pz + i * y);
                           if (!loc2.getBlock().getType().isAir()) {
                              i = 50;
                           }

                           plugin.displayParticles("CLOUD", loc2, 0.0, 2);
                        }

                        this.startCoolTimer(player, "Super Breath", 20, 0);
                     }
                  } else if (it.getType().equals(Material.SUGAR) && it.getItemMeta().getDisplayName().equals("§4Super Speed")) {
                     player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 10), true);
                     player.getInventory().setItemInMainHand(null);
                     Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                        @Override
                        public void run() {
                           try {
                              if (SuperMan.plugin.isHero(player, "SuperMan")) {
                                 player.getInventory().addItem(new ItemStack[]{SuperMan.this.getSpeed()});
                              }
                           } catch (Exception var2) {
                           }
                        }
                     }, 200L);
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
               if (aHero.equals("SuperMan") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().isAir()) {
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

               if (user.getHero().equals("SuperMan")) {
                  if (event.getCause() == DamageCause.FALL) {
                     event.setDamage(event.getDamage() / 2.0);
                  }

                  if (event.getCause() == DamageCause.BLOCK_EXPLOSION || event.getCause() == DamageCause.ENTITY_EXPLOSION) {
                     event.setDamage(event.getDamage() / 2.0);
                  }

                  if (event.getCause() == DamageCause.FIRE_TICK) {
                     event.setDamage(event.getDamage() / 2.0);
                  }
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getVision() {
      ItemStack unibeam = new ItemStack(Material.ENDER_EYE);
      ItemMeta meta = unibeam.getItemMeta();
      meta.setDisplayName("§4Vision Control");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to use x-ray vision");
      loreList.add("§8Left click to use laser vision");
      meta.setLore(loreList);
      unibeam.setItemMeta(meta);
      return unibeam;
   }

   public ItemStack getBreath() {
      ItemStack pulsars = new ItemStack(Material.LIGHT_GRAY_DYE);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§4Super Breath");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getSpeed() {
      ItemStack pulsars = new ItemStack(Material.SUGAR);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§4Super Speed");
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
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(3.0 * plugin.getArmour())), true);
            Location l = player.getLocation();
            l.setY(l.getY() - 1.0);
            if (!l.getBlock().getType().isAir()) {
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
      } catch (Exception var9) {
      }
   }
}
