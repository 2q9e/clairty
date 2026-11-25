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

   public static void onKeyEvent(int keyCode, boolean pressed) {
      Map<String, String> keybinds = ClarityConfig.getKeybinds();
      boolean justPressed;
      if (pressed && !heldKeys.contains(keyCode)) {
         justPressed = true;
      } else {
         justPressed = false;
      }

      if (pressed) {
         heldKeys.add(keyCode);
      } else {
         heldKeys.remove(keyCode);
      }

      if (justPressed && keyCode == 344) {
         try {
            ClickGuiLauncher.onRightShift();
         } catch (Throwable ignoredGuiLaunchFailure) {
         }
      }

      for (Map.Entry<String, String> bindEntry : keybinds.entrySet()) {
         String moduleName = bindEntry.getKey();
         String bindName = bindEntry.getValue();
         if (mouseButtonIndex(bindName) < 0) {
            int boundKeyCode = glfwKeyCode(bindName);
            if (boundKeyCode != -1 && boundKeyCode == keyCode) {
               String bindMode = getBindMode(moduleName);
               applyBind(moduleName, bindMode, pressed, justPressed);
            }
         }
      }
   }

   public static void onMouseEvent(int mouseButton, boolean pressed) {
      Map<String, String> keybinds = ClarityConfig.getKeybinds();
      int heldKeyCode = mouseButton + 10000;
      boolean justPressed;
      if (pressed && !heldKeys.contains(heldKeyCode)) {
         justPressed = true;
      } else {
         justPressed = false;
      }

      if (pressed) {
         heldKeys.add(heldKeyCode);
      } else {
         heldKeys.remove(heldKeyCode);
      }

      for (Map.Entry<String, String> bindEntry : keybinds.entrySet()) {
         String moduleName = bindEntry.getKey();
         int boundMouseButton = mouseButtonIndex(bindEntry.getValue());
         if (boundMouseButton >= 0 && boundMouseButton == mouseButton) {
            String bindMode = getBindMode(moduleName);
            applyBind(moduleName, bindMode, pressed, justPressed);
         }
      }
   }

   private static void applyBind(String moduleName, String bindMode, boolean pressed, boolean justPressed) {
      if ("hold".equals(bindMode)) {
         if (pressed && justPressed) {
            applyEnabled(moduleName, true);
         } else if (!pressed) {
            applyEnabled(moduleName, false);
         }
      } else if (pressed && justPressed) {
         boolean shouldEnable = !ClarityConfig.isEnabled(moduleName);
         applyEnabled(moduleName, shouldEnable);
      }
   }

   private static void applyEnabled(String moduleName, boolean enabled) {
      ModuleBase module = ModuleRegistry.get(moduleName);
      if (module != null) {
         module.setEnabled(enabled);
      } else {
         ClarityConfig.setModuleEnabled(moduleName, enabled);
      }
   }

   private static String getBindMode(String moduleName) {
      try {
         JsonObject moduleConfig = ClarityConfig.getCurrent().getAsJsonObject(moduleName);
         if (moduleConfig == null) {
            return "toggle";
         }

         JsonElement bindMode = moduleConfig.get("bindMode");
         if (bindMode != null && bindMode.isJsonPrimitive()) {
            return bindMode.getAsString();
         }
      } catch (Exception ignoredInvalidBindMode) {
      }

      return "toggle";
   }

   public static int mouseButtonIndex(String bindName) {
      byte matchedButtonIndex = -1;
      int switchKey = bindName.hashCode() ^ 1077612142;
      switch (OpaqueControlFlow.transformSwitchKey(switchKey)) {
         case 118308190:
            if (bindName.equals("Right Click")) {
               matchedButtonIndex = 1;
            }
            break;
         case 153327792:
            if (bindName.equals("Left Click")) {
               matchedButtonIndex = 0;
            }
            break;
         case 201263345:
            if (bindName.equals("Mouse 4")) {
               matchedButtonIndex = 3;
            }
            break;
         case 201263353:
            if (bindName.equals("Mouse 8")) {
               matchedButtonIndex = 7;
            }
            break;
         case 201263355:
            if (bindName.equals("Mouse 7")) {
               matchedButtonIndex = 6;
            }
            break;
         case 201263357:
            if (bindName.equals("Mouse 6")) {
               matchedButtonIndex = 5;
            }
            break;
         case 201263359:
            if (bindName.equals("Mouse 5")) {
               matchedButtonIndex = 4;
            }
            break;
         case 220817682:
            if (bindName.equals("Middle Click")) {
               matchedButtonIndex = 2;
            }
      }

      switchKey = matchedButtonIndex ^ 653716408;

      return switch (OpaqueControlFlow.transformSwitchKey(switchKey)) {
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

   public static int glfwKeyCode(String bindName) {
      if (bindName == null || bindName.isEmpty()) {
         return -1;
      } else if (bindName.length() == 1) {
         char keyCharacter = Character.toUpperCase(bindName.charAt(0));
         if (keyCharacter >= 'A' && keyCharacter <= 'Z') {
            return keyCharacter;
         } else if (keyCharacter >= '0' && keyCharacter <= '9') {
            return keyCharacter;
         } else {
            int encodedCharacterKey = keyCharacter ^ 1411169202;

            return switch (OpaqueControlFlow.transformSwitchKey(encodedCharacterKey)) {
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
         byte matchedNameIndex = -1;
         int switchKey = bindName.hashCode() ^ 467535813;
         switch (OpaqueControlFlow.transformSwitchKey(switchKey)) {
            case 18432381:
               if (bindName.equals("ArrowLeft")) {
                  matchedNameIndex = 12;
               }
               break;
            case 18501319:
               if (bindName.equals("ArrowDown")) {
                  matchedNameIndex = 11;
               }
               break;
            case 22763567:
               if (bindName.equals("NumLock")) {
                  matchedNameIndex = 18;
               }
               break;
            case 38537379:
               if (bindName.equals("PageUp")) {
                  matchedNameIndex = 8;
               }
               break;
            case 76005261:
               if (bindName.equals("CapsLock")) {
                  matchedNameIndex = 17;
               }
               break;
            case 87119500:
               if (bindName.equals("PrintScreen")) {
                  matchedNameIndex = 20;
               }
               break;
            case 100541953:
               if (bindName.equals("F4")) {
                  matchedNameIndex = 26;
               }
               break;
            case 100541955:
               if (bindName.equals("F5")) {
                  matchedNameIndex = 27;
               }
               break;
            case 100541957:
               if (bindName.equals("F2")) {
                  matchedNameIndex = 24;
               }
               break;
            case 100541959:
               if (bindName.equals("F3")) {
                  matchedNameIndex = 25;
               }
               break;
            case 100541992:
               if (bindName.equals("F8")) {
                  matchedNameIndex = 30;
               }
               break;
            case 100541994:
               if (bindName.equals("F9")) {
                  matchedNameIndex = 31;
               }
               break;
            case 100541996:
               if (bindName.equals("F6")) {
                  matchedNameIndex = 28;
               }
               break;
            case 100541998:
               if (bindName.equals("F7")) {
                  matchedNameIndex = 29;
               }
               break;
            case 100542011:
               if (bindName.equals("F1")) {
                  matchedNameIndex = 23;
               }
               break;
            case 100665324:
               if (bindName.equals("Alt")) {
                  matchedNameIndex = 16;
               }
               break;
            case 100673115:
               if (bindName.equals("End")) {
                  matchedNameIndex = 7;
               }
               break;
            case 100679244:
               if (bindName.equals("F11")) {
                  matchedNameIndex = 33;
               }
               break;
            case 100679246:
               if (bindName.equals("F12")) {
                  matchedNameIndex = 34;
               }
               break;
            case 100679249:
               if (bindName.equals("F10")) {
                  matchedNameIndex = 32;
               }
               break;
            case 100701834:
               if (bindName.equals("Tab")) {
                  matchedNameIndex = 2;
               }
               break;
            case 104402044:
               if (bindName.equals("Home")) {
                  matchedNameIndex = 6;
               }
               break;
            case 109197281:
               if (bindName.equals("ArrowUp")) {
                  matchedNameIndex = 10;
               }
               break;
            case 114922551:
               if (bindName.equals("PageDown")) {
                  matchedNameIndex = 9;
               }
               break;
            case 140531313:
               if (bindName.equals("Control")) {
                  matchedNameIndex = 15;
               }
               break;
            case 143003309:
               if (bindName.equals("Insert")) {
                  matchedNameIndex = 5;
               }
               break;
            case 147097486:
               if (bindName.equals("Escape")) {
                  matchedNameIndex = 0;
               }
               break;
            case 149851844:
               if (bindName.equals("ArrowRight")) {
                  matchedNameIndex = 13;
               }
               break;
            case 172303675:
               if (bindName.equals("Backspace")) {
                  matchedNameIndex = 3;
               }
               break;
            case 204339533:
               if (bindName.equals("ScrollLock")) {
                  matchedNameIndex = 19;
               }
               break;
            case 205427403:
               if (bindName.equals("Space")) {
                  matchedNameIndex = 22;
               }
               break;
            case 205992079:
               if (bindName.equals("Shift")) {
                  matchedNameIndex = 14;
               }
               break;
            case 211922511:
               if (bindName.equals("Pause")) {
                  matchedNameIndex = 21;
               }
               break;
            case 230579772:
               if (bindName.equals("Enter")) {
                  matchedNameIndex = 1;
               }
               break;
            case 235533998:
               if (bindName.equals("Delete")) {
                  matchedNameIndex = 4;
               }
         }

         switchKey = matchedNameIndex ^ 1683560018;

         return switch (OpaqueControlFlow.transformSwitchKey(switchKey)) {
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
      HashSet keySet = new HashSet();
      heldKeys = keySet;
   }
}
