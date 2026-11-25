package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class AutoF5 extends ModuleBase {
   public static AutoF5 instance;
   private CameraType previousCameraType;
   private boolean switchedForContainerScreen = false;

   public AutoF5() {
      super("Auto F5", "Visual");
      instance = this;
      Minecraft minecraft = Minecraft.getInstance();
      if (this.isEnabled() && minecraft != null && minecraft.options != null) {
         this.previousCameraType = minecraft.options.getCameraType();
      }
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null) {
         this.previousCameraType = minecraft.options.getCameraType();
      }

      this.switchedForContainerScreen = false;
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && this.switchedForContainerScreen && this.previousCameraType != null) {
         minecraft.options.setCameraType(this.previousCameraType);
      }

      this.switchedForContainerScreen = false;
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null) {
         if (minecraft.screen instanceof AbstractContainerScreen) {
            if (!this.switchedForContainerScreen) {
               this.previousCameraType = minecraft.options.getCameraType();
               this.switchedForContainerScreen = true;
            }

            if (minecraft.options.getCameraType().isFirstPerson()) {
               minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
         } else if (this.switchedForContainerScreen) {
            if (this.previousCameraType != null) {
               minecraft.options.setCameraType(this.previousCameraType);
            }

            this.switchedForContainerScreen = false;
         }
      }
   }
}
