package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.render.PlayerESPRenderer;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import need.clarity.util.OpaqueControlFlow;

public class PlayerESP extends ModuleBase {
   public static PlayerESP a;
   private final WorldRenderEvent$Listener b = this::a;
   private boolean c = false;

   public PlayerESP() {
      super("Player ESP", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.u();
      }

      Hooks.obj0("PlayerESP.mode", PlayerESP::a);
      Hooks.obj0("PlayerESP.boxStyle", PlayerESP::h);
      Hooks.bool0("PlayerESP.outlineEnabled", PlayerESP::b);
      Hooks.dbl0("PlayerESP.outlineThickness", PlayerESP::d);
      Hooks.bool0("PlayerESP.fillEnabled", PlayerESP::e);
      Hooks.dbl0("PlayerESP.fillColor", () -> f());
      Hooks.dbl0("PlayerESP.fillOpacity", PlayerESP::g);
      Hooks.bool0("PlayerESP.throughWalls", PlayerESP::p);
   }

   @Override
   public void onEnable() {
      this.u();
   }

   @Override
   public void onDisable() {
      this.v();
   }

   private void u() {
      if (!this.c) {
         this.c = true;
         WorldRenderEvent.register(this.b);
      }
   }

   private void v() {
      if (this.c) {
         this.c = false;
         WorldRenderEvent.unregister(this.b);
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var11 = Minecraft.getInstance();
         if (var11 != null && var11.level != null && var11.player != null) {
            boolean var12 = s();
            boolean var13 = q();
            boolean var14 = r();
            boolean var15 = t();
            boolean var16 = k();
            boolean var17 = i();
            float var18 = j();
            float var19 = n();
            boolean var20 = o();
            float var57;
            if (var19 > 0.5F) {
               var57 = var19;
            } else {
               var57 = 32.0F;
            }

            float var21 = var57;
            int var22 = c();
            int var23 = l();
            int var24 = m();
            double var25 = System.nanoTime() / 1.0E9;
            Vec3 var27 = ClarityRenderUtils.getCameraPos();
            LocalPlayer var28 = var11.player;
            java.util.ArrayList var70 = new java.util.ArrayList();
            java.util.ArrayList var29 = var70;

            for (Player var31 : var11.level.players()) {
               if ((var31 != var28 || !var12) && var31.isAlive() && !var31.isSpectator() && (!var13 || !var31.isInvisible()) && (!var14 || !a(var31, var28))) {
                  Vec3 var97;
                  if (var15) {
                     var97 = var31.getPosition(var2);
                  } else {
                     var97 = var31.position();
                  }

                  AABB var33 = var31.getBoundingBox().move(var97.x - var31.getX(), var97.y - var31.getY(), var97.z - var31.getZ());
                  double var34 = var27.distanceTo(var97);
                  if (!(var19 > 0.5F) || !(var34 > var19)) {
                     float var36 = 1.0F;
                     if (var20) {
                        var36 = (float)(1.0 - var34 / var21);
                        if (var36 < 0.0F) {
                           var36 = 0.0F;
                        }

                        if (var36 > 1.0F) {
                           var36 = 1.0F;
                        }
                     }

                     int var234;
                     if (var17) {
                        var234 = a((float)(var25 * var18 + var97.x * 0.03 + var97.y * 0.02 + var97.z * 0.03), 1.0F, 1.0F);
                     } else if (var16) {
                        float var236 = var31.getHealth() / Math.max(1.0F, var31.getMaxHealth());
                        var234 = a(var23, var24, a(var236));
                     } else {
                        var234 = var22 & 16777215;
                     }

                     int var224 = Math.round(255.0F * var36) << 24 | var234 & 16777215;
                     ClarityRenderUtils$ESPEntry var171 = new ClarityRenderUtils$ESPEntry(var33, var224);
                     var29.add(var171);
                  }
               }
            }

            if (!var29.isEmpty()) {
               PlayerESPRenderer.render(var1, var29, var2);
            }
         }
      }
   }

   private static boolean a(Player var0, Player var1) {
      PlayerTeam var4 = var0.getTeam();
      PlayerTeam var5 = var1.getTeam();
      if (var4 != null && var5 != null) {
         String var6 = var4.getName();
         String var7 = var5.getName();
         boolean var21;
         if (var6 != null && var6.equals(var7)) {
            var21 = true;
         } else {
            var21 = false;
         }

         return var21;
      } else {
         return false;
      }
   }

