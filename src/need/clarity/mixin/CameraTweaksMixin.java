package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Camera.class})
public abstract class CameraTweaksMixin {
   @Shadow
   @Nullable
   private Entity entity;

   @Shadow
   protected abstract void move(float x, float y, float z);

   @Shadow
   private float getMaxZoom(float requestedDistance) {
      throw new AssertionError();
   }

   @Inject(
      method = {"setup(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;ZZF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"
      )},
      cancellable = true
   )
   private void clarity$cameraTweaks(Level level, Entity cameraEntity, boolean detached, boolean thirdPerson, float partialTick, CallbackInfo ci) {
      if (Modules.cameraTweaksActive()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null && !minecraft.options.getCameraType().isFirstPerson()) {
            float scaleFactor = 1.0F;
            if (this.entity instanceof LivingEntity livingEntity) {
               scaleFactor = livingEntity.getScale() * (float)livingEntity.getAttributeValue(Attributes.CAMERA_DISTANCE) / 4.0F;
            }

            if (this.entity != null && this.entity.isPassenger() && this.entity.getVehicle() instanceof LivingEntity vehicle) {
               float vehicleDistance = vehicle.getScale() * (float)vehicle.getAttributeValue(Attributes.CAMERA_DISTANCE);
               if (vehicleDistance / 4.0F > scaleFactor) {
                  scaleFactor = vehicleDistance / 4.0F;
               }
            }

            float requestedDistance = Modules.cameraTweaksCustomEnabled() ? Modules.cameraTweaksCustomDistance() : 4.0F;
            float cameraDistance = requestedDistance * scaleFactor;
            boolean noClip = Modules.cameraTweaksNoClip();
            this.move(noClip ? -cameraDistance : -this.getMaxZoom(cameraDistance), 0.0F, 0.0F);
            ci.cancel();
         }
      }
   }
}
