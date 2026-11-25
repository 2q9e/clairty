package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Camera.class},
   priority = 900
)
public abstract class SmoothCameraMixin {
   @Shadow
   protected abstract void setRotation(float yaw, float pitch);

   @Shadow
   protected abstract void setPosition(Vec3 position);

   @Shadow
   public abstract float yRot();

   @Shadow
   public abstract float xRot();

   @Shadow
   public abstract Vec3 position();

   @Shadow
   public abstract boolean isDetached();

   @Shadow
   public abstract Entity entity();

   @Inject(
      method = {"setup(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;ZZF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"
      )}
   )
   private void clarity$smoothCamera(Level level, Entity entity, boolean detached, boolean thirdPerson, float partialTick, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.level != null && minecraft.player != null) {
         try {
            float[] smoothedRotation = Modules.smoothCameraSmooth(this.yRot(), this.xRot());
            if (smoothedRotation != null) {
               this.setRotation(smoothedRotation[0], smoothedRotation[1]);
            }
         } catch (Throwable ignored) {
         }
      }
   }

   @Inject(
      method = {"setup(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;ZZF)V"},
      at = {@At("RETURN")}
   )
   private void clarity$smoothCameraPosition(Level level, Entity entity, boolean detached, boolean thirdPerson, float partialTick, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      Entity cameraEntity = this.entity();
      if (minecraft != null && minecraft.level != null && minecraft.player != null && cameraEntity != null && this.isDetached()) {
         try {
            Vec3 smoothedPosition = Modules.smoothCameraPosition(this.position(), cameraEntity, partialTick);
            if (smoothedPosition != null) {
               this.setPosition(smoothedPosition);
            }
         } catch (Throwable ignored) {
            Modules.smoothCameraPosition(null, null, 0.0F);
         }
      } else {
         Modules.smoothCameraPosition(null, null, 0.0F);
      }
   }
}
