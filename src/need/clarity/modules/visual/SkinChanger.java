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
      int var34 = this.h + 1;
      this.h = var34;
      String var3 = c();
      boolean var4 = var3.startsWith("custom_");
      boolean var15;
      if (var4 && this.f == null && var3.equals(this.g)) {
         var15 = true;
      } else {
         var15 = false;
      }

      if (!var3.equals(this.g) || var15 && this.h >= this.i) {
         this.g = var3;
         this.f = null;
         if (var4) {
            try {
               this.d(var3);
            } catch (Throwable var50) {
            }

            if (this.f == null) {
               this.i = this.h + 40;
            }
         }
      }
   }

   public static PlayerSkin a(PlayerSkin var0) {
      SkinChanger var8 = a;
      if (var8 != null && var8.isEnabled() && var0 != null) {
         String var9 = d();
         if (!var9.isEmpty()) {
            Minecraft var11 = Minecraft.getInstance();
            if (var11 != null && var11.player != null && var11.player.getGameProfile().name().equalsIgnoreCase(var9)) {
               return var0;
            }

            return var8.b(var9);
         }

         String var44 = c();
         if ("default".equals(var44)) {
            return DefaultPlayerSkin.getDefaultSkin();
         } else {
            Identifier var11 = var8.f;
            if (var11 == null) {
               return null;
            } else {
               ResourceTexture var32 = new ResourceTexture(var11, var11);
               Texture var38 = var0.cape();
               Texture var39 = var0.elytra();
               PlayerModelType var40 = var8.a(var0.model());
               boolean var43 = var0.secure();
               return new PlayerSkin(var32, var38, var39, var40, var43);
            }
         }
      } else {
         return null;
      }
   }

   private PlayerSkin b(String var1) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5 != null && var5.level != null && var1 != null && !var1.isBlank()) {
         for (AbstractClientPlayer var6 : var5.level.players()) {
            if (var6 != var5.player && var6.getGameProfile().name().equalsIgnoreCase(var1)) {
               return var6.getSkin();
            }
         }
      }

      return null;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private void d(String var1) {
      Identifier var6 = b.get(var1);
      if (var6 != null) {
         this.f = var6;
      } else {
         String var7 = ClarityConfig.getCustomSkinUrl(var1);
         if (var7 != null && !var7.isEmpty()) {
            String var25;
            if (var7.contains(",")) {
               var25 = var7.substring(var7.indexOf(44) + 1);
            } else {
               var25 = var7;
            }

            Decoder var26 = Base64.getDecoder();
            String var58 = var25.trim();
            byte[] var9 = var26.decode(var58);

            Throwable var76;
            try {
               label68: {
                  ByteArrayInputStream var28 = new ByteArrayInputStream(var9);
                  ByteArrayInputStream var10 = var28;

                  try {
                     NativeImage var11 = NativeImage.read(var10);
                     if (var11.getHeight() == 32 && var11.getWidth() == 64) {
                        var11 = a(var11);
                     }

                     Identifier var12 = Clarity.createIdentifier("skins/" + var1.toLowerCase(Locale.ROOT));
                     Supplier var70 = () -> var1 + "_custom_skin";
                     DynamicTexture var41 = new DynamicTexture(var70, var11);
                     TextureManager var43 = Minecraft.getInstance().getTextureManager();
                     var43.register(var12, var41);
                     b.put(var1, var12);
                     this.f = var12;
                  } catch (Throwable var79) {
                     var76 = var79;

                     try {
                        var10.close();
                     } catch (Throwable var80) {
                        var79.addSuppressed(var80);
                     }
                     break label68;
                  }

                  var28.close();
                  return;
               }
            } catch (IOException var81) {
               return;
            }

            try {
               throw var76;
            } catch (IOException var78) {
            } catch (Throwable var82) {
               throw sneakyThrow(var82);
            }
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws T {
      throw (T)throwable;
   }

   private static NativeImage a(NativeImage var0) {
      NativeImage var1 = new NativeImage(64, 64, true);
      NativeImage var7 = var1;

      for (int var8 = 0; var8 < 32; var8++) {
         for (int var9 = 0; var9 < 64; var9++) {
            var7.setPixel(var9, var8, var0.getPixel(var9, var8));
         }
      }

      a(var7, 4, 16, 20, 48, 4, 4);
      a(var7, 8, 16, 24, 48, 4, 4);
      a(var7, 0, 20, 24, 52, 4, 12);
      a(var7, 4, 20, 20, 52, 4, 12);
      a(var7, 8, 20, 16, 52, 4, 12);
      a(var7, 12, 20, 28, 52, 4, 12);
      a(var7, 44, 16, 36, 48, 4, 4);
      a(var7, 48, 16, 40, 48, 4, 4);
      a(var7, 40, 20, 40, 52, 4, 12);
      a(var7, 44, 20, 36, 52, 4, 12);
      a(var7, 48, 20, 32, 52, 4, 12);
      a(var7, 52, 20, 44, 52, 4, 12);
      var0.close();
      return var7;
   }

   private static void a(NativeImage var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      for (int var14 = 0; var14 < var6; var14++) {
         for (int var15 = 0; var15 < var5; var15++) {
            var0.setPixel(var3 + var5 - 1 - var15, var4 + var14, var0.getPixel(var1 + var15, var2 + var14));
         }
      }
   }

   private PlayerModelType a(PlayerModelType var1) {
      String var5 = this.getSetting("Model", "Auto");
      if ("Slim".equals(var5)) {
         return PlayerModelType.SLIM;
      } else {
         return "Wide".equals(var5) ? PlayerModelType.WIDE : var1;
      }
   }

   public static boolean a() {
      boolean var3;
      if (a != null && a.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }

   public Identifier b() {
      return this.f;
   }

   public static String c() {
      if (a == null) {
         return "none";
      } else {
         Object var3 = a.getSetting("Skin", "none");
         String var8;
         if (var3 != null) {
            var8 = var3.toString();
         } else {
            var8 = "none";
         }

         return var8;
      }
   }

   public static String d() {
      if (a == null) {
         return "";
      } else {
         String var3 = a.getSetting("Copy Player", "");
         String var9;
         if (var3 == null) {
            var9 = "";
         } else {
            var9 = var3.trim();
         }

         return var9;
      }
   }

   public static void a(String var0) {
      b.remove(var0);
   }

   static {
      ConcurrentHashMap var0 = new ConcurrentHashMap();
      b = var0;
   }
}
