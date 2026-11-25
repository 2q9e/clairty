package need.clarity.modules.visual;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.nvg.ClarityDraw;
import need.clarity.nvg.HudElements;
import need.clarity.nvg.HudLayout;
import need.clarity.util.ThemeColors;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;

public class ArrayList extends ModuleBase {
   public static ArrayList a;
   private static final float b = 0.8F;
   private static final NVGColor c = NVGColor.create();
   private static final NVGColor d = NVGColor.create();
   private static final Map<String, Float> e;
   private static final Map<String, Float> f;
   private static final Map<String, Float> g;
   private static float h = 0.0F;
   private static long i = 0L;
   private static String j = "";
   private static final Map<String, String> k;
   private static final float l = 0.4F;

   public ArrayList() {
      super("ArrayList", "Visual");
      a = this;
   }

   public static boolean a() {
      ArrayList var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Blur", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static int b() {
      ArrayList var5 = a;
      if (var5 == null) {
         return 2;
      } else {
         int var13 = var5.getSetting("Blur Strength", 2);
         int var10 = Math.min(4, var13);
         return Math.max(1, var10);
      }
   }

   public static void a(long var0, float var2, float var3) {
      ArrayList var20 = a;
      if (var20 != null) {
         int var21 = ThemeColors.getAccentRgb();
         ThemeColors.getAccent2Rgb();
         a(ThemeColors.getSurfaceRgb(), var21, 0.02F);
         float var24 = a(var21);
         String var10000 = var20.getSetting("Side", "Right");
         String var120 = "Left";
         String var740 = var10000;
         boolean var728;
         if (!var120.equalsIgnoreCase(var740)) {
            var728 = true;
         } else {
            var728 = false;
         }

         boolean var26 = var728;
         float var27 = Math.max(0.1F, var20.getSetting("Scale", 1.0F));
         int var28 = var20.getSetting("Margin X", 6);
         int var29 = var20.getSetting("Margin Y", 12);
         float var30 = var20.getSetting("Row Height", 22.0F);
         float var31 = var20.getSetting("H Padding", 18.0F);
         float var32 = var20.getSetting("Text Size", 12.0F);
         float var33 = a(var20.getSetting("Anim Speed", 0.12F), 0.01F, 1.0F);
         float var34 = var20.getSetting("Corner Radius", 4.0F);
         float var35 = a(var20.getSetting("Row Gap", 0.0F), 0.0F, 8.0F);
         boolean var36 = var20.getSetting("Flush Edges", false);
         boolean var37 = var20.getSetting("Border", true);
         int var38 = a(ThemeColors.getBorderRgb(), var21, 0.1F);
         int var39 = a(var20, "Border Color", var38);
         float var40 = a(var20.getSetting("Border Width", 1.0F), 0.25F, 4.0F);
         boolean var41 = var20.getSetting("Border Highlight", true);
         String var762 = "Highlight Color";
         int var1160;
         if (ThemeColors.isLight()) {
            var1160 = 0;
         } else {
            var1160 = 16777215;
         }

         int var42 = a(var20, var762, var1160);
         float var43 = a((float)var20.getSetting("Highlight Opacity", 20).intValue(), 0.0F, 100.0F) / 100.0F;
         String var44 = var20.getSetting("Background", "Solid");
         int var45 = b(var20, "BG Color", 0);
         float var46 = a((float)var20.getSetting("BG Opacity", 100).intValue(), 0.0F, 100.0F) / 100.0F;
         boolean var47 = "Gradient".equalsIgnoreCase(var44);
         float var48 = var20.getSetting("Gradient Speed", 1.0F);
         float var49 = a(var20.getSetting("Gradient Saturation", 0.8F), 0.0F, 1.0F);
         int var50 = a(var20, "Outline Color", var38);
         float var51 = var20.getSetting("Outline Width", 1.0F);
         int var52 = a(var20, "Text Color", ThemeColors.getTextRgb());
         float var53 = a((float)var20.getSetting("Text Opacity", 100).intValue(), 0.0F, 100.0F) / 100.0F;
         boolean var54 = var20.getSetting("Shadow", false);
         int var55 = a(var20, "Shadow Color", 0);
         float var56 = a((float)var20.getSetting("Shadow Opacity", 60).intValue(), 0.0F, 100.0F) / 100.0F;
         boolean var57 = var20.getSetting("Accent Bar", false);
         int var58 = ThemeColors.resolveArgb(var20.getSetting("Accent Color", null), 0xFF000000 | var21, false);
         float var59 = var20.getSetting("Accent Width", 2.0F);
         boolean var60 = var20.getSetting("Show Mode", true);
         String var61 = var20.getSetting("Mode Style", "Plain");
         int var62 = a(var20.getSetting("Mode Color", "#8A8F98"), 9080728) & 16777215;
         float var63 = a((float)var20.getSetting("Mode Opacity", 100).intValue(), 0.0F, 100.0F) / 100.0F;
         float var64 = a(var20.getSetting("Mode Scale", 1.0F), 0.5F, 1.5F);
         boolean var65 = var20.getSetting("Show Suffix", false);
         float var66 = a((float)var20.getSetting("Suffix Opacity", 55).intValue(), 0.0F, 100.0F) / 100.0F;
         long var67 = System.currentTimeMillis();
         if (var47 && i > 0L) {
            float var1382 = Math.min((float)(var67 - i) / 1000.0F, 0.1F);
            float var298 = h;
            float var808 = var48 * 54.0F;
            float var1061 = var1382;
            float var809 = var808 * var1061;
            h = (var298 + var809) % 360.0F;
         }

         i = var67;
         List<ModuleBase> var1335 = ModuleRegistry.all();
         int var1063 = var1335.size();
         java.util.ArrayList<ModuleBase> var304 = new java.util.ArrayList<>(var1063);
         java.util.ArrayList<ModuleBase> var70 = var304;

         for (int var71 = 0; var71 < var1335.size(); var71++) {
            ModuleBase var1341 = var1335.get(var71);
            if (var1341.isEnabled() && !(var1341 instanceof ArrayList)) {
               var70.add(var1341);
            }
         }

         if (var70.isEmpty()) {
            a(e, var33);
            if (HudLayout.isEditing()) {
               float var1336 = 90.0F * var27;
               String var313 = "ArrayList";
               float var817;
               if (!var728) {
                  var817 = var28;
               } else {
                  var817 = var2 - var28 - var1336;
               }

               float var1065 = var29;
               float var1195 = var30 * var27;
               HudLayout.report(var313, var817, var1065, var1336, var1195);
            }
         } else {
            NanoVG.nvgFontFace(var0, "inter-sb");
            NanoVG.nvgFontSize(var0, var32);
            NanoVG.nvgTextLetterSpacing(var0, 0.0F);
            NanoVG.nvgTextAlign(var0, 9);
            String var1337 = var32 + "|" + var65 + "|" + var60 + "|" + var61 + "|" + var64;
            if (!var1337.equals(j)) {
               f.clear();
               j = var1337;
            }

            for (int var72 = 0; var72 < var70.size(); var72++) {
               String var1347 = var70.get(var72).getName();
               String var707;
               if (var60) {
                  var707 = need.clarity.modules.visual.VisualSettingLookup.lookupVisualSetting(var1347);
               } else {
                  var707 = null;
               }

               if (!f.containsKey(var1347) || !Objects.equals(var707, k.get(var1347))) {
                  f.put(var1347, a(var0, var1347, var707, var32, var65, var61, var64));
                  if (var707 == null) {
                     k.remove(var1347);
                  } else {
                     k.put(var1347, var707);
                  }
               }
            }

            var70.sort(
               (ModuleBase var0x, ModuleBase var1) -> Float.compare(
                  f.getOrDefault(var1.getName(), 0.0F), f.getOrDefault(var0x.getName(), 0.0F)
               )
            );

            for (byte var1338 = 0; var1338 < var70.size(); var1338 += 1) {
               String var1343 = var70.get(var1338).getName();
               float var1346 = f.getOrDefault(var1343, 0.0F) + var31;
               float var1349 = e.getOrDefault(var1343, 0.0F);
               if (var1349 == 0.0F) {
                  var1349 = var1346;
               }

               e.put(var1343, var1349 + (var1346 - var1349) * var33);
               float var1352 = g.getOrDefault(var1343, 0.0F);
               g.put(var1343, var1352 + (1.0F - var1352) * var33);
            }

            for (String var75 : e.keySet().toArray(new String[0])) {
               if (!f.containsKey(var75) || !a(var70, var75)) {
                  float var77 = e.get(var75) * (1.0F - var33);
                  float var78 = g.getOrDefault(var75, 1.0F) * (1.0F - var33);
                  g.put(var75, var78);
                  if (var77 < 0.5F && var78 < 0.03F) {
                     e.remove(var75);
                     f.remove(var75);
                     g.remove(var75);
                     k.remove(var75);
                  } else {
                     e.put(var75, var77);
                  }
               }
            }

            NanoVG.nvgSave(var0);
            NanoVG.nvgScale(var0, var27, var27);
            NanoVG.nvgTranslate(var0, 0.0F, var29 / var27);
            float var1340 = var2 / var27;
            float var675;
            if (var728) {
               var675 = var1340 - var28 / var27;
            } else {
               var675 = var28 / var27;
            }

            float var1342 = var675;
            float var1345 = 0.0F;
            byte var1348 = 0;
            boolean var1351 = "None".equalsIgnoreCase(var44);
            boolean var397;
            if (!var1351 && !"Outline Only".equalsIgnoreCase(var44) && var20.getSetting("Blur", false) && HudElements.backdropReady()) {
               var397 = true;
            } else {
               var397 = false;
            }

            boolean var1353 = var397;
            float var1354 = a(var20.getSetting("Blur Tint", 0.5F), 0.0F, 1.0F);
            java.util.ArrayList var403 = new java.util.ArrayList();
            java.util.ArrayList var79 = var403;
            HashMap var404 = new HashMap();
            HashMap var80 = var404;

            for (ModuleBase var1358 : var70) {
               var79.add(var1358.getName());
               var80.put(var1358.getName(), var1358);
            }

            for (String var82 : e.keySet()) {
               if (!var80.containsKey(var82)) {
                  var79.add(var82);
               }
            }

            float var1356 = 0.0F;
            float var1357 = 0.0F;

            for (int var83 = 0; var83 < var79.size(); var83++) {
               String var84 = (String)var79.get(var83);
               float var85 = e.getOrDefault(var84, 0.0F);
               if (var85 < 1.0F) {
                  var1345 += var30 + var35;
               } else {
                  var1356 = Math.max(var1356, var85);
                  var1357 = var1345 + var30;
                  float var86 = a(g.getOrDefault(var84, 1.0F), 0.0F, 1.0F);
                  float var445;
                  if (var26) {
                     var445 = var1342 - var85;
                  } else {
                     var445 = var1342;
                  }

                  float var867 = 1.0F - var86;
                  float var1159;
                  if (var26) {
                     var1159 = 12.0F;
                  } else {
                     var1159 = -12.0F;
                  }

                  float var868 = var867 * var1159;
                  float var1360 = var445 + var868;
                  float var91 = var34;
                  float var90 = var34;
                  float var89 = var34;
                  float var88 = var34;
                  if (var36) {
                     float var453;
                     if (var26) {
                        var453 = var1342 - var85;
                     } else {
                        var453 = var1342;
                     }

                     float var94 = var1345 + var29 / var27;
                     boolean var729;
                     if (var453 <= 0.5F) {
                        var729 = true;
                     } else {
                        var729 = false;
                     }

                     boolean var738;
                     if (var453 + var85 >= var1340 - 0.5F) {
                        var738 = true;
                     } else {
                        var738 = false;
                     }

                     boolean var655;
                     if (var94 <= 0.5F) {
                        var655 = true;
                     } else {
                        var655 = false;
                     }

                     boolean var736;
                     if (var94 + var30 >= var3 / var27 - 0.5F) {
                        var736 = true;
                     } else {
                        var736 = false;
                     }

                     if (var655 || var729) {
                        var88 = 0.0F;
                     }

                     if (var655 || var738) {
                        var89 = 0.0F;
                     }

                     if (var736 || var738) {
                        var90 = 0.0F;
                     }

                     if (var736 || var729) {
                        var91 = 0.0F;
                     }
                  }

                  boolean var731;
                  if (var1353
                     && HudElements.fillBlurRRect(
                        var0, var1360, var1345, var85, var30, var88, var89, var90, var91, 0.0F, -var29 / var27, var2 / var27, var3 / var27, var86
                     )) {
                     var731 = true;
                  } else {
                     var731 = false;
                  }

                  float var654;
                  if (var731) {
                     var654 = var1354;
                  } else {
                     var654 = 1.0F;
                  }

                  if (!var1351) {
                     if ("Outline Only".equalsIgnoreCase(var44)) {
                        a(c, var50, 0.9F * var86);
                        NanoVG.nvgBeginPath(var0);
                        NanoVG.nvgRoundedRectVarying(var0, var1360, var1345, var85, var30, var88, var89, var90, var91);
                        NanoVG.nvgStrokeColor(var0, c);
                        NanoVG.nvgStrokeWidth(var0, var51);
                        NanoVG.nvgStroke(var0);
                     } else if (var47) {
                        float var1363 = (var24 + h + var1348 * 22.0F) % 360.0F;
                        float var1367 = (var1363 + 38.0F) % 360.0F;
                        a(c, var1363, var49, 0.55F, var46 * var86 * var654);
                        a(d, var1367, var49, 0.48F, var46 * var86 * var654);
                        float var730;
                        if (var26) {
                           var730 = var1360 + var85;
                        } else {
                           var730 = var1360;
                        }

                        float var634;
                        if (var26) {
                           var634 = var1360;
                        } else {
                           var634 = var1360 + var85;
                        }

                        int var1333 = a(c);
                        int var1334 = a(d);
                        ClarityDraw.fillRRectVaryingLinear(
                           var0, var1360, var1345, var85, var30, var88, var89, var90, var91, var730, var1345, var634, var1345, var1333, var1334
                        );
                     } else {
                        int var1366 = Math.round(var46 * var86 * var654 * 255.0F);
                        ClarityDraw.fillRRectVarying(var0, var1360, var1345, var85, var30, var88, var89, var90, var91, var1366 << 24 | var45 & 16777215);
                     }
                  }

                  if (var37 && !"Outline Only".equalsIgnoreCase(var44)) {
                     a(c, var39, 1.0F * var86);
                     NanoVG.nvgBeginPath(var0);
                     NanoVG.nvgRoundedRectVarying(var0, var1360, var1345, var85, var30, var88, var89, var90, var91);
                     NanoVG.nvgStrokeColor(var0, c);
                     NanoVG.nvgStrokeWidth(var0, var40);
                     NanoVG.nvgStroke(var0);
                     if (var41 && var43 > 0.0F) {
                        ClarityDraw.topHighlight(
                           var0, var1360, var1345, var85, var30, Math.max(var88, var89), Math.round(var43 * var86 * 255.0F) << 24 | var42 & 16777215
                        );
                     }
                  }

                  if (var57 && !var1351) {
                     float var633;
                     if (var26) {
                        var633 = var1360;
                     } else {
                        var633 = var1360 + var85 - var59;
                     }

                     a(c, var58, 0.92F * var86);
                     NanoVG.nvgBeginPath(var0);
                     float var1368 = var59 / 2.0F;
                     float var630;
                     if (var26) {
                        if (var88 == 0.0F) {
                           var630 = 0.0F;
                        } else {
                           var630 = var1368;
                        }
                     } else {
                        var630 = var1368;
                     }

                     float var534;
                     if (var26) {
                        if (var91 == 0.0F) {
                           var534 = 0.0F;
                        } else {
                           var534 = var1368;
                        }
                     } else {
                        var534 = var1368;
                     }

                     float var732;
                     if (var26) {
                        var732 = var1368;
                     } else if (var89 == 0.0F) {
                        var732 = 0.0F;
                     } else {
                        var732 = var1368;
                     }

                     float var627;
                     if (var26) {
                        var627 = var1368;
                     } else if (var90 == 0.0F) {
                        var627 = 0.0F;
                     } else {
                        var627 = var1368;
                     }

                     NanoVG.nvgRoundedRectVarying(var0, var633, var1345, var59, var30, var630, var732, var627, var534);
                     NanoVG.nvgFillColor(var0, c);
                     NanoVG.nvgFill(var0);
                  }

                  float var1365 = Math.round(var1345 + var30 * 0.5F);
                  int var1369 = Math.round(var53 * var86 * 255.0F) << 24 | var52 & 16777215;
                  float var1372 = var56 * var53 * var86;
                  String var733;
                  if (var60) {
                     var733 = k.get(var84);
                  } else {
                     var733 = null;
                  }

                  if (!var65 && var733 == null) {
                     float var1378 = Math.round(var1360 + var85 * 0.5F);
                     a(var0, var32, var1369, 18, var1378, var1365, var84, var54, var55, var1372);
                  } else {
                     String var562;
                     if (var65) {
                        var562 = a(var84);
                     } else {
                        var562 = null;
                     }

                     String var737;
                     if (var733 == null) {
                        var737 = null;
                     } else {
                        var737 = a(var733, var61);
                     }

                     float var100 = var32 * 0.8F;
                     float var101 = var32 * var64;
                     float var102 = ClarityDraw.textWidth(var0, "inter-sb", var32, 0.0F, var84);
                     float var617;
                     if (var562 == null) {
                        var617 = 0.0F;
                     } else {
                        var617 = ClarityDraw.textWidth(var0, "inter-sb", var100, 0.0F, var562);
                     }

                     float var734;
                     if (var737 == null) {
                        var734 = 0.0F;
                     } else {
                        var734 = ClarityDraw.textWidth(var0, "inter-sb", var101, 0.0F, var737);
                     }

                     float var735;
                     if (var737 == null) {
                        var735 = 0.0F;
                     } else {
                        var735 = var32 * 0.4F;
                     }

                     float var1383 = var102 + var617 + var735 + var734;
                     float var584 = var1360 + var85 * 0.5F;
                     float var919 = var1383 * 0.5F;
                     float var107 = Math.round(var584 - var919);
                     a(var0, var32, var1369, 17, var107, var1365, var84, var54, var55, var1372);
                     float var1380 = var107 + var102;
                     if (var562 != null) {
                        int var1181 = Math.round(var53 * var66 * var86 * 255.0F) << 24 | var52 & 16777215;
                        float var1306 = var1372 * var66;
                        a(var0, var100, var1181, 17, var1380, var1365, var562, var54, var55, var1306);
                        var1380 += var617;
                     }

                     if (var737 != null) {
                        int var1381 = Math.round(var63 * var86 * 255.0F) << 24 | var62;
                        float var1241 = var1380 + var735;
                        float var1309 = var56 * var63 * var86;
                        a(var0, var101, var1381, 17, var1241, var1365, var737, var54, var55, var1309);
                     }
                  }

                  var1345 += var30 + var35;
                  var1348 += 1;
               }
            }

            if (var1356 > 0.0F && HudLayout.isEditing()) {
               float var666;
               if (var26) {
                  var666 = var1342 - var1356;
               } else {
                  var666 = var1342;
               }

               HudLayout.report("ArrayList", var666 * var27, var29, var1356 * var27, var1357 * var27);
            }

            NanoVG.nvgRestore(var0);
         }
      }
   }

