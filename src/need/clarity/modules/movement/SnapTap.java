package need.clarity.modules.movement;

import need.clarity.PerMovementEvents;
import need.clarity.api.MovementEvent;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class SnapTap extends ModuleBase {
   private boolean a = false;
   private boolean b = false;
   private boolean c = false;
   private boolean d = false;
   private boolean e = false;
   private boolean f = false;

   public SnapTap() {
      super("Snap Tap", "Utility");
      PerMovementEvents.register(this::a);
   }

   @Override
   public void onDisable() {
      this.a = false;
      this.b = false;
      this.c = false;
      this.d = false;
   }

   private void a(MovementEvent var1) {
      if (this.isEnabled()) {
         if (Minecraft.getInstance().screen == null) {
            boolean var15;
            if (var1.left && !this.a) {
               var15 = true;
            } else {
               var15 = false;
            }

            boolean var61;
            if (var1.right && !this.b) {
               var61 = true;
            } else {
               var61 = false;
            }

            if (var15 && !var61) {
               this.e = false;
            }

            if (var61 && !var15) {
               this.e = true;
            }

            if (var1.left && var1.right) {
               if (this.e) {
                  var1.left = false;
               } else {
                  var1.right = false;
               }
            }

            boolean var59;
            if (var1.forward && !this.c) {
               var59 = true;
            } else {
               var59 = false;
            }

            boolean var62;
            if (var1.back && !this.d) {
               var62 = true;
            } else {
               var62 = false;
            }

            if (var59 && !var62) {
               this.f = true;
            }

            if (var62 && !var59) {
               this.f = false;
            }

            if (var1.forward && var1.back) {
               if (this.f) {
                  var1.back = false;
               } else {
                  var1.forward = false;
               }
            }

            this.a = var1.originalLeft;
            this.b = var1.originalRight;
            this.c = var1.originalForward;
            this.d = var1.originalBack;
         }
      }
   }
}
