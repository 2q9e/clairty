package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({LightTexture.class})
public abstract class LightmapAmbienceMixin {
   @ModifyArg(
      method = {"updateLightTexture(F)V"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
         ordinal = 0
      ),
      index = 0
   )
   private Vector3fc ambience$tintSkyLight(Vector3fc color) {
      return tint(color);
   }

   @ModifyArg(
      method = {"updateLightTexture(F)V"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
         ordinal = 1
      ),
      index = 0
   )
   private Vector3fc ambience$tintBlockLight(Vector3fc color) {
      return tint(color);
   }

   private static Vector3fc tint(Vector3fc color) {
      if (!Modules.ambienceOverrideLightmap() || color == null) {
         return color;
      }

      float[] tint = Modules.ambienceLightmapColour();
      return new Vector3f(color).mul(tint[0], tint[1], tint[2]);
   }
}
