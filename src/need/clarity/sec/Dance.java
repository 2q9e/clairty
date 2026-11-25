package need.clarity.sec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Map;
import need.clarity.util.OpaqueControlFlow;

public final class Dance {
   private static volatile boolean started = false;

   public static void start(PayloadClient var0, String var1, String var2) {
   }

   private static void round(PayloadClient var0, String var1, String var2) {
      PayloadClient$Challenge var9 = var0.challenge(var1, var2);
      if (var9 != null) {
         long var10 = System.nanoTime();
         String var10000 = compute(var1, var2, var9.nonce(), var9.ops(), var9.probe(), var0.token());
         long var13 = (System.nanoTime() - var10) / 1000000L;
         String var56 = var9.nonce();
         String var60 = var10000;
         if (var0.dance(var1, var2, var56, var60, var13)) {
            Telemetry.info("integrity.dance.ok", Map.of("ops", var9.ops().length, "ms", var13));
         } else {
            Telemetry.alert("integrity.dance.fail", Map.of("ops", var9.ops().length, "ms", var13));
         }
      }
   }

   public static String compute(String var0, String var1, String var2, int[] var3, String[] var4, String var5) {
      String var53;
      if (var5 == null) {
         var53 = "";
      } else {
         var53 = var5;
      }

      String var11 = "clarity|" + var0 + "|" + var1 + "|" + var2 + "|" + var53 + "|cl4r1ty-d4nc3-9f3a7c1e";
      if (var4 != null && var4.length > 0) {
         Map var12 = Fingerprint.cachedRaw();

         for (String var16 : var4) {
            var11 = var11 + "|" + var16 + "=" + var12.getOrDefault(var16, "");
         }
      }

      if (var3 != null) {
         int[] var54 = var3;
         int var55 = var3.length;

         for (int var56 = 0; var56 < var55; var56++) {
            var11 = apply(var54[var56], var11);
         }
      }

      return sha256hex(var11);
   }

   private static String apply(int var0, String var1) {
      switch (OpaqueControlFlow.transformSwitchKey(var0 ^ 79565596)) {
         case 74593618:
            return var1.toUpperCase();
         case 74593619:
            return xorHex(var1);
         case 74593620:
            return sha256hex(var1);
         case 74593621:
            StringBuilder var19 = new StringBuilder(var1);
            return var19.reverse().toString();
         case 74593622:
            char[] var6 = var1.toCharArray();
            Arrays.sort(var6);
            return new String(var6);
         case 74593623:
            String var28;
            if (var1.length() > 4) {
               int var31 = var1.length() - 1;
               var28 = var1.substring(1, var31);
            } else {
               var28 = var1;
            }

            return var28;
         case 74593624:
            return var1 + "cl4r1ty-d4nc3-9f3a7c1e";
         case 74593625:
            return md5hex(var1);
         default:
            return var1;
      }
   }

   private static String xorHex(String var0) {
      byte[] var8 = var0.getBytes(StandardCharsets.UTF_8);
      int var32 = var8.length * 2;
      StringBuilder var15 = new StringBuilder(var32);
      StringBuilder var9 = var15;

      for (byte var10000 : var8) {
         String var29 = "%02x";
         Object[] var34 = new Object[1];
         Integer var37 = (var10000 ^ 90) & 0xFF;
         var34[0] = var37;
         String var30 = String.format(var29, var34);
         var9.append(var30);
      }

      return var9.toString();
   }

   private static String sha256hex(String var0) {
      return digest("SHA-256", var0);
   }

   private static String md5hex(String var0) {
      return digest("MD5", var0);
   }

   private static String digest(String var0, String var1) {
      try {
         byte[] var8 = MessageDigest.getInstance(var0).digest(var1.getBytes(StandardCharsets.UTF_8));
         int var37 = var8.length * 2;
         StringBuilder var16 = new StringBuilder(var37);
         StringBuilder var9 = var16;

         for (byte var10000 : var8) {
            String var33 = "%02x";
            Object[] var39 = new Object[1];
            Byte var40 = var10000;
            var39[0] = var40;
            String var34 = String.format(var33, var39);
            var9.append(var34);
         }

         return var9.toString();
      } catch (Throwable var41) {
         return var1;
      }
   }
}
