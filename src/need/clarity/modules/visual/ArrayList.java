package need.clarity.modules.visual;

import java.util.HashMap;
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
   public static ArrayList instance;
   private static final float SUFFIX_TEXT_SCALE = 0.8F;
   private static final NVGColor PRIMARY_SCRATCH_COLOR = NVGColor.create();
   private static final NVGColor SECONDARY_SCRATCH_COLOR = NVGColor.create();
   private static final Map<String, Float> ANIMATED_ENTRY_WIDTHS;
   private static final Map<String, Float> MEASURED_ENTRY_WIDTHS;
   private static final Map<String, Float> ENTRY_OPACITIES;
   private static float gradientHueDegrees = 0.0F;
   private static long lastGradientUpdateMillis = 0L;
   private static String lastMeasurementSettingsKey = "";
   private static final Map<String, String> cachedModuleModes;
   private static final float MODE_LABEL_SPACING_FACTOR = 0.4F;

   public ArrayList() {
      super("ArrayList", "Visual");
      instance = this;
   }

   public static boolean isBlurEnabled() {
      ArrayList arrayList = instance;
      return arrayList != null && arrayList.isEnabled() && arrayList.getSetting("Blur", false);
   }

   public static int getBlurStrength() {
      ArrayList arrayList = instance;
      if (arrayList == null) {
         return 2;
      } else {
         int configuredStrength = arrayList.getSetting("Blur Strength", 2);
         int cappedStrength = Math.min(4, configuredStrength);
         return Math.max(1, cappedStrength);
      }
   }

   public static void render(long nanoVgContext, float screenWidth, float screenHeight) {
      ArrayList arrayList = instance;
      if (arrayList != null) {
         int accentRgb = ThemeColors.getAccentRgb();
         ThemeColors.getAccent2Rgb();
         blendRgb(ThemeColors.getSurfaceRgb(), accentRgb, 0.02F);
         float accentHueDegrees = hueFromRgb(accentRgb);
         boolean rightSide = !"Left".equalsIgnoreCase(arrayList.getSetting("Side", "Right"));
         float scale = Math.max(0.1F, arrayList.getSetting("Scale", 1.0F));
         int horizontalMargin = arrayList.getSetting("Margin X", 6);
         int verticalMargin = arrayList.getSetting("Margin Y", 12);
         float rowHeight = arrayList.getSetting("Row Height", 22.0F);
         float horizontalPadding = arrayList.getSetting("H Padding", 18.0F);
         float textSize = arrayList.getSetting("Text Size", 12.0F);
         float animationSpeed = clamp(arrayList.getSetting("Anim Speed", 0.12F), 0.01F, 1.0F);
         float cornerRadius = arrayList.getSetting("Corner Radius", 4.0F);
         float rowGap = clamp(arrayList.getSetting("Row Gap", 0.0F), 0.0F, 8.0F);
         boolean flushEdges = arrayList.getSetting("Flush Edges", false);
         boolean drawBorder = arrayList.getSetting("Border", true);
         int defaultBorderRgb = blendRgb(ThemeColors.getBorderRgb(), accentRgb, 0.1F);
         int borderRgb = resolveThemeAwareColor(arrayList, "Border Color", defaultBorderRgb);
         float borderWidth = clamp(arrayList.getSetting("Border Width", 1.0F), 0.25F, 4.0F);
         boolean highlightBorder = arrayList.getSetting("Border Highlight", true);
         int defaultHighlightRgb = ThemeColors.isLight() ? 0 : 16777215;
         int highlightRgb = resolveThemeAwareColor(arrayList, "Highlight Color", defaultHighlightRgb);
         float highlightOpacity = clamp((float)arrayList.getSetting("Highlight Opacity", 20).intValue(), 0.0F, 100.0F) / 100.0F;
         String backgroundStyle = arrayList.getSetting("Background", "Solid");
         int backgroundRgb = resolveBackgroundColor(arrayList, "BG Color", 0);
         float backgroundOpacity = clamp((float)arrayList.getSetting("BG Opacity", 100).intValue(), 0.0F, 100.0F) / 100.0F;
         boolean gradientBackground = "Gradient".equalsIgnoreCase(backgroundStyle);
         float gradientSpeed = arrayList.getSetting("Gradient Speed", 1.0F);
         float gradientSaturation = clamp(arrayList.getSetting("Gradient Saturation", 0.8F), 0.0F, 1.0F);
         int outlineRgb = resolveThemeAwareColor(arrayList, "Outline Color", defaultBorderRgb);
         float outlineWidth = arrayList.getSetting("Outline Width", 1.0F);
         int textRgb = resolveThemeAwareColor(arrayList, "Text Color", ThemeColors.getTextRgb());
         float textOpacity = clamp((float)arrayList.getSetting("Text Opacity", 100).intValue(), 0.0F, 100.0F) / 100.0F;
         boolean drawShadow = arrayList.getSetting("Shadow", false);
         int shadowRgb = resolveThemeAwareColor(arrayList, "Shadow Color", 0);
         float shadowOpacity = clamp((float)arrayList.getSetting("Shadow Opacity", 60).intValue(), 0.0F, 100.0F) / 100.0F;
         boolean drawAccentBar = arrayList.getSetting("Accent Bar", false);
         int accentArgb = ThemeColors.resolveArgb(arrayList.getSetting("Accent Color", null), 0xFF000000 | accentRgb, false);
         float accentBarWidth = arrayList.getSetting("Accent Width", 2.0F);
         boolean showMode = arrayList.getSetting("Show Mode", true);
         String modeStyle = arrayList.getSetting("Mode Style", "Plain");
         int modeRgb = parseRgb(arrayList.getSetting("Mode Color", "#8A8F98"), 9080728) & 16777215;
         float modeOpacity = clamp((float)arrayList.getSetting("Mode Opacity", 100).intValue(), 0.0F, 100.0F) / 100.0F;
         float modeScale = clamp(arrayList.getSetting("Mode Scale", 1.0F), 0.5F, 1.5F);
         boolean showSuffix = arrayList.getSetting("Show Suffix", false);
         float suffixOpacity = clamp((float)arrayList.getSetting("Suffix Opacity", 55).intValue(), 0.0F, 100.0F) / 100.0F;
         long currentTimeMillis = System.currentTimeMillis();
         if (gradientBackground && lastGradientUpdateMillis > 0L) {
            float gradientDeltaSeconds = Math.min((float)(currentTimeMillis - lastGradientUpdateMillis) / 1000.0F, 0.1F);
            gradientHueDegrees = (gradientHueDegrees + gradientSpeed * 54.0F * gradientDeltaSeconds) % 360.0F;
         }

         lastGradientUpdateMillis = currentTimeMillis;
         List<ModuleBase> allModules = ModuleRegistry.all();
         java.util.ArrayList<ModuleBase> enabledModules = new java.util.ArrayList<>(allModules.size());

         for (int moduleIndex = 0; moduleIndex < allModules.size(); moduleIndex++) {
            ModuleBase module = allModules.get(moduleIndex);
            if (module.isEnabled() && !(module instanceof ArrayList)) {
               enabledModules.add(module);
            }
         }

         if (enabledModules.isEmpty()) {
            fadeEntryAnimations(ANIMATED_ENTRY_WIDTHS, animationSpeed);
            if (HudLayout.isEditing()) {
               float previewWidth = 90.0F * scale;
               float previewX = rightSide ? screenWidth - horizontalMargin - previewWidth : horizontalMargin;
               float previewY = verticalMargin;
               float previewHeight = rowHeight * scale;
               HudLayout.report("ArrayList", previewX, previewY, previewWidth, previewHeight);
            }
         } else {
            NanoVG.nvgFontFace(nanoVgContext, "inter-sb");
            NanoVG.nvgFontSize(nanoVgContext, textSize);
            NanoVG.nvgTextLetterSpacing(nanoVgContext, 0.0F);
            NanoVG.nvgTextAlign(nanoVgContext, 9);
            String measurementSettingsKey = textSize + "|" + showSuffix + "|" + showMode + "|" + modeStyle + "|" + modeScale;
            if (!measurementSettingsKey.equals(lastMeasurementSettingsKey)) {
               MEASURED_ENTRY_WIDTHS.clear();
               lastMeasurementSettingsKey = measurementSettingsKey;
            }

            for (int moduleIndex = 0; moduleIndex < enabledModules.size(); moduleIndex++) {
               String moduleName = enabledModules.get(moduleIndex).getName();
               String modeLabel;
               if (showMode) {
                  modeLabel = need.clarity.modules.visual.VisualSettingLookup.lookupVisualSetting(moduleName);
               } else {
                  modeLabel = null;
               }

               if (!MEASURED_ENTRY_WIDTHS.containsKey(moduleName) || !Objects.equals(modeLabel, cachedModuleModes.get(moduleName))) {
                  MEASURED_ENTRY_WIDTHS.put(moduleName, measureEntryWidth(nanoVgContext, moduleName, modeLabel, textSize, showSuffix, modeStyle, modeScale));
                  if (modeLabel == null) {
                     cachedModuleModes.remove(moduleName);
                  } else {
                     cachedModuleModes.put(moduleName, modeLabel);
                  }
               }
            }

            enabledModules.sort(
               (ModuleBase leftModule, ModuleBase rightModule) -> Float.compare(
                  MEASURED_ENTRY_WIDTHS.getOrDefault(rightModule.getName(), 0.0F),
                  MEASURED_ENTRY_WIDTHS.getOrDefault(leftModule.getName(), 0.0F)
               )
            );

            for (byte entryIndex = 0; entryIndex < enabledModules.size(); entryIndex += 1) {
               String moduleName = enabledModules.get(entryIndex).getName();
               float targetEntryWidth = MEASURED_ENTRY_WIDTHS.getOrDefault(moduleName, 0.0F) + horizontalPadding;
               float currentEntryWidth = ANIMATED_ENTRY_WIDTHS.getOrDefault(moduleName, 0.0F);
               if (currentEntryWidth == 0.0F) {
                  currentEntryWidth = targetEntryWidth;
               }

               ANIMATED_ENTRY_WIDTHS.put(moduleName, currentEntryWidth + (targetEntryWidth - currentEntryWidth) * animationSpeed);
               float currentOpacity = ENTRY_OPACITIES.getOrDefault(moduleName, 0.0F);
               ENTRY_OPACITIES.put(moduleName, currentOpacity + (1.0F - currentOpacity) * animationSpeed);
            }

            for (String moduleName : ANIMATED_ENTRY_WIDTHS.keySet().toArray(new String[0])) {
               if (!MEASURED_ENTRY_WIDTHS.containsKey(moduleName) || !containsModule(enabledModules, moduleName)) {
                  float fadedWidth = ANIMATED_ENTRY_WIDTHS.get(moduleName) * (1.0F - animationSpeed);
                  float fadedOpacity = ENTRY_OPACITIES.getOrDefault(moduleName, 1.0F) * (1.0F - animationSpeed);
                  ENTRY_OPACITIES.put(moduleName, fadedOpacity);
                  if (fadedWidth < 0.5F && fadedOpacity < 0.03F) {
                     ANIMATED_ENTRY_WIDTHS.remove(moduleName);
                     MEASURED_ENTRY_WIDTHS.remove(moduleName);
                     ENTRY_OPACITIES.remove(moduleName);
                     cachedModuleModes.remove(moduleName);
                  } else {
                     ANIMATED_ENTRY_WIDTHS.put(moduleName, fadedWidth);
                  }
               }
            }

            NanoVG.nvgSave(nanoVgContext);
            NanoVG.nvgScale(nanoVgContext, scale, scale);
            NanoVG.nvgTranslate(nanoVgContext, 0.0F, verticalMargin / scale);
            float logicalWidth = screenWidth / scale;
            float anchorX = rightSide ? logicalWidth - horizontalMargin / scale : horizontalMargin / scale;
            float rowY = 0.0F;
            byte visibleRowIndex = 0;
            boolean noBackground = "None".equalsIgnoreCase(backgroundStyle);
            boolean useBackdropBlur = !noBackground
               && !"Outline Only".equalsIgnoreCase(backgroundStyle)
               && arrayList.getSetting("Blur", false)
               && HudElements.backdropReady();
            float blurTint = clamp(arrayList.getSetting("Blur Tint", 0.5F), 0.0F, 1.0F);
            java.util.ArrayList<String> drawOrder = new java.util.ArrayList<>();
            HashMap<String, ModuleBase> modulesByName = new HashMap<>();

            for (ModuleBase module : enabledModules) {
               drawOrder.add(module.getName());
               modulesByName.put(module.getName(), module);
            }

            for (String animatingModuleName : ANIMATED_ENTRY_WIDTHS.keySet()) {
               if (!modulesByName.containsKey(animatingModuleName)) {
                  drawOrder.add(animatingModuleName);
               }
            }

            float maximumVisibleRowWidth = 0.0F;
            float contentHeight = 0.0F;

            for (int rowIndex = 0; rowIndex < drawOrder.size(); rowIndex++) {
               String moduleName = drawOrder.get(rowIndex);
               float animatedWidth = ANIMATED_ENTRY_WIDTHS.getOrDefault(moduleName, 0.0F);
               if (animatedWidth < 1.0F) {
                  rowY += rowHeight + rowGap;
               } else {
                  maximumVisibleRowWidth = Math.max(maximumVisibleRowWidth, animatedWidth);
                  contentHeight = rowY + rowHeight;
                  float entryOpacity = clamp(ENTRY_OPACITIES.getOrDefault(moduleName, 1.0F), 0.0F, 1.0F);
                  float baseEntryX = rightSide ? anchorX - animatedWidth : anchorX;
                  float entranceOffset = (1.0F - entryOpacity) * (rightSide ? 12.0F : -12.0F);
                  float entryX = baseEntryX + entranceOffset;
                  float topLeftRadius = cornerRadius;
                  float topRightRadius = cornerRadius;
                  float bottomRightRadius = cornerRadius;
                  float bottomLeftRadius = cornerRadius;
                  if (flushEdges) {
                     float unanimatedEntryX = rightSide ? anchorX - animatedWidth : anchorX;
                     float absoluteRowY = rowY + verticalMargin / scale;
                     boolean touchesLeftEdge = unanimatedEntryX <= 0.5F;
                     boolean touchesRightEdge = unanimatedEntryX + animatedWidth >= logicalWidth - 0.5F;
                     boolean touchesTopEdge = absoluteRowY <= 0.5F;
                     boolean touchesBottomEdge = absoluteRowY + rowHeight >= screenHeight / scale - 0.5F;

                     if (touchesTopEdge || touchesLeftEdge) {
                        topLeftRadius = 0.0F;
                     }

                     if (touchesTopEdge || touchesRightEdge) {
                        topRightRadius = 0.0F;
                     }

                     if (touchesBottomEdge || touchesRightEdge) {
                        bottomRightRadius = 0.0F;
                     }

                     if (touchesBottomEdge || touchesLeftEdge) {
                        bottomLeftRadius = 0.0F;
                     }
                  }

                  boolean backdropBlurFilled = useBackdropBlur
                     && HudElements.fillBlurRRect(
                        nanoVgContext,
                        entryX,
                        rowY,
                        animatedWidth,
                        rowHeight,
                        topLeftRadius,
                        topRightRadius,
                        bottomRightRadius,
                        bottomLeftRadius,
                        0.0F,
                        -verticalMargin / scale,
                        screenWidth / scale,
                        screenHeight / scale,
                        entryOpacity
                     );
                  float backdropTintMultiplier = backdropBlurFilled ? blurTint : 1.0F;

                  if (!noBackground) {
                     if ("Outline Only".equalsIgnoreCase(backgroundStyle)) {
                        setRgba(PRIMARY_SCRATCH_COLOR, outlineRgb, 0.9F * entryOpacity);
                        NanoVG.nvgBeginPath(nanoVgContext);
                        NanoVG.nvgRoundedRectVarying(nanoVgContext, entryX, rowY, animatedWidth, rowHeight, topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius);
                        NanoVG.nvgStrokeColor(nanoVgContext, PRIMARY_SCRATCH_COLOR);
                        NanoVG.nvgStrokeWidth(nanoVgContext, outlineWidth);
                        NanoVG.nvgStroke(nanoVgContext);
                     } else if (gradientBackground) {
                        float primaryGradientHue = (accentHueDegrees + gradientHueDegrees + visibleRowIndex * 22.0F) % 360.0F;
                        float secondaryGradientHue = (primaryGradientHue + 38.0F) % 360.0F;
                        setHsla(PRIMARY_SCRATCH_COLOR, primaryGradientHue, gradientSaturation, 0.55F, backgroundOpacity * entryOpacity * backdropTintMultiplier);
                        setHsla(SECONDARY_SCRATCH_COLOR, secondaryGradientHue, gradientSaturation, 0.48F, backgroundOpacity * entryOpacity * backdropTintMultiplier);
                        float gradientStartX = rightSide ? entryX + animatedWidth : entryX;
                        float gradientEndX = rightSide ? entryX : entryX + animatedWidth;
                        int primaryGradientArgb = rgbaToArgb(PRIMARY_SCRATCH_COLOR);
                        int secondaryGradientArgb = rgbaToArgb(SECONDARY_SCRATCH_COLOR);
                        ClarityDraw.fillRRectVaryingLinear(
                           nanoVgContext,
                           entryX,
                           rowY,
                           animatedWidth,
                           rowHeight,
                           topLeftRadius,
                           topRightRadius,
                           bottomRightRadius,
                           bottomLeftRadius,
                           gradientStartX,
                           rowY,
                           gradientEndX,
                           rowY,
                           primaryGradientArgb,
                           secondaryGradientArgb
                        );
                     } else {
                        int backgroundAlpha = Math.round(backgroundOpacity * entryOpacity * backdropTintMultiplier * 255.0F);
                        ClarityDraw.fillRRectVarying(
                           nanoVgContext,
                           entryX,
                           rowY,
                           animatedWidth,
                           rowHeight,
                           topLeftRadius,
                           topRightRadius,
                           bottomRightRadius,
                           bottomLeftRadius,
                           backgroundAlpha << 24 | backgroundRgb & 16777215
                        );
                     }
                  }

                  if (drawBorder && !"Outline Only".equalsIgnoreCase(backgroundStyle)) {
                     setRgba(PRIMARY_SCRATCH_COLOR, borderRgb, entryOpacity);
                     NanoVG.nvgBeginPath(nanoVgContext);
                     NanoVG.nvgRoundedRectVarying(nanoVgContext, entryX, rowY, animatedWidth, rowHeight, topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius);
                     NanoVG.nvgStrokeColor(nanoVgContext, PRIMARY_SCRATCH_COLOR);
                     NanoVG.nvgStrokeWidth(nanoVgContext, borderWidth);
                     NanoVG.nvgStroke(nanoVgContext);
                     if (highlightBorder && highlightOpacity > 0.0F) {
                        ClarityDraw.topHighlight(
                           nanoVgContext,
                           entryX,
                           rowY,
                           animatedWidth,
                           rowHeight,
                           Math.max(topLeftRadius, topRightRadius),
                           Math.round(highlightOpacity * entryOpacity * 255.0F) << 24 | highlightRgb & 16777215
                        );
                     }
                  }

                  if (drawAccentBar && !noBackground) {
                     float accentBarX = rightSide ? entryX : entryX + animatedWidth - accentBarWidth;
                     setRgba(PRIMARY_SCRATCH_COLOR, accentArgb, 0.92F * entryOpacity);
                     NanoVG.nvgBeginPath(nanoVgContext);
                     float accentCornerRadius = accentBarWidth / 2.0F;
                     float accentTopLeftRadius;
                     if (rightSide) {
                        if (topLeftRadius == 0.0F) {
                           accentTopLeftRadius = 0.0F;
                        } else {
                           accentTopLeftRadius = accentCornerRadius;
                        }
                     } else {
                        accentTopLeftRadius = accentCornerRadius;
                     }

                     float accentBottomLeftRadius;
                     if (rightSide) {
                        if (bottomLeftRadius == 0.0F) {
                           accentBottomLeftRadius = 0.0F;
                        } else {
                           accentBottomLeftRadius = accentCornerRadius;
                        }
                     } else {
                        accentBottomLeftRadius = accentCornerRadius;
                     }

                     float accentTopRightRadius;
                     if (rightSide) {
                        accentTopRightRadius = accentCornerRadius;
                     } else if (topRightRadius == 0.0F) {
                        accentTopRightRadius = 0.0F;
                     } else {
                        accentTopRightRadius = accentCornerRadius;
                     }

                     float accentBottomRightRadius;
                     if (rightSide) {
                        accentBottomRightRadius = accentCornerRadius;
                     } else if (bottomRightRadius == 0.0F) {
                        accentBottomRightRadius = 0.0F;
                     } else {
                        accentBottomRightRadius = accentCornerRadius;
                     }

                     NanoVG.nvgRoundedRectVarying(
                        nanoVgContext,
                        accentBarX,
                        rowY,
                        accentBarWidth,
                        rowHeight,
                        accentTopLeftRadius,
                        accentTopRightRadius,
                        accentBottomRightRadius,
                        accentBottomLeftRadius
                     );
                     NanoVG.nvgFillColor(nanoVgContext, PRIMARY_SCRATCH_COLOR);
                     NanoVG.nvgFill(nanoVgContext);
                  }

                  float textY = Math.round(rowY + rowHeight * 0.5F);
                  int textArgb = Math.round(textOpacity * entryOpacity * 255.0F) << 24 | textRgb & 16777215;
                  float textShadowOpacity = shadowOpacity * textOpacity * entryOpacity;
                  String modeLabel = showMode ? cachedModuleModes.get(moduleName) : null;

                  if (!showSuffix && modeLabel == null) {
                     float centeredTextX = Math.round(entryX + animatedWidth * 0.5F);
                     drawText(nanoVgContext, textSize, textArgb, 18, centeredTextX, textY, moduleName, drawShadow, shadowRgb, textShadowOpacity);
                  } else {
                     String suffix = showSuffix ? formatSuffix(moduleName) : null;
                     String formattedModeLabel = modeLabel == null ? null : formatModeLabel(modeLabel, modeStyle);
                     float suffixTextSize = textSize * SUFFIX_TEXT_SCALE;
                     float modeTextSize = textSize * modeScale;
                     float moduleNameWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", textSize, 0.0F, moduleName);
                     float suffixWidth = suffix == null ? 0.0F : ClarityDraw.textWidth(nanoVgContext, "inter-sb", suffixTextSize, 0.0F, suffix);
                     float modeWidth = formattedModeLabel == null
                        ? 0.0F
                        : ClarityDraw.textWidth(nanoVgContext, "inter-sb", modeTextSize, 0.0F, formattedModeLabel);
                     float modeGap = formattedModeLabel == null ? 0.0F : textSize * MODE_LABEL_SPACING_FACTOR;
                     float combinedTextWidth = moduleNameWidth + suffixWidth + modeGap + modeWidth;
                     float firstTextX = Math.round(entryX + animatedWidth * 0.5F - combinedTextWidth * 0.5F);
                     drawText(nanoVgContext, textSize, textArgb, 17, firstTextX, textY, moduleName, drawShadow, shadowRgb, textShadowOpacity);
                     float nextTextX = firstTextX + moduleNameWidth;
                     if (suffix != null) {
                        int suffixArgb = Math.round(textOpacity * suffixOpacity * entryOpacity * 255.0F) << 24 | textRgb & 16777215;
                        float suffixShadowOpacity = textShadowOpacity * suffixOpacity;
                        drawText(nanoVgContext, suffixTextSize, suffixArgb, 17, nextTextX, textY, suffix, drawShadow, shadowRgb, suffixShadowOpacity);
                        nextTextX += suffixWidth;
                     }

                     if (formattedModeLabel != null) {
                        int modeArgb = Math.round(modeOpacity * entryOpacity * 255.0F) << 24 | modeRgb;
                        float modeTextX = nextTextX + modeGap;
                        float modeShadowOpacity = shadowOpacity * modeOpacity * entryOpacity;
                        drawText(nanoVgContext, modeTextSize, modeArgb, 17, modeTextX, textY, formattedModeLabel, drawShadow, shadowRgb, modeShadowOpacity);
                     }
                  }

                  rowY += rowHeight + rowGap;
                  visibleRowIndex += 1;
               }
            }

            if (maximumVisibleRowWidth > 0.0F && HudLayout.isEditing()) {
               float layoutX = (rightSide ? anchorX - maximumVisibleRowWidth : anchorX) * scale;
               HudLayout.report("ArrayList", layoutX, verticalMargin, maximumVisibleRowWidth * scale, contentHeight * scale);
            }

            NanoVG.nvgRestore(nanoVgContext);
         }
      }
   }

   private static String formatModeLabel(String mode, String style) {
      if ("Brackets".equalsIgnoreCase(style)) {
         return "[" + mode + "]";
      } else {
         return "Dash".equalsIgnoreCase(style) ? "- " + mode : mode;
      }
   }

   private static float measureEntryWidth(long nanoVgContext, String moduleName, String mode, float textSize, boolean showSuffix, String modeStyle, float modeScale) {
      float width = ClarityDraw.textWidth(nanoVgContext, "inter-sb", textSize, 0.0F, moduleName);
      if (showSuffix) {
         width += ClarityDraw.textWidth(nanoVgContext, "inter-sb", textSize * SUFFIX_TEXT_SCALE, 0.0F, formatSuffix(moduleName));
      }

      if (mode != null) {
         width += textSize * MODE_LABEL_SPACING_FACTOR
            + ClarityDraw.textWidth(nanoVgContext, "inter-sb", textSize * modeScale, 0.0F, formatModeLabel(mode, modeStyle));
      }

      return width;
   }

   private static String formatSuffix(String moduleName) {
      int visibleLength = Math.min(2, moduleName.length());
      return " [" + moduleName.substring(0, visibleLength).toUpperCase() + "]";
   }

   private static void drawText(long nanoVgContext, float textSize, int textColor, int alignment, float x, float y, String text, boolean drawShadow, int shadowColor, float shadowOpacity) {
      if (drawShadow && shadowOpacity > 0.01F) {
         int shadowArgb = Math.round(clamp(shadowOpacity, 0.0F, 1.0F) * 255.0F) << 24 | shadowColor & 16777215;
         ClarityDraw.hudText(nanoVgContext, textSize, shadowArgb, alignment, x + 1.0F, y + 1.0F, text);
      }

      ClarityDraw.hudText(nanoVgContext, textSize, textColor, alignment, x, y, text);
   }

   private static int resolveThemeAwareColor(ArrayList arrayList, String settingName, int defaultRgb) {
      Object configuredColor = arrayList.getSetting(settingName, null);
      if (ThemeColors.isThemeValue(configuredColor)) {
         int themeRgb;
         if (configuredColor.toString().trim().equalsIgnoreCase("theme2")) {
            themeRgb = ThemeColors.getAccent2Rgb();
         } else {
            themeRgb = ThemeColors.getAccentRgb();
         }

         return themeRgb & 16777215;
      } else if (ThemeColors.isEnabled()) {
         return ThemeColors.getAccentRgb() & 16777215;
      } else {
         String colorValue = configuredColor == null ? null : configuredColor.toString();
         return parseRgb(colorValue, defaultRgb) & 16777215;
      }
   }

   private static int resolveBackgroundColor(ArrayList arrayList, String settingName, int defaultRgb) {
      Object configuredColor = arrayList.getSetting(settingName, null);
      if (ThemeColors.isThemeValue(configuredColor)) {
         int themeRgb;
         if (configuredColor.toString().trim().equalsIgnoreCase("theme2")) {
            themeRgb = ThemeColors.getAccent2Rgb();
         } else {
            themeRgb = ThemeColors.getAccentRgb();
         }

         return themeRgb & 16777215;
      } else {
         String colorValue = configuredColor == null ? null : configuredColor.toString();
         return parseRgb(colorValue, defaultRgb) & 16777215;
      }
   }

   public static boolean areAnimationsSettled() {
      for (float opacity : ENTRY_OPACITIES.values()) {
         if (opacity < 0.985F && opacity > 0.015F) {
            return false;
         }
      }

      List<ModuleBase> modules = ModuleRegistry.all();
      for (ModuleBase module : modules) {
         if (!(module instanceof ArrayList) && module.isEnabled()) {
            float measuredWidth = MEASURED_ENTRY_WIDTHS.getOrDefault(module.getName(), 0.0F);
            if (measuredWidth != 0.0F) {
               float animatedWidth = ANIMATED_ENTRY_WIDTHS.getOrDefault(module.getName(), 0.0F);
               if (Math.abs(measuredWidth - animatedWidth) > 0.05F) {
                  return false;
               }
            }
         }
      }

      for (Entry<String, Float> animatedWidth : ANIMATED_ENTRY_WIDTHS.entrySet()) {
         if (!MEASURED_ENTRY_WIDTHS.containsKey(animatedWidth.getKey()) && animatedWidth.getValue() > 0.5F) {
            return false;
         }
      }

      return true;
   }

   private static boolean containsModule(java.util.ArrayList<ModuleBase> modules, String moduleName) {
      for (ModuleBase module : modules) {
         if (module.getName().equals(moduleName)) {
            return true;
         }
      }

      return false;
   }

   private static void fadeEntryAnimations(Map<String, Float> animatedWidths, float animationSpeed) {
      for (String moduleName : animatedWidths.keySet().toArray(new String[0])) {
         float animatedWidth = animatedWidths.get(moduleName) * (1.0F - animationSpeed);
         float opacity = ENTRY_OPACITIES.getOrDefault(moduleName, 1.0F) * (1.0F - animationSpeed);
         ENTRY_OPACITIES.put(moduleName, opacity);
         if (animatedWidth < 0.5F && opacity < 0.03F) {
            animatedWidths.remove(moduleName);
            MEASURED_ENTRY_WIDTHS.remove(moduleName);
            ENTRY_OPACITIES.remove(moduleName);
            cachedModuleModes.remove(moduleName);
         } else {
            animatedWidths.put(moduleName, animatedWidth);
         }
      }
   }

   private static float clamp(float value, float minimum, float maximum) {
      if (value < minimum) {
         return minimum;
      } else {
         return Math.min(value, maximum);
      }
   }

   private static int blendRgb(int fromRgb, int toRgb, float amount) {
      float blendAmount = clamp(amount, 0.0F, 1.0F);
      int fromRed = fromRgb >> 16 & 0xFF;
      int fromGreen = fromRgb >> 8 & 0xFF;
      int fromBlue = fromRgb & 0xFF;
      int toRed = toRgb >> 16 & 0xFF;
      int toGreen = toRgb >> 8 & 0xFF;
      int toBlue = toRgb & 0xFF;
      return Math.round(fromRed + (toRed - fromRed) * blendAmount) << 16
         | Math.round(fromGreen + (toGreen - fromGreen) * blendAmount) << 8
         | Math.round(fromBlue + (toBlue - fromBlue) * blendAmount);
   }

   private static float hueFromRgb(int rgb) {
      float red = (rgb >> 16 & 0xFF) / 255.0F;
      float green = (rgb >> 8 & 0xFF) / 255.0F;
      float blue = (rgb & 0xFF) / 255.0F;
      float maximum = Math.max(red, Math.max(green, blue));
      float minimum = Math.min(red, Math.min(green, blue));
      float chroma = maximum - minimum;
      if (chroma <= 1.0E-4F) {
         return 0.0F;
      } else {
         float hueSector;
         if (maximum == red) {
            hueSector = (green - blue) / chroma % 6.0F;
         } else if (maximum == green) {
            hueSector = (blue - red) / chroma + 2.0F;
         } else {
            hueSector = (red - green) / chroma + 4.0F;
         }

         float hueDegrees = hueSector * 60.0F;
         return hueDegrees < 0.0F ? hueDegrees + 360.0F : hueDegrees;
      }
   }

   private static int parseRgb(String colorValue, int fallbackRgb) {
      if (colorValue != null && !colorValue.isEmpty()) {
         String hexadecimalValue = colorValue.startsWith("#") ? colorValue.substring(1) : colorValue;
         try {
            return (int)Long.parseLong(hexadecimalValue, 16);
         } catch (NumberFormatException ignored) {
            return fallbackRgb;
         }
      } else {
         return fallbackRgb;
      }
   }

   private static void setRgba(NVGColor target, int rgb, float alpha) {
      NanoVG.nvgRGBAf((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, alpha, target);
   }

   private static void setHsla(NVGColor target, float hueDegrees, float saturation, float lightness, float alpha) {
      float red;
      float green;
      float blue;
      if (saturation == 0.0F) {
         blue = lightness;
         green = lightness;
         red = lightness;
      } else {
         float maximum;
         if (lightness < 0.5F) {
            maximum = lightness * (1.0F + saturation);
         } else {
            maximum = lightness + saturation - lightness * saturation;
         }

         float minimum = 2.0F * lightness - maximum;
         red = hueToRgb(minimum, maximum, hueDegrees / 360.0F + 0.33333334F);
         green = hueToRgb(minimum, maximum, hueDegrees / 360.0F);
         blue = hueToRgb(minimum, maximum, hueDegrees / 360.0F - 0.33333334F);
      }

      NanoVG.nvgRGBAf(red, green, blue, alpha, target);
   }

   private static float hueToRgb(float minimum, float maximum, float hue) {
      if (hue < 0.0F) {
         hue++;
      }

      if (hue > 1.0F) {
         hue--;
      }

      if (hue < 0.16666667F) {
         return minimum + (maximum - minimum) * 6.0F * hue;
      } else if (hue < 0.5F) {
         return maximum;
      } else {
         return hue < 0.6666667F ? minimum + (maximum - minimum) * (0.6666667F - hue) * 6.0F : minimum;
      }
   }

   private static int rgbaToArgb(NVGColor color) {
      int red = (int)(color.r() * 255.0F) & 0xFF;
      int green = (int)(color.g() * 255.0F) & 0xFF;
      int blue = (int)(color.b() * 255.0F) & 0xFF;
      int alpha = ((int)(color.a() * 255.0F) & 0xFF) << 24;
      return alpha | red << 16 | green << 8 | blue;
   }

   static {
      ANIMATED_ENTRY_WIDTHS = new HashMap<>();
      MEASURED_ENTRY_WIDTHS = new HashMap<>();
      ENTRY_OPACITIES = new HashMap<>();
      cachedModuleModes = new HashMap<>();
   }
}
