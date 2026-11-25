package need.clarity.mixin;

import java.nio.ByteBuffer;
import need.clarity.api.Modules;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({FogRenderer.class})
public abstract class FogAmbienceMixin {
   @Shadow
   private void updateBuffer(ByteBuffer buffer, int offset, Vector4f color, float environmentalStart, float environmentalEnd,
      float renderDistanceStart, float renderDistanceEnd, float skyEnd, float cloudEnd) {
   }

   @Inject(
      method = {"setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ambience$overrideFogColor(Camera camera, int renderDistance, DeltaTracker deltaTracker, float partialTick,
      ClientLevel level, CallbackInfoReturnable<Vector4f> cir) {
      Vector4f color = cir.getReturnValue();
      if (color != null && Modules.ambienceOverrideFogColour()) {
         float[] tint = Modules.ambienceFogColour();
         color.set(tint[0], tint[1], tint[2], 1.0F);
         cir.setReturnValue(color);
      }
   }

   @Redirect(
      method = {"setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"
      )
   )
   private void ambience$overrideFogDistance(FogRenderer renderer, ByteBuffer buffer, int offset, Vector4f color,
      float environmentalStart, float environmentalEnd, float renderDistanceStart, float renderDistanceEnd, float skyEnd, float cloudEnd) {
      if (Modules.ambienceOverrideFogDistance()) {
         float distance = Modules.ambienceFogDistanceChunks() * 16.0F;
         environmentalStart = 0.0F;
         environmentalEnd = distance;
         renderDistanceStart = 0.0F;
         renderDistanceEnd = distance;
         skyEnd = distance;
         cloudEnd = distance;
      }

      this.updateBuffer(buffer, offset, color, environmentalStart, environmentalEnd, renderDistanceStart, renderDistanceEnd, skyEnd, cloudEnd);
   }
}
