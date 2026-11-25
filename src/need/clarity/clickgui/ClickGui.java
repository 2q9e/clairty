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
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import need.clarity.config.ConfigFiles;

public final class ClickGui {
   public static final String GUI_MODULE = "Click GUI";
   static final String[] SPECIAL = new String[]{"Themes", "Profiles", "Binds", "Servers", "GUI"};
   static final LinkedHashMap<String, List<GuiData$Setting>> GUI_SECTIONS = new LinkedHashMap<>();
   static final List<GuiData$Setting> GUI_SETTINGS = new ArrayList<>();
   static final String[] BG_ON = new String[]{"Aurora", "Nebula", "Waves", "Solid"};
   private static String lastPage;
   final GuiData data;
   final GuiStore store;
   final Anim an = new Anim();
   Theme th = Theme.from(Map.of());
   float sw;
   float sh;
   float mx = -9999.0F;
   float my = -9999.0F;
   float wx;
   float wy;
   float ww;
   float wh;
   float winScale = 1.0F;
   float winCx;
   float winCy;
   float wmx;
   float wmy;
   long lastNanos = 0L;
   float time = 0.0F;
   float open = 0.0F;
   boolean closing = false;
   boolean closed = false;
   String page;
   float pageSwitchAt = 0.0F;
   final TextField search = new TextField(48);
   TextField focused;
   Runnable focusCommit;
   String listenModule;
   String listenSetting;
   final Set<String> expanded = new HashSet<>();
   final Set<String> collapsedSections = new HashSet<>();
   final Map<String, Float> measured = new HashMap<>();
   final Map<String, float[]> scroll = new HashMap<>();
   Consumer<Float> drag;
   Consumer<float[]> drag2;
   ClickGui$Pop pop;
   final List<ClickGui$Hit> hits = new ArrayList<>();
   final List<ClickGui$Toast> toasts = new ArrayList<>();
   final List<ClickGui$Ripple> ripples = new ArrayList<>();
   String hoverModule;
   float hoverSince;
   String confirmId;
   float confirmAt;
   final TextField nameField = new TextField(32);
   final TextField addField = new TextField(64);
   String addFieldOwner;
   float clipX = -1000000.0F;
   float clipY = -1000000.0F;
   float clipW = 2000000.0F;
   float clipH = 2000000.0F;
   int layer = 0;
   static final int SNAP_NONE = 0;
   static final int SNAP_CLOSE = 1;
   static final int SNAP_THEME = 2;
   int snapRequest = 0;
   boolean haveSnapshot = false;
   boolean snapPass = false;
   float closeStart = -1.0F;
   String closeStyle = "Fade";
   float[][] shards;
   String pendingThemeName;
   List<String> pendingThemeCols;
   float themeAt = -99.0F;
   float themeOx;
   float themeOy;
   String themeStyle = "Ripple";
   Theme oldTheme;
   float sideW = 210.0F;
   boolean pageSlide = true;
   String dragId;
   String focusId;
   private String tipText;
   private String tipKey;

   private static void section(String var0, GuiData$Setting... var1) {
      GUI_SECTIONS.put(var0, List.of(var1));
      GUI_SETTINGS.addAll(List.of(var1));
   }

   private static GuiData$Setting def(String var0, String var1, Object var2, Object var3) {
      return def(var0, var1, var2, var3, null);
   }

   private static GuiData$Setting def(String var0, String var1, Object var2, Object var3, Map<String, Object> var4) {
      ArrayList var5 = new ArrayList<>(List.of(var0, var1));
      var5.add(var2);
      if (var3 != null) {
         var5.add(var3);
      }

      if (var4 != null) {
         var5.add(new LinkedHashMap(var4));
      }

      return GuiData$Setting.of(var5);
   }

   public ClickGui(GuiData var1, GuiStore var2) {
      this.data = var1;
      this.store = var2;
      String var3 = lastPage;
      if (var3 == null) {
         Object var5 = var2.gui("Last Page");
         if (var5 instanceof String) {
            var3 = (String)var5;
         }
      }

      if (var3 == null || !var1.categories.containsKey(var3) && !Arrays.asList(SPECIAL).contains(var3)) {
         this.page = var1.categories.isEmpty() ? "GUI" : var1.categories.keySet().iterator().next();
      } else {
         this.page = var3;
      }

      this.pageSwitchAt = -1.0F;
   }

   public float openProgress() {
      return this.closing && this.closeStart >= 0.0F ? 1.0F - Anim.ease(this.closeT() * 1.15F) : this.open;
   }

   public boolean isClosed() {
      return this.closed;
   }

   public void close() {
      if (!this.closing) {
         this.closing = true;
         this.pop = null;
         this.focused = null;
         this.listenModule = null;
         this.listenSetting = null;
         this.drag = null;
         this.drag2 = null;
         this.closeStyle = this.gstr("Close Animation", "Fade");
         this.closeStart = -1.0F;
         if (!"Fade".equals(this.closeStyle)) {
            this.snapRequest = 1;
         } else {
            this.closeStart = this.time;
         }

         lastPage = this.page;

         try {
            this.store.setGui("Last Page", this.page);
         } catch (Throwable var1) {
         }
      }
   }

   public float scale() {
      return (float)num(this.store.gui("Scale"), 1.0);
   }

   public String background() {
      Object var1 = this.store.gui("Background");
      return var1 == null ? "Aurora" : String.valueOf(var1);
   }

   public boolean backgroundOn() {
      return !"None".equals(this.background());
   }

   public float backgroundDim() {
      return (float)num(this.get("Click GUI", "Background Dim"), 0.42);
   }

   public boolean blurWindowOnly() {
      return "Window Only".equals(this.gstr("Blur Area", "Everywhere"));
   }

   public boolean frosted() {
      return bool(this.get("Click GUI", "Frosted Panels"), true);
   }

   public boolean crispText() {
      return bool(this.get("Click GUI", "Smooth Text"), true);
   }

   public boolean wantsScene() {
      return this.backgroundOn() || this.frosted();
   }

   public int blur() {
      return (int)Math.round(num(this.store.gui("Blur"), 3.0));
   }

   public Theme theme() {
      return this.th;
   }

   public int bgAccent() {
      return this.oldTheme != null && !"Fade".equals(this.themeStyle) ? Theme.mix(this.oldTheme.accent, this.th.accent, this.themeP()) : this.th.accent;
   }

   public int bgAccent2() {
      return this.oldTheme != null && !"Fade".equals(this.themeStyle) ? Theme.mix(this.oldTheme.accent2, this.th.accent2, this.themeP()) : this.th.accent2;
   }

   public int snapshotRequest() {
      return this.snapRequest;
   }

   public void renderSnapshot(Canvas var1, float var2, float var3) {
      this.sw = var2;
      this.sh = var3;
      this.an.frame(0.0F, this.an_speed());
      this.layoutWindow(1.0F);
      this.hits.clear();
      this.layer = 0;
      this.noClip();
      this.snapPass = true;

      try {
         var1.save();
         this.drawWindow(var1);
         var1.restore();
      } finally {
         this.snapPass = false;
      }
   }

   public void snapshotTaken(boolean var1) {
      int var2 = this.snapRequest;
      this.snapRequest = 0;
      this.haveSnapshot = var1;
      if (var2 == 1) {
         if (!var1) {
            this.closeStyle = "Fade";
         }

         this.closeStart = this.time;
         this.buildShards();
      } else if (var2 == 2) {
         this.oldTheme = this.th;
         if (this.pendingThemeName != null) {
            this.store.applyTheme(this.pendingThemeName, this.pendingThemeCols);
         }

         if (this.pendingThemeName != null) {
            this.toast(this.pendingThemeName + " applied");
         }

         this.pendingThemeName = null;
         this.pendingThemeCols = null;
         this.themeAt = var1 ? this.time : -99.0F;
         if (!var1) {
            this.oldTheme = null;
         }
      }
   }

   public boolean animating() {
      return this.an.busy() || this.closing || !this.toasts.isEmpty() || this.drag != null;
   }

   public void mouseMove(float var1, float var2) {
      this.mx = var1;
      this.my = var2;
      this.toWindow();
      if (this.drag != null) {
         this.drag.accept(this.wmx);
      }

      if (this.drag2 != null) {
         this.drag2.accept(new float[]{this.wmx, this.wmy});
      }
   }

   public void mouseDown(float var1, float var2, int var3) {
      this.mouseMove(var1, var2);
      if (!this.closing) {
         if (this.listenModule == null && this.listenSetting == null) {
            ClickGui$Hit var4 = this.hitAt(this.wmx, this.wmy);
            if (this.pop == null || var4 != null && var4.layer() != 0) {
               if (this.focused != null) {
                  Runnable var5 = this.focusCommit;
                  this.focused = null;
                  this.focusCommit = null;
                  if (var5 != null) {
                     var5.run();
                  }
               }

               if (var4 != null) {
                  if (var3 == 1 && var4.right() != null) {
                     var4.right().run();
                  } else if (var3 == 0 && var4.click() != null) {
                     var4.click().run();
                  }
               }
            } else {
               this.pop = null;
               this.focused = null;
            }
         } else if (var3 == 0) {
            this.listenModule = null;
            this.listenSetting = null;
         } else {
            this.applyListen(switch (var3) {
               case 1 -> "Right Click";
               case 2 -> "Middle Click";
               default -> "Mouse " + (var3 + 1);
            });
         }
      }
   }

   public void mouseUp(float var1, float var2, int var3) {
      this.mouseMove(var1, var2);
      this.drag = null;
      this.drag2 = null;
   }

   public void scroll(float var1, float var2, float var3) {
      this.mouseMove(var1, var2);
      if (this.pop != null && !this.pop.color && this.inPop(this.wmx, this.wmy)) {
         this.pop.scrollT -= var3 * 26.0F;
      } else {
         ClickGui$Hit var4 = this.hitAt(this.wmx, this.wmy);
         if (var4 != null && var4.wheel() != null) {
            var4.wheel().accept(var3);
         } else {
            float[] var5 = this.scroll.computeIfAbsent(this.pageKey(), var0 -> new float[3]);
            var5[0] = Math.max(0.0F, Math.min(var5[2], var5[0] - var3 * 52.0F));
         }
      }
   }

   public boolean key(int var1, int var2) {
      if (this.closing) {
         return true;
      } else {
         boolean var3 = (var2 & 2) != 0;
         if (this.listenModule == null && this.listenSetting == null) {
            if (this.focused == null) {
               if (var1 == 256) {
                  if (this.pop != null) {
                     this.pop = null;
                     return true;
                  } else if (!this.search.text.isEmpty()) {
                     this.search.set("");
                     return true;
                  } else {
                     this.close();
                     return true;
                  }
               } else if (var1 == 344) {
                  this.close();
                  return true;
               } else if (var3 && var1 == 70) {
                  this.focus(this.search, null);
                  return true;
               } else {
                  return false;
               }
            } else if (var1 != 256 && var1 != 257 && var1 != 335) {
               if (this.focused.key(var1, var3, this.store.clipboard())) {
                  if (this.focused == this.search) {
                     this.resetScroll();
                  }

                  if (this.focusCommit != null
                     && this.focused != this.search
                     && this.focused != this.nameField
                     && this.focused != this.addField
                     && (this.pop == null || this.focused != this.pop.filter)) {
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

               if (this.focused == this.search && var1 == 256) {
                  this.search.set("");
               }

               this.focused = null;
               return true;
            }
         } else {
            this.applyListen(var1 == 256 ? "NONE" : KeyNames.name(var1));
            return true;
         }
      }
   }

   public void chars(String var1) {
      if (!this.closing) {
         if (this.focused == null && this.pop != null && !this.pop.color) {
            this.focus(this.pop.filter, null);
         }

         if (this.focused != null) {
            this.focused.type(var1);
            if (this.focused == this.search) {
               this.resetScroll();
            }

            if (this.focusCommit != null
               && this.focused != this.nameField
               && this.focused != this.addField
               && (this.pop == null || this.focused != this.pop.filter)) {
               this.focusCommit.run();
            }
         }
      }
   }

   public void render(Canvas var1, float var2, float var3, long var4) {
      float var6 = this.lastNanos == 0L ? 0.0F : (float)(var4 - this.lastNanos) / 1.0E9F;
      this.lastNanos = var4;
      this.time += var6;
      this.sw = var2;
      this.sh = var3;
      this.an.frame(var6, this.an_speed());
      this.th = Theme.from(this.store.theme());
      if (this.oldTheme != null && this.themeP() >= 1.0F) {
         this.oldTheme = null;
         this.themeAt = -99.0F;
      }

      if (this.oldTheme != null && "Fade".equals(this.themeStyle)) {
         this.th = Theme.lerp(this.oldTheme, this.th, Anim.ease(this.themeP()));
      }

      this.ripples.removeIf(var1x -> this.time - var1x.at() > 1.0F);
      if (this.closing) {
         if (this.closeStart < 0.0F) {
            this.closeStart = this.time;
            this.closeStyle = "Fade";
            this.haveSnapshot = false;
         }

         float var11 = this.closeT();
         if (var11 >= 1.0F) {
            this.closed = true;
         } else {
            this.hits.clear();
            this.layer = 0;
            this.noClip();
            this.drawClose(var1, var11);
            this.drawToasts(var1);
         }
      } else {
         this.open = this.an.to("open", 1.0F, 7.5F);
         this.layoutWindow(this.open);
         this.toWindow();
         this.hits.clear();
         this.layer = 0;
         this.noClip();
         String var7 = this.gstr("Open Animation", "Fade");
         boolean var8 = "CRT".equals(var7);
         float var9 = 1.0F;
         var1.save();
         if (var8) {
            float var10 = Anim.easeOutCubic(Math.min(1.0F, this.open / 0.4F));
            var9 = Anim.easeOutCubic(Math.max(0.0F, (this.open - 0.35F) / 0.65F));
            var1.alpha(Math.min(1.0F, this.open * 4.0F));
            var1.translate(this.winCx, this.winCy);
            var1.scale2(Math.max(0.003F, var10), 0.01F + 0.99F * var9);
            var1.translate(-this.winCx, -this.winCy);
         } else {
            var1.alpha("Slide".equals(var7) ? Math.min(1.0F, this.open * 2.0F) : Math.min(1.0F, this.open * 1.15F));
            var1.translate(this.winCx, this.winCy);
            var1.scale(this.winScale);
            var1.translate(-this.winCx, -this.winCy);
         }

         this.drawWindow(var1);
         if (var8 && var9 < 0.999F) {
            var1.rect(this.wx, this.wy, this.ww, this.wh, this.winR(), Theme.a(-1, (1.0F - var9) * 0.85F));
         }

         var1.restore();
         this.drawThemeTransition(var1);
         this.drawToasts(var1);
         this.drawTooltip(var1);
      }
   }

   private void layoutWindow(float var1) {
      float var2 = (float)num(this.get("Click GUI", "Window Width"), 1000.0);
      float var3 = (float)num(this.get("Click GUI", "Window Height"), 650.0);
      this.ww = Math.min(var2, this.sw - 48.0F);
      this.wh = Math.min(var3, this.sh - 48.0F);
      this.sideW = Math.max(150.0F, Math.min((float)num(this.get("Click GUI", "Sidebar Width"), 210.0), this.ww * 0.4F));
      this.wx = (this.sw - this.ww) / 2.0F;
      this.wy = (this.sh - this.wh) / 2.0F;
      this.winScale = 1.0F;
      if (!this.snapPass) {
         String var4 = this.gstr("Open Animation", "Fade");
         switch (var4) {
            case "Pop":
               this.wy = this.wy + (1.0F - Anim.easeOutCubic(var1)) * 26.0F;
               this.winScale = 0.9F + 0.1F * Anim.easeOutBack(Math.min(1.0F, var1 * 1.02F));
               break;
            case "Slide":
               this.wy = this.wy + (1.0F - Anim.easeOutCubic(var1)) * this.sh * 0.4F;
               break;
            case "Zoom":
               this.winScale = 0.55F + 0.45F * Anim.easeOutCubic(var1);
         }
      }

      this.winCx = this.wx + this.ww / 2.0F;
      this.winCy = this.wy + this.wh / 2.0F;
   }

   private float winR() {
      return (float)num(this.get("Click GUI", "Rounding"), 16.0);
   }

   private void drawWindow(Canvas var1) {
      float var2 = this.winR();
      float var3 = (float)num(this.get("Click GUI", "Panel Opacity"), 0.82);
      boolean var4 = bool(this.get("Click GUI", "Accent Glow"), true);
      float var5 = (float)num(this.get("Click GUI", "Border Width"), 1.2);
      float var6 = (float)num(this.get("Click GUI", "Border Opacity"), 0.55);
      float var7 = (float)num(this.get("Click GUI", "Shadow"), 1.0);
      if (var7 > 0.01F) {
         var1.shadow(this.wx, this.wy + 18.0F * var7, this.ww, this.wh, var2, 30.0F + 40.0F * var7, Theme.a(-16777216, Math.min(0.9F, 0.6F * var7)));
      }

      if (var4) {
         float var8 = 0.18F + 0.06F * (float)Math.sin(this.time * 1.6F);
         var1.shadow(this.wx, this.wy, this.ww, this.wh, var2, 46.0F, Theme.a(this.th.accent, var8));
      }

      if (this.frosted()) {
         var1.glass(this.wx, this.wy, this.ww, this.wh, var2, 1.0F);
      }

      var1.rect(this.wx, this.wy, this.ww, this.wh, var2, Theme.a(this.th.surface, var3 * 0.88F));
      var1.gradient(this.wx, this.wy, this.ww, this.wh * 0.5F, var2, Theme.a(this.th.accent, 0.07F), Theme.a(this.th.accent, 0.0F), false);
      if (var5 > 0.01F && var6 > 0.01F) {
         var1.strokeGradient(
            this.wx + var5 / 2.0F,
            this.wy + var5 / 2.0F,
            this.ww - var5,
            this.wh - var5,
            var2,
            var5,
            Theme.a(this.th.accent, var6),
            Theme.a(this.th.border, var6 * 0.9F)
         );
      }

      this.drawSidebar(var1, var2);
      this.drawContent(var1);
      if (this.pop != null && !this.snapPass) {
         this.drawPop(var1);
      }
   }

   private void toWindow() {
      this.wmx = this.winCx + (this.mx - this.winCx) / this.winScale;
      this.wmy = this.winCy + (this.my - this.winCy) / this.winScale;
   }

   private void drawSidebar(Canvas var1, float var2) {
      float var3 = this.wx;
      float var4 = this.wy;
      float var5 = this.sideW;
      var1.rect(var3, var4, var5, this.wh, var2, Theme.a(this.th.bg, 0.35F));
      var1.line(var3 + var5, var4 + 18.0F, var3 + var5, var4 + this.wh - 18.0F, 1.0F, Theme.a(this.th.border, 0.6F));
      String var6 = this.gstr("Logo Tint", "Accent");

      int var7 = switch (var6) {
         case "Accent 2" -> this.th.accent2;
         case "Text" -> this.th.text;
         default -> this.th.accent;
      };
      boolean var8 = "Original".equals(var6);
      float var38 = 38.0F;
      float var10 = var4 + 47.0F;
      float var11 = var3 + 20.0F - 0.25F * var38;
      float var12 = var10 - 0.762F * var38;
      if (bool(this.get("Click GUI", "Logo Glow"), true)) {
         float var13 = 0.5F + 0.5F * (float)Math.sin(this.time * 1.8F);
         var1.glow(var11 + 0.5F * var38, var12 + 0.5F * var38, 22.0F + 4.0F * var13, Theme.a(var8 ? -1 : var7, 0.2F + 0.1F * var13));
      }

      if (!var1.logo(var11, var12, var38, var8 ? -1 : var7, 1.0F)) {
         var1.text("inter-sb", 22.0F, var3 + 20.0F, var10, 65, var7, "C");
      }

      var1.text("inter-sb", 22.0F, var11 + 0.746F * var38 + 3.5F, var10, 65, this.th.text, "larity");
      float var39 = var3 + 16.0F;
      float var14 = var4 + 70.0F;
      float var15 = var5 - 32.0F;
      float var16 = 32.0F;
      float var17 = this.ctlR() + 1.0F;
      boolean var18 = this.focused == this.search;
      float var19 = this.an.to("searchFocus", var18 ? 1.0F : 0.0F, 14.0F);
      var1.rect(var39, var14, var15, var16, var17, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.04F), 0.7F));
      var1.stroke(var39, var14, var15, var16, var17, 1.0F, Theme.mix(Theme.a(this.th.border, 0.8F), this.th.accent, var19));
      if (var19 > 0.01F) {
         var1.shadow(var39, var14, var15, var16, var17, 12.0F, Theme.a(this.th.accent, 0.25F * var19));
      }

      Icons.draw(var1, "search", var39 + 16.0F, var14 + var16 / 2.0F, 14.0F, Theme.mix(this.th.muted, this.th.accent, var19));
      String var20 = this.search.text;
      var1.save();
      var1.scissor(var39 + 28.0F, var14, var15 - 36.0F, var16);
      if (var20.isEmpty() && !var18) {
         var1.text("inter", 12.5F, var39 + 30.0F, var14 + var16 / 2.0F, 17, this.th.muted, "Search modules…");
      } else {
         var1.text("inter", 12.5F, var39 + 30.0F, var14 + var16 / 2.0F, 17, this.th.text, var20);
         if (var18) {
            this.caret(var1, "inter", 12.5F, var39 + 30.0F, var14 + var16 / 2.0F, this.search);
         }
      }

      var1.restore();
      this.hit(var39, var14, var15, var16, () -> this.focus(this.search, null), null);
      float var21 = var14 + var16 + 22.0F;
      ArrayList<String> var22 = new ArrayList<>();
      var1.text("inter-sb", 9.5F, var3 + 22.0F, var21, 17, Theme.a(this.th.muted, 0.8F), "MODULES");
      var21 += 12.0F;
      float var23 = 34.0F;
      float var24 = -1.0F;
      int var25 = 0;
      LinkedHashMap<String, Float> var26 = new LinkedHashMap<>();

      for (String var28 : this.data.categories.keySet()) {
         var26.put(var28, var21);
         var21 += var23 + 2.0F;
         var22.add(var28);
      }

      var21 += 14.0F;
      var1.text("inter-sb", 9.5F, var3 + 22.0F, var21, 17, Theme.a(this.th.muted, 0.8F), "CLIENT");
      var21 += 12.0F;

      for (String var30 : SPECIAL) {
         var26.put(var30, var21);
         var21 += var23 + 2.0F;
         var22.add(var30);
      }

      String var44 = this.search.text.isEmpty() ? this.page : null;
      if (var44 != null && var26.containsKey(var44)) {
         var24 = (Float)var26.get(var44);
      }

      float var46 = Math.min(10.0F, this.ctlR() + 1.0F);
      if (var24 >= 0.0F) {
         float var47 = this.an.spring("pillY", var24, 260.0F, 22.0F);
         float var49 = this.an.spring("pillH", var23, 300.0F, 20.0F);
         float var31 = this.an.to("pillA", 1.0F, 10.0F);
         var1.shadow(var3 + 12.0F, var47, var5 - 24.0F, var49, var46, 18.0F, Theme.a(this.th.accent, 0.22F * var31));
         var1.gradient(var3 + 12.0F, var47, var5 - 24.0F, var49, var46, Theme.a(this.th.accent, 0.26F * var31), Theme.a(this.th.accent2, 0.08F * var31), true);
         var1.stroke(var3 + 12.0F, var47, var5 - 24.0F, var49, var46, 1.0F, Theme.a(this.th.accent, 0.35F * var31));
      } else {
         this.an.to("pillA", 0.0F, 10.0F);
      }

      for (String var50 : var22) {
         float var51 = (Float)var26.get(var50);
         boolean var32 = var50.equals(var44);
         float var33 = Anim.easeOutCubic((this.time * this.an_speed() - 0.03F * var25) / 0.35F);
         var25++;
         float var34 = this.an.to("navHover:" + var50, !var32 && this.in(var3 + 12.0F, var51, var5 - 24.0F, var23) ? 1.0F : 0.0F, 16.0F);
         if (var34 > 0.01F) {
            var1.rect(var3 + 12.0F, var51, var5 - 24.0F, var23, var46, Theme.a(this.th.text, 0.05F * var34));
         }

         float var35 = (1.0F - var33) * -14.0F;
         var1.save();
         var1.alpha(var33);
         var1.translate(var35, 0.0F);
         int var36 = var32 ? this.th.text : Theme.mix(this.th.muted, this.th.text, var34 * 0.7F);
         Icons.draw(var1, var50, var3 + 34.0F, var51 + var23 / 2.0F, 16.0F, var32 ? this.th.accent : var36);
         var1.text("inter-med", 13.0F, var3 + 52.0F, var51 + var23 / 2.0F, 17, var36, var50);
         var1.restore();
         this.hit(var3 + 12.0F, var51, var5 - 24.0F, var23, () -> this.switchPage(var50), null);
      }
   }