   private static float a(float var0) {
      float var6;
      if (var0 < 0.0F) {
         var6 = 0.0F;
      } else if (var0 > 1.0F) {
         var6 = 1.0F;
      } else {
         var6 = var0;
      }

      return var6;
   }

   private static int a(int var0, int var1, float var2) {
      float var6 = (var0 >> 16 & 0xFF) / 255.0F;
      float var7 = (var0 >> 8 & 0xFF) / 255.0F;
      float var8 = (var0 & 0xFF) / 255.0F;
      float var10000 = (var1 >> 16 & 0xFF) / 255.0F;
      float var10 = (var1 >> 8 & 0xFF) / 255.0F;
      float var11 = (var1 & 0xFF) / 255.0F;
      float var75 = (var10000 - var6) * var2;
      int var76 = Math.round((var6 + var75) * 255.0F);
      int var13 = Math.round((var7 + (var10 - var7) * var2) * 255.0F);
      int var14 = Math.round((var8 + (var11 - var8) * var2) * 255.0F);
      return var76 << 16 | var13 << 8 | var14;
   }

   private static int a(float var0, float var1, float var2) {
      float var8 = (var0 - (float)Math.floor(var0)) * 6.0F;
      int var9 = (int)var8;
      float var10 = var8 - var9;
      float var11 = var2 * (1.0F - var1);
      float var12 = var2 * (1.0F - var1 * var10);
      float var13 = var2 * (1.0F - var1 * (1.0F - var10));
      float var91;
      float var92;
      float var93;
      switch (OpaqueControlFlow.transformSwitchKey(var9 % 6 ^ 559219085)) {
         case 9736784:
            var91 = var11;
            var92 = var2;
            var93 = var13;
            break;
         case 9736788:
            var91 = var2;
            var92 = var13;
            var93 = var11;
            break;
         case 9736790:
            var91 = var11;
            var92 = var12;
            var93 = var2;
            break;
         case 9737130:
            var91 = var12;
            var92 = var2;
            var93 = var11;
            break;
         case 9737132:
            var91 = var13;
            var92 = var11;
            var93 = var2;
            break;
         default:
            var91 = var2;
            var92 = var11;
            var93 = var12;
      }

      int var10000 = Math.round(var91 * 255.0F);
      int var15 = Math.round(var92 * 255.0F);
      int var16 = Math.round(var93 * 255.0F);
      return var10000 << 16 | var15 << 8 | var16;
   }

   public static String a() {
      String var14;
      if (a != null) {
         var14 = a.getSetting("Mode", "Outline");
      } else {
         var14 = "Outline";
      }

      return !"Box".equals(var14) && !"3D".equals(var14) && !"Outline".equals(var14) ? "Outline" : var14;
   }

   public static boolean b() {
      return a.getSetting("Outline", true);
   }

   public static int c() {
      return a(a.getSetting("Outline Color", ""), -16733441, false);
   }

   public static float d() {
      return a.getSetting("Outline Thickness", 2.0F);
   }

   public static boolean e() {
      return a.getSetting("Fill", false);
   }

   public static int f() {
      return a(a.getSetting("Fill Color", ""), -16733441, true);
   }

   public static float g() {
      return a.getSetting("Fill Opacity", 0.25F);
   }

   public static String h() {
      return a.getSetting("Box Style", "Full");
   }

   public static boolean i() {
      return a.getSetting("Chroma", false);
   }

   public static float j() {
      return a.getSetting("Chroma Speed", 0.3F);
   }

   public static boolean k() {
      return a.getSetting("Health Color", false);
   }

   public static int l() {
      return a(a.getSetting("Health Low", ""), -50373, true);
   }

   public static int m() {
      return a(a.getSetting("Health High", ""), -12845218, false);
   }

   public static float n() {
      return a.getSetting("Max Distance", 0.0F);
   }

   public static boolean o() {
      return a.getSetting("Distance Fade", false);
   }

   public static boolean p() {
      return a.getSetting("Through Walls", true);
   }

   public static boolean q() {
      return a.getSetting("Hide Invisible", true);
   }

   public static boolean r() {
      return a.getSetting("Hide Teammates", false);
   }

   public static boolean s() {
      return a.getSetting("Hide Self", true);
   }

   public static boolean t() {
      return a.getSetting("Smooth", true);
   }

   private static int a(String var0, int var1, boolean var2) {
      return ThemeColors.resolveArgb(var0, var1, var2);
   }
}
