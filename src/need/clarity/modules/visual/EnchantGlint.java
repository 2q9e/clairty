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
   private static final String b = "#8040FF";
   private static final Identifier[] c;
   public static volatile EnchantGlint a;
   private int d = Integer.MIN_VALUE;
   private final DynamicTexture[] e;
   private boolean f;
   private int g;

   public EnchantGlint() {
      super("Enchant Glint", "Visual");
      this.e = new DynamicTexture[c.length];
      this.f = false;
      this.g = 0;
      a = this;

      try {
         PerFrameEvents.register(this::a);
      } catch (Throwable var1) {
      }
   }

   private void a() {
      if (!this.isEnabled() && this.f) {
         this.c();
      }
   }

   @Override
   public void onEnable() {
      this.f = false;
      this.d = Integer.MIN_VALUE;
      this.g = 0;
   }

   @Override
   public void onDisable() {
      if (this.f) {
         this.c();
      }
   }

   @Override
   public void onTick() {
      if (this.isEnabled()) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4 != null && var4.getTextureManager() != null) {
            int var5 = this.b();
            boolean var28;
            if (this.f && !this.a(var4)) {
               var28 = true;
            } else {
               var28 = false;
            }

            if (!this.f || var5 != this.d || var28) {
               if (this.g > 0) {
                  int var32 = this.g - 1;
                  this.g = var32;
                  return;
               }

               if (!this.a(var5)) {
                  this.g = 40;
               }
            }
         }
      }
   }

   private boolean a(Minecraft var1) {
      for (int var5 = 0; var5 < c.length; var5++) {
         if (this.e[var5] != null && var1.getTextureManager().getTexture(c[var5]) != this.e[var5]) {
            return false;
         }
      }

      return true;
   }

   private int b() {
      return ThemeColors.resolveRgb(this.getSetting("Glint Color", "#8040FF"), 8405247, false) & 16777215;
   }

   private boolean a(int var1) {
      boolean var5 = false;

      for (int var6 = 0; var6 < c.length; var6++) {
         DynamicTexture var7 = this.a(c[var6], var1);
         this.e[var6] = var7;
         if (var7 != null) {
            var5 = true;
         }
      }

      this.f = var5;
      int var25;
      if (var5) {
         var25 = var1;
      } else {
         var25 = Integer.MIN_VALUE;
      }

      this.d = var25;
      return var5;
   }

   private void c() {
      Minecraft var6 = Minecraft.getInstance();

      for (int var7 = 0; var7 < c.length; var7++) {
         if (this.e[var7] != null) {
            NativeImage var8 = this.a(c[var7]);
            if (var8 != null) {
               try {
                  TextureManager var10000 = var6.getTextureManager();
                  Identifier var10001 = c[var7];
                  Supplier var4 = () -> "glint";
                  DynamicTexture var38 = new DynamicTexture(var4, var8);
                  var10000.register(var10001, var38);
               } catch (Throwable var40) {
                  try {
                     var8.close();
                  } catch (Throwable var39) {
                  }
               }
            }

            this.e[var7] = null;
         }
      }

      this.f = false;
      this.d = Integer.MIN_VALUE;
   }

   private DynamicTexture a(Identifier var1, int var2) {
      NativeImage var9 = this.a(var1);
      if (var9 == null) {
         return null;
      } else {
         try {
            float var10 = (var2 >> 16 & 0xFF) / 255.0F;
            float var11 = (var2 >> 8 & 0xFF) / 255.0F;
            float var12 = (var2 & 0xFF) / 255.0F;

            for (int var13 = 0; var13 < var9.getHeight(); var13++) {
               for (int var14 = 0; var14 < var9.getWidth(); var14++) {
                  int var15 = var9.getPixel(var14, var13);
                  int var10000 = var15 >>> 24 & 0xFF;
                  float var20 = Math.max(var15 >>> 16 & 0xFF, Math.max(var15 >>> 8 & 0xFF, var15 & 0xFF)) / 255.0F * 1.15F;
                  int var105 = Math.round(var20 * var10 * 255.0F);
                  int var21 = Math.min(255, var105);
                  int var109 = Math.round(var20 * var11 * 255.0F);
                  int var22 = Math.min(255, var109);
                  int var113 = Math.round(var20 * var12 * 255.0F);
                  int var23 = Math.min(255, var113);
                  int var129 = var10000 << 24 | var21 << 16 | var22 << 8 | var23;
                  var9.setPixel(var14, var13, var129);
               }
            }

            Supplier var124 = () -> "clarity_glint";
            DynamicTexture var74 = new DynamicTexture(var124, var9);
            Minecraft.getInstance().getTextureManager().register(var1, var74);
            return var74;
         } catch (Throwable var141) {
            try {
               var9.close();
            } catch (Throwable var140) {
            }

            return null;
         }
      }
   }

   private NativeImage a(Identifier var1) {
      try {
         NativeImage var5;
         try (InputStream var4 = ((Resource)Minecraft.getInstance().getResourceManager().getResource(var1).orElseThrow()).open()) {
            var5 = NativeImage.read(var4);
         }

         return var5;
      } catch (Throwable var30) {
         return null;
      }
   }

   public static boolean isActive() {
      boolean var3;
      if (a != null && a.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }

   public static float[] getActiveGlintColor() {
      EnchantGlint var4 = a;
      int var8;
      if (var4 != null) {
         var8 = var4.b();
      } else {
         var8 = 8405247;
      }

      float[] var10 = new float[3];
      float var16 = (var8 >> 16 & 0xFF) / 255.0F;
      var10[0] = var16;
      float var21 = (var8 >> 8 & 0xFF) / 255.0F;
      var10[1] = var21;
      float var25 = (var8 & 0xFF) / 255.0F;
      var10[2] = var25;
      return var10;
   }

   static {
      Identifier[] var3 = new Identifier[3];
      Identifier var6 = Identifier.withDefaultNamespace("textures/misc/enchanted_glint_item.png");
      var3[0] = var6;
      Identifier var8 = Identifier.withDefaultNamespace("textures/misc/enchanted_glint_armor.png");
      var3[1] = var8;
      Identifier var10 = Identifier.withDefaultNamespace("textures/misc/enchanted_glint_entity.png");
      var3[2] = var10;
      c = var3;
   }
}
