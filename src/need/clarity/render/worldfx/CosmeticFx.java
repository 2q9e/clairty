package need.clarity.render.worldfx;

import need.clarity.modules.visual.wings.WingRenderSink;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;

public final class CosmeticFx {
   public static final String[] WING_STYLES = new String[]{"Seraph", "Void", "Circuit", "Inferno", "Prism"};
   public static final String[] HAT_STYLES = new String[]{"Divine Halo", "Orbit Rings", "Nebula Crown", "Neon Ears"};
   private static final double WING_U0 = -0.1;
   private static final double WING_U1 = 1.25;
   private static final double WING_V0 = -0.45;
   private static final double WING_V1 = 1.28;
   private static final int NU = 12;
   private static final int NV = 12;
   private static final double HAT_PAD = 1.35;
   private static final float[] gx = new float[169];
   private static final float[] gy = new float[gx.length];
   private static final float[] gz = new float[gx.length];
   private static final WingRenderSink MAPPER = new WingRenderSink((var0, var1, var2, var3, var4, var5, var6, var7) -> {}, 0, 0, 1.0, 0.0, false);

   private CosmeticFx() {
   }

   public static int wingStyle(String var0) {
      return indexOf(WING_STYLES, var0);
   }

   public static int hatStyle(String var0) {
      return indexOf(HAT_STYLES, var0);
   }

   public static void wings(
      int var0,
      double[] var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      float[] var16,
      float[] var17,
      float var18,
      boolean var19,
      float var20
   ) {
      Vec3 var21 = ClarityRenderUtils.getCameraPos();
      WorldFx.begin();

      for (int var22 = 0; var22 < 2; var22++) {
         double var23 = var22 == 0 ? var2 : -var2;
         double var25 = var22 == 0 ? var4 : -var4;
         MAPPER.a(var1, var23, var25, var6, var8, 1.0, var12, var14, var22);

         for (int var27 = 0; var27 <= 12; var27++) {
            for (int var28 = 0; var28 <= 12; var28++) {
               double var29 = -0.1 + 1.35 * var28 / 12.0;
               double var31 = -0.45 + 1.73 * var27 / 12.0;
               double var33 = var29 * var10;
               double var35 = (var31 - 0.62) * var10;
               double var37 = var10 * (0.22 * var29 * var29 + 0.04 * var29 * (var31 - 0.62));
               double[] var39 = MAPPER.a(new double[]{var33, var35, var37});
               int var40 = var27 * 13 + var28;
               gx[var40] = (float)(var39[0] - var21.x);
               gy[var40] = (float)(var39[1] - var21.y);
               gz[var40] = (float)(var39[2] - var21.z);
            }
         }

         for (int var41 = 0; var41 < 12; var41++) {
            for (int var42 = 0; var42 < 12; var42++) {
               int var43 = var41 * 13 + var42;
               int var10000 = var43 + 1;
               int var44 = var43 + 12 + 1;
               int var32 = var44 + 1;
               float var45 = (float)(-0.1 + 1.35 * var42 / 12.0);
               float var34 = (float)(-0.1 + 1.35 * (var42 + 1) / 12.0);
               float var46 = (float)(-0.45 + 1.73 * var41 / 12.0);
               float var36 = (float)(-0.45 + 1.73 * (var41 + 1) / 12.0);
               v(var43, var45, var46, var16, var18, var22);
               v(var10000, var34, var46, var16, var18, var22);
               v(var32, var34, var36, var16, var18, var22);
               v(var43, var45, var46, var16, var18, var22);
               v(var32, var34, var36, var16, var18, var22);
               v(var44, var45, var36, var16, var18, var22);
            }
         }
      }

      flush("wings", var19, var0, var17, var20, 0.0F);
   }

   private static void v(int var0, float var1, float var2, float[] var3, float var4, int var5) {
      WorldFx.vertex(gx[var0], gy[var0], gz[var0], var1, var2, var3[0], var3[1], var3[2], var4, var5, 0.37F);
   }