   private static String a(String var0, String var1) {
      if ("Brackets".equalsIgnoreCase(var1)) {
         return "[" + var0 + "]";
      } else {
         return "Dash".equalsIgnoreCase(var1) ? "- " + var0 : var0;
      }
   }

   private static float a(long var0, String var2, String var3, float var4, boolean var5, String var6, float var7) {
      float var19 = ClarityDraw.textWidth(var0, "inter-sb", var4, 0.0F, var2);
      if (var5) {
         var19 += ClarityDraw.textWidth(var0, "inter-sb", var4 * 0.8F, 0.0F, a(var2));
      }

      if (var3 != null) {
         var19 += var4 * 0.4F + ClarityDraw.textWidth(var0, "inter-sb", var4 * var7, 0.0F, a(var3, var6));
      }

      return var19;
   }

   private static String a(String var0) {
      int var9 = var0.length();
      int var8 = Math.min(2, var9);
      return " [" + var0.substring(0, var8).toUpperCase() + "]";
   }

   private static void a(long var0, float var2, int var3, int var4, float var5, float var6, String var7, boolean var8, int var9, float var10) {
      if (var8 && var10 > 0.01F) {
         int var35 = Math.round(a(var10, 0.0F, 1.0F) * 255.0F) << 24 | var9 & 16777215;
         float var42 = var5 + 1.0F;
         float var45 = var6 + 1.0F;
         ClarityDraw.hudText(var0, var2, var35, var4, var42, var45, var7);
      }

      ClarityDraw.hudText(var0, var2, var3, var4, var5, var6, var7);
   }

