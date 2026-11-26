package need.clarity.nvg;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.visual.HUD;
import need.clarity.util.ThemeColors;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import org.lwjgl.glfw.GLFW;

public final class HudLayout {
   public static final String NOTIFICATIONS = "Notifications";
   public static final String ARRAYLIST = "ArrayList";
   public static final String KEYBINDS = "Keybind List";
   public static final String MUSIC = "Music Player";
   public static final String TARGET = "Target Hud";
   public static final String INFO = "HUD";
   private static final float CENTER_BAND = 10.0F;
   private static final float GRID = 10.0F;
   private static final int GRID_MAJOR = 5;
   private static final Map<String, HudLayout.Rect> RECTS;
   private static long renderFrame = 0L;
   private static float canvasWidth = 1.0F;
   private static float canvasHeight = 1.0F;
   private static boolean editing;
   private static String draggedElement;
   private static String hoveredElement;
   private static float dragOffsetX;
   private static float dragOffsetY;
   private static boolean snappedToCenter;
   private static boolean gridEnabled;
   private static String lastPersistedSettings = "";
   private static final int NVG_ALIGN_LEFT_MIDDLE = 17;
   private static final int NVG_ALIGN_CENTER_MIDDLE = 18;

   private HudLayout() {
   }

   public static boolean isEditing() {
      return editing;
   }

