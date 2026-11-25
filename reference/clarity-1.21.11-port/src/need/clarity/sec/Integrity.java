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
      ArrayList matches = new ArrayList();
      ArrayList detectedMatches = matches;

      try {
         Path mapsPath = Path.of("/proc/self/maps");
         if (!Files.exists(mapsPath)) {
            return detectedMatches;
         }

         String[] suspiciousPatterns = new String[8];
         String fridaMarker = "frida";
         suspiciousPatterns[0] = fridaMarker;
         String debugLibraryMarker = "libdbg";
         suspiciousPatterns[1] = debugLibraryMarker;
         String debugProtocolMarker = "jdwp";
         suspiciousPatterns[2] = debugProtocolMarker;
         String gadgetMarker = "gadget";
         suspiciousPatterns[3] = gadgetMarker;
         String gdbLibraryMarker = "libgdb";
         suspiciousPatterns[4] = gdbLibraryMarker;
         String lldbLibraryMarker = "liblldb";
         suspiciousPatterns[5] = lldbLibraryMarker;
         String radareMarker = "radare";
         suspiciousPatterns[6] = radareMarker;
         String rizinMarker = "rizin";
         suspiciousPatterns[7] = rizinMarker;
         String[] patternsToCheck = suspiciousPatterns;
         Iterator mapLines = Files.readAllLines(mapsPath).iterator();

         while (mapLines.hasNext()) {
            String mapLine = ((String)mapLines.next()).toLowerCase();

            for (String pattern : patternsToCheck) {
               if (mapLine.contains(pattern)) {
                  int pathStart = mapLine.indexOf(47);
                  if (pathStart >= 0) {
                     detectedMatches.add(mapLine.substring(pathStart).trim());
                  }
                  break;
               }
            }

            if (detectedMatches.size() > 24) {
               break;
            }
         }
      } catch (Throwable ignoredMapsReadFailure) {
      }

      return detectedMatches;
   }

   private static String virtualization() {
      try {
         if (Files.exists(Path.of("/.dockerenv"))) {
            return "container:docker";
         }

         if (Files.exists(Path.of("/run/.containerenv"))) {
            return "container:podman";
         }

         String cgroupInfo;
         if (Files.exists(Path.of("/proc/self/cgroup"))) {
            cgroupInfo = String.join("\n", Files.readAllLines(Path.of("/proc/self/cgroup")));
         } else {
            cgroupInfo = "";
         }

         String containerInfo = cgroupInfo;
         if (Files.exists(Path.of("/proc/1/cgroup"))) {
            containerInfo = cgroupInfo + "\n" + String.join("\n", Files.readAllLines(Path.of("/proc/1/cgroup")));
         }

         String normalizedContainerInfo = containerInfo.toLowerCase();
         if (normalizedContainerInfo.contains("docker")) {
            return "container:docker";
         }

         if (normalizedContainerInfo.contains("kubepods")) {
            return "container:k8s";
         }

         if (normalizedContainerInfo.contains("lxc")) {
            return "container:lxc";
         }

         if (normalizedContainerInfo.contains("containerd")) {
            return "container:containerd";
         }

         String containerRuntime = System.getenv("container");
         if (containerRuntime != null && !containerRuntime.isBlank()) {
            return "container:" + containerRuntime;
         }

         String hardwareInfo = (readInfo("/sys/class/dmi/id/sys_vendor")
               + " "
               + readInfo("/sys/class/dmi/id/product_name")
               + " "
               + readInfo("/sys/class/dmi/id/board_vendor"))
            .toLowerCase();
         String[] virtualMachineMarkers = new String[15];
         String qemuMarker = "qemu";
         virtualMachineMarkers[0] = qemuMarker;
         String kvmMarker = "kvm";
         virtualMachineMarkers[1] = kvmMarker;
         String vmwareMarker = "vmware";
         virtualMachineMarkers[2] = vmwareMarker;
         String virtualBoxMarker = "virtualbox";
         virtualMachineMarkers[3] = virtualBoxMarker;
         String innotekMarker = "innotek";
         virtualMachineMarkers[4] = innotekMarker;
         String xenMarker = "xen";
         virtualMachineMarkers[5] = xenMarker;
         String bochsMarker = "bochs";
         virtualMachineMarkers[6] = bochsMarker;
         String parallelsMarker = "parallels";
         virtualMachineMarkers[7] = parallelsMarker;
         String hyperVMarker = "hyper-v";
         virtualMachineMarkers[8] = hyperVMarker;
         String microsoftVmMarker = "microsoft corporation virtual machine";
         virtualMachineMarkers[9] = microsoftVmMarker;
         String amazonEc2Marker = "amazon ec2";
         virtualMachineMarkers[10] = amazonEc2Marker;
         String googleComputeMarker = "google compute";
         virtualMachineMarkers[11] = googleComputeMarker;
         String openStackMarker = "openstack";
         virtualMachineMarkers[12] = openStackMarker;
         String digitalOceanMarker = "digitalocean";
         virtualMachineMarkers[13] = digitalOceanMarker;
         String proxmoxMarker = "proxmox";
         virtualMachineMarkers[14] = proxmoxMarker;

         for (String virtualMachineMarker : virtualMachineMarkers) {
            if (hardwareInfo.contains(virtualMachineMarker)) {
               return "vm:" + virtualMachineMarker;
            }
         }

         if (readInfo("/proc/cpuinfo").toLowerCase().contains(" hypervisor")) {
            return "vm:hypervisor-flag";
         }
      } catch (Throwable ignoredDetectionFailure) {
      }

      return null;
   }

   private static String readInfo(String path) {
      try {
         return String.join(" ", Files.readAllLines(Path.of(path)));
      } catch (Throwable ignoredReadFailure) {
         return "";
      }
   }

   private static List<String> scanDumpers() {
      ArrayList dumperProcesses = new ArrayList();
      ArrayList detectedDumpers = dumperProcesses;
      String[] dumperMarkers = new String[13];
      String gdbMarker = "gdb";
      dumperMarkers[0] = gdbMarker;
      String lldbMarker = "lldb";
      dumperMarkers[1] = lldbMarker;
      String fridaMarker = "frida";
      dumperMarkers[2] = fridaMarker;
      String radareMarker = "radare2";
      dumperMarkers[3] = radareMarker;
      String rizinMarker = "rizin";
      dumperMarkers[4] = rizinMarker;
      String gcoreMarker = "gcore";
      dumperMarkers[5] = gcoreMarker;
      String volatilityMarker = "volatility";
      dumperMarkers[6] = volatilityMarker;
      String reclassMarker = " reclass";
      dumperMarkers[7] = reclassMarker;
      String x64dbgMarker = "x64dbg";
      dumperMarkers[8] = x64dbgMarker;
      String windbgMarker = "windbg";
      dumperMarkers[9] = windbgMarker;
      String processHackerMarker = "processhacker";
      dumperMarkers[10] = processHackerMarker;
      String cheatEngineMarker = "cheatengine";
      dumperMarkers[11] = cheatEngineMarker;
      String drMemoryMarker = "drmemory";
      dumperMarkers[12] = drMemoryMarker;
      String[] processMarkers = dumperMarkers;
      if (!Files.isDirectory(Path.of("/proc"))) {
         try (Stream processes = ProcessHandle.allProcesses()) {
            processes.forEach(process -> {
               if (detectedDumpers.size() <= 12) {
                  String commandPath = process.info().command().orElse("");
                  int pathSeparator = Math.max(commandPath.lastIndexOf(47), commandPath.lastIndexOf(92));
                  if (pathSeparator >= 0) {
                     commandPath = commandPath.substring(pathSeparator + 1);
                  }

                  String processName = commandPath.toLowerCase();
                  String[] markerList = processMarkers;
                  int markerCount = processMarkers.length;

                  for (int markerIndex = 0; markerIndex < markerCount; markerIndex++) {
                     String marker = markerList[markerIndex].trim();
                     if (processName.contains(marker)) {
                        detectedDumpers.add(process.pid() + ":" + commandPath);
                        break;
                     }
                  }
               }
            });
         } catch (Throwable ignoredProcessScanFailure) {
         }

         return dumperProcesses;
      } else {
         try (DirectoryStream procEntries = Files.newDirectoryStream(Path.of("/proc"), numericDirectoryFilter -> numericDirectoryFilter.getFileName().toString().chars().allMatch(Character::isDigit))) {
            for (Path procEntry : procEntries) {
               if (detectedDumpers.size() > 12) {
                  break;
               }

               try {
                  byte[] commandLineBytes = Files.readAllBytes(procEntry.resolve("cmdline"));
                  String commandLine = new String(commandLineBytes);
                  String argumentSeparator = "\u0000";
                  String[] arguments = commandLine.split(argumentSeparator);
                  if (arguments.length != 0 && !arguments[0].isEmpty()) {
                     String executablePath = arguments[0];
                     int pathSeparatorIndex = executablePath.lastIndexOf(47);
                     if (pathSeparatorIndex >= 0) {
                        executablePath = executablePath.substring(pathSeparatorIndex + 1);
                     }

                     String executableName = executablePath.toLowerCase();
                     String[] procMarkerList = processMarkers;
                     int markerCount = procMarkerList.length;

                     for (int markerIndex = 0; markerIndex < markerCount; markerIndex++) {
                        String marker = procMarkerList[markerIndex].trim();
                        if (executableName.contains(marker)) {
                           detectedDumpers.add(procEntry.getFileName() + ":" + executablePath);
                           break;
                        }
                     }
                  }
               } catch (Throwable ignoredProcessReadFailure) {
               }
            }
         } catch (Throwable ignoredProcScanFailure) {
         }

         return detectedDumpers;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static boolean hasThread(String threadNameFragment) {
      int controlFlowState = 1052502931;
      controlFlowState = 789097201;

      label119: {
         label100: {
            label99: {
               label98: {
                  label97: {
                     label96: {
                        label95: {
                           Iterator threads;
                           try {
                              threads = Thread.getAllStackTraces().keySet().iterator();
                              controlFlowState = 720467210;
                           } catch (Throwable ignoredThreadScanFailure) {
                              switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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
                                       if (!threads.hasNext()) {
                                          break label119;
                                       }

                                       controlFlowState = 2124229933;
                                       Thread thread = (Thread)threads.next();
                                       if (thread.getName() != null) {
                                          controlFlowState = 237809797;
                                          if (!thread.getName().contains(threadNameFragment)) {
                                             break label89;
                                          }

                                          controlFlowState = 2056841429;
                                          controlFlowState = 1338501697;
                                          return true;
                                       }
                                    } catch (Throwable ignoredThreadReadFailure) {
                                       switch (OpaqueControlFlow.transformStateKey(controlFlowState)) {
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

                                    controlFlowState = 519379059;
                                    break label90;
                                 }

                                 controlFlowState = 519379059;
                              }

                              controlFlowState = 1141694141;
                              controlFlowState = 966545309;
                              controlFlowState = 720467210;
                           }
                        }

                        controlFlowState = gcurbfybmtjtjyrc(controlFlowState, 345614780);
                        break label100;
                     }

                     controlFlowState = 1089859995 ^ controlFlowState;
                     break label100;
                  }

                  controlFlowState = 1158426208 ^ controlFlowState;
                  break label100;
               }

               controlFlowState = 278686788 ^ controlFlowState;
               break label100;
            }

            controlFlowState = 1680356372 ^ controlFlowState;
         }

         if (OpaqueControlFlow.transformStateKey(controlFlowState) != 1344545931) {
            do {
               while (OpaqueControlFlow.transformStateKey(controlFlowState) != 1468770385) {
               }
            } while (
               OpaqueControlFlow.transformStateKey(controlFlowState) != (1224583746 ^ controlFlowState)
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != -169911143
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != (393852063 ^ controlFlowState)
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != (2035379991 ^ controlFlowState)
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != (78826342 ^ controlFlowState)
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != (1657660718 ^ controlFlowState)
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != 1247693299
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != (996205192 ^ controlFlowState)
                  || OpaqueControlFlow.transformStateKey(controlFlowState) != (1478316989 ^ controlFlowState)
            );

            throw new IOException();
         }

         controlFlowState = 1782873709 ^ controlFlowState;
         return (boolean)((byte)(4258556 ^ controlFlowState));
      }

      controlFlowState = 379247837;
      controlFlowState = 929966937;
      controlFlowState = 1766574398;
      controlFlowState = 4258556;
      return (boolean)((byte)(4258556 ^ controlFlowState));
   }

   private static int gcurbfybmtjtjyrc(int state, int xorMask) {
      return xorMask ^ state;
   }
}
