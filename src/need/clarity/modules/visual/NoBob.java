package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class NoBob extends ModuleBase {
   public static NoBob instance;
   private Boolean previousViewBobbing;

   public NoBob() {
      super("No Bob", "Visual");
      instance = this;
      if (this.isEnabled()) {
         this.disableViewBobbing();
      }
   }

   @Override
   public void onEnable() {
      this.disableViewBobbing();
   }

   @Override
   public void onDisable() {
      this.restoreViewBobbing();
   }

   private void disableViewBobbing() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null) {
         if (this.previousViewBobbing == null) {
            this.previousViewBobbing = (Boolean)minecraft.options.bobView().get();
         }

         minecraft.options.bobView().set(false);
      }
   }

   private void restoreViewBobbing() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null && this.previousViewBobbing != null) {
         minecraft.options.bobView().set(this.previousViewBobbing);
         this.previousViewBobbing = null;
      }
   }
}
