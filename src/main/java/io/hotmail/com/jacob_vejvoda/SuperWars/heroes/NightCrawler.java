package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class NightCrawler extends Hero {
   Map<String, ArrayList<Block>> vineMap = new HashMap<>();
   public static ArrayList<String> climbingPlayers = new ArrayList<>();

   public NightCrawler(SuperWars instance) {
      super(instance);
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
         final Player player = event.getPlayer();
         if (plugin.getGame(player) != null && player.getInventory().getItemInMainHand() != null) {
            SuperWars.Game game = plugin.getGame(player);
            String hero = plugin.getHero(player);
            if (hero.equals("NightCrawler") && game.getStarted) {
               try {
                  User user = game.getPlayerList.get(plugin.getIndex(player));
                  event.setCancelled(true);
                  player.updateInventory();
                  if (!user.isJumping()) {
                     Location l = player.getTargetBlock(null, 200).getLocation();
                     boolean cool = false;
                     if (player.getInventory().getItemInMainHand().getType().equals(Material.ENDER_PEARL)
                        && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("§7Self Teleport Control")) {
                        User userCool = null;
                        if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                           this.tpUp(player, 5);
                           user.setString("make");
                           cool = true;
                        } else if ((event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK))
                           && !l.getBlock().getType().isAir()) {
                           l.setY(l.getY() + 2.0);
                           this.tpSpot(player, l);
                           user.setString("remove");
                           cool = true;
                        }
                     } else if (player.getInventory().getItemInMainHand().getType().equals(Material.ENDER_EYE)
                        && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("§7All Teleport Control")) {
                        User userCool = null;
                        if (player.isSneaking() && !user.isCooling()) {
                           if (!event.getAction().equals(Action.RIGHT_CLICK_AIR) && !event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                              if (event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                                 for (Entity e : player.getNearbyEntities(4.0, 4.0, 4.0)) {
                                    this.tpUp(e, 15);
                                 }

                                 this.tpUp(player, 15);
                                 user.setCooling(true);
                                 user.setString("nest");
                                 this.startCoolTimer(player, "High Sky", 20, 0);
                              }
                           } else {
                              l.setY(l.getY() + 2.0);
                              this.summonC(l, player);
                              user.setCooling(true);
                              user.setString("nest");
                              this.startCoolTimer(player, "Creature Summon", 30, 0);
                           }
                        } else if (!event.getAction().equals(Action.RIGHT_CLICK_AIR) && !event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                           if ((event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK))
                              && !l.getBlock().getType().isAir()) {
                              l.setY(l.getY() + 2.0);

                              for (Entity e : player.getNearbyEntities(3.0, 3.0, 3.0)) {
                                 this.tpSpot(e, l);
                              }

                              this.tpSpot(player, l);
                              user.setString("bullet");
                              cool = true;
                           }
                        } else {
                           for (Entity e : player.getNearbyEntities(3.0, 3.0, 3.0)) {
                              this.tpUp(e, 5);
                           }

                           this.tpUp(player, 5);
                           user.setString("grapple");
                           cool = true;
                        }
                     }

                     if (cool) {
                        user.setJumping(true);
                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                           @Override
                           public void run() {
                              try {
                                 SuperWars.Game gamex = NightCrawler.plugin.getGame(player);
                                 User userCooler = gamex.getPlayerList.get(NightCrawler.plugin.getIndex(player));
                                 userCooler.setJumping(false);
                              } catch (Exception var3) {
                              }
                           }
                        }, 100L);
                     }
                  }
               } catch (Exception var11) {
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (event.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      Player player = event.getPlayer();
      if (plugin.getGame(player) != null && player.getInventory().getItemInMainHand() != null) {
         SuperWars.Game game = plugin.getGame(player);
         String hero = plugin.getHero(player);
         if (hero.equals("NightCrawler") && game.getStarted) {
            try {
               if (player.getInventory().getItemInMainHand().getType().equals(Material.ARROW) && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("§7Spiked Tail")) {
                  player.getInventory().setItemInMainHand(null);
                  Entity grabbed = event.getRightClicked();
                  this.grab(player, grabbed, 2.0);
               }
            } catch (Exception var6) {
            }
         }
      }
   }

   public void grab(final Player p, final Entity e, double time) {
      try {
         if (time < 0.1) {
            ((LivingEntity)e).damage((int)Math.round(2.0));
            if (e instanceof Player) {
               ((Player)e).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 1), true);
            }
         }

         if (time > 0.0) {
            Location l = p.getLocation();
            l.setX(l.getX() - 1.0);
            e.teleport(l);
            final double newTime = time - 0.05;
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  NightCrawler.this.grab(p, e, newTime);
               }
            }, 1L);
         } else {
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  if (!NightCrawler.plugin.isHero(p, "NightCrawler")) {
                     return;
                  }

                  SuperWars.Game game = NightCrawler.plugin.getGame(p);
                  User user = game.getPlayerList.get(NightCrawler.plugin.getIndex(p));
                  NightCrawler.plugin.giveItems(p, user.getHero(), true, -1);
               }
            }, 60L);
         }
      } catch (Exception var8) {
      }
   }

   public void tpSpot(Entity e, Location l) {
      if (e instanceof Player) {
         Player p = (Player)e;
         plugin.displayParticles("LARGE_SMOKE", p.getEyeLocation(), 0.0, 15);
         plugin.displayParticles("LARGE_SMOKE", p.getLocation(), 0.0, 15);
         plugin.displayParticles("ENDER", p.getEyeLocation(), 1.0, 15);
         plugin.displayParticles("ENDER", p.getLocation(), 1.0, 15);
      } else {
         plugin.displayParticles("LARGE_SMOKE", e.getLocation(), 0.0, 15);
         plugin.displayParticles("ENDER", e.getLocation(), 1.0, 15);
      }

      e.getWorld().playSound(l, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 2.0F);
      e.teleport(l);
   }

   public void tpUp(Entity e, int min) {
      if (e instanceof Player) {
         Player p = (Player)e;
         plugin.displayParticles("LARGE_SMOKE", p.getEyeLocation(), 0.0, 15);
         plugin.displayParticles("LARGE_SMOKE", p.getLocation(), 0.0, 15);
         plugin.displayParticles("ENDER", p.getEyeLocation(), 1.0, 15);
         plugin.displayParticles("ENDER", p.getLocation(), 1.0, 15);
      } else {
         plugin.displayParticles("LARGE_SMOKE", e.getLocation(), 0.0, 15);
         plugin.displayParticles("ENDER", e.getLocation(), 1.0, 15);
      }

      Location l = e.getLocation();
      e.getWorld().playSound(l, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 2.0F);
      int max = min + 10;
      int hight = new Random().nextInt(max - min + 1) + min;
      l.setY(l.getY() + hight);
      e.teleport(l);
   }

   public void summonC(Location l, Player p) {
      plugin.displayParticles("LARGE_SMOKE", l, 0.0, 8);
      plugin.displayParticles("BIG_EXPLODE", l, 1.0, 1);
      plugin.displayParticles("ENDER", l, 1.0, 15);
      l.getWorld().playSound(l, Sound.ENTITY_WITHER_SPAWN, 1.0F, 2.0F);
      ArrayList<EntityType> mobs = new ArrayList<>();
      mobs.add(EntityType.BLAZE);
      mobs.add(EntityType.GHAST);
      mobs.add(EntityType.MAGMA_CUBE);
      mobs.add(EntityType.ZOMBIFIED_PIGLIN);
      mobs.add(EntityType.WITHER_SKELETON);
      int i = new Random().nextInt(mobs.size());
      EntityType et = mobs.get(i);
      Entity e = l.getWorld().spawnEntity(l, et);
      this.mobRemoveTimer(p, e);
   }

   public void mobRemoveTimer(final Player p, final Entity e) {
      try {
         if (plugin.getGame(p) != null) {
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  NightCrawler.this.mobRemoveTimer(p, e);
               }
            }, 200L);
         } else if (!e.isDead()) {
            e.remove();
         }
      } catch (Exception var4) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onEntityAttack(EntityDamageByEntityEvent event) {
      try {
         if (event.getDamager() instanceof Player) {
            Player attacker = (Player)event.getDamager();
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("NightCrawler") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().equals(Material.ARROW)) {
                  event.setDamage(3.5);
               }
            }
         }
      } catch (Exception var5) {
         System.out.println("Night Damage: " + var5);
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

               if (event.getCause() == DamageCause.FALL && user.getHero().equals("NightCrawler")) {
                  event.setDamage(event.getDamage() / 2.0);
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getTP() {
      ItemStack web = new ItemStack(Material.ENDER_PEARL);
      ItemMeta meta = web.getItemMeta();
      meta.setDisplayName("§7Self Teleport Control");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to TP up");
      loreList.add("§8Left click to TP to where your looking");
      meta.setLore(loreList);
      web.setItemMeta(meta);
      return web;
   }

   public ItemStack getTP2() {
      ItemStack web = new ItemStack(Material.ENDER_EYE);
      ItemMeta meta = web.getItemMeta();
      meta.setDisplayName("§7All Teleport Control");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to TP up");
      loreList.add("§8Left click to TP to where your looking");
      loreList.add("§8Sneak-right click to let a creature escape");
      loreList.add("§8Sneak-left click to TP high into the sky");
      meta.setLore(loreList);
      web.setItemMeta(meta);
      return web;
   }

   public ItemStack getTail() {
      ItemStack tail = new ItemStack(Material.ARROW);
      ItemMeta meta = tail.getItemMeta();
      meta.setDisplayName("§7Spiked Tail");
      tail.setItemMeta(meta);
      return tail;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 4), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(3.0 * plugin.getArmour())), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 220, 1), true);
      }
   }
}
