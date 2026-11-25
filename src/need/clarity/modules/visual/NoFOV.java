package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class NoFOV extends ModuleBase {
   public static NoFOV instance;
   private Double previousFovEffectScale;

   public NoFOV() {
      super("No FOV", "Visual");
      instance = this;
      if (this.isEnabled()) {
         this.disableFovEffects();
      }
   }

   @Override
   public void onEnable() {
      this.disableFovEffects();
   }

   @Override
   public void onDisable() {
      this.restoreFovEffectScale();
   }

   private void disableFovEffects() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null) {
         if (this.previousFovEffectScale == null) {
            this.previousFovEffectScale = (Double)minecraft.options.fovEffectScale().get();
         }

         minecraft.options.fovEffectScale().set(0.0);
      }
   }

   private void restoreFovEffectScale() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.options != null && this.previousFovEffectScale != null) {
         minecraft.options.fovEffectScale().set(this.previousFovEffectScale);
         this.previousFovEffectScale = null;
      }
   }
}
