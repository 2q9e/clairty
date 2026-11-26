package need.clarity.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Set;
import java.util.Map.Entry;
import need.clarity.clickgui.GuiData;
import need.clarity.clickgui.GuiData$Module;
import need.clarity.clickgui.GuiData$Setting;
import need.clarity.util.OpaqueControlFlow;

public final class ConfigSchema {
   public static final String GUI_MODULE = "Click GUI";
   static final String[] SNAPSHOT_EXTRAS;
   static final String[] NEVER_IN_SNAPSHOT;

   private ConfigSchema() {
   }

   private static GuiData data() {
      try {
         return GuiData.get();
      } catch (Throwable ignoredGuiLookupFailure) {
         return null;
      }
   }

   public static boolean defaultEnabled(String moduleName) {
      if ("Click GUI".equals(moduleName)) {
         return true;
      } else {
         GuiData guiData = data();
         boolean enabledByDefault;
         if (guiData != null && guiData.defaultOn.contains(moduleName)) {
            enabledByDefault = true;
         } else {
            enabledByDefault = false;
         }

         return enabledByDefault;
      }
   }

   public static JsonObject defaultModule(String moduleName) {
      JsonObject moduleConfig = new JsonObject();
      moduleConfig.addProperty("enabled", defaultEnabled(moduleName));
      JsonObject emptyValues = new JsonObject();
      moduleConfig.add("values", emptyValues);
      moduleConfig.add("bind", JsonNull.INSTANCE);
      moduleConfig.addProperty("bindMode", "toggle");
      return moduleConfig;
   }

   public static void normalizeRoot(JsonObject rootConfig) {
      if (rootConfig != null) {
         normalizeModules(rootConfig);
         JsonElement profilesElement = rootConfig.get("__profiles");
         if (profilesElement != null) {
            if (!profilesElement.isJsonObject()) {
               rootConfig.remove("__profiles");
            } else {
               JsonObject profilesObject = profilesElement.getAsJsonObject();
               Set<String> profileNames = profilesObject.keySet();

               for (String profileName : new ArrayList<>(profileNames)) {
                  JsonElement profileElement = profilesObject.get(profileName);
                  if (!profileName.isBlank() && profileElement != null && profileElement.isJsonObject()) {
                     normalizeSnapshot(profileElement.getAsJsonObject());
                  } else {
                     profilesObject.remove(profileName);
                  }
               }
            }
         }

         JsonElement bindsElement = rootConfig.get("__binds");
         if (bindsElement != null) {
            if (!bindsElement.isJsonArray()) {
               rootConfig.remove("__binds");
            } else {
               JsonArray normalizedBindArray = new JsonArray();
               JsonArray bindEntries = normalizedBindArray;

               for (JsonElement bindEntry : bindsElement.getAsJsonArray()) {
                  if (bindEntry.isJsonObject()) {
                     JsonObject bindEntryObject = bindEntry.getAsJsonObject();
                     String bindEntryName = str(bindEntryObject.get("name"));
                     if (bindEntryName != null && !bindEntryName.isBlank()) {
                        if (!(bindEntryObject.get("binds") instanceof JsonObject)) {
                           JsonObject emptyBindObject = new JsonObject();
                           bindEntryObject.add("binds", emptyBindObject);
                        }

                        bindEntries.add(bindEntryObject);
                     }
                  }
               }

               rootConfig.add("__binds", bindEntries);
            }
         }

         JsonElement serverProfilesElement = rootConfig.get("__serverProfiles");
         if (serverProfilesElement != null) {
            if (!serverProfilesElement.isJsonObject()) {
               rootConfig.remove("__serverProfiles");
            } else {
               JsonObject serverProfilesObject = serverProfilesElement.getAsJsonObject();
               Set<String> serverNames = serverProfilesObject.keySet();

               for (String serverName : new ArrayList<>(serverNames)) {
                  if (str(serverProfilesObject.get(serverName)) == null) {
                     serverProfilesObject.remove(serverName);
                  }
               }
            }
         }
      }
   }

   public static void normalizeSnapshot(JsonObject snapshot) {
      if (snapshot != null) {
         for (String reservedKey : NEVER_IN_SNAPSHOT) {
            snapshot.remove(reservedKey);
         }

         normalizeModules(snapshot);
      }
   }

