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
      Minecraft minecraft = Minecraft.getInstance();
      long currentTimeMs = System.currentTimeMillis();
      long frameDeltaMs;
      if (this.lastFrameTimeMs < 0L) {
         frameDeltaMs = 1L;
      } else {
         frameDeltaMs = Math.min(currentTimeMs - this.lastFrameTimeMs, 100L);
      }

      this.lastFrameTimeMs = currentTimeMs;
      if (Diag.enabled()) {
         long diagnosticTimeMs = System.currentTimeMillis();
         if (diagnosticTimeMs - lastFrameLogMs >= 3000L) {
            lastFrameLogMs = diagnosticTimeMs;
            boolean moduleEnabled = this.isEnabled();
            boolean playerPresent = minecraft.player != null;
            boolean levelPresent = minecraft.level != null;
            Diag.log("killaura-frame en=" + moduleEnabled + " player=" + playerPresent + " level=" + levelPresent);
         }
      }

      if (minecraft.player != null && minecraft.level != null) {
         if (!this.isEnabled()) {
            this.target = null;
            this.previousTarget = null;
            AimAssist.clearTargetIfInactive();
            if (this.isRotating) {
               this.easeBackToPlayerRotation(minecraft, frameDeltaMs);
            }
         } else if (!this.canRun(minecraft)) {
            this.target = null;
            this.previousTarget = null;
            AimAssist.clearTargetIfInactive();
            if (this.isRotating) {
               this.easeBackToPlayerRotation(minecraft, frameDeltaMs);
            }
         } else {
            LivingEntity currentTarget = this.findTarget(minecraft);
            this.target = currentTarget;
            if (Diag.enabled()) {
               long diagnosticTimeMs = System.currentTimeMillis();
               if (diagnosticTimeMs - lastStatusLogMs >= 3000L) {
                  lastStatusLogMs = diagnosticTimeMs;
                  boolean moduleEnabled = this.isEnabled();
                  boolean canRun = this.canRun(minecraft);
                  int nearbyPlayerCount = minecraft.level.players().size();
                  String targetSummary;
                  if (currentTarget == null) {
                     targetSummary = "none";
                  } else {
                     String targetName = currentTarget.getName().getString();
                     Object[] formattedDistanceArguments = new Object[1];
                     Double targetDistance = Math.sqrt(currentTarget.distanceToSqr(minecraft.player));
                     formattedDistanceArguments[0] = targetDistance;
                     targetSummary = targetName + " d=" + String.format("%.2f", formattedDistanceArguments);
                  }

                  Diag.log(
                     "killaura en=" + moduleEnabled + " canRun=" + canRun + " playersNear=" + nearbyPlayerCount + " target=" + targetSummary
                  );
               }
            }

            if (currentTarget == null) {
               this.previousTarget = null;
               AimAssist.clearTargetIfInactive();
               if (this.isRotating) {
                  this.easeBackToPlayerRotation(minecraft, frameDeltaMs);
               }
            } else {
               AimAssist.setTarget(currentTarget);
               boolean humanizeAim = this.getSetting("Humanize", true);
               String aimMode = this.getSetting("Aim At", "Dynamic");
               double frameDeltaSeconds = Math.min(frameDeltaMs, 50L) / 1000.0;
               double currentTimeSeconds = System.nanoTime() / 1.0E9;
               if (currentTarget != this.previousTarget) {
                  boolean switchedWhileRotating;
                  if (this.previousTarget != null && this.isRotating) {
                     switchedWhileRotating = true;
                  } else {
                     switchedWhileRotating = false;
                  }

                  this.previousTarget = currentTarget;
                  this.updateAimPoint(aimMode);
                  this.nextAimPointChangeAtMs = currentTimeMs + this.randomBetweenSetting("Point Change", 500, 1400);
                  if (humanizeAim) {
                     long reactionDelayMs = this.randomBetweenSetting("Reaction Delay", 60, 180);
                     long effectiveReactionDelayMs;
                     if (switchedWhileRotating) {
                        effectiveReactionDelayMs = reactionDelayMs / 2L;
                     } else {
                        effectiveReactionDelayMs = reactionDelayMs;
                     }

                     long reactionCompleteAtMs = currentTimeMs + effectiveReactionDelayMs;
                     this.reactionCompleteAtMs = reactionCompleteAtMs;
                  } else {
                     this.reactionCompleteAtMs = -1L;
                  }

                  if (!switchedWhileRotating) {
                     this.yawTurnVelocity = 0.0F;
                     this.pitchTurnVelocity = 0.0F;
                  }
               }

               if (humanizeAim && currentTimeMs < this.reactionCompleteAtMs) {
                  if (Diag.enabled()) {
                     long diagnosticTimeMs = System.currentTimeMillis();
                     if (diagnosticTimeMs - lastAimLogMs >= 1000L) {
                        lastAimLogMs = diagnosticTimeMs;
                        Diag.log(
                           "killaim react-wait t=" + currentTarget.getName().getString() + " msLeft=" + (this.reactionCompleteAtMs - currentTimeMs) + " rotating=" + this.isRotating
                        );
                     }
                  }

                  if (this.isRotating) {
                     AimAssist.setSilentRotation(AimAssist.getSilentServerYaw(), AimAssist.getSilentServerPitch());
                  }
               } else {
                  Vec3 eyePosition = minecraft.player.getEyePosition();
                  Vec3 aimPoint;
                  if (humanizeAim) {
                     aimPoint = this.getHumanizedAimPoint(currentTarget, eyePosition, aimMode, currentTimeMs, frameDeltaSeconds, currentTimeSeconds);
                  } else {
                     aimPoint = this.getAimPoint(currentTarget, eyePosition);
                  }

                  Vec3 aimDirection = aimPoint.subtract(eyePosition);
                  if (!(aimDirection.lengthSqr() < 1.0E-6)) {
                     double horizontalDistance = Math.sqrt(aimDirection.x * aimDirection.x + aimDirection.z * aimDirection.z);
                     float currentYaw;
                     float currentPitch;
                     if (this.isRotating) {
                        currentYaw = AimAssist.getSilentServerYaw();
                        currentPitch = AimAssist.getSilentServerPitch();
                     } else {
                        currentYaw = minecraft.player.getYRot();
                        currentPitch = minecraft.player.getXRot();
                     }

                     float maximumPitch = this.getSetting("Max Pitch", 90.0F);
                     float targetYaw;
                     if (horizontalDistance < 0.05) {
                        targetYaw = currentYaw;
                     } else {
                        targetYaw = (float)(Math.atan2(aimDirection.x * -1.0, aimDirection.z) * 180.0 / Math.PI);
                     }

                     float targetPitch = (float)(Math.atan2(aimDirection.y, Math.max(horizontalDistance, 1.0E-4)) * -1.0 * 180.0 / Math.PI);
                     float minimumPitch = maximumPitch * -1.0F;
                     float limitedTargetPitch = Math.max(minimumPitch, Math.min(maximumPitch, targetPitch));
                     if (Float.isFinite(limitedTargetPitch)) {
                        int horizontalSpeed = this.getSetting("Horizontal Speed", 15);
                        int verticalSpeed = this.getSetting("Vertical Speed", 15);
                        boolean aimHorizontally = this.getSetting("Aim Horizontally", true);
                        boolean aimVertically = this.getSetting("Aim Vertically", true);
                        float adjustedYaw;
                        float adjustedPitch;
                        if (humanizeAim) {
                           float jitterAmplitude = this.getSetting("Jitter", 30).intValue() / 100.0F * 0.8F;
                           targetYaw = targetYaw + (float)(this.sampleAimNoise(currentTimeSeconds, 0) * jitterAmplitude);
                           limitedTargetPitch += (float)(this.sampleAimNoise(currentTimeSeconds, 1) * jitterAmplitude * 0.6F);
                           int speedVariationPercent = this.getSetting("Speed Variation", 30);
                           if (currentTimeMs >= this.nextSpeedScaleChangeAtMs) {
                              this.nextSpeedScaleChangeAtMs = currentTimeMs + 250L + (long)(this.random.nextFloat() * 700.0F);
                              this.targetSpeedScale = 1.0 + (this.random.nextDouble() * 2.0 - 1.0) * (speedVariationPercent / 100.0) * 0.5;
                           }

                           this.currentSpeedScale += (this.targetSpeedScale - this.currentSpeedScale) * Math.min(1.0, frameDeltaSeconds * 3.0);
                           float yawError = wrapDegrees(targetYaw - currentYaw);
                           float pitchError = limitedTargetPitch - currentPitch;
                           double angularErrorMagnitude = Math.sqrt((double)yawError * yawError + (double)pitchError * pitchError);
                           int overshootPercent = this.getSetting("Overshoot", 25);
                           double overshootDamping = 1.0 - overshootPercent / 100.0 * 0.45;
                           if (angularErrorMagnitude < 1.5) {
                              overshootDamping = 1.0;
                           } else if (angularErrorMagnitude > 35.0) {
                              overshootDamping = Math.max(0.5, overshootDamping - 0.08);
                           }

                           double maximumTurnSpeed = this.getSetting("Max Turn Speed", 800).intValue()
                              * (0.85 + 0.3 * Math.abs(this.sampleAimNoise(currentTimeSeconds * 0.35, 2)));
                           double yawResponse = horizontalSpeed * 1.1 * this.currentSpeedScale;
                           double pitchResponse = verticalSpeed * 1.1 * this.currentSpeedScale;
                           int integrationSteps = Math.max(1, (int)Math.ceil(frameDeltaSeconds / 0.008));
                           double integrationStepSeconds = frameDeltaSeconds / integrationSteps;
                           double remainingYawError = yawError;
                           double remainingPitchError = pitchError;
                           double yawVelocity = this.yawTurnVelocity;
                           double pitchVelocity = this.pitchTurnVelocity;
                           double minimumVelocity = maximumTurnSpeed * -1.0;

                           for (int step = 0; step < integrationSteps; step++) {
                              if (aimHorizontally) {
                                 double nextYawVelocity = yawVelocity
                                    + (yawResponse * yawResponse * remainingYawError - 2.0 * overshootDamping * yawResponse * yawVelocity)
                                       * integrationStepSeconds;
                                 double upperBoundedYawVelocity = Math.min(maximumTurnSpeed, nextYawVelocity);
                                 yawVelocity = Math.max(minimumVelocity, upperBoundedYawVelocity);
                                 remainingYawError -= yawVelocity * integrationStepSeconds;
                              } else {
                                 yawVelocity = 0.0;
                              }

                              if (aimVertically) {
                                 double nextPitchVelocity = pitchVelocity
                                    + (pitchResponse * pitchResponse * remainingPitchError - 2.0 * overshootDamping * pitchResponse * pitchVelocity)
                                       * integrationStepSeconds;
                                 double upperBoundedPitchVelocity = Math.min(maximumTurnSpeed, nextPitchVelocity);
                                 pitchVelocity = Math.max(minimumVelocity, upperBoundedPitchVelocity);
                                 remainingPitchError -= pitchVelocity * integrationStepSeconds;
                              } else {
                                 pitchVelocity = 0.0;
                              }
                           }

                           this.yawTurnVelocity = (float)yawVelocity;
                           this.pitchTurnVelocity = (float)pitchVelocity;
                           if (aimHorizontally) {
                              adjustedYaw = (float)(targetYaw - remainingYawError);
                           } else {
                              adjustedYaw = currentYaw;
                           }

                           if (aimVertically) {
                              adjustedPitch = (float)(limitedTargetPitch - remainingPitchError);
                           } else {
                              adjustedPitch = currentPitch;
                           }
                        } else {
                           float yawError = wrapDegrees(targetYaw - currentYaw);
                           float pitchError = wrapDegrees(limitedTargetPitch - currentPitch);
                           float yawStep = clampSigned(yawError * (horizontalSpeed / 20.0F) * ((float)frameDeltaMs / 50.0F), Math.abs(yawError));
                           float pitchStep = clampSigned(pitchError * (verticalSpeed / 20.0F) * ((float)frameDeltaMs / 50.0F), Math.abs(pitchError));
                           if (aimHorizontally) {
                              adjustedYaw = currentYaw + yawStep;
                           } else {
                              adjustedYaw = currentYaw;
                           }

                           if (aimVertically) {
                              adjustedPitch = currentPitch + pitchStep;
                           } else {
                              adjustedPitch = currentPitch;
                           }
                        }

                        float clampedPitch = Math.max(-90.0F, Math.min(90.0F, adjustedPitch));
                        if (Float.isFinite(adjustedYaw) && Float.isFinite(clampedPitch)) {
                           AimAssist.setSilentRotation(adjustedYaw, clampedPitch);
                           this.isRotating = true;
                           if (Diag.enabled()) {
                              long diagnosticTimeMs = System.currentTimeMillis();
                              if (diagnosticTimeMs - lastAimLogMs >= 1000L) {
                                 lastAimLogMs = diagnosticTimeMs;
                                 String targetName = currentTarget.getName().getString();
                                 Object[] currentYawArguments = new Object[1];
                                 Float currentYawValue = currentYaw;
                                 currentYawArguments[0] = currentYawValue;
                                 String formattedCurrentYaw = String.format("%.1f", currentYawArguments);
                                 Object[] currentPitchArguments = new Object[1];
                                 Float currentPitchValue = currentPitch;
                                 currentPitchArguments[0] = currentPitchValue;
                                 String formattedCurrentPitch = String.format("%.1f", currentPitchArguments);
                                 Object[] targetYawArguments = new Object[1];
                                 Float targetYawValue = targetYaw;
                                 targetYawArguments[0] = targetYawValue;
                                 String formattedTargetYaw = String.format("%.1f", targetYawArguments);
                                 Object[] targetPitchArguments = new Object[1];
                                 Float targetPitchValue = limitedTargetPitch;
                                 targetPitchArguments[0] = targetPitchValue;
                                 String formattedTargetPitch = String.format("%.1f", targetPitchArguments);
                                 Object[] adjustedYawArguments = new Object[1];
                                 Float adjustedYawValue = adjustedYaw;
                                 adjustedYawArguments[0] = adjustedYawValue;
                                 String formattedAdjustedYaw = String.format("%.1f", adjustedYawArguments);
                                 Float adjustedPitchValue = clampedPitch;
                                 Object[] formattedAdjustedPitchArguments = new Object[1];
                                 formattedAdjustedPitchArguments[0] = adjustedPitchValue;
                                 Diag.log(
                                    "killaim set t="
                                       + targetName
                                       + " cur="
                                       + formattedCurrentYaw
                                       + ","
                                       + formattedCurrentPitch
                                       + " tgt="
                                       + formattedTargetYaw
                                       + ","
                                       + formattedTargetPitch
                                       + " new="
                                       + formattedAdjustedYaw
                                       + ","
                                       + String.format("%.1f", formattedAdjustedPitchArguments)
                                       + " human="
                                       + humanizeAim
                                       + " aimH="
                                       + aimHorizontally
                                       + " aimV="
                                       + aimVertically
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
