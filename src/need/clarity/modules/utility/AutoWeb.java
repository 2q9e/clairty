package need.clarity.modules.utility;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AutoWeb extends ModuleBase {
   public static AutoWeb instance;
   private static final Field RIGHT_CLICK_DELAY_FIELD;
   private int originalHotbarSlot = -1;
   private int ticksUntilNextPlacement = 0;

   public AutoWeb() {
      super("Auto Web", "Utility");
      instance = this;
   }

   private boolean isSilentAimEnabled() {
      return this.getSetting("Silent Aim", true);
   }

   private boolean placeOnlyWhileFalling() {
      return this.getSetting("Only Falling", false);
   }

   private boolean shouldSwapSlot() {
      return this.getSetting("Swap", true);
   }

   private int configuredPlaceDelay() {
      int configuredDelay = this.getSetting("Place Delay", 0);
      return Math.max(0, configuredDelay);
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      this.originalHotbarSlot = minecraft.player == null ? -1 : InventoryHelper.getSelected(minecraft.player.getInventory());
      this.ticksUntilNextPlacement = 0;
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && this.originalHotbarSlot != -1) {
         InventoryHelper.setSelected(minecraft.player.getInventory(), this.originalHotbarSlot);
      }

      this.originalHotbarSlot = -1;
      if (this.isSilentAimEnabled()) {
         AimAssist.clearSilentRotation();
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         return;
      }

      if (this.ticksUntilNextPlacement > 0) {
         this.ticksUntilNextPlacement--;
         return;
      }

      LivingEntity target = null;
      try {
         target = AimAssist.getTarget();
      } catch (Throwable ignored) {
      }

      if (target == null || (this.placeOnlyWhileFalling() && target.getDeltaMovement().y > -0.1)) {
         return;
      }

      BlockPos targetPosition = target.blockPosition();
      if (!minecraft.level.getBlockState(targetPosition).canBeReplaced()) {
         return;
      }

      int webHotbarSlot = findWebSlot(minecraft);
      if (webHotbarSlot < 0) {
         return;
      }

      if (this.shouldSwapSlot()) {
         if (this.originalHotbarSlot == -1) {
            this.originalHotbarSlot = InventoryHelper.getSelected(minecraft.player.getInventory());
         }

         InventoryHelper.setSelected(minecraft.player.getInventory(), webHotbarSlot);
      }

      BlockHitResult placementHit = raycastAdjacentBlock(minecraft, targetPosition);
      if (placementHit == null) {
         return;
      }

      if (this.isSilentAimEnabled()) {
         float[] placementRotation = rotationTo(minecraft.player.getEyePosition(), placementHit.getLocation());
         AimAssist.setSilentRotation(placementRotation[0], placementRotation[1]);
      }

      setRightClickDelay(minecraft, 0);
      if (minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND, placementHit).consumesAction()) {
         minecraft.player.swing(InteractionHand.MAIN_HAND);
      }

      this.ticksUntilNextPlacement = this.configuredPlaceDelay();
   }

   private static BlockHitResult raycastAdjacentBlock(Minecraft minecraft, BlockPos targetPosition) {
      double interactionRange = minecraft.player.blockInteractionRange();
      double interactionRangeSquared = interactionRange * interactionRange;
      Vec3 eyePosition = minecraft.player.getEyePosition();

      for (Direction targetFace : Direction.values()) {
         BlockPos adjacentPosition = targetPosition.relative(targetFace);
         if (minecraft.level.getBlockState(adjacentPosition).isSolid()) {
            Direction placementFace = targetFace.getOpposite();
            Vec3 faceNormal = new Vec3(placementFace.getStepX(), placementFace.getStepY(), placementFace.getStepZ());
            Vec3 adjacentBlockCenter = Vec3.atCenterOf(adjacentPosition);
            Vec3 hitLocation = adjacentBlockCenter.add(faceNormal.scale(0.5));
            if (!(eyePosition.distanceToSqr(hitLocation) > interactionRangeSquared)) {
               return new BlockHitResult(hitLocation, placementFace, adjacentPosition, false);
            }
         }
      }

      return null;
   }

   private static int findWebSlot(Minecraft minecraft) {
      Inventory inventory = minecraft.player.getInventory();

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         ItemStack stack = inventory.getItem(hotbarSlot);
         if (!stack.isEmpty() && stack.is(Items.COBWEB)) {
            return hotbarSlot;
         }
      }

      return -1;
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
