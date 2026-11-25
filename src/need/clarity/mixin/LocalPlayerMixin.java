package need.clarity.mixin;

import need.clarity.LocalPlayerRotationState;
import need.clarity.api.Modules;
import need.clarity.api.Rotation;
import need.clarity.sec.Diag;
import need.clarity.util.RotationGcd;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LocalPlayer.class})
public abstract class LocalPlayerMixin {
   @Shadow
   public float yBob;
   @Shadow
   public float yBobO;
   @Shadow
   public float xBob;
   @Shadow
   public float xBobO;
   @Unique
   private boolean cl$silentApplied;
   @Unique
   private float cl$tickServerYaw;
   @Unique
   private float cl$tickServerPitch;
   @Unique
   private float cl$sYaw;
   @Unique
   private float cl$sPitch;
   @Unique
   private float cl$sRenderYaw;
   @Unique
   private float cl$sRenderPitch;
   @Unique
   private float cl$sHeadYaw;
   @Unique
   private float cl$sBodyYaw;
   @Unique
   private boolean cl$haveLast;
   @Unique
   private float cl$lastYaw;
   @Unique
   private float cl$lastPitch;
   @Unique
   private static final float cl$BODY_FOLLOW = 0.22F;
   @Unique
   private static final float cl$MAX_HEAD_YAW = 50.0F;
   @Unique
   private long cl$lastSendDiag;

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void cl$silentRotationHead(CallbackInfo callbackInfo) {
      this.cl$silentApplied = false;
      LocalPlayerRotationState.silentActive = false;
      LocalPlayer localPlayer = (LocalPlayer)(Object)this;
      if (!Rotation.hasSilentRotation()) {
         this.cl$haveLast = true;
         this.cl$lastYaw = localPlayer.getYRot();
         this.cl$lastPitch = localPlayer.getXRot();
      } else {
         if (!this.cl$haveLast) {
            this.cl$lastYaw = localPlayer.getYRot();
            this.cl$lastPitch = localPlayer.getXRot();
            this.cl$haveLast = true;
         }

         float silentServerYaw = Rotation.getSilentServerYaw();
         float silentServerPitch = Mth.clamp(Rotation.getSilentServerPitch(), -90.0F, 90.0F);
         if (Float.isFinite(silentServerYaw) && Float.isFinite(silentServerPitch)) {
            if (RotationGcd.enabled()) {
               this.cl$tickServerYaw = RotationGcd.snapYaw(this.cl$lastYaw, silentServerYaw);
               this.cl$tickServerPitch = RotationGcd.snapPitch(this.cl$lastPitch, silentServerPitch);
            } else {
               this.cl$tickServerYaw = silentServerYaw;
               this.cl$tickServerPitch = silentServerPitch;
            }

            this.cl$lastYaw = this.cl$tickServerYaw;
            this.cl$lastPitch = this.cl$tickServerPitch;
            Rotation.commitSnappedRotation(this.cl$tickServerYaw, this.cl$tickServerPitch);
            this.cl$sYaw = localPlayer.getYRot();
            this.cl$sPitch = localPlayer.getXRot();
            this.cl$sRenderYaw = this.yBob;
            this.cl$sRenderPitch = this.xBob;
            this.cl$sHeadYaw = localPlayer.yHeadRot;
            this.cl$sBodyYaw = localPlayer.yBodyRot;
            LocalPlayerRotationState.tickServerYaw = this.cl$tickServerYaw;
            LocalPlayerRotationState.tickServerPitch = this.cl$tickServerPitch;
            LocalPlayerRotationState.realYaw = this.cl$sYaw;
            LocalPlayerRotationState.silentActive = true;
            LocalPlayerRotationState.tickServerTick = localPlayer.tickCount;
            Modules.serverRotationsCaptureLast(Modules.serverRotationsPitchLerp(1.0F));
            localPlayer.setYRot(this.cl$tickServerYaw);
            localPlayer.setXRot(this.cl$tickServerPitch);
            Modules.serverRotationsCaptureCurrent(this.cl$tickServerPitch);
            this.cl$silentApplied = true;
         } else {
            this.cl$lastYaw = localPlayer.getYRot();
            this.cl$lastPitch = localPlayer.getXRot();
         }
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   private void cl$silentRotationReturn(CallbackInfo callbackInfo) {
      LocalPlayerRotationState.silentActive = false;
      if (this.cl$silentApplied) {
         this.cl$silentApplied = false;
         LocalPlayer localPlayer = (LocalPlayer)(Object)this;
         localPlayer.setYRot(this.cl$sYaw);
         localPlayer.setXRot(this.cl$sPitch);
         localPlayer.yRotO = this.cl$sYaw;
         localPlayer.xRotO = this.cl$sPitch;
         float serverHeadYaw = Modules.serverRotationsApply() ? this.cl$tickServerYaw : this.cl$sYaw;
         localPlayer.yHeadRotO = this.cl$sHeadYaw;
         localPlayer.yHeadRot = serverHeadYaw;
         float bodyYaw = this.cl$sBodyYaw + Mth.wrapDegrees(serverHeadYaw - this.cl$sBodyYaw) * 0.22F;
         float headToBodyYawDifference = Mth.wrapDegrees(serverHeadYaw - bodyYaw);
         if (headToBodyYawDifference > 50.0F) {
            bodyYaw = serverHeadYaw - 50.0F;
         } else if (headToBodyYawDifference < -50.0F) {
            bodyYaw = serverHeadYaw + 50.0F;
         }

         localPlayer.yBodyRotO = this.cl$sBodyYaw;
         localPlayer.yBodyRot = bodyYaw;
         this.yBobO = this.cl$sRenderYaw;
         this.xBobO = this.cl$sRenderPitch;
         this.yBob = this.cl$sRenderYaw + (this.cl$sYaw - this.cl$sRenderYaw) * 0.5F;
         this.xBob = this.cl$sRenderPitch + (this.cl$sPitch - this.cl$sRenderPitch) * 0.5F;
      }
   }

   @Inject(
      method = {"sendPosition"},
      at = {@At("HEAD")},
      require = 0
   )
   private void cl$diagSendPosition(CallbackInfo callbackInfo) {
      if (Diag.enabled()) {
         long currentTimeMillis = System.currentTimeMillis();
         if (currentTimeMillis - this.cl$lastSendDiag >= 1000L) {
            this.cl$lastSendDiag = currentTimeMillis;
            LocalPlayer localPlayer = (LocalPlayer)(Object)this;
            Diag.log(
               "sendPosition yaw="
                  + localPlayer.getYRot()
                  + " pitch="
                  + localPlayer.getXRot()
                  + " silentActive="
                  + LocalPlayerRotationState.silentActive
                  + " committed="
                  + LocalPlayerRotationState.tickServerYaw
                  + ","
                  + LocalPlayerRotationState.tickServerPitch
                  + " hasSilent="
                  + Rotation.hasSilentRotation()
            );
         }
      }
   }
}
