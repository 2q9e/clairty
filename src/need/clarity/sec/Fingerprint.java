package need.clarity.sec;

import java.io.BufferedReader;
import java.io.FileReader;
import java.net.NetworkInterface;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TimeZone;
import java.util.TreeSet;

import need.clarity.util.HWIDUtil;

public final class Fingerprint {
   private static volatile Map<String, Object> CACHED;

   public static Map<String, Object> collectRaw() {
      Map<String, Object> signals = stableSignals();
      put(signals, "hwid", HWIDUtil.getHWID());
      return signals;
   }

   public static Map<String, Object> cachedRaw() {
      Map<String, Object> cachedSignals = CACHED;
      if (cachedSignals == null) {
         cachedSignals = collectRaw();
         CACHED = cachedSignals;
      }

      return cachedSignals;
   }

   public static Map<String, Object> collect(String hardwareId) {
      LinkedHashMap<String, Object> collectedSignals = new LinkedHashMap<>();
      put(collectedSignals, "hwid", hardwareId);

      for (Entry<String, Object> signalEntry : stableSignals().entrySet()) {
         put(collectedSignals, signalEntry.getKey(), signalEntry.getValue());
      }

      collectedSignals.put("env", volatileSignals());
      collectedSignals.put("fp", hash(canonical(stableSignals())));
      return collectedSignals;
   }

   private static Map<String, Object> stableSignals() {
      LinkedHashMap<String, Object> signals = new LinkedHashMap<>();
      put(signals, "os", sys("os.name"));
      put(signals, "arch", sys("os.arch"));
      signals.put("cores", safeInt(() -> Runtime.getRuntime().availableProcessors()));
      signals.put("memTotalMB", memTotalMB());
      signals.put("macs", macBundle());
      put(signals, "dmiUuid", readFirst("/sys/class/dmi/id/product_uuid"));
      put(signals, "dmiProduct", readFirst("/sys/class/dmi/id/product_name"));
      put(signals, "dmiVendor", readFirst("/sys/class/dmi/id/sys_vendor"));
      put(signals, "boardVendor", readFirst("/sys/class/dmi/id/board_vendor"));
      put(signals, "boardName", readFirst("/sys/class/dmi/id/board_name"));
      put(signals, "cpu", readFirst("/proc/cpuinfo", "model name"));
      signals.put("cpuCount", safeInt(() -> (int)Fingerprint.FilesLines.count("/proc/cpuinfo", "processor")));
      return signals;
   }

   private static Map<String, Object> volatileSignals() {
      LinkedHashMap<String, Object> environmentSignals = new LinkedHashMap<>();
      put(environmentSignals, "java", sys("java.version") + " " + sys("java.vm.name") + " " + sys("java.vm.version"));
      environmentSignals.put("maxHeapMB", safeLong(() -> Runtime.getRuntime().maxMemory() / 1048576L));
      put(environmentSignals, "tz", TimeZone.getDefault().getID());
      put(environmentSignals, "locale", Locale.getDefault().toString());
      put(environmentSignals, "user", sys("user.name"));
      put(environmentSignals, "home", sys("user.home"));
      put(environmentSignals, "cwd", sys("user.dir"));
      put(environmentSignals, "launchers", launcherHints());
      return environmentSignals;
   }

   private static String canonical(Map<String, Object> stableSignals) {
      StringBuilder canonicalText = new StringBuilder();

      for (Entry<String, Object> signalEntry : stableSignals.entrySet()) {
         canonicalText.append(signalEntry.getKey()).append('=').append(signalEntry.getValue()).append(';');
      }

      return canonicalText.toString();
   }

