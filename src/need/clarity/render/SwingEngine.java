package need.clarity.render;

import java.util.Arrays;
import need.clarity.util.OpaqueControlFlow;

public final class SwingEngine {
   public static final int X = 0;
   public static final int Y = 1;
   public static final int Z = 2;
   public static final int YAW = 3;
   public static final int ROLL = 4;
   public static final int CHOP = 5;
   public static final int FLIP = 6;
   public static final int N = 7;
   public static final String[] MODES;
   private static final float COMBO_WINDOW = 0.75F;
   private static final float RETURN_TIME = 0.35F;
   public static final float[] pose = new float[7];
   private static final float[] vel = new float[7];
   private static final float[] target = new float[7];
   private static final float[] from = new float[7];
   private static final float[] to = new float[7];
   private static String mode = "";
   private static float lastP = 0.0F;
   private static int combo = 0;
   private static float sinceEnd = 99.0F;
   private static boolean swinging = false;
   private static float momentum = 0.0F;
   private static float spin = 0.0F;
   private static float whirl = 0.0F;
   private static float time = 0.0F;

   private SwingEngine() {
   }

   public static void step(String var0, float var1, float var2, float var3) {
      if (!var0.equals(mode)) {
         reset();
         mode = var0;
      }

      float var184 = Math.max(0.0F, Math.min(var2, 0.05F));
      time += var184;
      boolean var92;
      if ((!(var1 > 0.001F) || !(lastP <= 0.001F)) && (!(var1 < lastP - 0.25F) || !(var1 > 0.0F))) {
         var92 = false;
      } else {
         var92 = true;
      }

      if (var92) {
         boolean var36;
         if (!swinging && !(sinceEnd < 0.75F)) {
            var36 = false;
         } else {
            var36 = true;
         }

         int var93;
         if (var36) {
            var93 = combo + 1;
         } else {
            var93 = 0;
         }

         combo = var93;
         swinging = true;
         float[] var147 = from;
         System.arraycopy(pose, 0, var147, 0, 7);
         if ("Momentum".equals(mode)) {
            momentum = Math.min(6.0F, momentum + 1.0F);
         }

         if ("Whirlwind".equals(mode)) {
            whirl += 90.0F;
         }
      }

      if (swinging && var1 <= 0.001F && !var92) {
         swinging = false;
         sinceEnd = 0.0F;
      }

      if (!swinging) {
         sinceEnd += var184;
      }

      lastP = var1;
      compute(var1, var184, 0.75F + 0.5F * var3);

      for (byte var185 = 5; var185 <= 6; var185 += 1) {
         while (pose[var185] - target[var185] > 180.0F) {
            float[] var86 = pose;
            float var165 = var86[var185] - 360.0F;
            var86[var185] = var165;
         }

         while (pose[var185] - target[var185] < -180.0F) {
            float[] var91 = pose;
            float var168 = var91[var185] + 360.0F;
            var91[var185] = var168;
         }
      }

      boolean var186 = "Smooth".equals(mode);
      float var65;
      if (var186) {
         var65 = 20.0F;
      } else {
         var65 = 34.0F;
      }

      float var11 = var65;
      float var67;
      if (var186) {
         var67 = 0.55F;
      } else {
         var67 = 0.82F;
      }

      float var12 = var67;
      int var121 = (int)Math.ceil(var184 * 240.0F);
      int var13 = Math.max(1, var121);
      float var14 = var184 / var13;

      for (int var15 = 0; var15 < var13; var15++) {
         for (int var16 = 0; var16 < 7; var16++) {
            float var10000 = var11 * var11 * (target[var16] - pose[var16]) - 2.0F * var12 * var11 * vel[var16];
            float[] var80 = vel;
            float var159 = var80[var16];
            float var174 = var10000 * var14;
            float var160 = var159 + var174;
            var80[var16] = var160;
            float[] var81 = pose;
            float var162 = var81[var16] + vel[var16] * var14;
            var81[var16] = var162;
         }
      }
   }

