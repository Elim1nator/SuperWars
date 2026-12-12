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
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class SpiderMan extends Hero {
   Map<String, ArrayList<Block>> vineMap = new HashMap<>();
   public static ArrayList<String> climbingPlayers = new ArrayList<>();

   public SpiderMan(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerMove(PlayerMoveEvent event) {
      try {
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            String hero = plugin.getHero(player);
            Block fix = player.getLocation().getBlock();
            if (plugin.climbHeros.contains(hero)
               && game.getStarted
               && !fix.getType().equals(Material.STONE_PRESSURE_PLATE)
               && !fix.getType().equals(Material.OAK_PRESSURE_PLATE)) {
               BlockFace bf = this.yawToFace(player.getLocation().getYaw());
               Block block = player.getLocation().getBlock().getRelative(bf);
               if (!block.getType().isAir()) {
                  for (int i = 0; i < 300; i++) {
                     Block temp = block.getLocation().add(0.0, i, 0.0).getBlock();
                     Block opp = player.getLocation().add(0.0, i, 0.0).getBlock();
                     Block aboveOpp = opp.getLocation().add(0.0, 1.0, 0.0).getBlock();
                     boolean wall = !temp.getType().isAir() && !plugin.transBlocks.contains(temp.getType());
                     if (!wall || !opp.getType().isAir()) {
                        break;
                     }

                     if (aboveOpp.getType().isAir()) {
                        BlockData vine = Material.VINE.createBlockData(d -> ((MultipleFacing)d).setFace(bf, true));
                        player.sendBlockChange(opp.getLocation(), vine);
                        this.addVines(player, opp);
                     }

                     player.setFallDistance(0.0F);
                  }
               } else {
                  for (int i = 0; i < this.getVines(player).size(); i++) {
                     Block vine = this.getVines(player).get(i);
                     player.sendBlockChange(vine.getLocation(), vine.getBlockData());
                  }

                  this.getVines(player).clear();
               }

               Location tophead = player.getEyeLocation();
               tophead.setY(tophead.getY() + 1.0);
               Location bottomFeet = player.getLocation();
               bottomFeet.setY(bottomFeet.getY() - 1.0);
               if (!tophead.getBlock().getType().isAir() && bottomFeet.getBlock().getType().isAir()) {
                  player.setAllowFlight(true);
                  player.setFlying(true);
               } else if (tophead.getBlock().getType().isAir() && player.isFlying()) {
                  player.setFlying(false);
                  player.setAllowFlight(false);
               }
            }
         }
      } catch (Exception var14) {
      }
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
            if (hero.equals("SpiderMan") && game.getStarted) {
               try {
                  User user = game.getPlayerList.get(plugin.getIndex(player));
                  if (!user.isCooling("web")) {
                     boolean cool = false;
                     boolean sence = false;
                     if (player.getInventory().getItemInMainHand().getType().equals(Material.COBWEB) && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("§7Web Shot")) {
                        if (player.isSneaking() && !user.isCooling()) {
                           if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                              user.setString("nest");
                              user.setJumping(true);
                              user.setCooling(true);
                              this.startCoolTimer(player, "Super Web", 25, 0);
                              cool = true;
                           }
                        } else if (event.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                           user.setString("make");
                           user.setJumping(true);
                           cool = true;
                        } else if (event.getAction().equals(Action.LEFT_CLICK_AIR)) {
                           user.setString("remove");
                           user.setJumping(true);
                           cool = true;
                        }
                     } else if (player.getInventory().getItemInMainHand().getType().equals(Material.STRING)
                        && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("§7String Shot")) {
                        if (event.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                           user.setJumping(true);
                           user.setString("grapple");
                           cool = true;
                        } else if (event.getAction().equals(Action.LEFT_CLICK_AIR)) {
                           user.setJumping(true);
                           user.setString("bullet");
                           cool = true;
                           sence = true;
                        }
                     }

                     if (cool) {
                        player.playSound(player.getLocation(), Sound.BLOCK_WOOL_BREAK, 2.0F, 1.0F);
                        Snowball ball = (Snowball)player.getWorld().spawn(player.getEyeLocation(), Snowball.class);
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
                              new HomingTask(ball, (LivingEntity)minEntity, plugin);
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
   public void onEntityAttack(EntityDamageByEntityEvent event) {
      try {
         if (event.getDamager() instanceof Snowball) {
            Snowball sb = (Snowball)event.getDamager();
            if (sb.getShooter() instanceof Player) {
               Player shooter = (Player)sb.getShooter();
               SuperWars.Game game = plugin.getGame(shooter);
               User user = game.getPlayerList.get(plugin.getIndex(shooter));
               if (user.getString().equals("bullet")) {
                  event.setDamage(2.0);
                  user.setJumping(false);
               }
            }
         }

         if (event.getDamager() instanceof Player) {
            Player attacker = (Player)event.getDamager();
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("SpiderMan") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().isAir()) {
                  event.setDamage(2.0);
               }
            }
         }
      } catch (Exception var6) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onProjectileHitEvent(ProjectileHitEvent event) {
      try {
         if (event.getEntity() instanceof Snowball) {
            Snowball sb = (Snowball)event.getEntity();
            if (sb.getShooter() instanceof Player) {
               Player shooter = (Player)sb.getShooter();
               SuperWars.Game game = plugin.getGame(shooter);
               User user = game.getPlayerList.get(plugin.getIndex(shooter));
               if (user.getHero().equals("SpiderMan") && game.getStarted) {
                  Location l = event.getEntity().getLocation();
                  Block b = l.getBlock();
                  if (user.getString().equals("make")) {
                     if (b.getType().isAir()) {
                        b.setType(Material.COBWEB);
                        this.setAir(b, 30);
                     }
                  } else if (user.getString().equals("remove")) {
                     this.setNearToAir(b, Material.COBWEB);
                  } else if (user.getString().equals("grapple")) {
                     try {
                        this.hookPull(shooter, sb.getLocation());
                     } catch (Exception var11) {
                     }
                  } else if (user.getString().equals("nest")) {
                     for (Block bl : getSphere(b, 4)) {
                        if (bl.getType().isAir()) {
                           bl.setType(Material.COBWEB);
                           this.setAir(bl, 30);
                        }
                     }
                  }

                  user.setJumping(false);
               }
            }
         }
      } catch (Exception var12) {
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

               if (event.getCause() == DamageCause.FALL && user.getHero().equals("SpiderMan")) {
                  event.setDamage(event.getDamage() / 5.0);
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onBlockPlace(BlockPlaceEvent event) {
      try {
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("SpiderMan") && game.getStarted) {
               ItemStack item = player.getInventory().getItemInMainHand();
               String name = item.getItemMeta().getDisplayName();
               if (item.getType().equals(Material.COBWEB) && name.contains("§7Web Shot")) {
                  event.setCancelled(true);
                  player.updateInventory();
               } else if (item.getType().equals(Material.STRING) && name.contains("§7String Shot")) {
                  event.setCancelled(true);
                  player.updateInventory();
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   public ItemStack getWeb() {
      ItemStack web = new ItemStack(Material.COBWEB);
      ItemMeta meta = web.getItemMeta();
      meta.setDisplayName("§7Web Shot");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to make web");
      loreList.add("§8Left click to remove web");
      loreList.add("§8Sneak-right click to make a super web");
      meta.setLore(loreList);
      web.setItemMeta(meta);
      return web;
   }

   public ItemStack getString() {
      ItemStack string = new ItemStack(Material.STRING);
      ItemMeta meta = string.getItemMeta();
      meta.setDisplayName("§7String Shot");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to shoot grapple web");
      loreList.add("§8Left click to fire bullet web");
      meta.setLore(loreList);
      string.setItemMeta(meta);
      return string;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(2.0 * plugin.getArmour())), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 4), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 220, 1), true);

         try {
            User userCooler = game.getPlayerList.get(plugin.getIndex(player));
            if (userCooler.isJumping()) {
               userCooler.setJumping(false);
            }
         } catch (Exception var4) {
         }
      }
   }

   public ArrayList<Block> getVines(Player player) {
      return this.vineMap.containsKey(player.getName()) ? this.vineMap.get(player.getName()) : new ArrayList<>();
   }

   public void setVines(Player player, ArrayList<Block> vines) {
      this.vineMap.put(player.getName(), vines);
   }

   public void addVines(Player player, Block vine) {
      new ArrayList();
      ArrayList<Block> updated = this.getVines(player);
      updated.add(vine);
      this.setVines(player, updated);
   }

   public BlockFace yawToFace(float yaw) {
      BlockFace[] axis = new BlockFace[]{BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST};
      return axis[Math.round(yaw / 90.0F) & 3];
   }
}
