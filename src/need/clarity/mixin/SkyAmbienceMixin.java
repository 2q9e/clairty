package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SkyRenderer.class})
public abstract class SkyAmbienceMixin {
   @Inject(
      method = {"extractRenderState(Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/state/SkyRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void ambience$overrideSkyColor(ClientLevel level, float partialTick, Camera camera, SkyRenderState renderState, CallbackInfo callbackInfo) {
      if (Modules.ambienceOverrideTime()) {
         long dayTimeTicks = Modules.ambienceDayTime();
         float dayFraction = (float)dayTimeTicks / 24000.0F;
         float angleDegrees = dayFraction * 360.0F;
         float sunAngleRadians = angleDegrees * (float) (Math.PI / 180.0);
         renderState.sunAngle = sunAngleRadians;
         renderState.moonAngle = sunAngleRadians + (float) Math.PI;
         renderState.starAngle = sunAngleRadians;
      }

      if (Modules.ambienceOverrideSkyColour()) {
         float[] skyColor = Modules.ambienceSkyColour();
         if (!Modules.ambienceSkyGradient()) {
            renderState.skyColor = toArgb(skyColor[0], skyColor[1], skyColor[2]);
         } else {
            float[] gradientColor = Modules.ambienceSkyGradientColour2();
            float cameraPitch = camera.xRot();
            float gradientFactor = (float)Math.max(0.0, Math.min(1.0, -cameraPitch / 90.0));
            renderState.skyColor = toArgb(
               lerp(skyColor[0], gradientColor[0], gradientFactor),
               lerp(skyColor[1], gradientColor[1], gradientFactor),
               lerp(skyColor[2], gradientColor[2], gradientFactor)
            );
         }
      }
   }

   private static int toArgb(float red, float green, float blue) {
      int redByte = Math.max(0, Math.min(255, (int)(red * 255.0F)));
      int greenByte = Math.max(0, Math.min(255, (int)(green * 255.0F)));
      int blueByte = Math.max(0, Math.min(255, (int)(blue * 255.0F)));
      return 0xFF000000 | redByte << 16 | greenByte << 8 | blueByte;
   }

   private static float lerp(float start, float end, float amount) {
      return start + (end - start) * amount;
   }
}
