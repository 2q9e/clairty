package need.clarity.clickgui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class GuiData$Setting {
   public final String name;
   public final String type;
   public final List<Object> raw;
   public final Map<String, Object> meta;

   public static GuiData$Setting of(List<Object> var0) {
      return new GuiData$Setting(var0);
   }

   GuiData$Setting(List<Object> var1) {
      this.raw = var1;
      this.name = GuiData.str(var1, 0);
      this.type = GuiData.str(var1, 1);
      this.meta = (var1.isEmpty() ? null : var1.get(var1.size() - 1)) instanceof Map var3 && var1.size() > 2 ? GuiData.cast(var3) : null;
   }

   public Object arg(int var1) {
      return this.raw.size() > var1 ? this.raw.get(var1) : null;
   }

   public double num(int var1, double var2) {
      if (this.arg(2) instanceof List var5 && var5.size() > var1) {
         Object var7 = var5.get(var1);
         if (var7 instanceof Number) {
            return ((Number)var7).doubleValue();
         }
      }

      return var2;
   }

   public List<String> options() {
      Object var1 = this.arg(2);
      ArrayList var2 = new ArrayList();
      if (var1 instanceof List) {
         for (Object var5 : (List)var1) {
            if (var5 != null) {
               var2.add(String.valueOf(var5));
            }
         }
      }

      return var2;
   }

   public Map<String, List<String>> groups() {
      if (this.meta != null && this.meta.get("groups") instanceof Map<?, ?> var1) {
         LinkedHashMap var9 = new LinkedHashMap();

         for (Map.Entry<?, ?> var4 : var1.entrySet()) {
            ArrayList var5 = new ArrayList();
            Object var7 = var4.getValue();
            if (var7 instanceof List) {
               for (Object var8 : (List)var7) {
                  var5.add(String.valueOf(var8));
               }
            }

            var9.put(String.valueOf(var4.getKey()), var5);
         }

         return var9;
      } else {
         return null;
      }
   }

   public Object defaultValue() {
      String var1 = this.type;

      return switch (var1) {
         case "range" -> this.num(2, 0.0);
         case "check" -> this.arg(2) instanceof Boolean var5 ? var5 : Boolean.FALSE;
         case "select" -> this.arg(3) != null ? String.valueOf(this.arg(3)) : (this.options().isEmpty() ? "" : this.options().get(0));
         case "multiselect" -> this.arg(3) instanceof List var3 ? new ArrayList(var3) : new ArrayList();
         case "blockpicker", "itempicker" -> new ArrayList();
         default -> this.arg(2) != null && !(this.arg(2) instanceof Map) ? (this.arg(2) instanceof List ? "" : String.valueOf(this.arg(2))) : "";
      };
   }

   public String placeholder() {
      Object var2 = this.arg(3);
      return var2 instanceof String ? (String)var2 : "";
   }
}
