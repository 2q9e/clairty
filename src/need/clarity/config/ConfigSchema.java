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
      } catch (Throwable var1) {
         return null;
      }
   }

   public static boolean defaultEnabled(String var0) {
      if ("Click GUI".equals(var0)) {
         return true;
      } else {
         GuiData var3 = data();
         boolean var10;
         if (var3 != null && var3.defaultOn.contains(var0)) {
            var10 = true;
         } else {
            var10 = false;
         }

         return var10;
      }
   }

   public static JsonObject defaultModule(String var0) {
      JsonObject var1 = new JsonObject();
      var1.addProperty("enabled", defaultEnabled(var0));
      JsonObject var15 = new JsonObject();
      var1.add("values", var15);
      var1.add("bind", JsonNull.INSTANCE);
      var1.addProperty("bindMode", "toggle");
      return var1;
   }

   public static void normalizeRoot(JsonObject var0) {
      if (var0 != null) {
         normalizeModules(var0);
         JsonElement var4 = var0.get("__profiles");
         if (var4 != null) {
            if (!var4.isJsonObject()) {
               var0.remove("__profiles");
            } else {
               JsonObject var5 = var4.getAsJsonObject();
               Set<String> var106 = var5.keySet();

               for (String var7 : new ArrayList<>(var106)) {
                  JsonElement var8 = var5.get(var7);
                  if (!var7.isBlank() && var8 != null && var8.isJsonObject()) {
                     normalizeSnapshot(var8.getAsJsonObject());
                  } else {
                     var5.remove(var7);
                  }
               }
            }
         }

         JsonElement var111 = var0.get("__binds");
         if (var111 != null) {
            if (!var111.isJsonArray()) {
               var0.remove("__binds");
            } else {
               JsonArray var65 = new JsonArray();
               JsonArray var113 = var65;

               for (JsonElement var117 : var111.getAsJsonArray()) {
                  if (var117.isJsonObject()) {
                     JsonObject var118 = var117.getAsJsonObject();
                     String var10 = str(var118.get("name"));
                     if (var10 != null && !var10.isBlank()) {
                        if (!(var118.get("binds") instanceof JsonObject)) {
                           JsonObject var109 = new JsonObject();
                           var118.add("binds", var109);
                        }

                        var113.add(var118);
                     }
                  }
               }

               var0.add("__binds", var113);
            }
         }

         JsonElement var112 = var0.get("__serverProfiles");
         if (var112 != null) {
            if (!var112.isJsonObject()) {
               var0.remove("__serverProfiles");
            } else {
               JsonObject var114 = var112.getAsJsonObject();
               Set<String> var108 = var114.keySet();

               for (String var9 : new ArrayList<>(var108)) {
                  if (str(var114.get(var9)) == null) {
                     var114.remove(var9);
                  }
               }
            }
         }
      }
   }

   public static void normalizeSnapshot(JsonObject var0) {
      if (var0 != null) {
         for (String var18 : NEVER_IN_SNAPSHOT) {
            var0.remove(var18);
         }

         normalizeModules(var0);
      }
   }

   public static void normalizeModules(JsonObject var0) {
      Set<String> var23 = var0.keySet();

      for (String var6 : new ArrayList<>(var23)) {
         if (!var6.startsWith("__")) {
            if (var6.isBlank()) {
               var0.remove(var6);
            } else {
               var0.add(var6, normalizeModule(var6, var0.get(var6)));
            }
         }
      }
   }

   public static JsonObject normalizeModule(String var0, JsonElement var1) {
      JsonObject var70;
      if (var1 != null && var1.isJsonObject()) {
         var70 = var1.getAsJsonObject();
      } else {
         JsonObject var43 = new JsonObject();
         var70 = var43;
         Boolean var71 = bool(var1);
         if (var71 != null) {
            var43.addProperty("enabled", var71);
         }
      }

      Boolean var6 = bool(var70.get("enabled"));
      String var48 = "enabled";
      boolean var60;
      if (var6 != null) {
         var60 = var6;
      } else {
         var60 = defaultEnabled(var0);
      }

      Boolean var61 = var60;
      var70.addProperty(var48, var61);
      JsonElement var7 = var70.get("values");
      JsonObject var42;
      if (var7 != null && var7.isJsonObject()) {
         var42 = var7.getAsJsonObject();
      } else {
         var42 = new JsonObject();
      }

      coerceValues(var0, var42);
      var70.add("values", var42);
      String var9 = str(var70.get("bind"));
      if (var9 != null && !var9.isBlank() && !"null".equals(var9)) {
         var70.addProperty("bind", var9);
      } else {
         var70.add("bind", JsonNull.INSTANCE);
      }

      String var10000 = str(var70.get("bindMode"));
      String var56 = "bindMode";
      String var64 = "hold";
      String var5 = var10000;
      String var66;
      if (var64.equals(var5)) {
         var66 = "hold";
      } else {
         var66 = "toggle";
      }

      var70.addProperty(var56, var66);
      return var70;
   }

   private static void coerceValues(String var0, JsonObject var1) {
      GuiData var5 = data();
      GuiData$Module var90;
      if (var5 == null) {
         var90 = null;
      } else {
         var90 = var5.modules.get(var0);
      }

      HashMap var20 = new HashMap();
      HashMap var7 = var20;
      if (var90 != null) {
         for (GuiData$Setting var119 : var90.settings) {
            var7.put(var119.name, var119.type);
         }
      }

      Set<String> var106 = var1.keySet();

      for (String var9 : new ArrayList<>(var106)) {
         JsonElement var10 = var1.get(var9);
         if (var10 != null && !var10.isJsonNull()) {
            String var11 = (String)var7.get(var9);
            if (var11 != null) {
               byte var13 = -1;
               int var125 = var11.hashCode() ^ 1732918558;
               switch (OpaqueControlFlow.transformSwitchKey(var125)) {
                  case 41840016:
                     if (var11.equals("select")) {
                        var13 = 2;
                     }
                     break;
                  case 208161085:
                     if (var11.equals("range")) {
                        var13 = 0;
                     }
                     break;
                  case 262500419:
                     if (var11.equals("check")) {
                        var13 = 1;
                     }
               }

               var125 = var13 ^ 1212206984;
               switch (OpaqueControlFlow.transformSwitchKey(var125)) {
                  case 201185879:
                     if (!var10.isJsonPrimitive()) {
                        var1.remove(var9);
                     } else {
                        JsonPrimitive var14 = var10.getAsJsonPrimitive();
                        if (!var14.isNumber()) {
                           try {
                              var1.addProperty(var9, Double.parseDouble(var14.getAsString().trim()));
                           } catch (Exception var126) {
                              var1.remove(var9);
                           }
                        }
                     }
                     break;
                  case 201185881:
                     Boolean var120 = bool(var10);
                     if (var120 == null) {
                        var1.remove(var9);
                     } else {
                        var1.addProperty(var9, var120);
                     }
                     break;
                  case 201185883:
                     if (!var10.isJsonPrimitive()) {
                        var1.remove(var9);
                     } else if (!var10.getAsJsonPrimitive().isString()) {
                        var1.addProperty(var9, var10.getAsString());
                     }
               }
            }
         } else {
            var1.remove(var9);
         }
      }
   }

   public static JsonObject snapshot(JsonObject var0, Collection<String> var1) {
      JsonObject var2 = new JsonObject();
      JsonObject var4 = var2;

      for (Entry var6 : var0.entrySet()) {
         if (!((String)var6.getKey()).startsWith("__")) {
            var4.add((String)var6.getKey(), ((JsonElement)var6.getValue()).deepCopy());
         }
      }

      if (var1 != null) {
         for (String var68 : var1) {
            if (!var4.has(var68)) {
               var4.add(var68, defaultModule(var68));
            }
         }
      }

      for (String var8 : SNAPSHOT_EXTRAS) {
         JsonElement var9 = var0.get(var8);
         if (var9 != null && !var9.isJsonNull()) {
            var4.add(var8, var9.deepCopy());
         }
      }

      normalizeSnapshot(var4);
      return var4;
   }

   static Boolean bool(JsonElement var0) {
      if (var0 != null && var0.isJsonPrimitive()) {
         JsonPrimitive var5 = var0.getAsJsonPrimitive();
         if (var5.isBoolean()) {
            return var5.getAsBoolean();
         } else if (var5.isNumber()) {
            boolean var36;
            if (var5.getAsDouble() != 0.0) {
               var36 = true;
            } else {
               var36 = false;
            }

            return var36;
         } else {
            String var6 = var5.getAsString().trim();
            if (var6.equalsIgnoreCase("true")) {
               return true;
            } else {
               return var6.equalsIgnoreCase("false") ? false : null;
            }
         }
      } else {
         return null;
      }
   }

   static String str(JsonElement var0) {
      String var5;
      if (var0 != null && var0.isJsonPrimitive()) {
         var5 = var0.getAsString();
      } else {
         var5 = null;
      }

      return var5;
   }

   static {
      String[] var3 = new String[3];
      String var2 = "__theme";
      var3[0] = var2;
      String var14 = "__customCapes";
      var3[1] = var14;
      String var15 = "__customSkins";
      var3[2] = var15;
      SNAPSHOT_EXTRAS = var3;
      String[] var5 = new String[6];
      String var16 = "__profiles";
      var5[0] = var16;
      String var17 = "__binds";
      var5[1] = var17;
      String var18 = "__serverProfiles";
      var5[2] = var18;
      String var19 = "__activeProfile";
      var5[3] = var19;
      String var20 = "__rev";
      var5[4] = var20;
      String var21 = "__webPrefs";
      var5[5] = var21;
      NEVER_IN_SNAPSHOT = var5;
   }
}
