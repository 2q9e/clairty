package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class Aspect extends ModuleBase {
   public static Aspect a;

   public Aspect() {
      super("Aspect", "Visual");
      a = this;
      Hooks.bool0("Aspect.isActive", Aspect::a);
      Hooks.dbl0("Aspect.factor", Aspect::b);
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

   public static float b() {
      float var9;
      if (a != null) {
         var9 = a.getSetting("Aspect", 1.0F);
      } else {
         var9 = 1.0F;
      }

      float var7 = 0.5F;
      float var10 = 2.0F;
      float var11 = Math.min(var10, var9);
      return Math.max(var7, var11);
   }
}
