package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientLevel.class})
public class ExplosionParticleMixin {
   @Inject(
      method = {"trackExplosionEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noTrackedExplosionParticles(Vec3 var1, float var2, int var3, WeightedList<?> var4, CallbackInfo var5) {
      if (Modules.noRenderHideExplosionAt(var1.x, var1.y, var1.z)) {
         var5.cancel();
      }
   }

   @Inject(
      method = {"explode"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noExplosionParticles(
      Entity var1,
      DamageSource var2,
      ExplosionDamageCalculator var3,
      double var4,
      double var6,
      double var8,
      float var10,
      boolean var11,
      ExplosionInteraction var12,
      ParticleOptions var13,
      ParticleOptions var14,
      WeightedList<?> var15,
      Holder<?> var16,
      CallbackInfo var17
   ) {
      if (Modules.noRenderExplosion()) {
         var17.cancel();
      }
   }
}
