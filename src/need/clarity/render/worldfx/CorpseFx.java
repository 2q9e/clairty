package need.clarity.render.worldfx;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import need.clarity.render.sky.SkyShaderRenderer;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

public final class CorpseFx {
   private static final float LIFE = 2.1F;
   private static final float CUT = 0.32F;
   private static final CorpseFx$Slot[] SLOTS = new CorpseFx$Slot[]{new CorpseFx$Slot(), new CorpseFx$Slot(), new CorpseFx$Slot(), new CorpseFx$Slot()};
   private static final List<CorpseFx$Corpse> corpses = new ArrayList<>();
   private static int counter = 0;

   private CorpseFx() {
   }

   public static CorpseFx$Slot acquire(int var0, int var1) {
      CorpseFx$Slot var2 = null;

      for (CorpseFx$Slot var6 : SLOTS) {
         boolean var7 = false;
         Iterator var8 = corpses.iterator();

         while (var8.hasNext()) {
            if (((CorpseFx$Corpse)var8.next()).slot == var6) {
               var7 = true;
               break;
            }
         }

         if (!var7) {
            var2 = var6;
            break;
         }
      }

      if (var2 == null) {
         var2 = corpses.get(0).slot;
         corpses.remove(0);
      }

      if (var2.fbo == 0 || var2.w != var0 || var2.h != var1) {
         if (var2.tex == 0) {
            var2.tex = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         int var9 = GL11.glGetInteger(32873);
         GlStateManager._bindTexture(var2.tex);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 33085, 0);
         int var10 = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 32856, var0, var1, 0, 6408, 5121, (ByteBuffer)null);
         GL15.glBindBuffer(35052, var10);
         GlStateManager._bindTexture(var9);
         if (var2.fbo == 0) {
            var2.fbo = GL30.glGenFramebuffers();
         }

         int var11 = GL11.glGetInteger(36006);
         GL30.glBindFramebuffer(36160, var2.fbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, var2.tex, 0);
         GL30.glBindFramebuffer(36160, var11);
         var2.w = var0;
         var2.h = var1;
      }

