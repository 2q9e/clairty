package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.render.AnimationsRenderer;
import net.minecraft.world.entity.HumanoidArm;

public class Animations extends ModuleBase {
   public static final String a = "Simple";
   public static final int b = 20;
   public static final boolean c = false;
   public static final int d = 6;
   public static volatile Animations e;

   public Animations() {
      super("Animations", "Visual");
      e = this;
      Hooks.bool0("Animations.overrideSwing", Animations::e);
      Hooks.dbl0("Animations.swingSpeed", Animations::f);
      Hooks.bool1("Anim.shouldAnimate", var0 ->
         var0 instanceof HumanoidArm arm && AnimationsRenderer.shouldAnimate(arm)
      );
      Hooks.bool1("Anim.apply", Animations::applyHook);
      Hooks.bool0("Animations.enabled", () -> {
         boolean var3;
         if (e != null && e.isEnabled()) {
            var3 = true;
         } else {
            var3 = false;
         }

         return var3;
      });
      Hooks.obj0("Animations.mode", () -> {
         String var2;
         if (e != null) {
            var2 = e.a();
         } else {
            var2 = "Mode 1";
         }

         return var2;
      });
      Hooks.dbl0("Animations.strength", () -> {
         double var3;
         if (e != null) {
            var3 = e.b();
         } else {
            var3 = 50.0;
         }

         return var3;
      });
   }

   private static boolean applyHook(Object var0) {
      if (!(var0 instanceof Object[] var1)
         || var1.length != 3
         || !(var1[0] instanceof PoseStack var2)
         || !(var1[1] instanceof HumanoidArm var3)
         || !(var1[2] instanceof Float var4)) {
         return false;
      }

      return AnimationsRenderer.apply(var2, var3, var4);
   }

   public String a() {
      Object var4 = this.getSetting("Mode", "Simple");
      if (var4 == null) {
         return "Simple";
      } else {
         String var5 = var4.toString();
         String var12;
         if ("Simple".equals(var5)) {
            var12 = "Mode 1";
         } else {
            var12 = var5;
         }

         return var12;
      }
   }

   public int b() {
      Object var5 = this.getSetting("Strength", 20);
      int var18;
      if (var5 instanceof Number) {
         var18 = ((Number)var5).intValue();
      } else {
         var18 = 20;
      }

      return Math.clamp((long)((byte)var18), 20, 75);
   }

   public boolean c() {
      Object var4 = this.getSetting("Swing Speed", false);
      boolean var9;
      if (var4 instanceof Boolean) {
         var9 = (Boolean)var4;
      } else {
         var9 = false;
      }

      return var9;
   }

   public int d() {
      Object var5 = this.getSetting("Swing Speed Value", 6);
      int var18;
      if (var5 instanceof Number) {
         var18 = ((Number)var5).intValue();
      } else {
         var18 = 6;
      }

      return Math.clamp((long)var18, 1, 20);
   }

   public static boolean e() {
      Animations var1 = e;
      boolean var7;
      if (var1 != null && var1.isEnabled() && var1.c()) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static int f() {
      Animations var1 = e;
      int var3;
      if (var1 != null) {
         var3 = var1.d();
      } else {
         var3 = 6;
      }

      return var3;
   }
}
