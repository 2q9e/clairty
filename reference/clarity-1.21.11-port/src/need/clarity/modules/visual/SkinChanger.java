package need.clarity.modules.visual;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.Base64.Decoder;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import need.clarity.Clarity;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.ClientAsset.ResourceTexture;
import net.minecraft.core.ClientAsset.Texture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

public class SkinChanger extends ModuleBase {
   public static volatile SkinChanger a;
   private static final Map<String, Identifier> b;
   private volatile Identifier f;
   private volatile String g = "";
   private int h = 0;
   private int i = 0;

   public SkinChanger() {
      super("Skin Changer", "Visual");
      a = this;
   }

   @Override
   public void onEnable() {
      this.g = "";
      this.i = 0;
   }

   @Override
   public void onDisable() {
      this.f = null;
      this.g = "";
   }

   @Override
   public void onTick() {
      int updatedTickCount = this.h + 1;
      this.h = updatedTickCount;
      String selectedSkin = c();
      boolean isCustomSkin = selectedSkin.startsWith("custom_");
      boolean shouldRetryCustomSkinLoad;
      if (isCustomSkin && this.f == null && selectedSkin.equals(this.g)) {
         shouldRetryCustomSkinLoad = true;
      } else {
         shouldRetryCustomSkinLoad = false;
      }

      if (!selectedSkin.equals(this.g) || shouldRetryCustomSkinLoad && this.h >= this.i) {
         this.g = selectedSkin;
         this.f = null;
         if (isCustomSkin) {
            try {
               this.d(selectedSkin);
            } catch (Throwable ignoredSkinLoadFailure) {
            }

            if (this.f == null) {
               this.i = this.h + 40;
            }
         }
      }
   }

   public static PlayerSkin a(PlayerSkin originalSkin) {
      SkinChanger skinChanger = a;
      if (skinChanger != null && skinChanger.isEnabled() && originalSkin != null) {
         String copiedPlayerName = d();
         if (!copiedPlayerName.isEmpty()) {
            Minecraft minecraftClient = Minecraft.getInstance();
            if (minecraftClient != null && minecraftClient.player != null && minecraftClient.player.getGameProfile().name().equalsIgnoreCase(copiedPlayerName)) {
               return originalSkin;
            }

            return skinChanger.b(copiedPlayerName);
         }

         String selectedSkin = c();
         if ("default".equals(selectedSkin)) {
            return DefaultPlayerSkin.getDefaultSkin();
         } else {
            Identifier customSkinId = skinChanger.f;
            if (customSkinId == null) {
               return null;
            } else {
               ResourceTexture skinTexture = new ResourceTexture(customSkinId, customSkinId);
               Texture capeTexture = originalSkin.cape();
               Texture elytraTexture = originalSkin.elytra();
               PlayerModelType modelType = skinChanger.a(originalSkin.model());
               boolean secure = originalSkin.secure();
               return new PlayerSkin(skinTexture, capeTexture, elytraTexture, modelType, secure);
            }
         }
      } else {
         return null;
      }
   }

   private PlayerSkin b(String playerName) {
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient != null && minecraftClient.level != null && playerName != null && !playerName.isBlank()) {
         for (AbstractClientPlayer otherPlayer : minecraftClient.level.players()) {
            if (otherPlayer != minecraftClient.player && otherPlayer.getGameProfile().name().equalsIgnoreCase(playerName)) {
               return otherPlayer.getSkin();
            }
         }
      }

