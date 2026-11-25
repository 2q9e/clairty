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
      AbstractClientPlayer var1,
      float var2,
      float var3,
      InteractionHand var4,
      float var5,
      ItemStack var6,
      float var7,
      PoseStack var8,
      SubmitNodeCollector var9,
      int var10,
      CallbackInfo var11
   ) {
      this.clarity$pushed = false;
      if (Modules.viewModelActive()) {
         var8.pushPose();
         var8.translate(Modules.viewModelPosX(var4), Modules.viewModelPosY(var4), Modules.viewModelPosZ(var4));
         var8.mulPose(Axis.XP.rotationDegrees(Modules.viewModelRotX(var4)));
         var8.mulPose(Axis.YP.rotationDegrees(Modules.viewModelRotY(var4)));
         var8.mulPose(Axis.ZP.rotationDegrees(Modules.viewModelRotZ(var4)));
         float var12 = Modules.viewModelScale(var4);
         if (var1 != null && var12 != 1.0F) {
            HumanoidArm var13 = var1.getMainArm();
            HumanoidArm var14 = var4 == InteractionHand.MAIN_HAND ? var13 : var13.getOpposite();
            float var15 = var14 == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            float var16 = RenderApi.animShouldAnimate(var14) ? 0.0F : var7;
            float var17 = -0.52F + var16 * -0.6F;
            var8.translate(var15 * 0.56F, var17, -0.72F);
            var8.scale(var12, var12, var12);
            var8.translate(-var15 * 0.56F, -var17, 0.72F);
         } else {
            var8.scale(var12, var12, var12);
         }

         this.clarity$pushed = true;
      }
   }

   @Inject(
      method = {"renderArmWithItem"},
      at = {@At("RETURN")}
   )
   private void clarity$vmTail(
      AbstractClientPlayer var1,
      float var2,
      float var3,
      InteractionHand var4,
      float var5,
      ItemStack var6,
      float var7,
      PoseStack var8,
      SubmitNodeCollector var9,
      int var10,
      CallbackInfo var11
   ) {
      if (this.clarity$pushed) {
         var8.popPose();
         this.clarity$pushed = false;
      }
   }
}
