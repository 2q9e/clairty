package need.clarity.modules.combat;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;
import need.clarity.PerFrameEvents;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.lwjgl.glfw.GLFW;

public class AutoAnchor extends ModuleBase {
   private static final int USE_CLICK_DELAY_TICKS = 4;
   private static final float ROTATION_ALIGNMENT_TOLERANCE_DEGREES = 2.0F;
   private static final float ANCHOR_TARGET_SCORE_SCALE = 5.0F;
   private AutoAnchorPhase phase = AutoAnchorPhase.IDLE;
   private BlockPos anchorPosition = null;
   private BlockPos safeSidePosition = null;
   private int originalHotbarSlot = -1;
   private int nextActionTick = 0;
   private int detonationTimeoutTick = -1;
   private float sideYaw = 0.0F;
   private float sidePitch = 0.0F;
   private float anchorYaw = 0.0F;
   private float anchorPitch = 0.0F;
   private float steppedYaw = 0.0F;
   private float steppedPitch = 0.0F;
   private boolean bindWasPressed = false;
   private static final Field RIGHT_CLICK_DELAY_FIELD = findRightClickDelayField();

   private static Field findRightClickDelayField() {
      try {
         Field rightClickDelayField = Minecraft.class.getDeclaredField("rightClickDelay");
         rightClickDelayField.setAccessible(true);
         return rightClickDelayField;
      } catch (NoSuchFieldException exception) {
         return null;
      }
   }

   public AutoAnchor() {
      super("Auto Anchor", "Combat");
      PerFrameEvents.register(this::updateSilentRotation);
   }

