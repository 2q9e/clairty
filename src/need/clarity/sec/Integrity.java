package need.clarity.sec;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class Integrity {
   public static Map<String, Object> scan() {
      return Map.of();
   }

   public static void reportStartup() {
   }

   private static String tracerPid() {
      try (BufferedReader statusReader = new BufferedReader(new FileReader("/proc/self/status"))) {
         String statusLine;
         while ((statusLine = statusReader.readLine()) != null) {
            if (statusLine.startsWith("TracerPid:")) {
               return statusLine.substring("TracerPid:".length()).trim();
            }
         }
      } catch (Throwable statusReadFailure) {
         return null;
      }

      return null;
   }

   private static List<String> scanInject() {
      ArrayList<String> matches = new ArrayList<>();
      List<String> detectedMatches = matches;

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
         Iterator<String> mapLines = Files.readAllLines(mapsPath).iterator();

         while (mapLines.hasNext()) {
            String mapLine = mapLines.next().toLowerCase();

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
      ArrayList<String> dumperProcesses = new ArrayList<>();
      List<String> detectedDumpers = dumperProcesses;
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
         try (Stream<ProcessHandle> processes = ProcessHandle.allProcesses()) {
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
         try (DirectoryStream<Path> procEntries = Files.newDirectoryStream(Path.of("/proc"), numericDirectoryFilter -> numericDirectoryFilter.getFileName().toString().chars().allMatch(Character::isDigit))) {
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

   private static boolean hasThread(String threadNameFragment) {
      try {
         for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (thread.getName() != null && thread.getName().contains(threadNameFragment)) {
               return true;
            }
         }
      } catch (Throwable ignoredThreadScanFailure) {
      }

      return false;
   }
}
