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
         String var1;
         try (InputStream var0 = GuiData.class.getResourceAsStream("/assets/clarity/Clarity.html")) {
            var1 = var0 == null ? "" : new String(var0.readAllBytes(), StandardCharsets.UTF_8);
         }

         return var1;
      } catch (Exception var5) {
         return "";
      }
   }

   public static GuiData load(String var0) {
      GuiData var1 = new GuiData();
      Object var2 = JsLiteral.after(var0, "const categories=");
      Object var3 = JsLiteral.after(var0, "const moduleSettings=");
      Object var4 = JsLiteral.after(var0, "const themes=");
      Object var5 = JsLiteral.after(var0, "const CAPES=");
      Map var6 = var3 instanceof Map var7 ? var7 : Map.of();
      if (var2 instanceof Map<?, ?> var23) {
         for (Map.Entry<?, ?> var9 : var23.entrySet()) {
            String var10 = String.valueOf(var9.getKey());
            ArrayList var11 = new ArrayList();
            if (var9.getValue() instanceof List var12) {
               for (Object var14 : var12) {
                  if (var14 instanceof List var15 && !var15.isEmpty()) {
                     String var16 = String.valueOf(var15.get(0));
                     String var17 = var15.size() > 1 ? String.valueOf(var15.get(1)) : "";
                     GuiData$Module var18 = new GuiData$Module(var16, var17, var10);
                     Object var21 = var6.get(var16);
                     if (var21 instanceof List) {
                        for (Object var22 : (List)var21) {
                           if (var22 instanceof List var20 && var20.size() >= 2) {
                              var18.settings.add(new GuiData$Setting(var20));
                           }
                        }
                     }

                     var11.add(var18);
                     var1.modules.put(var16, var18);
                  }
               }
            }

            var1.categories.put(var10, var11);
         }
      }

      if (var4 instanceof Map<?, ?> var24) {
         for (Map.Entry<?, ?> var28 : var24.entrySet()) {
            ArrayList var30 = new ArrayList();
            Object var34 = var28.getValue();
            if (var34 instanceof List) {
               for (Object var37 : (List)var34) {
                  var30.add(String.valueOf(var37));
               }
            }

            if (var30.size() >= 5) {
               var1.themes.put(String.valueOf(var28.getKey()), var30);
            }
         }
      }

      Matcher var25 = Pattern.compile("state\\[\"([^\"]+)\"\\]\\.enabled\\s*=\\s*true").matcher(var0);

      while (var25.find()) {
         var1.defaultOn.add(var25.group(1));
      }

      if (var5 instanceof List) {
         for (Object var31 : (List)var5) {
            if (var31 instanceof Map var33 && var33.get("id") != null) {
               var1.capes.add(String.valueOf(var33.get("id")));
            }
         }
      }

      return var1;
   }

   static String str(List<Object> var0, int var1) {
      return var0.size() > var1 && var0.get(var1) != null ? String.valueOf(var0.get(var1)) : "";
   }

   @SuppressWarnings("unchecked")
   static Map<String, Object> cast(Map<?, ?> var0) {
      return (Map<String, Object>)var0;
   }
}
