package need.clarity.modules.utility;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class ClientSpoofer extends ModuleBase {
   private static ClientSpoofer instance;

   public ClientSpoofer() {
      super("Client Spoofer", "Utility");
      instance = this;
      Hooks.bool0("ClientSpoofer.enabled", () -> instance != null && instance.isEnabled());
      Hooks.obj0("ClientSpoofer.brand", () -> instance == null ? null : instance.clientBrand());
   }

   public static ClientSpoofer getInstance() {
      return instance;
   }

   public String clientBrand() {
      String selectedClient = this.getSetting("Client", "Vanilla");
      return switch (selectedClient) {
         case "Fabric" -> "fabric";
         case "Lunar Client" -> "lunarclient:v2.21.5-2540";
         case "Forge" -> "forge";
         case "NeoForge" -> "neoforge";
         case "Badlion" -> "badlion";
         case "Feather" -> "feather";
         case "LabyMod" -> "labymod";
         case "Sodium" -> "sodium";
         case "Quilt" -> "quilt";
         default -> "vanilla";
      };
   }
}
