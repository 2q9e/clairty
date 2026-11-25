package need.clarity.modules.combat;

import java.lang.reflect.Field;
import java.util.List;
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

   private void placeGlowstoneFromSafeSideSilently(Minecraft minecraft) {
      AimAssist.setSilentRotation(this.sideYaw, this.sidePitch);
      if (!minecraft.player.getMainHandItem().is(Items.GLOWSTONE)) {
         int glowstoneSlot = this.findGlowstoneSlot(minecraft);
         if (glowstoneSlot == -1) {
            this.restoreHotbarSelection(minecraft);
            this.clearSilentRotationAndSafeSide();
            this.resetSequence();
         } else {
            this.selectHotbarSlot(minecraft, glowstoneSlot);
         }
      } else {
         BlockHitResult safeSideHitResult = this.safeSideHitResult(minecraft);
         if (safeSideHitResult != null) {
            if (this.useItemOnBlock(minecraft, safeSideHitResult).consumesAction()) {
               this.phase = AutoAnchorPhase.SILENT_SAFE_ROTATE_TO_ANCHOR;
            }
         }
      }
   }

   private void rotateToAnchorSilently(Minecraft minecraft) {
      if (this.anchorPosition != null) {
         Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
         Vec3 eyePosition = minecraft.player.getEyePosition();
         Vec3 targetPoint = pointOnBlockFace(this.anchorPosition, anchorFace);
         float[] targetRotation = rotationsToward(eyePosition, targetPoint);
         this.anchorYaw = targetRotation[0];
         this.anchorPitch = targetRotation[1];
      }

      float rotationSpeed = settingAsFloat(this.getSetting("Safe Rotation Speed", 10));
      float currentServerYaw = AimAssist.getSilentServerYaw();
      float currentServerPitch = AimAssist.getSilentServerPitch();
      float nextYaw = this.stepRotation(currentServerYaw, this.anchorYaw, rotationSpeed);
      float nextPitch = this.stepRotation(currentServerPitch, this.anchorPitch, rotationSpeed);
      AimAssist.setSilentRotation(nextYaw, nextPitch);
      if (this.rotationReached(this.anchorYaw, this.anchorPitch, nextYaw, nextPitch)) {
         this.phase = AutoAnchorPhase.SILENT_SAFE_EXPLODE;
      }
   }

   private void explodeFromSafeSideSilently(Minecraft minecraft) {
      if (this.anchorPosition != null) {
         Direction anchorFace = this.bestVisibleAnchorFace(minecraft, this.anchorPosition);
         Vec3 eyePosition = minecraft.player.getEyePosition();
         Vec3 targetPoint = pointOnBlockFace(this.anchorPosition, anchorFace);
         float[] targetRotation = rotationsToward(eyePosition, targetPoint);
         this.anchorYaw = targetRotation[0];
         this.anchorPitch = targetRotation[1];
      }

      AimAssist.setSilentRotation(this.anchorYaw, this.anchorPitch);
      if (this.anchorPosition == null) {
         this.restoreHotbarSelection(minecraft);
         this.clearSilentRotationAndSafeSide();
         this.resetSequence();
      } else if (!this.isRespawnAnchorAt(minecraft, this.anchorPosition)) {
         this.restoreHotbarSelection(minecraft);
         this.clearSilentRotationAndSafeSide();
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
                  this.clearSilentRotationAndSafeSide();
                  this.phase = AutoAnchorPhase.DONE;
               }
            }
         }
      }
   }

   private Player nearestTargetPlayer(Minecraft minecraft) {
      List<? extends Player> players = minecraft.level.players();
      Player nearestPlayer = null;
      double nearestDistanceSquared = Double.MAX_VALUE;

      for (Player player : players) {
         if (player != minecraft.player) {
            double distanceSquared = minecraft.player.distanceToSqr(player);
            if (distanceSquared < nearestDistanceSquared && distanceSquared < 64.0) {
               nearestDistanceSquared = distanceSquared;
               nearestPlayer = player;
            }
         }
      }

      return nearestPlayer;
   }

   private BlockPos findAnchorPlacementPosition(Minecraft minecraft, LivingEntity target) {
      Vec3 playerEyePosition = minecraft.player.getEyePosition();
      double maximumPlayerReachSquared = 20.25;
      BlockPos playerBlockPosition = minecraft.player.blockPosition();
      BlockPos bestPlacementPosition = null;
      double bestTargetScore = -1.0;

      for (int offsetX = -5; offsetX <= 5; offsetX++) {
         for (int offsetY = -5; offsetY <= 5; offsetY++) {
            for (int offsetZ = -5; offsetZ <= 5; offsetZ++) {
               BlockPos candidatePosition = playerBlockPosition.offset(offsetX, offsetY, offsetZ);
               BlockState candidateState = minecraft.level.getBlockState(candidatePosition);
               if (!candidateState.isAir() && !candidateState.canBeReplaced()) {
                  continue;
               }

               AABB candidateBounds = new AABB(candidatePosition);
               if (!minecraft.level.getEntitiesOfClass(LivingEntity.class, candidateBounds, livingEntity -> true).isEmpty()) {
                  continue;
               }

               Vec3 candidateCenter = Vec3.atCenterOf(candidatePosition);
               if (candidateCenter.distanceToSqr(playerEyePosition) > maximumPlayerReachSquared) {
                  continue;
               }

               boolean hasSolidAnchorSupport = false;
               Direction[] supportDirections = {
                  Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP
               };
               for (Direction supportDirection : supportDirections) {
                  BlockPos supportPosition = candidatePosition.relative(supportDirection);
                  BlockState supportState = minecraft.level.getBlockState(supportPosition);
                  if (supportState.isSolid() && !supportState.is(Blocks.BEDROCK)) {
                     Direction exposedFace = supportDirection.getOpposite();
                     Vec3 supportFaceCenter = new Vec3(
                        supportPosition.getX() + 0.5 + exposedFace.getStepX() * 0.5,
                        supportPosition.getY() + 0.5 + exposedFace.getStepY() * 0.5,
                        supportPosition.getZ() + 0.5 + exposedFace.getStepZ() * 0.5
                     );
                     if (supportFaceCenter.distanceToSqr(playerEyePosition) <= maximumPlayerReachSquared) {
                        hasSolidAnchorSupport = true;
                        break;
                     }
                  }
               }

               if (!hasSolidAnchorSupport) {
                  continue;
               }

               double targetEyeDistance = candidateCenter.distanceTo(target.getEyePosition());
               if (targetEyeDistance >= 10.0) {
                  continue;
               }

               Vec3 targetCenter = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
               double targetCenterDistance = candidateCenter.distanceTo(targetCenter);
               if (targetCenterDistance > 3.0) {
                  continue;
               }

               double lineOfSightFraction = this.sampleLineOfSight(minecraft, candidateCenter, target);
               if (lineOfSightFraction <= 0.0) {
                  continue;
               }

               double targetScore = ANCHOR_TARGET_SCORE_SCALE
                  * (1.0 - targetEyeDistance / 10.0)
                  * lineOfSightFraction
                  / Math.max(0.5, targetCenterDistance);
               if (targetScore > bestTargetScore) {
                  bestTargetScore = targetScore;
                  bestPlacementPosition = candidatePosition;
               }
            }
         }
      }

      return bestPlacementPosition;
   }

   private double sampleLineOfSight(Minecraft minecraft, Vec3 sourcePosition, LivingEntity target) {
      AABB targetBounds = target.getBoundingBox();
      int visibleSampleCount = 0;
      int totalSampleCount = 0;
      double[] sampleXCoordinates = {targetBounds.minX, targetBounds.maxX};

      for (double sampleX : sampleXCoordinates) {
         double[] sampleYCoordinates = {targetBounds.minY, targetBounds.maxY};
         for (double sampleY : sampleYCoordinates) {
            double[] sampleZCoordinates = {targetBounds.minZ, targetBounds.maxZ};
            for (double sampleZ : sampleZCoordinates) {
               Vec3 samplePosition = new Vec3(sampleX, sampleY, sampleZ);
               ClipContext clipContext = new ClipContext(sourcePosition, samplePosition, Block.COLLIDER, Fluid.NONE, target);
               if (minecraft.level.clip(clipContext).getType() == Type.MISS) {
                  visibleSampleCount++;
               }

               totalSampleCount++;
            }
         }
      }

      return totalSampleCount == 0 ? 0.0 : (double)visibleSampleCount / totalSampleCount;
   }

   private BlockHitResult safeSideHitResult(Minecraft minecraft) {
      if (this.safeSidePosition == null) {
         return null;
      }

      if (minecraft.hitResult instanceof BlockHitResult currentHit
         && (currentHit.getBlockPos().relative(currentHit.getDirection()).equals(this.safeSidePosition)
            || currentHit.getBlockPos().equals(this.safeSidePosition))) {
         return currentHit;
      }

      for (Direction sideDirection : Direction.values()) {
         BlockPos adjacentPosition = this.safeSidePosition.relative(sideDirection);
         if (!adjacentPosition.equals(this.anchorPosition) && minecraft.level.getBlockState(adjacentPosition).isSolid()) {
            Direction hitFace = sideDirection.getOpposite();
            Vec3 hitLocation = Vec3.atCenterOf(adjacentPosition)
               .add(hitFace.getStepX() * 0.5, hitFace.getStepY() * 0.5, hitFace.getStepZ() * 0.5);
            return new BlockHitResult(hitLocation, hitFace, adjacentPosition, false);
         }
      }

      return null;
   }

   private static BlockHitResult hitResultOnBlockFace(BlockPos blockPosition, Direction faceDirection) {
      Vec3 hitLocation = Vec3.atCenterOf(blockPosition)
         .add(faceDirection.getStepX() * 0.5, faceDirection.getStepY() * 0.5, faceDirection.getStepZ() * 0.5);
      return new BlockHitResult(hitLocation, faceDirection, blockPosition, false);
   }

   private boolean findSafeSideBlock(Minecraft minecraft, BlockPos anchorBlock) {
      Vec3 playerEyePosition = minecraft.player.getEyePosition();
      Vec3 anchorCenter = Vec3.atCenterOf(anchorBlock);
      Direction anchorFace = this.bestVisibleAnchorFace(minecraft, anchorBlock);
      Vec3 anchorFacePoint = pointOnBlockFace(anchorBlock, anchorFace);
      float[] anchorRotation = rotationsToward(playerEyePosition, anchorFacePoint);
      this.anchorYaw = anchorRotation[0];
      this.anchorPitch = anchorRotation[1];
      float playerYaw = minecraft.player.getYRot();
      float playerPitch = minecraft.player.getXRot();
      AABB playerBounds = minecraft.player.getBoundingBox();
      BlockPos bestSafeSidePosition = null;
      float bestRotationCost = Float.MAX_VALUE;

      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               if (offsetX == 0 && offsetY == 0 && offsetZ == 0) {
                  continue;
               }

               BlockPos candidatePosition = anchorBlock.offset(offsetX, offsetY, offsetZ);
               BlockState candidateState = minecraft.level.getBlockState(candidatePosition);
               if (!candidateState.isAir() && !candidateState.canBeReplaced()) {
                  continue;
               }

               AABB candidateBounds = new AABB(candidatePosition);
               if (playerBounds.intersects(candidateBounds) || !lineIntersectsBlock(anchorCenter, playerEyePosition, candidatePosition)) {
                  continue;
               }

               Vec3 bestCandidateFacePoint = null;
               float bestCandidateRotationCost = Float.MAX_VALUE;
               for (Direction faceDirection : Direction.values()) {
                  BlockPos neighboringPosition = candidatePosition.relative(faceDirection);
                  if (!neighboringPosition.equals(anchorBlock) && minecraft.level.getBlockState(neighboringPosition).isSolid()) {
                     Vec3 facePoint = new Vec3(
                        candidatePosition.getX() + 0.5 + faceDirection.getStepX() * 0.5,
                        candidatePosition.getY() + 0.5 + faceDirection.getStepY() * 0.5,
                        candidatePosition.getZ() + 0.5 + faceDirection.getStepZ() * 0.5
                     );
                     float[] candidateRotation = rotationsToward(playerEyePosition, facePoint);
                     float rotationCost = Math.abs(wrapDegrees(candidateRotation[0] - playerYaw))
                        + Math.abs(wrapDegrees(candidateRotation[1] - playerPitch));
                     if (rotationCost < bestCandidateRotationCost) {
                        bestCandidateRotationCost = rotationCost;
                        bestCandidateFacePoint = facePoint;
                     }
                  }
               }

               if (bestCandidateFacePoint != null) {
                  float[] candidateRotation = rotationsToward(playerEyePosition, bestCandidateFacePoint);
                  float rotationCost = Math.abs(wrapDegrees(candidateRotation[0] - playerYaw))
                     + Math.abs(wrapDegrees(candidateRotation[1] - playerPitch));
                  if (rotationCost < bestRotationCost) {
                     bestRotationCost = rotationCost;
                     bestSafeSidePosition = candidatePosition;
                     this.sideYaw = candidateRotation[0];
                     this.sidePitch = candidateRotation[1];
                  }
               }
            }
         }
      }

      if (bestSafeSidePosition == null) {
         return false;
      }

      this.safeSidePosition = bestSafeSidePosition;
      return true;
   }

   private static boolean lineIntersectsBlock(Vec3 lineStart, Vec3 lineEnd, BlockPos blockPosition) {
      double epsilon = 1.0E-4;
      double minimumX = blockPosition.getX();
      double maximumX = minimumX + 1.0;
      double minimumY = blockPosition.getY();
      double maximumY = minimumY + 1.0;
      double minimumZ = blockPosition.getZ();
      double maximumZ = minimumZ + 1.0;
      double deltaX = lineEnd.x - lineStart.x;
      double deltaY = lineEnd.y - lineStart.y;
      double deltaZ = lineEnd.z - lineStart.z;
      double minimumIntersectionFraction = 0.0;
      double maximumIntersectionFraction = 1.0;
      if (Math.abs(deltaX) < 1.0E-10) {
         if (lineStart.x <= minimumX + epsilon || lineStart.x >= maximumX - epsilon) {
            return false;
         }
      } else {
         double firstIntersection = (minimumX - lineStart.x) / deltaX;
         double secondIntersection = (maximumX - lineStart.x) / deltaX;
         if (firstIntersection > secondIntersection) {
            double temporaryIntersection = firstIntersection;
            firstIntersection = secondIntersection;
            secondIntersection = temporaryIntersection;
         }

         minimumIntersectionFraction = Math.max(minimumIntersectionFraction, firstIntersection + epsilon);
         maximumIntersectionFraction = Math.min(maximumIntersectionFraction, secondIntersection - epsilon);
         if (minimumIntersectionFraction > maximumIntersectionFraction) {
            return false;
         }
      }

      if (Math.abs(deltaY) < 1.0E-10) {
         if (lineStart.y <= minimumY + epsilon || lineStart.y >= maximumY - epsilon) {
            return false;
         }
      } else {
         double firstIntersection = (minimumY - lineStart.y) / deltaY;
         double secondIntersection = (maximumY - lineStart.y) / deltaY;
         if (firstIntersection > secondIntersection) {
            double temporaryIntersection = firstIntersection;
            firstIntersection = secondIntersection;
            secondIntersection = temporaryIntersection;
         }

         minimumIntersectionFraction = Math.max(minimumIntersectionFraction, firstIntersection + epsilon);
         maximumIntersectionFraction = Math.min(maximumIntersectionFraction, secondIntersection - epsilon);
         if (minimumIntersectionFraction > maximumIntersectionFraction) {
            return false;
         }
      }

      if (Math.abs(deltaZ) < 1.0E-10) {
         if (lineStart.z <= minimumZ + epsilon || lineStart.z >= maximumZ - epsilon) {
            return false;
         }
      } else {
         double firstIntersection = (minimumZ - lineStart.z) / deltaZ;
         double secondIntersection = (maximumZ - lineStart.z) / deltaZ;
         if (firstIntersection > secondIntersection) {
            double temporaryIntersection = firstIntersection;
            firstIntersection = secondIntersection;
            secondIntersection = temporaryIntersection;
         }

         if (Math.max(minimumIntersectionFraction, firstIntersection + epsilon)
            > Math.min(maximumIntersectionFraction, secondIntersection - epsilon)) {
            return false;
         }
      }

      return true;
   }

   private Direction bestVisibleAnchorFace(Minecraft minecraft, BlockPos anchorBlock) {
      float playerYaw = minecraft.player.getYRot();
      float playerPitch = minecraft.player.getXRot();
      Vec3 playerEyePosition = minecraft.player.getEyePosition();
      Direction bestVisibleFace = null;
      float bestRotationCost = Float.MAX_VALUE;

      for (Direction faceDirection : Direction.values()) {
         if (!minecraft.level.getBlockState(anchorBlock.relative(faceDirection)).isSolid()) {
            Vec3 facePoint = pointOnBlockFace(anchorBlock, faceDirection);
            ClipContext clipContext = new ClipContext(playerEyePosition, facePoint, Block.COLLIDER, Fluid.NONE, minecraft.player);
            BlockHitResult rayTrace = minecraft.level.clip(clipContext);
            boolean faceIsVisible = rayTrace.getType() == Type.MISS || rayTrace.getBlockPos().equals(anchorBlock);
            if (faceIsVisible) {
               float[] rotation = rotationsToward(playerEyePosition, facePoint);
               float rotationCost = Math.abs(wrapDegrees(rotation[0] - playerYaw))
                  + Math.abs(wrapDegrees(rotation[1] - playerPitch));
               if (rotationCost < bestRotationCost) {
                  bestRotationCost = rotationCost;
                  bestVisibleFace = faceDirection;
               }
            }
         }
      }

      return bestVisibleFace != null ? bestVisibleFace : Direction.UP;
   }

   private static Vec3 pointOnBlockFace(BlockPos blockPosition, Direction faceDirection) {
      return Vec3.atCenterOf(blockPosition)
         .add(faceDirection.getStepX() * 0.5, faceDirection.getStepY() * 0.5, faceDirection.getStepZ() * 0.5);
   }

   private boolean isAnchorFullyOccluded(Minecraft minecraft, BlockPos anchorBlock) {
      if (minecraft.level == null || minecraft.player == null) {
         return false;
      }

      Vec3 playerEyePosition = minecraft.player.getEyePosition();
      Vec3 playerPosition = minecraft.player.position().add(0.0, 0.1, 0.0);
      Vec3 playerMidpoint = playerEyePosition.add(playerPosition).scale(0.5);
      Vec3[] rayStartPositions = {playerEyePosition, playerMidpoint, playerPosition};
      Direction[] anchorFaces = Direction.values();
      Vec3[] anchorFacePoints = new Vec3[anchorFaces.length];
      for (int faceIndex = 0; faceIndex < anchorFaces.length; faceIndex++) {
         anchorFacePoints[faceIndex] = pointOnBlockFace(anchorBlock, anchorFaces[faceIndex]);
      }

      for (Vec3 rayStart : rayStartPositions) {
         for (Vec3 anchorFacePoint : anchorFacePoints) {
            ClipContext clipContext = new ClipContext(rayStart, anchorFacePoint, Block.COLLIDER, Fluid.NONE, minecraft.player);
            BlockHitResult rayTrace = minecraft.level.clip(clipContext);
            boolean rayReachesAnchor = rayTrace.getType() == Type.MISS || rayTrace.getBlockPos().equals(anchorBlock);
            if (rayReachesAnchor) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean isBindDown(Minecraft minecraft, String bindName) {
      if (bindName != null && !bindName.isEmpty() && !"None".equalsIgnoreCase(bindName)) {
         long windowHandle = minecraft.getWindow().handle();
         return switch (bindName) {
            case "Mouse 1" -> GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
            case "Mouse 2" -> GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
            case "Mouse 3" -> GLFW.glfwGetMouseButton(windowHandle, 2) == 1;
            case "Mouse 4" -> GLFW.glfwGetMouseButton(windowHandle, 3) == 1;
            case "Mouse 5" -> GLFW.glfwGetMouseButton(windowHandle, 4) == 1;
            default -> {
               int keyCode = keyCodeForName(bindName);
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

   private boolean rotationReached(float targetYaw, float targetPitch, float currentYaw, float currentPitch) {
      return Math.abs(wrapDegrees(targetYaw - currentYaw)) < ROTATION_ALIGNMENT_TOLERANCE_DEGREES
         && Math.abs(wrapDegrees(targetPitch - currentPitch)) < ROTATION_ALIGNMENT_TOLERANCE_DEGREES;
   }

   private float stepRotation(float currentRotation, float targetRotation, float maximumStep) {
      float remainingRotation = wrapDegrees(targetRotation - currentRotation);
      float rotationStep = Math.min(Math.abs(remainingRotation), maximumStep) * Math.signum(remainingRotation);
      return currentRotation + rotationStep;
   }

   private void applyRotation(Minecraft minecraft, float yaw, float pitch, boolean useSilentAim) {
      float clampedPitch = Math.max(-90.0F, Math.min(90.0F, pitch));
      if (useSilentAim) {
         AimAssist.setSilentRotation(yaw, clampedPitch);
      } else {
         minecraft.player.setYRot(yaw);
         minecraft.player.setXRot(clampedPitch);
      }
   }

   private void clearSilentRotationAndSafeSide() {
      AimAssist.clearSilentRotation();
      this.safeSidePosition = null;
   }

   private static float[] rotationsToward(Vec3 sourcePosition, Vec3 targetPosition) {
      Vec3 direction = targetPosition.subtract(sourcePosition);
      double horizontalDistance = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
      float yaw = (float)(Math.atan2(direction.x * -1.0, direction.z) * 180.0 / Math.PI);
      float pitch = (float)(Math.atan2(direction.y, horizontalDistance) * -1.0 * 180.0 / Math.PI);
      return new float[]{yaw, pitch};
   }

   private InteractionResult useItemOnBlock(Minecraft minecraft, BlockHitResult blockHitResult) {
      InteractionResult result = minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND, blockHitResult);
      if (result.consumesAction()) {
         minecraft.player.swing(InteractionHand.MAIN_HAND);
         this.setRightClickDelay(minecraft, USE_CLICK_DELAY_TICKS);
      }

      return result;
   }

   private void clearUseInputAndDelay(Minecraft minecraft) {
      ((KeyMappingAccessor)minecraft.options.keyUse).setClickCount(0);
      this.setRightClickDelay(minecraft, USE_CLICK_DELAY_TICKS);
   }

   private void setRightClickDelay(Minecraft minecraft, int delayTicks) {
      if (RIGHT_CLICK_DELAY_FIELD != null) {
         try {
            RIGHT_CLICK_DELAY_FIELD.setInt(minecraft, delayTicks);
         } catch (IllegalAccessException ignored) {
         }
      }
   }

   private BlockHitResult currentBlockHitResult(Minecraft minecraft) {
      HitResult hitResult = minecraft.hitResult;
      return hitResult instanceof BlockHitResult blockHitResult ? blockHitResult : null;
   }

   private boolean isRespawnAnchorAt(Minecraft minecraft, BlockPos blockPosition) {
      return blockPosition != null && minecraft.level != null
         && minecraft.level.getBlockState(blockPosition).is(Blocks.RESPAWN_ANCHOR);
   }

   private int anchorCharge(Minecraft minecraft, BlockPos anchorBlock) {
      return !this.isRespawnAnchorAt(minecraft, anchorBlock)
         ? 0
         : (Integer)minecraft.level.getBlockState(anchorBlock).getValue(RespawnAnchorBlock.CHARGE);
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

   private void restoreHotbarSelection(Minecraft minecraft) {
      if (this.originalHotbarSlot >= 0 && minecraft.player != null) {
         setSelectedHotbarSlot(minecraft.player.getInventory(), this.originalHotbarSlot);
      }

      this.originalHotbarSlot = -1;
   }

   private int findGlowstoneSlot(Minecraft minecraft) {
      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (minecraft.player.getInventory().getItem(hotbarSlot).is(Items.GLOWSTONE)) {
            return hotbarSlot;
         }
      }

      return -1;
   }

   private void selectHotbarSlot(Minecraft minecraft, int hotbarSlot) {
      if (this.originalHotbarSlot == -1) {
         this.originalHotbarSlot = selectedHotbarSlot(minecraft.player.getInventory());
      }

      setSelectedHotbarSlot(minecraft.player.getInventory(), hotbarSlot);
   }

   private static int selectedHotbarSlot(Inventory inventory) {
      return InventoryHelper.getSelected(inventory);
   }

   private static void setSelectedHotbarSlot(Inventory inventory, int hotbarSlot) {
      InventoryHelper.setSelected(inventory, hotbarSlot);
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

   private static int settingAsInt(Object settingValue) {
      if (settingValue == null) {
         return 0;
      }

      if (settingValue instanceof Number number) {
         return number.intValue();
      }

      try {
         return Integer.parseInt(settingValue.toString());
      } catch (NumberFormatException ignored) {
         return 0;
      }
   }

   private static float settingAsFloat(Object settingValue) {
      if (settingValue == null) {
         return 0.0F;
      }

      if (settingValue instanceof Number number) {
         return number.floatValue();
      }

      try {
         return Float.parseFloat(settingValue.toString());
      } catch (NumberFormatException ignored) {
         return 0.0F;
      }
   }
}
