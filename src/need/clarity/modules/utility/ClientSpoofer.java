package need.clarity.modules.utility;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.util.OpaqueControlFlow;

public class ClientSpoofer extends ModuleBase {
   private static ClientSpoofer instance;

   public ClientSpoofer() {
      super("Client Spoofer", "Utility");
      instance = this;
      Hooks.bool0("ClientSpoofer.enabled", () -> {
         boolean var3;
         if (instance != null && instance.isEnabled()) {
            var3 = true;
         } else {
            var3 = false;
         }

         return var3;
      });
      Hooks.obj0("ClientSpoofer.brand", () -> {
         String var1;
         if (instance != null) {
            var1 = instance.clientBrand();
         } else {
            var1 = null;
         }

         return var1;
      });
   }

   public static ClientSpoofer getInstance() {
      return instance;
   }

   public String clientBrand() {
      String var5 = this.getSetting("Client", "Vanilla");
      byte var6 = -1;
      int var59 = var5.hashCode() ^ 251860619;
      switch (OpaqueControlFlow.transformSwitchKey(var59)) {
         case 880184:
            if (var5.equals("Sodium")) {
               var6 = 8;
            }
            break;
         case 12007244:
            if (var5.equals("Fabric")) {
               var6 = 1;
            }
            break;
         case 73046877:
            if (var5.equals("Vanilla")) {
               var6 = 0;
            }
            break;
         case 90851766:
            if (var5.equals("Forge")) {
               var6 = 3;
            }
            break;
         case 111363434:
            if (var5.equals("Quilt")) {
               var6 = 9;
            }
            break;
         case 200788937:
            if (var5.equals("LabyMod")) {
               var6 = 7;
            }
            break;
         case 213532235:
            if (var5.equals("Lunar Client")) {
               var6 = 2;
            }
            break;
         case 221670262:
            if (var5.equals("Feather")) {
               var6 = 6;
            }
            break;
         case 252885685:
            if (var5.equals("Badlion")) {
               var6 = 5;
            }
            break;
         case 255202697:
            if (var5.equals("NeoForge")) {
               var6 = 4;
            }
      }

      var59 = var6 ^ 1051777137;

      return switch (OpaqueControlFlow.transformSwitchKey(var59)) {
         case 158768592 -> "badlion";
         case 158768594 -> "neoforge";
         case 158768596 -> "labymod";
         case 158768598 -> "feather";
         case 158768600 -> "quilt";
         case 158768602 -> "sodium";
         case 158768617 -> "fabric";
         case 158768618 -> "vanilla";
         case 158768620 -> "forge";
         case 158768622 -> "lunarclient:v2.21.5-2540";
         default -> "vanilla";
      };
   }
}
