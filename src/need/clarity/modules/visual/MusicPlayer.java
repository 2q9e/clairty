package need.clarity.modules.visual;

import need.clarity.keybind.KeybindHandler;
import need.clarity.media.MediaBridge;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class MusicPlayer extends ModuleBase {
   public static MusicPlayer a;
   private boolean b;
   private boolean c;
   private boolean d;

   public MusicPlayer() {
      super("Music Player", "Visual");
      a = this;
   }

   @Override
   public void onEnable() {
      MediaBridge.ensureStarted();
   }

   @Override
   public void onDisable() {
      MediaBridge.stop();
      this.d = false;
      this.c = false;
      this.b = false;
   }

   @Override
   public void onTick() {
      MediaBridge.ensureStarted();
      Minecraft var5 = Minecraft.getInstance();
      if (var5 != null && var5.player != null && var5.screen == null) {
         boolean var6 = a(var5, this.a());
         boolean var7 = a(var5, this.b());
         boolean var8 = a(var5, this.c());
         if (var6 && !this.b) {
            MediaBridge.next();
         }

         if (var7 && !this.c) {
            MediaBridge.previous();
         }

         if (var8 && !this.d) {
            MediaBridge.playPause();
         }

         this.b = var6;
         this.c = var7;
         this.d = var8;
      } else {
         this.d = true;
         this.c = true;
         this.b = true;
      }
   }

   private static boolean a(Minecraft var0, String var1) {
      if (var1 != null && !var1.isEmpty() && !"NONE".equalsIgnoreCase(var1)) {
         long var5 = var0.getWindow().handle();
         int var7 = KeybindHandler.mouseButtonIndex(var1);
         if (var7 >= 0) {
            boolean var31;
            if (GLFW.glfwGetMouseButton(var5, var7) == 1) {
               var31 = true;
            } else {
               var31 = false;
            }

            return var31;
         } else {
            int var8 = KeybindHandler.glfwKeyCode(var1);
            if (var8 == -1) {
               return false;
            } else {
               boolean var27;
               if (GLFW.glfwGetKey(var5, var8) == 1) {
                  var27 = true;
               } else {
                  var27 = false;
               }

               return var27;
            }
         }
      } else {
         return false;
      }
   }

   public String a() {
      return this.getSetting("Next Key", "NONE");
   }

   public String b() {
      return this.getSetting("Previous Key", "NONE");
   }

   public String c() {
      return this.getSetting("Play/Pause Key", "NONE");
   }

   public String d() {
      return this.getSetting("Anchor", "Top Left");
   }

   public int e() {
      return this.getSetting("X Offset", 12);
   }

   public int f() {
      return this.getSetting("Y Offset", 12);
   }

   public float g() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Scale", 1.0F)));
   }

   public float h() {
      return Math.max(0.1F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
   }

   public String i() {
      return this.getSetting("Layout", "Card");
   }

   public float j() {
      return Math.max(160.0F, Math.min(420.0F, this.getSetting("Width", 260.0F)));
   }

   public float k() {
      return Math.max(0.0F, this.getSetting("Corner Radius", 10.0F));
   }

   public boolean l() {
      return this.getSetting("Show Art", true);
   }

   public boolean m() {
      return this.getSetting("Show Artist", true);
   }

   public boolean n() {
      return this.getSetting("Show Progress Bar", true);
   }

   public boolean o() {
      return this.getSetting("Show Times", true);
   }

   public String p() {
      return this.getSetting("Time Mode", "Elapsed / Remaining");
   }

   public boolean q() {
      return this.getSetting("Scroll Long Titles", true);
   }

   public boolean r() {
      return this.getSetting("Show Source", false);
   }

   public boolean s() {
      return this.getSetting("Hide When Idle", true);
   }

   public boolean t() {
      return this.getSetting("Hide When Paused", false);
   }

   public boolean u() {
      return this.getSetting("Dim When Paused", true);
   }

   public boolean v() {
      return this.getSetting("Background", true);
   }

   public float w() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Background Opacity", 0.92F)));
   }

   public boolean x() {
      return this.getSetting("Border", true);
   }

   public boolean y() {
      return this.getSetting("Highlight", true);
   }

   public boolean z() {
      return this.getSetting("Blur", false);
   }

   public int A() {
      int var10 = this.getSetting("Blur Strength", 2);
      int var7 = Math.min(4, var10);
      return Math.max(1, var7);
   }

   public float B() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean C() {
      return this.getSetting("Theme Colors", true);
   }

   public int D() {
      return ThemeColors.resolveRgb(this.getSetting("Accent Color", ""), -14829228, false) & 16777215;
   }

   public int E() {
      return ThemeColors.resolveRgb(this.getSetting("Text Color", ""), -1184272, false) & 16777215;
   }

   public int F() {
      return ThemeColors.resolveRgb(this.getSetting("Background Color", ""), -15328474, false) & 16777215;
   }
}
