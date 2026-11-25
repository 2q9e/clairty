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
   private int originalSelectedSlot = -1;
   private int placementDelayTicks = 0;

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
      int var8 = this.getSetting("Place Delay", 0);
      return Math.max(0, var8);
   }

   @Override
   public void onEnable() {
      Minecraft var3 = Minecraft.getInstance();
      int var11;
      if (var3.player == null) {
         var11 = -1;
      } else {
         var11 = InventoryHelper.getSelected(var3.player.getInventory());
      }

      this.originalSelectedSlot = var11;
      this.placementDelayTicks = 0;
   }

   @Override
   public void onDisable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null && this.originalSelectedSlot != -1) {
         InventoryHelper.setSelected(var3.player.getInventory(), this.originalSelectedSlot);
      }

      this.originalSelectedSlot = -1;
      if (this.isSilentAimEnabled()) {
         AimAssist.clearSilentRotation();
      }
   }

   @Override
   public void onTick() {
      Minecraft var6 = Minecraft.getInstance();
      if (var6.player != null && var6.level != null) {
         if (this.placementDelayTicks > 0) {
            int var86 = this.placementDelayTicks - 1;
            this.placementDelayTicks = var86;
         } else {
            LivingEntity var7 = null;

            try {
               var7 = AimAssist.getTarget();
            } catch (Throwable var91) {
            }

            if (var7 != null) {
               if (!this.placeOnlyWhileFalling() || !(var7.getDeltaMovement().y > -0.1)) {
                  BlockPos var90 = var7.blockPosition();
                  if (var6.level.getBlockState(var90).canBeReplaced()) {
                     int var9 = findWebSlot(var6);
                     if (var9 >= 0) {
                        if (this.shouldSwapSlot()) {
                           if (this.originalSelectedSlot == -1) {
                              this.originalSelectedSlot = InventoryHelper.getSelected(var6.player.getInventory());
                           }

                           InventoryHelper.setSelected(var6.player.getInventory(), var9);
                        }

                        BlockHitResult var10 = raycastAdjacentBlock(var6, var90);
                        if (var10 != null) {
                           if (this.isSilentAimEnabled()) {
                              float[] var11 = rotationTo(var6.player.getEyePosition(), var10.getLocation());
                              AimAssist.setSilentRotation(var11[0], var11[1]);
                           }

                           setRightClickDelay(var6, 0);
                           if (var6.gameMode.useItemOn(var6.player, InteractionHand.MAIN_HAND, var10).consumesAction()) {
                              var6.player.swing(InteractionHand.MAIN_HAND);
                           }

                           this.placementDelayTicks = this.configuredPlaceDelay();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static BlockHitResult raycastAdjacentBlock(Minecraft var0, BlockPos var1) {
      double var9 = var0.player.blockInteractionRange() * var0.player.blockInteractionRange();
      Vec3 var11 = var0.player.getEyePosition();

      for (Direction var15 : Direction.values()) {
         BlockPos var16 = var1.relative(var15);
         if (var0.level.getBlockState(var16).isSolid()) {
            Direction var17 = var15.getOpposite();
            double var64 = var17.getStepX();
            double var72 = var17.getStepY();
            double var76 = var17.getStepZ();
            Vec3 var43 = new Vec3(var64, var72, var76);
            Vec3 var45 = Vec3.atCenterOf(var16);
            Vec3 var57 = var43.scale(0.5);
            Vec3 var19 = var45.add(var57);
            if (!(var11.distanceToSqr(var19) > var9)) {
               return new BlockHitResult(var19, var17, var16, false);
            }
         }
      }

      return null;
   }

   private static int findWebSlot(Minecraft var0) {
      Inventory var3 = var0.player.getInventory();

      for (int var4 = 0; var4 < 9; var4++) {
         ItemStack var5 = var3.getItem(var4);
         if (!var5.isEmpty() && var5.is(Items.COBWEB)) {
            return var4;
         }
      }

      return -1;
   }

   private static float[] rotationTo(Vec3 var0, Vec3 var1) {
      Vec3 var9 = var1.subtract(var0);
      double var10 = Math.sqrt(var9.x * var9.x + var9.z * var9.z);
      float[] var23 = new float[2];
      float var43 = (float)(Math.atan2(var9.x * -1.0, var9.z) * 180.0 / Math.PI);
      var23[0] = var43;
      float var55 = (float)(Math.atan2(var9.y, var10) * -1.0 * 180.0 / Math.PI);
      var23[1] = var55;
      return var23;
   }

   private static void setRightClickDelay(Minecraft var0, int var1) {
      if (RIGHT_CLICK_DELAY_FIELD != null) {
         try {
            RIGHT_CLICK_DELAY_FIELD.setInt(var0, var1);
         } catch (IllegalAccessException var2) {
         }
      }
   }

   static {
      Field var2 = null;

      try {
         var2 = Minecraft.class.getDeclaredField("rightClickDelay");
         var2.setAccessible(true);
      } catch (NoSuchFieldException var3) {
      }

      RIGHT_CLICK_DELAY_FIELD = var2;
   }
}
