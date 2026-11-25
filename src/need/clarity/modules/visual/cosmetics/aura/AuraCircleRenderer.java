package need.clarity.modules.visual.cosmetics.aura;

public final class AuraCircleRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 446;
   private static final double b = 0.03;
   private static final double c = 0.003;
   private static final int d = 14;
   private static final int e = 36;
   private static final int f = 14;
   private static final double g = 3.4;
   private static final double[][][] h;
   private final AuraCircleSettings i;

   public AuraCircleRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraCircleSettings.a());
   }

   public AuraCircleRenderer(AuraCircleSettings var1) {
      this.i = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var17 = this.i.d();
      double var84;
      if (var1.d) {
         var84 = var1.c;
      } else {
         var84 = 0.0;
      }

      double var21 = this.i.e() * 0.35 * (Math.PI * 2);
      double var23 = -this.i.e() * 0.6 * (Math.PI * 2) + (Math.PI / 6);
      double var86;
      if (var1.d) {
         var86 = var84 * 0.3;
      } else {
         var86 = 0.15;
      }

      double var10001 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 1.6, 0.0);
      int var29 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.25);
      int var30 = var1.b;
      int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.6);
      double var124 = var10001;
      a(var1, var17, var124);
      a(var1, var17, var86, var29, var30, var31);
      a(var1, var17, var21, var30);
      this.a(var1, var17, var21, var84, var31);
      this.a(var1, var17, var23, var84, var29, var30, var31);
      if (var1.d) {
         b(var1, var17, var84, var29);
      } else {
         c(var1, var17, 0.5, var29);
      }

      this.a(var1, var17, var23, var29, var31);
      this.d(var1, var17, var84, var31);
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3) {
      double var20 = 0.2 + 0.07 * var3;
      double var10002 = var1 * 1.03;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var30 = (var3x, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0.b, var0.a, var5), var20 * Math.pow(1.0 - var5, 1.3)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.03, var10002, 36, var30);
   }

   private static need.clarity.modules.visual.cosmetics.CosmeticColorSampler a(int var0, int var1, double var2, double var4, double var6) {
      return (var8, var10) -> {
         double var23 = Math.pow(1.0 - need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var8 - var2), 4.0);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0, var1, var23), var4 + (var6 - var4) * var23);
      };
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, int var5, int var6, int var7) {
      double var10002 = var1 * 0.955;
      double var10003 = var1 * 1.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var64 = a(var5, var7, var3, 0.55, 1.0);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.033, var10002, var10003, 48, var64);
      var10002 = var1 * 0.87;
      var10003 = var1 * 0.885;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var66 = a(var6, var7, -var3 * 0.7, 0.45, 0.85);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.033, var10002, var10003, 48, var66);
      var10002 = var1 * 0.7;
      var10003 = var1 * 0.715;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var68 = a(var6, var7, var3 * 0.5, 0.45, 0.85);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.033, var10002, var10003, 40, var68);
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, int var5) {
      int var23 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var5, 0.55);
      int var24 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var5, 0.3), 0.85);

      for (int var25 = 0; var25 < 36; var25++) {
         double var26 = var3 + (Math.PI * 2) * var25 / 36.0;
         boolean var49;
         if (var25 % 3 == 0) {
            var49 = true;
         } else {
            var49 = false;
         }

         double var85;
         if (var49) {
            var85 = 0.895;
         } else {
            var85 = 0.915;
         }

         double var29 = var1 * var85;
         double var83;
         if (var49) {
            var83 = 0.945;
         } else {
            var83 = 0.935;
         }

         double var31 = var1 * var83;
         double var33 = Math.cos(var26);
         double var35 = Math.sin(var26);
         double var75 = var29 * var33;
         double var89 = var29 * var35;
         double var97 = var31 * var33;
         double var101 = var31 * var35;
         double var107;
         if (var49) {
            var107 = 0.014;
         } else {
            var107 = 0.01;
         }

         double var105 = var1 * var107;
         double var109 = 0.036;
         int var111;
         if (var49) {
            var111 = var24;
         } else {
            var111 = var23;
         }

         int var112;
         if (var49) {
            var112 = var24;
         } else {
            var112 = var23;
         }

         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var0, var75, var89, var97, var101, var105, var109, var111, var112);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, int var8) {
      double var34 = var2 * 0.7925;
      double var36 = var2 * 0.052;
      double var38 = var2 * 0.045;
      double var40 = var2 * 0.012;
      double var42 = 0.036;

      for (int var44 = 0; var44 < 14; var44++) {
         double var45 = var4 + (Math.PI * 2) * var44 / 14.0;
         double var47 = Math.cos(var45);
         double var49 = Math.sin(var45);
         double var163;
         if (var1.d) {
            var163 = 0.5 + 0.5 * Math.sin(var6 * 2.0 + var44 * 0.9);
         } else {
            var163 = 0.5;
         }

         int var53 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.b, var1.a, 0.3), 0.85);
         int var106 = var1.b;
         double var202 = 0.25;
         double var292 = 0.6;
         double var294 = var292 * var163;
         double var204 = var202 + var294;
         int var54 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var106, var8, var204), 1.0);

         for (double[] var58 : h[var44 % h.length]) {
            double var394 = var34 * var47 + -var49 * var58[0] * var38 + var47 * var58[1] * var36;
            double var10000 = var34 * var49 + var47 * var58[0] * var38 + var49 * var58[1] * var36;
            double var63 = var34 * var47 + -var49 * var58[2] * var38 + var47 * var58[3] * var36;
            double var65 = var34 * var49 + var47 * var58[2] * var38 + var49 * var58[3] * var36;
            double var278 = var10000;
            need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var394, var278, var63, var65, var40, var42, var53, var54);
         }

         double var390 = var45 + (Math.PI / 14);
         double var392 = Math.cos(var390);
         double var59 = Math.sin(var390);
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            var1,
            var2 * 0.73 * var392,
            var2 * 0.73 * var59,
            var2 * 0.855 * var392,
            var2 * 0.855 * var59,
            var2 * 0.006,
            var42,
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.b, 0.45),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.b, 0.45)
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, int var8, int var9, int var10) {
      double var36 = var2 * 0.61;
      double var38 = 0.036;
      double var40 = var2 * 0.013;
      double[][] var42 = new double[6][];

      for (int var43 = 0; var43 < 6; var43++) {
         double[] var121 = new double[2];
         double var172 = var36 * Math.cos(var4 + var43 * Math.PI / 3.0);
         var121[0] = var172;
         double var176 = var36 * Math.sin(var4 + var43 * Math.PI / 3.0);
         var121[1] = var176;
         var42[var43] = var121;
      }

      int var282 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var8, 0.95);
      int var44 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var9, 0.95);

      for (int var45 = 0; var45 < 2; var45++) {
         for (int var46 = 0; var46 < 3; var46++) {
            double[] var285 = var42[var45 + 2 * var46];
            int var139 = (var46 + 1) % 3;
            double[] var48 = var42[var45 + 2 * var139];
            need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var285[0], var285[1], var48[0], var48[1], var40, var38, var282, var44);
         }
      }

      double var283 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 2.4, 0.0);

      for (int var47 = 0; var47 < 6; var47++) {
         double var10001 = var42[var47][0];
         double var10002 = var42[var47][1];
         double var10003 = var2 * (0.03 + 0.006 * var283);
         double var10004 = var38 + 0.003;
         double var274 = 0.95;
         int var271 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(-1, var274);
         int var277 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var10, 0.85);
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var10001, var10002, var10003, var10004, 6, var4, var271, var277);
      }

      double var286 = var2 * 0.338;
      double var288 = var2 * 0.354;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var214 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var9, 0.9), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var10, 0.9)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var38, var286, var288, 32, var214);
      var286 = var2 * 0.09;
      var288 = var2 * 0.108;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var217 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var10, 0.95));
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var38, var286, var288, 20, var217);
      var288 = var2 * (0.045 + 0.012 * var283);
      double var291 = var38 + 0.003;
      double var253 = 0.0;
      double var32 = 0.95;
      int var269 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(-1, var32);
      int var273 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var10, 0.8);
      need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 0.0, 0.0, var288, var291, 8, var253, var269, var273);
   }

   private static void b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, int var5) {
      c(var0, var1, need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var3 / 3.4), var5);
   }

   private static void c(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, int var5) {
      double var25 = var1 * (0.12 + 0.86 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3));
      double var27 = 0.65 * Math.pow(1.0 - var3, 1.5);
      if (!(var27 < 0.02)) {
         double var10002 = var25 - var1 * 0.012;
         double var10003 = var25 + var1 * 0.012;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var72 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var5, 0.4), var27)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.039, var10002, var10003, 40, var72);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, int var6, int var7) {
      double var26 = var2 * 0.61;

      for (int var28 = 0; var28 < 6; var28++) {
         double var29 = var4 + var28 * Math.PI / 3.0;
         double var10000 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 2.0, var28 * 1.1);
         double var46 = 0.32;
         double var64 = 0.26;
         double var80 = var10000;
         double var66 = var64 * var80;
         var10000 = var46 + var66;
         double var55 = var26 * Math.cos(var29);
         double var76 = 0.03;
         double var84 = var26 * Math.sin(var29);
         double var88 = var10000;
         double var20 = 0.075;
         int var91 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var6, var7, 0.5), 0.55);
         int var95 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var6, 0.0);
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var55, var76, var84, var88, var20, var91, var95);
      }
   }

   private void d(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, int var6) {
      double[] var23 = var1.d();

      for (int var24 = 0; var24 < 14; var24++) {
         double var25 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var24 * 3 + 1);
         double var27 = var2 * (0.2 + 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var24 * 3 + 2));
         double var29 = 2.4 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var24 * 3 + 3);
         double var108;
         if (var1.d) {
            var108 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var4 / var29 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var24 * 7 + 5));
         } else {
            var108 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var24 * 7 + 5);
         }

         double var33 = var27 * Math.cos(var25);
         double var35 = var27 * Math.sin(var25);
         double var37 = 0.03 + var108 * 1.25;
         double var10000 = Math.sin(Math.PI * var108);
         double var41 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var23, var33, var37, var35, var1.a());
         double var91 = 0.85;
         double var149 = var10000;
         double var43 = var91 * var149 * var41;
         if (!(var43 < 0.03)) {
            double var195 = 0.16 + 0.12 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var24 * 5 + 9);
            double var16 = 0.024;
            int var198 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var6, 0.4), var43);
            int var203 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.b, 0.0);
            need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var33, var37, var35, var195, var16, var198, var203);
         }
      }
   }

   static {
      double[][][] var8 = new double[8][][];
      double[][] var16 = new double[3][];
      double[] var54 = new double[4];
      double var6 = 0.0;
      var54[0] = var6;
      double var196 = -1.0;
      var54[1] = var196;
      double var198 = 0.0;
      var54[2] = var198;
      double var200 = 1.0;
      var54[3] = var200;
      var16[0] = var54;
      double[] var56 = new double[4];
      double var202 = 0.0;
      var56[0] = var202;
      double var204 = 1.0;
      var56[1] = var204;
      double var206 = 0.7;
      var56[2] = var206;
      double var208 = 0.4;
      var56[3] = var208;
      var16[1] = var56;
      double[] var58 = new double[4];
      double var210 = 0.0;
      var58[0] = var210;
      double var212 = 0.2;
      var58[1] = var212;
      double var214 = 0.7;
      var58[2] = var214;
      double var216 = -0.2;
      var58[3] = var216;
      var16[2] = var58;
      var8[0] = var16;
      double[][] var18 = new double[3][];
      double[] var60 = new double[4];
      double var218 = -0.6;
      var60[0] = var218;
      double var220 = -1.0;
      var60[1] = var220;
      double var222 = 0.0;
      var60[2] = var222;
      double var224 = 1.0;
      var60[3] = var224;
      var18[0] = var60;
      double[] var62 = new double[4];
      double var226 = 0.0;
      var62[0] = var226;
      double var228 = 1.0;
      var62[1] = var228;
      double var230 = 0.6;
      var62[2] = var230;
      double var232 = -1.0;
      var62[3] = var232;
      var18[1] = var62;
      double[] var64 = new double[4];
      double var234 = -0.35;
      var64[0] = var234;
      double var236 = -0.15;
      var64[1] = var236;
      double var238 = 0.35;
      var64[2] = var238;
      double var240 = -0.15;
      var64[3] = var240;
      var18[2] = var64;
      var8[1] = var18;
      double[][] var20 = new double[3][];
      double[] var66 = new double[4];
      double var242 = -0.6;
      var66[0] = var242;
      double var244 = 1.0;
      var66[1] = var244;
      double var246 = 0.6;
      var66[2] = var246;
      double var248 = 1.0;
      var66[3] = var248;
      var20[0] = var66;
      double[] var68 = new double[4];
      double var250 = 0.0;
      var68[0] = var250;
      double var252 = 1.0;
      var68[1] = var252;
      double var254 = 0.0;
      var68[2] = var254;
      double var256 = -1.0;
      var68[3] = var256;
      var20[1] = var68;
      double[] var70 = new double[4];
      double var258 = -0.6;
      var70[0] = var258;
      double var260 = -1.0;
      var70[1] = var260;
      double var262 = 0.6;
      var70[2] = var262;
      double var264 = -1.0;
      var70[3] = var264;
      var20[2] = var70;
      var8[2] = var20;
      double[][] var22 = new double[2][];
      double[] var72 = new double[4];
      double var266 = -0.6;
      var72[0] = var266;
      double var268 = -1.0;
      var72[1] = var268;
      double var270 = 0.6;
      var72[2] = var270;
      double var272 = 1.0;
      var72[3] = var272;
      var22[0] = var72;
      double[] var74 = new double[4];
      double var274 = 0.6;
      var74[0] = var274;
      double var276 = -1.0;
      var74[1] = var276;
      double var278 = -0.6;
      var74[2] = var278;
      double var280 = 1.0;
      var74[3] = var280;
      var22[1] = var74;
      var8[3] = var22;
      double[][] var24 = new double[4][];
      double[] var76 = new double[4];
      double var282 = 0.0;
      var76[0] = var282;
      double var284 = 1.0;
      var76[1] = var284;
      double var286 = 0.6;
      var76[2] = var286;
      double var288 = 0.0;
      var76[3] = var288;
      var24[0] = var76;
      double[] var78 = new double[4];
      double var290 = 0.6;
      var78[0] = var290;
      double var292 = 0.0;
      var78[1] = var292;
      double var294 = 0.0;
      var78[2] = var294;
      double var296 = -1.0;
      var78[3] = var296;
      var24[1] = var78;
      double[] var80 = new double[4];
      double var298 = 0.0;
      var80[0] = var298;
      double var300 = -1.0;
      var80[1] = var300;
      double var302 = -0.6;
      var80[2] = var302;
      double var304 = 0.0;
      var80[3] = var304;
      var24[2] = var80;
      double[] var82 = new double[4];
      double var306 = -0.6;
      var82[0] = var306;
      double var308 = 0.0;
      var82[1] = var308;
      double var310 = 0.0;
      var82[2] = var310;
      double var312 = 1.0;
      var82[3] = var312;
      var24[3] = var82;
      var8[4] = var24;
      double[][] var26 = new double[3][];
      double[] var84 = new double[4];
      double var314 = -0.5;
      var84[0] = var314;
      double var316 = 1.0;
      var84[1] = var316;
      double var318 = -0.5;
      var84[2] = var318;
      double var320 = -1.0;
      var84[3] = var320;
      var26[0] = var84;
      double[] var86 = new double[4];
      double var322 = -0.5;
      var86[0] = var322;
      double var324 = 0.0;
      var86[1] = var324;
      double var326 = 0.5;
      var86[2] = var326;
      double var328 = 1.0;
      var86[3] = var328;
      var26[1] = var86;
      double[] var88 = new double[4];
      double var330 = -0.5;
      var88[0] = var330;
      double var332 = 0.0;
      var88[1] = var332;
      double var334 = 0.5;
      var88[2] = var334;
      double var336 = -1.0;
      var88[3] = var336;
      var26[2] = var88;
      var8[5] = var26;
      double[][] var28 = new double[3][];
      double[] var90 = new double[4];
      double var338 = -0.6;
      var90[0] = var338;
      double var340 = -0.6;
      var90[1] = var340;
      double var342 = 0.6;
      var90[2] = var342;
      double var344 = -0.6;
      var90[3] = var344;
      var28[0] = var90;
      double[] var92 = new double[4];
      double var346 = 0.0;
      var92[0] = var346;
      double var348 = -0.6;
      var92[1] = var348;
      double var350 = 0.0;
      var92[2] = var350;
      double var352 = 1.0;
      var92[3] = var352;
      var28[1] = var92;
      double[] var94 = new double[4];
      double var354 = -0.4;
      var94[0] = var354;
      double var356 = 0.4;
      var94[1] = var356;
      double var358 = 0.4;
      var94[2] = var358;
      double var360 = 0.4;
      var94[3] = var360;
      var28[2] = var94;
      var8[6] = var28;
      double[][] var30 = new double[3][];
      double[] var96 = new double[4];
      double var362 = -0.6;
      var96[0] = var362;
      double var364 = 1.0;
      var96[1] = var364;
      double var366 = 0.6;
      var96[2] = var366;
      double var368 = 0.2;
      var96[3] = var368;
      var30[0] = var96;
      double[] var98 = new double[4];
      double var370 = 0.6;
      var98[0] = var370;
      double var372 = 0.2;
      var98[1] = var372;
      double var374 = -0.6;
      var98[2] = var374;
      double var376 = -0.2;
      var98[3] = var376;
      var30[1] = var98;
      double[] var100 = new double[4];
      double var378 = -0.6;
      var100[0] = var378;
      double var380 = -0.2;
      var100[1] = var380;
      double var382 = 0.6;
      var100[2] = var382;
      double var384 = -1.0;
      var100[3] = var384;
      var30[2] = var100;
      var8[7] = var30;
      h = var8;
   }
}
