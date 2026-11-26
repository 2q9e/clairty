package need.clarity.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class LegacyConfigMigration {
   static final String CHINA_HAT = "China Hat";
   static final String HATS = "Hats";
   static final String[] CHINA_HAT_KEYS;

   private LegacyConfigMigration() {
   }

   public static boolean migrateChinaHat(JsonObject config, boolean disableHatModuleWhenLegacyDisabled) {
      if (config == null) {
         return false;
      } else {
         JsonElement legacyHatElement = config.remove("China Hat");
         if (legacyHatElement == null) {
            return false;
         } else if (!legacyHatElement.isJsonObject()) {
            return true;
         } else {
            JsonObject legacyHatConfig = legacyHatElement.getAsJsonObject();
            boolean legacyHatEnabled = isTrue(legacyHatConfig.get("enabled"));
            JsonObject hatsConfig = childObject(config, "Hats");
            JsonObject hatValues = childObject(hatsConfig, "values");
            JsonElement legacyValuesElement = legacyHatConfig.get("values");
            JsonObject legacyValuesObject;
            if (legacyValuesElement != null && legacyValuesElement.isJsonObject()) {
               legacyValuesObject = legacyValuesElement.getAsJsonObject();
            } else {
               legacyValuesObject = null;
            }

            JsonObject legacyValues = legacyValuesObject;

            for (String settingKey : CHINA_HAT_KEYS) {
               JsonElement legacyValue;
               if (legacyValues == null) {
                  legacyValue = null;
               } else {
                  legacyValue = legacyValues.get(settingKey);
               }

               boolean hasLegacyValue;
               if (legacyValue != null && !legacyValue.isJsonNull()) {
                  hasLegacyValue = true;
               } else {
                  hasLegacyValue = false;
               }

               if (legacyHatEnabled) {
                  if (hasLegacyValue) {
                     hatValues.add(settingKey, legacyValue.deepCopy());
                  } else {
                     hatValues.remove(settingKey);
                  }
               } else if (hasLegacyValue && !hatValues.has(settingKey)) {
                  hatValues.add(settingKey, legacyValue.deepCopy());
               }
            }

            if (legacyHatEnabled) {
               hatValues.addProperty("Hat", "China Hat");
               hatsConfig.addProperty("enabled", true);
            } else if (disableHatModuleWhenLegacyDisabled && !hatsConfig.has("enabled")) {
               hatsConfig.addProperty("enabled", false);
            }

            String legacyBind = primitiveString(legacyHatConfig.get("bind"));
            if (!isBlankBind(legacyBind) && isBlankBind(primitiveString(hatsConfig.get("bind")))) {
               hatsConfig.addProperty("bind", legacyBind);
            }

            return true;
         }
      }
   }

   private static JsonObject childObject(JsonObject parentObject, String childKey) {
      JsonElement existingChild = parentObject.get(childKey);
      if (existingChild != null && existingChild.isJsonObject()) {
         return existingChild.getAsJsonObject();
      } else {
         JsonObject childObject = new JsonObject();
         parentObject.add(childKey, childObject);
         return childObject;
      }
   }

   private static boolean isTrue(JsonElement value) {
      if (value != null && value.isJsonPrimitive()) {
         try {
            return value.getAsBoolean();
         } catch (Exception ignoredBooleanConversionFailure) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static String primitiveString(JsonElement value) {
      String primitiveValue;
      if (value != null && value.isJsonPrimitive()) {
         primitiveValue = value.getAsString();
      } else {
         primitiveValue = null;
      }

      return primitiveValue;
   }

   private static boolean isBlankBind(String bindValue) {
      boolean isBlank;
      if (bindValue != null && !bindValue.isEmpty() && !"null".equals(bindValue)) {
         isBlank = false;
      } else {
         isBlank = true;
      }

      return isBlank;
   }

   static {
      String[] chinaHatKeys = new String[9];
      String colorModeKey = "Color Mode";
      chinaHatKeys[0] = colorModeKey;
      String colorCountKey = "Color Count";
      chinaHatKeys[1] = colorCountKey;
      String firstColorKey = "Color 1";
      chinaHatKeys[2] = firstColorKey;
      String secondColorKey = "Color 2";
      chinaHatKeys[3] = secondColorKey;
      String thirdColorKey = "Color 3";
      chinaHatKeys[4] = thirdColorKey;
      String fourthColorKey = "Color 4";
      chinaHatKeys[5] = fourthColorKey;
      String centerAlphaKey = "Center Alpha";
      chinaHatKeys[6] = centerAlphaKey;
      String edgeAlphaKey = "Edge Alpha";
      chinaHatKeys[7] = edgeAlphaKey;
      String rotationSpeedKey = "Rotation Speed";
      chinaHatKeys[8] = rotationSpeedKey;
      CHINA_HAT_KEYS = chinaHatKeys;
   }
}
