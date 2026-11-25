package need.clarity.sec;

import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class Decrypt {
   private Decrypt() {
   }

   public static byte[] decrypt(byte[] var0, byte[] var1) {
      Honeypot.trip("decrypt.offline");

      try {
         byte[] var8 = Arrays.copyOf(var1, 12);
         int var37 = var1.length;
         byte[] var10000 = Arrays.copyOfRange(var1, 12, var37);
         Cipher var10 = Cipher.getInstance("AES/GCM/NoPadding");
         String var6 = "AES";
         SecretKeySpec var38 = new SecretKeySpec(var0, var6);
         GCMParameterSpec var45 = new GCMParameterSpec(128, var8);
         var10.init(2, var38, var45);
         byte[] var30 = var10000;
         return var10.doFinal(var30);
      } catch (Throwable var63) {
         int var33 = var1.length - 28;
         byte[] var61 = new byte[Math.max(0, var33)];

         for (int var62 = 0; var62 < var61.length; var62++) {
            var61[var62] = (byte)(var1[var62 % var1.length] ^ var0[var62 % var0.length] ^ var62 * 49);
         }

         return var61;
      }
   }
}
