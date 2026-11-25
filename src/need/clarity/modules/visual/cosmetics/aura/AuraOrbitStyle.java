package need.clarity.modules.visual.cosmetics.aura;

import java.util.function.Function;

public enum AuraOrbitStyle {
   SHARDS("Shards", need.clarity.modules.visual.cosmetics.aura.AuraShardRenderer::new),
   SWORDS("Swords", need.clarity.modules.visual.cosmetics.aura.AuraSwordRenderer::new),
   ORBS("Orbs", need.clarity.modules.visual.cosmetics.aura.AuraOrbRenderer::new),
   RUNES("Runes", need.clarity.modules.visual.cosmetics.aura.AuraRuneRenderer::new),
   RINGS("Rings", need.clarity.modules.visual.cosmetics.aura.AuraRingRenderer::new);

   public static final AuraOrbitStyle a = SHARDS;
   public static final AuraOrbitStyle b = SWORDS;
   public static final AuraOrbitStyle c = ORBS;
   public static final AuraOrbitStyle d = RUNES;
   public static final AuraOrbitStyle e = RINGS;

   public final String f;
   private final Function<AuraOrbitSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> g;

   private AuraOrbitStyle(String displayName, Function<AuraOrbitSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory) {
      this.f = displayName;
      this.g = rendererFactory;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer a(AuraOrbitSettings settings) {
      return this.g.apply(settings);
   }

   public static AuraOrbitStyle a(String displayName) {
      for (AuraOrbitStyle style : values()) {
         if (style.f.equalsIgnoreCase(displayName)) {
            return style;
         }
      }

      return a;
   }

}
