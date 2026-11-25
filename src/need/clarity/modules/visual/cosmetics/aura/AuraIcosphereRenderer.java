package need.clarity.modules.visual.cosmetics.aura;

public final class AuraIcosphereRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final double a = 1.3;
   private static final double b = 3.2;
   private static final double c = 0.013;
   private final AuraIcosphereSettings d;

   public AuraIcosphereRenderer() {
      this(AuraIcosphereSettings.a());
   }

   public AuraIcosphereRenderer(AuraIcosphereSettings var1) {
      this.d = var1;
   }

   public static int a(int var0) {
      return IcosphereTopology.a(var0).a();
   }

   public static int[] b(int var0) {
      IcosphereTopology var5 = IcosphereTopology.a(var0);
      int[] var6 = new int[var5.f.length];
      int var7 = 99;
      int var8 = 0;

      for (int[] var91 : var5.d) {
         var7 = Math.min(var7, var91.length);
         var8 = Math.max(var8, var91.length);

         for (int var65 : var91) {
            int var73 = var6[var65] + 1;
            var6[var65] = var73;
         }
      }

      int var88 = 0;
      int[] var89 = var6;
      int var90 = var6.length;

      for (int var12 = 0; var12 < var90; var12++) {
         if (var89[var12] != 3) {
            var88++;
         }
      }

      int[] var40 = new int[7];
      int var75 = var5.c.length;
      var40[0] = var75;
      int var78 = var5.f.length;
      var40[1] = var78;
      int var81 = var5.g.length;
      var40[2] = var81;
      int var83 = var5.b();
      var40[3] = var83;
      var40[4] = var7;
      var40[5] = var8;
      var40[6] = var88;
      return var40;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      IcosphereTopology var12 = IcosphereTopology.a(this.d.e());
      AuraIcosphereSettings var196 = this.d;
      AuraIcosphereState var35 = new AuraIcosphereState(var1, var196);
      AuraIcosphereState var13 = var35;
      AuraIcosphereVertex[] var14 = new AuraIcosphereVertex[var12.f.length];

      for (int var15 = 0; var15 < var14.length; var15++) {
         var14[var15] = var13.a(var12.f[var15], 1.004);
      }

      for (int[] var397 : var12.g) {
         AuraIcosphereVertex var398 = var14[var397[0]];
         AuraIcosphereVertex var21 = var14[var397[1]];
         double[] var91 = new double[3];
         double var216 = var12.f[var397[0]][0] + var12.f[var397[1]][0];
         var91[0] = var216;
         double var223 = var12.f[var397[0]][1] + var12.f[var397[1]][1];
         var91[1] = var223;
         double var230 = var12.f[var397[0]][2] + var12.f[var397[1]][2];
         var91[2] = var230;
         double[] var401 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var91), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var21.a, var398.a)
         );
         double var402 = Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var401, var401));
         if (!(var402 < 1.0E-9)) {
            double var405 = 0.013 / var402;
            double[] var111 = new double[3];
            double var235 = var401[0] * var405;
            var111[0] = var235;
            double var240 = var401[1] * var405;
            var111[1] = var240;
            double var245 = var401[2] * var405;
            var111[2] = var245;
            int var30 = var13.a(var398);
            int var31 = var13.a(var21);
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var398.a, var111[0], var111[1], var111[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var398.a, -var111[0], -var111[1], -var111[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var21.a, -var111[0], -var111[1], -var111[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var21.a, var111[0], var111[1], var111[2]),
               var30,
               var30,
               var31,
               var31
            );
         }
      }

      for (byte var394 = 0; var394 < var12.c.length; var394 += 1) {
         int var396 = var12.d[var394].length;
         boolean var83;
         if (var396 == 5) {
            var83 = true;
         } else {
            var83 = false;
         }

         boolean var18 = var83;
         double var19 = var13.a(var394, var83);
         AuraIcosphereVertex var22 = var13.a(var12.c[var394], 0.998);
         int var23 = var13.a(var22, var19, var83);
         AuraIcosphereVertex[] var24 = new AuraIcosphereVertex[var396];
         int[] var25 = new int[var396];

         for (int var26 = 0; var26 < var396; var26++) {
            var24[var26] = var13.a(var12.e[var394][var26], 0.998);
            var25[var26] = var13.a(var24[var26], var19, var18);
         }

         byte var404;
         for (var404 = 0; var404 + 2 <= var396; var404 += 2) {
            int var27 = (var404 + 1) % var396;
            int var28 = (var404 + 2) % var396;
            var1.a(var22.a, var24[var404].a, var24[var27].a, var24[var28].a, var23, var25[var404], var25[var27], var25[var28]);
         }

         if (var404 < var396) {
            var1.a(var22.a, var24[var404].a, var24[0].a, var23, var25[var404], var25[0]);
         }
      }
   }
}
