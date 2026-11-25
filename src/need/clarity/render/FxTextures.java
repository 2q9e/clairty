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

   public static Identifier get(String resourceName) {
      if (CACHE.containsKey(resourceName)) {
         return CACHE.get(resourceName);
      } else {
         Identifier dynamicTextureId = Identifier.fromNamespaceAndPath("clarity", "fxdyn/" + resourceName);

         try {
            Identifier registeredTextureId;
            try (InputStream resourceStream = FxTextures.class.getResourceAsStream("/assets/clarity/textures/fx/" + resourceName + ".png")) {
               if (resourceStream == null) {
                  CACHE.put(resourceName, null);
                  return null;
               }

               NativeImage image = NativeImage.read(resourceStream);
               TextureManager textureManager = Minecraft.getInstance().getTextureManager();
               Supplier<String> textureName = () -> "clarity_fx_" + resourceName;
               DynamicTexture dynamicTexture = new DynamicTexture(textureName, image);
               textureManager.register(dynamicTextureId, dynamicTexture);
               CACHE.put(resourceName, dynamicTextureId);
               registeredTextureId = dynamicTextureId;
            }

            return registeredTextureId;
         } catch (Throwable ignored) {
            CACHE.put(resourceName, null);
            return null;
         }
      }
   }

   static {
      CACHE = new HashMap<>();
   }
}
