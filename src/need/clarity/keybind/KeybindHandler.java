package need.clarity.keybind;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import need.clarity.clickgui.ClickGuiLauncher;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.util.OpaqueControlFlow;

public class KeybindHandler {
   private static final Set<Integer> heldKeys;

   public static void onKeyEvent(int var0, boolean var1) {
      Map<String, String> var6 = ClarityConfig.getKeybinds();
      boolean var17;
      if (var1 && !heldKeys.contains(var0)) {
         var17 = true;
      } else {
         var17 = false;
      }

      boolean var7 = var17;
      if (var1) {
         heldKeys.add(var0);
      } else {
         heldKeys.remove(var0);
      }

      if (var17 && var0 == 344) {
         try {
            ClickGuiLauncher.onRightShift();
         } catch (Throwable var56) {
         }
      }

      for (Map.Entry<String, String> var9 : var6.entrySet()) {
         String var10 = var9.getKey();
         String var11 = var9.getValue();
         if (mouseButtonIndex(var11) < 0) {
            int var12 = glfwKeyCode(var11);
            if (var12 != -1 && var12 == var0) {
               String var55 = getBindMode(var10);
               applyBind(var10, var55, var1, var7);
            }
         }
      }
   }

   public static void onMouseEvent(int var0, boolean var1) {
      Map<String, String> var6 = ClarityConfig.getKeybinds();
      int var7 = var0 + 10000;
      boolean var46;
      if (var1 && !heldKeys.contains(var7)) {
         var46 = true;
      } else {
         var46 = false;
      }

      boolean var8 = var46;
      if (var1) {
         heldKeys.add(var7);
      } else {
         heldKeys.remove(var7);
      }

      for (Map.Entry<String, String> var10 : var6.entrySet()) {
         String var11 = var10.getKey();
         int var13 = mouseButtonIndex(var10.getValue());
         if (var13 >= 0 && var13 == var0) {
            String var52 = getBindMode(var11);
            applyBind(var11, var52, var1, var8);
         }
      }
   }

   private static void applyBind(String var0, String var1, boolean var2, boolean var3) {
      if ("hold".equals(var1)) {
         if (var2 && var3) {
            applyEnabled(var0, true);
         } else if (!var2) {
            applyEnabled(var0, false);
         }
      } else if (var2 && var3) {
         boolean var21;
         if (!ClarityConfig.isEnabled(var0)) {
            var21 = true;
         } else {
            var21 = false;
         }

         applyEnabled(var0, var21);
      }
   }

   private static void applyEnabled(String var0, boolean var1) {
      ModuleBase var4 = ModuleRegistry.get(var0);
      if (var4 != null) {
         var4.setEnabled(var1);
      } else {
         ClarityConfig.setModuleEnabled(var0, var1);
      }
   }

   private static String getBindMode(String var0) {
      try {
         JsonObject var3 = ClarityConfig.getCurrent().getAsJsonObject(var0);
         if (var3 == null) {
            return "toggle";
         }

         JsonElement var4 = var3.get("bindMode");
         if (var4 != null && var4.isJsonPrimitive()) {
            return var4.getAsString();
         }
      } catch (Exception var17) {
      }

      return "toggle";
   }

   public static int mouseButtonIndex(String var0) {
      byte var4 = -1;
      int var45 = var0.hashCode() ^ 1077612142;
      switch (OpaqueControlFlow.transformSwitchKey(var45)) {
         case 118308190:
            if (var0.equals("Right Click")) {
               var4 = 1;
            }
            break;
         case 153327792:
            if (var0.equals("Left Click")) {
               var4 = 0;
            }
            break;
         case 201263345:
            if (var0.equals("Mouse 4")) {
               var4 = 3;
            }
            break;
         case 201263353:
            if (var0.equals("Mouse 8")) {
               var4 = 7;
            }
            break;
         case 201263355:
            if (var0.equals("Mouse 7")) {
               var4 = 6;
            }
            break;
         case 201263357:
            if (var0.equals("Mouse 6")) {
               var4 = 5;
            }
            break;
         case 201263359:
            if (var0.equals("Mouse 5")) {
               var4 = 4;
            }
            break;
         case 220817682:
            if (var0.equals("Middle Click")) {
               var4 = 2;
            }
      }

      var45 = var4 ^ 653716408;

      return switch (OpaqueControlFlow.transformSwitchKey(var45)) {
         case 192826932 -> 7;
         case 192826934 -> 6;
         case 192826944 -> 1;
         case 192826946 -> 0;
         case 192826952 -> 5;
         case 192826954 -> 4;
         case 192826956 -> 3;
         case 192826958 -> 2;
         default -> -1;
      };
   }

