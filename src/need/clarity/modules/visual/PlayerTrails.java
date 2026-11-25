package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.render.worldfx.WorldFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class PlayerTrails extends ModuleBase {
   public static final String[] a;
   private static final int b = 4;
   private static final float c = 1.4F;
   private static final long d = System.nanoTime();
   private final Map<Integer, ArrayDeque<PlayerTrailSample>> e;
   private final WorldRenderEvent$Listener f;
   private double[] g;
   private double[] h;
   private double[] i;
   private double[] j;
   private float[] k;
   private float[] l;
   private float[] m;
   private float[] n;

   public PlayerTrails() {
      super("Player Trails", "Visual");
      this.e = new HashMap<>();
      this.f = this::a;
      this.g = new double[64];
      this.h = new double[64];
      this.i = new double[64];
      this.j = new double[64];
      this.k = new float[256];
      this.l = new float[256];
      this.m = new float[256];
      this.n = new float[256];
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.f);
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.f);
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.f);
      this.e.clear();
   }

   private float a() {
      int var10 = this.getSetting("Length", 30);
      return Math.max(5, var10) / 20.0F;
   }

   private double b() {
      return this.getSetting("Height", 0.1F).floatValue();
   }

   private boolean a(AbstractClientPlayer var1, Minecraft var2) {
      if (var1.isAlive() && !var1.isSpectator()) {
         boolean var17;
         if (var1 == var2.player) {
            var17 = this.getSetting("Self", true);
         } else {
            var17 = this.getSetting("Others", true);
         }

         return var17;
      } else {
         return false;
      }
   }

   @Override
   public void onTick() {
      Minecraft var14 = Minecraft.getInstance();
      if (var14.level != null && var14.player != null) {
         long var15 = System.nanoTime();
         long var17 = (long)(this.a() * 1.0E9);
         double var19 = this.b();
         HashSet var50 = new HashSet();
         HashSet var21 = var50;

         for (AbstractClientPlayer var23 : var14.level.players()) {
            if (this.a(var23, var14)) {
               int var24 = var23.getId();
               var21.add(var24);
               ArrayDeque<PlayerTrailSample> var25 = this.e.computeIfAbsent(var24, var0 -> new ArrayDeque<>());
               double var26 = var23.getX();
               double var28 = var23.getY() + var19;
               double var30 = var23.getZ();
               PlayerTrailSample var32 = var25.peekFirst();
               if (var32 == null || a(var32.a - var26) + a(var32.b - var28) + a(var32.c - var30) > 9.0E-4) {
                  PlayerTrailSample var122 = new PlayerTrailSample(var26, var28, var30, var15);
                  var25.addFirst(var122);
               }

               while (!var25.isEmpty() && var15 - var25.peekLast().d > var17) {
                  var25.removeLast();
               }

               while (var25.size() > 120) {
                  var25.removeLast();
               }
            }
         }

         this.e.keySet().removeIf(var1 -> {
            boolean var5;
            if (!var21.contains(var1)) {
               var5 = true;
            } else {
               var5 = false;
            }

            return var5;
         });
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled() && !this.e.isEmpty()) {
         Minecraft var12 = Minecraft.getInstance();
         if (var12.level != null) {
            String var15 = this.getSetting("Style", "Energy");
            byte var16 = -1;
            int var473 = var15.hashCode() ^ 1991564707;
            switch (OpaqueControlFlow.transformSwitchKey(var473)) {
               case 3865219:
                  if (var15.equals("Ribbon")) {
                     var16 = 0;
                  }
                  break;
               case 6424009:
                  if (var15.equals("Lightning")) {
                     var16 = 1;
                  }
                  break;
               case 49514277:
                  if (var15.equals("Aurora")) {
                     var16 = 4;
                  }
                  break;
               case 55335502:
                  if (var15.equals("Comet")) {
                     var16 = 2;
                  }
                  break;
               case 96309309:
                  if (var15.equals("Silk")) {
                     var16 = 5;
                  }
                  break;
               case 97674720:
                  if (var15.equals("Wind")) {
                     var16 = 3;
                  }
                  break;
               case 105482917:
                  if (var15.equals("Ethereal")) {
                     var16 = 6;
                  }
            }

            var473 = var16 ^ 1358253956;

            byte var14;
            byte var228 = var14 = switch (OpaqueControlFlow.transformSwitchKey(var473)) {
               case 215685856 -> 4;
               case 215685860 -> 2;
               case 215685862 -> 3;
               case 215685882 -> 1;
               case 215685884 -> 6;
               case 215685885 -> 5;
               case 215685886 -> 7;
               default -> 0;
            };
            String var462 = this.getSetting("Color Mode", "Custom");
            float[] var463 = d(ThemeColors.resolveRgb(this.getSetting("Colour", "#00AAFF"), 43775, false));
            float[] var17 = d(ThemeColors.resolveRgb(this.getSetting("Second Colour", "#B45CFF"), 11820287, true));
            float var18 = Math.max(0.02F, this.getSetting("Trail Width", 0.3F));
            if (var14 == 2) {
               var18 *= 1.6F;
            }

            if (var14 == 4 || var14 == 7) {
               var18 *= 1.8F;
            }

            float var19 = a(this.getSetting("Opacity", 0.9F), 0.0F, 1.0F);
            float var10000 = Math.max(0.0F, this.getSetting("Speed", 1.0F));
            boolean var21 = this.getSetting("Through Walls", false);
            double var104 = (System.nanoTime() - d) / 1.0E9;
            double var312 = var10000;
            float var22 = (float)(var104 * var312 % 3600.0);
            float var23 = this.a();
            long var24 = System.nanoTime();
            Vec3 var26 = ClarityRenderUtils.getCameraPos();
            double var27 = this.b();
            WorldFx.begin();

            for (AbstractClientPlayer var30 : var12.level.players()) {
               ArrayDeque<PlayerTrailSample> var31 = this.e.get(var30.getId());
               if (var31 != null && !var31.isEmpty() && this.a(var30, var12)) {
                  this.b(var31.size() + 1);
                  double var475 = var30.xo + (var30.getX() - var30.xo) * var2;
                  double var35 = var30.yo + (var30.getY() - var30.yo) * var2 + var27;
                  double var37 = var30.zo + (var30.getZ() - var30.zo) * var2;
                  double[] var157 = this.g;
                  double var343 = var475 - var26.x;
                  var157[0] = var343;
                  double var347 = var35 - var26.y;
                  this.h[0] = var347;
                  double var351 = var37 - var26.z;
                  this.i[0] = var351;
                  double var353 = 0.0;
                  this.j[0] = var353;
                  byte var467 = 1;

                  for (PlayerTrailSample var40 : var31) {
                     double var41 = (var24 - var40.d) / 1.0E9 / var23;
                     if (var41 >= 1.0) {
                        break;
                     }

                     double var43 = var40.a - var26.x;
                     double var45 = var40.b - var26.y;
                     double var47 = var40.c - var26.z;
                     if (var467 != 1 || !(a(var43 - this.g[0]) + a(var45 - this.h[0]) + a(var47 - this.i[0]) < 4.0E-4)) {
                        this.g[var467] = var43;
                        this.h[var467] = var45;
                        this.i[var467] = var47;
                        this.j[var467] = Math.max(var41, this.j[var467 - 1] + 1.0E-4);
                        var467 += 1;
                     }
                  }

                  if (var467 >= 2) {
                     int var287 = this.a((int)var467);
                     float var461 = c(var30.getId());
                     this.a(var287, var18, var14, var462, var463, var17, var22, var461);
                  }
               }
            }

            if (!WorldFx.isEmpty()) {
               WorldFx.flush("trail", var21, var3 -> {
                  var3.setUniform1f("uTime", var22);
                  var3.setUniform1i("uStyle", var14);
                  var3.setUniform1f("uOpacity", var19);
               });
            }
         }
      }
   }

   private int a(int var1) {
      int var18 = (var1 - 1) * 4 + 1;
      if (this.k.length < var18) {
         this.k = new float[var18 * 2];
         this.l = new float[var18 * 2];
         this.m = new float[var18 * 2];
         this.n = new float[var18 * 2];
      }

      int var19 = 0;

      for (int var20 = 0; var20 < var1 - 1; var20++) {
         int var21 = Math.max(var20 - 1, 0);
         int var22 = var20 + 1;
         int var23 = Math.min(var20 + 2, var1 - 1);

         for (int var24 = 0; var24 < 4; var24++) {
            double var25 = var24 / 4.0;
            double var27 = var25 * var25;
            double var29 = var27 * var25;
            this.k[var19] = (float)a(this.g[var21], this.g[var20], this.g[var22], this.g[var23], var25, var27, var29);
            this.l[var19] = (float)a(this.h[var21], this.h[var20], this.h[var22], this.h[var23], var25, var27, var29);
            this.m[var19] = (float)a(this.i[var21], this.i[var20], this.i[var22], this.i[var23], var25, var27, var29);
            this.n[var19] = (float)(this.j[var20] + (this.j[var22] - this.j[var20]) * var25);
            var19++;
         }
      }

      this.k[var19] = (float)this.g[var1 - 1];
      this.l[var19] = (float)this.h[var1 - 1];
      this.m[var19] = (float)this.i[var1 - 1];
      this.n[var19] = (float)this.j[var1 - 1];
      return var19 + 1;
   }

   private static double a(double var0, double var2, double var4, double var6, double var8, double var10, double var12) {
      return 0.5
         * (2.0 * var2 + (-var0 + var4) * var8 + (2.0 * var0 - 5.0 * var2 + 4.0 * var4 - var6) * var10 + (-var0 + 3.0 * var2 - 3.0 * var4 + var6) * var12);
   }

   private void a(int var1, float var2, int var3, String var4, float[] var5, float[] var6, float var7, float var8) {
      float var17 = 0.0F;
      float var18 = 1.0F;
      float var19 = 0.0F;
      float var20 = 0.0F;
      float[] var21 = new float[3];
      float[] var22 = new float[3];
      float[] var23 = new float[3];
      float[] var24 = new float[3];
      float[] var25 = new float[3];
      float[] var26 = new float[3];
      float var27 = 0.0F;

      for (int var28 = 0; var28 < var1; var28++) {
         if (var28 > 0) {
            var20 += (float)Math.sqrt(
               a((double)(this.k[var28] - this.k[var28 - 1])) + a((double)(this.l[var28] - this.l[var28 - 1])) + a((double)(this.m[var28] - this.m[var28 - 1]))
            );
         }

         int var29 = Math.max(var28 - 1, 0);
         int var30 = Math.min(var28 + 1, var1 - 1);
         float var31 = this.k[var30] - this.k[var29];
         float var32 = this.l[var30] - this.l[var29];
         float var33 = this.m[var30] - this.m[var29];
         float var34 = this.k[var28];
         float var35 = this.l[var28];
         float var36 = this.m[var28];
         float var37 = var32 * var36 - var33 * var35;
         float var38 = var33 * var34 - var31 * var36;
         float var39 = var31 * var35 - var32 * var34;
         float var40 = (float)Math.sqrt(var37 * var37 + var38 * var38 + var39 * var39);
         float var361;
         float var362;
         float var363;
         if (var40 > 1.0E-6F) {
            var361 = var37 / var40;
            var362 = var38 / var40;
            var363 = var39 / var40;
            var17 = var361;
            var18 = var362;
            var19 = var363;
         } else {
            var361 = var17;
            var362 = var18;
            var363 = var19;
         }

         float var41 = this.n[var28];
         float var42 = var2 * 0.5F * (1.0F - 0.55F * var41) * 1.4F;
         float var247 = this.k[var28] + var361 * var42;
         var23[0] = var247;
         float var251 = this.l[var28] + var362 * var42;
         var23[1] = var251;
         float var255 = this.m[var28] + var363 * var42;
         var23[2] = var255;
         float var259 = this.k[var28] - var361 * var42;
         var24[0] = var259;
         float var263 = this.l[var28] - var362 * var42;
         var24[1] = var263;
         float var267 = this.m[var28] - var363 * var42;
         var24[2] = var267;
         a(var4, var5, var6, var41, var20, var7, var8, var26);
         if (var28 > 0) {
            float var43 = this.n[var28 - 1];
            a(var21, var43, 1.4F, var25, var27, var8);
            a(var22, var43, -1.4F, var25, var27, var8);
            a(var23, var41, 1.4F, var26, var20, var8);
            a(var22, var43, -1.4F, var25, var27, var8);
            a(var24, var41, -1.4F, var26, var20, var8);
            a(var23, var41, 1.4F, var26, var20, var8);
         }

         System.arraycopy(var23, 0, var21, 0, 3);
         System.arraycopy(var24, 0, var22, 0, 3);
         System.arraycopy(var26, 0, var25, 0, 3);
         var27 = var20;
      }
   }

   private static void a(float[] var0, float var1, float var2, float[] var3, float var4, float var5) {
      WorldFx.vertex(var0[0], var0[1], var0[2], var1, var2, var3[0], var3[1], var3[2], 1.0F, var4, var5);
   }

   private static void a(String var0, float[] var1, float[] var2, float var3, float var4, float var5, float var6, float[] var7) {
      byte var15 = -1;
      int var73 = var0.hashCode() ^ 1155167918;
      switch (OpaqueControlFlow.transformSwitchKey(var73)) {
         case 93991014:
            if (var0.equals("Rainbow")) {
               var15 = 1;
            }
            break;
         case 116495604:
            if (var0.equals("Gradient")) {
               var15 = 0;
            }
      }

      var73 = var15 ^ 1046552295;
      switch (OpaqueControlFlow.transformSwitchKey(var73)) {
         case 148641212:
            a(var4 * 0.07F - var5 * 0.25F + var6, 0.75F, 1.0F, var7);
            break;
         case 148641214:
            for (int var16 = 0; var16 < 3; var16++) {
               var7[var16] = var1[var16] + (var2[var16] - var1[var16]) * var3;
            }
            break;
         default:
            float var53 = var1[0];
            var7[0] = var53;
            float var55 = var1[1];
            var7[1] = var55;
            float var57 = var1[2];
            var7[2] = var57;
      }
   }

   private void b(int var1) {
      if (this.g.length < var1) {
         int var4 = var1 * 2;
         this.g = new double[var4];
         this.h = new double[var4];
         this.i = new double[var4];
         this.j = new double[var4];
      }
   }

   private static float c(int var0) {
      float var3 = var0 * 0.6180339F;
      return var3 - (float)Math.floor(var3);
   }

   private static double a(double var0) {
      return var0 * var0;
   }

   private static float a(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static float[] d(int var0) {
      float[] var5 = new float[3];
      float var11 = (var0 >> 16 & 0xFF) / 255.0F;
      var5[0] = var11;
      float var16 = (var0 >> 8 & 0xFF) / 255.0F;
      var5[1] = var16;
      float var20 = (var0 & 0xFF) / 255.0F;
      var5[2] = var20;
      return var5;
   }

   private static void a(float var0, float var1, float var2, float[] var3) {
      float var81 = var0 - (float)Math.floor(var0);
      float var12 = Math.abs(var81 * 6.0F - 3.0F) - 1.0F;
      float var13 = 2.0F - Math.abs(var81 * 6.0F - 2.0F);
      float var14 = 2.0F - Math.abs(var81 * 6.0F - 4.0F);
      float var51 = var2 * (1.0F - var1 + var1 * a(var12, 0.0F, 1.0F));
      var3[0] = var51;
      float var53 = var2 * (1.0F - var1 + var1 * a(var13, 0.0F, 1.0F));
      var3[1] = var53;
      float var55 = var2 * (1.0F - var1 + var1 * a(var14, 0.0F, 1.0F));
      var3[2] = var55;
   }

   static {
      String[] var3 = new String[8];
      String var2 = "Energy";
      var3[0] = var2;
      String var13 = "Ribbon";
      var3[1] = var13;
      String var14 = "Lightning";
      var3[2] = var14;
      String var15 = "Comet";
      var3[3] = var15;
      String var16 = "Wind";
      var3[4] = var16;
      String var17 = "Aurora";
      var3[5] = var17;
      String var18 = "Silk";
      var3[6] = var18;
      String var19 = "Ethereal";
      var3[7] = var19;
      a = var3;
   }
}
