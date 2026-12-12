package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Hulk extends Hero {
   public Hulk(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onHulkMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("Hulk") && game.getStarted) {
            try {
               Location loc1 = player.getLocation();
               loc1.setY(loc1.getY() - 1.0);
               if (loc1.getBlock().getType().isAir() && !user.isJumping()) {
                  user.setJumping(true);
               } else if (!loc1.getBlock().getType().isAir() && user.isJumping()) {
                  boolean cooling = user.isCooling();
                  if (user.isSneaking() && !user.isCooling()) {
                     Location loc = player.getLocation();
                     loc.getWorld().createExplosion(loc, 5.0F);

                     for (Entity e : player.getNearbyEntities(6.0, 6.0, 6.0)) {
                        if (e instanceof LivingEntity) {
                           ((LivingEntity)e).damage((int)Math.round(24.0));
                        }
                     }

                     cooling = true;
                     this.startCoolTimer(player, "Smash Ability", 20, 0);
                  }

                  user.setJumping(false);
                  user.setCooling(cooling);
               }

               Location skyhead = player.getEyeLocation();
               skyhead.setY(skyhead.getY() + 1.0);
               if (skyhead.getBlock().getType().isAir() && player.isFlying() && !player.getAllowFlight()) {
                  player.kickPlayer("You have been kicked for flying.");
               }
            } catch (Exception var10) {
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
         if (user.getHero().equals("Hulk") && game.getStarted) {
            event.setCancelled(true);
            if (!user.isCooling("highJump")) {
               Vector v = player.getLocation().getDirection().multiply(1);
               v = v.setY(1.8);
               player.setVelocity(v);
               this.quickCool(player, "highJump", 5);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onHulkInteract(PlayerInteractEvent event) {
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
            if (user.getHero().equals("Hulk")
               && game.getStarted
               && event.getAction().equals(Action.LEFT_CLICK_BLOCK)
               && player.getInventory().getItemInMainHand().getType().isAir()) {
               if (!user.isCooling("highJump")) {
                  Location loc = event.getClickedBlock().getLocation();
                  loc.getWorld().createExplosion(loc, 3.0F);
                  this.quickCool(player, "highJump", 5);
               }
            } else if (player.isSneaking()
               && user.getHero().equals("Hulk")
               && game.getStarted
               && event.getAction().equals(Action.RIGHT_CLICK_BLOCK)
               && player.getInventory().getItemInMainHand().getType().isAir()) {
               int itemsAmount = 0;

               for (ItemStack iStack : player.getInventory()) {
                  if (iStack != null) {
                     itemsAmount += iStack.getAmount();
                  }
               }

               if (itemsAmount <= 32) {
                  Block b = event.getClickedBlock();
                  if (!plugin.transBlocks.contains(b.getType()) && b.getType().isItem() && b.getType().getHardness() >= 0.0F) {
                     ItemStack i = new ItemStack(b.getType(), 1);
                     ItemMeta m = i.getItemMeta();
                     m.setDisplayName("Throwable Block");
                     i.setItemMeta(m);
                     b.setType(Material.AIR);
                     player.getInventory().addItem(new ItemStack[]{i});
                     player.updateInventory();
                  }
               } else {
                  player.sendMessage("§2SuperWars: You can't carry any more blocks!");
               }
            } else if (user.getHero().equals("Hulk")
               && game.getStarted
               && event.getAction().equals(Action.LEFT_CLICK_AIR)
               && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("Throwable Block")) {
               FallingBlock block = event.getPlayer()
                  .getWorld()
                  .spawnFallingBlock(event.getPlayer().getEyeLocation(), player.getInventory().getItemInMainHand().getType().createBlockData());
               block.setVelocity(player.getLocation().getDirection().multiply(1.5));
               this.entityCauseDamage(player, block, 4);
               int amount = player.getInventory().getItemInMainHand().getAmount() - 1;
               if (amount <= 0) {
                  player.getInventory().setItemInMainHand(null);
               } else {
                  player.getInventory().getItemInMainHand().setAmount(amount);
               }
            }
         }
      } catch (Exception var9) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onEntityAttack(EntityDamageByEntityEvent event) {
      try {
         if (event.getDamager() instanceof Player) {
            Player attacker = (Player)event.getDamager();
            Entity victom = event.getEntity();
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("Hulk") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().isAir()) {
                  event.setDamage(3.5);
                  victom.setVelocity(attacker.getLocation().getDirection().multiply(2));
               }
            }
         }
      } catch (Exception var6) {
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onSneak(PlayerToggleSneakEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         boolean sneak;
         if (event.getPlayer().isSneaking()) {
            sneak = false;
         } else {
            sneak = true;
         }

         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("Hulk") && game.getStarted) {
            user.setSneaking(sneak);
         }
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

               if (user.getHero().equals("Hulk") && user.getHero().equals("Hulk")) {
                  if (event.getCause().equals(DamageCause.FALL)) {
                     event.setDamage(event.getDamage() / 8.0);
                  } else if (event.getCause().equals(DamageCause.BLOCK_EXPLOSION) || event.getCause().equals(DamageCause.ENTITY_EXPLOSION)) {
                     event.setDamage(event.getDamage() / 6.0);
                  }
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 2), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 1), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(2.0 * plugin.getArmour())), true);
      }
   }
}
