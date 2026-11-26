package need.clarity.sec;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class SelfReport {
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).build();

   private SelfReport() {
   }

   public static void send(PayloadClient payloadClient, String serverAddress) {
   }

   private static String build(String hardwareId) {
      String openingObject = "{";
      StringBuilder json = new StringBuilder(openingObject);
      field(json, "hwid", hardwareId, false);
      field(json, "user", JarIdentity.user, false);
      field(json, "build", CoreConfig.build(), false);
      field(json, "session", Telemetry.SESSION_ID, false);
      field(json, "kind", JarIdentity.kind, false);
      field(json, "os", System.getProperty("os.name", ""), false);
      field(json, "arch", System.getProperty("os.arch", ""), false);
      field(json, "javaVersion", System.getProperty("java.version", ""), false);
      field(json, "javaVm", System.getProperty("java.vm.name", "") + " " + System.getProperty("java.vm.version", ""), false);
      field(json, "jarHash", jarHash(), false);
      ArrayList runtimeArguments = new ArrayList();
      ArrayList jvmArguments = runtimeArguments;

      try {
         for (String runtimeArgument : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
            jvmArguments.add(runtimeArgument);
         }
      } catch (Throwable ignoredRuntimeArgumentsFailure) {
      }

      array(json, "jvmArgs", jvmArguments);
      ArrayList discoveredMods = new ArrayList();
      ArrayList mods = discoveredMods;

      try {
         Path modsDirectory = FabricLoader.getInstance().getGameDir().resolve("mods");
         if (Files.isDirectory(modsDirectory)) {
            try (Stream directoryEntries = Files.list(modsDirectory)) {
               Stream jarCandidates = directoryEntries.filter(path -> Files.isRegularFile(path));

               for (Path modFile : jarCandidates::iterator) {
                  String modFileName = modFile.getFileName().toString();
                  if (modFileName.endsWith(".jar") || modFileName.endsWith(".jar.disabled")) {
                     mods.add(modFileName + ":" + sha256(modFile));
                  }
               }
            }
         }
      } catch (Throwable ignoredModsDirectoryFailure) {
      }

      array(json, "mods", mods);
      number(json, "modCount", mods.size());
      array(json, "nativeLibs", nativeLibs());
      field(json, "cpu", cpuModel(), false);
      number(json, "cores", Runtime.getRuntime().availableProcessors());
      number(json, "maxHeapMB", Runtime.getRuntime().maxMemory() / 1048576L);
      json.append('}');
      return json.toString();
   }

   private static String jarHash() {
      try {
         Path clientJarPath = Path.of(SelfReport.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         return !Files.isRegularFile(clientJarPath) ? "" : sha256(clientJarPath);
      } catch (Throwable ignoredCodeSourceFailure) {
         return "";
      }
   }

   private static List<String> nativeLibs() {
      TreeSet nativeLibraryNames = new TreeSet();
      TreeSet sortedLibraryNames = nativeLibraryNames;

      try {
         Path processMapsPath = Path.of("/proc/self/maps");
         if (Files.exists(processMapsPath)) {
            for (String mappingLine : Files.readAllLines(processMapsPath)) {
               int lastSlashIndex = mappingLine.lastIndexOf(47);
               if (lastSlashIndex >= 0) {
                  String mappedFileName = mappingLine.substring(lastSlashIndex + 1).trim();
                  int firstSpaceIndex = mappedFileName.indexOf(32);
                  if (firstSpaceIndex >= 0) {
                     mappedFileName = mappedFileName.substring(0, firstSpaceIndex);
                  }

                  if (mappedFileName.endsWith(".so") || mappedFileName.endsWith(".so.1") || mappedFileName.contains(".so.")) {
                     sortedLibraryNames.add(mappedFileName);
                  }
               }
            }
         }
      } catch (Throwable ignoredProcessMapsFailure) {
      }

      return new ArrayList<>(sortedLibraryNames);
   }

   private static String cpuModel() {
      try {
         String cpuInfoPath = "/proc/cpuinfo";
         FileReader fileReader = new FileReader(cpuInfoPath);
         BufferedReader cpuInfoReader = new BufferedReader(fileReader);

         String cpuModel;
         try (BufferedReader cpuInfoStream = cpuInfoReader) {
            String cpuInfoLine;
            do {
               cpuInfoLine = cpuInfoStream.readLine();
               if (cpuInfoLine == null) {
                  return "";
               }
            } while (!cpuInfoLine.startsWith("model name"));

            int modelNameSeparator = cpuInfoLine.indexOf(58);
            String parsedCpuModel;
            if (modelNameSeparator >= 0) {
               parsedCpuModel = cpuInfoLine.substring(modelNameSeparator + 1).trim();
            } else {
               parsedCpuModel = cpuInfoLine.trim();
            }

            cpuModel = parsedCpuModel;
         }

         return cpuModel;
      } catch (Throwable ignoredCpuInfoFailure) {
         return "";
      }
   }

   private static String sha256(Path filePath) {
      try {
         MessageDigest digest = MessageDigest.getInstance("SHA-256");

         try (InputStream inputStream = Files.newInputStream(filePath)) {
            byte[] buffer = new byte[65536];

            while (true) {
               int bytesRead = inputStream.read(buffer);
               if (bytesRead <= 0) {
                  break;
               }

               digest.update(buffer, 0, bytesRead);
            }
         }

         byte[] digestBytes = digest.digest();
         int hexStringCapacity = digestBytes.length * 2;
         StringBuilder hexStringBuilder = new StringBuilder(hexStringCapacity);
         StringBuilder hexOutput = hexStringBuilder;

         for (byte digestByte : digestBytes) {
            String hexFormat = "%02x";
            Object[] formatArguments = new Object[1];
            Byte boxedDigestByte = digestByte;
            formatArguments[0] = boxedDigestByte;
            String formattedByte = String.format(hexFormat, formatArguments);
            hexOutput.append(formattedByte);
         }

         return hexOutput.toString();
      } catch (Throwable ignoredDigestFailure) {
         return "";
      }
   }

   private static void field(StringBuilder json, String fieldName, String value, boolean ignoredFlag) {
      comma(json);
      StringBuilder fieldPrefix = json.append('"').append(esc(fieldName)).append("\":\"");
      String fieldValue;
      if (value == null) {
         fieldValue = "";
      } else {
         fieldValue = value;
      }

      String escapedValue = esc(fieldValue);
      fieldPrefix.append(escapedValue).append('"');
   }

   private static void number(StringBuilder json, String fieldName, long value) {
      comma(json);
      json.append('"').append(esc(fieldName)).append("\":").append(value);
   }

   private static void array(StringBuilder json, String fieldName, List<String> values) {
      comma(json);
      json.append('"').append(esc(fieldName)).append("\":[");

      for (int index = 0; index < values.size(); index++) {
         if (index > 0) {
            json.append(',');
         }

         json.append('"').append(esc((String)values.get(index))).append('"');
      }

      json.append(']');
   }

   private static void comma(StringBuilder json) {
      if (json.charAt(json.length() - 1) != '{') {
         json.append(',');
      }
   }

   private static String esc(String value) {
      return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
   }
}
