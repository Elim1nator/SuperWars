package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Hawkeye extends Hero {
   public Hawkeye(SuperWars instance) {
      super(instance);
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
            if (user.getHero().equals("Hawkeye") && game.getStarted) {
               try {
                  ItemStack i = player.getInventory().getItemInMainHand();
                  if (i.getType().equals(Material.ARROW)) {
                     if (i.getItemMeta().getDisplayName().contains("§7Fire")) {
                        player.getInventory().setItemInMainHand(this.getArrow2());
                     } else if (i.getItemMeta().getDisplayName().contains("§7Explosive")) {
                        player.getInventory().setItemInMainHand(this.getArrow3());
                     } else if (i.getItemMeta().getDisplayName().contains("§7Toxic")) {
                        player.getInventory().setItemInMainHand(this.getArrow5());
                     } else if (i.getItemMeta().getDisplayName().contains("§7Paralisis")) {
                        player.getInventory().setItemInMainHand(this.getArrow6());
                     } else if (i.getItemMeta().getDisplayName().contains("§7Grapple")) {
                        player.getInventory().setItemInMainHand(this.getArrow4());
                     } else if (i.getItemMeta().getDisplayName().contains("§7Normal")) {
                        player.getInventory().setItemInMainHand(this.getArrow7());
                     } else if (i.getItemMeta().getDisplayName().contains("§7Lava")) {
                        player.getInventory().setItemInMainHand(this.getArrow1());
                     }
                  } else if (i.getType().equals(Material.BOW)) {
                     event.setCancelled(true);
                     if (this.hasArrow(player)) {
                        player.launchProjectile(Arrow.class);

                        for (ItemStack it : player.getInventory()) {
                           if (it != null && it.getType().equals(Material.ARROW)) {
                              player.getInventory().remove(it);
                           }
                        }
                     }
                  }
               } catch (Exception var8) {
               }
            }
         }
      }
   }

   public void addArrow(Player p) {
      try {
         SuperWars.Game game = plugin.getGame(p);
         User user = game.getPlayerList.get(plugin.getIndex(p));
         if (user.getHero().equals("Hawkeye") && game.getStarted) {
            if (user.getString().equals("Fire")) {
               p.getInventory().addItem(new ItemStack[]{this.getArrow1()});
            } else if (user.getString().equals("Explosive")) {
               p.getInventory().addItem(new ItemStack[]{this.getArrow2()});
            } else if (user.getString().equals("Toxic")) {
               p.getInventory().addItem(new ItemStack[]{this.getArrow4()});
            } else if (user.getString().equals("Paralisis")) {
               p.getInventory().addItem(new ItemStack[]{this.getArrow5()});
            } else if (user.getString().equals("Grapple")) {
               p.getInventory().addItem(new ItemStack[]{this.getArrow3()});
            } else if (user.getString().equals("Normal")) {
               p.getInventory().addItem(new ItemStack[]{this.getArrow6()});
            } else if (user.getString().equals("Lava")) {
               p.getInventory().addItem(new ItemStack[]{this.getArrow7()});
            }
         }
      } catch (Exception var4) {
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
            if (user.getHero().equals("Hawkeye") && game.getStarted) {
               try {
                  for (ItemStack i : player.getInventory()) {
                     if (i.getType().equals(Material.ARROW)) {
                        String type = "Normal";
                        if (i.getItemMeta().getDisplayName().contains("§7Fire")) {
                           type = "Fire";
                        } else if (i.getItemMeta().getDisplayName().contains("§7Explosive")) {
                           type = "Explosive";
                        } else if (i.getItemMeta().getDisplayName().contains("§7Toxic")) {
                           type = "Toxic";
                        } else if (i.getItemMeta().getDisplayName().contains("§7Paralisis")) {
                           type = "Paralisis";
                        } else if (i.getItemMeta().getDisplayName().contains("§7Grapple")) {
                           type = "Grapple";
                        } else if (i.getItemMeta().getDisplayName().contains("§7Lava")) {
                           type = "Lava";
                        } else if (i.getItemMeta().getDisplayName().contains("§7Normal")) {
                           type = "Normal";
                        }

                        user.setString(type);
                        if (player.isSneaking() && !user.isCooling()) {
                           ArrayList<Arrow> arrowList = new ArrayList<>();
                           Location loc1 = player.getTargetBlock(null, 200).getLocation();
                           Location loc2 = player.getEyeLocation();
                           int arrowSpeed = 1;
                           loc2.setY(loc2.getBlockY() + 2);
                           loc2.setX(loc2.getBlockX() + 0.5);
                           loc2.setZ(loc2.getBlockZ() + 0.5);
                           Arrow a2 = a.getWorld()
                              .spawnArrow(loc2, new Vector(loc1.getX() - loc2.getX(), loc1.getY() - loc2.getY(), loc1.getZ() - loc2.getZ()), arrowSpeed, 12.0F);
                           a2.setShooter(player);
                           loc2.setY(loc2.getBlockY() + 2);
                           loc2.setX(loc2.getBlockX() - 1);
                           loc2.setZ(loc2.getBlockZ() - 1);
                           Arrow a3 = a.getWorld()
                              .spawnArrow(loc2, new Vector(loc1.getX() - loc2.getX(), loc1.getY() - loc2.getY(), loc1.getZ() - loc2.getZ()), arrowSpeed, 12.0F);
                           a3.setShooter(player);
                           arrowList.add(a);
                           arrowList.add(a2);
                           arrowList.add(a3);

                           for (Arrow ar : arrowList) {
                              double minAngle = Math.PI * 2;
                              Entity minEntity = null;

                              for (Entity entity : player.getNearbyEntities(64.0, 64.0, 64.0)) {
                                 if (player.hasLineOfSight(entity) && entity instanceof LivingEntity && !entity.isDead()) {
                                    Vector toTarget = entity.getLocation().toVector().clone().subtract(player.getLocation().toVector());
                                    double angle = ar.getVelocity().angle(toTarget);
                                    if (angle < minAngle) {
                                       minAngle = angle;
                                       minEntity = entity;
                                    }
                                 }
                              }

                              if (minEntity != null) {
                                 new ArrowHomingTask(ar, (LivingEntity)minEntity, plugin);
                              }
                           }

                           user.setCooling(true);
                           this.startCoolTimer(player, "Triple Homing Shot", 25, 0);
                        } else if (user.isJumping()) {
                           event.setCancelled(true);
                        } else {
                           user.setJumping(true);
                           if (!type.equals("Grapple")) {
                              double minAngle = Math.PI * 2;
                              Entity minEntity = null;

                              for (Entity entityx : player.getNearbyEntities(64.0, 64.0, 64.0)) {
                                 if (player.hasLineOfSight(entityx) && entityx instanceof LivingEntity && !entityx.isDead()) {
                                    Vector toTarget = entityx.getLocation().toVector().clone().subtract(player.getLocation().toVector());
                                    double angle = a.getVelocity().angle(toTarget);
                                    if (angle < minAngle) {
                                       minAngle = angle;
                                       minEntity = entityx;
                                    }
                                 }
                              }

                              if (minEntity != null) {
                                 new ArrowHomingTask(a, (LivingEntity)minEntity, plugin);
                              }
                           }
                        }

                        return;
                     }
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
   public void onEntityAttack(EntityDamageByEntityEvent event) {
      try {
         Entity eAttacker = event.getDamager();
         Entity eVictim = event.getEntity();
         if (eAttacker instanceof Arrow) {
            Arrow a = (Arrow)eAttacker;
            if (a.getShooter() instanceof Player) {
               Player shooter = (Player)a.getShooter();
               SuperWars.Game game = plugin.getGame(shooter);
               User user = game.getPlayerList.get(plugin.getIndex(shooter));
               if (plugin.locIsInGame(eVictim.getLocation(), game)
                  && plugin.locIsInGame(a.getLocation(), game)
                  && game.getStarted
                  && (user.getHero().equals("Hawkeye") || user.getHero().equals("IronMan"))) {
                  boolean difArrow = false;
                  if (user.getString().equals("Fire")) {
                     eVictim.setFireTicks(100);
                     difArrow = true;
                  } else if (user.getString().equals("Explosive")) {
                     a.getWorld().createExplosion(a.getLocation(), 3.0F);
                     difArrow = true;
                  } else if (user.getString().equals("Toxic")) {
                     ((LivingEntity)eVictim).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 1), true);
                     difArrow = true;
                  } else if (user.getString().equals("Paralisis")) {
                     ((LivingEntity)eVictim).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 5), true);
                     difArrow = true;
                  } else if (user.getString().equals("Grapple")) {
                     this.hookPull(eVictim, shooter.getLocation());
                     difArrow = true;
                  } else if (user.getString().equals("Lava")) {
                     a.getLocation().getBlock().setType(Material.LAVA);
                  } else if (user.getString().equals("Normal")) {
                     event.setDamage(3.5);
                  }

                  if (difArrow) {
                     event.setDamage(2.0);
                     SuperWars.Game game2 = plugin.getGame(shooter);
                     User userCooler = game2.getPlayerList.get(plugin.getIndex(shooter));
                     userCooler.setJumping(true);
                  }

                  a.remove();
               }
            }
         }

         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("Hawkeye") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().isAir()) {
                  event.setDamage(2.0);
               }
            }
         }
      } catch (Exception var11) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onProjectileHitEvent(ProjectileHitEvent event) {
      try {
         if (event.getEntity() instanceof Arrow) {
            Arrow a = (Arrow)event.getEntity();
            if (a.getShooter() instanceof Player) {
               Player shooter = (Player)a.getShooter();
               SuperWars.Game game = plugin.getGame(shooter);
               User user = game.getPlayerList.get(plugin.getIndex(shooter));
               if (plugin.locIsInGame(a.getLocation(), game) && game.getStarted && (user.getHero().equals("Hawkeye") || user.getHero().equals("IronMan"))) {
                  if (user.getString().equals("Explosive")) {
                     a.getWorld().createExplosion(a.getLocation(), 4.0F);
                  } else if (user.getString().equals("Grapple")) {
                     this.hookPull(shooter, a.getLocation());
                  } else if (user.getString().equals("Lava")) {
                     a.getLocation().getBlock().setType(Material.LAVA);
                  }

                  if (user.getHero().equals("Hawkeye")) {
                     SuperWars.Game game2 = plugin.getGame(shooter);
                     User userCooler = game2.getPlayerList.get(plugin.getIndex(shooter));
                     userCooler.setJumping(true);
                  }

                  a.remove();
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

               if (user.getHero().equals("Hawkeye") && event.getCause() == DamageCause.FALL) {
                  event.setDamage(event.getDamage() / 2.0);
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getBow() {
      ItemStack bow = new ItemStack(Material.BOW);
      ItemMeta meta = bow.getItemMeta();
      meta.setDisplayName("§7Bow");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§Sneak shoot for triple homing shot");
      meta.setLore(loreList);
      bow.setItemMeta(meta);
      return bow;
   }

   public ItemStack getArrow1() {
      ItemStack pulsars = new ItemStack(Material.ARROW);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§7Fire Arrow");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getArrow2() {
      ItemStack pulsars = new ItemStack(Material.ARROW);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§7Explosive Arrow");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getArrow3() {
      ItemStack pulsars = new ItemStack(Material.ARROW);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§7Grapple Arrow");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getArrow4() {
      ItemStack pulsars = new ItemStack(Material.ARROW);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§7Toxic Arrow");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getArrow5() {
      ItemStack pulsars = new ItemStack(Material.ARROW);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§7Paralisis Arrow");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getArrow6() {
      ItemStack pulsars = new ItemStack(Material.ARROW);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§7Normal Arrow");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Has no cool-down");
      meta.setLore(loreList);
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getArrow7() {
      ItemStack pulsars = new ItemStack(Material.ARROW);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§7Lava Arrow");
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public void addPotionEffects(final Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 4), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 2), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(3.0 * plugin.getArmour())), true);
         this.arrowTask(player);
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
            @Override
            public void run() {
               Hawkeye.this.arrowTask(player);
            }
         }, 100L);
      }
   }

   public void arrowTask(Player player) {
      try {
         if (!this.hasArrow(player)) {
            this.addArrow(player);
            player.updateInventory();
            SuperWars.Game game2 = plugin.getGame(player);
            User userCooler = game2.getPlayerList.get(plugin.getIndex(player));
            userCooler.setJumping(false);
         }
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   public boolean hasArrow(Player p) {
      try {
         for (ItemStack i : p.getInventory()) {
            if (i != null && i.getType().equals(Material.ARROW)) {
               return true;
            }
         }
      } catch (Exception var4) {
      }

      return false;
   }
}
