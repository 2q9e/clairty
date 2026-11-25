package need.clarity.modules.visual;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.function.Supplier;
import need.clarity.PerFrameEvents;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

public class EnchantGlint extends ModuleBase {
   private static final String DEFAULT_GLINT_COLOR = "#8040FF";
   private static final int DEFAULT_GLINT_RGB = 8_405_247;
   private static final Identifier[] GLINT_TEXTURES = {
      Identifier.withDefaultNamespace("textures/misc/enchanted_glint_item.png"),
      Identifier.withDefaultNamespace("textures/misc/enchanted_glint_armor.png"),
      Identifier.withDefaultNamespace("textures/misc/enchanted_glint_entity.png")
   };
   public static volatile EnchantGlint instance;

   private int appliedColorRgb = Integer.MIN_VALUE;
   private final DynamicTexture[] overriddenTextures;
   private boolean texturesInstalled;
   private int retryDelayTicks;

   public EnchantGlint() {
      super("Enchant Glint", "Visual");
      this.overriddenTextures = new DynamicTexture[GLINT_TEXTURES.length];
      this.texturesInstalled = false;
      this.retryDelayTicks = 0;
      instance = this;

      try {
         PerFrameEvents.register(this::onFrame);
      } catch (Throwable ignored) {
      }
   }

   private void onFrame() {
      if (!this.isEnabled() && this.texturesInstalled) {
         this.restoreOriginalTextures();
      }
   }

   @Override
   public void onEnable() {
      this.texturesInstalled = false;
      this.appliedColorRgb = Integer.MIN_VALUE;
      this.retryDelayTicks = 0;
   }

   @Override
   public void onDisable() {
      if (this.texturesInstalled) {
         this.restoreOriginalTextures();
      }
   }

   @Override
   public void onTick() {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.getTextureManager() == null) {
         return;
      }

      int selectedColorRgb = this.selectedColorRgb();
      boolean overrideWasReplaced = this.texturesInstalled && !this.areOverriddenTexturesInstalled(minecraft);
      if (!this.texturesInstalled || selectedColorRgb != this.appliedColorRgb || overrideWasReplaced) {
         if (this.retryDelayTicks > 0) {
            this.retryDelayTicks--;
            return;
         }

         if (!this.applyColor(selectedColorRgb)) {
            this.retryDelayTicks = 40;
         }
      }
   }

   private boolean areOverriddenTexturesInstalled(Minecraft minecraft) {
      TextureManager textureManager = minecraft.getTextureManager();
      for (int index = 0; index < GLINT_TEXTURES.length; index++) {
         DynamicTexture overriddenTexture = this.overriddenTextures[index];
         if (overriddenTexture != null && textureManager.getTexture(GLINT_TEXTURES[index]) != overriddenTexture) {
            return false;
         }
      }
      return true;
   }

   private int selectedColorRgb() {
      return ThemeColors.resolveRgb(this.getSetting("Glint Color", DEFAULT_GLINT_COLOR), DEFAULT_GLINT_RGB, false) & 0xFFFFFF;
   }

   private boolean applyColor(int colorRgb) {
      boolean anyTextureCreated = false;
      for (int index = 0; index < GLINT_TEXTURES.length; index++) {
         DynamicTexture overriddenTexture = this.createTintedTexture(GLINT_TEXTURES[index], colorRgb);
         this.overriddenTextures[index] = overriddenTexture;
         if (overriddenTexture != null) {
            anyTextureCreated = true;
         }
      }

      this.texturesInstalled = anyTextureCreated;
      this.appliedColorRgb = anyTextureCreated ? colorRgb : Integer.MIN_VALUE;
      return anyTextureCreated;
   }

   private void restoreOriginalTextures() {
      Minecraft minecraft = Minecraft.getInstance();
      TextureManager textureManager = minecraft.getTextureManager();
      for (int index = 0; index < GLINT_TEXTURES.length; index++) {
         if (this.overriddenTextures[index] != null) {
            NativeImage originalImage = this.readTextureImage(GLINT_TEXTURES[index]);
            if (originalImage != null) {
               try {
                  Supplier<String> textureName = () -> "glint";
                  DynamicTexture restoredTexture = new DynamicTexture(textureName, originalImage);
                  textureManager.register(GLINT_TEXTURES[index], restoredTexture);
               } catch (Throwable restoreError) {
                  try {
                     originalImage.close();
                  } catch (Throwable ignored) {
                  }
               }
            }

            this.overriddenTextures[index] = null;
         }
      }

      this.texturesInstalled = false;
      this.appliedColorRgb = Integer.MIN_VALUE;
   }

   private DynamicTexture createTintedTexture(Identifier textureId, int colorRgb) {
      NativeImage image = this.readTextureImage(textureId);
      if (image == null) {
         return null;
      }

      try {
         float tintRed = (colorRgb >> 16 & 0xFF) / 255.0F;
         float tintGreen = (colorRgb >> 8 & 0xFF) / 255.0F;
         float tintBlue = (colorRgb & 0xFF) / 255.0F;

         for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
               int originalArgb = image.getPixel(x, y);
               int alpha = originalArgb >>> 24 & 0xFF;
               float brightness = Math.max(
                  originalArgb >>> 16 & 0xFF,
                  Math.max(originalArgb >>> 8 & 0xFF, originalArgb & 0xFF)
               ) / 255.0F * 1.15F;
               int red = Math.min(255, Math.round(brightness * tintRed * 255.0F));
               int green = Math.min(255, Math.round(brightness * tintGreen * 255.0F));
               int blue = Math.min(255, Math.round(brightness * tintBlue * 255.0F));
               image.setPixel(x, y, alpha << 24 | red << 16 | green << 8 | blue);
            }
         }

         Supplier<String> textureName = () -> "clarity_glint";
         DynamicTexture tintedTexture = new DynamicTexture(textureName, image);
         Minecraft.getInstance().getTextureManager().register(textureId, tintedTexture);
         return tintedTexture;
      } catch (Throwable tintError) {
         try {
            image.close();
         } catch (Throwable ignored) {
         }
         return null;
      }
   }

   private NativeImage readTextureImage(Identifier textureId) {
      try {
         NativeImage image;
         try (InputStream inputStream = ((Resource)Minecraft.getInstance().getResourceManager().getResource(textureId).orElseThrow()).open()) {
            image = NativeImage.read(inputStream);
         }
         return image;
      } catch (Throwable readError) {
         return null;
      }
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static float[] getActiveGlintColor() {
      int rgb = instance != null ? instance.selectedColorRgb() : DEFAULT_GLINT_RGB;
      return new float[]{
         (rgb >> 16 & 0xFF) / 255.0F,
         (rgb >> 8 & 0xFF) / 255.0F,
         (rgb & 0xFF) / 255.0F
      };
   }
}
