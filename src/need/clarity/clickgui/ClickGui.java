package need.clarity.clickgui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

import need.clarity.config.ConfigFiles;

public final class ClickGui {
   public static final String GUI_MODULE = "Click GUI";
   static final String[] SPECIAL_PAGES = new String[]{"Themes", "Profiles", "Binds", "Servers", "GUI"};
   static final LinkedHashMap<String, List<GuiData.Setting>> GUI_SETTING_SECTIONS = new LinkedHashMap<>();
   static final List<GuiData.Setting> ALL_GUI_SETTINGS = new ArrayList<>();
   static final String[] BACKGROUND_OPTIONS = new String[]{"Aurora", "Nebula", "Waves", "Solid"};
   private static String lastSelectedPage;
   final GuiData guiData;
   final GuiStore store;
   final Anim animation = new Anim();
   Theme activeTheme = Theme.from(Map.of());
   float screenWidth;
   float screenHeight;
   float mouseScreenX = -9999.0F;
   float mouseScreenY = -9999.0F;
   float windowX;
   float windowY;
   float windowWidth;
   float windowHeight;
   float windowScale = 1.0F;
   float windowCenterX;
   float windowCenterY;
   float mouseWindowX;
   float mouseWindowY;
   long lastRenderNanos = 0L;
   float elapsedTimeSeconds = 0.0F;
   float openProgressValue = 0.0F;
   boolean closing = false;
   boolean closed = false;
   String currentPage;
   float pageSwitchTime = 0.0F;
   final TextField search = new TextField(48);
   TextField focused;
   Runnable focusCommit;
   String listenModule;
   String listenSetting;
   final Set<String> expanded = new HashSet<>();
   final Set<String> collapsedSections = new HashSet<>();
   final Map<String, Float> measured = new HashMap<>();
   final Map<String, float[]> scrollStates = new HashMap<>();
   Consumer<Float> valueDrag;
   Consumer<float[]> vectorDrag;
   ClickGui.Pop popup;
   final List<ClickGui.Hit> hitRegions = new ArrayList<>();
   final List<ClickGui.Toast> toasts = new ArrayList<>();
   final List<ClickGui.Ripple> ripples = new ArrayList<>();
   String hoveredModule;
   float hoverStartTime;
   String confirmationId;
   float confirmationTime;
   final TextField nameField = new TextField(32);
   final TextField addField = new TextField(64);
   String addFieldOwner;
   float clipX = -1000000.0F;
   float clipY = -1000000.0F;
   float clipWidth = 2000000.0F;
   float clipHeight = 2000000.0F;
   int layer = 0;
   static final int SNAPSHOT_NONE = 0;
   static final int SNAPSHOT_CLOSE_ANIMATION = 1;
   static final int SNAPSHOT_THEME_TRANSITION = 2;
   int snapshotRequest = 0;
   boolean haveSnapshot = false;
   boolean snapshotPass = false;
   float closeAnimationStartTime = -1.0F;
   String closeAnimationStyle = "Fade";
   float[][] closeAnimationShards;
   String pendingThemeName;
   List<String> pendingThemeColors;
   float themeTransitionTime = -99.0F;
   float themeOriginX;
   float themeOriginY;
   String themeTransitionStyle = "Ripple";
   Theme previousTheme;
   float sidebarWidth = 210.0F;
   boolean pageSlideEnabled = true;
   String draggedControlId;
   String focusedControlId;
   private String tipText;
   private String tipKey;

   private static void section(String sectionName, GuiData.Setting... settings) {
      GUI_SETTING_SECTIONS.put(sectionName, List.of(settings));
      ALL_GUI_SETTINGS.addAll(List.of(settings));
   }

   private static GuiData.Setting def(String settingName, String settingType, Object defaultValue, Object metadata) {
      return def(settingName, settingType, defaultValue, metadata, null);
   }

   private static GuiData.Setting def(
      String settingName,
      String settingType,
      Object defaultValue,
      Object metadata,
      Map<String, Object> options
   ) {
      ArrayList<Object> settingDefinition = new ArrayList<>(List.of(settingName, settingType));
      settingDefinition.add(defaultValue);
      if (metadata != null) {
         settingDefinition.add(metadata);
      }

      if (options != null) {
         settingDefinition.add(new LinkedHashMap<>(options));
      }

      return GuiData.Setting.of(settingDefinition);
   }

   public ClickGui(GuiData guiData, GuiStore guiStore) {
      this.guiData = guiData;
      this.store = guiStore;
      String requestedPage = lastSelectedPage;
      if (requestedPage == null) {
         Object savedPage = guiStore.gui("Last Page");
         if (savedPage instanceof String) {
            requestedPage = (String)savedPage;
         }
      }

      if (requestedPage == null || !guiData.categories.containsKey(requestedPage) && !Arrays.asList(SPECIAL_PAGES).contains(requestedPage)) {
         this.currentPage = guiData.categories.isEmpty() ? "GUI" : guiData.categories.keySet().iterator().next();
      } else {
         this.currentPage = requestedPage;
      }

      this.pageSwitchTime = -1.0F;
   }

   public float openProgress() {
      return this.closing && this.closeAnimationStartTime >= 0.0F ? 1.0F - Anim.ease(this.closeT() * 1.15F) : this.openProgressValue;
   }

   public boolean isClosed() {
      return this.closed;
   }

   public void close() {
      if (!this.closing) {
         this.closing = true;
         this.popup = null;
         this.focused = null;
         this.listenModule = null;
         this.listenSetting = null;
         this.valueDrag = null;
         this.vectorDrag = null;
         this.closeAnimationStyle = this.getStringSetting("Close Animation", "Fade");
         this.closeAnimationStartTime = -1.0F;
         if (!"Fade".equals(this.closeAnimationStyle)) {
            this.snapshotRequest = 1;
         } else {
            this.closeAnimationStartTime = this.elapsedTimeSeconds;
         }

         lastSelectedPage = this.currentPage;

         try {
            this.store.setGui("Last Page", this.currentPage);
         } catch (Throwable ignored) {
         }
      }
   }

   public float scale() {
      return (float)num(this.store.gui("Scale"), 1.0);
   }

   public String background() {
      Object background = this.store.gui("Background");
      return background == null ? "Aurora" : String.valueOf(background);
   }

   public boolean backgroundOn() {
      return !"None".equals(this.background());
   }

   public float backgroundDim() {
      return (float)num(this.getSettingValue("Click GUI", "Background Dim"), 0.42);
   }

   public boolean blurWindowOnly() {
      return "Window Only".equals(this.getStringSetting("Blur Area", "Everywhere"));
   }

   public boolean frosted() {
      return bool(this.getSettingValue("Click GUI", "Frosted Panels"), true);
   }

   public boolean crispText() {
      return bool(this.getSettingValue("Click GUI", "Smooth Text"), true);
   }

   public boolean wantsScene() {
      return this.backgroundOn() || this.frosted();
   }

   public int blur() {
      return (int)Math.round(num(this.store.gui("Blur"), 3.0));
   }

   public Theme theme() {
      return this.activeTheme;
   }

   public int bgAccent() {
      return this.previousTheme != null && !"Fade".equals(this.themeTransitionStyle) ? Theme.mix(this.previousTheme.accent, this.activeTheme.accent, this.themeP()) : this.activeTheme.accent;
   }

   public int bgAccent2() {
      return this.previousTheme != null && !"Fade".equals(this.themeTransitionStyle) ? Theme.mix(this.previousTheme.accent2, this.activeTheme.accent2, this.themeP()) : this.activeTheme.accent2;
   }

   public int snapshotRequest() {
      return this.snapshotRequest;
   }

   public void renderSnapshot(Canvas canvas, float screenWidth, float screenHeight) {
      this.screenWidth = screenWidth;
      this.screenHeight = screenHeight;
      this.animation.frame(0.0F, this.animationSpeed());
      this.layoutWindow(1.0F);
      this.hitRegions.clear();
      this.layer = 0;
      this.noClip();
      this.snapshotPass = true;

      try {
         canvas.save();
         this.drawWindow(canvas);
         canvas.restore();
      } finally {
         this.snapshotPass = false;
      }
   }

   public void snapshotTaken(boolean success) {
      int completedSnapshotRequest = this.snapshotRequest;
      this.snapshotRequest = 0;
      this.haveSnapshot = success;
      if (completedSnapshotRequest == SNAPSHOT_CLOSE_ANIMATION) {
         if (!success) {
            this.closeAnimationStyle = "Fade";
         }

         this.closeAnimationStartTime = this.elapsedTimeSeconds;
         this.buildShards();
      } else if (completedSnapshotRequest == SNAPSHOT_THEME_TRANSITION) {
         this.previousTheme = this.activeTheme;
         if (this.pendingThemeName != null) {
            this.store.applyTheme(this.pendingThemeName, this.pendingThemeColors);
         }

         if (this.pendingThemeName != null) {
            this.toast(this.pendingThemeName + " applied");
         }

         this.pendingThemeName = null;
         this.pendingThemeColors = null;
         this.themeTransitionTime = success ? this.elapsedTimeSeconds : -99.0F;
         if (!success) {
            this.previousTheme = null;
         }
      }
   }

   public boolean animating() {
      return this.animation.busy() || this.closing || !this.toasts.isEmpty() || this.valueDrag != null;
   }

   public void mouseMove(float mouseX, float mouseY) {
      this.mouseScreenX = mouseX;
      this.mouseScreenY = mouseY;
      this.toWindow();
      if (this.valueDrag != null) {
         this.valueDrag.accept(this.mouseWindowX);
      }

      if (this.vectorDrag != null) {
         this.vectorDrag.accept(new float[]{this.mouseWindowX, this.mouseWindowY});
      }
   }

   public void mouseDown(float mouseX, float mouseY, int button) {
      this.mouseMove(mouseX, mouseY);
      if (!this.closing) {
         if (this.listenModule == null && this.listenSetting == null) {
            ClickGui.Hit hit = this.hitAt(this.mouseWindowX, this.mouseWindowY);
            if (this.popup == null || hit != null && hit.layer() != 0) {
               if (this.focused != null) {
                  Runnable commitFocusedValue = this.focusCommit;
                  this.focused = null;
                  this.focusCommit = null;
                  if (commitFocusedValue != null) {
                     commitFocusedValue.run();
                  }
               }

               if (hit != null) {
                  if (button == 1 && hit.rightClickAction() != null) {
                     hit.rightClickAction().run();
                  } else if (button == 0 && hit.clickAction() != null) {
                     hit.clickAction().run();
                  }
               }
            } else {
               this.popup = null;
               this.focused = null;
            }
         } else if (button == 0) {
            this.listenModule = null;
            this.listenSetting = null;
         } else {
            this.applyListen(switch (button) {
               case 1 -> "Right Click";
               case 2 -> "Middle Click";
               default -> "Mouse " + (button + 1);
            });
         }
      }
   }

   public void mouseUp(float mouseX, float mouseY, int button) {
      this.mouseMove(mouseX, mouseY);
      this.valueDrag = null;
      this.vectorDrag = null;
   }

   public void scroll(float mouseX, float mouseY, float scrollAmount) {
      this.mouseMove(mouseX, mouseY);
      if (this.popup != null && !this.popup.color && this.isInsidePopup(this.mouseWindowX, this.mouseWindowY)) {
         this.popup.scrollTarget -= scrollAmount * 26.0F;
      } else {
         ClickGui.Hit hit = this.hitAt(this.mouseWindowX, this.mouseWindowY);
         if (hit != null && hit.scrollAction() != null) {
            hit.scrollAction().accept(scrollAmount);
         } else {
            float[] pageScroll = this.scrollStates.computeIfAbsent(this.currentPageScrollKey(), ignored -> new float[3]);
            pageScroll[0] = Math.max(0.0F, Math.min(pageScroll[2], pageScroll[0] - scrollAmount * 52.0F));
         }
      }
   }

   public boolean key(int keyCode, int modifiers) {
      if (this.closing) {
         return true;
      } else {
         boolean controlDown = (modifiers & 2) != 0;
         if (this.listenModule == null && this.listenSetting == null) {
            if (this.focused == null) {
               if (keyCode == 256) {
                  if (this.popup != null) {
                     this.popup = null;
                     return true;
                  } else if (!this.search.text.isEmpty()) {
                     this.search.set("");
                     return true;
                  } else {
                     this.close();
                     return true;
                  }
               } else if (keyCode == 344) {
                  this.close();
                  return true;
               } else if (controlDown && keyCode == 70) {
                  this.focus(this.search, null);
                  return true;
               } else {
                  return false;
               }
            } else if (keyCode != 256 && keyCode != 257 && keyCode != 335) {
               if (this.focused.key(keyCode, controlDown, this.store.clipboard())) {
                  if (this.focused == this.search) {
                     this.resetScroll();
                  }

                  if (this.focusCommit != null
                     && this.focused != this.search
                     && this.focused != this.nameField
                     && this.focused != this.addField
                     && (this.popup == null || this.focused != this.popup.filter)) {
                     this.focusCommit.run();
                  }

                  return true;
               } else {
                  return true;
               }
            } else {
               if (this.focusCommit != null) {
                  this.focusCommit.run();
               }

               if (this.focused == this.search && keyCode == 256) {
                  this.search.set("");
               }

               this.focused = null;
               return true;
            }
         } else {
            this.applyListen(keyCode == 256 ? "NONE" : KeyNames.name(keyCode));
            return true;
         }
      }
   }

   public void chars(String text) {
      if (!this.closing) {
         if (this.focused == null && this.popup != null && !this.popup.color) {
            this.focus(this.popup.filter, null);
         }

         if (this.focused != null) {
            this.focused.type(text);
            if (this.focused == this.search) {
               this.resetScroll();
            }

            if (this.focusCommit != null
               && this.focused != this.nameField
               && this.focused != this.addField
               && (this.popup == null || this.focused != this.popup.filter)) {
               this.focusCommit.run();
            }
         }
      }
   }

   public void render(Canvas canvas, float screenWidth, float screenHeight, long nowNanos) {
      float frameDeltaSeconds = this.lastRenderNanos == 0L ? 0.0F : (float)(nowNanos - this.lastRenderNanos) / 1.0E9F;
      this.lastRenderNanos = nowNanos;
      this.elapsedTimeSeconds += frameDeltaSeconds;
      this.screenWidth = screenWidth;
      this.screenHeight = screenHeight;
      this.animation.frame(frameDeltaSeconds, this.animationSpeed());
      this.activeTheme = Theme.from(this.store.theme());
      if (this.previousTheme != null && this.themeP() >= 1.0F) {
         this.previousTheme = null;
         this.themeTransitionTime = -99.0F;
      }

      if (this.previousTheme != null && "Fade".equals(this.themeTransitionStyle)) {
         this.activeTheme = Theme.lerp(this.previousTheme, this.activeTheme, Anim.ease(this.themeP()));
      }

      this.ripples.removeIf(ripple -> this.elapsedTimeSeconds - ripple.startTimeSeconds() > 1.0F);
      if (this.closing) {
         if (this.closeAnimationStartTime < 0.0F) {
            this.closeAnimationStartTime = this.elapsedTimeSeconds;
            this.closeAnimationStyle = "Fade";
            this.haveSnapshot = false;
         }

         float closeProgress = this.closeT();
         if (closeProgress >= 1.0F) {
            this.closed = true;
         } else {
            this.hitRegions.clear();
            this.layer = 0;
            this.noClip();
            this.drawClose(canvas, closeProgress);
            this.drawToasts(canvas);
         }
      } else {
         this.openProgressValue = this.animation.to("open", 1.0F, 7.5F);
         this.layoutWindow(this.openProgressValue);
         this.toWindow();
         this.hitRegions.clear();
         this.layer = 0;
         this.noClip();
         String openAnimation = this.getStringSetting("Open Animation", "Fade");
         boolean isCrtAnimation = "CRT".equals(openAnimation);
         float crtVerticalScale = 1.0F;
         canvas.save();
         if (isCrtAnimation) {
            float crtHorizontalScale = Anim.easeOutCubic(Math.min(1.0F, this.openProgressValue / 0.4F));
            crtVerticalScale = Anim.easeOutCubic(Math.max(0.0F, (this.openProgressValue - 0.35F) / 0.65F));
            canvas.alpha(Math.min(1.0F, this.openProgressValue * 4.0F));
            canvas.translate(this.windowCenterX, this.windowCenterY);
            canvas.scale2(Math.max(0.003F, crtHorizontalScale), 0.01F + 0.99F * crtVerticalScale);
            canvas.translate(-this.windowCenterX, -this.windowCenterY);
         } else {
            canvas.alpha("Slide".equals(openAnimation) ? Math.min(1.0F, this.openProgressValue * 2.0F) : Math.min(1.0F, this.openProgressValue * 1.15F));
            canvas.translate(this.windowCenterX, this.windowCenterY);
            canvas.scale(this.windowScale);
            canvas.translate(-this.windowCenterX, -this.windowCenterY);
         }

         this.drawWindow(canvas);
         if (isCrtAnimation && crtVerticalScale < 0.999F) {
            canvas.rect(this.windowX, this.windowY, this.windowWidth, this.windowHeight, this.windowCornerRadius(), Theme.withAlpha(-1, (1.0F - crtVerticalScale) * 0.85F));
         }

         canvas.restore();
         this.drawThemeTransition(canvas);
         this.drawToasts(canvas);
         this.drawTooltip(canvas);
      }
   }

   private void layoutWindow(float openProgress) {
      float configuredWidth = (float)num(this.getSettingValue("Click GUI", "Window Width"), 1000.0);
      float configuredHeight = (float)num(this.getSettingValue("Click GUI", "Window Height"), 650.0);
      this.windowWidth = Math.min(configuredWidth, this.screenWidth - 48.0F);
      this.windowHeight = Math.min(configuredHeight, this.screenHeight - 48.0F);
      this.sidebarWidth = Math.max(150.0F, Math.min((float)num(this.getSettingValue("Click GUI", "Sidebar Width"), 210.0), this.windowWidth * 0.4F));
      this.windowX = (this.screenWidth - this.windowWidth) / 2.0F;
      this.windowY = (this.screenHeight - this.windowHeight) / 2.0F;
      this.windowScale = 1.0F;
      if (!this.snapshotPass) {
         String animationStyle = this.getStringSetting("Open Animation", "Fade");
         switch (animationStyle) {
            case "Pop":
               this.windowY = this.windowY + (1.0F - Anim.easeOutCubic(openProgress)) * 26.0F;
               this.windowScale = 0.9F + 0.1F * Anim.easeOutBack(Math.min(1.0F, openProgress * 1.02F));
               break;
            case "Slide":
               this.windowY = this.windowY + (1.0F - Anim.easeOutCubic(openProgress)) * this.screenHeight * 0.4F;
               break;
            case "Zoom":
               this.windowScale = 0.55F + 0.45F * Anim.easeOutCubic(openProgress);
         }
      }

      this.windowCenterX = this.windowX + this.windowWidth / 2.0F;
      this.windowCenterY = this.windowY + this.windowHeight / 2.0F;
   }

   private float windowCornerRadius() {
      return (float)num(this.getSettingValue("Click GUI", "Rounding"), 16.0);
   }

   private void drawWindow(Canvas canvas) {
      float cornerRadius = this.windowCornerRadius();
      float panelOpacity = (float)num(this.getSettingValue("Click GUI", "Panel Opacity"), 0.82);
      boolean accentGlowEnabled = bool(this.getSettingValue("Click GUI", "Accent Glow"), true);
      float borderWidth = (float)num(this.getSettingValue("Click GUI", "Border Width"), 1.2);
      float borderOpacity = (float)num(this.getSettingValue("Click GUI", "Border Opacity"), 0.55);
      float shadowStrength = (float)num(this.getSettingValue("Click GUI", "Shadow"), 1.0);
      if (shadowStrength > 0.01F) {
         canvas.shadow(this.windowX, this.windowY + 18.0F * shadowStrength, this.windowWidth, this.windowHeight, cornerRadius, 30.0F + 40.0F * shadowStrength, Theme.withAlpha(-16777216, Math.min(0.9F, 0.6F * shadowStrength)));
      }

      if (accentGlowEnabled) {
         float glowPulse = 0.18F + 0.06F * (float)Math.sin(this.elapsedTimeSeconds * 1.6F);
         canvas.shadow(this.windowX, this.windowY, this.windowWidth, this.windowHeight, cornerRadius, 46.0F, Theme.withAlpha(this.activeTheme.accent, glowPulse));
      }

      if (this.frosted()) {
         canvas.glass(this.windowX, this.windowY, this.windowWidth, this.windowHeight, cornerRadius, 1.0F);
      }

      canvas.rect(this.windowX, this.windowY, this.windowWidth, this.windowHeight, cornerRadius, Theme.withAlpha(this.activeTheme.surface, panelOpacity * 0.88F));
      canvas.gradient(this.windowX, this.windowY, this.windowWidth, this.windowHeight * 0.5F, cornerRadius, Theme.withAlpha(this.activeTheme.accent, 0.07F), Theme.withAlpha(this.activeTheme.accent, 0.0F), false);
      if (borderWidth > 0.01F && borderOpacity > 0.01F) {
         canvas.strokeGradient(
            this.windowX + borderWidth / 2.0F,
            this.windowY + borderWidth / 2.0F,
            this.windowWidth - borderWidth,
            this.windowHeight - borderWidth,
            cornerRadius,
            borderWidth,
            Theme.withAlpha(this.activeTheme.accent, borderOpacity),
            Theme.withAlpha(this.activeTheme.border, borderOpacity * 0.9F)
         );
      }

      this.drawSidebar(canvas, cornerRadius);
      this.drawContent(canvas);
      if (this.popup != null && !this.snapshotPass) {
         this.drawPop(canvas);
      }
   }

   private void toWindow() {
      this.mouseWindowX = this.windowCenterX + (this.mouseScreenX - this.windowCenterX) / this.windowScale;
      this.mouseWindowY = this.windowCenterY + (this.mouseScreenY - this.windowCenterY) / this.windowScale;
   }

