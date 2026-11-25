package need.clarity.sec;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import need.clarity.util.OpaqueControlFlow;

public final class Integrity {
   public static Map<String, Object> scan() {
      return Map.of();
   }

   public static void reportStartup() {
   }

   private static String tracerPid() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: parsing failure!
      //   at org.jetbrains.java.decompiler.modules.decompiler.decompose.DomHelper.parseGraph(DomHelper.java:211)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:166)
      //
      // Bytecode:
      // 00: new java/io/BufferedReader
      // 03: astore 0
      // 04: new java/io/FileReader
      // 07: astore 1
      // 08: ldc "/proc/self/status"
      // 0a: astore 2
      // 0b: aload 1
      // 0c: aload 2
      // 0d: invokespecial java/io/FileReader.<init> (Ljava/lang/String;)V
      // 10: aload 0
      // 11: aload 1
      // 12: invokespecial java/io/BufferedReader.<init> (Ljava/io/Reader;)V
      // 15: aload 0
      // 16: astore 3
      // 17: aload 3
      // 18: invokevirtual java/io/BufferedReader.readLine ()Ljava/lang/String;
      // 1b: astore 7
      // 1d: aload 7
      // 1f: astore 4
      // 21: aload 7
      // 23: ifnull 47
      // 26: aload 4
      // 28: ldc "TracerPid:"
      // 2a: invokevirtual java/lang/String.startsWith (Ljava/lang/String;)Z
      // 2d: bipush 0
      // 2e: if_icmpeq 17
      // 31: aload 4
      // 33: ldc "TracerPid:"
      // 35: invokevirtual java/lang/String.length ()I
      // 38: invokevirtual java/lang/String.substring (I)Ljava/lang/String;
      // 3b: invokevirtual java/lang/String.trim ()Ljava/lang/String;
      // 3e: astore 5
      // 40: aload 3
      // 41: invokevirtual java/io/BufferedReader.close ()V
      // 44: aload 5
      // 46: areturn
      // 47: aload 3
      // 48: invokevirtual java/io/BufferedReader.close ()V
      // 4b: goto 67
      // 4e: astore 28
      // 50: aload 3
      // 51: invokevirtual java/io/BufferedReader.close ()V
      // 54: goto 63
      // 57: astore 29
      // 59: aload 28
      // 5b: aload 29
      // 5d: invokevirtual java/lang/Throwable.addSuppressed (Ljava/lang/Throwable;)V
      // 60: aload 28
      // 62: athrow
      // 63: goto 60
      // 66: pop
      // 67: aconst_null
      // 68: areturn
   }

   private static List<String> scanInject() {
      ArrayList var0 = new ArrayList();
      ArrayList var3 = var0;

      try {
         Path var4 = Path.of("/proc/self/maps");
         if (!Files.exists(var4)) {
            return var3;
         }

         String[] var19 = new String[8];
         String var2 = "frida";
         var19[0] = var2;
         String var69 = "libdbg";
         var19[1] = var69;
         String var70 = "jdwp";
         var19[2] = var70;
         String var71 = "gadget";
         var19[3] = var71;
         String var72 = "libgdb";
         var19[4] = var72;
         String var73 = "liblldb";
         var19[5] = var73;
         String var74 = "radare";
         var19[6] = var74;
         String var75 = "rizin";
         var19[7] = var75;
         String[] var5 = var19;
         Iterator var6 = Files.readAllLines(var4).iterator();

         while (var6.hasNext()) {
            String var8 = ((String)var6.next()).toLowerCase();

            for (String var55 : var5) {
               if (var8.contains(var55)) {
                  int var13 = var8.indexOf(47);
                  if (var13 >= 0) {
                     var3.add(var8.substring(var13).trim());
                  }
                  break;
               }
            }

            if (var3.size() > 24) {
               break;
            }
         }
      } catch (Throwable var76) {
      }

      return var3;
   }

   private static String virtualization() {
      try {
         if (Files.exists(Path.of("/.dockerenv"))) {
            return "container:docker";
         }

         if (Files.exists(Path.of("/run/.containerenv"))) {
            return "container:podman";
         }

         String var21;
         if (Files.exists(Path.of("/proc/self/cgroup"))) {
            var21 = String.join("\n", Files.readAllLines(Path.of("/proc/self/cgroup")));
         } else {
            var21 = "";
         }

         String var4 = var21;
         if (Files.exists(Path.of("/proc/1/cgroup"))) {
            var4 = var21 + "\n" + String.join("\n", Files.readAllLines(Path.of("/proc/1/cgroup")));
         }

         String var5 = var4.toLowerCase();
         if (var5.contains("docker")) {
            return "container:docker";
         }

         if (var5.contains("kubepods")) {
            return "container:k8s";
         }

         if (var5.contains("lxc")) {
            return "container:lxc";
         }

         if (var5.contains("containerd")) {
            return "container:containerd";
         }

         String var6 = System.getenv("container");
         if (var6 != null && !var6.isBlank()) {
            return "container:" + var6;
         }

         String var7 = (readInfo("/sys/class/dmi/id/sys_vendor")
               + " "
               + readInfo("/sys/class/dmi/id/product_name")
               + " "
               + readInfo("/sys/class/dmi/id/board_vendor"))
            .toLowerCase();
         String[] var52 = new String[15];
         String var125 = "qemu";
         var52[0] = var125;
         String var126 = "kvm";
         var52[1] = var126;
         String var127 = "vmware";
         var52[2] = var127;
         String var128 = "virtualbox";
         var52[3] = var128;
         String var129 = "innotek";
         var52[4] = var129;
         String var130 = "xen";
         var52[5] = var130;
         String var131 = "bochs";
         var52[6] = var131;
         String var132 = "parallels";
         var52[7] = var132;
         String var133 = "hyper-v";
         var52[8] = var133;
         String var134 = "microsoft corporation virtual machine";
         var52[9] = var134;
         String var135 = "amazon ec2";
         var52[10] = var135;
         String var136 = "google compute";
         var52[11] = var136;
         String var137 = "openstack";
         var52[12] = var137;
         String var138 = "digitalocean";
         var52[13] = var138;
         String var139 = "proxmox";
         var52[14] = var139;

         for (String var11 : var52) {
            if (var7.contains(var11)) {
               return "vm:" + var11;
            }
         }

         if (readInfo("/proc/cpuinfo").toLowerCase().contains(" hypervisor")) {
            return "vm:hypervisor-flag";
         }
      } catch (Throwable var140) {
      }

      return null;
   }

   private static String readInfo(String var0) {
      try {
         return String.join(" ", Files.readAllLines(Path.of(var0)));
      } catch (Throwable var6) {
         return "";
      }
   }

   private static List<String> scanDumpers() {
      ArrayList var0 = new ArrayList();
      ArrayList var3 = var0;
      String[] var18 = new String[13];
      String var2 = "gdb";
      var18[0] = var2;
      String var129 = "lldb";
      var18[1] = var129;
      String var130 = "frida";
      var18[2] = var130;
      String var131 = "radare2";
      var18[3] = var131;
      String var132 = "rizin";
      var18[4] = var132;
      String var133 = "gcore";
      var18[5] = var133;
      String var134 = "volatility";
      var18[6] = var134;
      String var135 = " reclass";
      var18[7] = var135;
      String var136 = "x64dbg";
      var18[8] = var136;
      String var137 = "windbg";
      var18[9] = var137;
      String var138 = "processhacker";
      var18[10] = var138;
      String var139 = "cheatengine";
      var18[11] = var139;
      String var140 = "drmemory";
      var18[12] = var140;
      String[] var4 = var18;
      if (!Files.isDirectory(Path.of("/proc"))) {
         try (Stream var143 = ProcessHandle.allProcesses()) {
            var143.forEach(var2x -> {
               if (var3.size() <= 12) {
                  String var7x = var2x.info().command().orElse("");
                  int var8x = Math.max(var7x.lastIndexOf(47), var7x.lastIndexOf(92));
                  if (var8x >= 0) {
                     var7x = var7x.substring(var8x + 1);
                  }

                  String var9x = var7x.toLowerCase();
                  String[] var10x = var4;
                  int var11x = var4.length;

                  for (int var12x = 0; var12x < var11x; var12x++) {
                     String var48 = var10x[var12x].trim();
                     if (var9x.contains(var48)) {
                        var3.add(var2x.pid() + ":" + var7x);
                        break;
                     }
                  }
               }
            });
         } catch (Throwable var152) {
         }

         return var0;
      } else {
         try (DirectoryStream var5 = Files.newDirectoryStream(Path.of("/proc"), var0x -> var0x.getFileName().toString().chars().allMatch(Character::isDigit))) {
            for (Path var7 : var5) {
               if (var3.size() > 12) {
                  break;
               }

               try {
                  byte[] var125 = Files.readAllBytes(var7.resolve("cmdline"));
                  String var44 = new String(var125);
                  String var95 = "\u0000";
                  String[] var8 = var44.split(var95);
                  if (var8.length != 0 && !var8[0].isEmpty()) {
                     String var9 = var8[0];
                     int var10 = var9.lastIndexOf(47);
                     if (var10 >= 0) {
                        var9 = var9.substring(var10 + 1);
                     }

                     String var11 = var9.toLowerCase();
                     String[] var12 = var4;
                     int var13 = var4.length;

                     for (int var14 = 0; var14 < var13; var14++) {
                        String var103 = var12[var14].trim();
                        if (var11.contains(var103)) {
                           var3.add(var7.getFileName() + ":" + var9);
                           break;
                        }
                     }
                  }
               } catch (Throwable var153) {
               }
            }
         } catch (Throwable var155) {
         }

         return var3;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static boolean hasThread(String var0) {
      int var23 = 1052502931;
      var23 = 789097201;

      label119: {
         label100: {
            label99: {
               label98: {
                  label97: {
                     label96: {
                        label95: {
                           Iterator var3;
                           try {
                              var3 = Thread.getAllStackTraces().keySet().iterator();
                              var23 = 720467210;
                           } catch (Throwable var25) {
                              switch (OpaqueControlFlow.transformStateKey(var23)) {
                                 case -725137749:
                                    break label98;
                                 case -186029717:
                                    break label95;
                                 case 1468770385:
                                    break label96;
                                 case 1902478376:
                                    break label99;
                                 case 2017810313:
                                    break label97;
                                 default:
                                    throw new IllegalAccessException("Error in hash");
                              }
                           }

                           label92:
                           while (true) {
                              label90: {
                                 label89: {
                                    try {
                                       if (!var3.hasNext()) {
                                          break label119;
                                       }

                                       var23 = 2124229933;
                                       Thread var4 = (Thread)var3.next();
                                       if (var4.getName() != null) {
                                          var23 = 237809797;
                                          if (!var4.getName().contains(var0)) {
                                             break label89;
                                          }

                                          var23 = 2056841429;
                                          var23 = 1338501697;
                                          return true;
                                       }
                                    } catch (Throwable var24) {
                                       switch (OpaqueControlFlow.transformStateKey(var23)) {
                                          case -725137749:
                                             break label98;
                                          case -186029717:
                                             break label92;
                                          case 1468770385:
                                             break label96;
                                          case 1902478376:
                                             break label99;
                                          case 2017810313:
                                             break label97;
                                          default:
                                             throw new IllegalAccessException("Error in hash");
                                       }
                                    }

                                    var23 = 519379059;
                                    break label90;
                                 }

                                 var23 = 519379059;
                              }

                              var23 = 1141694141;
                              var23 = 966545309;
                              var23 = 720467210;
                           }
                        }

                        var23 = gcurbfybmtjtjyrc(var23, 345614780);
                        break label100;
                     }

                     var23 = 1089859995 ^ var23;
                     break label100;
                  }

                  var23 = 1158426208 ^ var23;
                  break label100;
               }

               var23 = 278686788 ^ var23;
               break label100;
            }

            var23 = 1680356372 ^ var23;
         }

         if (OpaqueControlFlow.transformStateKey(var23) != 1344545931) {
            do {
               while (OpaqueControlFlow.transformStateKey(var23) != 1468770385) {
               }
            } while (
               OpaqueControlFlow.transformStateKey(var23) != (1224583746 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != -169911143
                  || OpaqueControlFlow.transformStateKey(var23) != (393852063 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (2035379991 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (78826342 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (1657660718 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != 1247693299
                  || OpaqueControlFlow.transformStateKey(var23) != (996205192 ^ var23)
                  || OpaqueControlFlow.transformStateKey(var23) != (1478316989 ^ var23)
            );

            throw new IOException();
         }

         var23 = 1782873709 ^ var23;
         return (boolean)((byte)(4258556 ^ var23));
      }

      var23 = 379247837;
      var23 = 929966937;
      var23 = 1766574398;
      var23 = 4258556;
      return (boolean)((byte)(4258556 ^ var23));
   }

   private static int gcurbfybmtjtjyrc(int var0, int var1) {
      return var1 ^ var0;
   }
}
