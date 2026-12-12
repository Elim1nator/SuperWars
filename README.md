SuperWars
=========

A Bukkit plugin for Minecraft with super heroes.

Players join an arena, pick a hero (Captain America, Spider-Man, Thor, Hulk,
Iron Man, Batman, Wolverine, Green Lantern, Aquaman, Human Torch, Nightcrawler,
Hawkeye, Storm, Joker, Superman, Flash, Deadpool, Scarlet Witch, Venom, Loki and
Shazam) and fight with that hero's powers until one is left standing.

Bukkit Dev Page: http://dev.bukkit.org/bukkit-plugins/superwars

## Server versions

Version 2.0 is a port of the last release (Beta 1.9, for Minecraft 1.9) to
current servers:

* **Paper** 1.21.11 and the 26.x releases (checked against the 26.4 API). Hero
  skins work without any other plugin.
* **Spigot** 1.21.11. Hero skins need [LibsDisguises](https://www.spigotmc.org/resources/libs-disguises-free.81/).

Java 21 or newer is needed (Paper 26.x itself needs Java 25).

## Hero skins

With `useHeroSkins: true` (the default) players take on their hero's skin when a
game starts and get their own skin back when they leave.

* On Paper the plugin changes the player's game profile through Paper's API, so
  everyone, the player included, sees the skin.
* On Spigot, or with `skinMethod: libsdisguises`, LibsDisguises is used. It can
  also show the hero's name above the player's head (`useHeroNames: true`) and
  lets Loki shape-shift into mobs.
* If neither is available, skins stay off and heroes wear their coloured armour
  as before.

The skins themselves ship in `plugins/SuperWars/hero-skins.yml`, already signed
by Mojang (Minecraft clients only show signed skins). Deadpool and Storm have no
default and keep the player's own skin. To use a different skin for a hero, add
it under `heroSkins` in `config.yml`, either as a Minecraft username (its current
skin is looked up and cached) or as a `value` and `signature` pair, for example
from mineskin.org.

## Building

```bash
mvn package
```

The jar is written to `target/SuperWars-2.0.jar`. To check that nothing outside
the Paper skin code uses Paper-only API, compile against Spigot with
`mvn -P spigot clean compile`.

## Changes from Beta 1.9

* Builds with Maven against the modern Bukkit API; no NMS or CraftBukkit code, so
  it no longer breaks with each Minecraft version.
* Native skins on Paper; LibsDisguises and Vault are optional and found at runtime.
* Item and block IDs replaced with their modern names; the arena backup keeps
  full block states.
* Captain America carries a real shield, since swords can no longer block.
* Aquaman's water ammo is a "Water" prismarine-crystal item, since water is no
  longer an item.
* Abilities no longer fire twice per click (once for each hand).
* Heroes and joining games are allowed for everyone by default
  (`superwars.heroes`, `superwars.play.commands`); game setup stays op-only
  (`superwars.op.commands`).
* The old `useHeroDisguises` and `heroDisguises` settings are replaced by
  `useHeroSkins` and `heroSkins`. Many of the 2014 skin accounts now show
  different skins, which is why the defaults moved to `hero-skins.yml`.
* The separate HeroPack1 add-on (Galactus, Groot, Magneto, Iceman, Professor X)
  is not part of this port.
