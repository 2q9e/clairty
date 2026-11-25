package need.clarity.modules.visual.cosmetics.target_esp;

import java.util.function.Function;

public enum TargetEffectStyle {
   CORNER_BRACKETS("Corner Brackets", need.clarity.modules.visual.cosmetics.target_esp.CornerBracketsRenderer::new),
   HEX_SHIELD("Hex Shield", need.clarity.modules.visual.cosmetics.target_esp.HexShieldRenderer::new),
   ROTATING_DIAMOND("Rotating Diamond", need.clarity.modules.visual.cosmetics.target_esp.RotatingDiamondRenderer::new),
   CHEVRON_LOCK_ON("Chevron Lock-on", need.clarity.modules.visual.cosmetics.target_esp.ChevronLockOnRenderer::new),
   ORBITING_TRIANGLES("Orbiting Triangles", need.clarity.modules.visual.cosmetics.target_esp.OrbitingTrianglesRenderer::new),
   SPINNING_RING("Spinning Ring", need.clarity.modules.visual.cosmetics.target_esp.SpinningRingRenderer::new),
   LIGHT_PILLAR("Light Pillar", need.clarity.modules.visual.cosmetics.target_esp.LightPillarRenderer::new),
   HOLOGRAM_SCAN("Hologram Scan", need.clarity.modules.visual.cosmetics.target_esp.HologramScanRenderer::new),
   SOUL_FLAME(
      "Soul Flame",
      need.clarity.modules.visual.cosmetics.target_esp.SoulFlameRenderer::new,
      need.clarity.modules.visual.cosmetics.target_esp.SoulFlameRenderer.SOUL_FLAME_DEFAULT_PRIMARY_COLOR,
      need.clarity.modules.visual.cosmetics.target_esp.SoulFlameRenderer.SOUL_FLAME_DEFAULT_SECONDARY_COLOR
   );

   public final String displayName;
   public final int defaultPrimaryColor;
   public final int defaultSecondaryColor;
   private final Function<TargetEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory;

   private TargetEffectStyle(String displayName, Function<TargetEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory) {
      this(displayName, rendererFactory, 0, 0);
   }

   private TargetEffectStyle(
      String displayName,
      Function<TargetEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory,
      int primaryColor,
      int secondaryColor
   ) {
      this.displayName = displayName;
      this.rendererFactory = rendererFactory;
      this.defaultPrimaryColor = primaryColor;
      this.defaultSecondaryColor = secondaryColor;
   }

   public boolean hasPresetColors() {
      return this.defaultPrimaryColor != 0 || this.defaultSecondaryColor != 0;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer createRenderer(TargetEffectSettings settings) {
      return this.rendererFactory.apply(settings);
   }

   public static TargetEffectStyle findByDisplayName(String displayName) {
      if (displayName == null) {
         return null;
      } else {
         for (TargetEffectStyle style : values()) {
            if (style.displayName.equalsIgnoreCase(displayName)) {
               return style;
            }
         }

         return null;
      }
   }

}
