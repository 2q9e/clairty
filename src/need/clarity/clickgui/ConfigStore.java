package need.clarity.clickgui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import need.clarity.config.ClarityConfig;
import need.clarity.config.ConfigFiles;
import need.clarity.config.ConfigFiles$Imported;
import need.clarity.config.ConfigSchema;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.server.ClarityServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public final class ConfigStore implements GuiStore {
   private final GuiData guiData;
   private List<Path> filesCache = List.of();
   private long filesAt = 0L;

   public ConfigStore(GuiData guiData) {
      this.guiData = guiData;
   }

   private static JsonObject root() {
      return ClarityConfig.getCurrent();
   }

   private static JsonObject obj(JsonObject object, String key) {
      JsonElement existingElement = object.get(key);
      if (existingElement != null && existingElement.isJsonObject()) {
         return existingElement.getAsJsonObject();
      } else {
         JsonObject nestedObject = new JsonObject();
         object.add(key, nestedObject);
         return nestedObject;
      }
   }

   private static JsonObject peek(JsonObject object, String key) {
      JsonElement element = object == null ? null : object.get(key);
      return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
   }

   private static Object fromJson(JsonElement element) {
      if (element != null && !element.isJsonNull()) {
         if (element.isJsonArray()) {
            ArrayList primitiveValues = new ArrayList();

            for (JsonElement arrayItem : element.getAsJsonArray()) {
               if (arrayItem.isJsonPrimitive()) {
                  primitiveValues.add(arrayItem.getAsString());
               }
            }

            return primitiveValues;
         } else if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
               return primitive.getAsBoolean();
            } else {
               return primitive.isNumber() ? primitive.getAsDouble() : primitive.getAsString();
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static JsonElement toJson(Object value) {
      if (value == null) {
         return JsonNull.INSTANCE;
      } else if (value instanceof Boolean booleanValue) {
         return new JsonPrimitive(booleanValue);
      } else if (value instanceof Number numberValue) {
         return new JsonPrimitive(numberValue);
      } else if (!(value instanceof List listValue)) {
         return new JsonPrimitive(String.valueOf(value));
      } else {
         JsonArray jsonArray = new JsonArray();

         for (Object listItem : listValue) {
            jsonArray.add(String.valueOf(listItem));
         }

         return jsonArray;
      }
   }

   @Override
   public boolean isEnabled(String moduleName) {
      ModuleBase module = ModuleRegistry.get(moduleName);
      return module != null ? module.isEnabled() : ClarityConfig.isEnabled(moduleName);
   }

   @Override
   public void setEnabled(String moduleName, boolean enabled) {
      ModuleBase module = ModuleRegistry.get(moduleName);
      if (module != null) {
         module.setEnabled(enabled);
      } else {
         ClarityConfig.setModuleEnabled(moduleName, enabled);
      }

      ClarityConfig.mutate(config -> {});
   }

   @Override
   public Object value(String moduleName, String settingName) {
      JsonObject values = peek(peek(root(), moduleName), "values");
      return values == null ? null : fromJson(values.get(settingName));
   }

   @Override
   public void setValue(String moduleName, String settingName, Object value) {
      ClarityConfig.mutate(config -> obj(obj(config, moduleName), "values").add(settingName, toJson(value)));
   }

   @Override
   public void resetModule(String moduleName) {
      ClarityConfig.mutate(config -> obj(config, moduleName).add("values", new JsonObject()));
   }

   @Override
   public String bind(String moduleName) {
      JsonObject moduleConfig = peek(root(), moduleName);
      JsonElement binding = moduleConfig == null ? null : moduleConfig.get("bind");
      return binding != null && !binding.isJsonNull() ? binding.getAsString() : null;
   }

   @Override
   public String bindMode(String moduleName) {
      JsonObject moduleConfig = peek(root(), moduleName);
      JsonElement bindMode = moduleConfig == null ? null : moduleConfig.get("bindMode");
      return bindMode != null && !bindMode.isJsonNull() ? bindMode.getAsString() : "toggle";
   }

   @Override
   public void setBind(String moduleName, String keyBinding, String bindMode) {
      ClarityConfig.mutate(config -> {
         JsonObject moduleConfig = obj(config, moduleName);
         if (keyBinding == null) {
            moduleConfig.add("bind", JsonNull.INSTANCE);
         } else {
            moduleConfig.addProperty("bind", keyBinding);
         }

         moduleConfig.addProperty("bindMode", bindMode == null ? "toggle" : bindMode);
      });
   }

   @Override
   public Object gui(String settingName) {
      return this.value("Click GUI", settingName);
   }

   @Override
   public void setGui(String settingName, Object value) {
      ClarityConfig.mutate(config -> {
         JsonObject guiConfig = obj(config, "Click GUI");
         if (!guiConfig.has("enabled")) {
            guiConfig.addProperty("enabled", true);
         }

         obj(guiConfig, "values").add(settingName, toJson(value));
      });
   }

   @Override
   public Map<String, String> theme() {
      HashMap themeColors = new HashMap();
      JsonObject themeConfig = peek(root(), "__theme");
      if (themeConfig != null && themeConfig.has("accent")) {
         for (String colorName : new String[]{"accent", "accent2", "background", "surface", "border", "text", "muted"}) {
            JsonElement colorValue = themeConfig.get(colorName);
            if (colorValue != null && colorValue.isJsonPrimitive()) {
               themeColors.put(colorName, colorValue.getAsString());
            }
         }

         if (!themeColors.containsKey("background") && themeColors.containsKey("surface")) {
            int surfaceRgb = Theme.hex((String)themeColors.get("surface"), 1448742);
            themeColors.put("background", Theme.toHex(Theme.mix(0xFF000000 | surfaceRgb, -16777216, 0.45F)));
         }

         return themeColors;
      } else {
         List defaultThemeColors = this.guiData.themes.getOrDefault("TokyoNight", this.guiData.themes.isEmpty() ? null : this.guiData.themes.values().iterator().next());
         if (defaultThemeColors != null) {
            themeColors.put("accent", (String)defaultThemeColors.get(0));
            themeColors.put("accent2", (String)defaultThemeColors.get(1));
            themeColors.put("background", (String)defaultThemeColors.get(2));
            themeColors.put("surface", (String)defaultThemeColors.get(3));
            themeColors.put("border", (String)defaultThemeColors.get(4));
         }

         return themeColors;
      }
   }

   @Override
   public String themeName() {
      if (this.gui("Theme") instanceof String selectedThemeName && this.guiData.themes.containsKey(selectedThemeName)) {
         return selectedThemeName;
      } else {
         String accentColor = this.theme().get("accent");
         if (accentColor != null) {
            for (Entry themeEntry : this.guiData.themes.entrySet()) {
               if (((String)((List)themeEntry.getValue()).get(0)).equalsIgnoreCase(accentColor)) {
                  return (String)themeEntry.getKey();
               }
            }
         }

         return "";
      }
   }

   @Override
   public void applyTheme(String themeName, List<String> themeColors) {
      ClarityConfig.mutate(config -> {
         JsonObject themeConfig = obj(config, "__theme");
         if (!themeConfig.has("enabled")) {
            themeConfig.addProperty("enabled", true);
         }

         themeConfig.addProperty("accent", (String)themeColors.get(0));
         themeConfig.addProperty("accent2", (String)themeColors.get(1));
         themeConfig.addProperty("background", (String)themeColors.get(2));
         themeConfig.addProperty("surface", (String)themeColors.get(3));
         themeConfig.addProperty("border", (String)themeColors.get(4));
         boolean lightText = Theme.luma(0xFF000000 | Theme.hex((String)themeColors.get(3), 0)) > 0.55F;
         themeConfig.addProperty("text", lightText ? "#16181d" : "#ededf0");
         themeConfig.addProperty("muted", lightText ? "#5d6270" : "#8b8b93");
         obj(obj(config, "Click GUI"), "values").addProperty("Theme", themeName);
      });
   }

   @Override
   public boolean themeColorsEnabled() {
      JsonObject themeConfig = peek(root(), "__theme");
      JsonElement enabledValue = themeConfig == null ? null : themeConfig.get("enabled");
      return enabledValue == null || !enabledValue.isJsonPrimitive() || enabledValue.getAsBoolean();
   }

   @Override
   public void setThemeColorsEnabled(boolean enabled) {
      ClarityConfig.mutate(config -> obj(config, "__theme").addProperty("enabled", enabled));
   }

   @Override
   public List<String> profiles() {
      JsonObject profiles = peek(root(), "__profiles");
      return profiles == null ? new ArrayList<>() : new ArrayList<>(profiles.keySet());
   }

   @Override
   public String activeProfile() {
      JsonElement activeProfileValue = root().get("__activeProfile");
      return activeProfileValue != null && activeProfileValue.isJsonPrimitive() ? activeProfileValue.getAsString() : "";
   }

   @Override
   public void loadProfile(String profileName) {
      JsonObject profiles = peek(root(), "__profiles");
      JsonObject profileSnapshot = profiles == null ? null : peek(profiles, profileName);
      if (profileSnapshot != null) {
         ClarityConfig.applyProfileSnapshot(profileSnapshot);
         ClarityConfig.setActiveProfile(profileName);
         ClarityConfig.mutate(config -> {});

         try {
            ModuleRegistry.syncFromConfig();
         } catch (Throwable ignoredSyncFailure) {
         }
      }
   }

   @Override
   public void saveProfile(String profileName) {
      ClarityConfig.mutate(config -> {
         JsonObject profileSnapshot = ConfigSchema.snapshot(config, this.guiData.modules.keySet());
         obj(config, "__profiles").add(profileName, profileSnapshot);
         config.addProperty("__activeProfile", profileName);
      });
   }

   @Override
   public void deleteProfile(String profileName) {
      ClarityConfig.mutate(config -> {
         obj(config, "__profiles").remove(profileName);
         if (profileName.equals(this.activeProfile())) {
            config.addProperty("__activeProfile", "");
         }
      });
   }

   private static JsonArray bindArr(JsonObject config) {
      JsonElement bindsElement = config.get("__binds");
      if (bindsElement != null && bindsElement.isJsonArray()) {
         return bindsElement.getAsJsonArray();
      } else {
         JsonArray binds = new JsonArray();
         config.add("__binds", binds);
         return binds;
      }
   }

   static String nameOf(JsonElement element) {
      JsonElement nameElement = element.isJsonObject() ? element.getAsJsonObject().get("name") : null;
      return nameElement != null && nameElement.isJsonPrimitive() ? nameElement.getAsString() : null;
   }

   @Override
   public List<String> bindSets() {
      ArrayList bindSetNames = new ArrayList();
      JsonElement bindEntries = root().get("__binds");
      if (bindEntries != null && bindEntries.isJsonArray()) {
         for (JsonElement bindEntry : bindEntries.getAsJsonArray()) {
            if (bindEntry.isJsonObject() && bindEntry.getAsJsonObject().has("name")) {
               bindSetNames.add(bindEntry.getAsJsonObject().get("name").getAsString());
            }
         }
      }

      return bindSetNames;
   }

   @Override
   public void loadBindSet(String bindSetName) {
      ClarityConfig.mutate(config -> {
         for (JsonElement bindSetEntry : bindArr(config)) {
            if (bindSetEntry.isJsonObject() && bindSetName.equals(nameOf(bindSetEntry))) {
               JsonObject savedBinds = peek(bindSetEntry.getAsJsonObject(), "binds");
               if (savedBinds == null) {
                  return;
               }

               for (Entry moduleBindingEntry : savedBinds.entrySet()) {
                  if (((JsonElement)moduleBindingEntry.getValue()).isJsonObject()) {
                     JsonObject moduleConfig = obj(config, (String)moduleBindingEntry.getKey());
                     JsonObject savedBinding = ((JsonElement)moduleBindingEntry.getValue()).getAsJsonObject();
                     moduleConfig.add("bind", (JsonElement)(savedBinding.has("bind") ? savedBinding.get("bind").deepCopy() : JsonNull.INSTANCE));
                     moduleConfig.add("bindMode", (JsonElement)(savedBinding.has("bindMode") ? savedBinding.get("bindMode").deepCopy() : new JsonPrimitive("toggle")));
                  }
               }
            }
         }
      });
   }

   @Override
   public void saveBindSet(String bindSetName) {
      ClarityConfig.mutate(config -> {
         JsonObject savedBinds = new JsonObject();

         for (String moduleName : this.guiData.modules.keySet()) {
            JsonObject moduleConfig = peek(config, moduleName);
            if (moduleConfig != null) {
               JsonObject savedBinding = new JsonObject();
               savedBinding.add("bind", (JsonElement)(moduleConfig.has("bind") ? moduleConfig.get("bind").deepCopy() : JsonNull.INSTANCE));
               savedBinding.add("bindMode", (JsonElement)(moduleConfig.has("bindMode") ? moduleConfig.get("bindMode").deepCopy() : new JsonPrimitive("toggle")));
               savedBinds.add(moduleName, savedBinding);
            }
         }

         JsonArray bindEntries = bindArr(config);

         for (JsonElement bindSetEntry : bindEntries) {
            if (bindSetEntry.isJsonObject() && bindSetName.equals(nameOf(bindSetEntry))) {
               bindSetEntry.getAsJsonObject().add("binds", savedBinds);
               return;
            }
         }

         JsonObject newBindSet = new JsonObject();
         newBindSet.addProperty("id", "b_" + System.currentTimeMillis());
         newBindSet.addProperty("name", bindSetName);
         newBindSet.addProperty("locked", false);
         newBindSet.add("binds", savedBinds);
         bindEntries.add(newBindSet);
      });
   }

   @Override
   public void deleteBindSet(String bindSetName) {
      ClarityConfig.mutate(config -> {
         JsonArray existingBinds = bindArr(config);
         JsonArray remainingBinds = new JsonArray();

         for (JsonElement bindSetEntry : existingBinds) {
            if (!bindSetEntry.isJsonObject() || !bindSetName.equals(nameOf(bindSetEntry))) {
               remainingBinds.add(bindSetEntry);
            }
         }

         config.add("__binds", remainingBinds);
      });
   }

   @Override
   public Map<String, String> serverProfiles() {
      LinkedHashMap serverProfiles = new LinkedHashMap();
      JsonObject profilesObject = peek(root(), "__serverProfiles");
      if (profilesObject != null) {
         for (Entry profileEntry : profilesObject.entrySet()) {
            if (((JsonElement)profileEntry.getValue()).isJsonPrimitive()) {
               serverProfiles.put((String)profileEntry.getKey(), ((JsonElement)profileEntry.getValue()).getAsString());
            }
         }
      }

      return serverProfiles;
   }

   @Override
   public void mapServer(String serverAddress, String profileName) {
      ClarityConfig.mutate(config -> obj(config, "__serverProfiles").addProperty(serverAddress, profileName));
   }

   @Override
   public void unmapServer(String serverAddress) {
      ClarityConfig.mutate(config -> obj(config, "__serverProfiles").remove(serverAddress));
   }

   @Override
   public String currentServer() {
      try {
         ServerData serverData = Minecraft.getInstance().getCurrentServer();
         if (serverData != null && serverData.ip != null) {
            return serverData.ip;
         }
      } catch (Throwable ignoredServerLookupFailure) {
      }

      return "";
   }

   private static List<String> assetIds(String configKey) {
      ArrayList assetIds = new ArrayList();
      JsonElement assetsElement = root().get(configKey);
      if (assetsElement != null && assetsElement.isJsonArray()) {
         for (JsonElement assetEntry : assetsElement.getAsJsonArray()) {
            if (assetEntry.isJsonObject() && assetEntry.getAsJsonObject().has("id")) {
               assetIds.add(assetEntry.getAsJsonObject().get("id").getAsString());
            }
         }
      }

      return assetIds;
   }

   @Override
   public List<String> customSkins() {
      return assetIds("__customSkins");
   }

   @Override
   public List<String> customCapes() {
      return assetIds("__customCapes");
   }

   @Override
   public String exportProfile(String profileName) {
      JsonObject profiles = peek(root(), "__profiles");
      JsonObject profileSnapshot = profiles == null ? null : peek(profiles, profileName);
      if (profileSnapshot == null) {
         throw new IllegalArgumentException("No profile called " + profileName);
      } else {
         return ConfigFiles.export(profileName, profileSnapshot).getFileName().toString();
      }
   }

   @Override
   public String importProfile(Path filePath, boolean loadAfterImport) {
      ConfigFiles$Imported importedConfig = ConfigFiles.read(filePath);
      JsonObject profiles = peek(root(), "__profiles");
      String importedName = importedConfig.name();
      boolean alreadyExists = profiles != null && profiles.get(importedName) != null && profiles.get(importedName).equals(importedConfig.snapshot());
      if (!alreadyExists) {
         importedName = ConfigFiles.uniqueName(profiles == null ? Set.of() : profiles.keySet(), importedName);
      }

      String uniqueName = importedName;
      if (!alreadyExists) {
         ClarityConfig.mutate(config -> obj(config, "__profiles").add(uniqueName, importedConfig.snapshot()));
      }

      if (loadAfterImport) {
         this.loadProfile(uniqueName);
      }

      this.filesAt = 0L;
      return uniqueName;
   }

   @Override
   public List<Path> configFiles() {
      long currentTimeMillis = System.currentTimeMillis();
      if (currentTimeMillis - this.filesAt > 1500L) {
         this.filesCache = ConfigFiles.list();
         this.filesAt = currentTimeMillis;
      }

      return this.filesCache;
   }

   @Override
   public void openConfigFolder(Consumer<Boolean> callback) {
      ConfigFiles.openFolder(callback);
   }

   @Override
   public String configFolderPath() {
      return ConfigFiles.dir().toAbsolutePath().normalize().toString();
   }

   @Override
   public void setClipboard(String clipboardText) {
      try {
         Minecraft.getInstance().keyboardHandler.setClipboard(clipboardText);
      } catch (Throwable ignoredClipboardFailure) {
      }
   }

   @Override
   public boolean pickConfigFile(Consumer<Path> fileConsumer) {
      return ConfigFiles.pickFile(fileConsumer);
   }

   @Override
   public boolean webMode() {
      return ClarityConfig.webGuiActive();
   }

   @Override
   public void switchToWebGui() {
      this.setGui("GUI", "Web");
      ClarityConfig.flushSync();
      this.openWebGui();
   }

   @Override
   public void openWebGui() {
      if (this.webMode()) {
         try {
            ClarityServer.syncWithConfig();
         } catch (Throwable ignoredServerStartFailure) {
         }

         ConfigFiles.openUrl("http://localhost:7420/");
      }
   }

   @Override
   public String clipboard() {
      try {
         return Minecraft.getInstance().keyboardHandler.getClipboard();
      } catch (Throwable ignoredClipboardFailure) {
         return "";
      }
   }
}
