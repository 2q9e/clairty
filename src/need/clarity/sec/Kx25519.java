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
   private volatile PrivateKey priv;
   private volatile byte[] wrapKey;

   private Kx25519() {
   }

   public static Kx25519 get() {
      return INSTANCE;
   }

   public static boolean hasPin() {
      byte[] var2 = PIN;
      int var3 = var2.length;

      for (int var4 = 0; var4 < var3; var4++) {
         if (var2[var4] != 0) {
            return true;
         }
      }

      return false;
   }

   public synchronized byte[] init() {
      try {
         KeyPairGenerator var3 = KeyPairGenerator.getInstance("XDH");
         var3.initialize(NamedParameterSpec.X25519);
         KeyPair var4 = var3.generateKeyPair();
         this.priv = var4.getPrivate();
         this.wrapKey = null;
         return tail(var4.getPublic().getEncoded());
      } catch (Throwable var15) {
         return null;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public synchronized boolean finish(byte[] var1) {
      try {
         if (this.priv == null) {
            return false;
         }
      } catch (Throwable var30) {
         return false;
      }

      boolean var22;
      label33: {
         try {
            KeyAgreement var6 = KeyAgreement.getInstance("XDH");
            var6.init(this.priv);
            var6.doPhase(parsePublic(PIN), true);
            byte[] var27 = hkdf32(var6.generateSecret(), var1, "clarity/v1/kx");
            this.wrapKey = var27;
            if (this.wrapKey != null) {
               var22 = true;
               break label33;
            }
         } catch (Throwable var31) {
            return false;
         }

         try {
            var22 = false;
         } catch (Throwable var29) {
            return false;
         }
      }

      try {
         return var22;
      } catch (Throwable var28) {
         return false;
      }
   }

   public byte[] unwrap(byte[] param1, byte[] param2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: parsing failure!
      //   at org.jetbrains.java.decompiler.modules.decompiler.decompose.DomHelper.parseGraph(DomHelper.java:211)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:166)
      //
      // Bytecode:
      // 00: aload 0
      // 01: getfield need/clarity/sec/Kx25519.wrapKey [B
      // 04: astore 5
      // 06: aload 5
      // 08: ifnull 3f
      // 0b: aload 2
      // 0c: ifnonnull 18
      // 0f: aconst_null
      // 10: astore 21
      // 12: aload 21
      // 14: areturn
      // 15: goto 3c
      // 18: aload 5
      // 1a: aload 1
      // 1b: invokestatic need/clarity/sec/Kx25519.gcmOpen ([B[B)[B
      // 1e: astore 6
      // 20: aload 6
      // 22: ifnonnull 2b
      // 25: aconst_null
      // 26: astore 14
      // 28: aload 14
      // 2a: areturn
      // 2b: aload 6
      // 2d: aload 2
      // 2e: invokestatic need/clarity/sec/Kx25519.gcmOpen ([B[B)[B
      // 31: aload 6
      // 33: bipush 0
      // 34: invokestatic java/util/Arrays.fill ([BB)V
      // 37: astore 20
      // 39: aload 20
      // 3b: areturn
      // 3c: pop
      // 3d: aconst_null
      // 3e: areturn
      // 3f: goto 0f
   }

   private static byte[] gcmOpen(byte[] var0, byte[] var1) {
      try {
         byte[] var8 = Arrays.copyOf(var1, 12);
         int var24 = var1.length;
         byte[] var10000 = Arrays.copyOfRange(var1, 12, var24);
         Cipher var10 = Cipher.getInstance("AES/GCM/NoPadding");
         String var6 = "AES";
         SecretKeySpec var25 = new SecretKeySpec(var0, var6);
         GCMParameterSpec var26 = new GCMParameterSpec(128, var8);
         var10.init(2, var25, var26);
         byte[] var23 = var10000;
         return var10.doFinal(var23);
      } catch (Throwable var27) {
         return null;
      }
   }

   private static byte[] hkdf32(byte[] var0, byte[] var1, String var2) {
      Mac var7 = Mac.getInstance("HmacSHA256");
      byte[] var14;
      if (var1 != null && var1.length != 0) {
         var14 = var1;
      } else {
         var14 = new byte[32];
      }

      String var6 = "HmacSHA256";
      SecretKeySpec var4 = new SecretKeySpec(var14, var6);
      var7.init(var4);
      byte[] var30 = var7.doFinal(var0);
      String var31 = "HmacSHA256";
      SecretKeySpec var25 = new SecretKeySpec(var30, var31);
      var7.init(var25);
      var7.update(var2.getBytes(StandardCharsets.UTF_8));
      var7.update((byte)1);
      return var7.doFinal();
   }

   private static PublicKey parsePublic(byte[] var0) {
      KeyFactory var10000 = KeyFactory.getInstance("XDH");
      byte[] var7 = prefix(SPKI_PREFIX, var0);
      X509EncodedKeySpec var2 = new X509EncodedKeySpec(var7);
      return var10000.generatePublic(var2);
   }

   private static byte[] tail(byte[] var0) {
      return Arrays.copyOfRange(var0, var0.length - 32, var0.length);
   }

   private static byte[] prefix(byte[] var0, byte[] var1) {
      byte[] var7 = new byte[var0.length + var1.length];
      int var20 = var0.length;
      System.arraycopy(var0, 0, var7, 0, var20);
      int var19 = var0.length;
      int var22 = var1.length;
      System.arraycopy(var1, 0, var7, var19, var22);
      return var7;
   }

   static {
      HexFormat.of().parseHex("302e020100300506032b656e04220420");
      Kx25519 var7 = new Kx25519();
      INSTANCE = var7;
   }
}
