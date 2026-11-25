package need.clarity.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.BufferedReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import need.clarity.clickgui.GuiData;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.server.ClarityServer;
import net.fabricmc.loader.api.FabricLoader;
import need.clarity.util.OpaqueControlFlow;

public class ClarityConfig {
   private static final Path CONFIG_PATH = FabricLoader.getInstance().getGameDir().resolve("clarity_config.json");
   private static final Gson GSON;
   private static volatile JsonObject current;
   private static volatile String cachedJson = "{}";
   private static final ConcurrentHashMap<String, Boolean> moduleEnabled;
   private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(task -> {
      Thread writerThread = new Thread(task, "clarity-config-writer");
      writerThread.setDaemon(true);
      return writerThread;
   });
   private static volatile ScheduledFuture<?> pendingWrite = null;
   private static final String[] GAME_OWNED;
   private static final Map<String, Map<String, Object>> recentLayout;
   private static volatile long recentLayoutAt = 0L;
   private static final long LAYOUT_PROTECT_MS = 2000L;

   public static void load() {
      if (!Files.exists(CONFIG_PATH)) {
         return;
      }

      try (BufferedReader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
         JsonElement parsed = JsonParser.parseReader(reader);
         if (parsed != null && parsed.isJsonObject()) {
            JsonObject loaded = parsed.getAsJsonObject();
            String originalJson = GSON.toJson(loaded);
            LegacyConfigMigration.migrateChinaHat(loaded, true);
            ConfigSchema.normalizeRoot(loaded);
            current = loaded;
            rebuildLiveState();
            cachedJson = GSON.toJson(current);
            if (!cachedJson.equals(originalJson)) {
               scheduleWrite();
            }
         }
      } catch (Exception ignored) {
      }
   }

   private static void rebuildLiveState() {
      moduleEnabled.clear();

      for (Entry<String, JsonElement> moduleEntry : current.entrySet()) {
         String moduleName = moduleEntry.getKey();
         if (!moduleName.startsWith("__")) {
            JsonElement moduleConfig = moduleEntry.getValue();
            if (moduleConfig.isJsonObject()) {
               Boolean configuredEnabled = ConfigSchema.bool(moduleConfig.getAsJsonObject().get("enabled"));
               boolean enabled = configuredEnabled != null ? configuredEnabled : ConfigSchema.defaultEnabled(moduleName);
               moduleEnabled.put(moduleName, enabled);
            }
         }
      }
   }

   public static JsonObject getCurrent() {
      return current;
   }

   public static String getCurrentJson() {
      return cachedJson;
   }

   public static synchronized void update(String json) {
      try {
         JsonElement parsedConfig = JsonParser.parseString(json);
         if (!parsedConfig.isJsonObject()) {
            return;
         }

         JsonObject updatedConfig = parsedConfig.getAsJsonObject();
         JsonObject previousConfig = current;

         for (Entry<String, JsonElement> moduleEntry : previousConfig.entrySet()) {
            String moduleName = moduleEntry.getKey();
            if (!moduleName.startsWith("__") && !updatedConfig.has(moduleName)) {
               updatedConfig.add(moduleName, moduleEntry.getValue().deepCopy());
            }
         }

         for (String gameOwnedKey : GAME_OWNED) {
            if (!updatedConfig.has(gameOwnedKey) && previousConfig.has(gameOwnedKey)) {
               updatedConfig.add(gameOwnedKey, previousConfig.get(gameOwnedKey).deepCopy());
            }
         }

         LegacyConfigMigration.migrateChinaHat(updatedConfig, true);
         ConfigSchema.normalizeRoot(updatedConfig);
         current = updatedConfig;
         reapplyRecentLayout(current);
         rebuildLiveState();
         cachedJson = GSON.toJson(current);
         scheduleWrite();

         try {
            ModuleRegistry.syncFromConfig();
         } catch (Throwable ignored) {
         }

         guiModeMayHaveChanged();
      } catch (Exception ignored) {
      }
   }

   public static synchronized void mutate(Consumer<JsonObject> mutation) {
      try {
         mutation.accept(current);
         current.addProperty("__rev", System.currentTimeMillis());
         rebuildLiveState();
         cachedJson = GSON.toJson(current);
         scheduleWrite();
      } catch (Exception ignored) {
      }

      guiModeMayHaveChanged();
   }