   public static void normalizeModules(JsonObject config) {
      Set<String> moduleNames = config.keySet();

      for (String moduleName : new ArrayList<>(moduleNames)) {
         if (!moduleName.startsWith("__")) {
            if (moduleName.isBlank()) {
               config.remove(moduleName);
            } else {
               config.add(moduleName, normalizeModule(moduleName, config.get(moduleName)));
            }
         }
      }
   }

   public static JsonObject normalizeModule(String moduleName, JsonElement moduleElement) {
      JsonObject moduleConfig;
      if (moduleElement != null && moduleElement.isJsonObject()) {
         moduleConfig = moduleElement.getAsJsonObject();
      } else {
         JsonObject newModuleConfig = new JsonObject();
         moduleConfig = newModuleConfig;
         Boolean legacyEnabledValue = bool(moduleElement);
         if (legacyEnabledValue != null) {
            newModuleConfig.addProperty("enabled", legacyEnabledValue);
         }
      }

      Boolean configuredEnabled = bool(moduleConfig.get("enabled"));
      String enabledKey = "enabled";
      boolean enabled;
      if (configuredEnabled != null) {
         enabled = configuredEnabled;
      } else {
         enabled = defaultEnabled(moduleName);
      }

      Boolean enabledValue = enabled;
      moduleConfig.addProperty(enabledKey, enabledValue);
      JsonElement valuesElement = moduleConfig.get("values");
      JsonObject valuesObject;
      if (valuesElement != null && valuesElement.isJsonObject()) {
         valuesObject = valuesElement.getAsJsonObject();
      } else {
         valuesObject = new JsonObject();
      }

      coerceValues(moduleName, valuesObject);
      moduleConfig.add("values", valuesObject);
      String bind = str(moduleConfig.get("bind"));
      if (bind != null && !bind.isBlank() && !"null".equals(bind)) {
         moduleConfig.addProperty("bind", bind);
      } else {
         moduleConfig.add("bind", JsonNull.INSTANCE);
      }

      String requestedBindMode = str(moduleConfig.get("bindMode"));
      String bindModeKey = "bindMode";
      String holdBindMode = "hold";
      String storedBindMode = requestedBindMode;
      String normalizedBindMode;
      if (holdBindMode.equals(storedBindMode)) {
         normalizedBindMode = "hold";
      } else {
         normalizedBindMode = "toggle";
      }

      moduleConfig.addProperty(bindModeKey, normalizedBindMode);
      return moduleConfig;
   }

   private static void coerceValues(String moduleName, JsonObject valuesObject) {
      GuiData guiData = data();
      GuiData$Module moduleSettings;
      if (guiData == null) {
         moduleSettings = null;
      } else {
         moduleSettings = guiData.modules.get(moduleName);
      }

      HashMap settingsMap = new HashMap();
      HashMap settingTypesByName = settingsMap;
      if (moduleSettings != null) {
         for (GuiData$Setting setting : moduleSettings.settings) {
            settingTypesByName.put(setting.name, setting.type);
         }
      }

      Set<String> settingNames = valuesObject.keySet();

      for (String settingName : new ArrayList<>(settingNames)) {
         JsonElement settingValue = valuesObject.get(settingName);
         if (settingValue != null && !settingValue.isJsonNull()) {
            String settingType = (String)settingTypesByName.get(settingName);
            if (settingType != null) {
               byte settingKind = -1;
               int switchKey = settingType.hashCode() ^ 1732918558;
               switch (OpaqueControlFlow.transformSwitchKey(switchKey)) {
                  case 41840016:
                     if (settingType.equals("select")) {
                        settingKind = 2;
                     }
                     break;
                  case 208161085:
                     if (settingType.equals("range")) {
                        settingKind = 0;
                     }
                     break;
                  case 262500419:
                     if (settingType.equals("check")) {
                        settingKind = 1;
                     }
               }

               switchKey = settingKind ^ 1212206984;
               switch (OpaqueControlFlow.transformSwitchKey(switchKey)) {
                  case 201185879:
                     if (!settingValue.isJsonPrimitive()) {
                        valuesObject.remove(settingName);
                     } else {
                        JsonPrimitive primitiveValue = settingValue.getAsJsonPrimitive();
                        if (!primitiveValue.isNumber()) {
                           try {
                              valuesObject.addProperty(settingName, Double.parseDouble(primitiveValue.getAsString().trim()));
                           } catch (Exception ignoredNumberParseFailure) {
                              valuesObject.remove(settingName);
                           }
                        }
                     }
                     break;
                  case 201185881:
                     Boolean booleanValue = bool(settingValue);
                     if (booleanValue == null) {
                        valuesObject.remove(settingName);
                     } else {
                        valuesObject.addProperty(settingName, booleanValue);
                     }
                     break;
                  case 201185883:
                     if (!settingValue.isJsonPrimitive()) {
                        valuesObject.remove(settingName);
                     } else if (!settingValue.getAsJsonPrimitive().isString()) {
                        valuesObject.addProperty(settingName, settingValue.getAsString());
                     }
               }
            }
         } else {
            valuesObject.remove(settingName);
         }
      }
   }

