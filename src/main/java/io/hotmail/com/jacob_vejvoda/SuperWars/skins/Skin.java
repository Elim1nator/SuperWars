package io.hotmail.com.jacob_vejvoda.SuperWars.skins;

/**
 * A Minecraft skin as Mojang hands it out: the base64 "textures" property and
 * Mojang's signature for it. Clients only render a player skin when the
 * signature is valid, so both parts are always needed.
 */
public record Skin(String value, String signature) {
   public boolean isValid() {
      return this.value != null && !this.value.isEmpty() && this.signature != null && !this.signature.isEmpty();
   }
}