   private static String launcherHints() {
      String[] environmentVariableNames = new String[9];
      String fabricLoaderVariable = "FABRIC_LOADER";
      environmentVariableNames[0] = fabricLoaderVariable;
      String modrinthVariable = "MODRINTH";
      environmentVariableNames[1] = modrinthVariable;
      String curseForgeVariable = "CURSEFORGE";
      environmentVariableNames[2] = curseForgeVariable;
      String prismLauncherVariable = "PRISMLAUNCHER";
      environmentVariableNames[3] = prismLauncherVariable;
      String multiMcHomeVariable = "MULTIMC_HOME";
      environmentVariableNames[4] = multiMcHomeVariable;
      String graphicsBackendVariable = "GDK_BACKEND";
      environmentVariableNames[5] = graphicsBackendVariable;
      String liquidLauncherVariable = "LIQUIDLAUNCHER";
      environmentVariableNames[6] = liquidLauncherVariable;
      String appDataVariable = "APPDATA";
      environmentVariableNames[7] = appDataVariable;
      String xdgDataHomeVariable = "XDG_DATA_HOME";
      environmentVariableNames[8] = xdgDataHomeVariable;
      TreeSet<String> launcherHints = new TreeSet<>();

      for (String environmentVariableName : environmentVariableNames) {
         String environmentVariableValue = System.getenv(environmentVariableName);
         if (environmentVariableValue != null && !environmentVariableValue.isBlank()) {
            launcherHints.add(environmentVariableName);
         }
      }

      return String.join(",", launcherHints);
   }

   private static String macBundle() {
      TreeSet<String> macAddresses = new TreeSet<>();

      try {
         for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            try {
               if (!networkInterface.isLoopback() && !networkInterface.isVirtual() && !networkInterface.isPointToPoint() && !isVirtualName(networkInterface.getName())) {
                  byte[] hardwareAddress = networkInterface.getHardwareAddress();
                  if (hardwareAddress != null && hardwareAddress.length != 0) {
                     StringBuilder macAddress = new StringBuilder();

                     for (byte addressByte : hardwareAddress) {
                        String byteFormat = "%02X";
                        Object[] formatArguments = new Object[1];
                        Byte boxedAddressByte = addressByte;
                        formatArguments[0] = boxedAddressByte;
                        String formattedAddressByte = String.format(byteFormat, formatArguments);
                        macAddress.append(formattedAddressByte);
                     }

                     macAddresses.add(macAddress.toString());
                  }
               }
            } catch (Throwable ignoredInterfaceFailure) {
            }
         }
      } catch (Throwable ignoredInterfaceEnumerationFailure) {
      }

