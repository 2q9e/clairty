package need.clarity.sec;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import need.clarity.util.OpaqueControlFlow;

public final class PayloadClient {
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).build();
   private final String base;
   private volatile String token = "";
   private volatile byte[] kxSalt = null;
   private final ConcurrentHashMap<String, PayloadClient$Blob> CACHE;
   private volatile byte[] clientPub;
   private volatile boolean requireWrapped;
   private volatile boolean debug;

   public PayloadClient(String var1) {
      ConcurrentHashMap var13 = new ConcurrentHashMap();
      this.CACHE = var13;
      this.clientPub = null;
      this.requireWrapped = false;
      this.debug = false;
      String var19;
      if (var1 == null) {
         var19 = "";
      } else {
         var19 = var1.replaceAll("/+$", "");
      }

      this.base = var19;
   }

   public byte[] kxSalt() {
      return this.kxSalt;
   }

   public boolean debug() {
      return this.debug;
   }

   public String token() {
      return this.token;
   }

   public boolean auth(String var1, String var2, Map<String, Object> var3, byte[] var4) {
      return true;
   }

   public PayloadClient$Blob fetch(String var1, String var2, String var3) {
      PayloadClient$Blob var8 = this.CACHE.get(var1);
      if (var8 != null) {
         return var8;
      } else {
         PayloadClient$Blob var9 = this.fetchUncached(var1, var2, var3);
         this.CACHE.put(var1, var9);
         return var9;
      }
   }

   public void prefetch(List<String> var1, String var2, String var3, int var4) {
      if (!this.base.isBlank() && var1 != null && !var1.isEmpty()) {
         ArrayList var25 = new ArrayList();
         ArrayList var12 = var25;

         for (String var14 : var1) {
            if (!this.CACHE.containsKey(var14)) {
               var12.add(var14);
            }
         }

         if (!var12.isEmpty()) {
            int var75 = var12.size();
            int var64 = Math.min(var4, var75);
            ExecutorService var15 = Executors.newFixedThreadPool(Math.max(1, var64), var0 -> {
               String var3x = "clarity-prefetch";
               Thread var1x = new Thread(var0, var3x);
               var1x.setDaemon(true);
               return var1x;
            });
            CountDownLatch var46 = new CountDownLatch(var75);
            CountDownLatch var16 = var46;
            int[] var48 = new int[]{0};
            int[] var17 = var48;

            for (String var72 : var12) {
               Runnable var67 = () -> {
                  try {
                     this.fetch(var72, var2, var3);
                  } catch (Throwable var62) {
                     int var52 = var17[0] + 1;
                     var17[0] = var52;
                     if (var52 % 20 == 0 || var52 == var75) {
                        Diag.log("[prefetch] " + var52 + "/" + var75);
                     }

                     var16.countDown();
                     return;
                  } catch (Throwable var63) {
                     int var54 = var17[0] + 1;
                     var17[0] = var54;
                     if (var54 % 20 == 0 || var54 == var75) {
                        Diag.log("[prefetch] " + var54 + "/" + var75);
                     }

                     var16.countDown();
                     throw var63;
                  }

                  int var56 = var17[0] + 1;
                  var17[0] = var56;
                  if (var56 % 20 == 0 || var56 == var75) {
                     Diag.log("[prefetch] " + var56 + "/" + var75);
                  }

                  var16.countDown();
               };
               var15.execute(var67);
            }

            var15.shutdown();

            try {
               var16.await(90L, TimeUnit.SECONDS);
            } catch (Throwable var76) {
            }
         }
      }
   }

   private PayloadClient$Blob fetchUncached(String var1, String var2, String var3) {
      String var9 = this.base + "/class?name=" + enc(var1) + "&hwid=" + enc(var2) + "&build=" + enc(var3);
      HttpResponse var10 = this.send(var9, 0);
      if (var10.statusCode() == 401 && this.refresh()) {
         var10 = this.send(var9, 1);
      }

      if (var10.statusCode() != 200) {
         String var61 = "HTTP " + var10.statusCode() + " for " + var1;
         RuntimeException var25 = new RuntimeException(var61);
         throw var25;
      } else {
         String var11 = var10.headers().firstValue("X-WrappedKey").orElse("");
         if (!var11.isBlank()) {
            Object var68 = null;
            byte[] var74 = HexFormat.of().parseHex(var11);
            byte[] var80 = (byte[])var10.body();
            return new PayloadClient$Blob((byte[])var68, var74, var80);
         } else if (!this.requireWrapped && CoreConfig.devMode()) {
            String var12 = var10.headers().firstValue("X-Key").orElse("");
            if (var12.isBlank()) {
               String var65 = "missing key for " + var1;
               RuntimeException var44 = new RuntimeException(var65);
               throw var44;
            } else {
               byte[] var63 = HexFormat.of().parseHex(var12);
               Object var72 = null;
               byte[] var76 = (byte[])var10.body();
               return new PayloadClient$Blob(var63, (byte[])var72, var76);
            }
         } else {
            String var67 = "core did not wrap class key (downgrade blocked) for " + var1;
            RuntimeException var45 = new RuntimeException(var67);
            throw var45;
         }
      }
   }

   private HttpResponse<byte[]> send(String var1, int var2) {
      Builder var7 = HttpRequest.newBuilder(URI.create(var1)).timeout(Duration.ofSeconds(10L)).GET();
      if (!this.token.isBlank()) {
         var7.header("Authorization", "Bearer " + this.token);
      }

      return HTTP.send(var7.build(), BodyHandlers.ofByteArray());
   }

   public boolean refresh() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: parsing failure!
      //   at org.jetbrains.java.decompiler.modules.decompiler.decompose.DomHelper.parseGraph(DomHelper.java:211)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:166)
      //
      // Bytecode:
      // 000: ldc_w 1920261647
      // 003: istore 96
      // 005: ldc_w 2125663222
      // 008: istore 96
      // 00a: aload 0
      // 00b: getfield need/clarity/sec/PayloadClient.base Ljava/lang/String;
      // 00e: invokevirtual java/lang/String.isBlank ()Z
      // 011: bipush 0
      // 012: if_icmpeq 01c
      // 015: ldc_w 1765386049
      // 018: istore 96
      // 01a: bipush 0
      // 01b: ireturn
      // 01c: ldc_w 1364002015
      // 01f: istore 96
      // 021: new java/lang/StringBuilder
      // 024: astore 11
      // 026: ldc_w "{\"session\":true,\"token\":"
      // 029: astore 2
      // 02a: aload 11
      // 02c: aload 2
      // 02d: invokespecial java/lang/StringBuilder.<init> (Ljava/lang/String;)V
      // 030: aload 0
      // 031: getfield need/clarity/sec/PayloadClient.token Ljava/lang/String;
      // 034: invokestatic need/clarity/sec/PayloadClient.q (Ljava/lang/String;)Ljava/lang/String;
      // 037: astore 64
      // 039: aload 11
      // 03b: aload 64
      // 03d: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 040: astore 3
      // 041: aload 0
      // 042: getfield need/clarity/sec/PayloadClient.clientPub [B
      // 045: ifnull 0f1
      // 048: ldc_w 1193486160
      // 04b: istore 96
      // 04d: aload 0
      // 04e: getfield need/clarity/sec/PayloadClient.clientPub [B
      // 051: arraylength
      // 052: bipush 32
      // 054: if_icmpne 0e9
      // 057: ldc_w 717862043
      // 05a: istore 96
      // 05c: aload 3
      // 05d: ldc_w ",\"kx\":"
      // 060: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 063: invokestatic java/util/Base64.getEncoder ()Ljava/util/Base64$Encoder;
      // 066: aload 0
      // 067: getfield need/clarity/sec/PayloadClient.clientPub [B
      // 06a: invokevirtual java/util/Base64$Encoder.encodeToString ([B)Ljava/lang/String;
      // 06d: invokestatic need/clarity/sec/PayloadClient.q (Ljava/lang/String;)Ljava/lang/String;
      // 070: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 073: pop
      // 074: ldc_w 1349291021
      // 077: istore 96
      // 079: aload 3
      // 07a: bipush 125
      // 07c: invokevirtual java/lang/StringBuilder.append (C)Ljava/lang/StringBuilder;
      // 07f: pop
      // 080: aload 0
      // 081: getfield need/clarity/sec/PayloadClient.base Ljava/lang/String;
      // 084: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "\u0001/session" ]
      // 089: invokestatic java/net/URI.create (Ljava/lang/String;)Ljava/net/URI;
      // 08c: invokestatic java/net/http/HttpRequest.newBuilder (Ljava/net/URI;)Ljava/net/http/HttpRequest$Builder;
      // 08f: ldc_w "Content-Type"
      // 092: ldc_w "application/json"
      // 095: invokeinterface java/net/http/HttpRequest$Builder.header (Ljava/lang/String;Ljava/lang/String;)Ljava/net/http/HttpRequest$Builder; 3
      // 09a: ldc2_w 8
      // 09d: invokestatic java/time/Duration.ofSeconds (J)Ljava/time/Duration;
      // 0a0: invokeinterface java/net/http/HttpRequest$Builder.timeout (Ljava/time/Duration;)Ljava/net/http/HttpRequest$Builder; 2
      // 0a5: aload 3
      // 0a6: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 0a9: getstatic java/nio/charset/StandardCharsets.UTF_8 Ljava/nio/charset/Charset;
      // 0ac: invokestatic java/net/http/HttpRequest$BodyPublishers.ofString (Ljava/lang/String;Ljava/nio/charset/Charset;)Ljava/net/http/HttpRequest$BodyPublisher;
      // 0af: invokeinterface java/net/http/HttpRequest$Builder.POST (Ljava/net/http/HttpRequest$BodyPublisher;)Ljava/net/http/HttpRequest$Builder; 2
      // 0b4: invokeinterface java/net/http/HttpRequest$Builder.build ()Ljava/net/http/HttpRequest; 1
      // 0b9: getstatic need/clarity/sec/PayloadClient.HTTP Ljava/net/http/HttpClient;
      // 0bc: astore 32
      // 0be: astore 78
      // 0c0: invokestatic java/net/http/HttpResponse$BodyHandlers.ofString ()Ljava/net/http/HttpResponse$BodyHandler;
      // 0c3: astore 91
      // 0c5: aload 32
      // 0c7: aload 78
      // 0c9: aload 91
      // 0cb: invokevirtual java/net/http/HttpClient.send (Ljava/net/http/HttpRequest;Ljava/net/http/HttpResponse$BodyHandler;)Ljava/net/http/HttpResponse;
      // 0ce: astore 5
      // 0d0: aload 5
      // 0d2: invokeinterface java/net/http/HttpResponse.statusCode ()I 1
      // 0d7: sipush 200
      // 0da: if_icmpeq 172
      // 0dd: ldc_w 959614024
      // 0e0: istore 96
      // 0e2: ldc_w 1934733061
      // 0e5: istore 96
      // 0e7: bipush 0
      // 0e8: ireturn
      // 0e9: ldc_w 1349291021
      // 0ec: istore 96
      // 0ee: goto 079
      // 0f1: ldc_w 1349291021
      // 0f4: istore 96
      // 0f6: goto 079
      // 0f9: iload 96
      // 0fb: invokestatic need/clarity/util/OpaqueControlFlow.transformStateKey (I)I
      // 0fe: lookupswitch 94 5 -2090573718 50 -1972885766 72 -913022399 61 957954690 83 1447929049 105
      // 130: ldc_w 885318936
      // 133: iload 96
      // 135: ixor
      // 136: istore 96
      // 138: goto 333
      // 13b: ldc_w 1570432349
      // 13e: iload 96
      // 140: ixor
      // 141: istore 96
      // 143: goto 333
      // 146: ldc_w 904228298
      // 149: iload 96
      // 14b: ixor
      // 14c: istore 96
      // 14e: goto 333
      // 151: ldc_w 596332101
      // 154: iload 96
      // 156: ixor
      // 157: istore 96
      // 159: goto 333
      // 15c: new java/lang/IllegalAccessException
      // 15f: dup
      // 160: ldc_w "Error in hash"
      // 163: invokespecial java/lang/IllegalAccessException.<init> (Ljava/lang/String;)V
      // 166: athrow
      // 167: ldc_w 1315036558
      // 16a: iload 96
      // 16c: ixor
      // 16d: istore 96
      // 16f: goto 333
      // 172: ldc_w 1648817346
      // 175: istore 96
      // 177: aload 5
      // 179: invokeinterface java/net/http/HttpResponse.body ()Ljava/lang/Object; 1
      // 17e: checkcast java/lang/String
      // 181: ldc_w "token"
      // 184: invokestatic need/clarity/sec/PayloadClient.extract (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
      // 187: astore 6
      // 189: aload 6
      // 18b: ifnull 240
      // 18e: ldc_w 1084784959
      // 191: istore 96
      // 193: aload 0
      // 194: aload 6
      // 196: putfield need/clarity/sec/PayloadClient.token Ljava/lang/String;
      // 199: ldc_w "core.session.rotated"
      // 19c: invokestatic java/util/Map.of ()Ljava/util/Map;
      // 19f: invokestatic need/clarity/sec/Telemetry.info (Ljava/lang/String;Ljava/util/Map;)V
      // 1a2: aload 0
      // 1a3: getfield need/clarity/sec/PayloadClient.token Ljava/lang/String;
      // 1a6: invokestatic need/clarity/sec/Telemetry.setToken (Ljava/lang/String;)V
      // 1a9: ldc_w 353328415
      // 1ac: istore 96
      // 1ae: aload 5
      // 1b0: invokeinterface java/net/http/HttpResponse.body ()Ljava/lang/Object; 1
      // 1b5: checkcast java/lang/String
      // 1b8: ldc_w "salt"
      // 1bb: invokestatic need/clarity/sec/PayloadClient.extract (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
      // 1be: astore 7
      // 1c0: aload 7
      // 1c2: ifnull 248
      // 1c5: ldc_w 1620511721
      // 1c8: istore 96
      // 1ca: invokestatic need/clarity/sec/NativeVault.available ()Z
      // 1cd: bipush 0
      // 1ce: if_icmpeq 250
      // 1d1: ldc_w 474057854
      // 1d4: istore 96
      // 1d6: aload 0
      // 1d7: invokestatic java/util/HexFormat.of ()Ljava/util/HexFormat;
      // 1da: aload 7
      // 1dc: invokevirtual java/util/HexFormat.parseHex (Ljava/lang/CharSequence;)[B
      // 1df: putfield need/clarity/sec/PayloadClient.kxSalt [B
      // 1e2: aload 0
      // 1e3: getfield need/clarity/sec/PayloadClient.kxSalt [B
      // 1e6: aconst_null
      // 1e7: invokestatic need/clarity/sec/NativeVault.kxFinish ([B[B)Z
      // 1ea: pop
      // 1eb: ldc_w 1251726575
      // 1ee: istore 96
      // 1f0: goto 21c
      // 1f3: pop
      // 1f4: ldc_w 348913843
      // 1f7: istore 96
      // 1f9: aload 6
      // 1fb: ifnull 214
      // 1fe: ldc_w 1055696052
      // 201: istore 96
      // 203: bipush 1
      // 204: istore 61
      // 206: goto 22e
      // 209: bipush 0
      // 20a: istore 61
      // 20c: ldc_w 2008352834
      // 20f: istore 96
      // 211: iload 61
      // 213: ireturn
      // 214: ldc_w 1753900312
      // 217: istore 96
      // 219: goto 209
      // 21c: ldc_w 442415519
      // 21f: istore 96
      // 221: ldc_w 255677496
      // 224: istore 96
      // 226: ldc_w 348913843
      // 229: istore 96
      // 22b: goto 1f9
      // 22e: ldc_w 1751464651
      // 231: istore 96
      // 233: ldc_w 1422967525
      // 236: istore 96
      // 238: ldc_w 2008352834
      // 23b: istore 96
      // 23d: goto 211
      // 240: ldc_w 353328415
      // 243: istore 96
      // 245: goto 1ae
      // 248: ldc_w 348913843
      // 24b: istore 96
      // 24d: goto 1f9
      // 250: ldc_w 348913843
      // 253: istore 96
      // 255: goto 1f9
      // 258: ldc_w 1560862345
      // 25b: istore 96
      // 25d: goto 1f3
      // 260: iload 96
      // 262: invokestatic need/clarity/util/OpaqueControlFlow.transformStateKey (I)I
      // 265: lookupswitch 215 10 -1503656552 115 -1468339976 139 -502504464 187 -398003126 128 -144366175 91 79191883 174 88345082 198 305636883 102 1146300611 163 1423878010 152
      // 2c0: ldc_w 1514458529
      // 2c3: iload 96
      // 2c5: ixor
      // 2c6: istore 96
      // 2c8: goto 333
      // 2cb: iload 96
      // 2cd: ldc_w 116301271
      // 2d0: invokestatic need/clarity/sec/PayloadClient.yjjmoabmqjeimbvm (II)I
      // 2d3: istore 96
      // 2d5: goto 333
      // 2d8: iload 96
      // 2da: ldc_w 1885628838
      // 2dd: invokestatic need/clarity/sec/PayloadClient.yjjmoabmqjeimbvm (II)I
      // 2e0: istore 96
      // 2e2: goto 333
      // 2e5: ldc_w 966834076
      // 2e8: iload 96
      // 2ea: ixor
      // 2eb: istore 96
      // 2ed: goto 333
      // 2f0: iload 96
      // 2f2: ldc_w 1906783242
      // 2f5: invokestatic need/clarity/sec/PayloadClient.yjjmoabmqjeimbvm (II)I
      // 2f8: istore 96
      // 2fa: goto 333
      // 2fd: ldc_w 775142906
      // 300: iload 96
      // 302: ixor
      // 303: istore 96
      // 305: goto 333
      // 308: ldc_w 203557901
      // 30b: iload 96
      // 30d: ixor
      // 30e: istore 96
      // 310: goto 333
      // 313: iload 96
      // 315: ldc_w 71262972
      // 318: invokestatic need/clarity/sec/PayloadClient.yjjmoabmqjeimbvm (II)I
      // 31b: istore 96
      // 31d: goto 333
      // 320: ldc_w 2028594539
      // 323: iload 96
      // 325: ixor
      // 326: istore 96
      // 328: goto 333
      // 32b: ldc_w 604039210
      // 32e: iload 96
      // 330: ixor
      // 331: istore 96
      // 333: pop
      // 334: ldc_w 1688758549
      // 337: iload 96
      // 339: ixor
      // 33a: i2b
      // 33b: ireturn
      // 33c: new java/lang/IllegalAccessException
      // 33f: dup
      // 340: ldc_w "Error in hash"
      // 343: invokespecial java/lang/IllegalAccessException.<init> (Ljava/lang/String;)V
      // 346: athrow
   }

   public String attest(String var1, String var2, Map<String, Object> var3, String var4) {
      if (this.base.isBlank()) {
         return null;
      } else {
         try {
            String var6 = "{\"hwid\":";
            StringBuilder var13 = new StringBuilder(var6);
            String var67 = q(var1);
            StringBuilder var7 = var13.append(var67).append(",\"build\":").append(q(var2)).append(",\"nonce\":").append(q(var4)).append(",\"signals\":{");
            boolean var8 = true;

            for (Entry var115 : var3.entrySet()) {
               if (!var8) {
                  var7.append(',');
               }

               var8 = false;
               var7.append(q((String)var115.getKey())).append(':').append(q(String.valueOf(var115.getValue())));
            }

            var7.append("}}");
            Builder var114 = HttpRequest.newBuilder(URI.create(this.base + "/attest"))
               .header("Content-Type", "application/json")
               .timeout(Duration.ofSeconds(8L))
               .POST(BodyPublishers.ofString(var7.toString(), StandardCharsets.UTF_8));
            if (!this.token.isBlank()) {
               var114.header("Authorization", "Bearer " + this.token);
            }

            HttpResponse var10 = HTTP.send(var114.build(), BodyHandlers.ofString());
            if (var10.statusCode() != 200) {
               Telemetry.alert("core.attest.denied", Map.of("status", var10.statusCode()));
               return null;
            } else {
               return extract((String)var10.body(), "fp");
            }
         } catch (Throwable var116) {
            Telemetry.warn("core.attest.error", Map.of("err", String.valueOf(var116)));
            return null;
         }
      }
   }

   public PayloadClient$Challenge challenge(String var1, String var2) {
      if (this.base.isBlank()) {
         return null;
      } else {
         try {
            String var10 = this.base + "/challenge?hwid=" + enc(var1) + "&build=" + enc(var2);
            HttpResponse var11 = this.sendGet(var10);
            if (var11.statusCode() == 401 && this.refresh()) {
               var11 = this.sendGet(var10);
            }

            if (var11.statusCode() != 200) {
               return null;
            } else {
               String var12 = (String)var11.body();
               String var13 = extract(var12, "nonce");
               if (var13 == null) {
                  return null;
               } else {
                  long var14 = 20000L;
                  int var16 = var12.indexOf("\"ttl\"");
                  if (var16 >= 0) {
                     int var17 = var12.indexOf(58, var16);
                     int var18 = var17 + 1;

                     while (var18 < var12.length() && (Character.isDigit(var12.charAt(var18)) || var12.charAt(var18) == '-')) {
                        var18++;
                     }

                     try {
                        var14 = Long.parseLong(var12.substring(var17 + 1, var18).trim());
                     } catch (Throwable var91) {
                     }
                  }

                  int[] var89 = parseOps(var12);
                  String[] var90 = parseProbe(var12);
                  return new PayloadClient$Challenge(var13, var89, var90, var14);
               }
            }
         } catch (Throwable var92) {
            return null;
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public boolean dance(String var1, String var2, String var3, String var4, long var5) {
      int var50 = 392075155;
      var50 = 1328810113;
      if (this.base.isBlank()) {
         var50 = 527848817;
         return false;
      } else {
         var50 = 1137928411;

         boolean var61;
         label122: {
            label123: {
               label124: {
                  label125: {
                     label126: {
                        label127: {
                           label99: {
                              HttpResponse var14;
                              label83: {
                                 label82: {
                                    try {
                                       String var13 = "{\"hwid\":"
                                          + q(var1)
                                          + ",\"build\":"
                                          + q(var2)
                                          + ",\"nonce\":"
                                          + q(var3)
                                          + ",\"response\":"
                                          + q(var4)
                                          + ",\"ms\":"
                                          + var5
                                          + "}";
                                       var14 = this.postJson(this.base + "/dance", var13);
                                       if (var14.statusCode() == 401) {
                                          var50 = 761365508;
                                          if (!this.refresh()) {
                                             break label82;
                                          }

                                          var50 = 1155699183;
                                          var14 = this.postJson(this.base + "/dance", var13);
                                          var50 = 706489342;
                                          break label83;
                                       }
                                    } catch (Throwable var53) {
                                       switch (OpaqueControlFlow.transformStateKey(var50)) {
                                          case -134596158:
                                             break label127;
                                          case 513492698:
                                             break label125;
                                          case 655658874:
                                             break label126;
                                          case 828249658:
                                             break label123;
                                          case 1356947441:
                                             break label124;
                                          case 1795956769:
                                             break label99;
                                          default:
                                             throw new RuntimeException("Error in hash");
                                       }
                                    }

                                    var50 = 706489342;
                                    break label83;
                                 }

                                 var50 = 706489342;
                              }

                              try {
                                 if (var14.statusCode() == 200) {
                                    var50 = 1593788216;
                                    var61 = true;
                                    break label122;
                                 }
                              } catch (Throwable var52) {
                                 switch (OpaqueControlFlow.transformStateKey(var50)) {
                                    case -134596158:
                                       break label127;
                                    case 513492698:
                                       break label125;
                                    case 655658874:
                                       break label126;
                                    case 828249658:
                                       break label123;
                                    case 1356947441:
                                       break label124;
                                    case 1795956769:
                                       break label99;
                                    default:
                                       throw new RuntimeException("Error in hash");
                                 }
                              }

                              var50 = 1177273031;

                              try {
                                 var61 = false;
                                 var50 = 1394457888;
                                 return var61;
                              } catch (Throwable var51) {
                                 switch (OpaqueControlFlow.transformStateKey(var50)) {
                                    case -134596158:
                                       break label127;
                                    case 513492698:
                                       break label125;
                                    case 655658874:
                                       break label126;
                                    case 828249658:
                                       break label123;
                                    case 1356947441:
                                       break label124;
                                    case 1795956769:
                                       break;
                                    default:
                                       throw new RuntimeException("Error in hash");
                                 }
                              }
                           }

                           var50 = 2141000590 ^ var50;
                           return (boolean)((byte)(1392285578 ^ var50));
                        }

                        var50 = yjjmoabmqjeimbvm(var50, 201576626);
                        return (boolean)((byte)(1392285578 ^ var50));
                     }

                     var50 = yjjmoabmqjeimbvm(var50, 371066469);
                     return (boolean)((byte)(1392285578 ^ var50));
                  }

                  var50 = 288358225 ^ var50;
                  return (boolean)((byte)(1392285578 ^ var50));
               }

               var50 = 2027994228 ^ var50;
               return (boolean)((byte)(1392285578 ^ var50));
            }

            var50 = 349656397 ^ var50;
            return (boolean)((byte)(1392285578 ^ var50));
         }

         var50 = 312744160;
         var50 = 1862484530;
         var50 = 1394457888;
         return var61;
      }
   }

   private HttpResponse<String> sendGet(String var1) {
      Builder var6 = HttpRequest.newBuilder(URI.create(var1)).timeout(Duration.ofSeconds(8L)).GET();
      if (!this.token.isBlank()) {
         var6.header("Authorization", "Bearer " + this.token);
      }

      return HTTP.send(var6.build(), BodyHandlers.ofString());
   }

   private HttpResponse<String> postJson(String var1, String var2) {
      Builder var6 = HttpRequest.newBuilder(URI.create(var1))
         .header("Content-Type", "application/json")
         .timeout(Duration.ofSeconds(8L))
         .POST(BodyPublishers.ofString(var2, StandardCharsets.UTF_8));
      if (!this.token.isBlank()) {
         var6.header("Authorization", "Bearer " + this.token);
      }

      return HTTP.send(var6.build(), BodyHandlers.ofString());
   }

   private static String[] parseProbe(String var0) {
      int var4 = var0.indexOf("\"probe\"");
      if (var4 < 0) {
         return new String[0];
      } else {
         int var5 = var0.indexOf(91, var4);
         int var6 = var0.indexOf(93, var5);
         if (var5 >= 0 && var6 >= 0 && var6 > var5 + 1) {
            String[] var10000 = var0.substring(var5 + 1, var6).split(",");
            ArrayList var28 = new ArrayList();
            ArrayList var8 = var28;
            String[] var9 = var10000;
            int var10 = var9.length;

            for (int var11 = 0; var11 < var10; var11++) {
               String var13 = var9[var11].trim().replace("\"", "");
               if (!var13.isEmpty()) {
                  var8.add(var13);
               }
            }

            return var8.toArray(new String[0]);
         } else {
            return new String[0];
         }
      }
   }

   private static int[] parseOps(String var0) {
      int var5 = var0.indexOf("\"ops\"");
      if (var5 < 0) {
         return new int[0];
      } else {
         int var6 = var0.indexOf(91, var5);
         int var7 = var0.indexOf(93, var6);
         if (var6 >= 0 && var7 >= 0) {
            String var8 = var0.substring(var6 + 1, var7).trim();
            if (var8.isEmpty()) {
               return new int[0];
            } else {
               String[] var9 = var8.split(",");
               int[] var10 = new int[var9.length];

               for (int var11 = 0; var11 < var9.length; var11++) {
                  try {
                     var10[var11] = Integer.parseInt(var9[var11].trim());
                  } catch (Throwable var53) {
                     var10[var11] = 0;
                  }
               }

               return var10;
            }
         } else {
            return new int[0];
         }
      }
   }

   public List<String> manifest() {
      ArrayList var1 = new ArrayList();
      ArrayList var3 = var1;
      if (this.base.isBlank()) {
         return var1;
      } else {
         try {
            Builder var4 = HttpRequest.newBuilder(URI.create(this.base + "/manifest")).timeout(Duration.ofSeconds(10L)).GET();
            if (!this.token.isBlank()) {
               var4.header("Authorization", "Bearer " + this.token);
            }

            HttpResponse var5 = HTTP.send(var4.build(), BodyHandlers.ofString());
            if (var5.statusCode() != 200) {
               return var3;
            }

            String[] var6 = ((String)var5.body()).split("\n");
            int var7 = var6.length;

            for (int var8 = 0; var8 < var7; var8++) {
               String var10 = var6[var8].trim();
               if (!var10.isEmpty()) {
                  var3.add(var10);
               }
            }
         } catch (Throwable var50) {
         }

         return var3;
      }
   }

   private static String enc(String var0) {
      String var3;
      if (var0 == null) {
         var3 = "";
      } else {
         var3 = var0;
      }

      Charset var2 = StandardCharsets.UTF_8;
      return URLEncoder.encode(var3, var2);
   }

   private static String q(String var0) {
      return "\"" + String.valueOf(var0).replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
   }

   private static String extract(String var0, String var1) {
      int var6 = var0.indexOf("\"" + var1 + "\"");
      if (var6 < 0) {
         return null;
      } else {
         int var34 = var6 + var1.length() + 2;
         int var7 = var0.indexOf(58, var34);
         if (var7 < 0) {
            return null;
         } else {
            int var36 = var7 + 1;
            int var8 = var0.indexOf(34, var36);
            if (var8 < 0) {
               return null;
            } else {
               int var38 = var8 + 1;
               int var9 = var0.indexOf(34, var38);
               return var9 < 0 ? null : var0.substring(var8 + 1, var9);
            }
         }
      }
   }

   private static int yjjmoabmqjeimbvm(int var0, int var1) {
      return var0 ^ var1;
   }
}
