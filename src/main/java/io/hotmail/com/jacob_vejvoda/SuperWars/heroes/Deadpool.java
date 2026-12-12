package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Deadpool extends Hero {
   public Deadpool(SuperWars instance) {
      super(instance);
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
            if (user.getHero().equals("Deadpool") && game.getStarted) {
               try {
                  ItemStack item = player.getInventory().getItemInMainHand();
                  String name = item.getItemMeta().getDisplayName();
                  if (item.getType().equals(Material.IRON_HOE) && name.contains("§7Gun")) {
                     name = name.replace("§7", "");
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
                        m.setDisplayName("§7Gun - <<" + (ammo - 1) + ">>");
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
                                       User user2 = game.getPlayerList.get(Deadpool.plugin.getIndex(player));
                                       user2.stopCooling("gun");

                                       for (ItemStack item2 : player.getInventory()) {
                                          if (item2.getItemMeta() != null
                                             && item2.getItemMeta().getDisplayName() != null
                                             && item2.getItemMeta().getDisplayName().equals("§7Gun - <<0>>")) {
                                             ItemMeta m2 = item2.getItemMeta();
                                             m2.setDisplayName("§7Gun - <<8>>");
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
                  } else if (player.getInventory().getItemInMainHand().getType().equals(Material.SLIME_BALL)
                     && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Frag Grenade")) {
                     if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) || event.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                        Item dropped = player.getWorld().dropItem(player.getEyeLocation(), player.getInventory().getItemInMainHand());
                        dropped.setVelocity(player.getLocation().getDirection().normalize().multiply(1));
                        ItemMeta m = dropped.getItemStack().getItemMeta();
                        m.setDisplayName("§7Thrown Grenade");
                        dropped.getItemStack().setItemMeta(m);
                        dropped.getItemStack().setAmount(1);
                        int amount = player.getInventory().getItemInMainHand().getAmount() - 1;
                        if (amount <= 0) {
                           player.getInventory().setItemInMainHand(null);
                        } else {
                           player.getInventory().getItemInMainHand().setAmount(amount);
                        }

                        BatMan.explode(5, "frag", dropped);
                     }
                  } else if (player.getInventory().getItemInMainHand().getType().equals(Material.CLOCK)
                     && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Teleportation Device")
                     && !user.isCooling()) {
                     Location old = player.getLocation().clone();
                     Location l = player.getTargetBlock(null, 100).getLocation();
                     l.setY(l.getY() + 1.0);
                     player.teleport(l);
                     plugin.displayParticles("EXPLODE", old, 1.0, 1);
                     user.setCooling(true);
                     this.startCoolTimer(player, "Teleport", 20, 0);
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
   public void onPlayerToggleFlight(PlayerToggleFlightEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("Deadpool") && game.getStarted) {
            event.setCancelled(true);
            if (!user.isCooling("jump") && this.nearWall(user.getPlayer().getLocation())) {
               Vector v = player.getLocation().getDirection().multiply(1);
               v = v.setY(1.0);
               player.setVelocity(v);
               this.quickCool(player, "jump", 5);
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
               if (h.equals("Deadpool") && game.getStarted) {
                  event.setDamage(6.0);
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
               User user = game.getPlayerList.get(plugin.getIndex(player));
               if (event.getCause() == DamageCause.FALL && user.getHero().equals("Deadpool")) {
                  event.setDamage(event.getDamage() / 4.0);
               }
            }
         } catch (Exception var5) {
         }
      }
   }

   public ItemStack getPistol() {
      ItemStack gun = new ItemStack(Material.IRON_HOE);
      ItemMeta meta = gun.getItemMeta();
      meta.setDisplayName("§7Gun - <<8>>");
      gun.setItemMeta(meta);
      return gun;
   }

   public ItemStack getSword() {
      ItemStack sword = new ItemStack(Material.IRON_SWORD);
      ItemMeta meta = sword.getItemMeta();
      meta.setDisplayName("§7Katana");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8For slicing enemies up!");
      meta.setLore(loreList);
      sword.setItemMeta(meta);
      sword.addEnchantment(Enchantment.SHARPNESS, 2);
      return sword;
   }

   public ItemStack getGrenades(int amount) {
      ItemStack gren = new ItemStack(Material.SLIME_BALL);
      gren.setAmount(amount);
      ItemMeta meta = gren.getItemMeta();
      meta.setDisplayName("§7Frag Grenade");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to throw");
      meta.setLore(loreList);
      gren.setItemMeta(meta);
      return gren;
   }

   public ItemStack getTPDevice() {
      ItemStack tp = new ItemStack(Material.CLOCK);
      ItemMeta meta = tp.getItemMeta();
      meta.setDisplayName("§7Teleportation Device");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right-click to teleport");
      meta.setLore(loreList);
      tp.setItemMeta(meta);
      return tp;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 4), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
         Damageable d = player;
         if (player.getHealth() < 20.0) {
            try {
               player.setHealth(d.getHealth() + 1.0);
            } catch (Exception var5) {
            }
         }
      }
   }
}