   private String gstr(String var1, String var2) {
      return str(this.get("Click GUI", var1), var2);
   }

   private float gnum(String var1, double var2) {
      return (float)num(this.get("Click GUI", var1), var2);
   }

   private boolean gbool(String var1, boolean var2) {
      return bool(this.get("Click GUI", var1), var2);
   }

   private float ctlR() {
      return this.gnum("Control Rounding", 9.0);
   }

   private float an_speed() {
      return (float)num(this.store.gui("Animation Speed"), 1.0);
   }

   private void switchPage(String var1) {
      if (!this.search.text.isEmpty()) {
         this.search.set("");
      }

      if (!var1.equals(this.page)) {
         this.page = var1;
         lastPage = var1;
         this.pageSwitchAt = this.time;
         this.pop = null;
         if (this.focused != this.search) {
            this.focused = null;
         }
      }
   }

   private void resetScroll() {
      this.scroll.computeIfAbsent(this.pageKey(), var0 -> new float[3])[0] = 0.0F;
      this.pageSwitchAt = this.time - 1.0F;
   }

   private String pageKey() {
      return this.search.text.isEmpty() ? this.page : "§search";
   }

   private void drawContent(Canvas var1) {
      float var2 = this.wx + this.sideW;
      float var3 = this.wy;
      float var4 = this.ww - this.sideW;
      float var5 = this.wh;
      String var6 = this.gstr("Page Transition", "Slide");
      float var7 = "None".equals(var6) ? 99.0F : (this.time - this.pageSwitchAt) * this.an_speed();
      float var8 = Anim.easeOutCubic(var7 / 0.38F);
      boolean var9 = "Slide".equals(var6);
      this.pageSlide = var9;
      boolean var12 = !this.search.text.isEmpty();
      List<GuiData$Module> var13 = null;
      String var10;
      String var11;
      if (var12) {
         String var14 = this.search.text.toLowerCase(Locale.ROOT);
         var13 = new ArrayList<>();

         for (GuiData$Module var16 : this.data.modules.values()) {
            if (!var16.name.toLowerCase(Locale.ROOT).contains(var14) && !var16.description.toLowerCase(Locale.ROOT).contains(var14)) {
               for (GuiData$Setting var18 : var16.settings) {
                  if (var18.name.toLowerCase(Locale.ROOT).contains(var14)) {
                     var13.add(var16);
                     break;
                  }
               }
            } else {
               var13.add(var16);
            }
         }

         var10 = "Search";
         var11 = var13.size() + " result" + (var13.size() == 1 ? "" : "s") + " for “" + this.search.text + "”";
      } else if (this.data.categories.containsKey(this.page)) {
         var13 = this.data.categories.get(this.page);
         var10 = this.page;
         var11 = null;
      } else {
         var10 = this.page;
         String var28 = this.page;

         var11 = switch (var28) {
            case "Themes" -> "Pick a look. Applies to both menus.";
            case "Profiles" -> "Save and switch whole setups.";
            case "Binds" -> "Save every keybind as a named set.";
            case "Servers" -> "Auto-apply a profile when you join a server.";
            default -> "Customise this menu.";
         };
      }

      boolean var29 = this.gbool("Page Title", true);
      float var31;
      if (var29) {
         var1.save();
         var1.alpha(var8);
         if (var9) {
            var1.translate((1.0F - var8) * 18.0F, 0.0F);
         }

         if (var11 == null) {
            var1.text("inter-sb", 24.0F, var2 + 28.0F, var3 + 44.0F, 17, this.th.text, var10);
            var31 = var3 + 72.0F;
         } else {
            var1.text("inter-sb", 24.0F, var2 + 28.0F, var3 + 38.0F, 17, this.th.text, var10);
            var1.text("inter", 12.0F, var2 + 28.0F, var3 + 62.0F, 17, this.th.muted, var11);
            var31 = var3 + 84.0F;
         }

         var1.restore();
      } else {
         var31 = var3 + 14.0F;
      }

      float var32 = var2 + 14.0F;
      float var33 = var4 - 28.0F;
      float var19 = var5 - (var31 - var3) - 12.0F;
      float[] var20 = this.scroll.computeIfAbsent(this.pageKey(), var0 -> new float[3]);
      var20[1] = this.an.to("scroll:" + this.pageKey(), var20[0], 16.0F);
      float var21 = var20[1];
      var1.save();
      var1.scissor(var32, var31, var33, var19);
      this.clip(var32, var31, var33, var19);
      float var23 = var31 + 6.0F - var21;
      float var22;
      if (var13 != null) {
         var22 = this.drawModuleList(var1, (List<GuiData$Module>)var13, var32 + 8.0F, var23, var33 - 22.0F, var7, var12) - var23;
      } else {
         String var24 = this.page;

         var22 = switch (var24) {
            case "Themes" -> this.drawThemes(var1, var32 + 8.0F, var23, var33 - 22.0F, var7);
            case "Profiles" -> this.drawProfiles(var1, var32 + 8.0F, var23, var33 - 22.0F, var7);
            case "Binds" -> this.drawBindSets(var1, var32 + 8.0F, var23, var33 - 22.0F, var7);
            case "Servers" -> this.drawServers(var1, var32 + 8.0F, var23, var33 - 22.0F, var7);
            default -> this.drawGuiPage(var1, var32 + 8.0F, var23, var33 - 22.0F, var7);
         } - var23;
      }

      this.noClip();
      var1.restore();
      float var34 = Math.max(0.0F, var22 - var19 + 16.0F);
      var20[2] = var34;
      if (var20[0] > var34) {
         var20[0] = var34;
      }

      if (var34 > 1.0F) {
         float var35 = Math.max(36.0F, var19 * var19 / (var19 + var34));
         float var26 = var31 + (var19 - var35) * (var21 / var34);
         float var27 = this.an.to("sbHover", this.in(var32 + var33 - 10.0F, var31, 10.0F, var19) ? 1.0F : 0.0F, 12.0F);
         var1.rect(var32 + var33 - 6.0F - var27 * 1.5F, var26, 3.0F + var27 * 3.0F, var35, 3.0F, Theme.a(this.th.text, 0.18F + 0.2F * var27));
      }
   }

   private float drawModuleList(Canvas var1, List<GuiData$Module> var2, float var3, float var4, float var5, float var6, boolean var7) {
      boolean var8 = this.gbool("Show Descriptions", true);
      float var9 = this.gnum("Card Spacing", 10.0);
      int var10 = 0;

      for (GuiData$Module var12 : var2) {
         float var13 = Anim.easeOutCubic((var6 - 0.022F * Math.min(var10, 18)) / 0.34F);
         var4 = this.drawModuleCard(var1, var12, var3, var4, var5, var13, var8, var7) + var9;
         var10++;
      }

      if (var2.isEmpty()) {
         var1.text("inter-med", 13.0F, var3 + var5 / 2.0F, var4 + 60.0F, 18, this.th.muted, "Nothing matches.");
         var4 += 120.0F;
      }

      return var4 + 10.0F;
   }

