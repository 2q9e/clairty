package need.clarity.modules.visual.cosmetics.aura;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

final class IcosphereTopology {
   private static final double h = Math.PI * 2;
   static final double a = 0.13;
   final int b;
   final double[][] c;
   final int[][] d;
   final double[][][] e;
   final double[][] f;
   final int[][] g;
   private static final IcosphereTopology[] i = new IcosphereTopology[6];

   static synchronized IcosphereTopology a(int var0) {
      int var12 = Math.min(5, var0);
      int var5 = Math.max(1, var12);
      if (i[var5] == null) {
         IcosphereTopology[] var10000 = i;
         IcosphereTopology var16 = new IcosphereTopology(var5);
         var10000[var5] = var16;
      }

      return i[var5];
   }

   int a() {
      return this.c.length * 3 + this.g.length;
   }

   private IcosphereTopology(int var1) {
      this.b = var1;
      double var15 = (1.0 + Math.sqrt(5.0)) / 2.0;
      double[][] var49 = new double[12][];
      double[] var465 = new double[3];
      double var8 = -1.0;
      var465[0] = var8;
      var465[1] = var15;
      double var847 = 0.0;
      var465[2] = var847;
      var49[0] = var465;
      double[] var467 = new double[3];
      double var849 = 1.0;
      var467[0] = var849;
      var467[1] = var15;
      double var853 = 0.0;
      var467[2] = var853;
      var49[1] = var467;
      double[] var469 = new double[3];
      double var855 = -1.0;
      var469[0] = var855;
      double var859 = -var15;
      var469[1] = var859;
      double var861 = 0.0;
      var469[2] = var861;
      var49[2] = var469;
      double[] var471 = new double[3];
      double var863 = 1.0;
      var471[0] = var863;
      double var867 = -var15;
      var471[1] = var867;
      double var869 = 0.0;
      var471[2] = var869;
      var49[3] = var471;
      double[] var473 = new double[3];
      double var871 = 0.0;
      var473[0] = var871;
      double var873 = -1.0;
      var473[1] = var873;
      var473[2] = var15;
      var49[4] = var473;
      double[] var475 = new double[3];
      double var877 = 0.0;
      var475[0] = var877;
      double var879 = 1.0;
      var475[1] = var879;
      var475[2] = var15;
      var49[5] = var475;
      double[] var477 = new double[3];
      double var883 = 0.0;
      var477[0] = var883;
      double var885 = -1.0;
      var477[1] = var885;
      double var889 = -var15;
      var477[2] = var889;
      var49[6] = var477;
      double[] var479 = new double[3];
      double var891 = 0.0;
      var479[0] = var891;
      double var893 = 1.0;
      var479[1] = var893;
      double var897 = -var15;
      var479[2] = var897;
      var49[7] = var479;
      double[] var481 = new double[]{var15, 0.0, 0.0};
      double var901 = 0.0;
      var481[1] = var901;
      double var903 = -1.0;
      var481[2] = var903;
      var49[8] = var481;
      double[] var483 = new double[]{var15, 0.0, 0.0};
      double var907 = 0.0;
      var483[1] = var907;
      double var909 = 1.0;
      var483[2] = var909;
      var49[9] = var483;
      double[] var485 = new double[3];
      double var913 = -var15;
      var485[0] = var913;
      double var915 = 0.0;
      var485[1] = var915;
      double var917 = -1.0;
      var485[2] = var917;
      var49[10] = var485;
      double[] var487 = new double[3];
      double var921 = -var15;
      var487[0] = var921;
      double var923 = 0.0;
      var487[1] = var923;
      double var925 = 1.0;
      var487[2] = var925;
      var49[11] = var487;
      double[][] var17 = var49;
      int[][] var51 = new int[20][];
      int[] var489 = new int[]{0, 11, 5};
      var51[0] = var489;
      int[] var491 = new int[]{0, 5, 1};
      var51[1] = var491;
      int[] var493 = new int[]{0, 1, 7};
      var51[2] = var493;
      int[] var495 = new int[]{0, 7, 10};
      var51[3] = var495;
      int[] var497 = new int[]{0, 10, 11};
      var51[4] = var497;
      int[] var499 = new int[]{1, 5, 9};
      var51[5] = var499;
      int[] var501 = new int[]{5, 11, 4};
      var51[6] = var501;
      int[] var503 = new int[]{11, 10, 2};
      var51[7] = var503;
      int[] var505 = new int[]{10, 7, 6};
      var51[8] = var505;
      int[] var507 = new int[]{7, 1, 8};
      var51[9] = var507;
      int[] var509 = new int[]{3, 9, 4};
      var51[10] = var509;
      int[] var511 = new int[]{3, 4, 2};
      var51[11] = var511;
      int[] var513 = new int[]{3, 2, 6};
      var51[12] = var513;
      int[] var515 = new int[]{3, 6, 8};
      var51[13] = var515;
      int[] var517 = new int[]{3, 8, 9};
      var51[14] = var517;
      int[] var519 = new int[]{4, 9, 5};
      var51[15] = var519;
      int[] var521 = new int[]{2, 4, 11};
      var51[16] = var521;
      int[] var523 = new int[]{6, 2, 10};
      var51[17] = var523;
      int[] var525 = new int[]{8, 6, 7};
      var51[18] = var525;
      int[] var527 = new int[]{9, 8, 1};
      var51[19] = var527;

      for (int var19 = 0; var19 < var17.length; var19++) {
         var17[var19] = a(var17[var19]);
      }

      double[] var1065 = var17[0];
      double[] var20 = a(b(var1065, var17[5]));
      double[] var21 = b(var20, var1065);

      for (int var22 = 0; var22 < var17.length; var22++) {
         double[] var379 = new double[3];
         double var742 = a(var17[var22], var20);
         var379[0] = var742;
         double var746 = a(var17[var22], var1065);
         var379[1] = var746;
         double var750 = a(var17[var22], var21);
         var379[2] = var750;
         var17[var22] = var379;
      }

      HashMap<String, Integer> var1066 = new HashMap<>();
      ArrayList<double[]> var23 = new ArrayList<>();
      ArrayList<int[]> var24 = new ArrayList<>();

      for (int[] var1071 : var51) {
         int[][] var1073 = new int[var1 + 1][];

         for (byte var1076 = 0; var1076 <= var1; var1076 += 1) {
            var1073[var1076] = new int[var1 + 1 - var1076];

            for (byte var1081 = 0; var1081 <= var1 - var1076; var1081 += 1) {
               double var1084 = (double)(var1 - var1076 - var1081) / var1;
               double var1090 = (double)var1076 / var1;
               double var1095 = (double)var1081 / var1;
               double[] var220 = new double[3];
               double var562 = var17[var1071[0]][0] * var1084 + var17[var1071[1]][0] * var1090 + var17[var1071[2]][0] * var1095;
               var220[0] = var562;
               double var572 = var17[var1071[0]][1] * var1084 + var17[var1071[1]][1] * var1090 + var17[var1071[2]][1] * var1095;
               var220[1] = var572;
               double var582 = var17[var1071[0]][2] * var1084 + var17[var1071[1]][2] * var1090 + var17[var1071[2]][2] * var1095;
               var220[2] = var582;
               double[] var1098 = a(var220);
               String var39 = Math.round(var1098[0] * 100000.0) + "," + Math.round(var1098[1] * 100000.0) + "," + Math.round(var1098[2] * 100000.0);
               Integer var40 = var1066.get(var39);
               if (var40 == null) {
                  var40 = var23.size();
                  var23.add(var1098);
                  var1066.put(var39, var40);
               }

               var1073[var1076][var1081] = var40;
            }
         }

         for (byte var1077 = 0; var1077 < var1; var1077 += 1) {
            for (byte var1080 = 0; var1080 < var1 - var1077; var1080 += 1) {
               int[] var321 = new int[3];
               int var611 = var1073[var1077][var1080];
               var321[0] = var611;
               int var614 = var1073[var1077 + 1][var1080];
               var321[1] = var614;
               int var617 = var1073[var1077][var1080 + 1];
               var321[2] = var617;
               var24.add(var321);
               if (var1077 + var1080 < var1 - 1) {
                  int[] var326 = new int[3];
                  int var620 = var1073[var1077 + 1][var1080];
                  var326[0] = var620;
                  int var623 = var1073[var1077 + 1][var1080 + 1];
                  var326[1] = var623;
                  int var626 = var1073[var1077][var1080 + 1];
                  var326[2] = var626;
                  var24.add(var326);
               }
            }
         }
      }

      int var1067 = var24.size();
      int var1068 = var23.size();
      this.f = new double[var1067][];
      ArrayList<List<Integer>> var1069 = new ArrayList<>();

      for (int var28 = 0; var28 < var1068; var28++) {
         ArrayList<Integer> var257 = new ArrayList<>();
         var1069.add(var257);
      }

      HashMap<Long, int[]> var1070 = new HashMap<>();

      for (int var29 = 0; var29 < var1067; var29++) {
         int[] var30 = var24.get(var29);
         double[] var31 = new double[3];

         for (int var35 : var30) {
            double var382 = var31[0] + var23.get(var35)[0];
            var31[0] = var382;
            double var386 = var31[1] + var23.get(var35)[1];
            var31[1] = var386;
            double var390 = var31[2] + var23.get(var35)[2];
            var31[2] = var390;
            var1069.get(var35).add(var29);
         }

         this.f[var29] = a(var31);

         for (byte var1082 = 0; var1082 < 3; var1082 += 1) {
            int var1086 = var30[var1082];
            int var1088 = var30[(var1082 + 1) % 3];
            long var1092 = (long)Math.min(var1086, var1088) << 32 | Math.max(var1086, var1088);
            int[] var37 = (int[])var1070.get(var1092);
            if (var37 == null) {
               Long var10001 = var1092;
               int[] var402 = new int[]{var29, -1};
               var1070.put(var10001, var402);
            } else {
               var37[1] = var29;
            }
         }
      }

      ArrayList<int[]> var1072 = new ArrayList<>();

      for (int[] var1078 : var1070.values()) {
         if (var1078[1] >= 0) {
            var1072.add(var1078);
         }
      }

      var1072.sort((var0, var1x) -> {
         int var10;
         if (var0[0] != var1x[0]) {
            var10 = Integer.compare(var0[0], var1x[0]);
         } else {
            var10 = Integer.compare(var0[1], var1x[1]);
         }

         return var10;
      });
      this.g = var1072.toArray(new int[0][]);
      this.c = new double[var1068][];
      this.d = new int[var1068][];
      this.e = new double[var1068][][];

      for (byte var1075 = 0; var1075 < var1068; var1075 += 1) {
         double[] var1079 = (double[])var23.get(var1075);
         this.c[var1075] = var1079;
         double[] var181;
         if (Math.abs(var1079[1]) < 0.9) {
            var181 = new double[3];
            double var540 = 0.0;
            var181[0] = var540;
            double var542 = 1.0;
            var181[1] = var542;
            double var544 = 0.0;
            var181[2] = var544;
         } else {
            var181 = new double[3];
            double var530 = 1.0;
            var181[0] = var530;
            double var532 = 0.0;
            var181[1] = var532;
            double var534 = 0.0;
            var181[2] = var534;
         }

         double[] var1087 = a(b(var1079, var181));
         double[] var10000 = b(var1079, var1087);
         Collection<Integer> var414 = var1069.get(var1075);
         ArrayList<Integer> var165 = new ArrayList<>(var414);
         double[] var605 = var10000;
         Comparator<Integer> var301 = (Integer var4, Integer var5) -> Double.compare(
            a(this.f[var4], var1079, var1087, var605), a(this.f[var5], var1079, var1087, var605)
         );
         var165.sort(var301);
         this.d[var1075] = var165.stream().mapToInt(Integer::intValue).toArray();
         this.e[var1075] = new double[this.d[var1075].length][];

         for (byte var1097 = 0; var1097 < this.d[var1075].length; var1097 += 1) {
            double[] var38 = this.f[this.d[var1075][var1097]];
            double[][] var1099 = this.e[var1075];
            double[] var429 = new double[3];
            double var765 = var38[0] * 0.87 + var1079[0] * 0.13;
            var429[0] = var765;
            double var772 = var38[1] * 0.87 + var1079[1] * 0.13;
            var429[1] = var772;
            double var779 = var38[2] * 0.87 + var1079[2] * 0.13;
            var429[2] = var779;
            var1099[var1097] = a(var429);
         }
      }
   }

