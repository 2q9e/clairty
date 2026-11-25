package need.clarity.modules.movement;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public class ReverseStep extends ModuleBase {
   public static ReverseStep instance;

   public ReverseStep() {
      super("Reverse Step", "Movement");
      instance = this;
   }

   public static boolean isReverseStepEnabled() {
      boolean var3;
      if (instance != null && instance.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }

   public static float stepDownHeight() {
      float var6;
      if (instance == null) {
         var6 = 1.0F;
      } else {
         var6 = instance.getSetting("Step Down Height", 1.0F);
      }

      return var6;
   }

   @Override
   public void onTick() {
      Minecraft var8 = Minecraft.getInstance();
      if (var8.player != null && var8.level != null) {
         LocalPlayer var9 = var8.player;
         if (var9.onGround()) {
            if (!(var9.getDeltaMovement().x * var9.getDeltaMovement().x + var9.getDeltaMovement().z * var9.getDeltaMovement().z < 1.0E-6)) {
               float var12 = Math.max(1.0F, Math.min(3.0F, stepDownHeight()));
               ClientLevel var13 = var8.level;
               AABB var14 = var9.getBoundingBox();

               for (int var15 = 1; var15 <= (int)var12; var15++) {
                  AABB var84 = var14.move(0.0, -var15, 0.0);
                  if (!var13.noBlockCollision(var9, var84)) {
                     if (var15 == 1) {
                        return;
                     }

                     applyStepDown(var9, var15 - 1);
                     return;
                  }

                  BlockPos var67 = BlockPos.containing(var9.getX(), var9.getY() - var15 - 0.1, var9.getZ());
                  if (!var13.getBlockState(var67).isAir()) {
                     applyStepDown(var9, var15);
                     return;
                  }
               }
            }
         }
      }
   }

   private static void applyStepDown(LocalPlayer var0, int var1) {
      double var8 = Math.floor(var0.getY()) - var1;
      var0.setPos(var0.getX(), var8, var0.getZ());
      var0.setDeltaMovement(var0.getDeltaMovement().x, 0.0, var0.getDeltaMovement().z);
      var0.resetFallDistance();
   }
}
