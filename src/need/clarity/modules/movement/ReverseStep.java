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
      return instance != null && instance.isEnabled();
   }

   public static float stepDownHeight() {
      return instance == null ? 1.0F : instance.getSetting("Step Down Height", 1.0F);
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         LocalPlayer player = minecraft.player;
         if (player.onGround()) {
            double horizontalMovementSquared = player.getDeltaMovement().x * player.getDeltaMovement().x
               + player.getDeltaMovement().z * player.getDeltaMovement().z;
            if (!(horizontalMovementSquared < 1.0E-6)) {
               float maximumStepDownHeight = Math.max(1.0F, Math.min(3.0F, stepDownHeight()));
               ClientLevel level = minecraft.level;
               AABB playerBounds = player.getBoundingBox();

               for (int stepDistance = 1; stepDistance <= (int)maximumStepDownHeight; stepDistance++) {
                  AABB loweredBounds = playerBounds.move(0.0, -stepDistance, 0.0);
                  if (!level.noBlockCollision(player, loweredBounds)) {
                     if (stepDistance == 1) {
                        return;
                     }

                     applyStepDown(player, stepDistance - 1);
                     return;
                  }

                  BlockPos blockBelow = BlockPos.containing(player.getX(), player.getY() - stepDistance - 0.1, player.getZ());
                  if (!level.getBlockState(blockBelow).isAir()) {
                     applyStepDown(player, stepDistance);
                     return;
                  }
               }
            }
         }
      }
   }

   private static void applyStepDown(LocalPlayer player, int stepHeight) {
      double targetY = Math.floor(player.getY()) - stepHeight;
      player.setPos(player.getX(), targetY, player.getZ());
      player.setDeltaMovement(player.getDeltaMovement().x, 0.0, player.getDeltaMovement().z);
      player.resetFallDistance();
   }
}
