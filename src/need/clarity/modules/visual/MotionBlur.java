package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;

public class MotionBlur extends ModuleBase {
   public static MotionBlur instance;

   public MotionBlur() {
      super("Motion Blur", "Visual");
      instance = this;
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static float getBlurScale() {
      float amount = instance == null ? 40.0F : instance.getSetting("Amount", 40.0F);
      return Math.max(1.0F, Math.min(100.0F, amount)) / 100.0F / 24.0F;
   }

   public static int getSampleCount() {
      String quality = instance == null ? "Medium" : instance.getSetting("Quality", "Medium");
      return switch (quality) {
         case "Low" -> 6;
         case "High" -> 16;
         default -> 10;
      };
   }

   public static float getMaxBlurLengthFraction() {
      float maxBlur = instance == null ? 6.0F : instance.getSetting("Max Blur", 6.0F);
      return Math.max(1.0F, Math.min(20.0F, maxBlur)) / 100.0F;
   }
}
