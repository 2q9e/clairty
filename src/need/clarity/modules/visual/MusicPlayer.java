package need.clarity.modules.visual;

import need.clarity.keybind.KeybindHandler;
import need.clarity.media.MediaBridge;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class MusicPlayer extends ModuleBase {
   public static MusicPlayer instance;

   private boolean nextKeyWasDown;
   private boolean previousKeyWasDown;
   private boolean playPauseKeyWasDown;

   public MusicPlayer() {
      super("Music Player", "Visual");
      instance = this;
   }

   @Override
   public void onEnable() {
      MediaBridge.ensureStarted();
   }

   @Override
   public void onDisable() {
      MediaBridge.stop();
      this.playPauseKeyWasDown = false;
      this.previousKeyWasDown = false;
      this.nextKeyWasDown = false;
   }

   @Override
   public void onTick() {
      MediaBridge.ensureStarted();
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.player != null && minecraft.screen == null) {
         boolean nextKeyDown = isConfiguredKeyDown(minecraft, this.nextKey());
         boolean previousKeyDown = isConfiguredKeyDown(minecraft, this.previousKey());
         boolean playPauseKeyDown = isConfiguredKeyDown(minecraft, this.playPauseKey());

         if (nextKeyDown && !this.nextKeyWasDown) {
            MediaBridge.next();
         }
         if (previousKeyDown && !this.previousKeyWasDown) {
            MediaBridge.previous();
         }
         if (playPauseKeyDown && !this.playPauseKeyWasDown) {
            MediaBridge.playPause();
         }

         this.nextKeyWasDown = nextKeyDown;
         this.previousKeyWasDown = previousKeyDown;
         this.playPauseKeyWasDown = playPauseKeyDown;
      } else {
         this.playPauseKeyWasDown = true;
         this.previousKeyWasDown = true;
         this.nextKeyWasDown = true;
      }
   }

   private static boolean isConfiguredKeyDown(Minecraft minecraft, String configuredKey) {
      if (configuredKey == null || configuredKey.isEmpty() || "NONE".equalsIgnoreCase(configuredKey)) {
         return false;
      }

      long windowHandle = minecraft.getWindow().handle();
      int mouseButton = KeybindHandler.mouseButtonIndex(configuredKey);
      if (mouseButton >= 0) {
         return GLFW.glfwGetMouseButton(windowHandle, mouseButton) == 1;
      }

      int glfwKeyCode = KeybindHandler.glfwKeyCode(configuredKey);
      return glfwKeyCode != -1 && GLFW.glfwGetKey(windowHandle, glfwKeyCode) == 1;
   }

   public String nextKey() {
      return this.getSetting("Next Key", "NONE");
   }

   public String previousKey() {
      return this.getSetting("Previous Key", "NONE");
   }

   public String playPauseKey() {
      return this.getSetting("Play/Pause Key", "NONE");
   }

   public String anchor() {
      return this.getSetting("Anchor", "Top Left");
   }

   public int xOffset() {
      return this.getSetting("X Offset", 12);
   }

   public int yOffset() {
      return this.getSetting("Y Offset", 12);
   }

   public float scale() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Scale", 1.0F)));
   }

   public float opacity() {
      return Math.max(0.1F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
   }

   public String layout() {
      return this.getSetting("Layout", "Card");
   }

   public float width() {
      return Math.max(160.0F, Math.min(420.0F, this.getSetting("Width", 260.0F)));
   }

   public float cornerRadius() {
      return Math.max(0.0F, this.getSetting("Corner Radius", 10.0F));
   }

   public boolean showArt() {
      return this.getSetting("Show Art", true);
   }

   public boolean showArtist() {
      return this.getSetting("Show Artist", true);
   }

   public boolean showProgressBar() {
      return this.getSetting("Show Progress Bar", true);
   }

   public boolean showTimes() {
      return this.getSetting("Show Times", true);
   }

   public String timeMode() {
      return this.getSetting("Time Mode", "Elapsed / Remaining");
   }

   public boolean scrollLongTitles() {
      return this.getSetting("Scroll Long Titles", true);
   }

   public boolean showSource() {
      return this.getSetting("Show Source", false);
   }

   public boolean hideWhenIdle() {
      return this.getSetting("Hide When Idle", true);
   }

   public boolean hideWhenPaused() {
      return this.getSetting("Hide When Paused", false);
   }

   public boolean dimWhenPaused() {
      return this.getSetting("Dim When Paused", true);
   }

   public boolean backgroundEnabled() {
      return this.getSetting("Background", true);
   }

   public float backgroundOpacity() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Background Opacity", 0.92F)));
   }

   public boolean borderEnabled() {
      return this.getSetting("Border", true);
   }

   public boolean highlightEnabled() {
      return this.getSetting("Highlight", true);
   }

   public boolean blurEnabled() {
      return this.getSetting("Blur", false);
   }

   public int blurStrength() {
      int strength = this.getSetting("Blur Strength", 2);
      return Math.max(1, Math.min(4, strength));
   }

   public float blurTint() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean useThemeColors() {
      return this.getSetting("Theme Colors", true);
   }

   public int accentColorRgb() {
      return ThemeColors.resolveRgb(this.getSetting("Accent Color", ""), -14829228, false) & 0xFFFFFF;
   }

   public int textColorRgb() {
      return ThemeColors.resolveRgb(this.getSetting("Text Color", ""), -1184272, false) & 0xFFFFFF;
   }

   public int backgroundColorRgb() {
      return ThemeColors.resolveRgb(this.getSetting("Background Color", ""), -15328474, false) & 0xFFFFFF;
   }
}
