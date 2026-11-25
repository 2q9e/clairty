package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.render.AnimationsRenderer;
import net.minecraft.world.entity.HumanoidArm;

public class Animations extends ModuleBase {
   public static final String DEFAULT_MODE = "Simple";
   public static final int DEFAULT_STRENGTH = 20;
   public static final boolean DEFAULT_OVERRIDE_SWING = false;
   public static final int DEFAULT_SWING_SPEED = 6;
   public static volatile Animations instance;

   public Animations() {
      super("Animations", "Visual");
      instance = this;
      Hooks.bool0("Animations.overrideSwing", Animations::isSwingOverrideEnabled);
      Hooks.dbl0("Animations.swingSpeed", Animations::getSwingSpeedForOverride);
      Hooks.bool1("Anim.shouldAnimate", armValue ->
         armValue instanceof HumanoidArm arm && AnimationsRenderer.shouldAnimate(arm)
      );
      Hooks.bool1("Anim.apply", Animations::applyHook);
      Hooks.bool0("Animations.enabled", Animations::isActive);
      Hooks.obj0("Animations.mode", () -> instance == null ? "Mode 1" : instance.getModeLabel());
      Hooks.dbl0("Animations.strength", () -> instance == null ? 50.0 : instance.getStrength());
   }

   private static boolean applyHook(Object arguments) {
      if (!(arguments instanceof Object[] values)
         || values.length != 3
         || !(values[0] instanceof PoseStack poseStack)
         || !(values[1] instanceof HumanoidArm arm)
         || !(values[2] instanceof Float partialTick)) {
         return false;
      }

      return AnimationsRenderer.apply(poseStack, arm, partialTick);
   }

   public String getModeLabel() {
      Object mode = this.getSetting("Mode", DEFAULT_MODE);
      if (mode == null) {
         return DEFAULT_MODE;
      } else {
         String modeName = mode.toString();
         return DEFAULT_MODE.equals(modeName) ? "Mode 1" : modeName;
      }
   }

   public int getStrength() {
      Object setting = this.getSetting("Strength", DEFAULT_STRENGTH);
      int strength = setting instanceof Number number ? number.intValue() : DEFAULT_STRENGTH;
      return Math.clamp((long)(byte)strength, 20, 75);
   }

   public boolean isSwingSpeedEnabled() {
      Object setting = this.getSetting("Swing Speed", DEFAULT_OVERRIDE_SWING);
      return setting instanceof Boolean enabled && enabled;
   }

   public int getSwingSpeedValue() {
      Object setting = this.getSetting("Swing Speed Value", DEFAULT_SWING_SPEED);
      int swingSpeed = setting instanceof Number number ? number.intValue() : DEFAULT_SWING_SPEED;
      return Math.clamp((long)swingSpeed, 1, 20);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static boolean isSwingOverrideEnabled() {
      return instance != null && instance.isEnabled() && instance.isSwingSpeedEnabled();
   }

   public static int getSwingSpeedForOverride() {
      return instance == null ? DEFAULT_SWING_SPEED : instance.getSwingSpeedValue();
   }
}
