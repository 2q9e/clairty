package need.clarity.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class LegacyConfigMigration {
   static final String CHINA_HAT = "China Hat";
   static final String HATS = "Hats";
   static final String[] CHINA_HAT_KEYS;

   private LegacyConfigMigration() {
   }

   public static boolean migrateChinaHat(JsonObject var0, boolean var1) {
      if (var0 == null) {
         return false;
      } else {
         JsonElement var5 = var0.remove("China Hat");
         if (var5 == null) {
            return false;
         } else if (!var5.isJsonObject()) {
            return true;
         } else {
            JsonObject var6 = var5.getAsJsonObject();
            boolean var7 = isTrue(var6.get("enabled"));
            JsonObject var8 = childObject(var0, "Hats");
            JsonObject var9 = childObject(var8, "values");
            JsonElement var10 = var6.get("values");
            JsonObject var81;
            if (var10 != null && var10.isJsonObject()) {
               var81 = var10.getAsJsonObject();
            } else {
               var81 = null;
            }

            JsonObject var11 = var81;

            for (String var15 : CHINA_HAT_KEYS) {
               JsonElement var49;
               if (var11 == null) {
                  var49 = null;
               } else {
                  var49 = var11.get(var15);
               }

               boolean var82;
               if (var49 != null && !var49.isJsonNull()) {
                  var82 = true;
               } else {
                  var82 = false;
               }

               if (var7) {
                  if (var82) {
                     var9.add(var15, var49.deepCopy());
                  } else {
                     var9.remove(var15);
                  }
               } else if (var82 && !var9.has(var15)) {
                  var9.add(var15, var49.deepCopy());
               }
            }

            if (var7) {
               var9.addProperty("Hat", "China Hat");
               var8.addProperty("enabled", true);
            } else if (var1 && !var8.has("enabled")) {
               var8.addProperty("enabled", false);
            }

            String var110 = primitiveString(var6.get("bind"));
            if (!isBlankBind(var110) && isBlankBind(primitiveString(var8.get("bind")))) {
               var8.addProperty("bind", var110);
            }

            return true;
         }
      }
   }

   private static JsonObject childObject(JsonObject var0, String var1) {
      JsonElement var5 = var0.get(var1);
      if (var5 != null && var5.isJsonObject()) {
         return var5.getAsJsonObject();
      } else {
         JsonObject var13 = new JsonObject();
         var0.add(var1, var13);
         return var13;
      }
   }

   private static boolean isTrue(JsonElement var0) {
      if (var0 != null && var0.isJsonPrimitive()) {
         try {
            return var0.getAsBoolean();
         } catch (Exception var7) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static String primitiveString(JsonElement var0) {
      String var5;
      if (var0 != null && var0.isJsonPrimitive()) {
         var5 = var0.getAsString();
      } else {
         var5 = null;
      }

      return var5;
   }

   private static boolean isBlankBind(String var0) {
      boolean var7;
      if (var0 != null && !var0.isEmpty() && !"null".equals(var0)) {
         var7 = false;
      } else {
         var7 = true;
      }

      return var7;
   }

   static {
      String[] var3 = new String[9];
      String var2 = "Color Mode";
      var3[0] = var2;
      String var12 = "Color Count";
      var3[1] = var12;
      String var13 = "Color 1";
      var3[2] = var13;
      String var14 = "Color 2";
      var3[3] = var14;
      String var15 = "Color 3";
      var3[4] = var15;
      String var16 = "Color 4";
      var3[5] = var16;
      String var17 = "Center Alpha";
      var3[6] = var17;
      String var18 = "Edge Alpha";
      var3[7] = var18;
      String var19 = "Rotation Speed";
      var3[8] = var19;
      CHINA_HAT_KEYS = var3;
   }
}
