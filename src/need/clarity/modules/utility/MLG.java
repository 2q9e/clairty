package need.clarity.modules.utility;

import need.clarity.PerFrameEvents;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class MLG extends ModuleBase {
   private MlgState stage;
   private int previousHotbarSlot;
   private int swapBackTicksRemaining;
   private boolean swapBackPending;
   private long swapBackStartedAtMs;
   private boolean usedWaterBucket;
   private int waterBucketSlot;
   private int pickupDelayTicksRemaining;
   private boolean aimingActive;
   private float aimYaw;
   private float aimPitch;
   private boolean aimInitialized;
   private float predictedDistanceToGround;

   public MLG() {
      super("MLG", "utility");
      this.stage = MlgState.IDLE;
      this.previousHotbarSlot = -1;
      this.swapBackTicksRemaining = 0;
      this.swapBackPending = false;
      this.swapBackStartedAtMs = 0L;
      this.usedWaterBucket = false;
      this.waterBucketSlot = -1;
      this.pickupDelayTicksRemaining = 0;
      this.aimingActive = false;
      this.aimYaw = 0.0F;
      this.aimPitch = 0.0F;
      this.aimInitialized = false;
      this.predictedDistanceToGround = 512.0F;
      PerFrameEvents.register(this::updateAim);
   }

   @Override
   public void onEnable() {
      this.resetRunState();
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (this.previousHotbarSlot >= 0 && minecraft.player != null) {
         InventoryHelper.setSelected(minecraft.player.getInventory(), this.previousHotbarSlot);
      }

      this.clearSilentRotation();
      this.resetAllState();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         if (this.swapBackTicksRemaining > 0) {
            this.swapBackTicksRemaining--;
            if (this.swapBackTicksRemaining == 0 && this.previousHotbarSlot >= 0) {
               if (this.getSetting("Swap Back", false)) {
                  this.swapBackPending = true;
                  this.swapBackStartedAtMs = System.currentTimeMillis();
               } else {
                  InventoryHelper.setSelected(minecraft.player.getInventory(), this.previousHotbarSlot);
                  this.previousHotbarSlot = -1;
               }
            }
         }

         if (this.swapBackPending && this.previousHotbarSlot >= 0) {
            int swapBackDelayMs = this.getSetting("Swap Back Delay", 0);
            if (System.currentTimeMillis() - this.swapBackStartedAtMs >= swapBackDelayMs) {
               InventoryHelper.setSelected(minecraft.player.getInventory(), this.previousHotbarSlot);
               this.previousHotbarSlot = -1;
               this.swapBackPending = false;
            }
         }

         if (this.stage == MlgState.PICKUP) {
            this.handlePickup(minecraft);
         } else if (!minecraft.player.onGround() && !minecraft.player.isInWater() && !minecraft.player.isInLava()) {
            double verticalVelocity = minecraft.player.getDeltaMovement().y;
            if (verticalVelocity >= 0.0) {
               if (this.stage == MlgState.DONE) {
                  this.aimingActive = false;
               }

               if (this.stage == MlgState.IDLE) {
                  return;
               }
            }

            this.predictedDistanceToGround = this.measureDistanceToGround(minecraft);
            float fallThreshold = this.getSetting("Fall Threshold", 5.0F);
            float fallDistance = (float)minecraft.player.fallDistance;
            if (fallDistance + this.predictedDistanceToGround < fallThreshold) {
               if (this.stage == MlgState.DONE) {
                  this.aimingActive = false;
               }

               if (this.stage == MlgState.IDLE) {
                  return;
               }
            }

            if (this.getSetting("Only Lethal Fall", false) && !this.isFallLethal(minecraft, fallDistance)) {
               if (this.stage == MlgState.IDLE) {
                  return;
               }

               if (this.stage == MlgState.AIMING) {
                  this.resetRunState();
                  return;
               }
            }

            int waterBucketHotbarSlot = this.findWaterBucketSlot(minecraft);
            if (waterBucketHotbarSlot < 0) {
               this.aimingActive = false;
            } else {
               float estimatedFallTicks = this.estimateFallTicks(verticalVelocity, this.predictedDistanceToGround);
               switch (this.stage) {
                  case AIMING -> {
                     this.aimingActive = true;
                     float pitchTolerance;
                     if (estimatedFallTicks <= 1.0F) {
                        pitchTolerance = 90.0F;
                     } else if (estimatedFallTicks <= 3.0F) {
                        pitchTolerance = 30.0F;
                     } else {
                        pitchTolerance = 5.0F;
                     }

                     boolean closeToTargetPitch = Math.abs(90.0F - this.aimPitch) <= pitchTolerance;
                     boolean enoughTimeToAim = estimatedFallTicks <= 5.0F;
                     if (closeToTargetPitch && enoughTimeToAim || estimatedFallTicks <= 2.0F) {
                        this.stage = MlgState.PLACING;
                     }
                  }
                  case IDLE -> {
                     this.stage = MlgState.AIMING;
                     this.aimInitialized = false;
                     this.aimingActive = true;
                     this.usedWaterBucket = false;
                     this.waterBucketSlot = -1;
                  }
                  case WAITING -> {
                     this.aimingActive = true;
                     if (this.swapBackTicksRemaining <= 0) {
                        this.stage = MlgState.DONE;
                     }
                  }
                  case PLACING -> {
                     this.aimingActive = true;
                     this.useWaterBucket(minecraft, waterBucketHotbarSlot);
                     this.stage = MlgState.WAITING;
                  }
                  case DONE -> {
                     this.aimingActive = true;
                  }
                  case PICKUP -> {
                  }
               }
            }
         } else {
            if (this.stage == MlgState.DONE || this.stage == MlgState.WAITING || this.stage == MlgState.AIMING) {
               boolean pickUpWater = this.getSetting("Pick Up Water", false);
               boolean waterBucketEnabled = this.getSetting("Water Bucket", true);
               if (pickUpWater && waterBucketEnabled && this.usedWaterBucket && minecraft.player.isInWater()) {
                  this.clearSilentRotation();
                  this.aimingActive = false;
                  this.stage = MlgState.PICKUP;
                  this.pickupDelayTicksRemaining = this.getSetting("Pick Up Delay", 0) / 50;
                  return;
               }
            }

            if (this.stage != MlgState.IDLE) {
               this.clearSilentRotation();
               this.resetRunState();
            }
         }
      }
   }

   private void handlePickup(Minecraft minecraft) {
      if (this.pickupDelayTicksRemaining > 0) {
         this.pickupDelayTicksRemaining--;
      } else if (!minecraft.player.isInWater()) {
         this.stage = MlgState.IDLE;
         this.usedWaterBucket = false;
      } else {
         int emptyBucketSlot = -1;
         if (this.waterBucketSlot >= 0 && this.waterBucketSlot < 9 && minecraft.player.getInventory().getItem(this.waterBucketSlot).is(Items.BUCKET)) {
            emptyBucketSlot = this.waterBucketSlot;
         }

         if (emptyBucketSlot < 0) {
            for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
               if (minecraft.player.getInventory().getItem(hotbarSlot).is(Items.BUCKET)) {
                  emptyBucketSlot = hotbarSlot;
                  break;
               }
            }
         }

         if (emptyBucketSlot < 0) {
            this.stage = MlgState.IDLE;
            this.usedWaterBucket = false;
         } else {
            int selectedHotbarSlot = InventoryHelper.getSelected(minecraft.player.getInventory());
            if (this.previousHotbarSlot < 0) {
               this.previousHotbarSlot = selectedHotbarSlot;
            }

            InventoryHelper.setSelected(minecraft.player.getInventory(), emptyBucketSlot);
            if (this.getSetting("Silent Rotations", true)) {
               AimAssist.setUseItemRotation(minecraft.player.getYRot(), 89.0F);
            }

            KeyMappingAccessor useKey = (KeyMappingAccessor)minecraft.options.keyUse;
            useKey.setClickCount(useKey.getClickCount() + 1);
            this.swapBackTicksRemaining = 2;
            this.stage = MlgState.IDLE;
            this.usedWaterBucket = false;
            this.waterBucketSlot = -1;
         }
      }
   }

   private void updateAim() {
      if (this.isEnabled() && this.aimingActive) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null) {
            boolean useSilentRotations = this.getSetting("Silent Rotations", true);
            float aimSpeed = this.getSetting("Aim Speed", 10).intValue();
            if (!this.aimInitialized) {
               this.aimInitialized = true;
               if (useSilentRotations && AimAssist.hasSilentRotation()) {
                  this.aimYaw = AimAssist.getSilentServerYaw();
                  this.aimPitch = AimAssist.getSilentServerPitch();
               } else {
                  this.aimYaw = minecraft.player.getYRot();
                  this.aimPitch = minecraft.player.getXRot();
               }
            }

            float pitchDifference = 90.0F - this.aimPitch;
            float maximumPitchStep = aimSpeed / 3.0F;
            float pitchStep = Math.min(Math.abs(pitchDifference), maximumPitchStep) * Math.signum(pitchDifference);
            this.aimPitch = Math.max(-90.0F, Math.min(90.0F, this.aimPitch + pitchStep));
            if (useSilentRotations) {
               AimAssist.setUseItemRotation(this.aimYaw, this.aimPitch);
            } else {
               minecraft.player.setYRot(this.aimYaw);
               minecraft.player.setXRot(this.aimPitch);
            }
         }
      }
   }

   private void useWaterBucket(Minecraft minecraft, int hotbarSlot) {
      int selectedHotbarSlot = InventoryHelper.getSelected(minecraft.player.getInventory());
      if (selectedHotbarSlot != hotbarSlot) {
         this.previousHotbarSlot = selectedHotbarSlot;
         InventoryHelper.setSelected(minecraft.player.getInventory(), hotbarSlot);
      } else {
         this.previousHotbarSlot = -1;
      }

      this.usedWaterBucket = minecraft.player.getInventory().getItem(hotbarSlot).is(Items.WATER_BUCKET);
      this.waterBucketSlot = hotbarSlot;
      if (this.predictedDistanceToGround <= 4.5F) {
         BlockHitResult groundHitResult = this.getGroundHitResult(minecraft);
         if (groundHitResult != null) {
            minecraft.hitResult = groundHitResult;
         }
      }

      KeyMappingAccessor useKey = (KeyMappingAccessor)minecraft.options.keyUse;
      useKey.setClickCount(useKey.getClickCount() + 1);
      this.swapBackTicksRemaining = 2;
   }

   private float estimateFallTicks(double verticalVelocity, float distanceToFall) {
      if (distanceToFall <= 0.0F) {
         return 0.0F;
      } else {
         double traveledDistance = 0.0;
         double currentVerticalVelocity = verticalVelocity;

         for (int tick = 1; tick <= 2000; tick++) {
            currentVerticalVelocity = (currentVerticalVelocity - 0.08) * 0.98;
            traveledDistance += currentVerticalVelocity;
            if (traveledDistance <= distanceToFall * -1.0) {
               return tick;
            }
         }

         return 2000.0F;
      }
   }

   private float measureDistanceToGround(Minecraft minecraft) {
      Vec3 playerPosition = minecraft.player.position();
      Vec3 rayEnd = playerPosition.add(0.0, -512.0, 0.0);
      ClipContext clipContext = new ClipContext(playerPosition, rayEnd, Block.COLLIDER, Fluid.NONE, minecraft.player);
      BlockHitResult groundHit = minecraft.level.clip(clipContext);
      return groundHit.getType() == Type.MISS ? 512.0F : (float)(playerPosition.y - groundHit.getLocation().y);
   }

   private BlockHitResult getGroundHitResult(Minecraft minecraft) {
      Vec3 playerPosition = minecraft.player.position();
      Vec3 rayEnd = playerPosition.add(0.0, -512.0, 0.0);
      ClipContext clipContext = new ClipContext(playerPosition, rayEnd, Block.COLLIDER, Fluid.NONE, minecraft.player);
      BlockHitResult groundHit = minecraft.level.clip(clipContext);
      if (groundHit.getType() == Type.MISS) {
         return null;
      } else {
         return new BlockHitResult(groundHit.getLocation(), Direction.UP, groundHit.getBlockPos(), false);
      }
   }

   private boolean isFallLethal(Minecraft minecraft, float fallDistance) {
      float estimatedDamage = Math.max(0.0F, fallDistance + this.predictedDistanceToGround - 3.0F);
      return estimatedDamage >= minecraft.player.getHealth();
   }

   private int findWaterBucketSlot(Minecraft minecraft) {
      if (!this.getSetting("Water Bucket", true)) {
         return -1;
      } else {
         for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            if (minecraft.player.getInventory().getItem(hotbarSlot).is(Items.WATER_BUCKET)) {
               return hotbarSlot;
            }
         }

         return -1;
      }
   }

   private void clearSilentRotation() {
      if (this.getSetting("Silent Rotations", true)) {
         AimAssist.clearSilentRotation();
      }
   }

   private void resetRunState() {
      this.stage = MlgState.IDLE;
      this.aimingActive = false;
      this.aimInitialized = false;
      this.usedWaterBucket = false;
      this.waterBucketSlot = -1;
      this.pickupDelayTicksRemaining = 0;
      this.predictedDistanceToGround = 512.0F;
   }

   private void resetAllState() {
      this.resetRunState();
      this.previousHotbarSlot = -1;
      this.swapBackTicksRemaining = 0;
      this.swapBackPending = false;
      this.swapBackStartedAtMs = 0L;
   }
}
