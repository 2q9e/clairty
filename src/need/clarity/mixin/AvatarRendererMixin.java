package need.clarity.mixin;

import need.clarity.api.Modules;
import need.clarity.api.OvertickApi;
import need.clarity.api.PlayerModelApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset.ResourceTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AvatarRenderer.class})
public class AvatarRendererMixin {
   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("HEAD")}
   )
   private void cl$avatarRenderStateHead(Avatar var1, AvatarRenderState var2, float var3, CallbackInfo var4) {
   }

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$hideElytraVisual(Avatar var1, AvatarRenderState var2, float var3, CallbackInfo var4) {
      try {
         if (var1 != Minecraft.getInstance().player) {
            return;
         }

         if (!OvertickApi.isEnabled()) {
            return;
         }

         if (!OvertickApi.isElytraStopHeld()) {
            return;
         }

         if (!var2.isFallFlying && var2.pose != Pose.FALL_FLYING) {
            return;
         }

         var2.isFallFlying = false;
         var2.pose = Pose.STANDING;
         var2.fallFlyingTimeInTicks = 0.0F;
         var2.shouldApplyFlyingYRot = false;
         var2.flyingYRot = 0.0F;
      } catch (Throwable var5) {
      }
   }

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$clarityCape(Avatar var1, AvatarRenderState var2, float var3, CallbackInfo var4) {
      try {
         if (var1 != Minecraft.getInstance().player) {
            return;
         }

         if (!Modules.capesEnabled()) {
            return;
         }

         if (!(Modules.capesTexture() instanceof Identifier var6 && var2.skin != null)) {
            return;
         }

         ResourceTexture var7 = new ResourceTexture(var6, var6);
         var2.skin = new PlayerSkin(var2.skin.body(), var7, var7, var2.skin.model(), var2.skin.secure());
         var2.showCape = true;
      } catch (Throwable var8) {
      }
   }

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$playerModelHideBody(Avatar var1, AvatarRenderState var2, float var3, CallbackInfo var4) {
      try {
         if (var1 != Minecraft.getInstance().player || !PlayerModelApi.isActive()) {
            PlayerModelApi.forget(var2);
            return;
         }

         var2.isInvisible = true;
         var2.isInvisibleToPlayer = true;
         var2.headEquipment = ItemStack.EMPTY;
         var2.legsEquipment = ItemStack.EMPTY;
         var2.feetEquipment = ItemStack.EMPTY;
         if (!var2.chestEquipment.has(DataComponents.GLIDER)) {
            var2.chestEquipment = ItemStack.EMPTY;
         }

         var2.parrotOnLeftShoulder = null;
         var2.parrotOnRightShoulder = null;
         PlayerModelApi.markModelState(var2);
      } catch (Throwable var5) {
      }
   }
}
