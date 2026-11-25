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

   public static boolean shouldAnimate(HumanoidArm arm) {
      Animations animations = getModule();
      if (animations != null && animations.isEnabled()) {
         Minecraft minecraftClient = Minecraft.getInstance();
         boolean isMainArm;
         if (minecraftClient.player != null && minecraftClient.player.getMainArm() == arm) {
            isMainArm = true;
         } else {
            isMainArm = false;
         }

         return isMainArm;
      } else {
         return false;
      }
   }

   public static boolean apply(PoseStack poseStack, HumanoidArm arm, float swingProgress) {
      if (!shouldAnimate(arm)) {
         return false;
      } else {
         Animations animations = getModule();
         if (animations == null) {
            return false;
         } else {
            String modeLabel = animations.getModeLabel();
            int configuredStrength = animations.getStrength();
            float swingCurve = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
            float swingOscillation = (float)Math.sin(swingProgress * Math.PI);
            float handDirection;
            if (arm == HumanoidArm.LEFT) {
               handDirection = -1.0F;
            } else {
               handDirection = 1.0F;
            }

            float animationStrength = Mth.clamp(configuredStrength, 20, 75);
            if (SwingEngine.handles(modeLabel)) {
               applyEngine(poseStack, handDirection, modeLabel, swingProgress, animationStrength);
               return true;
            } else {
               byte modeIndex = -1;
               int transformedModeHash = modeLabel.hashCode() ^ 142262795;
               switch (OpaqueControlFlow.transformSwitchKey(transformedModeHash)) {
                  case 192476288:
                     if (modeLabel.equals("Mode 2")) {
                        modeIndex = 1;
                     }
                     break;
                  case 192476290:
                     if (modeLabel.equals("Mode 3")) {
                        modeIndex = 2;
                     }
                     break;
                  case 192476294:
                     if (modeLabel.equals("Mode 1")) {
                        modeIndex = 0;
                     }
                     break;
                  case 192476300:
                     if (modeLabel.equals("Mode 4")) {
                        modeIndex = 3;
                     }
                     break;
                  case 192476414:
                     if (modeLabel.equals("Mode 5")) {
                        modeIndex = 4;
                     }
               }

               int transformedModeIndex = modeIndex ^ 990378470;
               switch (OpaqueControlFlow.transformSwitchKey(transformedModeIndex)) {
                  case 39800610:
                     applyEquipOffset(poseStack, arm);
                     poseStack.mulPose(Axis.XP.rotationDegrees(swingProgress * -360.0F));
                     break;
                  case 39800616:
                     applyEquipOffset(poseStack, arm);
                     poseStack.mulPose(Axis.XP.rotationDegrees(50.0F));
                     poseStack.mulPose(Axis.YP.rotationDegrees(handDirection * -60.0F));
                     poseStack.mulPose(Axis.ZP.rotationDegrees(handDirection * (110.0F + animationStrength * swingCurve)));
                     break;
                  case 39800618:
                     applyEquipOffset(poseStack, arm);
                     poseStack.mulPose(Axis.YP.rotationDegrees(handDirection * (45.0F + swingOscillation * -20.0F)));
                     poseStack.mulPose(Axis.ZP.rotationDegrees(handDirection * swingCurve * -20.0F));
                     poseStack.mulPose(Axis.XP.rotationDegrees(swingCurve * -80.0F));
                     poseStack.mulPose(Axis.YP.rotationDegrees(handDirection * -45.0F));
                     break;
                  case 39800620:
                     applyEquipOffset(poseStack, arm);
                     poseStack.mulPose(Axis.YP.rotationDegrees(handDirection * 90.0F));
                     poseStack.mulPose(Axis.ZP.rotationDegrees(handDirection * -30.0F));
                     poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F - animationStrength * swingOscillation + 10.0F));
                     break;
                  case 39800622:
                     applyEquipOffset(poseStack, arm);
                     poseStack.mulPose(Axis.XP.rotationDegrees(50.0F));
                     poseStack.mulPose(Axis.YP.rotationDegrees(handDirection * (-30.0F * (1.0F - swingCurve) - 30.0F + (animationStrength - 20.0F) * swingCurve)));
                     poseStack.mulPose(Axis.ZP.rotationDegrees(handDirection * 110.0F));
                     break;
                  default:
                     return false;
               }

               return true;
            }
         }
      }
   }

   private static void applyEngine(PoseStack poseStack, float handDirection, String modeLabel, float swingProgress, float animationStrength) {
      long currentTimeNanos = System.nanoTime();
      float frameDeltaSeconds;
      if (lastNanos == 0L) {
         frameDeltaSeconds = 0.0F;
      } else {
         frameDeltaSeconds = (float)(currentTimeNanos - lastNanos) / 1.0E9F;
      }

      if (frameDeltaSeconds > 5.0E-4F || lastNanos == 0L) {
         lastNanos = currentTimeNanos;
         SwingEngine.step(modeLabel, swingProgress, frameDeltaSeconds, (animationStrength - 20.0F) / 55.0F);
      }

      float[] swingPose = SwingEngine.pose;
      poseStack.translate(handDirection * (0.56F + swingPose[0]), -0.52F + swingPose[1], -0.72F + swingPose[2]);
      if (swingPose[6] != 0.0F) {
         poseStack.translate(0.0F, 0.12F, 0.0F);
         poseStack.mulPose(Axis.XP.rotationDegrees(swingPose[6]));
         poseStack.translate(0.0F, -0.12F, 0.0F);
      }

      poseStack.mulPose(Axis.YP.rotationDegrees(handDirection * (45.0F + swingPose[3])));
      poseStack.mulPose(Axis.ZP.rotationDegrees(handDirection * swingPose[4]));
      poseStack.mulPose(Axis.XP.rotationDegrees(swingPose[5]));
      poseStack.mulPose(Axis.YP.rotationDegrees(handDirection * -45.0F));
   }

   private static void applyEquipOffset(PoseStack poseStack, HumanoidArm arm) {
      float handDirection;
      if (arm == HumanoidArm.RIGHT) {
         handDirection = 1.0F;
      } else {
         handDirection = -1.0F;
      }

      float offsetX = handDirection * 0.56F;
      float offsetY = -0.52F;
      float offsetZ = -0.72F;
      poseStack.translate(offsetX, offsetY, offsetZ);
   }

   private static Animations getModule() {
      return ModuleRegistry.get("Animations") instanceof Animations animations ? animations : null;
   }
}