   private void drawSidebar(Canvas canvas, float windowCornerRadius) {
      float sidebarX = this.windowX;
      float sidebarY = this.windowY;
      float sidebarWidth = this.sidebarWidth;
      canvas.rect(sidebarX, sidebarY, sidebarWidth, this.windowHeight, windowCornerRadius, Theme.withAlpha(this.activeTheme.backgroundColor, 0.35F));
      canvas.line(sidebarX + sidebarWidth, sidebarY + 18.0F, sidebarX + sidebarWidth, sidebarY + this.windowHeight - 18.0F, 1.0F, Theme.withAlpha(this.activeTheme.border, 0.6F));
      String logoTint = this.getStringSetting("Logo Tint", "Accent");

      int logoColor = switch (logoTint) {
         case "Accent 2" -> this.activeTheme.accent2;
         case "Text" -> this.activeTheme.text;
         default -> this.activeTheme.accent;
      };
      boolean useOriginalLogo = "Original".equals(logoTint);
      float logoSize = 38.0F;
      float logoTextY = sidebarY + 47.0F;
      float logoX = sidebarX + 20.0F - 0.25F * logoSize;
      float logoY = logoTextY - 0.762F * logoSize;
      if (bool(this.getSettingValue("Click GUI", "Logo Glow"), true)) {
         float logoGlowPulse = 0.5F + 0.5F * (float)Math.sin(this.elapsedTimeSeconds * 1.8F);
         canvas.glow(logoX + 0.5F * logoSize, logoY + 0.5F * logoSize, 22.0F + 4.0F * logoGlowPulse, Theme.withAlpha(useOriginalLogo ? -1 : logoColor, 0.2F + 0.1F * logoGlowPulse));
      }

      if (!canvas.logo(logoX, logoY, logoSize, useOriginalLogo ? -1 : logoColor, 1.0F)) {
         canvas.text("inter-sb", 22.0F, sidebarX + 20.0F, logoTextY, 65, logoColor, "C");
      }

      canvas.text("inter-sb", 22.0F, logoX + 0.746F * logoSize + 3.5F, logoTextY, 65, this.activeTheme.text, "larity");
      float searchX = sidebarX + 16.0F;
      float searchY = sidebarY + 70.0F;
      float searchWidth = sidebarWidth - 32.0F;
      float searchHeight = 32.0F;
      float searchCornerRadius = this.controlCornerRadius() + 1.0F;
      boolean searchFocused = this.focused == this.search;
      float searchFocusProgress = this.animation.to("searchFocus", searchFocused ? 1.0F : 0.0F, 14.0F);
      canvas.rect(searchX, searchY, searchWidth, searchHeight, searchCornerRadius, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.04F), 0.7F));
      canvas.stroke(searchX, searchY, searchWidth, searchHeight, searchCornerRadius, 1.0F, Theme.mix(Theme.withAlpha(this.activeTheme.border, 0.8F), this.activeTheme.accent, searchFocusProgress));
      if (searchFocusProgress > 0.01F) {
         canvas.shadow(searchX, searchY, searchWidth, searchHeight, searchCornerRadius, 12.0F, Theme.withAlpha(this.activeTheme.accent, 0.25F * searchFocusProgress));
      }

      Icons.draw(canvas, "search", searchX + 16.0F, searchY + searchHeight / 2.0F, 14.0F, Theme.mix(this.activeTheme.muted, this.activeTheme.accent, searchFocusProgress));
      String searchText = this.search.text;
      canvas.save();
      canvas.scissor(searchX + 28.0F, searchY, searchWidth - 36.0F, searchHeight);
      if (searchText.isEmpty() && !searchFocused) {
         canvas.text("inter", 12.5F, searchX + 30.0F, searchY + searchHeight / 2.0F, 17, this.activeTheme.muted, "Search modules…");
      } else {
         canvas.text("inter", 12.5F, searchX + 30.0F, searchY + searchHeight / 2.0F, 17, this.activeTheme.text, searchText);
         if (searchFocused) {
            this.caret(canvas, "inter", 12.5F, searchX + 30.0F, searchY + searchHeight / 2.0F, this.search);
         }
      }

      canvas.restore();
      this.hit(searchX, searchY, searchWidth, searchHeight, () -> this.focus(this.search, null), null);
      float navigationY = searchY + searchHeight + 22.0F;
      ArrayList<String> navigationPages = new ArrayList<>();
      canvas.text("inter-sb", 9.5F, sidebarX + 22.0F, navigationY, 17, Theme.withAlpha(this.activeTheme.muted, 0.8F), "MODULES");
      navigationY += 12.0F;
      float navigationRowHeight = 34.0F;
      float selectedPageY = -1.0F;
      int navigationIndex = 0;
      LinkedHashMap<String, Float> navigationPageY = new LinkedHashMap<>();

      for (String categoryName : this.guiData.categories.keySet()) {
         navigationPageY.put(categoryName, navigationY);
         navigationY += navigationRowHeight + 2.0F;
         navigationPages.add(categoryName);
      }

      navigationY += 14.0F;
      canvas.text("inter-sb", 9.5F, sidebarX + 22.0F, navigationY, 17, Theme.withAlpha(this.activeTheme.muted, 0.8F), "CLIENT");
      navigationY += 12.0F;

      for (String specialPage : SPECIAL_PAGES) {
         navigationPageY.put(specialPage, navigationY);
         navigationY += navigationRowHeight + 2.0F;
         navigationPages.add(specialPage);
      }

      String selectedPage = this.search.text.isEmpty() ? this.currentPage : null;
      if (selectedPage != null && navigationPageY.containsKey(selectedPage)) {
         selectedPageY = (Float)navigationPageY.get(selectedPage);
      }

      float navigationCornerRadius = Math.min(10.0F, this.controlCornerRadius() + 1.0F);
      if (selectedPageY >= 0.0F) {
         float pillY = this.animation.spring("pillY", selectedPageY, 260.0F, 22.0F);
         float pillHeight = this.animation.spring("pillH", navigationRowHeight, 300.0F, 20.0F);
         float pillOpacity = this.animation.to("pillA", 1.0F, 10.0F);
         canvas.shadow(sidebarX + 12.0F, pillY, sidebarWidth - 24.0F, pillHeight, navigationCornerRadius, 18.0F, Theme.withAlpha(this.activeTheme.accent, 0.22F * pillOpacity));
         canvas.gradient(sidebarX + 12.0F, pillY, sidebarWidth - 24.0F, pillHeight, navigationCornerRadius, Theme.withAlpha(this.activeTheme.accent, 0.26F * pillOpacity), Theme.withAlpha(this.activeTheme.accent2, 0.08F * pillOpacity), true);
         canvas.stroke(sidebarX + 12.0F, pillY, sidebarWidth - 24.0F, pillHeight, navigationCornerRadius, 1.0F, Theme.withAlpha(this.activeTheme.accent, 0.35F * pillOpacity));
      } else {
         this.animation.to("pillA", 0.0F, 10.0F);
      }

      for (String navigationPage : navigationPages) {
         float navigationPageYPosition = (Float)navigationPageY.get(navigationPage);
         boolean pageSelected = navigationPage.equals(selectedPage);
         float pageAppearProgress = Anim.easeOutCubic((this.elapsedTimeSeconds * this.animationSpeed() - 0.03F * navigationIndex) / 0.35F);
         navigationIndex++;
         float pageHoverProgress = this.animation.to("navHover:" + navigationPage, !pageSelected && this.containsPoint(sidebarX + 12.0F, navigationPageYPosition, sidebarWidth - 24.0F, navigationRowHeight) ? 1.0F : 0.0F, 16.0F);
         if (pageHoverProgress > 0.01F) {
            canvas.rect(sidebarX + 12.0F, navigationPageYPosition, sidebarWidth - 24.0F, navigationRowHeight, navigationCornerRadius, Theme.withAlpha(this.activeTheme.text, 0.05F * pageHoverProgress));
         }

         float pageSlideOffset = (1.0F - pageAppearProgress) * -14.0F;
         canvas.save();
         canvas.alpha(pageAppearProgress);
         canvas.translate(pageSlideOffset, 0.0F);
         int pageTextColor = pageSelected ? this.activeTheme.text : Theme.mix(this.activeTheme.muted, this.activeTheme.text, pageHoverProgress * 0.7F);
         Icons.draw(canvas, navigationPage, sidebarX + 34.0F, navigationPageYPosition + navigationRowHeight / 2.0F, 16.0F, pageSelected ? this.activeTheme.accent : pageTextColor);
         canvas.text("inter-med", 13.0F, sidebarX + 52.0F, navigationPageYPosition + navigationRowHeight / 2.0F, 17, pageTextColor, navigationPage);
         canvas.restore();
         this.hit(sidebarX + 12.0F, navigationPageYPosition, sidebarWidth - 24.0F, navigationRowHeight, () -> this.switchPage(navigationPage), null);
      }
   }

   private String getStringSetting(String settingName, String defaultValue) {
      return str(this.getSettingValue("Click GUI", settingName), defaultValue);
   }

   private float getNumericSetting(String settingName, double defaultValue) {
      return (float)num(this.getSettingValue("Click GUI", settingName), defaultValue);
   }

   private boolean getBooleanSetting(String settingName, boolean defaultValue) {
      return bool(this.getSettingValue("Click GUI", settingName), defaultValue);
   }

   private float controlCornerRadius() {
      return this.getNumericSetting("Control Rounding", 9.0);
   }

   private float animationSpeed() {
      return (float)num(this.store.gui("Animation Speed"), 1.0);
   }

   private void switchPage(String pageName) {
      if (!this.search.text.isEmpty()) {
         this.search.set("");
      }

      if (!pageName.equals(this.currentPage)) {
         this.currentPage = pageName;
         lastSelectedPage = pageName;
         this.pageSwitchTime = this.elapsedTimeSeconds;
         this.popup = null;
         if (this.focused != this.search) {
            this.focused = null;
         }
      }
   }

   private void resetScroll() {
      this.scrollStates.computeIfAbsent(this.currentPageScrollKey(), ignoredScrollKey -> new float[3])[0] = 0.0F;
      this.pageSwitchTime = this.elapsedTimeSeconds - 1.0F;
   }

   private String currentPageScrollKey() {
      return this.search.text.isEmpty() ? this.currentPage : "§search";
   }

   private void drawContent(Canvas canvas) {
      float contentX = this.windowX + this.sidebarWidth;
      float contentY = this.windowY;
      float contentWidth = this.windowWidth - this.sidebarWidth;
      float contentHeight = this.windowHeight;
      String transitionStyle = this.getStringSetting("Page Transition", "Slide");
      float transitionTime = "None".equals(transitionStyle) ? 99.0F : (this.elapsedTimeSeconds - this.pageSwitchTime) * this.animationSpeed();
      float transitionProgress = Anim.easeOutCubic(transitionTime / 0.38F);
      boolean slideTransition = "Slide".equals(transitionStyle);
      this.pageSlideEnabled = slideTransition;
      boolean searching = !this.search.text.isEmpty();
      List<GuiData.Module> visibleModules = null;
      String pageTitle;
      String pageDescription;
      if (searching) {
         String searchQuery = this.search.text.toLowerCase(Locale.ROOT);
         visibleModules = new ArrayList<>();

         for (GuiData.Module module : this.guiData.modules.values()) {
            if (!module.name.toLowerCase(Locale.ROOT).contains(searchQuery) && !module.description.toLowerCase(Locale.ROOT).contains(searchQuery)) {
               for (GuiData.Setting setting : module.settings) {
                  if (setting.name.toLowerCase(Locale.ROOT).contains(searchQuery)) {
                     visibleModules.add(module);
                     break;
                  }
               }
            } else {
               visibleModules.add(module);
            }
         }

         pageTitle = "Search";
         pageDescription = visibleModules.size() + " result" + (visibleModules.size() == 1 ? "" : "s") + " for “" + this.search.text + "”";
      } else if (this.guiData.categories.containsKey(this.currentPage)) {
         visibleModules = this.guiData.categories.get(this.currentPage);
         pageTitle = this.currentPage;
         pageDescription = null;
      } else {
         pageTitle = this.currentPage;
         String specialPage = this.currentPage;

         pageDescription = switch (specialPage) {
            case "Themes" -> "Pick a look. Applies to both menus.";
            case "Profiles" -> "Save and switch whole setups.";
            case "Binds" -> "Save every keybind as a named set.";
            case "Servers" -> "Auto-apply a profile when you join a server.";
            default -> "Customise this menu.";
         };
      }

      boolean showPageTitle = this.getBooleanSetting("Page Title", true);
      float contentTop;
      if (showPageTitle) {
         canvas.save();
         canvas.alpha(transitionProgress);
         if (slideTransition) {
            canvas.translate((1.0F - transitionProgress) * 18.0F, 0.0F);
         }

         if (pageDescription == null) {
            canvas.text("inter-sb", 24.0F, contentX + 28.0F, contentY + 44.0F, 17, this.activeTheme.text, pageTitle);
            contentTop = contentY + 72.0F;
         } else {
            canvas.text("inter-sb", 24.0F, contentX + 28.0F, contentY + 38.0F, 17, this.activeTheme.text, pageTitle);
            canvas.text("inter", 12.0F, contentX + 28.0F, contentY + 62.0F, 17, this.activeTheme.muted, pageDescription);
            contentTop = contentY + 84.0F;
         }

         canvas.restore();
      } else {
         contentTop = contentY + 14.0F;
      }

      float listX = contentX + 14.0F;
      float listWidth = contentWidth - 28.0F;
      float viewportHeight = contentHeight - (contentTop - contentY) - 12.0F;
      float[] scrollState = this.scrollStates.computeIfAbsent(this.currentPageScrollKey(), ignoredScrollKey -> new float[3]);
      scrollState[1] = this.animation.to("scroll:" + this.currentPageScrollKey(), scrollState[0], 16.0F);
      float scrollOffset = scrollState[1];
      canvas.save();
      canvas.scissor(listX, contentTop, listWidth, viewportHeight);
      this.clip(listX, contentTop, listWidth, viewportHeight);
      float listY = contentTop + 6.0F - scrollOffset;
      float pageContentHeight;
      if (visibleModules != null) {
         pageContentHeight = this.drawModuleList(canvas, (List<GuiData.Module>)visibleModules, listX + 8.0F, listY, listWidth - 22.0F, transitionTime, searching) - listY;
      } else {
         String pageName = this.currentPage;

         pageContentHeight = switch (pageName) {
            case "Themes" -> this.drawThemes(canvas, listX + 8.0F, listY, listWidth - 22.0F, transitionTime);
            case "Profiles" -> this.drawProfiles(canvas, listX + 8.0F, listY, listWidth - 22.0F, transitionTime);
            case "Binds" -> this.drawBindSets(canvas, listX + 8.0F, listY, listWidth - 22.0F, transitionTime);
            case "Servers" -> this.drawServers(canvas, listX + 8.0F, listY, listWidth - 22.0F, transitionTime);
            default -> this.drawGuiPage(canvas, listX + 8.0F, listY, listWidth - 22.0F, transitionTime);
         } - listY;
      }

      this.noClip();
      canvas.restore();
      float scrollRange = Math.max(0.0F, pageContentHeight - viewportHeight + 16.0F);
      scrollState[2] = scrollRange;
      if (scrollState[0] > scrollRange) {
         scrollState[0] = scrollRange;
      }

      if (scrollRange > 1.0F) {
         float scrollbarHeight = Math.max(36.0F, viewportHeight * viewportHeight / (viewportHeight + scrollRange));
         float scrollbarY = contentTop + (viewportHeight - scrollbarHeight) * (scrollOffset / scrollRange);
         float scrollbarHoverProgress = this.animation.to("sbHover", this.containsPoint(listX + listWidth - 10.0F, contentTop, 10.0F, viewportHeight) ? 1.0F : 0.0F, 12.0F);
         canvas.rect(listX + listWidth - 6.0F - scrollbarHoverProgress * 1.5F, scrollbarY, 3.0F + scrollbarHoverProgress * 3.0F, scrollbarHeight, 3.0F, Theme.withAlpha(this.activeTheme.text, 0.18F + 0.2F * scrollbarHoverProgress));
      }
   }

   private float drawModuleList(Canvas canvas, List<GuiData.Module> modules, float x, float y, float width, float animationProgress, boolean showDescriptions) {
      boolean animateCards = this.getBooleanSetting("Show Descriptions", true);
      float cardSpacing = this.getNumericSetting("Card Spacing", 10.0);
      int moduleIndex = 0;

      for (GuiData.Module module : modules) {
         float cardProgress = Anim.easeOutCubic((animationProgress - 0.022F * Math.min(moduleIndex, 18)) / 0.34F);
         y = this.drawModuleCard(canvas, module, x, y, width, cardProgress, animateCards, showDescriptions) + cardSpacing;
         moduleIndex++;
      }

      if (modules.isEmpty()) {
         canvas.text("inter-med", 13.0F, x + width / 2.0F, y + 60.0F, 18, this.activeTheme.muted, "Nothing matches.");
         y += 120.0F;
      }

      return y + 10.0F;
   }

   private float drawModuleCard(Canvas canvas, GuiData.Module module, float cardX, float cardY, float cardWidth, float cardAnimationProgress, boolean showDescription, boolean showCategory) {
      String moduleName = module.name;
      boolean enabled = this.store.isEnabled(moduleName);
      float baseCardHeight = showDescription ? 58.0F : 46.0F;
      float expandProgress = this.animation.to("exp:" + moduleName, this.expanded.contains(moduleName) ? 1.0F : 0.0F, 11.0F);
      float measuredSettingsHeight = this.measured.getOrDefault(moduleName, 0.0F);
      float cardHeight = baseCardHeight + measuredSettingsHeight * Anim.ease(expandProgress);
      float enabledProgress = this.animation.to("en:" + moduleName, enabled ? 1.0F : 0.0F, 12.0F);
      boolean cardVisible = cardY + cardHeight > this.clipY - 4.0F && cardY < this.clipY + this.clipHeight + 4.0F;
      float renderedCardY = cardY + (this.pageSlideEnabled ? (1.0F - cardAnimationProgress) * 16.0F : 0.0F);
      if (cardVisible) {
         float cardHoverProgress = this.animation.to("cardHover:" + moduleName, this.containsPoint(cardX, renderedCardY, cardWidth, baseCardHeight) && this.popup == null ? 1.0F : 0.0F, 14.0F);
         float cardCornerRadius = this.getNumericSetting("Card Rounding", 14.0);
         float cardOpacity = this.getNumericSetting("Card Opacity", 0.62);
         String cardStyle = this.getStringSetting("Card Style", "Filled");
         String enabledStyle = this.getStringSetting("Enabled Style", "Glow");
         boolean hoverLiftEnabled = this.getBooleanSetting("Hover Lift", true);
         float hoverLiftOffset = hoverLiftEnabled ? -1.5F * cardHoverProgress : 0.0F;
         renderedCardY += hoverLiftOffset;
         canvas.save();
         canvas.alpha(cardAnimationProgress);
         if (hoverLiftEnabled && cardHoverProgress > 0.01F && !"Flat".equals(cardStyle)) {
            canvas.shadow(cardX, renderedCardY + 3.0F, cardWidth, cardHeight, cardCornerRadius, 16.0F, Theme.withAlpha(-16777216, 0.22F * cardHoverProgress));
         }

         if ("Glow".equals(enabledStyle) && enabledProgress > 0.01F) {
            canvas.shadow(cardX, renderedCardY, cardWidth, cardHeight, cardCornerRadius, 18.0F, Theme.withAlpha(this.activeTheme.accent, 0.14F * enabledProgress));
         }

         int cardSurfaceColor = Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.035F + 0.025F * cardHoverProgress);
         switch (cardStyle) {
            case "Outline":
               if (cardHoverProgress > 0.01F) {
                  canvas.rect(cardX, renderedCardY, cardWidth, cardHeight, cardCornerRadius, Theme.withAlpha(this.activeTheme.text, 0.035F * cardHoverProgress));
               }
               break;
            case "Flat":
               canvas.rect(cardX, renderedCardY, cardWidth, cardHeight, cardCornerRadius, Theme.withAlpha(cardSurfaceColor, cardOpacity * 0.75F));
               break;
            default:
               canvas.rect(cardX, renderedCardY, cardWidth, cardHeight, cardCornerRadius, Theme.withAlpha(cardSurfaceColor, cardOpacity));
         }

         if (enabledProgress > 0.01F && ("Glow".equals(enabledStyle) || "Tint".equals(enabledStyle))) {
            canvas.gradient(
               cardX,
               renderedCardY,
               cardWidth * 0.7F,
               cardHeight,
               cardCornerRadius,
               Theme.withAlpha(this.activeTheme.accent, ("Tint".equals(enabledStyle) ? 0.22F : 0.15F) * enabledProgress),
               Theme.withAlpha(this.activeTheme.accent, 0.0F),
               true
            );
         }

         if (!"Flat".equals(cardStyle)) {
            float enabledOutlineProgress = !"None".equals(enabledStyle) && !"Text".equals(enabledStyle) ? enabledProgress * 0.8F : 0.0F;
            canvas.stroke(
               cardX,
               renderedCardY,
               cardWidth,
               cardHeight,
               cardCornerRadius,
               1.0F,
               Theme.mix(Theme.withAlpha(this.activeTheme.border, ("Outline".equals(cardStyle) ? 0.85F : 0.55F) + 0.25F * cardHoverProgress), Theme.withAlpha(this.activeTheme.accent, 0.55F), enabledOutlineProgress)
            );
         }

         if (this.getBooleanSetting("Ripple", true)) {
            canvas.save();
            canvas.scissor(cardX, renderedCardY, cardWidth, cardHeight);

            for (ClickGui.Ripple ripple : this.ripples) {
               if (ripple.moduleName().equals(moduleName)) {
                  float rippleProgress = (this.elapsedTimeSeconds - ripple.startTimeSeconds()) / 0.65F;
                  if (!(rippleProgress > 1.0F)) {
                     canvas.circle(
                        ripple.x(), ripple.y() + (renderedCardY - cardY), 20.0F + Anim.easeOutCubic(rippleProgress) * cardWidth * 0.9F, Theme.withAlpha(this.activeTheme.accent, 0.22F * (1.0F - rippleProgress))
                     );
                  }
               }
            }

            canvas.restore();
         }

         float titleX = cardX + 20.0F;
         int moduleTextColor = "Text".equals(enabledStyle) ? Theme.mix(this.activeTheme.text, this.activeTheme.accent, enabledProgress) : this.activeTheme.text;
         canvas.text("inter-sb", 14.5F, titleX, renderedCardY + (showDescription ? 22.0F : baseCardHeight / 2.0F), 17, moduleTextColor, moduleName);
         if (showCategory) {
            float titleWidth = canvas.textWidth("inter-sb", 14.5F, moduleName);
            String categoryName = module.category;
            float categoryTagWidth = canvas.textWidth("inter-med", 9.5F, categoryName) + 12.0F;
            canvas.rect(titleX + titleWidth + 8.0F, renderedCardY + (showDescription ? 22.0F : baseCardHeight / 2.0F) - 8.0F, categoryTagWidth, 16.0F, 8.0F, Theme.withAlpha(this.activeTheme.accent, 0.14F));
            canvas.text("inter-med", 9.5F, titleX + titleWidth + 8.0F + categoryTagWidth / 2.0F, renderedCardY + (showDescription ? 22.0F : baseCardHeight / 2.0F), 18, this.activeTheme.accent, categoryName);
         }

         float rippleCardYOffset = renderedCardY - cardY;
         this.hit(cardX, renderedCardY, cardWidth, baseCardHeight, () -> {
            this.ripples.add(new ClickGui.Ripple(moduleName, this.mouseWindowX, this.mouseWindowY - rippleCardYOffset, this.elapsedTimeSeconds));
            this.toggleModule(module);
         }, () -> this.toggleExpand(moduleName));
         float switchX = cardX + cardWidth - 20.0F - 42.0F;
         float switchY = renderedCardY + baseCardHeight / 2.0F - 12.0F;
         this.drawSwitch(canvas, "msw:" + moduleName, switchX, switchY, 42.0F, 24.0F, enabled);
         this.hit(switchX - 4.0F, switchY - 4.0F, 50.0F, 32.0F, () -> this.toggleModule(module), null);
         String currentBind = this.store.bind(moduleName);
         boolean listeningForBind = moduleName.equals(this.listenModule) && this.listenSetting == null;
         String bindLabel = listeningForBind ? "Press a key…" : (currentBind != null && !currentBind.isEmpty() && !"null".equals(currentBind) ? currentBind : "Bind");
         boolean holdMode = "hold".equals(this.store.bindMode(moduleName));
         float bindChipWidth = canvas.textWidth("inter-med", 11.0F, bindLabel) + 18.0F + (holdMode && !listeningForBind ? 34 : 0);
         float bindChipX = switchX - 12.0F - bindChipWidth;
         float bindChipY = renderedCardY + baseCardHeight / 2.0F - 12.0F;
         float listeningPulse = listeningForBind ? 0.5F + 0.5F * (float)Math.sin(this.elapsedTimeSeconds * 8.0F) : 0.0F;
         float bindHoverProgress = this.animation.to("chipHover:" + moduleName, this.containsPoint(bindChipX, bindChipY, bindChipWidth, 24.0F) ? 1.0F : 0.0F, 16.0F);
         canvas.rect(bindChipX, bindChipY, bindChipWidth, 24.0F, this.controlCornerRadius() - 1.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.accent, listeningForBind ? 0.25F : 0.05F + 0.07F * bindHoverProgress), 0.8F));
         canvas.stroke(bindChipX, bindChipY, bindChipWidth, 24.0F, this.controlCornerRadius() - 1.0F, 1.0F, listeningForBind ? Theme.withAlpha(this.activeTheme.accent, 0.5F + 0.5F * listeningPulse) : Theme.withAlpha(this.activeTheme.border, 0.8F));
         boolean bindMissing = currentBind == null || currentBind.isEmpty() || "null".equals(currentBind);
         canvas.text("inter-med", 11.0F, bindChipX + 9.0F, bindChipY + 12.0F, 17, listeningForBind ? this.activeTheme.accent : (bindMissing ? this.activeTheme.muted : this.activeTheme.text), bindLabel);
         if (holdMode && !listeningForBind) {
            float holdBadgeX = bindChipX + bindChipWidth - 38.0F;
            canvas.rect(holdBadgeX, bindChipY + 5.0F, 30.0F, 14.0F, 7.0F, Theme.withAlpha(this.activeTheme.accent, 0.2F));
            canvas.text("inter-sb", 8.0F, holdBadgeX + 15.0F, bindChipY + 12.0F, 18, this.activeTheme.accent, "HOLD");
         }

         this.hit(bindChipX, bindChipY, bindChipWidth, 24.0F, () -> {
            this.listenModule = moduleName;
            this.listenSetting = null;
         }, () -> {
            this.store.setBind(moduleName, this.store.bind(moduleName), holdMode ? "toggle" : "hold");
            this.toast(moduleName + ": " + (holdMode ? "toggle" : "hold") + " mode");
         });
         float settingsToggleX = bindChipX - 16.0F;
         if (!module.settings.isEmpty()) {
            float expandIconX = bindChipX - 22.0F;
            float expandAnimation = Anim.ease(expandProgress);
            canvas.save();
            canvas.translate(expandIconX, renderedCardY + baseCardHeight / 2.0F);
            Icons.draw(canvas, expandAnimation > 0.5F ? "down" : "chevron", 0.0F, 0.0F, 16.0F, Theme.mix(this.activeTheme.muted, this.activeTheme.accent, expandAnimation));
            canvas.restore();
            this.hit(expandIconX - 12.0F, renderedCardY + baseCardHeight / 2.0F - 12.0F, 24.0F, 24.0F, () -> this.toggleExpand(moduleName), null);
            settingsToggleX = expandIconX - 18.0F;
         }

         if (showDescription) {
            String descriptionText = this.ellipsize(canvas, "inter", 11.5F, module.description, settingsToggleX - titleX);
            canvas.text("inter", 11.5F, titleX, renderedCardY + 40.0F, 17, this.activeTheme.muted, descriptionText);
            if (!descriptionText.equals(module.description) && this.containsPoint(titleX, renderedCardY + 31.0F, settingsToggleX - titleX, 18.0F)) {
               this.hoverTip(moduleName, module.description);
            }
         }

         if (expandProgress > 0.002F || measuredSettingsHeight == 0.0F) {
            float settingsY = renderedCardY + baseCardHeight;
            canvas.save();
            float expandedSettingsHeight = measuredSettingsHeight * Anim.ease(expandProgress);
            canvas.scissor(cardX, settingsY, cardWidth, Math.max(0.0F, expandedSettingsHeight));
            float previousClipY = this.clipY;
            float previousClipHeight = this.clipHeight;
            float previousClipX = this.clipX;
            float previousClipWidth = this.clipWidth;
            this.intersectClip(cardX, settingsY, cardWidth, expandedSettingsHeight);
            canvas.alpha(Anim.ease(Math.min(1.0F, expandProgress * 1.4F)));
            canvas.line(cardX + 16.0F, settingsY, cardX + cardWidth - 16.0F, settingsY, 1.0F, Theme.withAlpha(this.activeTheme.border, 0.5F));
            float settingsBottom = this.drawSettings(canvas, moduleName, module.settings, cardX + 20.0F, settingsY + 8.0F, cardWidth - 40.0F);
            float resetButtonY = settingsBottom + 2.0F;
            float resetButtonWidth = 76.0F;
            float resetHoverProgress = this.animation.to("resetHover:" + moduleName, this.containsPoint(cardX + cardWidth - 20.0F - resetButtonWidth, resetButtonY, resetButtonWidth, 24.0F) ? 1.0F : 0.0F, 14.0F);
            canvas.rect(cardX + cardWidth - 20.0F - resetButtonWidth, resetButtonY, resetButtonWidth, 24.0F, this.controlCornerRadius() - 1.0F, Theme.withAlpha(this.activeTheme.text, 0.04F + 0.05F * resetHoverProgress));
            Icons.draw(canvas, "reset", cardX + cardWidth - 20.0F - resetButtonWidth + 16.0F, resetButtonY + 12.0F, 12.0F, Theme.mix(this.activeTheme.muted, this.activeTheme.text, resetHoverProgress));
            canvas.text("inter-med", 11.0F, cardX + cardWidth - 20.0F - resetButtonWidth + 28.0F, resetButtonY + 12.0F, 17, Theme.mix(this.activeTheme.muted, this.activeTheme.text, resetHoverProgress), "Reset");
            this.hit(cardX + cardWidth - 20.0F - resetButtonWidth, resetButtonY, resetButtonWidth, 24.0F, () -> this.confirm("reset:" + moduleName, () -> {
               this.store.resetModule(moduleName);
               this.toast(moduleName + " reset to defaults");
            }), null);
            if ("reset:".concat(moduleName).equals(this.confirmationId) && this.elapsedTimeSeconds - this.confirmationTime < 2.5F) {
               canvas.text("inter-med", 11.0F, cardX + cardWidth - 28.0F - resetButtonWidth, resetButtonY + 12.0F, 20, this.activeTheme.accent, "Click again to reset");
            }

            this.clipX = previousClipX;
            this.clipY = previousClipY;
            this.clipWidth = previousClipWidth;
            this.clipHeight = previousClipHeight;
            this.measured.put(moduleName, settingsBottom - settingsY + 36.0F);
            canvas.restore();
         }

         canvas.restore();
      } else {
         this.hoverSinceReset(moduleName);
      }

      return cardY + cardHeight;
   }

   private void toggleModule(GuiData.Module module) {
      boolean enabled = !this.store.isEnabled(module.name);
      this.store.setEnabled(module.name, enabled);
   }

   private void toggleExpand(String moduleName) {
      if (!this.expanded.remove(moduleName)) {
         this.expanded.add(moduleName);
      }
   }

   float drawSettings(Canvas canvas, String moduleName, List<GuiData.Setting> settings, float x, float y, float width) {
      int rowIndex = 0;
      boolean sectionCollapsed = false;

      for (GuiData.Setting setting : settings) {
         if ("section".equals(setting.type)) {
            String sectionKey = moduleName + "/" + setting.name;
            sectionCollapsed = this.collapsedSections.contains(sectionKey);
            y = this.sectionHeader(canvas, moduleName, setting.name, x, y, width, sectionCollapsed, () -> {
               if (!this.collapsedSections.remove(sectionKey)) {
                  this.collapsedSections.add(sectionKey);
               }
            });
         } else if (!sectionCollapsed && this.visible(moduleName, setting)) {
            Map<String, List<String>> selectGroups = "select".equals(setting.type) ? setting.groups() : null;
            if (selectGroups == null) {
               String settingType = setting.type;
               switch (settingType) {
                  case "multiselect":
                     y = this.drawMulti(canvas, moduleName, setting, x, y, width, rowIndex++);
                     break;
                  case "blockpicker":
                  case "itempicker":
                     y = this.drawIdList(canvas, moduleName, setting, x, y, width, rowIndex++);
                     break;
                  default:
                     y = this.row(
                        canvas, moduleName, setting.name, x, y, width, rowIndex++, (controlX, controlY, controlWidth) -> this.control(canvas, moduleName, setting, controlX, controlY, controlWidth)
                     );
               }
            } else {
               String selectedValue = str(this.getSettingValue(moduleName, setting.name), String.valueOf(setting.defaultValue()));
               String selectedGroup = null;
               Iterator<Entry<String, List<String>>> groupIterator = selectGroups.entrySet().iterator();

               while (true) {
                  if (groupIterator.hasNext()) {
                     Entry<String, List<String>> groupEntry = groupIterator.next();
                     if (!groupEntry.getValue().contains(selectedValue)) {
                        continue;
                     }

                     selectedGroup = groupEntry.getKey();
                  }

                  if (selectedGroup == null) {
                     selectedGroup = selectGroups.keySet().iterator().next();
                  }

                  String selectedGroupName = selectedGroup;
                  y = this.row(canvas, moduleName, setting.name + " Type", x, y, width, rowIndex++, (controlWidth, controlHeight, controlIndex) -> {
                     this.dropdown(canvas, moduleName + "/" + setting.name + "/type", controlWidth, controlHeight, controlIndex, new ArrayList<>(selectGroups.keySet()), selectedGroupName, groupName -> {
                        List<String> groupOptions = selectGroups.get(groupName);
                        if (groupOptions != null && !groupOptions.contains(str(this.getSettingValue(moduleName, setting.name), "")) && !groupOptions.isEmpty()) {
                           this.setSettingValue(moduleName, setting.name, groupOptions.get(0));
                        }
                     });
                     return 28.0F;
                  });
                  List<String> groupOptions = selectGroups.getOrDefault(selectedGroup, List.of());
                  y = this.row(
                     canvas,
                     moduleName,
                     setting.name,
                     x,
                     y,
                     width,
                     rowIndex++,
                     (controlWidth, controlHeight, controlIndex) -> {
                        this.dropdown(
                           canvas,
                           moduleName + "/" + setting.name,
                           controlWidth,
                           controlHeight,
                           controlIndex,
                           groupOptions,
                           groupOptions.contains(selectedValue) ? selectedValue : (groupOptions.isEmpty() ? selectedValue : (String)groupOptions.get(0)),
                           selectedOption -> this.setSettingValue(moduleName, setting.name, selectedOption)
                        );
                        return 28.0F;
                     }
                  );
                  break;
               }
            }
         }
      }

      return y;
   }

   private float sectionHeader(Canvas canvas, String moduleName, String sectionName, float x, float y, float width, boolean collapsed, Runnable toggleSection) {
      float headerHeight = 26.0F;
      float hoverProgress = this.animation.to("secHover:" + moduleName + "/" + sectionName, this.containsPoint(x - 8.0F, y, width + 16.0F, headerHeight) && this.popup == null ? 1.0F : 0.0F, 16.0F);
      if (hoverProgress > 0.01F) {
         canvas.rect(x - 8.0F, y + 2.0F, width + 16.0F, headerHeight - 4.0F, 8.0F, Theme.withAlpha(this.activeTheme.text, 0.035F * hoverProgress));
      }

      canvas.save();
      canvas.translate(x + 8.0F, y + headerHeight / 2.0F);
      Icons.draw(canvas, collapsed ? "chevron" : "down", 0.0F, 0.0F, 13.0F, Theme.mix(this.activeTheme.muted, this.activeTheme.accent, 0.6F + 0.4F * hoverProgress));
      canvas.restore();
      canvas.text("inter-med", 11.0F, x + 22.0F, y + headerHeight / 2.0F, 17, Theme.mix(this.activeTheme.muted, this.activeTheme.text, 0.65F + 0.35F * hoverProgress), sectionName.toUpperCase());
      canvas.line(x - 8.0F, y + headerHeight - 1.0F, x + width + 8.0F, y + headerHeight - 1.0F, 1.0F, Theme.withAlpha(this.activeTheme.border, 0.5F));
      this.hit(x - 8.0F, y, width + 16.0F, headerHeight, toggleSection, null);
      return y + headerHeight;
   }

   private float row(Canvas canvas, String moduleName, String settingName, float x, float y, float width, int rowIndex, ClickGui.Ctl drawControl) {
      float rowHeight = 38.0F;
      float controlWidth = Math.min(270.0F, width * 0.5F);
      float hoverProgress = this.animation.to("rowHover:" + moduleName + "/" + settingName, this.containsPoint(x - 8.0F, y, width + 16.0F, rowHeight) && this.popup == null ? 1.0F : 0.0F, 16.0F);
      if (hoverProgress > 0.01F) {
         canvas.rect(x - 8.0F, y + 2.0F, width + 16.0F, rowHeight - 4.0F, 9.0F, Theme.withAlpha(this.activeTheme.text, 0.035F * hoverProgress));
      }

      String visibleLabel = this.ellipsize(canvas, "inter-med", 12.5F, settingName, width - controlWidth - 16.0F);
      canvas.text("inter-med", 12.5F, x, y + rowHeight / 2.0F, 17, Theme.withAlpha(this.activeTheme.text, 0.88F), visibleLabel);
      float controlHeight = drawControl.draw(x + width - controlWidth, y + rowHeight / 2.0F, controlWidth);
      return y + Math.max(rowHeight, controlHeight + 10.0F);
   }

   private float control(Canvas canvas, String moduleName, GuiData.Setting setting, float x, float centerY, float width) {
      String settingKey = moduleName + "/" + setting.name;
      String settingType = setting.type;
      switch (settingType) {
         case "check":
            boolean enabled = bool(this.getSettingValue(moduleName, setting.name), (Boolean)setting.defaultValue());
            float switchX = x + width - 38.0F;
            this.drawSwitch(canvas, "sw:" + settingKey, switchX, centerY - 11.0F, 38.0F, 22.0F, enabled);
            this.hit(switchX - 4.0F, centerY - 15.0F, 46.0F, 30.0F, () -> this.setSettingValue(moduleName, setting.name, !enabled), null);
            return 22.0F;
         case "range":
            this.slider(canvas, settingKey, moduleName, setting, x, centerY, width);
            return 22.0F;
         case "minmax":
            this.minmax(canvas, settingKey, moduleName, setting, x, centerY, width);
            return 22.0F;
         case "select":
            String selectedOption = str(this.getSettingValue(moduleName, setting.name), String.valueOf(setting.defaultValue()));
            this.dropdown(canvas, settingKey, x, centerY, width, setting.options(), selectedOption, option -> this.setSettingValue(moduleName, setting.name, option));
            return 28.0F;
         case "skinselect":
         case "capeselect":
            ArrayList<String> options = new ArrayList<>(List.of("none"));
            if ("skinselect".equals(setting.type)) {
               options.add("default");
               options.addAll(this.store.customSkins());
            } else {
               options.addAll(this.guiData.capes);
               options.addAll(this.store.customCapes());
            }

            String selectedCosmetic = str(this.getSettingValue(moduleName, setting.name), String.valueOf(setting.defaultValue()));
            this.dropdown(canvas, settingKey, x, centerY, width, options, selectedCosmetic, option -> this.setSettingValue(moduleName, setting.name, option));
            return 28.0F;
         case "color":
            this.colorSwatch(canvas, settingKey, moduleName, setting, x, centerY, width);
            return 24.0F;
         case "text":
            this.textInput(
               canvas,
               settingKey,
               x,
               centerY,
               width,
               str(this.getSettingValue(moduleName, setting.name), String.valueOf(setting.defaultValue())),
               setting.placeholder(),
               option -> this.setSettingValue(moduleName, setting.name, option)
            );
            return 28.0F;
         case "keybind":
            String currentKeybind = str(this.getSettingValue(moduleName, setting.name), String.valueOf(setting.defaultValue()));
            boolean listeningForKeybind = moduleName.equals(this.listenModule) && setting.name.equals(this.listenSetting);
            String keybindLabel = listeningForKeybind ? "Press a key…" : (!"NONE".equals(currentKeybind) && !currentKeybind.isEmpty() ? currentKeybind : "None");
            float keybindWidth = Math.max(90.0F, canvas.textWidth("inter-med", 11.5F, keybindLabel) + 24.0F);
            float keybindX = x + width - keybindWidth;
            float listeningPulse = listeningForKeybind ? 0.5F + 0.5F * (float)Math.sin(this.elapsedTimeSeconds * 8.0F) : 0.0F;
            canvas.rect(keybindX, centerY - 13.0F, keybindWidth, 26.0F, this.controlCornerRadius() - 1.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.accent, listeningForKeybind ? 0.25F : 0.06F), 0.85F));
            canvas.stroke(
               keybindX,
               centerY - 13.0F,
               keybindWidth,
               26.0F,
               this.controlCornerRadius() - 1.0F,
               1.0F,
               listeningForKeybind ? Theme.withAlpha(this.activeTheme.accent, 0.5F + 0.5F * listeningPulse) : Theme.withAlpha(this.activeTheme.border, 0.9F)
            );
            canvas.text("inter-med", 11.5F, keybindX + keybindWidth / 2.0F, centerY, 18, listeningForKeybind ? this.activeTheme.accent : this.activeTheme.text, keybindLabel);
            this.hit(keybindX, centerY - 13.0F, keybindWidth, 26.0F, () -> {
               this.listenModule = moduleName;
               this.listenSetting = setting.name;
            }, () -> this.setSettingValue(moduleName, setting.name, "NONE"));
            return 26.0F;
         default:
            canvas.text("inter", 11.0F, x + width, centerY, 20, this.activeTheme.muted, "Edit in the web GUI");
            return 20.0F;
      }
   }

   private void drawSwitch(Canvas canvas, String animationKey, float x, float y, float width, float height, boolean enabled) {
      float animatedProgress = this.animation.spring(animationKey, enabled ? 1.0F : 0.0F, 340.0F, 24.0F);
      float clampedProgress = Math.max(0.0F, Math.min(1.0F, animatedProgress));
      float hoverProgress = this.containsPoint(x, y, width, height) ? 1.0F : 0.0F;
      String switchStyle = this.getStringSetting("Switch Style", "Pill");
      int offColor = Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.12F), 0.9F);
      String style = switchStyle;
      switch (style) {
         case "Square":
            float squareCornerRadius = 4.0F;
            if (clampedProgress > 0.01F) {
               canvas.shadow(x, y, width, height, squareCornerRadius, 8.0F, Theme.withAlpha(this.activeTheme.accent, 0.3F * clampedProgress));
            }

            canvas.rect(x, y, width, height, squareCornerRadius, Theme.mix(offColor, this.activeTheme.accent, clampedProgress));
            float squareKnobSize = height - 6.0F;
            float squareKnobX = x + 3.0F + (width - 6.0F - squareKnobSize) * animatedProgress;
            canvas.shadow(squareKnobX, y + 3.0F, squareKnobSize, squareKnobSize, 3.0F, 5.0F, Theme.withAlpha(-16777216, 0.3F));
            canvas.rect(squareKnobX, y + 3.0F, squareKnobSize, squareKnobSize, 3.0F, -1);
            break;
         case "Minimal":
            float minimalTrackHeight = Math.max(4.0F, height * 0.38F);
            canvas.rect(x + 2.0F, y + (height - minimalTrackHeight) / 2.0F, width - 4.0F, minimalTrackHeight, minimalTrackHeight / 2.0F, Theme.mix(offColor, Theme.withAlpha(this.activeTheme.accent, 0.55F), clampedProgress));
            float minimalKnobRadius = height / 2.0F - 1.0F;
            float minimalKnobX = x + minimalKnobRadius + (width - 2.0F * minimalKnobRadius) * animatedProgress;
            canvas.shadow(minimalKnobX - minimalKnobRadius, y + 1.0F, 2.0F * minimalKnobRadius, 2.0F * minimalKnobRadius, minimalKnobRadius, 6.0F, Theme.withAlpha(-16777216, 0.3F));
            canvas.circle(minimalKnobX, y + height / 2.0F, minimalKnobRadius, Theme.mix(-1, this.activeTheme.accent, clampedProgress));
            canvas.circle(minimalKnobX, y + height / 2.0F, minimalKnobRadius * 0.42F * (1.0F + 0.15F * hoverProgress), Theme.mix(Theme.withAlpha(this.activeTheme.backgroundColor, 0.6F), -1, clampedProgress));
            break;
         default:
            int trackColor = Theme.mix(offColor, this.activeTheme.accent, clampedProgress);
            if (clampedProgress > 0.01F) {
               canvas.shadow(x, y, width, height, height / 2.0F, 10.0F, Theme.withAlpha(this.activeTheme.accent, 0.35F * clampedProgress));
            }

            canvas.rect(x, y, width, height, height / 2.0F, trackColor);
            if (clampedProgress > 0.01F) {
               canvas.gradient(x, y, width, height, height / 2.0F, Theme.withAlpha(this.activeTheme.accent2, 0.0F), Theme.withAlpha(this.activeTheme.accent2, 0.55F * clampedProgress), true);
            }

            float knobRadius = height / 2.0F - 3.0F;
            float knobX = x + 3.0F + knobRadius + (width - 6.0F - 2.0F * knobRadius) * animatedProgress;
            float knobScale = 1.0F + 0.18F * hoverProgress;
            canvas.shadow(knobX - knobRadius, y + 3.0F, 2.0F * knobRadius, 2.0F * knobRadius, knobRadius, 6.0F, Theme.withAlpha(-16777216, 0.35F));
            canvas.circle(knobX, y + height / 2.0F, knobRadius * (0.96F + 0.04F * knobScale), -1);
            if (clampedProgress > 0.5F) {
               Icons.draw(canvas, "check", knobX, y + height / 2.0F, knobRadius * 1.1F, Theme.withAlpha(this.activeTheme.accent, (clampedProgress - 0.5F) * 2.0F));
            }
      }
   }

   private void slider(Canvas canvas, String controlId, String moduleName, GuiData.Setting setting, float x, float centerY, float availableWidth) {
      double minimum = setting.num(0, 0.0);
      double maximum = setting.num(1, 1.0);
      double defaultValue = setting.num(2, minimum);
      double step = setting.num(3, 0.0);
      double value = num(this.getSettingValue(moduleName, setting.name), defaultValue);
      String sliderStyle = this.getStringSetting("Slider Style", "Pill");
      float valueBoxWidth = "Classic".equals(sliderStyle) ? 50.0F : 46.0F;
      float sliderX = x;
      float sliderWidth = availableWidth - valueBoxWidth - 12.0F;
      float targetProgress = (float)((value - minimum) / Math.max(1.0E-9, maximum - minimum));
      float animatedProgress = this.animation.to("sl:" + controlId, targetProgress, 22.0F);
      boolean dragging = this.valueDrag != null && controlId.equals(this.draggedControlId);
      float hoverProgress = this.animation.to("slh:" + controlId, !this.containsPoint(x - 6.0F, centerY - 12.0F, sliderWidth + 12.0F, 24.0F) && !dragging ? 0.0F : 1.0F, 16.0F);
      String formattedValue = fmt(value, step);
      int stepCount = step > 0.0 ? (int)Math.round((maximum - minimum) / step) : 0;
      switch (sliderStyle) {
         case "Minimal":
            float minimalTrackHeight = 3.0F + hoverProgress;
            canvas.rect(x, centerY - minimalTrackHeight / 2.0F, sliderWidth, minimalTrackHeight, minimalTrackHeight / 2.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.16F), 0.9F));
            canvas.rect(x, centerY - minimalTrackHeight / 2.0F, Math.max(minimalTrackHeight, sliderWidth * animatedProgress), minimalTrackHeight, minimalTrackHeight / 2.0F, this.activeTheme.accent);
            float minimalThumbX = x + sliderWidth * animatedProgress;
            float minimalThumbRadius = 5.0F + 1.5F * hoverProgress;
            canvas.circle(minimalThumbX, centerY, minimalThumbRadius, this.activeTheme.backgroundColor | 0xFF000000);
            canvas.ring(minimalThumbX, centerY, minimalThumbRadius, 2.0F, this.activeTheme.accent);
            break;
         case "Classic":
            canvas.rect(x, centerY - 3.0F, sliderWidth, 6.0F, 3.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.14F), 0.9F));
            canvas.gradient(x, centerY - 3.0F, Math.max(6.0F, sliderWidth * animatedProgress), 6.0F, 3.0F, this.activeTheme.accent2, this.activeTheme.accent, true);
            if (hoverProgress > 0.01F || dragging) {
               canvas.shadow(x, centerY - 3.0F, sliderWidth * animatedProgress, 6.0F, 3.0F, 10.0F, Theme.withAlpha(this.activeTheme.accent, 0.4F * hoverProgress));
            }

            float classicThumbX = x + sliderWidth * animatedProgress;
            float classicThumbRadius = 7.0F + 2.0F * hoverProgress;
            canvas.glow(classicThumbX, centerY, classicThumbRadius * 2.4F, Theme.withAlpha(this.activeTheme.accent, 0.35F * hoverProgress));
            canvas.circle(classicThumbX, centerY, classicThumbRadius, -1);
            canvas.ring(classicThumbX, centerY, classicThumbRadius - 1.0F, 2.0F, this.activeTheme.accent);
            break;
         default:
            float trackHeight = 10.0F + 2.0F * hoverProgress;
            float trackRadius = trackHeight / 2.0F;
            float trackY = centerY - trackHeight / 2.0F;
            canvas.rect(x, trackY, sliderWidth, trackHeight, trackRadius, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.1F), 0.92F));
            canvas.stroke(x, trackY, sliderWidth, trackHeight, trackRadius, 1.0F, Theme.withAlpha(this.activeTheme.border, 0.5F));
            float fillWidth = Math.max(trackHeight, sliderWidth * animatedProgress);
            if (hoverProgress > 0.01F) {
               canvas.shadow(x, trackY, fillWidth, trackHeight, trackRadius, 10.0F, Theme.withAlpha(this.activeTheme.accent, 0.35F * hoverProgress));
            }

            canvas.gradient(x, trackY, fillWidth, trackHeight, trackRadius, this.activeTheme.accent2, this.activeTheme.accent, true);
            canvas.gradient(x, trackY, fillWidth, trackHeight / 2.0F, trackRadius, Theme.withAlpha(-1, 0.22F), Theme.withAlpha(-1, 0.0F), false);
            if (stepCount > 1 && stepCount <= 12) {
               for (int stepIndex = 1; stepIndex < stepCount; stepIndex++) {
                  float stepX = sliderX + sliderWidth * stepIndex / stepCount;
                  boolean stepFilled = stepX < sliderX + fillWidth - trackRadius;
                  canvas.circle(stepX, centerY, 1.2F, stepFilled ? Theme.withAlpha(-1, 0.45F) : Theme.withAlpha(this.activeTheme.text, 0.22F));
               }
            }

            float thumbX = sliderX + fillWidth - trackRadius;
            canvas.circle(thumbX, centerY, trackRadius - 2.5F, -1);
            if (hoverProgress > 0.02F) {
               float valueBadgeWidth = canvas.textWidth("inter-sb", 10.5F, formattedValue) + 14.0F;
               float valueBadgeHeight = 18.0F;
               float valueBadgeY = trackY - 6.0F - valueBadgeHeight - 3.0F * hoverProgress;
               float valueBadgeX = Math.max(sliderX - 4.0F, Math.min(sliderX + sliderWidth - valueBadgeWidth + 4.0F, thumbX - valueBadgeWidth / 2.0F));
               canvas.save();
               canvas.alpha(hoverProgress);
               canvas.shadow(valueBadgeX, valueBadgeY + 2.0F, valueBadgeWidth, valueBadgeHeight, 9.0F, 8.0F, Theme.withAlpha(-16777216, 0.35F));
               canvas.rect(valueBadgeX, valueBadgeY, valueBadgeWidth, valueBadgeHeight, 9.0F, this.activeTheme.accent);
               canvas.text("inter-sb", 10.5F, valueBadgeX + valueBadgeWidth / 2.0F, valueBadgeY + valueBadgeHeight / 2.0F, 18, Theme.onColor(this.activeTheme.accent), formattedValue);
               canvas.restore();
            }
      }

      float valueBoxX = x + availableWidth - valueBoxWidth;
      boolean textFieldFocused = this.focused != null && controlId.equals(this.focusedControlId);
      if (!"Classic".equals(sliderStyle) && !textFieldFocused) {
         float valueHoverProgress = this.animation.to("slv:" + controlId, this.containsPoint(valueBoxX, centerY - 11.0F, valueBoxWidth, 22.0F) ? 1.0F : 0.0F, 16.0F);
         canvas.text("inter-sb", 11.5F, valueBoxX + valueBoxWidth, centerY, 20, Theme.mix(Theme.withAlpha(this.activeTheme.text, 0.85F), this.activeTheme.accent, Math.max(valueHoverProgress, hoverProgress * 0.6F)), formattedValue);
      } else {
         canvas.rect(valueBoxX, centerY - 11.0F, valueBoxWidth, 22.0F, Math.max(0.0F, this.controlCornerRadius() - 2.0F), Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.06F), 0.85F));
         canvas.stroke(valueBoxX, centerY - 11.0F, valueBoxWidth, 22.0F, Math.max(0.0F, this.controlCornerRadius() - 2.0F), 1.0F, textFieldFocused ? this.activeTheme.accent : Theme.withAlpha(this.activeTheme.border, 0.8F));
         canvas.text("inter-med", 11.0F, valueBoxX + valueBoxWidth / 2.0F, centerY, 18, this.activeTheme.text, textFieldFocused ? this.focused.text : formattedValue);
      }

      this.hit(valueBoxX, centerY - 11.0F, valueBoxWidth, 22.0F, () -> {
         TextField valueField = new TextField(12);
         valueField.set(formattedValue);
         valueField.allSelected = true;
         this.focusedControlId = controlId;
         this.focus(valueField, () -> {
            try {
               double enteredValue = Double.parseDouble(valueField.text.trim());
               this.setSettingValue(moduleName, setting.name, snap(Math.max(minimum, Math.min(maximum, enteredValue)), step, minimum));
            } catch (NumberFormatException normalizedValue) {
            }
         });
      }, null);
      Consumer<Float> updateFromMouse = valueField -> {
         double normalizedValue = Math.max(0.0F, Math.min(1.0F, (valueField - sliderX) / sliderWidth));
         this.setSettingValue(moduleName, setting.name, snap(minimum + normalizedValue * (maximum - minimum), step, minimum));
      };
      this.hit(sliderX - 8.0F, centerY - 12.0F, sliderWidth + 16.0F, 24.0F, () -> {
         this.draggedControlId = controlId;
         this.valueDrag = updateFromMouse;
         updateFromMouse.accept(this.mouseWindowX);
      }, null);
   }

   private void minmax(Canvas canvas, String controlId, String moduleName, GuiData.Setting setting, float x, float centerY, float availableWidth) {
      double minimum = setting.num(0, 0.0);
      double maximum = setting.num(1, 1.0);
      double step = setting.num(4, 0.0);
      double lowerValue = num(this.getSettingValue(moduleName, setting.name + "_lo"), setting.num(2, minimum));
      double upperValue = num(this.getSettingValue(moduleName, setting.name + "_hi"), setting.num(3, maximum));
      float valueBoxWidth = 74.0F;
      float trackX = x;
      float trackWidth = availableWidth - valueBoxWidth - 10.0F;
      float lowerProgress = (float)((lowerValue - minimum) / Math.max(1.0E-9, maximum - minimum));
      float upperProgress = (float)((upperValue - minimum) / Math.max(1.0E-9, maximum - minimum));
      float animatedLowerProgress = this.animation.to("mmA:" + controlId, lowerProgress, 22.0F);
      float animatedUpperProgress = this.animation.to("mmB:" + controlId, upperProgress, 22.0F);
      if ("Classic".equals(this.getStringSetting("Slider Style", "Pill"))) {
         canvas.rect(x, centerY - 3.0F, trackWidth, 6.0F, 3.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.14F), 0.9F));
         canvas.gradient(x + trackWidth * animatedLowerProgress, centerY - 3.0F, Math.max(4.0F, trackWidth * (animatedUpperProgress - animatedLowerProgress)), 6.0F, 3.0F, this.activeTheme.accent2, this.activeTheme.accent, true);

         for (float endpointProgress : new float[]{animatedLowerProgress, animatedUpperProgress}) {
            float endpointX = trackX + trackWidth * endpointProgress;
            canvas.circle(endpointX, centerY, 7.0F, -1);
            canvas.ring(endpointX, centerY, 6.0F, 2.0F, this.activeTheme.accent);
         }
      } else {
         boolean minimalStyle = "Minimal".equals(this.getStringSetting("Slider Style", "Pill"));
         float trackHeight = minimalStyle ? 3.0F : 10.0F;
         float trackRadius = trackHeight / 2.0F;
         canvas.rect(x, centerY - trackRadius, trackWidth, trackHeight, trackRadius, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, minimalStyle ? 0.16F : 0.1F), 0.92F));
         float lowerHandleX = x + trackWidth * animatedLowerProgress;
         float upperHandleX = x + trackWidth * animatedUpperProgress;
         if (minimalStyle) {
            canvas.rect(lowerHandleX, centerY - trackRadius, Math.max(trackHeight, upperHandleX - lowerHandleX), trackHeight, trackRadius, this.activeTheme.accent);
         } else {
            canvas.gradient(lowerHandleX - trackRadius, centerY - trackRadius, Math.max(trackHeight, upperHandleX - lowerHandleX + trackHeight), trackHeight, trackRadius, this.activeTheme.accent2, this.activeTheme.accent, true);
            canvas.gradient(lowerHandleX - trackRadius, centerY - trackRadius, Math.max(trackHeight, upperHandleX - lowerHandleX + trackHeight), trackRadius, trackRadius, Theme.withAlpha(-1, 0.22F), Theme.withAlpha(-1, 0.0F), false);
         }

         for (float handleX : new float[]{lowerHandleX, upperHandleX}) {
            if (minimalStyle) {
               canvas.circle(handleX, centerY, 5.0F, this.activeTheme.backgroundColor | 0xFF000000);
               canvas.ring(handleX, centerY, 5.0F, 2.0F, this.activeTheme.accent);
            } else {
               canvas.circle(handleX, centerY, trackRadius - 2.5F, -1);
            }
         }
      }

      canvas.text("inter-med", 11.0F, x + availableWidth, centerY, 20, this.activeTheme.text, fmt(lowerValue, step) + " – " + fmt(upperValue, step));
      this.hit(trackX - 8.0F, centerY - 12.0F, trackWidth + 16.0F, 24.0F, () -> {
         double mouseProgress = Math.max(0.0F, Math.min(1.0F, (this.mouseWindowX - trackX) / trackWidth));
         boolean dragLowerHandle = Math.abs(mouseProgress - lowerProgress) <= Math.abs(mouseProgress - upperProgress);
         this.draggedControlId = controlId;
         this.valueDrag = mouseX -> {
            double draggedMouseProgress = Math.max(0.0F, Math.min(1.0F, (mouseX - trackX) / trackWidth));
            double selectedValue = snap(minimum + draggedMouseProgress * (maximum - minimum), step, minimum);
            double previousLowerValue = num(this.getSettingValue(moduleName, setting.name + "_lo"), setting.num(2, minimum));
            double previousUpperValue = num(this.getSettingValue(moduleName, setting.name + "_hi"), setting.num(3, maximum));
            if (dragLowerHandle) {
               this.setSettingValue(moduleName, setting.name + "_lo", Math.min(selectedValue, previousUpperValue));
            } else {
               this.setSettingValue(moduleName, setting.name + "_hi", Math.max(selectedValue, previousLowerValue));
            }
         };
         this.valueDrag.accept(this.mouseWindowX);
      }, null);
   }

   private void dropdown(Canvas canvas, String controlId, float x, float centerY, float width, List<String> options, String selectedValue, Consumer<String> onSelect) {
      float buttonHeight = 28.0F;
      float buttonY = centerY - buttonHeight / 2.0F;
      boolean popupOpen = this.popup != null && !this.popup.color && controlId.equals(this.popup.id);
      float hoverProgress = this.animation.to("ddh:" + controlId, !this.containsPoint(x, buttonY, width, buttonHeight) && !popupOpen ? 0.0F : 1.0F, 16.0F);
      canvas.rect(x, buttonY, width, buttonHeight, this.controlCornerRadius(), Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.05F + 0.04F * hoverProgress), 0.85F));
      canvas.stroke(
         x, buttonY, width, buttonHeight, this.controlCornerRadius(), 1.0F, popupOpen ? this.activeTheme.accent : Theme.mix(Theme.withAlpha(this.activeTheme.border, 0.9F), Theme.withAlpha(this.activeTheme.accent, 0.6F), hoverProgress)
      );
      canvas.text("inter-med", 12.0F, x + 12.0F, centerY, 17, this.activeTheme.text, this.ellipsize(canvas, "inter-med", 12.0F, display(selectedValue), width - 36.0F));
      float arrowProgress = this.animation.to("ddr:" + controlId, popupOpen ? 1.0F : 0.0F, 14.0F);
      canvas.save();
      canvas.translate(x + width - 16.0F, centerY);
      Icons.draw(canvas, arrowProgress > 0.5F ? "down" : "down", 0.0F, (arrowProgress - 0.5F) * -2.0F, 12.0F, Theme.mix(this.activeTheme.muted, this.activeTheme.accent, arrowProgress));
      canvas.restore();
      this.hit(x, buttonY, width, buttonHeight, () -> {
         if (popupOpen) {
            this.popup = null;
         } else {
            ClickGui.Pop popup = new Pop(controlId, false);
            popup.options = options;
            popup.current = selectedValue;
            popup.selectionCallback = onSelect;
            popup.width = Math.max(width, 170.0F);
            popup.x = x + width - popup.width;
            float popupHeight = Math.min(options.size(), 9) * 28 + 10 + (options.size() > 9 ? 36 : 0);
            popup.height = popupHeight;
            float popupY = this.windowY + this.windowHeight - (buttonY + buttonHeight + 6.0F);
            popup.y = !(popupY > popupHeight) && !(buttonY - this.windowY < popupHeight) ? buttonY - 6.0F - popupHeight : buttonY + buttonHeight + 6.0F;
            int selectedIndex = options.indexOf(selectedValue);
            if (selectedIndex > 4 && options.size() > 9) {
               popup.scrollTarget = (selectedIndex - 4) * 28;
               popup.scrollY = popup.scrollTarget;
            }

            this.popup = popup;
            if (options.size() > 9) {
               this.focus(popup.filter, null);
            }
         }
      }, null);
   }

   private void colorSwatch(Canvas canvas, String controlId, String moduleName, GuiData.Setting setting, float x, float centerY, float width) {
      String colorValue = str(this.getSettingValue(moduleName, setting.name), String.valueOf(setting.defaultValue()));
      int color = this.resolveColor(colorValue);
      float swatchWidth = 44.0F;
      float swatchX = x + width - swatchWidth;
      boolean popupOpen = this.popup != null && this.popup.color && controlId.equals(this.popup.id);
      canvas.shadow(swatchX, centerY - 11.0F, swatchWidth, 22.0F, 7.0F, 8.0F, Theme.withAlpha(color | 0xFF000000, 0.45F));
      canvas.rect(swatchX, centerY - 11.0F, swatchWidth, 22.0F, 7.0F, 0xFF000000 | color);
      canvas.stroke(swatchX, centerY - 11.0F, swatchWidth, 22.0F, 7.0F, 1.2F, popupOpen ? -1 : Theme.withAlpha(-1, 0.25F));
      String colorLabel = "theme".equals(colorValue) ? "Theme accent" : ("theme2".equals(colorValue) ? "Theme accent 2" : colorValue.toUpperCase(Locale.ROOT));
      canvas.text("inter-med", 11.0F, swatchX - 10.0F, centerY, 20, this.activeTheme.muted, colorLabel);
      this.hit(swatchX, centerY - 11.0F, swatchWidth, 22.0F, () -> {
         if (popupOpen) {
            this.popup = null;
         } else {
            ClickGui.Pop popup = new Pop(controlId, true);
            popup.module = moduleName;
            popup.settingName = setting.name;
            popup.width = 236.0F;
            popup.height = 282.0F;
            popup.x = swatchX + swatchWidth - popup.width;
            popup.y = centerY + 16.0F + popup.height < this.windowY + this.windowHeight - 8.0F ? centerY + 16.0F : centerY - 16.0F - popup.height;
            popup.hsv = Theme.rgbToHsv(color);
            popup.filter.set(Theme.toHex(color));
            this.popup = popup;
         }
      }, null);
   }

   private void textInput(Canvas canvas, String controlId, float x, float centerY, float width, String value, String placeholder, Consumer<String> onChange) {
      float fieldHeight = 28.0F;
      float fieldY = centerY - fieldHeight / 2.0F;
      boolean focused = this.focused != null && controlId.equals(this.focusedControlId);
      float focusProgress = this.animation.to("tf:" + controlId, focused ? 1.0F : 0.0F, 14.0F);
      canvas.rect(x, fieldY, width, fieldHeight, this.controlCornerRadius(), Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.05F), 0.85F));
      canvas.stroke(x, fieldY, width, fieldHeight, this.controlCornerRadius(), 1.0F, Theme.mix(Theme.withAlpha(this.activeTheme.border, 0.9F), this.activeTheme.accent, focusProgress));
      if (focusProgress > 0.01F) {
         canvas.shadow(x, fieldY, width, fieldHeight, this.controlCornerRadius(), 10.0F, Theme.withAlpha(this.activeTheme.accent, 0.25F * focusProgress));
      }

      canvas.save();
      canvas.scissor(x + 8.0F, fieldY, width - 16.0F, fieldHeight);
      String displayText = focused ? this.focused.text : value;
      if (displayText.isEmpty() && !focused) {
         canvas.text("inter", 12.0F, x + 11.0F, centerY, 17, this.activeTheme.muted, placeholder.isEmpty() ? "Type…" : placeholder);
      } else {
         canvas.text("inter", 12.0F, x + 11.0F, centerY, 17, this.activeTheme.text, displayText);
      }

      if (focused) {
         this.caret(canvas, "inter", 12.0F, x + 11.0F, centerY, this.focused);
      }

      canvas.restore();
      this.hit(x, fieldY, width, fieldHeight, () -> {
         TextField textField = new TextField(64);
         textField.set(value);
         this.focusedControlId = controlId;
         this.focus(textField, () -> onChange.accept(textField.text));
      }, null);
   }

   private float drawMulti(Canvas canvas, String moduleName, GuiData.Setting setting, float x, float y, float width, int rowIndex) {
      List<String> options = setting.options();
      List<String> selectedOptions = list(this.getSettingValue(moduleName, setting.name), setting.defaultValue());
      canvas.text("inter-med", 12.5F, x, y + 18.0F, 17, Theme.withAlpha(this.activeTheme.text, 0.88F), setting.name);
      float chipX = x;
      float chipY = y + 34.0F;

      for (String option : options) {
         float chipWidth = canvas.textWidth("inter-med", 11.5F, option) + 26.0F;
         if (chipX + chipWidth > x + width) {
            chipX = x;
            chipY += 32.0F;
         }

         boolean selected = selectedOptions.contains(option);
         float selectionProgress = this.animation.to("ms:" + moduleName + "/" + setting.name + "/" + option, selected ? 1.0F : 0.0F, 14.0F);
         float hoverProgress = this.containsPoint(chipX, chipY, chipWidth, 26.0F) ? 1.0F : 0.0F;
         canvas.rect(
            chipX,
            chipY,
            chipWidth,
            26.0F,
            13.0F,
            Theme.mix(Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.06F + 0.04F * hoverProgress), 0.85F), Theme.withAlpha(this.activeTheme.accent, 0.25F), selectionProgress)
         );
         canvas.stroke(chipX, chipY, chipWidth, 26.0F, 13.0F, 1.0F, Theme.mix(Theme.withAlpha(this.activeTheme.border, 0.9F), this.activeTheme.accent, selectionProgress));
         canvas.text("inter-med", 11.5F, chipX + chipWidth / 2.0F, chipY + 13.0F, 18, Theme.mix(this.activeTheme.muted, this.activeTheme.text, selectionProgress), option);
         this.hit(chipX, chipY, chipWidth, 26.0F, () -> {
            ArrayList<String> updatedOptions = new ArrayList<>(list(this.getSettingValue(moduleName, setting.name), setting.defaultValue()));
            if (!updatedOptions.remove(option)) {
               updatedOptions.add(option);
            }

            this.setSettingValue(moduleName, setting.name, updatedOptions);
         }, null);
         chipX += chipWidth + 8.0F;
      }

      return chipY + 36.0F;
   }

   private float drawIdList(Canvas canvas, String moduleName, GuiData.Setting setting, float x, float y, float width, int rowIndex) {
      List<String> entries = list(this.getSettingValue(moduleName, setting.name), List.of());
      canvas.text("inter-med", 12.5F, x, y + 18.0F, 17, Theme.withAlpha(this.activeTheme.text, 0.88F), setting.name);
      canvas.text("inter", 10.5F, x + width, y + 18.0F, 20, this.activeTheme.muted, entries.size() + (entries.size() == 1 ? " entry" : " entries"));
      float chipX = x;
      float chipY = y + 34.0F;
      String settingKey = moduleName + "/" + setting.name;

      for (String entry : entries) {
         String displayEntry = entry.startsWith("minecraft:") ? entry.substring(10) : entry;
         float chipWidth = canvas.textWidth("inter-med", 11.0F, displayEntry) + 34.0F;
         if (chipX + chipWidth > x + width) {
            chipX = x;
            chipY += 32.0F;
         }

         canvas.rect(chipX, chipY, chipWidth, 26.0F, 8.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.accent, 0.12F), 0.9F));
         canvas.text("inter-med", 11.0F, chipX + 10.0F, chipY + 13.0F, 17, this.activeTheme.text, displayEntry);
         float removeX = chipX + chipWidth - 14.0F;
         boolean removeHovered = this.containsPoint(removeX - 8.0F, chipY, 16.0F, 26.0F);
         Icons.draw(canvas, "close", removeX, chipY + 13.0F, 10.0F, removeHovered ? this.activeTheme.accent : this.activeTheme.muted);
         this.hit(removeX - 9.0F, chipY, 18.0F, 26.0F, () -> {
            ArrayList<String> updatedEntries = new ArrayList<>(list(this.getSettingValue(moduleName, setting.name), List.of()));
            updatedEntries.remove(entry);
            this.setSettingValue(moduleName, setting.name, updatedEntries);
         }, null);
         chipX += chipWidth + 8.0F;
      }

      boolean addingEntry = this.focused == this.addField && settingKey.equals(this.addFieldOwner);
      String addLabel = addingEntry ? this.addField.text : "+ Add";
      float addChipWidth = Math.max(70.0F, canvas.textWidth("inter-med", 11.0F, addLabel) + 24.0F);
      if (chipX + addChipWidth > x + width) {
         chipX = x;
         chipY += 32.0F;
      }

      canvas.rect(chipX, chipY, addChipWidth, 26.0F, 8.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.05F), 0.85F));
      canvas.stroke(chipX, chipY, addChipWidth, 26.0F, 8.0F, 1.0F, addingEntry ? this.activeTheme.accent : Theme.withAlpha(this.activeTheme.border, 0.9F));
      canvas.text("inter-med", 11.0F, chipX + 12.0F, chipY + 13.0F, 17, addingEntry ? this.activeTheme.text : this.activeTheme.accent, addLabel.isEmpty() ? "id…" : addLabel);
      if (addingEntry) {
         this.caret(canvas, "inter-med", 11.0F, chipX + 12.0F, chipY + 13.0F, this.addField);
      }

      this.hit(chipX, chipY, addChipWidth, 26.0F, () -> {
         this.addField.set("");
         this.addFieldOwner = settingKey;
         this.focus(this.addField, () -> {
            String normalizedEntry = this.addField.text.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
            if (!normalizedEntry.isEmpty()) {
               if (!normalizedEntry.contains(":")) {
                  normalizedEntry = "minecraft:" + normalizedEntry;
               }

               ArrayList<String> updatedEntries = new ArrayList<>(list(this.getSettingValue(moduleName, setting.name), List.of()));
               if (!updatedEntries.contains(normalizedEntry)) {
                  updatedEntries.add(normalizedEntry);
               }

               this.setSettingValue(moduleName, setting.name, updatedEntries);
               this.addField.set("");
            }
         });
      }, null);
      return chipY + 36.0F;
   }

   private void drawPop(Canvas canvas) {
      ClickGui.Pop popup = this.popup;
      float openProgress = Anim.easeOutBack(Math.min(1.0F, (this.elapsedTimeSeconds - popup.openedAt) * this.animationSpeed() / 0.22F));
      this.layer = 1;
      this.noClip();
      canvas.save();
      float popupCenterX = popup.x + popup.width / 2.0F;
      float popupTop = popup.y;
      canvas.alpha(Math.min(1.0F, openProgress * 1.4F));
      canvas.translate(popupCenterX, popupTop);
      canvas.scale(0.92F + 0.08F * openProgress);
      canvas.translate(-popupCenterX, -popupTop + (1.0F - openProgress) * -6.0F);
      canvas.shadow(popup.x, popup.y + 8.0F, popup.width, popup.height, 12.0F, 30.0F, Theme.withAlpha(-16777216, 0.55F));
      canvas.glass(popup.x, popup.y, popup.width, popup.height, 12.0F, 1.0F);
      canvas.rect(popup.x, popup.y, popup.width, popup.height, 12.0F, Theme.withAlpha(Theme.mix(this.activeTheme.surface, this.activeTheme.backgroundColor, 0.3F), 0.94F));
      canvas.stroke(popup.x, popup.y, popup.width, popup.height, 12.0F, 1.0F, Theme.withAlpha(this.activeTheme.accent, 0.45F));
      this.hit(popup.x, popup.y, popup.width, popup.height, () -> {}, () -> {});
      if (popup.color) {
         this.drawColorPop(canvas, popup);
      } else {
         this.drawListPop(canvas, popup);
      }

      canvas.restore();
      this.layer = 0;
   }

   private void drawListPop(Canvas canvas, ClickGui.Pop popup) {
      List<String> options = popup.options;
      float listTop = popup.y + 5.0F;
      if (options.size() > 9) {
         float filterX = popup.x + 8.0F;
         float filterY = popup.y + 8.0F;
         float filterWidth = popup.width - 16.0F;
         canvas.rect(filterX, filterY, filterWidth, 26.0F, 8.0F, Theme.withAlpha(this.activeTheme.backgroundColor, 0.6F));
         Icons.draw(canvas, "search", filterX + 13.0F, filterY + 13.0F, 11.0F, this.activeTheme.muted);
         String filterText = popup.filter.text;
         canvas.text("inter", 11.5F, filterX + 24.0F, filterY + 13.0F, 17, filterText.isEmpty() ? this.activeTheme.muted : this.activeTheme.text, filterText.isEmpty() ? "Filter…" : filterText);
         if (this.focused == popup.filter) {
            this.caret(canvas, "inter", 11.5F, filterX + 24.0F, filterY + 13.0F, popup.filter);
         }

         this.hit(filterX, filterY, filterWidth, 26.0F, () -> this.focus(popup.filter, null), null);
         listTop = popup.y + 40.0F;
         String normalizedFilter = filterText.toLowerCase(Locale.ROOT);
         if (!normalizedFilter.isEmpty()) {
            ArrayList<String> filteredOptions = new ArrayList<>();

            for (String option : options) {
               if (display(option).toLowerCase(Locale.ROOT).contains(normalizedFilter)) {
                  filteredOptions.add(option);
               }
            }

            options = filteredOptions;
         }
      }

      float listHeight = popup.y + popup.height - 5.0F - listTop;
      float scrollRange = Math.max(0.0F, options.size() * 28 - listHeight);
      popup.scrollTarget = Math.max(0.0F, Math.min(scrollRange, popup.scrollTarget));
      popup.scrollY = popup.scrollY + (popup.scrollTarget - popup.scrollY) * 0.35F;
      canvas.save();
      canvas.scissor(popup.x, listTop, popup.width, listHeight);
      float previousClipX = this.clipX;
      float previousClipY = this.clipY;
      float previousClipWidth = this.clipWidth;
      float previousClipHeight = this.clipHeight;
      this.clip(popup.x, listTop, popup.width, listHeight);
      float optionY = listTop - popup.scrollY;
      int optionIndex = 0;

      for (String optionValue : options) {
         if (optionY + 28.0F >= listTop && optionY <= listTop + listHeight) {
            boolean selected = optionValue.equals(popup.current);
            float appearProgress = Anim.easeOutCubic(((this.elapsedTimeSeconds - popup.openedAt) * this.animationSpeed() - optionIndex * 0.012F) / 0.2F);
            float hoverProgress = this.animation.to("po:" + popup.id + "/" + optionValue, this.containsPoint(popup.x + 5.0F, optionY, popup.width - 10.0F, 28.0F) ? 1.0F : 0.0F, 20.0F);
            canvas.save();
            canvas.alpha(appearProgress);
            canvas.translate(0.0F, (1.0F - appearProgress) * 4.0F);
            if (selected) {
               canvas.rect(popup.x + 5.0F, optionY + 2.0F, popup.width - 10.0F, 24.0F, 7.0F, Theme.withAlpha(this.activeTheme.accent, 0.2F));
            }

            if (hoverProgress > 0.01F) {
               canvas.rect(popup.x + 5.0F, optionY + 2.0F, popup.width - 10.0F, 24.0F, 7.0F, Theme.withAlpha(this.activeTheme.text, 0.07F * hoverProgress));
            }

            canvas.text(
               selected ? "inter-sb" : "inter-med",
               12.0F,
               popup.x + 16.0F + hoverProgress * 3.0F,
               optionY + 14.0F,
               17,
               selected ? this.activeTheme.text : Theme.mix(this.activeTheme.muted, this.activeTheme.text, 0.4F + 0.6F * hoverProgress),
               this.ellipsize(canvas, "inter-med", 12.0F, display(optionValue), popup.width - 48.0F)
            );
            if (selected) {
               Icons.draw(canvas, "check", popup.x + popup.width - 20.0F, optionY + 14.0F, 12.0F, this.activeTheme.accent);
            }

            canvas.restore();
            this.hit(popup.x + 5.0F, optionY, popup.width - 10.0F, 28.0F, () -> {
               popup.selectionCallback.accept(optionValue);
               this.popup = null;
               this.focused = null;
            }, null);
         }

         optionY += 28.0F;
         optionIndex++;
      }

      this.clipX = previousClipX;
      this.clipY = previousClipY;
      this.clipWidth = previousClipWidth;
      this.clipHeight = previousClipHeight;
      canvas.restore();
      if (scrollRange > 0.0F) {
         float scrollbarHeight = Math.max(20.0F, listHeight * listHeight / (listHeight + scrollRange));
         canvas.rect(popup.x + popup.width - 5.0F, listTop + (listHeight - scrollbarHeight) * (popup.scrollY / scrollRange), 3.0F, scrollbarHeight, 1.5F, Theme.withAlpha(this.activeTheme.text, 0.25F));
      }

      if (options.isEmpty()) {
         canvas.text("inter", 11.5F, popup.x + popup.width / 2.0F, listTop + 20.0F, 18, this.activeTheme.muted, "No matches");
      }
   }

   private void drawColorPop(Canvas canvas, ClickGui.Pop popup) {
      float pickerX = popup.x + 14.0F;
      float pickerY = popup.y + 14.0F;
      float pickerWidth = popup.width - 28.0F;
      float[] hsv = popup.hsv;
      int hueColor = 0xFF000000 | Theme.hsvToRgb(hsv[0], 1.0F, 1.0F);
      float saturationValueHeight = 130.0F;
      canvas.gradient(pickerX, pickerY, pickerWidth, saturationValueHeight, 8.0F, -1, hueColor, true);
      canvas.gradient(pickerX, pickerY, pickerWidth, saturationValueHeight, 8.0F, 0, -16777216, false);
      float saturationX = pickerX + hsv[1] * pickerWidth;
      float valueY = pickerY + (1.0F - hsv[2]) * saturationValueHeight;
      canvas.ring(saturationX, valueY, 7.0F, 2.5F, -1);
      canvas.ring(saturationX, valueY, 8.5F, 1.0F, 1711276032);
      this.hit(pickerX, pickerY, pickerWidth, saturationValueHeight, () -> {
         this.vectorDrag = mousePosition -> {
            hsv[1] = Math.max(0.0F, Math.min(1.0F, (mousePosition[0] - pickerX) / pickerWidth));
            hsv[2] = Math.max(0.0F, Math.min(1.0F, 1.0F - (mousePosition[1] - pickerY) / saturationValueHeight));
            this.commitColor(popup);
         };
         this.vectorDrag.accept(new float[]{this.mouseWindowX, this.mouseWindowY});
      }, null);
      float hueBarY = pickerY + saturationValueHeight + 12.0F;
      float hueBarHeight = 12.0F;

      for (int hueSegment = 0; hueSegment < 6; hueSegment++) {
         int segmentStartColor = 0xFF000000 | Theme.hsvToRgb(hueSegment / 6.0F, 1.0F, 1.0F);
         int segmentEndColor = 0xFF000000 | Theme.hsvToRgb((hueSegment + 1) / 6.0F, 1.0F, 1.0F);
         float segmentX = pickerX + pickerWidth * hueSegment / 6.0F;
         canvas.gradient(
            segmentX - (hueSegment > 0 ? 0.5F : 0.0F),
            hueBarY,
            pickerWidth / 6.0F + (hueSegment > 0 ? 0.5F : 0.0F),
            hueBarHeight,
            hueSegment != 0 && hueSegment != 5 ? 0.0F : 6.0F,
            segmentStartColor,
            segmentEndColor,
            true
         );
      }

      float hueMarkerX = pickerX + hsv[0] * pickerWidth;
      canvas.rect(hueMarkerX - 3.0F, hueBarY - 3.0F, 6.0F, hueBarHeight + 6.0F, 3.0F, -1);
      canvas.stroke(hueMarkerX - 3.0F, hueBarY - 3.0F, 6.0F, hueBarHeight + 6.0F, 3.0F, 1.0F, 1711276032);
      this.hit(pickerX, hueBarY - 4.0F, pickerWidth, hueBarHeight + 8.0F, () -> {
         this.valueDrag = mouseX -> {
            hsv[0] = Math.max(0.0F, Math.min(0.9999F, (mouseX - pickerX) / pickerWidth));
            this.commitColor(popup);
         };
         this.valueDrag.accept(this.mouseWindowX);
      }, null);
      float hexInputY = hueBarY + hueBarHeight + 14.0F;
      int selectedRgb = Theme.hsvToRgb(hsv[0], hsv[1], hsv[2]);
      canvas.rect(pickerX, hexInputY, 30.0F, 26.0F, 7.0F, 0xFF000000 | selectedRgb);
      boolean hexInputFocused = this.focused == popup.filter;
      canvas.rect(pickerX + 38.0F, hexInputY, 92.0F, 26.0F, 7.0F, Theme.withAlpha(this.activeTheme.backgroundColor, 0.6F));
      canvas.stroke(pickerX + 38.0F, hexInputY, 92.0F, 26.0F, 7.0F, 1.0F, hexInputFocused ? this.activeTheme.accent : Theme.withAlpha(this.activeTheme.border, 0.9F));
      canvas.text("inter-med", 11.5F, pickerX + 48.0F, hexInputY + 13.0F, 17, this.activeTheme.text, hexInputFocused ? popup.filter.text : Theme.toHex(selectedRgb));
      if (hexInputFocused) {
         this.caret(canvas, "inter-med", 11.5F, pickerX + 48.0F, hexInputY + 13.0F, popup.filter);
      }

      this.hit(pickerX + 38.0F, hexInputY, 92.0F, 26.0F, () -> {
         popup.filter.set(Theme.toHex(selectedRgb));
         popup.filter.allSelected = true;
         this.focus(popup.filter, () -> {
            int parsedRgb = Theme.hex(popup.filter.text, -1);
            if (parsedRgb >= 0 && popup.filter.text.replace("#", "").length() == 6) {
               float[] parsedHsv = Theme.rgbToHsv(parsedRgb);
               hsv[0] = parsedHsv[0];
               hsv[1] = parsedHsv[1];
               hsv[2] = parsedHsv[2];
               this.setSettingValue(popup.module, popup.settingName, Theme.toHex(parsedRgb));
            }
         });
      }, null);
      String[][] themeChoices = new String[][]{{"theme", "Follow theme accent"}, {"theme2", "Follow theme accent 2"}};

      for (int themeChoiceIndex = 0; themeChoiceIndex < 2; themeChoiceIndex++) {
         String themeColorKey = themeChoices[themeChoiceIndex][0];
         float themeRowY = hexInputY + 34.0F + themeChoiceIndex * 32;
         boolean themeColorSelected = themeColorKey.equals(str(this.getSettingValue(popup.module, popup.settingName), ""));
         int themeColor = themeChoiceIndex == 0 ? this.activeTheme.accent : this.activeTheme.accent2;
         float themeHoverProgress = this.animation.to("cpb:" + themeChoiceIndex, this.containsPoint(pickerX, themeRowY, pickerWidth, 26.0F) ? 1.0F : 0.0F, 16.0F);
         canvas.rect(pickerX, themeRowY, pickerWidth, 26.0F, 7.0F, Theme.withAlpha(themeColor, (themeColorSelected ? 0.32F : 0.12F) + 0.08F * themeHoverProgress));
         canvas.stroke(pickerX, themeRowY, pickerWidth, 26.0F, 7.0F, 1.0F, Theme.withAlpha(themeColor, themeColorSelected ? 0.9F : 0.35F + 0.3F * themeHoverProgress));
         canvas.circle(pickerX + 14.0F, themeRowY + 13.0F, 5.0F, themeColor);
         canvas.text("inter-med", 11.0F, pickerX + 26.0F, themeRowY + 13.0F, 17, this.activeTheme.text, themeChoices[themeChoiceIndex][1]);
         if (themeColorSelected) {
            Icons.draw(canvas, "check", pickerX + pickerWidth - 14.0F, themeRowY + 13.0F, 11.0F, themeColor);
         }

         this.hit(pickerX, themeRowY, pickerWidth, 26.0F, () -> {
            this.setSettingValue(popup.module, popup.settingName, themeColorKey);
            this.toast("Colour follows the theme");
         }, null);
      }
   }

   private void commitColor(ClickGui.Pop popup) {
      this.setSettingValue(popup.module, popup.settingName, Theme.toHex(Theme.hsvToRgb(popup.hsv[0], popup.hsv[1], popup.hsv[2])));
   }

   private boolean isInsidePopup(float x, float y) {
      return this.popup != null && x >= this.popup.x && y >= this.popup.y && x <= this.popup.x + this.popup.width && y <= this.popup.y + this.popup.height;
   }

   private float drawThemes(Canvas canvas, float x, float y, float width, float animationProgress) {
      y = this.row(canvas, "§theme", "Theme colours for visuals", x + 10.0F, y, width - 20.0F, 0, (toggleX, toggleY, toggleWidth) -> {
         boolean themeColorsEnabled = this.store.themeColorsEnabled();
         float toggleSwitchX = toggleX + toggleWidth - 38.0F;
         this.drawSwitch(canvas, "sw:themecolors", toggleSwitchX, toggleY - 11.0F, 38.0F, 22.0F, themeColorsEnabled);
         this.hit(toggleSwitchX - 4.0F, toggleY - 15.0F, 46.0F, 30.0F, () -> this.store.setThemeColorsEnabled(!themeColorsEnabled), null);
         return 22.0F;
      }) + 8.0F;
      float cardWidth = 172.0F;
      float cardHeight = 96.0F;
      float cardSpacing = 12.0F;
      int columnCount = Math.max(1, (int)((width + cardSpacing) / (cardWidth + cardSpacing)));
      cardWidth = (width - cardSpacing * (columnCount - 1)) / columnCount;
      String selectedThemeName = this.store.themeName();
      int themeIndex = 0;

      for (Entry<String, List<String>> themeEntry : this.guiData.themes.entrySet()) {
         String themeName = themeEntry.getKey();
         List<String> palette = themeEntry.getValue();
         int column = themeIndex % columnCount;
         int row = themeIndex / columnCount;
         float cardX = x + column * (cardWidth + cardSpacing);
         float cardY = y + row * (cardHeight + cardSpacing);
         float appearProgress = Anim.easeOutCubic((animationProgress - 0.012F * themeIndex) / 0.32F);
         boolean selected = themeName.equals(selectedThemeName);
         float hoverProgress = this.animation.to("th:" + themeName, this.containsPoint(cardX, cardY, cardWidth, cardHeight) ? 1.0F : 0.0F, 14.0F);
         int accentColor = 0xFF000000 | Theme.hex((String)palette.get(0), 8947848);
         int accentSecondaryColor = 0xFF000000 | Theme.hex((String)palette.get(1), 6710886);
         int surfaceColor = 0xFF000000 | Theme.hex((String)palette.get(2), 1118481);
         int backgroundColor = 0xFF000000 | Theme.hex((String)palette.get(3), 2236962);
         int borderColor = 0xFF000000 | Theme.hex((String)palette.get(4), 3355443);
         float hoverLift = -3.0F * hoverProgress;
         canvas.save();
         canvas.alpha(appearProgress);
         canvas.translate(0.0F, (1.0F - appearProgress) * 14.0F + hoverLift);
         canvas.shadow(cardX, cardY + 4.0F, cardWidth, cardHeight, 12.0F, 16.0F + 8.0F * hoverProgress, Theme.withAlpha(selected ? accentColor : -16777216, selected ? 0.45F : 0.3F + 0.1F * hoverProgress));
         canvas.gradient(cardX, cardY, cardWidth, cardHeight, 12.0F, backgroundColor, surfaceColor, false);
         canvas.glow(cardX + cardWidth - 26.0F, cardY + 24.0F, 42.0F, Theme.withAlpha(accentColor, 0.35F + 0.25F * hoverProgress));
         canvas.stroke(cardX, cardY, cardWidth, cardHeight, 12.0F, selected ? 2.0F : 1.0F, selected ? accentColor : Theme.withAlpha(borderColor, 0.9F));
         int themeTextColor = Theme.luma(backgroundColor) > 0.55F ? -15329251 : -1184272;
         canvas.text("inter-sb", 13.0F, cardX + 14.0F, cardY + 22.0F, 17, themeTextColor, themeName);

         for (int paletteIndex = 0; paletteIndex < 5; paletteIndex++) {
            int paletteColor = 0xFF000000 | Theme.hex((String)palette.get(paletteIndex), 8947848);
            canvas.circle(cardX + 22.0F + paletteIndex * 22, cardY + cardHeight - 24.0F, 8.0F, paletteColor);
            canvas.ring(cardX + 22.0F + paletteIndex * 22, cardY + cardHeight - 24.0F, 8.0F, 1.0F, Theme.withAlpha(-1, 0.18F));
         }

         canvas.gradient(cardX + 14.0F, cardY + 38.0F, cardWidth - 28.0F, 5.0F, 2.5F, accentColor, accentSecondaryColor, true);
         if (selected) {
            canvas.circle(cardX + cardWidth - 18.0F, cardY + 20.0F, 9.0F, accentColor);
            Icons.draw(canvas, "check", cardX + cardWidth - 18.0F, cardY + 20.0F, 10.0F, Theme.onColor(accentColor));
         }

         canvas.restore();
         this.hit(cardX, cardY, cardWidth, cardHeight, () -> this.changeTheme(themeName, palette), null);
         themeIndex++;
      }

      int rowCount = (this.guiData.themes.size() + columnCount - 1) / columnCount;
      return y + rowCount * (cardHeight + cardSpacing) + 10.0F;
   }

   private float drawProfiles(Canvas canvas, float x, float y, float width, float animationProgress) {
      y = this.nameBar(canvas, x, y, width, "New profile name…", "Save current", profileName -> {
         this.store.saveProfile(profileName);
         this.toast("Saved profile " + profileName);
      });
      String activeProfile = this.store.activeProfile();
      List<String> profiles = this.store.profiles();
      float actionButtonX = x;

      for (String[] actionButton : new String[][]{{"fimport", "Load from file…"}, {"ffolder", "Open configs folder"}}) {
         float actionButtonWidth = canvas.textWidth("inter-med", 12.0F, actionButton[1]) + 30.0F;
         Runnable action = "fimport".equals(actionButton[0]) ? this::pickAndImport : () -> this.openFolder(null);
         this.button(canvas, actionButton[0], actionButtonX, y, actionButtonWidth, 30.0F, actionButton[1], false, action);
         actionButtonX += actionButtonWidth + 10.0F;
      }

      y += 46.0F;
      int profileIndex = 0;

      for (String profileName : profiles) {
         boolean selected = profileName.equals(activeProfile);
         y = this.listRow(
            canvas,
            "prof:" + profileName,
            x,
            y,
            width,
            profileIndex++,
            animationProgress,
            profileName,
            selected ? "ACTIVE" : null,
            new String[]{"Load", "Overwrite", "Export", "Delete"},
            actionIndex -> {
               switch (actionIndex) {
                  case 0:
                     this.store.loadProfile(profileName);
                     this.toast("Loaded " + profileName);
                     break;
                  case 1:
                     this.confirm("ow:" + profileName, () -> {
                        this.store.saveProfile(profileName);
                        this.toast("Overwrote " + profileName);
                     });
                     break;
                  case 2:
                     try {
                        this.toast("Saved configs/" + this.store.exportProfile(profileName));
                     } catch (Exception exportError) {
                        this.toast("Export failed: " + exportError.getMessage());
                     }
                     break;
                  default:
                     this.confirm("del:" + profileName, () -> {
                        this.store.deleteProfile(profileName);
                        this.toast("Deleted " + profileName);
                     });
               }
            },
            selected
         );
      }

      if (profiles.isEmpty()) {
         y = this.empty(canvas, x, y, width, "No profiles yet. Save your current setup above.");
      }

      y += 8.0F;
      canvas.text("inter-sb", 10.0F, x + 6.0F, y + 10.0F, 17, Theme.withAlpha(this.activeTheme.accent, 0.9F), "FILES IN CLARITY/CONFIGS");
      y += 26.0F;
      List<Path> configFiles = this.store.configFiles();
      int fileIndex = 0;

      for (Path configFile : configFiles) {
         String fileName = configFile.getFileName().toString();
         y = this.listRow(
            canvas,
            "file:" + fileName,
            x,
            y,
            width,
            profileIndex + fileIndex++,
            animationProgress,
            fileName,
            null,
            new String[]{"Load", "Import"},
            actionIndex -> this.importFile(configFile, actionIndex == 0),
            false
         );
      }

      if (configFiles.isEmpty()) {
         y = this.empty(canvas, x, y, width, "Exported profiles and .json configs you put in this folder show up here.");
      }

      return y + 10.0F;
   }

   private void importFile(Path path, boolean loadExistingProfile) {
      try {
         String profileName = this.store.importProfile(path, loadExistingProfile);
         this.toast((loadExistingProfile ? "Loaded " : "Imported ") + profileName);
      } catch (Exception importError) {
         this.toast("Can't load " + path.getFileName() + ": " + importError.getMessage());
      }
   }

   private void pickAndImport() {
      if (!this.store.pickConfigFile(selectedPath -> {
         if (selectedPath != null) {
            if (selectedPath == ConfigFiles.NO_DIALOG) {
               this.openFolder("No file picker here: drop the .json in this folder, then press Load below");
            } else {
               this.importFile(selectedPath, true);
            }
         }
      })) {
         this.openFolder("No file picker here: drop the .json in this folder, then press Load below");
      }
   }

   private void openFolder(String fallbackMessage) {
      this.store.openConfigFolder(opened -> {
         if (opened) {
            this.toast(fallbackMessage != null ? fallbackMessage : "Opened the configs folder");
         } else {
            this.store.setClipboard(this.store.configFolderPath());
            this.toast("Couldn't open a file manager. Folder path copied to clipboard");
         }
      });
   }

   private float drawBindSets(Canvas canvas, float x, float y, float width, float animationProgress) {
      y = this.nameBar(canvas, x, y, width, "Bind set name…", "Save current binds", bindSetName -> {
         this.store.saveBindSet(bindSetName);
         this.toast("Saved bind set " + bindSetName);
      });
      List<String> bindSets = this.store.bindSets();
      int rowIndex = 0;

      for (String bindSetName : bindSets) {
         y = this.listRow(canvas, "bind:" + bindSetName, x, y, width, rowIndex++, animationProgress, bindSetName, null, new String[]{"Load", "Overwrite", "Delete"}, actionIndex -> {
            switch (actionIndex) {
               case 0:
                  this.store.loadBindSet(bindSetName);
                  this.toast("Loaded binds " + bindSetName);
                  break;
               case 1:
                  this.confirm("bow:" + bindSetName, () -> {
                     this.store.saveBindSet(bindSetName);
                     this.toast("Overwrote " + bindSetName);
                  });
                  break;
               default:
                  this.confirm("bdel:" + bindSetName, () -> {
                     this.store.deleteBindSet(bindSetName);
                     this.toast("Deleted " + bindSetName);
                  });
            }
         }, false);
      }

      if (bindSets.isEmpty()) {
         y = this.empty(canvas, x, y, width, "No bind sets yet. Save your current keybinds above.");
      }

      return y + 10.0F;
   }

   private float drawServers(Canvas canvas, float x, float y, float width, float animationProgress) {
      String currentServer = this.store.currentServer();
      String activeProfile = this.store.activeProfile();
      float serverCardHeight = 56.0F;
      canvas.rect(x, y, width, serverCardHeight, 12.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.accent, 0.08F), 0.7F));
      canvas.stroke(x, y, width, serverCardHeight, 12.0F, 1.0F, Theme.withAlpha(this.activeTheme.accent, 0.35F));
      canvas.text("inter-med", 11.0F, x + 16.0F, y + 19.0F, 17, this.activeTheme.muted, "Current server");
      canvas.text("inter-sb", 14.0F, x + 16.0F, y + 38.0F, 17, this.activeTheme.text, currentServer != null && !currentServer.isEmpty() ? currentServer : "Not connected");
      if (currentServer != null && !currentServer.isEmpty() && activeProfile != null && !activeProfile.isEmpty()) {
         String mappingLabel = "Auto-apply “" + activeProfile + "” here";
         float mappingButtonWidth = canvas.textWidth("inter-sb", 11.5F, mappingLabel) + 28.0F;
         this.button(canvas, "srvmap", x + width - 16.0F - mappingButtonWidth, y + serverCardHeight / 2.0F - 15.0F, mappingButtonWidth, 30.0F, mappingLabel, true, () -> {
            this.store.mapServer(currentServer, activeProfile);
            this.toast("Mapped " + currentServer);
         });
      }

      y += serverCardHeight + 14.0F;
      int mappingIndex = 0;

      for (Entry<String, String> serverMapping : this.store.serverProfiles().entrySet()) {
         String serverAddress = (String)serverMapping.getKey();
         y = this.listRow(
            canvas,
            "srv:" + serverAddress,
            x,
            y,
            width,
            mappingIndex++,
            animationProgress,
            serverAddress,
            (String)serverMapping.getValue(),
            new String[]{"Remove"},
            actionIndex -> this.confirm("srvdel:" + serverAddress, () -> {
               this.store.unmapServer(serverAddress);
               this.toast("Removed " + serverAddress);
            }),
            false
         );
      }

      if (this.store.serverProfiles().isEmpty()) {
         y = this.empty(canvas, x, y, width, "No server mappings yet.");
      }

      return y + 10.0F;
   }

   private float drawGuiPage(Canvas canvas, float x, float y, float width, float animationProgress) {
      float cardCornerRadius = this.getNumericSetting("Card Rounding", 14.0);
      int sectionIndex = 0;

      for (Entry<String, List<GuiData.Setting>> sectionEntry : GUI_SETTING_SECTIONS.entrySet()) {
         String sectionName = sectionEntry.getKey();
         float sectionProgress = Anim.easeOutCubic((animationProgress - 0.04F * sectionIndex) / 0.34F);
         canvas.save();
         canvas.alpha(sectionProgress);
         canvas.translate(0.0F, this.pageSlideEnabled ? (1.0F - sectionProgress) * 12.0F : 0.0F);
         canvas.text("inter-sb", 10.0F, x + 6.0F, y + 10.0F, 17, Theme.withAlpha(this.activeTheme.accent, 0.9F), sectionName.toUpperCase(Locale.ROOT));
         y += 22.0F;
         float sectionHeight = this.measured.getOrDefault("§gui:" + sectionName, 120.0F);
         canvas.rect(x, y, width, sectionHeight, cardCornerRadius, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.035F), this.getNumericSetting("Card Opacity", 0.62)));
         canvas.stroke(x, y, width, sectionHeight, cardCornerRadius, 1.0F, Theme.withAlpha(this.activeTheme.border, 0.6F));
         float settingsBottom = this.drawSettings(canvas, "Click GUI", sectionEntry.getValue(), x + 20.0F, y + 6.0F, width - 40.0F);
         if ("General".equals(sectionName)) {
            boolean webGuiAlreadyEnabled = this.store.webMode();
            String webGuiLabel = webGuiAlreadyEnabled ? "Open the web GUI" : "Switch to the web GUI";
            float webGuiButtonWidth = canvas.textWidth("inter-med", 12.0F, webGuiLabel) + 34.0F;
            this.button(canvas, "openweb", x + width - 20.0F - webGuiButtonWidth, settingsBottom + 4.0F, webGuiButtonWidth, 30.0F, webGuiLabel, false, webGuiAlreadyEnabled ? this.store::openWebGui : () -> {
               this.store.switchToWebGui();
               this.close();
            });
            settingsBottom += 42.0F;
         }

         settingsBottom += 6.0F;
         this.measured.put("§gui:" + sectionName, settingsBottom - y);
         canvas.restore();
         y = settingsBottom + 18.0F;
         sectionIndex++;
      }

      return y;
   }

   private void changeTheme(String themeName, List<String> themeColors) {
      if (!themeName.equals(this.store.themeName())) {
         this.themeTransitionStyle = this.getStringSetting("Theme Transition", "Fade");
         if ("None".equals(this.themeTransitionStyle)) {
            this.store.applyTheme(themeName, themeColors);
            this.toast(themeName + " applied");
         } else if ("Fade".equals(this.themeTransitionStyle)) {
            this.previousTheme = this.activeTheme;
            this.store.applyTheme(themeName, themeColors);
            this.themeTransitionTime = this.elapsedTimeSeconds;
            this.toast(themeName + " applied");
         } else {
            this.pendingThemeName = themeName;
            this.pendingThemeColors = themeColors;
            this.themeOriginX = this.mouseScreenX;
            this.themeOriginY = this.mouseScreenY;
            this.snapshotRequest = 2;
         }
      }
   }

   float themeP() {
      return this.themeTransitionTime < -50.0F ? 1.0F : Math.max(0.0F, Math.min(1.0F, (this.elapsedTimeSeconds - this.themeTransitionTime) * this.animationSpeed() / 0.95F));
   }

   private void drawThemeTransition(Canvas canvas) {
      if (this.previousTheme != null && !(this.themeTransitionTime < -50.0F) && this.haveSnapshot && !"Fade".equals(this.themeTransitionStyle)) {
         float transitionProgress = this.themeP();
         if (!(transitionProgress >= 1.0F)) {
            float easedProgress = transitionProgress < 0.5F ? 4.0F * transitionProgress * transitionProgress * transitionProgress : 1.0F - (float)Math.pow(-2.0F * transitionProgress + 2.0F, 3.0) / 2.0F;
            String transitionStyle = this.themeTransitionStyle;
            switch (transitionStyle) {
               case "Wipe":
                  float wipeSlope = 0.35F;
                  float wipeX = -this.screenHeight * wipeSlope - 40.0F + easedProgress * (this.screenWidth + this.screenHeight * wipeSlope + 80.0F);
                  canvas.snapPiece(new float[]{wipeX, 0.0F, this.screenWidth, 0.0F, this.screenWidth, this.screenHeight, wipeX + this.screenHeight * wipeSlope, this.screenHeight}, this.screenWidth, this.screenHeight, 1.0F);
                  float wipeGlowProgress = (float)Math.sin(Math.PI * transitionProgress);
                  canvas.line(wipeX, 0.0F, wipeX + this.screenHeight * wipeSlope, this.screenHeight, 22.0F, Theme.withAlpha(this.activeTheme.accent, 0.18F * wipeGlowProgress));
                  canvas.line(wipeX, 0.0F, wipeX + this.screenHeight * wipeSlope, this.screenHeight, 3.0F, Theme.withAlpha(Theme.mix(this.activeTheme.accent, -1, 0.4F), 0.9F * wipeGlowProgress));
                  break;
               case "Fade":
                  canvas.snapPiece(new float[]{0.0F, 0.0F, this.screenWidth, 0.0F, this.screenWidth, this.screenHeight, 0.0F, this.screenHeight}, this.screenWidth, this.screenHeight, 1.0F - Anim.ease(transitionProgress));
                  break;
               default:
                  float originX = this.themeOriginX;
                  float originY = this.themeOriginY;
                  float maximumOriginRadius = 0.0F;

                  for (float[] screenCorner : new float[][]{{0.0F, 0.0F}, {this.screenWidth, 0.0F}, {0.0F, this.screenHeight}, {this.screenWidth, this.screenHeight}}) {
                     maximumOriginRadius = Math.max(maximumOriginRadius, (float)Math.hypot(screenCorner[0] - originX, screenCorner[1] - originY));
                  }

                  float circleRadius = Math.max(0.5F, easedProgress * maximumOriginRadius);
                  canvas.snapHole(originX, originY, circleRadius, this.screenWidth, this.screenHeight, 1.0F);
                  float ringOpacity = 1.0F - Anim.ease(transitionProgress);
                  canvas.ring(originX, originY, circleRadius, 26.0F, Theme.withAlpha(this.activeTheme.accent, 0.1F * ringOpacity));
                  canvas.ring(originX, originY, circleRadius, 2.5F, Theme.withAlpha(Theme.mix(this.activeTheme.accent, -1, 0.35F), 0.95F * ringOpacity));
                  canvas.ring(originX, originY, Math.max(0.5F, circleRadius * 0.9F), 1.2F, Theme.withAlpha(this.activeTheme.accent2, 0.5F * ringOpacity));

                  for (int particleIndex = 0; particleIndex < 36; particleIndex++) {
                     double particleAngle = particleIndex * (Math.PI / 18) + hashf(particleIndex) * 0.3;
                     float particleRadius = circleRadius + (hashf(particleIndex + 50) - 0.5F) * 18.0F;
                     float particleSize = 1.2F + 2.0F * hashf(particleIndex + 99);
                     canvas.circle(
                        originX + (float)Math.cos(particleAngle) * particleRadius,
                        originY + (float)Math.sin(particleAngle) * particleRadius,
                        particleSize,
                        Theme.withAlpha(particleIndex % 2 == 0 ? this.activeTheme.accent : this.activeTheme.accent2, ringOpacity * (0.5F + 0.5F * hashf(particleIndex + 7)))
                     );
                  }

                  if (transitionProgress < 0.25F) {
                     canvas.glow(originX, originY, 30.0F + 120.0F * transitionProgress, Theme.withAlpha(this.activeTheme.accent, 0.6F * (1.0F - transitionProgress / 0.25F)));
                  }
            }
         }
      }
   }

   private static float hashf(int seed) {
      double sineValue = Math.sin(seed * 127.1 + 311.7) * 43758.5453;
      return (float)(sineValue - Math.floor(sineValue));
   }

   private float closeDur() {
      String animationStyle = this.closeAnimationStyle;

      return switch (animationStyle) {
         case "Shatter" -> 1.0F;
         case "Crumble" -> 1.15F;
         case "Slice" -> 0.7F;
         case "Implode" -> 0.8F;
         case "CRT" -> 0.62F;
         default -> 0.28F;
      };
   }

   float closeT() {
      return this.closeAnimationStartTime < 0.0F ? 0.0F : Math.max(0.0F, (this.elapsedTimeSeconds - this.closeAnimationStartTime) * this.animationSpeed() / this.closeDur());
   }

   private void buildShards() {
      this.layoutWindow(1.0F);
      Random random = new Random((long)(this.elapsedTimeSeconds * 1000.0F) ^ 24301L);
      ArrayList<float[]> shards = new ArrayList<>();
      String animationStyle = this.closeAnimationStyle;
      switch (animationStyle) {
         case "Shatter":
         case "Crumble":
         case "Implode":
            int columnCount = "Shatter".equals(this.closeAnimationStyle) ? 8 : ("Crumble".equals(this.closeAnimationStyle) ? 11 : 8);
            int rowCount = "Shatter".equals(this.closeAnimationStyle) ? 5 : ("Crumble".equals(this.closeAnimationStyle) ? 7 : 5);
            float gridJitter = "Crumble".equals(this.closeAnimationStyle) ? 0.22F : 0.38F;
            float[][][] gridPoints = new float[columnCount + 1][rowCount + 1][];

            for (int column = 0; column <= columnCount; column++) {
               for (int row = 0; row <= rowCount; row++) {
                  float horizontalJitter = column > 0 && column < columnCount ? (random.nextFloat() - 0.5F) * gridJitter : 0.0F;
                  float verticalJitter = row > 0 && row < rowCount ? (random.nextFloat() - 0.5F) * gridJitter : 0.0F;
                  gridPoints[column][row] = new float[]{this.windowX + this.windowWidth * (column + horizontalJitter) / columnCount, this.windowY + this.windowHeight * (row + verticalJitter) / rowCount};
               }
            }

            for (int cellColumn = 0; cellColumn < columnCount; cellColumn++) {
               for (int cellRow = 0; cellRow < rowCount; cellRow++) {
                  float[] topLeft = gridPoints[cellColumn][cellRow];
                  float[] topRight = gridPoints[cellColumn + 1][cellRow];
                  float[] bottomRight = gridPoints[cellColumn + 1][cellRow + 1];
                  float[] bottomLeft = gridPoints[cellColumn][cellRow + 1];
                  if ("Shatter".equals(this.closeAnimationStyle)) {
                     if (random.nextBoolean()) {
                        shards.add(piece(random, cellRow, rowCount, topLeft, topRight, bottomRight));
                        shards.add(piece(random, cellRow, rowCount, topLeft, bottomRight, bottomLeft));
                     } else {
                        shards.add(piece(random, cellRow, rowCount, topLeft, topRight, bottomLeft));
                        shards.add(piece(random, cellRow, rowCount, topRight, bottomRight, bottomLeft));
                     }
                  } else {
                     shards.add(piece(random, cellRow, rowCount, topLeft, topRight, bottomRight, bottomLeft));
                  }
               }
            }
            break;
         case "Slice":
            byte sliceCount = 14;

            for (int sliceIndex = 0; sliceIndex < 14; sliceIndex++) {
               float sliceTop = this.windowY + this.windowHeight * sliceIndex / 14;
               float sliceBottom = this.windowY + this.windowHeight * (sliceIndex + 1) / 14;
               shards.add(
                  piece(
                     random,
                     sliceIndex,
                     14,
                     new float[]{this.windowX - 60.0F, sliceTop},
                     new float[]{this.windowX + this.windowWidth + 60.0F, sliceTop},
                     new float[]{this.windowX + this.windowWidth + 60.0F, sliceBottom},
                     new float[]{this.windowX - 60.0F, sliceBottom}
                  )
               );
            }
            break;
         default:
            float padding = 70.0F;
            shards.add(
               piece(
                  random,
                  0,
                  1,
                  new float[]{this.windowX - padding, this.windowY - padding},
                  new float[]{this.windowX + this.windowWidth + padding, this.windowY - padding},
                  new float[]{this.windowX + this.windowWidth + padding, this.windowY + this.windowHeight + padding},
                  new float[]{this.windowX - padding, this.windowY + this.windowHeight + padding}
               )
            );
      }

      this.closeAnimationShards = shards.toArray(new float[0][]);
   }

   private static float[] piece(Random random, int pieceIndex, int pieceCount, float[]... vertices) {
      int vertexCount = vertices.length;
      float[] packedPiece = new float[1 + 2 * vertexCount + 6];
      packedPiece[0] = vertexCount;
      float centroidX = 0.0F;
      float centroidY = 0.0F;

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         packedPiece[1 + 2 * vertexIndex] = vertices[vertexIndex][0];
         packedPiece[2 + 2 * vertexIndex] = vertices[vertexIndex][1];
         centroidX += vertices[vertexIndex][0];
         centroidY += vertices[vertexIndex][1];
      }

      int metadataOffset = 1 + 2 * vertexCount;
      packedPiece[metadataOffset] = centroidX / vertexCount;
      packedPiece[metadataOffset + 1] = centroidY / vertexCount;
      packedPiece[metadataOffset + 2] = random.nextFloat();
      packedPiece[metadataOffset + 3] = random.nextFloat();
      packedPiece[metadataOffset + 4] = random.nextFloat();
      packedPiece[metadataOffset + 5] = pieceCount <= 1 ? 0.0F : (float)pieceIndex / (pieceCount - 1);
      return packedPiece;
   }

   private static float[] poly(float[] packedPiece) {
      int vertexCount = (int)packedPiece[0];
      float[] polygonPoints = new float[2 * vertexCount];
      System.arraycopy(packedPiece, 1, polygonPoints, 0, 2 * vertexCount);
      return polygonPoints;
   }

   private void drawClose(Canvas canvas, float closeProgress) {
      float animationDuration = this.closeDur();
      float elapsedAnimationTime = closeProgress * animationDuration;
      this.layoutWindow(1.0F);
      if (this.closeAnimationShards != null && this.haveSnapshot && canvas.hasSnapshot()) {
         float fadeProgress = 1.0F - Anim.ease((closeProgress - 0.6F) / 0.4F);
         String animationStyle = this.closeAnimationStyle;
         switch (animationStyle) {
            case "Shatter":
               float originX = this.mouseScreenX > this.windowX && this.mouseScreenX < this.windowX + this.windowWidth && this.mouseScreenY > this.windowY && this.mouseScreenY < this.windowY + this.windowHeight ? this.mouseScreenX : this.windowCenterX;
               float originY = this.mouseScreenX > this.windowX && this.mouseScreenX < this.windowX + this.windowWidth && this.mouseScreenY > this.windowY && this.mouseScreenY < this.windowY + this.windowHeight ? this.mouseScreenY : this.windowCenterY;
               float windowDiagonal = (float)Math.hypot(this.windowWidth, this.windowHeight);
               canvas.shadow(this.windowX, this.windowY + 18.0F, this.windowWidth, this.windowHeight, this.windowCornerRadius(), 60.0F, Theme.withAlpha(-16777216, 0.5F * (1.0F - Anim.ease(closeProgress * 3.0F))));

               for (float[] shard : this.closeAnimationShards) {
                  int metadataOffset = 1 + 2 * (int)shard[0];
                  float shardCenterX = shard[metadataOffset];
                  float shardCenterY = shard[metadataOffset + 1];
                  float randomX = shard[metadataOffset + 2];
                  float randomY = shard[metadataOffset + 3];
                  float randomRotation = shard[metadataOffset + 4];
                  float originDeltaX = shardCenterX - originX;
                  float originDeltaY = shardCenterY - originY;
                  float originDistance = (float)Math.hypot(originDeltaX, originDeltaY);
                  if (originDistance < 0.001F) {
                     originDeltaX = randomX - 0.5F;
                     originDeltaY = randomY - 0.5F;
                     originDistance = (float)Math.hypot(originDeltaX, originDeltaY) + 0.001F;
                  }

                  float distanceRatio = originDistance / windowDiagonal;
                  float shardProgress = Math.max(0.0F, elapsedAnimationTime - 0.07F - 0.16F * distanceRatio);
                  float travelDistance = (220.0F + 380.0F * randomX) * (1.25F - distanceRatio);
                  float translationX = originDeltaX / originDistance * travelDistance * shardProgress;
                  float translationY = originDeltaY / originDistance * travelDistance * shardProgress + 850.0F * shardProgress * shardProgress;
                  float rotation = (randomRotation - 0.5F) * 8.0F * shardProgress;
                  float scale = 1.0F + (randomY - 0.4F) * 0.35F * Math.min(1.0F, shardProgress * 2.0F);
                  canvas.save();
                  canvas.alpha(fadeProgress);
                  canvas.translate(shardCenterX + translationX, shardCenterY + translationY);
                  canvas.rotate(rotation);
                  canvas.scale(scale);
                  canvas.translate(-shardCenterX, -shardCenterY);
                  canvas.snapPiece(poly(shard), this.screenWidth, this.screenHeight, 1.0F);
                  if (elapsedAnimationTime < 0.35F) {
                     canvas.strokePoly(
                        poly(shard), 1.2F, Theme.withAlpha(Theme.mix(this.activeTheme.accent, -1, 0.6F), 0.9F * (1.0F - elapsedAnimationTime / 0.35F) * Math.min(1.0F, elapsedAnimationTime * 30.0F))
                     );
                  }

                  canvas.restore();
               }

               if (elapsedAnimationTime < 0.4F) {
                  canvas.glow(originX, originY, 40.0F + 500.0F * elapsedAnimationTime, Theme.withAlpha(Theme.mix(this.activeTheme.accent, -1, 0.5F), 0.55F * (1.0F - elapsedAnimationTime / 0.4F)));
               }
               break;
            case "Crumble":
               for (float[] shard : this.closeAnimationShards) {
                  int metadataOffset = 1 + 2 * (int)shard[0];
                  float shardCenterX = shard[metadataOffset];
                  float shardCenterY = shard[metadataOffset + 1];
                  float randomX = shard[metadataOffset + 2];
                  float randomY = shard[metadataOffset + 3];
                  float randomRotation = shard[metadataOffset + 4];
                  float normalizedShardIndex = shard[metadataOffset + 5];
                  float shardDelay = (1.0F - normalizedShardIndex) * 0.42F + randomX * 0.14F;
                  float fallProgress = Math.max(0.0F, elapsedAnimationTime - shardDelay);
                  float impactJitter = fallProgress == 0.0F && elapsedAnimationTime > shardDelay - 0.12F ? (float)Math.sin(this.elapsedTimeSeconds * 70.0F + randomY * 20.0F) * 1.6F : 0.0F;
                  float horizontalOffset = (randomY - 0.5F) * 70.0F * fallProgress + impactJitter;
                  float verticalOffset = 1200.0F * fallProgress * fallProgress;
                  float rotation = (randomRotation - 0.5F) * 3.2F * fallProgress;
                  canvas.save();
                  canvas.alpha(Math.min(fadeProgress, 1.0F - Anim.ease((fallProgress - 0.35F) / 0.35F)));
                  canvas.translate(shardCenterX + horizontalOffset, shardCenterY + verticalOffset);
                  canvas.rotate(rotation);
                  canvas.translate(-shardCenterX, -shardCenterY);
                  canvas.snapPiece(poly(shard), this.screenWidth, this.screenHeight, 1.0F);
                  canvas.restore();
               }
               break;
            case "Slice":
               int pieceIndex = 0;

               for (float[] shard : this.closeAnimationShards) {
                  int metadataOffset = 1 + 2 * (int)shard[0];
                  float direction = pieceIndex++ % 2 == 0 ? -1.0F : 1.0F;
                  float pieceProgress = Math.max(0.0F, elapsedAnimationTime - shard[metadataOffset + 5] * 0.16F);
                  float horizontalOffset = direction * (2600.0F * pieceProgress * pieceProgress + 40.0F * pieceProgress);
                  canvas.save();
                  canvas.alpha(1.0F - Anim.ease(closeProgress * 1.1F - 0.1F));
                  canvas.translate(horizontalOffset, 0.0F);
                  canvas.snapPiece(poly(shard), this.screenWidth, this.screenHeight, 1.0F);
                  canvas.restore();
               }

               if (closeProgress < 0.3F) {
                  for (int sliceLineIndex = 1; sliceLineIndex < 14; sliceLineIndex++) {
                     float sliceLineY = this.windowY + this.windowHeight * sliceLineIndex / 14.0F;
                     canvas.line(this.windowX, sliceLineY, this.windowX + this.windowWidth, sliceLineY, 1.2F, Theme.withAlpha(this.activeTheme.accent, 0.7F * (1.0F - closeProgress / 0.3F)));
                  }
               }
               break;
            case "Implode":
               float averageProgress = 0.0F;

               for (float[] shard : this.closeAnimationShards) {
                  int metadataOffset = 1 + 2 * (int)shard[0];
                  float shardCenterX = shard[metadataOffset];
                  float shardCenterY = shard[metadataOffset + 1];
                  float randomX = shard[metadataOffset + 2];
                  float randomRotation = shard[metadataOffset + 4];
                  float implodeProgress = Anim.ease(Math.min(1.0F, Math.max(0.0F, (closeProgress - randomX * 0.15F) / 0.7F)));
                  float squaredProgress = implodeProgress * implodeProgress;
                  float translatedX = shardCenterX + (this.windowCenterX - shardCenterX) * squaredProgress;
                  float translatedY = shardCenterY + (this.windowCenterY - shardCenterY) * squaredProgress;
                  float rotation = (2.5F + 3.0F * randomRotation) * squaredProgress * (randomX < 0.5F ? -1 : 1);
                  canvas.save();
                  canvas.alpha(1.0F - Anim.ease((implodeProgress - 0.75F) / 0.25F));
                  canvas.translate(translatedX, translatedY);
                  canvas.rotate(rotation);
                  canvas.scale(Math.max(0.01F, 1.0F - implodeProgress));
                  canvas.translate(-shardCenterX, -shardCenterY);
                  canvas.snapPiece(poly(shard), this.screenWidth, this.screenHeight, 1.0F);
                  canvas.restore();
                  averageProgress += implodeProgress;
               }

               averageProgress /= Math.max(1, this.closeAnimationShards.length);
               float endingProgress = Math.max(0.0F, (closeProgress - 0.82F) / 0.18F);
               canvas.glow(
                  this.windowCenterX, this.windowCenterY, 20.0F + 70.0F * averageProgress + 260.0F * endingProgress, Theme.withAlpha(Theme.mix(this.activeTheme.accent, -1, 0.3F), 0.7F * averageProgress * (1.0F - endingProgress))
               );
               if (endingProgress > 0.0F) {
                  canvas.ring(this.windowCenterX, this.windowCenterY, 10.0F + 300.0F * endingProgress, 2.0F, Theme.withAlpha(this.activeTheme.accent, 0.8F * (1.0F - endingProgress)));
               }
               break;
            case "CRT":
               float[] shard = this.closeAnimationShards[0];
               float verticalProgress = Anim.ease(Math.min(1.0F, closeProgress / 0.5F));
               float horizontalProgress = Anim.ease(Math.max(0.0F, (closeProgress - 0.5F) / 0.32F));
               float verticalScale = Math.max(0.006F, 1.0F - verticalProgress);
               float horizontalScale = Math.max(0.004F, (1.0F + 0.06F * verticalProgress) * (1.0F - horizontalProgress));
               canvas.save();
               canvas.translate(this.windowCenterX, this.windowCenterY);
               canvas.scale2(horizontalScale, verticalScale);
               canvas.translate(-this.windowCenterX, -this.windowCenterY);
               if (closeProgress < 0.82F) {
                  canvas.snapPiece(poly(shard), this.screenWidth, this.screenHeight, 1.0F);
                  canvas.rect(this.windowX, this.windowY, this.windowWidth, this.windowHeight, this.windowCornerRadius(), Theme.withAlpha(-1, 0.9F * verticalProgress));
               }

               canvas.restore();
               if (closeProgress > 0.4F && closeProgress < 0.85F) {
                  canvas.line(this.windowCenterX - this.windowWidth / 2.0F * horizontalScale, this.windowCenterY, this.windowCenterX + this.windowWidth / 2.0F * horizontalScale, this.windowCenterY, 3.0F, Theme.withAlpha(-1, 0.9F));
               }

               float glowProgress = Math.max(0.0F, (closeProgress - 0.7F) / 0.3F);
               if (closeProgress > 0.6F) {
                  canvas.glow(this.windowCenterX, this.windowCenterY, 26.0F * (1.0F - glowProgress) + 6.0F, Theme.withAlpha(-1, 0.9F * (1.0F - glowProgress)));
               }
               break;
            default:
               canvas.save();
               canvas.alpha(1.0F - Anim.ease(closeProgress));
               canvas.translate(this.windowCenterX, this.windowCenterY);
               canvas.scale(1.0F - 0.06F * Anim.ease(closeProgress));
               canvas.translate(-this.windowCenterX, -this.windowCenterY);
               canvas.snapPiece(poly(this.closeAnimationShards[0]), this.screenWidth, this.screenHeight, 1.0F);
               canvas.restore();
         }
      } else {
         canvas.save();
         canvas.alpha(1.0F - Anim.ease(closeProgress));
         canvas.translate(this.windowCenterX, this.windowCenterY);
         canvas.scale(1.0F - 0.06F * Anim.ease(closeProgress));
         canvas.translate(-this.windowCenterX, -this.windowCenterY);
         this.drawWindow(canvas);
         canvas.restore();
      }
   }

   private float nameBar(Canvas canvas, float x, float y, float width, String placeholder, String buttonLabel, Consumer<String> onSubmit) {
      float inputWidth = Math.min(320.0F, width - 200.0F);
      boolean focused = this.focused == this.nameField;
      float focusProgress = this.animation.to("nameField", focused ? 1.0F : 0.0F, 14.0F);
      canvas.rect(x, y, inputWidth, 34.0F, this.controlCornerRadius() + 1.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.05F), 0.85F));
      canvas.stroke(x, y, inputWidth, 34.0F, this.controlCornerRadius() + 1.0F, 1.0F, Theme.mix(Theme.withAlpha(this.activeTheme.border, 0.9F), this.activeTheme.accent, focusProgress));
      String nameText = this.nameField.text;
      canvas.text(
         "inter", 12.5F, x + 13.0F, y + 17.0F, 17, nameText.isEmpty() && !focused ? this.activeTheme.muted : this.activeTheme.text, nameText.isEmpty() && !focused ? placeholder : nameText
      );
      if (focused) {
         this.caret(canvas, "inter", 12.5F, x + 13.0F, y + 17.0F, this.nameField);
      }

      Runnable submit = () -> {
         String enteredName = this.nameField.text.trim();
         if (enteredName.isEmpty()) {
            this.toast("Type a name first");
         } else {
            onSubmit.accept(enteredName);
            this.nameField.set("");
            this.focused = null;
         }
      };
      this.hit(x, y, inputWidth, 34.0F, () -> this.focus(this.nameField, null), null);
      float buttonWidth = canvas.textWidth("inter-sb", 12.0F, buttonLabel) + 32.0F;
      this.button(canvas, "namebar:" + buttonLabel, x + inputWidth + 10.0F, y + 2.0F, buttonWidth, 30.0F, buttonLabel, true, submit);
      if (focused) {
         this.focusCommit = null;
      }

      return y + 50.0F;
   }

   private void button(Canvas canvas, String buttonId, float x, float y, float width, float height, String label, boolean primary, Runnable onClick) {
      float hoverProgress = this.animation.to("btn:" + buttonId, this.containsPoint(x, y, width, height) ? 1.0F : 0.0F, 16.0F);
      if (primary) {
         canvas.shadow(x, y + 2.0F, width, height, this.controlCornerRadius() + 1.0F, 12.0F + 6.0F * hoverProgress, Theme.withAlpha(this.activeTheme.accent, 0.35F + 0.2F * hoverProgress));
         canvas.gradient(x, y, width, height, this.controlCornerRadius() + 1.0F, Theme.mix(this.activeTheme.accent, -1, 0.08F * hoverProgress), this.activeTheme.accent2, true);
         canvas.text("inter-sb", 12.0F, x + width / 2.0F, y + height / 2.0F, 18, Theme.onColor(this.activeTheme.accent), label);
      } else {
         canvas.rect(x, y, width, height, this.controlCornerRadius() + 1.0F, Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.06F + 0.05F * hoverProgress), 0.85F));
         canvas.stroke(x, y, width, height, this.controlCornerRadius() + 1.0F, 1.0F, Theme.mix(Theme.withAlpha(this.activeTheme.border, 0.9F), this.activeTheme.accent, hoverProgress));
         canvas.text("inter-med", 12.0F, x + width / 2.0F, y + height / 2.0F, 18, this.activeTheme.text, label);
      }

      this.hit(x, y, width, height, onClick, null);
   }

   private float listRow(
      Canvas canvas,
      String rowId,
      float x,
      float y,
      float width,
      int rowIndex,
      float animationProgress,
      String title,
      String badge,
      String[] actionLabels,
      ClickGui.IntAction onAction,
      boolean selected
   ) {
      float rowHeight = 52.0F;
      float appearProgress = Anim.easeOutCubic((animationProgress - 0.025F * Math.min(rowIndex, 14)) / 0.32F);
      float hoverProgress = this.animation.to("lr:" + rowId, this.containsPoint(x, y, width, rowHeight) ? 1.0F : 0.0F, 14.0F);
      canvas.save();
      canvas.alpha(appearProgress);
      canvas.translate((1.0F - appearProgress) * 16.0F, 0.0F);
      if (selected) {
         canvas.shadow(x, y, width, rowHeight, this.getNumericSetting("Card Rounding", 14.0), 16.0F, Theme.withAlpha(this.activeTheme.accent, 0.2F));
      }

      canvas.rect(x, y, width, rowHeight, this.getNumericSetting("Card Rounding", 14.0), Theme.withAlpha(Theme.mix(this.activeTheme.backgroundColor, this.activeTheme.text, 0.035F + 0.025F * hoverProgress), 0.62F));
      if (selected) {
         canvas.gradient(x, y, width * 0.5F, rowHeight, this.getNumericSetting("Card Rounding", 14.0), Theme.withAlpha(this.activeTheme.accent, 0.16F), Theme.withAlpha(this.activeTheme.accent, 0.0F), true);
      }

      canvas.stroke(
         x,
         y,
         width,
         rowHeight,
         this.getNumericSetting("Card Rounding", 14.0),
         1.0F,
         selected ? Theme.withAlpha(this.activeTheme.accent, 0.55F) : Theme.withAlpha(this.activeTheme.border, 0.55F + 0.2F * hoverProgress)
      );
      canvas.text("inter-sb", 13.5F, x + 18.0F, y + rowHeight / 2.0F, 17, this.activeTheme.text, title);
      if (badge != null) {
         float badgeWidth = canvas.textWidth("inter-sb", 9.5F, badge) + 14.0F;
         float badgeX = x + 26.0F + canvas.textWidth("inter-sb", 13.5F, title);
         canvas.rect(badgeX, y + rowHeight / 2.0F - 9.0F, badgeWidth, 18.0F, 9.0F, Theme.withAlpha(this.activeTheme.accent, 0.2F));
         canvas.text("inter-sb", 9.5F, badgeX + badgeWidth / 2.0F, y + rowHeight / 2.0F, 18, this.activeTheme.accent, badge);
      }

      float actionX = x + width - 14.0F;

      for (int actionIndex = actionLabels.length - 1; actionIndex >= 0; actionIndex--) {
         String actionLabel = actionLabels[actionIndex];
         boolean destructive = actionLabel.equals("Delete") || actionLabel.equals("Remove");
         boolean confirmationPending = (destructive
                  ? (
                     rowId.startsWith("srv:")
                        ? "srvdel:" + rowId.substring(4)
                        : (rowId.startsWith("bind:") ? "bdel:" + rowId.substring(5) : "del:" + rowId.substring(5))
                  )
                  : (actionLabel.equals("Overwrite") ? (rowId.startsWith("bind:") ? "bow:" + rowId.substring(5) : "ow:" + rowId.substring(5)) : ""))
               .equals(this.confirmationId)
            && this.elapsedTimeSeconds - this.confirmationTime < 2.5F;
         String actionButtonLabel = confirmationPending ? "Sure?" : actionLabel;
         float actionWidth = canvas.textWidth("inter-med", 11.5F, actionButtonLabel) + 24.0F;
         actionX -= actionWidth;
         float actionHoverProgress = this.animation.to("lrb:" + rowId + actionLabel, this.containsPoint(actionX, y + rowHeight / 2.0F - 14.0F, actionWidth, 28.0F) ? 1.0F : 0.0F, 16.0F);
         int actionColor = destructive ? -43920 : (actionIndex == 0 ? this.activeTheme.accent : this.activeTheme.text);
         canvas.rect(actionX, y + rowHeight / 2.0F - 14.0F, actionWidth, 28.0F, this.controlCornerRadius(), Theme.withAlpha(actionColor, (confirmationPending ? 0.3F : 0.08F) + 0.12F * actionHoverProgress));
         canvas.stroke(actionX, y + rowHeight / 2.0F - 14.0F, actionWidth, 28.0F, this.controlCornerRadius(), 1.0F, Theme.withAlpha(actionColor, 0.25F + 0.4F * actionHoverProgress));
         canvas.text(
            "inter-med",
            11.5F,
            actionX + actionWidth / 2.0F,
            y + rowHeight / 2.0F,
            18,
            !destructive && actionIndex != 0 ? this.activeTheme.text : Theme.mix(actionColor, this.activeTheme.text, 0.25F),
            actionButtonLabel
         );
         int selectedActionIndex = actionIndex;
         this.hit(actionX, y + rowHeight / 2.0F - 14.0F, actionWidth, 28.0F, () -> onAction.run(selectedActionIndex), null);
         actionX -= 8.0F;
      }

      canvas.restore();
      return y + rowHeight + 10.0F;
   }

   private float empty(Canvas canvas, float x, float y, float width, String message) {
      canvas.text("inter-med", 12.5F, x + width / 2.0F, y + 40.0F, 18, this.activeTheme.muted, message);
      return y + 90.0F;
   }

   private void confirm(String confirmationKey, Runnable action) {
      if (confirmationKey.equals(this.confirmationId) && this.elapsedTimeSeconds - this.confirmationTime < 2.5F) {
         this.confirmationId = null;
         action.run();
      } else {
         this.confirmationId = confirmationKey;
         this.confirmationTime = this.elapsedTimeSeconds;
      }
   }

   void toast(String message) {
      this.toasts.add(new ClickGui.Toast(message, this.elapsedTimeSeconds));
      if (this.toasts.size() > 4) {
         this.toasts.remove(0);
      }
   }

   private void drawToasts(Canvas canvas) {
      this.toasts.removeIf(expiredToast -> this.elapsedTimeSeconds - expiredToast.createdAtSeconds() > 2.6F);
      float toastY = this.screenHeight - 40.0F;

      for (int toastIndex = this.toasts.size() - 1; toastIndex >= 0; toastIndex--) {
         ClickGui.Toast toast = this.toasts.get(toastIndex);
         float toastAge = this.elapsedTimeSeconds - toast.createdAtSeconds();
         float entryProgress = Anim.easeOutBack(Math.min(1.0F, toastAge / 0.3F));
         float exitProgress = 1.0F - Anim.ease((toastAge - 2.2F) / 0.4F);
         float opacity = Math.min(entryProgress, exitProgress);
         float toastWidth = canvas.textWidth("inter-med", 12.5F, toast.text()) + 46.0F;
         float toastX = this.screenWidth / 2.0F - toastWidth / 2.0F;
         float toastTop = toastY + (1.0F - entryProgress) * 20.0F;
         canvas.save();
         canvas.alpha(Math.max(0.0F, opacity));
         canvas.shadow(toastX, toastTop, toastWidth, 32.0F, 16.0F, 18.0F, Theme.withAlpha(-16777216, 0.5F));
         canvas.glass(toastX, toastTop, toastWidth, 32.0F, 16.0F, 1.0F);
         canvas.rect(toastX, toastTop, toastWidth, 32.0F, 16.0F, Theme.withAlpha(this.activeTheme.surface, 0.9F));
         canvas.stroke(toastX, toastTop, toastWidth, 32.0F, 16.0F, 1.0F, Theme.withAlpha(this.activeTheme.accent, 0.5F));
         canvas.glow(toastX + 18.0F, toastTop + 16.0F, 12.0F, Theme.withAlpha(this.activeTheme.accent, 0.6F));
         canvas.circle(toastX + 18.0F, toastTop + 16.0F, 4.0F, this.activeTheme.accent);
         canvas.text("inter-med", 12.5F, toastX + 30.0F, toastTop + 16.0F, 17, this.activeTheme.text, toast.text());
         canvas.restore();
         toastY -= 40.0F * opacity;
      }
   }

   private void hoverTip(String key, String text) {
      if (!key.equals(this.tipKey)) {
         this.tipKey = key;
         this.hoverStartTime = this.elapsedTimeSeconds;
      }

      this.tipText = text;
   }

   private void hoverSinceReset(String key) {
      if (key.equals(this.tipKey)) {
         this.tipKey = null;
      }
   }

   private void drawTooltip(Canvas canvas) {
      if (this.tipKey != null && this.tipText != null && this.popup == null) {
         float hoverDuration = this.elapsedTimeSeconds - this.hoverStartTime;
         String tooltipText = this.tipText;
         this.tipText = null;
         if (!(hoverDuration < 0.55F)) {
            float opacity = Anim.ease((hoverDuration - 0.55F) / 0.2F);
            float maximumTextWidth = 300.0F;
            List<String> lines = this.wrap(canvas, "inter", 11.5F, tooltipText, maximumTextWidth);
            float textWidth = 0.0F;

            for (String line : lines) {
               textWidth = Math.max(textWidth, canvas.textWidth("inter", 11.5F, line));
            }

            textWidth += 22.0F;
            float tooltipHeight = lines.size() * 16 + 14;
            float tooltipX = Math.min(this.mouseScreenX + 14.0F, this.screenWidth - textWidth - 8.0F);
            float tooltipY = Math.min(this.mouseScreenY + 18.0F, this.screenHeight - tooltipHeight - 8.0F);
            canvas.save();
            canvas.alpha(opacity);
            canvas.shadow(tooltipX, tooltipY, textWidth, tooltipHeight, 9.0F, 14.0F, Theme.withAlpha(-16777216, 0.5F));
            canvas.rect(tooltipX, tooltipY, textWidth, tooltipHeight, 9.0F, Theme.withAlpha(Theme.mix(this.activeTheme.surface, this.activeTheme.backgroundColor, 0.4F), 0.97F));
            canvas.stroke(tooltipX, tooltipY, textWidth, tooltipHeight, 9.0F, 1.0F, Theme.withAlpha(this.activeTheme.border, 0.9F));

            for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
               canvas.text("inter", 11.5F, tooltipX + 11.0F, tooltipY + 15.0F + lineIndex * 16, 17, this.activeTheme.text, lines.get(lineIndex));
            }

            canvas.restore();
         }
      } else {
         this.tipKey = null;
      }
   }

   private void focus(TextField textField, Runnable commitAction) {
      this.focused = textField;
      this.focusCommit = commitAction;
      if (textField == this.search || textField == this.nameField || textField == this.addField || this.popup != null && textField == this.popup.filter && !this.popup.color) {
         this.focusedControlId = null;
      }
   }

   private void applyListen(String bindingName) {
      if (this.listenSetting != null) {
         this.setSettingValue(this.listenModule, this.listenSetting, bindingName);
      } else if (this.listenModule != null) {
         String bindMode = this.store.bindMode(this.listenModule);
         this.store.setBind(this.listenModule, "NONE".equals(bindingName) ? null : bindingName, bindMode == null ? "toggle" : bindMode);
         this.toast("NONE".equals(bindingName) ? this.listenModule + " unbound" : this.listenModule + " → " + bindingName);
      }

      this.listenModule = null;
      this.listenSetting = null;
   }

   private void caret(Canvas canvas, String font, float fontSize, float x, float y, TextField textField) {
      if ((int)(this.elapsedTimeSeconds * 2.2F) % 2 != 1) {
         float caretX = x + canvas.textWidth(font, fontSize, textField.text.substring(0, Math.min(textField.caret, textField.text.length())));
         if (textField.allSelected && !textField.text.isEmpty()) {
            float selectionWidth = canvas.textWidth(font, fontSize, textField.text);
            canvas.rect(x - 1.0F, y - fontSize * 0.7F, selectionWidth + 2.0F, fontSize * 1.4F, 3.0F, Theme.withAlpha(this.activeTheme.accent, 0.3F));
         } else {
            canvas.rect(caretX, y - fontSize * 0.62F, 1.4F, fontSize * 1.24F, 0.7F, this.activeTheme.accent);
         }
      }
   }

   private void hit(float x, float y, float width, float height, Runnable clickAction, Runnable rightClickAction) {
      this.hit(x, y, width, height, clickAction, rightClickAction, null);
   }

   private void hit(float x, float y, float width, float height, Runnable clickAction, Runnable rightClickAction, Consumer<Float> scrollAction) {
      this.hitRegions.add(new ClickGui.Hit(x, y, width, height, this.clipX, this.clipY, this.clipWidth, this.clipHeight, this.layer, clickAction, rightClickAction, scrollAction));
   }

   private ClickGui.Hit hitAt(float mouseX, float mouseY) {
      ClickGui.Hit topmostHit = null;

      for (ClickGui.Hit hit : this.hitRegions) {
         if (hit.contains(mouseX, mouseY) && (topmostHit == null || hit.layer() >= topmostHit.layer())) {
            topmostHit = hit;
         }
      }

      return topmostHit;
   }

   private void clip(float x, float y, float width, float height) {
      this.clipX = x;
      this.clipY = y;
      this.clipWidth = width;
      this.clipHeight = height;
   }

   private void intersectClip(float x, float y, float width, float height) {
      float intersectionLeft = Math.max(this.clipX, x);
      float intersectionTop = Math.max(this.clipY, y);
      float intersectionRight = Math.min(this.clipX + this.clipWidth, x + width);
      float intersectionBottom = Math.min(this.clipY + this.clipHeight, y + height);
      this.clip(
         intersectionLeft,
         intersectionTop,
         Math.max(0.0F, intersectionRight - intersectionLeft),
         Math.max(0.0F, intersectionBottom - intersectionTop)
      );
   }

   private void noClip() {
      this.clip(-1000000.0F, -1000000.0F, 2000000.0F, 2000000.0F);
   }

   private boolean containsPoint(float x, float y, float width, float height) {
      return this.layer == 0 && this.isInsidePopup(this.mouseWindowX, this.mouseWindowY)
         ? false
         : this.mouseWindowX >= x
            && this.mouseWindowY >= y
            && this.mouseWindowX <= x + width
            && this.mouseWindowY <= y + height
            && this.mouseWindowX >= this.clipX
            && this.mouseWindowY >= this.clipY
            && this.mouseWindowX <= this.clipX + this.clipWidth
            && this.mouseWindowY <= this.clipY + this.clipHeight;
   }

   private Object getSettingValue(String moduleName, String settingName) {
      Object storedValue = "Click GUI".equals(moduleName) ? this.store.gui(settingName) : this.store.value(moduleName, settingName);
      if (storedValue == null && "Click GUI".equals(moduleName)) {
         for (GuiData.Setting setting : ALL_GUI_SETTINGS) {
            if (setting.name.equals(settingName)) {
               return setting.defaultValue();
            }
         }
      }

      return storedValue;
   }

   private void setSettingValue(String moduleName, String settingName, Object value) {
      if ("Click GUI".equals(moduleName)) {
         this.store.setGui(settingName, value);
         if ("GUI".equals(settingName) && "Web".equals(value)) {
            this.toast("Right Shift now opens the web GUI");
         }

         if ("GUI".equals(settingName) && "ClickGUI".equals(value)) {
            this.toast("Web GUI locked while the ClickGUI is in use");
         }
      } else {
         this.store.setValue(moduleName, settingName, value);
      }
   }

   private boolean visible(String moduleName, GuiData.Setting setting) {
      Map<String, Object> metadata = setting.metadata;
      if (metadata == null) {
         return true;
      } else if (metadata.get("showifOr") instanceof List<?> showIfOr && showIfOr.size() >= 2 && showIfOr.get(1) instanceof List<?> allowedValues) {
         String currentValue = String.valueOf(this.curOrDefault(moduleName, String.valueOf(showIfOr.get(0))));

         for (Object allowedValue : allowedValues) {
            if (currentValue.equals(jsStr(allowedValue))) {
               return true;
            }
         }

         return false;
      } else if (metadata.get("showif2") instanceof List<?> showIfBoth && showIfBoth.size() >= 4) {
         return match(this.curOrDefault(moduleName, String.valueOf(showIfBoth.get(0))), showIfBoth.get(1))
            && match(this.curOrDefault(moduleName, String.valueOf(showIfBoth.get(2))), showIfBoth.get(3));
      } else {
         return metadata.get("showif") instanceof List<?> showIf && showIf.size() >= 2
            ? match(this.curOrDefault(moduleName, String.valueOf(showIf.get(0))), showIf.get(1))
            : true;
      }
   }

   private Object curOrDefault(String moduleName, String settingName) {
      Object currentValue = this.getSettingValue(moduleName, settingName);
      if (currentValue != null) {
         return currentValue;
      } else {
         GuiData.Module module = this.guiData.modules.get(moduleName);

         for (GuiData.Setting setting : module != null ? module.settings : ("Click GUI".equals(moduleName) ? ALL_GUI_SETTINGS : List.<GuiData.Setting>of())) {
            if (setting.name.equals(settingName)) {
               return setting.defaultValue();
            }
         }

         return null;
      }
   }

   private static boolean match(Object actualValue, Object expectedValue) {
      if (expectedValue instanceof Boolean expectedBoolean) {
         return actualValue instanceof Boolean ? (Boolean)actualValue == expectedBoolean : String.valueOf(expectedBoolean).equals(String.valueOf(actualValue));
      } else {
         return jsStr(expectedValue).equals(jsStr(actualValue));
      }
   }

   private static String jsStr(Object value) {
      return value instanceof Double numberValue && numberValue == Math.rint(numberValue) && !Double.isInfinite(numberValue) ? String.valueOf(numberValue.longValue()) : String.valueOf(value);
   }

   private int resolveColor(String colorName) {
      if ("theme".equals(colorName)) {
         return this.activeTheme.accent & 16777215;
      } else {
         return "theme2".equals(colorName) ? this.activeTheme.accent2 & 16777215 : Theme.hex(colorName, 16777215);
      }
   }

   static String display(String value) {
      if (value == null) {
         return "";
      } else if ("none".equals(value)) {
         return "None";
      } else if ("default".equals(value)) {
         return "Default";
      } else {
         return value.startsWith("custom_") ? "Custom " + value.substring(7, Math.min(value.length(), 13)) : value;
      }
   }

   static double snap(double value, double step, double origin) {
      return step <= 0.0 ? value : Math.round((Math.round((value - origin) / step) * step + origin) * 1000000.0) / 1000000.0;
   }

   static String fmt(double value, double step) {
      if (!(step >= 1.0) && (!(step <= 0.0) || value != Math.rint(value))) {
         int decimalPlaces = step <= 0.0 ? 2 : Math.max(0, Math.min(4, (int)Math.ceil(-Math.log10(step) - 1.0E-9)));
         return String.format(Locale.ROOT, "%." + decimalPlaces + "f", value);
      } else {
         return String.valueOf(Math.round(value));
      }
   }

   static double num(Object value, double defaultValue) {
      if (value instanceof Number numberValue) {
         return numberValue.doubleValue();
      } else {
         if (value instanceof String stringValue) {
            try {
               return Double.parseDouble(stringValue);
            } catch (NumberFormatException parseFailure) {
            }
         }

         return defaultValue;
      }
   }

   static boolean bool(Object value, boolean defaultValue) {
      if (value instanceof Boolean booleanValue) {
         return booleanValue;
      } else {
         return value instanceof String stringValue ? "true".equalsIgnoreCase(stringValue) : defaultValue;
      }
   }

   static String str(Object value, String defaultValue) {
      return value == null ? defaultValue : jsStr(value);
   }

   static List<String> list(Object value, Object fallbackValue) {
      Object selectedValue = value != null ? value : fallbackValue;
      ArrayList<String> values = new ArrayList<>();
      if (selectedValue instanceof List<?> selectedOptions) {
         for (Object option : selectedOptions) {
            if (option != null) {
               values.add(String.valueOf(option));
            }
         }
      }

      return values;
   }

   private String ellipsize(Canvas canvas, String font, float fontSize, String text, float maxWidth) {
      if (text == null) {
         return "";
      } else if (maxWidth <= 10.0F) {
         return "";
      } else if (canvas.textWidth(font, fontSize, text) <= maxWidth) {
         return text;
      } else {
         int low = 0;
         int high = text.length();

         while (low < high) {
            int candidateLength = (low + high + 1) / 2;
            if (canvas.textWidth(font, fontSize, text.substring(0, candidateLength) + "…") <= maxWidth) {
               low = candidateLength;
            } else {
               high = candidateLength - 1;
            }
         }

         return text.substring(0, low).trim() + "…";
      }
   }

   private List<String> wrap(Canvas canvas, String font, float fontSize, String text, float maxWidth) {
      ArrayList<String> lines = new ArrayList<>();
      StringBuilder currentLine = new StringBuilder();

      for (String word : text.split(" ")) {
         String candidateLine = currentLine.length() == 0 ? word : currentLine + " " + word;
         if (canvas.textWidth(font, fontSize, candidateLine) > maxWidth && currentLine.length() > 0) {
            lines.add(currentLine.toString());
            currentLine = new StringBuilder(word);
         } else {
            currentLine = new StringBuilder(candidateLine);
         }

         if (lines.size() >= 8) {
            break;
         }
      }

      if (currentLine.length() > 0 && lines.size() < 9) {
         lines.add(currentLine.toString());
      }

      return lines;
   }

   static {
      section(
         "General",
         def("GUI", "select", List.of("Web", "ClickGUI"), "ClickGUI"),
         def("Scale", "range", List.of(0.7, 1.4, 1.0, 0.05), null),
         def("Animation Speed", "range", List.of(0.5, 2.0, 1.0, 0.05), null),
         def("Show Descriptions", "check", true, null),
         def("Page Title", "check", true, null),
         def("Smooth Text", "check", true, null)
      );
      section(
         "Window",
         def("Window Width", "range", List.of(700.0, 1400.0, 1000.0, 10.0), null),
         def("Window Height", "range", List.of(440.0, 900.0, 650.0, 10.0), null),
         def("Rounding", "range", List.of(0.0, 28.0, 16.0, 1.0), null),
         def("Sidebar Width", "range", List.of(170.0, 280.0, 210.0, 2.0), null),
         def("Panel Opacity", "range", List.of(0.3, 1.0, 0.82, 0.01), null),
         def("Border Width", "range", List.of(0.0, 3.0, 1.2, 0.1), null),
         def("Border Opacity", "range", List.of(0.0, 1.0, 0.55, 0.05), null),
         def("Shadow", "range", List.of(0.0, 1.5, 1.0, 0.05), null),
         def("Accent Glow", "check", true, null),
         def("Frosted Panels", "check", true, null)
      );
      section("Logo", def("Logo Tint", "select", List.of("Accent", "Accent 2", "Text", "Original"), "Accent"), def("Logo Glow", "check", true, null));
      section(
         "Modules",
         def("Card Style", "select", List.of("Filled", "Outline", "Flat"), "Filled"),
         def("Card Rounding", "range", List.of(0.0, 24.0, 14.0, 1.0), null),
         def("Card Spacing", "range", List.of(0.0, 24.0, 10.0, 1.0), null),
         def("Card Opacity", "range", List.of(0.0, 1.0, 0.62, 0.01), null),
         def("Enabled Style", "select", List.of("Glow", "Tint", "Text", "None"), "Glow"),
         def("Ripple", "check", true, null),
         def("Hover Lift", "check", true, null)
      );
      section(
         "Controls",
         def("Control Rounding", "range", List.of(0.0, 14.0, 9.0, 1.0), null),
         def("Switch Style", "select", List.of("Pill", "Square", "Minimal"), "Pill"),
         def("Slider Style", "select", List.of("Pill", "Minimal", "Classic"), "Pill")
      );
      section(
         "Background",
         def("Background", "select", List.of("Aurora", "Nebula", "Waves", "Solid", "None"), "Aurora"),
         def("Blur", "range", List.of(0.0, 4.0, 3.0, 1.0), null),
         def("Blur Area", "select", List.of("Everywhere", "Window Only"), "Everywhere"),
         def("Background Dim", "range", List.of(0.0, 0.9, 0.42, 0.01), null, Map.of("showifOr", List.of("Background", List.<String>of(BACKGROUND_OPTIONS))))
      );
      section(
         "Animations",
         def("Open Animation", "select", List.of("Fade", "Pop", "Slide", "Zoom", "CRT"), "Fade"),
         def("Close Animation", "select", List.of("Fade", "Shatter", "Crumble", "Slice", "Implode", "CRT"), "Fade"),
         def("Theme Transition", "select", List.of("Fade", "Ripple", "Wipe", "None"), "Fade"),
         def("Page Transition", "select", List.of("Slide", "Fade", "None"), "Slide")
      );
   }

   interface Ctl {
      float draw(float x, float y, float width);
   }

   record Hit(
      float x,
      float y,
      float width,
      float height,
      float clipX,
      float clipY,
      float clipWidth,
      float clipHeight,
      int layer,
      Runnable clickAction,
      Runnable rightClickAction,
      Consumer<Float> scrollAction
   ) {

      boolean contains(float mouseX, float mouseY) {
         return mouseX >= this.x
            && mouseY >= this.y
            && mouseX <= this.x + this.width
            && mouseY <= this.y + this.height
            && mouseX >= this.clipX
            && mouseY >= this.clipY
            && mouseX <= this.clipX + this.clipWidth
            && mouseY <= this.clipY + this.clipHeight;
      }
   }

   interface IntAction {
      void run(int value);
   }

   final class Pop {
      final String id;
      final boolean color;
      float x;
      float y;
      float width;
      float height;
      List<String> options;
      String current;
      Consumer<String> selectionCallback;
      String module;
      String settingName;
      float scrollY;
      float scrollTarget;
      final float openedAt;
      final TextField filter;
      float[] hsv;

      Pop(String popupId, boolean colorPicker) {
         this.scrollY = 0.0F;
         this.scrollTarget = 0.0F;
         this.openedAt = ClickGui.this.elapsedTimeSeconds;
         this.filter = new TextField(24);
         this.id = popupId;
         this.color = colorPicker;
      }
   }

   record Ripple(String moduleName, float x, float y, float startTimeSeconds) {
   }

   record Toast(String text, float createdAtSeconds) {
   }
}
