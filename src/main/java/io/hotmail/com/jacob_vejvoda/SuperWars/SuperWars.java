package io.hotmail.com.jacob_vejvoda.SuperWars;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import io.hotmail.com.jacob_vejvoda.HeroPack1.Heroes.Galactus;
import io.hotmail.com.jacob_vejvoda.HeroPack1.Heroes.Groot;
import io.hotmail.com.jacob_vejvoda.HeroPack1.Heroes.IceMan;
import io.hotmail.com.jacob_vejvoda.HeroPack1.Heroes.Magneto;
import io.hotmail.com.jacob_vejvoda.HeroPack1.Heroes.ProfessorX;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.AquaMan;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.BatMan;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.CaptainAmerica;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Deadpool;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Flash;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.GreenLantern;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Hawkeye;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Hero;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Hulk;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.HumanTorch;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.IronMan;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Joker;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Loki;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.NightCrawler;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.ScarletWitch;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Shazam;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.SpiderMan;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Storm;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.SuperMan;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Thor;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Venom;
import io.hotmail.com.jacob_vejvoda.SuperWars.heroes.Wolverine;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import me.libraryaddict.disguise.DisguiseAPI;
import me.libraryaddict.disguise.disguisetypes.PlayerDisguise;
import net.milkbowl.vault.economy.Economy;
import net.minecraft.server.v1_9_R1.PacketPlayInClientCommand;
import net.minecraft.server.v1_9_R1.PacketPlayInClientCommand.EnumClientCommand;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.craftbukkit.v1_9_R1.entity.CraftPlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class SuperWars extends JavaPlugin implements Listener, PluginMessageListener {
   File saveYML = new File(this.getDataFolder(), "save.yml");
   YamlConfiguration saveFile = YamlConfiguration.loadConfiguration(this.saveYML);
   private CaptainAmerica CAClass;
   public SpiderMan SMClass;
   private Hulk HKClass;
   private Thor TRClass;
   private IronMan IMClass;
   private BatMan BMClass;
   private Wolverine WEClass;
   public GreenLantern GLClass;
   private AquaMan AMClass;
   private HumanTorch HTClass;
   private NightCrawler NCClass;
   private Hawkeye HEClass;
   private Storm STClass;
   private Joker JKClass;
   private SuperMan CKClass;
   private Flash FLClass;
   private Deadpool DPClass;
   private ScarletWitch SWClass;
   private Venom VClass;
   private Loki LClass;
   private Shazam SHClass;
   public ArrayList<SuperWars.Game> gameList = new ArrayList<>();
   HashMap<String, SuperWars.GameMaker> gameMakerMap = new HashMap<>();
   ArrayList<String> heroList = new ArrayList<>();
   public ArrayList<Integer> transBlocks = new ArrayList<>();
   public Economy eco;
   File langYML = new File(this.getDataFolder(), "language.yml");
   public YamlConfiguration langFile = YamlConfiguration.loadConfiguration(this.langYML);
   public ArrayList<String> climbHeros = new ArrayList<>();
   public ArrayList<String> restoringMaps = new ArrayList<>();
   HashMap<String, Integer> SPCount = new HashMap<>();
   HashMap<String, Boolean> SGStarted = new HashMap<>();
   public ArrayList<String> servers = null;
   public HashMap<Entity, BossBar> bossBars = new HashMap<>();

   public void onEnable() {
      this.CAClass = new CaptainAmerica(this);
      this.getServer().getPluginManager().registerEvents(this.CAClass, this);
      this.SMClass = new SpiderMan(this);
      this.getServer().getPluginManager().registerEvents(this.SMClass, this);
      this.HKClass = new Hulk(this);
      this.getServer().getPluginManager().registerEvents(this.HKClass, this);
      this.TRClass = new Thor(this);
      this.getServer().getPluginManager().registerEvents(this.TRClass, this);
      this.IMClass = new IronMan(this);
      this.getServer().getPluginManager().registerEvents(this.IMClass, this);
      this.BMClass = new BatMan(this);
      this.getServer().getPluginManager().registerEvents(this.BMClass, this);
      this.WEClass = new Wolverine(this);
      this.getServer().getPluginManager().registerEvents(this.WEClass, this);
      this.GLClass = new GreenLantern(this);
      this.getServer().getPluginManager().registerEvents(this.GLClass, this);
      this.AMClass = new AquaMan(this);
      this.getServer().getPluginManager().registerEvents(this.AMClass, this);
      this.HTClass = new HumanTorch(this);
      this.getServer().getPluginManager().registerEvents(this.HTClass, this);
      this.NCClass = new NightCrawler(this);
      this.getServer().getPluginManager().registerEvents(this.NCClass, this);
      this.HEClass = new Hawkeye(this);
      this.getServer().getPluginManager().registerEvents(this.HEClass, this);
      this.STClass = new Storm(this);
      this.getServer().getPluginManager().registerEvents(this.STClass, this);
      this.JKClass = new Joker(this);
      this.getServer().getPluginManager().registerEvents(this.JKClass, this);
      this.CKClass = new SuperMan(this);
      this.getServer().getPluginManager().registerEvents(this.CKClass, this);
      this.FLClass = new Flash(this);
      this.getServer().getPluginManager().registerEvents(this.FLClass, this);
      this.DPClass = new Deadpool(this);
      this.getServer().getPluginManager().registerEvents(this.DPClass, this);
      this.SWClass = new ScarletWitch(this);
      this.getServer().getPluginManager().registerEvents(this.SWClass, this);
      this.VClass = new Venom(this);
      this.getServer().getPluginManager().registerEvents(this.VClass, this);
      this.LClass = new Loki(this);
      this.getServer().getPluginManager().registerEvents(this.LClass, this);
      this.SHClass = new Shazam(this);
      this.getServer().getPluginManager().registerEvents(this.SHClass, this);
      this.getServer().getPluginManager().registerEvents(this, this);
      if (!new File(this.getDataFolder(), "config.yml").exists()) {
         this.saveDefaultConfig();
      }

      try {
         Metrics metrics = new Metrics(this);
         metrics.start();
      } catch (IOException var3) {
      }

      if (!new File(this.getDataFolder(), "language.yml").exists()) {
         this.saveDefaultLang();
      }

      if (!this.saveYML.exists()) {
         try {
            this.saveYML.createNewFile();
         } catch (IOException var2) {
            var2.printStackTrace();
         }
      }

      if (this.hasDedicatedMode()) {
         this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
         this.getServer().getMessenger().registerIncomingPluginChannel(this, "BungeeCord", this);
         this.getServers();
      }

      this.setupEconomy();
      this.defineTransBlocks();
      this.updateSigns();
      this.addHeros();
   }

   private boolean setupEconomy() {
      RegisteredServiceProvider<Economy> economyProvider = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (economyProvider != null) {
         this.eco = (Economy)economyProvider.getProvider();
      }

      return this.eco != null;
   }

   private void getServers() {
      ByteArrayDataOutput out = ByteStreams.newDataOutput();
      out.writeUTF("GetServers");
      this.getServer().sendPluginMessage(this, "BungeeCord", out.toByteArray());
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerJoin(PlayerJoinEvent e) {
      if (this.servers == null && this.hasDedicatedMode()) {
         this.getServers();
      }
   }

   public void onDisable() {
      for (Player player : this.getServer().getOnlinePlayers()) {
         if (this.getGame(player) != null) {
            this.leaveGame(player, true);
         }
      }
   }

   public void reloadLang() {
      if (this.langYML == null) {
         this.langYML = new File(this.getDataFolder(), "language.yml");
      }

      this.langFile = YamlConfiguration.loadConfiguration(this.langYML);
      InputStream defConfigStream = this.getResource("saves.yml");
      if (defConfigStream != null) {
         YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(defConfigStream);
         this.langFile.setDefaults(defConfig);
      }
   }

   public void saveDefaultLang() {
      if (this.langYML == null) {
         this.langYML = new File(this.getDataFolder(), "language.yml");
      }

      if (!this.langYML.exists()) {
         this.saveResource("language.yml", false);
      }
   }

   private void saveSaveFile() {
      try {
         this.saveFile.save(this.saveYML);
      } catch (IOException var2) {
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerQuit(PlayerQuitEvent event) {
      if (this.getGame(event.getPlayer()) != null) {
         this.leaveGame(event.getPlayer(), true);
      }
   }

   public void openHeroMenu(Player p) {
      Inventory inv = this.getServer().createInventory(p, 27, this.langFile.getString("classMenuTitle").replace("&", "§"));
      ArrayList<String> sList = (ArrayList<String>)this.getConfig().getList("enabledHeroes");
      int index = 0;
      if (sList.contains("CaptainAmerica") && p.hasPermission("superwars.CaptainAmerica.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.LEATHER_HELMET.getId()), "§7CaptainAmerica", 1, this.getHeroInfo("CA"));
         this.dye(s, Color.BLUE);
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("SpiderMan") && p.hasPermission("superwars.SpiderMan.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.WEB.getId()), "§7SpiderMan", 1, this.getHeroInfo("SM"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Thor") && p.hasPermission("superwars.Thor.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.IRON_AXE.getId()), "§7Thor", 1, this.getHeroInfo("TH"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Hulk") && p.hasPermission("superwars.Hulk.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.SLIME_BALL.getId()), "§7Hulk", 1, this.getHeroInfo("HK"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("IronMan") && p.hasPermission("superwars.IronMan.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.LEATHER_HELMET.getId()), "§7IronMan", 1, this.getHeroInfo("IM"));
         this.dye(s, Color.YELLOW);
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("BatMan") && p.hasPermission("superwars.BatMan.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.INK_SACK.getId()), "§7BatMan", 1, this.getHeroInfo("BM"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Wolverine") && p.hasPermission("superwars.Wolverine.hero")) {
         ItemStack s = this.getItem("101", "§7Wolverine", 1, this.getHeroInfo("WV"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("GreenLantern") && p.hasPermission("superwars.GreenLantern.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.EMERALD_BLOCK.getId()), "§7GreenLantern", 1, this.getHeroInfo("GL"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("AquaMan") && p.hasPermission("superwars.AquaMan.hero")) {
         ItemStack s = this.getItem("351:4", "§7AquaMan", 1, this.getHeroInfo("AM"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("HumanTorch") && p.hasPermission("superwars.HumanTorch.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.BLAZE_POWDER.getId()), "§7HumanTorch", 1, this.getHeroInfo("HT"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("NightCrawler") && p.hasPermission("superwars.NightCrawler.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.ENDER_PEARL.getId()), "§7NightCrawler", 1, this.getHeroInfo("NC"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Hawkeye") && p.hasPermission("superwars.Hawkeye.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.BOW.getId()), "§7Hawkeye", 1, this.getHeroInfo("HE"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Storm") && p.hasPermission("superwars.Storm.hero")) {
         ItemStack s = this.getItem("351:15", "§7Storm", 1, this.getHeroInfo("S"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Joker") && p.hasPermission("superwars.Joker.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.YELLOW_FLOWER.getId()), "§7Joker", 1, this.getHeroInfo("J"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("SuperMan") && p.hasPermission("superwars.SuperMan.hero")) {
         ItemStack s = this.getItem(String.valueOf(Material.LEATHER_CHESTPLATE.getId()), "§7SuperMan", 1, this.getHeroInfo("SUM"));
         this.dye(s, Color.RED);
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Flash") && p.hasPermission("superwars.Flash.hero")) {
         ItemStack s = this.getItem("175", "§7Flash", 1, this.getHeroInfo("FL"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Deadpool") && p.hasPermission("superwars.Deadpool.hero")) {
         ItemStack s = this.getItem("383:96", "§7Deadpool", 1, this.getHeroInfo("DP"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("ScarletWitch") && p.hasPermission("superwars.ScarletWitch.hero")) {
         ItemStack s = this.getItem("351:1", "§7ScarletWitch", 1, this.getHeroInfo("SW"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Venom") && p.hasPermission("superwars.Venom.hero")) {
         ItemStack s = this.getItem("397:1", "§7Venom", 1, this.getHeroInfo("V"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Loki") && p.hasPermission("superwars.Loki.hero")) {
         ItemStack s = this.getItem("369", "§7Loki", 1, this.getHeroInfo("L"));
         inv.setItem(index, s);
         index++;
      }

      if (sList.contains("Shazam") && p.hasPermission("superwars.Shazam.hero")) {
         ItemStack s = this.getItem("384", "§fShazam", 1, this.getHeroInfo("SH"));
         inv.setItem(index, s);
         index++;
      }

      if (this.hasPack1() && sList.contains("Galactus") && p.hasPermission("superwars.Galactus.hero")) {
         ItemStack s = this.getItem("121", "§7Galactus", 1, this.getHeroInfo("GS"));
         inv.setItem(index, s);
         index++;
      }

      if (this.hasPack1() && sList.contains("Groot") && p.hasPermission("superwars.Groot.hero")) {
         ItemStack s = this.getItem("17", "§7Groot", 1, this.getHeroInfo("GT"));
         inv.setItem(index, s);
         index++;
      }

      if (this.hasPack1() && sList.contains("Magneto") && p.hasPermission("superwars.Magneto.hero")) {
         ItemStack s = this.getItem("265", "§7Magneto", 1, this.getHeroInfo("MG"));
         inv.setItem(index, s);
         index++;
      }

      if (this.hasPack1() && sList.contains("IceMan") && p.hasPermission("superwars.IceMan.hero")) {
         ItemStack s = this.getItem("79", "§7IceMan", 1, this.getHeroInfo("IM"));
         inv.setItem(index, s);
         index++;
      }

      if (this.hasPack1() && sList.contains("ProfessorX") && p.hasPermission("superwars.ProfessorX.hero")) {
         ItemStack s = this.getItem("76", "§7Professor X", 1, this.getHeroInfo("PX"));
         inv.setItem(index, s);
         index++;
      }

      p.openInventory(inv);
   }

   private ArrayList<String> getHeroInfo(String type) {
      ArrayList<String> list = new ArrayList<>();

      for (String s : (ArrayList)this.langFile.getList(type + "Info")) {
         list.add(s.replace("&", "§"));
      }

      return list;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerClick(InventoryClickEvent e) {
      String name = e.getInventory().getName();
      Player p = (Player)e.getWhoClicked();

      try {
         String n = e.getCurrentItem().getItemMeta().getDisplayName();
         if (name.equals(this.langFile.getString("classMenuTitle").replace("&", "§"))) {
            e.setCancelled(true);
            if (n.equals("§7CaptainAmerica")) {
               this.makeHero(p, "CaptainAmerica");
            } else if (n.equals("§7SpiderMan")) {
               this.makeHero(p, "SpiderMan");
            } else if (n.equals("§7Thor")) {
               this.makeHero(p, "Thor");
            } else if (n.equals("§7Hulk")) {
               this.makeHero(p, "Hulk");
            } else if (n.equals("§7IronMan")) {
               this.makeHero(p, "IronMan");
            } else if (n.equals("§7BatMan")) {
               this.makeHero(p, "BatMan");
            } else if (n.equals("§7Wolverine")) {
               this.makeHero(p, "Wolverine");
            } else if (n.equals("§7GreenLantern")) {
               this.makeHero(p, "GreenLantern");
            } else if (n.equals("§7AquaMan")) {
               this.makeHero(p, "AquaMan");
            } else if (n.equals("§7HumanTorch")) {
               this.makeHero(p, "HumanTorch");
            } else if (n.equals("§7NightCrawler")) {
               this.makeHero(p, "NightCrawler");
            } else if (n.equals("§7Hawkeye")) {
               this.makeHero(p, "Hawkeye");
            } else if (n.equals("§7Storm")) {
               this.makeHero(p, "Storm");
            } else if (n.equals("§7Joker")) {
               this.makeHero(p, "Joker");
            } else if (n.equals("§7SuperMan")) {
               this.makeHero(p, "SuperMan");
            } else if (n.equals("§7Flash")) {
               this.makeHero(p, "Flash");
            } else if (n.equals("§7Deadpool")) {
               this.makeHero(p, "Deadpool");
            } else if (n.equals("§7ScarletWitch")) {
               this.makeHero(p, "ScarletWitch");
            } else if (n.equals("§7Venom")) {
               this.makeHero(p, "Venom");
            } else if (n.equals("§7Loki")) {
               this.makeHero(p, "Loki");
            } else if (n.equals("§fShazam")) {
               this.makeHero(p, "Shazam");
            } else if (this.hasPack1() && n.equals("§7Galactus")) {
               this.makeHero(p, "Galactus");
            } else if (this.hasPack1() && n.equals("§7Groot")) {
               this.makeHero(p, "Groot");
            } else if (this.hasPack1() && n.equals("§7Magneto")) {
               this.makeHero(p, "Magneto");
            } else if (this.hasPack1() && n.equals("§7IceMan")) {
               this.makeHero(p, "IceMan");
            } else if (this.hasPack1() && n.equals("§7Professor X")) {
               this.makeHero(p, "Professor X");
            }

            p.closeInventory();
         }
      } catch (Exception var5) {
      }
   }

   private void giveLobbyItems(final Player p) {
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable() {
         @Override
         public void run() {
            ItemStack h = SuperWars.this.getItem(String.valueOf(Material.SLIME_BALL.getId()), "§2Change Hero", 1, null);
            p.getInventory().addItem(new ItemStack[]{h});
            ItemStack s = SuperWars.this.getItem(String.valueOf(Material.MAGMA_CREAM.getId()), "§cLeave Game", 1, null);
            p.getInventory().addItem(new ItemStack[]{s});
         }
      }, 5L);
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerInteract(PlayerInteractEvent event) {
      Player player = event.getPlayer();
      if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK)
         && (event.getClickedBlock().getType().equals(Material.SIGN_POST) || event.getClickedBlock().getType().equals(Material.WALL_SIGN))) {
         Sign sign = (Sign)event.getClickedBlock().getState();
         String[] text = sign.getLines();
         if (text[0].equals("§l§nSuperWars")) {
            try {
               String gameName = text[2];
               if (this.hasDedicatedMode()) {
                  ByteArrayDataOutput out = ByteStreams.newDataOutput();
                  out.writeUTF("Connect");
                  out.writeUTF(gameName);
                  player.sendPluginMessage(this, "BungeeCord", out.toByteArray());
                  return;
               }

               if (this.saveFile.getString("gameInfo." + gameName) != null) {
                  this.joinGame(player, gameName);
                  return;
               }
            } catch (Exception var7) {
            }

            if (this.langFile.getString("gameNotFound") != null) {
               player.sendMessage(this.langFile.getString("gameNotFound").replace("&", "§"));
            }

            return;
         }

         if (this.heroList.contains(text[1])) {
            if (player.hasPermission("superwars." + text[1] + ".hero")) {
               if (this.getGame(player) != null) {
                  this.makeHero(player, text[1]);
               }
            } else if (this.langFile.getString("noHeroPerms") != null) {
               player.sendMessage(this.langFile.getString("noHeroPerms").replace("&", "§").replace("<hero>", text[1]));
            }
         }
      }

      if (this.getGame(player) != null) {
         try {
            if (player.getItemInHand().getItemMeta().getDisplayName().equals("§2Change Hero")) {
               this.openHeroMenu(player);
            } else if (player.getItemInHand().getItemMeta().getDisplayName().equals("§cLeave Game")) {
               this.leaveGame(player, true);
            }
         } catch (Exception var8) {
         }

         if (player.getItemInHand() != null
            && (
               player.getItemInHand().getType().equals(Material.FISHING_ROD)
                  || player.getItemInHand().getType().equals(Material.IRON_AXE)
                  || player.getItemInHand().getType().equals(Material.IRON_SWORD)
            )) {
            player.getItemInHand().setDurability((short)0);
         }
      }
   }

   public void makeHero(Player player, String hero) {
      if (this.langFile.getString("switchHero") != null) {
         player.sendMessage(this.langFile.getString("switchHero").replace("&", "§").replace("<hero>", hero));
      }

      SuperWars.Game gm = this.getGame(player);

      for (User usr : (ArrayList)gm.getPlayerList.clone()) {
         if (usr.getPlayer().equals(player)) {
            User u = gm.getPlayerList.get(this.getIndex(player));
            u.setHero(hero);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onBlockBreak(BlockBreakEvent event) {
      if (this.getGame(event.getPlayer()) != null) {
         Player player = event.getPlayer();
         SuperWars.Game game = this.getGame(player);
         if (!game.getStarted) {
            event.setCancelled(true);
            if (this.langFile.getString("noBlockBreak") != null) {
               player.sendMessage(this.langFile.getString("noBlockBreak").replace("&", "§"));
            }
         } else {
            event.getBlock().getDrops().clear();
         }
      } else if (event.getBlock().getType().equals(Material.SIGN_POST) || event.getBlock().getType().equals(Material.WALL_SIGN)) {
         Location signLoc = event.getBlock().getLocation();
         this.removeSign(signLoc);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onBlockPlace(BlockPlaceEvent event) {
      try {
         if (this.getGame(event.getPlayer()) != null) {
            SuperWars.Game game = this.getGame(event.getPlayer());
            if (event.getPlayer().getItemInHand().getItemMeta().getDisplayName() != null && game.getStarted) {
               return;
            }

            event.setCancelled(true);
            if (this.langFile.getString("noBlockBuild") != null) {
               event.getPlayer().sendMessage(this.langFile.getString("noBlockBuild").replace("&", "§"));
            }

            event.getPlayer().updateInventory();
         }
      } catch (Exception var3) {
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerPickupItem(PlayerPickupItemEvent event) {
      Player player = event.getPlayer();
      if (this.getGame(player) != null) {
         try {
            if (event.getItem().getItemStack().getItemMeta().getDisplayName() == null) {
               event.setCancelled(true);
            }
         } catch (Exception var4) {
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerDie(PlayerDeathEvent event) {
      Player p = event.getEntity();
      if (this.getGame(p) != null) {
         event.getDrops().clear();
         this.respawn(p);
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerRespawn(PlayerRespawnEvent event) {
      final Player player = event.getPlayer();
      if (this.getGame(player) != null) {
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable() {
            @Override
            public void run() {
               if (SuperWars.this.langFile.getString("death") != null) {
                  player.sendMessage(SuperWars.this.langFile.getString("death").replace("&", "§"));
               }

               SuperWars.this.checkLives(player);
            }
         }, 2L);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEntityDamage(EntityDamageEvent event) {
      if (event.getEntity() instanceof Player) {
         Player player = (Player)event.getEntity();
         if (this.getGame(player) != null) {
            if (player.getInventory().getHelmet() != null) {
               player.getInventory().getHelmet().setDurability((short)0);
            }

            if (player.getInventory().getChestplate() != null) {
               player.getInventory().getChestplate().setDurability((short)0);
            }

            if (player.getInventory().getLeggings() != null) {
               player.getInventory().getLeggings().setDurability((short)0);
            }

            if (player.getInventory().getBoots() != null) {
               player.getInventory().getBoots().setDurability((short)0);
            }

            if (!this.getGame(player).getStarted && player.getHealth() < 1.0) {
               event.setCancelled(true);
               if (this.langFile.getString("death") != null) {
                  player.sendMessage(this.langFile.getString("death").replace("&", "§"));
               }

               this.checkLives(player);
            }
         }
      }
   }

   public void checkLives(Player player) {
      try {
         SuperWars.Game game = this.getGame(player);
         User usr = game.getPlayerList.get(this.getIndex(player));
         int newLives = usr.getLives() - 1;
         if (newLives >= 1) {
            usr.setLives(newLives);
            if (this.langFile.getString("livesLeft") != null) {
               player.sendMessage(this.langFile.getString("livesLeft").replace("&", "§").replace("<lives>", String.valueOf(newLives)));
            }

            player.setHealth(player.getMaxHealth());
            player.setFoodLevel(20);
            this.tpToGame(usr.getPlayer(), game.getGameName);
            this.giveItems(usr.getPlayer(), usr.getHero(), true, 1);
         } else {
            this.leaveGame(player, false);

            for (User u : game.getPlayerList) {
               if (this.langFile.getString("playerEliminated") != null) {
                  u.getPlayer().sendMessage(this.langFile.getString("playerEliminated").replace("&", "§").replace("<player>", player.getDisplayName()));
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   public void joinGame(Player player, String game) {
      game = game.trim();
      if (this.findGame(game) == null) {
         if (this.restoringMaps.contains(game)) {
            String msg = this.langFile.getString("gameRegening").replace("&", "§");
            player.sendMessage(msg);
            return;
         }

         int lives = this.saveFile.getInt("gameInfo." + game + ".startLives");
         if (this.langFile.getString("createGame") != null) {
            player.sendMessage(this.langFile.getString("createGame").replace("&", "§"));
         }

         SuperWars.Game gm = new SuperWars.Game(game, lives, true);
         this.gameList.add(gm);
      }

      SuperWars.Game checkGame = this.findGame(game);
      if (checkGame.getGameName.equals(game)) {
         if (checkGame.getPlayerList.size() >= 1) {
            for (User user : checkGame.getPlayerList) {
               if (user.getPlayer().equals(player)) {
                  if (this.langFile.getString("alreadyInGame") != null) {
                     player.sendMessage(this.langFile.getString("alreadyInGame").replace("&", "§").replace("<game>", game));
                  }

                  return;
               }
            }
         }

         if (!checkGame.getStarted) {
            if (checkGame.getPlayerList.size() < this.getConfig().getInt("maxPlayers")) {
               PreviousStuff ps = new PreviousStuff(
                  player.getLocation(),
                  player.getInventory().getContents(),
                  player.getInventory().getArmorContents(),
                  player.getHealth(),
                  player.getFoodLevel(),
                  player.getExp(),
                  player.getLevel(),
                  player.getGameMode()
               );
               User newUser = new User(player, ps, this.getConfig().getString("defaultHero"), checkGame.getStartLives);
               checkGame.addPlayer(newUser);
               Location lobbyLoc = this.getLocation("gameInfo." + checkGame.getGameName + ".lobbyLock", this.saveFile);
               player.teleport(lobbyLoc);

               for (PotionEffect effect : player.getActivePotionEffects()) {
                  player.removePotionEffect(effect.getType());
               }

               player.setGameMode(GameMode.SURVIVAL);
               player.getInventory().clear();
               player.getInventory().setHelmet(null);
               player.getInventory().setChestplate(null);
               player.getInventory().setLeggings(null);
               player.getInventory().setBoots(null);
               player.updateInventory();
               if (this.getConfig().getBoolean("enableMenu")) {
                  this.openHeroMenu(player);
               }

               this.giveLobbyItems(player);
               if (checkGame.getTimeElapsed == 0) {
                  this.startGameTimer(game);
               }

               for (User userx : checkGame.getPlayerList) {
                  if (this.langFile.getString("playerJoin") != null) {
                     userx.getPlayer().sendMessage(this.langFile.getString("playerJoin").replace("&", "§").replace("<player>", player.getDisplayName()));
                  }
               }
            } else {
               player.sendMessage(this.langFile.getString("gameFull").replace("&", "§").replace("<game>", game));
            }
         }
      } else if (this.langFile.getString("gameNameNotFound") != null) {
         player.sendMessage(this.langFile.getString("gameNameNotFound").replace("&", "§").replace("<game>", game));
      }
   }

   public void leaveGame(Player player, boolean showMsg) {
      try {
         User rUser = null;
         SuperWars.Game g = null;

         for (SuperWars.Game checkGame : (ArrayList)this.gameList.clone()) {
            if (checkGame.getPlayerList.size() >= 1) {
               for (User user : checkGame.getPlayerList) {
                  if (user.getPlayer().equals(player)) {
                     rUser = user;
                     g = checkGame;
                     break;
                  }
               }
            }
         }

         if (g.getMapBackUp == null && !g.getGameName.contains("#NOTGAME#")) {
            if (!g.getWantToLeaveList.contains(player)) {
               g.setWantsToLeave(player);
            }
         } else {
            for (User user2 : g.getPlayerList) {
               if (showMsg && this.langFile.getString("playerLeave") != null) {
                  user2.getPlayer().sendMessage(this.langFile.getString("playerLeave").replace("&", "§").replace("<player>", player.getDisplayName()));
               }
            }

            try {
               if (this.getConfig().getBoolean("enableBossBar")) {
                  this.clearBossBar(player);
               }
            } catch (Exception var16) {
            }

            for (PotionEffect effect : player.getActivePotionEffects()) {
               player.removePotionEffect(effect.getType());
            }

            player.eject();
            new Hero(this);
            Entity cart = Hero.getCart(player);
            if (cart != null) {
               cart.eject();
               cart.remove();
            }

            try {
               PreviousStuff pe = rUser.getPreviousStuff();
               Location preLock = pe.getLocation;
               int preFood = pe.getFood;
               double preHealth = pe.getHealth;
               float preXP = pe.getXP;
               int preLvl = pe.getLevel;
               ItemStack[] preInv = pe.getInventory;
               ItemStack[] preAmour = pe.getArmour;
               player.setFallDistance(0.0F);
               player.teleport(preLock);
               player.setVelocity(new Vector(0, 0, 0));
               player.setFoodLevel(preFood);
               player.setFireTicks(0);
               player.setLevel(preLvl);
               player.setExp(preXP);
               player.setHealth(preHealth);
               player.getInventory().clear();
               player.getInventory().setContents(preInv);
               player.getInventory().setArmorContents(preAmour);
               player.updateInventory();
               player.setGameMode(pe.getGameMode);
               this.resetSkin(player);
            } catch (Exception var15) {
            }

            g.getPlayerList.remove(rUser);
            player.setAllowFlight(false);
         }
      } catch (Exception var17) {
         var17.printStackTrace();
         if (this.langFile.getString("notInGame") != null) {
            player.sendMessage(this.langFile.getString("notInGame").replace("&", "§"));
         }
      }
   }

   public void clearBossBar(Player player) {
      for (Entry<Entity, BossBar> hm : this.bossBars.entrySet()) {
         if (hm.getValue().getPlayers().contains(player)) {
            hm.getValue().removePlayer(player);
         }
      }

      if (this.bossBars.containsKey(player)) {
         this.bossBars.remove(player);
      }
   }

   public SuperWars.Game findGame(String gameSearchName) {
      for (SuperWars.Game game : (ArrayList)this.gameList.clone()) {
         if (game.getGameName != null && game.getGameName.equals(gameSearchName)) {
            return game;
         }
      }

      return null;
   }

   public void startGameTimer(final String gameName) {
      if (this.gameList != null) {
         for (SuperWars.Game checkGame : (ArrayList)this.gameList.clone()) {
            if (checkGame.getGameName.equals(gameName)) {
               if (checkGame.getPlayerList.size() <= 0) {
                  this.stopGame(gameName);
               } else if (checkGame.getPlayerList.size() <= 1 && checkGame.getStarted) {
                  this.stopGame(gameName);
               }

               int realGameTime = this.saveFile.getInt("gameInfo." + checkGame.getGameName + ".gameTime");
               int realLobbyTime = this.saveFile.getInt("gameInfo." + checkGame.getGameName + ".lobbyTime");
               int timeElapsed = checkGame.getTimeElapsed;
               if (timeElapsed == realLobbyTime && !checkGame.getStarted) {
                  this.startGame(gameName);
               } else if (timeElapsed >= realGameTime && checkGame.getStarted) {
                  this.stopGame(gameName);
               }

               if (!checkGame.getStarted) {
                  for (User user : checkGame.getPlayerList) {
                     Player player = user.getPlayer();
                     player.setHealth(player.getMaxHealth());
                     player.setFoodLevel(20);
                     if (this.langFile.getString("timeStart") != null) {
                        if (timeElapsed == realLobbyTime - 10) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "10"));
                        } else if (timeElapsed == realLobbyTime - 9) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "9"));
                        } else if (timeElapsed == realLobbyTime - 8) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "8"));
                        } else if (timeElapsed == realLobbyTime - 7) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "7"));
                        } else if (timeElapsed == realLobbyTime - 6) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "6"));
                        } else if (timeElapsed == realLobbyTime - 5) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "5"));
                        } else if (timeElapsed == realLobbyTime - 4) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "4"));
                        } else if (timeElapsed == realLobbyTime - 3) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "3"));
                        } else if (timeElapsed == realLobbyTime - 2) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "2"));
                        } else if (timeElapsed == realLobbyTime - 1) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", "1"));
                        } else if (timeElapsed == realLobbyTime / 2) {
                           player.sendMessage(this.langFile.getString("timeStart").replace("&", "§").replace("<time>", String.valueOf(realLobbyTime / 2)));
                        }
                     }

                     int timeLeft = realLobbyTime - timeElapsed;
                     player.setLevel(timeLeft);
                     float time = (float)realLobbyTime - timeElapsed;
                     float maxTime = realLobbyTime;
                     float setTime = time * 100.0F / maxTime;
                     setTime /= 100.0F;
                     player.setExp(setTime);
                  }
               } else if (checkGame.getStarted) {
                  for (User user : checkGame.getPlayerList) {
                     Player player = user.getPlayer();
                     if (this.langFile.getString("timeEnd") != null) {
                        if (timeElapsed == realGameTime - 60) {
                           player.sendMessage(this.langFile.getString("timeEnd").replace("&", "§").replace("<time>", "60"));
                        } else if (timeElapsed == realGameTime - 30) {
                           player.sendMessage(this.langFile.getString("timeEnd").replace("&", "§").replace("<time>", "30"));
                        } else if (timeElapsed == realGameTime - 10) {
                           player.sendMessage(this.langFile.getString("timeEnd").replace("&", "§").replace("<time>", "10"));
                        }
                     }

                     int timeLeft = realGameTime - timeElapsed;
                     player.setLevel(timeLeft);
                     float time = (float)realGameTime - timeElapsed;
                     float maxTime = realGameTime;
                     float setTime = time * 100.0F / maxTime;
                     setTime /= 100.0F;
                     player.setExp(setTime);
                  }
               }

               timeElapsed++;

               try {
                  checkGame.setTime(timeElapsed);
                  Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable() {
                     @Override
                     public void run() {
                        SuperWars.this.startGameTimer(gameName);
                     }
                  }, 20L);
               } catch (Exception var15) {
                  System.out.println("startGameTimer: " + var15);
               }
            }
         }
      }
   }

   public void startGame(String gameName) {
      for (SuperWars.Game checkGame : this.gameList) {
         if (checkGame.getGameName.equals(gameName)) {
            if (checkGame.getMapBackUp != null) {
               if (checkGame.getPlayerList.size() > 1) {
                  checkGame.setStarted(true);

                  for (User user : checkGame.getPlayerList) {
                     this.tpToGame(user.getPlayer(), gameName);
                     this.giveItems(user.getPlayer(), user.getHero(), true, checkGame.getPlayerList.indexOf(user) * 10);
                     if (this.langFile.getString("gameStart") != null) {
                        user.getPlayer().sendMessage(this.langFile.getString("gameStart").replace("&", "§").replace("<game>", gameName));
                     }
                  }

                  return;
               }
            } else {
               for (User u : checkGame.getPlayerList) {
                  u.getPlayer().sendMessage("§cGame can't start because the map is not backed up!");
               }
            }
         }
      }

      this.stopGame(gameName);
   }

   public void disguise(LivingEntity player, String hero) {
      PlayerDisguise pDisguise;
      if (this.getConfig().getBoolean("useHeroNames")) {
         pDisguise = new PlayerDisguise(hero);
         pDisguise.setSkin(this.getConfig().getString("heroDisguises." + hero));
      } else {
         pDisguise = new PlayerDisguise(this.getConfig().getString("heroDisguises." + hero));
      }

      DisguiseAPI.disguiseToAll(player, pDisguise);
   }

   public void resetSkin(Player p) {
      if (this.getConfig().getBoolean("useHeroDisguises")) {
         DisguiseAPI.undisguiseToAll(p);
      }
   }

   public void giveItems(final Player player, final String hero, boolean replace, int time) {
      if (time >= 0) {
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable() {
            @Override
            public void run() {
               try {
                  if (SuperWars.this.getConfig().getBoolean("useHeroDisguises")) {
                     SuperWars.this.disguise(player, hero);
                  }
               } catch (Exception var2) {
               }
            }
         }, time);
      }

      if (replace) {
         player.getInventory().clear();
         player.getInventory().setHelmet(null);
         player.getInventory().setChestplate(null);
         player.getInventory().setLeggings(null);
         player.getInventory().setBoots(null);
      }

      ItemStack compass = new ItemStack(Material.COMPASS);
      ItemMeta meta = compass.getItemMeta();
      meta.setDisplayName("Player Target");
      compass.setItemMeta(meta);
      ItemStack helm = new ItemStack(Material.LEATHER_HELMET);
      ItemStack ches = new ItemStack(Material.LEATHER_CHESTPLATE);
      ItemStack pant = new ItemStack(Material.LEATHER_LEGGINGS);
      ItemStack boot = new ItemStack(Material.LEATHER_BOOTS);
      if (hero.equals("CaptainAmerica")) {
         player.getInventory().addItem(new ItemStack[]{this.CAClass.getGun()});
         player.getInventory().addItem(new ItemStack[]{this.CAClass.getShield()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color capBlue = Color.fromRGB(0, 100, 255);
         this.dye(helm, capBlue);
         this.dye(ches, capBlue);
         this.dye(pant, capBlue);
         this.dye(boot, capBlue);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(6.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(6.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(6.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(6.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("SpiderMan")) {
         player.getInventory().addItem(new ItemStack[]{this.SMClass.getWeb()});
         player.getInventory().addItem(new ItemStack[]{this.SMClass.getString()});
         player.getInventory().addItem(new ItemStack[]{compass});
         this.climbHeros.add("SpiderMan");
         Color spideyRed = Color.fromRGB(255, 10, 0);
         Color spideyBlue = Color.fromRGB(0, 50, 255);
         this.dye(helm, spideyRed);
         this.dye(ches, spideyRed);
         this.dye(pant, spideyBlue);
         this.dye(boot, spideyRed);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Hulk")) {
         player.setAllowFlight(true);
         player.getInventory().addItem(new ItemStack[]{compass});
         Color hulkGreen = Color.fromRGB(0, 255, 50);
         Color pantsPurp = Color.fromRGB(200, 0, 255);
         this.dye(ches, hulkGreen);
         this.dye(pant, pantsPurp);
         this.dye(boot, hulkGreen);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         ItemStack hat = new ItemStack(Material.SKULL, 1, (short)2);
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(hat);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Thor")) {
         player.getInventory().addItem(new ItemStack[]{this.TRClass.getHammer()});
         player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.GOLDEN_APPLE, 1)});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color thorGrey = Color.fromRGB(150, 150, 150);
         this.dye(helm, thorGrey);
         this.dye(ches, thorGrey);
         this.dye(pant, thorGrey);
         this.dye(boot, thorGrey);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("IronMan")) {
         player.getInventory().addItem(new ItemStack[]{this.IMClass.getUnibeam()});
         player.getInventory().addItem(new ItemStack[]{this.IMClass.getPulsars()});
         player.getInventory().addItem(new ItemStack[]{this.IMClass.getFlight()});
         player.getInventory().addItem(new ItemStack[]{this.IMClass.getMissiles()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color ironYellow = Color.fromRGB(255, 255, 0);
         Color ironRed = Color.fromRGB(255, 10, 0);
         this.dye(helm, ironYellow);
         this.dye(ches, ironRed);
         this.dye(pant, ironYellow);
         this.dye(boot, ironRed);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(7.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(7.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(7.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(7.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("BatMan")) {
         player.getInventory().addItem(new ItemStack[]{this.BMClass.getBatarang()});
         player.getInventory().addItem(new ItemStack[]{this.BMClass.getGG()});
         player.getInventory().addItem(new ItemStack[]{this.BMClass.getTransmiter()});
         player.getInventory().addItem(new ItemStack[]{this.BMClass.getGlider()});
         player.getInventory().addItem(new ItemStack[]{this.BMClass.getGrenade(7)});
         player.getInventory().addItem(new ItemStack[]{this.BMClass.getFlashBang(10)});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color batBlack = Color.fromRGB(0, 0, 0);
         this.dye(helm, batBlack);
         this.dye(ches, batBlack);
         this.dye(pant, batBlack);
         this.dye(boot, batBlack);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Wolverine")) {
         player.getInventory().addItem(new ItemStack[]{this.WEClass.getClaws()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color wolvYellow = Color.fromRGB(255, 255, 0);
         Color wolvBlack = Color.fromRGB(0, 0, 25);
         this.dye(helm, wolvYellow);
         this.dye(ches, wolvYellow);
         this.dye(pant, wolvBlack);
         this.dye(boot, wolvBlack);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(8.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("GreenLantern")) {
         player.getInventory().addItem(new ItemStack[]{this.GLClass.getBuild()});
         player.getInventory().addItem(new ItemStack[]{this.GLClass.getFly()});
         player.getInventory().addItem(new ItemStack[]{this.GLClass.getBeam()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color greenGreen = Color.fromRGB(0, 255, 0);
         Color greenBlack = Color.fromRGB(0, 0, 0);
         this.dye(helm, greenGreen);
         this.dye(ches, greenGreen);
         this.dye(pant, greenBlack);
         this.dye(boot, greenBlack);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("AquaMan")) {
         player.getInventory().addItem(new ItemStack[]{AquaMan.getTrident()});
         player.getInventory().addItem(new ItemStack[]{AquaMan.getWater()});
         player.getInventory().addItem(new ItemStack[]{AquaMan.getFish()});
         player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.WATER, 10)});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color aquaYellow = Color.fromRGB(200, 180, 0);
         Color aquaGreen = Color.fromRGB(0, 30, 80);
         this.dye(ches, aquaYellow);
         this.dye(pant, aquaGreen);
         this.dye(boot, aquaGreen);
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("HumanTorch")) {
         player.getInventory().addItem(new ItemStack[]{this.HTClass.getFire()});
         player.getInventory().addItem(new ItemStack[]{this.HTClass.getCharge()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color fireORange = Color.fromRGB(200, 75, 10);
         this.dye(helm, fireORange);
         this.dye(ches, fireORange);
         this.dye(pant, fireORange);
         this.dye(boot, fireORange);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("NightCrawler")) {
         player.getInventory().addItem(new ItemStack[]{this.NCClass.getTail()});
         player.getInventory().addItem(new ItemStack[]{this.NCClass.getTP()});
         player.getInventory().addItem(new ItemStack[]{this.NCClass.getTP2()});
         player.getInventory().addItem(new ItemStack[]{compass});
         this.climbHeros.add("NightCrawler");
         Color nightBlue = Color.fromRGB(0, 20, 60);
         this.dye(helm, nightBlue);
         this.dye(ches, nightBlue);
         this.dye(pant, nightBlue);
         this.dye(boot, nightBlue);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(3.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Hawkeye")) {
         player.getInventory().addItem(new ItemStack[]{this.HEClass.getBow()});
         player.getInventory().addItem(new ItemStack[]{this.HEClass.getArrow1()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color hawkBlack = Color.fromRGB(50, 50, 50);
         Color hawkPurp = Color.fromRGB(30, 0, 30);
         this.dye(ches, hawkPurp);
         this.dye(pant, hawkBlack);
         this.dye(boot, hawkBlack);
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Storm")) {
         player.getInventory().addItem(new ItemStack[]{this.STClass.getWind()});
         player.getInventory().addItem(new ItemStack[]{this.STClass.getWeather()});
         player.getInventory().addItem(new ItemStack[]{this.STClass.getRain("off")});
         player.getInventory().addItem(new ItemStack[]{this.STClass.getFly("off")});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color stormWhite = Color.fromRGB(255, 255, 255);
         this.dye(ches, stormWhite);
         this.dye(pant, stormWhite);
         this.dye(boot, stormWhite);
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(2.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(2.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(2.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Joker")) {
         SuperWars.Game g = this.getGame(player);
         int amount = g.getPlayerList.size() * 2;
         if (amount > 10) {
            amount = 10;
         }

         player.getInventory().addItem(new ItemStack[]{this.JKClass.getCards(amount)});
         player.getInventory().addItem(new ItemStack[]{this.JKClass.getFlower()});
         player.getInventory().addItem(new ItemStack[]{this.JKClass.getGrenade()});
         player.getInventory().addItem(new ItemStack[]{this.JKClass.getExplosive()});
         player.getInventory().addItem(new ItemStack[]{this.JKClass.getGun()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color jokerPurple = Color.fromRGB(150, 10, 150);
         this.dye(ches, jokerPurple);
         this.dye(pant, jokerPurple);
         this.dye(boot, jokerPurple);
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("SuperMan")) {
         player.getInventory().addItem(new ItemStack[]{this.CKClass.getVision()});
         player.getInventory().addItem(new ItemStack[]{this.CKClass.getBreath()});
         player.getInventory().addItem(new ItemStack[]{this.CKClass.getSpeed()});
         player.getInventory().addItem(new ItemStack[]{this.CKClass.getFlight()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color superBlue = Color.fromRGB(0, 10, 200);
         Color superRed = Color.fromRGB(200, 10, 0);
         this.dye(ches, superBlue);
         this.dye(pant, superRed);
         this.dye(boot, superBlue);
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Flash")) {
         player.getInventory().addItem(new ItemStack[]{this.FLClass.getSpeed()});
         player.getInventory().addItem(new ItemStack[]{this.FLClass.getFist()});
         player.getInventory().addItem(new ItemStack[]{this.FLClass.getTime()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color red = Color.fromRGB(250, 10, 0);
         Color yellow = Color.fromRGB(200, 190, 0);
         this.dye(helm, red);
         this.dye(ches, red);
         this.dye(pant, red);
         this.dye(boot, yellow);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Deadpool")) {
         player.setAllowFlight(true);
         player.getInventory().addItem(new ItemStack[]{this.DPClass.getSword()});
         player.getInventory().addItem(new ItemStack[]{this.DPClass.getPistol()});
         player.getInventory().addItem(new ItemStack[]{this.DPClass.getGrenades(5)});
         player.getInventory().addItem(new ItemStack[]{this.DPClass.getTPDevice()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color red = Color.fromRGB(250, 10, 0);
         Color black = Color.fromRGB(0, 0, 0);
         this.dye(helm, red);
         this.dye(ches, black);
         this.dye(pant, red);
         this.dye(boot, black);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("ScarletWitch")) {
         player.getInventory().addItem(new ItemStack[]{this.SWClass.getFly("off")});
         player.getInventory().addItem(new ItemStack[]{this.SWClass.getHexBolt()});
         player.getInventory().addItem(new ItemStack[]{this.SWClass.getRealityBend()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color red = Color.fromRGB(250, 10, 0);
         this.dye(helm, red);
         this.dye(ches, red);
         this.dye(boot, red);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Venom")) {
         player.getInventory().addItem(new ItemStack[]{this.VClass.getClaws()});
         player.getInventory().addItem(new ItemStack[]{this.VClass.getWeb()});
         player.getInventory().addItem(new ItemStack[]{compass});
         this.climbHeros.add("Venom");
         Color black = Color.fromRGB(0, 0, 0);
         this.dye(helm, black);
         this.dye(ches, black);
         this.dye(pant, black);
         this.dye(boot, black);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(4.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Loki")) {
         player.getInventory().addItem(new ItemStack[]{this.LClass.getStaff()});
         player.getInventory().addItem(new ItemStack[]{this.LClass.getShift()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color gold = Color.fromRGB(232, 188, 14);
         Color green = Color.fromRGB(10, 122, 0);
         Color black = Color.fromRGB(0, 0, 0);
         this.dye(helm, gold);
         this.dye(ches, green);
         this.dye(pant, black);
         this.dye(boot, black);
         helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (hero.equals("Shazam")) {
         player.getInventory().addItem(new ItemStack[]{this.SHClass.getLightning()});
         player.getInventory().addItem(new ItemStack[]{this.SHClass.getSpeed()});
         player.getInventory().addItem(new ItemStack[]{this.SHClass.getFlight()});
         player.getInventory().addItem(new ItemStack[]{compass});
         Color red = Color.fromRGB(255, 0, 0);
         this.dye(ches, red);
         this.dye(pant, red);
         this.dye(boot, red);
         ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (this.hasPack1() && hero.equals("Galactus")) {
         Galactus GAClass = new Galactus(this);
         player.getInventory().addItem(new ItemStack[]{GAClass.getEnergy()});
         player.getInventory().addItem(new ItemStack[]{GAClass.getFly("off")});
         player.getInventory().addItem(new ItemStack[]{GAClass.getHealer()});
         player.getInventory().addItem(new ItemStack[]{GAClass.getTP()});
         player.getInventory().addItem(new ItemStack[]{GAClass.getPower()});
         player.getInventory().addItem(new ItemStack[]{compass});
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            Color purple = Color.fromRGB(123, 81, 214);
            Color pink = Color.fromRGB(214, 81, 210);
            this.dye(helm, pink);
            this.dye(ches, purple);
            this.dye(pant, purple);
            this.dye(boot, pink);
            helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (this.hasPack1() && hero.equals("Groot")) {
         Groot GTClass = new Groot(this);
         player.getInventory().addItem(new ItemStack[]{GTClass.getRoot()});
         player.getInventory().addItem(new ItemStack[]{GTClass.getGrow()});
         player.getInventory().addItem(new ItemStack[]{GTClass.getAxe()});
         player.getInventory().addItem(new ItemStack[]{GTClass.getWood()});
         player.getInventory().addItem(new ItemStack[]{compass});
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            Color brown = Color.fromRGB(125, 87, 25);
            this.dye(helm, brown);
            this.dye(ches, brown);
            this.dye(pant, brown);
            this.dye(boot, brown);
            helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (this.hasPack1() && hero.equals("Magneto")) {
         Magneto MGClass = new Magneto(this);
         player.getInventory().addItem(new ItemStack[]{MGClass.getMagnet()});
         player.getInventory().addItem(new ItemStack[]{MGClass.getFly("off")});
         player.getInventory().addItem(new ItemStack[]{MGClass.getPower()});
         player.getInventory().addItem(new ItemStack[]{compass});
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            Color red = Color.fromRGB(224, 4, 45);
            Color purple = Color.fromRGB(133, 54, 179);
            this.dye(helm, red);
            this.dye(ches, red);
            this.dye(pant, purple);
            this.dye(boot, purple);
            helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (this.hasPack1() && hero.equals("IceMan")) {
         IceMan IMClass = new IceMan(this);
         player.getInventory().addItem(new ItemStack[]{IMClass.getIce()});
         player.getInventory().addItem(new ItemStack[]{IMClass.getIceBlock()});
         player.getInventory().addItem(new ItemStack[]{compass});
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            Color blue = Color.fromRGB(34, 216, 230);
            this.dye(helm, blue);
            this.dye(ches, blue);
            this.dye(pant, blue);
            this.dye(boot, blue);
            helm.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            player.getInventory().setHelmet(helm);
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      } else if (this.hasPack1() && hero.equals("Professor X")) {
         ProfessorX PXClass = new ProfessorX(this);
         player.getInventory().addItem(new ItemStack[]{PXClass.getTelepathy()});
         player.getInventory().addItem(new ItemStack[]{PXClass.getSuperTelepathy()});
         player.getInventory().addItem(new ItemStack[]{PXClass.getChairControl()});
         player.getInventory().addItem(new ItemStack[]{PXClass.getDetector(false)});
         player.getInventory().addItem(new ItemStack[]{compass});
         if (!this.getConfig().getBoolean("useHeroDisguises")) {
            Color black = Color.fromRGB(0, 0, 0);
            this.dye(ches, black);
            this.dye(pant, black);
            this.dye(boot, black);
            ches.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            pant.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            boot.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, (int)(1.0 * this.getArmour()));
            player.getInventory().setChestplate(ches);
            player.getInventory().setLeggings(pant);
            player.getInventory().setBoots(boot);
         }
      }

      this.potions(player, hero);
   }

   public void tpToGame(Player player, String gameName) {
      for (SuperWars.Game checkGame : (ArrayList)this.gameList.clone()) {
         if (checkGame.getGameName.equals(gameName) && checkGame.getPlayerList.size() > 1) {
            ArrayList<Location> spawnLocList = new ArrayList<>();

            for (String locName : this.saveFile.getConfigurationSection("gameInfo." + checkGame.getGameName + ".spawnLocks").getKeys(false)) {
               Location spawnPoint = this.getLocation("gameInfo." + checkGame.getGameName + ".spawnLocks." + locName, this.saveFile);
               spawnLocList.add(spawnPoint);
            }

            int index = new Random().nextInt(spawnLocList.size());
            Location tpToLocOne = spawnLocList.get(index);
            player.teleport(tpToLocOne);
            if (this.playerIsNear(player)) {
               for (Location tpToLocTwo : spawnLocList) {
                  player.teleport(tpToLocTwo);
                  if (!this.playerIsNear(player)) {
                     return;
                  }
               }

               if (!this.playerIsNear(player)) {
                  player.teleport(tpToLocOne);
               }
            }

            return;
         }
      }
   }

   public boolean playerIsNear(Player player) {
      for (Entity ent : player.getNearbyEntities(5.0, 5.0, 5.0)) {
         if (ent instanceof Player) {
            return true;
         }
      }

      return false;
   }

   public void stopGame(String gameName) {
      SuperWars.Game rGame = null;

      for (SuperWars.Game checkGame : (ArrayList)this.gameList.clone()) {
         if (checkGame.getGameName.equals(gameName)) {
            if (checkGame.getTimeElapsed <= this.saveFile.getInt("gameInfo." + gameName + ".lobbyTime")) {
               if (this.langFile.getString("gameConclude") != null) {
                  for (User user : checkGame.getPlayerList) {
                     user.getPlayer().sendMessage(this.langFile.getString("gameConclude").replace("&", "§").replace("<game>", gameName));
                  }
               }
            } else if (checkGame.getPlayerList.size() == 1) {
               Player p = checkGame.getPlayerList.get(0).getPlayer();
               if (this.langFile.getString("gameConclude") != null) {
                  for (User user : checkGame.getPlayerList) {
                     user.getPlayer()
                        .sendMessage(
                           this.langFile.getString("gameConclude").replace("&", "§").replace("<game>", gameName).replace("<winner>", p.getDisplayName())
                        );
                  }
               }

               this.giveReward(p);
            } else {
               double highestHealth = 0.0;
               Player winner = null;

               for (User u : checkGame.getPlayerList) {
                  Damageable d = u.getPlayer();
                  if (d.getHealth() > highestHealth) {
                     highestHealth = d.getHealth();
                     winner = u.getPlayer();
                  }
               }

               int pht = 0;

               for (User ux : checkGame.getPlayerList) {
                  Damageable d2 = ux.getPlayer();
                  if (winner.getHealth() > d2.getHealth()) {
                     pht++;
                  }
               }

               if (pht >= checkGame.getPlayerList.size()) {
                  if (this.langFile.getString("gameConclude") != null) {
                     for (User user : checkGame.getPlayerList) {
                        user.getPlayer()
                           .sendMessage(
                              this.langFile
                                 .getString("gameConclude")
                                 .replace("&", "§")
                                 .replace("<game>", gameName)
                                 .replace("<winner>", winner.getDisplayName())
                           );
                     }
                  }

                  this.giveReward(winner);
               }
            }

            rGame = this.gameList.get(this.gameList.indexOf(checkGame));
         }
      }

      try {
         for (User eUser : (ArrayList)rGame.getPlayerList.clone()) {
            Player player = eUser.getPlayer();
            this.leaveGame(player, false);
         }

         rGame.saveMapBlocks(false);
         this.gameList.remove(rGame);
      } catch (Exception var13) {
         System.out.println("stopGame: " + var13);
      }
   }

   public void giveReward(Player p) {
      try {
         if (this.getConfig().getBoolean("enableMoneyRewards")) {
            int amount = this.getConfig().getInt("rewardAmount");
            this.eco.depositPlayer(p.getName(), amount);
            if (this.langFile.getString("reward") != null) {
               p.sendMessage(this.langFile.getString("reward").replace("&", "§").replace("<amount>", String.valueOf(amount)));
            }
         }
      } catch (Exception var3) {
         System.out.println("SuperWars: Reward could not be given!");
      }
   }

   public void dye(ItemStack item, Color color) {
      try {
         LeatherArmorMeta meta = (LeatherArmorMeta)item.getItemMeta();
         meta.setColor(color);
         item.setItemMeta(meta);
      } catch (Exception var4) {
      }
   }

   public void onPluginMessageReceived(String channel, Player player, byte[] message) {
      if (channel.equals("BungeeCord")) {
         ByteArrayDataInput in = ByteStreams.newDataInput(message);
         String subchannel = in.readUTF();
         if (subchannel.equals("PlayerCount")) {
            try {
               String server = in.readUTF();
               int playerCount = in.readInt();
               this.SPCount.put(server, playerCount);
            } catch (Exception var8) {
            }
         } else if (subchannel.equals("GetServers")) {
            String[] serverList = in.readUTF().split(", ");
            this.servers = new ArrayList<>(Arrays.asList(serverList));
         } else if (subchannel.equals("GameStartedInfo")) {
            String server = in.readUTF();
            boolean started = in.readBoolean();
            this.SGStarted.put(server, started);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onSignChange(SignChangeEvent event) {
      Player player = event.getPlayer();
      String[] text = event.getLines();
      if (text[0].equals("[SuperWars]")) {
         try {
            String game = text[2];
            if (this.hasDedicatedMode() && this.servers.contains(game) || this.saveFile.getString("gameInfo." + game) != null) {
               event.setLine(0, "§l§nSuperWars");
               event.setLine(1, "§2Join");
               Location loc = event.getBlock().getLocation();
               String signName = loc.getX() + "." + loc.getY() + "." + loc.getZ();
               signName = signName.replace(".", "");
               this.setLocation("signList." + signName, loc, this.saveFile);
               this.saveSaveFile();
               return;
            }
         } catch (Exception var7) {
         }

         if (this.langFile.getString("gameNotFound") != null) {
            player.sendMessage(this.langFile.getString("gameNotFound").replace("&", "§"));
         }
      }
   }

   public void updateSigns() {
      try {
         if (this.saveFile.getConfigurationSection("signList").getKeys(false) != null) {
            for (String signName : this.saveFile.getConfigurationSection("signList").getKeys(false)) {
               Location loc = this.getLocation("signList." + signName, this.saveFile);
               if (!loc.getBlock().getType().equals(Material.SIGN_POST) && !loc.getBlock().getType().equals(Material.WALL_SIGN)) {
                  this.removeSign(loc);
               } else {
                  Sign sign = (Sign)loc.getBlock().getState();
                  String[] text = sign.getLines();
                  if (text[0].equals("§l§nSuperWars")) {
                     String gameName = text[2];
                     if (this.hasDedicatedMode()) {
                        int count = 0;
                        if (this.SPCount.get(gameName) != null) {
                           count = this.SPCount.get(gameName);
                        }

                        boolean started = false;
                        if (this.SGStarted.get(gameName) != null) {
                           started = this.SGStarted.get(gameName);
                        }

                        if (!started) {
                           sign.setLine(1, "§2Join[§2" + count + "]");
                           sign.update();
                        } else if (started) {
                           sign.setLine(1, "§4Started[§4" + count + "]");
                           sign.update();
                        }

                        ByteArrayDataOutput out = ByteStreams.newDataOutput();
                        out.writeUTF("PlayerCount");
                        out.writeUTF(gameName);
                        this.getServer().sendPluginMessage(this, "BungeeCord", out.toByteArray());
                        ByteArrayDataOutput out2 = ByteStreams.newDataOutput();
                        out2.writeUTF("GameStarted");
                        out2.writeUTF(gameName);
                        this.getServer().sendPluginMessage(this, "BungeeCord", out2.toByteArray());
                     } else {
                        boolean onGame = false;

                        for (SuperWars.Game game : (ArrayList)this.gameList.clone()) {
                           if (game.getGameName.equals(gameName) && !game.getStarted) {
                              sign.setLine(1, "§2Join[§2" + game.getPlayerList.size() + "]");
                              sign.update();
                              onGame = true;
                           } else if (game.getGameName.equals(gameName) && game.getStarted) {
                              sign.setLine(1, "§4Started[§4" + game.getPlayerList.size() + "]");
                              sign.update();
                              onGame = true;
                           }
                        }

                        if (this.saveFile.getString("gameInfo." + gameName) == null) {
                           sign.setLine(1, "§cError!");
                           sign.update();
                        } else if (!onGame) {
                           sign.setLine(1, "§2Join");
                           sign.update();
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception var11) {
      }

      this.applyPotionEffects();
      this.pointCompasses();
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable() {
         @Override
         public void run() {
            SuperWars.this.updateSigns();
         }
      }, 200L);
   }

   public void pointCompasses() {
      for (SuperWars.Game game : this.gameList) {
         for (User user : game.getPlayerList) {
            Player player = user.getPlayer();
            Player target = null;

            try {
               for (Entity e : player.getNearbyEntities(50.0, 50.0, 50.0)) {
                  if (e instanceof Player) {
                     target = (Player)e;
                  }
               }

               player.setCompassTarget(target.getLocation());
            } catch (Exception var9) {
            }
         }
      }
   }

   public void applyPotionEffects() {
      try {
         for (SuperWars.Game game : this.gameList) {
            if (game.getStarted) {
               for (User user : game.getPlayerList) {
                  String h = user.getHero();
                  Player player = user.getPlayer();
                  if (this.locIsInGame(player.getLocation(), game)) {
                     this.potions(player, h);
                  } else if (this.getConfig().getBoolean("killBoundaryLeavers")) {
                     if (this.langFile.getString("boundariesKill") != null) {
                        player.sendMessage(this.langFile.getString("boundariesKill").replace("&", "§"));
                     }

                     this.checkLives(player);
                  } else if (!game.getGameName.contains("#NOTGAME#") && this.getConfig().getBoolean("tpBoundaryLeavers")) {
                     if (this.langFile.getString("boundariesTP") != null) {
                        player.sendMessage(this.langFile.getString("boundariesTP").replace("&", "§"));
                     }

                     this.tpToGame(player, game.getGameName);
                  }
               }
            }
         }
      } catch (Exception var7) {
      }
   }

   private void potions(Player player, String h) {
      if (h.equals("CaptainAmerica")) {
         this.CAClass.addPotionEffects(player);
      } else if (h.equals("SpiderMan")) {
         this.SMClass.addPotionEffects(player);
      } else if (h.equals("Thor")) {
         this.TRClass.addPotionEffects(player);
      } else if (h.equals("Hulk")) {
         this.HKClass.addPotionEffects(player);
      } else if (h.equals("IronMan")) {
         this.IMClass.addPotionEffects(player);
      } else if (h.equals("BatMan")) {
         this.BMClass.addPotionEffects(player);
      } else if (h.equals("Wolverine")) {
         this.WEClass.addPotionEffects(player);
      } else if (h.equals("GreenLantern")) {
         this.GLClass.addPotionEffects(player);
      } else if (h.equals("AquaMan")) {
         AquaMan.addPotionEffects(player);
      } else if (h.equals("HumanTorch")) {
         this.HTClass.addPotionEffects(player);
      } else if (h.equals("NightCrawler")) {
         this.NCClass.addPotionEffects(player);
      } else if (h.equals("Hawkeye")) {
         this.HEClass.addPotionEffects(player);
      } else if (h.equals("Storm")) {
         this.STClass.addPotionEffects(player);
      } else if (h.equals("Joker")) {
         this.JKClass.addPotionEffects(player);
      } else if (h.equals("SuperMan")) {
         this.CKClass.addPotionEffects(player);
      } else if (h.equals("Flash")) {
         this.FLClass.addPotionEffects(player);
      } else if (h.equals("Deadpool")) {
         this.DPClass.addPotionEffects(player);
      } else if (h.equals("ScarletWitch")) {
         this.SWClass.addPotionEffects(player);
      } else if (h.equals("Venom")) {
         this.VClass.addPotionEffects(player);
      } else if (h.equals("Loki")) {
         this.LClass.addPotionEffects(player);
      } else if (h.equals("Shazam")) {
         this.SHClass.addPotionEffects(player);
      } else if (h.equals("Galactus")) {
         new Galactus(this);
         Galactus.addPotionEffects(player);
      } else if (h.equals("Groot")) {
         new Groot(this);
         Groot.addPotionEffects(player);
      } else if (h.equals("Magneto")) {
         new Magneto(this);
         Magneto.addPotionEffects(player);
      } else if (h.equals("IceMan")) {
         new IceMan(this);
         IceMan.addPotionEffects(player);
      } else if (h.equals("Professor X")) {
         new ProfessorX(this);
         ProfessorX.addPotionEffects(player);
      }

      if (player.getFoodLevel() < 5) {
         player.setFoodLevel(5);
      }
   }

   public boolean locIsInGame(Location l, SuperWars.Game g) {
      try {
         if (g.getGameName.contains("#NOTGAME#")) {
            return true;
         }

         Location point1 = this.getLocation("gameInfo." + g.getGameName + ".gameLoc1", this.saveFile);
         Location point2 = this.getLocation("gameInfo." + g.getGameName + ".gameLoc2", this.saveFile);
         if (this.isInside(l, point1, point2)) {
            return true;
         }
      } catch (Exception var5) {
      }

      return false;
   }

   public boolean isInside(Location loc, Location l1, Location l2) {
      int x = loc.getBlockX();
      int y = loc.getBlockY();
      int z = loc.getBlockZ();
      int x1 = Math.min(l1.getBlockX(), l2.getBlockX());
      int y1 = Math.min(l1.getBlockY(), l2.getBlockY());
      int z1 = Math.min(l1.getBlockZ(), l2.getBlockZ());
      int x2 = Math.max(l1.getBlockX(), l2.getBlockX());
      int y2 = Math.max(l1.getBlockY(), l2.getBlockY());
      int z2 = Math.max(l1.getBlockZ(), l2.getBlockZ());
      return x >= x1 && x <= x2 && y >= y1 && y <= y2 && z >= z1 && z <= z2;
   }

   public void addHeros() {
      this.heroList = (ArrayList<String>)this.getConfig().getList("enabledHeroes");
   }

   public void removeSign(Location signLoc) {
      String signName = signLoc.getX() + "." + signLoc.getY() + "." + signLoc.getZ();
      signName = signName.replace(".", "");
      if (this.saveFile.getConfigurationSection("signList").getKeys(false) != null
         && this.saveFile.getConfigurationSection("signList").getKeys(false).contains(signName)) {
         this.saveFile.set("signList." + signName, null);
         this.saveSaveFile();
      }
   }

   public int getIndex(Player player) {
      SuperWars.Game game = this.getGame(player);

      for (User user : game.getPlayerList) {
         if (user.getPlayer().equals(player)) {
            return game.getPlayerList.indexOf(user);
         }
      }

      return -1;
   }

   public SuperWars.Game getGame(Player player) {
      for (SuperWars.Game checkGame : (ArrayList)this.gameList.clone()) {
         if (checkGame.getPlayerList.size() >= 1) {
            for (User user : checkGame.getPlayerList) {
               if (user.getPlayer().equals(player)) {
                  return checkGame;
               }
            }
         }
      }

      return null;
   }

   public SuperWars.Game getGame(String gn) {
      for (SuperWars.Game checkGame : this.gameList) {
         if (checkGame.getGameName.equals(gn)) {
            return checkGame;
         }
      }

      return null;
   }

   public String getHero(Player player) {
      for (SuperWars.Game checkGame : (ArrayList)this.gameList.clone()) {
         if (checkGame.getPlayerList.size() >= 1) {
            for (User user : checkGame.getPlayerList) {
               if (user.getPlayer().equals(player)) {
                  return user.getHero();
               }
            }
         }
      }

      return this.getConfig().getString("defaultHero");
   }

   public double getArmour() {
      return this.getConfig().getDouble("armourLevel");
   }

   @EventHandler
   public void onChat(AsyncPlayerChatEvent e) {
      if (this.getConfig().getBoolean("enableChat")) {
         Player p = e.getPlayer();
         if (this.getGame(p) != null) {
            SuperWars.Game g = this.getGame(p);
            String hero = "Groot";

            for (User u : g.getPlayerList) {
               if (u.getPlayer().equals(p)) {
                  if (g.getGameName.contains("#NOTGAME#")) {
                     return;
                  }

                  hero = u.getHero();
                  break;
               }
            }

            String message = e.getMessage();
            e.setCancelled(true);
            String fullMessage = this.getConfig().getString("chatFormat");
            fullMessage = fullMessage.replace("<player>", p.getDisplayName());
            fullMessage = fullMessage.replace("<message>", message);
            fullMessage = fullMessage.replace("<hero>", hero);
            fullMessage = fullMessage.replace("&", "§");

            for (User ux : g.getPlayerList) {
               ux.getPlayer().sendMessage(fullMessage);
            }
         }
      }
   }

   public void info(SuperWars.Game g, CommandSender s) {
      s.sendMessage(this.langFile.getString("statusName").replace("&", "§").replace("<game>", g.getGameName));
      if (g.getStarted) {
         s.sendMessage(this.langFile.getString("statusStarted").replace("&", "§").replace("<game>", g.getGameName));
      } else {
         int max = 25;
         if (this.saveFile.getString("gameInfo." + g.getGameName + ".maxPlayers") != null) {
            max = this.saveFile.getInt("gameInfo." + g.getGameName + ".maxPlayers");
         }

         s.sendMessage(
            this.langFile
               .getString("statusLobby")
               .replace("&", "§")
               .replace("<game>", g.getGameName)
               .replace("<players>", String.valueOf(g.getPlayerList.size()))
               .replace("<maxPlayer>", String.valueOf(max))
         );
      }
   }

   public boolean hasPack1() {
      return Bukkit.getServer().getPluginManager().getPlugin("HeroPack1") != null;
   }

   public boolean hasDedicatedMode() {
      return this.getConfig().getBoolean("useDedicatedMode");
   }

   private void respawn(final Player p) {
      Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable() {
         @Override
         public void run() {
            PacketPlayInClientCommand in = new PacketPlayInClientCommand(EnumClientCommand.PERFORM_RESPAWN);
            CraftPlayer cp = (CraftPlayer)p;
            cp.getHandle().playerConnection.a(in);
         }
      }, 2L);
   }

   public void displayParticles(String effect, Location l, double radius, int amount) {
      this.displayParticles(effect, l.getWorld(), l.getX(), l.getY(), l.getZ(), radius, 0, amount);
   }

   public void displayParticles(String effect, Location l, double radius, int speed, int amount) {
      this.displayParticles(effect, l.getWorld(), l.getX(), l.getY(), l.getZ(), radius, speed, amount);
   }

   private void displayParticles(String effect, World w, double x, double y, double z, double radius, int speed, int amount) {
      Location l = new Location(w, x, y, z);
      if (radius == 0.0) {
         ParticleEffects_1_9.sendToLocation(ParticleEffects_1_9.valueOf(effect), l, 0.0F, 0.0F, 0.0F, speed, amount);
      } else {
         ArrayList<Location> ll = this.getArea(l, radius, 0.2);

         for (int i = 0; i < amount; i++) {
            int index = new Random().nextInt(ll.size());
            ParticleEffects_1_9.sendToLocation(ParticleEffects_1_9.valueOf(effect), ll.get(index), 0.0F, 0.0F, 0.0F, speed, 1);
            ll.remove(index);
         }
      }
   }

   private ArrayList<Location> getArea(Location l, double r, double t) {
      ArrayList<Location> ll = new ArrayList<>();
      double x = l.getX() - r;

      while (x < l.getX() + r) {
         for (double y = l.getY() - r; y < l.getY() + r; y += t) {
            for (double z = l.getZ() - r; z < l.getZ() + r; z += t) {
               ll.add(new Location(l.getWorld(), x, y, z));
            }
         }

         x += t;
      }

      return ll;
   }

   private String getLocationName(Location l) {
      return (l.getX() + "." + l.getY() + "." + l.getZ() + l.getWorld().getName()).replace(".", "");
   }

   private void setLocation(String path, Location l, FileConfiguration fc) {
      fc.set(path + ".world", l.getWorld().getName());
      fc.set(path + ".x", l.getX());
      fc.set(path + ".y", l.getY());
      fc.set(path + ".z", l.getZ());
      this.saveConfig();

      try {
         this.saveFile.save(this.saveYML);
      } catch (IOException var5) {
      }
   }

   private Location getLocation(String path, FileConfiguration fc) {
      World world = this.getServer().getWorld(fc.getString(path + ".world"));
      double x = fc.getDouble(path + ".x");
      double y = fc.getDouble(path + ".y");
      double z = fc.getDouble(path + ".z");
      return new Location(world, x, y, z);
   }

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (cmd.getName().equals("superwars") || cmd.getName().equals("sw")) {
         try {
            Player player = null;
            if (!(sender instanceof Player)) {
               if (!args[0].equals("reload") && !args[0].equals("status")) {
                  if (this.langFile.getString("onlyPlayerCommand") != null) {
                     sender.sendMessage(this.langFile.getString("onlyPlayerCommand").replace("&", "§"));
                  }

                  return true;
               }
            } else {
               player = (Player)sender;
               if (args.length == 0) {
                  this.throwError(sender);
                  return true;
               }

               if (!args[0].equals("join") && !args[0].equals("leave") && !args[0].equals("stuff")) {
                  if (!player.hasPermission("superwars.op.commands")) {
                     if (this.langFile.getString("noOpPerms") != null) {
                        sender.sendMessage(this.langFile.getString("noOpPerms").replace("&", "§"));
                     }

                     return true;
                  }
               } else if (!player.hasPermission("superwars.play.commands")) {
                  if (this.langFile.getString("noPlayerPerms") != null) {
                     sender.sendMessage(this.langFile.getString("noPlayerPerms").replace("&", "§"));
                  }

                  return true;
               }
            }

            if (args.length == 1 && args[0].equals("reload")) {
               this.reloadConfig();
               this.reloadLang();
               this.addHeros();
               if (this.langFile.getString("configReload") != null) {
                  sender.sendMessage(this.langFile.getString("configReload").replace("&", "§"));
               }
            } else if (args.length == 1 && args[0].equals("help")) {
               this.throwError(sender);
            } else if (args.length == 1 && args[0].equals("start")) {
               SuperWars.Game checkGame = this.getGame(player);
               int setTime = this.saveFile.getInt("gameInfo." + checkGame.getGameName + ".lobbyTime");
               checkGame.setTime(setTime);
            } else if (args.length == 2 && args[0].equals("join")) {
               this.joinGame(player, args[1]);
            } else if (args.length == 2 && args[0].equals("become")) {
               try {
                  if (this.getGame(player) == null) {
                     if (this.heroList.contains(args[1])) {
                        PreviousStuff ps = new PreviousStuff(
                           player.getLocation(),
                           player.getInventory().getContents(),
                           player.getInventory().getArmorContents(),
                           player.getHealth(),
                           player.getFoodLevel(),
                           player.getExp(),
                           player.getLevel(),
                           player.getGameMode()
                        );
                        SuperWars.Game gm = new SuperWars.Game(player.getName() + "#NOTGAME#", 1, false);
                        gm.addPlayer(new User(player, ps, args[1], 1));
                        gm.setStarted(true);
                        this.gameList.add(gm);
                        this.giveItems(player, args[1], false, 1);
                        if (this.langFile.getString("becomeHero") != null) {
                           sender.sendMessage(this.langFile.getString("becomeHero").replace("&", "§").replace("<hero>", args[1]));
                        }
                     } else if (this.langFile.getString("heroNotFound") != null) {
                        sender.sendMessage(this.langFile.getString("heroNotFound").replace("&", "§").replace("<hero>", args[1]));
                     }
                  } else if (this.langFile.getString("alreadyInGame") != null) {
                     sender.sendMessage(this.langFile.getString("alreadyInGame").replace("&", "§").replace("<game>", this.getGame(player).getGameName));
                  }
               } catch (Exception var12) {
                  var12.printStackTrace();
               }
            } else if (args.length == 3 && args[0].equals("make")) {
               Player p = Bukkit.getPlayer(args[1]);
               String hero = args[2];
               if (this.heroList.contains(hero)) {
                  if (player.hasPermission("superwars." + hero + ".hero")) {
                     if (this.getGame(p) != null) {
                        if (this.langFile.getString("switchHero") != null) {
                           p.sendMessage(this.langFile.getString("switchHero").replace("&", "§").replace("<hero>", hero));
                        }

                        if (this.langFile.getString("otherChangeHero") != null) {
                           p.sendMessage(
                              this.langFile.getString("otherChangeHero").replace("&", "§").replace("<hero>", hero).replace("<player>", p.getDisplayName())
                           );
                        }

                        SuperWars.Game gm = this.getGame(p);
                        User usr = gm.getPlayerList.get(this.getIndex(p));
                        usr.setHero(hero);
                     }
                  } else if (this.langFile.getString("noMakeHero") != null) {
                     p.sendMessage(this.langFile.getString("noMakeHero").replace("&", "§").replace("<hero>", hero));
                  }
               } else if (this.langFile.getString("heroNotFound") != null) {
                  p.sendMessage(this.langFile.getString("heroNotFound").replace("&", "§").replace("<hero>", hero));
               }
            } else if (args.length == 3 && args[0].equals("stuff")) {
               this.giveItems(Bukkit.getPlayer(args[1]), args[2], false, 1);
            } else if (args.length == 1 && args[0].equals("stuff")) {
               if (this.getGame(player) != null) {
                  SuperWars.Game gm = this.getGame(player);
                  User usr = gm.getPlayerList.get(this.getIndex(player));
                  if (!usr.getHero().equals("BatMan")) {
                     this.giveItems(player, usr.getHero(), true, 1);
                  }
               }
            } else if (args.length == 2 && args[0].equals("hero")) {
               if (this.heroList.contains(args[1])) {
                  if (player.hasPermission("superwars." + args[1] + ".hero")) {
                     if (this.getGame(player) != null) {
                        if (this.langFile.getString("switchHero") != null) {
                           player.sendMessage(this.langFile.getString("switchHero").replace("&", "§").replace("<hero>", args[1]));
                        }

                        SuperWars.Game gm = this.getGame(player);
                        User usr = gm.getPlayerList.get(this.getIndex(player));
                        usr.setHero(args[1]);
                     }
                  } else if (this.langFile.getString("noHeroPerms") != null) {
                     player.sendMessage(this.langFile.getString("noHeroPerms").replace("&", "§").replace("<hero>", args[1]));
                  }
               } else if (this.langFile.getString("heroNotFound") != null) {
                  player.sendMessage(this.langFile.getString("heroNotFound").replace("&", "§").replace("<hero>", args[1]));
               }
            } else if (args[0].equals("leave")) {
               this.leaveGame(player, true);
            } else if (args[0].equals("info")) {
               this.throwError(sender);
            } else if (args.length == 2 && args[0].equals("delete")) {
               try {
                  if (this.saveFile.getString("gameInfo." + args[1]) != null) {
                     sender.sendMessage("§2SuperWars: The game " + args[1] + " has been sucsessufully removed!");
                     this.saveFile.set("gameInfo." + args[1], null);
                     this.saveSaveFile();
                     return true;
                  }

                  sender.sendMessage("§2SuperWars: §cThe game " + args[1] + " §cdoes not exist!");
               } catch (Exception var11) {
               }
            } else if (args.length == 2 && args[0].equals("create")) {
               if (this.gameMakerMap.containsKey(player.getName())) {
                  sender.sendMessage("§2SuperWars: §cYou are already creating a game!");
                  return true;
               }

               if (this.saveFile.getString("gameInfo." + args[1]) != null) {
                  sender.sendMessage("§2SuperWars: §cThe game " + args[1] + " §calready exists!");
                  return true;
               }

               SuperWars.GameMaker gm = new SuperWars.GameMaker(args[1], player.getLocation());
               this.gameMakerMap.put(player.getName(), gm);
               sender.sendMessage("§2SuperWars: Creating " + args[1] + "!");
               sender.sendMessage("§2SuperWars: §6Commands:");
               this.showCreationCMDs(sender);
            } else if (args.length >= 2 && args[0].equals("set")) {
               try {
                  int time = 0;
                  if (args.length == 3) {
                     time = Integer.parseInt(args[2]);
                  }

                  SuperWars.GameMaker gm = this.gameMakerMap.get(player.getName());
                  if (args[1].equals("gametime")) {
                     gm.setGameTime(time);
                     sender.sendMessage("§2SuperWars: Game time set to " + time + "!");
                  } else if (args[1].equals("lobbytime")) {
                     gm.setLobbyTime(time);
                     sender.sendMessage("§2SuperWars: Lobby time set to " + time + "!");
                  } else if (args[1].equals("lives")) {
                     gm.setStartLives(time);
                     sender.sendMessage("§2SuperWars: Start lives set to " + time + "!");
                  } else if (args[1].equals("point1")) {
                     gm.setPoint1(player.getLocation());
                     sender.sendMessage("§2SuperWars: Point 1 set!");
                  } else if (args[1].equals("point2")) {
                     gm.setPoint2(player.getLocation());
                     sender.sendMessage("§2SuperWars: Point 2 set!");
                  } else if (args[1].equals("lobby")) {
                     gm.setLobby(player.getLocation());
                     sender.sendMessage("§2SuperWars: Lobby set!");
                  }
               } catch (Exception var10) {
                  sender.sendMessage("§2SuperWars: §cWrong command!");
                  this.throwError(sender);
               }
            } else if (args.length == 2 && args[0].equals("add")) {
               SuperWars.GameMaker gm = this.gameMakerMap.get(player.getName());
               if (args[1].equals("spawnpoint")) {
                  gm.addSpawnLoc(player.getLocation());
                  sender.sendMessage("§2SuperWars: Spawn point added!");
               }
            } else {
               if (args[0].equals("finish")) {
                  SuperWars.GameMaker gam = this.gameMakerMap.get(player.getName());
                  if (gam.getSpawnLocksList.size() < 1) {
                     sender.sendMessage("§2SuperWars: §cYou haven't added any spawn points!");
                     return true;
                  }

                  if (gam.getPoint1 != null && gam.getPoint2 != null) {
                     this.saveFile.set("gameInfo." + gam.getGameName + ".world", gam.getWorld.getName());
                     this.setLocation("gameInfo." + gam.getGameName + ".lobbyLock", gam.getLobbyLock, this.saveFile);
                     this.setLocation("gameInfo." + gam.getGameName + ".gameLoc1", gam.getPoint1, this.saveFile);
                     this.setLocation("gameInfo." + gam.getGameName + ".gameLoc2", gam.getPoint2, this.saveFile);

                     for (Location loc : gam.getSpawnLocksList) {
                        this.setLocation("gameInfo." + gam.getGameName + ".spawnLocks." + this.getLocationName(loc), loc, this.saveFile);
                     }

                     this.saveFile.set("gameInfo." + gam.getGameName + ".gameTime", gam.getGameTime);
                     this.saveFile.set("gameInfo." + gam.getGameName + ".lobbyTime", gam.getLobbyTime);
                     this.saveFile.set("gameInfo." + gam.getGameName + ".startLives", gam.getStartLives);
                     this.saveSaveFile();
                     sender.sendMessage("§2SuperWars: The game " + gam.getGameName + " §2has been saved!");
                     this.gameMakerMap.remove(player.getName());
                     return true;
                  }

                  sender.sendMessage("§2SuperWars: §cYou haven't set the game points!");
                  return true;
               }

               sender.sendMessage("§cWrong arguments!");
               this.throwError(sender);
            }
         } catch (Exception var13) {
            sender.sendMessage("§cWrong arguments!");
            this.throwError(sender);
         }
      }

      return true;
   }

   public void defineTransBlocks() {
      this.transBlocks.add(Material.AIR.getId());
      this.transBlocks.add(Material.RAILS.getId());
      this.transBlocks.add(Material.ANVIL.getId());
      this.transBlocks.add(Material.BREWING_STAND.getId());
      this.transBlocks.add(Material.DAYLIGHT_DETECTOR.getId());
      this.transBlocks.add(Material.DETECTOR_RAIL.getId());
      this.transBlocks.add(Material.DEAD_BUSH.getId());
      this.transBlocks.add(Material.RED_MUSHROOM.getId());
      this.transBlocks.add(Material.LADDER.getId());
      this.transBlocks.add(Material.RED_ROSE.getId());
      this.transBlocks.add(Material.YELLOW_FLOWER.getId());
      this.transBlocks.add(Material.BROWN_MUSHROOM.getId());
      this.transBlocks.add(6);
      this.transBlocks.add(31);
      this.transBlocks.add(75);
      this.transBlocks.add(76);
      this.transBlocks.add(104);
      this.transBlocks.add(105);
      this.transBlocks.add(111);
      this.transBlocks.add(127);
      this.transBlocks.add(132);
      this.transBlocks.add(140);
      this.transBlocks.add(141);
      this.transBlocks.add(142);
      this.transBlocks.add(149);
      this.transBlocks.add(150);
      this.transBlocks.add(171);
      this.transBlocks.add(Material.PORTAL.getId());
      this.transBlocks.add(Material.POWERED_RAIL.getId());
      this.transBlocks.add(Material.WEB.getId());
      this.transBlocks.add(Material.TORCH.getId());
      this.transBlocks.add(Material.SIGN.getId());
      this.transBlocks.add(Material.STONE_BUTTON.getId());
      this.transBlocks.add(70);
      this.transBlocks.add(72);
      this.transBlocks.add(Material.WOOD_BUTTON.getId());
      this.transBlocks.add(Material.SUGAR_CANE_BLOCK.getId());
      this.transBlocks.add(Material.GOLD_PLATE.getId());
      this.transBlocks.add(Material.IRON_PLATE.getId());
      this.transBlocks.add(Material.HOPPER.getId());
      this.transBlocks.add(Material.LADDER.getId());
      this.transBlocks.add(Material.VINE.getId());
      this.transBlocks.add(Material.BED.getId());
      this.transBlocks.add(Material.BED_BLOCK.getId());
      this.transBlocks.add(Material.SNOW.getId());
      this.transBlocks.add(Material.RAILS.getId());
      this.transBlocks.add(Material.LEVER.getId());
      this.transBlocks.add(Material.TRAP_DOOR.getId());
      this.transBlocks.add(Material.PISTON_EXTENSION.getId());
      this.transBlocks.add(Material.PISTON_MOVING_PIECE.getId());
      this.transBlocks.add(Material.TRIPWIRE_HOOK.getId());
      this.transBlocks.add(93);
      this.transBlocks.add(94);
      this.transBlocks.add(Material.BOAT.getId());
      this.transBlocks.add(Material.MINECART.getId());
      this.transBlocks.add(Material.CAKE.getId());
      this.transBlocks.add(Material.CAKE_BLOCK.getId());
      this.transBlocks.add(Material.WATER.getId());
      this.transBlocks.add(Material.STATIONARY_WATER.getId());
      this.transBlocks.add(Material.LAVA.getId());
      this.transBlocks.add(Material.STATIONARY_LAVA.getId());
      this.transBlocks.add(175);
      this.transBlocks.add(64);
      this.transBlocks.add(71);
   }

   public void throwError(CommandSender sender) {
      sender.sendMessage("§2--- SuperWars v" + Bukkit.getServer().getPluginManager().getPlugin("SuperWars").getDescription().getVersion() + " ---");
      sender.sendMessage("/sw reload");
      sender.sendMessage("/sw join <game>");
      sender.sendMessage("/sw leave");
      sender.sendMessage("/sw create <game>");
      sender.sendMessage("/sw delete <game>");
      sender.sendMessage("/sw become <hero>");
      sender.sendMessage("/sw make <player> <hero>");
      sender.sendMessage("/sw stuff <player> <hero>");
      sender.sendMessage("/sw stuff");
      sender.sendMessage("/sw hero <hero>");
      this.showCreationCMDs(sender);
   }

   private void showCreationCMDs(CommandSender sender) {
      sender.sendMessage("/sw set <gametime/lobbytime> <time>");
      sender.sendMessage("/sw set <point1/point2/lobby>");
      sender.sendMessage("/sw add spawnpoint");
      sender.sendMessage("/sw finish");
   }

   public ItemStack getItem(String setItemString, String name, int amount, List<String> loreList) {
      ItemStack item = null;
      if (setItemString.contains(":")) {
         String[] split = setItemString.split(":");
         int setItem = Integer.parseInt(split[0]);
         int subtype = Integer.parseInt(split[1]);
         item = new ItemStack(setItem, amount, (short)subtype);
      } else {
         int setItem = Integer.parseInt(setItemString);
         item = new ItemStack(setItem, amount);
      }

      ItemMeta m = item.getItemMeta();
      m.setDisplayName(name);
      m.setLore(loreList);
      item.setItemMeta(m);
      return item;
   }

   public class BlockRunner extends BukkitRunnable {
      private int minX;
      private int minY;
      private int minZ;
      private int maxX;
      private int maxY;
      private int maxZ;
      private int x;
      private int y;
      private int z;
      Location loc1;
      Location loc2;
      SuperWars.Game game;
      public HashMap<Location, ItemStack> blocks = new HashMap<>();
      boolean saving;
      String name;

      public BlockRunner(Location loc1, Location loc2, SuperWars.Game g, Plugin plugin, boolean s) {
         this.game = g;
         this.saving = s;
         if (!this.saving) {
            SuperWars.this.restoringMaps.add(this.game.getGameName);
            this.name = this.game.getGameName;
            this.blocks = this.game.getMapBackUp;
         }

         this.loc1 = loc1;
         this.loc2 = loc2;
         this.minX = Math.min(loc1.getBlockX(), loc2.getBlockX());
         this.minY = Math.min(loc1.getBlockY(), loc2.getBlockY());
         this.minZ = Math.min(loc1.getBlockZ(), loc2.getBlockZ());
         this.x = this.minX;
         this.y = this.minY;
         this.z = this.minZ;
         this.maxX = Math.max(loc1.getBlockX(), loc2.getBlockX());
         this.maxY = Math.max(loc1.getBlockY(), loc2.getBlockY());
         this.maxZ = Math.max(loc1.getBlockZ(), loc2.getBlockZ());
         this.runTaskTimer(plugin, 1L, 1L);
      }

      public void run() {
         long start = System.currentTimeMillis();
         int count = 0;

         label63:
         while (this.x <= this.maxX) {
            while (this.y <= this.maxY) {
               for (; this.z <= this.maxZ; this.z++) {
                  Block b = this.loc1.getWorld().getBlockAt(this.x, this.y, this.z);
                  if (this.saving) {
                     if (!b.getType().equals(Material.AIR)) {
                        ItemStack i = new ItemStack(b.getType(), 1, b.getData());
                        this.blocks.put(b.getLocation(), i);
                     }
                  } else {
                     ItemStack iStack = null;
                     if (this.blocks.get(b.getLocation()) != null) {
                        iStack = this.blocks.get(b.getLocation());
                     }

                     if (iStack != null) {
                        if (b.getTypeId() != iStack.getTypeId() || b.getData() != iStack.getDurability()) {
                           b.setTypeIdAndData(iStack.getTypeId(), (byte)iStack.getDurability(), false);
                        }
                     } else if (!b.getType().equals(Material.AIR)) {
                        b.setType(Material.AIR);
                     }
                  }

                  if (++count >= 100) {
                     if (System.currentTimeMillis() - start > 10L) {
                        break label63;
                     }

                     count = 0;
                  }
               }

               this.z = this.minZ;
               this.y++;
            }

            this.y = this.minY;
            this.x++;
         }

         if (this.x >= this.maxX) {
            if (this.saving) {
               this.game.setMapBackUp(this.blocks);
            } else {
               SuperWars.this.restoringMaps.remove(this.name);
            }

            this.cancel();
         }
      }
   }

   public class Game {
      public ArrayList<User> getPlayerList;
      public String getGameName;
      public int getTimeElapsed;
      public int getStartLives;
      public boolean getStarted;
      public HashMap<Location, ItemStack> getMapBackUp = null;
      public ArrayList<Player> getWantToLeaveList = new ArrayList<>();

      Game(String name, int startLives, boolean useMap) {
         this.getPlayerList = new ArrayList<>();
         this.getGameName = name;
         this.getTimeElapsed = 0;
         this.getStartLives = startLives;
         this.getStarted = false;
         if (useMap) {
            this.saveMapBlocks(true);
         }
      }

      private void saveMapBlocks(boolean save) {
         if (this.getMapBackUp != null || save) {
            Location point1 = SuperWars.this.getLocation("gameInfo." + this.getGameName + ".gameLoc1", SuperWars.this.saveFile);
            Location point2 = SuperWars.this.getLocation("gameInfo." + this.getGameName + ".gameLoc2", SuperWars.this.saveFile);
            SuperWars.this.new BlockRunner(point1, point2, this, Bukkit.getServer().getPluginManager().getPlugin("SuperWars"), save);
         }
      }

      public void setStarted(boolean b) {
         this.getStarted = b;
      }

      public void setTime(int i) {
         this.getTimeElapsed = i;
      }

      public void addPlayer(User u) {
         this.getPlayerList.add(u);
      }

      public void setWantsToLeave(Player p) {
         this.getWantToLeaveList.add(p);
      }

      public void setMapBackUp(HashMap<Location, ItemStack> m) {
         this.getMapBackUp = m;

         for (Player p : this.getWantToLeaveList) {
            SuperWars.this.leaveGame(p, true);
         }

         this.getWantToLeaveList.clear();
      }
   }

   class GameMaker {
      public String getGameName;
      public World getWorld;
      public Location getLobbyLock;
      public ArrayList<Location> getSpawnLocksList = new ArrayList<>();
      public int getGameTime;
      public int getLobbyTime;
      public int getStartLives;
      public Location getPoint1;
      public Location getPoint2;

      GameMaker(String name, Location loobyLoc) {
         this.getGameName = name;
         this.getLobbyLock = loobyLoc;
         this.getWorld = loobyLoc.getWorld();
         this.getGameTime = SuperWars.this.getConfig().getInt("defaultGameTime");
         this.getLobbyTime = SuperWars.this.getConfig().getInt("defaultLobbyTime");
         this.getStartLives = SuperWars.this.getConfig().getInt("defaultLives");
      }

      public void addSpawnLoc(Location l) {
         this.getSpawnLocksList.add(l);
      }

      public void setLobby(Location l) {
         this.getLobbyLock = l;
      }

      public void setPoint1(Location l) {
         this.getPoint1 = l;
      }

      public void setPoint2(Location l) {
         this.getPoint2 = l;
      }

      public void setGameTime(int i) {
         this.getGameTime = i;
      }

      public void setLobbyTime(int i) {
         this.getLobbyTime = i;
      }

      public void setStartLives(int i) {
         this.getStartLives = i;
      }
   }
}
