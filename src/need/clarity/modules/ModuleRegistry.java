package need.clarity.modules;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import need.clarity.config.ClarityConfig;
import need.clarity.sec.Telemetry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;

public final class ModuleRegistry {
   private static final Map<String, ModuleBase> modules;
   private static volatile boolean tickRegistered = false;
   private static volatile List<ModuleBase> tickOrder;

   private ModuleRegistry() {
   }

   public static void register(ModuleBase module) {
      modules.put(module.getName(), module);
      tickOrder = null;
   }

   public static List<ModuleBase> tickOrder() {
      List<ModuleBase> order = tickOrder;
      if (order == null) {
         order = new ArrayList<>(modules.values());
         order.sort(Comparator.comparingInt(module -> "Overtick".equals(module.getName()) ? -1 : 0));
         tickOrder = order;
      }

      return order;
   }

   public static ModuleBase get(String moduleName) {
      return modules.get(moduleName);
   }

   public static List<ModuleBase> all() {
      return List.copyOf(modules.values());
   }

   public static void registerTickEvent() {
      if (!tickRegistered) {
         tickRegistered = true;
         ClientTickEvents.START_CLIENT_TICK
            .register(
               (StartTick)client -> {
                  for (ModuleBase module : tickOrder()) {
                     if (module.isEnabled()) {
                        try {
                           module.onTick();
                        } catch (Throwable tickError) {
                           try {
                              Telemetry.warn(
                                 "module.tick.fail",
                                 Map.of(
                                    "module", module.getName(),
                                    "err", String.valueOf(tickError),
                                    "cause", String.valueOf(tickError.getCause())
                                 )
                              );
                           } catch (Throwable ignored) {
                           }
                        }
                     }
                  }
               }
            );
      }
   }

   public static void syncFromConfig() {
      for (ModuleBase module : all()) {
         boolean enabled = ClarityConfig.isEnabled(module.getName());
         module.setEnabled(enabled);
      }
   }

   static {
      modules = new LinkedHashMap<>();
   }
}