      return var2;
   }

   public static int fbo(CorpseFx$Slot var0) {
      return var0.fbo;
   }

   public static void add(CorpseFx$Slot var0, double[] var1, double[] var2, double[] var3, double var4, int var6) {
      corpses.add(new CorpseFx$Corpse(var0, var1, var2, var3, var4, System.nanoTime(), var6, counter++ * 0.6180339F % 1.0F, null, null));
   }

   public static void addAnchored(CorpseFx$Slot var0, double[] var1, double var2, double var4, double var6, double var8, double var10, int var12) {
      corpses.add(
         new CorpseFx$Corpse(
            var0,
            new double[3],
            new double[3],
            new double[3],
            var10,
            System.nanoTime(),
            var12,
            counter++ * 0.6180339F % 1.0F,
            var1,
            new double[]{var2, var4, var6, var8}
         )
      );
   }

   private static void place(CorpseFx$Corpse var0) {
      if (var0.anchor != null) {
         float[] var1 = new float[3];
         float[] var2 = new float[3];
         float[] var3 = new float[3];
         SkyShaderRenderer.cameraAxes(var1, var2, var3);
         double var4 = var0.box[0];
         double var6 = var0.box[1];
         double var8 = var0.box[2];
         double var10 = var0.box[3];

         for (int var12 = 0; var12 < 3; var12++) {
            var0.o[var12] = var0.anchor[var12] + var1[var12] * (var4 - var8 / 2.0) + var2[var12] * (var6 - var10 / 2.0);
            var0.u[var12] = var1[var12] * var8;
            var0.v[var12] = var2[var12] * var10;
         }
      }
   }

   public static boolean isEmpty() {
      return corpses.isEmpty();
   }

   public static void render(float[] var0, float[] var1, boolean var2) {
      long var3 = System.nanoTime();
      corpses.removeIf(var2x -> (var3 - var2x.t) / 1.0E9 > 2.1F);
      if (!corpses.isEmpty()) {
         Vec3 var5 = ClarityRenderUtils.getCameraPos();
         float var6 = (float)(var3 / 1.0E9 % 3600.0);

         for (CorpseFx$Corpse var8 : corpses) {
            float var9 = (float)((var3 - var8.t) / 1.0E9);
            place(var8);
            WorldFx.begin();
            emit(var8, var9, var5);
            if (!WorldFx.isEmpty()) {
               WorldFx.flushTextured("corpse", var2, var8.slot.tex, var3x -> {
                  var3x.setUniform1i("uTex", 0);
                  var3x.setUniform3f("uColor1", var0[0], var0[1], var0[2]);
                  var3x.setUniform3f("uColor2", var1[0], var1[1], var1[2]);
                  var3x.setUniform1f("uTime", var6);
               });
            }
         }
      }
   }

   private static void emit(CorpseFx$Corpse var0, float var1, Vec3 var2) {
      double[] var3 = var0.u;
      double[] var4 = var0.v;
      double[] var5 = norm(cross(var3, var4));
      double var6 = Math.max(0.0F, var1 - 0.32F);
      float var8 = (float)(1.0 - smooth(1.75, 2.1F, var1));
      float var9 = var0.style == 2 ? (float)smooth(0.75, 1.6, var1) : (float)smooth(1.0, 1.95, var1);
      if (var0.style == 2) {
         byte var47 = 3;
         int var48 = 0;

         for (int var49 = 0; var49 < 5; var49++) {
            for (int var51 = 0; var51 < 3; var51++) {
               for (int var52 = 0; var52 < 2; var48++) {
                  double var53 = (double)var51 / 3;
                  double var54 = (double)(var51 + 1) / 3;
                  double var59 = (double)var49 / 5;
                  double var62 = (double)(var49 + 1) / 5;
                  double[][] var63 = (var51 + var49 + var52 & 1) == 0
                     ? (
                        var52 == 0
                           ? new double[][]{{var53, var59}, {var54, var59}, {var54, var62}}
                           : new double[][]{{var53, var59}, {var54, var62}, {var53, var62}}
                     )
                     : (
                        var52 == 0
                           ? new double[][]{{var53, var59}, {var54, var59}, {var53, var62}}
                           : new double[][]{{var54, var59}, {var54, var62}, {var53, var62}}
                     );
                  double var65 = (var63[0][0] + var63[1][0] + var63[2][0]) / 3.0;
                  double var66 = (var63[0][1] + var63[1][1] + var63[2][1]) / 3.0;
                  double var67 = hash(var48 * 1.7 + var0.seed * 13.0F);
                  double var69 = hash(var48 * 3.1 + var0.seed * 7.0F);
                  double var71 = hash(var48 * 5.3 + 2.0);
                  double var35 = Math.max(0.0, var1 - 0.25);
                  double[] var10000 = norm(add(mul(var3, var65 - 0.5), mul(var4, var66 - 0.5)));
                  double var72 = 1.3 + 1.6 * var67;
                  double var73 = (1.0 - Math.exp(-2.2 * var35)) / 2.2;
                  double[] var74 = add(add(mul(var10000, var72 * var73), mul(var5, (var69 - 0.5) * 1.6 * var73)), new double[]{0.0, -3.5 * var35 * var35, 0.0});
                  double var43 = (var71 - 0.5) * 9.0 * var35;
                  double var45 = 1.0 - 0.35 * smooth(0.6, 1.6, var1);
                  poly(var0, var63, var74, var43, var45, var5, var2, var8, var9, null, 0.0, true);
                  var52++;
               }
            }
         }

         if (var1 > 0.15 && var1 < 0.6) {
            float var50 = (float)(1.0 - smooth(0.25, 0.6, var1)) * (float)smooth(0.15, 0.25, var1);
            streak(var0, new double[]{0.15, 0.2}, new double[]{0.85, 0.8}, 0.05, var50, var2);
            streak(var0, new double[]{0.85, 0.2}, new double[]{0.15, 0.8}, 0.05, var50, var2);
         }
      } else {
         double var10 = var0.style == 0 ? 0.55 + (var0.seed - 0.5) * 0.4 : 0.0;
         double[] var12 = new double[]{Math.cos(var10), Math.sin(var10)};
         double[] var13 = new double[]{-var12[1], var12[0]};
         double[] var14 = new double[]{0.5, var0.style == 0 ? 0.5 : 0.52};
         double[][] var15 = new double[][]{{0.0, 0.0}, {1.0, 0.0}, {1.0, 1.0}, {0.0, 1.0}};
         double var16 = smooth(0.0, 0.55, var6);
         boolean var18 = var1 >= 0.32F;

         for (byte var19 = -1; var19 <= 1; var19 += 2) {
            double[][] var20 = clip(var15, var13, var14, var19);
            if (var20.length >= 3) {
               double[] var22;
               double var23;
               if (var0.style == 0) {
                  var22 = add(
                     mul(var3, var13[0] * var19 * 0.16 * var16 + var12[0] * var19 * 0.1 * var16),
                     mul(var4, var13[1] * var19 * 0.16 * var16 + var12[1] * var19 * 0.1 * var16)
                  );
                  var23 = var19 * 0.55 * var16;
               } else {
                  double var25 = var19 > 0 ? 0.45 * var16 : 0.0;
                  var22 = add(mul(var3, var25), mul(var4, var19 > 0 ? 0.02 * var16 : -0.03 * var16));
                  var23 = var19 > 0 ? -0.9 * var16 : 0.0;
               }

               double var64 = var19 <= 0 && var0.style != 0 ? 1.0 * var6 * var6 : 3.25 * var6 * var6;
               double[] var21 = add(var22, new double[]{0.0, -var64, 0.0});
               double var27 = Double.MAX_VALUE;

               for (double[] var32 : var20) {
                  double[] var33 = world(var0, var32);
                  var27 = Math.min(var27, var33[1]);
               }

               if (var27 + var21[1] < var0.ground) {
                  var21[1] = var0.ground - var27;
               }

               poly(var0, var20, var21, var23, 1.0, var5, var2, var8, var9, var18 ? var13 : null, dot2(var13, var14), false);
            }
         }

         if (var18 && var6 < 0.7) {
            for (int var55 = 0; var55 < 22; var55++) {
               double var57 = hash(var55 * 2.3 + var0.seed * 17.0F);
               double var61 = hash(var55 * 4.7 + var0.seed * 5.0F);
               double var24 = hash(var55 * 7.9 + 1.0);
               double var26 = var6 - var24 * 0.08;
               if (!(var26 <= 0.0)) {
                  double var28 = (var57 - 0.5) * 1.1;
                  double var68 = var61 < 0.5 ? -1.0 : 1.0;
                  double var70 = 0.6 + 0.9 * var61;
                  double var34 = var13[0] * var68 * var70 + var12[0] * (var24 - 0.5) * 0.8;
                  double var36 = var13[1] * var68 * var70 + var12[1] * (var24 - 0.5) * 0.8;
                  double var38 = var14[0] + var12[0] * var28 + var34 * var26;
                  double var40 = var14[1] + var12[1] * var28 + var36 * var26 - 1.6 * var26 * var26;
                  double var42 = var38 - var34 * 0.045;
                  double var44 = var40 - (var36 - 3.2 * var26) * 0.045;
                  float var46 = (float)(1.0 - smooth(0.15, 0.7, var6)) * var8;
                  streak(var0, new double[]{var42, var44}, new double[]{var38, var40}, 0.012, var46, var2);
               }
            }
         }

         if (var1 > 0.19999999284744263 && var1 < 0.6199999928474427) {
            float var56 = (float)(smooth(0.19999999284744263, 0.32F, var1) * (1.0 - smooth(0.3699999928474426, 0.6199999928474427, var1)));
            double[] var58 = new double[]{var14[0] - var12[0] * 0.85, var14[1] - var12[1] * 0.85};
            double[] var60 = new double[]{var14[0] + var12[0] * 0.85, var14[1] + var12[1] * 0.85};
            streak(var0, var58, var60, 0.045, var56, var2);
         }
      }
   }

   private static void poly(
      CorpseFx$Corpse var0,
      double[][] var1,
      double[] var2,
      double var3,
      double var5,
      double[] var7,
      Vec3 var8,
      float var9,
      float var10,
      double[] var11,
      double var12,
      boolean var14
   ) {
      int var15 = var1.length;
      double[][] var16 = new double[var15][];
      double[] var17 = new double[]{0.0, 0.0, 0.0};

      for (int var18 = 0; var18 < var15; var18++) {
         var16[var18] = world(var0, var1[var18]);
         var17 = add(var17, var16[var18]);
      }

      var17 = mul(var17, 1.0 / var15);

      for (int var21 = 0; var21 < var15; var21++) {
         double[] var19 = mul(sub(var16[var21], var17), var5);
         var16[var21] = add(add(var17, rotate(var19, var7, var3)), var2);
      }

      for (int var22 = 1; var22 < var15 - 1; var22++) {
         v(var16[0], var1[0], var8, var9, var10, var11, var12, var14);
         v(var16[var22], var1[var22], var8, var9, var10, var11, var12, var14);
         v(var16[var22 + 1], var1[var22 + 1], var8, var9, var10, var11, var12, var14);
      }
   }

   private static void v(double[] var0, double[] var1, Vec3 var2, float var3, float var4, double[] var5, double var6, boolean var8) {
      float var9 = !var8 && var5 != null ? (float)(dot2(var5, var1) - var6) : 99.0F;
      WorldFx.vertex(
         (float)(var0[0] - var2.x), (float)(var0[1] - var2.y), (float)(var0[2] - var2.z), (float)var1[0], (float)var1[1], 1.0F, 1.0F, 1.0F, var3, var4, var9
      );
   }

   private static void streak(CorpseFx$Corpse var0, double[] var1, double[] var2, double var3, float var5, Vec3 var6) {
      double[] var7 = world(var0, var1);
      double[] var8 = world(var0, var2);
      double[] var10000 = sub(var8, var7);
      double[] var10 = norm(cross(var0.u, var0.v));
      double[] var11 = mul(norm(cross(var10000, var10)), var3 * Math.sqrt(dot(var0.u, var0.u)));
      double[] var12 = mul(var10, -0.03);
      double[][] var13 = new double[][]{add(sub(var7, var11), var12), add(sub(var8, var11), var12), add(add(var8, var11), var12), add(add(var7, var11), var12)};
      double[][] var14 = new double[][]{{-1.0, -1.0}, {1.0, -1.0}, {1.0, 1.0}, {-1.0, 1.0}};

      for (int var19 : new int[]{0, 1, 2, 0, 2, 3}) {
         WorldFx.vertex(
            (float)(var13[var19][0] - var6.x),
            (float)(var13[var19][1] - var6.y),
            (float)(var13[var19][2] - var6.z),
            (float)var14[var19][0],
            (float)var14[var19][1],
            1.0F,
            1.0F,
            1.0F,
            var5,
            0.0F,
            -100.0F
         );
      }
   }

   private static double[] world(CorpseFx$Corpse var0, double[] var1) {
      return add(add(var0.o, mul(var0.u, var1[0])), mul(var0.v, var1[1]));
   }

   private static double[][] clip(double[][] var0, double[] var1, double[] var2, int var3) {
      ArrayList<double[]> var4 = new ArrayList<>();
      double var5 = dot2(var1, var2);

      for (int var7 = 0; var7 < var0.length; var7++) {
         double[] var8 = var0[var7];
         double[] var9 = var0[(var7 + 1) % var0.length];
         double var10 = var3 * (dot2(var1, var8) - var5);
         double var12 = var3 * (dot2(var1, var9) - var5);
         if (var10 >= 0.0) {
            var4.add(var8);
         }

         if (var10 >= 0.0 != var12 >= 0.0) {
            double var14 = var10 / (var10 - var12);
            var4.add(new double[]{var8[0] + (var9[0] - var8[0]) * var14, var8[1] + (var9[1] - var8[1]) * var14});
         }
      }

      return var4.toArray(new double[0][]);
   }

   private static double[] rotate(double[] var0, double[] var1, double var2) {
      double var4 = Math.cos(var2);
      double var6 = Math.sin(var2);
      double[] var8 = cross(var1, var0);
      double var9 = dot(var1, var0);
      return new double[]{
         var0[0] * var4 + var8[0] * var6 + var1[0] * var9 * (1.0 - var4),
         var0[1] * var4 + var8[1] * var6 + var1[1] * var9 * (1.0 - var4),
         var0[2] * var4 + var8[2] * var6 + var1[2] * var9 * (1.0 - var4)
      };
   }

   private static double smooth(double var0, double var2, double var4) {
      double var6 = Math.max(0.0, Math.min(1.0, (var4 - var0) / (var2 - var0)));
      return var6 * var6 * (3.0 - 2.0 * var6);
   }

   private static double hash(double var0) {
      double var2 = Math.sin(var0 * 127.1) * 43758.5453;
      return var2 - Math.floor(var2);
   }

   private static double dot2(double[] var0, double[] var1) {
      return var0[0] * var1[0] + var0[1] * var1[1];
   }

   private static double dot(double[] var0, double[] var1) {
      return var0[0] * var1[0] + var0[1] * var1[1] + var0[2] * var1[2];
   }

   private static double[] add(double[] var0, double[] var1) {
      return new double[]{var0[0] + var1[0], var0[1] + var1[1], var0[2] + var1[2]};
   }

   private static double[] sub(double[] var0, double[] var1) {
      return new double[]{var0[0] - var1[0], var0[1] - var1[1], var0[2] - var1[2]};
   }

   private static double[] mul(double[] var0, double var1) {
      return new double[]{var0[0] * var1, var0[1] * var1, var0[2] * var1};
   }

   private static double[] cross(double[] var0, double[] var1) {
      return new double[]{var0[1] * var1[2] - var0[2] * var1[1], var0[2] * var1[0] - var0[0] * var1[2], var0[0] * var1[1] - var0[1] * var1[0]};
   }

   private static double[] norm(double[] var0) {
      double var1 = Math.sqrt(dot(var0, var0));
      return var1 < 1.0E-9 ? new double[]{0.0, 0.0, 1.0} : mul(var0, 1.0 / var1);
   }
}
