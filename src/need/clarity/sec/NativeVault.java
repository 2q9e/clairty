package need.clarity.sec;

import java.util.Locale;

public final class NativeVault {
   private static boolean available = false;
   private static boolean tried = false;

   private NativeVault() {
   }

   public static synchronized boolean available() {
      if (!tried) {
         tried = true;
         available = load();
      }

      return available;
   }

   private static boolean load() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: parsing failure!
      //   at org.jetbrains.java.decompiler.modules.decompiler.decompose.DomHelper.parseGraph(DomHelper.java:211)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:166)
      //
      // Bytecode:
      // 000: ldc 66361701
      // 002: istore 59
      // 004: ldc 837080329
      // 006: istore 59
      // 008: ldc "clarity.nativ"
      // 00a: invokestatic java/lang/System.getProperty (Ljava/lang/String;)Ljava/lang/String;
      // 00d: astore 5
      // 00f: aload 5
      // 011: ifnonnull 083
      // 014: ldc 2075870508
      // 016: istore 59
      // 018: ldc "CLARITY_NATIV"
      // 01a: invokestatic java/lang/System.getenv (Ljava/lang/String;)Ljava/lang/String;
      // 01d: astore 5
      // 01f: ldc 256704106
      // 021: istore 59
      // 023: aload 5
      // 025: ifnull 355
      // 028: ldc 784171478
      // 02a: istore 59
      // 02c: aload 5
      // 02e: invokevirtual java/lang/String.isBlank ()Z
      // 031: bipush 0
      // 032: if_icmpne 075
      // 035: ldc 1050476929
      // 037: istore 59
      // 039: aload 5
      // 03b: invokestatic java/lang/System.load (Ljava/lang/String;)V
      // 03e: goto 08a
      // 041: ldc need/clarity/sec/NativeVault
      // 043: invokestatic need/clarity/sec/NativeVault.libName ()Ljava/lang/String;
      // 046: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "/nativ/\u0001" ]
      // 04b: invokevirtual java/lang/Class.getResourceAsStream (Ljava/lang/String;)Ljava/io/InputStream;
      // 04e: astore 6
      // 050: ldc 1865467603
      // 052: istore 59
      // 054: aload 6
      // 056: ifnonnull 07c
      // 059: ldc 390617052
      // 05b: istore 59
      // 05d: ldc 1523529815
      // 05f: istore 59
      // 061: aload 6
      // 063: ifnull 35c
      // 066: ldc 2060268307
      // 068: istore 59
      // 06a: aload 6
      // 06c: invokevirtual java/io/InputStream.close ()V
      // 06f: ldc 294823765
      // 071: istore 59
      // 073: bipush 0
      // 074: ireturn
      // 075: ldc 1853830276
      // 077: istore 59
      // 079: goto 041
      // 07c: ldc 1059491133
      // 07e: istore 59
      // 080: goto 099
      // 083: ldc 256704106
      // 085: istore 59
      // 087: goto 023
      // 08a: ldc 850634063
      // 08c: istore 59
      // 08e: ldc 914558249
      // 090: istore 59
      // 092: ldc 2080058696
      // 094: istore 59
      // 096: goto 11b
      // 099: ldc "clarity"
      // 09b: invokestatic need/clarity/sec/NativeVault.libSuffix ()Ljava/lang/String;
      // 09e: bipush 0
      // 09f: anewarray 91
      // 0a2: invokestatic java/nio/file/Files.createTempFile (Ljava/lang/String;Ljava/lang/String;[Ljava/nio/file/attribute/FileAttribute;)Ljava/nio/file/Path;
      // 0a5: astore 7
      // 0a7: aload 6
      // 0a9: aload 7
      // 0ab: bipush 1
      // 0ac: anewarray 99
      // 0af: astore 52
      // 0b1: getstatic java/nio/file/StandardCopyOption.REPLACE_EXISTING Ljava/nio/file/StandardCopyOption;
      // 0b4: astore 4
      // 0b6: aload 52
      // 0b8: bipush 0
      // 0b9: aload 4
      // 0bb: aastore
      // 0bc: aload 52
      // 0be: invokestatic java/nio/file/Files.copy (Ljava/io/InputStream;Ljava/nio/file/Path;[Ljava/nio/file/CopyOption;)J
      // 0c1: pop2
      // 0c2: aload 7
      // 0c4: invokeinterface java/nio/file/Path.toFile ()Ljava/io/File; 1
      // 0c9: invokevirtual java/io/File.deleteOnExit ()V
      // 0cc: aload 7
      // 0ce: invokeinterface java/nio/file/Path.toAbsolutePath ()Ljava/nio/file/Path; 1
      // 0d3: invokeinterface java/nio/file/Path.toString ()Ljava/lang/String; 1
      // 0d8: invokestatic java/lang/System.load (Ljava/lang/String;)V
      // 0db: ldc 2093921923
      // 0dd: istore 59
      // 0df: aload 6
      // 0e1: ifnull 155
      // 0e4: ldc 341224307
      // 0e6: istore 59
      // 0e8: aload 6
      // 0ea: invokevirtual java/io/InputStream.close ()V
      // 0ed: goto 15c
      // 0f0: astore 55
      // 0f2: aload 6
      // 0f4: ifnull 16b
      // 0f7: ldc 623751700
      // 0f9: istore 59
      // 0fb: aload 6
      // 0fd: invokevirtual java/io/InputStream.close ()V
      // 100: ldc 404401263
      // 102: istore 59
      // 104: goto 146
      // 107: aload 55
      // 109: astore 39
      // 10b: astore 49
      // 10d: aload 39
      // 10f: aload 49
      // 111: invokevirtual java/lang/Throwable.addSuppressed (Ljava/lang/Throwable;)V
      // 114: ldc 48100946
      // 116: istore 59
      // 118: aload 55
      // 11a: athrow
      // 11b: invokestatic need/clarity/sec/NativeVault.harden ()V
      // 11e: ldc 1757875463
      // 120: istore 59
      // 122: goto 137
      // 125: pop
      // 126: ldc 651168491
      // 128: istore 59
      // 12a: ldc 656772432
      // 12c: istore 59
      // 12e: bipush 1
      // 12f: ireturn
      // 130: ldc 943324008
      // 132: istore 59
      // 134: goto 0f0
      // 137: ldc 2115244553
      // 139: istore 59
      // 13b: ldc 893546823
      // 13d: istore 59
      // 13f: ldc 651168491
      // 141: istore 59
      // 143: goto 12a
      // 146: ldc 1865046709
      // 148: istore 59
      // 14a: ldc 1234503731
      // 14c: istore 59
      // 14e: ldc 48100946
      // 150: istore 59
      // 152: goto 118
      // 155: ldc 2080058696
      // 157: istore 59
      // 159: goto 11b
      // 15c: ldc 743569207
      // 15e: istore 59
      // 160: ldc 1591758219
      // 162: istore 59
      // 164: ldc 2080058696
      // 166: istore 59
      // 168: goto 11b
      // 16b: ldc 48100946
      // 16d: istore 59
      // 16f: goto 118
      // 172: ldc 1241930575
      // 174: istore 59
      // 176: goto 125
      // 179: ldc 1291178238
      // 17b: istore 59
      // 17d: goto 107
      // 180: iload 59
      // 182: invokestatic need/clarity/util/OpaqueControlFlow.transformStateKey (I)I
      // 185: lookupswitch 171 12 -1565172840 139 -1059757192 107 -1043342527 181 -539399613 211 -428493797 129 -114005527 201 384807568 223 695046305 191 914380633 235 1178101819 117 1345510010 159 1739491314 149
      // 1f0: ldc 266752397
      // 1f2: iload 59
      // 1f4: ixor
      // 1f5: istore 59
      // 1f7: goto 34d
      // 1fa: iload 59
      // 1fc: ldc 2134634725
      // 1fe: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 201: istore 59
      // 203: goto 34d
      // 206: ldc 1798458209
      // 208: iload 59
      // 20a: ixor
      // 20b: istore 59
      // 20d: goto 34d
      // 210: ldc 61494929
      // 212: iload 59
      // 214: ixor
      // 215: istore 59
      // 217: goto 34d
      // 21a: ldc 1527328028
      // 21c: iload 59
      // 21e: ixor
      // 21f: istore 59
      // 221: goto 34d
      // 224: iload 59
      // 226: ldc 1576707757
      // 228: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 22b: istore 59
      // 22d: goto 34d
      // 230: new java/lang/IllegalAccessException
      // 233: dup
      // 234: ldc "Error in hash"
      // 236: invokespecial java/lang/IllegalAccessException.<init> (Ljava/lang/String;)V
      // 239: athrow
      // 23a: ldc 801441418
      // 23c: iload 59
      // 23e: ixor
      // 23f: istore 59
      // 241: goto 34d
      // 244: ldc 852578294
      // 246: iload 59
      // 248: ixor
      // 249: istore 59
      // 24b: goto 34d
      // 24e: ldc 685404383
      // 250: iload 59
      // 252: ixor
      // 253: istore 59
      // 255: goto 34d
      // 258: iload 59
      // 25a: ldc 1812451498
      // 25c: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 25f: istore 59
      // 261: goto 34d
      // 264: iload 59
      // 266: ldc 354487216
      // 268: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 26b: istore 59
      // 26d: goto 34d
      // 270: ldc 825030409
      // 272: iload 59
      // 274: ixor
      // 275: istore 59
      // 277: goto 34d
      // 27a: iload 59
      // 27c: invokestatic need/clarity/util/OpaqueControlFlow.transformStateKey (I)I
      // 27f: lookupswitch 175 10 -1893291959 99 -1170030880 197 -697722725 131 -696663366 119 -572905117 165 -186119159 89 1945740323 153 1978404529 109 2038838939 143 2053632848 185
      // 2d8: ldc 694287459
      // 2da: iload 59
      // 2dc: ixor
      // 2dd: istore 59
      // 2df: goto 34d
      // 2e2: ldc 639117547
      // 2e4: iload 59
      // 2e6: ixor
      // 2e7: istore 59
      // 2e9: goto 34d
      // 2ec: ldc 960592948
      // 2ee: iload 59
      // 2f0: ixor
      // 2f1: istore 59
      // 2f3: goto 34d
      // 2f6: iload 59
      // 2f8: ldc 1295238581
      // 2fa: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 2fd: istore 59
      // 2ff: goto 34d
      // 302: iload 59
      // 304: ldc 1831980785
      // 306: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 309: istore 59
      // 30b: goto 34d
      // 30e: ldc 2026650417
      // 310: iload 59
      // 312: ixor
      // 313: istore 59
      // 315: goto 34d
      // 318: iload 59
      // 31a: ldc 2038679910
      // 31c: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 31f: istore 59
      // 321: goto 34d
      // 324: ldc 1816639694
      // 326: iload 59
      // 328: ixor
      // 329: istore 59
      // 32b: goto 34d
      // 32e: new java/io/IOException
      // 331: dup
      // 332: ldc "Error in hash"
      // 334: invokespecial java/io/IOException.<init> (Ljava/lang/String;)V
      // 337: athrow
      // 338: iload 59
      // 33a: ldc 414188424
      // 33c: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 33f: istore 59
      // 341: goto 34d
      // 344: iload 59
      // 346: ldc 11840062
      // 348: invokestatic need/clarity/sec/NativeVault.jqavxpqfjjdmwbdh (II)I
      // 34b: istore 59
      // 34d: pop
      // 34e: ldc 402456034
      // 350: iload 59
      // 352: ixor
      // 353: i2b
      // 354: ireturn
      // 355: ldc 1853830276
      // 357: istore 59
      // 359: goto 041
      // 35c: ldc 294823765
      // 35e: istore 59
      // 360: goto 073
   }

   private static boolean isWindows() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
   }

   private static boolean isMac() {
      String var2 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      boolean var9;
      if (!var2.contains("mac") && !var2.contains("darwin")) {
         var9 = false;
      } else {
         var9 = true;
      }

      return var9;
   }

   private static String libName() {
      String var2;
      if (isWindows()) {
         var2 = "libclarity.dll";
      } else if (isMac()) {
         var2 = "libclarity.dylib";
      } else {
         var2 = "libclarity.so";
      }

      return var2;
   }

   private static String libSuffix() {
      String var1;
      if (isWindows()) {
         var1 = ".dll";
      } else if (isMac()) {
         var1 = ".dylib";
      } else {
         var1 = ".so";
      }

      return var1;
   }

   public static native void putKey(String var0, byte[] var1);

   public static native byte[] decrypt(String var0, byte[] var1);

   public static native void wipe(String var0);

   public static native void harden();

   public static native int selfCheck();

   public static native byte[] kxInit();

   public static native boolean kxFinish(byte[] var0, byte[] var1);

   public static native byte[] decryptWrapped(String var0, byte[] var1, byte[] var2);

   public static native boolean hasPin();

   public static byte[] decryptOnce(String var0, byte[] var1, byte[] var2) {
      if (available() && var1 != null) {
         byte[] var5;
         try {
            putKey(var0, var1);
            var5 = decrypt(var0, var2);
         } catch (Throwable var10) {
            try {
               wipe(var0);
            } catch (Throwable var8) {
            }

            throw var10;
         }

         try {
            wipe(var0);
         } catch (Throwable var9) {
         }

         return var5;
      } else {
         return null;
      }
   }

   private static int jqavxpqfjjdmwbdh(int var0, int var1) {
      return var1 ^ var0;
   }
}
