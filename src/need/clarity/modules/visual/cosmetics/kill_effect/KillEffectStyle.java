package need.clarity.modules.visual.cosmetics.kill_effect;

import java.util.function.Function;

public enum KillEffectStyle {
   SHOCKWAVE("Shockwave", need.clarity.modules.visual.cosmetics.kill_effect.ShockwaveKillEffectRenderer::new),
   SHATTER("Shatter", need.clarity.modules.visual.cosmetics.kill_effect.ShatterKillEffectRenderer::new),
   LIGHTNING_STRIKE("Lightning Strike", need.clarity.modules.visual.cosmetics.kill_effect.LightningStrikeKillEffectRenderer::new, 7314431, 15135487),
   BLACK_HOLE("Black Hole", need.clarity.modules.visual.cosmetics.kill_effect.BlackHoleKillEffectRenderer::new, 10837247, 16760952),
   PHOENIX("Phoenix", need.clarity.modules.visual.cosmetics.kill_effect.PhoenixKillEffectRenderer::new, 16738842, 16773280),
   ASCEND("Ascend", need.clarity.modules.visual.cosmetics.kill_effect.AscendKillEffectRenderer::new, 16763213, 16774876);

   public static final KillEffectStyle a = SHOCKWAVE;
   public static final KillEffectStyle b = SHATTER;
   public static final KillEffectStyle c = LIGHTNING_STRIKE;
   public static final KillEffectStyle d = BLACK_HOLE;
   public static final KillEffectStyle e = PHOENIX;
   public static final KillEffectStyle f = ASCEND;

   public final String g;
   public final int h;
   public final int i;
   private final Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> j;

   private KillEffectStyle(String displayName, Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory) {
      this(displayName, rendererFactory, 0, 0);
   }

   private KillEffectStyle(
      String displayName,
      Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory,
      int primaryColor,
      int secondaryColor
   ) {
      this.g = displayName;
      this.j = rendererFactory;
      this.h = primaryColor;
      this.i = secondaryColor;
   }

   public boolean a() {
      return this.h != 0 || this.i != 0;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer a(KillEffectSettings settings) {
      return this.j.apply(settings);
   }

   public static KillEffectStyle a(String displayName) {
      if (displayName == null) {
         return null;
      } else {
         for (KillEffectStyle style : values()) {
            if (style.g.equalsIgnoreCase(displayName)) {
               return style;
            }
         }

         return null;
      }
   }

}
