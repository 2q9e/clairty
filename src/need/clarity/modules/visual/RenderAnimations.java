package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.util.OpaqueControlFlow;

public class RenderAnimations extends ModuleBase {
   public static RenderAnimations a;

   public RenderAnimations() {
      super("Render Animations", "Visual");
      a = this;
      Hooks.dbl0("RenderAnimations.factor", RenderAnimations::b);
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
      RenderAnimations var6 = a;
      if (var6 != null && var6.isEnabled()) {
         String var7 = var6.c();
         if ("None".equals(var7)) {
            return 1.0F;
         } else {
            double var10000 = System.nanoTime() / 1.0E9;
            float var27 = 0.5F;
            float var44 = 0.5F;
            float var62 = (float)Math.sin(var10000 * Math.PI * 2.0 * var6.d());
            float var45 = var44 * var62;
            float var10 = var27 + var45;
            byte var12 = -1;
            int var74 = var7.hashCode() ^ 1721618173;
            switch (OpaqueControlFlow.transformSwitchKey(var74)) {
               case 33062106:
                  if (var7.equals("Breath")) {
                     var12 = 1;
                  }
                  break;
               case 233303724:
                  if (var7.equals("Pulse")) {
                     var12 = 0;
                  }
            }

            var74 = var12 ^ 1361825824;

            return switch (OpaqueControlFlow.transformSwitchKey(var74)) {
               case 222605844 -> 0.7F + 0.3F * var10;
               case 222605845 -> 0.45F + 0.55F * var10;
               default -> 1.0F;
            };
         }
      } else {
         return 1.0F;
      }
   }

   public String c() {
      return this.getSetting("Mode", "Pulse");
   }

   public float d() {
      return this.getSetting("Speed", 0.5F);
   }
}
