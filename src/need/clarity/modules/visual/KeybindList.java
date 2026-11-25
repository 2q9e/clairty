package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.util.ThemeColors;
import need.clarity.util.OpaqueControlFlow;

public class KeybindList extends ModuleBase {
   public static KeybindList a;

   public KeybindList() {
      super("Keybind List", "Visual");
      a = this;
   }

   public String a() {
      return this.getSetting("Anchor", "Top Left");
   }

   public int b() {
      return this.getSetting("X Offset", 12);
   }

   public int c() {
      return this.getSetting("Y Offset", 48);
   }

   public float d() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Scale", 1.0F)));
   }

   public float e() {
      return Math.max(0.1F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
   }

   public float f() {
      return Math.max(8.0F, Math.min(18.0F, this.getSetting("Text Size", 12.0F)));
   }

   public float g() {
      return Math.max(12.0F, this.getSetting("Row Height", 20.0F));
   }

   public float h() {
      return Math.max(0.0F, this.getSetting("Row Gap", 0.0F));
   }

   public float i() {
      return Math.max(2.0F, this.getSetting("Padding", 10.0F));
   }

   public float j() {
      return Math.max(0.0F, this.getSetting("Min Width", 0.0F));
   }

   public float k() {
      return Math.max(0.0F, this.getSetting("Corner Radius", 8.0F));
   }

   public String l() {
      return this.getSetting("Sort", "Name");
   }

   public boolean m() {
      return this.getSetting("Only Enabled", false);
   }

   public int n() {
      int var8 = this.getSetting("Max Rows", 20);
      return Math.max(1, var8);
   }

   public boolean o() {
      return this.getSetting("Show Title", true);
   }

   public String p() {
      return this.getSetting("Title Text", "Keybinds");
   }

   public boolean q() {
      return this.getSetting("Title Divider", true);
   }

   public String r() {
      return this.getSetting("Key Style", "Pill");
   }

   public boolean s() {
      return this.getSetting("Uppercase Keys", true);
   }

   public String t() {
      return this.getSetting("Key Align", "Right");
   }

   public boolean u() {
      return this.getSetting("Show Mode", false);
   }

   public boolean v() {
      return this.getSetting("State Dot", true);
   }

   public boolean w() {
      return this.getSetting("Row Highlight", false);
   }

   public boolean x() {
      return this.getSetting("Dim Disabled", true);
   }

   public boolean y() {
      return this.getSetting("Background", true);
   }

   public float z() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Background Opacity", 0.92F)));
   }

   public boolean A() {
      return this.getSetting("Border", true);
   }

   public boolean B() {
      return this.getSetting("Highlight", true);
   }

   public boolean C() {
      return this.getSetting("Blur", false);
   }

   public int D() {
      int var10 = this.getSetting("Blur Strength", 2);
      int var7 = Math.min(4, var10);
      return Math.max(1, var7);
   }

   public float E() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean F() {
      return this.getSetting("Theme Colors", true);
   }

   public int G() {
      return ThemeColors.resolveRgb(this.getSetting("Name Color", ""), -1184272, false) & 16777215;
   }

   public int H() {
      return ThemeColors.resolveRgb(this.getSetting("Key Color", ""), -8740105, false) & 16777215;
   }

   public int I() {
      return ThemeColors.resolveRgb(this.getSetting("Background Color", ""), -15328474, false) & 16777215;
   }

   public int J() {
      return ThemeColors.resolveRgb(this.getSetting("Enabled Color", ""), -12845218, false) & 16777215;
   }

   public int K() {
      return ThemeColors.resolveRgb(this.getSetting("Disabled Color", ""), -50373, false) & 16777215;
   }

   public List<KeybindEntry> L() {
      java.util.ArrayList var1 = new java.util.ArrayList();
      String var2 = "Kill Aura";
      String var3 = "R";
      String var4 = "toggle";
      KeybindEntry var14 = new KeybindEntry(var2, var3, var4, true);
      var1.add(var14);
      String var17 = "Sprint";
      String var19 = "G";
      String var21 = "toggle";
      KeybindEntry var15 = new KeybindEntry(var17, var19, var21, true);
      var1.add(var15);
      String var18 = "Zoom";
      String var20 = "C";
      String var22 = "hold";
      KeybindEntry var16 = new KeybindEntry(var18, var20, var22, false);
      var1.add(var16);
      return var1;
   }

   public List<KeybindEntry> M() {
      Map<String, String> var10000 = ClarityConfig.getKeybinds();
      boolean var8 = this.m();
      java.util.ArrayList<KeybindEntry> var9 = new java.util.ArrayList<>();

      for (Entry<String, String> var84 : var10000.entrySet()) {
         String var86 = var84.getKey();
         ModuleBase var87 = ModuleRegistry.get(var86);
         boolean var58;
         if (var87 != null) {
            var58 = var87.isEnabled();
         } else {
            var58 = ClarityConfig.isEnabled(var86);
         }

         if (!var8 || var58) {
            String var81 = var84.getValue();
            String var82 = a(var86);
            KeybindEntry var76 = new KeybindEntry(var86, var81, var82, var58);
            var9.add(var76);
         }
      }

      String var94 = this.l();
      Comparator<KeybindEntry> var11 = (var0, var1) -> var0.a.compareToIgnoreCase(var1.a);
      String var12 = var94;
      byte var13 = -1;
      int var92 = var12.hashCode() ^ 1190969435;
      switch (OpaqueControlFlow.transformSwitchKey(var92)) {
         case 117838283:
            if (var12.equals("Length")) {
               var13 = 1;
            }
            break;
         case 160147612:
            if (var12.equals("Key")) {
               var13 = 0;
            }
            break;
         case 255883265:
            if (var12.equals("Enabled First")) {
               var13 = 2;
            }
      }

      var92 = var13 ^ 1435552271;
      switch (OpaqueControlFlow.transformSwitchKey(var92)) {
         case 97047273:
            var9.sort((var1, var2) -> {
               int var6 = Boolean.compare(var2.d, var1.d);
               int var11x;
               if (var6 != 0) {
                  var11x = var6;
               } else {
                  var11x = var11.compare(var1, var2);
               }

               return var11x;
            });
            break;
         case 97047275:
            var9.sort((var1, var2) -> {
               int var6 = Integer.compare(var2.a.length(), var1.a.length());
               int var12x;
               if (var6 != 0) {
                  var12x = var6;
               } else {
                  var12x = var11.compare(var1, var2);
               }

               return var12x;
            });
            break;
         case 97047277:
            var9.sort((var1, var2) -> {
               int var6 = var1.b.compareToIgnoreCase(var2.b);
               int var11x;
               if (var6 != 0) {
                  var11x = var6;
               } else {
                  var11x = var11.compare(var1, var2);
               }

               return var11x;
            });
            break;
         default:
            var9.sort(var11);
      }

      int var85 = this.n();
      java.util.ArrayList<KeybindEntry> var64;
      if (var9.size() > var85) {
         List<KeybindEntry> var77 = var9.subList(0, var85);
         var64 = new java.util.ArrayList<>(var77);
      } else {
         var64 = var9;
      }

      return var64;
   }

   private static String a(String var0) {
      try {
         JsonObject var3 = ClarityConfig.getCurrent().getAsJsonObject(var0);
         if (var3 == null) {
            return "toggle";
         }

         JsonElement var4 = var3.get("bindMode");
         if (var4 != null && var4.isJsonPrimitive()) {
            return var4.getAsString().toLowerCase(Locale.ROOT);
         }
      } catch (Exception var18) {
      }

      return "toggle";
   }
}
