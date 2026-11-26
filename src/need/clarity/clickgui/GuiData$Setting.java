package need.clarity.clickgui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class GuiData$Setting {
   public final String name;
   public final String type;
   public final List<Object> rawDefinition;
   public final Map<String, Object> metadata;

   public static GuiData$Setting of(List<Object> rawSetting) {
      return new GuiData$Setting(rawSetting);
   }

   GuiData$Setting(List<Object> rawSetting) {
      this.rawDefinition = rawSetting;
      this.name = GuiData.str(rawSetting, 0);
      this.type = GuiData.str(rawSetting, 1);
      this.metadata = (rawSetting.isEmpty() ? null : rawSetting.get(rawSetting.size() - 1)) instanceof Map metadataMap && rawSetting.size() > 2
         ? GuiData.cast(metadataMap)
         : null;
   }

   public Object arg(int argumentIndex) {
      return this.rawDefinition.size() > argumentIndex ? this.rawDefinition.get(argumentIndex) : null;
   }

   public double num(int optionIndex, double fallbackValue) {
      if (this.arg(2) instanceof List numericOptions && numericOptions.size() > optionIndex) {
         Object optionValue = numericOptions.get(optionIndex);
         if (optionValue instanceof Number) {
            return ((Number)optionValue).doubleValue();
         }
      }

      return fallbackValue;
   }

   public List<String> options() {
      Object optionValues = this.arg(2);
      ArrayList optionNames = new ArrayList();
      if (optionValues instanceof List) {
         for (Object optionValue : (List)optionValues) {
            if (optionValue != null) {
               optionNames.add(String.valueOf(optionValue));
            }
         }
      }

      return optionNames;
   }

   public Map<String, List<String>> groups() {
      if (this.metadata != null && this.metadata.get("groups") instanceof Map<?, ?> groupDefinitions) {
         LinkedHashMap groups = new LinkedHashMap();

         for (Map.Entry<?, ?> groupEntry : groupDefinitions.entrySet()) {
            ArrayList groupOptions = new ArrayList();
            Object rawOptions = groupEntry.getValue();
            if (rawOptions instanceof List) {
               for (Object option : (List)rawOptions) {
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
         case "multiselect" -> this.arg(3) instanceof List selectedOptions ? new ArrayList(selectedOptions) : new ArrayList();
         case "blockpicker", "itempicker" -> new ArrayList();
         default -> this.arg(2) != null && !(this.arg(2) instanceof Map) ? (this.arg(2) instanceof List ? "" : String.valueOf(this.arg(2))) : "";
      };
   }

   public String placeholder() {
      Object placeholderValue = this.arg(3);
      return placeholderValue instanceof String ? (String)placeholderValue : "";
   }
}
