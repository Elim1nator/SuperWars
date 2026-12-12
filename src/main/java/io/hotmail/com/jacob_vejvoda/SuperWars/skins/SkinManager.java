package io.hotmail.com.jacob_vejvoda.SuperWars.skins;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Gives players their hero's skin.
 *
 * <p>A hero's skin comes from the config's {@code heroSkins} section when it
 * names one there, else from hero-skins.yml, which ships with a signed skin for
 * most heroes. A config entry is either a Minecraft username, whose current skin
 * is looked up at Mojang, or a {@code value}/{@code signature} pair such as
 * mineskin.org hands out. Looked-up skins are cached in skin-cache.yml so a
 * restart doesn't ask Mojang again.
 *
 * <p>How the skin is put on depends on the server: Paper changes the player's
 * profile itself, Spigot needs the LibsDisguises plugin.
 */
public final class SkinManager {
   private static final Duration CACHE_TIME = Duration.ofDays(3);

   private final JavaPlugin plugin;
   private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
   private final Map<String, Skin> cache = new ConcurrentHashMap<>();
   private final Map<String, CompletableFuture<Skin>> lookups = new ConcurrentHashMap<>();
   private final File cacheFile;
   private final YamlConfiguration cacheYaml;
   private final File defaultsFile;
   private YamlConfiguration defaults;
   private SkinBackend backend;

   public SkinManager(JavaPlugin plugin) {
      this.plugin = plugin;
      this.cacheFile = new File(plugin.getDataFolder(), "skin-cache.yml");
      this.cacheYaml = YamlConfiguration.loadConfiguration(this.cacheFile);
      this.defaultsFile = new File(plugin.getDataFolder(), "hero-skins.yml");
      this.loadCache();
   }

   /** Picks how skins are applied. Call on enable and after a config reload. */
   public void setup() {
      if (!this.defaultsFile.exists()) {
         this.plugin.saveResource("hero-skins.yml", false);
      }

      this.defaults = YamlConfiguration.loadConfiguration(this.defaultsFile);
      String method = this.config().getString("skinMethod", "auto").toLowerCase(Locale.ROOT);
      Plugin libs = Bukkit.getPluginManager().getPlugin("LibsDisguises");
      boolean libsReady = libs != null && libs.isEnabled();
      this.backend = null;

      SkinBackend paper = method.equals("libsdisguises") ? null : paperBackend(this.plugin);
      if (method.equals("libsdisguises") || (method.equals("auto") && paper == null)) {
         if (libsReady) {
            try {
               this.backend = new LibsDisguisesBackend(this.plugin, libs);
            } catch (ReflectiveOperationException | LinkageError ex) {
               this.plugin.getLogger().log(Level.WARNING, "This LibsDisguises version could not be used for skins", ex);
            }
         }
      }

      if (this.backend == null && paper != null) {
         this.backend = paper;
      }

      if (this.backend != null) {
         this.plugin.getLogger().info("Hero skins are applied with " + this.backend.name() + ".");
      } else if (this.enabled()) {
         this.plugin.getLogger().warning("useHeroSkins is on, but this server can't change skins. Run Paper, or install LibsDisguises on Spigot.");
      }
   }

   /**
    * The Paper backend, or null on servers without Paper's profile API. Loaded by
    * name so that on Spigot no Paper-only class is ever linked.
    */
   private static SkinBackend paperBackend(JavaPlugin plugin) {
      try {
         Class<?> type = Class.forName(SkinManager.class.getPackageName() + ".PaperSkinBackend");
         Method supported = type.getDeclaredMethod("isSupported");
         supported.setAccessible(true);
         if (!(Boolean)supported.invoke(null)) {
            return null;
         }

         Constructor<?> create = type.getDeclaredConstructor(Plugin.class);
         create.setAccessible(true);
         return (SkinBackend)create.newInstance(plugin);
      } catch (ReflectiveOperationException | LinkageError ex) {
         return null;
      }
   }

