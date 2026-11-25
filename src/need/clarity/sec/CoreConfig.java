package need.clarity.sec;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class CoreConfig {
   private static final Properties FILE;
   private static boolean loaded = false;
   private static String buildOverride = null;
   private static Boolean dev = null;

   private CoreConfig() {
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;

         try {
            Path var2 = FabricLoader.getInstance().getGameDir().resolve("clarity-core.properties");
            if (Files.exists(var2)) {
               try (InputStream var3 = Files.newInputStream(var2)) {
                  FILE.load(var3);
               }
            }
         } catch (Throwable var32) {
         }
      }
   }

   private static String pick(String var0, String var1, String var2) {
      load();
      String var5 = System.getProperty("clarity." + var0);
      if (var5 == null || var5.isBlank()) {
         var5 = System.getenv(var1);
      }

      if (var5 == null || var5.isBlank()) {
         var5 = FILE.getProperty(var0);
      }

      String var22;
      if (var5 != null && !var5.isBlank()) {
         var22 = var5.trim();
      } else {
         var22 = var2;
      }

      return var22;
   }

   public static boolean devMode() {
      if (dev != null) {
         return dev;
      } else {
         boolean var2 = false;

         try {
            var2 = Files.isDirectory(Path.of(CoreConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
         } catch (Throwable var45) {
         }

         if (!var2) {
            String var43 = System.getenv("CLARITY_DEV");
            boolean var34;
            if (!"1".equals(var43) && !"true".equalsIgnoreCase(var43) && !"true".equalsIgnoreCase(System.getProperty("clarity.dev"))) {
               var34 = false;
            } else {
               var34 = true;
            }

            var2 = var34;
         }

         if (!var2) {
            try {
               var2 = Files.exists(FabricLoader.getInstance().getGameDir().resolve(".clarity-dev"));
            } catch (Throwable var44) {
            }
         }

         dev = var2;
         return var2;
      }
   }

   private static String pickLocked(String var0, String var1, String var2) {
      String var6;
      if (devMode()) {
         var6 = pick(var0, var1, var2);
      } else {
         var6 = var2;
      }

      return var6;
   }

   public static String coreUrl() {
      return pickLocked("coreUrl", "CLARITY_CORE_URL", "https://api.clarityclient.pro");
   }

   public static String webhook() {
      return pickLocked("webhook", "CLARITY_WEBHOOK", "");
   }

   public static String build() {
      return buildOverride != null ? buildOverride : pick("build", "CLARITY_BUILD", "dev");
   }

   public static void setBuild(String var0) {
      buildOverride = var0;
   }

   public static boolean telemetryEnabled() {
      boolean var5;
      if (!"false".equalsIgnoreCase(pick("telemetry", "CLARITY_TELEMETRY", "true"))) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static String moduleSource() {
      return pick("modules", "CLARITY_MODULES", "auto");
   }

   public static boolean remoteModules() {
      return "true".equalsIgnoreCase(pick("remoteModules", "CLARITY_REMOTE_MODULES", "false"));
   }

   static {
      Properties var0 = new Properties();
      FILE = var0;
   }
}
