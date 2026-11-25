package need.clarity.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import need.clarity.api.Modules;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({ClientPacketListener.class})
public class ExplosionPacketMixin {
   @WrapWithCondition(
      method = {"handleExplosion"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
      )}
   )
   private boolean clarity$explosionEmitter(
      ClientLevel var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13
   ) {
      return !Modules.noRenderHideExplosionAt(var3, var5, var7);
   }
}
