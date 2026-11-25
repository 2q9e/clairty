package need.clarity.modules.combat;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import need.clarity.EventStartAttack;
import need.clarity.LocalPlayerRotationState;
import need.clarity.PerAttackEvents;
import need.clarity.PerFrameEvents;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.Targets;
import need.clarity.sec.Diag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class KillAura extends ModuleBase {
   private static volatile KillAura instance;
   private static long lastStatusLogMs = 0L;
   private static long lastAimLogMs = 0L;
   private static long lastFrameLogMs = 0L;
   private final Random random;
   private long lastFrameTimeMs;
   private boolean isRotating;
   private LivingEntity previousTarget;
   private final double[] targetPoint;
   private final double[] currentPoint;
   private final double[] pointVelocity;
   private long nextAimPointChangeAtMs;
   private long reactionCompleteAtMs;
   private float yawTurnVelocity;
   private float pitchTurnVelocity;
   private double currentSpeedScale;
   private double targetSpeedScale;
   private long nextSpeedScaleChangeAtMs;
   private final double[] noisePhases;
   private volatile LivingEntity target;
   private boolean attackPending;
   private long nextAttackAtMs;

   public KillAura() {
      super("Kill Aura", "Combat");
      this.random = new Random();
      this.lastFrameTimeMs = -1L;
      this.isRotating = false;
      this.previousTarget = null;
      this.targetPoint = new double[]{0.5, 0.65, 0.5};
      this.currentPoint = new double[]{0.5, 0.65, 0.5};
      this.pointVelocity = new double[]{0.0, 0.0, 0.0};
      this.nextAimPointChangeAtMs = 0L;
      this.reactionCompleteAtMs = -1L;
      this.yawTurnVelocity = 0.0F;
      this.pitchTurnVelocity = 0.0F;
      this.currentSpeedScale = 1.0;
      this.targetSpeedScale = 1.0;
      this.nextSpeedScaleChangeAtMs = 0L;
      this.noisePhases = new double[24];
      this.target = null;
      this.attackPending = false;
      this.nextAttackAtMs = -1L;
      instance = this;

      for (int phaseIndex = 0; phaseIndex < this.noisePhases.length; phaseIndex++) {
         this.noisePhases[phaseIndex] = this.random.nextDouble() * Math.PI * 2.0;
      }

      PerFrameEvents.register(this::onFrame);
   }

   public static boolean isRunning() {
      KillAura activeInstance = instance;
      return activeInstance != null && activeInstance.isEnabled();
   }

   public static LivingEntity getTarget() {
      KillAura activeInstance = instance;
      return activeInstance == null ? null : activeInstance.target;
   }

   @Override
   public void onEnable() {
      this.lastFrameTimeMs = -1L;
      this.clearAttackCooldown();
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.clearAttackCooldown();
      AimAssist.clearTargetIfInactive();
   }

   private void onFrame() {
      Minecraft var14 = Minecraft.getInstance();
      long var15 = System.currentTimeMillis();
      long var83;
      if (this.lastFrameTimeMs < 0L) {
         var83 = 1L;
      } else {
         var83 = Math.min(var15 - this.lastFrameTimeMs, 100L);
      }

      this.lastFrameTimeMs = var15;
      if (Diag.enabled()) {
         long var19 = System.currentTimeMillis();
         if (var19 - lastFrameLogMs >= 3000L) {
            lastFrameLogMs = var19;
            boolean var97 = this.isEnabled();
            boolean var611;
            if (var14.player != null) {
               var611 = true;
            } else {
               var611 = false;
            }

            boolean var623;
            if (var14.level != null) {
               var623 = true;
            } else {
               var623 = false;
            }

            Diag.log("killaura-frame en=" + var97 + " player=" + var611 + " level=" + var623);
         }
      }

      if (var14.player != null && var14.level != null) {
         if (!this.isEnabled()) {
            this.target = null;
            this.previousTarget = null;
            AimAssist.clearTargetIfInactive();
            if (this.isRotating) {
               this.easeBackToPlayerRotation(var14, var83);
            }
         } else if (!this.canRun(var14)) {
            this.target = null;
            this.previousTarget = null;
            AimAssist.clearTargetIfInactive();
            if (this.isRotating) {
               this.easeBackToPlayerRotation(var14, var83);
            }
         } else {
            LivingEntity var1029 = this.findTarget(var14);
            this.target = var1029;
            if (Diag.enabled()) {
               long var21 = System.currentTimeMillis();
               if (var21 - lastStatusLogMs >= 3000L) {
                  lastStatusLogMs = var21;
                  boolean var131 = this.isEnabled();
                  boolean var492 = this.canRun(var14);
                  int var636 = var14.level.players().size();
                  String var868;
                  if (var1029 == null) {
                     var868 = "none";
                  } else {
                     String var10000 = var1029.getName().getString();
                     Object[] var963 = new Object[1];
                     Double var1016 = Math.sqrt(var1029.distanceToSqr(var14.player));
                     var963[0] = var1016;
                     var868 = var10000 + " d=" + String.format("%.2f", var963);
                  }

                  Diag.log("killaura en=" + var131 + " canRun=" + var492 + " playersNear=" + var636 + " target=" + var868);
               }
            }

            if (var1029 == null) {
               this.previousTarget = null;
               AimAssist.clearTargetIfInactive();
               if (this.isRotating) {
                  this.easeBackToPlayerRotation(var14, var83);
               }
            } else {
               AimAssist.setTarget(var1029);
               boolean var1030 = this.getSetting("Humanize", true);
               String var23 = this.getSetting("Aim At", "Dynamic");
               double var24 = Math.min(var83, 50L) / 1000.0;
               double var26 = System.nanoTime() / 1.0E9;
               if (var1029 != this.previousTarget) {
                  boolean var474;
                  if (this.previousTarget != null && this.isRotating) {
                     var474 = true;
                  } else {
                     var474 = false;
                  }

                  this.previousTarget = var1029;
                  this.updateAimPoint(var23);
                  this.nextAimPointChangeAtMs = var15 + this.randomBetweenSetting("Point Change", 500, 1400);
                  if (var1030) {
                     long var29 = this.randomBetweenSetting("Reaction Delay", 60, 180);
                     long var817;
                     if (var474) {
                        var817 = var29 / 2L;
                     } else {
                        var817 = var29;
                     }

                     long var508 = var15 + var817;
                     this.reactionCompleteAtMs = var508;
                  } else {
                     this.reactionCompleteAtMs = -1L;
                  }

                  if (!var474) {
                     this.yawTurnVelocity = 0.0F;
                     this.pitchTurnVelocity = 0.0F;
                  }
               }

               if (var1030 && var15 < this.reactionCompleteAtMs) {
                  if (Diag.enabled()) {
                     long var1031 = System.currentTimeMillis();
                     if (var1031 - lastAimLogMs >= 1000L) {
                        lastAimLogMs = var1031;
                        Diag.log("killaim react-wait t=" + var1029.getName().getString() + " msLeft=" + (this.reactionCompleteAtMs - var15) + " rotating=" + this.isRotating);
                     }
                  }

                  if (this.isRotating) {
                     AimAssist.setSilentRotation(AimAssist.getSilentServerYaw(), AimAssist.getSilentServerPitch());
                  }
               } else {
                  Vec3 var1033 = var14.player.getEyePosition();
                  Vec3 var472;
                  if (var1030) {
                     var472 = this.getHumanizedAimPoint(var1029, var1033, var23, var15, var24, var26);
                  } else {
                     var472 = this.getAimPoint(var1029, var1033);
                  }

                  Vec3 var31 = var472.subtract(var1033);
                  if (!(var31.lengthSqr() < 1.0E-6)) {
                     double var32 = Math.sqrt(var31.x * var31.x + var31.z * var31.z);
                     float var1035;
                     float var1036;
                     if (this.isRotating) {
                        var1035 = AimAssist.getSilentServerYaw();
                        var1036 = AimAssist.getSilentServerPitch();
                     } else {
                        var1035 = var14.player.getYRot();
                        var1036 = var14.player.getXRot();
                     }

                     float var34 = this.getSetting("Max Pitch", 90.0F);
                     float var477;
                     if (var32 < 0.05) {
                        var477 = var1035;
                     } else {
                        var477 = (float)(Math.atan2(var31.x * -1.0, var31.z) * 180.0 / Math.PI);
                     }

                     float var35 = var477;
                     float var1047 = (float)(Math.atan2(var31.y, Math.max(var32, 1.0E-4)) * -1.0 * 180.0 / Math.PI);
                     float var242 = var34 * -1.0F;
                     float var681 = var1047;
                     float var523 = Math.min(var34, var681);
                     float var1037 = Math.max(var242, var523);
                     if (Float.isFinite(var1037)) {
                        int var38 = this.getSetting("Horizontal Speed", 15);
                        int var39 = this.getSetting("Vertical Speed", 15);
                        boolean var40 = this.getSetting("Aim Horizontally", true);
                        boolean var41 = this.getSetting("Aim Vertically", true);
                        float var1038;
                        float var1040;
                        if (var1030) {
                           float var1044 = this.getSetting("Jitter", 30).intValue() / 100.0F * 0.8F;
                           var35 = var477 + (float)(this.sampleAimNoise(var26, 0) * var1044);
                           var1037 += (float)(this.sampleAimNoise(var26, 1) * var1044 * 0.6F);
                           int var1045 = this.getSetting("Speed Variation", 30);
                           if (var15 >= this.nextSpeedScaleChangeAtMs) {
                              this.nextSpeedScaleChangeAtMs = var15 + 250L + (long)(this.random.nextFloat() * 700.0F);
                              this.targetSpeedScale = 1.0 + (this.random.nextDouble() * 2.0 - 1.0) * (var1045 / 100.0) * 0.5;
                           }

                           double var586 = this.currentSpeedScale + (this.targetSpeedScale - this.currentSpeedScale) * Math.min(1.0, var24 * 3.0);
                           this.currentSpeedScale = var586;
                           float var1046 = wrapDegrees(var35 - var1035);
                           float var46 = var1037 - var1036;
                           double var47 = Math.sqrt((double)var1046 * var1046 + (double)var46 * var46);
                           int var1048 = this.getSetting("Overshoot", 25);
                           double var344 = 1.0;
                           double var729 = var1048 / 100.0 * 0.45;
                           double var50 = var344 - var729;
                           if (var47 < 1.5) {
                              var50 = 1.0;
                           } else if (var47 > 35.0) {
                              var50 = Math.max(0.5, var50 - 0.08);
                           }

                           double var53 = this.getSetting("Max Turn Speed", 800).intValue() * (0.85 + 0.3 * Math.abs(this.sampleAimNoise(var26 * 0.35, 2)));
                           double var55 = var38 * 1.1 * this.currentSpeedScale;
                           double var57 = var39 * 1.1 * this.currentSpeedScale;
                           int var598 = (int)Math.ceil(var24 / 0.008);
                           int var59 = Math.max(1, var598);
                           double var60 = var24 / var59;
                           double var62 = var1046;
                           double var64 = var46;
                           double var66 = this.yawTurnVelocity;
                           double var68 = this.pitchTurnVelocity;
                           double var70 = var53 * -1.0;

                           for (int var72 = 0; var72 < var59; var72++) {
                              if (var40) {
                                 double var927 = var66 + (var55 * var55 * var62 - 2.0 * var50 * var55 * var66) * var60;
                                 double var794 = Math.min(var53, var927);
                                 var66 = Math.max(var70, var794);
                                 var62 -= var66 * var60;
                              } else {
                                 var66 = 0.0;
                              }

                              if (var41) {
                                 double var909 = var68 + (var57 * var57 * var64 - 2.0 * var50 * var57 * var68) * var60;
                                 double var776 = Math.min(var53, var909);
                                 var68 = Math.max(var70, var776);
                                 var64 -= var68 * var60;
                              } else {
                                 var68 = 0.0;
                              }
                           }

                           this.yawTurnVelocity = (float)var66;
                           this.pitchTurnVelocity = (float)var68;
                           float var415;
                           if (var40) {
                              var415 = (float)(var35 - var62);
                           } else {
                              var415 = var1035;
                           }

                           var1038 = var415;
                           float var478;
                           if (var41) {
                              var478 = (float)(var1037 - var64);
                           } else {
                              var478 = var1036;
                           }

                           var1040 = var478;
                        } else {
                           float var42 = wrapDegrees(var477 - var1035);
                           float var43 = wrapDegrees(var1037 - var1036);
                           float var44 = clampSigned(var42 * (var38 / 20.0F) * ((float)var83 / 50.0F), Math.abs(var42));
                           float var45 = clampSigned(var43 * (var39 / 20.0F) * ((float)var83 / 50.0F), Math.abs(var43));
                           float var303;
                           if (var40) {
                              var303 = var1035 + var44;
                           } else {
                              var303 = var1035;
                           }

                           var1038 = var303;
                           float var479;
                           if (var41) {
                              var479 = var1036 + var45;
                           } else {
                              var479 = var1036;
                           }

                           var1040 = var479;
                        }

                        float var1039 = Math.max(-90.0F, Math.min(90.0F, var1040));
                        if (Float.isFinite(var1038) && Float.isFinite(var1039)) {
                           AimAssist.setSilentRotation(var1038, var1039);
                           this.isRotating = true;
                           if (Diag.enabled()) {
                              long var1041 = System.currentTimeMillis();
                              if (var1041 - lastAimLogMs >= 1000L) {
                                 lastAimLogMs = var1041;
                                 String var1049 = var1029.getName().getString();
                                 Object[] var700 = new Object[1];
                                 Float var938 = var1035;
                                 var700[0] = var938;
                                 String var10001 = String.format("%.1f", var700);
                                 Object[] var824 = new Object[1];
                                 Float var965 = var1036;
                                 var824[0] = var965;
                                 String var10002 = String.format("%.1f", var824);
                                 Object[] var876 = new Object[1];
                                 Float var990 = var35;
                                 var876[0] = var990;
                                 String var10003 = String.format("%.1f", var876);
                                 Object[] var941 = new Object[1];
                                 Float var1006 = var1037;
                                 var941[0] = var1006;
                                 String var10004 = String.format("%.1f", var941);
                                 Object[] var968 = new Object[1];
                                 Float var1017 = var1038;
                                 var968[0] = var1017;
                                 String var10005 = String.format("%.1f", var968);
                                 Object[] var993 = new Object[1];
                                 Float var1027 = var1039;
                                 var993[0] = var1027;
                                 Diag.log(
                                    "killaim set t="
                                       + var1049
                                       + " cur="
                                       + var10001
                                       + ","
                                       + var10002
                                       + " tgt="
                                       + var10003
                                       + ","
                                       + var10004
                                       + " new="
                                       + var10005
                                       + ","
                                       + String.format("%.1f", var993)
                                       + " human="
                                       + var1030
                                       + " aimH="
                                       + var40
                                       + " aimV="
                                       + var41
                                       + " silent="
                                       + AimAssist.hasSilentRotation()
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.isRotating = false;
         this.target = null;
         AimAssist.clearTargetIfInactive();
      }
   }

   private long randomBetweenSetting(String settingName, int minimumFallback, int maximumFallback) {
      int minimum = this.getSetting(settingName + "_lo", minimumFallback);
      int maximum = this.getSetting(settingName + "_hi", maximumFallback);
      return maximum <= minimum ? Math.max(0, minimum) : minimum + (long)(this.random.nextFloat() * (maximum - minimum));
   }

   private double sampleAimNoise(double timeSeconds, int noiseChannel) {
      int phaseIndex = noiseChannel * 3 % (this.noisePhases.length - 2);
      return 0.5 * Math.sin(1.7 * timeSeconds + this.noisePhases[phaseIndex])
         + 0.3 * Math.sin(3.1 * timeSeconds + this.noisePhases[phaseIndex + 1])
         + 0.2 * Math.sin(7.3 * timeSeconds + this.noisePhases[phaseIndex + 2]);
   }

   private static double clamp(double value, double minimum, double maximum) {
      return Math.max(minimum, Math.min(maximum, value));
   }

   private void updateAimPoint(String aimMode) {
      int randomizationPercent = this.getSetting("Randomization", 40);
      int hitboxMarginPercent = this.getSetting("Hitbox Margin", 15);
      double horizontalMargin = Math.max(0.03, hitboxMarginPercent / 100.0);
      double verticalMargin = Math.max(0.04, horizontalMargin * 0.4);
      double horizontalRandomOffset = 0.1 + 0.14 * (randomizationPercent / 100.0);
      double targetX = 0.5;
      double targetZ = 0.5;
      double targetY;
      if ("Center".equals(aimMode)) {
         targetY = 0.5;
      } else {
         targetX = 0.5 + this.random.nextGaussian() * horizontalRandomOffset;
         targetZ = 0.5 + this.random.nextGaussian() * horizontalRandomOffset;
         if ("Head".equals(aimMode)) {
            targetY = 0.8 + this.random.nextDouble() * 0.17;
         } else if ("Chest".equals(aimMode)) {
            targetY = 0.55 + this.random.nextDouble() * 0.25;
         } else if ("Legs".equals(aimMode)) {
            targetY = 0.08 + this.random.nextDouble() * 0.37;
         } else if ("Random".equals(aimMode)) {
            targetY = 0.08 + this.random.nextDouble() * 0.87;
         } else {
            int headWeight = Math.max(0, this.getSetting("Head Weight", 30));
            int bodyWeight = Math.max(0, this.getSetting("Body Weight", 50));
            int legWeight = Math.max(0, this.getSetting("Legs Weight", 20));
            int totalWeight = headWeight + bodyWeight + legWeight;
            int weightedChoice = totalWeight <= 0 ? 0 : this.random.nextInt(totalWeight);

            if (totalWeight <= 0) {
               targetY = 0.55 + this.random.nextDouble() * 0.25;
            } else if (weightedChoice < headWeight) {
               targetY = 0.8 + this.random.nextDouble() * 0.17;
            } else if (weightedChoice < headWeight + bodyWeight) {
               targetY = 0.5 + this.random.nextDouble() * 0.3;
            } else {
               targetY = 0.08 + this.random.nextDouble() * 0.4;
            }
         }
      }

      this.targetPoint[0] = clamp(targetX, horizontalMargin, 1.0 - horizontalMargin);
      this.targetPoint[1] = clamp(targetY, verticalMargin, 1.0 - verticalMargin);
      this.targetPoint[2] = clamp(targetZ, horizontalMargin, 1.0 - horizontalMargin);
   }

   private Vec3 getHumanizedAimPoint(LivingEntity targetEntity, Vec3 eyePosition, String aimMode, long currentTimeMs, double deltaSeconds, double timeSeconds) {
      AABB targetBounds = targetEntity.getBoundingBox();
      if (currentTimeMs >= this.nextAimPointChangeAtMs) {
         this.updateAimPoint(aimMode);
         this.nextAimPointChangeAtMs = currentTimeMs + this.randomBetweenSetting("Point Change", 500, 1400);
      }

      int pointDriftPercent = this.getSetting("Point Drift", 40);
      double pointFollowFrequency = 1.5 + pointDriftPercent / 100.0 * 9.0;
      int integrationSteps = Math.max(1, (int)Math.ceil(deltaSeconds / 0.008));
      double integrationStepSeconds = deltaSeconds / integrationSteps;

      for (int axis = 0; axis < 3; axis++) {
         for (int step = 0; step < integrationSteps; step++) {
            this.pointVelocity[axis] += (
               pointFollowFrequency * pointFollowFrequency * (this.targetPoint[axis] - this.currentPoint[axis])
                  - 2.0 * pointFollowFrequency * this.pointVelocity[axis]
            ) * integrationStepSeconds;
            this.currentPoint[axis] += this.pointVelocity[axis] * integrationStepSeconds;
         }
      }

      int randomizationPercent = this.getSetting("Randomization", 40);
      double noiseAmplitude = 0.035 * (randomizationPercent / 100.0);
      double normalizedX = clamp(this.currentPoint[0] + this.sampleAimNoise(timeSeconds * 0.6, 2) * noiseAmplitude, 0.02, 0.98);
      double normalizedY = clamp(this.currentPoint[1] + this.sampleAimNoise(timeSeconds * 0.6, 3) * noiseAmplitude, 0.02, 0.98);
      double normalizedZ = clamp(this.currentPoint[2] + this.sampleAimNoise(timeSeconds * 0.6, 4) * noiseAmplitude, 0.02, 0.98);
      if ("Closest".equals(aimMode)) {
         Vec3 closestAimPoint = this.getAimPoint(targetEntity, eyePosition);
         double horizontalOffsetX = (normalizedX - 0.5) * (targetBounds.maxX - targetBounds.minX) * 0.5;
         double verticalOffset = (normalizedY - 0.5) * (targetBounds.maxY - targetBounds.minY) * 0.25;
         double horizontalOffsetZ = (normalizedZ - 0.5) * (targetBounds.maxZ - targetBounds.minZ) * 0.5;
         double pointX = clamp(closestAimPoint.x + horizontalOffsetX, targetBounds.minX, targetBounds.maxX);
         double pointY = clamp(closestAimPoint.y + verticalOffset, targetBounds.minY, targetBounds.maxY);
         double pointZ = clamp(closestAimPoint.z + horizontalOffsetZ, targetBounds.minZ, targetBounds.maxZ);
         return new Vec3(pointX, pointY, pointZ);
      } else {
         double pointX = targetBounds.minX + normalizedX * (targetBounds.maxX - targetBounds.minX);
         double pointY = targetBounds.minY + normalizedY * (targetBounds.maxY - targetBounds.minY);
         double pointZ = targetBounds.minZ + normalizedZ * (targetBounds.maxZ - targetBounds.minZ);
         return new Vec3(pointX, pointY, pointZ);
      }
   }

   private void easeBackToPlayerRotation(Minecraft minecraft, long frameDeltaMs) {
      float playerYaw = minecraft.player.getYRot();
      float playerPitch = minecraft.player.getXRot();
      float serverYaw = AimAssist.getSilentServerYaw();
      float serverPitch = AimAssist.getSilentServerPitch();
      float yawDifference = wrapDegrees(playerYaw - serverYaw);
      float pitchDifference = wrapDegrees(playerPitch - serverPitch);
      if (Math.abs(yawDifference) < 0.5F && Math.abs(pitchDifference) < 0.5F) {
         this.isRotating = false;
         this.yawTurnVelocity = 0.0F;
         this.pitchTurnVelocity = 0.0F;
         AimAssist.clearSilentRotation();
      } else {
         int horizontalSpeed = this.getSetting("Horizontal Speed", 15);
         int verticalSpeed = this.getSetting("Vertical Speed", 15);
         float yawStep = clampSigned(yawDifference * (horizontalSpeed / 20.0F) * ((float)frameDeltaMs / 50.0F), Math.abs(yawDifference));
         float pitchStep = clampSigned(pitchDifference * (verticalSpeed / 20.0F) * ((float)frameDeltaMs / 50.0F), Math.abs(pitchDifference));
         AimAssist.setSilentRotation(serverYaw + yawStep, serverPitch + pitchStep);
         AimAssist.clearSilentRotation();
      }
   }

   @Override
   public void onTick() {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null && client.level != null && client.gameMode != null) {
         if (!this.canRun(client)) {
            this.clearAttackCooldown();
         } else {
            LivingEntity currentTarget = this.target;
            if (currentTarget == null || !currentTarget.isAlive() || currentTarget.isRemoved()) {
               this.clearAttackCooldown();
            } else if (this.getSetting("Check Shielding", true) && currentTarget.isBlocking()) {
               this.clearAttackCooldown();
            } else {
               float minimumCooldownThreshold = this.getSetting("Cooldown Threshold_lo", 0.9F);
               float maximumCooldownThreshold = this.getSetting("Cooldown Threshold_hi", 1.0F);
               float randomizedThreshold = minimumCooldownThreshold
                  + this.random.nextFloat() * Math.max(0.0F, maximumCooldownThreshold - minimumCooldownThreshold);
               float attackStrength = client.player.getAttackStrengthScale(0.0F);
               if (attackStrength < randomizedThreshold) {
                  this.clearAttackCooldown();
               } else if (this.getSetting("Prioritize Criticals", true) && !this.isReadyForCritical(client)) {
                  this.clearAttackCooldown();
               } else if (!this.hasLineOfSightAndWithinRange(client, currentTarget)) {
                  this.clearAttackCooldown();
               } else {
                  int minimumExtraDelayMs = this.getSetting("Extra Delay_lo", 0);
                  int maximumExtraDelayMs = this.getSetting("Extra Delay_hi", 0);
                  long currentTimeMs = System.currentTimeMillis();
                  if (!this.attackPending) {
                     long extraDelayMs;
                     if (maximumExtraDelayMs > minimumExtraDelayMs) {
                        extraDelayMs = (long)(this.random.nextFloat() * (maximumExtraDelayMs - minimumExtraDelayMs)) + minimumExtraDelayMs;
                     } else {
                        extraDelayMs = minimumExtraDelayMs;
                     }

                     this.nextAttackAtMs = currentTimeMs + extraDelayMs;
                     this.attackPending = true;
                  }

                  if (currentTimeMs >= this.nextAttackAtMs) {
                     this.attackTarget(client, currentTarget);
                     this.clearAttackCooldown();
                  }
               }
            }
         }
      } else {
         this.clearAttackCooldown();
      }
   }

   private boolean hasLineOfSightAndWithinRange(Minecraft minecraft, LivingEntity targetEntity) {
      float configuredAttackRange = this.getSetting("Attack Range", 3.0F);
      double effectiveAttackRange = Math.max(1.0, configuredAttackRange - 0.05);
      Vec3 eyePosition = minecraft.player.getEyePosition();
      AABB targetBounds = targetEntity.getBoundingBox();
      Vec3 attackPoint;
      if (this.getSetting("Only When Aimed", true)) {
         if (!this.isRotating) {
            return false;
         }

         float serverYaw;
         float serverPitch;
         if (LocalPlayerRotationState.tickServerTick == minecraft.player.tickCount) {
            serverYaw = LocalPlayerRotationState.tickServerYaw;
            serverPitch = LocalPlayerRotationState.tickServerPitch;
         } else {
            serverYaw = AimAssist.getSilentServerYaw();
            serverPitch = AimAssist.getSilentServerPitch();
         }

         Vec3 rayEnd = eyePosition.add(AimAssist.rotationVector(serverPitch, serverYaw).scale(effectiveAttackRange + 1.0));
         Optional<Vec3> clippedAttackPoint = targetBounds.clip(eyePosition, rayEnd);
         if (clippedAttackPoint.isEmpty()) {
            return false;
         }

         attackPoint = clippedAttackPoint.get();
      } else {
         attackPoint = closestPointOnAabb(targetBounds, eyePosition);
      }

      if (eyePosition.distanceToSqr(attackPoint) > effectiveAttackRange * effectiveAttackRange) {
         return false;
      }

      ClipContext clipContext = new ClipContext(eyePosition, attackPoint, Block.OUTLINE, Fluid.NONE, minecraft.player);
      return minecraft.level.clip(clipContext).getType() == Type.MISS;
   }

   private void attackTarget(Minecraft minecraft, LivingEntity targetEntity) {
      LocalPlayer player = minecraft.player;
      EventStartAttack attackEvent = new EventStartAttack(player, targetEntity);
      PerAttackEvents.fire(attackEvent);
      minecraft.gameMode.attack(player, targetEntity);
      player.swing(InteractionHand.MAIN_HAND);
   }

   private boolean canRun(Minecraft minecraft) {
      if (minecraft.player != null && minecraft.level != null) {
         if (this.getSetting("Not in GUI", true) && minecraft.screen != null) {
            return false;
         } else {
            return this.getSetting("Not While Using", true) && minecraft.player.isUsingItem()
               ? false
               : !this.getSetting("Only Weapon", false) || isAttackWeapon(minecraft.player.getMainHandItem());
         }
      } else {
         return false;
      }
   }

   private LivingEntity findTarget(Minecraft minecraft) {
      int range = this.getSetting("Range", 6);
      double rangeSquared = (double)range * range;
      int fieldOfView = this.getSetting("FOV", 360);
      float playerYaw = minecraft.player.getYRot();
      float playerPitch = minecraft.player.getXRot();
      Vec3 eyePosition = minecraft.player.getEyePosition();
      Stream<Entity> renderableEntities = StreamSupport.stream(minecraft.level.entitiesForRendering().spliterator(), false);
      Predicate<Entity> targetFilter = entity -> entity instanceof Player
         && !AimAssist.isSelfOrVehicle(entity)
         && entity.isAlive()
         && !entity.isSpectator()
         && entity.distanceToSqr(minecraft.player) <= rangeSquared
         && !AntiBot.isBot((LivingEntity)entity)
         && (fieldOfView >= 360 || this.isWithinFov((LivingEntity)entity, eyePosition, playerYaw, playerPitch, fieldOfView));
      List<LivingEntity> targets = renderableEntities
         .filter(targetFilter)
         .map(entity -> (LivingEntity)entity)
         .collect(Collectors.toList());
      return targets.isEmpty() ? null : Targets.selectTarget(targets, minecraft.player);
   }

   private boolean isWithinFov(LivingEntity targetEntity, Vec3 eyePosition, float playerYaw, float playerPitch, int fieldOfView) {
      Vec3 aimDirection = this.getAimPoint(targetEntity, eyePosition).subtract(eyePosition);
      double horizontalDistance = Math.sqrt(aimDirection.x * aimDirection.x + aimDirection.z * aimDirection.z);
      float targetYaw = (float)(Math.atan2(-aimDirection.x, aimDirection.z) * 180.0 / Math.PI);
      float targetPitch = (float)(Math.atan2(aimDirection.y, horizontalDistance) * -180.0 / Math.PI);
      float yawDifference = wrapDegrees(targetYaw - playerYaw);
      float pitchDifference = wrapDegrees(targetPitch - playerPitch);
      return Math.sqrt(yawDifference * yawDifference + pitchDifference * pitchDifference) <= fieldOfView / 2.0F;
   }

   private Vec3 getAimPoint(LivingEntity targetEntity, Vec3 eyePosition) {
      AABB targetBounds = targetEntity.getBoundingBox();
      if ("Center".equals(this.getSetting("Aim At", "Closest"))) {
         double centerX = (targetBounds.minX + targetBounds.maxX) / 2.0;
         double centerY = (targetBounds.minY + targetBounds.maxY) / 2.0;
         double centerZ = (targetBounds.minZ + targetBounds.maxZ) / 2.0;
         return new Vec3(centerX, centerY, centerZ);
      } else if (eyePosition.x > targetBounds.minX - 0.25 && eyePosition.x < targetBounds.maxX + 0.25
         && eyePosition.z > targetBounds.minZ - 0.25 && eyePosition.z < targetBounds.maxZ + 0.25) {
         double centerX = (targetBounds.minX + targetBounds.maxX) / 2.0;
         double aimHeight = targetBounds.minY + (targetBounds.maxY - targetBounds.minY) * 0.6;
         double centerZ = (targetBounds.minZ + targetBounds.maxZ) / 2.0;
         return new Vec3(centerX, aimHeight, centerZ);
      } else {
         double xMargin = Math.min(0.08, (targetBounds.maxX - targetBounds.minX) * 0.25);
         double yMargin = Math.min(0.08, (targetBounds.maxY - targetBounds.minY) * 0.25);
         double zMargin = Math.min(0.08, (targetBounds.maxZ - targetBounds.minZ) * 0.25);
         double pointX = Math.max(targetBounds.minX + xMargin, Math.min(eyePosition.x, targetBounds.maxX - xMargin));
         double pointY = Math.max(targetBounds.minY + yMargin, Math.min(eyePosition.y, targetBounds.maxY - yMargin));
         double pointZ = Math.max(targetBounds.minZ + zMargin, Math.min(eyePosition.z, targetBounds.maxZ - zMargin));
         return new Vec3(pointX, pointY, pointZ);
      }
   }

   private static Vec3 closestPointOnAabb(AABB bounds, Vec3 point) {
      double closestX = Math.max(bounds.minX, Math.min(point.x, bounds.maxX));
      double closestY = Math.max(bounds.minY, Math.min(point.y, bounds.maxY));
      double closestZ = Math.max(bounds.minZ, Math.min(point.z, bounds.maxZ));
      return new Vec3(closestX, closestY, closestZ);
   }

   private boolean isReadyForCritical(Minecraft minecraft) {
      if (minecraft.player.onGround()) {
         return true;
      } else if (minecraft.player.isInWater() || minecraft.player.isInLava()) {
         return false;
      } else if (minecraft.player.isPassenger()) {
         return false;
      } else {
         return minecraft.player.getDeltaMovement().y <= -0.1;
      }
   }

   private static boolean isAttackWeapon(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      }

      return itemStack.getItem() instanceof TridentItem
         || itemStack.is(ItemTags.SWORDS)
         || itemStack.is(ItemTags.AXES)
         || itemStack.is(ItemTags.MACE_ENCHANTABLE);
   }

   private void clearAttackCooldown() {
      this.attackPending = false;
      this.nextAttackAtMs = -1L;
   }

   private static float wrapDegrees(float degrees) {
      float wrappedDegrees = degrees % 360.0F;
      if (wrappedDegrees >= 180.0F) {
         wrappedDegrees -= 360.0F;
      }

      if (wrappedDegrees < -180.0F) {
         wrappedDegrees += 360.0F;
      }

      return wrappedDegrees;
   }

   private static float clampSigned(float value, float absoluteLimit) {
      if (value > absoluteLimit) {
         return absoluteLimit;
      } else {
         float negativeLimit = absoluteLimit * -1.0F;
         return value < negativeLimit ? negativeLimit : value;
      }
   }
}
