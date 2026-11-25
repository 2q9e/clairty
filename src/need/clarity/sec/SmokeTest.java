package need.clarity.sec;

import java.util.List;
import java.util.Map;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public final class SmokeTest {
   private static boolean started = false;
   private static int idx = 0;
   private static int wait = 0;
   private static int phase = 0;
   private static boolean done = false;
   private static ModuleBase current;

   public static void init() {
      if ("1".equals(System.getenv("CLARITY_SMOKE"))) {
         if (!started) {
            started = true;
            ClientTickEvents.START_CLIENT_TICK.register(SmokeTest::tick);
            Telemetry.info("smoke.armed", Map.of());
         }
      }
   }

   private static void tick(Minecraft var0) {
      if (!done && var0 != null && var0.level != null && var0.player != null) {
         if (wait > 0) {
            wait--;
         } else {
            List var8 = ModuleRegistry.all();
            if (idx >= var8.size()) {
               done = true;
               Telemetry.info("smoke.done", Map.of("modules", var8.size()));
            } else {
               try {
                  if (phase == 0) {
                     current = (ModuleBase)var8.get(idx);
                     if (current.isEnabled()) {
                        idx++;
                        wait = 1;
                        return;
                     }

                     current.setEnabled(true);
                     phase = 1;
                     wait = 12;
                  } else {
                     current.setEnabled(false);
                     Telemetry.info("smoke.ok", Map.of("module", current.getName()));
                     current = null;
                     idx++;
                     phase = 0;
                     wait = 2;
                  }
               } catch (Throwable var79) {
                  String var30 = "smoke.fail";
                  String var60 = "module";
                  String var74;
                  if (current != null) {
                     var74 = current.getName();
                  } else {
                     var74 = "?";
                  }

                  String var4 = "err";
                  String var75 = String.valueOf(var79);
                  String var6 = "cause";
                  String var77 = String.valueOf(var79.getCause());
                  Map var61 = Map.of(var60, var74, var4, var75, var6, var77);
                  Telemetry.warn(var30, var61);

                  try {
                     if (current != null) {
                        current.setEnabled(false);
                     }
                  } catch (Throwable var78) {
                  }

                  current = null;
                  idx++;
                  phase = 0;
                  wait = 2;
               }
            }
         }
      }
   }
}
