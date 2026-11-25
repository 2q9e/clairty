package need.clarity.modules.visual.cosmetics.kill_effect;

import java.util.function.Function;

public enum KillEffectStyle {
   SHOCKWAVE("Shockwave", need.clarity.modules.visual.cosmetics.kill_effect.ShockwaveKillEffectRenderer::new),
   SHATTER("Shatter", need.clarity.modules.visual.cosmetics.kill_effect.ShatterKillEffectRenderer::new),
   LIGHTNING_STRIKE("Lightning Strike", need.clarity.modules.visual.cosmetics.kill_effect.LightningStrikeKillEffectRenderer::new, 7314431, 15135487),
   BLACK_HOLE("Black Hole", need.clarity.modules.visual.cosmetics.kill_effect.BlackHoleKillEffectRenderer::new, 10837247, 16760952),
   PHOENIX("Phoenix", need.clarity.modules.visual.cosmetics.kill_effect.PhoenixKillEffectRenderer::new, 16738842, 16773280),
   ASCEND("Ascend", need.clarity.modules.visual.cosmetics.kill_effect.AscendKillEffectRenderer::new, 16763213, 16774876);

   public final String displayName;
   public final int presetPrimaryColor;
   public final int presetSecondaryColor;
   private final Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory;

   private KillEffectStyle(String displayName, Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory) {
      this(displayName, rendererFactory, 0, 0);
   }

   private KillEffectStyle(
      String displayName,
      Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory,
      int primaryColor,
      int secondaryColor
   ) {
      this.displayName = displayName;
      this.rendererFactory = rendererFactory;
      this.presetPrimaryColor = primaryColor;
      this.presetSecondaryColor = secondaryColor;
   }

   public boolean hasPresetColors() {
      return this.presetPrimaryColor != 0 || this.presetSecondaryColor != 0;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer createRenderer(KillEffectSettings settings) {
      return this.rendererFactory.apply(settings);
   }

   public static KillEffectStyle findByDisplayName(String displayName) {
      if (displayName == null) {
         return null;
      } else {
         for (KillEffectStyle style : values()) {
            if (style.displayName.equalsIgnoreCase(displayName)) {
               return style;
            }
         }

         return null;
      }
   }

}
