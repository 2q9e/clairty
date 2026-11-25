package need.clarity.mixin;

import com.mojang.authlib.GameProfile;
import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.ClientAsset.ResourceTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerInfo.class})
public abstract class CapesMixin {
   @Shadow
   @Final
   private GameProfile profile;

   @Inject(
      method = {"getSkin"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void clarity$overrideCape(CallbackInfoReturnable<PlayerSkin> callbackInfo) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.player != null) {
         if (this.profile.id().equals(minecraft.player.getUUID())) {
            if (Modules.capesEnabled()) {
               Object capeTextureValue = Modules.capesTexture();
               Identifier capeIdentifier = capeTextureValue instanceof Identifier ? (Identifier)capeTextureValue : null;
               if (capeIdentifier != null) {
                  PlayerSkin currentSkin = (PlayerSkin)callbackInfo.getReturnValue();
                  ResourceTexture capeTexture = new ResourceTexture(capeIdentifier, capeIdentifier);
                  callbackInfo.setReturnValue(
                     new PlayerSkin(currentSkin.body(), capeTexture, capeTexture, currentSkin.model(), currentSkin.secure())
                  );
               }
            }
         }
      }
   }
}
