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

   public PayloadClient(String baseUrl) {
      ConcurrentHashMap payloadCache = new ConcurrentHashMap();
      this.CACHE = payloadCache;
      this.clientPub = null;
      this.requireWrapped = false;
      this.debug = false;
      String normalizedBaseUrl;
      if (baseUrl == null) {
         normalizedBaseUrl = "";
      } else {
         normalizedBaseUrl = baseUrl.replaceAll("/+$", "");
      }

      this.base = normalizedBaseUrl;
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

   public boolean auth(String hardwareId, String buildId, Map<String, Object> requestMetadata, byte[] clientKey) {
      return true;
   }

   public PayloadClient$Blob fetch(String className, String hardwareId, String buildId) {
      PayloadClient$Blob cachedBlob = this.CACHE.get(className);
      if (cachedBlob != null) {
         return cachedBlob;
      } else {
         PayloadClient$Blob fetchedBlob = this.fetchUncached(className, hardwareId, buildId);
         this.CACHE.put(className, fetchedBlob);
         return fetchedBlob;
      }
   }

   public void prefetch(List<String> classNames, String hardwareId, String buildId, int maxThreads) {
      if (!this.base.isBlank() && classNames != null && !classNames.isEmpty()) {
         ArrayList uncachedNameList = new ArrayList();
         ArrayList pendingNames = uncachedNameList;

         for (String className : classNames) {
            if (!this.CACHE.containsKey(className)) {
               pendingNames.add(className);
            }
         }

         if (!pendingNames.isEmpty()) {
            int pendingCount = pendingNames.size();
            int workerCount = Math.min(maxThreads, pendingCount);
            ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, workerCount), task -> {
               String threadName = "clarity-prefetch";
               Thread workerThread = new Thread(task, threadName);
               workerThread.setDaemon(true);
               return workerThread;
            });
            CountDownLatch completionLatch = new CountDownLatch(pendingCount);
            CountDownLatch latch = completionLatch;
            int[] failureCount = new int[]{0};
            int[] failures = failureCount;

            for (String className : pendingNames) {
               Runnable fetchTask = () -> {
                  try {
                     this.fetch(className, hardwareId, buildId);
                  } catch (Throwable fetchFailure) {
                     int updatedFailureCount = failures[0] + 1;
                     failures[0] = updatedFailureCount;
                     if (updatedFailureCount % 20 == 0 || updatedFailureCount == pendingCount) {
                        Diag.log("[prefetch] " + updatedFailureCount + "/" + pendingCount);
                     }

                     latch.countDown();
                     return;
                  } catch (Throwable unexpectedFetchFailure) {
                     int updatedFailureCount = failures[0] + 1;
                     failures[0] = updatedFailureCount;
                     if (updatedFailureCount % 20 == 0 || updatedFailureCount == pendingCount) {
                        Diag.log("[prefetch] " + updatedFailureCount + "/" + pendingCount);
                     }

                     latch.countDown();
                     throw unexpectedFetchFailure;
                  }

                  int completedCount = failures[0] + 1;
                  failures[0] = completedCount;
                  if (completedCount % 20 == 0 || completedCount == pendingCount) {
                     Diag.log("[prefetch] " + completedCount + "/" + pendingCount);
                  }

                  latch.countDown();
               };
               executor.execute(fetchTask);
            }

            executor.shutdown();

            try {
               latch.await(90L, TimeUnit.SECONDS);
            } catch (Throwable ignoredAwaitFailure) {
            }
         }
      }
   }

   private PayloadClient$Blob fetchUncached(String className, String hardwareId, String buildId) {
      String requestUrl = this.base + "/class?name=" + enc(className) + "&hwid=" + enc(hardwareId) + "&build=" + enc(buildId);
      HttpResponse response = this.send(requestUrl, 0);
      if (response.statusCode() == 401 && this.refresh()) {
         response = this.send(requestUrl, 1);
      }

      if (response.statusCode() != 200) {
         String httpErrorMessage = "HTTP " + response.statusCode() + " for " + className;
         RuntimeException httpFailure = new RuntimeException(httpErrorMessage);
         throw httpFailure;
      } else {
         String wrappedKeyHeader = response.headers().firstValue("X-WrappedKey").orElse("");
         if (!wrappedKeyHeader.isBlank()) {
            Object plainKey = null;
            byte[] wrappedKeyBytes = HexFormat.of().parseHex(wrappedKeyHeader);
            byte[] payloadBytes = (byte[])response.body();
            return new PayloadClient$Blob((byte[])plainKey, wrappedKeyBytes, payloadBytes);
         } else if (!this.requireWrapped && CoreConfig.devMode()) {
            String plainKeyHeader = response.headers().firstValue("X-Key").orElse("");
            if (plainKeyHeader.isBlank()) {
               String missingKeyMessage = "missing key for " + className;
               RuntimeException missingKeyFailure = new RuntimeException(missingKeyMessage);
               throw missingKeyFailure;
            } else {
               byte[] plainKeyBytes = HexFormat.of().parseHex(plainKeyHeader);
               Object wrappedKey = null;
               byte[] payloadBytes = (byte[])response.body();
               return new PayloadClient$Blob(plainKeyBytes, (byte[])wrappedKey, payloadBytes);
            }
         } else {
            String downgradeMessage = "core did not wrap class key (downgrade blocked) for " + className;
            RuntimeException downgradeFailure = new RuntimeException(downgradeMessage);
            throw downgradeFailure;
         }
      }
   }

   private HttpResponse<byte[]> send(String requestUrl, int retryAttempt) {
      Builder requestBuilder = HttpRequest.newBuilder(URI.create(requestUrl)).timeout(Duration.ofSeconds(10L)).GET();
      if (!this.token.isBlank()) {
         requestBuilder.header("Authorization", "Bearer " + this.token);
      }

      return HTTP.send(requestBuilder.build(), BodyHandlers.ofByteArray());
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

   public String attest(String hardwareId, String buildId, Map<String, Object> signals, String nonce) {
      if (this.base.isBlank()) {
         return null;
      } else {
         try {
            String jsonPrefix = "{\"hwid\":";
            StringBuilder jsonBuilder = new StringBuilder(jsonPrefix);
            String quotedHardwareId = q(hardwareId);
            StringBuilder requestBodyBuilder = jsonBuilder.append(quotedHardwareId).append(",\"build\":").append(q(buildId)).append(",\"nonce\":").append(q(nonce)).append(",\"signals\":{");
            boolean firstSignal = true;

            for (Entry signalEntry : signals.entrySet()) {
               if (!firstSignal) {
                  requestBodyBuilder.append(',');
               }

               firstSignal = false;
               requestBodyBuilder.append(q((String)signalEntry.getKey())).append(':').append(q(String.valueOf(signalEntry.getValue())));
            }

            requestBodyBuilder.append("}}");
            Builder requestBuilder = HttpRequest.newBuilder(URI.create(this.base + "/attest"))
               .header("Content-Type", "application/json")
               .timeout(Duration.ofSeconds(8L))
               .POST(BodyPublishers.ofString(requestBodyBuilder.toString(), StandardCharsets.UTF_8));
            if (!this.token.isBlank()) {
               requestBuilder.header("Authorization", "Bearer " + this.token);
            }

            HttpResponse response = HTTP.send(requestBuilder.build(), BodyHandlers.ofString());
            if (response.statusCode() != 200) {
               Telemetry.alert("core.attest.denied", Map.of("status", response.statusCode()));
               return null;
            } else {
               return extract((String)response.body(), "fp");
            }
         } catch (Throwable attestationFailure) {
            Telemetry.warn("core.attest.error", Map.of("err", String.valueOf(attestationFailure)));
            return null;
         }
      }
   }

   public PayloadClient$Challenge challenge(String hardwareId, String buildId) {
      if (this.base.isBlank()) {
         return null;
      } else {
         try {
            String challengeUrl = this.base + "/challenge?hwid=" + enc(hardwareId) + "&build=" + enc(buildId);
            HttpResponse response = this.sendGet(challengeUrl);
            if (response.statusCode() == 401 && this.refresh()) {
               response = this.sendGet(challengeUrl);
            }

            if (response.statusCode() != 200) {
               return null;
            } else {
               String responseBody = (String)response.body();
               String nonce = extract(responseBody, "nonce");
               if (nonce == null) {
                  return null;
               } else {
                  long timeToLiveMillis = 20000L;
                  int ttlKeyIndex = responseBody.indexOf("\"ttl\"");
                  if (ttlKeyIndex >= 0) {
                     int ttlColonIndex = responseBody.indexOf(58, ttlKeyIndex);
                     int ttlEndIndex = ttlColonIndex + 1;

                     while (ttlEndIndex < responseBody.length() && (Character.isDigit(responseBody.charAt(ttlEndIndex)) || responseBody.charAt(ttlEndIndex) == '-')) {
                        ttlEndIndex++;
                     }

                     try {
                        timeToLiveMillis = Long.parseLong(responseBody.substring(ttlColonIndex + 1, ttlEndIndex).trim());
                     } catch (Throwable ignoredTtlParseFailure) {
                     }
                  }

                  int[] operations = parseOps(responseBody);
                  String[] probes = parseProbe(responseBody);
                  return new PayloadClient$Challenge(nonce, operations, probes, timeToLiveMillis);
               }
            }
         } catch (Throwable ignoredChallengeFailure) {
            return null;
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public boolean dance(String hardwareId, String buildId, String nonce, String responseToken, long elapsedMillis) {
      int stateKey = 392075155;
      stateKey = 1328810113;
      if (this.base.isBlank()) {
         stateKey = 527848817;
         return false;
      } else {
         stateKey = 1137928411;

         boolean responseSuccessful;
         label122: {
            label123: {
               label124: {
                  label125: {
                     label126: {
                        label127: {
                           label99: {
                              HttpResponse response;
                              label83: {
                                 label82: {
                                    try {
                                       String requestBody = "{\"hwid\":"
                                          + q(hardwareId)
                                          + ",\"build\":"
                                          + q(buildId)
                                          + ",\"nonce\":"
                                          + q(nonce)
                                          + ",\"response\":"
                                          + q(responseToken)
                                          + ",\"ms\":"
                                          + elapsedMillis
                                          + "}";
                                       response = this.postJson(this.base + "/dance", requestBody);
                                       if (response.statusCode() == 401) {
                                          stateKey = 761365508;
                                          if (!this.refresh()) {
                                             break label82;
                                          }

                                          stateKey = 1155699183;
                                          response = this.postJson(this.base + "/dance", requestBody);
                                          stateKey = 706489342;
                                          break label83;
                                       }
                                    } catch (Throwable initialRequestFailure) {
                                       switch (OpaqueControlFlow.transformStateKey(stateKey)) {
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

                                    stateKey = 706489342;
                                    break label83;
                                 }

                                 stateKey = 706489342;
                              }

                              try {
                                 if (response.statusCode() == 200) {
                                    stateKey = 1593788216;
                                    responseSuccessful = true;
                                    break label122;
                                 }
                              } catch (Throwable statusCheckFailure) {
                                 switch (OpaqueControlFlow.transformStateKey(stateKey)) {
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

                              stateKey = 1177273031;

                              try {
                                 responseSuccessful = false;
                                 stateKey = 1394457888;
                                 return responseSuccessful;
                              } catch (Throwable fallbackFailure) {
                                 switch (OpaqueControlFlow.transformStateKey(stateKey)) {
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

                           stateKey = 2141000590 ^ stateKey;
                           return (boolean)((byte)(1392285578 ^ stateKey));
                        }

                        stateKey = yjjmoabmqjeimbvm(stateKey, 201576626);
                        return (boolean)((byte)(1392285578 ^ stateKey));
                     }

                     stateKey = yjjmoabmqjeimbvm(stateKey, 371066469);
                     return (boolean)((byte)(1392285578 ^ stateKey));
                  }

                  stateKey = 288358225 ^ stateKey;
                  return (boolean)((byte)(1392285578 ^ stateKey));
               }

               stateKey = 2027994228 ^ stateKey;
               return (boolean)((byte)(1392285578 ^ stateKey));
            }

            stateKey = 349656397 ^ stateKey;
            return (boolean)((byte)(1392285578 ^ stateKey));
         }

         stateKey = 312744160;
         stateKey = 1862484530;
         stateKey = 1394457888;
         return responseSuccessful;
      }
   }

   private HttpResponse<String> sendGet(String requestUrl) {
      Builder requestBuilder = HttpRequest.newBuilder(URI.create(requestUrl)).timeout(Duration.ofSeconds(8L)).GET();
      if (!this.token.isBlank()) {
         requestBuilder.header("Authorization", "Bearer " + this.token);
      }

      return HTTP.send(requestBuilder.build(), BodyHandlers.ofString());
   }

   private HttpResponse<String> postJson(String requestUrl, String requestBody) {
      Builder requestBuilder = HttpRequest.newBuilder(URI.create(requestUrl))
         .header("Content-Type", "application/json")
         .timeout(Duration.ofSeconds(8L))
         .POST(BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8));
      if (!this.token.isBlank()) {
         requestBuilder.header("Authorization", "Bearer " + this.token);
      }

      return HTTP.send(requestBuilder.build(), BodyHandlers.ofString());
   }

   private static String[] parseProbe(String responseBody) {
      int probeKeyIndex = responseBody.indexOf("\"probe\"");
      if (probeKeyIndex < 0) {
         return new String[0];
      } else {
         int arrayStart = responseBody.indexOf(91, probeKeyIndex);
         int arrayEnd = responseBody.indexOf(93, arrayStart);
         if (arrayStart >= 0 && arrayEnd >= 0 && arrayEnd > arrayStart + 1) {
            String[] rawProbeValues = responseBody.substring(arrayStart + 1, arrayEnd).split(",");
            ArrayList probes = new ArrayList();
            ArrayList parsedProbes = probes;
            String[] probeParts = rawProbeValues;
            int probeCount = probeParts.length;

            for (int probeIndex = 0; probeIndex < probeCount; probeIndex++) {
               String probe = probeParts[probeIndex].trim().replace("\"", "");
               if (!probe.isEmpty()) {
                  parsedProbes.add(probe);
               }
            }

            return parsedProbes.toArray(new String[0]);
         } else {
            return new String[0];
         }
      }
   }

   private static int[] parseOps(String responseBody) {
      int opsKeyIndex = responseBody.indexOf("\"ops\"");
      if (opsKeyIndex < 0) {
         return new int[0];
      } else {
         int arrayStart = responseBody.indexOf(91, opsKeyIndex);
         int arrayEnd = responseBody.indexOf(93, arrayStart);
         if (arrayStart >= 0 && arrayEnd >= 0) {
            String opsText = responseBody.substring(arrayStart + 1, arrayEnd).trim();
            if (opsText.isEmpty()) {
               return new int[0];
            } else {
               String[] operationValues = opsText.split(",");
               int[] operations = new int[operationValues.length];

               for (int operationIndex = 0; operationIndex < operationValues.length; operationIndex++) {
                  try {
                     operations[operationIndex] = Integer.parseInt(operationValues[operationIndex].trim());
                  } catch (Throwable ignoredParseFailure) {
                     operations[operationIndex] = 0;
                  }
               }

               return operations;
            }
         } else {
            return new int[0];
         }
      }
   }

   public List<String> manifest() {
      ArrayList classNames = new ArrayList();
      ArrayList manifestEntries = classNames;
      if (this.base.isBlank()) {
         return classNames;
      } else {
         try {
            Builder requestBuilder = HttpRequest.newBuilder(URI.create(this.base + "/manifest")).timeout(Duration.ofSeconds(10L)).GET();
            if (!this.token.isBlank()) {
               requestBuilder.header("Authorization", "Bearer " + this.token);
            }

            HttpResponse response = HTTP.send(requestBuilder.build(), BodyHandlers.ofString());
            if (response.statusCode() != 200) {
               return manifestEntries;
            }

            String[] responseLines = ((String)response.body()).split("\n");
            int lineCount = responseLines.length;

            for (int lineIndex = 0; lineIndex < lineCount; lineIndex++) {
               String className = responseLines[lineIndex].trim();
               if (!className.isEmpty()) {
                  manifestEntries.add(className);
               }
            }
         } catch (Throwable ignoredManifestFailure) {
         }

         return manifestEntries;
      }
   }

   private static String enc(String value) {
      String normalizedValue;
      if (value == null) {
         normalizedValue = "";
      } else {
         normalizedValue = value;
      }

      Charset charset = StandardCharsets.UTF_8;
      return URLEncoder.encode(normalizedValue, charset);
   }

   private static String q(String value) {
      return "\"" + String.valueOf(value).replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
   }

   private static String extract(String responseBody, String fieldName) {
      int fieldNameIndex = responseBody.indexOf("\"" + fieldName + "\"");
      if (fieldNameIndex < 0) {
         return null;
      } else {
         int valueSearchStart = fieldNameIndex + fieldName.length() + 2;
         int colonIndex = responseBody.indexOf(58, valueSearchStart);
         if (colonIndex < 0) {
            return null;
         } else {
            int quoteSearchStart = colonIndex + 1;
            int openingQuoteIndex = responseBody.indexOf(34, quoteSearchStart);
            if (openingQuoteIndex < 0) {
               return null;
            } else {
               int valueStart = openingQuoteIndex + 1;
               int closingQuoteIndex = responseBody.indexOf(34, valueStart);
               return closingQuoteIndex < 0 ? null : responseBody.substring(openingQuoteIndex + 1, closingQuoteIndex);
            }
         }
      }
   }

   private static int yjjmoabmqjeimbvm(int leftOperand, int rightOperand) {
      return leftOperand ^ rightOperand;
   }
}
