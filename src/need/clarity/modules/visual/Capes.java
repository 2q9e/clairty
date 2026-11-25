package need.clarity.modules.visual;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;
import java.util.Base64.Decoder;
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
   private static final Map<String, Identifier> a;
   private volatile Identifier b;
   private volatile String c = "";
   private int d = 0;

   public Capes() {
      super("Capes", "Visual");
      INSTANCE = this;
      Hooks.bool0("Capes.enabled", () -> {
         boolean var3;
         if (INSTANCE != null && INSTANCE.isEnabled()) {
            var3 = true;
         } else {
            var3 = false;
         }

         return var3;
      });
      Hooks.obj0("Capes.texture", () -> {
         Identifier var1;
         if (INSTANCE != null) {
            var1 = INSTANCE.getActiveTexture();
         } else {
            var1 = null;
         }

         return var1;
      });
      PerFrameEvents.register(ShaderCapes::frame);
   }

   @Override
   public void onEnable() {
      this.b();
   }

   @Override
   public void onDisable() {
      this.b = null;
      this.c = "";
      ShaderCapes.select("none");
   }

   @Override
   public void onTick() {
      String var4 = this.a();
      boolean var19;
      if (this.b == null && !"none".equals(var4) && !var4.isEmpty()) {
         var19 = true;
      } else {
         var19 = false;
      }

      if (var4.equals(this.c)) {
         if (!var19) {
            return;
         }

         int var23 = this.d + 1;
         this.d = var23;
         if (var23 < 40) {
            return;
         }
      }

      this.d = 0;
      this.b();
   }

   public Identifier getActiveTexture() {
      return this.b;
   }

   private String a() {
      Object var4 = this.getSetting("Cape", "none");
      String var8;
      if (var4 != null) {
         var8 = var4.toString();
      } else {
         var8 = "none";
      }

      return var8;
   }

   private void b() {
      String var4 = this.a();
      this.c = var4;
      this.b = null;
      if ("none".equals(var4) || var4.isEmpty()) {
         ShaderCapes.select("none");
      } else if (ShaderCapes.isShaderCape(var4)) {
         this.b = ShaderCapes.select(var4);
      } else {
         ShaderCapes.select("none");
         Identifier var5 = a.get(var4);
         if (var5 != null) {
            this.b = var5;
         } else {
            Minecraft var6 = Minecraft.getInstance();
            if (var6 != null) {
               if (var4.startsWith("custom_")) {
                  this.b(var6, var4);
               } else {
                  this.a(var6, var4);
               }
            }
         }
      }
   }

   private void a(Minecraft var1, String var2) {
      String var7 = "capes/" + var2 + ".png";
      Identifier var8 = Clarity.createIdentifier("capes/" + var2);

      try {
         InputStream var9 = var1.getResourceManager().open(Clarity.createIdentifier(var7));
         NativeImage var10000 = NativeImage.read(var9);
         var9.close();
         Supplier var33 = () -> var2 + "_cape";
         NativeImage var6 = var10000;
         DynamicTexture var22 = new DynamicTexture(var33, var6);
         TextureManager var24 = var1.getTextureManager();
         var24.register(var8, var22);
         a.put(var2, var8);
         this.b = var8;
      } catch (Throwable var35) {
      }
   }

   private void b(Minecraft var1, String var2) {
      String var7 = ClarityConfig.getCustomCapeUrl(var2);
      if (var7 != null && !var7.isEmpty()) {
         try {
            String var20;
            if (var7.contains(",")) {
               var20 = var7.substring(var7.indexOf(44) + 1);
            } else {
               var20 = var7;
            }

            Decoder var21 = Base64.getDecoder();
            String var39 = var20.trim();
            byte[] var44 = var21.decode(var39);
            ByteArrayInputStream var23 = new ByteArrayInputStream(var44);
            NativeImage var10000 = NativeImage.read(var23);
            Identifier var11 = Clarity.createIdentifier("capes/" + var2);
            Supplier var46 = () -> var2 + "_custom_cape";
            NativeImage var6 = var10000;
            DynamicTexture var28 = new DynamicTexture(var46, var6);
            TextureManager var30 = var1.getTextureManager();
            var30.register(var11, var28);
            a.put(var2, var11);
            this.b = var11;
         } catch (Exception var48) {
         }
      }
   }

   public static void a(String var0) {
      a.remove(var0);
   }

   static {
      ConcurrentHashMap var0 = new ConcurrentHashMap();
      a = var0;
   }
}
