package need.clarity.modules.visual.cosmetics.aura;

public final class AuraParticleOrbitRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 12;
   static final int b = 4;
   private static final int[] c;
   private static final int[] d;
   private static final int[] e;
   private static final double f = 0.095;
   private static final double g = 0.022;
   private static final double h = 0.006;
   private static final double i = 0.85;
   private final AuraParticleSettings j;

   public AuraParticleOrbitRenderer() {
      this(AuraParticleSettings.a());
   }

   public AuraParticleOrbitRenderer(AuraParticleSettings var1) {
      this.j = var1;
   }

   public static int a(int var0) {
      int var9 = c[var0] + d[var0] * e[var0];
      return 2 * var9 + 4;
   }

   public static int a(AuraParticleSettings var0) {
      return var0.c() * a(var0.b());
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      int var10 = this.j.c();
      int var11 = this.j.b();
      double[] var12 = var1.d();
      double var13 = Math.max(2.0, Math.min(60.0, this.j.h()));

      for (int var15 = 0; var15 < var10; var15++) {
         int var16;
         double var17;
         if (var1.d) {
            double var19 = var1.c * var13 + var15 * 0.377;
            double var23 = Math.floor(var19);
            var16 = (int)(var23 % 1.0E9);
            var17 = var19 - var23;
         } else {
            var16 = var15;
            var17 = 0.16;
         }

         int var106 = var16 * 7919 + var15 * 104729 + 17;
         double var21 = a(var17, var106, var1.d);
         if (!(var21 < 0.04)) {
            this.a(var1, var12, var11, var106, var21);
         }
      }
   }

   private static double a(double var0, int var2, boolean var3) {
      if (!var3) {
         return 1.0;
      } else if (a(var2, 7) > 0.85) {
         return 0.0;
      } else {
         double var53;
         if (var0 < 0.15) {
            var53 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0 / 0.15);
         } else {
            var53 = Math.pow(1.0 - (var0 - 0.15) / 0.85, 1.2);
         }

         double var14 = var53;
         if (a(var2, 6) < 0.35 && var0 > 0.5 && var0 < 0.72) {
            var14 = Math.max(var53, 0.75 * Math.sin(Math.PI * (var0 - 0.5) / 0.22));
         }

         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var14);
      }
   }

   private static double a(int var0, int var1) {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var0 * 16 + var1);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, int var3, int var4, double var5) {
      int var22 = c[var3];
      boolean var326;
      if (a(var4, 0) < 0.5) {
         var326 = true;
      } else {
         var326 = false;
      }

      boolean var23 = var326;
      double var24 = this.j.g();
      double var26 = (Math.PI * 2) * a(var4, 1);
      double var28 = Math.asin((2.0 * a(var4, 2) - 1.0) * 0.9);
      double[] var98 = new double[3];
      double var587 = Math.cos(var28) * Math.sin(var26);
      var98[0] = var587;
      double var591 = Math.sin(var28);
      var98[1] = var591;
      double var597 = Math.cos(var28) * Math.cos(var26);
      var98[2] = var597;
      double[] var30 = var98;
      double[][] var31 = new double[var22 + 1][];
      double var1240;
      if (var326) {
         double var1243 = var24 * (0.86 + 0.12 * a(var4, 4));
         double var1246 = Math.toRadians(55.0 + 55.0 * a(var4, 5));
         double var1249 = (Math.PI * 2) * a(var4, 3);
         double[] var1254 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0), var98)
         );
         double[] var1256 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var98, var1254);
         double[] var285 = new double[3];
         double var652 = Math.cos(var1249) * var1254[0] + Math.sin(var1249) * var1256[0];
         var285[0] = var652;
         double var660 = Math.cos(var1249) * var1254[1] + Math.sin(var1249) * var1256[1];
         var285[1] = var660;
         double var668 = Math.cos(var1249) * var1254[2] + Math.sin(var1249) * var1256[2];
         var285[2] = var668;
         double[] var287 = new double[3];
         double var676 = Math.cos(var1246) * var98[0] + Math.sin(var1246) * var285[0];
         var287[0] = var676;
         double var684 = Math.cos(var1246) * var98[1] + Math.sin(var1246) * var285[1];
         var287[1] = var684;
         double var692 = Math.cos(var1246) * var98[2] + Math.sin(var1246) * var285[2];
         var287[2] = var692;
         double[] var1260 = var287;
         double var1262 = Math.sin(var1246);

         for (byte var1264 = 0; var1264 <= var22; var1264 += 1) {
            double var1265 = (double)var1264 / var22;
            double var52 = Math.sin((1.0 - var1265) * var1246) / var1262;
            double var56 = Math.sin(var1265 * var1246) / var1262;
            double var1267 = var1243 * (1.0 + 0.05 * Math.sin(Math.PI * var1265));
            var31[var1264] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               (var30[0] * var52 + var1260[0] * var56) * var1267,
               (var30[1] * var52 + var1260[1] * var56) * var1267,
               (var30[2] * var52 + var1260[2] * var56) * var1267
            );
         }

         var1240 = var1246 * var1243;
      } else {
         double var32 = 0.75 + 0.25 * a(var4, 3);
         double[] var35 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var98[0] * 0.32 * var32, var98[1] * 0.85 * var32, var98[2] * 0.2 * var32);
         double var36 = 0.35;
         double[] var39 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               var98[0] + var36 * (2.0 * a(var4, 4) - 1.0), var98[1] + var36 * (2.0 * a(var4, 5) - 1.0), var98[2] + var36 * (2.0 * a(var4, 8) - 1.0)
            )
         );
         double var40 = var24 * (0.95 + 0.3 * a(var4, 9));
         double[] var44 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var39[0] * var40, var39[1] * var40, var39[2] * var40);

         for (int var45 = 0; var45 <= var22; var45++) {
            var31[var45] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var35, var44, (double)var45 / var22);
         }

         var1240 = Math.sqrt(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var35), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var35)
            )
         );
      }

      double[][] var1242 = a(var31, 0.13 * var1240, var4 * 31 + 1);
      double[] var34 = var1242[var22];
      AuraMeshScratch var1245 = a(var1242, var2);
      double[] var1248 = new double[var22 + 1];
      double[] var38 = new double[var22 + 1];
      double[] var1251 = new double[var22 + 1];

      for (byte var1252 = 0; var1252 <= var22; var1252 += 1) {
         double var42 = (double)var1252 / var22;
         var1248[var1252] = var42;
         double var454;
         if (var23) {
            var454 = 0.45 + 0.55 * Math.sin(Math.PI * var42);
         } else {
            var454 = 1.0 - 0.45 * var42;
         }

         var1251[var1252] = var454;
         double var450;
         if (var23) {
            var450 = 0.35 + 0.65 * Math.sin(Math.PI * var42);
         } else {
            var450 = 1.0 - 0.2 * var42;
         }

         var38[var1252] = var450;
      }

      this.a(var1, var2, var1245, var1248, var38, var1251, var5);
      int var1253 = d[var3];
      int var1255 = e[var3];

      for (byte var1257 = 0; var1257 < var1253; var1257 += 1) {
         int var1259 = var4 * 31 + 100 + var1257;
         int var10000 = (int)Math.round(var22 * (0.25 + 0.5 * (var1257 + a(var1259, 0)) / var1253));
         int var358 = var22 - 1;
         int var463 = var10000;
         int var359 = Math.min(var358, var463);
         int var1261 = Math.max(1, var359);
         double[] var47 = var1242[var1261];
         double[] var48 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1242[var1261 + 1], var1242[var1261 - 1]));
         double[][] var49 = a(var48);
         double var50 = (Math.PI * 2) * a(var1259, 1);
         double var54 = 0.45 + 0.45 * a(var1259, 2);
         double[] var206 = new double[3];
         double var617 = Math.cos(var50) * var49[0][0] + Math.sin(var50) * var49[1][0];
         var206[0] = var617;
         double var625 = Math.cos(var50) * var49[0][1] + Math.sin(var50) * var49[1][1];
         var206[1] = var625;
         double var633 = Math.cos(var50) * var49[0][2] + Math.sin(var50) * var49[1][2];
         var206[2] = var633;
         double[] var59 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var47);
         double[] var60 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               var48[0] * Math.cos(var54) + var206[0] * Math.sin(var54) + var59[0] * 0.35,
               var48[1] * Math.cos(var54) + var206[1] * Math.sin(var54) + var59[1] * 0.35,
               var48[2] * Math.cos(var54) + var206[2] * Math.sin(var54) + var59[2] * 0.35
            )
         );
         double var61 = var24 * (0.22 + 0.22 * a(var1259, 3));
         double[][] var63 = new double[var1255 + 1][];

         for (int var64 = 0; var64 <= var1255; var64++) {
            double var1270 = (double)var64 / var1255;
            var63[var64] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               var47[0] + var60[0] * var61 * var1270, var47[1] + var60[1] * var61 * var1270, var47[2] + var60[2] * var61 * var1270
            );
         }

         AuraMeshScratch var65 = a(a(var63, 0.18 * var61, var1259), var2);
         double var66 = var1248[var1261];
         double[] var68 = new double[var1255 + 1];
         double[] var69 = new double[var1255 + 1];
         double[] var70 = new double[var1255 + 1];

         for (int var71 = 0; var71 <= var1255; var71++) {
            double var72 = (double)var71 / var1255;
            var68[var71] = var66 + (1.0 - var66) * var72 * 0.5;
            var69[var71] = 0.85 * (1.0 - var72);
            var70[var71] = var1251[var1261] * 0.55 * (1.0 - 0.8 * var72);
         }

         this.a(var1, var2, var65, var68, var69, var70, var5 * 0.8);
      }

      this.a(var1, var2, var34, var5, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.a, var1.b, 1.0));
   }

   private static double[][] a(double[][] var0, double var1, int var3) {
      int var16 = var0.length;
      double[][] var17 = new double[var16][];
      double[] var87 = var0[0];
      var17[0] = var87;
      var17[var16 - 1] = var0[var16 - 1];

      for (int var18 = 1; var18 < var16 - 1; var18++) {
         double var10000 = var18 / (var16 - 1.0);
         double var44 = Math.PI;
         double var97 = var10000;
         double var21 = Math.pow(Math.sin(var44 * var97), 0.6);
         double[][] var24 = a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0[var18 + 1], var0[var18 - 1])));
         double var75;
         if (var18 % 2 == 0) {
            var75 = 1.0;
         } else {
            var75 = -1.0;
         }

         double var62 = var1 * var21;
         double var106 = 0.55;
         double var112 = var106 * var75 * (0.4 + 0.6 * a(var3, 20 + var18)) + 0.45 * (2.0 * a(var3, 40 + var18) - 1.0);
         double var27 = var62 * var112;
         double var29 = var1 * var21 * 0.7 * (2.0 * a(var3, 60 + var18) - 1.0);
         var17[var18] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var0[var18][0] + var24[0][0] * var27 + var24[1][0] * var29,
            var0[var18][1] + var24[0][1] * var27 + var24[1][1] * var29,
            var0[var18][2] + var24[0][2] * var27 + var24[1][2] * var29
         );
      }

      return var17;
   }

   private static double[][] a(double[] var0) {
      double[] var24;
      if (Math.abs(var0[1]) < 0.9) {
         var24 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0);
      } else {
         var24 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0);
      }

      double[] var9 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var0, var24));
      double[][] var21 = new double[][]{var9, null};
      double[] var33 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var0, var9);
      var21[1] = var33;
      return var21;
   }

   private static AuraMeshScratch a(double[][] var0, double[] var1) {
      int var13 = var0.length;
      AuraMeshScratch var23 = new AuraMeshScratch();
      AuraMeshScratch var14 = var23;
      var23.a = var0;
      var23.b = new double[var13][];
      var23.c = new double[var13][];
      double[] var15 = null;

      for (int var16 = 0; var16 < var13; var16++) {
         double[] var17 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0[Math.min(var16 + 1, var13 - 1)], var0[Math.max(var16 - 1, 0)])
         );
         double[] var60;
         if (var1 == null) {
            var60 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 1.0);
         } else {
            var60 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var0[var16]));
         }

         double[] var19 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var17, var60);
         if (Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var19, var19)) < 1.0E-4) {
            double[] var48;
            if (var15 != null) {
               var48 = var15;
            } else {
               var48 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var17, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0));
            }

            var19 = var48;
         }

         double[] var117 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var19);
         var15 = var117;
         var14.b[var16] = var117;
         var14.c[var16] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var60[0] * 0.006, var60[1] * 0.006, var60[2] * 0.006);
      }

      return var14;
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, AuraMeshScratch var3, double[] var4, double[] var5, double[] var6, double var7) {
      int var23 = var3.a.length;
      double var24 = 0.095 * (0.45 + 0.55 * var7);
      double var26 = 0.022 * (0.6 + 0.4 * var7);
      double[][] var28 = new double[var23][];
      double[][] var29 = new double[var23][];
      double[][] var30 = new double[var23][];
      double[][] var31 = new double[var23][];
      int[] var32 = new int[var23];
      int[] var33 = new int[var23];
      double var34 = var1.a();

      for (int var36 = 0; var36 < var23; var36++) {
         double[] var37 = var3.a[var36];
         double[] var38 = var3.b[var36];
         double[] var39 = var3.c[var36];
         double var40 = var24 * var6[var36] * 0.5;
         double var42 = var26 * var6[var36] * 0.5;
         var28[var36] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37[0] + var38[0] * var40, var37[1] + var38[1] * var40, var37[2] + var38[2] * var40);
         var29[var36] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37[0] - var38[0] * var40, var37[1] - var38[1] * var40, var37[2] - var38[2] * var40);
         var30[var36] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var37[0] + var39[0] + var38[0] * var42, var37[1] + var39[1] + var38[1] * var42, var37[2] + var39[2] + var38[2] * var42
         );
         var31[var36] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var37[0] + var39[0] - var38[0] * var42, var37[1] + var39[1] - var38[1] * var42, var37[2] + var39[2] - var38[2] * var42
         );
         double var44 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var37[0], var37[1], var37[2], var34);
         int var46 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.a, var1.b, var4[var36]);
         var32[var36] = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var46, 0.05), Math.min(0.9, 0.55 * var7 * var5[var36] * var44)
         );
         var33[var36] = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var46, 0.72), Math.min(1.0, var7 * var5[var36] * var44)
         );
      }

      for (byte var481 = 0; var481 < var23 - 1; var481 += 1) {
         var1.a(var28[var481], var29[var481], var29[var481 + 1], var28[var481 + 1], var32[var481], var32[var481], var32[var481 + 1], var32[var481 + 1]);
         var1.a(var30[var481], var31[var481], var31[var481 + 1], var30[var481 + 1], var33[var481], var33[var481], var33[var481 + 1], var33[var481 + 1]);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double[] var3, double var4, int var6) {
      double[] var126;
      if (var2 == null) {
         var126 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 1.0);
      } else {
         var126 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2, var3));
      }

      double[] var20 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0), var126);
      double[] var125;
      if (Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var20, var20)) < 1.0E-4) {
         var125 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0);
      } else {
         var125 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var20);
      }

      double[] var21 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var126, var125);
      double var10000 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var3[0], var3[1], var3[2], var1.a());
      double var24 = 0.11 * (0.5 + 0.5 * var4);
      double var26 = var24 * 0.22;
      double[] var28 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var3[0] + var126[0] * 0.006 * 2.0, var3[1] + var126[1] * 0.006 * 2.0, var3[2] + var126[2] * 0.006 * 2.0
      );
      int var77 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.a, var1.b, 0.6), 0.9);
      double var137 = 1.0;
      double var233 = 0.95 * var4;
      double var332 = var10000;
      double var235 = var233 * var332;
      double var139 = Math.min(var137, var235);
      int var29 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var77, var139);
      int var30 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var6, 0.3), 0.0);
      double[][][] var83 = new double[2][][];
      double[][] var238 = new double[][]{var125, var21};
      var83[0] = var238;
      double[][] var240 = new double[][]{var21, var125};
      var83[1] = var240;

      for (double[][] var35 : var83) {
         double[] var36 = var35[0];
         double[] var37 = var35[1];
         double[] var413 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var28[0] - var36[0] * var24, var28[1] - var36[1] * var24, var28[2] - var36[2] * var24);
         double[] var39 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var28[0] + var36[0] * var24, var28[1] + var36[1] * var24, var28[2] + var36[2] * var24);
         double[] var40 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var28[0] + var37[0] * var26, var28[1] + var37[1] * var26, var28[2] + var37[2] * var26);
         double[] var41 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var28[0] - var37[0] * var26, var28[1] - var37[1] * var26, var28[2] - var37[2] * var26);
         double[] var153 = var413;
         var1.a(var153, var40, var41, var30, var29, var29);
         var1.a(var39, var40, var41, var30, var29, var29);
      }
   }

   static {
      int[] var3 = new int[]{16, 13, 10, 7};
      c = var3;
      int[] var5 = new int[]{3, 2, 2, 1};
      d = var5;
      int[] var7 = new int[]{6, 6, 5, 4};
      e = var7;
   }
}
