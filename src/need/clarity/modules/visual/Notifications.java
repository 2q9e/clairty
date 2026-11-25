package need.clarity.modules.visual;

import java.util.List;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

public class Notifications extends ModuleBase {
   public static Notifications a;
   private static final List<NotificationEntry> b;

   public Notifications() {
      super("Notifications", "Visual");
      a = this;
      Hooks.act1("Notifications.moduleToggled", var0 -> {
         Object[] var4 = (Object[])var0;
         a((String)var4[0], (Boolean)var4[1]);
      });
   }

   public long a() {
      return (long)(Math.max(0.5F, this.getSetting("Duration", 3.0F)) * 1000.0F);
   }

   public String b() {
      return this.getSetting("Position", "Bottom Right");
   }

   public int c() {
      return this.getSetting("X Offset", 12);
   }

   public int d() {
      return this.getSetting("Y Offset", 12);
   }

   public float e() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Scale", 1.0F)));
   }

   public float f() {
      return Math.max(0.1F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
   }

   public int g() {
      int var10 = this.getSetting("Max Visible", 6);
      int var7 = Math.min(10, var10);
      return Math.max(1, var7);
   }

   public String h() {
      return this.getSetting("Animation", "Slide");
   }

   public boolean i() {
      return this.getSetting("Show Enabled", true);
   }

   public boolean j() {
      return this.getSetting("Show Disabled", true);
   }

   public boolean k() {
      return this.getSetting("Compact", false);
   }

   public String l() {
      return this.getSetting("Enabled Sound", "None");
   }

   public String m() {
      return this.getSetting("Disabled Sound", "None");
   }

   public float n() {
      return Math.max(0.0F, Math.min(2.0F, this.getSetting("Volume", 1.0F)));
   }

   public float o() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Pitch", 1.0F)));
   }

   public String p() {
      return this.getSetting("Style", "Modern");
   }

   public int q() {
      int var10 = this.getSetting("Blur Strength", 2);
      int var7 = Math.min(4, var10);
      return Math.max(1, var7);
   }

   public float r() {
      return Math.max(0.0F, Math.min(0.9F, this.getSetting("Blur Tint", 0.35F)));
   }

   public boolean s() {
      return this.getSetting("Status Bar", true);
   }

   public boolean t() {
      return this.getSetting("Progress Bar", false);
   }

   public boolean u() {
      return this.getSetting("Theme Colors", false);
   }

   public int v() {
      return ThemeColors.resolveRgb(this.getSetting("Enabled Color", ""), -12845218, false) & 16777215;
   }

   public int w() {
      return ThemeColors.resolveRgb(this.getSetting("Disabled Color", ""), -50373, true) & 16777215;
   }

   @Override
   public void onDisable() {
      List var1 = b;
      synchronized (var1) {
         b.clear();
      }
   }

   public static void a(String var0, boolean var1) {
      Notifications var5 = a;
      if (var5 != null && var5.isEnabled()) {
         Minecraft var6 = Minecraft.getInstance();
         if (var6 != null && var6.player != null) {
            if (!var1 || var5.i()) {
               if (var1 || var5.j()) {
                  String var21;
                  if (var1) {
                     var21 = "Enabled";
                  } else {
                     var21 = "Disabled";
                  }

                  a(var0, var21, var1);
               }
            }
         }
      }
   }

   public static void a(String var0, String var1, boolean var2) {
      Notifications var8 = a;
      if (var8 != null && var8.isEnabled()) {
         long var37 = var8.a();
         NotificationEntry var15 = new NotificationEntry(var0, var1, var2, var37);
         NotificationEntry var9 = var15;
         var8.a(var2);
         List var17 = b;
         synchronized (var17) {
            b.removeIf(var1x -> var1x.a.equals(var0));
            b.add(var9);

            while (b.size() > var8.g()) {
               b.remove(0);
            }
         }
      }
   }

   private void a(boolean var1) {
      String var13;
      if (var1) {
         var13 = this.l();
      } else {
         var13 = this.m();
      }

      if (var13 != null && !"None".equals(var13)) {
         SoundEvent var8 = HitSounds.getSoundEvent(var13);
         if (var8 != null) {
            float var9 = this.n();
            float var10 = this.o();
            if (!(var9 <= 0.0F)) {
               Minecraft var11 = Minecraft.getInstance();
               if (var11 != null) {
                  var11.execute(() -> var11.getSoundManager().play(SimpleSoundInstance.forUI(var8, var10, var9)));
               }
            }
         }
      }
   }

   public static List<NotificationEntry> x() {
      long var3 = System.currentTimeMillis();
      List var7 = b;
      synchronized (var7) {
         b.removeIf(var2x -> {
            boolean var9;
            if (var3 - var2x.d > var2x.e) {
               var9 = true;
            } else {
               var9 = false;
            }

            return var9;
         });
         List var2 = b;
         return new java.util.ArrayList<>(var2);
      }
   }

   public static List<NotificationEntry> y() {
      Notifications var11 = a;
      int var40;
      if (var11 != null) {
         var40 = var11.g();
      } else {
         var40 = 3;
      }

      int var12 = Math.min(3, var40);
      long var13 = System.currentTimeMillis() - 1000L;
      String[] var26 = new String[3];
      String var4 = "Kill Aura";
      var26[0] = var4;
      String var45 = "Reach";
      var26[1] = var45;
      String var46 = "Sprint";
      var26[2] = var46;
      String[] var15 = var26;
      java.util.ArrayList var27 = new java.util.ArrayList(var12);
      java.util.ArrayList var16 = var27;

      for (int var17 = 0; var17 < var12; var17++) {
         boolean var35;
         if (var17 % 2 == 0) {
            var35 = true;
         } else {
            var35 = false;
         }

         String var48 = var15[var17];
         String var50;
         if (var35) {
            var50 = "Enabled";
         } else {
            var50 = "Disabled";
         }

         long var9 = 3600000L;
         NotificationEntry var39 = new NotificationEntry(var48, var50, var35, var13, var9);
         var16.add(var39);
      }

      return var16;
   }

   public static boolean z() {
      Notifications var2 = a;
      if (var2 != null && var2.isEnabled() && "Blur".equals(var2.p())) {
         boolean var10;
         if (!x().isEmpty()) {
            var10 = true;
         } else {
            var10 = false;
         }

         return var10;
      } else {
         return false;
      }
   }

   public static boolean A() {
      Notifications var1 = a;
      if (var1 != null && var1.isEnabled()) {
         boolean var7;
         if (!x().isEmpty()) {
            var7 = true;
         } else {
            var7 = false;
         }

         return var7;
      } else {
         return false;
      }
   }

   static {
      java.util.ArrayList var0 = new java.util.ArrayList();
      b = var0;
   }
}