   private FileConfiguration config() {
      return this.plugin.getConfig();
   }

   /** Whether hero skins are switched on in the config. */
   public boolean enabled() {
      return this.config().getBoolean("useHeroSkins", true);
   }

   /** Whether players currently get hero skins, so their armour is left off. */
   public boolean active() {
      return this.enabled() && this.backend != null;
   }

   public String backendName() {
      return this.backend == null ? "none" : this.backend.name();
   }

   /** Name to show above the head when useHeroNames is on, else null. */
   private String shownName(String hero) {
      return this.config().getBoolean("useHeroNames", false) ? hero : null;
   }

   /** Puts the hero's skin on the player, once it is known. Does nothing if skins are off. */
   public void applyHeroSkin(Player player, String hero) {
      if (!this.active()) {
         return;
      }

      this.heroSkin(hero, skin -> {
         if (skin != null && player.isOnline() && this.backend != null) {
            this.backend.apply(player, skin, this.shownName(hero));
         }
      });
   }

   public void resetSkin(Player player) {
      if (this.backend != null) {
         this.backend.reset(player);
      }
   }

   /** Disguises the player as the target. Returns false if this server cannot. */
   public boolean disguiseAs(Player player, LivingEntity target) {
      return this.active() && this.backend.disguiseAs(player, target);
   }

   /** Spawns look-alikes of the player wearing the hero's skin. Calls back with an empty list if this server cannot. */
   public void spawnDecoys(Player owner, String hero, int count, int lifeTicks, Consumer<List<LivingEntity>> done) {
      if (!this.active()) {
         done.accept(List.of());
         return;
      }

      this.heroSkin(hero, skin -> {
         Skin use = skin != null ? skin : this.backend.current(owner);
         done.accept(owner.isOnline() ? this.backend.spawnDecoys(owner, use, this.shownName(hero), count, lifeTicks) : List.of());
      });
   }

   /** Finds the hero's skin, from config, cache or Mojang, and hands it over on the main thread (null if none). */
   public void heroSkin(String hero, Consumer<Skin> callback) {
      ConfigurationSection skins = this.config().getConfigurationSection("heroSkins");
      if (skins == null || !skins.contains(hero)) {
         // Nothing in config.yml: use the skin shipped in hero-skins.yml, if there is one.
         skins = this.defaults;
      }

      if (skins == null || !skins.contains(hero)) {
         callback.accept(null);
         return;
      }

      if (skins.isConfigurationSection(hero)) {
         ConfigurationSection s = skins.getConfigurationSection(hero);
         Skin skin = new Skin(s.getString("value"), s.getString("signature"));
         if (!skin.isValid()) {
            this.plugin.getLogger().warning("The skin for " + hero + " needs both a value and a signature.");
            skin = null;
         }

         callback.accept(skin);
         return;
      }

      String username = skins.getString(hero, "").trim();
      if (username.isEmpty()) {
         callback.accept(null);
         return;
      }

      Skin cached = this.cache.get(username.toLowerCase(Locale.ROOT));
      if (cached != null) {
         callback.accept(cached);
         return;
      }

      this.lookup(username).whenComplete((skin, error) -> Bukkit.getScheduler().runTask(this.plugin, () -> callback.accept(skin)));
   }

   /** Fetches every username skin the config names, so the first game doesn't wait on Mojang. */
   public void preload() {
      ConfigurationSection skins = this.config().getConfigurationSection("heroSkins");
      if (!this.enabled() || skins == null) {
         return;
      }

      for (String hero : skins.getKeys(false)) {
         if (!skins.isConfigurationSection(hero)) {
            String username = skins.getString(hero, "").trim();
            if (!username.isEmpty() && !this.cache.containsKey(username.toLowerCase(Locale.ROOT))) {
               this.lookup(username);
            }
         }
      }
   }

