package need.clarity.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import need.clarity.modules.ModuleRegistry;
import need.clarity.modules.visual.Animations;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import need.clarity.util.OpaqueControlFlow;

public final class AnimationsRenderer {
   private static long lastNanos = 0L;

   private AnimationsRenderer() {
   }

   public static boolean shouldAnimate(HumanoidArm var0) {
      Animations var3 = getModule();
      if (var3 != null && var3.isEnabled()) {
         Minecraft var4 = Minecraft.getInstance();
         boolean var15;
         if (var4.player != null && var4.player.getMainArm() == var0) {
            var15 = true;
         } else {
            var15 = false;
         }

         return var15;
      } else {
         return false;
      }
   }

   public static boolean apply(PoseStack var0, HumanoidArm var1, float var2) {
      if (!shouldAnimate(var1)) {
         return false;
      } else {
         Animations var10 = getModule();
         if (var10 == null) {
            return false;
         } else {
            String var11 = var10.getModeLabel();
            int var12 = var10.getStrength();
            float var13 = Mth.sin(Mth.sqrt(var2) * (float) Math.PI);
            float var14 = (float)Math.sin(var2 * Math.PI);
            float var91;
            if (var1 == HumanoidArm.LEFT) {
               var91 = -1.0F;
            } else {
               var91 = 1.0F;
            }

            float var16 = Mth.clamp(var12, 20, 75);
            if (SwingEngine.handles(var11)) {
               applyEngine(var0, var91, var11, var2, var16);
               return true;
            } else {
               byte var18 = -1;
               int var202 = var11.hashCode() ^ 142262795;
               switch (OpaqueControlFlow.transformSwitchKey(var202)) {
                  case 192476288:
                     if (var11.equals("Mode 2")) {
                        var18 = 1;
                     }
                     break;
                  case 192476290:
                     if (var11.equals("Mode 3")) {
                        var18 = 2;
                     }
                     break;
                  case 192476294:
                     if (var11.equals("Mode 1")) {
                        var18 = 0;
                     }
                     break;
                  case 192476300:
                     if (var11.equals("Mode 4")) {
                        var18 = 3;
                     }
                     break;
                  case 192476414:
                     if (var11.equals("Mode 5")) {
                        var18 = 4;
                     }
               }

               var202 = var18 ^ 990378470;
               switch (OpaqueControlFlow.transformSwitchKey(var202)) {
                  case 39800610:
                     applyEquipOffset(var0, var1);
                     var0.mulPose(Axis.XP.rotationDegrees(var2 * -360.0F));
                     break;
                  case 39800616:
                     applyEquipOffset(var0, var1);
                     var0.mulPose(Axis.XP.rotationDegrees(50.0F));
                     var0.mulPose(Axis.YP.rotationDegrees(var91 * -60.0F));
                     var0.mulPose(Axis.ZP.rotationDegrees(var91 * (110.0F + var16 * var13)));
                     break;
                  case 39800618:
                     applyEquipOffset(var0, var1);
                     var0.mulPose(Axis.YP.rotationDegrees(var91 * (45.0F + var14 * -20.0F)));
                     var0.mulPose(Axis.ZP.rotationDegrees(var91 * var13 * -20.0F));
                     var0.mulPose(Axis.XP.rotationDegrees(var13 * -80.0F));
                     var0.mulPose(Axis.YP.rotationDegrees(var91 * -45.0F));
                     break;
                  case 39800620:
                     applyEquipOffset(var0, var1);
                     var0.mulPose(Axis.YP.rotationDegrees(var91 * 90.0F));
                     var0.mulPose(Axis.ZP.rotationDegrees(var91 * -30.0F));
                     var0.mulPose(Axis.XP.rotationDegrees(-90.0F - var16 * var14 + 10.0F));
                     break;
                  case 39800622:
                     applyEquipOffset(var0, var1);
                     var0.mulPose(Axis.XP.rotationDegrees(50.0F));
                     var0.mulPose(Axis.YP.rotationDegrees(var91 * (-30.0F * (1.0F - var13) - 30.0F + (var16 - 20.0F) * var13)));
                     var0.mulPose(Axis.ZP.rotationDegrees(var91 * 110.0F));
                     break;
                  default:
                     return false;
               }

               return true;
            }
         }
      }
   }

   private static void applyEngine(PoseStack var0, float var1, String var2, float var3, float var4) {
      long var13 = System.nanoTime();
      float var20;
      if (lastNanos == 0L) {
         var20 = 0.0F;
      } else {
         var20 = (float)(var13 - lastNanos) / 1.0E9F;
      }

      if (var20 > 5.0E-4F || lastNanos == 0L) {
         lastNanos = var13;
         SwingEngine.step(var2, var3, var20, (var4 - 20.0F) / 55.0F);
      }

      float[] var16 = SwingEngine.pose;
      var0.translate(var1 * (0.56F + var16[0]), -0.52F + var16[1], -0.72F + var16[2]);
      if (var16[6] != 0.0F) {
         var0.translate(0.0F, 0.12F, 0.0F);
         var0.mulPose(Axis.XP.rotationDegrees(var16[6]));
         var0.translate(0.0F, -0.12F, 0.0F);
      }

      var0.mulPose(Axis.YP.rotationDegrees(var1 * (45.0F + var16[3])));
      var0.mulPose(Axis.ZP.rotationDegrees(var1 * var16[4]));
      var0.mulPose(Axis.XP.rotationDegrees(var16[5]));
      var0.mulPose(Axis.YP.rotationDegrees(var1 * -45.0F));
   }

   private static void applyEquipOffset(PoseStack var0, HumanoidArm var1) {
      float var8;
      if (var1 == HumanoidArm.RIGHT) {
         var8 = 1.0F;
      } else {
         var8 = -1.0F;
      }

      float var10 = var8 * 0.56F;
      float var11 = -0.52F;
      float var5 = -0.72F;
      var0.translate(var10, var11, var5);
   }

   private static Animations getModule() {
      return ModuleRegistry.get("Animations") instanceof Animations animations ? animations : null;
   }
}