   public static void reset() {
      Arrays.fill(pose, 0.0F);
      Arrays.fill(vel, 0.0F);
      Arrays.fill(target, 0.0F);
      Arrays.fill(from, 0.0F);
      Arrays.fill(to, 0.0F);
      combo = 0;
      sinceEnd = 99.0F;
      swinging = false;
      lastP = 0.0F;
      momentum = 0.0F;
      spin = 0.0F;
      whirl = 0.0F;
   }

   public static boolean handles(String var0) {
      String[] var3 = MODES;
      int var4 = var3.length;

      for (int var5 = 0; var5 < var4; var5++) {
         if (var3[var5].equals(var0)) {
            return true;
         }
      }

      return false;
   }

   private static float clamp01(float var0) {
      float var6;
      if (var0 < 0.0F) {
         var6 = 0.0F;
      } else if (var0 > 1.0F) {
         var6 = 1.0F;
      } else {
         var6 = var0;
      }

      return var6;
   }

   private static float smooth(float var0) {
      float var12 = clamp01(var0);
      return var12 * var12 * (3.0F - 2.0F * var12);
   }

   private static float outCubic(float var0) {
      float var12 = 1.0F - clamp01(var0);
      return 1.0F - var12 * var12 * var12;
   }

   private static float inOut(float var0) {
      float var28 = clamp01(var0);
      float var13;
      if (var28 < 0.5F) {
         var13 = 4.0F * var28 * var28 * var28;
      } else {
         var13 = 1.0F - (float)Math.pow(-2.0F * var28 + 2.0F, 3.0) / 2.0F;
      }

      return var13;
   }

   private static float outBack(float var0) {
      float var24 = clamp01(var0) - 1.0F;
      float var4 = 1.9F;
      return 1.0F + (var4 + 1.0F) * var24 * var24 * var24 + var4 * var24 * var24;
   }

   private static float bump(float var0) {
      return (float)Math.sin(Math.PI * clamp01(var0));
   }

   private static float sinD(float var0) {
      return (float)Math.sin(Math.toRadians(var0));
   }

   private static float cosD(float var0) {
      return (float)Math.cos(Math.toRadians(var0));
   }

   private static void set(float[] var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      var0[0] = var1;
      var0[1] = var2;
      var0[2] = var3;
      var0[3] = var4;
      var0[4] = var5;
      var0[5] = var6;
      var0[6] = var7;
   }

   private static void blend(float var0) {
      for (int var7 = 0; var7 < 7; var7++) {
         target[var7] = from[var7] + (to[var7] - from[var7]) * var0;
      }
   }

