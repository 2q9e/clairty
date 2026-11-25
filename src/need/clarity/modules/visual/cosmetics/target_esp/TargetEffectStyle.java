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
   SOUL_FLAME("Soul Flame", need.clarity.modules.visual.cosmetics.target_esp.SoulFlameRenderer::new, 11860223, 2788607);

   public static final TargetEffectStyle a = CORNER_BRACKETS;
   public static final TargetEffectStyle b = HEX_SHIELD;
   public static final TargetEffectStyle c = ROTATING_DIAMOND;
   public static final TargetEffectStyle d = CHEVRON_LOCK_ON;
   public static final TargetEffectStyle e = ORBITING_TRIANGLES;
   public static final TargetEffectStyle f = SPINNING_RING;
   public static final TargetEffectStyle g = LIGHT_PILLAR;
   public static final TargetEffectStyle h = HOLOGRAM_SCAN;
   public static final TargetEffectStyle i = SOUL_FLAME;

   public final String j;
   public final int k;
   public final int l;
   private final Function<TargetEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> m;

   private TargetEffectStyle(String var3, Function<TargetEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> var4) {
      this(var3, var4, 0, 0);
   }

   private TargetEffectStyle(String var3, Function<TargetEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> var4, int var5, int var6) {
      this.j = var3;
      this.m = var4;
      this.k = var5;
      this.l = var6;
   }

   public boolean a() {
      boolean var5;
      if (this.k == 0 && this.l == 0) {
         var5 = false;
      } else {
         var5 = true;
      }

      return var5;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer a(TargetEffectSettings var1) {
      return this.m.apply(var1);
   }

   public static TargetEffectStyle a(String var0) {
      if (var0 == null) {
         return null;
      } else {
         for (TargetEffectStyle var6 : values()) {
            if (var6.j.equalsIgnoreCase(var0)) {
               return var6;
            }
         }

         return null;
      }
   }

}
