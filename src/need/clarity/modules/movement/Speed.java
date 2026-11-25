package need.clarity.modules.movement;

import need.clarity.PerMovementEvents;
import need.clarity.api.MovementEvent;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;

public class Speed extends ModuleBase {
   public Speed() {
      super("Speed", "Movement");
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         if ("Grim Collision".equals(this.getSetting("Mode", "Normal"))) {
            this.applyCollisionBoost(minecraft);
         } else {
            this.applyDirectionalSpeed(minecraft);
         }
      }
   }

   private void applyCollisionBoost(Minecraft minecraft) {
      LocalPlayer player = minecraft.player;
      MovementEvent movementEvent = PerMovementEvents.lastEvent;
      boolean hasMovementInput;
      if (movementEvent != null) {
         hasMovementInput = movementEvent.forward || movementEvent.back || movementEvent.left || movementEvent.right;
      } else {
         hasMovementInput = minecraft.options.keyUp.isDown()
            || minecraft.options.keyDown.isDown()
            || minecraft.options.keyLeft.isDown()
            || minecraft.options.keyRight.isDown();
      }

      if (hasMovementInput) {
         float collisionBoxExpansion = this.getSetting("Shrink Box", 0.5F);
         float boostSpeed = this.getSetting("Boost Speed", 0.08F);
         AABB expandedPlayerBounds = player.getBoundingBox().inflate(collisionBoxExpansion);
         long nearbyLivingEntityCount = minecraft.level.getEntities(player, expandedPlayerBounds, entity -> {
            return entity instanceof LivingEntity && !(entity instanceof ArmorStand);
         }).stream().filter(entity -> expandedPlayerBounds.intersects(entity.getBoundingBox())).count();
         if (nearbyLivingEntityCount != 0L) {
            double yawRadians = Math.toRadians(player.getYRot());
            double totalBoost = boostSpeed * (float)nearbyLivingEntityCount;
            player.push(-Math.sin(yawRadians) * totalBoost, 0.0, Math.cos(yawRadians) * totalBoost);
         }
      }
   }

   private void applyDirectionalSpeed(Minecraft minecraft) {
      LocalPlayer player = minecraft.player;
      MovementEvent movementEvent = PerMovementEvents.lastEvent;
      boolean forward = movementEvent != null ? movementEvent.forward : minecraft.options.keyUp.isDown();
      boolean backward = movementEvent != null ? movementEvent.back : minecraft.options.keyDown.isDown();
      boolean left = movementEvent != null ? movementEvent.left : minecraft.options.keyLeft.isDown();
      boolean right = movementEvent != null ? movementEvent.right : minecraft.options.keyRight.isDown();

      if (!forward && !backward && !left && !right) {
         player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
      } else {
         double speedPerTick = this.getSetting("Speed", 4.0F).floatValue() / 20.0;
         double movementDirectionRadians = calculateDirectionRadians(player, forward, backward, left, right);
         double horizontalVelocityX = Math.sin(movementDirectionRadians) * -1.0 * speedPerTick;
         double horizontalVelocityZ = Math.cos(movementDirectionRadians) * speedPerTick;
         double verticalVelocity = player.getDeltaMovement().y;
         player.setDeltaMovement(horizontalVelocityX, verticalVelocity, horizontalVelocityZ);
      }
   }

   private static double calculateDirectionRadians(LocalPlayer player, boolean forward, boolean backward, boolean left, boolean right) {
      float playerYaw = player.getYRot();
      float movementYawOffsetDegrees = 0.0F;
      if (forward) {
         if (left && !right) {
            movementYawOffsetDegrees = -45.0F;
         } else if (right && !left) {
            movementYawOffsetDegrees = 45.0F;
         }
      } else if (backward) {
         if (left && !right) {
            movementYawOffsetDegrees = -135.0F;
         } else if (right && !left) {
            movementYawOffsetDegrees = 135.0F;
         } else {
            movementYawOffsetDegrees = 180.0F;
         }
      } else if (left && !right) {
         movementYawOffsetDegrees = -90.0F;
      } else if (right && !left) {
         movementYawOffsetDegrees = 90.0F;
      }

      return Math.toRadians(playerYaw + movementYawOffsetDegrees);
   }
}
