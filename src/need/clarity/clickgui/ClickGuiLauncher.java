package need.clarity.clickgui;

import need.clarity.config.ClarityConfig;
import need.clarity.config.ConfigFiles;
import need.clarity.server.ClarityServer;
import net.minecraft.client.Minecraft;

public final class ClickGuiLauncher {
   private ClickGuiLauncher() {
   }

   public static void onRightShift() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0 != null && var0.screen == null) {
         Object var1 = ClarityConfig.getSetting("Click GUI", "GUI");
         if ("Web".equals(var1)) {
            ClarityServer.b();
            ConfigFiles.openUrl("http://localhost:7420/");
         } else {
            var0.setScreen(new ClickGuiScreen());
         }
      }
   }
}
