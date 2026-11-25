package need.clarity.modules.visual;

import need.clarity.PerFrameEvents;
import need.clarity.api.Bus;
import need.clarity.api.IFreecam;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class Freecam extends ModuleBase {
   private static Freecam instance;

   public static volatile Vec3 cameraPosition = Vec3.ZERO;
   public static volatile float cameraYaw = 0.0F;
   public static volatile float cameraPitch = 0.0F;
   private static volatile Vec3 playerStartPosition = Vec3.ZERO;
   private static volatile float playerStartYaw = 0.0F;
   private static volatile float playerStartPitch = 0.0F;
   static volatile boolean active = false;

   private long lastInputUpdateNanos = -1L;
   private ClientLevel activeLevel;
   private LocalPlayer frozenPlayer;
   private final Runnable cameraUpdateTask = this::updateCameraPosition;

   public Freecam() {
      super("Freecam", "Visual");
      instance = this;
      Bus.register(IFreecam.class, new FreecamApiAdapter());
   }

   public static boolean isActive() {
      return active;
   }

   public static Vec3 getCameraPosition() {
      return cameraPosition;
   }

   public static Vec3 getPlayerStartPosition() {
      return playerStartPosition;
   }

   public static float getPlayerStartYaw() {
      return playerStartYaw;
   }

   public static float getPlayerStartPitch() {
      return playerStartPitch;
   }

   private static Freecam instance() {
      return instance;
   }

   public static boolean shouldFreezePlayer() {
      Freecam freecam = instance();
      return freecam == null || freecam.getSetting("Freeze Player", true);
   }

   public static boolean isNoClipEnabled() {
      Freecam freecam = instance();
      return freecam == null || freecam.getSetting("No Clip", true);
   }

   public static float horizontalSpeed() {
      Freecam freecam = instance();
      return freecam == null ? 5.0F : freecam.getSetting("Speed", 5.0F);
   }

   public static float verticalSpeed() {
      Freecam freecam = instance();
      return freecam == null ? 5.0F : freecam.getSetting("Vertical Speed", 5.0F);
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         this.startFreecam(minecraft);
      }
   }

   @Override
   public void onDisable() {
      active = false;
      this.lastInputUpdateNanos = -1L;
      this.activeLevel = null;
      this.frozenPlayer = null;
      PerFrameEvents.unregister(this.cameraUpdateTask);

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         minecraft.player.setDeltaMovement(Vec3.ZERO);
         minecraft.player.resetFallDistance();
         minecraft.player.setYRot(playerStartYaw);
         minecraft.player.setXRot(playerStartPitch);
         minecraft.player.yRotO = playerStartYaw;
         minecraft.player.xRotO = playerStartPitch;
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         if (active) {
            this.setEnabled(false);
         }
         return;
      }

      if (!active) {
         this.startFreecam(minecraft);
      } else if (minecraft.player == this.frozenPlayer && minecraft.level == this.activeLevel) {
         if (minecraft.player.isRemoved() || minecraft.player.isDeadOrDying()) {
            this.setEnabled(false);
         } else if (shouldFreezePlayer()) {
            minecraft.player.setDeltaMovement(Vec3.ZERO);
            minecraft.player.resetFallDistance();
            minecraft.player.setYRot(playerStartYaw);
            minecraft.player.setXRot(playerStartPitch);
            minecraft.player.yRotO = playerStartYaw;
            minecraft.player.xRotO = playerStartPitch;
            if (!minecraft.player.isPassenger()) {
               minecraft.player.setPos(playerStartPosition.x, playerStartPosition.y, playerStartPosition.z);
            }
         }
      } else {
         this.setEnabled(false);
      }
   }

   private void startFreecam(Minecraft minecraft) {
      if (!active) {
         cameraPosition = minecraft.player.getEyePosition(1.0F);
         playerStartPosition = minecraft.player.position();
         playerStartYaw = minecraft.player.getYRot();
         playerStartPitch = minecraft.player.getXRot();
         cameraYaw = playerStartYaw;
         cameraPitch = playerStartPitch;
         active = true;
         this.lastInputUpdateNanos = System.nanoTime();
         this.activeLevel = minecraft.level;
         this.frozenPlayer = minecraft.player;
         if (shouldFreezePlayer()) {
            minecraft.player.setDeltaMovement(Vec3.ZERO);
            minecraft.player.resetFallDistance();
            minecraft.player.setPos(playerStartPosition.x, playerStartPosition.y, playerStartPosition.z);
         }

         PerFrameEvents.register(this.cameraUpdateTask);
      }
   }

   private void updateCameraPosition() {
      if (!active) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         return;
      }

      long currentTimeNanos = System.nanoTime();
      double deltaSeconds = (currentTimeNanos - this.lastInputUpdateNanos) / 1.0E9;
      this.lastInputUpdateNanos = currentTimeNanos;
      if (deltaSeconds <= 0.0) {
         return;
      }
      if (deltaSeconds > 0.1) {
         deltaSeconds = 0.1;
      }

      if (minecraft.screen != null || minecraft.isPaused()) {
         return;
      }

      boolean moveForward = minecraft.options.keyUp.isDown();
      boolean moveBackward = minecraft.options.keyDown.isDown();
      boolean moveLeft = minecraft.options.keyLeft.isDown();
      boolean moveRight = minecraft.options.keyRight.isDown();
      boolean moveUp = minecraft.options.keyJump.isDown();
      boolean moveDown = minecraft.options.keyShift.isDown();
      boolean sprinting = minecraft.options.keySprint.isDown();
      if (!moveForward && !moveBackward && !moveLeft && !moveRight && !moveUp && !moveDown) {
         return;
      }

      double horizontalStep = horizontalSpeed() * 2.0 * deltaSeconds;
      double verticalStep = verticalSpeed() * 2.0 * deltaSeconds;
      if (sprinting) {
         horizontalStep *= 2.0;
      }

      double yawRadians = Math.toRadians(cameraYaw);
      double sinYaw = Math.sin(yawRadians);
      double cosYaw = Math.cos(yawRadians);
      double forwardX = -sinYaw;
      double forwardZ = cosYaw;
      double leftX = -cosYaw;
      double leftZ = -sinYaw;
      double movementX = 0.0;
      double movementY = 0.0;
      double movementZ = 0.0;

      if (moveForward) {
         movementX += forwardX;
         movementZ += forwardZ;
      }
      if (moveBackward) {
         movementX -= forwardX;
         movementZ -= forwardZ;
      }
      if (moveLeft) {
         movementX -= leftX;
         movementZ -= leftZ;
      }
      if (moveRight) {
         movementX += leftX;
         movementZ += leftZ;
      }

      double horizontalLength = Math.sqrt(movementX * movementX + movementZ * movementZ);
      if (horizontalLength > 1.0) {
         movementX /= horizontalLength;
         movementZ /= horizontalLength;
      }

      movementX *= horizontalStep;
      movementZ *= horizontalStep;
      if (moveUp) {
         movementY += verticalStep;
      }
      if (moveDown) {
         movementY -= verticalStep;
      }

      Vec3 movement = new Vec3(movementX, movementY, movementZ);
      cameraPosition = isNoClipEnabled()
         ? cameraPosition.add(movement)
         : moveWithCollision(minecraft, cameraPosition, movement);
   }

   private static Vec3 moveWithCollision(Minecraft minecraft, Vec3 position, Vec3 movement) {
      Vec3 moveX = new Vec3(movement.x, 0.0, 0.0);
      Vec3 afterX = clipAxis(minecraft, position, moveX);
      Vec3 moveY = new Vec3(0.0, movement.y, 0.0);
      Vec3 afterY = clipAxis(minecraft, afterX, moveY);
      Vec3 moveZ = new Vec3(0.0, 0.0, movement.z);
      return clipAxis(minecraft, afterY, moveZ);
   }

   private static Vec3 clipAxis(Minecraft minecraft, Vec3 start, Vec3 movement) {
      if (movement.lengthSqr() < 1.0E-8) {
         return start;
      }

      Vec3 end = start.add(movement);
      BlockHitResult hit = minecraft.level.clip(
         new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, minecraft.player)
      );
      if (hit.getType() == Type.MISS) {
         return end;
      }

      Vec3 offset = movement.normalize().scale(0.01);
      return hit.getLocation().subtract(offset);
   }
}
