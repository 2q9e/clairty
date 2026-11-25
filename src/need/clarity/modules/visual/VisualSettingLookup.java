package need.clarity.modules.visual;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import need.clarity.config.ClarityConfig;
import need.clarity.util.OpaqueControlFlow;

public final class VisualSettingLookup {
   private static final Map<String, Supplier<String>> a;

   private VisualSettingLookup() {
   }

   public static String a(String var0) {
      Supplier var3 = a.get(var0);
      if (var3 == null) {
         return null;
      } else {
         try {
            String var4 = (String)var3.get();
            String var17;
            if (var4 != null && !var4.isEmpty()) {
               var17 = var4;
            } else {
               var17 = null;
            }

            return var17;
         } catch (Throwable var18) {
            return null;
         }
      }
   }

   private static void a(String var0, String var1, String var2) {
      a.put(var0, () -> b(var0, var1, var2));
   }

   private static void a(String var0, String var1, boolean var2, String var3, String var4) {
      a.put(var0, () -> {
         String var9;
         if (a(var0, var1, var2)) {
            var9 = var3;
         } else {
            var9 = var4;
         }

         return var9;
      });
   }

   private static String b(String var0, String var1, String var2) {
      String var14;
      if (ClarityConfig.getSetting(var0, var1) instanceof String var6 && !var6.isEmpty()) {
         var14 = var6;
      } else {
         var14 = var2;
      }

      return var14;
   }

   private static boolean a(String var0, String var1, boolean var2) {
      Object var5 = ClarityConfig.getSetting(var0, var1);
      boolean var13;
      if (var5 instanceof Boolean) {
         var13 = (Boolean)var5;
      } else {
         var13 = var2;
      }

      return var13;
   }

   static {
      HashMap var0 = new HashMap();
      a = var0;
      a("Kill Aura", "Aim At", "Dynamic");
      a("Auto Anchor", "Anchor Mode", "Normal");
      a("Chest Stealer", "Collection Mode", "Normal");
      a("Overtick", "Release Mode", "Flow");
      a("Disabler", "Mode", "Spartan Trident");
      a("Client Spoofer", "Client", "Vanilla");
      a("Anti Cob", "Mode", "Water");
      a("WindCharge", "Mode", "Immediate");
      a("MoveFix", "Mode", "Silent");
      a("Fly", "Mode", "Creative");
      a("NoFall", "Mode", "Normal");
      a("Animations", "Mode", "Simple");
      a("Tracers", "Style", "Lines");
      a("Hats", "Hat", "China Hat");
      a("Hand Shaders", "Shader", "Chroma");
      a("Player ESP", "Mode", "Outline");
      a("Hit Particles", "Particle", "Crit");
      a("Hit Sounds", "Sound", "Attack Crit");
      a("Kill Sounds", "Sound", "Headshot");
      a("Chams", "Mode", "Color");
      a("Jump Effect", "Particle", "Cloud");
      a("Wings", "Style", "Angel");
      a("Target ESP", "Mode", "Box");
      a("Particles", "Particle", "Snowflake");
      a("Kill Effect", "Effect", "Shockwave");
      a("Player Model", "Model", "Kenny");
      String var2 = "Silent";
      String var3 = "Normal";
      a("Aim Assist", "Silent Rotations", false, var2, var3);
      String var100 = "Silent";
      String var104 = "Normal";
      a("Auto Armour", "Silent", false, var100, var104);
      String var101 = "Silent";
      String var105 = "Normal";
      a("Inventory Cleaner", "Silent", false, var101, var105);
      String var102 = "Bypass";
      String var106 = "Normal";
      a("Silent Totem", "Bypass", true, var102, var106);
      String var103 = "Grim";
      String var107 = "Normal";
      a("Inventory Walk", "Grim", false, var103, var107);
      a.put("Aura", () -> {
         String var3x = b("Aura", "Mode", "Orbiting");
         byte var5 = -1;
         int var33 = var3x.hashCode() ^ 969906644;
         switch (OpaqueControlFlow.transformSwitchKey(var33)) {
            case 10987294:
               if (var3x.equals("Orbiting")) {
                  var5 = 0;
               }
               break;
            case 242289806:
               if (var3x.equals("Elemental")) {
                  var5 = 1;
               }
         }

         var33 = var5 ^ 1348817450;
         switch (OpaqueControlFlow.transformSwitchKey(var33)) {
            case 197402452:
               return b("Aura", "Orbit Style", "Shards");
            case 197402454:
               return b("Aura", "Element", "Flame");
            default:
               return var3x;
         }
      });
   }
}
