package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Level.class})
public abstract class ClientLevelAmbienceMixin {
   @Inject(
      method = {"getDayTime()J"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ambience$overrideDayTime(CallbackInfoReturnable<Long> var1) {
      if (((Object)this) instanceof ClientLevel && Modules.ambienceOverrideTime()) {
         var1.setReturnValue(Modules.ambienceDayTime());
      }
   }

   @Inject(
      method = {"getRainLevel(F)F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ambience$overrideRainLevel(float var1, CallbackInfoReturnable<Float> var2) {
      if (((Object)this) instanceof ClientLevel) {
         if (Modules.ambienceOverrideWeather()) {
            var2.setReturnValue("Clear".equals(Modules.ambienceWeatherMode()) ? 0.0F : 1.0F);
         }
      }
   }

   @Inject(
      method = {"getThunderLevel(F)F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ambience$overrideThunderLevel(float var1, CallbackInfoReturnable<Float> var2) {
      if (((Object)this) instanceof ClientLevel) {
         if (Modules.ambienceOverrideWeather()) {
            var2.setReturnValue("Thunder".equals(Modules.ambienceWeatherMode()) ? 1.0F : 0.0F);
         }
      }
   }
}
