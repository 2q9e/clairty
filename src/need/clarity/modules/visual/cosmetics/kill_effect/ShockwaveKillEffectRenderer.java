package need.clarity.modules.visual.cosmetics.kill_effect;

public final class ShockwaveKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int a = 16;
   private static final int b = 12;
   private static final int c = 24;
   private final KillEffectSettings d;

   public static int a(int var0) {
      int var11 = Math.min(128, var0);
      int var12 = Math.max(12, var11);
      return 4 * var12 + 24 + 16 + 36;
   }

   public ShockwaveKillEffectRenderer() {
      this(KillEffectSettings.a());
   }

   public ShockwaveKillEffectRenderer(KillEffectSettings var1) {
      this.d = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var29 = this.d.b();
      double var31 = this.d.h();
      int var33 = this.d.k();
      double var34 = this.d.j();
      KillEffectGroundFunction var36 = this.d.m();
      double var10000 = Math.PI * 2;
      var10000 = 0.03;
      double var41 = KillEffectGeometry.a(var34 / 5.0, 0.6, 3.0);
      double var43 = var34 * (1.0 - Math.pow(1.0 - var29, 2.2));
      double var45 = Math.pow(1.0 - var29, 1.15) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var29 / 0.03);
      int var47 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.55);
      int var48 = var1.a;
      int var49 = var1.b;
      double var50 = (0.07 + 0.1 * (1.0 - var29)) * var41;
      double var52 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.d.l() * 977 + 3) * (Math.PI * 2);
      if (!(var45 < 0.004) || !(var29 > 0.5)) {
         this.a(var1, var36, var29, var41, var43, var47, var48);
         if (!(var43 <= 0.04)) {
            var10000 = Math.min(var43, (0.9 + 0.7 * var41) * (0.45 + 0.55 * (1.0 - var29)));
            double var209 = 0.03;
            double var290 = var10000;
            double var262 = var43 - var290;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var337 = (var6, var8) -> {
               double var10000x = 0.88 + 0.12 * Math.sin(var6 * (Math.PI * 2) * 9.0 + var31 * 18.0);
               int var30 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var49, var48, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var8));
               double var36x = 0.6 * var45 * Math.pow(var8, 1.6);
               double var50x = var10000x;
               double var38 = var36x * var50x;
               return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var30, var38);
            };
            KillEffectGeometry.a(var1, var36, var209, var262, var43, var33, var337);
            double var56 = var43 * 0.66;
            if (var56 > 0.15) {
               double var58 = var50 * 0.9;
               var10000 = 0.5 * var45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var29 / 0.14);
               double var225 = 0.04;
               double var268 = Math.max(0.0, var56 - var58);
               double var300 = var56 + var58 * 0.5;
               double var352 = var10000;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler var339 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var49, 0.25), var352 * Math.max(0.0, 1.0 - Math.abs(2.0 * var5 - 1.0))
               );
               KillEffectGeometry.a(var1, var36, var225, var268, var300, var33, var339);
            }

            KillEffectGeometry.a(var1, var36, 0.05, Math.max(0.0, var43 - var50 * 1.6), var43 + var50 * 0.4, var33, (var4, var6) -> {
               double var10000x = Math.pow(Math.max(0.0, 1.0 - Math.abs(var6 - 0.75) / 0.75), 1.1);
               int var26 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var48, var47, Math.min(1.0, var6 * 1.2));
               double var30 = 0.95 * var45;
               double var42 = var10000x;
               double var32 = var30 * var42;
               return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var26, var32);
            });
            this.a(var1, var36, var29, var31, var41, var43, var34, var33, var45, var48, var47);
            if (var43 > 0.3) {
               this.a(var1, var36, var29, var41, var43, var52, var45, var47, var48);
               this.a(var1, var36, var29, var41, var43, var45, var47, var48);
            }
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, int var9, int var10) {
      if (!(var3 >= 0.22)) {
         double var10000 = var3 / 0.22;
         double var25 = 0.5 * var5 + Math.max(var7, 0.3) * 0.35;
         double var40 = 0.7;
         double var55 = 1.0;
         double var65 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var10000);
         double var57 = var55 - var65;
         double var27 = var40 * var57;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var69 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var9, var10, var6), var27 * Math.pow(1.0 - var6, 1.3)
         );
         KillEffectGeometry.a(var1, var2, 0.06, var25, 24, var69);
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      KillEffectGroundFunction var2,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      int var13,
      double var14,
      int var16,
      int var17
   ) {
      double var35 = (0.3 + 0.16 * Math.min(var11, 12.0)) * Math.pow(1.0 - var3, 0.9);
      if (!(var35 < 0.02)) {
         double[] var37 = var1.d();
         double var139;
         if (var1.a() > 1.0E-6) {
            var139 = var1.a();
         } else {
            var139 = 1.0;
         }

         double var38 = var139;
         double[][] var40 = new double[var13 + 1][];
         double[][] var41 = new double[var13 + 1][];
         double[] var42 = new double[var13 + 1];
         double[] var43 = new double[var13 + 1];

         for (int var44 = 0; var44 <= var13; var44++) {
            double var45 = (double)(var44 % var13) / var13 * (Math.PI * 2);
            double var10000 = 0.85 + 0.15 * Math.sin(var45 * 7.0 + var5 * 10.0);
            double var52 = var9 * Math.cos(var45);
            double var55 = var9 * Math.sin(var45);
            double var57 = var2.at(var52, var55) + 0.03;
            double var59 = var9 + 0.12 * var35;
            var40[var44] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var52, var57, var55);
            double var208 = var59 * Math.cos(var45);
            double var312 = var10000;
            double var293 = var35 * var312;
            double var263 = var57 + var293;
            double var297 = var59 * Math.sin(var45);
            double[] var210 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var208, var263, var297);
            var41[var44] = var210;
            var42[var44] = KillEffectGeometry.a(var37, var40[var44][0], var40[var44][1], var40[var44][2], var38);
            var43[var44] = KillEffectGeometry.a(var37, var41[var44][0], var41[var44][1], var41[var44][2], var38);
         }

         for (byte var325 = 0; var325 < var13; var325 += 1) {
            int var326 = var325 + 1;
            double var47 = 0.5 * var14;
            int var329 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var16, var47 * var42[var325]);
            int var327 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var16, var47 * var42[var326]);
            int var54 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var17, 0.0);
            int var328 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var17, 0.0);
            double[] var167 = var40[var325];
            double[] var221 = var40[var326];
            double[] var238 = var41[var326];
            double[] var273 = var41[var325];
            int var282 = var329;
            var1.a(var167, var221, var238, var273, var282, var327, var328, var54);
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, double var9, double var11, int var13, int var14) {
      for (int var30 = 0; var30 < 16; var30++) {
         int var31 = this.d.l() * 131 + var30 * 7;
         double var32 = var9 + (Math.PI * 2) * (var30 + 0.7 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var31 + 1) - 0.5)) / 16.0;
         double var10000 = Math.min(var7 * 0.9, var5 * (0.5 + 1.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var31 + 2)) * (0.35 + 0.65 * (1.0 - var3)));
         double var36 = 0.05 * var5 * (0.7 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var31 + 3));
         double var146 = var10000;
         double var38 = var7 - var146;
         double var40 = var7 + 0.05 * var5;
         double var42 = Math.cos(var32);
         double var44 = Math.sin(var32);
         double var46 = -var44;
         double[] var235 = KillEffectGeometry.a(var2, 0.045, var38 * var42 + var46 * var36, var38 * var44 + var42 * var36);
         double[] var51 = KillEffectGeometry.a(var2, 0.045, var38 * var42 - var46 * var36, var38 * var44 - var42 * var36);
         double[] var52 = KillEffectGeometry.a(var2, 0.045, var40 * var42, var40 * var44);
         int var53 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var14, 0.0);
         int var54 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var13, 0.85 * var11);
         double[] var125 = var235;
         var1.a(var125, var51, var52, var53, var53, var54);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, double var9, int var11, int var12) {
      double var27 = 1.0 - Math.pow(1.0 - var3, 2.0);
      double var29 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.d.l() * 313 + 9) * (Math.PI * 2);

      for (int var31 = 0; var31 < 12; var31++) {
         int var32 = this.d.l() * 313 + var31 * 11;
         double var33 = var29 + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 1);
         double var35 = var7 * (0.55 + 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 2));
         double var37 = var35 * Math.cos(var33);
         double var39 = var35 * Math.sin(var33);
         double var10000 = (0.15 + 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 3)) * var5 * var27 * (1.0 - 0.5 * var3);
         double var94 = var2.at(var37, var39) + 0.03;
         double var154 = var10000;
         double var43 = var94 + var154;
         var10000 = 0.16 * var5 * (1.0 - var3) + 0.05;
         double[] var116 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37, var43, var39);
         double var208 = var10000;
         double var195 = var43 + var208;
         double[] var166 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37, var195, var39);
         double var171 = 0.022 * var5;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var213 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var11, var12, var6), 0.9 * var9 * (1.0 - 0.7 * var6)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var116, var166, var171, 3, var213);
      }
   }
}
