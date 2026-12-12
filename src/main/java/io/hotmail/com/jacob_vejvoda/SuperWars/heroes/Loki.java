package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.Arrays;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Loki extends Hero {
   public Loki(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onManInteract(PlayerInteractEvent e) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (e.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      final Player p = e.getPlayer();
      if (plugin.getGame(p) != null) {
         SuperWars.Game game = plugin.getGame(p);
         final User user = game.getPlayerList.get(plugin.getIndex(p));
         if (user.getHero().equals("Loki") && game.getStarted) {
            try {
               ItemStack it = p.getInventory().getItemInMainHand();
               if (it.getType().equals(Material.BLAZE_ROD) && it.getItemMeta().getDisplayName().equals("§6Sceptre")) {
                  if (!e.getAction().equals(Action.RIGHT_CLICK_AIR) && !e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                     if (e.getAction().equals(Action.LEFT_CLICK_AIR) || e.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                        if (!p.isSneaking() || user.isCooling("invis")) {
                           for (Entity ent : p.getNearbyEntities(5.0, 5.0, 5.0)) {
                              try {
                                 if (ent instanceof LivingEntity) {
                                    Vector v = p.getLocation().getDirection().normalize().multiply(1);
                                    v.setY(1);
                                    ent.setVelocity(v);
                                 }
                              } catch (Exception var25) {
                              }
                           }
                        } else {
                           if (!plugin.skins.active()) {
                              p.getInventory().setHelmet(null);
                              p.getInventory().setChestplate(null);
                              p.getInventory().setLeggings(null);
                              p.getInventory().setBoots(null);
                           }

                           p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 200, 1), true);
                           this.quickCool(p, "invis", 15);
                           Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                              @Override
                              public void run() {
                                 try {
                                    // Only re-arm if the player is still Loki in the same game.
                                    if (!Loki.plugin.isHero(p, "Loki")) {
                                       return;
                                    }

                                    Loki.plugin.giveItems(p, user.getHero(), true, -1);
                                 } catch (Exception var2) {
                                 }
                              }
                           }, 200L);
                        }
                     }
                  } else if (p.isSneaking()) {
                     Location l = p.getTargetBlock(null, 250).getLocation();
                     if (!l.getBlock().getType().isAir()) {
                        l.setY(l.getY() + 1.0);
                        if (l.getBlock().getType().isAir()) {
                           p.teleport(l);
                        }
                     }
                  } else if (!user.isCooling("energy")) {
                     Location eyeLoc = p.getEyeLocation();
                     double px = eyeLoc.getX();
                     double py = eyeLoc.getY();
                     double pz = eyeLoc.getZ();
                     double yaw = Math.toRadians(eyeLoc.getYaw() + 90.0F);
                     double pitch = Math.toRadians(eyeLoc.getPitch() + 90.0F);
                     double x = Math.sin(pitch) * Math.cos(yaw);
                     double y = Math.sin(pitch) * Math.sin(yaw);
                     double z = Math.cos(pitch);

                     for (int i = 1; i <= 50; i++) {
                        Location loc = new Location(p.getWorld(), px + i * x, py + i * z, pz + i * y);
                        plugin.displayParticles("ENCHANT_CRITS", loc, 0.0, 10);
                        if (!loc.getBlock().getType().isAir()) {
                           i = 50;
                        }
                     }

                     if (getTarget(p) != null) {
                        Entity attacked = getTarget(p);
                        if (attacked instanceof LivingEntity) {
                           ((LivingEntity)attacked).damage((int)Math.round(20.0));
                        }
                     }

                     this.quickCool(p, "energy", 4);
                  }
               } else if (!user.isCooling()
                  && it.getType().equals(Material.GOLD_NUGGET)
                  && it.getItemMeta().getDisplayName().equals("§6Shape Shifting")
                  && plugin.skins.active()) {
                  if (!e.getAction().equals(Action.RIGHT_CLICK_AIR) && !e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                     if (e.getAction().equals(Action.LEFT_CLICK_AIR) || e.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                        user.setCooling(true);
                        plugin.skins.spawnDecoys(p, user.getHero(), 3, 400, decoys -> {
                           if (decoys.isEmpty()) {
                              user.setCooling(false);
                              p.sendMessage("§2SuperWars: §cThis server can't make copies of you.");
                           } else {
                              this.startCoolTimer(p, "Shape Shifting", 40, 0);
                           }
                        });
                     }
                  } else if (getTarget(p) instanceof LivingEntity target) {
                     if (plugin.skins.disguiseAs(p, target)) {
                        user.setCooling(true);
                        this.startCoolTimer(p, "Shape Shifting", 40, 0);
                        final String hero = user.getHero();
                        Bukkit.getServer().getScheduler().runTaskLater(plugin, () -> {
                           if (p.isOnline() && hero.equals(plugin.getHero(p)) && plugin.getGame(p) != null) {
                              plugin.skins.resetSkin(p);
                              plugin.skins.applyHeroSkin(p, hero);
                           }
                        }, 400L);
                     } else {
                        p.sendMessage("§2SuperWars: §cYou can't shift into that here.");
                     }
                  }
               }
            } catch (Exception var26) {
            }
         }
      }
   }

   public ItemStack getStaff() {
      ItemStack stack = new ItemStack(Material.BLAZE_ROD);
      ItemMeta meta = stack.getItemMeta();
      meta.setDisplayName("§6Sceptre");
      meta.setLore(
         new ArrayList<>(Arrays.asList("Right-click to shoot energy", "Left-click to toss", "Sneak right-click to TP", "Sneak left-click to go invisable"))
      );
      stack.setItemMeta(meta);
      return stack;
   }

   public ItemStack getShift() {
      ItemStack stack = new ItemStack(Material.GOLD_NUGGET);
      ItemMeta meta = stack.getItemMeta();
      meta.setDisplayName("§6Shape Shifting");
      meta.setLore(new ArrayList<>(Arrays.asList("Right-click to shift to target", "Left-click spawn 3 fake yous")));
      stack.setItemMeta(meta);
      return stack;
   }

   public void addPotionEffects(Player player) {
      try {
         SuperWars.Game game = plugin.getGame(player);
         if (game.getStarted) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 2), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 1), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
         }
      } catch (Exception var3) {
      }
   }
}