   private CompletableFuture<Skin> lookup(String username) {
      String key = username.toLowerCase(Locale.ROOT);
      CompletableFuture<Skin> running = this.lookups.get(key);
      if (running != null) {
         return running;
      }

      CompletableFuture<Skin> future = CompletableFuture.supplyAsync(() -> {
         try {
            return this.fetchFromMojang(username);
         } catch (IOException ex) {
            this.plugin.getLogger().warning("Could not look up the skin of " + username + ": " + ex.getMessage());
            return null;
         } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
         }
      });
      this.lookups.put(key, future);
      future.whenComplete((skin, error) -> Bukkit.getScheduler().runTask(this.plugin, () -> {
         this.lookups.remove(key, future);
         if (skin != null) {
            this.cache.put(key, skin);
            this.saveCache(key, skin);
         }
      }));
      return future;
   }

   private Skin fetchFromMojang(String username) throws IOException, InterruptedException {
      String encoded = URLEncoder.encode(username, StandardCharsets.UTF_8);
      JsonObject account;
      try {
         account = this.getJson("https://api.mojang.com/users/profiles/minecraft/" + encoded);
      } catch (IOException ex) {
         // Mojang is moving this lookup to the services host; try it there too.
         account = this.getJson("https://api.minecraftservices.com/minecraft/profile/lookup/name/" + encoded);
      }

      if (account == null || !account.has("id")) {
         this.plugin.getLogger().warning("There is no Minecraft account called " + username + ", so its skin can't be used.");
         return null;
      }

      JsonObject profile = this.getJson("https://sessionserver.mojang.com/session/minecraft/profile/" + account.get("id").getAsString() + "?unsigned=false");
      if (profile == null || !profile.has("properties")) {
         return null;
      }

      JsonArray properties = profile.getAsJsonArray("properties");
      for (JsonElement element : properties) {
         JsonObject property = element.getAsJsonObject();
         if ("textures".equals(property.get("name").getAsString()) && property.has("signature")) {
            return new Skin(property.get("value").getAsString(), property.get("signature").getAsString());
         }
      }

      return null;
   }

   private JsonObject getJson(String url) throws IOException, InterruptedException {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url))
         .timeout(Duration.ofSeconds(10))
         .header("User-Agent", "SuperWars/" + this.plugin.getDescription().getVersion())
         .GET()
         .build();
      HttpResponse<String> response = this.http.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() == 204 || response.statusCode() == 404) {
         return null;
      } else if (response.statusCode() != 200) {
         throw new IOException("HTTP " + response.statusCode() + " from " + URI.create(url).getHost());
      }

      return JsonParser.parseString(response.body()).getAsJsonObject();
   }

   private void loadCache() {
      long now = System.currentTimeMillis();
      for (String key : this.cacheYaml.getKeys(false)) {
         ConfigurationSection s = this.cacheYaml.getConfigurationSection(key);
         if (s != null && now - s.getLong("fetched") < CACHE_TIME.toMillis()) {
            Skin skin = new Skin(s.getString("value"), s.getString("signature"));
            if (skin.isValid()) {
               this.cache.put(key, skin);
            }
         }
      }
   }

   private void saveCache(String key, Skin skin) {
      this.cacheYaml.set(key + ".value", skin.value());
      this.cacheYaml.set(key + ".signature", skin.signature());
      this.cacheYaml.set(key + ".fetched", System.currentTimeMillis());

      try {
         this.cacheYaml.save(this.cacheFile);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save skin-cache.yml: " + ex.getMessage());
      }
   }

   /** Forgets looked-up skins, so the next use asks Mojang again. */
   public void clearCache() {
      this.cache.clear();
      for (String key : this.cacheYaml.getKeys(false)) {
         this.cacheYaml.set(key, null);
      }

      try {
         this.cacheYaml.save(this.cacheFile);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save skin-cache.yml: " + ex.getMessage());
      }
   }
}