   private static boolean settle() {
      if (!swinging && !(sinceEnd < 0.75F)) {
         float var5 = smooth((sinceEnd - 0.75F) / 0.35F);

         for (int var6 = 0; var6 < 7; var6++) {
            target[var6] = to[var6] * (1.0F - var5);
         }

         if (var5 >= 1.0F) {
            combo = 0;
            Arrays.fill(to, 0.0F);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void compute(float var0, float var1, float var2) {
      float var12 = (float)Math.sqrt(var0);
      float var167;
      if (swinging) {
         var167 = var0;
      } else {
         var167 = 1.0F;
      }

      float var14 = bump(var0);
      String var15 = mode;
      byte var16 = -1;
      int var608 = var15.hashCode() ^ 240093538;
      switch (OpaqueControlFlow.transformSwitchKey(var608)) {
         case 20127083:
            if (var15.equals("Windmill")) {
               var16 = 3;
            }
            break;
         case 22720340:
            if (var15.equals("Smooth")) {
               var16 = 0;
            }
            break;
         case 26703491:
            if (var15.equals("Heavy Charge")) {
               var16 = 6;
            }
            break;
         case 37546952:
            if (var15.equals("Momentum")) {
               var16 = 7;
            }
            break;
         case 46463087:
            if (var15.equals("Blade Dance")) {
               var16 = 5;
            }
            break;
         case 74367316:
            if (var15.equals("Slice")) {
               var16 = 2;
            }
            break;
         case 88134990:
            if (var15.equals("Combo Slash")) {
               var16 = 4;
            }
            break;
         case 199973048:
            if (var15.equals("Stab")) {
               var16 = 1;
            }
            break;
         case 221144615:
            if (var15.equals("Whirlwind")) {
               var16 = 8;
            }
      }

      var608 = var16 ^ 1835408712;
      switch (OpaqueControlFlow.transformSwitchKey(var608)) {
         case 66434465:
            if (settle()) {
               return;
            }

            int var600 = combo % 4;
            if (var600 < 3) {
               float var18 = var600 + 1;
               set(to, -0.04F * var18, 0.05F * var18, 0.01F * var18, -6.0F * var18, 12.0F * var18 * var2, 0.0F, 0.0F);
               blend(outBack(var167));
               float[] var121 = target;
               float var314 = var121[5] - 14.0F * var14;
               var121[5] = var314;
               float var19 = 0.0045F * var18 * var18;
               float[] var125 = target;
               float var316 = var125[0] + var19 * (float)Math.sin(time * 61.0F);
               var125[0] = var316;
               float[] var126 = target;
               float var318 = var126[1] + var19 * (float)Math.sin(time * 47.0F + 1.0F);
               var126[1] = var318;
            } else {
               set(to, -0.04F, -0.16F, -0.25F, -6.0F, -12.0F, -115.0F * var2, -90.0F);
               float var132;
               if (var167 < 0.45F) {
                  var132 = outCubic(var167 / 0.45F);
               } else {
                  var132 = 1.0F;
               }

               blend(var132);
               float var602 = smooth((var167 - 0.55F) / 0.45F);

               for (byte var603 = 0; var603 < 7; var603 += 1) {
                  float[] var139 = target;
                  float var321 = var139[var603] * (1.0F - 0.75F * var602);
                  var139[var603] = var321;
               }
            }
            break;
         case 66434467:
            if (settle()) {
               return;
            }

            var608 = combo % 4 ^ 1754430492;
            switch (OpaqueControlFlow.transformSwitchKey(var608)) {
               case 177977572:
                  set(to, 0.02F, 0.04F, -0.04F, 15.0F, 10.0F, -25.0F, -360.0F);
                  blend(inOut(var167));
                  float[] var78 = target;
                  float var284 = var78[0] - 0.12F * var14;
                  var78[0] = var284;
                  return;
               case 177977576:
                  set(to, -0.3F * var2, 0.0F, -0.08F, -50.0F * var2, 20.0F, -55.0F, -360.0F);
                  blend(outBack(var167));
                  return;
               case 177977578:
                  set(to, -0.05F, 0.04F, -0.1F, -8.0F, 80.0F, 10.0F, -360.0F);
                  blend(outBack(var167));
                  float[] var71 = target;
                  float var279 = var71[2] - 0.3F * var14 * var2;
                  var71[2] = var279;
                  return;
               default:
                  set(to, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -90.0F * var2, -1080.0F);
                  blend(inOut(var167));
                  float[] var82 = target;
                  float var287 = var82[1] + 0.1F * var14;
                  var82[1] = var287;
                  float[] var83 = target;
                  float var289 = var83[2] - 0.15F * var14;
                  var83[2] = var289;
                  return;
            }
         case 66434469:
            if (settle()) {
               return;
            }

            int var17 = combo % 3;
            var608 = var17 ^ 288698555;
            switch (OpaqueControlFlow.transformSwitchKey(var608)) {
               case 22486877:
                  set(to, 0.12F * var2, 0.1F, -0.06F, 42.0F * var2, -38.0F, -18.0F, 0.0F);
                  break;
               case 22486879:
                  set(to, -0.26F * var2, -0.04F, -0.08F, -38.0F * var2, 32.0F, -68.0F * var2, 0.0F);
                  break;
               default:
                  set(to, -0.05F, -0.06F, -0.18F, 0.0F, 0.0F, -100.0F * var2, -360.0F);
            }

            float var47;
            if (var17 == 2) {
               var47 = inOut(var167);
            } else {
               var47 = outBack(var167);
            }

            blend(var47);
            float[] var43 = target;
            float var260 = var43[2] - 0.1F * var14;
            var43[2] = var260;
            if (var17 == 2) {
               float[] var45 = target;
               float var262 = var45[1] + 0.12F * bump(Math.min(1.0F, var0 * 1.6F));
               var45[1] = var262;
            }
            break;
         case 66434471:
            set(target, -0.12F * var14, 0.1F * var14, -0.15F * var14, 0.0F, -10.0F * var14, -360.0F * inOut(var0), 0.0F);
            break;
         case 66434479:
            float var92 = 0.0F;
            float var210 = momentum;
            float var380;
            if (swinging) {
               var380 = 0.4F;
            } else {
               var380 = 1.3F;
            }

            float var301 = var1 * var380;
            float var211 = var210 - var301;
            momentum = Math.max(var92, var211);
            spin = spin - (float)Math.pow(momentum, 1.35) * 120.0F * var1;
            if (momentum < 0.05F) {
               spin = Math.round(spin / 360.0F) * 360.0F;
            }

            if (spin < -36000.0F) {
               spin += 36000.0F;
            }

            float var599 = momentum / 6.0F;
            set(
               target,
               -0.06F * var599 - 0.1F * var14,
               0.05F * var599 + 0.04F * var14,
               -0.1F * var599 - 0.12F * var14,
               -10.0F * var599,
               20.0F * var599,
               -20.0F * var599 * var2 - 30.0F * var14,
               spin
            );
            break;
         case 66434506:
            if (!swinging && sinceEnd > 0.95F) {
               whirl = Math.round(whirl / 360.0F) * 360.0F;
            }

            if (whirl > 36000.0F) {
               whirl -= 36000.0F;
            }

            float var597 = whirl;
            set(
               target,
               0.18F * sinD(var597) * var2 - 0.08F * var14,
               0.06F * var14,
               -0.06F * (1.0F - cosD(var597)) - 0.1F * var14,
               30.0F * sinD(var597),
               -15.0F * var14 + 25.0F * sinD(var597),
               -50.0F * var14 * var2,
               0.0F
            );
            break;
         case 66434521:
            float var601 = inOut(var0);
            set(
               target,
               (0.15F - 0.55F * var601) * var14 * var2,
               0.05F * var14,
               -0.18F * var14,
               (55.0F - 120.0F * var601) * var14 * var2,
               -45.0F * var14,
               -35.0F * var14,
               0.0F
            );
            break;
         case 66434523:
            float var90;
            if (var0 < 0.35F) {
               var90 = outCubic(var0 / 0.35F);
            } else {
               var90 = 1.0F - smooth((var0 - 0.35F) / 0.65F);
            }

            set(target, -0.08F * var90, 0.06F * var90, -0.42F * var90 * var2, -12.0F * var90, 70.0F * var90, 12.0F * var90, 0.0F);
            break;
         case 66434525:
            set(
               target,
               -0.32F * bump(var12) * var2,
               0.2F * (float)Math.sin(var12 * 2.0F * Math.PI),
               -0.2F * var14,
               -20.0F * (float)Math.sin(var0 * var0 * Math.PI),
               -20.0F * bump(var12),
               -80.0F * bump(var12) * var2,
               0.0F
            );
            break;
         default:
            Arrays.fill(target, 0.0F);
      }
   }

   static {
      String[] var3 = new String[9];
      String var2 = "Smooth";
      var3[0] = var2;
      String var31 = "Stab";
      var3[1] = var31;
      String var32 = "Slice";
      var3[2] = var32;
      String var33 = "Windmill";
      var3[3] = var33;
      String var34 = "Combo Slash";
      var3[4] = var34;
      String var35 = "Blade Dance";
      var3[5] = var35;
      String var36 = "Heavy Charge";
      var3[6] = var36;
      String var37 = "Momentum";
      var3[7] = var37;
      String var38 = "Whirlwind";
      var3[8] = var38;
      MODES = var3;
   }
}
