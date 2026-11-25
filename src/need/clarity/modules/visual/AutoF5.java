package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class AutoF5 extends ModuleBase {
   public static AutoF5 a;
   private CameraType b;
   private boolean c = false;

   public AutoF5() {
      super("Auto F5", "Visual");
      a = this;
      Minecraft var4 = Minecraft.getInstance();
      if (this.isEnabled() && var4 != null && var4.options != null) {
         this.b = var4.options.getCameraType();
      }
   }

   @Override
   public void onEnable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null) {
         this.b = var3.options.getCameraType();
      }

      this.c = false;
   }

   @Override
   public void onDisable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && this.c && this.b != null) {
         var3.options.setCameraType(this.b);
      }

      this.c = false;
   }

   @Override
   public void onTick() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.options != null) {
         if (var3.screen instanceof AbstractContainerScreen) {
            if (!this.c) {
               this.b = var3.options.getCameraType();
               this.c = true;
            }

            if (var3.options.getCameraType().isFirstPerson()) {
               var3.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
         } else if (this.c) {
            if (this.b != null) {
               var3.options.setCameraType(this.b);
            }

            this.c = false;
         }
      }
   }
}
