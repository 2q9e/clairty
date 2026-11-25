package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({PlayerTabOverlay.class})
public abstract class NameProtectScoreboardMixin {
   @ModifyVariable(
      method = {"render(Lnet/minecraft/client/gui/GuiGraphics;ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"},
      at = @At("STORE"),
      ordinal = 0,
      require = 0
   )
   private Component cl$nameProtectScoreboardTabEntry(Component entry) {
      return Modules.nameProtectReplaceInTree(entry);
   }

   @ModifyVariable(
      method = {"render(Lnet/minecraft/client/gui/GuiGraphics;ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"},
      at = @At("STORE"),
      ordinal = 1,
      require = 0
   )
   private Component cl$nameProtectScoreboardSidebar(Component component) {
      return Modules.nameProtectReplaceInTree(component);
   }
}
