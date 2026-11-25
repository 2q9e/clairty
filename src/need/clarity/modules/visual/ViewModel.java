package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.world.InteractionHand;

public class ViewModel extends ModuleBase {
   public static volatile ViewModel a;

   public ViewModel() {
      super("ViewModel", "Visual");
      a = this;
      Hooks.bool0("ViewModel.isActive", ViewModel::b);
      Hooks.dbl1("ViewModel.posX", handArgument -> a.a((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.posY", handArgument -> a.b((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.posZ", handArgument -> a.c((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.rotX", handArgument -> a.d((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.rotY", handArgument -> a.e((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.rotZ", handArgument -> a.f((InteractionHand)handArgument));
      Hooks.dbl1("ViewModel.scale", handArgument -> a.g((InteractionHand)handArgument));
   }

   public boolean a() {
      return this.getSetting("Mirror", false);
   }

   public float a(InteractionHand hand) {
      if (this.a()) {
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

   public float b(InteractionHand hand) {
      if (this.a()) {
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

   public float c(InteractionHand hand) {
      if (this.a()) {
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

   public float d(InteractionHand hand) {
      if (this.a()) {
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

   public float e(InteractionHand hand) {
      if (this.a()) {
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

   public float f(InteractionHand hand) {
      if (this.a()) {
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

   public float g(InteractionHand hand) {
      if (this.a()) {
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

   public static boolean b() {
      ViewModel viewModel = a;
      boolean active;
      if (viewModel != null && viewModel.isEnabled()) {
         active = true;
      } else {
         active = false;
      }

      return active;
   }
}
