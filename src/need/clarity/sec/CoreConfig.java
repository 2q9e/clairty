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
   private static Boolean cachedDevelopmentMode = null;

   private CoreConfig() {
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;

         try {
            Path configPath = FabricLoader.getInstance().getGameDir().resolve("clarity-core.properties");
            if (Files.exists(configPath)) {
               try (InputStream configStream = Files.newInputStream(configPath)) {
                  FILE.load(configStream);
               }
            }
         } catch (Throwable configLoadFailure) {
         }
      }
   }

   private static String pick(String settingKey, String environmentVariable, String defaultValue) {
      load();
      String configuredValue = System.getProperty("clarity." + settingKey);
      if (configuredValue == null || configuredValue.isBlank()) {
         configuredValue = System.getenv(environmentVariable);
      }

      if (configuredValue == null || configuredValue.isBlank()) {
         configuredValue = FILE.getProperty(settingKey);
      }

      String resolvedValue;
      if (configuredValue != null && !configuredValue.isBlank()) {
         resolvedValue = configuredValue.trim();
      } else {
         resolvedValue = defaultValue;
      }

      return resolvedValue;
   }

   public static boolean devMode() {
      if (cachedDevelopmentMode != null) {
         return cachedDevelopmentMode;
      } else {
         boolean developmentMode = false;

         try {
            developmentMode = Files.isDirectory(Path.of(CoreConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
         } catch (Throwable codeSourceCheckFailure) {
         }

         if (!developmentMode) {
            String developmentEnvironmentValue = System.getenv("CLARITY_DEV");
            boolean environmentEnablesDevelopment;
            if (!"1".equals(developmentEnvironmentValue) && !"true".equalsIgnoreCase(developmentEnvironmentValue) && !"true".equalsIgnoreCase(System.getProperty("clarity.dev"))) {
               environmentEnablesDevelopment = false;
            } else {
               environmentEnablesDevelopment = true;
            }

            developmentMode = environmentEnablesDevelopment;
         }

         if (!developmentMode) {
            try {
               developmentMode = Files.exists(FabricLoader.getInstance().getGameDir().resolve(".clarity-dev"));
            } catch (Throwable markerFileCheckFailure) {
            }
         }

         cachedDevelopmentMode = developmentMode;
         return developmentMode;
      }
   }

   private static String pickLocked(String settingKey, String environmentVariable, String defaultValue) {
      String resolvedValue;
      if (devMode()) {
         resolvedValue = pick(settingKey, environmentVariable, defaultValue);
      } else {
         resolvedValue = defaultValue;
      }

      return resolvedValue;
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

   public static void setBuild(String build) {
      buildOverride = build;
   }

   public static boolean telemetryEnabled() {
      boolean enabled;
      if (!"false".equalsIgnoreCase(pick("telemetry", "CLARITY_TELEMETRY", "true"))) {
         enabled = true;
      } else {
         enabled = false;
      }

      return enabled;
   }

   public static String moduleSource() {
      return pick("modules", "CLARITY_MODULES", "auto");
   }

   public static boolean remoteModules() {
      return "true".equalsIgnoreCase(pick("remoteModules", "CLARITY_REMOTE_MODULES", "false"));
   }

   static {
      Properties configFile = new Properties();
      FILE = configFile;
   }
}
