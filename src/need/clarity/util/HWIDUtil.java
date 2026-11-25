package need.clarity.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Enumeration;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;

public final class HWIDUtil {
   private static final long COMMAND_TIMEOUT_MS = 4_000L;
   private static final Path[] LINUX_MACHINE_ID_PATHS = {
      Path.of("/etc/machine-id"),
      Path.of("/var/lib/dbus/machine-id")
   };

   private HWIDUtil() {
   }

   public static String getHWID() {
      try {
         String operatingSystem = System.getProperty("os.name", "").toLowerCase();
         String platformId;
         if (operatingSystem.contains("win")) {
            platformId = windows();
         } else if (operatingSystem.contains("mac") || operatingSystem.contains("darwin")) {
            platformId = macOS();
         } else {
            platformId = linux();
         }

         if (platformId != null && !platformId.trim().isEmpty()) {
            return sha256(platformId.trim());
         }

         return sha256(macAddresses().trim());
      } catch (Exception exception) {
         return "UNKNOWN";
      }
   }

   private static String windows() {
      String uuid = firstNonBlank(runCommand("wmic", "csproduct", "get", "UUID"), "UUID");
      if (uuid == null) {
         uuid = machineGuid();
      }

      return uuid == null ? null : "WIN-" + uuid;
   }

   private static String machineGuid() {
      String output = runCommand(
         "reg",
         "query",
         "HKEY_LOCAL_MACHINE\\SOFTWARE\\Microsoft\\Cryptography",
         "/v",
         "MachineGuid"
      );
      if (output == null) {
         return null;
      }

      for (String line : output.split("\n")) {
         int valueTypeEnd = line.indexOf("REG_SZ");
         if (valueTypeEnd >= 0) {
            String machineGuid = line.substring(valueTypeEnd + "REG_SZ".length()).trim();
            if (!machineGuid.isEmpty()) {
               return machineGuid;
            }
         }
      }

      return null;
   }

   private static String macOS() {
      String output = runCommand("ioreg", "-d2", "-c", "IOPlatformExpertDevice");
      if (output == null) {
         return null;
      }

      for (String line : output.split("\n")) {
         if (line.contains("IOPlatformUUID")) {
            int assignmentIndex = line.indexOf('=');
            if (assignmentIndex >= 0) {
               int uuidStart = line.indexOf('"', assignmentIndex + 1);
               int uuidEnd = line.lastIndexOf('"');
               if (uuidStart >= 0 && uuidEnd > uuidStart + 1) {
                  String platformUuid = line.substring(uuidStart + 1, uuidEnd);
                  if (!platformUuid.isEmpty()) {
                     return "MAC-" + platformUuid;
                  }
               }
            }
         }
      }

      return null;
   }

   private static String linux() {
      for (Path machineIdPath : LINUX_MACHINE_ID_PATHS) {
         try {
            if (Files.exists(machineIdPath)) {
               for (String line : Files.readAllLines(machineIdPath, StandardCharsets.UTF_8)) {
                  String machineId = line.trim();
                  if (!machineId.isEmpty()) {
                     return "LNX-" + machineId;
                  }
               }
            }
         } catch (IOException ignored) {
         }
      }

      return null;
   }

   private static String firstNonBlank(String output, String header) {
      if (output == null) {
         return null;
      }

      for (String line : output.split("\n")) {
         String trimmedLine = line.trim();
         if (!trimmedLine.isEmpty() && !trimmedLine.equalsIgnoreCase(header)) {
            return trimmedLine;
         }
      }

      return null;
   }

   private static String macAddresses() throws SocketException {
      Set<String> addresses = new TreeSet<>();
      Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
      if (interfaces != null) {
         while (interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();
            if (networkInterface.isLoopback() || networkInterface.isVirtual()) {
               continue;
            }

            byte[] hardwareAddress = networkInterface.getHardwareAddress();
            if (hardwareAddress == null || hardwareAddress.length == 0) {
               continue;
            }

            StringBuilder formattedAddress = new StringBuilder(hardwareAddress.length * 2);
            for (byte octet : hardwareAddress) {
               formattedAddress.append(String.format("%02X", octet & 0xFF));
            }
            addresses.add(formattedAddress.toString());
         }
      }

      StringBuilder combinedAddresses = new StringBuilder("MAC-");
      for (String address : addresses) {
         combinedAddresses.append(address);
      }
      return combinedAddresses.toString();
   }

   private static String runCommand(String... command) {
      Process process = null;
      StringBuilder output = new StringBuilder();
      try {
         process = new ProcessBuilder(command).redirectErrorStream(true).start();
         Process runningProcess = process;
         Thread outputReader = new Thread(() -> readCommandOutput(runningProcess, output), "clarity-hwid-output");
         outputReader.setDaemon(true);
         outputReader.start();

         if (!process.waitFor(COMMAND_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
            process.destroyForcibly();
            return commandOutput(output);
         }

         outputReader.join(500L);
         synchronized (output) {
            return output.toString();
         }
      } catch (IOException exception) {
         return null;
      } catch (InterruptedException exception) {
         Thread.currentThread().interrupt();
         return commandOutput(output);
      } catch (Exception exception) {
         return null;
      } finally {
         if (process != null && process.isAlive()) {
            process.destroyForcibly();
         }
      }
   }

   private static void readCommandOutput(Process process, StringBuilder output) {
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
         String line;
         while ((line = reader.readLine()) != null) {
            synchronized (output) {
               output.append(line).append('\n');
            }
         }
      } catch (IOException ignored) {
      }
   }

   private static String commandOutput(StringBuilder output) {
      synchronized (output) {
         String capturedOutput = output.toString();
         return capturedOutput.isEmpty() ? null : capturedOutput;
      }
   }

   private static String sha256(String value) {
      try {
         byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
         StringBuilder hexadecimalDigest = new StringBuilder(digest.length * 2);
         for (byte valueByte : digest) {
            hexadecimalDigest.append(String.format("%02x", valueByte));
         }
         return hexadecimalDigest.toString();
      } catch (NoSuchAlgorithmException exception) {
         throw new IllegalStateException("SHA-256 is unavailable", exception);
      }
   }
}
