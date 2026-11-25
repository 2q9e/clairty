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
      int var8 = this.getSetting("Pick Up Delay", 10);
      return Math.max(1, var8);
   }

   @Override
   public void onEnable() {
      Minecraft var3 = Minecraft.getInstance();
      int var12;
      if (var3.player == null) {
         var12 = -1;
      } else {
         var12 = InventoryHelper.getSelected(var3.player.getInventory());
      }

      this.originalSelectedSlot = var12;
      this.waterPlaced = false;
      this.pickupDelayTicks = 0;
      this.webBlock = null;
   }

   @Override
   public void onDisable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null && this.originalSelectedSlot != -1) {
         InventoryHelper.setSelected(var3.player.getInventory(), this.originalSelectedSlot);
      }

      this.originalSelectedSlot = -1;
      if (this.isSilentRotationsEnabled()) {
         AimAssist.clearSilentRotation();
      }
   }

   @Override
   public void onTick() {
      Minecraft var7 = Minecraft.getInstance();
      if (var7.player != null && var7.level != null) {
         BlockPos var8 = var7.player.blockPosition();
         boolean var94;
         if (!var7.level.getBlockState(var8).is(Blocks.COBWEB) && !var7.level.getBlockState(var8.above()).is(Blocks.COBWEB)) {
            var94 = false;
         } else {
            var94 = true;
         }

         if (!var94) {
            this.waterPlaced = false;
            this.pickupDelayTicks = 0;
         } else if ("Teleport".equalsIgnoreCase(this.configuredMode())) {
            try {
               var7.player.setPos(var7.player.getX(), var7.player.getY() + 1.2, var7.player.getZ());
            } catch (Throwable var159) {
            }
         } else {
            if (!this.waterPlaced) {
               int var156 = findItemSlot(var7, Items.WATER_BUCKET);
               if (var156 < 0) {
                  return;
               }

               if (this.originalSelectedSlot == -1) {
                  this.originalSelectedSlot = InventoryHelper.getSelected(var7.player.getInventory());
               }

               InventoryHelper.setSelected(var7.player.getInventory(), var156);
               BlockHitResult var11 = raycastAdjacentBlock(var7, var8);
               if (var11 == null) {
                  return;
               }

               if (this.isSilentRotationsEnabled()) {
                  float[] var12 = rotationTo(var7.player.getEyePosition(), var11.getLocation());
                  AimAssist.setSilentRotation(var12[0], var12[1]);
               }

               setRightClickDelay(var7, 0);
               if (var7.gameMode.useItemOn(var7.player, InteractionHand.MAIN_HAND, var11).consumesAction()) {
                  var7.player.swing(InteractionHand.MAIN_HAND);
                  this.waterPlaced = true;
                  this.pickupDelayTicks = 0;
                  this.webBlock = var8;
               }
            } else {
               int var126 = this.pickupDelayTicks + 1;
               this.pickupDelayTicks = var126;
               if (this.pickupDelayTicks >= this.configuredPickupDelay()) {
                  int var157 = findItemSlot(var7, Items.BUCKET);
                  if (var157 >= 0 && this.webBlock != null) {
                     InventoryHelper.setSelected(var7.player.getInventory(), var157);
                     BlockHitResult var158 = raycastAdjacentBlock(var7, this.webBlock);
                     if (var158 != null) {
                        setRightClickDelay(var7, 0);
                        if (var7.gameMode.useItemOn(var7.player, InteractionHand.MAIN_HAND, var158).consumesAction()) {
                           var7.player.swing(InteractionHand.MAIN_HAND);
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

   private static int findItemSlot(Minecraft var0, Item var1) {
      Inventory var4 = var0.player.getInventory();

      for (int var5 = 0; var5 < 9; var5++) {
         ItemStack var6 = var4.getItem(var5);
         if (!var6.isEmpty() && var6.is(var1)) {
            return var5;
         }
      }

      return -1;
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
            Vec3 var44 = new Vec3(var64, var72, var76);
            Vec3 var46 = Vec3.atCenterOf(var16);
            Vec3 var57 = var44.scale(0.5);
            Vec3 var19 = var46.add(var57);
            if (!(var11.distanceToSqr(var19) > var9)) {
               return new BlockHitResult(var19, var17, var16, false);
            }
         }
      }

      return null;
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
