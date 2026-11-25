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

   public static void register(ModuleBase var0) {
      modules.put(var0.getName(), var0);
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

   public static ModuleBase get(String var0) {
      return modules.get(var0);
   }

   public static List<ModuleBase> all() {
      return List.copyOf(modules.values());
   }

   public static void registerTickEvent() {
      if (!tickRegistered) {
         tickRegistered = true;
         ClientTickEvents.START_CLIENT_TICK
            .register(
               (StartTick)var0 -> {
                  for (ModuleBase var9 : tickOrder()) {
                     if (var9.isEnabled()) {
                        try {
                           var9.onTick();
                        } catch (Throwable var12) {
                           Throwable var10 = var12;

                           try {
                              Telemetry.warn(
                                 "module.tick.fail", Map.of("module", var9.getName(), "err", String.valueOf(var10), "cause", String.valueOf(var10.getCause()))
                              );
                           } catch (Throwable var11) {
                           }
                        }
                     }
                  }
               }
            );
      }
   }

   public static void syncFromConfig() {
      for (ModuleBase var3 : all()) {
         boolean var1 = ClarityConfig.isEnabled(var3.getName());
         var3.setEnabled(var1);
      }
   }

   static {
      LinkedHashMap var0 = new LinkedHashMap();
      modules = var0;
   }
}
