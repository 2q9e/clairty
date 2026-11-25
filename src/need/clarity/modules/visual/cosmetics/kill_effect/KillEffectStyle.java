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

   private KillEffectStyle(String var3, Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> var4) {
      this(var3, var4, 0, 0);
   }

   private KillEffectStyle(String var3, Function<KillEffectSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> var4, int var5, int var6) {
      this.g = var3;
      this.j = var4;
      this.h = var5;
      this.i = var6;
   }

   public boolean a() {
      boolean var5;
      if (this.h == 0 && this.i == 0) {
         var5 = false;
      } else {
         var5 = true;
      }

      return var5;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer a(KillEffectSettings var1) {
      return this.j.apply(var1);
   }

   public static KillEffectStyle a(String var0) {
      if (var0 == null) {
         return null;
      } else {
         for (KillEffectStyle var6 : values()) {
            if (var6.g.equalsIgnoreCase(var0)) {
               return var6;
            }
         }

         return null;
      }
   }

}
