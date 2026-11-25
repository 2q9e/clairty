package need.clarity.sec;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import need.clarity.util.OpaqueControlFlow;

public final class Updater {
   private static volatile boolean ran = false;
   private static volatile boolean applied = false;

   private Updater() {
   }

   public static boolean checkBlocking(long deadlineEpochMillis) {
      return false;
   }

   private static boolean doCheck(long deadlineEpochMillis) {
      try {
         String artifactKind;
         if (JarIdentity.kind == null) {
            artifactKind = "";
         } else {
            artifactKind = JarIdentity.kind;
         }

         String setupArtifactKind = "setup";
         if (setupArtifactKind.equals(artifactKind)) {
            return false;
         } else {
            Path currentJar = ownJar();
            if (currentJar == null) {
               return false;
            } else if (isDevJar(currentJar)) {
               Diag.log("updater: dev/fat build; skipping self-update");
               return false;
            } else {
               String configuredCoreUrl = CoreConfig.coreUrl();
               if (configuredCoreUrl != null && !configuredCoreUrl.isBlank()) {
                  String coreBaseUrl = configuredCoreUrl.replaceAll("/+$", "");
                  HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6L)).build();
                  String userQueryParameter;
                  if (JarIdentity.user != null && !JarIdentity.user.isBlank()) {
                     userQueryParameter = "&user=" + URLEncoder.encode(JarIdentity.user, StandardCharsets.UTF_8);
                  } else {
                     userQueryParameter = "";
                  }

                  long metadataCacheBustNanos = System.nanoTime();
                  HttpRequest metadataRequest = HttpRequest.newBuilder(URI.create(coreBaseUrl + "/client/meta?t=" + metadataCacheBustNanos + userQueryParameter))
                     .header("Cache-Control", "no-cache")
                     .header("Pragma", "no-cache")
                     .timeout(Duration.ofSeconds(4L))
                     .GET()
                     .build();
                  BodyHandler metadataBodyHandler = BodyHandlers.ofString();
                  HttpResponse metadataResponse = httpClient.send(metadataRequest, metadataBodyHandler);
                  if (metadataResponse.statusCode() != 200) {
                     return false;
                  } else {
                     if ("true".equalsIgnoreCase(field((String)metadataResponse.body(), "revoke"))) {
                        String revokeSignature = field((String)metadataResponse.body(), "revokeSig");
                        String userId;
                        if (JarIdentity.user == null) {
                           userId = "";
                        } else {
                           userId = JarIdentity.user;
                        }

                        if (revokeSignature != null && !revokeSignature.isBlank() && SelfCheck.verifyEd25519("revoke|" + userId, revokeSignature)) {
                           Diag.log("updater: access revoked for user " + userId + "; removing client");
                           revokeSelf(currentJar);
                           return true;
                        }
                     }

                     String buildId = field((String)metadataResponse.body(), "build");
                     String expectedSha256 = field((String)metadataResponse.body(), "hash");
                     String metadataSignature = field((String)metadataResponse.body(), "sig");
                     if (expectedSha256 != null && !expectedSha256.isBlank() && metadataSignature != null && !metadataSignature.isBlank()) {
                        String signedBuildId;
                        if (buildId == null) {
                           signedBuildId = "";
                        } else {
                           signedBuildId = buildId;
                        }

                        if (!SelfCheck.verifyEd25519(signedBuildId + "|" + expectedSha256, metadataSignature)) {
                           Diag.log("updater: metadata signature invalid; ignoring");
                           return false;
                        } else if (sha256(currentJar).equalsIgnoreCase(expectedSha256)) {
                           return false;
                        } else {
                           String displayBuildId;
                           if (buildId == null) {
                              displayBuildId = expectedSha256.substring(0, 12);
                           } else {
                              displayBuildId = buildId;
                           }

                           Diag.log("updater: new thin jar available (" + displayBuildId + ")");
                           long downloadCacheBustNanos = System.nanoTime();
                           String[] downloadUrls = new String[5];
                           String hashedDataUrl = coreBaseUrl + "/client/data?h=" + expectedSha256 + "&t=" + downloadCacheBustNanos;
                           downloadUrls[0] = hashedDataUrl;
                           String dataUrl = coreBaseUrl + "/client/data?h=" + expectedSha256;
                           downloadUrls[1] = dataUrl;
                           String fallbackDataUrl = coreBaseUrl + "/client/data";
                           downloadUrls[2] = fallbackDataUrl;
                           String hashedJarUrl = coreBaseUrl + "/client.jar?h=" + expectedSha256 + "&t=" + downloadCacheBustNanos;
                           downloadUrls[3] = hashedJarUrl;
                           String jarUrl = coreBaseUrl + "/client.jar";
                           downloadUrls[4] = jarUrl;
                           Path temporaryDownload = currentJar.resolveSibling("clarity.update.tmp");
                           boolean downloadVerified = false;
                           String lastDownloadError = null;

                           label148:
                           for (String downloadUrl : downloadUrls) {
                              for (int retryIndex = 0; retryIndex < 2; retryIndex++) {
                                 if (deadlineEpochMillis > 0L && System.currentTimeMillis() > deadlineEpochMillis) {
                                    lastDownloadError = "deadline";
                                    break label148;
                                 }

                                 try {
                                    Files.deleteIfExists(temporaryDownload);
                                    HttpResponse downloadResponse = httpClient.send(
                                       HttpRequest.newBuilder(URI.create(downloadUrl))
                                          .header("Cache-Control", "no-cache")
                                          .header("Pragma", "no-cache")
                                          .timeout(Duration.ofSeconds(90L))
                                          .GET()
                                          .build(),
                                       BodyHandlers.ofFile(temporaryDownload)
                                    );
                                    if (downloadResponse.statusCode() != 200) {
                                       lastDownloadError = "HTTP " + downloadResponse.statusCode();
                                       continue;
                                    }

                                    String downloadedSha256 = sha256(temporaryDownload);
                                    if (downloadedSha256.equalsIgnoreCase(expectedSha256)) {
                                       downloadVerified = true;
                                       break label148;
                                    }

                                    lastDownloadError = "hash " + downloadedSha256.substring(0, 12);
                                    Files.deleteIfExists(temporaryDownload);
                                 } catch (Throwable downloadError) {
                                    lastDownloadError = String.valueOf(downloadError);
                                 }

                                 try {
                                    Thread.sleep(750L * (retryIndex + 1));
                                 } catch (InterruptedException sleepInterrupted) {
                                    return applied;
                                 }
                              }
                           }

                           if (!downloadVerified) {
                              Files.deleteIfExists(temporaryDownload);
                              Diag.log("updater: download failed/mismatched (" + lastDownloadError + "); will retry next launch");
                              Telemetry.alert("client.update.badhash", Map.of("expected", expectedSha256, "last", String.valueOf(lastDownloadError)));
                              return false;
                           } else {
                              try {
                                 try {
                                    CopyOption[] atomicMoveOptions = new CopyOption[2];
                                    StandardCopyOption replaceExistingOption = StandardCopyOption.REPLACE_EXISTING;
                                    atomicMoveOptions[0] = replaceExistingOption;
                                    StandardCopyOption atomicMoveOption = StandardCopyOption.ATOMIC_MOVE;
                                    atomicMoveOptions[1] = atomicMoveOption;
                                    Files.move(temporaryDownload, currentJar, atomicMoveOptions);
                                 } catch (Throwable atomicMoveError) {
                                    CopyOption[] fallbackMoveOptions = new CopyOption[1];
                                    StandardCopyOption fallbackReplaceOption = StandardCopyOption.REPLACE_EXISTING;
                                    fallbackMoveOptions[0] = fallbackReplaceOption;
                                    Files.move(temporaryDownload, currentJar, fallbackMoveOptions);
                                 }
                              } catch (Throwable replacementError) {
                                 Path stagedJar = currentJar.resolveSibling("clarity.jar.new");

                                 try {
                                    CopyOption[] stagedMoveOptions = new CopyOption[1];
                                    StandardCopyOption stagedReplaceOption = StandardCopyOption.REPLACE_EXISTING;
                                    stagedMoveOptions[0] = stagedReplaceOption;
                                    Files.move(temporaryDownload, stagedJar, stagedMoveOptions);
                                 } catch (Throwable stagedMoveError) {
                                 }

                                 scheduleReplaceOnExit(stagedJar, currentJar);
                                 Diag.log("updater: staged; will apply on exit/restart (" + replacementError + ")");
                                 Telemetry.warn("client.update.staged", Map.of("err", String.valueOf(replacementError)));
                              }

                              applied = true;
                              String installedBuildId;
                              if (buildId == null) {
                                 installedBuildId = "?";
                              } else {
                                 installedBuildId = buildId;
                              }

                              installed(installedBuildId);
                              return true;
                           }
                        }
                     } else {
                        return false;
                     }
                  }
               } else {
                  return false;
               }
            }
         }
      } catch (Throwable updateCheckError) {
         Diag.log("updater: " + updateCheckError);
         return false;
      }
   }

   private static void installed(String installedBuildId) {
      Diag.log("updater: installed " + installedBuildId + ", restart to apply");
      Telemetry.info("client.update.installed", Map.of("build", installedBuildId));
      Runnable restartNotificationTask = () -> {
         int controlState = 215884741;
         controlState = 1046871863;
         int waitAttempt = 0;
         controlState = 1536706856;

         while (waitAttempt < (short)(1536707440 ^ controlState)) {
            label254: {
               label255: {
                  label207:
                  if (OpaqueControlFlow.transformStateKey(controlState) == -591247038) {
                     controlState ^= 741820847;

                     label238: {
                        label225: {
                           label224: {
                              try {
                                 Minecraft minecraftClient = Minecraft.getInstance();
                                 if (minecraftClient != null) {
                                    if (OpaqueControlFlow.transformStateKey(controlState) != -1116208069) {
                                       break label254;
                                    }

                                    controlState ^= 1752156829;
                                    if (minecraftClient.player == null) {
                                       break label224;
                                    }

                                    if (OpaqueControlFlow.transformStateKey(controlState) == -33140528) {
                                       controlState ^= 1709758359;
                                       minecraftClient.player.sendSystemMessage(Component.literal("[Clarity] Update installed (" + installedBuildId + "), restart to apply."));
                                       if (OpaqueControlFlow.transformStateKey(controlState) == -784274325) {
                                          controlState ^= 1236971278;
                                          return;
                                       }
                                    }
                                    break label254;
                                 }
                              } catch (Throwable notificationError) {
                                 controlState = switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                    case -1116208069 -> 233778675;
                                    case -784274325 -> ipekfovstxyoizet(controlState, 6828281);
                                    case -33140528 -> ipekfovstxyoizet(controlState, 1702946670);
                                    default -> throw new RuntimeException("Error in hash");
                                 };
                                 if (OpaqueControlFlow.transformStateKey(controlState) != -771658845) {
                                    break label207;
                                 }

                                 controlState ^= 722054108;
                                 break label238;
                              }

                              controlState ^= 1596833870;
                              break label225;
                           }

                           controlState = ipekfovstxyoizet(controlState, 927075027);
                        }

                        if (OpaqueControlFlow.transformStateKey(controlState) != 1142294089) {
                           break label255;
                        }

                        controlState = ipekfovstxyoizet(controlState, 927284904);

                        try {
                           if (OpaqueControlFlow.transformSwitchKey(controlState) != 227762972) {
                              throw null;
                           }

                           throw new RuntimeException();
                        } catch (RuntimeException unexpectedRuntimeException) {
                           switch (OpaqueControlFlow.transformStateKey(controlState)) {
                              case -29363448:
                                 controlState = 742021076 ^ controlState;
                                 break;
                              case 776043091:
                                 controlState = 1446348543 ^ controlState;
                                 break;
                              default:
                                 throw new IllegalAccessException("Error in hash");
                           }
                        }

                        if (OpaqueControlFlow.transformStateKey(controlState) != -1611838039) {
                           break label255;
                        }

                        controlState ^= 1655975709;
                     }

                     try {
                        Thread.sleep(500L);
                        if (OpaqueControlFlow.transformStateKey(controlState) != -1974717118) {
                           break label255;
                        }

                        controlState ^= 723677236;
                     } catch (InterruptedException waitInterrupted) {
                        switch (OpaqueControlFlow.transformStateKey(controlState)) {
                           case -1974717118:
                              controlState = ipekfovstxyoizet(controlState, 1392980839);
                              return;
                           default:
                              throw new IOException("Error in hash");
                        }
                     }

                     if (OpaqueControlFlow.transformStateKey(controlState) == -748702493) {
                        controlState = ipekfovstxyoizet(controlState, 1165914043);

                        try {
                           if (OpaqueControlFlow.transformSwitchKey(controlState) != 171567022) {
                              throw null;
                           }

                           throw new IOException();
                        } catch (IOException unexpectedIoException) {
                           switch (OpaqueControlFlow.transformStateKey(controlState)) {
                              case -1166548749:
                                 controlState = 1914347213 ^ controlState;
                                 break;
                              case -122894023:
                                 controlState = ipekfovstxyoizet(controlState, 977402868);
                                 break;
                              default:
                                 throw new IllegalAccessException("Error in hash");
                           }
                        }

                        if (OpaqueControlFlow.transformStateKey(controlState) != 715331224) {
                           break label254;
                        }

                        controlState = ipekfovstxyoizet(controlState, 1513291678);
                        waitAttempt += 1600560460 ^ controlState;
                        if (OpaqueControlFlow.transformStateKey(controlState) != -80418198) {
                           break label254;
                        }

                        label190:
                        while (true) {
                           switch (OpaqueControlFlow.transformSwitchKey(controlState)) {
                              case 148279203:
                                 controlState ^= 2059866186;
                              case 901911453:
                                 break label190;
                              case 1681879908:
                                 break;
                              case 1726782247:
                              default:
                                 break label255;
                           }
                        }

                        try {
                           if (OpaqueControlFlow.transformSwitchKey(controlState) != 149496988) {
                              throw null;
                           }

                           throw new RuntimeException();
                        } catch (RuntimeException unexpectedControlFlowException) {
                           controlState = switch (OpaqueControlFlow.transformStateKey(controlState)) {
                              case 755787833 -> 794917556;
                              case 1358780480 -> 14638267;
                              default -> throw new IOException("Error in hash");
                           };
                           if (OpaqueControlFlow.transformStateKey(controlState) == 1443347864) {
                              controlState ^= 1364770459;
                              continue;
                           }
                           break label254;
                        }
                     }
                  }

                  do {
                     while (OpaqueControlFlow.transformStateKey(controlState) != (1771582627 ^ controlState)) {
                     }
                  } while (
                     OpaqueControlFlow.transformStateKey(controlState) != (1389636100 ^ controlState)
                        || OpaqueControlFlow.transformStateKey(controlState) != (506065531 ^ controlState)
                        || OpaqueControlFlow.transformStateKey(controlState) != (688033791 ^ controlState)
                        || OpaqueControlFlow.transformStateKey(controlState) != 776043091
                        || OpaqueControlFlow.transformStateKey(controlState) != (777425864 ^ controlState)
                        || OpaqueControlFlow.transformStateKey(controlState) != (401857967 ^ controlState)
                        || OpaqueControlFlow.transformStateKey(controlState) != -1166548749
                        || OpaqueControlFlow.transformStateKey(controlState) != (864770092 ^ controlState)
                  );

                  throw new IllegalAccessException("double");
               }

               do {
                  while (OpaqueControlFlow.transformStateKey(controlState) != (1116007506 ^ controlState)) {
                  }
               } while (
                  OpaqueControlFlow.transformStateKey(controlState) != (2130103395 ^ controlState)
                     || OpaqueControlFlow.transformStateKey(controlState) != (732125606 ^ controlState)
                     || OpaqueControlFlow.transformStateKey(controlState) != -122894023
                     || OpaqueControlFlow.transformStateKey(controlState) != (2115257155 ^ controlState)
                     || OpaqueControlFlow.transformStateKey(controlState) != (1248533961 ^ controlState)
                     || OpaqueControlFlow.transformStateKey(controlState) != 1142294089
                     || OpaqueControlFlow.transformStateKey(controlState) != (668391806 ^ controlState)
               );

               throw new IOException("double");
            }

            do {
               while (OpaqueControlFlow.transformStateKey(controlState) != (197768022 ^ controlState)) {
               }
            } while (
               OpaqueControlFlow.transformStateKey(controlState) != (323101267 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != (1820102518 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != (1317785668 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != (1970225032 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != -80418198
                  || OpaqueControlFlow.transformStateKey(controlState) != (2081668515 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != -784274325
                  || OpaqueControlFlow.transformStateKey(controlState) != (748018491 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != (1299530849 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != 755787833
                  || OpaqueControlFlow.transformStateKey(controlState) != (1434953923 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != (1216760710 ^ controlState)
            );

            throw new IllegalAccessException();
         }

         controlState = 85611138 ^ controlState;
      };
      String notificationThreadName = "clarity-update-notify";
      Thread notificationThread = new Thread(restartNotificationTask, notificationThreadName);
      notificationThread.setDaemon(true);
      notificationThread.start();
   }

   private static Path ownJar() {
      try {
         URI codeSourceUri = Updater.class.getProtectionDomain().getCodeSource().getLocation().toURI();
         Path ownJarPath = Path.of(codeSourceUri);
         return Files.isRegularFile(ownJarPath) ? ownJarPath : null;
      } catch (Throwable codeSourceLookupFailure) {
         return null;
      }
   }

   private static boolean isDevJar(Path jarPath) {
      try (java.util.zip.ZipFile jarFile = new java.util.zip.ZipFile(jarPath.toFile())) {
         return jarFile.getEntry("need/clarity/modules/combat/AimAssist.class") != null;
      } catch (Throwable jarInspectionFailure) {
         return false;
      }
   }

   private static void scheduleReplaceOnExit(Path temporaryJar, Path currentJar) {
      try {
         if (!Files.exists(temporaryJar)) {
            return;
         }

         if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            Runtime runtime = Runtime.getRuntime();
            Runnable replaceJarTask = () -> {
               try {
                  CopyOption[] moveOptions = new CopyOption[1];
                  StandardCopyOption replaceExistingOption = StandardCopyOption.REPLACE_EXISTING;
                  moveOptions[0] = replaceExistingOption;
                  Files.move(temporaryJar, currentJar, moveOptions);
               } catch (Throwable replaceError) {
               }
            };
            String shutdownHookName = "clarity-update-apply";
            Thread shutdownHook = new Thread(replaceJarTask, shutdownHookName);
            runtime.addShutdownHook(shutdownHook);
            return;
         }

         long processId = ProcessHandle.current().pid();
         String temporaryPathOrReplaceCommand = temporaryJar.toAbsolutePath().toString().replace("'", "''");
         String escapedCurrentJarPath = currentJar.toAbsolutePath().toString().replace("'", "''");
         String escapedTemporaryJarPath = temporaryPathOrReplaceCommand;
         temporaryPathOrReplaceCommand = "Wait-Process -Id "
            + processId
            + " -ErrorAction SilentlyContinue; Start-Sleep -Milliseconds 900; for ($i=0; $i -lt 15; $i++) { try { Move-Item -LiteralPath '"
            + escapedTemporaryJarPath
            + "' -Destination '"
            + escapedCurrentJarPath
            + "' -Force -ErrorAction Stop; break } catch { Start-Sleep -Seconds 1 } }";
         String[] commandArguments = new String[7];
         String powershellExecutable = "powershell";
         commandArguments[0] = powershellExecutable;
         String noProfileOption = "-NoProfile";
         commandArguments[1] = noProfileOption;
         String nonInteractiveOption = "-NonInteractive";
         commandArguments[2] = nonInteractiveOption;
         String windowStyleOption = "-WindowStyle";
         commandArguments[3] = windowStyleOption;
         String hiddenWindowValue = "Hidden";
         commandArguments[4] = hiddenWindowValue;
         String commandOption = "-Command";
         commandArguments[5] = commandOption;
         String commandValue = temporaryPathOrReplaceCommand;
         commandArguments[6] = commandValue;
         ProcessBuilder processBuilder = new ProcessBuilder(commandArguments);
         processBuilder.start();
         Diag.log("updater: scheduled replace on exit via powershell wait pid=" + processId);
      } catch (Throwable scheduleError) {
         Diag.log("updater: could not schedule replace: " + scheduleError);
      }
   }

   private static void revokeSelf(Path revokedJar) {
      try {
         Path gameDirectory = FabricLoader.getInstance().getGameDir();
         Path userFile = gameDirectory.resolve("clarity-user.txt");
         Path corePropertiesFile = gameDirectory.resolve("clarity-core.properties");
         Path configFile = gameDirectory.resolve("clarity_config.json");
         if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            Path[] pathsToDelete = new Path[]{revokedJar, userFile, corePropertiesFile, configFile};

            for (Path pathToDelete : pathsToDelete) {
               try {
                  Files.deleteIfExists(pathToDelete);
               } catch (Throwable deleteError) {
               }
            }

            Diag.log("updater: revoked; removed client files");
            return;
         }

         Path[] credentialFiles = new Path[]{userFile, corePropertiesFile, configFile};

         for (Path credentialFile : credentialFiles) {
            try {
               Files.deleteIfExists(credentialFile);
            } catch (Throwable credentialDeleteError) {
            }
         }

         String revokeCommand = "Wait-Process -Id "
            + ProcessHandle.current().pid()
            + " -ErrorAction SilentlyContinue; Start-Sleep -Milliseconds 900; Remove-Item -LiteralPath '"
            + revokedJar.toAbsolutePath().toString().replace("'", "''")
            + "' -Force -ErrorAction SilentlyContinue";
         String[] commandArguments = new String[7];
         String powershellExecutable = "powershell";
         commandArguments[0] = powershellExecutable;
         String noProfileOption = "-NoProfile";
         commandArguments[1] = noProfileOption;
         String nonInteractiveOption = "-NonInteractive";
         commandArguments[2] = nonInteractiveOption;
         String windowStyleOption = "-WindowStyle";
         commandArguments[3] = windowStyleOption;
         String hiddenWindowValue = "Hidden";
         commandArguments[4] = hiddenWindowValue;
         String commandOption = "-Command";
         commandArguments[5] = commandOption;
         String commandValue = revokeCommand;
         commandArguments[6] = commandValue;
         ProcessBuilder processBuilder = new ProcessBuilder(commandArguments);
         processBuilder.start();
         Diag.log("updater: revoked; jar removal scheduled on exit");
      } catch (Throwable revokeError) {
         Diag.log("updater: revoke failed: " + revokeError);
      }
   }

   private static String sha256(Path file) {
      byte[] fileBytes = Files.readAllBytes(file);
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(fileBytes));
   }

   private static String field(String json, String fieldName) {
      if (json == null) {
         return null;
      } else {
         int fieldNameIndex = json.indexOf("\"" + fieldName + "\"");
         if (fieldNameIndex < 0) {
            return null;
         } else {
            int valueSearchStart = fieldNameIndex + fieldName.length() + 2;
            int colonIndex = json.indexOf(58, valueSearchStart);
            if (colonIndex < 0) {
               return null;
            } else {
               int valueStartIndex = colonIndex + 1;
               int openingQuoteIndex = json.indexOf(34, valueStartIndex);
               if (openingQuoteIndex < 0) {
                  return null;
               } else {
                  int valueTextStartIndex = openingQuoteIndex + 1;
                  int closingQuoteIndex = json.indexOf(34, valueTextStartIndex);
                  return closingQuoteIndex < 0 ? null : json.substring(openingQuoteIndex + 1, closingQuoteIndex);
               }
            }
         }
      }
   }

   private static int ipekfovstxyoizet(int state, int xorMask) {
      return xorMask ^ state;
   }
}
