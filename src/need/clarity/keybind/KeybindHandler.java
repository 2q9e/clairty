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
      return switch (bindName) {
         case "Left Click" -> 0;
         case "Right Click" -> 1;
         case "Middle Click" -> 2;
         case "Mouse 4" -> 3;
         case "Mouse 5" -> 4;
         case "Mouse 6" -> 5;
         case "Mouse 7" -> 6;
         case "Mouse 8" -> 7;
         default -> -1;
      };
   }

   public static int glfwKeyCode(String bindName) {
      if (bindName == null || bindName.isEmpty()) {
         return -1;
      }

      if (bindName.length() == 1) {
         char keyCharacter = Character.toUpperCase(bindName.charAt(0));
         if (keyCharacter >= 'A' && keyCharacter <= 'Z' || keyCharacter >= '0' && keyCharacter <= '9') {
            return keyCharacter;
         }

         return switch (keyCharacter) {
            case '\\' -> 92;
            case ']' -> 93;
            case '[' -> 91;
            case ';' -> 59;
            case '.' -> 46;
            case '\'' -> 39;
            case ' ' -> 32;
            case '=' -> 61;
            case '-' -> 45;
            case '/' -> 47;
            case ',' -> 44;
            case '`' -> 96;
            default -> -1;
         };
      }

      return switch (bindName) {
         case "Escape" -> 256;
         case "Enter" -> 257;
         case "Tab" -> 258;
         case "Backspace" -> 259;
         case "Insert" -> 260;
         case "Delete" -> 261;
         case "ArrowRight" -> 262;
         case "ArrowLeft" -> 263;
         case "ArrowDown" -> 264;
         case "ArrowUp" -> 265;
         case "PageUp" -> 266;
         case "PageDown" -> 267;
         case "Home" -> 268;
         case "End" -> 269;
         case "CapsLock" -> 280;
         case "ScrollLock" -> 281;
         case "NumLock" -> 282;
         case "PrintScreen" -> 283;
         case "Pause" -> 284;
         case "F1" -> 290;
         case "F2" -> 291;
         case "F3" -> 292;
         case "F4" -> 293;
         case "F5" -> 294;
         case "F6" -> 295;
         case "F7" -> 296;
         case "F8" -> 297;
         case "F9" -> 298;
         case "F10" -> 299;
         case "F11" -> 300;
         case "F12" -> 301;
         case "Space" -> 32;
         case "Shift" -> 340;
         case "Control" -> 341;
         case "Alt" -> 342;
         default -> -1;
      };
   }

   static {
      HashSet keySet = new HashSet();
      heldKeys = keySet;
   }
}