   public static JsonObject snapshot(JsonObject config, Collection<String> moduleNames) {
      JsonObject newSnapshot = new JsonObject();
      JsonObject snapshot = newSnapshot;

      for (Entry moduleEntry : config.entrySet()) {
         if (!((String)moduleEntry.getKey()).startsWith("__")) {
            snapshot.add((String)moduleEntry.getKey(), ((JsonElement)moduleEntry.getValue()).deepCopy());
         }
      }

      if (moduleNames != null) {
         for (String moduleName : moduleNames) {
            if (!snapshot.has(moduleName)) {
               snapshot.add(moduleName, defaultModule(moduleName));
            }
         }
      }

      for (String extraKey : SNAPSHOT_EXTRAS) {
         JsonElement extraValue = config.get(extraKey);
         if (extraValue != null && !extraValue.isJsonNull()) {
            snapshot.add(extraKey, extraValue.deepCopy());
         }
      }

      normalizeSnapshot(snapshot);
      return snapshot;
   }

   static Boolean bool(JsonElement element) {
      if (element != null && element.isJsonPrimitive()) {
         JsonPrimitive primitive = element.getAsJsonPrimitive();
         if (primitive.isBoolean()) {
            return primitive.getAsBoolean();
         } else if (primitive.isNumber()) {
            boolean booleanValue;
            if (primitive.getAsDouble() != 0.0) {
               booleanValue = true;
            } else {
               booleanValue = false;
            }

            return booleanValue;
         } else {
            String textValue = primitive.getAsString().trim();
            if (textValue.equalsIgnoreCase("true")) {
               return true;
            } else {
               return textValue.equalsIgnoreCase("false") ? false : null;
            }
         }
      } else {
         return null;
      }
   }

   static String str(JsonElement element) {
      String stringValue;
      if (element != null && element.isJsonPrimitive()) {
         stringValue = element.getAsString();
      } else {
         stringValue = null;
      }

      return stringValue;
   }

   static {
      String[] snapshotExtras = new String[3];
      String themeKey = "__theme";
      snapshotExtras[0] = themeKey;
      String customCapesKey = "__customCapes";
      snapshotExtras[1] = customCapesKey;
      String customSkinsKey = "__customSkins";
      snapshotExtras[2] = customSkinsKey;
      SNAPSHOT_EXTRAS = snapshotExtras;
      String[] neverInSnapshot = new String[6];
      String profilesKey = "__profiles";
      neverInSnapshot[0] = profilesKey;
      String bindsKey = "__binds";
      neverInSnapshot[1] = bindsKey;
      String serverProfilesKey = "__serverProfiles";
      neverInSnapshot[2] = serverProfilesKey;
      String activeProfileKey = "__activeProfile";
      neverInSnapshot[3] = activeProfileKey;
      String revisionKey = "__rev";
      neverInSnapshot[4] = revisionKey;
      String webPreferencesKey = "__webPrefs";
      neverInSnapshot[5] = webPreferencesKey;
      NEVER_IN_SNAPSHOT = neverInSnapshot;
   }
}
