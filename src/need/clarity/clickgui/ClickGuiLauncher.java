package need.clarity.clickgui;

import need.clarity.config.ClarityConfig;
import need.clarity.config.ConfigFiles;
import need.clarity.server.ClarityServer;
import net.minecraft.client.Minecraft;

public final class ClickGuiLauncher {
   private ClickGuiLauncher() {
   }

   public static void onRightShift() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.screen == null) {
         Object guiMode = ClarityConfig.getSetting("Click GUI", "GUI");
         if ("Web".equals(guiMode)) {
            ClarityServer.syncWithConfig();
            ConfigFiles.openUrl("http://localhost:7420/");
         } else {
            minecraft.setScreen(new ClickGuiScreen());
         }
      }
   }
}
