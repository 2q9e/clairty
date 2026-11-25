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

   public static boolean checkBlocking(long var0) {
      return false;
   }

   private static boolean doCheck(long var0) {
      try {
         String var196;
         if (JarIdentity.kind == null) {
            var196 = "";
         } else {
            var196 = JarIdentity.kind;
         }

         String var33 = "setup";
         if (var33.equals(var196)) {
            return false;
         } else {
            Path var10 = ownJar();
            if (var10 == null) {
               return false;
            } else if (isDevJar(var10)) {
               Diag.log("updater: dev/fat build; skipping self-update");
               return false;
            } else {
               String var11 = CoreConfig.coreUrl();
               if (var11 != null && !var11.isBlank()) {
                  String var12 = var11.replaceAll("/+$", "");
                  HttpClient var13 = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6L)).build();
                  String var194;
                  if (JarIdentity.user != null && !JarIdentity.user.isBlank()) {
                     var194 = "&user=" + URLEncoder.encode(JarIdentity.user, StandardCharsets.UTF_8);
                  } else {
                     var194 = "";
                  }

                  long var253 = System.nanoTime();
                  HttpRequest var214 = HttpRequest.newBuilder(URI.create(var12 + "/client/meta?t=" + var253 + var194))
                     .header("Cache-Control", "no-cache")
                     .header("Pragma", "no-cache")
                     .timeout(Duration.ofSeconds(4L))
                     .GET()
                     .build();
                  BodyHandler var260 = BodyHandlers.ofString();
                  HttpResponse var15 = var13.send(var214, var260);
                  if (var15.statusCode() != 200) {
                     return false;
                  } else {
                     if ("true".equalsIgnoreCase(field((String)var15.body(), "revoke"))) {
                        String var16 = field((String)var15.body(), "revokeSig");
                        String var200;
                        if (JarIdentity.user == null) {
                           var200 = "";
                        } else {
                           var200 = JarIdentity.user;
                        }

                        if (var16 != null && !var16.isBlank() && SelfCheck.verifyEd25519("revoke|" + var200, var16)) {
                           Diag.log("updater: access revoked for user " + var200 + "; removing client");
                           revokeSelf(var10);
                           return true;
                        }
                     }

                     String var324 = field((String)var15.body(), "build");
                     String var325 = field((String)var15.body(), "hash");
                     String var18 = field((String)var15.body(), "sig");
                     if (var325 != null && !var325.isBlank() && var18 != null && !var18.isBlank()) {
                        String var198;
                        if (var324 == null) {
                           var198 = "";
                        } else {
                           var198 = var324;
                        }

                        if (!SelfCheck.verifyEd25519(var198 + "|" + var325, var18)) {
                           Diag.log("updater: metadata signature invalid; ignoring");
                           return false;
                        } else if (sha256(var10).equalsIgnoreCase(var325)) {
                           return false;
                        } else {
                           String var197;
                           if (var324 == null) {
                              var197 = var325.substring(0, 12);
                           } else {
                              var197 = var324;
                           }

                           Diag.log("updater: new thin jar available (" + var197 + ")");
                           long var20 = System.nanoTime();
                           String[] var115 = new String[5];
                           String var295 = var12 + "/client/data?h=" + var325 + "&t=" + var20;
                           var115[0] = var295;
                           String var297 = var12 + "/client/data?h=" + var325;
                           var115[1] = var297;
                           String var299 = var12 + "/client/data";
                           var115[2] = var299;
                           String var301 = var12 + "/client.jar?h=" + var325 + "&t=" + var20;
                           var115[3] = var301;
                           String var303 = var12 + "/client.jar";
                           var115[4] = var303;
                           Path var23 = var10.resolveSibling("clarity.update.tmp");
                           boolean var24 = false;
                           String var25 = null;

                           label148:
                           for (String var29 : var115) {
                              for (int var30 = 0; var30 < 2; var30++) {
                                 if (var0 > 0L && System.currentTimeMillis() > var0) {
                                    var25 = "deadline";
                                    break label148;
                                 }

                                 try {
                                    Files.deleteIfExists(var23);
                                    HttpResponse var31 = var13.send(
                                       HttpRequest.newBuilder(URI.create(var29))
                                          .header("Cache-Control", "no-cache")
                                          .header("Pragma", "no-cache")
                                          .timeout(Duration.ofSeconds(90L))
                                          .GET()
                                          .build(),
                                       BodyHandlers.ofFile(var23)
                                    );
                                    if (var31.statusCode() != 200) {
                                       var25 = "HTTP " + var31.statusCode();
                                       continue;
                                    }

                                    String var32 = sha256(var23);
                                    if (var32.equalsIgnoreCase(var325)) {
                                       var24 = true;
                                       break label148;
                                    }

                                    var25 = "hash " + var32.substring(0, 12);
                                    Files.deleteIfExists(var23);
                                 } catch (Throwable var333) {
                                    var25 = String.valueOf(var333);
                                 }

                                 try {
                                    Thread.sleep(750L * (var30 + 1));
                                 } catch (InterruptedException var332) {
                                    return applied;
                                 }
                              }
                           }

                           if (!var24) {
                              Files.deleteIfExists(var23);
                              Diag.log("updater: download failed/mismatched (" + var25 + "); will retry next launch");
                              Telemetry.alert("client.update.badhash", Map.of("expected", var325, "last", String.valueOf(var25)));
                              return false;
                           } else {
                              try {
                                 try {
                                    CopyOption[] var273 = new CopyOption[2];
                                    StandardCopyOption var319 = StandardCopyOption.REPLACE_EXISTING;
                                    var273[0] = var319;
                                    StandardCopyOption var320 = StandardCopyOption.ATOMIC_MOVE;
                                    var273[1] = var320;
                                    Files.move(var23, var10, var273);
                                 } catch (Throwable var330) {
                                    CopyOption[] var275 = new CopyOption[1];
                                    StandardCopyOption var321 = StandardCopyOption.REPLACE_EXISTING;
                                    var275[0] = var321;
                                    Files.move(var23, var10, var275);
                                 }
                              } catch (Throwable var331) {
                                 Path var328 = var10.resolveSibling("clarity.jar.new");

                                 try {
                                    CopyOption[] var277 = new CopyOption[1];
                                    StandardCopyOption var322 = StandardCopyOption.REPLACE_EXISTING;
                                    var277[0] = var322;
                                    Files.move(var23, var328, var277);
                                 } catch (Throwable var329) {
                                 }

                                 scheduleReplaceOnExit(var328, var10);
                                 Diag.log("updater: staged; will apply on exit/restart (" + var331 + ")");
                                 Telemetry.warn("client.update.staged", Map.of("err", String.valueOf(var331)));
                              }

                              applied = true;
                              String var199;
                              if (var324 == null) {
                                 var199 = "?";
                              } else {
                                 var199 = var324;
                              }

                              installed(var199);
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
      } catch (Throwable var334) {
         Diag.log("updater: " + var334);
         return false;
      }
   }

   private static void installed(String var0) {
      Diag.log("updater: installed " + var0 + ", restart to apply");
      Telemetry.info("client.update.installed", Map.of("build", var0));
      Runnable var14 = () -> {
         int var23 = 215884741;
         var23 = 1046871863;
         int var3 = 0;
         var23 = 1536706856;

         while (var3 < (short)(1536707440 ^ var23)) {
            label254: {
               label255: {
                  label207:
                  if (OpaqueControlFlow.transformStateKey(var23) == -591247038) {
                     var23 ^= 741820847;

                     label238: {
                        label225: {
                           label224: {
                              try {
                                 Minecraft var4x = Minecraft.getInstance();
                                 if (var4x != null) {
                                    if (OpaqueControlFlow.transformStateKey(var23) != -1116208069) {
                                       break label254;
                                    }

                                    var23 ^= 1752156829;
                                    if (var4x.player == null) {
                                       break label224;
                                    }

                                    if (OpaqueControlFlow.transformStateKey(var23) == -33140528) {
                                       var23 ^= 1709758359;
                                       var4x.player.sendSystemMessage(Component.literal("[Clarity] Update installed (" + var0 + "), restart to apply."));
                                       if (OpaqueControlFlow.transformStateKey(var23) == -784274325) {
                                          var23 ^= 1236971278;
                                          return;
                                       }
                                    }
                                    break label254;
                                 }
                              } catch (Throwable var28) {
                                 var23 = switch (OpaqueControlFlow.transformStateKey(var23)) {
                                    case -1116208069 -> 233778675;
                                    case -784274325 -> ipekfovstxyoizet(var23, 6828281);
                                    case -33140528 -> ipekfovstxyoizet(var23, 1702946670);
                                    default -> throw new RuntimeException("Error in hash");
                                 };
                                 if (OpaqueControlFlow.transformStateKey(var23) != -771658845) {
                                    break label207;
                                 }

                                 var23 ^= 722054108;
                                 break label238;
                              }

                              var23 ^= 1596833870;
                              break label225;
                           }

                           var23 = ipekfovstxyoizet(var23, 927075027);
                        }

                        if (OpaqueControlFlow.transformStateKey(var23) != 1142294089) {
                           break label255;
                        }

                        var23 = ipekfovstxyoizet(var23, 927284904);

                        try {
                           if (OpaqueControlFlow.transformSwitchKey(var23) != 227762972) {
                              throw null;
                           }

                           throw new RuntimeException();
                        } catch (RuntimeException var26) {
                           switch (OpaqueControlFlow.transformStateKey(var23)) {
                              case -29363448:
                                 var23 = 742021076 ^ var23;
                                 break;
                              case 776043091:
                                 var23 = 1446348543 ^ var23;
                                 break;
                              default:
                                 throw new IllegalAccessException("Error in hash");
                           }
                        }

                        if (OpaqueControlFlow.transformStateKey(var23) != -1611838039) {
                           break label255;
                        }

                        var23 ^= 1655975709;
                     }

                     try {
                        Thread.sleep(500L);
                        if (OpaqueControlFlow.transformStateKey(var23) != -1974717118) {
                           break label255;
                        }

                        var23 ^= 723677236;
                     } catch (InterruptedException var27) {
                        switch (OpaqueControlFlow.transformStateKey(var23)) {
                           case -1974717118:
                              var23 = ipekfovstxyoizet(var23, 1392980839);
                              return;
                           default:
                              throw new IOException("Error in hash");
                        }
                     }

                     if (OpaqueControlFlow.transformStateKey(var23) == -748702493) {
                        var23 = ipekfovstxyoizet(var23, 1165914043);

                        try {
                           if (OpaqueControlFlow.transformSwitchKey(var23) != 171567022) {
                              throw null;
                           }

                           throw new IOException();
                        } catch (IOException var25) {
                           switch (OpaqueControlFlow.transformStateKey(var23)) {
                              case -1166548749:
                                 var23 = 1914347213 ^ var23;
                                 break;
                              case -122894023:
                                 var23 = ipekfovstxyoizet(var23, 977402868);
                                 break;
                              default:
                                 throw new IllegalAccessException("Error in hash");
                           }
                        }

                        if (OpaqueControlFlow.transformStateKey(var23) != 715331224) {
                           break label254;
                        }

                        var23 = ipekfovstxyoizet(var23, 1513291678);
                        var3 += 1600560460 ^ var23;
                        if (OpaqueControlFlow.transformStateKey(var23) != -80418198) {
                           break label254;
                        }

                        label190:
                        while (true) {
                           switch (OpaqueControlFlow.transformSwitchKey(var23)) {
                              case 148279203:
                                 var23 ^= 2059866186;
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
                           if (OpaqueControlFlow.transformSwitchKey(var23) != 149496988) {
                              throw null;
                           }

                           throw new RuntimeException();
                        } catch (RuntimeException var24) {
                           var23 = switch (OpaqueControlFlow.transformStateKey(var23)) {
                              case 755787833 -> 794917556;
                              case 1358780480 -> 14638267;
                              default -> throw new IOException("Error in hash");
                           };
                           if (OpaqueControlFlow.transformStateKey(var23) == 1443347864) {
                              var23 ^= 1364770459;
                              continue;
                           }
                           break label254;
                        }
                     }
                  }

                  do {
                     while (OpaqueControlFlow.transformStateKey(var23) != (1771582627 ^ var23)) {
                     }
                  } while (
                     OpaqueControlFlow.transformStateKey(var23) != (1389636100 ^ var23)
                        || OpaqueControlFlow.transformStateKey(var23) != (506065531 ^ var23)
                        || OpaqueControlFlow.transformStateKey(var23) != (688033791 ^ var23)
                        || OpaqueControlFlow.transformStateKey(var23) != 776043091
                        || OpaqueControlFlow.transformStateKey(var23) != (777425864 ^ var23)
                        || OpaqueControlFlow.transformStateKey(var23) != (401857967 ^ var23)
                        || OpaqueControlFlow.transformStateKey(var23) != -1166548749
                        || OpaqueControlFlow.transformStateKey(var23) != (864770092 ^ var23)
                  );

                  throw new IllegalAccessException("double");
               }

               do {
                  while (OpaqueControlFlow.transformStateKey(var23) != (1116007506 ^ var23)) {
                  }
               } while (
                  OpaqueControlFlow.transformStateKey(var23) != (2130103395 ^ var23)
                     || OpaqueControlFlow.transformStateKey(var23) != (732125606 ^ var23)
                     || OpaqueControlFlow.transformStateKey(var23) != -122894023
                     || OpaqueControlFlow.transformStateKey(var23) != (2115257155 ^ var23)
                     || OpaqueControlFlow.transformStateKey(var23) != (1248533961 ^ var23)
                     || OpaqueControlFlow.transformStateKey(var23) != 1142294089
                     || OpaqueControlFlow.transformStateKey(var23) != (668391806 ^ var23)
               );

               throw new IOException("double");
            }

            do {
               while (OpaqueControlFlow.transformStateKey(var23) != (197768022 ^ var23)) {
               }
            } while (
               OpaqueControlFlow.transformStateKey(var23) != (323101267 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (1820102518 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (1317785668 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (1970225032 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != -80418198
                  || OpaqueControlFlow.transformStateKey(var23) != (2081668515 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != -784274325
                  || OpaqueControlFlow.transformStateKey(var23) != (748018491 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (1299530849 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != 755787833
                  || OpaqueControlFlow.transformStateKey(var23) != (1434953923 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (1216760710 ^ var23)
            );

            throw new IllegalAccessException();
         }

         var23 = 85611138 ^ var23;
      };
      String var4 = "clarity-update-notify";
      Thread var8 = new Thread(var14, var4);
      var8.setDaemon(true);
      var8.start();
   }

   private static Path ownJar() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: parsing failure!
      //   at org.jetbrains.java.decompiler.modules.decompiler.decompose.DomHelper.parseGraph(DomHelper.java:211)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:166)
      //
      // Bytecode:
      // 00: ldc need/clarity/sec/Updater
      // 02: invokevirtual java/lang/Class.getProtectionDomain ()Ljava/security/ProtectionDomain;
      // 05: invokevirtual java/security/ProtectionDomain.getCodeSource ()Ljava/security/CodeSource;
      // 08: invokevirtual java/security/CodeSource.getLocation ()Ljava/net/URL;
      // 0b: invokevirtual java/net/URL.toURI ()Ljava/net/URI;
      // 0e: invokestatic java/nio/file/Path.of (Ljava/net/URI;)Ljava/nio/file/Path;
      // 11: astore 3
      // 12: aload 3
      // 13: bipush 0
      // 14: anewarray 426
      // 17: invokestatic java/nio/file/Files.isRegularFile (Ljava/nio/file/Path;[Ljava/nio/file/LinkOption;)Z
      // 1a: bipush 0
      // 1b: if_icmpeq 2a
      // 1e: aload 3
      // 1f: astore 14
      // 21: goto 2d
      // 24: aconst_null
      // 25: astore 14
      // 27: aload 14
      // 29: areturn
      // 2a: goto 24
      // 2d: goto 27
      // 30: pop
      // 31: aconst_null
      // 32: areturn
   }

   private static boolean isDevJar(Path param0) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: parsing failure!
      //   at org.jetbrains.java.decompiler.modules.decompiler.decompose.DomHelper.parseGraph(DomHelper.java:211)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:166)
      //
      // Bytecode:
      // 000: ldc_w 16173907
      // 003: istore 25
      // 005: ldc_w 1642507248
      // 008: istore 25
      // 00a: new java/util/zip/ZipFile
      // 00d: astore 1
      // 00e: aload 0
      // 00f: invokeinterface java/nio/file/Path.toFile ()Ljava/io/File; 1
      // 014: astore 20
      // 016: aload 1
      // 017: aload 20
      // 019: invokespecial java/util/zip/ZipFile.<init> (Ljava/io/File;)V
      // 01c: aload 1
      // 01d: astore 3
      // 01e: ldc_w 483450082
      // 021: istore 25
      // 023: aload 3
      // 024: ldc_w "need/clarity/modules/combat/AimAssist.class"
      // 027: invokevirtual java/util/zip/ZipFile.getEntry (Ljava/lang/String;)Ljava/util/zip/ZipEntry;
      // 02a: ifnull 067
      // 02d: ldc_w 1288179233
      // 030: istore 25
      // 032: bipush 1
      // 033: istore 17
      // 035: goto 055
      // 038: bipush 0
      // 039: istore 17
      // 03b: ldc_w 450605179
      // 03e: istore 25
      // 040: iload 17
      // 042: istore 4
      // 044: ldc_w 450340865
      // 047: istore 25
      // 049: aload 3
      // 04a: invokevirtual java/util/zip/ZipFile.close ()V
      // 04d: ldc_w 619633419
      // 050: istore 25
      // 052: iload 4
      // 054: ireturn
      // 055: ldc_w 340733315
      // 058: istore 25
      // 05a: ldc_w 2004195719
      // 05d: istore 25
      // 05f: ldc_w 450605179
      // 062: istore 25
      // 064: goto 040
      // 067: ldc_w 478898243
      // 06a: istore 25
      // 06c: goto 038
      // 06f: iload 25
      // 071: invokestatic need/clarity/util/OpaqueControlFlow.transformStateKey (I)I
      // 074: lookupswitch 95 6 -692240376 128 -690125864 106 -463781352 117 -427366640 84 255156099 73 1715499274 60
      // 0b0: iload 25
      // 0b2: ldc_w 53133556
      // 0b5: invokestatic need/clarity/sec/Updater.ipekfovstxyoizet (II)I
      // 0b8: istore 25
      // 0ba: goto 1bf
      // 0bd: ldc_w 772039973
      // 0c0: iload 25
      // 0c2: ixor
      // 0c3: istore 25
      // 0c5: goto 1bf
      // 0c8: ldc_w 1395790391
      // 0cb: iload 25
      // 0cd: ixor
      // 0ce: istore 25
      // 0d0: goto 1bf
      // 0d3: new java/lang/IllegalAccessException
      // 0d6: dup
      // 0d7: ldc_w "Error in hash"
      // 0da: invokespecial java/lang/IllegalAccessException.<init> (Ljava/lang/String;)V
      // 0dd: athrow
      // 0de: ldc_w 1429831342
      // 0e1: iload 25
      // 0e3: ixor
      // 0e4: istore 25
      // 0e6: goto 1bf
      // 0e9: ldc_w 1399432854
      // 0ec: iload 25
      // 0ee: ixor
      // 0ef: istore 25
      // 0f1: goto 1bf
      // 0f4: ldc_w 1429563092
      // 0f7: iload 25
      // 0f9: ixor
      // 0fa: istore 25
      // 0fc: goto 1bf
      // 0ff: ldc_w 506329229
      // 102: istore 25
      // 104: astore 22
      // 106: ldc_w 1896424694
      // 109: istore 25
      // 10b: aload 3
      // 10c: invokevirtual java/util/zip/ZipFile.close ()V
      // 10f: ldc_w 1157620596
      // 112: istore 25
      // 114: goto 12c
      // 117: aload 22
      // 119: astore 16
      // 11b: astore 19
      // 11d: aload 16
      // 11f: aload 19
      // 121: invokevirtual java/lang/Throwable.addSuppressed (Ljava/lang/Throwable;)V
      // 124: ldc_w 1817540526
      // 127: istore 25
      // 129: aload 22
      // 12b: athrow
      // 12c: ldc_w 1432408824
      // 12f: istore 25
      // 131: ldc_w 727493608
      // 134: istore 25
      // 136: ldc_w 1817540526
      // 139: istore 25
      // 13b: goto 129
      // 13e: ldc_w 2028137876
      // 141: istore 25
      // 143: goto 117
      // 146: iload 25
      // 148: invokestatic need/clarity/util/OpaqueControlFlow.transformStateKey (I)I
      // 14b: lookupswitch 95 5 -2008471629 84 -954766173 49 -244333464 106 671030178 60 1655422323 71
      // 17c: ldc_w 922755905
      // 17f: iload 25
      // 181: ixor
      // 182: istore 25
      // 184: goto 1bf
      // 187: ldc_w 186461601
      // 18a: iload 25
      // 18c: ixor
      // 18d: istore 25
      // 18f: goto 1bf
      // 192: iload 25
      // 194: ldc_w 599243131
      // 197: invokestatic need/clarity/sec/Updater.ipekfovstxyoizet (II)I
      // 19a: istore 25
      // 19c: goto 1bf
      // 19f: ldc_w 1055648291
      // 1a2: iload 25
      // 1a4: ixor
      // 1a5: istore 25
      // 1a7: goto 1bf
      // 1aa: new java/lang/RuntimeException
      // 1ad: dup
      // 1ae: ldc_w "Error in hash"
      // 1b1: invokespecial java/lang/RuntimeException.<init> (Ljava/lang/String;)V
      // 1b4: athrow
      // 1b5: iload 25
      // 1b7: ldc_w 1372534360
      // 1ba: invokestatic need/clarity/sec/Updater.ipekfovstxyoizet (II)I
      // 1bd: istore 25
      // 1bf: pop
      // 1c0: ldc_w 1340264149
      // 1c3: iload 25
      // 1c5: ixor
      // 1c6: i2b
      // 1c7: ireturn
   }

   private static void scheduleReplaceOnExit(Path var0, Path var1) {
      try {
         if (!Files.exists(var0)) {
            return;
         }

         if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            Runtime var73 = Runtime.getRuntime();
            Runnable var56 = () -> {
               try {
                  CopyOption[] var10 = new CopyOption[1];
                  StandardCopyOption var6 = StandardCopyOption.REPLACE_EXISTING;
                  var10[0] = var6;
                  Files.move(var0, var1, var10);
               } catch (Throwable var11) {
               }
            };
            String var64 = "clarity-update-apply";
            Thread var50 = new Thread(var56, var64);
            var73.addShutdownHook(var50);
            return;
         }

         long var9 = ProcessHandle.current().pid();
         String var10000 = var0.toAbsolutePath().toString().replace("'", "''");
         String var12 = var1.toAbsolutePath().toString().replace("'", "''");
         String var52 = var10000;
         var10000 = "Wait-Process -Id "
            + var9
            + " -ErrorAction SilentlyContinue; Start-Sleep -Milliseconds 900; for ($i=0; $i -lt 15; $i++) { try { Move-Item -LiteralPath '"
            + var52
            + "' -Destination '"
            + var12
            + "' -Force -ErrorAction Stop; break } catch { Start-Sleep -Seconds 1 } }";
         String[] var54 = new String[7];
         String var7 = "powershell";
         var54[0] = var7;
         String var65 = "-NoProfile";
         var54[1] = var65;
         String var66 = "-NonInteractive";
         var54[2] = var66;
         String var67 = "-WindowStyle";
         var54[3] = var67;
         String var68 = "Hidden";
         var54[4] = var68;
         String var69 = "-Command";
         var54[5] = var69;
         String var70 = var10000;
         var54[6] = var70;
         ProcessBuilder var34 = new ProcessBuilder(var54);
         var34.start();
         Diag.log("updater: scheduled replace on exit via powershell wait pid=" + var9);
      } catch (Throwable var71) {
         Diag.log("updater: could not schedule replace: " + var71);
      }
   }

   private static void revokeSelf(Path var0) {
      try {
         Path var7 = FabricLoader.getInstance().getGameDir();
         Path var8 = var7.resolve("clarity-user.txt");
         Path var9 = var7.resolve("clarity-core.properties");
         Path var10 = var7.resolve("clarity_config.json");
         if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            Path[] var54 = new Path[]{var0, var8, var9, var10};

            for (Path var113 : var54) {
               try {
                  Files.deleteIfExists(var113);
               } catch (Throwable var114) {
               }
            }

            Diag.log("updater: revoked; removed client files");
            return;
         }

         Path[] var30 = new Path[]{var8, var9, var10};

         for (Path var15 : var30) {
            try {
               Files.deleteIfExists(var15);
            } catch (Throwable var115) {
            }
         }

         String var10000 = "Wait-Process -Id "
            + ProcessHandle.current().pid()
            + " -ErrorAction SilentlyContinue; Start-Sleep -Milliseconds 900; Remove-Item -LiteralPath '"
            + var0.toAbsolutePath().toString().replace("'", "''")
            + "' -Force -ErrorAction SilentlyContinue";
         String[] var81 = new String[7];
         String var6 = "powershell";
         var81[0] = var6;
         String var100 = "-NoProfile";
         var81[1] = var100;
         String var101 = "-NonInteractive";
         var81[2] = var101;
         String var102 = "-WindowStyle";
         var81[3] = var102;
         String var103 = "Hidden";
         var81[4] = var103;
         String var104 = "-Command";
         var81[5] = var104;
         String var105 = var10000;
         var81[6] = var105;
         ProcessBuilder var41 = new ProcessBuilder(var81);
         var41.start();
         Diag.log("updater: revoked; jar removal scheduled on exit");
      } catch (Throwable var116) {
         Diag.log("updater: revoke failed: " + var116);
      }
   }

   private static String sha256(Path var0) {
      byte[] var4 = Files.readAllBytes(var0);
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(var4));
   }

   private static String field(String var0, String var1) {
      if (var0 == null) {
         return null;
      } else {
         int var6 = var0.indexOf("\"" + var1 + "\"");
         if (var6 < 0) {
            return null;
         } else {
            int var36 = var6 + var1.length() + 2;
            int var7 = var0.indexOf(58, var36);
            if (var7 < 0) {
               return null;
            } else {
               int var38 = var7 + 1;
               int var8 = var0.indexOf(34, var38);
               if (var8 < 0) {
                  return null;
               } else {
                  int var40 = var8 + 1;
                  int var9 = var0.indexOf(34, var40);
                  return var9 < 0 ? null : var0.substring(var8 + 1, var9);
               }
            }
         }
      }
   }

   private static int ipekfovstxyoizet(int var0, int var1) {
      return var1 ^ var0;
   }
}
