package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.world.InteractionHand;

public class ViewModel extends ModuleBase {
   public static volatile ViewModel instance;

   public ViewModel() {
      super("ViewModel", "Visual");
      instance = this;
      Hooks.bool0("ViewModel.isActive", ViewModel::isActive);
      Hooks.dbl1("ViewModel.posX", handArgument -> instance.positionX((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.posY", handArgument -> instance.positionY((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.posZ", handArgument -> instance.positionZ((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.rotX", handArgument -> instance.rotationX((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.rotY", handArgument -> instance.rotationY((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.rotZ", handArgument -> instance.rotationZ((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.scale", handArgument -> instance.scale((InteractionHand)handArgument));
   }

   public boolean isMirroring() {
      return this.getSetting("Mirror", false);
   }

   public float positionX(InteractionHand hand) {
      if (this.isMirroring()) {
         float mirroredPositionX = this.getSetting("PosX", 0.0F);
         float positionX;
         if (hand == InteractionHand.MAIN_HAND) {
            positionX = mirroredPositionX;
         } else {
            positionX = mirroredPositionX * -1.0F;
         }

         return positionX;
      } else {
         float positionX;
         if (hand == InteractionHand.MAIN_HAND) {
            positionX = this.getSetting("Main PosX", 0.0F);
         } else {
            positionX = this.getSetting("Off PosX", 0.0F);
         }

         return positionX;
      }
   }

   public float positionY(InteractionHand hand) {
      if (this.isMirroring()) {
         return this.getSetting("PosY", 0.0F);
      } else {
         float positionY;
         if (hand == InteractionHand.MAIN_HAND) {
            positionY = this.getSetting("Main PosY", 0.0F);
         } else {
            positionY = this.getSetting("Off PosY", 0.0F);
         }

         return positionY;
      }
   }

   public float positionZ(InteractionHand hand) {
      if (this.isMirroring()) {
         return this.getSetting("PosZ", 0.0F);
      } else {
         float positionZ;
         if (hand == InteractionHand.MAIN_HAND) {
            positionZ = this.getSetting("Main PosZ", 0.0F);
         } else {
            positionZ = this.getSetting("Off PosZ", 0.0F);
         }

         return positionZ;
      }
   }

   public float rotationX(InteractionHand hand) {
      if (this.isMirroring()) {
         return this.getSetting("RotX", 0.0F);
      } else {
         float rotationX;
         if (hand == InteractionHand.MAIN_HAND) {
            rotationX = this.getSetting("Main RotX", 0.0F);
         } else {
            rotationX = this.getSetting("Off RotX", 0.0F);
         }

         return rotationX;
      }
   }

   public float rotationY(InteractionHand hand) {
      if (this.isMirroring()) {
         return this.getSetting("RotY", 0.0F);
      } else {
         float rotationY;
         if (hand == InteractionHand.MAIN_HAND) {
            rotationY = this.getSetting("Main RotY", 0.0F);
         } else {
            rotationY = this.getSetting("Off RotY", 0.0F);
         }

         return rotationY;
      }
   }

   public float rotationZ(InteractionHand hand) {
      if (this.isMirroring()) {
         return this.getSetting("RotZ", 0.0F);
      } else {
         float rotationZ;
         if (hand == InteractionHand.MAIN_HAND) {
            rotationZ = this.getSetting("Main RotZ", 0.0F);
         } else {
            rotationZ = this.getSetting("Off RotZ", 0.0F);
         }

         return rotationZ;
      }
   }

   public float scale(InteractionHand hand) {
      if (this.isMirroring()) {
         return this.getSetting("Scale", 1.0F);
      } else {
         float scale;
         if (hand == InteractionHand.MAIN_HAND) {
            scale = this.getSetting("Main Scale", 1.0F);
         } else {
            scale = this.getSetting("Off Scale", 1.0F);
         }

         return scale;
      }
   }

   public static boolean isActive() {
      ViewModel viewModel = instance;
      boolean active;
      if (viewModel != null && viewModel.isEnabled()) {
         active = true;
      } else {
         active = false;
      }

      return active;
   }
}