   private static int a(ArrayList var0, String var1, int var2) {
      Object var6 = var0.getSetting(var1, null);
      if (ThemeColors.isThemeValue(var6)) {
         int var25;
         if (var6.toString().trim().equalsIgnoreCase("theme2")) {
            var25 = ThemeColors.getAccent2Rgb();
         } else {
            var25 = ThemeColors.getAccentRgb();
         }

         return var25 & 16777215;
      } else if (ThemeColors.isEnabled()) {
         return ThemeColors.getAccentRgb() & 16777215;
      } else {
         String var15;
         if (var6 == null) {
            var15 = null;
         } else {
            var15 = var6.toString();
         }

         return a(var15, var2) & 16777215;
      }
   }

   private static int b(ArrayList var0, String var1, int var2) {
      Object var6 = var0.getSetting(var1, null);
      if (ThemeColors.isThemeValue(var6)) {
         int var22;
         if (var6.toString().trim().equalsIgnoreCase("theme2")) {
            var22 = ThemeColors.getAccent2Rgb();
         } else {
            var22 = ThemeColors.getAccentRgb();
         }

         return var22 & 16777215;
      } else {
         String var21;
         if (var6 == null) {
            var21 = null;
         } else {
            var21 = var6.toString();
         }

         return a(var21, var2) & 16777215;
      }
   }