   private float drawModuleCard(Canvas var1, GuiData$Module var2, float var3, float var4, float var5, float var6, boolean var7, boolean var8) {
      String var9 = var2.name;
      boolean var10 = this.store.isEnabled(var9);
      float var11 = var7 ? 58.0F : 46.0F;
      float var12 = this.an.to("exp:" + var9, this.expanded.contains(var9) ? 1.0F : 0.0F, 11.0F);
      float var13 = this.measured.getOrDefault(var9, 0.0F);
      float var14 = var11 + var13 * Anim.ease(var12);
      float var15 = this.an.to("en:" + var9, var10 ? 1.0F : 0.0F, 12.0F);
      boolean var16 = var4 + var14 > this.clipY - 4.0F && var4 < this.clipY + this.clipH + 4.0F;
      float var17 = var4 + (this.pageSlide ? (1.0F - var6) * 16.0F : 0.0F);
      if (var16) {
         float var18 = this.an.to("cardHover:" + var9, this.in(var3, var17, var5, var11) && this.pop == null ? 1.0F : 0.0F, 14.0F);
         float var19 = this.gnum("Card Rounding", 14.0);
         float var20 = this.gnum("Card Opacity", 0.62);
         String var21 = this.gstr("Card Style", "Filled");
         String var22 = this.gstr("Enabled Style", "Glow");
         boolean var23 = this.gbool("Hover Lift", true);
         float var24 = var23 ? -1.5F * var18 : 0.0F;
         var17 += var24;
         var1.save();
         var1.alpha(var6);
         if (var23 && var18 > 0.01F && !"Flat".equals(var21)) {
            var1.shadow(var3, var17 + 3.0F, var5, var14, var19, 16.0F, Theme.a(-16777216, 0.22F * var18));
         }

         if ("Glow".equals(var22) && var15 > 0.01F) {
            var1.shadow(var3, var17, var5, var14, var19, 18.0F, Theme.a(this.th.accent, 0.14F * var15));
         }

         int var25 = Theme.mix(this.th.bg, this.th.text, 0.035F + 0.025F * var18);
         switch (var21) {
            case "Outline":
               if (var18 > 0.01F) {
                  var1.rect(var3, var17, var5, var14, var19, Theme.a(this.th.text, 0.035F * var18));
               }
               break;
            case "Flat":
               var1.rect(var3, var17, var5, var14, var19, Theme.a(var25, var20 * 0.75F));
               break;
            default:
               var1.rect(var3, var17, var5, var14, var19, Theme.a(var25, var20));
         }

         if (var15 > 0.01F && ("Glow".equals(var22) || "Tint".equals(var22))) {
            var1.gradient(
               var3,
               var17,
               var5 * 0.7F,
               var14,
               var19,
               Theme.a(this.th.accent, ("Tint".equals(var22) ? 0.22F : 0.15F) * var15),
               Theme.a(this.th.accent, 0.0F),
               true
            );
         }

         if (!"Flat".equals(var21)) {
            float var26 = !"None".equals(var22) && !"Text".equals(var22) ? var15 * 0.8F : 0.0F;
            var1.stroke(
               var3,
               var17,
               var5,
               var14,
               var19,
               1.0F,
               Theme.mix(Theme.a(this.th.border, ("Outline".equals(var21) ? 0.85F : 0.55F) + 0.25F * var18), Theme.a(this.th.accent, 0.55F), var26)
            );
         }

         if (this.gbool("Ripple", true)) {
            var1.save();
            var1.scissor(var3, var17, var5, var14);

            for (ClickGui$Ripple var55 : this.ripples) {
               if (var55.key().equals(var9)) {
                  float var28 = (this.time - var55.at()) / 0.65F;
                  if (!(var28 > 1.0F)) {
                     var1.circle(
                        var55.x(), var55.y() + (var17 - var4), 20.0F + Anim.easeOutCubic(var28) * var5 * 0.9F, Theme.a(this.th.accent, 0.22F * (1.0F - var28))
                     );
                  }
               }
            }

            var1.restore();
         }

         float var54 = var3 + 20.0F;
         int var56 = "Text".equals(var22) ? Theme.mix(this.th.text, this.th.accent, var15) : this.th.text;
         var1.text("inter-sb", 14.5F, var54, var17 + (var7 ? 22.0F : var11 / 2.0F), 17, var56, var9);
         if (var8) {
            float var57 = var1.textWidth("inter-sb", 14.5F, var9);
            String var29 = var2.category;
            float var30 = var1.textWidth("inter-med", 9.5F, var29) + 12.0F;
            var1.rect(var54 + var57 + 8.0F, var17 + (var7 ? 22.0F : var11 / 2.0F) - 8.0F, var30, 16.0F, 8.0F, Theme.a(this.th.accent, 0.14F));
            var1.text("inter-med", 9.5F, var54 + var57 + 8.0F + var30 / 2.0F, var17 + (var7 ? 22.0F : var11 / 2.0F), 18, this.th.accent, var29);
         }

         float rippleCardYOffset = var17 - var4;
         this.hit(var3, var17, var5, var11, () -> {
            this.ripples.add(new ClickGui$Ripple(var9, this.wmx, this.wmy - rippleCardYOffset, this.time));
            this.toggleModule(var2);
         }, () -> this.toggleExpand(var9));
         float var58 = var3 + var5 - 20.0F - 42.0F;
         float var59 = var17 + var11 / 2.0F - 12.0F;
         this.drawSwitch(var1, "msw:" + var9, var58, var59, 42.0F, 24.0F, var10);
         this.hit(var58 - 4.0F, var59 - 4.0F, 50.0F, 32.0F, () -> this.toggleModule(var2), null);
         String var31 = this.store.bind(var9);
         boolean var32 = var9.equals(this.listenModule) && this.listenSetting == null;
         String var33 = var32 ? "Press a key…" : (var31 != null && !var31.isEmpty() && !"null".equals(var31) ? var31 : "Bind");
         boolean var34 = "hold".equals(this.store.bindMode(var9));
         float var35 = var1.textWidth("inter-med", 11.0F, var33) + 18.0F + (var34 && !var32 ? 34 : 0);
         float var36 = var58 - 12.0F - var35;
         float var37 = var17 + var11 / 2.0F - 12.0F;
         float var38 = var32 ? 0.5F + 0.5F * (float)Math.sin(this.time * 8.0F) : 0.0F;
         float var39 = this.an.to("chipHover:" + var9, this.in(var36, var37, var35, 24.0F) ? 1.0F : 0.0F, 16.0F);
         var1.rect(var36, var37, var35, 24.0F, this.ctlR() - 1.0F, Theme.a(Theme.mix(this.th.bg, this.th.accent, var32 ? 0.25F : 0.05F + 0.07F * var39), 0.8F));
         var1.stroke(var36, var37, var35, 24.0F, this.ctlR() - 1.0F, 1.0F, var32 ? Theme.a(this.th.accent, 0.5F + 0.5F * var38) : Theme.a(this.th.border, 0.8F));
         boolean var40 = var31 == null || var31.isEmpty() || "null".equals(var31);
         var1.text("inter-med", 11.0F, var36 + 9.0F, var37 + 12.0F, 17, var32 ? this.th.accent : (var40 ? this.th.muted : this.th.text), var33);
         if (var34 && !var32) {
            float var41 = var36 + var35 - 38.0F;
            var1.rect(var41, var37 + 5.0F, 30.0F, 14.0F, 7.0F, Theme.a(this.th.accent, 0.2F));
            var1.text("inter-sb", 8.0F, var41 + 15.0F, var37 + 12.0F, 18, this.th.accent, "HOLD");
         }

         this.hit(var36, var37, var35, 24.0F, () -> {
            this.listenModule = var9;
            this.listenSetting = null;
         }, () -> {
            this.store.setBind(var9, this.store.bind(var9), var34 ? "toggle" : "hold");
            this.toast(var9 + ": " + (var34 ? "toggle" : "hold") + " mode");
         });
         float var60 = var36 - 16.0F;
         if (!var2.settings.isEmpty()) {
            float var42 = var36 - 22.0F;
            float var43 = Anim.ease(var12);
            var1.save();
            var1.translate(var42, var17 + var11 / 2.0F);
            Icons.draw(var1, var43 > 0.5F ? "down" : "chevron", 0.0F, 0.0F, 16.0F, Theme.mix(this.th.muted, this.th.accent, var43));
            var1.restore();
            this.hit(var42 - 12.0F, var17 + var11 / 2.0F - 12.0F, 24.0F, 24.0F, () -> this.toggleExpand(var9), null);
            var60 = var42 - 18.0F;
         }

         if (var7) {
            String var61 = this.ellipsize(var1, "inter", 11.5F, var2.description, var60 - var54);
            var1.text("inter", 11.5F, var54, var17 + 40.0F, 17, this.th.muted, var61);
            if (!var61.equals(var2.description) && this.in(var54, var17 + 31.0F, var60 - var54, 18.0F)) {
               this.hoverTip(var9, var2.description);
            }
         }

         if (var12 > 0.002F || var13 == 0.0F) {
            float var62 = var17 + var11;
            var1.save();
            float var63 = var13 * Anim.ease(var12);
            var1.scissor(var3, var62, var5, Math.max(0.0F, var63));
            float var44 = this.clipY;
            float var45 = this.clipH;
            float var46 = this.clipX;
            float var47 = this.clipW;
            this.intersectClip(var3, var62, var5, var63);
            var1.alpha(Anim.ease(Math.min(1.0F, var12 * 1.4F)));
            var1.line(var3 + 16.0F, var62, var3 + var5 - 16.0F, var62, 1.0F, Theme.a(this.th.border, 0.5F));
            float var48 = this.drawSettings(var1, var9, var2.settings, var3 + 20.0F, var62 + 8.0F, var5 - 40.0F);
            float var49 = var48 + 2.0F;
            float var50 = 76.0F;
            float var51 = this.an.to("resetHover:" + var9, this.in(var3 + var5 - 20.0F - var50, var49, var50, 24.0F) ? 1.0F : 0.0F, 14.0F);
            var1.rect(var3 + var5 - 20.0F - var50, var49, var50, 24.0F, this.ctlR() - 1.0F, Theme.a(this.th.text, 0.04F + 0.05F * var51));
            Icons.draw(var1, "reset", var3 + var5 - 20.0F - var50 + 16.0F, var49 + 12.0F, 12.0F, Theme.mix(this.th.muted, this.th.text, var51));
            var1.text("inter-med", 11.0F, var3 + var5 - 20.0F - var50 + 28.0F, var49 + 12.0F, 17, Theme.mix(this.th.muted, this.th.text, var51), "Reset");
            this.hit(var3 + var5 - 20.0F - var50, var49, var50, 24.0F, () -> this.confirm("reset:" + var9, () -> {
               this.store.resetModule(var9);
               this.toast(var9 + " reset to defaults");
            }), null);
            if ("reset:".concat(var9).equals(this.confirmId) && this.time - this.confirmAt < 2.5F) {
               var1.text("inter-med", 11.0F, var3 + var5 - 28.0F - var50, var49 + 12.0F, 20, this.th.accent, "Click again to reset");
            }

            this.clipX = var46;
            this.clipY = var44;
            this.clipW = var47;
            this.clipH = var45;
            this.measured.put(var9, var48 - var62 + 36.0F);
            var1.restore();
         }

         var1.restore();
      } else {
         this.hoverSinceReset(var9);
      }

      return var4 + var14;
   }

   private void toggleModule(GuiData$Module var1) {
      boolean var2 = !this.store.isEnabled(var1.name);
      this.store.setEnabled(var1.name, var2);
   }

   private void toggleExpand(String var1) {
      if (!this.expanded.remove(var1)) {
         this.expanded.add(var1);
      }
   }

   float drawSettings(Canvas var1, String var2, List<GuiData$Setting> var3, float var4, float var5, float var6) {
      int var7 = 0;
      boolean var8 = false;

      for (GuiData$Setting var10 : var3) {
         if ("section".equals(var10.type)) {
            String var18 = var2 + "/" + var10.name;
            var8 = this.collapsedSections.contains(var18);
            var5 = this.sectionHeader(var1, var2, var10.name, var4, var5, var6, var8, () -> {
               if (!this.collapsedSections.remove(var18)) {
                  this.collapsedSections.add(var18);
               }
            });
         } else if (!var8 && this.visible(var2, var10)) {
            Map<String, List<String>> var11 = "select".equals(var10.type) ? var10.groups() : null;
            if (var11 == null) {
               String var19 = var10.type;
               switch (var19) {
                  case "multiselect":
                     var5 = this.drawMulti(var1, var2, var10, var4, var5, var6, var7++);
                     break;
                  case "blockpicker":
                  case "itempicker":
                     var5 = this.drawIdList(var1, var2, var10, var4, var5, var6, var7++);
                     break;
                  default:
                     var5 = this.row(
                        var1, var2, var10.name, var4, var5, var6, var7++, (var4x, var5x, var6x) -> this.control(var1, var2, var10, var4x, var5x, var6x)
                     );
               }
            } else {
               String var12 = str(this.get(var2, var10.name), String.valueOf(var10.defaultValue()));
               String var13 = null;
               Iterator var14 = var11.entrySet().iterator();

               while (true) {
                  if (var14.hasNext()) {
                     Entry var15 = (Entry)var14.next();
                     if (!((List)var15.getValue()).contains(var12)) {
                        continue;
                     }

                     var13 = (String)var15.getKey();
                  }

                  if (var13 == null) {
                     var13 = (String)var11.keySet().iterator().next();
                  }

                  String var21 = var13;
                  var5 = this.row(var1, var2, var10.name + " Type", var4, var5, var6, var7++, (var6x, var7x, var8x) -> {
                     this.dropdown(var1, var2 + "/" + var10.name + "/type", var6x, var7x, var8x, new ArrayList<>(var11.keySet()), var21, var4xx -> {
                        List var5xx = (List)var11.get(var4xx);
                        if (var5xx != null && !var5xx.contains(str(this.get(var2, var10.name), "")) && !var5xx.isEmpty()) {
                           this.set(var2, var10.name, var5xx.get(0));
                        }
                     });
                     return 28.0F;
                  });
                  List<String> var22 = var11.getOrDefault(var13, List.of());
                  var5 = this.row(
                     var1,
                     var2,
                     var10.name,
                     var4,
                     var5,
                     var6,
                     var7++,
                     (var6x, var7x, var8x) -> {
                        this.dropdown(
                           var1,
                           var2 + "/" + var10.name,
                           var6x,
                           var7x,
                           var8x,
                           var22,
                           var22.contains(var12) ? var12 : (var22.isEmpty() ? var12 : (String)var22.get(0)),
                           var3xx -> this.set(var2, var10.name, var3xx)
                        );
                        return 28.0F;
                     }
                  );
                  break;
               }
            }
         }
      }

      return var5;
   }

   private float sectionHeader(Canvas var1, String var2, String var3, float var4, float var5, float var6, boolean var7, Runnable var8) {
      float var9 = 26.0F;
      float var10 = this.an.to("secHover:" + var2 + "/" + var3, this.in(var4 - 8.0F, var5, var6 + 16.0F, var9) && this.pop == null ? 1.0F : 0.0F, 16.0F);
      if (var10 > 0.01F) {
         var1.rect(var4 - 8.0F, var5 + 2.0F, var6 + 16.0F, var9 - 4.0F, 8.0F, Theme.a(this.th.text, 0.035F * var10));
      }

      var1.save();
      var1.translate(var4 + 8.0F, var5 + var9 / 2.0F);
      Icons.draw(var1, var7 ? "chevron" : "down", 0.0F, 0.0F, 13.0F, Theme.mix(this.th.muted, this.th.accent, 0.6F + 0.4F * var10));
      var1.restore();
      var1.text("inter-med", 11.0F, var4 + 22.0F, var5 + var9 / 2.0F, 17, Theme.mix(this.th.muted, this.th.text, 0.65F + 0.35F * var10), var3.toUpperCase());
      var1.line(var4 - 8.0F, var5 + var9 - 1.0F, var4 + var6 + 8.0F, var5 + var9 - 1.0F, 1.0F, Theme.a(this.th.border, 0.5F));
      this.hit(var4 - 8.0F, var5, var6 + 16.0F, var9, var8, null);
      return var5 + var9;
   }

   private float row(Canvas var1, String var2, String var3, float var4, float var5, float var6, int var7, ClickGui$Ctl var8) {
      float var9 = 38.0F;
      float var10 = Math.min(270.0F, var6 * 0.5F);
      float var11 = this.an.to("rowHover:" + var2 + "/" + var3, this.in(var4 - 8.0F, var5, var6 + 16.0F, var9) && this.pop == null ? 1.0F : 0.0F, 16.0F);
      if (var11 > 0.01F) {
         var1.rect(var4 - 8.0F, var5 + 2.0F, var6 + 16.0F, var9 - 4.0F, 9.0F, Theme.a(this.th.text, 0.035F * var11));
      }

      String var12 = this.ellipsize(var1, "inter-med", 12.5F, var3, var6 - var10 - 16.0F);
      var1.text("inter-med", 12.5F, var4, var5 + var9 / 2.0F, 17, Theme.a(this.th.text, 0.88F), var12);
      float var13 = var8.draw(var4 + var6 - var10, var5 + var9 / 2.0F, var10);
      return var5 + Math.max(var9, var13 + 10.0F);
   }

   private float control(Canvas var1, String var2, GuiData$Setting var3, float var4, float var5, float var6) {
      String var7 = var2 + "/" + var3.name;
      String var8 = var3.type;
      switch (var8) {
         case "check":
            boolean var18 = bool(this.get(var2, var3.name), (Boolean)var3.defaultValue());
            float var20 = var4 + var6 - 38.0F;
            this.drawSwitch(var1, "sw:" + var7, var20, var5 - 11.0F, 38.0F, 22.0F, var18);
            this.hit(var20 - 4.0F, var5 - 15.0F, 46.0F, 30.0F, () -> this.set(var2, var3.name, !var18), null);
            return 22.0F;
         case "range":
            this.slider(var1, var7, var2, var3, var4, var5, var6);
            return 22.0F;
         case "minmax":
            this.minmax(var1, var7, var2, var3, var4, var5, var6);
            return 22.0F;
         case "select":
            String var17 = str(this.get(var2, var3.name), String.valueOf(var3.defaultValue()));
            this.dropdown(var1, var7, var4, var5, var6, var3.options(), var17, var3x -> this.set(var2, var3.name, var3x));
            return 28.0F;
         case "skinselect":
         case "capeselect":
            ArrayList var16 = new ArrayList<>(List.of("none"));
            if ("skinselect".equals(var3.type)) {
               var16.add("default");
               var16.addAll(this.store.customSkins());
            } else {
               var16.addAll(this.data.capes);
               var16.addAll(this.store.customCapes());
            }

            String var19 = str(this.get(var2, var3.name), String.valueOf(var3.defaultValue()));
            this.dropdown(var1, var7, var4, var5, var6, var16, var19, var3x -> this.set(var2, var3.name, var3x));
            return 28.0F;
         case "color":
            this.colorSwatch(var1, var7, var2, var3, var4, var5, var6);
            return 24.0F;
         case "text":
            this.textInput(
               var1,
               var7,
               var4,
               var5,
               var6,
               str(this.get(var2, var3.name), String.valueOf(var3.defaultValue())),
               var3.placeholder(),
               var3x -> this.set(var2, var3.name, var3x)
            );
            return 28.0F;
         case "keybind":
            String var10 = str(this.get(var2, var3.name), String.valueOf(var3.defaultValue()));
            boolean var11 = var2.equals(this.listenModule) && var3.name.equals(this.listenSetting);
            String var12 = var11 ? "Press a key…" : (!"NONE".equals(var10) && !var10.isEmpty() ? var10 : "None");
            float var13 = Math.max(90.0F, var1.textWidth("inter-med", 11.5F, var12) + 24.0F);
            float var14 = var4 + var6 - var13;
            float var15 = var11 ? 0.5F + 0.5F * (float)Math.sin(this.time * 8.0F) : 0.0F;
            var1.rect(var14, var5 - 13.0F, var13, 26.0F, this.ctlR() - 1.0F, Theme.a(Theme.mix(this.th.bg, this.th.accent, var11 ? 0.25F : 0.06F), 0.85F));
            var1.stroke(
               var14,
               var5 - 13.0F,
               var13,
               26.0F,
               this.ctlR() - 1.0F,
               1.0F,
               var11 ? Theme.a(this.th.accent, 0.5F + 0.5F * var15) : Theme.a(this.th.border, 0.9F)
            );
            var1.text("inter-med", 11.5F, var14 + var13 / 2.0F, var5, 18, var11 ? this.th.accent : this.th.text, var12);
            this.hit(var14, var5 - 13.0F, var13, 26.0F, () -> {
               this.listenModule = var2;
               this.listenSetting = var3.name;
            }, () -> this.set(var2, var3.name, "NONE"));
            return 26.0F;
         default:
            var1.text("inter", 11.0F, var4 + var6, var5, 20, this.th.muted, "Edit in the web GUI");
            return 20.0F;
      }
   }

   private void drawSwitch(Canvas var1, String var2, float var3, float var4, float var5, float var6, boolean var7) {
      float var8 = this.an.spring(var2, var7 ? 1.0F : 0.0F, 340.0F, 24.0F);
      float var9 = Math.max(0.0F, Math.min(1.0F, var8));
      float var10 = this.in(var3, var4, var5, var6) ? 1.0F : 0.0F;
      String var10000 = this.gstr("Switch Style", "Pill");
      int var12 = Theme.a(Theme.mix(this.th.bg, this.th.text, 0.12F), 0.9F);
      String var13 = var10000;
      switch (var13) {
         case "Square":
            float var20 = 4.0F;
            if (var9 > 0.01F) {
               var1.shadow(var3, var4, var5, var6, var20, 8.0F, Theme.a(this.th.accent, 0.3F * var9));
            }

            var1.rect(var3, var4, var5, var6, var20, Theme.mix(var12, this.th.accent, var9));
            float var22 = var6 - 6.0F;
            float var24 = var3 + 3.0F + (var5 - 6.0F - var22) * var8;
            var1.shadow(var24, var4 + 3.0F, var22, var22, 3.0F, 5.0F, Theme.a(-16777216, 0.3F));
            var1.rect(var24, var4 + 3.0F, var22, var22, 3.0F, -1);
            break;
         case "Minimal":
            float var19 = Math.max(4.0F, var6 * 0.38F);
            var1.rect(var3 + 2.0F, var4 + (var6 - var19) / 2.0F, var5 - 4.0F, var19, var19 / 2.0F, Theme.mix(var12, Theme.a(this.th.accent, 0.55F), var9));
            float var21 = var6 / 2.0F - 1.0F;
            float var23 = var3 + var21 + (var5 - 2.0F * var21) * var8;
            var1.shadow(var23 - var21, var4 + 1.0F, 2.0F * var21, 2.0F * var21, var21, 6.0F, Theme.a(-16777216, 0.3F));
            var1.circle(var23, var4 + var6 / 2.0F, var21, Theme.mix(-1, this.th.accent, var9));
            var1.circle(var23, var4 + var6 / 2.0F, var21 * 0.42F * (1.0F + 0.15F * var10), Theme.mix(Theme.a(this.th.bg, 0.6F), -1, var9));
            break;
         default:
            int var15 = Theme.mix(var12, this.th.accent, var9);
            if (var9 > 0.01F) {
               var1.shadow(var3, var4, var5, var6, var6 / 2.0F, 10.0F, Theme.a(this.th.accent, 0.35F * var9));
            }

            var1.rect(var3, var4, var5, var6, var6 / 2.0F, var15);
            if (var9 > 0.01F) {
               var1.gradient(var3, var4, var5, var6, var6 / 2.0F, Theme.a(this.th.accent2, 0.0F), Theme.a(this.th.accent2, 0.55F * var9), true);
            }

            float var16 = var6 / 2.0F - 3.0F;
            float var17 = var3 + 3.0F + var16 + (var5 - 6.0F - 2.0F * var16) * var8;
            float var18 = 1.0F + 0.18F * var10;
            var1.shadow(var17 - var16, var4 + 3.0F, 2.0F * var16, 2.0F * var16, var16, 6.0F, Theme.a(-16777216, 0.35F));
            var1.circle(var17, var4 + var6 / 2.0F, var16 * (0.96F + 0.04F * var18), -1);
            if (var9 > 0.5F) {
               Icons.draw(var1, "check", var17, var4 + var6 / 2.0F, var16 * 1.1F, Theme.a(this.th.accent, (var9 - 0.5F) * 2.0F));
            }
      }
   }

