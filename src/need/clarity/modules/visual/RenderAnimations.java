package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class RenderAnimations extends ModuleBase {
   public static RenderAnimations instance;

   public RenderAnimations() {
      super("Render Animations", "Visual");
      instance = this;
      Hooks.dbl0("RenderAnimations.factor", RenderAnimations::getAnimationFactor);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static float getAnimationFactor() {
      RenderAnimations module = instance;
      if (module == null || !module.isEnabled()) {
         return 1.0F;
      }

      String mode = module.getMode();
      if ("None".equals(mode)) {
         return 1.0F;
      }

      double elapsedSeconds = System.nanoTime() / 1.0E9;
      float wave = (float)Math.sin(elapsedSeconds * Math.PI * 2.0 * module.getSpeed());
      float phase = 0.5F + 0.5F * wave;
      return switch (mode) {
         case "Breath" -> 0.7F + 0.3F * phase;
         case "Pulse" -> 0.45F + 0.55F * phase;
         default -> 1.0F;
      };
   }

   public String getMode() {
      return this.getSetting("Mode", "Pulse");
   }

   public float getSpeed() {
      return this.getSetting("Speed", 0.5F);
   }
}