   public static boolean c() {
      Iterator var3 = g.entrySet().iterator();

      while (var3.hasNext()) {
         float var5 = (Float)((Entry)var3.next()).getValue();
         if (var5 < 0.985F && var5 > 0.015F) {
            return false;
         }
      }

      List var83 = ModuleRegistry.all();

      for (int var84 = 0; var84 < var83.size(); var84++) {
         ModuleBase var86 = (ModuleBase)var83.get(var84);
         if (!(var86 instanceof ArrayList) && var86.isEnabled()) {
            float var6 = f.getOrDefault(var86.getName(), 0.0F);
            if (var6 != 0.0F) {
               float var75 = e.getOrDefault(var86.getName(), 0.0F);
               if (Math.abs(var6 - var75) > 0.05F) {
                  return false;
               }
            }
         }
      }

      for (Entry var87 : e.entrySet()) {
         if (!f.containsKey(var87.getKey()) && (Float)var87.getValue() > 0.5F) {
            return false;
         }
      }

      return true;
   }

   private static boolean a(java.util.ArrayList<ModuleBase> var0, String var1) {
      for (int var4 = 0; var4 < var0.size(); var4++) {
         if (((ModuleBase)var0.get(var4)).getName().equals(var1)) {
            return true;
         }
      }

      return false;
   }

