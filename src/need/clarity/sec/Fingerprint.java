package need.clarity.sec;

import java.io.BufferedReader;
import java.io.FileReader;
import java.net.NetworkInterface;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.TreeSet;
import java.util.Map.Entry;
import need.clarity.util.HWIDUtil;

public final class Fingerprint {
   private static volatile Map<String, Object> CACHED;

   public static Map<String, Object> collectRaw() {
      Map var3 = stableSignals();
      put(var3, "hwid", HWIDUtil.getHWID());
      return var3;
   }

   public static Map<String, Object> cachedRaw() {
      Map var1 = CACHED;
      if (var1 == null) {
         var1 = collectRaw();
         CACHED = var1;
      }

      return var1;
   }

   public static Map<String, Object> collect(String var0) {
      LinkedHashMap var1 = new LinkedHashMap();
      LinkedHashMap var3 = var1;
      put(var1, "hwid", var0);

      for (Entry var5 : stableSignals().entrySet()) {
         put(var3, (String)var5.getKey(), var5.getValue());
      }

      var3.put("env", volatileSignals());
      var3.put("fp", hash(canonical(stableSignals())));
      return var3;
   }

   private static Map<String, Object> stableSignals() {
      LinkedHashMap var0 = new LinkedHashMap();
      put(var0, "os", sys("os.name"));
      put(var0, "arch", sys("os.arch"));
      var0.put("cores", safeInt(() -> Runtime.getRuntime().availableProcessors()));
      var0.put("memTotalMB", memTotalMB());
      var0.put("macs", macBundle());
      put(var0, "dmiUuid", readFirst("/sys/class/dmi/id/product_uuid"));
      put(var0, "dmiProduct", readFirst("/sys/class/dmi/id/product_name"));
      put(var0, "dmiVendor", readFirst("/sys/class/dmi/id/sys_vendor"));
      put(var0, "boardVendor", readFirst("/sys/class/dmi/id/board_vendor"));
      put(var0, "boardName", readFirst("/sys/class/dmi/id/board_name"));
      put(var0, "cpu", readFirst("/proc/cpuinfo", "model name"));
      var0.put("cpuCount", safeInt(() -> (int)Fingerprint$FilesLines.count("/proc/cpuinfo", "processor")));
      return var0;
   }

   private static Map<String, Object> volatileSignals() {
      LinkedHashMap var0 = new LinkedHashMap();
      put(var0, "java", sys("java.version") + " " + sys("java.vm.name") + " " + sys("java.vm.version"));
      var0.put("maxHeapMB", safeLong(() -> Runtime.getRuntime().maxMemory() / 1048576L));
      put(var0, "tz", TimeZone.getDefault().getID());
      put(var0, "locale", Locale.getDefault().toString());
      put(var0, "user", sys("user.name"));
      put(var0, "home", sys("user.home"));
      put(var0, "cwd", sys("user.dir"));
      put(var0, "launchers", launcherHints());
      return var0;
   }

   private static String canonical(Map<String, Object> var0) {
      StringBuilder var1 = new StringBuilder();
      StringBuilder var2 = var1;

      for (Entry var4 : var0.entrySet()) {
         var2.append((String)var4.getKey()).append('=').append(var4.getValue()).append(';');
      }

      return var2.toString();
   }

   private static String launcherHints() {
      String[] var10 = new String[9];
      String var2 = "FABRIC_LOADER";
      var10[0] = var2;
      String var40 = "MODRINTH";
      var10[1] = var40;
      String var41 = "CURSEFORGE";
      var10[2] = var41;
      String var42 = "PRISMLAUNCHER";
      var10[3] = var42;
      String var43 = "MULTIMC_HOME";
      var10[4] = var43;
      String var44 = "GDK_BACKEND";
      var10[5] = var44;
      String var45 = "LIQUIDLAUNCHER";
      var10[6] = var45;
      String var46 = "APPDATA";
      var10[7] = var46;
      String var47 = "XDG_DATA_HOME";
      var10[8] = var47;
      TreeSet var11 = new TreeSet();
      TreeSet var4 = var11;

      for (String var8 : var10) {
         String var9 = System.getenv(var8);
         if (var9 != null && !var9.isBlank()) {
            var4.add(var8);
         }
      }

      return String.join(",", var4);
   }

