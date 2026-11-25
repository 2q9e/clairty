package need.clarity.api;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Avatar;

public final class ChamsApi {
   private ChamsApi() {
   }

   private static IChams getChamsService() {
      return Bus.get(IChams.class);
   }

   public static boolean isEnabled() {
      IChams chams = getChamsService();
      boolean enabled;
      if (chams != null && chams.isEnabled()) {
         enabled = true;
      } else {
         enabled = false;
      }

      return enabled;
   }

   public static boolean isNormal() {
      IChams chams = getChamsService();
      boolean normalMode;
      if (chams != null && chams.isNormal()) {
         normalMode = true;
      } else {
         normalMode = false;
      }

      return normalMode;
   }

   public static boolean isThroughWalls() {
      IChams chams = getChamsService();
      boolean throughWalls;
      if (chams != null && chams.isThroughWalls()) {
         throughWalls = true;
      } else {
         throughWalls = false;
      }

      return throughWalls;
   }

   public static boolean isHideSelf() {
      IChams chams = getChamsService();
      boolean hideSelf;
      if (chams != null && chams.isHideSelf()) {
         hideSelf = true;
      } else {
         hideSelf = false;
      }

      return hideSelf;
   }

   public static boolean isRenderArmour() {
      IChams chams = getChamsService();
      boolean renderArmour;
      if (chams != null && chams.isRenderArmour()) {
         renderArmour = true;
      } else {
         renderArmour = false;
      }

      return renderArmour;
   }

   public static boolean isArmourThroughWalls() {
      IChams chams = getChamsService();
      boolean armourThroughWalls;
      if (chams != null && chams.isArmourThroughWalls()) {
         armourThroughWalls = true;
      } else {
         armourThroughWalls = false;
      }

      return armourThroughWalls;
   }

   public static void updateState(Avatar avatar, AvatarRenderState renderState) {
      IChams chams = getChamsService();
      if (chams != null) {
         chams.updateState(avatar, renderState);
      }
   }

   public static Integer getStateTint(LivingEntityRenderState renderState) {
      IChams chams = getChamsService();
      Integer stateTint;
      if (chams != null) {
         stateTint = chams.getStateTint(renderState);
      } else {
         stateTint = null;
      }

      return stateTint;
   }
}
