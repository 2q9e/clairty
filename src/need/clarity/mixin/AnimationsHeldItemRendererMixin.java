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
   private void cl$skipDefaultEquipOffset(ItemInHandRenderer var1, PoseStack var2, HumanoidArm var3, float var4) {
      if (!RenderApi.animShouldAnimate(var3)) {
         ((AnimationsHeldItemRendererInvoker)var1).cl$applyItemArmTransform(var2, var3, var4);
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
   private void cl$replaceSwingArm(ItemInHandRenderer var1, float var2, PoseStack var3, int var4, HumanoidArm var5) {
      if (!RenderApi.animApply(var3, var5, var2)) {
         ((AnimationsHeldItemRendererInvoker)var1).cl$swingArm(var2, var3, var4, var5);
      }
   }
}
