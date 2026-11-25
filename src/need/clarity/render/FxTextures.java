package need.clarity.render;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public final class FxTextures {
   private static final Map<String, Identifier> CACHE;

   private FxTextures() {
   }

   public static Identifier get(String var0) {
      if (CACHE.containsKey(var0)) {
         return CACHE.get(var0);
      } else {
         Identifier var6 = Identifier.fromNamespaceAndPath("clarity", "fxdyn/" + var0);

         try {
            Identifier var9;
            try (InputStream var7 = FxTextures.class.getResourceAsStream("/assets/clarity/textures/fx/" + var0 + ".png")) {
               if (var7 == null) {
                  CACHE.put(var0, null);
                  return null;
               }

               NativeImage var10000 = NativeImage.read(var7);
               TextureManager var19 = Minecraft.getInstance().getTextureManager();
               Supplier var58 = () -> "clarity_fx_" + var0;
               NativeImage var5 = var10000;
               DynamicTexture var3 = new DynamicTexture(var58, var5);
               var19.register(var6, var3);
               CACHE.put(var0, var6);
               var9 = var6;
            }

            return var9;
         } catch (Throwable var65) {
            CACHE.put(var0, null);
            return null;
         }
      }
   }

   static {
      HashMap var0 = new HashMap();
      CACHE = var0;
   }
}
