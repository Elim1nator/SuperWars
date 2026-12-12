package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Item;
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
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class HumanTorch extends Hero {
   public HumanTorch(SuperWars instance) {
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
         if (user.getHero().equals("HumanTorch") && game.getStarted && user.isJumping()) {
            player.setVelocity(player.getLocation().getDirection().multiply(1));
            plugin.displayParticles("LARGE_SMOKE", player.getLocation(), 0.0, 5);
            plugin.displayParticles("FLAME", player.getLocation(), 0.0, 25);
         }
      }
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
         final Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("HumanTorch") && game.getStarted) {
               try {
                  event.setCancelled(true);
                  ItemStack it = player.getInventory().getItemInMainHand();
                  if (it.getType().equals(Material.BLAZE_POWDER) && it.getItemMeta().getDisplayName().equals("§cFire Control") && !user.isSneaking()) {
                     boolean shot = false;
                     boolean type = false;
                     if (player.isSneaking() && (event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK))) {
                        if (user.isJumping()) {
                           user.setJumping(false);
                           plugin.giveItems(user.getPlayer(), user.getHero(), true, 1);
                           player.updateInventory();
                           player.setAllowFlight(false);
                        } else {
                           user.setJumping(true);
                           if (!plugin.skins.active()) {
                              ItemStack helm = new ItemStack(Material.LEATHER_HELMET);
                              ItemStack ches = new ItemStack(Material.LEATHER_CHESTPLATE);
                              ItemStack pant = new ItemStack(Material.LEATHER_LEGGINGS);
                              ItemStack boot = new ItemStack(Material.LEATHER_BOOTS);
                              Color fireRed = Color.fromRGB(200, 30, 0);
                              plugin.dye(helm, fireRed);
                              plugin.dye(ches, fireRed);
                              plugin.dye(pant, fireRed);
                              plugin.dye(boot, fireRed);
                              helm.addUnsafeEnchantment(Enchantment.PROTECTION, 5);
                              ches.addUnsafeEnchantment(Enchantment.PROTECTION, 5);
                              pant.addUnsafeEnchantment(Enchantment.PROTECTION, 5);
                              boot.addUnsafeEnchantment(Enchantment.PROTECTION, 5);
                              player.getInventory().setHelmet(helm);
                              player.getInventory().setChestplate(ches);
                              player.getInventory().setLeggings(pant);
                              player.getInventory().setBoots(boot);
                           }

                           player.updateInventory();
                           player.setAllowFlight(true);
                        }
                     }

                     if (!event.getAction().equals(Action.RIGHT_CLICK_AIR) && !event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                        if (!player.isSneaking() && event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                           type = false;
                           shot = true;
                        }
                     } else {
                        type = true;
                        shot = true;
                     }

                     if (shot) {
                        Item fireball = player.getWorld().dropItem(player.getEyeLocation(), new ItemStack(Material.ORANGE_DYE));
                        fireball.setVelocity(player.getLocation().getDirection().normalize().multiply(2));
                        ItemMeta m = fireball.getItemStack().getItemMeta();
                        m.setDisplayName("§7Thrown Shield");
                        fireball.getItemStack().setItemMeta(m);
                        fireball.getItemStack().setAmount(1);
                        user.setSneaking(true);
                        this.shootFire(fireball, type, 0.0);
                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                           @Override
                           public void run() {
                              try {
                                 SuperWars.Game game2 = HumanTorch.plugin.getGame(player);
                                 User userCooler = game2.getPlayerList.get(HumanTorch.plugin.getIndex(player));
                                 userCooler.setSneaking(false);
                              } catch (Exception var3) {
                              }
                           }
                        }, 40L);
                     }
                  } else if (it.getType().equals(Material.FIRE_CHARGE) && it.getItemMeta().getDisplayName().equals("§cFire Ball")) {
                     if (!event.getAction().equals(Action.RIGHT_CLICK_AIR) && !event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                        if ((event.getAction().equals(Action.LEFT_CLICK_AIR) || event.getAction().equals(Action.LEFT_CLICK_BLOCK))
                           && !user.isCooling()
                           && player.isSneaking()) {
                           user.setJumping(false);
                           user.setCooling(true);
                           this.startCoolTimer(player, "SuperNova", 35, 0);
                           this.doNovaEffect(player, 0.0, player.getHealth());
                        }
                     } else if (!user.isCooling("fireball")) {
                        player.launchProjectile(Fireball.class);
                        this.quickCool(player, "fireball", 2);
                     }
                  }
               } catch (Exception var13) {
               }
            }
         }
      }
   }

   public void shootFire(final Item s, final boolean type, double timePassed) {
      if (timePassed >= 2.0) {
         if (!type) {
            plugin.displayParticles("LAVA_SPARK", s.getLocation(), 2.0, 100);

            for (Entity attacked : s.getNearbyEntities(5.0, 5.0, 5.0)) {
               if (attacked instanceof LivingEntity) {
                  attacked.setFireTicks(80);
                  ((LivingEntity)attacked).damage((int)Math.round(12.0));
               }
            }
         } else {
            plugin.displayParticles("LARGE_EXPLODE", s.getLocation(), 1.0, 2);
            Block clickedlBlock = s.getLocation().getBlock();
            if (clickedlBlock.getType().isAir()) {
               clickedlBlock.setType(Material.FIRE);
            }

            Location l = clickedlBlock.getLocation();
            l.setY(l.getY() + 1.0);
            Block fire = l.getBlock();
            if (fire.getType().equals(Material.ICE)) {
               fire.setType(Material.WATER);
            }

            int radius = 1;
            double xTmp = s.getLocation().getX();
            double yTmp = s.getLocation().getY();
            double zTmp = s.getLocation().getZ();
            int finalX = (int)Math.round(xTmp);
            int finalY = (int)Math.round(yTmp);
            int finalZ = (int)Math.round(zTmp);

            for (int x = finalX - radius; x <= finalX + radius; x++) {
               for (int y = finalY - radius; y <= finalY + radius; y++) {
                  for (int z = finalZ - radius; z <= finalZ + radius; z++) {
                     Location loc = new Location(s.getWorld(), x, y, z);
                     Block block = loc.getBlock();
                     if (block.getType().equals(Material.WATER)) {
                        block.setType(Material.AIR);
                     }
                  }
               }
            }
         }

         s.remove();
      } else {
         plugin.displayParticles("LARGE_SMOKE", s.getLocation(), 0.0, 5);
         plugin.displayParticles("FLAME", s.getLocation(), 0.0, 10);
         final double newTimePassed = timePassed + 0.05;
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
            @Override
            public void run() {
               HumanTorch.this.shootFire(s, type, newTimePassed);
            }
         }, 1L);
      }
   }

   public void doNovaEffect(final Player p, double timePassed, final double h) {
      if (plugin.getGame(p) != null) {
         try {
            p.setHealth(h);
            double xTmp = p.getLocation().getX();
            double yTmp = p.getLocation().getY();
            double zTmp = p.getLocation().getZ();
            if (timePassed == 2.0) {
               p.getLocation().getWorld().createExplosion(xTmp, yTmp, zTmp, 2.0F, true, true);
            }

            int radius;
            if (timePassed <= 3.0) {
               radius = 1;
            } else if (timePassed <= 4.5) {
               radius = 2;
            } else {
               radius = 2;
               p.getLocation().getWorld().createExplosion(xTmp, yTmp, zTmp, 4.0F, true, true);
               plugin.displayParticles("ENCHANTS", p.getLocation(), 3.0, 50);
            }

            int finalX = (int)Math.round(xTmp);
            int finalY = (int)Math.round(yTmp);
            int finalZ = (int)Math.round(zTmp);

            for (int x = finalX - radius; x <= finalX + radius; x++) {
               for (int y = finalY - radius; y <= finalY + radius; y++) {
                  for (int z = finalZ - radius; z <= finalZ + radius; z++) {
                     Location loc = new Location(p.getWorld(), x, y, z);
                     p.getWorld().playEffect(loc, Effect.MOBSPAWNER_FLAMES, 1, 256);
                     plugin.displayParticles("LARGE_SMOKE", loc, 1.0, 5);
                     plugin.displayParticles("LAVA_SPARK", loc, 1.0, 5);
                  }
               }
            }

            p.setVelocity(new Vector(0.0, 0.2, 0.0));

            for (Entity e : p.getNearbyEntities(7.0, 7.0, 7.0)) {
               if (e instanceof LivingEntity) {
                  e.setFireTicks(6);
                  ((LivingEntity)e).damage(Math.round(1.0F));
                  Location loc1 = p.getEyeLocation();
                  Location loc2 = e.getLocation();
                  Vector v = new Vector(loc1.getX() - loc2.getX(), loc1.getY() - loc2.getY(), loc1.getZ() - loc2.getZ());
                  v = v.setY(v.getY() + 0.3);
                  e.setVelocity(v.multiply(0.2));
               }
            }
         } catch (Exception var21) {
         }

         final double newTimePassed = timePassed + 0.25;
         if (timePassed < 5.0) {
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
               @Override
               public void run() {
                  HumanTorch.this.doNovaEffect(p, newTimePassed, h);
               }
            }, 5L);
         } else {
            if (!plugin.isHero(p, "HumanTorch")) {
               return;
            }

            plugin.giveItems(p, "HumanTorch", true, 1);
            p.updateInventory();
            p.setAllowFlight(false);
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
         if (eAttacker instanceof Player) {
            Player attacker = (Player)eAttacker;
            if (plugin.getGame(attacker) != null) {
               SuperWars.Game game = plugin.getGame(attacker);
               User user = game.getPlayerList.get(plugin.getIndex(attacker));
               if (user.getHero().equals("HumanTorch") && game.getStarted && attacker.getInventory().getItemInMainHand().getType().isAir()) {
                  event.setDamage(2.0);
                  eVictim.setFireTicks(60);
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
               if (user.getHero().equals("HumanTorch")) {
                  if (event.getCause() == DamageCause.FALL) {
                     event.setDamage(event.getDamage() / 4.0);
                  }

                  if (event.getCause() == DamageCause.BLOCK_EXPLOSION || event.getCause() == DamageCause.ENTITY_EXPLOSION) {
                     event.setDamage(0.0);
                     event.setCancelled(true);
                  }
               }
            }
         } catch (Exception var5) {
         }
      }
   }

   public ItemStack getFire() {
      ItemStack unibeam = new ItemStack(Material.BLAZE_POWDER);
      ItemMeta meta = unibeam.getItemMeta();
      meta.setDisplayName("§cFire Control");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§4Right click to shoot catching fire");
      loreList.add("§4Left click to shoot damaging fire");
      loreList.add("§4Sneak-Left click to toggle flight");
      meta.setLore(loreList);
      unibeam.setItemMeta(meta);
      return unibeam;
   }

   public ItemStack getCharge() {
      ItemStack pulsars = new ItemStack(Material.FIRE_CHARGE);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§cFire Ball");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§4Right click to throw firebals");
      loreList.add("§4Sneak-Left click to go SuperNova");
      meta.setLore(loreList);
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public void addPotionEffects(Player player) {
      try {
         SuperWars.Game game = plugin.getGame(player);
         if (game.getStarted) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 1), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 1), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 220, 1), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(3.0 * plugin.getArmour())), true);
            player.setFireTicks(220);
            this.showFire(player, 0);

            for (Entity e : player.getNearbyEntities(6.0, 6.0, 6.0)) {
               if (e instanceof LivingEntity) {
                  e.setFireTicks(60);
               }
            }

            Location l = player.getLocation();
            l.setY(l.getY() - 1.0);
            if (!l.getBlock().getType().isAir()) {
               User user = game.getPlayerList.get(plugin.getIndex(player));
               user.setJumping(false);
            }
         }
      } catch (Exception var5) {
      }
   }

   public void showFire(final Player p, int time) {
      try {
         SuperWars.Game game = plugin.getGame(p);
         if (game.getStarted) {
            p.getWorld().playEffect(p.getLocation(), Effect.MOBSPAWNER_FLAMES, 1, 256);
            plugin.displayParticles("LAVA_SPARK", p.getLocation(), 0.0, 1);
            Location l = p.getLocation();
            if (l.getBlock().getType().equals(Material.WATER)) {
               p.damage(Math.round(1.0F));
            }

            final int newTime = time + 1;
            if (time < 10) {
               Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                  @Override
                  public void run() {
                     try {
                        HumanTorch.this.showFire(p, newTime);
                     } catch (Exception var2) {
                     }
                  }
               }, 20L);
            }
         }
      } catch (Exception var6) {
      }
   }
}