      return String.join("", macAddresses);
   }

   private static boolean isVirtualName(String interfaceName) {
      if (interfaceName == null) {
         return true;
      } else {
         String normalizedInterfaceName = interfaceName.toLowerCase();
         boolean virtualInterfaceName;
         if (!normalizedInterfaceName.startsWith("docker")
            && !normalizedInterfaceName.startsWith("veth")
            && !normalizedInterfaceName.startsWith("br-")
            && !normalizedInterfaceName.startsWith("virbr")
            && !normalizedInterfaceName.startsWith("tun")
            && !normalizedInterfaceName.startsWith("tap")
            && !normalizedInterfaceName.startsWith("wg")
            && !normalizedInterfaceName.startsWith("zt")
            && !normalizedInterfaceName.startsWith("tailscale")
            && !normalizedInterfaceName.startsWith("utun")
            && !normalizedInterfaceName.startsWith("vmnet")
            && !normalizedInterfaceName.startsWith("vboxnet")
            && !normalizedInterfaceName.startsWith("ham")
            && !normalizedInterfaceName.startsWith("dummy")) {
            virtualInterfaceName = false;
         } else {
            virtualInterfaceName = true;
         }

         return virtualInterfaceName;
      }
   }

   private static long memTotalMB() {
      try {
         for (String memoryInfoLine : Fingerprint.FilesLines.read("/proc/meminfo")) {
            if (memoryInfoLine.startsWith("MemTotal:")) {
               String totalMemoryText = memoryInfoLine.replaceAll("[^0-9]", "").trim();
               long totalMemoryMegabytes;
               if (totalMemoryText.isEmpty()) {
                  totalMemoryMegabytes = -1L;
               } else {
                  totalMemoryMegabytes = Long.parseLong(totalMemoryText) / 1024L;
               }

               return totalMemoryMegabytes;
            }
         }
      } catch (Throwable ignoredMemoryReadFailure) {
      }

      return -1L;
   }

   private static String readFirst(String filePath) {
      return readFirst(filePath, null);
   }

   private static String readFirst(String filePath, String requiredLineMarker) {
      try {
         FileReader fileReader = new FileReader(filePath);
         BufferedReader bufferedReader = new BufferedReader(fileReader);

         String matchedValue;
         try (BufferedReader reader = bufferedReader) {
            String line;
            do {
               line = reader.readLine();
               if (line == null) {
                  return "";
               }

               if (requiredLineMarker == null) {
                  return line.trim();
               }
            } while (!line.contains(requiredLineMarker));

            int colonIndex = line.indexOf(58);
            String extractedValue;
            if (colonIndex >= 0) {
               extractedValue = line.substring(colonIndex + 1).trim();
            } else {
               extractedValue = line.trim();
            }

            matchedValue = extractedValue;
         }

         return matchedValue;
      } catch (Throwable ignoredFileReadFailure) {
         return "";
      }
   }

   private static String sys(String propertyName) {
      try {
         return String.valueOf(System.getProperty(propertyName, ""));
      } catch (Throwable ignoredPropertyReadFailure) {
         return "";
      }
   }

   private static void put(Map<String, Object> destination, String key, Object value) {
      Object storedValue;
      if (value == null) {
         storedValue = "";
      } else {
         storedValue = value;
      }

      destination.put(key, storedValue);
   }

   private static int safeInt(Fingerprint.IntSupplier supplier) {
      try {
         return supplier.get();
      } catch (Throwable ignoredSupplierFailure) {
         return -1;
      }
   }

   private static long safeLong(Fingerprint.LongSupplier supplier) {
      try {
         return supplier.get();
      } catch (Throwable ignoredSupplierFailure) {
         return -1L;
      }
   }

   private static String hash(String value) {
      if (value != null && !value.isEmpty()) {
         try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes("UTF-8"));
            StringBuilder hashPrefix = new StringBuilder();

            for (int digestByteIndex = 0; digestByteIndex < 8; digestByteIndex++) {
               Object[] formatArguments = new Object[1];
               Byte digestByte = digest[digestByteIndex];
               formatArguments[0] = digestByte;
               hashPrefix.append(String.format("%02x", formatArguments));
            }

            return hashPrefix.toString();
         } catch (Throwable ignoredHashFailure) {
            return "";
         }
      } else {
         return "";
      }
   }

   static final class FilesLines {
      static long count(String filePath, String searchText) {
         long matchingLineCount = 0L;
         Iterator<String> lineIterator = read(filePath).iterator();

         while (lineIterator.hasNext()) {
            if (lineIterator.next().contains(searchText)) {
               matchingLineCount++;
            }
         }

         return matchingLineCount;
      }

      static List<String> read(String filePath) {
         ArrayList<String> lines = new ArrayList<>();
         List<String> resultLines = lines;

         try {
            FileReader fileReader = new FileReader(filePath);
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            BufferedReader readerToClose = bufferedReader;

            try {
               while (true) {
                  String lineText = readerToClose.readLine();
                  if (lineText == null) {
                     break;
                  }

                  resultLines.add(lineText);
               }
            } catch (Throwable lineReadFailure) {
               try {
                  readerToClose.close();
               } catch (Throwable readerCloseFailure) {
                  lineReadFailure.addSuppressed(readerCloseFailure);
               }

               throw lineReadFailure;
            }

            readerToClose.close();
            return resultLines;
         } catch (Throwable fileReadFailure) {
            return resultLines;
         }
      }
   }

   interface IntSupplier {
      int get();
   }

   interface LongSupplier {
      long get();
   }
}
