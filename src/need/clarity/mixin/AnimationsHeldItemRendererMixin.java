package need.clarity.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.api.RenderApi;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ItemInHandRenderer.class})
public abstract class AnimationsHeldItemRendererMixin {
   @Redirect(
      method = {"renderArmWithItem"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V",
         ordinal = 4
      )
   )
   private void cl$skipDefaultEquipOffset(ItemInHandRenderer itemRenderer, PoseStack poseStack, HumanoidArm arm, float equipProgress) {
      if (!RenderApi.animShouldAnimate(arm)) {
         ((AnimationsHeldItemRendererInvoker)itemRenderer).cl$applyItemArmTransform(poseStack, arm, equipProgress);
      }
   }

   @Redirect(
      method = {"renderArmWithItem"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;swingArm(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V",
         ordinal = 2
      )
   )
   private void cl$replaceSwingArm(ItemInHandRenderer itemRenderer, float swingProgress, PoseStack poseStack, int packedLight, HumanoidArm arm) {
      if (!RenderApi.animApply(poseStack, arm, swingProgress)) {
         ((AnimationsHeldItemRendererInvoker)itemRenderer).cl$swingArm(swingProgress, poseStack, packedLight, arm);
      }
   }
}
