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
      boolean var3;
      if (instance != null && instance.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }

   public static String configuredMode() {
      String var5;
      if (instance == null) {
         var5 = "Creative";
      } else {
         var5 = instance.getSetting("Mode", "Creative");
      }

      return var5;
   }

   public static float configuredSpeed() {
      float var6;
      if (instance == null) {
         var6 = 5.0F;
      } else {
         var6 = instance.getSetting("Speed", 5.0F);
      }

      return var6;
   }

   @Override
   public void onEnable() {
      Minecraft var6 = Minecraft.getInstance();
      if (var6.player != null) {
         var6.player.setDeltaMovement(var6.player.getDeltaMovement().x, 0.0, var6.player.getDeltaMovement().z);
         hasPendingVelocity = false;
      }
   }

   @Override
   public void onDisable() {
      Minecraft var8 = Minecraft.getInstance();
      if (var8.player != null) {
         var8.player.setDeltaMovement(0.0, 0.0, 0.0);
         hasPendingVelocity = false;
      }
   }

   @Override
   public void onTick() {
      Minecraft var9 = Minecraft.getInstance();
      if (var9.player != null) {
         LocalPlayer var10 = var9.player;
         float var11 = configuredSpeed();
         MovementEvent var12 = PerMovementEvents.lastEvent;
         boolean var67;
         if (var12 != null) {
            var67 = var12.forward;
         } else {
            var67 = var9.options.keyUp.isDown();
         }

         boolean var63;
         if (var12 != null) {
            var63 = var12.back;
         } else {
            var63 = var9.options.keyDown.isDown();
         }

         boolean var65;
         if (var12 != null) {
            var65 = var12.left;
         } else {
            var65 = var9.options.keyLeft.isDown();
         }

         boolean var36;
         if (var12 != null) {
            var36 = var12.right;
         } else {
            var36 = var9.options.keyRight.isDown();
         }

         boolean var66;
         if (var12 != null) {
            var66 = var12.jump;
         } else {
            var66 = var9.options.keyJump.isDown();
         }

         boolean var41;
         if (var12 != null) {
            var41 = var12.sneak;
         } else {
            var41 = var9.options.keyShift.isDown();
         }

         String var10000 = configuredMode();
         String var43 = "Full";
         String var2 = var10000;
         if (var43.equals(var2)) {
            applyFullFlightVelocity(var10, var11, var67, var63, var65, var36, var66, var41);
         } else {
            applyFlightVelocity(var10, var11, var67, var63, var65, var36, var66, var41);
         }

         hasPendingVelocity = true;
      }
   }

   private static void applyFullFlightVelocity(LocalPlayer var0, float var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7) {
      double var14 = 0.05 * var1;
      float var111;
      if (var2) {
         var111 = 1.0F;
      } else {
         var111 = 0.0F;
      }

      float var120;
      if (var3) {
         var120 = 1.0F;
      } else {
         var120 = 0.0F;
      }

      float var16 = var111 - var120;
      float var112;
      if (var4) {
         var112 = 1.0F;
      } else {
         var112 = 0.0F;
      }

      float var114;
      if (var5) {
         var114 = 1.0F;
      } else {
         var114 = 0.0F;
      }

      float var17 = var112 - var114;
      double var18 = 0.0;
      double var20 = 0.0;
      if (var16 != 0.0F || var17 != 0.0F) {
         double var22 = Math.sqrt(var16 * var16 + var17 * var17);
         float var150 = (float)(var16 / var22);
         float var151 = (float)(var17 / var22);
         double var24 = Math.toRadians(var0.getYRot());
         double var26 = Math.sin(var24);
         double var28 = Math.cos(var24);
         var18 = (var150 * -var26 + var151 * var28) * var14;
         var20 = (var150 * var28 + var151 * var26) * var14;
      }

      double var152 = 0.0;
      if (var6) {
         var152 = var14;
      }

      if (var7) {
         var152 = -var14;
      }

      pendingVelocityX = var18;
      pendingVelocityY = var152;
      pendingVelocityZ = var20;
   }

   private static void applyFlightVelocity(LocalPlayer var0, float var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7) {
      double var14 = 0.05 * var1;
      float var112;
      if (var2) {
         var112 = 1.0F;
      } else {
         var112 = 0.0F;
      }

      float var120;
      if (var3) {
         var120 = 1.0F;
      } else {
         var120 = 0.0F;
      }

      float var16 = var112 - var120;
      float var35;
      if (var4) {
         var35 = 1.0F;
      } else {
         var35 = 0.0F;
      }

      float var114;
      if (var5) {
         var114 = 1.0F;
      } else {
         var114 = 0.0F;
      }

      float var17 = var35 - var114;
      double var18 = 0.0;
      double var20 = 0.0;
      if (var16 != 0.0F || var17 != 0.0F) {
         double var22 = Math.sqrt(var16 * var16 + var17 * var17);
         float var150 = (float)(var16 / var22);
         float var151 = (float)(var17 / var22);
         double var24 = Math.toRadians(var0.getYRot());
         double var26 = Math.sin(var24);
         double var28 = Math.cos(var24);
         var18 = (var150 * -var26 + var151 * var28) * var14;
         var20 = (var150 * var28 + var151 * var26) * var14;
      }

      double var152 = 0.0;
      if (var6) {
         var152 = var14;
      }

      if (var7) {
         var152 = -var14;
      }

      pendingVelocityX = var18;
      pendingVelocityY = var152;
      pendingVelocityZ = var20;
   }

   public static boolean isJumpKeyDown(Minecraft var0) {
      boolean var12;
      if (GLFW.glfwGetKey(var0.getWindow().handle(), 32) == 1) {
         var12 = true;
      } else {
         var12 = false;
      }

      return var12;
   }

   public static boolean isDescendKeyDown(Minecraft var0) {
      MovementEvent var2 = PerMovementEvents.lastEvent;
      return var2 != null ? var2.sneak : var0.options.keyShift.isDown();
   }
}