   public static int glfwKeyCode(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return -1;
      } else if (var0.length() == 1) {
         char var172 = Character.toUpperCase(var0.charAt(0));
         if (var172 >= 'A' && var172 <= 'Z') {
            return var172;
         } else if (var172 >= '0' && var172 <= '9') {
            return var172;
         } else {
            int var179 = var172 ^ 1411169202;

            return switch (OpaqueControlFlow.transformSwitchKey(var179)) {
               case 49805313 -> 92;
               case 49805315 -> 93;
               case 49805327 -> 91;
               case 49807173 -> 59;
               case 49807202 -> 46;
               case 49807212 -> 39;
               case 49807222 -> 32;
               case 49807225 -> 61;
               case 49807256 -> 45;
               case 49807260 -> 47;
               case 49807262 -> 44;
               case 49807354 -> 96;
               default -> -1;
            };
         }
      } else {
         byte var4 = -1;
         int var177 = var0.hashCode() ^ 467535813;
         switch (OpaqueControlFlow.transformSwitchKey(var177)) {
            case 18432381:
               if (var0.equals("ArrowLeft")) {
                  var4 = 12;
               }
               break;
            case 18501319:
               if (var0.equals("ArrowDown")) {
                  var4 = 11;
               }
               break;
            case 22763567:
               if (var0.equals("NumLock")) {
                  var4 = 18;
               }
               break;
            case 38537379:
               if (var0.equals("PageUp")) {
                  var4 = 8;
               }
               break;
            case 76005261:
               if (var0.equals("CapsLock")) {
                  var4 = 17;
               }
               break;
            case 87119500:
               if (var0.equals("PrintScreen")) {
                  var4 = 20;
               }
               break;
            case 100541953:
               if (var0.equals("F4")) {
                  var4 = 26;
               }
               break;
            case 100541955:
               if (var0.equals("F5")) {
                  var4 = 27;
               }
               break;
            case 100541957:
               if (var0.equals("F2")) {
                  var4 = 24;
               }
               break;
            case 100541959:
               if (var0.equals("F3")) {
                  var4 = 25;
               }
               break;
            case 100541992:
               if (var0.equals("F8")) {
                  var4 = 30;
               }
               break;
            case 100541994:
               if (var0.equals("F9")) {
                  var4 = 31;
               }
               break;
            case 100541996:
               if (var0.equals("F6")) {
                  var4 = 28;
               }
               break;
            case 100541998:
               if (var0.equals("F7")) {
                  var4 = 29;
               }
               break;
            case 100542011:
               if (var0.equals("F1")) {
                  var4 = 23;
               }
               break;
            case 100665324:
               if (var0.equals("Alt")) {
                  var4 = 16;
               }
               break;
            case 100673115:
               if (var0.equals("End")) {
                  var4 = 7;
               }
               break;
            case 100679244:
               if (var0.equals("F11")) {
                  var4 = 33;
               }
               break;
            case 100679246:
               if (var0.equals("F12")) {
                  var4 = 34;
               }
               break;
            case 100679249:
               if (var0.equals("F10")) {
                  var4 = 32;
               }
               break;
            case 100701834:
               if (var0.equals("Tab")) {
                  var4 = 2;
               }
               break;
            case 104402044:
               if (var0.equals("Home")) {
                  var4 = 6;
               }
               break;
            case 109197281:
               if (var0.equals("ArrowUp")) {
                  var4 = 10;
               }
               break;
            case 114922551:
               if (var0.equals("PageDown")) {
                  var4 = 9;
               }
               break;
            case 140531313:
               if (var0.equals("Control")) {
                  var4 = 15;
               }
               break;
            case 143003309:
               if (var0.equals("Insert")) {
                  var4 = 5;
               }
               break;
            case 147097486:
               if (var0.equals("Escape")) {
                  var4 = 0;
               }
               break;
            case 149851844:
               if (var0.equals("ArrowRight")) {
                  var4 = 13;
               }
               break;
            case 172303675:
               if (var0.equals("Backspace")) {
                  var4 = 3;
               }
               break;
            case 204339533:
               if (var0.equals("ScrollLock")) {
                  var4 = 19;
               }
               break;
            case 205427403:
               if (var0.equals("Space")) {
                  var4 = 22;
               }
               break;
            case 205992079:
               if (var0.equals("Shift")) {
                  var4 = 14;
               }
               break;
            case 211922511:
               if (var0.equals("Pause")) {
                  var4 = 21;
               }
               break;
            case 230579772:
               if (var0.equals("Enter")) {
                  var4 = 1;
               }
               break;
            case 235533998:
               if (var0.equals("Delete")) {
                  var4 = 4;
               }
         }

         var177 = var4 ^ 1683560018;

         return switch (OpaqueControlFlow.transformSwitchKey(var177)) {
            case 40697601 -> 262;
            case 40697609 -> 267;
            case 40697611 -> 340;
            case 40697613 -> 341;
            case 40697615 -> 263;
            case 40697617 -> 260;
            case 40697619 -> 265;
            case 40697621 -> 264;
            case 40697623 -> 266;
            case 40697625 -> 257;
            case 40697627 -> 268;
            case 40697629 -> 269;
            case 40697631 -> 261;
            case 40697632 -> 301;
            case 40697637 -> 299;
            case 40697639 -> 300;
            case 40697668 -> 281;
            case 40697669 -> 282;
            case 40697670 -> 342;
            case 40697696 -> 296;
            case 40697698 -> 258;
            case 40697701 -> 259;
            case 40697703 -> 256;
            case 40697704 -> 292;
            case 40697706 -> 297;
            case 40697708 -> 298;
            case 40697710 -> 295;
            case 40697712 -> 284;
            case 40697714 -> 293;
            case 40697716 -> 294;
            case 40697718 -> 291;
            case 40697720 -> 280;
            case 40697722 -> 32;
            case 40697724 -> 290;
            case 40697726 -> 283;
            default -> -1;
         };
      }
   }

   static {
      HashSet var0 = new HashSet();
      heldKeys = var0;
   }
}
