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
   private void ambience$overrideSkyColor(ClientLevel var1, float var2, Camera var3, SkyRenderState var4, CallbackInfo var5) {
      if (Modules.ambienceOverrideTime()) {
         long var6 = Modules.ambienceDayTime();
         float var8 = (float)var6 / 24000.0F;
         float var9 = var8 * 360.0F;
         float var10 = var9 * (float) (Math.PI / 180.0);
         var4.sunAngle = var10;
         var4.moonAngle = var10 + (float) Math.PI;
         var4.starAngle = var10;
      }

      if (Modules.ambienceOverrideSkyColour()) {
         float[] var11 = Modules.ambienceSkyColour();
         if (!Modules.ambienceSkyGradient()) {
            var4.skyColor = toArgb(var11[0], var11[1], var11[2]);
         } else {
            float[] var7 = Modules.ambienceSkyGradientColour2();
            float var12 = var3.xRot();
            float var13 = (float)Math.max(0.0, Math.min(1.0, -var12 / 90.0));
            var4.skyColor = toArgb(lerp(var11[0], var7[0], var13), lerp(var11[1], var7[1], var13), lerp(var11[2], var7[2], var13));
         }
      }
   }

   private static int toArgb(float var0, float var1, float var2) {
      int var3 = Math.max(0, Math.min(255, (int)(var0 * 255.0F)));
      int var4 = Math.max(0, Math.min(255, (int)(var1 * 255.0F)));
      int var5 = Math.max(0, Math.min(255, (int)(var2 * 255.0F)));
      return 0xFF000000 | var3 << 16 | var4 << 8 | var5;
   }

   private static float lerp(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }
}
