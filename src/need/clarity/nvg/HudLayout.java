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
import need.clarity.util.OpaqueControlFlow;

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
   private static final Map<String, HudLayout$Rect> RECTS;
   private static long frame = 0L;
   private static float canvasW = 1.0F;
   private static float canvasH = 1.0F;
   private static boolean editing;
   private static String dragging;
   private static String hovered;
   private static float grabX;
   private static float grabY;
   private static boolean snappedCenter;
   private static boolean gridOn;
   private static String lastApplied = "";
   private static final int NVG_ALIGN_LEFT_MIDDLE = 17;
   private static final int NVG_ALIGN_CENTER_MIDDLE = 18;

   private HudLayout() {
   }

   public static boolean isEditing() {
      return editing;
   }

   public static void enter() {
      Minecraft var1 = Minecraft.getInstance();
      if (!editing && var1 != null && var1.player != null && var1.screen == null) {
         editing = true;
         dragging = null;
         hovered = null;
         lastApplied = "";

         try {
            KeyMapping.releaseAll();
         } catch (Throwable var2) {
         }

         var1.mouseHandler.releaseMouse();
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

   private static void exit(boolean var0) {
      if (editing) {
         editing = false;
         dragging = null;
         hovered = null;
         RECTS.clear();
         Minecraft var2 = Minecraft.getInstance();
         if (var0 && var2 != null && var2.player != null && var2.screen == null) {
            var2.mouseHandler.grabMouse();
         }
      }
   }

   public static void validate() {
      if (editing) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1 == null || var1.player == null || var1.screen != null || var1.options.hideGui) {
            exitNoGrab();
         }
      }
   }

   public static void beginFrame(float var0, float var1) {
      frame++;
      canvasW = var0;
      canvasH = var1;
   }

   public static void report(String var0, float var1, float var2, float var3, float var4) {
      if (editing && !(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         HudLayout$Rect var8 = RECTS.computeIfAbsent(var0, var0x -> new HudLayout$Rect());
         var8.x = var1;
         var8.y = var2;
         var8.w = var3;
         var8.h = var4;
         var8.frame = frame;
      }
   }

   public static void onMouseButton(int var0, int var1) {
      if (editing && var0 == 0) {
         if (var1 == 1) {
            float[] var5 = cursor();
            if (var5 == null) {
               return;
            }

            String var6 = pick(var5[0], var5[1]);
            if (var6 != null) {
               HudLayout$Rect var7 = RECTS.get(var6);
               dragging = var6;
               grabX = var5[0] - var7.x;
               grabY = var5[1] - var7.y;
               lastApplied = "";
            }
         } else if (var1 == 0) {
            dragging = null;
            snappedCenter = false;
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static boolean gridKeyHeld() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 == null) {
         return false;
      } else {
         boolean var14;
         label30: {
            try {
               if (GLFW.glfwGetKey(var3.getWindow().handle(), 341) == 1) {
                  var14 = true;
                  break label30;
               }
            } catch (Throwable var17) {
               return false;
            }

            try {
               var14 = false;
            } catch (Throwable var16) {
               return false;
            }
         }

         try {
            return var14;
         } catch (Throwable var15) {
            return false;
         }
      }
   }

   private static float snapAxis(float var0, float var1, float var2, float var3) {
      float var9 = Math.round(var0 / var3) * var3;
      float var10 = Math.round((var0 + var1) / var3) * var3 - var1;
      float var27;
      if (Math.abs(var9 - var0) <= Math.abs(var10 - var0)) {
         var27 = var9;
      } else {
         var27 = var10;
      }

      return clamp(var27, 0.0F, Math.max(0.0F, var2 - var1));
   }

   private static float gridStep(String var0) {
      return "HUD".equals(var0) && HUD.instance != null ? 10.0F * HUD.instance.getScaleFactor() : 10.0F;
   }

   private static float[] cursor() {
      Minecraft var7 = Minecraft.getInstance();
      if (var7 == null) {
         return null;
      } else {
         try {
            long var8 = var7.getWindow().handle();
            double[] var10 = new double[1];
            double[] var11 = new double[1];
            int[] var12 = new int[1];
            int[] var13 = new int[1];
            GLFW.glfwGetCursorPos(var8, var10, var11);
            GLFW.glfwGetWindowSize(var8, var12, var13);
            if (var12[0] > 0 && var13[0] > 0) {
               float[] var37 = new float[2];
               float var53 = (float)(var10[0] / var12[0] * canvasW);
               var37[0] = var53;
               float var61 = (float)(var11[0] / var13[0] * canvasH);
               var37[1] = var61;
               return var37;
            } else {
               return null;
            }
         } catch (Throwable var62) {
            return null;
         }
      }
   }

   private static String pick(float var0, float var1) {
      String var6 = null;

      for (Entry var8 : RECTS.entrySet()) {
         HudLayout$Rect var9 = (HudLayout$Rect)var8.getValue();
         if (var9.frame == frame && var0 >= var9.x && var0 <= var9.x + var9.w && var1 >= var9.y && var1 <= var9.y + var9.h) {
            var6 = (String)var8.getKey();
         }
      }

      return var6;
   }

   public static void drawOverlay(long var0, float var2, float var3) {
      if (editing) {
         gridOn = gridKeyHeld();
         float[] var16 = cursor();
         if (dragging != null && var16 != null) {
            HudLayout$Rect var17 = RECTS.get(dragging);
            if (var17 != null && var17.frame == frame) {
               float var18 = clamp(var16[0] - grabX, 0.0F, Math.max(0.0F, var2 - var17.w));
               float var19 = clamp(var16[1] - grabY, 0.0F, Math.max(0.0F, var3 - var17.h));
               float var20 = gridStep(dragging);
               if (gridOn) {
                  var18 = snapAxis(var18, var17.w, var2, var20);
                  var19 = snapAxis(var19, var17.h, var3, var20);
               }

               float var182;
               if (gridOn) {
                  var182 = 5.0F;
               } else {
                  var182 = 10.0F;
               }

               snappedCenter = false;
               float var69 = Math.abs(var18 + var17.w * 0.5F - var2 * 0.5F);
               if (var69 <= var182) {
                  var18 = (var2 - var17.w) * 0.5F;
                  snappedCenter = true;
               }

               apply(dragging, var18, var19, var17.w, var17.h, var2, var3, snappedCenter);
               var17.x = var18;
               var17.y = var19;
            }
         }

         String var181;
         if (dragging == null && var16 != null) {
            var181 = pick(var16[0], var16[1]);
         } else {
            var181 = null;
         }

         hovered = var181;
         int var208 = ThemeColors.getAccentRgb();
         int var386 = 0xFF000000 | var208;
         int var209 = ThemeColors.getSurfaceRgb();
         int var387 = 0xFF000000 | var209;
         int var210 = ThemeColors.getTextRgb();
         int var388 = 0xFF000000 | var210;
         ClarityDraw.fillRRect(var0, 0.0F, 0.0F, var2, var3, 0.0F, 939524096);
         if (gridOn) {
            float var296;
            if (dragging != null) {
               var296 = gridStep(dragging);
            } else {
               var296 = 10.0F;
            }

            drawGrid(var0, var2, var3, var296, var386);
         }

         if (dragging != null && snappedCenter) {
            ClarityDraw.fillRRect(var0, var2 * 0.5F - 0.5F, 0.0F, 1.0F, var3, 0.0F, withAlpha(var386, 0.65F));
         }

         byte var389 = 0;

         for (Entry var22 : RECTS.entrySet()) {
            HudLayout$Rect var23 = (HudLayout$Rect)var22.getValue();
            if (var23.frame == frame) {
               var389 += 1;
               String var24 = (String)var22.getKey();
               boolean var25 = var24.equals(dragging);
               boolean var26 = var24.equals(hovered);
               float var27 = 2.0F;
               float var28 = var23.x - var27;
               float var29 = var23.y - var27;
               float var30 = var23.w + var27 * 2.0F;
               float var31 = var23.h + var27 * 2.0F;
               float var325 = 6.0F;
               float var364;
               if (var25) {
                  var364 = 0.22F;
               } else if (var26) {
                  var364 = 0.14F;
               } else {
                  var364 = 0.07F;
               }

               int var338 = withAlpha(var386, var364);
               ClarityDraw.fillRRect(var0, var28, var29, var30, var31, var325, var338);
               float var326 = 6.0F;
               float var345;
               if (var25) {
                  var345 = 2.0F;
               } else {
                  var345 = 1.0F;
               }

               float var380;
               if (var25) {
                  var380 = 1.0F;
               } else if (var26) {
                  var380 = 0.9F;
               } else {
                  var380 = 0.55F;
               }

               int var356 = withAlpha(var386, var380);
               ClarityDraw.strokeRRect(var0, var28, var29, var30, var31, var326, var345, var356);
               float var33 = ClarityDraw.textWidth(var0, "inter-sb", 10.0F, 0.0F, var24) + 12.0F;
               float var34 = 15.0F;
               float var35 = Math.max(2.0F, Math.min(var2 - var33 - 2.0F, var28));
               float var36 = var29 - var34 - 3.0F;
               if (var36 < 2.0F) {
                  var36 = var29 + var31 + 3.0F;
               }

               ClarityDraw.fillRRect(var0, var35, var36, var33, var34, 5.0F, withAlpha(var387, 0.94F));
               ClarityDraw.strokeRRect(var0, var35, var36, var33, var34, 5.0F, 1.0F, withAlpha(var386, 0.7F));
               float var344 = var35 + 6.0F;
               float var363 = var36 + var34 * 0.5F + 0.5F;
               ClarityDraw.text(var0, "inter-sb", 10.0F, 0.0F, var388, 17, var344, var363, var24);
            }
         }

         String var391 = "HUD Editor  drag elements to move them  hold Left Ctrl to snap to grid  Right Ctrl or Esc to finish";
         float var392 = ClarityDraw.textWidth(var0, "inter-med", 11.0F, 0.0F, var391) + 24.0F;
         float var393 = (var2 - var392) * 0.5F;
         float var394 = 8.0F;
         ClarityDraw.fillRRect(var0, var393, var394, var392, 22.0F, 11.0F, withAlpha(var387, 0.92F));
         ClarityDraw.strokeRRect(var0, var393, var394, var392, 22.0F, 11.0F, 1.0F, withAlpha(var386, 0.6F));
         float var350 = var2 * 0.5F;
         float var370 = var394 + 11.5F;
         ClarityDraw.text(var0, "inter-med", 11.0F, 0.0F, var388, 18, var350, var370, var391);
         if (var389 == 0) {
            String var395 = "No HUD elements are enabled. Turn on Notifications, ArrayList, HUD, Keybind List, Music Player or Target Hud.";
            float var352 = var2 * 0.5F;
            float var373 = var3 * 0.5F;
            ClarityDraw.text(var0, "inter-med", 12.0F, 0.0F, var388, 18, var352, var373, var395);
         }
      }
   }

   private static void drawGrid(long var0, float var2, float var3, float var4, int var5) {
      int var15 = withAlpha(var5, 0.12F);
      int var16 = withAlpha(var5, 0.24F);
      int var17 = 0;

      for (float var18 = 0.0F; var18 <= var2; var17++) {
         float var43 = var18 - 0.5F;
         float var45 = 0.0F;
         float var10 = 1.0F;
         float var12 = 0.0F;
         int var53;
         if (var17 % 5 == 0) {
            var53 = var16;
         } else {
            var53 = var15;
         }

         ClarityDraw.fillRRect(var0, var43, var45, var10, var3, var12, var53);
         var18 += var4;
      }

      int var58 = 0;

      for (float var59 = 0.0F; var59 <= var3; var58++) {
         float var44 = 0.0F;
         float var47 = var59 - 0.5F;
         float var50 = 1.0F;
         float var51 = 0.0F;
         int var56;
         if (var58 % 5 == 0) {
            var56 = var16;
         } else {
            var56 = var15;
         }

         ClarityDraw.fillRRect(var0, var44, var47, var2, var50, var51, var56);
         var59 += var4;
      }
   }

   private static void apply(String var0, float var1, float var2, float var3, float var4, float var5, float var6, boolean var7) {
      float var10000 = var1 + var3 * 0.5F;
      float var14 = var2 + var4 * 0.5F;
      boolean var112;
      if (var10000 < var5 * 0.5F) {
         var112 = true;
      } else {
         var112 = false;
      }

      boolean var111;
      if (var14 < var6 * 0.5F) {
         var111 = true;
      } else {
         var111 = false;
      }

      float var32;
      if (var112) {
         var32 = var1;
      } else {
         var32 = var5 - var1 - var3;
      }

      float var107;
      if (var111) {
         var107 = var2;
      } else {
         var107 = var6 - var2 - var4;
      }

      LinkedHashMap var34 = new LinkedHashMap();
      byte var21 = -1;
      int var244 = var0.hashCode() ^ 81651276;
      switch (OpaqueControlFlow.transformSwitchKey(var244)) {
         case 76491373:
            if (var0.equals("HUD")) {
               var21 = 5;
            }
            break;
         case 89604714:
            if (var0.equals("Target Hud")) {
               var21 = 3;
            }
            break;
         case 107461555:
            if (var0.equals("Music Player")) {
               var21 = 2;
            }
            break;
         case 123059575:
            if (var0.equals("Notifications")) {
               var21 = 0;
            }
            break;
         case 182046352:
            if (var0.equals("ArrayList")) {
               var21 = 4;
            }
            break;
         case 197097239:
            if (var0.equals("Keybind List")) {
               var21 = 1;
            }
      }

      var244 = var21 ^ 2070323969;
      switch (OpaqueControlFlow.transformSwitchKey(var244)) {
         case 253141169:
            float var110;
            if (HUD.instance != null) {
               var110 = HUD.instance.getScaleFactor();
            } else {
               var110 = 1.0F;
            }

            int var207 = Math.round(var1 / var110);
            var34.put("X", Math.max(0, var207));
            int var210 = Math.round(var2 / var110);
            var34.put("Y", Math.max(0, var210));
            break;
         case 253141171:
         case 253141174:
            String var127 = "Anchor";
            String var205;
            if (var111) {
               var205 = "Top ";
            } else {
               var205 = "Bottom ";
            }

            String var216;
            if (var112) {
               var216 = "Left";
            } else {
               var216 = "Right";
            }

            String var163 = var205 + var216;
            var34.put(var127, var163);
            int var213 = Math.round(var32);
            var34.put("X Offset", Math.max(0, var213));
            int var215 = Math.round(var107);
            var34.put("Y Offset", Math.max(0, var215));
            break;
         case 253141173:
            if (!var111 && var7) {
               var10000 = HudElements.bottomCenterClear(Minecraft.getInstance(), var5);
               var34.put("Anchor", "Bottom Center");
               var34.put("X", 0);
               String var139 = "Y";
               float var190 = var6 - var4;
               float var229 = var10000;
               Integer var194 = Math.round(var190 - var229 - var2);
               var34.put(var139, var194);
            } else {
               String var140 = "Anchor";
               String var203;
               if (var111) {
                  var203 = "Top ";
               } else {
                  var203 = "Bottom ";
               }

               String var236;
               if (var112) {
                  var236 = "Left";
               } else {
                  var236 = "Right";
               }

               String var196 = var203 + var236;
               var34.put(var140, var196);
               int var233 = Math.round(var32);
               var34.put("X", Math.max(0, var233));
               int var235 = Math.round(var107);
               var34.put("Y", Math.max(0, var235));
            }
            break;
         case 253141175:
            String var133 = "Position";
            String var204;
            if (var111) {
               var204 = "Top ";
            } else {
               var204 = "Bottom ";
            }

            String var222;
            if (var7) {
               var222 = "Center";
            } else if (var112) {
               var222 = "Left";
            } else {
               var222 = "Right";
            }

            String var179 = var204 + var222;
            var34.put(var133, var179);
            int var224 = Math.round(var32);
            var34.put("X Offset", Math.max(0, var224));
            int var226 = Math.round(var107);
            var34.put("Y Offset", Math.max(0, var226));
            break;
         case 253141183:
            String var130 = "Side";
            String var177;
            if (var112) {
               var177 = "Left";
            } else {
               var177 = "Right";
            }

            var34.put(var130, var177);
            int var218 = Math.round(var32);
            var34.put("Margin X", Math.max(0, var218));
            int var220 = Math.round(var2);
            var34.put("Margin Y", Math.max(0, var220));
            break;
         default:
            return;
      }

      String var238 = var0 + var34;
      if (!var238.equals(lastApplied)) {
         lastApplied = var238;
         ClarityConfig.putSettings((String)var0, var34, true);
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      float var8;
      if (var0 < var1) {
         var8 = var1;
      } else if (var0 > var2) {
         var8 = var2;
      } else {
         var8 = var0;
      }

      return var8;
   }

   private static int withAlpha(int var0, float var1) {
      return Math.round(clamp(var1, 0.0F, 1.0F) * 255.0F) << 24 | var0 & 16777215;
   }

   static {
      Hooks.bool0("HudLayout.isEditing", HudLayout::isEditing);
      Hooks.act0("HudLayout.enter", HudLayout::enter);
      Hooks.act0("HudLayout.exit", HudLayout::exit);
      Hooks.act0("HudLayout.exitNoGrab", HudLayout::exitNoGrab);
      Hooks.act1("HudLayout.onMouseButton", var0 -> {
         int[] var4 = (int[])var0;
         onMouseButton(var4[0], var4[1]);
      });
      LinkedHashMap var6 = new LinkedHashMap();
      RECTS = var6;
   }
}