   public static void hat(
      int var0,
      need.clarity.modules.visual.cosmetics.CosmeticTransform var1,
      double var2,
      float[] var4,
      float[] var5,
      float var6,
      boolean var7,
      float var8,
      float var9,
      boolean var10
   ) {
      Vec3 var11 = ClarityRenderUtils.getCameraPos();
      double[] var12 = new double[]{var1.d, var1.e, var1.f};
      double[] var13 = new double[]{var1.g, var1.h, var1.i};
      double[] var14 = new double[]{var1.j, var1.k, var1.l};
      double var15 = var10 ? 0.03 * Math.sin(var8 * 2.0) * var2 : 0.0;
      WorldFx.begin();
      switch (var0) {
         case 0:
            double[] var38 = var1.a(0.0, 0.3 * var2 + var15, 0.0);
            double var41 = 0.36 * var2;
            quad(var11, var38, var12, var14, var41, var41, 0.0F, 0.0F, var4, var6);
            break;
         case 1:
            double[] var37 = var1.a(0.0, -0.234, 0.0);
            double var40 = 0.52 * var2;

            for (int var43 = 0; var43 < 2; var43++) {
               double var45 = var8 * 0.35 + var43 * Math.PI * 0.5;
               double var47 = var43 == 0 ? 0.55 : -0.55;
               double[] var50 = add(mul(var12, Math.cos(var45)), mul(var14, Math.sin(var45)));
               double[] var48 = add(mul(var12, -Math.sin(var45)), mul(var14, Math.cos(var45)));
               double[] var49 = add(mul(var50, Math.cos(var47)), mul(var13, Math.sin(var47)));
               quad(var11, var37, var49, var48, var40, var40, var43, var43 == 0 ? 1.0F : -1.0F, var4, var6);
            }
            break;
         case 2:
            double[] var36 = var1.a(0.0, -0.05 * var2, 0.0);
            double var39 = 0.25 * var2;
            byte var42 = 24;

            for (int var44 = 0; var44 < 24; var44++) {
               double var46 = (Math.PI * 2) * var44 / 24;
               double var24 = (Math.PI * 2) * (var44 + 1) / 24;
               double[] var26 = add(mul(var12, Math.cos(var46)), mul(var14, Math.sin(var46)));
               double[] var27 = add(mul(var12, Math.cos(var24)), mul(var14, Math.sin(var24)));
               double[] var28 = add(var36, mul(var26, var39));
               double[] var29 = add(var36, mul(var27, var39));
               double var10000 = 1.15;
               double[] var32 = add(add(var36, mul(var26, var39 * 1.138)), mul(var13, 0.24 * var2 * 1.15));
               double[] var33 = add(add(var36, mul(var27, var39 * 1.138)), mul(var13, 0.24 * var2 * 1.15));
               float var34 = (float)var44 / 24;
               float var35 = (float)(var44 + 1) / 24;
               tri(var11, var28, var34, 0.0F, var29, var35, 0.0F, var33, var35, 1.15F, var4, var6, 0.0F);
               tri(var11, var28, var34, 0.0F, var33, var35, 1.15F, var32, var34, 1.15F, var4, var6, 0.0F);
            }
            break;
         case 3:
            for (byte var17 = -1; var17 <= 1; var17 += 2) {
               double var18 = 0.28 * var17;
               double[] var20 = add(mul(var13, Math.cos(var18)), mul(var12, Math.sin(var18)));
               double[] var21 = add(mul(var12, Math.cos(var18)), mul(var13, -Math.sin(var18)));
               double[] var22 = add(var1.a(var17 * 0.15 * var2, 0.0, -0.02 * var2), mul(var20, 0.12 * var2));
               double[] var23 = mul(var21, var17);
               quad(var11, var22, var23, var20, 0.12 * var2, 0.13 * var2, 0.0F, 0.0F, var4, var6);
            }
      }

      flush("hats", var7, var0, var5, var8, var9);
   }

   private static void flush(String var0, boolean var1, int var2, float[] var3, float var4, float var5) {
      WorldFx.flush(var0, var1, var4x -> {
         var4x.setUniform1f("uTime", var4);
         var4x.setUniform1i("uStyle", var2);
         var4x.setUniform3f("uColor2", var3[0], var3[1], var3[2]);
         var4x.setUniform1f("uSpin", var5);
      });
   }

   private static void quad(
      Vec3 var0, double[] var1, double[] var2, double[] var3, double var4, double var6, float var8, float var9, float[] var10, float var11
   ) {
      double var12 = 1.35;
      var4 *= var12;
      var6 *= var12;
      float var14 = (float)var12;
      double[] var15 = add(add(var1, mul(var2, -var4)), mul(var3, -var6));
      double[] var16 = add(add(var1, mul(var2, var4)), mul(var3, -var6));
      double[] var17 = add(add(var1, mul(var2, var4)), mul(var3, var6));
      double[] var18 = add(add(var1, mul(var2, -var4)), mul(var3, var6));
      tri(var0, var15, -var14, -var14, var16, var14, -var14, var17, var14, var14, var10, var11, var8, var9);
      tri(var0, var15, -var14, -var14, var17, var14, var14, var18, -var14, var14, var10, var11, var8, var9);
   }

   private static void tri(
      Vec3 var0,
      double[] var1,
      float var2,
      float var3,
      double[] var4,
      float var5,
      float var6,
      double[] var7,
      float var8,
      float var9,
      float[] var10,
      float var11,
      float var12
   ) {
      tri(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, 0.0F);
   }

   private static void tri(
      Vec3 var0,
      double[] var1,
      float var2,
      float var3,
      double[] var4,
      float var5,
      float var6,
      double[] var7,
      float var8,
      float var9,
      float[] var10,
      float var11,
      float var12,
      float var13
   ) {
      vert(var0, var1, var2, var3, var10, var11, var12, var13);
      vert(var0, var4, var5, var6, var10, var11, var12, var13);
      vert(var0, var7, var8, var9, var10, var11, var12, var13);
   }

   private static void vert(Vec3 var0, double[] var1, float var2, float var3, float[] var4, float var5, float var6, float var7) {
      WorldFx.vertex((float)(var1[0] - var0.x), (float)(var1[1] - var0.y), (float)(var1[2] - var0.z), var2, var3, var4[0], var4[1], var4[2], var5, var6, var7);
   }

   private static double[] add(double[] var0, double[] var1) {
      return new double[]{var0[0] + var1[0], var0[1] + var1[1], var0[2] + var1[2]};
   }

   private static double[] mul(double[] var0, double var1) {
      return new double[]{var0[0] * var1, var0[1] * var1, var0[2] * var1};
   }

   private static int indexOf(String[] var0, String var1) {
      if (var1 != null) {
         for (int var2 = 0; var2 < var0.length; var2++) {
            if (var0[var2].equalsIgnoreCase(var1)) {
               return var2;
            }
         }
      }

      return -1;
   }

   public static float[] rgb(int var0) {
      return new float[]{(var0 >> 16 & 0xFF) / 255.0F, (var0 >> 8 & 0xFF) / 255.0F, (var0 & 0xFF) / 255.0F};
   }
}
