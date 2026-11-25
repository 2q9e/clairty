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

   private AuraOrbitStyle(String var3, Function<AuraOrbitSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> var4) {
      this.f = var3;
      this.g = var4;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer a(AuraOrbitSettings var1) {
      return this.g.apply(var1);
   }

   public static AuraOrbitStyle a(String var0) {
      for (AuraOrbitStyle var6 : values()) {
         if (var6.f.equalsIgnoreCase(var0)) {
            return var6;
         }
      }

      return a;
   }

}
