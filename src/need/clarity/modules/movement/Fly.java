package need.clarity.modules.movement;

import need.clarity.PerMovementEvents;
import need.clarity.api.Hooks;
import need.clarity.api.MovementEvent;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;

public class Fly extends ModuleBase {
   private static Fly instance;
   public static volatile double pendingVelocityX = 0.0;
   public static volatile double pendingVelocityY = 0.0;
   public static volatile double pendingVelocityZ = 0.0;
   public static volatile boolean hasPendingVelocity = false;

   public Fly() {
      super("Fly", "Movement");
      instance = this;
      Hooks.bool0("Fly.isActive", Fly::isFlyEnabled);
      Hooks.bool1("Fly.isJumpDown", value -> isJumpKeyDown((Minecraft)value));
      Hooks.bool1("Fly.isDescendDown", value -> isDescendKeyDown((Minecraft)value));
      Hooks.bool0("Fly.hasPending", () -> hasPendingVelocity);
      Hooks.obj0("Fly.mode", Fly::configuredMode);
      Hooks.dbl0("Fly.pendingVelX", () -> pendingVelocityX);
      Hooks.dbl0("Fly.pendingVelY", () -> pendingVelocityY);
      Hooks.dbl0("Fly.pendingVelZ", () -> pendingVelocityZ);
      Hooks.act0("Fly.clearPending", () -> hasPendingVelocity = false);
   }

   public static boolean isFlyEnabled() {
      return instance != null && instance.isEnabled();
   }

   public static String configuredMode() {
      return instance == null ? "Creative" : instance.getSetting("Mode", "Creative");
   }

   public static float configuredSpeed() {
      return instance == null ? 5.0F : instance.getSetting("Speed", 5.0F);
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         minecraft.player.setDeltaMovement(
            minecraft.player.getDeltaMovement().x, 0.0, minecraft.player.getDeltaMovement().z
         );
         hasPendingVelocity = false;
      }
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         minecraft.player.setDeltaMovement(0.0, 0.0, 0.0);
         hasPendingVelocity = false;
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         LocalPlayer player = minecraft.player;
         float speed = configuredSpeed();
         MovementEvent movementEvent = PerMovementEvents.lastEvent;
         boolean forward = movementEvent != null ? movementEvent.forward : minecraft.options.keyUp.isDown();
         boolean backward = movementEvent != null ? movementEvent.back : minecraft.options.keyDown.isDown();
         boolean left = movementEvent != null ? movementEvent.left : minecraft.options.keyLeft.isDown();
         boolean right = movementEvent != null ? movementEvent.right : minecraft.options.keyRight.isDown();
         boolean jump = movementEvent != null ? movementEvent.jump : minecraft.options.keyJump.isDown();
         boolean descend = movementEvent != null ? movementEvent.sneak : minecraft.options.keyShift.isDown();

         if ("Full".equals(configuredMode())) {
            applyFullFlightVelocity(player, speed, forward, backward, left, right, jump, descend);
         } else {
            applyFlightVelocity(player, speed, forward, backward, left, right, jump, descend);
         }

         hasPendingVelocity = true;
      }
   }

   private static void applyFullFlightVelocity(
      LocalPlayer player,
      float speed,
      boolean forward,
      boolean backward,
      boolean left,
      boolean right,
      boolean jump,
      boolean descend
   ) {
      double speedPerTick = 0.05 * speed;
      float forwardInput = (forward ? 1.0F : 0.0F) - (backward ? 1.0F : 0.0F);
      float lateralInput = (left ? 1.0F : 0.0F) - (right ? 1.0F : 0.0F);
      double velocityX = 0.0;
      double velocityZ = 0.0;
      if (forwardInput != 0.0F || lateralInput != 0.0F) {
         double inputLength = Math.sqrt(forwardInput * forwardInput + lateralInput * lateralInput);
         float normalizedForward = (float)(forwardInput / inputLength);
         float normalizedLateral = (float)(lateralInput / inputLength);
         double yawRadians = Math.toRadians(player.getYRot());
         double yawSin = Math.sin(yawRadians);
         double yawCos = Math.cos(yawRadians);
         velocityX = (normalizedForward * -yawSin + normalizedLateral * yawCos) * speedPerTick;
         velocityZ = (normalizedForward * yawCos + normalizedLateral * yawSin) * speedPerTick;
      }

      double velocityY = 0.0;
      if (jump) {
         velocityY = speedPerTick;
      }

      if (descend) {
         velocityY = -speedPerTick;
      }

      pendingVelocityX = velocityX;
      pendingVelocityY = velocityY;
      pendingVelocityZ = velocityZ;
   }

   private static void applyFlightVelocity(
      LocalPlayer player,
      float speed,
      boolean forward,
      boolean backward,
      boolean left,
      boolean right,
      boolean jump,
      boolean descend
   ) {
      double speedPerTick = 0.05 * speed;
      float forwardInput = (forward ? 1.0F : 0.0F) - (backward ? 1.0F : 0.0F);
      float lateralInput = (left ? 1.0F : 0.0F) - (right ? 1.0F : 0.0F);
      double velocityX = 0.0;
      double velocityZ = 0.0;
      if (forwardInput != 0.0F || lateralInput != 0.0F) {
         double inputLength = Math.sqrt(forwardInput * forwardInput + lateralInput * lateralInput);
         float normalizedForward = (float)(forwardInput / inputLength);
         float normalizedLateral = (float)(lateralInput / inputLength);
         double yawRadians = Math.toRadians(player.getYRot());
         double yawSin = Math.sin(yawRadians);
         double yawCos = Math.cos(yawRadians);
         velocityX = (normalizedForward * -yawSin + normalizedLateral * yawCos) * speedPerTick;
         velocityZ = (normalizedForward * yawCos + normalizedLateral * yawSin) * speedPerTick;
      }

      double velocityY = 0.0;
      if (jump) {
         velocityY = speedPerTick;
      }

      if (descend) {
         velocityY = -speedPerTick;
      }

      pendingVelocityX = velocityX;
      pendingVelocityY = velocityY;
      pendingVelocityZ = velocityZ;
   }

   public static boolean isJumpKeyDown(Minecraft minecraft) {
      return GLFW.glfwGetKey(minecraft.getWindow().handle(), 32) == 1;
   }

   public static boolean isDescendKeyDown(Minecraft minecraft) {
      MovementEvent movementEvent = PerMovementEvents.lastEvent;
      return movementEvent != null ? movementEvent.sneak : minecraft.options.keyShift.isDown();
   }
}
