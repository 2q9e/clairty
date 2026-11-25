package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class Zoom extends ModuleBase {
   public static Zoom instance;
   private Integer previousFov;
   private static float targetFov = 30.0F;
   private static float currentFov = 70.0F;

   public Zoom() {
      super("Zoom", "Visual");
      instance = this;
      Hooks.bool0("Zoom.isActive", Zoom::isActive);
      Hooks.act1("Zoom.scroll", value -> adjustZoomFromScroll(((Double)value).doubleValue()));
      if (this.isEnabled()) {
         this.onEnable();
      }
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null) {
         if (this.previousFov == null) {
            this.previousFov = (Integer)minecraft.options.fov().get();
         }

         targetFov = this.getSetting("FOV", 30).intValue();
         currentFov = ((Integer)minecraft.options.fov().get()).intValue();
      }
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null && this.previousFov != null) {
         minecraft.options.fov().set(this.previousFov);
         this.previousFov = null;
      }
   }

   @Override
   public void onTick() {
      if (this.isEnabled()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null && minecraft.options != null) {
            currentFov += (targetFov - currentFov) * 0.3F;
            if (Math.abs(currentFov - targetFov) < 0.5F) {
               currentFov = targetFov;
            }

            minecraft.options.fov().set(Math.round(currentFov));
         }
      }
   }

   public static void adjustZoomFromScroll(double scrollAmount) {
      if (isActive()) {
         targetFov = Math.max(10.0F, Math.min(70.0F, targetFov - (float)scrollAmount * 2.0F));
      }
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }
}
