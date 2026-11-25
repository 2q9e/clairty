package need.clarity.api;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Avatar;

public final class ChamsApi {
   private ChamsApi() {
   }

   private static IChams c() {
      return Bus.get(IChams.class);
   }

   public static boolean isEnabled() {
      IChams var1 = c();
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isNormal() {
      IChams var1 = c();
      boolean var5;
      if (var1 != null && var1.isNormal()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isThroughWalls() {
      IChams var1 = c();
      boolean var5;
      if (var1 != null && var1.isThroughWalls()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isHideSelf() {
      IChams var1 = c();
      boolean var5;
      if (var1 != null && var1.isHideSelf()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isRenderArmour() {
      IChams var1 = c();
      boolean var5;
      if (var1 != null && var1.isRenderArmour()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isArmourThroughWalls() {
      IChams var1 = c();
      boolean var5;
      if (var1 != null && var1.isArmourThroughWalls()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static void updateState(Avatar var0, AvatarRenderState var1) {
      IChams var5 = c();
      if (var5 != null) {
         var5.updateState(var0, var1);
      }
   }

   public static Integer getStateTint(LivingEntityRenderState var0) {
      IChams var3 = c();
      Integer var5;
      if (var3 != null) {
         var5 = var3.getStateTint(var0);
      } else {
         var5 = null;
      }

      return var5;
   }
}