   private static void a(Map<String, Float> var0, float var1) {
      for (String var8 : var0.keySet().toArray(new String[0])) {
         float var9 = (Float)var0.get(var8) * (1.0F - var1);
         float var10 = g.getOrDefault(var8, 1.0F) * (1.0F - var1);
         g.put(var8, var10);
         if (var9 < 0.5F && var10 < 0.03F) {
            var0.remove(var8);
            f.remove(var8);
            g.remove(var8);
            k.remove(var8);
         } else {
            var0.put(var8, var9);
         }
      }
   }

   private static float a(float var0, float var1, float var2) {
      float var7;
      if (var0 < var1) {
         var7 = var1;
      } else {
         var7 = Math.min(var0, var2);
      }

      return var7;
   }

   private static int a(int var0, int var1, float var2) {
      float var75 = a(var2, 0.0F, 1.0F);
      int var7 = var0 >> 16 & 0xFF;
      int var8 = var0 >> 8 & 0xFF;
      int var9 = var0 & 0xFF;
      int var10000 = var1 >> 16 & 0xFF;
      int var11 = var1 >> 8 & 0xFF;
      int var12 = var1 & 0xFF;
      float var31 = var7;
      float var50 = (var10000 - var7) * var75;
      return Math.round(var31 + var50) << 16 | Math.round(var8 + (var11 - var8) * var75) << 8 | Math.round(var9 + (var12 - var9) * var75);
   }

