package need.clarity.modules.visual.cosmetics.hats;

public final class IceCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.262;
   static final double b = 0.286;
   static final double c = 0.06;
   static final double d = 0.06;
   static final int e = 6;
   static final int f = 12;
   static final int g = 8;
   static final double[] h;
   private static final double i = Math.PI * 2;
   private final HatRenderSettings j;

   public IceCrownRenderer() {
      this(HatRenderSettings.a());
   }

   public IceCrownRenderer(HatRenderSettings var1) {
      this.j = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var52;
      if (var1.d) {
         var52 = var1.c;
      } else {
         var52 = 0.0;
      }

      double var23 = var52;
      int var25 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.a, var1.b, 0.6), 0.72);
      int var26 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.55);
      int var27 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.82);
      var1.b();
      double var189 = 0.0;
      double var362;
      if (this.j.i()) {
         var362 = 0.06;
      } else {
         var362 = 0.0;
      }

      double var9 = 0.0;
      var1.a(var189, var362, var9);
      double var13 = 0.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var585 = (var4, var6) -> {
         double var19 = a(var4, var23, 0.0);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var25, var26, 0.25 + 0.6 * var6), 0.45 * var19);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.06, 0.286, 14, var13, var585, false);
      double var551 = 0.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var587 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.4 * a(var3, var23, 0.0));
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.046, 0.066, 0.29, 14, var551, var587, false);

      for (int var28 = 0; var28 < 12; var28++) {
         double var10000 = (Math.PI / 2) + (var28 + 0.5) * (Math.PI * 2) / 12.0;
         double var76 = 0.289;
         double var224 = var10000;
         double var368 = 0.064;
         double[] var31 = HatMeshPrimitives.a(var76, var224, var368);
         HatMeshPrimitives.a(var1, var31[0], var31[1], var31[2], 0.013 + 0.004 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var28 + 5), var27);
      }

      for (byte var611 = 0; var611 < 6; var611 += 1) {
         double var615 = (Math.PI / 2) + var611 * (Math.PI * 2) / 6.0;
         double var619 = h[var611];
         double var621 = Math.cos(var615);
         double var623 = Math.sin(var615);
         double var625 = -var623;
         double var40 = 1.0 + 0.025 * Math.sin(var23 * 1.3 + var611 * 1.1);
         double var180;
         if (var611 == 0) {
            var180 = 0.1;
         } else {
            var180 = 0.16 + 0.34 * (1.0 - var619 / 0.3);
         }

         double[] var44 = HatMeshPrimitives.a(0.27199999999999996, var615, 0.054);
         double[] var154 = new double[3];
         double var327 = var621 * Math.sin(var180);
         var154[0] = var327;
         double var331 = Math.cos(var180);
         var154[1] = var331;
         double var335 = var623 * Math.sin(var180);
         var154[2] = var335;
         a(var1, var44, var154, var619 * var40, 0.034 + 0.05 * var619, var25, var26, var611 / 6.0, var23, var611);
         double var46 = var615 + 0.27;
         double[] var48 = HatMeshPrimitives.a(0.27399999999999997, var46, 0.054);
         double[] var303 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(Math.cos(var46) * 0.55 + var625 * 0.3, 0.82, Math.sin(var46) * 0.55 + var621 * 0.3)
         );
         double var347 = (0.42 * var619 + 0.03) * var40;
         double var481 = 0.02 + 0.03 * var619;
         double var583 = (var611 + 0.4) / 6.0;
         int var610 = var611 + 7;
         a(var1, var48, var303, var347, var481, var25, var26, var583, var23, var610);
         double[] var214 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var44, var154[0] * var619 * var40, var154[1] * var619 * var40 + 0.01, var154[2] * var619 * var40
         );
         double var306;
         if (var611 == 0) {
            var306 = 0.1;
         } else {
            var306 = 0.075;
         }

         int var436 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.85);
         double var499 = HatMeshPrimitives.a(var1, 3.3, var611 * 0.23);
         HatMeshPrimitives.a(var1, var214, var306, var436, var499);
      }

      for (byte var612 = 0; var612 < 8; var612 += 1) {
         double var613 = a(
            var23 * (0.1 + 0.06 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var612 + 71)) + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var612 * 3 + 1)
         );
         double var99 = var612 * (Math.PI * 2) / 8.0;
         double var242 = var23 * 0.4;
         byte var379;
         if (var612 % 2 == 0) {
            var379 = 1;
         } else {
            var379 = -1;
         }

         double var380 = var379;
         double var244 = var242 * var380;
         double var617 = var99 + var244 + 2.0 * var613;
         double var627 = 0.3 + 0.09 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var612 * 5 + 9) + 0.02 * Math.sin(var613 * (Math.PI * 2) * 2.0);
         double var10001 = 0.36 - var613 * 0.4;
         double var36 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var613 * 6.0) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((1.0 - var613) * 6.0);
         double var451 = var10001;
         double[] var203 = HatMeshPrimitives.a(var627, var617, var451);
         double var272 = 0.01;
         int var406 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.9), 0.85 * var36);
         HatMeshPrimitives.a(var1, var203, var272, var406);
      }

      var1.c();
   }

   private static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   private static double a(double var0, double var2, double var4) {
      double var12 = a(var0 - var2 * 0.16 - var4 + 0.5) - 0.5;
      return Math.exp(-(var12 / 0.07) * (var12 / 0.07));
   }

   private static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0,
      double[] var1,
      double[] var2,
      double var3,
      double var5,
      int var7,
      int var8,
      double var9,
      double var11,
      int var13
   ) {
      double[] var34 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2);
      double[] var171;
      if (Math.abs(var34[1]) < 0.9) {
         var171 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0);
      } else {
         var171 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0);
      }

      double[] var36 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var34, var171));
      double[] var37 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var34, var36);
      double var38 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 * 13 + 2) * (Math.PI * 2) / 6.0;
      double[] var40 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var34[0] * var3 * 0.62, var34[1] * var3 * 0.62, var34[2] * var3 * 0.62);
      double[] var41 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var34[0] * var3, var34[1] * var3, var34[2] * var3);
      double var42 = var5 * 0.96;

      for (int var44 = 0; var44 < 6; var44++) {
         double var45 = var38 + var44 * (Math.PI * 2) / 6.0;
         double var47 = var38 + (var44 + 1) * (Math.PI * 2) / 6.0;
         double var49 = (var45 + var47) * 0.5;
         double[] var51 = a(var1, var36, var37, var5, var45);
         double[] var10000 = a(var1, var36, var37, var5, var47);
         double[] var53 = a(var40, var36, var37, var42, var45);
         double[] var54 = a(var40, var36, var37, var42, var47);
         double[] var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0),
            var36[0] * Math.cos(var49) + var37[0] * Math.sin(var49),
            var36[1] * Math.cos(var49) + var37[1] * Math.sin(var49),
            var36[2] * Math.cos(var49) + var37[2] * Math.sin(var49)
         );
         double[] var130 = new double[3];
         double var343 = (var51[0] + var54[0]) / 2.0;
         var130[0] = var343;
         double var350 = (var51[1] + var54[1]) / 2.0;
         var130[1] = var350;
         double var357 = (var51[2] + var54[2]) / 2.0;
         var130[2] = var357;
         double var131 = 0.55;
         double var262 = 0.6;
         double[] var551 = var10001;
         double var414 = var0.a(var130, var551);
         double var264 = var262 * var414;
         double var57 = var131 + var264;
         double var59 = a(var9 + var44 * 0.012, var11, 0.0);
         int var61 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var7, var57), 0.3 * var59);
         int var62 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var8, var57), 0.55 * var59);
         double[] var273 = var10000;
         int var512 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var61, 0.9);
         int var555 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var61, 0.9);
         int var601 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var62, 0.8);
         int var609 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var62, 0.8);
         var0.a(var51, var273, var54, var53, var512, var555, var601, var609);
         double[] var63 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var54, var53), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var41, var53)
         );
         double[] var152 = new double[3];
         double var371 = (var53[0] + var54[0] + var41[0]) / 3.0;
         var152[0] = var371;
         double var380 = (var53[1] + var54[1] + var41[1]) / 3.0;
         var152[1] = var380;
         double var389 = (var53[2] + var54[2] + var41[2]) / 3.0;
         var152[2] = var389;
         double var65 = 0.55 + 0.65 * var0.a(var152, var63);
         double var610 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            0.75 * a(var9 + var44 * 0.012, var11, 0.0)
               + 0.5
                  * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var0.a(var152, var63) - 0.7) / 0.3)
                  * (0.5 + 0.5 * Math.sin(var11 * 2.7 + var13 * 2.1 + var44 * 1.9))
         );
         int var166 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var8, var65);
         double var218 = 0.2;
         double var391 = 0.65;
         double var539 = var610;
         double var393 = var391 * var539;
         double var220 = var218 + var393;
         int var69 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var166, var220);
         var0.a(
            var53,
            var54,
            var41,
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var69, 0.78),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var69, 0.78),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var69, 0.5), 0.5)
         );
      }
   }

   private static double[] a(double[] var0, double[] var1, double[] var2, double var3, double var5) {
      double var21 = Math.cos(var5) * var3;
      double var23 = Math.sin(var5) * var3;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var0[0] + var1[0] * var21 + var2[0] * var23, var0[1] + var1[1] * var21 + var2[1] * var23, var0[2] + var1[2] * var21 + var2[2] * var23
      );
   }

   static {
      double[] var4 = new double[6];
      double var2 = 0.3;
      var4[0] = var2;
      double var10 = 0.2;
      var4[1] = var10;
      double var12 = 0.26;
      var4[2] = var12;
      double var14 = 0.17;
      var4[3] = var14;
      double var16 = 0.26;
      var4[4] = var16;
      double var18 = 0.2;
      var4[5] = var18;
      h = var4;
   }
}
