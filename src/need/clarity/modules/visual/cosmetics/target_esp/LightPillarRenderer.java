package need.clarity.modules.visual.cosmetics.target_esp;

public final class LightPillarRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int a = 28;
   private static final int b = 18;
   private static final int c = 28;
   private static final int d = 24;
   private static final int e = 6;
   private static final int f = 18;
   private static final double g = 1.7;
   private final TargetEffectSettings h;

   public LightPillarRenderer() {
      this(TargetEffectSettings.a());
   }

   public LightPillarRenderer(TargetEffectSettings var1) {
      this.h = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var361;
      if (var1.d) {
         var361 = var1.c;
      } else {
         var361 = 0.0;
      }

      double var31 = var361;
      double var33 = this.h.e();
      double var35 = this.h.f();
      double var358;
      if (var1.a() > 1.0E-6) {
         var358 = var1.a();
      } else {
         var358 = 1.0;
      }

      double var37 = var358;
      double var39 = (Math.PI * 2) * this.h.k();
      double var41 = this.h.b() + 0.16 * var35;
      double var43 = -0.5 * this.h.j() / var358;
      double var10000 = this.h.j() / var358 + 2.6 * var35;
      double var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var33);
      double var453 = 0.12;
      double var726 = 0.88;
      double var11 = var10001;
      double var728 = var726 * var11;
      double var49 = var10000 * (var453 + var728);
      double var51 = var43 + var49;
      double var53 = 0.35 + 0.65 * var33;
      double[] var55 = var1.d();
      boolean var356;
      if (var55 != null && Math.hypot(var55[0], var55[2]) < var41 * 1.05 && var55[1] > var43 - 0.2 && var55[1] < var51) {
         var356 = true;
      } else {
         var356 = false;
      }

      double var354;
      if (var356) {
         var354 = 0.3;
      } else {
         var354 = 1.0;
      }

      double var57 = var354;
      int var59 = var1.a;
      int var60 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.b, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.4), 0.5);
      double var10004 = var41 * 0.86;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var1100 = (var10, var12) -> {
         double var10000x = 0.68 + 0.32 * Math.sin((var10 * 7.0 + var39 * 0.6) * (Math.PI * 2));
         double var29 = 0.86 + 0.14 * Math.sin(var12 * 16.0 - var31 * 3.0);
         double var41x = 0.36 * Math.pow(1.0 - var12, 1.5);
         double var70x = var10000x;
         var10000x = var41x * var70x * var29 + 0.04 * (1.0 - var12);
         int var50 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var59, var60, Math.pow(var12, 0.8));
         double var56 = var10000x * var53 * var57;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var50, var56);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var43, var51, var41, var10004, 28, var1100, false, false);
      double var10002 = var51 * 0.94 + var43 * 0.06;
      double var10003 = var41 * 0.52;
      var10004 = var41 * 0.4;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var1103 = (var8, var10) -> {
         double var10000x = 0.72 + 0.28 * Math.sin((var8 * 5.0 - var39 * 0.9) * (Math.PI * 2));
         double var33x = 0.5 * Math.pow(1.0 - var10, 1.2);
         double var57x = var10000x;
         var10000x = var33x * var57x;
         int var39x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var59, var60, var10), 0.25);
         double var47 = var10000x * var53 * var57;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var39x, var47);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var43, var10002, var10003, var10004, 18, var1103, false, false);
      var10000 = 0.028 * var35;
      double[] var378 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var43, 0.0);
      double[] var484 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var51 * 0.93 + var43 * 0.07, 0.0);
      double var666 = var10000;
      int var855 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var59, 0.7);
      double var923 = 0.85 * var53;
      double var1080;
      if (var356) {
         var1080 = 0.4;
      } else {
         var1080 = 1.0;
      }

      double var925 = var923 * var1080;
      int var856 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var855, var925);
      int var929 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var60, 0.5), 0.0);
      TargetEffectMath.a(var1, var378, var484, var666, var856, var929, false);
      double var63 = 0.9 * this.h.d();

      for (int var65 = 0; var65 < 6; var65++) {
         double var66 = var39 * 0.45 + (Math.PI * 2) * var65 / 6.0;
         double var70 = var66 + var63;
         double var1136 = 0.05 * var35 / Math.max(var41, 0.2);
         double var1142 = var41 * 0.8;
         double var1148 = var43 + var49 * 0.82;
         int var1153 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var59, 0.35), 0.3 * var53 * var57);
         int var81 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var60, 0.0);
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var41 * 0.98 * Math.cos(var66 - var1136), var43, var41 * 0.98 * Math.sin(var66 - var1136)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var41 * 0.98 * Math.cos(var66 + var1136), var43, var41 * 0.98 * Math.sin(var66 + var1136)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1142 * Math.cos(var70 + var1136), var1148, var1142 * Math.sin(var70 + var1136)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1142 * Math.cos(var70 - var1136), var1148, var1142 * Math.sin(var70 - var1136)),
            var1153,
            var1153,
            var81,
            var81
         );
      }

      double var1128 = 0.02 / var358;
      double var185;
      if (var1.d) {
         var185 = 0.85 + 0.15 * Math.sin(var31 * 2.6);
      } else {
         var185 = 1.0;
      }

      double var382 = var43 + var1128;
      double var672 = var41 * 1.05;
      double var1004 = var185;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var931 = (var5, var7) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var59, 0.25 * (1.0 - var7)), 0.62 * Math.pow(1.0 - var7, 1.1) * var1004 * var53
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var382, var672, 24, var931);

      for (int var72 = 0; var72 < 2; var72++) {
         double var198;
         if (var1.d) {
            var198 = TargetEffectMath.a(var31 / 1.7 + 0.5 * var72);
         } else {
            var198 = 0.25 + 0.5 * var72;
         }

         double var75 = var41 * (0.7 + 1.5 * var198);
         double var77 = 0.07 * var35 * (1.0 - 0.5 * var198);
         var10000 = 0.6 * Math.pow(1.0 - var198, 1.6) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var198 * 8.0) * var53;
         int var219 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var59, 0.3);
         double var387 = var10000;
         int var1158 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var219, var387);
         double var391 = var43 + var1128 * 1.5;
         double var680 = var75 - var77;
         double var866 = var75 + var77;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var1046 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            var1158, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1158) / 255.0 * (1.0 - Math.abs(2.0 * var3 - 1.0) * 0.7)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var391, var680, var866, 28, var1046);
      }

      for (byte var1130 = 0; var1130 < 2; var1130 += 1) {
         double var365;
         if (var1.d) {
            var365 = TargetEffectMath.a(var31 / 3.4 + 0.5 * var1130);
         } else {
            var365 = 0.3 + 0.4 * var1130;
         }

         var10000 = var43 + var49 * var365;
         var10001 = 0.55 * Math.sin(var365 * Math.PI) * (1.0 - var365) * var53 * var57;
         int var317 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var59, var60, var365), 0.45);
         double var412 = var10001;
         int var1152 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var317, var412);
         double var414 = var10000;
         double var703 = var41 * 1.01 - 0.04 * var35;
         double var892 = var41 * 1.01;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var1064 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            var1152, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1152) / 255.0 * (0.25 + 0.75 * var3)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var414, var703, var892, 28, var1064);
      }

      for (byte var1131 = 0; var1131 < 18; var1131 += 1) {
         double var363;
         if (var1.d) {
            var363 = TargetEffectMath.a(
               var31 * (0.2 + 0.28 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1131 + 40)) + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1131 + 80)
            );
         } else {
            var363 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1131 + 80);
         }

         double var1138 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1131) + var39 * 0.3 + var363 * 1.5;
         double var1144 = var41 * (0.2 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1131 + 20));
         double var1150 = var1144 * Math.cos(var1138);
         double var1154 = var1144 * Math.sin(var1138);
         double var83 = var43 + 0.05 + var363 * var49 * 0.92;
         double var85 = 0.028 * var35 * (1.0 - 0.45 * var363) * (0.7 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1131 + 60));
         double var87 = Math.sin(var363 * Math.PI) * 0.85 * var53 * TargetEffectMath.a(var55, var1150, var83, var1154, var37);
         if (!(var87 < 0.02)) {
            int var89 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var59, var60, var363), 0.55), var87
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150 - var85, var83, var1154),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150, var83 + var85 * 1.6, var1154),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150 + var85, var83, var1154),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150, var83 - var85 * 1.6, var1154),
               var89
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150, var83, var1154 - var85),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150, var83 + var85 * 1.6, var1154),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150, var83, var1154 + var85),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1150, var83 - var85 * 1.6, var1154),
               var89
            );
         }
      }
   }
}