   private static float a(int var0) {
      float var4 = (var0 >> 16 & 0xFF) / 255.0F;
      float var5 = (var0 >> 8 & 0xFF) / 255.0F;
      float var6 = (var0 & 0xFF) / 255.0F;
      float var7 = Math.max(var4, Math.max(var5, var6));
      float var67 = Math.min(var4, Math.min(var5, var6));
      float var9 = var7 - var67;
      if (var9 <= 1.0E-4F) {
         return 0.0F;
      } else {
         float var10;
         if (var7 == var4) {
            var10 = (var5 - var6) / var9 % 6.0F;
         } else if (var7 == var5) {
            var10 = (var6 - var4) / var9 + 2.0F;
         } else {
            var10 = (var4 - var5) / var9 + 4.0F;
         }

         float var11 = var10 * 60.0F;
         float var45;
         if (var11 < 0.0F) {
            var45 = var11 + 360.0F;
         } else {
            var45 = var11;
         }

         return var45;
      }
   }

   private static int a(String var0, int var1) {
      if (var0 != null && !var0.isEmpty()) {
         String var18;
         if (var0.startsWith("#")) {
            var18 = var0.substring(1);
         } else {
            var18 = var0;
         }

         String var4 = var18;

         try {
            return (int)Long.parseLong(var4, 16);
         } catch (NumberFormatException var19) {
            return var1;
         }
      } else {
         return var1;
      }
   }

