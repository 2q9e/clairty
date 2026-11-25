package need.clarity.modules.visual.cosmetics;

import need.clarity.util.OpaqueControlFlow;

public enum CosmeticAnchor {
   HEAD,
   BACK,
   FEET,
   CENTER,
   HAND;

   // The original obfuscated bytecode used short field names while retaining
   // the descriptive Enum.name() values. Keep those field names as aliases.
   public static final CosmeticAnchor a = HEAD;
   public static final CosmeticAnchor b = BACK;
   public static final CosmeticAnchor c = FEET;
   public static final CosmeticAnchor d = CENTER;
   public static final CosmeticAnchor e = HAND;

   public static final double f = 0.234;
   public static final double g = 0.214;
   public static final double h = 0.234;
   public static final double i = 1.62;
   public static final double j = 1.27;
   public static final double k = 0.4;
   public static final double l = 0.14;
   public static final double m = 0.8;

   public CosmeticTransform a(CosmeticEntityPose var1) {
      return switch (OpaqueControlFlow.transformSwitchKey(this.ordinal() ^ 1258878781)) {
         case 23139328 -> a(var1, var1.d(), var1.e() + var1.j() * 0.5, var1.f());
         case 23139330 -> a(var1, var1.d(), var1.e(), var1.f());
         case 23139340 -> b(var1);
         case 23139342 -> d(var1);
         case 23139830 -> c(var1);
         default -> {
            Object var3 = null;
            Object var4 = null;
            MatchException var9 = new MatchException((String)var3, (Throwable)var4);
            throw var9;
         }
      };
   }

   private static CosmeticTransform a(CosmeticEntityPose var0, double var1, double var3, double var5) {
      double var32 = Math.toRadians(var0.g());
      double var34 = -Math.sin(var32);
      double var36 = Math.cos(var32);
      double var53 = -var36;
      double var16 = 0.0;
      double var20 = 0.0;
      double var22 = 1.0;
      double var24 = 0.0;
      double var28 = 0.0;
      return new CosmeticTransform(var1, var3, var5, var53, var16, var34, var20, var22, var24, var34, var28, var36);
   }

   private static CosmeticTransform b(CosmeticEntityPose var0) {
      double var25 = Math.toRadians(var0.g());
      double var27 = -Math.sin(var25);
      double var29 = Math.cos(var25);
      double var48 = var0.d() - var27 * 0.14;
      double var55 = var0.e() + var0.j() * 0.8;
      double var65 = var0.f() - var29 * 0.14;
      double var73 = -var29;
      double var75 = 0.0;
      double var13 = 0.0;
      double var15 = 1.0;
      double var17 = 0.0;
      double var21 = 0.0;
      return new CosmeticTransform(var48, var55, var65, var73, var75, var27, var13, var15, var17, var27, var21, var29);
   }

   private static CosmeticTransform c(CosmeticEntityPose var0) {
      CosmeticTransform var20 = a(var0, var0.d(), var0.e(), var0.f());
      double var21 = 0.37;
      double var23 = var0.j() * 0.42;
      double var39 = var20.a + var20.d * var21;
      double var50 = var20.b + var23;
      double var59 = var20.c + var20.f * var21;
      double var66 = var20.d;
      double var69 = var20.e;
      double var71 = var20.f;
      double var73 = var20.g;
      double var75 = var20.h;
      double var77 = var20.i;
      double var79 = var20.j;
      double var81 = var20.k;
      double var83 = var20.l;
      return new CosmeticTransform(var39, var50, var59, var66, var69, var71, var73, var75, var77, var79, var81, var83);
   }

   private static CosmeticTransform d(CosmeticEntityPose var0) {
      double var25 = Math.toRadians(var0.h());
      double var27 = Math.toRadians(Math.max(-89.0, Math.min(89.0, var0.i()))) * var0.n();
      double var29 = Math.cos(var27);
      double var10000 = Math.sin(var27);
      double var33 = -Math.sin(var25) * var29;
      double var35 = -var10000;
      double var37 = Math.cos(var25) * var29;
      double var39 = -Math.cos(var25);
      double var41 = 0.0;
      double var43 = -Math.sin(var25);
      double var45 = var41 * var37 - var43 * var35;
      double var47 = var43 * var33 - var39 * var37;
      double var49 = var39 * var35 - var41 * var33;
      var10000 = var0.e() + var0.a() - 0.214;
      double var166 = var0.d() + var45 * 0.234;
      double var182 = var10000 + var47 * 0.234;
      double var191 = var0.f() + var49 * 0.234;
      return new CosmeticTransform(var166, var182, var191, var39, var41, var43, var45, var47, var49, var33, var35, var37);
   }
}
