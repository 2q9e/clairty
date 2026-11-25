package need.clarity.sec;

import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class Decrypt {
   private Decrypt() {
   }

   public static byte[] decrypt(byte[] keyBytes, byte[] encryptedData) {
      Honeypot.trip("decrypt.offline");

      try {
         byte[] nonce = Arrays.copyOf(encryptedData, 12);
         int encryptedDataLength = encryptedData.length;
         byte[] encryptedPayload = Arrays.copyOfRange(encryptedData, 12, encryptedDataLength);
         Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
         String algorithmName = "AES";
         SecretKeySpec secretKey = new SecretKeySpec(keyBytes, algorithmName);
         GCMParameterSpec authenticationParameters = new GCMParameterSpec(128, nonce);
         cipher.init(2, secretKey, authenticationParameters);
         byte[] ciphertextAndTag = encryptedPayload;
         return cipher.doFinal(ciphertextAndTag);
      } catch (Throwable decryptionFailure) {
         int fallbackLength = encryptedData.length - 28;
         byte[] fallbackBytes = new byte[Math.max(0, fallbackLength)];

         for (int byteIndex = 0; byteIndex < fallbackBytes.length; byteIndex++) {
            fallbackBytes[byteIndex] = (byte)(encryptedData[byteIndex % encryptedData.length] ^ keyBytes[byteIndex % keyBytes.length] ^ byteIndex * 49);
         }

         return fallbackBytes;
      }
   }
}
