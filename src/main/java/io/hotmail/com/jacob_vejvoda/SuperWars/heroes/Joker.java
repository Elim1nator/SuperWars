package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class Joker extends Hero {
   public Joker(SuperWars instance) {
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
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("Joker") && game.getStarted) {
               try {
                  ItemStack item = player.getInventory().getItemInMainHand();
                  String name = item.getItemMeta().getDisplayName();
                  if (item.getType().equals(Material.IRON_HOE) && name.contains("§7Gun")) {
                     name = name.replace("§7", "");
                     int ammo = Integer.parseInt(name.replaceAll("[\\D]", ""));
                     if (!user.isCooling("gun") && ammo >= 1) {
                        this.quickTickCool(player, "gun", 4);
                        Location loc = player.getLocation();
                        player.playSound(loc, Sound.ENTITY_ARROW_SHOOT, 2.0F, 1.0F);
                        player.playSound(loc, Sound.ENTITY_BLAZE_HURT, 2.0F, 50.0F);
                        player.playSound(loc, Sound.UI_BUTTON_CLICK, 1.0F, 0.0F);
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
                        this.quickCool(player, "gun", 3);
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

                                       for (ItemStack item2 : player.getInventory()) {
                                          if (item2.getItemMeta() != null
                                             && item2.getItemMeta().getDisplayName() != null
                                             && item2.getItemMeta().getDisplayName().equals("§7Gun - <<0>>")) {
                                             ItemMeta m2 = item2.getItemMeta();
                                             m2.setDisplayName("§7Gun - <<25>>");
                                             item2.setItemMeta(m2);
                                          }
                                       }
                                    } catch (Exception var4) {
                                    }
                                 }
                              },
                              60L
                           );
                     }
                  } else if (item.getType().equals(Material.TNT) && name.contains("§cExplosive")) {
                     event.setCancelled(true);
                     if (!user.isCooling()) {
                        Entity e = player.getEyeLocation().getWorld().spawnEntity(player.getEyeLocation(), EntityType.TNT);
                        e.setVelocity(player.getLocation().getDirection().normalize().multiply(1));
                        String uuid = e.getUniqueId().toString();
                        player.getInventory().setItemInMainHand(null);
                        user.setCooling(true);
                        user.setString(uuid);
                        this.startCoolTimer(player, "Explosive", 15, 0);
                        Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                           @Override
                           public void run() {
                              try {
                                 if (Joker.plugin.isHero(player, "Joker")) {
                                    player.getInventory().addItem(new ItemStack[]{Joker.this.getExplosive()});
                                 }
                              } catch (Exception var2) {
                              }
                           }
                        }, 300L);
                     }

                     player.updateInventory();
                  } else if (item.getType().equals(Material.DANDELION) && name.contains("§eAcid Spraying Flower") && !user.isCooling("acid")) {
                     if (event.getAction().equals(Action.LEFT_CLICK_BLOCK) || event.getAction().equals(Action.LEFT_CLICK_AIR)) {
                        this.quickCool(player, "acid", 1);
                        Location eyeLoc = player.getEyeLocation();
                        double px = eyeLoc.getX();
                        double py = eyeLoc.getY();
                        double pz = eyeLoc.getZ();
                        double yaw = Math.toRadians(eyeLoc.getYaw() + 90.0F);
                        double pitch = Math.toRadians(eyeLoc.getPitch() + 90.0F);
                        double x = Math.sin(pitch) * Math.cos(yaw);
                        double y = Math.sin(pitch) * Math.sin(yaw);
                        double z = Math.cos(pitch);

                        for (int j = 1; j <= 10; j++) {
                           if (getTarget(player) != null) {
                              Entity attacked = getTarget(player);
                              if (attacked instanceof LivingEntity && player.getNearbyEntities(5.0, 5.0, 5.0).contains(attacked)) {
                                 plugin.displayParticles("HAPPY", attacked.getLocation(), 5.0, 1);
                                 ((LivingEntity)attacked).addPotionEffect(new PotionEffect(PotionEffectType.POISON, 160, 1), true);
                              }
                           }
                        }

                        for (int i = 1; i <= 5; i++) {
                           Location loc = new Location(player.getWorld(), px + i * x, py + i * z, pz + i * y);
                           plugin.displayParticles("HAPPY", loc, 5.0, 1);
                           if (!loc.getBlock().getType().isAir()) {
                              i = 50;
                           }
                        }
                     }
                  } else if (item.getType().equals(Material.PAPER) && name.contains("§7Razor-sharp Playing Card")) {
                     if (event.getAction().equals(Action.LEFT_CLICK_BLOCK) || event.getAction().equals(Action.LEFT_CLICK_AIR)) {
                        final Item dropped = player.getWorld().dropItem(player.getEyeLocation(), player.getInventory().getItemInMainHand());
                        dropped.setVelocity(player.getLocation().getDirection().normalize().multiply(2));
                        ItemMeta m = dropped.getItemStack().getItemMeta();
                        m.setDisplayName("§7Thrown Shield");
                        dropped.getItemStack().setItemMeta(m);
                        dropped.getItemStack().setAmount(1);
                        int amount = player.getInventory().getItemInMainHand().getAmount() - 1;
                        if (amount <= 0) {
                           player.getInventory().setItemInMainHand(null);
                        } else {
                           player.getInventory().getItemInMainHand().setAmount(amount);
                        }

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
                                 dropped.remove();
                              } catch (Exception var2) {
                              }
                           }
                        }, 20L);
                     }
                  } else if (item.getType().equals(Material.ENDER_PEARL) && name.contains("§9Venom Gas Grenade")) {
                     event.setCancelled(true);
                     if (event.getAction().equals(Action.LEFT_CLICK_BLOCK) || event.getAction().equals(Action.LEFT_CLICK_AIR)) {
                        Item droppedx = player.getWorld().dropItem(player.getEyeLocation(), player.getInventory().getItemInMainHand());
                        droppedx.setVelocity(player.getLocation().getDirection().normalize().multiply(1));
                        ItemMeta mx = droppedx.getItemStack().getItemMeta();
                        mx.setDisplayName("§7Thrown Grenade");
                        droppedx.getItemStack().setItemMeta(mx);
                        droppedx.getItemStack().setAmount(1);
                        int amountx = player.getInventory().getItemInMainHand().getAmount() - 1;
                        if (amountx <= 0) {
                           player.getInventory().setItemInMainHand(null);
                        } else {
                           player.getInventory().getItemInMainHand().setAmount(amountx);
                        }

                        this.explode(5, droppedx);
                     }

                     player.updateInventory();
                  }
               } catch (Exception var26) {
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onExplosionPrime(ExplosionPrimeEvent e) {
      if (e.getEntity() instanceof TNTPrimed) {
         final TNTPrimed tnt = (TNTPrimed)e.getEntity();

         for (SuperWars.Game g : plugin.gameList) {
            for (User u : g.getPlayerList) {
               if (u.getString().equals(tnt.getUniqueId().toString())) {
                  Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                     @Override
                     public void run() {
                        try {
                           Location l = tnt.getLocation();
                           tnt.getWorld().createExplosion(l.getX(), l.getY(), l.getZ(), 5.0F, true, true);
                           Joker.plugin.displayParticles("LARGE_SMOKE", l, 1.0, 100);
                           Joker.plugin.displayParticles("LARGE_SMOKE", l, 0.2, 100);
                        } catch (Exception var2) {
                           var2.printStackTrace();
                        }
                     }
                  }, tnt.getFuseTicks());
               }
            }
         }
      }
   }

   public void explode(int seconds, final Item gren) {
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
         @Override
         public void run() {
            try {
               for (Entity e : gren.getNearbyEntities(6.0, 6.0, 6.0)) {
                  if (e instanceof LivingEntity) {
                     ((LivingEntity)e).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 160, 1), true);
                     ((LivingEntity)e).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 400, 1), true);
                  }
               }

               Joker.plugin.displayParticles("CLOUD", gren.getLocation(), 0.4, 500);
               Joker.plugin.displayParticles("CLOUD", gren.getLocation(), 0.2, 250);
               gren.remove();
            } catch (Exception var3) {
               var3.printStackTrace();
            }
         }
      }, 20 * seconds);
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
               if (h.equals("Joker") && game.getStarted) {
                  event.setDamage(1.0);
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   public ItemStack getGun() {
      ItemStack gun = new ItemStack(Material.IRON_HOE);
      ItemMeta meta = gun.getItemMeta();
      meta.setDisplayName("§7Gun - <<25>>");
      gun.setItemMeta(meta);
      return gun;
   }

   public ItemStack getFlower() {
      ItemStack flower = new ItemStack(Material.DANDELION);
      ItemMeta meta = flower.getItemMeta();
      meta.setDisplayName("§eAcid Spraying Flower");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§6Left click to spray acid");
      meta.setLore(loreList);
      flower.setItemMeta(meta);
      return flower;
   }

   public ItemStack getCards(int amount) {
      ItemStack card = new ItemStack(Material.PAPER, amount);
      ItemMeta meta = card.getItemMeta();
      meta.setDisplayName("§7Razor-sharp Playing Card");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§8Right click to throw a card");
      loreList.add("§8You have a limited amount");
      meta.setLore(loreList);
      card.setItemMeta(meta);
      return card;
   }

   public ItemStack getGrenade() {
      ItemStack gren = new ItemStack(Material.ENDER_PEARL, 6);
      ItemMeta meta = gren.getItemMeta();
      meta.setDisplayName("§9Venom Gas Grenade");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§1Right click to throw a grenade");
      loreList.add("§1You have a limited amount");
      meta.setLore(loreList);
      gren.setItemMeta(meta);
      return gren;
   }

   public ItemStack getExplosive() {
      ItemStack gren = new ItemStack(Material.TNT);
      ItemMeta meta = gren.getItemMeta();
      meta.setDisplayName("§cExplosive");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§4Right click to set an explosive");
      meta.setLore(loreList);
      gren.setItemMeta(meta);
      return gren;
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
