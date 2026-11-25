package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class SmoothCamera extends ModuleBase {
   private static SmoothCamera INSTANCE;
   private static boolean rotInit = false;
   private static boolean posInit = false;
   private static float yaw;
   private static float pitch;
   private static double px;
   private static double py;
   private static double pz;
   private static long lastRot = 0L;
   private static long lastPos = 0L;

   public SmoothCamera() {
      super("Smooth Camera", "Visual");
      INSTANCE = this;
   }

   @Override
   public void onDisable() {
      rotInit = false;
      posInit = false;
   }

   private static boolean on() {
      SmoothCamera var0 = INSTANCE;
      return var0 != null && var0.isEnabled() && !Freecam.isActive();
   }

   public static float[] smooth(float var0, float var1) {
      if (!on()) {
         rotInit = false;
         return null;
      } else {
         long var2 = System.nanoTime();
         double var4 = (var2 - lastRot) / 1.0E9;
         lastRot = var2;
         if (rotInit && !(var4 > 0.25) && !(var4 <= 0.0)) {
            float var6 = clamp(INSTANCE.getSetting("Follow Speed", 5.0F), 0.5F, 30.0F);
            float var7 = (float)(1.0 - Math.exp(-var6 * var4));
            yaw = wrap(yaw + wrap(var0 - yaw) * var7);
            pitch = INSTANCE.getSetting("Smooth Pitch", true) ? pitch + (var1 - pitch) * var7 : var1;
            return new float[]{yaw, pitch};
         } else {
            yaw = var0;
            pitch = var1;
            rotInit = true;
            return null;
         }
      }
   }

   public static Vec3 smoothPosition(Vec3 var0, Entity var1, float var2) {
      if (on() && var0 != null && var1 != null) {
         if (!INSTANCE.getSetting("Lag Behind", true)) {
            posInit = false;
            return null;
         } else {
            long var3 = System.nanoTime();
            double var5 = (var3 - lastPos) / 1.0E9;
            lastPos = var3;
            double var7 = var0.x - px;
            double var9 = var0.y - py;
            double var11 = var0.z - pz;
            if (posInit && !(var5 > 0.25) && !(var5 <= 0.0) && !(var7 * var7 + var9 * var9 + var11 * var11 > 400.0)) {
               float var13 = clamp(INSTANCE.getSetting("Position Speed", 4.0F), 0.5F, 30.0F);
               double var14 = 1.0 - Math.exp(-var13 * var5);
               px += var7 * var14;
               py += var9 * var14;
               pz += var11 * var14;
               Vec3 var16 = new Vec3(px, py, pz);
               Minecraft var17 = Minecraft.getInstance();
               if (var17 != null && var17.level != null) {
                  Vec3 var18 = var1.getEyePosition(var2);
                  BlockHitResult var19 = var17.level.clip(new ClipContext(var18, var16, Block.VISUAL, Fluid.NONE, var1));
                  if (var19 != null && var19.getType() != Type.MISS) {
                     Vec3 var20 = var19.getLocation();
                     Vec3 var21 = var18.subtract(var20);
                     double var22 = var21.length();
                     var16 = var22 > 1.0E-4 ? var20.add(var21.scale(Math.min(0.2, var22) / var22)) : var20;
                  }
               }

               return var16;
            } else {
               px = var0.x;
               py = var0.y;
               pz = var0.z;
               posInit = true;
               return null;
            }
         }
      } else {
         posInit = false;
         rotInit = var0 == null ? false : rotInit;
         return null;
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Float.isNaN(var0) ? var1 : Math.max(var1, Math.min(var2, var0));
   }

   private static float wrap(float var0) {
      var0 %= 360.0F;
      if (var0 >= 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }

   static {
      Hooks.obj2("SmoothCamera.smooth", (var0, var1) -> smooth(((Number)var0).floatValue(), ((Number)var1).floatValue()));
      Hooks.obj1("SmoothCamera.position", var0 -> {
         Object[] var1 = (Object[])var0;
         return smoothPosition((Vec3)var1[0], (Entity)var1[1], ((Number)var1[2]).floatValue());
      });
   }
}