   private static double a(double[] var0, double[] var1, double[] var2, double[] var3) {
      double var8 = Math.atan2(a(var0, var3), a(var0, var2));
      double var19;
      if (var8 < 0.0) {
         var19 = var8 + (Math.PI * 2);
      } else {
         var19 = var8;
      }

      return var19;
   }

   private static double a(double[] var0, double[] var1) {
      return var0[0] * var1[0] + var0[1] * var1[1] + var0[2] * var1[2];
   }

   private static double[] b(double[] var0, double[] var1) {
      double[] var10 = new double[3];
      double var17 = var0[1] * var1[2] - var0[2] * var1[1];
      var10[0] = var17;
      double var24 = var0[2] * var1[0] - var0[0] * var1[2];
      var10[1] = var24;
      double var31 = var0[0] * var1[1] - var0[1] * var1[0];
      var10[2] = var31;
      return var10;
   }

   private static double[] a(double[] var0) {
      double var10 = Math.sqrt(a(var0, var0));
      double[] var21;
      if (var10 < 1.0E-12) {
         var21 = new double[3];
         double var5 = 0.0;
         var21[0] = var5;
         double var28 = 1.0;
         var21[1] = var28;
         double var30 = 0.0;
         var21[2] = var30;
      } else {
         var21 = new double[3];
         double var35 = var0[0] / var10;
         var21[0] = var35;
         double var40 = var0[1] / var10;
         var21[1] = var40;
         double var45 = var0[2] / var10;
         var21[2] = var45;
      }

      return var21;
   }

   int b() {
      return (int)Arrays.stream(this.d).filter(var0 -> {
         boolean var4;
         if (var0.length == 5) {
            var4 = true;
         } else {
            var4 = false;
         }

         return var4;
      }).count();
   }
}
