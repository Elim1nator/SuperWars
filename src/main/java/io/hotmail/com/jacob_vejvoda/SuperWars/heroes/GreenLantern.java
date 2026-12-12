package io.hotmail.com.jacob_vejvoda.SuperWars.heroes;

import io.hotmail.com.jacob_vejvoda.SuperWars.SuperWars;
import io.hotmail.com.jacob_vejvoda.SuperWars.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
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

public class GreenLantern extends Hero {
   Map<Player, ArrayList<Block>> constructList = new HashMap<>();

   public GreenLantern(SuperWars instance) {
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
         if (user.getHero().equals("GreenLantern") && game.getStarted) {
            Location l = player.getLocation();
            l.setY(l.getY() - 2.0);
            Block b = l.getBlock();
            if (b.getType().isAir()) {
               player.setAllowFlight(true);
            } else {
               player.setAllowFlight(false);
            }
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
         Player player = event.getPlayer();
         if (plugin.getGame(player) != null) {
            SuperWars.Game game = plugin.getGame(player);
            User user = game.getPlayerList.get(plugin.getIndex(player));
            if (user.getHero().equals("GreenLantern") && game.getStarted) {
               try {
                  ItemStack h = player.getInventory().getItemInMainHand();
                  if (h.getType().equals(Material.EMERALD_BLOCK) && h.getItemMeta().getDisplayName().equals("§aHardLight Blocks")) {
                     if (!user.isCooling() && event.getAction().equals(Action.RIGHT_CLICK_AIR) && player.isSneaking()) {
                        if (getTarget(player) != null) {
                           Entity attacked = getTarget(player);
                           if (attacked instanceof Player) {
                              Player p = (Player)attacked;
                              Block head = p.getEyeLocation().getBlock();
                              Block feet = p.getLocation().getBlock();
                              if (feet.getRelative(BlockFace.DOWN).getType().isAir()) {
                                 feet.getRelative(BlockFace.DOWN).setType(Material.EMERALD_BLOCK);
                                 this.setAir(feet.getRelative(BlockFace.DOWN), 6);
                              }

                              if (feet.getRelative(BlockFace.NORTH).getType().isAir()) {
                                 feet.getRelative(BlockFace.NORTH).setType(Material.EMERALD_BLOCK);
                                 this.setAir(feet.getRelative(BlockFace.NORTH), 6);
                              }

                              if (feet.getRelative(BlockFace.EAST).getType().isAir()) {
                                 feet.getRelative(BlockFace.EAST).setType(Material.EMERALD_BLOCK);
                                 this.setAir(feet.getRelative(BlockFace.EAST), 6);
                              }

                              if (feet.getRelative(BlockFace.SOUTH).getType().isAir()) {
                                 feet.getRelative(BlockFace.SOUTH).setType(Material.EMERALD_BLOCK);
                                 this.setAir(feet.getRelative(BlockFace.SOUTH), 6);
                              }

                              if (feet.getRelative(BlockFace.WEST).getType().isAir()) {
                                 feet.getRelative(BlockFace.WEST).setType(Material.EMERALD_BLOCK);
                                 this.setAir(feet.getRelative(BlockFace.WEST), 6);
                              }

                              if (head.getRelative(BlockFace.UP).getType().isAir()) {
                                 head.getRelative(BlockFace.UP).setType(Material.EMERALD_BLOCK);
                                 this.setAir(head.getRelative(BlockFace.UP), 6);
                              }

                              if (head.getRelative(BlockFace.NORTH).getType().isAir()) {
                                 head.getRelative(BlockFace.NORTH).setType(Material.EMERALD_BLOCK);
                                 this.setAir(head.getRelative(BlockFace.NORTH), 6);
                              }

                              if (head.getRelative(BlockFace.EAST).getType().isAir()) {
                                 head.getRelative(BlockFace.EAST).setType(Material.EMERALD_BLOCK);
                                 this.setAir(head.getRelative(BlockFace.EAST), 6);
                              }

                              if (head.getRelative(BlockFace.SOUTH).getType().isAir()) {
                                 head.getRelative(BlockFace.SOUTH).setType(Material.EMERALD_BLOCK);
                                 this.setAir(head.getRelative(BlockFace.SOUTH), 6);
                              }

                              if (head.getRelative(BlockFace.WEST).getType().isAir()) {
                                 head.getRelative(BlockFace.WEST).setType(Material.EMERALD_BLOCK);
                                 this.setAir(head.getRelative(BlockFace.WEST), 6);
                              }

                              user.setCooling(true);
                              this.startCoolTimer(player, "HardLight Encase", 20, 0);
                           }
                        }
                     } else if (event.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                        Block clickedlBlock = player.getTargetBlock(null, 200);
                        if (clickedlBlock.getType().isAir()) {
                           return;
                        }

                        Block b1 = clickedlBlock.getRelative(BlockFace.DOWN);
                        Block b2 = clickedlBlock.getRelative(BlockFace.EAST);
                        Block b3 = clickedlBlock.getRelative(BlockFace.NORTH);
                        Block b4 = clickedlBlock.getRelative(BlockFace.NORTH_EAST);
                        Block b5 = clickedlBlock.getRelative(BlockFace.NORTH_WEST);
                        Block b6 = clickedlBlock.getRelative(BlockFace.SOUTH);
                        Block b7 = clickedlBlock.getRelative(BlockFace.SOUTH_EAST);
                        Block b8 = clickedlBlock.getRelative(BlockFace.UP);
                        Block b9 = clickedlBlock.getRelative(BlockFace.WEST);
                        Block b10 = clickedlBlock.getRelative(BlockFace.SOUTH_WEST);
                        ArrayList<distanceBlock> theDistance = new ArrayList<>();
                        theDistance.add(new distanceBlock(b1.getLocation().distanceSquared(player.getLocation()), b1.getLocation()));
                        theDistance.add(new distanceBlock(b2.getLocation().distanceSquared(player.getLocation()), b2.getLocation()));
                        theDistance.add(new distanceBlock(b3.getLocation().distanceSquared(player.getLocation()), b3.getLocation()));
                        theDistance.add(new distanceBlock(b4.getLocation().distanceSquared(player.getLocation()), b4.getLocation()));
                        theDistance.add(new distanceBlock(b5.getLocation().distanceSquared(player.getLocation()), b5.getLocation()));
                        theDistance.add(new distanceBlock(b6.getLocation().distanceSquared(player.getLocation()), b6.getLocation()));
                        theDistance.add(new distanceBlock(b7.getLocation().distanceSquared(player.getLocation()), b7.getLocation()));
                        theDistance.add(new distanceBlock(b8.getLocation().distanceSquared(player.getLocation()), b8.getLocation()));
                        theDistance.add(new distanceBlock(b9.getLocation().distanceSquared(player.getLocation()), b9.getLocation()));
                        theDistance.add(new distanceBlock(b10.getLocation().distanceSquared(player.getLocation()), b10.getLocation()));
                        distanceBlock smallest = new distanceBlock(
                           clickedlBlock.getLocation().distanceSquared(player.getLocation()), clickedlBlock.getLocation()
                        );

                        for (distanceBlock newNum : theDistance) {
                           if (newNum.distance < smallest.distance && newNum.location.getBlock().getType().isAir()) {
                              smallest = newNum;
                           }
                        }

                        final Block EmBlock = smallest.location.getBlock();
                        EmBlock.setType(Material.EMERALD_BLOCK);
                        this.setAir(EmBlock, 30);
                        if (EmBlock != null) {
                           Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
                              @Override
                              public void run() {
                                 EmBlock.setType(Material.AIR);
                              }
                           }, 600L);
                        }
                     } else if (event.getAction().equals(Action.LEFT_CLICK_AIR) && player.isSneaking()) {
                        player.getInventory().setItemInMainHand(this.getSword());
                        player.updateInventory();
                     } else if (event.getAction().equals(Action.LEFT_CLICK_AIR) && !user.isCooling("throwBlock")) {
                        this.quickCool(player, "throwBlock", 5);
                        FallingBlock block = event.getPlayer()
                           .getWorld()
                           .spawnFallingBlock(event.getPlayer().getEyeLocation(), player.getInventory().getItemInMainHand().getType().createBlockData());
                        block.setVelocity(player.getLocation().getDirection().multiply(1.5));
                        this.entityCauseDamage(player, block, 4);
                     }
                  } else if (h.getType().equals(Material.DIAMOND_SWORD) && player.isSneaking() && h.getItemMeta().getDisplayName().equals("§aHardLight sword")) {
                     player.getInventory().setItemInMainHand(this.getBuild());
                     player.updateInventory();
                  } else if (player.getInventory().getItemInMainHand().getType().equals(Material.SLIME_BALL) && h.getItemMeta().getDisplayName().equals("§aGreen Light Beam")) {
                     if (event.getAction().equals(Action.RIGHT_CLICK_AIR) && !user.isCooling("shoot")) {
                        this.quickCool(player, "shoot", 5);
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
                              if (attacked instanceof LivingEntity) {
                                 ((LivingEntity)attacked).damage((int)Math.round(8.0));
                                 ((LivingEntity)attacked).addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 1), true);
                              }
                           }
                        }

                        for (int i = 1; i <= 50; i++) {
                           Location loc = new Location(player.getWorld(), px + i * x, py + i * z, pz + i * y);
                           plugin.displayParticles("SLIME", loc, 1.0, 3);
                           if (!loc.getBlock().getType().isAir()) {
                              i = 50;
                           }
                        }
                     }
                  } else if (player.getInventory().getItemInMainHand().getType().equals(Material.EMERALD) && h.getItemMeta().getDisplayName().equals("§aLevitate")) {
                     if (event.getAction().equals(Action.RIGHT_CLICK_AIR) || event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                        Vector v = player.getVelocity();
                        v = v.setY(1);
                        player.setVelocity(v);
                     } else if (event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                        Block feetx = event.getClickedBlock().getRelative(event.getBlockFace().getOppositeFace());
                        Location hl = feetx.getLocation();
                        hl.setY(hl.getY() + 1.0);
                        Block headx = hl.getBlock();
                        if (plugin.transBlocks.contains(headx.getType()) && plugin.transBlocks.contains(feetx.getType())) {
                           player.teleport(feetx.getLocation());
                        }
                     }
                  }
               } catch (Exception var25) {
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onBlockPlace(BlockPlaceEvent event) {
      Player player = event.getPlayer();
      if (plugin.getGame(player) != null) {
         SuperWars.Game game = plugin.getGame(player);
         User user = game.getPlayerList.get(plugin.getIndex(player));
         if (user.getHero().equals("GreenLantern") && game.getStarted) {
            try {
               ItemStack h = player.getInventory().getItemInMainHand();
               if (h.getType().equals(Material.EMERALD_BLOCK) && h.getItemMeta().getDisplayName().equals("§aHardLight Blocks")) {
                  player.getInventory().addItem(new ItemStack[]{h});
                  player.updateInventory();
                  this.setAir(event.getBlock(), 6);
               }
            } catch (Exception var6) {
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onFallingBlockLand(final EntityChangeBlockEvent event) {
      if (event.getEntity() instanceof FallingBlock && event.getBlock().getType().isAir()) {
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
            @Override
            public void run() {
               GreenLantern.this.setAir(event.getBlock(), 30);
            }
         }, 1L);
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

               if (user.getHero().equals("GreenLantern") && event.getCause() == DamageCause.FALL) {
                  Location l = player.getLocation();
                  l.setY(l.getY() - 1.0);
                  if (l.getBlock().getType().equals(Material.EMERALD_BLOCK)) {
                     event.setDamage(0.0);
                  } else {
                     event.setDamage(event.getDamage() / 4.0);
                  }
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
               if (aHero.equals("GreenLantern") && game.getStarted) {
                  if (attacker.getInventory().getItemInMainHand().getType().isAir()) {
                     event.setDamage(2.0);
                  } else if (attacker.getInventory().getItemInMainHand().getType().equals(Material.DIAMOND_SWORD)
                     && attacker.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§aHardLight sword")) {
                     event.setDamage(3.5);
                  }
               }
            }
         }
      } catch (Exception var6) {
      }
   }

   public ItemStack getBuild() {
      ItemStack unibeam = new ItemStack(Material.EMERALD_BLOCK);
      ItemMeta meta = unibeam.getItemMeta();
      meta.setDisplayName("§aHardLight Blocks");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§2Right click to build HardLight blocks");
      loreList.add("§2You can build at any distance");
      loreList.add("§2Left click to throw HardLight blocks");
      loreList.add("§2Sneak-Left click to make a HardLight sword");
      loreList.add("§2Sneak-Right click to encase");
      loreList.add("§2your target in HardLight blocks");
      meta.setLore(loreList);
      unibeam.setItemMeta(meta);
      return unibeam;
   }

   public ItemStack getFly() {
      ItemStack pulsars = new ItemStack(Material.SLIME_BALL);
      ItemMeta meta = pulsars.getItemMeta();
      meta.setDisplayName("§aGreen Light Beam");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§2Right click to shoot green light beam");
      meta.setLore(loreList);
      pulsars.setItemMeta(meta);
      return pulsars;
   }

   public ItemStack getBeam() {
      ItemStack fly = new ItemStack(Material.EMERALD);
      ItemMeta meta = fly.getItemMeta();
      meta.setDisplayName("§aLevitate");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§2Right click to to levitate");
      loreList.add("§2Left click to phase through walls");
      meta.setLore(loreList);
      fly.setItemMeta(meta);
      return fly;
   }

   public ItemStack getSword() {
      ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
      ItemMeta meta = sword.getItemMeta();
      meta.setDisplayName("§aHardLight sword");
      ArrayList<String> loreList = new ArrayList<>();
      loreList.add("§2Sneak-Left click to go back to HardLight blocks");
      meta.setLore(loreList);
      sword.setItemMeta(meta);
      sword.addUnsafeEnchantment(Enchantment.KNOCKBACK, 1);
      return sword;
   }

   public void addPotionEffects(Player player) {
      SuperWars.Game game = plugin.getGame(player);
      if (game.getStarted) {
         player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 220, 3), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 220, 1), true);
         player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 220, (int)(1.0 * plugin.getArmour())), true);
      }
   }
}
