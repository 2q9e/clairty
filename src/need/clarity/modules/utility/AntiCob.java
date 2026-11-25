package need.clarity.modules.utility;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AntiCob extends ModuleBase {
   public static AntiCob instance;
   private static final Field RIGHT_CLICK_DELAY_FIELD;
   private int originalSelectedSlot = -1;
   private boolean waterPlaced = false;
   private int pickupDelayTicks = 0;
   private BlockPos webBlock = null;

   public AntiCob() {
      super("Anti Cob", "Utility");
      instance = this;
   }

   private String configuredMode() {
      return this.getSetting("Mode", "Water");
   }

   private boolean isSilentRotationsEnabled() {
      return this.getSetting("Silent Rotations", true);
   }

   private int configuredPickupDelay() {
      int configuredDelayTicks = this.getSetting("Pick Up Delay", 10);
      return Math.max(1, configuredDelayTicks);
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      int selectedHotbarSlot;
      if (minecraft.player == null) {
         selectedHotbarSlot = -1;
      } else {
         selectedHotbarSlot = InventoryHelper.getSelected(minecraft.player.getInventory());
      }

      this.originalSelectedSlot = selectedHotbarSlot;
      this.waterPlaced = false;
      this.pickupDelayTicks = 0;
      this.webBlock = null;
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && this.originalSelectedSlot != -1) {
         InventoryHelper.setSelected(minecraft.player.getInventory(), this.originalSelectedSlot);
      }

      this.originalSelectedSlot = -1;
      if (this.isSilentRotationsEnabled()) {
         AimAssist.clearSilentRotation();
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         BlockPos playerBlockPosition = minecraft.player.blockPosition();
         boolean playerIsInCobweb;
         if (!minecraft.level.getBlockState(playerBlockPosition).is(Blocks.COBWEB)
            && !minecraft.level.getBlockState(playerBlockPosition.above()).is(Blocks.COBWEB)) {
            playerIsInCobweb = false;
         } else {
            playerIsInCobweb = true;
         }

         if (!playerIsInCobweb) {
            this.waterPlaced = false;
            this.pickupDelayTicks = 0;
         } else if ("Teleport".equalsIgnoreCase(this.configuredMode())) {
            try {
               minecraft.player.setPos(minecraft.player.getX(), minecraft.player.getY() + 1.2, minecraft.player.getZ());
            } catch (Throwable ignored) {
            }
         } else {
            if (!this.waterPlaced) {
               int waterBucketSlot = findItemSlot(minecraft, Items.WATER_BUCKET);
               if (waterBucketSlot < 0) {
                  return;
               }

               if (this.originalSelectedSlot == -1) {
                  this.originalSelectedSlot = InventoryHelper.getSelected(minecraft.player.getInventory());
               }

               InventoryHelper.setSelected(minecraft.player.getInventory(), waterBucketSlot);
               BlockHitResult waterPlacementHit = raycastAdjacentBlock(minecraft, playerBlockPosition);
               if (waterPlacementHit == null) {
                  return;
               }

               if (this.isSilentRotationsEnabled()) {
                  float[] placementRotation = rotationTo(minecraft.player.getEyePosition(), waterPlacementHit.getLocation());
                  AimAssist.setSilentRotation(placementRotation[0], placementRotation[1]);
               }

               setRightClickDelay(minecraft, 0);
               if (minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND, waterPlacementHit).consumesAction()) {
                  minecraft.player.swing(InteractionHand.MAIN_HAND);
                  this.waterPlaced = true;
                  this.pickupDelayTicks = 0;
                  this.webBlock = playerBlockPosition;
               }
            } else {
               this.pickupDelayTicks = this.pickupDelayTicks + 1;
               if (this.pickupDelayTicks >= this.configuredPickupDelay()) {
                  int emptyBucketSlot = findItemSlot(minecraft, Items.BUCKET);
                  if (emptyBucketSlot >= 0 && this.webBlock != null) {
                     InventoryHelper.setSelected(minecraft.player.getInventory(), emptyBucketSlot);
                     BlockHitResult waterPickupHit = raycastAdjacentBlock(minecraft, this.webBlock);
                     if (waterPickupHit != null) {
                        setRightClickDelay(minecraft, 0);
                        if (minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND, waterPickupHit).consumesAction()) {
                           minecraft.player.swing(InteractionHand.MAIN_HAND);
                        }
                     }
                  }

                  this.waterPlaced = false;
                  this.pickupDelayTicks = 0;
                  this.webBlock = null;
               }
            }
         }
      }
   }

   private static int findItemSlot(Minecraft minecraft, Item item) {
      Inventory inventory = minecraft.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         ItemStack itemStack = inventory.getItem(hotbarSlot);
         if (!itemStack.isEmpty() && itemStack.is(item)) {
            return hotbarSlot;
         }
      }

      return -1;
   }

   private static BlockHitResult raycastAdjacentBlock(Minecraft minecraft, BlockPos cobwebPosition) {
      double reachSquared = minecraft.player.blockInteractionRange() * minecraft.player.blockInteractionRange();
      Vec3 eyePosition = minecraft.player.getEyePosition();

      for (Direction adjacentDirection : Direction.values()) {
         BlockPos adjacentBlockPosition = cobwebPosition.relative(adjacentDirection);
         if (minecraft.level.getBlockState(adjacentBlockPosition).isSolid()) {
            Direction hitFace = adjacentDirection.getOpposite();
            Vec3 faceNormal = new Vec3(hitFace.getStepX(), hitFace.getStepY(), hitFace.getStepZ());
            Vec3 faceCenter = Vec3.atCenterOf(adjacentBlockPosition);
            Vec3 hitLocation = faceCenter.add(faceNormal.scale(0.5));
            if (!(eyePosition.distanceToSqr(hitLocation) > reachSquared)) {
               return new BlockHitResult(hitLocation, hitFace, adjacentBlockPosition, false);
            }
         }
      }

      return null;
   }

   private static float[] rotationTo(Vec3 eyePosition, Vec3 targetPosition) {
      Vec3 direction = targetPosition.subtract(eyePosition);
      double horizontalDistance = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
      float yaw = (float)(Math.atan2(-direction.x, direction.z) * 180.0 / Math.PI);
      float pitch = (float)(Math.atan2(direction.y, horizontalDistance) * -180.0 / Math.PI);
      return new float[]{yaw, pitch};
   }

   private static void setRightClickDelay(Minecraft minecraft, int delayTicks) {
      if (RIGHT_CLICK_DELAY_FIELD != null) {
         try {
            RIGHT_CLICK_DELAY_FIELD.setInt(minecraft, delayTicks);
         } catch (IllegalAccessException ignored) {
         }
      }
   }

   static {
      Field rightClickDelayField = null;

      try {
         rightClickDelayField = Minecraft.class.getDeclaredField("rightClickDelay");
         rightClickDelayField.setAccessible(true);
      } catch (NoSuchFieldException ignored) {
      }

      RIGHT_CLICK_DELAY_FIELD = rightClickDelayField;
   }
}
