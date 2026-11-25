package need.clarity.modules.utility;

import java.util.Optional;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GhostHand extends ModuleBase {
   private static GhostHand instance;
   private static final double RAY_STEP = 0.1;

   public GhostHand() {
      super("Ghost Hand", "Utility");
      instance = this;
      Hooks.bool0("GhostHand.enabled", () -> instance != null && instance.isEnabled());
      Hooks.act1("GhostHand.pick", value -> {
         if (instance != null) {
            instance.handlePick((Minecraft)value);
         }
      });
   }

   public static GhostHand getInstance() {
      return instance;
   }

   public void handlePick(Minecraft minecraft) {
      if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) {
         return;
      }
      if (this.isLookingAtMenuBlock(minecraft)) {
         return;
      }

      Vec3 eyePosition = minecraft.player.getEyePosition();
      Vec3 rayEnd = eyePosition.add(minecraft.player.getLookAngle().scale(minecraft.player.blockInteractionRange()));
      BlockHitResult menuBlockHit = this.findMenuBlockHit(minecraft, eyePosition, rayEnd);
      if (menuBlockHit != null) {
         minecraft.hitResult = menuBlockHit;
      }
   }

   private BlockHitResult findMenuBlockHit(Minecraft minecraft, Vec3 rayStart, Vec3 rayEnd) {
      Vec3 rayDelta = rayEnd.subtract(rayStart);
      double rayLength = Math.sqrt(rayDelta.x * rayDelta.x + rayDelta.y * rayDelta.y + rayDelta.z * rayDelta.z);
      if (rayLength < 0.001) {
         return null;
      }

      int stepCount = (int)Math.ceil(rayLength / RAY_STEP);
      BlockPos previousBlockPos = null;
      for (int step = 1; step <= stepCount; step++) {
         double fraction = (double)step / stepCount;
         BlockPos blockPos = BlockPos.containing(
            rayStart.x + rayDelta.x * fraction,
            rayStart.y + rayDelta.y * fraction,
            rayStart.z + rayDelta.z * fraction
         );
         if (blockPos.equals(previousBlockPos)) {
            continue;
         }

         previousBlockPos = blockPos;
         BlockState blockState = minecraft.level.getBlockState(blockPos);
         if (!blockState.isAir() && minecraft.level.getBlockEntity(blockPos) instanceof MenuProvider) {
            Vec3 hitPosition = this.findBlockShapeIntersection(minecraft, blockPos, blockState, rayStart, rayEnd);
            Direction hitDirection = this.getDirectionFromHitPosition(hitPosition, blockPos);
            return new BlockHitResult(hitPosition, hitDirection, blockPos, false);
         }
      }

      return null;
   }

   private boolean isLookingAtMenuBlock(Minecraft minecraft) {
      if (minecraft.hitResult instanceof BlockHitResult blockHit) {
         return blockHit.getType() != Type.MISS
            && minecraft.level.getBlockEntity(blockHit.getBlockPos()) instanceof MenuProvider;
      }
      return false;
   }

   private Vec3 findBlockShapeIntersection(Minecraft minecraft, BlockPos blockPos, BlockState blockState, Vec3 rayStart, Vec3 rayEnd) {
      VoxelShape shape = blockState.getShape(minecraft.level, blockPos);
      if (!shape.isEmpty()) {
         Optional<Vec3> hitPosition = shape.bounds().move(blockPos).clip(rayStart, rayEnd);
         if (hitPosition.isPresent()) {
            return hitPosition.get();
         }
      }

      return new Vec3(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
   }

   private Direction getDirectionFromHitPosition(Vec3 hitPosition, BlockPos blockPos) {
      double offsetX = hitPosition.x - (blockPos.getX() + 0.5);
      double offsetY = hitPosition.y - (blockPos.getY() + 0.5);
      double offsetZ = hitPosition.z - (blockPos.getZ() + 0.5);
      double absX = Math.abs(offsetX);
      double absY = Math.abs(offsetY);
      double absZ = Math.abs(offsetZ);

      if (absX >= absY && absX >= absZ) {
         return offsetX > 0.0 ? Direction.EAST : Direction.WEST;
      }
      if (absY >= absX && absY >= absZ) {
         return offsetY > 0.0 ? Direction.UP : Direction.DOWN;
      }
      return offsetZ > 0.0 ? Direction.SOUTH : Direction.NORTH;
   }
}
