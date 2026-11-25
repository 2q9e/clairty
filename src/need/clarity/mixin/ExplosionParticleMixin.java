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
   private void clarity$noTrackedExplosionParticles(
      Vec3 explosionPosition,
      float explosionRadius,
      int particleCount,
      WeightedList<?> particles,
      CallbackInfo callbackInfo
   ) {
      if (Modules.noRenderHideExplosionAt(explosionPosition.x, explosionPosition.y, explosionPosition.z)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"explode"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noExplosionParticles(
      Entity entity,
      DamageSource damageSource,
      ExplosionDamageCalculator damageCalculator,
      double x,
      double y,
      double z,
      float power,
      boolean createsFire,
      ExplosionInteraction interaction,
      ParticleOptions smallExplosionParticle,
      ParticleOptions largeExplosionParticle,
      WeightedList<?> particles,
      Holder<?> soundEvent,
      CallbackInfo callbackInfo
   ) {
      if (Modules.noRenderExplosion()) {
         callbackInfo.cancel();
      }
   }
}
