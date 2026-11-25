package need.clarity.modules.visual;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import need.clarity.config.ClarityConfig;

public final class VisualSettingLookup {
   private static final Map<String, Supplier<String>> LOOKUPS;

   private VisualSettingLookup() {
   }

   public static String lookupVisualSetting(String key) {
      Supplier<String> lookup = LOOKUPS.get(key);
      if (lookup == null) {
         return null;
      }

      try {
         String value = lookup.get();
         return value != null && !value.isEmpty() ? value : null;
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static void registerStringSetting(String key, String moduleName, String settingName, String fallback) {
      LOOKUPS.put(key, () -> getStringSetting(moduleName, settingName, fallback));
   }

   private static void registerBooleanSetting(
      String key,
      String moduleName,
      String settingName,
      boolean defaultValue,
      String enabledValue,
      String disabledValue
   ) {
      LOOKUPS.put(
         key,
         () -> getBooleanSetting(moduleName, settingName, defaultValue) ? enabledValue : disabledValue
      );
   }

   private static String getStringSetting(String moduleName, String settingName, String fallback) {
      Object value = ClarityConfig.getSetting(moduleName, settingName);
      return value instanceof String stringValue && !stringValue.isEmpty() ? stringValue : fallback;
   }

   private static boolean getBooleanSetting(String moduleName, String settingName, boolean defaultValue) {
      Object value = ClarityConfig.getSetting(moduleName, settingName);
      return value instanceof Boolean booleanValue ? booleanValue : defaultValue;
   }

   static {
      Map<String, Supplier<String>> lookups = new HashMap<>();
      LOOKUPS = lookups;
      registerStringSetting("Kill Aura", "Kill Aura", "Aim At", "Dynamic");
      registerStringSetting("Auto Anchor", "Auto Anchor", "Anchor Mode", "Normal");
      registerStringSetting("Chest Stealer", "Chest Stealer", "Collection Mode", "Normal");
      registerStringSetting("Overtick", "Overtick", "Release Mode", "Flow");
      registerStringSetting("Disabler", "Disabler", "Mode", "Spartan Trident");
      registerStringSetting("Client Spoofer", "Client Spoofer", "Client", "Vanilla");
      registerStringSetting("Anti Cob", "Anti Cob", "Mode", "Water");
      registerStringSetting("WindCharge", "WindCharge", "Mode", "Immediate");
      registerStringSetting("MoveFix", "MoveFix", "Mode", "Silent");
      registerStringSetting("Fly", "Fly", "Mode", "Creative");
      registerStringSetting("NoFall", "NoFall", "Mode", "Normal");
      registerStringSetting("Animations", "Animations", "Mode", "Simple");
      registerStringSetting("Tracers", "Tracers", "Style", "Lines");
      registerStringSetting("Hats", "Hats", "Hat", "China Hat");
      registerStringSetting("Hand Shaders", "Hand Shaders", "Shader", "Chroma");
      registerStringSetting("Player ESP", "Player ESP", "Mode", "Outline");
      registerStringSetting("Hit Particles", "Hit Particles", "Particle", "Crit");
      registerStringSetting("Hit Sounds", "Hit Sounds", "Sound", "Attack Crit");
      registerStringSetting("Kill Sounds", "Kill Sounds", "Sound", "Headshot");
      registerStringSetting("Chams", "Chams", "Mode", "Color");
      registerStringSetting("Jump Effect", "Jump Effect", "Particle", "Cloud");
      registerStringSetting("Wings", "Wings", "Style", "Angel");
      registerStringSetting("Target ESP", "Target ESP", "Mode", "Box");
      registerStringSetting("Particles", "Particles", "Particle", "Snowflake");
      registerStringSetting("Kill Effect", "Kill Effect", "Effect", "Shockwave");
      registerStringSetting("Player Model", "Player Model", "Model", "Kenny");
      registerBooleanSetting("Aim Assist", "Aim Assist", "Silent Rotations", false, "Silent", "Normal");
      registerBooleanSetting("Auto Armour", "Auto Armour", "Silent", false, "Silent", "Normal");
      registerBooleanSetting("Inventory Cleaner", "Inventory Cleaner", "Silent", false, "Silent", "Normal");
      registerBooleanSetting("Silent Totem", "Silent Totem", "Bypass", true, "Bypass", "Normal");
      registerBooleanSetting("Inventory Walk", "Inventory Walk", "Grim", false, "Grim", "Normal");
      LOOKUPS.put("Aura", () -> {
         String mode = getStringSetting("Aura", "Mode", "Orbiting");
         return switch (mode) {
            case "Orbiting" -> getStringSetting("Aura", "Orbit Style", "Shards");
            case "Elemental" -> getStringSetting("Aura", "Element", "Flame");
            default -> mode;
         };
      });
   }
}
