package need.clarity.modules.visual.cosmetics.target_esp;

public final class HexShieldRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 92;
   private static final double b = Math.sqrt(3.0);
   private static final double c = 0.12;
   private static final double d = 0.3;
   private static final double e = 0.011;
   private static final int f = 12;
   private final TargetEffectSettings g;

   public HexShieldRenderer() {
      this(TargetEffectSettings.a());
   }

   public HexShieldRenderer(TargetEffectSettings var1) {
      this.g = var1;
   }

   static TargetEffectGrid a(double var0, double var2) {
      double var16 = (Math.PI * 2) * var0;
      double var18 = Math.max(0.26, Math.sqrt(var16 * var2 / 79.672));

      for (int var20 = 0; var20 < 60; var20++) {
         int var83 = (int)Math.round(var16 / var18 / 2.0);
         int var56 = 2 * var83;
         int var21 = Math.max(8, var56);
         double var22 = var16 / var21;
         double var10000 = var22 / b;
         double var92 = 1.5;
         double var12 = var10000;
         double var94 = var92 * var12;
         int var63 = (int)Math.ceil(var2 / var94);
         int var26 = Math.max(3, var63);
         if (var21 * var26 <= 96) {
            return new TargetEffectGrid(var21, var26, var22);
         }

         var18 *= 1.06;
      }

      double var101 = var16 / 8.0;
      return new TargetEffectGrid(8, 3, var101);
   }

   private static double a(double var0) {
      double var8 = Math.min(1.0, Math.abs(var0));
      return 1.0 - 0.3 * var8 * var8 * var8;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      if (!var1.d) {
         double var10000 = 0.0;
      }

      double var21 = this.g.e();
      double var23 = this.g.b() + 0.3;
      double var25 = this.g.c() + 0.15;
      TargetEffectGrid var27 = a(var23, var25 * 2.0);
      int var28 = var27.d();
      int var29 = var27.e();
      double var30 = var27.f();
      double var32 = var30 / b;
      double var34 = 2.0 * var25 / var29;
      double var36 = var34 / (1.5 * var32);
      TargetEffectContext var96 = new TargetEffectContext(var1, var23, var25, var21);
      TargetEffectContext var38 = var96;
      var1.b();
      var1.a(0.78 + 0.22 * var21);
      var1.b((Math.PI * 2) * this.g.k() * 0.35);
      double[] var39 = new double[6];
      double[] var40 = new double[6];

      for (int var41 = 0; var41 < 6; var41++) {
         double var447 = (Math.PI / 2) + var41 * Math.PI / 3.0;
         var39[var41] = var32 * Math.cos(var447);
         var40[var41] = var32 * Math.sin(var447) * var36;
      }

      for (byte var446 = 0; var446 < var29; var446 += 1) {
         double var42 = -var25 + (var446 + 0.5) * var34;

         for (int var44 = 0; var44 < var28; var44++) {
            double var45 = (var44 + 0.5 * (var446 & 1)) * var30;
            int var47 = var446 * var28 + var44;
            double[][] var48 = new double[6][];
            double[][] var49 = new double[6][];

            for (int var50 = 0; var50 < 6; var50++) {
               var48[var50] = a(var38, var45 + var39[var50], var42 + var40[var50], var23, var25, 1.004);
               var49[var50] = a(var38, var45 + var39[var50] * 0.88, var42 + var40[var50] * 0.88, var23, var25, 1.0);
            }

            double[] var449 = a(var38, var45, var42, var23, var25, 1.0);
            TargetEffectVertex var51 = var38.a(var449, var47);
            int[] var52 = new int[6];

            for (int var53 = 0; var53 < 6; var53++) {
               var52[var53] = var38.a(var38.a(var49[var53], var47), var51);
            }

            var1.a(var49[0], var49[1], var49[2], var49[3], var52[0], var52[1], var52[2], var52[3]);
            var1.a(var49[3], var49[4], var49[5], var49[0], var52[3], var52[4], var52[5], var52[0]);
            this.a(var1, var38, var48[0], var48[1]);
            this.a(var1, var38, var48[5], var48[0]);
            this.a(var1, var38, var48[4], var48[5]);
            if (var446 == 0) {
               this.a(var1, var38, var48[2], var48[3]);
               this.a(var1, var38, var48[3], var48[4]);
            }
         }
      }

      this.a(var1, var38, var25, var23);
      this.a(var1, var38, -var25, var23);
      var1.c();
   }

   private static double[] a(TargetEffectContext var0, double var1, double var3, double var5, double var7, double var9) {
      double var19 = Math.max(-var7, Math.min(var7, var3));
      double var21 = var1 / var5;
      double var23 = var5 * a(var19 / var7) * var9;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var23 * Math.cos(var21), var19, var23 * Math.sin(var21));
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, TargetEffectContext var2, double[] var3, double[] var4) {
      double[] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var3[0] + var4[0]) * 0.5, 0.0, (var3[2] + var4[2]) * 0.5);
      double[] var17 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var4, var3);
      double[] var18 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var10000), var17);
      double var19 = Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var18, var18));
      if (!(var19 < 1.0E-9)) {
         double var21 = 0.011 / var19;
         double[] var53 = new double[3];
         double var95 = var18[0] * var21;
         var53[0] = var95;
         double var100 = var18[1] * var21;
         var53[1] = var100;
         double var105 = var18[2] * var21;
         var53[2] = var105;
         TargetEffectVertex var107 = var2.a(var3, -1);
         TargetEffectVertex var25 = var2.a(var4, -1);
         TargetEffectVertex var68 = var107;
         int var26 = var2.a(var68);
         int var27 = var2.a(var25);
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3, var53[0], var53[1], var53[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3, -var53[0], -var53[1], -var53[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var4, -var53[0], -var53[1], -var53[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var4, var53[0], var53[1], var53[2]),
            var26,
            var26,
            var27,
            var27
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, TargetEffectContext var2, double var3, double var5) {
      double var23 = var5 * a(1.0) * 1.004;
      double[] var25 = null;
      TargetEffectVertex var65 = var2.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var3, 0.0), -1);
      int var27 = var2.a(var65, true);

      for (int var28 = 0; var28 <= 12; var28++) {
         double var29 = (Math.PI * 2) * var28 / 12.0;
         double[] var31 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var23 * Math.cos(var29), var3, var23 * Math.sin(var29));
         if (var25 != null) {
            TargetEffectVertex var10000 = var2.a(var31, -1);
            TargetEffectVertex var33 = var2.a(var25, -1);
            double[] var71 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var3, 0.0);
            int var105 = var2.a(var33, false);
            TargetEffectVertex var111 = var10000;
            int var110 = var2.a(var111, false);
            var1.a(var71, var25, var31, var27, var105, var110);
            this.a(var1, var2, var25, var31);
         }

         var25 = var31;
      }
   }
}
