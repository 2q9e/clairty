package need.clarity.modules.visual;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Fullbright extends ModuleBase {
   private static final double MAX_GAMMA = 16.0;
   private double previousGamma = 1.0;
   private static Field gammaValueField;

   public Fullbright() {
      super("Fullbright", "Visual");
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         if (this.isGammaMode()) {
            if (minecraft.options != null) {
               this.previousGamma = (Double)minecraft.options.gamma().get();
               setGamma(minecraft, MAX_GAMMA);
            }
         } else {
            applyNightVision(minecraft);
         }
      }
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         if (minecraft.options != null) {
            setGamma(minecraft, this.previousGamma);
         }

         removeNightVision(minecraft);
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         if (this.isGammaMode()) {
            removeNightVision(minecraft);
            if (minecraft.options != null) {
               setGamma(minecraft, MAX_GAMMA);
            }
         } else {
            if (minecraft.options != null && (Double)minecraft.options.gamma().get() > 1.0) {
               setGamma(minecraft, this.previousGamma);
            }

            applyNightVision(minecraft);
         }
      }
   }

   private boolean isGammaMode() {
      Object mode = this.getSetting("Mode", "Gamma");
      return mode == null || "Gamma".equals(mode.toString());
   }

   private static void applyNightVision(Minecraft minecraft) {
      if (minecraft.player != null) {
         Holder<MobEffect> nightVision = MobEffects.NIGHT_VISION;
         MobEffectInstance existingEffect = minecraft.player.getEffect(nightVision);
         if (existingEffect == null || existingEffect.getDuration() < 40) {
            LocalPlayer player = minecraft.player;
            MobEffectInstance effect = new MobEffectInstance(nightVision, Integer.MAX_VALUE, 0, false, false, false);
            player.addEffect(effect);
         }
      }
   }

   private static void removeNightVision(Minecraft minecraft) {
      if (minecraft.player != null) {
         minecraft.player.removeEffect(MobEffects.NIGHT_VISION);
      }
   }

   private static void setGamma(Minecraft minecraft, double gamma) {
      if (minecraft.options != null) {
         if (gammaValueField == null) {
            minecraft.options.gamma().set(Math.min(gamma, 1.0));
         } else {
            try {
               gammaValueField.set(minecraft.options.gamma(), gamma);
            } catch (IllegalAccessException exception) {
            }
         }
      }
   }

   static {
      try {
         gammaValueField = OptionInstance.class.getDeclaredField("value");
         gammaValueField.setAccessible(true);
      } catch (NoSuchFieldException exception) {
         try {
            gammaValueField = OptionInstance.class.getDeclaredField("f_231548_");
            gammaValueField.setAccessible(true);
         } catch (NoSuchFieldException ignored) {
         }
      }
   }
}