   private static String macBundle() {
      TreeSet var0 = new TreeSet();
      TreeSet var4 = var0;

      try {
         for (NetworkInterface var6 : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            try {
               if (!var6.isLoopback() && !var6.isVirtual() && !var6.isPointToPoint() && !isVirtualName(var6.getName())) {
                  byte[] var7 = var6.getHardwareAddress();
                  if (var7 != null && var7.length != 0) {
                     StringBuilder var38 = new StringBuilder();
                     StringBuilder var8 = var38;

                     for (byte var10000 : var7) {
                        String var54 = "%02X";
                        Object[] var58 = new Object[1];
                        Byte var59 = var10000;
                        var58[0] = var59;
                        String var55 = String.format(var54, var58);
                        var8.append(var55);
                     }

                     var4.add(var8.toString());
                  }
               }
            } catch (Throwable var60) {
            }
         }
      } catch (Throwable var61) {
      }

      return String.join("", var4);
   }

   private static boolean isVirtualName(String var0) {
      if (var0 == null) {
         return true;
      } else {
         String var3 = var0.toLowerCase();
         boolean var35;
         if (!var3.startsWith("docker")
            && !var3.startsWith("veth")
            && !var3.startsWith("br-")
            && !var3.startsWith("virbr")
            && !var3.startsWith("tun")
            && !var3.startsWith("tap")
            && !var3.startsWith("wg")
            && !var3.startsWith("zt")
            && !var3.startsWith("tailscale")
            && !var3.startsWith("utun")
            && !var3.startsWith("vmnet")
            && !var3.startsWith("vboxnet")
            && !var3.startsWith("ham")
            && !var3.startsWith("dummy")) {
            var35 = false;
         } else {
            var35 = true;
         }

         return var35;
      }
   }

   private static long memTotalMB() {
      try {
         for (String var4 : Fingerprint$FilesLines.read("/proc/meminfo")) {
            if (var4.startsWith("MemTotal:")) {
               String var5 = var4.replaceAll("[^0-9]", "").trim();
               long var26;
               if (var5.isEmpty()) {
                  var26 = -1L;
               } else {
                  var26 = Long.parseLong(var5) / 1024L;
               }

               return var26;
            }
         }
      } catch (Throwable var28) {
      }

      return -1L;
   }

   private static String readFirst(String var0) {
      return readFirst(var0, null);
   }

   private static String readFirst(String var0, String var1) {
      try {
         FileReader var3 = new FileReader(var0);
         BufferedReader var2 = new BufferedReader(var3);

         String var8;
         try (BufferedReader var5 = var2) {
            String var10;
            do {
               var10 = var5.readLine();
               if (var10 == null) {
                  return "";
               }

               if (var1 == null) {
                  return var10.trim();
               }
            } while (!var10.contains(var1));

            int var44 = var10.indexOf(58);
            String var34;
            if (var44 >= 0) {
               var34 = var10.substring(var44 + 1).trim();
            } else {
               var34 = var10.trim();
            }

            var8 = var34;
         }

         return var8;
      } catch (Throwable var47) {
         return "";
      }
   }

   private static String sys(String var0) {
      try {
         return String.valueOf(System.getProperty(var0, ""));
      } catch (Throwable var6) {
         return "";
      }
   }

   private static void put(Map<String, Object> var0, String var1, Object var2) {
      Object var7;
      if (var2 == null) {
         var7 = "";
      } else {
         var7 = var2;
      }

      var0.put(var1, var7);
   }

   private static int safeInt(Fingerprint$IntSupplier var0) {
      try {
         return var0.get();
      } catch (Throwable var4) {
         return -1;
      }
   }

   private static long safeLong(Fingerprint$LongSupplier var0) {
      try {
         return var0.get();
      } catch (Throwable var5) {
         return -1L;
      }
   }

   private static String hash(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            byte[] var7 = MessageDigest.getInstance("SHA-256").digest(var0.getBytes("UTF-8"));
            StringBuilder var15 = new StringBuilder();
            StringBuilder var8 = var15;

            for (int var9 = 0; var9 < 8; var9++) {
               Object[] var30 = new Object[1];
               Byte var32 = var7[var9];
               var30[0] = var32;
               var8.append(String.format("%02x", var30));
            }

            return var8.toString();
         } catch (Throwable var33) {
            return "";
         }
      } else {
         return "";
      }
   }
}
