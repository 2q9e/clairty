package need.clarity.modules.combat;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import need.clarity.PerFrameEvents;
import need.clarity.api.Bus;
import need.clarity.api.IRotation;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.Targets;
import need.clarity.sec.Diag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AimAssist extends ModuleBase {
   private long lastFrameTimeMs = -1L;
   private static float serverYaw = 0.0F;
   private static float serverPitch = 0.0F;
   private static boolean silentRotationSet = false;
   private static boolean hadSilentRotationLastFrame = false;
   private static boolean returningToPlayerRotation = false;
   private static boolean hasPreviousSilentAim = false;
   private static long lastDiagnosticLogMs = 0L;
   private static boolean activelyTracking = false;
   private static volatile LivingEntity currentTarget = null;
   public static float lastReturnedYaw = 0.0F;
   public static float lastReturnedPitch = 0.0F;
   private static boolean useItemRotationPending = false;
   private static float useItemYaw = 0.0F;
   private static float useItemPitch = 0.0F;
   private static volatile AimAssist instance;

   public static LivingEntity getTarget() {
      LivingEntity target = currentTarget;
      if (target == null || target.isAlive() && !target.isRemoved()) {
         return target;
      } else {
         currentTarget = null;
         return null;
      }
   }

   public static void clearTargetIfInactive() {
      AimAssist aimAssist = instance;
      if (aimAssist == null || !aimAssist.isEnabled()) {
         currentTarget = null;
      }
   }

   public static void setTarget(LivingEntity target) {
      currentTarget = target != null && target.isAlive() ? target : null;
   }

   public static void clearTarget() {
      currentTarget = null;
   }

   public static void setUseItemRotation(float yaw, float pitch) {
      useItemRotationPending = true;
      useItemYaw = yaw;
      useItemPitch = pitch;
   }

   public static boolean hasUseItemRotation() {
      return useItemRotationPending;
   }

   public static float getUseItemYaw() {
      return useItemYaw;
   }

   public static float getUseItemPitch() {
      return useItemPitch;
   }

   public static void clearUseItemRotation() {
      useItemRotationPending = false;
   }

   public static boolean isSelfOrVehicle(Entity entity) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null || entity == null) {
         return false;
      } else if (entity == player) {
         return true;
      } else {
         return entity.getUUID().equals(player.getUUID()) ? true : player.getVehicle() == entity || entity.getVehicle() == player;
      }
   }

   public static boolean hasSilentRotation() {
      return silentRotationSet;
   }

   public static boolean isActivelyTracking() {
      return activelyTracking;
   }

   public static float getSilentServerYaw() {
      return serverYaw;
   }

   public static float getSilentServerPitch() {
      return serverPitch;
   }

   public static Vec3 rotationVector(float pitch, float yaw) {
      float pitchRadians = pitch * (float)(Math.PI / 180.0);
      float negativeYawRadians = yaw * (float)(-Math.PI / 180.0);
      float pitchCosine = Mth.cos(pitchRadians);
      float pitchSine = Mth.sin(pitchRadians);
      float yawCosine = Mth.cos(negativeYawRadians);
      double directionX = Mth.sin(negativeYawRadians) * pitchCosine;
      double directionY = pitchSine * -1.0F;
      double directionZ = yawCosine * pitchCosine;
      return new Vec3(directionX, directionY, directionZ);
   }

   public AimAssist() {
      super("Aim Assist", "Combat");
      instance = this;
      AimAssistRotationAdapter rotationAdapter = new AimAssistRotationAdapter();
      Bus.register(IRotation.class, rotationAdapter);
      PerFrameEvents.register(this::onFrame);
   }

   public static boolean isRotationControlActive() {
      AimAssist aimAssist = instance;
      return (aimAssist != null && aimAssist.isEnabled()) || KillAura.isRunning();
   }

   @Override
   public void onEnable() {
      this.lastFrameTimeMs = -1L;
      returningToPlayerRotation = false;
   }

   @Override
   public void onDisable() {
      currentTarget = null;
      if (!silentRotationSet && !hadSilentRotationLastFrame) {
         silentRotationSet = false;
         hadSilentRotationLastFrame = false;
         returningToPlayerRotation = false;
         activelyTracking = false;
      } else {
         activelyTracking = false;
      }
   }

   private void onFrame() {
      if (KillAura.isRunning()) {
         returningToPlayerRotation = false;
         hasPreviousSilentAim = false;
      } else {
         hadSilentRotationLastFrame = silentRotationSet;
         silentRotationSet = false;
         activelyTracking = false;
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && minecraft.level != null) {
            long currentTimeMs = System.currentTimeMillis();
            long frameDeltaMs;
            if (this.lastFrameTimeMs < 0L) {
               frameDeltaMs = 1L;
            } else {
               frameDeltaMs = Math.min(currentTimeMs - this.lastFrameTimeMs, 100L);
            }

            this.lastFrameTimeMs = currentTimeMs;
            boolean silentRotationsEnabled = this.getSetting("Silent Rotations", false);
            boolean shouldTrackAim;
            if (!this.isEnabled()
               || this.getSetting("Not in GUI", true) && minecraft.screen != null
               || this.getSetting("Not While Using", false) && minecraft.player.isUsingItem()
               || this.getSetting("Only Weapon", false) && !isHoldingAttackWeapon(minecraft.player)) {
               shouldTrackAim = false;
            } else {
               shouldTrackAim = true;
            }

            if (Diag.enabled()) {
               long diagnosticTimeMs = System.currentTimeMillis();
               if (diagnosticTimeMs - lastDiagnosticLogMs >= 3000L) {
                  lastDiagnosticLogMs = diagnosticTimeMs;
                  boolean aimAssistEnabled = this.isEnabled();
                  boolean killAuraActive = KillAura.isRunning();
                  String targetName;
                  if (currentTarget != null) {
                     targetName = currentTarget.getName().getString();
                  } else {
                     targetName = "null";
                  }

                  Diag.log(
                     "aimassist en=" + aimAssistEnabled + " silent=" + silentRotationsEnabled + " should=" + shouldTrackAim
                        + " killActive=" + killAuraActive + " target=" + targetName
                  );
               }
            }

            if (!shouldTrackAim) {
               currentTarget = null;
               if (silentRotationsEnabled && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                  this.returnToPlayerRotation(minecraft, frameDeltaMs);
               } else {
                  returningToPlayerRotation = false;
               }
            } else {
               int targetRange = this.getSetting("Range", 5);
               double targetRangeSquared = (double)targetRange * targetRange;
               Stream<Entity> renderableEntities = StreamSupport.stream(minecraft.level.entitiesForRendering().spliterator(), false);
               Predicate<Entity> targetFilter = entity -> entity instanceof Player
                  && !isSelfOrVehicle(entity)
                  && entity.distanceToSqr(minecraft.player) <= targetRangeSquared
                  && !AntiBot.isBot((LivingEntity)entity);
               List<LivingEntity> targetCandidates = renderableEntities
                  .filter(targetFilter)
                  .map(entity -> (LivingEntity)entity)
                  .collect(Collectors.toList());
               LivingEntity selectedTarget;
               if (targetCandidates.isEmpty()) {
                  selectedTarget = null;
               } else {
                  selectedTarget = Targets.selectTarget(targetCandidates, minecraft.player);
               }

               if (selectedTarget == null) {
                  currentTarget = null;
                  if (silentRotationsEnabled && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                     this.returnToPlayerRotation(minecraft, frameDeltaMs);
                  } else {
                     returningToPlayerRotation = false;
                  }
               } else {
                  currentTarget = selectedTarget;
                  returningToPlayerRotation = false;
                  Vec3 eyePosition = minecraft.player.getEyePosition();
                  String aimMode = this.getSetting("Aim At", "Closest");
                  Vec3 aimPoint;
                  if ("Center".equals(aimMode)) {
                     AABB targetBounds = selectedTarget.getBoundingBox();
                     double centerX = (targetBounds.minX + targetBounds.maxX) / 2.0;
                     double centerY = (targetBounds.minY + targetBounds.maxY) / 2.0;
                     double centerZ = (targetBounds.minZ + targetBounds.maxZ) / 2.0;
                     aimPoint = new Vec3(centerX, centerY, centerZ);
                  } else {
                     AABB targetBounds = selectedTarget.getBoundingBox();
                     if (eyePosition.x > targetBounds.minX - 0.25 && eyePosition.x < targetBounds.maxX + 0.25
                        && eyePosition.z > targetBounds.minZ - 0.25 && eyePosition.z < targetBounds.maxZ + 0.25) {
                        double centerX = (targetBounds.minX + targetBounds.maxX) / 2.0;
                        double torsoHeight = targetBounds.minY + (targetBounds.maxY - targetBounds.minY) * 0.6;
                        double centerZ = (targetBounds.minZ + targetBounds.maxZ) / 2.0;
                        aimPoint = new Vec3(centerX, torsoHeight, centerZ);
                     } else {
                        double closestX = Math.max(targetBounds.minX, Math.min(eyePosition.x, targetBounds.maxX));
                        double closestY = Math.max(targetBounds.minY, Math.min(eyePosition.y, targetBounds.maxY));
                        double closestZ = Math.max(targetBounds.minZ, Math.min(eyePosition.z, targetBounds.maxZ));
                        aimPoint = new Vec3(closestX, closestY, closestZ);
                     }
                  }

                  Vec3 directionToAimPoint = aimPoint.subtract(eyePosition);
                  if (!(directionToAimPoint.lengthSqr() < 1.0E-6)) {
                     double horizontalDistance = Math.sqrt(
                        directionToAimPoint.x * directionToAimPoint.x + directionToAimPoint.z * directionToAimPoint.z
                     );
                     if (horizontalDistance < 0.05) {
                        if (silentRotationsEnabled && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                           this.returnToPlayerRotation(minecraft, frameDeltaMs);
                        }
                     } else {
                        float targetYaw = (float)(Math.atan2(directionToAimPoint.x * -1.0, directionToAimPoint.z) * 180.0 / Math.PI);
                        float targetPitch = (float)(Math.atan2(directionToAimPoint.y, horizontalDistance) * -1.0 * 180.0 / Math.PI);
                        if (silentRotationsEnabled && !hadSilentRotationLastFrame) {
                           serverYaw = minecraft.player.getYRot();
                           serverPitch = minecraft.player.getXRot();
                        }

                        float referenceYaw;
                        if (silentRotationsEnabled && hadSilentRotationLastFrame) {
                           referenceYaw = serverYaw;
                        } else {
                           referenceYaw = minecraft.player.getYRot();
                        }

                        float referencePitch;
                        if (silentRotationsEnabled && hadSilentRotationLastFrame) {
                           referencePitch = serverPitch;
                        } else {
                           referencePitch = minecraft.player.getXRot();
                        }

                        float yawDifference = wrapDegrees(targetYaw - referenceYaw);
                        float pitchDifference = wrapDegrees(targetPitch - referencePitch);
                        int fieldOfView = this.getSetting("FOV", 90);
                        float playerPitch = minecraft.player.getXRot();
                        float playerYaw = minecraft.player.getYRot();
                        float yawDifferenceFromPlayer = wrapDegrees(targetYaw - playerYaw);
                        float pitchDifferenceFromPlayer = wrapDegrees(targetPitch - playerPitch);
                        float angularDistanceFromPlayer = (float)Math.sqrt(
                           yawDifferenceFromPlayer * yawDifferenceFromPlayer + pitchDifferenceFromPlayer * pitchDifferenceFromPlayer
                        );
                        float halfFieldOfView = fieldOfView / 2.0F;
                        if (angularDistanceFromPlayer > halfFieldOfView) {
                           if (silentRotationsEnabled && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                              this.returnToPlayerRotation(minecraft, frameDeltaMs);
                           }
                        } else {
                           int horizontalSpeed = this.getSetting("Horizontal Speed", 10);
                           int verticalSpeed = this.getSetting("Vertical Speed", 10);
                           boolean aimHorizontally = this.getSetting("Aim Horizontally", true);
                           boolean aimVertically = this.getSetting("Aim Vertically", true);
                           float horizontalSpeedScale = horizontalSpeed / 20.0F;
                           float yawStep = clampSigned(yawDifference * horizontalSpeedScale * ((float)frameDeltaMs / 50.0F), Math.abs(yawDifference));
                           float pitchStep = clampSigned(
                              pitchDifference * (verticalSpeed / 20.0F) * ((float)frameDeltaMs / 50.0F), Math.abs(pitchDifference)
                           );
                           if (silentRotationsEnabled) {
                              float nextYaw;
                              if (aimHorizontally) {
                                 nextYaw = referenceYaw + yawStep;
                              } else {
                                 nextYaw = referenceYaw;
                              }

                              float nextPitch;
                              if (aimVertically) {
                                 nextPitch = referencePitch + pitchStep;
                              } else {
                                 nextPitch = referencePitch;
                              }

                              serverYaw = serverYaw + wrapDegrees(nextYaw - serverYaw);
                              serverPitch = Math.max(-90.0F, Math.min(90.0F, nextPitch));
                              silentRotationSet = true;
                              activelyTracking = true;
                              hasPreviousSilentAim = true;
                           } else {
                              if (aimHorizontally) {
                                 minecraft.player.setYRot(referenceYaw + yawStep);
                              }

                              if (aimVertically) {
                                 minecraft.player.setXRot(Math.max(-90.0F, Math.min(90.0F, referencePitch + pitchStep)));
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            returningToPlayerRotation = false;
            hadSilentRotationLastFrame = false;
         }
      }
   }

   private void returnToPlayerRotation(Minecraft minecraft, long frameDeltaMs) {
      returningToPlayerRotation = true;
      float playerYaw = minecraft.player.getYRot();
      float playerPitch = minecraft.player.getXRot();
      float yawDifference = wrapDegrees(playerYaw - serverYaw);
      float pitchDifference = wrapDegrees(playerPitch - serverPitch);
      if (Math.abs(yawDifference) < 0.5F && Math.abs(pitchDifference) < 0.5F) {
         silentRotationSet = false;
         hadSilentRotationLastFrame = false;
         returningToPlayerRotation = false;
         activelyTracking = false;
         hasPreviousSilentAim = false;
         serverYaw = playerYaw;
         serverPitch = playerPitch;
         lastReturnedYaw = playerYaw;
         lastReturnedPitch = playerPitch;
      } else {
         int horizontalSpeed = this.getSetting("Horizontal Speed", 10);
         int verticalSpeed = this.getSetting("Vertical Speed", 10);
         float horizontalSpeedScale = horizontalSpeed / 20.0F;
         float yawStep = clampSigned(yawDifference * horizontalSpeedScale * ((float)frameDeltaMs / 50.0F), Math.abs(yawDifference));
         float pitchStep = clampSigned(
            pitchDifference * (verticalSpeed / 20.0F) * ((float)frameDeltaMs / 50.0F), Math.abs(pitchDifference)
         );
         serverYaw = serverYaw + yawStep;
         serverPitch = Math.max(-90.0F, Math.min(90.0F, serverPitch + pitchStep));
         silentRotationSet = true;
      }
   }

   public static void setSilentRotation(float yaw, float pitch) {
      serverYaw = yaw;
      serverPitch = Math.max(-90.0F, Math.min(90.0F, pitch));
      silentRotationSet = true;
      activelyTracking = true;
      hasPreviousSilentAim = false;
   }

   public static void commitSnappedRotation(float yaw, float pitch) {
      serverYaw = yaw;
      serverPitch = Math.max(-90.0F, Math.min(90.0F, pitch));
   }

   public static void clearSilentRotation() {
      activelyTracking = false;
   }

   private static boolean isHoldingAttackWeapon(LocalPlayer player) {
      ItemStack heldItem = player.getMainHandItem();
      Item heldItemType = heldItem.getItem();
      return heldItem.is(ItemTags.SWORDS)
         || heldItem.is(ItemTags.AXES)
         || heldItem.is(ItemTags.MACE_ENCHANTABLE)
         || heldItemType instanceof TridentItem;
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
      float negativeLimit = absoluteLimit * -1.0F;
      if (value > absoluteLimit) {
         return absoluteLimit;
      } else {
         return value < negativeLimit ? negativeLimit : value;
      }
   }
}
