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
   private void cl$avatarRenderStateHead(Avatar avatar, AvatarRenderState renderState, float partialTick, CallbackInfo callbackInfo) {
   }

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$hideElytraVisual(Avatar avatar, AvatarRenderState renderState, float partialTick, CallbackInfo callbackInfo) {
      try {
         if (avatar != Minecraft.getInstance().player) {
            return;
         }

         if (!OvertickApi.isEnabled()) {
            return;
         }

         if (!OvertickApi.isElytraStopHeld()) {
            return;
         }

         if (!renderState.isFallFlying && renderState.pose != Pose.FALL_FLYING) {
            return;
         }

         renderState.isFallFlying = false;
         renderState.pose = Pose.STANDING;
         renderState.fallFlyingTimeInTicks = 0.0F;
         renderState.shouldApplyFlyingYRot = false;
         renderState.flyingYRot = 0.0F;
      } catch (Throwable elytraStateUpdateFailure) {
      }
   }

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$clarityCape(Avatar avatar, AvatarRenderState renderState, float partialTick, CallbackInfo callbackInfo) {
      try {
         if (avatar != Minecraft.getInstance().player) {
            return;
         }

         if (!Modules.capesEnabled()) {
            return;
         }

         if (!(Modules.capesTexture() instanceof Identifier capeTextureId && renderState.skin != null)) {
            return;
         }

         ResourceTexture capeTexture = new ResourceTexture(capeTextureId, capeTextureId);
         renderState.skin = new PlayerSkin(renderState.skin.body(), capeTexture, capeTexture, renderState.skin.model(), renderState.skin.secure());
         renderState.showCape = true;
      } catch (Throwable capeUpdateFailure) {
      }
   }

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$playerModelHideBody(Avatar avatar, AvatarRenderState renderState, float partialTick, CallbackInfo callbackInfo) {
      try {
         if (avatar != Minecraft.getInstance().player || !PlayerModelApi.isActive()) {
            PlayerModelApi.forget(renderState);
            return;
         }

         renderState.isInvisible = true;
         renderState.isInvisibleToPlayer = true;
         renderState.headEquipment = ItemStack.EMPTY;
         renderState.legsEquipment = ItemStack.EMPTY;
         renderState.feetEquipment = ItemStack.EMPTY;
         if (!renderState.chestEquipment.has(DataComponents.GLIDER)) {
            renderState.chestEquipment = ItemStack.EMPTY;
         }

         renderState.parrotOnLeftShoulder = null;
         renderState.parrotOnRightShoulder = null;
         PlayerModelApi.markModelState(renderState);
      } catch (Throwable playerModelUpdateFailure) {
      }
   }
}
