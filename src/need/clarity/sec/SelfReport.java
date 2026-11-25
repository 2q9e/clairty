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

   public static void send(PayloadClient var0, String var1) {
   }

   private static String build(String var0) {
      String var2 = "{";
      StringBuilder var1 = new StringBuilder(var2);
      field(var1, "hwid", var0, false);
      field(var1, "user", JarIdentity.user, false);
      field(var1, "build", CoreConfig.build(), false);
      field(var1, "session", Telemetry.SESSION_ID, false);
      field(var1, "kind", JarIdentity.kind, false);
      field(var1, "os", System.getProperty("os.name", ""), false);
      field(var1, "arch", System.getProperty("os.arch", ""), false);
      field(var1, "javaVersion", System.getProperty("java.version", ""), false);
      field(var1, "javaVm", System.getProperty("java.vm.name", "") + " " + System.getProperty("java.vm.version", ""), false);
      field(var1, "jarHash", jarHash(), false);
      ArrayList var23 = new ArrayList();
      ArrayList var6 = var23;

      try {
         for (String var165 : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
            var6.add(var165);
         }
      } catch (Throwable var171) {
      }

      array(var1, "jvmArgs", var6);
      ArrayList var30 = new ArrayList();
      ArrayList var162 = var30;

      try {
         Path var8 = FabricLoader.getInstance().getGameDir().resolve("mods");
         if (Files.isDirectory(var8)) {
            try (Stream var9 = Files.list(var8)) {
               Stream var39 = var9.filter(var0x -> Files.isRegularFile(var0x));

               for (Path var11 : var39::iterator) {
                  String var12 = var11.getFileName().toString();
                  if (var12.endsWith(".jar") || var12.endsWith(".jar.disabled")) {
                     var162.add(var12 + ":" + sha256(var11));
                  }
               }
            }
         }
      } catch (Throwable var170) {
      }

      array(var1, "mods", var162);
      number(var1, "modCount", var162.size());
      array(var1, "nativeLibs", nativeLibs());
      field(var1, "cpu", cpuModel(), false);
      number(var1, "cores", Runtime.getRuntime().availableProcessors());
      number(var1, "maxHeapMB", Runtime.getRuntime().maxMemory() / 1048576L);
      var1.append('}');
      return var1.toString();
   }

   private static String jarHash() {
      try {
         Path var3 = Path.of(SelfReport.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         return !Files.isRegularFile(var3) ? "" : sha256(var3);
      } catch (Throwable var17) {
         return "";
      }
   }

   private static List<String> nativeLibs() {
      TreeSet var0 = new TreeSet();
      TreeSet var2 = var0;

      try {
         Path var3 = Path.of("/proc/self/maps");
         if (Files.exists(var3)) {
            for (String var5 : Files.readAllLines(var3)) {
               int var6 = var5.lastIndexOf(47);
               if (var6 >= 0) {
                  String var7 = var5.substring(var6 + 1).trim();
                  int var8 = var7.indexOf(32);
                  if (var8 >= 0) {
                     var7 = var7.substring(0, var8);
                  }

                  if (var7.endsWith(".so") || var7.endsWith(".so.1") || var7.contains(".so.")) {
                     var2.add(var7);
                  }
               }
            }
         }
      } catch (Throwable var57) {
      }

      return new ArrayList<>(var2);
   }

   private static String cpuModel() {
      try {
         String var2 = "/proc/cpuinfo";
         FileReader var1 = new FileReader(var2);
         BufferedReader var0 = new BufferedReader(var1);

         String var6;
         try (BufferedReader var3 = var0) {
            String var8;
            do {
               var8 = var3.readLine();
               if (var8 == null) {
                  return "";
               }
            } while (!var8.startsWith("model name"));

            int var5 = var8.indexOf(58);
            String var27;
            if (var5 >= 0) {
               var27 = var8.substring(var5 + 1).trim();
            } else {
               var27 = var8.trim();
            }

            var6 = var27;
         }

         return var6;
      } catch (Throwable var39) {
         return "";
      }
   }

   private static String sha256(Path var0) {
      try {
         MessageDigest var7 = MessageDigest.getInstance("SHA-256");

         try (InputStream var8 = Files.newInputStream(var0)) {
            byte[] var9 = new byte[65536];

            while (true) {
               int var20 = var8.read(var9);
               if (var20 <= 0) {
                  break;
               }

               var7.update(var9, 0, var20);
            }
         }

         byte[] var62 = var7.digest();
         int var55 = var62.length * 2;
         StringBuilder var25 = new StringBuilder(var55);
         StringBuilder var63 = var25;

         for (byte var10000 : var62) {
            String var50 = "%02x";
            Object[] var57 = new Object[1];
            Byte var60 = var10000;
            var57[0] = var60;
            String var51 = String.format(var50, var57);
            var63.append(var51);
         }

         return var63.toString();
      } catch (Throwable var69) {
         return "";
      }
   }

   private static void field(StringBuilder var0, String var1, String var2, boolean var3) {
      comma(var0);
      StringBuilder var9 = var0.append('"').append(esc(var1)).append("\":\"");
      String var18;
      if (var2 == null) {
         var18 = "";
      } else {
         var18 = var2;
      }

      String var16 = esc(var18);
      var9.append(var16).append('"');
   }

   private static void number(StringBuilder var0, String var1, long var2) {
      comma(var0);
      var0.append('"').append(esc(var1)).append("\":").append(var2);
   }

   private static void array(StringBuilder var0, String var1, List<String> var2) {
      comma(var0);
      var0.append('"').append(esc(var1)).append("\":[");

      for (int var6 = 0; var6 < var2.size(); var6++) {
         if (var6 > 0) {
            var0.append(',');
         }

         var0.append('"').append(esc((String)var2.get(var6))).append('"');
      }

      var0.append(']');
   }

   private static void comma(StringBuilder var0) {
      if (var0.charAt(var0.length() - 1) != '{') {
         var0.append(',');
      }
   }

   private static String esc(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
   }
}
