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
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null && var5.level != null) {
         if ("Grim Collision".equals(this.getSetting("Mode", "Normal"))) {
            this.applyCollisionBoost(var5);
         } else {
            this.applyDirectionalSpeed(var5);
         }
      }
   }

   private void applyCollisionBoost(Minecraft var1) {
      LocalPlayer var10 = var1.player;
      MovementEvent var11 = PerMovementEvents.lastEvent;
      boolean var68;
      if (var11 != null) {
         if (!var11.forward && !var11.back && !var11.left && !var11.right) {
            var68 = false;
         } else {
            var68 = true;
         }
      } else if (!var1.options.keyUp.isDown() && !var1.options.keyDown.isDown() && !var1.options.keyLeft.isDown() && !var1.options.keyRight.isDown()) {
         var68 = false;
      } else {
         var68 = true;
      }

      if (var68) {
         float var10000 = this.getSetting("Shrink Box", 0.5F);
         float var14 = this.getSetting("Boost Speed", 0.08F);
         AABB var44 = var10.getBoundingBox();
         double var87 = var10000;
         AABB var15 = var44.inflate(var87);
         long var17 = var1.level.getEntities(var10, var15, var0 -> {
            boolean var5;
            if (var0 instanceof LivingEntity && !(var0 instanceof ArmorStand)) {
               var5 = true;
            } else {
               var5 = false;
            }

            return var5;
         }).stream().filter(var1x -> var15.intersects(var1x.getBoundingBox())).count();
         if (var17 != 0L) {
            double var19 = Math.toRadians(var10.getYRot());
            double var21 = var14 * (float)var17;
            var10.push(-Math.sin(var19) * var21, 0.0, Math.cos(var19) * var21);
         }
      }
   }

   private void applyDirectionalSpeed(Minecraft var1) {
      LocalPlayer var10 = var1.player;
      MovementEvent var11 = PerMovementEvents.lastEvent;
      boolean var82;
      if (var11 != null) {
         var82 = var11.forward;
      } else {
         var82 = var1.options.keyUp.isDown();
      }

      boolean var80;
      if (var11 != null) {
         var80 = var11.back;
      } else {
         var80 = var1.options.keyDown.isDown();
      }

      boolean var35;
      if (var11 != null) {
         var35 = var11.left;
      } else {
         var35 = var1.options.keyLeft.isDown();
      }

      boolean var40;
      if (var11 != null) {
         var40 = var11.right;
      } else {
         var40 = var1.options.keyRight.isDown();
      }

      if (!var82 && !var80 && !var35 && !var40) {
         var10.setDeltaMovement(0.0, var10.getDeltaMovement().y, 0.0);
      } else {
         double var17 = this.getSetting("Speed", 4.0F).floatValue() / 20.0;
         double var19 = calculateDirectionRadians(var10, var82, var80, var35, var40);
         double var10000 = Math.sin(var19) * -1.0 * var17;
         double var23 = Math.cos(var19) * var17;
         double var85 = var10000;
         double var103 = var10.getDeltaMovement().y;
         var10.setDeltaMovement(var85, var103, var23);
      }
   }

   private static double calculateDirectionRadians(LocalPlayer var0, boolean var1, boolean var2, boolean var3, boolean var4) {
      float var7 = var0.getYRot();
      float var8 = 0.0F;
      if (var1) {
         if (var3 && !var4) {
            var8 = -45.0F;
         } else if (var4 && !var3) {
            var8 = 45.0F;
         }
      } else if (var2) {
         if (var3 && !var4) {
            var8 = -135.0F;
         } else if (var4 && !var3) {
            var8 = 135.0F;
         } else {
            var8 = 180.0F;
         }
      } else if (var3 && !var4) {
         var8 = -90.0F;
      } else if (var4 && !var3) {
         var8 = 90.0F;
      }

      return Math.toRadians(var7 + var8);
   }
}