   private void slider(Canvas var1, String var2, String var3, GuiData$Setting var4, float var5, float var6, float var7) {
      double var8 = var4.num(0, 0.0);
      double var10 = var4.num(1, 1.0);
      double var12 = var4.num(2, var8);
      double var14 = var4.num(3, 0.0);
      double var16 = num(this.get(var3, var4.name), var12);
      String var18 = this.gstr("Slider Style", "Pill");
      float var19 = "Classic".equals(var18) ? 50.0F : 46.0F;
      float var20 = var5;
      float var21 = var7 - var19 - 12.0F;
      float var22 = (float)((var16 - var8) / Math.max(1.0E-9, var10 - var8));
      float var23 = this.an.to("sl:" + var2, var22, 22.0F);
      boolean var24 = this.drag != null && var2.equals(this.dragId);
      float var25 = this.an.to("slh:" + var2, !this.in(var5 - 6.0F, var6 - 12.0F, var21 + 12.0F, 24.0F) && !var24 ? 0.0F : 1.0F, 16.0F);
      String var26 = fmt(var16, var14);
      int var27 = var14 > 0.0 ? (int)Math.round((var10 - var8) / var14) : 0;
      switch (var18) {
         case "Minimal":
            float var41 = 3.0F + var25;
            var1.rect(var5, var6 - var41 / 2.0F, var21, var41, var41 / 2.0F, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.16F), 0.9F));
            var1.rect(var5, var6 - var41 / 2.0F, Math.max(var41, var21 * var23), var41, var41 / 2.0F, this.th.accent);
            float var45 = var5 + var21 * var23;
            float var46 = 5.0F + 1.5F * var25;
            var1.circle(var45, var6, var46, this.th.bg | 0xFF000000);
            var1.ring(var45, var6, var46, 2.0F, this.th.accent);
            break;
         case "Classic":
            var1.rect(var5, var6 - 3.0F, var21, 6.0F, 3.0F, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.14F), 0.9F));
            var1.gradient(var5, var6 - 3.0F, Math.max(6.0F, var21 * var23), 6.0F, 3.0F, this.th.accent2, this.th.accent, true);
            if (var25 > 0.01F || var24) {
               var1.shadow(var5, var6 - 3.0F, var21 * var23, 6.0F, 3.0F, 10.0F, Theme.a(this.th.accent, 0.4F * var25));
            }

            float var40 = var5 + var21 * var23;
            float var44 = 7.0F + 2.0F * var25;
            var1.glow(var40, var6, var44 * 2.4F, Theme.a(this.th.accent, 0.35F * var25));
            var1.circle(var40, var6, var44, -1);
            var1.ring(var40, var6, var44 - 1.0F, 2.0F, this.th.accent);
            break;
         default:
            float var30 = 10.0F + 2.0F * var25;
            float var31 = var30 / 2.0F;
            float var32 = var6 - var30 / 2.0F;
            var1.rect(var5, var32, var21, var30, var31, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.1F), 0.92F));
            var1.stroke(var5, var32, var21, var30, var31, 1.0F, Theme.a(this.th.border, 0.5F));
            float var33 = Math.max(var30, var21 * var23);
            if (var25 > 0.01F) {
               var1.shadow(var5, var32, var33, var30, var31, 10.0F, Theme.a(this.th.accent, 0.35F * var25));
            }

            var1.gradient(var5, var32, var33, var30, var31, this.th.accent2, this.th.accent, true);
            var1.gradient(var5, var32, var33, var30 / 2.0F, var31, Theme.a(-1, 0.22F), Theme.a(-1, 0.0F), false);
            if (var27 > 1 && var27 <= 12) {
               for (int var34 = 1; var34 < var27; var34++) {
                  float var35 = var20 + var21 * var34 / var27;
                  boolean var36 = var35 < var20 + var33 - var31;
                  var1.circle(var35, var6, 1.2F, var36 ? Theme.a(-1, 0.45F) : Theme.a(this.th.text, 0.22F));
               }
            }

            float var47 = var20 + var33 - var31;
            var1.circle(var47, var6, var31 - 2.5F, -1);
            if (var25 > 0.02F) {
               float var48 = var1.textWidth("inter-sb", 10.5F, var26) + 14.0F;
               float var49 = 18.0F;
               float var37 = var32 - 6.0F - var49 - 3.0F * var25;
               float var38 = Math.max(var20 - 4.0F, Math.min(var20 + var21 - var48 + 4.0F, var47 - var48 / 2.0F));
               var1.save();
               var1.alpha(var25);
               var1.shadow(var38, var37 + 2.0F, var48, var49, 9.0F, 8.0F, Theme.a(-16777216, 0.35F));
               var1.rect(var38, var37, var48, var49, 9.0F, this.th.accent);
               var1.text("inter-sb", 10.5F, var38 + var48 / 2.0F, var37 + var49 / 2.0F, 18, Theme.onColor(this.th.accent), var26);
               var1.restore();
            }
      }

      float var28 = var5 + var7 - var19;
      boolean var39 = this.focused != null && var2.equals(this.focusId);
      if (!"Classic".equals(var18) && !var39) {
         float var42 = this.an.to("slv:" + var2, this.in(var28, var6 - 11.0F, var19, 22.0F) ? 1.0F : 0.0F, 16.0F);
         var1.text("inter-sb", 11.5F, var28 + var19, var6, 20, Theme.mix(Theme.a(this.th.text, 0.85F), this.th.accent, Math.max(var42, var25 * 0.6F)), var26);
      } else {
         var1.rect(var28, var6 - 11.0F, var19, 22.0F, Math.max(0.0F, this.ctlR() - 2.0F), Theme.a(Theme.mix(this.th.bg, this.th.text, 0.06F), 0.85F));
         var1.stroke(var28, var6 - 11.0F, var19, 22.0F, Math.max(0.0F, this.ctlR() - 2.0F), 1.0F, var39 ? this.th.accent : Theme.a(this.th.border, 0.8F));
         var1.text("inter-med", 11.0F, var28 + var19 / 2.0F, var6, 18, this.th.text, var39 ? this.focused.text : var26);
      }

      this.hit(var28, var6 - 11.0F, var19, 22.0F, () -> {
         TextField var11 = new TextField(12);
         var11.set(var26);
         var11.allSelected = true;
         this.focusId = var2;
         this.focus(var11, () -> {
            try {
               double var10x = Double.parseDouble(var11.text.trim());
               this.set(var3, var4.name, snap(Math.max(var8, Math.min(var10, var10x)), var14, var8));
            } catch (NumberFormatException var12x) {
            }
         });
      }, null);
      Consumer<Float> var43 = var11 -> {
         double var12x = Math.max(0.0F, Math.min(1.0F, (var11 - var20) / var21));
         this.set(var3, var4.name, snap(var8 + var12x * (var10 - var8), var14, var8));
      };
      this.hit(var20 - 8.0F, var6 - 12.0F, var21 + 16.0F, 24.0F, () -> {
         this.dragId = var2;
         this.drag = var43;
         var43.accept(this.wmx);
      }, null);
   }

   private void minmax(Canvas var1, String var2, String var3, GuiData$Setting var4, float var5, float var6, float var7) {
      double var8 = var4.num(0, 0.0);
      double var10 = var4.num(1, 1.0);
      double var12 = var4.num(4, 0.0);
      double var14 = num(this.get(var3, var4.name + "_lo"), var4.num(2, var8));
      double var16 = num(this.get(var3, var4.name + "_hi"), var4.num(3, var10));
      float var18 = 74.0F;
      float var19 = var5;
      float var20 = var7 - var18 - 10.0F;
      float var21 = (float)((var14 - var8) / Math.max(1.0E-9, var10 - var8));
      float var22 = (float)((var16 - var8) / Math.max(1.0E-9, var10 - var8));
      float var23 = this.an.to("mmA:" + var2, var21, 22.0F);
      float var24 = this.an.to("mmB:" + var2, var22, 22.0F);
      if ("Classic".equals(this.gstr("Slider Style", "Pill"))) {
         var1.rect(var5, var6 - 3.0F, var20, 6.0F, 3.0F, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.14F), 0.9F));
         var1.gradient(var5 + var20 * var23, var6 - 3.0F, Math.max(4.0F, var20 * (var24 - var23)), 6.0F, 3.0F, this.th.accent2, this.th.accent, true);

         for (float var28 : new float[]{var23, var24}) {
            float var29 = var19 + var20 * var28;
            var1.circle(var29, var6, 7.0F, -1);
            var1.ring(var29, var6, 6.0F, 2.0F, this.th.accent);
         }
      } else {
         boolean var34 = "Minimal".equals(this.gstr("Slider Style", "Pill"));
         float var35 = var34 ? 3.0F : 10.0F;
         float var36 = var35 / 2.0F;
         var1.rect(var5, var6 - var36, var20, var35, var36, Theme.a(Theme.mix(this.th.bg, this.th.text, var34 ? 0.16F : 0.1F), 0.92F));
         float var37 = var5 + var20 * var23;
         float var38 = var5 + var20 * var24;
         if (var34) {
            var1.rect(var37, var6 - var36, Math.max(var35, var38 - var37), var35, var36, this.th.accent);
         } else {
            var1.gradient(var37 - var36, var6 - var36, Math.max(var35, var38 - var37 + var35), var35, var36, this.th.accent2, this.th.accent, true);
            var1.gradient(var37 - var36, var6 - var36, Math.max(var35, var38 - var37 + var35), var36, var36, Theme.a(-1, 0.22F), Theme.a(-1, 0.0F), false);
         }

         for (float var33 : new float[]{var37, var38}) {
            if (var34) {
               var1.circle(var33, var6, 5.0F, this.th.bg | 0xFF000000);
               var1.ring(var33, var6, 5.0F, 2.0F, this.th.accent);
            } else {
               var1.circle(var33, var6, var36 - 2.5F, -1);
            }
         }
      }

      var1.text("inter-med", 11.0F, var5 + var7, var6, 20, this.th.text, fmt(var14, var12) + " – " + fmt(var16, var12));
      this.hit(var19 - 8.0F, var6 - 12.0F, var20 + 16.0F, 24.0F, () -> {
         double var14x = Math.max(0.0F, Math.min(1.0F, (this.wmx - var19) / var20));
         boolean var16x = Math.abs(var14x - var21) <= Math.abs(var14x - var22);
         this.dragId = var2;
         this.drag = var12xx -> {
            double var13x = Math.max(0.0F, Math.min(1.0F, (var12xx - var19) / var20));
            double var15 = snap(var8 + var13x * (var10 - var8), var12, var8);
            double var17 = num(this.get(var3, var4.name + "_lo"), var4.num(2, var8));
            double var19x = num(this.get(var3, var4.name + "_hi"), var4.num(3, var10));
            if (var16x) {
               this.set(var3, var4.name + "_lo", Math.min(var15, var19x));
            } else {
               this.set(var3, var4.name + "_hi", Math.max(var15, var17));
            }
         };
         this.drag.accept(this.wmx);
      }, null);
   }

   private void dropdown(Canvas var1, String var2, float var3, float var4, float var5, List<String> var6, String var7, Consumer<String> var8) {
      float var9 = 28.0F;
      float var11 = var4 - var9 / 2.0F;
      boolean var12 = this.pop != null && !this.pop.color && var2.equals(this.pop.id);
      float var13 = this.an.to("ddh:" + var2, !this.in(var3, var11, var5, var9) && !var12 ? 0.0F : 1.0F, 16.0F);
      var1.rect(var3, var11, var5, var9, this.ctlR(), Theme.a(Theme.mix(this.th.bg, this.th.text, 0.05F + 0.04F * var13), 0.85F));
      var1.stroke(
         var3, var11, var5, var9, this.ctlR(), 1.0F, var12 ? this.th.accent : Theme.mix(Theme.a(this.th.border, 0.9F), Theme.a(this.th.accent, 0.6F), var13)
      );
      var1.text("inter-med", 12.0F, var3 + 12.0F, var4, 17, this.th.text, this.ellipsize(var1, "inter-med", 12.0F, display(var7), var5 - 36.0F));
      float var14 = this.an.to("ddr:" + var2, var12 ? 1.0F : 0.0F, 14.0F);
      var1.save();
      var1.translate(var3 + var5 - 16.0F, var4);
      Icons.draw(var1, var14 > 0.5F ? "down" : "down", 0.0F, (var14 - 0.5F) * -2.0F, 12.0F, Theme.mix(this.th.muted, this.th.accent, var14));
      var1.restore();
      this.hit(var3, var11, var5, var9, () -> {
         if (var12) {
            this.pop = null;
         } else {
            ClickGui$Pop var10 = new ClickGui$Pop(this, var2, false);
            var10.options = var6;
            var10.current = var7;
            var10.pick = var8;
            var10.w = Math.max(var5, 170.0F);
            var10.x = var3 + var5 - var10.w;
            float var11x = Math.min(var6.size(), 9) * 28 + 10 + (var6.size() > 9 ? 36 : 0);
            var10.h = var11x;
            float var12x = this.wy + this.wh - (var11 + var9 + 6.0F);
            var10.y = !(var12x > var11x) && !(var11 - this.wy < var11x) ? var11 - 6.0F - var11x : var11 + var9 + 6.0F;
            int var13x = var6.indexOf(var7);
            if (var13x > 4 && var6.size() > 9) {
               var10.scrollT = (var13x - 4) * 28;
               var10.scrollY = var10.scrollT;
            }

            this.pop = var10;
            if (var6.size() > 9) {
               this.focus(var10.filter, null);
            }
         }
      }, null);
   }

   private void colorSwatch(Canvas var1, String var2, String var3, GuiData$Setting var4, float var5, float var6, float var7) {
      String var8 = str(this.get(var3, var4.name), String.valueOf(var4.defaultValue()));
      int var9 = this.resolveColor(var8);
      float var10 = 44.0F;
      float var11 = var5 + var7 - var10;
      boolean var12 = this.pop != null && this.pop.color && var2.equals(this.pop.id);
      var1.shadow(var11, var6 - 11.0F, var10, 22.0F, 7.0F, 8.0F, Theme.a(var9 | 0xFF000000, 0.45F));
      var1.rect(var11, var6 - 11.0F, var10, 22.0F, 7.0F, 0xFF000000 | var9);
      var1.stroke(var11, var6 - 11.0F, var10, 22.0F, 7.0F, 1.2F, var12 ? -1 : Theme.a(-1, 0.25F));
      String var13 = "theme".equals(var8) ? "Theme accent" : ("theme2".equals(var8) ? "Theme accent 2" : var8.toUpperCase(Locale.ROOT));
      var1.text("inter-med", 11.0F, var11 - 10.0F, var6, 20, this.th.muted, var13);
      this.hit(var11, var6 - 11.0F, var10, 22.0F, () -> {
         if (var12) {
            this.pop = null;
         } else {
            ClickGui$Pop var9x = new ClickGui$Pop(this, var2, true);
            var9x.module = var3;
            var9x.key = var4.name;
            var9x.w = 236.0F;
            var9x.h = 282.0F;
            var9x.x = var11 + var10 - var9x.w;
            var9x.y = var6 + 16.0F + var9x.h < this.wy + this.wh - 8.0F ? var6 + 16.0F : var6 - 16.0F - var9x.h;
            var9x.hsv = Theme.rgbToHsv(var9);
            var9x.filter.set(Theme.toHex(var9));
            this.pop = var9x;
         }
      }, null);
   }

   private void textInput(Canvas var1, String var2, float var3, float var4, float var5, String var6, String var7, Consumer<String> var8) {
      float var9 = 28.0F;
      float var11 = var4 - var9 / 2.0F;
      boolean var12 = this.focused != null && var2.equals(this.focusId);
      float var13 = this.an.to("tf:" + var2, var12 ? 1.0F : 0.0F, 14.0F);
      var1.rect(var3, var11, var5, var9, this.ctlR(), Theme.a(Theme.mix(this.th.bg, this.th.text, 0.05F), 0.85F));
      var1.stroke(var3, var11, var5, var9, this.ctlR(), 1.0F, Theme.mix(Theme.a(this.th.border, 0.9F), this.th.accent, var13));
      if (var13 > 0.01F) {
         var1.shadow(var3, var11, var5, var9, this.ctlR(), 10.0F, Theme.a(this.th.accent, 0.25F * var13));
      }

      var1.save();
      var1.scissor(var3 + 8.0F, var11, var5 - 16.0F, var9);
      String var14 = var12 ? this.focused.text : var6;
      if (var14.isEmpty() && !var12) {
         var1.text("inter", 12.0F, var3 + 11.0F, var4, 17, this.th.muted, var7.isEmpty() ? "Type…" : var7);
      } else {
         var1.text("inter", 12.0F, var3 + 11.0F, var4, 17, this.th.text, var14);
      }

      if (var12) {
         this.caret(var1, "inter", 12.0F, var3 + 11.0F, var4, this.focused);
      }

      var1.restore();
      this.hit(var3, var11, var5, var9, () -> {
         TextField var4x = new TextField(64);
         var4x.set(var6);
         this.focusId = var2;
         this.focus(var4x, () -> var8.accept(var4x.text));
      }, null);
   }

   private float drawMulti(Canvas var1, String var2, GuiData$Setting var3, float var4, float var5, float var6, int var7) {
      List<String> var10000 = var3.options();
      List<String> var9 = list(this.get(var2, var3.name), var3.defaultValue());
      var1.text("inter-med", 12.5F, var4, var5 + 18.0F, 17, Theme.a(this.th.text, 0.88F), var3.name);
      float var10 = var4;
      float var11 = var5 + 34.0F;

      for (String var13 : var10000) {
         float var14 = var1.textWidth("inter-med", 11.5F, var13) + 26.0F;
         if (var10 + var14 > var4 + var6) {
            var10 = var4;
            var11 += 32.0F;
         }

         boolean var15 = var9.contains(var13);
         float var16 = this.an.to("ms:" + var2 + "/" + var3.name + "/" + var13, var15 ? 1.0F : 0.0F, 14.0F);
         float var17 = this.in(var10, var11, var14, 26.0F) ? 1.0F : 0.0F;
         var1.rect(
            var10,
            var11,
            var14,
            26.0F,
            13.0F,
            Theme.mix(Theme.a(Theme.mix(this.th.bg, this.th.text, 0.06F + 0.04F * var17), 0.85F), Theme.a(this.th.accent, 0.25F), var16)
         );
         var1.stroke(var10, var11, var14, 26.0F, 13.0F, 1.0F, Theme.mix(Theme.a(this.th.border, 0.9F), this.th.accent, var16));
         var1.text("inter-med", 11.5F, var10 + var14 / 2.0F, var11 + 13.0F, 18, Theme.mix(this.th.muted, this.th.text, var16), var13);
         this.hit(var10, var11, var14, 26.0F, () -> {
            ArrayList<String> var4x = new ArrayList<>(list(this.get(var2, var3.name), var3.defaultValue()));
            if (!var4x.remove(var13)) {
               var4x.add(var13);
            }

            this.set(var2, var3.name, var4x);
         }, null);
         var10 += var14 + 8.0F;
      }

      return var11 + 36.0F;
   }

   private float drawIdList(Canvas var1, String var2, GuiData$Setting var3, float var4, float var5, float var6, int var7) {
      List<String> var8 = list(this.get(var2, var3.name), List.of());
      var1.text("inter-med", 12.5F, var4, var5 + 18.0F, 17, Theme.a(this.th.text, 0.88F), var3.name);
      var1.text("inter", 10.5F, var4 + var6, var5 + 18.0F, 20, this.th.muted, var8.size() + (var8.size() == 1 ? " entry" : " entries"));
      float var9 = var4;
      float var10 = var5 + 34.0F;
      String var11 = var2 + "/" + var3.name;

      for (String var13 : var8) {
         String var14 = var13.startsWith("minecraft:") ? var13.substring(10) : var13;
         float var15 = var1.textWidth("inter-med", 11.0F, var14) + 34.0F;
         if (var9 + var15 > var4 + var6) {
            var9 = var4;
            var10 += 32.0F;
         }

         var1.rect(var9, var10, var15, 26.0F, 8.0F, Theme.a(Theme.mix(this.th.bg, this.th.accent, 0.12F), 0.9F));
         var1.text("inter-med", 11.0F, var9 + 10.0F, var10 + 13.0F, 17, this.th.text, var14);
         float var16 = var9 + var15 - 14.0F;
         boolean var17 = this.in(var16 - 8.0F, var10, 16.0F, 26.0F);
         Icons.draw(var1, "close", var16, var10 + 13.0F, 10.0F, var17 ? this.th.accent : this.th.muted);
         this.hit(var16 - 9.0F, var10, 18.0F, 26.0F, () -> {
            ArrayList var4x = new ArrayList<>(list(this.get(var2, var3.name), List.of()));
            var4x.remove(var13);
            this.set(var2, var3.name, var4x);
         }, null);
         var9 += var15 + 8.0F;
      }

      boolean var18 = this.focused == this.addField && var11.equals(this.addFieldOwner);
      String var19 = var18 ? this.addField.text : "+ Add";
      float var20 = Math.max(70.0F, var1.textWidth("inter-med", 11.0F, var19) + 24.0F);
      if (var9 + var20 > var4 + var6) {
         var9 = var4;
         var10 += 32.0F;
      }

      var1.rect(var9, var10, var20, 26.0F, 8.0F, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.05F), 0.85F));
      var1.stroke(var9, var10, var20, 26.0F, 8.0F, 1.0F, var18 ? this.th.accent : Theme.a(this.th.border, 0.9F));
      var1.text("inter-med", 11.0F, var9 + 12.0F, var10 + 13.0F, 17, var18 ? this.th.text : this.th.accent, var19.isEmpty() ? "id…" : var19);
      if (var18) {
         this.caret(var1, "inter-med", 11.0F, var9 + 12.0F, var10 + 13.0F, this.addField);
      }

      this.hit(var9, var10, var20, 26.0F, () -> {
         this.addField.set("");
         this.addFieldOwner = var11;
         this.focus(this.addField, () -> {
            String var3xx = this.addField.text.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
            if (!var3xx.isEmpty()) {
               if (!var3xx.contains(":")) {
                  var3xx = "minecraft:" + var3xx;
               }

               ArrayList var4x = new ArrayList<>(list(this.get(var2, var3.name), List.of()));
               if (!var4x.contains(var3xx)) {
                  var4x.add(var3xx);
               }

               this.set(var2, var3.name, var4x);
               this.addField.set("");
            }
         });
      }, null);
      return var10 + 36.0F;
   }

   private void drawPop(Canvas var1) {
      ClickGui$Pop var2 = this.pop;
      float var3 = Anim.easeOutBack(Math.min(1.0F, (this.time - var2.openedAt) * this.an_speed() / 0.22F));
      this.layer = 1;
      this.noClip();
      var1.save();
      float var4 = var2.x + var2.w / 2.0F;
      float var5 = var2.y;
      var1.alpha(Math.min(1.0F, var3 * 1.4F));
      var1.translate(var4, var5);
      var1.scale(0.92F + 0.08F * var3);
      var1.translate(-var4, -var5 + (1.0F - var3) * -6.0F);
      var1.shadow(var2.x, var2.y + 8.0F, var2.w, var2.h, 12.0F, 30.0F, Theme.a(-16777216, 0.55F));
      var1.glass(var2.x, var2.y, var2.w, var2.h, 12.0F, 1.0F);
      var1.rect(var2.x, var2.y, var2.w, var2.h, 12.0F, Theme.a(Theme.mix(this.th.surface, this.th.bg, 0.3F), 0.94F));
      var1.stroke(var2.x, var2.y, var2.w, var2.h, 12.0F, 1.0F, Theme.a(this.th.accent, 0.45F));
      this.hit(var2.x, var2.y, var2.w, var2.h, () -> {}, () -> {});
      if (var2.color) {
         this.drawColorPop(var1, var2);
      } else {
         this.drawListPop(var1, var2);
      }

      var1.restore();
      this.layer = 0;
   }

   private void drawListPop(Canvas var1, ClickGui$Pop var2) {
      List<String> var3 = var2.options;
      float var4 = var2.y + 5.0F;
      if (var3.size() > 9) {
         float var5 = var2.x + 8.0F;
         float var6 = var2.y + 8.0F;
         float var7 = var2.w - 16.0F;
         var1.rect(var5, var6, var7, 26.0F, 8.0F, Theme.a(this.th.bg, 0.6F));
         Icons.draw(var1, "search", var5 + 13.0F, var6 + 13.0F, 11.0F, this.th.muted);
         String var8 = var2.filter.text;
         var1.text("inter", 11.5F, var5 + 24.0F, var6 + 13.0F, 17, var8.isEmpty() ? this.th.muted : this.th.text, var8.isEmpty() ? "Filter…" : var8);
         if (this.focused == var2.filter) {
            this.caret(var1, "inter", 11.5F, var5 + 24.0F, var6 + 13.0F, var2.filter);
         }

         this.hit(var5, var6, var7, 26.0F, () -> this.focus(var2.filter, null), null);
         var4 = var2.y + 40.0F;
         String var9 = var8.toLowerCase(Locale.ROOT);
         if (!var9.isEmpty()) {
            ArrayList<String> var10 = new ArrayList<>();

            for (String var12 : var3) {
               if (display(var12).toLowerCase(Locale.ROOT).contains(var9)) {
                  var10.add(var12);
               }
            }

            var3 = var10;
         }
      }

      float var19 = var2.y + var2.h - 5.0F - var4;
      float var20 = Math.max(0.0F, var3.size() * 28 - var19);
      var2.scrollT = Math.max(0.0F, Math.min(var20, var2.scrollT));
      var2.scrollY = var2.scrollY + (var2.scrollT - var2.scrollY) * 0.35F;
      var1.save();
      var1.scissor(var2.x, var4, var2.w, var19);
      float var21 = this.clipX;
      float var22 = this.clipY;
      float var23 = this.clipW;
      float var24 = this.clipH;
      this.clip(var2.x, var4, var2.w, var19);
      float var25 = var4 - var2.scrollY;
      int var26 = 0;

      for (String var14 : var3) {
         if (var25 + 28.0F >= var4 && var25 <= var4 + var19) {
            boolean var15 = var14.equals(var2.current);
            float var16 = Anim.easeOutCubic(((this.time - var2.openedAt) * this.an_speed() - var26 * 0.012F) / 0.2F);
            float var17 = this.an.to("po:" + var2.id + "/" + var14, this.in(var2.x + 5.0F, var25, var2.w - 10.0F, 28.0F) ? 1.0F : 0.0F, 20.0F);
            var1.save();
            var1.alpha(var16);
            var1.translate(0.0F, (1.0F - var16) * 4.0F);
            if (var15) {
               var1.rect(var2.x + 5.0F, var25 + 2.0F, var2.w - 10.0F, 24.0F, 7.0F, Theme.a(this.th.accent, 0.2F));
            }

            if (var17 > 0.01F) {
               var1.rect(var2.x + 5.0F, var25 + 2.0F, var2.w - 10.0F, 24.0F, 7.0F, Theme.a(this.th.text, 0.07F * var17));
            }

            var1.text(
               var15 ? "inter-sb" : "inter-med",
               12.0F,
               var2.x + 16.0F + var17 * 3.0F,
               var25 + 14.0F,
               17,
               var15 ? this.th.text : Theme.mix(this.th.muted, this.th.text, 0.4F + 0.6F * var17),
               this.ellipsize(var1, "inter-med", 12.0F, display(var14), var2.w - 48.0F)
            );
            if (var15) {
               Icons.draw(var1, "check", var2.x + var2.w - 20.0F, var25 + 14.0F, 12.0F, this.th.accent);
            }

            var1.restore();
            this.hit(var2.x + 5.0F, var25, var2.w - 10.0F, 28.0F, () -> {
               var2.pick.accept(var14);
               this.pop = null;
               this.focused = null;
            }, null);
         }

         var25 += 28.0F;
         var26++;
      }

      this.clipX = var21;
      this.clipY = var22;
      this.clipW = var23;
      this.clipH = var24;
      var1.restore();
      if (var20 > 0.0F) {
         float var27 = Math.max(20.0F, var19 * var19 / (var19 + var20));
         var1.rect(var2.x + var2.w - 5.0F, var4 + (var19 - var27) * (var2.scrollY / var20), 3.0F, var27, 1.5F, Theme.a(this.th.text, 0.25F));
      }

      if (var3.isEmpty()) {
         var1.text("inter", 11.5F, var2.x + var2.w / 2.0F, var4 + 20.0F, 18, this.th.muted, "No matches");
      }
   }

   private void drawColorPop(Canvas var1, ClickGui$Pop var2) {
      float var3 = var2.x + 14.0F;
      float var4 = var2.y + 14.0F;
      float var5 = var2.w - 28.0F;
      float[] var6 = var2.hsv;
      int var7 = 0xFF000000 | Theme.hsvToRgb(var6[0], 1.0F, 1.0F);
      float var8 = 130.0F;
      var1.gradient(var3, var4, var5, var8, 8.0F, -1, var7, true);
      var1.gradient(var3, var4, var5, var8, 8.0F, 0, -16777216, false);
      float var9 = var3 + var6[1] * var5;
      float var10 = var4 + (1.0F - var6[2]) * var8;
      var1.ring(var9, var10, 7.0F, 2.5F, -1);
      var1.ring(var9, var10, 8.5F, 1.0F, 1711276032);
      this.hit(var3, var4, var5, var8, () -> {
         this.drag2 = var7x -> {
            var6[1] = Math.max(0.0F, Math.min(1.0F, (var7x[0] - var3) / var5));
            var6[2] = Math.max(0.0F, Math.min(1.0F, 1.0F - (var7x[1] - var4) / var8));
            this.commitColor(var2);
         };
         this.drag2.accept(new float[]{this.wmx, this.wmy});
      }, null);
      float var11 = var4 + var8 + 12.0F;
      float var12 = 12.0F;

      for (int var13 = 0; var13 < 6; var13++) {
         int var14 = 0xFF000000 | Theme.hsvToRgb(var13 / 6.0F, 1.0F, 1.0F);
         int var15 = 0xFF000000 | Theme.hsvToRgb((var13 + 1) / 6.0F, 1.0F, 1.0F);
         float var16 = var3 + var5 * var13 / 6.0F;
         var1.gradient(
            var16 - (var13 > 0 ? 0.5F : 0.0F),
            var11,
            var5 / 6.0F + (var13 > 0 ? 0.5F : 0.0F),
            var12,
            var13 != 0 && var13 != 5 ? 0.0F : 6.0F,
            var14,
            var15,
            true
         );
      }

      float var24 = var3 + var6[0] * var5;
      var1.rect(var24 - 3.0F, var11 - 3.0F, 6.0F, var12 + 6.0F, 3.0F, -1);
      var1.stroke(var24 - 3.0F, var11 - 3.0F, 6.0F, var12 + 6.0F, 3.0F, 1.0F, 1711276032);
      this.hit(var3, var11 - 4.0F, var5, var12 + 8.0F, () -> {
         this.drag = var5x -> {
            var6[0] = Math.max(0.0F, Math.min(0.9999F, (var5x - var3) / var5));
            this.commitColor(var2);
         };
         this.drag.accept(this.wmx);
      }, null);
      float var25 = var11 + var12 + 14.0F;
      int var26 = Theme.hsvToRgb(var6[0], var6[1], var6[2]);
      var1.rect(var3, var25, 30.0F, 26.0F, 7.0F, 0xFF000000 | var26);
      boolean var27 = this.focused == var2.filter;
      var1.rect(var3 + 38.0F, var25, 92.0F, 26.0F, 7.0F, Theme.a(this.th.bg, 0.6F));
      var1.stroke(var3 + 38.0F, var25, 92.0F, 26.0F, 7.0F, 1.0F, var27 ? this.th.accent : Theme.a(this.th.border, 0.9F));
      var1.text("inter-med", 11.5F, var3 + 48.0F, var25 + 13.0F, 17, this.th.text, var27 ? var2.filter.text : Theme.toHex(var26));
      if (var27) {
         this.caret(var1, "inter-med", 11.5F, var3 + 48.0F, var25 + 13.0F, var2.filter);
      }

      this.hit(var3 + 38.0F, var25, 92.0F, 26.0F, () -> {
         var2.filter.set(Theme.toHex(var26));
         var2.filter.allSelected = true;
         this.focus(var2.filter, () -> {
            int var3xx = Theme.hex(var2.filter.text, -1);
            if (var3xx >= 0 && var2.filter.text.replace("#", "").length() == 6) {
               float[] var4x = Theme.rgbToHsv(var3xx);
               var6[0] = var4x[0];
               var6[1] = var4x[1];
               var6[2] = var4x[2];
               this.set(var2.module, var2.key, Theme.toHex(var3xx));
            }
         });
      }, null);
      String[][] var17 = new String[][]{{"theme", "Follow theme accent"}, {"theme2", "Follow theme accent 2"}};

      for (int var18 = 0; var18 < 2; var18++) {
         String var19 = var17[var18][0];
         float var20 = var25 + 34.0F + var18 * 32;
         boolean var21 = var19.equals(str(this.get(var2.module, var2.key), ""));
         int var22 = var18 == 0 ? this.th.accent : this.th.accent2;
         float var23 = this.an.to("cpb:" + var18, this.in(var3, var20, var5, 26.0F) ? 1.0F : 0.0F, 16.0F);
         var1.rect(var3, var20, var5, 26.0F, 7.0F, Theme.a(var22, (var21 ? 0.32F : 0.12F) + 0.08F * var23));
         var1.stroke(var3, var20, var5, 26.0F, 7.0F, 1.0F, Theme.a(var22, var21 ? 0.9F : 0.35F + 0.3F * var23));
         var1.circle(var3 + 14.0F, var20 + 13.0F, 5.0F, var22);
         var1.text("inter-med", 11.0F, var3 + 26.0F, var20 + 13.0F, 17, this.th.text, var17[var18][1]);
         if (var21) {
            Icons.draw(var1, "check", var3 + var5 - 14.0F, var20 + 13.0F, 11.0F, var22);
         }

         this.hit(var3, var20, var5, 26.0F, () -> {
            this.set(var2.module, var2.key, var19);
            this.toast("Colour follows the theme");
         }, null);
      }
   }

   private void commitColor(ClickGui$Pop var1) {
      this.set(var1.module, var1.key, Theme.toHex(Theme.hsvToRgb(var1.hsv[0], var1.hsv[1], var1.hsv[2])));
   }

   private boolean inPop(float var1, float var2) {
      return this.pop != null && var1 >= this.pop.x && var2 >= this.pop.y && var1 <= this.pop.x + this.pop.w && var2 <= this.pop.y + this.pop.h;
   }

   private float drawThemes(Canvas var1, float var2, float var3, float var4, float var5) {
      var3 = this.row(var1, "§theme", "Theme colours for visuals", var2 + 10.0F, var3, var4 - 20.0F, 0, (var2x, var3x, var4x) -> {
         boolean var5x = this.store.themeColorsEnabled();
         float var6x = var2x + var4x - 38.0F;
         this.drawSwitch(var1, "sw:themecolors", var6x, var3x - 11.0F, 38.0F, 22.0F, var5x);
         this.hit(var6x - 4.0F, var3x - 15.0F, 46.0F, 30.0F, () -> this.store.setThemeColorsEnabled(!var5x), null);
         return 22.0F;
      }) + 8.0F;
      float var6 = 172.0F;
      float var7 = 96.0F;
      float var8 = 12.0F;
      int var9 = Math.max(1, (int)((var4 + var8) / (var6 + var8)));
      var6 = (var4 - var8 * (var9 - 1)) / var9;
      String var10 = this.store.themeName();
      int var11 = 0;

      for (Entry var13 : this.data.themes.entrySet()) {
         String var14 = (String)var13.getKey();
         List var15 = (List)var13.getValue();
         int var16 = var11 % var9;
         int var17 = var11 / var9;
         float var18 = var2 + var16 * (var6 + var8);
         float var19 = var3 + var17 * (var7 + var8);
         float var20 = Anim.easeOutCubic((var5 - 0.012F * var11) / 0.32F);
         boolean var21 = var14.equals(var10);
         float var22 = this.an.to("th:" + var14, this.in(var18, var19, var6, var7) ? 1.0F : 0.0F, 14.0F);
         int var23 = 0xFF000000 | Theme.hex((String)var15.get(0), 8947848);
         int var24 = 0xFF000000 | Theme.hex((String)var15.get(1), 6710886);
         int var25 = 0xFF000000 | Theme.hex((String)var15.get(2), 1118481);
         int var26 = 0xFF000000 | Theme.hex((String)var15.get(3), 2236962);
         int var27 = 0xFF000000 | Theme.hex((String)var15.get(4), 3355443);
         float var28 = -3.0F * var22;
         var1.save();
         var1.alpha(var20);
         var1.translate(0.0F, (1.0F - var20) * 14.0F + var28);
         var1.shadow(var18, var19 + 4.0F, var6, var7, 12.0F, 16.0F + 8.0F * var22, Theme.a(var21 ? var23 : -16777216, var21 ? 0.45F : 0.3F + 0.1F * var22));
         var1.gradient(var18, var19, var6, var7, 12.0F, var26, var25, false);
         var1.glow(var18 + var6 - 26.0F, var19 + 24.0F, 42.0F, Theme.a(var23, 0.35F + 0.25F * var22));
         var1.stroke(var18, var19, var6, var7, 12.0F, var21 ? 2.0F : 1.0F, var21 ? var23 : Theme.a(var27, 0.9F));
         int var29 = Theme.luma(var26) > 0.55F ? -15329251 : -1184272;
         var1.text("inter-sb", 13.0F, var18 + 14.0F, var19 + 22.0F, 17, var29, var14);

         for (int var30 = 0; var30 < 5; var30++) {
            int var31 = 0xFF000000 | Theme.hex((String)var15.get(var30), 8947848);
            var1.circle(var18 + 22.0F + var30 * 22, var19 + var7 - 24.0F, 8.0F, var31);
            var1.ring(var18 + 22.0F + var30 * 22, var19 + var7 - 24.0F, 8.0F, 1.0F, Theme.a(-1, 0.18F));
         }

         var1.gradient(var18 + 14.0F, var19 + 38.0F, var6 - 28.0F, 5.0F, 2.5F, var23, var24, true);
         if (var21) {
            var1.circle(var18 + var6 - 18.0F, var19 + 20.0F, 9.0F, var23);
            Icons.draw(var1, "check", var18 + var6 - 18.0F, var19 + 20.0F, 10.0F, Theme.onColor(var23));
         }

         var1.restore();
         this.hit(var18, var19, var6, var7, () -> this.changeTheme(var14, var15), null);
         var11++;
      }

      int var34 = (this.data.themes.size() + var9 - 1) / var9;
      return var3 + var34 * (var7 + var8) + 10.0F;
   }

   private float drawProfiles(Canvas var1, float var2, float var3, float var4, float var5) {
      var3 = this.nameBar(var1, var2, var3, var4, "New profile name…", "Save current", var1x -> {
         this.store.saveProfile(var1x);
         this.toast("Saved profile " + var1x);
      });
      String var6 = this.store.activeProfile();
      List<String> var7 = this.store.profiles();
      float var8 = var2;

      for (String[] var13 : new String[][]{{"fimport", "Load from file…"}, {"ffolder", "Open configs folder"}}) {
         float var14 = var1.textWidth("inter-med", 12.0F, var13[1]) + 30.0F;
         Runnable var15 = "fimport".equals(var13[0]) ? this::pickAndImport : () -> this.openFolder(null);
         this.button(var1, var13[0], var8, var3, var14, 30.0F, var13[1], false, var15);
         var8 += var14 + 10.0F;
      }

      var3 += 46.0F;
      int var20 = 0;

      for (String var23 : var7) {
         boolean var25 = var23.equals(var6);
         var3 = this.listRow(
            var1,
            "prof:" + var23,
            var2,
            var3,
            var4,
            var20++,
            var5,
            var23,
            var25 ? "ACTIVE" : null,
            new String[]{"Load", "Overwrite", "Export", "Delete"},
            var2x -> {
               switch (var2x) {
                  case 0:
                     this.store.loadProfile(var23);
                     this.toast("Loaded " + var23);
                     break;
                  case 1:
                     this.confirm("ow:" + var23, () -> {
                        this.store.saveProfile(var23);
                        this.toast("Overwrote " + var23);
                     });
                     break;
                  case 2:
                     try {
                        this.toast("Saved configs/" + this.store.exportProfile(var23));
                     } catch (Exception var4x) {
                        this.toast("Export failed: " + var4x.getMessage());
                     }
                     break;
                  default:
                     this.confirm("del:" + var23, () -> {
                        this.store.deleteProfile(var23);
                        this.toast("Deleted " + var23);
                     });
               }
            },
            var25
         );
      }

      if (var7.isEmpty()) {
         var3 = this.empty(var1, var2, var3, var4, "No profiles yet. Save your current setup above.");
      }

      var3 += 8.0F;
      var1.text("inter-sb", 10.0F, var2 + 6.0F, var3 + 10.0F, 17, Theme.a(this.th.accent, 0.9F), "FILES IN CLARITY/CONFIGS");
      var3 += 26.0F;
      List<Path> var22 = this.store.configFiles();
      int var24 = 0;

      for (Path var27 : var22) {
         String var28 = var27.getFileName().toString();
         var3 = this.listRow(
            var1,
            "file:" + var28,
            var2,
            var3,
            var4,
            var20 + var24++,
            var5,
            var28,
            null,
            new String[]{"Load", "Import"},
            var2x -> this.importFile(var27, var2x == 0),
            false
         );
      }

      if (var22.isEmpty()) {
         var3 = this.empty(var1, var2, var3, var4, "Exported profiles and .json configs you put in this folder show up here.");
      }

      return var3 + 10.0F;
   }

   private void importFile(Path var1, boolean var2) {
      try {
         String var3 = this.store.importProfile(var1, var2);
         this.toast((var2 ? "Loaded " : "Imported ") + var3);
      } catch (Exception var4) {
         this.toast("Can't load " + var1.getFileName() + ": " + var4.getMessage());
      }
   }

   private void pickAndImport() {
      if (!this.store.pickConfigFile(var1 -> {
         if (var1 != null) {
            if (var1 == ConfigFiles.NO_DIALOG) {
               this.openFolder("No file picker here: drop the .json in this folder, then press Load below");
            } else {
               this.importFile(var1, true);
            }
         }
      })) {
         this.openFolder("No file picker here: drop the .json in this folder, then press Load below");
      }
   }

   private void openFolder(String var1) {
      this.store.openConfigFolder(var2 -> {
         if (var2) {
            this.toast(var1 != null ? var1 : "Opened the configs folder");
         } else {
            this.store.setClipboard(this.store.configFolderPath());
            this.toast("Couldn't open a file manager. Folder path copied to clipboard");
         }
      });
   }

   private float drawBindSets(Canvas var1, float var2, float var3, float var4, float var5) {
      var3 = this.nameBar(var1, var2, var3, var4, "Bind set name…", "Save current binds", var1x -> {
         this.store.saveBindSet(var1x);
         this.toast("Saved bind set " + var1x);
      });
      List<String> var6 = this.store.bindSets();
      int var7 = 0;

      for (String var9 : var6) {
         var3 = this.listRow(var1, "bind:" + var9, var2, var3, var4, var7++, var5, var9, null, new String[]{"Load", "Overwrite", "Delete"}, var2x -> {
            switch (var2x) {
               case 0:
                  this.store.loadBindSet(var9);
                  this.toast("Loaded binds " + var9);
                  break;
               case 1:
                  this.confirm("bow:" + var9, () -> {
                     this.store.saveBindSet(var9);
                     this.toast("Overwrote " + var9);
                  });
                  break;
               default:
                  this.confirm("bdel:" + var9, () -> {
                     this.store.deleteBindSet(var9);
                     this.toast("Deleted " + var9);
                  });
            }
         }, false);
      }

      if (var6.isEmpty()) {
         var3 = this.empty(var1, var2, var3, var4, "No bind sets yet. Save your current keybinds above.");
      }

      return var3 + 10.0F;
   }

   private float drawServers(Canvas var1, float var2, float var3, float var4, float var5) {
      String var6 = this.store.currentServer();
      String var7 = this.store.activeProfile();
      float var8 = 56.0F;
      var1.rect(var2, var3, var4, var8, 12.0F, Theme.a(Theme.mix(this.th.bg, this.th.accent, 0.08F), 0.7F));
      var1.stroke(var2, var3, var4, var8, 12.0F, 1.0F, Theme.a(this.th.accent, 0.35F));
      var1.text("inter-med", 11.0F, var2 + 16.0F, var3 + 19.0F, 17, this.th.muted, "Current server");
      var1.text("inter-sb", 14.0F, var2 + 16.0F, var3 + 38.0F, 17, this.th.text, var6 != null && !var6.isEmpty() ? var6 : "Not connected");
      if (var6 != null && !var6.isEmpty() && var7 != null && !var7.isEmpty()) {
         String var9 = "Auto-apply “" + var7 + "” here";
         float var10 = var1.textWidth("inter-sb", 11.5F, var9) + 28.0F;
         this.button(var1, "srvmap", var2 + var4 - 16.0F - var10, var3 + var8 / 2.0F - 15.0F, var10, 30.0F, var9, true, () -> {
            this.store.mapServer(var6, var7);
            this.toast("Mapped " + var6);
         });
      }

      var3 += var8 + 14.0F;
      int var14 = 0;

      for (Entry var11 : this.store.serverProfiles().entrySet()) {
         String var12 = (String)var11.getKey();
         var3 = this.listRow(
            var1,
            "srv:" + var12,
            var2,
            var3,
            var4,
            var14++,
            var5,
            var12,
            (String)var11.getValue(),
            new String[]{"Remove"},
            var2x -> this.confirm("srvdel:" + var12, () -> {
               this.store.unmapServer(var12);
               this.toast("Removed " + var12);
            }),
            false
         );
      }

      if (this.store.serverProfiles().isEmpty()) {
         var3 = this.empty(var1, var2, var3, var4, "No server mappings yet.");
      }

      return var3 + 10.0F;
   }

   private float drawGuiPage(Canvas var1, float var2, float var3, float var4, float var5) {
      float var6 = this.gnum("Card Rounding", 14.0);
      int var7 = 0;

      for (Entry var9 : GUI_SECTIONS.entrySet()) {
         String var10 = (String)var9.getKey();
         float var11 = Anim.easeOutCubic((var5 - 0.04F * var7) / 0.34F);
         var1.save();
         var1.alpha(var11);
         var1.translate(0.0F, this.pageSlide ? (1.0F - var11) * 12.0F : 0.0F);
         var1.text("inter-sb", 10.0F, var2 + 6.0F, var3 + 10.0F, 17, Theme.a(this.th.accent, 0.9F), var10.toUpperCase(Locale.ROOT));
         var3 += 22.0F;
         float var13 = this.measured.getOrDefault("§gui:" + var10, 120.0F);
         var1.rect(var2, var3, var4, var13, var6, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.035F), this.gnum("Card Opacity", 0.62)));
         var1.stroke(var2, var3, var4, var13, var6, 1.0F, Theme.a(this.th.border, 0.6F));
         float var14 = this.drawSettings(var1, "Click GUI", (List<GuiData$Setting>)var9.getValue(), var2 + 20.0F, var3 + 6.0F, var4 - 40.0F);
         if ("General".equals(var10)) {
            boolean var15 = this.store.webMode();
            String var16 = var15 ? "Open the web GUI" : "Switch to the web GUI";
            float var17 = var1.textWidth("inter-med", 12.0F, var16) + 34.0F;
            this.button(var1, "openweb", var2 + var4 - 20.0F - var17, var14 + 4.0F, var17, 30.0F, var16, false, var15 ? this.store::openWebGui : () -> {
               this.store.switchToWebGui();
               this.close();
            });
            var14 += 42.0F;
         }

         var14 += 6.0F;
         this.measured.put("§gui:" + var10, var14 - var3);
         var1.restore();
         var3 = var14 + 18.0F;
         var7++;
      }

      return var3;
   }

   private void changeTheme(String var1, List<String> var2) {
      if (!var1.equals(this.store.themeName())) {
         this.themeStyle = this.gstr("Theme Transition", "Fade");
         if ("None".equals(this.themeStyle)) {
            this.store.applyTheme(var1, var2);
            this.toast(var1 + " applied");
         } else if ("Fade".equals(this.themeStyle)) {
            this.oldTheme = this.th;
            this.store.applyTheme(var1, var2);
            this.themeAt = this.time;
            this.toast(var1 + " applied");
         } else {
            this.pendingThemeName = var1;
            this.pendingThemeCols = var2;
            this.themeOx = this.mx;
            this.themeOy = this.my;
            this.snapRequest = 2;
         }
      }
   }

   float themeP() {
      return this.themeAt < -50.0F ? 1.0F : Math.max(0.0F, Math.min(1.0F, (this.time - this.themeAt) * this.an_speed() / 0.95F));
   }

   private void drawThemeTransition(Canvas var1) {
      if (this.oldTheme != null && !(this.themeAt < -50.0F) && this.haveSnapshot && !"Fade".equals(this.themeStyle)) {
         float var2 = this.themeP();
         if (!(var2 >= 1.0F)) {
            float var3 = var2 < 0.5F ? 4.0F * var2 * var2 * var2 : 1.0F - (float)Math.pow(-2.0F * var2 + 2.0F, 3.0) / 2.0F;
            String var4 = this.themeStyle;
            switch (var4) {
               case "Wipe":
                  float var16 = 0.35F;
                  float var17 = -this.sh * var16 - 40.0F + var3 * (this.sw + this.sh * var16 + 80.0F);
                  var1.snapPiece(new float[]{var17, 0.0F, this.sw, 0.0F, this.sw, this.sh, var17 + this.sh * var16, this.sh}, this.sw, this.sh, 1.0F);
                  float var18 = (float)Math.sin(Math.PI * var2);
                  var1.line(var17, 0.0F, var17 + this.sh * var16, this.sh, 22.0F, Theme.a(this.th.accent, 0.18F * var18));
                  var1.line(var17, 0.0F, var17 + this.sh * var16, this.sh, 3.0F, Theme.a(Theme.mix(this.th.accent, -1, 0.4F), 0.9F * var18));
                  break;
               case "Fade":
                  var1.snapPiece(new float[]{0.0F, 0.0F, this.sw, 0.0F, this.sw, this.sh, 0.0F, this.sh}, this.sw, this.sh, 1.0F - Anim.ease(var2));
                  break;
               default:
                  float var6 = this.themeOx;
                  float var7 = this.themeOy;
                  float var8 = 0.0F;

                  for (float[] var12 : new float[][]{{0.0F, 0.0F}, {this.sw, 0.0F}, {0.0F, this.sh}, {this.sw, this.sh}}) {
                     var8 = Math.max(var8, (float)Math.hypot(var12[0] - var6, var12[1] - var7));
                  }

                  float var19 = Math.max(0.5F, var3 * var8);
                  var1.snapHole(var6, var7, var19, this.sw, this.sh, 1.0F);
                  float var20 = 1.0F - Anim.ease(var2);
                  var1.ring(var6, var7, var19, 26.0F, Theme.a(this.th.accent, 0.1F * var20));
                  var1.ring(var6, var7, var19, 2.5F, Theme.a(Theme.mix(this.th.accent, -1, 0.35F), 0.95F * var20));
                  var1.ring(var6, var7, Math.max(0.5F, var19 * 0.9F), 1.2F, Theme.a(this.th.accent2, 0.5F * var20));

                  for (int var21 = 0; var21 < 36; var21++) {
                     double var22 = var21 * (Math.PI / 18) + hashf(var21) * 0.3;
                     float var14 = var19 + (hashf(var21 + 50) - 0.5F) * 18.0F;
                     float var15 = 1.2F + 2.0F * hashf(var21 + 99);
                     var1.circle(
                        var6 + (float)Math.cos(var22) * var14,
                        var7 + (float)Math.sin(var22) * var14,
                        var15,
                        Theme.a(var21 % 2 == 0 ? this.th.accent : this.th.accent2, var20 * (0.5F + 0.5F * hashf(var21 + 7)))
                     );
                  }

                  if (var2 < 0.25F) {
                     var1.glow(var6, var7, 30.0F + 120.0F * var2, Theme.a(this.th.accent, 0.6F * (1.0F - var2 / 0.25F)));
                  }
            }
         }
      }
   }

   private static float hashf(int var0) {
      double var1 = Math.sin(var0 * 127.1 + 311.7) * 43758.5453;
      return (float)(var1 - Math.floor(var1));
   }

   private float closeDur() {
      String var1 = this.closeStyle;

      return switch (var1) {
         case "Shatter" -> 1.0F;
         case "Crumble" -> 1.15F;
         case "Slice" -> 0.7F;
         case "Implode" -> 0.8F;
         case "CRT" -> 0.62F;
         default -> 0.28F;
      };
   }

   float closeT() {
      return this.closeStart < 0.0F ? 0.0F : Math.max(0.0F, (this.time - this.closeStart) * this.an_speed() / this.closeDur());
   }

   private void buildShards() {
      this.layoutWindow(1.0F);
      Random var1 = new Random((long)(this.time * 1000.0F) ^ 24301L);
      ArrayList<float[]> var2 = new ArrayList<>();
      String var3 = this.closeStyle;
      switch (var3) {
         case "Shatter":
         case "Crumble":
         case "Implode":
            int var16 = "Shatter".equals(this.closeStyle) ? 8 : ("Crumble".equals(this.closeStyle) ? 11 : 8);
            int var17 = "Shatter".equals(this.closeStyle) ? 5 : ("Crumble".equals(this.closeStyle) ? 7 : 5);
            float var18 = "Crumble".equals(this.closeStyle) ? 0.22F : 0.38F;
            float[][][] var19 = new float[var16 + 1][var17 + 1][];

            for (int var9 = 0; var9 <= var16; var9++) {
               for (int var10 = 0; var10 <= var17; var10++) {
                  float var11 = var9 > 0 && var9 < var16 ? (var1.nextFloat() - 0.5F) * var18 : 0.0F;
                  float var12 = var10 > 0 && var10 < var17 ? (var1.nextFloat() - 0.5F) * var18 : 0.0F;
                  var19[var9][var10] = new float[]{this.wx + this.ww * (var9 + var11) / var16, this.wy + this.wh * (var10 + var12) / var17};
               }
            }

            for (int var20 = 0; var20 < var16; var20++) {
               for (int var21 = 0; var21 < var17; var21++) {
                  float[] var22 = var19[var20][var21];
                  float[] var23 = var19[var20 + 1][var21];
                  float[] var13 = var19[var20 + 1][var21 + 1];
                  float[] var14 = var19[var20][var21 + 1];
                  if ("Shatter".equals(this.closeStyle)) {
                     if (var1.nextBoolean()) {
                        var2.add(piece(var1, var21, var17, var22, var23, var13));
                        var2.add(piece(var1, var21, var17, var22, var13, var14));
                     } else {
                        var2.add(piece(var1, var21, var17, var22, var23, var14));
                        var2.add(piece(var1, var21, var17, var23, var13, var14));
                     }
                  } else {
                     var2.add(piece(var1, var21, var17, var22, var23, var13, var14));
                  }
               }
            }
            break;
         case "Slice":
            byte var15 = 14;

            for (int var6 = 0; var6 < 14; var6++) {
               float var7 = this.wy + this.wh * var6 / 14;
               float var8 = this.wy + this.wh * (var6 + 1) / 14;
               var2.add(
                  piece(
                     var1,
                     var6,
                     14,
                     new float[]{this.wx - 60.0F, var7},
                     new float[]{this.wx + this.ww + 60.0F, var7},
                     new float[]{this.wx + this.ww + 60.0F, var8},
                     new float[]{this.wx - 60.0F, var8}
                  )
               );
            }
            break;
         default:
            float var5 = 70.0F;
            var2.add(
               piece(
                  var1,
                  0,
                  1,
                  new float[]{this.wx - var5, this.wy - var5},
                  new float[]{this.wx + this.ww + var5, this.wy - var5},
                  new float[]{this.wx + this.ww + var5, this.wy + this.wh + var5},
                  new float[]{this.wx - var5, this.wy + this.wh + var5}
               )
            );
      }

      this.shards = var2.toArray(new float[0][]);
   }

   private static float[] piece(Random var0, int var1, int var2, float[]... var3) {
      int var4 = var3.length;
      float[] var5 = new float[1 + 2 * var4 + 6];
      var5[0] = var4;
      float var6 = 0.0F;
      float var7 = 0.0F;

      for (int var8 = 0; var8 < var4; var8++) {
         var5[1 + 2 * var8] = var3[var8][0];
         var5[2 + 2 * var8] = var3[var8][1];
         var6 += var3[var8][0];
         var7 += var3[var8][1];
      }

      int var9 = 1 + 2 * var4;
      var5[var9] = var6 / var4;
      var5[var9 + 1] = var7 / var4;
      var5[var9 + 2] = var0.nextFloat();
      var5[var9 + 3] = var0.nextFloat();
      var5[var9 + 4] = var0.nextFloat();
      var5[var9 + 5] = var2 <= 1 ? 0.0F : (float)var1 / (var2 - 1);
      return var5;
   }

   private static float[] poly(float[] var0) {
      int var1 = (int)var0[0];
      float[] var2 = new float[2 * var1];
      System.arraycopy(var0, 1, var2, 0, 2 * var1);
      return var2;
   }

   private void drawClose(Canvas var1, float var2) {
      float var3 = this.closeDur();
      float var4 = var2 * var3;
      this.layoutWindow(1.0F);
      if (this.shards != null && this.haveSnapshot && var1.hasSnapshot()) {
         float var5 = 1.0F - Anim.ease((var2 - 0.6F) / 0.4F);
         String var6 = this.closeStyle;
         switch (var6) {
            case "Shatter":
               float var35 = this.mx > this.wx && this.mx < this.wx + this.ww && this.my > this.wy && this.my < this.wy + this.wh ? this.mx : this.winCx;
               float var41 = this.mx > this.wx && this.mx < this.wx + this.ww && this.my > this.wy && this.my < this.wy + this.wh ? this.my : this.winCy;
               float var46 = (float)Math.hypot(this.ww, this.wh);
               var1.shadow(this.wx, this.wy + 18.0F, this.ww, this.wh, this.winR(), 60.0F, Theme.a(-16777216, 0.5F * (1.0F - Anim.ease(var2 * 3.0F))));

               for (float[] var61 : this.shards) {
                  int var64 = 1 + 2 * (int)var61[0];
                  float var67 = var61[var64];
                  float var69 = var61[var64 + 1];
                  float var71 = var61[var64 + 2];
                  float var73 = var61[var64 + 3];
                  float var75 = var61[var64 + 4];
                  float var77 = var67 - var35;
                  float var79 = var69 - var41;
                  float var80 = (float)Math.hypot(var77, var79);
                  if (var80 < 0.001F) {
                     var77 = var71 - 0.5F;
                     var79 = var73 - 0.5F;
                     var80 = (float)Math.hypot(var77, var79) + 0.001F;
                  }

                  float var81 = var80 / var46;
                  float var25 = Math.max(0.0F, var4 - 0.07F - 0.16F * var81);
                  float var26 = (220.0F + 380.0F * var71) * (1.25F - var81);
                  float var27 = var77 / var80 * var26 * var25;
                  float var28 = var79 / var80 * var26 * var25 + 850.0F * var25 * var25;
                  float var29 = (var75 - 0.5F) * 8.0F * var25;
                  float var30 = 1.0F + (var73 - 0.4F) * 0.35F * Math.min(1.0F, var25 * 2.0F);
                  var1.save();
                  var1.alpha(var5);
                  var1.translate(var67 + var27, var69 + var28);
                  var1.rotate(var29);
                  var1.scale(var30);
                  var1.translate(-var67, -var69);
                  var1.snapPiece(poly(var61), this.sw, this.sh, 1.0F);
                  if (var4 < 0.35F) {
                     var1.strokePoly(
                        poly(var61), 1.2F, Theme.a(Theme.mix(this.th.accent, -1, 0.6F), 0.9F * (1.0F - var4 / 0.35F) * Math.min(1.0F, var4 * 30.0F))
                     );
                  }

                  var1.restore();
               }

               if (var4 < 0.4F) {
                  var1.glow(var35, var41, 40.0F + 500.0F * var4, Theme.a(Theme.mix(this.th.accent, -1, 0.5F), 0.55F * (1.0F - var4 / 0.4F)));
               }
               break;
            case "Crumble":
               for (float[] var49 : this.shards) {
                  int var53 = 1 + 2 * (int)var49[0];
                  float var57 = var49[var53];
                  float var60 = var49[var53 + 1];
                  float var63 = var49[var53 + 2];
                  float var66 = var49[var53 + 3];
                  float var68 = var49[var53 + 4];
                  float var70 = var49[var53 + 5];
                  float var72 = (1.0F - var70) * 0.42F + var63 * 0.14F;
                  float var74 = Math.max(0.0F, var4 - var72);
                  float var76 = var74 == 0.0F && var4 > var72 - 0.12F ? (float)Math.sin(this.time * 70.0F + var66 * 20.0F) * 1.6F : 0.0F;
                  float var78 = (var66 - 0.5F) * 70.0F * var74 + var76;
                  float var23 = 1200.0F * var74 * var74;
                  float var24 = (var68 - 0.5F) * 3.2F * var74;
                  var1.save();
                  var1.alpha(Math.min(var5, 1.0F - Anim.ease((var74 - 0.35F) / 0.35F)));
                  var1.translate(var57 + var78, var60 + var23);
                  var1.rotate(var24);
                  var1.translate(-var57, -var60);
                  var1.snapPiece(poly(var49), this.sw, this.sh, 1.0F);
                  var1.restore();
               }
               break;
            case "Slice":
               int var33 = 0;

               for (float[] var52 : this.shards) {
                  int var56 = 1 + 2 * (int)var52[0];
                  float var59 = var33++ % 2 == 0 ? -1.0F : 1.0F;
                  float var62 = Math.max(0.0F, var4 - var52[var56 + 5] * 0.16F);
                  float var65 = var59 * (2600.0F * var62 * var62 + 40.0F * var62);
                  var1.save();
                  var1.alpha(1.0F - Anim.ease(var2 * 1.1F - 0.1F));
                  var1.translate(var65, 0.0F);
                  var1.snapPiece(poly(var52), this.sw, this.sh, 1.0F);
                  var1.restore();
               }

               if (var2 < 0.3F) {
                  for (int var39 = 1; var39 < 14; var39++) {
                     float var44 = this.wy + this.wh * var39 / 14.0F;
                     var1.line(this.wx, var44, this.wx + this.ww, var44, 1.2F, Theme.a(this.th.accent, 0.7F * (1.0F - var2 / 0.3F)));
                  }
               }
               break;
            case "Implode":
               float var31 = 0.0F;

               for (float[] var51 : this.shards) {
                  int var55 = 1 + 2 * (int)var51[0];
                  float var14 = var51[var55];
                  float var15 = var51[var55 + 1];
                  float var16 = var51[var55 + 2];
                  float var17 = var51[var55 + 4];
                  float var18 = Anim.ease(Math.min(1.0F, Math.max(0.0F, (var2 - var16 * 0.15F) / 0.7F)));
                  float var19 = var18 * var18;
                  float var20 = var14 + (this.winCx - var14) * var19;
                  float var21 = var15 + (this.winCy - var15) * var19;
                  float var22 = (2.5F + 3.0F * var17) * var19 * (var16 < 0.5F ? -1 : 1);
                  var1.save();
                  var1.alpha(1.0F - Anim.ease((var18 - 0.75F) / 0.25F));
                  var1.translate(var20, var21);
                  var1.rotate(var22);
                  var1.scale(Math.max(0.01F, 1.0F - var18));
                  var1.translate(-var14, -var15);
                  var1.snapPiece(poly(var51), this.sw, this.sh, 1.0F);
                  var1.restore();
                  var31 += var18;
               }

               var31 /= Math.max(1, this.shards.length);
               float var37 = Math.max(0.0F, (var2 - 0.82F) / 0.18F);
               var1.glow(
                  this.winCx, this.winCy, 20.0F + 70.0F * var31 + 260.0F * var37, Theme.a(Theme.mix(this.th.accent, -1, 0.3F), 0.7F * var31 * (1.0F - var37))
               );
               if (var37 > 0.0F) {
                  var1.ring(this.winCx, this.winCy, 10.0F + 300.0F * var37, 2.0F, Theme.a(this.th.accent, 0.8F * (1.0F - var37)));
               }
               break;
            case "CRT":
               float[] var8 = this.shards[0];
               float var9 = Anim.ease(Math.min(1.0F, var2 / 0.5F));
               float var10 = Anim.ease(Math.max(0.0F, (var2 - 0.5F) / 0.32F));
               float var11 = Math.max(0.006F, 1.0F - var9);
               float var12 = Math.max(0.004F, (1.0F + 0.06F * var9) * (1.0F - var10));
               var1.save();
               var1.translate(this.winCx, this.winCy);
               var1.scale2(var12, var11);
               var1.translate(-this.winCx, -this.winCy);
               if (var2 < 0.82F) {
                  var1.snapPiece(poly(var8), this.sw, this.sh, 1.0F);
                  var1.rect(this.wx, this.wy, this.ww, this.wh, this.winR(), Theme.a(-1, 0.9F * var9));
               }

               var1.restore();
               if (var2 > 0.4F && var2 < 0.85F) {
                  var1.line(this.winCx - this.ww / 2.0F * var12, this.winCy, this.winCx + this.ww / 2.0F * var12, this.winCy, 3.0F, Theme.a(-1, 0.9F));
               }

               float var13 = Math.max(0.0F, (var2 - 0.7F) / 0.3F);
               if (var2 > 0.6F) {
                  var1.glow(this.winCx, this.winCy, 26.0F * (1.0F - var13) + 6.0F, Theme.a(-1, 0.9F * (1.0F - var13)));
               }
               break;
            default:
               var1.save();
               var1.alpha(1.0F - Anim.ease(var2));
               var1.translate(this.winCx, this.winCy);
               var1.scale(1.0F - 0.06F * Anim.ease(var2));
               var1.translate(-this.winCx, -this.winCy);
               var1.snapPiece(poly(this.shards[0]), this.sw, this.sh, 1.0F);
               var1.restore();
         }
      } else {
         var1.save();
         var1.alpha(1.0F - Anim.ease(var2));
         var1.translate(this.winCx, this.winCy);
         var1.scale(1.0F - 0.06F * Anim.ease(var2));
         var1.translate(-this.winCx, -this.winCy);
         this.drawWindow(var1);
         var1.restore();
      }
   }

   private float nameBar(Canvas var1, float var2, float var3, float var4, String var5, String var6, Consumer<String> var7) {
      float var8 = Math.min(320.0F, var4 - 200.0F);
      boolean var9 = this.focused == this.nameField;
      float var10 = this.an.to("nameField", var9 ? 1.0F : 0.0F, 14.0F);
      var1.rect(var2, var3, var8, 34.0F, this.ctlR() + 1.0F, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.05F), 0.85F));
      var1.stroke(var2, var3, var8, 34.0F, this.ctlR() + 1.0F, 1.0F, Theme.mix(Theme.a(this.th.border, 0.9F), this.th.accent, var10));
      String var11 = this.nameField.text;
      var1.text(
         "inter", 12.5F, var2 + 13.0F, var3 + 17.0F, 17, var11.isEmpty() && !var9 ? this.th.muted : this.th.text, var11.isEmpty() && !var9 ? var5 : var11
      );
      if (var9) {
         this.caret(var1, "inter", 12.5F, var2 + 13.0F, var3 + 17.0F, this.nameField);
      }

      Runnable var12 = () -> {
         String var2x = this.nameField.text.trim();
         if (var2x.isEmpty()) {
            this.toast("Type a name first");
         } else {
            var7.accept(var2x);
            this.nameField.set("");
            this.focused = null;
         }
      };
      this.hit(var2, var3, var8, 34.0F, () -> this.focus(this.nameField, null), null);
      float var13 = var1.textWidth("inter-sb", 12.0F, var6) + 32.0F;
      this.button(var1, "namebar:" + var6, var2 + var8 + 10.0F, var3 + 2.0F, var13, 30.0F, var6, true, var12);
      if (var9) {
         this.focusCommit = null;
      }

      return var3 + 50.0F;
   }

   private void button(Canvas var1, String var2, float var3, float var4, float var5, float var6, String var7, boolean var8, Runnable var9) {
      float var10 = this.an.to("btn:" + var2, this.in(var3, var4, var5, var6) ? 1.0F : 0.0F, 16.0F);
      if (var8) {
         var1.shadow(var3, var4 + 2.0F, var5, var6, this.ctlR() + 1.0F, 12.0F + 6.0F * var10, Theme.a(this.th.accent, 0.35F + 0.2F * var10));
         var1.gradient(var3, var4, var5, var6, this.ctlR() + 1.0F, Theme.mix(this.th.accent, -1, 0.08F * var10), this.th.accent2, true);
         var1.text("inter-sb", 12.0F, var3 + var5 / 2.0F, var4 + var6 / 2.0F, 18, Theme.onColor(this.th.accent), var7);
      } else {
         var1.rect(var3, var4, var5, var6, this.ctlR() + 1.0F, Theme.a(Theme.mix(this.th.bg, this.th.text, 0.06F + 0.05F * var10), 0.85F));
         var1.stroke(var3, var4, var5, var6, this.ctlR() + 1.0F, 1.0F, Theme.mix(Theme.a(this.th.border, 0.9F), this.th.accent, var10));
         var1.text("inter-med", 12.0F, var3 + var5 / 2.0F, var4 + var6 / 2.0F, 18, this.th.text, var7);
      }

      this.hit(var3, var4, var5, var6, var9, null);
   }

   private float listRow(
      Canvas var1,
      String var2,
      float var3,
      float var4,
      float var5,
      int var6,
      float var7,
      String var8,
      String var9,
      String[] var10,
      ClickGui$IntAction var11,
      boolean var12
   ) {
      float var13 = 52.0F;
      float var14 = Anim.easeOutCubic((var7 - 0.025F * Math.min(var6, 14)) / 0.32F);
      float var15 = this.an.to("lr:" + var2, this.in(var3, var4, var5, var13) ? 1.0F : 0.0F, 14.0F);
      var1.save();
      var1.alpha(var14);
      var1.translate((1.0F - var14) * 16.0F, 0.0F);
      if (var12) {
         var1.shadow(var3, var4, var5, var13, this.gnum("Card Rounding", 14.0), 16.0F, Theme.a(this.th.accent, 0.2F));
      }

      var1.rect(var3, var4, var5, var13, this.gnum("Card Rounding", 14.0), Theme.a(Theme.mix(this.th.bg, this.th.text, 0.035F + 0.025F * var15), 0.62F));
      if (var12) {
         var1.gradient(var3, var4, var5 * 0.5F, var13, this.gnum("Card Rounding", 14.0), Theme.a(this.th.accent, 0.16F), Theme.a(this.th.accent, 0.0F), true);
      }

      var1.stroke(
         var3,
         var4,
         var5,
         var13,
         this.gnum("Card Rounding", 14.0),
         1.0F,
         var12 ? Theme.a(this.th.accent, 0.55F) : Theme.a(this.th.border, 0.55F + 0.2F * var15)
      );
      var1.text("inter-sb", 13.5F, var3 + 18.0F, var4 + var13 / 2.0F, 17, this.th.text, var8);
      if (var9 != null) {
         float var16 = var1.textWidth("inter-sb", 9.5F, var9) + 14.0F;
         float var17 = var3 + 26.0F + var1.textWidth("inter-sb", 13.5F, var8);
         var1.rect(var17, var4 + var13 / 2.0F - 9.0F, var16, 18.0F, 9.0F, Theme.a(this.th.accent, 0.2F));
         var1.text("inter-sb", 9.5F, var17 + var16 / 2.0F, var4 + var13 / 2.0F, 18, this.th.accent, var9);
      }

      float var27 = var3 + var5 - 14.0F;

      for (int var29 = var10.length - 1; var29 >= 0; var29--) {
         String var18 = var10[var29];
         boolean var19 = var18.equals("Delete") || var18.equals("Remove");
         boolean var21 = (var19
                  ? (
                     var2.startsWith("srv:")
                        ? "srvdel:" + var2.substring(4)
                        : (var2.startsWith("bind:") ? "bdel:" + var2.substring(5) : "del:" + var2.substring(5))
                  )
                  : (var18.equals("Overwrite") ? (var2.startsWith("bind:") ? "bow:" + var2.substring(5) : "ow:" + var2.substring(5)) : ""))
               .equals(this.confirmId)
            && this.time - this.confirmAt < 2.5F;
         String var22 = var21 ? "Sure?" : var18;
         float var23 = var1.textWidth("inter-med", 11.5F, var22) + 24.0F;
         var27 -= var23;
         float var24 = this.an.to("lrb:" + var2 + var18, this.in(var27, var4 + var13 / 2.0F - 14.0F, var23, 28.0F) ? 1.0F : 0.0F, 16.0F);
         int var25 = var19 ? -43920 : (var29 == 0 ? this.th.accent : this.th.text);
         var1.rect(var27, var4 + var13 / 2.0F - 14.0F, var23, 28.0F, this.ctlR(), Theme.a(var25, (var21 ? 0.3F : 0.08F) + 0.12F * var24));
         var1.stroke(var27, var4 + var13 / 2.0F - 14.0F, var23, 28.0F, this.ctlR(), 1.0F, Theme.a(var25, 0.25F + 0.4F * var24));
         var1.text(
            "inter-med",
            11.5F,
            var27 + var23 / 2.0F,
            var4 + var13 / 2.0F,
            18,
            !var19 && var29 != 0 ? this.th.text : Theme.mix(var25, this.th.text, 0.25F),
            var22
         );
         int var26 = var29;
         this.hit(var27, var4 + var13 / 2.0F - 14.0F, var23, 28.0F, () -> var11.run(var26), null);
         var27 -= 8.0F;
      }

      var1.restore();
      return var4 + var13 + 10.0F;
   }

   private float empty(Canvas var1, float var2, float var3, float var4, String var5) {
      var1.text("inter-med", 12.5F, var2 + var4 / 2.0F, var3 + 40.0F, 18, this.th.muted, var5);
      return var3 + 90.0F;
   }

   private void confirm(String var1, Runnable var2) {
      if (var1.equals(this.confirmId) && this.time - this.confirmAt < 2.5F) {
         this.confirmId = null;
         var2.run();
      } else {
         this.confirmId = var1;
         this.confirmAt = this.time;
      }
   }

   void toast(String var1) {
      this.toasts.add(new ClickGui$Toast(var1, this.time));
      if (this.toasts.size() > 4) {
         this.toasts.remove(0);
      }
   }

   private void drawToasts(Canvas var1) {
      this.toasts.removeIf(var1x -> this.time - var1x.at() > 2.6F);
      float var2 = this.sh - 40.0F;

      for (int var3 = this.toasts.size() - 1; var3 >= 0; var3--) {
         ClickGui$Toast var4 = this.toasts.get(var3);
         float var5 = this.time - var4.at();
         float var6 = Anim.easeOutBack(Math.min(1.0F, var5 / 0.3F));
         float var7 = 1.0F - Anim.ease((var5 - 2.2F) / 0.4F);
         float var8 = Math.min(var6, var7);
         float var9 = var1.textWidth("inter-med", 12.5F, var4.text()) + 46.0F;
         float var10 = this.sw / 2.0F - var9 / 2.0F;
         float var11 = var2 + (1.0F - var6) * 20.0F;
         var1.save();
         var1.alpha(Math.max(0.0F, var8));
         var1.shadow(var10, var11, var9, 32.0F, 16.0F, 18.0F, Theme.a(-16777216, 0.5F));
         var1.glass(var10, var11, var9, 32.0F, 16.0F, 1.0F);
         var1.rect(var10, var11, var9, 32.0F, 16.0F, Theme.a(this.th.surface, 0.9F));
         var1.stroke(var10, var11, var9, 32.0F, 16.0F, 1.0F, Theme.a(this.th.accent, 0.5F));
         var1.glow(var10 + 18.0F, var11 + 16.0F, 12.0F, Theme.a(this.th.accent, 0.6F));
         var1.circle(var10 + 18.0F, var11 + 16.0F, 4.0F, this.th.accent);
         var1.text("inter-med", 12.5F, var10 + 30.0F, var11 + 16.0F, 17, this.th.text, var4.text());
         var1.restore();
         var2 -= 40.0F * var8;
      }
   }

   private void hoverTip(String var1, String var2) {
      if (!var1.equals(this.tipKey)) {
         this.tipKey = var1;
         this.hoverSince = this.time;
      }

      this.tipText = var2;
   }

   private void hoverSinceReset(String var1) {
      if (var1.equals(this.tipKey)) {
         this.tipKey = null;
      }
   }

   private void drawTooltip(Canvas var1) {
      if (this.tipKey != null && this.tipText != null && this.pop == null) {
         float var2 = this.time - this.hoverSince;
         String var3 = this.tipText;
         this.tipText = null;
         if (!(var2 < 0.55F)) {
            float var4 = Anim.ease((var2 - 0.55F) / 0.2F);
            float var5 = 300.0F;
            List<String> var6 = this.wrap(var1, "inter", 11.5F, var3, var5);
            float var7 = 0.0F;

            for (String var9 : var6) {
               var7 = Math.max(var7, var1.textWidth("inter", 11.5F, var9));
            }

            var7 += 22.0F;
            float var13 = var6.size() * 16 + 14;
            float var14 = Math.min(this.mx + 14.0F, this.sw - var7 - 8.0F);
            float var10 = Math.min(this.my + 18.0F, this.sh - var13 - 8.0F);
            var1.save();
            var1.alpha(var4);
            var1.shadow(var14, var10, var7, var13, 9.0F, 14.0F, Theme.a(-16777216, 0.5F));
            var1.rect(var14, var10, var7, var13, 9.0F, Theme.a(Theme.mix(this.th.surface, this.th.bg, 0.4F), 0.97F));
            var1.stroke(var14, var10, var7, var13, 9.0F, 1.0F, Theme.a(this.th.border, 0.9F));

            for (int var11 = 0; var11 < var6.size(); var11++) {
               var1.text("inter", 11.5F, var14 + 11.0F, var10 + 15.0F + var11 * 16, 17, this.th.text, (String)var6.get(var11));
            }

            var1.restore();
         }
      } else {
         this.tipKey = null;
      }
   }

   private void focus(TextField var1, Runnable var2) {
      this.focused = var1;
      this.focusCommit = var2;
      if (var1 == this.search || var1 == this.nameField || var1 == this.addField || this.pop != null && var1 == this.pop.filter && !this.pop.color) {
         this.focusId = null;
      }
   }

   private void applyListen(String var1) {
      if (this.listenSetting != null) {
         this.set(this.listenModule, this.listenSetting, var1);
      } else if (this.listenModule != null) {
         String var2 = this.store.bindMode(this.listenModule);
         this.store.setBind(this.listenModule, "NONE".equals(var1) ? null : var1, var2 == null ? "toggle" : var2);
         this.toast("NONE".equals(var1) ? this.listenModule + " unbound" : this.listenModule + " → " + var1);
      }

      this.listenModule = null;
      this.listenSetting = null;
   }

   private void caret(Canvas var1, String var2, float var3, float var4, float var5, TextField var6) {
      if ((int)(this.time * 2.2F) % 2 != 1) {
         float var7 = var4 + var1.textWidth(var2, var3, var6.text.substring(0, Math.min(var6.caret, var6.text.length())));
         if (var6.allSelected && !var6.text.isEmpty()) {
            float var8 = var1.textWidth(var2, var3, var6.text);
            var1.rect(var4 - 1.0F, var5 - var3 * 0.7F, var8 + 2.0F, var3 * 1.4F, 3.0F, Theme.a(this.th.accent, 0.3F));
         } else {
            var1.rect(var7, var5 - var3 * 0.62F, 1.4F, var3 * 1.24F, 0.7F, this.th.accent);
         }
      }
   }

   private void hit(float var1, float var2, float var3, float var4, Runnable var5, Runnable var6) {
      this.hit(var1, var2, var3, var4, var5, var6, null);
   }

   private void hit(float var1, float var2, float var3, float var4, Runnable var5, Runnable var6, Consumer<Float> var7) {
      this.hits.add(new ClickGui$Hit(var1, var2, var3, var4, this.clipX, this.clipY, this.clipW, this.clipH, this.layer, var5, var6, var7));
   }

   private ClickGui$Hit hitAt(float var1, float var2) {
      ClickGui$Hit var3 = null;

      for (ClickGui$Hit var5 : this.hits) {
         if (var5.contains(var1, var2) && (var3 == null || var5.layer() >= var3.layer())) {
            var3 = var5;
         }
      }

      return var3;
   }

   private void clip(float var1, float var2, float var3, float var4) {
      this.clipX = var1;
      this.clipY = var2;
      this.clipW = var3;
      this.clipH = var4;
   }

   private void intersectClip(float var1, float var2, float var3, float var4) {
      float var5 = Math.max(this.clipX, var1);
      float var6 = Math.max(this.clipY, var2);
      float var7 = Math.min(this.clipX + this.clipW, var1 + var3);
      float var8 = Math.min(this.clipY + this.clipH, var2 + var4);
      this.clip(var5, var6, Math.max(0.0F, var7 - var5), Math.max(0.0F, var8 - var6));
   }

   private void noClip() {
      this.clip(-1000000.0F, -1000000.0F, 2000000.0F, 2000000.0F);
   }

   private boolean in(float var1, float var2, float var3, float var4) {
      return this.layer == 0 && this.inPop(this.wmx, this.wmy)
         ? false
         : this.wmx >= var1
            && this.wmy >= var2
            && this.wmx <= var1 + var3
            && this.wmy <= var2 + var4
            && this.wmx >= this.clipX
            && this.wmy >= this.clipY
            && this.wmx <= this.clipX + this.clipW
            && this.wmy <= this.clipY + this.clipH;
   }

   private Object get(String var1, String var2) {
      Object var3 = "Click GUI".equals(var1) ? this.store.gui(var2) : this.store.value(var1, var2);
      if (var3 == null && "Click GUI".equals(var1)) {
         for (GuiData$Setting var5 : GUI_SETTINGS) {
            if (var5.name.equals(var2)) {
               return var5.defaultValue();
            }
         }
      }

      return var3;
   }

   private void set(String var1, String var2, Object var3) {
      if ("Click GUI".equals(var1)) {
         this.store.setGui(var2, var3);
         if ("GUI".equals(var2) && "Web".equals(var3)) {
            this.toast("Right Shift now opens the web GUI");
         }

         if ("GUI".equals(var2) && "ClickGUI".equals(var3)) {
            this.toast("Web GUI locked while the ClickGUI is in use");
         }
      } else {
         this.store.setValue(var1, var2, var3);
      }
   }

   private boolean visible(String var1, GuiData$Setting var2) {
      Map var3 = var2.meta;
      if (var3 == null) {
         return true;
      } else if (var3.get("showifOr") instanceof List var4 && var4.size() >= 2 && var4.get(1) instanceof List var12) {
         String var14 = String.valueOf(this.curOrDefault(var1, String.valueOf(var4.get(0))));

         for (Object var8 : var12) {
            if (var14.equals(jsStr(var8))) {
               return true;
            }
         }

         return false;
      } else if (var3.get("showif2") instanceof List var9 && var9.size() >= 4) {
         return match(this.curOrDefault(var1, String.valueOf(var9.get(0))), var9.get(1))
            && match(this.curOrDefault(var1, String.valueOf(var9.get(2))), var9.get(3));
      } else {
         return var3.get("showif") instanceof List var10 && var10.size() >= 2
            ? match(this.curOrDefault(var1, String.valueOf(var10.get(0))), var10.get(1))
            : true;
      }
   }

   private Object curOrDefault(String var1, String var2) {
      Object var3 = this.get(var1, var2);
      if (var3 != null) {
         return var3;
      } else {
         GuiData$Module var4 = this.data.modules.get(var1);

         for (GuiData$Setting var7 : var4 != null ? var4.settings : ("Click GUI".equals(var1) ? GUI_SETTINGS : List.<GuiData$Setting>of())) {
            if (var7.name.equals(var2)) {
               return var7.defaultValue();
            }
         }

         return null;
      }
   }

   private static boolean match(Object var0, Object var1) {
      if (var1 instanceof Boolean var2) {
         return var0 instanceof Boolean ? (Boolean)var0 == var2 : String.valueOf(var2).equals(String.valueOf(var0));
      } else {
         return jsStr(var1).equals(jsStr(var0));
      }
   }

   private static String jsStr(Object var0) {
      return var0 instanceof Double var1 && var1 == Math.rint(var1) && !Double.isInfinite(var1) ? String.valueOf(var1.longValue()) : String.valueOf(var0);
   }

   private int resolveColor(String var1) {
      if ("theme".equals(var1)) {
         return this.th.accent & 16777215;
      } else {
         return "theme2".equals(var1) ? this.th.accent2 & 16777215 : Theme.hex(var1, 16777215);
      }
   }

   static String display(String var0) {
      if (var0 == null) {
         return "";
      } else if ("none".equals(var0)) {
         return "None";
      } else if ("default".equals(var0)) {
         return "Default";
      } else {
         return var0.startsWith("custom_") ? "Custom " + var0.substring(7, Math.min(var0.length(), 13)) : var0;
      }
   }

   static double snap(double var0, double var2, double var4) {
      return var2 <= 0.0 ? var0 : Math.round((Math.round((var0 - var4) / var2) * var2 + var4) * 1000000.0) / 1000000.0;
   }

   static String fmt(double var0, double var2) {
      if (!(var2 >= 1.0) && (!(var2 <= 0.0) || var0 != Math.rint(var0))) {
         int var4 = var2 <= 0.0 ? 2 : Math.max(0, Math.min(4, (int)Math.ceil(-Math.log10(var2) - 1.0E-9)));
         return String.format(Locale.ROOT, "%." + var4 + "f", var0);
      } else {
         return String.valueOf(Math.round(var0));
      }
   }

   static double num(Object var0, double var1) {
      if (var0 instanceof Number var5) {
         return var5.doubleValue();
      } else {
         if (var0 instanceof String var3) {
            try {
               return Double.parseDouble(var3);
            } catch (NumberFormatException var4) {
            }
         }

         return var1;
      }
   }

   static boolean bool(Object var0, boolean var1) {
      if (var0 instanceof Boolean var3) {
         return var3;
      } else {
         return var0 instanceof String var2 ? "true".equalsIgnoreCase(var2) : var1;
      }
   }

   static String str(Object var0, String var1) {
      return var0 == null ? var1 : jsStr(var0);
   }

   static List<String> list(Object var0, Object var1) {
      Object var2 = var0 != null ? var0 : var1;
      ArrayList var3 = new ArrayList();
      if (var2 instanceof List) {
         for (Object var6 : (List)var2) {
            if (var6 != null) {
               var3.add(String.valueOf(var6));
            }
         }
      }

      return var3;
   }

   private String ellipsize(Canvas var1, String var2, float var3, String var4, float var5) {
      if (var4 == null) {
         return "";
      } else if (var5 <= 10.0F) {
         return "";
      } else if (var1.textWidth(var2, var3, var4) <= var5) {
         return var4;
      } else {
         int var6 = 0;
         int var7 = var4.length();

         while (var6 < var7) {
            int var8 = (var6 + var7 + 1) / 2;
            if (var1.textWidth(var2, var3, var4.substring(0, var8) + "…") <= var5) {
               var6 = var8;
            } else {
               var7 = var8 - 1;
            }
         }

         return var4.substring(0, var6).trim() + "…";
      }
   }

   private List<String> wrap(Canvas var1, String var2, float var3, String var4, float var5) {
      ArrayList var6 = new ArrayList();
      StringBuilder var7 = new StringBuilder();

      for (String var11 : var4.split(" ")) {
         String var12 = var7.length() == 0 ? var11 : var7 + " " + var11;
         if (var1.textWidth(var2, var3, var12) > var5 && var7.length() > 0) {
            var6.add(var7.toString());
            var7 = new StringBuilder(var11);
         } else {
            var7 = new StringBuilder(var12);
         }

         if (var6.size() >= 8) {
            break;
         }
      }

      if (var7.length() > 0 && var6.size() < 9) {
         var6.add(var7.toString());
      }

      return var6;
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
         def("Background Dim", "range", List.of(0.0, 0.9, 0.42, 0.01), null, Map.of("showifOr", List.of("Background", List.<String>of(BG_ON))))
      );
      section(
         "Animations",
         def("Open Animation", "select", List.of("Fade", "Pop", "Slide", "Zoom", "CRT"), "Fade"),
         def("Close Animation", "select", List.of("Fade", "Shatter", "Crumble", "Slice", "Implode", "CRT"), "Fade"),
         def("Theme Transition", "select", List.of("Fade", "Ripple", "Wipe", "None"), "Fade"),
         def("Page Transition", "select", List.of("Slide", "Fade", "None"), "Slide")
      );
   }
}
