package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;

public class ThemeTextures extends ModuleBase {
   private float a = -1.0F;
   private int b = Integer.MIN_VALUE;
   private long c = 0L;

   public ThemeTextures() {
      super("Theme Textures", "Visual");
      this.e();
   }

   private float a() {
      return this.getSetting("Strength", 0.6F);
   }

   private String b() {
      return this.getSetting("Color Mode", "Theme");
   }

   private boolean c() {
      boolean var4;
      if (!"Custom".equalsIgnoreCase(this.b())) {
         var4 = true;
      } else {
         var4 = false;
      }

      return var4;
   }

   private int d() {
      int var7;
      if (this.c()) {
         var7 = ThemeColors.getAccentRgb();
      } else {
         var7 = ThemeColors.parseHexRgb(this.getSetting("Color", "#7AA2F7"), 8037111);
      }

      return var7;
   }

   private void e() {
      int var5 = this.d();
      need.clarity.util.ThemeTextures.set(this.isEnabled(), this.a(), this.c(), var5);
      this.a = this.a();
      this.b = var5;
   }

   @Override
   public void onEnable() {
      this.e();
      need.clarity.util.ThemeTextures.reload();
   }

   @Override
   public void onDisable() {
      this.e();
      need.clarity.util.ThemeTextures.reload();
   }

   @Override
   public void onTick() {
      boolean var25;
      if (!(Math.abs(this.a() - this.a) > 0.001F) && this.d() == this.b) {
         var25 = false;
      } else {
         var25 = true;
      }

      if (var25) {
         this.e();
         this.c = System.currentTimeMillis();
      }

      if (this.c != 0L && System.currentTimeMillis() - this.c > 400L) {
         this.c = 0L;
         need.clarity.util.ThemeTextures.reload();
      }
   }
}
