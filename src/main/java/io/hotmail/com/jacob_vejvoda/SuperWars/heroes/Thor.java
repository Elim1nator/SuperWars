package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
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
import org.bukkit.util.Vector;

public class Thor extends Hero {
   public Thor(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onThorMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         try {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("Thor") && game.getStarted) {
               ItemStack item = player.getInventory().getItemInMainHand();
               String name = item.getItemMeta().getDisplayName();
               if (item.getType().equals(Material.IRON_AXE) && name.equals("§7Hammer ")) {
                  player.setVelocity(player.getLocation().getDirection().multiply(1));
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onThorInteract(PlayerInteractEvent event) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (event.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      try {
         if (event.getAction().equals(Action.PHYSICAL)) {
            return;
         }

         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("Thor") && game.getStarted) {
               ItemStack item = player.getInventory().getItemInMainHand();
               String name = item.getItemMeta().getDisplayName();
               if (item.getType().equals(Material.IRON_AXE) && name.contains("§7Hammer")) {
                  if (!event.getAction().equals(Action.LEFT_CLICK_AIR) && !event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                     if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                        if (player.isSneaking()) {
                           if (!user.isCooling()) {
                              Location b1 = player.getTargetBlock(null, 200).getLocation();

                              for (int i = 1; i <= 50; i++) {
                                 this.showSmoke(b1);
                                 b1.setY(b1.getY() + 1.0);
                              }

                              user.setCooling(true);
                              Location spawn = player.getTargetBlock(null, 0).getLocation();
                              Entity myEntity = player.getWorld().spawnEntity(spawn, EntityType.EXPERIENCE_ORB);
                              double radious = 2.0;

                              for (Entity e : myEntity.getNearbyEntities(radious, radious, radious)) {
                                 e.setVelocity(new Vector(0.0, 5.5, 0.0));
                              }

                              myEntity.remove();
                              this.startCoolTimer(player, "Wind", 30, 0);
                           }
                        } else if (!user.isCooling("strike")) {
                           Location strike = player.getTargetBlock(null, 200).getLocation();
                           player.getWorld().strikeLightning(strike);
                           Double x = strike.getX();
                           Double y = strike.getY();
                           Double z = strike.getZ();
                           strike.getWorld().createExplosion(x, y, z, 2.0F, true, true);
                           this.quickCool(player, "strike", 5);
                        }
                     }
                  } else if (player.isSneaking()) {
                     if (name.equals("§7Hammer")) {
                        ItemMeta meta = item.getItemMeta();
                        meta.setDisplayName("§7Hammer ");
                        item.setItemMeta(meta);
                        player.setAllowFlight(true);
                     } else {
                        ItemMeta meta = item.getItemMeta();
                        meta.setDisplayName("§7Hammer");
                        item.setItemMeta(meta);
                        player.setAllowFlight(false);
                     }
                  }
               }
            }
         }
      } catch (Exception var14) {
      }
   }

   public void showSmoke(Location l) {
      for (int i = 0; i < 8; i++) {
         l.getWorld().playEffect(l, Effect.SMOKE, i);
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

               if (event.getCause() == DamageCause.FALL && user.getHero().equals("Thor")) {
                  event.setDamage(event.getDamage() / 4.0);
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onEntityAttack(EntityDamageByEntityEvent event) {
      try {
         Entity eAttacker = event.getDamager();
         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("Thor") && game.getStarted) {
                  ItemStack aItem = attacker.getInventory().getItemInMainHand();
                  if (aItem.getType().equals(Material.IRON_AXE) && aItem.getItemMeta().getDisplayName().equals("§7Hammer")) {
                     event.setDamage(3.5);
                  }
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   public ItemStack getHammer() {
      ItemStack hammer = new ItemStack(Material.IRON_AXE);
      ItemMeta meta = hammer.getItemMeta();
      meta.setDisplayName("§7Hammer");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to strike lightning");
      loreList.add("§8Sneak and right click to cause powerful wind");
      loreList.add("§8Sneak and left click to toggle the hammers pull");
      meta.setLore(loreList);
      hammer.setItemMeta(meta);
      hammer.addUnsafeEnchantment(Enchantment.KNOCKBACK, 3);
      return hammer;
   }

   public void addPotionEffects(Player player) {
      try {
         SuperWars.Game game = plugin.getGame(player);
         if (game.getStarted) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 3), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 2), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 220, 1), true);
            Location l = player.getLocation();
            l.setY(l.getY() - 1.0);
            if (!l.getBlock().getType().isAir()) {
               ItemStack item = player.getInventory().getItemInMainHand();
               String name = item.getItemMeta().getDisplayName();
               if (item.getType().equals(Material.IRON_AXE) && name.equals("§7Hammer ")) {
                  ItemMeta meta = item.getItemMeta();
                  meta.setDisplayName("§7Hammer");
                  item.setItemMeta(meta);
                  player.setAllowFlight(false);
               }
            }
         }
      } catch (Exception var7) {
      }
   }
}
