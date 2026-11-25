package need.clarity.modules.visual;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import need.clarity.Clarity;
import need.clarity.PerFrameEvents;
import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.render.ShaderCapes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public class Capes extends ModuleBase {
   public static volatile Capes INSTANCE;
   private static final Map<String, Identifier> CACHED_CAPE_TEXTURES = new ConcurrentHashMap<>();
   private volatile Identifier activeTexture;
   private volatile String lastRequestedCapeName = "";
   private int retryDelayTicks;

   public Capes() {
      super("Capes", "Visual");
      INSTANCE = this;
      Hooks.bool0("Capes.enabled", () -> INSTANCE != null && INSTANCE.isEnabled());
      Hooks.obj0("Capes.texture", () -> INSTANCE != null ? INSTANCE.getActiveTexture() : null);
      PerFrameEvents.register(ShaderCapes::frame);
   }

   @Override
   public void onEnable() {
      this.applyCapeSelection();
   }

   @Override
   public void onDisable() {
      this.activeTexture = null;
      this.lastRequestedCapeName = "";
      ShaderCapes.select("none");
   }

   @Override
   public void onTick() {
      String selectedCapeName = this.selectedCapeName();
      boolean selectedCapeHasNoTexture = this.activeTexture == null
         && !"none".equals(selectedCapeName)
         && !selectedCapeName.isEmpty();

      if (selectedCapeName.equals(this.lastRequestedCapeName)) {
         if (!selectedCapeHasNoTexture) {
            return;
         }

         this.retryDelayTicks++;
         if (this.retryDelayTicks < 40) {
            return;
         }
      }

      this.retryDelayTicks = 0;
      this.applyCapeSelection();
   }

   public Identifier getActiveTexture() {
      return this.activeTexture;
   }

   private String selectedCapeName() {
      Object selectedCape = this.getSetting("Cape", "none");
      return selectedCape != null ? selectedCape.toString() : "none";
   }

   private void applyCapeSelection() {
      String selectedCapeName = this.selectedCapeName();
      this.lastRequestedCapeName = selectedCapeName;
      this.activeTexture = null;

      if ("none".equals(selectedCapeName) || selectedCapeName.isEmpty()) {
         ShaderCapes.select("none");
      } else if (ShaderCapes.isShaderCape(selectedCapeName)) {
         this.activeTexture = ShaderCapes.select(selectedCapeName);
      } else {
         ShaderCapes.select("none");
         Identifier cachedTexture = CACHED_CAPE_TEXTURES.get(selectedCapeName);
         if (cachedTexture != null) {
            this.activeTexture = cachedTexture;
         } else {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null) {
               if (selectedCapeName.startsWith("custom_")) {
                  this.registerCustomCape(minecraft, selectedCapeName);
               } else {
                  this.registerBundledCape(minecraft, selectedCapeName);
               }
            }
         }
      }
   }

   private void registerBundledCape(Minecraft minecraft, String capeName) {
      String resourcePath = "capes/" + capeName + ".png";
      Identifier textureId = Clarity.createIdentifier("capes/" + capeName);

      try {
         InputStream imageStream = minecraft.getResourceManager().open(Clarity.createIdentifier(resourcePath));
         NativeImage image = NativeImage.read(imageStream);
         imageStream.close();
         Supplier<String> textureName = () -> capeName + "_cape";
         DynamicTexture texture = new DynamicTexture(textureName, image);
         TextureManager textureManager = minecraft.getTextureManager();
         textureManager.register(textureId, texture);
         CACHED_CAPE_TEXTURES.put(capeName, textureId);
         this.activeTexture = textureId;
      } catch (Throwable ignored) {
      }
   }

   private void registerCustomCape(Minecraft minecraft, String capeName) {
      String encodedCape = ClarityConfig.getCustomCapeUrl(capeName);
      if (encodedCape != null && !encodedCape.isEmpty()) {
         try {
            String base64Data = encodedCape.contains(",")
               ? encodedCape.substring(encodedCape.indexOf(',') + 1)
               : encodedCape;
            byte[] imageBytes = Base64.getDecoder().decode(base64Data.trim());
            ByteArrayInputStream imageStream = new ByteArrayInputStream(imageBytes);
            NativeImage image = NativeImage.read(imageStream);
            Identifier textureId = Clarity.createIdentifier("capes/" + capeName);
            Supplier<String> textureName = () -> capeName + "_custom_cape";
            DynamicTexture texture = new DynamicTexture(textureName, image);
            TextureManager textureManager = minecraft.getTextureManager();
            textureManager.register(textureId, texture);
            CACHED_CAPE_TEXTURES.put(capeName, textureId);
            this.activeTexture = textureId;
         } catch (Exception ignored) {
         }
      }
   }

   public static void forgetCachedCape(String capeName) {
      CACHED_CAPE_TEXTURES.remove(capeName);
   }
}
