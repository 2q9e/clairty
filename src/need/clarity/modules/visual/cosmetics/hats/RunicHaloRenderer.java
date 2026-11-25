package need.clarity.modules.visual.cosmetics.hats;

public final class RunicHaloRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.3;
   static final double b = 0.31;
   static final double c = 0.07;
   static final double d = 0.115;
   static final double e = 0.013;
   static final int f = 12;
   private static final double g = Math.PI * 2;
   private static final double[][][] h;
   private final HatRenderSettings i;

   public RunicHaloRenderer() {
      this(HatRenderSettings.a());
   }

   public RunicHaloRenderer(HatRenderSettings var1) {
      this.i = var1;
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[] var1, int var2, int var3) {
      double var23 = (var1[0] - 0.5) * 0.07;
      double var25 = (var1[1] - 0.5) * 0.115;
      double var27 = (var1[2] - 0.5) * 0.07;
      double var29 = (var1[3] - 0.5) * 0.115;
      double var31 = var27 - var23;
      double var33 = var29 - var25;
      double var10000 = Math.sqrt(var31 * var31 + var33 * var33);
      double var82 = 0.0065;
      double var119 = var10000;
      double var37 = var82 / var119;
      var0.a(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var23 - var31 * var37, var25 - var33 * var37, 0.0),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var27 + var31 * var37, var29 + var33 * var37, 0.0),
         0.013,
         0.013,
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var2, var3, var1[1]),
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var2, var3, var1[3])
      );
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var156;
      if (var1.d) {
         var156 = var1.c;
      } else {
         var156 = 0.0;
      }

      double var24 = var156;
      double var62;
      if (this.i.j() && var1.d) {
         var62 = Math.sin(var24 * 1.7) * 0.014;
      } else {
         var62 = 0.0;
      }

      double var160;
      if (var1.d) {
         var160 = var24 * this.i.h() * (Math.PI * 2);
      } else {
         var160 = 0.0;
      }

      int var30 = var1.a;
      int var31 = var1.b;
      var1.b();
      var1.a(0.0, 0.3 + var62, 0.0);
      var1.b(var160);

      for (byte var32 = -1; var32 <= 1; var32 += 2) {
         double var33 = var32 * 0.0815 - 0.006;
         double var10002 = var33 + 0.012;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var419 = (var4, var6) -> {
            double var21 = Math.pow(Math.max(0.0, Math.cos((var4 - var24 * 0.24) * (Math.PI * 2))), 8.0);
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, var31, 1.0 - Math.abs(2.0 * var4 - 1.0)), 0.2 + 0.55 * var21
            );
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var33, var10002, 0.31, 0.31, 40, var419, false, false);
      }

      for (byte var437 = 0; var437 < 12; var437 += 1) {
         double var438 = var437 * (Math.PI * 2) / 12.0;
         double var158;
         if (var1.d) {
            var158 = Math.pow(Math.max(0.0, Math.cos(var438 - var24 * 1.5)), 2.0);
         } else {
            var158 = 0.35;
         }

         int var37 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, var31, 1.0 - Math.abs(2.0 * var437 / 12.0 - 1.0));
         int var38 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var37, 0.8 + 0.2 * var158);
         int var39 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var37, 0.25 + 0.55 * var158);
         var1.b();
         var1.a(0.31 * Math.cos(var438), 0.0, 0.31 * Math.sin(var438));
         var1.b((-Math.PI / 2) - var438);

         for (double[] var443 : h[var437 % h.length]) {
            a(var1, var443, var38, var39);
         }

         int var440 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var37, 0.4);
         double var441 = 0.052500000000000005;
         double var43 = 0.0736;
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var441, -var43, 0.012),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var441, -var43, 0.012),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var441, var43, 0.012),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var441, var43, 0.012),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var440, 0.05 + 0.06 * var158),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var440, 0.05 + 0.06 * var158),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var440, 0.1 + 0.14 * var158),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var440, 0.1 + 0.14 * var158)
         );
         var1.c();
         double var45 = var438 + (Math.PI / 12);
         int var152;
         if (var437 % 2 == 0) {
            var152 = var31;
         } else {
            var152 = var30;
         }

         double var198 = 0.35;
         int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var152, var198);
         var1.b();
         var1.a(0.31 * Math.cos(var45), 0.0, 0.31 * Math.sin(var45));
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var48 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var10000, 0.7),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var10000, 0.6),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.04, 0.0), 0.017, 4, var48
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.04, 0.0), 0.017, 4, var48
         );
         var1.c();
      }

      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var397 = (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, var31, 1.0 - Math.abs(2.0 * var2 - 1.0)), 0.4),
         0.3 * (1.0 - var4) * (1.0 - var4)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.0875, 0.29, 0.43, 36, var397);
      var1.c();
   }

   static {
      double[][][] var8 = new double[12][][];
      double[][] var20 = new double[3][];
      double[] var79 = new double[4];
      double var6 = 0.3;
      var79[0] = var6;
      double var299 = 0.0;
      var79[1] = var299;
      double var301 = 0.3;
      var79[2] = var301;
      double var303 = 1.0;
      var79[3] = var303;
      var20[0] = var79;
      double[] var81 = new double[4];
      double var305 = 0.3;
      var81[0] = var305;
      double var307 = 0.72;
      var81[1] = var307;
      double var309 = 0.85;
      var81[2] = var309;
      double var311 = 1.0;
      var81[3] = var311;
      var20[1] = var81;
      double[] var83 = new double[4];
      double var313 = 0.3;
      var83[0] = var313;
      double var315 = 0.42;
      var83[1] = var315;
      double var317 = 0.85;
      var83[2] = var317;
      double var319 = 0.7;
      var83[3] = var319;
      var20[2] = var83;
      var8[0] = var20;
      double[][] var22 = new double[3][];
      double[] var85 = new double[4];
      double var321 = 0.2;
      var85[0] = var321;
      double var323 = 0.0;
      var85[1] = var323;
      double var325 = 0.2;
      var85[2] = var325;
      double var327 = 1.0;
      var85[3] = var327;
      var22[0] = var85;
      double[] var87 = new double[4];
      double var329 = 0.2;
      var87[0] = var329;
      double var331 = 1.0;
      var87[1] = var331;
      double var333 = 0.78;
      var87[2] = var333;
      double var335 = 0.74;
      var87[3] = var335;
      var22[1] = var87;
      double[] var89 = new double[4];
      double var337 = 0.78;
      var89[0] = var337;
      double var339 = 0.74;
      var89[1] = var339;
      double var341 = 0.78;
      var89[2] = var341;
      double var343 = 0.0;
      var89[3] = var343;
      var22[2] = var89;
      var8[1] = var22;
      double[][] var24 = new double[3][];
      double[] var91 = new double[4];
      double var345 = 0.25;
      var91[0] = var345;
      double var347 = 0.0;
      var91[1] = var347;
      double var349 = 0.25;
      var91[2] = var349;
      double var351 = 1.0;
      var91[3] = var351;
      var24[0] = var91;
      double[] var93 = new double[4];
      double var353 = 0.25;
      var93[0] = var353;
      double var355 = 0.78;
      var93[1] = var355;
      double var357 = 0.78;
      var93[2] = var357;
      double var359 = 0.52;
      var93[3] = var359;
      var24[1] = var93;
      double[] var95 = new double[4];
      double var361 = 0.78;
      var95[0] = var361;
      double var363 = 0.52;
      var95[1] = var363;
      double var365 = 0.25;
      var95[2] = var365;
      double var367 = 0.26;
      var95[3] = var367;
      var24[2] = var95;
      var8[2] = var24;
      double[][] var26 = new double[3][];
      double[] var97 = new double[4];
      double var369 = 0.25;
      var97[0] = var369;
      double var371 = 0.0;
      var97[1] = var371;
      double var373 = 0.25;
      var97[2] = var373;
      double var375 = 1.0;
      var97[3] = var375;
      var26[0] = var97;
      double[] var99 = new double[4];
      double var377 = 0.25;
      var99[0] = var377;
      double var379 = 1.0;
      var99[1] = var379;
      double var381 = 0.8;
      var99[2] = var381;
      double var383 = 0.8;
      var99[3] = var383;
      var26[1] = var99;
      double[] var101 = new double[4];
      double var385 = 0.25;
      var101[0] = var385;
      double var387 = 0.66;
      var101[1] = var387;
      double var389 = 0.8;
      var101[2] = var389;
      double var391 = 0.46;
      var101[3] = var391;
      var26[2] = var101;
      var8[3] = var26;
      double[][] var28 = new double[4][];
      double[] var103 = new double[4];
      double var393 = 0.25;
      var103[0] = var393;
      double var395 = 0.0;
      var103[1] = var395;
      double var397 = 0.25;
      var103[2] = var397;
      double var399 = 1.0;
      var103[3] = var399;
      var28[0] = var103;
      double[] var105 = new double[4];
      double var401 = 0.25;
      var105[0] = var401;
      double var403 = 1.0;
      var105[1] = var403;
      double var405 = 0.78;
      var105[2] = var405;
      double var407 = 0.76;
      var105[3] = var407;
      var28[1] = var105;
      double[] var107 = new double[4];
      double var409 = 0.78;
      var107[0] = var409;
      double var411 = 0.76;
      var107[1] = var411;
      double var413 = 0.25;
      var107[2] = var413;
      double var415 = 0.52;
      var107[3] = var415;
      var28[2] = var107;
      double[] var109 = new double[4];
      double var417 = 0.25;
      var109[0] = var417;
      double var419 = 0.52;
      var109[1] = var419;
      double var421 = 0.82;
      var109[2] = var421;
      double var423 = 0.0;
      var109[3] = var423;
      var28[3] = var109;
      var8[4] = var28;
      double[][] var30 = new double[2][];
      double[] var111 = new double[4];
      double var425 = 0.72;
      var111[0] = var425;
      double var427 = 0.92;
      var111[1] = var427;
      double var429 = 0.25;
      var111[2] = var429;
      double var431 = 0.5;
      var111[3] = var431;
      var30[0] = var111;
      double[] var113 = new double[4];
      double var433 = 0.25;
      var113[0] = var433;
      double var435 = 0.5;
      var113[1] = var435;
      double var437 = 0.72;
      var113[2] = var437;
      double var439 = 0.08;
      var113[3] = var439;
      var30[1] = var113;
      var8[5] = var30;
      double[][] var32 = new double[2][];
      double[] var115 = new double[4];
      double var441 = 0.15;
      var115[0] = var441;
      double var443 = 0.0;
      var115[1] = var443;
      double var445 = 0.85;
      var115[2] = var445;
      double var447 = 1.0;
      var115[3] = var447;
      var32[0] = var115;
      double[] var117 = new double[4];
      double var449 = 0.15;
      var117[0] = var449;
      double var451 = 1.0;
      var117[1] = var451;
      double var453 = 0.85;
      var117[2] = var453;
      double var455 = 0.0;
      var117[3] = var455;
      var32[1] = var117;
      var8[6] = var32;
      double[][] var34 = new double[3][];
      double[] var119 = new double[4];
      double var457 = 0.25;
      var119[0] = var457;
      double var459 = 0.0;
      var119[1] = var459;
      double var461 = 0.25;
      var119[2] = var461;
      double var463 = 1.0;
      var119[3] = var463;
      var34[0] = var119;
      double[] var121 = new double[4];
      double var465 = 0.25;
      var121[0] = var465;
      double var467 = 1.0;
      var121[1] = var467;
      double var469 = 0.78;
      var121[2] = var469;
      double var471 = 0.76;
      var121[3] = var471;
      var34[1] = var121;
      double[] var123 = new double[4];
      double var473 = 0.78;
      var123[0] = var473;
      double var475 = 0.76;
      var123[1] = var475;
      double var477 = 0.25;
      var123[2] = var477;
      double var479 = 0.52;
      var123[3] = var479;
      var34[2] = var123;
      var8[7] = var34;
      double[][] var36 = new double[3][];
      double[] var125 = new double[4];
      double var481 = 0.2;
      var125[0] = var481;
      double var483 = 0.0;
      var125[1] = var483;
      double var485 = 0.2;
      var125[2] = var485;
      double var487 = 1.0;
      var125[3] = var487;
      var36[0] = var125;
      double[] var127 = new double[4];
      double var489 = 0.8;
      var127[0] = var489;
      double var491 = 0.0;
      var127[1] = var491;
      double var493 = 0.8;
      var127[2] = var493;
      double var495 = 1.0;
      var127[3] = var495;
      var36[1] = var127;
      double[] var129 = new double[4];
      double var497 = 0.2;
      var129[0] = var497;
      double var499 = 0.64;
      var129[1] = var499;
      double var501 = 0.8;
      var129[2] = var501;
      double var503 = 0.36;
      var129[3] = var503;
      var36[2] = var129;
      var8[8] = var36;
      double[][] var38 = new double[3][];
      double[] var131 = new double[4];
      double var505 = 0.72;
      var131[0] = var505;
      double var507 = 1.0;
      var131[1] = var507;
      double var509 = 0.28;
      var131[2] = var509;
      double var511 = 0.66;
      var131[3] = var511;
      var38[0] = var131;
      double[] var133 = new double[4];
      double var513 = 0.28;
      var133[0] = var513;
      double var515 = 0.66;
      var133[1] = var515;
      double var517 = 0.72;
      var133[2] = var517;
      double var519 = 0.34;
      var133[3] = var519;
      var38[1] = var133;
      double[] var135 = new double[4];
      double var521 = 0.72;
      var135[0] = var521;
      double var523 = 0.34;
      var135[1] = var523;
      double var525 = 0.28;
      var135[2] = var525;
      double var527 = 0.0;
      var135[3] = var527;
      var38[2] = var135;
      var8[9] = var38;
      double[][] var40 = new double[3][];
      double[] var137 = new double[4];
      double var529 = 0.5;
      var137[0] = var529;
      double var531 = 0.0;
      var137[1] = var531;
      double var533 = 0.5;
      var137[2] = var533;
      double var535 = 1.0;
      var137[3] = var535;
      var40[0] = var137;
      double[] var139 = new double[4];
      double var537 = 0.5;
      var139[0] = var537;
      double var539 = 1.0;
      var139[1] = var539;
      double var541 = 0.15;
      var139[2] = var541;
      double var543 = 0.7;
      var139[3] = var543;
      var40[1] = var139;
      double[] var141 = new double[4];
      double var545 = 0.5;
      var141[0] = var545;
      double var547 = 1.0;
      var141[1] = var547;
      double var549 = 0.85;
      var141[2] = var549;
      double var551 = 0.7;
      var141[3] = var551;
      var40[2] = var141;
      var8[10] = var40;
      double[][] var42 = new double[5][];
      double[] var143 = new double[4];
      double var553 = 0.25;
      var143[0] = var553;
      double var555 = 0.0;
      var143[1] = var555;
      double var557 = 0.25;
      var143[2] = var557;
      double var559 = 1.0;
      var143[3] = var559;
      var42[0] = var143;
      double[] var145 = new double[4];
      double var561 = 0.25;
      var145[0] = var561;
      double var563 = 1.0;
      var145[1] = var563;
      double var565 = 0.72;
      var145[2] = var565;
      double var567 = 0.76;
      var145[3] = var567;
      var42[1] = var145;
      double[] var147 = new double[4];
      double var569 = 0.72;
      var147[0] = var569;
      double var571 = 0.76;
      var147[1] = var571;
      double var573 = 0.25;
      var147[2] = var573;
      double var575 = 0.52;
      var147[3] = var575;
      var42[2] = var147;
      double[] var149 = new double[4];
      double var577 = 0.25;
      var149[0] = var577;
      double var579 = 0.52;
      var149[1] = var579;
      double var581 = 0.72;
      var149[2] = var581;
      double var583 = 0.26;
      var149[3] = var583;
      var42[3] = var149;
      double[] var151 = new double[4];
      double var585 = 0.72;
      var151[0] = var585;
      double var587 = 0.26;
      var151[1] = var587;
      double var589 = 0.25;
      var151[2] = var589;
      double var591 = 0.0;
      var151[3] = var591;
      var42[4] = var151;
      var8[11] = var42;
      h = var8;
   }
}