   private static void a(NVGColor var0, int var1, float var2) {
      NanoVG.nvgRGBAf((var1 >> 16 & 0xFF) / 255.0F, (var1 >> 8 & 0xFF) / 255.0F, (var1 & 0xFF) / 255.0F, var2, var0);
   }

   private static void a(NVGColor var0, float var1, float var2, float var3, float var4) {
      float var58;
      float var59;
      float var60;
      if (var2 == 0.0F) {
         var60 = var3;
         var59 = var3;
         var58 = var3;
      } else {
         float var30;
         if (var3 < 0.5F) {
            var30 = var3 * (1.0F + var2);
         } else {
            var30 = var3 + var2 - var3 * var2;
         }

         float var11 = 2.0F * var3 - var30;
         var58 = b(var11, var30, var1 / 360.0F + 0.33333334F);
         var59 = b(var11, var30, var1 / 360.0F);
         var60 = b(var11, var30, var1 / 360.0F - 0.33333334F);
      }

      NanoVG.nvgRGBAf(var58, var59, var60, var4, var0);
   }

   private static float b(float var0, float var1, float var2) {
      if (var2 < 0.0F) {
         var2++;
      }

      if (var2 > 1.0F) {
         var2--;
      }

      if (var2 < 0.16666667F) {
         return var0 + (var1 - var0) * 6.0F * var2;
      } else if (var2 < 0.5F) {
         return var1;
      } else {
         return var2 < 0.6666667F ? var0 + (var1 - var0) * (0.6666667F - var2) * 6.0F : var0;
      }
   }

   private static int a(NVGColor var0) {
      int var10000 = (int)(var0.r() * 255.0F) & 0xFF;
      int var5 = (int)(var0.g() * 255.0F) & 0xFF;
      int var6 = (int)(var0.b() * 255.0F) & 0xFF;
      int var28 = ((int)(var0.a() * 255.0F) & 0xFF) << 24;
      int var41 = var10000 << 16;
      return var28 | var41 | var5 << 8 | var6;
   }

   static {
      HashMap var2 = new HashMap();
      e = var2;
      HashMap var3 = new HashMap();
      f = var3;
      HashMap var4 = new HashMap();
      g = var4;
      HashMap var9 = new HashMap();
      k = var9;
   }
}
