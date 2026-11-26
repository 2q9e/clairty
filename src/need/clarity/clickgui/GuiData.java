package need.clarity.clickgui;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GuiData {
   public final LinkedHashMap<String, List<GuiData.Module>> categories = new LinkedHashMap<>();
   public final Map<String, GuiData.Module> modules = new LinkedHashMap<>();
   public final LinkedHashMap<String, List<String>> themes = new LinkedHashMap<>();
   public final List<String> capes = new ArrayList<>();
   public final Set<String> defaultOn = new HashSet<>();
   private static GuiData cached;

   public static synchronized GuiData get() {
      if (cached == null) {
         cached = load(readHtml());
      }

      return cached;
   }

   public static String readHtml() {
      try {
         String html;
         try (InputStream resourceStream = GuiData.class.getResourceAsStream("/assets/clarity/Clarity.html")) {
            html = resourceStream == null ? "" : new String(resourceStream.readAllBytes(), StandardCharsets.UTF_8);
         }

         return html;
      } catch (Exception ignored) {
         return "";
      }
   }

   public static GuiData load(String html) {
      GuiData data = new GuiData();
      Object categoriesValue = JsLiteral.after(html, "const categories=");
      Object moduleSettingsValue = JsLiteral.after(html, "const moduleSettings=");
      Object themesValue = JsLiteral.after(html, "const themes=");
      Object capesValue = JsLiteral.after(html, "const CAPES=");
      Map<?, ?> moduleSettingsByName = moduleSettingsValue instanceof Map<?, ?> settings ? settings : Map.of();
      if (categoriesValue instanceof Map<?, ?> categoryEntries) {
         for (Map.Entry<?, ?> categoryEntry : categoryEntries.entrySet()) {
            String categoryName = String.valueOf(categoryEntry.getKey());
            ArrayList<GuiData.Module> modulesInCategory = new ArrayList<>();
            if (categoryEntry.getValue() instanceof List<?> moduleDefinitions) {
               for (Object moduleDefinition : moduleDefinitions) {
                  if (moduleDefinition instanceof List<?> moduleFields && !moduleFields.isEmpty()) {
                     String moduleName = String.valueOf(moduleFields.get(0));
                     String moduleDescription = moduleFields.size() > 1 ? String.valueOf(moduleFields.get(1)) : "";
                     GuiData.Module module = new GuiData.Module(moduleName, moduleDescription, categoryName);
                     Object settingDefinitions = moduleSettingsByName.get(moduleName);
                     if (settingDefinitions instanceof List<?> settingRows) {
                        for (Object settingDefinition : settingRows) {
                           if (settingDefinition instanceof List<?> settingFields && settingFields.size() >= 2) {
                              module.settings.add(new GuiData.Setting(settingFields));
                           }
                        }
                     }

                     modulesInCategory.add(module);
                     data.modules.put(moduleName, module);
                  }
               }
            }

            data.categories.put(categoryName, modulesInCategory);
         }
      }

      if (themesValue instanceof Map<?, ?> themeEntries) {
         for (Map.Entry<?, ?> themeEntry : themeEntries.entrySet()) {
            ArrayList<String> themeValues = new ArrayList<>();
            Object themeDefinition = themeEntry.getValue();
            if (themeDefinition instanceof List<?> themeDefinitionValues) {
               for (Object themeValue : themeDefinitionValues) {
                  themeValues.add(String.valueOf(themeValue));
               }
            }

            if (themeValues.size() >= 5) {
               data.themes.put(String.valueOf(themeEntry.getKey()), themeValues);
            }
         }
      }

      Matcher defaultEnabledStateMatcher = Pattern.compile("state\\[\"([^\"]+)\"\\]\\.enabled\\s*=\\s*true").matcher(html);

      while (defaultEnabledStateMatcher.find()) {
         data.defaultOn.add(defaultEnabledStateMatcher.group(1));
      }

      if (capesValue instanceof List<?> capeDefinitions) {
         for (Object capeDefinition : capeDefinitions) {
            if (capeDefinition instanceof Map<?, ?> capeData && capeData.get("id") != null) {
               data.capes.add(String.valueOf(capeData.get("id")));
            }
         }
      }

      return data;
   }

   static String str(List<Object> values, int index) {
      return values.size() > index && values.get(index) != null ? String.valueOf(values.get(index)) : "";
   }

   @SuppressWarnings("unchecked")
   static Map<String, Object> cast(Map<?, ?> values) {
      return (Map<String, Object>)values;
   }

   public static final class Module {
      public final String name;
      public final String description;
      public final String category;
      public final List<GuiData.Setting> settings = new ArrayList<>();

      Module(String name, String description, String category) {
         this.name = name;
         this.description = description;
         this.category = category;
      }
   }

   public static final class Setting {
      public final String name;
      public final String type;
      public final List<Object> rawDefinition;
      public final Map<String, Object> metadata;

      public static Setting of(List<Object> rawSetting) {
         return new Setting(rawSetting);
      }

      Setting(List<?> rawSetting) {
         this.rawDefinition = new ArrayList<>(rawSetting);
         this.name = GuiData.str(this.rawDefinition, 0);
         this.type = GuiData.str(this.rawDefinition, 1);
         this.metadata = (this.rawDefinition.isEmpty() ? null : this.rawDefinition.get(this.rawDefinition.size() - 1)) instanceof Map<?, ?> metadataMap && this.rawDefinition.size() > 2
            ? GuiData.cast(metadataMap)
            : null;
      }

      public Object arg(int argumentIndex) {
         return this.rawDefinition.size() > argumentIndex ? this.rawDefinition.get(argumentIndex) : null;
      }

      public double num(int optionIndex, double fallbackValue) {
         if (this.arg(2) instanceof List<?> numericOptions && numericOptions.size() > optionIndex) {
            Object optionValue = numericOptions.get(optionIndex);
            if (optionValue instanceof Number) {
               return ((Number)optionValue).doubleValue();
            }
         }

         return fallbackValue;
      }

      public List<String> options() {
         Object optionValues = this.arg(2);
         ArrayList<String> optionNames = new ArrayList<>();
         if (optionValues instanceof List<?> options) {
            for (Object optionValue : options) {
               if (optionValue != null) {
                  optionNames.add(String.valueOf(optionValue));
               }
            }
         }

         return optionNames;
      }

      public Map<String, List<String>> groups() {
         if (this.metadata != null && this.metadata.get("groups") instanceof Map<?, ?> groupDefinitions) {
            LinkedHashMap<String, List<String>> groups = new LinkedHashMap<>();

            for (Map.Entry<?, ?> groupEntry : groupDefinitions.entrySet()) {
               ArrayList<String> groupOptions = new ArrayList<>();
               Object rawOptions = groupEntry.getValue();
               if (rawOptions instanceof List<?> options) {
                  for (Object option : options) {
                     groupOptions.add(String.valueOf(option));
                  }
               }

               groups.put(String.valueOf(groupEntry.getKey()), groupOptions);
            }

            return groups;
         } else {
            return null;
         }
      }

      public Object defaultValue() {
         String settingType = this.type;

         return switch (settingType) {
            case "range" -> this.num(2, 0.0);
            case "check" -> this.arg(2) instanceof Boolean enabledByDefault ? enabledByDefault : Boolean.FALSE;
            case "select" -> this.arg(3) != null ? String.valueOf(this.arg(3)) : (this.options().isEmpty() ? "" : this.options().get(0));
            case "multiselect" -> this.arg(3) instanceof List<?> selectedOptions ? new ArrayList<>(selectedOptions) : new ArrayList<>();
            case "blockpicker", "itempicker" -> new ArrayList<>();
            default -> this.arg(2) != null && !(this.arg(2) instanceof Map<?, ?>) ? (this.arg(2) instanceof List<?> ? "" : String.valueOf(this.arg(2))) : "";
         };
      }

      public String placeholder() {
         Object placeholderValue = this.arg(3);
         return placeholderValue instanceof String ? (String)placeholderValue : "";
      }
   }
}
