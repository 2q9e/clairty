package need.clarity.sec;

import java.util.List;
import java.util.Map;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public final class SmokeTest {
   private static boolean started = false;
   private static int moduleIndex = 0;
   private static int waitTicks = 0;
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

   private static void tick(Minecraft minecraft) {
      if (!done && minecraft != null && minecraft.level != null && minecraft.player != null) {
         if (waitTicks > 0) {
            waitTicks--;
         } else {
            List<ModuleBase> modules = ModuleRegistry.all();
            if (moduleIndex >= modules.size()) {
               done = true;
               Telemetry.info("smoke.done", Map.of("modules", modules.size()));
            } else {
               try {
                  if (phase == 0) {
                     current = modules.get(moduleIndex);
                     if (current.isEnabled()) {
                        moduleIndex++;
                        waitTicks = 1;
                        return;
                     }

                     current.setEnabled(true);
                     phase = 1;
                     waitTicks = 12;
                  } else {
                     current.setEnabled(false);
                     Telemetry.info("smoke.ok", Map.of("module", current.getName()));
                     current = null;
                     moduleIndex++;
                     phase = 0;
                     waitTicks = 2;
                  }
               } catch (Throwable smokeFailure) {
                  String failureEvent = "smoke.fail";
                  String moduleKey = "module";
                  String failedModuleName;
                  if (current != null) {
                     failedModuleName = current.getName();
                  } else {
                     failedModuleName = "?";
                  }

                  String errorKey = "err";
                  String failureDescription = String.valueOf(smokeFailure);
                  String causeKey = "cause";
                  String failureCauseDescription = String.valueOf(smokeFailure.getCause());
                  Map<String, Object> failureDetails = Map.of(moduleKey, failedModuleName, errorKey, failureDescription, causeKey, failureCauseDescription);
                  Telemetry.warn(failureEvent, failureDetails);

                  try {
                     if (current != null) {
                        current.setEnabled(false);
                     }
                  } catch (Throwable cleanupFailure) {
                  }

                  current = null;
                  moduleIndex++;
                  phase = 0;
                  waitTicks = 2;
               }
            }
         }
      }
   }
}
