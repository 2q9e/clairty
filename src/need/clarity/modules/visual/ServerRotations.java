package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.util.Mth;

public class ServerRotations extends ModuleBase {
   private static ServerRotations a;
   private static float b;
   private static float c;

   public ServerRotations() {
      super("Server Rotations", "Visual");
      a = this;
      Hooks.bool0("ServerRotations.shouldApply", ServerRotations::a);
      Hooks.dbl1("ServerRotations.pitchLerp", var0 -> c(((Float)var0).floatValue()));
      Hooks.act1("ServerRotations.captureLast", var0 -> a(((Float)var0).floatValue()));
      Hooks.act1("ServerRotations.captureCurrent", var0 -> b(((Float)var0).floatValue()));
   }

   public static boolean a() {
      boolean var3;
      if (a != null && a.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }

   public static void a(float var0) {
      b = var0;
   }

   public static void b(float var0) {
      c = var0;
   }

   public static float c(float var0) {
      return Mth.lerp(Mth.clamp(var0, 0.0F, 1.0F), b, c);
   }
}
