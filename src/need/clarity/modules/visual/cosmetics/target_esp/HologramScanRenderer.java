package need.clarity.modules.visual.cosmetics.target_esp;

public final class HologramScanRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = 0.6;
   private final TargetEffectSettings b;

   public HologramScanRenderer() {
      this(TargetEffectSettings.a());
   }

   public HologramScanRenderer(TargetEffectSettings var1) {
      this.b = var1;
   }

   static double a(double var0) {
      double var10000 = TargetEffectMath.a(var0 * 0.6);
      double var18 = 1.0;
      double var26 = 2.0;
      double var6 = var10000;
      double var32 = Math.abs(var26 * var6 - 1.0);
      double var12 = var18 - var32;
      return 0.5 - 0.5 * Math.cos(Math.PI * var12);
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var309;
      if (var1.d) {
         var309 = var1.c;
      } else {
         var309 = 0.0;
      }

      double var25 = this.b.e();
      double var27 = this.b.f();
      double var305;
      if (var1.a() > 1.0E-6) {
         var305 = var1.a();
      } else {
         var305 = 1.0;
      }

      double var29 = var305;
      double var31 = this.b.c();
      double var33 = 2.0 * var31;
      double var35 = this.b.b() * (0.55 + 0.45 * var25);
      double var37 = 0.3 + 0.7 * var25;
      if (var1.d) {
         var37 *= 0.94 + 0.06 * Math.sin(var309 * 31.0);
         if (TargetEffectMath.a(var309 * 0.29 + 0.13) < 0.025) {
            var37 *= 0.55;
         }
      }

      double var10000 = a(this.b.k());
      double var145 = -var31;
      double var664 = var10000;
      double var440 = var33 * var664;
      double var41 = var145 + var440;
      double var160;
      if (TargetEffectMath.a(this.b.k() * 0.6) < 0.5) {
         var160 = 1.0;
      } else {
         var160 = -1.0;
      }

      double var448 = this.b.d();
      var10000 = var160 * var448;
      int var47 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.55);
      double[] var48 = var1.d();
      double var450 = 0.006;
      double var51 = var35 + var450;
      double[][] var176 = new double[4][];
      double[] var554 = new double[]{var51, var51};
      var176[0] = var554;
      double[] var556 = new double[2];
      double var843 = -var51;
      var556[0] = var843;
      var556[1] = var51;
      var176[1] = var556;
      double[] var558 = new double[2];
      double var849 = -var51;
      var558[0] = var849;
      double var853 = -var51;
      var558[1] = var853;
      var176[2] = var558;
      double[] var560 = new double[]{var51, 0.0};
      double var859 = -var51;
      var560[1] = var859;
      var176[3] = var560;
      double[][] var53 = var176;
      double var54 = 0.02 * var27;
      double var56 = 0.085 * var27;
      double var58 = 0.3 * var33;
      double var60 = -var10000;

      for (int var62 = 0; var62 < 4; var62++) {
         double[] var63 = var53[var62];
         double[] var64 = var53[var62 + 1 & 3];
         double var65 = TargetEffectMath.a(var48, (var63[0] + var64[0]) * 0.5, var41, (var63[1] + var64[1]) * 0.5, var29);
         int var1054 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.5), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var47, 0.35), 0.8
            ),
            0.95 * var37 * var65
         );
         double[] var336 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var41 - var54, var63[1]);
         double[] var473 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var41 - var54, var64[1]);
         double[] var580 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var41 + var54, var64[1]);
         double[] var675 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var41 + var54, var63[1]);
         int var771 = var1054;
         var1.a(var336, var473, var580, var675, var771);
         int var70 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var47, 0.0);
         int var71 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var47, 0.45 * var37 * var65);
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var41 + var54, var63[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var41 + var54, var64[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var41 + var56, var64[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var41 + var56, var63[1]),
            var71,
            var71,
            var70,
            var70
         );
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var41 - var54, var63[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var41 - var54, var64[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var41 - var56, var64[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var41 - var56, var63[1]),
            var71,
            var71,
            var70,
            var70
         );
         double var72 = a(var41 + var60 * var58, var31);
         double var75 = var41 + var60 * var54;
         if (Math.abs(var72 - var75) > 1.0E-4) {
            var10000 = Math.min(1.0, Math.abs(var72 - var75) / var58);
            int var79 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var47, 0.26 * var37 * var65);
            double var359 = 0.26;
            double var607 = 1.0;
            double var794 = var10000;
            double var609 = var607 - var794;
            double var365 = var359 * var609 * var37 * var65;
            int var80 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var47, var365);
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var75, var63[1]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var75, var64[1]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64[0], var72, var64[1]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0], var72, var63[1]),
               var79,
               var79,
               var80,
               var80
            );
         }
      }

      int var1034 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var47, 0.05 * var37);
      int var1035 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var47, 0.17 * var37);
      double[] var1036 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var41, 0.0);

      for (byte var1037 = 0; var1037 < 4; var1037 += 1) {
         double[] var1039 = var53[var1037];
         double[] var1040 = var53[var1037 + 1 & 3];
         var1.a(
            var1036,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1039[0], var41, var1039[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1040[0], var41, var1040[1]),
            var1034,
            var1035,
            var1035
         );
      }

      int var1038 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var47, 0.2), 0.34 * var37);
      double var67 = 0.006 * var27;

      for (byte var1041 = 0; var1041 < 5; var1041 += 1) {
         double var1044 = -var35 + 2.0 * var35 * var1041 / 4.0;
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1044 - var67, var41, -var35),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1044 + var67, var41, -var35),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1044 + var67, var41, var35),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1044 - var67, var41, var35),
            var1038
         );
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var35, var41, var1044 - var67),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var35, var41, var1044 - var67),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var35, var41, var1044 + var67),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var35, var41, var1044 + var67),
            var1038
         );
      }

      double var1042 = 0.1 * var27;
      int var1046 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var47, 0.3), 0.9 * var37);

      for (int var74 = 0; var74 < 4; var74++) {
         double var290;
         if (var53[var74][0] > 0.0) {
            var290 = 1.0;
         } else {
            var290 = -1.0;
         }

         double var307;
         if (var53[var74][1] > 0.0) {
            var307 = 1.0;
         } else {
            var307 = -1.0;
         }

         double var1051 = var290 * var51;
         double var81 = var307 * var51;
         double var83 = 0.012 * var27;
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1051, var41, var81),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1051 + var290 * var1042, var41, var81),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1051 + var290 * var1042, var41, var81 + var307 * var83 * 2.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1051, var41, var81 + var307 * var83 * 2.0),
            var1046
         );
      }
   }

   private static double a(double var0, double var2) {
      double var12;
      if (var0 < -var2) {
         var12 = -var2;
      } else if (var0 > var2) {
         var12 = var2;
      } else {
         var12 = var0;
      }

      return var12;
   }
}
