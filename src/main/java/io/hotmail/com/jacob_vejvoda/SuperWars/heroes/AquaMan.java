package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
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
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class AquaMan extends Hero {
   public AquaMan(SuperWars instance) {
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
         if (user.getHero().equals("AquaMan") && game.getStarted) {
            Block b = player.getLocation().getBlock();
            if (user.isJumping() && (b.getType().equals(Material.WATER) || b.getType().equals(Material.STATIONARY_WATER))) {
               player.setVelocity(player.getLocation().getDirection().multiply(0.6));
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onManInteract(PlayerInteractEvent event) {
      if (!event.getAction().equals(Action.PHYSICAL)) {
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("AquaMan") && game.getStarted) {
               try {
                  ItemStack it = player.getItemInHand();
                  if (it.getType().equals(Material.COOKED_FISH) && it.getItemMeta().getDisplayName().equals("§bUse to start swimming")) {
                     event.setCancelled(true);
                     ItemStack flyTog = new ItemStack(Material.RAW_FISH, 1);
                     ItemMeta meta = flyTog.getItemMeta();
                     meta.setDisplayName("§bUse to stop swimming");
                     flyTog.setItemMeta(meta);
                     player.setItemInHand(null);
                     player.setItemInHand(flyTog);
                     user.setJumping(true);
                     player.updateInventory();
                  } else if (it.getType().equals(Material.RAW_FISH) && it.getItemMeta().getDisplayName().equals("§bUse to stop swimming")) {
                     event.setCancelled(true);
                     ItemStack flyTog = new ItemStack(Material.COOKED_FISH, 1);
                     ItemMeta meta = flyTog.getItemMeta();
                     meta.setDisplayName("§bUse to start swimming");
                     flyTog.setItemMeta(meta);
                     player.setItemInHand(flyTog);
                     user.setJumping(false);
                     player.updateInventory();
                  } else if (it.getType().equals(Material.INK_SACK) && it.getItemMeta().getDisplayName().contains("§bWater")) {
                     if (player.isSneaking() && event.getAction().equals(Action.LEFT_CLICK_AIR)
                        || player.isSneaking() && event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                        if (!user.isCooling("squid") && getTarget(player) != null) {
                           Entity attacked = getTarget(player);
                           if (!attacked.getLocation().getBlock().getType().equals(Material.STATIONARY_WATER)
                              && !attacked.getLocation().getBlock().getType().equals(Material.WATER)) {
                              player.sendMessage("§2SuperWars: §cYour target must be in water!");
                           } else {
                              boolean tookWater = false;

                              for (ItemStack w : player.getInventory()) {
                                 if (w != null && !tookWater && w.getType().equals(Material.WATER)) {
                                    tookWater = true;
                                    int a = w.getAmount() - 5;
                                    if (a <= 0) {
                                       player.getInventory().remove(w);
                                    } else {
                                       w.setAmount(a);
                                    }
                                 }
                              }

                              if (tookWater) {
                                 Entity squid = player.getWorld().spawnEntity(attacked.getLocation(), EntityType.SQUID);
                                 attacked.setPassenger(squid);
                                 ((LivingEntity)squid).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 1000, 1), true);
                                 ((LivingEntity)attacked).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 1), true);
                                 this.quickCool(player, "squid", 2);
                              }
                           }
                        }
                     } else if (!event.getAction().equals(Action.LEFT_CLICK_AIR) && !event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                        if (player.isSneaking() && event.getAction().equals(Action.RIGHT_CLICK_AIR)
                           || event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && player.isSneaking()) {
                           if (!user.isCooling()) {
                              event.setCancelled(true);
                              user.setCooling(true);
                              Block clickedlBlock = player.getTargetBlock(null, 200);
                              clickedlBlock.setType(Material.STATIONARY_WATER);
                              int min = 3;
                              int max = 12;
                              int randomNum = new Random().nextInt(max - min + 1) + min;

                              for (int i = 0; i <= randomNum; i++) {
                                 Location l = clickedlBlock.getLocation();
                                 l.setY(l.getY() + i);
                                 l.getBlock().setType(Material.WATER);
                              }

                              this.startCoolTimer(player, "Water Spout", 15, 0);
                           }
                        } else if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                           event.setCancelled(true);
                           int radius = 1;
                           double xTmp = player.getLocation().getX();
                           double yTmp = player.getLocation().getY();
                           double zTmp = player.getLocation().getZ();
                           int finalX = (int)Math.round(xTmp);
                           int finalY = (int)Math.round(yTmp);
                           int finalZ = (int)Math.round(zTmp);

                           for (int x = finalX - radius; x <= finalX + radius; x++) {
                              for (int y = finalY - radius; y <= finalY + radius; y++) {
                                 for (int z = finalZ - radius; z <= finalZ + radius; z++) {
                                    Location loc = new Location(player.getWorld(), x, y, z);
                                    Block block = loc.getBlock();
                                    if (block.getType().equals(Material.STATIONARY_WATER) || block.getType().equals(Material.WATER)) {
                                       int hasWater = 0;
                                       block.setType(Material.AIR);
                                       if (block.getData() == 0) {
                                          for (ItemStack i : player.getInventory()) {
                                             if (i != null && i.getType().equals(Material.WATER)) {
                                                hasWater += i.getAmount();
                                             }
                                          }
                                       }

                                       if (hasWater < 64) {
                                          player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.WATER, 1)});
                                       }
                                    }
                                 }
                              }
                           }

                           player.updateInventory();
                        }
                     } else if (!user.isCooling("spray")) {
                        boolean tookWater = false;

                        for (ItemStack wx : player.getInventory()) {
                           if (wx != null && !tookWater && wx.getType().equals(Material.WATER)) {
                              tookWater = true;
                              int a = wx.getAmount() - 1;
                              if (a <= 0) {
                                 player.getInventory().remove(wx);
                              } else {
                                 wx.setAmount(a);
                              }
                           }
                        }

                        if (tookWater) {
                           player.updateInventory();
                           this.quickCool(player, "spray", 2);
                           Location eyeLoc = player.getEyeLocation();
                           double px = eyeLoc.getX();
                           double py = eyeLoc.getY();
                           double pz = eyeLoc.getZ();
                           double yaw = Math.toRadians(eyeLoc.getYaw() + 90.0F);
                           double pitch = Math.toRadians(eyeLoc.getPitch() + 90.0F);
                           double x = Math.sin(pitch) * Math.cos(yaw);
                           double y = Math.sin(pitch) * Math.sin(yaw);
                           double zx = Math.cos(pitch);

                           for (int j = 1; j <= 10; j++) {
                              if (getTarget(player) != null) {
                                 Entity attacked = getTarget(player);
                                 if (attacked instanceof LivingEntity) {
                                    ((LivingEntity)attacked).damage((int)Math.round(12.0));
                                    plugin.displayParticles("WATER_SPLASH", attacked.getLocation(), 1.0, 15);
                                 }
                              }
                           }

                           for (int ix = 1; ix <= 15; ix++) {
                              Location loc = new Location(player.getWorld(), px + ix * x, py + ix * zx, pz + ix * y);
                              plugin.displayParticles("WATER_SPLASH", loc, 1.0, 5);
                              if (loc.getBlock().getType() != Material.AIR) {
                                 ix = 15;
                              }
                           }

                           Location water = player.getTargetBlock(null, 200).getLocation();
                           if (!water.getBlock().getType().equals(Material.AIR)) {
                              water.setY(water.getY() + 1.0);
                              water.getBlock().setType(Material.WATER);
                           }
                        }
                     }
                  }
               } catch (Exception var26) {
                  System.out.println("Error " + var26);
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
         if (eAttacker instanceof Snowball) {
            Snowball sb = (Snowball)eAttacker;
            if (sb.getShooter() instanceof Player) {
               Player shooter = (Player)sb.getShooter();
               String h = plugin.getHero(shooter);
               SuperWars.Game game = plugin.getGame(shooter);
               if (h.equals("AquaMan") && game.getStarted) {
                  event.setDamage(4.0);
               }
            }
         }

         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("IronMan") && game.getStarted) {
                  if (attacker.getItemInHand().getType().equals(Material.AIR)) {
                     event.setDamage(2.0);
                  } else if (attacker.getItemInHand().getType().equals(Material.IRON_SPADE)
                     && attacker.getItemInHand().getItemMeta().getDisplayName().equals("§4Trident")) {
                     event.setDamage(3.5);
                  }
               }
            }
         }
      } catch (Exception var7) {
         System.out.println(var7);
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

               if (user.getHero().equals("AquaMan")) {
                  if (event.getCause() == DamageCause.FALL) {
                     event.setDamage(event.getDamage() / 2.0);
                  }

                  if (event.getCause() == DamageCause.BLOCK_EXPLOSION || event.getCause() == DamageCause.ENTITY_EXPLOSION) {
                     event.setDamage(event.getDamage() / 2.0);
                  }

                  if (event.getCause() == DamageCause.DROWNING) {
                     event.setDamage(0.0);
                     player.setRemainingAir(20);
                  }
               }
            }
         } catch (Exception var7) {
            System.out.println(var7);
         }
      }
   }

   public static ItemStack getTrident() {
      ItemStack unibeam = new ItemStack(Material.IRON_SPADE);
      ItemMeta meta = unibeam.getItemMeta();
      meta.setDisplayName("§4Trident");
      unibeam.setItemMeta(meta);
      return unibeam;
   }

   public static ItemStack getWater() {
      ItemStack water = new ItemStack(Material.INK_SACK, 1, (short)4);
      ItemMeta meta = water.getItemMeta();
      meta.setDisplayName("§bWater Control");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§3Left click to spray water");
      loreList.add("§3Right click to absorb water");
      loreList.add("§3Sneak-left click to make squids attack");
      loreList.add("§3Sneak-right click to form a column of water");
      meta.setLore(loreList);
      water.setItemMeta(meta);
      return water;
   }

   public static ItemStack getFish() {
      ItemStack fish = new ItemStack(Material.COOKED_FISH);
      ItemMeta meta = fish.getItemMeta();
      meta.setDisplayName("§bUse to start swimming");
      fish.setItemMeta(meta);
      return fish;
   }

   public static void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 4), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 220, (int)(2.0 * plugin.getArmour())), true);
         if (player.getFoodLevel() < 20) {
            player.setFoodLevel(player.getFoodLevel() + 1);
         }

         if (player.getHealth() < 6.0) {
            player.setHealth(player.getHealth() + 1.0);
         }
      }
   }
}
