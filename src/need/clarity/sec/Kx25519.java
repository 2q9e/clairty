package need.clarity.sec;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.NamedParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class Kx25519 {
   private static final byte[] SPKI_PREFIX = HexFormat.of().parseHex("302a300506032b656e032100");
   private static final byte[] PIN = HexFormat.of().parseHex("53a74d4926fc99513177e45a4c3c22c777b5b0a6ec445648630f10827f11f550");
   private static final Kx25519 INSTANCE;
   private volatile PrivateKey privateKey;
   private volatile byte[] wrapKey;

   private Kx25519() {
   }

   public static Kx25519 get() {
      return INSTANCE;
   }

   public static boolean hasPin() {
      byte[] pinBytes = PIN;
      int pinLength = pinBytes.length;

      for (int pinIndex = 0; pinIndex < pinLength; pinIndex++) {
         if (pinBytes[pinIndex] != 0) {
            return true;
         }
      }

      return false;
   }

   public synchronized byte[] init() {
      try {
         KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("XDH");
         keyPairGenerator.initialize(NamedParameterSpec.X25519);
         KeyPair keyPair = keyPairGenerator.generateKeyPair();
         this.privateKey = keyPair.getPrivate();
         this.wrapKey = null;
         return tail(keyPair.getPublic().getEncoded());
      } catch (Throwable keyInitializationFailure) {
         return null;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public synchronized boolean finish(byte[] salt) {
      try {
         if (this.privateKey == null) {
            return false;
         }
      } catch (Throwable privateKeyCheckFailure) {
         return false;
      }

      boolean wrapKeyDerived;
      label33: {
         try {
            KeyAgreement keyAgreement = KeyAgreement.getInstance("XDH");
            keyAgreement.init(this.privateKey);
            keyAgreement.doPhase(parsePublic(PIN), true);
            byte[] derivedWrapKey = hkdf32(keyAgreement.generateSecret(), salt, "clarity/v1/kx");
            this.wrapKey = derivedWrapKey;
            if (this.wrapKey != null) {
               wrapKeyDerived = true;
               break label33;
            }
         } catch (Throwable keyAgreementFailure) {
            return false;
         }

         try {
            wrapKeyDerived = false;
         } catch (Throwable wrapKeyCheckFailure) {
            return false;
         }
      }

      try {
         return wrapKeyDerived;
      } catch (Throwable resultCheckFailure) {
         return false;
      }
   }

   public byte[] unwrap(byte[] wrappedContentKey, byte[] encryptedContent) {
      byte[] activeWrapKey = this.wrapKey;
      if (activeWrapKey == null || encryptedContent == null) {
         return null;
      } else {
         try {
            byte[] contentKey = gcmOpen(activeWrapKey, wrappedContentKey);
            if (contentKey == null) {
               return null;
            } else {
               byte[] unwrappedContent = gcmOpen(contentKey, encryptedContent);
               Arrays.fill(contentKey, (byte)0);
               return unwrappedContent;
            }
         } catch (Throwable decryptionFailure) {
            return null;
         }
      }
   }

   private static byte[] gcmOpen(byte[] aesKey, byte[] encryptedBytes) {
      try {
         byte[] initializationVector = Arrays.copyOf(encryptedBytes, 12);
         int encryptedLength = encryptedBytes.length;
         byte[] encryptedPayload = Arrays.copyOfRange(encryptedBytes, 12, encryptedLength);
         Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
         String keyAlgorithm = "AES";
         SecretKeySpec secretKey = new SecretKeySpec(aesKey, keyAlgorithm);
         GCMParameterSpec gcmParameters = new GCMParameterSpec(128, initializationVector);
         cipher.init(2, secretKey, gcmParameters);
         byte[] ciphertext = encryptedPayload;
         return cipher.doFinal(ciphertext);
      } catch (Throwable decryptionFailure) {
         return null;
      }
   }

   private static byte[] hkdf32(byte[] inputKeyMaterial, byte[] salt, String info) {
      Mac hmac = Mac.getInstance("HmacSHA256");
      byte[] effectiveSalt;
      if (salt != null && salt.length != 0) {
         effectiveSalt = salt;
      } else {
         effectiveSalt = new byte[32];
      }

      String macAlgorithm = "HmacSHA256";
      SecretKeySpec saltKey = new SecretKeySpec(effectiveSalt, macAlgorithm);
      hmac.init(saltKey);
      byte[] pseudorandomKey = hmac.doFinal(inputKeyMaterial);
      String expandMacAlgorithm = "HmacSHA256";
      SecretKeySpec pseudorandomKeySpec = new SecretKeySpec(pseudorandomKey, expandMacAlgorithm);
      hmac.init(pseudorandomKeySpec);
      hmac.update(info.getBytes(StandardCharsets.UTF_8));
      hmac.update((byte)1);
      return hmac.doFinal();
   }

   private static PublicKey parsePublic(byte[] rawPublicKey) {
      KeyFactory keyFactory = KeyFactory.getInstance("XDH");
      byte[] encodedPublicKey = prefix(SPKI_PREFIX, rawPublicKey);
      X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(encodedPublicKey);
      return keyFactory.generatePublic(publicKeySpec);
   }

   private static byte[] tail(byte[] encodedKey) {
      return Arrays.copyOfRange(encodedKey, encodedKey.length - 32, encodedKey.length);
   }

   private static byte[] prefix(byte[] prefixBytes, byte[] valueBytes) {
      byte[] prefixedBytes = new byte[prefixBytes.length + valueBytes.length];
      int prefixLength = prefixBytes.length;
      System.arraycopy(prefixBytes, 0, prefixedBytes, 0, prefixLength);
      int valueOffset = prefixBytes.length;
      int valueLength = valueBytes.length;
      System.arraycopy(valueBytes, 0, prefixedBytes, valueOffset, valueLength);
      return prefixedBytes;
   }

   static {
      HexFormat.of().parseHex("302e020100300506032b656e04220420");
      Kx25519 instance = new Kx25519();
      INSTANCE = instance;
   }
}
