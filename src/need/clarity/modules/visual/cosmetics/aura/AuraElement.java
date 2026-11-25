package need.clarity.modules.visual.cosmetics.aura;

import java.util.function.Function;

public enum AuraElement {
   FLAME("Flame", 16761395, 16726802, need.clarity.modules.visual.cosmetics.aura.AuraFlameRenderer::new),
   FROST("Frost", 12907007, 4033791, need.clarity.modules.visual.cosmetics.aura.AuraFrostRenderer::new),
   VOID("Void", 13073919, 3805050, need.clarity.modules.visual.cosmetics.aura.AuraVoidRenderer::new),
   SAKURA("Sakura", 16763103, 16735902, need.clarity.modules.visual.cosmetics.aura.AuraSakuraRenderer::new),
   STORM("Storm", 13624319, 5661583, need.clarity.modules.visual.cosmetics.aura.AuraStormRenderer::new);

   public static final AuraElement a = FLAME;
   public static final AuraElement b = FROST;
   public static final AuraElement c = VOID;
   public static final AuraElement d = SAKURA;
   public static final AuraElement e = STORM;

   public final String f;
   public final int g;
   public final int h;
   private final Function<AuraElementSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> i;

   private AuraElement(String var3, int var4, int var5, Function<AuraElementSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> var6) {
      this.f = var3;
      this.g = var4;
      this.h = var5;
      this.i = var6;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer a(AuraElementSettings var1) {
      return this.i.apply(var1);
   }

   public static AuraElement a(String var0) {
      for (AuraElement var6 : values()) {
         if (var6.f.equalsIgnoreCase(var0)) {
            return var6;
         }
      }

      return a;
   }

}
