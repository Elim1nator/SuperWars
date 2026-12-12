package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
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
import org.bukkit.inventory.meta.ShieldMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class CaptainAmerica extends Hero {
   public CaptainAmerica(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onCaptianMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         String hero = plugin.getHero(player);
         if (hero.equals("CaptainAmerica") && game.getStarted) {
            try {
               Location locF = player.getEyeLocation().toVector().add(player.getLocation().getDirection().multiply(1)).toLocation(player.getWorld());
               Location locB = player.getLocation().toVector().add(player.getLocation().getDirection().multiply(1)).toLocation(player.getWorld());
               if (player.isSprinting()
                  && !plugin.transBlocks.contains(locF.getBlock().getType())
                  && !plugin.transBlocks.contains(locB.getBlock().getType())) {
                  User userSprinter = game.getPlayerList.get(plugin.getIndex(player));
                  if (!userSprinter.isCooling("pound")) {
                     player.setVelocity(player.getLocation().getDirection().multiply(2));
                     player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 20, 10), true);
                     locF.getWorld().createExplosion(locF, 2.0F);
                     locB.getWorld().createExplosion(locB, 2.0F);
                     this.quickCool(player, "pound", 5);
                  }
               }
            } catch (Exception var8) {
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onCaptianInteract(PlayerInteractEvent event) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (event.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      if (!event.getAction().equals(Action.PHYSICAL)) {
         final Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            final SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("CaptainAmerica") && game.getStarted) {
               try {
                  ItemStack item = player.getInventory().getItemInMainHand();
                  String name = item.getItemMeta().getDisplayName();
                  if (item.getType().equals(Material.IRON_HOE) && name.contains("§9Gun")) {
                     name = name.replace("§9", "");
                     int ammo = Integer.parseInt(name.replaceAll("[\\D]", ""));
                     if (!user.isCooling("gun") && ammo >= 1) {
                        this.quickCool(player, "gun", 1);
                        Location loc = player.getLocation();
                        Location fLoc = player.getEyeLocation();
                        String direction = getDirection(player);
                        int numDir = 0;
                        if (direction.equals("Southeast")) {
                           numDir = 2;
                        } else if (direction.equals("South")) {
                           numDir = 5;
                        } else if (direction.equals("Southwest")) {
                           numDir = 8;
                        } else if (direction.equals("East")) {
                           numDir = 1;
                        } else if (direction.equals("West")) {
                           numDir = 7;
                        } else if (direction.equals("Northeast")) {
                           numDir = 0;
                        } else if (direction.equals("North")) {
                           numDir = 3;
                        } else if (direction.equals("Northwest")) {
                           numDir = 6;
                        }

                        loc.getWorld().playEffect(fLoc, Effect.SMOKE, numDir);
                        player.playSound(loc, Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, 2.0F, 1.0F);
                        player.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 2.0F, 50.0F);
                        player.playSound(loc, Sound.ENTITY_ITEM_BREAK, 1.0F, 0.0F);
                        Snowball ball = (Snowball)player.getWorld().spawn(player.getEyeLocation(), Snowball.class);
                        ball.setShooter(player);
                        ball.setVelocity(player.getLocation().getDirection().multiply(8));
                        ItemMeta m = item.getItemMeta();
                        m.setDisplayName("§9Gun - <<" + (ammo - 1) + ">>");
                        item.setItemMeta(m);
                     } else if (!user.isCooling("gun") && ammo <= 0) {
                        Location loc = player.getLocation();
                        player.playSound(loc, Sound.BLOCK_WOODEN_DOOR_OPEN, 1.0F, 2.0F);
                        player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_DOOR_CLOSE, 1.0F, 2.0F);
                        user.setCooling("gun");
                        Bukkit.getServer()
                           .getScheduler()
                           .scheduleSyncDelayedTask(
                              plugin,
                              new Runnable() {
                                 @Override
                                 public void run() {
                                    try {
                                       player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_DOOR_CLOSE, 1.0F, 3.0F);
                                       player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_SNARE, 1.0F, 2.0F);
                                       User user2 = game.getPlayerList.get(CaptainAmerica.plugin.getIndex(player));
                                       user2.stopCooling("gun");

                                       for (ItemStack item2 : player.getInventory()) {
                                          if (item2.getItemMeta() != null
                                             && item2.getItemMeta().getDisplayName() != null
                                             && item2.getItemMeta().getDisplayName().equals("§9Gun - <<0>>")) {
                                             ItemMeta m2 = item2.getItemMeta();
                                             m2.setDisplayName("§9Gun - <<8>>");
                                             item2.setItemMeta(m2);
                                          }
                                       }
                                    } catch (Exception var5) {
                                    }
                                 }
                              },
                              60L
                           );
                     }
                  } else if (item.getType().equals(Material.SHIELD)
                     && name.contains("§9Captain America's Shield")
                     && !user.isCooling()
                     && event.getAction().equals(Action.LEFT_CLICK_AIR)
                     && player.isSneaking()) {
                     user.setCooling(true);
                     this.startCoolTimer(player, "Shield Throw", 20, 0);
                     final Item dropped = player.getWorld().dropItem(player.getEyeLocation(), player.getInventory().getItemInMainHand());
                     dropped.setVelocity(player.getLocation().getDirection().normalize().multiply(2));
                     ItemMeta m = dropped.getItemStack().getItemMeta();
                     m.setDisplayName("§7Thrown Shield");
                     dropped.getItemStack().setItemMeta(m);
                     dropped.getItemStack().setAmount(1);
                     player.getInventory().setItemInMainHand(null);
                     if (getTarget(player) != null) {
                        Entity attacked = getTarget(player);
                        if (attacked instanceof LivingEntity) {
                           ((LivingEntity)attacked).damage((int)Math.round(20.0));
                        }
                     }

                     Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                        @Override
                        public void run() {
                           try {
                              Location ex = dropped.getLocation();
                              dropped.remove();
                              ex.getWorld().createExplosion(ex, 2.0F);
                              player.playSound(player.getLocation(), Sound.BLOCK_WOOL_BREAK, 1.0F, 2.0F);
                              if (CaptainAmerica.plugin.isHero(player, "CaptainAmerica")) {
                                 player.getInventory().addItem(new ItemStack[]{CaptainAmerica.this.getShield()});
                              }
                           } catch (Exception var2) {
                           }
                        }
                     }, 20L);
                  }
               } catch (Exception var14) {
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
               if (h.equals("CaptainAmerica") && game.getStarted) {
                  event.setDamage(6.0);
               }
            }
         }

         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("CaptainAmerica") && game.getStarted) {
                  ItemStack aItem = attacker.getInventory().getItemInMainHand();
                  if (aItem.getType().equals(Material.SHIELD) && aItem.getItemMeta().getDisplayName().equals("§9Captain America's Shield")) {
                     event.setDamage(3.5);
                     eVictim.setVelocity(attacker.getLocation().getDirection().multiply(1.5));
                  }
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
               User user = game.getPlayerList.get(plugin.getIndex(player));
               if (event.getCause() == DamageCause.FALL && user.getHero().equals("CaptainAmerica")) {
                  event.setDamage(event.getDamage() / 4.0);
               }

               if (user.getHero().equals("CaptainAmerica") && game.getStarted) {
                  ItemStack vItem = player.getInventory().getItemInMainHand();
                  if (vItem.getType().equals(Material.SHIELD)
                     && vItem.getItemMeta().getDisplayName().equals("§9Captain America's Shield")
                     && player.isBlocking()) {
                     event.setDamage(0.0);
                     event.setCancelled(true);
                  }
               }
            }
         } catch (Exception var6) {
         }
      }
   }

   public static String getDirection(Player player) {
      double rot = (player.getLocation().getYaw() - 90.0F) % 360.0F;
      if (rot < 0.0) {
         rot += 360.0;
      }

      return getDirection(rot);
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

   public ItemStack getGun() {
      ItemStack gun = new ItemStack(Material.IRON_HOE);
      ItemMeta meta = gun.getItemMeta();
      meta.setDisplayName("§9Gun - <<8>>");
      gun.setItemMeta(meta);
      return gun;
   }

   public ItemStack getShield() {
      // A real shield since swords can no longer block (1.9+). Painted in the Captain's colours.
      ItemStack shield = new ItemStack(Material.SHIELD);
      ShieldMeta meta = (ShieldMeta)shield.getItemMeta();
      meta.setBaseColor(DyeColor.RED);
      meta.addPattern(new Pattern(DyeColor.WHITE, PatternType.CIRCLE));
      meta.addPattern(new Pattern(DyeColor.BLUE, PatternType.FLOWER));
      meta.setUnbreakable(true);
      meta.setDisplayName("§9Captain America's Shield");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Sneak-left click to throw shield");
      meta.setLore(loreList);
      shield.setItemMeta(meta);
      return shield;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 2), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
      }
   }
}
