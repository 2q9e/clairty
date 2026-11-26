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
   private final String baseUrl;
   private volatile String token = "";
   private volatile byte[] keyExchangeSalt = null;
   private final ConcurrentHashMap<String, PayloadClient$Blob> CACHE;
   private volatile byte[] clientPublicKey;
   private volatile boolean requireWrapped;
   private volatile boolean debug;

   public PayloadClient(String baseUrl) {
      ConcurrentHashMap payloadCache = new ConcurrentHashMap();
      this.CACHE = payloadCache;
      this.clientPublicKey = null;
      this.requireWrapped = false;
      this.debug = false;
      String normalizedBaseUrl;
      if (baseUrl == null) {
         normalizedBaseUrl = "";
      } else {
         normalizedBaseUrl = baseUrl.replaceAll("/+$", "");
      }

      this.baseUrl = normalizedBaseUrl;
   }

   public byte[] kxSalt() {
      return this.keyExchangeSalt;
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
      if (!this.baseUrl.isBlank() && classNames != null && !classNames.isEmpty()) {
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
      String requestUrl = this.baseUrl + "/class?name=" + enc(className) + "&hwid=" + enc(hardwareId) + "&build=" + enc(buildId);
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
      if (this.baseUrl.isBlank()) {
         return false;
      }

      try {
         StringBuilder requestBody = new StringBuilder("{\"session\":true,\"token\":");
         requestBody.append(quoteJsonString(this.token));
         if (this.clientPublicKey != null && this.clientPublicKey.length == 32) {
            requestBody.append(",\"kx\":").append(quoteJsonString(Base64.getEncoder().encodeToString(this.clientPublicKey)));
         }
         requestBody.append('}');

         HttpRequest request = HttpRequest.newBuilder(URI.create(this.baseUrl + "/session"))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(8L))
            .POST(BodyPublishers.ofString(requestBody.toString(), StandardCharsets.UTF_8))
            .build();
         HttpResponse<String> response = HTTP.send(request, BodyHandlers.ofString());
         if (response.statusCode() != 200) {
            return false;
         }

         String responseBody = response.body();
         String refreshedToken = extract(responseBody, "token");
         if (refreshedToken != null) {
            this.token = refreshedToken;
            Telemetry.info("core.session.rotated", Map.of());
            Telemetry.setToken(this.token);
         }

         String serverSalt = extract(responseBody, "salt");
         if (serverSalt != null && NativeVault.available()) {
            try {
               this.keyExchangeSalt = HexFormat.of().parseHex(serverSalt);
               NativeVault.kxFinish(this.keyExchangeSalt, null);
            } catch (Throwable ignoredKeyExchangeFailure) {
               return refreshedToken != null;
            }
         }

         return refreshedToken != null;
      } catch (Throwable refreshFailure) {
         return false;
      }
   }

   public String attest(String hardwareId, String buildId, Map<String, Object> signals, String nonce) {
      if (this.baseUrl.isBlank()) {
         return null;
      } else {
         try {
            String jsonPrefix = "{\"hwid\":";
            StringBuilder jsonBuilder = new StringBuilder(jsonPrefix);
            String quotedHardwareId = quoteJsonString(hardwareId);
            StringBuilder requestBodyBuilder = jsonBuilder.append(quotedHardwareId).append(",\"build\":").append(quoteJsonString(buildId)).append(",\"nonce\":").append(quoteJsonString(nonce)).append(",\"signals\":{");
            boolean firstSignal = true;

            for (Entry signalEntry : signals.entrySet()) {
               if (!firstSignal) {
                  requestBodyBuilder.append(',');
               }

               firstSignal = false;
               requestBodyBuilder.append(quoteJsonString((String)signalEntry.getKey())).append(':').append(quoteJsonString(String.valueOf(signalEntry.getValue())));
            }

            requestBodyBuilder.append("}}");
            Builder requestBuilder = HttpRequest.newBuilder(URI.create(this.baseUrl + "/attest"))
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
      if (this.baseUrl.isBlank()) {
         return null;
      } else {
         try {
            String challengeUrl = this.baseUrl + "/challenge?hwid=" + enc(hardwareId) + "&build=" + enc(buildId);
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
      if (this.baseUrl.isBlank()) {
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
                                          + quoteJsonString(hardwareId)
                                          + ",\"build\":"
                                          + quoteJsonString(buildId)
                                          + ",\"nonce\":"
                                          + quoteJsonString(nonce)
                                          + ",\"response\":"
                                          + quoteJsonString(responseToken)
                                          + ",\"ms\":"
                                          + elapsedMillis
                                          + "}";
                                       response = this.postJson(this.baseUrl + "/dance", requestBody);
                                       if (response.statusCode() == 401) {
                                          stateKey = 761365508;
                                          if (!this.refresh()) {
                                             break label82;
                                          }

                                          stateKey = 1155699183;
                                          response = this.postJson(this.baseUrl + "/dance", requestBody);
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
      if (this.baseUrl.isBlank()) {
         return classNames;
      } else {
         try {
            Builder requestBuilder = HttpRequest.newBuilder(URI.create(this.baseUrl + "/manifest")).timeout(Duration.ofSeconds(10L)).GET();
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

   private static String quoteJsonString(String value) {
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