      return null;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private void d(String skinName) {
      Identifier cachedSkinId = b.get(skinName);
      if (cachedSkinId != null) {
         this.f = cachedSkinId;
      } else {
         String encodedSkinDataUrl = ClarityConfig.getCustomSkinUrl(skinName);
         if (encodedSkinDataUrl != null && !encodedSkinDataUrl.isEmpty()) {
            String base64Payload;
            if (encodedSkinDataUrl.contains(",")) {
               base64Payload = encodedSkinDataUrl.substring(encodedSkinDataUrl.indexOf(44) + 1);
            } else {
               base64Payload = encodedSkinDataUrl;
            }

            Decoder base64Decoder = Base64.getDecoder();
            String encodedImageData = base64Payload.trim();
            byte[] imageBytes = base64Decoder.decode(encodedImageData);

            Throwable imageReadFailure;
            try {
               label68: {
                  ByteArrayInputStream imageInputStream = new ByteArrayInputStream(imageBytes);
                  ByteArrayInputStream streamToClose = imageInputStream;

                  try {
                     NativeImage decodedSkinImage = NativeImage.read(streamToClose);
                     if (decodedSkinImage.getHeight() == 32 && decodedSkinImage.getWidth() == 64) {
                        decodedSkinImage = a(decodedSkinImage);
                     }

                     Identifier customSkinId = Clarity.createIdentifier("skins/" + skinName.toLowerCase(Locale.ROOT));
                     Supplier textureNameSupplier = () -> skinName + "_custom_skin";
                     DynamicTexture dynamicTexture = new DynamicTexture(textureNameSupplier, decodedSkinImage);
                     TextureManager textureManager = Minecraft.getInstance().getTextureManager();
                     textureManager.register(customSkinId, dynamicTexture);
                     b.put(skinName, customSkinId);
                     this.f = customSkinId;
                  } catch (Throwable imageRegistrationFailure) {
                     imageReadFailure = imageRegistrationFailure;

                     try {
                        streamToClose.close();
                     } catch (Throwable ignoredStreamCloseFailure) {
                        imageRegistrationFailure.addSuppressed(ignoredStreamCloseFailure);
                     }
                     break label68;
                  }

                  imageInputStream.close();
                  return;
               }
            } catch (IOException imageCloseFailure) {
               return;
            }

            try {
               throw imageReadFailure;
            } catch (IOException ignoredImageIoFailure) {
            } catch (Throwable unexpectedImageFailure) {
               throw sneakyThrow(unexpectedImageFailure);
            }
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws T {
      throw (T)throwable;
   }

   private static NativeImage a(NativeImage legacySkinImage) {
      NativeImage expandedSkinImage = new NativeImage(64, 64, true);
      NativeImage destinationImage = expandedSkinImage;

      for (int rowIndex = 0; rowIndex < 32; rowIndex++) {
         for (int columnIndex = 0; columnIndex < 64; columnIndex++) {
            destinationImage.setPixel(columnIndex, rowIndex, legacySkinImage.getPixel(columnIndex, rowIndex));
         }
      }

      a(destinationImage, 4, 16, 20, 48, 4, 4);
      a(destinationImage, 8, 16, 24, 48, 4, 4);
      a(destinationImage, 0, 20, 24, 52, 4, 12);
      a(destinationImage, 4, 20, 20, 52, 4, 12);
      a(destinationImage, 8, 20, 16, 52, 4, 12);
      a(destinationImage, 12, 20, 28, 52, 4, 12);
      a(destinationImage, 44, 16, 36, 48, 4, 4);
      a(destinationImage, 48, 16, 40, 48, 4, 4);
      a(destinationImage, 40, 20, 40, 52, 4, 12);
      a(destinationImage, 44, 20, 36, 52, 4, 12);
      a(destinationImage, 48, 20, 32, 52, 4, 12);
      a(destinationImage, 52, 20, 44, 52, 4, 12);
      legacySkinImage.close();
      return destinationImage;
   }

   private static void a(NativeImage image, int sourceX, int sourceY, int destinationX, int destinationY, int width, int height) {
      for (int rowOffset = 0; rowOffset < height; rowOffset++) {
         for (int columnOffset = 0; columnOffset < width; columnOffset++) {
            image.setPixel(destinationX + width - 1 - columnOffset, destinationY + rowOffset, image.getPixel(sourceX + columnOffset, sourceY + rowOffset));
         }
      }
   }

   private PlayerModelType a(PlayerModelType originalModelType) {
      String modelSetting = this.getSetting("Model", "Auto");
      if ("Slim".equals(modelSetting)) {
         return PlayerModelType.SLIM;
      } else {
         return "Wide".equals(modelSetting) ? PlayerModelType.WIDE : originalModelType;
      }
   }

   public static boolean a() {
      boolean enabled;
      if (a != null && a.isEnabled()) {
         enabled = true;
      } else {
         enabled = false;
      }

      return enabled;
   }

   public Identifier b() {
      return this.f;
   }

   public static String c() {
      if (a == null) {
         return "none";
      } else {
         Object configuredSkinValue = a.getSetting("Skin", "none");
         String selectedSkin;
         if (configuredSkinValue != null) {
            selectedSkin = configuredSkinValue.toString();
         } else {
            selectedSkin = "none";
         }

         return selectedSkin;
      }
   }

   public static String d() {
      if (a == null) {
         return "";
      } else {
         String copyPlayerSetting = a.getSetting("Copy Player", "");
         String playerName;
         if (copyPlayerSetting == null) {
            playerName = "";
         } else {
            playerName = copyPlayerSetting.trim();
         }

         return playerName;
      }
   }

   public static void a(String skinName) {
      b.remove(skinName);
   }

   static {
      ConcurrentHashMap skinCache = new ConcurrentHashMap();
      b = skinCache;
   }
}
