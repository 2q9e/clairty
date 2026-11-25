package need.clarity.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import need.clarity.api.Modules;
import need.clarity.api.RenderApi;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemInHandRenderer.class})
public class ViewModelMixin {
   @Unique
   private boolean clarity$pushed = false;

   @Inject(
      method = {"renderArmWithItem"},
      at = {@At("HEAD")}
   )
   private void clarity$vmHead(
      AbstractClientPlayer player,
      float partialTick,
      float pitch,
      InteractionHand hand,
      float swingProgress,
      ItemStack itemStack,
      float equipProgress,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int packedLight,
      CallbackInfo callbackInfo
   ) {
      this.clarity$pushed = false;
      if (Modules.viewModelActive()) {
         poseStack.pushPose();
         poseStack.translate(Modules.viewModelPosX(hand), Modules.viewModelPosY(hand), Modules.viewModelPosZ(hand));
         poseStack.mulPose(Axis.XP.rotationDegrees(Modules.viewModelRotX(hand)));
         poseStack.mulPose(Axis.YP.rotationDegrees(Modules.viewModelRotY(hand)));
         poseStack.mulPose(Axis.ZP.rotationDegrees(Modules.viewModelRotZ(hand)));
         float modelScale = Modules.viewModelScale(hand);
         if (player != null && modelScale != 1.0F) {
            HumanoidArm mainArm = player.getMainArm();
            HumanoidArm renderedArm = hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
            float horizontalSign = renderedArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            float pivotProgress = RenderApi.animShouldAnimate(renderedArm) ? 0.0F : equipProgress;
            float verticalOffset = -0.52F + pivotProgress * -0.6F;
            poseStack.translate(horizontalSign * 0.56F, verticalOffset, -0.72F);
            poseStack.scale(modelScale, modelScale, modelScale);
            poseStack.translate(-horizontalSign * 0.56F, -verticalOffset, 0.72F);
         } else {
            poseStack.scale(modelScale, modelScale, modelScale);
         }

         this.clarity$pushed = true;
      }
   }

   @Inject(
      method = {"renderArmWithItem"},
      at = {@At("RETURN")}
   )
   private void clarity$vmTail(
      AbstractClientPlayer player,
      float partialTick,
      float pitch,
      InteractionHand hand,
      float swingProgress,
      ItemStack itemStack,
      float equipProgress,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int packedLight,
      CallbackInfo callbackInfo
   ) {
      if (this.clarity$pushed) {
         poseStack.popPose();
         this.clarity$pushed = false;
      }
   }
}