   private void updateSilentRotation() {
      if (!this.isEnabled() || !this.usesSilentSafeAim()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         return;
      }

      switch (this.phase) {
         case SAFE_ROTATE_TO_SIDE, SAFE_PLACE_GLOWSTONE, SILENT_SAFE_ROTATE_TO_SIDE, SILENT_SAFE_PLACE_GLOWSTONE ->
            AimAssist.setSilentRotation(this.sideYaw, this.sidePitch);
         case SAFE_ROTATE_TO_ANCHOR, SAFE_EXPLODE, SILENT_EXPLODE_WAIT, SILENT_SAFE_ROTATE_TO_ANCHOR, SILENT_SAFE_EXPLODE -> {
            if (this.anchorPosition != null) {
               Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
               Vec3 anchorFacePoint = pointOnBlockFace(this.anchorPosition, anchorFace);
               float[] anchorRotation = rotationsToward(minecraft.player.getEyePosition(), anchorFacePoint);
               this.anchorYaw = anchorRotation[0];
               this.anchorPitch = anchorRotation[1];
            }
            AimAssist.setSilentRotation(this.anchorYaw, this.anchorPitch);
         }
      }
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      this.restoreHotbarSelection(minecraft);
      this.clearSilentRotationAndSafeSide();
      this.resetSequence();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (minecraft.player != null && minecraft.level != null && minecraft.gameMode != null) {
            if (minecraft.screen == null) {
               String aimMode = this.getSetting("Aim Mode", "None");
               String silentAimMode = "Silent";
               String configuredAimMode = aimMode;
               if (silentAimMode.equals(configuredAimMode)) {
                  this.tickSilentMode(minecraft);
               } else {
                  this.tickNormalAimMode(minecraft);
               }
            }
         }
      }
   }

   private void tickNormalAimMode(Minecraft minecraft) {
      boolean useKeyDown = minecraft.options.keyUse.isDown();
      if (this.phase == AutoAnchorPhase.DONE) {
         this.clearUseInputAndDelay(minecraft);
         if (!useKeyDown) {
            this.clearSilentRotationAndSafeSide();
            this.resetSequence();
         }
      } else if (!useKeyDown && this.phase != AutoAnchorPhase.IDLE) {
         this.restoreHotbarSelection(minecraft);
         this.clearSilentRotationAndSafeSide();
         this.resetSequence();
      } else if (useKeyDown) {
         switch (this.phase) {
            case IDLE -> this.chargeAnchor(minecraft);
            case EXPLODE_WAIT -> this.waitAndExplode(minecraft);
            case SAFE_ROTATE_TO_SIDE -> this.rotateToSafeSide(minecraft);
            case SAFE_PLACE_GLOWSTONE -> this.placeGlowstoneFromSafeSide(minecraft);
            case SAFE_ROTATE_TO_ANCHOR -> this.rotateToAnchor(minecraft);
            case SAFE_EXPLODE -> this.explodeFromSafeSide(minecraft);
            default -> {
            }
         }
      }
   }

   private void chargeAnchor(Minecraft minecraft) {
      String anchorMode = this.getSetting("Anchor Mode", "Normal");
      BlockHitResult blockHitResult = this.currentBlockHitResult(minecraft);
      if (blockHitResult != null) {
         BlockPos anchorBlock = blockHitResult.getBlockPos();
         if (this.isRespawnAnchorAt(minecraft, anchorBlock)) {
            if (this.anchorCharge(minecraft, anchorBlock) == 0) {
               int glowstoneSlot = this.findGlowstoneSlot(minecraft);
               if (glowstoneSlot != -1) {
                  this.clearUseInputAndDelay(minecraft);
                  this.anchorPosition = anchorBlock;
                  this.selectHotbarSlot(minecraft, glowstoneSlot);
                  if (minecraft.player.getMainHandItem().is(Items.GLOWSTONE)) {
                     if (!this.useItemOnBlock(minecraft, blockHitResult).consumesAction()) {
                        this.restoreHotbarSelection(minecraft);
                        this.resetSequence();
                     } else {
                        int explodeDelay = settingAsInt(this.getSetting("Explode Delay", 0));
                        int currentTick = minecraft.player.tickCount;
                        int delayTicks = explodeDelay;
                        int nonnegativeDelayTicks = Math.max(0, delayTicks);
                        int scheduledActionTick = currentTick + nonnegativeDelayTicks;
                        this.nextActionTick = scheduledActionTick;
                        if ("Safe".equals(anchorMode)) {
                           if (!this.isAnchorFullyOccluded(minecraft, anchorBlock) && this.findSafeSideBlock(minecraft, anchorBlock)) {
                              this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_SIDE;
                           } else {
                              this.phase = AutoAnchorPhase.EXPLODE_WAIT;
                           }
                        } else {
                           this.phase = AutoAnchorPhase.EXPLODE_WAIT;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void waitAndExplode(Minecraft minecraft) {
      this.clearUseInputAndDelay(minecraft);
      if (minecraft.player.tickCount >= this.nextActionTick) {
         if (this.anchorPosition == null) {
            this.restoreHotbarSelection(minecraft);
            this.resetSequence();
         } else if (!this.isRespawnAnchorAt(minecraft, this.anchorPosition)) {
            this.restoreHotbarSelection(minecraft);
            this.resetSequence();
         } else {
            BlockHitResult blockHitResult = this.currentBlockHitResult(minecraft);
            if (blockHitResult != null && blockHitResult.getBlockPos().equals(this.anchorPosition)) {
               this.restoreHotbarSelection(minecraft);
               if (!minecraft.player.getMainHandItem().is(Items.GLOWSTONE)) {
                  if (this.useItemOnBlock(minecraft, blockHitResult).consumesAction()) {
                     this.phase = AutoAnchorPhase.DONE;
                  }
               }
            }
         }
      }
   }

   private void rotateToSafeSide(Minecraft minecraft) {
      this.clearUseInputAndDelay(minecraft);
      if (minecraft.player.tickCount >= this.nextActionTick) {
         boolean useSilentAim = this.usesSilentSafeAim();
         float rotationSpeed = settingAsFloat(this.getSetting("Safe Rotation Speed", 10));
         float currentYaw;
         if (useSilentAim) {
            currentYaw = AimAssist.getSilentServerYaw();
         } else {
            currentYaw = minecraft.player.getYRot();
         }

         float currentPitch;
         if (useSilentAim) {
            currentPitch = AimAssist.getSilentServerPitch();
         } else {
            currentPitch = minecraft.player.getXRot();
         }

         float nextYaw = this.stepRotation(currentYaw, this.sideYaw, rotationSpeed);
         float targetPitch = this.sidePitch;
         float nextPitch = this.stepRotation(currentPitch, targetPitch, rotationSpeed);
         this.steppedYaw = nextYaw;
         this.steppedPitch = nextPitch;
         this.applyRotation(minecraft, nextYaw, nextPitch, useSilentAim);
         boolean rotationAligned = this.rotationReached(this.sideYaw, this.sidePitch, nextYaw, nextPitch);
         BlockHitResult blockHitResult = this.currentBlockHitResult(minecraft);
         boolean targetingSafeSide;
         if (blockHitResult == null || !blockHitResult.getBlockPos().relative(blockHitResult.getDirection()).equals(this.safeSidePosition) && !blockHitResult.getBlockPos().equals(this.safeSidePosition)) {
            targetingSafeSide = false;
         } else {
            targetingSafeSide = true;
         }

         if (rotationAligned && targetingSafeSide) {
            this.phase = AutoAnchorPhase.SAFE_PLACE_GLOWSTONE;
         }
      }
   }

   private void placeGlowstoneFromSafeSide(Minecraft minecraft) {
      this.clearUseInputAndDelay(minecraft);
      boolean usesSilentAim = this.usesSilentSafeAim();
      float targetYaw = this.sideYaw;
      float targetPitch = this.sidePitch;
      boolean silentAim = usesSilentAim;
      this.applyRotation(minecraft, targetYaw, targetPitch, silentAim);
      BlockHitResult blockHitResult = this.currentBlockHitResult(minecraft);
      if (blockHitResult != null && (blockHitResult.getBlockPos().relative(blockHitResult.getDirection()).equals(this.safeSidePosition) || blockHitResult.getBlockPos().equals(this.safeSidePosition))) {
         if (!minecraft.player.getMainHandItem().is(Items.GLOWSTONE)) {
            int glowstoneSlot = this.findGlowstoneSlot(minecraft);
            if (glowstoneSlot == -1) {
               this.restoreHotbarSelection(minecraft);
               this.clearSilentRotationAndSafeSide();
               this.resetSequence();
            } else {
               this.selectHotbarSlot(minecraft, glowstoneSlot);
            }
         } else if (this.useItemOnBlock(minecraft, blockHitResult).consumesAction()) {
            this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_ANCHOR;
         }
      } else {
         this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_SIDE;
      }
   }

   private void rotateToAnchor(Minecraft minecraft) {
      this.clearUseInputAndDelay(minecraft);
      if (this.anchorPosition != null) {
         Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
         Vec3 eyePosition = minecraft.player.getEyePosition();
         BlockPos anchorBlock = this.anchorPosition;
         Direction targetFace = anchorFace;
         Vec3 targetPoint = pointOnBlockFace(anchorBlock, targetFace);
         float[] targetRotation = rotationsToward(eyePosition, targetPoint);
         this.anchorYaw = targetRotation[0];
         this.anchorPitch = targetRotation[1];
      }

      boolean useSilentAim = this.usesSilentSafeAim();
      float rotationSpeed = settingAsFloat(this.getSetting("Safe Rotation Speed", 10));
      float currentYaw;
      if (useSilentAim) {
         currentYaw = AimAssist.getSilentServerYaw();
      } else {
         currentYaw = minecraft.player.getYRot();
      }

      float currentPitch;
      if (useSilentAim) {
         currentPitch = AimAssist.getSilentServerPitch();
      } else {
         currentPitch = minecraft.player.getXRot();
      }

      float nextYaw = this.stepRotation(currentYaw, this.anchorYaw, rotationSpeed);
      float targetPitch = this.anchorPitch;
      float nextPitch = this.stepRotation(currentPitch, targetPitch, rotationSpeed);
      this.steppedYaw = nextYaw;
      this.steppedPitch = nextPitch;
      this.applyRotation(minecraft, nextYaw, nextPitch, useSilentAim);
      boolean rotationAligned = this.rotationReached(this.anchorYaw, this.anchorPitch, nextYaw, nextPitch);
      BlockHitResult blockHitResult = this.currentBlockHitResult(minecraft);
      boolean targetingAnchor;
      if (blockHitResult != null && blockHitResult.getBlockPos().equals(this.anchorPosition)) {
         targetingAnchor = true;
      } else {
         targetingAnchor = false;
      }

      if (rotationAligned && targetingAnchor) {
         this.phase = AutoAnchorPhase.SAFE_EXPLODE;
      }
   }

   private void explodeFromSafeSide(Minecraft minecraft) {
      this.clearUseInputAndDelay(minecraft);
      if (this.anchorPosition != null) {
         Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
         Vec3 eyePosition = minecraft.player.getEyePosition();
         BlockPos anchorBlock = this.anchorPosition;
         Direction targetFace = anchorFace;
         Vec3 targetPoint = pointOnBlockFace(anchorBlock, targetFace);
         float[] targetRotation = rotationsToward(eyePosition, targetPoint);
         this.anchorYaw = targetRotation[0];
         this.anchorPitch = targetRotation[1];
      }

      boolean usesSilentAim = this.usesSilentSafeAim();
      float targetYaw = this.anchorYaw;
      float targetPitch = this.anchorPitch;
      boolean silentAim = usesSilentAim;
      this.applyRotation(minecraft, targetYaw, targetPitch, silentAim);
      if (this.anchorPosition == null) {
         this.restoreHotbarSelection(minecraft);
         this.clearSilentRotationAndSafeSide();
         this.resetSequence();
      } else if (!this.isRespawnAnchorAt(minecraft, this.anchorPosition)) {
         this.restoreHotbarSelection(minecraft);
         this.clearSilentRotationAndSafeSide();
         this.resetSequence();
      } else {
         BlockHitResult blockHitResult = this.currentBlockHitResult(minecraft);
         if (blockHitResult != null && blockHitResult.getBlockPos().equals(this.anchorPosition)) {
            this.restoreHotbarSelection(minecraft);
            if (!minecraft.player.getMainHandItem().is(Items.GLOWSTONE)) {
               if (this.useItemOnBlock(minecraft, blockHitResult).consumesAction()) {
                  this.clearSilentRotationAndSafeSide();
                  this.phase = AutoAnchorPhase.DONE;
               }
            }
         } else {
            this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_ANCHOR;
         }
      }
   }

   private void tickSilentMode(Minecraft minecraft) {
      boolean bindDown = isBindDown(minecraft, this.getSetting("Silent Bind", "None"));
      boolean bindJustPressed;
      if (bindDown && !this.bindWasPressed) {
         bindJustPressed = true;
      } else {
         bindJustPressed = false;
      }

      this.bindWasPressed = bindDown;
      if (this.phase == AutoAnchorPhase.IDLE && bindJustPressed && !this.beginSilentSequence(minecraft)) {
         this.bindWasPressed = false;
      } else {
         switch (this.phase) {
            case SILENT_SAFE_EXPLODE -> this.explodeFromSafeSideSilently(minecraft);
            case SILENT_SAFE_ROTATE_TO_ANCHOR -> this.rotateToAnchorSilently(minecraft);
            case DONE -> {
               this.clearSilentRotationAndSafeSide();
               this.resetSequence();
               if (bindDown) {
                  this.bindWasPressed = false;
               }
            }
            case SILENT_EXPLODE_WAIT -> this.waitAndExplodeSilently(minecraft);
            case SILENT_CHARGE -> this.chargeAnchorSilently(minecraft);
            case SILENT_SAFE_PLACE_GLOWSTONE -> this.placeGlowstoneFromSafeSideSilently(minecraft);
            case SILENT_SAFE_ROTATE_TO_SIDE -> this.rotateToSafeSideSilently(minecraft);
            case SILENT_PLACE_ANCHOR -> this.placeAnchor(minecraft);
            default -> {
            }
         }
      }
   }

   private boolean beginSilentSequence(Minecraft minecraft) {
      Player targetPlayer = this.nearestTargetPlayer(minecraft);
      if (targetPlayer == null) {
         return false;
      } else {
         BlockPos placementPosition = this.findAnchorPlacementPosition(minecraft, targetPlayer);
         if (placementPosition == null) {
            return false;
         } else {
            this.anchorPosition = placementPosition;
            Vec3 eyePosition = minecraft.player.getEyePosition();
            Direction anchorFace = this.bestVisibleAnchorFace(minecraft, placementPosition);
            float[] anchorRotation = rotationsToward(eyePosition, pointOnBlockFace(placementPosition, anchorFace));
            this.anchorYaw = anchorRotation[0];
            this.anchorPitch = anchorRotation[1];
            AimAssist.setSilentRotation(this.anchorYaw, this.anchorPitch);
            int explodeDelay = settingAsInt(this.getSetting("Explode Delay", 0));
            int currentTick = minecraft.player.tickCount;
            int delayTicks = explodeDelay;
            int nonnegativeDelayTicks = Math.max(0, delayTicks);
            int scheduledActionTick = currentTick + nonnegativeDelayTicks;
            this.nextActionTick = scheduledActionTick;
            this.phase = AutoAnchorPhase.SILENT_PLACE_ANCHOR;
            return true;
         }
      }
   }

   private void placeAnchor(Minecraft minecraft) {
      if (this.anchorPosition == null) {
         this.restoreHotbarSelection(minecraft);
         this.resetSequence();
      } else if (this.isRespawnAnchorAt(minecraft, this.anchorPosition)) {
         this.phase = AutoAnchorPhase.SILENT_CHARGE;
      } else {
         int anchorSlot = this.findAnchorSlot(minecraft);
         if (anchorSlot == -1) {
            this.restoreHotbarSelection(minecraft);
            this.resetSequence();
         } else {
            this.selectHotbarSlot(minecraft, anchorSlot);
            if (minecraft.player.getMainHandItem().is(Items.RESPAWN_ANCHOR)) {
               Vec3 eyePosition = minecraft.player.getEyePosition();
               double maximumReachSquared = 20.25;
               Direction placementDirection = null;
               Direction[] searchDirections = new Direction[6];
               Direction downwardDirection = Direction.DOWN;
               searchDirections[0] = downwardDirection;
               Direction northwardDirection = Direction.NORTH;
               searchDirections[1] = northwardDirection;
               Direction southwardDirection = Direction.SOUTH;
               searchDirections[2] = southwardDirection;
               Direction westwardDirection = Direction.WEST;
               searchDirections[3] = westwardDirection;
               Direction eastwardDirection = Direction.EAST;
               searchDirections[4] = eastwardDirection;
               Direction upwardDirection = Direction.UP;
               searchDirections[5] = upwardDirection;

               for (Direction direction : searchDirections) {
                  BlockPos adjacentBlock = this.anchorPosition.relative(direction);
                  BlockState adjacentBlockState = minecraft.level.getBlockState(adjacentBlock);
                  if (adjacentBlockState.isSolid() && !adjacentBlockState.is(Blocks.BEDROCK)) {
                     Direction faceTowardPlayer = direction.getOpposite();
                     double hitX = adjacentBlock.getX() + 0.5 + faceTowardPlayer.getStepX() * 0.5;
                     double hitY = adjacentBlock.getY() + 0.5 + faceTowardPlayer.getStepY() * 0.5;
                     double hitZ = adjacentBlock.getZ() + 0.5 + faceTowardPlayer.getStepZ() * 0.5;
                     Vec3 hitPoint = new Vec3(hitX, hitY, hitZ);
                     if (hitPoint.distanceToSqr(eyePosition) <= maximumReachSquared) {
                        placementDirection = direction;
                        break;
                     }
                  }
               }

               if (placementDirection == null) {
                  this.restoreHotbarSelection(minecraft);
                  this.resetSequence();
               } else {
                  BlockPos adjacentBlock = this.anchorPosition.relative(placementDirection);
                  Direction clickedFace = placementDirection.getOpposite();
                  double clickX = adjacentBlock.getX() + 0.5 + clickedFace.getStepX() * 0.5;
                  double clickY = adjacentBlock.getY() + 0.5 + clickedFace.getStepY() * 0.5;
                  double clickZ = adjacentBlock.getZ() + 0.5 + clickedFace.getStepZ() * 0.5;
                  Vec3 clickPoint = new Vec3(clickX, clickY, clickZ);
                  BlockHitResult placementHitResult = new BlockHitResult(clickPoint, clickedFace, adjacentBlock, false);
                  float originalYaw = minecraft.player.getYRot();
                  float originalPitch = minecraft.player.getXRot();
                  float[] placementRotation = rotationsToward(minecraft.player.getEyePosition(), clickPoint);
                  minecraft.player.setYRot(placementRotation[0]);
                  minecraft.player.setXRot(placementRotation[1]);
                  InteractionResult placementResult = minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND, placementHitResult);
                  minecraft.player.setYRot(originalYaw);
                  minecraft.player.setXRot(originalPitch);
                  if (placementResult.consumesAction()) {
                     minecraft.player.swing(InteractionHand.MAIN_HAND);
                     Vec3 updatedEyePosition = minecraft.player.getEyePosition();
                     Direction visibleAnchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
                     BlockPos anchorBlock = this.anchorPosition;
                     Direction targetFace = visibleAnchorFace;
                     float[] anchorRotation = rotationsToward(updatedEyePosition, pointOnBlockFace(anchorBlock, targetFace));
                     this.anchorYaw = anchorRotation[0];
                     this.anchorPitch = anchorRotation[1];
                     AimAssist.setSilentRotation(this.anchorYaw, this.anchorPitch);
                     this.phase = AutoAnchorPhase.SILENT_CHARGE;
                  }
               }
            }
         }
      }
   }

   private int findAnchorSlot(Minecraft minecraft) {
      for (int slot = 0; slot < 9; slot++) {
         if (minecraft.player.getInventory().getItem(slot).is(Items.RESPAWN_ANCHOR)) {
            return slot;
         }
      }

      return -1;
   }

   private void chargeAnchorSilently(Minecraft minecraft) {
      if (this.anchorPosition == null) {
         this.restoreHotbarSelection(minecraft);
         this.resetSequence();
      } else if (!this.isRespawnAnchorAt(minecraft, this.anchorPosition)) {
         this.restoreHotbarSelection(minecraft);
         this.resetSequence();
      } else if (this.anchorCharge(minecraft, this.anchorPosition) != 0) {
         String anchorMode = this.getSetting("Anchor Mode", "Normal");
         if ("Safe".equals(anchorMode)) {
            if (!this.isAnchorFullyOccluded(minecraft, this.anchorPosition) && this.findSafeSideBlock(minecraft, this.anchorPosition)) {
               this.phase = AutoAnchorPhase.SILENT_SAFE_ROTATE_TO_SIDE;
            } else {
               this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
            }
         } else {
            this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
         }
      } else {
         int glowstoneSlot = this.findGlowstoneSlot(minecraft);
         if (glowstoneSlot == -1) {
            this.restoreHotbarSelection(minecraft);
            this.resetSequence();
         } else {
            this.selectHotbarSlot(minecraft, glowstoneSlot);
            if (minecraft.player.getMainHandItem().is(Items.GLOWSTONE)) {
               Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
               BlockPos anchorBlock = this.anchorPosition;
               Direction targetFace = anchorFace;
               BlockHitResult anchorHitResult = hitResultOnBlockFace(anchorBlock, targetFace);
               if (!this.useItemOnBlock(minecraft, anchorHitResult).consumesAction()) {
                  this.restoreHotbarSelection(minecraft);
                  this.resetSequence();
               } else {
                  String configuredAnchorMode = this.getSetting("Anchor Mode", "Normal");
                  String safeAnchorMode = "Safe";
                  String currentAnchorMode = configuredAnchorMode;
                  if (safeAnchorMode.equals(currentAnchorMode)) {
                     if (!this.isAnchorFullyOccluded(minecraft, this.anchorPosition) && this.findSafeSideBlock(minecraft, this.anchorPosition)) {
                        this.phase = AutoAnchorPhase.SILENT_SAFE_ROTATE_TO_SIDE;
                     } else {
                        this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
                     }
                  } else {
                     this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
                  }
               }
            }
         }
      }
   }

   private void waitAndExplodeSilently(Minecraft minecraft) {
      if (this.anchorPosition != null) {
         Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
         Vec3 eyePosition = minecraft.player.getEyePosition();
         BlockPos anchorBlock = this.anchorPosition;
         Direction targetFace = anchorFace;
         Vec3 targetPoint = pointOnBlockFace(anchorBlock, targetFace);
         float[] anchorRotation = rotationsToward(eyePosition, targetPoint);
         this.anchorYaw = anchorRotation[0];
         this.anchorPitch = anchorRotation[1];
         AimAssist.setSilentRotation(this.anchorYaw, this.anchorPitch);
      }

      if (minecraft.player.tickCount >= this.nextActionTick) {
         if (this.anchorPosition == null) {
            this.restoreHotbarSelection(minecraft);
            this.resetSequence();
         } else if (!this.isRespawnAnchorAt(minecraft, this.anchorPosition)) {
            this.restoreHotbarSelection(minecraft);
            this.resetSequence();
         } else {
            if (this.detonationTimeoutTick < 0) {
               this.detonationTimeoutTick = minecraft.player.tickCount + 10;
            }

            if (minecraft.player.tickCount > this.detonationTimeoutTick) {
               this.restoreHotbarSelection(minecraft);
               this.clearSilentRotationAndSafeSide();
               this.resetSequence();
            } else {
               this.restoreHotbarSelection(minecraft);
               if (!minecraft.player.getMainHandItem().is(Items.GLOWSTONE)) {
                  Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
                  BlockHitResult anchorHitResult = hitResultOnBlockFace(this.anchorPosition, anchorFace);
                  if (this.useItemOnBlock(minecraft, anchorHitResult).consumesAction()) {
                     this.phase = AutoAnchorPhase.DONE;
                  }
               }
            }
         }
      }
   }

   private void rotateToSafeSideSilently(Minecraft minecraft) {
      if (minecraft.player.tickCount >= this.nextActionTick) {
         float rotationSpeed = settingAsFloat(this.getSetting("Safe Rotation Speed", 10));
         float currentServerYaw = AimAssist.getSilentServerYaw();
         float currentServerPitch = AimAssist.getSilentServerPitch();
         float currentYaw = currentServerYaw;
         float targetYaw = this.sideYaw;
         float nextYaw = this.stepRotation(currentYaw, targetYaw, rotationSpeed);
         float nextPitch = this.stepRotation(currentServerPitch, this.sidePitch, rotationSpeed);
         AimAssist.setSilentRotation(nextYaw, nextPitch);
         if (this.rotationReached(this.sideYaw, this.sidePitch, nextYaw, nextPitch)) {
            this.phase = AutoAnchorPhase.SILENT_SAFE_PLACE_GLOWSTONE;
         }
      }
   }

   private void placeGlowstoneFromSafeSideSilently(Minecraft var1) {
      AimAssist.setSilentRotation(this.sideYaw, this.sidePitch);
      if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
         int var37 = this.findGlowstoneSlot(var1);
         if (var37 == -1) {
            this.restoreHotbarSelection(var1);
            this.clearSilentRotationAndSafeSide();
            this.resetSequence();
         } else {
            this.selectHotbarSlot(var1, var37);
         }
      } else {
         BlockHitResult var5 = this.safeSideHitResult(var1);
         if (var5 != null) {
            if (this.useItemOnBlock(var1, var5).consumesAction()) {
               this.phase = AutoAnchorPhase.SILENT_SAFE_ROTATE_TO_ANCHOR;
            }
         }
      }
   }

   private void rotateToAnchorSilently(Minecraft var1) {
      if (this.anchorPosition != null) {
         Direction var10000 = this.bestVisibleAnchorFace(var1, this.anchorPosition);
         Vec3 var18 = var1.player.getEyePosition();
         BlockPos var36 = this.anchorPosition;
         Direction var50 = var10000;
         Vec3 var37 = pointOnBlockFace(var36, var50);
         float[] var9 = rotationsToward(var18, var37);
         this.anchorYaw = var9[0];
         this.anchorPitch = var9[1];
      }

      float var63 = settingAsFloat(this.getSetting("Safe Rotation Speed", 10));
      float var64 = AimAssist.getSilentServerYaw();
      float var65 = AimAssist.getSilentServerPitch();
      float var10 = this.stepRotation(var64, this.anchorYaw, var63);
      float var11 = this.stepRotation(var65, this.anchorPitch, var63);
      AimAssist.setSilentRotation(var10, var11);
      if (this.rotationReached(this.anchorYaw, this.anchorPitch, var10, var11)) {
         this.phase = AutoAnchorPhase.SILENT_SAFE_EXPLODE;
      }
   }

   private void explodeFromSafeSideSilently(Minecraft var1) {
      if (this.anchorPosition != null) {
         Direction var10000 = this.bestVisibleAnchorFace(var1, this.anchorPosition);
         Vec3 var14 = var1.player.getEyePosition();
         BlockPos var56 = this.anchorPosition;
         Direction var81 = var10000;
         Vec3 var57 = pointOnBlockFace(var56, var81);
         float[] var7 = rotationsToward(var14, var57);
         this.anchorYaw = var7[0];
         this.anchorPitch = var7[1];
      }

      AimAssist.setSilentRotation(this.anchorYaw, this.anchorPitch);
      if (this.anchorPosition == null) {
         this.restoreHotbarSelection(var1);
         this.clearSilentRotationAndSafeSide();
         this.resetSequence();
      } else if (!this.isRespawnAnchorAt(var1, this.anchorPosition)) {
         this.restoreHotbarSelection(var1);
         this.clearSilentRotationAndSafeSide();
         this.resetSequence();
      } else {
         if (this.detonationTimeoutTick < 0) {
            this.detonationTimeoutTick = var1.player.tickCount + 10;
         }

         if (var1.player.tickCount > this.detonationTimeoutTick) {
            this.restoreHotbarSelection(var1);
            this.clearSilentRotationAndSafeSide();
            this.resetSequence();
         } else {
            this.restoreHotbarSelection(var1);
            if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
               Direction var90 = this.bestVisibleAnchorFace(var1, this.anchorPosition);
               BlockHitResult var91 = hitResultOnBlockFace(this.anchorPosition, var90);
               if (this.useItemOnBlock(var1, var91).consumesAction()) {
                  this.clearSilentRotationAndSafeSide();
                  this.phase = AutoAnchorPhase.DONE;
               }
            }
         }
      }
   }

   private Player nearestTargetPlayer(Minecraft var1) {
      List<? extends Player> var10000 = var1.level.players();
      Player var7 = null;
      double var8 = Double.MAX_VALUE;

      for (Player var11 : var10000) {
         if (var11 != var1.player) {
            double var12 = var1.player.distanceToSqr(var11);
            if (var12 < var8 && var12 < 64.0) {
               var8 = var12;
               var7 = var11;
            }
         }
      }

      return var7;
   }

   private BlockPos findAnchorPlacementPosition(Minecraft var1, LivingEntity var2) {
      Vec3 var19 = var1.player.getEyePosition();
      double var20 = 20.25;
      BlockPos var22 = var1.player.blockPosition();
      BlockPos var24 = null;
      double var25 = -1.0;

      for (int var27 = -5; var27 <= 5; var27++) {
         for (int var28 = -5; var28 <= 5; var28++) {
            for (int var29 = -5; var29 <= 5; var29++) {
               BlockPos var30 = var22.offset(var27, var28, var29);
               if (var1.level.getBlockState(var30).isAir() || var1.level.getBlockState(var30).canBeReplaced()) {
                  AABB var74 = new AABB(var30);
                  ClientLevel var76 = var1.level;
                  Class<LivingEntity> var152 = LivingEntity.class;
                  Predicate var203 = var0 -> true;
                  if (var76.getEntitiesOfClass(var152, var74, var203).isEmpty()) {
                     Vec3 var32 = Vec3.atCenterOf(var30);
                     if (!(var32.distanceToSqr(var19) > var20)) {
                        boolean var33 = false;
                        Direction[] var87 = new Direction[6];
                        Direction var204 = Direction.DOWN;
                        var87[0] = var204;
                        Direction var205 = Direction.NORTH;
                        var87[1] = var205;
                        Direction var206 = Direction.SOUTH;
                        var87[2] = var206;
                        Direction var207 = Direction.WEST;
                        var87[3] = var207;
                        Direction var208 = Direction.EAST;
                        var87[4] = var208;
                        Direction var209 = Direction.UP;
                        var87[5] = var209;

                        for (Direction var37 : var87) {
                           BlockPos var38 = var30.relative(var37);
                           BlockState var39 = var1.level.getBlockState(var38);
                           if (var39.isSolid() && !var39.is(Blocks.BEDROCK)) {
                              Direction var40 = var37.getOpposite();
                              double var180 = var38.getX() + 0.5 + var40.getStepX() * 0.5;
                              double var226 = var38.getY() + 0.5 + var40.getStepY() * 0.5;
                              double var252 = var38.getZ() + 0.5 + var40.getStepZ() * 0.5;
                              Vec3 var105 = new Vec3(var180, var226, var252);
                              if (var105.distanceToSqr(var19) <= var20) {
                                 var33 = true;
                                 break;
                              }
                           }
                        }

                        if (var33) {
                           double var272 = var32.distanceTo(var2.getEyePosition());
                           if (!(var272 >= 10.0)) {
                              double var211 = var2.getX();
                              double var236 = var2.getY() + var2.getBbHeight() * 0.5;
                              double var262 = var2.getZ();
                              Vec3 var162 = new Vec3(var211, var236, var262);
                              double var274 = var32.distanceTo(var162);
                              if (!(var274 > 3.0)) {
                                 double var276 = this.sampleLineOfSight(var1, var32, var2);
                                 if (!(var276 <= 0.0)) {
                                    double var42 = 5.0 * (1.0 - var272 / 10.0) * var276 / Math.max(0.5, var274);
                                    if (var42 > var25) {
                                       var25 = var42;
                                       var24 = var30;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var24;
   }

   private double sampleLineOfSight(Minecraft var1, Vec3 var2, LivingEntity var3) {
      AABB var13 = var3.getBoundingBox();
      int var14 = 0;
      int var15 = 0;
      double[] var37 = new double[2];
      double var93 = var13.minX;
      var37[0] = var93;
      double var96 = var13.maxX;
      var37[1] = var96;

      for (double var19 : var37) {
         double[] var46 = new double[2];
         double var99 = var13.minY;
         var46[0] = var99;
         double var102 = var13.maxY;
         var46[1] = var102;

         for (double var24 : var46) {
            double[] var55 = new double[2];
            double var105 = var13.minZ;
            var55[0] = var105;
            double var108 = var13.maxZ;
            var55[1] = var108;

            for (double var10 : var55) {
               Vec3 var63 = new Vec3(var19, var24, var10);
               ClientLevel var65 = var1.level;
               Block var9 = Block.COLLIDER;
               Fluid var112 = Fluid.NONE;
               ClipContext var81 = new ClipContext(var2, var63, var9, var112, var3);
               if (var65.clip(var81).getType() == Type.MISS) {
                  var14++;
               }

               var15++;
            }
         }
      }

      double var73;
      if (var15 == 0) {
         var73 = 0.0;
      } else {
         var73 = (double)var14 / var15;
      }

      return var73;
   }

   private BlockHitResult safeSideHitResult(Minecraft var1) {
      if (this.safeSidePosition == null) {
         return null;
      } else if (!(
         var1.hitResult instanceof BlockHitResult var13
            && (var13.getBlockPos().relative(var13.getDirection()).equals(this.safeSidePosition) || var13.getBlockPos().equals(this.safeSidePosition))
      )) {
         for (Direction var16 : Direction.values()) {
            BlockPos var17 = this.safeSidePosition.relative(var16);
            if (!var17.equals(this.anchorPosition) && var1.level.getBlockState(var17).isSolid()) {
               Vec3 var64 = Vec3.atCenterOf(var17)
                  .add(var16.getOpposite().getStepX() * 0.5, var16.getOpposite().getStepY() * 0.5, var16.getOpposite().getStepZ() * 0.5);
               Direction var72 = var16.getOpposite();
               return new BlockHitResult(var64, var72, var17, false);
            }
         }

         return null;
      } else {
         return var13;
      }
   }

   private static BlockHitResult hitResultOnBlockFace(BlockPos var0, Direction var1) {
      Vec3 var4 = Vec3.atCenterOf(var0).add(var1.getStepX() * 0.5, var1.getStepY() * 0.5, var1.getStepZ() * 0.5);
      return new BlockHitResult(var4, var1, var0, false);
   }

   private boolean findSafeSideBlock(Minecraft var1, BlockPos var2) {
      Vec3 var11 = var1.player.getEyePosition();
      Vec3 var12 = Vec3.atCenterOf(var2);
      Direction var160 = this.bestVisibleAnchorFace(var1, var2);
      Vec3 var161 = pointOnBlockFace(var2, var160);
      float[] var15 = rotationsToward(var11, var161);
      this.anchorYaw = var15[0];
      this.anchorPitch = var15[1];
      float var16 = var1.player.getYRot();
      float var17 = var1.player.getXRot();
      AABB var18 = var1.player.getBoundingBox();
      BlockPos var19 = null;
      float var20 = Float.MAX_VALUE;

      for (int var21 = -1; var21 <= 1; var21++) {
         for (int var22 = -1; var22 <= 1; var22++) {
            for (int var23 = -1; var23 <= 1; var23++) {
               if (var21 != 0 || var22 != 0 || var23 != 0) {
                  BlockPos var24 = var2.offset(var21, var22, var23);
                  if (var1.level.getBlockState(var24).isAir() || var1.level.getBlockState(var24).canBeReplaced()) {
                     AABB var173 = new AABB(var24);
                     if (!var18.intersects(var173) && lineIntersectsBlock(var12, var11, var24)) {
                        Vec3 var25 = null;
                        float var26 = Float.MAX_VALUE;

                        for (Direction var30 : Direction.values()) {
                           BlockPos var31 = var24.relative(var30);
                           if (!var31.equals(var2) && var1.level.getBlockState(var31).isSolid()) {
                              double var10000 = var24.getX() + 0.5 + var30.getStepX() * 0.5;
                              double var34 = var24.getY() + 0.5 + var30.getStepY() * 0.5;
                              double var36 = var24.getZ() + 0.5 + var30.getStepZ() * 0.5;
                              double var234 = var10000;
                              Vec3 var147 = new Vec3(var234, var34, var36);
                              float[] var39 = rotationsToward(var11, var147);
                              float var40 = Math.abs(wrapDegrees(var39[0] - var16)) + Math.abs(wrapDegrees(var39[1] - var17));
                              if (var40 < var26) {
                                 var26 = var40;
                                 var25 = var147;
                              }
                           }
                        }

                        if (var25 != null) {
                           float[] var245 = rotationsToward(var11, var25);
                           float var246 = Math.abs(wrapDegrees(var245[0] - var16)) + Math.abs(wrapDegrees(var245[1] - var17));
                           if (var246 < var20) {
                              var20 = var246;
                              var19 = var24;
                              this.sideYaw = var245[0];
                              this.sidePitch = var245[1];
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (var19 == null) {
         return false;
      } else {
         this.safeSidePosition = var19;
         return true;
      }
   }

   private static boolean lineIntersectsBlock(Vec3 var0, Vec3 var1, BlockPos var2) {
      double var10000 = 1.0E-4;
      double var11 = var2.getX();
      double var13 = var11 + 1.0;
      double var15 = var2.getY();
      double var17 = var15 + 1.0;
      double var19 = var2.getZ();
      double var21 = var19 + 1.0;
      double var23 = var1.x - var0.x;
      double var25 = var1.y - var0.y;
      double var27 = var1.z - var0.z;
      double var29 = 0.0;
      double var31 = 1.0;
      if (Math.abs(var23) < 1.0E-10) {
         if (var0.x <= var11 + 1.0E-4 || var0.x >= var13 - 1.0E-4) {
            return false;
         }
      } else {
         double var361 = (var11 - var0.x) / var23;
         double var365 = (var13 - var0.x) / var23;
         if (var361 > var365) {
            var10000 = var361;
            var361 = var365;
            var365 = var10000;
         }

         var29 = Math.max(var29, var361 + 1.0E-4);
         var31 = Math.min(var31, var365 - 1.0E-4);
         if (var29 > var31) {
            return false;
         }
      }

      if (Math.abs(var25) < 1.0E-10) {
         if (var0.y <= var15 + 1.0E-4 || var0.y >= var17 - 1.0E-4) {
            return false;
         }
      } else {
         double var33 = (var15 - var0.y) / var25;
         double var35 = (var17 - var0.y) / var25;
         if (var33 > var35) {
            var10000 = var33;
            var33 = var35;
            var35 = var10000;
         }

         var29 = Math.max(var29, var33 + 1.0E-4);
         var31 = Math.min(var31, var35 - 1.0E-4);
         if (var29 > var31) {
            return false;
         }
      }

      if (Math.abs(var27) < 1.0E-10) {
         if (var0.z <= var19 + 1.0E-4 || var0.z >= var21 - 1.0E-4) {
            return false;
         }
      } else {
         double var359 = (var19 - var0.z) / var27;
         double var363 = (var21 - var0.z) / var27;
         if (var359 > var363) {
            var10000 = var359;
            var359 = var363;
            var363 = var10000;
         }

         if (Math.max(var29, var359 + 1.0E-4) > Math.min(var31, var363 - 1.0E-4)) {
            return false;
         }
      }

      return true;
   }

   private Direction bestVisibleAnchorFace(Minecraft var1, BlockPos var2) {
      float var11 = var1.player.getYRot();
      float var12 = var1.player.getXRot();
      Vec3 var13 = var1.player.getEyePosition();
      Direction var14 = null;
      float var15 = Float.MAX_VALUE;

      for (Direction var19 : Direction.values()) {
         if (!var1.level.getBlockState(var2.relative(var19)).isSolid()) {
            Vec3 var20 = pointOnBlockFace(var2, var19);
            ClientLevel var10000 = var1.level;
            Block var8 = Block.COLLIDER;
            Fluid var9 = Fluid.NONE;
            LocalPlayer var94 = var1.player;
            ClipContext var80 = new ClipContext(var13, var20, var8, var9, var94);
            BlockHitResult var21 = var10000.clip(var80);
            boolean var75;
            if (var21.getType() != Type.MISS && (!(var21 instanceof BlockHitResult) || !var21.getBlockPos().equals(var2))) {
               var75 = false;
            } else {
               var75 = true;
            }

            if (var75) {
               float[] var95 = rotationsToward(var13, var20);
               float var24 = Math.abs(wrapDegrees(var95[0] - var11)) + Math.abs(wrapDegrees(var95[1] - var12));
               if (var24 < var15) {
                  var15 = var24;
                  var14 = var19;
               }
            }
         }
      }

      Direction var74;
      if (var14 != null) {
         var74 = var14;
      } else {
         var74 = Direction.UP;
      }

      return var74;
   }

   private static Vec3 pointOnBlockFace(BlockPos var0, Direction var1) {
      return Vec3.atCenterOf(var0).add(var1.getStepX() * 0.5, var1.getStepY() * 0.5, var1.getStepZ() * 0.5);
   }

   private boolean isAnchorFullyOccluded(Minecraft var1, BlockPos var2) {
      if (var1.level != null && var1.player != null) {
         Vec3 var14 = var1.player.getEyePosition();
         Vec3 var15 = var1.player.position().add(0.0, 0.1, 0.0);
         Vec3 var10000 = var14.add(var15).scale(0.5);
         Vec3[] var45 = new Vec3[]{var14, null, null};
         Vec3 var100 = var10000;
         var45[1] = var100;
         var45[2] = var15;
         Vec3[] var18 = new Vec3[6];
         Direction[] var19 = Direction.values();

         for (int var20 = 0; var20 < 6; var20++) {
            var18[var20] = pointOnBlockFace(var2, var19[var20]);
         }

         for (Vec3 var23 : var45) {
            for (Vec3 var109 : var18) {
               ClientLevel var66 = var1.level;
               Vec3 var9 = var109;
               Block var106 = Block.COLLIDER;
               Fluid var12 = Fluid.NONE;
               LocalPlayer var107 = var1.player;
               ClipContext var91 = new ClipContext(var23, var9, var106, var12, var107);
               BlockHitResult var28 = var66.clip(var91);
               boolean var77;
               if (var28.getType() != Type.MISS && (!(var28 instanceof BlockHitResult) || !var28.getBlockPos().equals(var2))) {
                  var77 = false;
               } else {
                  var77 = true;
               }

               if (var77) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isBindDown(Minecraft var0, String var1) {
      if (var1 != null && !var1.isEmpty() && !"None".equalsIgnoreCase(var1)) {
         long windowHandle = var0.getWindow().handle();
         return switch (var1) {
            case "Mouse 1" -> GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
            case "Mouse 2" -> GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
            case "Mouse 3" -> GLFW.glfwGetMouseButton(windowHandle, 2) == 1;
            case "Mouse 4" -> GLFW.glfwGetMouseButton(windowHandle, 3) == 1;
            case "Mouse 5" -> GLFW.glfwGetMouseButton(windowHandle, 4) == 1;
            default -> {
               int keyCode = keyCodeForName(var1);
               yield keyCode != -1 && GLFW.glfwGetKey(windowHandle, keyCode) == 1;
            }
         };
      } else {
         return false;
      }
   }

   private static int keyCodeForName(String keyName) {
      return switch (keyName) {
         case "Space" -> GLFW.GLFW_KEY_SPACE;
         case "Esc" -> GLFW.GLFW_KEY_ESCAPE;
         case "Enter" -> GLFW.GLFW_KEY_ENTER;
         case "Tab" -> GLFW.GLFW_KEY_TAB;
         case "Backspace" -> GLFW.GLFW_KEY_BACKSPACE;
         case "Insert" -> GLFW.GLFW_KEY_INSERT;
         case "Delete" -> GLFW.GLFW_KEY_DELETE;
         case "Right" -> GLFW.GLFW_KEY_RIGHT;
         case "Left" -> GLFW.GLFW_KEY_LEFT;
         case "Down" -> GLFW.GLFW_KEY_DOWN;
         case "Up" -> GLFW.GLFW_KEY_UP;
         case "Page Up" -> GLFW.GLFW_KEY_PAGE_UP;
         case "Page Down" -> GLFW.GLFW_KEY_PAGE_DOWN;
         case "Home" -> GLFW.GLFW_KEY_HOME;
         case "End" -> GLFW.GLFW_KEY_END;
         case "Caps Lock" -> GLFW.GLFW_KEY_CAPS_LOCK;
         case "Shift" -> GLFW.GLFW_KEY_LEFT_SHIFT;
         case "Ctrl" -> GLFW.GLFW_KEY_LEFT_CONTROL;
         case "Alt" -> GLFW.GLFW_KEY_LEFT_ALT;
         case "F1" -> GLFW.GLFW_KEY_F1;
         case "F2" -> GLFW.GLFW_KEY_F2;
         case "F3" -> GLFW.GLFW_KEY_F3;
         case "F4" -> GLFW.GLFW_KEY_F4;
         case "F5" -> GLFW.GLFW_KEY_F5;
         case "F6" -> GLFW.GLFW_KEY_F6;
         case "F7" -> GLFW.GLFW_KEY_F7;
         case "F8" -> GLFW.GLFW_KEY_F8;
         case "F9" -> GLFW.GLFW_KEY_F9;
         case "F10" -> GLFW.GLFW_KEY_F10;
         case "F11" -> GLFW.GLFW_KEY_F11;
         case "F12" -> GLFW.GLFW_KEY_F12;
         default -> {
            if (keyName.length() == 1) {
               char key = keyName.charAt(0);
               yield (key >= 'A' && key <= 'Z') || (key >= '0' && key <= '9') ? key : -1;
            }
            yield -1;
         }
      };
   }

   private boolean usesSilentSafeAim() {
      return "Silent".equals(this.getSetting("Safe Aim Mode", "Silent"));
   }

   private boolean rotationReached(float var1, float var2, float var3, float var4) {
      boolean var16;
      if (Math.abs(wrapDegrees(var1 - var3)) < 2.0F && Math.abs(wrapDegrees(var2 - var4)) < 2.0F) {
         var16 = true;
      } else {
         var16 = false;
      }

      return var16;
   }

   private float stepRotation(float var1, float var2, float var3) {
      float var6 = wrapDegrees(var2 - var1);
      float var19 = Math.min(Math.abs(var6), var3) * Math.signum(var6);
      return var1 + var19;
   }

   private void applyRotation(Minecraft var1, float var2, float var3, boolean var4) {
      float var19 = Math.max(-90.0F, Math.min(90.0F, var3));
      if (var4) {
         AimAssist.setSilentRotation(var2, var19);
      } else {
         var1.player.setYRot(var2);
         var1.player.setXRot(var19);
      }
   }

   private void clearSilentRotationAndSafeSide() {
      AimAssist.clearSilentRotation();
      this.safeSidePosition = null;
   }

   private static float[] rotationsToward(Vec3 var0, Vec3 var1) {
      Vec3 var7 = var1.subtract(var0);
      double var10000 = Math.sqrt(var7.x * var7.x + var7.z * var7.z);
      float var10 = (float)(Math.atan2(var7.x * -1.0, var7.z) * 180.0 / Math.PI);
      double var35 = var7.y;
      double var64 = var10000;
      float var75 = (float)(Math.atan2(var35, var64) * -1.0 * 180.0 / Math.PI);
      float[] var47 = new float[]{var10, 0.0F};
      float var74 = var75;
      var47[1] = var74;
      return var47;
   }

   private InteractionResult useItemOnBlock(Minecraft var1, BlockHitResult var2) {
      InteractionResult var7 = var1.gameMode.useItemOn(var1.player, InteractionHand.MAIN_HAND, var2);
      if (var7.consumesAction()) {
         var1.player.swing(InteractionHand.MAIN_HAND);
         this.setRightClickDelay(var1, USE_CLICK_DELAY_TICKS);
      }

      return var7;
   }

   private void clearUseInputAndDelay(Minecraft var1) {
      ((KeyMappingAccessor)var1.options.keyUse).setClickCount(0);
      this.setRightClickDelay(var1, USE_CLICK_DELAY_TICKS);
   }

   private void setRightClickDelay(Minecraft var1, int var2) {
      if (RIGHT_CLICK_DELAY_FIELD != null) {
         try {
            RIGHT_CLICK_DELAY_FIELD.setInt(var1, var2);
         } catch (IllegalAccessException var3) {
         }
      }
   }

   private BlockHitResult currentBlockHitResult(Minecraft var1) {
      HitResult var4 = var1.hitResult;
      return var4 instanceof BlockHitResult ? (BlockHitResult)var4 : null;
   }

   private boolean isRespawnAnchorAt(Minecraft var1, BlockPos var2) {
      return var2 != null && var1.level != null ? var1.level.getBlockState(var2).is(Blocks.RESPAWN_ANCHOR) : false;
   }

   private int anchorCharge(Minecraft var1, BlockPos var2) {
      return !this.isRespawnAnchorAt(var1, var2) ? 0 : (Integer)var1.level.getBlockState(var2).getValue(RespawnAnchorBlock.CHARGE);
   }

   private void resetSequence() {
      this.phase = AutoAnchorPhase.IDLE;
      this.anchorPosition = null;
      this.safeSidePosition = null;
      this.nextActionTick = 0;
      this.detonationTimeoutTick = -1;
      this.sideYaw = 0.0F;
      this.sidePitch = 0.0F;
      this.anchorYaw = 0.0F;
      this.anchorPitch = 0.0F;
      this.steppedYaw = 0.0F;
      this.steppedPitch = 0.0F;
   }

   private void restoreHotbarSelection(Minecraft var1) {
      if (this.originalHotbarSlot >= 0 && var1.player != null) {
         setSelectedHotbarSlot(var1.player.getInventory(), this.originalHotbarSlot);
      }

      this.originalHotbarSlot = -1;
   }

   private int findGlowstoneSlot(Minecraft var1) {
      for (int var4 = 0; var4 < 9; var4++) {
         if (var1.player.getInventory().getItem(var4).is(Items.GLOWSTONE)) {
            return var4;
         }
      }

      return -1;
   }

   private void selectHotbarSlot(Minecraft var1, int var2) {
      if (this.originalHotbarSlot == -1) {
         this.originalHotbarSlot = selectedHotbarSlot(var1.player.getInventory());
      }

      setSelectedHotbarSlot(var1.player.getInventory(), var2);
   }

   private static int selectedHotbarSlot(Inventory var0) {
      return InventoryHelper.getSelected(var0);
   }

   private static void setSelectedHotbarSlot(Inventory var0, int var1) {
      InventoryHelper.setSelected(var0, var1);
   }

   private static float wrapDegrees(float var0) {
      float var17 = var0 % 360.0F;
      if (var17 >= 180.0F) {
         var17 -= 360.0F;
      }

      if (var17 < -180.0F) {
         var17 += 360.0F;
      }

      return var17;
   }

   private static int settingAsInt(Object var0) {
      if (var0 == null) {
         return 0;
      } else if (var0 instanceof Number) {
         return ((Number)var0).intValue();
      } else {
         try {
            return Integer.parseInt(var0.toString());
         } catch (NumberFormatException var13) {
            return 0;
         }
      }
   }

   private static float settingAsFloat(Object var0) {
      if (var0 == null) {
         return 0.0F;
      } else if (var0 instanceof Number) {
         return ((Number)var0).floatValue();
      } else {
         try {
            return Float.parseFloat(var0.toString());
         } catch (NumberFormatException var12) {
            return 0.0F;
         }
      }
   }
}
