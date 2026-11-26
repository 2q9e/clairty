package need.clarity.modules;

import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;

public abstract class ModuleBase {
   private final String name;
   private final String category;
   private boolean enabled;
   private boolean enableHookRan;

   protected ModuleBase(String name, String category) {
      this.name = name;
      this.category = category;
      this.enabled = ClarityConfig.isEnabled(name);
      ModuleRegistry.register(this);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onTick() {
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void ensureEnableHook() {
      if (this.enabled && !this.enableHookRan) {
         this.enableHookRan = true;

         try {
            this.onEnable();
         } catch (Throwable enableFailure) {
         }
      }
   }

   public void setEnabled(boolean enabled) {
      if (this.enabled == enabled) {
         if (enabled) {
            this.ensureEnableHook();
         }
      } else {
         this.enabled = enabled;
         ClarityConfig.setModuleEnabled(this.name, enabled);
         if (enabled) {
            this.enableHookRan = true;
            this.onEnable();
         } else {
            this.enableHookRan = false;
            this.onDisable();
         }

         try {
            Object[] notificationArguments = new Object[2];
            String moduleName = this.name;
            notificationArguments[0] = moduleName;
            Boolean enabledValue = enabled;
            notificationArguments[1] = enabledValue;
            Hooks.run1("Notifications.moduleToggled", notificationArguments);
         } catch (Throwable notificationFailure) {
         }
      }
   }

   public void toggle() {
      boolean nextEnabledState = !this.enabled;
      this.setEnabled(nextEnabledState);
   }

   public String getName() {
      return this.name;
   }

   public String getCategory() {
      return this.category;
   }

   @SuppressWarnings("unchecked")
   protected <T> T getSetting(String settingName, T defaultValue) {
      Object settingValue = ClarityConfig.getSetting(this.name, settingName);
      if (settingValue != null && defaultValue != null) {
         try {
            if (settingValue instanceof String stringValue && !(defaultValue instanceof String)) {
               String trimmedValue = stringValue.trim();
               if (defaultValue instanceof Boolean) {
                  if (!trimmedValue.equalsIgnoreCase("true") && !trimmedValue.equalsIgnoreCase("false")) {
                     return (T)defaultValue;
                  }

                  return (T)Boolean.valueOf(trimmedValue);
               }

               if (defaultValue instanceof Number) {
                  settingValue = Double.parseDouble(trimmedValue);
               }
            }

            if (settingValue instanceof Boolean booleanSetting && defaultValue instanceof Number) {
               double numericBooleanValue;
               if (booleanSetting) {
                  numericBooleanValue = 1.0;
               } else {
                  numericBooleanValue = 0.0;
               }

               settingValue = numericBooleanValue;
            }

            if (settingValue instanceof Number numericSetting) {
               if (defaultValue instanceof Integer) {
                  return (T)Integer.valueOf(numericSetting.intValue());
               }

               if (defaultValue instanceof Long) {
                  return (T)Long.valueOf(numericSetting.longValue());
               }

               if (defaultValue instanceof Float) {
                  return (T)Float.valueOf(numericSetting.floatValue());
               }

               if (defaultValue instanceof Double) {
                  return (T)Double.valueOf(numericSetting.doubleValue());
               }

               if (defaultValue instanceof Boolean) {
                  boolean booleanValue = numericSetting.doubleValue() != 0.0;
                  return (T)Boolean.valueOf(booleanValue);
               }
            }

            if (defaultValue instanceof String && !(settingValue instanceof String)) {
               return (T)String.valueOf(settingValue);
            } else {
               Object resolvedValue;
               if (defaultValue.getClass().isInstance(settingValue)) {
                  resolvedValue = settingValue;
               } else {
                  resolvedValue = defaultValue;
               }

               return (T)resolvedValue;
            }
         } catch (RuntimeException settingConversionFailure) {
            return (T)defaultValue;
         }
      } else {
         Object settingValueOrDefault;
         if (settingValue == null) {
            settingValueOrDefault = defaultValue;
         } else {
            settingValueOrDefault = settingValue;
         }

         return (T)settingValueOrDefault;
      }
   }

   protected void putSetting(String settingName, Object value) {
      ClarityConfig.putSetting(this.name, settingName, value);
   }
}
