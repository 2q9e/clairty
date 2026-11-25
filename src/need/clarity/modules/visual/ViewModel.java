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
      Hooks.dbl1("ViewModel.posX", var0 -> a.a((InteractionHand)var0));
      Hooks.dbl1("ViewModel.posY", var0 -> a.b((InteractionHand)var0));
      Hooks.dbl1("ViewModel.posZ", var0 -> a.c((InteractionHand)var0));
      Hooks.dbl1("ViewModel.rotX", var0 -> a.d((InteractionHand)var0));
      Hooks.dbl1("ViewModel.rotY", var0 -> a.e((InteractionHand)var0));
      Hooks.dbl1("ViewModel.rotZ", var0 -> a.f((InteractionHand)var0));
      Hooks.dbl1("ViewModel.scale", var0 -> a.g((InteractionHand)var0));
   }

   public boolean a() {
      return this.getSetting("Mirror", false);
   }

   public float a(InteractionHand var1) {
      if (this.a()) {
         float var5 = this.getSetting("PosX", 0.0F);
         float var13;
         if (var1 == InteractionHand.MAIN_HAND) {
            var13 = var5;
         } else {
            var13 = var5 * -1.0F;
         }

         return var13;
      } else {
         float var21;
         if (var1 == InteractionHand.MAIN_HAND) {
            var21 = this.getSetting("Main PosX", 0.0F);
         } else {
            var21 = this.getSetting("Off PosX", 0.0F);
         }

         return var21;
      }
   }

   public float b(InteractionHand var1) {
      if (this.a()) {
         return this.getSetting("PosY", 0.0F);
      } else {
         float var13;
         if (var1 == InteractionHand.MAIN_HAND) {
            var13 = this.getSetting("Main PosY", 0.0F);
         } else {
            var13 = this.getSetting("Off PosY", 0.0F);
         }

         return var13;
      }
   }

   public float c(InteractionHand var1) {
      if (this.a()) {
         return this.getSetting("PosZ", 0.0F);
      } else {
         float var17;
         if (var1 == InteractionHand.MAIN_HAND) {
            var17 = this.getSetting("Main PosZ", 0.0F);
         } else {
            var17 = this.getSetting("Off PosZ", 0.0F);
         }

         return var17;
      }
   }

   public float d(InteractionHand var1) {
      if (this.a()) {
         return this.getSetting("RotX", 0.0F);
      } else {
         float var17;
         if (var1 == InteractionHand.MAIN_HAND) {
            var17 = this.getSetting("Main RotX", 0.0F);
         } else {
            var17 = this.getSetting("Off RotX", 0.0F);
         }

         return var17;
      }
   }

   public float e(InteractionHand var1) {
      if (this.a()) {
         return this.getSetting("RotY", 0.0F);
      } else {
         float var17;
         if (var1 == InteractionHand.MAIN_HAND) {
            var17 = this.getSetting("Main RotY", 0.0F);
         } else {
            var17 = this.getSetting("Off RotY", 0.0F);
         }

         return var17;
      }
   }

   public float f(InteractionHand var1) {
      if (this.a()) {
         return this.getSetting("RotZ", 0.0F);
      } else {
         float var17;
         if (var1 == InteractionHand.MAIN_HAND) {
            var17 = this.getSetting("Main RotZ", 0.0F);
         } else {
            var17 = this.getSetting("Off RotZ", 0.0F);
         }

         return var17;
      }
   }

   public float g(InteractionHand var1) {
      if (this.a()) {
         return this.getSetting("Scale", 1.0F);
      } else {
         float var17;
         if (var1 == InteractionHand.MAIN_HAND) {
            var17 = this.getSetting("Main Scale", 1.0F);
         } else {
            var17 = this.getSetting("Off Scale", 1.0F);
         }

         return var17;
      }
   }

   public static boolean b() {
      ViewModel var1 = a;
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }
}
