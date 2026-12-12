package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Wolverine extends Hero {
   public Wolverine(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("Wolverine") && !user.isSneaking() && game.getStarted) {
            Location f = player.getLocation();
            f.setY(f.getY() - 1.0);
            if (plugin.transBlocks.contains(f.getBlock().getType())) {
               user.setSneaking(true);
               this.cling(player);
            } else {
               player.setAllowFlight(false);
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
         if (user.getHero().equals("Wolverine") && game.getStarted) {
            event.setCancelled(true);
            if (user.isSneaking() && player.getAllowFlight()) {
               Vector v = player.getLocation().getDirection().multiply(1);
               v = v.setY(1.2);
               player.setVelocity(v);
            } else if (!user.isSneaking() && player.getAllowFlight()) {
               Vector v = player.getLocation().getDirection().multiply(1);
               player.setVelocity(v);
            }
         }
      }
   }

   public void cling(final Player player) {
      try {
         if (player.isSneaking()) {
            boolean clinging = false;
            Location l = player.getLocation();
            int radius = 1;
            double xTmp = l.getX();
            double yTmp = l.getY();
            double zTmp = l.getZ();
            int finalX = (int)Math.round(xTmp);
            int finalY = (int)Math.round(yTmp);
            int finalZ = (int)Math.round(zTmp);

            for (int x = finalX - radius; x <= finalX + radius; x++) {
               for (int y = finalY - radius; y <= finalY + radius; y++) {
                  for (int z = finalZ - radius; z <= finalZ + radius; z++) {
                     Location loc = new Location(l.getWorld(), x, y, z);
                     Block block = loc.getBlock();
                     if (!plugin.transBlocks.contains(block.getType())) {
                        clinging = true;
                     }
                  }
               }
            }

            if (clinging) {
               if (player.getVelocity().getY() <= 0.4) {
                  player.setVelocity(new Vector(0, 0, 0));
               }

               player.setAllowFlight(true);
               Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                  @Override
                  public void run() {
                     Wolverine.this.cling(player);
                  }
               }, 1L);
               return;
            }
         }

         player.setAllowFlight(true);
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         user.setSneaking(false);
      } catch (Exception var19) {
      }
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
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("Wolverine") && game.getStarted) {
               try {
                  ItemStack item = player.getInventory().getItemInMainHand();
                  String name = item.getItemMeta().getDisplayName();
                  if (item.getType().equals(Material.IRON_BARS) && name.contains("§9Claws")) {
                     if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && player.isSneaking()) {
                        Block top = event.getClickedBlock();
                        Location b = top.getLocation();
                        b.setY(b.getY() - 1.0);
                        Block bottom = b.getBlock();
                        top.setType(Material.AIR);
                        bottom.setType(Material.AIR);
                        player.playSound(player.getLocation(), Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 1.0F, 2.0F);
                     } else if (player.isSneaking() && event.getAction().equals(Action.LEFT_CLICK_BLOCK) && user.isSneaking()) {
                        player.setVelocity(new Vector(0.0, 0.5, 0.0));
                     }
                  }
               } catch (Exception var10) {
               }
            }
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
            if (user.getHero().equals("Wolverine") && game.getStarted) {
               ItemStack item = player.getInventory().getItemInMainHand();
               String name = item.getItemMeta().getDisplayName();
               if (item.getType().equals(Material.IRON_BARS) && name.contains("§9Claws")) {
                  event.setCancelled(true);
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onEntityAttack(EntityDamageByEntityEvent event) {
      try {
         if (event.getDamager() instanceof Player) {
            Player attacker = (Player)event.getDamager();
            Entity eVictim = event.getEntity();
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               User user = game.getPlayerList.get(plugin.getIndex(attacker));
               if (user.getHero().equals("Wolverine") && game.getStarted) {
                  ItemStack aItem = attacker.getInventory().getItemInMainHand();
                  if (aItem.getType().equals(Material.IRON_BARS)
                     && aItem.getItemMeta().getDisplayName().equals("§9Claws")
                     && eVictim instanceof Player
                     && attacker.isSneaking()
                     && !user.isCooling()) {
                     Player pVic = (Player)eVictim;
                     pVic.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 360, 5), true);
                     pVic.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 120, 2), true);
                     pVic.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 2), true);
                     user.setCooling(true);
                     this.startCoolTimer(attacker, "Power Slice", 20, 0);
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
               User user = null;

               for (User u : game.getPlayerList) {
                  if (u.getPlayer().equals(player)) {
                     user = u;
                  }
               }

               if (event.getCause() == DamageCause.FALL && user.getHero().equals("Wolverine")) {
                  event.setDamage(event.getDamage() / 4.0);
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getClaws() {
      ItemStack claws = new ItemStack(Material.IRON_BARS);
      ItemMeta meta = claws.getItemMeta();
      meta.setDisplayName("§9Claws");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Left click to attack");
      loreList.add("§8Sneak-right click to slice through blocks");
      loreList.add("§8Sneak-attack to do a power slice");
      meta.setLore(loreList);
      claws.setItemMeta(meta);
      claws.addUnsafeEnchantment(Enchantment.SHARPNESS, 10);
      claws.addUnsafeEnchantment(Enchantment.KNOCKBACK, 1);
      return claws;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 8), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 5), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(2.0 * plugin.getArmour())), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 220, 1), true);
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
