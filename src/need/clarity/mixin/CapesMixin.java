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
   private void clarity$overrideCape(CallbackInfoReturnable<PlayerSkin> var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2 != null && var2.player != null) {
         if (this.profile.id().equals(var2.player.getUUID())) {
            if (Modules.capesEnabled()) {
               Object var3 = Modules.capesTexture();
               Identifier var4 = var3 instanceof Identifier ? (Identifier)var3 : null;
               if (var4 != null) {
                  PlayerSkin var5 = (PlayerSkin)var1.getReturnValue();
                  ResourceTexture var6 = new ResourceTexture(var4, var4);
                  var1.setReturnValue(new PlayerSkin(var5.body(), var6, var6, var5.model(), var5.secure()));
               }
            }
         }
      }
   }
}
