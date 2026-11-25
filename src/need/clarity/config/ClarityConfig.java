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
   private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(var0 -> {
      String var3x = "clarity-config-writer";
      Thread var1 = new Thread(var0, var3x);
      var1.setDaemon(true);
      return var1;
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

      for (Entry var4 : current.entrySet()) {
         String var5 = (String)var4.getKey();
         if (!var5.startsWith("__")) {
            JsonElement var6 = (JsonElement)var4.getValue();
            if (var6.isJsonObject()) {
               Boolean var8 = ConfigSchema.bool(var6.getAsJsonObject().get("enabled"));
               ConcurrentHashMap var32 = moduleEnabled;
               boolean var39;
               if (var8 != null) {
                  var39 = var8;
               } else {
                  var39 = ConfigSchema.defaultEnabled(var5);
               }

               Boolean var37 = var39;
               var32.put(var5, var37);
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

   public static synchronized void update(String var0) {
      try {
         JsonElement var5 = JsonParser.parseString(var0);
         if (!var5.isJsonObject()) {
            return;
         }

         JsonObject var6 = var5.getAsJsonObject();
         JsonObject var7 = current;

         for (Entry var9 : var7.entrySet()) {
            String var10 = (String)var9.getKey();
            if (!var10.startsWith("__") && !var6.has(var10)) {
               var6.add(var10, ((JsonElement)var9.getValue()).deepCopy());
            }
         }

         for (String var11 : GAME_OWNED) {
            if (!var6.has(var11) && var7.has(var11)) {
               var6.add(var11, var7.get(var11).deepCopy());
            }
         }

         LegacyConfigMigration.migrateChinaHat(var6, true);
         ConfigSchema.normalizeRoot(var6);
         current = var6;
         reapplyRecentLayout(current);
         rebuildLiveState();
         cachedJson = GSON.toJson(current);
         scheduleWrite();

         try {
            ModuleRegistry.syncFromConfig();
         } catch (Throwable var75) {
         }

         guiModeMayHaveChanged();
      } catch (Exception var76) {
      }
   }

   public static synchronized void mutate(Consumer<JsonObject> var0) {
      try {
         var0.accept(current);
         current.addProperty("__rev", System.currentTimeMillis());
         rebuildLiveState();
         cachedJson = GSON.toJson(current);
         scheduleWrite();
      } catch (Exception var1) {
      }

      guiModeMayHaveChanged();
   }

   private static void guiModeMayHaveChanged() {
      try {
         ClarityServer.b();
      } catch (Throwable var0) {
      }
   }

   public static boolean isEnabled(String var0) {
      Boolean var3 = moduleEnabled.get(var0);
      boolean var9;
      if (var3 != null) {
         var9 = var3;
      } else {
         var9 = ConfigSchema.defaultEnabled(var0);
      }

      return var9;
   }

   public static boolean webGuiActive() {
      return "Web".equals(getSetting("Click GUI", "GUI"));
   }

   public static void setModuleEnabled(String var0, boolean var1) {
      moduleEnabled.put(var0, var1);
      JsonElement var5 = current.get(var0);
      JsonObject var6;
      if (var5 != null && var5.isJsonObject()) {
         var6 = var5.getAsJsonObject();
      } else {
         var6 = ConfigSchema.defaultModule(var0);
         current.add(var0, var6);
      }

      var6.addProperty("enabled", var1);
      cachedJson = GSON.toJson(current);
      scheduleWrite();
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static int valuesHash(String var0) {
      int var22 = 2133019628;
      var22 = 180285566;

      JsonElement var3;
      label131: {
         label132: {
            label133: {
               label93: {
                  label92: {
                     try {
                        var3 = current.get(var0);
                        if (var3 != null) {
                           var22 = 1161065547;
                           if (var3.isJsonObject()) {
                              break label131;
                           }

                           var22 = 1350296811;
                           break label92;
                        }
                     } catch (Exception var26) {
                        switch (OpaqueControlFlow.transformStateKey(var22)) {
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

                     var22 = 1350296811;
                  }

                  try {
                     var22 = 1380596005;
                     return 0;
                  } catch (Exception var25) {
                     switch (OpaqueControlFlow.transformStateKey(var22)) {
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

               var22 = jdgaofisenufcjqh(var22, 631634152);
               return (byte)(790300822 ^ var22);
            }

            var22 = jdgaofisenufcjqh(var22, 1781497053);
            return (byte)(790300822 ^ var22);
         }

         var22 = 2137058429 ^ var22;
         return (byte)(790300822 ^ var22);
      }

      var22 = 2037304478;

      label134: {
         label135: {
            int var33;
            label136: {
               label104: {
                  JsonElement var4;
                  try {
                     var4 = var3.getAsJsonObject().get("values");
                     if (var4 == null) {
                        var22 = 1544033237;
                        var33 = 0;
                        break label136;
                     }
                  } catch (Exception var24) {
                     switch (OpaqueControlFlow.transformStateKey(var22)) {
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

                  var22 = 1734705782;

                  try {
                     var33 = var4.hashCode();
                     var22 = 753318142;
                     return var33;
                  } catch (Exception var23) {
                     switch (OpaqueControlFlow.transformStateKey(var22)) {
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

               var22 = 1216252640 ^ var22;
               return (byte)(790300822 ^ var22);
            }

            var22 = 1926358602;
            var22 = 1986565690;
            var22 = 753318142;
            return var33;
         }

         var22 = 1930632003 ^ var22;
         return (byte)(790300822 ^ var22);
      }

      var22 = jdgaofisenufcjqh(var22, 1450558472);
      return (byte)(790300822 ^ var22);
   }

   public static Object getSetting(String var0, String var1) {
      try {
         JsonElement var4 = current.get(var0);
         if (var4 != null && var4.isJsonObject()) {
            JsonElement var5 = var4.getAsJsonObject().get("values");
            if (var5 != null && var5.isJsonObject()) {
               JsonElement var6 = var5.getAsJsonObject().get(var1);
               if (var6 != null && !var6.isJsonNull()) {
                  JsonPrimitive var7 = var6.getAsJsonPrimitive();
                  if (var7.isBoolean()) {
                     return var7.getAsBoolean();
                  } else {
                     return var7.isNumber() ? var7.getAsDouble() : var7.getAsString();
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
      } catch (Exception var44) {
         return null;
      }
   }

   public static String getString(String var0, String var1, String var2) {
      try {
         JsonElement var7 = current.getAsJsonObject(var0).getAsJsonObject("values").get(var1);
         String var19;
         if (var7 != null && var7.isJsonPrimitive()) {
            var19 = var7.getAsString();
         } else {
            var19 = var2;
         }

         return var19;
      } catch (Exception var20) {
         return var2;
      }
   }

   public static void putSetting(String var0, String var1, Object var2) {
      try {
         JsonElement var6 = current.get(var0);
         JsonObject var55;
         if (var6 != null && var6.isJsonObject()) {
            var55 = var6.getAsJsonObject();
         } else {
            var55 = ConfigSchema.defaultModule(var0);
            current.add(var0, var55);
         }

         JsonElement var7 = var55.get("values");
         JsonObject var56;
         if (var7 != null && var7.isJsonObject()) {
            var56 = var7.getAsJsonObject();
         } else {
            JsonObject var37 = new JsonObject();
            var56 = var37;
            var55.add("values", var37);
         }

         if (var2 instanceof Boolean var5) {
            var56.addProperty(var1, var5);
         } else if (var2 instanceof Number var51) {
            var56.addProperty(var1, var51);
         } else {
            var56.addProperty(var1, var2.toString());
         }

         cachedJson = GSON.toJson(current);
         scheduleWrite();
      } catch (Exception var57) {
      }
   }

   public static void putSettings(String var0, Map<String, Object> var1, boolean var2) {
      if (var1 != null && !var1.isEmpty()) {
         try {
            writeValues(current, var0, var1);
            if (var2) {
               Map var12 = recentLayout;
               synchronized (var12) {
                  recentLayout.computeIfAbsent(var0, var0x -> new HashMap<>()).putAll(var1);
                  recentLayoutAt = System.currentTimeMillis();
               }
            }

            cachedJson = GSON.toJson(current);
            scheduleWrite();
         } catch (Exception var14) {
         }
      }
   }

   private static void writeValues(JsonObject var0, String var1, Map<String, Object> var2) {
      JsonElement var6 = var0.get(var1);
      JsonObject var70;
      if (var6 != null && var6.isJsonObject()) {
         var70 = var6.getAsJsonObject();
      } else {
         var70 = ConfigSchema.defaultModule(var1);
         var0.add(var1, var70);
      }

      JsonElement var7 = var70.get("values");
      JsonObject var71;
      if (var7 != null && var7.isJsonObject()) {
         var71 = var7.getAsJsonObject();
      } else {
         JsonObject var48 = new JsonObject();
         var71 = var48;
         var70.add("values", var48);
      }

      for (Entry var9 : var2.entrySet()) {
         Object var10 = var9.getValue();
         if (var10 != null) {
            if (var10 instanceof Boolean var10000) {
               String var56 = (String)var9.getKey();
               Boolean var5 = var10000;
               var71.addProperty(var56, var5);
            } else if (var10 instanceof Number var72) {
               String var62 = (String)var9.getKey();
               Number var67 = var72;
               var71.addProperty(var62, var67);
            } else {
               var71.addProperty((String)var9.getKey(), var10.toString());
            }
         }
      }
   }

   private static void reapplyRecentLayout(JsonObject var0) {
      Map var1 = recentLayout;
      synchronized (var1) {
         if (!recentLayout.isEmpty()) {
            if (System.currentTimeMillis() - recentLayoutAt > 2000L) {
               recentLayout.clear();
            } else {
               for (Entry var6 : recentLayout.entrySet()) {
                  writeValues(var0, (String)var6.getKey(), (Map<String, Object>)var6.getValue());
               }
            }
         }
      }
   }

   public static void setActiveProfile(String var0) {
      try {
         JsonObject var1 = current;
         String var2 = "__activeProfile";
         String var9;
         if (var0 == null) {
            var9 = "";
         } else {
            var9 = var0;
         }

         var1.addProperty(var2, var9);
         cachedJson = GSON.toJson(current);
         scheduleWrite();
      } catch (Exception var10) {
      }
   }

   public static void applyProfileSnapshot(JsonObject var0) {
      if (var0 != null) {
         try {
            JsonObject var227 = var0.deepCopy();
            LegacyConfigMigration.migrateChinaHat(var227, false);
            ConfigSchema.normalizeSnapshot(var227);
            String[] var21 = new String[2];
            String var4 = "__customCapes";
            var21[0] = var4;
            String var226 = "__customSkins";
            var21[1] = var226;

            for (String var242 : var21) {
               JsonElement var244 = var227.get(var242);
               if (var244 != null && var244.isJsonArray()) {
                  current.add(var242, var244.deepCopy());
               }
            }

            for (Entry var231 : var227.entrySet()) {
               String var233 = (String)var231.getKey();
               if (var233 != null && !var233.isEmpty() && !var233.startsWith("__") && !"Click GUI".equals(var233)) {
                  JsonElement var8 = (JsonElement)var231.getValue();
                  if (var8 != null && var8.isJsonObject()) {
                     JsonObject var9 = var8.getAsJsonObject();
                     JsonObject var53 = new JsonObject();
                     JsonObject var10 = var53;

                     for (Entry var248 : var9.entrySet()) {
                        JsonElement var250 = (JsonElement)var248.getValue();
                        String var182 = (String)var248.getKey();
                        Object var225;
                        if (var250 == null) {
                           var225 = JsonNull.INSTANCE;
                        } else {
                           var225 = var250.deepCopy();
                        }

                        var10.add(var182, (JsonElement)var225);
                     }

                     JsonElement var246 = current.get(var233);
                     if (var246 != null && var246.isJsonObject()) {
                        for (Entry var13 : var246.getAsJsonObject().entrySet()) {
                           if (!var10.has((String)var13.getKey())) {
                              JsonElement var14 = (JsonElement)var13.getValue();
                              String var173 = (String)var13.getKey();
                              Object var204;
                              if (var14 == null) {
                                 var204 = JsonNull.INSTANCE;
                              } else {
                                 var204 = var14.deepCopy();
                              }

                              var10.add(var173, (JsonElement)var204);
                           }
                        }
                     }

                     JsonElement var247 = var9.get("enabled");
                     if (var247 != null && var247.isJsonPrimitive()) {
                        boolean var249;
                        try {
                           var249 = var247.getAsBoolean();
                        } catch (Exception var252) {
                           var249 = isEnabled(var233);
                        }

                        moduleEnabled.put(var233, var249);
                        var10.addProperty("enabled", var249);
                     } else if (!var10.has("enabled")) {
                        var10.addProperty("enabled", isEnabled(var233));
                     }

                     current.add(var233, var10);
                  }
               }
            }

            JsonObject var230 = var227;
            LinkedHashSet<String> var232 = new LinkedHashSet<>();

            for (String var239 : current.keySet()) {
               if (!var239.startsWith("__")) {
                  var232.add(var239);
               }
            }

            try {
               var232.addAll(GuiData.get().modules.keySet());
            } catch (Throwable var251) {
            }

            try {
               for (ModuleBase var241 : ModuleRegistry.all()) {
                  var232.add(var241.getName());
               }
            } catch (Throwable var253) {
            }

            for (String var240 : var232) {
               if (!"Click GUI".equals(var240) && !var230.has(var240)) {
                  JsonElement var243 = current.get(var240);
                  JsonObject var149;
                  if (var243 != null && var243.isJsonObject()) {
                     var149 = var243.getAsJsonObject();
                  } else {
                     var149 = ConfigSchema.defaultModule(var240);
                  }

                  var149.addProperty("enabled", false);
                  current.add(var240, var149);
                  moduleEnabled.put(var240, false);
               }
            }

            current.addProperty("__rev", System.currentTimeMillis());
            rebuildLiveState();
            cachedJson = GSON.toJson(current);
            scheduleWrite();
         } catch (Exception var254) {
         }
      }
   }

   public static JsonObject getBlockColors(String var0) {
      try {
         JsonElement var3 = current.get(var0);
         if (var3 != null && var3.isJsonObject()) {
            JsonElement var4 = var3.getAsJsonObject().get("blockColors");
            return var4 != null && var4.isJsonObject() ? var4.getAsJsonObject() : new JsonObject();
         } else {
            return new JsonObject();
         }
      } catch (Exception var21) {
         return new JsonObject();
      }
   }

   public static Map<String, String> getKeybinds() {
      HashMap var0 = new HashMap();
      HashMap var2 = var0;

      for (Entry var4 : current.entrySet()) {
         String var5 = (String)var4.getKey();
         if (!var5.startsWith("__")) {
            JsonElement var6 = (JsonElement)var4.getValue();
            if (var6.isJsonObject()) {
               JsonElement var7 = var6.getAsJsonObject().get("bind");
               if (var7 != null && var7.isJsonPrimitive()) {
                  String var8 = var7.getAsString();
                  if (var8 != null && !var8.isEmpty() && !var8.equals("null")) {
                     var2.put(var5, var8);
                  }
               }
            }
         }
      }

      return var2;
   }

   private static synchronized void scheduleWrite() {
      if (pendingWrite != null) {
         pendingWrite.cancel(false);
      }

      pendingWrite = SCHEDULER.schedule(ClarityConfig::writeToDisk, 300L, TimeUnit.MILLISECONDS);
   }

   private static void writeToDisk() {
      try {
         String var10000 = GSON.toJson(current);
         Path var6 = CONFIG_PATH;
         String var9 = var10000;
         Charset var2 = StandardCharsets.UTF_8;
         OpenOption[] var10 = new OpenOption[0];
         Files.writeString(var6, var9, var2, var10);
      } catch (Exception var11) {
      }
   }

   public static void flushSync() {
      if (pendingWrite != null) {
         pendingWrite.cancel(false);
      }

      writeToDisk();
   }

   public static String getCustomCapeUrl(String var0) {
      return findCustomAsset("__customCapes", var0);
   }

   public static String getCustomSkinUrl(String var0) {
      return findCustomAsset("__customSkins", var0);
   }

   private static String findCustomAsset(String var0, String var1) {
      try {
         JsonElement var4 = current.get(var0);
         if (var4 == null || !var4.isJsonArray()) {
            return null;
         }

         for (JsonElement var6 : var4.getAsJsonArray()) {
            if (var6.isJsonObject()) {
               JsonObject var7 = var6.getAsJsonObject();
               JsonElement var8 = var7.get("id");
               if (var8 != null && var1.equals(var8.getAsString())) {
                  JsonElement var9 = var7.get("url");
                  String var38;
                  if (var9 != null) {
                     var38 = var9.getAsString();
                  } else {
                     var38 = null;
                  }

                  return var38;
               }
            }
         }
      } catch (Exception var39) {
      }

      return null;
   }

   static {
      GsonBuilder var6 = new GsonBuilder();
      GSON = var6.setPrettyPrinting().create();
      JsonObject var9 = new JsonObject();
      current = var9;
      ConcurrentHashMap var11 = new ConcurrentHashMap();
      moduleEnabled = var11;
      String[] var16 = new String[2];
      String var3 = "__activeProfile";
      var16[0] = var3;
      String var21 = "__rev";
      var16[1] = var21;
      GAME_OWNED = var16;
      HashMap var17 = new HashMap();
      recentLayout = var17;
   }

   private static int jdgaofisenufcjqh(int var0, int var1) {
      return var0 ^ var1;
   }
}
