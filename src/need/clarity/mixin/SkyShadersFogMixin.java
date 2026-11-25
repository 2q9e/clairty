package need.clarity.mixin;

import need.clarity.api.Modules;
import need.clarity.api.SkyApi;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({FogRenderer.class})
public abstract class SkyShadersFogMixin {
   @Inject(
      method = {"setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;"},
      at = {@At("RETURN")}
   )
   private void clarity$skyFog(Camera camera, int renderDistance, DeltaTracker deltaTracker, float partialTick,
      ClientLevel level, CallbackInfoReturnable<Vector4f> cir) {
      Vector4f color = cir.getReturnValue();
      if (color != null && SkyApi.matchFog() && SkyApi.wasActiveLastFrame() && !Modules.ambienceOverrideFogColour()) {
         String preset = SkyApi.preset();
         float[][] colors = SkyApi.colors();
         float[] horizon = SkyApi.horizon(preset, colors[0], colors[1]);
         color.set(horizon[0], horizon[1], horizon[2], color.w);
         cir.setReturnValue(color);
         }
   }
}
