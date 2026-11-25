package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerInfo.class})
public abstract class NameProtectTabListMixin {
   @Inject(
      method = {"getTabListDisplayName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void cl$nameProtectTabList(CallbackInfoReturnable<Component> callbackInfo) {
      if (Modules.nameProtectEnabled()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null) {
            String profileName = ((PlayerInfo)(Object)this).getProfile().name();
            if (profileName.equals(minecraft.player.getGameProfile().name())) {
               Component displayName = (Component)callbackInfo.getReturnValue();
               String spoofName = Modules.nameProtectSpoofName();
               if (displayName != null) {
                  String displayText = displayName.getString();
                  if (displayText.contains(profileName)) {
                     callbackInfo.setReturnValue(
                        Component.literal(displayText.replace(profileName, spoofName)).withStyle(displayName.getStyle())
                     );
                  }
               } else {
                  callbackInfo.setReturnValue(Component.literal(spoofName));
               }
            }
         }
      }
   }
}
