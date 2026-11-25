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
   private final GuiData data;
   private List<Path> filesCache = List.of();
   private long filesAt = 0L;

   public ConfigStore(GuiData var1) {
      this.data = var1;
   }

   private static JsonObject root() {
      return ClarityConfig.getCurrent();
   }

   private static JsonObject obj(JsonObject var0, String var1) {
      JsonElement var2 = var0.get(var1);
      if (var2 != null && var2.isJsonObject()) {
         return var2.getAsJsonObject();
      } else {
         JsonObject var3 = new JsonObject();
         var0.add(var1, var3);
         return var3;
      }
   }

   private static JsonObject peek(JsonObject var0, String var1) {
      JsonElement var2 = var0 == null ? null : var0.get(var1);
      return var2 != null && var2.isJsonObject() ? var2.getAsJsonObject() : null;
   }

   private static Object fromJson(JsonElement var0) {
      if (var0 != null && !var0.isJsonNull()) {
         if (var0.isJsonArray()) {
            ArrayList var4 = new ArrayList();

            for (JsonElement var3 : var0.getAsJsonArray()) {
               if (var3.isJsonPrimitive()) {
                  var4.add(var3.getAsString());
               }
            }

            return var4;
         } else if (var0.isJsonPrimitive()) {
            JsonPrimitive var1 = var0.getAsJsonPrimitive();
            if (var1.isBoolean()) {
               return var1.getAsBoolean();
            } else {
               return var1.isNumber() ? var1.getAsDouble() : var1.getAsString();
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static JsonElement toJson(Object var0) {
      if (var0 == null) {
         return JsonNull.INSTANCE;
      } else if (var0 instanceof Boolean var6) {
         return new JsonPrimitive(var6);
      } else if (var0 instanceof Number var5) {
         return new JsonPrimitive(var5);
      } else if (!(var0 instanceof List var1)) {
         return new JsonPrimitive(String.valueOf(var0));
      } else {
         JsonArray var2 = new JsonArray();

         for (Object var4 : var1) {
            var2.add(String.valueOf(var4));
         }

         return var2;
      }
   }

   @Override
   public boolean isEnabled(String var1) {
      ModuleBase var2 = ModuleRegistry.get(var1);
      return var2 != null ? var2.isEnabled() : ClarityConfig.isEnabled(var1);
   }

   @Override
   public void setEnabled(String var1, boolean var2) {
      ModuleBase var3 = ModuleRegistry.get(var1);
      if (var3 != null) {
         var3.setEnabled(var2);
      } else {
         ClarityConfig.setModuleEnabled(var1, var2);
      }

      ClarityConfig.mutate(var0 -> {});
   }

   @Override
   public Object value(String var1, String var2) {
      JsonObject var3 = peek(peek(root(), var1), "values");
      return var3 == null ? null : fromJson(var3.get(var2));
   }

   @Override
   public void setValue(String var1, String var2, Object var3) {
      ClarityConfig.mutate(var3x -> obj(obj(var3x, var1), "values").add(var2, toJson(var3)));
   }

   @Override
   public void resetModule(String var1) {
      ClarityConfig.mutate(var1x -> obj(var1x, var1).add("values", new JsonObject()));
   }

   @Override
   public String bind(String var1) {
      JsonObject var2 = peek(root(), var1);
      JsonElement var3 = var2 == null ? null : var2.get("bind");
      return var3 != null && !var3.isJsonNull() ? var3.getAsString() : null;
   }

   @Override
   public String bindMode(String var1) {
      JsonObject var2 = peek(root(), var1);
      JsonElement var3 = var2 == null ? null : var2.get("bindMode");
      return var3 != null && !var3.isJsonNull() ? var3.getAsString() : "toggle";
   }

   @Override
   public void setBind(String var1, String var2, String var3) {
      ClarityConfig.mutate(var3x -> {
         JsonObject var4 = obj(var3x, var1);
         if (var2 == null) {
            var4.add("bind", JsonNull.INSTANCE);
         } else {
            var4.addProperty("bind", var2);
         }

         var4.addProperty("bindMode", var3 == null ? "toggle" : var3);
      });
   }

   @Override
   public Object gui(String var1) {
      return this.value("Click GUI", var1);
   }

   @Override
   public void setGui(String var1, Object var2) {
      ClarityConfig.mutate(var2x -> {
         JsonObject var3 = obj(var2x, "Click GUI");
         if (!var3.has("enabled")) {
            var3.addProperty("enabled", true);
         }

         obj(var3, "values").add(var1, toJson(var2));
      });
   }

   @Override
   public Map<String, String> theme() {
      HashMap var1 = new HashMap();
      JsonObject var2 = peek(root(), "__theme");
      if (var2 != null && var2.has("accent")) {
         for (String var6 : new String[]{"accent", "accent2", "background", "surface", "border", "text", "muted"}) {
            JsonElement var7 = var2.get(var6);
            if (var7 != null && var7.isJsonPrimitive()) {
               var1.put(var6, var7.getAsString());
            }
         }

         if (!var1.containsKey("background") && var1.containsKey("surface")) {
            int var9 = Theme.hex((String)var1.get("surface"), 1448742);
            var1.put("background", Theme.toHex(Theme.mix(0xFF000000 | var9, -16777216, 0.45F)));
         }

         return var1;
      } else {
         List var3 = this.data.themes.getOrDefault("TokyoNight", this.data.themes.isEmpty() ? null : this.data.themes.values().iterator().next());
         if (var3 != null) {
            var1.put("accent", (String)var3.get(0));
            var1.put("accent2", (String)var3.get(1));
            var1.put("background", (String)var3.get(2));
            var1.put("surface", (String)var3.get(3));
            var1.put("border", (String)var3.get(4));
         }

         return var1;
      }
   }

   @Override
   public String themeName() {
      if (this.gui("Theme") instanceof String var2 && this.data.themes.containsKey(var2)) {
         return var2;
      } else {
         String var5 = this.theme().get("accent");
         if (var5 != null) {
            for (Entry var4 : this.data.themes.entrySet()) {
               if (((String)((List)var4.getValue()).get(0)).equalsIgnoreCase(var5)) {
                  return (String)var4.getKey();
               }
            }
         }

         return "";
      }
   }

   @Override
   public void applyTheme(String var1, List<String> var2) {
      ClarityConfig.mutate(var2x -> {
         JsonObject var3 = obj(var2x, "__theme");
         if (!var3.has("enabled")) {
            var3.addProperty("enabled", true);
         }

         var3.addProperty("accent", (String)var2.get(0));
         var3.addProperty("accent2", (String)var2.get(1));
         var3.addProperty("background", (String)var2.get(2));
         var3.addProperty("surface", (String)var2.get(3));
         var3.addProperty("border", (String)var2.get(4));
         boolean var4 = Theme.luma(0xFF000000 | Theme.hex((String)var2.get(3), 0)) > 0.55F;
         var3.addProperty("text", var4 ? "#16181d" : "#ededf0");
         var3.addProperty("muted", var4 ? "#5d6270" : "#8b8b93");
         obj(obj(var2x, "Click GUI"), "values").addProperty("Theme", var1);
      });
   }

   @Override
   public boolean themeColorsEnabled() {
      JsonObject var1 = peek(root(), "__theme");
      JsonElement var2 = var1 == null ? null : var1.get("enabled");
      return var2 == null || !var2.isJsonPrimitive() || var2.getAsBoolean();
   }

   @Override
   public void setThemeColorsEnabled(boolean var1) {
      ClarityConfig.mutate(var1x -> obj(var1x, "__theme").addProperty("enabled", var1));
   }

   @Override
   public List<String> profiles() {
      JsonObject var1 = peek(root(), "__profiles");
      return var1 == null ? new ArrayList<>() : new ArrayList<>(var1.keySet());
   }

   @Override
   public String activeProfile() {
      JsonElement var1 = root().get("__activeProfile");
      return var1 != null && var1.isJsonPrimitive() ? var1.getAsString() : "";
   }

   @Override
   public void loadProfile(String var1) {
      JsonObject var2 = peek(root(), "__profiles");
      JsonObject var3 = var2 == null ? null : peek(var2, var1);
      if (var3 != null) {
         ClarityConfig.applyProfileSnapshot(var3);
         ClarityConfig.setActiveProfile(var1);
         ClarityConfig.mutate(var0 -> {});

         try {
            ModuleRegistry.syncFromConfig();
         } catch (Throwable var4) {
         }
      }
   }

   @Override
   public void saveProfile(String var1) {
      ClarityConfig.mutate(var2 -> {
         JsonObject var3 = ConfigSchema.snapshot(var2, this.data.modules.keySet());
         obj(var2, "__profiles").add(var1, var3);
         var2.addProperty("__activeProfile", var1);
      });
   }

   @Override
   public void deleteProfile(String var1) {
      ClarityConfig.mutate(var2 -> {
         obj(var2, "__profiles").remove(var1);
         if (var1.equals(this.activeProfile())) {
            var2.addProperty("__activeProfile", "");
         }
      });
   }

   private static JsonArray bindArr(JsonObject var0) {
      JsonElement var1 = var0.get("__binds");
      if (var1 != null && var1.isJsonArray()) {
         return var1.getAsJsonArray();
      } else {
         JsonArray var2 = new JsonArray();
         var0.add("__binds", var2);
         return var2;
      }
   }

   static String nameOf(JsonElement var0) {
      JsonElement var1 = var0.isJsonObject() ? var0.getAsJsonObject().get("name") : null;
      return var1 != null && var1.isJsonPrimitive() ? var1.getAsString() : null;
   }

   @Override
   public List<String> bindSets() {
      ArrayList var1 = new ArrayList();
      JsonElement var2 = root().get("__binds");
      if (var2 != null && var2.isJsonArray()) {
         for (JsonElement var4 : var2.getAsJsonArray()) {
            if (var4.isJsonObject() && var4.getAsJsonObject().has("name")) {
               var1.add(var4.getAsJsonObject().get("name").getAsString());
            }
         }
      }

      return var1;
   }

   @Override
   public void loadBindSet(String var1) {
      ClarityConfig.mutate(var1x -> {
         for (JsonElement var3 : bindArr(var1x)) {
            if (var3.isJsonObject() && var1.equals(nameOf(var3))) {
               JsonObject var4 = peek(var3.getAsJsonObject(), "binds");
               if (var4 == null) {
                  return;
               }

               for (Entry var6 : var4.entrySet()) {
                  if (((JsonElement)var6.getValue()).isJsonObject()) {
                     JsonObject var7 = obj(var1x, (String)var6.getKey());
                     JsonObject var8 = ((JsonElement)var6.getValue()).getAsJsonObject();
                     var7.add("bind", (JsonElement)(var8.has("bind") ? var8.get("bind").deepCopy() : JsonNull.INSTANCE));
                     var7.add("bindMode", (JsonElement)(var8.has("bindMode") ? var8.get("bindMode").deepCopy() : new JsonPrimitive("toggle")));
                  }
               }
            }
         }
      });
   }

   @Override
   public void saveBindSet(String var1) {
      ClarityConfig.mutate(var2 -> {
         JsonObject var3 = new JsonObject();

         for (String var5 : this.data.modules.keySet()) {
            JsonObject var6 = peek(var2, var5);
            if (var6 != null) {
               JsonObject var7 = new JsonObject();
               var7.add("bind", (JsonElement)(var6.has("bind") ? var6.get("bind").deepCopy() : JsonNull.INSTANCE));
               var7.add("bindMode", (JsonElement)(var6.has("bindMode") ? var6.get("bindMode").deepCopy() : new JsonPrimitive("toggle")));
               var3.add(var5, var7);
            }
         }

         JsonArray var8 = bindArr(var2);

         for (JsonElement var11 : var8) {
            if (var11.isJsonObject() && var1.equals(nameOf(var11))) {
               var11.getAsJsonObject().add("binds", var3);
               return;
            }
         }

         JsonObject var10 = new JsonObject();
         var10.addProperty("id", "b_" + System.currentTimeMillis());
         var10.addProperty("name", var1);
         var10.addProperty("locked", false);
         var10.add("binds", var3);
         var8.add(var10);
      });
   }

   @Override
   public void deleteBindSet(String var1) {
      ClarityConfig.mutate(var1x -> {
         JsonArray var10000 = bindArr(var1x);
         JsonArray var3 = new JsonArray();

         for (JsonElement var5 : var10000) {
            if (!var5.isJsonObject() || !var1.equals(nameOf(var5))) {
               var3.add(var5);
            }
         }

         var1x.add("__binds", var3);
      });
   }

   @Override
   public Map<String, String> serverProfiles() {
      LinkedHashMap var1 = new LinkedHashMap();
      JsonObject var2 = peek(root(), "__serverProfiles");
      if (var2 != null) {
         for (Entry var4 : var2.entrySet()) {
            if (((JsonElement)var4.getValue()).isJsonPrimitive()) {
               var1.put((String)var4.getKey(), ((JsonElement)var4.getValue()).getAsString());
            }
         }
      }

      return var1;
   }

   @Override
   public void mapServer(String var1, String var2) {
      ClarityConfig.mutate(var2x -> obj(var2x, "__serverProfiles").addProperty(var1, var2));
   }

   @Override
   public void unmapServer(String var1) {
      ClarityConfig.mutate(var1x -> obj(var1x, "__serverProfiles").remove(var1));
   }

   @Override
   public String currentServer() {
      try {
         ServerData var1 = Minecraft.getInstance().getCurrentServer();
         if (var1 != null && var1.ip != null) {
            return var1.ip;
         }
      } catch (Throwable var2) {
      }

      return "";
   }

   private static List<String> assetIds(String var0) {
      ArrayList var1 = new ArrayList();
      JsonElement var2 = root().get(var0);
      if (var2 != null && var2.isJsonArray()) {
         for (JsonElement var4 : var2.getAsJsonArray()) {
            if (var4.isJsonObject() && var4.getAsJsonObject().has("id")) {
               var1.add(var4.getAsJsonObject().get("id").getAsString());
            }
         }
      }

      return var1;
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
   public String exportProfile(String var1) {
      JsonObject var2 = peek(root(), "__profiles");
      JsonObject var3 = var2 == null ? null : peek(var2, var1);
      if (var3 == null) {
         throw new IllegalArgumentException("No profile called " + var1);
      } else {
         return ConfigFiles.export(var1, var3).getFileName().toString();
      }
   }

   @Override
   public String importProfile(Path var1, boolean var2) {
      ConfigFiles$Imported var3 = ConfigFiles.read(var1);
      JsonObject var4 = peek(root(), "__profiles");
      String var5 = var3.name();
      boolean var6 = var4 != null && var4.get(var5) != null && var4.get(var5).equals(var3.snapshot());
      if (!var6) {
         var5 = ConfigFiles.uniqueName(var4 == null ? Set.of() : var4.keySet(), var5);
      }

      String var7 = var5;
      if (!var6) {
         ClarityConfig.mutate(var2x -> obj(var2x, "__profiles").add(var7, var3.snapshot()));
      }

      if (var2) {
         this.loadProfile(var7);
      }

      this.filesAt = 0L;
      return var7;
   }

   @Override
   public List<Path> configFiles() {
      long var1 = System.currentTimeMillis();
      if (var1 - this.filesAt > 1500L) {
         this.filesCache = ConfigFiles.list();
         this.filesAt = var1;
      }

      return this.filesCache;
   }

   @Override
   public void openConfigFolder(Consumer<Boolean> var1) {
      ConfigFiles.openFolder(var1);
   }

   @Override
   public String configFolderPath() {
      return ConfigFiles.dir().toAbsolutePath().normalize().toString();
   }

   @Override
   public void setClipboard(String var1) {
      try {
         Minecraft.getInstance().keyboardHandler.setClipboard(var1);
      } catch (Throwable var2) {
      }
   }

   @Override
   public boolean pickConfigFile(Consumer<Path> var1) {
      return ConfigFiles.pickFile(var1);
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
            ClarityServer.b();
         } catch (Throwable var1) {
         }

         ConfigFiles.openUrl("http://localhost:7420/");
      }
   }

   @Override
   public String clipboard() {
      try {
         return Minecraft.getInstance().keyboardHandler.getClipboard();
      } catch (Throwable var1) {
         return "";
      }
   }
}
