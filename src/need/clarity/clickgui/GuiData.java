package need.clarity.clickgui;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GuiData {
   public final LinkedHashMap<String, List<GuiData$Module>> categories = new LinkedHashMap<>();
   public final Map<String, GuiData$Module> modules = new LinkedHashMap<>();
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
      Map moduleSettingsByName = moduleSettingsValue instanceof Map settings ? settings : Map.of();
      if (categoriesValue instanceof Map<?, ?> categoryEntries) {
         for (Map.Entry<?, ?> categoryEntry : categoryEntries.entrySet()) {
            String categoryName = String.valueOf(categoryEntry.getKey());
            ArrayList<GuiData$Module> modulesInCategory = new ArrayList<>();
            if (categoryEntry.getValue() instanceof List moduleDefinitions) {
               for (Object moduleDefinition : moduleDefinitions) {
                  if (moduleDefinition instanceof List moduleFields && !moduleFields.isEmpty()) {
                     String moduleName = String.valueOf(moduleFields.get(0));
                     String moduleDescription = moduleFields.size() > 1 ? String.valueOf(moduleFields.get(1)) : "";
                     GuiData$Module module = new GuiData$Module(moduleName, moduleDescription, categoryName);
                     Object settingDefinitions = moduleSettingsByName.get(moduleName);
                     if (settingDefinitions instanceof List) {
                        for (Object settingDefinition : (List)settingDefinitions) {
                           if (settingDefinition instanceof List settingFields && settingFields.size() >= 2) {
                              module.settings.add(new GuiData$Setting(settingFields));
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
            if (themeDefinition instanceof List) {
               for (Object themeValue : (List)themeDefinition) {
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

      if (capesValue instanceof List) {
         for (Object capeDefinition : (List)capesValue) {
            if (capeDefinition instanceof Map capeData && capeData.get("id") != null) {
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
}