   public static void enter() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!editing && minecraft != null && minecraft.player != null && minecraft.screen == null) {
         editing = true;
         draggedElement = null;
         hoveredElement = null;
         lastPersistedSettings = "";

         try {
            KeyMapping.releaseAll();
         } catch (Throwable ignored) {
         }

         minecraft.mouseHandler.releaseMouse();
      }
   }

   public static void toggle() {
      if (editing) {
         exit();
      } else {
         enter();
      }
   }

   public static void exit() {
      exit(true);
   }

   public static void exitNoGrab() {
      exit(false);
   }

   private static void exit(boolean grabMouse) {
      if (editing) {
         editing = false;
         draggedElement = null;
         hoveredElement = null;
         RECTS.clear();
         Minecraft minecraft = Minecraft.getInstance();
         if (grabMouse && minecraft != null && minecraft.player != null && minecraft.screen == null) {
            minecraft.mouseHandler.grabMouse();
         }
      }
   }

   public static void validate() {
      if (editing) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft == null || minecraft.player == null || minecraft.screen != null || minecraft.options.hideGui) {
            exitNoGrab();
         }
      }
   }

   public static void beginFrame(float width, float height) {
      renderFrame++;
      canvasWidth = width;
      canvasHeight = height;
   }

   public static void report(String elementName, float x, float y, float width, float height) {
      if (editing && !(width <= 0.0F) && !(height <= 0.0F)) {
         HudLayout.Rect bounds = RECTS.computeIfAbsent(elementName, ignored -> new HudLayout.Rect());
         bounds.x = x;
         bounds.y = y;
         bounds.width = width;
         bounds.height = height;
         bounds.frame = renderFrame;
      }
   }

   public static void onMouseButton(int button, int action) {
      if (editing && button == 0) {
         if (action == 1) {
            float[] cursorPosition = cursor();
            if (cursorPosition == null) {
               return;
            }

            String elementName = pick(cursorPosition[0], cursorPosition[1]);
            if (elementName != null) {
               HudLayout.Rect bounds = RECTS.get(elementName);
               draggedElement = elementName;
               dragOffsetX = cursorPosition[0] - bounds.x;
               dragOffsetY = cursorPosition[1] - bounds.y;
               lastPersistedSettings = "";
            }
         } else if (action == 0) {
            draggedElement = null;
            snappedToCenter = false;
         }
      }
   }

   private static boolean gridKeyHeld() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null) {
         return false;
      }

      try {
         return GLFW.glfwGetKey(minecraft.getWindow().handle(), 341) == 1;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static float snapAxis(float position, float elementSize, float canvasSize, float gridStep) {
      float nearestGridLine = Math.round(position / gridStep) * gridStep;
      float nearestGridLineForFarEdge = Math.round((position + elementSize) / gridStep) * gridStep - elementSize;
      float snappedPosition = Math.abs(nearestGridLine - position) <= Math.abs(nearestGridLineForFarEdge - position)
         ? nearestGridLine
         : nearestGridLineForFarEdge;
      return clamp(snappedPosition, 0.0F, Math.max(0.0F, canvasSize - elementSize));
   }

   private static float gridStep(String elementName) {
      return "HUD".equals(elementName) && HUD.instance != null ? 10.0F * HUD.instance.getScaleFactor() : 10.0F;
   }

   private static float[] cursor() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null) {
         return null;
      } else {
         try {
            long windowHandle = minecraft.getWindow().handle();
            double[] cursorX = new double[1];
            double[] cursorY = new double[1];
            int[] windowWidth = new int[1];
            int[] windowHeight = new int[1];
            GLFW.glfwGetCursorPos(windowHandle, cursorX, cursorY);
            GLFW.glfwGetWindowSize(windowHandle, windowWidth, windowHeight);
            if (windowWidth[0] > 0 && windowHeight[0] > 0) {
               float[] canvasPosition = new float[2];
               canvasPosition[0] = (float)(cursorX[0] / windowWidth[0] * canvasWidth);
               canvasPosition[1] = (float)(cursorY[0] / windowHeight[0] * canvasHeight);
               return canvasPosition;
            } else {
               return null;
            }
         } catch (Throwable ignored) {
            return null;
         }
      }
   }

   private static String pick(float cursorX, float cursorY) {
      String pickedElement = null;

      for (Entry<String, HudLayout.Rect> entry : RECTS.entrySet()) {
         HudLayout.Rect bounds = entry.getValue();
         if (bounds.frame == renderFrame
            && cursorX >= bounds.x
            && cursorX <= bounds.x + bounds.width
            && cursorY >= bounds.y
            && cursorY <= bounds.y + bounds.height) {
            pickedElement = entry.getKey();
         }
      }

      return pickedElement;
   }

   public static void drawOverlay(long vg, float canvasWidth, float canvasHeight) {
      if (editing) {
         gridEnabled = gridKeyHeld();
         float[] cursorPosition = cursor();
         if (draggedElement != null && cursorPosition != null) {
            HudLayout.Rect draggedBounds = RECTS.get(draggedElement);
            if (draggedBounds != null && draggedBounds.frame == renderFrame) {
               float elementX = clamp(cursorPosition[0] - dragOffsetX, 0.0F, Math.max(0.0F, canvasWidth - draggedBounds.width));
               float elementY = clamp(cursorPosition[1] - dragOffsetY, 0.0F, Math.max(0.0F, canvasHeight - draggedBounds.height));
               float elementGridStep = gridStep(draggedElement);
               if (gridEnabled) {
                  elementX = snapAxis(elementX, draggedBounds.width, canvasWidth, elementGridStep);
                  elementY = snapAxis(elementY, draggedBounds.height, canvasHeight, elementGridStep);
               }

               float centerSnapThreshold = gridEnabled ? 5.0F : 10.0F;

               snappedToCenter = false;
               float centerDistance = Math.abs(elementX + draggedBounds.width * 0.5F - canvasWidth * 0.5F);
               if (centerDistance <= centerSnapThreshold) {
                  elementX = (canvasWidth - draggedBounds.width) * 0.5F;
                  snappedToCenter = true;
               }

               apply(draggedElement, elementX, elementY, draggedBounds.width, draggedBounds.height, canvasWidth, canvasHeight, snappedToCenter);
               draggedBounds.x = elementX;
               draggedBounds.y = elementY;
            }
         }

         hoveredElement = draggedElement == null && cursorPosition != null ? pick(cursorPosition[0], cursorPosition[1]) : null;
         int accentColor = 0xFF000000 | ThemeColors.getAccentRgb();
         int surfaceColor = 0xFF000000 | ThemeColors.getSurfaceRgb();
         int textColor = 0xFF000000 | ThemeColors.getTextRgb();
         ClarityDraw.fillRRect(vg, 0.0F, 0.0F, canvasWidth, canvasHeight, 0.0F, 939524096);
         if (gridEnabled) {
            float gridStep = draggedElement != null ? gridStep(draggedElement) : 10.0F;
            drawGrid(vg, canvasWidth, canvasHeight, gridStep, accentColor);
         }

         if (draggedElement != null && snappedToCenter) {
            ClarityDraw.fillRRect(vg, canvasWidth * 0.5F - 0.5F, 0.0F, 1.0F, canvasHeight, 0.0F, withAlpha(accentColor, 0.65F));
         }

         int visibleElementCount = 0;

         for (Entry<String, HudLayout.Rect> entry : RECTS.entrySet()) {
            HudLayout.Rect bounds = entry.getValue();
            if (bounds.frame == renderFrame) {
               visibleElementCount++;
               String elementName = entry.getKey();
               boolean isDragged = elementName.equals(draggedElement);
               boolean isHovered = elementName.equals(hoveredElement);
               float outlinePadding = 2.0F;
               float outlineX = bounds.x - outlinePadding;
               float outlineY = bounds.y - outlinePadding;
               float outlineWidth = bounds.width + outlinePadding * 2.0F;
               float outlineHeight = bounds.height + outlinePadding * 2.0F;
               float outlineCornerRadius = 6.0F;
               float fillAlpha;
               if (isDragged) {
                  fillAlpha = 0.22F;
               } else if (isHovered) {
                  fillAlpha = 0.14F;
               } else {
                  fillAlpha = 0.07F;
               }

               ClarityDraw.fillRRect(vg, outlineX, outlineY, outlineWidth, outlineHeight, outlineCornerRadius, withAlpha(accentColor, fillAlpha));
               float strokeWidth = isDragged ? 2.0F : 1.0F;
               float strokeAlpha;
               if (isDragged) {
                  strokeAlpha = 1.0F;
               } else if (isHovered) {
                  strokeAlpha = 0.9F;
               } else {
                  strokeAlpha = 0.55F;
               }

               ClarityDraw.strokeRRect(vg, outlineX, outlineY, outlineWidth, outlineHeight, 6.0F, strokeWidth, withAlpha(accentColor, strokeAlpha));
               float labelWidth = ClarityDraw.textWidth(vg, "inter-sb", 10.0F, 0.0F, elementName) + 12.0F;
               float labelHeight = 15.0F;
               float labelX = Math.max(2.0F, Math.min(canvasWidth - labelWidth - 2.0F, outlineX));
               float labelY = outlineY - labelHeight - 3.0F;
               if (labelY < 2.0F) {
                  labelY = outlineY + outlineHeight + 3.0F;
               }

               ClarityDraw.fillRRect(vg, labelX, labelY, labelWidth, labelHeight, 5.0F, withAlpha(surfaceColor, 0.94F));
               ClarityDraw.strokeRRect(vg, labelX, labelY, labelWidth, labelHeight, 5.0F, 1.0F, withAlpha(accentColor, 0.7F));
               float labelTextX = labelX + 6.0F;
               float labelTextY = labelY + labelHeight * 0.5F + 0.5F;
               ClarityDraw.text(vg, "inter-sb", 10.0F, 0.0F, textColor, NVG_ALIGN_LEFT_MIDDLE, labelTextX, labelTextY, elementName);
            }
         }

         String instructions = "HUD Editor  drag elements to move them  hold Left Ctrl to snap to grid  Right Ctrl or Esc to finish";
         float instructionWidth = ClarityDraw.textWidth(vg, "inter-med", 11.0F, 0.0F, instructions) + 24.0F;
         float instructionX = (canvasWidth - instructionWidth) * 0.5F;
         float instructionY = 8.0F;
         ClarityDraw.fillRRect(vg, instructionX, instructionY, instructionWidth, 22.0F, 11.0F, withAlpha(surfaceColor, 0.92F));
         ClarityDraw.strokeRRect(vg, instructionX, instructionY, instructionWidth, 22.0F, 11.0F, 1.0F, withAlpha(accentColor, 0.6F));
         float instructionCenterX = canvasWidth * 0.5F;
         float instructionTextY = instructionY + 11.5F;
         ClarityDraw.text(vg, "inter-med", 11.0F, 0.0F, textColor, NVG_ALIGN_CENTER_MIDDLE, instructionCenterX, instructionTextY, instructions);
         if (visibleElementCount == 0) {
            String emptyMessage = "No HUD elements are enabled. Turn on Notifications, ArrayList, HUD, Keybind List, Music Player or Target Hud.";
            ClarityDraw.text(vg, "inter-med", 12.0F, 0.0F, textColor, NVG_ALIGN_CENTER_MIDDLE, canvasWidth * 0.5F, canvasHeight * 0.5F, emptyMessage);
         }
      }
   }

   private static void drawGrid(long vg, float canvasWidth, float canvasHeight, float gridStep, int accentColor) {
      int minorLineColor = withAlpha(accentColor, 0.12F);
      int majorLineColor = withAlpha(accentColor, 0.24F);
      int verticalLineIndex = 0;

      for (float x = 0.0F; x <= canvasWidth; verticalLineIndex++) {
         float lineX = x - 0.5F;
         int lineColor = verticalLineIndex % GRID_MAJOR == 0 ? majorLineColor : minorLineColor;
         ClarityDraw.fillRRect(vg, lineX, 0.0F, 1.0F, canvasHeight, 0.0F, lineColor);
         x += gridStep;
      }

      int horizontalLineIndex = 0;
      for (float y = 0.0F; y <= canvasHeight; horizontalLineIndex++) {
         float lineY = y - 0.5F;
         int lineColor = horizontalLineIndex % GRID_MAJOR == 0 ? majorLineColor : minorLineColor;
         ClarityDraw.fillRRect(vg, 0.0F, lineY, canvasWidth, 1.0F, 0.0F, lineColor);
         y += gridStep;
      }
   }

   private static void apply(
      String elementName,
      float elementX,
      float elementY,
      float elementWidth,
      float elementHeight,
      float canvasWidth,
      float canvasHeight,
      boolean snapToCenter
   ) {
      boolean isLeftSide = elementX + elementWidth * 0.5F < canvasWidth * 0.5F;
      boolean isTopHalf = elementY + elementHeight * 0.5F < canvasHeight * 0.5F;
      float horizontalOffset = isLeftSide ? elementX : canvasWidth - elementX - elementWidth;
      float verticalOffset = isTopHalf ? elementY : canvasHeight - elementY - elementHeight;
      Map<String, Object> settings = new LinkedHashMap<>();

      switch (elementName) {
         case INFO -> {
            float hudScale = HUD.instance != null ? HUD.instance.getScaleFactor() : 1.0F;
            settings.put("X", Math.max(0, Math.round(elementX / hudScale)));
            settings.put("Y", Math.max(0, Math.round(elementY / hudScale)));
         }
         case MUSIC, KEYBINDS -> {
            settings.put("Anchor", anchorName(isTopHalf, isLeftSide));
            settings.put("X Offset", Math.max(0, Math.round(horizontalOffset)));
            settings.put("Y Offset", Math.max(0, Math.round(verticalOffset)));
         }
         case TARGET -> {
            if (!isTopHalf && snapToCenter) {
               float reservedBottomHeight = HudElements.bottomCenterClear(Minecraft.getInstance(), canvasWidth);
               settings.put("Anchor", "Bottom Center");
               settings.put("X", 0);
               settings.put("Y", Math.round(canvasHeight - elementHeight - reservedBottomHeight - elementY));
            } else {
               settings.put("Anchor", anchorName(isTopHalf, isLeftSide));
               settings.put("X", Math.max(0, Math.round(horizontalOffset)));
               settings.put("Y", Math.max(0, Math.round(verticalOffset)));
            }
         }
         case NOTIFICATIONS -> {
            String horizontalPosition = snapToCenter ? "Center" : isLeftSide ? "Left" : "Right";
            settings.put("Position", (isTopHalf ? "Top " : "Bottom ") + horizontalPosition);
            settings.put("X Offset", Math.max(0, Math.round(horizontalOffset)));
            settings.put("Y Offset", Math.max(0, Math.round(verticalOffset)));
         }
         case ARRAYLIST -> {
            settings.put("Side", isLeftSide ? "Left" : "Right");
            settings.put("Margin X", Math.max(0, Math.round(horizontalOffset)));
            settings.put("Margin Y", Math.max(0, Math.round(elementY)));
         }
         default -> {
            return;
         }
      }

      String settingsKey = elementName + settings;
      if (!settingsKey.equals(lastPersistedSettings)) {
         lastPersistedSettings = settingsKey;
         ClarityConfig.putSettings(elementName, settings, true);
      }
   }

   private static String anchorName(boolean topHalf, boolean leftSide) {
      return (topHalf ? "Top " : "Bottom ") + (leftSide ? "Left" : "Right");
   }

   private static float clamp(float value, float minimum, float maximum) {
      if (value < minimum) {
         return minimum;
      }
      if (value > maximum) {
         return maximum;
      }
      return value;
   }

   private static int withAlpha(int rgb, float alpha) {
      return Math.round(clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24 | rgb & 16777215;
   }

   static {
      Hooks.bool0("HudLayout.isEditing", HudLayout::isEditing);
      Hooks.act0("HudLayout.enter", HudLayout::enter);
      Hooks.act0("HudLayout.exit", HudLayout::exit);
      Hooks.act0("HudLayout.exitNoGrab", HudLayout::exitNoGrab);
      Hooks.act1("HudLayout.onMouseButton", arguments -> {
         int[] mouseEventArguments = (int[])arguments;
         onMouseButton(mouseEventArguments[0], mouseEventArguments[1]);
      });
      RECTS = new LinkedHashMap<>();
   }

   static final class Rect {
      float x;
      float y;
      float width;
      float height;
      long frame;

      Rect() {
      }
   }
}
