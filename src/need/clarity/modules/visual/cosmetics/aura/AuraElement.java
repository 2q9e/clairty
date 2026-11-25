package need.clarity.modules.visual.cosmetics.aura;

import java.util.function.Function;

public enum AuraElement {
   FLAME("Flame", 16761395, 16726802, need.clarity.modules.visual.cosmetics.aura.AuraFlameRenderer::new),
   FROST("Frost", 12907007, 4033791, need.clarity.modules.visual.cosmetics.aura.AuraFrostRenderer::new),
   VOID("Void", 13073919, 3805050, need.clarity.modules.visual.cosmetics.aura.AuraVoidRenderer::new),
   SAKURA("Sakura", 16763103, 16735902, need.clarity.modules.visual.cosmetics.aura.AuraSakuraRenderer::new),
   STORM("Storm", 13624319, 5661583, need.clarity.modules.visual.cosmetics.aura.AuraStormRenderer::new);

   public final String displayName;
   public final int primaryColor;
   public final int secondaryColor;
   private final Function<AuraElementSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory;

   private AuraElement(
      String displayName,
      int primaryColor,
      int secondaryColor,
      Function<AuraElementSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory
   ) {
      this.displayName = displayName;
      this.primaryColor = primaryColor;
      this.secondaryColor = secondaryColor;
      this.rendererFactory = rendererFactory;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer createRenderer(AuraElementSettings settings) {
      return this.rendererFactory.apply(settings);
   }

   public static AuraElement findByDisplayName(String displayName) {
      for (AuraElement element : values()) {
         if (element.displayName.equalsIgnoreCase(displayName)) {
            return element;
         }
      }

      return FLAME;
   }

}
