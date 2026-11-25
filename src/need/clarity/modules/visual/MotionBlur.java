package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import need.clarity.util.OpaqueControlFlow;

public class MotionBlur extends ModuleBase {
   public static MotionBlur a;

   public MotionBlur() {
      super("Motion Blur", "Visual");
      a = this;
   }

   public static boolean a() {
      MotionBlur var1 = a;
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static float b() {
      float var4;
      if (a == null) {
         var4 = 40.0F;
      } else {
         var4 = a.getSetting("Amount", 40.0F);
      }

      return Math.max(1.0F, Math.min(100.0F, var4)) / 100.0F / 24.0F;
   }

   public static int c() {
      String var20;
      if (a == null) {
         var20 = "Medium";
      } else {
         var20 = a.getSetting("Quality", "Medium");
      }

      byte var5 = -1;
      int var27 = var20.hashCode() ^ 1091417732;
      switch (OpaqueControlFlow.transformSwitchKey(var27)) {
         case 235417737:
            if (var20.equals("Low")) {
               var5 = 0;
            }
            break;
         case 239898936:
            if (var20.equals("High")) {
               var5 = 1;
            }
      }

      var27 = var5 ^ 1115396766;

      return switch (OpaqueControlFlow.transformSwitchKey(var27)) {
         case 13580777 -> 6;
         case 13580783 -> 16;
         default -> 10;
      };
   }

   public static float d() {
      float var10;
      if (a == null) {
         var10 = 6.0F;
      } else {
         var10 = a.getSetting("Max Blur", 6.0F);
      }

      return Math.max(1.0F, Math.min(20.0F, var10)) / 100.0F;
   }
}