   private static void guiModeMayHaveChanged() {
      try {
         ClarityServer.syncWithConfig();
      } catch (Throwable ignored) {
      }
   }

   public static boolean isEnabled(String moduleName) {
      Boolean configuredEnabled = moduleEnabled.get(moduleName);
      return configuredEnabled != null ? configuredEnabled : ConfigSchema.defaultEnabled(moduleName);
   }

   public static boolean webGuiActive() {
      return "Web".equals(getSetting("Click GUI", "GUI"));
   }

   public static void setModuleEnabled(String moduleName, boolean enabled) {
      moduleEnabled.put(moduleName, enabled);
      JsonElement moduleElement = current.get(moduleName);
      JsonObject moduleConfig;
      if (moduleElement != null && moduleElement.isJsonObject()) {
         moduleConfig = moduleElement.getAsJsonObject();
      } else {
         moduleConfig = ConfigSchema.defaultModule(moduleName);
         current.add(moduleName, moduleConfig);
      }

      moduleConfig.addProperty("enabled", enabled);
      cachedJson = GSON.toJson(current);
      scheduleWrite();
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static int valuesHash(String moduleName) {
      int controlState = 2133019628;
      controlState = 180285566;

      JsonElement moduleElement;
      label131: {
         label132: {
            label133: {
               label93: {
                  label92: {
                     try {
                        moduleElement = current.get(moduleName);
                        if (moduleElement != null) {
                           controlState = 1161065547;
                           if (moduleElement.isJsonObject()) {
                              break label131;
                           }

                           controlState = 1350296811;
                           break label92;
                        }
                     } catch (Exception moduleLookupFailure) {
                        switch (OpaqueControlFlow.transformStateKey(controlState)) {
                           case -2082527398:
                              break label132;
                           case 698589786:
                              break label133;
                           case 1442284528:
                              break label93;
                           default:
                              throw new RuntimeException("Error in hash");
                        }
                     }

                     controlState = 1350296811;
                  }

                  try {
                     controlState = 1380596005;
                     return 0;
                  } catch (Exception missingModuleReturnFailure) {
                     switch (OpaqueControlFlow.transformStateKey(controlState)) {
                        case -2082527398:
                           break label132;
                        case 698589786:
                           break label133;
                        case 1442284528:
                           break;
                        default:
                           throw new RuntimeException("Error in hash");
                     }
                  }
               }

               controlState = jdgaofisenufcjqh(controlState, 631634152);
               return (byte)(790300822 ^ controlState);
            }

            controlState = jdgaofisenufcjqh(controlState, 1781497053);
            return (byte)(790300822 ^ controlState);
         }

         controlState = 2137058429 ^ controlState;
         return (byte)(790300822 ^ controlState);
      }

      controlState = 2037304478;

      label134: {
         label135: {
            int valuesHash;
            label136: {
               label104: {
                  JsonElement valuesElement;
                  try {
                     valuesElement = moduleElement.getAsJsonObject().get("values");
                     if (valuesElement == null) {
                        controlState = 1544033237;
                        valuesHash = 0;
                        break label136;
                     }
                  } catch (Exception valuesLookupFailure) {
                     switch (OpaqueControlFlow.transformStateKey(controlState)) {
                        case -881433357:
                           break label134;
                        case -532635990:
                           break label135;
                        case 992744371:
                           break label104;
                        default:
                           throw new RuntimeException("Error in hash");
                     }
                  }

                  controlState = 1734705782;

                  try {
                     valuesHash = valuesElement.hashCode();
                     controlState = 753318142;
                     return valuesHash;
                  } catch (Exception valuesHashFailure) {
                     switch (OpaqueControlFlow.transformStateKey(controlState)) {
                        case -881433357:
                           break label134;
                        case -532635990:
                           break label135;
                        case 992744371:
                           break;
                        default:
                        throw new RuntimeException("Error in hash");
                     }
                  }
               }

               controlState = 1216252640 ^ controlState;
               return (byte)(790300822 ^ controlState);
            }

            controlState = 1926358602;
            controlState = 1986565690;
            controlState = 753318142;
            return valuesHash;
         }

         controlState = 1930632003 ^ controlState;
         return (byte)(790300822 ^ controlState);
      }

      controlState = jdgaofisenufcjqh(controlState, 1450558472);
      return (byte)(790300822 ^ controlState);
   }

   public static Object getSetting(String moduleName, String settingName) {
      try {
         JsonElement moduleElement = current.get(moduleName);
         if (moduleElement != null && moduleElement.isJsonObject()) {
            JsonElement valuesElement = moduleElement.getAsJsonObject().get("values");
            if (valuesElement != null && valuesElement.isJsonObject()) {
               JsonElement settingElement = valuesElement.getAsJsonObject().get(settingName);
               if (settingElement != null && !settingElement.isJsonNull()) {
                  JsonPrimitive settingPrimitive = settingElement.getAsJsonPrimitive();
                  if (settingPrimitive.isBoolean()) {
                     return settingPrimitive.getAsBoolean();
                  } else {
                     return settingPrimitive.isNumber() ? settingPrimitive.getAsDouble() : settingPrimitive.getAsString();
                  }
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } catch (Exception ignored) {
         return null;
      }
   }

   public static String getString(String moduleName, String settingName, String defaultValue) {
      try {
         JsonElement settingElement = current.getAsJsonObject(moduleName).getAsJsonObject("values").get(settingName);
         if (settingElement != null && settingElement.isJsonPrimitive()) {
            return settingElement.getAsString();
         }

         return defaultValue;
      } catch (Exception ignored) {
         return defaultValue;
      }
   }

   public static void putSetting(String moduleName, String settingName, Object value) {
      try {
         JsonElement moduleElement = current.get(moduleName);
         JsonObject moduleConfig;
         if (moduleElement != null && moduleElement.isJsonObject()) {
            moduleConfig = moduleElement.getAsJsonObject();
         } else {
            moduleConfig = ConfigSchema.defaultModule(moduleName);
            current.add(moduleName, moduleConfig);
         }

         JsonElement valuesElement = moduleConfig.get("values");
         JsonObject valuesObject;
         if (valuesElement != null && valuesElement.isJsonObject()) {
            valuesObject = valuesElement.getAsJsonObject();
         } else {
            valuesObject = new JsonObject();
            moduleConfig.add("values", valuesObject);
         }

         if (value instanceof Boolean booleanValue) {
            valuesObject.addProperty(settingName, booleanValue);
         } else if (value instanceof Number numberValue) {
            valuesObject.addProperty(settingName, numberValue);
         } else {
            valuesObject.addProperty(settingName, value.toString());
         }

         cachedJson = GSON.toJson(current);
         scheduleWrite();
      } catch (Exception ignored) {
      }
   }

   public static void putSettings(String moduleName, Map<String, Object> settings, boolean rememberLayout) {
      if (settings != null && !settings.isEmpty()) {
         try {
            writeValues(current, moduleName, settings);
            if (rememberLayout) {
               synchronized (recentLayout) {
                  recentLayout.computeIfAbsent(moduleName, ignoredModule -> new HashMap<>()).putAll(settings);
                  recentLayoutAt = System.currentTimeMillis();
               }
            }

            cachedJson = GSON.toJson(current);
            scheduleWrite();
         } catch (Exception ignored) {
         }
      }
   }

   private static void writeValues(JsonObject config, String moduleName, Map<String, Object> settings) {
      JsonElement moduleElement = config.get(moduleName);
      JsonObject moduleConfig;
      if (moduleElement != null && moduleElement.isJsonObject()) {
         moduleConfig = moduleElement.getAsJsonObject();
      } else {
         moduleConfig = ConfigSchema.defaultModule(moduleName);
         config.add(moduleName, moduleConfig);
      }

      JsonElement valuesElement = moduleConfig.get("values");
      JsonObject valuesObject;
      if (valuesElement != null && valuesElement.isJsonObject()) {
         valuesObject = valuesElement.getAsJsonObject();
      } else {
         valuesObject = new JsonObject();
         moduleConfig.add("values", valuesObject);
      }

      for (Entry<String, Object> settingEntry : settings.entrySet()) {
         Object value = settingEntry.getValue();
         if (value != null) {
            if (value instanceof Boolean booleanValue) {
               valuesObject.addProperty(settingEntry.getKey(), booleanValue);
            } else if (value instanceof Number numberValue) {
               valuesObject.addProperty(settingEntry.getKey(), numberValue);
            } else {
               valuesObject.addProperty(settingEntry.getKey(), value.toString());
            }
         }
      }
   }

   private static void reapplyRecentLayout(JsonObject config) {
      synchronized (recentLayout) {
         if (!recentLayout.isEmpty()) {
            if (System.currentTimeMillis() - recentLayoutAt > 2000L) {
               recentLayout.clear();
            } else {
               for (Entry<String, Map<String, Object>> layoutEntry : recentLayout.entrySet()) {
                  writeValues(config, layoutEntry.getKey(), layoutEntry.getValue());
               }
            }
         }
      }
   }

   public static void setActiveProfile(String profileName) {
      try {
         current.addProperty("__activeProfile", profileName == null ? "" : profileName);
         cachedJson = GSON.toJson(current);
         scheduleWrite();
      } catch (Exception ignored) {
      }
   }

   public static void applyProfileSnapshot(JsonObject profileSnapshot) {
      if (profileSnapshot != null) {
         try {
            JsonObject normalizedSnapshot = profileSnapshot.deepCopy();
            LegacyConfigMigration.migrateChinaHat(normalizedSnapshot, false);
            ConfigSchema.normalizeSnapshot(normalizedSnapshot);
            String[] customAssetKeys = new String[2];
            String customCapesKey = "__customCapes";
            customAssetKeys[0] = customCapesKey;
            String customSkinsKey = "__customSkins";
            customAssetKeys[1] = customSkinsKey;

            for (String customAssetKey : customAssetKeys) {
               JsonElement customAssets = normalizedSnapshot.get(customAssetKey);
               if (customAssets != null && customAssets.isJsonArray()) {
                  current.add(customAssetKey, customAssets.deepCopy());
               }
            }

            for (Entry<String, JsonElement> moduleEntry : normalizedSnapshot.entrySet()) {
               String moduleName = moduleEntry.getKey();
               if (moduleName != null && !moduleName.isEmpty() && !moduleName.startsWith("__") && !"Click GUI".equals(moduleName)) {
                  JsonElement snapshotModuleElement = moduleEntry.getValue();
                  if (snapshotModuleElement != null && snapshotModuleElement.isJsonObject()) {
                     JsonObject snapshotModule = snapshotModuleElement.getAsJsonObject();
                     JsonObject mergedModule = new JsonObject();

                     for (Entry<String, JsonElement> settingEntry : snapshotModule.entrySet()) {
                        JsonElement settingValue = settingEntry.getValue();
                        String settingName = settingEntry.getKey();
                        Object copiedSettingValue;
                        if (settingValue == null) {
                           copiedSettingValue = JsonNull.INSTANCE;
                        } else {
                           copiedSettingValue = settingValue.deepCopy();
                        }

                        mergedModule.add(settingName, (JsonElement)copiedSettingValue);
                     }

                     JsonElement currentModuleElement = current.get(moduleName);
                     if (currentModuleElement != null && currentModuleElement.isJsonObject()) {
                        for (Entry<String, JsonElement> currentEntry : currentModuleElement.getAsJsonObject().entrySet()) {
                           if (!mergedModule.has(currentEntry.getKey())) {
                              JsonElement currentValue = currentEntry.getValue();
                              String currentSettingName = currentEntry.getKey();
                              Object copiedCurrentValue;
                              if (currentValue == null) {
                                 copiedCurrentValue = JsonNull.INSTANCE;
                              } else {
                                 copiedCurrentValue = currentValue.deepCopy();
                              }

                              mergedModule.add(currentSettingName, (JsonElement)copiedCurrentValue);
                           }
                        }
                     }

                     JsonElement snapshotEnabled = snapshotModule.get("enabled");
                     if (snapshotEnabled != null && snapshotEnabled.isJsonPrimitive()) {
                        boolean enabled;
                        try {
                           enabled = snapshotEnabled.getAsBoolean();
                        } catch (Exception ignored) {
                           enabled = isEnabled(moduleName);
                        }

                        moduleEnabled.put(moduleName, enabled);
                        mergedModule.addProperty("enabled", enabled);
                     } else if (!mergedModule.has("enabled")) {
                        mergedModule.addProperty("enabled", isEnabled(moduleName));
                     }

                     current.add(moduleName, mergedModule);
                  }
               }
            }

            JsonObject sourceSnapshot = normalizedSnapshot;
            LinkedHashSet<String> moduleNames = new LinkedHashSet<>();

            for (String currentModuleName : current.keySet()) {
               if (!currentModuleName.startsWith("__")) {
                  moduleNames.add(currentModuleName);
               }
            }

            try {
               moduleNames.addAll(GuiData.get().modules.keySet());
            } catch (Throwable ignored) {
            }

            try {
               for (ModuleBase module : ModuleRegistry.all()) {
                  moduleNames.add(module.getName());
               }
            } catch (Throwable ignored) {
            }

            for (String moduleName : moduleNames) {
               if (!"Click GUI".equals(moduleName) && !sourceSnapshot.has(moduleName)) {
                  JsonElement currentModuleElement = current.get(moduleName);
                  JsonObject moduleConfig;
                  if (currentModuleElement != null && currentModuleElement.isJsonObject()) {
                     moduleConfig = currentModuleElement.getAsJsonObject();
                  } else {
                     moduleConfig = ConfigSchema.defaultModule(moduleName);
                  }

                  moduleConfig.addProperty("enabled", false);
                  current.add(moduleName, moduleConfig);
                  moduleEnabled.put(moduleName, false);
               }
            }

            current.addProperty("__rev", System.currentTimeMillis());
            rebuildLiveState();
            cachedJson = GSON.toJson(current);
            scheduleWrite();
         } catch (Exception ignored) {
         }
      }
   }

   public static JsonObject getBlockColors(String moduleName) {
      try {
         JsonElement moduleElement = current.get(moduleName);
         if (moduleElement != null && moduleElement.isJsonObject()) {
            JsonElement blockColors = moduleElement.getAsJsonObject().get("blockColors");
            return blockColors != null && blockColors.isJsonObject() ? blockColors.getAsJsonObject() : new JsonObject();
         } else {
            return new JsonObject();
         }
      } catch (Exception ignored) {
         return new JsonObject();
      }
   }

   public static Map<String, String> getKeybinds() {
      HashMap<String, String> keybinds = new HashMap<>();

      for (Entry<String, JsonElement> moduleEntry : current.entrySet()) {
         String moduleName = moduleEntry.getKey();
         if (!moduleName.startsWith("__")) {
            JsonElement moduleElement = moduleEntry.getValue();
            if (moduleElement.isJsonObject()) {
               JsonElement bindElement = moduleElement.getAsJsonObject().get("bind");
               if (bindElement != null && bindElement.isJsonPrimitive()) {
                  String keybind = bindElement.getAsString();
                  if (keybind != null && !keybind.isEmpty() && !keybind.equals("null")) {
                     keybinds.put(moduleName, keybind);
                  }
               }
            }
         }
      }

      return keybinds;
   }

   private static synchronized void scheduleWrite() {
      if (pendingWrite != null) {
         pendingWrite.cancel(false);
      }

      pendingWrite = SCHEDULER.schedule(ClarityConfig::writeToDisk, 300L, TimeUnit.MILLISECONDS);
   }

   private static void writeToDisk() {
      try {
         String json = GSON.toJson(current);
         Charset charset = StandardCharsets.UTF_8;
         OpenOption[] options = new OpenOption[0];
         Files.writeString(CONFIG_PATH, json, charset, options);
      } catch (Exception ignored) {
      }
   }

   public static void flushSync() {
      if (pendingWrite != null) {
         pendingWrite.cancel(false);
      }

      writeToDisk();
   }

   public static String getCustomCapeUrl(String assetId) {
      return findCustomAsset("__customCapes", assetId);
   }

   public static String getCustomSkinUrl(String assetId) {
      return findCustomAsset("__customSkins", assetId);
   }

   private static String findCustomAsset(String assetListKey, String assetId) {
      try {
         JsonElement assetList = current.get(assetListKey);
         if (assetList == null || !assetList.isJsonArray()) {
            return null;
         }

         for (JsonElement assetElement : assetList.getAsJsonArray()) {
            if (assetElement.isJsonObject()) {
               JsonObject asset = assetElement.getAsJsonObject();
               JsonElement idElement = asset.get("id");
               if (idElement != null && assetId.equals(idElement.getAsString())) {
                  JsonElement urlElement = asset.get("url");
                  if (urlElement != null) {
                     return urlElement.getAsString();
                  } else {
                     return null;
                  }
               }
            }
         }
      } catch (Exception ignored) {
      }

      return null;
   }

   static {
      GSON = new GsonBuilder().setPrettyPrinting().create();
      current = new JsonObject();
      moduleEnabled = new ConcurrentHashMap<>();
      GAME_OWNED = new String[]{"__activeProfile", "__rev"};
      recentLayout = new HashMap<>();
   }

   private static int jdgaofisenufcjqh(int firstValue, int secondValue) {
      return firstValue ^ secondValue;
   }
}
