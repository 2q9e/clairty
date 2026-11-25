package need.clarity.modules.visual.cosmetics.aura;

import java.util.function.Function;

public enum AuraOrbitStyle {
   SHARDS("Shards", need.clarity.modules.visual.cosmetics.aura.AuraShardRenderer::new),
   SWORDS("Swords", need.clarity.modules.visual.cosmetics.aura.AuraSwordRenderer::new),
   ORBS("Orbs", need.clarity.modules.visual.cosmetics.aura.AuraOrbRenderer::new),
   RUNES("Runes", need.clarity.modules.visual.cosmetics.aura.AuraRuneRenderer::new),
   RINGS("Rings", need.clarity.modules.visual.cosmetics.aura.AuraRingRenderer::new);

   public final String displayName;
   private final Function<AuraOrbitSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory;

   private AuraOrbitStyle(String displayName, Function<AuraOrbitSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory) {
      this.displayName = displayName;
      this.rendererFactory = rendererFactory;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer createRenderer(AuraOrbitSettings settings) {
      return this.rendererFactory.apply(settings);
   }

   public static AuraOrbitStyle findByDisplayName(String displayName) {
      for (AuraOrbitStyle style : values()) {
         if (style.displayName.equalsIgnoreCase(displayName)) {
            return style;
         }
      }

      return SHARDS;
   }

}
