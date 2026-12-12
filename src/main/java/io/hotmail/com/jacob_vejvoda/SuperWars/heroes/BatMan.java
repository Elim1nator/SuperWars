package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class BatMan extends Hero {
   public BatMan(SuperWars instance) {
      super(instance);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onManMove(PlayerMoveEvent event) {
      try {
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("BatMan") && game.getStarted) {
               Location l = player.getLocation();
               l.setY(l.getY() - 1.0);
               Block f = l.getBlock();
               if (user.isSneaking() && f.getType().isAir()) {
                  Vector v = player.getLocation().getDirection().multiply(1);
                  v = v.setY(-0.15);
                  player.setVelocity(v);
               } else {
                  for (ItemStack i : player.getInventory()) {
                     if (i != null && i.getItemMeta().getDisplayName().equals("§7Bat Wings [§aon§7]")) {
                        user.setSneaking(false);
                        ItemMeta m = i.getItemMeta();
                        m.setDisplayName("§7Bat Wings [§aoff§7]");
                        i.setItemMeta(m);
                        return;
                     }
                  }
               }
            }
         }
      } catch (Exception var10) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onBatInteract(PlayerInteractEvent event) {
      // Since 1.9 this event fires once per hand; only react to the main hand.
      if (event.getHand() == EquipmentSlot.OFF_HAND) {
         return;
      }

      if (!event.getAction().equals(Action.PHYSICAL)) {
         final Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("BatMan") && game.getStarted) {
               try {
                  if (player.getInventory().getItemInMainHand().getType().equals(Material.INK_SAC)
                     && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Batarang")
                     && event.getAction().equals(Action.RIGHT_CLICK_AIR)
                     && !user.isCooling("batarang")) {
                     this.quickCool(player, "batarang", 2);
                     event.setCancelled(true);
                     final Item batarang = player.getWorld().dropItem(player.getEyeLocation(), player.getInventory().getItemInMainHand());
                     batarang.setVelocity(player.getLocation().getDirection().normalize().multiply(3));
                     ItemMeta m = batarang.getItemStack().getItemMeta();
                     m.setDisplayName("§7Thrown Shield");
                     batarang.getItemStack().setItemMeta(m);
                     batarang.getItemStack().setAmount(1);
                     if (getTarget(player) != null) {
                        Entity attacked = getTarget(player);
                        if (attacked instanceof LivingEntity) {
                           ((LivingEntity)attacked).damage((int)Math.round(4.0));
                        }
                     }

                     Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                        @Override
                        public void run() {
                           batarang.remove();
                        }
                     }, 40L);
                  } else if (player.getInventory().getItemInMainHand().getType().equals(Material.COAL)
                     && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Smoke Grenade")) {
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

                        explode(5, "smoke", dropped);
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

                        explode(5, "frag", dropped);
                     }
                  } else if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) || event.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                     if (player.getInventory().getItemInMainHand().getType().equals(Material.FEATHER)) {
                        if (player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Bat Wings [§aoff§7]")) {
                           user.setSneaking(true);
                           ItemMeta m = player.getInventory().getItemInMainHand().getItemMeta();
                           m.setDisplayName("§7Bat Wings [§aon§7]");
                           player.getInventory().getItemInMainHand().setItemMeta(m);
                        } else if (player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Bat Wings [§aon§7]")) {
                           user.setSneaking(false);
                           ItemMeta m = player.getInventory().getItemInMainHand().getItemMeta();
                           m.setDisplayName("§7Bat Wings [§aoff§7]");
                           player.getInventory().getItemInMainHand().setItemMeta(m);
                        }
                     } else if (player.getInventory().getItemInMainHand().getType() == Material.MUSIC_DISC_STAL
                        && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Ultrasonic Transmitter")
                        && !user.isCooling()
                        && getTarget(player) != null
                        && getTarget(player) instanceof LivingEntity) {
                        user.setCooling(true);
                        this.startCoolTimer(player, "Bat Call", 40, 0);
                        event.setCancelled(true);
                        final LivingEntity target = (LivingEntity)getTarget(player);
                        Entity bat1 = player.getWorld().spawnEntity(player.getLocation(), EntityType.BAT);
                        this.entRemove(bat1, target);
                        this.doSlowDamage(target, 10, 0);
                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                           @Override
                           public void run() {
                              try {
                                 if (BatMan.plugin.getGame(player) != null) {
                                    Entity bat2 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat2, target);
                                    Entity bat3 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat3, target);
                                    Entity bat4 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat4, target);
                                 }
                              } catch (Exception var4) {
                              }
                           }
                        }, 40L);
                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                           @Override
                           public void run() {
                              try {
                                 if (BatMan.plugin.getGame(player) != null) {
                                    Entity bat5 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat5, target);
                                    Entity bat6 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat6, target);
                                    Entity bat7 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat7, target);
                                    Entity bat8 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat8, target);
                                    Entity bat9 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat9, target);
                                    Entity bat10 = player.getWorld().spawnEntity(target.getLocation(), EntityType.BAT);
                                    BatMan.this.entRemove(bat10, target);
                                 }
                              } catch (Exception var7) {
                              }
                           }
                        }, 100L);
                     }
                  }
               } catch (Exception var8) {
               }
            }
         }
      }
   }

   public void entRemove(final Entity e, final LivingEntity target) {
      e.setVelocity(new Vector(0.0, 0.5, 0.0));
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               BatMan.this.moveToward(e, target, 0.5, 60);
            } catch (Exception var2) {
            }
         }
      }, 20L);
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               e.remove();
            } catch (Exception var2) {
            }
         }
      }, 300L);
   }

   public void moveToward(final Entity entity, final LivingEntity p, final double speed, int time) {
      if (time > 0) {
         Location loc1 = p.getEyeLocation();
         Location loc2 = entity.getLocation();

         try {
            Vector v = new Vector(loc1.getX() - loc2.getX(), loc1.getY() - loc2.getY(), loc1.getZ() - loc2.getZ());
            v = v.setY(v.getY() + 0.3);
            entity.setVelocity(v.multiply(0.2));
            final int newTime = time - 1;
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  try {
                     BatMan.this.moveToward(entity, p, speed, newTime);
                  } catch (Exception var2) {
                  }
               }
            }, 5L);
         } catch (Exception var10) {
         }
      }
   }

   public void doSlowDamage(final Entity e, final int damage, int time) {
      if (!(e instanceof Player) || plugin.getGame((Player)e) != null) {
         if (time <= 10) {
            try {
               ((LivingEntity)e).damage((int)Math.round(2.0));
            } catch (Exception var5) {
            }

            final int newTime = time + 1;
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  BatMan.this.doSlowDamage(e, damage, newTime);
               }
            }, 20L);
         }
      }
   }

   public static void explode(int seconds, final String type, final Item gren) {
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               ArrayList<Entity> damagedList = new ArrayList<>();
               if (type.equals("smoke")) {
                  for (Entity e : gren.getNearbyEntities(6.0, 6.0, 6.0)) {
                     if (e instanceof LivingEntity) {
                        ((LivingEntity)e).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 160, 1), true);
                     }
                  }

                  BatMan.plugin.displayParticles("LARGE_SMOKE", gren.getLocation(), 1.0, 100);
                  gren.remove();
               } else if (type.equals("frag")) {
                  for (Entity ex : gren.getNearbyEntities(1.0, 1.0, 1.0)) {
                     if (ex instanceof LivingEntity && !damagedList.contains(ex)) {
                        ((LivingEntity)ex).damage((int)Math.round(24.0));
                        damagedList.add(ex);
                     }
                  }

                  for (Entity exx : gren.getNearbyEntities(3.0, 3.0, 3.0)) {
                     if (exx instanceof LivingEntity && !damagedList.contains(exx)) {
                        ((LivingEntity)exx).damage((int)Math.round(16.0));
                        damagedList.add(exx);
                     }
                  }

                  for (Entity exxx : gren.getNearbyEntities(5.0, 5.0, 5.0)) {
                     if (exxx instanceof LivingEntity && !damagedList.contains(exxx)) {
                        ((LivingEntity)exxx).damage((int)Math.round(8.0));
                        damagedList.add(exxx);
                     }
                  }

                  Double x = gren.getLocation().getX();
                  Double y = gren.getLocation().getY();
                  Double z = gren.getLocation().getZ();
                  gren.getLocation().getWorld().createExplosion(x, y, z, 4.0F, true, true);
                  gren.remove();
               }
            } catch (Exception var5) {
               var5.printStackTrace();
            }
         }
      }, 20 * seconds);
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerPickupItem(EntityPickupItemEvent event) {
      if (event.getEntity() instanceof Player player && plugin.getGame(player) != null) {
         try {
            Item i = event.getItem();
            ItemStack s = i.getItemStack();
            if (s.getItemMeta().getDisplayName().equals("§7Thrown Grenade") || s.getItemMeta().getDisplayName().equals("§7Thrown Shield")) {
               event.setCancelled(true);
            }
         } catch (Exception var5) {
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onFish(PlayerFishEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("BatMan") && game.getStarted) {
            try {
               if (player.getInventory().getItemInMainHand().getType().equals(Material.FISHING_ROD)
                  && player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§7Grapple Gun")) {
                  FishHook hook = event.getHook();
                  if (hook.getVelocity().getY() >= 0.0) {
                     this.checkHook(hook);
                  } else if (hook.getVelocity().getX() == 0.0 && hook.getVelocity().getY() <= 0.0 && hook.getVelocity().getZ() == 0.0) {
                     event.setCancelled(true);
                  }
               }
            } catch (Exception var6) {
            }
         }
      }
   }

   public void checkHook(final FishHook hook) {
      if (!hook.isDead()) {
         Block b = hook.getLocation().getBlock();
         if (hook.getVelocity().getY() <= 0.0) {
            int radius = 1;
            double xTmp = hook.getLocation().getX();
            double yTmp = hook.getLocation().getY();
            double zTmp = hook.getLocation().getZ();
            int finalX = (int)Math.round(xTmp);
            int finalY = (int)Math.round(yTmp);
            int finalZ = (int)Math.round(zTmp);

            for (int x = finalX - radius; x <= finalX + radius; x++) {
               for (int y = finalY - radius; y <= finalY + radius; y++) {
                  for (int z = finalZ - radius; z <= finalZ + radius; z++) {
                     Location loc = new Location(hook.getWorld(), x, y, z);
                     Block block = loc.getBlock();
                     if (!plugin.transBlocks.contains(block.getType())) {
                        hook.setVelocity(new Vector(0, 0, 0));
                        this.hookPull((Entity)hook.getShooter(), hook.getLocation());
                        return;
                     }
                  }
               }
            }
         }

         if (b.getRelative(BlockFace.DOWN).getType().isAir()) {
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  BatMan.this.checkHook(hook);
               }
            }, 1L);
         } else {
            this.hookPull((Entity)hook.getShooter(), hook.getLocation());
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onSneak(PlayerToggleSneakEvent event) {
      final Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         final User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("BatMan") && game.getStarted) {
            try {
               if (!user.isCooling("invis")) {
                  if (!plugin.skins.active()) {
                     player.getInventory().setHelmet(null);
                     player.getInventory().setChestplate(null);
                     player.getInventory().setLeggings(null);
                     player.getInventory().setBoots(null);
                  }

                  player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 200, 1), true);
                  this.quickCool(player, "invis", 15);
                  Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                     @Override
                     public void run() {
                        if (BatMan.plugin.isHero(player, "BatMan")) {
                           BatMan.plugin.giveItems(player, user.getHero(), true, -1);
                        }
                     }
                  }, 200L);
               }
            } catch (Exception var6) {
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
         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               String aHero = plugin.getHero(attacker);
               if (aHero.equals("BatMan") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().isAir()) {
                  event.setDamage(3.5);
               }
            }
         }
      } catch (Exception var6) {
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

               if (event.getCause() == DamageCause.FALL && user.getHero().equals("BatMan")) {
                  if (user.isSneaking()) {
                     event.setDamage(0.0);
                  } else {
                     event.setDamage(event.getDamage() / 2.0);
                  }
               }
            }
         } catch (Exception var7) {
         }
      }
   }

   public ItemStack getTransmiter() {
      ItemStack trans = new ItemStack(Material.MUSIC_DISC_STAL, 1);
      ItemMeta meta = trans.getItemMeta();
      meta.setDisplayName("§7Ultrasonic Transmitter");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to call bats");
      meta.setLore(loreList);
      trans.setItemMeta(meta);
      return trans;
   }

   public ItemStack getBatarang() {
      ItemStack rang = new ItemStack(Material.INK_SAC);
      ItemMeta meta = rang.getItemMeta();
      meta.setDisplayName("§7Batarang");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to throw");
      meta.setLore(loreList);
      rang.setItemMeta(meta);
      return rang;
   }

   public ItemStack getGG() {
      ItemStack gun = new ItemStack(Material.FISHING_ROD);
      ItemMeta meta = gun.getItemMeta();
      meta.setDisplayName("§7Grapple Gun");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to shoot");
      loreList.add("§8Right click again to pull yourself");
      meta.setLore(loreList);
      gun.setItemMeta(meta);
      return gun;
   }

   public ItemStack getGlider() {
      ItemStack gun = new ItemStack(Material.FEATHER);
      ItemMeta meta = gun.getItemMeta();
      meta.setDisplayName("§7Bat Wings [§aoff§7]");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to toggle");
      meta.setLore(loreList);
      gun.setItemMeta(meta);
      return gun;
   }

   public ItemStack getGrenade(int amount) {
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

   public ItemStack getFlashBang(int amount) {
      ItemStack gren = new ItemStack(Material.COAL);
      gren.setAmount(amount);
      ItemMeta meta = gren.getItemMeta();
      meta.setDisplayName("§7Smoke Grenade");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to throw");
      meta.setLore(loreList);
      gren.setItemMeta(meta);
      return gren;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 2), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(2.0 * plugin.getArmour())), true);
      }
   }
}
