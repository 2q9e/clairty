package need.clarity.modules.visual.cosmetics.aura;

public final class AuraRuneRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 12;
   private static final double b = 0.15;
   private static final double c = 0.02;
   private static final double d = 0.25;
   private static final double[][][] e;
   private final AuraOrbitSettings f;

   public AuraRuneRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.a());
   }

   public AuraRuneRenderer(AuraOrbitSettings var1) {
      this.f = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      int var19 = this.f.a(12);
      int var20 = this.f.b(var19);
      double var39;
      if (var1.d) {
         var39 = var1.c;
      } else {
         var39 = 0.0;
      }

      double var21 = var39;
      double var23 = this.f.f();

      for (int var25 = 0; var25 < var19; var25++) {
         double var26 = this.f.a(var25, var19);
         double var72;
         if (var25 % 2 == 0) {
            var72 = 0.08;
         } else {
            var72 = -0.08;
         }

         double var90 = 0.03 * Math.sin(var21 * 1.4 + var25 * 1.3);
         double var10000 = var72 + var90;
         var1.b();
         double var81 = var23 * Math.sin(var26);
         double var97 = var10000;
         double var107 = var23 * Math.cos(var26);
         var1.a(var81, var97, var107);
         var1.b(var26);
         var1.c(-0.1);
         double var30 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1);
         if (var30 > 0.02) {
            a(var1, var25, var20, var30, need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 2.2, var25 * 1.3));
         }

         var1.c();
      }
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, int var1, int var2, double var3, double var5) {
      int var25 = var0.a;
      int var26 = var0.b;
      int var27 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var25, var26, 0.2), 0.45);
      double var134 = 0.2 + 0.25 * var5;
      int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var26, -1, var134);
      int var10001 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var26, 0.3);
      double var138 = 0.15 + 0.45 * var5;
      int var29 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10001, -1, var138);
      var0.b();
      var0.c(Math.PI / 2);
      double var20 = 0.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var187 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         (var1x, var3x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var27, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var27, 0.2), var3x), var3
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, -0.02, 0.02, 0.15, 6, var20, var187, true);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var30 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         (var1x, var3x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var10000, 0.35), var10000, var3x), var3
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.022, 0.12, 0.1425, 6, var30);
      if (var2 >= 1) {
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, -0.022, 0.12, 0.1425, 6, var30);
      }

      var0.c();
      double[][] var191 = e[var1 % e.length];
      int var32 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var26, var25, 0.35), var3);
      int var33 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var29, var3);
      double[][] var34 = var191;
      int var35 = var34.length;

      for (int var36 = 0; var36 < var35; var36++) {
         double[] var37 = var34[var36];
         a(var0, var37, 0.024, var32, var33);
         if (var2 >= 1) {
            a(var0, var37, -0.024, var32, var33);
         }
      }

      int var189 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var26, 0.3), 0.26 + 0.18 * var5), var3
      );
      int var190 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var26, 0.0);
      a(var0, 0.25, 0.045, var189, var190);
      if (var2 >= 1) {
         a(var0, 0.25, -0.045, var189, var190);
      }
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[] var1, double var2, int var4, int var5) {
      double var22 = var1[0] * 0.15;
      double var24 = var1[1] * 0.15;
      double var26 = var1[2] * 0.15;
      double var28 = var1[3] * 0.15;
      double var30 = var26 - var22;
      double var32 = var28 - var24;
      double var34 = Math.sqrt(var30 * var30 + var32 * var32);
      if (!(var34 < 1.0E-9)) {
         double var36 = -var32 / var34 * 0.017;
         double var38 = var30 / var34 * 0.017;
         var0.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var22 + var36, var24 + var38, var2),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var22 - var36, var24 - var38, var2),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26 - var36, var28 - var38, var2),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26 + var36, var28 + var38, var2),
            var4,
            var4,
            var5,
            var5
         );
      }
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, int var5, int var6) {
      double[] var22 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, var3);

      for (int var23 = 0; var23 < 6; var23++) {
         double var24 = var23 * Math.PI / 3.0;
         double var26 = (var23 + 1) * Math.PI / 3.0;
         var0.a(
            var22,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 * Math.cos(var24), var1 * Math.sin(var24), var3),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 * Math.cos(var26), var1 * Math.sin(var26), var3),
            var5,
            var6,
            var6
         );
      }
   }

   static {
      double[][][] var8 = new double[6][][];
      double[][] var14 = new double[3][];
      double[] var42 = new double[4];
      double var6 = 0.0;
      var42[0] = var6;
      double var148 = -0.55;
      var42[1] = var148;
      double var150 = 0.0;
      var42[2] = var150;
      double var152 = 0.55;
      var42[3] = var152;
      var14[0] = var42;
      double[] var44 = new double[4];
      double var154 = 0.0;
      var44[0] = var154;
      double var156 = 0.55;
      var44[1] = var156;
      double var158 = 0.42;
      var44[2] = var158;
      double var160 = 0.22;
      var44[3] = var160;
      var14[1] = var44;
      double[] var46 = new double[4];
      double var162 = 0.0;
      var46[0] = var162;
      double var164 = 0.2;
      var46[1] = var164;
      double var166 = 0.42;
      var46[2] = var166;
      double var168 = -0.13;
      var46[3] = var168;
      var14[2] = var46;
      var8[0] = var14;
      double[][] var16 = new double[3][];
      double[] var48 = new double[4];
      double var170 = 0.0;
      var48[0] = var170;
      double var172 = 0.55;
      var48[1] = var172;
      double var174 = -0.42;
      var48[2] = var174;
      double var176 = -0.35;
      var48[3] = var176;
      var16[0] = var48;
      double[] var50 = new double[4];
      double var178 = 0.0;
      var50[0] = var178;
      double var180 = 0.55;
      var50[1] = var180;
      double var182 = 0.42;
      var50[2] = var182;
      double var184 = -0.35;
      var50[3] = var184;
      var16[1] = var50;
      double[] var52 = new double[4];
      double var186 = -0.42;
      var52[0] = var186;
      double var188 = -0.35;
      var52[1] = var188;
      double var190 = 0.42;
      var52[2] = var190;
      double var192 = -0.35;
      var52[3] = var192;
      var16[2] = var52;
      var8[1] = var16;
      double[][] var18 = new double[2][];
      double[] var54 = new double[4];
      double var194 = -0.42;
      var54[0] = var194;
      double var196 = -0.5;
      var54[1] = var196;
      double var198 = 0.42;
      var54[2] = var198;
      double var200 = 0.5;
      var54[3] = var200;
      var18[0] = var54;
      double[] var56 = new double[4];
      double var202 = -0.42;
      var56[0] = var202;
      double var204 = 0.5;
      var56[1] = var204;
      double var206 = 0.42;
      var56[2] = var206;
      double var208 = -0.5;
      var56[3] = var208;
      var18[1] = var56;
      var8[2] = var18;
      double[][] var20 = new double[4][];
      double[] var58 = new double[4];
      double var210 = 0.0;
      var58[0] = var210;
      double var212 = 0.55;
      var58[1] = var212;
      double var214 = 0.4;
      var58[2] = var214;
      double var216 = 0.0;
      var58[3] = var216;
      var20[0] = var58;
      double[] var60 = new double[4];
      double var218 = 0.4;
      var60[0] = var218;
      double var220 = 0.0;
      var60[1] = var220;
      double var222 = 0.0;
      var60[2] = var222;
      double var224 = -0.55;
      var60[3] = var224;
      var20[1] = var60;
      double[] var62 = new double[4];
      double var226 = 0.0;
      var62[0] = var226;
      double var228 = -0.55;
      var62[1] = var228;
      double var230 = -0.4;
      var62[2] = var230;
      double var232 = 0.0;
      var62[3] = var232;
      var20[2] = var62;
      double[] var64 = new double[4];
      double var234 = -0.4;
      var64[0] = var234;
      double var236 = 0.0;
      var64[1] = var236;
      double var238 = 0.0;
      var64[2] = var238;
      double var240 = 0.55;
      var64[3] = var240;
      var20[3] = var64;
      var8[3] = var20;
      double[][] var22 = new double[3][];
      double[] var66 = new double[4];
      double var242 = -0.36;
      var66[0] = var242;
      double var244 = 0.52;
      var66[1] = var244;
      double var246 = 0.22;
      var66[2] = var246;
      double var248 = 0.16;
      var66[3] = var248;
      var22[0] = var66;
      double[] var68 = new double[4];
      double var250 = 0.22;
      var68[0] = var250;
      double var252 = 0.16;
      var68[1] = var252;
      double var254 = -0.22;
      var68[2] = var254;
      double var256 = -0.16;
      var68[3] = var256;
      var22[1] = var68;
      double[] var70 = new double[4];
      double var258 = -0.22;
      var70[0] = var258;
      double var260 = -0.16;
      var70[1] = var260;
      double var262 = 0.36;
      var70[2] = var262;
      double var264 = -0.52;
      var70[3] = var264;
      var22[2] = var70;
      var8[4] = var22;
      double[][] var24 = new double[3][];
      double[] var72 = new double[4];
      double var266 = 0.0;
      var72[0] = var266;
      double var268 = -0.55;
      var72[1] = var268;
      double var270 = 0.0;
      var72[2] = var270;
      double var272 = 0.55;
      var72[3] = var272;
      var24[0] = var72;
      double[] var74 = new double[4];
      double var274 = -0.38;
      var74[0] = var274;
      double var276 = 0.18;
      var74[1] = var276;
      double var278 = 0.38;
      var74[2] = var278;
      double var280 = 0.18;
      var74[3] = var280;
      var24[1] = var74;
      double[] var76 = new double[4];
      double var282 = -0.26;
      var76[0] = var282;
      double var284 = -0.28;
      var76[1] = var284;
      double var286 = 0.26;
      var76[2] = var286;
      double var288 = -0.28;
      var76[3] = var288;
      var24[2] = var76;
      var8[5] = var24;
      e = var8;
   }
}
